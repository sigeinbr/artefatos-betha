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
dataInicial = parametros.data_inicial.valor
dataFinal = parametros.data_final.valor
localParam = (parametros.local.selecionado ?: 0).toString()

imprimir "Filtro -> organograma: $organogramaParam | local: $localParam | periodo: $dataInicial a $dataFinal"

selecoesSelecao = []
parametros.selecaoAvancada.selecionados.each() { item ->
  selecoesSelecao << item.valor
}
se (parametros.selecaoAvancada.selecionados.size() == 0) {
  selecoesSelecao = nulo
}

situacaoMap = [
  TRABALHANDO: [descricao: "Trabalhando"],
  FALTA: [descricao: "Falta"],
  AFASTADO: [descricao: "Afastado"],
  CEDIDO: [descricao: "Cedido"],
  SUSPENSO: [descricao: "Suspenso"],
  FERIAS: [descricao: "Em férias"],
  DEMITIDO: [descricao: "Demitido"],
  SEM_VINCULO: [descricao: "Trabalhador sem vínculo"],
  APOSENTADO: [descricao: "Aposentado"],
  PENSIONISTA: [descricao: "Pensionista"],
  CESSADO: [descricao: "Cessado"],
  BENEFICIO_SUSPENSO: [descricao: "Benefício suspenso"],
  EM_SERVICO: [descricao: "Em serviço"],
  INATIVO: [descricao: "Inativo"],
]

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

// dataFim "em aberto" aparece como nulo ou com o sentinel 01/01/1800 (mesmo padrão já usado nos afastamentos deste ambiente)
estaAberto = { data ->
  data == nulo || data.formatar('yyyy-MM-dd') == '1800-01-01'
}

seSobrepoe = { inicioA, fimA, inicioB, fimB ->
  inicioA <= fimB && (estaAberto(fimA) || fimA >= inicioB)
}

// caches por organograma, evita rebuscar o mesmo organograma/configuração a cada matrícula
cacheDigitosOrganograma = [:]
cacheDescricaoOrganograma = [:]
fonteOrganogramas = Dados.pessoal.v2.organogramas

obterDigitosNiveis = { numero ->
  chave = numero.toString()
  se (cacheDigitosOrganograma[chave] == nulo) {
    dados = fonteOrganogramas.busca(
      criterio: "numero = '" + numero + "'",
      campos: "configuracao(niveis(nivel, quantidadeDigitos))"
    )
    nivel1 = 0
    nivel2 = 0
    percorrer(dados) { org ->
      percorrer(org.configuracao?.niveis ?: []) { n ->
        se (n.nivel == 1) { nivel1 = n.quantidadeDigitos }
        se (n.nivel == 2) { nivel2 = n.quantidadeDigitos }
      }
    }
    cacheDigitosOrganograma[chave] = [nivel1: nivel1, nivel2: nivel2]
  }
  cacheDigitosOrganograma[chave]
}

obterDescricaoOrganograma = { numero ->
  chave = numero.toString()
  se (cacheDescricaoOrganograma[chave] == nulo) {
    dados = fonteOrganogramas.busca(
      criterio: "numero = '" + numero + "'",
      campos: "descricao"
    )
    descricao = ""
    percorrer(dados) { org -> descricao = org.descricao }
    cacheDescricaoOrganograma[chave] = descricao
  }
  cacheDescricaoOrganograma[chave]
}

// ---------------------------------------------------------------------------
// Afastamentos do período (mapa por matrícula)
// ---------------------------------------------------------------------------

mapaAfastamento = [:]
fonteAfastamentos = Dados.pessoal.v2.afastamentos

criterioAfastamento = Criterio.onde("inicioAfastamento").menorOuIgualQue(dataFinal.formatar("yyyy-MM-dd"), [delimitador:"'"])
  .e("fimAfastamento").maiorOuIgualQue(dataInicial.formatar("yyyy-MM-dd"), [delimitador:"'"])

dadosAfastamentos = fonteAfastamentos.busca(
  criterio: criterioAfastamento,
  campos: "matricula(id), inicioAfastamento, fimAfastamento, tipoAfastamento(classificacao, descricao)"
)

percorrer (dadosAfastamentos) { ia ->
  chave = ia.matricula.id.toString()
  registro = [
    inicio: ia.inicioAfastamento,
    fim: ia.fimAfastamento,
    motivo: ia.tipoAfastamento.classificacao,
    motivo_desc: ia.tipoAfastamento.descricao
  ]
  se (mapaAfastamento[chave] == nulo) {
    mapaAfastamento[chave] = [registro]
  } senao {
    mapaAfastamento[chave] = mapaAfastamento[chave] + [registro]
  }
}

// ---------------------------------------------------------------------------
// Matrículas
// ---------------------------------------------------------------------------

fonteMatriculas = Dados.pessoal.v2.matriculas
fontePessoaFisica = Dados.pessoal.v2.pessoaFisica

criterioMatricula = Criterio.onde('organograma.id').contidoEm(organogramaParam, [delimitador:''])
  .e('situacao').naoContidoEm(['DEMITIDO','CESSADO'])
  .e('dataInicioContrato').menorOuIgualQue(dataFinal.formatar("yyyy-MM-dd"), [delimitador:"'"])

criterioSelecaoAvancada = Criterio.onde('id').contidoEm(selecoesSelecao, [delimitador: ''])

dadosMatriculas = fonteMatriculas.busca(
  campos: "id, codigoMatricula(numero), pessoa(id, nome), funcionario(cargo(descricao),quantidadeHorasSemana,vinculoEmpregaticio(descricao), cargoComissionado(descricao)), situacao, dataInicioContrato, organograma(numero, descricao)",
  criterio: criterioMatricula,
  parametros: [selecaoAvancada: criterioSelecaoAvancada]
)

