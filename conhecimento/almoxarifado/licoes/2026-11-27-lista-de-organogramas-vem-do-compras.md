---
data: '2026-11-27'
sistema: almoxarifado
status: validada
origem: 2026-11-27-porto-real-balancete-por-organograma
tags: [parametro, organograma, lista-dinamica]
---

# Lista de organogramas no Almoxarifado: use a fonte do Compras

**Problema:** no parâmetro de lista dinâmica, a fonte "Listagem das configurações de organogramas (v1) `configuracoesOrganogramas` — Fonte de dados do Almoxarifado" lista **configurações** (colunas `id`, `descricao`, `mascara`), não organogramas. O Almoxarifado não tem fonte "organogramas" própria.

**Solução:** Categoria "Geral" → Fonte "Listagem dos organogramas (v1) `organogramas` — Fonte de dados do compras" → Valor `id`, Descrição `numero` + `descricao`. Os ids são os mesmos de `movimentoAlmoxarifado.organograma.id` (conferido: 2815264 = 0109000000 em Porto Real), então o filtro `organograma.id in (...)` funciona direto. O script de migração do Almoxarifado (`exemplos/almoxarifado/controle-migracao-cloud-csv`) também busca organogramas em `Dados.compras.v1.organogramas`.

**Como achar:** a busca do select2 "Fonte" filtra só dentro da categoria escolhida; em "Cadastros" não aparece nenhuma fonte de organogramas do Almoxarifado/Compras, em "Geral" aparecem.
