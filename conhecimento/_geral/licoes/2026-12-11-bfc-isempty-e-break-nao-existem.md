---
data: '2026-12-11'
sistema: _geral
status: validada
origem: 2026-12-11-itaguai-remover-rescisao-indevida
tags: [bfc, sintaxe, lista, isEmpty, break]
---

# No BFC, `isEmpty()` do resultado da busca e `break` não funcionam

**Erro 1:** `se (matriculas.isEmpty())` sobre o retorno de `busca(...)` falha na execução: "A função isEmpty() não existe." (a validação de uma lista de parâmetro, `numeros.isEmpty()`, passou).

**Correção:** `se (matriculas.size() == 0)` e `se (lista.size() > 0)`.

**Erro 2:** `break` dentro de `while` não compila: "Há um erro de sintaxe." no Publicar.

**Correção:** uma flag na condição do laço:
```groovy
terminou = false
while (tentativas < 20 && !terminou) {
  ...
  se (lote.situacao != "EXECUTANDO") { terminou = true }
}
```
(`senao se` também é arriscado: use `senao { se (...) {...} }`.)
