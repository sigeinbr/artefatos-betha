---
cliente: Prefeitura Municipal de Itaguaí
entidade: PREFEITURA MUNICIPAL DE ITAGUAI
sistema: contabil
tipo: relatorio
recebido_em: 2026-12-15
tecnico: Leonardo
---

# Relação de Resto a Pagar com processo, quebra por exercício e ordenação por empenho

## Pedido do cliente (texto original)

> Relação de Resto a Pagar adicionar uma coluna com número do Processo para cada Empenho.
>
> - que a relação possa ser agrupada por Exercício (o sistema tem agrupamento por data, mas fica mto extensa)
>
> - que a relação de Resto seja ordenada por número de empenho por data (quando abre a relação de Resto estão misturados os exercícios)

## Ponto de partida

Ajuste do relatório padrão Betha "Relação de Resto a Pagar" (`exemplos/contabil/relacao-de-resto-a-pagar`,
fonte "Fonte Dinâmica v2 - Relação de Resto a Pagar", versão 80). Caminho: `operar-studio.copiar` →
`[AGENTE] Relação de Resto a Pagar (ajuste)` e `[AGENTE] Fonte - Relação de Resto a Pagar (ajuste)`.

A fonte já lê `empenho.processoAdministrativo(numeroProcesso, anoProcesso)` em `balanceteRestosDiario`
(linha 679), mas só usa no filtro `p_processo` (linhas 709–715). Ela não sai no esquema.

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Número do processo de cada empenho (`numeroProcesso/anoProcesso`) | coluna | Novo campo `processo` no esquema. `0/0` sai em branco |
| 2 | Agrupar por exercício (ano de origem do resto) | grupo | Nova opção "Exercício" em `p_quebra`/`p_segunda_quebra`/`p_terceira_quebra`, com subtotal por ano. A quebra por data continua existindo |
| 3 | Ordenar por exercício de origem, depois número do empenho | ordenação | Hoje os exercícios saem misturados |
| 4 | Todo o resto do relatório padrão continua igual | — | Parâmetros, colunas e totais da versão Betha |

## Decisões sobre ambiguidades

- "Agrupada por Exercício" → ano de origem do resto (`exercicioOrigem`). Pergunta feita ao técnico sem resposta; adotada a opção padrão, a confirmar na revisão.
- "Ordenada por número de empenho por data" → ano de origem crescente e, dentro dele, número do empenho crescente (no Betha o número cresce com a data dentro do ano). Sem resposta do técnico; opção padrão.
- Origem do processo → `processoAdministrativo` do empenho. Se vier vazio em Itaguaí, conferir campos adicionais (`camposAdicionais.padrao.*`) na execução.

## Situação em 2026-12-15

Feito sem o Studio, porque não havia Chrome conectado à sessão:

- `fonte.groovy`: fonte Betha v80 com o processo, a quebra `QEX` (Exercício) e a ordenação. `classificar.py` → `so_leitura`. **Ainda não executada.**

Falta, com o Chrome do técnico (`operar-studio`):

1. `copiar` "Relação de Resto a Pagar" (Betha) → `[AGENTE] Relação de Resto a Pagar (ajuste)`, e a fonte → `[AGENTE] Fonte - Relação de Resto a Pagar (ajuste)`.
2. Ler a fonte da cópia (Visualizar) e comparar com a v80 do repositório. Se mudou, reaplicar os trechos marcados `[AGENTE]`.
3. Na cópia: incluir a opção `QEX` = "Exercício" em `p_quebra`, `p_segunda_quebra` e `p_terceira_quebra`.
4. Executar a fonte no contexto de PREFEITURA MUNICIPAL DE ITAGUAI até "Concluído". Ver se `processo` vem preenchido; se vier vazio, procurar em `camposAdicionais.padrao.*`.
5. `.jrxml` da cópia: acrescentar o campo `processo` e a coluna "Processo"; retirar `sortField` que contrarie a ordem da fonte.
6. `conferir`: totais por exercício iguais aos do relatório padrão com os mesmos parâmetros, ordem crescente de ano e número.
