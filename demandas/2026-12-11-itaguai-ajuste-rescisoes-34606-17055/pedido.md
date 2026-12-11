---
cliente: Prefeitura de Itaguaí (PM de Itaguaí)
entidade: PREFEITURA MUNICIPAL DE ITAGUAI (database:257,entity:350)
sistema: folha
tipo: script_grava
recebido_em: 2026-12-11
tecnico: neemiasfernandes-dev
ticket: Movidesk 71080 (prioridade)
---

# Ajuste pontual de afastamentos por demissão (matrículas 34606 e 17055)

## Pedido do cliente (texto original)

> A matrícula 34606 foi reintegrada com a data de retorno em 31/12/2025, mas a data deveria ter sido o dia subsequente à demissão. A demissão foi anulada, portanto 01/02/2023.
>
> Solicito a inclusão da matrícula 17055 no procedimento de exclusão do afastamento por demissão.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Matrícula 34606: achar o afastamento com decorrência "Rescisão" e data final 31/12/2025 e mudar a data final para 01/02/2023 | alteração (grava) | via Service Layer (GET `afastamento/<id>`, trocar `fimAfastamento`, POST em lote de 1 item) |
| 2 | Matrícula 17055: excluir o afastamento de rescisão, id 47913205 | exclusão (grava) | via Service Layer |

## Decisões sobre ambiguidades

- Fonte para achar os ids: `Dados.pessoal.v2.afastamentos` (filtros por `matricula.id`, depois decorrente e data final no código) → técnico passou exemplo com `primeiro: true`, `Variavel.TOKEN_FOLHA` e DELETE/POST em lote.
- 47913205 é afastamento da matrícula 17055 (decorrente RESCISAO) → confirmado na simulação.
- Endpoint confirmado pelo técnico: `/api/afastamento` (GET com id; POST/DELETE sem id). Campo alterado: `fimAfastamento`; o retorno não muda.
