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

// ============================================================
// FONTE DO RELATÓRIO
// ============================================================

fonte = Dados.dinamico.v2.novo(esquema)

// ============================================================
// SELEÇÃO AVANÇADA
// ============================================================

selecoesSelecao = []

parametros.selecaoAvancada.selecionados.each() { item ->
  selecoesSelecao << item.valor
}

if (parametros.selecaoAvancada.selecionados.size() == 0) {
  selecoesSelecao = nulo
}

// ============================================================
// FONTES
// ============================================================

fonteMatriculas = Dados.pessoal.v2.matriculas
fonteAfastamentos = Dados.pessoal.v2.afastamentos
fonteOrganogramas = Dados.pessoal.v2.organogramas
fonteConfiguracoesOrganogramas = Dados.pessoal.v2.configuracoesOrganogramas
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

// ============================================================
// CACHE
// ============================================================

lotacoesPorMatricula = [:]
cacheOrganograma = [:]
cacheConfiguracaoOrganograma = [:]
cacheUnidadeOrganograma = [:]
cachePessoaFisica = [:]

// ============================================================
// BUSCA DAS MATRÍCULAS
// ============================================================

criterioMatricula = Criterio.onde('organograma.id').contidoEm(organogramaParam, [delimitador:''])
  .e('situacao').naoContidoEm(['DEMITIDO','CESSADO'])
  //.e('dataInicioContrato').maiorOuIgualQue(dataInicial.formatar("yyyy-MM-dd"), [delimitador:"'"])
  .e('dataInicioContrato').menorOuIgualQue(dataFinal.formatar("yyyy-MM-dd"), [delimitador:"'"])

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

param = [selecaoAvancada: criterioSelecaoAvancada]

dadosMatriculas = fonteMatriculas.busca(
  campos: "id, codigoMatricula(numero), pessoa(id, nome), funcionario(cargo(descricao),quantidadeHorasSemana,vinculoEmpregaticio(descricao), cargoComissionado(descricao)), situacao, dataInicioContrato, organograma(numero, descricao)",
  criterio: criterioMatricula,
  parametros: param
)

// ============================================================
// PRIMEIRO FILTRO:
// DESCOBRIR QUAIS MATRÍCULAS ESTÃO NA LOTAÇÃO
// ============================================================

matriculasFiltradas = []
imprimir "Começa a ver qual matricula está na lotacao"
percorrer(dadosMatriculas) { i ->

  lotacaoFisica = "Sem lotação principal"
  lotacaoFisicaFiltro = "0"

  lotacaoFisicaMatricula = fonteMatriculas.buscaMatriculaLotacaoFisica(
    criterio: "principal = true",
    campos: "lotacaoFisica(id, descricao), principal",
    parametros: ["matriculaId": i.id]
  )

  percorrer(lotacaoFisicaMatricula) { lotMat ->

    lotacaoFisica = lotMat?.lotacaoFisica?.descricao ?: "Sem lotação principal"
    lotacaoFisicaFiltro = lotMat?.lotacaoFisica?.id ?: "0"

  }

  // Só mantém a matrícula se pertencer à lotação selecionada
  se(localParam.toString() == lotacaoFisicaFiltro.toString() || localParam.toString() == "0") {

    matriculasFiltradas << i

    lotacoesPorMatricula[i.id] = [
      descricao: lotacaoFisica,
      id: lotacaoFisicaFiltro
    ]
  }
}

// ============================================================
// IMPORTANTE:
// SOMENTE AGORA BUSCA OS AFASTAMENTOS
//
// Se vieram 10.000 matrículas e somente 1 está na lotação,
// idsMatriculas terá somente 1 ID.
// ============================================================

idsMatriculas = matriculasFiltradas.collect { it.id }
imprimir "idsMatriculas na lotacao" + idsMatriculas
// ============================================================
// AFASTAMENTOS
// ============================================================

mapaAfastamento = [:]

se(idsMatriculas) {

  criterioAfastamento = Criterio.onde("inicioAfastamento")
    .menorOuIgualQue(dataFinal.formatar("yyyy-MM-dd"), [delimitador:"'"])
    .e("fimAfastamento")
    .maiorOuIgualQue(dataInicial.formatar("yyyy-MM-dd"), [delimitador:"'"])
    .e("matricula.id")
    .contidoEm(idsMatriculas, [delimitador: ""])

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
}

// ============================================================
// PROCESSA SOMENTE AS MATRÍCULAS DA LOTAÇÃO
// ============================================================

