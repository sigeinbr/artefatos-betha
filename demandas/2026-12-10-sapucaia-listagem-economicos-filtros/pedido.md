---
cliente: Prefeitura de Sapucaia
entidade: PREFEITURA MUNICIPAL SAPUCAIA
sistema: tributos
tipo: relatorio
recebido_em: 2026-12-10
tecnico: gabriel.maia
---

# Listagem de econômicos com filtros de tipo de pessoa e NFS-e

## Pedido do cliente (texto original)

> No relatório [Tributos] Listagem de econômicos acrescentar os seguintes filtros:
> * Tipo de Pessoa (Física ou Jurídica);
> * Autorizado a emitir NFS-e (Sim ou Não).

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Partir de "[Tributos] Listagem de econômicos" (relatório 95628, fonte 66744, Betha) | base | cópia `[AGENTE]` dos dois; o resto do relatório não muda |
| 2 | Filtro Tipo de Pessoa (Física/Jurídica) | filtro | parâmetro `tipoPessoa`, lista estática FISICA/JURIDICA, opcional |
| 3 | Filtro Autorizado a emitir NFS-e (Sim/Não) | filtro | parâmetro `nfseAutorizado`, lista estática SIM/NAO, opcional |
| 4 | Mostrar se o econômico é autorizado a emitir NFS-e (pedido depois pelo técnico) | coluna | "Autorizado a emitir NFS-e: Sim/Não/(vazio)" ao lado de "Porte da empresa"; coluna nova no CSV |

## Decisões sobre ambiguidades

- Cliente/entidade? → Sapucaia = PREFEITURA MUNICIPAL SAPUCAIA, só para testar. Os artefatos ficam na Custom.
- Econômico sem marcação de NFS-e no cadastro → o técnico disse que "quando não tiver marcado vai ficar só ' '": os filtros são opcionais (vazio = sem filtro). "Sim" e "Não" trazem só os econômicos marcados com aquele valor; os sem marcação não entram em nenhum dos dois.
- Tipo de pessoa → é o `tipoPessoa` do contribuinte do econômico.
