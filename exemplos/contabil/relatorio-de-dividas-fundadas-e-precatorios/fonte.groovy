utilitarios = Scripts.utilitarios_contabil_cloud.importar();

esquema = [
  idEntidade: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  idDivida: Esquema.caracter,
  numero: Esquema.caracter,
  data: Esquema.caracter,
  tipo: Esquema.caracter,
  tipoEspecifico: Esquema.caracter,
  ato: Esquema.caracter,
  credor: Esquema.caracter,
  garantidor: Esquema.caracter,
  valor: Esquema.numero,
  especificacao: Esquema.caracter,
  saldoDevedorAux: Esquema.numero,
  totalPrincipal: Esquema.numero,
  totalJuros: Esquema.numero,
  totalEncargos: Esquema.numero,
  totalParcelas: Esquema.numero,
  
  totalGeralMovimento: Esquema.numero,
  totalPrincipalAPagar: Esquema.numero,
  totalJurosAPagar: Esquema.numero,
  totalEncargosAPagar: Esquema.numero,
  
  listParcelas: Esquema.objeto([
    parcela: Esquema.caracter,
    vencimento: Esquema.caracter,
    principal: Esquema.numero,
    juros: Esquema.numero,
    encargo: Esquema.numero,
    totalParcela: Esquema.numero,
    saldoDevedor: Esquema.numero,
  ]),
  
  listMovimentacao: Esquema.objeto([
    tipo: Esquema.caracter,
    data: Esquema.caracter,
    dataSort: Esquema.caracter,
    especificacao: Esquema.caracter,
    valorPrincipal: Esquema.numero,
    valorJuros: Esquema.numero,
    valorEncargos: Esquema.numero,
  ]),
  
  listaAssinaturas: Esquema.objeto([ 
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ]),
]

//FONTES
fonte = Dados.dinamico.v2.novo(esquema);
fonteDividas = Dados.contabilidade.v1.dividas;
fonteParcelasDividas = Dados.contabilidade.v1.parcelasDividas;
fonteAcrescimosDividas = Dados.contabilidade.v1.acrescimosDividas;
fonteCancelamentosDividas = Dados.contabilidade.v1.cancelamentosDividas;
fonteIncorporacoesEncargosDividas = Dados.contabilidade.v1.incorporacoesEncargosDividas;
fonteIncorporacoesJurosDividas = Dados.contabilidade.v1.incorporacoesJurosDividas;
fontePrecatorios = Dados.contabilidade.v1.precatorios;
fonteParcelasPrecatorios = Dados.contabilidade.v1.parcelasPrecatorios;
fonteAcrescimosPrecatorios = Dados.contabilidade.v1.acrescimosPrecatorios;
fonteCancelamentosPrecatorios = Dados.contabilidade.v1.cancelamentosPrecatorios;
fonteMovimentacaoDividaDiaria = Dados.contabilidade.v1.movimentacaoDividaDiaria;
fonteBalanceteDiarioEmpenhos = Dados.contabilidade.v1.balanceteDiarioEmpenhos;

//PARAMETROS
pConsolidado = parametros.pConsolidado.selecionado
pEntidade = parametros.pEntidade.selecionados
pNumero = parametros.pNumero.selecionados
pPeriodoInicial = parametros?.pPeriodoInicial?.valor?.format("yyyy-MM-dd")
pPeriodoFinal = parametros?.pPeriodoFinal?.valor?.format("yyyy-MM-dd")
pTipo = parametros.pTipo.selecionado
pListarParcela = parametros.pListarParcela.selecionado
pListarEspecificacao = parametros.pListarEspecificacao.selecionado
pListarMovimentacao = parametros.pListarMovimentacao.selecionado
pAssinatura = parametros.pAssinatura.valor

//MAPS E LISTAS
mapDivida = [:]
mapMovimentos = [:]


listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinaturaPorConfiguracao(pAssinatura)

