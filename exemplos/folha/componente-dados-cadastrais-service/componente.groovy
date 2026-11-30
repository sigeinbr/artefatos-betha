primeiroArquivoTxt = true

def montarLinha = { configArquivo, params ->
    def dado = configArquivo['dados']
    def campos = configArquivo['campos'];
    def linha = ""
    configArquivo['campos'].eachWithIndex { campo, indexCampo ->
        def campoValido = removerPontoVirgula(dado[campo])

        if (campo == "operacao" && params.IS_CARGA_INICIAL) {
            campoValido = "I"
        }

        linha += campoValido

        def ultimoCampo = campos.size() == indexCampo + 1
        if (!ultimoCampo) {
            linha += ";"
        }
    }
    linha += "\n"
    return linha;
}

def enviarTxt = { arquivoZip, paramsService, primeiroArquivoTxt = false ->
    Resultado.arquivo(arquivoZip) //apesar conferir se esta acessando a variavel ZIP
    service = Http.servico(paramsService.HOST_TRANSPARENCIA + "enviararquivos")
    respostPost = service.criarFormularioMultipart()
            .parametro('dados', arquivoZip, Http.ARQUIVO)
            .parametro('chaveAcesso', paramsService.CHAVE_ACESSO)
            .parametro('cnpj', paramsService.CNPJ)
            .parametro('grupoDesktop', 'pessoal')
            .parametro('cargaInicial', paramsService.IS_CARGA_INICIAL ? "S" : "N")
            .parametro('arquivoInicial', primeiroArquivoTxt ? "S" : "N")
            .parametro('versaoImport', '1.4')
            .parametro('email', paramsService.EMAIL_RETORNO)
            .parametro('userName', 'pessoal')
            .POST()

    primeiroArquivoTxt = false

    def respost = respostPost.conteudo()
    if (respost != 'sucesso') {
        imprimir "Houve falha ao entregar os arquivos cadastrais no Transparência Fly. Tente novamente."
        suspender respost
    }
    imprimir "Arquivos TXT's enviados com sucesso."
  	//esperar 60.segundos
}

def finalizarEnvioTxt = { params ->
  
    def respostaFinaliza = Http.servico(params.HOST_TRANSPARENCIA + "finalizaenvio")
            .criarFormularioMultipart()
            .parametro('chavesAcesso', params.CHAVE_ACESSO)
            .parametro('email', params.EMAIL_RETORNO)
            .parametro("grupoDesktop", 'pessoal')
            .POST()

    resp = respostaFinaliza.conteudo()
    respostaFinaliza.imprimir()
    if (resp != 'sucesso') {
        imprimir "Houve falha ao disparar o comando para processamento. Tente novamente."
        suspender resp
    }
	
    imprimir "Comando para processamento dos cadastrais disparado com sucesso."
}

def removerPontoVirgula(str) {
    def campo = "$str"
    return campo ? campo.expressao(~/[;]/).substituirPor("") : ''
}

exportar(
        enviarTxt: enviarTxt,
        montarLinha: montarLinha,
        finalizarEnvioTxt: finalizarEnvioTxt,
)