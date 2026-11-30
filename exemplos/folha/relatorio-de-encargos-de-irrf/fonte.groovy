// Componentes Utilizados
_ = importar("utilitarios_folha")
UtilParam = importar('utilitario_parametro')
histMatricula = importar('dados_historico_matricula')

// Esquema da Fonte de Dados
esquema = [
  matriculaID         : Esquema.inteiro,
  matriculaCodigo     : Esquema.caracter,
  matriculaNome       : Esquema.caracter,
  organograma         : Esquema.caracter,
  grupoFuncional      : Esquema.caracter,
  competenciaFiltro   : Esquema.caracter,
  processamento       : Esquema.caracter,
  subprocessamento    : Esquema.caracter,
  baseCalculo         : Esquema.numero,
  baseOutrasEmpresas  : Esquema.numero,
  parcelaIsenta       : Esquema.numero,
  abatimento          : Esquema.numero,
  descontoDependente  : Esquema.numero,
  quantidadeDependente: Esquema.inteiro,
  deducoes            : Esquema.numero,
  taxaIRRF            : Esquema.numero,
  valorIRRF           : Esquema.numero,
  irrfFeriasAnterior  : Esquema.numero,
  colunaBaseCalc      : Esquema.numero,
  secretaria          : Esquema.caracter,
  quebraCampo         : Esquema.caracter,
  descricaoQuebra     : Esquema.caracter
]

def calcularAbatimentoDaFolha = { folhas, comp ->
    if (comp < '2023-05') {
        return Numeros.arredonda((folhas.abatimentoIrrf ?: 0.0) + (folhas.abatimentoIrrf13 ?: 0.0), 2)
    } 
    
    def simplificado = (folhas.deducaoIrrfMensalSimplificado ?: 0.0) + (folhas.deducaoIrrfMensalSimplificado13 ?: 0.0)
    def completo = (folhas.deducaoIrrfMensalCompleto ?: 0.0) + (folhas.deducaoIrrfMensalCompleto13 ?: 0.0)
    def abatimentoFinal = Numeros.arredonda(simplificado + completo, 2)
        
    return abatimentoFinal
}

// -------------------------- Leitura de Parâmetros -----------------------
somente_com_retencao = parametros.somente_com_retencao?.selecionado?.toString()?.toBoolean() ?: false
matriculaSelecao = _.getDinamicoCriterio(parametros.matriculaSelecao?.selecionados)
pHistorico = parametros.pHistorico?.selecionado ?: 'NAO'
filtroSelecaoAvancada = _.getDinamicoParametro(parametros.selecaoAvancada?.selecionados)
quebra = parametros.quebra?.selecionado?.toString() ?: ''

competenciaParam = parametros.competencia?.valor
competencia = UtilParam.retornaInicioFimMes(competenciaParam).inicio
competenciaFinal = UtilParam.retornaInicioFimMes(competenciaParam).fim
competenciaLocalDate = competenciaFinal.formatar("yyyy-MM-dd") + 'T00:00:00.000'

processamentosSelecao = parametros.processamentos?.selecionados?.collect { it.valor } ?: []
subTipoProcessamentoSelecao = parametros.subTipoProcessamento?.selecionados?.collect { it.valor } ?: []
ordenacao = _.getOrdenacaoQuebra(parametros.ordem?.selecionado?.toString() ?: '', quebra)

def fonteManutencaoEstabelecimento = Dados.pessoal.v2.manutencaoEstabelecimento
def camposManutencaoEstab = "id, inicioVigencia, encargosIrrf(id, calculoIrrf)"

def dadosManutencaoEstabelecimento = fonteManutencaoEstabelecimento
    .busca(campos: camposManutencaoEstab, criterio: "", ordenacao: "inicioVigencia desc")

