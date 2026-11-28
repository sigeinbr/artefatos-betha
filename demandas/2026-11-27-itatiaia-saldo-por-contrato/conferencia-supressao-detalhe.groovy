// [AGENTE] Conferência - contratos  (reescrito a cada demanda; só leitura)
// Demanda: 2026-11-27-itatiaia-saldo-por-contrato (conferência 6: supressão em detalhe)
// Resultado da conferência 5 (regra da fonte x vlAditivo dos itens, 12 contratos com supressão ou reajuste):
// 9 iguais; 3 diferentes, todos com supressão (6047024, 6184768, 6386683).
// Aqui: itens do contrato e itens dos aditivos de dois desses contratos.
saida = []
[6047024, 6184768].each { idc ->
  its = Dados.contratos.v1.contratacoes.itens.busca(criterio: "contratacao.id = $idc", campos: "numero, quantidade, valorUnitarioPercentual, valorTotal, qtdAditivo, vlAditivo").collect { ic ->
    "i${ic.numero}:q${ic.quantidade} vu${ic.valorUnitarioPercentual} t${ic.valorTotal} qa${ic.qtdAditivo} va${ic.vlAditivo}" }
  ads = Dados.contratos.v1.contratacoes.aditivos.itens.busca(criterio: "aditivo.contratacao.id = $idc", campos: "quantidade, valorItem, valorTotal, contratacaoItem(numero), aditivo(sequencial, tipoAditivo(classificacao))", ordenacao: "aditivo.dataAditivo asc").collect { ia ->
    "a${ia.aditivo.sequencial}${("" + ia.aditivo.tipoAditivo?.classificacao).take(4)}/i${ia.contratacaoItem?.numero}:q${ia.quantidade} v${ia.valorItem} t${ia.valorTotal}" }
  saida << "${idc} itens=${its.take(3)} aditivos=${ads.take(4)}"
}
suspender("CONF6 ${saida}")
// 2026-11-27
