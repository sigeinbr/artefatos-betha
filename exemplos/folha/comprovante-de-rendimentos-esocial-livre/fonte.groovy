esquema = [
  dataGeracao                   : Esquema.caracter,
  anoCalendario                 : Esquema.caracter,
  anoExercicio                  : Esquema.caracter,
  cnpjEntidade                  : Esquema.caracter,
  cnpjEntidadeFormatado         : Esquema.caracter,
  nomeEntidade                  : Esquema.caracter,
  nomeResponsavel               : Esquema.caracter,
  cpfResponsavel                : Esquema.caracter,
  pessoaCpfNatureza             : Esquema.caracter,
  cpfResponsavelFormatado       : Esquema.caracter,
  codigoMatricula               : Esquema.caracter,
  nomeMatricula                 : Esquema.caracter,
  cpfMatricula                  : Esquema.caracter,
  cpfMatriculaFormatado         : Esquema.caracter,
  codigoNatureza                : Esquema.caracter,
  descricaoNatureza             : Esquema.caracter,
  cpo0301                       : Esquema.numero,
  cpo0302                       : Esquema.numero,
  cpo0303                       : Esquema.numero,
  cpo0304                       : Esquema.numero,
  cpo0305                       : Esquema.numero,
  cpo0401                       : Esquema.numero,
  cpo0402                       : Esquema.numero,
  cpo0403                       : Esquema.numero,
  cpo0404                       : Esquema.numero,
  cpo0405                       : Esquema.numero,
  cpo0406                       : Esquema.numero,
  cpo0407                       : Esquema.numero,
  cpo0408                       : Esquema.numero,
  cpo0409                       : Esquema.numero,
  cpo0501                       : Esquema.numero,
  cpo0502                       : Esquema.numero,
  cpo0503                       : Esquema.numero,
  outrosRendimentosIsentos      : Esquema.caracter,
  cpo0409Desc                   : Esquema.caracter,
  listaCamposProcesso           : Esquema.lista(Esquema.objeto([
    cpo0601                     : Esquema.numero,
    cpo0602                     : Esquema.numero,
    cpo0603                     : Esquema.numero,
    cpo0604                     : Esquema.numero,
    cpo0605                     : Esquema.numero,
    cpo0606                     : Esquema.numero,
    quantidadeMeses             : Esquema.numero,
    numeroProcessoRRA           : Esquema.caracter,
    naturezaRendimentoRRA       : Esquema.caracter,
    descontoPorDependente       : Esquema.numero,
  ])),
  beneficiariosPensaoAlimenticia: Esquema.lista(Esquema.objeto([
    titulo                      : Esquema.caracter,
    itens                       : Esquema.lista(Esquema.objeto([
      cpf                       : Esquema.caracter,
      nascimento                : Esquema.caracter,
      nome                      : Esquema.caracter,
      valor                     : Esquema.numero,
      valorRra                  : Esquema.numero,
      valorDecimo               : Esquema.numero
    ]))
  ])),
  despesasPlanoSaude            : Esquema.lista(Esquema.objeto([
    titulo                      : Esquema.caracter,
    itens                       : Esquema.lista(Esquema.objeto([
      operadora                 : Esquema.caracter,
      valorPagoTitular          : Esquema.numero,
      valorTotalPagoDependentes : Esquema.numero,
      valorPagoDependentes      : Esquema.lista(Esquema.objeto([
        cpf                     : Esquema.caracter,
        nome                    : Esquema.caracter,
        valor                   : Esquema.numero
      ])),
      detalhamento              : Esquema.lista(Esquema.objeto([
        beneficiario            : Esquema.caracter,
        tipo                    : Esquema.caracter,
        tipoBeneficiario        : Esquema.caracter,
        valor                   : Esquema.numero,
        valorSubsidio           : Esquema.numero,
        valorTotal              : Esquema.numero
      ]))
    ]))
  ])),
  reembolsoPlanoSaude           : Esquema.lista(Esquema.objeto([
    titulo                      : Esquema.caracter,
    itens                       : Esquema.lista(Esquema.objeto([
      operadora                 : Esquema.caracter,
      beneficiosTitular         : Esquema.lista(Esquema.objeto([
        cpfcnpj                 : Esquema.caracter,
        nomePrestador           : Esquema.caracter,
        anoAtual                : Esquema.numero,
        anoAnterior             : Esquema.numero
      ])),
      beneficiosDependente      : Esquema.lista(Esquema.objeto([
        nome                    : Esquema.caracter,
        itens                   : Esquema.lista(Esquema.objeto([
          cpfcnpj               : Esquema.caracter,
          nomePrestador         : Esquema.caracter,
          anoAtual              : Esquema.numero,
          anoAnterior           : Esquema.numero
        ]))
      ]))
    ]))
  ])),
  informacoesAdvogados          : Esquema.lista(Esquema.objeto([
    titulo                      : Esquema.caracter,
    itens                       : Esquema.lista(Esquema.objeto([
      processo                  : Esquema.caracter,
      cpfcnpj                   : Esquema.caracter,
      nome                      : Esquema.caracter
    ]))
  ])),
  processosExigibilidadeSuspensa : Esquema.lista(Esquema.objeto([
    tipoProcesso                    : Esquema.caracter,
    numeroProcesso                  : Esquema.caracter,
    codigoSuspensao                 : Esquema.caracter,
    apuracao                        : Esquema.caracter,
    valorRendimentoSuspenso         : Esquema.numero,
    valorImpostoNaoRetido           : Esquema.numero,
    valorDepositoJudicial           : Esquema.numero,
    valorCompensacaoAnoCalendario   : Esquema.numero,
    valorCompensacaoAnosAnteriores  : Esquema.numero,
    deducoesSuspensas               : Esquema.lista(Esquema.objeto([
      tipoDeducao               : Esquema.caracter,
      cnpjEntidade              : Esquema.caracter,
      valor                     : Esquema.numero,
      beneficiariosPensao       : Esquema.lista(Esquema.objeto([
        cpf                     : Esquema.caracter,
        nome                    : Esquema.caracter,
        valor                   : Esquema.numero
      ]))
    ]))
  ])),
  situacao                      : Esquema.caracter,
  totalIrrf                     : Esquema.numero,
  matriculaPrincipal            : Esquema.caracter
]

Commons = importar('commons_esocial')

getValor = Commons.getValor
asList = Commons.asList

def configuracaoPessoas = Commons.getConfiguracao('Pessoas')
def anobase = parametros.anobase.valor
def competenciaInicial = Datas.formatar(Datas.data(anobase,1,1), 'yyyy-MM')
def competenciaFinal = Datas.formatar(Datas.data(anobase,12,1), 'yyyy-MM')
Boolean somente_com_retencao = parametros.somente_com_retencao.selecionado.toString().toBoolean()

def selecaoPessoa = parametros.selecaoPessoa.selecionados.collect{it.toString()}

fonte = Dados.dinamico.v2.novo(esquema)
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica;
fontePessoaJuridica = Dados.pessoal.v2.pessoaJuridica;
fonteRetornoS5002 = Dados.pessoal.esocial.v1.retornoS5002;
fonteEventosEnviados = Dados.pessoal.esocial.v1.eventosEnviadosConteudo;

def dadosEmpregador  = Commons.getDadosEntidade()

def filtro = Criterio.onde('ideEvento.perApur').maiorOuIgualQue(competenciaInicial).e('ideEvento.perApur').menorOuIgualQue(competenciaFinal)
filtro.e('ideEmpregador.nrInsc').igual(dadosEmpregador.cnpj.take(8))

if (selecaoPessoa.size()>0){
  filtro.e('ideTrabalhador.cpfBenef').contidoEm(selecaoPessoa, [delimitador : '"'])
}

campos = "id, eventoId, ideEmpregador(nrInsc, tpInsc), ideEvento(indApuracao, perApur, nrRecArqBase), ideTrabalhador(dmDevs(infoRra(tpProcRra, nrProcRra, descRra, qtdMesesRra, ideAdvs(nrInsc)), infoPgtoExt(paisResidExt, indNif, nifBenef, frmTribut), infoIrs(tpInfoIr, valor, descRendimento), totApurMens(crMen, vlrCrMen, vlrRendTrib, vlrRendTrib13, vlrPrevOficial, vlrPrevOficial13, vlrCr13Men, vlrParcIsenta65, vlrParcIsenta65Dec, vlrDiarias, vlrAjudaCusto, vlrIndResContrato, vlrAbonoPec, vlrRendMoleGrave, vlrRendMoleGrave13, vlrAuxMoradia, vlrBolsaMedico, vlrBolsaMedico13, vlrJurosMora, vlrIsenOutros, descRendimento), totApurDias(frmTribut, vlrPagoDia, paisResidExt, perApurDia, crDia, vlrCrDia), perRef, ideDmDev, tpPgto, dtPgto, codCateg), totInfoIr(consolidApurMens(crMen, vlrCrMen, vlrRendTrib, vlrRendTrib13, vlrPrevOficial, vlrPrevOficial13, vlrCr13Men, vlrParcIsenta65, vlrParcIsenta65Dec, vlrDiarias, vlrAjudaCusto, vlrIndResContrato, vlrAbonoPec, vlrRendMoleGrave, vlrRendMoleGrave13, vlrAuxMoradia, vlrBolsaMedico, vlrBolsaMedico13, vlrJurosMora, vlrIsenOutros, descRendimento)), infoIrComplems(perAnt(perRefAjuste, nrRec1210Orig), ideDeps(cpfDep, depIrrf, dtNascto, nome, tpDep, descrDep), infoIrcrs(tpCr, penAlims(cpfDep, tpRend, vlrDedPenAlim), dedDepens(tpRend, cpfDep, vlrDedDep), previdCompls(tpPrev, cnpjEntidPc, vlrDedPc, vlrDedPc13, vlrPatrocFunp, vlrPatrocFunp13), infoProcRets(tpProcRet, nrProcRet, codSusp, infoValores(indApuracao, vlrNRetido, vlrDepJud, vlrCmpAnoCal, vlrCmpAnoAnt, vlrRendSusp, dedSusp(indTpDeducao, vlrDedSusp, cnpjEntidPc, vlrPatrocFunp, benefPens(cpfDep, vlrDepenSusp))))), planSaudes(cnpjOper, regAns, vlrSaudeTit, infoDepSaus(cpfDep, vlrSaudeDep)), infoReembMeds(indOrgReemb, cnpjOper, regAns, detReembTits(nrInsc, vlrReemb, vlrReembAnt), infoReembDeps(cpfBenef, detReembDeps(nrInsc, vlrReemb, vlrReembAnt))), dtLaudo), cpfBenef)"
dadosRetornoS5002 = fonteRetornoS5002.busca(criterio : filtro, campos: campos)

if (dadosRetornoS5002 && dadosRetornoS5002.size() > 0) {
  dadosRetornoS5002 = dadosRetornoS5002.groupBy {
    it.ideTrabalhador.cpfBenef + "_" + it.ideEvento.perApur
  }.collect { chave, listaEventos ->
    listaEventos.max { it.id ?: 0 } ?: listaEventos.last()
  }
}

