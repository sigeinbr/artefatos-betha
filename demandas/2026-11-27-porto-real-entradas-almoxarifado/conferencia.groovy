// [AGENTE] Conferência - almoxarifado  (reescrito a cada demanda; só leitura)
// Demanda: 2026-11-27-porto-real-entradas-almoxarifado
// Rota independente: busca uma janela maior que o período, sem filtrar situação no critério,
// e filtra ano e situação em Groovy; soma valorTotalItens (R$ Entrada = soma dos itens) por entidade/almoxarifado.
criterio = "dataEntrada >= 2024-12-01T00:00:00 and dataEntrada <= 2026-01-31T23:59:59"
entradas = Dados.almoxarifado.v1.entradaMaterial.busca(
  campos: "id, dataEntrada, situacaoEntrada, estornada, valorEntrada, valorTotalItens, entidade(id), almoxarifado(id)",
  criterio: criterio)
n = 0
t = 0
tNF = 0
naoFinalizadas = 0
estornadas = 0
divergentes = 0
grupos = [:]
percorrer (entradas) { e ->
  se (e.dataEntrada.formatar("yyyy") != "2025") { continuar() }
  se (e.situacaoEntrada != 'FINALIZADA') { naoFinalizadas = naoFinalizadas + 1; continuar() }
  n = n + 1
  t = t + (e.valorTotalItens ?: 0)
  tNF = tNF + (e.valorEntrada ?: 0)
  se (e.estornada) { estornadas = estornadas + 1 }
  se ((e.valorEntrada ?: 0) != (e.valorTotalItens ?: 0)) { divergentes = divergentes + 1 }
  chave = "${e.entidade?.id}/${e.almoxarifado?.id}".toString()
  g = grupos[chave] ?: [n: 0, t: 0]
  g.n = g.n + 1
  g.t = g.t + (e.valorTotalItens ?: 0)
  grupos[chave] = g
}
suspender("CONFERENCIA entradas=${n} total=${t} grupos=${grupos.size()} naoFinalizadas=${naoFinalizadas} estornadas=${estornadas} somaValorNF=${tNF} valorEntradaDiferenteItens=${divergentes} porGrupo=${grupos}")
// 2026-11-27 