//CRITERIOS
criterioDivida = ''

if(pConsolidado.toString() == 'NAO' && !pEntidade){
  suspender("Caso o parâmetro 'Consolidado' seja definido como NÃO, é necessário informar uma entidade!")
}

if(pConsolidado.toString() == 'NAO' && pEntidade){
  if(criterioDivida == ''){
    criterioDivida = "entidade.id in (${pEntidade.join(', ')})"
  }else{
    criterioDivida += " and entidade.id in (${pEntidade.join(', ')})"
  }
}

if(pNumero){
  if(criterioDivida == ''){
    criterioDivida = "numero in ('${pNumero.join("', '")}')"
  }else{
    criterioDivida += " and numero in ('${pNumero.join("', '")}')"
  }
}

if(pPeriodoInicial){
  if(criterioDivida == ''){
    criterioDivida = "data >= $pPeriodoInicial"
  }else{
    criterioDivida += " and data >= $pPeriodoInicial"
  }
}

if(pPeriodoFinal){
  if(criterioDivida == ''){
    criterioDivida = "data <= $pPeriodoFinal"
  }else{
    criterioDivida += " and data <= $pPeriodoFinal"
  }
}

if(pTipo){
  if(pTipo.toString() == 'DIVIDA'){
    mapDados = getDivida()
  }
  if(pTipo.toString() == 'PRECATORIO'){
    mapDados = getPrecatorio()
  }
  if(pTipo.toString() == 'AMBOS'){
    mapDados = getDivida()
    mapDados = getPrecatorio()
  }
}




