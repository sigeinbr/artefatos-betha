// [AGENTE] Conferência - tesouraria  (reescrito a cada demanda; só leitura)
// Demanda: 2026-11-29-itatiaia-pagamentos-por-documento (conferência 1)
// Rota independente da fonte: pagamento de empenho pelos vínculos com a liquidação, despesa extra pelas classificações,
// anulação de pagamento pelos vínculos anulados. Dois períodos: janeiro e o ano de 2025, sem filtro de entidade.
r = { v -> Numeros.arredonda(v ?: 0, 2) }
conf = { ini, fim ->
  pags = [:]
  Dados.contabilidade.v1.pagamentosVinculosLiquidacoes.busca(criterio: "pagamento.data >= $ini and pagamento.data <= $fim", campos: "valor, pagamento(id)").each { v ->
    pags[v.pagamento.id] = (pags[v.pagamento.id] ?: 0) + (v.valor ?: 0)
  }
  des = [:]
  Dados.contabilidade.v1.classificacoesDespesasExtras.busca(criterio: "despesaExtra.baixa.data >= $ini and despesaExtra.baixa.data <= $fim", campos: "valor, despesaExtra(id)").each { c ->
    des[c.despesaExtra.id] = (des[c.despesaExtra.id] ?: 0) + (c.valor ?: 0)
  }
  anP = [:]; foraP = [:]
  Dados.contabilidade.v1.anulacoes.vinculosPagamentosLiquidacoes.busca(criterio: "anulacaoPagamento.anulacao.data >= $ini and anulacaoPagamento.anulacao.data <= $fim",
      campos: "anulacaoPagamento(id, anulacao(valor), pagamento(id))").each { a ->
    ap = a.anulacaoPagamento
    anP[ap.id] = ap.anulacao?.valor ?: 0
    se (!pags[ap.pagamento.id]) { foraP[ap.pagamento.id] = 1 }
  }
  anD = 0; foraD = [:]
  Dados.contabilidade.v1.anulacoes.despesasExtras.busca(criterio: "anulacao.data >= $ini and anulacao.data <= $fim", campos: "anulacao(valor), despesaExtra(id)").each { a ->
    anD += (a.anulacao?.valor ?: 0)
    se (!des[a.despesaExtra.id]) { foraD[a.despesaExtra.id] = 1 }
  }
  bruto = pags.values().sum(0) + des.values().sum(0)
  anulado = anP.values().sum(0) + anD
  linhas = pags.size() + des.size() + foraP.size() + foraD.size()
  "${ini}..${fim}: linhas=${linhas} (pag=${pags.size()} de=${des.size()} foraPag=${foraP.size()} foraDe=${foraD.size()}) bruto=${r(bruto)} anulado=${r(anulado)} liquido=${r(bruto - anulado)} | brutoPag=${r(pags.values().sum(0))} brutoDe=${r(des.values().sum(0))}"
}
suspender("CONF1 " + conf('2025-01-01', '2025-01-31') + " || " + conf('2025-01-01', '2025-12-31'))
// 2026-11-29
