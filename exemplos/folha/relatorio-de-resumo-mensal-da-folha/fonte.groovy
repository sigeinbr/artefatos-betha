UtilParam = importar('utilitario_parametro')
histMatricula = importar('dados_historico_matricula')

//Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  competenciaInicial         : Esquema.caracter,
  competenciaFinal           : Esquema.caracter,
  tipoProcessamento          : Esquema.caracter,
  subTipoProcessamento       : Esquema.caracter,
  totalBruto                 : Esquema.numero,
  totalDesconto              : Esquema.numero,
  totalLiquido               : Esquema.numero,
  totalProventos             : Esquema.numero,
  totalDescontos             : Esquema.numero,
  quantidadeFuncionario      : Esquema.numero,
  quantidadeFuncionarioGeral : Esquema.numero,
  eventosProventos           : Esquema.lista(Esquema.objeto([
    eventoCodigo            : Esquema.inteiro,
    eventoDescricao         : Esquema.caracter,
    eventoTipo              : Esquema.caracter,
    eventoValorReferencia   : Esquema.numero,
    eventoValorCalculado    : Esquema.numero,
    quantidadeFuncionario   : Esquema.numero
  ])),
  eventosDescontos           : Esquema.lista(Esquema.objeto([
    eventoCodigo            : Esquema.inteiro,
    eventoDescricao         : Esquema.caracter,
    eventoTipo              : Esquema.caracter,
    eventoValorReferencia   : Esquema.numero,
    eventoValorCalculado    : Esquema.numero,
    quantidadeFuncionario   : Esquema.numero
  ])),
  tituloQuebra               : Esquema.caracter,
  descricaoQuebra            : Esquema.caracter
]

//Parâmetros
pHistorico = parametros.pHistorico.selecionado?.valor

competenciaInicialAux = parametros.competenciaInicial.valor
competenciaInicial = UtilParam.retornaInicioFimMes(competenciaInicialAux).inicio
competenciaFinalAux = parametros.competenciaFinal.valor
competenciaFinal = UtilParam.retornaInicioFimMes(competenciaFinalAux).fim
competenciaLocalDate = competenciaFinal.formatar("yyyy-MM-dd") + 'T00:00:00.000'

pDataPagamentoInicial = parametros.pDataPagamentoInicial.valor?.format('yyyy-MM-dd')
pDataPagamentoFinal = parametros.pDataPagamentoFinal.valor?.format('yyyy-MM-dd')

exibeEventoFerias = parametros.exibeEventoFerias.selecionado?.valor
pInformativo = parametros.pInformativo.selecionado?.valor
ordenarEvento = "${parametros.ordem.selecionado}"

matriculaSelecao = []
parametros.matriculaSelecao.selecionados.each() { item ->
  matriculaSelecao << item.valor
}
if (parametros.matriculaSelecao.selecionados.size() == 0) {
  matriculaSelecao = nulo
}

processamentosSelecao = []
parametros.processamentos.selecionados.each() { item ->
  processamentosSelecao << item.valor
}

subProcessamentosSelecao = []
parametros.subTipoProcessamento.selecionados.each() { item ->
  subProcessamentosSelecao << item.valor
}

eventosSelecao = []
parametros.eventos.selecionados.each() { item ->
  eventosSelecao << item.valor
}
if (parametros.eventos.selecionados.size() == 0) {
  eventosSelecao = nulo
}

liquidoInicial = parametros.liquidoInicial.valor > 0 ? parametros.liquidoInicial.valor : -9999999.99
liquidoFinal = parametros.liquidoFinal.valor > 0 ? parametros.liquidoFinal.valor : 9999999.99

selecoesSelecao = []
parametros.selecaoAvancada.selecionados.each() { item ->
  selecoesSelecao << item.valor
}
if (parametros.selecaoAvancada.selecionados.size() == 0) {
  selecoesSelecao = nulo
}

