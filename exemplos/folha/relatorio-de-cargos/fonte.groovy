esquema = [
  descricao: Esquema.caracter,
  cbo: Esquema.caracter,
  codigoESocial: Esquema.caracter,
  tipo: Esquema.caracter,
  quadroCargos: Esquema.caracter,
  dataVigorar: Esquema.caracter,
  ato: Esquema.caracter,
  remuneracoes: Esquema.objeto([
    nivel: Esquema.caracter,
    valorNivel: Esquema.numero,
    classeReferenciaInicial: Esquema.caracter,
    valorClasseReferenciaInicial: Esquema.numero,
    classeReferenciaFinal: Esquema.caracter,
    valorClasseReferenciaFinal: Esquema.numero
  ])
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteCargo = Dados.pessoal.v2.cargo;

pDataVigorarInicial = parametros.pDataVigorarInicial.valor
pDataVigorarFinal = parametros.pDataVigorarFinal.valor
pTipo = parametros.pTipo.selecionados?.valor.collect { it.toLong() }
pQuadro = parametros.pQuadro.selecionados?.valor.collect { it.toLong() }
pSituacao = parametros.pSituacao.selecionado?.valor
pRemuneracoes = parametros.pRemuneracoes.selecionado?.valor



criterioCargo = "origem.id is null"

if (pSituacao == "ATIVO") {
  criterioCargo += " and extinto = false"
} else if (pSituacao == "EXTINTO") {
  criterioCargo += " and extinto = true"
}

listaClosures = []

if (pDataVigorarInicial) {
  listaClosures << { it.ato?.dataVigorar >= pDataVigorarInicial}
}
if (pDataVigorarFinal) {
  listaClosures << { it.ato?.dataVigorar <= pDataVigorarFinal && it.ato?.dataVigorar != null }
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


camposCargo = "id, descricao, codigoESocial, extinto, cbo(codigoClassificacao, descricao), tipo(id, descricao, classificacao), inicioVigencia, quadroCargos(id, descricao, inicioVigencia), ato(numeroOficial, dataVigorar, tipo(descricao)), remuneracoes(nivelSalarial(descricao, valor), classeReferenciaFinal(classe, referencia, valor), classeReferenciaInicial(classe, referencia, valor))"
dadosCargo = fonteCargo.buscaTodos(criterio: criterioCargo, campos: camposCargo, valorPadrao: false).grep ( closure )

registro = []
percorrer (dadosCargo) { itemCargo ->
  
  //imprimir itemCargo
  
  registro << [
    descricao: itemCargo.descricao.toUpperCase(),
    cbo: itemCargo.cbo?.codigoClassificacao?:"",
    codigoESocial: itemCargo.codigoESocial,
    tipo: itemCargo.tipo?.descricao?:"",
    quadroCargos: itemCargo.quadroCargos?.descricao?:"",
    ato: itemCargo.ato?.numeroOficial,
    //ato: getAto(itemCargo.ato),
    dataVigorar: itemCargo.ato?.dataVigorar?.format("dd/MM/yyyy"),
    remuneracoes: getRemuneracoes(itemCargo.remuneracoes),
  ]
 
}

registro = registro.sort { it.descricao }
registro.each {
  imprimir it
   fonte.inserirLinha(it)
}


def getAto(objAto) {
  if (objAto) {
    def numeroOficial = objAto.numeroOficial
    def tipo = objAto.tipo.descricao
    return "${numeroOficial} - ${tipo}"
  }
  return ""
}

def getRemuneracoes(objRemuneracoes) {
  if (objRemuneracoes && pRemuneracoes == "SIM") {
    return objRemuneracoes.collect {
      [
        nivel: it.nivelSalarial.descricao,
        valorNivel: it.nivelSalarial?.valor?:0,
        classeReferenciaInicial: getClasseReferencia(it.classeReferenciaInicial),
        valorClasseReferenciaInicial: it.classeReferenciaInicial?.valor?:0,
        classeReferenciaFinal: getClasseReferencia(it.classeReferenciaFinal),
        valorClasseReferenciaFinal: it.classeReferenciaFinal?.valor?:0,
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
  return ""
}


retornar fonte