// [AGENTE] Conferência - compras  (diagnóstico do julgamento por LOTE; só leitura)
// Demanda: 2026-11-27-itatiaia-economicidade-licitacoes (versão 3)
// Compara, por processo de LOTE homologado em 2025, o caminho da fonte (número do lote no item) com o da conferência (lotes.itens + lote.id).
procs = [:]
percorrer (Dados.compras.v1.processosAdministrativos.atosFinais.busca(
    criterio: "(tipoAto = 'HOMOLOGACAO_E_ADJUDICACAO' or tipoAto = 'HOMOLOGACAO_RATIFICACAO') and dhAto >= '2025-01-01 00:00:00' and dhAto <= '2025-12-31 23:59:59'",
    campos: "processoAdministrativo(id, numeroProcesso, parametroExercicio(exercicio), formaJulgamento(tipoJulgamento))")) { a ->
  pa = a.processoAdministrativo
  se (pa.formaJulgamento?.tipoJulgamento == 'LOTE' && !procs[pa.id]) {
    procs[pa.id] = [nome: "${pa.numeroProcesso}/${pa.parametroExercicio?.exercicio}".toString(), homA: 0, homB: 0, linhasA: 0, linhasB: 0, semLoteNoItem: 0, lotesVenc: 0]
  }
}
ids = procs.keySet().toList()
porNumero = [:]
porId = [:]
vencedores = []
percorrer (Dados.compras.v1.processosAdministrativos.participantes.classificacoes.busca(
    criterio: "processoAdministrativo.id in (${ids.join(', ')}) and situacao in ('VENCEU','CREDENCIADO')",
    campos: "participante(id), lote(id, numeroLote), processoAdministrativo(id)")) { c ->
  porNumero["${c.participante.id}/${c.lote?.numeroLote}".toString()] = verdadeiro
  porId["${c.participante.id}/${c.lote?.id}".toString()] = verdadeiro
  se (!(c.participante.id in vencedores)) { vencedores << c.participante.id }
  procs[c.processoAdministrativo.id].lotesVenc = procs[c.processoAdministrativo.id].lotesVenc + 1
}
loteDoItem = [:]
percorrer (Dados.compras.v1.processosAdministrativos.lotes.itens.busca(
    criterio: "id.processoAdministrativoLote.processoAdministrativo.id in (${ids.join(', ')})",
    campos: "id(processoAdministrativoLote(id), processoAdministrativoItem(id))")) { li ->
  loteDoItem["" + li.id.processoAdministrativoItem.id] = li.id.processoAdministrativoLote.id
}
vencedores.collate(100).each { pids ->
  percorrer (Dados.compras.v1.processosAdministrativos.participantes.itens.busca(
      criterio: "participante.id in (${pids.join(', ')})",
      campos: "valorTotal, participante(id), processoAdministrativo(id), item(id, loteItem(id(processoAdministrativoLote(id, numeroLote))))")) { i ->
    p = procs[i.processoAdministrativo.id]
    se (p) {
      numero = i.item?.loteItem?.id?.processoAdministrativoLote?.numeroLote
      se (numero == nulo) { p.semLoteNoItem = p.semLoteNoItem + 1 }
      se (porNumero["${i.participante.id}/${numero}".toString()]) {
        p.homA = p.homA + (i.valorTotal ?: 0)
        p.linhasA = p.linhasA + 1
      }
      se (porId["${i.participante.id}/${loteDoItem['' + i.item?.id]}".toString()]) {
        p.homB = p.homB + (i.valorTotal ?: 0)
        p.linhasB = p.linhasB + 1
      }
    }
  }
}
dif = procs.values().findAll { (it.homA - it.homB).abs() > 0.009 }.collect {
  "${it.nome} fonte=${it.homA}(${it.linhasA}) conf=${it.homB}(${it.linhasB}) semLoteNoItem=${it.semLoteNoItem} lotesVenc=${it.lotesVenc}"
}
suspender("LOTE processos=${procs.size()} homFonte=${procs.values().sum { it.homA } ?: 0} homConf=${procs.values().sum { it.homB } ?: 0} divergentes=${dif.size()} ${dif.take(8)}")
// 2026-11-27
