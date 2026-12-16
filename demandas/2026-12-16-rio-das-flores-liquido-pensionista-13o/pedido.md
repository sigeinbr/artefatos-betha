---
cliente: Prefeitura de Rio das Flores
entidade: PREFEITURA MUNICIPAL DE RIO DAS FLORES
sistema: folha
tipo: script_leitura
recebido_em: 2026-12-16
tecnico: neemias.fernandes
---

# Relatório de líquido de pensionista: pensionista some no 13º com filtro de banco 104 (ticket 71517)

## Pedido do cliente (texto original)

> Relatório de líquido de pensionista. No 13º há um pensionista que recebe por 1 evento. No mensal (integral), filtrando banco 001 ou 104, o pensionista sai. No 13º (integral), filtrando banco 001 sai, mas filtrando banco 104 não sai. Verificar o problema.

Diagnóstico feito só por leitura do código e por logs de execução enviados pelo técnico. Nenhum artefato `[AGENTE]` foi criado: a correção foi aplicada pelo técnico no relatório do cliente.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | No 13º, o filtro de banco 104 deve listar o pensionista que tem conta no 104 | filtro | o relatório é de pensionistas: o mesmo evento de pensão rateia o valor por vários dependentes |

## Decisões sobre ambiguidades

- (do agente) Primeira hipótese: vários cadastros do mesmo CPF com contas diferentes (`primeiro:true` devolvia só um). O log do técnico mostrou um cadastro só, então a hipótese foi descartada.
- (técnico) Mensal = um evento por dependente; 13º = o mesmo evento rateado entre vários dependentes.
- Causa real: `continuar()` dentro de um `.each` nativo (ver lição `conhecimento/_geral/licoes/2026-12-16-continuar-so-dentro-de-percorrer.md`). Correção: trocar o `.each` por `percorrer`. Técnico confirmou que funcionou.
