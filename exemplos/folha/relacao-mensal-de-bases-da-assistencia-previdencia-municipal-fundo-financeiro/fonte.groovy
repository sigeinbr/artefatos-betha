// -------------------------------- Componentes --------------------------------
utilitarioParametro = importar('utilitario_parametro')

// ------------------------ Esquema da Fonte de Dados --------------------------
esquema = [
  competencia: Esquema.data,
  processamento: Esquema.caracter,
  pessoaNome: Esquema.caracter,
  matriculaNumero: Esquema.caracter,
  remuneracao: Esquema.numero,
  valorBasePrevidencia: Esquema.numero,
  valorEventoPrevidencia: Esquema.numero,
  valorDescontadoFundoPrevidencia: Esquema.numero,
  valorTaxaFundoPrevidencia: Esquema.numero,
  valorAporteFundoPrevidencia: Esquema.numero,
  valorDeducaoFundoPrevidencia: Esquema.numero,
  percentualDescontadoFundoPrevidencia: Esquema.numero,
  percentualTaxaFundoPrevidencia: Esquema.numero,
  percentualAporteFundoPrevidencia: Esquema.numero,
  codigoQuebra: Esquema.caracter,
  descricaoQuebra: Esquema.caracter,
  tituloQuebra: Esquema.caracter,
  quebra: Esquema.caracter
]

// Parâmetros 
def competenciaParam = parametros.competencia.valor
def limitesCompetencia = utilitarioParametro.retornaInicioFimMes(competenciaParam)

competencia = limitesCompetencia.fim 
competenciaHistorico = competencia.formatar("yyyy-MM-dd") + "T00:00:00.000"

tiposProcessamento = parametros.tipoProcessamento.selecionados.collect { tipoProcessamento -> return tipoProcessamento.toString() }
descricaoProcessamentos = tiposProcessamento.collect{ processamento -> formatarTipoProcessamento(processamento) }.join(', ')

subTiposProcessamento = parametros.subTipoProcessamento.selecionados.collect { subTipoProcessamento -> return subTipoProcessamento.toString() }
descricaoProcessamentos = descricaoProcessamentos.concat(" - ").concat(subTiposProcessamento.collect{ processamento -> formatarSubTipoProcessamento(processamento) }.join(', '))

tipoPrevidenciaSelecionadas = parametros.tipoPrevidencia.selecionados.collect { tipoPrevidencia -> tipoPrevidencia.toString() }
filtroTipoPrevidencia = parametros.tipoPrevidencia.selecionados.collect { tipoPrevidencia ->  formatarTipoPrevidencia(tipoPrevidencia.toString()) }

matriculaSelecao = parametros.matriculaSelecao.selecionados.join(', ')
selecaoAvancada = parametros.selecaoAvancada.selecionados.join(', ')
arredonda = parametros.arredonda.selecionado.valor

quebra = parametros.quebra.selecionado.toString()?: ""
ordemQuebra = parametros.ordemQuebra.selecionado.toString()?: ""
ordemMatricula = parametros.ordemMatricula.selecionado.toString()?: ""

def classificacoes = construirClassificacoesPrevidencia(tipoPrevidenciaSelecionadas, tiposProcessamento)
def classificacoesPrevidenciaValorBase = classificacoes.base
def classificacoesPrevidenciaValorContribuicao = classificacoes.contribuicao

// ------------------------ Mapas --------------------
def mapaClassificacaoContribuicaoParaPrevidencia = [:]
["FUNDO_PREVIDENCIA", "FUNDO_FINANCEIRO", "FUNDO_ASSISTENCIA", "ESTADUAL"].each { prev ->
  def chave = formatarTipoPrevidenciaContribuicao(prev)
  def valor = formatarTipoPrevidencia(prev)
  if (chave && valor) { mapaClassificacaoContribuicaoParaPrevidencia[chave] = valor }
}

def mapaClassificacaoContribuicaoParaPrevidencia13Sal = [:]
["FUNDO_PREVIDENCIA", "FUNDO_FINANCEIRO", "FUNDO_ASSISTENCIA", "ESTADUAL"].each { prev ->
  def chave = formatarTipoPrevidenciaDecimoTerceiroContribuicao(prev)
  def valor = formatarTipoPrevidencia(prev)
  if (chave && valor) { mapaClassificacaoContribuicaoParaPrevidencia13Sal[chave] = valor }
}

