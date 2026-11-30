UtilParam = importar('utilitario_parametro')

//Montagem do Esquema da Fonte Dinâmica de Dados
esquema = [
  competenciaInicial        : Esquema.caracter,
  competenciaFinal          : Esquema.caracter,
  tipoProcessamento         : Esquema.caracter,
  subTipoProcessamento      : Esquema.caracter,
  totalBruto                : Esquema.numero,
  totalDesconto             : Esquema.numero,
  totalLiquido              : Esquema.numero,
  totalProventos            : Esquema.numero,
  totalDescontos            : Esquema.numero,
  quantidadeFuncionario     : Esquema.numero,
  quantidadeFuncionarioGeral: Esquema.numero,
  eventosProventos          : Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero,
    quantidadeFuncionario: Esquema.numero
  ])),
  eventosDescontos          : Esquema.lista(Esquema.objeto([
    eventoCodigo         : Esquema.inteiro,
    eventoDescricao      : Esquema.caracter,
    eventoTipo           : Esquema.caracter,
    eventoValorReferencia: Esquema.numero,
    eventoValorCalculado : Esquema.numero,
    quantidadeFuncionario: Esquema.numero
  ])),
  tituloQuebra              : Esquema.caracter
]

// Parâmetro competencia inicial e final
competenciaInicialAux = parametros.competenciaInicial.valor
competenciaInicial = UtilParam.retornaInicioFimMes(competenciaInicialAux).inicio
competenciaFinalAux = parametros.competenciaFinal.valor
competenciaFinal = UtilParam.retornaInicioFimMes(competenciaFinalAux).inicio

// Parâmetros data pagamento
dataPagamento = parametros.dataPagamento.valor
exibeEventoFerias = parametros.exibeEventoFerias.selecionado

//Parâmetro de matricula
matriculaSelecao = []
parametros.matriculaSelecao.selecionados.each() { item ->
  matriculaSelecao << item.valor
}
if (parametros.matriculaSelecao.selecionados.size() == 0) {
  matriculaSelecao = nulo
}

// Parâmetro de Processamentos
processamentosSelecao = []
parametros.processamentos.selecionados.each() { item ->
  processamentosSelecao << item.valor
}

// Parâmetro de Sub Tipo de Processamentos
subProcessamentosSelecao = []
parametros.subTipoProcessamento.selecionados.each() { item ->
  subProcessamentosSelecao << item.valor
}

// Parâmetro de Eventos
eventosSelecao = []
parametros.eventos.selecionados.each() { item ->
  eventosSelecao << item.valor
}
if (parametros.eventos.selecionados.size() == 0) {
  eventosSelecao = nulo
}

// Parâmetros de Líquidos
liquidoInicial = parametros.liquidoInicial.valor > 0 ? parametros.liquidoInicial.valor : 0.00
liquidoFinal = parametros.liquidoFinal.valor > 0 ? parametros.liquidoFinal.valor : 999999.99

// Parâmetro Seleção Avançada
selecoesSelecao = []
parametros.selecaoAvancada.selecionados.each() { item ->
  selecoesSelecao << item.valor
}
if (parametros.selecaoAvancada.selecionados.size() == 0) {
  selecoesSelecao = nulo
}

// Ordenações e Quebras
quebra = "${parametros.quebra.selecionado}"
ordem = "id asc"
if (quebra == 'grupoFuncional') {
  ordem = "matricula.grupoFuncional.descricao, id asc"// + ordenacaoParametro
} else if (quebra == 'organogramaNivel3') {
  ordem = "matricula.organograma.descricao, id asc"// + ordenacaoParametro
} else if (quebra == 'secretaria') {
  ordem = "matricula.organograma.descricao, id asc"
} else if (quebra == 'evento') {
  ordem = "matricula.organograma.descricao, id asc"
}


quantidadeFuncionarioGeral = 0
quantidadeFuncionarioQuebra = [:]
agrupaQuebra = [:]
agrupaProvDesc = [:]
listaNumeroContratoMatricula = []
contadorProvDesc = [:]

