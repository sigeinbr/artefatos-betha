utilParam = importar('utilitario_parametro')
histMatricula = importar('dados_historico_matricula')

esquema = [
  matricula: Esquema.caracter,
  nome: Esquema.caracter,
  dataPagamento: Esquema.caracter,
  processamento: Esquema.caracter,
  valorLiquido: Esquema.numero,
  valorBruto: Esquema.numero,
  eventosEsocial: Esquema.caracter,
  eventosTransparencia: Esquema.caracter,
  listaErros: Esquema.objeto([
    descricao: Esquema.caracter
  ]),
  listaAvisos: Esquema.objeto([
    descricao: Esquema.caracter
  ])
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteRemuneracoes = Dados.folha.v2.remuneracoes;
fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento;
fonteManutencaoEstabelecimento = Dados.folha.v2.manutencaoEstabelecimento;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

pCompetencia = parametros.pCompetencia.valor
pProcessamentos = parametros.pProcessamentos.selecionados
pSubTipoProcessamento = parametros.pSubTipoProcessamento.selecionados
pTipo = parametros.pTipo.selecionado?.valor?:"TODOS"
pSelecaoAvancada = parametros.pSelecaoAvancada.selecionados
pTetoSalarial = parametros.pTetoSalarial.valor

competenciaDataFinal = utilParam.retornaInicioFimMes(pCompetencia).fim
pCompetencia = competenciaDataFinal.format('yyyy-MM')
competenciaFormatada = competenciaDataFinal.format('MM/yyyy')
competenciaLocalDate = competenciaDataFinal?.formatar("yyyy-MM-dd") + 'T00:00:00.000'
hoje = Datas.hoje().format("yyyy-MM")


filtroSelecaoAvancada = ''
if (pSelecaoAvancada) {
  filtroSelecaoAvancada = "id in (${pSelecaoAvancada.join(',')})"
}

if (!pTetoSalarial) {
  tetoSalarial = fonteManutencaoEstabelecimento.busca(criterio: "entidade = $contextoExecucao.idEntidade and inicioVigencia <= '$pCompetencia'", campos: "tetoSalarial", ordenacao: "inicioVigencia desc", primeiro: true)?.tetoSalarial?:0
} else {
  tetoSalarial = pTetoSalarial
}

if (!tetoSalarial) {
  suspender('Para emitir o relatório é necessário preencher o campo "Teto salarial" em "Manutenções de estabelecimento" na competência ' + competenciaFormatada + ' ou preencher o parâmetro "Teto salarial".')
}

param = [selecaoAvancada: filtroSelecaoAvancada]

if (filtroSelecaoAvancada) { 
  param << [vigenciaHistoricaSelecao: competenciaLocalDate]
}

criterioFolha = "competencia = '$pCompetencia'"

if (pProcessamentos) {
  criterioFolha += " and tipoProcessamento in ('${pProcessamentos.join("','")}')"
}
if (pSubTipoProcessamento) {
  criterioFolha += " and subTipoProcessamento in ('${pSubTipoProcessamento.join("','")}')"
}

camposFolha = "matricula(id, pessoa(id, nome), codigoMatricula(numero, contrato), contaBancariaPagamento(id)), dataPagamento, tipoProcessamento, subTipoProcessamento, valorLiquido"
camposFolha += ", eventos(id, configuracaoEventoId, replicado, folhaId, classificacaoEvento, valorReferencia, valorCalculado, codigoEvento, tipo)"
dadosRemuneracoes = fonteRemuneracoes.buscaComEventos(criterio: criterioFolha, campos: camposFolha, parametros: param).collect { it }


idsConfigEventos = dadosRemuneracoes.eventos.configuracaoEventoId.flatten().unique()
idsMatriculas = dadosRemuneracoes.matricula.id.flatten().unique()

mapConfigEventos = getMapConfigEventos(idsConfigEventos, competenciaLocalDate)
mapMatriculasHistoricas = [:]

if (hoje != pCompetencia) {
  camposHistorico = "id, origem(id), pessoa(id, nome), codigoMatricula(numero, contrato), contaBancariaPagamento(id)"
  mapMatriculasHistoricas = histMatricula.getMapHistoricos(idsMatriculas, competenciaLocalDate, camposHistorico)
} 

registro = []
setEventosEsocial = [].toSet()
setEventosTransparencia = [].toSet()

dadosRemuneracoes.each { folha ->
  //imprimir folha.matricula.contaBancariaPagamento
  
  def listaErros = []
  def listaAvisos = []
  
  if (mapMatriculasHistoricas[folha.matricula.id]) {
    matricula = mapMatriculasHistoricas[folha.matricula.id]
  } else {
    matricula = folha.matricula
  }
  
  objEventos = getEventos(folha.eventos)
  
  errosAlertasEventos = getErrosAlertasEventos(objEventos)
  errosAlertasMatricula = getErrosAlertasMatricula(matricula)
  
  
  
  if (pTipo in ["ERROS", "TODOS"]) {
    listaErros.addAll(errosAlertasEventos.listaErros)
    listaErros.addAll(errosAlertasMatricula.listaErros)
  }
  if (pTipo in ["ALERTAS", "TODOS"]) {
    listaAvisos.addAll(errosAlertasEventos.listaAvisos)
    listaAvisos.addAll(errosAlertasMatricula.listaAvisos)
  }
  
  if (!listaErros && !listaAvisos) {
    return
  }
  def valorLiquido = objEventos.valorLiquido
  def valorBruto = objEventos.valorBruto
  
  //imprimir errosAlertas
  
  //imprimir listaErros
  
  
  registro << [
    
    matricula: matricula.codigoMatricula.numero,
    nomeSocial: getNomeSocial(matricula.pessoa.id),
    nome: nomeSocial ?: matricula.pessoa.nome,
    dataPagamento: folha.dataPagamento.format("dd/MM/yyyy"),
    processamento: getDescricaoProcessamento(folha.tipoProcessamento, folha.subTipoProcessamento),
    valorLiquido: valorLiquido,
    valorBruto: valorBruto,
    listaErros: listaErros,
    listaAvisos: listaAvisos,
  ]
  
}

listEventosEsocial = setEventosEsocial.toList().sort()
listEventosTransparencia = setEventosTransparencia.toList().sort()

registro.each {
  
  it << [
    eventosEsocial: listEventosEsocial.join(', '),
    eventosTransparencia: listEventosTransparencia.join(', ')
  ]
  
  fonte.inserirLinha(it)
}

if (!registro) {
  fonte.inserirLinha([
    eventosEsocial: listEventosEsocial.join(', '),
    eventosTransparencia: listEventosTransparencia.join(', ')
  ])
}


def getErrosAlertasEventos(pObjEventos) {

  def valorBruto = pObjEventos.valorBruto
  def valorLiquido = pObjEventos.valorLiquido
  def valorReplicas = pObjEventos.valorReplicas
  def listaErros = []
  def listaAvisos = []
  
  if (valorLiquido < 0) {
    listaErros << [descricao: "Folha com líquido negativo"]
  } else if (valorLiquido == 0) {
    listaAvisos << [descricao: "Folha com líquido zerado"]
  } else if (valorBruto > tetoSalarial) {
    listaErros << [descricao: "Folha com valor superior ao teto salarial do Município"]
  }
  
  if (valorReplicas != 0) {    
    listaErros << [descricao: "Folha com líquido incorreto"]
  }
  
  if (pObjEventos.eventosEsocial) {
    setEventosEsocial.addAll(pObjEventos.eventosEsocial)
  }
  if (pObjEventos.eventosTransparencia) {
    setEventosTransparencia.addAll(pObjEventos.eventosTransparencia)
  }
  
  return [
    listaErros: listaErros,
    listaAvisos: listaAvisos
  ]
  
}

def getErrosAlertasMatricula(pMatricula) { 
  def listaErros = []
  def listaAvisos = []
  if (!pMatricula.contaBancariaPagamento) {
    listaAvisos << [descricao: "Matrícula sem conta bancária de pagamento cadastrada."]
  }
  
  return [
    listaErros: listaErros,
    listaAvisos: listaAvisos
  ]
}

def getEventos(eventos) {

  def valorReplicas = 0
  def valorBruto = 0
  def valorLiquido = 0
  def eventosEsocial = []
  def eventosTransparencia = []
  
  eventos.each {
    
    if (it.tipo in ["VENCIMENTO", "DESCONTO"]) {

      config = mapConfigEventos[it.configuracaoEventoId]
      
      if (it.tipo == "VENCIMENTO") {
        valorBruto += it.valorCalculado
        valorLiquido += it.valorCalculado
       
        
        if (it.replicado) {
          valorReplicas += it.valorCalculado
        }
      } else if (it.tipo == "DESCONTO") {
        valorLiquido -= it.valorCalculado
        if (it.replicado) {
          valorReplicas -= it.valorCalculado
        }
      }
      //imprimir config
      if (!config.enviaEsocial) {
        eventosEsocial << it.codigoEvento
      } else if (!config.codigoEsocial || !config.naturezaRubrica || !config.tabelaRubricas) {
        eventosEsocial << it.codigoEvento
      }
     // imprimir eventosEsocial
      if (!config.enviaTransparencia) {
        eventosTransparencia << it.codigoEvento
      }      
    }
  }

  return [
    valorBruto: valorBruto,
    valorLiquido: valorLiquido,
    valorReplicas: valorReplicas,
    eventosEsocial: eventosEsocial,
    eventosTransparencia: eventosTransparencia
  ]
}

def getValorLiquido(eventos) {
  return eventos.sum { item ->
    item.tipo in ['VENCIMENTO'] ? item.valorCalculado : item.tipo in ['DESCONTO'] ? -item.valorCalculado : 0
  }
}

def getMapConfigEventos(pIdsConfigEventos, pCompetenciaLocalDate) {
  mapConfigEventosAux = [:]
  pIdsConfigEventos.collate(100).each { listIds ->
    criterioConfigEventos = "(origem.id in (${listIds.join(', ')}) or id in (${listIds.join(', ')})) and inicioVigencia <= '$pCompetenciaLocalDate'"
    camposConfigEventos = "id, origem(id), inicioVigencia, enviaTransparencia, enviaEsocial, codigoEsocial, naturezaRubrica, tabelaRubricas"
    fonteConfiguracaoEvento.buscaHistorico(criterio: criterioConfigEventos, campos: camposConfigEventos, ordenacao: "inicioVigencia desc").each { itemHistoricos ->
      
      chave = itemHistoricos.origem.id ?: itemHistoricos.id
      
      if (!mapConfigEventosAux[chave]) {
        mapConfigEventosAux[chave] = itemHistoricos
      }
    }
  }
  return mapConfigEventosAux
}

def getSubProcessamentos(subProc) {
  def subTiposProcessamento = [
    ADIANTAMENTO : 'Adiantamento',
    INTEGRAL     : 'Integral',
    COMPLEMENTAR : 'Complementar'
  ]
  return subTiposProcessamento[subProc]
  //return listaSubProcessamentos.collect { subTiposProcessamento[it] }.join(", ")
}

def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

def getProcessamentos(proc) {
  def tiposProcessamento = [
    MENSAL                  : 'Mensal',
    DECIMO_TERCEIRO_SALARIO : '13° Salário',
    RESCISAO                : 'Rescisão',
    FERIAS                  : 'Férias'
  ]
  return tiposProcessamento[proc]
  //return listaProcessamentos.collect { tiposProcessamento[it] }.join(", ")
}

def getDescricaoProcessamento(proc, subProc) {
  return "${getProcessamentos(proc)} (${getSubProcessamentos(subProc)})"
}



retornar fonte