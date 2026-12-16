---
data: '2026-12-16'
sistema: folha
status: validada
origem: 2026-12-15-itatiaia-matriculas-sem-endereco-bairro
tags: [historico-pessoa, endereco, get, post, lote, service-layer]
---

# Para mudar um campo da pessoa: GET do `historico-pessoa/<id>`, troca o campo e devolve tudo no POST

**Sintoma:** o POST de `historico-pessoa` montado só com campos da fonte `Dados.pessoal.v2.pessoaFisica` falhou (`raca`/`corOlhos` vazios viram valor inválido de enum) e, se passasse, criaria um histórico sem telefones, contas bancárias, filiações e campos adicionais.

**Causa:** com `criacaoNovoHistoricoCorrente: true` o histórico novo vale só pelo que vai no JSON. A fonte `Dados` não traz tudo.

**Correção:** `GET <urlBase>historico-pessoa/<id>` (com a barra; sem ela a API responde "Não foi possível identificar o tipo do lote"), copiar o JSON para um mapa novo, trocar só o campo (`enderecos`), pôr `criacaoNovoHistoricoCorrente = true` e `inicioVigencia` = hoje (`yyyy-MM-dd HH:mm:ss`, o histórico antigo fica preservado) e devolver `[[idIntegracao: cpf, idGerado: id, conteudo: mapa]]` no POST. Não filtrar campos nulos com `findAll` de duas variáveis: o JSON saiu sem objeto válido.

**Como evitar:** em alteração de pessoa, partir sempre do GET do Service Layer, não da fonte `Dados`.
