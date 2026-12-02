autentica = importar 'configpixbb_v_2' ;
credenciais = autentica.autorizar();

montaToken = credenciais.clientId +':'+ credenciais.clientSecret;
authorization=  BaseCodec.padrao64().codifica(montaToken).texto();
gwAppKey = credenciais.gwAppKey;

qrCode = {conteudo ->
    imprimir 'conteudo : ' + conteudo ;
    accessToken = gerarAccessToken(authorization)
    qrCode = gerarQrCode(conteudo, accessToken, gwAppKey)

    if (qrCode == null) {
        return null;
    } else {
        return [
                qrCode             : qrCode.qrCode,
                linkQrCode         : qrCode.linkQrCode,
                situacao           : qrCode.estadoSolicitacao,
                dataHoraSolicitacao: qrCode.timestampCriacaoSolicitacao,
                codigoSolicitacao  : qrCode.codigoConciliacaoSolicitante,
                versaoSolicitacao  : qrCode.numeroVersaoSolicitacaoPagamento
        ]
    }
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

    if (qrCodeResposta.sucesso()) {
        qrCode = qrCodeResposta.json()
        imprimir 'qrCode : ' + qrCode ;
    } else {
        imprimir 'Ocorreu um erro durante a geração de QR Code, na API do Banco do Brasil, para a guia ' + conteudo;
        imprimir 'Erro: ' + qrCodeResposta.conteudo();
        qrCode = null;
    }

    return qrCode
}

Scripts.exportar(qrCode: qrCode);