// Levantamento Geral da Dívida (só leitura)
// Uma linha por montante em cada bloco (competência, crédito tributário, os dois ou só o total geral).
esquema = [
  bloco: Esquema.caracter,
  titulo: Esquema.caracter,
  nivelBloco: Esquema.inteiro,   // 0 = detalhe, 1 = total da competência, 2 = total geral
  montante: Esquema.caracter,
  nivelMontante: Esquema.inteiro, // 0 = montante, 1 = abertura (normal/indevido) ou valor fora do total
  principal: Esquema.numero,
  correcao: Esquema.numero,
  juros: Esquema.numero,
  multa: Esquema.numero,
  total: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema)
FT = Dados.tributos.v2

// Parâmetros
se (!parametros.p_dataInicial?.valor || !parametros.p_dataFinal?.valor) { suspender "Informe a data inicial e a data final." }
di = Datas.formatar(parametros.p_dataInicial.valor, "yyyy-MM-dd")
df = Datas.formatar(parametros.p_dataFinal.valor, "yyyy-MM-dd")
se (di > df) { suspender "A data inicial não pode ser maior que a data final." }
separar = (parametros.p_separar?.selecionados?.valor ?: []).collect { "${it}".toString() }
porCompetencia = separar.any { it == "COMPETENCIA" }
porCredito = separar.any { it == "CREDITO" }

// Montantes, na ordem do relatório. "partes" = montante que soma as aberturas seguintes
montantes = [
  [id: "INSCRITO", nome: "Total inscrito em dívida", nivel: 0],
  [id: "PAGO", nome: "Total pago em dívidas (sem parcelamento)", nivel: 0],
  [id: "PAGO_NORMAL", nome: "Pagamento normal", nivel: 1],
  [id: "PAGO_INDEVIDO", nome: "Pagamento indevido", nivel: 1],
  [id: "PAGO_OUTROS", nome: "Fora do total de dívidas (parcela já paga etc.)", nivel: 1],
  [id: "PARC", nome: "Total de dívida pago em parcelamento", nivel: 0],
  [id: "PARC_NORMAL", nome: "Pagamento normal", nivel: 1],
  [id: "PARC_INDEVIDO", nome: "Pagamento indevido", nivel: 1],
  [id: "PARC_OUTROS", nome: "Fora do total do parcelamento (parcela já paga etc.)", nivel: 1],
  [id: "PRESCRITA", nome: "Total de dívida prescrita", nivel: 0],
  [id: "CANCELADA", nome: "Total de dívida cancelada", nivel: 0],
  [id: "ESTORNO", nome: "Total de inscrições estornadas", nivel: 0]
]

blocos = [:]
somarNoBloco = { chave, titulo, nivel, ids, valores ->
  se (!blocos[chave]) { blocos[chave] = [chave: chave, titulo: titulo, nivel: nivel, valores: [:]] }
  ids.each { id ->
    atual = blocos[chave].valores[id] ?: [0, 0, 0, 0]
    blocos[chave].valores[id] = [atual[0] + valores[0], atual[1] + valores[1], atual[2] + valores[2], atual[3] + valores[3]]
  }
}

// valores = [principal, correção, juros, multa]
lancar = { ids, data, credito, valores ->
  comp = Datas.formatar(data, "yyyy-MM").toString()
  compTexto = Datas.formatar(data, "MM/yyyy").toString()
  cred = "${credito?.descricao ?: 'Crédito não informado'}".toString()
  credChave = "${cred}|${credito?.id ?: 0}".toString()
  se (porCompetencia && porCredito) {
    somarNoBloco("1|${comp}|0|${credChave}".toString(), "Competência: ${compTexto}  -  Crédito tributário: ${cred}".toString(), 0, ids, valores)
    somarNoBloco("1|${comp}|1".toString(), "Total da competência ${compTexto}".toString(), 1, ids, valores)
  }
  se (porCompetencia && !porCredito) { somarNoBloco("1|${comp}".toString(), "Competência: ${compTexto}".toString(), 0, ids, valores) }
  se (!porCompetencia && porCredito) { somarNoBloco("1|${credChave}".toString(), "Crédito tributário: ${cred}".toString(), 0, ids, valores) }
  somarNoBloco("9", "Total geral do período", 2, ids, valores)
}

