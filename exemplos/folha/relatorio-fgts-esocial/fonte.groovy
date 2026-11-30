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
  
  percentualInssEmpregador: Esquema.numero,
  percentualGilRat: Esquema.numero,
  
  baseFgtsMensal: Esquema.numero,
  valorFgtsMensal: Esquema.numero,
  baseFgts13: Esquema.numero,
  valorFgts13: Esquema.numero,
  baseFgtsMesRescisao: Esquema.numero,
  valorFgtsMesRescisao: Esquema.numero,
  baseFgtsMesRescisao13: Esquema.numero,
  valorFgtsMesRescisao13: Esquema.numero,
  baseAvisoPrevio: Esquema.numero,
  valorAvisoPrevio: Esquema.numero,
  diferenca: Esquema.numero,
  
  calculoBaseFgtsMensal: Esquema.numero,
  calculoValorFgtsMensal: Esquema.numero,
  calculoBaseFgts13: Esquema.numero,
  calculoValorFgts13: Esquema.numero,
  calculoBaseFgtsMensalAnterior: Esquema.numero,
  calculoValorFgtsMensalAnterior: Esquema.numero,
  calculoBaseFgts13Anterior: Esquema.numero,
  calculoValorFgts13Anterior: Esquema.numero,
  calculoBaseFgtsMensalAprendiz: Esquema.numero,
  calculoValorFgtsMensalAprendiz: Esquema.numero,
  calculoBaseFgts13Aprendiz: Esquema.numero,
  calculoValorFgts13Aprendiz: Esquema.numero,
  calculoBaseFgtsMensalAprendizAnterior: Esquema.numero,
  calculoValorFgtsMensalAprendizAnterior: Esquema.numero,
  calculoBaseFgts13AprendizAnterior: Esquema.numero,
  calculoValorFgts13AprendizAnterior: Esquema.numero,
  calculoBaseFgtsMesRescisao: Esquema.numero,
  calculoValorFgtsMesRescisao: Esquema.numero,
  calculoBaseFgtsMesRescisao13: Esquema.numero,
  calculoValorFgtsMesRescisao13: Esquema.numero,
  calculoBaseAvisoPrevio: Esquema.numero,
  calculoValorAvisoPrevio: Esquema.numero,
  calculoBaseFgtsMesRescisaoAnterior: Esquema.numero,
  calculoValorFgtsMesRescisaoAnterior: Esquema.numero,
  calculoBaseFgtsMesRescisao13Anterior: Esquema.numero,
  calculoValorFgtsMesRescisao13Anterior: Esquema.numero,
  calculoBaseAvisoPrevioAnterior: Esquema.numero,
  calculoValorAvisoPrevioAnterior: Esquema.numero,
  calculoBaseFgtsMesRescisaoAprendiz: Esquema.numero,
  calculoValorFgtsMesRescisaoAprendiz: Esquema.numero,
  calculoBaseFgtsMesRescisao13Aprendiz: Esquema.numero,
  calculoValorFgtsMesRescisao13Aprendiz: Esquema.numero,
  calculoBaseAvisoPrevioAprendiz: Esquema.numero,
  calculoValorAvisoPrevioAprendiz: Esquema.numero,
  calculoBaseFgtsMesRescisaoAprendizAnterior: Esquema.numero,
  calculoValorFgtsMesRescisaoAprendizAnterior: Esquema.numero,
  calculoBaseFgtsMesRescisao13AprendizAnterior: Esquema.numero,
  calculoValorFgtsMesRescisao13AprendizAnterior: Esquema.numero,
  calculoBaseAvisoPrevioAprendizAnterior: Esquema.numero,
  calculoValorAvisoPrevioAprendizAnterior: Esquema.numero,
  calculoTotalDevido: Esquema.numero,
  
  incidenciaBaseFgtsMensal: Esquema.numero,
  incidenciaValorFgtsMensal: Esquema.numero,
  incidenciaBaseFgts13: Esquema.numero,
  incidenciaValorFgts13: Esquema.numero,
  incidenciaBaseFgtsMensalAnterior: Esquema.numero,
  incidenciaValorFgtsMensalAnterior: Esquema.numero,
  incidenciaBaseFgts13Anterior: Esquema.numero,
  incidenciaValorFgts13Anterior: Esquema.numero,
  incidenciaBaseFgtsMensalAprendiz: Esquema.numero,
  incidenciaValorFgtsMensalAprendiz: Esquema.numero,
  incidenciaBaseFgts13Aprendiz: Esquema.numero,
  incidenciaValorFgts13Aprendiz: Esquema.numero,
  incidenciaBaseFgtsMensalAprendizAnterior: Esquema.numero,
  incidenciaValorFgtsMensalAprendizAnterior: Esquema.numero,
  incidenciaBaseFgts13AprendizAnterior: Esquema.numero,
  incidenciaValorFgts13AprendizAnterior: Esquema.numero,
  incidenciaBaseFgtsMesRescisao: Esquema.numero,
  incidenciaValorFgtsMesRescisao: Esquema.numero,
  incidenciaBaseFgtsMesRescisao13: Esquema.numero,
  incidenciaValorFgtsMesRescisao13: Esquema.numero,
  incidenciaBaseAvisoPrevio: Esquema.numero,
  incidenciaValorAvisoPrevio: Esquema.numero,
  incidenciaBaseFgtsMesRescisaoAnterior: Esquema.numero,
  incidenciaValorFgtsMesRescisaoAnterior: Esquema.numero,
  incidenciaBaseFgtsMesRescisao13Anterior: Esquema.numero,
  incidenciaValorFgtsMesRescisao13Anterior: Esquema.numero,
  incidenciaBaseAvisoPrevioAnterior: Esquema.numero,
  incidenciaValorAvisoPrevioAnterior: Esquema.numero,
  incidenciaBaseFgtsMesRescisaoAprendiz: Esquema.numero,
  incidenciaValorFgtsMesRescisaoAprendiz: Esquema.numero,
  incidenciaBaseFgtsMesRescisao13Aprendiz: Esquema.numero,
  incidenciaValorFgtsMesRescisao13Aprendiz: Esquema.numero,
  incidenciaBaseAvisoPrevioAprendiz: Esquema.numero,
  incidenciaValorAvisoPrevioAprendiz: Esquema.numero,
  incidenciaBaseFgtsMesRescisaoAprendizAnterior: Esquema.numero,
  incidenciaValorFgtsMesRescisaoAprendizAnterior: Esquema.numero,
  incidenciaBaseFgtsMesRescisao13AprendizAnterior: Esquema.numero,
  incidenciaValorFgtsMesRescisao13AprendizAnterior: Esquema.numero,
  incidenciaBaseAvisoPrevioAprendizAnterior: Esquema.numero,
  incidenciaValorAvisoPrevioAprendizAnterior: Esquema.numero,
  incidenciaTotalDevido: Esquema.numero,
  
  
  eventosDiferencaProventos: Esquema.objeto([
    codigo: Esquema.caracter,
    descricao: Esquema.caracter
  ]),
  eventosDiferencaDescontos: Esquema.objeto([
    codigo: Esquema.caracter,
    descricao: Esquema.caracter
  ]),
  
  listaPagamentosAnteriores: Esquema.objeto([
    competencia: Esquema.caracter,
    baseFgtsMensal: Esquema.numero,
    valorFgtsMensal: Esquema.numero,
    baseFgts13: Esquema.numero,
    valorFgts13: Esquema.numero,
    baseFgtsMesRescisao: Esquema.numero,
    valorFgtsMesRescisao: Esquema.numero,
    baseFgtsMesRescisao13: Esquema.numero,
    valorFgtsMesRescisao13: Esquema.numero,
    baseAvisoPrevio: Esquema.numero,
    valorAvisoPrevio: Esquema.numero,
    diferenca: Esquema.numero,
  ]),
]

dados = []
eventosDiferenca = []

fonte = Dados.dinamico.v2.novo(esquema)

pCompetencia = parametros.pCompetencia.valor
pVencimentoFGTS = parametros.pVencimentoFGTS.valor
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
pCategoria = parametros.pCategoria.selecionado?.valor

competenciaDataFinal = utilParam.retornaInicioFimMes(pCompetencia).fim
pCompetencia = competenciaDataFinal.format('yyyy-MM')
competenciaLocalDate = competenciaDataFinal?.formatar("yyyy-MM-dd") + 'T00:00:00.000'
competenciaFim = competenciaDataFinal?.formatar("yyyy-MM-dd")



//pSelecaoAvancada = []
filtroSelecaoAvancada = ''
if (pSelecaoAvancada) {
  filtroSelecaoAvancada = "id in (${pSelecaoAvancada.join(',')})"
}

fonteEntidade = Dados.pessoal.v2.entidade;
fontePagamentoAnterior = Dados.folha.v2.pagamentoAnterior;
fonteEncargosInssFgts = Dados.folha.v2.encargosInssFgts;
fonteCadastroRescisao = Dados.'folha-minhafolha'.v2.cadastroRescisao;
fonteMotivosRescisao = Dados.folha.v2.motivosRescisao;
fonteRemuneracoes = Dados.folha.v2.remuneracoes
fonteConfiguracaoEvento = Dados.folha.v2.configuracaoEvento;
fonteMatricula = Dados.pessoal.v2.matriculas
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

