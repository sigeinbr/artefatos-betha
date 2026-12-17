---
data: '2026-12-17'
sistema: folha
status: validada
origem: 2026-12-17-itatiaia-cnab-itau-matricula-contrato
tags: [cnab, itau, matricula, contrato, arquivo-banco]
---

# CNAB 240 Itaú: matrícula e matrícula/contrato saem iguais no "SEU NÚMERO"

**Sintoma:** duas matrículas da mesma pessoa (ex.: 100594 aposentada e 100594/1 pensionista) saem com o mesmo identificador no registro de detalhe, e o banco registra só um pagamento (o outro volta para a conta).

**Causa:** nos scripts "Arquivo de Crédito em Banco- Itaú - CNAB 240" o campo "SEU NÚMERO" (20 posições) usa só `codigoMatricula.numero`; o contrato está comentado: `numeroContrato = matriculaNumero //+ "" + matriculaContrato`.

**Correção / como usar:** montar `matricula/contrato` quando o contrato for diferente de 0 e nulo (`codigoMatricula.contrato` já vem na consulta). O campo comporta. O ConsigFacil tem o parâmetro `formatoMatricula` com `MATRICULA_BARRA_CONTRATO` para o mesmo fim.

**Como comparar um script do cliente com o exemplo:** calcular o sha256 do `getValue()` do CodeMirror (normalizando `\r`) e comparar com `sha256sum` do arquivo em `exemplos/`; se for igual, dá para classificar o arquivo local sem baixar o código.
