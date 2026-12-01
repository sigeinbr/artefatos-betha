esquema = [
  pessoa: Esquema.caracter,
  curso: Esquema.caracter,
  instituicaoEnsino: Esquema.caracter,
  frequenciaMinima: Esquema.caracter,
  dataInicial: Esquema.caracter,
  dataFinal: Esquema.caracter
]

// Parâmetros
pPessoa = parametros.pessoa.selecionados.valor
pOrdenar = parametros.ordenar.selecionados.valor
imprimir "pOrdenar = " + pOrdenar
// Critério
filtroPessoaFisicaCurso = ""

if (pPessoa) {
  filtroPessoaFisicaCurso = "pessoaFisica.id in (${pPessoa.join(',')})"
}

// Fontes
fonte = Dados.dinamico.v2.novo(esquema)
fontePessoaFisicaCurso = Dados.rh.v1.pessoaFisicaCurso
fonteCurso = Dados.rh.v1.curso

// Busca
dadosPessoaFisicaCurso = fontePessoaFisicaCurso.busca(
  criterio: filtroPessoaFisicaCurso,
  campos: "pessoaFisica(nome), curso(instituicaoEnsino(razaoSocial), frequenciaMinima, descricao, id), dataInicial, dataFinal"
)

// Ordenação
if ("nome" in pOrdenar) {
  imprimir "ord = nome"
  dadosPessoaFisicaCurso = dadosPessoaFisicaCurso.sort {
    it.pessoaFisica.nome ?: ""
  }
}

if ("dataInicial" in pOrdenar) {
  imprimir "ord = dataInicial"
  dadosPessoaFisicaCurso = dadosPessoaFisicaCurso.sort {
    it.dataInicial
  }
}

//olha o mapa
mapCursos = [:]
fonteCurso = Dados.rh.v1.curso

dadosCursos = fonteCurso.busca(
    campos: "id, cargaHoraria"
)

percorrer(dadosCursos) { itemCurso ->
    mapCursos[itemCurso.id] = itemCurso.cargaHoraria
}

// Montagem das linhas
percorrer(dadosPessoaFisicaCurso) { itemPessoaFisicaCurso ->

  frequenciaMinima = mapCursos[itemPessoaFisicaCurso.curso.id]?:""

  dataFinalFormatada = itemPessoaFisicaCurso.dataFinal?.format("dd/MM/yyyy") ?: ""

  linha = [
    pessoa: itemPessoaFisicaCurso.pessoaFisica.nome,
    curso: itemPessoaFisicaCurso.curso.descricao,
    instituicaoEnsino: itemPessoaFisicaCurso.curso.instituicaoEnsino?.razaoSocial,
    frequenciaMinima: frequenciaMinima,
    dataInicial: itemPessoaFisicaCurso.dataInicial?.format("dd/MM/yyyy") ?: "",
    dataFinal: dataFinalFormatada == "01/01/1800" ? "" : dataFinalFormatada
  ]

  fonte.inserirLinha(linha)
}

retornar fonte