def mapaPrevidenciaParaOriginal = [:]
["FUNDO_PREVIDENCIA", "FUNDO_FINANCEIRO", "FUNDO_ASSISTENCIA", "ESTADUAL"].each { prev ->
  def chave = formatarTipoPrevidencia(prev)
  def valor = prev
  if (chave && valor) { mapaPrevidenciaParaOriginal[chave] = valor }
}

// --------------------------- Fonte de dados --------------------------
fonte = Dados.dinamico.v2.novo(esquema)
fonteMatriculas = Dados.pessoal.v2.matriculas;
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula
fonteManutencaoEstabelecimento = Dados.pessoal.v2.manutencaoEstabelecimento;
fonteRemuneracoes = Dados.folha.v2.remuneracoes;
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fontePlanosPrevidencia = Dados.folha.v2.planosPrevidencia;

//Variáveis
valoresPrevidencia = []
mapaValoresEventosDaFolha = [:]
mapaHistoricoMatriculas = [:]

tabelaEncargosVigente = obterTabelaEncargosVigente(fonteManutencaoEstabelecimento, competencia)

tetoRpps = calcularTetoRpps(tabelaEncargosVigente)

def mapaPlanosPrevidencia = construirMapaPlanosPrevidencia(fontePlanosPrevidencia, competenciaHistorico)

filtroRemuneracoes = "competencia = '${competencia.formatar("yyyy-MM")}' and subTipoProcessamento in ('${subTiposProcessamento.join("','")}')"

if(tiposProcessamento.size() > 0){
  tiposProcessamento = tiposProcessamento.collect{ it }
  filtroRemuneracoes += " and tipoProcessamento in ('${tiposProcessamento.join("','")}')"
}

if (matriculaSelecao){
  filtroRemuneracoes += " and matricula.id in (${matriculaSelecao})"
}

filtroParametros = ["selecaoAvancada": "", "vigenciaHistoricaSelecao": competenciaHistorico]
if (selecaoAvancada) {
  filtroSelecaoAvancada = Criterio.onde('id').contidoEm(selecaoAvancada, [delimitador: ''])
  filtroParametros = ["selecaoAvancada": filtroSelecaoAvancada, "vigenciaHistoricaSelecao": competenciaHistorico]
}

listaFolhasPorMatricula = fonteRemuneracoes.busca(campos: "id, matricula(id), codigoMatricula(numero,contrato)", criterio: filtroRemuneracoes, parametros: filtroParametros).groupBy { folha -> folha.matricula.id }

listaIdFolhas = listaFolhasPorMatricula.values().id.flatten().unique()
listaMatriculasId = listaFolhasPorMatricula.values().matricula.id.flatten().unique()

listaMatriculasId.collate(25).each { listaId ->
  
  camposHistoricoMatriculas = "id, inicioVigencia, pessoa(id, nome, cpf, dataNascimento, pis), tipo, codigoMatricula(numero, contrato), rendimentoMensal, funcionario(previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro, previdencias(tipo, plano(id))), conselheiroTutelar(previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro), aposentado(previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro, previdencias(tipo, plano(id))), pensionista(previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro, previdencias(tipo, plano(id))), grupoFuncional(descricao), organograma(configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso), id, numero, nivel, descricao), funcionario.cargo.descricao,conselheiroTutelar.cargo.descricao,estagiario.cargo.descricao"
  
  filtroHistoricoMatriculas = "(origem.id in (${listaId.join(',')}) or id in (${listaId.join(',')})) and inicioVigencia <= \"$competenciaHistorico\""
  
  fonteHistoricoMatricula.buscaHistoricoMatricula(campos: camposHistoricoMatriculas, criterio: filtroHistoricoMatriculas, ordenacao: "inicioVigencia desc").each { matricula ->
    def numero = matricula.codigoMatricula.numero
    def contrato = matricula.codigoMatricula.contrato
    def contratoNormalizado = (contrato != null && contrato.toString().trim() != "") ? contrato.toString() : "0"
    def chaveContrato = "${numero}-${contratoNormalizado}"
    
    if (!mapaHistoricoMatriculas[chaveContrato]) {
      mapaHistoricoMatriculas[chaveContrato] = matricula
    }
  }
}

