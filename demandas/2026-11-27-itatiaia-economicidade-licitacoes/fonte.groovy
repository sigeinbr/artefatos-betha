// [AGENTE] Fonte - Economicidade de licitações
// Uma linha por processo homologado no período: valor previsto, valor homologado (propostas vencedoras) e % de redução.
esquema = [
  modalidade: Esquema.caracter,
  dataHomologacao: Esquema.caracter,
  numeroAnoModalidade: Esquema.caracter,
  processo: Esquema.caracter,
  valorPrevisto: Esquema.numero,
  valorHomologado: Esquema.numero,
  percentualReducao: Esquema.numero,
  grupo: Esquema.caracter,
  agrupar: Esquema.caracter
]
fonte = Dados.dinamico.v2.novo(esquema)

// Parâmetros: período obrigatório; entidade, modalidades, valor previsto e agrupamento opcionais
p_entidade    = parametros.p_entidade?.selecionado?.valor
p_dataInicial = parametros.p_dataInicial?.valor
p_dataFinal   = parametros.p_dataFinal?.valor
p_modalidade  = parametros.p_modalidade?.selecionados?.valor
p_previsto    = parametros.p_previsto?.selecionado?.valor ?: 'HOMOLOGADOS'
p_agrupar     = parametros.p_agrupar?.selecionado?.valor ?: 'NAO'

se (!p_dataInicial || !p_dataFinal) {
  suspender('Informe a data inicial e a data final')
}
se (p_dataInicial > p_dataFinal) {
  suspender('A data inicial deve ser menor ou igual à data final')
}

texto = { v -> v != nulo ? ("" + v).trim() : "" }

// dhAto é data e hora: entre aspas, como em processos-homologados-por-periodo-rj
inicio = p_dataInicial.formatar("yyyy-MM-dd 00:00:00")
fim = p_dataFinal.formatar("yyyy-MM-dd 23:59:59")
criterio = "(tipoAto = 'HOMOLOGACAO_E_ADJUDICACAO' or tipoAto = 'HOMOLOGACAO_RATIFICACAO') and dhAto >= '$inicio' and dhAto <= '$fim'"
se (p_entidade ?: falso) {
  criterio += " and entidade.id = $p_entidade"
}
modalidades = []
se (p_modalidade ?: falso) {
  p_modalidade.each { modalidades << texto(it) }
}

// 1. Processos homologados no período (uma entrada por processo; vale o último ato do período)
processos = [:]
camposAtos = "dhAto, processoAdministrativo(id, numeroProcesso, valorTotalItens, parametroExercicio(exercicio), " +
  "formaContratacao(numeroSequencial, anoSequencial, modalidade(id, descricao)), formaJulgamento(tipoJulgamento))"
percorrer (Dados.compras.v1.processosAdministrativos.atosFinais.busca(criterio: criterio, campos: camposAtos)) { a ->
  pa = a.processoAdministrativo
  mod = pa.formaContratacao?.modalidade
  se (modalidades && !(texto(mod?.id) in modalidades) && !(texto(mod?.descricao) in modalidades)) { continuar() }
  quando = a.dhAto.formatar("yyyyMMddHHmmss")
  atual = processos[pa.id]
  se (atual) {
    se (quando > atual.quando) {
      atual.quando = quando
      atual.data = a.dhAto.formatar("dd/MM/yyyy")
    }
    continuar()
  }
  processos[pa.id] = [
    id: pa.id,
    quando: quando,
    data: a.dhAto.formatar("dd/MM/yyyy"),
    modalidade: texto(mod?.descricao),
    numeroAnoModalidade: texto(pa.formaContratacao?.numeroSequencial) + "/" + texto(pa.formaContratacao?.anoSequencial),
    numero: pa.numeroProcesso ?: 0,
    ano: pa.parametroExercicio?.exercicio ?: 0,
    julgamento: texto(pa.formaJulgamento?.tipoJulgamento),
    totalProcesso: pa.valorTotalItens ?: 0,
    previstoItens: 0,
    homologado: 0
  ]
}

