fonteEconomicos = Dados.tributos.v2.economicos;

ideco = 0;

filtroEconomicos = "codigo = 1644"

dadosEconomicos = fonteEconomicos.busca(criterio: filtroEconomicos,campos: "id, codigo, nome")

percorrer (dadosEconomicos) { itemEconomicos ->
  
  imprimir 'Id: ' + itemEconomicos.id  
  imprimir 'Codigo: ' + itemEconomicos.codigo
  imprimir 'Nome: ' +  itemEconomicos.nome
  ideco = itemEconomicos.id;

}

//Para alterar a data de incio da ativdade necessário id interno da economicos.movimentacoes
// id interno é obtido com id do economico que pode ser pesquisa pelo CNPJ no código acima.
// use o id referente a Situação, [valor:INICIO, descricao:Em atividade] para alterar a data de inicio de atividade do economico via SL

fonteMovimentacoes = Dados.tributos.v2.economicos.movimentacoes;

filtroMovimentacoes = "idEconomico = ${ideco}"

dadosMovimentacoes = fonteMovimentacoes.busca(criterio: filtroMovimentacoes,campos: "id, idEconomico, tipoMovimentacao, situacao")

percorrer (dadosMovimentacoes) { itemMovimentacoes ->

  imprimir 'Id interno: ' + itemMovimentacoes.id + ' Tipo: ' + itemMovimentacoes.tipoMovimentacao.descricao + ' Situação: ' + itemMovimentacoes.situacao
  
}
