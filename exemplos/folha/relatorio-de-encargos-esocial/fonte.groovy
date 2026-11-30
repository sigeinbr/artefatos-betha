// Componentes utilizados
utilParam = importar('utilitario_parametro')
histMatricula = importar('dados_historico_matricula')

esquema = [
  quebraCampo: Esquema.caracter,
  descricaoQuebra: Esquema.caracter,
  competencia: Esquema.caracter,
  processamento: Esquema.caracter,
  cnpjEntidade: Esquema.caracter,
  numeroMatricula: Esquema.caracter,
  nome: Esquema.caracter,
  eSocialCategoria: Esquema.caracter,
  ocorrenciaSefip: Esquema.caracter,
  
  percentualIsencaoFilantropia: Esquema.numero,
  percentualInssEmpregador: Esquema.numero,
  percentualGilRat: Esquema.numero,
  
  baseInss: Esquema.numero,
  valorInss: Esquema.numero,
  baseInss13: Esquema.numero,
  valorInss13: Esquema.numero,
  devolucaoINSS: Esquema.numero,
  baseGilRat: Esquema.numero,
  valorInssGilRat: Esquema.numero,
  sest: Esquema.numero,
  senat: Esquema.numero,
  salarioFamilia: Esquema.numero,
  salarioMaternidade: Esquema.numero,
  diferenca: Esquema.numero,
  
  calculoBaseInss: Esquema.numero,
  calculoValorInss: Esquema.numero,
  calculoBaseInssIndividual: Esquema.numero,
  calculoValorInssIndividual: Esquema.numero,
  calculoBaseInssEmpregador: Esquema.numero,
  percentualInssEmpregadorAutonomo: Esquema.numero,
  calculoSobreBaseInss: Esquema.numero,
  calculoBaseInssEmpregadorIndividual: Esquema.numero,
  calculoSobreBaseInssIndividual: Esquema.numero,
  calculoBaseInssGilRat: Esquema.numero,
  calculoPatronalGilRat15: Esquema.numero,
  calculoPatronalGilRat20: Esquema.numero,
  calculoPatronalGilRat25: Esquema.numero,
  baseGilRat15: Esquema.numero,
  baseGilRat20: Esquema.numero,
  baseGilRat25: Esquema.numero,
  calculoValorTotalGilRat: Esquema.numero,
  calculoSobreBaseInssGilRat: Esquema.numero,
  calculoValorDevido: Esquema.numero,
  incidenciaBaseInss: Esquema.numero,
  incidenciaValorInss: Esquema.numero,
  incidenciaDevolucaoInss: Esquema.numero,
  incidenciaBaseInssIndividual: Esquema.numero,
  incidenciaValorInssIndividual: Esquema.numero,
  incidenciaBaseInssEmpregador: Esquema.numero,
  incidenciaSobreBaseInss: Esquema.numero,
  incidenciaBaseInssEmpregadorIndividual: Esquema.numero,
  incidenciaSobreBaseInssIndividual: Esquema.numero,
  incidenciaSest: Esquema.numero,
  incidenciaSenat: Esquema.numero,
  incidenciaBaseInssGilRat: Esquema.numero,
  incidenciaPatronalGilRat15: Esquema.numero,
  incidenciaPatronalGilRat20: Esquema.numero,
  incidenciaPatronalGilRat25: Esquema.numero,
  incidenciaValorTotalGilRat: Esquema.numero,
  incidenciaSobreBaseInssGilRat: Esquema.numero,
  incidenciaSalarioFamilia: Esquema.numero,
  incidenciaSalarioMaternidade: Esquema.numero,
  incidenciaValorDevido: Esquema.numero,
  
  eventosDiferencaProventos: Esquema.objeto([
    codigo: Esquema.caracter,
    descricao: Esquema.caracter
  ]),
  eventosDiferencaDescontos: Esquema.objeto([
    codigo: Esquema.caracter,
    descricao: Esquema.caracter
  ]),
  
  listaPagamentosAnteriores: Esquema.objeto([
    baseInss: Esquema.numero,
    valorInss: Esquema.numero,
    baseInss13: Esquema.numero,
    valorInss13: Esquema.numero,
    devolucaoINSS: Esquema.numero,
    baseGilRat: Esquema.numero,
    valorInssGilRat: Esquema.numero,
    sest: Esquema.numero,
    senat: Esquema.numero,
    salarioFamilia: Esquema.numero,
    salarioMaternidade: Esquema.numero,
    diferenca: Esquema.numero,
    competencia: Esquema.caracter,
  ]),
  tributacaoPisCofins: Esquema.caracter,
]

dados = []
eventosDiferenca = []
listIdsFolhasPagAnt = []

fonte = Dados.dinamico.v2.novo(esquema)

pCompetencia = parametros.pCompetencia.valor
pProcessamentos = parametros.pProcessamentos.selecionado?.valor
pSepararAnteriores = parametros.pSepararAnteriores.selecionado?.valor
pMatriculas = parametros.pMatriculas.selecionados
pSelecaoAvancada = parametros.pSelecaoAvancada.selecionados
pOrdemQuebra = parametros.pOrdemQuebra.selecionado?.valor
pQuebra = parametros.pQuebra.selecionado?.valor
pOrdem = parametros.pOrdem.selecionado?.valor
pImprimirResumoQuebra = parametros.pImprimirResumoQuebra.selecionado?.valor
pAvancaPagina = parametros.pAvancaPagina.selecionado?.valor
pDiferenca = parametros.pDiferenca.selecionado?.valor
pFuncionariosNaQuebra = parametros?.pFuncionariosNaQuebra?.selecionado?.valor ?: ""

competenciaDataFinal = utilParam.retornaInicioFimMes(pCompetencia).fim
competencia2015 = utilParam.retornaInicioFimMes('2015-10').fim
pCompetencia = competenciaDataFinal.format('yyyy-MM')
competenciaLocalDate = competenciaDataFinal?.formatar("yyyy-MM-dd") + 'T00:00:00.000'

fonteManutencaoEstabelecimento = Dados.pessoal.v2.manutencaoEstabelecimento;
manutencaoEstabelecimento = fonteManutencaoEstabelecimento.busca(criterio: "inicioVigencia <= '$pCompetencia'", campos: "encargosGeral(percentualIsencaoFilantropia, percentualInssEmpregador, percentualInssEmpregadorAutonomo, fap, percentualGilRat)", ordenacao: "inicioVigencia desc", primeiro:true)

percentualInssEmpregador = manutencaoEstabelecimento.encargosGeral.percentualInssEmpregador
percentualInssEmpregadorAutonomo = manutencaoEstabelecimento.encargosGeral.percentualInssEmpregadorAutonomo
percentualIsencaoFilantropia = manutencaoEstabelecimento.encargosGeral.percentualIsencaoFilantropia ?: 0
fap = manutencaoEstabelecimento.encargosGeral.fap
percentualGilRat = manutencaoEstabelecimento.encargosGeral.percentualGilRat
percentualGilRat = percentualGilRat * fap

filtroSelecaoAvancada = ''
if (pSelecaoAvancada) {
  filtroSelecaoAvancada = "id in (${pSelecaoAvancada.join(',')})"
}

fonteEntidade = Dados.pessoal.v2.entidade;
fontePagamentoAnterior = Dados.folha.v2.pagamentoAnterior;
fonteEncargosInssFgts = Dados.folha.v2.encargosInssFgts;
fonteRemuneracoes = Dados.folha.v2.remuneracoes
fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento;
fonteMatricula = Dados.pessoal.v2.matriculas

infosEntidade = fonteEntidade.buscaEntidade(criterio: "id = $contextoExecucao.idEntidade",campos: "cnpj,tributacaoPisCofins, nome", primeiro: true)
cnpjEntidade = formataCpfCnpj(infosEntidade?.cnpj);
tributacaoPisCofins = infosEntidade?.tributacaoPisCofins  ? "SIM":"NAO";

listaMediasVantagens = getMediasVantagens();

criterioEcargos = "competencia = '$pCompetencia'" 

if (pProcessamentos == "ANUAL") {
  criterioEcargos += " and tipoProcessamento = 'DECIMO_TERCEIRO_SALARIO'"
} else {
  criterioEcargos += " and tipoProcessamento in ('MENSAL','RESCISAO')"
}

if (pMatriculas) {
  criterioEcargos += " and matricula.id in (${pMatriculas.join(',')})" 
}

param = [selecaoAvancada: filtroSelecaoAvancada]

