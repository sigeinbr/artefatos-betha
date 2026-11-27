// [AGENTE] Conferência - compras  (diagnóstico do julgamento GLOBAL; só leitura)
// Demanda: 2026-11-27-itatiaia-economicidade-licitacoes (versão 4)
// Compara, por processo GLOBAL homologado em 2025, o caminho da fonte (vencedor em processosAdministrativoGlobal + todos os itens dele)
// com o da proposta classificada (participanteClassificacao VENCEU/CREDENCIADO).
procs = [:]
percorrer (Dados.compras.v1.processosAdministrativos.atosFinais.busca(
    criterio: "(tipoAto = 'HOMOLOGACAO_E_ADJUDICACAO' or tipoAto = 'HOMOLOGACAO_RATIFICACAO') and dhAto >= '2025-01-01 00:00:00' and dhAto <= '2025-12-31 23:59:59'",
    campos: "processoAdministrativo(id, numeroProcesso, parametroExercicio(exercicio), formaJulgamento(tipoJulgamento))")) { a ->
  pa = a.processoAdministrativo
  se (pa.formaJulgamento?.tipoJulgamento == 'GLOBAL' && !procs[pa.id]) {
    procs[pa.id] = [nome: "${pa.numeroProcesso}/${pa.parametroExercicio?.exercicio}".toString(), homA: 0, homB: 0, itensA: [:], itensB: [:], vencedores: 0, situacoes: [:]]
  }
}
ids = procs.keySet().toList()
vencedores = []
percorrer (Dados.compras.v1.processosAdministrativoGlobal.participantes.itens.busca(
    criterio: "processoAdministrativo.id in (${ids.join(', ')}) and situacao in ('VENCEU','CREDENCIADO')",
    campos: "participante(id), processoAdministrativo(id)")) { g ->
  se (!(g.participante.id in vencedores)) {
    vencedores << g.participante.id
    procs[g.processoAdministrativo.id].vencedores = procs[g.processoAdministrativo.id].vencedores + 1
  }
}
percorrer (Dados.compras.v1.processosAdministrativos.participantes.itens.busca(
    criterio: "participante.id in (${vencedores.join(', ')})",
    campos: "valorTotal, item(id), processoAdministrativo(id), participanteClassificacao(situacao)")) { i ->
  p = procs[i.processoAdministrativo.id]
  se (p) {
    p.homA = p.homA + (i.valorTotal ?: 0)
    p.itensA["" + i.item?.id] = verdadeiro
    s = "" + i.participanteClassificacao?.situacao
    p.situacoes[s] = (p.situacoes[s] ?: 0) + 1
  }
}
percorrer (Dados.compras.v1.processosAdministrativos.participantes.itens.busca(
    criterio: "processoAdministrativo.id in (${ids.join(', ')}) and participanteClassificacao.situacao in ('VENCEU','CREDENCIADO')",
    campos: "valorTotal, item(id), processoAdministrativo(id)")) { i ->
  p = procs[i.processoAdministrativo.id]
  p.homB = p.homB + (i.valorTotal ?: 0)
  p.itensB["" + i.item?.id] = verdadeiro
}
dif = procs.values().findAll { (it.homA - it.homB).abs() > 0.009 }.collect {
  "${it.nome} fonte=${it.homA}(${it.itensA.size()} itens) classif=${it.homB}(${it.itensB.size()} itens) vencedores=${it.vencedores} situacoesNaFonte=${it.situacoes}"
}
suspender("GLOBAL processos=${procs.size()} homFonte=${procs.values().sum { it.homA } ?: 0} homClassif=${procs.values().sum { it.homB } ?: 0} divergentes=${dif.size()} ${dif.take(6)}")
// 2026-11-27