cnpjEntidade = formataCpfCnpj(fonteEntidade.buscaEntidade(criterio: "id = $contextoExecucao.idEntidade",campos: "cnpj", primeiro: true)?.cnpj)

criterioEcargos = "competencia = '$pCompetencia'" 

if (pProcessamentos == "ANUAL") {
  criterioEcargos += " and tipoProcessamento = 'DECIMO_TERCEIRO_SALARIO'"
} else {
  criterioEcargos += " and (tipoProcessamento in ('MENSAL','RESCISAO') or (tipoProcessamento in ('DECIMO_TERCEIRO_SALARIO') and subTipoProcessamento = 'ADIANTAMENTO'))"
}
//pMatriculas = []
if (pMatriculas) {
  criterioEcargos += " and matricula.id in (${pMatriculas.join(',')})" 
}


camposEncargos = "id, competencia, tipoProcessamento, subTipoProcessamento, "
camposEncargos += "matricula(id, situacao, codigoMatricula(numero, contrato), funcionario(ocorrenciaSefip, vinculoEmpregaticio(id, descricao, categoriaTrabalhador(codigoESocial)), cargo(id, descricao)), pessoa(id, nome), grupoFuncional(id, descricao), organograma(numero, descricao)), "
camposEncargos += "fgtsFerias, fgts, fgts13Salario, fgtsAvisoPrevio, devolucaoFgts13Salario, aliquotaFgts"

fonteRemuneracoes = Dados.folha.v2.remuneracoes;
mapaEventosDaFolha = [:]

pagamentosAnteriores = []
if (pProcessamentos == "MENSAL") {
  criterioRemuneracao = "tipoProcessamento in ('MENSAL','RESCISAO') and subTipoProcessamento = 'COMPLEMENTAR'"
  fontePagamentoAnterior.busca(criterio: "competenciaDevida = '$pCompetencia'" ).each { itemPagamentoAnterior ->
    matriculasId = pMatriculas ? pMatriculas : itemPagamentoAnterior.matriculas.id
    matriculasId.collate(100).each { itemMat ->
      criterioRemuneracaoAux = criterioRemuneracao + " and matricula.id in (${itemMat.join(',')})"
      
      
      fonteRemuneracoes.busca(campos: "id, pagamentoAnteriorParcela(id), tipoProcessamento, subTipoProcessamento", criterio: criterioRemuneracaoAux).each{ itemRemuneracoes ->
        //imprimir itemRemuneracoes
        if (itemRemuneracoes.pagamentoAnteriorParcela.id in itemPagamentoAnterior.parcelas.id) {
          pagamentosAnteriores += fonteEncargosInssFgts.busca(campos: camposEncargos, criterio: "id = $itemRemuneracoes.id")
        }
      }
    }
  }
  listIdsFolhas = pagamentosAnteriores.collect { it.id }.unique()
  
  listIdsFolhas.collate(50).each { listIds -> 
    getMapEventosFolhas(listIds)
  }
  pagamentosAnteriores = pagamentosAnteriores.groupBy{ it.matricula.id }
}

param = [selecaoAvancada: filtroSelecaoAvancada]

if(filtroSelecaoAvancada){ 
  param << [vigenciaHistoricaSelecao: competenciaLocalDate]
}


dadosEncargosInssFgts = fonteEncargosInssFgts.busca(criterio: criterioEcargos, campos: camposEncargos, parametros: param, ordenacao: "matricula.id asc").groupBy { it.matricula.id }
listIdsMatriculas = dadosEncargosInssFgts.keySet()
listIdsFolhas = dadosEncargosInssFgts.values().id.flatten().unique()
//imprimir "listIdsMatriculas: " + listIdsMatriculas
if (pagamentosAnteriores) {
  pagamentosAnteriores?.keySet().each { 
    //imprimir "it: " + it
    if ( !(listIdsMatriculas.contains(it)) ) {
      dadosEncargosInssFgts[it] = [
        [
          id: 0,
          matricula: pagamentosAnteriores[it].matricula[0],
          tipoProcessamento: "MENSAL",
          subTipoProcessamento: "INTEGRAL",
          fgts: 0,
          fgts13Salario: 0,
          fgtsAvisoPrevio: 0,
        ]
      ]
    }
  }
}

//imprimir "pagamentosAnteriores: " + pagamentosAnteriores

mapRescisoes = [:]
mapMovitosRescisoes = [:]

listIdsMatriculas.collate(100).each { listId ->
  fonteCadastroRescisao.busca(criterio: "matricula.id in (${listId.join(',')}) and data <= $competenciaFim", campos: "data, motivoRescisaoId, matriculaId", ordenacao: "data desc").each { 
    if (!mapRescisoes[it.matriculaId]) {
      mapRescisoes[it.matriculaId] = [
        motivoRescisaoId: it.motivoRescisaoId,
        dataRescisao: it.data
      ]
    }
  }
}

mapRescisoes.values().motivoRescisaoId.collate(100).each { listId ->
  fonteMotivosRescisao.busca(criterio: "id in (${listId.join(',')})",campos: "motivoeSocial, id, descricao").each{ 
    mapMovitosRescisoes[it.id] = [
      motivo: getNumeroMotivo(it.motivoeSocial),
    ]
  }
}


mapMatriculasHistoricas = histMatricula.getMapHistoricos(listIdsMatriculas, competenciaLocalDate)



listIdsFolhas.collate(50).each { listIds -> 
  getMapEventosFolhas(listIds)
}

motivosMultaFgts = [2, 3, 5, 6, 14, 17, 23, 26, 27, 33]

dadosEncargosInssFgts.each { idMatricula, itemEncargos ->
  //imprimir itemEncargos
  
  if (mapMatriculasHistoricas && mapMatriculasHistoricas[idMatricula]) {
    matricula = mapMatriculasHistoricas[idMatricula]
  } else {
    matricula = itemEncargos[0].matricula
  }
  
  
  
  if (!matricula.funcionario.optanteFgts) {
    return
  }
  
  eSocialCategoria = itemEncargos[0].matricula.funcionario.vinculoEmpregaticio.categoriaTrabalhador.codigoESocial 
  
  if (pCategoria == "APRENDIZ") {
    if (eSocialCategoria != "103") {
      return
    }
  } else if (pCategoria == "FUNCIONARIOS") {
    if (eSocialCategoria == "103") {
      return
    }
  }
  // imprimir "#####################################"
  // imprimir itemEncargos[0].matricula.pessoa.nome
  
  
  
  rescisao = null
  motivoRescisao = null
  dataRescisao = null
  dataRescisaoAcrescida = null
  
  if (matricula.situacao == "DEMITIDO") {
    rescisao = mapRescisoes[idMatricula]
    if (rescisao) {
      motivoRescisao = mapMovitosRescisoes[rescisao.motivoRescisaoId]?.motivo
      dataRescisao = rescisao.dataRescisao
      dataRescisaoAcrescida = dataRescisao + 10.dias
    }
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
        pagamentosAnteriores[idMatricula].collate(10).each { grupo ->
          grupo.each { item ->
            eventosFolha = []
            basesFolha = []
            dadosEventosFolhaRescisao = []
            
            if (mapaEventosDaFolha[item.id]) {
              eventosFolha += mapaEventosDaFolha[item.id]
              
              if (item.tipoProcessamento in ["DECIMO_TERCEIRO_SALARIO", "RESCISAO"]) {
                dadosEventosFolhaRescisao << getEventosFolha(mapaEventosDaFolha[item.id])
              }
            }
            
            basesFolha += fonteRemuneracoes.buscaComposicoesBasesFolha(criterio: "base.classificacao in ('FGTS_13_SALARIO', 'FGTS_FERIAS', 'FGTS', 'FGTS_AVISO_PREVIO')", campos: "siglaBase, valor, classificacaoBaseCalculo, codigoEvento, descricaoEvento",parametros:[idFolha: item.id]).collect { it }
            
            dadosEventosFolhaRescisao = dadosEventosFolhaRescisao.flatten()
            valorIncidencias = 0
            getDiferencas() //Alimenta as variaveis "valorIncidencias" e "eventosDiferenca"
            listaPagamentosAnteriores += getValorFolhas([item], true)
          }
          
          
        }
      }
    }
  } 
  
  
  eventosFolha = []
  basesFolha = []
  dadosEventosFolhaRescisao = []
  itemEncargos.each { item ->
    if (mapaEventosDaFolha[item.id]) {
      eventosFolha += mapaEventosDaFolha[item.id]
      if (item.tipoProcessamento in ["DECIMO_TERCEIRO_SALARIO", "RESCISAO"]) {
        dadosEventosFolhaRescisao << getEventosFolha(mapaEventosDaFolha[item.id])
      }
    }
    
    basesFolha += fonteRemuneracoes.buscaComposicoesBasesFolha(criterio: "base.classificacao in ('FGTS_13_SALARIO', 'FGTS_FERIAS', 'FGTS', 'FGTS_AVISO_PREVIO')", campos: "siglaBase, valor, classificacaoBaseCalculo, codigoEvento, descricaoEvento",parametros:[idFolha: item.id]).collect { it }
  }
  dadosEventosFolhaRescisao = dadosEventosFolhaRescisao.flatten()
  valorIncidencias = 0
  
  getDiferencas() //Alimenta as variaveis "valorIncidencias" e "eventosDiferenca" 
  dados += getValorFolhas(itemEncargos)
}


