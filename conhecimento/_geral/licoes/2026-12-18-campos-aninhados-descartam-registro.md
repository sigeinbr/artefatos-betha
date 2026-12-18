---
data: '2026-12-18'
sistema: _geral
status: validada
origem: 2026-12-18-resende-espolio-responsavel-demonstrativo-execucao
tags: [bfc, busca, campos, primeiro, registroativo, inner-join]
---

# Sub-objeto em `campos` descarta o registro que não o tem; `busca(primeiro: true)` vazia não é `nulo`

**Erro:** a busca `fonteTrib.contribuintes.busca(criterio: "id = X", campos: "id, nome, pessoaFisica(tipoRepresentanteLegal, representanteLegal(nome, cpfCnpj))", primeiro: true)` não achava contribuintes que existem. Em 15 execuções, as 15 caíram em "não achou". O teste `se (!c)` também enganava. No debug, a busca devolveu um `com.betha.suite.dados.RegistroAtivo` com `id = 0`, e `c.nome != null` deu verdadeiro.

**Causa (confirmada em Resende):**
1. Pedir um sub-objeto nos `campos` funciona como junção obrigatória. O contribuinte sem `pessoaFisica.representanteLegal` sai do resultado. Mesma busca e mesmo id: `campos: "id, codigo, nome"` → 1 registro; com `pessoaFisica(... representanteLegal(...))` → 0.
2. Com `primeiro: true` e nada encontrado, a busca devolve um `RegistroAtivo` vazio (`id = 0`), não `nulo`.

**Correção:**
- Dados obrigatórios numa busca; o sub-objeto opcional em outra busca, pelo id.
- Ler sem `primeiro` e pegar o registro com `each`. A variável fica `nulo` quando não acha:

```groovy
c = nulo
fonteTrib.contribuintes.busca(criterio: "id = ${id}", campos: "id, nome, nomeSemEspolio").each { c = it }
r = nulo
fonteTrib.contribuintes.busca(criterio: "id = ${id}", campos: "id, pessoaFisica(tipoRepresentanteLegal, representanteLegal(nome, cpfCnpj))").each { r = it }
se (r?.pessoaFisica?.representanteLegal?.nome) { ... }
```

**Também visto:**
- `contribuintes.codigo` é texto. `codigo = 1204` sem aspas dá "Erro ao resolver o tipo correto para o parâmetro".
- Um `retornar` solto dentro de closure (`each { ... retornar }`) não compila: "A propriedade retornar não existe". Use `se/senao` (ver `2026-12-10-retornar-dentro-de-se-nao-sai-da-funcao`).
