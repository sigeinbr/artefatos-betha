# Diagnóstico: de onde vem `dataDesligamentoRetroativo` (ticket 67984)

Testado em 2026-12-15 no contexto de PREFEITURA MUNICIPAL DE ITAGUAI, com scripts só leitura (`diagnostico1..4.groovy`, todos `so_leitura` no `classificar.py`) rodados pelo `[AGENTE] Diagnóstico data de desligamento retroativa` (Custom/Folha, script 9394208). Matrícula de teste: número 39232 (id 49738655).

## Onde o campo existe
Só em **`Dados.folha.v2.calculoFolha.buscaCalculoRescisao`** (tipo `CalculoFolhaRescisaoFonteDados`). A varredura dos metadados de todas as fontes de folha, pessoal, rh e esocial não achou outro campo "retroativo". Fica de fora: `pessoal.v2.matriculas.rescisao`, `historicoMatricula`, `folha.v2.remuneracoes.parametrosCalculoRescisao` (este traz `dataDesligamento`, `dataAvisoPrevio`, motivo, sem a retroativa).

## O que a fonte aceita
- Critério filtrável: só `id`, `motivoRescisao.id`, `motivoRescisao.descricao`. Não filtra por matrícula, data nem pela própria retroativa.
- Campos devolvidos: `id, dataPagamento, dataRescisao, dataDesligamentoRetroativo, motivoRescisao(id, descricao), avisoPrevio, numeroProcessoTrabalhista, ...`. **Não traz matrícula nem folha.**
- `criterio: "id = 354537069"` devolve 1 linha: `dataRescisao 2026-04-01`, `dataPagamento 2026-09-30`, `dataDesligamentoRetroativo 2025-12-01`. É o id da tela (`/calculo-folha/354537069`).

## Os ids não coincidem (testado na matrícula 39232)
| Coisa | id |
|---|---|
| id do cálculo de rescisão (`buscaCalculoRescisao.id`, URL da tela) | 354537069 |
| id da folha (`remuneracoes.id`, RESCISAO/INTEGRAL, 2026-04) | 383669349 |
| id da rescisão da matrícula (`matriculas.rescisao.id`) | 7949321 |
| id da matrícula | 49738655 |
| id do motivo (igual na matrícula e no cálculo) | 74906 |

Por isso o GET com id de matrícula, folha ou rescisão não devolve nada: só o id do cálculo funciona.

## Como ligar à matrícula
`Dados.folha.v2.remuneracoes` aceita o filtro **`calculoId`** (não é campo de retorno, só critério): `criterio: "calculoId = 354537069"` devolve a folha 383669349 da matrícula 39232 (`tipoProcessamento RESCISAO`); `calculoId in (354537069, 1)` também funciona. Caminho, igual ao do `relatorio-de-rescisoes` da Betha (já na base):
1. `buscaCalculoRescisao` (sem critério ou filtrado por `motivoRescisao.id`) → ficar só com `dataDesligamentoRetroativo` válida (ano > 1900);
2. `remuneracoes.busca(criterio: calculoId in (lote de até 200) and tipoProcessamento = 'RESCISAO', campos: id, matricula(id), codigoMatricula(numero))` → mapa folha/matrícula → data retroativa.

Custo em Itaguaí: sem critério, 40.278 cálculos de rescisão (1 min 03 s), só 152 com data retroativa. Filtrando por motivo (ex.: Aposentadoria por Invalidez): 178 cálculos, 11 com retroativa, 2,3 s. Nos relatórios por matrícula, o motivo vem de `matriculas.rescisao.motivoRescisao.id` (confere com o do cálculo), então dá para filtrar por `motivoRescisao.id`.

## Erros vistos
- `remuneracoes.busca(criterio: "codigoMatricula.numero = '39232'")` e `matricula.codigoMatricula.numero = '39232'` → "Erro interno do servidor". Use `matricula.id = <id>` (funciona) ou busque a matrícula antes em `pessoal.v2.matriculas`, onde `codigoMatricula.numero = '39232'` funciona.
- `pessoal.v2.matriculas`: `rescisao.motivoRescisao` não tem `descricao` (só `id`).
- No Script (não fonte), `System.currentTimeMillis()` dá "Recurso indisponível".

## Onde já existe a data de desligamento (para colocar a retroativa ao lado)
- `pessoal.v2.matriculas` / `historicoMatricula`: `rescisao(data, motivoRescisao(id, classificacao...))`.
- `folha.v2.remuneracoes`: `parametrosCalculoRescisao(dataDesligamento, dataAvisoPrevio, motivoRescisao)`.
- `pessoal.v2.afastamentos`: afastamento de classificação `DEMITIDO`.

## Relatórios afetados
Lidos na base `exemplos/folha/` (como cada um imprime hoje a data de desligamento):

| Relatório pedido | Exemplo na base | Origem | Data de desligamento hoje |
|---|---|---|---|
| 1.8 Ficha Cadastral Funcional Pessoal RJ | `1-8-ficha-cadastral-funcional-pessoal-rj` | Custom (própria) | `matriculas.rescisao.data` (código idêntico ao do `ficha-cadastral-de-funcionario-rj`) |
| Ficha Cadastral de Funcionário RJ | `ficha-cadastral-de-funcionario-rj` | Custom (própria) | `matriculas.rescisao.data` |
| Ficha Cadastral com Informações de Férias RJ | `ficha-cadastral-de-funcionario-com-informacoes-de-ferias-rj` | Custom (própria) | `matriculas.rescisao.data` |
| Verbas rescisórias | `relatorio-de-verbas-rescisorias-rj` | Custom (própria) | `matricula.rescisao.data` |
| Relação de remuneração de contribuição | `relacao-das-remuneracoes-de-contribuicoes-anexo-xxiii-da-in-128-2022` | Betha | `matricula.rescisao.data` (campo `dataDesligamento`) |
| Declaração de Vínculo RJ | `declaracao-de-vinculo-rj` | Custom (própria) | `rescisao.data` do histórico |
| Declaração/Certidão de Tempo de Contribuição | `declaracao-de-tempo-de-contribuicao-rj`, `certidao-de-tempo-de-contribuicao` | Custom / Betha | campos `servidor_dataDesligamento` / `rescisao.data` |
| Ficha financeira | `ficha-financeira` | Betha | só usa a data de rescisão para cortar competências; hoje não imprime |
| Relatório da Ficha Cadastral (Itaguaí) | `itaguai-relatorio-da-ficha-cadastral` | Custom (própria) | `parametrosCalculoRescisao.dataDesligamento` |
| Relação de Afastamentos RJ, Resolução de Férias Prêmio RJ | `relacao-de-afastamentos-rj`, `resolucao-de-ferias-premio-rj` | Custom (própria) | não usam rescisão; precisam de decisão do técnico |

"Histórico funcional" e "demais declarações e certidões" não foram identificados pelo nome: o técnico precisa dizer quais títulos o cliente usa.

