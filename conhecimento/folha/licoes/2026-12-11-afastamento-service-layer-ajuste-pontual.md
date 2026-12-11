---
data: '2026-12-11'
sistema: folha
status: nao_validada
origem: 2026-12-11-itaguai-ajuste-rescisoes-34606-17055
tags: [service-layer, afastamento, rescisao, post, delete]
---

# Ajustar ou excluir um afastamento (rescisão) pela Service Layer

**Descoberta:** o recurso é `afastamento` (não `rescisao`). GET: `https://pessoal.betha.cloud/service-layer/v1/api/afastamento/<id>`. POST e DELETE vão em `.../api/afastamento`, sem o id.

**Achar os ids pela fonte de dados:** `Dados.pessoal.v2.matriculas.busca(criterio: "codigoMatricula.numero = '34606'", primeiro: true)` (número entre aspas) e `Dados.pessoal.v2.afastamentos.busca(criterio: "matricula.id = <id>")`; filtre `decorrente`/`fimAfastamento` no código. Filtros por `codigoMatricula.numero` direto em afastamentos ou por `fimAfastamento` sozinho deram "Erro interno do servidor".

**Alterar a data final** (lote de 1 item, `idIntegracao` e `idGerado`, conteúdo do GET sem `version`). Para o afastamento virar de 1 dia, troque os 4 campos juntos: `fimAfastamento`, `retornoTrabalho`, `quantidade` e `quantidadeDias`. Retorno `EXECUTADO` confirma.

**Excluir:** DELETE com `[{"idIntegracao":"<id>","idGerado":"<id>","conteudo":{"id":<id>}}]`.

**Armadilha (não resolvida):** dentro do Studio, `Http.servico(...).chaveIntegracao(Variavel.TOKEN_FOLHA).GET()` neste afastamento devolveu `code:500, Falha ao efetuar o parse da resposta do servidor de autenticação`, e o DELETE na mesma execução passou. Pare o script se o GET não trouxer `id` em vez de seguir para o POST. Como não foi validado no Studio, o ajuste foi aplicado pelo Postman.
