autentica = importar 'configpixbb' ;
credenciais = autentica.autorizar();

authorization = credenciais.authorization;
gwAppKey = credenciais.gwAppKey;  

qrCode = {conteudo -> 
    imprimir 'conteudo : ' + conteudo ;
  	accessToken = gerarAccessToken(authorization)
  	qrCode = gerarQrCode(conteudo, accessToken, gwAppKey)
  
    return [
            qrCode: qrCode.qrCode,
            linkQrCode: qrCode.linkQrCode,
            situacao: qrCode.estadoSolicitacao,
            dataHoraSolicitacao: qrCode.timestampCriacaoSolicitacao,
            codigoSolicitacao: qrCode.codigoConciliacaoSolicitante,
            versaoSolicitacao: qrCode.numeroVersaoSolicitacaoPagamento
	]
}

gerarAccessToken = {authorization -> 
	tokenResposta = Http.servico('https://oauth.bb.com.br/oauth/token')
		.cabecalho('Authorization','Basic ' + authorization)
        .POST('grant_type=client_credentials&scope=pix.arrecadacao-requisicao', 'application/x-www-form-urlencoded');
     
  	token = tokenResposta.json();
    accessToken = token.access_token ; 
    imprimir "token COMPONENTE: " + token ;
  	return accessToken  
}

gerarQrCode = {conteudo, accessToken, gwAppKey  -> 
  
  	imprimir "ENVIANDO POST QRCODE..."

	qrCodeResposta = Http.servico('https://api.bb.com.br/pix-bb/v1/arrecadacao-qrcodes')
		.parametro('gw-dev-app-key', gwAppKey)
  		.cabecalho('Authorization', 'Bearer ' + accessToken )
		.POST(conteudo, Http.JSON);
  
    qrCode = qrCodeResposta.json() 
    imprimir 'qrCode : ' + qrCode ; 
  	return qrCode  
}

Scripts.exportar(qrCode: qrCode);