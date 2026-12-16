---
data: '2026-12-15'
sistema: contabil
status: validada
origem: 2026-12-15-porto-real-indice-educacao
tags: [rreo, anexo8, mde, educacao, desempenho, balanceteMensalEmpenhos, componente]
---

# Índice de educação (L29 do Anexo 8) sem montar o anexo inteiro

**Descoberta:** o `componente_rreo_anexo8_2026_rj` faz uma busca por mês e monta todos os quadros. Para o índice bastam as linhas 3, 4, 11, 18, 19, 20, 26, 27 e 30.1. Uma fonte só com elas deu os mesmos valores em 4 períodos e rodou cerca de 4 vezes mais rápido.

**Fórmula do componente:** L28 = L22 + L23 − L24 − L25 − L26 − L27; L29 = L28 ÷ L3. L22 é a liquidada até o 5º bimestre e a empenhada no 6º. L26 só existe no 6º.

**O que acelerou:**
- `mes <= $mes` numa busca só, em vez de uma por mês (`movimentacaoBalanceteMensalReceita`, `balanceteMensalEmpenhos`);
- `entidade.id in (...)` em vez de uma busca por entidade (só `saldosDisponibilidadeRecursos` ficou por entidade);
- filtrar a receita pelas naturezas usadas;
- consultar a disponibilidade só quando ela muda o resultado (6º bimestre ou cancelamento de restos).

**Campos confirmados em `balanceteMensalEmpenhos`:** `mes`, `despesa(subfuncao.numero, natureza.numero)`, `recursoValidoExercicio.id`, `empenho(natureza.numero, recursoVinculo.recurso.id, recursoVinculoDetalhamento.recurso.id)`, `valorEmpenhado`, `valorLiquidado`, `valorPago`. Filtros: `resto = false`, `despesa.funcao.numero`.

**Conferir um anexo:** importe o componente oficial num script de conferência, chame a função com os mesmos parâmetros e devolva as linhas por `suspender(...)`.

**Cuidado:** no laço de consórcios, o componente usa a variável `subfuncao` da última despesa lida, e não `b.subfuncao`.
