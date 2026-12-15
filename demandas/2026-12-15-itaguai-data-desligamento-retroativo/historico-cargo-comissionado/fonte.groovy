// Data de desligamento retroativa do eSocial (ticket 67984).
// Fica no calculo da rescisao (buscaCalculoRescisao), que nao traz matricula nem folha:
// 1) calculos do mesmo motivo, com data retroativa valida e mesma data de rescisao da matricula;
// 2) para cada candidato, a folha de rescisao da matricula e achada pelo filtro calculoId das remuneracoes.
// cacheCalculosRescisao evita repetir a busca dos calculos para o mesmo motivo.
cacheCalculosRescisao = [:]
buscarDataRetroativa = { mat ->
  def resultado = ""
  def idMotivo = mat.rescisao?.motivoRescisao?.id
  if (idMotivo && mat.id && mat.rescisao?.data) {
    def dataRescisaoMatricula = mat.rescisao.data.format("yyyy-MM-dd")
    if (!cacheCalculosRescisao.containsKey(idMotivo)) {
      cacheCalculosRescisao[idMotivo] = (Dados.folha.v2.calculoFolha.buscaCalculoRescisao(campos: "id, dataRescisao, dataDesligamentoRetroativo", criterio: "motivoRescisao.id = " + idMotivo) ?: []).findAll { c ->
        c.dataDesligamentoRetroativo && c.dataDesligamentoRetroativo.format("yyyy").toInteger() > 1900 && c.dataRescisao
      }.collect { c -> [id: c.id, dataRescisao: c.dataRescisao.format("yyyy-MM-dd"), retroativa: c.dataDesligamentoRetroativo.format("dd/MM/yyyy")] }
    }
    def candidatos = cacheCalculosRescisao[idMotivo].findAll { c -> c.dataRescisao == dataRescisaoMatricula }
    candidatos.each { c ->
      if (resultado == "") {
        def folhas = Dados.folha.v2.remuneracoes.busca(campos: "id", criterio: "calculoId = " + c.id + " and matricula.id = " + mat.id + " and tipoProcessamento = 'RESCISAO'") ?: []
        if (folhas.size() > 0) {
          resultado = c.retroativa
        }
      }
    }
  }
  return resultado
}

esquema = [
  matricula         : Esquema.caracter,
  nome              : Esquema.caracter,
  dthistorico       : Esquema.caracter,
  vinculo           : Esquema.caracter,
  cargoeEfetivo     : Esquema.caracter,
  cargoComissionado : Esquema.caracter,
  dtAdmissao        : Esquema.caracter,
  dtRescisao        : Esquema.caracter,
  dtRescisaoRetroativa: Esquema.caracter,
  organograma       : Esquema.caracter,
  organogramaNumero : Esquema.caracter,
  lotacaoFisica     : Esquema.caracter
]

// --------------------------------------------------
// FONTES
// --------------------------------------------------

fonte = Dados.dinamico.v2.novo(esquema)
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula

// IMPORTANTE: mantenha a declaração da fonte de
// matrículas conforme o nome utilizado no seu ambiente.
fonteMatriculas = Dados.pessoal.v2.matriculas;

// --------------------------------------------------
// PARÂMETROS
// --------------------------------------------------

dataInicial = parametros.dataHistorico.valor.formatar("yyyy-MM-dd").toString()
dataFinal = parametros.dataHistoricoFinal.valor.formatar("yyyy-MM-dd").toString()

dtMinima = parametros.dataHistorico.valor.formatar("yyyy-MM-dd")

dataInicialConsulta = dataInicial + "T00:00:00.000"
dataFinalInicio = dataFinal + "T00:00:00.000"

organogramaSelecao = parametros.organogramaSelecao.selecionados
CC = parametros.CC.selecionados
situacaoSelecao = parametros.situacaoSelecao.selecionados

ordem = parametros.ordem.selecionado
agrupador = parametros.agrupador.selecionado

imprimir "Data inicial: " + dataInicial
imprimir "Data final: " + dataFinal

filtroMatriculas = "rescisao.data >= $dtMinima or rescisao.data is null"

// Filtro opcional de matricula (parametro matriculaSelecao, valor = id da matricula).
// Quando informado, a consulta ao historico traz so essas matriculas (bem mais rapido).
idsMatriculaFiltro = []
if (parametros.matriculaSelecao?.selecionados) {
  parametros.matriculaSelecao.selecionados.each { idsMatriculaFiltro << it.valor }
}
if (idsMatriculaFiltro.size() > 0) {
  numerosFiltro = []
  dadosFiltro = fonteMatriculas.busca(
    criterio: "id in (" + idsMatriculaFiltro.join(",") + ")",
    campos: "id, codigoMatricula(numero)"
  )
  percorrer(dadosFiltro) { itemFiltro ->
    numerosFiltro << itemFiltro.codigoMatricula.numero
  }
  filtroMatriculas = "(" + filtroMatriculas + ") and codigoMatricula.numero in (" + numerosFiltro.collect { "'" + it + "'" }.join(",") + ")"
  imprimir "Filtro de matricula: " + filtroMatriculas
}

