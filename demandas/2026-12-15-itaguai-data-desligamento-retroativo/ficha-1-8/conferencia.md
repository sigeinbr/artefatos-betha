# Conferência: 1.8 - Ficha Cadastral - Funcional - Pessoal - RJ (ticket 67984)

Veredito: **aprovado para a matrícula 39232** (um caso). Falta provar o caso sem data retroativa.

## Artefatos [AGENTE] na Custom/Folha
- Relatório `[AGENTE] 1.8 - Ficha Cadastral - Funcional - Pessoal - RJ (ajuste)` (id 3193500, versão 2).
- Fonte `[AGENTE] Fonte - 1.8 Ficha Cadastral Funcional Pessoal RJ (ajuste)` (script 9394226, versão 2). A cópia do relatório apontava para o script original da Custom; a propriedade "Script de fonte dinâmica" foi trocada para esta cópia.
- Nada flexibilizado nem entregue ao cliente; "Permite acesso externo" continua em Não.

## Requisitos
| Requisito | Como foi atendido | Resultado |
|---|---|---|
| Imprimir a data de desligamento retroativa do eSocial junto da data de desligamento | campo novo `matriculaRescisaoRetroativa` na fonte; rótulo "Deslig. Retroativo eSocial:" e valor na linha do Grupo Funcional (x=340/475); só aparece quando há valor | OK |
| Valor igual ao da tela do Folha | execução em PREFEITURA MUNICIPAL DE ITAGUAI, matrícula 39232 | "Data Demissão: 01/04/2026" e "Deslig. Retroativo eSocial: 01/12/2025" (tela: 01/12/2025) |
| Resto da ficha inalterado | diff do .jrxml: só o campo, a largura do Grupo Funcional (464 → 250) e os 2 elementos novos | OK (visual) |

## Como a fonte acha a data
`matriculas.rescisao(data, motivoRescisao(id))` → `buscaCalculoRescisao` filtrado por `motivoRescisao.id` → fica só com data retroativa válida e mesma `dataRescisao` da matrícula → para cada candidato, `remuneracoes` com `calculoId = <id> and matricula.id = <id> and tipoProcessamento = 'RESCISAO'`.

## Limites e pendências
- Não testado: matrícula sem retroativa (deve sair em branco, sem o rótulo) e matrícula ativa.
- Se houver mais de um cálculo com mesmo motivo e mesma data de rescisão e a matrícula tiver mais de uma folha de rescisão, vale a primeira achada.
- O Grupo Funcional ficou com 250 de largura; descrição muito longa seria cortada.
- A fonte original da Custom (script 8619480) e o relatório original (2937159) não foram alterados.
