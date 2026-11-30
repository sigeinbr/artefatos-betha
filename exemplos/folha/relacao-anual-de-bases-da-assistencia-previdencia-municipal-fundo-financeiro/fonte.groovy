// -------------------------------- Componentes --------------------------------
utilitarioParametro = importar('utilitario_parametro')

// ------------------------ Esquema da Fonte de Dados --------------------------
esquema = [
  exercicio: Esquema.caracter,
  competencia: Esquema.caracter,
  processamento: Esquema.caracter,
  pessoaNome: Esquema.caracter,
  matriculaNumero: Esquema.caracter,
  cpfPessoa: Esquema.caracter,
  pisPessoa: Esquema.caracter,
  cargo: Esquema.caracter,
  dataNascimento: Esquema.data,
  remuneracao: Esquema.numero,
  valorBasePrevidencia: Esquema.numero,
  valorEventoPrevidencia: Esquema.numero,
  valorDescontadoFundoPrevidencia: Esquema.numero,
  valorTaxaFundoPrevidencia: Esquema.numero,
  valorAporteFundoPrevidencia: Esquema.numero,
  valorDeducaoFundoPrevidencia: Esquema.numero,
  percentualDescontadoFundoPrevidencia: Esquema.numero,
  percentualTaxaFundoPrevidencia: Esquema.numero,
  percentualAporteFundoPrevidencia: Esquema.numero
]

// Parâmetros
exercicio = validarAnoExercicio(parametros.anoExercicio.valor)

competencia = Datas.data(exercicio, 12, 31)
competenciaHistorico = competencia.formatar("yyyy-MM-dd") + "T00:00:00.000"
competenciaInicial = Datas.data(exercicio, 1, 1)
competenciaFinal = Datas.data(exercicio, 12, 31)

tiposProcessamento = parametros.tipoProcessamento.selecionados.collect { tipoProcessamento -> return tipoProcessamento.toString() }
descricaoProcessamentos = tiposProcessamento.collect { processamento -> formatarTipoProcessamento(processamento) }.join(', ')

subTiposProcessamento = parametros.subTipoProcessamento.selecionados.collect { subTipoProcessamento -> return subTipoProcessamento.toString() }
descricaoProcessamentos = descricaoProcessamentos.concat(" - ").concat(subTiposProcessamento.collect { processamento -> formatarSubTipoProcessamento(processamento) }.join(', '))

tipoPrevidenciaSelecionadas = parametros.tipoPrevidencia.selecionados.collect { tipoPrevidencia -> tipoPrevidencia.toString() }
filtroTipoPrevidencia = parametros.tipoPrevidencia.selecionados.collect { tipoPrevidencia ->  formatarTipoPrevidencia(tipoPrevidencia.toString()) }

matriculaSelecao = parametros.matriculaSelecao.selecionados.join(', ')

selecaoAvancada = parametros.selecaoAvancada.selecionados.join(', ')

arredonda = parametros.arredonda.selecionado.valor

ordemMatricula = parametros.ordemMatricula.selecionado.toString() ?: ""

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
mapaValoresEventosDaFolha = [:]
mapaHistoricoMatriculas = [:]
valoresPrevidenciaFolha = [:]

tabelaEncargosVigente = obterTabelaEncargosVigente(fonteManutencaoEstabelecimento, competencia)

filtroRemuneracoes =  Criterio.onde('competencia').maiorOuIgualQue(competenciaInicial.formatar('yyyy-MM'))
.e('competencia').menorOuIgualQue(competenciaFinal.formatar('yyyy-MM'))
.e('tipoProcessamento').contidoEm(tiposProcessamento)
.e('subTipoProcessamento').contidoEm(subTiposProcessamento)

