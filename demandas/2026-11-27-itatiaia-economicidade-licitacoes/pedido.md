---
cliente: Prefeitura de Itatiaia (teste)
entidade: PREFEITURA MUNICIPAL DE ITATIAIA
sistema: compras
tipo: relatorio
recebido_em: '2026-11-27'
tecnico: elieltf
---

# Economicidade de licitações (teste)

## Pedido do cliente (texto original)

> Relatório de economicidade de licitações que traga: data homologação, modalidade, número, ano (modalidade), processo, valor previsto, valor homologado, % redução.
> Parâmetros: entidade, data início*, data final*, modalidade (* obrigatórios).
> Ordenação: data de homologação, processo.
> Opção de agrupar por modalidade.

Modelos: `exemplos/compras/processos-homologados-por-periodo-rj` (parte dos atos de homologação no período) e `exemplos/compras/demonstrativo-de-economicidade` (vencedor por forma de julgamento).

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Data da homologação | coluna | `atosFinais.dhAto` (homologação/adjudicação ou homologação/ratificação) |
| 2 | Modalidade | coluna | `formaContratacao.modalidade.descricao` |
| 3 | Número e ano (da modalidade) | coluna | `formaContratacao.numeroSequencial` / `anoSequencial` |
| 4 | Processo | coluna | `numeroProcesso` / `parametroExercicio.exercicio` |
| 5 | Valor previsto | coluna | conforme o parâmetro "Valor previsto" (req. 12) |
| 6 | Valor homologado | coluna | soma das propostas vencedoras (`VENCEU`/`CREDENCIADO`) |
| 7 | % de redução | coluna | (previsto − homologado) ÷ previsto × 100 |
| 8 | Entidade | filtro opcional | vazio = todas as entidades do contexto |
| 9 | Data inicial e data final | filtro obrigatório | sobre a data da homologação |
| 10 | Modalidade | filtro opcional, lista múltipla | vazio = todas |
| 11 | Agrupar por modalidade (SIM/NÃO) | parâmetro | SIM: grupo por modalidade com subtotal |
| 12 | Valor previsto: itens homologados ou total do processo | parâmetro | pedido do técnico |
| 13 | Total geral | total | previsto, homologado e % |
| 14 | Data de homologação, depois processo | ordenação | com agrupamento: modalidade antes |

## Decisões sobre ambiguidades

- Valor previsto → parâmetro na emissão: "Itens homologados" (soma do estimado `item.total` só dos itens com vencedor) ou "Total do processo" (`valorTotalItens`, inclui itens desertos e fracassados). Vazio = itens homologados (técnico).
- Agrupar por modalidade → parâmetro SIM/NÃO, com subtotal por modalidade; total geral sempre (técnico).
- Entidade e período de teste → o técnico pediu PREFEITURA MUNICIPAL DE RESENDE, que não aparece no contexto do Compras; trocou por PREFEITURA MUNICIPAL DE ITATIAIA (técnico). Período 01/01/2025 a 31/12/2025 (agente).
- Homologação conta os atos `HOMOLOGACAO_E_ADJUDICACAO` e `HOMOLOGACAO_RATIFICACAO`; o filtro de modalidade deixa o usuário tirar dispensas e inexigibilidades (agente).
- Uma linha por processo. Se o processo tiver mais de um ato de homologação no período, vale a data do último (agente).
- % de redução da linha, do subtotal e do total geral é calculado sobre as somas, não é média dos percentuais (agente).
