---
cliente: ITAPREVI - Previdência Itaguaí
entidade: Instituto de Previdência de Itaguaí
sistema: folha
tipo: script_grava
recebido_em: 2026-12-17
tecnico: neemias
---

# Excluir movimentações pessoais migradas a mais (anotações que não são Histórico)

## Pedido do cliente (texto original)

> Ticket 71535 (Movidesk), "Divergências na migração dos dados do campo Anotações – Sistema Modernização" (Soraia Trindade): os registros do campo Anotações não batem com o que existia no sistema antigo.

## Causa (técnico, 2026-12-17)

O `POST_movimentacao_pessoal` migrou toda anotação que tinha ato e informações para `movimentacao-pessoal`. Só as anotações com `ano_ref = 'Histórico'` deveriam ter sido migradas.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Achar as movimentações migradas cuja anotação de origem não é `ano_ref = 'Histórico'` | consulta SQL (só leitura) | `consulta-ids.sql`, base `FPG_ITAPREV_FIVE` |
| 2 | Excluir esses ids em lote no cloud | script grava | `DELETE https://pessoal.betha.cloud/service-layer/v1/api/movimentacao-pessoal` |
| 3 | Simular antes de excluir | segurança | `EXECUTAR` = false (padrão) |
| 4 | Poder rodar em partes | operação | parâmetros `pular` e `quantidade` |
| 5 | Arquivo de retorno por id | saída | `retorno_exclusao_movimentacao.csv` |

## Decisões

- Só entram ids que a migração gerou e que ligam a uma anotação da base legada (regra do técnico, 2026-12-17: o cloud pode ter registros lançados à mão, que não podem ser apagados). O script exclui só o que está na planilha e não consulta o cloud.
- Critério A (técnico, 2026-12-17: "apaga tudo e deixa só o ano_ref = 'Histórico'"): entram na lista também 57 migradas com `ano_ref` vazio, mas tipo Histórico (tipoMovimentacaoPessoal 72442).
- Uma migrada sem anotação ligada (chave `-51510539-2021-01-04`) fica fora da lista; o técnico confere à mão.
- Contagens em 2026-12-17: 6141 migradas com id = 4529 a excluir + 1611 que ficam + 1 sem anotação. Outras 1614 estão em erro (sem id) e não precisam de DELETE.
- A planilha de ids (CSV) não é commitada (`.gitignore`); fica em `Downloads\itaprevi_movimentacoes_a_excluir.csv` na máquina do técnico.
