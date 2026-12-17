---
data: '2026-12-17'
sistema: _geral
status: validada
origem: 2026-12-17-itaguai-faltas-classificacao-divergente
tags: [jrxml, upload, forecolor, falha-ao-carregar]
---

# "Falha ao carregar o arquivo JRXML" ao subir o .jrxml

**Erro:** o toast vermelho "Falha ao carregar o arquivo JRXML." aparece ao salvar o diálogo RELATÓRIO, sem mais detalhes. O XML estava bem formado.

**Causa:** o atributo `forecolor` foi colocado em `<font ... forecolor="#CC0000"/>`. No JasperReports a cor do texto é atributo do `<reportElement>`; o `<font>` não aceita. O Studio valida o arquivo contra o esquema e recusa.

**Correção:** `<reportElement x=".." y=".." width=".." height=".." forecolor="#CC0000"/>` e `<font fontName="Arial" size="8" isBold="true"/>`. Para destacar só alguns valores (ex.: DIVERGENTE em vermelho), use dois `textField` na mesma posição, cada um com `printWhenExpression` (um em vermelho, outro normal). Não é preciso `conditionalStyle`.

**Dica:** `E.parse` do Python só garante XML bem formado, não o esquema. Ao ver essa falha, procure atributos fora do lugar.
