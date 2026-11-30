
//? MÉTODO QUE CONSULTA AS INFORMAÇÕES DO TOKEN UTILIZADO NA ENTIDADE
def getInfoToken = { token ->

  url = "https://plataforma-oauth.betha.cloud/auth/oauth2/tokeninfo?access_token="
  urlConsulta = url.concat(token.replace("Bearer ",""));

  resposta = Http.servico(urlConsulta)
                 .GET();

  return resposta.json();

}


//? MÉTODO QUE REALIZA O ENVIO DOS LOTES VIA SERVICE LAYER
def setEnvioLote = { params ->

  logEnvio = [];
  host = params.host?:"https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/";
  urlCompleta = host.concat(params.url);

  servico = Http.servico(urlCompleta)
                .chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)

  imprimir "[INFO] ${Datas.hoje().format('dd/MM/yyyy hh:mm:ss')} - Início do envio dos lotes das ${params.tipo}."

  for(it in params.jsonLote.collate(50)) {

    switch(params.verbo){
      case "GET": servicoEnvio = servico.GET(); break;
      case "POST": servicoEnvio = servico.POST(JSON.escrever(it), Http.JSON); break;
      case "PUT": servicoEnvio = servico.PUT(JSON.escrever(it), Http.JSON); break;
      case "DELETE": servicoEnvio = servico.DELETE(JSON.escrever(it), Http.JSON); break;
    }

    logEnvio << [ codigoRetorno: servicoEnvio.codigo(),
                  retornoEnvio: servicoEnvio.conteudo() ]

    esperar 1.segundo

  }

  imprimir "[INFO] Dados do Envio: " + JSON.escrever(logEnvio)
  imprimir "[INFO] ${Datas.hoje().format('dd/MM/yyyy hh:mm:ss')} - Fim do envio dos lotes das ${params.tipo}."

  return logEnvio;

}


//? MÉTODO QUE CONSULTA AS INFORMAÇÕES VIA SERVICE LAYER
def getInfoEnvio = { params ->

  host = params.host?:"https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/"
  urlCompleta = host.concat(params.url);

  if(params.offSet){
    urlCompleta = urlCompleta.concat("?offset=$params.offSet");
  }

  resposta = Http.servico(urlCompleta)
                 .chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE)
                 .GET();

  return resposta.json();

}

Scripts.exportar( getInfoToken: getInfoToken,
                  setEnvioLote: setEnvioLote,
                  getInfoEnvio: getInfoEnvio );
