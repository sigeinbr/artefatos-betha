---
data: '2026-12-11'
sistema: folha
status: validada
origem: 2026-12-11-itaguai-remover-rescisao-indevida
tags: [matriculas, criterio, codigoMatricula, filtro, explorador-de-fontes]
---

# Filtro por número de matrícula: `codigoMatricula.numero` é texto no critério

**Erro:** `Dados.pessoal.v2.matriculas.busca(criterio: "codigoMatricula.numero = 33778")` dá "Erro interno do servidor", mesmo com `campos: "id"`. O mesmo vale para `Criterio.onde(...).igual(33778)`. A busca sem critério funciona.

**Causa:** nos metadados o campo aparece como `Long`, mas o filtro espera **texto**. A mensagem não diz isso.

**Correção:**
```groovy
Dados.pessoal.v2.matriculas.busca(
  campos: "id, situacao, codigoMatricula(numero, contrato), rescisao(id, data)",
  criterio: "codigoMatricula.numero = '33778'"
)
```
`rescisao(id, data)` existe em `matriculas` (`RescisaoMatricula: id, data, motivoRescisao`).

**Como descobrir sem testar às cegas (dica do técnico):** no editor do script, o ícone de banco de dados à direita abre o "Explorando fontes de dados". Pesquise "matricula", expanda a fonte da Folha e clique no tema: aparecem campos, ordenação, filtros e parâmetros, com o tipo do filtro.
