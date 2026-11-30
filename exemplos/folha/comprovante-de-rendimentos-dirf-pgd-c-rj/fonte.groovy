//Desenvolvido por André Brunelli em 20/12/2019

//Esquema
imprimir "Montando o esquema"
esquema = [
  dataGeracao			 		: Esquema.caracter,
  anoCalendario          		: Esquema.caracter,
  anoExercicio           		: Esquema.caracter,
  cnpjEntidade           		: Esquema.caracter,
  cnpjEntidadeFormatado  		: Esquema.caracter,
  nomeEntidade           		: Esquema.caracter,
  nomeResponsavel        		: Esquema.caracter,
  cpfResponsavel         		: Esquema.caracter,
  pessoaCpfNatureza      		: Esquema.caracter,
  cpfResponsavelFormatado		: Esquema.caracter,
  codigoMatricula        		: Esquema.caracter,
  nomeMatricula          		: Esquema.caracter,
  cpfMatricula           		: Esquema.caracter,
  cpfMatriculaFormatado  		: Esquema.caracter,
  codigoNatureza         		: Esquema.caracter,
  descricaoNatureza      		: Esquema.caracter,
  cpo0301                		: Esquema.numero,
  cpo0302                		: Esquema.numero,
  cpo0303                		: Esquema.numero,
  cpo0304                		: Esquema.numero,
  cpo0305                		: Esquema.numero,
  cpo0401                		: Esquema.numero,
  cpo0402                		: Esquema.numero,
  cpo0403                		: Esquema.numero,
  cpo0404                		: Esquema.numero,
  cpo0405                		: Esquema.numero,
  cpo0406                		: Esquema.numero,
  cpo0407                		: Esquema.numero,
  cpo0408                		: Esquema.numero,
  cpo0409                		: Esquema.numero,
  cpo0501                		: Esquema.numero,
  cpo0502                		: Esquema.numero,
  cpo0503                		: Esquema.numero,
  outrosRendimentosIsentos		: Esquema.caracter,
  cpo0409Desc            		: Esquema.caracter,
  listaCamposProcesso           : Esquema.lista(Esquema.objeto([
    cpo0601                			: Esquema.numero,
    cpo0602                			: Esquema.numero,
    cpo0603                			: Esquema.numero,
    cpo0604                			: Esquema.numero,
    cpo0605                			: Esquema.numero,
    cpo0606                			: Esquema.numero,
    quantidadeMeses        			: Esquema.numero,
    numeroProcessoRRA	   			: Esquema.caracter,
    naturezaRendimentoRRA  			: Esquema.caracter,
    descontoPorDependente  			: Esquema.numero,
  ])),
  beneficiariosPensaoAlimenticia: Esquema.lista(Esquema.objeto([
    titulo							: Esquema.caracter,
    itens							: Esquema.lista(Esquema.objeto([
      cpf								: Esquema.caracter,
      nascimento						: Esquema.caracter,
      nome								: Esquema.caracter,
      valor								: Esquema.numero,
      valorRra							: Esquema.numero,
      valorDecimo						: Esquema.numero
    ]))
  ])),
  despesasPlanoSaude			: Esquema.lista(Esquema.objeto([
    titulo							: Esquema.caracter,
    itens							: Esquema.lista(Esquema.objeto([
      operadora							: Esquema.caracter,
      valorPagoTitular					: Esquema.numero,
      valorTotalPagoDependentes			: Esquema.numero,
      valorPagoDependentes				: Esquema.lista(Esquema.objeto([
        cpf									: Esquema.caracter,
        nome								: Esquema.caracter,
        valor								: Esquema.numero
      ])),
      detalhamento					: Esquema.lista(Esquema.objeto([
        beneficiario 					: Esquema.caracter,
        tipo 							: Esquema.caracter,
        tipoBeneficiario 				: Esquema.caracter,
        valor 							: Esquema.numero,
        valorSubsidio 					: Esquema.numero,
        valorTotal 						: Esquema.numero
      ]))
    ]))
  ])),
  reembolsoPlanoSaude   		: Esquema.lista(Esquema.objeto([  
    titulo							: Esquema.caracter,
    itens							: Esquema.lista(Esquema.objeto([
      operadora							: Esquema.caracter,
      beneficiosTitular					: Esquema.lista(Esquema.objeto([
        cpfcnpj								: Esquema.caracter,
        nomePrestador						: Esquema.caracter,
        anoAtual							: Esquema.numero,
        anoAnterior							: Esquema.numero  
      ])),
      beneficiosDependente			: Esquema.lista(Esquema.objeto([
        nome							: Esquema.caracter,
        itens							: Esquema.lista(Esquema.objeto([
          cpfcnpj							: Esquema.caracter,
          nomePrestador						: Esquema.caracter,
          anoAtual							: Esquema.numero,
          anoAnterior						: Esquema.numero  
        ]))
      ]))
    ]))
  ])),
  informacoesAdvogados			: Esquema.lista(Esquema.objeto([
    titulo							: Esquema.caracter,
    itens							: Esquema.lista(Esquema.objeto([
      processo							: Esquema.caracter,
      cpfcnpj							: Esquema.caracter,
      nome								: Esquema.caracter
    ]))
  ])),
  situacao               		: Esquema.caracter,
  totalIrrf             		: Esquema.numero,
  matriculaPrincipal     		: Esquema.caracter
]

