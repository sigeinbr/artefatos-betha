---
demanda: 2026-11-27-porto-real-balancete-por-almoxarifado
veredito: aprovado
conferido_em: '2026-11-27'
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Balancete por almoxarifado (teste)

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Almoxarifado | coluna `almoxarifado` (`movimentoAlmoxarifado.almoxarifado.descricao`), uma linha por almoxarifado | sim |
| 2 | Saldo anterior (R$) | coluna `saldoAnterior`: entradas − saídas com data antes da data inicial | sim |
| 3 | Entradas (R$) | coluna `entradas`: `valorTotalMovimento` das entradas no período | sim |
| 4 | Saídas (R$) | coluna `saidas`: `valorTotalMovimento` das saídas no período | sim |
| 5 | Saldo atual (R$) | coluna `saldoAtual` = anterior + entradas − saídas | sim |
| 6 | Data inicial e data final (obrigatórias) | `p_dataInicial`, `p_dataFinal` | sim |
| 7 | Entidade (opcional) | `p_entidade`, lista de entidades da Suíte | sim |
| 8 | Almoxarifados (opcional, vários, só da entidade) | `p_almoxarifado`, lista múltipla com filtro avançado por `entidade.id` | sim |
| 9 | Grupo por entidade, com subtotal | grupo "Entidade" | sim |
| 10 | Total geral | rodapé "Total geral" | sim |
| 11 | Ordenação por entidade e almoxarifado | ordenação na fonte | sim |
| — | "Semelhante ao Balancete por Código Contábil" | mesmas colunas (saldo anterior, entradas, saídas, saldo) e mesma fonte (`movimentoAlmoxarifado`); sem quantidades e sem os filtros extras, por decisão do técnico/agente | parcial (decisão registrada) |

## Totais (2025, sem filtros)

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Almoxarifados (grupos) | 8 | 8 | 0 |
| Saldo anterior | 145.054,32 | 145.054,32 | 0 |
| Entradas | 17.301.529,94 | 17.301.529,94 | 0 |
| Saídas | 17.186.835,65 | 17.186.835,65 | 0 |
| Saldo atual | 259.748,61 | 259.748,61 | 0 |
| Prefeitura + 2 almoxarifados (anterior / entradas / saídas / atual) | 81.116,76 / 1.044.727,75 / 952.814,49 / 173.030,02 | grupos 2904/8101 + 2904/8102: os mesmos | 0 |

Consulta independente: `[AGENTE] Conferência - almoxarifado` (script 9390402), versão 4. Rota: soma das **notas** (`entradaMaterial` e `saidaMaterial`, `valorTotalItens`, só `FINALIZADA`) por `entidade.id/almoxarifado.id`, em vez do `movimentoAlmoxarifado`. As entradas também batem com o total do relatório de entradas da demanda anterior (17.301.529,94). Movimentos que o filtro de situação deixaria de fora até 31/12/2025: 0.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Contexto | PREFEITURA MUNICIPAL DE PORTO REAL |
| Data inicial / final | 01/01/2025 a 31/12/2025 |
| Entidade / Almoxarifados | vazios (1ª execução); Prefeitura + "Almoxarifado Prefeitura de Porto Real" e "[ATÉ 31/12/2025] Almoxarifado Prefeitura de Porto Real" (2ª execução) |

## Execuções

- Fonte `[AGENTE] Fonte - Balancete por almoxarifado` (script 9390479), versão 2: Concluído (4,6 s).
- Relatório `[AGENTE] Balancete por almoxarifado` (relatório 3192182), versão 2: Concluído sem filtros (1 página) e com filtros (1 página).
- Com a entidade escolhida, a lista de almoxarifados mostrou só os 7 da Prefeitura.
- 2026-11-27: títulos sem o município. Fonte na versão 3 (só a 1ª linha de comentário trocada) e relatório na versão 3 (só o título trocado).

## Observações para o técnico

- **Só valores em R$**: a linha por almoxarifado não traz quantidades (somariam unidades diferentes).
- **Saldo anterior** só aparece na Câmara (63.937,56) e na Prefeitura (81.116,76): nos fundos, os almoxarifados começaram em 2025.
- **Saldos de centavos negativos ou residuais** (ex.: Saúde −0,22; Ação Social 0,07) vêm do próprio movimento: as notas dão o mesmo valor.
- **Filtros** no cabeçalho saem em JSON para listas, como nos outros relatórios.