def getDivida(){
  
  dadosDividas = fonteDividas.busca(criterio: criterioDivida, campos: "entidade(nome, id), tipo(descricao, tipo), credor(nome), credorGarantidor(nome), ato(numero, anoCriacao), id, numero, data, valor, especificacao").each{ itemDividas ->
    
    chave = itemDividas.id
    
    if(!mapDivida[chave]){
      mapDivida[chave] = [
        idEntidade: itemDividas.entidade.id,
        nomeEntidade: itemDividas.entidade.nome,
        idDivida: itemDividas.id,
        numero: itemDividas.numero,
        data: itemDividas.data.format("dd/MM/yyyy"),
        tipo: itemDividas.tipo.descricao,
        tipoEspecifico: itemDividas.tipo.tipo,
        ato: itemDividas.ato.numero + "/" + itemDividas.ato.anoCriacao,
        credor: itemDividas.credor.nome,
        garantidor: itemDividas.credorGarantidor.nome,
        valor: itemDividas.valor,
        especificacao: itemDividas.especificacao,
        saldoDevedorAux: itemDividas.valor,
        listParcelas: [],
        //listMovimentacao: [],
        listaAssinaturas: listaAssinaturas,
        totalPrincipal: 0,
        totalJuros: 0,
        totalEncargos: 0,
        totalParcelas: 0,
        totalGeralMovimento: 0,
        totalPrincipalAPagar: 0,
        totalJurosAPagar: 0,
        totalEncargosAPagar: 0,
      ]
    }
  }
  
  mapDivida.keySet().collate(200).each{ idDivida ->
    
    criterioDadosDivida = "divida.id in (${idDivida.join(', ')})" 
    
    dadosParcelasDividas = fonteParcelasDividas.busca(criterio: criterioDadosDivida, campos: "divida(id, data, especificacao), numero, dataVencimento, valorPrincipal, valorJuros, valorEncargos, totalParcela").each{ itemParcelasDividas ->
      
      chave = itemParcelasDividas.divida.id
      
      saldoDevedor = mapDivida[chave].saldoDevedorAux - itemParcelasDividas.valorPrincipal
      
      mapDivida[chave]['saldoDevedorAux'] = saldoDevedor
      
      
      listParcelas = [
        parcela: itemParcelasDividas.numero,
        vencimento: itemParcelasDividas.dataVencimento.format("dd/MM/yyyy"),
        principal: itemParcelasDividas.valorPrincipal,
        juros: itemParcelasDividas.valorJuros,
        encargo: itemParcelasDividas.valorEncargos,
        totalParcela: itemParcelasDividas.totalParcela,
        saldoDevedor: saldoDevedor,
      ]
      
      //imprimir mapDivida[chave].tipoEspecifico
      
      if(mapDivida[chave].tipoEspecifico != "EMPRESTIMO"){
        mapDivida[chave]['totalGeralMovimento'] += itemParcelasDividas.valorPrincipal
        mapDivida[chave]['totalPrincipalAPagar'] += itemParcelasDividas.valorPrincipal
      }
      
      mapDivida[chave]['totalGeralMovimento'] += itemParcelasDividas.valorJuros
      mapDivida[chave]['totalGeralMovimento'] += itemParcelasDividas.valorEncargos
      
      mapDivida[chave]['totalJurosAPagar'] += itemParcelasDividas.valorJuros
      mapDivida[chave]['totalEncargosAPagar'] += itemParcelasDividas.valorEncargos

      
      
       objDados = [
        tipo: 'Reconhecimento',
        data: itemParcelasDividas.divida.data.format("dd/MM/yyyy"),
        dataSort: itemParcelasDividas.divida.data,
        especificacao: itemParcelasDividas.divida.especificacao,
        valorPrincipal: itemParcelasDividas.valorPrincipal,
        valorJuros: itemParcelasDividas.valorJuros,
        valorEncargos: itemParcelasDividas.valorEncargos,
      ]
      
      if(!mapMovimentos[chave]){
        mapMovimentos[chave] = [objDados]
      }else{
        mapMovimentos[chave][0].valorPrincipal += itemParcelasDividas.valorPrincipal
        mapMovimentos[chave][0].valorJuros += itemParcelasDividas.valorJuros
        mapMovimentos[chave][0].valorEncargos += itemParcelasDividas.valorEncargos
      }
      
      
      
      mapDivida[chave]['listParcelas'] << listParcelas
      mapDivida[chave]['totalPrincipal'] += itemParcelasDividas.valorPrincipal
      mapDivida[chave]['totalJuros'] += itemParcelasDividas.valorJuros
      mapDivida[chave]['totalEncargos'] += itemParcelasDividas.valorEncargos
      mapDivida[chave]['totalParcelas'] += itemParcelasDividas.totalParcela
    }
    
    dadosAcrescimosDividas = fonteAcrescimosDividas.busca(criterio: criterioDadosDivida, campos: "divida(id), data, valor, especificacao").each{ itemAcrescimosDividas ->
      
      chave = itemAcrescimosDividas.divida.id
      
      objDados = [
        tipo: 'Acréscimo do principal',
        data: itemAcrescimosDividas.data.format("dd/MM/yyyy"),
        dataSort: itemAcrescimosDividas.data,
        especificacao: itemAcrescimosDividas.especificacao,
        valorPrincipal: itemAcrescimosDividas.valor,
        valorJuros: 0,
        valorEncargos: 0,
      ]
      
      mapDivida[chave]['totalGeralMovimento'] += itemAcrescimosDividas.valor
      mapDivida[chave]['totalPrincipalAPagar'] += itemAcrescimosDividas.valor
  
      
      if(!mapMovimentos[chave]){
        mapMovimentos[chave] = [objDados]
      }else{
        mapMovimentos[chave] << objDados
      }
    }
    
    dadosCancelamentosDividas = fonteCancelamentosDividas.busca(criterio: criterioDadosDivida, campos: "divida(id), data, valorPrincipal, valorJuros, valorEncargos, motivo").each{ itemCancelamentosDividas ->
      
      chave = itemCancelamentosDividas.divida.id
      
      objDados = [
        tipo: 'Cancelamento',
        data: itemCancelamentosDividas.data.format("dd/MM/yyyy"),
        dataSort: itemCancelamentosDividas.data,
        especificacao: itemCancelamentosDividas.motivo,
        valorPrincipal: itemCancelamentosDividas.valorPrincipal,
        valorJuros: itemCancelamentosDividas.valorJuros,
        valorEncargos: itemCancelamentosDividas.valorEncargos,
      ]
      
      mapDivida[chave]['totalGeralMovimento'] -= itemCancelamentosDividas.valorPrincipal
      mapDivida[chave]['totalGeralMovimento'] -= itemCancelamentosDividas.valorJuros
      mapDivida[chave]['totalGeralMovimento'] -= itemCancelamentosDividas.valorEncargos
      
      mapDivida[chave]['totalPrincipalAPagar'] -= itemCancelamentosDividas.valorPrincipal
      mapDivida[chave]['totalJurosAPagar'] -= itemCancelamentosDividas.valorJuros
      mapDivida[chave]['totalEncargosAPagar'] -= itemCancelamentosDividas.valorEncargos
      
      if(!mapMovimentos[chave]){
        mapMovimentos[chave] = [objDados]
      }else{
        mapMovimentos[chave] << objDados
      }
    }
    
    dadosIncorporacoesEncargosDividas = fonteIncorporacoesEncargosDividas.busca(criterio: criterioDadosDivida, campos: "divida(id), data, valor, especificacao").each{ itemIncorporacoesEncargosDividas ->
      
      chave = itemIncorporacoesEncargosDividas.divida.id
      
      objDados = [
        tipo: 'Incorporação de Encargos',
        data: itemIncorporacoesEncargosDividas.data.format("dd/MM/yyyy"),
        dataSort: itemIncorporacoesEncargosDividas.data,
        especificacao: itemIncorporacoesEncargosDividas.especificacao,
        valorPrincipal: 0,
        valorJuros: 0,
        valorEncargos: itemIncorporacoesEncargosDividas.valor,
      ]
      
      mapDivida[chave]['totalGeralMovimento'] += itemIncorporacoesEncargosDividas.valor
      mapDivida[chave]['totalEncargosAPagar'] += itemIncorporacoesEncargosDividas.valor
      
      
      if(!mapMovimentos[chave]){
        mapMovimentos[chave] = [objDados]
      }else{
        mapMovimentos[chave] << objDados
      }
    }
    
    dadosIncorporacoesJurosDividas = fonteIncorporacoesJurosDividas.busca(criterio: criterioDadosDivida, campos: "divida(id), data, valor, especificacao").each{ itemIncorporacoesJurosDividas ->
      
      chave = itemIncorporacoesJurosDividas.divida.id
      
      objDados = [
        tipo: 'Incorporação de Juros',
        data: itemIncorporacoesJurosDividas.data.format("dd/MM/yyyy"),
        dataSort: itemIncorporacoesJurosDividas.data,
        especificacao: itemIncorporacoesJurosDividas.especificacao,
        valorPrincipal: 0,
        valorJuros: itemIncorporacoesJurosDividas.valor,
        valorEncargos: 0,
      ]  
      
      mapDivida[chave]['totalGeralMovimento'] += itemIncorporacoesJurosDividas.valor
      mapDivida[chave]['totalJurosAPagar'] += itemIncorporacoesJurosDividas.valor
      
      if(!mapMovimentos[chave]){
        mapMovimentos[chave] = [objDados]
      }else{
        mapMovimentos[chave] << objDados
      }
    }
    
    
    dadosMovimentacaoDividaDiaria = fonteMovimentacaoDividaDiaria.busca(ordenacao: "dataMovimentacao asc", criterio: criterioDadosDivida, campos: "divida(id), dataMovimentacao, tipoDivida, tipoRegistro, valorArrecadadoOrc, valorArrecadadoExt, valorEmpenhado, valorEmLiquidado, valorLiquidado, valorIncorporado, valorPago").each{ itemMovimentacaoDividaDiaria ->
      
      if(!itemMovimentacaoDividaDiaria.valorArrecadadoOrc && !itemMovimentacaoDividaDiaria.valorArrecadadoExt && !itemMovimentacaoDividaDiaria.valorEmpenhado && !itemMovimentacaoDividaDiaria.valorEmLiquidado && !itemMovimentacaoDividaDiaria.valorLiquidado && !itemMovimentacaoDividaDiaria.valorPago){
        return
      }
      
      valor = 0
      tipo = ''
      chave = itemMovimentacaoDividaDiaria.divida.id
      
      if(itemMovimentacaoDividaDiaria.valorEmpenhado){
        valor = itemMovimentacaoDividaDiaria.valorEmpenhado
        tipo = 'Empenho'
        insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
      }
      if(itemMovimentacaoDividaDiaria.valorEmLiquidado){
        valor = itemMovimentacaoDividaDiaria.valorEmLiquidado
        tipo = 'Em liquidação'
        insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
      }
      if(itemMovimentacaoDividaDiaria.valorLiquidado){
        valor = itemMovimentacaoDividaDiaria.valorLiquidado
        tipo = 'Liquidação'
        insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
      }
      
      if(itemMovimentacaoDividaDiaria.valorIncorporado && itemMovimentacaoDividaDiaria.valorLiquidado){
        
        //valor = itemMovimentacaoDividaDiaria.valorLiquidado
        valor = 0
        data = itemMovimentacaoDividaDiaria.dataMovimentacao.format("yyyy-MM-dd")
        idDivida = itemMovimentacaoDividaDiaria.divida.id
        
        dadosBalanceteDiarioEmpenhos = fonteBalanceteDiarioEmpenhos.busca(campos: "empenho(despesaLancada, tipoAmortizacao), valorLiquidado", criterio: "empenho.divida.id = $idDivida and data = $data").each{ itemBalanceteDiarioEmpenhos ->
          
          if(!itemBalanceteDiarioEmpenhos.empenho.despesaLancada && (itemBalanceteDiarioEmpenhos.empenho.tipoAmortizacao.equals("JUROS") || itemBalanceteDiarioEmpenhos.empenho.tipoAmortizacao.equals("ENCARGOS"))){
            valor += itemBalanceteDiarioEmpenhos.valorLiquidado
          }
        }
        
        if(valor > 0){
          /*if(itemMovimentacaoDividaDiaria.tipoRegistro == "PRINC"){
            tipo = 'Acrescido ao Principal' 
            mapDivida[chave]['totalPrincipalAPagar'] += valor
            insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
          }*/
          if(itemMovimentacaoDividaDiaria.tipoRegistro == "JUR"){
            tipo = 'Incorporação de Juros'
            mapDivida[chave]['totalJurosAPagar'] += valor
            mapDivida[chave]['totalGeralMovimento'] += valor
            insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
          }
          if(itemMovimentacaoDividaDiaria.tipoRegistro == "ENC"){
            tipo = 'Incorporação de Encargos'
            mapDivida[chave]['totalEncargosAPagar'] += valor
            mapDivida[chave]['totalGeralMovimento'] += valor
            insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
          }
        }
      }
      
      if(itemMovimentacaoDividaDiaria.valorPago){
        valor = itemMovimentacaoDividaDiaria.valorPago
        tipo = 'Pagamento'
        insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
        mapDivida[chave]['totalGeralMovimento'] -= valor

        if(itemMovimentacaoDividaDiaria.tipoRegistro == "PRINC"){
          mapDivida[chave]['totalPrincipalAPagar'] -= valor
        }
        if(itemMovimentacaoDividaDiaria.tipoRegistro == "JUR"){
          mapDivida[chave]['totalJurosAPagar'] -= valor
        }
        if(itemMovimentacaoDividaDiaria.tipoRegistro == "ENC"){
          mapDivida[chave]['totalEncargosAPagar'] -= valor
        }
        
      }
      if(itemMovimentacaoDividaDiaria.valorArrecadadoExt){
        valor = itemMovimentacaoDividaDiaria.valorArrecadadoExt
        tipo = 'Arrecadação extraorçamentária'
        insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
        
        if(mapDivida[chave].tipoEspecifico == "EMPRESTIMO"){
          mapDivida[chave]['totalGeralMovimento'] += valor
          mapDivida[chave]['totalPrincipalAPagar'] += valor
        }
        
      }
      if(itemMovimentacaoDividaDiaria.valorArrecadadoOrc){
        valor = itemMovimentacaoDividaDiaria.valorArrecadadoOrc
        tipo = 'Arrecadação orçamentária'
        insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
        
        if(mapDivida[chave].tipoEspecifico == "EMPRESTIMO"){
          mapDivida[chave]['totalGeralMovimento'] += valor
          mapDivida[chave]['totalPrincipalAPagar'] += valor
        }
        
      }   
    } 
  }
}//FIM GET DIVIDA

