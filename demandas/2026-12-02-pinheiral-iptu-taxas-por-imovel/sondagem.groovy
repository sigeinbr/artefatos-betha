// Sondagem 2 (só leitura): onde está a alíquota do IPTU em Pinheiral
fonteTributos = Dados.tributos.v2
pAno = 2026
idIptu = null
fonteTributos.creditosTributarios.busca(campos: "id, abreviatura").each { c -> se (idIptu == null && c.abreviatura?.toUpperCase() == "IPTU") { idIptu = c.id } }
saida = ["IPTU ${idIptu}"]
lanc = fonteTributos.lancamentos.busca(campos: "id, idCalculoTributario, imovel(id)", criterio: "ano = ${pAno} and simulado = 'NAO' and idCreditoTributario = ${idIptu}")
saida << "LANC ${lanc.size()}"
l0 = lanc[0]
calc = fonteTributos.calculosTributarios.busca(criterio: "id = ${l0.idCalculoTributario}", primeiro: true)
saida << "CALC ${calc?.id} tipo ${calc?.tipoCalculo} sim ${calc?.simulado}"
cca = fonteTributos.calculosTributarios.camposAdicionais.busca(criterio: "idCalculoTributario = ${l0.idCalculoTributario}")
saida << "CCA_CALC ${cca.size()}"
saida << "CCA_CAMPOS " + cca.collect { "${it.idCampoAdicional}/${it.cadastroImpactado}" }.unique().take(15).join(",")
saida << "CCA_REF " + cca.take(3).collect { "${it.idReferente}" }.join(",") + " imovel ${l0.imovel.id}"
cai = fonteTributos.imovel.camposAdicionais.busca(parametros: [idImovel: l0.imovel.id, ano: pAno])
saida << "IMOVEL_CA " + cai.findAll { (it.campoAdicional?.titulo ?: "").toUpperCase().contains("AL") }.collect { "${it.campoAdicional?.titulo}=${it.vlCampo ?: it.opcoes ?: it.texto}" }.take(15).join(" ; ")
suspender("debug: " + saida.join(" || "))
