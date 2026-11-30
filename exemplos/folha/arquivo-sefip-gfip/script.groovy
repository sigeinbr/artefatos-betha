// Importações de componentes de dependência

imprimir "Buscando componentes da SEFIP"
commonsSefip = importar('commons_sefip')
Service = importar('sefip_service')
ArquivoZeroEscrita = importar('sefip_arquivo_zero_escrita')
ArquivoDezEscrita = importar('sefip_arquivo_dez_escrita')
ArquivoTrintaService = importar('sefip_arquivo_trinta_service')
ArquivoTrintaEscrita = importar('sefip_arquivo_trinta_escrita') 
ArquivoTrintaDoisEscrita = importar('sefip_arquivo_trinta_dois_escrita')
ArquivoTrintaDoisService = importar('sefip_arquivo_trinta_dois_service')
ArquivoNoventaEscrita = importar('sefip_arquivo_noventa_escrita')

// Recebendo parâmetros
imprimir "Peparando parâmetros e informações gerais para a geração"
idGfip = parametros.id.valor
competencia = parametros.competencia.valor
tipoProcessamento = parametros.tipoProcessamento.valor
subTipoProcessamento = parametros.subTipoProcessamento.valor
tipoRecolhimento = parametros.tipoRecolhimento.valor
modalidade = parametros.modalidade.valor
matriculaInicial = parametros.matriculaInicial.valor
matriculaFinal = parametros.matriculaFinal.valor
matriculas = parametros.matriculas.valor
selecaoAvancada = parametros.selecaoAvancada.valor
buscarInss13OutrasCompetencias = parametros.buscarInss13OutrasCompetencias.valor
gerarMatriculasRecolhidas = parametros.gerarMatriculasRecolhidas.valor
acordo = parametros.acordo.valor
numeroProcesso = parametros.numeroProcesso.valor
nomeResponsavel = parametros.nomeResponsavel?.valor ?: ""
nomeContato = parametros.nomeContato.valor != null || parametros.nomeContato.valor != "" ? parametros.nomeContato.valor.toString() : ""
logradouro = parametros.logradouro?.valor ?: ""
bairro = parametros.bairro?.valor ?: ""
municipio = parametros.municipio?.valor ?: ""
cep = parametros.cep?.valor ?: ""
telefone = parametros.telefone?.valor ?: ""
tipoInscricao = parametros.tipoInscricao?.valor ? parametros.tipoInscricao?.valor.toString() : ""
numeroInscricaoResponsavel = parametros.inscricao?.valor ?: ""
email = parametros.email?.valor ?: ""
indicadorRecolhimentoFgts = parametros.indicadorRecolhimentoFgts ? parametros.indicadorRecolhimentoFgts.toString() : ""
dataRecolhimentoFgts = parametros.dataRecolhimentoFgts?.valor ?: ""
buscarMatriculas = parametros.buscarMatriculas.valor
lote = parametros.lote.valor
indicadorRecolhimentoPrevidencia = parametros.indicadorRecolhimentoPrevidencia.valor
dataRecolhimentoPrevidencia = parametros.dataRecolhimentoPrevidencia?.valor ?: ""
valor = parametros.valor.valor
dataInicioRetrabalho = parametros.dataInicioRetrabalho?.valor ?: ""
dataFinalRetrabalho = parametros.dataFinalRetrabalho?.valor ?: ""
ufEstado = parametros.ufEstado?.valor ?: ""

// Fontes do arquivo. OBS: Adicionar novas fontes dentro do arquivo CommonsSefip
fonteGfipMatricula = commonsSefip.getFonteDados('fonteGfipMatricula')

// Variáveis com valor fixo
tipoRemessa = "1"
tipoInscricaoFornecedorFolhaPagamento = "1"
inscricaoFornecedorFolhaPagamento = "00456865000167"
tipoInscricaoEmpresa = "1"
indicadorAlteracaoEndereco = "N"
codigoCentralizacao = "0"
simples = "1"
indicativoRecolhimentoFgts = "N"

