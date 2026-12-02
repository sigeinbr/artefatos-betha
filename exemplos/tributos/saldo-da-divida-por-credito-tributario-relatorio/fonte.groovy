esquema = [
  	id_credito: Esquema.numero,
  	abreviatura_credito: Esquema.caracter,
    descricao_credito: Esquema.caracter,
  	abreviatura_receita: Esquema.caracter,
    descricao_receita: Esquema.caracter,
  	valorTributo: Esquema.numero,
  	valorCorrecao: Esquema.numero,
  	valorJuro: Esquema.numero,
  	valorMulta: Esquema.numero,
  	valorTotal: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)

dtInicio = parametros.dtInicio?.valor?.formatar("yyyy-MM-dd");
dtFim = parametros.dtFim?.valor?.formatar("yyyy-MM-dd");

dataBase = Datas.hoje().formatar("yyyy-MM-dd");
se (parametros.dataBase?.valor) {
  dataBase = parametros.dataBase?.valor?.formatar("yyyy-MM-dd");
}

dividasRec = []
///p_idConvenio = 45389 //idConvenio = $p_idConvenio and
imprimir parametros?.p_convenio.valor

criterio = "dataInscricao >= '$dtInicio' and dataInscricao <= '$dtFim' and situacao in ('ABERTO','PARCELADA','ABAIXO_LIMITE')"

listaCreditos = parametros?.creditos?.selecionados?.valor ?: nulo
se (listaCreditos) {
  creditos = []
  percorrer(listaCreditos) {
    creditos << item
  }   
  criterio += " and creditoTributario.id in (" + creditos.join(", ") +")"
}

listaAnos = parametros.anos?.valor;
se (listaAnos) {
  criterio += " and ano in ($listaAnos)"
}

imprimir 'Critério do filtro: ' + criterio;
dadosDividas = Dados.tributos.v2.dividas.busca(criterio: criterio)
listaReceitas = Dados.tributos.v2.creditosTributarios.receitas.busca().collect{it}

percorrer (dadosDividas) { itemDividas ->
  	
	dadosReceitas = Dados.tributos.v2.acrescimos.dividas.calcula(parametros: [dividas: itemDividas.id, dataBase: dataBase])
  
  percorrer (dadosReceitas) { dadosReceita ->  
    abreviatura = dadosReceita.abreviatura
    descricao = listaReceitas.findAll{it -> it.receita.abreviatura == "$abreviatura" && it.creditoTributario.id == dadosReceita.creditoTributario.id}.receita.descricao.join("")
  
    linha = [
      id_credito: itemDividas.creditoTributario.id,
      abreviatura_credito: itemDividas.creditoTributario.abreviatura,
      descricao_credito: itemDividas.creditoTributario.descricao,
      abreviatura_receita: abreviatura,
      descricao_receita: descricao,
      valorTributo: dadosReceita.valor,
      valorCorrecao: dadosReceita.correcao,
      valorJuro: dadosReceita.juro,
      valorMulta: dadosReceita.multa,
      valorTotal: dadosReceita.total
    ]      	
    dividasRec << linha     
  }  
}

mapa = [:]

percorrer(dividasRec) {
  valorTributo = item.valorTributo
  valorCorrecao = item.valorCorrecao
  valorJuro = item.valorJuro
  valorMulta = item.valorMulta
  valorTotal = item.valorTotal

  chave = [abreviatura_receita: item.abreviatura_receita, id_credito: item.id_credito]
  se (!mapa[chave]) {
    mapa[chave] = [   
      id_credito: item.id_credito,
      abreviatura_credito: item.abreviatura_credito,
      descricao_credito: item.descricao_credito,
      abreviatura_receita: item.abreviatura_receita,
      descricao_receita: item.descricao_receita,
      valorTributo: 0,
      valorCorrecao: 0,
      valorJuro: 0,
      valorMulta: 0,
      valorTotal: 0
    ]
  }
  mapa[chave].valorTributo += valorTributo
  mapa[chave].valorCorrecao += valorCorrecao
  mapa[chave].valorJuro += valorJuro
  mapa[chave].valorMulta += valorMulta
  mapa[chave].valorTotal += valorTotal
}

lista = mapa.collect{k, v -> v}

percorrer(lista) {
linha = [
  id_credito: item.id_credito,
  abreviatura_credito: item.abreviatura_credito,
  descricao_credito: item.descricao_credito,
  abreviatura_receita: item.abreviatura_receita,
  descricao_receita: item.descricao_receita,
  valorTributo: item.valorTributo,
  valorCorrecao: item.valorCorrecao,
  valorJuro: item.valorJuro,
  valorMulta: item.valorMulta,
  valorTotal: item.valorTotal
  ]
  fonte.inserirLinha(linha)
}

retornar fonte