imprimir "Quantidade de matrículas encontradas: " + dadosMatriculas.size()

linhas = []

percorrer (dadosMatriculas) { i ->

  // ---- Lotação física: histórico da matrícula até a data final do período,
  // não a lotação "principal" vigente hoje (ela pode ter mudado depois do período pesquisado)
  historicoLotacao = fonteMatriculas.buscaMatriculaLotacaoFisica(
    criterio: "dataInicio <= " + dataFinal.formatar('yyyy-MM-dd'),
    campos: "lotacaoFisica(id, descricao), dataInicio, dataFim",
    parametros: ["matriculaId": i.id]
  )

  lotacaoVigente = nulo
  percorrer(historicoLotacao) { lot ->
    se (lotacaoVigente == nulo || lot.dataInicio >= lotacaoVigente.dataInicio) {
      lotacaoVigente = lot
    }
  }

  lotacaoFisica = lotacaoVigente?.lotacaoFisica?.descricao ?: "Sem lotação principal"

  // matrícula entra no relatório se passou pelo local filtrado em QUALQUER trecho do período (histórico), não só na lotação vigente
  passaFiltroLocal = (localParam == '0')
  percorrer(historicoLotacao) { lot ->
    idLotacao = (lot.lotacaoFisica?.id ?: 0).toString()
    se (idLotacao == localParam && seSobrepoe(lot.dataInicio, lot.dataFim, dataInicial, dataFinal)) {
      passaFiltroLocal = true
    }
  }

  se (passaFiltroLocal) {

    digitos = obterDigitosNiveis(i.organograma.numero)
    organogramaPrincipal = i.organograma.numero.esquerda(digitos.nivel1) + '0'.repetir(digitos.nivel2)
    unidade_orga = obterDescricaoOrganograma(organogramaPrincipal)

    dadosPessoaFisica = fontePessoaFisica.busca(
      criterio: "id = " + i.pessoa.id,
      campos: "numeroCarteiraTrabalho, serieCarteiraTrabalho"
    )
    ctps_numero = ""
    ctps_serie = ""
    percorrer (dadosPessoaFisica) { p ->
      ctps_numero = p.numeroCarteiraTrabalho
      ctps_serie = p.serieCarteiraTrabalho
    }

    afastamentosMatricula = mapaAfastamento[i.id.toString()] ?: []

    // afastamento "vigente" no relatório = o que cobre a data final do período; sem isso, o mais recente iniciado até lá
    afastamentoVigente = nulo
    percorrer(afastamentosMatricula) { afast ->
      se (afast.inicio <= dataFinal && (estaAberto(afast.fim) || afast.fim >= dataFinal)) {
        afastamentoVigente = afast
      }
    }
    se (afastamentoVigente == nulo) {
      percorrer(afastamentosMatricula) { afast ->
        se (afastamentoVigente == nulo || afast.inicio >= afastamentoVigente.inicio) {
          afastamentoVigente = afast
        }
      }
    }

    afastamentoTexto = ""
    se (afastamentoVigente != nulo) {
      fimFormatado = ""
      se (!estaAberto(afastamentoVigente.fim)) {
        fimFormatado = afastamentoVigente.fim.formatar('dd/MM/yyyy')
      }
      afastamentoTexto = (afastamentoVigente.motivo_desc ?: "") + ": " + (afastamentoVigente.inicio?.formatar('dd/MM/yyyy') ?: "") + " a " + fimFormatado
    }

    ponto_lista = []
    percorrer(dataInicial..dataFinal) { dt ->
      situacaoDia = ''
      percorrer(afastamentosMatricula) { afast ->
        se (afast.inicio <= dt && (estaAberto(afast.fim) || afast.fim >= dt)) {
          situacaoDia = afast.motivo
        }
      }
      ponto_lista << [
        data_ponto: dt.formatar('dd'),
        dia_semana: dt.nomeDiaSemana.dividir('-')[0],
        situacao: situacaoDia
      ]
    }

    situacaoTratada = ""
    se (i.situacao != "TRABALHANDO") {
      se (afastamentoTexto != nulo && afastamentoTexto != '') {
        situacaoTratada = afastamentoTexto
      } senao {
        situacaoTratada = situacaoMap[i.situacao]?.descricao ?: ""
      }
    }

    linhas << [
      matricula: i.codigoMatricula.numero,
      nome_serv: i.pessoa.nome,
      cargo_sev: i.funcionario.cargoComissionado.descricao?:i.funcionario.cargo.descricao,
      ctps_numero_sev: ctps_numero,
      ctps_serie_sev: ctps_serie,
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
      dt_admissao_sev: i.dataInicioContrato.formatar("dd/MM/yyyy"),
      ponto_lista: ponto_lista
    ]
  }
}

// ---------------------------------------------------------------------------
// Ordenação centralizada aqui (removida do JRXML) — regime, local, nome, cargo
// ---------------------------------------------------------------------------

linhas = linhas.sort { a, b ->
  cmp = a.regime <=> b.regime
  se (cmp == 0) { cmp = a.local <=> b.local }
  se (cmp == 0) { cmp = a.nome_serv <=> b.nome_serv }
  se (cmp == 0) { cmp = a.cargo_sev <=> b.cargo_sev }
  cmp
}

fonte = Dados.dinamico.v2.novo(esquema)
percorrer(linhas) { linha ->
  fonte.inserirLinha(linha)
}

retornar fonte