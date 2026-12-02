esquema = [
  credito: Esquema.caracter,
  vlLancado: Esquema.numero,
  vlPago: Esquema.numero,
  percentualPago: Esquema.numero,
  ano: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

mapaCreditos = [:]

creditos = Dados.tributos.v2.creditosTributarios.busca()
percorrer (creditos) { c ->
  mapaCreditos[c.id] = "$c.abreviatura - $c.descricao"
}

mapaCreditos.each{ k,v ->
  
  vlPago = 0
  vlLancado = 0
  
  lancamentos = Dados.tributos.v2.debitos.busca(criterio: "idCredito = $k and ano = $parametros.ano.valor and situacao in ('ABERTO','PAGA','INSCRITA','PARCELADA','PAGA_PARCELAMENTO')")
  percorrer(lancamentos){ l ->
    vlPago += Dados.tributos.v2.pagamentos.busca(criterio: "debito.id = $l.id").collect{it.valorPago}.sum()?:0
    vlLancado += l.vlLancado
  }
  
  se(vlLancado > 0){   
    
    percentualPago = (vlPago * 100) / (vlLancado)  
    
    linha = [
      credito: v,
      vlLancado:  Numeros.arredonda(vlLancado,2),
      vlPago: Numeros.arredonda(vlPago,2),
      percentualPago:  Numeros.arredonda(percentualPago,2),
      ano: parametros.ano.valor
    ];
    imprimir linha
    fonte.inserirLinha(linha)
  }
}
retornar fonte;