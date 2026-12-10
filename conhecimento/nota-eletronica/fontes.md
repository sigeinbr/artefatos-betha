# Fontes de dados: e-Nota / Nota Fiscal Eletrônica (curado)

- Sistema **122** no Studio (`/sistemas/122/`). No seletor de sistema aparece como "e-Nota".
- Ainda não há exemplos extraídos (`extrair-base`) nem catálogo `fontes-observadas.md`.

## Fonte padrão "Listagem de notas fiscais padrão (v1)"

**Confirmado** em `demandas/2026-12-10-porto-real-notas-sem-quebra-prestador`. É a fonte (origem Padrão, sem Groovy visível) do relatório Betha "Listagem de notas fiscais (Padrão)" (relatório 1347781 na Custom).

- Campos usados pelo .jrxml: `id`, `idCompetencia`, `competenciaDescricao`, `nroNota`, `dhEmissao`, `prestadorNome`, `prestadorInscricao`, `prestadorUnico`, `tomadorNome`, `tomadorInscricao`, `situacao`, `vlTotalServicos`, `vlTotalBaseCalculo`, `vlTotalIss`, entre outros. A lista completa está em `relatorio-original.jrxml` da demanda.
- Parâmetro **Ordenação** (`sortFilter`) é **obrigatório**: sem ele o botão EXECUTAR fica desabilitado. Formato: `'<campo> asc|desc'`, com aspas simples. Valores vistos: `'nroNota asc'` (execução da Betha) e `'dhEmissao asc'` (demanda).
- Não há parâmetro de competência. O recorte de uma competência é feito pelo período do fato gerador (`dtFatoGeradorInicial`/`dtFatoGeradorFinal`, formato `'AAAA-MM-DD'`). Também há período de emissão (`dtEmissaoInicial`/`Final`).
- Nomes podem vir com `&amp;` no lugar de `&` (é do dado; o original mostra igual).
- Volume: um mês de Porto Real (≈33 mil notas) executa em ~1 min e dá ~1.900 páginas em PDF.
