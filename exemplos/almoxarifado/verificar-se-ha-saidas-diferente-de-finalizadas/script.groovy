entidade = parametros.entidade.selecionado.valor
almoxarifado = parametros.almoxarifado.selecionado.valor
dataInicio = parametros.dataInicio.valor.formatar("yyyy-MM-dd 00:00:00")
dataFinal = parametros.dataFinal.valor.formatar("yyyy-MM-dd 23:59:59")

fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
filtroMovimentoAlmoxarifado = "entidade.id = $entidade and almoxarifado.id = $almoxarifado and dataHoraMovimento >= '$dataInicio' and dataHoraMovimento <= '$dataFinal' and tipoMovimento = 'SAIDA'"
dadosMovimentoAlmoxarifado = fonteMovimentoAlmoxarifado.busca(criterio: filtroMovimentoAlmoxarifado,campos: "almoxarifado(descricao), tipoMovimento, dataHoraMovimento, valorTotalMovimento, saidaMaterial(numeroSaida, situacaoSaida)").findAll{it.saidaMaterial.situacaoSaida != 'FINALIZADA'}

percorrer (dadosMovimentoAlmoxarifado) { mov ->
imprimir "Almoxarifado - " + mov.almoxarifado.descricao + ", Data - " + mov.dataHoraMovimento.formatar("dd/MM/yyyy") + ", Situação - " + mov.saidaMaterial.situacaoSaida + "Número Saída/Entrada - " + mov.saidaMaterial.numeroSaida
}