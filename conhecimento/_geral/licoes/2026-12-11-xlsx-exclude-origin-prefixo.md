---
data: '2026-12-11'
sistema: _geral
status: validada
origem: 2026-12-11-porto-real-relatorio-empresas-sem-nfse
tags: [jrxml, xls, xlsx, exportacao, exclude-origin, planilha]
---

# Planilha limpa: o exclude.origin do XLSX usa o prefixo `export.xlsx.`

**Descoberta:** para tirar cabeçalho de página, rodapé e total da planilha, as propriedades `net.sf.jasperreports.export.xls.exclude.origin.*` valem só para **XLS**. Na exportação **XLSX** elas são ignoradas: a planilha sai com o brasão, o cabeçalho da entidade e as colunas espalhadas (no teste: 17 colunas e 91 células mescladas para um relatório de 5 colunas). O filtro de origem lê o prefixo do exportador, que no XLSX é `net.sf.jasperreports.export.xlsx.`.

As demais propriedades (`export.xls.sheet.names.all`, `remove.empty.space.*`, `detect.cell.type`, `one.page.per.sheet`) valem para os dois com o prefixo `xls`: a aba saiu com o nome certo no XLSX.

**Como usar (validado: XLSX com 1 cabeçalho + 25 linhas, 5 colunas, 0 mesclas):** declare as duas variantes no relatório.

```xml
<property name="net.sf.jasperreports.export.xls.exclude.origin.band.1" value="pageHeader"/>
<property name="net.sf.jasperreports.export.xls.exclude.origin.band.2" value="pageFooter"/>
<property name="net.sf.jasperreports.export.xls.exclude.origin.band.3" value="summary"/>
<property name="net.sf.jasperreports.export.xls.exclude.origin.keep.first.band.4" value="columnHeader"/>
<property name="net.sf.jasperreports.export.xlsx.exclude.origin.band.1" value="pageHeader"/>
<property name="net.sf.jasperreports.export.xlsx.exclude.origin.band.2" value="pageFooter"/>
<property name="net.sf.jasperreports.export.xlsx.exclude.origin.band.3" value="summary"/>
<property name="net.sf.jasperreports.export.xlsx.exclude.origin.keep.first.band.4" value="columnHeader"/>
```

Para a tabela não se espalhar, as colunas do `columnHeader` e do `detail` devem ter os mesmos `x` e `width`.

**Conferir sem baixar:** no detalhe do relatório, o link do resultado está nas notificações (`li[bf-notification-message] a[href]`); `fetch(href)` funciona na página (sem `credentials: 'include'`, que dá erro de CORS no redirecionamento para o S3). O XLSX é um zip: leia `xl/worksheets/sheet1.xml` com `DecompressionStream('deflate-raw')` e conte `<row>`, `<mergeCell>` e as colunas. Os textos vêm inline (`<is><t>`), sem `sharedStrings.xml`.
