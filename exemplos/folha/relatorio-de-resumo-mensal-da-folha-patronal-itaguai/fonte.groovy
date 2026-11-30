UtilParam = importar('utilitario_parametro')
histMatricula = importar('dados_historico_matricula')

esquema = [
  competenciaInicial         : Esquema.caracter,
  competenciaFinal           : Esquema.caracter,
  tipoProcessamento          : Esquema.caracter,
  subTipoProcessamento       : Esquema.caracter,

  vinculo                    : Esquema.caracter,
  secretaria                 : Esquema.caracter,
  secretariaSubnivel         : Esquema.caracter,
  chaveQuebra                : Esquema.caracter,

  totalBruto                 : Esquema.numero,
  totalDesconto              : Esquema.numero,
  totalLiquido               : Esquema.numero,
  totalProventos             : Esquema.numero,
  totalDescontos             : Esquema.numero,
  quantidadeFuncionario      : Esquema.numero,
  quantidadeFuncionarioGeral : Esquema.numero,

  qtdSeguradosPrevidencia    : Esquema.numero,
  valorBasePrevidencia       : Esquema.numero,
  valorEventoPrevidencia     : Esquema.numero,
  valorPatronalPrevidencia   : Esquema.numero,
  valorTaxaAdministracao     : Esquema.numero,
  valorTotalPatronalTaxa     : Esquema.numero,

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
  ]))
]

// Parâmetros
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

// Matrículas
matriculaSelecao = []
parametros.matriculaSelecao.selecionados.each { item ->
  matriculaSelecao << item.valor
}
if (parametros.matriculaSelecao.selecionados.size() == 0) {
  matriculaSelecao = nulo
}

// Processamentos
processamentosSelecao = []
parametros.processamentos.selecionados.each { item ->
  processamentosSelecao << item.valor
}

// Subprocessamentos
subProcessamentosSelecao = []
parametros.subTipoProcessamento.selecionados.each { item ->
  subProcessamentosSelecao << item.valor
}

// Eventos
eventosSelecao = []
parametros.eventos.selecionados.each { item ->
  eventosSelecao << item.valor
}
if (parametros.eventos.selecionados.size() == 0) {
  eventosSelecao = nulo
}

// Vínculo empregatício
vinculosSelecao = []
parametros.vinculoEmpregaticio.selecionados.each { item ->
  vinculosSelecao << item.valor
}
if (parametros.vinculoEmpregaticio.selecionados.size() == 0) {
  vinculosSelecao = nulo
}

// Líquido
liquidoInicial = parametros.liquidoInicial.valor > 0 ? parametros.liquidoInicial.valor : -9999999.99
liquidoFinal = parametros.liquidoFinal.valor > 0 ? parametros.liquidoFinal.valor : 9999999.99

// Seleção avançada
selecoesSelecao = []
parametros.selecaoAvancada.selecionados.each { item ->
  selecoesSelecao << item.valor
}
if (parametros.selecaoAvancada.selecionados.size() == 0) {
  selecoesSelecao = nulo
}

ordem = "id asc"

// Variáveis de agrupamento
quantidadeFuncionarioQuebra = [:]
agrupaQuebra = [:]
agrupaProvDesc = [:]
contadorProvDesc = [:]
MapOrganogramaCache = [:]
mapPrevidenciaSubnivel = [:]

// Fontes
fonte = Dados.dinamico.v2.novo(esquema)
fonteRemuneracoes = Dados.folha.v2.remuneracoes
fonteOrganogramas = Dados.pessoal.v2.organogramas

// Critério da folha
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
  criterioFolha.e('dataPagamento').menorOuIgualQue(pDataPagamentoFinal, [delimitador: ''])
}

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

tipoProcessamento = processamentosSelecao.toString().substituir("[", " ").substituir("]", " ")
subTipoProcessamento = subProcessamentosSelecao.toString().substituir("[", " ").substituir("]", " ")

