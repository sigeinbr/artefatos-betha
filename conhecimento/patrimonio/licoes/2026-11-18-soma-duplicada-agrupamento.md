---
data: '2026-11-18'
sistema: patrimonio
status: validada
origem: teste-relatorio-por-fornecedor-e-por-empenho-rj
tags: [soma, agrupamento, mapa, valor-incorporado]
---

# Soma duplicada ao agrupar valores num mapa

**Onde:** o script da fonte do `[TESTE] Relatório por fornecedor e por empenho - RJ` (Prefeitura de Porto Real), versão 19.

**Erro:** para totalizar o valor incorporado por chave (unidade + fornecedor + empenho), o script fazia:

```groovy
se(!mapaFornecOrg[chave]?:false){mapaFornecOrg[chave]=itemBens.bemValores.vlAquisicao}
mapaFornecOrg[chave] += itemBens.bemValores.vlAquisicao
```

Com isso, o primeiro bem de cada grupo era somado duas vezes. O relatório executava "Concluído" e mostrava um total maior que o real, e nada no Studio acusava o problema.

**Correção:**

```groovy
mapaFornecOrg[chave] = (mapaFornecOrg[chave] ?: 0) + itemBens.bemValores.vlAquisicao
```

**Como pegar isso antes:** na conferência, compare o total do relatório com uma soma direta de `bemValores.vlAquisicao` pelos mesmos filtros (skill `conferir`).
