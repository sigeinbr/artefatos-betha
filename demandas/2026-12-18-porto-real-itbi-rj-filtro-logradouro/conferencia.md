---
demanda: 2026-12-18-porto-real-itbi-rj-filtro-logradouro
veredito: aprovado
conferido_em: 2026-12-18
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Listagem de ITBI [RJ] com filtro de logradouro do imóvel

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Partir do "Listagem de ITBI [RJ]" (relatório 3193775, fonte 9394981) | relatório copiado (COPIAR) com o mesmo .jrxml, colunas e parâmetros; fonte copiada como `[AGENTE] Fonte - Listagem de ITBI [RJ]` (código original guardado em `fonte-original.groovy`, mesmo SHA-256 do Studio) | sim |
| 2 | Filtro por logradouro | parâmetro do relatório "Logradouro do imóvel" (lista simples, fonte "Listagem de logradouros por entidade", valor `id`) → parâmetro `logradouro` da fonte → `funcaoLogradouro`: imóveis com `logradouro.id` escolhido × itens de ITBI do ano → `codigo in (...)` | sim |
| 3 | Endereço do imóvel (pedido do técnico durante a demanda) | campo `enderecoImovel` na lista `geral` da fonte (`enderecoFormatado` de `imoveis`, com cache por imóvel) → linha "ENDEREÇO:" na célula de detalhe do .jrxml, entre os dados do imóvel e o comentário | sim |

## Totais

Ano de cadastro 2025, logradouro 68 / R / FERNANDO BERNARDELLI (id 19350174).

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| ITBIs listados (relatório v2, sem endereço) | 9 (3 páginas: 4 + 4 + 1) | 9 ITBIs com imóvel nesse logradouro | 0 |
| ITBIs listados (relatório v3, com endereço) | 9 (3 páginas: 3 + 3 + 3) | 9 | 0 |
| ITBIs da v3 com endereço preenchido no logradouro escolhido | 9 de 9 (todos na Rua Fernando Bernardelli) | — | — |

Consulta independente: `[AGENTE] Conferência - tributos` (script 9391555, versão 32), executada em 2026-12-18 no contexto de Porto Real. Rota usada: o caminho inverso ao da fonte. Parte de todos os itens de ITBI do ano, busca o logradouro de cada imóvel em lotes (`imoveis` com `id in (...)`) e conta os códigos de ITBI distintos por logradouro. Saída: 233 ITBIs (o mesmo total da base de 10/12), 222 imóveis, todos com logradouro, e 108 logradouros. O maior é o 71 PASCHOINA LANÇONI TAVERNARI (11); o segundo é o 68 FERNANDO BERNARDELLI (9).

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Ano de Cadastro | 2025 |
| Logradouro do imóvel | 68 / R / FERNANDO BERNARDELLI |
| demais | (vazios) |

## Execuções

- Fonte `[AGENTE] Fonte - Listagem de ITBI [RJ]` (script 9395298) versões 2 (filtro) e 3 (endereço): https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9395298, publicada. O código do VISUALIZAR tem o mesmo SHA-256 de `fonte.groovy`.
- Relatório `[AGENTE] Listagem de ITBI [RJ]` (relatório 3193904) versões 2 (filtro) e 3 (endereço, .jrxml novo): https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/relatorio/3193904. As duas deram Concluído em Porto Real (6,4 s e 6,1 s). "Permite acesso externo": Não.

## Observações para o técnico

- A fonte [RJ] já lia `parametros.logradouro`, mas chamava `funcaoLogradouro`, que não existia. A cópia implementa a função (mesma lógica do bairro) e passa o ano de cadastro, como no bairro.
- O .jrxml já declarava `logradouro_map` e limpava o JSON da linha "Parâmetros". Para o endereço, a célula de detalhe passou de 39 para 51 px: a linha "ENDEREÇO:" ficou em y=23 e o comentário desceu para y=36. Por isso cabem 3 ITBIs por página, e não mais 4.
- ITBI rural (sem imóvel urbano) sai com o endereço em branco. Esse caso não apareceu no teste.
- A lista de logradouros da entidade em Porto Real tem muitos nomes repetidos e com erro de digitação. A busca "BERNARDELLI", por exemplo, traz 18 logradouros: "68 / R / FERNANDO BERNARDELLI", "20205 / R / AV. FERNANDO BERNARDELLI", "25245 / R / FERANADO BERNARDELLI"... Isso vem do cadastro do cliente. O filtro traz só os imóveis ligados ao logradouro escolhido, por isso o código aparece antes do nome.
- ITBI sem imóvel urbano (rural, `imovel.id = 0`) não aparece quando o filtro de logradouro é usado.
- Os dois filtros (bairro e logradouro) podem ser usados juntos: os critérios se somam com `and`.
