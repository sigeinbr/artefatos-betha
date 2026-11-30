utilParam = importar('utilitario_parametro')

def esquemaEvento = Esquema.objeto([
  codigoEvento: Esquema.caracter,
  descricaoEvento: Esquema.caracter,
  tipo: Esquema.caracter,
  valorCalculado: Esquema.numero
])

esquema = [
  quebraCampo: Esquema.caracter,
  descricaoQuebra: Esquema.caracter,
  matriculaId: Esquema.inteiro,
  matricula: Esquema.caracter,
  nome: Esquema.caracter,
  competencia: Esquema.caracter,
  dataPagamento: Esquema.caracter,
  numeroProcessoRRA: Esquema.caracter,
  competenciaDevida: Esquema.caracter,
  eventosVencimento: esquemaEvento,
  eventosDesconto: esquemaEvento,
  valorVencimento: Esquema.numero,
  valorDesconto: Esquema.numero, 
  valorLiquido: Esquema.numero,
  totalEventos: esquemaEvento,
  bases: Esquema.objeto([
    descricaoBase: Esquema.caracter,
    valor: Esquema.numero
  ])
]

pCompetenciaDevida = parametros.pCompetenciaDevida.valor
pCompetenciaCalculo = parametros.pCompetenciaCalculo.valor
pDataPagamentoInicial = parametros.pDataPagamentoInicial.valor?.format('yyyy-MM-dd')
pDataPagamentoFinal = parametros.pDataPagamentoFinal.valor?.format('yyyy-MM-dd')
pProcesso = parametros.pProcesso.selecionados
pMatriculas = parametros.pMatriculas.selecionados
pSelecaoAvancada = parametros.pSelecaoAvancada.selecionados
pTipoPagamento = parametros.pTipoPagamento.selecionados
pQuebra = parametros.pQuebra.selecionado?.valor
pExibirTotalizadorEvento = parametros.pExibirTotalizadorEvento.selecionado?.valor

competenciaDataFinal = utilParam.retornaInicioFimMes(pCompetenciaDevida).fim
pCompetenciaDevida = competenciaDataFinal.format('yyyy-MM')
competenciaLocalDate = competenciaDataFinal?.formatar("yyyy-MM-dd") + 'T00:00:00.000'


fonte = Dados.dinamico.v2.novo(esquema)

fontePagamentoAnterior = Dados.folha.v2.pagamentoAnterior;
fonteRemuneracoes = Dados.folha.v2.remuneracoes;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;



criterioRemuneracao = "tipoProcessamento in ('MENSAL','RESCISAO') and subTipoProcessamento = 'COMPLEMENTAR'"

if (pCompetenciaCalculo) {
 criterioRemuneracao += " and competencia = '$pCompetenciaCalculo'"
}

if (pDataPagamentoInicial) {
  criterioRemuneracao += " and dataPagamento >= $pDataPagamentoInicial"
}

if (pDataPagamentoFinal) {
  criterioRemuneracao += " and dataPagamento <= $pDataPagamentoFinal"
}

filtroSelecaoAvancada = ''
if (pSelecaoAvancada) {
  filtroSelecaoAvancada = "id in (${pSelecaoAvancada.join(',')})"
}

param = [selecaoAvancada: filtroSelecaoAvancada]

if (filtroSelecaoAvancada) {
  param << [vigenciaHistoricaSelecao: competenciaLocalDate]
}



criterioPagamentoAnterior = "competenciaDevida = '$pCompetenciaDevida'"

if (pProcesso) {
  criterioPagamentoAnterior += " and id in (${pProcesso.join(',')})"
}

if (pTipoPagamento) {
  criterioPagamentoAnterior += " and tipoPagamento in ('${pTipoPagamento.join("','")}')"
}


totalEventos = [:]
pagamentosAnteriores = []

