// Importações
enumerador = importar "enumerador";

fonteTributos = Dados.tributos.v2;

esquema = [ 
  quebra: Esquema.inteiro,
  quebraDesc: Esquema.caracter,
  creditoTributario: Esquema.caracter,
  receita: Esquema.caracter,
  contribuinteId: Esquema.inteiro,
  contribuinteNome: Esquema.caracter,
  contribuinteCodigo: Esquema.caracter,
  saldoInicial: Esquema.numero,
  valorInscrito: Esquema.numero,
  valorAbertoTotal: Esquema.numero,
  valorAberto: Esquema.numero,
  valorAbertoParcelado: Esquema.numero,
  valorPago: Esquema.numero,
  valorAnistiado: Esquema.numero,
  valorDiferencaPagamento: Esquema.numero,
  valorCancelado: Esquema.numero,
  valorRemido: Esquema.numero,
  valorPrescrito: Esquema.numero,
  valorOutros: Esquema.numero,
  valorAcrescimos: Esquema.numero,
]

fonte = Dados.dinamico.v2.novo(esquema);

fonteDividas = Dados.tributos.v2.dividas.receitas;

pModelo = parametros.pModelo.selecionado.valor
pAgrupar = parametros.pAgrupar.selecionado.valor
pAno = parametros.pAno.valor
pCreditoTributario = parametros.pCreditoTributario.selecionado.valor.toLong()
pContribuinte = parametros.pContribuinte.selecionados?.valor
pReceita = parametros.pReceita.selecionados?.valor
pProtesto = parametros.pProtesto.selecionado?.valor
pDataVencimento = parametros.pDataVencimento?.valor?.format("yyyy-MM-dd")
pExecutada = parametros.pExecutada.selecionado?.valor
pDataBaseAcrescimos = parametros.pDataBaseAcrescimos.valor.format("yyyy-MM-dd")
pCalcularAcrescimos = parametros.pCalcularAcrescimos.selecionado.valor

hoje = Datas.hoje()
primeiroDia = Datas.data(pAno, 1, 1);
ultimoDia =   Datas.data(hoje.ano, hoje.mes, hoje.dia);

mapDividas = [:]

criterioDividas = "ano = $pAno and divida.creditoTributario.id = $pCreditoTributario"

if(pContribuinte){
  criterioDividas += " and contribuinte.id in (${pContribuinte.join(', ')})"
}

if(pReceita){
  criterioDividas += " and receita.id in (${pReceita.join(', ')})"
}

if(pDataVencimento){
  criterioDividas += " and divida.dataVencimento = $pDataVencimento"
}

if(pExecutada){
  criterioDividas += " and divida.executada = '$pExecutada' "
}