if(filtroSelecaoAvancada){ 
  param << [vigenciaHistoricaSelecao: competenciaLocalDate]
}

camposEncargos = "id, competencia, isMovimentoAnterior, isConselheiroTutelar, tipoProcessamento, subTipoProcessamento, "
camposEncargos += "matricula(id, tipo, situacao, codigoMatricula(numero, contrato), conselheiroTutelar(previdenciaFederal), estagiario(previdenciaFederal),funcionario(previdenciaFederal, ocorrenciaSefip, vinculoEmpregaticio(id, descricao, categoriaTrabalhador(codigoESocial)), cargo(id, descricao)), pessoa(nome), grupoFuncional(id, descricao), organograma(numero, descricao, id)), "
camposEncargos += "descontadoSegurado, descontadoSegurado13, devolucaoSegurado, abatimentoInss, inssFerias, inss, inss13Salario, excedenteInss, excedenteInss13Salario, configuracaoEncargosSociais(encargosGeral(percentualGilRat)), totalSest, totalSenat, abatimentoSalarioMaternidade, descontoHorasAuxMaternidade"

mapaEventosDaFolha = [:]
pagamentosAnteriores = []

if (pProcessamentos == "MENSAL") {
  
  // Lista que vai armazenar as competências de origem que precisamos buscar
  def competenciasBusca = [pCompetencia] 
  
  try {
      // 1. Busca rápida apenas para descobrir o "Período de Referência" das folhas retroativas vinculadas ao mês atual
      def pagAnts = fontePagamentoAnterior.busca(
          criterio: "competenciaDevida = '${pCompetencia}'",
          campos: "id, parcelas(competenciaInicial, competenciaFinal)"
      )
      
      pagAnts.each { pag ->
          pag.parcelas?.each { p ->
              if (p.competenciaInicial && p.competenciaFinal) {
                  // Extrai o ano e o mês inicial e final para criar o intervalo
                  def partesIni = p.competenciaInicial.toString().split('-')
                  def partesFim = p.competenciaFinal.toString().split('-')
                  
                  def anoAtual = partesIni[0].toInteger()
                  def mesAtual = partesIni[1].toInteger()
                  def anoFim = partesFim[0].toInteger()
                  def mesFim = partesFim[1].toInteger()
                  
                  while (anoAtual < anoFim || (anoAtual == anoFim && mesAtual <= mesFim)) {
                      def mesFormatado = mesAtual.toString().padLeft(2, '0')
                      competenciasBusca << "${anoAtual}-${mesFormatado}"
                      
                      mesAtual++
                      if (mesAtual > 12) {
                          mesAtual = 1
                          anoAtual++
                      }
                  }
              } else {
                  // Prevenção de erro caso falte alguma ponta do intervalo
                  if (p.competenciaInicial) competenciasBusca << p.competenciaInicial.toString()
                  if (p.competenciaFinal) competenciasBusca << p.competenciaFinal.toString()
              }
          }
      }
  } catch (Exception e) {
      println "Erro ao buscar Pagamento Anterior: " + e.getMessage()
  } 
  
  competenciasBusca = competenciasBusca.unique()
  
  def remuneracoesEncontradas = []

  competenciasBusca.collate(10).each { loteComps ->
      def compsStr = loteComps.collect { "'${it}'" }.join(',')
      def critBase = "competencia in (${compsStr}) and tipoProcessamento in ('MENSAL','RESCISAO') and subTipoProcessamento = 'COMPLEMENTAR'"
      
      if (pMatriculas) {
          pMatriculas.collate(50).each { loteMat ->
              def critAux = critBase + " and matricula.id in (${loteMat.join(',')})"
              remuneracoesEncontradas += fonteRemuneracoes.busca(
                  campos: "id, competencia, pagamentoAnterior(id, competenciaDevida), pagamentoAnteriorParcela(id), tipoProcessamento, subTipoProcessamento, matricula(id), isPagamentoMesAnterior", 
                  criterio: critAux, 
                  parametros: param
              )
          }
      } else {
          def idsRemun = fonteRemuneracoes.busca(campos: "id", criterio: critBase, parametros: param).collect { it.id }
          if (idsRemun) {
              idsRemun.collate(50).each { loteIds ->
                  remuneracoesEncontradas += fonteRemuneracoes.busca(
                      campos: "id, competencia, pagamentoAnterior(id, competenciaDevida), pagamentoAnteriorParcela(id), tipoProcessamento, subTipoProcessamento, matricula(id), isPagamentoMesAnterior", 
                      criterio: "id in (${loteIds.join(',')})"
                  )
              }
          }
      }
  }

  def idsRemuneracoes = remuneracoesEncontradas.findAll { rem ->
      def compOriginal = rem.competencia?.toString()
      def isRetro = (rem.isPagamentoMesAnterior == true || rem.pagamentoAnterior != null)
      def compDevida = rem.pagamentoAnterior?.competenciaDevida?.toString()
      
      def aprovado = false
      if (isRetro) {
          aprovado = (compDevida == pCompetencia)
      } else {
          aprovado = (compOriginal == pCompetencia)
      }
           
      return aprovado
  }.collect { it.id }.unique()
  
  if (idsRemuneracoes) {
    idsRemuneracoes.collate(50).each { loteIdsRemuneracoes ->
      def encargosTemp = fonteEncargosInssFgts.busca(
        campos: camposEncargos, 
        criterio: "id in (${loteIdsRemuneracoes.join(',')})"
      )
      pagamentosAnteriores += encargosTemp
    }
  }
  
  listIdsFolhasPagAnt = pagamentosAnteriores.collect { it.id }.unique()
  
  listIdsFolhasPagAnt.collate(50).each { listIds -> 
    getMapEventosFolhas(listIds)
  }
  pagamentosAnteriores = pagamentosAnteriores.groupBy{ it.matricula.id }
}

dadosEncargosInssFgts = [:]
def listIdsPrincipal = fonteEncargosInssFgts.busca(criterio: criterioEcargos, campos: "id", parametros: param).collect { it.id }

if (listIdsPrincipal) {
    listIdsPrincipal.collate(50).each { loteIds ->
        fonteEncargosInssFgts.busca(
            criterio: "id in (${loteIds.join(',')})", 
            campos: camposEncargos
        ).each { item ->
            if (!dadosEncargosInssFgts[item.matricula.id]) {
                dadosEncargosInssFgts[item.matricula.id] = []
            }
            dadosEncargosInssFgts[item.matricula.id] << item
        }
    }
}
listIdsMatriculas = dadosEncargosInssFgts.keySet()

if (pagamentosAnteriores) {
  pagamentosAnteriores.keySet().each { 
    if ( !(listIdsMatriculas.contains(it)) ) {
      dadosEncargosInssFgts[it] = [
        [
          id: 0,
          matricula: pagamentosAnteriores[it].matricula[0],
          isConselheiroTutelar: pagamentosAnteriores[it].isConselheiroTutelar[0],
          tipoProcessamento: "MENSAL",
          subTipoProcessamento: "INTEGRAL",
          inss: 0,
          inss13Salario: 0,
          inssFerias: 0,
          abatimentoInss: 0,
          abatimentoSalarioMaternidade: 0,
          descontoHorasAuxMaternidade: 0,
          descontadoSegurado: 0,
          descontadoSegurado13: 0,
          devolucaoSegurado: 0,
          totalSest: 0,
          totalSenat: 0,
        ]
      ]
    }
  }
}

mapMatriculasHistoricas = histMatricula.getMapHistoricos(listIdsMatriculas, competenciaLocalDate)

listIdsFolhas = []
dadosEncargosInssFgts.values().each { encList ->
    listIdsFolhas.addAll(encList.collect { it.id })
}
listIdsFolhas = listIdsFolhas.unique()

if(pagamentosAnteriores){
  listIdsFolhas.removeAll(listIdsFolhasPagAnt)
}

listIdsFolhas.collate(50).each { listIds -> 
  getMapEventosFolhas(listIds)
}

todosIdsComplementar = []
dadosEncargosInssFgts.values().each { encList ->
    def idsComp = encList.findAll { it.tipoProcessamento in ["MENSAL", "RESCISAO"] && it.subTipoProcessamento == "COMPLEMENTAR"}.collect{ it.id }
    if (idsComp) todosIdsComplementar.addAll(idsComp)
}