def mapaRegimeVigencias = dadosManutencaoEstabelecimento
    .findAll { it.inicioVigencia != null }
    .collect { item ->
      [ inicioVigencia: item.inicioVigencia.toString(),
        isCaixa: (item.encargosIrrf?.calculoIrrf == 'REGIME_CAIXA') ]
    }
    .sort { a, b -> b.inicioVigencia <=> a.inicioVigencia }

def isRegimeCaixaNaData = { dataReferencia ->
  if (!dataReferencia || !mapaRegimeVigencias) return false
  def dataRefFormatada = dataReferencia.formatar('yyyy-MM')
  def vigenciaAplicavel = mapaRegimeVigencias.find { it.inicioVigencia <= dataRefFormatada }
  return vigenciaAplicavel?.isCaixa == true
}

boolean isRegimeCaixa = isRegimeCaixaNaData(competenciaFinal)

fonte = Dados.dinamico.v2.novo(esquema)
dadosEncargosIRRF = Dados.folha.v2.encargosIrrf
dadosMatricula = Dados.pessoal.v2.matriculas

criterioDadosFolha = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
                              .e('tipoProcessamento').contidoEm(processamentosSelecao)
                              .e('subTipoProcessamento').contidoEm(subTipoProcessamentoSelecao)

listaEncargosIrrf = []
def mapaAgrupamento = [:] 

camposIRRF = "id, dataPagamento, matricula(id, codigoMatricula(numero, contrato), pessoa(nome)), tipoProcessamento, subTipoProcessamento, baseIrrf, baseIrrf13, baseOutrasEmpresas, parcelaIsentaIrrf, abatimentoIrrf, abatimentoIrrf13, descontoPorDependente, totalDependentesIrrf, deducaoIrrf, aliquotaIrrf, aliquotaIrrf13, aliquotaIrrfFeriasRescisao, descontoIrrfMatricula, deducaoIrrfMensalSimplificado, deducaoIrrfMensalSimplificado13, deducaoIrrfMensalCompleto, deducaoIrrfMensalCompleto13"

if (isRegimeCaixa) {  
  def dataIniCaixa = competencia.formatar("yyyy-MM-dd")
  def dataFimCaixa = competenciaFinal.formatar("yyyy-MM-dd")
  criterioDadosFolha = criterioDadosFolha.toString() + " and dataPagamento >= ${dataIniCaixa} and dataPagamento <= ${dataFimCaixa}"
} else {
  criterioDadosFolha = criterioDadosFolha.e('competencia').igual(competencia.formatar("yyyy-MM"))
}

