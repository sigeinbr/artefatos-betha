enumerador = importar "enumerador";

esquema_atividades = Esquema.lista(Esquema.objeto([
  cnae: Esquema.caracter,
  descricao: Esquema.caracter,
  secao: Esquema.caracter,
  grauRisco: Esquema.caracter,
  ordem: Esquema.inteiro,
  visivel: Esquema.caracter,
  impeditivoSimples: Esquema.caracter,
  grauRiscoMei: Esquema.caracter
]));

esquema_servicos = Esquema.lista(Esquema.objeto([
  itemLista: Esquema.caracter,
  descricao: Esquema.caracter
]));

esquema_endereco = Esquema.objeto([
  descricao: Esquema.caracter,
  apartamento: Esquema.caracter,
  bloco: Esquema.caracter,
  cep: Esquema.caracter,
  complemento: Esquema.caracter,
  numero: Esquema.caracter,
  observacao: Esquema.caracter,
  principal: Esquema.caracter,
  bairro: Esquema.objeto([
    nome: Esquema.caracter
  ]),
  condominio: Esquema.objeto([
    tipoCondominio: Esquema.caracter,
    nome: Esquema.caracter
  ]),
  distrito: Esquema.objeto([
    nome: Esquema.caracter
  ]),
  logradouro: Esquema.objeto([
    nome: Esquema.caracter,
    tipoLogradouroDescricao: Esquema.caracter
  ]),
  loteamento: Esquema.objeto([
    nome: Esquema.caracter
  ]),
  municipio: Esquema.objeto([
    nome: Esquema.caracter,
    estado: Esquema.objeto([
      uf: Esquema.caracter
    ])
  ])
]);

esquema_telefone = Esquema.objeto([
  descricao: Esquema.caracter,
  numero: Esquema.caracter,
  observacao: Esquema.caracter,
  ordem: Esquema.caracter,
  principal: Esquema.caracter,
  tipo: Esquema.caracter
]);

esquema_receitas = Esquema.lista(Esquema.objeto([
  receita: Esquema.objeto([
    descricao: Esquema.caracter,
    abreviatura: Esquema.caracter,
    classificacao: enumerador.esquema,
    inscDividaAtiva: enumerador.esquema,
    codigoTCE: Esquema.caracter
  ]),
  valorCorrecaoReceitaAtual: Esquema.numero,
  valorJurosReceitaAtual: Esquema.numero,
  valorMultaReceitaAtual: Esquema.numero,
  valorSaldoReceitaMoedaCorrente: Esquema.numero,
  valorSaldoReceitaMoedaOriginal: Esquema.numero,
  valorTotalReceitaMoedaCorrente: Esquema.numero,
  valorTributoReceitaInscritoMoedaCorrente: Esquema.numero,
  valorTributoReceitaInscritoMoedaOriginal: Esquema.numero
]));

