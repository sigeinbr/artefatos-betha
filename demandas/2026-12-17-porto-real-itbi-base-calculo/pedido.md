---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: tributos
tipo: relatorio
recebido_em: 2026-12-17
tecnico: gabriel.maia
---

# Listagem de ITBI (v2): base de cálculo, entrada e financiado

## Pedido do cliente (texto original)

> Peço que inclua no relatório a base de calculo do ITBI. O valor à vista e quando financiado, destacar o valor financiado e o valor da entrada. Pode retirar a coluna de "% Vendedor", "% Vendido" e "Cartório".

Complemento do técnico: data de transferência que vier 01/01/1800 deve sair em branco.

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Base de cálculo do ITBI | coluna | `compra.vlDeclarado` |
| 2 | Valor à vista | coluna | `compra.vlVendaAVista`, quando não há financiamento |
| 3 | Valor da entrada, quando financiado | coluna | `compra.vlVendaAVista`, quando `vlFinanciado > 0` |
| 4 | Valor financiado | coluna | `compra.vlFinanciado`, quando maior que zero |
| 5 | Retirar "% Vendedor", "% Vendido" e "Cartório" | layout | |
| 6 | Data de transferência 01/01/1800 em branco | coluna | tratada na fonte |

## Decisões sobre ambiguidades

- Qual relatório? → "Listagem de ITBI (v2)" (relatório 3193153, fonte 9393308), da demanda `2026-12-10-porto-real-itbi-filtro-bairro`. Já foi renomeado, então o ajuste foi feito em cópia `[AGENTE]`.
- "Base de cálculo" → valor declarado (agente). Conferido nos 241 ITBIs de 2026: o ITBI é a soma de à vista e financiado pelas suas alíquotas, e nos 13 em que à vista + financiado difere do declarado, o ITBI é a alíquota sobre o **declarado**.
- "Destacar" → colunas próprias, em negrito (agente). Em ITBI financiado, "Valor à Vista" fica vazia e o valor aparece em "Valor da Entrada"; sem financiamento, é o contrário.