//Fontes
imprimir "Declaração das Fontes de Dados"
fonte = Dados.dinamico.v2.novo(esquema)
fonteConfiguracaoDirf = Dados.folha.v2.configuracaoDirf
fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento

//Importações
imprimir "Importação dos Componentes"
def utils 		= importar('dirf_utils')
def folhas		= importar('dirf_folhas')
def RESPO 		= importar('dirf_respo')
def IDREC		= importar('dirf_idrec')
def BPFDEC 		= importar('dirf_bpfdec')
def RRA         = importar('dirf_rra')
def BPFRRA 		= importar('dirf_bpfrra')
def DECPJ		= importar('dirf_decpj')
def RTRT		= importar('dirf_rtrt')
def RTPO 		= importar('dirf_rtpo')	
def RTIRF		= importar('dirf_rtirf')	
def RTDP		= importar('dirf_rtdp')	
def RTPA		= importar('dirf_rtpa')	
def RIDAC		= importar('dirf_ridac')
def RIMOG		= importar('dirf_rimog')
def RIP65		= importar('dirf_rip65')
def RIPTS		= importar('dirf_ripts')
def RIAP		= importar('dirf_riap')
def RIIRP		= importar('dirf_riirp')
def RIL96		= importar('dirf_ril96')
def RIO			= importar('dirf_rio')		
def QTMESES		= importar('dirf_qtmeses')
def INF		= importar('dirf_inf')
def RTPP = importar('dirf_rtpp')
def despesas_plano_saude = importar('dirf_despesas_plano_saude')
def reembolso_despesas_plano_saude = importar('dirf_reembolso_despesas_plano_saude')
def naturezas 	= importar('dirf_selecao_naturezas').getNaturezas()
def servidores 	= importar('dirf_selecao_servidores')

//Busca a configuracao da dirf / comprovante
imprimir "Buscando a configuracao da dirf / comprovante"
def dadosConfiguracaoDirf = fonteConfiguracaoDirf.busca(campos: "eventos(id, configuracaoEvento(id)), campoDirf")
def configuracaoEventosComprovante = utils.setConfiguracoesVazias()

dadosConfiguracaoDirf.groupBy { g -> [campoDirf : g.campoDirf]}.each{ k, v ->
  configuracaoEventosComprovante[(utils.getCodigoConfiguracaoQuadro(k.campoDirf))] = v.collect{ e -> e.eventos.configuracaoEvento.id  }.flatten()
}

//Cria mapa de código e id do evento
imprimir "Criando o mapa de código e id do evento"
def eventos = fonteConfiguracaoEvento.busca(campos: "codigo,classificacao,id").collect { el -> [classificacao: el.classificacao, codigo: el.codigo, id: el.id] }
//Parâmetros
imprimir "Buscando dados dos parâmetros"
def anobase = parametros.anobase.valor
def selecoes = parametros.selecoes.selecionados
def gerarDemitidos = parametros.gerarDemitidos.selecionado.toString().toBoolean()
def selecaoPessoa = parametros.selecaoPessoa.selecionado
def somente_com_retencao = parametros.somente_com_retencao.selecionado.toString().toBoolean()

//Variáveis
imprimir "Definindo variáveis"
def registro = [:]
def dadosResponsavel
def dadosEntidade

imprimir "Gerando dados do responsável"
dadosResponsavel = RESPO.gerar('', true)
dadosEntidade = dadosResponsavel

