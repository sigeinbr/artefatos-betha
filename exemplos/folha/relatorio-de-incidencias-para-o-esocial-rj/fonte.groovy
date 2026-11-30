tipoEvento = parametros.tipoEvento.selecionados.valor
Boolean enviaEsocial = parametros.enviaEsocial.selecionado.valor
codigoEvento = parametros.codigoEvento.selecionados.valor
inicioVigenciaParam = parametros.inicioVigencia.valor
se(inicioVigenciaParam != null){
  ano = Numeros.numero( (""+inicioVigenciaParam).esquerda(4) )
  mes = Numeros.numero((""+inicioVigenciaParam).direita(2) )
  inicioVigenciaStr = Datas.data(ano, mes, 1).formatar("yyyy-MM-dd") + "T00:00:00"
  imprimir inicioVigenciaStr
  imprimir "inicioVigencia: $inicioVigenciaParam, $inicioVigenciaStr"
}senao{
  inicioVigenciaStr = null
}
se(codigoEvento.size() == 0){
  codigoEvento = null
}

Boolean somenteDiferentes = parametros.somenteDiferentes.selecionado.valor == "false" ? false : true
Boolean descricaoCompleta = parametros.descricaoCompleta.selecionado.valor == "false" ? false : true

esquema = [
  codigo: Esquema.caracter,
  descricao: Esquema.caracter,
  classificacao: Esquema.caracter,
  enviaEsocial: Esquema.caracter,
  codigoEsocial: Esquema.caracter,
  tabelaRubricas: Esquema.caracter,
  tetoRemuneratorio: Esquema.caracter,
  naturezaRubrica: Esquema.caracter,
  incideRGPS: Esquema.caracter,
  incideIRRF: Esquema.caracter,
  incideFGTS: Esquema.caracter,
  incideContribuicaoSindical: Esquema.caracter,
  incideRPPS: Esquema.caracter,
  incideRGPSFeriasMes: Esquema.caracter,
  incideIRRFFeriasMes: Esquema.caracter,
  incideFGTSFeriasMes: Esquema.caracter,
  incideContribuicaoSindicalFeriasMes: Esquema.caracter,
  descricaoRubrica: Esquema.caracter,
  codigoRubrica: Esquema.caracter,
  inicioVigencia: Esquema.caracter,
  
  formulaRGPS: Esquema.caracter,
  formulaIRRF: Esquema.caracter,
  formulaFGTS: Esquema.caracter,
  formulaSIND: Esquema.caracter,
  formulaRPPS: Esquema.caracter,
  diferente: Esquema.caracter
]
fonte = Dados.dinamico.v2.novo(esquema)

fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento;
//filtroConfiguracaoEvento = "tipo = null and enviaEsocial = null and configuracaoEvento.codigo = null"
filtroConfiguracaoEvento = Criterio.onde("enviaEsocial").igual(enviaEsocial.toString(),[delimitador: ""]).
  e("tipo").contidoEm(tipoEvento, [delimitador:"'"]).
  e("configuracaoEvento.codigo").contidoEm(codigoEvento, [delimitador: "'"]).
  e("inicioVigencia").maiorOuIgualQue(inicioVigenciaStr)