def getPrecatorio(){
  
  dadosPrecatorios = fontePrecatorios.busca(criterio: criterioDivida, campos: "entidade(id), tipo(descricao, tipo), credor(nome), ato(numero, anoCriacao), id, numero, data, valor, especificacao").each{ itemPrecatorios ->
    
    chave = itemPrecatorios.id
    
    if(!mapDivida[chave]){
      mapDivida[chave] = [
        idEntidade: itemPrecatorios.entidade.id,
        nomeEntidade: itemPrecatorios.entidade.nome,
        idDivida: itemPrecatorios.id,
        numero: itemPrecatorios.numero,
        data: itemPrecatorios.data.format("dd/MM/yyyy"),
        tipo: itemPrecatorios.tipo.descricao,
        tipoEspecifico: itemPrecatorios.tipo.tipo,
        ato: itemPrecatorios.ato.numero + "/" + itemPrecatorios.ato.anoCriacao,
        credor: itemPrecatorios.credor.nome,
        garantidor: '',
        valor: itemPrecatorios.valor,
        especificacao: itemPrecatorios.especificacao,
        saldoDevedorAux: itemPrecatorios.valor,
        listParcelas: [],
        //listMovimentacao: [],
        listaAssinaturas: listaAssinaturas,
        totalPrincipal: 0,
        totalJuros: 0,
        totalEncargos: 0,
        totalParcelas: 0,
        totalGeralMovimento: 0,
        totalPrincipalAPagar: 0,
        totalJurosAPagar: 0,
        totalEncargosAPagar: 0,
      ]
    }
  }
  
  mapDivida.keySet().collate(200).each{ idPrecatorio ->
    
    criterioDadosPrecatorio = "precatorio.id in (${idPrecatorio.join(', ')})" 
    
    dadosParcelasPrecatorios = fonteParcelasPrecatorios.busca(criterio: criterioDadosPrecatorio, campos: "precatorio(id, numero, data, especificacao), numero, dataVencimento, valor").each{ itemParcelasPrecatorios ->
      
      chave = itemParcelasPrecatorios.precatorio.id
      
      saldoDevedor = mapDivida[chave].saldoDevedorAux - itemParcelasPrecatorios.valor
      
      mapDivida[chave]['saldoDevedorAux'] = saldoDevedor
      
      listParcelas = [
        parcela: itemParcelasPrecatorios.numero,
        vencimento: itemParcelasPrecatorios.dataVencimento.format("dd/MM/yyyy"),
        principal: itemParcelasPrecatorios.valor,
        juros: 0,
        encargo: 0,
        totalParcela: itemParcelasPrecatorios.valor,
        saldoDevedor: saldoDevedor,
      ]
      
      objDados = [
        tipo: 'Reconhecimento',
        data: itemParcelasPrecatorios.precatorio.data.format("dd/MM/yyyy"),
        dataSort: itemParcelasPrecatorios.precatorio.data,
        especificacao: itemParcelasPrecatorios.precatorio.especificacao,
        valorPrincipal: itemParcelasPrecatorios.valor,
        valorJuros: 0,
        valorEncargos: 0,
      ]
      
      mapDivida[chave]['totalGeralMovimento'] += itemParcelasPrecatorios.valor
      mapDivida[chave]['totalPrincipalAPagar'] += itemParcelasPrecatorios.valor

      
      if(!mapMovimentos[chave]){
        mapMovimentos[chave] = [objDados]
      }else{
        mapMovimentos[chave][0].valorPrincipal += itemParcelasPrecatorios.valor
      }
      
      mapDivida[chave]['listParcelas'] << listParcelas
      mapDivida[chave]['totalPrincipal'] += itemParcelasPrecatorios.valor
      mapDivida[chave]['totalParcelas'] += itemParcelasPrecatorios.valor
    }
    
    dadosAcrescimosPrecatorios = fonteAcrescimosPrecatorios.busca(criterio: criterioDadosPrecatorio, campos: "precatorio(id), data, valor, especificacao").each{ itemAcrescimosPrecatorios ->
      
      chave = itemAcrescimosPrecatorios.precatorio.id
      
      objDados = [
        tipo: 'Acréscimo do principal',
        data: itemAcrescimosPrecatorios.data.format("dd/MM/yyyy"),
        dataSort: itemAcrescimosPrecatorios.data,
        especificacao: itemAcrescimosPrecatorios.especificacao,
        valorPrincipal: itemAcrescimosPrecatorios.valor,
        valorJuros: 0,
        valorEncargos: 0,
      ]
      
      mapDivida[chave]['totalGeralMovimento'] += itemAcrescimosPrecatorios.valor
      mapDivida[chave]['totalPrincipalAPagar'] += itemAcrescimosPrecatorios.valor

      
      if(!mapMovimentos[chave]){
        mapMovimentos[chave] = [objDados]
      }else{
        mapMovimentos[chave] << objDados
      }
    }
    
    dadosCancelamentosPrecatorios = fonteCancelamentosPrecatorios.busca(criterio: criterioDadosPrecatorio, campos: "precatorio(id), data, valor, motivo").each{ itemCancelamentosPrecatorios ->
      
      chave = itemCancelamentosPrecatorios.precatorio.id
      
      objDados = [
        tipo: 'Cancelamento',
        data: itemCancelamentosPrecatorios.data.format("dd/MM/yyyy"),
        dataSort: itemCancelamentosPrecatorios.data,
        especificacao: itemCancelamentosPrecatorios.motivo,
        valorPrincipal: itemCancelamentosPrecatorios.valor,
        valorJuros: 0,
        valorEncargos: 0,
      ]
      
      mapDivida[chave]['totalGeralMovimento'] -= itemCancelamentosPrecatorios.valor
      mapDivida[chave]['totalPrincipalAPagar'] -= itemCancelamentosPrecatorios.valor

      
      if(!mapMovimentos[chave]){
        mapMovimentos[chave] = [objDados]
      }else{
        mapMovimentos[chave] << objDados
      }
    }
    
    dadosMovimentacaoDividaDiaria = fonteMovimentacaoDividaDiaria.busca(criterio: criterioDadosPrecatorio, campos: "precatorio(id), dataMovimentacao, tipoDivida, tipoRegistro, valorArrecadadoOrc, valorArrecadadoExt, valorEmpenhado, valorEmLiquidado, valorLiquidado, valorPago").each{ itemMovimentacaoDividaDiaria ->
      
      if(!itemMovimentacaoDividaDiaria.valorArrecadadoOrc && !itemMovimentacaoDividaDiaria.valorArrecadadoExt && !itemMovimentacaoDividaDiaria.valorEmpenhado && !itemMovimentacaoDividaDiaria.valorEmLiquidado && !itemMovimentacaoDividaDiaria.valorLiquidado && !itemMovimentacaoDividaDiaria.valorPago){
        return
      }
      
      valor = 0
      tipo = ''
      chave = itemMovimentacaoDividaDiaria.precatorio.id
      
      if(itemMovimentacaoDividaDiaria.valorEmpenhado){
        valor = itemMovimentacaoDividaDiaria.valorEmpenhado
        tipo = 'Empenho'
        insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
      }
      if(itemMovimentacaoDividaDiaria.valorEmLiquidado){
        valor = itemMovimentacaoDividaDiaria.valorEmLiquidado
        tipo = 'Em liquidação'
        insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
      }
      if(itemMovimentacaoDividaDiaria.valorLiquidado){
        valor = itemMovimentacaoDividaDiaria.valorLiquidado
        tipo = 'Liquidação'
        insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
      }
      if(itemMovimentacaoDividaDiaria.valorPago){
        valor = itemMovimentacaoDividaDiaria.valorPago
        tipo = 'Pagamento'
        insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
        mapDivida[chave]['totalGeralMovimento'] -= valor
        
        if(itemMovimentacaoDividaDiaria.tipoRegistro == "PRINC"){
          mapDivida[chave]['totalPrincipalAPagar'] -= valor
        }
        if(itemMovimentacaoDividaDiaria.tipoRegistro == "JUR"){
          mapDivida[chave]['totalJurosAPagar'] -= valor
        }
        if(itemMovimentacaoDividaDiaria.tipoRegistro == "ENC"){
          mapDivida[chave]['totalEncargosAPagar'] -= valor
        }
        
      }
      if(itemMovimentacaoDividaDiaria.valorArrecadadoExt){
        valor = itemMovimentacaoDividaDiaria.valorArrecadadoExt
        tipo = 'Arrecadação extraorçamentária'
        insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
      }
      if(itemMovimentacaoDividaDiaria.valorArrecadadoOrc){
        valor = itemMovimentacaoDividaDiaria.valorArrecadadoOrc
        tipo = 'Arrecadação orçamentária'
        insereDados(itemMovimentacaoDividaDiaria, tipo, valor)
      } 
    }
  }
}//FIM GET PRECATORIO