// Fontes de Dados
fonte = Dados.dinamico.v2.novo(esquema)
dadosFolha = Dados.folha.v2.remuneracoes
fonteOrganogramas = Dados.pessoal.v2.organogramas
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula

criterioFolha = Criterio.onde('matricula.id').contidoEm(matriculaSelecao, [delimitador: ''])
.e('tipoProcessamento').contidoEm(processamentosSelecao)
.e('subTipoProcessamento').contidoEm(subProcessamentosSelecao)
.e('valorLiquido').maiorOuIgualQue(liquidoInicial)
.e('valorLiquido').menorOuIgualQue(liquidoFinal)
.e('dataPagamento').igual(dataPagamento, [formatacao: 'yyyy-MM-dd'])
.e('competencia').maiorOuIgualQue(competenciaInicial.formatar("yyyy-MM"))
.e('competencia').menorOuIgualQue(competenciaFinal.formatar("yyyy-MM"))

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

// Percorrer de Folhas
def camposRemuneracoes = "tipoProcessamento, subTipoProcessamento, totalBruto, totalDesconto, valorLiquido, id, competencia, matricula(pessoa(nome), codigoMatricula(numero, contrato), id)"
for (folhas in dadosFolha.busca(campos: camposRemuneracoes, parametros: [selecaoAvancada: criterioSelecaoAvancada], ordenacao: ordem, criterio: criterioFolha)) {
  def quebraCampo = ""
  if (quebra == 'grupoFuncional') {
    def historicoMatricula = getHistoricoMatricula(folhas)
    quebraCampo = historicoMatricula?.grupoFuncional?.descricao != null ? historicoMatricula.grupoFuncional.descricao : ""
  } else if (quebra == 'organogramaNivel3') {
    def historicoMatricula = getHistoricoMatricula(folhas)
    quebraCampo = historicoMatricula?.organograma?.descricao != null ? historicoMatricula.organograma.descricao : ""
  } else if (quebra == 'secretaria') {
    def historicoMatricula = getHistoricoMatricula(folhas)
    quebraCampo = getDescricaoOrganograma(historicoMatricula.organograma.id, true)
    //UtilParam.retornaDescricaoQuebraSecretariaGabarito(folhas.matricula.organograma)
    if (!quebraCampo) {
      continue
    }
  } else {
    quebraCampo = ""
  }
  
  tipoProcessamento = folhas.$tipoProcessamento.get("descricao")
  subTipoProcessamento = folhas.$subTipoProcessamento.get("descricao")
  totalBruto = folhas.totalBruto
  totalDesconto = folhas.totalDesconto
  totalLiquido = folhas.valorLiquido
  
  chaveMapaQuebra = [
    chave: quebraCampo
  ]
  if (agrupaQuebra[quebraCampo]) {
    agrupaQuebra[quebraCampo] << [
      tituloQuebra: quebraCampo
    ]
  } else {
    agrupaQuebra[chaveMapaQuebra] = [
      tituloQuebra: quebraCampo
    ]
  }
  
  //Parâmetro de Ordenação de Eventos
  ordenarEvento = "${parametros.ordem.selecionado}"
  if (ordenarEvento == 'codigo') {
    ordenacaoParametroEvento = "configuracao.codigo asc"
  } else if (ordenarEvento == 'nome') {
    ordenacaoParametroEvento = "configuracao.descricao asc"
  } else {
    ordenacaoParametroEvento = "configuracao.codigo asc"
  }
  
  // Percorrer de Eventos da Folha
  criterioEvento = ''
  if (eventosSelecao != null && eventosSelecao != '') {
    criterioEvento = Criterio.onde('configuracao.codigo').contidoEm(eventosSelecao, [delimitador: ''])
  }
  
  if (!quantidadeFuncionarioQuebra[quebraCampo]) {
    quantidadeFuncionarioQuebra[quebraCampo] = 0
  }
  
  def dadosEventosFolha = []
  def camposBuscaEvento = "replicado, codigoEvento, descricaoEvento, tipo, valorReferencia, valorCalculado"
  for (eventoDaFolha in dadosFolha.buscaEventosDaFolha(campos: camposBuscaEvento, parametros: [idFolha: folhas.id], criterio: criterioEvento, ordenacao: ordenacaoParametroEvento)) {
    if (exibeEventoFerias.toString() == "NAO" && eventoDaFolha.replicado) {
      continue
    }
    dadosEventosFolha << eventoDaFolha
  }
  
  if (dadosEventosFolha.isEmpty()) {
    continue
  }
  
  quantidadeFuncionarioQuebra[quebraCampo]++;
    
  dadosEventosFolha.each { evento ->
    def chave = quebraCampo + evento.codigoEvento.toString() + evento.descricaoEvento.toString() + evento.tipo.toString()
    if (agrupaProvDesc[chave]) {
      def objeto = [
        tituloQuebra         : quebraCampo,
        eventoCodigo         : evento.codigoEvento,
        eventoDescricao      : evento.descricaoEvento,
        eventoTipo           : evento.tipo,
        eventoValorReferencia: agrupaProvDesc[chave].eventoValorReferencia + evento.valorReferencia,
        eventoValorCalculado : agrupaProvDesc[chave].eventoValorCalculado + evento.valorCalculado,
        matriculaId          : folhas.matricula.id,
        competencia          : folhas.competencia
      ]
      agrupaProvDesc[chave] = objeto
      inserirMapContador(chave, objeto)
    } else {
      def objeto = [
        tituloQuebra         : quebraCampo,
        eventoCodigo         : evento.codigoEvento,
        eventoDescricao      : evento.descricaoEvento,
        eventoTipo           : evento.tipo,
        eventoValorReferencia: evento.valorReferencia,
        eventoValorCalculado : evento.valorCalculado,
        matriculaId          : folhas.matricula.id,
        competencia          : folhas.competencia
      ]
      agrupaProvDesc[chave] = objeto
      inserirMapContador(chave, objeto)
    }
  }
}

