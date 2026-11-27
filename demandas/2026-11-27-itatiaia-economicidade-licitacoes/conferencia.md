---
demanda: 2026-11-27-itatiaia-economicidade-licitacoes
veredito: aprovado
conferido_em: '2026-11-27'
entidade_contexto: PREFEITURA MUNICIPAL DE ITATIAIA
---

# Conferência: Economicidade de licitações (teste)

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Data homologação | coluna `dataHomologacao` (`atosFinais.dhAto`, último ato do período) | sim |
| 2 | Modalidade | coluna `modalidade` (`formaContratacao.modalidade.descricao`) | sim |
| 3 | Número, ano (modalidade) | coluna `numeroAnoModalidade` (`numeroSequencial/anoSequencial`) | sim |
| 4 | Processo | coluna `processo` (`numeroProcesso/exercicio`) | sim |
| 5 | Valor previsto | coluna `valorPrevisto`, conforme o parâmetro "Valor previsto" | sim |
| 6 | Valor homologado | coluna `valorHomologado`: propostas vencedoras por forma de julgamento | sim |
| 7 | % redução | coluna `percentualReducao`; no subtotal e no total, calculado sobre as somas | sim |
| 8 | Entidade (opcional) | `p_entidade`, lista de entidades da Suíte | sim |
| 9 | Data início e data final (obrigatórias) | `p_dataInicial`, `p_dataFinal` sobre a data da homologação | sim |
| 10 | Modalidade (opcional) | `p_modalidade`, lista múltipla da fonte `modalidadesLicitacao` (valor `id`) | sim |
| 11 | Opção de agrupar por modalidade | `p_agrupar` (Não/Sim): grupo com subtotal | sim |
| 12 | Valor previsto como parâmetro (técnico) | `p_previsto`: Itens homologados / Total do processo | sim |
| 13 | Total geral | rodapé "Total geral" | sim |
| 14 | Ordenação: data de homologação, processo | ordenação na fonte (com agrupamento, modalidade antes) | sim |

## Totais (homologações de 2025, sem filtros)

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Processos | 298 | 298 | 0 |
| Valor previsto, itens homologados | 3.492.758.197,19 | 3.492.278.539,49 + 479.657,70 (ajuste do global) = 3.492.758.197,19 | 0 |
| Valor homologado | 134.875.962,14 | 134.528.897,95 + 347.064,19 (ajuste do global) = 134.875.962,14 | 0 |
| Valor previsto, total do processo | 3.497.072.032,32 | 3.497.072.032,32 (soma de `valorTotalItens`) | 0 |
| Filtro Concorrência + agrupado: processos / homologado | 12 / 17.904.083,32 | grupo Concorrência da execução sem filtro: 12 / 17.904.083,32 | 0 |

Consulta independente: `[AGENTE] Conferência - compras` (script 9390596).
- **Versão 2** (`conferencia.groovy`):
  - item e global pela proposta com `participanteClassificacao` VENCEU/CREDENCIADO;
  - lote por `lotes.itens` e pelo vencedor de cada lote por `lote.id`;
  - o previsto de cada item conta uma vez.
- **Versão 3** (`conferencia-lote.groovy`): no lote, o caminho da fonte (número do lote no item) e o da conferência (`lotes.itens`) dão o mesmo valor nos 42 processos: 15.636.429,53.
- **Versão 4** (`conferencia-global.groovy`): explica a diferença.
  - No julgamento global, a classificação VENCEU fica numa só linha de proposta do vencedor, mas ele vence todos os itens.
  - Em 9 dos 33 processos globais, a rota pela classificação perde itens: 347.064,19 de homologado e 479.657,70 de previsto.
  - A fonte segue o vencedor de `processosAdministrativoGlobal` e soma todos os itens dele, como faz o `demonstrativo-de-economicidade` da Betha. Por isso a fonte está certa.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Contexto | PREFEITURA MUNICIPAL DE ITATIAIA (a de Resende, pedida pelo técnico, não aparece no contexto do Compras) |
| Data inicial / final | 01/01/2025 a 31/12/2025 |
| Valor previsto | Itens homologados (execuções 1, 2 e 4); Total do processo (execução 3) |
| Agrupar por modalidade | Sim (execuções 1 e 4); Não (2 e 3) |
| Modalidades | vazio; Concorrência (execução 4) |

## Execuções

- Fonte `[AGENTE] Fonte - Economicidade de licitações` (script 9390595):
  - **versão 1**: Concluído;
  - **versão 2**: corrige o previsto, que contava duas vezes um item com mais de um vencedor (4 processos).
- Relatório `[AGENTE] Economicidade de licitações` (relatório 3192226), versão 2, quatro execuções, todas Concluído:
  - 7 páginas agrupado;
  - 6 páginas sem grupo;
  - 6 páginas com Total do processo;
  - 1 página filtrado.

## Observações para o técnico

- **Previstos fora da realidade no cadastro.** Dois processos de Concorrência têm valor estimado de 2,3 bilhões e 1,03 bilhão, iguais ao total do próprio processo. Homologados por 1,8 milhão e 985 mil, puxam o % geral para 96%. Vale o cliente revisar o estimado desses processos.
- **Processos sem valor estimado.** Quatro processos (por item) não têm valor estimado. Saem com previsto 0,00 e % 0,00, e o homologado aparece normalmente.
- **% negativo.** Quando o homologado passa do previsto, o % sai negativo (ex.: −1.703,69 num pregão). Isso vem do dado.
- **Forma especial (desconto ou taxa).** 11 processos usam desconto ou taxa. Neles, o valor da proposta é o que está gravado em `valorTotal`. Não houve pedido de tratamento à parte.
- **Dispensas e inexigibilidades.** Entram, porque têm ato de homologação/ratificação. Para tirar, filtre as modalidades.
- **Filtros no cabeçalho.** Listas saem em JSON, como nos outros relatórios.
