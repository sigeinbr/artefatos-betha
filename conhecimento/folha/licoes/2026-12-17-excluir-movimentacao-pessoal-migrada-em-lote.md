---
data: '2026-12-17'
sistema: folha
status: nao_validada
origem: 2026-12-17-itaprevi-anotacoes-migradas-excluir
tags: [migracao, movimentacao-pessoal, anotacao, delete, service-layer]
---

# Migração de anotações foi além do Histórico: como achar e excluir em lote

**Sintoma (ticket 71535, ITAPREVI):** o cliente diz que os registros de Anotações não batem. A migração (`POST_movimentacao_pessoal`) levou toda anotação com ato, quando só `ano_ref = 'Histórico'` devia ir.

**Como achar:** `cloud_movimentacao_pessoal` (`m_idGerado` = id no cloud) liga a `cloud_ato` por `ato = m_idGerado`, e `cloud_ato.chave` é `FPG_ANOTACAO_PROCESSO.ano_cod`. Filtre `UPPER(TRIM(ano_ref)) NOT LIKE 'HIST%'`. Cuidado: `ano_ref` pode vir vazio com o tipo (`FPG_ANOTACAO_TIPO.ant_ds`) Histórico; o `POST` classifica pelo tipo (tipoMovimentacaoPessoal 72442), não pelo `ano_ref`.

**Como excluir:** `DELETE https://pessoal.betha.cloud/service-layer/v1/api/movimentacao-pessoal`, corpo `[{idIntegracao, idGerado, conteudo:{id}}]`, lotes de 300, espera do lote em `.../pessoa/lotes/{id}`. Modelo em `demandas/2026-12-17-itaprevi-anotacoes-migradas-excluir/script.groovy` (lê CSV de ids). O `job_migrador_folha.py` não gera DELETE.

**Para o futuro:** corrigir o `POST` para filtrar só o que deve migrar, senão reenvia o que foi apagado. As linhas com `m_situacao = 'E'` não têm id e não precisam de DELETE.

**Studio:** o script foi publicado como `[AGENTE]` (9395047) e compila, mas não foi executado. Armadilhas vistas: **qualquer `as`** é bloqueado (já era lição: `conhecimento/_geral/licoes/2026-11-29-as-set-nao-e-permitido.md`; consulte antes de escrever script). `[] as LinkedHashSet` dá "Recurso indisponível" ao publicar, e `(valor ?: 0) as int` só quebra na execução ("asType java.lang.Class"; correção: `.toString().toInteger()`) (use mapa `[:]` para tirar repetidos); parâmetro de lista estática chega como texto, então compare `valor.toString() == 'true'` (o texto `'false'` é verdadeiro em Groovy e `EXECUTAR` excluiria sem querer); ao salvar e adicionar um parâmetro de lista estática, as opções do anterior ficam presas na grade (confira o Padrão).

**Execução real (técnico, 2026-12-17):** lotes de 300 levaram ~61 s cada (o lote ficava em EXECUTANDO além dos 60 s de espera) e, na 11ª, o Studio interrompeu: `ScriptInterruptException: O tempo total do método esperar não pode ser superior a 00:10:00`. O arquivo de retorno se perdeu. Correção: orçamento de espera (480 s) que para de enviar lotes e grava o retorno, e **pular quem não existe mais** consultando `Dados.pessoal.v2.movimentacao` com `id in (...)` antes de cada lote (chave do mapa em texto, para não confundir Integer com Long). Assim o script pode ser rodado de novo sem repetir DELETE.

**Estratégia final (v4, pedido do técnico):** enviar todos os lotes de 300 sem esperar (o POST/DELETE só enfileira) e só depois consultar `.../pessoa/lotes/{id}` de todos juntos, a cada 5 s, até `EXECUTADO`/`ERRO` ou ~8 min de espera. Esperar lote a lote (60 s cada) estourava o limite de 10 min de `esperar`. O lote pendente fica `PROCESSANDO` no retorno, com o id do lote, e dá para consultar à mão.

**Causa real da lentidão (v5):** o lote de `movimentacao-pessoal` NÃO se consulta em `pessoa/lotes/{id}` (404, "id não existe"); o migrador lê em `matriculas/lotes/{id}` (`_migracao_grupos.apiLote` do grupo 1). Como o GET falhava, o script esperava as 20 tentativas (~61 s) em cada lote e nunca via EXECUTADO. O script agora tenta `matriculas/lotes/`, `pessoa/lotes/` e `movimentacao-pessoal/lotes/` e fixa o primeiro que responde. O DELETE em si funcionou: o servidor processa o lote mesmo sem consulta.

**Ato reaproveitado pelo número oficial (2026-12-18):** `cloud_ato` recebe, pelo GET, os atos que já existem no cloud do cadastro único, com `chave` = número oficial. Se o `ano_cod` da anotação coincide com esse número, o `POST_ato` não cria o ato (`not exists chave`) e a movimentação aponta para o ato de outra entidade (ex.: ementa de portaria da prefeitura no lugar da anotação). No ITAPREV foram 238 movimentações Histórico com ato errado. Antes de migrar de novo, a chave do ato precisa deixar de colidir (ex.: prefixo próprio no número oficial). Conferência: comparar `cloud_ato.ementa` com `TRIM(LEFT(ano_observacao,1000))` por `chave = ano_cod`. Chave duplicada no GET de movimentação: vem de movimentações nativas sem ato (`chave` = `-matrícula-data`); não é erro da migração.
