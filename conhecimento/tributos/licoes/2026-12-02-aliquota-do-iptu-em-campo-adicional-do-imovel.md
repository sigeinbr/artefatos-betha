---
data: '2026-12-02'
sistema: tributos
status: validada
origem: 2026-12-02-pinheiral-iptu-taxas-por-imovel
tags: [iptu, aliquota, campos-adicionais, imovel, calculo]
---

# Alíquota do IPTU: campo adicional do imóvel gravado pelo cálculo

**Descoberta:** em `calculosTributarios.camposAdicionais` (a memória do cálculo) não havia nenhum valor para o lançamento. A alíquota usada estava no campo adicional **do imóvel**, por ano, que a fórmula de cálculo grava: "ALIQUOTA APLICADA", com valor 0,005 ou 0,01. Ao lado ficavam "VALOR IPTU", "VALOR VENAL TOTAL" e "VALOR TOTAL LANCADO".

**Como ler em massa (uma busca só, sem laço por imóvel):**

```groovy
Dados.tributos.v2.imoveis.camposAdicionais.busca(
  campos: "idImovel, vlCampo",
  criterio: "campoAdicional.titulo = 'ALIQUOTA APLICADA' and ano = ${pAno}")
```

Para um imóvel só: `Dados.tributos.v2.imovel.camposAdicionais.busca(parametros: [idImovel: id, ano: pAno])`, com o título em `campoAdicional.titulo`.

**Cuidado:** os campos "VALOR IPTU" e "VALOR TOTAL LANCADO" **não** batem com o lançado no total do município: a soma deles diferiu da soma de `lancamentos.receitas.valorLancado` em alguns por cento. Provavelmente outros cálculos regravam o campo. Para valores, use o lançamento. Os nomes dos campos são configuração do município: confirme o título em cada cliente.
