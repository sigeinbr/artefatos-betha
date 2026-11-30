utilParam = importar("utilitario_parametro")
histMatricula = importar('dados_historico_matricula')

esquema = [
  competencia                  : Esquema.data,
  processamento                : Esquema.caracter,
  subProcessamento             : Esquema.caracter,
  matriculaNumero              : Esquema.inteiro,
  matriculaContrato            : Esquema.inteiro,
  numeroMatriculaFormatado     : Esquema.caracter,
  optanteFgts                  : Esquema.caracter,
  matriculaLotacaoFisica       : Esquema.caracter,
  bruto                        : Esquema.numero,
  desconto                     : Esquema.numero,
  liquido                      : Esquema.numero,
  dataPagamento                : Esquema.data,
  eventosProventos             : Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero,
  ])),
  eventosDescontos             : Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero,
  ])),
  valorBaseFGTS                : Esquema.numero,
  valorTotalBasePrevidencia    : Esquema.numero,
  valorBaseIRRF                : Esquema.numero,
  impactoIrrfOutrasFolhas      : Esquema.caracter,
  exibeLegendaIrrf             : Esquema.caracter,
  pessoaNome                   : Esquema.caracter,
  pessoaCPF                    : Esquema.caracter,
  matriculaCargoNome           : Esquema.caracter,
  matriculaOrganogramaNumero   : Esquema.caracter,
  matriculaOrganogramaNome     : Esquema.caracter,
  matriculaSalario             : Esquema.numero,
  matriculaNivelDescricao      : Esquema.caracter,
  matriculaClasseDescricao     : Esquema.caracter,
  matriculaReferenciaDescricao : Esquema.caracter,
  matriculaCategoria           : Esquema.caracter,
  matriculaDataAdmissao        : Esquema.caracter,
  grupoFuncional               : Esquema.caracter,
  matriculaHorasMes            : Esquema.numero,
  matriculaVinculoDescricao    : Esquema.caracter,
  tipoProcessamentoString      : Esquema.caracter,
  subTipoProcessamentoString   : Esquema.caracter,
  secretariaQuebra             : Esquema.caracter,
  quebraCampo                  : Esquema.caracter,
  descricaoQuebra              : Esquema.caracter
]


fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes

dadosMatricula = Dados.pessoal.v2.matriculas
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteEncargosInssFgts = Dados.folha.v2.encargosInssFgts;

pExibeEventoFerias = parametros.exibeEventoFerias.selecionado?.valor
pHistorico = parametros.pHistorico.selecionado
pProcessamentos = parametros.processamentos.selecionados.valor
pSubProcessamentos = parametros.subTipoProcessamento.selecionados.valor
pLiquidoInicial = parametros.liquidoInicial.valor
pLiquidoFinal = parametros.liquidoFinal.valor
pDataPagamentoInicial = parametros.pDataPagamentoInicial.valor?.format('yyyy-MM-dd')
pDataPagamentoFinal = parametros.pDataPagamentoFinal.valor?.format('yyyy-MM-dd')
pCompetencia = parametros.competencia.valor
pMatriculas = parametros.matriculaSelecao.selecionados
pSelecaoAvancada = parametros.selecaoAvancada.selecionados
pOrdem = parametros.ordem.selecionado?.valor
pQuebra = parametros.quebra.selecionado?.valor?: 'SEM_QUEBRA'
pInformativo = parametros.pInformativo.selecionado?.valor

competenciaDataFinal = utilParam.retornaInicioFimMes(pCompetencia).fim
pCompetencia = competenciaDataFinal.format('yyyy-MM')
competenciaLocalDate = competenciaDataFinal.formatar("yyyy-MM-dd") + 'T00:00:00.000'
tipoProcessamentoString = getProcessamentos(pProcessamentos)
subTipoProcessamentoString = getSubProcessamentos(pSubProcessamentos)

// Mapa de vigências de Regime (Caixa/Competência)
def fonteManutencaoEstabelecimento = Dados.pessoal.v2.manutencaoEstabelecimento
def camposManutencaoEstab = "id, inicioVigencia, encargosIrrf(id, calculoIrrf)"

def dadosManutencaoEstabelecimento = fonteManutencaoEstabelecimento.busca(campos: camposManutencaoEstab, criterio: "", ordenacao: "inicioVigencia desc")

