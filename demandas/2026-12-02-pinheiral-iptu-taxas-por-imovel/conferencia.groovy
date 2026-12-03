// [AGENTE] Conferência - tributos  (reescrito a cada demanda; só leitura)
// Demanda: 2026-12-02-pinheiral-iptu-taxas-por-imovel
// Rota independente:
//  - contagem de imóveis distintos e soma por receita (abreviatura/descrição), sem mapa por imóvel;
//  - IPTU e total comparados com os campos adicionais "VALOR IPTU" e "VALOR TOTAL LANCADO" gravados pelo cálculo;
//  - quantos imóveis têm "ALIQUOTA APLICADA" no ano.
fonteTributos = Dados.tributos.v2
pAno = 2026  // mesmo exercício usado na execução do relatório

idIptu = null
fonteTributos.creditosTributarios.busca(campos: "id, abreviatura").each { c ->
  se (idIptu == null && c.abreviatura?.trim()?.toUpperCase() == "IPTU") { idIptu = c.id }
}

idsLanc = []
idsImoveis = [:]  // idImovel -> true (o BFC não permite "as Set")
fonteTributos.lancamentos.busca(
  campos: "id, imovel(id)",
  criterio: "ano = ${pAno} and simulado = 'NAO' and idCreditoTributario = ${idIptu} and dhCancelamento is null"
).each { l ->
  idsLanc << l.id
  se (l.imovel?.id != null) { idsImoveis[l.imovel.id] = true }
}

porReceita = [:]
totalGeral = 0
idsLanc.collate(500).each { lote ->
  fonteTributos.lancamentos.receitas.busca(
    campos: "valorLancado, creditoReceita(receita(id, abreviatura, descricao))",
    criterio: "lancamento.id in (" + lote.join(",") + ")"
  ).each { r ->
    rec = r.creditoReceita?.receita
    chave = "${rec?.abreviatura?.trim()}/${rec?.id}/${(rec?.descricao ?: '').take(22)}"
    porReceita[chave] = (porReceita[chave] ?: 0) + (r.valorLancado ?: 0)
    totalGeral = totalGeral + (r.valorLancado ?: 0)
  }
}

somaCampo = { titulo ->
  s = 0
  n = 0
  fonteTributos.imoveis.camposAdicionais.busca(
    campos: "idImovel, vlCampo",
    criterio: "campoAdicional.titulo = '${titulo}' and ano = ${pAno}"
  ).each { ca ->
    se (idsImoveis.containsKey(ca.idImovel)) {
      n = n + 1
      s = s + (ca.vlCampo ?: 0)
    }
  }
  retornar "${n}/${s}"
}

saida = ["imoveis ${idsImoveis.size()}", "lanc ${idsLanc.size()}", "total ${totalGeral}"]
porReceita.each { k, v -> saida << "${k} ${v}" }
saida << "VALOR_IPTU ${somaCampo('VALOR IPTU')}"
saida << "VALOR_TOTAL ${somaCampo('VALOR TOTAL LANCADO')}"
saida << "ALIQ ${somaCampo('ALIQUOTA APLICADA')}"
suspender("CONFERENCIA " + saida.join(" | "))
