---
data: '2026-12-15'
sistema: tributos
status: validada
origem: 2026-12-15-porto-real-levantamento-geral-divida
tags: [pagamentos, parcelamentos, tipoPagamento, conferencia]
---

# Pagamento tem mais tipos que NORMAL e INDEVIDO

**Erro:** filtrar `pagamentos.detalhes` por `tipoPagamento` NORMAL e INDEVIDO deixou de fora parte do pago em parcelamento.

**Causa:** o enum `TipoPagamento` tem também `SEM_PARCELA`, `PAGOS` (Parcela paga), `PARCELADO`, `CANCELADA`, `ELIMINADA`, `SUSPENSA`, `REMIDA`, `ISENTO` e `INSCRITA`. No parcelamento, `PAGOS` aparece de verdade.

**Correção:** não filtre; leia o tipo e mostre o resto em linha própria. Pergunte ao técnico se entra no total (nesta demanda, não entra). `tipoPagamento` é filtrável em `pagamentos.detalhes`, mas não é campo dele ("O campo 'tipoPagamento' não existe em 'PagamentoDetalhado'"): está em `pagamento(...)`.

```groovy
campos: "id, pagamento(dataPagamento, tipoPagamento), creditoTributario(id, descricao), valorPagoLancado"
tipo = "${p.pagamento.tipoPagamento?.valor}".toString()
```

Na conferência, some **sem** o filtro de tipo: foi isso que mostrou a falta.