def getDiferencas() {
  dadosEventosFolha = getEventosFolha(eventosFolha)
  
  //dadosEventosFolha = dadosEventosFolha.findAll { it.codigoEvento in basesFolha.codigoEvento }
  
  listaIncidenciasEventos = dadosEventosFolha.findAll { it.codIncidencia in [11, 12, 21] && it.codigoEvento != 168 } 
  // imprimir "listaIncidenciasEventos: " + listaIncidenciasEventos
  //  imprimir "basesFolha: " + basesFolha
  //imprimir "dadosEventosFolha: " + dadosEventosFolha
  valorIncidencias = 0
  listaIncidenciasEventos.each {
    if (it.tipo in ['VENCIMENTO', 'INFORMATIVO_MAIS']) {
      valorIncidencias += it.valorCalculado
    } else {
      valorIncidencias -= it.valorCalculado
    }
  }
  
  eventosDiferenca += basesFolha.findAll { !(listaIncidenciasEventos.codigoEvento.contains(it.codigoEvento)) }
  eventosDiferenca += listaIncidenciasEventos.findAll { !(basesFolha.codigoEvento.contains(it.codigoEvento)) }
  eventosDiferenca += dadosEventosFolha.findAll { (it.codigoEvento != 36 && it.classificacaoEvento == "FGTS" && it.codIncidencia != 11) || (it.codigoEvento != 37 && it.classificacaoEvento == "FGTS13SAL" && it.codIncidencia != 12)}
  eventosDiferenca += dadosEventosFolha.findAll { (it.classificacaoEvento == "FGTSAVPRE" && it.codIncidencia != 21)}
  eventosDiferenca += dadosEventosFolha.findAll { (it.classificacaoEvento == "FGTSSOBFERIAS" && it.codIncidencia != 00)}
  eventosDiferenca += dadosEventosFolha.findAll { evento ->
    evento.codIncidencia == 12 && basesFolha.find { base -> 
      base.codigoEvento == evento.codigoEvento && 
        base.classificacaoBaseCalculo in ["FGTS", "FGTS_AVISO_PREVIO"]}}
  eventosDiferenca += dadosEventosFolha.findAll { evento ->
    evento.codIncidencia == 11 && basesFolha.find { base -> 
      base.codigoEvento == evento.codigoEvento && 
        base.classificacaoBaseCalculo in ["FGTS_13_SALARIO"]}}
  eventosDiferenca += dadosEventosFolha.findAll { evento ->
    evento.codIncidencia == 21 && !basesFolha.find { base -> 
      base.codigoEvento == evento.codigoEvento && 
        base.classificacaoBaseCalculo == "FGTS_AVISO_PREVIO"}}
}


