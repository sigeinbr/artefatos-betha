---
data: '2026-11-18'
sistema: patrimonio
status: nao_validada
origem: teste-relatorio-por-fornecedor-e-por-empenho-rj
tags: [soma, agrupamento, mapa, valor-incorporado]
---

# Soma duplicada ao agrupar valores num mapa (suspeita NÃO confirmada)

> **Atualização 2026-11-26:** o relatório refeito pelo agente (`demandas/2026-11-26-porto-real-fornecedor-empenho`) e a consulta independente deram **exatamente** os totais da imagem do relatório `[TESTE]` (9 registros, 421.315,86). Então a saída do `[TESTE]` **não** duplicou valores, apesar do padrão do código. Ou a imagem é de outra versão, ou a BFC avalia `se(!x?:false)` de forma diferente da esperada. Continue usando o acumulador iniciado em zero, que é seguro nos dois casos, mas não trate isto como bug comprovado.

**Onde:** o script da fonte do `[TESTE] Relatório por fornecedor e por empenho - RJ` (Prefeitura de Porto Real), versão 19.

**Erro:** para totalizar o valor incorporado por chave (unidade + fornecedor + empenho), o script fazia:

```groovy
se(!mapaFornecOrg[chave]?:false){mapaFornecOrg[chave]=itemBens.bemValores.vlAquisicao}
mapaFornecOrg[chave] += itemBens.bemValores.vlAquisicao
```

Pela leitura do código, o primeiro bem de cada grupo seria somado duas vezes. (Não confirmado na saída: ver a atualização acima.)

**Correção:**

```groovy
mapaFornecOrg[chave] = (mapaFornecOrg[chave] ?: 0) + itemBens.bemValores.vlAquisicao
```

**Como pegar isso antes:** na conferência, compare o total do relatório com uma soma direta de `bemValores.vlAquisicao` pelos mesmos filtros (skill `conferir`).