dadosEncargosIRRF.busca(campos: camposIRRF, criterio: criterioDadosFolha, parametros: [selecaoAvancada: filtroSelecaoAvancada], ordenacao: ordenacao).each { folhas ->

    def regimeFolha = isRegimeCaixaNaData(folhas.dataPagamento)
	if (regimeFolha != isRegimeCaixa) {
      return 
    }
      
    if(pHistorico.toString() == "SIM"){
      matricula = histMatricula.getHistorico(folhas.matricula.id, competenciaLocalDate)
    } else {
      matricula = folhas.matricula
    } 
    
    matriculaID = matricula.id
    matriculaCodigo = matricula.codigoMatricula.numero + " / " + matricula.codigoMatricula.contrato
    numeroMatricula = matricula.codigoMatricula.contrato
    contratoMatricula = matricula.codigoMatricula.numero
    matriculaNome = matricula.pessoa.nome
    processamento = folhas.tipoProcessamento
    subprocessamento = folhas.subTipoProcessamento
    
    def baseLiquida = Numeros.arredonda(folhas.baseIrrf ?: 0, 2) + Numeros.arredonda(folhas.baseIrrf13 ?: 0, 2)
    abatimento = calcularAbatimentoDaFolha(folhas, competencia.formatar("yyyy-MM"))    
    def baseCalculoBruta = baseLiquida + abatimento    
      
    baseOutrasEmpresas = folhas.baseOutrasEmpresas 
    parcelaIsenta = folhas.parcelaIsentaIrrf
    descontoDependente = folhas.descontoPorDependente
    quantidadeDependente = folhas.totalDependentesIrrf
    deducoes = folhas.deducaoIrrf
    taxaIRRF = (folhas.aliquotaIrrf ?: 0) + (folhas.aliquotaIrrf13 ?: 0) + (folhas.aliquotaIrrfFeriasRescisao ?: 0)
    valorIRRF = folhas.descontoIrrfMatricula
    irrfFeriasAnterior = 0
    
    String competenciaFiltro = isRegimeCaixa && folhas.dataPagamento ? folhas.dataPagamento.formatar("MM/yyyy") : competencia.formatar("MM/yyyy")
    
    criterioMatricula = Criterio.onde('id').igual(folhas.matricula.id)
    organograma = ""; grupoFuncional = ""; vinculoEmpregaticio = ""; cargo = ""; secretaria = ""
    
    dadosMatricula.busca(campos: "organograma(descricao, id), grupoFuncional(descricao), funcionario(cargo(descricao), vinculoEmpregaticio(descricao))", criterio: criterioMatricula).each { matriculaItem ->
      if(pHistorico.toString() == "NAO") matricula = matriculaItem
      organograma = matricula.organograma.descricao
      grupoFuncional = matricula.grupoFuncional.descricao
      vinculoEmpregaticio = matricula.funcionario.vinculoEmpregaticio.descricao
      cargo = matricula.funcionario.cargo.descricao       
      secretaria = UtilParam.getDescricaoOrganograma(matricula.organograma.id, true, 0)
    }
    
    def inserirLinha = true
    if (quebra.toString() == 'secretaria' && !secretaria) inserirLinha = false
    
    quebraCampo = ""
    descricaoQuebra = ""
    if(quebra == 'grupoFuncional') {    
      quebraCampo = grupoFuncional; descricaoQuebra = "Grupo funcional"
    } else if(quebra == 'organogramaNivel3') {    
      quebraCampo = organograma; descricaoQuebra = "Estrutura organizacional"
    } else if (quebra == 'vinculoEmpregaticio') {   
      quebraCampo = vinculoEmpregaticio; descricaoQuebra = "Vinculo Empregatício"   
    } else if (quebra == 'lotacaoFisica') {
      dadosMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros:["matriculaId":matriculaID]).each{ itemLotacao ->       
        quebraCampo = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
      } 
      descricaoQuebra = "Lotação Física Principal"    
    } else if (quebra == 'cargo') {
      quebraCampo = cargo; descricaoQuebra = "Cargo"  
    } else if (quebra == 'secretaria' && secretaria) {
      quebraCampo = secretaria.secretariaDescricao.substring(11); descricaoQuebra = "Secretaria"
    }
    
    if (inserirLinha) {
      def chaveAgrupamento = matriculaID.toString() + "-" + quebraCampo.toString()      
      
      if (mapaAgrupamento.containsKey(chaveAgrupamento)) {
        def itemExist = mapaAgrupamento[chaveAgrupamento]
        
        itemExist.baseOutrasEmpresas += baseOutrasEmpresas
        itemExist.deducoes += deducoes
        itemExist.valorIRRF += valorIRRF
        
        if (isRegimeCaixa) {
            itemExist.baseCalculo += baseCalculoBruta
            itemExist.colunaBaseCalc += baseCalculoBruta
            itemExist.abatimento += abatimento
        } else {
            itemExist.baseIrrfLiquida += baseLiquida
            itemExist.abatimento += abatimento
        }
        
        itemExist.descontoDependente += descontoDependente
        if (quantidadeDependente > itemExist.quantidadeDependente) itemExist.quantidadeDependente = quantidadeDependente
        if (taxaIRRF >= itemExist.taxaIRRF) {
          itemExist.taxaIRRF = taxaIRRF
          itemExist.parcelaIsenta = parcelaIsenta 
        }

        if (!itemExist.processamento.contains(processamento)) itemExist.processamento += " / " + processamento
        if (!itemExist.subprocessamento.contains(subprocessamento)) itemExist.subprocessamento += " / " + subprocessamento
        
      } else {

        mapaAgrupamento[chaveAgrupamento] = [
          matriculaID         : matriculaID,
          numeroMatricula     : numeroMatricula,
          contratoMatricula   : contratoMatricula,
          matriculaCodigo     : matriculaCodigo,
          matriculaNome       : matriculaNome,
          organograma         : organograma,
          grupoFuncional      : grupoFuncional,
          secretaria          : secretaria,
          competenciaFiltro   : competenciaFiltro,
          processamento       : processamento,
          subprocessamento    : subprocessamento,
          baseIrrfLiquida     : baseLiquida, // Usado apenas no regime de competência
          baseCalculo         : isRegimeCaixa ? baseCalculoBruta : 0.0,
          baseOutrasEmpresas  : baseOutrasEmpresas,
          parcelaIsenta       : parcelaIsenta,
          abatimento          : abatimento,
          descontoDependente  : descontoDependente,
          quantidadeDependente: quantidadeDependente,
          deducoes            : deducoes,
          taxaIRRF            : taxaIRRF,
          valorIRRF           : valorIRRF,
          irrfFeriasAnterior  : irrfFeriasAnterior,
          colunaBaseCalc      : isRegimeCaixa ? baseCalculoBruta : 0.0,
          quebraCampo         : quebraCampo,
          descricaoQuebra     : descricaoQuebra
        ]
      }
    }
}

