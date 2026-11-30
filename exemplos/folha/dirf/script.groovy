//Fontes
fonteConfiguracaoDirf = Dados.folha.v2.configuracaoDirf
fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

//Importações
def utils = importar('dirf_utils')
def folhas = importar('dirf_folhas')

def RESPO = importar('dirf_respo')
def RRA = importar('dirf_rra')
def IDREC = importar('dirf_idrec')
def BPFDEC = importar('dirf_bpfdec')
def BPFRRA = importar('dirf_bpfrra')
def DECPJ = importar('dirf_decpj')
def RTRT = importar('dirf_rtrt')
def RTPO = importar('dirf_rtpo')
def RTIRF = importar('dirf_rtirf')
def RTDP = importar('dirf_rtdp')
def RTDS = importar('dirf_rtds')
def RTPA = importar('dirf_rtpa')
def RIDAC = importar('dirf_ridac')
def RIMOG = importar('dirf_rimog')
def RIP65 = importar('dirf_rip65')
def RIPTS = importar('dirf_ripts')
def RIAP = importar('dirf_riap')
def RIIRP = importar('dirf_riirp')
def RTPP = importar('dirf_rtpp')
def RIL96 = importar('dirf_ril96')
def RIO = importar('dirf_rio')
def INF = importar('dirf_inf')
def INFPA = importar('dirf_infpa')

def PSE = importar('dirf_pse')
def OPSE = importar('dirf_opse')
def TPSE = importar('dirf_tpse')
def RTPSE = importar('dirf_rtpse')
def DTPSE = importar('dirf_dtpse')
def RDTPSE = importar('dirf_rdtpse')

def RPDE = importar('dirf_rpde')
def BRPDE = importar('dirf_brpde')
def VRPDE = importar('dirf_vrpde')

def reembolso = importar('dirf_reembolso_despesas_plano_saude')
def planoSaude = importar('dirf_despesas_plano_saude')

def naturezas = importar('dirf_selecao_naturezas').getNaturezas()
def servidores = importar('dirf_selecao_servidores')
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;

//Busca a configuracao da DIRF/Comprovante
def dadosConfiguracaoDirf = fonteConfiguracaoDirf.busca(campos: "id, campoDirf, eventos(configuracaoEvento(id))")
def configuracaoEventosComprovante = utils.setConfiguracoesVazias()

dadosConfiguracaoDirf.groupBy { g -> [campoDirf: g.campoDirf] }.each { k, v ->
  configuracaoEventosComprovante[(utils.getCodigoConfiguracaoQuadro(k.campoDirf))] = v.collect { e -> e.eventos.configuracaoEvento.id }.flatten()
}

//Cria mapa de código e id do evento
def eventos = fonteConfiguracaoEvento.busca(campos: "codigo, classificacao,id").collect { el -> [classificacao: el.classificacao, codigo: el.codigo, id: el.id] }

//Parâmetros
def anobase = parametros.anobase.selecionado.toString().toInteger()
def selecoes = parametros.selecoes.selecionados
def gerarDemitidos = parametros.gerarDemitidos.selecionado.toString().toBoolean()
def selecaoPessoa = []
def pessoaResponsavelEntidade = parametros.pessoaResponsavelEntidade.selecionado
def somente_com_retencao = parametros.somente_com_retencao.selecionado.toString().toBoolean()
def gerar_infpa = parametros.gerar_infpa.selecionado.toString().toBoolean()
def receitaSocialAutorregularizacao = parametros.receitaSocialAutorregularizacao.selecionado.toString().toBoolean()

// Validação da Portaria nº 632/2025 para o Ano Base 2025 ou maior.
validarAdesaoReceitaSocial(anobase, receitaSocialAutorregularizacao)

//Inicio da montagem do arquivo
//Variáveis
def file = utils.addLinha(utils.montaRegistroDirf(anobase), null, true)
def fileTmp = file

file = RESPO.gerar(file)

