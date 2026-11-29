// [AGENTE] Fonte - Pagamentos por documento
// Uma linha por pagamento de empenho (exercício e restos) ou despesa extra paga no período, com o valor bruto,
// as anulações feitas no período e o líquido. Anulação no período de pagamento de fora do período sai numa linha com bruto 0.
// Agrupa por fornecedor ou pelo documento da baixa; a nota fiscal vem dos comprovantes da liquidação (ou da despesa extra).
esquema = [
  grupo: Esquema.caracter,
  agrupamento: Esquema.caracter,
  exibirAnulacoes: Esquema.caracter,
  tipo: Esquema.caracter,
  dataPagamento: Esquema.caracter,
  numero: Esquema.caracter,
  empenho: Esquema.caracter,
  fornecedor: Esquema.caracter,
  recurso: Esquema.caracter,
  notaFiscal: Esquema.caracter,
  documento: Esquema.caracter,
  valorBruto: Esquema.numero,
  valorAnulado: Esquema.numero,
  valorLiquido: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema)

// Parâmetros: período obrigatório; entidade opcional; agrupamento e anulações com padrão
p_entidade    = parametros.p_entidade?.selecionado?.valor
p_dataInicial = parametros.p_dataInicial?.valor
p_dataFinal   = parametros.p_dataFinal?.valor
p_agrupar     = parametros.p_agrupar?.selecionado?.valor ?: 'FORNECEDOR'
p_anulacoes   = parametros.p_anulacoes?.selecionado?.valor ?: 'SIM'

se (!p_dataInicial || !p_dataFinal) {
  suspender('Informe a data inicial e a data final')
}
se (p_dataInicial > p_dataFinal) {
  suspender('A data inicial deve ser menor ou igual à data final')
}
ini = p_dataInicial.formatar("yyyy-MM-dd")
fim = p_dataFinal.formatar("yyyy-MM-dd")
comAnulacoes = p_anulacoes == 'SIM'

texto = { v -> v != nulo ? ("" + v).trim() : "" }
lotes = { ids -> ids.toList().collate(200) }
// Data vazia vem com ano 1800
dataValida = { dt -> dt != nulo && Datas.ano(dt) != 1800 }
// Comprovante: nota fiscal só pelo número (e série); os outros tipos levam o nome do tipo
textoComprovante = { cv ->
  c = cv?.comprovante
  num = texto(c?.numero) + (texto(c?.serie) ? "-" + texto(c?.serie) : "")
  tipoC = texto(c?.tipo?.descricao)
  (!num || tipoC.toLowerCase().startsWith('nota fiscal')) ? num : (tipoC + " " + num)
}
// Credor do empenho: credor, diária, precatório ou dívida
credorEmpenho = { e -> texto(e?.credor?.nome ?: (e?.diaria?.credor?.nome ?: (e?.precatorio?.credor?.nome ?: e?.divida?.credor?.nome))) }

pags = [:]   // id do pagamento -> linha
des = [:]    // id da despesa extra -> linha

// 1. Pagamentos de empenho
camposPag = "id, data, valorTotalPagamento, numeroCadastro(numero), exercicio(ano), baixa(numeroDocumento), subempenho(numero), " +
  "empenho(numeroCadastro(numero), exercicio(ano), credor(nome), diaria(credor(nome)), precatorio(credor(nome)), divida(credor(nome)))"
linhaPagamento = { p, bruto ->
  emp = p.empenho
  numEmp = emp ? (texto(emp.numeroCadastro?.numero) + "/" + texto(emp.exercicio?.ano)) : ""
  sub = p.subempenho?.numero ?: 0
  se (sub > 0) {
    numEmp = numEmp + " sub. " + sub
  }
  [tipo: 'Empenho', ordemData: p.data.formatar("yyyyMMdd"), data: p.data.formatar("dd/MM/yyyy"),
   numero: texto(p.numeroCadastro?.numero) + "/" + texto(p.exercicio?.ano), ordemNumero: p.numeroCadastro?.numero ?: 0,
   empenho: numEmp, fornecedor: credorEmpenho(emp), documento: texto(p.baixa?.numeroDocumento),
   recursos: [], notas: [], bruto: bruto, anulado: 0]
}
critPag = "data >= $ini and data <= $fim"
se (p_entidade) {
  critPag += " and entidade.id = $p_entidade"
}
percorrer (Dados.contabilidade.v1.pagamentosEmpenhos.busca(criterio: critPag, campos: camposPag)) { p ->
  pags[p.id] = linhaPagamento(p, p.valorTotalPagamento ?: 0)
}

