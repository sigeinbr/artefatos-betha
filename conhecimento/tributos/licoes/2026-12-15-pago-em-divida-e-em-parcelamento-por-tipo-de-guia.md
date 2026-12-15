---
data: '2026-12-15'
sistema: tributos
status: validada
origem: 2026-12-15-porto-real-levantamento-geral-divida
tags: [pagamentos, dividas, parcelamentos, desempenho]
---

# Pago em dívida e em parcelamento: `pagamentos.detalhes` por `tipoGuia`

**Descoberta:** `tipoGuia = 'DIVIDA_ATIVA'` traz o pago direto na dívida e `tipoGuia = 'PARCELAMENTO'`, o pago no acordo. No parcelamento, `divida.id > 0` deixa só o que veio de dívida (sem ele entram débitos do exercício e taxas do acordo).

```groovy
criterio: "dataPagamento >= ${di} and dataPagamento <= ${df} and tipoGuia = 'PARCELAMENTO' and divida.id > 0 and dataHoraEstorno is null"
```

**Acréscimos:** some os dois campos de cada um (`valorPagoJuros` + `valorPagoJurosParcelado`, e o mesmo para correção e multa).

**Desempenho:** pedir `divida(id, creditoTributario(...))` nos campos levou a fonte a 1min43. Com o `creditoTributario(id, descricao)` do próprio pagamento, caiu para cerca de 20 s, e a conferência não achou crédito divergente entre os dois.
