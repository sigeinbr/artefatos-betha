---
name: conferir
description: Confere se o artefato construído atende ao pedido — cada requisito ligado a uma coluna/filtro e totais comparados com uma consulta independente no Studio — e escreve demandas/<pasta>/conferencia.md com veredito aprovado/reprovado. Use antes de entregar qualquer relatório ou script ao técnico.
---

# Conferir

"Executou sem erro" não é "está certo". No caso de Porto Real, a entrega saiu sem processo e sem nota fiscal e com o total somado em dobro (`conhecimento/patrimonio/licoes/2026-11-18-soma-duplicada-agrupamento.md`).

**Entrada:** o pedido (`demandas/<pasta>/pedido.md`), a tabela de requisitos, o código entregue e os parâmetros usados na execução.
**Saída:** `demandas/<pasta>/conferencia.md` no formato de `modelo-conferencia.md`, com o veredito.

## 1. Requisitos × entrega
- Quebre o texto do pedido em requisitos atômicos. Cada informação pedida ("fornecedor", "processo", "empenho", "nota fiscal", "valor incorporado"), cada forma de agrupar ou ordenar ("por fornecedor ou por empenho") e cada recorte citado ("bens doados", "no período ou no ano") é uma linha.
- Para cada linha, indique a coluna do esquema, o filtro (parâmetro) ou o grupo que a atende, olhando o **código**, não só o título da coluna.
- Qualquer "não" → veredito **reprovado**.

## 2. Totais por consulta independente
1. Escreva uma consulta que chegue ao mesmo número **por outro caminho**: sem o agrupamento da fonte, somando direto do tema de origem, com os mesmos filtros. Por exemplo, somar `bemValores.vlAquisicao` de todos os `bens` do período e da unidade, sem mapa.
2. O resultado sai por `suspender("CONFERENCIA registros=${n} total=${t}")`, que aparece no ERRO da execução, ou por uma fonte de uma linha.
3. Grave a consulta no script `[AGENTE] Conferência - <sistema>`: crie se não existir, ou reescreva com `atualizar_script`. É **um** script por sistema, reaproveitado a cada demanda.
4. Execute no contexto do cliente com **os mesmos parâmetros** do relatório.
5. Leia o número de registros e o total do relatório (Total de registros / Total geral no PDF da execução: abra pelo ABRIR e leia o texto). Não salve o PDF no repositório.
6. Qualquer diferença → **reprovado**, a menos que esteja explicada nas observações (por exemplo, um filtro que o relatório aplica de propósito).

## 3. Escrever
- Preencha o `conferencia.md` com o modelo. **Só totais e contagens: nunca copie linhas, nomes de pessoas ou CPFs/CNPJs.**
- Inclua os links das execuções (detalhe do artefato no Studio).
- Devolva o veredito para `nova-demanda`.
