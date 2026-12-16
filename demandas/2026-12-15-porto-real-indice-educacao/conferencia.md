---
demanda: 2026-12-15-porto-real-indice-educacao
veredito: aprovado
conferido_em: '2026-12-15'
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Índice de aplicação em educação (MDE)

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | Receita | coluna `receitaImpostos` (L3) | sim |
| 2 | Empenhados | coluna `empenhado` (L20 d) | sim |
| 3 | Liquidados | coluna `liquidado` (L20 e) | sim |
| 4 | Pagos | coluna `pago` (L20 f) | sim |
| 5 | Percentual do índice | coluna `percentual` (L29) | sim |
| 6 | 1º ao 5º bimestre: liquidada | variável `ultimo` falsa (mês até 10) | sim |
| 7 | 6º bimestre: empenhada, menos os restos sem disponibilidade | `ultimo` verdadeira (mês 11 ou 12) e L26 | sim |
| 8 | Mesmas regras do Anexo 08 | memória do cálculo L22 a L29 | sim |
| 9 | Mais rápido que o Anexo 08 | 21 s contra 1min25s na mesma data | sim |

## Totais

Relatório × `componente_rreo_anexo8_2026_rj` (consolidado). Diferença zero em todas as linhas.

| Linha | 04/2026 | 10/2026 | 12/2026 (parcial) | 12/2025 | Diferença |
|---|---|---|---|---|---|
| L3 receita | 51.979.589,00 | 136.718.648,35 | 159.438.098,97 | 190.788.964,54 | 0,00 |
| L20 d empenhado | 23.514.659,71 | 27.060.035,52 | 26.184.820,47 | 27.396.196,91 | 0,00 |
| L20 e liquidado | 5.648.858,38 | 12.862.774,66 | 15.335.076,87 | 24.940.147,56 | 0,00 |
| L20 f pago | 5.421.164,51 | 12.634.645,16 | 14.862.432,92 | 24.380.897,43 | 0,00 |
| L22 | 5.648.858,38 | 12.862.774,66 | 26.184.820,47 | 27.396.196,91 | 0,00 |
| L23 | 8.912.472,32 | 21.123.835,89 | 24.434.810,43 | 30.008.256,83 | 0,00 |
| L24 | 366.477,22 | 0,00 | 0,00 | 0,00 | 0,00 |
| L25 | 0,00 | 0,00 | 0,00 | 0,00 | 0,00 |
| L26 | 0,00 | 0,00 | 1.828.208,68 | 2.456.049,35 | 0,00 |
| L27 | 1.047.000,00 | 1.047.000,00 | 1.047.000,00 | 0,00 | 0,00 |
| L28 | 13.147.853,48 | 32.939.610,55 | 47.744.422,22 | 54.948.404,39 | 0,00 |
| L29 índice | 25,29 | 24,09 | 29,95 | 28,80 | 0,00 |

Consulta: `[AGENTE] Conferência - contabil` (script 9391999), versões 7 (10/2026) e 8 (demais). Rota: executa o próprio componente do Anexo 08 e lê o resultado; a fonte nova não usa esse componente.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Data final | 30/04/2026, 31/10/2026, 15/11/2026, 31/12/2026, 31/12/2025 |
| Entidades | vazio (consolidado); Prefeitura + Fundo de Educação em 15/11 e 31/10/2026 |

## Execuções

- Fonte `[AGENTE] Fonte - Índice de aplicação em educação (MDE)` versão 1: script 9394375, Concluído
- Relatório `[AGENTE] Índice de aplicação em educação (MDE)` versão 3: relatório 3193566, Concluído (a versão 3 só mudou a linha "Filtros"; os totais foram comparados na versão 2, com a mesma fonte)

## Observações para o técnico

- **Novembro** usa a regra do 6º bimestre (pedido). O Anexo 08 emitido por mês ainda usaria a liquidada em novembro, então os dois não batem nesse mês. Novembro executou, mas sem comparação com o anexo.
- A apuração é mensal, como no anexo: uma data no meio do mês considera o mês inteiro.
- Regras do componente de 2026 aplicadas a qualquer exercício. 12/2025 foi comparado com o componente de 2026, não com o Anexo 08 de 2025.
- Sem caso com valor para testar: L25 diferente de zero, superávit informado à mão, consórcio de educação e base em ano de implantação.
- Consórcio: o componente do anexo usa a subfunção da última despesa lida, e não a do consórcio (a variável `subfuncao` não é atualizada no laço). Esta fonte usa a do consórcio. Pode haver diferença em quem tem prestação de contas de consórcio na educação.
