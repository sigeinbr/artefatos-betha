---
cliente: Prefeitura de Itatiaia (teste)
entidade: PREFEITURA MUNICIPAL DE ITATIAIA
sistema: contratos
tipo: relatorio
recebido_em: '2026-11-27'
tecnico: elieltf
---

# Saldo por contrato (teste)

## Pedido do cliente (texto original)

> Relatório de saldo por contrato.
> Parâmetros: data inicial*, data final*, entidade, contrato (lista múltipla), apenas vigentes.
> Colunas: número/ano, data assinatura, fornecedor, valor contratado, valor alterações, valor total, valor solicitado, valor entregue, saldo a solicitar, saldo solicitado a entregar.
> Ordem: data assinatura, número.

Modelos: `exemplos/contratos/relatorio-de-saldos-das-contratacoes` (movimentos por item, supressão e reajuste) e `exemplos/contratos/saldo-da-contratacao-rj` (contratado, solicitado, anulado e recebido somados em separado).

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Número/ano | coluna | `numeroTermo/ano` da contratação |
| 2 | Data de assinatura | coluna | `dataAssinatura` |
| 3 | Fornecedor | coluna | `fornecedor.pessoa.nome` |
| 4 | Valor contratado | coluna | `valorOriginal` |
| 5 | Valor alterações | coluna | aditivos e apostilamentos que mudam valor, até a data final |
| 6 | Valor total | coluna | contratado + alterações |
| 7 | Valor solicitado | coluna | solicitações de fornecimento até a data final, menos as anulações até a data final |
| 8 | Valor entregue | coluna | recebimentos até a data final |
| 9 | Saldo a solicitar | coluna | total − solicitado |
| 10 | Saldo solicitado a entregar | coluna | solicitado − entregue |
| 11 | Data inicial e data final | filtro obrigatório | assinatura no período; movimentos até a data final |
| 12 | Entidade | filtro opcional | vazio = todas as entidades do contexto |
| 13 | Contrato | filtro opcional, lista múltipla | vazio = todos |
| 14 | Apenas vigentes (SIM/NÃO) | filtro | SIM: situação Em execução e fim da vigência (com prorrogação) na data final ou depois |
| 15 | Total geral | total | soma das colunas de valor |
| 16 | Data de assinatura, depois número | ordenação | |

## Decisões sobre ambiguidades

- Entidade de teste → PREFEITURA MUNICIPAL DE ITATIAIA (técnico).
- Período → filtra a data de assinatura; aditivos, apostilamentos, solicitações, anulações e recebimentos contam só até a data final, ou seja, o saldo é a posição na data final (técnico).
- Apenas vigentes → `situacao = 'EXECUCAO'` e fim da vigência na data final ou depois, usando `dataNovaVigenciaFinal` quando houver prorrogação (técnico).
- Tipos → contratos formais (`tipoInstrumento.exigeTermo = true`) e atas de registro de preço; compras diretas sem termo ficam de fora (técnico).
- Alterações → acréscimo e prazo com acréscimo somam; supressão subtrai; reajuste e reequilíbrio entram pela diferença de preço (quantidade × (novo − anterior)); prazo, cessão, outras cláusulas e prazo com supressão não entram; apostilamento soma `valorDiferencaItem` (agente, conferido nos dados; ver `conferencia.md`).
- Solicitações de repactuação não contam no solicitado nem no entregue, como no modelo `relatorio-de-saldos-das-contratacoes` (agente).
- Entrega → recebimento com data definitiva até a data final, ou provisória quando não há definitiva (agente).
- Contratações canceladas ficam de fora (agente).
