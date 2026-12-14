---
data: '2026-12-14'
sistema: tributos
status: validada
origem: 2026-12-14-porto-real-empresas-sem-nfse-municipio
tags: [economicos, endereco, municipio, uf, e-nota, metadados]
---

# Município da empresa: `municipio(nome, uf)` direto no `tributos.v2.economicos`

**Descoberta:** o tema `Dados.tributos.v2.economicos` (tipo `EconomicoListagem`) traz o endereço do estabelecimento na própria linha, sem busca por econômico: `enderecoFormatado`, `logradouro(nome, tipoLogradouroDescricao)`, `numero`, `complemento`, `bairro`, `cep`, `distrito` e **`municipio(id, nome, uf, codigoIBGE, codigoSIAFI)`**. Lido pela API de metadados e executado com sucesso no e-Nota (que lê o Tributos), em Porto Real.

**Como usar:**

```groovy
Dados.tributos.v2.economicos.busca(campos: "id, codigo, municipio(nome, uf), contribuinte(nome, cpfCnpj)").each { e ->
  nomeMun = "${e.municipio?.nome ?: ''}".trim()
  uf = "${e.municipio?.uf ?: ''}".trim()
  municipio = nomeMun && uf ? "${nomeMun} - ${uf}" : nomeMun
}
```

**Atenção:** é o município do **estabelecimento** (cadastro econômico). Em Porto Real, só 2.336 de 6.053 empresas da lista tinham o município da prefeitura. As outras eram de outras cidades, com inscrição no município. O endereço do **contribuinte** (pessoa) é outra fonte (`contribuinte.enderecos`, ver `fontes.md`). Nenhuma linha veio sem município.
