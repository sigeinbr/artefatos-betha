idLoteEnvioParam = parametros.idLoteEnvio.valor;
idEntidadeLote = parametros.idEntidadeLote.valor;

executaTransparenciaDados = importar('transparencia.dados');

//endereço do ambiente oficial
hostTransparencia="https://e-gov.betha.com.br/transparencia-importacao-rest/";

//endereço do ambiente de teste
//hostTransparencia="https://test.betha.com.br/transparencia-importacao-rest/";

respostaVerificacao = "";

loteEnvio = Dados.almoxarifado.v1.transparenciaLoteEnvio;

fonteConfiguracao = Dados.almoxarifado.v1.transparencia.cloud.configuracao;
filtroConfiguracao = "integracaoTranspType = 'TRANSP_FLY' and entidade.id = $contextoExecucao.idEntidade";
dadosConfiguracao = fonteConfiguracao.busca(criterio: filtroConfiguracao,campos: "chaveAcesso, cargaInicial, dtInicial, dtFinal, configuracaoPadraoTransp(cnpjEnvio, emailRetorno, entidade(id))");

if(dadosConfiguracao){
  percorrer (dadosConfiguracao) { itemConfiguracao ->
    idEntidade = itemConfiguracao.configuracaoPadraoTransp.entidade.id;

    se(idEntidade == contextoExecucao.idEntidade){
      chaveAcesso = itemConfiguracao.chaveAcesso;
      cargaInicial = itemConfiguracao.cargaInicial;
      dtInicial = itemConfiguracao.dtInicial;
      dtFinal = itemConfiguracao.dtFinal;
      cnpjEnvio = itemConfiguracao.configuracaoPadraoTransp.cnpjEnvio;
      emailRetorno = itemConfiguracao.configuracaoPadraoTransp.emailRetorno;
    } senao {
      suspender "Não existe configuração de envio dos dados ao Transparência Fly. Verificque em Configurando >> Parâmetros >> Portal da transparência"
    }

  }

  dadosLotes = loteEnvio.busca(criterio : "situacao = 'ENVIADO'", ordenacao = "dataHoraEnvio desc");

  //Consulta envios anteriores
  for(item in dadosLotes) {

    dataHoraEnvio = item.dataHoraEnvio.formatar('yyyy-MM-dd HH:mm:ss');

    respostaVerificacao = Http.servico(hostTransparencia + "verificarenviosanteriores")
            .criarFormularioMultipart()
            .parametro('chaveAcesso', chaveAcesso.removeEspacos)
            .parametro('cnpj', cnpjEnvio.removeEspacos)
            .parametro("grupoDesktop", 'estoque')
            .parametro('email', emailRetorno.removeEspacos)
            .parametro('dhUltimoEnvio', dataHoraEnvio)
            .POST();

  }

  nomeArquivo = '';
  dataInicial = Datas.dataHora(2019, 1, 1, 0, 0);
  ehCargaInicial = 'S';

  if (cargaInicial == true){
    ehCargaInicial = 'S';
    nomeArquivo = 'flytransparencia_carga_inicial_sim';
    dataInicial = dtInicial;
  } else {
    nomeArquivo = 'flytransparencia_carga_inicial_nao';
  }

  imprimir '------ Montando dados para o transparência ------'

  resultado = executaTransparenciaDados.geraArquivoTransparencia(nomeArquivo, ehCargaInicial, idLoteEnvioParam, dataInicial, idEntidadeLote);

  arquivoZip = Arquivo.novo(nomeArquivo+'.zip', 'zip')
  arquivoZip.adicionar(resultado);




  if (ehCargaInicial == 'S') {

    imprimir '------ Enviando dados em carga inicial ------'
    servico = Http.servico(hostTransparencia + "enviarArquivosPorPeriodo");
    respostaEnvio = servico.criarFormularioMultipart()
            .parametro('chaveAcesso', chaveAcesso.removeEspacos)
            .parametro('cnpj', cnpjEnvio.removeEspacos)
            .parametro('grupoDesktop', 'estoque')
            .parametro('dados', arquivoZip, Http.ARQUIVO)
            .parametro('cargaInicial', 'S')
            .parametro('arquivoInicial', 'S')
            .parametro('versaoImport', '1.4')
            .parametro('email', emailRetorno.removeEspacos)
            .parametro('dataInicial', dtInicial.formatar('dd/MM/yyyy'))
            .parametro('dataFinal', Datas.data(Datas.hoje().ano, Datas.hoje().mes, Datas.hoje().dia).formatar('dd/MM/yyyy'))
            .POST();
  } else {
    imprimir '------ Enviando dados em carga incremental ------'
    servico = Http.servico(hostTransparencia + "enviararquivos");
    respostaEnvio = servico.criarFormularioMultipart()
            .parametro('chaveAcesso', chaveAcesso.removeEspacos)
            .parametro('cnpj', cnpjEnvio.removeEspacos)
            .parametro('grupoDesktop', 'estoque')
            .parametro('dados', arquivoZip, Http.ARQUIVO)
            .parametro('cargaInicial', 'N')
            .parametro('arquivoInicial', 'S')
            .parametro('versaoImport', '1.4')
            .parametro('email', emailRetorno.removeEspacos)
            .POST();
  }

  if (respostaEnvio.conteudo() != 'sucesso') {
    if(respostaEnvio.conteudo() == 'Não é possível enviar uma carga de dados incremental sem que uma carga inicial tenha sido previamente enviada!'){
      imprimir '------ Enviando dados para primeira carga inicial ------'
      servico = Http.servico(hostTransparencia + "enviararquivos");
      respostaEnvio = servico.criarFormularioMultipart()
              .parametro('chaveAcesso', chaveAcesso.removeEspacos)
              .parametro('cnpj', cnpjEnvio.removeEspacos)
              .parametro('grupoDesktop', 'estoque')
              .parametro('dados', arquivoZip, Http.ARQUIVO)
              .parametro('cargaInicial', 'S')
              .parametro('arquivoInicial', 'S')
              .parametro('versaoImport', '1.4')
              .parametro('email', emailRetorno.removeEspacos)
              .POST();

      if(respostaEnvio.conteudo() != 'sucesso'){
        imprimir respostaEnvio.conteudo();
        suspender 'Problema ao enviar os dados ao Fly Transparência.';
      }

      servicoFinaliza = Http.servico(hostTransparencia + "finalizaenvio");
      respostaEnvioFinaliza = servicoFinaliza.criarFormularioMultipart()
              .parametro('chavesAcesso', chaveAcesso.removeEspacos)
              .parametro('grupoDesktop', 'estoque')
              .parametro('email', emailRetorno.removeEspacos)
              .POST();

      if (respostaEnvioFinaliza.conteudo() != 'sucesso') {
        imprimir respostaEnvioFinaliza.conteudo();
        suspender 'Problema ao finalizar o envio  dos dados ao Fly Transparência.';
      }

    }
  }

  imprimir '------- Finalizando envio ------- ';

  if (ehCargaInicial == 'S') {
    servicoFinaliza = Http.servico(hostTransparencia + "finalizaEnvioPorPeriodo");
    respostaEnvioFinaliza = servicoFinaliza.criarFormularioMultipart()
            .parametro('chaveAcesso', chaveAcesso.removeEspacos)
            .parametro('grupoDesktop', 'estoque')
            .parametro('email', emailRetorno.removeEspacos)
            .parametro('dataInicial', dtInicial.formatar('dd/MM/yyyy'))
            .parametro('dataFinal', dtFinal.formatar('dd/MM/yyyy'))
            .POST();
  } else {
    servicoFinaliza = Http.servico(hostTransparencia + "finalizaenvio");
    respostaEnvioFinaliza = servicoFinaliza.criarFormularioMultipart()
            .parametro('chavesAcesso', chaveAcesso.removeEspacos)
            .parametro('grupoDesktop', 'estoque')
            .parametro('email', emailRetorno.removeEspacos)
            .POST();
  }

  if (respostaEnvioFinaliza.conteudo() != 'sucesso') {
    imprimir respostaEnvioFinaliza.conteudo();
    suspender 'Problema ao finalizar o envio  dos dados ao Fly Transparência.';
  }
}
