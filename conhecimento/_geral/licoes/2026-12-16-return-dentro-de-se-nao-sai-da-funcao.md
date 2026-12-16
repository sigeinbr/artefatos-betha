---
data: '2026-12-16'
sistema: _geral
status: validada
origem: 2026-12-15-itatiaia-matriculas-sem-endereco-bairro
tags: [bfc, se, return, funcao]
---

# No BFC, `return` dentro de `se { }` não sai da função

**Sintoma:** uma função com `se (ok) { return [ok: true] }` seguida de `return [ok: false]` devolvia sempre o segundo valor. Um POST bem-sucedido era tratado como erro (a mensagem de "erro" trazia o `{"id": ...}` do lote criado).

**Causa:** `se` é uma chamada com bloco, e o `return` sai só do bloco.

**Correção:** atribuir o resultado a uma variável dentro do `se` e dar um único `return` no fim da função.

**Cuidado:** quando o POST de bairro/logradouro/lote parece ter falhado, confira o cadastro antes de repetir: o lote pode ter sido criado.
