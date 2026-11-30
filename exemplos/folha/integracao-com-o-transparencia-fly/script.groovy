Service = importar('servicetransparenciafly')
Commons = importar('commons_transparencia')
DadosCadastraisCommons = importar("dados_cadastrais_commons")

imprimir "Iniciando a integração dos dados com o Transparência Fly..."
// Configuração do arquivo

def fonteCfgTransparencia = Dados.folha.v2.configuracaoTransparencia
def fonteEntidade = Dados.pessoal.v2.entidade
def aliasFonteIntegracao = 'folha-integracao'

def competenciaIncialDados = null
def enviaTotalFolhaCargaInicial = false
def enviaMatriculasAtivasCargaInicial = false
def enviaQuadroSocialCargaInicial = false
def enviaDemaisDadosPessoalCargaInicial = false
def competenciaIncialMovimentos
def hoje = Datas.hoje()

imprimir "Buscando configuração para integração com o Transparência Fly"
camposCfg = "chave, emailRetorno, enviaDadosCadastrais, enviaCalculosFolha, competenciaIncialDados, competenciaIncialMovimentos, enviaTotalFolhaCargaInicial, enviaMatriculasAtivasCargaInicial, enviaQuadroSocialCargaInicial, enviaDemaisDadosPessoalCargaInicial, id"
fonteCfgTransparencia.busca(campos: camposCfg).each { it ->
  chaveAcesso = it.chave
  emailRetorno = it.emailRetorno

  enviaDadosCadastrais = it.enviaDadosCadastrais
  enviaCalculosFolha = it.enviaCalculosFolha

  //Competências para envio das views
  competenciaIncialDados = Commons.converterYearmonthParaLocalDate(it.competenciaIncialDados)
  competenciaIncialMovimentos = it.competenciaIncialMovimentos
  competenciaIncialMovimentosViews = Commons.converterYearmonthParaLocalDate(it.competenciaIncialMovimentos)

  //Carga incial tsp
  enviaTotalFolhaCargaInicial = it.enviaTotalFolhaCargaInicial
  enviaMatriculasAtivasCargaInicial = it.enviaMatriculasAtivasCargaInicial
  enviaQuadroSocialCargaInicial = it.enviaQuadroSocialCargaInicial

  //Carga incial txt
  enviaDemaisDadosPessoalCargaInicial = it.enviaDemaisDadosPessoalCargaInicial
}

imprimir "Buscando informações da entidade para o envio"
def entidade = fonteEntidade.buscaEntidade(campos: "cnpj", primeiro: true)

imprimir "Montando configuração para definições de envios dos arquivos"
PARAMS_SERVICE = [
    CNPJ              : entidade.cnpj,
    HOST_TRANSPARENCIA: "http://e-gov.betha.com.br/transparencia-importacao-rest/",   //Ambiente de produção
    //HOST_TRANSPARENCIA: "https://test.betha.com.br/transparencia-importacao-rest/",
    CHAVE_ACESSO      : chaveAcesso,
    EMAIL_RETORNO     : emailRetorno
]

PARAMS_ARQUIVO = [
    FONTE_INTEGRACAO                        : aliasFonteIntegracao,
    ENVIA_TOTAL_FOLHA_CARGA_INICIAL         : enviaTotalFolhaCargaInicial,
    ENVIA_MATRICULAS_ATIVAS_CARGA_INICIAL   : enviaMatriculasAtivasCargaInicial,
    ENVIA_QUADRO_SOCIAL_CARGA_INICIAL       : enviaQuadroSocialCargaInicial,
    ENVIA_DEMAIS_DADOS_PESSOAL_CARGA_INICIAL: enviaDemaisDadosPessoalCargaInicial
]

//imprimir "Montagem da configuração finalizada"
CONTROLE_ENVIO_INCREMENTAL = [:]

