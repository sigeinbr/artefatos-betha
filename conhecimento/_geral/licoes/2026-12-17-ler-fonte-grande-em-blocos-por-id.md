---
data: '2026-12-17'
sistema: _geral
status: validada
origem: 2026-12-17-porto-real-receita-diversa-varias-pessoas
tags: [desempenho, busca, paginacao, percorrer, volume]
---

# Fonte com mais de 10 mil linhas: leia em blocos por faixa de id

**Erro:** `percorrer(fonte.busca(criterio: ...))` sobre centenas de milhares de linhas não terminava (cancelado aos 37 min). Uma sonda mostrou o ritmo caindo: as primeiras 10 mil dívidas em 4 s e as seguintes a cerca de 1 minuto por 10 mil; um trecho de 10 mil débitos levou 18 min.

**Causa (provável):** a busca pagina por posição, e cada página avançada custa mais que a anterior.

**Correção:** busque a partir do último id lido, em ordem, e pare no tamanho do bloco. 200 mil linhas em 44 s; o script inteiro (515 mil linhas) em 4 min.
```groovy
BLOCO = 5000
ultimo = 0
lidos = BLOCO
while(lidos == BLOCO){
  lidos = 0
  percorrer(fonte.busca(criterio: "$criterio and id > $ultimo", ordenacao: "id asc", campos: campos)){ x ->
    lidos++
    ultimo = x.id
    // ... usa x
    se(lidos >= BLOCO){ parar() }
  }
}
```
O critério precisa aceitar `id` e o campo `id` precisa estar em `campos`. Visto em `Dados.tributos.v2.debitos` e `dividas`.
