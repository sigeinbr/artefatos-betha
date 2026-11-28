// [AGENTE] Conferência - contratos  (reescrito a cada demanda; só leitura)
// Demanda: 2026-11-27-itatiaia-saldo-por-contrato (conferência 1)
// Rota independente da fonte: campos já somados no item do contrato e no item da SF, sem corte de data.
// Por isso o período vai até hoje (2026-11-27): assim a fonte também soma todos os movimentos.
// Também conta, por critério (não por código), os vigentes na data final e se o banco tem casos que a fonte trata sem dado de teste.
ini = '2025-01-01'
fim = '2026-11-27'
base = "situacao != 'CANCELADO' and (tipoInstrumento.exigeTermo = true or tipoInstrumento.classificacao = 'ATA')"
crit = "dataAssinatura >= $ini and dataAssinatura <= $fim and " + base
ids = Dados.contratos.v1.contratacoes.busca(criterio: crit, campos: "id").collect { it.id }
tCont = 0; tAdit = 0; tSol = 0; tEnt = 0
ids.collate(100).each { lote ->
  lista = lote.join(', ')
  Dados.contratos.v1.contratacoes.itens.busca(criterio: "contratacao.id in ($lista)", campos: "valorTotal, vlAditivo, vlSolFornec").each { i ->
    tCont += (i.valorTotal ?: 0); tAdit += (i.vlAditivo ?: 0); tSol += (i.vlSolFornec ?: 0)
  }
  Dados.contratos.v1.solicitacoesFornecimento.itens.busca(criterio: "solicitacaoFornecimento.contratacao.id in ($lista)", campos: "valorTotalRecebimento").each { si ->
    tEnt += (si.valorTotalRecebimento ?: 0)
  }
}
// Vigentes em 2025 (data final 2025-12-31), pelo critério dos exemplos (prorrogação vale quando existe)
f25 = '2025-12-31'
crit25 = "dataAssinatura >= 2025-01-01 and dataAssinatura <= $f25 and " + base
n25 = Dados.contratos.v1.contratacoes.busca(criterio: crit25, campos: "id").size()
vig25 = Dados.contratos.v1.contratacoes.busca(criterio: crit25 + " and situacao = 'EXECUCAO' and ((dataNovaVigenciaFinal is null and dataFimVigencia >= $f25) or dataNovaVigenciaFinal >= $f25)", campos: "id").size()
// Casos sem dado de teste no período: existem em algum lugar do banco?
nApo = Dados.contratos.v1.contratacoes.apostilamentos.itens.busca(criterio: "valorDiferencaItem > 0", campos: "id").size()
nSup = Dados.contratos.v1.contratacoes.aditivos.busca(criterio: "tipoAditivo.classificacao in ('SUPRESSAO', 'PRAZO_SUPRESSAO')", campos: "id").size()
nRea = Dados.contratos.v1.contratacoes.aditivos.busca(criterio: "tipoAditivo.classificacao = 'REAJUSTE'", campos: "id").size()
nRep = Dados.contratos.v1.solicitacoesFornecimento.busca(criterio: "repactuacao = true", campos: "id").size()
r = { v -> Numeros.arredonda(v, 2) }
suspender("CONF1 ate=${fim} contratos=${ids.size()} contratado=${r(tCont)} alteracoes=${r(tAdit)} solicitado=${r(tSol)} entregue=${r(tEnt)} | 2025: contratos=${n25} vigentes=${vig25} | banco: apostilamentosComDiferenca=${nApo} supressoes=${nSup} reajustes=${nRea} sfRepactuacao=${nRep}")
// 2026-11-27
