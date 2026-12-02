
retornaRegistro = { servicoApi, anoExercicio, arquivoNexxera ->
  retorno = []; 
  Fonte_Tributos = Dados.tributos.v2 ;
  fonteTabelasAuxiliares = Fonte_Tributos.tabelasAuxiliares;
  filtroTabelasAuxiliares = "descricao = 'Configurações Nexxera'"
  dadosTabelasAuxiliares = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliares, primeiro:true )
  
  /*Verifica se existe chave api informada */
  se (!dadosTabelasAuxiliares.codigoTabelaAuxiliar ) {
    Scripts.configuracao_nexxera.executar();
    suspender("Informe a chave API na configurações Nexxera localizada em 'Cadastro Gerais'. ");
  }
  
  /*Busca chave api*/
  fonteRegistros = Fonte_Tributos.tabelaAuxiliar.registros;
  dadosRegistros = fonteRegistros.busca(parametros:["codigoTabelaAuxiliar":dadosTabelasAuxiliares.codigoTabelaAuxiliar], primeiro:true)
  chaveApi =  dadosRegistros.campo1;
  
  se(servicoApi == 'buscaBaixa'){
    /*Busca lista de arquivos disponiveis para baixa*/
    listaArquivosResposta = Http.servico('https://api.nexxera.com/skyline/api/v1/files?initial_date=01-01-' + anoExercicio + '&final_date=31-12-'+ anoExercicio )
    .cabecalho('service-token', chaveApi)
    .GET();
    listaArquivo = listaArquivosResposta.json().result;
    imprimir listaArquivosResposta.conteudo(); 
    imprimir listaArquivo;
    retorno = [ registro: listaArquivo]
  }senao{
    se(servicoApi == 'leArquivo'){
      listaDownloadsResposta = Http.servico('https://api.nexxera.com/skyline/api/v1/requests/download')
      .cabecalho('service-token', chaveApi) 
      .POST([ filename: arquivoNexxera ], Http.JSON);
      imprimir listaDownloadsResposta.conteudo();
      imprimir listaDownloadsResposta.json().url;
      
      resposta = Http.servico(listaDownloadsResposta.json().url).GET();
      conteudoArquivo =  resposta.conteudo() ;
      retorno = [ registro: conteudoArquivo]  
    }senao{
      se(servicoApi == 'recuperaArquivo'){
        imprimir 'arquivoNexxera '  + arquivoNexxera  + ' - '  +  servicoApi;   
        restaurarResposta = Http.servico('https://api.nexxera.com/skyline/api/v1/files/unread')
        .cabecalho('service-token', chaveApi) 
        .PUT(arquivoNexxera, Http.JSON); 
        imprimir restaurarResposta.conteudo(); 
        
      }
    }
  }
  return retorno;
}
Scripts.exportar(retornaRegistro: retornaRegistro);