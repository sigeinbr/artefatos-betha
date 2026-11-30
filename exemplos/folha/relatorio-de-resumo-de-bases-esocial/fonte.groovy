utilParam = importar('utilitario_parametro')
histMatricula = importar('dados_historico_matricula')


esquema = [
  quebraCodigo: Esquema.caracter,
  quebraCampo: Esquema.caracter,
  descricaoQuebra: Esquema.caracter,
  organogramaCodigo: Esquema.caracter,
  organogramaDescricao: Esquema.caracter,
  organogramaCampo: Esquema.caracter,
  competencia: Esquema.caracter,
  processamento: Esquema.caracter,
  cnpjEntidade: Esquema.caracter,
  
  percentualIsencaoFilantropia: Esquema.numero,
  percentualInssEmpregador: Esquema.numero,
  percentualGilRat: Esquema.numero,
  
  baseInssPatronal: Esquema.numero,
  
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
MapOrganogramaCache = [:]
MapIncidenciaEventoCache = [:]
MapTipoEventoCache = [:]
MapConfiguracaoOrganogramaCache = [:]

fonte = Dados.dinamico.v2.novo(esquema)

pCompetencia = parametros.pCompetencia.valor
pProcessamentos = parametros.pProcessamentos.selecionado?.valor
pSepararAnteriores = parametros.pSepararAnteriores.selecionado?.valor
pMatriculas = parametros.pMatriculas.selecionados
pSelecaoAvancada = parametros.pSelecaoAvancada.selecionados
pOrdemQuebra = parametros.pOrdemQuebra.selecionado?.valor
pQuebra	= parametros.pQuebra.selecionado?.valor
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

manutencaoEstabelecimento = fonteManutencaoEstabelecimento.busca(criterio: "inicioVigencia <= '$pCompetencia'", campos: "encargosGeral(percentualIsencaoFilantropia, percentualInssEmpregador, percentualInssEmpregadorAutonomo, fap, percentualGilRat)", ordenacao: "inicioVigencia desc", primeiro:true)//?.encargosGeral?.percentualInssEmpregador?:0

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


//pMatriculas = []
if (pMatriculas) {
  criterioEcargos += " and matricula.id in (${pMatriculas.join(',')})" 
}

param = [selecaoAvancada: filtroSelecaoAvancada]

if(filtroSelecaoAvancada){ 
  param << [vigenciaHistoricaSelecao: competenciaLocalDate]
}

camposEncargos = "id, competencia, isMovimentoAnterior, isConselheiroTutelar, tipoProcessamento, subTipoProcessamento, "
camposEncargos += "matricula(id, tipo, situacao, codigoMatricula(numero, contrato), conselheiroTutelar(previdenciaFederal), estagiario(previdenciaFederal),funcionario(previdenciaFederal, ocorrenciaSefip, vinculoEmpregaticio(id, descricao, categoriaTrabalhador(codigoESocial)), cargo(id, descricao)), pessoa(nome), grupoFuncional(id, descricao), organograma(numero, descricao)), "
camposEncargos += "descontadoSegurado, descontadoSegurado13, devolucaoSegurado, abatimentoInss, inssFerias, inss, inss13Salario, excedenteInss, excedenteInss13Salario, configuracaoEncargosSociais(encargosGeral(percentualGilRat)), totalSest, totalSenat, abatimentoSalarioMaternidade, descontoHorasAuxMaternidade"

fonteRemuneracoes = Dados.folha.v2.remuneracoes;
mapaEventosDaFolha = [:]

pagamentosAnteriores = []

if (pProcessamentos == "MENSAL") {
  def criterioRemuneracao = "competencia = '$pCompetencia' and tipoProcessamento in ('MENSAL','RESCISAO') and subTipoProcessamento = 'COMPLEMENTAR'"
  def remuneracoesEncontradas = []
  
  if (pMatriculas) {
    pMatriculas.collate(100).each { loteMatriculas ->
      def critAux = criterioRemuneracao + " and matricula.id in (${loteMatriculas.join(',')})"
      remuneracoesEncontradas += fonteRemuneracoes.busca(
        campos: "id, pagamentoAnterior(id, competenciaDevida), pagamentoAnteriorParcela(id), tipoProcessamento, subTipoProcessamento, matricula(id)", 
        criterio: critAux, 
        parametros: param
      )
    }
  } else {
    remuneracoesEncontradas = fonteRemuneracoes.busca(
      campos: "id, pagamentoAnterior(id, competenciaDevida), pagamentoAnteriorParcela(id), tipoProcessamento, subTipoProcessamento, matricula(id)", 
      criterio: criterioRemuneracao, 
      parametros: param
    )
  }
  
  def idsRemuneracoes = remuneracoesEncontradas
  .findAll { it.pagamentoAnterior?.competenciaDevida?.toString() == pCompetencia }
  .collect { it?.id }
  .unique()
  
  if (idsRemuneracoes) {
    idsRemuneracoes.collate(100).each { loteIdsRemuneracoes ->
      pagamentosAnteriores += fonteEncargosInssFgts.busca(
        campos: camposEncargos, 
        criterio: "id in (${loteIdsRemuneracoes.join(',')})"
      )
    }
  }
  listIdsFolhas = pagamentosAnteriores.collect { it.id }.unique()
  
  listIdsFolhas.collate(50).each { listIds -> 
    getMapEventosFolhas(listIds)
  }
  pagamentosAnteriores = pagamentosAnteriores.groupBy{ it.matricula.id }
}



dadosEncargosInssFgts = fonteEncargosInssFgts.busca(criterio: criterioEcargos, campos: camposEncargos, parametros: param, ordenacao: "matricula.id asc").groupBy { it.matricula.id }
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
listIdsFolhas = dadosEncargosInssFgts.values().id.flatten().unique()

if(pagamentosAnteriores){
  listIdsFolhas.removeAll(listIdsFolhasPagAnt)
}

listIdsFolhas.collate(50).each { listIds -> 
  getMapEventosFolhas(listIds)
}




dadosEncargosInssFgts.each { idMatricula, itemEncargos ->
  //imprimir itemEncargos
  
  if (mapMatriculasHistoricas && mapMatriculasHistoricas[idMatricula]) {
    matricula = mapMatriculasHistoricas[idMatricula]
  } else {
    matricula = itemEncargos[0].matricula
  }
  //imprimir "matricula: " + JSON.escrever(matricula)
  
  conselheiroOuAutonomo = (itemEncargos.isConselheiroTutelar[0] || matricula.tipo.equals("AUTONOMO") || matricula.tipo.equals("ESTAGIARIO"))
  
  if (itemEncargos.isConselheiroTutelar[0]) {
    previdenciaFederal = matricula.conselheiroTutelar.previdenciaFederal
  } else {
    previdenciaFederal = matricula?.funcionario?.previdenciaFederal 
    ?: matricula?.estagiario?.previdenciaFederal 
    ?: false
  }
  //imprimir "previdenciaFederal: " + previdenciaFederal
  //imprimir "conselheiroOuAutonomo: " + conselheiroOuAutonomo
  
  
  if (matricula.tipo != 'AUTONOMO' && matricula.tipo != 'ESTAGIARIO' && !previdenciaFederal) {
    return
  }
  
  
  listaIdsAnteriores = []
  idsComplementar = itemEncargos.findAll { it.tipoProcessamento in ["MENSAL", "RESCISAO"] && it.subTipoProcessamento == "COMPLEMENTAR"}.id
  if (idsComplementar) {
    fonteRemuneracoes.busca(criterio: "id in (${idsComplementar.join(',')})", campos: "id, isPagamentoMesAnterior").each{
      if (it.isPagamentoMesAnterior) {
        listaIdsAnteriores << it.id
      }
    }
    if (listaIdsAnteriores) {
      itemEncargos = itemEncargos.findAll { !(it.id in listaIdsAnteriores) } 
      if (!itemEncargos) {
        return
      }
    }
  }
  
  listaPagamentosAnteriores = []
  
  
  if (pProcessamentos == "MENSAL") {
    if (pagamentosAnteriores[idMatricula]) {
      
      if (pSepararAnteriores == "NAO") {
        itemEncargos.addAll(pagamentosAnteriores[idMatricula])
        
      } else {
        
        pagamentosAnteriores[idMatricula].each { item ->
          eventosFolha = []
          basesFolha = []
          if (mapaEventosDaFolha[item.id]) {
            eventosFolha += mapaEventosDaFolha[item.id]
          }
          basesFolha += fonteRemuneracoes.buscaComposicoesBasesFolha(criterio: "base.classificacao in ('INSS_13_SALARIO', 'INSS_FERIAS', 'INSS')", campos: "siglaBase, valor, classificacaoBaseCalculo, codigoEvento, descricaoEvento",parametros:[idFolha: item.id]).collect { it }
          
          valorIncidencias = 0
          getDiferencas() //Alimenta as variaveis "valorIncidencias" e "eventosDiferenca"
          def anterior = getValorFolhas([item])
          anterior.remove("listaPagamentosAnteriores") // evita o aninhamento recursivo
          listaPagamentosAnteriores << anterior
          
        }
      }
    }
  }
  
  
  
  
  eventosFolha = []
  basesFolha = []
  itemEncargos.each { item ->
    if (mapaEventosDaFolha[item.id]) {
      eventosFolha += mapaEventosDaFolha[item.id]
    }
    basesFolha += fonteRemuneracoes.buscaComposicoesBasesFolha(criterio: "base.classificacao in ('INSS_13_SALARIO', 'INSS_FERIAS', 'INSS')", campos: "siglaBase, valor, classificacaoBaseCalculo, codigoEvento, descricaoEvento",parametros:[idFolha: item.id]).collect { it }//.groupBy{ it.siglaBase }
  }
  
  valorIncidencias = 0
  getDiferencas() //Alimenta as variaveis "valorIncidencias" e "eventosDiferenca" 
  dados += getValorFolhas(itemEncargos)
}

def getDiferencas() {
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
  
  
  
  // Eventos que apresentam diferença: //
  eventosDiferenca += basesFolha.findAll { 
    !(listaIncidenciasEventos.codigoEvento.contains(it.codigoEvento)) && !(it.codigoEvento.toInteger() in [5, 8])//Eventos 5 e 8 devem ser padrões
  }
  
  
  //imprimir "eventosDiferenca: " + eventosDiferenca
  eventosDiferenca += listaIncidenciasEventos.findAll { !(basesFolha.codigoEvento.contains(it.codigoEvento)) }
  
  eventosDiferenca += basesFolha.findAll { base ->
    listaIncidenciasEventos.any { incidencia ->
      if (incidencia.codigoEvento == base.codigoEvento && Math.abs(incidencia.valorCalculado) != Math.abs(base.valor)) {
        //imprimir "BASE - Diferença encontrada para o evento: ${base}. Valor Base: ${base.valor}, Valor Incidência: ${incidencia.valorCalculado}"
        return true
      }
      return false
    }
  }
  eventosDiferenca += listaIncidenciasEventos.findAll { incidencia ->
    basesFolha.any { base ->
      if (base.codigoEvento == incidencia.codigoEvento && Math.abs(base.valor) != Math.abs(incidencia.valorCalculado)) {
        //imprimir "INCIDENCIA - Diferença encontrada para o evento: ${incidencia}. Valor Incidência: ${incidencia.valorCalculado}, Valor Base: ${base.valor}"
        return true
      }
      return false
    }
  }
  eventosDiferenca += dadosEventosFolha.findAll { (it.classificacaoEvento == "INSS" && it.codIncidencia != 31) || (it.classificacaoEvento == "INSS13SAL" && it.codIncidencia != 32)}
  eventosDiferenca += dadosEventosFolha.findAll { (it.classificacaoEvento == "PRORROGAUXMAT11770" && !(it.codIncidencia in [11,12,13,14,15]))}
  eventosDiferenca += dadosEventosFolha.findAll { (it.classificacaoEvento == "BASINSSOUTEMP" && it.codIncidencia in [11,12,13,14,15]) || (it.classificacaoEvento == "BASINSSOUTEMP13SAL" && it.codIncidencia in [11,12,13,14,15,32])}
  eventosDiferenca += dadosEventosFolha.findAll { (it.classificacaoEvento == "BASINSSDV" && it.codIncidencia in [11,12,13,14,15]) || (it.classificacaoEvento == "BASINSSDV13SAL" && it.codIncidencia in [11,12,13,14,15,32])}
  
}


def getValorFolhas(itemEncargos) {
  
  //imprimir itemEncargos
  
  inss = itemEncargos.inss.sum()
  inss13Salario = itemEncargos.inss13Salario.sum()
  inssFerias = itemEncargos.inssFerias.sum()
  abatimentoInss = itemEncargos.abatimentoInss.sum()
  abatimentoSalarioMaternidade = itemEncargos.abatimentoSalarioMaternidade.sum()
  descontoHorasAuxMaternidade = itemEncargos.descontoHorasAuxMaternidade?.sum()
  
  // Pegando eventos
  salarioFamiliaCeletista = getValorEventoFolha(itemEncargos.id, ['SALFAMCEL']) //Salário família celetista
  salarioFamiliaEspecial = getValorEventoFolha(itemEncargos.id, ['SALFAMESP']) //Salário família especial
  salarioFamiliaAMaior = getValorEventoFolha(itemEncargos.id, ['SALFAMPAGMAIOR']) //Salário família pago a maior 
  abatimentoSalarioMaternidade13 = getValorEventoFolha(itemEncargos.id, ['ABATSALM13']) //Abatimento salário maternidade 13º salário
  descontoHorasAuxMaternidade13 = getValorEventoFolha(itemEncargos.id, ['DESCHAUXMAT13SAL']) //Abatimento salário maternidade 13º salário
  baseInssOutrasEmpresas = getValorEventoFolha(itemEncargos.id, ['BASINSSOUTEMPAUTONOMO']) //Base INSS outras empresas de autônomo
  baseInssOutrasEmpresas13 = getValorEventoFolha(itemEncargos.id, ['BASINSSOUTEMPAUTONOMO13SAL']) //Base INSS outras empresas de autônomo 13º salário
  prorrogAuxMat11770 = getValorEventoFolha(itemEncargos.id, ['PRORROGAUXMAT11770']) //Prorrog. do aux. maternidade - Lei 11770/2008
  
  
  ocorrenciaSefip = matricula.funcionario.ocorrenciaSefip
  numeroMatricula = matricula.codigoMatricula.numero + "/" + matricula.codigoMatricula.contrato
  contratoMatricula = matricula.codigoMatricula.contrato
  nome = matricula.pessoa.nome
  eSocialCategoria = itemEncargos[0].matricula.funcionario.vinculoEmpregaticio.categoriaTrabalhador.codigoESocial 
  competencia = itemEncargos[0].competencia?.toString()
  
  // Base INSS
  baseInss = 0
  if ( !(inss + inssFerias < 0) ) {
    baseInss = (inss + inssFerias) - abatimentoInss 
  }

  baseInssPatronal = 0
  if (baseInss > 0) {
    baseInssPatronal = 0.2 * baseInss
  }
  
  // Valor do INSS
  valorInss = itemEncargos.descontadoSegurado.sum()
  
  // Base do INSS 13º salário
  baseInss13 = inss13Salario - baseInssOutrasEmpresas13
  
  
  // Valor do INSS 13º salário
  valorInss13 = itemEncargos.descontadoSegurado13.sum()
  
  
  // Devolução INSS
  devolucaoINSS = itemEncargos.devolucaoSegurado.sum()
  
  
  // Base GILRAT 
  baseGilRat = 0
  if (ocorrenciaSefip in ["EXPOSTO_APOSENTADORIA_15_ANOS", "EXPOSTO_APOSENTADORIA_20_ANOS", "EXPOSTO_APOSENTADORIA_25_ANOS"]) {
    baseGilRat = (baseInss + baseInss13) - (abatimentoSalarioMaternidade + descontoHorasAuxMaternidade + abatimentoSalarioMaternidade13 + descontoHorasAuxMaternidade13)
  }
  
  if (competenciaDataFinal > competencia2015 && baseGilRat > 0) {
    baseGilRat = baseGilRat - prorrogAuxMat11770
  }
  
  // Valor INSS GILRAT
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
  
  // SEST
  sest = itemEncargos.totalSest.sum()
  
  // SENAT
  senat = itemEncargos.totalSenat.sum()
  
  // Salário Família
  salarioFamilia = salarioFamiliaEspecial + salarioFamiliaCeletista - salarioFamiliaAMaior 
  
  
  // Salário Maternidade  
  salarioMaternidade = 0
  if (pProcessamentos == "MENSAL") {
    horasAuxMaternidadeNaoPagas = getValorEventoFolha(itemEncargos.id, ['HAUXMATNPAG']) //Horas aux. maternidade não pagas
    salarioMaternidade = abatimentoSalarioMaternidade + horasAuxMaternidadeNaoPagas
    if (itemEncargos.findAll { it.tipoProcessamento.equals("RESCISAO") }) {
      salarioMaternidade += abatimentoSalarioMaternidade13
    }
  } else {
    salarioMaternidade = abatimentoSalarioMaternidade13
  }
  
  
  // Diferença
  diferenca = inss + inssFerias + inss13Salario - valorIncidencias
  
  
  
  
  
  // *************************** SUMÁRIO ********************************
  
  //Coluna 1 - Valores de cálculo
  
  //Valor total da base INSS – Segurados
  calculoBaseInss = 0
  if (!conselheiroOuAutonomo) {
    if (pProcessamentos == "MENSAL") { 
      calculoBaseInss = baseInss
      //if (matricula.situacao == "DEMITIDO") { DE-18470
      calculoBaseInss += baseInss13 
      //}
    } else {
      calculoBaseInss = baseInss13
    }
  }
  
  
  //Valor total descontado INSS - Segurados
  calculoValorInss = 0
  if (!conselheiroOuAutonomo) {
    if (pProcessamentos == "MENSAL") {
      calculoValorInss = valorInss
      //if (matricula.situacao == "DEMITIDO") { DE-18470
      calculoValorInss += valorInss13
      // }
    } else {
      calculoValorInss = valorInss13
    }
  }
  
  
  //Valor total da base de INSS – Contribuintes Individuais
  calculoBaseInssIndividual = 0
  if (conselheiroOuAutonomo) {
    if (pProcessamentos == "MENSAL") { 
      calculoBaseInssIndividual = baseInss
      if (matricula.situacao == "DEMITIDO") {
        calculoBaseInssIndividual += baseInss13
      }
    } else {
      calculoBaseInssIndividual = baseInss13
    }
  }
  
  
  //Valor total descontado INSS – Contribuintes Individuais
  calculoValorInssIndividual = 0
  if (conselheiroOuAutonomo) {
    if (pProcessamentos == "MENSAL") { 
      calculoValorInssIndividual = valorInss
      if (matricula.situacao == "DEMITIDO") {
        calculoValorInssIndividual += valorInss13
      }
    } else {
      calculoValorInssIndividual = valorInss13
    }
  }
  
  
  //Valor total da base de INSS Empregador – Segurados 
  calculoBaseInssEmpregador = 0
  if (!conselheiroOuAutonomo) { 
    if (pProcessamentos == "MENSAL") {
      if ( !(inss + inssFerias < 0) ) {
        calculoBaseInssEmpregador = baseInss - (abatimentoSalarioMaternidade + descontoHorasAuxMaternidade)
      }
      //if (matricula.situacao == "DEMITIDO") { DE-18470
      calculoBaseInssEmpregador += baseInss13 - (abatimentoSalarioMaternidade13 + descontoHorasAuxMaternidade13)
      //}
      
      if (competenciaDataFinal > competencia2015) {
        calculoBaseInssEmpregador = calculoBaseInssEmpregador - prorrogAuxMat11770
      }
      
    } else {
      calculoBaseInssEmpregador = baseInss13 - (abatimentoSalarioMaternidade13 + descontoHorasAuxMaternidade13)
    }
  }
  
  
  //Valor total da contribuição de INSS Empregador – Segurados
  calculoSobreBaseInss = 0
  if (calculoBaseInssEmpregador > 0 && percentualInssEmpregador > 0) {
    calculoSobreBaseInss = calculoBaseInssEmpregador / 100 * percentualInssEmpregador
  }
  
  
  //Valor total da base de INSS Empregador – Contribuintes Individuais
  calculoBaseInssEmpregadorIndividual = 0
  
  if (conselheiroOuAutonomo) {
    if (pProcessamentos == "MENSAL") { 
      calculoBaseInssEmpregadorIndividual = inss + inssFerias
      if (matricula.situacao == "DEMITIDO") { 
        calculoBaseInssEmpregadorIndividual += inss13Salario
      }
    } else {
      calculoBaseInssEmpregadorIndividual = inss13Salario
    }
  }
  
  
  //Valor total da contribuição de INSS Empregador – Contribuintes Individuais
  calculoSobreBaseInssIndividual = 0
  if (calculoBaseInssEmpregadorIndividual > 0 && percentualInssEmpregadorAutonomo > 0) {
    calculoSobreBaseInssIndividual = calculoBaseInssEmpregadorIndividual / 100 * percentualInssEmpregadorAutonomo
  }
  
  
  //Valor total da base de INSS – GILRAT
  calculoBaseInssGilRat = 0
  if (ocorrenciaSefip in ["EXPOSTO_APOSENTADORIA_15_ANOS", "EXPOSTO_APOSENTADORIA_20_ANOS", "EXPOSTO_APOSENTADORIA_25_ANOS"]) {
    calculoBaseInssGilRat = calculoBaseInssEmpregador
  }
  
  
  //Contribuição patronal – GILRAT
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
  
  
  //Valor Total GILRAT
  calculoValorTotalGilRat = calculoPatronalGilRat15 + calculoPatronalGilRat20 + calculoPatronalGilRat25
  
  //Valor total da contribuição de INSS Empregador – GILART Ajustado
  calculoSobreBaseInssGilRat = 0
  if (calculoBaseInssEmpregador > 0) {
    calculoSobreBaseInssGilRat = calculoBaseInssEmpregador / 100 * percentualGilRat
  }
  
  //Valor Devido à Previdência Social
  calculoValorDevidoBruto = calculoValorInss + calculoValorInssIndividual + calculoSobreBaseInss + calculoSobreBaseInssIndividual + sest + senat + calculoValorTotalGilRat + calculoSobreBaseInssGilRat - (salarioFamilia + salarioMaternidade) - devolucaoINSS
  
  valorIsencaoFilantropia = (percentualIsencaoFilantropia / 100) * calculoValorDevidoBruto ?: 0
  
  calculoValorDevido = calculoValorDevidoBruto - valorIsencaoFilantropia
  
  
  // Coluna 2 - Valores incidências:
  //inssIncidencia = getIncidencia([11, 12, 15, 16, 21, 22], ["VENCIMENTO", "INFORMATIVO_MAIS"])
  
  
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
  
  //Valor total da base INSS – Segurados
  incidenciaBaseInss = 0
  if (!conselheiroOuAutonomo) {  
    //incidenciaBaseInss = inssIncidencia - getIncidencia([11, 12, 15, 16, 21, 22, 91, 92, 93, 94], ["DESCONTO", "INFORMATIVO_MENOS"])
    if (!(inssIncidendiaSegurado < 0)) {
      incidenciaBaseInss = (inssIncidendiaSegurado + incidenciaSalarioMaternidadeMais) - (incidenciaSalarioMaternidadeMenos + baseInssOutrasEmpresasIncidenciaSegurado)
    }
    incidenciaBaseInss += inss13IncidendiaSegurado - baseInssOutrasEmpresas13IncidenciaSegurado
  }
  
  //Valor total descontado INSS - Segurados
  incidenciaValorInss = 0
  if (!conselheiroOuAutonomo) {
    incidenciaValorInss = descontadoSeguradoIncidencia
  }
  
  
  //Valor total da devolução de INSS
  incidenciaDevolucaoInss = getIncidencia([31], true, ["VENCIMENTO"])
  
  
  //Valor total da base de INSS – Contribuintes Individuais
  incidenciaBaseInssIndividual = 0
  if (conselheiroOuAutonomo) {    
    //incidenciaBaseInssIndividual = inssIncidencia - getIncidencia([11, 12, 15, 16, 21, 22, 91, 92, 93, 94], ["DESCONTO", "INFORMATIVO_MENOS"])
    if (!(inssIncidendiaSegurado < 0)) {
      incidenciaBaseInssIndividual = (inssIncidendiaSegurado + incidenciaSalarioMaternidadeMais) - (incidenciaSalarioMaternidadeMenos + baseInssOutrasEmpresasIncidenciaSegurado)
    }
    incidenciaBaseInssIndividual += inss13IncidendiaSegurado - baseInssOutrasEmpresas13IncidenciaSegurado
    
  }
  
  
  //Valor total descontado INSS – Contribuintes Individuais
  incidenciaValorInssIndividual = 0
  if (conselheiroOuAutonomo) {
    incidenciaValorInssIndividual = descontadoSeguradoIncidencia
  }
  
  
  //Valor total da base de INSS Empregador – Segurados 
  incidenciaBaseInssEmpregador = 0
  if (!conselheiroOuAutonomo) {
    //incidenciaBaseInssEmpregador = getIncidencia([11, 12, 13, 14], ["VENCIMENTO", "INFORMATIVO_MAIS"]) - getIncidencia([11, 12, 13, 14, 21, 22, 95, 96, 97, 98], ["DESCONTO", "INFORMATIVO_MENOS"])
    if (!(inssIncidendiaEmpregador < 0)) {
      incidenciaBaseInssEmpregador = inssIncidendiaEmpregador - (incidenciaSalarioMaternidadeMenos + baseInssOutrasEmpresasIncidenciaEmpregador)
    }
    incidenciaBaseInssEmpregador += inss13IncidendiaEmpregador - baseInssOutrasEmpresas13IncidenciaEmpregador
    
    if (competenciaDataFinal > competencia2015 && incidenciaBaseInssEmpregador > 0) {
      incidenciaBaseInssEmpregador = incidenciaBaseInssEmpregador - prorrogAuxMat11770
    }
    
  }
  
  
  //Valor total da contribuição de INSS Empregador – Segurados
  incidenciaSobreBaseInss = 0
  if (incidenciaBaseInssEmpregador > 0 && percentualInssEmpregador > 0) {
    incidenciaSobreBaseInss = incidenciaBaseInssEmpregador / 100 * percentualInssEmpregador
  }
  
  
  //Valor total da base de INSS Empregador – Contribuintes Individuais
  incidenciaBaseInssEmpregadorIndividual = 0
  if (conselheiroOuAutonomo) {
    //incidenciaBaseInssEmpregadorIndividual = getIncidencia([11, 12, 13, 14], ["VENCIMENTO", "INFORMATIVO_MAIS"]) - getIncidencia([11, 12, 13, 14, 21, 22, 95, 96, 97, 98], ["DESCONTO", "INFORMATIVO_MENOS"])
    if (!(inssIncidendiaEmpregador < 0)) {
      incidenciaBaseInssEmpregadorIndividual = inssIncidendiaEmpregador - (incidenciaSalarioMaternidadeMenos + baseInssOutrasEmpresasIncidenciaEmpregador)
    }
    incidenciaBaseInssEmpregadorIndividual += inss13IncidendiaEmpregador - baseInssOutrasEmpresas13IncidenciaEmpregador
  }
  
  
  //Valor total da contribuição de INSS Empregador – Contribuintes Individuais
  incidenciaSobreBaseInssIndividual = 0
  if (incidenciaBaseInssEmpregadorIndividual > 0 && percentualInssEmpregadorAutonomo > 0) {
    incidenciaSobreBaseInssIndividual = incidenciaBaseInssEmpregadorIndividual / 100 * percentualInssEmpregadorAutonomo
  }
  
  
  //Valor total SEST
  incidenciaSest = getIncidencia([34])
  
  
  //Valor total SENAT
  incidenciaSenat = getIncidencia([35])
  
  
  //Valor total da base de INSS – GILRAT
  incidenciaBaseInssGilRat = 0
  if (ocorrenciaSefip in ["EXPOSTO_APOSENTADORIA_15_ANOS", "EXPOSTO_APOSENTADORIA_20_ANOS", "EXPOSTO_APOSENTADORIA_25_ANOS"]) {
    incidenciaBaseInssGilRat = incidenciaBaseInssEmpregador
  }
  
  
  //Contribuição patronal – GILRAT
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
  
  
  //Valor Total GILRAT
  incidenciaValorTotalGilRat = incidenciaPatronalGilRat15 + incidenciaPatronalGilRat20 + incidenciaPatronalGilRat25
  
  
  //Valor total da contribuição de INSS Empregador – GILRAT Ajustado
  incidenciaSobreBaseInssGilRat = 0
  if (incidenciaBaseInssEmpregador > 0) {
    incidenciaSobreBaseInssGilRat = incidenciaBaseInssEmpregador / 100 * percentualGilRat
  }
  
  
  //Valor total do abatimento Salário Família
  incidenciaSalarioFamilia = getIncidencia([51])
  
  //Valor total do abatimento Salário Maternidade
  incidenciaSalarioMaternidade = getIncidencia([21, 22])
  
  
  //Valor Devido à Previdência Social
  
  calculoIncidenciaValorDevido = incidenciaValorInss + incidenciaValorInssIndividual + incidenciaSobreBaseInss + incidenciaSobreBaseInssIndividual + incidenciaSest + incidenciaSenat + incidenciaValorTotalGilRat + incidenciaSobreBaseInssGilRat - (incidenciaSalarioMaternidade + incidenciaSalarioFamilia) - incidenciaDevolucaoInss
  
  valorIsencaoFilantropia = (percentualIsencaoFilantropia / 100) * calculoIncidenciaValorDevido ?: 0
  
  incidenciaValorDevido = calculoIncidenciaValorDevido - valorIsencaoFilantropia
  
  // ------------ LOG ------------ //
  // 'Valor total da base INSS – Segurados'
  if(calculoBaseInss != incidenciaBaseInss){
    imprimir "------------ LOG ------------"
    imprimir "Diferença em 'Valor total da base INSS – Segurados'"
    imprimir "Valor calculado na Base: " + calculoBaseInss
    imprimir "Valor incidencia: " + incidenciaBaseInss
    imprimir "Matrícula com diferença: " + matricula
  }
  
  
  
  //DefinindoQuebra
  //Novo relatório: quebra pelo organograma principal e detalhe pelo organograma da matrícula.
  //Os cálculos continuam por matrícula, porém a saída é consolidada por organograma.
  descricaoQuebra = "Estrutura organizacional"

  def dadosOrganogramaCache = buscaOrganogramaPrincipal(matricula?.organograma?.numero)

  if (dadosOrganogramaCache && dadosOrganogramaCache != "-") {
    quebraCodigo = dadosOrganogramaCache.numero
    quebraCampo = dadosOrganogramaCache.descricao
  } else {
    quebraCodigo = matricula.organograma.numero
    quebraCampo = matricula.organograma.numero + " - " + matricula.organograma.descricao
  }

  organogramaCodigo = matricula.organograma.numero
  organogramaDescricao = matricula.organograma.descricao
  organogramaCampo = organogramaCodigo + " - " + organogramaDescricao

  dado = [
    quebraCodigo: quebraCodigo,
    quebraCampo: quebraCampo,
    descricaoQuebra: descricaoQuebra,
    organogramaCodigo: organogramaCodigo,
    organogramaDescricao: organogramaDescricao,
    organogramaCampo: organogramaCampo,
    competencia: formatarCompetencia(competencia),
    competenciaSorted: competencia,
    
    percentualIsencaoFilantropia: percentualIsencaoFilantropia,
    percentualInssEmpregador: percentualInssEmpregador,
    percentualInssEmpregadorAutonomo: percentualInssEmpregadorAutonomo,
    percentualGilRat: percentualGilRat,
    
    baseInssPatronal: (baseInssPatronal < 0) ? 0 : baseInssPatronal,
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
  //imprimir dado
  return dado
} 


if (pDiferenca == "SIM") {
  dados = dados.findAll { it.diferenca != 0 }
}

dados = dados.sort { o1, o2 ->
  o1.quebraCodigo <=> o2.quebraCodigo ?:
  o1.organogramaCodigo <=> o2.organogramaCodigo
}


//Consolida as matrículas por organograma da matrícula dentro da quebra do organograma principal.
//A saída passa a ter uma linha por organograma, sem matrícula e sem nome de funcionário.
def camposNumericosResumoOrganograma = [
  'baseInssPatronal',
  'baseInss',
  'valorInss',
  'baseInss13',
  'valorInss13',
  'devolucaoINSS',
  'baseGilRat',
  'valorInssGilRat',
  'sest',
  'senat',
  'salarioFamilia',
  'salarioMaternidade',
  'diferenca',
  'calculoBaseInss',
  'calculoValorInss',
  'calculoBaseInssIndividual',
  'calculoValorInssIndividual',
  'calculoBaseInssEmpregador',
  'calculoSobreBaseInss',
  'calculoBaseInssEmpregadorIndividual',
  'calculoSobreBaseInssIndividual',
  'calculoBaseInssGilRat',
  'calculoPatronalGilRat15',
  'calculoPatronalGilRat20',
  'calculoPatronalGilRat25',
  'baseGilRat15',
  'baseGilRat20',
  'baseGilRat25',
  'calculoValorTotalGilRat',
  'calculoSobreBaseInssGilRat',
  'calculoValorDevido',
  'incidenciaBaseInss',
  'incidenciaValorInss',
  'incidenciaDevolucaoInss',
  'incidenciaBaseInssIndividual',
  'incidenciaValorInssIndividual',
  'incidenciaBaseInssEmpregador',
  'incidenciaSobreBaseInss',
  'incidenciaBaseInssEmpregadorIndividual',
  'incidenciaSobreBaseInssIndividual',
  'incidenciaSest',
  'incidenciaSenat',
  'incidenciaBaseInssGilRat',
  'incidenciaPatronalGilRat15',
  'incidenciaPatronalGilRat20',
  'incidenciaPatronalGilRat25',
  'incidenciaValorTotalGilRat',
  'incidenciaSobreBaseInssGilRat',
  'incidenciaSalarioFamilia',
  'incidenciaSalarioMaternidade',
  'incidenciaValorDevido'
]

dados = dados
.groupBy { registro ->
  [
    quebraCodigo: registro.quebraCodigo ?: registro.quebraCampo,
    organogramaCodigo: registro.organogramaCodigo ?: registro.organogramaCampo
  ]
}
.collect { chaveOrganograma, registrosOrganograma ->
  primeiroRegistro = registrosOrganograma[0]
  resumo = [:]

  resumo << primeiroRegistro
  resumo.listaPagamentosAnteriores = []

  camposNumericosResumoOrganograma.each { campo ->
    resumo[campo] = registrosOrganograma.sum { registro ->
      valorRegistro = registro[campo] ?: 0
      valorAnterior = registro.listaPagamentosAnteriores ? (registro.listaPagamentosAnteriores[campo]?.sum() ?: 0) : 0
      return valorRegistro + valorAnterior
    } ?: 0
  }

  return resumo
}

eventosDiferencaProventos = [].toSet()
eventosDiferencaDescontos = [].toSet()

eventosDiferenca.unique().each {
  
  tipo = fonteConfiguracaoEvento.busca(criterio: "codigo = $it.codigoEvento",campos: "tipo", primeiro: true)?.tipo
  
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
    quebraCodigo: it.quebraCodigo,
    quebraCampo: it.quebraCampo,
    descricaoQuebra: it.descricaoQuebra,
    organogramaCodigo: it.organogramaCodigo,
    organogramaDescricao: it.organogramaDescricao,
    organogramaCampo: it.organogramaCampo,
    competencia: it.competencia,
    
    percentualIsencaoFilantropia: it.percentualIsencaoFilantropia,
    percentualInssEmpregador: it.percentualInssEmpregador,
    percentualInssEmpregadorAutonomo: it.percentualInssEmpregadorAutonomo,
    percentualGilRat: it.percentualGilRat,
    
    baseInssPatronal: it.baseInssPatronal ?: 0,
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
  //imprimir registro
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
  pListaEventos.each {
    codIncidencia = getIncidenciaEvento(it.configuracaoEventoId)

    dadosEventosFolhaAux << [
      codigoEvento: it.codigoEvento,
      descricaoEvento: it.descricaoEvento,
      tipo: it.tipo,
      valorCalculado: it.valorCalculado,
      codIncidencia: codIncidencia,
      classificacaoEvento: it.classificacaoEvento
    ]
  }
  return dadosEventosFolhaAux
}

def getIncidenciaEvento(configuracaoEventoId) {
  if (!configuracaoEventoId) {
    return null
  }

  if (MapIncidenciaEventoCache.containsKey(configuracaoEventoId)) {
    return MapIncidenciaEventoCache[configuracaoEventoId]
  }

  codIncidencia = null
  fonteConfiguracaoEvento.busca(
    criterio: "id = $configuracaoEventoId",
    campos: "incidenciaPrevidenciaSocial, incidenciaPrevidenciaSocialFeriasMes"
  ).each { itemConfiguracaoEvento ->
    incidencia = itemConfiguracaoEvento?.incidenciaPrevidenciaSocialFeriasMes ?: itemConfiguracaoEvento.incidenciaPrevidenciaSocial
    codIncidencia = getNumeroIncidencia(incidencia)
  }

  MapIncidenciaEventoCache[configuracaoEventoId] = codIncidencia
  return codIncidencia
}

def getTipoEvento(codigoEvento) {
  if (!codigoEvento) {
    return null
  }

  if (MapTipoEventoCache.containsKey(codigoEvento)) {
    return MapTipoEventoCache[codigoEvento]
  }

  tipoEvento = fonteConfiguracaoEvento.busca(
    criterio: "codigo = $codigoEvento",
    campos: "tipo",
    primeiro: true
  )?.tipo

  MapTipoEventoCache[codigoEvento] = tipoEvento
  return tipoEvento
}

/*def getIncidenciaParcial(pCodigos, pTipos) {
return dadosEventosFolha.findAll { it.codIncidencia in pCodigos && it.tipo in pTipos }?.valorCalculado.sum()?:0
}*/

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
    case "NAO_E_BASE_DE_CALCULO": 
    return 0 
    case "NAO_E_BASE_DE_CALCULO_EM_FUNCAO_DE_ACORDOS_INTERNACIONAIS_DE_PREVIDENCIA_SOCIAL":
    return 1
    case "SALARIO_CONTRIBUICAO_MENSAL":
    return 11
    case "SALARIO_CONTRIBUICAO_DECIMO_TERCEIRO_SALARIO":
    return 12
    case "SALARIO_CONTRIBUICAO_EXCLUSIVA_DO_EMPREGADOR_MENSAL":
    return 13
    case "SALARIO_CONTRIBUICAO_EXCLUSIVA_DO_EMPREGADOR_DECIMO_TERCEIRO_SALARIO":
    return 14
    case "EXCLUSIVA_DO_SEGURADO_MENSAL":
    return 15
    case "EXCLUSIVA_DO_SEGURADO_DECIMO_TERCEIRO_SALARIO":
    return 16
    case "SALARIO_MATERNIDADE_MENSAL_PAGO_PELO_EMPREGADOR":
    return 21
    case "SALARIO_MATERNIDADE_DECIMO_TERCEIRO_SALARIO_PAGO_PELO_EMPREGADOR":
    return 22
    case "AUXILIO_DOENCA_MENSAL_REGIME_PROPRIO_DE_PREVIDENCIA_SOCIAL":
    return 23
    case "AUXILIO_DOENCA_DECIMO_TERCEIRO_SALARIO_DOENCA_REGIME_PROPRIO_DE_PREVIDENCIA_SOCIAL":
    return 24
    case "SALARIO_MATERNIDADE_MENSAL_PAGO_PELO_INSS":
    return 25
    case "SALARIO_MATERNIDADE_DECIMO_TERCEIRO_SALARIO_PAGO_PELO_INSS":
    return 26
    case "CONTRIBUICAO_DESCONTADA_SALARIO_CONTRIBUICAO_MENSAL": 
    return 31
    case "CONTRIBUICAO_DESCONTADA_SALARIO_CONTRIBUICAO_DECIMO_TERCEIRO_SALARIO": 
    return 32
    case "SEST": 
    return 34
    case "SENAT": 
    return 35
    case "SALARIO_FAMILIA": 
    return 51
    case "COMPLEMENTO_DE_SALARIO_MINIMO_REGIME_PROPRIO_DE_PREVIDENCIA_SOCIAL": 
    return 61
    case "SUSPENCAO_INCIDENCIA_MENSAL": 
    return 91
    case "SUSPENCAO_INCIDENCIA_DECIMO_TERCEIRO_SALARIO": 
    return 92
    case "SALARIO_MATERNIDADE": 
    return 93
    case "SALARIO_MATERNIDADE_DECIMO_TERCEIRO_SALARIO": 
    return 94
    case "SUSPENCAO_INCIDENCIA_EXCLUSIVA_DO_EMPREGADOR_MENSAL": 
    return 95
    case "SUSPENCAO_INCIDENCIA_EXCLUSIVA_DO_EMPREGADOR_DECIMO_TERCEIRO_SALARIO": 
    return 96
    case "EXCLUSIVA_DO_EMPREGADOR_SALARIO_MATERNIDADE": 
    return 97
    case "EXCLUSIVA_DO_EMPREGADOR_SALARIO_MATERNIDADE_DECIMO_TERCEIRO_SALARIO": 
    return 98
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


def buscaOrganogramaPrincipal(value) {
  if (value == null) {
    return "-"
  }

  if (MapOrganogramaCache.containsKey(value)) {
    return MapOrganogramaCache[value]
  }

  def unidadeOrga = "-"

  fonteOrganogramas = Dados.pessoal.v2.organogramas
  dadosOrganogramaAtual = fonteOrganogramas.busca(
    criterio: "numero = '${value}'",
    campos: "configuracao(id), numero"
  ).collect { it }

  if (!dadosOrganogramaAtual) {
    MapOrganogramaCache[value] = unidadeOrga
    return unidadeOrga
  }

  idConfiguracaoOrganograma = dadosOrganogramaAtual[0]?.configuracao?.id

  if (!idConfiguracaoOrganograma) {
    MapOrganogramaCache[value] = unidadeOrga
    return unidadeOrga
  }

  if (!MapConfiguracaoOrganogramaCache.containsKey(idConfiguracaoOrganograma)) {
    orgaDigitosNivel1 = 0
    orgaDigitosNivel2 = 0

    Dados.pessoal.v2.configuracoesOrganogramas.busca(
      criterio: "id = $idConfiguracaoOrganograma",
      campos: "id, niveis(descricao, nivel, quantidadeDigitos)"
    ).each { itemConfiguracao ->
      itemConfiguracao.niveis.each { n ->
        if (n.nivel == 1) {
          orgaDigitosNivel1 = n.quantidadeDigitos
        }

        if (n.nivel == 2) {
          orgaDigitosNivel2 = n.quantidadeDigitos
        }
      }
    }

    MapConfiguracaoOrganogramaCache[idConfiguracaoOrganograma] = [
      nivel1: orgaDigitosNivel1,
      nivel2: orgaDigitosNivel2
    ]
  }

  configCache = MapConfiguracaoOrganogramaCache[idConfiguracaoOrganograma]
  orgaDigitosNivel1 = configCache.nivel1 ?: 0
  orgaDigitosNivel2 = configCache.nivel2 ?: 0

  if (orgaDigitosNivel1 == 0) {
    MapOrganogramaCache[value] = unidadeOrga
    return unidadeOrga
  }

  organogramaPrincipal = value.esquerda(orgaDigitosNivel1)
  organogramaPrincipal = organogramaPrincipal + '0'.repetir(orgaDigitosNivel2)

  unidadeOrga = fonteOrganogramas.busca(
    criterio: "numero = '${organogramaPrincipal}'",
    campos: "camposAdicionais.padrao(seq), numero, descricao"
  ).collect {
    [
      descricao: it.descricao,
      numero   : it.numero,
      ordem    : it.camposAdicionais.padrao.seq
    ]
  }[0] ?: "-"

  MapOrganogramaCache[value] = unidadeOrga

  return unidadeOrga
}


retornar fonte