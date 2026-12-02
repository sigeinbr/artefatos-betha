FONTE_TRIBUTOS = Dados.tributos.v2;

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

esquema_credito = Esquema.objeto([
  abreviatura: Esquema.caracter,
  descricao: Esquema.caracter
]);

esquema_ato = Esquema.objeto([
  nroOficial: Esquema.inteiro,
  tipoAto: Esquema.caracter,
  ementa: Esquema.caracter,
  naturezaTextoJurAtos: Esquema.objeto([
    descricao: Esquema.caracter
  ]),
  dtCriacao: Esquema.data,
  dtVigorar: Esquema.data,
  dtPublicacao: Esquema.data,
  dtResolucao: Esquema.data,
  nroDiarioOficial: Esquema.inteiro,
  nroProcesso: Esquema.caracter,
  nroResolucao: Esquema.caracter,
  cpfResponsavel: Esquema.caracter,
  nmResponsavel: Esquema.caracter
]);

esquema_receitas = Esquema.lista(Esquema.objeto([
  receita: Esquema.objeto([
    descricao: Esquema.caracter,
    abreviatura: Esquema.caracter,
    classificacao: enumerador.esquema,
    inscDividaAtiva: enumerador.esquema,
    codigoTCE: Esquema.caracter
  ]),
  valorTributoReceitaLancamento: Esquema.numero,
  valorCorrecaoReceitaLancamento: Esquema.numero,
  valorJurosReceitaLancamento: Esquema.numero,
  valorMultaReceitaLancamento: Esquema.numero,
  valorTributoReceitaParcela: Esquema.numero,
  valorCorrecaoReceitaParcela: Esquema.numero,
  valorJurosReceitaParcela: Esquema.numero,
  valorMultaReceitaParcela: Esquema.numero,
  valorTotalReceitaParcela: Esquema.numero
]));

esquema_debitos = Esquema.lista(Esquema.objeto([
  idGuia: Esquema.inteiro,
  dataVencimento: Esquema.data,
  parcela: Esquema.inteiro,
  situacaoParcela: enumerador.esquema,
  configGeracaoParcelas: Esquema.objeto([
    codigo: Esquema.inteiro,
    titulo: Esquema.caracter,
    descricao: Esquema.caracter,
    acaoVencimentoFeriado: enumerador.esquema,
    ato: esquema_ato,
    atoDesconto: esquema_ato,
    configuracoesParcelas: Esquema.objeto([
      ano: Esquema.inteiro,
      creditoTributario: esquema_credito
    ]),
    dataVencimento: Esquema.data,
    intervaloVencimento: enumerador.esquema,
    quantidadeDiasMeses: Esquema.inteiro,
    quantidadeParcelas: Esquema.inteiro,
    tipoConfiguracao: enumerador.esquema,
    tipoDescricao: enumerador.esquema
  ]),
  valorTributoParcela: Esquema.numero,
  valorCorrecaoParcela: Esquema.numero,
  valorJurosParcela: Esquema.numero,
  valorMultaParcela: Esquema.numero,
  valorTotalParcela: Esquema.numero,
  receitas: esquema_receitas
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
    tipoPessoa: enumerador.esquema
  ]),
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
  creditoTributario: esquema_credito,
  idLancamento: Esquema.inteiro,
  situacaoLancamento: enumerador.esquema,
  lancamentoComplementar: enumerador.esquema,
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
  valorTributoLancamento: Esquema.numero,
  valorCorrecaoLancamento: Esquema.numero,
  valorJurosLancamento: Esquema.numero,
  valorMultaLancamento: Esquema.numero,
  endereco: esquema_endereco,
  telefone: esquema_telefone,
  atividades: esquema_atividades,
  servicos: esquema_servicos,
  debitos: esquema_debitos
];

fonte = Dados.dinamico.v2.novo(esquema_geral);

/*****************************************************************************************************/
/*                        INFORMAÇÕES DA NOTIFICAÇÃO A NÍVEL DE LANÇAMENTO                           */
/*****************************************************************************************************/

