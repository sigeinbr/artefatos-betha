// [AGENTE] Conferência - patrimonio  (reescrito a cada demanda; só leitura)
// Demanda: 2026-11-26-porto-real-fornecedor-empenho
// Rota independente: soma direta de bens.bemValores.vlAquisicao, sem agrupamento nem mapa.
criterio = "entidade.id = 12101 and dataAquisicao >= 2025-01-01 and dataAquisicao <= 2025-12-31"
bens = Dados.patrimonio.v1.bens.busca(campos: "id, bemValores(vlAquisicao)", criterio: criterio)
n = 0
t = 0
percorrer (bens) { b ->
  n = n + 1
  t = t + (b.bemValores?.vlAquisicao ?: 0)
}
suspender("CONFERENCIA bens=${n} total=${t}")
