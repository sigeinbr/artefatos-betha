---
data: '2026-12-10'
sistema: _geral
status: validada
origem: 2026-12-10-itaprev-listagem-pensionistas-dinamica
tags: [studio, executar, contexto, entidade, parametro]
---

# Executar na entidade do cliente (a Custom não tem dados)

**Descoberta:** o artefato `[AGENTE]` vive na Custom, que não tem dados de cliente. Conferência e teste só valem executados no contexto da entidade do cliente.

**Como fazer:**
1. Detalhe do artefato → EXECUTAR (no editor, a execução usa o **Rascunho**; no detalhe, a versão publicada).
2. Ligue "Executar no contexto de outra entidade".
3. Clique no seletor e digite parte do nome (ex.: `itaprev`). A lista filtra; o cliente costuma ser o primeiro, mas pode mudar de uma execução ou de um script novo para outro. Leia o nome antes de escolher.
4. Preencha os parâmetros e EXECUTAR. Na lista de execuções, a linha deve mostrar o nome da entidade do cliente.

**Script sem parâmetro:** o diálogo pode abrir sem a tela de parâmetros e, com ela, o interruptor. Dica do técnico: crie um parâmetro vazio (ex.: `teste`) só para abrir a tela e liberar o interruptor.

**Ler a saída de um script de conferência:** `suspender("texto")` aborta de propósito e o texto aparece como erro da execução (botão ERRO). Serve só para ler valores; não grava nada.
