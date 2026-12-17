---
cliente: Prefeitura Municipal de Itaguaí
entidade: PREFEITURA MUNICIPAL DE ITAGUAI
sistema: folha
tipo: relatorio
recebido_em: 2026-12-17
tecnico: neemiasfer
---

# Afastamentos por falta com unidade divergente do tipo (dias x horas)

Urgente.

## Pedido do cliente (texto original)

> Relatório de afastamento por faltas. O tipo de afastamento tem 2 descrições: FALTA (EM DIAS) e FALTA (EM HORAS). Quero saber, entre uma data inicial e final, quais tiveram esse lançamento. Preciso identificar quem está com a classificação errada: o afastamento pode ter sido lançado como DIAS e classificado como faltas em horas, ou o inverso.
> Filtro: decorrente = 'FALTAS' e tipoAfastamento.classificacao = 'FALTA'. Mostrar também se foi abonado (sim/não) e quando, e a competência de desconto. Parâmetro de seleção avançada, além dos filtros. Mostrar matricula.id para facilitar a conferência do técnico.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Período inicial e final | filtro | `inicioAfastamento` dentro do período |
| 2 | Só `decorrente = 'FALTAS'` e `tipoAfastamento.classificacao = 'FALTA'` | filtro | fixo no critério |
| 3 | Só os tipos FALTA (EM DIAS) e FALTA (EM HORAS) | filtro | por descrição do tipo |
| 4 | Seleção avançada | parâmetro | passa em `parametros: [selecaoAvancada: ...]` |
| 5 | Indicar divergência entre o tipo e a unidade do lançamento | coluna "Situação" | OK / DIVERGENTE |
| 6 | Somente divergentes (Sim/Não) | parâmetro `p_somenteDivergentes` | pedido do técnico; padrão Não |
| 6b | Somente abonadas (Sim/Não) | parâmetro `p_somenteAbonadas` | pedido do técnico no meio da demanda; padrão Não |
| 6c | Selecionar matrículas (matricula.id) | parâmetro `matriculas` (lista múltipla de matrículas, número / nome) | pedido do técnico; vazio = todas |
| 7 | Abonado (sim/não), competência do abono, quantidade abonada | colunas | `abonar`, `competenciaAbono`, `quantidadeAbono` |
| 8 | Competência de desconto e se desconta | colunas | `competenciaDesconto`, `descontar` |
| 9 | matricula.id, matrícula, nome | colunas | |
| 10 | Início, fim, quantidade, unidade, quantidade em dias, tipo, classificação, decorrente | colunas | |

## Decisões sobre ambiguidades

- "Classificação errada": entendido como divergência entre a descrição do tipo (EM DIAS / EM HORAS) e a `unidade` do lançamento. Valor de `classificacao` e de `unidade` a confirmar na execução. → decisão do agente (técnico com urgência); revisar se a regra for outra.
- Cliente e entidade: o técnico informou "PREFEITURA DE ITAGUAI" (o nome exato é conferido no Studio).
- Período: início do afastamento dentro do intervalo (como "Afastamentos que percorrem" não foi pedido).
- Somente divergentes: parâmetro Sim/Não, escolhido pelo técnico (padrão Não = mostra todos, com a coluna Situação).
