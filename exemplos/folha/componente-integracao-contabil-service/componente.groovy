def commonsContabil = importar('integracao_contabil_commons')

FontesIntegracao = null
operacaoDiferenteRemover = Criterio.grupo(Criterio.onde("operacao").diferenteDe("REMOVER"))

def getIntegracaoContabil = { integracaoId ->
  def criterio = Criterio.onde("id").igual(integracaoId).e(operacaoDiferenteRemover)
  imprimir "Buscando execução da integração contábil com o filtro: ${criterio}"
  return FontesIntegracao.integracaoContabil.buscarTodos(criterio: criterio, primeiro: true)
}

def getConfiguracaoIntegracaoContabil = { configuracaoIntegracaoId, tipoDespesa ->
  def criterio = Criterio.onde("id").igual(configuracaoIntegracaoId).e("tipoDespesa").igual(tipoDespesa.toUpperCase())
  
  imprimir "Buscando configuração da integração contábil com o filtro: ${criterio}"
  return FontesIntegracao.configuracaoIntegracaoContabil.buscarTodos(criterio: criterio, primeiro: true)
}

def consolidar = { dados ->
  dados.each { objeto ->
    def retornoFonteResultadoConsolidacao = FontesIntegracao.resultadoConsolidacao.importar(conteudo: objeto)
    def retorno = JSON.ler(retornoFonteResultadoConsolidacao.toString())
    def situacaoResultadoConsolidacao = retorno.situacao
    def mensagemResultadoConsolidacao = retorno.mensagem
    imprimir situacaoResultadoConsolidacao + ": " + (mensagemResultadoConsolidacao ? mensagemResultadoConsolidacao : "null")
    if (situacaoResultadoConsolidacao.toUpperCase().equals("ERRO")) {
      imprimir situacaoResultadoConsolidacao + ": " + (mensagemResultadoConsolidacao ? mensagemResultadoConsolidacao : "null")
      
      def tentativa = 1
      while (situacaoResultadoConsolidacao.toUpperCase().equals("ERRO") && tentativa <= 4) {
        if (tentativa == 4) {
          suspender "Importação da consolidação falhou em todas as tentativas. Encerrando execução."
        }
        
        imprimir "Iniciando nova tentativa de importação de consolidação (" + tentativa + "/3)"
        
        retornoFonteResultadoConsolidacao = FontesIntegracao.resultadoConsolidacao.importar(conteudo: objeto)
        retorno = JSON.ler(retornoFonteResultadoConsolidacao.toString())
        
        situacaoResultadoConsolidacao = retorno.situacao
        mensagemResultadoConsolidacao = retorno.mensagem
        
        imprimir situacaoResultadoConsolidacao + ": " + (mensagemResultadoConsolidacao ? mensagemResultadoConsolidacao : "null")
        tentativa++
          }
    }
  }
  imprimir "Importação da consolidação finalizada com sucesso"
}

def finalizar = { protocoloExecucao, integracaoContabil, tipoIntegracao ->
  def objeto = [
    configuracaoIntegracaoId: integracaoContabil.id,
    protocoloExecucao       : protocoloExecucao,
    tipoIntegracao          : tipoIntegracao
  ]
  
  def retornoFonteFinalizacaoConsolidacao = FontesIntegracao.finalizaConsolidacao.finalizar(conteudo: objeto)
  def retorno = JSON.ler(retornoFonteFinalizacaoConsolidacao.toString())
  def situacaoFinalizacaoConsolidacao = retorno.situacao
  def mensagemFinalizacaoConsolidacao = retorno.mensagem
  
  if (situacaoFinalizacaoConsolidacao.toUpperCase().equals("ERRO")) {
    imprimir situacaoFinalizacaoConsolidacao + ": " + (mensagemFinalizacaoConsolidacao ? mensagemFinalizacaoConsolidacao : "null")
    
    def tentativa = 1
    while (situacaoFinalizacaoConsolidacao.toUpperCase().equals("ERRO") && tentativa <= 4) {
      if (tentativa == 4) {
        suspender "Finalização da consolidação falhou em todas as tentativas. Encerrando execução."
      }
      
      imprimir "Iniciando nova tentativa de finalização de consolidação (" + tentativa + "/3)"
      
      retornoFonteFinalizacaoConsolidacao = FontesIntegracao.finalizaConsolidacao.finalizar(conteudo: objeto)
      retorno = JSON.ler(retornoFonteFinalizacaoConsolidacao.toString())
      
      situacaoFinalizacaoConsolidacao = retorno.situacao
      mensagemFinalizacaoConsolidacao = retorno.mensagem
      
      imprimir situacaoFinalizacaoConsolidacao + ": " + (mensagemFinalizacaoConsolidacao ? mensagemFinalizacaoConsolidacao : "null")
      tentativa++;
    }
    imprimir "Consolidação finalizada com sucesso"
  }
}

