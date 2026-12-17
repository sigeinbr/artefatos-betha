---
data: '2026-12-17'
sistema: folha
status: validada
origem: 2026-12-17-itaguai-faltas-classificacao-divergente
tags: [afastamentos, faltas, unidade, abono, competencia, selecaoAvancada, toBoolean]
---

# Faltas: tipo "EM DIAS/EM HORAS" x `unidade` do lançamento; abono e desconto

**Descoberta (campos de `Dados.pessoal.v2.afastamentos`, lidos na API de metadados e usados numa execução "Concluído"):**
- `unidade` (enum `UnidadeTempo`: `HORAS`, `DIAS`, `SEMANAS`, `MESES`...), `quantidade`, `quantidadeDias` (BigDecimal; para falta em horas, 24 h = 7,5 dias).
- `decorrente` (enum: `FALTAS`, `ACIDENTE_DOENCA`, `LICENCA`, `CEDENCIA`, `OCORRENCIA_DISCIPLINAR`, `FERIAS`, `RESCISAO`, `REINTEGRACAO`); `tipoAfastamento.classificacao` tem o valor `FALTA`.
- Abono: `abonar` (Boolean), `competenciaAbono` (YearMonth), `quantidadeAbono`. Desconto: `descontar` (Boolean), `competenciaDesconto` (YearMonth). **Não existe campo de data do abono**; o "quando" é a `competenciaAbono`.
- O critério `decorrente = 'FALTAS' and tipoAfastamento.classificacao = 'FALTA'` funciona sem aspas nos enums de data e com aspas nos enums de texto.

**Armadilha:** competência sem valor chega como `1800-01` (igual a `fimAfastamento` = `01/01/1800`). Para imprimir vazio: `(c && !("" + c).startsWith('1800')) ? ("" + c) : ''`.

**Regra de divergência usada:** o tipo cadastrado como "FALTA (EM HORAS)" espera `unidade = HORAS`; "FALTA (EM DIAS)" espera `DIAS`. Em Itaguaí, no período de 01/01 a 16/12/2026, 1.213 de 3.602 lançamentos estavam com tipo "EM HORAS" e unidade `DIAS`.

**Seleção avançada como parâmetro:** lista múltipla dinâmica, categoria `Geral`, fonte "Listagem de seleção avançada" (v2), valor `id`, descrição `descricao`. No script: `parametros.selecaoAvancada?.selecionados` → `"id in (...)"` → `busca(..., parametros: [selecaoAvancada: filtro])`.

**Parâmetro Sim/Não:** lista simples estática com valores `false` (padrão, "Não") e `true` ("Sim"); no script, `("" + (parametros.p_x?.selecionado?.valor ?: 'false')).toBoolean()` (dica do técnico).
