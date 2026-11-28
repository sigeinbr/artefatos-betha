// [AGENTE] Conferência - contratos  (reescrito a cada demanda; só leitura)
// Demanda: 2026-11-27-itatiaia-saldo-por-contrato (conferência 4)
//  - diferença do reequilíbrio do contrato 8572912 pelo número do item (a fonte usa o id do item);
//  - aditivos com data depois da data final (a fonte corta; vlAditivo do item não corta);
//  - supressões e reajustes nos contratos do período.
ini = '2025-01-01'
fim = '2026-11-27'
idR = 8572912
vu = [:]
Dados.contratos.v1.contratacoes.itens.busca(criterio: "contratacao.id = $idR", campos: "numero, valorUnitarioPercentual").each { vu["" + it.numero] = it.valorUnitarioPercentual ?: 0 }
delta = 0
nR = 0
Dados.contratos.v1.contratacoes.aditivos.itens.busca(criterio: "aditivo.contratacao.id = $idR and aditivo.tipoAditivo.classificacao = 'REEQUILIBRIO_FINANCEIRO'", campos: "quantidade, valorItem, contratacaoItem(numero)").each {
  delta += (it.quantidade ?: 0) * ((it.valorItem ?: 0) - (vu["" + it.contratacaoItem?.numero] ?: 0))
  nR += 1
}
crit = "dataAssinatura >= $ini and dataAssinatura <= $fim and situacao != 'CANCELADO' and (tipoInstrumento.exigeTermo = true or tipoInstrumento.classificacao = 'ATA')"
ids = Dados.contratos.v1.contratacoes.busca(criterio: crit, campos: "id").collect { it.id }
futuro = 0
nFut = 0
porCls = [:]
ids.collate(100).each { lote ->
  Dados.contratos.v1.contratacoes.aditivos.itens.busca(criterio: "aditivo.contratacao.id in (${lote.join(', ')})", campos: "valorTotal, aditivo(dataAditivo, tipoAditivo(classificacao))").each { ai ->
    cl = "" + ai.aditivo.tipoAditivo?.classificacao
    porCls[cl] = (porCls[cl] ?: 0) + 1
    se (ai.aditivo.dataAditivo.formatar("yyyy-MM-dd") > fim) {
      futuro += (ai.valorTotal ?: 0)
      nFut += 1
    }
  }
}
suspender("CONF4 reequilibrio itens=${nR} delta=${Numeros.arredonda(delta, 2)} | aditivosDepoisDeHoje itens=${nFut} valor=${Numeros.arredonda(futuro, 2)} | itensDeAditivoPorTipo=${porCls}")
// 2026-11-27