def servidoresInformacoesComplementares = []
def folhasGerais 
def folhasSelecaoMatriculasAnteriores
def folhasSelecaoMatriculas

imprimir "Percorrendo naturezas"
for (natureza in naturezas) {
  if ( natureza.equals('1889') ) continue
  
  imprimir "Buscando servidores"
  selecaoServidores = servidores.getSelecaoServidores(natureza, selecoes, anobase, gerarDemitidos, selecaoPessoa)
  
  imprimir "Verificando quantidade de servidores encontrados: " + selecaoServidores.size()
  if (selecaoServidores.size().equals(0)) continue
  
  //Busca as folhas dos servidores
  imprimir "Buscando as folhas dos servidores"
  folhasGerais = folhas.buscaFolhas(anobase, selecaoServidores, eventos, somente_com_retencao)
  def folhasServidoresAgrupadaPessoa = folhasGerais.folhasServidoresAgrupadaPessoa
  folhasSelecaoMatriculas = folhasGerais.folhasServidores
  folhasSelecaoMatriculasAnteriores = folhasGerais.folhasServidoresAnteriores
  
  def servidorComInformacoesDeFolha
  int total = selecaoServidores.size()
  int progresso
  boolean gerarServidor;
  
  imprimir JSON.escrever(selecaoServidores)
  
  for (servidor in selecaoServidores) { 
    //Busca somente as folhas da matrícula do servidor
    imprimir "Buscando somente as folhas da matrícula do servidor"
    def folhasMatriculas = folhasSelecaoMatriculas.findAll { el -> servidor.matriculas.contains(el.matricula) }
    def folhasMatriculasAnteriores = folhasSelecaoMatriculasAnteriores.findAll { el -> servidor.matriculas.contains(el.matricula) }
    
    if (folhasMatriculas.size().equals(0)) continue
    
    imprimir 'Gerando dados de ' + servidor.nome
    
    //Geração dos dados da entidade
    imprimir "Geração dos dados da entidade"
    registro['anoCalendario'] = anobase.toString()
    registro['anoExercicio'] = anobase.plus(1).toString()
    registro['nomeEntidade'] = dadosEntidade.nomeEntidade.toUpperCase()
    registro['cnpjEntidade'] = dadosEntidade.cnpjEntidade
    registro['cnpjEntidadeFormatado'] = utils.formataCnpj(dadosEntidade.cnpjEntidade)
    registro['pessoaCpfNatureza'] = servidor.cpf + "" + natureza
    registro['descricaoNatureza'] = utils.getDescricaoNatureza(natureza)
    
    //Geração dos dados do responsável
    imprimir "Geração dos dados do responsável"
    registro['nomeResponsavel'] = dadosResponsavel.nomeResponsavel.toUpperCase()
    registro['cpfResponsavel'] = dadosResponsavel.cpfResponsavel
    registro['cpfResponsavelFormatado'] = utils.formataCpf(dadosResponsavel.cpfResponsavel)
    registro['dataGeracao'] = Datas.hoje().formatar('dd/MM/YYYY')
    
    //Geração do registro servidor
    imprimir "Geração do registro do servidor"
    registro['nomeMatricula'] = servidor.nome.toUpperCase()
    registro['cpfMatricula'] = servidor.cpf
    registro['cpfMatriculaFormatado'] = utils.formataCpf(servidor.cpf)
    
    //Geração do quadro 3    
    imprimir "Geração do quadro 3"
    registro['cpo0301'] = RTRT.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true)
    registro['cpo0302'] = RTPO.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true)
    registro['cpo0303'] = RTPP.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true)
    registro['cpo0304'] = RTPA.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true)
    registro['cpo0305'] = RTIRF.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true)
    
    //Geração do quadro 4
    imprimir "Geração do quadro 4"
    registro['cpo0401'] = RIP65.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, false)  
    registro['cpo0402'] = RIP65.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, true)
    registro['cpo0403'] = RIDAC.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, false)
    registro['cpo0404'] = RIMOG.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, false) + RIMOG.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, true)
    registro['cpo0405'] = RIL96.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, false) + RIL96.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, true)
    registro['cpo0406'] = RIPTS.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, false) + RIPTS.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, true)
    registro['cpo0407'] = RIIRP.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, false) + RIIRP.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, true)
    registro['cpo0408'] = 0.00
    def riap = RIAP.gerar(anobase,folhasMatriculas, '', configuracaoEventosComprovante, true);
    registro['cpo0409'] = RIO.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true).valorTotal + (riap ? riap : 0);
    registro['cpo0409Desc'] = (riap ? "Abono pecuniário, " : "") + RIO.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true).descricaoEventos
    
    //Geração do quadro 5
    imprimir "Geração do quadro 5"
    imprimir "RTRT:" + RTRT.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, true)
    imprimir "RTIRF:" + RTIRF.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, true)
    imprimir "RTPO:" + RTPO.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, true)
    imprimir "RTPA:" + RTPA.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, true)
    imprimir "RTDP:" + RTDP.gerar(anobase, folhasMatriculas, '', true, true)
    registro['cpo0501'] = RTRT.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, true) - RTIRF.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, true) - RTPO.gerar(anobase,  folhasMatriculas, '', configuracaoEventosComprovante, true, true) - RTDP.gerar(anobase, folhasMatriculas, '', true, true) - RTPA.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, true).abs()
    registro['cpo0502'] = RTIRF.gerar(anobase, folhasMatriculas, '', configuracaoEventosComprovante, true, true)
    registro['cpo0503'] = 0.00
    
    
    
    //Geração do quadro 6 - RRA
    imprimir "Geração do quadro 6"
    registro['listaCamposProcesso'] = folhasMatriculasAnteriores
    .groupBy { el -> [numeroProcesso: el.numeroProcesso, valorDespesasCustoJudicial: el.valorDespesasCustoJudicial] }
    .collect { k, v -> 
      [
        cpo0601 				: RTRT.gerar(anobase, v, '', configuracaoEventosComprovante, true, true, true),
        cpo0602 				: 0,
        cpo0603 				: RTPO.gerar(anobase,  v,  '',  configuracaoEventosComprovante, true, true, true),
        cpo0604 				: RTPA.gerar(anobase,  v,  '',  configuracaoEventosComprovante, true, true, true),
        cpo0605 				: RTIRF.gerar(anobase, v,  '',  configuracaoEventosComprovante, true, true, true),
        cpo0606 				: RIDAC.gerar(anobase, v,  '',  configuracaoEventosComprovante, true, true, true),
        quantidadeMeses 		: QTMESES.gerar(v, '1889', ''  , true),
        numeroProcessoRRA 		: k.numeroProcesso[0],
        naturezaRendimentoRRA 	: '1889',
        descontoPorDependente 	: RTDP.gerar(anobase, folhasMatriculas, '', true)
      ]
    }
    if(registro['listaCamposProcesso'].size() == 0){
      registro['listaCamposProcesso'] = [
        [
          cpo0601 				: 0,
          cpo0602 				: 0 ,
          cpo0603 				: 0,
          cpo0604 				: 0,
          cpo0605 				: 0,
          cpo0606 				: 0,
          quantidadeMeses 		: 0,
          numeroProcessoRRA 		: '',
          naturezaRendimentoRRA 	: '',
          descontoPorDependente 	: 0
        ]
      ]
    }
    
    servidorComInformacoesDeFolha = servidor
    servidorComInformacoesDeFolha['folhas'] = [] 
    servidorComInformacoesDeFolha['folhas'].addAll(folhasMatriculas) 
    servidorComInformacoesDeFolha['folhas'].addAll(folhasMatriculasAnteriores)
    
    //Geração do quadro 7 - informações complementares 
    imprimir "Geração do quadro 7"
    
    registro['beneficiariosPensaoAlimenticia'] = RTPA.gerarQuadro7(anobase, servidorComInformacoesDeFolha,  configuracaoEventosComprovante)
    registro['outrosRendimentosIsentos'] = INF.gerar(anobase, servidorComInformacoesDeFolha, '', configuracaoEventosComprovante, true) + "\n" + RIO.gerarQuadro7(folhasMatriculas, configuracaoEventosComprovante)
    registro['despesasPlanoSaude'] = despesas_plano_saude.gerar(servidor, '', folhasServidoresAgrupadaPessoa, natureza, anobase);
    registro['reembolsoPlanoSaude'] = reembolso_despesas_plano_saude.gerar(servidor, '', natureza, anobase);
    if(folhasMatriculasAnteriores.size() > 0){
      registro['informacoesAdvogados'] = RRA.gerarCampo7(folhasMatriculasAnteriores)
    }
    imprimir JSON.escrever(registro)
    
    fonte.inserirLinha(registro)
  }
}

return fonte 