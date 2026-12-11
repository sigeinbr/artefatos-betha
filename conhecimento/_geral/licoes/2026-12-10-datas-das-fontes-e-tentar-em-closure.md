---
data: '2026-12-10'
sistema: _geral
status: validada
origem: 2026-12-10-porto-real-empresas-sem-nfse
tags: [bfc, datas, format, tentar, tratar, closure, primeiro, busca]
---

# Datas das fontes viram "Thu Jun 09 ..." em texto; `tentar` dentro de função falhou; `primeiro: true` pode trazer registro que não casa

**1. Data como texto.** Campos `LocalDate`/`LocalDateTime` das fontes (ex.: `dtEfeito`, `dtRegistro`, `dhInicioAtividade`) chegam como objeto de data. `"${d}".take(10)` dá `Thu Jun 09` (dia da semana), não `2016-06-09`, e a comparação em texto falha sem erro (no caso, todos os registros caíram fora do filtro).
Correção: `d ? d.format('yyyy-MM-dd') : ''`, e compare com `dataFinal.format('yyyy-MM-dd')`.

**2. `tentar { } tratar { }` dentro de uma função chamada milhares de vezes** (para ler `x?.valor` de um enum que às vezes vem como texto) parou a execução com "Houve um erro ao referenciar uma propriedade nula", apontando a linha do `retornar` da função. Correção: sem `tentar`. Saiba de antemão o formato de cada fonte (texto → `"${x}"`; objeto → `x?.valor`). Para descobrir o formato, um diagnóstico com `suspender "debug: ${campo}"` mostra `NORMAL` (texto) ou `[valor:SIM, descricao:Sim]` (objeto).

**3. `busca(..., primeiro: true)` com filtro por campo aninhado** (`dadosPrestador.inscricao in (...)`) devolveu uma nota também para CNPJs sem nota. Só a conferência do campo devolvido separou os casos: `achou && soDoc(achou.dadosPrestador?.inscricao) == cnpj` deu 0 de 20 na amostra e 5 de 5 no controle. Numa checagem por amostra, sempre confira o campo do registro devolvido, não só se veio algum.

Visto em: `demandas/2026-12-10-porto-real-empresas-sem-nfse/` (e-Nota, Porto Real).
