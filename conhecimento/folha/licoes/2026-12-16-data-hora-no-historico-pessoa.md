---
data: '2026-12-16'
sistema: folha
status: validada
origem: 2026-12-15-itatiaia-matriculas-sem-endereco-bairro
tags: [historico-pessoa, data, lote, post]
---

# `historico-pessoa` recusa `inicioVigencia` com `T00:00:00.000`

**Sintoma:** o lote do `historico-pessoa` volta `ERRO` com "Falha ao deserializar o valor '2022-04-30T00:00:00.000' para LocalDateTime. Formatos aceitos: 'yyyy-MM-dd HH:mm:ss', 'yyyy-MM-dd'T'HH:mm[:ss.SSSXXXX]' ou 'yyyy-MM-dd'T'HH:mm:ss.SSSX'".

**Causa:** o campo `inicioVigencia` lido de `Dados.pessoal.v2.pessoaFisica` é `Date`. Ao passar por `JSON.escrever`, sai ISO sem fuso, que a API não aceita.

**Correção:** formatar antes de enviar: `d.formatar('yyyy-MM-dd HH:mm:ss')`. As datas simples (nascimento, emissão de documento) seguem em `yyyy-MM-dd`.

**Efeito:** o lote com erro não grava nada na pessoa. Teste sempre com 1 linha antes da carga.