def mapaRegimeVigencias = dadosManutencaoEstabelecimento
  .findAll { it.inicioVigencia != null }
  .collect { item ->
    [ inicioVigencia: item.inicioVigencia.toString(),
      isCaixa: (item.encargosIrrf?.calculoIrrf == 'REGIME_CAIXA')]
  }.sort { a, b -> b.inicioVigencia <=> a.inicioVigencia }

filtroSelecaoAvancada = ''
if (pSelecaoAvancada) {
  filtroSelecaoAvancada = "id in (${pSelecaoAvancada.join(',')})"
}

retornoLista = []
secretaria = ''

criterioFolha = "competencia = '${pCompetencia}' and tipoProcessamento in ('${pProcessamentos.join("','")}') and subTipoProcessamento in ('${pSubProcessamentos.join("','")}')"

if (pLiquidoInicial) {
  criterioFolha += " and valorLiquido >= ${pLiquidoInicial}"
} 

if (pLiquidoFinal) {
  criterioFolha += " and valorLiquido <= ${pLiquidoFinal}"
} 

if (pDataPagamentoInicial) {
  criterioFolha += " and dataPagamento >= ${pDataPagamentoInicial}"
} 

if (pDataPagamentoFinal) {
  criterioFolha += " and dataPagamento <= ${pDataPagamentoFinal}"
} 

if (pMatriculas) {
  criterioFolha += " and matricula.id in (${pMatriculas.join(',')})"
}

param = [selecaoAvancada: filtroSelecaoAvancada]

if(pHistorico.toString() == "SIM" && filtroSelecaoAvancada){ 
  param << [vigenciaHistoricaSelecao: competenciaLocalDate]
}

camposMat = "id, tipoProcessamento, subTipoProcessamento, dataPagamento, codigoMatricula(numero, contrato, digitoVerificador), matricula(id, codigoMatricula(numero, contrato), grupoFuncional(descricao, id), organograma(configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso), id, numero, nivel, descricao), funcionario(optanteFgts, unidadePagamento, quantidadeHorasMes, classeReferencia(id, classe, referencia), nivelSalarial(id, descricao, valor, cargaHoraria), vinculoEmpregaticio(descricao, sefip), cargo(id, descricao, tipo(id, descricao, classificacao), cbo(id, codigoClassificacao, descricao, nivel)), cargoComissionado(id, descricao, tipo(id, descricao, classificacao), cbo(id, codigoClassificacao, descricao, nivel))), pessoa(nome, id, cpf, dataNascimento, pis), tipo, dataInicioContrato, formaPagamento, situacao, rendimentoMensal, contaBancariaPagamento(agencia(banco(nome)))),matricula.estagiario.cargo.descricao, isFolhasAnteriores"
camposMat += ",eventos(lancamentoEvento(id, dataInicial, dataFinal, parcelas), id, tipo, classificacaoEvento, lancamentoVariavel, valorReferencia, valorCalculado, codigoEvento, descricaoEvento, replicado)"
def dadosFolhasMatriculas = dadosFolha.buscaComEventos(criterio: criterioFolha, campos : camposMat, parametros:param ) 

