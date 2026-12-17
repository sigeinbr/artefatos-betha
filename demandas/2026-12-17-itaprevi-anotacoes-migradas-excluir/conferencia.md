---
demanda: 2026-12-17-itaprevi-anotacoes-migradas-excluir
veredito: aprovado
conferido_em: 2026-12-17
entidade_contexto: Instituto de Previdência de Itaguaí
---

# Conferência: excluir movimentações migradas a mais

O script grava dados (DELETE). Conferido só o que dá: a consulta rodou em SELECT na base de migração; o script foi criado e publicado na Custom como `[AGENTE]` (script 9395047, versão 1, compila) e **não foi executado**.

## Requisitos × entrega

| # | Requisito | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | Achar migradas que não são `ano_ref = 'Histórico'` | `consulta-ids.sql` | sim (4529 ids, 4529 distintos) |
| 2 | Excluir em lote no cloud | `script.groovy`, DELETE `/movimentacao-pessoal`, lotes de 300, espera do lote | sim (código; não executado) |
| 3 | Simular antes | `EXECUTAR` = false por padrão | sim (código) |
| 4 | Rodar em partes | `pular` e `quantidade` | sim (código) |
| 5 | Retorno por id | `retorno_exclusao_movimentacao.csv` | sim (código) |

## Contagens (consulta independente, 2026-12-17)
6141 migradas com id = 4529 a excluir + 1611 `ano_ref` Histórico + 1 sem anotação ligada. 1614 em erro, sem id. Os 3 SQLs do técnico (matrícula 51510901, `fun_cod` 1500093) retornaram 7 linhas cada, todas migradas.

## Execução real e correção
O técnico executou em 2026-12-17: 10 lotes foram enviados e o Studio interrompeu por limite de 10 min de `esperar`. Versão 5 do script (consulta de lote em matriculas/lotes, causa dos 404): pula ids que não existem mais, envia todos os lotes de uma vez e consulta o status de todos a cada 5 s, parando antes do limite. Não executada pelo agente.

## Limites
Script compilado e publicado, mas não executado (grava dados). `LinkedHashSet` e `Set` não são permitidos no sandbox do Studio (erro "Recurso indisponível"): o script usa mapas. A planilha de ids não vai para o repositório.
