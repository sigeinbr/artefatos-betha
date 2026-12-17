---
demanda: 2026-12-17-porto-real-receita-diversa-varias-pessoas
veredito: aprovado
conferido_em: 2026-12-17
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: receitas diversas com mais de uma pessoa

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Receitas diversas atreladas a débitos e dívidas de mais de uma pessoa | agrupamento por `idReceitaDiversa`, só com 2 ou mais pessoas distintas | sim |
| 2 | Id da receita diversa | coluna `Id receita diversa` | sim |
| 3 | Id do débito ou dívida | colunas `Tipo` e `Id débito/dívida` | sim |
| 4 | Nome e código da pessoa | colunas `Código da pessoa` e `Nome da pessoa` | sim |
| 5 | Planilha de Excel | `receitas_diversas_mais_de_uma_pessoa.xls` (tabela HTML) | sim |
| 6 | Executar em Porto Real | versão 2, Concluído em 4 min 05 s | sim |

## Totais

| Medida | Lógica do script | Consulta independente | Diferença |
|---|---|---|---|
| Débitos e dívidas lidos | 515.153 | 515.153 | 0 |
| Receitas diversas lidas | 109.108 | 109.108 | 0 |
| Receitas diversas com mais de uma pessoa | 1.102 | 1.102 | 0 |
| Linhas da planilha | 377.410 | 377.410 | 0 |
| Linhas sem nome da pessoa | 0 | — | — |

Consulta independente: `[AGENTE] Conferência - tributos` versão 31 (`conferencia.groovy`). Rota usada: id decrescente, dívidas antes dos débitos e contagem em mapas.
Os números da coluna "Lógica do script" vêm da mesma lógica repetida na conferência. O arquivo da planilha não foi baixado nem aberto pelo agente.

Das 1.102 receitas diversas, todas têm pessoas diferentes entre os próprios débitos, e só 1 tem pessoas diferentes entre as dívidas.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| idReceitaDiversa | vazio (todas) |

## Execuções

- Script versão 2: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9395039, Concluído
- Conferência versão 31: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9391555

## Observações para o técnico

- O técnico renomeou o script (tirou o `[AGENTE]`) durante a conferência. O agente não o edita mais.
- A versão 1, com uma busca única, passou de 37 minutos e foi cancelada. A versão 2 lê em blocos.
- Entram débitos e dívidas em qualquer situação.
- A planilha é grande (377 mil linhas). O Excel avisa que o formato não corresponde à extensão: é esperado.