esquema_geral = [
  observacao: Esquema.caracter,
  nroDocumento: Esquema.inteiro,
  contribuinte: Esquema.objeto([
    codigo: Esquema.inteiro,
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    inscricaoMunicipal: Esquema.caracter,
    nomeFantasia: Esquema.caracter,
    site: Esquema.caracter,
    situacao: enumerador.esquema,
    tipoPessoa: enumerador.esquema,
    //descricaoReceitaDiversa: Esquema.caracter
  ]),
  descricaoReceitaDiversa: Esquema.caracter,
  idImovel: Esquema.inteiro,
  idEconomico: Esquema.inteiro,
  idReceitaDiversa: Esquema.inteiro,
  idContribuicaoMelhoria: Esquema.inteiro,
  idTransferenciaImovel: Esquema.inteiro,
  idNotaAvulsa: Esquema.caracter,
  inscricaoImobiliaria: Esquema.objeto([
    campo1: Esquema.caracter,
    campo2: Esquema.caracter,
    campo3: Esquema.caracter,
    campo4: Esquema.caracter,
    campo5: Esquema.caracter,
    campo6: Esquema.caracter,
    campo7: Esquema.caracter,
    campo8: Esquema.caracter,
    campo9: Esquema.caracter,
    campo10: Esquema.caracter
  ]),
  unidadeImovel: Esquema.inteiro,
  idCorresponsavel: Esquema.caracter,
  nomeCorresponsavel: Esquema.caracter,
  creditoTributario: Esquema.objeto([
    abreviatura: Esquema.caracter,
    descricao: Esquema.caracter
  ]),
  idDivida: Esquema.inteiro,
  idLancamento: Esquema.inteiro,
  dataVencimento: Esquema.data,
  dataInscricao: Esquema.data,
  ano: Esquema.inteiro,
  parcela: Esquema.inteiro,
  situacaoDivida: enumerador.esquema,
  numeroInscricao: Esquema.inteiro,
  livro: Esquema.objeto([
    numero: Esquema.inteiro,
    ano: Esquema.inteiro,
    folha: Esquema.inteiro,
    posicao: Esquema.inteiro
  ]),
  apartamentoReferente: Esquema.caracter,
  bairroReferente: Esquema.objeto([
    nome: Esquema.caracter
  ]),
  cepReferente: Esquema.caracter,
  complementoReferente: Esquema.caracter,
  condominioReferente: Esquema.objeto([
    tipoCondominio: Esquema.caracter,
    nome: Esquema.caracter
  ]),
  distritoReferente: Esquema.objeto([
    nome: Esquema.caracter
  ]),
  inscricaoIncraReferente: Esquema.caracter,
  localidadeReferente: Esquema.objeto([
    descricao: Esquema.caracter,
    distrito: Esquema.objeto([
      nome: Esquema.caracter
    ]),
    municipio: Esquema.objeto([
      nome: Esquema.caracter
    ])
  ]),
  logradouroReferente: Esquema.objeto([
    nome: Esquema.caracter,
    tipoLogradouroDescricao: Esquema.caracter
  ]),
  loteReferente: Esquema.caracter,
  loteamentoReferente: Esquema.objeto([
    nome: Esquema.caracter
  ]),
  quadraReferente: Esquema.caracter,
  valorCorrecaoAtual: Esquema.numero,
  valorJurosAtual: Esquema.numero,
  valorMultaAtual: Esquema.numero,
  valorSaldoMoedaCorrente: Esquema.numero,
  valorSaldoMoedaOriginal: Esquema.numero,
  valorTotalMoedaCorrente: Esquema.numero,
  valorTributoInscritoMoedaCorrente: Esquema.numero,
  valorTributoInscritoMoedaOriginal: Esquema.numero,
  endereco: esquema_endereco,
  telefone: esquema_telefone,
  atividades: esquema_atividades,
  servicos: esquema_servicos,
  receitas: esquema_receitas
];

fonte = Dados.dinamico.v2.novo(esquema_geral);

/****************************************************************************************************/
/*                                 INFORMAÇÕES DA NOTIFICAÇÃO                                       */
/****************************************************************************************************/

resposta = Dados.tributos.v2.notificacoesDividas.subLote.busca(parametros: [subLote: parametros.subLote]);