// 1. Inscrições, prescrições, cancelamentos e estornos: valores registrados na dívida
camposDivida = "id, creditoTributario(id, descricao), dataInscricao, dataPrescricao, dataCancelamento, dataEstorno, valorTributoInscrito, valorTributoAtual, valorCorrecaoInscrito, valorJurosInscrito, valorMultaInscrito"
lerDividas = { id, campoData, filtro, usarSaldo ->
  percorrer (FT.dividas.busca(campos: camposDivida, criterio: "${campoData} >= ${di} and ${campoData} <= ${df}${filtro}")) { d ->
    data = campoData == "dataInscricao" ? d.dataInscricao : (campoData == "dataPrescricao" ? d.dataPrescricao : (campoData == "dataCancelamento" ? d.dataCancelamento : d.dataEstorno))
    principal = usarSaldo ? (d.valorTributoAtual ?: 0) : (d.valorTributoInscrito ?: 0)
    lancar([id], data, d.creditoTributario, [principal, d.valorCorrecaoInscrito ?: 0, d.valorJurosInscrito ?: 0, d.valorMultaInscrito ?: 0])
  }
}
lerDividas("INSCRITO", "dataInscricao", " and dataEstorno is null", false)
lerDividas("PRESCRITA", "dataPrescricao", " and situacaoDivida = 'PRESCRITA'", true)
lerDividas("CANCELADA", "dataCancelamento", " and situacaoDivida = 'CANCELADA' and dataEstorno is null", true)
lerDividas("ESTORNO", "dataEstorno", "", false)

// 2. Pagamentos não estornados que têm dívida de origem (taxas e débitos do exercício ficam fora)
camposPagamento = "id, pagamento(dataPagamento, tipoPagamento), creditoTributario(id, descricao), valorPagoLancado, valorPagoCorrecao, valorPagoCorrecaoParcelada, valorPagoJuros, valorPagoJurosParcelado, valorPagoMulta, valorPagoMultaParcelada"
[["PAGO", "DIVIDA_ATIVA"], ["PARC", "PARCELAMENTO"]].each { g ->
  // O tipo é lido da linha, e não filtrado: além de NORMAL e INDEVIDO existem PAGOS (parcela já paga), CANCELADA etc.
  // Esses outros tipos não entram no total: saem numa linha própria, "Fora do total"
  percorrer (FT.pagamentos.detalhes.busca(campos: camposPagamento, criterio: "dataPagamento >= ${di} and dataPagamento <= ${df} and tipoGuia = '${g[1]}' and divida.id > 0 and dataHoraEstorno is null")) { p ->
    tipo = "${p.pagamento.tipoPagamento?.valor}".toString()
    noTotal = (tipo == "NORMAL" || tipo == "INDEVIDO")
    ids = noTotal ? [g[0], "${g[0]}_${tipo}".toString()] : ["${g[0]}_OUTROS".toString()]
    lancar(ids, p.pagamento.dataPagamento, p.creditoTributario, [
      p.valorPagoLancado ?: 0,
      (p.valorPagoCorrecao ?: 0) + (p.valorPagoCorrecaoParcelada ?: 0),
      (p.valorPagoJuros ?: 0) + (p.valorPagoJurosParcelado ?: 0),
      (p.valorPagoMulta ?: 0) + (p.valorPagoMultaParcelada ?: 0)
    ])
  }
}

// 3. Saída. O total geral mostra todos os montantes; os demais blocos, só os que têm valor
se (!blocos["9"]) { somarNoBloco("9", "Total geral do período", 2, [], [0, 0, 0, 0]) }
blocos.keySet().sort().each { chave ->
  b = blocos[chave]
  montantes.each { m ->
    v = b.valores[m.id] ?: [0, 0, 0, 0]
    soma = v[0] + v[1] + v[2] + v[3]
    se (b.nivel == 2 || soma != 0) {
      fonte.inserirLinha(bloco: b.chave, titulo: b.titulo, nivelBloco: b.nivel, montante: m.nome, nivelMontante: m.nivel,
        principal: v[0], correcao: v[1], juros: v[2], multa: v[3], total: soma)
    }
  }
}
retornar fonte