// Variáveis com valores gerados
isCompetencia13 = commonsSefip.getTipoProcessamento(tipoProcessamento).isDecimoTerceiro
modalidadeSelecionada = commonsSefip.getModalidade(modalidade)
competenciaUtil = commonsSefip.primeiroUltimoDiaCompetencia(competencia)
processamentoSefip = commonsSefip.processamento(tipoProcessamento, subTipoProcessamento)
indicadorAlteracaoCnae = processamentoSefip.isDecimoTerceiroIntegral ? "N" : "P"

imprimir "processamentoSefip: " + processamentoSefip
imprimir "modalidadeSelecionada: " + modalidadeSelecionada

entidade = Service.getEntidade()

// Iniciando o arquivo
arquivo = Arquivo.novo('SEFIP.RE', 'txt', [encoding: 'iso-8859-1'])

// Montando os critérios para geração das informações
criterioFonteInssFgts = Criterio.onde('competencia').igual(competenciaUtil.yearMonth).e("folhaPagamento").ehVerdadeiro()
if (matriculas != "[]") {
  def listMatriculaIds = []
  matriculas.take(matriculas.size() - 1).drop(1).split(", ").each { item ->
    listMatriculaIds << item.toInteger()
  }
  criterioFonteInssFgts.e('matricula.id').contidoEm(listMatriculaIds)
}

if (matriculaInicial != "null" && matriculaFinal != "null" && matriculaInicial != null && matriculaFinal != null) {
  criterioFonteInssFgts.e('matricula.id').maiorOuIgualQue(matriculaInicial.toInteger())
  .e('matricula.id').menorOuIgualQue(matriculaFinal.toInteger())
}

imprimir "Buscando folhas com os seguintes critérios: " + criterioFonteInssFgts

criterioSelecaoAvancadaFolha = ""
if (selecaoAvancada != "null" && selecaoAvancada != null) {
  criterioSelecaoAvancadaFolha = Criterio.onde('id').igual(selecaoAvancada.toLong())
}

// Criando estrutura para armazenamento das folhas
folhas = []
def encargosInssFgts = Service.getEncargosInssFgts(criterioFonteInssFgts, criterioSelecaoAvancadaFolha, isCompetencia13, modalidadeSelecionada, processamentoSefip)
List allFolCompetencia = encargosInssFgts.folhas
imprimir "Quantidade de folhas encontradas na competência: " + allFolCompetencia.size()
List matriculasSefip = encargosInssFgts.matriculas
imprimir "Quantidade de matrículas entradas na competência: ${matriculasSefip.size()}"