percorrer(resposta) { notificacao ->
  
  contribuinte = nulo;
  inscricaoImobiliaria = nulo;
  atividade = nulo;
  servico = nulo;
  creditoTributario = nulo;
  bairroReferente = nulo;
  condominioReferente = nulo;
  distritoReferente = nulo;
  localidadeReferente = nulo;
  logradouroReferente = nulo;
  loteamentoReferente = nulo;
  observacao = notificacao.observacao
  
  se (notificacao.contribuinte != nulo) {
    contribuinte = [
      codigo: notificacao.contribuinte.codigo,
      nome: notificacao.contribuinte.nome,
      cpfCnpj: notificacao.contribuinte.cpfCnpj,
      inscricaoMunicipal: notificacao.contribuinte.inscricaoMunicipal,
      nomeFantasia: notificacao.contribuinte.nomeFantasia,
      site: notificacao.contribuinte.site,
      situacao: enumerador.converter(notificacao.contribuinte.situacao),
      tipoPessoa: enumerador.converter(notificacao.contribuinte.tipoPessoa)
    ];
  }
  
  se (notificacao.inscricaoImobiliaria != nulo) {
    inscricaoImobiliaria = notificacao.inscricaoImobiliaria;
  }
  
  se (notificacao.creditoTributario != nulo) {
    creditoTributario = [
      abreviatura: notificacao.creditoTributario.abreviatura,
      descricao: notificacao.creditoTributario.descricao
    ];
  }
  
  se (notificacao.bairroReferente != nulo) {
    bairroReferente = [
      nome: notificacao.bairroReferente.nome
    ];
  }
  
  se (notificacao.condominioReferente != nulo) {
    condominioReferente = [
      tipoCondominio: notificacao.condominioReferente.tipoCondominio,
      nome: notificacao.condominioReferente.nome
    ];
  }
  
  se (notificacao.distritoReferente != nulo) {
    distritoReferente = [
      nome: notificacao.distritoReferente.nome
    ];
  }
  
  se (notificacao.localidadeReferente != nulo) {
    localidadeReferenteDistrito = nulo;
    localidadeReferenteMunicipio = nulo;
    
    se (notificacao.localidadeReferente.distrito != nulo) {
      localidadeReferenteDistrito = [
        nome: notificacao.localidadeReferente.distrito.nome
      ];
    }
    
    se (notificacao.localidadeReferente.municipio != nulo) {
      localidadeReferenteMunicipio = [
        nome: notificacao.localidadeReferente.municipio.nome
      ];
    }
    
    localidadeReferente = [
      descricao: notificacao.localidadeReferente.descricao,
      distrito: localidadeReferenteDistrito,
      municipio: localidadeReferenteMunicipio
    ];
  }
  
  se (notificacao.logradouroReferente != nulo) {
    logradouroReferente = [
      nome: notificacao.logradouroReferente.nome,
      tipoLogradouroDescricao: notificacao.logradouroReferente.tipoLogradouroDescricao
    ];
  }
  
  se (notificacao.loteamentoReferente != nulo) {
    loteamentoReferente = [
      nome: notificacao.loteamentoReferente.nome
    ];
  }
  
  /***************************************************************************************************/
  /*                                         RECEITAS                                                */
  /***************************************************************************************************/
  receitas = [];
  // ---> REMOVIDO POR CONTA DE PERFORMANCE NÃO UTILIZAÇÃO DO PADRÃO
  
  /*
  respostaReceitas = Dados.tributos.v2.notificacaoDivida.receitas.busca(parametros: [idDivida: notificacao.idDivida, idNotificacao: notificacao.id]);
  percorrer (respostaReceitas) {
    receita = [
      receita: [
        descricao: item.receita?.descricao,
        abreviatura: item.receita?.abreviatura,
        classificacao: enumerador.converter(item.receita?.classificacao),
        inscDividaAtiva: enumerador.converter(item.receita?.inscDividaAtiva),
        codigoTCE: item.receita?.codigoTCE
      ],
      valorCorrecaoReceitaAtual: item.valorCorrecaoReceitaAtual,
      valorJurosReceitaAtual: item.valorJurosReceitaAtual,
      valorMultaReceitaAtual: item.valorMultaReceitaAtual,
      valorSaldoReceitaMoedaCorrente: item.valorSaldoReceitaMoedaCorrente,
      valorSaldoReceitaMoedaOriginal: item.valorSaldoReceitaMoedaOriginal,
      valorTotalReceitaMoedaCorrente: item.valorTotalReceitaMoedaCorrente,
      valorTributoReceitaInscritoMoedaCorrente: item.valorTributoReceitaInscritoMoedaCorrente,
      valorTributoReceitaInscritoMoedaOriginal: item.valorTributoReceitaInscritoMoedaOriginal,
    ];
    receitas << receita;
  }
  */
  
  /***************************************************************************************************/
  /*                                        RECEITAS DIVERSAS                                        */
  /***************************************************************************************************/  
  respostaReceitaDiversa = Dados.tributos.v2.receitasDiversas.busca(
    criterio: "id = " + notificacao.idReceitaDiversa, 
    primeiro: true
  );
  
  imprimir respostaReceitaDiversa.id;
  
  descricaoReceitaDiversa = "";
  se (respostaReceitaDiversa.id != nulo) {
    se (!Caracteres.vazio(respostaReceitaDiversa.tipoServico?.descricao)) {
      descricaoReceitaDiversa = respostaReceitaDiversa?.tipoServico?.descricao;
    } senao {
      se (!Caracteres.vazio(respostaReceitaDiversa?.descricaoServico)) {
        descricaoReceitaDiversa = respostaReceitaDiversa.descricaoServico;
      }
    }
  }
  
  /***************************************************************************************************/
  /*                                        ATIVIDADES                                               */
  /***************************************************************************************************/
  atividades = [];
  // ---> REMOVIDO POR CONTA DE PERFORMANCE NÃO UTILIZAÇÃO DO PADRÃO
  
  /*
  respostaAtividades = Dados.tributos.v2.notificacaoDivida.atividades.busca(parametros: [idDivida: notificacao.idDivida, idNotificacao: notificacao.id]);
  percorrer (respostaAtividades) {
    atividade = [
      cnae: item.atividade?.codigoCnae,
      descricao: item.atividade?.descricao,
      secao: item.atividade?.secao,
      grauRisco: item.atividade?.grauRisco,
      ordem: item.atividade?.ordem,
      visivel: item.atividade?.visivel,
      impeditivoSimples: item.atividade?.impeditivoSimples,
      grauRiscoMei: item.atividade?.grauRiscoMei
    ];
    atividades << atividade;
  }
  */
  
  /***************************************************************************************************/
  /*                                         SERVIÇOS                                                */
  /***************************************************************************************************/
  servicos = [];
  // ---> REMOVIDO POR CONTA DE PERFORMANCE NÃO UTILIZAÇÃO DO PADRÃO
  
  /*
  respostaServicos = Dados.tributos.v2.notificacaoDivida.servicos.busca(parametros: [idDivida: notificacao.idDivida, idNotificacao: notificacao.id]);
  percorrer (respostaServicos) {
    servico = [
      itemLista: item.servico?.itemLista,
      descricao: item.servico?.descricao
    ];
    servicos << servico;
  }
  */
  
  /***************************************************************************************************/
  /*                                  ENDEREÇO DO CONTRIBUINTE                                       */
  /***************************************************************************************************/
  
  respostaEndereco = Dados.tributos.v2.contribuinte.enderecos.busca(parametros: [idContribuinte: notificacao.contribuinte.id], criterio: "principal = 'SIM'", primeiro: true);
  
  enderecoContribuinte = nulo;
  se (respostaEndereco != nulo) {
    enderecoContribuinte = [
      descricao: respostaEndereco.descricao,
      apartamento: respostaEndereco.apartamento,
      bloco: respostaEndereco.bloco,
      cep: respostaEndereco.cep,
      complemento: respostaEndereco.complemento,
      numero: respostaEndereco.numero,
      observacao: respostaEndereco.observacao,
      principal: respostaEndereco.principal,
      bairro: respostaEndereco.bairro,
      condominio: respostaEndereco.condominio,
      distrito: respostaEndereco.distrito,
      logradouro: respostaEndereco.logradouro,
      municipio: respostaEndereco.municipio
    ];
  }
  
  /***************************************************************************************************/
  /*                                  TELEFONE DO CONTRIBUINTE                                       */
  /***************************************************************************************************/
  
  respostaTelefone = Dados.tributos.v2.contribuinte.telefones.busca(parametros: [idContribuinte: notificacao.contribuinte.id], criterio: "principal = 'SIM'", primeiro: true);
  
  telefoneContribuinte = nulo;
  se (respostaTelefone != nulo) {
    respostaTelefone = [
      descricao: respostaTelefone.descricao,
      numero: respostaTelefone.numero,
      observacao: respostaTelefone.observacao,
      ordem: respostaTelefone.ordem,
      principal: respostaTelefone.principal,
      tipo: respostaTelefone.tipo
    ];
  }
  
  /***************************************************************************************************/
  /*                                 ENDEREÇO DO CORRESPONSAVEL                                      */
  /***************************************************************************************************/
  
  enderecoCorresponsavel = nulo;
  se (notificacao.idCorresponsavel != nulo) {
    respostaCorresponsavel = Dados.tributos.v2.contribuinte.enderecos.busca(parametros: [idContribuinte: notificacao.idCorresponsavel], criterio: "principal = 'SIM'", primeiro: true);
    se (respostaCorresponsavel != nulo) {
      enderecoCorresponsavel = [
        descricao: respostaCorresponsavel.descricao,
        apartamento: respostaCorresponsavel.apartamento,
        bloco: respostaCorresponsavel.bloco,
        cep: respostaCorresponsavel.cep,
        complemento: respostaCorresponsavel.complemento,
        numero: respostaCorresponsavel.numero,
        observacao: respostaCorresponsavel.observacao,
        principal: respostaCorresponsavel.principal,
        bairro: respostaCorresponsavel.bairro,
        condominio: respostaCorresponsavel.condominio,
        distrito: respostaCorresponsavel.distrito,
        logradouro: respostaCorresponsavel.logradouro,
        municipio: respostaCorresponsavel.municipio
      ];
    }
  }
  
  /***************************************************************************************************/
  /*                            INFORMAÇÕES ENVIADAS PARA O RELATÓRIO                                */
  /***************************************************************************************************/
  
  pagina = [
    nroDocumento: parametros.nroDocumento?.valor,
    idImovel: notificacao.idImovel,
    idEconomico: notificacao.idEconomico,
    idReceitaDiversa: notificacao.idReceitaDiversa,
    idContribuicaoMelhoria: notificacao.idContribuicaoMelhoria,
    idTransferenciaImovel: notificacao.idTransferenciaImovel,
    idNotaAvulsa: notificacao.idNotaAvulsa,
    unidadeImovel: notificacao.unidadeImovel,
    nomeCorresponsavel: notificacao.nomeCorresponsavel,
    idDivida: notificacao.idDivida,
    dataVencimento: notificacao.dataVencimento,
    dataInscricao: notificacao.dataInscricao,
    ano: notificacao.ano,
    observacao: notificacao.observacao,
    parcela: notificacao.parcela,
    situacaoDivida: enumerador.converter(notificacao.situacaoDivida),
    numeroInscricao: notificacao.numeroInscricao,
    livro: notificacao.livro,
    apartamentoReferente: notificacao.apartamentoReferente,
    quadraReferente: notificacao.quadraReferente,
    cepReferente: notificacao.cepReferente,
    complementoReferente: notificacao.complementoReferente,
    loteReferente: notificacao.loteReferente,
    inscricaoIncraReferente: notificacao.inscricaoIncraReferente,
    valorCorrecaoAtual: notificacao.valorCorrecaoAtual,
    valorJurosAtual: notificacao.valorJurosAtual,
    valorMultaAtual: notificacao.valorMultaAtual,
    valorSaldoMoedaCorrente: notificacao.valorSaldoMoedaCorrente,
    valorSaldoMoedaOriginal: notificacao.valorSaldoMoedaOriginal,
    valorTotalMoedaCorrente: notificacao.valorTotalMoedaCorrente,
    valorTributoInscritoMoedaCorrente: notificacao.valorTributoInscritoMoedaCorrente,
    valorTributoInscritoMoedaOriginal: notificacao.valorTributoInscritoMoedaOriginal,
    contribuinte: contribuinte,
    inscricaoImobiliaria: inscricaoImobiliaria,
    creditoTributario: creditoTributario,
    bairroReferente: bairroReferente,
    condominioReferente: condominioReferente,
    distritoReferente: distritoReferente,
    localidadeReferente: localidadeReferente,
    logradouroReferente: logradouroReferente,
    loteamentoReferente: loteamentoReferente,
    endereco: enderecoContribuinte,
    telefone: telefoneContribuinte,
    receitas: receitas,
    atividades: atividades,
    servicos: servicos,
    enderecoCorresponsavel: enderecoCorresponsavel,
    descricaoReceitaDiversa: descricaoReceitaDiversa
  ];
  
  fonte.inserirLinha(pagina);
  
}

retornar fonte;