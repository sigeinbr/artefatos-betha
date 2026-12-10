---
data: '2026-12-10'
sistema: tributos
status: validada
origem: 2026-12-10-sapucaia-listagem-economicos-filtros
tags: [economicos, nfseAutorizado, tipoPessoa, criterio, contribuinte, filtro]
---

# Econômicos: filtrar NFS-e pelo critério e tipo de pessoa depois da busca

**NFS-e (`nfseAutorizado`, enum SimNao):** é filtrável no critério de `Dados.tributos.v2.economicos`. Mas **ler** o campo engana: na busca, `e.nfseAutorizado.valor` vem `SIM` para todos os econômicos, até para os que estão sem marcação na tela ("Autorizado a emitir NFS-e" em branco). O critério usa o valor gravado. Em Sapucaia, entre os 3.542 em atividade, `nfseAutorizado = 'SIM'` deu 335 e `= 'NAO'` deu 0, enquanto a leitura do campo dava 3.542 SIM. Filtre sempre pelo critério:

```groovy
pNfseAutorizado = parametros.nfseAutorizado?.selecionado?.valor
se (pNfseAutorizado) { criterio += " and nfseAutorizado = '${pNfseAutorizado}'" }
```

Não mostre o campo lido como se fosse a marcação do cadastro.

**Tipo de pessoa:** `contribuinte` do econômico é um `BasicContribuinte` com `tipoPessoa` (FISICA/JURIDICA), mas `contribuinte.tipoPessoa` **não** é filtrável no critério de econômicos (API de metadados, `expressions`). Filtre a lista depois da busca. A conferência deu 75 = 75 (Suspenso + Física):

```groovy
se (pTipoPessoa) {
  dados = dados.findAll { "${it.contribuinte?.tipoPessoa?.valor}" == "${pTipoPessoa}" }
}
```

O valor lido do econômico é igual ao de `Dados.tributos.v2.contribuintes` (conferido em 3.542 registros).

**Mostrar a marcação no relatório:** como a leitura não serve, monte um mapa pelo critério e use-o na linha (Sim / Não / vazio). Em Sapucaia, "Em Atividade + Jurídica + Sim" mostrou "Sim" nos 325:

```groovy
mapNfse = [:]
['SIM', 'NAO'].each { v ->
  fonteEconomicos.busca(criterio: (criterio ? criterio + ' and ' : '') + "nfseAutorizado = '${v}'", campos: "id").each { mapNfse[it.id.toString()] = v }
}
// na linha: mapNfse[economico.id.toString()] == 'SIM' ? 'Sim' : (mapNfse[...] == 'NAO' ? 'Não' : '')
```