mapPagamentoMesAnterior = [:]
if (todosIdsComplementar) {
    todosIdsComplementar.unique().collate(50).each { lote ->
        fonteRemuneracoes.busca(criterio: "id in (${lote.join(',')})", campos: "id, isPagamentoMesAnterior").each { rem ->
            if (rem.isPagamentoMesAnterior) mapPagamentoMesAnterior[rem.id] = true
        }
    }
}

mapConfigEventos = [:]
mapConfigEventosPorCodigo = [:]
def configIds = mapaEventosDaFolha.values().flatten().collect { it.configuracaoEventoId }.unique().findAll { it != null }
if (configIds) {
    configIds.collate(50).each { lote ->
        def ids = lote.join(',')
        fonteConfiguracaoEvento.buscaHistorico(
            campos: "id, origem(id), codigo, inicioVigencia, tipo, incidenciaPrevidenciaSocial, incidenciaPrevidenciaSocialFeriasMes",
            criterio: "origem.id in (${ids}) or id in (${ids})",
            parametros: [inicioVigencia: competenciaLocalDate]
        ).each { config ->
            def idPrincipal = config.origem?.id ?: config.id
            mapConfigEventos[idPrincipal] = config
            mapConfigEventosPorCodigo[config.codigo] = config
        }
    }
}

mapLotacoesFisicas = [:]
if (pQuebra == 'LOTACAO_FISICA' && listIdsMatriculas) {
    listIdsMatriculas.toList().collate(50).each { lote ->
        fonteMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true and matricula.id in (${lote.join(',')})", campos: "lotacaoFisica(numero, descricao), matricula(id)").each {
            mapLotacoesFisicas[it.matricula.id] = it
        }
    }
}

mapSecretariasDescricao = [:]
if (pQuebra == 'SECRETARIA') {
    def orgIds = dadosEncargosInssFgts.values().flatten().collect{it.matricula?.organograma?.id}.unique().findAll{it != null}
    orgIds.each { orgId ->
        mapSecretariasDescricao[orgId] = utilParam.getDescricaoOrganograma(orgId, true, 0)
    }
}

dadosEncargosInssFgts.each { idMatricula, itemEncargos ->
  
  if (mapMatriculasHistoricas && mapMatriculasHistoricas[idMatricula]) {
    matricula = mapMatriculasHistoricas[idMatricula]
  } else {
    matricula = itemEncargos[0].matricula
  }
  
  conselheiroOuAutonomo = (itemEncargos.isConselheiroTutelar[0] || matricula.tipo.equals("AUTONOMO") || matricula.tipo.equals("ESTAGIARIO"))
  
  if (itemEncargos.isConselheiroTutelar[0]) {
    previdenciaFederal = matricula.conselheiroTutelar.previdenciaFederal
  } else {
    previdenciaFederal = matricula?.funcionario?.previdenciaFederal ?: matricula?.estagiario?.previdenciaFederal ?: false
  }
  
  if (matricula.tipo != 'AUTONOMO' && matricula.tipo != 'ESTAGIARIO' && !previdenciaFederal) {
    return
  }
  
  listaIdsAnteriores = []
  idsComplementar = itemEncargos.findAll { it.tipoProcessamento in ["MENSAL", "RESCISAO"] && it.subTipoProcessamento == "COMPLEMENTAR"}.id
  
  if (idsComplementar) {
    idsComplementar.each { idComp ->
        if (mapPagamentoMesAnterior[idComp]) {
            listaIdsAnteriores << idComp
        }
    }
    
    if (listaIdsAnteriores) {
      itemEncargos = itemEncargos.findAll { !(it.id in listaIdsAnteriores) } 
      if (!itemEncargos) return
    }
  }
  
  listaPagamentosAnteriores = []
  
  if (pProcessamentos == "MENSAL" && pagamentosAnteriores[idMatricula]) {
      if (pSepararAnteriores == "NAO") {
        itemEncargos.addAll(pagamentosAnteriores[idMatricula])
      } else {
        pagamentosAnteriores[idMatricula].each { item ->
          eventosFolha = mapaEventosDaFolha[item.id] ?: []
          
          valorIncidencias = 0
          getDiferencas([item]) 
          
          def anterior = getValorFolhas([item])
          anterior.remove("listaPagamentosAnteriores") 
          listaPagamentosAnteriores << anterior
        }
      }
  }
  
  eventosFolha = []
  itemEncargos.each { item ->
    if (mapaEventosDaFolha[item.id]) eventosFolha += mapaEventosDaFolha[item.id]
  }
  
  valorIncidencias = 0
  getDiferencas(itemEncargos) 
  dados += getValorFolhas(itemEncargos)
}

def getDiferencas(encargosAtuais) {
  dadosEventosFolha = getEventosFolha(eventosFolha)
  listaIncidenciasEventos = dadosEventosFolha.findAll { it.codIncidencia in [11, 12, 15, 16, 21, 22] && it.codigoEvento != 168 } 
  valorIncidencias = 0
  listaIncidenciasEventos.each {
    if (it.tipo in ['VENCIMENTO', 'INFORMATIVO_MAIS']) {
      valorIncidencias += it.valorCalculado
    } else {
      valorIncidencias -= it.valorCalculado
    }
  }
  
  def inssTotal = (encargosAtuais.inss?.sum() ?: 0) + (encargosAtuais.inss13Salario?.sum() ?: 0) + (encargosAtuais.inssFerias?.sum() ?: 0)
  
  basesFolha = []
  if (Math.abs(inssTotal - valorIncidencias) > 0.01) {
      encargosAtuais.each { item ->
          def bf = fonteRemuneracoes.buscaComposicoesBasesFolha(
              criterio: "base.classificacao in ('INSS_13_SALARIO', 'INSS_FERIAS', 'INSS')", 
              campos: "siglaBase, valor, classificacaoBaseCalculo, codigoEvento, descricaoEvento",
              parametros:[idFolha: item.id]
          )
          if (bf) basesFolha += bf.collect { it }
      }
      
      eventosDiferenca += basesFolha.findAll { 
        !(listaIncidenciasEventos.codigoEvento.contains(it.codigoEvento)) && !(it.codigoEvento.toInteger() in [5, 8])
      }
      eventosDiferenca += listaIncidenciasEventos.findAll { !(basesFolha.codigoEvento.contains(it.codigoEvento)) }
      eventosDiferenca += basesFolha.findAll { base ->
        listaIncidenciasEventos.any { incidencia ->
          return (incidencia.codigoEvento == base.codigoEvento && Math.abs(incidencia.valorCalculado) != Math.abs(base.valor))
        }
      }
      eventosDiferenca += listaIncidenciasEventos.findAll { incidencia ->
        basesFolha.any { base ->
          return (base.codigoEvento == incidencia.codigoEvento && Math.abs(base.valor) != Math.abs(incidencia.valorCalculado))
        }
      }
      eventosDiferenca += dadosEventosFolha.findAll { (it.classificacaoEvento == "INSS" && it.codIncidencia != 31) || (it.classificacaoEvento == "INSS13SAL" && it.codIncidencia != 32)}
      eventosDiferenca += dadosEventosFolha.findAll { (it.classificacaoEvento == "PRORROGAUXMAT11770" && !(it.codIncidencia in [11,12,13,14,15]))}
      eventosDiferenca += dadosEventosFolha.findAll { (it.classificacaoEvento == "BASINSSOUTEMP" && it.codIncidencia in [11,12,13,14,15]) || (it.classificacaoEvento == "BASINSSOUTEMP13SAL" && it.codIncidencia in [11,12,13,14,15,32])}
      eventosDiferenca += dadosEventosFolha.findAll { (it.classificacaoEvento == "BASINSSDV" && it.codIncidencia in [11,12,13,14,15]) || (it.classificacaoEvento == "BASINSSDV13SAL" && it.codIncidencia in [11,12,13,14,15,32])}
  }
}

