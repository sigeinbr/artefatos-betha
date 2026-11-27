esquema = [
  saldoAnterior: Esquema.numero,
  tipoMovimento: Esquema.caracter,
  classificNatureza: Esquema.caracter,
  valorTotal: Esquema.numero,
  somaTotal: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema);

// Parâmetros
pAlmoxarifado = parametros.almoxarifado.selecionado.valor;
pData_Inicial = parametros.data_inicial?.valor?:nulo;
pData_Final = parametros.data_final?.valor?:nulo;
pSaldo_Anterior = parametros.saldo_anterior?.valor?:0;
saldoAnterior = 0;
somaTotal = 0;

if(pData_Inicial) { 
  parametroDhInicio = Datas.dataHora(pData_Inicial.ano, pData_Inicial.mes, pData_Inicial.dia, 00, 00);
}

if(pData_Final) { 
  parametroDhFinal = Datas.dataHora(pData_Final.ano, pData_Final.mes, pData_Final.dia, 23, 59);
}

criterioSaldoAnterior = "almoxarifado.id = $pAlmoxarifado";
criteriosMovimento = "almoxarifado.id = $pAlmoxarifado";

if(pData_Inicial) { 
  criteriosMovimento += " and dataHoraMovimento >= '" + parametroDhInicio.formatar('yyyy-MM-dd HH:mm:ss') + "'";
  criterioSaldoAnterior += " and dataHoraMovimento <= '" + parametroDhInicio.formatar('yyyy-MM-dd HH:mm:ss') + "'";
}

if(pData_Final) { 
  criteriosMovimento += " and dataHoraMovimento <= '" + parametroDhFinal.formatar('yyyy-MM-dd HH:mm:ss') + "'";
}

fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
dadosSaldoAnterior = fonteMovimentoAlmoxarifado.busca(criterio: criterioSaldoAnterior, campos: "tipoMovimento, valorTotalMovimento")

percorrer (dadosSaldoAnterior) { s ->
  
  tipoMovimento = s.tipoMovimento?:"";
  valorMovimento = s.valorTotalMovimento?:0;
  
  if(!pSaldo_Anterior){ 
    if(tipoMovimento == 'ENTRADA'){ 
      saldoAnterior += valorMovimento;
    }else{
      saldoAnterior += valorMovimento * -1;        
    }
  }else{
    saldoAnterior = pSaldo_Anterior;
  }
  /*imprimir "tipo movimento -- $tipoMovimento"
imprimir "valorMovimento -- $valorMovimento"
imprimir "pSaldo_Anterior -- $pSaldo_Anterior"*/
}

mapaTipo = [:]

fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
dadosMovimentoAlmoxarifado = fonteMovimentoAlmoxarifado.busca(criterio: criteriosMovimento, campos: "entradaMaterial(naturezaMovimentacao(descricao)), saidaMaterial(naturezaMovimentacao(descricao)), tipoMovimento, valorTotalMovimento")

percorrer (dadosMovimentoAlmoxarifado) { m ->
  
  tipoMovimento = m.tipoMovimento?:"";
  classificNaturezaEntrada = m.entradaMaterial?.naturezaMovimentacao?.descricao?:"";
  classificNaturezaSaida = m.saidaMaterial?.naturezaMovimentacao?.descricao?:"";
  valorTotal = m.valorTotalMovimento?:0;
  
  tipo = [tipoMovimento: m.tipoMovimento,
          natureza: classificNaturezaEntrada?:classificNaturezaSaida];
  
  if(mapaTipo[tipo]){
    mapaTipo[tipo] = [
      tipoMovimento: tipoMovimento,
      classificNatureza: tipo.natureza,
      valorTotal: mapaTipo[tipo].valorTotal + valorTotal
    ];
  } else {
    mapaTipo[tipo] = [
      tipoMovimento: tipoMovimento,
      classificNatureza: tipo.natureza,
      valorTotal: valorTotal
    ];
  }
}

mapaTipo.each { k, v ->
  
  if(v.tipoMovimento == 'ENTRADA'){ 
    imprimir "entrou"
    somaTotal += v.valorTotal;
  }else{
    somaTotal += v.valorTotal * -1;        
  }
  
  registro = [
    saldoAnterior : saldoAnterior,
    tipoMovimento : v.tipoMovimento,
    classificNatureza : v.classificNatureza,
    valorTotal : v.valorTotal,
    somaTotal: somaTotal + saldoAnterior
  ]
  
  imprimir registro
  
  fonte.inserirLinha(registro)
}

retornar fonte;