// O estimado de cada item conta uma vez só: um item pode ter mais de um vencedor (cota, credenciamento)
itensContados = [:]
somar = { idProcesso, idItem, previsto, homologado ->
  reg = processos[idProcesso]
  se (reg) {
    chaveItem = "" + idItem
    se (!itensContados[chaveItem]) {
      itensContados[chaveItem] = verdadeiro
      reg.previstoItens = reg.previstoItens + (previsto ?: 0)
    }
    reg.homologado = reg.homologado + (homologado ?: 0)
  }
}
idsDe = { julgamento -> processos.values().findAll { it.julgamento == julgamento }.collect { it.id } }
itensProposta = Dados.compras.v1.processosAdministrativos.participantes.itens

// 2a. Julgamento por ITEM: a proposta vencedora de cada item
idsDe('ITEM').collate(100).each { ids ->
  percorrer (itensProposta.busca(
      criterio: "processoAdministrativo.id in (${ids.join(', ')}) and participanteClassificacao.situacao in ('VENCEU','CREDENCIADO')",
      campos: "valorTotal, item(id, total), processoAdministrativo(id)")) { i ->
    somar(i.processoAdministrativo.id, i.item?.id, i.item?.total, i.valorTotal)
  }
}

// 2b. Julgamento por LOTE: os itens do lote que o participante venceu
idsDe('LOTE').collate(100).each { ids ->
  vencedores = [:]
  participantes = []
  percorrer (Dados.compras.v1.processosAdministrativos.participantes.classificacoes.busca(
      criterio: "processoAdministrativo.id in (${ids.join(', ')}) and situacao in ('VENCEU','CREDENCIADO')",
      campos: "participante(id), lote(numeroLote)")) { c ->
    vencedores["${c.participante.id}/${c.lote?.numeroLote}".toString()] = verdadeiro
    se (!(c.participante.id in participantes)) { participantes << c.participante.id }
  }
  participantes.collate(100).each { pids ->
    percorrer (itensProposta.busca(
        criterio: "participante.id in (${pids.join(', ')})",
        campos: "valorTotal, participante(id), processoAdministrativo(id), item(id, total, loteItem(id(processoAdministrativoLote(numeroLote))))")) { i ->
      lote = i.item?.loteItem?.id?.processoAdministrativoLote?.numeroLote
      se (vencedores["${i.participante.id}/${lote}".toString()]) {
        somar(i.processoAdministrativo.id, i.item?.id, i.item?.total, i.valorTotal)
      }
    }
  }
}

// 2c. Julgamento GLOBAL: todos os itens do participante vencedor
idsDe('GLOBAL').collate(100).each { ids ->
  participantes = []
  percorrer (Dados.compras.v1.processosAdministrativoGlobal.participantes.itens.busca(
      criterio: "processoAdministrativo.id in (${ids.join(', ')}) and situacao in ('VENCEU','CREDENCIADO')",
      campos: "participante(id)")) { g ->
    se (!(g.participante.id in participantes)) { participantes << g.participante.id }
  }
  participantes.collate(100).each { pids ->
    percorrer (itensProposta.busca(
        criterio: "participante.id in (${pids.join(', ')})",
        campos: "valorTotal, item(id, total), processoAdministrativo(id)")) { i ->
      somar(i.processoAdministrativo.id, i.item?.id, i.item?.total, i.valorTotal)
    }
  }
}

// 3. Linhas: ordem por data da homologação e processo (com agrupamento, modalidade antes)
agrupado = p_agrupar == 'SIM'
linhas = processos.values().toList()
linhas.sort { a, b ->
  (agrupado ? a.modalidade <=> b.modalidade : 0) ?:
  a.quando.substring(0, 8) <=> b.quando.substring(0, 8) ?:
  a.ano <=> b.ano ?: a.numero <=> b.numero
}

linhas.each { l ->
  previsto = p_previsto == 'TOTAL' ? l.totalProcesso : l.previstoItens
  fonte.inserirLinha(
    modalidade: l.modalidade,
    dataHomologacao: l.data,
    numeroAnoModalidade: l.numeroAnoModalidade,
    processo: "${l.numero}/${l.ano}".toString(),
    valorPrevisto: previsto,
    valorHomologado: l.homologado,
    percentualReducao: previsto ? (previsto - l.homologado) / previsto * 100 : 0,
    grupo: agrupado ? l.modalidade : "",
    agrupar: agrupado ? "SIM" : "NAO"
  )
}

retornar fonte
// 2026-11-27