def getAfastamentos = { query, field, primeiroRegistro ->
  if (primeiroRegistro) {
    return FontesIntegracao.afastamento.buscarTodos(campos: field, criterio: query.toString(), primeiro: primeiroRegistro)
  }
  return FontesIntegracao.afastamento.buscarTodos(campos: field, criterio: query.toString())
}

def getAfastamentosByFonteFolha = { fonteDado, query, field, primeiroRegistro ->
  if (primeiroRegistro) {
    return fonteDado.pessoal.afastamentos.busca(campos: field, criterio: query.toString(), primeiro: primeiroRegistro)
  }
  return fonteDado.pessoal.afastamentos.busca(campos: field, criterio: query.toString()).collect {it}
}

def afastamentos = { competencia, matriculaId ->
  def filtroMovimentacaoMatricula = commonsContabil.criarFiltroBuscarAfastamentos(competencia, "$matriculaId")
  
  return getAfastamentos(filtroMovimentacaoMatricula, "tipoAfastamento, dataAfastamento, dataUltimoDiaAfastamento, afastamentoOrigem, decorrente", false).collect { it ->
    def tipoAfastamentoOrigem = [:]
    
    if (it.afastamentoOrigem != 0) {
      def afastamentoOrigem = getAfastamentos("id = ${it.afastamentoOrigem}", "tipoAfastamento", true)
      tipoAfastamentoOrigem = getTipoAfastamento(afastamentoOrigem.tipoAfastamento)
    }
    
    return [
      dataAfastamento         : it.dataAfastamento,
      dataUltimoDiaAfastamento: it.dataUltimoDiaAfastamento,
      afastamentoOrigem       : [
        tipoAfastamento: tipoAfastamentoOrigem
      ],
      decorrente              : it.decorrente,
      tipoAfastamento         : getTipoAfastamento(it.tipoAfastamento)
    ]
  }
}

def afastamentosByFonteFolha = { fonteDado, competencia, matriculaId ->
  def filtroMovimentacaoMatricula = commonsContabil.criarFiltroBuscarAfastamentosByFonteFolha(competencia, "$matriculaId")
  
  return getAfastamentosByFonteFolha(fonteDado, filtroMovimentacaoMatricula, "tipoAfastamento(id, descricao, classificacao), inicioAfastamento, fimAfastamento, afastamentoOrigem(tipoAfastamento(id, descricao, classificacao), id, inicioAfastamento, fimAfastamento), decorrente", false).collect { it ->
    def tipoAfastamentoOrigem = [:]
    
    if (it.afastamentoOrigem) {
      def afastamentoOrigem = getAfastamentosByFonteFolha(fonteDado, "id = ${it.afastamentoOrigem.id}", "tipoAfastamento(id, descricao, classificacao)", true)
      tipoAfastamentoOrigem = afastamentoOrigem.tipoAfastamento
    }
    
    return [
      dataAfastamento         : it.inicioAfastamento,
      dataUltimoDiaAfastamento: it.fimAfastamento,
      afastamentoOrigem       : [
        tipoAfastamento: tipoAfastamentoOrigem
      ],
      decorrente              : it.decorrente,
      tipoAfastamento         : it.tipoAfastamento
    ]
  }
}

def afastamentoLicencaMaternidadeAbortoAdocao = { competenciaYearMonth, matriculaId, tipoProcessamento -> 
  def competencia = commonsContabil.converterYearmonthParaLocalDate(competenciaYearMonth)
  if (tipoProcessamento == "DECIMO_TERCEIRO_SALARIO") {
    if (competencia.before(Datas.data(2015, 12, 01))) {
      return false
    } else {
      return true
    }
  } else {
    if (competencia.before(Datas.data(2015, 11, 01))) {
      return false
    }
  }
  
  def eDescAfastamento = false
  def afastamentoNaoHabilitado = ["Q1", "Q2", "Q3", "Q4"]
  
  for (afastamento in afastamentos(competencia, matriculaId)) {
    def codigoSefipAfastamento = commonsContabil.classificacaoAfastamentoPatronal(afastamento.tipoAfastamento.classificacao.toString())
    
    if (afastamentoNaoHabilitado.contains(codigoSefipAfastamento)) {
      eDescAfastamento = true
    }
  }
  return eDescAfastamento
}

