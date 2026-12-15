---
data: '2026-12-15'
sistema: folha
status: validada
origem: 2026-12-15-itaguai-data-desligamento-retroativo
tags: [studio, copiar, ajuste, propriedades, classificador, select2]
---

# Ajuste em relatório entregue: copiar o relatório E a fonte, e trocar a fonte nas Propriedades

- Copiar o relatório (engrenagem → Copiar) **não** copia a fonte: a cópia continua apontando para o script original (Betha/flexibilizado). Copie também o script (título `[AGENTE] Fonte - ... (ajuste)`), edite e publique a cópia, e no rascunho do relatório abra PROPRIEDADES → "Script de fonte dinâmica" e escolha a cópia. Salve e publique o relatório.
- Ao copiar, o campo Título vem preenchido: use ctrl+a antes de digitar, senão o texto novo é anexado ao antigo e o nome deixa de começar por `[AGENTE]`. Confira o título depois.
- A lista de scripts do select2 é lenta: digite um texto específico (ex.: "AGENTE") e espere ~4 s antes de escolher.
- Para trocar o layout: EDITAR (cria rascunho) → aba RELATÓRIO → subir o .jrxml → SALVAR → PUBLICAR.
- Posição de campo novo: confira no PDF. Uma caixa colocada numa folga do band sobrepôs o cabeçalho da tabela; foi melhor acrescentar uma linha numa caixa existente.
- `classificar.py` dá `grava` (falso positivo) em scripts que chamam `.formatar()`/`.toString()` numa variável chamada `pessoaFisica` ("operação de tema"), inclusive no original. Não execute nesse caso; peça ao técnico para decidir/ajustar o classificador.
- Fonte e jrxml de uma execução: a notificação "executado com sucesso" só aparece em "Não lidas"; a lista de execuções não atualiza sozinha (recarregue a página).
- Em Groovy, `def resultado = ...` dentro de um `each` cria variável nova e o valor se perde; atribua sem `def` à variável do closure externo. (Corrigido nos arquivos locais da `buscarDataRetroativa`; o publicado nas outras cópias já estava certo.)
- Campos de texto do Studio às vezes não recebem `type` do Chrome; defina o valor por JS (setter nativo do `HTMLInputElement` + eventos `input` e `change`) e confira.
- Parâmetro "Matrícula(s)" (multi-seleção) da Ficha Financeira: o filtro do select2 não reage ao texto digitado. Role a lista (`.select2-results` scrollTop) até aparecer a matrícula e selecione por JS.
- Relatórios com cabeçalho sem espaço: procure folga entre as linhas do band (aqui 10 px sob Nome/CPF/Cargo) e use `printWhenExpression`.

## Parâmetro novo em fonte copiada (Histórico de Cargo Comissionado, 2026-12-15)
- Um parâmetro novo precisa ser criado em **três** lugares: na lista de parâmetros do **script** (editor -> botão "Definindo parâmetros", ao lado do play), na lista de parâmetros do **relatório** (PARÂMETROS) e no relacionamento do relatório (rascunho -> botão da fonte dinâmica, "Parâmetros da fonte dinâmica"). Sem o relacionamento, o relatório executa mas ignora o filtro.
- Lista dinâmica de matrículas no Folha: categoria Geral, fonte "Listagem de matrículas" **v2** (a v1 pode sair), valor `id`, descrição `codigoMatricula.numero` + `pessoa.nome`. No script, `parametros.matriculaSelecao.selecionados` traz o `id`; busque o número em `Dados.pessoal.v2.matriculas` e filtre o histórico por `codigoMatricula.numero in (...)`.
- Filtro opcional de matrícula derruba a execução de mais de 4 min para cerca de 6 s em Itaguaí.
