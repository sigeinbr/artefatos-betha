---
data: '2026-12-10'
sistema: nota-eletronica
status: validada
origem: demandas/2026-12-10-porto-real-notas-sem-quebra-prestador
tags: [listagem-notas-fiscais, parametro-obrigatorio, ordenacao, fonte-padrao]
---
# Listagem de notas fiscais (Padrão): o parâmetro "Ordenação" é obrigatório

**Descoberta:** na execução do relatório (e das cópias dele), o botão EXECUTAR fica desabilitado até preencher "Ordenação" (`sortFilter`). A ajuda do campo só diz "Ordenação das notas envolta por aspas simples".

**Correção / como usar:** o valor é `'<campo> asc|desc'` com aspas simples, por exemplo `'dhEmissao asc'` ou `'nroNota asc'`. Para descobrir valores de parâmetros de um relatório Padrão sem executá-lo, abra uma execução antiga dele: engrenagem da linha → Visualizar → **Parâmetros** (só leitura).
