---
demanda: 2026-12-03-porto-real-bloqueios-desbloqueios
veredito: aprovado
conferido_em: 2026-12-03
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Bloqueios e desbloqueios

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Número do bloqueio | coluna `numeroBloqueio` (`bloqueio.id`) | sim |
| 2 | Data bloqueio | coluna `dataBloqueio` (`bloqueio.data`) | sim |
| 3 | Número despesa | coluna `numeroDespesa` (`bloqueio.despesa.numero`) | sim |
| 4 | Número do recurso | coluna `recurso` (`recursoVinculo.recurso.numero` com máscara) | sim |
| 5 | Dotação | coluna `dotacao` (organograma.função.subfunção.programa.ação.natureza) | sim |
| 6 | Descrição do bloqueio | coluna `descricao` (`bloqueio.finalidade`) | sim |
| 7 | Valor bloqueado | coluna `valorBloqueado` (`recursoVinculo.valor`) | sim |
| 8 | Valor desbloqueado | coluna `valorDesbloqueado` (soma dos desbloqueios do bloqueio no recurso, até a data final) | sim |
| 9 | Saldo | coluna `saldo` (bloqueado − desbloqueado) | sim |
| 10 | Opção de agrupador por organograma | parâmetro `p_agrupar` + grupo "Organograma" com subtotal | sim |
| 11 | Filtro entidade | `p_entidade` (lista múltipla de entidades da base, consolida) | sim |
| 12 | Filtro exercício | `p_exercicio` (`bloqueio.exercicio.ano`) | sim |
| 13 | Filtro número da despesa | `p_despesa` Caracter, números por vírgula (`bloqueio.despesa.numero in (...)`); a lista dinâmica não buscava pelo número | sim |
| 14 | Filtro número do recurso (lista múltipla) | `p_recurso` (`recursoVinculo.recurso.numero in (...)`), busca pela descrição ou pelo número sem pontos | sim |
| 15 | Filtro natureza da despesa (lista múltipla, "começa com") | `p_natureza` lista múltipla indefinida, digitada sem máscara, `?` coringa (`natureza.numero like 'valor%'`). Até a rodada 3 era lista dinâmica com prefixo pela máscara | sim (confirmado pelo técnico em 2026-12-04; sem rodada de totais) |
| 16 | Ordem: data, número do bloqueio | ordenação na fonte (organograma quando agrupado, data, nº do bloqueio, recurso) | sim |
| 17 | Período (decisão com o técnico) | `p_dataInicial` / `p_dataFinal` sobre a data do bloqueio; data final também limita os desbloqueios | sim |
| 18 | Somente bloqueios com saldo (ajuste de 2026-12-04) | `p_somenteSaldo` (Sim/Não, padrão Não); com Sim, a fonte filtra `saldo > 0` antes de ordenar | não conferido com totais |

## Totais

Rodada 1: exercício 2026, sem outros filtros.

| Medida | Relatório (agrupado e sem agrupar) | Consulta independente | Diferença |
|---|---|---|---|
| Número de registros | 216 | 216 linhas (213 bloqueios) | 0 |
| Total bloqueado | 76.564.198,82 | 76.564.198,82 | 0 |
| Total desbloqueado | 73.376.416,14 | 73.376.416,14 | 0 |
| Saldo | 3.187.782,68 | 3.187.782,68 | 0 |

Rodada 2: exercício 2026, data final 30/06/2026, natureza começando com 3.3.90.39.

| Medida | Relatório (agrupado e sem agrupar) | Consulta independente | Diferença |
|---|---|---|---|
| Número de registros | 50 | 50 | 0 |
| Total bloqueado | 28.371.713,99 | 28.371.713,99 | 0 |
| Total desbloqueado | 21.586.042,39 | 21.586.042,39 | 0 |
| Saldo | 6.785.671,60 | 6.785.671,60 | 0 |

Rodada 3 (2026-12-04, depois do ajuste das buscas): exercício 2026, despesa digitada `236, 69` e recurso achado digitando `1500` (1.500.0000.0000). A conferência escolheu sozinha as 2 despesas com mais linhas e o recurso mais comum nelas.

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Número de registros | 9 | 9 (9 bloqueios, 6 desbloqueios) | 0 |
| Total bloqueado | 3.717.250,25 | 3.717.250,25 | 0 |
| Total desbloqueado | 3.506.478,82 | 3.506.478,82 | 0 |
| Saldo | 210.771,43 | 210.771,43 | 0 |

Consulta independente: `[AGENTE] Conferência - contabil` (script 9391999, versão 4; versão 6 na rodada 3), https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/68/script/9391999. Rota usada: soma direta de `recursos.bloqueios` e `recursos.desbloqueios`, sem a chave bloqueio|recurso da fonte. Na rodada 2, data e natureza foram filtradas em memória (comparação de texto), não no critério. O código está em `conferencia.groovy`.

Ajuste de 2026-12-04 (tarde): **sem rodada de totais**. O agente não executou o relatório depois deste ajuste. A natureza no novo formato foi testada e confirmada pelo técnico. O filtro "Somente bloqueios com saldo" não foi executado. Com o padrão Não, ele não muda nada em relação às rodadas acima. Antes do merge, vale rodar a conferência com `p_somenteSaldo = Sim` (o total de linhas deve bater com as linhas de saldo > 0 da consulta independente) e com uma natureza digitada (ex.: `339039`, comparando com a rodada 2).

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Contexto | PREFEITURA MUNICIPAL DE PORTO REAL |
| Entidades | em branco (todas as entidades da base) |
| Exercício | 2025 (sem bloqueios: o PDF sai sem páginas) e 2026 |
| Data inicial | em branco |
| Data final | em branco; 30/06/2026 |
| Agrupar por organograma | Sim; Não |
| Natureza da despesa | em branco; 3.3.90.39.00.00.00.00 |
| Número da despesa | em branco; `236, 69` (texto) |
| Número do recurso | em branco; 1.500.0000.0000 (achado digitando `1500`) |

## Execuções

- Fonte `[AGENTE] Fonte - Bloqueios e desbloqueios` publicada em 2026-12-04 com os ajustes da tarde (o `fonte.groovy` desta pasta é igual, linha a linha, à versão publicada). Versão 6, das rodadas 1 a 3: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/68/script/9391765, Concluído
- Relatório `[AGENTE] Bloqueios e desbloqueios` versão 5: https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/68/relatorio/3192699, Concluído

## Observações para o técnico

- Na base de Porto Real só há bloqueios em 2026. Com exercício 2025, o relatório não tem linhas e o PDF sai em branco.
- "Número do bloqueio" é o `id` do bloqueio, porque a fonte não tem um campo de número. Confira se é o número que aparece na tela de bloqueios do Contábil.
- Número da despesa virou campo de texto: o usuário digita os números separados por vírgula (ex.: `24, 25`). A lista da plataforma não buscava pelo número digitado.
- Número do recurso: digite o número sem os pontos (`1704`) ou parte da descrição.
- A linha "Filtros" do cabeçalho mostrava as listas como JSON (`[{"valor":...,"descricao":...}]`). O jrxml agora limpa isso e mostra só a descrição.
- Sem data final, o desbloqueado soma todos os desbloqueios do exercício.
