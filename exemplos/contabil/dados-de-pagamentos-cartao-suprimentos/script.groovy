def limpaTexto = { texto ->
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
  .substituir("‘","'")
  .substituir("•", "")
  .substituir("¿","")
  .substituir("...",".")
  .substituir("..",".");
  
  return texto;
}

dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade
pagamentosDados = Dados.contabilidade.v1.pagamentosEmpenhos;
liquidacaoDados = Dados.contabilidade.v1.liquidacoesEmpenhos;
organogramasDados = Dados.contabilidade.v1.organogramas;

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

arquivo = Arquivo.novo('pagamento_cartao.txt', 'txt', [encoding: 'iso-8859-1' ]);
if(existeDados == true) {
  
  arquivo.escrever("/");
  arquivo.novaLinha();
  arquivo.escrever('Dados_Pgtos_Cartao');
  arquivo.novaLinha();
  arquivo.escrever('Exercicio;AnoEmpenho;Origem;Orgao;Unidade;Credor;NomeCredor;'+
                   'CpfCnpj;VlrPago;Documento;DataPagto;DescPagto;Operacao');
  arquivo.novaLinha();
  
  fields = "exercicio(ano), id, baixa(valor), data, empenho(id, especificacao, despesa(organograma(id)), exercicio(ano), credor(id, nome, credorJuridica(pessoaJuridica(cnpj)), credorFisica(pessoaFisica(cpf))), identificador, natureza(numero)), restoPagar" 
  
  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";";
    dadosExcluir += dado.exercicioEmpenho + ";";
    if(dado.resto == true) {
      dadosExcluir += "RP;"
    }else{
      dadosExcluir += "OP;"
    }
    dadosExcluir += ";;;;;;";
    dadosExcluir += dado.codigo + ";";
    dadosExcluir += ";;D";
    arquivo.escrever(dadosExcluir);
    arquivo.novaLinha();
  }
  
  dadosTransparenciaInserir.each{ k, filtroDados ->  
    
    filtro = filtroDados + " and empenho.identificador = 'ADIANTAMENTO' and empenho.natureza.numero not like '____14%' and empenho.natureza.numero not like '____33%'"
    
    pagamentosDados.busca(criterio: filtro, campos: fields).each{item ->

      if(item.restoPagar == true) {  
        origem = "RP"
      }else{
        origem = "OP"
      }
      
      if(item.empenho.credor.credorFisica.pessoaFisica.cpf.tamanho > 0 ){
        cpfCnpj = item.empenho.credor.credorFisica.pessoaFisica.cpf        
      }else{
        cpfCnpj = item.empenho.credor.credorJuridica.pessoaJuridica.cnpj
      } 
      
      dados << [
        idEmpenho: item.empenho.id,
        idOrganograma: item.empenho.despesa.organograma.id,
        ano: item.exercicio.ano, 							
        empenho: item.empenho.exercicio.ano, 					
        origem: origem, 					
        credor: (item.empenho.credor.id+1000000), 					
        nomeCredor: Caracteres.esquerda(""+item.empenho.credor.nome,50),  			
        cpfCnpj: cpfCnpj, 					 
        valor: item.baixa.valor,  						
        documento: item.id,   			
        data: item.data.formatar('yyyy-MM-dd'),  						
        descricao: item.empenho.especificacao		
      ]
    }
  }
  
  especificacoes = [:]
  dados.idEmpenho.unique().collate(100).each{ ids ->
    liquidacaoDados.busca(criterio: "empenho.id in (${ids.join(',')})", campos: "empenho.id, especificacao").each{ liquidItem ->
      if(especificacoes[liquidItem.empenho.id]){
      	especificacoes[liquidItem.empenho.id] << liquidItem.especificacao
      }else{
        especificacoes[liquidItem.empenho.id] = [liquidItem.especificacao]
      }
    }
  }
  
  organogramas = [:]
  dados.idOrganograma.unique().collate(100).each{ ids ->
    organogramasDados.busca(criterio: "id in (${ids.join(',')})", campos: "id, numeroFormatado").each{itemOrg ->
      posicao = itemOrg.numeroFormatado.posicao(".", 0)
      if(posicao == 0) {
        posicao = itemOrg.numeroFormatado.posicao("-", 0)
        if(posicao == 0) {
          posicao = itemOrg.numeroFormatado.posicao("/", 0)
        }
      }
      organogramas[itemOrg.id] = itemOrg.numeroFormatado.sobrepor(posicao, 1, ";").replace('.','');
    }    
  }
  
  dados.each{
    descricao = ""
    if(especificacoes[it.idEmpenho] && especificacoes[it.idEmpenho].size() == 1 && especificacoes[it.idEmpenho][0] != ""){
      descricao = especificacoes[it.idEmpenho][0];
    }else{
      descricao = it.descricao;
    }
    
  	arquivo.escrever(it.ano + ";")							// Ano de exercício(*) - Exercicio
    arquivo.escrever(it.empenho + ";")						// Ano do empenho(*) - AnoEmpenho
    arquivo.escrever(it.origem + ";")						// Origem do pagamento(**) - Origem
    arquivo.escrever(organogramas[it.idOrganograma] + ";")	// Código (órgão(*) - Orgao) (unidade(*) - Unidade)
    arquivo.escrever(it.credor + ";")						// Código do credor(*) - Credor
    arquivo.escrever(it.nomeCredor + ";")					// Nome do credor - NomeCredor 
    arquivo.escrever(it.cpfCnpj + ";")						// Inscrição do credor - CpfCnpj
    arquivo.escrever(it.valor + ";")						// Valor do pagamento(*) - VlrPago
    arquivo.escrever(it.documento + ";")					// Documento
    arquivo.escrever(it.data + ";")							// Data do pagamento(*) - DataPagto
    arquivo.escrever(limpaTexto(descricao) + ";") 			// Descrição do pagamento
    arquivo.escrever('I')  									// Operacao
    arquivo.novaLinha();
  }  
  Resultado.arquivo(arquivo);
}

retornar arquivo;