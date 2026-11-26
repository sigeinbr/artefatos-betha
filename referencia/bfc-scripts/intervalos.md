---
origem: https://studio.ajuda.betha.cloud/extensoes/scripts/bfc-script/intervalos
baixado_em: '2026-11-26'
---

# Intervalos

Intervalos permitem que você crie uma lista de valores sequenciais podendo ser utilizados como listas. A notação define um intervalo, do primeiro item até o último. Intervalos definidos com a notação.< incluem o primeiro valor, mas não o último valor.

```
//Cria um intervalodias = 1..3 //Percorre um intervalo    percorrer(dias){    imprimir item} //Percorre um intervalo        percorrer(4..7){    imprimir item    } //Percorre um intervalo de forma decrescentepercorrer(8..7){    imprimir item    } //Percorre um intervalo decrescente desconsiderando o último valorpercorrer(6..<4){    imprimir item    }
```

 
O comando percorrer possui uma variável implícita para obter o valor da iteração chamada item.
