---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: tributos
tipo: script_leitura
recebido_em: 2026-12-17
tecnico: gabriel.maia
---

# Receitas diversas atreladas a débitos e dívidas de mais de uma pessoa

## Pedido do técnico (texto original)

> Faz um script na Custom que verifique receitas diversas que estejam atreladas a débitos e dívidas de mais
> de uma pessoa, exemplo: receita diversa 1 em um débito da pessoa id 3 e em uma dívida da pessoa id 9, e
> traga uma planilha de Excel com id da receita diversa, id do débito ou dívida, nome e código da pessoa.
> Execute em Porto Real para teste.

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Receitas diversas ligadas a mais de uma pessoa, juntando débitos e dívidas | filtro | pessoas distintas pelo id do contribuinte |
| 2 | Id da receita diversa | coluna | |
| 3 | Id do débito ou da dívida | coluna | com uma coluna Tipo, para saber qual dos dois é |
| 4 | Código da pessoa | coluna | |
| 5 | Nome da pessoa | coluna | |
| 6 | Planilha de Excel | formato | `.xls` |
| 7 | Executar em Porto Real | teste | |

## Decisões sobre ambiguidades

- Duas pessoas só entre débitos, ou só entre dívidas, conta? → decisão do agente: sim, "mais de uma pessoa" vale para o conjunto.
- Quais linhas mostrar? → todos os débitos e dívidas das receitas diversas encontradas, para comparar as pessoas.
- Situação → decisão do agente: entram todas, inclusive pagas e canceladas.
- Parâmetro `idReceitaDiversa` (opcional) → acrescentado para verificar uma só.
