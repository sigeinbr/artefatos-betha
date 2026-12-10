---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: nota-eletronica
tipo: relatorio
recebido_em: 2026-12-10
tecnico: gabriel.maia
---

# Listagem de notas fiscais por data de emissão, sem quebra por prestador

## Pedido do cliente (texto original)

> Pegue o relatório Listagem de notas fiscais (Padrão) no sistema nota eletrônica na base Custom e faça o seguinte: customizar um novo modelo retirando a quebra por prestador e adicionando uma coluna para listar os prestadores.
>
> Precisa ser um modelo que liste todas as notas da competência em ordem da data de emissão, sem quebrar por prestador.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Partir de "Listagem de notas fiscais (Padrão)" do e-Nota (relatório 1347781, Betha) | base | origem Padrão, fonte "Listagem de notas fiscais padrão (v1)" |
| 2 | Sem quebra por prestador | grupo | tirar o grupo `prestador` (cabeçalho e total por prestador) |
| 3 | Coluna com o prestador | coluna | nome + CPF/CNPJ formatado, como o antigo cabeçalho do grupo |
| 4 | Todas as notas da competência | grupo/total | mantém o grupo da competência e o total da competência |
| 5 | Ordem da data de emissão | ordenação | `sortField` competência, `dhEmissao`, `nroNota` no .jrxml e parâmetro Ordenação `'dhEmissao asc'` |

## Decisões sobre ambiguidades

- Cliente/entidade? → Porto Real = PREFEITURA MUNICIPAL DE PORTO REAL.
- Pasta do sistema? → criar `nota-eletronica` (no Studio o sistema se chama e-Nota, id 122).
- "Competência" → o relatório não tem parâmetro de competência; o recorte é pelo período do fato gerador (`dtFatoGeradorInicial`/`Final`), e o grupo continua sendo a competência da nota.