// Anulações de pagamento no período; pagamento de fora do período entra com bruto 0
se (comAnulacoes) {
  critAn = "anulacao.data >= $ini and anulacao.data <= $fim"
  se (p_entidade) {
    critAn += " and anulacao.entidade.id = $p_entidade"
  }
  foraPag = [:]
  percorrer (Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos.busca(criterio: critAn, campos: "anulacao(valor), pagamento(id)")) { a ->
    idp = a.pagamento.id
    valorAn = a.anulacao?.valor ?: 0
    se (pags[idp]) {
      pags[idp].anulado = pags[idp].anulado + valorAn
    } senao {
      foraPag[idp] = (foraPag[idp] ?: 0) + valorAn
    }
  }
  lotes(foraPag.keySet()).each { lote ->
    percorrer (Dados.contabilidade.v1.pagamentosEmpenhos.busca(criterio: "id in (${lote.join(', ')})", campos: camposPag)) { p ->
      l = linhaPagamento(p, 0)
      l.anulado = foraPag[p.id]
      pags[p.id] = l
    }
  }
}

// Recursos e liquidações (para a nota fiscal) de cada pagamento
liqDoPag = [:]
lotes(pags.keySet()).each { lote ->
  lista = lote.join(', ')
  percorrer (Dados.contabilidade.v1.recursos.pagamentos.busca(criterio: "pagamento.id in ($lista)", campos: "pagamento(id), recursoVinculo(recurso(numero, descricao))")) { rp ->
    rec = rp.recursoVinculo?.recurso
    se (rec) {
      pags[rp.pagamento.id].recursos << (texto(rec.numero) + " - " + texto(rec.descricao))
    }
  }
  percorrer (Dados.contabilidade.v1.pagamentosVinculosLiquidacoes.busca(criterio: "pagamento.id in ($lista)", campos: "pagamento(id), liquidacao(id)")) { vl ->
    idl = vl.liquidacao?.id
    se (idl) {
      liqDoPag[idl] = (liqDoPag[idl] ?: []) + [vl.pagamento.id]
    }
  }
}
lotes(liqDoPag.keySet()).each { lote ->
  percorrer (Dados.contabilidade.v1.comprovantesLiquidacoes.busca(criterio: "liquidacao.id in (${lote.join(', ')})",
      campos: "liquidacao(id), comprovanteVinculo(comprovante(numero, serie, tipo(descricao)))")) { cl ->
    nota = textoComprovante(cl.comprovanteVinculo)
    se (nota) {
      liqDoPag[cl.liquidacao.id].each { idp -> pags[idp].notas << nota }
    }
  }
}

// 2. Despesas extras pagas (baixa) no período
camposDe = "id, valor, numeroCadastro(numero), exercicio(ano), credor(nome), baixa(data, numeroDocumento)"
linhaDespesa = { d, bruto ->
  [tipo: 'Despesa extra', ordemData: d.baixa.data.formatar("yyyyMMdd"), data: d.baixa.data.formatar("dd/MM/yyyy"),
   numero: texto(d.numeroCadastro?.numero) + "/" + texto(d.exercicio?.ano), ordemNumero: d.numeroCadastro?.numero ?: 0,
   empenho: "", fornecedor: texto(d.credor?.nome), documento: texto(d.baixa?.numeroDocumento),
   recursos: [], notas: [], bruto: bruto, anulado: 0]
}
critDe = "baixa.data >= $ini and baixa.data <= $fim"
se (p_entidade) {
  critDe += " and entidade.id = $p_entidade"
}
percorrer (Dados.contabilidade.v1.despesasExtras.busca(criterio: critDe, campos: camposDe)) { d ->
  des[d.id] = linhaDespesa(d, d.valor ?: 0)
}

