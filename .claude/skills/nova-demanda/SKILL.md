---
name: nova-demanda
description: Atende uma solicitação de cliente Betha (relatório ou script) do começo ao fim — entende o pedido, constrói no Studio como [AGENTE] na entidade Custom, testa no contexto do cliente, confere, entrega ao técnico e registra o aprendizado. Use SEMPRE que o técnico trouxer um pedido de relatório, script ou ajuste em artefato entregue.
---

# Nova demanda

Antes de tudo, releia as **Regras de segurança** do `CLAUDE.md`.

## 1. Entrada
1. Peça ao técnico o que estiver faltando: o texto do pedido, o cliente, o **nome exato da entidade** (como aparece no Studio) e o sistema.
2. Crie o branch: `git checkout main && git pull && git checkout -b demanda/<AAAA-MM-DD>-<cliente>-<slug>`.
3. Crie `demandas/<AAAA-MM-DD>-<cliente>-<slug>/pedido.md` a partir de `modelo-pedido.md`. Não copie CPF, nomes de servidores nem outros dados pessoais que venham no pedido.

## 2. Classificar
- **relatorio**: o cliente quer ver ou imprimir dados.
- **script_leitura**: exportação, consulta ou geração de arquivo sem alterar dados.
- **script_grava**: altera, cria ou exclui dados, envia e-mail/notificação ou chama serviço externo. Use `.claude/skills/escrever-fonte/operacoes-que-gravam.md`. **Na dúvida, é script_grava.**

A classificação pelo pedido é a primeira; a palavra final é do **código**. Antes de qualquer execução, `python ferramentas/classificar.py` precisa dar `so_leitura`, inclusive para a fonte de um relatório e para artefatos copiados num ajuste.

## 3. Entender o pedido
- Preencha a tabela de requisitos do `pedido.md`: cada informação pedida, cada filtro, cada agrupamento, total e ordenação.
- **Pergunte ao técnico, antes de construir**, quando houver:
  - "ou" no pedido ("por fornecedor ou por empenho": dois relatórios? um parâmetro de agrupamento?);
  - um termo do negócio que não está em `conhecimento/` ("valor incorporado" = valor de aquisição?);
  - período ou recorte indefinido;
  - um dado que pode não existir no sistema.
- Registre as respostas em "Decisões sobre ambiguidades".

## 4. Construir
### Relatório
1. Skill `escrever-fonte` → `fonte.groovy` publicado e "Concluído".
2. Skill `montar-jrxml` → `relatorio.jrxml`.
3. `operar-studio.criar_relatorio("[AGENTE] <título> - <cliente>", fonte, jrxml, mapa_parametros)` e `executar` no contexto do cliente.
4. Skill `conferir`. **Reprovado** → volte ao passo 1 ou 2. São no máximo 3 voltas; depois disso, mostre ao técnico o que falta.

### Script só leitura
`escrever-fonte` (modo script) → `conferir`.

### Script que grava
1. Escreva `script.groovy` (a versão real) e `script-simulacao.groovy` (ver `operacoes-que-gravam.md`).
2. Confira por busca no texto que a simulação não tem nenhuma operação que grava.
3. Crie `[AGENTE] <título> - SIMULAÇÃO` e execute **só a simulação** no contexto do cliente. Confira a saída (quantos registros seriam afetados, amostra sem dados pessoais).
4. Crie `[AGENTE] <título>` com o script real, **publique, mas não execute**.
5. Escreva `demandas/<pasta>/instrucoes-tecnico.md` com o que o script faz, os parâmetros, o resultado da simulação, como executar e como desfazer (se houver como).

## 5. Entregar ao técnico
Mostre:
- os links do detalhe de cada artefato `[AGENTE]`;
- o veredito e o resumo da `conferencia.md`;
- o lembrete: **"Revise, renomeie (tire o `[AGENTE]`) e flexibilize para o cliente. Eu não faço essa parte."**
- Para script que grava: "Execute você mesmo seguindo `instrucoes-tecnico.md`".

Descarte os rascunhos `[AGENTE]` abertos que não forem usados.

## 6. Aprender
Skill `registrar-aprendizado`.

## Ajuste em artefato já entregue
O artefato já foi renomeado, então não tem mais `[AGENTE]`. Use `operar-studio.copiar(artefato, "[AGENTE] <nome> (ajuste)")`, leia o código da cópia (`ler_script`), grave-o em `demandas/<pasta>/` e classifique com `ferramentas/classificar.py` **antes** de executar qualquer coisa. Depois siga o fluxo acima na cópia. O técnico aplica a mudança no artefato do cliente.

## Ao final de cada demanda
Liste os artefatos `[AGENTE]` da Custom no sistema (busca `AGENTE`) que estão há mais de 30 dias sem uso e sugira ao técnico que os exclua. Não exclua você mesmo.
