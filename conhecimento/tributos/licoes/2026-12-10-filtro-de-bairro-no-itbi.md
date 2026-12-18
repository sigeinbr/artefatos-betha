---
data: '2026-12-10'
sistema: tributos
status: validada
origem: 2026-12-10-porto-real-itbi-filtro-bairro
tags: [itbi, transferenciasImoveis, imoveis, bairro, logradouro, endereco, parametro, lista-dinamica]
---

# Filtro de bairro do imóvel no ITBI: passe pelos imóveis

**Descoberta:** `Dados.tributos.v2.transferenciasImoveis.itens` não filtra nem devolve o bairro. O `imovel` do item é um `BasicImovelComCib` com só `id, codigo, unidade, tipoImovel, inscricaoImobiliariaFormatada, inscricaoImobiliaria, inscricaoIncra, situacao, cib`. No critério, os caminhos de imóvel são só `imovel.id` e `imovel.codigo` (API de metadados, `expressions`).

**Como usar (validado: 16 = 16 na conferência):** busque os imóveis do bairro e cruze com os itens do ano:

```groovy
mapaImoveisBairro = [:]
Dados.tributos.v2.imoveis.busca(criterio: "bairro.id = ${idBairro}", campos: "id").each {
  mapaImoveisBairro[it.id.toString()] = true
}
Dados.tributos.v2.transferenciasImoveis.itens.busca(criterio: "transferenciaImovel.anoCadastro = ${ano}", campos: "imovel(id), transferenciaImovel(codigo)").each { item ->
  se (item.imovel?.id && mapaImoveisBairro[item.imovel.id.toString()]) { codigos << item.transferenciaImovel.codigo }
}
// depois: criterio da transferência += "codigo in (${codigos.unique().join(',')})" (com anoCadastro, porque o código é por ano)
```

**Parâmetro do relatório:** lista simples dinâmica, categoria **Endereço**, fonte **"Listagem de bairros da entidade"** (`bairros.entidade`; achar pela busca "entidade" no select2), valor `id`, descrição `codigo` + `nome`, filtro só `nome`. A "Listagem de bairros" (`bairros`) traz os bairros de todos os municípios da base. Mesmo a "da entidade" inclui bairros de endereços de fora do município e nomes repetidos. Por isso deixe o `codigo` na descrição.

**Visto também em: 2026-12-18-porto-real-itbi-rj-filtro-logradouro (validada: 9 = 9).** O filtro de **logradouro** usa o mesmo caminho: `Dados.tributos.v2.imoveis.busca(criterio: "logradouro.id = ${idLogradouro}", campos: "id")` (`logradouro.id` aparece nas `expressions` do tema `imoveis`) e cruza com os itens do ano. Parâmetro do relatório: lista simples dinâmica, categoria **Endereço**, fonte **"Listagem de logradouros por entidade"** (`logradouros.entidade`, buscar por "logradouro" no select2), valor `id`, descrição `codigo` + `tipoLogradouroAbreviatura` + `nome`, filtro só `nome`. Como nos bairros, a lista tem muitos nomes repetidos e com erro de digitação. Deixe o código na descrição.

**Endereço do imóvel na listagem:** o item do ITBI não traz endereço. Busque `enderecoFormatado` (logradouro, nº, complemento, bairro, CEP) em `Dados.tributos.v2.imoveis` com `criterio: "id = X", campos: "id, enderecoFormatado"`. Guarde num mapa por id de imóvel, porque o mesmo imóvel pode estar em vários ITBIs. Pule o `imovel.id = 0` (ITBI rural).

**Atenção:** o "[Tributos] Listagem de ITBI" da Betha (fonte 2803940) já lê `parametros.bairro` e `parametros.logradouro`, mas chama `funcaoBairro`/`funcaoLogradouro`, que não existem, e o relatório não tem esses parâmetros. Quem copiar esse relatório e ligar o parâmetro sem escrever a função recebe erro na execução. A cópia "Listagem de ITBI [RJ]" da Custom tem o mesmo problema com o logradouro (o bairro já foi corrigido nela). O .jrxml desses relatórios já declara `bairro_map` e `logradouro_map`.