//Parâmetros do arquivo
enviaTotalFolha = paramToBoolean(parametros.enviaTotalFolha.selecionado)
enviaEncargoSocial = paramToBoolean(parametros.enviaTotalFolha.selecionado)
enviaMatriculasAtivas = paramToBoolean(parametros.enviaMatriculasAtivas.selecionado)
enviaQuadroSocial = paramToBoolean(parametros.enviaQuadroSocial.selecionado)
enviaDemaisDadosPessoal = paramToBoolean(parametros.enviaDemaisDadosPessoal.selecionado)

// Arquivos das views
if (enviaTotalFolha) {
  imprimir "Iniciando o envio da view de Total Folha de Pagamento"

  def VIEW_TOTAL_FOLHA = importar('total_folha_pagamento')
  def ServiceTotalFolhaPagamento = importar('service_total_folha')
  PARAMS_SERVICE << [IS_CARGA_INICIAL: enviaTotalFolhaCargaInicial]
  PARAMS_SERVICE << [IS_CARGA_INCREMENTAL: !enviaTotalFolhaCargaInicial]
  PARAMS_SERVICE << [COMPETENCIA_INICIAL_DADOS: competenciaIncialMovimentosViews]
  PARAMS_ARQUIVO << [entidadeDataBase: Service.entidadeDataBaseDoTransparencia(PARAMS_SERVICE.HOST_TRANSPARENCIA, PARAMS_SERVICE.CHAVE_ACESSO, PARAMS_SERVICE.CNPJ)]

  def dataEnvio = Commons.converterYearmonthParaLocalDate(hoje.formatar('yyyy-MM'))
  def dataFiltroSistema = competenciaIncialMovimentosViews

  while (dataFiltroSistema.compareTo(dataEnvio) <= 0) {
    if (!Service.getBloqueiaEnvio()) {
      PARAMS_ARQUIVO << [COMPETENCIA: Commons.ultimoDiaCompetenciaFormatoAnoMesDia(dataEnvio)]
      def listaTotalFolha = ServiceTotalFolhaPagamento.getViewTotalFolha(PARAMS_ARQUIVO, Commons.ultimoDiaCompetenciaFormatoAnoMesDia(dataEnvio))

      PARAMS_ARQUIVO << [listaTotalFolha: listaTotalFolha]

      def TOTAL_FOLHA = VIEW_TOTAL_FOLHA.create(PARAMS_ARQUIVO)

      Service.criarEEnviarModeloDadosTsp(TOTAL_FOLHA, PARAMS_SERVICE, dataEnvio)
    }

    dataEnvio = Datas.removeMeses(dataEnvio, 1)
  }
  Service.resetContador()
}


if (enviaEncargoSocial) {
  imprimir "Iniciando o envio da view de Encargos Sociais"

  def ServiceEncargoSocial = importar('service_encargo_social')
  def VIEW_ENCARGO_SOCIAL = importar('encargo_social')
  PARAMS_SERVICE << [IS_CARGA_INICIAL: enviaTotalFolhaCargaInicial]
  PARAMS_SERVICE << [IS_CARGA_INCREMENTAL: !enviaTotalFolhaCargaInicial]
  PARAMS_SERVICE << [COMPETENCIA_INICIAL_DADOS: competenciaIncialMovimentosViews]
  PARAMS_ARQUIVO << [entidadeDataBase: Service.entidadeDataBaseDoTransparencia(PARAMS_SERVICE.HOST_TRANSPARENCIA, PARAMS_SERVICE.CHAVE_ACESSO, PARAMS_SERVICE.CNPJ)]

  def dataFiltroSistemaEncargoSocial = competenciaIncialMovimentosViews
  def dataEnvioEncargoSocial = Commons.converterYearmonthParaLocalDate(hoje.formatar('yyyy-MM'))

  //View de Encargo Sociais é enviada junto com a view de Total Folha de Pagamento
  imprimir "Enviando a montagem dos arquivos de Encargos Sociais"
  while (dataFiltroSistemaEncargoSocial.compareTo(dataEnvioEncargoSocial) <= 0) {
    if (!Service.getBloqueiaEnvio()) {
      PARAMS_ARQUIVO << [COMPETENCIA: Commons.ultimoDiaCompetenciaFormatoAnoMesDia(dataEnvioEncargoSocial)]
      def listEncargoSocial = ServiceEncargoSocial.getViewEncargoSocial(PARAMS_ARQUIVO, Commons.ultimoDiaCompetenciaFormatoAnoMesDia(dataEnvioEncargoSocial))

      PARAMS_ARQUIVO << [listEncargoSocial: listEncargoSocial]

      def ENCARGO_SOCIAL = VIEW_ENCARGO_SOCIAL.create(PARAMS_ARQUIVO)

      Service.criarEEnviarModeloDadosTsp(ENCARGO_SOCIAL, PARAMS_SERVICE, dataEnvioEncargoSocial)
    }
    dataEnvioEncargoSocial = Datas.removeMeses(dataEnvioEncargoSocial, 1)
  }

  Service.resetContador()
}


