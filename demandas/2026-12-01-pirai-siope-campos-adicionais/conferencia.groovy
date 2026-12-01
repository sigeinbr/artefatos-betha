// Conferência independente do SIOPE (Piraí): por outro caminho, conta as matrículas pagas na competência
// (MENSAL/INTEGRAL) cujo organograma ATUAL está nas seleções Fundeb e que têm os 3 campos adicionais preenchidos.
// Só leitura. Saída por suspender (só contagens).
COMPETENCIA = "2026-10"
SELECOES = ["FOLHA - Educ s/ Fund", "FOLHA - Fundeb"]

organs = [:]
nomesSel = []
percorrer(Dados.pessoal.v2.selecaoAvancada.buscaSelecaoAvancada(campos: "id, descricao, organogramas(id)")) { s ->
  se(s.descricao in SELECOES) {
    nomesSel << s.descricao
    percorrer(s.organogramas) { o -> organs[o.id] = 1 }
  }
}

rem = Dados.folha.v2.remuneracoes.busca(
  criterio: "competencia = '$COMPETENCIA' and tipoProcessamento = 'MENSAL' and subTipoProcessamento = 'INTEGRAL'",
  campos: "matricula(id, organograma(id))")

pagas = [:]
noFundeb = [:]
completas = [:]
semLocal = [:]
semCat = [:]
semSeg = [:]
percorrer(rem) { r ->
  pagas[r.matricula.id] = 1
  se(r.matricula.organograma?.id in organs) { noFundeb[r.matricula.id] = 1 }
}

// Campos adicionais pela fonte de matrículas, em blocos de 300 ids
ids = noFundeb.keySet().toList()
CAMPOS = "id, funcionario(camposAdicionais(padrao(codigo_do_local_do_exerci, categoria_profissional_si, segmento_de_atuacao)))"
percorrer(ids.collate(300)) { bloco ->
  percorrer(Dados.pessoal.v2.matriculas.busca(campos: CAMPOS, criterio: "id in (" + bloco.join(",") + ")")) { m ->
    id = m.id
    pad = m.funcionario?.camposAdicionais?.padrao ?: [:]
    l = pad['codigo_do_local_do_exerci']?.descricao
    c = pad['categoria_profissional_si']?.descricao
    g = pad['segmento_de_atuacao']?.descricao
    se(!l) { semLocal[id] = 1 }
    se(!c) { semCat[id] = 1 }
    se(!g) { semSeg[id] = 1 }
    se(l && c && g) { completas[id] = 1 }
  }
}
suspender("CONFERENCIA selecoes=$nomesSel organogramas=${organs.size()} pagas=${pagas.size()} noFundeb=${noFundeb.size()} completas=${completas.size()} semLocal=${semLocal.size()} semCategoria=${semCat.size()} semSegmento=${semSeg.size()}")
