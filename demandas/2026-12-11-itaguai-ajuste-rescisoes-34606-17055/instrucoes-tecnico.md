# Instruções ao técnico - ticket 71080 (Prefeitura de Itaguaí)

O agente **não executou** o script real. Ele só rodou a simulação e o diagnóstico, que só leem.

## Artefatos na Custom / Folha

| Artefato | Id | O que faz |
|---|---|---|
| `[AGENTE] Ajuste de afastamentos por demissao (ticket 71080) - SIMULACAO` | 9393695 | só leitura; mostra o que o real faria |
| `[AGENTE] Ajuste de afastamentos por demissao (ticket 71080)` | 9393696 | **grava** (Service Layer, `Variavel.TOKEN_FOLHA`); publicado, não executado |
| `[AGENTE] Diagnostico afastamentos por demissao (ticket 71080)` | 9393688 | só leitura, sobrou da investigação; pode ser excluído |

## O que o script real faz

1. **Matrícula 34606**: acha o afastamento com decorrente `RESCISAO` e data final 31/12/2025 (só segue se achar exatamente 1). Faz GET em `.../service-layer/v1/api/afastamento/<id>`, troca `fimAfastamento` para `2023-02-01` (também `retornoTrabalho` = `2023-02-01`, `quantidade` e `quantidadeDias` = 1; o campo `version` é retirado) e devolve por POST em `.../api/afastamento` num lote de 1 item.
2. **Matrícula 17055**: confere que o afastamento 47913205 é da matrícula 17055 e de decorrente `RESCISAO`, e o exclui por DELETE num lote de 1 item.

## Resultado da simulação (Prefeitura, 2026-12-11)

- 34606 (id de matrícula 49733860): 76 afastamentos, 1 com RESCISAO e fim 31/12/2025: **afastamento id 47964698**, tipo Demitido, início 01/02/2023, fim 31/12/2025, retorno 01/01/2026.
- 17055: afastamento 47913205 existe, matrícula 17055, RESCISAO, Demitido, 01/07/2007 a 17/03/2020 (retorno 18/03/2020).

## Como executar

Executar no contexto da PREFEITURA MUNICIPAL DE ITAGUAI (database:257,entity:350; o ITAPREVI é outra entidade). Antes, confira o que está em "Pontos a confirmar".

## Formato confirmado pelo técnico (2026-12-11)

- GET: `.../service-layer/v1/api/afastamento/<id>`. POST e DELETE vão em `.../service-layer/v1/api/afastamento`, sem o id.
- DELETE: `[{"idIntegracao": "47913205", "idGerado": "47913205", "conteudo": {"id": 47913205}}]`.
- POST: o mesmo conteúdo do GET, com `fimAfastamento` e `retornoTrabalho` = `2023-02-01`, `quantidade` e `quantidadeDias` = 1, sem `version`.
- Situação real: no Studio o GET deu 500 de autenticação; o técnico aplicou o POST/DELETE pelo Postman (lote `EXECUTADO`).
- Na primeira execução, confira no log o "conteudo antes" e o "enviando".

## Como desfazer

- Alteração da 34606: repetir o POST com `fimAfastamento` = `2025-12-31`.
- Exclusão do afastamento da 17055: não há desfazer automático; recriar o afastamento (01/07/2007 a 17/03/2020, Demitido) pelo sistema.