def insereDados(itemMovimentacaoDividaDiaria, tipo, valor){
  
  //if(itemMovimentacaoDividaDiaria.valorIncorporado && itemMovimentacaoDividaDiaria.valorLiquidado){
  
  objDados = [
    tipo: tipo,
    data: itemMovimentacaoDividaDiaria.dataMovimentacao.format("dd/MM/yyyy"),
    dataSort: itemMovimentacaoDividaDiaria.dataMovimentacao,
    especificacao: (tipo == 'Incorporação de Juros' || tipo == 'Incorporação de Encargos') ? 'Gerado via liquidação' : '',
    valorPrincipal: itemMovimentacaoDividaDiaria.tipoRegistro == "PRINC" ? valor : 0,
    valorJuros: itemMovimentacaoDividaDiaria.tipoRegistro == 'JUR' ? valor : 0,
    valorEncargos: itemMovimentacaoDividaDiaria.tipoRegistro == 'ENC' ? valor : 0,
  ]  
  
  if(!mapMovimentos[chave]){
    mapMovimentos[chave] = [objDados]
  }else{
    mapMovimentos[chave] << objDados
  }
}

mapMovimentos.each{ chave, valor ->
  valor.sort {a, b -> a.dataSort <=> b.dataSort}
  mapDivida[chave]['listMovimentacao'] = valor
}

mapDivida.each{ chave, valor ->
  fonte.inserirLinha(valor)
}

retornar fonte