dadosDividas = fonteDividas.busca(criterio: criterioDividas, campos: "id, divida(id, executada, statusDivida, dataVencimento, dataCancelamento, dataInscricao, dataPrescricao, dataQuitacao, idEconomico, idImovel, idTransferenciaImoveis, situacaoDivida, contribuinte(id, codigo, nome), creditoTributario(id, descricao, abreviatura), referente(codigo, tipo), ano), creditoReceita(receita(id, abreviatura, descricao)), valorTributoAtual, valorTributoInscrito").each{ itemDividas ->

  if(pProtesto.equals("S") && !(itemDividas.divida.statusDivida in (['PROTESTO', 'AJUIZADA_PROTESTO', 'PROCESSO_EXECUCAO_PROTESTO']))){
    return
  }else if(pProtesto.equals("N") && itemDividas.divida.statusDivida in (['PROTESTO', 'AJUIZADA_PROTESTO', 'PROCESSO_EXECUCAO_PROTESTO'])){
    return
  }
  
  verificarDivida = "S"
  
  if(itemDividas.divida.dataInscricao > ultimoDia){
    verificarDivida = "N"               
  }
  
  if((itemDividas.divida.situacaoDivida.valor == "PAGA" || itemDividas.divida.situacaoDivida.valor == "PAGA_PARCELAMENTO") && itemDividas.divida.dataQuitacao < primeiroDia){
    verificarDivida = "N"
  }
  
  if(itemDividas.divida.situacaoDivida.valor == "PRESCRITA" && itemDividas.divida.dataPrescricao < primeiroDia){
    verificarDivida = "N"
  }
  
  if(itemDividas.divida.situacaoDivida.valor == "CANCELADA" && itemDividas.divida.dataCancelamento < primeiroDia){
    verificarDivida = "N"
  }
  
  if(verificarDivida == "S"){
    
    valorAbertoTotal = 0.0
    valorAberto = 0.0
    valorAbertoParcelado = 0.0
    valorPago = 0.0
    valorAnistiado = 0.0
    valorDiferencaPagamento = 0.0
    valorCancelado = 0.0
    valorRemido = 0.0
    valorPrescrito = 0.0
    valorOutros = 0.0
    valorDevidoCompetencia = 0.00
    valorPagoCompetencia = 0.00
    valorPrescricao = 0.00
    valorRemissao = 0.00
    valorSaldoAnterior = 0.00
    valorParcelado = 0.00
    valorInscrito = 0.00
    calculaAcrescimo = "S"
    
    if(itemDividas.valorTributoInscrito == itemDividas.valorTributoAtual && itemDividas.divida.situacaoDivida.valor != "PAGA" && itemDividas.divida.situacaoDivida.valor != "PAGA_PARCELAMENTO"){
      valorDevidoCompetencia = itemDividas.valorTributoInscrito
    }else{
      valorDevidoCompetencia = itemDividas.valorTributoAtual
      if(itemDividas.divida.situacaoDivida.valor == "PAGA" || itemDividas.divida.situacaoDivida.valor == "PAGA_PARCELAMENTO"){
        valorDevidoCompetencia = 0
        calculaAcrescimo = "N"
      }
      
      criterioPagamento = "divida.id = ${itemDividas.divida.id} and dataHoraEstorno is null";
      valorPagoPosterior = 0
      
      dadosPagamentos = fonteTributos.pagamentos.detalhes.busca(criterio: criterioPagamento).each{ itemPagamentos ->
        
        if(itemPagamentos.pagamento.dataPagamento > ultimoDia){
          valorPagoPosterior += itemPagamentos.valorPagoLancado;                                        
        }
        
        if(itemPagamentos.pagamento.dataPagamento >= primeiroDia && itemPagamentos.pagamento.dataPagamento <= ultimoDia){
          valorPagoCompetencia += itemPagamentos.valorPagoLancado
          valorAnistiado += itemPagamentos.valorDescontoLancado
        }
      }
      valorDevidoCompetencia += valorPagoPosterior;
    }
    
    if(itemDividas.divida.situacaoDivida.equals("CANCELADA")){
      calculaAcrescimo = "N"
      if(itemDividas.divida.dataCancelamento <= ultimoDia){
        valorCancelado = valorDevidoCompetencia
      }else{
        valorDevidoCompetencia = 0.00
        valorPagoCompetencia = 0.00
        valorAnistiado = 0.00
      }
    }
    
    if(itemDividas.divida.situacaoDivida.equals("PRESCRITA")){
      calculaAcrescimo = "N"
      if(itemDividas.divida.dataPrescricao <= ultimoDia){
        valorPrescricao = valorDevidoCompetencia
      }else{
        valorDevidoCompetencia = 0.00
        valorPagoCompetencia = 0.00
        valorAnistiado = 0.00
      }
    }
    
    if(itemDividas.divida.situacaoDivida.equals("REMIDA")){
      calculaAcrescimo = "N"
      movtos = fonteTributos.dividas.movimentacoes.busca(criterio: "idDivida = ${itemDividas.id}", ordenacao: "dhMovimentacao desc", primeiro: true);
      dataRemissao = itemDividas.divida.dataInscricao
      
      if(movtos.size() > 0){
        dataRemissao = movtos.dhMovimentacao
      }
      if(dataRemissao < primeiroDia){
        valorDevidoCompetencia = 0
        valorPagoCompetencia = 0
        valorAnistiado = 0
      }else{
        if(dataRemissao <= ultimoDia){
          valorRemissao = valorDevidoCompetencia
        }
      }
    }
    
    if(itemDividas.divida.dataInscricao > primeiroDia){
      valorInscrito = valorDevidoCompetencia + valorPagoCompetencia + valorAnistiado
    }else{
      valorSaldoAnterior = valorDevidoCompetencia + valorPagoCompetencia + valorAnistiado
    }
    
    valorDevidoCompetencia -= (valorCancelado + valorPrescricao + valorRemissao)
    
    if(valorDevidoCompetencia > 0){
      if(itemDividas.divida.situacaoDivida.valor == "PARCELADA"){
        valorParcelado += valorDevidoCompetencia
      }else{
        valorAberto += valorDevidoCompetencia
      }
    }
    
    valorAbertoTotal = valorParcelado + valorAberto
    
    se(valorInscrito > 0 || valorSaldoAnterior > 0){
      
      valorCorrecao = 0.00
      valorJuro = 0.00
      valorMulta = 0.00
      
      se(calculaAcrescimo == "S" && pCalcularAcrescimos.equals("S")){
        acrescimos = fonteTributos.acrescimos.dividas.calcula(parametros:["dividas":itemDividas.divida.id,"dataBase":pDataBaseAcrescimos]).collect{ it }
        
        acrescimos.each{ item ->
          if(itemDividas.id == item.id){
            valorCorrecao += item.correcao
            valorJuro += item.juro
            valorMulta += item.multa
          }
        }
      }
    }

    quebra = pAgrupar.equals("C") ? itemDividas.divida.creditoTributario.id : pAgrupar.equals("R") ? itemDividas.creditoReceita.receita.id : 0
    quebraDesc = pAgrupar.equals("C") ? itemDividas.divida.creditoTributario.descricao : pAgrupar.equals("R") ? itemDividas.creditoReceita.receita.descricao : ""
    
    
    chave = [
      idDivida: itemDividas.divida.id,
      idReceita: itemDividas.creditoReceita.receita.id
    ]
    
    if(valorAberto > 0 || valorParcelado > 0){
      if(!mapDividas[chave]){
        mapDividas[chave] = [
          quebra: quebra,
          quebraDesc: quebraDesc,
          idDivida: itemDividas.divida.id,
          creditoTributario: itemDividas.divida.creditoTributario.abreviatura + ' - ' + itemDividas.divida.creditoTributario.descricao,
          receita: itemDividas.creditoReceita.receita.abreviatura + ' - ' + itemDividas.creditoReceita.receita.descricao,
          contribuinteId: itemDividas.divida.contribuinte.id,
          contribuinteCodigo: itemDividas.divida.contribuinte.codigo,
          contribuinteNome: itemDividas.divida.contribuinte.nome,
          saldoInicial: valorSaldoAnterior,
          valorInscrito: valorInscrito,
          valorAberto: valorAberto,
          valorAbertoParcelado: valorParcelado,
          valorAbertoTotal: (valorAbertoTotal + valorSaldoAnterior - valorPagoCompetencia - valorAnistiado - valorCancelado - valorRemido + valorCorrecao + valorJuro + valorMulta),
          valorPago: valorPagoCompetencia,
          valorAnistiado: valorAnistiado,
          valorDiferencaPagamento: 0.00,
          valorCancelado: valorCancelado,
          valorRemido: valorRemissao,
          valorPrescrito: valorPrescricao,
          valorOutros: 0.00,
          valorAcrescimos: valorCorrecao + valorJuro + valorMulta,
        ]
      }else{
        mapDividas[chave]['saldoInicial'] += valorSaldoAnterior
        mapDividas[chave]['valorInscrito'] += valorInscrito
        mapDividas[chave]['valorAberto'] += valorAberto
        mapDividas[chave]['valorAbertoParcelado'] += valorAbertoParcelado
        mapDividas[chave]['valorPago'] += valorPagoCompetencia
        mapDividas[chave]['valorAnistiado'] += valorAnistiado
        mapDividas[chave]['valorCancelado'] += valorCancelado
        mapDividas[chave]['valorRemido'] += valorRemido
        mapDividas[chave]['valorPrescrito'] += valorPrescricao
        mapDividas[chave]['valorAcrescimos'] += valorAcrescimos
        mapDividas[chave]['valorAbertoTotal'] += (valorAbertoTotal + valorSaldoAnterior - valorPagoCompetencia - valorAnistiado - valorCancelado - valorRemido + valorCorrecao + valorJuro + valorMulta)
      }
    }
  }
}

if(pModelo.equals("S")){
  if(pAgrupar.equals("C")){
    mapDividas = mapDividas.sort{a, b -> a.value.get('creditoTributario') <=> b.value.get('creditoTributario')}
  }else{
    mapDividas = mapDividas.sort{a, b -> a.value.get('receita') <=> b.value.get('receita')}
  }
}else{
  if(pAgrupar.equals("C")){
    mapDividas = mapDividas.sort{a, b -> a.value.get('contribuinteNome') <=> b.value.get('contribuinteNome') ?: a.value.get('creditoTributario') <=> b.value.get('creditoTributario')}
  }else{
    mapDividas = mapDividas.sort{a, b -> a.value.get('contribuinteNome') <=> b.value.get('contribuinteNome') ?: a.value.get('receita') <=> b.value.get('receita')}
  }
}

mapDividas.each{chave, valor ->
  imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte;