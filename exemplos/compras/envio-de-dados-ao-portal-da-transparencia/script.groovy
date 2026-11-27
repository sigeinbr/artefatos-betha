idEntidade = parametros.idEntidade.valor;
p_classifTipoInstrumento = parametros.classifTipoInstrumento.selecionados.valor?:nulo;

se (p_classifTipoInstrumento) {
  retorno = ""

  for(tipoInstrumento in p_classifTipoInstrumento){
    se(retorno != ""){
      retorno +=","
    }
    retorno +="'$tipoInstrumento'"
  }

  p_classifTipoInstrumento = retorno
} senao {
  se (contextoExecucao.idDatabase == 79 || contextoExecucao.idDatabase == 559) { //Entidade de Mandirituba
    p_classifTipoInstrumento = "'CONTRATO','ATA','CONTRATO_TERMO_INICIAL'"
  } senao {
  p_classifTipoInstrumento = "'CONTRATO','CONTRATO_TERMO_INICIAL'"
  }
}

apiCadastral = importar("transparencia.dadoscadastrais");
apiExercicio = importar("transparencia.dadosporexercicio");
apiDocumentos = importar("transparencia.documentos");

//endereço do ambiente oficial
hostTransparencia = "https://e-gov.betha.com.br/transparencia-importacao-rest/";

usaSequencial = 'N';

se ((idEntidade == '32') || (idEntidade == '35') || (idEntidade == '239') || (idEntidade == '240') || (idEntidade == '243') || (idEntidade == '248') ||
    (idEntidade == '249') || (idEntidade == '250') || (idEntidade == '251') || (idEntidade == '252') || (idEntidade == '303') || (idEntidade == '306') ||
    (idEntidade == '308') || (idEntidade == '419') || (idEntidade == '444') || (idEntidade == '619') || (idEntidade == '1040') || (idEntidade == '1049') ||
    (idEntidade == '1050') || (idEntidade == '1051') || (idEntidade == '1692') || (idEntidade == '2188') || (idEntidade == '2250') || (idEntidade == '2330') ||
    (idEntidade == '2881') || (idEntidade == '3793'))  {
  usaSequencial = 'S';
}

hostTransparenciaVerificacao = hostTransparencia + "verificarenviosanteriores";
respostaVerificacao = "";
dados = [];
dadosProcessado = [];
fonteLoteEnvio = Dados.compras.v1.transparenciaLoteEnvio;
dados = [situacao: 'AGUARDANDO_ENVIO'];

  configEnvio = Dados.compras.v1.transparencia.cloud.configuracao.busca(criterio: "entidade.id = ${idEntidade} and integracaoTranspType = 'TRANSP_FLY'", campos: "idScript, cargaInicial, chaveAcesso, configuracaoPadraoTransp(cnpjEnvio, email, entidade(id))", primeiro: true);

  dadosLotes = fonteLoteEnvio.busca(criterio: "situacao = 'ENVIADO'", ordenacao = "dataHoraEnvio desc");

  //Consulta envios anteriores
  verificaLotes = true;
  percorrer(dadosLotes){
    se (verificaLotes){
      dataHoraEnvio = item.dataHoraEnvio.formatar('yyyy-MM-dd HH:mm:ss');
      respostaVerificacao = Http.servico(hostTransparenciaVerificacao).criarFormularioMultipart()
            .parametro('chaveAcesso', configEnvio.chaveAcesso)
            .parametro('cnpj', configEnvio.configuracaoPadraoTransp.cnpjEnvio)
            .parametro('email', configEnvio.configuracaoPadraoTransp.email)
            .parametro('dhUltimoEnvio', dataHoraEnvio)
            .parametro("grupoDesktop", 'compras').POST();

      se (respostaVerificacao.conteudo() == 'sucesso'){
        dadosProcessado = [situacao: 'PROCESSADO'];
      } senao {
        dadosProcessado = [situacao: 'PROCESSADO_COM_ERRO'];
      }

      fonteLoteEnvio.atualiza(parametros: [idLoteEnvio: item.id], conteudo: dadosProcessado);
    }
  }

  se (verificaLotes){
    ehCargaInicial = 'N';
    ehCargaInicialBoolean = false;
    se (configEnvio.cargaInicial == true){
      ehCargaInicial = 'S';
      ehCargaInicialBoolean = true;
    }
    imprimir '------ Montando dados cadastrais ------';
    nomeArquivo = 'flytransparencia_compras_entid_' + configEnvio.configuracaoPadraoTransp.entidade.id;

    loteEnvio = fonteLoteEnvio.cria(parametros: [idEntidade: idEntidade, idScript: configEnvio.idScript, cargaInicial: ehCargaInicialBoolean], conteudo: []);

    idLoteEnvioParam = loteEnvio.id;

    arquivoCadastral = apiCadastral.gerarDadosCadastrais(idLoteEnvioParam, nomeArquivo, ehCargaInicial, idEntidade, p_classifTipoInstrumento);

    arquivoZip = Arquivo.novo(nomeArquivo + '.zip', 'zip');
    arquivoZip.adicionar(arquivoCadastral);

    servico = Http.servico(hostTransparencia + 'enviararquivos');
    respostaEnvio = servico.criarFormularioMultipart()
        .parametro('chaveAcesso', configEnvio.chaveAcesso)
        .parametro('cnpj', configEnvio.configuracaoPadraoTransp.cnpjEnvio)
        .parametro('grupoDesktop', 'compras')
        .parametro('cargaInicial', ehCargaInicial)
        .parametro('versaoImport', '1.3')
        .parametro('email', configEnvio.configuracaoPadraoTransp.email)
        .parametro('dados', arquivoZip, Http.ARQUIVO)
        .parametro('arquivoInicial', 'S')
        .POST();

    conteudoRespostaEnvio = "";
    se (respostaEnvio.contemResultado()) {
      conteudoRespostaEnvio = respostaEnvio.conteudo()
    }

    se (conteudoRespostaEnvio == "" || conteudoRespostaEnvio != "sucesso") {
      suspender("Ocorreu um erro no envio dos dados para o Fly Transparência: $conteudoRespostaEnvio")
    }

    respostaFinaliza = '';

    imprimir '------ Montando dados por exercício ------';
    temEditalPublicCompDireta = 'N';

    se (configEnvio.configuracaoPadraoTransp.enviaCompraDiretaEditalPublicado == true){
      temEditalPublicCompDireta = 'S';
    }

    se (respostaEnvio.sucesso()){
      exercicios = Dados.compras.v1.parametrosExercicios.busca(campos: "exercicio");
      nomeArquivoExerc = '';
      respostaEnvioExerc = '';
      resultadoRequisicao = true;
      percorrer (exercicios){
        existeArquivo = false;
        nomeArquivoExerc = nomeArquivo + '_' + item.exercicio;

        imprimir 'Exercício: ' + item.exercicio;
        arquivoExercicio = apiExercicio.gerarDadosPorExercicio(idLoteEnvioParam, nomeArquivoExerc, ehCargaInicial, item.exercicio, temEditalPublicCompDireta);

        arquivoRetorno = Arquivo.ler(arquivoExercicio, 'txt', [charset: 'iso-8859-1']);
        se (arquivoRetorno.contemProximaLinha()){
          existeArquivo = true;
        }
        se (existeArquivo == true && resultadoRequisicao){
          arquivoExercZip = Arquivo.novo(nomeArquivoExerc + '.zip', 'zip');
          arquivoExercZip.adicionar(arquivoExercicio);

          respostaEnvioExerc = servico.criarFormularioMultipart()
                                .parametro('chaveAcesso', configEnvio.chaveAcesso)
                                .parametro('cnpj', configEnvio.configuracaoPadraoTransp.cnpjEnvio)
                                .parametro('grupoDesktop', 'compras')
                                .parametro('cargaInicial', ehCargaInicial)
                                .parametro('versaoImport', '1.3')
                                .parametro('email', configEnvio.configuracaoPadraoTransp.email)
                                .parametro('dados', arquivoExercZip, Http.ARQUIVO)
                                .parametro('arquivoInicial', 'N')
                                .POST();

          conteudoRespostaEnvioExerc = "";
          se (respostaEnvioExerc.contemResultado()) {
            conteudoRespostaEnvioExerc = respostaEnvio.conteudo()
          }

          se (conteudoRespostaEnvioExerc == "" || conteudoRespostaEnvioExerc != "sucesso" || !respostaEnvioExerc.sucesso()){
            resultadoRequisicao = false;
          }
        }
      }
    }

    imprimir '------- Finalizando envio -------';
    se (respostaEnvio.sucesso() || (resultadoRequisicao)) {
      servicoFinalizacao = Http.servico(hostTransparencia + 'finalizaenvio');
      respostaFinaliza = servicoFinalizacao.criarFormularioMultipart()
            .parametro('chavesAcesso', configEnvio.chaveAcesso)
            .parametro('email', configEnvio.configuracaoPadraoTransp.email)
            .parametro('grupoDesktop', 'compras').POST();
    }

    conteudoRespostaFinaliza = "";
    se (respostaFinaliza.contemResultado()) {
      conteudoRespostaFinaliza = respostaFinaliza.conteudo()
    }

    se (conteudoRespostaFinaliza == "" || conteudoRespostaFinaliza != "sucesso") {
      suspender("Ocorreu um erro ao finalizar o envio dos dados para o Fly Transparência: $conteudoRespostaFinaliza")
    }

    se (!resultadoRequisicao) {
      suspender("Ocorreu um erro no envio dos dados para o Fly Transparência: $conteudoRespostaEnvioExerc")
    }

    se(respostaFinaliza.sucesso() && resultadoRequisicao){
      dados = [situacao: 'ENVIADO'];
    }
  } senao {
    imprimir 'Os dados não foram enviados corretamente';
  }
  fonteLoteEnvio.atualiza(parametros: [idLoteEnvio: idLoteEnvioParam], conteudo: dados);

  imprimir '------- Enviando documentos de licitações e contratos -------';
  apiDocumentos.enviarDocumentosPdf(idLoteEnvioParam, configEnvio.chaveAcesso, configEnvio.configuracaoPadraoTransp.cnpjEnvio, configEnvio.configuracaoPadraoTransp.email, idEntidade, configEnvio.idScript, ehCargaInicialBoolean, usaSequencial);
