utilParam = importar('utilitario_parametro')
utilEvento = importar('utilitario_eventos')

esquema = [
  id: Esquema.inteiro,
  codigo: Esquema.caracter, 
  descricao: Esquema.caracter, 
  competencia: Esquema.caracter, 
  tipo: Esquema.caracter, 
  naturezaRubrica: Esquema.caracter, 
  classificacao: Esquema.caracter, 
  unidade: Esquema.caracter, 
  taxa: Esquema.caracter, 
  enviaEsocial: Esquema.caracter, 
  codigoEsocial: Esquema.caracter, 
  tabelaRubricas: Esquema.caracter, 
  tetoRemuneratorio: Esquema.caracter, 
  ato: Esquema.caracter, 
  enviaTransparencia: Esquema.caracter, 
  processamentos: Esquema.caracter, 
  observacao: Esquema.caracter, 
  compoemHorasMes: Esquema.caracter, 
  incideDsr: Esquema.caracter, 
  calcularPorUltimo: Esquema.caracter, 
  enviaRais:  Esquema.caracter, 
  enviaSiop: Esquema.caracter, 
  motivoRescisao:  Esquema.caracter, 
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento;


pCompetenciaInicial = parametros.pCompetenciaInicial.valor
pCompetenciaFinal = parametros.pCompetenciaFinal.valor
pProcessamentos = parametros.pProcessamentos.selecionados?.valor
pTipo = parametros.pTipo.selecionados?.valor
pEnviaeSocial = parametros.pEnviaeSocial.selecionado?.valor
pEnviaTransparencia = parametros.pEnviaTransparencia.selecionado?.valor
pEnviaSiope = parametros.pEnviaSiope.selecionado?.valor


criterioEventos = ""

if (pCompetenciaInicial) {
  pCompetenciaInicial = utilParam.retornaInicioFimMes(pCompetenciaInicial)?.inicio?.format("yyyy-MM-dd'T'00:00:00")
  criterioEventos += "inicioVigencia >= '${pCompetenciaInicial}'"
}

if (pCompetenciaFinal) {
  pCompetenciaFinal = utilParam.retornaInicioFimMes(pCompetenciaFinal)?.inicio?.format("yyyy-MM-dd'T'00:00:00")
  verificaCriterio()
  criterioEventos += "inicioVigencia <= '${pCompetenciaFinal}'"
}

if (pTipo) {
  verificaCriterio()
  criterioEventos += "tipo in ('${pTipo.join("','")}')"
}

if (pEnviaeSocial) {
  verificaCriterio()
  criterioEventos += "enviaEsocial = ${pEnviaeSocial}"
}

if (pEnviaTransparencia) {
  verificaCriterio()
  criterioEventos += "enviaTransparencia = ${pEnviaTransparencia}"
}

registro = []

imprimir "criterioEventos: " + criterioEventos
camposEventos = "id, codigo, descricao, inicioVigencia, tipo, naturezaRubrica, classificacao, unidade, taxa, enviaEsocial, codigoEsocial, tabelaRubricas, tetoRemuneratorio, ato(numeroOficial), enviaTransparencia, processamentoMensal, observacao, compoemHorasMes, incideDsr, calcularPorUltimo, enviaRais, camposAdicionais(betha_siope_padrao(gerar_siope)), processamentoMensal, processamentoFerias, processamento13Salario, processamentoRescisao"
fonteConfiguracaoEvento.busca(criterio: criterioEventos, campos: camposEventos).each { itemEvento ->
  //imprimir itemEvento
  
  
  camposProcessamentos = [
    "MENSAL": itemEvento.processamentoMensal, 
    "FERIAS": itemEvento.processamentoFerias, 
    "DECIMO_TERCEIRO_SALARIO": itemEvento.processamento13Salario, 
    "RESCISAO": itemEvento.processamentoRescisao 
  ]
  processamentos = getProcessamentosEvento(camposProcessamentos)
  
  if (pProcessamentos && !(pProcessamentos.intersect(processamentos))) {
    return
  }
  
  enviaSiop = itemEvento.camposAdicionais.betha_siope_padrao.gerar_siope?.descricao?:"Sim"
  
  if (pEnviaSiope && enviaSiop != pEnviaSiope) {
    return
  }
  
  registro << [
    id: itemEvento.id,
    codigo: itemEvento.codigo, 
    descricao: itemEvento.descricao, 
    competencia: itemEvento.inicioVigencia.format("MM/yyyy"), 
    tipo: utilEvento.getTipo(itemEvento.tipo), 
    naturezaRubrica: utilEvento.getNaturezaRubrica(itemEvento.naturezaRubrica),
    classificacao: utilEvento.getClassificacao(itemEvento.classificacao),
    unidade: utilEvento.getUnidade(itemEvento.unidade),
    taxa: itemEvento.taxa,
    enviaEsocial: getSimNao(itemEvento.enviaEsocial), 
    codigoEsocial: itemEvento.codigoEsocial, 
    tabelaRubricas: itemEvento.tabelaRubricas, 
    tetoRemuneratorio: getSimNao(itemEvento.tetoRemuneratorio),
    ato: itemEvento.ato.numeroOficial,
    enviaTransparencia: getSimNao(itemEvento.enviaTransparencia),
    processamentos: getProcessamentos(processamentos),
    observacao: itemEvento.observacao,
    compoemHorasMes: getSimNao(itemEvento.compoemHorasMes),
    incideDsr: getSimNao(itemEvento.incideDsr),
    calcularPorUltimo: getSimNao(itemEvento.calcularPorUltimo),
    enviaRais:  getSimNao(itemEvento.enviaRais),
    motivoRescisao: getMotivosRescisao(itemEvento.id),
    enviaSiop: enviaSiop,
  ]
    
  
}

registro = registro.sort { it.codigo }

registro.each {
  fonte.inserirLinha(it)
}


def getMotivosRescisao(idEvento) {
  //return fonteConfiguracaoEvento.buscaMotivosRescisao(campos: "descricao, id",parametros:[idConfiguracaoEvento: idEvento]).collect {[descricao: it.descricao]} 
  return fonteConfiguracaoEvento.buscaMotivosRescisao(campos: "descricao, id",parametros:[idConfiguracaoEvento: idEvento]).collect { it.descricao }?.join(', ') 
}

def getSimNao(pBoolean) {
  return pBoolean? "Sim" : "Não"
}

def getProcessamentosEvento(pListaProcessamentos) {
  def listaProcessamentos = []
  pListaProcessamentos.each { proc, subProc ->
    if (subProc) {
      listaProcessamentos << proc
    }
  }
  return listaProcessamentos
}

def verificaCriterio() {
  if (criterioEventos) {
    criterioEventos += " and "
  }
}

def getProcessamentos(listaProcessamentos) {
  tiposProcessamento = [
    MENSAL                  : 'Mensal',
    DECIMO_TERCEIRO_SALARIO : '13° Salário',
    RESCISAO                : 'Rescisão',
    FERIAS                  : 'Férias'
  ]
  return listaProcessamentos.collect { tiposProcessamento[it] }.join(", ")
}

retornar fonte 