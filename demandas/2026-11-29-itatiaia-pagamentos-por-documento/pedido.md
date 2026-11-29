---
cliente: Prefeitura de Itatiaia (teste)
entidade: PREFEITURA MUNICIPAL DE ITATIAIA
sistema: tesouraria
tipo: relatorio
recebido_em: '2026-11-29'
tecnico: elieltf
---

# Pagamentos por documento (teste)

## Pedido do cliente (texto original)

> Relatório no Tesouraria que traga os pagamentos por documentos.
> Parâmetros: data início, data final, entidade, agrupar por fornecedor/documento.
> Colunas: data do pagamento, número, empenho, fornecedor, recurso, documento, valor.

Modelos: `exemplos/tesouraria/relacao-de-pagamentos-da-tesouraria-rj` (pagamentos de empenho e de despesa extra no período, com `baixa.numeroDocumento`), `exemplos/tesouraria/nota-de-pagamento-de-despesa-extra-rj` (comprovantes e recursos da despesa extra) e `exemplos/tesouraria/nota-de-pagamento-de-empenho-rj` (recursos do pagamento).

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Data do pagamento | coluna | data do pagamento (empenho) ou da baixa (despesa extra) |
| 2 | Número | coluna | número do pagamento / da despesa extra, com o ano |
| 3 | Empenho | coluna | número/ano do empenho pago; vazio na despesa extra |
| 4 | Fornecedor | coluna | credor |
| 5 | Recurso | coluna | número e descrição do recurso; mais de um recurso sai junto, separado por vírgula |
| 6 | Nota fiscal | coluna | comprovantes da liquidação paga (empenho) ou da despesa extra |
| 7 | Documento da baixa | coluna | `baixa.numeroDocumento` |
| 8 | Valor bruto | coluna | valor pago |
| 9 | Valor anulado | coluna | anulações dentro do período |
| 10 | Valor líquido | coluna | bruto − anulado |
| 11 | Data início e data final | filtro obrigatório | data do pagamento e data da anulação |
| 12 | Entidade | filtro opcional | vazio = todas as entidades do contexto |
| 13 | Agrupar por | parâmetro (Fornecedor / Documento) | grupo com subtotal |
| 14 | Exibir anulações | parâmetro (Sim / Não) | Não = só o valor pago, sem colunas nem linhas de anulação |
| 15 | Total geral | total | soma das colunas de valor |

## Decisões sobre ambiguidades

- Entidade de teste → PREFEITURA MUNICIPAL DE ITATIAIA (técnico).
- "Documento" → são dois campos: a nota fiscal da liquidação e o documento da baixa (técnico). O agrupamento "Documento" usa o documento da baixa, que junta os pagamentos feitos num mesmo cheque, transferência ou ordem bancária (agente).
- Tipos → pagamentos de empenho (exercício e restos a pagar) e de despesa extra (técnico).
- Anulações → três colunas: bruto, anulado e líquido. Anulação no período de um pagamento de fora do período sai numa linha com bruto 0 e líquido negativo; pagamento pago e anulado no período sai com líquido zero. Parâmetro "Exibir anulações" (técnico).
- Exibir anulações = Não → mostra só o valor pago no período, sem as colunas de anulado e líquido e sem as linhas só de anulação (agente).
- Recurso → uma linha por pagamento; vários recursos saem juntos na mesma célula (agente).
- Ordem → dentro do grupo, data do pagamento e número (agente).
