//ESQUEMA    <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<

esquema = [  
  tipo: Esquema.caracter,
  valorTributo: Esquema.numero,
  valorCorrecao: Esquema.numero,
  valorJuros: Esquema.numero,
  valorMulta: Esquema.numero,
  valorTaxas: Esquema.numero,
  valorTotal: Esquema.numero  
];

fonte = Dados.dinamico.v2.novo(esquema);

//PARAMETROS <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<

p_ano = parametros.ano?.valor?:nulo;
p_vencimento = parametros.vencimento?.valor?:nulo;
p_tipo = parametros.tipo?.selecionado?.valor?:nulo;
p_credito = parametros.credito?.selecionado?.valor?:nulo;

//DEBITOS <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<
se(p_tipo == nulo || p_tipo == "DEBITO"){
  valorTributo = 0
  valorCorrecao = 0
  valorJuros = 0
  valorMulta = 0
  valorTaxas = 0
  valorTotal = 0 
  
  listaIdDebitos = []
  criterioDebito = Criterio.onde('situacao').igual('ABERTO').e('ano').igual(p_ano).e('dtVencimento').menorOuIgualQue(p_vencimento?.formatar("yyyy-MM-dd")).e('idCredito').igual(p_credito?.toInteger())
  debitos = Dados.tributos.v2.debitos.busca(criterio:criterioDebito)
  percorrer (debitos) { dd ->
    listaIdDebitos << dd.id 
  }
  
  percorrer(listaIdDebitos.collate(200)){ db ->
    acr = Dados.tributos.v2.acrescimos.debitos.calcula(parametros:["debitos":db.join("-")])   
    percorrer (acr) { a->
      valorTributo += a.valor
      valorCorrecao += a.correcao
      valorJuros += a.juro
      valorMulta += a.multa
      valorTaxas += 0
      valorTotal += a.total
    }
  }
  
  linha = [
    tipo: "Débitos",
    valorTributo:valorTributo,
    valorCorrecao:valorCorrecao,
    valorJuros:valorJuros,
    valorMulta:valorMulta,
    valorTaxas:valorTaxas,
    valorTotal:valorTotal
  ];
  fonte.inserirLinha(linha);
  imprimir linha
}
//DIVIDAS <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<
se(p_tipo == nulo || p_tipo == "DIVIDA"){
  valorTributo = 0
  valorCorrecao = 0
  valorJuros = 0
  valorMulta = 0
  valorTaxas = 0
  valorTotal = 0 
  
  listaIdDividas = []
  criterioDivida = Criterio.onde('situacao').igual('ABERTO').e('ano').igual(p_ano).e('dataVencimento').menorOuIgualQue(p_vencimento?.formatar("yyyy-MM-dd")).e('creditoTributario.id').igual(p_credito?.toInteger())
  dadosDividas = Dados.tributos.v2.dividas.comAcrescimo.busca(criterio: criterioDivida)
  percorrer (dadosDividas) { a->
    valorTributo += a.acrescimos.sum{it.valorDevido}
    valorCorrecao += a.acrescimos.sum{it.correcao}
    valorJuros += a.acrescimos.sum{it.juro}
    valorMulta += a.acrescimos.sum{it.multa}
    valorTaxas += 0
    valorTotal += a.acrescimos.sum{it.valorDevido + it.juro + it.correcao + it.multa}
  }
  
  linha = [
    tipo: "Dívidas",
    valorTributo:valorTributo,
    valorCorrecao:valorCorrecao,
    valorJuros:valorJuros,
    valorMulta:valorMulta,
    valorTaxas:valorTaxas,
    valorTotal:valorTotal
  ];
  fonte.inserirLinha(linha);
  imprimir linha
}
// PARCELAMENTOS <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<
se(p_tipo == nulo || p_tipo == "PARCELAMENTO"){
  valorTributo = 0
  valorCorrecao = 0
  valorJuros = 0
  valorMulta = 0
  valorTaxas = 0
  valorTotal = 0 
  
  criterioParcelamento = Criterio.onde('parcelamento.situacao').igual('ABERTO').e('parcelamento.anoParcelamento').igual(p_ano).e('parcelamento.creditoTributario.id').igual(p_credito)
  
  listaParcIds = Dados.tributos.v2.parcelamentos.composicoes.busca(criterio: criterioParcelamento).collect{it.parcelamento.id}.unique()
  percorrer(listaParcIds){ lp ->   
    acr = Dados.tributos.v2.acrescimos.parcelamentos.calcula(parametros:["parcelamentos":lp])    
    percorrer (acr) { a->     
      valorTributo += a.valor
      valorCorrecao += a.correcao
      valorJuros += a.juro
      valorMulta += a.multa
      valorTaxas += a.taxas
      valorTotal += a.total
    }
  }
  
  linha = [
    tipo: "Parcelamentos",
    valorTributo:valorTributo,
    valorCorrecao:valorCorrecao,
    valorJuros:valorJuros,
    valorMulta:valorMulta,
    valorTaxas:valorTaxas,
    valorTotal:valorTotal
  ];
  imprimir linha
  fonte.inserirLinha(linha);
}
retornar fonte;