dadosRetornoS5002Retificacoes = getDadosRetificacao(anobase + 1, selecaoPessoa, campos)

List rendimentos = [], listaCamposProcesso = [];
Map processosSuspensos = [:]

Map<String, Object> recibosValidos = [:]

dadosRetornoS5002.each{ el ->
  println el
  def dmDevs = asList(el.ideTrabalhador?.dmDevs)
  for (dm in dmDevs) {
    if (!dm) continue;
    String chaveRecibo = el.ideTrabalhador.cpfBenef.toString() + "_" + (dm.ideDmDev ?: dm.perRef) + "_" + (dm.codCateg ?: "")+"_" + (el.ideEvento.perApur ?: "")
    
    recibosValidos.put(chaveRecibo, [
      evento: el,
      dmDev: dm,
      natureza : dm.totApurMens ? dm.totApurMens[0].crMen : el.ideTrabalhador.infoIrComplems.collectMany{ asList(it.infoIrcrs) }.find{ it.tpCr }?.tpCr
    ])
  }
}

//Criada ordenação para que totApurMens de natureza 1889 (RRA) sejam analisados depois das demais naturezas (0561, 0533, 0588)
recibosValidos = recibosValidos.sort { a, b ->
  (a.value.natureza ?: '') <=> (b.value.natureza ?: '')
}

List eventosProcessadosInfo = []
List eventosProcessadosDep13 = []

recibosValidos.each { chave, dados ->
  def el = dados.evento
  def dm = dados.dmDev
  
  def nome                         = Commons.getDscDominioPessoas(configuracaoPessoas, el.ideTrabalhador.cpfBenef)
  def cpf                          = Commons.formataCpf(el.ideTrabalhador.cpfBenef)
  def dataPagamento                = dm.dtPgto ? Commons.paraData(dm.dtPgto) : Commons.paraData(el.ideEvento.perApur)
  def competencia                  = Datas.formatar(dataPagamento, 'MM/yyyy')
  def empregador                   = dadosEmpregador.nome
  def dataGeracao                  = Datas.hoje().formatar('dd/MM/yyyy')
  def anoCalendario                = anobase
  def anoExercicio                 = anobase + 1
  def cnpjEntidade                 = dadosEmpregador.cnpj
  def cnpjEntidadeFormatado        = Commons.formataCnpj(dadosEmpregador.cnpj)
  def nomeEntidade                 = dadosEmpregador.nome
  def nomeResponsavel              = dadosEmpregador.nomeResponsavel
  def cpfResponsavel               = dadosEmpregador.cpfResponsavel
  def cpfResponsavelFormatado      = Commons.formataCpf(dadosEmpregador.cpfResponsavel)
  def codigoMatricula              = ''
  def nomeMatricula                = nome
  def cpfMatricula                 = el.ideTrabalhador.cpfBenef
  def cpfMatriculaFormatado        = cpf
  
  def infoIrComplems = asList(el.ideTrabalhador?.infoIrComplems)
  def infoIrComplemsRetificado = asList(dadosRetornoS5002Retificacoes.find{ r -> r.perAnt?.perRefAjuste == el.ideEvento.perApur &&
    r.cpfBenef == el.ideTrabalhador.cpfBenef &&
    r.ideEmpregador.nrInsc == el.ideEmpregador.nrInsc}?.infoIrComplems ?: [])
  
  if (infoIrComplemsRetificado.size() > 0 ) {
    /* * INCIDENTE (FIXADO PARA A FOLHA):
* O bypass agora recria os campos explicitamente. Isso evita o comando `.each`
* que causa crash em objetos dinâmicos da Folha, enquanto continua
* omitindo o 'perAnt' para forçar a leitura da retificação!
*/
    infoIrComplems = infoIrComplemsRetificado.collect { comp ->
      return [
        ideDeps: comp.ideDeps,
        infoIrcrs: comp.infoIrcrs,
        planSaudes: comp.planSaudes,
        infoReembMeds: comp.infoReembMeds,
        dtLaudo: comp.dtLaudo
      ]
    }
  }
  
  boolean extractInfoComplem = false
  def elId = el.id ?: el.eventoId
  if (!eventosProcessadosInfo.contains(elId)) {
    extractInfoComplem = true
    eventosProcessadosInfo.add(elId)
  }
  
  if (extractInfoComplem) {
    acumularProcessosSuspensosS5002(processosSuspensos, cpfMatricula, infoIrComplems)
  }
  
  def valorDeducao13Prev = getValorPrevidenciaPrivadaDetalhes(infoIrComplems).collect{it.vlrDedPc13 ?: 0.0}.sum() ?: 0.0
  
  boolean isFirstCrMen = true
  boolean aplicouDescontoDep13 = false
  
  // FIX CRUCIAL: Agora lemos os valores mensais direto do próprio dmDev!
  // Isso resolve tanto o sumiço do plano de saúde quanto o do 13º Salário
  def totaisMensais = asList(dm.totApurMens)
  
  /*def totaisMensais = []
if (extractInfoComplem) {
// Busca a tag correta e oficial do eSocial S-5002 para total de impostos (férias + mensal unificadas)
totaisMensais = asList(el.ideTrabalhador?.totInfoIr?.consolidApurMens)
if (totaisMensais.isEmpty()) {
totaisMensais = asList(dm.totApurMens)
}
}*/
  
  if (totaisMensais.isEmpty() && infoIrComplems && infoIrComplems.size() > 0 && extractInfoComplem) {
    
    String crFallback = infoIrComplems.collectMany{ asList(it.infoIrcrs) }.find{ it.tpCr }?.tpCr ?: '056100'
    String naturezaRendimento = crFallback.take(4)
    def pessoaCpfNatureza = el.ideTrabalhador.cpfBenef + "" + naturezaRendimento
    
    if (naturezaRendimento != '1889'){
      rendimentos.add([
        competencia : competencia,
        dataGeracao : dataGeracao,
        anoCalendario : anoCalendario,
        anoExercicio : anoExercicio,
        cnpjEntidade : cnpjEntidade,
        cnpjEntidadeFormatado : cnpjEntidadeFormatado,
        nomeEntidade : nomeEntidade,
        nomeResponsavel : nomeResponsavel,
        cpfResponsavel : cpfResponsavel,
        pessoaCpfNatureza : pessoaCpfNatureza,
        cpfResponsavelFormatado : cpfResponsavelFormatado,
        codigoMatricula : codigoMatricula,
        nomeMatricula : nomeMatricula,
        cpfMatricula : cpfMatricula,
        cpfMatriculaFormatado : cpfMatriculaFormatado,
        codigoNatureza : naturezaRendimento,
        descricaoNatureza : Commons.getDescricaoNatureza(naturezaRendimento),
        cpo0301 : 0.0,
        cpo0302 : 0.0,
        cpo0303 : getValorPrevidenciaPrivada(infoIrComplems),
        cpo0304 : getValorPensaoAlimenticia(infoIrComplems, ['11','13','14','79']),
        cpo0305 : 0.0,
        cpo0401 : 0.0,
        cpo0402 : 0.0,
        cpo0403 : 0.0,
        cpo0404 : 0.0,
        cpo0405 : 0.0,
        cpo0406 : 0.0,
        cpo0407 : 0.0,
        cpo0408 : 0.0,
        cpo0409 : 0.0,
        cpo0501 : 0.0,
        cpo0502 : 0.0,
        cpo0503 : 0.0,
        outrosRendimentosIsentos : '',
        valorAbonoParaSoma : 0.0,
        cpo0409Desc : '',
        despesasPlanoSaude : getDespesasPlanosSaude(infoIrComplems),
        reembolsoPlanoSaude : getReembolsosPlanosSaude(infoIrComplems),
        beneficiariosPensaoAlimenticia : getPensaoAlimenticia(infoIrComplems),
        informacoesAdvogados : getInformacoesAdvogados([dm]),
        previdenciaPrivadaDetalhes: getValorPrevidenciaPrivadaDetalhes(infoIrComplems),
        listaCamposProcesso : []
      ])
    } else {
      //FOL-82259 - Tratar RRA sem totApurMens
      def infoRRA = getInfoRRA(asList(el.ideTrabalhador?.dmDevs))
      def infoIrs = asList(dm.infoIrs)
      
      def vlrRendTribRRA = Commons.getValor(infoIrs.find{ it.tpInfoIr in ['70', '71'] }?.valor)
      def vlrIrrfRRA = Commons.getValor(infoIrs.find{ it.tpInfoIr == '75' }?.valor)
      def vlrIndenizacao = Commons.getValor(infoIrs.find{ it.tpInfoIr == '74' }?.valor)
      def vlrMolestiaGrave = Commons.getValor(infoIrs.find{ it.tpInfoIr == '76' }?.valor)
      def vlrOutrasIsencoes = Commons.getValor(infoIrs.find{ it.tpInfoIr == '79' }?.valor)
      def descOutrasIsencoes = infoIrs.find{ it.tpInfoIr == '79' }?.descRendimento ?: 'Outras Isenções'
      
      if (!rendimentos.any { it.cpfMatricula == cpfMatricula }) {
        rendimentos.add([
          competencia : competencia, dataGeracao : dataGeracao, anoCalendario : anoCalendario,
          anoExercicio : anoExercicio, cnpjEntidade : cnpjEntidade, cnpjEntidadeFormatado : cnpjEntidadeFormatado,
          nomeEntidade : nomeEntidade, nomeResponsavel : nomeResponsavel, cpfResponsavel : cpfResponsavel,
          pessoaCpfNatureza : pessoaCpfNatureza, cpfResponsavelFormatado : cpfResponsavelFormatado,
          codigoMatricula : codigoMatricula, nomeMatricula : nomeMatricula, cpfMatricula : cpfMatricula,
          cpfMatriculaFormatado : cpfMatriculaFormatado, codigoNatureza : '1889',
          descricaoNatureza : Commons.getDescricaoNatureza('1889') ?: '',
          cpo0301 : 0.0, cpo0302 : 0.0, cpo0303 : 0.0, cpo0304 : 0.0, cpo0305 : 0.0,
          cpo0401 : 0.0, cpo0402 : 0.0, cpo0403 : 0.0, cpo0404 : 0.0, cpo0405 : 0.0,
          cpo0406 : 0.0,
          cpo0407 : vlrIndenizacao,
          cpo0408 : 0.0,
          cpo0409 : vlrOutrasIsencoes,
          cpo0501 : 0.0,
          cpo0502 : 0.0,
          cpo0503 : 0.0,
          outrosRendimentosIsentos : descOutrasIsencoes,
          valorAbonoParaSoma : 0.0,
          cpo0409Desc : descOutrasIsencoes,
          despesasPlanoSaude : [], reembolsoPlanoSaude : [],
          beneficiariosPensaoAlimenticia : [], informacoesAdvogados : [], previdenciaPrivadaDetalhes: [],
          listaCamposProcesso : []
        ])
      }
      
      listaCamposProcesso.add([
        anoCalendario : anoCalendario,
        cpfMatricula : cpfMatricula,
        cpo0601: vlrRendTribRRA ?: 0.0,
        cpo0602: 0.0,
        cpo0603: 0.0,
        cpo0604: getValorPensaoAlimenticia(infoIrComplems, ['18']),
        cpo0605: vlrIrrfRRA ?: 0.0,
        cpo0606: vlrMolestiaGrave ?: 0.0,
        quantidadeMeses: getValor(infoRRA?.qtdMesesRRA),
        numeroProcessoRRA: infoRRA?.nrProcRRA ?: '',
        naturezaRendimentoRRA: '1889',
        descontoPorDependente: 0.0
      ])
    }
  }
  
  for(rendimento in totaisMensais){
    String naturezaRendimento = rendimento.crMen.take(4)
    
    def pessoaCpfNatureza = el.ideTrabalhador.cpfBenef + "" + naturezaRendimento
    
    def valorAbono = getValor(rendimento.vlrAbonoPec)
    def descricaoIsentos = rendimento.descRendimento ?: ''
    
    def infoIrs = asList(dm.infoIrs)
    def somaAjudaCustoIrs = infoIrs.findAll{ it.tpInfoIr == '73' }.sum(0.0, { getValor(it.valor) })
    def somaDiariasIrs = infoIrs.findAll{ it.tpInfoIr == '72' }.sum(0.0, { getValor(it.valor) })
    // Usa o totalizador. Só usa o detalhamento se o totalizador for zero, aplicando isFirstCrMen para evitar duplicidade em recibos com múltiplas naturezas.
    def valAjudaCusto = getValor(rendimento.vlrAjudaCusto) > 0 ? getValor(rendimento.vlrAjudaCusto) : (isFirstCrMen ? somaAjudaCustoIrs : 0.0)
    def valDiarias = getValor(rendimento.vlrDiarias) > 0 ? getValor(rendimento.vlrDiarias) : (isFirstCrMen ? somaDiariasIrs : 0.0)
    
    //FOL-82132 Calcular o desconto de dependente do 13º - Evitar desconto indevido
    double descontoDep13 = 0.0
    if (getValor(rendimento.vlrRendTrib13) > 0) {
      String chaveDep13 = elId + "_" + naturezaRendimento
      if (!eventosProcessadosDep13.contains(chaveDep13)) {
        descontoDep13 = getDescontoPorDependentes(infoIrComplems, getValor(rendimento.vlrRendTrib13))
        eventosProcessadosDep13.add(chaveDep13)
      }
    }
    
    if (naturezaRendimento != '1889'){
      rendimentos.add([
        competencia : competencia,
        dataGeracao : dataGeracao,
        anoCalendario : anoCalendario,
        anoExercicio : anoExercicio,
        cnpjEntidade : cnpjEntidade,
        cnpjEntidadeFormatado : cnpjEntidadeFormatado,
        nomeEntidade : nomeEntidade,
        nomeResponsavel : nomeResponsavel,
        cpfResponsavel : cpfResponsavel,
        pessoaCpfNatureza : pessoaCpfNatureza,
        cpfResponsavelFormatado : cpfResponsavelFormatado,
        codigoMatricula : codigoMatricula,
        nomeMatricula : nomeMatricula,
        cpfMatricula : cpfMatricula,
        cpfMatriculaFormatado : cpfMatriculaFormatado,
        codigoNatureza : naturezaRendimento,
        descricaoNatureza : Commons.getDescricaoNatureza(naturezaRendimento),
        cpo0301 : getValor(rendimento.vlrRendTrib),
        cpo0302 : getValor(rendimento.vlrPrevOficial),
        
        cpo0303 : (isFirstCrMen && extractInfoComplem) ? getValorPrevidenciaPrivada(infoIrComplems) : 0.0,
        cpo0304 : (isFirstCrMen && extractInfoComplem) ? getValorPensaoAlimenticia(infoIrComplems, ['11','13','14','79']) : 0.0,
        
        cpo0305 : getValor(rendimento.vlrCrMen),
        cpo0401 : getValor(rendimento.vlrParcIsenta65),
        cpo0402 : getValor(rendimento.vlrParcIsenta65Dec),
        //cpo0403 : getValor(rendimento.vlrDiarias) + getValor(rendimento.vlrAjudaCusto),
        cpo0403 : valDiarias + valAjudaCusto,
        cpo0404 : getValor(rendimento.vlrRendMoleGrave) + getValor(rendimento.vlrRendMoleGrave13),
        cpo0405 : getValor('0'),
        cpo0406 : getValor('0'),
        cpo0407 : getValor(rendimento.vlrIndResContrato),
        cpo0408 : getValor(rendimento.vlrJurosMora),
        cpo0409 : getValor(rendimento.vlrIsenOutros) + getValor(rendimento.vlrBolsaMedico) + valorAbono,
        cpo0501 : getValor(rendimento.vlrRendTrib13) -
        getValor(rendimento.vlrPrevOficial13) -
        getValor(rendimento.vlrCr13Men) -
        descontoDep13 -
        ((isFirstCrMen && extractInfoComplem) ? getValorPensaoAlimenticia(infoIrComplems, ['12']) : 0.0) -
        ((isFirstCrMen && extractInfoComplem) ? valorDeducao13Prev : 0.0),
        cpo0502 : getValor(rendimento.vlrCr13Men),
        cpo0503 : getValor('0'),
        
        outrosRendimentosIsentos : descricaoIsentos,
        valorAbonoParaSoma : valorAbono,
        cpo0409Desc : rendimento.descRendimento?:'',
        
        despesasPlanoSaude : (isFirstCrMen && extractInfoComplem) ? getDespesasPlanosSaude(infoIrComplems) : [],
        reembolsoPlanoSaude : (isFirstCrMen && extractInfoComplem) ? getReembolsosPlanosSaude(infoIrComplems) : [],
        beneficiariosPensaoAlimenticia : (isFirstCrMen && extractInfoComplem) ? getPensaoAlimenticia(infoIrComplems) : [],
        informacoesAdvogados : isFirstCrMen ? getInformacoesAdvogados([dm]) : [],
        previdenciaPrivadaDetalhes: (isFirstCrMen && extractInfoComplem) ? getValorPrevidenciaPrivadaDetalhes(infoIrComplems) : [],
        
        listaCamposProcesso : [],
      ])
      
      isFirstCrMen = false
      
    } else {
      def infoRRA = getInfoRRA(asList(el.ideTrabalhador?.dmDevs))
      
      rendimentos.add([
        competencia : competencia, dataGeracao : dataGeracao, anoCalendario : anoCalendario,
        anoExercicio : anoExercicio, cnpjEntidade : cnpjEntidade, cnpjEntidadeFormatado : cnpjEntidadeFormatado,
        nomeEntidade : nomeEntidade, nomeResponsavel : nomeResponsavel, cpfResponsavel : cpfResponsavel,
        pessoaCpfNatureza : pessoaCpfNatureza, cpfResponsavelFormatado : cpfResponsavelFormatado,
        codigoMatricula : codigoMatricula, nomeMatricula : nomeMatricula, cpfMatricula : cpfMatricula,
        cpfMatriculaFormatado : cpfMatriculaFormatado, codigoNatureza : '1889',
        descricaoNatureza : Commons.getDescricaoNatureza('1889'),
        cpo0301 : 0.0, cpo0302 : 0.0, cpo0303 : 0.0, cpo0304 : 0.0, cpo0305 : 0.0,
        cpo0401 : 0.0, cpo0402 : 0.0, cpo0403 : 0.0, cpo0404 : 0.0, cpo0405 : 0.0,
        cpo0406 : 0.0, cpo0407 : 0.0, cpo0408 : 0.0, cpo0409 : 0.0, cpo0501 : 0.0,
        cpo0502 : 0.0, cpo0503 : 0.0, outrosRendimentosIsentos : '', valorAbonoParaSoma : 0.0,
        cpo0409Desc : '', despesasPlanoSaude : [], reembolsoPlanoSaude : [],
        beneficiariosPensaoAlimenticia : [], informacoesAdvogados : [], previdenciaPrivadaDetalhes: [],
        listaCamposProcesso : []
      ])
      
      listaCamposProcesso.add([
        anoCalendario : anoCalendario,
        cpfMatricula : cpfMatricula,
        cpo0601: getValor(rendimento.vlrRendTrib),
        cpo0602: 0.0,
        cpo0603: getValor(rendimento.vlrPrevOficial),
        cpo0604: getValorPensaoAlimenticia(infoIrComplems, ['18']),
        cpo0605: getValor(rendimento.vlrCrMen),
        cpo0606: getValor(rendimento.vlrDiarias) + getValor(rendimento.vlrAjudaCusto),
        quantidadeMeses: getValor(infoRRA?.qtdMesesRRA),
        numeroProcessoRRA: infoRRA?.nrProcRRA ?: '',
        naturezaRendimentoRRA: '1889',
        descontoPorDependente: 0.0
      ])
    }
  }
}