def getHistoricoMatricula(folhas) {
  def campo = "id, inicioVigencia, origem(id), grupoFuncional(descricao), organograma(descricao, id)"
  def criterioHistoricoMatricula = "id = ${folhas.matricula.id} or origem.id = ${folhas.matricula.id}"
  def converterYMtoLD = converterYearmonthParaLocalDate(folhas.competencia)
  def ultimoDiaCompetenciaFolha = ultimoDiaCompetenciaFormatoAnoMesDiaFormatado(converterYMtoLD)
  return fonteHistoricoMatricula.buscaHistoricoMatricula(campos: campo, criterio: criterioHistoricoMatricula.toString(), parametros: ["inicioVigencia": "${ultimoDiaCompetenciaFolha}T23:59:59"], primeiro: true)
}

def contadorTotalFuncionario = 0
def listId = []
contadorProvDesc.each { chave, item ->
  item.each { it ->
    if (!listId.contains(it.matriculaId)) {
      listId << it.matriculaId
      contadorTotalFuncionario++;
        }
  }
}

contadorTotalFuncionario = agrupaQuebra.each { chaveQuebra, quebra ->
  def eventosProventos = []
  def eventosDescontos = []
  def totalProventos = 0
  def totalDescontos = 0
  def quantidadeFuncionarioListaProvento = 0
  def quantidadeFuncionarioListaDesconto = 0
  agrupaProvDesc.each { chave, valor ->
    def qtdFunc = getReturnQtdFunc(chave)
    if ((valor.eventoTipo == 'VENCIMENTO') /*|| (valor.eventoTipo == 'INFORMATIVO_MAIS'))*/ && (quebra.tituloQuebra == valor.tituloQuebra)) {
      eventosProventos << [
        eventoCodigo         : valor.eventoCodigo,
        eventoDescricao      : valor.eventoDescricao,
        eventoTipo           : valor.eventoTipo,
        eventoValorReferencia: valor.eventoValorReferencia,
        eventoValorCalculado : valor.eventoValorCalculado,
        quantidadeFuncionario: qtdFunc
      ]
      quantidadeFuncionarioListaProvento = Numeros.maximo(quantidadeFuncionarioListaProvento, qtdFunc)
      if (valor.eventoTipo == 'VENCIMENTO') {
        totalProventos += valor.eventoValorCalculado
      }
    }
    
    if ((valor.eventoTipo == 'DESCONTO') /*|| (valor.eventoTipo == 'INFORMATIVO_MENOS'))*/ && (quebra.tituloQuebra == valor.tituloQuebra)) {
      eventosDescontos << [
        eventoCodigo         : valor.eventoCodigo,
        eventoDescricao      : valor.eventoDescricao,
        eventoTipo           : valor.eventoTipo,
        eventoValorReferencia: valor.eventoValorReferencia,
        eventoValorCalculado : valor.eventoValorCalculado,
        quantidadeFuncionario: qtdFunc
      ]
      quantidadeFuncionarioListaDesconto = Numeros.maximo(quantidadeFuncionarioListaDesconto, qtdFunc)
      if (valor.eventoTipo == 'DESCONTO') {
        totalDescontos += valor.eventoValorCalculado
      }
    }
  }
  def quantidadeFuncionario = quantidadeFuncionarioQuebra[quebra.tituloQuebra]
  
  // --- Ordenação de proventos ---
  eventosProventos = ordenacaoLista(eventosProventos)
  eventosDescontos = ordenacaoLista(eventosDescontos)
  registro = [
    competenciaInicial: competenciaInicial.formatar("MM/yyyy"),
    competenciaFinal: competenciaFinal.formatar("MM/yyyy"),
    tipoProcessamento: tipoProcessamento,
    subTipoProcessamento: subTipoProcessamento,
    totalBruto: totalBruto,
    totalDesconto: totalDesconto,
    totalLiquido: totalLiquido,
    quantidadeFuncionarioGeral: contadorTotalFuncionario,
    quantidadeFuncionario: quantidadeFuncionario,
    eventosDescontos: eventosDescontos,
    eventosProventos: eventosProventos,
    totalProventos: totalProventos,
    totalDescontos: totalDescontos,
    tituloQuebra: quebra.tituloQuebra
  ]
  se(quantidadeFuncionario > 0){
    fonte.inserirLinha(registro)
  }
  imprimir registro
}

