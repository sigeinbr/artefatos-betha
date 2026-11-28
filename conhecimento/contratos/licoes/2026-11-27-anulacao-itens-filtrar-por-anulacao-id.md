---
data: '2026-11-27'
sistema: contratos
status: validada
origem: 2026-11-27-itatiaia-saldo-por-contrato
tags: [anulacao, solicitacao-fornecimento, criterio, erro-interno]
---

# `anulacao.itens`: filtre por `anulacao.id`, não pela contratação

**Erro:** `Dados.contratos.v1.anulacao.itens.busca(criterio: "anulacao.solicitacaoFornecimento.contratacao.id in (...)")` → "Erro ao executar leitura dos dados da fonte contratos.v1.anulacao.itens.busca, motivo: Erro interno do servidor." O erro não é pego por `tentar { } tratar { }`.

**Correção (funcionou):** duas buscas.

```groovy
contratoDaAnulacao = [:]
percorrer (Dados.contratos.v1.solicitacoesFornecimento.anulacoes.busca(criterio: "solicitacaoFornecimento.contratacao.id in ($lista)",
    campos: "id, dataAnulacao, solicitacaoFornecimento(repactuacao, contratacao(id))")) { an ->
  contratoDaAnulacao[an.id] = an.solicitacaoFornecimento.contratacao.id
}
contratoDaAnulacao.keySet().toList().collate(100).each { la ->
  percorrer (Dados.contratos.v1.anulacao.itens.busca(criterio: "anulacao.id in (${la.join(', ')})", campos: "vlAnulado, anulacao(id)")) { ni -> ... }
}
```

Os exemplos `relacao-de-anulacao-de-solicitacoes-de-fornecimento` e `saldo-da-contratacao-rj` também filtram por `anulacao.id` ou por `solFornecItem.solicitacaoFornecimento.numero`.
