---
data: '2026-12-02'
sistema: tributos
status: validada
origem: 2026-12-02-pinheiral-iptu-taxas-por-imovel
tags: [lancamentos, receitas, iptu, taxas, imovel]
---

# Valor lançado por receita e por imóvel (IPTU + taxas)

**Descoberta:** para ter IPTU e cada taxa em colunas, por imóvel, o caminho que funcionou foi `lancamentos` → `lancamentos.receitas`.

1. Pegue o id do crédito do IPTU em `creditosTributarios` pela abreviatura (`trim().toUpperCase() == "IPTU"`).
2. Busque os lançamentos do ano, sem simulados e sem cancelados:

```groovy
Dados.tributos.v2.lancamentos.busca(
  campos: "id, imovel(id, codigo, inscricaoImobiliariaFormatada)",
  criterio: "ano = ${pAno} and simulado = 'NAO' and idCreditoTributario = ${idIptu} and dhCancelamento is null")
```

   Sem `dhCancelamento is null` vieram cerca de 2 lançamentos por imóvel, porque o recálculo cancela o anterior. Com o filtro, ficou 1 por imóvel.
3. `lancamentos.receitas` **só filtra por `lancamento.id`**. Busque em lotes de 500 ids:

```groovy
ids.collate(500).each { lote ->
  Dados.tributos.v2.lancamentos.receitas.busca(
    campos: "valorLancado, lancamento(id), creditoReceita(receita(id, abreviatura, descricao))",
    criterio: "lancamento.id in (" + lote.join(",") + ")")
}
```

4. Mapeie a abreviatura da receita para a coluna e mande o resto para uma coluna "outras receitas". Assim, uma receita nova não some do total.

**Armadilha:** junto com o IPTU pode vir uma receita que não é "taxa" (em um cliente RJ havia a **CIP**, a contribuição de iluminação pública). Antes de fechar o layout, rode a conferência somando por `abreviatura/id/descricao` da receita para listar todas.

`valorLancado` tem até 4 casas decimais. Os totais do relatório arredondados para 2 casas bateram com a soma direta.
