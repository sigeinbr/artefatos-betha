---
data: '2026-12-10'
sistema: tributos
status: validada
origem: 2026-12-10-porto-real-cnpjs-meios-pagamento-sefaz
tags: [economicos, cnpj, dhInicioAtividade, csv, zip, sefaz, meios-de-pagamento, Resultado]
---

# CNPJs dos econômicos em CSV/ZIP (extração de meios eletrônicos de pagamento da SEFAZ-RJ)

**Pedido típico:** a prefeitura manda à SEFAZ-RJ a relação dos CNPJs dos estabelecimentos do município. O layout é CSV compactado em .ZIP, 14 caracteres por CNPJ, um por linha terminado em `;`, e nome de arquivo sem acento.

**Como fazer (validado em Porto Real: 4.619 CNPJs, iguais por dois caminhos):**

```groovy
criterio = "dhInicioAtividade >= '${dataInicial.format("yyyy-MM-dd'T'00:00:00")}'"
Dados.tributos.v2.economicos.busca(criterio: criterio, campos: "id, codigo, contribuinte(tipoPessoa, cpfCnpj)").each { e ->
  se (e.contribuinte?.tipoPessoa?.valor == 'JURIDICA') {
    cnpj = "${e.contribuinte?.cpfCnpj ?: ''}".replaceAll('[^0-9A-Za-z]', '').toUpperCase()
    se (cnpj.length() == 14) { cnpjs << cnpj }
  }
}
cnpjs = cnpjs.unique()   // um contribuinte pode ter vários econômicos
csv = Arquivo.novo("${nome}.csv", 'txt', [encoding: 'iso-8859-1', lineSeparator: 'Windows'])
cnpjs.each { csv.escrever("${it};"); csv.novaLinha() }
Resultado.arquivo(csv, "${nome}.csv")
Resultado.nome("${nome}.zip")
```

- Use o tipo `'txt'` (não `'csv'`) para controlar o `;` final exatamente como o manual mostra.
- O `cpfCnpj` do contribuinte vem só com dígitos em Porto Real; mesmo assim o script tira a pontuação e aceita letras (CNPJ alfanumérico).
- Em Porto Real, 15 jurídicas estavam sem CNPJ de 14 caracteres.
- `imprimir` num script publicado não aparece em lugar nenhum ("Log execução" fica desabilitado). Para conferir os números, use o script de conferência com `suspender` (`_geral/licoes/2026-11-26-conferencia-via-suspender.md`).
- Não confirmado: a estrutura exata do .zip do resultado (o agente não baixa resultado com dados do cliente). O técnico confere.
