---
data: '2026-12-10'
sistema: tributos
status: validada
origem: 2026-12-10-porto-real-maiores-devedores
tags: [maioresDevedores, acrescimos, endereco, contribuinte.enderecos]
---

# `maioresDevedores`: ids vazios quebram o `acrescimos`; endereço pronto em `enderecoFormatado`

**Erro:** "leitura dos dados da fonte tributos.v2.acrescimos.dividas.calcula, motivo: Recurso não encontrado."

**Causa:** com `creditoTributario.id = X and contribuinte.id = Y`, `maioresDevedores` pode devolver `idsDividas` não nulo e sem nenhum id (o `split(",")` gerou um item vazio). O componente `acrescimos` manda esse item ao serviço, e o serviço responde 404. A fonte da Betha não erra porque testa `!Caracteres.vazio(dado.idsDividas)` antes.

**Correção:**
```groovy
se (d.idsDividas != nulo && !Caracteres.vazio(d.idsDividas)) {
  ids.addAll(d.idsDividas.split(",").findAll{ !Caracteres.vazio("${it}") })
}
```

**Descobertas:**
- O critério de `maioresDevedores` aceita `creditoTributario.id in (...)`. A soma com acréscimos do `in` é igual à soma feita crédito a crédito sem ids repetidos (conferido centavo por centavo).
- `contribuinte.enderecos` traz `enderecoFormatado` (logradouro, nº, complemento, bairro, CEP, município/UF), e não é preciso montar o endereço. Busque só para as linhas que vão para o relatório, depois do corte da quantidade: `FT.contribuinte.enderecos.busca(parametros: [idContribuinte: id], criterio: "principal = 'SIM'", primeiro: true)?.enderecoFormatado`.
- Campos de `MaioresDevedores`: `contribuinte` (BasicContribuinte: id, codigo, nome, cpfCnpj, tipoPessoa...), `valorDebitos`, `valorDividas`, `valorParcelamentos`, `valorTotal`, `idsDebitos`, `idsDividas`, `idsParcelamentos`. Filtráveis: `contribuinte.id`, `contribuinte.tipoPessoa`, `creditoTributario.id`, `creditoTributario.tipoCadastro`, `ano`, `anoComposicao`, `dataVencimento`, `optanteSimplesNacional`, `valorDebitos`, `valorDividas`, `valorParcelamentos`.
