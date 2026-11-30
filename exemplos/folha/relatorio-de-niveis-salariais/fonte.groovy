utilParam = importar('utilitario_parametro')

esquema = [
  descricao: Esquema.caracter,
  vigencia: Esquema.caracter,
  valor: Esquema.numero,
  cargaHoraria: Esquema.caracter,
  coeficiente: Esquema.caracter,
  plano: Esquema.caracter,
  classesReferencias: Esquema.objeto([
    ordem: Esquema.caracter,
    classe: Esquema.caracter,
    referencia: Esquema.caracter,
    valor: Esquema.numero,
    fator: Esquema.numero
  ])
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteNivelSalarial = Dados.pessoal.v1.nivelSalarial;

pCompetencia = parametros.pCompetencia.valor
pNivelSalarial = parametros.pNivelSalarial.selecionados
pSituacao = parametros.pSituacao.selecionado?.valor
pOrdem = parametros.pOrdem.selecionado?.valor


pDataHistorico = utilParam.retornaInicioFimMes(pCompetencia).fim
ehCompetenciaAtual = verificaCompetencia(pDataHistorico)


mapNiveisSalariais = [:]



campos = "descricao, cargaHoraria, valor, coeficiente, situacao, inicioVigencia, planoCargoSalario(descricao), classesReferencias(id, classe, referencia, classeTce, referenciaTce, fatorValor, ordem)"

criterio = ""



if (ehCompetenciaAtual) {
  if (pNivelSalarial) {
    criterio = "id in (${pNivelSalarial.join(',')})"
  }
  mapNiveisSalariais = fonteNivelSalarial.busca(criterio: criterio, campos: campos, valorPadrao: false).collectEntries { [(it.id): it] }//.groupBy { it.id }
} else {
  if (pNivelSalarial) {
    criterio = "origem.id in (${pNivelSalarial.join(',')}) or id in (${pNivelSalarial.join(',')})"
  }
  fonteNivelSalarial.buscaHistoricos(criterio: criterio, campos: campos, valorPadrao: false).sort { a, b -> b.inicioVigencia <=> a.inicioVigencia }.each {
    chave = it.origem?.id ?: it.id
    if (it.inicioVigencia <= pDataHistorico && !mapNiveisSalariais[chave]) {
      mapNiveisSalariais[chave] = it
    }
  }
}
registro = []

mapNiveisSalariais.each { chave, item ->
  //imprimir item
  
  if (pSituacao && item.situacao != pSituacao) {
    return
  }
  
  registro << [
    descricao: item.descricao.toUpperCase(),
    vigencia: item.inicioVigencia?.format("dd/MM/yyyy"),
    vigenciaSorted: item.inicioVigencia,
    valor: item.valor,
    cargaHoraria: item.cargaHoraria,
    coeficiente: getCoeficiente(item.coeficiente),
    plano: item.planoCargoSalario.descricao,
    classesReferencias: getClassesReferencias(item.classesReferencias, item.valor, item.coeficiente)?.sort { it.ordem }
  ]
}

if (pOrdem == "VIGENCIA") {
  registro = registro.sort { a, b -> b.vigenciaSorted <=> a.vigenciaSorted }
} else if (pOrdem == "VALOR") {
  registro = registro.sort { a, b -> a.valor <=> b.valor }
} else {
  registro = registro.sort { a, b -> a.descricao <=> b.descricao }
}

registro.each {
  fonte.inserirLinha(it)
}

def getCoeficiente(pCoeficiente) {
  if (pCoeficiente == false) {
    return "Não"
  } else if (pCoeficiente == true) {
    return "Sim"
  } 
  return ""
}

def getClassesReferencias(itemClassesReferencias, pValor, pCoeficiente) {

  listaClassesReferencias = []
  
  itemClassesReferencias.each {
    if (pCoeficiente) {
      valorClasse = Numeros.trunca((pValor * it.fatorValor), 2)
    } else {
      valorClasse = it.fatorValor
    }
    listaClassesReferencias << [
      ordem: it.ordem,
      classe: it.classe,
      referencia: it.referencia,
      valor: valorClasse,
      fator: it.fatorValor
    ]
  }
  return listaClassesReferencias
}

def verificaCompetencia(pDataFiltro) {
  def competenciaFiltro = pDataFiltro.format("MM/yyyy")
  def competencialAtual = Datas.hoje().format("MM/yyyy")
  return competenciaFiltro == competencialAtual
}





retornar fonte