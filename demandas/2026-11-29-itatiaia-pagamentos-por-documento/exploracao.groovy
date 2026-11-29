// [AGENTE] Conferência - tesouraria  (reescrito a cada demanda; só leitura)
// Demanda: 2026-11-29-itatiaia-pagamentos-por-documento (exploração 1)
// Confere nomes de campos e tamanhos: pagamentos de empenho, despesas extras, anulações, comprovantes e recursos em 2025.
ini = '2025-01-01'
fim = '2025-12-31'
r = { v -> Numeros.arredonda(v ?: 0, 2) }

pe = Dados.contabilidade.v1.pagamentosEmpenhos.busca(criterio: "data >= $ini and data <= $fim",
  campos: "id, valorTotalPagamento, valorTotalRetencao, data, restoPagar, baixa(numeroDocumento, valor), empenho(numeroCadastro(numero), exercicio(ano)), subempenho(numero)")
sPe = 0; sPeB = 0; sPeR = 0
pe.each { p -> sPe += (p.valorTotalPagamento ?: 0); sPeB += (p.baixa?.valor ?: 0); sPeR += (p.valorTotalRetencao ?: 0) }
amPe = pe.take(3).collect { p -> "${p.data.formatar('dd/MM')} doc=${p.baixa?.numeroDocumento} emp=${p.empenho?.numeroCadastro?.numero}/${p.empenho?.exercicio?.ano} sub=${p.subempenho?.numero} rp=${p.restoPagar}" }

vl = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes.busca(criterio: "pagamento.data >= $ini and pagamento.data <= $fim", campos: "valor, liquidacao(id)")
sVl = 0
vl.each { v -> sVl += (v.valor ?: 0) }
liqs = vl.collect { it.liquidacao.id }.unique()

cl = Dados.contabilidade.v1.comprovantesLiquidacoes.busca(criterio: "liquidacao.id in (${liqs.take(100).join(', ')})",
  campos: "liquidacao(id), comprovanteVinculo(valor, comprovante(numero, serie, tipo(descricao)))")
amCl = cl.take(3).collect { c -> "${c.comprovanteVinculo?.comprovante?.tipo?.descricao}:${c.comprovanteVinculo?.comprovante?.numero}/${c.comprovanteVinculo?.comprovante?.serie}" }

rp = Dados.contabilidade.v1.recursos.pagamentos.busca(criterio: "pagamento.data >= $ini and pagamento.data <= $fim", campos: "pagamento(id), recursoVinculo(valor, recurso(numero, descricao))")
sRp = 0
rp.each { x -> sRp += (x.recursoVinculo?.valor ?: 0) }
multi = rp.groupBy { it.pagamento.id }.findAll { k, v -> v.size() > 1 }.size()

de = Dados.contabilidade.v1.despesasExtras.busca(criterio: "baixa.data >= $ini and baixa.data <= $fim", campos: "id, valor, paga, baixa(numeroDocumento)")
sDe = 0
de.each { d -> sDe += (d.valor ?: 0) }

ap = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos.busca(criterio: "anulacao.data >= $ini and anulacao.data <= $fim",
  campos: "valorAnulacaoBaixa, anulacao(valor, data), pagamento(id, data)")
sAp = 0; sApB = 0; apFora = 0
ap.each { a ->
  sAp += (a.anulacao?.valor ?: 0); sApB += (a.valorAnulacaoBaixa ?: 0)
  se (a.pagamento.data.formatar('yyyy-MM-dd') < ini) { apFora++ }
}

ade = Dados.contabilidade.v1.anulacoes.despesasExtras.busca(criterio: "anulacao.data >= $ini and anulacao.data <= $fim", campos: "anulacao(valor), despesaExtra(id)")
sAde = 0
ade.each { a -> sAde += (a.anulacao?.valor ?: 0) }

suspender("EXP1 pe=${pe.size()} somaPe=${r(sPe)} somaBaixa=${r(sPeB)} somaRet=${r(sPeR)} vinc=${vl.size()} somaVinc=${r(sVl)} liqs=${liqs.size()} comprov(100 liqs)=${cl.size()} amCl=${amCl} | recPag=${rp.size()} somaRec=${r(sRp)} pagMultiRec=${multi} | de=${de.size()} somaDe=${r(sDe)} | anulPag=${ap.size()} somaAnul=${r(sAp)} somaAnulBaixa=${r(sApB)} anulDePagAntes=${apFora} | anulDe=${ade.size()} somaAnulDe=${r(sAde)} | amPe=${amPe}")
// 2026-11-29