if (enviaMatriculasAtivas) {
  imprimir "Iniciando o envio da view de Matrículas Ativas"

  def VIEW_SERVIDORES = importar('servidores_tsp')
  def ServiceServidor = importar('service_servidor')
  
  imprimir "Pesquisando os histórico de matrícula"
  dadosHistoricoCargoMatricula = Dados['folha-integracao'].v1.historicoCargoMatricula.buscarTodos(valorPadrao: falso).collect {it}.groupBy {it -> it.idOrigemMatricula != null ? it.idOrigemMatricula : it.id}
  imprimir "Finalizado a pesquisa o dos histórico"
  PARAMS_ARQUIVO << [DADOS_HISTORICO_MATRICULA: dadosHistoricoCargoMatricula]

  if (!enviaMatriculasAtivasCargaInicial) {
    ServiceServidor.getCompetenciaIncremental(PARAMS_ARQUIVO.FONTE_INTEGRACAO).each { incremental ->
      def competenciaYM = incremental.competencia
      def hojeCargaInicial = Commons.converterYearmonthParaLocalDate(competenciaYM.toString())
      def competenciaInicialDadosIncremental = Commons.converterYearmonthParaLocalDate(competenciaYM.toString())
      enviaViewServidores(VIEW_SERVIDORES, ServiceServidor, enviaMatriculasAtivasCargaInicial, competenciaInicialDadosIncremental, hojeCargaInicial, incremental.servidores)
    }
  } else {
    enviaViewServidores(VIEW_SERVIDORES, ServiceServidor, enviaMatriculasAtivasCargaInicial, competenciaIncialMovimentosViews, hoje, null)
  }
}