param = [selecaoAvancada: criterioSelecaoAvancada]

if (pHistorico == "SIM" && selecoesSelecao) {
  param << [vigenciaHistoricaSelecao: competenciaLocalDate]
}

def camposRemuneracoes = "tipoProcessamento, subTipoProcessamento, totalBruto, totalDesconto, valorLiquido, id, competencia, matricula(pessoa(nome), codigoMatricula(numero, contrato), id, inicioVigencia, origem(id), organograma(numero, descricao, id), funcionario(vinculoEmpregaticio(id, descricao))), eventos(replicado, classificacaoEvento, codigoEvento, descricaoEvento, tipo, valorReferencia, valorCalculado)"

imprimir "criterios: $criterioFolha"

if (param && param.size() > 0) {
  dadosFolha = fonteRemuneracoes.buscaComEventos(
    campos: camposRemuneracoes,
    parametros: param,
    ordenacao: ordem,
    criterio: criterioFolha
  ).collect { it }
} else {
  dadosFolha = fonteRemuneracoes.buscaComEventos(
    campos: camposRemuneracoes,
    ordenacao: ordem,
    criterio: criterioFolha
  ).collect { it }
}

// Histórico
listIdsMatriculas = dadosFolha.matricula.id.unique()

if (pHistorico == "SIM" && listIdsMatriculas) {
  camposHistorico = "id, inicioVigencia, origem(id), organograma(numero, descricao, id), funcionario(vinculoEmpregaticio(id, descricao))"
  mapMatriculasHistoricas = histMatricula.getMapHistoricos(listIdsMatriculas, competenciaLocalDate, camposHistorico)
}