// Ordenações e Quebras
quebra = parametros.quebra.selecionado?.valor
ordemQuebra = parametros.ordemQuebra.selecionado?.valor
ordem = "id asc"
if (quebra == 'grupoFuncional') {
  ordem = "matricula.grupoFuncional.descricao, id asc"// + ordenacaoParametro
} else if (quebra == 'organogramaNivel3') {
  ordem = "matricula.organograma.descricao, id asc"// + ordenacaoParametro
  if (ordemQuebra == 'codigo') {
    ordem = "matricula.organograma.numero, id asc"// + ordenacaoParametro
  }
} else if (quebra == 'secretaria') {
  ordem = "matricula.organograma.descricao, id asc"
  if (ordemQuebra == 'codigo') {
    ordem = "matricula.organograma.numero, id asc"// + ordenacaoParametro
  }
}

if (quebra == 'classificacaoEvento') {
  ordem = "id asc" // a classificação está dentro de eventos; ordenação por folha é suficiente
}


quantidadeFuncionarioGeral = 0
quantidadeFuncionarioQuebra = [:]
agrupaQuebra = [:]
agrupaProvDesc = [:]
listaNumeroContratoMatricula = []
contadorProvDesc = [:]
dadosHistorico = []

// Fontes de Dados
fonte = Dados.dinamico.v2.novo(esquema)
fonteRemuneracoes = Dados.folha.v2.remuneracoes
fonteMatricula = Dados.pessoal.v2.matriculas
fonteOrganogramas = Dados.pessoal.v2.organogramas
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula

criterioFolha = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('tipoProcessamento').contidoEm(processamentosSelecao)
.e('subTipoProcessamento').contidoEm(subProcessamentosSelecao)
.e('valorLiquido').maiorOuIgualQue(liquidoInicial)
.e('valorLiquido').menorOuIgualQue(liquidoFinal)
.e('competencia').maiorOuIgualQue(competenciaInicial.formatar("yyyy-MM"))
.e('competencia').menorOuIgualQue(competenciaFinal.formatar("yyyy-MM"))
if (pDataPagamentoInicial) {
  criterioFolha.e('dataPagamento').maiorOuIgualQue(pDataPagamentoInicial, [delimitador: ''])
}

if (pDataPagamentoFinal) {
  criterioFolha.e('dataPagamento').menorOuIgualQue(pDataPagamentoFinal,  [delimitador: ''])
}

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

tipoProcessamento = processamentosSelecao.toString().substituir("["," ").substituir("]"," ")
subTipoProcessamento = subProcessamentosSelecao.toString().substituir("["," ").substituir("]"," ")

param = [selecaoAvancada: criterioSelecaoAvancada]

if(pHistorico == "SIM" && selecoesSelecao){
  param << [vigenciaHistoricaSelecao: competenciaLocalDate]
}

// Busca principal de dados da folha com eventos
def camposRemuneracoes = "tipoProcessamento, subTipoProcessamento, totalBruto, totalDesconto, valorLiquido, id, competencia, matricula(pessoa(nome), codigoMatricula(numero, contrato), id, inicioVigencia, origem(id), grupoFuncional(descricao), organograma(numero, descricao, id), funcionario(cargo(descricao), vinculoEmpregaticio(descricao))), eventos(replicado, classificacaoEvento, codigoEvento, descricaoEvento, tipo, valorReferencia, valorCalculado)"
dadosFolha = fonteRemuneracoes.buscaComEventos(campos: camposRemuneracoes, parametros: param, ordenacao: ordem, criterio: criterioFolha).collect { it }

// Busca dados históricos
listIdsMatriculas = dadosFolha.matricula.id.unique()
if (pHistorico == "SIM" && quebra && quebra != 'classificacaoEvento') {
  camposHistorico = "id, inicioVigencia, origem(id), grupoFuncional(descricao), organograma(numero, descricao, id), funcionario(cargo(descricao), vinculoEmpregaticio(descricao))"
  mapMatriculasHistoricas = histMatricula.getMapHistoricos(listIdsMatriculas, competenciaLocalDate, camposHistorico)
}

