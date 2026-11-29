entidade = parametros.entidade.selecionado.valor
exercicio = parametros.exercicio.valor

fonteDE = Dados.contabilidade.v1.despesasExtras
fonteOCDE = Dados.contabilidade.v1.origensClassificacoesDespesasExtras

camposDE = "exercicio(ano), numeroCadastro(numero), tipo, data, paga, situacao"
criterioDE = "entidade.id = $entidade and exercicio.ano = $exercicio"
dadosDE = fonteDE.busca(campos:camposDE, criterio:criterioDE)

percorrer (dadosDE) { ide ->
  criterioOCDE = "classificacaoDespesaExtra.despesaExtra.id = $ide.id"
  dadosOCDE = fonteOCDE.busca(campos:"id", criterio:criterioOCDE).collect{it}
  
  se(dadosOCDE.size() == 0){
    imprimir "Nº: $ide.numeroCadastro.numero"
    imprimir "Ano: $ide.exercicio.ano"
    imprimir "Tipo: ${ide.tipo}"
    imprimir "Data: ${ide.data.formatar('dd/MM/yyyy')}"
    imprimir "Situação: ${ide.situacao}"
    imprimir "Paga: ${(ide.paga ? "Sim" : "Não")}"
    imprimir "///////////////////////////////////////////////////"
  }
}

//recursoOrigemDespesaExtraExercicio