def getValorFolhas(itemEncargos) {
  
  inss = itemEncargos.inss.sum()
  inss13Salario = itemEncargos.inss13Salario.sum()
  inssFerias = itemEncargos.inssFerias.sum()
  abatimentoInss = itemEncargos.abatimentoInss.sum()
  abatimentoSalarioMaternidade = itemEncargos.abatimentoSalarioMaternidade.sum()
  descontoHorasAuxMaternidade = itemEncargos.descontoHorasAuxMaternidade?.sum()
  
  salarioFamiliaCeletista = getValorEventoFolha(itemEncargos.id, ['SALFAMCEL']) 
  salarioFamiliaEspecial = getValorEventoFolha(itemEncargos.id, ['SALFAMESP']) 
  salarioFamiliaAMaior = getValorEventoFolha(itemEncargos.id, ['SALFAMPAGMAIOR']) 
  abatimentoSalarioMaternidade13 = getValorEventoFolha(itemEncargos.id, ['ABATSALM13']) 
  descontoHorasAuxMaternidade13 = getValorEventoFolha(itemEncargos.id, ['DESCHAUXMAT13SAL']) 
  baseInssOutrasEmpresas = getValorEventoFolha(itemEncargos.id, ['BASINSSOUTEMPAUTONOMO']) 
  baseInssOutrasEmpresas13 = getValorEventoFolha(itemEncargos.id, ['BASINSSOUTEMPAUTONOMO13SAL']) 
  prorrogAuxMat11770 = getValorEventoFolha(itemEncargos.id, ['PRORROGAUXMAT11770']) 
  
  ocorrenciaSefip = matricula.funcionario?.ocorrenciaSefip
  numeroMatricula = matricula.codigoMatricula.numero + "/" + matricula.codigoMatricula.contrato
  contratoMatricula = matricula.codigoMatricula.contrato
  nome = matricula.pessoa.nome
  eSocialCategoria = itemEncargos[0].matricula.funcionario?.vinculoEmpregaticio?.categoriaTrabalhador?.codigoESocial 
  
  // SOLUÇÃO: A competência original da folha é a que deve sair escrita na tela, como manda a regra.
  competencia = itemEncargos[0].competencia?.toString()
  
  baseInss = 0
  if ( !(inss + inssFerias < 0) ) {
    baseInss = (inss + inssFerias) - abatimentoInss 
  }
  
  valorInss = itemEncargos.descontadoSegurado.sum()
  baseInss13 = inss13Salario - baseInssOutrasEmpresas13
  if (baseInss13 < 0) baseInss13 = 0 // FOL-86454: base 13º negativa não compõe totalizadores (mesmo tratamento da coluna)
  valorInss13 = itemEncargos.descontadoSegurado13.sum()
  devolucaoINSS = itemEncargos.devolucaoSegurado.sum()
  
  baseGilRat = 0
  if (ocorrenciaSefip in ["EXPOSTO_APOSENTADORIA_15_ANOS", "EXPOSTO_APOSENTADORIA_20_ANOS", "EXPOSTO_APOSENTADORIA_25_ANOS"]) {
    baseGilRat = (baseInss + baseInss13) - (abatimentoSalarioMaternidade + descontoHorasAuxMaternidade + abatimentoSalarioMaternidade13 + descontoHorasAuxMaternidade13)
  }
  
  if (competenciaDataFinal > competencia2015 && baseGilRat > 0) {
    baseGilRat = baseGilRat - prorrogAuxMat11770
  }
  
  valorInssGilRat = 0
  if (baseGilRat > 0) {
    if (ocorrenciaSefip == "EXPOSTO_APOSENTADORIA_15_ANOS") {
      valorInssGilRat = baseGilRat / 100 * 12
    } else if (ocorrenciaSefip == "EXPOSTO_APOSENTADORIA_20_ANOS") {
      valorInssGilRat = baseGilRat / 100 * 9
    } else if (ocorrenciaSefip == "EXPOSTO_APOSENTADORIA_25_ANOS") {
      valorInssGilRat = baseGilRat / 100 * 6
    }
  }
  
  sest = itemEncargos.totalSest.sum()
  senat = itemEncargos.totalSenat.sum()
  salarioFamilia = salarioFamiliaEspecial + salarioFamiliaCeletista - salarioFamiliaAMaior 
  
  salarioMaternidade = 0
  if (pProcessamentos == "MENSAL") {
    horasAuxMaternidadeNaoPagas = getValorEventoFolha(itemEncargos.id, ['HAUXMATNPAG']) 
    salarioMaternidade = abatimentoSalarioMaternidade + horasAuxMaternidadeNaoPagas
    if (itemEncargos.findAll { it.tipoProcessamento.equals("RESCISAO") }) {
      salarioMaternidade += abatimentoSalarioMaternidade13
    }
  } else {
    salarioMaternidade = abatimentoSalarioMaternidade13
  }
  
  diferenca = inss + inssFerias + inss13Salario - valorIncidencias
  
  calculoBaseInss = 0
  if (!conselheiroOuAutonomo) {
    if (pProcessamentos == "MENSAL") { 
      calculoBaseInss = baseInss + baseInss13 
    } else {
      calculoBaseInss = baseInss13
    }
  }
  
  calculoValorInss = 0
  if (!conselheiroOuAutonomo) {
    if (pProcessamentos == "MENSAL") {
      calculoValorInss = valorInss + valorInss13
    } else {
      calculoValorInss = valorInss13
    }
  }
  
  calculoBaseInssIndividual = 0
  if (conselheiroOuAutonomo) {
    if (pProcessamentos == "MENSAL") { 
      calculoBaseInssIndividual = baseInss
      if (matricula.situacao == "DEMITIDO") calculoBaseInssIndividual += baseInss13
    } else {
      calculoBaseInssIndividual = baseInss13
    }
  }
  
  calculoValorInssIndividual = 0
  if (conselheiroOuAutonomo) {
    if (pProcessamentos == "MENSAL") { 
      calculoValorInssIndividual = valorInss
      if (matricula.situacao == "DEMITIDO") calculoValorInssIndividual += valorInss13
    } else {
      calculoValorInssIndividual = valorInss13
    }
  }
  
  calculoBaseInssEmpregador = 0
  if (!conselheiroOuAutonomo) { 
    if (pProcessamentos == "MENSAL") {
      if ( !(inss + inssFerias < 0) ) {
        calculoBaseInssEmpregador = baseInss - (abatimentoSalarioMaternidade + descontoHorasAuxMaternidade)
      }
      calculoBaseInssEmpregador += baseInss13 - (abatimentoSalarioMaternidade13 + descontoHorasAuxMaternidade13)
      if (competenciaDataFinal > competencia2015) {
        calculoBaseInssEmpregador = calculoBaseInssEmpregador - prorrogAuxMat11770
      }
    } else {
      calculoBaseInssEmpregador = baseInss13 - (abatimentoSalarioMaternidade13 + descontoHorasAuxMaternidade13)
    }
  }
  
  calculoSobreBaseInss = 0
  if (calculoBaseInssEmpregador > 0 && percentualInssEmpregador > 0) {
    calculoSobreBaseInss = calculoBaseInssEmpregador / 100 * percentualInssEmpregador
  }
  
  calculoBaseInssEmpregadorIndividual = 0
  if (conselheiroOuAutonomo) {
    if (pProcessamentos == "MENSAL") { 
      calculoBaseInssEmpregadorIndividual = inss + inssFerias
      if (matricula.situacao == "DEMITIDO") calculoBaseInssEmpregadorIndividual += inss13Salario
    } else {
      calculoBaseInssEmpregadorIndividual = inss13Salario
    }
  }
  
  calculoSobreBaseInssIndividual = 0
  if (calculoBaseInssEmpregadorIndividual > 0 && percentualInssEmpregadorAutonomo > 0) {
    calculoSobreBaseInssIndividual = calculoBaseInssEmpregadorIndividual / 100 * percentualInssEmpregadorAutonomo
  }
  
  calculoBaseInssGilRat = 0
  if (ocorrenciaSefip in ["EXPOSTO_APOSENTADORIA_15_ANOS", "EXPOSTO_APOSENTADORIA_20_ANOS", "EXPOSTO_APOSENTADORIA_25_ANOS"]) {
    calculoBaseInssGilRat = calculoBaseInssEmpregador
  }
  
  calculoPatronalGilRat15 = 0
  calculoPatronalGilRat20 = 0
  calculoPatronalGilRat25 = 0
  baseGilRat15 = 0
  baseGilRat20 = 0
  baseGilRat25 = 0
  
  if (ocorrenciaSefip == "EXPOSTO_APOSENTADORIA_15_ANOS") {
    calculoPatronalGilRat15 = valorInssGilRat
    baseGilRat15 = baseGilRat
  } else if (ocorrenciaSefip == "EXPOSTO_APOSENTADORIA_20_ANOS") {
    calculoPatronalGilRat20 = valorInssGilRat
    baseGilRat20 = baseGilRat
  } else if (ocorrenciaSefip == "EXPOSTO_APOSENTADORIA_25_ANOS") {
    calculoPatronalGilRat25 = valorInssGilRat
    baseGilRat25 = baseGilRat
  }
  
  calculoValorTotalGilRat = calculoPatronalGilRat15 + calculoPatronalGilRat20 + calculoPatronalGilRat25
  
  calculoSobreBaseInssGilRat = 0
  if (calculoBaseInssEmpregador > 0) {
    calculoSobreBaseInssGilRat = calculoBaseInssEmpregador / 100 * percentualGilRat
  }
  
  calculoValorDevidoBruto = calculoValorInss + calculoValorInssIndividual + calculoSobreBaseInss + calculoSobreBaseInssIndividual + sest + senat + calculoValorTotalGilRat + calculoSobreBaseInssGilRat - (salarioFamilia + salarioMaternidade) - devolucaoINSS
  valorIsencaoFilantropia = (percentualIsencaoFilantropia / 100) * calculoValorDevidoBruto ?: 0
  calculoValorDevido = calculoValorDevidoBruto - valorIsencaoFilantropia
  
  incidenciaSalarioMaternidadeMenos = getIncidencia([21, 22], true, ["DESCONTO", "INFORMATIVO_MENOS"])
  incidenciaSalarioMaternidadeMais = getIncidencia([21, 22], true, ["VENCIMENTO", "INFORMATIVO_MAIS"])
  descontadoSeguradoIncidencia = getIncidencia([31, 32], true, ["DESCONTO"])
  
  inssIncidendiaSegurado = getIncidencia([11, 15], false)
  inss13IncidendiaSegurado = getIncidencia([12, 16])
  baseInssOutrasEmpresasIncidenciaSegurado = getIncidencia([91, 93], true, ["DESCONTO", "INFORMATIVO_MENOS"])
  baseInssOutrasEmpresas13IncidenciaSegurado = getIncidencia([92, 94], true, ["DESCONTO", "INFORMATIVO_MENOS"])
  
  inssIncidendiaEmpregador = getIncidencia([11, 13, 15], false)
  inss13IncidendiaEmpregador = getIncidencia([12, 14])
  baseInssOutrasEmpresasIncidenciaEmpregador = getIncidencia([95, 97], true, ["DESCONTO", "INFORMATIVO_MENOS"])
  baseInssOutrasEmpresas13IncidenciaEmpregador = getIncidencia([96, 98], true, ["DESCONTO", "INFORMATIVO_MENOS"])
  
  incidenciaBaseInss = 0
  if (!conselheiroOuAutonomo) {  
    if (!(inssIncidendiaSegurado < 0)) {
      incidenciaBaseInss = (inssIncidendiaSegurado + incidenciaSalarioMaternidadeMais) - (incidenciaSalarioMaternidadeMenos + baseInssOutrasEmpresasIncidenciaSegurado)
    }
    incidenciaBaseInss += inss13IncidendiaSegurado - baseInssOutrasEmpresas13IncidenciaSegurado
  }
  
  incidenciaValorInss = 0
  if (!conselheiroOuAutonomo) incidenciaValorInss = descontadoSeguradoIncidencia
  
  incidenciaDevolucaoInss = getIncidencia([31], true, ["VENCIMENTO"])
  
  incidenciaBaseInssIndividual = 0
  if (conselheiroOuAutonomo) {   
    if (!(inssIncidendiaSegurado < 0)) {
      incidenciaBaseInssIndividual = (inssIncidendiaSegurado + incidenciaSalarioMaternidadeMais) - (incidenciaSalarioMaternidadeMenos + baseInssOutrasEmpresasIncidenciaSegurado)
    }
    incidenciaBaseInssIndividual += inss13IncidendiaSegurado - baseInssOutrasEmpresas13IncidenciaSegurado
  }
  
  incidenciaValorInssIndividual = 0
  if (conselheiroOuAutonomo) incidenciaValorInssIndividual = descontadoSeguradoIncidencia
  
  incidenciaBaseInssEmpregador = 0
  if (!conselheiroOuAutonomo) {
    // Só abate descontos de maternidade (incidência 21) se houver base de proventos (incidência 11).
    if (inssIncidendiaEmpregador > 0) {
        incidenciaBaseInssEmpregador = inssIncidendiaEmpregador - (incidenciaSalarioMaternidadeMenos + baseInssOutrasEmpresasIncidenciaEmpregador)
        if (incidenciaBaseInssEmpregador < 0) incidenciaBaseInssEmpregador = 0
    } else {
        incidenciaBaseInssEmpregador = 0
    }
    
    incidenciaBaseInssEmpregador += inss13IncidendiaEmpregador - baseInssOutrasEmpresas13IncidenciaEmpregador
    if (incidenciaBaseInssEmpregador < 0) incidenciaBaseInssEmpregador = 0
    
    if (competenciaDataFinal > competencia2015 && incidenciaBaseInssEmpregador > 0) {
      incidenciaBaseInssEmpregador = incidenciaBaseInssEmpregador - prorrogAuxMat11770
      if (incidenciaBaseInssEmpregador < 0) incidenciaBaseInssEmpregador = 0
    }
  }
  
  incidenciaSobreBaseInss = 0
  if (incidenciaBaseInssEmpregador > 0 && percentualInssEmpregador > 0) {
    incidenciaSobreBaseInss = incidenciaBaseInssEmpregador / 100 * percentualInssEmpregador
  }
  
  incidenciaBaseInssEmpregadorIndividual = 0
  if (conselheiroOuAutonomo) {
    if (inssIncidendiaEmpregador > 0) {
        incidenciaBaseInssEmpregadorIndividual = inssIncidendiaEmpregador - (incidenciaSalarioMaternidadeMenos + baseInssOutrasEmpresasIncidenciaEmpregador)
        if (incidenciaBaseInssEmpregadorIndividual < 0) incidenciaBaseInssEmpregadorIndividual = 0
    } else {
        incidenciaBaseInssEmpregadorIndividual = 0
    }
    /*if (!(inssIncidendiaEmpregador < 0)) {
      incidenciaBaseInssEmpregadorIndividual = inssIncidendiaEmpregador - (incidenciaSalarioMaternidadeMenos + baseInssOutrasEmpresasIncidenciaEmpregador)
    }*/
    incidenciaBaseInssEmpregadorIndividual += inss13IncidendiaEmpregador - baseInssOutrasEmpresas13IncidenciaEmpregador
    if (incidenciaBaseInssEmpregadorIndividual < 0) incidenciaBaseInssEmpregadorIndividual = 0
  }
  
  incidenciaSobreBaseInssIndividual = 0
  if (incidenciaBaseInssEmpregadorIndividual > 0 && percentualInssEmpregadorAutonomo > 0) {
    incidenciaSobreBaseInssIndividual = incidenciaBaseInssEmpregadorIndividual / 100 * percentualInssEmpregadorAutonomo
  }
  
  incidenciaSest = getIncidencia([34])
  incidenciaSenat = getIncidencia([35])
  
  incidenciaBaseInssGilRat = 0
  if (ocorrenciaSefip in ["EXPOSTO_APOSENTADORIA_15_ANOS", "EXPOSTO_APOSENTADORIA_20_ANOS", "EXPOSTO_APOSENTADORIA_25_ANOS"]) {
    incidenciaBaseInssGilRat = incidenciaBaseInssEmpregador
  }
  
  incidenciaPatronalGilRat15 = 0
  incidenciaPatronalGilRat20 = 0
  incidenciaPatronalGilRat25 = 0
  
  if (ocorrenciaSefip == "EXPOSTO_APOSENTADORIA_15_ANOS" && incidenciaBaseInssGilRat > 0) {
    incidenciaPatronalGilRat15 = incidenciaBaseInssGilRat / 100 * 12
  } else if (ocorrenciaSefip == "EXPOSTO_APOSENTADORIA_20_ANOS" && incidenciaBaseInssGilRat > 0) {
    incidenciaPatronalGilRat20 = incidenciaBaseInssGilRat / 100 * 9
  } else if (ocorrenciaSefip == "EXPOSTO_APOSENTADORIA_25_ANOS" && incidenciaBaseInssGilRat > 0) {
    incidenciaPatronalGilRat25 = incidenciaBaseInssGilRat / 100 * 6
  }
  
  incidenciaValorTotalGilRat = incidenciaPatronalGilRat15 + incidenciaPatronalGilRat20 + incidenciaPatronalGilRat25
  
  incidenciaSobreBaseInssGilRat = 0
  if (incidenciaBaseInssEmpregador > 0) {
    incidenciaSobreBaseInssGilRat = incidenciaBaseInssEmpregador / 100 * percentualGilRat
  }
  
  incidenciaSalarioFamilia = getIncidencia([51])
  incidenciaSalarioMaternidade = getIncidencia([21, 22])
  
  calculoIncidenciaValorDevido = incidenciaValorInss + incidenciaValorInssIndividual + incidenciaSobreBaseInss + incidenciaSobreBaseInssIndividual + incidenciaSest + incidenciaSenat + incidenciaValorTotalGilRat + incidenciaSobreBaseInssGilRat - (incidenciaSalarioMaternidade + incidenciaSalarioFamilia) - incidenciaDevolucaoInss
  valorIsencaoFilantropia = (percentualIsencaoFilantropia / 100) * calculoIncidenciaValorDevido ?: 0
  incidenciaValorDevido = calculoIncidenciaValorDevido - valorIsencaoFilantropia
  
  //DefinindoQuebra
  quebraCampo = ""
  descricaoQuebra = ""
  quebraCodigo = ""
  
  if (pQuebra == 'GRUPO_FUNCIONAL') {
    quebraCodigo = matricula.grupoFuncional?.id
    quebraCampo = matricula.grupoFuncional?.descricao
    descricaoQuebra = "Grupo funcional"
    
  } else if (pQuebra == 'ORGANOGRAMA') {
    quebraCodigo = matricula.organograma?.numero
    quebraCampo = matricula.organograma?.numero + " - " + matricula.organograma?.descricao
    descricaoQuebra = "Estrutura organizacional"
    
  } else if (pQuebra == 'VINCULO_EMPREGATICIO') {
    quebraCodigo = matricula.funcionario?.vinculoEmpregaticio?.id
    quebraCampo = matricula.funcionario?.vinculoEmpregaticio?.descricao
    descricaoQuebra = "Vinculo Empregatício"
    
  } else if (pQuebra == 'LOTACAO_FISICA') {
    def itemLotacao = mapLotacoesFisicas[matricula.id]
    if (itemLotacao) {
      quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
      quebraCodigo = itemLotacao.lotacaoFisica.numero
    }
    descricaoQuebra = "Lotação Física Principal"
    
  } else if (pQuebra == 'CARGO') {
    quebraCampo = matricula.funcionario?.cargo?.descricao
    quebraCodigo = matricula.funcionario?.cargo?.id
    descricaoQuebra = "Cargo"
    
  } else if (pQuebra == 'SECRETARIA') {
    dadosSecretaria = mapSecretariasDescricao[matricula.organograma?.id]
    if (dadosSecretaria) {
      secretaria = dadosSecretaria.secretariaDescricao
      secretariaNumero = dadosSecretaria.secretariaNumero
      quebraCampo = secretaria.substring(11)
      descricaoQuebra = "Secretaria"
    } else {
      return
    }
  } else if (pQuebra == 'CATEGORIA_ESOCIAL') {
    quebraCampo = eSocialCategoria
    quebraCodigo = eSocialCategoria
    descricaoQuebra = "Categoria eSocial"
  }
  
  dado = [
    quebraCampo: quebraCampo,
    quebraCodigo: quebraCodigo,
    descricaoQuebra: descricaoQuebra,
    numeroMatricula: numeroMatricula,
    numeroMatriculaSorted: matricula.codigoMatricula.numero,
    nome: nome.toUpperCase(),
    eSocialCategoria: eSocialCategoria,
    ocorrenciaSefip: ocorrenciaSefip,
    competencia: formatarCompetencia(competencia),
    competenciaSorted: competencia,
    
    percentualIsencaoFilantropia: percentualIsencaoFilantropia,
    percentualInssEmpregador: percentualInssEmpregador,
    percentualInssEmpregadorAutonomo: percentualInssEmpregadorAutonomo,
    percentualGilRat: percentualGilRat,
    
    baseInss: (baseInss < 0) ? 0 : baseInss,
    valorInss: (valorInss < 0) ? 0 : valorInss,
    baseInss13: (baseInss13 < 0) ? 0 : baseInss13,
    valorInss13: (valorInss13 < 0) ? 0 : valorInss13,
    devolucaoINSS: (devolucaoINSS < 0) ? 0 : devolucaoINSS,
    baseGilRat: (baseGilRat < 0) ? 0 : baseGilRat,
    valorInssGilRat: (valorInssGilRat < 0) ? 0 : valorInssGilRat,
    sest: (sest < 0) ? 0 : sest,
    senat: (senat < 0) ? 0 : senat,
    salarioFamilia: (salarioFamilia < 0) ? 0 : salarioFamilia,
    salarioMaternidade: (salarioMaternidade < 0) ? 0 : salarioMaternidade,
    diferenca: diferenca,
    
    calculoBaseInss: (calculoBaseInss < 0) ? 0 : calculoBaseInss,
    calculoValorInss: (calculoValorInss < 0) ? 0 : calculoValorInss,
    calculoBaseInssIndividual: (calculoBaseInssIndividual < 0) ? 0 : calculoBaseInssIndividual,
    calculoValorInssIndividual: (calculoValorInssIndividual < 0) ? 0 : calculoValorInssIndividual,
    calculoBaseInssEmpregador: (calculoBaseInssEmpregador < 0) ? 0 : calculoBaseInssEmpregador,
    calculoSobreBaseInss: (calculoSobreBaseInss < 0) ? 0 : calculoSobreBaseInss,
    calculoBaseInssEmpregadorIndividual: (calculoBaseInssEmpregadorIndividual < 0) ? 0 : calculoBaseInssEmpregadorIndividual,
    calculoSobreBaseInssIndividual: (calculoSobreBaseInssIndividual < 0) ? 0 : calculoSobreBaseInssIndividual,
    calculoBaseInssGilRat: (calculoBaseInssGilRat < 0) ? 0 : calculoBaseInssGilRat,
    calculoPatronalGilRat15: (calculoPatronalGilRat15 < 0) ? 0 : calculoPatronalGilRat15,
    calculoPatronalGilRat20: (calculoPatronalGilRat20 < 0) ? 0 : calculoPatronalGilRat20,
    calculoPatronalGilRat25: (calculoPatronalGilRat25 < 0) ? 0 : calculoPatronalGilRat25,
    baseGilRat15: (baseGilRat15 < 0) ? 0 : baseGilRat15,
    baseGilRat20: (baseGilRat20 < 0) ? 0 : baseGilRat20,
    baseGilRat25: (baseGilRat25 < 0) ? 0 : baseGilRat25,
    calculoValorTotalGilRat: (calculoValorTotalGilRat < 0) ? 0 : calculoValorTotalGilRat,
    calculoSobreBaseInssGilRat: (calculoSobreBaseInssGilRat < 0) ? 0 : calculoSobreBaseInssGilRat,
    calculoValorDevido: calculoValorDevido,
    
    incidenciaBaseInss: incidenciaBaseInss,
    incidenciaValorInss: incidenciaValorInss,
    incidenciaDevolucaoInss: incidenciaDevolucaoInss,
    incidenciaBaseInssIndividual: incidenciaBaseInssIndividual,
    incidenciaValorInssIndividual: incidenciaValorInssIndividual,
    incidenciaBaseInssEmpregador: incidenciaBaseInssEmpregador,
    incidenciaSobreBaseInss: incidenciaSobreBaseInss,
    incidenciaBaseInssEmpregadorIndividual: incidenciaBaseInssEmpregadorIndividual,
    incidenciaSobreBaseInssIndividual: incidenciaSobreBaseInssIndividual,
    incidenciaSest: incidenciaSest,
    incidenciaSenat: incidenciaSenat,
    incidenciaBaseInssGilRat: incidenciaBaseInssGilRat,
    incidenciaPatronalGilRat15: incidenciaPatronalGilRat15,
    incidenciaPatronalGilRat20: incidenciaPatronalGilRat20,
    incidenciaPatronalGilRat25: incidenciaPatronalGilRat25,
    incidenciaValorTotalGilRat: incidenciaValorTotalGilRat,
    incidenciaSobreBaseInssGilRat: incidenciaSobreBaseInssGilRat,
    incidenciaSalarioFamilia: incidenciaSalarioFamilia,
    incidenciaSalarioMaternidade: incidenciaSalarioMaternidade,
    incidenciaValorDevido: incidenciaValorDevido,
    listaPagamentosAnteriores: listaPagamentosAnteriores.sort { it.competenciaSorted }
  ]
  return dado
} 