imprimir "filtro: $filtroConfiguracaoEvento"
dadosConfiguracaoEvento = fonteConfiguracaoEvento.buscaHistorico(criterio: filtroConfiguracaoEvento,campos: "script.content, compoemBases(descricao), dependencias(dependencias), id, codigo, descricao, classificacao, enviaEsocial, codigoEsocial, naturezaRubrica, tabelaRubricas, script(id, content), formula, tetoRemuneratorio, incidenciaPrevidenciaSocial, incidenciaIrrf, incidenciaFgts, incidenciaContribuicaoSindicalLaboral, incidenciaRpps, incidenciaPrevidenciaSocialFeriasMes, incidenciaIrrfFeriasMes, incidenciaFgtsFeriasMes, incidenciaContribuicaoSindicalLaboralFeriasMes, descricaoRubrica, codigoRubrica, inicioVigencia",ordenacao: "codigo,inicioVigencia,descricao,codigoEsocial asc")
percorrer (dadosConfiguracaoEvento){ e ->
  se("$e.script".tamanho() < 25){
    imprimir "Evento sem formula. (codigo: $e.codigo; enviaEsocial? $e.enviaEsocial; descricao: $e.descricao)"
    continuar()
  }
  formulaRGPS = "N"
  formulaFGTS = "N"
  formulaIRRF = "N"
  formulaSIND = "N"
  formulaRPPS = "N"
  //imprimir "compoembase: $e.compoemBases.descricao"
  percorrer(e.compoemBases.descricao){ b -> 
    //imprimir "b: $b"
    se(b in ['I.N.S.S.', 'I.N.S.S. 13º SALÁRIO', 'INSS DE FÉRIAS']){
      formulaRGPS = "S"
    }
    se(b in ['F.G.T.S.','F.G.T.S. 13º SALÁRIO','F.G.T.S. AVISO PRÉVIO','F.G.T.S. 13º SALÁRIO SOBRE AFASTAMENTOS - ESOCIAL', 'F.G.T.S. SOBRE AFASTAMENTOS - ESOCIAL']){
      formulaFGTS = "S"
    }
    se(b in ['SINDICATO','CONTRIB. SINDICAL ANUAL']){
      formulaSIND = "S"
    }
    se(b in ['FUNDO DE PREVIDÊNCIA DE FÉRIAS','FUNDO PREVIDÊNCIA','FUNDO PREVIDÊNCIA 13º SALÁRIO']){
      formulaRPPS = "S"
    }
    se(b in ['I.R.R.F.','I.R.R.F. 13º SALÁRIO','I.R.R.F. FÉRIAS','I.R.R.F. FÉRIAS RESCISÃO']){
      formulaIRRF = "S"
    }
  }
  imprimir "formulas: ", formulaRGPS, formulaFGTS,formulaIRRF, formulaSIND, formulaRPPS
  diferente = []
  
  //NATUREZA VAZIA
  se(e.naturezaRubrica == "" || e.naturezaRubrica == null){
    diferente << ["Natureza não preenchida"]
  }
  //INCIDENCIAS
  se(e.incidenciaPrevidenciaSocial == "") {
    descricaoRGPS = []
  }senao{
    descricaoRGPS = e.$incidenciaPrevidenciaSocial.descricao.dividir(" - ")
  }
  se(e.incidenciaRpps == ""){
    descricaoRPPS == []
  }senao{
    descricaoRPPS = e.$incidenciaRpps.descricao.dividir(" - ")
  }
  se(e.incidenciaIrrf == ""){
    descricaoIRRF == []
  }senao{
    descricaoIRRF = e.$incidenciaIrrf.descricao.dividir(" - ")
  }
  se(e.incidenciaFgts == ""){
    descricaoFGTS == []
  }senao{
    descricaoFGTS = e.$incidenciaFgts.descricao.dividir(" - ")
  }
  
  imprimir "descricao: ", descricaoRGPS, descricaoRPPS,descricaoIRRF,descricaoFGTS
  se(descricaoRGPS.size() == 0){ 
    diferente << ["RGPS não informado"]
  }senao{
    imprimir descricaoRGPS[0]
    se(descricaoRGPS[0] == "00" && formulaRGPS == "S"){
      diferente << ["Formula RGPS e incide 00"]
    }
  }
  
  se(descricaoRPPS.size() == 0){ 
    diferente << ["RPPS não informado"]
  }senao{
    se(descricaoRPPS[0] == "00" && formulaRPPS == "S"){
      diferente << ["Formula RPPS e incide 00"]
    }
  }
  
  se(descricaoIRRF.size() == 0){ 
    diferente << ["IRRF não informado"]
  }senao{
    se(descricaoIRRF[0] == "00" && formulaIRRF == "S"){
      diferente << ["Formula IRRF e incide 00"]
    }
  }
  
  se(descricaoFGTS.size() == 0){ 
    diferente << ["FGTS não informado"]
  }senao{
    se(descricaoFGTS[0] == "00" && formulaFGTS == "S"){
      diferente << ["Formula FGTS e incide 00"]
    }
  }
  
  imprimir "diferente: $diferente"
  diferente = (""+diferente).substituir("[","").substituir("]","")
  
  
  incideRGPS = e.incidenciaPrevidenciaSocial ? e.$incidenciaPrevidenciaSocial.descricao : ""
  incideIRRF = e.$incidenciaIrrf ? e.$incidenciaIrrf.descricao : ""
  incideFGTS = e.incidenciaFgts ? e.$incidenciaFgts.descricao : ""
  incideContribuicaoSindical = e.incidenciaContribuicaoSindicalLaboral ? e.$incidenciaContribuicaoSindicalLaboral.descricao : ""
  incideRPPS = e.incidenciaRpps ? e.$incidenciaRpps.descricao : ""
  
  incideRGPSFeriasMes = e.incidenciaPrevidenciaSocialFeriasMes ? e.$incidenciaPrevidenciaSocialFeriasMes.descricao : ""
  incideIRRFFeriasMes = e.incidenciaIrrfFeriasMes ? e.$incidenciaIrrfFeriasMes.descricao : ""
  incideFGTSFeriasMes = e.incidenciaFgtsFeriasMes ? e.$incidenciaFgtsFeriasMes.descricao : ""
  incideContribuicaoSindicalFeriasMes = e.incidenciaContribuicaoSindicalLaboralFeriasMes ? e.$incidenciaContribuicaoSindicalLaboralFeriasMes.descricao : ""
  
  naturezaRubrica = e.naturezaRubrica ? e.$naturezaRubrica.descricao : ""
  
  se(descricaoCompleta == false){
    incideRGPS = incideRGPS != "" ? incideRGPS.dividir(" - ")[0] : ""
    incideIRRF = incideIRRF != "" ? incideIRRF.dividir(" - ")[0] : ""
    incideFGTS = incideFGTS != "" ? incideFGTS.dividir(" - ")[0] : ""
    incideContribuicaoSindical = incideContribuicaoSindical != "" ? incideContribuicaoSindical.dividir(" - ")[0] : ""
    incideRPPS = incideRPPS != "" ? incideRPPS.dividir(" - ")[0] : ""
    naturezaRubrica = naturezaRubrica != "" ? naturezaRubrica.dividir(" - ")[0] : ""
  }
  
  linha = [
    codigo: e.codigo,
    descricao: e.descricao,
    classificacao: e.classificacao,
    naturezaRubrica: naturezaRubrica, 
    enviaEsocial: e.enviaEsocial,
    codigoEsocial: e.codigoEsocial,
    tabelaRubricas: e.tabelaRubricas,
    tetoRemuneratorio: e.tetoRemuneratorio,
    incideRGPS: incideRGPS,
    incideIRRF: incideIRRF,
    incideFGTS: incideFGTS,
    incideContribuicaoSindical: incideContribuicaoSindical,
    incideRPPS: incideRPPS,
    
    incideRGPSFeriasMes: incideRGPSFeriasMes,
    incideIRRFFeriasMes: incideIRRFFeriasMes,
    incideFGTSFeriasMes: incideFGTSFeriasMes,
    incideContribuicaoSindicalFeriasMes: incideContribuicaoSindicalFeriasMes,
    descricaoRubrica: e.descricaoRubrica,
    codigoRubrica: e.codigoRubrica,
    inicioVigencia: e.inicioVigencia.formatar("MM/yyyy"),
    
    formulaRGPS: formulaRGPS,
    formulaIRRF: formulaIRRF,
    formulaFGTS: formulaFGTS,
    formulaSIND: formulaSIND,
    formulaRPPS: formulaRPPS,
    diferente: diferente
  ]
  imprimir "linha: $linha"
  imprimir "somenteDiferentes: $somenteDiferentes, ${diferente.size()}"
  se((somenteDiferentes == true && diferente.size() > 0) || somenteDiferentes == false){
    imprimir "inserindo linha..."
    fonte.inserirLinha(linha)
  }
  
  //suspender ""
}

retornar fonte