mapaAgrupamento.each { chave, item ->   
    if (!somente_com_retencao || item.valorIRRF > 0) {      
      
      if (!isRegimeCaixa) {
          def baseAntes = item.baseCalculo
          item.baseCalculo = item.baseIrrfLiquida + item.abatimento
          item.colunaBaseCalc = item.baseCalculo
      } 
      listaEncargosIrrf << item
    } 
}

if (parametros.quebra?.selecionado?.toString() in ['secretaria', 'grupoFuncional', 'organogramaNivel3', 'vinculoEmpregaticio', 'lotacaoFisica', 'cargo']) {
  def ordem = parametros.ordem?.selecionado?.toString() ?: ''
  if (ordem == 'codigo') {
    listaEncargosIrrf.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.numeroMatricula <=> o2.numeroMatricula ?: o1.contratoMatricula <=> o2.contratoMatricula ?: o1.matriculaNome <=> o2.matriculaNome }
  } else {
    listaEncargosIrrf.sort { o1, o2 -> o1.quebraCampo <=> o2.quebraCampo ?: o1.matriculaNome <=> o2.matriculaNome ?: o1.numeroMatricula <=> o2.numeroMatricula ?: o1.contratoMatricula <=> o2.contratoMatricula }
  }
}

listaEncargosIrrf.each { item ->
  fonte.inserirLinha(
    matriculaID: item.matriculaID,
    matriculaCodigo: item.matriculaCodigo,
    matriculaNome: item.matriculaNome,
    organograma: item.organograma,
    grupoFuncional: item.grupoFuncional,
    secretaria: item.secretaria,
    competenciaFiltro: item.competenciaFiltro,
    processamento: item.processamento,
    subprocessamento: item.subprocessamento,
    baseCalculo: item.baseCalculo,
    baseOutrasEmpresas: item.baseOutrasEmpresas,
    parcelaIsenta: item.parcelaIsenta,
    abatimento: item.abatimento,
    descontoDependente: item.descontoDependente,
    quantidadeDependente: item.quantidadeDependente,
    deducoes: item.deducoes,
    taxaIRRF: item.taxaIRRF,
    valorIRRF: item.valorIRRF,
    irrfFeriasAnterior: item.irrfFeriasAnterior,
    colunaBaseCalc: item.colunaBaseCalc,
    quebraCampo: item.quebraCampo,
    descricaoQuebra: item.descricaoQuebra
  )
}

retornar fonte