---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: tributos
tipo: relatorio
recebido_em: 2026-12-10
tecnico: gabriel.maia
---

# Maiores contribuintes devedores com filtros múltiplos e endereço

## Pedido do cliente (texto original)

> Existe o relatório [Tributos] Relação dos Maiores Contribuintes Devedores. Fazer os filtros de Tipo de lançamento e Crédito tributário serem múltiplas opções selecionáveis, além de trazer o endereço dos devedores na tela. Copiar o original e fazer na base Custom.

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Manter o relatório original "[Tributos] Relação dos Maiores Contribuintes Devedores" (relatório 178033, Betha) | layout | mesmos parâmetros, colunas, totais e ordenação por valor total decrescente |
| 2 | Tipo de lançamento com várias opções selecionáveis | filtro | parâmetro `tipo` (Débitos, Dívidas, Parcelamentos) |
| 3 | Crédito tributário com várias opções selecionáveis | filtro | parâmetro `creditoTributario`; sem escolha = todos |
| 4 | Endereço do devedor | coluna | endereço principal do contribuinte, em uma linha |

## Decisões sobre ambiguidades

- Cliente/entidade? → Porto Real = PREFEITURA MUNICIPAL DE PORTO REAL.
- Qual endereço? → o principal do cadastro do contribuinte (`contribuinte.enderecos`), em uma linha.
- Teste pedido pelo técnico → 10 maiores devedores, com os créditos tributários que têm "ISS" no nome.
