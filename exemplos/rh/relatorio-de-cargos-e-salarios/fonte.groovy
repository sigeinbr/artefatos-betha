 esquema = [
   descricao: Esquema.caracter,
   cbo: Esquema.caracter,
   codigoESocial: Esquema.caracter,
   ato: Esquema.caracter,
   dataVigorar: Esquema.caracter,
   situacao: Esquema.caracter,
   tipo: Esquema.caracter,
   quadroCargos: Esquema.caracter,
   qtdeVagasDisponiveis: Esquema.numero,
   qtdeVagasPcd: Esquema.numero,
   qtdeVagasOcupadas: Esquema.numero,
   qtdeVagasTotal: Esquema.numero,
   remuneracoes: Esquema.objeto([
     nivel: Esquema.caracter,
     valorNivel: Esquema.numero,
     classeReferenciaInicial: Esquema.caracter,
     valorClasseReferenciaInicial: Esquema.numero,
     classeReferenciaFinal: Esquema.caracter,
     valorClasseReferenciaFinal: Esquema.numero
   ]),
   cursos: Esquema.objeto([
     descricao: Esquema.caracter,
     tipoCurso: Esquema.caracter,
     frequenciaMinima: Esquema.numero,
     cargaHoraria: Esquema.numero
   ]),   
   organogramas: Esquema.objeto([
     numeroMascarado: Esquema.caracter,
     descricao: Esquema.caracter,
     quantidadeVagas: Esquema.numero,
     quantidadeVagasOcupadas: Esquema.numero
   ]),   
   areasAtuacao: Esquema.objeto([
     descricao: Esquema.caracter,
     quantidadeVagas: Esquema.numero,
     quantidadeVagasOcupadas: Esquema.numero,
     
   ]),
 ]

fonte = Dados.dinamico.v2.novo(esquema)

fonteCargo = Dados.pessoal.v2.cargo;

pDataVigorarInicial = parametros.pDataVigorarInicial.valor
pTipo = parametros.pTipo.selecionados?.valor.collect { it.toLong() }
pQuadro = parametros.pQuadro.selecionados?.valor.collect { it.toLong() }
pSituacao = parametros.pSituacao.selecionado?.valor
pRemuneracoes = parametros.pRemuneracoes.selecionado?.valor
pAreasAtuacao = parametros.pAreasAtuacao.selecionado?.valor
pOrganogramas = parametros.pOrganogramas.selecionado?.valor
pCursos = parametros.pCursos.selecionado?.valor
pQuebra = parametros.pQuebra.selecionado?.valor
pCargo = parametros.pCargo.selecionados?.valor.collect { it.toLong() }
pVagasDisponiveis = parametros.pVagasDisponiveis.selecionado?.valor?:nulo

criterioCargo = "origem.id is null"

if (pSituacao == "ATIVO") {
  criterioCargo += " and extinto = false"
} else if (pSituacao == "EXTINTO") {
  criterioCargo += " and extinto = true"
}

listaClosures = []

if (pDataVigorarInicial) {
  listaClosures << { it?.inicioVigencia >= pDataVigorarInicial}
}

if (pCargo) {
  listaClosures << { it?.id in pCargo}
}

if (pTipo) {
  listaClosures << { it.tipo?.id in pTipo }
}
if (pQuadro) {
  listaClosures << { it.quadroCargos?.id in pQuadro}
}
closure = { valor ->
  listaClosures.every { closure -> closure(valor) }
}

camposCargo = "id, descricao, codigoESocial, extinto, inicioVigencia, quantidadeVagas, quantidadeVagasPcd, quantidadeVagasOcupadas, cbo(codigoClassificacao, descricao), tipo(id, descricao, classificacao), quadroCargos(id, descricao, inicioVigencia), ato(numeroOficial, dataVigorar, tipo(descricao)), remuneracoes(nivelSalarial(descricao, valor), classeReferenciaFinal(classe, referencia, valor), classeReferenciaInicial(classe, referencia, valor)), cursos(id, descricao, tipoCurso, cargaHoraria, frequenciaMinima), organogramas(organograma(id, descricao, numero, numeroMascarado), id, quantidadeVagas, quantidadeVagasOcupadas), areasAtuacao(areaAtuacao(id, descricao), id, quantidadeVagas, quantidadeVagasOcupadas)"
dadosCargo = fonteCargo.buscaTodos(criterio: criterioCargo, campos: camposCargo, valorPadrao: false).grep ( closure )

