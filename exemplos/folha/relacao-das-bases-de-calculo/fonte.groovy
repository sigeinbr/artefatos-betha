esquema = [
  id       : Esquema.inteiro,
  codigo   : Esquema.caracter, 
  descricao: Esquema.caracter, 
  evento   : Esquema.lista(Esquema.objeto([
    eventoCodigo   : Esquema.inteiro,
    eventoDescricao: Esquema.caracter,
    eventoTipo     : Esquema.caracter
  ]))
]

fonte = Dados.dinamico.v2.novo(esquema)

pTipoBase = parametros.pTipoBase.selecionados?.valor
pOrdenar = parametros.pOrdenar.selecionado?.valor

imprimir "pTipoBase: ${pTipoBase}"

criterioTipoBase = ""

if (pTipoBase) {
  criterioTipoBase += "id in (${pTipoBase.join(',')})"
}

mTipoBase = [:]

Dados.folha.v2.tipoBase.busca(campos: "id, sigla, descricao", criterio: criterioTipoBase).each { itTipoBase ->
  
  mTipoBase[itTipoBase.id] = ["baseCodigo"   : itTipoBase.sigla,
                              "baseDescricao": itTipoBase.descricao,
                              "evento"       : []]
}

registro = []

Dados.folha.v2.configuracaoEvento.busca(campos: "id, codigo, descricao, tipo, compoemBases(id, descricao)").each { itemEvento ->
  
  itemEvento.compoemBases.each { itBase ->
    if (mTipoBase[itBase.id]) {
      mTipoBase[itBase.id].evento << ["eventoCodigo"   : itemEvento.codigo,
                                      "eventoDescricao": itemEvento.descricao,
                                      "eventoTipo"     : getTipoEvento(itemEvento.tipo)]
                                       
    }
  }
}

mTipoBase.each { k, v ->
  registro << [
    id       : k,
    codigo   : v.baseCodigo, 
    descricao: v.baseDescricao, 
    evento   : v.evento
  ]
}

imprimir "mTipoBase: ${mTipoBase}"
imprimir "registro: ${registro}"

if (pOrdenar == "SIGLA") {
  registro = registro.sort { it.codigo }
} else if (pOrdenar == "DESCRICAO") {
  registro = registro.sort { it.descricao }  	
} else {
  registro = registro.sort { it.codigo }
}

registro.each {
  imprimir "it: ${it}"
  fonte.inserirLinha(it)
}

def getTipoEvento(tipoEvento) {
  sDescricaoTipo = ""

  switch (tipoEvento) {
    case 'VENCIMENTO'       : sDescricaoTipo = "Vencimento, provento ou pensão"; break;
    case 'DESCONTO'         : sDescricaoTipo = "Desconto"                      ; break;
    case 'INFORMATIVO_MAIS' : sDescricaoTipo = "Informativo(+)"                ; break;
    case 'INFORMATIVO_MENOS': sDescricaoTipo = "Informativo(-)"                ; break;

  }

  return sDescricaoTipo
}

retornar fonte