// [AGENTE] Fonte - Bens incorporados por fornecedor ou empenho
// Uma linha por fornecedor + processo + empenho + nota fiscal + tipo de aquisição, somando o valor de aquisição (valor incorporado).
esquema = [
  grupo: Esquema.caracter,
  fornecedor: Esquema.caracter,
  processo: Esquema.caracter,
  empenho: Esquema.caracter,
  notaFiscal: Esquema.caracter,
  tipoAquisicao: Esquema.caracter,
  quantidadeBens: Esquema.inteiro,
  valorIncorporado: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema)

// Parâmetros
entidade    = parametros.entidade.selecionado.valor
dataAquiIni = parametros.dataAquiIni.valor
dataAquiFim = parametros.dataAquiFim.valor ?: Datas.hoje()
agrupamento = parametros.agrupamento.selecionado?.valor ?: "Fornecedor"
unidade     = parametros.unidade.valor ?: ""

se (unidade ?: falso) {   // em BFC, se("") é verdadeiro: use ?: falso
  se (unidade.size() != 5 || unidade.collect { Numeros.ehNumero(it) }.unique() != [true]) {
    suspender('O parâmetro "Unidade" deve ter exatamente 5 números (ex.: 11001)')
  }
}

dataAquiIni = dataAquiIni.formatar("yyyy-MM-dd")
dataAquiFim = dataAquiFim.formatar("yyyy-MM-dd")

// Critério (texto, como em exemplos/patrimonio/entradas-por-docfiscal)
criterioBens = "entidade.id = $entidade and dataAquisicao >= $dataAquiIni and dataAquisicao <= $dataAquiFim"   // datas SEM aspas no critério-texto
criterioBens +=(unidade ? " and organograma.numero like '${unidade}%'" : "")

camposBens = "bemValores(vlAquisicao), fornecedor(id, pessoa(nome)), numeroAnoProcesso, numeroAnoEmpenho, numeroComprovante, tipoComprovante(descricao), tipoAquisicao(descricao)"
dadosBens = Dados.patrimonio.v1.bens.busca(campos: camposBens, criterio: criterioBens)

texto = { v -> v ? ("" + v).trim() : "" }

// Agrupar (acumulador iniciado em zero: ver conhecimento/_geral/armadilhas.md)
totais = [:]
percorrer (dadosBens) { bem ->
  nomeFornecedor = texto(bem.fornecedor?.pessoa?.nome) ?: "Não informado"
  tipoComp = texto(bem.tipoComprovante?.descricao)
  numComp = texto(bem.numeroComprovante)
  chave = [
    fornecedor: nomeFornecedor,
    processo: texto(bem.numeroAnoProcesso),
    empenho: texto(bem.numeroAnoEmpenho),
    notaFiscal: (tipoComp && numComp) ? "$tipoComp $numComp" : numComp,
    tipoAquisicao: texto(bem.tipoAquisicao?.descricao)
  ]
  atual = totais[chave] ?: [quantidade: 0, valor: 0]
  atual.quantidade = atual.quantidade + 1
  atual.valor = atual.valor + (bem.bemValores?.vlAquisicao ?: 0)
  totais[chave] = atual
}

totais.each { k, v ->
  grupo = agrupamento == "Empenho" ? (k.empenho ? "Empenho ${k.empenho}" : "Sem empenho") : k.fornecedor
  fonte.inserirLinha(
    grupo: grupo,
    fornecedor: k.fornecedor,
    processo: k.processo,
    empenho: k.empenho,
    notaFiscal: k.notaFiscal,
    tipoAquisicao: k.tipoAquisicao,
    quantidadeBens: v.quantidade,
    valorIncorporado: v.valor
  )
}

retornar fonte
// 2026-11-26  