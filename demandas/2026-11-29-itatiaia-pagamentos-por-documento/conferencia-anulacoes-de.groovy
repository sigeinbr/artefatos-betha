// [AGENTE] Conferência - tesouraria  (reescrito a cada demanda; só leitura)
// Demanda: 2026-11-29-itatiaia-pagamentos-por-documento (conferência 2)
// Anulações de despesa extra em 2025 cuja despesa não teve baixa em 2025: ano da baixa, situação de pagamento e valores.
r = { v -> Numeros.arredonda(v ?: 0, 2) }
ini = '2025-01-01'
fim = '2025-12-31'
an = [:]
Dados.contabilidade.v1.anulacoes.despesasExtras.busca(criterio: "anulacao.data >= $ini and anulacao.data <= $fim", campos: "anulacao(valor), despesaExtra(id)").each { a ->
  an[a.despesaExtra.id] = (an[a.despesaExtra.id] ?: 0) + (a.anulacao?.valor ?: 0)
}
porAno = [:]; porPaga = [:]; valorPorAno = [:]; igualTotal = 0
an.keySet().toList().collate(200).each { lote ->
  Dados.contabilidade.v1.despesasExtras.busca(criterio: "id in (${lote.join(', ')})", campos: "id, valor, paga, data, baixa(data)").each { d ->
    anoB = d.baixa?.data ? Datas.ano(d.baixa.data) : 0
    se (anoB != 2025) {
      porAno[anoB] = (porAno[anoB] ?: 0) + 1
      valorPorAno[anoB] = (valorPorAno[anoB] ?: 0) + an[d.id]
      porPaga["" + d.paga] = (porPaga["" + d.paga] ?: 0) + 1
      se (r(an[d.id]) == r(d.valor)) { igualTotal++ }
    }
  }
}
suspender("CONF2 anuladas=${an.size()} foraPorAnoBaixa=${porAno} valorPorAno=${valorPorAno} paga=${porPaga} anulacaoIgualValor=${igualTotal}")
// 2026-11-29
