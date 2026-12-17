---
data: '2026-12-17'
sistema: tributos
status: validada
origem: 2026-12-17-porto-real-receita-diversa-varias-pessoas
tags: [debitos, dividas, contribuinte, idReceitaDiversa, receita-diversa]
---

# Pessoa do débito é `idContribuinte`; da dívida é `contribuinte.id`

**Erro:** "O campo 'contribuinte' não existe em 'Debito'", ao pedir `campos: "contribuinte(id)"` em `debitos`.

**Causa:** a API de metadados lista `contribuinte.id` em `Debito`, mas ele só serve no critério. Para ler, o campo é `idContribuinte`. Em `dividas`, `contribuinte(id, codigo, nome)` funciona.

**Correção / como usar:** `idReceitaDiversa` existe e é filtrável nas duas fontes.
```groovy
Dados.tributos.v2.debitos.busca(criterio: "idReceitaDiversa is not null", campos: "id, idReceitaDiversa, idContribuinte")
Dados.tributos.v2.dividas.busca(criterio: "idReceitaDiversa is not null", campos: "id, idReceitaDiversa, contribuinte(id)")
```
Uma receita diversa pode ter débitos de muitas pessoas. Não suponha um contribuinte só por receita diversa.
