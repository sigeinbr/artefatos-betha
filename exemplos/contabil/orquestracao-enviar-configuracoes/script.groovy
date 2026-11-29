parametros.put('configuracao' ,importar("dpr.orquestracao.config"))
params = parametros.configuracao.criar(parametros)
if(params.planoContasId != "" || params.orquestracao == "PLANO_COPIA"){
	params.geracao.exportacao(params)	
}else{
  suspender("\n[ERRO] - Não é permitido exportar configurações contábeis de um exercício que \nnão possua um plano de contas ativo!")
}

// params.utilitarios.finalizaPacote(params)