rendimentos.addAll(getRendimentosProcessoTrabalhista(anobase, selecaoPessoa, dadosEmpregador, configuracaoPessoas, rendimentos, listaCamposProcesso, processosSuspensos))

rendimentos.addAll(getLinhasProcessosSuspensos(processosSuspensos, anobase, dadosEmpregador, configuracaoPessoas))

def getEventosAceitos(String prefixo, def anobase) {
  // S-2501: a vigência do evento é o período de apuração do pagamento (ideProc.perApurPgto), e não a data de envio,
  // que pode ser anterior ao ano base (o prazo mínimo de entrega começa no mês anterior) ou bem posterior a ele.
  // A vigência nem sempre cai no dia 1, por isso o filtro é por faixa.
  // S-3500: sem filtro de data, porque a exclusão pode ser feita em qualquer ano; o S-2501 excluído é identificado pelo recibo.
  def criterio = "descricaoConfiguracaoEvento like '${prefixo}%' and situacaoEsocial = 'SUCESSO'"
  if (prefixo == 'S-2501') {
    criterio += " and vigencia >= '${anobase}-01-01T00:00:00' and vigencia < '${anobase + 1}-01-01T00:00:00'"
  }
  return fonteEventosEnviados.busca(criterio: criterio.toString(), campos: "id, recibo, dataEnvio, vigencia, descricaoConfiguracaoEvento, conteudo").collect { it }
}

def getEvt(evento, String tag) {
  def conteudo = evento?.conteudo
  return conteudo?."${tag}" ?: conteudo?.eSocial?."${tag}"
}

// No conteudo, os campos que são atributos no XML do leiaute (S-1.3) vêm com o prefixo "@" (ex.: @cpfTrab, @tpCR, @vrCR)
def getCampo(objeto, String nome) {
  if (objeto == null) return null
  def valor = objeto."@${nome}"
  return valor != null ? valor : objeto."${nome}"
}

def getValorCampo(objeto, String nome) {
  return getValor(getCampo(objeto, nome)?.toString())
}

