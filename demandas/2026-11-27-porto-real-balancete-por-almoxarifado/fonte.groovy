// [AGENTE] Fonte - Balancete por almoxarifado - Porto Real
// Uma linha por almoxarifado: saldo anterior, entradas, saídas e saldo atual (R$), agrupada por entidade.
esquema = [
  entidade: Esquema.caracter,
  almoxarifado: Esquema.caracter,
  saldoAnterior: Esquema.numero,
  entradas: Esquema.numero,
  saidas: Esquema.numero,
  saldoAtual: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema)

// Parâmetros: período obrigatório; entidade e almoxarifados opcionais
p_entidade      = parametros.p_entidade?.selecionado?.valor
p_almoxarifado  = parametros.p_almoxarifado?.selecionados?.valor
p_dataInicial   = parametros.p_dataInicial?.valor
p_dataFinal     = parametros.p_dataFinal?.valor

se (!p_dataInicial || !p_dataFinal) {
  suspender('Informe a data inicial e a data final')
}
se (p_dataInicial > p_dataFinal) {
  suspender('A data inicial deve ser menor ou igual à data final')
}

// dataHoraMovimento vai entre aspas, como nos exemplos do mesmo campo (conhecimento/almoxarifado/padroes.md)
dataFim = p_dataFinal.formatar("yyyy-MM-dd 23:59:59")
inicio = p_dataInicial.formatar("yyyyMMdd")

criterio = "dataHoraMovimento <= '$dataFim'"
se (p_entidade ?: falso) {
  criterio += " and entidade.id = $p_entidade"
}
se (p_almoxarifado ?: falso) {
  ids = ("" + p_almoxarifado).expressao(~/[\[\]]/).substituirPor("")
  se (ids) {
    criterio += " and almoxarifado.id in ($ids)"
  }
}

campos = "entidade(id, nome), almoxarifado(id, descricao), tipoMovimento, dataHoraMovimento, valorTotalMovimento, entradaMaterial(situacaoEntrada), saidaMaterial(situacaoSaida)"
movimentos = Dados.almoxarifado.v1.movimentoAlmoxarifado.busca(criterio: criterio, campos: campos)

texto = { v -> v ? ("" + v).trim() : "" }

saldos = [:]
percorrer (movimentos) { m ->
  entrada = m.tipoMovimento == 'ENTRADA'
  se ((entrada && m.entradaMaterial?.situacaoEntrada != 'FINALIZADA') ||
      (!entrada && m.saidaMaterial?.situacaoSaida != 'FINALIZADA')) { continuar() }

  chave = "${m.entidade?.id}/${m.almoxarifado?.id}".toString()
  s = saldos[chave] ?: [entidade: texto(m.entidade?.nome), almoxarifado: texto(m.almoxarifado?.descricao),
                        saldoAnterior: 0, entradas: 0, saidas: 0]
  valor = m.valorTotalMovimento ?: 0
  se (m.dataHoraMovimento.formatar("yyyyMMdd") < inicio) {
    s.saldoAnterior = s.saldoAnterior + (entrada ? valor : -valor)
  } senao {
    se (entrada) {
      s.entradas = s.entradas + valor
    } senao {
      s.saidas = s.saidas + valor
    }
  }
  saldos[chave] = s
}

// Ordenação: entidade (exigida pelo agrupamento do relatório) e almoxarifado
linhas = saldos.values().toList()
linhas.sort { a, b -> a.entidade <=> b.entidade ?: a.almoxarifado <=> b.almoxarifado }

linhas.each { l ->
  saldoAtual = l.saldoAnterior + l.entradas - l.saidas
  se (l.saldoAnterior != 0 || l.entradas != 0 || l.saidas != 0 || saldoAtual != 0) {
    fonte.inserirLinha(
      entidade: l.entidade,
      almoxarifado: l.almoxarifado,
      saldoAnterior: l.saldoAnterior,
      entradas: l.entradas,
      saidas: l.saidas,
      saldoAtual: saldoAtual
    )
  }
}

retornar fonte
// 2026-11-27