def servidoresInformacoesComplementares = []
def folhasSelecaoMatriculasAnteriores = []
def folhasServidoresAgrupadaPessoa = [:]
def folhasServidoresHistoricoPSE = [:]
def folhasServidoresAnterioresAgrupadaPessoa = [:]
def selecaoServidoresGeral = []
def folhasSelecaoMatriculas
List matriculasIds = []
def selecaoServidores = servidores.getSelecaoServidores('1889', selecoes, anobase, gerarDemitidos)
def planoPrivadoSaude = reembolso.possuiDespesasServidores(selecaoServidores, anobase) || planoSaude.possuiDespesasServidores(selecaoServidores, anobase)

def selecaoServidoresExterior = servidores.getSelecaoServidores('0561', selecoes, anobase, gerarDemitidos, null, true)
file = DECPJ.gerar(file, pessoaResponsavelEntidade, false, planoPrivadoSaude, selecaoServidoresExterior.size() > 0)

for (natureza in naturezas) {
  imprimir 'Gerando dados da natureza ' + natureza
  
  //Na geração no RRA não é necessário consultar folhas novamente
  if (!natureza.equals('1889')) {
    
    selecaoServidores = servidores.getSelecaoServidores(natureza, selecoes, anobase, gerarDemitidos)
    
    if (selecaoServidores.size().equals(0)) continue
    
    selecaoServidoresGeral.push(selecaoServidores)
    
    //Busca as folhas dos servidores
    def folhasGeralMatriculas = folhas.buscaFolhas(anobase, selecaoServidores, eventos, somente_com_retencao)
    folhasSelecaoMatriculas = folhasGeralMatriculas.folhasServidores
    folhasServidoresAgrupadaPessoa = folhasGeralMatriculas.folhasServidoresAgrupadaPessoa
    
    //FOL-80178
    //folhasServidoresHistoricoPSE << folhasServidoresAgrupadaPessoa
    folhasServidoresAgrupadaPessoa.each { idPessoa, listaFolhas ->
      if (folhasServidoresHistoricoPSE.containsKey(idPessoa)) {
        folhasServidoresHistoricoPSE[idPessoa].addAll(listaFolhas)
      } else {
        folhasServidoresHistoricoPSE[idPessoa] = listaFolhas.collect() 
      }
    } 
    /*folhasServidoresAgrupadaPessoa.each { idPessoa, dadosFolha ->
    if (!folhasServidoresHistoricoPSE.containsKey(idPessoa)) {
    folhasServidoresHistoricoPSE[idPessoa] = []
    }
    folhasServidoresHistoricoPSE[idPessoa] << dadosFolha
    }*/
    
    folhasSelecaoMatriculasAnteriores.push(folhasGeralMatriculas.folhasServidoresAnteriores)
    folhasServidoresAnterioresAgrupadaPessoa << folhasGeralMatriculas.folhasServidoresAnterioresAgrupadaPessoa
  } else {
    //Dados de folha de BPFRRA - Remunerações anteriores
    //Atribui folhas anteriores
    folhasSelecaoMatriculas = folhasSelecaoMatriculasAnteriores.flatten()
    folhasServidoresAgrupadaPessoa = folhasServidoresAnterioresAgrupadaPessoa
    selecaoServidores = selecaoServidoresGeral.flatten()
  }
  
  if (folhasSelecaoMatriculas.size().equals(0)) {
    imprimir "Não possui folhas para o processamento. Seguindo para a próxima natureza."
    continue
  }
  
  def servidorComInformacoesDeFolha
  int total = selecaoServidores.size()
  int progresso
  boolean gerarServidor
  def gerarIdRec = true
  def filesRRA = []
  for (servidor in selecaoServidores) {
    imprimir 'Gerando dados de ' + servidor.nome
    
    matriculasIds.addAll(servidor.matriculas)
    servidorComInformacoesDeFolha = servidor
    
    //Busca somente as folhas da matrícula do servidor
    def folhasMatriculas = folhasServidoresAgrupadaPessoa[servidor.idPessoa] ?: []
    
    if (folhasMatriculas.size().equals(0)) continue
    
    if(natureza.equals('1889')){
      //Geração do registro RRA
      imprimir 'Geração do registro RRA'
      folhasMatriculas.each{it ->
        it.servidor = servidor
      }
      filesRRA.add(folhasMatriculas)
      continue
    }
    
    if (gerarIdRec) {
      //Geração do registro IDREC
      imprimir 'Geração do registro IDREC'
      IDREC.gerar(natureza, fileTmp)
      gerarIdRec = false
    }
    
    def filtroPessoaFisica = "pensao = true"
    def dadosPessoaFisica = fontePessoaFisica.buscaDependente(criterio: filtroPessoaFisica, campos: "grau,pensao, pessoaDependente(id,cpf, nome, dataNascimento)", parametros:["pessoaFisicaId": servidor.idPessoa], ordenacao: "pessoaDependente.cpf,pessoaDependente.dataNascimento asc")
    
    //Geração do registro BPFDEC
    imprimir 'Geração do registro BPFDEC'
    fileTmp = BPFDEC.gerar(servidor, fileTmp, natureza, , gerar_infpa ? dadosPessoaFisica : [])
    
    if(gerar_infpa) {
      dadosPessoaFisica.each{pessoa -> 
        imprimir 'Geração do registro INFPA'
        fileTmp = INFPA.gerar(fileTmp, pessoa) ?: fileTmp  
        
        imprimir 'Geração do registro RTPA'
        fileTmp = RTPA.gerar(anobase, folhasMatriculas, fileTmp, configuracaoEventosComprovante,false, false, false, pessoa) ?: fileTmp  
      }
    }
    
    //Geração do registro RTRT
    imprimir 'Geração do registro RTRT'
    retorno = RTRT.gerar(anobase, folhasMatriculas, fileTmp, configuracaoEventosComprovante)
    if (retorno) {
      fileTmp = retorno
      gerarServidor = true
    }
    
    //Geração do registro RTPO
    imprimir 'Geração do registro RTPO'
    retorno = RTPO.gerar(anobase, folhasMatriculas, fileTmp, configuracaoEventosComprovante)
    if (retorno) {
      fileTmp = retorno
      gerarServidor = true
    }
    
    //Geração do registro RTPP
    imprimir 'Geração do registro RTPP'
    retorno = RTPP.gerar(anobase, folhasMatriculas, fileTmp, configuracaoEventosComprovante)
    if (retorno) {
      fileTmp = retorno
      gerarServidor = true
    }
    
    //Geração do registro RTDP
    imprimir 'Geração do registro RTDP'
    retorno = RTDP.gerar(anobase, folhasMatriculas, fileTmp)
    if (retorno) {
      fileTmp = retorno
      gerarServidor = true
    }
    
    //Geração do registro RTDS
    imprimir 'Geração do registro RTDS'
    retorno = RTDS.gerar(anobase, folhasMatriculas, fileTmp)
    if (retorno) {
      fileTmp = retorno
      gerarServidor = true
    }
    
    if(!gerar_infpa) {
      //Geração do registro RTPA
      imprimir 'Geração do registro RTPA'
      retorno = RTPA.gerar(anobase, folhasMatriculas, fileTmp, configuracaoEventosComprovante)
      if (retorno) {
        fileTmp = retorno
        gerarServidor = true
      }
    }
    
    //Geração do registro RTIRF
    imprimir 'Geração do registro RTIRF'
    retorno = RTIRF.gerar(anobase, folhasMatriculas, fileTmp, configuracaoEventosComprovante)
    if (retorno) {
      fileTmp = retorno
      gerarServidor = true
    }
    
    //Geração do registro RIDAC
    imprimir 'Geração do registro RIDAC'
    retorno = RIDAC.gerar(anobase, folhasMatriculas, fileTmp, configuracaoEventosComprovante)
    if (retorno) {
      fileTmp = retorno
      gerarServidor = true
    }
    
    //Geração do registro RIP65
    imprimir 'Geração do registro RIP65'
    retorno = RIP65.gerar(anobase, folhasMatriculas, fileTmp, configuracaoEventosComprovante)
    if (retorno) {
      fileTmp = retorno
      gerarServidor = true
    }
    
    //Geração do registro RIIRP
    imprimir 'Geração do registro RIIRP'
    retorno = RIIRP.gerar(anobase, folhasMatriculas, fileTmp, configuracaoEventosComprovante)
    if (retorno) {
      fileTmp = retorno
      gerarServidor = true
    }
    
    //Geração do registro RIAP
    imprimir 'Geração do registro RIAP'
    retorno = RIAP.gerar(anobase, folhasMatriculas, fileTmp, configuracaoEventosComprovante)
    if (retorno) {
      fileTmp = retorno
      gerarServidor = true
    }
    
    //Geração do registro RIMOG
    imprimir 'Geração do registro RIMOG'
    retorno = RIMOG.gerar(anobase, folhasMatriculas, fileTmp, configuracaoEventosComprovante)
    if (retorno) {
      fileTmp = retorno
      gerarServidor = true
    }
    
    //Geração do registro RIL96
    imprimir 'Geração do registro RIL96'
    retorno = RIL96.gerar(anobase, folhasMatriculas, fileTmp, configuracaoEventosComprovante)
    if (retorno) {
      fileTmp = retorno
      gerarServidor = true
    }
    
    //Geração do registro RIPTS
    imprimir 'Geração do registro RIPTS'
    retorno = RIPTS.gerar(anobase, folhasMatriculas, fileTmp, configuracaoEventosComprovante)
    if (retorno) {
      fileTmp = retorno
      gerarServidor = true
    }
    
    //Geração do registro RIO
    imprimir 'Geração do registro RIO'
    retorno = RIO.gerar(anobase, folhasMatriculas, fileTmp, configuracaoEventosComprovante)
    if (retorno) {
      fileTmp = retorno
      gerarServidor = true
    }
    
    if (gerarServidor) {
      file = fileTmp
      servidorComInformacoesDeFolha['folhas'] = folhasMatriculas
      servidoresInformacoesComplementares.push(servidorComInformacoesDeFolha)
    }
  }
  
  if (filesRRA.size() > 0) {
    imprimir 'Geração do registro RRA'
    file = RRA.gerar(filesRRA.flatten(), fileTmp, natureza, anobase, configuracaoEventosComprovante, gerar_infpa)
  }
}

