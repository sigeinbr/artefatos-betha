---
name: montar-jrxml
description: Gera o layout .jrxml (JasperReports) de um relatório Betha a partir do esquema da fonte dinâmica, partindo do modelo padrão Custom. Use dentro de nova-demanda depois que a fonte executar "Concluído".
---

# Montar o .jrxml

**Entrada:** o esquema da fonte (campos e tipos), os parâmetros do relatório, o título, os agrupamentos, as colunas na ordem pedida e os totais.
**Saída:** `demandas/<pasta>/relatorio.jrxml`, com XML bem formado.

## Passos
1. Copie `.claude/skills/montar-jrxml/modelo-custom.jrxml` para `demandas/<pasta>/relatorio.jrxml`.
2. Troque o `name` do `<jasperReport>` por um identificador sem espaço (por exemplo, `FornecedorEmpenho`).
3. **PARAMETROS:** um `<parameter>` por parâmetro do relatório:
   - seleção (lista/entidade/fornecedor) → `<nome>_map`, `java.util.Map`;
   - data → `org.threeten.bp.LocalDate`;
   - texto → `java.lang.String`.
   Os parâmetros não aparecem em lugar nenhum além de `$P{RELATORIO_PARAMETROS}` (linha "Filtros"), que a plataforma monta sozinha.
4. **CAMPOS:** um `<field name="<campo do esquema>" class="...">` por campo. Tipos: `caracter→java.lang.String`, `inteiro→java.lang.Long`, `numero→java.math.BigDecimal`, `data→java.util.Date`. O nome tem que ser **idêntico** ao do esquema.
5. **ORDENACAO:** `<sortField>` pelos campos de agrupamento e depois pela ordem pedida.
6. **TOTAIS / GRUPOS:** para cada total, crie uma variável `Sum`, uma geral e uma por grupo, se houver grupos. O grupo tem cabeçalho `"<b>Rótulo: </b>" + $F{campo}` (markup html) e rodapé com "Total de registros do grupo: " + `$V{<Grupo>_COUNT}` e os totais. Para o grupo aparecer no topo de cada página quando atravessa páginas, use `<group name="..." isReprintHeaderOnEachPage="true">` (pedido do técnico em 2026-11-27; validado no relatório de entradas do Almoxarifado).
7. **COLUNAS / DETALHE:**
   - as larguras somam 555 px;
   - texto à esquerda, números à direita;
   - dinheiro com `pattern="#,##0.00;-#,##0.00"`;
   - data com `pattern="dd/MM/yyyy"`;
   - texto vazio → "Não informado" em vermelho (veja o exemplo de Porto Real em `conhecimento/patrimonio/padroes.md`, quando houver).
   Com mais de 6 colunas ou mais de 700 px de conteúdo, mude para paisagem: `pageWidth="842" pageHeight="595" columnWidth="802"` e reposicione o cabeçalho (os campos da direita em x+247).
8. **Remova** os comentários de instrução do modelo.
   - O Studio exige a seção `<detail>`, mesmo vazia (`<band height="0"/>`), inclusive em layout só com crosstab.
   - Para Excel com uma coluna por item variável (eventos, meses...), use crosstab: `conhecimento/_geral/licoes/2026-11-30-excel-com-colunas-dinamicas-crosstab.md`.
   - Para a planilha (XLS/XLSX) sair só com a tabela, sem cabeçalho, rodapé nem total, declare `exclude.origin` com os prefixos `xls` **e** `xlsx`: `conhecimento/_geral/licoes/2026-12-11-xlsx-exclude-origin-prefixo.md`.
9. Valide: `python -c "import xml.etree.ElementTree as E; E.parse('demandas/<pasta>/relatorio.jrxml')"` → sem erro.

## No Studio
Suba o arquivo pelo diálogo RELATÓRIO do editor do relatório `[AGENTE]` (skill `operar-studio`, `criar_relatorio`). Se a execução falhar com erro de compilação do Jasper, a mensagem costuma citar o campo ou a expressão: corrija e suba de novo.
