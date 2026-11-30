esquema = [
  matricula: Esquema.numero,
  nome_serv: Esquema.caracter,
  cargo_sev: Esquema.caracter,
  dt_admissao_sev: Esquema.caracter,
  ctps_numero_sev: Esquema.caracter,
  ctps_serie_sev: Esquema.caracter,
  cargaHora_serv: Esquema.caracter,
  centro_custo: Esquema.caracter,
  unidade: Esquema.caracter,
  data_ini: Esquema.caracter,
  data_fim: Esquema.caracter,
  regime: Esquema.caracter,
  situacao: Esquema.caracter,
  local: Esquema.caracter,
  quebra: Esquema.caracter,
  competencia: Esquema.caracter,
  ponto_lista: Esquema.lista(Esquema.objeto([
    data_ponto: Esquema.caracter,
    dia_semana: Esquema.caracter,
    situacao: Esquema.caracter
  ])),
]

organogramaParam = parametros.organograma?.selecionados?.valor ?: nulo
data_ini = parametros.data_inicial.valor
data_fim = parametros.data_final.valor
localParam = parametros.local.selecionado ?: 0

dataInicial = data_ini
dataFinal = data_fim
dataBaseHistorico = dataFinal

imprimir "Intervalo filtro $dataInicial / $dataFinal"
imprimir "Data base histórico: $dataBaseHistorico"

selecoesSelecao = []
parametros.selecaoAvancada.selecionados.each() { item ->
  selecoesSelecao << item.valor
}
if (parametros.selecaoAvancada.selecionados.size() == 0) {
  selecoesSelecao = nulo
}

situacaoMap = [:]
situacaoMap["TRABALHANDO"]        = [descricao: "Trabalhando"]
situacaoMap["FALTA"]              = [descricao: "Falta"]
situacaoMap["AFASTADO"]           = [descricao: "Afastado"]
situacaoMap["CEDIDO"]             = [descricao: "Cedido"]
situacaoMap["SUSPENSO"]           = [descricao: "Suspenso"]
situacaoMap["FERIAS"]             = [descricao: "Em férias"]
situacaoMap["DEMITIDO"]           = [descricao: "Demitido"]
situacaoMap["SEM_VINCULO"]        = [descricao: "Trabalhador sem vínculo"]
situacaoMap["APOSENTADO"]         = [descricao: "Aposentado"]
situacaoMap["PENSIONISTA"]        = [descricao: "Pensionista"]
situacaoMap["CESSADO"]            = [descricao: "Cessado"]
situacaoMap["BENEFICIO_SUSPENSO"] = [descricao: "Benefício suspenso"]
situacaoMap["EM_SERVICO"]         = [descricao: "Em serviço"]
situacaoMap["INATIVO"]            = [descricao: "Inativo"]

fonte = Dados.dinamico.v2.novo(esquema)

fonteMatriculas = Dados.pessoal.v2.matriculas
fonteAfastamentos = Dados.pessoal.v2.afastamentos
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica
fonteOrganogramas = Dados.pessoal.v2.organogramas
fonteConfiguracoesOrganogramas = Dados.pessoal.v2.configuracoesOrganogramas
fonteHistoricoMatricula = Dados.pessoal.v2.historicoMatricula

// ======================================================
// AFASTAMENTOS
// ======================================================

mapaAfastamento = [:]

criterioAfastamento = Criterio.onde("inicioAfastamento").menorOuIgualQue(dataFinal.formatar("yyyy-MM-dd"), [delimitador:"'"])
  .e("fimAfastamento").maiorOuIgualQue(dataInicial.formatar("yyyy-MM-dd"), [delimitador:"'"])

dadosAfastamentos = fonteAfastamentos.busca(
  criterio: criterioAfastamento,
  campos: "matricula(id), inicioAfastamento, fimAfastamento, tipoAfastamento(classificacao, descricao)"
)

percorrer(dadosAfastamentos) { ia ->
  if (!mapaAfastamento[ia.matricula.id]) {
    mapaAfastamento[ia.matricula.id] = []
  }

  mapaAfastamento[ia.matricula.id] << [
    inicio: ia.inicioAfastamento,
    fim: ia.fimAfastamento,
    motivo: ia.tipoAfastamento.classificacao,
    motivo_desc: ia.tipoAfastamento.descricao
  ]
}

// ======================================================
// MATRÍCULAS
// ======================================================