// --------------------------------------------------
// ORDENAÇÃO
// --------------------------------------------------

if (ordem == 'nome') {
  ordem = 'pessoa.nome asc'
} else {
  ordem = 'numeroMatricula asc'
}

// --------------------------------------------------
// CAMPOS DA CONSULTA
// --------------------------------------------------

camposHistorico = "codigoMatricula(numero), pessoa(nome, cpf), funcionario(vinculoEmpregaticio(descricao, id), cargo(descricao), cargoComissionado(descricao)), dataInicioContrato, situacao, rescisao(data, motivoRescisao(id)), organograma(descricao, numero), inicioVigencia"

// --------------------------------------------------
// 1. CONSULTA ÚNICA DE HISTÓRICOS
// --------------------------------------------------

imprimir "Iniciando consulta de históricos..."

dadosHistoricos = fonteHistoricoMatricula.buscaHistoricoMatricula(
  criterio: filtroMatriculas,
  campos: camposHistorico,
  ordenacao: "numeroMatricula asc, inicioVigencia asc"
)

imprimir "Consulta realizada. Iniciando processamento..."

// --------------------------------------------------
// 2. AGRUPA HISTÓRICOS POR MATRÍCULA
// --------------------------------------------------

historicosPorMatricula = dadosHistoricos.groupBy {
  it.codigoMatricula.numero
}

imprimir "Total de matrículas encontradas: " + historicosPorMatricula.size()

// --------------------------------------------------
// 3. IDENTIFICA HISTÓRICOS DO PERÍODO
// --------------------------------------------------

todosHistoricos = []

historicosPorMatricula.each { matricula, historicos ->

  historicoInicial = null
  historicoFinal = null
  historicosPeriodo = []

  historicos.each { historico ->

    dataVigencia = historico.inicioVigencia.format("yyyy-MM-dd")

    if (dataVigencia <= dataInicial) {

      historicoInicial = historico

    } else if (dataVigencia < dataFinal) {

      historicosPeriodo.add(historico)

    } else if (historicoFinal == null) {

      historicoFinal = historico

    }
  }

  if (historicoInicial != null) {
    todosHistoricos.add(historicoInicial)
  }

  historicosPeriodo.each {
    todosHistoricos.add(it)
  }

  if (historicoFinal != null) {
    todosHistoricos.add(historicoFinal)
  }
}

imprimir "Total de históricos selecionados: " + todosHistoricos.size()

// --------------------------------------------------
// 4. PREPARA FILTROS
// --------------------------------------------------

organogramasFiltro = organogramaSelecao.collect {
  it.valor
}

situacoesFiltro = situacaoSelecao.collect {
  it.valor
}

cargosComissionadosFiltro = CC.collect {
  it.descricao
}

// --------------------------------------------------
// 5. APLICA FILTROS
// --------------------------------------------------

todosHistoricos = todosHistoricos.findAll { historico ->

  vinculoId = historico.funcionario.vinculoEmpregaticio.id

  organogramaDescricao = historico.organograma?.descricao ?: ""
  situacao = historico.situacao ?: ""
  cargoComissionado = historico.funcionario?.cargoComissionado?.descricao ?: ""

  if (vinculoId == 39915) {
    if (cargoComissionado == "") {
      cargoComissionado = historico.funcionario.cargo.descricao ?: ""
    }
  }

  organogramaOk = organogramasFiltro.size() == 0 ||
    organogramasFiltro.contains(organogramaDescricao)

  situacaoOk = situacoesFiltro.size() == 0 ||
    situacoesFiltro.contains(situacao)

  ccOk = cargosComissionadosFiltro.size() == 0 ||
    cargosComissionadosFiltro.contains(cargoComissionado)

  return organogramaOk && situacaoOk && ccOk
}

imprimir "Total após filtros: " + todosHistoricos.size()

// --------------------------------------------------
// 6. ORDENAÇÃO FINAL
// --------------------------------------------------

todosHistoricos = todosHistoricos.sort { a, b ->

  resultado = ordem.contains("nome") ?
    (a.pessoa?.nome ?: "") <=> (b.pessoa?.nome ?: "") :
    a.codigoMatricula.numero <=> b.codigoMatricula.numero

  resultado != 0 ?
    resultado :
    b.inicioVigencia <=> a.inicioVigencia
}

