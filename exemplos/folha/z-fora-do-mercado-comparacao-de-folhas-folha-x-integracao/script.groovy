dataInicial = parametros.dataInicial.valor
dataFinal = parametros.dataFinal.valor

fonteRemuneracoes = Dados.folha.v2.remuneracoes
fonteFolha = Dados.'folha-integracao'.v1.folha

filtroRemuneracoes = "(competencia >= '${dataInicial.formatar("yyyy-MM")}' and competencia <= '${dataFinal.formatar("yyyy-MM")}') and tipoProcessamento in ('MENSAL', 'FERIAS', 'RESCISAO', 'DECIMO_TERCEIRO_SALARIO')"
filtroFolha = "(competencia >= ${dataInicial.formatar("yyyy-MM-dd")} and competencia <= ${dataFinal.formatar("yyyy-MM-dd")}) and isFolhaPagamento = true and operacao != 'REMOVER' and tipoProcessamento in ('MENSAL', 'FERIAS', 'RESCISAO', 'DECIMO_TERCEIRO_SALARIO')"

dadosRemuneracoes = fonteRemuneracoes.busca(criterio: filtroRemuneracoes, campos: "id, competencia, matricula(codigoMatricula(numero))", ordenacao: "id asc")
dadosFolha = fonteFolha.buscarTodos(criterio: filtroFolha, campos: "id, competencia", ordenacao: "id asc")

listRemuneracoes = []
listFolhaIntegra = []
listRemuneracoes2 = []
listFolhaIntegra2 = []

imprimir "Dados no Banco da Folha : " + dadosRemuneracoes.size()
imprimir "Dados no Banco de Integração : " + dadosFolha.size()

imprimir "================== Folhas no Banco da Folha ======================="
dadosRemuneracoes.each() { itemRemuneracoes ->
  listRemuneracoes << itemRemuneracoes.id
  listRemuneracoes2 << itemRemuneracoes
  //imprimir itemRemuneracoes.id + ';' + itemRemuneracoes.matricula.codigoMatricula.numero
}

imprimir "================== Folhas no Banco de Integração ==================="
dadosFolha.each() { itemFolha ->
  listFolhaIntegra << itemFolha
  listFolhaIntegra2 << itemFolha.id
  //imprimir itemFolha.id  + ';' + itemFolha.matricula
}

//Mostra as folhas a mais que estão na integração e não estão no Folha.
imprimir "==== Folhas a MAIS na integração ======"
listFolhaIntegra.each { item ->
  if (!listRemuneracoes.contains(item.id)) {imprimir item.id  + ';' + item.matricula}
}

//Mostra as folhas a menos que estão no FOLHA e não estão na integração.
imprimir "==== Folhas a MENOS na integração ===="
listRemuneracoes2.each { item2 ->
  if (!listFolhaIntegra2.contains(item2.id)) {imprimir item2.id  + ';' + item2.matricula.codigoMatricula.numero}
}