if (pDiferenca == "SIM") {
  dados = dados.findAll { it.diferenca != 0 }
}

if (pOrdem == "NOME") {
  if (pOrdemQuebra == "NOME") {
    dados = dados.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.nome <=> o2.nome }
  } else {
    dados = dados.sort { o1, o2 -> o1.quebraCodigo <=> o2.quebraCodigo ?: o1.nome <=> o2.nome }
  }
} else {
  if (pOrdemQuebra == "NOME") {
    dados = dados.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.numeroMatriculaSorted <=> o2.numeroMatriculaSorted }
  } else {
    dados = dados.sort { o1, o2 -> o1.quebraCodigo <=> o2.quebraCodigo ?: o1.numeroMatriculaSorted <=> o2.numeroMatriculaSorted }
  }
}

eventosDiferencaProventos = [].toSet()
eventosDiferencaDescontos = [].toSet()

eventosDiferenca.unique().each {
  def config = mapConfigEventosPorCodigo[it.codigoEvento?.toInteger()]
  def tipo = config?.tipo
  
  evento = [
    codigo: it.codigoEvento,
    descricao: it.descricaoEvento
  ]
  if (tipo in ["VENCIMENTO", "INFORMATIVO_MAIS"]) {
    eventosDiferencaProventos << evento
  } else {
    eventosDiferencaDescontos << evento
  }
}

