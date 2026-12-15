---
data: '2026-12-15'
sistema: tributos
status: validada
origem: 2026-12-15-porto-real-levantamento-geral-divida
tags: [dividas, cancelamento, estorno, prescricao, movimentacoes]
---

# Inscrição estornada também aparece como dívida CANCELADA

**Descoberta:** `dataCancelamento` no período com `situacaoDivida = 'CANCELADA'` traz os cancelamentos **e** as inscrições estornadas. O que separa os dois é `dataEstorno`.

```groovy
// cancelamento de fato
"dataCancelamento >= ${di} and dataCancelamento <= ${df} and situacaoDivida = 'CANCELADA' and dataEstorno is null"
// estorno de inscrição
"dataEstorno >= ${di} and dataEstorno <= ${df}"
```

- Filtre a data nula no critério. `d.dataEstorno ? a : b` dá verdadeiro mesmo sem data.
- Em `dividas.receitas`, `divida.dataInscricao` é filtrável, mas `divida.dataEstorno` não ("Invalid property <divida.dataEstorno>").
- Em `dividas.movimentacoes`, filtre por `tipoMovimentacao` (`INSCRICAO`, `ESTORNO_INSCRICAO`, `CANCELAMENTO`, `ESTORNO_CANCELAMENTO`, `PRESCRICAO`). Ler `x.tipoMovimentacao?.valor` com `campos:` deu "A propriedade valor não existe"; faça uma consulta por tipo.
- O `vlSaldo` do movimento de cancelamento pode vir 0 numa dívida cancelada com saldo. Para o valor cancelado, use `valorTributoAtual` da dívida.
