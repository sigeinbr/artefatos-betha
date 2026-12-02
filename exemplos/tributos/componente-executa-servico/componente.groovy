
retornaRegistro = { servicoApi,maximoRegistrosApi,versaoApi,identificador ->
  Fonte_Tributos = Dados.tributos.v2 ;
  fonteTabelasAuxiliares = Fonte_Tributos.tabelasAuxiliares;
  filtroTabelasAuxiliares = "descricao = 'Configurações REDESIM (Empreendedor Digital)'"
  dadosTabelasAuxiliares = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliares, primeiro:true )
  
  /*Verifica se existe chave api informada */
  se (!dadosTabelasAuxiliares.codigoTabelaAuxiliar ) {
    Scripts.configuracao_redesim_ed.executar();
    suspender("Informe as credenciais na tabela Configurações REDESIM (Empreendedor Digital) localizada em 'Cadastro Gerais'. ");
  }
  
  /*Busca credenciais api*/
  fonteRegistros = Fonte_Tributos.tabelaAuxiliar.registros;
  dadosRegistros = fonteRegistros.busca(parametros:["codigoTabelaAuxiliar":dadosTabelasAuxiliares.codigoTabelaAuxiliar], primeiro:true)
  urlApi =  dadosRegistros.campo1;
  accessKeyIdApi =  dadosRegistros.campo2;
  secretAccessKeyApi =  dadosRegistros.campo3;  
  usuariosNotificar = dadosRegistros.campo8;
  quantidadeEmpresas = dadosRegistros.campo9?:0;

  se(quantidadeEmpresas.toInteger() > 0 ){
    maximoRegistrosApi = quantidadeEmpresas;
  }
  
    
  se(servicoApi == 'recuperaEstabelecimentos'){
    conteudo =  [
      accessKeyId : accessKeyIdApi,
      secretAccessKey : secretAccessKeyApi,
      maximoRegistros : maximoRegistrosApi,
      versao : versaoApi
    ]
  }  
  se(servicoApi == 'informaRecebimento'){ 
    //  imprimir accessKeyIdApi + '////' + secretAccessKeyApi + '*****' + identificador ;
    conteudo = [
      accessKeyId : accessKeyIdApi,
      secretAccessKey : secretAccessKeyApi,
      identificador: [identificador]
    ]       
  }
  
  
  
  se(servicoApi == 'recuperaEstabelecimentoPorIdentificador') {
    conteudo =  [
      accessKeyId : accessKeyIdApi,
      secretAccessKey : secretAccessKeyApi,
      identificador: identificador,
      versao : versaoApi
    ]
  }
  
  
  /*Busca lista de arquivos disponiveis para baixa*/
  listaArquivosResposta = Http.servico(urlApi + servicoApi)
  .cabecalho('Content-Type', 'application/json')
  .aceitarTipoMidia('application/json').POST(conteudo)
  registroRetorno = listaArquivosResposta.json();
  
  return [ registro: registroRetorno, usuariosNotificar: usuariosNotificar]
}
Scripts.exportar(retornaRegistro: retornaRegistro);