def listaIdsPessoas = mapaHistoricoMatriculas.values().findAll { it != null }.collect { it.pessoa.id }.unique()
def nomesSociaisMap = obterMapaNomesSociais(listaIdsPessoas, fontePessoaFisica)

listaIdFolhas.collate(50).each { listaId ->
  def filtroEventosDaFolha = Criterio.onde('configuracao.classificacao').contidoEm(classificacoesPrevidenciaValorContribuicao, [delimitador: '"'])
  fonteRemuneracoes.buscaEventosDeFolhas(campos: "replicado, folhaId, classificacaoEvento, valorCalculado", criterio: filtroEventosDaFolha, parametros: [folhasIds: listaId.join(',')]).each { evento ->
    def tipoPrevidenciaDoEvento = mapaClassificacaoContribuicaoParaPrevidencia[evento.classificacaoEvento] ?: mapaClassificacaoContribuicaoParaPrevidencia13Sal[evento.classificacaoEvento]
    if (tipoPrevidenciaDoEvento) {
      if (!mapaValoresEventosDaFolha[evento.folhaId]) {
        mapaValoresEventosDaFolha[evento.folhaId] = [:]
      }
      def valorAtual = mapaValoresEventosDaFolha[evento.folhaId][tipoPrevidenciaDoEvento] ?: 0.00
      mapaValoresEventosDaFolha[evento.folhaId][tipoPrevidenciaDoEvento] = valorAtual + evento.valorCalculado
      replicado = evento.replicado
    }
  }
}

