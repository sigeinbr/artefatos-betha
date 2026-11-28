---
data: '2026-11-27'
sistema: contratos
status: validada
origem: 2026-11-27-itatiaia-saldo-por-contrato
tags: [saldo, contratacao, itens, aditivos, solicitacao-fornecimento]
---

# Saldo do contrato: some pelos itens e movimentos, não pelos totais da contratação

**Descoberta:** numa base real (598 contratações de um ano), os totais já somados em `Dados.contratos.v1.contratacoes` divergem dos movimentos:
- `valorOriginal` vem 0 em adesões e desatualizado em atas (40 contratos ≠ soma de `itens.valorTotal`);
- `valorAditivos` aparece dobrado (2× a soma dos itens do aditivo) e o `valorAditivo` do cabeçalho do aditivo pode vir 0 com itens preenchidos;
- `valorSolFornec` diverge da soma das SF em 50 contratos.

**O que bate (conferido):**
- contratado = Σ `contratacoes.itens.valorTotal` (= quantidade × valor unitário);
- aditivado = Σ `contratacoes.aditivos.itens.valorTotal` = Σ `itens.vlAditivo` (com as exceções por tipo de aditivo em `2026-11-27-alteracoes-por-tipo-de-aditivo.md`);
- solicitado líquido = Σ `solicitacoesFornecimento.vlTotalSolFornec` (já desconta anulações; SF anulada vem com 0) = Σ itens da SF (`valorTotal`, bruto) − Σ `anulacao.itens.vlAnulado`;
- entregue = Σ `solicitacoesFornecimento.recebimentos.valorTotal` = Σ `solicitacoesFornecimento.itens.valorTotalRecebimento`.

**Posição numa data:** os campos somados (`vlAditivo`, `vlSolFornec`, `valorTotalRecebimento`) não têm data. Para o saldo numa data final, some os movimentos com data: `aditivo.dataAditivo`, `solicitacaoFornecimento.dataSolicitacao`, `anulacoes.dataAnulacao`, recebimento `dataDefinitiva` (ou `dataProvisoria`). Data vazia vem com ano 1800.
