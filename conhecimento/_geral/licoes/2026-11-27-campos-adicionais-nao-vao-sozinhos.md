---
data: '2026-11-27'
sistema: _geral
status: validada
origem: 2026-11-27-porto-real-entradas-almoxarifado
tags: [bfc, busca, campos, camposAdicionais]
---

# `camposAdicionais` não pode ir sozinho em `campos:`

**Erro:** `busca(campos: "id, ..., camposAdicionais", ...)` → "O campo adicional camposAdicionais não está no formato correto."

**Causa:** campos adicionais são pedidos pelo caminho completo, com grupo e campo, como nos exemplos (`camposAdicionais.padrao.bairro`). Não dá para pedir o bloco inteiro para descobrir o que existe.

**Correção:** tire `camposAdicionais` de `campos:`. Para descobrir os campos adicionais de uma entidade, olhe exemplos que já os usam (`grep -r "camposAdicionais\." exemplos/`) ou pergunte ao técnico.