//Geração de dados de servidores com Plano privado de assistencia a saúde
fileTmp = file

//Geração o registro PSE
imprimir 'Geração do registro PSE'
retorno = PSE.gerar(anobase, matriculasIds, fileTmp, folhasServidoresHistoricoPSE, false)
def executarRTPSE = true
if (retorno) {
  fileTmp = retorno.file
  List despesasGerais = retorno.despesas
  List despesasGeraisDependentes = retorno.despesasDependentes
  
  for (operadora in retorno.operadoras.sort { it.cnpj }) {
    //Geração do registro OPSE
    imprimir 'Geração do registro OPSE'
    fileTmp = OPSE.gerar(operadora, fileTmp)
    
    List despesasPorOperadora = despesasGerais.findAll { d -> d.planoSaudeCnpj == operadora.cnpj }
    
    for (despesasMatricula in despesasPorOperadora) {
      //Geração do registro TPSE
      imprimir 'Geração do registro TPSE'
      fileTmp = TPSE.gerar(despesasMatricula, fileTmp)
      
      List dependentes = despesasGeraisDependentes.findAll { d -> d.matriculaTitular == despesasMatricula.matriculaTitular && d.planoSaudeCnpj == operadora.cnpj }
      def rtpse = RTPSE.gerar(despesasMatricula, anobase, fileTmp)
      fileTmp = rtpse.file
      
      for (depesasDependentes in dependentes) {
        //Geração do registro DTPSE
        imprimir 'Geração do registro DTPSE'
        retorno = DTPSE.gerar(depesasDependentes, fileTmp)
        if (retorno) {
          //Geração do registro RDTPSE
          imprimir 'Geração do registro RDTPSE'
          fileTmp = RDTPSE.gerar(rtpse.dependentes, depesasDependentes, retorno)
        }
      }
    }
  }
}