criterioMatricula = Criterio.onde('organograma.id').contidoEm(organogramaParam, [delimitador:''])
  .e('situacao').naoContidoEm(['DEMITIDO','CESSADO'])
  .e('dataInicioContrato').menorOuIgualQue(dataFinal.formatar("yyyy-MM-dd"), [delimitador:"'"])

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

param = [selecaoAvancada: criterioSelecaoAvancada]

dadosMatriculas = fonteMatriculas.busca(
  campos: "id, codigoMatricula(numero), pessoa(id, nome), funcionario(cargo(descricao), quantidadeHorasSemana, vinculoEmpregaticio(descricao), cargoComissionado(descricao)), situacao, dataInicioContrato, organograma(numero, descricao)",
  criterio: criterioMatricula,
  parametros: param
).findAll()

imprimir "Quantidade registro matricula: " + dadosMatriculas.size()

// ======================================================
// HISTÓRICO DA MATRÍCULA - SOMENTE CARGO
// ======================================================

mapaCargoHistorico = [:]

competenciaLocalDate = dataFinal.formatar("yyyy-MM-dd") + 'T00:00:00.000'

percorrer(dadosMatriculas) { mat ->

  cargoHist = mat.funcionario?.cargo?.descricao ?: ""

  dadosHistorico = fonteHistoricoMatricula.buscaHistoricoMatricula(
    campos: "funcionario(cargo(id, descricao))",
    criterio: "id = $mat.id",
    parametros: [
      "vigenciaHistoricaSelecao": competenciaLocalDate
    ],
    primeiro: true
  )

  cargoHist = dadosHistorico?.funcionario?.cargo?.descricao ?: cargoHist

  mapaCargoHistorico[mat.id] = cargoHist
}

// ======================================================
// LOTAÇÃO FÍSICA - BUSCA CORRETA NA MATRÍCULA
// Mantém a busca pela função específica, mas guarda em mapa.
// ======================================================

mapaLotacaoFisica = [:]

percorrer(dadosMatriculas) { mat ->

  lotacaoFisica = "Sem lotação principal"
  lotacaoFisicaFiltro = "0"

  lotacaoFisicaMatricula = fonteMatriculas.buscaMatriculaLotacaoFisica(
    criterio: "principal = true",
    campos: "lotacaoFisica(id, descricao), principal",
    parametros: ["matriculaId": mat.id]
  )

  percorrer(lotacaoFisicaMatricula) { lotMat ->
    lotacaoFisica = lotMat?.lotacaoFisica?.descricao ?: lotacaoFisica
    lotacaoFisicaFiltro = lotMat?.lotacaoFisica?.id ?: lotacaoFisicaFiltro
  }

  mapaLotacaoFisica[mat.id] = [
    descricao: lotacaoFisica,
    id: lotacaoFisicaFiltro
  ]
}

// ======================================================
// PESSOA FÍSICA - CACHE POR PESSOA
// ======================================================

mapaPessoaFisica = [:]
idsPessoas = dadosMatriculas.collect { it.pessoa.id }.unique()

if (idsPessoas.size() > 0) {
  dadosPessoaFisica = fontePessoaFisica.busca(
    criterio: Criterio.onde("id").contidoEm(idsPessoas, [delimitador: '']),
    campos: "id, numeroCarteiraTrabalho, serieCarteiraTrabalho"
  )

  percorrer(dadosPessoaFisica) { p ->
    mapaPessoaFisica[p.id] = [
      ctps_numero: p.numeroCarteiraTrabalho ?: "",
      ctps_serie: p.serieCarteiraTrabalho ?: ""
    ]
  }
}

// ======================================================
// CACHE ORGANOGRAMA PRINCIPAL
// ======================================================

mapaUnidadeOrganograma = [:]
mapaDigitosConfiguracao = [:]

