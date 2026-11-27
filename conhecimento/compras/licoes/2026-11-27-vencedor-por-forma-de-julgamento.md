---
data: '2026-11-27'
sistema: compras
status: validada
origem: 2026-11-27-itatiaia-economicidade-licitacoes
tags: [vencedor, julgamento, item, lote, global, homologado]
---

# Proposta vencedora: o caminho muda com a forma de julgamento

**Descoberta:**
- Buscar em `processosAdministrativos.participantes.itens` com `participanteClassificacao.situacao in ('VENCEU','CREDENCIADO')` só funciona para julgamento **por ITEM**.
- No **LOTE**, a proposta do item não tem `participanteClassificacao`: a busca devolve zero.
- No **GLOBAL**, a classificação VENCEU fica numa só linha das propostas do vencedor. Somando por ela, perdem-se os outros itens. Num caso, de 18 itens, só 1 tinha a classificação.

**Como fazer** (`formaJulgamento.tipoJulgamento` do processo):
- **ITEM:**
  ```groovy
  participantes.itens.busca(criterio: "processoAdministrativo.id in (...) and participanteClassificacao.situacao in ('VENCEU','CREDENCIADO')", campos: "valorTotal, item(id, total), processoAdministrativo(id)")
  ```
- **LOTE:**
  - vencedor por lote: `participantes.classificacoes` com `situacao in (...)`, campos `participante(id), lote(numeroLote)`;
  - depois, `participantes.itens` com `participante.id in (...)`, somando só os itens cujo `item.loteItem.id.processoAdministrativoLote.numeroLote` é um lote que esse participante venceu.
  - Conferido também pelo caminho `processosAdministrativos.lotes.itens` + `lote.id`: o mesmo valor nos 42 processos.
- **GLOBAL:**
  - vencedor em `Dados.compras.v1.processosAdministrativoGlobal.participantes.itens` com `situacao in (...)`;
  - depois, **todos** os itens do participante em `participantes.itens`, com `participante.id in (...)`.

O mesmo desenho está em `exemplos/compras/demonstrativo-de-economicidade`. A fonte da demanda (`demandas/2026-11-27-itatiaia-economicidade-licitacoes/fonte.groovy`) junta os três caminhos e soma por processo.
