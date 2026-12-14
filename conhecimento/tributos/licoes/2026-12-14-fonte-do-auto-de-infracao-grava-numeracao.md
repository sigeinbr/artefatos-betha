---
data: '2026-12-14'
sistema: tributos
status: validada
origem: 2026-12-14-custom-auto-de-infracao
tags: [gestao-fiscal, numeracao, grava, classificar, fonte-dinamica]
---

# A fonte padrão do termo de auto de infração grava a numeração do documento

**Descoberta:** "Script do auto de infração" (471476, Betha) chama `numeracao.gerar(parametros: [natureza: "AUTO_INFRACAO"], conteudo: "")` e depois `numeracao.armazenar(conteudo: [objectIdInstrumentoFiscal, natureza, ano, numero])`. Cada execução consome e registra um número de documento. `ferramentas/classificar.py` acusa `grava` pelo `.armazenar(conteudo:`.

**Correção / como usar:** numa fonte `[AGENTE]` derivada dela, tire as duas chamadas e use o número do próprio auto:

```groovy
numeroAuto = (txt(auto.sigla) != "" ? txt(auto.sigla) + "-" : "") + txt(auto.codigo) + "/" + txt(auto.ano)   // FISS-10/2026
```

Se o cliente precisar do número de documento do termo, a numeração volta, a fonte passa a gravar e o técnico é quem executa. Outros termos do Gestão Fiscal (intimação, termo de início, encerramento) provavelmente seguem o mesmo padrão: classifique antes de executar qualquer cópia.
