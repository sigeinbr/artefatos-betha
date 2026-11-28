// [AGENTE] Conferência - contratos  (reescrito a cada demanda; só leitura)
// Demanda: 2026-11-27-itatiaia-saldo-por-contrato (exploração 1)
// Objetivo: entender como os campos já somados da contratação (valorOriginal, valorAditivos, valorSolFornec)
// se relacionam com os movimentos (aditivos, apostilamentos, SF, anulações, recebimentos). Assinatura em 2025.
ini = '2025-01-01'
fim = '2025-12-31'
cont = [:]
porTipo = [:]
percorrer (Dados.contratos.v1.contratacoes.busca(
    criterio: "dataAssinatura >= $ini and dataAssinatura <= $fim",
    campos: "id, numeroTermo, ano, numeroAtaRegistroPreco, anoAtaRegistroPreco, situacao, valorOriginal, valorAditivos, valorSolFornec, tipoInstrumento(classificacao, exigeTermo), entidade(id)")) { c ->
  k = "${c.tipoInstrumento?.classificacao}/${c.tipoInstrumento?.exigeTermo}/${c.situacao}/e${c.entidade?.id}".toString()
  porTipo[k] = (porTipo[k] ?: 0) + 1
  cont[c.id] = [orig: c.valorOriginal ?: 0, adit: c.valorAditivos ?: 0, sf: c.valorSolFornec ?: 0,
                cls: "" + c.tipoInstrumento?.classificacao, termo: "${c.numeroTermo}/${c.ano}", ata: "${c.numeroAtaRegistroPreco}/${c.anoAtaRegistroPreco}",
                itTot: 0, itAdit: 0, itSf: 0, acr: 0, sup: 0, reaj: 0, outros: 0, apo: 0, sfTot: 0, sfRep: 0, anu: 0, rec: 0, recRep: 0, sfiTot: 0, sfiAnu: 0, sfiRec: 0]
}
ids = cont.keySet().toList()
msgs = []
porCls = [:]
ids.collate(100).each { lote ->
  lista = lote.join(', ')
  percorrer (Dados.contratos.v1.contratacoes.itens.busca(criterio: "contratacao.id in ($lista)",
      campos: "valorTotal, vlAditivo, vlSolFornec, contratacao(id)")) { i ->
    c = cont[i.contratacao.id]
    c.itTot += (i.valorTotal ?: 0); c.itAdit += (i.vlAditivo ?: 0); c.itSf += (i.vlSolFornec ?: 0)
  }
  percorrer (Dados.contratos.v1.contratacoes.aditivos.busca(criterio: "contratacao.id in ($lista)",
      campos: "valorAditivo, dataAditivo, tipoAditivo(classificacao), contratacao(id)")) { a ->
    c = cont[a.contratacao.id]
    cl = "" + a.tipoAditivo?.classificacao
    v = a.valorAditivo ?: 0
    porCls[cl] = (porCls[cl] ?: [n: 0, v: 0])
    porCls[cl].n += 1; porCls[cl].v += v
    se (cl in ['ACRESCIMO', 'PRAZO_ACRESCIMO']) { c.acr += v }
    se (cl in ['SUPRESSAO', 'PRAZO_SUPRESSAO']) { c.sup += v }
    se (cl == 'REAJUSTE') { c.reaj += v }
    se (!(cl in ['ACRESCIMO', 'PRAZO_ACRESCIMO', 'SUPRESSAO', 'PRAZO_SUPRESSAO', 'REAJUSTE'])) { c.outros += v }
  }
  tentar {
    percorrer (Dados.contratos.v1.contratacoes.apostilamentos.itens.busca(criterio: "apostilamento.contratacao.id in ($lista)",
        campos: "valorDiferencaItem, valorTotalItem, apostilamento(tipoApostilamento(classificacao), contratacao(id))")) { p ->
      cont[p.apostilamento.contratacao.id].apo += (p.valorDiferencaItem ?: 0)
    }
  } tratar { msgs << "apostilamentos: ${excecao}" }
  percorrer (Dados.contratos.v1.solicitacoesFornecimento.busca(criterio: "contratacao.id in ($lista)",
      campos: "vlTotalSolFornec, situacao, repactuacao, contratacao(id)")) { s ->
    c = cont[s.contratacao.id]
    c.sfTot += (s.vlTotalSolFornec ?: 0)
    se (s.repactuacao) { c.sfRep += (s.vlTotalSolFornec ?: 0) }
    ks = "SF_" + s.situacao
    porCls[ks] = (porCls[ks] ?: [n: 0, v: 0]); porCls[ks].n += 1; porCls[ks].v += (s.vlTotalSolFornec ?: 0)
  }
  percorrer (Dados.contratos.v1.solicitacoesFornecimento.itens.busca(criterio: "solicitacaoFornecimento.contratacao.id in ($lista)",
      campos: "valorTotal, valorTotalAnulado, valorTotalRecebimento, solicitacaoFornecimento(contratacao(id))")) { si ->
    c = cont[si.solicitacaoFornecimento.contratacao.id]
    c.sfiTot += (si.valorTotal ?: 0); c.sfiAnu += (si.valorTotalAnulado ?: 0); c.sfiRec += (si.valorTotalRecebimento ?: 0)
  }
  contDaAnul = [:]
  percorrer (Dados.contratos.v1.solicitacoesFornecimento.anulacoes.busca(criterio: "solicitacaoFornecimento.contratacao.id in ($lista)",
      campos: "id, dataAnulacao, solicitacaoFornecimento(contratacao(id))")) { an ->
    contDaAnul[an.id] = an.solicitacaoFornecimento.contratacao.id
  }
  contDaAnul.keySet().toList().collate(100).each { la ->
    percorrer (Dados.contratos.v1.anulacao.itens.busca(criterio: "anulacao.id in (${la.join(', ')})", campos: "vlAnulado, anulacao(id)")) { n ->
      cont[contDaAnul[n.anulacao.id]].anu += (n.vlAnulado ?: 0)
    }
  }
  percorrer (Dados.contratos.v1.solicitacoesFornecimento.recebimentos.busca(criterio: "solicitacaoFornecimento.contratacao.id in ($lista)",
      campos: "valorTotal, dataProvisoria, dataDefinitiva, solicitacaoFornecimento(repactuacao, contratacao(id))")) { r ->
    c = cont[r.solicitacaoFornecimento.contratacao.id]
    c.rec += (r.valorTotal ?: 0)
    se (r.solicitacaoFornecimento.repactuacao) { c.recRep += (r.valorTotal ?: 0) }
    kr = (r.dataDefinitiva ? "REC_def" : "REC_semDef")
    porCls[kr] = (porCls[kr] ?: [n: 0, v: 0]); porCls[kr].n += 1; porCls[kr].v += (r.valorTotal ?: 0)
  }
}
dif = { a, b -> Math.abs((a ?: 0) - (b ?: 0)) > 0.01 }
t = [orig: 0, adit: 0, sf: 0, itTot: 0, itAdit: 0, itSf: 0, acr: 0, sup: 0, reaj: 0, apo: 0, sfTot: 0, sfRep: 0, anu: 0, sfiTot: 0, sfiAnu: 0, sfiRec: 0, rec: 0, recRep: 0]
n = [origXit: 0, aditXacrMenosSup: 0, aditXacrMaisSup: 0, aditXacrMenosSupMaisReaj: 0, aditXitAdit: 0, sfXsfTotMenosAnu: 0, sfXsfTot: 0, sfXitSf: 0, anuXsfiAnu: 0, recXsfiRec: 0, ataTermo0: 0]
exAdit = []
cont.each { id, c ->
  t.keySet().each { kk -> t[kk] += c[kk] }
  se (dif(c.orig, c.itTot)) { n.origXit += 1 }
  se (dif(c.adit, c.acr - c.sup)) { n.aditXacrMenosSup += 1; se (exAdit.size() < 3) { exAdit << "${id}:adit=${c.adit} acr=${c.acr} sup=${c.sup} reaj=${c.reaj} itAdit=${c.itAdit}" } }
  se (dif(c.adit, c.acr + c.sup)) { n.aditXacrMaisSup += 1 }
  se (dif(c.adit, c.acr - c.sup + c.reaj)) { n.aditXacrMenosSupMaisReaj += 1 }
  se (dif(c.adit, c.itAdit)) { n.aditXitAdit += 1 }
  se (dif(c.sf, c.sfTot - c.anu)) { n.sfXsfTotMenosAnu += 1 }
  se (dif(c.sf, c.sfTot)) { n.sfXsfTot += 1 }
  se (dif(c.sf, c.itSf)) { n.sfXitSf += 1 }
  se (dif(c.anu, c.sfiAnu)) { n.anuXsfiAnu += 1 }
  se (dif(c.rec, c.sfiRec)) { n.recXsfiRec += 1 }
  se (c.cls == 'ATA' && c.termo == '0/0') { n.ataTermo0 += 1 }
}
// exploração 3: contratado (valorOriginal x itens) e itens dos aditivos
exO = []
cont.findAll { id, c -> dif(c.orig, c.itTot) }.keySet().take(3).each { idc ->
  qv = 0; qo = 0; nIt = 0
  Dados.contratos.v1.contratacoes.itens.busca(criterio: "contratacao.id = $idc", campos: "quantidade, valorUnitarioPercentual, valorUnitarioOriginal, qtdAditivo").each { it ->
    qv += (it.quantidade ?: 0) * (it.valorUnitarioPercentual ?: 0); qo += (it.quantidade ?: 0) * (it.valorUnitarioOriginal ?: 0); nIt += 1
  }
  exO << "${idc} ${cont[idc].cls} orig=${cont[idc].orig} itTot=${cont[idc].itTot} qxv=${Numeros.arredonda(qv, 2)} qxo=${Numeros.arredonda(qo, 2)} itAdit=${cont[idc].itAdit} nIt=${nIt}"
}
adIt = 0
ids.collate(100).each { lote ->
  Dados.contratos.v1.contratacoes.aditivos.itens.busca(criterio: "aditivo.contratacao.id in (${lote.join(', ')})", campos: "valorTotal").each { adIt += (it.valorTotal ?: 0) }
}
clsOrig = [:]
cont.findAll { id, c -> dif(c.orig, c.itTot) }.each { id, c -> clsOrig[c.cls] = (clsOrig[c.cls] ?: 0) + 1 }
suspender("EXPL3 adItensTotal=${Numeros.arredonda(adIt, 2)} itAdit=${Numeros.arredonda(t.itAdit, 2)} origXitPorTipo=${clsOrig} exO=${exO}")
// 2026-11-27
