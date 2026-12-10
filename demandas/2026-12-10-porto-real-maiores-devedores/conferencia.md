---
demanda: 2026-12-10-porto-real-maiores-devedores
veredito: aprovado
conferido_em: 2026-12-10
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Maiores contribuintes devedores com filtros múltiplos e endereço

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Manter o relatório original | cópia `[AGENTE]` do relatório 178033 e da fonte 118002 (versão 8). Cálculo de valores, totais e ordenação iguais aos do original | sim |
| 2 | Tipo de lançamento com várias opções | parâmetro `tipo` como Lista múltipla (estática: Débitos, Dívidas, Parcelamentos) no relatório e no script; lido em `parametros.tipo.selecionados.valor` | sim |
| 3 | Crédito tributário com várias opções | parâmetro `creditoTributario` como Lista múltipla (dinâmica, "Listagem de créditos tributários", valor `id`) no relatório e no script; filtro `creditoTributario.id in (...)`; sem escolha = todos | sim |
| 4 | Endereço dos devedores | coluna `enderecoContribuinte` = `enderecoFormatado` do endereço principal (`contribuinte.enderecos`, `principal = 'SIM'`; sem principal, o primeiro). Sai numa segunda linha, abaixo do nome | sim |

## Totais

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Número de registros | 10 | 10 | 0 |
| Débitos | 10.294.829,87 | 10.294.829,87 | 0 |
| Dívidas ativas | 4.765.532,61 | 4.765.532,61 | 0 |
| Parcelamentos | 0,00 | 0,00 | 0 |
| Valor total | 15.060.362,48 | 15.060.362,48 | 0 |
| Contribuintes com endereço principal | 10 de 10 com endereço na linha | 10 | 0 |

Consulta independente: `[AGENTE] Conferência - tributos` (script 9391555, versão 7), executada em PREFEITURA MUNICIPAL DE PORTO REAL: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9391555. Código em `conferencia.groovy`.

Rota: os mesmos 10 contribuintes, buscados **um crédito tributário por vez** (`creditoTributario.id = X and contribuinte.id = Y`) em vez do `in (...)` da fonte. Os ids de débitos, dívidas e parcelamentos foram juntados sem repetição e calculados pelo componente `acrescimos` na data de hoje. O total bate com o relatório: o filtro múltiplo não duplica nem perde lançamentos.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Entidade de contexto | PREFEITURA MUNICIPAL DE PORTO REAL |
| Tipo de lançamento | Débitos, Dívidas, Parcelamentos |
| Quantidade de contribuintes | 10 |
| Crédito tributário | os 9 com "ISS" no nome: AIISS, ISSQN, ISSQNC, ISSSN, ISSSNP, ISSUni, ISSAU, PEDAG (ISS Estimativa Pedágio), ISSRE |
| Data base, ano, vencimentos, tipo de pessoa | em branco |

## Execuções

- Fonte `[AGENTE] Fonte - Relação dos Maiores Contribuintes Devedores`, script 9393299: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9393299
- Relatório `[AGENTE] Relação dos Maiores Contribuintes Devedores` versão 2, relatório 3193149: https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/relatorio/3193149, Concluído (24 s), PDF de 1 página com 10 contribuintes

## Observações para o técnico

- O ITBI aparece na busca por "iss" sem diferenciar maiúsculas ("Transm**iss**ão") e ficou fora do teste.
- O cabeçalho "Parâmetros:" do PDF é montado pela plataforma. Com listas múltiplas, ele mostra os valores em formato JSON (`[{"valor":"297557","descricao":"AIISS / ..."}]`), e com muitos créditos o texto é cortado no espaço de 3 linhas. Os dados não são afetados. Se o cliente se incomodar, dá para trocar o campo por um texto montado no .jrxml.
- Na primeira execução, o relatório saiu em branco: `contains("DEBITOS")` numa lista de GString dava falso, e o filtro zerava os três tipos. Corrigido comparando com `==` (lição registrada).
- O endereço usa o `enderecoFormatado` da plataforma (logradouro, número, complemento, bairro, CEP, município/UF).
