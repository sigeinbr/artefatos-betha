---
data: '2026-12-10'
sistema: _geral
status: validada
origem: demandas/2026-12-10-itatiaia-daf607-cnpj-alfanumerico
tags: [bfc, retornar, se, closure, sintaxe]
---
# `retornar` dentro de `se { }` não sai da função; `retornar [mapa]` não compila; `se { } else if` não compila

**Erro/descoberta (3 casos, no mesmo script):**

1. Uma função com `se (cond) { retornar x }` seguiu executando depois do `se`. A execução parou num `suspender` mais abaixo, que só podia ser alcançado se o `retornar` tivesse falhado. O valor de entrada estava certo (conferido no texto do `suspender`).
2. `retornar [documento: d, tipo: t];` → "Há um erro de sintaxe" na coluna do primeiro `:`.
3. `se (a) { ... } else if (b) { ... }` → "Há um erro de sintaxe" no `else if`.
4. `retornar` **sem valor** dentro de `busca(...).each { e -> ... }` (para pular o item, como um `continue`) → execução: "A propriedade retornar não existe. (Linha: N)" (`demandas/2026-12-10-porto-real-cnpjs-meios-pagamento-sefaz`, versão 1). Use `se { } senao { }` para não processar o item, sem `retornar`.

**Causa:** o `se { }` do BFC se comporta como um bloco à parte. O `retornar` dentro dele não encerra a função em volta (o comportamento é o de um `return` dentro de uma closure). `retornar [` é lido como acesso por índice. O `se` só aceita `senao`.

**Correção / como usar:** funções com um só `retornar`, no fim, com o resultado guardado numa variável. Para mapas, monte numa variável antes. Para cadeias, use `if (...) { } else if (...) { }` (comum nos exemplos de Tributos) ou `se { } senao { se { } }`.

```groovy
validar = { cnpj ->
  valido = false;
  se (cnpj && Caracteres.tamanho(cnpj) == 14) {
    valido = ...;
  }
  retornar valido;
}

identificar = { linha ->
  doc = nulo;
  if (condA) {
    doc = 'A';
  } else if (condB) {
    doc = 'B';
  }
  resultado = [documento: doc, tipo: 'JURIDICA'];
  retornar resultado;
}
```

`percorrer (de: 0, ate: n) { i -> ... }`, `Caracteres.substituir(t, ' ', '')`, `Caracteres.maiusculo(t)` e o acesso a mapa por chave de texto (`MAPA[t.subTexto(i, 1)]`) funcionaram como esperado no mesmo script.