if (matriculaSelecao){
  filtroRemuneracoes.e('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
}
filtroParametros = ["selecaoAvancada": "", "vigenciaHistoricaSelecao": ""]
if (selecaoAvancada) {
  filtroSelecaoAvancada = Criterio.onde('id').contidoEm(selecaoAvancada, [delimitador: ''])
  filtroParametros = ["selecaoAvancada": filtroSelecaoAvancada, "vigenciaHistoricaSelecao": competenciaHistorico]
}

listaFolhasPorMatricula = fonteRemuneracoes.busca(campos: "id, matricula(id, rendimentoMensal), codigoMatricula(numero,contrato), competencia", criterio: filtroRemuneracoes, parametros: filtroParametros).groupBy { folha -> folha.matricula.id }

listaIdFolhas = listaFolhasPorMatricula.values().id.flatten().unique()
listaMatriculasId = listaFolhasPorMatricula.values().matricula.id.flatten().unique()

def competenciasDasFolhas = listaFolhasPorMatricula.values().flatten().collect { it.competencia.toString() }.unique()
def mapaPlanosPrevidenciaPorMes = [:]
competenciasDasFolhas.each { compMes ->
  def limitesMes = utilitarioParametro.retornaInicioFimMes(compMes)
  def competenciaMesHistorico = limitesMes.fim.formatar("yyyy-MM-dd") + "T00:00:00.000"
  mapaPlanosPrevidenciaPorMes[compMes] = construirMapaPlanosPrevidenciaAnual(fontePlanosPrevidencia, competenciaMesHistorico)
}

listaMatriculasId.collate(25).each { listaId ->
  camposHistoricoMatriculas = "id, inicioVigencia, pessoa(id, nome, cpf, dataNascimento, pis), tipo, codigoMatricula(numero, contrato), rendimentoMensal, funcionario(previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro, previdencias(tipo, plano(id)), camposAdicionais(padrao(aderiu_ao_bem))), conselheiroTutelar(previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro), aposentado(previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro, previdencias(tipo, plano(id))), pensionista(previdenciaEstadual, previdenciaFundoAssistencia, previdenciaFundoPrevidencia, previdenciaFundoFinanceiro, previdencias(tipo, plano(id))), grupoFuncional(descricao), organograma(configuracao(niveis(id, descricao, nivelSecretaria, nivel, quantidadeDigitos, separador), id, descricao, emUso), id, numero, nivel, descricao), funcionario.cargo.descricao,conselheiroTutelar.cargo.descricao,estagiario.cargo.descricao"
  filtroHistoricoMatriculas = "(origem.id in (${listaId.join(',')}) or id in (${listaId.join(',')})) and inicioVigencia <= \"$competenciaHistorico\""
  fonteHistoricoMatricula.buscaHistoricoMatricula(campos: camposHistoricoMatriculas, criterio: filtroHistoricoMatriculas, ordenacao: "inicioVigencia desc").each { matricula ->
    def numero = matricula.codigoMatricula.numero
    def contrato = matricula.codigoMatricula.contrato
    def contratoNormalizado = (contrato != null && contrato.toString().trim() != "") ? contrato.toString() : "0"
    def chaveContrato = "${numero}-${contratoNormalizado}"
    
    if (!mapaHistoricoMatriculas[chaveContrato]) {
      mapaHistoricoMatriculas[chaveContrato] = []
    }
    mapaHistoricoMatriculas[chaveContrato] << matricula
  }
}

def listaIdsPessoas = mapaHistoricoMatriculas.values().flatten().findAll { it != null }.collect { it.pessoa.id }.unique()
def nomesSociaisMap = obterMapaNomesSociais(listaIdsPessoas, fontePessoaFisica)

listaIdFolhas.collate(50).each { listaId ->
  def filtroEventosDaFolha = Criterio.onde('configuracao.classificacao').contidoEm(classificacoesPrevidenciaValorContribuicao, [delimitador: '"'])
  fonteRemuneracoes.buscaEventosDeFolhas(campos: "folhaId, classificacaoEvento, valorCalculado", criterio: filtroEventosDaFolha, parametros: [folhasIds: listaId.join(',')]).each { evento ->
    def tipoPrevidenciaDoEvento = mapaClassificacaoContribuicaoParaPrevidencia[evento.classificacaoEvento] ?: mapaClassificacaoContribuicaoParaPrevidencia13Sal[evento.classificacaoEvento]
    if (tipoPrevidenciaDoEvento) {
      if (!mapaValoresEventosDaFolha[evento.folhaId]) {
        mapaValoresEventosDaFolha[evento.folhaId] = [:]
      }
      def valorAtual = mapaValoresEventosDaFolha[evento.folhaId][tipoPrevidenciaDoEvento] ?: 0.00
      mapaValoresEventosDaFolha[evento.folhaId][tipoPrevidenciaDoEvento] = valorAtual + evento.valorCalculado
    }
  }
}

listaFolhasPorMatricula.each { matriculaId, folhasMatricula ->
  numeroMatricula = folhasMatricula.codigoMatricula.numero.find() ?: nulo
  contrato = folhasMatricula.codigoMatricula?.contrato?.find()
  contratoMatricula = contrato ? " / ${contrato}" : ""
  
  def contratoNormalizado = (contrato != null && contrato.toString().trim() != "") ? contrato.toString() : "0"
  def chaveContrato = "${numeroMatricula}-${contratoNormalizado}"
  
  def historicosMatricula = mapaHistoricoMatriculas[chaveContrato] ?: []
  
  if (historicosMatricula) {
    folhasMatricula.each { folha ->
      def historicoVigenteNoMes = obterHistoricoVigenteNaCompetencia(historicosMatricula, folha.competencia.toString())
      
      if (historicoVigenteNoMes) {
        def nomeSocialMes = nomesSociaisMap[historicoVigenteNoMes.pessoa.id] ?: ""
        def nomePessoaMes = historicoVigenteNoMes.pessoa.nome ?: "Não Informado"
        def pisPessoaMes = historicoVigenteNoMes.pessoa.pis ?: "Não Informado"
        def cpfPessoaMes = formataCpfCnpj(historicoVigenteNoMes.pessoa.cpf ?: "Não Informado")
        def dataNascimentoMes = historicoVigenteNoMes.pessoa.dataNascimento
        def cargoMes = historicoVigenteNoMes?.funcionario?.cargo?.descricao ?: historicoVigenteNoMes?.conselheiroTutelar?.cargo?.descricao ?: historicoVigenteNoMes?.estagiario?.cargo?.descricao ?: 'Não informado'
        
        def vinculo = historicoVigenteNoMes.funcionario ?: historicoVigenteNoMes.conselheiroTutelar ?: historicoVigenteNoMes.aposentado ?: historicoVigenteNoMes.pensionista
        def listaPrevidencias = historicoVigenteNoMes.funcionario?.previdencias ?: historicoVigenteNoMes.aposentado?.previdencias ?: historicoVigenteNoMes.pensionista?.previdencias
        
        def tiposPrevidenciaDaMatricula = []
        if (vinculo) {
          if (vinculo.previdenciaEstadual)         { tiposPrevidenciaDaMatricula << "PREVIDENCIA_ESTADUAL" }
          if (vinculo.previdenciaFundoAssistencia)  { tiposPrevidenciaDaMatricula << "ASSISTENCIA_MUNICIPAL" }
          if (vinculo.previdenciaFundoPrevidencia)  { tiposPrevidenciaDaMatricula << "PREVIDENCIA_PROPRIA" }
          if (vinculo.previdenciaFundoFinanceiro)   { tiposPrevidenciaDaMatricula << "FUNDO_FINANCEIRO" }
        }
        
        def tiposValidosParaProcessar = tiposPrevidenciaDaMatricula.findAll { tipo -> filtroTipoPrevidencia.contains(tipo) }
        
        tiposValidosParaProcessar.each { tipoPrevidenciaAtual ->
          def mapaPlanosDoMes = mapaPlanosPrevidenciaPorMes[folha.competencia.toString()] ?: [:]
          def percentuais = obterPercentuaisPrevidencia(tipoPrevidenciaAtual, listaPrevidencias, mapaPlanosDoMes, mapaPrevidenciaParaOriginal, tabelaEncargosVigente)
          
          def percentualDescontadoFundoPrevidencia = percentuais.fundo
          def percentualTaxaFundoPrevidencia = percentuais.taxa
          def percentualAporteFundoPrevidencia = percentuais.aporte
          
          def tipoPrevidenciaOriginal = mapaPrevidenciaParaOriginal[tipoPrevidenciaAtual]
          def classificacoesBaseParaTipoAtual = obterClassificacoesBase(tipoPrevidenciaOriginal, tiposProcessamento)
          
          def eventosDaFolha = mapaValoresEventosDaFolha[folha.id]
          def valorTotalEventoPrevidencia = eventosDaFolha ? (eventosDaFolha[tipoPrevidenciaAtual] ?: 0.00) : 0.00
          
          def filtroComposicoesBasesFolha = Criterio.onde('base.classificacao').contidoEm(classificacoesBaseParaTipoAtual, [delimitador: '"'])
          def composicoesBaseFolha = fonteRemuneracoes.buscaComposicoesBasesFolha(campos: "valor", criterio: filtroComposicoesBasesFolha, parametros: [idFolha: folha.id])
          def valorTotalBasePrevidencia = composicoesBaseFolha.sum(0.0) { it.valor }
          
          if (valorTotalBasePrevidencia > 0 || valorTotalEventoPrevidencia > 0) {
            def valoresCalculados = calcularValoresPrevidencia(valorTotalBasePrevidencia, valorTotalEventoPrevidencia, [fundo: percentualDescontadoFundoPrevidencia, taxa: percentualTaxaFundoPrevidencia, aporte: percentualAporteFundoPrevidencia], arredonda)
            def valorDeducaoFundoPrevidencia = 0.00
            
            def chave = [
              competencia: "${folha.competencia}",
              matriculaNumero: chaveContrato,
              tipoPrevidencia: tipoPrevidenciaAtual
            ]
            
            if (!valoresPrevidenciaFolha[chave]) {
              valoresPrevidenciaFolha[chave] = [
                exercicio: exercicio.toString(),
                competencia: formatarCompetencia(folha.competencia.toString()),
                competenciaSort: "${folha.competencia}",
                processamento: descricaoProcessamentos,
                pessoaNome: nomeSocialMes ?: nomePessoaMes,
                matriculaNumero: "${numeroMatricula} / ${contratoNormalizado}",
                remuneracao: historicoVigenteNoMes?.rendimentoMensal ?: 0.00,
                cargo: cargoMes,
                cpfPessoa: cpfPessoaMes,
                pisPessoa: pisPessoaMes.toString(),
                dataNascimento: dataNascimentoMes,
                valorBasePrevidencia: valoresCalculados.base,
                valorEventoPrevidencia: valoresCalculados.evento,
                valorDescontadoFundoPrevidencia: valoresCalculados.fundo,
                valorTaxaFundoPrevidencia: valoresCalculados.taxa,
                valorAporteFundoPrevidencia: valoresCalculados.aporte,
                valorDeducaoFundoPrevidencia: valorDeducaoFundoPrevidencia,
                percentualDescontadoFundoPrevidencia: percentualDescontadoFundoPrevidencia,
                percentualTaxaFundoPrevidencia: percentualTaxaFundoPrevidencia,
                percentualAporteFundoPrevidencia: percentualAporteFundoPrevidencia,
              ]
            } else {
              valoresPrevidenciaFolha[chave].valorBasePrevidencia += valoresCalculados.base
              valoresPrevidenciaFolha[chave].valorEventoPrevidencia += valoresCalculados.evento
              valoresPrevidenciaFolha[chave].valorDescontadoFundoPrevidencia += valoresCalculados.fundo
              valoresPrevidenciaFolha[chave].valorTaxaFundoPrevidencia += valoresCalculados.taxa
              valoresPrevidenciaFolha[chave].valorAporteFundoPrevidencia += valoresCalculados.aporte
            }
          }
        }
      }
    }
  }
}

// --- ORDENAÇÃO ---
def valoresPrevidencia = valoresPrevidenciaFolha.values().collect()

if (ordemMatricula) {
  if (ordemMatricula == "codigoMatricula") {
    valoresPrevidencia = valoresPrevidencia.sort { a, b ->
      safeToInteger(a.matriculaNumero) <=> safeToInteger(b.matriculaNumero) ?: a.competenciaSort <=> b.competenciaSort
    }
  } else {
    valoresPrevidencia = valoresPrevidencia.sort { a, b ->
      a.pessoaNome <=> b.pessoaNome ?: safeToInteger(a.matriculaNumero) <=> safeToInteger(b.matriculaNumero) ?: a.competenciaSort <=> b.competenciaSort
    }
  }
} else {
  valoresPrevidencia = valoresPrevidencia.sort { a, b ->
    safeToInteger(a.matriculaNumero) <=> safeToInteger(b.matriculaNumero) ?: a.competenciaSort <=> b.competenciaSort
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
  return apenasNumeros.isLong() ? apenasNumeros.toLong() : 0
}

def validarAnoExercicio(valor) {
  def ano = valor?.toString()?.trim()?.isInteger() ? valor.toString().trim().toInteger() : null
  if (ano == null || ano < 1900 || ano > 2100) {
    suspender "Ano de exercício inválido: '${valor}'. Informe um ano entre 1900 e 2100."
  }
  return ano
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

def obterHistoricoVigenteNaCompetencia(historicos, competencia) {
  // historicos ordenados desc por inicioVigencia — retorna o primeiro cuja vigência <= competencia
  return historicos.find { h -> h.inicioVigencia.format("yyyy-MM") <= competencia }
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

def calcularTetoRpps(tabelaEncargos) {
  def teto = 0.00
  tabelaEncargos.encargosFundoPrevidencias.maximo.each { valorInicial ->
    teto = valorInicial > teto ? valorInicial : teto
  }
  return teto
}

def formataCpfCnpj(pCpfCnpj) {
  if (pCpfCnpj != "Não informado") {
    if (pCpfCnpj.length() == 11) {
      return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}"
    } else if (pCpfCnpj.length() == 14) {
      return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}"
    }
  }
  return "Não informado"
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

def formatarBaseFerias(tipoPrevidencia) {
  def tipoPrevidenciaBaseMap = [
    "FUNDO_PREVIDENCIA"         : "FUNDO_PREVIDENCIA_FERIAS",
    "FUNDO_FINANCEIRO"          : "FUNDO_FINANCEIRO_FERIAS",
    "FUNDO_ASSISTENCIA"         : "FUNDO_ASSISTENCIA_FERIAS",
    "ESTADUAL"                  : "PREV_ESTADUAL_FERIAS",
  ]
  return tipoPrevidenciaBaseMap[tipoPrevidencia] ? tipoPrevidenciaBaseMap[tipoPrevidencia] : ''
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

def formatarCompetencia(competencia) {
  def ano = competencia.split('-')[0]
  def mes = competencia.split('-')[1]
  def competenciaMap = [
    "01": "Janeiro", "02": "Fevereiro", "03": "Março", "04": "Abril",
    "05": "Maio", "06": "Junho", "07": "Julho", "08": "Agosto",
    "09": "Setembro", "10": "Outubro", "11": "Novembro", "12": "Dezembro"
  ]
  return competenciaMap[mes] ? competenciaMap[mes] + "/" + ano : ''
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

def construirMapaPlanosPrevidenciaAnual(fonte, competenciaHistorico) {
  def mapa = [:]
  def dadosPlanosPrevidencia = fonte.buscaHistoricoPlanoPrevidencia(
    campos: "id, tipo, ambitoRegime, planoSegregacao, percentualFundo, percentualTaxaAdministrativa, percentualIndiceAporte",
    parametros: ["inicioVigencia": competenciaHistorico]
  )
  
  dadosPlanosPrevidencia.each { plano ->
    def idPlano = plano?.id
    if (idPlano != null) {
      mapa[idPlano] = [
        tipo: plano?.tipo,
        ambitoRegime: plano?.ambitoRegime,
        planoSegregacao: plano?.planoSegregacao,
        fundo: plano.percentualFundo ?: null,
        taxa: plano.percentualTaxaAdministrativa ?: null,
        aporte: plano.percentualIndiceAporte ?: null
      ]
    }
  }
  
  return mapa
}