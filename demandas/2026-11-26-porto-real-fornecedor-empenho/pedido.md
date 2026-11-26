---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: patrimonio
tipo: relatorio
recebido_em: '2026-11-26'
tecnico: elieltf
---

# Relatório de bens incorporados por fornecedor ou por empenho

## Pedido do cliente (texto original)

> Desenvolver relatório por fornecedor ou por empenho, que demonstre o fornecedor, processo, empenho, nota fiscal e valor incorporado.
>
> O relatório de liquidações emitidas não é o suficiente porque no departamento de patrimônio tem casos também de Bens doados que lançamos o Nome do Fornecedor (Doador), número da nota fiscal de Doação e valores [...]. Tem empenhos de Bens Móveis que são empenhados mas não entregues no período [...]. Com o relatório temos por objetivo informar e conferir junto à contabilidade os empenhos e valores entregues no período ou no ano.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Fornecedor (ou doador) | coluna | `bens.fornecedor.pessoa.nome` |
| 2 | Processo | coluna | `bens.numeroAnoProcesso` |
| 3 | Empenho | coluna | `bens.numeroAnoEmpenho` |
| 4 | Nota fiscal (inclusive a de doação) | coluna | `bens.numeroComprovante` (+ tipo de comprovante) |
| 5 | Valor incorporado | coluna + totais | soma de `bens.bemValores.vlAquisicao` |
| 6 | Agrupar por fornecedor **ou** por empenho | parâmetro de agrupamento | `p_agrupamento`: Fornecedor / Empenho |
| 7 | Incluir bens doados, identificando-os | coluna | `bens.tipoAquisicao.descricao` |
| 8 | Período (no período ou no ano) | filtro | `p_dataInicial`/`p_dataFinal` sobre `dataAquisicao` (= entrega/incorporação) |
| 9 | Entidade | filtro | `p_entidade` |
| 10 | Unidade (opcional, como no relatório de teste anterior) | filtro | `p_unidade`, 5 dígitos do organograma |
| 11 | Total por grupo e total geral, com contagem de registros | totais | |

## Decisões sobre ambiguidades

- "por fornecedor ou por empenho" → **um relatório com o parâmetro de agrupamento** (Fornecedor | Empenho). Decisão do técnico em 2026-11-26.
- Período do teste → 01/01/2025 a 31/12/2025. Padrão do agente; o técnico não respondeu.
- Bens doados → entram junto com os comprados, com a coluna "Tipo de aquisição". Padrão do agente; o técnico não respondeu.
- "valor incorporado" → valor de aquisição do bem (`bemValores.vlAquisicao`), conforme `conhecimento/patrimonio/fontes.md`.