listaFolhasPorMatricula.each { matriculaId, folhasMatricula ->
  
  numeroMatricula = folhasMatricula.codigoMatricula.numero.find()?: nulo
  contrato = folhasMatricula.codigoMatricula?.contrato?.find()
  contratoMatricula = contrato ? " / ${contrato}" : ""
  
  def contratoNormalizado = (contrato != null && contrato.toString().trim() != "") ? contrato.toString() : "0"
  def chaveContrato = "${numeroMatricula}-${contratoNormalizado}"
  
  historicoMatriculaVigente = mapaHistoricoMatriculas[chaveContrato]?: nulo
  
  if (historicoMatriculaVigente) {
    
    nomeSocial = nomesSociaisMap[historicoMatriculaVigente.pessoa.id] ?: ""
    nomePessoa = historicoMatriculaVigente.pessoa.nome ?: "Não Informado"
    rendimentoMensal = historicoMatriculaVigente.rendimentoMensal?: 0.00
    
    descricaoQuebra = ""
    codigoQuebra = ""
    tituloQuebra = ""
    
    if(quebra == 'secretaria') {
      descricaoQuebra = utilitarioParametro.retornaDescricaoQuebraSecretaria(historicoMatriculaVigente.organograma).split("-")[1]
      codigoQuebra = utilitarioParametro.retornaDescricaoQuebraSecretaria(historicoMatriculaVigente.organograma).substituir("Secretaria:", "").findAll( /\d+/ )[0]
      tituloQuebra = codigoQuebra + " - " + descricaoQuebra
    } else if (quebra == 'organograma') {
      descricaoQuebra = historicoMatriculaVigente.organograma.descricao?: "Não Informado"
      codigoQuebra = historicoMatriculaVigente.organograma.numero?: "Não Informado"
      tituloQuebra = codigoQuebra + " - " + descricaoQuebra
    } else if (quebra == 'grupoFuncional') {
      descricaoQuebra = historicoMatriculaVigente.grupoFuncional.descricao?: "Não Informado"
      codigoQuebra = ""
      tituloQuebra = descricaoQuebra
    } else if (quebra == 'lotacaoFisica') {
      dadosHistoricoLotacaoFisica = fonteMatriculas.buscaMatriculaLotacaoFisica(campos: "lotacaoFisica(numero, descricao), dataInicio", parametros: [matriculaId: matriculaId], ordenacao: "dataInicio desc")
      lotacaoFisicaVigente = buscaLotacaoFisicaVigenteNaCompetencia(dadosHistoricoLotacaoFisica, competencia)
      descricaoQuebra = lotacaoFisicaVigente? lotacaoFisicaVigente.lotacaoFisica.descricao : ""
      codigoQuebra = lotacaoFisicaVigente? lotacaoFisicaVigente.lotacaoFisica.numero : ""
      tituloQuebra = codigoQuebra && descricaoQuebra? codigoQuebra + " - " + descricaoQuebra : descricaoQuebra? descricaoQuebra : "Não Informado"
    }
    
    def tiposPrevidenciaDaMatricula = []
    def vinculo = historicoMatriculaVigente.funcionario ?: historicoMatriculaVigente.conselheiroTutelar ?: historicoMatriculaVigente.aposentado ?: historicoMatriculaVigente.pensionista
    def listaPrevidencias = historicoMatriculaVigente.funcionario?.previdencias ?: historicoMatriculaVigente.aposentado?.previdencias ?: historicoMatriculaVigente.pensionista?.previdencias
    
    if (vinculo) {
      if (vinculo.previdenciaEstadual)         { tiposPrevidenciaDaMatricula << "PREVIDENCIA_ESTADUAL" }
      if (vinculo.previdenciaFundoAssistencia) { tiposPrevidenciaDaMatricula << "ASSISTENCIA_MUNICIPAL" }
      if (vinculo.previdenciaFundoPrevidencia) { tiposPrevidenciaDaMatricula << "PREVIDENCIA_PROPRIA" }
      if (vinculo.previdenciaFundoFinanceiro)  { tiposPrevidenciaDaMatricula << "FUNDO_FINANCEIRO" }
    }
    
    def tiposValidosParaProcessar = tiposPrevidenciaDaMatricula.findAll { tipo -> filtroTipoPrevidencia.contains(tipo) }
    
    tiposValidosParaProcessar.each { tipoPrevidenciaAtual ->
      
      def percentuais = obterPercentuaisPrevidencia(tipoPrevidenciaAtual, listaPrevidencias, mapaPlanosPrevidencia, mapaPrevidenciaParaOriginal, tabelaEncargosVigente)
      
      def tipoPrevidenciaOriginal = mapaPrevidenciaParaOriginal[tipoPrevidenciaAtual]
      def classificacoesBaseParaTipoAtual = obterClassificacoesBase(tipoPrevidenciaOriginal, tiposProcessamento)
      
      def valorTotalBasePrevidencia = 0.00
      def valorTotalEventoPrevidencia = 0.00
      
      folhasMatricula.each { folha ->
        def eventosDaFolha = mapaValoresEventosDaFolha[folha.id]
        def valorEventoPrevidencia = eventosDaFolha ? (eventosDaFolha[tipoPrevidenciaAtual] ?: 0.00) : 0.00
        valorTotalEventoPrevidencia += valorEventoPrevidencia
        
        def filtroComposicoesBasesFolha = Criterio.onde('base.classificacao').contidoEm(classificacoesBaseParaTipoAtual, [delimitador: '"'])
        def composicoesBaseFolha = fonteRemuneracoes.buscaComposicoesBasesFolha(campos: "valor, classificacaoBaseCalculo", criterio: filtroComposicoesBasesFolha, parametros: [idFolha: folha.id])
        
        valorTotalBasePrevidencia += composicoesBaseFolha.sum(0.0) { it.valor }
      }
      
      def valoresCalculados = calcularValoresPrevidencia(valorTotalBasePrevidencia, valorTotalEventoPrevidencia, percentuais, arredonda)
      
      def valoresPrevidenciaFolha = [
        competencia: competencia,
        processamento: descricaoProcessamentos,
        pessoaNome: nomeSocial ?: nomePessoa,
        matriculaNumero: "${numeroMatricula}${contratoMatricula}",
        remuneracao: rendimentoMensal,
        valorBasePrevidencia: valoresCalculados.base,
        valorEventoPrevidencia: valoresCalculados.evento,
        valorDescontadoFundoPrevidencia: valoresCalculados.fundo,
        valorTaxaFundoPrevidencia: valoresCalculados.taxa,
        valorAporteFundoPrevidencia: valoresCalculados.aporte,
        valorDeducaoFundoPrevidencia: 0.00,
        percentualDescontadoFundoPrevidencia: percentuais.fundo, 
        percentualTaxaFundoPrevidencia: percentuais.taxa,             
        percentualAporteFundoPrevidencia: percentuais.aporte,         
        codigoQuebra: codigoQuebra,
        descricaoQuebra: descricaoQuebra,
        tituloQuebra: tituloQuebra,
        quebra: quebra
      ]
      valoresPrevidencia << valoresPrevidenciaFolha
    }
  }
}

