# Padrões que funcionam: e-Nota / Nota Fiscal Eletrônica

## Novo modelo de um relatório Padrão (só o .jrxml muda)

Visto em `demandas/2026-12-10-porto-real-notas-sem-quebra-prestador` (relatório 3193176 na Custom): COPIAR o relatório Padrão como `[AGENTE] ...`, baixar o .jrxml do rascunho da cópia, transformar com um script Python (`gera-jrxml.py`, que confere a quantidade de cada troca), enviar em RELATÓRIO → arquivo, SALVAR e PUBLICAR. A fonte e os parâmetros continuam os da Betha.

- Tirar uma quebra = remover o `<group>` e as variáveis com `resetGroup` desse grupo.
- Ordenar sem mexer na fonte = `<sortField>` (depois dos `<field>`, antes das `<variable>`), começando pelo campo do grupo que fica (aqui `idCompetencia`), para o grupo não quebrar várias vezes.
- O que era cabeçalho do grupo vira coluna no detalhe, com `isStretchWithOverflow="true"`.
