// Dados Retenção
dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade

liquidacoesDados = Dados.contabilidade.v1.retencoes.liquidacoes;
pagamentosDados = Dados.contabilidade.v1.retencoes.pagamentos;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'RETENCAO_LIQUIDACAO'",
          campoId: "id",
          campoEntidade: "liquidacao.entidade.id",
          campoData: "liquidacao.data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

paramsPagamento = [dataPrimeiroEnvio: dataPrimeiroEnvio,
                   dhUltimoEnvio: dhUltimoEnvio,
                   idEntidade: entidade,
                   tipoDocumento: "'RETENCAO_PAGAMENTO'",
                   campoId: "id",
                   campoEntidade: "pagamento.entidade.id",
                   campoData: "pagamento.data"
                  ];
retornoPagamento = Scripts.ctb.transparencia.fly.dados.transparencia.executar(paramsPagamento).valor;

dadosTransparenciaInserirPagamento = retornoPagamento.inserir;
dadosTransparenciaExcluirPagamento = retornoPagamento.excluir;
existeDadosPagamento = retornoPagamento.existeDados;

arquivo = Arquivo.novo('dados_retencao.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true || existeDadosPagamento == true) {
  arquivo.escrever("/");
  arquivo.novaLinha();
  arquivo.escrever('Dados_Retencao');
  arquivo.novaLinha();
  arquivo.escrever('Ano;AnoEmpenho;Retencao;Data;Valor;Liquidacao;Pagamento;Operacao;');
  arquivo.novaLinha();
  
  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";";
    dadosExcluir += dado.exercicioEmpenho + ";";
    dadosExcluir += dado.codigo + ";;;";
    dadosExcluir += ";"; // dado.numero + 
    dadosExcluir += ";D";
  	arquivo.escrever(dadosExcluir);
    arquivo.novaLinha();
  }

  dadosTransparenciaExcluirPagamento.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";";
    dadosExcluir += dado.exercicioEmpenho + ";";
    dadosExcluir += dado.codigo + ";;;";
    dadosExcluir += ";"; // dado.numero + 
    dadosExcluir += ";D";
  	arquivo.escrever(dadosExcluir);
    arquivo.novaLinha();
  }

  ///////////////////////////////////////////////////////
  // dados de retenções de liquidações  
  ///////////////////////////////////////////////////////
  fields = "retencaoVinculo.retencaoExercicio.exercicio.ano, liquidacao.empenho.exercicio.ano, liquidacao.id, "+
    "liquidacao.data, retencaoVinculo.valor, liquidacao.id, id, liquidacao.numeroCadastro.numero";

  dadosTransparenciaInserir.each{ k, filtroDados ->  
    filtro = filtroDados + " and liquidacao.restoPagar = false and liquidacao.estadoCadastro.prontoOuEmConversao = true";
    pagamentoRestos = liquidacoesDados.busca(criterio: filtro, campos: fields);
    percorrer(pagamentoRestos){item ->      
      arquivo.escrever(item.retencaoVinculo.retencaoExercicio.exercicio.ano + ";"); //Ano
      arquivo.escrever(item.liquidacao.empenho.exercicio.ano + ";"); //AnoEmpenho
      arquivo.escrever(item.id + ";"); //Retencao
      arquivo.escrever(item.liquidacao.data.formatar('yyyy-MM-dd') + ";"); //Data
      arquivo.escrever(item.retencaoVinculo.valor + ";"); //Valor
      arquivo.escrever(item.liquidacao.id + ";"); //Liquidacao
      arquivo.escrever(";"); //Pagamento
      arquivo.escrever('I'); //Operacao
      arquivo.novaLinha();
      
      // Retenção na liquidação gera tambem um registro de pagamento
      arquivo.escrever(item.retencaoVinculo.retencaoExercicio.exercicio.ano + ";"); //Ano
      arquivo.escrever(item.liquidacao.empenho.exercicio.ano + ";"); //AnoEmpenho
      arquivo.escrever(item.id + ";"); //Retencao
      arquivo.escrever(item.liquidacao.data.formatar('yyyy-MM-dd') + ";"); //Data
      arquivo.escrever(item.retencaoVinculo.valor + ";"); //Valor
      arquivo.escrever(";"); //Liquidacao
      arquivo.escrever(item.id + "" + item.liquidacao.numeroCadastro.numero + ";"); //Pagamento
      arquivo.escrever('I'); //Operacao
      arquivo.novaLinha();
    }
  }  
  ///////////////////////////////////////////////////////
  // dados de retenções de pagamentos 
  ///////////////////////////////////////////////////////
  fields = "retencaoVinculo.retencaoExercicio.exercicio.ano, pagamento.empenho.exercicio.ano, pagamento.id, "+
    "pagamento.data, retencaoVinculo.valor, id";
  dadosTransparenciaInserirPagamento.each{ k, filtroDados ->  
    filtro = filtroDados + " and pagamento.restoPagar = false";
    pagamentoRestos = pagamentosDados.busca(criterio: filtro, campos: fields);
    percorrer(pagamentoRestos){item ->
      arquivo.escrever(item.retencaoVinculo.retencaoExercicio.exercicio.ano + ";"); //Ano
      arquivo.escrever(item.pagamento.empenho.exercicio.ano + ";"); //AnoEmpenho
      arquivo.escrever(item.id + ";"); //Retencao
      arquivo.escrever(item.pagamento.data.formatar('yyyy-MM-dd') + ";"); //Data
      arquivo.escrever(item.retencaoVinculo.valor + ";"); //Valor
      arquivo.escrever(";");
      arquivo.escrever(item.pagamento.id + ";"); //Pagamento
      arquivo.escrever('I'); //Operacao
      arquivo.novaLinha();
      
    //   // Retenção no pagamento gera tambem um registro de pagamento (@ CON-47892)
    //   arquivo.escrever(item.retencaoVinculo.retencaoExercicio.exercicio.ano + ";"); //Ano
    //   arquivo.escrever(item.pagamento.empenho.exercicio.ano + ";"); //AnoEmpenho
    //   arquivo.escrever(item.id + ";"); //Retencao
    //   arquivo.escrever(item.pagamento.data.formatar('yyyy-MM-dd') + ";"); //Data
    //   arquivo.escrever(item.retencaoVinculo.valor + ";"); //Valor
    //   arquivo.escrever(";"); 
    //   arquivo.escrever(item.id + "" + item.pagamento.numeroCadastro.numero + ";"); //Pagamento
    //   arquivo.escrever('I'); //Operacao
    //   arquivo.novaLinha();
    }
  }
  
  Resultado.arquivo(arquivo);
}
retornar arquivo;