for (folhas in dadosFolha) {
  def quebraCampo = ""
  def descricaoQuebra = ""

  def dadosMatricula
  if(pHistorico == "SIM" && quebra && quebra != 'classificacaoEvento' && mapMatriculasHistoricas){
    dadosMatricula = mapMatriculasHistoricas[folhas.matricula.id] ?: folhas.matricula
  } else {
    dadosMatricula = folhas.matricula
  }

  def quebraCampoBase = ""
  def descricaoQuebraBase = ""

  if (quebra == 'grupoFuncional') {
    quebraCampo = dadosMatricula?.grupoFuncional?.descricao ?: ""
    descricaoQuebra = "Grupo funcional"
  } else if (quebra == 'organogramaNivel3') {
    quebraCampo = dadosMatricula?.organograma?.numero ? (dadosMatricula.organograma.numero + " - " + dadosMatricula.organograma.descricao) : ""
    descricaoQuebra = "Estrutura organizacional"
  } else if (quebra == 'vinculoEmpregaticio') {
    quebraCampo = dadosMatricula?.funcionario?.vinculoEmpregaticio?.descricao ?: ""
    descricaoQuebra = "Vinculo Empregatício"
  } else if (quebra == 'lotacaoFisica') {
    def lotacaoEncontrada = ""
    fonteMatricula.buscaMatriculaLotacaoFisica(criterio: "principal = true", parametros:["matriculaId":dadosMatricula.id]).each{ itemLotacao ->
      lotacaoEncontrada = itemLotacao.lotacaoFisica.numero + " - " + itemLotacao.lotacaoFisica.descricao
    }
    quebraCampo = lotacaoEncontrada ?: ""
    descricaoQuebra = "Lotação Física Principal"
  } else if (quebra == 'cargo') {
    quebraCampo = dadosMatricula?.funcionario?.cargo?.descricao ?: ""
    descricaoQuebra = "Cargo"
  } else if (quebra == 'secretaria') {
    quebraCampo = getDescricaoOrganograma(dadosMatricula?.organograma?.id, true) ?: ""
    descricaoQuebra = "Secretaria"
    if (!quebraCampo || quebraCampo.startsWith("Não foi possível")) { continue }
  } else if (quebra != 'classificacaoEvento') {
    quebraCampo = ""
    descricaoQuebra = ""
  }

  quebraCampoBase = quebraCampo
  descricaoQuebraBase = descricaoQuebra

  if (folhas.eventos.isEmpty()) { continue }

  folhas.eventos.sort { it.codigoEvento }.each { evento ->

    if (exibeEventoFerias == "NAO" && evento.replicado) { return }
    if (eventosSelecao && !(evento.codigoEvento.toInteger() in eventosSelecao*.toInteger())) { return }
    if (pInformativo == 'NAO' && evento.tipo in ["INFORMATIVO_MENOS", "INFORMATIVO_MAIS"]) { return }

    def quebraCampoAtual
    def descricaoQuebraAtual
    if (quebra == 'classificacaoEvento') {
      quebraCampoAtual = (evento.classificacaoEvento ?: 'Sem classificação')
      descricaoQuebraAtual = "Classificação do Evento"
    } else {
      quebraCampoAtual = quebraCampoBase
      descricaoQuebraAtual = descricaoQuebraBase
    }

    if (!agrupaQuebra[quebraCampoAtual]) {
      agrupaQuebra[quebraCampoAtual] = [
        tituloQuebra   : quebraCampoAtual,
        descricaoQuebra: descricaoQuebraAtual
      ]
    }
    if (!quantidadeFuncionarioQuebra[quebraCampoAtual]) {
      quantidadeFuncionarioQuebra[quebraCampoAtual] = []
    }
    quantidadeFuncionarioQuebra[quebraCampoAtual] << (dadosMatricula?.id)

    def chave = quebraCampoAtual + evento.codigoEvento.toString() + evento.descricaoEvento.toString() + evento.tipo.toString()

    if (agrupaProvDesc[chave]) {
      def objetoExistente = agrupaProvDesc[chave]
      objetoExistente.eventoValorReferencia += evento.valorReferencia
      objetoExistente.eventoValorCalculado  += evento.valorCalculado
      inserirMapContador(chave, [matriculaId : folhas.matricula.id]) 
    } else {
      def objeto = [
        tituloQuebra         : quebraCampoAtual,
        descricaoQuebra      : descricaoQuebraAtual,
        eventoCodigo         : evento.codigoEvento,
        eventoDescricao      : evento.descricaoEvento,
        eventoTipo           : evento.tipo,
        eventoValorReferencia: evento.valorReferencia,
        eventoValorCalculado : evento.valorCalculado
      ]
      agrupaProvDesc[chave] = objeto
      inserirMapContador(chave, [matriculaId : folhas.matricula.id])
    }
  } // Fim do loop de eventos
} // Fim do loop de folhas