def IsencaoInssPatronalAfastamento = commonsSefip.getIsencaoInssPatronalAfastamento()
List matriculaValidadasDataContrato = []
List matriculaValidadasDataOpcao = []
for (matricula in matriculasSefip) {
  
  imprimir "################################################################################################################################"
  def ocorrenciaSefipFuncionario = matricula?.funcionario?.ocorrenciaSefip ?: ''
  def funcionarioOptanteFgts = matricula?.funcionario?.optanteFgts ?: false
  def matriculaSexo = matricula.pessoa.sexo
  def isDuploVinculo = allFolCompetencia.findAll { it -> (it.matricula.pessoa.cpf == matricula.pessoa.cpf && it.matricula.id != matricula.id) }.size() > 0
  def isConselheiroTutelar = matricula.conselheiroTutelar != null && matricula.conselheiroTutelar != [:]
  
  List folhasSelecionarCriterio = commonsSefip.getSelecaoFolhasFolhasSegundoParametros(tipoProcessamento, subTipoProcessamento, isConselheiroTutelar)
  List folhasMatriculas = allFolCompetencia.findAll { obj -> obj.matricula.id == matricula.id }
  List folhasMatriculasSelecionada = Service.selecaoFolha(folhasMatriculas, folhasSelecionarCriterio)
  
  def afastamentosDaMatricula = Service.getAfatamentoMatricula(competenciaUtil.primeiroDia, matricula.id)
  
  if (folhasMatriculasSelecionada.isEmpty()) {
    addFolha13SalarioProcesso(folhasMatriculas, folhasMatriculasSelecionada)
    if (folhasMatriculasSelecionada.isEmpty()) {
      continue
    }
  }
  
  def gerarComAfastamento = Service.gerarComAfastasmento(folhasMatriculasSelecionada, afastamentosDaMatricula, competenciaUtil, tipoProcessamento)
  imprimir "Afastamento: " + gerarComAfastamento
  if (gerarComAfastamento == "MES_NAO_TRABALHADO") {
    continue
  }
  
  def isPrevidenciaFederal = false
  if (matricula.tipo == 'AUTONOMO') {
    isPrevidenciaFederal = true
  } else {
    isPrevidenciaFederal = matricula.funcionario?.previdenciaFederal || matricula.conselheiroTutelar?.previdenciaFederal
  }
  def isFuncionarioOuAutonomo = matricula.tipo == 'FUNCIONARIO' || matricula.tipo == 'AUTONOMO'
  def deveGerarGfip = isPrevidenciaFederal && isFuncionarioOuAutonomo
  
  if (!deveGerarGfip) {
    continue
  }
  
  def ultimoHistoricoMatricula = Service.getMatriculaHistorica(matricula.id, competenciaUtil.ultimoDiaFormatado)
  
  def matriculaHistoricoOptante = false
  def matriculaServicoAutonomoCBO = [:]
  def matriculaHistoricoFuncionarioCBO = [:]
  def matriculaHistoricoEstagiarioCBO = [:]
  def matriculaHistoricoConselheiroCBO = [:]
  
  if (ultimoHistoricoMatricula?.autonomo) {
    contadorAutonomo = 0
    def servico = Service.servicoAutonomo(ultimoHistoricoMatricula.id, ultimoHistoricoMatricula.origem.id, competenciaUtil.primeiroDiaFormatado, competenciaUtil.ultimoDiaFormatado)
    if (servico) {
      matriculaServicoAutonomoCBO = servico.cbo
    }
  }
  
  if (ultimoHistoricoMatricula?.funcionario) {
    matriculaHistoricoOptante = ultimoHistoricoMatricula.funcionario.optanteFgts
    matriculaHistoricoFuncionarioCBO = ultimoHistoricoMatricula.funcionario.cargo.cbo
  }
  
  if (ultimoHistoricoMatricula?.estagiario) {
    matriculaHistoricoEstagiarioCBO = ultimoHistoricoMatricula.estagiario.cargo.cbo
  }
  
  if (ultimoHistoricoMatricula?.conselheiroTutelar) {
    matriculaHistoricoConselheiroCBO = ultimoHistoricoMatricula.conselheiroTutelar.cargo.cbo
  }
  
  if (!isCompetencia13) {
    if (modalidadeSelecionada == '1' && matriculaHistoricoOptante) {
      imprimir "A matrícula não será gerada no arquivo pois é optante do FGTS e a modalidade selecionada é '1'."
      imprimir "Para processamentos diferentes de 13º salário, havendo ao menos uma matrícula optante, todas devem ser geradas na modalidade 'Branco'. Caso não hajam matrículas optantes, todas devem ser geradas na modalidade '1'."
      continue
    }
  }
  
  //Separando os dados por tipo de matrícula
  def categoriaTrabalhador = ""
  def cbo = ""
  def codigoESocial = ""
  
  if (matricula.funcionario) {
    categoriaTrabalhador = commonsSefip.getVinculoEmpregaticioSefip(matricula.funcionario.vinculoEmpregaticio.sefip)
    cbo = matriculaHistoricoFuncionarioCBO.codigoClassificacao
  }
  
  if (matricula.estagiario) {
    cbo = matriculaHistoricoEstagiarioCBO.codigoClassificacao
  }
  
  if (isConselheiroTutelar) {
    if (isCompetencia13) {
      imprimir "A matrícula não será gerada no arquivo. Conselheiros tutelares não são gerados no processamento de 13º salário."
      continue
    } else {
      categoriaTrabalhador = "13"
      cbo = matriculaHistoricoConselheiroCBO.codigoClassificacao
    }
  }
  
  if (matricula.autonomo) {
    cbo = matriculaServicoAutonomoCBO ? matriculaServicoAutonomoCBO.codigoClassificacao : ""   
    /**
*
* LEGENDA DAS CATEGORIAS ESOCIAL PARA O AUTÔNOMO:
* Contribuinte individual Associado Cooperativa = 701 e 771
* Contribuinte individual MEI = 741
* Contribuinte individual = 711 e 712
*
**/
    codigoESocial = matricula.autonomo.categoriaTrabalhador.codigoESocial
    if (["701", "771", "741"].contains(codigoESocial)) {
      categoriaTrabalhador = "13"
    } else if (["711", "712"].contains(codigoESocial)) {
      categoriaTrabalhador = "15"
    }
  }
  
  
  def VALORES_SOMAS_BASES = [
    baseFgts13                       : 0.00,
    baseInss13                       : 0.00,
    baseReal                         : 0.00,
    ocorrencia                       : '',
    valorInss                        : 0.00,
    remuneracaoBaseCalculoPrevidencia: 0.00,
    baseOutrasEmpresas               : 0.00,
  ]
  
  def afastamentoAntecedeAuxilioDoencaAcidentePrevidencia = ArquivoTrintaService.afastamentoAntecedeAuxilioDoencaAcidentePrevidencia(tipoProcessamento, afastamentosDaMatricula, IsencaoInssPatronalAfastamento, categoriaTrabalhador, competenciaUtil)
  def isAfastamentoPermitido = (gerarComAfastamento == "COM_AFASTAMENTO_PERMITIDO") || afastamentoAntecedeAuxilioDoencaAcidentePrevidencia
  
  imprimir "Iniciando a soma das bases"
  ArquivoTrintaService.processamentoMensalIntegral(VALORES_SOMAS_BASES, tipoProcessamento, subTipoProcessamento, folhasMatriculas, isAfastamentoPermitido, folhasSelecionarCriterio, matricula.conselheiroTutelar)
  ArquivoTrintaService.processamentoMensalComplementar(VALORES_SOMAS_BASES, tipoProcessamento, subTipoProcessamento, folhasMatriculas, isAfastamentoPermitido, folhasSelecionarCriterio, matricula.conselheiroTutelar)
  ArquivoTrintaService.processamentoDecimoTerceiroIntegral(VALORES_SOMAS_BASES, tipoProcessamento, subTipoProcessamento, folhasMatriculasSelecionada, isAfastamentoPermitido)
  imprimir "Finalizado a soma das bases"
  
  imprimir "*****************************************************************************"
  imprimir "Código - Nome da matrícula..................: " + getDescricaoMatricula(matricula)
  imprimir "Possui outros vínculos?.....................: " + (isDuploVinculo ? "Sim" : "Não")
  imprimir "Optante de FGTS?............................: " + (funcionarioOptanteFgts ? "Sim" : "Não")
  if (matricula.funcionario && !isConselheiroTutelar) {
    imprimir "Classificação da ocorrência SEFIP...........: " + ocorrenciaSefipFuncionario
  }
  if (matricula.autonomo) {
    imprimir "Código eSocial do autônomo..................: " + codigoESocial
  }
  imprimir "ocorrencia..................................: " + VALORES_SOMAS_BASES['ocorrencia']
  imprimir "baseReal....................................: " + VALORES_SOMAS_BASES['baseReal']
  imprimir "baseFgts13..................................: " + VALORES_SOMAS_BASES['baseFgts13']
  imprimir "baseInss13..................................: " + VALORES_SOMAS_BASES['baseInss13']
  imprimir "valorInss...................................: " + VALORES_SOMAS_BASES['valorInss']
  imprimir "remuneracaoBaseCalculoPrevidencia...........: " + VALORES_SOMAS_BASES['remuneracaoBaseCalculoPrevidencia']
  imprimir "baseOutrasEmpresas..........................: " + VALORES_SOMAS_BASES['baseOutrasEmpresas']
  if (matricula.conselheiroTutelar) {
    imprimir "Para conselheiros tutelares (categoriaTrabalhador: '13-Conselheiro tutelar'), quando houver valor de INSS 13º salário (baseInss13), o mesmo será gerado junto aos valores mensais (baseReal)"
  }
  
  imprimir "*****************************************************************************"
  
  def matriculaValidaDataInicioTrabalho = Service.getValidarDataInicioContratoDuploVinculo(matriculaValidadasDataContrato, matricula, processamentoSefip, modalidadeSelecionada)
  def matriculaValidaOpcao = Service.getValidarDataOpcaoDuploVinculo(matriculaValidadasDataOpcao, matricula)
  folhas << [
    matricula                                          : matricula,
    isConsolheiroTutelar                               : ultimoHistoricoMatricula.isConselheiroTutelar,
    tipoProcessamento                                  : tipoProcessamento,
    subTipoProcessamento                               : subTipoProcessamento,
    tipoInscricaoEmpresa                               : tipoInscricaoEmpresa,
    entidade                                           : entidade,
    tipoInscricaoTomadorObra                           : commonsSefip.getTipoRecolhimento(tipoRecolhimento) == "155" ? tipoInscricaoEmpresa : "",
    inscricaoTomadorObra                               : commonsSefip.getTipoRecolhimento(tipoRecolhimento) == "155" ? entidade.cnpj : "",
    categoriaTrabalhador                               : categoriaTrabalhador,
    cbo                                                : cbo,
    isCompetencia13                                    : isCompetencia13,
    ocorrencia                                         : VALORES_SOMAS_BASES['ocorrencia'],
    baseReal                                           : VALORES_SOMAS_BASES['baseReal'],
    baseFgts13                                         : VALORES_SOMAS_BASES['baseFgts13'],
    baseInss13                                         : VALORES_SOMAS_BASES['baseInss13'],
    valorInss                                          : VALORES_SOMAS_BASES['valorInss'],
    remuneracaoBaseCalculoPrevidencia                  : VALORES_SOMAS_BASES['remuneracaoBaseCalculoPrevidencia'],
    baseOutrasEmpresas                                 : VALORES_SOMAS_BASES['baseOutrasEmpresas'],
    ocorrenciaSefipFuncionario                         : ocorrenciaSefipFuncionario,
    codigoESocial                                      : codigoESocial,
    isDuploVinculo                                     : isDuploVinculo,
    dataInicioContratoMatricula                        : categoriaTrabalhador != '13' ? matriculaValidaDataInicioTrabalho.dataInicioContrato : Datas.data(1900,01,01),
    dataOpcaoMatricula                                 : matriculaValidaOpcao.funcionario.dataOpcao,
    folhasMatriculas                                   : folhasMatriculasSelecionada,
    isencaoInssPatronalAfastamento                     : IsencaoInssPatronalAfastamento,
    afastamentosMatricula                              : afastamentosDaMatricula,
    afastamentoAntecedeAuxilioDoencaAcidentePrevidencia: afastamentoAntecedeAuxilioDoencaAcidentePrevidencia,
  ]
  
}

