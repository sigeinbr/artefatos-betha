---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: tributos
tipo: relatorio
recebido_em: 2026-12-15
tecnico: gabriel.medeiros
---

# Levantamento Geral da Dívida

## Pedido do cliente (texto original)

> Faça um relatório geral de dívidas separado opcionalmente através de parâmetro selecionando se é por competência e/ou crédito tributário, filtro obrigatório de período com data inicial e final, com os montantes separados: total inscrito em dívida nesse período, total pago em dívidas no período, total de dívida pago em parcelamento no período, total de dívida prescrita nesse período, total de dívida CANCELADA nesse período. Chame o relatório de "Levantamento Geral da Dívida".

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Título "Levantamento Geral da Dívida" | layout | na Custom, com o prefixo `[AGENTE] ` |
| 2 | Data inicial e data final obrigatórias | filtro | |
| 3 | Separar por competência (opcional) | grupo | parâmetro "Separar por" |
| 4 | Separar por crédito tributário (opcional) | grupo | parâmetro "Separar por"; os dois podem ser combinados, e sem escolha sai só o total geral |
| 5 | Total inscrito em dívida no período | total | |
| 6 | Total pago em dívidas no período | total | pago direto na dívida, sem parcelamento |
| 7 | Total de dívida pago em parcelamento no período | total | |
| 8 | Total de dívida prescrita no período | total | |
| 9 | Total de dívida cancelada no período | total | |
| 10 | Pagos com principal, correção, juros, multa e total | coluna | |

## Decisões sobre ambiguidades

- Cliente/entidade? → Porto Real (PREFEITURA MUNICIPAL DE PORTO REAL).
- O que é "competência"? → o mês/ano do movimento (inscrição, pagamento, prescrição ou cancelamento), não o ano de origem da dívida.
- Quais valores? → principal e acréscimos: nos pagos, principal, correção, juros e multa separados, mais o total. Inscrito, prescrito e cancelado: valor registrado na dívida, sem recalcular acréscimos.
- O que entra em "cancelada"? → cancelamentos e estornos de inscrição, em linhas separadas.
- Pagamento marcado como "Indevido" entra? → sim, separado do pagamento normal, com os dois valores no relatório.
- Outros tipos de pagamento (achado na conferência: "Parcela paga")? → decisão do técnico em 2026-12-17: não entram no total. Aparecem à parte, na linha "Fora do total do parcelamento (parcela já paga etc.)".