def ordenacaoLista(lista) {
  lista = lista.stream()
  .sorted({ x, y -> Long.compare(x.eventoCodigo, y.eventoCodigo) })
  listaAux = []
  lista.each { listaOrdenado ->
    listaAux << listaOrdenado
  }
  return listaAux
}

def contadorMatricula(lista) {
  return lista.stream()
  .map({ it -> it.matriculaId })
  .distinct()
  .count()
}

def imprime(descricao, objeto) {
  imprimir "${descricao}:  ${JSON.escrever(objeto)}"
}

def inserirMapContador(descricao, objeto) {
  def id = descricao
  if (contadorProvDesc[(id.toString())] == null) {
    contadorProvDesc << [(id.toString()): [objeto]]
  } else {
    contadorProvDesc[(id.toString())].add(objeto)
  }
}

def getReturnQtdFunc(descricao) {
  def lista = contadorProvDesc[descricao]
  return contadorMatricula(lista)
}

//Funções
def getDescricaoOrganograma(long id, boolean nivelSecretaria = true, int nivelRetorno = 0) {
  def camposOrgangorama = "nivel, configuracao(niveis(nivelSecretaria, nivel, quantidadeDigitos, separador, descricao, id), id, descricao, emUso), numero, id, descricao, sigla"
  Object organograma = fonteOrganogramas.busca(campos: camposOrgangorama, criterio: "id = $id").find()
  int nivel = organograma.nivel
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
  if (ultimoNivel) return '';
  switch (sep) {
    case 'PONTO':
    return '.';
    break;
    case 'HIFEN':
    return '-';
    break;
    case 'BARRA':
    return '/';
    break;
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