eventosDiferencaProventos = eventosDiferencaProventos.sort { it.codigo }
eventosDiferencaDescontos = eventosDiferencaDescontos.sort { it.codigo }

dados.each {
  registro = [
    cnpjEntidade: cnpjEntidade,
    processamento: pProcessamentos.capitaliza,
    quebraCampo: it.quebraCampo,
    descricaoQuebra: it.descricaoQuebra,
    competencia: it.competencia,
    numeroMatricula: it.numeroMatricula,
    nome: it.nome,
    eSocialCategoria: it.eSocialCategoria,
    ocorrenciaSefip: it.ocorrenciaSefip,
    
    percentualIsencaoFilantropia: it.percentualIsencaoFilantropia,
    percentualInssEmpregador: it.percentualInssEmpregador,
    percentualInssEmpregadorAutonomo: it.percentualInssEmpregadorAutonomo,
    percentualGilRat: it.percentualGilRat,
    
    baseInss: it.baseInss,
    valorInss: it.valorInss,
    baseInss13: it.baseInss13,
    valorInss13: it.valorInss13,
    devolucaoINSS: it.devolucaoINSS,
    baseGilRat: it.baseGilRat,
    valorInssGilRat: it.valorInssGilRat,
    sest: it.sest,
    senat: it.senat,
    salarioFamilia: it.salarioFamilia,
    salarioMaternidade: it.salarioMaternidade,
    diferenca: it.diferenca,
    
    calculoBaseInss: it.calculoBaseInss += it.listaPagamentosAnteriores.calculoBaseInss?.sum()?:0,
    calculoValorInss: it.calculoValorInss += it.listaPagamentosAnteriores.calculoValorInss?.sum()?:0,
    calculoBaseInssIndividual: it.calculoBaseInssIndividual += it.listaPagamentosAnteriores.calculoBaseInssIndividual?.sum()?:0,
    calculoValorInssIndividual: it.calculoValorInssIndividual += it.listaPagamentosAnteriores.calculoValorInssIndividual?.sum()?:0,
    calculoBaseInssEmpregador: it.calculoBaseInssEmpregador += it.listaPagamentosAnteriores.calculoBaseInssEmpregador?.sum()?:0,
    calculoSobreBaseInss: it.calculoSobreBaseInss += it.listaPagamentosAnteriores.calculoSobreBaseInss?.sum()?:0,
    calculoBaseInssEmpregadorIndividual: it.calculoBaseInssEmpregadorIndividual += it.listaPagamentosAnteriores.calculoBaseInssEmpregadorIndividual?.sum()?:0,
    calculoSobreBaseInssIndividual: it.calculoSobreBaseInssIndividual += it.listaPagamentosAnteriores.calculoSobreBaseInssIndividual?.sum()?:0,
    calculoBaseInssGilRat: it.calculoBaseInssGilRat += it.listaPagamentosAnteriores.calculoBaseInssGilRat?.sum()?:0,
    calculoPatronalGilRat15: it.calculoPatronalGilRat15 += it.listaPagamentosAnteriores.calculoPatronalGilRat15?.sum()?:0,
    calculoPatronalGilRat20: it.calculoPatronalGilRat20 += it.listaPagamentosAnteriores.calculoPatronalGilRat20?.sum()?:0,
    calculoPatronalGilRat25: it.calculoPatronalGilRat25 += it.listaPagamentosAnteriores.calculoPatronalGilRat25?.sum()?:0,
    baseGilRat15: it.baseGilRat15 += it.listaPagamentosAnteriores.baseGilRat15?.sum()?:0,
    baseGilRat20: it.baseGilRat20 += it.listaPagamentosAnteriores.baseGilRat20?.sum()?:0,
    baseGilRat25: it.baseGilRat25 += it.listaPagamentosAnteriores.baseGilRat25?.sum()?:0,
    calculoValorTotalGilRat: it.calculoValorTotalGilRat += it.listaPagamentosAnteriores.calculoValorTotalGilRat?.sum()?:0,
    calculoSobreBaseInssGilRat: it.calculoSobreBaseInssGilRat += it.listaPagamentosAnteriores.calculoSobreBaseInssGilRat?.sum()?:0,
    calculoValorDevido: it.calculoValorDevido += it.listaPagamentosAnteriores.calculoValorDevido?.sum()?:0,
    
    incidenciaBaseInss: it.incidenciaBaseInss += it.listaPagamentosAnteriores.incidenciaBaseInss?.sum()?:0,
    incidenciaValorInss: it.incidenciaValorInss += it.listaPagamentosAnteriores.incidenciaValorInss?.sum()?:0,
    incidenciaDevolucaoInss: it.incidenciaDevolucaoInss += it.listaPagamentosAnteriores.incidenciaDevolucaoInss?.sum()?:0,
    incidenciaBaseInssIndividual: it.incidenciaBaseInssIndividual += it.listaPagamentosAnteriores.incidenciaBaseInssIndividual?.sum()?:0,
    incidenciaValorInssIndividual: it.incidenciaValorInssIndividual += it.listaPagamentosAnteriores.incidenciaValorInssIndividual?.sum()?:0,
    incidenciaBaseInssEmpregador: it.incidenciaBaseInssEmpregador += it.listaPagamentosAnteriores.incidenciaBaseInssEmpregador?.sum()?:0,
    incidenciaSobreBaseInss: it.incidenciaSobreBaseInss += it.listaPagamentosAnteriores.incidenciaSobreBaseInss?.sum()?:0,
    incidenciaBaseInssEmpregadorIndividual: it.incidenciaBaseInssEmpregadorIndividual += it.listaPagamentosAnteriores.incidenciaBaseInssEmpregadorIndividual?.sum()?:0,
    incidenciaSobreBaseInssIndividual: it.incidenciaSobreBaseInssIndividual += it.listaPagamentosAnteriores.incidenciaSobreBaseInssIndividual?.sum()?:0,
    incidenciaSest: it.incidenciaSest += it.listaPagamentosAnteriores.incidenciaSest?.sum()?:0,
    incidenciaSenat: it.incidenciaSenat += it.listaPagamentosAnteriores.incidenciaSenat?.sum()?:0,
    incidenciaBaseInssGilRat: it.incidenciaBaseInssGilRat += it.listaPagamentosAnteriores.incidenciaBaseInssGilRat?.sum()?:0,
    incidenciaPatronalGilRat15: it.incidenciaPatronalGilRat15 += it.listaPagamentosAnteriores.incidenciaPatronalGilRat15?.sum()?:0,
    incidenciaPatronalGilRat20: it.incidenciaPatronalGilRat20 += it.listaPagamentosAnteriores.incidenciaPatronalGilRat20?.sum()?:0,
    incidenciaPatronalGilRat25: it.incidenciaPatronalGilRat25 += it.listaPagamentosAnteriores.incidenciaPatronalGilRat25?.sum()?:0,
    incidenciaValorTotalGilRat: it.incidenciaValorTotalGilRat += it.listaPagamentosAnteriores.incidenciaValorTotalGilRat?.sum()?:0,
    incidenciaSobreBaseInssGilRat: it.incidenciaSobreBaseInssGilRat += it.listaPagamentosAnteriores.incidenciaSobreBaseInssGilRat?.sum()?:0,
    incidenciaSalarioFamilia: it.incidenciaSalarioFamilia += it.listaPagamentosAnteriores.incidenciaSalarioFamilia?.sum()?:0,
    incidenciaSalarioMaternidade: it.incidenciaSalarioMaternidade += it.listaPagamentosAnteriores.incidenciaSalarioMaternidade?.sum()?:0,
    incidenciaValorDevido: it.incidenciaValorDevido += it.listaPagamentosAnteriores.incidenciaValorDevido?.sum()?:0,
    
    eventosDiferencaProventos: eventosDiferencaProventos,
    eventosDiferencaDescontos: eventosDiferencaDescontos,
    listaPagamentosAnteriores: it.listaPagamentosAnteriores,
    tributacaoPisCofins: tributacaoPisCofins,
  ]
  fonte.inserirLinha(registro)
}