for (folhas in dadosFolhasMatriculas) {
    
  if(pHistorico.toString() == "SIM"){
    matriculas = histMatricula.getHistorico(folhas.matricula.id, competenciaLocalDate)
  }else{
    matriculas = folhas.matricula
  }
  
  nomeSocial = getNomeSocial(matriculas.pessoa.id)
  pessoaNome = matriculas.pessoa.nome
  pessoaCPF = matriculas.pessoa.cpf
  matriculaCargoNome = matriculas.funcionario?.cargoComissionado?.descricao ?: matriculas.funcionario?.cargo?.descricao ?: matriculas.estagiario?.cargo?.descricao 
  matriculaOrganogramaNumero = matriculas.organograma.numero
  matriculaOrganogramaNome = matriculas.organograma.descricao
  matriculaOrganogramaId = matriculas.organograma.id
  matriculaSalario = matriculas.rendimentoMensal
  matriculaNivelDescricao = matriculas.funcionario.nivelSalarial.descricao
  matriculaClasseDescricao = matriculas.funcionario.classeReferencia.classe
  matriculaReferenciaDescricao = matriculas.funcionario.classeReferencia.referencia
  matriculaCategoria = matriculas.funcionario.unidadePagamento.capitaliza
  matriculaDataAdmissao = matriculas.dataInicioContrato.formatar('dd/MM/yyyy')
  grupoFuncional = matriculas.grupoFuncional.descricao
  matriculaHorasMes = matriculas.funcionario.quantidadeHorasMes
  matriculaVinculoDescricao = matriculas.funcionario.vinculoEmpregaticio.descricao
  vinculoEmpregaticio = matriculas.funcionario.vinculoEmpregaticio.descricao
  cargo = matriculas.funcionario?.cargoComissionado?.descricao ?: matriculas.funcionario?.cargo?.descricao ?: matriculas.estagiario?.cargo?.descricao 
  banco = matriculas.contaBancariaPagamento.agencia.banco.nome
  categoriaSefip = matriculas.funcionario.vinculoEmpregaticio.sefip
  
  matriculaLotacaoFisica = ''
  criterioLotacaoFisica = Criterio.onde('dataInicio').menorQue(Datas.hoje(), [formatacao: 'yyyy-MM-dd']).e(Criterio.grupo(Criterio.onde('dataFim').maiorQue(Datas.hoje(), [formatacao: 'yyyy-MM-dd']).ou('dataFim').ehNulo()))
  dadosMatricula.buscaMatriculaLotacaoFisica(campos: "lotacaoFisica.descricao", parametros: [matriculaId: matriculas.id], criterio: criterioLotacaoFisica).each { lotacao ->
    matriculaLotacaoFisica = lotacao.lotacaoFisica.descricao
  }
  
  
  id = folhas.id
  processamento = Caracteres.capitaliza(folhas.tipoProcessamento)
  subProcessamento = Caracteres.capitaliza(folhas.subTipoProcessamento)
  
  matriculaNumero = matriculas.codigoMatricula.numero
  matriculaContrato = matriculas.codigoMatricula.contrato
  numeroMatriculaFormatado = codigoMatriculaFormatado(matriculaNumero, matriculaContrato)
  dataPagamento = folhas.dataPagamento
  optanteFgts = folhas.matricula.funcionario.optanteFgts
  
  quebraCampo = ""
  descricaoQuebra = ""
  if(pQuebra == 'grupoFuncional') {
    quebraCampo = grupoFuncional
    descricaoQuebra = "Grupo funcional"
    
  } else if(pQuebra == 'organogramaNivel3') {
    quebraCampo = matriculaOrganogramaNumero + ' - ' +matriculaOrganogramaNome
    descricaoQuebra = "Estrutura organizacional"
    
  } else if (pQuebra == 'vinculoEmpregaticio') {
    quebraCampo = vinculoEmpregaticio
    descricaoQuebra = "Vinculo Empregatício"    
    
  } else if (pQuebra == 'lotacaoFisica') {
    dadosMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros:["matriculaId":matriculas.id]).each{ itemLotacao ->        
      quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
    } 
    descricaoQuebra = "Lotação Física Principal"    
    
  } else if (pQuebra == 'cargo') {
    quebraCampo = cargo
    descricaoQuebra = "Cargo" 
    
  } else if (pQuebra == 'secretaria') {
    vSecretaria = utilParam.retornaDescricaoQuebraSecretaria(matriculas.organograma)
    if(vSecretaria){
      quebraCampo = vSecretaria.substring(11)
    }
    descricaoQuebra = "Secretaria"
  } else if (pQuebra == 'banco') {
    quebraCampo = banco
    descricaoQuebra = "Banco"
  } 
    
  // -------------------------- Eventos da Folha --------------------------
  eventosProventos = []
  eventosDescontos = []
  bruto = 0.0
  desconto = 0.0
  liquido = 0.0
  
  for (eventos in folhas.eventos.sort{it.codigoEvento}) {
    
    if (pExibeEventoFerias == "NAO" && eventos.replicado) {
      continue
    }
    
    eventoTipo = eventos.tipo
    
    if (pInformativo == 'NAO' && eventoTipo in ["INFORMATIVO_MENOS", "INFORMATIVO_MAIS"]) {
      continue
    }
    
    listaEvento = [
      eventoCodigo          : eventos.codigoEvento,
      eventoDescricao       : eventos.descricaoEvento,
      eventoTipo            : eventoTipo,
      eventoValorReferencia : eventos.valorReferencia,
      eventoValorCalculado  : eventos.valorCalculado,
    ]
    
    if ((eventoTipo == 'VENCIMENTO') || (eventoTipo == 'INFORMATIVO_MAIS')) {
      bruto += eventoTipo == 'VENCIMENTO' ? eventos.valorCalculado : 0
      eventosProventos << listaEvento
    }
    
    if ((eventoTipo == 'DESCONTO') || (eventoTipo == 'INFORMATIVO_MENOS')) {
      desconto += eventoTipo == 'DESCONTO' ? eventos.valorCalculado : 0
      eventosDescontos << listaEvento
    }
    
    liquido = bruto - desconto
    
  }
  //imprimir "folhas do id: " + folhas.id
  
  List composicaoBases = dadosFolha.buscaComposicoesBasesFolha(campos : "id, valor, siglaBase, codigoEvento, descricaoEvento, descricaoBase, classificacaoBaseCalculo", parametros: [idFolha: folhas.id]).collect()
  

  // -------------------------- Base FGTS da Folha --------------------------
  aliquotaFgts = 0

  filtro = "competencia = '${pCompetencia}'"
  aliquotaFgts = fonteEncargosInssFgts.busca(criterio: filtro, campos: "aliquotaFgts,competencia")
                .find { item -> item?.aliquotaFgts >= 8 }?.aliquotaFgts ?: 0

  if (categoriaSefip == 'MENOR_APRENDIZ') {
      aliquotaFgts = 2
  }

  def valorBaseFGTS = 0
  valorBaseFGTS = composicaoBases.sum(0, { b -> ['FGTS_13_SALARIO','FGTS_AVISO_PREVIO','FGTS_FERIAS','FGTS'].contains(b.classificacaoBaseCalculo) ? b.valor : 0 } )
  if (valorBaseFGTS > 0) {
    valorBaseFGTS = valorBaseFGTS * (aliquotaFgts / 100)
    valorBaseFGTS = Numeros.trunca(valorBaseFGTS, 2)
  }

  
  // -------------------------- Base IRRF da Folha --------------------------
  def valorBaseIRRF = 0
  valorBaseIRRF = composicaoBases.sum(0, { b -> ['IRRF','IRRF_13_SALARIO','IRRF_FERIAS_RESCISAO','IRRF_FERIAS'].contains(b.classificacaoBaseCalculo) ? b.valor : 0 } )

  // Regime utilizado conforme dataPagamento da folha
  def isRegimeCaixaFolha = isRegimeCaixaNaData(folhas.dataPagamento, mapaRegimeVigencias)
  
  def impactoIrrfOutrasFolhas = 'N'
  if (isRegimeCaixaFolha && folhas.isFolhasAnteriores == true) {
      impactoIrrfOutrasFolhas = 'S'
  }

  impactoIrrfOutrasFolhas = (impactoIrrfOutrasFolhas == 'S') ? 'S' : 'N'
  

  valorTotalBasePrevidencia = 0
  // -------------------------- Base PrevidFed da Folha --------------------------
  def valorBasePrevFed = 0
  valorBasePrevFed = composicaoBases.sum(0, { b -> ['INSS_13_SALARIO','INSS','INSS_FERIAS'].contains(b.classificacaoBaseCalculo) ? b.valor : 0 } )
  
  // -------------------------- Base PreviEst da Folha --------------------------
  def valorBasePrevEst = 0
  valorBasePrevEst = composicaoBases.sum(0, { b -> ['PREV_ESTADUAL','PREV_ESTADUAL_13_SALARIO','PREV_ESTADUAL_FERIAS'].contains(b.classificacaoBaseCalculo) ? b.valor : 0 } )
  
  // -------------------------- Base Assis da Folha --------------------------
  def valorBaseAssis = 0
  valorBaseAssis = composicaoBases.sum(0, { b -> ['FUNDO_ASSISTENCIA','FUNDO_ASSISTENCIA_13_SALARIO','FUNDO_ASSISTENCIA_FERIAS'].contains(b.classificacaoBaseCalculo) ? b.valor : 0 } )
  
  // -------------------------- Base FundoPrev da Folha --------------------------
  def valorBaseFundoPrev = 0
  valorBaseFundoPrev = composicaoBases.sum(0, { b -> ['FUNDO_PREVIDENCIA','FUNDO_PREVIDENCIA_13_SALARIO','FUNDO_PREVIDENCIA_FERIAS'].contains(b.classificacaoBaseCalculo) ? b.valor : 0 } )
  
  // -------------------------- Base FundoFin da Folha --------------------------
  def valorBaseFundoFin = 0
  valorBaseFundoFin = composicaoBases.sum(0, { b -> ['FUNDO_FINANCEIRO','FUNDO_FINANCEIRO_13_SALARIO','FUNDO_FINANCEIRO_FERIAS'].contains(b.classificacaoBaseCalculo) ? b.valor : 0 } )
  
  valorTotalBasePrevidencia += Numeros.arredonda((valorBasePrevFed + valorBasePrevEst + valorBaseAssis + valorBaseFundoPrev + valorBaseFundoFin), 2)   
  
  retornoLista << [quebraCampo: quebraCampo, 
                   matriculaOrganogramaId: matriculaOrganogramaId, 
                   competencia: competenciaDataFinal, 
                   processamento: processamento, 
                   subProcessamento: subProcessamento, 
                   matriculaNumero: matriculaNumero,
                   matriculaContrato: matriculaContrato,
                   numeroMatriculaFormatado: numeroMatriculaFormatado, 
                   bruto: bruto, 
                   desconto: desconto, 
                   liquido: liquido,
                   dataPagamento: dataPagamento,
                   eventosProventos: eventosProventos,
                   eventosDescontos: eventosDescontos,
                   valorBaseFGTS: valorBaseFGTS,
                   valorTotalBasePrevidencia: valorTotalBasePrevidencia,
                   valorBaseIRRF: valorBaseIRRF,
                   impactoIrrfOutrasFolhas: impactoIrrfOutrasFolhas,
                   exibeLegendaIrrf: impactoIrrfOutrasFolhas,                    
                   pessoaNome: nomeSocial ?: pessoaNome, 
                   pessoaNomeSort: formatarTexto(pessoaNome), 
                   pessoaCPF: pessoaCPF,  
                   matriculaCargoNome: matriculaCargoNome,
                   matriculaOrganogramaNumero: matriculaOrganogramaNumero,
                   matriculaOrganogramaNome: matriculaOrganogramaNome,
                   matriculaLotacaoFisica: matriculaLotacaoFisica,
                   matriculaSalario: matriculaSalario,
                   matriculaNivelDescricao: matriculaNivelDescricao,
                   matriculaClasseDescricao: matriculaClasseDescricao,  
                   matriculaReferenciaDescricao: matriculaReferenciaDescricao,
                   matriculaCategoria: matriculaCategoria,
                   matriculaDataAdmissao: matriculaDataAdmissao, 
                   grupoFuncional: grupoFuncional, 
                   optanteFgts: optanteFgts, 
                   matriculaHorasMes: matriculaHorasMes,
                   matriculaVinculoDescricao: matriculaVinculoDescricao,
                   tipoProcessamentoString: tipoProcessamentoString,
                   subTipoProcessamentoString: subTipoProcessamentoString,
                   secretariaQuebra: secretaria, 
                   descricaoQuebra: descricaoQuebra]

}