// Processamento
for (folhas in dadosFolha) {

  def dadosMatricula
  
  if (pHistorico == "SIM" && mapMatriculasHistoricas) {
    dadosMatricula = mapMatriculasHistoricas[folhas.matricula.id] ?: folhas.matricula
  } else {
    dadosMatricula = folhas.matricula
  }

  if (folhas.eventos.isEmpty()) {
    continue
  }

  def vinculoId = dadosMatricula?.funcionario?.vinculoEmpregaticio?.id
  def vinculo = dadosMatricula?.funcionario?.vinculoEmpregaticio?.descricao ?: "Sem vínculo"
  
  if (vinculosSelecao && !(vinculoId?.toString() in vinculosSelecao*.toString())) {
    continue
  }

  def dadosOrganogramaCache = buscaOrganogramaPrincipal(dadosMatricula?.organograma?.numero)

  def secretaria = dadosOrganogramaCache && dadosOrganogramaCache != "-" 
    ? dadosOrganogramaCache.numero + " - " + dadosOrganogramaCache.descricao
    : "-"

  def secretariaOrdem = dadosOrganogramaCache && dadosOrganogramaCache != "-"
    ? dadosOrganogramaCache.ordem
    : 999999999

  def secretariaSubnivel = dadosMatricula?.organograma?.numero
    ? dadosMatricula.organograma.numero + " - " + dadosMatricula.organograma.descricao
    : "Sem subnível"

  def chaveSecretaria = vinculo + "||" + secretaria
  def chaveQuebra = vinculo + "||" + secretaria + "||" + secretariaSubnivel

  // Previdência por SecretariaSubnivel / chaveQuebra
  def valorEventoPrevidencia = folhas.eventos.findAll { evento ->
    evento.classificacaoEvento in ['FUNDPREV13SAL', 'FUNDPREV']
  }.sum { evento ->
    evento.valorCalculado ?: 0.0
  } ?: 0.0

  def valorBasePrevidencia = 0.0

  if (valorEventoPrevidencia > 0) {
    fonteRemuneracoes.buscaComposicoesBasesFolha(
      campos: "valor,codigoEvento",
      criterio: "base.classificacao in ('FUNDO_PREVIDENCIA_13_SALARIO', 'FUNDO_PREVIDENCIA_FERIAS', 'FUNDO_PREVIDENCIA')",
      parametros: [idFolha: folhas.id]
    ).each { basePrev ->
      valorBasePrevidencia += basePrev.valor ?: 0.0
    }
  }

  if (!mapPrevidenciaSubnivel[chaveQuebra]) {
    mapPrevidenciaSubnivel[chaveQuebra] = [
      matriculas              : [],
      valorBasePrevidencia    : 0.0,
      valorEventoPrevidencia  : 0.0
    ]
  }

  if (valorEventoPrevidencia > 0) {
    mapPrevidenciaSubnivel[chaveQuebra].matriculas << dadosMatricula?.id
    mapPrevidenciaSubnivel[chaveQuebra].valorBasePrevidencia += valorBasePrevidencia
    mapPrevidenciaSubnivel[chaveQuebra].valorEventoPrevidencia += valorEventoPrevidencia
  }

  if (!agrupaQuebra[chaveQuebra]) {
    agrupaQuebra[chaveQuebra] = [
      chaveQuebra             : chaveQuebra,
      chaveSecretaria         : chaveSecretaria,
      vinculo                 : vinculo,
      secretaria              : secretaria,
      secretariaOrdem         : secretariaOrdem,
      secretariaSubnivel      : secretariaSubnivel,
      secretariaSubnivelOrdem : dadosMatricula?.organograma?.numero ?: ""
    ]
  }

  if (!quantidadeFuncionarioQuebra[chaveQuebra]) {
    quantidadeFuncionarioQuebra[chaveQuebra] = []
  }

  quantidadeFuncionarioQuebra[chaveQuebra] << dadosMatricula?.id

  folhas.eventos.sort { it.codigoEvento }.each { evento ->

    if (exibeEventoFerias == "NAO" && evento.replicado) {
      return
    }

    if (eventosSelecao && !(evento.codigoEvento.toInteger() in eventosSelecao*.toInteger())) {
      return
    }

    if (pInformativo == 'NAO' && evento.tipo in ["INFORMATIVO_MENOS", "INFORMATIVO_MAIS"]) {
      return
    }

    def chaveEvento = chaveQuebra +
      "||" + evento.codigoEvento.toString() +
      "||" + evento.descricaoEvento.toString() +
      "||" + evento.tipo.toString()

    if (agrupaProvDesc[chaveEvento]) {
      def objetoExistente = agrupaProvDesc[chaveEvento]
      objetoExistente.eventoValorReferencia += evento.valorReferencia
      objetoExistente.eventoValorCalculado += evento.valorCalculado

      inserirMapContador(chaveEvento, [matriculaId: folhas.matricula.id])
    } else {
      def objeto = [
        chaveQuebra           : chaveQuebra,
        vinculo               : vinculo,
        secretaria            : secretaria,
        secretariaOrdem       : secretariaOrdem,
        secretariaSubnivel    : secretariaSubnivel,
        eventoCodigo          : evento.codigoEvento,
        eventoDescricao       : evento.descricaoEvento,
        eventoTipo            : evento.tipo,
        eventoValorReferencia : evento.valorReferencia,
        eventoValorCalculado  : evento.valorCalculado
      ]

      agrupaProvDesc[chaveEvento] = objeto
      inserirMapContador(chaveEvento, [matriculaId: folhas.matricula.id])
    }
  }
}

// Total geral de funcionários distintos
def listIdGeral = []
quantidadeFuncionarioQuebra.each { key, value ->
  listIdGeral.addAll(value)
}
contadorTotalFuncionario = listIdGeral.unique().size()

