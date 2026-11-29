// 1) Esquema da fonte dinâmica
esquema = [
  exercicio   : Esquema.caracter,
  entidadeId  : Esquema.numero,   // pode usar caracter se preferir
  entidadeNome: Esquema.caracter,
  dataBloqueio: Esquema.caracter  // vamos mandar formatada yyyy-MM-dd
]

// 2) Criação da fonte dinâmica
fonte = Dados.dinamico.v2.novo(esquema)

// 3) Busca dos bloqueios operacionais
fonteBloqueioOperacional = Dados.contabilidade.v1.bloqueioOperacional

dadosBloqueioOperacional = fonteBloqueioOperacional.busca(
    campos: "entidade(databaseId,id, nome, cnpj, fusoHorario, uf, descricaoNatureza, codigoNatureza), exercicio(ano), id, data, motivo"
)

// 4) Ordenação: exercício DESC (do maior para o menor) e entidade ASC
dadosBloqueioOperacional = dadosBloqueioOperacional.sort { a, b ->
    int cmp = b.exercicio.ano <=> a.exercicio.ano   // ano desc
    if (cmp != 0) {
        return cmp
    }
    // se o ano for igual, ordena por nome da entidade (asc)
    return (a.entidade.nome ?: "") <=> (b.entidade.nome ?: "")
}

// 5) Montagem das linhas da fonte
percorrer(dadosBloqueioOperacional) { i ->

    exercicio    = i.exercicio?.ano
    entidadeId   = i.entidade?.id
    entidadeNome = i.entidade?.nome
    dataBloqueio = i.data?.format("dd-MM-yyyy")

    // opcional: log para conferência
    // imprimir "exercicio=${exercicio} | entidade=${entidadeNome} | data=${dataBloqueio}"

    fonte.inserirLinha([
        exercicio   : exercicio,
        entidadeId  : entidadeId,
        entidadeNome: entidadeNome,
        dataBloqueio: dataBloqueio
    ])
}

// 6) Retorno da fonte para o relatório
retornar fonte