def formatarCompetencia(pComp) {
  if (pComp) {
    return "${pComp[5..6]}/${pComp[0..3]}"
  }
  return ""
}

def getMapEventosFolhas(folhasIds) {
  fonteRemuneracoes.buscaEventosDeFolhas(campos: "folhaId, id, valorCalculado, classificacaoEvento, codigoEvento, classificacaoEvento, configuracaoEventoId, tipo, descricaoEvento", parametros: [folhasIds: folhasIds.join(',')]).each { 
    if (!mapaEventosDaFolha[it.folhaId]) {
      mapaEventosDaFolha[it.folhaId] = [it]  
    } else {
      mapaEventosDaFolha[it.folhaId] << it  
    }
  }
}

def getMediasVantagens() {
  listaMediasVantagens = []
  if (pProcessamentos == 'ANUAL') {
    listaMediasVantagens = Dados.folha.v2.mediasVantagens.busca(
      criterio: "grupoMediaVantagem = 'DECIMO_TERCEIRO' and exibirEmFolha = 'EVENTO_COMPOSICAO'",
      campos: "eventosComposicao(id, configuracaoEvento(codigo, id)), configuracaoEvento(id, codigo, descricao), id, tipoMediaVantagem, grupoMediaVantagem, exibirEmFolha, configuracaoCalculoMediaVantagem"
    ).collect { itemMediasVantagens ->
      itemMediasVantagens.eventosComposicao?.collect { eventos -> 
        eventos.configuracaoEvento?.codigo 
      }
    }.flatten().findAll { it != null }
  }
  return listaMediasVantagens
}

