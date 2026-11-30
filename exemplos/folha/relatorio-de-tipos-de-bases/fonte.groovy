esquema = [
  sigla: Esquema.caracter,
  descricao: Esquema.caracter,
  classificacao: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteBase = Dados.folha.v2.tipoBase;

pClassificacao = parametros.pClassificacao.selecionados
pOrdenar = parametros.pOrdenar.selecionado?.valor

criterioBase = ""
if (pClassificacao) {
  criterioBase = "classificacao in ('${pClassificacao.join("','")}')"
}
registro = []
fonteBase.busca(criterio: criterioBase, campos: "id, sigla, descricao, classificacao").each { 
  registro << [
    sigla: it.sigla,
    descricao: it.descricao,
    classificacao: getClassificacao(it.$classificacao),
    classificacaoSort: getClassificacao(it.$classificacao)?:"z"
  ]
}

if (pOrdenar == "DESCRICAO") {
  registro = registro.sort { it.descricao }
} else if (pOrdenar == "CLASSIFICACAO") {
  registro = registro.sort { it.classificacaoSort }  	
} else {
  registro = registro.sort { it.sigla }
}

registro.each {
  imprimir it
  fonte.inserirLinha(it)
}

def getClassificacao(classificacao) {
  if (classificacao) {
    return classificacao.descricao
  } else {
    return ""
  }
}

retornar fonte