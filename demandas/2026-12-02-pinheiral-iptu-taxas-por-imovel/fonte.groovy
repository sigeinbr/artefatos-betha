// [AGENTE] Fonte - IPTU e taxas por imóvel
// Uma linha por imóvel com IPTU lançado no exercício: inscrição, IPTU lançado, alíquota aplicada
// (campo adicional "ALIQUOTA APLICADA" do imóvel, gravado pelo cálculo do ano) e cada taxa em coluna própria.
// Parâmetro: p_ano (Inteiro, opcional; vazio = ano corrente).

esquema = [
  inscricaoImobiliaria: Esquema.caracter,
  codigoImovel: Esquema.inteiro,
  iptu: Esquema.numero,
  aliquota: Esquema.numero,
  taxaExpediente: Esquema.numero,
  taxaColeta: Esquema.numero,
  taxaLimpeza: Esquema.numero,
  contribuicaoIluminacao: Esquema.numero,
  outrasReceitas: Esquema.numero,
  total: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema)

fonteTributos = Dados.tributos.v2
pAno = parametros.p_ano?.valor
se (pAno == null) { pAno = Datas.ano(Datas.hoje()) }

// Crédito tributário do IPTU (abreviatura IPTU)
idIptu = null
fonteTributos.creditosTributarios.busca(campos: "id, abreviatura").each { c ->
  se (idIptu == null && c.abreviatura?.trim()?.toUpperCase() == "IPTU") { idIptu = c.id }
}
se (idIptu == null) { suspender("Crédito tributário com abreviatura IPTU não encontrado.") }

// Receitas que viram coluna própria (abreviatura da receita -> coluna)
colunaDaReceita = [IPTU: "iptu", EXP: "taxaExpediente", TSC: "taxaColeta", TSL: "taxaLimpeza", CIP: "contribuicaoIluminacao"]

// 1. Lançamentos de IPTU do exercício, não simulados e não cancelados
imoveis = [:]        // idImovel -> linha
imovelDoLancamento = [:]
fonteTributos.lancamentos.busca(
  campos: "id, imovel(id, codigo, inscricaoImobiliariaFormatada)",
  criterio: "ano = ${pAno} and simulado = 'NAO' and idCreditoTributario = ${idIptu} and dhCancelamento is null"
).each { l ->
  idImovel = l.imovel?.id
  se (idImovel != null) {
    imovelDoLancamento[l.id] = idImovel
    se (!imoveis[idImovel]) {
      imoveis[idImovel] = [
        inscricaoImobiliaria: l.imovel.inscricaoImobiliariaFormatada,
        codigoImovel: l.imovel.codigo,
        iptu: 0, aliquota: null, taxaExpediente: 0, taxaColeta: 0, taxaLimpeza: 0, contribuicaoIluminacao: 0, outrasReceitas: 0, total: 0
      ]
    }
  }
}

// 2. Valor lançado por receita (em lotes de 500 lançamentos)
idsLancamentos = imovelDoLancamento.keySet().toList()
idsLancamentos.collate(500).each { lote ->
  fonteTributos.lancamentos.receitas.busca(
    campos: "valorLancado, lancamento(id), creditoReceita(receita(abreviatura))",
    criterio: "lancamento.id in (" + lote.join(",") + ")"
  ).each { r ->
    linha = imoveis[imovelDoLancamento[r.lancamento?.id]]
    se (linha != null) {
      valor = r.valorLancado ?: 0
      coluna = colunaDaReceita[r.creditoReceita?.receita?.abreviatura?.trim()?.toUpperCase()] ?: "outrasReceitas"
      linha[coluna] = (linha[coluna] ?: 0) + valor
      linha.total = (linha.total ?: 0) + valor
    }
  }
}

// 3. Alíquota aplicada no cálculo do exercício (campo adicional do imóvel, por ano)
fonteTributos.imoveis.camposAdicionais.busca(
  campos: "idImovel, vlCampo",
  criterio: "campoAdicional.titulo = 'ALIQUOTA APLICADA' and ano = ${pAno}"
).each { ca ->
  linha = imoveis[ca.idImovel]
  se (linha != null) { linha.aliquota = ca.vlCampo }
}

// 4. Uma linha por imóvel, em ordem de inscrição
imoveis.values().sort { it.inscricaoImobiliaria ?: "" }.each { linha ->
  fonte.inserirLinha(linha)
}

retornar fonte