def getValorFolhas(itemEncargos, anterior=false) {
  
  competencia = itemEncargos[0]?.competencia?.toString()
  baseCalculoRescisao = itemEncargos.findAll { it.tipoProcessamento == "RESCISAO" }
  fgts13SalarioAdiantamentoDif = 0
  
  fgts13SalarioAdiantamento = 0
  if (pProcessamentos == "MENSAL") {
    itemAdiantamento13 = itemEncargos.findAll { it.tipoProcessamento == "DECIMO_TERCEIRO_SALARIO" }
    itemAdiantamentoFgts13 = itemAdiantamento13 + itemEncargos.findAll {
      //it.tipoProcessamento == "MENSAL" && it.competencia.toString().endsWith("-12")
      it.tipoProcessamento == "MENSAL" && (it.fgts13Salario ?: 0) > 0
    }
    fgts13SalarioAdiantamento = itemAdiantamentoFgts13.fgts13Salario?.sum()?:0
    fgts13SalarioAdiantamentoDif = itemAdiantamento13.fgts13Salario?.sum()?:0
    itemEncargos = itemEncargos.minus(itemAdiantamento13)
  } 
  
  fgts = itemEncargos.fgts?.sum()?:0
  fgts13Salario = itemEncargos.fgts13Salario?.sum()?:0
  fgtsAvisoPrevio = itemEncargos.fgtsAvisoPrevio?.sum()?:0
  fgtsRescisao = baseCalculoRescisao.fgts?.sum()?:0
  
  nomeSocial = getNomeSocial(matricula.pessoa.id)
  ocorrenciaSefip = matricula.funcionario.ocorrenciaSefip
  numeroMatricula = matricula.codigoMatricula.numero + "/" + matricula.codigoMatricula.contrato
  contratoMatricula = matricula.codigoMatricula.contrato
  nome = matricula.pessoa.nome
  
  //Base FGTS Mensal
  baseFgtsMensal = 0
  
  if (pProcessamentos == "MENSAL") { 
    if (rescisao) {     
      if ( !(motivosMultaFgts.contains(motivoRescisao)) ) {
        baseFgtsMensal = fgts + fgtsAvisoPrevio
        
      } else if (dataRescisaoAcrescida > pVencimentoFGTS) {
        baseFgtsMensal = fgts 
        
      }
      
    } else {
      baseFgtsMensal = fgts + fgtsAvisoPrevio
      
    }
  }
  
  //Valor FGTS Mensal
  valorFgtsMensal = 0
  if (baseFgtsMensal > 0) {
    if (eSocialCategoria == "103") {
      valorFgtsMensal = Numeros.trunca(baseFgtsMensal * 0.02, 2)
    } else {
      valorFgtsMensal = Numeros.trunca(baseFgtsMensal * 0.08, 2)
    }
  }
  
  
  //Base FGTS 13º Salário
  baseFgts13 = 0
  if (pProcessamentos == "MENSAL") { 
    baseFgts13 = fgts13SalarioAdiantamento    
    
    if (rescisao && !(motivosMultaFgts.contains(motivoRescisao))) {
      baseFgts13 += fgts13Salario
    }
  } else {
    //if (eSocialCategoria != "103") {
    baseFgts13 = fgts13Salario
    // }
  }
  imprimir "baseFgts13" + baseFgts13
  
  //Valor FGTS 13º Salário
  valorFgts13 = 0
  if (baseFgts13 > 0) {
    if (eSocialCategoria == "103") {
      valorFgts13 = Numeros.trunca(baseFgts13 * 0.02, 2)
    } else {
      valorFgts13 = Numeros.trunca(baseFgts13 * 0.08, 2)      
    }
  }
  
  imprimir "valorFgts13" + valorFgts13
  
  //Base FGTS Rescisão
  baseFgtsMesRescisao = 0
  if (pProcessamentos == "MENSAL" && rescisao && motivosMultaFgts.contains(motivoRescisao) && dataRescisaoAcrescida <= pVencimentoFGTS) {
    baseFgtsMesRescisao = fgtsRescisao 
  }
  
  
  //Valor FGTS Rescisão
  valorFgtsMesRescisao = 0
  if (baseFgtsMesRescisao > 0) {
    if (eSocialCategoria == "103") {
      valorFgtsMesRescisao = Numeros.trunca(baseFgtsMesRescisao * 0.02, 2)
    } else {
      valorFgtsMesRescisao = Numeros.trunca(baseFgtsMesRescisao * 0.08, 2)
    }
  }
  
  
  //Base FGTS 13º Salário Rescisão
  baseFgtsMesRescisao13 = 0
  if (pProcessamentos == "MENSAL" && rescisao && motivosMultaFgts.contains(motivoRescisao)) {
    baseFgtsMesRescisao13 = fgts13Salario 
  }
  
  
  //Valor FGTS 13º Salário Rescisão
  valorFgtsMesRescisao13 = 0
  if (baseFgtsMesRescisao13 > 0) {
    if (eSocialCategoria == "103") {
      valorFgtsMesRescisao13 = Numeros.trunca(baseFgtsMesRescisao13 * 0.02, 2)
    } else {
      valorFgtsMesRescisao13 = Numeros.trunca(baseFgtsMesRescisao13 * 0.08, 2)
    }
  }
  
  
  //Base FGTS Aviso prévio indenizado
  baseAvisoPrevio = 0
  if (pProcessamentos == "MENSAL" && rescisao && motivosMultaFgts.contains(motivoRescisao)) {
    baseAvisoPrevio = fgtsAvisoPrevio 
  }
  
  
  //Valor FGTS Aviso prévio indenizado
  valorAvisoPrevio = 0
  if (baseAvisoPrevio > 0) {
    if (eSocialCategoria == "103") {
      valorAvisoPrevio = Numeros.trunca(baseAvisoPrevio * 0.02, 2)
    } else {
      valorAvisoPrevio = Numeros.trunca(baseAvisoPrevio * 0.08, 2)
    }
  }
  
  
  //Diferença
  diferenca = fgts + fgts13Salario + fgtsAvisoPrevio + fgts13SalarioAdiantamentoDif - valorIncidencias
  
  
  
  
  // *************************** SUMÁRIO ********************************
  
  //Coluna 1 - Valores de cálculo
  
  //Total Base FGTS Mensal
  calculoBaseFgtsMensal = 0
  if (eSocialCategoria != "103") { 
    calculoBaseFgtsMensal = baseFgtsMensal
  }
  
  //Total Valor FGTS Mensal
  calculoValorFgtsMensal = 0
  if (eSocialCategoria != "103") { 
    calculoValorFgtsMensal = valorFgtsMensal
  }
  
  //Total Base FGTS 13º Salário
  calculoBaseFgts13 = 0
  if (eSocialCategoria != "103") { 
    calculoBaseFgts13 = baseFgts13
  }
  
  //Total Valor FGTS 13º Salário
  calculoValorFgts13 = 0
  if (eSocialCategoria != "103") { 
    calculoValorFgts13 = valorFgts13
  }
  
  //Total Base FGTS Mensal - Aprendiz/contrato Verde e Amarelo
  calculoBaseFgtsMensalAprendiz = 0
  if (eSocialCategoria == "103") { 
    calculoBaseFgtsMensalAprendiz = baseFgtsMensal
  }
  
  //Total Valor FGTS Mensal - Aprendiz/contrato Verde e Amarelo
  calculoValorFgtsMensalAprendiz = 0
  if (eSocialCategoria == "103") { 
    calculoValorFgtsMensalAprendiz = valorFgtsMensal
  }
  
  //Total Base FGTS 13º Salário - Aprendiz/contrato Verde e Amarelo
  calculoBaseFgts13Aprendiz = 0
  if (eSocialCategoria == "103") { 
    calculoBaseFgts13Aprendiz = baseFgts13
  }
  
  //Total Valor FGTS 13º Salário - Aprendiz/contrato Verde e Amarelo
  calculoValorFgts13Aprendiz = 0
  if (eSocialCategoria == "103") { 
    calculoValorFgts13Aprendiz = valorFgts13
  }
  
  //Total Base FGTS mês da rescisão
  calculoBaseFgtsMesRescisao = 0
  if (eSocialCategoria != "103") { 
    calculoBaseFgtsMesRescisao = baseFgtsMesRescisao
  }
  
  //Total Valor FGTS mês da rescisão
  calculoValorFgtsMesRescisao = 0
  if (eSocialCategoria != "103") { 
    calculoValorFgtsMesRescisao = valorFgtsMesRescisao
  }
  
  //Total Base FGTS 13º Salário Rescisório
  calculoBaseFgtsMesRescisao13 = 0
  if (eSocialCategoria != "103") { 
    calculoBaseFgtsMesRescisao13 = baseFgtsMesRescisao13
  }
  
  //Total Valor FGTS 13º Salário Rescisório
  calculoValorFgtsMesRescisao13 = 0
  if (eSocialCategoria != "103") { 
    calculoValorFgtsMesRescisao13 = valorFgtsMesRescisao13
  }
  
  //Total Base FGTS  aviso prévio indenizado
  calculoBaseAvisoPrevio = 0
  if (eSocialCategoria != "103") { 
    calculoBaseAvisoPrevio = baseAvisoPrevio
  }
  
  //Total Valor FGTS  aviso prévio indenizado
  calculoValorAvisoPrevio = 0
  if (eSocialCategoria != "103") { 
    calculoValorAvisoPrevio = valorAvisoPrevio
  }
  
  //Total Base FGTS mês da rescisão - Aprendiz/contrato Verde e Amarelo
  calculoBaseFgtsMesRescisaoAprendiz = 0
  if (eSocialCategoria == "103") { 
    calculoBaseFgtsMesRescisao = baseFgtsMesRescisao
  }
  
  //Total Valor FGTS mês da rescisão - Aprendiz/contrato Verde e Amarelo
  calculoValorFgtsMesRescisaoAprendiz = 0
  if (eSocialCategoria == "103") { 
    calculoValorFgtsMesRescisao = valorFgtsMesRescisao
  }
  
  //Total Base FGTS 13º Salário Rescisório - Aprendiz/contrato Verde e Amarelo
  calculoBaseFgtsMesRescisao13Aprendiz = 0
  if (eSocialCategoria == "103") { 
    calculoBaseFgtsMesRescisao13 = baseFgtsMesRescisao13
  }
  
  //Total Valor FGTS 13º Salário Rescisório - Aprendiz/contrato Verde e Amarelo
  calculoValorFgtsMesRescisao13Aprendiz = 0
  if (eSocialCategoria == "103") { 
    calculoValorFgtsMesRescisao13 = valorFgtsMesRescisao13
  }
  
  //Total Base FGTS  aviso prévio indenizado - Aprendiz/contrato Verde e Amarelo
  calculoBaseAvisoPrevioAprendiz = 0
  if (eSocialCategoria == "103") { 
    calculoBaseAvisoPrevio = baseAvisoPrevio
  }
  
  //Total Valor FGTS  aviso prévio indenizado - Aprendiz/contrato Verde e Amarelo
  calculoValorAvisoPrevioAprendiz = 0
  if (eSocialCategoria == "103") { 
    calculoValorAvisoPrevio = valorAvisoPrevio
  }
  
  //Valor Devido ao FGTS
  calculoTotalDevido = calculoValorFgtsMensal + calculoValorFgts13 + calculoValorFgtsMensalAprendiz + calculoValorFgts13Aprendiz + calculoValorFgtsMesRescisao + calculoValorAvisoPrevio + calculoValorFgtsMesRescisaoAprendiz + calculoValorFgtsMesRescisao13Aprendiz + calculoValorAvisoPrevioAprendiz + calculoValorFgtsMesRescisao13
  
  //Coluna 2 - Valores incidências
  
  //Total Base FGTS Mensal
  incidenciaBaseFgtsMensal = 0 
  if (eSocialCategoria != "103") { 
    if (rescisao) {
      /*if (motivosMultaFgts.contains(motivoRescisao) && dataRescisaoAcrescida > pVencimentoFGTS) {
incidenciaBaseFgtsMensal = getIncidencia(dadosEventosFolha, [11, 21])
}*/
      if ( !(motivosMultaFgts.contains(motivoRescisao)) ) {
        incidenciaBaseFgtsMensal = getIncidencia(dadosEventosFolha, [11, 21])
      } else if (dataRescisaoAcrescida > pVencimentoFGTS) {
        incidenciaBaseFgtsMensal = getIncidencia(dadosEventosFolha, [11]) 
      }
    } else {
      incidenciaBaseFgtsMensal = getIncidencia(dadosEventosFolha, [11, 21])
    }
  }
  
  //Total Valor FGTS Mensal
  incidenciaValorFgtsMensal = 0
  if (incidenciaBaseFgtsMensal > 0) {
    incidenciaValorFgtsMensal = Numeros.trunca(incidenciaBaseFgtsMensal * 0.08, 2)
  }
  
  //Total Base FGTS 13º Salário
  incidenciaBaseFgts13 = 0
  if (eSocialCategoria != "103") { 
    if (pProcessamentos == "MENSAL") {
      if (rescisao) {
        if ( !(motivosMultaFgts.contains(motivoRescisao)) ) {
          incidenciaBaseFgts13 = getIncidencia(dadosEventosFolhaRescisao, [12])
        }
      } else {
        incidenciaBaseFgts13 = getIncidencia(dadosEventosFolha, [12])
      }
    } else {
      incidenciaBaseFgts13 = getIncidencia(dadosEventosFolha, [12])
    }
  }
  
  
  //Total Valor FGTS 13º salário
  incidenciaValorFgts13 = 0
  if (incidenciaBaseFgts13 > 0) {
    incidenciaValorFgts13 = Numeros.trunca(incidenciaBaseFgts13 * 0.08, 2)
  }
  
  //Total Base FGTS (período anterior) Mensal
  incidenciaBaseFgtsMensalAnterior = 0
  if (anterior && eSocialCategoria != "103") {
    incidenciaBaseFgtsMensalAnterior = getIncidencia(dadosEventosFolha, [11, 12])
  }
  
  //Total Valor FGTS (período anterior) Mensal
  incidenciaValorFgtsMensalAnterior = 0
  if (incidenciaBaseFgtsMensalAnterior > 0) {
    incidenciaValorFgtsMensalAnterior = Numeros.trunca(incidenciaBaseFgtsMensalAnterior * 0.08, 2)
  }
  
  //Total Base FGTS (período anterior) 13º salário
  incidenciaBaseFgts13Anterior = 0
  if (eSocialCategoria != "103" && anterior) { 
    if (pProcessamentos == "MENSAL" && rescisao && !(motivosMultaFgts.contains(motivoRescisao)) ) {
      incidenciaBaseFgts13Anterior = getIncidencia(dadosEventosFolha, [12])
    } else {
      incidenciaBaseFgts13Anterior = getIncidencia(dadosEventosFolha, [12])
    }
  }
  
  //Total Valor FGTS (período anterior) 13º salário
  incidenciaValorFgts13Anterior = 0
  if (incidenciaBaseFgts13Anterior > 0) {
    incidenciaValorFgts13Anterior = Numeros.trunca(incidenciaBaseFgts13Anterior * 0.08, 2)
  }
  
  //Total Base FGTS Mensal - Aprendiz/contrato Verde e Amarelo
  incidenciaBaseFgtsMensalAprendiz = 0 
  if (eSocialCategoria == "103") { 
    if (rescisao) {
      if (!(motivosMultaFgts.contains(motivoRescisao)) || dataRescisaoAcrescida > pVencimentoFGTS) {
        incidenciaBaseFgtsMensalAprendiz = getIncidencia(dadosEventosFolha, [11, 21])
      }
    } else {
      incidenciaBaseFgtsMensalAprendiz = getIncidencia(dadosEventosFolha, [11, 21])
    }
  }
  
  //Total Valor FGTS Mensal - Aprendiz/contrato Verde e Amarelo
  incidenciaValorFgtsMensalAprendiz = 0
  if (incidenciaBaseFgtsMensalAprendiz > 0) {
    incidenciaValorFgtsMensalAprendiz = Numeros.trunca(incidenciaBaseFgtsMensalAprendiz * 0.02, 2)
  }
  
  //Total Base FGTS 13º Salário - Aprendiz/contrato Verde e Amarelo
  incidenciaBaseFgts13Aprendiz  = 0
  if (eSocialCategoria == "103") { 
    if (pProcessamentos == "MENSAL") {
      if (rescisao) {
        if ( !(motivosMultaFgts.contains(motivoRescisao)) ) {
          incidenciaBaseFgts13Aprendiz = getIncidencia(dadosEventosFolhaRescisao, [12])
        }
      } else {
        incidenciaBaseFgts13Aprendiz = getIncidencia(dadosEventosFolha, [12])
      }
    } else {
      incidenciaBaseFgts13Aprendiz = getIncidencia(dadosEventosFolha, [12])
    }
  }
  
  //Total Valor FGTS 13º salário - Aprendiz/contrato Verde e Amarelo
  incidenciaValorFgts13Aprendiz  = 0
  if (incidenciaBaseFgts13Aprendiz > 0) {
    incidenciaValorFgts13Aprendiz = Numeros.trunca(incidenciaBaseFgts13Aprendiz * 0.02, 2)
  }
  
  //Total Base FGTS (período anterior) Mensal - Aprendiz/contrato Verde e Amarelo
  incidenciaBaseFgtsMensalAprendizAnterior = 0
  if (anterior && eSocialCategoria == "103") {
    incidenciaBaseFgtsMensalAprendizAnterior = getIncidencia(dadosEventosFolha, [11, 12])
  }
  
  
  //Total Valor FGTS (período anterior) Mensal - Aprendiz/contrato Verde e Amarelo
  incidenciaValorFgtsMensalAprendizAnterior = 0
  if (incidenciaBaseFgtsMensalAprendizAnterior > 0) {
    incidenciaValorFgtsMensalAprendizAnterior = Numeros.trunca(incidenciaBaseFgtsMensalAprendizAnterior * 0.02, 2)
  }
  
  //Total Base FGTS (período anterior) 13º salário - Aprendiz/contrato Verde e Amarelo
  incidenciaBaseFgts13AprendizAnterior = 0
  if (eSocialCategoria == "103" && anterior) { 
    if (pProcessamentos == "MENSAL" && rescisao && !(motivosMultaFgts.contains(motivoRescisao)) ) {
      incidenciaBaseFgts13AprendizAnterior = getIncidencia(dadosEventosFolha, [12])
    } else {
      incidenciaBaseFgts13AprendizAnterior = getIncidencia(dadosEventosFolha, [12])
    }
  }
  
  //Total Valor FGTS (período anterior) 13º salário - Aprendiz/contrato Verde e Amarelo
  incidenciaValorFgts13AprendizAnterior = 0
  if (incidenciaBaseFgts13AprendizAnterior > 0) {
    incidenciaValorFgts13AprendizAnterior = Numeros.trunca(incidenciaBaseFgts13AprendizAnterior * 0.02, 2)
  }
  
  
  //Total Base FGTS - Mês da rescisão
  incidenciaBaseFgtsMesRescisao = 0
  if (eSocialCategoria != "103" && rescisao && motivosMultaFgts.contains(motivoRescisao) && dataRescisaoAcrescida <= pVencimentoFGTS) {
    incidenciaBaseFgtsMesRescisao = getIncidencia(dadosEventosFolhaRescisao, [11]) 
  }
  
  //Total Valor FGTS - Mês da rescisão
  incidenciaValorFgtsMesRescisao = 0
  if (incidenciaBaseFgtsMesRescisao > 0) {
    incidenciaValorFgtsMesRescisao = Numeros.trunca(incidenciaBaseFgtsMesRescisao * 0.08, 2)
  }
  
  //Total Base FGTS 13º salário rescisório
  incidenciaBaseFgtsMesRescisao13 = 0
  if (eSocialCategoria != "103" && rescisao && motivosMultaFgts.contains(motivoRescisao)) {
    incidenciaBaseFgtsMesRescisao13 = getIncidencia(dadosEventosFolhaRescisao, [12]) 
  }
  
  //Total Valor FGTS 13º salário rescisório
  incidenciaValorFgtsMesRescisao13 = 0
  if (incidenciaBaseFgtsMesRescisao13 > 0) {
    incidenciaValorFgtsMesRescisao13 = Numeros.trunca(incidenciaBaseFgtsMesRescisao13 * 0.08, 2)
  }
  
  //Total Base FGTS  aviso prévio indenizado
  incidenciaBaseAvisoPrevio = 0
  if (eSocialCategoria != "103" && rescisao && motivosMultaFgts.contains(motivoRescisao)) {
    incidenciaBaseAvisoPrevio = getIncidencia(dadosEventosFolha, [21, 93]) 
  }
  
  //Total Valor FGTS - Aviso prévio indenizado
  incidenciaValorAvisoPrevio = 0
  if (incidenciaBaseAvisoPrevio > 0) {
    incidenciaValorAvisoPrevio = Numeros.trunca(incidenciaBaseAvisoPrevio * 0.08, 2)
  }
  
  //Total Base FGTS mês da rescisão Aprendiz/Contrato Verde e Amarelo
  incidenciaBaseFgtsMesRescisaoAprendiz = 0
  if (eSocialCategoria == "103" && rescisao && motivosMultaFgts.contains(motivoRescisao) && dataRescisaoAcrescida <= pVencimentoFGTS) {
    incidenciaBaseFgtsMesRescisaoAprendiz = getIncidencia(dadosEventosFolhaRescisao, [11]) 
  }
  
  //Total Valor FGTS mês da rescisão - Aprendiz/Contrato Verde e Amarel
  incidenciaValorFgtsMesRescisaoAprendiz = 0
  if (incidenciaBaseFgtsMesRescisaoAprendiz > 0) {
    incidenciaValorFgtsMesRescisaoAprendiz = Numeros.trunca(incidenciaBaseFgtsMesRescisaoAprendiz * 0.02, 2)
  }
  
  //Total Base FGTS 13º rescisão Aprendiz/Contrato Verde e Amarelo
  incidenciaBaseFgtsMesRescisao13Aprendiz = 0
  if (eSocialCategoria == "103" && rescisao && motivosMultaFgts.contains(motivoRescisao)) {
    incidenciaBaseFgtsMesRescisao13Aprendiz = getIncidencia(dadosEventosFolhaRescisao, [12]) 
  }
  
  //Total Valor FGTS 13º salário rescisório - Aprendiz/Contrato Verde e Amarel
  incidenciaValorFgtsMesRescisao13Aprendiz = 0
  if (incidenciaBaseFgtsMesRescisao13Aprendiz > 0) {
    incidenciaValorFgtsMesRescisao13Aprendiz = Numeros.trunca(incidenciaBaseFgtsMesRescisao13Aprendiz * 0.02, 2)
  }
  
  //Total Base FGTS aviso prévio indenizado Aprendiz/Contrato Verde e Amarelo
  incidenciaBaseAvisoPrevioAprendiz = 0
  if (eSocialCategoria == "103" && rescisao && motivosMultaFgts.contains(motivoRescisao)) {
    incidenciaBaseAvisoPrevioAprendiz = getIncidencia(dadosEventosFolha, [21, 93]) 
  }
  
  //Total Valor FGTS aviso prévio indenizado - Aprendiz/Contrato Verde e Amarel
  incidenciaValorAvisoPrevioAprendiz = 0
  if (incidenciaBaseAvisoPrevioAprendiz > 0) {
    incidenciaValorAvisoPrevioAprendiz = Numeros.trunca(incidenciaBaseAvisoPrevioAprendiz * 0.02, 2)
  }
  
  //Valor Devido ao FGTS
  incidenciaTotalDevido = incidenciaValorFgtsMensal + incidenciaValorFgts13 + incidenciaValorFgtsMensalAprendiz + incidenciaValorFgts13Aprendiz + incidenciaValorFgtsMesRescisao + incidenciaValorAvisoPrevio + incidenciaValorFgtsMesRescisaoAprendiz + incidenciaValorFgtsMesRescisao13Aprendiz + incidenciaValorAvisoPrevioAprendiz + incidenciaValorFgtsMesRescisao13
  
  //DefinindoQuebra
  quebraCampo = ""
  descricaoQuebra = ""
  quebraCodigo = ""
  
  if (pQuebra == 'GRUPO_FUNCIONAL') {
    quebraCodigo = matricula.grupoFuncional.id
    quebraCampo = matricula.grupoFuncional.descricao
    descricaoQuebra = "Grupo funcional"
    
  } else if (pQuebra == 'ORGANOGRAMA') {
    quebraCodigo = matricula.organograma.numero
    quebraCampo = matricula.organograma.descricao
    descricaoQuebra = "Estrutura organizacional"
    
  } else if (pQuebra == 'VINCULO_EMPREGATICIO') {
    quebraCodigo = matricula.funcionario.vinculoEmpregaticio.id
    quebraCampo = matricula.funcionario.vinculoEmpregaticio.descricao
    descricaoQuebra = "Vinculo Empregatício"
    
  } else if (pQuebra == 'LOTACAO_FISICA') {
    fonteMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros: ["matriculaId": matriculaId]).each { itemLotacao ->
      quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
      quebraCodigo = itemLotacao.lotacaoFisica.numero
    }
    descricaoQuebra = "Lotação Física Principal"
    
  } else if (pQuebra == 'CARGO') {
    quebraCampo = matricula.funcionario.cargo.descricao
    quebraCodigo = matricula.funcionario.cargo.id
    descricaoQuebra = "Cargo"
    
  } else if (pQuebra == 'SECRETARIA') {
    dadosSecretaria = utilParam.getDescricaoOrganograma(matricula.organograma.id, true, 0)
    secretaria = dadosSecretaria.secretariaDescricao
    secretariaNumero = dadosSecretaria.secretariaNumero
    quebraCampo = secretaria.substring(11)
    quebraCodigo = secretariaNumero
    descricaoQuebra = "Secretaria"
    if (!secretaria) {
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
    nome: nomeSocial.toUpperCase() ?: nome.toUpperCase(),
    eSocialCategoria: eSocialCategoria,
    ocorrenciaSefip: ocorrenciaSefip,
    competencia: formatarCompetencia(competencia),
    competenciaSorted: competencia,
    
    baseFgtsMensal: baseFgtsMensal,
    valorFgtsMensal: valorFgtsMensal,
    baseFgts13: baseFgts13,
    valorFgts13: valorFgts13,
    baseFgtsMesRescisao: baseFgtsMesRescisao,
    valorFgtsMesRescisao: valorFgtsMesRescisao,
    baseFgtsMesRescisao13: baseFgtsMesRescisao13,
    valorFgtsMesRescisao13: valorFgtsMesRescisao13,
    baseAvisoPrevio: baseAvisoPrevio,
    valorAvisoPrevio: valorAvisoPrevio,
    diferenca: diferenca,
    
    calculoBaseFgtsMensal: calculoBaseFgtsMensal,
    calculoValorFgtsMensal: calculoValorFgtsMensal,
    calculoBaseFgts13: calculoBaseFgts13,
    calculoValorFgts13: calculoValorFgts13,
    calculoBaseFgtsMensalAprendiz: calculoBaseFgtsMensalAprendiz,
    calculoValorFgtsMensalAprendiz: calculoValorFgtsMensalAprendiz,
    calculoBaseFgts13Aprendiz: calculoBaseFgts13Aprendiz,
    calculoValorFgts13Aprendiz: calculoValorFgts13Aprendiz,
    calculoBaseFgtsMesRescisao: calculoBaseFgtsMesRescisao,
    calculoValorFgtsMesRescisao: calculoValorFgtsMesRescisao,
    calculoBaseFgtsMesRescisao13: calculoBaseFgtsMesRescisao13,
    calculoValorFgtsMesRescisao13: calculoValorFgtsMesRescisao13,
    calculoBaseAvisoPrevio: calculoBaseAvisoPrevio,
    calculoValorAvisoPrevio: calculoValorAvisoPrevio,
    calculoBaseFgtsMesRescisaoAprendiz: calculoBaseFgtsMesRescisaoAprendiz,
    calculoValorFgtsMesRescisaoAprendiz: calculoValorFgtsMesRescisaoAprendiz,
    calculoBaseFgtsMesRescisao13Aprendiz: calculoBaseFgtsMesRescisao13Aprendiz,
    calculoValorFgtsMesRescisao13Aprendiz: calculoValorFgtsMesRescisao13Aprendiz,
    calculoBaseAvisoPrevioAprendiz: calculoBaseAvisoPrevioAprendiz,
    calculoValorAvisoPrevioAprendiz: calculoValorAvisoPrevioAprendiz,
    calculoTotalDevido: calculoTotalDevido,
    
    incidenciaBaseFgtsMensal: incidenciaBaseFgtsMensal,
    incidenciaValorFgtsMensal: incidenciaValorFgtsMensal,
    incidenciaBaseFgts13: incidenciaBaseFgts13,
    incidenciaValorFgts13: incidenciaValorFgts13,
    incidenciaBaseFgtsMensalAnterior: incidenciaBaseFgtsMensalAnterior, 
    incidenciaValorFgtsMensalAnterior: incidenciaValorFgtsMensalAnterior,
    incidenciaBaseFgts13Anterior: incidenciaBaseFgts13Anterior, 
    incidenciaValorFgts13Anterior: incidenciaValorFgts13Anterior,
    incidenciaBaseFgtsMensalAprendiz: incidenciaBaseFgtsMensalAprendiz,
    incidenciaValorFgtsMensalAprendiz: incidenciaValorFgtsMensalAprendiz,
    incidenciaBaseFgts13Aprendiz: incidenciaBaseFgts13Aprendiz,
    incidenciaValorFgts13Aprendiz: incidenciaValorFgts13Aprendiz,
    incidenciaBaseFgtsMensalAprendizAnterior: incidenciaBaseFgtsMensalAprendizAnterior,
    incidenciaValorFgtsMensalAprendizAnterior: incidenciaValorFgtsMensalAprendizAnterior,
    incidenciaBaseFgts13AprendizAnterior: incidenciaBaseFgts13AprendizAnterior,
    incidenciaValorFgts13AprendizAnterior: incidenciaValorFgts13AprendizAnterior,
    incidenciaBaseFgtsMesRescisao: incidenciaBaseFgtsMesRescisao,
    incidenciaValorFgtsMesRescisao: incidenciaValorFgtsMesRescisao,
    incidenciaBaseFgtsMesRescisao13: incidenciaBaseFgtsMesRescisao13,
    incidenciaValorFgtsMesRescisao13: incidenciaValorFgtsMesRescisao13,
    incidenciaBaseAvisoPrevio: incidenciaBaseAvisoPrevio,
    incidenciaValorAvisoPrevio: incidenciaValorAvisoPrevio,
    incidenciaBaseFgtsMesRescisaoAprendiz: incidenciaBaseFgtsMesRescisaoAprendiz,
    incidenciaValorFgtsMesRescisaoAprendiz: incidenciaValorFgtsMesRescisaoAprendiz,
    incidenciaBaseFgtsMesRescisao13Aprendiz: incidenciaBaseFgtsMesRescisao13Aprendiz,
    incidenciaValorFgtsMesRescisao13Aprendiz: incidenciaValorFgtsMesRescisao13Aprendiz,
    incidenciaBaseAvisoPrevioAprendiz: incidenciaBaseAvisoPrevioAprendiz,
    incidenciaValorAvisoPrevioAprendiz: incidenciaValorAvisoPrevioAprendiz,
    incidenciaTotalDevido: incidenciaTotalDevido,
    
    listaPagamentosAnteriores: listaPagamentosAnteriores.sort { it.competenciaSorted }
  ]
  //imprimir dado.calculoBaseFgts13Aprendiz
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

//imprimir "INSERINDO LINHA"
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
    
    baseFgtsMensal: it.baseFgtsMensal,
    valorFgtsMensal: it.valorFgtsMensal,
    baseFgts13: it.baseFgts13,
    valorFgts13: it.valorFgts13,
    baseFgtsMesRescisao: it.baseFgtsMesRescisao,
    valorFgtsMesRescisao: it.valorFgtsMesRescisao,
    baseFgtsMesRescisao13: it.baseFgtsMesRescisao13,
    valorFgtsMesRescisao13: it.valorFgtsMesRescisao13,
    baseAvisoPrevio: it.baseAvisoPrevio,
    valorAvisoPrevio: it.valorAvisoPrevio,
    diferenca: it.diferenca,
    
    calculoBaseFgtsMensal: it.calculoBaseFgtsMensal,
    calculoValorFgtsMensal: it.calculoValorFgtsMensal,
    calculoBaseFgts13: it.calculoBaseFgts13,
    calculoValorFgts13: it.calculoValorFgts13,
    calculoBaseFgtsMensalAnterior: it.listaPagamentosAnteriores.calculoBaseFgtsMensal?.sum()?:0,
    calculoValorFgtsMensalAnterior: it.listaPagamentosAnteriores.calculoValorFgtsMensal?.sum()?:0,
    calculoBaseFgts13Anterior: it.listaPagamentosAnteriores.calculoBaseFgts13?.sum()?:0,
    calculoValorFgts13Anterior: it.listaPagamentosAnteriores.calculoValorFgts13?.sum()?:0,
    calculoBaseFgtsMensalAprendiz: it.calculoBaseFgtsMensalAprendiz,
    calculoValorFgtsMensalAprendiz: it.calculoValorFgtsMensalAprendiz,
    calculoBaseFgts13Aprendiz: it.calculoBaseFgts13Aprendiz,
    calculoValorFgts13Aprendiz: it.calculoValorFgts13Aprendiz,
    calculoBaseFgtsMensalAprendizAnterior: it.listaPagamentosAnteriores.calculoBaseFgtsMensalAprendiz?.sum()?:0,
    calculoValorFgtsMensalAprendizAnterior: it.listaPagamentosAnteriores.calculoValorFgtsMensalAprendiz?.sum()?:0,
    calculoBaseFgts13AprendizAnterior: it.listaPagamentosAnteriores.calculoBaseFgts13Aprendiz?.sum()?:0,
    calculoValorFgts13AprendizAnterior: it.listaPagamentosAnteriores.calculoValorFgts13Aprendiz?.sum()?:0,
    calculoBaseFgtsMesRescisao: it.calculoBaseFgtsMesRescisao,
    calculoValorFgtsMesRescisao: it.calculoValorFgtsMesRescisao,
    calculoBaseFgtsMesRescisao13: it.calculoBaseFgtsMesRescisao13,
    calculoValorFgtsMesRescisao13: it.calculoValorFgtsMesRescisao13,
    calculoBaseAvisoPrevio: it.calculoBaseAvisoPrevio,
    calculoValorAvisoPrevio: it.calculoValorAvisoPrevio,
    calculoBaseFgtsMesRescisaoAnterior: it.listaPagamentosAnteriores.calculoBaseFgtsMesRescisao?.sum()?:0,
    calculoValorFgtsMesRescisaoAnterior: it.listaPagamentosAnteriores.calculoValorFgtsMesRescisao?.sum()?:0,
    calculoBaseFgtsMesRescisao13Anterior: it.listaPagamentosAnteriores.calculoBaseFgtsMesRescisao13?.sum()?:0,
    calculoValorFgtsMesRescisao13Anterior: it.listaPagamentosAnteriores.calculoValorFgtsMesRescisao13?.sum()?:0,
    calculoBaseAvisoPrevioAnterior: it.listaPagamentosAnteriores.calculoBaseAvisoPrevio?.sum()?:0,
    calculoValorAvisoPrevioAnterior: it.listaPagamentosAnteriores.calculoValorAvisoPrevio?.sum()?:0,
    calculoBaseFgtsMesRescisaoAprendiz: it.calculoBaseFgtsMesRescisaoAprendiz,
    calculoValorFgtsMesRescisaoAprendiz: it.calculoValorFgtsMesRescisaoAprendiz,
    calculoBaseFgtsMesRescisao13Aprendiz: it.calculoBaseFgtsMesRescisao13Aprendiz,
    calculoValorFgtsMesRescisao13Aprendiz: it.calculoValorFgtsMesRescisao13Aprendiz,
    calculoBaseAvisoPrevioAprendiz: it.calculoBaseAvisoPrevioAprendiz,
    calculoValorAvisoPrevioAprendiz: it.calculoValorAvisoPrevioAprendiz,
    calculoBaseFgtsMesRescisaoAprendizAnterior: it.listaPagamentosAnteriores.calculoBaseFgtsMesRescisaoAprendiz?.sum()?:0,
    calculoValorFgtsMesRescisaoAprendizAnterior: it.listaPagamentosAnteriores.calculoValorFgtsMesRescisaoAprendiz?.sum()?:0,
    calculoBaseFgtsMesRescisao13AprendizAnterior: it.listaPagamentosAnteriores.calculoBaseFgtsMesRescisao13Aprendiz?.sum()?:0,
    calculoValorFgtsMesRescisao13AprendizAnterior: it.listaPagamentosAnteriores.calculoValorFgtsMesRescisao13Aprendiz?.sum()?:0,
    calculoBaseAvisoPrevioAprendizAnterior: it.listaPagamentosAnteriores.calculoBaseAvisoPrevioAprendiz?.sum()?:0,
    calculoValorAvisoPrevioAprendizAnterior: it.listaPagamentosAnteriores.calculoValorAvisoPrevioAprendiz?.sum()?:0,
    calculoTotalDevido: it.calculoTotalDevido + (it.listaPagamentosAnteriores?.collectMany { vl -> [vl.calculoValorFgtsMensal, vl.calculoValorFgts13, vl.calculoValorFgtsMensalAprendiz, vl.calculoValorFgtsMesRescisao, vl.calculoValorFgtsMesRescisao13, vl.calculoValorAvisoPrevio, vl.calculoValorFgtsMesRescisaoAprendiz, vl.calculoValorFgtsMesRescisao13Aprendiz, vl.calculoValorAvisoPrevioAprendiz] }?.flatten()?.sum()?:0),
    
    incidenciaBaseFgtsMensal: it.incidenciaBaseFgtsMensal,
    incidenciaValorFgtsMensal: it.incidenciaValorFgtsMensal,
    incidenciaBaseFgts13: it.incidenciaBaseFgts13,
    incidenciaValorFgts13: it.incidenciaValorFgts13,
    incidenciaBaseFgtsMensalAnterior: it.listaPagamentosAnteriores.incidenciaBaseFgtsMensalAnterior?.sum()?:0,
    incidenciaValorFgtsMensalAnterior: it.listaPagamentosAnteriores.incidenciaValorFgtsMensalAnterior?.sum()?:0,
    incidenciaBaseFgts13Anterior: it.listaPagamentosAnteriores.incidenciaBaseFgts13Anterior?.sum()?:0,
    incidenciaValorFgts13Anterior: it.listaPagamentosAnteriores.incidenciaValorFgts13Anterior?.sum()?:0,
    incidenciaBaseFgtsMensalAprendiz: it.incidenciaBaseFgtsMensalAprendiz,
    incidenciaValorFgtsMensalAprendiz: it.incidenciaValorFgtsMensalAprendiz,
    incidenciaBaseFgts13Aprendiz: it.incidenciaBaseFgts13Aprendiz,
    incidenciaValorFgts13Aprendiz: it.incidenciaValorFgts13Aprendiz,
    incidenciaBaseFgtsMensalAprendizAnterior: it.listaPagamentosAnteriores.incidenciaBaseFgtsMensalAprendizAnterior?.sum()?:0,
    incidenciaValorFgtsMensalAprendizAnterior: it.listaPagamentosAnteriores.incidenciaValorFgtsMensalAprendizAnterior?.sum()?:0,
    incidenciaBaseFgts13AprendizAnterior: it.listaPagamentosAnteriores.incidenciaBaseFgts13AprendizAnterior?.sum()?:0,
    incidenciaValorFgts13AprendizAnterior: it.listaPagamentosAnteriores.incidenciaValorFgts13AprendizAnterior?.sum()?:0,
    incidenciaBaseFgtsMesRescisao: it.incidenciaBaseFgtsMesRescisao,
    incidenciaValorFgtsMesRescisao: it.incidenciaValorFgtsMesRescisao,
    incidenciaBaseFgtsMesRescisao13: it.incidenciaBaseFgtsMesRescisao13,
    incidenciaValorFgtsMesRescisao13: it.incidenciaValorFgtsMesRescisao13,
    incidenciaBaseAvisoPrevio: it.incidenciaBaseAvisoPrevio,
    incidenciaValorAvisoPrevio: it.incidenciaValorAvisoPrevio,
    incidenciaBaseFgtsMesRescisaoAnterior: it.listaPagamentosAnteriores.incidenciaBaseFgtsMesRescisao?.sum()?:0,
    incidenciaValorFgtsMesRescisaoAnterior: it.listaPagamentosAnteriores.incidenciaValorFgtsMesRescisao?.sum()?:0,
    incidenciaBaseFgtsMesRescisao13Anterior: it.listaPagamentosAnteriores.incidenciaBaseFgtsMesRescisao13?.sum()?:0,
    incidenciaValorFgtsMesRescisao13Anterior: it.listaPagamentosAnteriores.incidenciaValorFgtsMesRescisao13?.sum()?:0,
    incidenciaBaseAvisoPrevioAnterior: it.listaPagamentosAnteriores.incidenciaBaseAvisoPrevio?.sum()?:0,
    incidenciaValorAvisoPrevioAnterior: it.listaPagamentosAnteriores.incidenciaValorAvisoPrevio?.sum()?:0,
    incidenciaBaseFgtsMesRescisaoAprendiz: it.incidenciaBaseFgtsMesRescisaoAprendiz,
    incidenciaValorFgtsMesRescisaoAprendiz: it.incidenciaValorFgtsMesRescisaoAprendiz,
    incidenciaBaseFgtsMesRescisao13Aprendiz: it.incidenciaBaseFgtsMesRescisao13Aprendiz,
    incidenciaValorFgtsMesRescisao13Aprendiz: it.incidenciaValorFgtsMesRescisao13Aprendiz,
    incidenciaBaseAvisoPrevioAprendiz: it.incidenciaBaseAvisoPrevioAprendiz,
    incidenciaValorAvisoPrevioAprendiz: it.incidenciaValorAvisoPrevioAprendiz,
    incidenciaBaseFgtsMesRescisaoAprendizAnterior: it.listaPagamentosAnteriores.incidenciaBaseFgtsMesRescisaoAprendiz?.sum()?:0,
    incidenciaValorFgtsMesRescisaoAprendizAnterior: it.listaPagamentosAnteriores.incidenciaValorFgtsMesRescisaoAprendiz?.sum()?:0,
    incidenciaBaseFgtsMesRescisao13AprendizAnterior: it.listaPagamentosAnteriores.incidenciaBaseFgtsMesRescisao13Aprendiz?.sum()?:0,
    incidenciaValorFgtsMesRescisao13AprendizAnterior: it.listaPagamentosAnteriores.incidenciaValorFgtsMesRescisao13Aprendiz?.sum()?:0,
    incidenciaBaseAvisoPrevioAprendizAnterior: it.listaPagamentosAnteriores.incidenciaBaseAvisoPrevioAprendiz?.sum()?:0,
    incidenciaValorAvisoPrevioAprendizAnterior: it.listaPagamentosAnteriores.incidenciaValorAvisoPrevioAprendiz?.sum()?:0,
    incidenciaTotalDevido: it.incidenciaTotalDevido + (it.listaPagamentosAnteriores?.collectMany { vl -> [vl.incidenciaValorFgtsMensal, vl.incidenciaValorFgts13, vl.incidenciaValorFgtsMensalAprendiz, vl.incidenciaValorFgtsMesRescisao, vl.incidenciaValorFgtsMesRescisao13, vl.incidenciaValorAvisoPrevio, vl.incidenciaValorFgtsMesRescisaoAprendiz, vl.incidenciaValorFgtsMesRescisao13Aprendiz, vl.incidenciaValorAvisoPrevioAprendiz] }?.flatten()?.sum()?:0),
    
    
    eventosDiferencaProventos: eventosDiferencaProventos,
    eventosDiferencaDescontos: eventosDiferencaDescontos,
    listaPagamentosAnteriores: it.listaPagamentosAnteriores,
  ]  
  //imprimir registro.calculoBaseFgts13Aprendiz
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

