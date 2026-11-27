---
name: escrever-fonte
description: Escreve e itera um script BFC (fonte dinâmica de relatório ou script só-leitura) até executar "Concluído" no Studio Betha no contexto da entidade do cliente, registrando cada erro→correção como lição candidata. Use dentro de nova-demanda depois de ter a tabela de requisitos.
---

# Escrever a fonte (ou script só leitura)

**Entrada:** a tabela de requisitos (colunas, filtros, agrupamentos, totais), o sistema, a entidade do cliente e a pasta da demanda (`demandas/<pasta>/`).
**Saída:** `demandas/<pasta>/fonte.groovy` (ou `script.groovy`) igual à última versão publicada do `[AGENTE]`, com status "Concluído"; e a lista de lições candidatas.

## 1. Pesquisar antes de escrever
1. `conhecimento/_geral/bfc-fonte-dinamica.md` e `conhecimento/_geral/armadilhas.md`.
2. `conhecimento/<sistema>/fontes.md`: quais temas `Dados.<sistema>.v1.*` e campos existem.
3. `conhecimento/<sistema>/padroes.md` e as lições em `conhecimento/<sistema>/licoes/`. Busque no texto as palavras do pedido (por exemplo, "empenho", "nota fiscal").
4. Os exemplos parecidos: `grep -l "<tema>" exemplos/<sistema>/*/ficha.md` e leia o código deles.
5. Se um campo pedido não aparecer em nada disso, abra o editor de um script `[AGENTE]` e use **Explorar fontes de dados** (ícone de banco) para achar o tema e o nome do campo. Anote o que encontrar como lição candidata (campo X existe em `Dados.<s>.v1.<tema>`).

## 2. Escrever
- Siga o esqueleto de `bfc-fonte-dinamica.md`. Para cada requisito, o esquema precisa ter uma coluna ou o critério precisa ter um filtro.
- Os parâmetros se chamam `p_<nome>`, os mesmos que o relatório vai usar.
- Totalize sempre com acumulador iniciado em zero: `m[k] = (m[k] ?: 0) + v`.
- Evite busca dentro de `percorrer` sem cache.
- Grave o código em `demandas/<pasta>/fonte.groovy`.

## 3. Testar no Studio (skill `operar-studio`)
1. Primeira vez: `criar_script("[AGENTE] Fonte - <título> - <cliente>", "Fonte dinâmica", codigo)` e, no editor, `definir_parametros` (botão "Editar parâmetros") com os mesmos nomes lidos no código. Depois disso: `atualizar_script`. Para uma mudança pequena, troque só o trecho com `cm.getValue().replace(...)` em vez de colar tudo.
2. Erro de compilação no console → corrija e publique de novo.
3. `executar(script, entidade_cliente, parametros_de_teste)`, com período e filtros que tragam dados (pergunte ao técnico um período com movimento, se não souber).
4. ⚠ ERRO → leia a mensagem, corrija, publique e execute de novo. Anote `erro → causa → correção`.
5. **No máximo 15 ciclos.** Se passar disso, pare e mostre ao técnico o histórico de erros e o código atual.
6. Para ver valores intermediários sem relatório, use uma versão temporária com `suspender("debug: ${x}")` (ver `operar-studio`). Retire antes da versão final.

## 4. Fechar
- Confira que `fonte.groovy` no repositório é igual ao código publicado (`ler_script` + diff).
- Devolva a lista de lições candidatas para `registrar-aprendizado`.

## Antes de toda execução (fonte de relatório ou script)
Rode `python ferramentas/classificar.py demandas/<pasta>/<arquivo>.groovy`. Só execute se sair `so_leitura`. Se o código chamar `Scripts.*.executar`, classifique também o script chamado.

## Script só leitura
O mesmo fluxo, com o Tipo `Script` e o arquivo `script.groovy`.