// Cálculo do total geral de funcionários distintos
def contadorTotalFuncionario = 0
def listIdGeral = []
quantidadeFuncionarioQuebra.each { key, value -> listIdGeral.addAll(value) }
contadorTotalFuncionario = listIdGeral.unique().size()


agrupaQuebra.each { chaveQuebra, quebra ->
  def eventosProventos = []
  def eventosDescontos = []
  def totalProventos = 0.0
  def totalDescontos = 0.0

  agrupaProvDesc.each { chave, valor ->
    if (valor.tituloQuebra == quebra.tituloQuebra) {
      def qtdFunc = getReturnQtdFunc(chave) 
      def eventoFormatado = [
        eventoCodigo         : valor.eventoCodigo,
        eventoDescricao      : valor.eventoDescricao,
        eventoTipo           : valor.eventoTipo,
        eventoValorReferencia: valor.eventoValorReferencia,
        eventoValorCalculado : valor.eventoValorCalculado,
        quantidadeFuncionario: qtdFunc
      ]
      if (((valor.eventoTipo == 'VENCIMENTO') || (valor.eventoTipo == 'INFORMATIVO_MAIS'))) {
        eventosProventos << eventoFormatado
        if (valor.eventoTipo == 'VENCIMENTO') { totalProventos += valor.eventoValorCalculado }
      }
      if (((valor.eventoTipo == 'DESCONTO') || (valor.eventoTipo == 'INFORMATIVO_MENOS'))) {
        eventosDescontos << eventoFormatado
        if (valor.eventoTipo == 'DESCONTO') { totalDescontos += valor.eventoValorCalculado }
      }
    }
  }
  def quantidadeFuncionario = quantidadeFuncionarioQuebra[quebra.tituloQuebra]?.unique()?.size() ?: 0

  eventosProventos = ordenacaoLista(eventosProventos, ordenarEvento)
  eventosDescontos = ordenacaoLista(eventosDescontos, ordenarEvento)

  fonte.inserirLinha(
    competenciaInicial: competenciaInicial.formatar("MM/yyyy"),
    competenciaFinal: competenciaFinal.formatar("MM/yyyy"),
    tipoProcessamento: tipoProcessamento.capitaliza,
    subTipoProcessamento: subTipoProcessamento.capitaliza,
    totalBruto: totalProventos,
    totalDesconto: totalDescontos,
    totalLiquido: totalProventos - totalDescontos,
    quantidadeFuncionarioGeral: contadorTotalFuncionario,
    quantidadeFuncionario: quantidadeFuncionario,
    eventosDescontos: eventosDescontos,
    eventosProventos: eventosProventos,
    totalProventos: totalProventos,
    totalDescontos: totalDescontos,
    tituloQuebra: quebra.tituloQuebra,
    descricaoQuebra: quebra.descricaoQuebra
  )
}

