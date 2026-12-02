FONTE_TRIBUTOS = Dados.tributos.v2;
URL_CONTABIL = 'https://con-api-rest.betha.cloud/contabilidade/servicos/integracoes/tributacao/v1/arrecadacoes';

/**
 *  Função para salvar um histórico com a inconsistência ocorrida em qualquer momento da execução
 */
salvarHistoricoInconsistencia = { idIntegracao, json, msg ->
  historico = [
    comentario: msg,
    jsonEnviado: json,
    situacaoIntegracao: 'INCONSISTENTE'
  ];
  FONTE_TRIBUTOS.integracoescontabeis.historico.cria(
    parametros: [idIntegracaoContabil: idIntegracao], 
    conteudo: historico
  );
};

/**
 *  Função para salvar no Tributos Cloud os dados enviados para a contabilidade
 */
salvarDadosIntegrados = { idIntegracao, tributacaoArrecadacao ->
  tentar {
    FONTE_TRIBUTOS.integracoescontabeis.dadosintegrados.cria(
      parametros: [
        idIntegracaoContabil: idIntegracao, 
        protocoloExecucao: Execucao.atual.protocolo
      ],
      conteudo: tributacaoArrecadacao
    );
  } tratar {
    salvarHistoricoInconsistencia(tributacaoArrecadacao, 'Erro ao atualizar informações da integração: ' + excecao)
  }
};

/**
 *  Função para montagem do objeto para envio dos valores por contribuinte
 */
montarValorPorContribuinte = { pagamentos, somaPagamentoClosure ->
  contribuinte = pagamentos.first().pagamento.contribuinte;
  tipoPessoaContrib = contribuinte.tipoPessoa.find{it.key == 'valor'}.collect{it.value}.first();
  errorMsg = "Não foi possível enviar as informações para a contabilidade. O contribuinte $contribuinte.codigo - $contribuinte.nome não possui ";
  se (tipoPessoaContrib == 'FISICA' && !contribuinte.cpfCnpj) {
    suspender(errorMsg + "CPF informado.");
  }
  se (tipoPessoaContrib == 'JURIDICA' && !contribuinte.cpfCnpj) {
    suspender(errorMsg + "CNPJ informado.");
  }
  valorPorContribuinte = pagamentos.sum(somaPagamentoClosure) ?: 0;
  valorPorContribuinte > 0 ? [
    nome: contribuinte.nome,
    tipoPessoa: tipoPessoaContrib,
    numeroDocumento: contribuinte.cpfCnpj,
    valor: valorPorContribuinte
  ] : nulo;
};
  
montarValorPorItem = { pagamento, somaPagamentoClosure ->
  contribuinte = pagamento.contribuinte;
  tipoPessoaContrib = contribuinte.tipoPessoa.find{it.key == 'valor'}.collect{it.value}.first();
  errorMsg = "Não foi possível enviar as informações para a contabilidade. O contribuinte $contribuinte.codigo - $contribuinte.nome não possui ";
  se (tipoPessoaContrib == 'FISICA' && !contribuinte.cpfCnpj) {
    suspender(errorMsg + "CPF informado.");
  }
  se (tipoPessoaContrib == 'JURIDICA' && !contribuinte.cpfCnpj) {
    suspender(errorMsg + "CNPJ informado.");
  }
  somaPagamentoClosure > 0 ? [
    nome: contribuinte.nome,
    tipoPessoa: tipoPessoaContrib,
    numeroDocumento: contribuinte.cpfCnpj,
    valor: somaPagamentoClosure
  ] : nulo;
};

/**
 *  Função para enviar os dados organizados por este script para a contabilidade
 */
enviarParaContabilidade = { idIntegracao, tributacaoArrecadacao ->
  tentar {
  	retornoAuth = FONTE_TRIBUTOS.integracoescontabeis.autenticacao.busca(primeiro: true);
    imprimir retornoAuth;

    urlContabil = URL_CONTABIL;
    se (tributacaoArrecadacao.idIntegracaoOrigem) {
      urlContabil += '/anulacoes';
    }
    
    servico = Http.servico(urlContabil);
    servico.cabecalho('Authorization', retornoAuth.authorization);
    servico.cabecalho('User-Access', retornoAuth.userAccess);
    respostaContabil = servico.POST(tributacaoArrecadacao, Http.JSON);

    imprimir respostaContabil.codigo();
    conteudoClean = respostaContabil.conteudo()
      .expressao(~/\\n/).substituirPor('')
      .expressao(~/\\"/).substituirPor('"');
    imprimir conteudoClean;

    se (respostaContabil.sucesso()) {
      salvarDadosIntegrados(idIntegracao, tributacaoArrecadacao);
    } senao {
      salvarHistoricoInconsistencia(idIntegracao, tributacaoArrecadacao, 'Erro ao enviar para contabil: ' + conteudoClean);
    }
  } tratar {
    salvarHistoricoInconsistencia(idIntegracao, tributacaoArrecadacao, 'Erro ao enviar para contabil: ' + excecao);
  }
};

Scripts.exportar(
  montarValorPorContribuinte: montarValorPorContribuinte,
  montarValorPorItem: montarValorPorItem,
  enviarParaContabilidade: enviarParaContabilidade,
  salvarDadosIntegrados: salvarDadosIntegrados,
  salvarHistoricoInconsistencia: salvarHistoricoInconsistencia
);