---
cliente: Prefeitura Municipal de Itaguaí
entidade: PREFEITURA MUNICIPAL DE ITAGUAI
sistema: folha
tipo: relatorio
recebido_em: 2026-12-16
tecnico: neemiasfer
---

# Coluna de observação do afastamento no relatório Relação de Afastamentos - PMI

Movidesk 71513 (Folha de Pagamento, Suporte).

## Pedido do cliente (texto original)

> Solicito a inclusão de coluna contendo a observação do afastamento no relatório Relação de "Afastamentos - PMI".

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Mostrar a observação do afastamento em cada linha | coluna | campo `observacao` do esquema da fonte (vem de `Dados.pessoal.v2.afastamentos`, campo `observacao`); o técnico já tinha incluído na fonte |
| 2 | Não mudar filtros, quebras nem ordem do relatório | — | só layout |

## Decisões sobre ambiguidades

- O link do técnico aponta para o `[AGENTE] Relação de Afastamentos - PMI` na entidade de Itaguaí (não na Custom). Pergunta: copiar para a Custom ou editar lá? → o técnico mandou **editar em Itaguaí**.
- Larguras: a página já usava as 802 px. A coluna Observação ficou com 202 px e as outras foram reduzidas (Código 60, Nome 150, Início 70, Fim 70, Quantidade 70, Tipo 120, Dias 60).
