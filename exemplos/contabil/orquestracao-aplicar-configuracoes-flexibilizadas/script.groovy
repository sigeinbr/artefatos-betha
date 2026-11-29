parametros.put('configuracao' ,importar("dpr.orquestracao.config"))
params = parametros.configuracao.aplicar(parametros)
params.geracao.insercao(params)