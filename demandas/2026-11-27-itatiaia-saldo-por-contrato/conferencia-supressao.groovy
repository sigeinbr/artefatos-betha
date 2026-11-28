// [AGENTE] Conferência - contratos  (reescrito a cada demanda; só leitura)
// Demanda: 2026-11-27-itatiaia-saldo-por-contrato (conferência 5: supressão e reajuste)
// Nos contratos de qualquer data que têm aditivo de supressão ou reajuste:
// regra da fonte (acréscimo soma, supressão subtrai, reajuste = quantidade x diferença de preço) x vlAditivo dos itens.
ids = []
Dados.contratos.v1.contratacoes.aditivos.busca(criterio: "tipoAditivo.classificacao in ('SUPRESSAO', 'PRAZO_SUPRESSAO', 'REAJUSTE')", campos: "contratacao(id)").each { ad ->
  se (!(ad.contratacao.id in ids)) { ids << ad.contratacao.id }
}
c = [:]
ids.each { c[it] = [fonte: 0, item: 0, sup: 0, rea: 0] }
lista = ids.join(', ')
Dados.contratos.v1.contratacoes.itens.busca(criterio: "contratacao.id in ($lista)", campos: "vlAditivo, contratacao(id)").each { c[it.contratacao.id].item += (it.vlAditivo ?: 0) }
preco = [:]
Dados.contratos.v1.contratacoes.aditivos.itens.busca(criterio: "aditivo.contratacao.id in ($lista)",
    campos: "valorTotal, quantidade, valorItem, contratacaoItem(id, valorUnitarioPercentual), aditivo(tipoAditivo(classificacao), contratacao(id))",
    ordenacao: "aditivo.dataAditivo asc").each { ai ->
  k = c[ai.aditivo.contratacao.id]
  cl = "" + ai.aditivo.tipoAditivo?.classificacao
  se (cl in ['REAJUSTE', 'REEQUILIBRIO_FINANCEIRO']) {
    ant = preco[ai.contratacaoItem?.id] ?: (ai.contratacaoItem?.valorUnitarioPercentual ?: 0)
    preco[ai.contratacaoItem?.id] = ai.valorItem ?: ant
    k.fonte += (ai.quantidade ?: 0) * ((ai.valorItem ?: ant) - ant)
    k.rea += (ai.valorTotal ?: 0)
  }
  se (!(cl in ['REAJUSTE', 'REEQUILIBRIO_FINANCEIRO'])) {
    sinal = (cl in ['SUPRESSAO', 'PRAZO_SUPRESSAO']) ? -1 : 1
    k.fonte += sinal * (ai.valorTotal ?: 0)
    se (sinal < 0) { k.sup += (ai.valorTotal ?: 0) }
  }
}
iguais = 0
ex = []
c.each { id, k ->
  se (Math.abs(k.fonte - k.item) <= 0.01) { iguais += 1 } senao { se (ex.size() < 4) { ex << "${id}: fonte=${Numeros.arredonda(k.fonte, 2)} item=${Numeros.arredonda(k.item, 2)} sup=${k.sup} reaTot=${k.rea}" } }
}
suspender("CONF5 contratos=${c.size()} iguais=${iguais} diferentes=${ex}")
// 2026-11-27
