Fonte_Tributos = Dados.tributos.v2
fonteTabelasAuxiliares = Fonte_Tributos.tabelasAuxiliares
filtroTabelasAuxiliares = "descricao = 'Configuração Pix - Itaú Unibanco'"
dadosTabelasAuxiliares = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliares, primeiro:true)

se (!dadosTabelasAuxiliares.codigoTabelaAuxiliar ) {
  NOME_TABELA = "Configuração Pix - Itaú Unibanco"
  
  tabelaIntegracao = [
    descricao: NOME_TABELA,
    campos: [
      [ index: 0, exibe: true, tamanho: 500, tipo: "TEXTO", descricao: "Client Id" ],
      [ index: 1, exibe: true, tamanho: 500, tipo: "TEXTO", descricao: "Client Secret" ],
      [ index: 2, exibe: true, tamanho: 500, tipo: "TEXTO", descricao: "Chave DICT" ]
    ]
  ]

  retorno = Fonte_Tributos.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
}

getCredentials = {
  buscaDadosConfiguracao = Fonte_Tributos.tabelaAuxiliar.registros.busca(parametros:["codigoTabelaAuxiliar":dadosTabelasAuxiliares.codigoTabelaAuxiliar],primeiro:true)
  
  se (!buscaDadosConfiguracao.campo1){
    return null
  }
  
  clientId =  buscaDadosConfiguracao.campo1
  clientSecret = buscaDadosConfiguracao.campo2
  chaveDict = buscaDadosConfiguracao.campo3
  
  return [
	clientId: clientId,
    clientSecret: clientSecret,
    chaveDict: chaveDict
  ]
}  

Scripts.exportar(getCredentials: getCredentials);