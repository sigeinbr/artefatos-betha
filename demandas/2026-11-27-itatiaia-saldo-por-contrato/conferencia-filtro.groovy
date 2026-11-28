// [AGENTE] Conferência - contratos  (reescrito a cada demanda; só leitura)
// Demanda: 2026-11-27-itatiaia-saldo-por-contrato (conferência 8: filtro de contratos)
// Por que o contrato 6043753 não sai no relatório, e qual o objeto de um contrato que sai (8572912), para escolher na lista.
saida = []
Dados.contratos.v1.contratacoes.busca(criterio: "id in (6043753, 8572912)", campos: "id, numeroTermo, ano, dataAssinatura, situacao, tipoInstrumento(classificacao, exigeTermo), objetoContratacao").each { c ->
  saida << "${c.id}: ${c.numeroTermo}/${c.ano} assin=${c.dataAssinatura?.formatar('dd/MM/yyyy')} sit=${c.situacao} tipo=${c.tipoInstrumento?.classificacao}/${c.tipoInstrumento?.exigeTermo} objeto=${("" + c.objetoContratacao).take(70)}"
}
suspender("CONF8 ${saida}")
// 2026-11-27