def afastamentoLicencaMaternidadeAbortoAdocaoByFonteFolha = { fonteDado, competenciaYearMonth, matriculaId, tipoProcessamento ->
  def competencia = commonsContabil.converterYearmonthParaLocalDate(competenciaYearMonth)
  if (tipoProcessamento == "DECIMO_TERCEIRO_SALARIO") {
    if (competencia.before(Datas.data(2015, 12, 01))) {
      return false
    } else {
      return true
    }
  } else {
    if (competencia.before(Datas.data(2015, 11, 01))) {
      return false
    }
  }
  
  def eDescAfastamento = false
  def afastamentoNaoHabilitado = ["Q1", "Q2", "Q3", "Q4"]
  
  for (afastamento in afastamentosByFonteFolha(fonteDado, competencia, matriculaId)) {
    def codigoSefipAfastamento = commonsContabil.classificacaoAfastamentoPatronal(afastamento.tipoAfastamento.classificacao.toString())
    
    if (afastamentoNaoHabilitado.contains(codigoSefipAfastamento)) {
      eDescAfastamento = true
    }
  }
  return eDescAfastamento
}

def getTipoAfastamento(tipoAfastamentoId) {
  if (tipoAfastamentoId == null || tipoAfastamentoId == 0) {
    return [:]
  }
  
  def filtroTipoAfastamento = "id = $tipoAfastamentoId"
  return FontesIntegracao.tipoAfastamento.buscarTodos(criterio: filtroTipoAfastamento, campos: "classificacao, descricao", primeiro: true)
}

def vinculoEmpregaticio = { tipoMatricula, id ->
  if (tipoMatricula != "FUNCIONARIO") {
    return [:]
  }
  def filtroVinculoEmpregaticio = "id = ${id}"
  return FontesIntegracao.vinculoEmpregaticio.buscarTodos(criterio: filtroVinculoEmpregaticio, primeiro: true, campos: 'sefip')
}

def vinculoEmpregaticioByFonteFolha = { fonteDado, tipoMatricula, id ->
  if (tipoMatricula != "FUNCIONARIO") {
    return [:]
  }
  def filtroVinculoEmpregaticio = "id = ${id}"
  return fonteDado.pessoal.vinculoEmpregaticio.busca(criterio: filtroVinculoEmpregaticio, primeiro: true, campos: 'codigoSefip')
}

def configuracaoEncargoSocialByFonteFolha = { fonteDado, filtroConfigEncargoSocial ->
  return fonteDado.folha.manutencaoEstabelecimento.busca(
    campos: "inicioVigencia, encargosGeral(percentualGilRat, fap, percentualInssEmpregador), previdencias(taxaAdministrativaContribuicaoEntidade, indiceAporteContribuicaoEntidade, fundoContribuicaoEntidade, tipoPrevidencia)",
    criterio: filtroConfigEncargoSocial,
    ordenacao: "inicioVigencia desc",
    primeiro: true,
    parametros: [limit: 1])
}

def getParametroIsencaoPatronal = {
  def dadosConfiguracaoCalculo = FontesIntegracao.configuracaoCalculo.buscarTodos(campos: "isencaoInssPatronalAfastamento", primeiro: true)
  if (dadosConfiguracaoCalculo) {
    return dadosConfiguracaoCalculo.isencaoInssPatronalAfastamento ?: false
  }
  return false
}

def getParametroIsencaoPatronalByFonteFolha = { fonteDado ->
  def dadosConfiguracaoCalculo = fonteDado.folha.parametrosGerais.buscaParametroCalculo(campos: "isencaoInssPatronalAfastamento", parametros: [limit: 1], primeiro: true)
  if (dadosConfiguracaoCalculo) {
    return dadosConfiguracaoCalculo.isencaoInssPatronalAfastamento ?: false
  }
  return false
}

def inicializar = { fontes ->
  FontesIntegracao = fontes
  return [
    afastamentoLicencaMaternidadeAbortoAdocao 				: afastamentoLicencaMaternidadeAbortoAdocao,
    afastamentoLicencaMaternidadeAbortoAdocaoByFonteFolha	: afastamentoLicencaMaternidadeAbortoAdocaoByFonteFolha,
    vinculoEmpregaticio                						: vinculoEmpregaticio,
    vinculoEmpregaticioByFonteFolha  				  		: vinculoEmpregaticioByFonteFolha,
    configuracaoEncargoSocialByFonteFolha   				: configuracaoEncargoSocialByFonteFolha,
    getParametroIsencaoPatronal        						: getParametroIsencaoPatronal,
    getParametroIsencaoPatronalByFonteFolha   				: getParametroIsencaoPatronalByFonteFolha,
    afastamentos                       						: afastamentos,
    getIntegracaoContabil				              		: getIntegracaoContabil,
    getConfiguracaoIntegracaoContabil  						: getConfiguracaoIntegracaoContabil,
    consolidar				                         		: consolidar,
    finalizar               				           		: finalizar
  ]
}

exportar(inicializar : inicializar)