imprimir "folhas: " + folhas

// ================================================================= 00 – Informações do responsável =================================================================
imprimir "Iniciando a escrita do registro '00 – Informações do responsável'"
def dadosArquivoZero = [
  tipoRemessa                          : tipoRemessa,
  tipoInscricao                        : tipoInscricao,
  numeroInscricaoResponsavel           : numeroInscricaoResponsavel,
  nomeResponsavel                      : nomeResponsavel,
  nomeContato                          : nomeContato,
  logradouro                           : logradouro,
  bairro                               : bairro,
  cep                                  : cep,
  municipio                            : municipio,
  ufEstado                             : ufEstado,
  telefone                             : telefone,
  email                                : email,
  isCompetencia13                      : isCompetencia13,
  competenciaUtil                      : competenciaUtil,
  tipoRecolhimento                     : tipoRecolhimento,
  indicadorRecolhimentoFgts            : indicadorRecolhimentoFgts,
  modalidade                           : modalidade,
  tipoProcessamento                    : tipoProcessamento,
  subTipoProcessamento                 : subTipoProcessamento,
  dataRecolhimentoFgts                 : dataRecolhimentoFgts,
  indicadorRecolhimentoPrevidencia     : indicadorRecolhimentoPrevidencia,
  dataRecolhimentoPrevidencia          : dataRecolhimentoPrevidencia,
  tipoInscricaoFornecedorFolhaPagamento: tipoInscricaoFornecedorFolhaPagamento,
  inscricaoFornecedorFolhaPagamento    : inscricaoFornecedorFolhaPagamento
]
ArquivoZeroEscrita.escrever(arquivo, dadosArquivoZero)
imprimir "Finalizando a escrita do registro '00 – Informações do responsável'"


