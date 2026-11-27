---
data: '2026-11-27'
sistema: compras
status: validada
origem: 2026-11-27-itatiaia-economicidade-licitacoes
tags: [estimado, previsto, cota, credenciamento, item]
---

# Valor estimado do item: conte uma vez só

**Erro:** o "valor previsto" de alguns processos saiu maior que o total estimado do próprio processo (`valorTotalItens`).

**Causa:** um item pode ter mais de um vencedor (cota reservada, credenciamento, quantidade dividida). Somando `item.total` em cada proposta vencedora, o estimado entra duas vezes. Aconteceu em 4 processos de uma prefeitura em 2025.

**Correção:** some o homologado (`valorTotal`) de todas as propostas vencedoras, mas o estimado (`item.total`) uma vez por `item.id`:

```groovy
itensContados = [:]
somar = { idProcesso, idItem, previsto, homologado ->
  reg = processos[idProcesso]
  se (reg) {
    se (!itensContados["" + idItem]) {
      itensContados["" + idItem] = verdadeiro
      reg.previstoItens = reg.previstoItens + (previsto ?: 0)
    }
    reg.homologado = reg.homologado + (homologado ?: 0)
  }
}
```

**Como conferir:** nenhum processo pode ficar com o previsto dos itens homologados acima de `valorTotalItens`.
