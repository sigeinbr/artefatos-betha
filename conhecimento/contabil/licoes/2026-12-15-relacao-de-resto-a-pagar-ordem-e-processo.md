---
data: '2026-12-15'
sistema: contabil
status: nao_validada
origem: 2026-12-15-itaguai-relacao-resto-a-pagar
tags: [restos a pagar, ordenacao, quebra, processo, balanceteRestosDiario]
---

# Relação de Resto a Pagar: por que os exercícios saem misturados e onde está o processo

**Fonte lida:** `exemplos/contabil/relacao-de-resto-a-pagar/fonte.groovy` (Betha, versão 80). Fatos tirados da leitura do código, ainda sem execução.

- **Ordem:** a fonte não ordena. Ela busca `balanceteRestosDiario` por entidade e **mês a mês** (`for (mes in 1..mesFinal)`), junta por empenho num mapa (`mapaMovEmp`, que guarda a ordem de chegada) e chama `fonte.inserirLinha` nessa ordem. Por isso os anos de origem aparecem misturados.
- **Correção:** guarde as linhas numa lista e ordene antes de inserir, pelas quebras e depois por entidade, `anoResto`, `numeroEmpenho` e data. A quebra por data (`QDT`) usa `dataEmissao` como texto `dd/MM/yy`, que não ordena; use `empenho.data.formatar('yyyyMMdd')` como chave.
- **Processo:** `empenho.processoAdministrativo(numeroProcesso, anoProcesso)` já está nos campos da busca (linha 679), mas só serve ao filtro `p_processo`. Para virar coluna, basta pôr no esquema e na linha. O vazio vem como `0/0`.
- **Quebras:** as opções saem de `descquebra`/`defineQuebra` (`QO_N1`…`QTP`). Uma quebra nova precisa de um `case` nas duas closures **e** da opção no parâmetro `p_quebra`/`p_segunda_quebra`/`p_terceira_quebra` do relatório. O `.jrxml` agrupa por `quebra`/`segundaQuebra`/`terceiraQuebra`, que a fonte já preenche.

A conferir na execução: se o `.jrxml` tem `sortField` próprio (que passaria por cima da ordem da fonte) e se o processo de Itaguaí está em `processoAdministrativo` ou num campo adicional.
