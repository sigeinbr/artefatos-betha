---
data: '2026-12-17'
sistema: tributos
status: validada
origem: 2026-12-17-porto-real-itbi-base-calculo
tags: [itbi, transferenciasImoveis, compra, base-de-calculo, financiado, entrada, data-vazia]
---

# Base de cálculo, entrada e financiado no ITBI

**Descoberta:** em `Dados.tributos.v2.transferenciasImoveis.compra`:

- `vlDeclarado` é a base de cálculo do ITBI (validado em um município, num ano inteiro).
- `vlVendaAVista` é o valor à vista; quando `vlFinanciado > 0`, é o valor da entrada.
- `vlFinanciado` é a parte financiada. Alíquotas em `dadosVenda.item`: `aliquotaVista` e `aliquotaFinanciado`.
- Em geral, `vlVendaAVista + vlFinanciado = vlDeclarado` e `vlItbi` é a soma de cada parte pela sua alíquota. Em alguns ITBIs sem financiamento, o à vista é menor que o declarado e o `vlItbi` segue o **declarado**. Não calcule a base somando as partes.

**Data vazia:** `dataTransferencia` de ITBI ainda não transferido vem como 01/01/1800.

```groovy
dataTransferencia = Datas.formatar(it.dataTransferencia, "dd/MM/yyyy")
se (dataTransferencia == "01/01/1800") { dataTransferencia = "" }
```

**Atenção:** na fonte "Listagem de ITBI", `comentario` só é iniciado uma vez, fora do laço. ITBI sem comentário repete o do anterior.

**Conferir um PDF inteiro sem baixar:** na aba do PDF, `fetch(location.href)`, descomprima os streams com `DecompressionStream('deflate')` e some os textos pela posição x da coluna. Nos PDFs desse relatório, cada caractere é um código de 2 bytes + 29.