def getEventosFolha(pListaEventos) {
  dadosEventosFolhaAux = []
  pListaEventos.each {
    codIncidencia = null
    fonteConfiguracaoEvento.busca(criterio: "id = $it.configuracaoEventoId",campos: "incidenciaFgts, incidenciaFgtsFeriasMes").each { itemConfiguracaoEvento ->
      incidencia = itemConfiguracaoEvento?.incidenciaFgtsFeriasMes?:itemConfiguracaoEvento.incidenciaFgts
      codIncidencia = getNumeroIncidencia(incidencia)
    }
    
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

/*def getIncidencia(pCodigos, pTipos = ['VENCIMENTO','DESCONTO','INFORMATIVO_MAIS','INFORMATIVO_MENOS']) {
return dadosEventosFolha.findAll { it.codIncidencia in pCodigos && it.tipo in pTipos }?.valorCalculado.sum()?:0
}*/
def getIncidencia(pListaEventos, pCodigos) {
  return pListaEventos
  .findAll { it.codIncidencia in pCodigos}
  .groupBy { it.tipo }
  .collect { tipo, eventos -> tipo in ['VENCIMENTO', 'INFORMATIVO_MAIS'] ? eventos.sum { it.valorCalculado } : -eventos.sum { it.valorCalculado } }
  .sum() ?: 0
}

def getValorEventoFolha(identificadorFolha, criterio) {
  def valor = 0.00;
  if (identificadorFolha) {
    valor = eventosFolha.sum(0, { b -> criterio.contains(b.classificacaoEvento) ? b.valorCalculado : 0 })
  }
  return valor;
}


def getNumeroIncidencia(pIncidencia) {
  def mapNumerosIncidencias = [
    "NAO_E_BASE_DE_CALCULO_DO_FGTS": 00,
    "BASE_DE_CALCULO_DO_FGTS": 11,
    "BASE_DE_CALCULO_DO_FGTS_DECIMO_TERCEIRO_SALARIO": 12,
    "BASE_DE_CALCULO_DO_FGTS_RESCISORIO_AVISO_PREVIO": 21,
    "INCIDENCIA_SUSPENSA_EM_DECORRENCIA_DE_DECISAO_JUDICIAL": 91,
    "INCIDENCIA_SUSPENSA_EM_DECORRENCIA_DE_DECISAO_JUDICIAL_FGTS_DECIMO_TERCEIRO_SALARIO": 92,
    "INCIDENCIA_SUSPENSA_EM_DECORRENCIA_DE_DECISAO_JUDICIAL_FGTS_AVISO_PREVIO_IDENIZADO": 93
  ]
  return mapNumerosIncidencias[pIncidencia]
}

def getNumeroMotivo(pMotivo) {
  def mapNumerosMotivos = [
    "RESCISAO_COM_JUSTA_CAUSA_INICIATIVA_EMPREGADOR": 1,
    "RESCISAO_SEM_JUSTA_CAUSA_INICIATIVA_EMPREGADOR": 2,
    "RESCISAO_ANTECIPADA_INICIATIVA_EMPREGADOR": 3,
    "RESCISAO_ANTECIPADA_INICIATIVA_EMPREGADO": 4,
    "RESCISAO_CULPA_RECIPROCA": 5,
    "RESCISAO_TERMINO_CONTRATO": 6,
    "RESCISAO_INICIATIVA_EMPREGADO": 7,
    "RESCISAO_INTERESSE_EMPREGADO": 8,
    "RESCISAO_FALECIMENTO_EMPREGADOR_OPCAO_EMPREGADO": 9,
    "RESCISAO_FALECIMENTO_EMPREGADO": 10,
    "TRANSFERENCIA_MESMO_GRUPO": 11,
    "TRANSFERENCIA_CONSORCIADA_CONSORCIO": 12,
    "TRANSFERENCIA_POR_SUCESSAO": 13,
    "RESCISAO_FIM_ATIVIDADES_EMPRESA": 14,
    "DECLARACAO_NULIDADE_CONTRATO": 16,
    "RESCISAO_INDIRETA": 17,
    "REFORMA_MILITAR": 21,
    "RESERVA_MILITAR": 22,
    "EXONERACAO": 23,
    "DEMISSAO": 24,
    "VACANCIA_ASSUMIR_OUTRO_CARGO": 25,
    "RESCISAO_PARALISACAO_EMPRESA_ATOS_AUTORIDADE": 26,
    "RESCISAO_FORCA_MAIOR": 27,
    "TERMINO_CESSAO_REQUISICAO": 28,
    "REDISTRIBUICAO": 29,
    "MUDANCA_REGIME_TRABALHISTA": 30,
    "REVERSAO_REINTEGRACAO": 31,
    "EXTRAVIO_MILITAR": 32,
    "RESCISAO_ACORDO_ENTRE_PARTES": 33,
    "TRANSFERENCIA_DE_TITULARIDADE_DO_EMPREGADO_DOMESTICO_PARA_OUTRO_REPRESENTANTE_DA_MESMA_UNIDADE_FAMILIAR": 34,
    "EXTINCAO_DO_CONTRATO_DE_TRABALHO_INTERMITENTE": 35,
    "MUDANCA_DE_CPF": 36,
    "REMOCAO_EM_CASO_DE_ALTERACAO_DO_ORGAO_DECLARANTE": 37,
    "APOSENTADORIA_DE_SERVIDORES_ESTATUTARIO_EXCETO_POR_INVALIDEZ": 38,
    "APOSENTADORIA_POR_INVALIDEZ_DE_SERVIDOR_ESTATUTARIO": 39,
    "TERMINO_DO_EXERCICIO_DO_MANDATO_ELETIVO": 40,
    "RESCISAO_DO_CONTRATO_DE_APRENDIZAGEM_POR_INADAPTACAO_OU_DESEMPENHO_INSUFICIENTE": 41,
    "RESCISAO_DO_CONTRATO_DE_APRENDIZAGEM_POR_AUSENCIA_INJUSTIFICADA_DO_APRENDIZ_A_ESCOLA_QUE_IMPLIQUE_PERDA_DO_ANO_LETIVO": 42,
    "TRANSFERENCIA_DE_EMPREGADO_DE_EMPRESA_CONSIDERADA_INAPTA": 43,
    "AGRUPAMENTO_CONTRATUAL": 44,
    "EXCLUSAO_DE_MILITAR_COM_EFEITOS_FINANCEIROS": 45,
    "EXCLUSAO_DE_MILITAR_SEM_EFEITOS_FINANCEIROS": 46,
    "RESCISAO_DO_CONTRATO_DE_TRABALHO_POR_ENCERRAMENTO_DA_EMPRESA": 47,
    "FALECIMENTO_DO_EMPREGADOR_INDIVIDUAL": 48,
    "FALECIMENTO_DO_EMPREGADOR_DOMESTICO": 49,
  ]
  return mapNumerosMotivos[pMotivo]
}

def getNomeSocial(idPessoa){
  nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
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