//----- Ordenação lista ----
if (pOrdem == 'codigo') {
  sorted = retornoLista.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.matriculaNumero <=> o2.matriculaNumero }
} else {
  sorted = retornoLista.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.pessoaNomeSort <=> o2.pessoaNomeSort }
}


sorted.each { item ->
  //imprimir item
  fonte.inserirLinha(
    quebraCampo: item.quebraCampo,
    competencia: item.competencia,
    processamento: item.processamento,
    subProcessamento: item.subProcessamento,
    matriculaNumero: item.matriculaNumero,
    matriculaContrato: item.matriculaContrato,
    numeroMatriculaFormatado : item.numeroMatriculaFormatado,
    bruto: item.bruto,
    desconto: item.desconto,
    liquido: item.liquido,
    dataPagamento: item.dataPagamento,
    eventosProventos: item.eventosProventos,
    eventosDescontos: item.eventosDescontos,
    valorBaseFGTS: item.valorBaseFGTS ?: null,
    valorTotalBasePrevidencia: item.valorTotalBasePrevidencia,
    valorBaseIRRF: item.valorBaseIRRF,
    impactoIrrfOutrasFolhas: item.impactoIrrfOutrasFolhas,  
    exibeLegendaIrrf: item.exibeLegendaIrrf,
    pessoaNome: item.pessoaNome,
    pessoaCPF: item.pessoaCPF,
    matriculaCargoNome: item.matriculaCargoNome,
    matriculaOrganogramaNumero: item.matriculaOrganogramaNumero,
    matriculaOrganogramaNome: item.matriculaOrganogramaNome,
    matriculaLotacaoFisica: item.matriculaLotacaoFisica,
    matriculaSalario: item.matriculaSalario,
    matriculaNivelDescricao: item.matriculaNivelDescricao,
    matriculaClasseDescricao: item.matriculaClasseDescricao,
    matriculaReferenciaDescricao: item.matriculaReferenciaDescricao,
    matriculaCategoria: item.matriculaCategoria,
    matriculaDataAdmissao: item.matriculaDataAdmissao,
    grupoFuncional: item.grupoFuncional,
    optanteFgts: item.optanteFgts,
    matriculaHorasMes: item.matriculaHorasMes,
    matriculaVinculoDescricao: item.matriculaVinculoDescricao,
    tipoProcessamentoString: item.tipoProcessamentoString,
    subTipoProcessamentoString: item.subTipoProcessamentoString,
    secretariaQuebra: item.secretariaQuebra,
    descricaoQuebra: item.descricaoQuebra
  )  
}

