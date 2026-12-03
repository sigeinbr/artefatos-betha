---
data: '2026-12-03'
sistema: tributos
status: validada
origem: 2026-12-03-frontin-extrato-parcela-complementar
tags: [parcelamentos, parcela-complementar, diferenca-de-pagamento, extrato, jrxml]
---

# "Parcela complementar" do Tributos = `parcelaGeradaPorDiferencaPagamento`

**Descoberta:** na tela do contribuinte (Financeiro > Parcelamentos), a etiqueta "Parcela complementar" corresponde ao campo `parcelaGeradaPorDiferencaPagamento` (enum SimNao) de `Dados.tributos.v2.parcelamentos.parcelas`. O campo também é filtrável no critério.

**Como aparece nos dados:** quando uma parcela é paga a menor, a original fica `PAGA` e `vlDiferencaPagamento` negativo. O Tributos então gera outra parcela, com o **mesmo `nroParcela`** e o mesmo vencimento, com `parcelaGeradaPorDiferencaPagamento = SIM` e `situacao = ABERTO` (ou `ELIMINADA`). Em débitos, o equivalente é `debito.porDiferenca` (o extrato V.2 já marca esses débitos com "*" e a legenda "Parcela gerada pela diferença de pagamento").

**Como usar:**
```groovy
tipoParcela: parcela?.parcelaGeradaPorDiferencaPagamento?.valor == "SIM" ? "Complementar" : "Normal"
// conferência: FONTE.parcelamentos.parcelas.busca(criterio: "parcelamento.contribuinte.id in (${id})")
//   .groupBy { "${it.situacao?.valor}/${it.parcelaGeradaPorDiferencaPagamento?.valor}" }
```

**Layout:** no extrato V.2 (Arial 7), "Complementar" pede uma coluna de **50 px**. Com 44 px, sai "Complement". Para abrir espaço sem mexer no resto: valores de 40 → 37 px, Situação de 44 → 40 px, Local (sigla do banco) de 44 → 22 px. A Dt. Pagto. precisa de 38 px (com 36 corta o ano).
