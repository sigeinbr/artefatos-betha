---
data: '2026-11-27'
sistema: contratos
status: validada
origem: 2026-11-27-itatiaia-saldo-por-contrato
tags: [aditivos, supressao, reajuste, reequilibrio, cessao, saldo]
---

# Valor das alterações: o `valorTotal` do item do aditivo muda de sentido conforme o tipo

**Descoberta (conferida contra `contratacoes.itens.vlAditivo` em 12 contratos com supressão/reajuste e em 828 contratos de dois anos):**

| `tipoAditivo.classificacao` | O que o `valorTotal` do item do aditivo é | Como entra no valor do contrato |
|---|---|---|
| `ACRESCIMO`, `PRAZO_ACRESCIMO` | o acréscimo | soma |
| `SUPRESSAO` | a redução (positiva) | subtrai |
| `REAJUSTE`, `REEQUILIBRIO_FINANCEIRO` | o **novo total** da quantidade restante (`quantidade` × `valorItem`), não a diferença | quantidade × (`valorItem` − preço anterior); `vlAditivo` do item fica 0 |
| `CESSAO` | repete o valor cheio do item | não entra |
| `PRAZO_SUPRESSAO` | incoerente (já veio quantidade 0 com total preenchido) | não entra; o Contratos não conta no `vlAditivo` |
| `PRAZO`, `OUTRAS_CLAUSULAS` | 0 ou sem itens | não entra |

**Erro que isso evita:** somar todos os itens de aditivo (como `contratacao.valorAditivos` parece fazer) dobra o contrato numa cessão e soma o valor inteiro num reequilíbrio (no teste, cerca de 7,5 vezes a diferença real).

**Como usar:**

```groovy
precoAtual = [:]   // id do item do contrato -> preço vigente
percorrer (Dados.contratos.v1.contratacoes.aditivos.itens.busca(criterio: "aditivo.contratacao.id in ($lista)",
    campos: "valorTotal, quantidade, valorItem, contratacaoItem(id, valorUnitarioPercentual), aditivo(dataAditivo, tipoAditivo(classificacao), contratacao(id))",
    ordenacao: "aditivo.dataAditivo asc")) { ai ->
  classe = "" + ai.aditivo.tipoAditivo?.classificacao
  se (classe in ['REAJUSTE', 'REEQUILIBRIO_FINANCEIRO']) {
    anterior = precoAtual[ai.contratacaoItem?.id] ?: (ai.contratacaoItem?.valorUnitarioPercentual ?: 0)
    precoAtual[ai.contratacaoItem?.id] = ai.valorItem ?: anterior
    alteracao += (ai.quantidade ?: 0) * ((ai.valorItem ?: anterior) - anterior)
  } senao {
    se (classe in ['ACRESCIMO', 'PRAZO_ACRESCIMO']) { alteracao += (ai.valorTotal ?: 0) }
    se (classe == 'SUPRESSAO') { alteracao -= (ai.valorTotal ?: 0) }
  }
}
```

**Exceção conhecida:** num contrato em que a supressão passou dos acréscimos do item, o `vlAditivo` parece parar em zero; a regra acima desconta a supressão inteira (é o valor real do contrato).
