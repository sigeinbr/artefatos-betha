---
demanda: 2026-12-15-porto-real-levantamento-geral-divida
veredito: aprovado
conferido_em: 2026-12-17
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Levantamento Geral da Dívida

## Requisitos × entrega

| # | Requisito | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | Título "Levantamento Geral da Dívida" | cabeçalho (com `[AGENTE]` até o técnico renomear) | sim |
| 2 | Data inicial e final obrigatórias | parâmetros `p_dataInicial` e `p_dataFinal` | sim |
| 3 | Separar por competência (opcional) | parâmetro `p_separar`, grupo `Bloco` | sim |
| 4 | Separar por crédito tributário (opcional) | parâmetro `p_separar`, grupo `Bloco` | sim |
| 5 | Total inscrito | linha "Total inscrito em dívida" | sim |
| 6 | Total pago em dívidas | linha "Total pago em dívidas (sem parcelamento)" | sim |
| 7 | Total pago em parcelamento | linha "Total de dívida pago em parcelamento" | sim |
| 8 | Total prescrito | linha "Total de dívida prescrita" | sim, mas sem dado real para testar |
| 9 | Total cancelado | linhas "Total de dívida cancelada" e "Total de inscrições estornadas" | sim |
| 10 | Principal, correção, juros, multa e total | colunas | sim |

## Totais (01/01/2026 a 30/11/2026)

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Inscrito (1.628 dívidas) | 21.187.162,15 | 21.187.162,15 | 0,00 |
| Pago sem parcelamento | 329.723,29 | 329.723,29 | 0,00 |
| Pago em parcelamento (total) | 586.584,27 | | |
| Fora do total do parcelamento ("Parcela paga") | 47.128,22 | | |
| Soma das duas linhas acima | 633.712,49 | 633.712,49 | 0,00 |
| Prescrita | 0,00 | 0,00 | 0,00 |
| Cancelada (5 dívidas) | 1.337,23 | 760,32 | 576,91 (explicada abaixo) |
| Inscrições estornadas (59) | 80.986,81 | 80.986,81 | 0,00 |

Consulta independente: `[AGENTE] Conferência - tributos`, versão 20 (https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9391555), código em `conferencia.groovy`. Rota: inscrito por `dividas.receitas`; cancelamento, prescrição e estorno por `dividas.movimentacoes`; pagamentos mês a mês e de novo por crédito da dívida (a fonte agrupa pelo crédito do pagamento). Créditos divergentes: 0 de 8 na dívida direta e 0 de 9 no parcelamento.

**Diferença da cancelada:** uma das 5 dívidas tem o movimento de cancelamento gravado com saldo 0, mas a dívida está Cancelada com 576,91 de saldo. O relatório usa o saldo da dívida.

## Erro achado e corrigido

A versão 2 da fonte filtrava os pagamentos por `NORMAL` e `INDEVIDO` e deixava de fora os do tipo "Parcela paga" (47.128,22 no parcelamento). A versão 3 passou a ler o tipo de cada linha e somou os demais no total. Na versão 4, por decisão do técnico, eles saem do total e aparecem numa linha própria, "Fora do total".

## Parâmetros testados

| Separar por | Fonte | Resultado |
|---|---|---|
| Competência e crédito tributário | versão 4 (a atual) | Concluído, 14 páginas |
| Só crédito tributário | versão 2 | Concluído, 3 páginas |
| Só competência | versão 2 | Concluído, 3 páginas |
| Em branco | versão 2 | Concluído, 1 página |

Os três últimos modos não foram executados de novo com a versão 4; as mudanças foram só na leitura e na soma dos pagamentos.

## Execuções

- Fonte `[AGENTE] Fonte - Levantamento Geral da Dívida` versão 4: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9394377, Concluído
- Relatório `[AGENTE] Levantamento Geral da Dívida` versão 3: https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/relatorio/3193568, Concluído

## Observações para o técnico

- Os pagamentos "Parcela paga" não entram no total pago em parcelamento. O valor fica visível na linha "Fora do total".
- A base de Porto Real não tem dívida prescrita: a linha sai zerada e a regra (`dataPrescricao` no período e situação Prescrita) não foi testada com valor.
- No parcelamento só entra o que tem dívida de origem. Débitos do exercício parcelados e taxas do acordo ficam fora.
- O inscrito não inclui as inscrições estornadas, que têm linha própria.
