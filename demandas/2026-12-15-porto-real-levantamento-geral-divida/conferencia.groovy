// Conferência do Levantamento Geral da Dívida (só leitura), por caminho diferente da fonte:
// inscrições pelas receitas da dívida; canceladas, prescritas e estornos pelas movimentações;
// pagamentos mês a mês e crédito a crédito, filtrando pelo crédito da DÍVIDA (a fonte agrupa pelo crédito do pagamento).
FT = Dados.tributos.v2
di = "2026-01-01"; df = "2026-11-30"
res = ""

// 1. Inscrito, pelas receitas da dívida
// (receitas não filtra por divida.dataEstorno: as estornadas saem pelos ids)
estornadas = [:]
percorrer (FT.dividas.busca(campos: "id", criterio: "dataInscricao >= ${di} and dataInscricao <= ${df} and dataEstorno is not null")) { d -> estornadas["${d.id}".toString()] = 1 }
ins = 0; insIds = [:]; insCred = [:]
percorrer (FT.dividas.receitas.busca(campos: "id, valorTributoInscrito, divida(id, creditoTributario(id))", criterio: "divida.dataInscricao >= ${di} and divida.dataInscricao <= ${df}")) { r ->
  se (!estornadas["${r.divida.id}".toString()]) {
    ins += (r.valorTributoInscrito ?: 0); insIds["${r.divida.id}".toString()] = 1
    k = "${r.divida.creditoTributario.id}".toString(); insCred[k] = (insCred[k] ?: 0) + (r.valorTributoInscrito ?: 0)
  }
}
res += "INS=${insIds.size()}/${ins} maiorCredito=${insCred.values().max()}"

// 2. Movimentações
per = "dhMovimentacao >= '${di} 00:00:00' and dhMovimentacao <= '${df} 23:59:59'"
["CANCELAMENTO", "ESTORNO_CANCELAMENTO", "PRESCRICAO", "ESTORNO_INSCRICAO"].each { tp ->
  n = 0; t = 0
  percorrer (FT.dividas.movimentacoes.busca(campos: "id, vlSaldo", criterio: "${per} and tipoMovimentacao = '${tp}'")) { x -> n++; t += (x.vlSaldo ?: 0) }
  res += " ${tp}=${n}/${t}"
}

// 3. Pagamentos: total por crédito da dívida x total por crédito do pagamento
camposPg = "id, creditoTributario(id), valorPagoLancado, valorPagoCorrecao, valorPagoCorrecaoParcelada, valorPagoJuros, valorPagoJurosParcelado, valorPagoMulta, valorPagoMultaParcelada"
valor = { p -> (p.valorPagoLancado ?: 0) + (p.valorPagoCorrecao ?: 0) + (p.valorPagoCorrecaoParcelada ?: 0) + (p.valorPagoJuros ?: 0) + (p.valorPagoJurosParcelado ?: 0) + (p.valorPagoMulta ?: 0) + (p.valorPagoMultaParcelada ?: 0) }
meses = (1..11).collect { m -> mm = "${m}".padLeft(2, "0"); ["2026-${mm}-01", "2026-${mm}-${[4, 6, 9, 11].any { it == m } ? '30' : (m == 2 ? '28' : '31')}"] }
["DIVIDA_ATIVA", "PARCELAMENTO"].each { g ->
  porPg = [:]; total = 0
  meses.each { ms ->
    percorrer (FT.pagamentos.detalhes.busca(campos: camposPg, criterio: "dataPagamento >= ${ms[0]} and dataPagamento <= ${ms[1]} and tipoGuia = '${g}' and divida.id > 0 and dataHoraEstorno is null")) { p ->
      k = "${p.creditoTributario.id}".toString(); porPg[k] = (porPg[k] ?: 0) + valor(p); total += valor(p)
    }
  }
  somaDiv = 0; difs = 0
  porPg.keySet().each { c ->
    t = 0
    percorrer (FT.pagamentos.detalhes.busca(campos: camposPg, criterio: "dataPagamento >= ${di} and dataPagamento <= ${df} and tipoGuia = '${g}' and divida.creditoTributario.id = ${c} and dataHoraEstorno is null")) { p -> t += valor(p) }
    somaDiv += t; se (t != porPg[c]) { difs++ }
  }
  res += " ${g}=${total} porCreditoDaDivida=${somaDiv} creditos=${porPg.size()} divergentes=${difs}"
}
suspender "CONFERENCIA ${res}"