// --------------------------------------------------
// 7. IDENTIFICA MATRÍCULAS ÚNICAS
// --------------------------------------------------

imprimir "Identificando matrículas únicas..."

numerosMatriculas = todosHistoricos.collect {
  it.codigoMatricula.numero
}.unique()

imprimir "Matrículas únicas: " + numerosMatriculas.size()

// --------------------------------------------------
// 8. BUSCA IDs DAS MATRÍCULAS
// --------------------------------------------------

idsPorMatricula = [:]

if (numerosMatriculas.size() > 0) {

  criterioBuscaMatriculas = "codigoMatricula.numero in (${numerosMatriculas.collect { "'" + it + "'" }.join(',')})"
  imprimir "criterioBuscaMatriculas = " + criterioBuscaMatriculas
  dadosMatriculas = fonteMatriculas.busca(
    criterio: criterioBuscaMatriculas,
    campos: "id, codigoMatricula(numero)"
  )

  percorrer(dadosMatriculas) { itemMatriculas ->

    idsPorMatricula[itemMatriculas.codigoMatricula.numero] = itemMatriculas.id

  }
}

imprimir "IDs de matrículas encontrados: " + idsPorMatricula.size()

// --------------------------------------------------
// 9. BUSCA LOTAÇÕES FÍSICAS
// --------------------------------------------------

lotacoesPorMatricula = [:]

imprimir "Iniciando consulta das lotações físicas..."

idsPorMatricula.each { numero, idMatricula ->

  dadosLotacao = fonteMatriculas.buscaMatriculaLotacaoFisica(
    criterio: "principal is true",
    campos: "lotacaoFisica(descricao)",
    parametros: ["matriculaId": idMatricula]
  )

  lotacaoDescricao = ""

  percorrer(dadosLotacao) { itemLotacao ->

    lotacaoDescricao = itemLotacao.lotacaoFisica?.descricao ?: ""

  }

  lotacoesPorMatricula[numero] = lotacaoDescricao

}

imprimir "Lotações físicas encontradas: " + lotacoesPorMatricula.size()

// --------------------------------------------------
// 10. INSERE NA FONTE DINÂMICA
// --------------------------------------------------

imprimir "Iniciando inserção dos históricos..."
cacheRetroativa = [:]

todosHistoricos.each { historico ->

  matricula = historico.codigoMatricula.numero

  nome = historico.pessoa?.nome ?: ""

  vinculo = historico.funcionario?.vinculoEmpregaticio?.descricao ?: ""

  cargoeEfetivo = historico.funcionario?.cargo?.descricao ?: ""

  cargoComissionado = historico.funcionario?.cargoComissionado?.descricao ?: ""

  dthistorico = historico.inicioVigencia.format("dd/MM/yyyy")

  dtAdmissao = historico.dataInicioContrato ?
    historico.dataInicioContrato.format("dd/MM/yyyy") : ""

  dtRescisao = historico.rescisao?.data ?
    historico.rescisao.data.format("dd/MM/yyyy") : ""

  if (dtRescisao == "01/01/1800") {
    dtRescisao = ""
  }

  // Data de desligamento retroativa (eSocial): uma busca por matricula e rescisao.
  dtRescisaoRetroativa = ""
  if (dtRescisao != "") {
    chaveRetroativa = matricula + "|" + dtRescisao
    if (!cacheRetroativa.containsKey(chaveRetroativa)) {
      cacheRetroativa[chaveRetroativa] = buscarDataRetroativa([id: idsPorMatricula[matricula], rescisao: historico.rescisao])
    }
    dtRescisaoRetroativa = cacheRetroativa[chaveRetroativa]
  }

  organograma = historico.organograma?.descricao ?: ""

  organogramaNumero = historico.organograma?.numero ?: ""

  // Recupera a lotação física do mapa.
  // Não realiza nova consulta ao banco.

  lotacaoFisica = lotacoesPorMatricula[matricula] ?: ""

  fonte.inserirLinha(
    matricula: matricula,
    nome: nome,
    vinculo: vinculo,
    cargoeEfetivo: cargoeEfetivo,
    dthistorico: dthistorico,
    cargoComissionado: cargoComissionado,
    dtAdmissao: dtAdmissao,
    dtRescisao: dtRescisao,
    dtRescisaoRetroativa: dtRescisaoRetroativa,
    organograma: organograma,
    organogramaNumero: organogramaNumero,
    lotacaoFisica: lotacaoFisica
  )

}

imprimir "Total de históricos inseridos: " + todosHistoricos.size()

retornar fonte
// 2026-12-15
