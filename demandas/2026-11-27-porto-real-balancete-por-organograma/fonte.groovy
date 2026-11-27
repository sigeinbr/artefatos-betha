// [AGENTE] Fonte - Balancete por organograma
// Uma linha por organograma do movimento (somando os almoxarifados): saldo anterior, entradas, saídas e saldo atual (R$), agrupada por entidade.
esquema = [
  entidade: Esquema.caracter,
  organograma: Esquema.caracter,
  saldoAnterior: Esquema.numero,
  entradas: Esquema.numero,
  saidas: Esquema.numero,
  saldoAtual: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema)

// Parâmetros: período obrigatório; entidade, almoxarifados e organogramas opcionais
p_entidade      = parametros.p_entidade?.selecionado?.valor
p_almoxarifado  = parametros.p_almoxarifado?.selecionados?.valor
p_organograma   = parametros.p_organograma?.selecionados?.valor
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

lista = { v -> ("" + v).expressao(~/[\[\]]/).substituirPor("") }

criterio = "dataHoraMovimento <= '$dataFim'"
se (p_entidade ?: falso) {
  criterio += " and entidade.id = $p_entidade"
}
se (p_almoxarifado ?: falso) {
  ids = lista(p_almoxarifado)
  se (ids) {
    criterio += " and almoxarifado.id in ($ids)"
  }
}
se (p_organograma ?: falso) {
  ids = lista(p_organograma)
  se (ids) {
    criterio += " and organograma.id in ($ids)"
  }
}

campos = "entidade(id, nome), organograma(id, numero, descricao), tipoMovimento, dataHoraMovimento, valorTotalMovimento, entradaMaterial(situacaoEntrada), saidaMaterial(situacaoSaida)"
movimentos = Dados.almoxarifado.v1.movimentoAlmoxarifado.busca(criterio: criterio, campos: campos)

texto = { v -> v ? ("" + v).trim() : "" }

saldos = [:]
percorrer (movimentos) { m ->
  entrada = m.tipoMovimento == 'ENTRADA'
  se ((entrada && m.entradaMaterial?.situacaoEntrada != 'FINALIZADA') ||
      (!entrada && m.saidaMaterial?.situacaoSaida != 'FINALIZADA')) { continuar() }

  chave = "${m.entidade?.id}/${m.organograma?.id}".toString()
  s = saldos[chave]
  se (!s) {
    // Movimento sem organograma: almoxarifado que não controla o estoque por organograma
    numero = texto(m.organograma?.numero)
    nome = m.organograma?.id ? (numero ? numero + " - " : "") + texto(m.organograma?.descricao) : "Sem organograma"
    s = [entidade: texto(m.entidade?.nome), organograma: nome, ordem: m.organograma?.id ? numero : "~",
         saldoAnterior: 0, entradas: 0, saidas: 0]
  }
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

// Ordenação: entidade (exigida pelo agrupamento do relatório), número do organograma; "Sem organograma" no fim
linhas = saldos.values().toList()
linhas.sort { a, b -> a.entidade <=> b.entidade ?: a.ordem <=> b.ordem ?: a.organograma <=> b.organograma }

linhas.each { l ->
  saldoAtual = l.saldoAnterior + l.entradas - l.saidas
  se (l.saldoAnterior != 0 || l.entradas != 0 || l.saidas != 0 || saldoAtual != 0) {
    fonte.inserirLinha(
      entidade: l.entidade,
      organograma: l.organograma,
      saldoAnterior: l.saldoAnterior,
      entradas: l.entradas,
      saidas: l.saidas,
      saldoAtual: saldoAtual
    )
  }
}

retornar fonte
// 2026-11-27