def getEventosFolha(pListaEventos) {
  dadosEventosFolhaAux = []
  pListaEventos.each { evt ->
    codIncidencia = null
    
    def itemConfig = mapConfigEventos[evt.configuracaoEventoId]
    if (itemConfig) {
      incidencia = itemConfig.incidenciaPrevidenciaSocialFeriasMes ?: itemConfig.incidenciaPrevidenciaSocial
      codIncidencia = getNumeroIncidencia(incidencia)
    }
    
    dadosEventosFolhaAux << [
      codigoEvento: evt.codigoEvento,
      descricaoEvento: evt.descricaoEvento,
      tipo: evt.tipo,
      valorCalculado: evt.valorCalculado,
      codIncidencia: codIncidencia,
      classificacaoEvento: evt.classificacaoEvento
    ]
  }
  return dadosEventosFolhaAux
}

def getIncidencia(pCodigos, abs = true, pTipos = ['VENCIMENTO','DESCONTO','INFORMATIVO_MAIS','INFORMATIVO_MENOS']) {
  valorFinal = dadosEventosFolha
  .findAll { it.codIncidencia in pCodigos && it.tipo in pTipos && !(it.codigoEvento in listaMediasVantagens) }
  .groupBy { it.tipo }
  .collect { tipo, eventos -> tipo in ['VENCIMENTO', 'INFORMATIVO_MAIS'] ? eventos.sum { it.valorCalculado } : -eventos.sum { it.valorCalculado } }
  .sum() ?: 0
  
  if (abs) {
    return valorFinal.abs()
  }
  return valorFinal
}

def getValorEventoFolha(identificadorFolha, criterio) {
  def valor = 0.00;
  if (identificadorFolha) {
    valor = eventosFolha.sum(0, { b -> criterio.contains(b.classificacaoEvento) ? b.valorCalculado : 0 })
  }
  return valor;
}

def getNumeroIncidencia(pIncidencia) {
  switch(pIncidencia) {
    case "NAO_E_BASE_DE_CALCULO": return 0 
    case "NAO_E_BASE_DE_CALCULO_EM_FUNCAO_DE_ACORDOS_INTERNACIONAIS_DE_PREVIDENCIA_SOCIAL": return 1
    case "SALARIO_CONTRIBUICAO_MENSAL": return 11
    case "SALARIO_CONTRIBUICAO_DECIMO_TERCEIRO_SALARIO": return 12
    case "SALARIO_CONTRIBUICAO_EXCLUSIVA_DO_EMPREGADOR_MENSAL": return 13
    case "SALARIO_CONTRIBUICAO_EXCLUSIVA_DO_EMPREGADOR_DECIMO_TERCEIRO_SALARIO": return 14
    case "EXCLUSIVA_DO_SEGURADO_MENSAL": return 15
    case "EXCLUSIVA_DO_SEGURADO_DECIMO_TERCEIRO_SALARIO": return 16
    case "SALARIO_MATERNIDADE_MENSAL_PAGO_PELO_EMPREGADOR": return 21
    case "SALARIO_MATERNIDADE_DECIMO_TERCEIRO_SALARIO_PAGO_PELO_EMPREGADOR": return 22
    case "AUXILIO_DOENCA_MENSAL_REGIME_PROPRIO_DE_PREVIDENCIA_SOCIAL": return 23
    case "AUXILIO_DOENCA_DECIMO_TERCEIRO_SALARIO_DOENCA_REGIME_PROPRIO_DE_PREVIDENCIA_SOCIAL": return 24
    case "SALARIO_MATERNIDADE_MENSAL_PAGO_PELO_INSS": return 25
    case "SALARIO_MATERNIDADE_DECIMO_TERCEIRO_SALARIO_PAGO_PELO_INSS": return 26
    case "CONTRIBUICAO_DESCONTADA_SALARIO_CONTRIBUICAO_MENSAL": return 31
    case "CONTRIBUICAO_DESCONTADA_SALARIO_CONTRIBUICAO_DECIMO_TERCEIRO_SALARIO": return 32
    case "SEST": return 34
    case "SENAT": return 35
    case "SALARIO_FAMILIA": return 51
    case "COMPLEMENTO_DE_SALARIO_MINIMO_REGIME_PROPRIO_DE_PREVIDENCIA_SOCIAL": return 61
    case "SUSPENCAO_INCIDENCIA_MENSAL": return 91
    case "SUSPENCAO_INCIDENCIA_DECIMO_TERCEIRO_SALARIO": return 92
    case "SALARIO_MATERNIDADE": return 93
    case "SALARIO_MATERNIDADE_DECIMO_TERCEIRO_SALARIO": return 94
    case "SUSPENCAO_INCIDENCIA_EXCLUSIVA_DO_EMPREGADOR_MENSAL": return 95
    case "SUSPENCAO_INCIDENCIA_EXCLUSIVA_DO_EMPREGADOR_DECIMO_TERCEIRO_SALARIO": return 96
    case "EXCLUSIVA_DO_EMPREGADOR_SALARIO_MATERNIDADE": return 97
    case "EXCLUSIVA_DO_EMPREGADOR_SALARIO_MATERNIDADE_DECIMO_TERCEIRO_SALARIO": return 98
    default: return null
  }
}

def formataCpfCnpj(pCpfCnpj){
  if (pCpfCnpj.length() == 11) {
    return pCpfCnpj.substring(0, 3) + '.' + pCpfCnpj.substring(3, 6) + '.' + pCpfCnpj.substring(6, 9) + '-' + pCpfCnpj.substring(9, 11)
  } else if (pCpfCnpj.length() == 14) {
    return pCpfCnpj.substring(0, 2) + '.' + pCpfCnpj.substring(2, 5) + '.' + pCpfCnpj.substring(5, 8) + '/' + pCpfCnpj.substring(8, 12) + '-' + pCpfCnpj.substring(12, 14)
  }
  return ""
}

retornar fonte