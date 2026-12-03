// Sondagem (só leitura): qual campo marca a "Parcela complementar" do parcelamento 148921 no Tributos
FONTE = Dados.tributos.v2
saida = []
parcelas = FONTE.parcelamentos.parcelas.busca(criterio: "parcelamento.nroParcelamento = 148921")
saida << "PARCELAS ${parcelas.size()}"
saida << "GERADA_DIF " + parcelas.groupBy { it.parcelaGeradaPorDiferencaPagamento?.valor }.collect { k, v -> "${k}=${v.size()}" }.join(",")
saida << "SITUACAO " + parcelas.groupBy { it.situacao?.valor }.collect { k, v -> "${k}=${v.size()}" }.join(",")
saida << "LINHAS " + parcelas.sort { it.nroParcela }.collect { p -> "${p.nroParcela}/${p.situacao?.valor}/${p.parcelaGeradaPorDiferencaPagamento?.valor}/${p.vlParcela}/${p.vlDiferencaPagamento}/${p.dtVencimento}" }.take(40).join(" ; ")
suspender("debug: " + saida.join(" || "))