// --- ORDENAÇÃO ---
if (quebra && !ordemQuebra && !ordemMatricula) {
  valoresPrevidencia = valoresPrevidencia.sort{a, b -> a.tituloQuebra <=> b.tituloQuebra}
} else if (ordemQuebra && !ordemMatricula) {
  if (ordemQuebra == "codigo" && quebra != "grupoFuncional") {
    valoresPrevidencia = valoresPrevidencia.sort{a, b -> safeToInteger(a.codigoQuebra) <=> safeToInteger(b.codigoQuebra)}
  } else {
    valoresPrevidencia = valoresPrevidencia.sort{a, b -> a.descricaoQuebra <=> b.descricaoQuebra}
  }
} else if (ordemQuebra && ordemMatricula) {
  if(ordemQuebra == "codigo" && quebra != "grupoFuncional") {
    if(ordemMatricula == "codigoMatricula") {
      valoresPrevidencia = valoresPrevidencia.sort{a, b -> safeToInteger(a.codigoQuebra) <=> safeToInteger(b.codigoQuebra) ?: safeToInteger(a.matriculaNumero) <=> safeToInteger(b.matriculaNumero)}
    } else {
      valoresPrevidencia = valoresPrevidencia.sort{a, b -> safeToInteger(a.codigoQuebra) <=> safeToInteger(b.codigoQuebra) ?: a.pessoaNome <=> b.pessoaNome}
    }
  } else {
    if(ordemMatricula == "codigoMatricula"){
      valoresPrevidencia = valoresPrevidencia.sort{a, b -> a.descricaoQuebra <=> b.descricaoQuebra ?: safeToInteger(a.matriculaNumero) <=> safeToInteger(b.matriculaNumero)}
    }else{
      valoresPrevidencia = valoresPrevidencia.sort{a, b -> a.descricaoQuebra <=> b.descricaoQuebra ?: a.pessoaNome <=> b.pessoaNome}
    }
  }
} else if(quebra && !ordemQuebra && ordemMatricula) {
  if (ordemMatricula == "codigoMatricula") {
    valoresPrevidencia = valoresPrevidencia.sort{a, b -> a.tituloQuebra <=> b.tituloQuebra ?: safeToInteger(a.matriculaNumero) <=> safeToInteger(b.matriculaNumero)}
  } else {
    valoresPrevidencia = valoresPrevidencia.sort{a, b -> a.tituloQuebra <=> b.tituloQuebra ?: a.pessoaNome <=> b.pessoaNome}
  }
} else if (!quebra && !ordemQuebra && ordemMatricula) {
  if(ordemMatricula == "codigoMatricula") {
    valoresPrevidencia = valoresPrevidencia.sort{a, b -> safeToInteger(a.matriculaNumero) <=> safeToInteger(b.matriculaNumero)}
  } else {
    valoresPrevidencia = valoresPrevidencia.sort{a, b -> a.pessoaNome <=> b.pessoaNome}
  }
}

valoresPrevidencia.each { valorPrevidencia ->
  fonte.inserirLinha(valorPrevidencia)
}

retornar fonte

// ==============================================================================
// ================================= FUNÇÕES ====================================
// ==============================================================================

def safeToInteger(val) {
  if (!val) return 0
  def apenasNumeros = val.toString().replaceAll(/\D/, '')
  return apenasNumeros.isInteger() ? apenasNumeros.toInteger() : 0
}