def getTrabalhadoresS2501(def anobase, def cpfsSelecao, String raizCnpj) {
  String perIni = "${anobase}-01".toString()
  String perFim = "${anobase}-12".toString()
  
  def recibosExcluidos = getEventosAceitos('S-3500', anobase)
  .collect { getCampo(getEvt(it, 'evtExcProcTrab'), 'infoExclusao') }
  .findAll { getCampo(it, 'tpEvento')?.toString() == 'S-2501' && getCampo(it, 'nrRecEvt') }
  .collect { getCampo(it, 'nrRecEvt').toString() }
  .unique()
  
  def eventos = getEventosAceitos('S-2501', anobase).findAll { ev ->
    def evt = getEvt(ev, 'evtContProc')
    String perApurPgto = getCampo(getCampo(evt, 'ideProc'), 'perApurPgto')?.toString()
    evt && perApurPgto &&
      getCampo(getCampo(evt, 'ideEmpregador'), 'nrInsc')?.toString()?.take(8) == raizCnpj &&
      perApurPgto >= perIni && perApurPgto <= perFim
  }
  
  // Versão vigente por processo + período + sequencial (e não por CPF, para não manter CPF retirado na retificação).
  // A exclusão (S-3500) é aplicada sobre a versão vigente, para que excluir o retificador não traga o original de volta.
  eventos = eventos.groupBy { ev ->
    def proc = getCampo(getEvt(ev, 'evtContProc'), 'ideProc')
    "${getCampo(proc, 'nrProcTrab')}|${getCampo(proc, 'perApurPgto')}|${getCampo(proc, 'ideSeqProc') ?: ''}".toString()
  }.collect { chave, lista -> lista.max { it.dataEnvio } }
  .findAll { !recibosExcluidos.contains(it.recibo?.toString()) }
  
  List trabalhadores = []
  eventos.each { ev ->
    def evt = getEvt(ev, 'evtContProc')
    asList(getCampo(evt, 'ideTrab')).each { trab ->
      if (!trab) return
      if (cpfsSelecao && !cpfsSelecao.contains(getCampo(trab, 'cpfTrab')?.toString())) return
      trabalhadores << [eventoId: ev.id, recibo: ev.recibo, proc: getCampo(evt, 'ideProc'), trab: trab]
    }
  }
  return trabalhadores
}

def getValorPensaoProcesso(infoCRIRRF, List tipos) {
  return asList(getCampo(infoCRIRRF, 'penAlim')).findAll { tipos.contains(getCampo(it, 'tpRend')?.toString()) }.sum(0.0, { getValorCampo(it, 'vlrPensao') })
}

def getValorDeducaoDependentesProcesso(infoCRIRRF, List tipos) {
  return asList(getCampo(infoCRIRRF, 'dedDepen')).findAll { tipos.contains(getCampo(it, 'tpRend')?.toString()) }.sum(0.0, { getValorCampo(it, 'vlrDeducao') })
}

def getPensaoAlimenticiaProcesso(infoCRIRRF) {
  List pensoes = []
  for (penAlim in asList(getCampo(infoCRIRRF, 'penAlim'))) {
    if (!penAlim) continue;
    String tpRend = getCampo(penAlim, 'tpRend')?.toString()
    String cpfDep = getCampo(penAlim, 'cpfDep')?.toString()
    def vlrPensao = getValorCampo(penAlim, 'vlrPensao')
    def dadosPensionista = getNomeDatasNascimentoByCpf(cpfDep)
    pensoes.add([
      titulo : "BENEFICIÁRIOS DE PENSÃO ALIMENTÍCIA",
      itens : [[
        cpf : cpfDep,
        nascimento : dadosPensionista.dataNascimento,
        nome : dadosPensionista.nome,
        tpRend : tpRend,
        valor : ['11','13','14','79'].contains(tpRend) ? vlrPensao : 0.0,
        valorDecimo : ['12'].contains(tpRend) ? vlrPensao : 0.0,
        valorRra : ['18'].contains(tpRend) ? vlrPensao : 0.0
      ]]
    ])
  }
  return pensoes
}

def getInformacoesAdvogadosProcesso(String nrProcTrab, infoRRA) {
  def ideAdvs = asList(getCampo(infoRRA, 'ideAdv')).findAll { getCampo(it, 'nrInsc') }
  if (ideAdvs.size() <= 0) return []
  
  List items = []
  for (ideAdv in ideAdvs) {
    String nrInsc = getCampo(ideAdv, 'nrInsc').toString()
    items.add([
      processo : nrProcTrab,
      cpfcnpj : nrInsc,
      nome : nrInsc.size() == 11 ? getNomeByCpf(nrInsc) : getRazaoByCnpj(nrInsc)
    ])
  }
  return [[titulo : nrProcTrab + ' - ' + (getCampo(infoRRA, 'descRRA') ?: ''), itens : items]]
}

def getRendimentosProcessoTrabalhista(def anobase, def cpfsSelecao, def dadosEmpregador, def configuracaoPessoas, List rendimentosPagamento, List listaCamposProcesso, Map processosSuspensos) {
  List rendimentosProcesso = []
  List informacoesComplementaresRra = []
  
  def trabalhadores = getTrabalhadoresS2501(anobase, cpfsSelecao, dadosEmpregador.cnpj.take(8))
  
  for (registro in trabalhadores) {
    def trab = registro.trab
    def proc = registro.proc
    String cpfTrab = getCampo(trab, 'cpfTrab').toString()
    String nrProcTrab = getCampo(proc, 'nrProcTrab')?.toString() ?: ''
    String perApurPgto = getCampo(proc, 'perApurPgto').toString()
    
    // O S-2501 não traz o nome, e o trabalhador do processo pode não estar no domínio de pessoas
    def nome = Commons.getDscDominioPessoas(configuracaoPessoas, cpfTrab) ?: getNomeByCpf(cpfTrab)
    
    def identificacao = [
      competencia : perApurPgto.substring(5, 7) + '/' + perApurPgto.take(4),
      dataGeracao : Datas.hoje().formatar('dd/MM/yyyy'),
      anoCalendario : anobase,
      anoExercicio : anobase + 1,
      cnpjEntidade : dadosEmpregador.cnpj,
      cnpjEntidadeFormatado : Commons.formataCnpj(dadosEmpregador.cnpj),
      nomeEntidade : dadosEmpregador.nome,
      nomeResponsavel : dadosEmpregador.nomeResponsavel,
      cpfResponsavel : dadosEmpregador.cpfResponsavel,
      cpfResponsavelFormatado : Commons.formataCpf(dadosEmpregador.cpfResponsavel),
      codigoMatricula : '',
      nomeMatricula : nome,
      cpfMatricula : cpfTrab,
      cpfMatriculaFormatado : Commons.formataCpf(cpfTrab)
    ]
    
    for (infoCRIRRF in asList(getCampo(trab, 'infoCRIRRF'))) {
      if (!getCampo(infoCRIRRF, 'tpCR')) continue;
      
      String naturezaRendimento = getCampo(infoCRIRRF, 'tpCR').toString().take(4)
      def infoIR = getCampo(infoCRIRRF, 'infoIR')
      def rendIsen0561 = getCampo(infoIR, 'rendIsen0561')
      def infoRRA = getCampo(infoCRIRRF, 'infoRRA')
      
      // Exigibilidade suspensa do S-2501 (RF011), na natureza do código de receita
      asList(getCampo(infoCRIRRF, 'infoProcRet')).each { infoProcRet ->
        if (!infoProcRet) return
        acumularProcessoSuspenso(processosSuspensos, cpfTrab, naturezaRendimento, normalizarProcessoSuspensoS2501(infoProcRet))
      }
      
      def linha = identificacao + [
        pessoaCpfNatureza : cpfTrab + naturezaRendimento,
        codigoNatureza : naturezaRendimento,
        descricaoNatureza : Commons.getDescricaoNatureza(naturezaRendimento) ?: '',
        cpo0301 : 0.0, cpo0302 : 0.0, cpo0303 : 0.0, cpo0304 : 0.0, cpo0305 : 0.0,
        cpo0401 : 0.0, cpo0402 : 0.0, cpo0403 : 0.0, cpo0404 : 0.0, cpo0405 : 0.0,
        cpo0406 : 0.0, cpo0407 : 0.0, cpo0408 : 0.0, cpo0409 : 0.0, cpo0501 : 0.0,
        cpo0502 : 0.0, cpo0503 : 0.0, outrosRendimentosIsentos : '', valorAbonoParaSoma : 0.0,
        cpo0409Desc : '', despesasPlanoSaude : [], reembolsoPlanoSaude : [],
        beneficiariosPensaoAlimenticia : [], informacoesAdvogados : [], previdenciaPrivadaDetalhes : [],
        listaCamposProcesso : []
      ]
      
      if (naturezaRendimento != '1889') {
        def valorAbono = getValorCampo(rendIsen0561, 'vlrAbonoPec')
        def descricaoIsentos = getCampo(infoIR, 'descIsenNTrib')?.toString() ?: ''
        
        // 5.1 não fica negativo, como no componente do Minha Folha
        def calcCpo0501 = getValorCampo(infoIR, 'vrRendTrib13') -
          getValorCampo(infoIR, 'vrPrevOficial13') -
          getValorCampo(infoCRIRRF, 'vrCR13') -
          getValorDeducaoDependentesProcesso(infoCRIRRF, ['12']) -
          getValorPensaoProcesso(infoCRIRRF, ['12'])
        calcCpo0501 = calcCpo0501 > 0 ? calcCpo0501 : 0.0
        
        rendimentosProcesso.add(linha + [
          cpo0301 : getValorCampo(infoIR, 'vrRendTrib'),
          cpo0302 : getValorCampo(infoIR, 'vrPrevOficial'),
          cpo0304 : getValorPensaoProcesso(infoCRIRRF, ['11','13','14','79']),
          cpo0305 : getValorCampo(infoCRIRRF, 'vrCR'),
          cpo0401 : getValorCampo(infoIR, 'vrRendIsen65'),
          cpo0402 : getValorCampo(infoIR, 'vrRendIsen65Dec'),
          cpo0403 : getValorCampo(rendIsen0561, 'vlrDiarias') + getValorCampo(rendIsen0561, 'vlrAjudaCusto'),
          cpo0404 : getValorCampo(infoIR, 'vrRendMoleGrave') + getValorCampo(infoIR, 'vrRendMoleGrave13'),
          cpo0407 : (getValorCampo(rendIsen0561, 'vlrIndResContrato') ?: getValorCampo(rendIsen0561, 'vlrResContrato')),
          cpo0408 : getValorCampo(infoIR, 'vrJurosMora') + getValorCampo(infoIR, 'vrJurosMora13'),
          cpo0409 : getValorCampo(infoIR, 'vrRendIsenNTrib') + valorAbono + getValorCampo(rendIsen0561, 'vlrAuxMoradia'),
          cpo0501 : calcCpo0501,
          cpo0502 : getValorCampo(infoCRIRRF, 'vrCR13'),
          outrosRendimentosIsentos : descricaoIsentos,
          valorAbonoParaSoma : valorAbono,
          cpo0409Desc : descricaoIsentos,
          beneficiariosPensaoAlimenticia : getPensaoAlimenticiaProcesso(infoCRIRRF)
        ])
      } else {
        // Linha zerada garante o comprovante do CPF; os valores vão para o quadro 6
        def linhaRra = linha
        rendimentosProcesso.add(linhaRra)
        
        informacoesComplementaresRra.add([
          cpfMatricula : cpfTrab,
          linhaRra : linhaRra,
          beneficiariosPensaoAlimenticia : getPensaoAlimenticiaProcesso(infoCRIRRF),
          informacoesAdvogados : getInformacoesAdvogadosProcesso(nrProcTrab, infoRRA)
        ])
        
        listaCamposProcesso.add([
          anoCalendario : anobase,
          cpfMatricula : cpfTrab,
          cpo0601: getValorCampo(infoIR, 'vrRendTrib') + getValorCampo(infoIR, 'vrRendTrib13'),
          cpo0602: getValorCampo(getCampo(infoRRA, 'despProcJud'), 'vlrDespCustas') + getValorCampo(getCampo(infoRRA, 'despProcJud'), 'vlrDespAdvogados'),
          cpo0603: getValorCampo(infoIR, 'vrPrevOficial') + getValorCampo(infoIR, 'vrPrevOficial13'),
          cpo0604: getValorPensaoProcesso(infoCRIRRF, ['18']),
          cpo0605: getValorCampo(infoCRIRRF, 'vrCR') + getValorCampo(infoCRIRRF, 'vrCR13'),
          cpo0606: getValorCampo(infoIR, 'vrRendMoleGrave') + getValorCampo(infoIR, 'vrRendMoleGrave13'),
          quantidadeMeses: getValorCampo(infoRRA, 'qtdMesesRRA'),
          numeroProcessoRRA: nrProcTrab,
          naturezaRendimentoRRA: '1889',
          descontoPorDependente: 0.0
        ])
      }
    }
  }
  
  // Pensão e advogados do RRA ficam no comprovante de outra natureza do CPF, quando existir, como no S-5002:
  // o comprovante 1889 sem valores nos quadros 3 a 5 não é emitido quando o CPF tem outra natureza (RN009)
  def todasLinhas = rendimentosPagamento + rendimentosProcesso
  for (info in informacoesComplementaresRra) {
    def destino = todasLinhas.find { it.cpfMatricula == info.cpfMatricula && it.codigoNatureza != '1889' } ?: info.linhaRra
    destino.beneficiariosPensaoAlimenticia = (destino.beneficiariosPensaoAlimenticia ?: []) + info.beneficiariosPensaoAlimenticia
    destino.informacoesAdvogados = (destino.informacoesAdvogados ?: []) + info.informacoesAdvogados
  }
  
  return rendimentosProcesso
}