fontePagamentoAnterior.busca(criterio: criterioPagamentoAnterior, campos: "numeroProcessoRRA, competenciaDevida, matriculas(id), parcelas(id)").each { itemPagamentoAnterior ->
  criterioRemuneracaoAux = criterioRemuneracao
  if (pMatriculas) {
    criterioRemuneracaoAux += " and matricula.id in (${pMatriculas.join(',')})"
  } else {
    criterioRemuneracaoAux += " and matricula.id in (${itemPagamentoAnterior.matriculas.id.join(',')})"
  }
  //imprimir itemPagamentoAnterior
  
  fonteRemuneracoes.busca(campos: "id, competencia, dataPagamento, pagamentoAnteriorParcela(id), matricula(id, pessoa(id, nome), codigoMatricula(numero, contrato))", criterio: criterioRemuneracaoAux, parametros: param).each { itemRemuneracoes ->
    if (itemRemuneracoes.pagamentoAnteriorParcela.id in itemPagamentoAnterior.parcelas.id) {
      
      matricula = itemRemuneracoes.matricula
      competencia = formataCompetencia(itemRemuneracoes.competencia)
      competenciaSort = itemRemuneracoes.competencia.toString()
      
      quebraCampo = ""
      descricaoQuebra = ""
      quebraSort = ""
      if (pQuebra == "COMPETENCIA") {
        descricaoQuebra = "Competência"
        quebraCampo = competencia
        quebraSort = competenciaSort
      } else if (pQuebra == "PROCESSO") {
        descricaoQuebra = "Processo"
        quebraCampo = itemPagamentoAnterior.numeroProcessoRRA
        quebraSort = itemPagamentoAnterior.numeroProcessoRRA
      }
      
      pagamentosAnteriores << [
        id: itemRemuneracoes.id,
        matriculaId: matricula.id,
        matricula: matricula.codigoMatricula.numero + "/" + matricula.codigoMatricula.contrato,
        nomeSocial: getNomeSocial(matricula.pessoa.id),
        nome: nomeSocial ?: matricula.pessoa.nome,
        competencia: competencia,
        competenciaSort: competenciaSort,
        dataPagamento: itemRemuneracoes.dataPagamento.format('dd/MM/yyyy'),
        numeroProcessoRRA: itemPagamentoAnterior.numeroProcessoRRA,
        competenciaDevida: formataCompetencia(itemPagamentoAnterior.competenciaDevida),
        quebraCampo: quebraCampo,
        descricaoQuebra: descricaoQuebra,
        quebraSort: quebraSort,
        valorVencimento: 0,
        valorDesconto: 0,
        valorLiquido: 0,
        eventosVencimento: [],
        eventosDesconto: [],
        bases: [],
        totalEventos: []
      ]
    }
  }
}

listIdsFolhas = pagamentosAnteriores.collect { it.id }.unique()
mapaEventosDaFolha = [:]
listIdsFolhas.collate(50).each { listIds -> 
  getMapEventosFolhas(listIds)
}
mapBases = [:]
listIdsFolhas.each {
  mapBases[it] = fonteRemuneracoes.buscaComposicoesBasesFolha(campos: "valor, siglaBase, descricaoBase",parametros:["idFolha": it]).groupBy { it.descricaoBase }.collect {
    [
      descricaoBase: it.key,
      valor: it.value.valor.sum()
    ]
  }
}

totalEventos = totalEventos.values().sort { it.codigoEvento }

pagamentosAnteriores = pagamentosAnteriores.sort { a, b -> a.quebraSort <=> b.quebraSort ?: a.matricula <=> b.matricula ?: a.competenciaSort <=> b.competenciaSort }
pagamentosAnteriores = pagamentosAnteriores.groupBy { it.matriculaId }



pagamentosAnteriores.each { matriculaId, folhas ->
  folhas.each { folha ->
    
    bases = mapBases[folha.id]?.sort { it.descricaoBase }?:[]
    eventosVencimento = mapaEventosDaFolha[folha.id]?.vencimento?.sort { it.codigoEvento }?:[]
    eventosDesconto = mapaEventosDaFolha[folha.id]?.desconto?.sort { it.codigoEvento }?:[]
    
    valorVencimento = eventosVencimento?.findAll { it.tipo == "VENCIMENTO" }?.valorCalculado?.sum()?:0
    valorDesconto = eventosDesconto?.findAll { it.tipo == "DESCONTO" }?.valorCalculado?.sum()?:0
    
    valorLiquido = (valorVencimento - valorDesconto)
    folha.eventosVencimento.addAll(eventosVencimento)
    folha.eventosDesconto.addAll(eventosDesconto)
    folha.bases.addAll(bases)
    folha.totalEventos.addAll(totalEventos)
    
    folha.valorVencimento += valorVencimento
    folha.valorDesconto += valorDesconto
    folha.valorLiquido += valorLiquido
    
    
    
    fonte.inserirLinha(folha)
    //imprimir folha
  }
}



def getMapEventosFolhas(folhasIds) {
  fonteRemuneracoes.buscaEventosDeFolhas(campos: "folhaId, id, valorCalculado, codigoEvento, tipo, descricaoEvento", parametros: [folhasIds: folhasIds.join(',')]).each {
    
    if (it.tipo in ['VENCIMENTO', 'INFORMATIVO_MAIS']) {
      tipo = "vencimento"
    } else {
      tipo = "desconto"
    }
    
    if (!mapaEventosDaFolha[it.folhaId]) {
      mapaEventosDaFolha[it.folhaId] = [
        vencimento: [],
        desconto: []
      ]
    }
    
    if (pExibirTotalizadorEvento == "SIM") {
      if (!totalEventos[it.codigoEvento]) {
        totalEventos[it.codigoEvento] = [
          codigoEvento: it.codigoEvento, 
          descricaoEvento: it.descricaoEvento,
          tipo: it.tipo, 
          valorCalculado: it.valorCalculado 
        ]
      } else {
        totalEventos[it.codigoEvento].valorCalculado += it.valorCalculado
      }
    }
    
    mapaEventosDaFolha[it.folhaId][tipo] << it
  }
}

def formataCompetencia(pComp) {
  if (pComp) {
    pComp = pComp.toString()
    return "${pComp[5..6]}/${pComp[0..3]}"
  }
  return ""
}

def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}


retornar fonte