def obterMapaNomesSociais(listaIdsPessoas, fontePessoaFisica) {
  def mapaSociais = [:]
  if (listaIdsPessoas && listaIdsPessoas.size() > 0) {
    listaIdsPessoas.collate(50).each { loteIds ->
      def idsIn = loteIds.join(',')
      fontePessoaFisica.busca(campos: "id, nomeSocial", criterio: "id in (${idsIn})").each { p ->
        if (p.nomeSocial) { mapaSociais[p.id] = p.nomeSocial }
      }
    }
  }
  return mapaSociais
}



def buscaLotacaoFisicaVigenteNaCompetencia(historicoLotacaoFisica, competencia) {
  return historicoLotacaoFisica.find { historico -> Datas.data(historico.dataInicio.ano, historico.dataInicio.mes, historico.dataInicio.dia) <= competencia }
}

def formatarTipoProcessamento(tipoProcessamento) {
  tiposProcessamentoMap = [
    "MENSAL"                  : "Mensal",
    "DECIMO_TERCEIRO_SALARIO" : "13° Salário",
    "RESCISAO"                : "Rescisão",
    "FERIAS"                  : "Férias"
  ]
  return tiposProcessamentoMap[tipoProcessamento] ? tiposProcessamentoMap[tipoProcessamento] : ""
}

def formatarSubTipoProcessamento(subTipoProcessamento) {
  subTiposProcessamentoMap = [
    "COMPLEMENTAR"      : "Complementar",
    "INTEGRAL"          : "Integral",
    "ADIANTAMENTO"      : "Adiantamento"
  ]
  return subTiposProcessamentoMap[subTipoProcessamento] ? subTiposProcessamentoMap[subTipoProcessamento] : ""
}

def formatarTipoPrevidencia(tipoPrevidencia) {
  def tipoPrevidenciaMap = [
    "FUNDO_PREVIDENCIA"         : "PREVIDENCIA_PROPRIA",
    "FUNDO_FINANCEIRO"          : "FUNDO_FINANCEIRO",
    "FUNDO_ASSISTENCIA"         : "ASSISTENCIA_MUNICIPAL",
    "ESTADUAL"                  : "PREVIDENCIA_ESTADUAL"
  ]
  return tipoPrevidenciaMap[tipoPrevidencia] ? tipoPrevidenciaMap[tipoPrevidencia] : ''
}

def formatarTipoPrevidenciaContribuicao(tipoPrevidencia) {
  def tipoPrevidenciaMap = [
    "FUNDO_PREVIDENCIA"         : "FUNDPREV",
    "FUNDO_FINANCEIRO"          : "FUNDFIN",
    "FUNDO_ASSISTENCIA"         : "FUNDASS",
    "ESTADUAL"                  : "PREVEST",
  ]
  return tipoPrevidenciaMap[tipoPrevidencia] ? tipoPrevidenciaMap[tipoPrevidencia] : ''
}

def formatarBaseFerias(tipoPrevidencia) {
  def tipoPrevidenciaBaseMap = [
    "FUNDO_PREVIDENCIA"         : "FUNDO_PREVIDENCIA_FERIAS",
    "FUNDO_FINANCEIRO"          : "FUNDO_FINANCEIRO_FERIAS",
    "FUNDO_ASSISTENCIA"         : "FUNDO_ASSISTENCIA_FERIAS",
    "ESTADUAL"                  : "PREV_ESTADUAL_FERIAS",
  ]
  return tipoPrevidenciaBaseMap[tipoPrevidencia] ? tipoPrevidenciaBaseMap[tipoPrevidencia] : ''
}

def formatarTipoPrevidenciaDecimoTerceiroContribuicao(tipoPrevidencia) {
  def tipoPrevidenciaDecimoTerceiroMap = [
    "FUNDO_PREVIDENCIA"         : "FUNDPREV13SAL",
    "FUNDO_FINANCEIRO"          : "FUNDFIN13SAL",
    "FUNDO_ASSISTENCIA"         : "FUNDASS13SAL",
    "ESTADUAL"                  : "PREVESTDECSAL",
  ]
  return tipoPrevidenciaDecimoTerceiroMap[tipoPrevidencia] ? tipoPrevidenciaDecimoTerceiroMap[tipoPrevidencia] : ''
}

