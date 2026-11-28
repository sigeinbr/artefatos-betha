// [AGENTE] Fonte - Saldo por contrato
// Uma linha por contrato (formal ou ata) assinado no período, com a posição na data final:
// contratado (itens), alterações (itens dos aditivos e apostilamentos), solicitado (SF menos anulações) e entregue (recebimentos).
// Os totais já somados na contratação (valorOriginal, valorAditivos, valorSolFornec) não são usados: divergem dos movimentos.
esquema = [
  numeroAno: Esquema.caracter,
  dataAssinatura: Esquema.caracter,
  fornecedor: Esquema.caracter,
  valorContratado: Esquema.numero,
  valorAlteracoes: Esquema.numero,
  valorTotal: Esquema.numero,
  valorSolicitado: Esquema.numero,
  valorEntregue: Esquema.numero,
  saldoSolicitar: Esquema.numero,
  saldoEntregar: Esquema.numero
]
fonte = Dados.dinamico.v2.novo(esquema)

// Parâmetros: período obrigatório; entidade, contratos e "apenas vigentes" opcionais
p_entidade    = parametros.p_entidade?.selecionado?.valor
p_dataInicial = parametros.p_dataInicial?.valor
p_dataFinal   = parametros.p_dataFinal?.valor
p_contratos   = parametros.p_contratos?.selecionados?.valor
p_vigentes    = parametros.p_vigentes?.selecionado?.valor ?: 'NAO'

se (!p_dataInicial || !p_dataFinal) {
  suspender('Informe a data inicial e a data final')
}
se (p_dataInicial > p_dataFinal) {
  suspender('A data inicial deve ser menor ou igual à data final')
}

texto = { v -> v != nulo ? ("" + v).trim() : "" }
// Data vazia vem com ano 1800
dataValida = { d -> d != nulo && Datas.ano(d) != 1800 }
ateFim = { d -> dataValida(d) && d.formatar("yyyy-MM-dd") <= fim }

ini = p_dataInicial.formatar("yyyy-MM-dd")
fim = p_dataFinal.formatar("yyyy-MM-dd")

// 1. Contratos: formais (exigem termo) e atas; cancelados ficam de fora
criterio = "dataAssinatura >= $ini and dataAssinatura <= $fim and situacao != 'CANCELADO' and (tipoInstrumento.exigeTermo = true or tipoInstrumento.classificacao = 'ATA')"
se (p_entidade ?: falso) {
  criterio += " and entidade.id = $p_entidade"
}
se (p_contratos ?: falso) {
  criterio += " and id in (${p_contratos.join(', ')})"
}
se (p_vigentes == 'SIM') {
  criterio += " and situacao = 'EXECUCAO'"
}

contratos = [:]
camposContratos = "id, sequencial, numeroTermo, ano, numeroAtaRegistroPreco, anoAtaRegistroPreco, dataAssinatura, " +
  "dataFimVigencia, dataNovaVigenciaFinal, fornecedor(pessoa(nome))"
percorrer (Dados.contratos.v1.contratacoes.busca(criterio: criterio, campos: camposContratos)) { c ->
  // Vencimento efetivo: a prorrogação vale quando existe
  venc = dataValida(c.dataNovaVigenciaFinal) ? c.dataNovaVigenciaFinal : c.dataFimVigencia
  se (p_vigentes == 'SIM' && !(dataValida(venc) && venc.formatar("yyyy-MM-dd") >= fim)) {
    continuar()
  }
  termo = c.numeroTermo ?: 0
  ata = texto(c.numeroAtaRegistroPreco)
  numeroAno = termo > 0 ? "${termo}/${c.ano}" : ((ata && ata != '0') ? "${ata}/${texto(c.anoAtaRegistroPreco)}" : "Seq. ${c.sequencial}")
  contratos[c.id] = [
    numeroAno: numeroAno.toString(),
    ordemData: c.dataAssinatura.formatar("yyyyMMdd"),
    data: c.dataAssinatura.formatar("dd/MM/yyyy"),
    ordemNumero: termo,
    sequencial: c.sequencial ?: 0,
    fornecedor: texto(c.fornecedor?.pessoa?.nome),
    contratado: 0, alteracoes: 0, solicitado: 0, entregue: 0
  ]
}

