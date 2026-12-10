---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: tributos
tipo: relatorio
recebido_em: 2026-12-10
tecnico: gabriel.maia
---

# Listagem de ITBI com filtro de bairro do imóvel

## Pedido do cliente (texto original)

> Pegue o relatório de [Tributos] Listagem de ITBI e adicione um filtro de bairro do imóvel; copie e faça na base Custom, pode usar a PM Porto Real de exemplo.

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Manter o relatório "[Tributos] Listagem de ITBI" (relatório 769111, fonte 2803940, flexibilizados pela Betha) | layout | mesmas colunas, parâmetros e .jrxml |
| 2 | Filtro de bairro do imóvel | filtro | parâmetro `bairro` (lista simples dos bairros); traz só os ITBIs com algum imóvel no bairro escolhido |

## Decisões sobre ambiguidades

- Cliente/entidade? → Porto Real = PREFEITURA MUNICIPAL DE PORTO REAL (exemplo indicado pelo técnico).
- "Bairro do imóvel" → o bairro do cadastro imobiliário (`Dados.tributos.v2.imoveis`, `bairro.id`) de cada imóvel do ITBI (agente). ITBI só rural (sem imóvel urbano, `imovel.id = 0`) não entra quando o filtro é usado.
- A fonte original já lia `parametros.bairro` e chamava `funcaoBairro`, mas essa função não existia e o relatório não tinha o parâmetro: o filtro nunca funcionou (agente). A cópia implementa `funcaoBairro`. O `logradouro` tem o mesmo problema e ficou como está, porque não foi pedido.
- O .jrxml já declarava `bairro_map` e imprime os filtros por `RELATORIO_PARAMETROS`: não precisou mudar.