def formatarTipoPrevidenciaDecimoTerceiroBase(tipoPrevidencia) {
  def tipoPrevidenciaDecimoTerceiroMap = [
    "FUNDO_PREVIDENCIA"         : "FUNDO_PREVIDENCIA_13_SALARIO",
    "FUNDO_FINANCEIRO"          : "FUNDO_FINANCEIRO_13_SALARIO",
    "FUNDO_ASSISTENCIA"         : "FUNDO_ASSISTENCIA_13_SALARIO",
    "ESTADUAL"                  : "PREV_ESTADUAL_13_SALARIO",
  ]
  return tipoPrevidenciaDecimoTerceiroMap[tipoPrevidencia] ? tipoPrevidenciaDecimoTerceiroMap[tipoPrevidencia] : ''
}

def obterPercentuaisPrevidencia(tipoPrevidenciaAtual, listaPrevidencias, mapaPlanosPrevidencia, mapaPrevidenciaParaOriginal, tabelaEncargosVigente) {
  def percentuais = [fundo: 0.00, taxa: 0.00, aporte: 0.00]
  
  if (!listaPrevidencias) {
    return obterPercentuaisDoEstabelecimento(tipoPrevidenciaAtual, tabelaEncargosVigente, percentuais)
  }
  
  def tipoOriginal = mapaPrevidenciaParaOriginal[tipoPrevidenciaAtual]
  def previdenciaEncontrada = listaPrevidencias.find { it?.tipo?.toString() == tipoOriginal }
  
  if (!previdenciaEncontrada?.plano?.id) {
    return obterPercentuaisDoEstabelecimento(tipoPrevidenciaAtual, tabelaEncargosVigente, percentuais)
  }
  
  def planoEspecifico = mapaPlanosPrevidencia[previdenciaEncontrada.plano.id]
  if (planoEspecifico && (planoEspecifico.fundo != null || planoEspecifico.taxa != null || planoEspecifico.aporte != null)) {
    return [fundo: planoEspecifico.fundo ?: 0.00, taxa: planoEspecifico.taxa ?: 0.00, aporte: planoEspecifico.aporte ?: 0.00]
  }
  
  return obterPercentuaisDoEstabelecimento(tipoPrevidenciaAtual, tabelaEncargosVigente, percentuais)
}

def obterPercentuaisDoEstabelecimento(tipoPrevidenciaAtual, tabelaEncargosVigente, percentuais) {
  tabelaEncargosVigente.encargosFundoPrevidencias.each { previdencia ->
    if (previdencia.tipoPrevidencia == tipoPrevidenciaAtual) {
      percentuais.fundo = previdencia.fundoContribuicaoEntidade
      percentuais.taxa = previdencia.taxaAdministrativaContribuicaoEntidade
      percentuais.aporte = previdencia.indiceAporteContribuicaoEntidade
    }
  }
  return percentuais
}

def obterClassificacoesBase(tipoPrevidencia, tiposProcessamento) {
  def classificacoes = []
  if (!tipoPrevidencia) return classificacoes
  
  if (tiposProcessamento.contains("MENSAL") || tiposProcessamento.contains("RESCISAO") || tiposProcessamento.contains("FERIAS")) {
    classificacoes.add(tipoPrevidencia == "ESTADUAL" ? "PREV_ESTADUAL" : tipoPrevidencia)
    classificacoes.add(formatarBaseFerias(tipoPrevidencia))
    if (tiposProcessamento.contains("RESCISAO")) {
      classificacoes.add(formatarTipoPrevidenciaDecimoTerceiroBase(tipoPrevidencia))
    }
  }
  if (tiposProcessamento.contains("DECIMO_TERCEIRO_SALARIO")) {
    classificacoes.add(formatarTipoPrevidenciaDecimoTerceiroBase(tipoPrevidencia))
  }
  return classificacoes
}