// 2. Movimentos, em lotes de 100 contratos
contratos.keySet().toList().collate(100).each { lote ->
  lista = lote.join(', ')

  // Contratado: itens do contrato (quantidade x valor unitário)
  percorrer (Dados.contratos.v1.contratacoes.itens.busca(criterio: "contratacao.id in ($lista)", campos: "valorTotal, contratacao(id)")) { i ->
    k = contratos[i.contratacao.id]
    k.contratado = k.contratado + (i.valorTotal ?: 0)
  }

  // Alterações: itens dos aditivos até a data final, em ordem de data.
  // Acréscimo e prazo com acréscimo somam; supressão subtrai. Reajuste e reequilíbrio trazem o novo preço e o total
  // da quantidade restante: vale só a diferença, quantidade x (novo preço - preço anterior).
  // Os demais tipos não mudam o valor: prazo, cessão (repete o valor cheio dos itens), outras cláusulas e
  // prazo com supressão (o Contratos não conta no aditivado do item).
  precoAtual = [:]
  percorrer (Dados.contratos.v1.contratacoes.aditivos.itens.busca(criterio: "aditivo.contratacao.id in ($lista)",
      campos: "valorTotal, quantidade, valorItem, contratacaoItem(id, valorUnitarioPercentual), aditivo(dataAditivo, tipoAditivo(classificacao), contratacao(id))",
      ordenacao: "aditivo.dataAditivo asc")) { ai ->
    k = contratos[ai.aditivo.contratacao.id]
    classe = texto(ai.aditivo.tipoAditivo?.classificacao)
    vale = ateFim(ai.aditivo.dataAditivo)
    se (classe in ['REAJUSTE', 'REEQUILIBRIO_FINANCEIRO']) {
      idItem = ai.contratacaoItem?.id
      anterior = precoAtual[idItem] ?: (ai.contratacaoItem?.valorUnitarioPercentual ?: 0)
      precoAtual[idItem] = ai.valorItem ?: anterior
      se (vale) {
        k.alteracoes = k.alteracoes + (ai.quantidade ?: 0) * ((ai.valorItem ?: anterior) - anterior)
      }
    } senao {
      se (vale && classe in ['ACRESCIMO', 'PRAZO_ACRESCIMO']) {
        k.alteracoes = k.alteracoes + (ai.valorTotal ?: 0)
      }
      se (vale && classe == 'SUPRESSAO') {
        k.alteracoes = k.alteracoes - (ai.valorTotal ?: 0)
      }
    }
  }

  // Alterações: diferença dos apostilamentos (reajuste de preço) até a data final
  percorrer (Dados.contratos.v1.contratacoes.apostilamentos.itens.busca(criterio: "apostilamento.contratacao.id in ($lista)",
      campos: "valorDiferencaItem, apostilamento(dataApostilamento, contratacao(id))")) { pi ->
    se (ateFim(pi.apostilamento.dataApostilamento)) {
      k = contratos[pi.apostilamento.contratacao.id]
      k.alteracoes = k.alteracoes + (pi.valorDiferencaItem ?: 0)
    }
  }

  // Solicitado: itens das SF até a data final (valor bruto; as anulações saem abaixo). SF de repactuação não conta.
  percorrer (Dados.contratos.v1.solicitacoesFornecimento.itens.busca(criterio: "solicitacaoFornecimento.contratacao.id in ($lista)",
      campos: "valorTotal, solicitacaoFornecimento(dataSolicitacao, repactuacao, contratacao(id))")) { si ->
    sf = si.solicitacaoFornecimento
    se (!sf.repactuacao && ateFim(sf.dataSolicitacao)) {
      k = contratos[sf.contratacao.id]
      k.solicitado = k.solicitado + (si.valorTotal ?: 0)
    }
  }

  // Anulações de SF até a data final
  contratoDaAnulacao = [:]
  percorrer (Dados.contratos.v1.solicitacoesFornecimento.anulacoes.busca(criterio: "solicitacaoFornecimento.contratacao.id in ($lista)",
      campos: "id, dataAnulacao, solicitacaoFornecimento(repactuacao, contratacao(id))")) { an ->
    se (!an.solicitacaoFornecimento.repactuacao && ateFim(an.dataAnulacao)) {
      contratoDaAnulacao[an.id] = an.solicitacaoFornecimento.contratacao.id
    }
  }
  contratoDaAnulacao.keySet().toList().collate(100).each { la ->
    percorrer (Dados.contratos.v1.anulacao.itens.busca(criterio: "anulacao.id in (${la.join(', ')})", campos: "vlAnulado, anulacao(id)")) { ni ->
      k = contratos[contratoDaAnulacao[ni.anulacao.id]]
      k.solicitado = k.solicitado - (ni.vlAnulado ?: 0)
    }
  }

  // Entregue: recebimentos até a data final (data definitiva; sem ela, a provisória)
  percorrer (Dados.contratos.v1.solicitacoesFornecimento.recebimentos.busca(criterio: "solicitacaoFornecimento.contratacao.id in ($lista)",
      campos: "valorTotal, dataProvisoria, dataDefinitiva, solicitacaoFornecimento(repactuacao, contratacao(id))")) { r ->
    quando = dataValida(r.dataDefinitiva) ? r.dataDefinitiva : r.dataProvisoria
    se (!r.solicitacaoFornecimento.repactuacao && ateFim(quando)) {
      k = contratos[r.solicitacaoFornecimento.contratacao.id]
      k.entregue = k.entregue + (r.valorTotal ?: 0)
    }
  }
}

// 3. Linhas: ordem por data de assinatura e número
linhas = contratos.values().toList()
linhas.sort { a, b -> a.ordemData <=> b.ordemData ?: a.ordemNumero <=> b.ordemNumero ?: a.sequencial <=> b.sequencial }

linhas.each { l ->
  total = l.contratado + l.alteracoes
  fonte.inserirLinha(
    numeroAno: l.numeroAno,
    dataAssinatura: l.data,
    fornecedor: l.fornecedor,
    valorContratado: l.contratado,
    valorAlteracoes: l.alteracoes,
    valorTotal: total,
    valorSolicitado: l.solicitado,
    valorEntregue: l.entregue,
    saldoSolicitar: total - l.solicitado,
    saldoEntregar: l.solicitado - l.entregue
  )
}

retornar fonte
