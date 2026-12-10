// [AGENTE] Conferência - tributos  (reescrito a cada demanda; só leitura)
// Demanda 2026-12-10-sapucaia-listagem-economicos-filtros
// Caminho independente da fonte: conta os econômicos por situação e, entre os "Em atividade"
// (mesmo critério da fonte para INICIO), cruza o tipo de pessoa lido no econômico e na fonte
// de contribuintes com nfseAutorizado. Só leitura; resultado sai pelo suspender.

situacoesAtivas = ['INICIO', 'REGULAR', 'REINICIO', 'ATIVADO']

// 1. Todos os econômicos: situação, NFS-e, tipo de pessoa como vem no econômico
porSituacao = [:]
porSitTipo = [:]
econ = []
Dados.tributos.v2.economicos.busca(campos: "id, situacao, nfseAutorizado, contribuinte(id, tipoPessoa)").each { e ->
  sit = "${e.situacao?.valor}"
  porSituacao[sit] = (porSituacao[sit] ?: 0) + 1
  ks = "${sit}/${e.contribuinte?.tipoPessoa?.valor}/${e.nfseAutorizado?.valor}"
  porSitTipo[ks] = (porSitTipo[ks] ?: 0) + 1
  se (situacoesAtivas.find { it == sit } != nulo) {
    econ << [idContrib: e.contribuinte?.id?.toString(), tipoEcon: e.contribuinte?.tipoPessoa?.valor ?: "VAZIO", nfse: e.nfseAutorizado?.valor ?: "VAZIO"]
  }
}

// 2. Tipo de pessoa pela fonte de contribuintes, em lotes
tipoDo = [:]
econ.collect { it.idContrib }.findAll { it }.unique().collate(200).each { lote ->
  Dados.tributos.v2.contribuintes.busca(criterio: "id in (${lote.join(',')})", campos: "id, tipoPessoa").each { c ->
    tipoDo[c.id.toString()] = c.tipoPessoa?.valor ?: "VAZIO"
  }
}

// 3. Cruzamentos
contEcon = [:]
contContrib = [:]
econ.each { e ->
  k1 = "${e.tipoEcon}/${e.nfse}"
  contEcon[k1] = (contEcon[k1] ?: 0) + 1
  k2 = "${tipoDo[e.idContrib] ?: 'SEMCONTRIB'}/${e.nfse}"
  contContrib[k2] = (contContrib[k2] ?: 0) + 1
}
texto = "CONFERENCIA situacoes: " + porSituacao.collect { k, v -> "${k} -> ${v}" }.join('; ')
texto += " || emAtividade -> ${econ.size()} | tipoNoEconomico: " + contEcon.collect { k, v -> "${k} -> ${v}" }.join('; ')
texto += " | tipoNoContribuinte: " + contContrib.collect { k, v -> "${k} -> ${v}" }.join('; ')
// 4. Busca igual à da fonte (sem campos): o que vem em contribuinte.tipoPessoa
semCampos = [:]
totalSemCampos = 0
Dados.tributos.v2.economicos.busca(criterio: "situacao in ('INICIO', 'REGULAR', 'REINICIO', 'ATIVADO')", ordenacao: "codigo").each { e ->
  totalSemCampos++
  k = e.contribuinte?.tipoPessoa == nulo ? "NULO" : "${e.contribuinte?.tipoPessoa?.valor}"
  semCampos[k] = (semCampos[k] ?: 0) + 1
}
texto += " || buscaSemCampos -> ${totalSemCampos}: " + semCampos.collect { k, v -> "${k} -> ${v}" }.join('; ')
texto += " || porSituacaoTipoNfse: " + porSitTipo.sort { it.key }.collect { k, v -> "${k} -> ${v}" }.join('; ')
// 5. Critério nfseAutorizado na busca (como a fonte faz)
porCriterio = [:]
['SIM', 'NAO'].each { v ->
  Dados.tributos.v2.economicos.busca(criterio: "situacao in ('INICIO', 'REGULAR', 'REINICIO', 'ATIVADO') and nfseAutorizado = '${v}'", ordenacao: "codigo").each { e ->
    kc = "${v}/${e.contribuinte?.tipoPessoa?.valor}"
    porCriterio[kc] = (porCriterio[kc] ?: 0) + 1
  }
}
texto += " || criterioNfse: " + porCriterio.collect { k, v -> "${k} -> ${v}" }.join('; ')
suspender(texto)
