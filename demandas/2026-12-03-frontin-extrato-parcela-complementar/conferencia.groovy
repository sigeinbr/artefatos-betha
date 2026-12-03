// Conferência (só leitura): id do contribuinte do parcelamento 148921 e contagem de parcelas complementares dele
FONTE = Dados.tributos.v2
saida = []
p = FONTE.parcelamentos.busca(criterio: "nroParcelamento = 148921", primeiro: true)
idContrib = p.contribuinte.id
saida << "CONTRIB_ID ${idContrib} COD ${p.contribuinte.codigo}"
parcelas = FONTE.parcelamentos.parcelas.busca(criterio: "parcelamento.contribuinte.id in (${idContrib})")
saida << "PARCELAS ${parcelas.size()} PARCELAMENTOS ${parcelas.collect { it.parcelamento.nroParcelamento }.unique().join(',')}"
saida << "POR_SITUACAO_E_TIPO " + parcelas.groupBy { "${it.situacao?.valor}/${it.parcelaGeradaPorDiferencaPagamento?.valor}" }.collect { k, v -> "${k}=${v.size()} vl=${v.sum { it.vlParcela ?: 0 }}" }.join(", ")
suspender("debug: " + saida.join(" || "))
