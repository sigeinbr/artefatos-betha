---
data: '2026-12-10'
sistema: _geral
status: validada
origem: demandas/2026-12-10-porto-real-notas-sem-quebra-prestador
tags: [relatorio-padrao, jrxml, sortfield, group, copiar]
---
# Relatório de origem Padrão: novo modelo mudando só o .jrxml

**Descoberta:** relatórios com "Origem da fonte: Padrão" não mostram o Groovy da fonte; a cópia `[AGENTE]` só permite trocar o .jrxml (RELATÓRIO → arquivo). Tirar um `<group>` deixa as linhas na ordem que a fonte entrega, que pode não ser a pedida.

**Correção / como usar:** ordenar no próprio .jrxml com `<sortField name="..."/>` (logo depois dos `<field>`, antes das `<variable>`; o JasperReports ordena o data source antes de preencher). Comece pelo campo do grupo que continua (ex.: competência), depois a ordem pedida. Remova também as variáveis com `resetGroup` do grupo tirado. Confira no PDF a primeira e a última página e se os totais do rodapé fecham entre si.
