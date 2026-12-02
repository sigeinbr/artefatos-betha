// Importações
enumerador = importar "enumerador";
acrescimos = importar "acrescimos";

dataBase = Datas.hoje();

FonteTributos = Dados.tributos.v2;

// Definição da fonte
esquema = [
  // Contribuinte
  contribuinte: Esquema.objeto([
    codigo: Esquema.inteiro,
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    telefone: Esquema.caracter,
    endereco: Esquema.objeto([
      apartamento: Esquema.caracter,
      bloco: Esquema.caracter,
      complemento: Esquema.caracter,
      cep: Esquema.caracter,
      numero: Esquema.caracter,
      bairro: Esquema.objeto([
        nome: Esquema.caracter
      ]),
      distrito: Esquema.objeto([
        nome: Esquema.caracter
      ]),
      loteamento: Esquema.objeto([
        nome: Esquema.caracter
      ]),
      logradouro: Esquema.objeto([
        codigo: Esquema.inteiro,
        nome: Esquema.caracter,
        tipoLogradouroDescricao: Esquema.caracter
      ]),
      municipio: Esquema.objeto([
        nome: Esquema.caracter,
        estado: Esquema.objeto([
          uf: Esquema.caracter
        ])
      ])
    ])
  ]),

  // Infos do parcelamento
  idParcelamento: Esquema.inteiro,
  nroParcelamento: Esquema.inteiro,
  situacaoParcelamento: enumerador.esquema,
  dtParcelamento: Esquema.data,
  nroProcesso: Esquema.caracter,
  configParcelamento: Esquema.caracter,
  leiAto: Esquema.objeto([
    nroOficial: Esquema.inteiro,
    tipoAto: Esquema.caracter,
    ementa: Esquema.caracter,
    naturezaTextoJurAtos: Esquema.caracter,
    nroDiarioOficial: Esquema.inteiro,
    nroProcesso: Esquema.caracter,
    nroResolucao: Esquema.caracter
  ]),
  dtCancelamento: Esquema.data,
  usuarioCancelamento: Esquema.caracter,
  
  // Infos da parcela
  nroParcela: Esquema.inteiro,
  dtVencimento: Esquema.data,
  situacaoParcela: enumerador.esquema,
  vencido: enumerador.esquema,

  // Valores da parcela
  vlParcela: Esquema.numero,
  vlDesconto: Esquema.numero,
  vlTotalTaxa: Esquema.numero,
  vlJuroFinanciamento: Esquema.numero,
  vlCorrecaoPrefixada: Esquema.numero,
  vlTotalParcela: Esquema.numero,
  
  // Acréscimos por atraso da parcela
  vlCorrecaoAtraso: Esquema.numero,
  vlJuroAtraso: Esquema.numero,
  vlMultaAtraso: Esquema.numero,

  // Valor pago da parcela
  vlPago: Esquema.numero,
  vlDiferencaPagamento: Esquema.numero,
  dtPagamento: Esquema.data,
   
  
  // Taxas do parcelamento
  taxas: Esquema.lista(Esquema.objeto([
    idParcelamento: Esquema.inteiro,
    idCreditoTributario: Esquema.inteiro,
    abreviatura: Esquema.caracter,
    descricao: Esquema.caracter,
    valorTaxa: Esquema.numero
  ])),

  // Composição do parcelamento
  composicoes: Esquema.lista(Esquema.objeto([
    parcelamento: Esquema.objeto([
      id: Esquema.inteiro
    ]),
    debito: Esquema.objeto([
      id: Esquema.inteiro,
      ano: Esquema.inteiro,
      nroParcela: Esquema.inteiro,
      referente: Esquema.objeto([
        codigo: Esquema.caracter,
        tipo: enumerador.esquema
      ])
    ]),
    divida: Esquema.objeto([
      id: Esquema.inteiro,
      codigo: Esquema.inteiro,
      ano: Esquema.inteiro,
      parcela: Esquema.inteiro,
      referente: Esquema.objeto([
        codigo: Esquema.caracter,
        tipo: enumerador.esquema
      ])
    ]),
    receitas: Esquema.objeto([
      id: Esquema.inteiro,
      abreviatura: Esquema.caracter
    ]),
    referente: Esquema.caracter,
    valorReceita: Esquema.numero,
    valorCorrecao: Esquema.numero,
    valorJuro: Esquema.numero,
    valorMulta: Esquema.numero,
    valorDescontoCorrecao: Esquema.numero,
    valorDescontoJuro: Esquema.numero,
    valorDescontoMulta: Esquema.numero,
    valorDescontoReceita: Esquema.numero,
    valorRemissaoReceita: Esquema.numero,
    valorAnistiaReceita: Esquema.numero,
    valorAnistiaCorrecao: Esquema.numero,
    valorAnistiaJuro: Esquema.numero,
    valorAnistiaMulta: Esquema.numero,
    abreviatura: Esquema.caracter
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

/******************************************************************************************/ 
/*                                  MONTAGEM DOS FILTROS                                  */
/******************************************************************************************/ 
/*
idsContribuintesParam = parametros.idsContribuintes.selecionados.join(',');
codigoContribuinteDeParam = parametros.codigoContribuinteDe?.valor;
codigoContribuinteAteParam = parametros.codigoContribuinteAte?.valor;
*/
nroParcelamentoDeParam = parametros.nroParcelamentoDe?.valor;
nroParcelamentoAteParam = parametros.nroParcelamentoAte?.valor;

anoDeParam = parametros.anoDe?.valor;
anoAteParam = parametros.anoAte?.valor;
situacaoParam = parametros.situacao?.valor;
configParcelamentoParam = parametros.configParcelamento?.valor;
idContribuinte = parametros.idContribuinte?.valor;

criterio = '';

se (parametros.codigoContribuinteDe?.valor) {
  criterio += 'parcelamento.contribuinte.codigo >=' + parametros.codigoContribuinteDe?.valor;
}
se (parametros.codigoContribuinteAte?.valor) {
  se (!criterio.vazio()) {
    criterio += ' and '
  }
  criterio += 'parcelamento.contribuinte.codigo <=' + parametros.codigoContribuinteAte?.valor;
}



se (parametros.idContribuinte?.valor) {
   se (!criterio.vazio()) {
    criterio += ' and '
  }
  criterio += "parcelamento.idContribuinte in (" + parametros.idContribuinte?.valor +")";
}


se (parametros.credito?.valor) {
   se (!criterio.vazio()) {
    criterio += ' and '
  }
  criterio += "parcelamento.creditoTributario.id in ($parametros.credito.valor)";
}


se (parametros.dataAcordoInicial?.valor) {
  se (!criterio.vazio()) {
    criterio += ' and '
  }
  criterio += "parcelamento.dtParcelamento >= '" + Datas.formatar(parametros.dataAcordoInicial.valor, "yyyy-MM-dd") + "'";  	
}

se (parametros.dataAcordoFinal?.valor) {
  se (!criterio.vazio()) {
    criterio += ' and '
  }
	criterio +=  "parcelamento.dtParcelamento <= '" + Datas.formatar(parametros.dataAcordoFinal.valor, "yyyy-MM-dd") + "'";   
}

se (parametros.dataCancelamentoInicial?.valor) {
  se (!criterio.vazio()) {
    criterio += ' and '
  }
  criterio += "parcelamento.dtCancelamento >= '" + Datas.formatar(parametros.dataCancelamentoInicial.valor, "yyyy-MM-dd") + "'";  	
}

se (parametros.dataCancelamentoFinal?.valor) {
  se (!criterio.vazio()) {
    criterio += ' and '
  }
	criterio +=  "parcelamento.dtCancelamento <= '" + Datas.formatar(parametros.dataCancelamentoFinal.valor, "yyyy-MM-dd") + "'"
}

se (parametros.dataPagamentoInicial?.valor) {
  se (!criterio.vazio()) {
    criterio += ' and '
  }
  criterio += "dataPagamento >= '" + Datas.formatar(parametros.dataPagamentoInicial.valor, "yyyy-MM-dd") + "'";
  	
}

se (parametros.dataPagamentoFinal?.valor) {
  se (!criterio.vazio()) {
    criterio += ' and '
  }
	criterio +=  "dataPagamento <= '" + Datas.formatar(parametros.dataPagamentoFinal.valor, "yyyy-MM-dd") + "'"   
}

se (parametros.qtdadeParcelasInicial?.valor) {
  criterio += 'parcelamento.qtdParcela >=' + parametros.qtdadeParcelasInicial?.valor;
}
se (parametros.qtdadeParcelasFinal?.valor) {
  se (!criterio.vazio()) {
    criterio += ' and '
  }
  criterio += 'parcelamento.qtdParcela <=' + parametros.qtdadeParcelasFinal?.valor;
}

se (anoDeParam) {
  se (!criterio.vazio()) {
    criterio += ' and ';
  }
  criterio += 'parcelamento.anoParcelamento >=' + anoDeParam;
}
se (anoAteParam) {
  se (!criterio.vazio()) {
    criterio += ' and ';
  }
  criterio += 'parcelamento.anoParcelamento <=' + anoAteParam;
}

se (situacaoParam) {
  se (!criterio.vazio()) {
    criterio += ' and ';
  }
  criterio += "parcelamento.situacao ='" + situacaoParam + "'";
}

se (configParcelamentoParam) {
  se (!criterio.vazio()) {
    criterio += ' and ';
  }
  criterio += "parcelamento.configParcelamento.id in ($configParcelamentoParam)";
}

se (nroParcelamentoDeParam) {
  se (!criterio.vazio()) {
    criterio += ' and ';
  }
  criterio += 'parcelamento.nroParcelamento >=' + nroParcelamentoDeParam;
}
se (nroParcelamentoAteParam) {
  se (!criterio.vazio()) {
    criterio += ' and ';
  }
  criterio += 'parcelamento.nroParcelamento <=' + nroParcelamentoAteParam;
}

/******************************************************************************************/ 
/*                                   BUSCA DAS PARCELAS                                   */
/******************************************************************************************/ 
respostaParcelamentos = FonteTributos.parcelamentos.parcelas.busca(
  criterio: criterio,
).collect { parcelamento -> parcelamento };

// Início relatório
parcelamentos = [];
composicoes = [];
taxas = [];
acrescimo = [];
pagamento = [];
valor = [];
enderecos = [];
telefones = [];
pagamentosDetalhados = [];

idsParcelamentosList = respostaParcelamentos
  .groupBy { parc -> parc.parcelamento.id }
  .collect { idParcelamento, itens -> idParcelamento }
  .collate(200)
  .collect { subList -> subList.join(',') };

se (idsParcelamentosList != nulo && idsParcelamentosList[0]) {

  percorrer (idsParcelamentosList) { ids ->

    criterio = "parcelamento.id in ($ids)";
    
    composicoes += FonteTributos.parcelamentos.composicoes.busca(
      criterio: criterio
    ).collect { comp -> [
      parcelamento: [
        id: comp.parcelamento.id
      ],
      debito: [
        id: comp.debito.id,
        ano: comp.debito.ano,
        nroParcela: comp.debito.nroParcela,
        referente: [
          codigo: comp.debito.referente.codigo,
          tipo: enumerador.converter(comp.debito.referente.tipo)
        ]
      ],
      divida: [
        id: comp.divida.id,
        codigo: comp.divida.codigo,
        ano: comp.divida.ano,
        parcela: comp.divida.parcela,
        referente: [
          codigo: comp.divida.referente.codigo,
          tipo: enumerador.converter(comp.divida.referente.tipo)
        ]
      ],
      receitas: [
        id: comp.receitas.id,
        abreviatura: comp.receitas.abreviatura
      ],
      valorReceita: comp.valorReceita,
      valorCorrecao: comp.valorCorrecao,
      valorJuro: comp.valorJuro,
      valorMulta: comp.valorMulta,
      valorDescontoCorrecao: comp.valorDescontoCorrecao,
      valorDescontoJuro: comp.valorDescontoJuro,
      valorDescontoMulta: comp.valorDescontoMulta,
      valorDescontoReceita: comp.valorDescontoReceita,
      valorRemissaoReceita: comp.valorRemissaoReceita,
      valorAnistiaReceita: comp.valorAnistiaReceita,
      valorAnistiaCorrecao: comp.valorAnistiaCorrecao,
      valorAnistiaJuro: comp.valorAnistiaJuro,
      valorAnistiaMulta: comp.valorAnistiaMulta,
      ano: comp.ano,
      abreviatura: comp.abreviatura
    ] };
    
    taxas += FonteTributos.parcelamentos.taxas.busca(
      criterio: criterio
    ).collect { tx -> tx };
      
    pagamentosDetalhados += FonteTributos.pagamentos.busca(
      criterio: "parcela.parcelamento.id in ($ids) and dataHoraEstorno is null"
    ).collect { pagto -> pagto };

  }
}


idsParcelamentosAbertos = respostaParcelamentos.findAll { parcela ->
  return enumerador.converter(parcela.situacao).valor == 'ABERTO' && 
    Datas.diferencaDias(parcela.dtVencimento, parcela.dtQuitacao) > 0 
}.groupBy { parc -> parc.parcelamento.id }.collect { idParcelamento, itens -> idParcelamento };

acrescimosParcelamento = [];
percorrer(idsParcelamentosAbertos.collate(20)) { item ->
  acrescimosParcelamento += acrescimos.calcular('parcelamentos', item);
}

percorrer(respostaParcelamentos) { parcela ->

  situacaoParcela = enumerador.converter(parcela.situacao);

  vencido = Datas.diferencaDias(parcela.dtVencimento, parcela.dtQuitacao) > 0 ? 
    [ valor: 'SIM', descricao: 'Sim' ] : [ valor: 'NAO', descricao: 'Não' ];

  acrescimo = [];
  se (situacaoParcela.valor == 'ABERTO' && vencido.valor == 'SIM') {
    acrescimo = acrescimosParcelamento.find { it.id == parcela.id };
  }

  desconto = 0;
  correcao = 0;
  juros = 0;
  multa = 0;
  valorPago = 0;
  valorDiferenca = 0;
  dtPagamento = Datas.data(1900, 1, 1);

  pagamentos = pagamentosDetalhados.findAll { it.parcela.id == parcela.id };

  se (pagamentos[0]) {
    pagamentos?.each { pg ->
      valorPago += pg?.valorPago;
      valorDiferenca += pg?.valorDiferenca;      
      se (Datas.diferencaDias(dtPagamento, pg?.dataPagamento) > 0) {
        dtPagamento = pg?.dataPagamento;
      }
      desconto = pg?.parcela?.vlDesconto ?: 0;
    }
  } senao {
    desconto = parcela.vlDesconto ?: 0;
    correcao = acrescimo?.correcao ?: 0;
    juros = acrescimo?.juro ?: 0;
    multa = acrescimo?.multa ?: 0;
  }

  endereco = enderecos.find { it.idContribuinte == parcela.parcelamento.contribuinte.id };

  se (!endereco) {
    retornoEndereco = FonteTributos.contribuinte.enderecos.busca(
      parametros: [ idContribuinte: parcela.parcelamento.contribuinte.id ], 
      criterio: "principal = 'SIM'",
      primeiro: true
    );
    endereco = (retornoEndereco ?: [ idContribuinte: parcela.parcelamento.contribuinte.id ]);
    enderecos << endereco;
  }
  
  telefone = telefones.find { it.idContribuinte == parcela.parcelamento.contribuinte.id };

  se (!telefone) {
    retornoTelefone = FonteTributos.contribuinte.telefones.busca(
      parametros: [ idContribuinte: parcela.parcelamento.contribuinte.id ],
      criterio: "principal = 'SIM'",
      primeiro: true
    );
    telefone = (retornoTelefone ?: [ idContribuinte: parcela.parcelamento.contribuinte.id ]);
    telefones << telefone;
  }

  taxasParcela = [];
  totalJuroFin = respostaParcelamentos.findAll { it.parcelamento.id == parcela.parcelamento.id }.inject(0) { sum, parc -> sum + parc.vlJuroFinanciamento };
  se (totalJuroFin > 0) {
    taxasParcela << [
      abreviatura: 'JUR-FIN',
      valorTaxa: totalJuroFin
    ];
  }
  totalCorrPrefix = respostaParcelamentos.findAll { it.parcelamento.id == parcela.parcelamento.id }.inject(0) { sum, parc -> sum + parc.vlCorrecaoPrefixada };
  se (totalCorrPrefix > 0) {
    taxasParcela << [
      abreviatura: 'COR-PREF',
      valorTaxa: totalCorrPrefix
    ];
  }
  taxasParcela += taxas.findAll { it.idParcelamento == parcela.parcelamento.id }

  parcelamento = [
    // Contribuinte
    contribuinte: [
      codigo: parcela.parcelamento.contribuinte.codigo,
      nome: parcela.parcelamento.contribuinte.nome,
      cpfCnpj: parcela.parcelamento.contribuinte.cpfCnpj,
      telefone: telefone?.numero ?: '',
      endereco: endereco
    ],

    // Infos do parcelamento
    idParcelamento: parcela.parcelamento.id,
    nroParcelamento: parcela.parcelamento.nroParcelamento,
    situacaoParcelamento: enumerador.converter(parcela.parcelamento.situacao),
    dtParcelamento: parcela.parcelamento.dhParcelamento,
    nroProcesso: parcela.parcelamento.nroProcesso,
    configParcelamento: parcela.parcelamento.configParcelamento.descricao,
    leiAto: [
      nroOficial: parcela.parcelamento.configParcelamento.ato.nroOficial,
      tipoAto: parcela.parcelamento.configParcelamento.ato.tipoAto.descricao,
      ementa: parcela.parcelamento.configParcelamento.ato.ementa,
      naturezaTextoJurAtos: parcela.parcelamento.configParcelamento.ato.naturezaTextoJurAtos.descricao,
      nroDiarioOficial: parcela.parcelamento.configParcelamento.ato.nroDiarioOficial,
      nroProcesso: parcela.parcelamento.configParcelamento.ato.nroProcesso,
      nroResolucao: parcela.parcelamento.configParcelamento.ato.nroResolucao
    ],
    dtCancelamento: Datas.diferencaDias(Datas.data(2000, 1, 1), parcela.parcelamento.dtCancelamento) > 0 ? parcela.parcelamento.dtCancelamento : nulo,
    usuarioCancelamento: parcela.parcelamento.usuarioCancelamento,

    // Infos da parcela
    nroParcela: parcela.nroParcela,
    dtVencimento: parcela.dtVencimento,
    situacaoParcela: enumerador.converter(situacaoParcela),
    vencido: vencido,
    
    // Valores da parcela
    vlParcela: parcela.vlParcela,
    vlDesconto: desconto,
    vlTotalTaxa: parcela.vlTotalTaxa,
    vlJuroFinanciamento: parcela.vlJuroFinanciamento,
    vlCorrecaoPrefixada: parcela.vlCorrecaoPrefixada,
    vlTotalParcela: (
      parcela.vlParcela -
      desconto +
      (parcela.vlTotalTaxa ?: 0) +
      (parcela.vlJuroFinanciamento ?: 0) +
      (parcela.vlCorrecaoPrefixada ?: 0) +
      correcao +
      juros +
      multa
    ),

    // Acréscimos por atraso da parcela
    vlCorrecaoAtraso: correcao,
    vlJuroAtraso: juros,
    vlMultaAtraso: multa,

    // Valor pago da parcela
    vlPago: valorPago,
    vlDiferencaPagamento: valorDiferenca,
    
    dtPagamento: Datas.diferencaDias(Datas.data(1900, 1, 1), dtPagamento) > 0 ? dtPagamento : nulo,
    taxas: taxasParcela,
    composicoes: composicoes.findAll { it.parcelamento.id == parcela.parcelamento.id }
  ];

  fonte.inserirLinha(parcelamento);

}

retornar fonte;
