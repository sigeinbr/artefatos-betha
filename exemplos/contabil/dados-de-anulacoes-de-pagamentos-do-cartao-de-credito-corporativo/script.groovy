dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade
anlEmpenhosDados = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'ANULACAO_PAGAMENTO'",
          campoId: "id",
          campoEntidade: "anulacao.entidade.id",
          campoData: "anulacao.data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

arquivoDados = Arquivo.novo('anulacao_pagamentos_cartao.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true) {
  arquivoDados.escrever("/");
  arquivoDados.novaLinha();
  arquivoDados.escrever('Dados_Anl_Pgtos_Cartao');
  arquivoDados.novaLinha();
  arquivoDados.escrever('Exercicio;AnoEmpenho;Origem;VlrAnulacao;DocAnulacao;DocPagto;DataAnulacao;Operacao');
  arquivoDados.novaLinha();

  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";;";
    origem = "";
    se (dado.resto == true) {
      origem = "RP";
    } senao {
      origem = "OP";
    }
    dadosExcluir += origem + ";;";
    dadosExcluir += dado.codigo + ";";
    dadosExcluir += ";;D";
  	arquivoDados.escrever(dadosExcluir);
    arquivoDados.novaLinha();
  }
  
  fields = "pagamento.empenho.identificador, restoPagar, numeroCadastro.numero, id, "+
    "pagamento.id, anulacao.exercicio.ano, "+
    "pagamento.empenho.exercicio.ano, anulacao.data, anulacao.valor,"+
    " pagamento.empenho.natureza.numero";
  
  dadosTransparenciaInserir.each{ k, filtroDados ->  
    filtro = filtroDados + " and pagamento.estadoCadastro.prontoOuEmConversao = true and pagamento.empenho.identificador = 'ADIANTAMENTO'"+
    				  " and pagamento.empenho.natureza.numero not like '____14%'"+
    				  " and pagamento.empenho.natureza.numero not like '____33%'";
    anulacoesLiquidacao = anlEmpenhosDados.busca(criterio: filtro, campos: fields);
    percorrer(anulacoesLiquidacao){item ->
      arquivoDados.escrever(item.anulacao.exercicio.ano + ";");
      arquivoDados.escrever(item.pagamento.empenho.exercicio.ano + ";");
      origem = "";
      se (item.restoPagar == true) {
        origem = "RP";
      } senao {
        origem = "OP";
      }
      arquivoDados.escrever(origem + ";");
      arquivoDados.escrever(item.anulacao.valor + ";");
      arquivoDados.escrever(item.id + ";"); // numeroCadastro.numero
      arquivoDados.escrever(item.pagamento.id + ";"); // numeroCadastro.numero
      arquivoDados.escrever(item.anulacao.data.formatar('yyyy-MM-dd') + ";"); 
      arquivoDados.escrever("I");
      arquivoDados.novaLinha();
    }
  }
  Resultado.arquivo(arquivoDados);
}
retornar arquivoDados;