se (comAnulacoes) {
  critAnD = "anulacao.data >= $ini and anulacao.data <= $fim"
  se (p_entidade) {
    critAnD += " and anulacao.entidade.id = $p_entidade"
  }
  foraDe = [:]
  percorrer (Dados.contabilidade.v1.anulacoes.despesasExtras.busca(criterio: critAnD, campos: "anulacao(valor), despesaExtra(id)")) { a ->
    idd = a.despesaExtra.id
    valorAnD = a.anulacao?.valor ?: 0
    se (des[idd]) {
      des[idd].anulado = des[idd].anulado + valorAnD
    } senao {
      foraDe[idd] = (foraDe[idd] ?: 0) + valorAnD
    }
  }
  lotes(foraDe.keySet()).each { lote ->
    percorrer (Dados.contabilidade.v1.despesasExtras.busca(criterio: "id in (${lote.join(', ')})", campos: camposDe)) { d ->
      // Só entra despesa paga antes do período. Despesa sem baixa (data vazia = ano 1800) anulada é cancelamento, não anulação de pagamento.
      se (dataValida(d.baixa?.data) && d.baixa.data.formatar("yyyy-MM-dd") < ini) {
        l = linhaDespesa(d, 0)
        l.anulado = foraDe[d.id]
        des[d.id] = l
      }
    }
  }
}

lotes(des.keySet()).each { lote ->
  lista = lote.join(', ')
  percorrer (Dados.contabilidade.v1.recursos.despesasExtras.busca(criterio: "despesaExtra.id in ($lista)", campos: "despesaExtra(id), recursoVinculo(recurso(numero, descricao))")) { rd ->
    rec = rd.recursoVinculo?.recurso
    se (rec) {
      des[rd.despesaExtra.id].recursos << (texto(rec.numero) + " - " + texto(rec.descricao))
    }
  }
  percorrer (Dados.contabilidade.v1.comprovantes.despesasExtras.busca(criterio: "despesaExtra.id in ($lista)", campos: "despesaExtra(id), comprovanteVinculo(comprovante(numero, serie, tipo(descricao)))")) { cd ->
    nota = textoComprovante(cd.comprovanteVinculo)
    se (nota) {
      des[cd.despesaExtra.id].notas << nota
    }
  }
}

// 3. Linhas: por grupo, data, tipo e número
nomeAgrupamento = p_agrupar == 'DOCUMENTO' ? 'Documento' : 'Fornecedor'
todas = pags.values().toList() + des.values().toList()
// Ordem do grupo sem acento e sem diferenciar maiúsculas (senão "Ângela" vai para o fim)
semAcento = { s ->
  t = s.toUpperCase()
  [['Á','A'],['À','A'],['Â','A'],['Ã','A'],['Ä','A'],['É','E'],['È','E'],['Ê','E'],['Í','I'],['Ì','I'],['Î','I'],
   ['Ó','O'],['Ò','O'],['Ô','O'],['Õ','O'],['Ö','O'],['Ú','U'],['Ù','U'],['Û','U'],['Ü','U'],['Ç','C'],['Ñ','N']].each { par -> t = t.replace(par[0], par[1]) }
  t
}
todas.each { l ->
  l.grupo = p_agrupar == 'DOCUMENTO' ? (l.documento ?: 'Sem documento') : (l.fornecedor ?: 'Sem fornecedor')
  l.ordemGrupo = semAcento(l.grupo) + "|" + l.grupo
}
todas.sort { a, b -> a.ordemGrupo <=> b.ordemGrupo ?: a.ordemData <=> b.ordemData ?: a.tipo <=> b.tipo ?: a.ordemNumero <=> b.ordemNumero }

todas.each { l ->
  fonte.inserirLinha(
    grupo: l.grupo,
    agrupamento: nomeAgrupamento,
    exibirAnulacoes: comAnulacoes ? 'S' : 'N',
    tipo: l.tipo,
    dataPagamento: l.data,
    numero: l.numero,
    empenho: l.empenho,
    fornecedor: l.fornecedor,
    recurso: l.recursos.unique().join(', '),
    notaFiscal: l.notas.unique().join(', '),
    documento: l.documento,
    valorBruto: l.bruto,
    valorAnulado: l.anulado,
    valorLiquido: l.bruto - l.anulado
  )
}

retornar fonte
// 2026-11-29