def enviaViewServidores(VIEW_SERVIDORES, ServiceServidor, enviaMatriculasAtivasCargaInicial, competenciaIncialMovimentosViews, hoje, listaServidores) {
  PARAMS_ARQUIVO << [ENTIDADE_DATABASE: Service.entidadeDataBaseDoTransparencia(PARAMS_SERVICE.HOST_TRANSPARENCIA, PARAMS_SERVICE.CHAVE_ACESSO, PARAMS_SERVICE.CNPJ)]
  PARAMS_SERVICE << [IS_CARGA_INICIAL: enviaMatriculasAtivasCargaInicial]
  PARAMS_SERVICE << [IS_CARGA_INCREMENTAL: !enviaMatriculasAtivasCargaInicial]
  PARAMS_SERVICE << [COMPETENCIA_INICIAL_DADOS: competenciaIncialMovimentosViews]

  def dataEnvio = Commons.converterYearmonthParaLocalDate(hoje.formatar('yyyy-MM'))
  def ultimoDiaCompetenciaEnvio = Commons.ultimoDiaCompetenciaFormatoAnoMesDia(dataEnvio)
  inicio = Datas.hoje()

  listaServidores = listaServidores == null ? ServiceServidor.getViewServidor(PARAMS_ARQUIVO, ultimoDiaCompetenciaEnvio) : listaServidores

  imprimir "Levou ${Datas.diferencaSegundos(inicio, Datas.hoje())} segundos para buscar os servidores. Foram encontrados ${listaServidores.size()} registros."

  def dataPrimeiroAfastamentoEntidade = ServiceServidor.buscarPrimeiroDataAfastamentoEntidade(PARAMS_ARQUIVO)
  def dataPrimeiroCompetenciaFolhaEntidade = ServiceServidor.buscarPrimeiraCompetenciaFolhaEntidade(PARAMS_ARQUIVO)

  if (dataPrimeiroAfastamentoEntidade) {
    PARAMS_ARQUIVO << [dataPrimeiroAfastamentoEntidade: dataPrimeiroAfastamentoEntidade]
  }

  if (dataPrimeiroCompetenciaFolhaEntidade) {
    PARAMS_ARQUIVO << [dataPrimeiroCompetenciaFolhaEntidade: dataPrimeiroCompetenciaFolhaEntidade]
  }

  while (competenciaIncialMovimentosViews.compareTo(dataEnvio) <= 0) {
    if (!Service.getBloqueiaEnvio()) {
      inicio = Datas.hoje()
      PARAMS_ARQUIVO << [COMPETENCIA: ultimoDiaCompetenciaEnvio]
      def ultimoDiaCompetenciaEnvioHoraMinuto = Datas.dataHora(ultimoDiaCompetenciaEnvio.ano, ultimoDiaCompetenciaEnvio.mes, ultimoDiaCompetenciaEnvio.dia, 23, 59)

      def listaServidoresCompetencia = listaServidores

      if (!PARAMS_SERVICE.IS_CARGA_INCREMENTAL) {
        listaServidores = ServiceServidor.filtraMaisRecenteCompetencia(listaServidores, ultimoDiaCompetenciaEnvioHoraMinuto)
        def servidoresAgrupado = ServiceServidor.agruparServidores(listaServidores)
        listaServidoresCompetencia = ServiceServidor.separarRegistroMaisRescente(servidoresAgrupado)
        listaServidoresCompetencia = ServiceServidor.filtraSomenteServidorAtivos(listaServidoresCompetencia, ultimoDiaCompetenciaEnvioHoraMinuto)
      }

      PARAMS_ARQUIVO << [LISTA_SERVIDORES: listaServidoresCompetencia]
      PARAMS_ARQUIVO << [COMPETENCIA: dataEnvio]

      def SERVIDOR_TSP = VIEW_SERVIDORES.create(PARAMS_ARQUIVO)
      Service.criarEEnviarModeloDadosTsp(SERVIDOR_TSP, PARAMS_SERVICE, dataEnvio)
      imprimir "Levou ${Datas.diferencaSegundos(inicio, Datas.hoje())} segundos para montar a e enviar a view da competencia ${dataEnvio.formatar('MM-yyyy')} com ${listaServidoresCompetencia.size()} registros."
    }

    dataEnvio = Datas.removeMeses(dataEnvio, 1)
    ultimoDiaCompetenciaEnvio = Commons.ultimoDiaCompetenciaFormatoAnoMesDia(dataEnvio)
  }

  Service.resetContador()
}