subLote = parametros.subLote?.valor;

respostaNotificacaoDebitos = FONTE_TRIBUTOS.notificacoesDebitos.subLote.busca(campos:"observacao",parametros: [subLote: subLote]);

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

notificacaoLancamento = respostaNotificacaoDebitos.first();

imprimir notificacaoLancamento

se (notificacaoLancamento.contribuinte) {
  contribuinte = [
    codigo: notificacaoLancamento.contribuinte.codigo,
    nome: notificacaoLancamento.contribuinte.nome,
    cpfCnpj: notificacaoLancamento.contribuinte.cpfCnpj,
    inscricaoMunicipal: notificacaoLancamento.contribuinte.inscricaoMunicipal,
    nomeFantasia: notificacaoLancamento.contribuinte.nomeFantasia,
    site: notificacaoLancamento.contribuinte.site,
    situacao: enumerador.converter(notificacaoLancamento.contribuinte.situacao),
    tipoPessoa: notificacaoLancamento.contribuinte.tipoPessoa
  ];
}

se (notificacaoLancamento.inscricaoImobiliaria) {
  inscricaoImobiliaria = notificacaoLancamento.inscricaoImobiliaria;
}

se (notificacaoLancamento.creditoTributario) {
  creditoTributario = [
    abreviatura: notificacaoLancamento.creditoTributario.abreviatura,
    descricao: notificacaoLancamento.creditoTributario.descricao
  ];
}

se (notificacaoLancamento.bairroReferente) {
  bairroReferente = [
    nome: notificacaoLancamento.bairroReferente.nome
  ];
}

se (notificacaoLancamento.condominioReferente) {
  condominioReferente = [
    tipoCondominio: notificacaoLancamento.condominioReferente.tipoCondominio,
    nome: notificacaoLancamento.condominioReferente.nome
  ];
}

se (notificacaoLancamento.distritoReferente) {
  distritoReferente = [
    nome: notificacaoLancamento.distritoReferente.nome
  ];
}

se (notificacaoLancamento.localidadeReferente) {
  localidadeReferenteDistrito = nulo;
  localidadeReferenteMunicipio = nulo;
  
  se (notificacaoLancamento.localidadeReferente.distrito) {
    localidadeReferenteDistrito = [
      nome: notificacaoLancamento.localidadeReferente.distrito.nome
    ];
  }
  
  se (notificacaoLancamento.localidadeReferente.municipio) {
    localidadeReferenteMunicipio = [
      nome: notificacaoLancamento.localidadeReferente.municipio.nome
    ];
  }
  
  localidadeReferente = [
    descricao: notificacaoLancamento.localidadeReferente.descricao,
    distrito: localidadeReferenteDistrito,
    municipio: localidadeReferenteMunicipio
  ];
}

se (notificacaoLancamento.logradouroReferente) {
  logradouroReferente = [
    nome: notificacaoLancamento.logradouroReferente.nome,
    tipoLogradouroDescricao: notificacaoLancamento.logradouroReferente.tipoLogradouroDescricao
  ];
}

se (notificacaoLancamento.loteamentoReferente) {
  loteamentoReferente = [
    nome: notificacaoLancamento.loteamentoReferente.nome
  ];
}

/***************************************************************************************************/
/*                                         ATIVIDADES                                              */
/***************************************************************************************************/
atividades = [];

// --> REMOVIDO POR PERFORMANCE E NÃO UTILIZAÇÃO NO DOCUMENTO PADRÃO
/*
respostaAtividades = FONTE_TRIBUTOS.notificacaoDebito.atividades.busca(
  parametros: [ idDebito: notificacaoLancamento.idGuia ]);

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
/*                                          SERVIÇOS                                               */
/***************************************************************************************************/
servicos = [];