def buscarUnidadePrincipal = { numeroOrganograma ->

  if (mapaUnidadeOrganograma[numeroOrganograma]) {
    return mapaUnidadeOrganograma[numeroOrganograma]
  }

  unidade_orga = ""

  dadosOrganogramas = fonteOrganogramas.busca(
    criterio: "numero = '" + numeroOrganograma + "'",
    campos: "descricao, numero, configuracao(id)"
  )

  percorrer(dadosOrganogramas) { itemOrganogramas ->

    configId = itemOrganogramas.configuracao.id

    if (!mapaDigitosConfiguracao[configId]) {
      orgaDigitosNivel1 = 0
      orgaDigitosNivel2 = 0

      dadosConfiguracoesOrganogramas = fonteConfiguracoesOrganogramas.busca(
        criterio: "id = $configId",
        campos: "id, descricao, niveis(descricao, nivel, quantidadeDigitos)"
      )

      percorrer(dadosConfiguracoesOrganogramas) { itemConfiguracoesOrganogramas ->
        percorrer(itemConfiguracoesOrganogramas.niveis) { n ->
          if (n.nivel == 1) {
            orgaDigitosNivel1 = n.quantidadeDigitos
          }

          if (n.nivel == 2) {
            orgaDigitosNivel2 = n.quantidadeDigitos
          }
        }
      }

      mapaDigitosConfiguracao[configId] = [
        nivel1: orgaDigitosNivel1,
        nivel2: orgaDigitosNivel2
      ]
    }

    digitos = mapaDigitosConfiguracao[configId]

    organogramaPrincipal = numeroOrganograma.esquerda(digitos.nivel1)
    organogramaPrincipal = organogramaPrincipal + '' + '0'.repetir(digitos.nivel2)

    dadosOrgaPrincipal = fonteOrganogramas.busca(
      criterio: "numero = '" + organogramaPrincipal + "'",
      campos: "descricao"
    )

    percorrer(dadosOrgaPrincipal) { orgPrincipal ->
      unidade_orga = orgPrincipal.descricao ?: ""
    }
  }

  mapaUnidadeOrganograma[numeroOrganograma] = unidade_orga
  return unidade_orga
}

// ======================================================
// GERAÇÃO DO RELATÓRIO
// ======================================================

percorrer(dadosMatriculas) { i ->

  lotacaoMap = mapaLotacaoFisica[i.id] ?: [
    descricao: "Sem lotação principal",
    id: "0"
  ]

  lotacaoFisica = lotacaoMap.descricao ?: "Sem lotação principal"
  lotacaoFisicaFiltro = lotacaoMap.id ?: "0"

  if (localParam.toString() == lotacaoFisicaFiltro.toString() || localParam.toString() == '0') {

    unidade_orga = buscarUnidadePrincipal(i.organograma.numero)

    pessoaDoc = mapaPessoaFisica[i.pessoa.id] ?: [
      ctps_numero: "",
      ctps_serie: ""
    ]

    matricula = i.codigoMatricula.numero
    servNome = i.pessoa.nome
    servCargo = i.funcionario.cargoComissionado.descricao?: mapaCargoHistorico[i.id] ?: i.funcionario?.cargo?.descricao ?: ""

    ponto_lista = []
    afastamento = ""

    if (mapaAfastamento[i.id]) {
      afastamentoLinha = mapaAfastamento[i.id][0]
      afastamento = "${afastamentoLinha?.motivo_desc ?: ""}: ${afastamentoLinha?.inicio?.formatar('dd/MM/yyyy') ?: ""} a ${afastamentoLinha?.fim?.formatar('dd/MM/yyyy') ?: ""}"
    }

    situacaoTratada = ""

    if (i.situacao != "TRABALHANDO") {
      situacaoTratada = afastamento == "" ? situacaoMap[i.situacao]?.descricao ?: "" : afastamento
    }

    fonte.inserirLinha(
      matricula: matricula,
      nome_serv: servNome,
      cargo_sev: servCargo,
      ctps_numero_sev: pessoaDoc.ctps_numero ?: "",
      ctps_serie_sev: pessoaDoc.ctps_serie ?: "",
      cargaHora_serv: i.funcionario?.quantidadeHorasSemana ?: "",
      centro_custo: i.organograma?.descricao ?: "",
      unidade: unidade_orga,
      data_ini: dataInicial.formatar('dd/MM/yyyy'),
      data_fim: dataFinal.formatar('dd/MM/yyyy'),
      regime: i.funcionario?.vinculoEmpregaticio?.descricao ?: "",
      situacao: situacaoTratada,
      local: lotacaoFisica,
      quebra: (i.funcionario?.vinculoEmpregaticio?.descricao ?: "") + '-' + lotacaoFisica,
      competencia: "",
      dt_admissao_sev: i.dataInicioContrato.format("dd/MM/yyyy"),
      ponto_lista: ponto_lista
    )
  }
}

retornar fonte