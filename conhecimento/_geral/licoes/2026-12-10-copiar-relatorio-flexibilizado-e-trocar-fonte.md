---
data: '2026-12-10'
sistema: _geral
status: validada
origem: 2026-12-10-itaprev-listagem-pensionistas-dinamica
tags: [studio, copiar, flexibilizado, relatorio, fonte-dinamica, select2, parametros]
---

# Adaptar um relatório flexibilizado pela Betha: copiar relatório e fonte, e trocar a fonte do relatório

**Descoberta:** relatório e fonte flexibilizados pela Betha não têm EDITAR, mas têm **COPIAR**. O caminho que funcionou, tudo como `[AGENTE]` na Custom:

1. Detalhe da **fonte** → engrenagem → Copiar → `[AGENTE] Fonte - <título>`. A cópia traz código e parâmetros.
2. Detalhe do **relatório** → COPIAR → `[AGENTE] <título>`. A cópia traz o .jrxml, os parâmetros e o mapeamento, mas continua apontando para a fonte **original**.
3. Relatório `[AGENTE]` → EDITAR → **PROPRIEDADES** → "Script de fonte dinâmica": busca por JS no campo de busca (digite `AGENTE`) e `__sel` na fonte copiada → SALVAR. O mapeamento FONTE DINÂMICA continua válido se a fonte nova mantém os **mesmos nomes de parâmetro**; confira em FONTE DINÂMICA e salve de novo.
4. Ajuste os parâmetros do relatório (a lista estática `campos`, o padrão da `situacao`...) e PUBLICAR.

**Atenção:** os parâmetros do relatório e os da fonte são cópias separadas. Mudar só o da fonte não muda o que aparece no diálogo de execução.

**Técnicas do editor que funcionaram:**

- **Código longo no editor:** servidor local temporário em `127.0.0.1` não funcionou (o `fetch` da página ficou pendente e travou o renderer por 45 s). Colar o código como *template literal* pelo `javascript_tool` funciona: escape `${` como `\${` e confira o tamanho (`getValue().length`) contra o arquivo local. Para mudanças pequenas, use `cm.getValue().replace(trecho, novo)` e confira os trechos antes.
- **Lista múltipla estática no diálogo de execução (`Campos`):** `jQuery(cont.nextElementSibling).select2('data')` devolve as opções marcadas. Para marcar **todas**: `o=el.data('select2').opts; all=await new Promise(r=>o.query({term:'',page:1,element:el,matcher:o.matcher,callback:x=>r(x.results)})); el.select2('data',all); el.trigger('change')`.
- **Filtro avançado do parâmetro dinâmico:** no editor de script ele é um `textarea`; no de relatório é um CodeMirror (`.CodeMirror` visível, último). Para restringir a lista a pensionistas: `Criterio.onde('tipo').contidoEm(["'PENSIONISTA'"], [delimitador: ''])`.
- **Chips da Descrição de lista dinâmica:** remova pelo `.select2-search-choice-close` (`click` por JS). Às vezes só um chip sai por vez: confira a lista depois.
- **Entidade do cliente no seletor:** o nome digitado pelo técnico pode estar diferente do cadastro (ITAPREV × `ITAPREVI - ...`). Busque por parte do nome e leia a lista antes de escolher.
- **Resultado em PDF:** a última página tem o "Total Geral"; o PDF vem com uma página a mais que os registros quando o layout é uma página por registro. Para ir à última página, digite o número no campo de página (a tecla End não rola).

Visto também em: `demandas/2026-12-10-itaprev-listagem-pensionistas-dinamica/relatorio.jrxml` — o .jrxml baixado de um relatório copiado vira ponto de partida: troque a banda de detalhe e suba pelo diálogo RELATÓRIO. Todo campo novo da fonte precisa de `<field>` no .jrxml (senão: "Field not found"). Duas colunas = dois `jr:list` lado a lado sobre o mesmo subDataset; quebra de página por registro = `<break>` com `REPORT_COUNT > 1`.