//Geração de Rendimentos pagos a residentes ou domiciliados no exterior
if (selecaoServidoresExterior.size() > 0) {
  //Busca as folhas dos servidores
  def folhasMatriculasExterior = folhas.buscaFolhas(anobase, selecaoServidoresExterior, eventos)
  def folhasSelecaoMatriculasExterior = folhasMatriculasExterior.folhasServidores
  
  if (folhasSelecaoMatriculasExterior.size() > 0) {
    //Geração do registro RPDE
    imprimir 'Geração do registro RPDE'
    file = RPDE.gerar(file)
    servidores = folhasSelecaoMatriculasExterior.collect { it.pessoa }.unique()
    for (servidor in servidores) {
      def folhasMatriculas = folhasSelecaoMatriculasExterior.findAll { el -> el.pessoa.equals(servidor) }
      
      def pessoa = fontePessoaFisica.busca(criterio: "id = $servidor", campos: "cpf, nome, dataNascimento, estadoCivil, sexo").find()
      //Geração do registro BRPDE
      imprimir 'Geração do registro BRPDE'
      file = BRPDE.gerar(pessoa, file, '0561')
      //Geração do registro VRPDE
      imprimir 'Geração do registro VRPDE'
      file = VRPDE.gerar(anobase, folhasMatriculas, file, configuracaoEventosComprovante)
    }
  }
}

