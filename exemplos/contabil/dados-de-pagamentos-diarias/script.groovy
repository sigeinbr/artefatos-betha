dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade
pagamentosDados = Dados.contabilidade.v1.pagamentosEmpenhos
liquidacaoDados = Dados.contabilidade.v1.liquidacoesEmpenhos
organogramasDados = Dados.contabilidade.v1.organogramas

def limpaTexto = { texto,tamanho ->
  if(texto=="[:]" || !texto){
    texto = ""
  }
  
  texto = texto.substituir("|"," ")
  .substituir("´´","")
  .substituir("º","")
  .substituir(";",",")
  .substituir("\n","")
  .substituir("–","-")
  .substituir("“","'")
  .substituir("”","'")
  .substituir("\r","")
  .substituir("’","'")
  .substituir("...",".")
  .substituir("..",".")
  .substituir("‘","'")
  .substituir("•", "")
  .substituir("¿","")
  .substituir("—","-");
  
  texto = texto.esquerda(tamanho);
  return texto;
}

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'PAGAMENTO'",
          campoId: "id",
          campoEntidade: "entidade.id",
          campoData: "data"
         ];

retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

dados = []

arquivo = Arquivo.novo('pagamento_diaria.txt', 'txt', [encoding: 'iso-8859-1' ]);
if(existeDados == true) {
  
  arquivo.escrever("/");
  arquivo.novaLinha();
  arquivo.escrever('Dados_Pgtos_Diarias');
  arquivo.novaLinha();
  arquivo.escrever('Exercicio;AnoEmpenho;Origem;Orgao;Unidade;Credor;NomeCredor;'+
                   'CpfCnpj;VlrPago;Documento;DataPagto;Despesa;VlrPrevisto;'+
                   'Elemento;Recurso;TipoGasto;Categoria;DescPagto;Operacao');
  arquivo.novaLinha();
  
  fields = "restoPagar, exercicio(ano), id, numeroCadastro(numero), baixa(valor), data, empenho(id, especificacao, despesa(organograma(id), natureza(numero), id, metaFinanceira, numero), exercicio(ano), credor(id, nome, credorJuridica(pessoaJuridica(cnpj)), credorFisica(pessoaFisica(cpf))), identificador, recursoVinculo(recurso(numero)), natureza(numero))" 
  
  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";"
    dadosExcluir += dado.exercicioEmpenho + ";"
    if(dado.resto == true) {
      dadosExcluir += "RP;"
    } else {
      dadosExcluir += "OP;"
    }
    dadosExcluir += ";;;;;;"
    dadosExcluir += dado.codigo + ";"
    dadosExcluir += ";;;;;;;;D"
    arquivo.escrever(dadosExcluir);
    arquivo.novaLinha();
  }
  
  dadosTransparenciaInserir.each{ k, filtroDados ->  
    filtro = filtroDados + " and (empenho.natureza.numero like '____14%' or empenho.natureza.numero like '____33%') "
    
    pagamentosDados.busca(criterio: filtro, campos: fields).each{ item ->

      categoria = "";
      if(item.empenho.identificador == "ADIANTAMENTO") {
        categoria = "A";
      } else {
        if(item.empenho.identificador == "CONVENIO") {
          categoria = "D";
        } else {
          categoria = "C";
        }	
      }
      
      inscricao = ""
      if(item.empenho.credor.credorJuridica.pessoaJuridica.cnpj.tamanho > 0) {  // Inscrição
        inscricao = item.empenho.credor.credorJuridica.pessoaJuridica.cnpj
      } else {
        inscricao = item.empenho.credor.credorFisica.pessoaFisica.cpf
      }
      
      dados << [
      	Exercicio: item.exercicio.ano,
        AnoEmpenho: item.empenho.exercicio.ano,
        Origem: item.exercicio.ano == item.empenho.exercicio.ano ? "OP" : "RP",
        Codigo: item.empenho.despesa.organograma.id,
        Credor: (item.empenho.credor.id + 1000000),
        Nome: limpaTexto(item.empenho.credor.nome, 50),
        Inscricao: inscricao,
        VlrPago: item.baixa.valor,
        Documento: item.id,
        DataPagto: item.data.formatar('yyyy-MM-dd'),
        Despesa: item.empenho.despesa.numero,
        VlrPrevisto: item.empenho.despesa.metaFinanceira,
        Elemento: item.empenho.despesa.natureza.numero,
        Recurso: item.empenho.recursoVinculo.recurso.numero.take(19),
        TipoGasto: Caracteres.subTexto(item.empenho.natureza.numero,4,2) == "14" ? "D" : "P",
        Categoria: categoria,
        DescPagamento: limpaTexto(item.empenho.especificacao, 100000),
        Operacao: 'I',
        idEmpenho: item.empenho.id
      ]

    }
    
  }
  
  especificacoes = [:]
  dados.idEmpenho.unique().collate(200).each{ ids ->
    liquidacaoDados.busca(criterio: "empenho.id in (${ids.join(',')}) and especificacao != ''", campos: "especificacao, empenho.id").each{ liquidItem ->
      if(especificacoes[liquidItem.empenho.id]){
      	especificacoes[liquidItem.empenho.id] += [liquidItem.especificacao]
      }else{
        especificacoes[liquidItem.empenho.id] = [liquidItem.especificacao]
      }
    }    
  }
  
  organogramas = [:]
  dados.Codigo.unique().collate(200).each{ ids ->
    organogramasDados.busca(criterio: "id in (${ids.join(',')})", campos: "numeroFormatado, id").each{ itemOrg ->
      numeroFormatado = itemOrg.numeroFormatado
      
      posicao = numeroFormatado.posicao(".", 0)
      if(posicao == 0) {
        posicao = numeroFormatado.posicao("-", 0)
        if(posicao == 0) {
          posicao = numeroFormatado.posicao("/", 0)
        }
      }
      
      organogramas[itemOrg.id] = numeroFormatado.sobrepor(posicao, 1, ";")
    }
  }
  
  dados.each{ item->    
    arquivo.escrever(item.Exercicio + ";")
    arquivo.escrever(item.AnoEmpenho + ";")
    arquivo.escrever(item.Origem + ";")
    arquivo.escrever(organogramas[item.Codigo] + ";")
    arquivo.escrever(item.Credor + ";")
    arquivo.escrever(item.Nome + ";")
    arquivo.escrever(item.Inscricao + ";")
    arquivo.escrever(item.VlrPago + ";")
    arquivo.escrever(item.Documento + ";")
    arquivo.escrever(item.DataPagto + ";")
    arquivo.escrever(item.Despesa + ";")
    arquivo.escrever(item.VlrPrevisto + ";")
    arquivo.escrever(item.Elemento + ";")
    arquivo.escrever(item.Recurso + ";")
    arquivo.escrever(item.TipoGasto + ";")
    arquivo.escrever(item.Categoria + ";")
    
    especificacao = especificacoes[item.idEmpenho]
    if(especificacao && especificacao.size() < 2 && especificacao[0] != ""){
    	arquivo.escrever(limpaTexto(especificacao[0], 100000) + ";")
    }else{
    	arquivo.escrever(limpaTexto(item.DescPagamento, 100000) + ";")
    }
    
    arquivo.escrever(item.Operacao)
    arquivo.novaLinha();
  }  
  Resultado.arquivo(arquivo);
}

retornar arquivo