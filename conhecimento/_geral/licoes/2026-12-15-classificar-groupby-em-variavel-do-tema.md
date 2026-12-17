---
data: '2026-12-15'
sistema: _geral
status: validada
origem: 2026-12-15-itaguai-relacao-resto-a-pagar
tags: [classificar, falso positivo, groupBy]
---

# `classificar.py` dá "grava" quando a variável do tema recebe o resultado da busca

**Erro:** `linha 162: operação de tema 'groupBy' (fonteLiq.groupBy()` → `grava`, numa fonte só de leitura (Relação de Resto a Pagar da Betha).
**Causa:** `fonteLiq = Dados.contabilidade.v1.liquidacoesEmpenhos` vira um apelido do tema. Depois o código faz `fonteLiq = fonteLiq.busca(...)` e chama `fonteLiq.groupBy{...}`, que é o `groupBy` da lista em Groovy. O classificador não acompanha a troca de valor e lê como operação de tema.
**Correção:** guardar o resultado numa variável nova (`def liqBuscadas = fonteLiq.busca(...)`; `liqBuscadas.groupBy{...}`). O comportamento não muda e o classificador passa a dar `so_leitura`. Antes de renomear, leia o trecho e confirme que é mesmo uma coleção: na dúvida, continua "grava".
