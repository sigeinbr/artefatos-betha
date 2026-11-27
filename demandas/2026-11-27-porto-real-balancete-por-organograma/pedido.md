---
cliente: Prefeitura de Porto Real (teste)
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: almoxarifado
tipo: relatorio
recebido_em: '2026-11-27'
tecnico: elieltf
---

# Balancete por organograma (teste)

## Pedido do cliente (texto original)

> Faz um balancete por organograma.

Modelo: o balancete por almoxarifado da demanda `2026-11-27-porto-real-balancete-por-almoxarifado` (mesmas colunas e a mesma fonte, `movimentoAlmoxarifado`), trocando o almoxarifado pelo organograma do movimento.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Organograma (número e descrição) | coluna | uma linha por organograma, somando todos os almoxarifados da entidade |
| 2 | Saldo anterior (R$) | coluna | entradas − saídas antes da data inicial |
| 3 | Entradas (R$) | coluna | no período |
| 4 | Saídas (R$) | coluna | no período |
| 5 | Saldo atual (R$) | coluna | saldo anterior + entradas − saídas |
| 6 | Data inicial e data final | filtro obrigatório | sobre `dataHoraMovimento` |
| 7 | Entidade | filtro opcional | |
| 8 | Almoxarifados | filtro opcional, lista múltipla | só os da entidade escolhida; vazio = todos |
| 9 | Organogramas | filtro opcional, lista múltipla | vazio = todos |
| 10 | Entidade | grupo | subtotal por entidade |
| 11 | Total geral | total | das quatro colunas de valor |
| 12 | Entidade, depois número do organograma | ordenação | |

## Decisões sobre ambiguidades

- Qual organograma → o do movimento (`movimentoAlmoxarifado.organograma`), que fica com o estoque; não o destino das saídas (técnico).
- Agrupamento → só organograma: uma linha por organograma, somando os almoxarifados (técnico).
- Nível → organograma completo, como está no movimento, sem somar níveis (técnico).
- Filtros → período, entidade, almoxarifados e organogramas (técnico).
- Entidade e período de teste → PREFEITURA MUNICIPAL DE PORTO REAL, 2025 (técnico, como no balancete anterior).
- Como no balancete por almoxarifado: só valores em R$, só notas `FINALIZADA`, `valorTotalMovimento`, linhas com tudo zerado não aparecem, grupo por entidade (decisão do agente).
- Movimento sem organograma (almoxarifado que não controla por organograma) → linha "Sem organograma", para o total bater com o balancete por almoxarifado (decisão do agente).
