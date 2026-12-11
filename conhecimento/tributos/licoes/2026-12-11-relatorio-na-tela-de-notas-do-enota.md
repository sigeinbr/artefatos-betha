---
data: '2026-12-11'
sistema: tributos
status: validada
origem: 2026-12-11-porto-real-relatorio-empresas-sem-nfse
tags: [enota, natureza, relatorio-de-notas-fiscais, parametros, lista-simples, fonte-dinamica]
---

# Relatório na tela "Gerando relatório de notas fiscais" do e-Nota

**Contexto:** no e-Nota o cliente não roda script. O caminho é um relatório com a natureza da tela de relatórios de notas ("Gerando relatório de notas fiscais", com Formato PDF/XLS/HTML, "Selecionar modelo", Ordenação e Parâmetros).

**Natureza:** **Relatório de notas fiscais** (é a do "Listagem de notas fiscais (v2)", relatório 3193176, Origem Padrão). No e-Nota (sistema 122) a lista de naturezas tem também "Relatório de notas fiscais somente para o módulo fiscal", "Relatório de resumo da notas fiscais emitidas", "Relatório de situação de guias", "Emissão de notas fiscais" e outras.

**Onde trocar a natureza:** não fica no diálogo PROPRIEDADES do editor. Depois de publicar, no detalhe do relatório, clique no valor de "Natureza" (link "Geral") → diálogo "Alterando Natureza" → SALVAR. Não cria rascunho.

**Parâmetros que a tela preenche** (nomes do 3193176; a tela passa os valores por esses nomes):
- `dtEmissaoInicial`, `dtEmissaoFinal`: Caracter, data `'AAAA-MM-DD'` **com aspas simples** (dica do original: "no formato YYYY-MM-DD envolta por aspas simples").
- `optanteSimples`: lista simples estática, opções `'SIM'` "Sim" e `'NAO'` "Não" (o valor também vem com aspas).
- Outros: `idsPrestadores`, `idsTomadores`, `dtFatoGeradorInicial/Final`, `situacoes`, `naturezasOperacoes`, `portesEmpresa`, `sortFilter` (Caracter, obrigatório no original), `idContribuinte`, entre outros. Um modelo novo só precisa declarar os que usa.

**Na fonte dinâmica:** tire as aspas antes de usar.

```groovy
semAspas = { v -> txt = "${v ?: ''}".replaceAll("'", '').trim(); retornar txt }
ini = semAspas(parametros.p_dtEmissaoInicial?.valor)
filtroSimples = semAspas(parametros.p_optanteSimples?.selecionado?.valor)   // lista: só .selecionado?.valor
```

`parametros.p_lista?.valor` em parâmetro de lista dá "A propriedade valor não existe." mesmo com `?.`.

**Não validado:** a exibição do modelo na tela do e-Nota do cliente (só aparece depois de flexibilizado, o que o agente não faz). O técnico confirma na entrega.
