esquema = [
  tipoParcelamento: Esquema.caracter,
  quantidade: Esquema.numero,
  quantidadeString: Esquema.caracter,
  mensagem: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

//Parâmetros
pDataInicial = parametros.pDataInicial.valor
pDataFinal = parametros.pDataFinal.valor
pConfiguracoesParcelamento = parametros.pConfiguracoesParcelamento.selecionados.valor
pContribuinte = parametros.pContribuinte.selecionados.valor

//Variáveis
dataAtual = Datas.hoje().format("yyyy-MM-dd")
mapaParcelamentos = [:]
mapaFinal = [:]
linha = []


//Fontes
fonteParcelas = Dados.tributos.v2.parcelamentos.parcelas;

//Campos
camposParcelas = "vlParcela, id, parcelamento(contribuinte(id, nome), dhParcelamento, dtParcelamento, id, configParcelamento(descricao, id), contribuinte(nome, id)), situacao, dtVencimento"

//Critérios
criterioParcelas = "dtVencimento < $dataAtual and situacao in ('ABERTO') and parcelamento.dtParcelamento >= ${pDataInicial.format("yyyy-MM-dd")} and parcelamento.dtParcelamento <= ${pDataFinal.format("yyyy-MM-dd")}"

if(pConfiguracoesParcelamento){
  criterioParcelas += " and parcelamento.configParcelamento.id in (${pConfiguracoesParcelamento.join(',')})"
}

if(pContribuinte){
  criterioParcelas += " and parcelamento.idContribuinte in (${pContribuinte.join(',')})"
}

dadosParcelas = fonteParcelas.busca(campos: camposParcelas, criterio: criterioParcelas).groupBy{ it.parcelamento.id }

contagemPorDescricaoConfig = dadosParcelas.collectMany { parcelamentoId, registros ->
  registros.collect {
    [
      descricao: it.parcelamento.configParcelamento.descricao,
      parcelamentoId: it.parcelamento.id
    ]
  }
}.groupBy { it.descricao }
.collectEntries { descricao, listaParcelamentos ->
  
  [(descricao): listaParcelamentos*.parcelamentoId.unique().size()]
}

mapaParcelamentos = contagemPorDescricaoConfig.collectEntries { descricao, quantidade ->
  [
    (descricao): [
      descricaoConfig: descricao,
      quantidade: quantidade
    ]
  ]
}

mapaFinal = mapaParcelamentos.findAll { chave, valor -> valor.quantidade >= 3 }

if (mapaFinal.isEmpty()) {
  linha = [
    tipoParcelamento: "",
    quantidade: 0,
    quantidadeString: "",
    mensagem: "Sem dados"
  ]
  fonte.inserirLinha(linha)
} else {
  mapaFinal.each { chave, valor ->
    linha = [
      tipoParcelamento: chave,
      quantidade: valor.quantidade,
      quantidadeString: valor.quantidade.toString(),
      mensagem: "OK"
    ]
    imprimir linha
    fonte.inserirLinha(linha)
  }
}

retornar fonte

