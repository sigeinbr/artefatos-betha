	
fonteDadosContabilidade = {
	return Dados.contabilidade.v1
}

registroContabil = {
	return fonteDadosContabilidade().registroContabil
}

validacaoExecucaoItem = {
	return fonteDadosContabilidade().validacaoExecucaoItem
}

contaCorrenteRegistroContabil = {
	return fonteDadosContabilidade().contaCorrenteRegistroContabil
}

componenteContaCorrenteRegistroContabil = {
	return fonteDadosContabilidade().componenteContaCorrenteRegistroContabil
}

balanceteDinamico = {
  return fonteDadosContabilidade().balanceteDinamico 
}

balanceteDinamicoContaCorrente = {
  return fonteDadosContabilidade().balanceteDinamicoContaCorrente
}

balanceteDinamicoContaCorrenteResumido = {
  return fonteDadosContabilidade().balanceteDinamicoContaCorrenteResumido
}

documentosEscriturados = {
  return fonteDadosContabilidade().documentosEscriturados
}

configuracaoContaCorrente = {
  return fonteDadosContabilidade().configuracaoContaCorrente
}

configuracaoContaCorrenteMascarasContas = {
  return fonteDadosContabilidade().configuracaoContaCorrenteMascarasContas
}

pathParamsRegistroContabil_GET = { params ->
	return ([exercicio: params.exercicio, entidadeId: params.entidadeId, configuracaoPlanoContasId: params.planoContasId])
}

pathParamsContaCorrenteRegistroContabil_GET = { params ->
	return ([exercicio: params.exercicio, entidadeId: params.entidadeId, configuracaoPlanoContasId: params.planoContasId])
}

pathParamsBalanceteDinamico_GET = { params ->
	return ([exercicio: params.exercicio, entidadeId: params.entidadeId, configuracaoPlanoContasId: params.planoContasId, dataInicial: params.dataInicial, dataFinal: params.dataFinal])
}

pathParamsBalanceteDinamicoContaCorrente_GET = { params ->
	return ([exercicio: params.exercicio, entidadeId: params.entidadeId, configuracaoPlanoContasId: params.planoContasId, dataInicial: params.dataInicial, dataFinal: params.dataFinal])
}

pathParamsBalanceteDinamicoContaCorrenteResumido_GET = { params ->
	return ([exercicio: params.exercicio, entidadeId: params.entidadeId, configuracaoPlanoContasId: params.planoContasId, dataInicial: params.dataInicial, dataFinal: params.dataFinal])
}

pathParamsDocumentosEscriturados_GET = { params ->
	return ([exercicio: params.exercicio, entidadeId: params.entidadeId, configuracaoPlanoContasId: params.planoContasId])
}

pathParamsConfiguracaoContaCorrente_GET = { params ->
	return ([exercicio: params.exercicio, entidadeId: params.entidadeId, configuracaoPlanoContasId: params.planoContasId])
}

Scripts.exportar(
	fonteDadosContabilidade: fonteDadosContabilidade,
	registroContabil: registroContabil,
  	contaCorrenteRegistroContabil: contaCorrenteRegistroContabil,
  	componenteContaCorrenteRegistroContabil: componenteContaCorrenteRegistroContabil,
    validacaoExecucaoItem: validacaoExecucaoItem,
  	balanceteDinamico: balanceteDinamico,
  	documentosEscriturados: documentosEscriturados,
    configuracaoContaCorrente: configuracaoContaCorrente,
    balanceteDinamicoContaCorrente: balanceteDinamicoContaCorrente,
    configuracaoContaCorrenteMascarasContas: configuracaoContaCorrenteMascarasContas,
    balanceteDinamicoContaCorrenteResumido: balanceteDinamicoContaCorrenteResumido,
    pathParamsRegistroContabil_GET: pathParamsRegistroContabil_GET,
  	pathParamsContaCorrenteRegistroContabil_GET: pathParamsContaCorrenteRegistroContabil_GET,
  	pathParamsBalanceteDinamico_GET: pathParamsBalanceteDinamico_GET,
    pathParamsDocumentosEscriturados_GET: pathParamsDocumentosEscriturados_GET,
    pathParamsConfiguracaoContaCorrente_GET: pathParamsConfiguracaoContaCorrente_GET,
    pathParamsBalanceteDinamicoContaCorrente_GET: pathParamsBalanceteDinamicoContaCorrente_GET,
    pathParamsBalanceteDinamicoContaCorrenteResumido_GET: pathParamsBalanceteDinamicoContaCorrenteResumido_GET
)