// ================================================================= 10 – Informações da empresa =================================================================
imprimir "Iniciando a escrita do registro '10 – Informações da empresa'"
def dadosArquivoDez = [
  tipoInscricaoEmpresa           : tipoInscricaoEmpresa,
  entidade                       : entidade,
  indicadorAlteracaoEndereco     : indicadorAlteracaoEndereco,
  indicadorAlteracaoCnae         : indicadorAlteracaoCnae,
  tipoRecolhimento               : tipoRecolhimento,
  competenciaUtil                : competenciaUtil,
  isCompetencia13                : isCompetencia13,
  codigoCentralizacao            : codigoCentralizacao,
  simples                        : simples,
  tipoProcessamento              : tipoProcessamento,
  subTipoProcessamento           : subTipoProcessamento,
  folhasSalarioMaternidadeFamilia: allFolCompetencia,
  processamentoSefip             : processamentoSefip,
]
ArquivoDezEscrita.escrever(arquivo, dadosArquivoDez)
imprimir "Finalizando a escrita do registro '10 – Informações da empresa'"


// ================================================================= 30 – Registro do Trabalhador =================================================================
imprimir "Buscando as matrículas selecionadas para a escrita dos registros '30 – Registro do Trabalhador' / '32 – Movimentação do Trabalhador'"