// S-5002 (infoIrComplem.infoIRCR.infoProcRet). O ajuste de período anterior já vem aplicado (RN003); o perAnt não é somado de novo
def acumularProcessosSuspensosS5002(Map processosSuspensos, String cpf, infoIrComplems) {
  for (infoIrComplem in asList(infoIrComplems)) {
    if (infoIrComplem?.perAnt?.perRefAjuste) continue;
    for (infoIrcr in asList(infoIrComplem?.infoIrcrs)) {
      if (!infoIrcr?.tpCr) continue;
      String natureza = infoIrcr.tpCr.toString().take(4)
      for (infoProcRet in asList(infoIrcr.infoProcRets)) {
        if (!infoProcRet) continue;
        acumularProcessoSuspenso(processosSuspensos, cpf, natureza, normalizarProcessoSuspensoS5002(infoProcRet))
      }
    }
  }
}

def normalizarProcessoSuspensoS5002(infoProcRet) {
  return [
    tpProcRet : infoProcRet.tpProcRet?.toString(),
    nrProcRet : infoProcRet.nrProcRet?.toString(),
    codSusp : infoProcRet.codSusp?.toString(),
    valores : asList(infoProcRet.infoValores).findAll { it }.collect { infoValores ->
      [
        indApuracao : infoValores.indApuracao?.toString(),
        vlrRendSusp : getValor(infoValores.vlrRendSusp?.toString()),
        vlrNRetido : getValor(infoValores.vlrNRetido?.toString()),
        vlrDepJud : getValor(infoValores.vlrDepJud?.toString()),
        vlrCmpAnoCal : getValor(infoValores.vlrCmpAnoCal?.toString()),
        vlrCmpAnoAnt : getValor(infoValores.vlrCmpAnoAnt?.toString()),
        deducoes : asList(infoValores.dedSusp).findAll { it }.collect { dedSusp ->
          [
            indTpDeducao : dedSusp.indTpDeducao?.toString(),
            cnpjEntidade : dedSusp.cnpjEntidPc?.toString() ?: '',
            valor : getValor(dedSusp.vlrDedSusp?.toString()),
            beneficiarios : asList(dedSusp.benefPens).findAll { it }.collect { benefPen ->
              [cpf : benefPen.cpfDep?.toString(), valor : getValor(benefPen.vlrDepenSusp?.toString())]
            }
          ]
        }
      ]
    }
  ]
}

// S-2501 (ideTrab.infoCRIRRF.infoProcRet), com os nomes do leiaute
def normalizarProcessoSuspensoS2501(infoProcRet) {
  return [
    tpProcRet : getCampo(infoProcRet, 'tpProcRet')?.toString(),
    nrProcRet : getCampo(infoProcRet, 'nrProcRet')?.toString(),
    codSusp : getCampo(infoProcRet, 'codSusp')?.toString(),
    valores : asList(getCampo(infoProcRet, 'infoValores')).findAll { it }.collect { infoValores ->
      [
        indApuracao : getCampo(infoValores, 'indApuracao')?.toString(),
        vlrRendSusp : getValorCampo(infoValores, 'vlrRendSusp'),
        vlrNRetido : getValorCampo(infoValores, 'vlrNRetido'),
        vlrDepJud : getValorCampo(infoValores, 'vlrDepJud'),
        vlrCmpAnoCal : getValorCampo(infoValores, 'vlrCmpAnoCal'),
        vlrCmpAnoAnt : getValorCampo(infoValores, 'vlrCmpAnoAnt'),
        deducoes : asList(getCampo(infoValores, 'dedSusp')).findAll { it }.collect { dedSusp ->
          [
            indTpDeducao : getCampo(dedSusp, 'indTpDeducao')?.toString(),
            cnpjEntidade : getCampo(dedSusp, 'cnpjEntidPC')?.toString() ?: '',
            valor : getValorCampo(dedSusp, 'vlrDedSusp'),
            beneficiarios : asList(getCampo(dedSusp, 'benefPen')).findAll { it }.collect { benefPen ->
              [cpf : getCampo(benefPen, 'cpfDep')?.toString(), valor : getValorCampo(benefPen, 'vlrDepenSusp')]
            }
          ]
        }
      ]
    }
  ]
}

// Soma por CPF, natureza, processo (tipo e número) e indicativo de apuração, juntando as duas origens (RN012)
def acumularProcessoSuspenso(Map processosSuspensos, String cpf, String natureza, Map processo) {
  String chave = cpf + '|' + natureza
  def acumulado = processosSuspensos[chave]
  if (acumulado == null) {
    acumulado = [cpf : cpf, natureza : natureza, compensacao : 0.0, previdenciaOficial : 0.0, blocos : [:]]
    processosSuspensos[chave] = acumulado
  }
  
  for (valores in processo.valores) {
    String chaveBloco = "${processo.tpProcRet}|${processo.nrProcRet}|${valores.indApuracao}".toString()
    def bloco = acumulado.blocos[chaveBloco]
    if (bloco == null) {
      bloco = [
        tipoProcesso : getDescricaoTipoProcessoSuspenso(processo.tpProcRet),
        numeroProcesso : processo.nrProcRet ?: '',
        codigoSuspensao : processo.codSusp ?: '',
        apuracao : getDescricaoApuracaoSuspensa(valores.indApuracao),
        indApuracao : valores.indApuracao ?: '',
        valorRendimentoSuspenso : 0.0,
        valorImpostoNaoRetido : 0.0,
        valorDepositoJudicial : 0.0,
        valorCompensacaoAnoCalendario : 0.0,
        valorCompensacaoAnosAnteriores : 0.0,
        deducoes : [:]
      ]
      acumulado.blocos[chaveBloco] = bloco
    }
    if (!bloco.codigoSuspensao && processo.codSusp) bloco.codigoSuspensao = processo.codSusp
    
    bloco.valorRendimentoSuspenso += valores.vlrRendSusp
    bloco.valorImpostoNaoRetido += valores.vlrNRetido
    bloco.valorDepositoJudicial += valores.vlrDepJud
    bloco.valorCompensacaoAnoCalendario += valores.vlrCmpAnoCal
    bloco.valorCompensacaoAnosAnteriores += valores.vlrCmpAnoAnt
    
    // As compensações judiciais também somam no campo 3.5, nas duas apurações (não no 5.2 nem no 6.4.5)
    acumulado.compensacao += valores.vlrCmpAnoCal + valores.vlrCmpAnoAnt
    
    for (deducao in valores.deducoes) {
      // Previdência oficial soma no campo 3.2, nas duas apurações, e não aparece no quadro 7
      if (deducao.indTpDeducao == '1') {
        acumulado.previdenciaOficial += deducao.valor
        continue
      }
      String chaveDeducao = "${deducao.indTpDeducao}|${deducao.cnpjEntidade}".toString()
      def deducaoAcumulada = bloco.deducoes[chaveDeducao]
      if (deducaoAcumulada == null) {
        deducaoAcumulada = [
          tipoDeducao : getDescricaoTipoDeducaoSuspensa(deducao.indTpDeducao),
          cnpjEntidade : deducao.cnpjEntidade ? Commons.formataCnpj(deducao.cnpjEntidade) : '',
          valor : 0.0,
          beneficiarios : [:]
        ]
        bloco.deducoes[chaveDeducao] = deducaoAcumulada
      }
      deducaoAcumulada.valor += deducao.valor
      for (beneficiario in deducao.beneficiarios) {
        if (!beneficiario.cpf) continue;
        deducaoAcumulada.beneficiarios[beneficiario.cpf] = (deducaoAcumulada.beneficiarios[beneficiario.cpf] ?: 0.0) + beneficiario.valor
      }
    }
  }
}

