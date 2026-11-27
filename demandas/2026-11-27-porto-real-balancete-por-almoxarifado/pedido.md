---
cliente: Prefeitura de Porto Real (teste)
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: almoxarifado
tipo: relatorio
recebido_em: '2026-11-27'
tecnico: elieltf
---

# Balancete por almoxarifados (teste)

## Pedido do cliente (texto original)

> Construa um balancete por almoxarifados, semelhante ao "Balancete por Código Contábil".

Modelo: `exemplos/almoxarifado/balancete-por-codigo-contabil/` (relatório 1554184 da Custom). Ele soma o `movimentoAlmoxarifado` de um almoxarifado e mostra saldo anterior, entradas e saídas (quantidade e valor) por conta contábil e material.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Almoxarifado | coluna | uma linha por almoxarifado |
| 2 | Saldo anterior (R$) | coluna | entradas − saídas antes da data inicial |
| 3 | Entradas (R$) | coluna | no período |
| 4 | Saídas (R$) | coluna | no período |
| 5 | Saldo atual (R$) | coluna | saldo anterior + entradas − saídas |
| 6 | Data inicial e data final | filtro obrigatório | sobre `dataHoraMovimento` |
| 7 | Entidade | filtro opcional | |
| 8 | Almoxarifados (`p_almoxarifado`) | filtro opcional, lista múltipla | só os da entidade escolhida; vazio = todos |
| 9 | Entidade | grupo | subtotal por entidade (decisão do agente) |
| 10 | Total geral | total | das quatro colunas de valor |
| 11 | Entidade, depois almoxarifado | ordenação | pelo nome |

## Decisões sobre ambiguidades

- Nível de detalhe → uma linha por almoxarifado (técnico).
- Almoxarifados → vários, opcional, filtrados pela entidade opcional (técnico).
- Filtros do modelo (grupos, tipo de material, inconsistentes) → não; só período e almoxarifados (técnico).
- Entidade e período de teste → PREFEITURA MUNICIPAL DE PORTO REAL, 2025 (técnico).
- Quantidades → fora do relatório: numa linha por almoxarifado, somariam materiais de unidades diferentes (decisão do agente).
- Grupo por entidade → sim, com subtotal, porque sem entidade escolhida vêm prefeitura, câmara e fundos (decisão do agente).
- Situação → só movimentos de entradas e saídas `FINALIZADA`, como nos outros balancetes do sistema (decisão do agente; a conferência mede quantos ficariam de fora).
- Almoxarifado sem saldo anterior, sem movimento e sem saldo atual → não aparece (decisão do agente).
- O relatório usa o "Valor total do movimento" (`valorTotalMovimento`), como o modelo.
