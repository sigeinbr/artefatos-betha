---
cliente: Prefeitura de Engenheiro Paulo de Frontin
entidade: PREFEITURA MUNICIPAL DE ENGENHEIRO PAULO FRONTIN
sistema: tributos
tipo: relatorio
recebido_em: 2026-12-03
tecnico: elieltf
---

# Extrato do contribuinte com indicação de parcela complementar

## Pedido do cliente (texto original)

> Cliente solicita um modelo de extrato do contribuinte que demonstre a descrição que as parcelas são complementares, conforme aparece no sistema tributos.

Print anexado: tela do contribuinte > Financeiro > Parcelamentos, com parcelas de um parcelamento marcadas com a etiqueta "Parcela complementar".

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Manter o extrato que o cliente já usa ("[PMEPF] Extrato do Contribuinte V.2") | layout | mesmos parâmetros, colunas, quebras e totais |
| 2 | Coluna "Tipo" na linha de cada parcela: Complementar ou Normal | coluna | mesmo critério da etiqueta "Parcela complementar" do Tributos |

## Decisões sobre ambiguidades

- Cliente/entidade? → PM Frontin = PREFEITURA MUNICIPAL DE ENGENHEIRO PAULO FRONTIN.
- Modelo base? → "[PMEPF] Extrato do Contribuinte V.2". O técnico o copiou para a Custom (relatório 3192661, fonte 9391682), e o agente fez as cópias `[AGENTE]` a partir dele.
- Como mostrar a parcela complementar? → coluna própria.
- O que é "parcela complementar"? → campo `parcelaGeradaPorDiferencaPagamento = SIM` de `parcelamentos.parcelas` (confirmado no parcelamento do print). Em débitos, o equivalente é `porDiferenca = SIM` (decisão do agente; o [PMEPF] já marcava esses débitos com "*" e a legenda "Parcela gerada pela diferença de pagamento").