// Blocos do quadro 7, sem os zerados (RN012)
def getBlocosProcessosSuspensos(Map blocos) {
  List resultado = []
  blocos.values().each { bloco ->
    List deducoes = bloco.deducoes.values().findAll { it.valor > 0 }.collect { deducao ->
      [
        tipoDeducao : deducao.tipoDeducao,
        cnpjEntidade : deducao.cnpjEntidade,
        valor : arredondarSuspenso(deducao.valor),
        beneficiariosPensao : deducao.beneficiarios.findAll { cpf, valor -> valor > 0 }.collect { cpf, valor ->
          [cpf : cpf, nome : getNomeDatasNascimentoByCpf(cpf).nome, valor : arredondarSuspenso(valor)]
        }
      ]
    }
    def valores = [
      valorRendimentoSuspenso : arredondarSuspenso(bloco.valorRendimentoSuspenso),
      valorImpostoNaoRetido : arredondarSuspenso(bloco.valorImpostoNaoRetido),
      valorDepositoJudicial : arredondarSuspenso(bloco.valorDepositoJudicial),
      valorCompensacaoAnoCalendario : arredondarSuspenso(bloco.valorCompensacaoAnoCalendario),
      valorCompensacaoAnosAnteriores : arredondarSuspenso(bloco.valorCompensacaoAnosAnteriores)
    ]
    if (valores.values().every { it == 0 } && !deducoes) return
    
    resultado.add([
      tipoProcesso : bloco.tipoProcesso,
      numeroProcesso : bloco.numeroProcesso,
      codigoSuspensao : bloco.codigoSuspensao,
      apuracao : bloco.apuracao,
      indApuracao : bloco.indApuracao,
      deducoesSuspensas : deducoes
    ] + valores)
  }
  return resultado.sort { a, b -> a.numeroProcesso <=> b.numeroProcesso ?: a.indApuracao <=> b.indApuracao }
  .collect { bloco -> bloco.findAll { campo, valor -> campo != 'indApuracao' } }
}

def arredondarSuspenso(valor) {
  return Numeros.arredonda(valor ?: 0.0, 2)
}

// Uma linha por CPF e natureza, que o agrupamento soma às demais linhas do comprovante (RN006)
def getLinhasProcessosSuspensos(Map processosSuspensos, def anobase, def dadosEmpregador, def configuracaoPessoas) {
  List linhas = []
  processosSuspensos.each { chave, acumulado ->
    List blocos = getBlocosProcessosSuspensos(acumulado.blocos)
    if (!blocos && !acumulado.compensacao && !acumulado.previdenciaOficial) return
    
    String cpf = acumulado.cpf
    String natureza = acumulado.natureza
    def nome = Commons.getDscDominioPessoas(configuracaoPessoas, cpf) ?: getNomeByCpf(cpf)
    
    linhas.add([
      dataGeracao : Datas.hoje().formatar('dd/MM/yyyy'),
      anoCalendario : anobase,
      anoExercicio : anobase + 1,
      cnpjEntidade : dadosEmpregador.cnpj,
      cnpjEntidadeFormatado : Commons.formataCnpj(dadosEmpregador.cnpj),
      nomeEntidade : dadosEmpregador.nome,
      nomeResponsavel : dadosEmpregador.nomeResponsavel,
      cpfResponsavel : dadosEmpregador.cpfResponsavel,
      cpfResponsavelFormatado : Commons.formataCpf(dadosEmpregador.cpfResponsavel),
      codigoMatricula : '',
      nomeMatricula : nome,
      cpfMatricula : cpf,
      cpfMatriculaFormatado : Commons.formataCpf(cpf),
      pessoaCpfNatureza : cpf + natureza,
      codigoNatureza : natureza,
      descricaoNatureza : Commons.getDescricaoNatureza(natureza) ?: '',
      cpo0301 : 0.0, cpo0302 : acumulado.previdenciaOficial, cpo0303 : 0.0, cpo0304 : 0.0, cpo0305 : acumulado.compensacao,
      cpo0401 : 0.0, cpo0402 : 0.0, cpo0403 : 0.0, cpo0404 : 0.0, cpo0405 : 0.0,
      cpo0406 : 0.0, cpo0407 : 0.0, cpo0408 : 0.0, cpo0409 : 0.0, cpo0501 : 0.0,
      cpo0502 : 0.0, cpo0503 : 0.0, outrosRendimentosIsentos : '', valorAbonoParaSoma : 0.0,
      cpo0409Desc : '', despesasPlanoSaude : [], reembolsoPlanoSaude : [],
      beneficiariosPensaoAlimenticia : [], informacoesAdvogados : [], previdenciaPrivadaDetalhes : [],
      listaCamposProcesso : [],
      processosExigibilidadeSuspensa : blocos
    ])
  }
  return linhas
}

// Texto do quadro 7, no mesmo formato do texto da previdência complementar
def getTextoProcessosSuspensos(List processos) {
  if (!processos) return ''
  String texto = "\nPROCESSOS COM EXIGIBILIDADE SUSPENSA\n"
  processos.each { processo ->
    texto += "Processo ${processo.tipoProcesso} nº ${processo.numeroProcesso}"
    if (processo.codigoSuspensao) texto += " | Código da suspensão: ${processo.codigoSuspensao}"
    texto += " | Apuração: ${processo.apuracao}\n"
    if (processo.valorRendimentoSuspenso) texto += "Rendimentos com exigibilidade suspensa: ${processo.valorRendimentoSuspenso}\n"
    if (processo.valorImpostoNaoRetido) texto += "Imposto não retido por decisão judicial ou administrativa: ${processo.valorImpostoNaoRetido}\n"
    if (processo.valorDepositoJudicial) texto += "Depósito judicial do imposto: ${processo.valorDepositoJudicial}\n"
    if (processo.valorCompensacaoAnoCalendario) texto += "Compensação judicial do ano-calendário: ${processo.valorCompensacaoAnoCalendario}\n"
    if (processo.valorCompensacaoAnosAnteriores) texto += "Compensação judicial de anos anteriores: ${processo.valorCompensacaoAnosAnteriores}\n"
    processo.deducoesSuspensas.each { deducao ->
      texto += "Dedução com exigibilidade suspensa - ${deducao.tipoDeducao}"
      if (deducao.cnpjEntidade) texto += " (CNPJ: ${deducao.cnpjEntidade})"
      texto += ": ${deducao.valor}\n"
      deducao.beneficiariosPensao.each { b ->
        texto += "CPF: ${b.cpf} | Nome: ${b.nome} | Valor: ${b.valor}\n"
      }
    }
  }
  return texto
}

def getDescricaoTipoProcessoSuspenso(tpProcRet) {
  switch (tpProcRet?.toString()) {
    case '1': return 'Administrativo'
    case '2': return 'Judicial'
    default: return tpProcRet?.toString() ?: ''
  }
}

def getDescricaoApuracaoSuspensa(indApuracao) {
  switch (indApuracao?.toString()) {
    case '1': return 'Mensal'
    case '2': return '13º salário'
    default: return indApuracao?.toString() ?: ''
  }
}

def getDescricaoTipoDeducaoSuspensa(indTpDeducao) {
  switch (indTpDeducao?.toString()) {
    case '2': return 'Previdência privada'
    case '3': return 'Fapi'
    case '4': return 'Funpresp'
    case '5': return 'Pensão alimentícia'
    case '7': return 'Dependentes'
    default: return indTpDeducao?.toString() ?: ''
  }
}

def getDadosRetificacao(def anoExercicio, def cpfsSelecao, def strCampos){
  List retificacoes = []
  def filtro = Criterio.onde('ideEvento.perApur').igual("${anoExercicio}-01".toString())
  
  if (cpfsSelecao.size()>0){
    filtro.e('ideTrabalhador.cpfBenef').contidoEm(cpfsSelecao, [delimitador : '"'])
  }
  
  def dadosRetornoS5002Retificacao = fonteRetornoS5002.busca(criterio : filtro, campos: strCampos);
  for(r in dadosRetornoS5002Retificacao){
    def infoIrComplems = asList(r.ideTrabalhador.infoIrComplems)
    infoIrComplems = infoIrComplems.findAll{ it?.perAnt?.perRefAjuste }
    if (infoIrComplems.size() > 0){
      for(infoIrComplem in infoIrComplems){
        retificacoes.add([
          perAnt : infoIrComplem.perAnt,
          ideEmpregador : r.ideEmpregador,
          cpfBenef  : r.ideTrabalhador.cpfBenef,
          infoIrComplems : [ infoIrComplem ]
        ])
      }
    }
  }
  
  return retificacoes
}

def getRazaoByCnpj(String cnpj){
  def pessoaJuridica = fontePessoaJuridica.busca(primeiro : true, criterio: "cnpj = '${cnpj}'",campos: "razaoSocial")
  if (pessoaJuridica){
    return pessoaJuridica.razaoSocial
  }
  return ''
}

def getNomeByCpf(String cpf){
  def pessoa = fontePessoaFisica.busca(primeiro : true, criterio: "cpf = '${cpf}'",campos: "nome")
  if (pessoa){
    return  pessoa.nome
  }
  return ''
}

def getNomeDatasNascimentoByCpf(String cpf){
  def pessoa = fontePessoaFisica.busca(primeiro : true, valorPadrao : false, criterio: "cpf = '${cpf}'",campos: "nome, dataNascimento")
  if (pessoa){
    return [ nome : pessoa.nome, dataNascimento : (pessoa.dataNascimento == null ? '' : Datas.formatar(pessoa.dataNascimento, 'dd/MM/yyyy') ) ]
  }else{
    return [ nome : '', dataNascimento : '' ]
  }
}

def getInfoRRA(dmDevs){
  List infosRRA = []
  for(dmDev in dmDevs){
    if (!dmDev?.infoRra) continue;
    infosRRA.add([
      tpProcRRA   : dmDev?.infoRra?.tpProcRra,
      nrProcRRA   : dmDev?.infoRra?.nrProcRra,
      descRRA     : dmDev?.infoRra?.descRra,
      qtdMesesRRA : dmDev?.infoRra?.qtdMesesRra
    ])
  }
  return infosRRA ? infosRRA[0] : [:]
}

def getInformacoesAdvogados(dmDevs){
  List infoAdvs = []
  for(dmDev in dmDevs){
    if (!dmDev?.infoRra?.ideAdvs || dmDev?.infoRra?.ideAdvs.size() <= 0) continue;
    
    Object registro = [titulo : dmDev.infoRra?.nrProcRra +' - '+ dmDev.infoRra?.descRra]
    List items = []
    
    for(ideAdv in dmDev.infoRra.ideAdvs){
      items.add([
        processo : dmDev.infoRra.nrProcRra,
        cpfcnpj : ideAdv.nrInsc,
        nome : ideAdv.nrInsc.size() == 11 ? getNomeByCpf(ideAdv.nrInsc) : getRazaoByCnpj(ideAdv.nrInsc)
      ])
    }
    registro.itens = items
    infoAdvs.add(registro)
  }
  return infoAdvs
}

def getDespesasPlanosSaude(infoIRComplems){
  List despesasPlanoSaude = []
  
  for(infoIRComplem in infoIRComplems){
    for(planSaude in asList(infoIRComplem?.planSaudes)){
      despesasPlanoSaude.add([
        titulo : "INFORMAÇÕES DE DESPESAS COM PLANO DE SAÚDE",
        itens : [[
          operadora : Commons.formataCnpj(planSaude.cnpjOper) + ' - ' + getRazaoByCnpj(planSaude.cnpjOper),
          valorPagoTitular : getValor(planSaude.vlrSaudeTit),
          valorTotalPagoDependentes : asList(planSaude.infoDepSaus).sum(0.0, { getValor(it.vlrSaudeDep) }),
          valorPagoDependentes  : getValorPagoDependentes(asList(planSaude.infoDepSaus)),
          detalhamento : []
        ]]
      ])
    }
  }
  return despesasPlanoSaude
}