//Funções 
def ordenacaoLista(lista, ordenarEvento) {
  def listaAux = []
  if (lista) {
    def sortedStream
    if(ordenarEvento == 'descricao'){
      sortedStream = lista.stream().sorted({ x, y -> (x.eventoDescricao ?: "") <=> (y.eventoDescricao ?: "") })
    } else {
      sortedStream = lista.stream().sorted({ x, y -> (x.eventoCodigo ?: 0) <=> (y.eventoCodigo ?: 0) })
    }
    sortedStream.forEach({ listaOrdenado -> listaAux << listaOrdenado })
  }
  return listaAux
}

def contadorMatricula(lista) {
  return lista?.unique()?.size() ?: 0 // Conta IDs únicos
}

// Armazena IDs únicos para cada chave [Quebra+Evento]
def inserirMapContador(chave, objeto) {
  def id = chave.toString()
  def matriculaId = objeto.matriculaId
  if (!contadorProvDesc[id]) {
    contadorProvDesc[id] = []
  }
  if (!(matriculaId in contadorProvDesc[id])) {
     contadorProvDesc[id].add(matriculaId)
  }
}

// Retorna a contagem de funcionários únicos PARA UM EVENTO específico dentro de uma quebra
def getReturnQtdFunc(chave) {
  def lista = contadorProvDesc[chave.toString()]
  return lista?.size() ?: 0 
}

def getDescricaoOrganograma(long id, boolean nivelSecretaria = true, int nivelRetorno = 0) {
  def camposOrgangorama = "nivel, configuracao(niveis(nivelSecretaria, nivel, quantidadeDigitos, separador, descricao, id), id, descricao, emUso), numero, id, descricao, sigla"
  Object organograma = fonteOrganogramas.busca(campos: camposOrgangorama, criterio: "id = $id").find()
  int nivel = organograma?.nivel != null ? organograma.nivel : 1
  int nivelBusca = nivelRetorno
  
  try {
    List niveisConfiguracao = organograma.configuracao.niveis
    if (nivelSecretaria) nivelBusca = niveisConfiguracao.find { no -> no.nivelSecretaria }.nivel
    int tamanhoOrganograma = organograma.numero.toString().length()
    int quantidadeDigitos = niveisConfiguracao.findAll { it.nivel <= nivelBusca }.sort {
      it.nivel
    }.sum(0, { o -> o.quantidadeDigitos })
    
    String mascara = niveisConfiguracao.findAll().sort {
      it.nivel
    }.collect { o -> "(\\w{${o.quantidadeDigitos}})" }.toString().replaceAll(/\[|\]|\,|\s*/, '')
    
    String numeroOrganogramaBusca = organograma.numero.take(quantidadeDigitos).toString().padRight(tamanhoOrganograma, '0')
    Object organogramaBusca = fonteOrganogramas.busca(campos: camposOrgangorama, criterio: "numero = '$numeroOrganogramaBusca'").find { o -> o.configuracao.id.equals(organograma.configuracao.id) }
    
    String formatado = ''
    organogramaBusca.numero.toString().replaceAll(mascara) { matcher ->
      matcher.eachWithIndex { entry, int i ->
        i > 0 ? formatado = formatado + (entry + getSeparador(niveisConfiguracao.find {
          it.nivel == 1
        }.separador, i == niveisConfiguracao.size())) : ''
      }
    }
    return formatado + " - " + organogramaBusca.descricao
  } catch (e) {
    return "Não foi possível formatar o organograma. Erro : $e"
  }
}


def getSeparador(sep, ultimoNivel = false) {
  if (ultimoNivel || !sep) return '';
  switch (sep) {
    case 'PONTO': return '.'; break;
    case 'HIFEN': return '-'; break;
    case 'BARRA': return '/'; break;
    default: return '';
  }
}


def converterYearmonthParaLocalDate(competencia) {
  def mesAno = competencia.toString().split('-')
  return Datas.data(mesAno[0].toInteger(), mesAno[1].toInteger(), 1)
}

def ultimoDiaCompetenciaFormatoAnoMesDiaFormatado(data) {
  return ((Datas.data(data.ano, data.mes, 1) + 1.meses) - 1.dias).formatar("yyyy-MM-dd")
}

//Retorno dos dados
retornar fonte