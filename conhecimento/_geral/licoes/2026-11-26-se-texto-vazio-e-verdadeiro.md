---
data: '2026-11-26'
sistema: _geral
status: validada
origem: 2026-11-26-porto-real-fornecedor-empenho
tags: [bfc, se, parametro-opcional, validacao]
---

# Em BFC, `se (texto)` é verdadeiro para texto vazio

**Erro:** com `unidade = parametros.unidade.valor ?: ""` e o parâmetro em branco, o bloco `se (unidade) { ... suspender(...) }` executou e a fonte parou com "O parâmetro Unidade deve ter exatamente 5 números".

**Causa:** o comando `se` da BFC não segue a regra do Groovy, em que `""` vale falso. Ele trata qualquer valor não nulo como verdadeiro.

**Correção:** use o padrão dos exemplos validados:

```groovy
se (unidade ?: falso) { ... }
```

O operador ternário do Groovy (`cond ? a : b`) segue a regra normal e funciona com `""`.