def getReembolsosPlanosSaude(infoIRComplems){
  List reembolsosPlanoSaude = []
  for(infoIRComplem in infoIRComplems){
    for(infoReembMed in asList(infoIRComplem?.infoReembMeds)){
      reembolsosPlanoSaude.add([
        titulo : "INFORMAÇÕES DE REEMBOLSO DE DESPESAS COM PLANO DE SAÚDE" ,
        itens : [[
          operadora : getRazaoByCnpj(infoReembMed.cnpjOper) + ' - ' + getRazaoByCnpj(infoReembMed.cnpjOper),
          beneficiosTitular  : getValorReembolsos(asList(infoReembMed.detReembTits)),
          beneficiosDependente  : getValorReembolsosDependentes(asList(infoReembMed.infoReembDeps)),
        ]]
      ])
    }
  }
  return reembolsosPlanoSaude
}

def getValorReembolsosDependentes(infoReembDeps){
  List reembolsos = []
  for(infoReembDep in infoReembDeps){
    Object registro = [nome : infoReembDep.cpfBenef]
    List items = []
    for(detReembDep in asList(infoReembDep.detReembDeps)){
      items.add([
        cpfcnpj : detReembDep.nrInsc,
        nomePrestador : detReembDep.nrInsc.size() == 11 ? getNomeByCpf(detReembDep.nrInsc) : getRazaoByCnpj(detReembDep.nrInsc),
        anoAtual : getValor(detReembDep.vlrReemb),
        anoAnterior : getValor(detReembDep.vlrReembAnt),
      ])
    }
    registro.itens = items
    reembolsos.add(registro)
  }
  return reembolsos
}

def getValorReembolsos(detReembs){
  List items = []
  for(detReemb in detReembs){
    items.add([
      cpfcnpj : detReemb.nrInsc,
      nomePrestador : detReemb.nrInsc.size() == 11 ? getNomeByCpf(detReemb.nrInsc) : getRazaoByCnpj(detReemb.nrInsc),
      anoAtual : getValor(detReemb.vlrReemb),
      anoAnterior : getValor(detReemb.vlrReembAnt)
    ])
  }
  return items
}

def getValorPagoDependentes(infoDepSaus){
  List items = []
  for(infoDepSau in infoDepSaus){
    items.add([
      cpf : infoDepSau.cpfDep,
      nome : getNomeByCpf(infoDepSau.cpfDep),
      valor : getValor(infoDepSau.vlrSaudeDep)
    ])
  }
  return items
}

def getPensaoAlimenticia(infoIRComplems){
  List pensoes = []
  for(info in infoIRComplems){
    for(infoIrcr in asList(info?.infoIrcrs)){
      for(penAlim in asList(infoIrcr?.penAlims)){
        def dadosPensionista = getNomeDatasNascimentoByCpf(penAlim.cpfDep)
        pensoes.add([
          titulo : "BENEFICIÁRIOS DE PENSÃO ALIMENTÍCIA",
          itens : [[
            cpf : penAlim.cpfDep,
            nascimento : dadosPensionista.dataNascimento,
            nome : dadosPensionista.nome,
            tpRend : penAlim.tpRend,
            valor : ['11','13','14','79'].contains(penAlim.tpRend) ? getValor(penAlim.vlrDedPenAlim) : 0.0,
            valorDecimo :  ['12'].contains(penAlim.tpRend) ? getValor(penAlim.vlrDedPenAlim) : 0.0,
            valorRra : ['18'].contains(penAlim.tpRend) ? getValor(penAlim.vlrDedPenAlim) : 0.0
          ]]
        ])
      }
    }
  }
  return pensoes
}

def getValorPensaoAlimenticia(infoIRComplems, List tipos = []){
  Double valor = 0
  for(info in infoIRComplems){
    if (info?.perAnt?.perRefAjuste) continue;
    for(infoCompl in asList(info?.infoIrcrs)){
      for(penAlim in asList(infoCompl?.penAlims)){
        if(tipos.contains(penAlim.tpRend) || tipos.size() <= 0){
          valor += getValor(penAlim.vlrDedPenAlim)
        }
      }
    }
  }
  return valor
}

def getDescontoPorDependentes(infoIRComplems, vlrRendTrib13){
  if(vlrRendTrib13 <= 0 ) return 0
  
  List tipos = ['12']
  Double valor = 0
  List dedDepens = []
  
  for(info in infoIRComplems){
    if (info?.perAnt?.perRefAjuste) continue;
    for(infoCompl in asList(info?.infoIrcrs)){
      for(dedDep in asList(infoCompl?.dedDepens)){
        if( tipos.contains(dedDep.tpRend) || tipos.size() <= 0){
          dedDepens.add([vlrDedDep : getValor(dedDep.vlrDedDep), cpfDep :  dedDep.cpfDep, tpRend : dedDep.tpRend])
        }
      }
    }
  }
  
  for(info in infoIRComplems){
    if (info?.perAnt?.perRefAjuste) continue;
    for(dedDep in asList(info?.ideDeps).findAll{ it.depIrrf == 'S' }){
      Double valorDedDepens = dedDepens.sum(0.0, { it.cpfDep == dedDep.cpfDep && tipos.contains(it.tpRend) ? it.vlrDedDep : 0 })
      if(valorDedDepens > 0 ){
        valor += valorDedDepens
      }else{
        valor += 0
      }
    }
  }
  return valor
}

def getValorPrevidenciaPrivadaDetalhes(infoIRComplems){
  List prevCompl = []
  for(info in infoIRComplems){
    if (info?.perAnt?.perRefAjuste) continue;
    for(infoCompl in asList(info?.infoIrcrs)){
      for(previdCompl in asList(infoCompl?.previdCompls)){
        prevCompl.add([valor : getValor(previdCompl.vlrDedPc),
                       tpPrev : previdCompl.tpPrev,
                       nome : Commons.getEmpresaByCnpj(previdCompl.cnpjEntidPc),
                       cnpjEntidPc : Commons.formataCnpj(previdCompl.cnpjEntidPc),
                       vlrDedPc : getValor(previdCompl.vlrDedPc),
                       vlrDedPc13 : getValor(previdCompl.vlrDedPc13),
                       vlrPatrocFunp : getValor(previdCompl.vlrPatrocFunp),
                       vlrPatrocFunp13 : getValor(previdCompl.vlrPatrocFunp13)
                      ])
      }
    }
  }
  return prevCompl
}

String getValorPrevidenciaPrivadaInfoComplementar(List<Map> lista) {
  String resultado = ""
  lista.each { item ->
    String linha = "Previdência complementar"
    if (item.tpPrev) {
      linha += item.tpPrev == '1' ? ' do tipo privada ' : ' do tipo FAPI '
    }
    if (item.nome) {
      linha += "${item.nome}"
    }
    if (item.cnpjEntidPc) {
      linha += " (CNPJ : ${item.cnpjEntidPc})"
    }
    if (item.valor && item.valor != 0) {
      linha += " : Valor mensal : ${item.valor}"
    }
    if (item.vlrDedPc13 && item.vlrDedPc13 != 0) {
      linha += ", Valor 13º salário : ${item.vlrDedPc13}"
    }
    if (linha) {
      resultado += linha + "\n"
    }
  }
  return resultado
}

def getValorDedPc(infoIRComplems){
  Double valor = 0
  for(info in infoIRComplems){
    if (info?.perAnt?.perRefAjuste) continue;
    for(infoCompl in asList(info?.infoIrcrs)){
      for(previdCompl in asList(infoCompl?.previdCompls)){
        valor += getValor(previdCompl.vlrDedPc)
      }
    }
  }
  return valor
}

def getValorPrevidenciaPrivada(infoIRComplems){
  Double valor = 0
  for(info in infoIRComplems){
    if (info?.perAnt?.perRefAjuste) continue;
    for(infoCompl in asList(info?.infoIrcrs)){
      for(previdCompl in asList(infoCompl?.previdCompls)){
        valor += getValor(previdCompl.vlrDedPc)
      }
    }
  }
  return valor
}

def camposNumericos = [
  'cpo0301','cpo0302','cpo0303','cpo0304','cpo0305',
  'cpo0401','cpo0402','cpo0403','cpo0404','cpo0405',
  'cpo0406','cpo0407','cpo0408','cpo0409',
  'cpo0501','cpo0502','cpo0503'
]

def somarCampos(lista, campos) {
  campos.collectEntries { c ->
    [(c): lista.collect { it[c] ?: 0.0 }.sum()]
  }
}

def textoUtil(valor) {
  if (valor == null) return ''
  return valor.toString().trim()
}

def temTextoUtil(valor) {
  def texto = textoUtil(valor)
  if (texto == '') return false
  
  texto = texto
  .replace('-', '')
  .replace('.', '')
  .replace('/', '')
  .replace('(', '')
  .replace(')', '')
  .trim()
  
  return texto != ''
}

def temNumeroInformado(valor) {
  return (valor ?: 0) != 0
}

def itemPensaoTemConteudo(item) {
  return temTextoUtil(item.cpf) ||
    temTextoUtil(item.nascimento) ||
    temTextoUtil(item.nome) ||
    temNumeroInformado(item.valor) ||
    temNumeroInformado(item.valorRra) ||
    temNumeroInformado(item.valorDecimo)
}

def itemValorPagoDependenteTemConteudo(item) {
  return temTextoUtil(item.cpf) ||
    temTextoUtil(item.nome) ||
    temNumeroInformado(item.valor)
}

def itemDetalhamentoPlanoSaudeTemConteudo(item) {
  return temTextoUtil(item.beneficiario) ||
    temTextoUtil(item.tipo) ||
    temTextoUtil(item.tipoBeneficiario) ||
    temNumeroInformado(item.valor) ||
    temNumeroInformado(item.valorSubsidio) ||
    temNumeroInformado(item.valorTotal)
}

def itemDespesaPlanoSaudeTemConteudo(item) {
  return temTextoUtil(item.operadora) ||
    temNumeroInformado(item.valorPagoTitular) ||
    temNumeroInformado(item.valorTotalPagoDependentes) ||
    ((item.valorPagoDependentes ?: []).size() > 0) ||
    ((item.detalhamento ?: []).size() > 0)
}

def itemBeneficioTitularTemConteudo(item) {
  return temTextoUtil(item.cpfcnpj) ||
    temTextoUtil(item.nomePrestador) ||
    temNumeroInformado(item.anoAtual) ||
    temNumeroInformado(item.anoAnterior)
}

def itemBeneficioDependenteTemConteudo(item) {
  return temTextoUtil(item.cpfcnpj) ||
    temTextoUtil(item.nomePrestador) ||
    temNumeroInformado(item.anoAtual) ||
    temNumeroInformado(item.anoAnterior)
}

def grupoBeneficioDependenteTemConteudo(item) {
  return temTextoUtil(item.nome) || ((item.itens ?: []).size() > 0)
}

def itemReembolsoPlanoSaudeTemConteudo(item) {
  return temTextoUtil(item.operadora) ||
    ((item.beneficiosTitular ?: []).size() > 0) ||
    ((item.beneficiosDependente ?: []).size() > 0)
}

