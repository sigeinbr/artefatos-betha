---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: tributos
tipo: relatorio
recebido_em: 2026-12-18
tecnico: gabriel.maia
---

# Listagem de ITBI [RJ] com filtro de logradouro do imóvel

## Pedido do cliente (texto original)

> Pegue o Listagem de ITBI [RJ] e adicione um filtro por logradouro.

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Manter o relatório "Listagem de ITBI [RJ]" | layout | mesmas colunas, parâmetros e .jrxml |
| 2 | Filtro de logradouro do imóvel | filtro | parâmetro `logradouro` (lista simples dos logradouros); traz só os ITBIs com algum imóvel no logradouro escolhido |
| 3 | Endereço do imóvel no relatório | coluna | pedido do técnico durante a demanda: linha "ENDEREÇO:" abaixo de cada imóvel, com o `enderecoFormatado` do cadastro imobiliário |

## Decisões sobre ambiguidades

- Cliente/entidade? → PREFEITURA MUNICIPAL DE PORTO REAL (técnico, 2026-12-18).
- Logradouro de quem? → do imóvel transferido (técnico, 2026-12-18).
- Endereço do imóvel (pedido do técnico no meio da demanda) → `enderecoFormatado` de `Dados.tributos.v2.imoveis` (logradouro, nº, complemento, bairro, CEP), numa linha própria abaixo dos dados do imóvel e acima do comentário, porque a linha de colunas já ocupa a largura toda (agente). ITBI rural (sem imóvel urbano) fica com o endereço em branco.
