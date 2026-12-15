---
data: '2026-12-15'
sistema: folha
status: validada
origem: 2026-12-15-itaguai-data-desligamento-retroativo
tags: [rescisao, calculoFolha, dataDesligamentoRetroativo, calculoId, esocial]
---

# Data de desligamento retroativa do eSocial: só em `buscaCalculoRescisao`, ligação por `calculoId`

**Onde está:** `Dados.folha.v2.calculoFolha.buscaCalculoRescisao`, campo `dataDesligamentoRetroativo`. Nenhuma outra fonte de folha/pessoal/rh/esocial tem o campo.

**Por que o GET "não retorna":** a fonte só filtra por `id`, `motivoRescisao.id` e `motivoRescisao.descricao`, e o `id` é o **id do cálculo** (o da URL `/calculo-folha/<id>`), diferente do id da folha, da rescisão e da matrícula. A linha não traz matrícula nem folha.

**Ligação com a matrícula:** `Dados.folha.v2.remuneracoes.busca(criterio: "calculoId in (...) and tipoProcessamento = 'RESCISAO'")`. `calculoId` serve só de filtro, não vem no retorno. Padrão: buscar os cálculos com data válida (ano > 1900), buscar as folhas por `calculoId` em lotes de 200 e montar um mapa folha → data (`relatorio-de-rescisoes`, linhas 135–186).

**Custo:** sem critério o `buscaCalculoRescisao` varre todos os cálculos (Itaguaí: 40.278, 1 min); filtrar por `motivoRescisao.id` (o da `matriculas.rescisao.motivoRescisao.id`) baixa para segundos.

**Armadilhas:** `remuneracoes` com `codigoMatricula.numero = '...'` dá erro 500 (use `matricula.id`); `matriculas.rescisao.motivoRescisao` não tem `descricao`; `System.*` não existe no Script.