def calcularValoresPrevidencia(baseTotal, eventoTotal, percentuais, operacao) {
  def base = operacao == 'ARREDONDA' ? Numeros.arredonda(baseTotal, 2) : Numeros.trunca(baseTotal, 2)
  def evento = operacao == 'ARREDONDA' ? Numeros.arredonda(eventoTotal, 2) : Numeros.trunca(eventoTotal, 2)
  
  def funcao = operacao == 'ARREDONDA' ? { v -> Numeros.arredonda(v, 2) } : { v -> Numeros.trunca(v, 2) }
  
  return [
    base: base,
    evento: evento,
    fundo: funcao(base * (percentuais.fundo / 100)),
    taxa: funcao(base * (percentuais.taxa / 100)),
    aporte: funcao(base * (percentuais.aporte / 100))
  ]
}

def construirClassificacoesPrevidencia(tiposPrevidencia, tiposProcessamento) {
  def base = []
  def contribuicao = []
  
  if (!tiposPrevidencia) return [base: base, contribuicao: contribuicao]
  
  if (tiposProcessamento.contains("MENSAL") || tiposProcessamento.contains("RESCISAO") || tiposProcessamento.contains("FERIAS")) {
    contribuicao = tiposPrevidencia.collect { formatarTipoPrevidenciaContribuicao(it) }
    base = tiposPrevidencia.collect { it == "ESTADUAL" ? "PREV_ESTADUAL" : it }
    base += tiposPrevidencia.collect { formatarBaseFerias(it) }
    
    if (tiposProcessamento.contains("RESCISAO")) {
      contribuicao += tiposPrevidencia.collect { formatarTipoPrevidenciaDecimoTerceiroContribuicao(it) }
      base += tiposPrevidencia.collect { formatarTipoPrevidenciaDecimoTerceiroBase(it) }
    }
  }
  
  if (tiposProcessamento.contains("DECIMO_TERCEIRO_SALARIO")) {
    def basesDecimo = tiposPrevidencia.collect { formatarTipoPrevidenciaDecimoTerceiroBase(it) }
    def eventosDecimo = tiposPrevidencia.collect { formatarTipoPrevidenciaDecimoTerceiroContribuicao(it) }
    base += basesDecimo
    contribuicao += eventosDecimo
  }
  
  return [base: base.flatten().unique(), contribuicao: contribuicao.flatten().unique()]
}

def obterTabelaEncargosVigente(fonte, competencia) {
  
  def camposManutencaoEstabelecimento = "encargosRgps(tabelaContribuicaoSegurado(valorInicial, aliquota)), encargosFundoPrevidencias(maximo, tabelaContribuicaoSegurado(valorInicial, aliquota), tipoPrevidencia, fundoContribuicaoEntidade, taxaAdministrativaContribuicaoEntidade, indiceAporteContribuicaoEntidade), tetoSalarial, inicioVigencia"
  def criterio = Criterio.onde('inicioVigencia').menorOuIgualQue(competencia.formatar('yyyy-MM'))
  def tabelaEncargos = fonte.busca(
    campos: camposManutencaoEstabelecimento, 
    criterio: criterio, 
    ordenacao: "inicioVigencia desc", 
    primeiro: true
  )
  
  if (!tabelaEncargos) {
    suspender "Não há tabela de encargos vigente nesta competência, desta maneira não é possível realizar os cálculos"
  }
  
  return tabelaEncargos
}

def calcularTetoRpps(tabelaEncargos) {
  def teto = 0.00
  tabelaEncargos.encargosFundoPrevidencias.maximo.each { valorInicial ->
    teto = valorInicial > teto ? valorInicial : teto
  }
  return teto
}

def construirMapaPlanosPrevidencia(fonte, competenciaHistorico) {
  def mapa = [:]
  def dadosPlanosPrevidencia = fonte.buscaHistoricoPlanoPrevidencia(
    campos: "id, percentualFundo, percentualTaxaAdministrativa, percentualIndiceAporte",
    parametros: ["inicioVigencia": competenciaHistorico]
  )
  
  dadosPlanosPrevidencia.each { plano ->
    def idPlano = plano?.id
    if (idPlano != null) {
      mapa[idPlano] = [
        fundo: plano.percentualFundo ?: null,
        taxa: plano.percentualTaxaAdministrativa ?: null,
        aporte: plano.percentualIndiceAporte ?: null
      ]
    }
  }
  
  return mapa
}