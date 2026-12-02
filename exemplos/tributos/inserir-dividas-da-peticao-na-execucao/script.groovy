 execucoes = Dados.procuradoria.v2.execucoesFiscais.buscar(criterio: "situacao in ('AJUIZAMENTO','TRAMITACAO')",ordenacao: "codigoExecucao asc")
percorrer (execucoes) { ex ->
  
  //dividas na petição
  documentosDividas = Dados.procuradoria.v2.documentosDividaScript.buscar(criterio: "tipoDocumento ='P' and idDocumento = $ex.idPeticao and anoDocumento = $ex.anoPeticao").collect{it.idDivida}.unique()
  
  //dividas na execução
  dividasExecucao = Dados.procuradoria.v2.execucoesFiscaisDividas.buscar(criterio: "idExecucaoFiscal = $ex.id").collect{it.idDivida}.unique()?:[0]    
  fonteDividas = Dados.procuradoria.v2.dividas.buscar(criterio: "controle not in ('CDA_EMITIDA','NAO_INICIADO') and situacaoDivida in ('PARCELADA','SUSPENSA','ABERTO') and id in (${dividasExecucao.join(",")})")?.collect{it.id}?.unique()?:[]
  
  // se tiver mais na petição do que na execução
  se(documentosDividas.size() > fonteDividas.size()){
    
    // inserindo dividas 
    
    percorrer(documentosDividas){div->
      conteudo = [
        [
          idIntegracao: "INTEGRACAO1",
          execucoesFiscaisDividas: [
            idExecucaoFiscal: ex.id,
            idDivida: div,
            desativado: "N"
          ]
        ]
      ]
      
      imprimir JSON.escrever(conteudo);
      
      url = "https://procuradoria.betha.cloud/service-layer-procuradoria/api/execucoesFiscaisDividas"
      requisicao = Http.servico(url).chaveIntegracao(Variavel.token)
      requisicao = requisicao.POST(JSON.escrever(conteudo), Http.JSON)
      
      imprimir "envio => ${requisicao.codigo()} => ${requisicao.conteudo()}"
      
      se(!(requisicao.codigo() in 200..205)){ 
        imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}" 
      } 
    }
    
    // inserindo (fim)
    
    imprimir  ex.codigoExecucao, ex.processo, ex.idPeticao, ex.anoPeticao
  }
  
}