def itemAdvogadoTemConteudo(item) {
  return temTextoUtil(item.processo) ||
    temTextoUtil(item.cpfcnpj) ||
    temTextoUtil(item.nome)
}

def agruparListaCamposProcesso(lista) {
  lista.groupBy { it.numeroProcessoRRA }.collect { proc, itens ->
    def base = itens.first()
    base + somarCampos(itens, [
      'cpo0601','cpo0602','cpo0603','cpo0604','cpo0605','cpo0606','quantidadeMeses','descontoPorDependente'
    ])
  }
}

def agruparPensao(lista) {
  lista.groupBy { it.titulo }.collect { titulo, entradas ->
    def itensAgrupados = entradas.collectMany { it.itens ?: [] }
    .groupBy { it.cpf }
    .collect { cpf, dependentes ->
      def base = dependentes.first()
      base + somarCampos(dependentes, ['valor','valorRra','valorDecimo'])
    }
    .findAll { itemPensaoTemConteudo(it) }
    [titulo: titulo, itens: itensAgrupados]
  }.findAll { (it.itens ?: []).size() > 0 }
}

def agruparDespesasPlanoSaude(lista) {
  lista.groupBy { it.titulo }.collect { titulo, entradas ->
    def itens = entradas.collectMany { it.itens ?: [] }
    def itensAgrupados = itens.groupBy { it.operadora }.collect { operadora, lst ->
      def base = lst.first()
      def somas = somarCampos(lst, ['valorPagoTitular','valorTotalPagoDependentes'])
      
      def valorPagoDependentesAgrupado = lst.collectMany { it.valorPagoDependentes ?: [] }
      .groupBy { it.cpf }
      .collect { cpf, depLst ->
        def dbase = depLst.first()
        dbase + somarCampos(depLst, ['valor'])
      }
      .findAll { itemValorPagoDependenteTemConteudo(it) }
      
      def detalhamentoAgrupado = lst.collectMany { it.detalhamento ?: [] }
      .groupBy { it.beneficiario }
      .collect { benef, dets ->
        def dbase = dets.first()
        dbase + somarCampos(dets, ['valor','valorSubsidio','valorTotal'])
      }
      .findAll { itemDetalhamentoPlanoSaudeTemConteudo(it) }
      
      base + somas + [
        valorPagoDependentes: valorPagoDependentesAgrupado,
        detalhamento: detalhamentoAgrupado
      ]
    }
    .findAll { itemDespesaPlanoSaudeTemConteudo(it) }
    [titulo: titulo, itens: itensAgrupados]
  }.findAll { (it.itens ?: []).size() > 0 }
}

def agruparReembolsoPlanoSaude(lista) {
  lista.groupBy { it.titulo }.collect { titulo, entradas ->
    def itens = entradas.collectMany { it.itens ?: [] }
    def itensAgrupados = itens.groupBy { it.operadora }.collect { operadora, lst ->
      def base = lst.first()
      
      def beneficiosTitular = lst.collectMany { it.beneficiosTitular ?: [] }
      .groupBy { it.cpfcnpj }
      .collect { cpf, bt ->
        def bbase = bt.first()
        bbase + somarCampos(bt, ['anoAtual','anoAnterior'])
      }
      .findAll { itemBeneficioTitularTemConteudo(it) }
      
      def beneficiosDependente = lst.collectMany { it.beneficiosDependente ?: [] }
      .groupBy { it.nome }
      .collect { nome, bd ->
        def itensDep = bd.collectMany { it.itens ?: [] }
        .groupBy { it.cpfcnpj }
        .collect { cpf, itemDep ->
          def idep = itemDep.first()
          idep + somarCampos(itemDep, ['anoAtual','anoAnterior'])
        }
        .findAll { itemBeneficioDependenteTemConteudo(it) }
        [nome: nome, itens: itensDep]
      }
      .findAll { grupoBeneficioDependenteTemConteudo(it) }
      
      [operadora: operadora, beneficiosTitular: beneficiosTitular, beneficiosDependente: beneficiosDependente]
    }
    .findAll { itemReembolsoPlanoSaudeTemConteudo(it) }
    [titulo: titulo, itens: itensAgrupados]
  }.findAll { (it.itens ?: []).size() > 0 }
}

def agruparAdvogados(lista) {
  lista.groupBy { it.titulo }.collect { titulo, entradas ->
    def itensAgrupados = entradas.collectMany { it.itens ?: [] }
    .groupBy { it.cpfcnpj }
    .collect { cpf, lst -> lst.first() }
    .findAll { itemAdvogadoTemConteudo(it) }
    [titulo: titulo, itens: itensAgrupados]
  }.findAll { (it.itens ?: []).size() > 0 }
}

def agruparPrevidenciaPrivadaDetalhes(lista) {
  lista.groupBy { [it.cnpjEntidPc, it.tpPrev] }.collect { chave, entradas ->
    def base = entradas.first()
    def somas = somarCampos(entradas, ['valor','vlrDedPc','vlrDedPc13','vlrPatrocFunp','vlrPatrocFunp13'])
    base + somas
  }
}

def agrupado = rendimentos.groupBy {
  [anoCalendario : it.anoCalendario, cpfMatricula : it.cpfMatricula, codigoNatureza : it.codigoNatureza]
}.collect { chave, lista ->
  def primeiro = lista.first()
  def somas = somarCampos(lista, camposNumericos)
  
  def descricoesUnificadas = lista.collect { it.outrosRendimentosIsentos }
  .findAll { it != null && it.trim() != '' }
  .unique()
  .join('\n')
  def descricaoOutros = descricoesUnificadas ?: ''
  def somaTotalAbono = lista.collect { it.valorAbonoParaSoma ?: 0 }.sum()
  
  if (somaTotalAbono) somaTotalAbono = somaTotalAbono.round(2)
  
  if (somaTotalAbono > 0) {
    if (descricoesUnificadas.size() > 0) descricoesUnificadas += "\n"
    descricaoOutros = descricoesUnificadas?:'' + "Abono Pecuniário "
    descricoesUnificadas += "Abono Pecuniário: " + somaTotalAbono?:''
  }
  
  def totalOutrosIsentos = (somas.cpo0409 ?: 0)
  if (totalOutrosIsentos) totalOutrosIsentos = totalOutrosIsentos.round(2)
  
  if (totalOutrosIsentos > 0) {
    descricoesUnificadas += "\nTotal Outros Rendimentos Isentos: " + totalOutrosIsentos
  }
  
  def pensao = agruparPensao(lista.collectMany { it.beneficiariosPensaoAlimenticia ?: [] })
  def despesas = agruparDespesasPlanoSaude(lista.collectMany { it.despesasPlanoSaude ?: [] })
  def reembolsos = agruparReembolsoPlanoSaude(lista.collectMany { it.reembolsoPlanoSaude ?: [] })
  def advogados = agruparAdvogados(lista.collectMany { it.informacoesAdvogados ?: [] })
  def previdenciaPrivadaDetalhes = agruparPrevidenciaPrivadaDetalhes(lista.collectMany { it.previdenciaPrivadaDetalhes ?: [] })
  
  primeiro + somas + [
    outrosRendimentosIsentos: descricoesUnificadas,
    cpo0409Desc: descricaoOutros,
    listaCamposProcesso: listaCamposProcesso,
    beneficiariosPensaoAlimenticia: pensao,
    despesasPlanoSaude: despesas,
    reembolsoPlanoSaude: reembolsos,
    informacoesAdvogados: advogados,
    previdenciaPrivadaDetalhes: previdenciaPrivadaDetalhes,
    processosExigibilidadeSuspensa: lista.collectMany { it.processosExigibilidadeSuspensa ?: [] }
  ]
}

if (parametros.ordenacao.selecionado.toString().trim() == "cpf") {
  agrupado = agrupado.sort{ it.cpfMatricula }
} else {
  agrupado = agrupado.sort{ Commons.removeAcentos(it.nomeMatricula.toString().trim().toUpperCase()) }
}

agrupado = agrupado.findAll { ag ->
  if (ag.codigoNatureza == '1889') {
    
    def temOutraNatureza = agrupado.any { it.cpfMatricula == ag.cpfMatricula && it.codigoNatureza != '1889' }
    
    def somaValoresPrincipais = camposNumericos.sum { ag[it] ?: 0.0 }
    def temOutrosIsentosTexto = ag.outrosRendimentosIsentos?.trim() ? true : false
    
    if (temOutraNatureza && somaValoresPrincipais == 0.0 && !temOutrosIsentosTexto) {
      // Os processos com exigibilidade suspensa, a pensão e os advogados da 1889 seguem o destino das informações de RRA (RN009)
      def destino = agrupado.find { it.cpfMatricula == ag.cpfMatricula && it.codigoNatureza != '1889' }
      if (ag.processosExigibilidadeSuspensa) {
        destino.processosExigibilidadeSuspensa = (destino.processosExigibilidadeSuspensa ?: []) + ag.processosExigibilidadeSuspensa
      }
      if (ag.beneficiariosPensaoAlimenticia) {
        destino.beneficiariosPensaoAlimenticia = agruparPensao((destino.beneficiariosPensaoAlimenticia ?: []) + ag.beneficiariosPensaoAlimenticia)
      }
      if (ag.informacoesAdvogados) {
        destino.informacoesAdvogados = agruparAdvogados((destino.informacoesAdvogados ?: []) + ag.informacoesAdvogados)
      }
      return false
    }
  }
  return true
}

agrupado.each { el ->
  
  def result = el
  
  def processosDestaPessoa = listaCamposProcesso.findAll{ p ->
    p.anoCalendario == result.anoCalendario && p.cpfMatricula == result.cpfMatricula
  }
  
  def processosAgrupados = agruparListaCamposProcesso(processosDestaPessoa)
  
  result['outrosRendimentosIsentos'] += '\n' + getValorPrevidenciaPrivadaInfoComplementar(result.previdenciaPrivadaDetalhes)
  
  def textoProcessosSuspensos = getTextoProcessosSuspensos(result.processosExigibilidadeSuspensa)
  if (textoProcessosSuspensos) result['outrosRendimentosIsentos'] += textoProcessosSuspensos
  
  if (processosAgrupados == null || processosAgrupados.size() == 0){
    result['listaCamposProcesso'] = [
      [
        cpo0601         : 0.0,
        cpo0602         : 0.0,
        cpo0603         : 0.0,
        cpo0604         : 0.0,
        cpo0605         : 0.0,
        cpo0606         : 0.0,
        quantidadeMeses : 0,
        numeroProcessoRRA : "",
        naturezaRendimentoRRA : "",
        descontoPorDependente : 0.0
      ]
    ]
  } else {
    result['listaCamposProcesso'] = processosAgrupados
  }
  
  def somaCpo0605 = processosAgrupados ? processosAgrupados.sum(0.0, { it.cpo0605 ?: 0.0 }) : 0.0
  def retidoNaFonte = result.cpo0305 + result.cpo0502 + somaCpo0605
  
  
  if ((somente_com_retencao && retidoNaFonte > 0 ) || !somente_com_retencao) {
    fonte.inserirLinha(result)
  }
}

return fonte