// --> REMOVIDO POR PERFORMANCE E NÃO UTILIZAÇÃO NO DOCUMENTO PADRÃO
/*
respostaServicos = FONTE_TRIBUTOS.notificacaoDebito.servicos.busca(
  parametros: [ idDebito: notificacaoLancamento.idGuia ]);

servicos = [];
percorrer (respostaServicos) {
  servico = [
    itemLista: item.servico?.itemLista,
    descricao: item.servico?.descricao
  ];
  servicos << servico;
}
*/

/***************************************************************************************************/
/*                                   ENDEREÇO DO CONTRIBUINTE                                      */
/***************************************************************************************************/

respostaEndereco = FONTE_TRIBUTOS.contribuinte.enderecos.busca(
  parametros: [ idContribuinte: notificacaoLancamento.contribuinte.id ], 
  criterio: "principal = 'SIM'", 
  primeiro: true);

enderecoContribuinte = nulo;
se (respostaEndereco) {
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
/*                                   TELEFONE DO CONTRIBUINTE                                      */
/***************************************************************************************************/

respostaTelefone = FONTE_TRIBUTOS.contribuinte.telefones.busca(
  parametros: [ idContribuinte: notificacaoLancamento.contribuinte.id ], 
  criterio: "principal = 'SIM'", 
  primeiro: true);

telefoneContribuinte = nulo;
se (respostaTelefone) {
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
/*                                  ENDEREÇO DO CORRESPONSAVEL                                     */
/***************************************************************************************************/

enderecoCorresponsavel = nulo;
se (notificacaoLancamento.idCorresponsavel) {
  respostaCorresponsavel = FONTE_TRIBUTOS.contribuinte.enderecos.busca(
    parametros: [ idContribuinte: notificacaoLancamento.idCorresponsavel ], 
    criterio: "principal = 'SIM'", 
    primeiro: true);
  
  se (respostaCorresponsavel) {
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
/*                       LISTAGEM DE DÉBITOS DO LANÇAMENTO DA NOTIFICAÇÃO                          */
/***************************************************************************************************/

debitos = [];

percorrer(respostaNotificacaoDebitos) { notificacaoDebito ->
  
  configGeracaoParcelas = nulo;
  observacao = notificacaoDebito.observacao
  
  
  se (notificacaoDebito.configGeracaoParcelas) {
    configGeracaoParcelasAto = nulo;
    configGeracaoParcelasAtoDesconto = nulo;
    configuracoesParcelas = nulo;
    
    se (notificacaoDebito.configGeracaoParcelas.ato) {
      naturezaTextoJurAtos = nulo;
      se (notificacaoDebito.configGeracaoParcelas.ato.naturezaTextoJurAtos) {
        naturezaTextoJurAtos = [
          descricao: notificacaoDebito.configGeracaoParcelas.ato.naturezaTextoJurAtos.descricao
        ];
      }
      configGeracaoParcelasAto = [
        nroOficial: notificacaoDebito.configGeracaoParcelas.ato.nroOficial,
        tipoAto: notificacaoDebito.configGeracaoParcelas.ato.tipoAto,
        ementa: notificacaoDebito.configGeracaoParcelas.ato.ementa,
        dtCriacao: notificacaoDebito.configGeracaoParcelas.ato.dtCriacao,
        dtVigorar: notificacaoDebito.configGeracaoParcelas.ato.dtVigorar,
        dtPublicacao: notificacaoDebito.configGeracaoParcelas.ato.dtPublicacao,
        dtResolucao: notificacaoDebito.configGeracaoParcelas.ato.dtResolucao,
        nroDiarioOficial: notificacaoDebito.configGeracaoParcelas.ato.nroDiarioOficial,
        nroProcesso: notificacaoDebito.configGeracaoParcelas.ato.nroProcesso,
        nroResolucao: notificacaoDebito.configGeracaoParcelas.ato.nroResolucao,
        cpfResponsavel: notificacaoDebito.configGeracaoParcelas.ato.cpfResponsavel,
        nmResponsavel: notificacaoDebito.configGeracaoParcelas.ato.nmResponsavel,
        naturezaTextoJurAtos: naturezaTextoJurAtos
      ];
    }
    
    se (notificacaoDebito.configGeracaoParcelas.atoDesconto) {
      naturezaTextoJurAtos = nulo;
      se (notificacaoDebito.configGeracaoParcelas.atoDesconto.naturezaTextoJurAtos) {
        naturezaTextoJurAtos = [
          descricao: notificacaoDebito.configGeracaoParcelas.atoDesconto.naturezaTextoJurAtos.descricao
        ];
      }
      atoDesconto = [
        nroOficial: notificacaoDebito.configGeracaoParcelas.atoDesconto.nroOficial,
        tipoAto: notificacaoDebito.configGeracaoParcelas.atoDesconto.tipoAto,
        ementa: notificacaoDebito.configGeracaoParcelas.atoDesconto.ementa,
        dtCriacao: notificacaoDebito.configGeracaoParcelas.atoDesconto.dtCriacao,
        dtVigorar: notificacaoDebito.configGeracaoParcelas.atoDesconto.dtVigorar,
        dtPublicacao: notificacaoDebito.configGeracaoParcelas.atoDesconto.dtPublicacao,
        dtResolucao: notificacaoDebito.configGeracaoParcelas.atoDesconto.dtResolucao,
        nroDiarioOficial: notificacaoDebito.configGeracaoParcelas.atoDesconto.nroDiarioOficial,
        nroProcesso: notificacaoDebito.configGeracaoParcelas.atoDesconto.nroProcesso,
        nroResolucao: notificacaoDebito.configGeracaoParcelas.atoDesconto.nroResolucao,
        cpfResponsavel: notificacaoDebito.configGeracaoParcelas.atoDesconto.cpfResponsavel,
        nmResponsavel: notificacaoDebito.configGeracaoParcelas.atoDesconto.nmResponsavel,
        naturezaTextoJurAtos: naturezaTextoJurAtos
      ];
    }
    
    se (notificacaoDebito.configGeracaoParcelas.configuracoesParcelas) {
      configuracoesParcelasCreditoTributario = nulo;
      se (notificacaoDebito.configGeracaoParcelas.configuracoesParcelas.creditoTributario) {
        configuracoesParcelasCreditoTributario = [
          abreviatura: notificacaoDebito.configGeracaoParcelas.configuracoesParcelas.creditoTributario.abreviatura,
          descricao: notificacaoDebito.configGeracaoParcelas.configuracoesParcelas.creditoTributario.descricao
        ];
      }
      configuracoesParcelas = [
        ano: notificacaoDebito.configGeracaoParcelas.configuracoesParcelas.ano,
        creditoTributario: configuracoesParcelasCreditoTributario
      ];
    }
    
    configGeracaoParcelas = [
      codigo: notificacaoDebito.configGeracaoParcelas.codigo,
      titulo: notificacaoDebito.configGeracaoParcelas.titulo,
      descricao: notificacaoDebito.configGeracaoParcelas.descricao,
      acaoVencimentoFeriado: notificacaoDebito.configGeracaoParcelas.acaoVencimentoFeriado,
      dataVencimento: notificacaoDebito.configGeracaoParcelas.dataVencimento,
      intervaloVencimento: notificacaoDebito.configGeracaoParcelas.intervaloVencimento,
      quantidadeDiasMeses: notificacaoDebito.configGeracaoParcelas.quantidadeDiasMeses,
      quantidadeParcelas: notificacaoDebito.configGeracaoParcelas.quantidadeParcelas,
      tipoConfiguracao: notificacaoDebito.configGeracaoParcelas.tipoConfiguracao,
      tipoDescricao: notificacaoDebito.configGeracaoParcelas.tipoDescricao,
      ato: configGeracaoParcelasAto,
      atoDesconto: configGeracaoParcelasAtoDesconto,
      configuracoesParcelas: configuracoesParcelas
    ];
  }
  
  /***************************************************************************************************/
  /*                                     RECEITAS DO DÉBITO                                          */
  /***************************************************************************************************/
  
  respostaReceitas = FONTE_TRIBUTOS.notificacaoDebito.receitas.busca(
    parametros: [ idDebito: notificacaoDebito.idGuia ]);
  
  receitas = [];
  percorrer (respostaReceitas) {
    
    receita = [
      receita: item.receita,
      valorTributoReceitaLancamento: item.valorTributoReceitaLancamento,
      valorCorrecaoReceitaLancamento: item.valorCorrecaoReceitaLancamento,
      valorJurosReceitaLancamento: item.valorJurosReceitaLancamento,
      valorMultaReceitaLancamento: item.valorMultaReceitaLancamento,
      valorTributoReceitaParcela: item.valorTributoReceitaParcela,
      valorCorrecaoReceitaParcela: item.valorCorrecaoReceitaParcela,
      valorJurosReceitaParcela: item.valorJurosReceitaParcela,
      valorMultaReceitaParcela: item.valorMultaReceitaParcela,
      valorTotalReceitaParcela: item.valorTotalReceitaParcela
    ];
    receitas << receita;
  }
  
  //imprimir notificacaoDebito;
  
  debito = [
    idGuia: notificacaoDebito.idGuia,
    dataVencimento: notificacaoDebito.dataVencimento,
    parcela: notificacaoDebito.parcela,
    situacaoParcela: enumerador.converter(notificacaoDebito.situacaoParcela),
    configGeracaoParcelas: configGeracaoParcelas,
    valorTributoParcela: notificacaoDebito.valorTributoParcela,
    valorCorrecaoParcela: notificacaoDebito.valorCorrecaoParcela,
    valorJurosParcela: notificacaoDebito.valorJurosParcela,
    valorMultaParcela: notificacaoDebito.valorMultaParcela,
    valorTotalParcela: notificacaoDebito.valorTotalParcela,
    receitas: receitas
  ];
  
  debitos << debito;
}

/***************************************************************************************************/
/*                             INFORMAÇÕES ENVIADAS PARA O RELATÓRIO                               */
/***************************************************************************************************/

pagina = [
  nroDocumento: parametros.nroDocumento?.valor,
  idImovel: notificacaoLancamento.idImovel,
  idEconomico: notificacaoLancamento.idEconomico,
  idReceitaDiversa: notificacaoLancamento.idReceitaDiversa,
  idContribuicaoMelhoria: notificacaoLancamento.idContribuicaoMelhoria,
  idTransferenciaImovel: notificacaoLancamento.idTransferenciaImovel,
  idNotaAvulsa: notificacaoLancamento.idNotaAvulsa,
  unidadeImovel: notificacaoLancamento.unidadeImovel,
  nomeCorresponsavel: notificacaoLancamento.nomeCorresponsavel,
  idLancamento: notificacaoLancamento.idLancamento,
  situacaoLancamento: enumerador.converter(notificacaoLancamento.situacaoLancamento),
  lancamentoComplementar: notificacaoLancamento.lancamentoComplementar,
  apartamentoReferente: notificacaoLancamento.apartamentoReferente,
  quadraReferente: notificacaoLancamento.quadraReferente,
  cepReferente: notificacaoLancamento.cepReferente,
  complementoReferente: notificacaoLancamento.complementoReferente,
  loteReferente: notificacaoLancamento.loteReferente,
  inscricaoIncraReferente: notificacaoLancamento.inscricaoIncraReferente,
  valorTributoLancamento: notificacaoLancamento.valorTributoLancamento,
  valorCorrecaoLancamento: notificacaoLancamento.valorCorrecaoLancamento,
  valorJurosLancamento: notificacaoLancamento.valorJurosLancamento,
  valorMultaLancamento: notificacaoLancamento.valorMultaLancamento,
  observacao: notificacaoLancamento.observacao,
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
  atividades: atividades,
  servicos: servicos,
  enderecoCorresponsavel: enderecoCorresponsavel,
  debitos: debitos.sort{(it.configGeracaoParcelas?.id?:0) + '_' + it.parcela}
];
//imprimir pagina
fonte.inserirLinha(pagina);

retornar fonte;
