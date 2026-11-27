---
data: '2026-11-27'
sistema: _geral
status: validada
origem: 2026-11-27-porto-real-balancete-por-almoxarifado
tags: [parametro, lista-dinamica, studio, dialogo]
---

# Colunas da fonte presas no parâmetro seguinte ("Salvar e adicionar novo")

**Erro:** depois de salvar um parâmetro de lista dinâmica (ex.: Entidade, fonte "Listagem de entidades da Suíte") com **SALVAR E ADICIONAR NOVO**, o parâmetro seguinte, com outra fonte ("Listagem dos almoxarifados"), continuou oferecendo em Valor/Descrição as colunas da fonte anterior (`cnpj`, `nome`, `cnae.descricao`...). Trocar a fonte de novo não atualizou a lista.

**Correção:** CANCELAR o parâmetro e criá-lo pelo botão **+ PARÂMETRO** do diálogo "Definindo parâmetros". Aí as colunas da fonte nova aparecem (`descricao (opcional)`, `id (opcional)`...).

**Regra prática:** depois de uma lista dinâmica, crie o próximo parâmetro de lista dinâmica pelo + PARÂMETRO. Confira a lista de colunas antes de escolher: se vier coluna que não é da fonte, recomece o parâmetro.