folhasSorted = folhas.sort { a1, a2 ->
  a1.matricula.pessoa.pis <=> a2.matricula.pessoa.pis ?:
  a1.dataInicioContratoMatricula <=> a2.dataInicioContratoMatricula ?:
  a1.matricula.id <=> a2.matricula.id ?:
  a1.categoriaTrabalhador <=> a2.categoriaTrabalhador
}

dadosEscritoArquivoTrinta = []

folhasSorted.eachWithIndex { folha, indexFolha ->
  
  def matricula = folha.matricula
  def gfipMatricula = [
    codigoMatricula       : matricula.id,
    codigoGfip            : idGfip,
    situacaoEnvioMatricula: 'PENDENTE_VALIDACAO_ENVIO'
  ]
  
  fonteGfipMatricula.importa(conteudo: gfipMatricula)
  
  imprimir "---"
  imprimir "Gerando valores do registro 30 para a matrícula " + getDescricaoMatricula(matricula)
  def funcionario = matricula.funcionario == null || matricula.funcionario == [:] ? [:] : matricula.funcionario
  def dadosArquivoTrinta = [
    tipoInscricaoEmpresa                                : folha.tipoInscricaoEmpresa,
    entidadeCnpj                                        : folha.entidade.cnpj,
    tipoInscricaoTomadorObra                            : folha.tipoInscricaoTomadorObra,
    inscricaoTomadorObra                                : folha.inscricaoTomadorObra,
    pessoaPis                                           : matricula.pessoa.pis,
    categoriaTrabalhador                                : folha.categoriaTrabalhador,
    dataInicioContrato                                  : folha.categoriaTrabalhador != '13' ? folha.dataInicioContratoMatricula : '',
    dataInicioContratoOld                               : matricula.dataInicioContrato,
    dadosEscritoArquivoTrinta                           : dadosEscritoArquivoTrinta,
    pessoaCpf                                           : matricula.pessoa.cpf,
    pessoaNome                                          : matricula.pessoa.nome,
    isConsolheiroTutelar                                : folha.isConsolheiroTutelar,
    matriculaNumero                                     : matricula.codigoMatricula.numero,
    pessoaCtps                                          : matricula.pessoa.ctps,
    pessoaSerieCtps                                     : matricula.pessoa.serieCtps,
    dataOpcao                                           : folha.dataOpcaoMatricula,
    dataOpcaoOld                                        : funcionario.dataOpcao,
    tipoRecolhimento                                    : tipoRecolhimento,
    pessoaDataNascimento                                : matricula.pessoa.dataNascimento,
    cbo                                                 : folha.cbo,
    isCompetencia13                                     : folha.isCompetencia13,
    competenciaUtil                                     : competenciaUtil,
    matriculaId                                         : matricula.id,
    tipoProcessamento                                   : tipoProcessamento,
    subTipoProcessamento                                : subTipoProcessamento,
    baseReal                                            : folha.baseReal,
    baseFgts13                                          : folha.baseFgts13,
    baseInss13                                          : folha.baseInss13,
    valorInss                                           : folha.valorInss,
    remuneracaoBaseCalculoPrevidencia                   : folha.remuneracaoBaseCalculoPrevidencia,
    validaOcorrencia                                    : folha.ocorrencia,
    baseOutrasEmpresas                                  : folha.baseOutrasEmpresas,
    ocorrenciaSefipFuncionario                          : folha.ocorrenciaSefipFuncionario,
    codigoESocial                                       : folha.codigoESocial,
    isDuploVinculo                                      : folha.isDuploVinculo,
    folhasMatriculas                                    : folha.folhasMatriculas,
    afastamentosMatricula                               : folha.afastamentosMatricula,
    isencaoInssPatronalAfastamento                      : folha.isencaoInssPatronalAfastamento,
    afastamentoAntecedeAuxilioDoencaAcidentePrevidencia : folha.afastamentoAntecedeAuxilioDoencaAcidentePrevidencia,
    
  ]
  ArquivoTrintaEscrita.escrever(arquivo, dadosArquivoTrinta)
  
  
  // ================================================================= 32 – Movimentação do Trabalhador =================================================================
  imprimir "Buscando movimentações do registro 32 para a matrícula " + getDescricaoMatricula(matricula)
  
  /**
*
* Criar uma movimentação nos seguintes casos:
* Quando houver uma admissão advinda do tipo de admissão TRANSFERENCIA na competência da geração
* Afastamento na competência
* Afastamento e retorno na competência
* Caso a competência selecionada tenha apenas o "retorno do afastamento", deve-se criar uma movimentação com os dados do afastamento do respectivo retorno
* Deve ser informada para os códigos de movimentação O1, O2, O3, Q1, Q2, Q3, Q4, Q5, Q6 e R, mensalmente, até que se dê o efetivo retorno
* Rescisão deve gerar uma movimentação, Obrigatório informar as movimentações I1, I2, I3, I4 e L, no mês anterior a rescisão
*
**/
  
  if (commonsSefip.getTipoProcessamento(tipoProcessamento).isDecimoTerceiro) {
    imprimir "O registro 32 não é gerado na competência 13"
    return
  }
  
  def categoriasPermissaoEmissaoTipo32 = ["01", "02", "03", "04", "05", "06", "07", "11", "12", "19", "20", "21", "26"]
  if (!categoriasPermissaoEmissaoTipo32.contains(folha.categoriaTrabalhador)) {
    imprimir "O registro 32 é gerado apenas para as categorias de trabalhadores 01, 02, 03, 04, 05, 06, 07, 11, 12, 19, 20, 21 ou 26"
    return
  }
  
  def movimentacoes = []
  
  ArquivoTrintaDoisService.getMovimentacaoTipoContratacao(movimentacoes, folha, competenciaUtil)
  ArquivoTrintaDoisService.getMovimentacaoAfastamento(movimentacoes, folha, folha.afastamentosMatricula, competenciaUtil)
  ArquivoTrintaDoisService.getMovimentacaoFolhaRescisao(movimentacoes, folha, competenciaUtil)
  ArquivoTrintaDoisService.getMovimentacaoTrabalhadorQuatro(movimentacoes, folha)
  
  movimentacoes.each { movimentacao ->
    
    def dadosArquivoTrintaDois = [
      tipoInscricaoEmpresa    : movimentacao.folha.tipoInscricaoEmpresa,
      entidadeCnpj            : movimentacao.folha.entidade.cnpj,
      tipoInscricaoTomadorObra: movimentacao.folha.tipoInscricaoTomadorObra,
      inscricaoTomadorObra    : movimentacao.folha.inscricaoTomadorObra,
      pessoaPis               : movimentacao.folha.matricula.pessoa.pis,
      dataInicioContrato      : movimentacao.folha.dataInicioContratoMatricula,
      categoriaTrabalhador    : movimentacao.folha.categoriaTrabalhador,
      pessoaNome              : movimentacao.folha.matricula.pessoa.nome,
      codigoSefip             : movimentacao.codigoSefip,
      dataMovimentacao        : movimentacao.dataMovimentacao,
      matriculaId             : matricula.id,
      competenciaUtil         : competenciaUtil
    ]
    ArquivoTrintaDoisEscrita.escrever(arquivo, dadosArquivoTrintaDois)
    
  }
  
  dadosEscritoArquivoTrinta << folha
  
}

imprimir "Finalizando a escrita dos registros '30 – Registro do Trabalhador' / '32 – Movimentação do Trabalhador'"


// ================================================================= 90 – Registro Totalizador do Arquivo =================================================================
imprimir "Iniciando a escrita do registro '90 – Registro Totalizador do Arquivo'"

ArquivoNoventaEscrita.escrever(arquivo, null)

imprimir "Finalizando a escrita do registro '90 – Registro Totalizador do Arquivo'"

def addFolha13SalarioProcesso(List folhasMatriculas, List folhasMatriculasSelecionada) {
  folhasMatriculas.each { it ->
    def folhaProcessamento = commonsSefip.processamento(it.tipoProcessamento, it.subTipoProcessamento)
    if (folhaProcessamento.isDecimoTerceiroIntegral) {
      folhasMatriculasSelecionada << it
    }
  }
}

def getDescricaoMatricula(matricula) {
  def numero = matricula.codigoMatricula.numero
  def contrato = matricula.codigoMatricula.contrato
  def nome = matricula.pessoa.nome
  return "${numero} ${contrato != null && contrato != "" ? "/" + contrato + " - " : " - "} ${nome}"
}

// Gravar

Resultado.arquivo(arquivo)