registro = []
percorrer (dadosCargo) { itemCargo ->
  imprimir "itemCargo: " + itemCargo
  registro << [
    descricao: itemCargo.descricao.toUpperCase(),
    cbo: itemCargo.cbo?.codigoClassificacao?:"",
    codigoESocial: itemCargo.codigoESocial,
    ato: itemCargo.ato?.numeroOficial,
    dataVigorar: itemCargo?.inicioVigencia?.format("dd/MM/yyyy"),
    situacao: itemCargo.extinto ? 'Extinto' : 'Ativo',
    tipo: itemCargo.tipo?.descricao ?: "Não informado",
    quadroCargos: itemCargo.quadroCargos?.descricao ?: "Não informado",
    qtdeVagasDisponiveis: itemCargo?.quantidadeVagas ?: 0,
    qtdeVagasPcd: itemCargo?.quantidadeVagasPcd ?: 0,
    qtdeVagasOcupadas: itemCargo?.quantidadeVagasOcupadas ?: 0,
    qtdeVagasTotal: (itemCargo?.quantidadeVagas + itemCargo?.quantidadeVagasPcd) - itemCargo?.quantidadeVagasOcupadas,
    cursos: getCursosExigidos(itemCargo?.cursos),
    remuneracoes: getRemuneracoes(itemCargo?.remuneracoes),
    organogramas: getOrganogramas(itemCargo?.organogramas),
    areasAtuacao: getAreasAtuacao(itemCargo?.areasAtuacao),
  ]
}

if (pVagasDisponiveis == "COMVAGAS") {
    registro = registro.findAll { it.qtdeVagasDisponiveis - it.qtdeVagasOcupadas != 0 }
} else if (pVagasDisponiveis == "SEMVAGAS") {
    registro = registro.findAll { it.qtdeVagasDisponiveis - it.qtdeVagasOcupadas == 0 }
}

def sorted = registro.sort { a, b -> 
    if (pQuebra == 'tipoCargo') {
        a.tipo <=> b.tipo ?: a.descricao <=> b.descricao
    } else {
        a.descricao <=> b.descricao
    }
}

sorted.each {
    fonte.inserirLinha(it)
}

retornar fonte

// Funções //
def getRemuneracoes(objRemuneracoes) {
  if (objRemuneracoes && pRemuneracoes == "SIM") {
    return objRemuneracoes.collect {
      [
        nivel: it.nivelSalarial.descricao ?:"Não informado",
        valorNivel: it.nivelSalarial?.valor?:0,
        classeReferenciaInicial: getClasseReferencia(it.classeReferenciaInicial) ?:"Não informado",
        valorClasseReferenciaInicial: it.classeReferenciaInicial?.valor?:0,
        classeReferenciaFinal: getClasseReferencia(it.classeReferenciaFinal) ?:"Não informado",
        valorClasseReferenciaFinal: it.classeReferenciaFinal?.valor?:0,
      ]
    }
  }
  return []
}

def getAreasAtuacao(objAreasAtuacao) {
  if (objAreasAtuacao && pAreasAtuacao == "SIM") {
    return objAreasAtuacao.collect {
      [
        descricao: it?.areaAtuacao?.descricao ?:"Não informado",
        quantidadeVagas: it?.quantidadeVagas?:0,
        quantidadeVagasOcupadas: it?.quantidadeVagasOcupadas?:0,
      ]
    }
  }
  return []
}

def getOrganogramas(objOrganogramas) {
  if (objOrganogramas && pOrganogramas == "SIM") {
    return objOrganogramas.collect {
      [
        numeroMascarado: it?.organograma?.numeroMascarado ?:"Não informado",
        descricao: it?.organograma?.descricao ?:"Não informado",
        quantidadeVagas: it?.quantidadeVagas?:0,
        quantidadeVagasOcupadas: it?.quantidadeVagasOcupadas?:0,
      ]
    }
  }
  return []
}

def getCursosExigidos(objCursos) {
  if (objCursos && pCursos == "SIM") {
    imprimir "objCursos: " + objCursos
    return objCursos.collect {
      [
        descricao: it.descricao ?: "Não informado",
        tipoCurso: it?.$tipoCurso?.descricao ?: "Não informado",
        cargaHoraria: it.cargaHoraria ?: 0,
        frequenciaMinima: it.frequenciaMinima ?: 0
      ]
    }
  }
  return []
}

def getClasseReferencia(objClasseReferencia) {
  if (objClasseReferencia) {
    def classe = objClasseReferencia.classe
    def referencia = objClasseReferencia.referencia
    if (classe && referencia) {
      return "${classe} - ${referencia}"
    }
  }
  return "Não informado"
}


