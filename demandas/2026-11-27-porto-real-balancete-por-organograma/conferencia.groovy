// [AGENTE] Conferência - almoxarifado  (reescrito a cada demanda; só leitura)
// Demanda: 2026-11-27-porto-real-balancete-por-organograma
// Rota independente do balancete: soma as NOTAS (entradaMaterial / saidaMaterial, valorTotalItens, FINALIZADA)
// por entidade/organograma da nota, em vez do movimentoAlmoxarifado. Período 2025; saldo anterior = notas antes de 2025.
g = [:]
soma = { chave, campo, v ->
  x = g[chave] ?: [ant: 0, ent: 0, sai: 0]
  x[campo] = x[campo] + (v ?: 0)
  g[chave] = x
}
percorrer (Dados.almoxarifado.v1.entradaMaterial.busca(
    campos: "dataEntrada, situacaoEntrada, valorTotalItens, entidade(id), organograma(id)",
    criterio: "dataEntrada <= 2025-12-31T23:59:59")) { e ->
  se (e.situacaoEntrada != 'FINALIZADA') { continuar() }
  chave = "${e.entidade?.id}/${e.organograma?.id}".toString()
  se (e.dataEntrada.formatar("yyyy") < "2025") { soma(chave, 'ant', e.valorTotalItens) } senao { soma(chave, 'ent', e.valorTotalItens) }
}
percorrer (Dados.almoxarifado.v1.saidaMaterial.busca(
    campos: "dataSaida, situacaoSaida, valorTotalItens, entidade(id), organograma(id)",
    criterio: "dataSaida <= 2025-12-31T23:59:59")) { s ->
  se (s.situacaoSaida != 'FINALIZADA') { continuar() }
  chave = "${s.entidade?.id}/${s.organograma?.id}".toString()
  se (s.dataSaida.formatar("yyyy") < "2025") { soma(chave, 'ant', -(s.valorTotalItens ?: 0)) } senao { soma(chave, 'sai', s.valorTotalItens) }
}
// Diagnóstico do movimento: sem organograma e organograma diferente do da nota
semOrg = 0
difNota = 0
totMov = 0
percorrer (Dados.almoxarifado.v1.movimentoAlmoxarifado.busca(
    campos: "tipoMovimento, organograma(id), entradaMaterial(organograma(id)), saidaMaterial(organograma(id))",
    criterio: "dataHoraMovimento <= '2025-12-31 23:59:59'")) { m ->
  totMov = totMov + 1
  se (!m.organograma?.id) { semOrg = semOrg + 1 }
  notaOrg = m.tipoMovimento == 'ENTRADA' ? m.entradaMaterial?.organograma?.id : m.saidaMaterial?.organograma?.id
  se (notaOrg != m.organograma?.id) { difNota = difNota + 1 }
}
tAnt = 0
tEnt = 0
tSai = 0
g.each { k, v ->
  tAnt = tAnt + v.ant
  tEnt = tEnt + v.ent
  tSai = tSai + v.sai
}
suspender("CONFERENCIA grupos=${g.size()} saldoAnterior=${tAnt} entradas=${tEnt} saidas=${tSai} saldoAtual=${tAnt + tEnt - tSai} movimentos=${totMov} movSemOrganograma=${semOrg} movOrgDiferenteDaNota=${difNota} porGrupo=${g}")
// 2026-11-27