// Inserção das linhas ordenadas
agrupaQuebra.sort { a, b ->
  normalizarOrdenacao(a.value.vinculo) <=> normalizarOrdenacao(b.value.vinculo) ?:
  normalizarCodigoOrganograma(a.value.secretariaOrdem) <=> normalizarCodigoOrganograma(b.value.secretariaOrdem) ?:
  normalizarCodigoOrganograma(a.value.secretariaSubnivelOrdem) <=> normalizarCodigoOrganograma(b.value.secretariaSubnivelOrdem) ?:
  normalizarOrdenacao(a.value.secretariaSubnivel) <=> normalizarOrdenacao(b.value.secretariaSubnivel)
}.each { chaveQuebra, quebra ->

  def eventosProventos = []
  def eventosDescontos = []
  def totalProventos = 0.0
  def totalDescontos = 0.0

  agrupaProvDesc.each { chaveEvento, valor ->

    if (valor.chaveQuebra == quebra.chaveQuebra) {

      def qtdFunc = getReturnQtdFunc(chaveEvento)

      def eventoFormatado = [
        eventoCodigo          : valor.eventoCodigo,
        eventoDescricao       : valor.eventoDescricao,
        eventoTipo            : valor.eventoTipo,
        eventoValorReferencia : valor.eventoValorReferencia,
        eventoValorCalculado  : valor.eventoValorCalculado,
        quantidadeFuncionario : qtdFunc
      ]

      if (valor.eventoTipo == 'VENCIMENTO' || valor.eventoTipo == 'INFORMATIVO_MAIS') {
        eventosProventos << eventoFormatado

        if (valor.eventoTipo == 'VENCIMENTO') {
          totalProventos += valor.eventoValorCalculado
        }
      }

      if (valor.eventoTipo == 'DESCONTO' || valor.eventoTipo == 'INFORMATIVO_MENOS') {
        eventosDescontos << eventoFormatado

        if (valor.eventoTipo == 'DESCONTO') {
          totalDescontos += valor.eventoValorCalculado
        }
      }
    }
  }

  def quantidadeFuncionario = quantidadeFuncionarioQuebra[quebra.chaveQuebra]?.unique()?.size() ?: 0

  def dadosPrevSubnivel = mapPrevidenciaSubnivel[quebra.chaveQuebra]

  def qtdSeguradosPrevidencia = dadosPrevSubnivel?.matriculas?.unique()?.size() ?: 0
  def totalBasePrevidencia = dadosPrevSubnivel?.valorBasePrevidencia ?: 0.0
  def totalEventoPrevidencia = dadosPrevSubnivel?.valorEventoPrevidencia ?: 0.0

  def valorPatronalPrevidencia = Numeros.arredonda(totalBasePrevidencia * 0.22, 2)
  def valorTaxaAdministracao = Numeros.arredonda(totalBasePrevidencia * 0.02, 2)
  def valorTotalPatronalTaxa = Numeros.arredonda(valorPatronalPrevidencia + valorTaxaAdministracao, 2)

  eventosProventos = ordenacaoLista(eventosProventos, ordenarEvento)
  eventosDescontos = ordenacaoLista(eventosDescontos, ordenarEvento)

  fonte.inserirLinha(
    competenciaInicial         : competenciaInicial.formatar("MM/yyyy"),
    competenciaFinal           : competenciaFinal.formatar("MM/yyyy"),
    tipoProcessamento          : tipoProcessamento.capitaliza,
    subTipoProcessamento       : subTipoProcessamento.capitaliza,

    vinculo                    : quebra.vinculo,
    secretaria                 : quebra.secretaria,
    secretariaSubnivel         : quebra.secretariaSubnivel,
    chaveQuebra                : quebra.chaveQuebra,

    totalBruto                 : totalProventos,
    totalDesconto              : totalDescontos,
    totalLiquido               : totalProventos - totalDescontos,
    quantidadeFuncionarioGeral : contadorTotalFuncionario,
    quantidadeFuncionario      : quantidadeFuncionario,

    qtdSeguradosPrevidencia    : qtdSeguradosPrevidencia,
    valorBasePrevidencia       : totalBasePrevidencia,
    valorEventoPrevidencia     : totalEventoPrevidencia,
    valorPatronalPrevidencia   : valorPatronalPrevidencia,
    valorTaxaAdministracao     : valorTaxaAdministracao,
    valorTotalPatronalTaxa     : valorTotalPatronalTaxa,

    eventosDescontos           : eventosDescontos,
    eventosProventos           : eventosProventos,
    totalProventos             : totalProventos,
    totalDescontos             : totalDescontos
  )
}