//Geração das informações complementares
ordenacaoServidorPorCpf = servidoresInformacoesComplementares.sort { o1, o2 -> o1.cpf <=> o2.cpf }
for (servidorInformacoesComplementares in ordenacaoServidorPorCpf) {
  //Geração do registro INF
  imprimir 'Geração do registro INF'
  retorno = INF.gerar(anobase, servidorInformacoesComplementares, file, configuracaoEventosComprovante)
  if (retorno) file = retorno
}

def validarAdesaoReceitaSocial(ano, possuiAdesao) {
  // Regra: Se o ano for maior ou igual que 2025 e NÃO tiver adesão ao Programa Receita Social Autorregularização, suspende a execução.
  if (ano >= 2025 && !possuiAdesao) {
    String link = "https://pessoal.ajuda.betha.cloud/folha-cloud/novidades/2026/fevereiro/#adequa%C3%A7%C3%A3o-do-arquivo-dirf-para-o-ano-calend%C3%A1rio-2025"
    Notificacao.nova("Precisa de orientações sobre o 'Programa Receita Social Autorregularização'?").para(usuario.id).link(link, 'Acessar ajuda', 'Acessar ajuda', 'blank'  ).enviar()
    suspender "Atenção: A geração da DIRF para o ano-base 2025 ou superior está condicionada à adesão ao 'Programa Receita Social Autorregularização', instituído pela Portaria RFB nº 632/2025. Este programa é uma contingência provisória para entes em desconformidade com o eSocial. Verifique se sua entidade realizou a adesão. Se a adesão foi feita e você precisa gerar o arquivo DIRF/PGD-C, marque 'Sim' no parâmetro 'Possui adesão ao Programa Receita Social Autorregularização' para prosseguir."
  }
}

file = utils.addLinha('FIMDirf|', file)

//Gera o resultado (Dirf.txt)
Resultado.arquivo(file)