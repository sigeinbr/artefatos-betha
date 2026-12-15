---
data: '2026-12-15'
sistema: procuradoria
status: nao_validada
origem: 2026-12-15-resende-eproc-xml-vazio
tags: [eproc, soap, xml, integracao, script-grava]
---

# Retorno do EPROC: ler o envelope inteiro, não uma linha fixa

**Erro/descoberta:** `Erro ao executar função de leitura XML (proximo). Detalhes: Unexpected EOF in prolog at [row,col {unknown-source}]: [1,0]`. A posição `[1,0]` indica que o texto passado a `Arquivo.ler(texto, 'xml')` está **vazio**.

**Causa:** o script abria o retorno SOAP como CSV, pulava 6 linhas (sucesso) ou 1 (recusa) e lia uma só. Resposta em outro formato, erro SOAP ou resposta sem `<ns1:sucesso>` deixavam o texto vazio. A advertência tinha o mesmo defeito (pulava 1 linha). O erro vem **depois** do envio: o processo pode ter sido distribuído sem o número ser gravado.

**Correção / como usar:** recortar de `<...Envelope` até `Envelope>`, parar com a resposta na mensagem quando não houver XML ou `<sucesso>`, e tratar a advertência dentro de `tentar/tratar`. Código em `demandas/2026-12-15-resende-eproc-xml-vazio/script.groovy` (`extraiEnvelope`, `trataAdvertencia`).

**Como testar sem enviar:** rodar o trecho de leitura com respostas fictícias e mostrar o resultado com `suspender` (`teste-leitura-retorno.groovy`). `indexOf`, `lastIndexOf`, `substring`, `trim` e `tentar/tratar` funcionaram no BFC.

**Situação:** validado em memória e com um erro SOAP real (a mensagem do `faultstring` chegou ao técnico); falta a confirmação com uma resposta real do EPROC.
