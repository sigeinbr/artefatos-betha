---
data: '2026-11-29'
sistema: _geral
status: validada
origem: 2026-11-29-itatiaia-pagamentos-por-documento
tags: [bfc, sandbox, colecoes, set]
---

# `[] as Set` não é permitido no BFC: use um mapa

**Erro:** "Scripts não estão autorizados a usar method java.lang.Object asType java.lang.Class". A execução parou em menos de 1 s, na linha `fora = [] as Set`.

**Causa:** o `as` (coerção de tipo, `asType`) é bloqueado pelo sandbox dos scripts.

**Correção:** para guardar ids sem repetir, use um mapa com o id como chave e conte com `size()`.

```groovy
fora = [:]
se (!pags[id]) { fora[id] = 1 }
total = fora.size()
```

`lista.unique()`, `collate(n)`, `groupBy` e `sum(0)` funcionam normalmente.

Visto também em: 2026-12-01-pirai-vales-transporte-quebras (`matriculas = [] as Set` no script de conferência do RH; corrigido com `matriculas[id] = true`).

Visto também em: 2026-12-01-pirai-siope-campos-adicionais (`[] as Set` na conferência da Folha; corrigido com mapas `x[id] = 1`).

Visto também em: 2026-12-02-pinheiral-iptu-taxas-por-imovel (`idsImoveis = [] as Set` na conferência do Tributos; corrigido com `idsImoveis[id] = true` e `containsKey`).
