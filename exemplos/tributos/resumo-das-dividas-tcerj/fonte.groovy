// imports
// --------------------------------------------------------------------------------------
enumerador = importar "enumerador"
acrescimos = importar "acrescimos"
utils = importar "utils"

// fontes
// --------------------------------------------------------------------------------------
fonteComAcrescimo = Dados.tributos.v2.dividas.comAcrescimo
fonteParcelamentos = Dados.tributos.v2.parcelamentos.composicoes
fonteDividasReceitasTributos = Dados.tributos.v2.dividas.receitas
fonteDividasMovimentacoes = Dados.tributos.v2.dividas.movimentacoes
fonteDividasProcuradoria = Dados.procuradoria.v2.dividas
fonteExecucoesFiscaisDividas = Dados.procuradoria.v2.execucoesFiscaisDividas
fonteExecucoesFiscais = Dados.procuradoria.v2.execucoesFiscais

// schema
// --------------------------------------------------------------------------------------
esquema = [
  contribuinte: Esquema.objeto([
    codigo: Esquema.inteiro,
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter
  ]),
  divida: Esquema.objeto([
    codigo: Esquema.inteiro,
    ano: Esquema.inteiro,
    situacao: Esquema.caracter,
    referente: Esquema.caracter,
    creditoTributario: Esquema.caracter,
    receita: Esquema.caracter,
    averbacao: Esquema.caracter,
    valorTributo: Esquema.numero,
    valorCorrecao: Esquema.numero,
    valorMulta: Esquema.numero,
    valorJuros: Esquema.numero,
    executada: Esquema.caracter,
    execucaoFiscal: Esquema.caracter
  ]),
  acordo: Esquema.objeto([
    numero: Esquema.inteiro,
    ano: Esquema.inteiro,
    processo: Esquema.caracter
  ])
]
fonte = Dados.dinamico.v2.novo(esquema)

// parâmetros
// --------------------------------------------------------------------------------------
dataBase = Datas.hoje()
anos = parametros.anos.valor
situacaoDivida = parametros.situacaoDivida.selecionados.valor
idsCreditoTributario = parametros.idsCreditoTributario.selecionados.valor
idsReceita = parametros.idsReceita.selecionados.valor
executada = parametros.executada.selecionado.valor

filtroDividas = "situacaoDivida in ('${situacaoDivida.join("','")}')"

se (anos) {
  filtroDividas += " and ano in (${anos})"
}

se (idsCreditoTributario.size() > 0) {
  filtroDividas += " and creditoTributario.id in (${idsCreditoTributario.join(",")})"
}

se (idsReceita.size() > 0) {
  filtroDividas += " and receita.id in (${idsReceita.join(",")})"
}

se (executada != 'TODAS') {
  filtroDividas += " and executada = '${executada}'"
}

imprimir filtroDividas


// motagem
// --------------------------------------------------------------------------------------
mapaDividas = [:]

// --> buscando as dívidas de base
//filtroDividas = "ano in () and situacaoDivida in () and executada in () and creditoTributario.abreviatura in () and receita.abreviatura in ()"
//filtroDividas = "contribuinte.codigo = 38055 and situacaoDivida in ('ABERTO')"
//filtroDividas += " and contribuinte.codigo = 17286"
fonteComAcrescimo.busca(criterio: filtroDividas, parametros: ["dataBase": dataBase])
.each{ it ->
  contribuinte = [
    codigo: it.divida.contribuinte.codigo,
    nome: it.divida.contribuinte.nome,
    cpfCnpj: utils.formatarCpfCnpj(it.divida.contribuinte.cpfCnpj)
  ]
  
  divida = [
    codigo: Numeros.numero(it.divida.codigo),
    ano: it.divida.ano,
    situacao: enumerador.converter(it.divida.situacaoDivida).descricao,
    referente: "${enumerador.converter(it.divida.referente.tipo).descricao}: ${it.divida.referente.codigo}",
    creditoTributario: it.divida.creditoTributario.abreviatura,
    receita: "",
    averbacao: "",
    valorTributo: it.acrescimos.sum{it.valor}?:0,
    valorCorrecao: it.acrescimos.sum{it.correcao}?:0,
    valorMulta: it.acrescimos.sum{it.multa}?:0,
    valorJuros: it.acrescimos.sum{it.juro}?:0,
    executada: enumerador.converter(it.divida.executada).descricao,
    idProcuradoria: null,
    idExecucaoFiscal: null,
    execucaoFiscal: ""
  ]
  
  acordo = [
    numero: null,
    ano: null,
    processo: null
  ]
  
  mapaDividas[it.divida.id] = [
    divida: divida,
    acordo: acordo,
    contribuinte: contribuinte
  ]
}

