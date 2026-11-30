// [AGENTE] Conferência - folha: soma de totalBruto das folhas mensais integrais do período (rota independente dos eventos)
compIni = '2026-09'
compFim = '2026-10'
folhas = Dados.folha.v2.remuneracoes.busca(
  criterio: "competencia >= '${compIni}' and competencia <= '${compFim}' and tipoProcessamento = 'MENSAL' and subTipoProcessamento = 'INTEGRAL'",
  campos: "id, competencia, totalBruto, matricula(id)"
)
total = 0
porComp = [:]
mats = [:]
percorrer (folhas) { f ->
  total = total + (f.totalBruto ?: 0)
  c = f.competencia.toString()
  porComp[c] = (porComp[c] ?: 0) + (f.totalBruto ?: 0)
  mats[f.matricula.id] = 1
}
suspender("CONFERENCIA folhas=${folhas.size()} matriculas=${mats.size()} total=${total} porCompetencia=${porComp}")