if (enviaQuadroSocial) {
  imprimir "Iniciando o envio da view de Quadro Pessoal"
  def VIEW_QUADRO_PESSOAL = importar('quadro_pessoal')
  def ServiceQuadroPessoal = importar('service_quadro_pessoal')
  def dataEnvio = Commons.converterYearmonthParaLocalDate(hoje.formatar('yyyy-MM'))

  PARAMS_SERVICE << [IS_CARGA_INICIAL: enviaQuadroSocialCargaInicial]
  PARAMS_SERVICE << [IS_CARGA_INCREMENTAL: !enviaQuadroSocialCargaInicial]
  PARAMS_SERVICE << [COMPETENCIA_INICIAL_DADOS: competenciaIncialMovimentosViews]
  PARAMS_ARQUIVO << [entidadeDataBase: Service.entidadeDataBaseDoTransparencia(PARAMS_SERVICE.HOST_TRANSPARENCIA, PARAMS_SERVICE.CHAVE_ACESSO, PARAMS_SERVICE.CNPJ)]

  def listaQuadroPessoal = ServiceQuadroPessoal.getViewQuadroPessoal(PARAMS_ARQUIVO, Commons.ultimoDiaCompetenciaFormatoAnoMesDia(dataEnvio))
  def listaCargo = ServiceQuadroPessoal.getCargos(PARAMS_ARQUIVO, Commons.ultimoDiaCompetenciaFormatoAnoMesDia(dataEnvio))
  def tipoCargoList = ServiceQuadroPessoal.getTipoCargo(PARAMS_ARQUIVO)
  imprimir "Encontrado ${listaCargo.size()} cargos na entidade, entre históricos e principais"

  PARAMS_ARQUIVO << [listaCargo: listaCargo]
  PARAMS_ARQUIVO << [tipoCargoList: tipoCargoList]

  imprimir "Enviando a montagem dos arquivos de Quadro Pessoal"
  while (competenciaIncialMovimentosViews.compareTo(dataEnvio) <= 0) {
    PARAMS_ARQUIVO << [COMPETENCIA: Commons.ultimoDiaCompetenciaFormatoAnoMesDia(dataEnvio)]
    imprimir "Competencia sendo enviada: " + PARAMS_ARQUIVO.COMPETENCIA.formatar("dd/MM/yyyy")

    def listCompetenciaEnvio = ServiceQuadroPessoal.getListCompetenciaEnvio(listaQuadroPessoal, PARAMS_ARQUIVO)
    def listQuadroPessoalAux = ServiceQuadroPessoal.getFirstCompetenciaGroup(listCompetenciaEnvio)
    def listCompetenciaEnvioDemissao = ServiceQuadroPessoal.getListCompetenciaEnvioSemDemissao(listQuadroPessoalAux, PARAMS_ARQUIVO)

    def listCompetenciaEnvioCargo = ServiceQuadroPessoal.getListCompetenciaEnvioCargo(listaCargo, PARAMS_ARQUIVO)
    def listCargoAux = ServiceQuadroPessoal.getFirstCompetenciaGroupCargo(listCompetenciaEnvioCargo)
    def listCargoNaoContidoQuadroPessoal = ServiceQuadroPessoal.getListCargoNaoContidoQuadroPessoal(listCargoAux, listCompetenciaEnvioDemissao)

    def cargosFinal = ServiceQuadroPessoal.filtroExtinto(listCargoNaoContidoQuadroPessoal, listaCargo, PARAMS_ARQUIVO)


    PARAMS_ARQUIVO << [listaQuadroPessoal: listCompetenciaEnvioDemissao]
    PARAMS_ARQUIVO << [listaCargo: cargosFinal]

    def QUADRO_PESSOAL = VIEW_QUADRO_PESSOAL.create(PARAMS_ARQUIVO)
    Service.criarEEnviarModeloDadosTsp(QUADRO_PESSOAL, PARAMS_SERVICE, dataEnvio)
    dataEnvio = Datas.removeMeses(dataEnvio, 1)
  }
  imprimir "Envio da view de Quadro de Pessoal finalizado"
  Service.resetContador()
}