se (mapaDividas.size() > 0) {
  // --> buscando acordos para dívidas parceladas
  percorrer(mapaDividas.keySet().collate(50)) { mpd ->
    criterio = "parcelamento.divida.id in (${mpd.join(",")}) and parcelamento.situacao = 'ABERTO'"
    imprimir criterio
    fonteParcelamentos.busca(criterio: criterio)
    .groupBy{it.divida.id}
    .collect{[
      id: it.key,
      numero: it.value.parcelamento.nroParcelamento.join(""),
      ano: it.value.parcelamento.anoParcelamento.join(""),
      processo: it.value.parcelamento.nroProcesso.join(""),
      valorTributo: it.value.sum{it.valorReceita - it.valorDescontoReceita},
      valorCorrecao: it.value.sum{it.valorCorrecao - it.valorDescontoCorrecao},
      valorMulta: it.value.sum{it.valorJuro - it.valorDescontoJuro},
      valorJuros: it.value.sum{it.valorMulta - it.valorDescontoMulta}
    ]}
    .each{ p ->
      se(mapaDividas[p.id]?:false){
      mapaDividas[p.id].acordo.numero = p.numero?:""
      mapaDividas[p.id].acordo.ano = p.ano?:""
      mapaDividas[p.id].acordo.processo = p.processo?:""
      
      mapaDividas[p.id].divida.valorTributo = p.valorTributo?:0
      mapaDividas[p.id].divida.valorCorrecao = p.valorCorrecao?:0
      mapaDividas[p.id].divida.valorMulta = p.valorMulta?:0
      mapaDividas[p.id].divida.valorJuros = p.valorJuros?:0
      }
    }
  }
  
  // --> buscando as receitas das dívidas
  percorrer(mapaDividas.keySet().collate(50)) { mpd ->
    fonteDividasReceitasTributos.busca(criterio: "divida.id in (${mpd.join(",")})")
    .groupBy{it.divida.id}
    .collect{[id: it.key, receita: it.value.creditoReceita.receita.descricao.join(", ")]}
    .each{ drt ->
      mapaDividas[drt.id].divida.receita = drt.receita
    }
  }
  
  // --> buscando as averbações do TCE-RJ
  percorrer(mapaDividas.keySet().collate(50)) { mpd ->
    fonteDividasMovimentacoes.busca(criterio: "divida.id in (${mpd.join(",")}) and comentario is not null", ordenacao: "dhMovimentacao desc")
    .findAll{it.comentario.contains("TCE")}
    .groupBy{it.idDivida}
    .collect{[id: it.key, averbacao: "Processo: ${it.value[0].comentario}"]}
    .each{ dav ->
      mapaDividas[dav.id].divida.averbacao = dav.averbacao
    }
  }
  
  dividasExecutadas = mapaDividas.findAll{it.value.divida.executada == "Sim"}
  se (dividasExecutadas.size() > 0) {
    // --> buscando as dividas do procuradoria
    fonteDividasProcuradoria.buscar(criterio: "idUnico in (${dividasExecutadas.collect{it.value.divida.codigo}.join(",")})")
    .each{ d ->
      mapaDividas[mapaDividas.find{it.value.divida.codigo == d.idUnico}?.key].divida.idProcuradoria = d.id
    }
    
    // --> buscando as execuções fiscais das dividas
    fonteExecucoesFiscaisDividas.buscar(criterio: "idDivida in (${dividasExecutadas.collect{it.value.divida.idProcuradoria}.join(",")}) and desativado = 'NAO'")
    .each{ efd ->
      mapaDividas[mapaDividas.find{it.value.divida.idProcuradoria == efd.idDivida}?.key].divida.idExecucaoFiscal = efd.idExecucaoFiscal
    }
    
    // --> buscando as execuções fiscais
    fonteExecucoesFiscais.buscar(criterio: "id in (${dividasExecutadas.collect{it.value.divida.idExecucaoFiscal}.join(",")})")
    .each{ ef ->
      mapaDividas.findAll{it.value.divida.idExecucaoFiscal == ef.id}.each{ k, v ->
        mapaDividas[k].divida.execucaoFiscal = "${ef.codigoExecucao} - ${utils.formatarProcessoJudicial(ef.processo)}"
      }
    }
  }
  
  // montando a fonte de retorno
  // --------------------------------------------------------------------------------------
  mapaDividas.each{ k, v ->
    se(v.divida.averbacao != ""){
      
      linha = [
        contribuinte: v.contribuinte,
        divida: v.divida,
        acordo: v.acordo
      ]
      
      fonte.inserirLinha(linha)
      imprimir linha
    }
  }
}

// retorno
// --------------------------------------------------------------------------------------
retornar fonte