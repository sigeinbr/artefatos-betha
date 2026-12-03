---
data: '2026-12-03'
sistema: tributos
status: validada
origem: 2026-12-03-frontin-extrato-parcela-complementar
tags: [receitaDiversa, parametros, erro, extrato]
---

# `receitaDiversa.lancamentos.busca` exige `parametros: [idReceitaDiversa: ...]`

**Erro:** "Os parâmetros 'idReceitaDiversa' não foram definidos para fonte de dados tributos.v2.receitaDiversa.lancamentos.busca."

**Causa:** o filtro foi passado só no critério (`criterio: "idReceitaDiversa = $debito.idReceitaDiversa"`), e a chamada rodava para **todo** débito ou dívida, inclusive os que não são de receita diversa (id nulo). O tema exige o id em `parametros:`, como `termoParcelamento` e outros (ver "Armadilhas" em `fontes.md`).

**Correção:**
```groovy
recDiversa = debito.idReceitaDiversa
  ? Dados.tributos.v2.receitaDiversa.lancamentos.busca(parametros: [idReceitaDiversa: debito.idReceitaDiversa], primeiro: true)?.observacao ?: nulo
  : nulo
```
Igual a `tributos-relatorio-de-receitas-diversas` (linha 256). Vale também para `divida.idReceitaDiversa`.
