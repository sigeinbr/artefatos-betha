converteXml = importar("ut_xml_para_json").xmlParaJson
utilParam = importar('utilitario_parametro')

esquema = [
  idEvento: Esquema.inteiro,
  codigo: Esquema.caracter,
  descricao: Esquema.caracter,
  tipo: Esquema.caracter,
  competencia: Esquema.caracter,
  codigoEsocial: Esquema.caracter,
  tabelaRubricas: Esquema.caracter,
  
  incidenciaPrevidenciaSocial: Esquema.caracter,
  incidenciaIrrf: Esquema.caracter,
  incidenciaFgts: Esquema.caracter,
  incidenciaRpps: Esquema.caracter,
  naturezaRubrica: Esquema.caracter,
  
  incidenciaPrevidenciaSocialXml: Esquema.caracter,
  incidenciaIrrfXml: Esquema.caracter,
  incidenciaFgtsXml: Esquema.caracter,
  incidenciaRppsXml: Esquema.caracter,
  naturezaRubricaXml: Esquema.caracter,
  
  diferencaPrevidencia: Esquema.caracter,
  diferencaIRRF: Esquema.caracter,
  diferencaFGTS: Esquema.caracter,
  diferencaRPPS: Esquema.caracter,
  diferencaRubrica: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)

pArquivo = parametros.pArquivo.valor


xml = Arquivo.ler(pArquivo, 'xml')
xml.proximoElemento("evento")
xml.proximoElemento("evtTabRubrica")

retornoJson = converteXml(xml, [], "evtTabRubrica")

inclusao = retornoJson.evtTabRubrica.infoRubrica.inclusao
alteracao = retornoJson.evtTabRubrica.infoRubrica.alteracao


if (inclusao) {
  ideRubrica = inclusao.ideRubrica
  dadosRubrica = inclusao.dadosRubrica
} else {
  ideRubrica = alteracao.ideRubrica
  dadosRubrica = alteracao.dadosRubrica
}


imprimir "ideRubrica: " +  ideRubrica
imprimir "dadosRubrica: " + dadosRubrica

fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento;

iniValid = ideRubrica.iniValid
competenciaData = utilParam.retornaInicioFimMes(iniValid)
competenciaDataInicio = competenciaData.inicio?.format("yyyy-MM-dd'T'00:00:00")
competenciaDataFinal = competenciaData.fim?.format("yyyy-MM-dd'T'23:59:59")

codRubr = ideRubrica.codRubr


codRubrSplit = codRubr.split("\\.")


if (codRubrSplit.size() == 1) {
  criterioEvento = "enviaEsocial = true and codigoEsocial = '${ideRubrica.codRubr}'"
} else {
  criterioEvento = "enviaEsocial = true and (codigoEsocial = '${ideRubrica.codRubr}' or codigoEsocial = '${codRubrSplit[0]}')"
}


if (iniValid == '2021-07') {
  criterioEvento += " and inicioVigencia <= '$competenciaDataFinal'"
} else {
  criterioEvento += " and (inicioVigencia >= '$competenciaDataInicio' and inicioVigencia <= '$competenciaDataFinal')"
}

//criterioEvento = "codigoEsocial = '${ideRubrica.codRubr}'"


imprimir "criterioEvento: " + criterioEvento
dadosEvento = fonteConfiguracaoEvento.buscaHistorico(criterio: criterioEvento).collect { it }.sort { a, b -> b.inicioVigencia <=> a.inicioVigencia }

mapEvento = [:]


dadosEvento.each { itemEvento ->
  //imprimir itemEvento
  if (itemEvento.tabelaRubricas != ideRubrica.ideTabRubr) {
    return
  }
  
  chave = itemEvento.origem?.id?: itemEvento.id
  if (!mapEvento[chave]) {
    mapEvento[chave] = itemEvento
  }
  //imprimir itemEvento
}



mapEvento.each { chave, item ->
  
  imprimir "< 0 >"
  imprimir item
  if (codRubrSplit.size() == 2 && codRubrSplit[1] == "2") {
    codIncCP = getNumeroDescricao(item.$incidenciaPrevidenciaSocialFeriasMes)
    codIncIRRF = getNumeroDescricao(item.$incidenciaIrrfFeriasMes)
    codIncFGTS = getNumeroDescricao(item.$incidenciaFgtsFeriasMes)
    codIncCPRP = getNumeroDescricao(item.$incidenciaRppsFeriasMes)
  } else {
    codIncCP = getNumeroDescricao(item.$incidenciaPrevidenciaSocial)
    codIncIRRF = getNumeroDescricao(item.$incidenciaIrrf)
    codIncFGTS = getNumeroDescricao(item.$incidenciaFgts)
    codIncCPRP = getNumeroDescricao(item.$incidenciaRpps)
  }
  
  natRubr = getNumeroDescricao(item.$naturezaRubrica)
  
  
  imprimir "< 1 >"
  
  diferencaPrevidencia = getDiferenca(dadosRubrica.codIncCP, codIncCP)
  diferencaIRRF = getDiferenca(dadosRubrica.codIncIRRF, codIncIRRF)
  diferencaFGTS = getDiferenca(dadosRubrica.codIncFGTS, codIncFGTS)
  diferencaRPPS = getDiferenca(dadosRubrica.codIncCPRP, codIncCPRP)
  diferencaRubrica = getDiferenca(dadosRubrica.natRubr, natRubr)
  
  imprimir "< 2 >"
  registro = [
    idEvento: item.id,
    codigo: item.codigo,
    descricao: item.descricao,
    tipo: getTipo(item.tipo),
    competencia: item.inicioVigencia.format("MM/yyyy"),
    codigoEsocial: item.codigoEsocial,
    tabelaRubricas: item.tabelaRubricas,
    incidenciaPrevidenciaSocial: codIncCP,
    incidenciaIrrf: codIncIRRF,
    incidenciaFgts: codIncFGTS,
    incidenciaRpps: codIncCPRP,
    naturezaRubrica: natRubr,
    
    incidenciaPrevidenciaSocialXml: dadosRubrica.codIncCP,
    incidenciaIrrfXml: dadosRubrica.codIncIRRF,
    incidenciaFgtsXml: dadosRubrica.codIncFGTS,
    incidenciaRppsXml: dadosRubrica.codIncCPRP,
    naturezaRubricaXml: dadosRubrica.natRubr,
    
    diferencaPrevidencia: diferencaPrevidencia,
    diferencaIRRF: diferencaIRRF,
    diferencaFGTS: diferencaFGTS,
    diferencaRPPS: diferencaRPPS,
    diferencaRubrica: diferencaRubrica,
  ]
   imprimir "< 3 >"
  fonte.inserirLinha(registro)
  
  
}


def getNumeroDescricao(descricao) {
  if (descricao) {
    return descricao.descricao.split(' - ')[0]
  } else {
    return "Não cadastrado"
  }
}

def getDiferenca(incidenciaXML, incidenciaFonte) {
  if (incidenciaXML?.toLong() != incidenciaFonte?.toLong()) {
    return "Sim"
  } else {
    return "Não"
  }
  
}

def getTipo(tipo) {
  def mapTipo = [
    'VENCIMENTO': 'Vencimento',
    'DESCONTO': 'Desconto',
    'INFORMATIVO_MAIS': 'Informativo(+)',
    'INFORMATIVO_MENOS': 'Informativo(-)'
  ]
  return mapTipo[tipo]?:""
  
}


retornar fonte