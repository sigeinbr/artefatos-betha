---
demanda: 2026-11-27-porto-real-balancete-por-organograma
veredito: aprovado
conferido_em: '2026-11-27'
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Balancete por organograma (teste)

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Organograma (número e descrição) | coluna `organograma` (`movimentoAlmoxarifado.organograma`, "número - descrição"), uma linha por organograma somando os almoxarifados | sim |
| 2 | Saldo anterior (R$) | coluna `saldoAnterior`: entradas − saídas com data antes da data inicial | sim |
| 3 | Entradas (R$) | coluna `entradas`: `valorTotalMovimento` das entradas no período | sim |
| 4 | Saídas (R$) | coluna `saidas`: `valorTotalMovimento` das saídas no período | sim |
| 5 | Saldo atual (R$) | coluna `saldoAtual` = anterior + entradas − saídas | sim |
| 6 | Data inicial e data final (obrigatórias) | `p_dataInicial`, `p_dataFinal` | sim |
| 7 | Entidade (opcional) | `p_entidade`, lista de entidades da Suíte | sim |
| 8 | Almoxarifados (opcional, vários, só da entidade) | `p_almoxarifado`, lista múltipla com filtro avançado por `entidade.id` | sim |
| 9 | Organogramas (opcional, vários) | `p_organograma`, lista múltipla da fonte `organogramas` do Compras (valor `id`, descrição `numero` + `descricao`) | sim |
| 10 | Grupo por entidade, com subtotal | grupo "Entidade" | sim |
| 11 | Total geral | rodapé "Total geral" | sim |
| 12 | Ordenação por entidade e número do organograma | ordenação na fonte | sim |

## Totais (2025, sem filtros)

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Organogramas (grupos entidade/organograma) | 21 | 21 | 0 |
| Saldo anterior | 145.054,32 | 145.054,32 | 0 |
| Entradas | 17.301.529,94 | 17.301.529,94 | 0 |
| Saídas | 17.186.835,65 | 17.186.835,65 | 0 |
| Saldo atual | 259.748,61 | 259.748,61 | 0 |
| Prefeitura + organogramas 0109000000 e 0120000000 (anterior / entradas / saídas / atual) | 0,00 / 898.892,76 / 904.273,40 / −5.380,64 | grupos 2904/2815264 + 2904/2815259: os mesmos | 0 |

Consulta independente: `[AGENTE] Conferência - almoxarifado` (script 9390402), versão 5. Rota: soma das **notas** (`entradaMaterial` e `saidaMaterial`, `valorTotalItens`, só `FINALIZADA`) por `entidade.id/organograma.id` da nota, em vez do `movimentoAlmoxarifado`. Os quatro totais também são iguais aos do balancete por almoxarifado da demanda anterior.

Diagnóstico do movimento até 31/12/2025: 11.518 movimentos, **0 sem organograma** e **0 com organograma diferente do da nota** (entrada ou saída).

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Contexto | PREFEITURA MUNICIPAL DE PORTO REAL |
| Data inicial / final | 01/01/2025 a 31/12/2025 |
| Entidade / Almoxarifados / Organogramas | vazios (1ª execução); Prefeitura + organogramas 0109000000 (Obras) e 0120000000 (Desenv. Rural) (2ª execução) |

## Execuções

- Fonte `[AGENTE] Fonte - Balancete por organograma` (script 9390535, cópia da fonte do balancete por almoxarifado), versão 2: Concluído.
- Relatório `[AGENTE] Balancete por organograma` (relatório 3192204), versão 2: Concluído sem filtros (1 página) e com filtros (1 página).
- Os ids da lista de organogramas (fonte do Compras) são os mesmos do `movimentoAlmoxarifado.organograma` (ex.: 2815264 = 0109000000).

## Observações para o técnico

- **Saldos negativos por organograma (importante):** nesta base, as entradas da Prefeitura ficam quase todas no organograma 0100100001 (Prefeitura) e as saídas são lançadas com o organograma de quem recebe (as secretarias). O estoque não é controlado por organograma, então o "saldo atual" de cada secretaria sai negativo (ex.: Administração −15.279,61) e o da Prefeitura positivo. A soma da entidade está certa; por linha, o relatório mostra "entrou neste organograma × saiu para este organograma".
- **Organogramas de outra entidade:** a Prefeitura tem movimentos com o organograma da Câmara (0901000001, saldo anterior 81.116,76) e do Fundo de Educação (1100100001, saída 1.432,00); o Fundo de Assistência tem um com o organograma da Comunicação. Vêm assim do cadastro das notas.
- **Lista de organogramas:** mostra todos os organogramas do banco (todas as configurações e níveis), sem filtro por entidade; só os organogramas usados nos movimentos dão resultado.
- **Filtros** no cabeçalho saem em JSON para listas, como nos outros relatórios.