def isRegimeCaixaNaData(dataReferencia, mapaVigencias) {
  
  if (!dataReferencia || !mapaVigencias) return false
  def dataRefFormatada = dataReferencia.format('yyyy-MM')
  def vigenciaAplicavel = mapaVigencias.find { it.inicioVigencia <= dataRefFormatada }
  return vigenciaAplicavel?.isCaixa == true
  
}

def formatarTexto(texto) {
  def nome = texto.toUpperCase()
  .replaceAll("~/[\\|]/", "")
  .replaceAll(~/[À|Á|Â|Ã|Ä]/, "A")
  .replaceAll(~/[È|É|Ê|Ë]/, "E")
  .replaceAll(~/[Ì|Í|Î|Ï]/, "I")
  .replaceAll(~/[Ò|Ó|Ô|Õ|Ö]/, "O")
  .replaceAll(~/[Ù|Ú|Û|Ü]/, "U")
  .replaceAll(~/[\|]/, "")
  .replaceAll(~/[\(|\)|\{|\}|\[|\]]/, " ")
  .replaceAll(~/[.|,|:|;|!|@|#|%|¨|&|*|_|+|=|§|"|'|£|¢|¬|¹|²|³|ª|º|°|~|^|´|`|<|>]/, "")
  .replaceAll(~/[Ç]/, "C")
  .replaceAll(~/[-]/, "")
  
  return nome
}

def codigoMatriculaFormatado(numero, contrato){
  if ( contrato == null || contrato == 0 ) return numero.toString()
  return "$numero/$contrato"
}

def getSubProcessamentos(listaSubProcessamentos) {
  subTiposProcessamento = [
    ADIANTAMENTO : 'Adiantamento',
    INTEGRAL     : 'Integral',
    COMPLEMENTAR : 'Complementar'
  ]
  return listaSubProcessamentos.collect { subTiposProcessamento[it] }.join(", ")
}

def getNomeSocial(idPessoa){
	nomeSocial = ""
  nomeSocial = fontePessoaFisica.busca(criterio: "id = ${idPessoa}", campos: "nomeSocial").collect{itemPessoa -> itemPessoa.nomeSocial
  }.join(',')
  return nomeSocial
}

def getProcessamentos(listaProcessamentos) {
  tiposProcessamento = [
    MENSAL                  : 'Mensal',
    DECIMO_TERCEIRO_SALARIO : '13° Salário',
    RESCISAO                : 'Rescisão',
    FERIAS                  : 'Férias'
  ]
  return listaProcessamentos.collect { tiposProcessamento[it] }.join(", ")
}

retornar fonte