// Funções
def buscaOrganogramaPrincipal(value) {
  if (value == null) return "-"

  if (MapOrganogramaCache[value]) {
    return MapOrganogramaCache[value]
  }

  def unidade_orga = "-"

  fonteOrganogramas = Dados.pessoal.v2.organogramas
  filtroOrganogramas = "numero = '" + value + "'"

  dadosOrganogramas = fonteOrganogramas.busca(
    criterio: filtroOrganogramas,
    campos: "responsavel(nome, idPessoa), nivel, descricao, id, configuracao(id, niveis(id, descricao, nivel, quantidadeDigitos)), numero"
  )

  orgaDigitosNivel1 = 0
  orgaDigitosNivel2 = 0

  percorrer(dadosOrganogramas) { itemOrganogramas ->

    fonteConfiguracoesOrganogramas = Dados.pessoal.v2.configuracoesOrganogramas
    filtroConfiguracoesOrganogramas = "id = $itemOrganogramas.configuracao.id"

    dadosConfiguracoesOrganogramas = fonteConfiguracoesOrganogramas.busca(
      criterio: filtroConfiguracoesOrganogramas,
      campos: "id, descricao, niveis(descricao, nivel, quantidadeDigitos)"
    )

    percorrer(dadosConfiguracoesOrganogramas) { itemConfiguracoesOrganogramas ->
      niveis = itemConfiguracoesOrganogramas.niveis

      percorrer(niveis) { n ->
        se(n.nivel == 1) {
          orgaDigitosNivel1 = n.quantidadeDigitos
        }

        se(n.nivel == 2) {
          orgaDigitosNivel2 = n.quantidadeDigitos
        }
      }
    }
  }

  organogramaPrincipal = value.esquerda(orgaDigitosNivel1)
  organogramaPrincipal = organogramaPrincipal + '' + '0'.repetir(orgaDigitosNivel2)

  fonteOrganogramas = Dados.pessoal.v2.organogramas
  filtroOrganogramas = "numero = '" + organogramaPrincipal + "'"

  unidade_orga = (fonteOrganogramas.busca(
    criterio: filtroOrganogramas,
    campos: "camposAdicionais.padrao(seq), numero, descricao"
  ).collect {
    [
      descricao: it.descricao,
      numero   : it.numero,
      ordem    : it.camposAdicionais.padrao.seq
    ]
  }[0]) ?: "-"

  MapOrganogramaCache[value] = unidade_orga

  return unidade_orga
}

def ordenacaoLista(lista, ordenarEvento) {
  def listaAux = []

  if (lista) {
    def sortedStream

    if (ordenarEvento == 'descricao') {
      sortedStream = lista.stream().sorted { x, y ->
        (x.eventoDescricao ?: "") <=> (y.eventoDescricao ?: "")
      }
    } else {
      sortedStream = lista.stream().sorted { x, y ->
        (x.eventoCodigo ?: 0) <=> (y.eventoCodigo ?: 0)
      }
    }

    sortedStream.forEach { listaOrdenado ->
      listaAux << listaOrdenado
    }
  }

  return listaAux
}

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

def getReturnQtdFunc(chave) {
  def lista = contadorProvDesc[chave.toString()]
  return lista?.size() ?: 0
}

def normalizarOrdenacao(valor) {
  return (valor ?: "").toString().trim().toUpperCase()
}

def normalizarCodigoOrganograma(valor) {
  return (valor ?: "").toString().replaceAll("[^0-9]", "").padLeft(20, "0")
}

retornar fonte