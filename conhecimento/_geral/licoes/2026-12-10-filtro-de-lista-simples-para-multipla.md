---
data: '2026-12-10'
sistema: _geral
status: validada
origem: 2026-12-10-porto-real-maiores-devedores
tags: [studio, parametro, lista-multipla, fonte-dinamica, relatorio]
---

# Transformar um filtro de lista simples em lista múltipla num relatório copiado

**Situação:** o relatório da Betha tinha "Tipo de lançamento" (lista simples estática) e "Crédito tributário" (lista simples dinâmica). No **script** da fonte, os dois parâmetros eram **Caracter**, e o código lia `parametros.x.valor`.

**Como foi feito (validado na conferência):**
1. **Relatório** (rascunho da cópia `[AGENTE]` → PARÂMETROS → lápis do parâmetro): trocar só o "Tipo do dado" para **Lista múltipla**. As opções estáticas, a fonte dinâmica, as colunas e o filtro são mantidos.
2. **Script** (editor → Editar parâmetros): o Caracter não tem opções. Troque para Lista múltipla e preencha de novo:
   - estática: opções pelo modelo da tela, igual em `2026-11-30-lista-estatica-grande-e-limpar-lista-multipla.md` (`cadastroCtrl.opcoesListaEstaticaDefinida`);
   - dinâmica: mesma Categoria e Fonte do relatório, Valor `id`, Descrição pelas colunas.
3. FONTE DINÂMICA do relatório: o mapeamento continua valendo (mesmos nomes).
4. Código: leia `selecionados`, que chegam assim (visto com `suspender`): `ParamListaMultiplaOpcoes{opcoes=[], selecionados=[297557, 293985, ...]}`.

```groovy
creditos = (parametros.creditoTributario?.selecionados?.valor ?: []).findAll{ it != nulo && "${it}" != "" };
se (creditos.size() > 0) { filtro << "creditoTributario.id in (${creditos.join(',')})"; }
tipos = (parametros.tipo?.selecionados?.valor ?: []).findAll{ it != nulo && "${it}" != "" };
BUSCA_DEBITOS = tipos.find{ it == "DEBITOS" } != nulo;   // não use contains com GString
```

**Efeito colateral:** o cabeçalho "Parâmetros:" (`$P{RELATORIO_PARAMETROS}`) mostra a lista múltipla em JSON (`[{"valor":"...","descricao":"..."}]`) e corta quando há muitos itens.
