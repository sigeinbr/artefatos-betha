---
demanda: 2026-12-17-porto-real-itbi-base-calculo
veredito: aprovado
conferido_em: 2026-12-17
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Listagem de ITBI (v2) com base de cálculo, entrada e financiado

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Base de cálculo do ITBI | coluna "Base de Cálculo" (`valorDeclarado`) | sim |
| 2 | Valor à vista | coluna "Valor à Vista" (`valorAVista`, sem financiamento) | sim |
| 3 | Valor da entrada, quando financiado | coluna "Valor da Entrada" (`valorAVista`, com financiamento) | sim |
| 4 | Valor financiado | coluna "Valor Financiado" (`valorFinanciado`) | sim |
| 5 | Retirar "% Vendedor", "% Vendido" e "Cartório" | fora do .jrxml; nenhum desses títulos no PDF | sim |
| 6 | Data 01/01/1800 em branco | `dataTransferencia` na fonte; nenhuma data de 1800 no PDF | sim |

## Totais

| Medida | Relatório (61 páginas) | Consulta independente | Diferença |
|---|---|---|---|
| ITBIs | 241 | 241 | 0 |
| Base de cálculo | 64.011.063,67 | 64.011.063,67 | 0 |
| À vista + entrada | 49.626.934,17 + 4.537.637,57 = 54.164.571,74 | 54.164.571,74 | 0 |
| Financiado | 9.193.362,43 (41 ITBIs) | 9.193.362,43 (41 ITBIs) | 0 |
| Valor ITBI | 1.142.320,77 | 1.142.320,77 | 0 |
| Datas de transferência impressas | 69 | 241 − 172 sem data = 69 | 0 |

Os totais do relatório foram somados do texto do PDF, por coluna, em memória. A consulta independente (`conferencia.groovy`, `[AGENTE] Conferência - tributos`, versão 23) soma direto em `transferenciasImoveis.compra` pelo ano, sem passar pelos itens. A versão 24 listou só os 13 ITBIs fora da regra à vista + financiado = declarado.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Ano de Cadastro | 2026 |

Os demais filtros não foram testados de novo: código e mapeamento não mudaram.

## Execuções

- Fonte `[AGENTE] Fonte - Listagem de ITBI (v2) (ajuste)` (script 9394981): https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9394981
- Relatório `[AGENTE] Listagem de ITBI (v2) (ajuste)` (relatório 3193775), versão 2, Concluído em 38,4 s: https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/relatorio/3193775

## Observações para o técnico

- Em 13 ITBIs de 2026, todos sem financiamento, o à vista é menor que a base de cálculo, e o imposto foi cobrado sobre a base. O relatório mostra o que está gravado no sistema.
- **Defeito que já existia e não foi corrigido (fora do pedido):** a fonte não limpa o `comentario` entre um ITBI e outro. ITBI sem comentário repete o do anterior.