percorrer(matriculasFiltradas) { i ->

  lotacaoFisica = lotacoesPorMatricula[i.id]?.descricao ?: "Sem lotação principal"

  // ==========================================================
  // ORGANOGRAMA
  // ==========================================================

  unidade_orga = ""

  numeroOrganograma = i.organograma.numero

  orgaDigitosNivel1 = 0
  orgaDigitosNivel2 = 0

  dadosOrganograma = cacheOrganograma[numeroOrganograma]

  se(!dadosOrganograma) {

    filtroOrganograma = "numero = '" + numeroOrganograma + "'"

    dadosOrganograma = fonteOrganogramas.busca(
      criterio: filtroOrganograma,
      campos: "responsavel(nome, idPessoa), nivel, descricao, id, configuracao(id, niveis(id, descricao, nivel, quantidadeDigitos)), numero"
    )

    cacheOrganograma[numeroOrganograma] = dadosOrganograma
  }

  percorrer(dadosOrganograma) { itemOrganograma ->

    idConfiguracao = itemOrganograma.configuracao?.id

    dadosConfiguracao = cacheConfiguracaoOrganograma[idConfiguracao]

    se(!dadosConfiguracao && idConfiguracao) {

      filtroConfiguracao = "id = $idConfiguracao"

      dadosConfiguracao = fonteConfiguracoesOrganogramas.busca(
        criterio: filtroConfiguracao,
        campos: "id, descricao, niveis(descricao, nivel, quantidadeDigitos)"
      )

      cacheConfiguracaoOrganograma[idConfiguracao] = dadosConfiguracao
    }

    percorrer(dadosConfiguracao ?: []) { itemConfiguracao ->

      percorrer(itemConfiguracao.niveis ?: []) { n ->

        se(n.nivel == 1) {
          orgaDigitosNivel1 = n.quantidadeDigitos
        }

        se(n.nivel == 2) {
          orgaDigitosNivel2 = n.quantidadeDigitos
        }
      }
    }
  }

  organogramaPrincipal = numeroOrganograma.esquerda(orgaDigitosNivel1)
  organogramaPrincipal = organogramaPrincipal + '' + '0'.repetir(orgaDigitosNivel2)

  // ==========================================================
  // UNIDADE / ORGANOGRAMA PRINCIPAL
  // ==========================================================

  unidade_orga = cacheUnidadeOrganograma[organogramaPrincipal]
	imprimir "unidade_orga = $unidade_orga"
  se(!unidade_orga) {

    filtroOrganogramaPrincipal = "numero = '" + organogramaPrincipal + "'"
	imprimir "organogramaPrincipal = $organogramaPrincipal"
    dadosOrganogramaPrincipal = fonteOrganogramas.busca(
      criterio: filtroOrganogramaPrincipal,
      campos: "descricao"
    )

    percorrer(dadosOrganogramaPrincipal) { itemOrganogramaPrincipal ->
      unidade_orga = itemOrganogramaPrincipal.descricao
    }
	imprimir "unidade_orga = $unidade_orga"
    cacheUnidadeOrganograma[organogramaPrincipal] = unidade_orga
  }

  // ==========================================================
  // PESSOA FÍSICA / CTPS
  // ==========================================================

  ctps_numero = ""
  ctps_serie = ""

  idPessoa = i.pessoa.id

  dadosPessoaFisica = cachePessoaFisica[idPessoa]

  se(!dadosPessoaFisica) {

    dadosPessoaFisica = fontePessoaFisica.busca(
      criterio: "id = " + idPessoa,
      campos: "numeroCarteiraTrabalho, serieCarteiraTrabalho"
    )

    cachePessoaFisica[idPessoa] = dadosPessoaFisica
  }

  percorrer(dadosPessoaFisica ?: []) { p ->
    ctps_numero = p.numeroCarteiraTrabalho
    ctps_serie = p.serieCarteiraTrabalho
  }

  // ==========================================================
  // DADOS DA MATRÍCULA
  // ==========================================================

  matricula = i.codigoMatricula.numero
  servNome = i.pessoa.nome
  servCargo = i.funcionario.cargoComissionado.descricao?:i.funcionario.cargo.descricao

  ponto_lista = []

  afastamento = ""

  // ==========================================================
  // AFASTAMENTO DA MATRÍCULA
  // ==========================================================

  afastamentosMatricula = mapaAfastamento[i.id]

  se(afastamentosMatricula) {

    afastamentoLinha = afastamentosMatricula[0]

    afastamento = "${afastamentoLinha?.motivo_desc ?: ""}: ${afastamentoLinha?.inicio?.formatar('dd/MM/yyyy') ?: ""} a ${afastamentoLinha?.fim?.formatar('dd/MM/yyyy') ?: ""}"
  }

  // ==========================================================
  // PONTOS / DIAS
  // ==========================================================

  percorrer(dataInicial..dataFinal) { dt ->

    situacao = ''

    se(afastamentosMatricula) {

      percorrer(afastamentosMatricula) { afast ->

        se(afast.fim.formatar("yyyy-MM-dd") == "1800-01-01" && dt >= afast.inicio) {
          situacao = afast.motivo
        }

        se(dt >= afast.inicio && dt <= afast.fim) {
          situacao = afast.motivo
        }
      }
    }

    ponto_lista << [
      data_ponto: dt.formatar('dd'),
      dia_semana: dt.nomeDiaSemana.dividir('-')[0],
      situacao: situacao
    ]
  }

  // ==========================================================
  // SITUAÇÃO
  // ==========================================================

  situacaoTratada = ""

  se(i.situacao != "TRABALHANDO") {

    situacaoTratada = afastamento == ""
      ? situacaoMap[i.situacao]?.descricao ?: ""
      : afastamento
  }

  // ==========================================================
  // INSERE NO DATASET
  // ==========================================================

  fonte.inserirLinha(
    matricula: matricula,
    nome_serv: servNome,
    cargo_sev: servCargo,
    ctps_numero_sev: ctps_numero,
    ctps_serie_sev: ctps_serie,
    cargaHora_serv: i.funcionario?.quantidadeHorasSemana ?: "",
    centro_custo: i.organograma?.descricao ?: "",
    unidade: unidade_orga ?: "",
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
imprimir "partiu jasper"
retornar fonte