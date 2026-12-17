---
data: '2026-12-17'
sistema: folha
status: validada
origem: 2026-12-16-itaguai-afastamentos-pmi-observacao
tags: [executar, relatorio, rascunho, fonte-dinamica, jrxml]
---

# Dois relatórios com os mesmos parâmetros não rodam ao mesmo tempo

**Sintoma:** execução da versão publicada terminou em 0,6 s com ERRO: "Já existe uma outra execução desde script com os mesmos parâmetros em andamento, favor aguardar a sua conclusão."

**Causa:** o agente executou o rascunho (EXECUTAR do editor) e, em seguida, a versão publicada com os parâmetros padrão. A fonte de Afastamentos é lenta; a execução do rascunho ficou em "Preparando" por mais de 4 min e travou a seguinte.

**Correção / como usar:** testar uma só vez por conjunto de parâmetros. Para repetir enquanto a anterior roda, mudar um parâmetro (por exemplo, o período). Não executar o rascunho e a versão publicada com os mesmos valores. Para testar o layout, prefira um período curto e uma matrícula: a execução termina em segundos.

**Jrxml:** para abrir espaço para uma coluna nova numa página de 802 px já ocupada, mudar `x` e `width` dos elementos do cabeçalho e do detalhe pelo `uuid`, e dar `isStretchWithOverflow="true"` ao campo de texto longo. A edição por script (Python) e o `xml.dom.minidom.parseString` antes de subir evitam arquivo inválido.
