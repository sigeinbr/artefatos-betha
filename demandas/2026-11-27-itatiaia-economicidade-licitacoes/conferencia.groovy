// [AGENTE] Conferência - compras  (reescrito a cada demanda; só leitura)
// Demanda: 2026-11-27-itatiaia-economicidade-licitacoes (versão 2)
// Rota independente da fonte:
//  - ITEM e GLOBAL: propostas com participanteClassificacao VENCEU/CREDENCIADO (sem separar os dois);
//  - LOTE: itens de cada lote por processosAdministrativos.lotes.itens + vencedor de cada lote por lote.id (a fonte usa o número do lote no item).
// O estimado de cada item conta uma vez só. Período 2025, sem filtros.
procs = [:]
percorrer (Dados.compras.v1.processosAdministrativos.atosFinais.busca(
    criterio: "(tipoAto = 'HOMOLOGACAO_E_ADJUDICACAO' or tipoAto = 'HOMOLOGACAO_RATIFICACAO') and dhAto >= '2025-01-01 00:00:00' and dhAto <= '2025-12-31 23:59:59'",
    campos: "processoAdministrativo(id, valorTotalItens, formaJulgamento(tipoJulgamento))")) { a ->
  pa = a.processoAdministrativo
  se (!procs[pa.id]) {
    procs[pa.id] = [jul: "" + pa.formaJulgamento?.tipoJulgamento, total: pa.valorTotalItens ?: 0, prev: 0, hom: 0]
  }
}
vistos = [:]
soma = { idProc, idItem, prev, hom ->
  p = procs[idProc]
  se (p) {
    se (!vistos["" + idItem]) {
      vistos["" + idItem] = verdadeiro
      p.prev = p.prev + (prev ?: 0)
    }
    p.hom = p.hom + (hom ?: 0)
  }
}
idsItemGlobal = procs.findAll { k, v -> v.jul != 'LOTE' }.keySet().toList()
idsLote = procs.findAll { k, v -> v.jul == 'LOTE' }.keySet().toList()
idsItemGlobal.collate(100).each { lote ->
  percorrer (Dados.compras.v1.processosAdministrativos.participantes.itens.busca(
      criterio: "processoAdministrativo.id in (${lote.join(', ')}) and participanteClassificacao.situacao in ('VENCEU','CREDENCIADO')",
      campos: "valorTotal, item(id, total), processoAdministrativo(id)")) { i ->
    soma(i.processoAdministrativo.id, i.item?.id, i.item?.total, i.valorTotal)
  }
}
idsLote.collate(100).each { lote ->
  ganhou = [:]
  vencedores = []
  percorrer (Dados.compras.v1.processosAdministrativos.participantes.classificacoes.busca(
      criterio: "processoAdministrativo.id in (${lote.join(', ')}) and situacao in ('VENCEU','CREDENCIADO')",
      campos: "participante(id), lote(id)")) { c ->
    ganhou["${c.participante.id}/${c.lote?.id}".toString()] = verdadeiro
    se (!(c.participante.id in vencedores)) { vencedores << c.participante.id }
  }
  loteDoItem = [:]
  totalDoItem = [:]
  percorrer (Dados.compras.v1.processosAdministrativos.lotes.itens.busca(
      criterio: "id.processoAdministrativoLote.processoAdministrativo.id in (${lote.join(', ')})",
      campos: "id(processoAdministrativoLote(id), processoAdministrativoItem(id, total))")) { li ->
    loteDoItem["" + li.id.processoAdministrativoItem.id] = li.id.processoAdministrativoLote.id
    totalDoItem["" + li.id.processoAdministrativoItem.id] = li.id.processoAdministrativoItem.total
  }
  vencedores.collate(100).each { pids ->
    percorrer (Dados.compras.v1.processosAdministrativos.participantes.itens.busca(
        criterio: "participante.id in (${pids.join(', ')})",
        campos: "valorTotal, participante(id), processoAdministrativo(id), item(id)")) { i ->
      idLote = loteDoItem["" + i.item?.id]
      se (ganhou["${i.participante.id}/${idLote}".toString()]) {
        soma(i.processoAdministrativo.id, i.item?.id, totalDoItem["" + i.item?.id], i.valorTotal)
      }
    }
  }
}
tPrev = 0
tHom = 0
tTotal = 0
porJul = [:]
procs.each { k, p ->
  tPrev = tPrev + p.prev
  tHom = tHom + p.hom
  tTotal = tTotal + p.total
  j = porJul[p.jul] ?: [n: 0, prev: 0, hom: 0]
  j.n = j.n + 1
  j.prev = j.prev + p.prev
  j.hom = j.hom + p.hom
  porJul[p.jul] = j
}
acima = procs.values().findAll { it.prev > it.total + 0.01 }.size()
semVencedor = procs.values().findAll { it.hom == 0 }.size()
suspender("CONFERENCIA processos=${procs.size()} previstoItensHomologados=${tPrev} homologado=${tHom} totalDosProcessos=${tTotal} " +
  "porJulgamento=${porJul.collectEntries { k, v -> [(k): "${v.n}/${v.prev}/${v.hom}"] }} procPrevistoAcimaDoTotal=${acima} procSemHomologado=${semVencedor}")
// 2026-11-27