if (enviaDemaisDadosPessoal) {
  imprimir "Iniciando o envio de dados cadastrais"

  PARAMS_SERVICE << [IS_CARGA_INICIAL: enviaDemaisDadosPessoalCargaInicial]
  PARAMS_SERVICE << [IS_CARGA_INCREMENTAL: !enviaDemaisDadosPessoalCargaInicial]
  def DadosCadastraisService = importar("dados_cadastrais_service")

  // Se for uma carga inicial, não deve buscar da fonte os dados do tipo de operação EXCLUIR
  if (enviaDemaisDadosPessoalCargaInicial) {
    PARAMS_ARQUIVO << [FILTRO: 'operacao not in ("REMOVER")']
  }

  imprimir "Preparando os arquivos para o envio"

  def listEventIdGeve = []
  def dataInicio = Datas.hoje()
  def grupoFolha = null;
  if (enviaDadosCadastrais) {
    imprimir "Configuração dos filtros para preparação dos arquivos"

    competenciaIncialDados = competenciaIncialDados.formatar("yyyy-MM-dd") + "T00:00:00"
    PARAMS_ARQUIVO << [FILTRO_COMPETENCIA_MOVIMENTOS: 'competencia >= ' + competenciaIncialMovimentos + '-01']
    PARAMS_ARQUIVO << [FILTRO_COMPETENCIA_INICIAL_DADOS: "vigencia >= '${competenciaIncialDados}'"]

    imprimir "Iniciando preparação dos arquivos cadastrais..."
    arquivoZipDiv = importar('div').create(PARAMS_ARQUIVO, 1, PARAMS_SERVICE, true)
    arquivoZipDadoSent = importar('dadosent').create(PARAMS_ARQUIVO, 2, PARAMS_SERVICE)
    arquivoZipPes = importar('pes').create(PARAMS_ARQUIVO, 3, PARAMS_SERVICE)

    def dadosFolhas = getFolhas(PARAMS_ARQUIVO);

    arquivoProc = importar('proc').create(PARAMS_ARQUIVO, 4, PARAMS_SERVICE, dadosFolhas)
    grupoFolha = dadosFolhas.groupBy { it -> it.competencia.formatar("yyyy-MM") }

    arquivoGeve = importar('geve').create(PARAMS_ARQUIVO, 5, PARAMS_SERVICE)
    listEventIdGeve = arquivoGeve.listEventId

    arquivoZipDadoFunHist = importar('dadofunhist').create(PARAMS_ARQUIVO, 6, PARAMS_SERVICE)
    arquivoZipDadoFunger = importar('dadofunger').create(PARAMS_ARQUIVO, 7, PARAMS_SERVICE)

  }

  if (enviaCalculosFolha) {
    PARAMS_ARQUIVO << [FILTRO_COMPETENCIA_MOVIMENTOS: 'competencia >= ' + competenciaIncialMovimentos + '-01']

    arquivoDcal = importar('dcal').create(PARAMS_ARQUIVO, grupoFolha, 8, PARAMS_SERVICE)

    arquivoZipMov = importar('mov').create(PARAMS_ARQUIVO, listEventIdGeve, grupoFolha, arquivoDcal.sequenciaArquivo, PARAMS_SERVICE)
    listEventIdGeve = null
  }

  imprimir "Finalizando envio dos TXT's"
  DadosCadastraisService.finalizarEnvioTxt(PARAMS_SERVICE)
  imprimir "Envio dos TXT's finalizado. Processo executado em ${Datas.diferencaSegundos(dataInicio, Datas.hoje())} segundos."
}

def getFolhas(params) {
  def FONTE = DadosCadastraisCommons.fonteArquivoTxt(params);  
  return FONTE["folha"].findAll { e -> e.isFolhaPagamento && e.situacao == 'FECHADA'}.collect { item ->
    return [
        id                  : item.id,
        entidade            : item.entidade,
        tipoProcessamento   : item.tipoProcessamento,
        subTipoProcessamento: item.subTipoProcessamento,
        matricula           : item.matricula,
        dataPagamento       : item.dataPagamento,
        dataFechamentoFolha : item.dataFechamentoFolha,
        operacao            : item.operacao,
        sequencial          : item.sequencial,
        listaEventos        : item.listaEventos,
        competencia         : item.competencia
    ]
  }
}

def paramToBoolean(value) {
  if (value == null) return false
  return value.valor.toBoolean()
}