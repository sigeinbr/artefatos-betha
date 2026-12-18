---
cliente: Prefeitura de Resende
entidade: PREFEITURA MUNICIPAL DE RESENDE
sistema: procuradoria
tipo: relatorio
recebido_em: 2026-12-18
tecnico: gabriel.maia
---

# Demonstrativo de Débitos de Processos de Execução: responsável pelo espólio

**Ajuste em artefato do cliente.** O relatório "Demonstrativo de Débitos de Processos de Execução" (natureza Petição Intermediária) existe só na entidade de Resende. O técnico o importou para a Custom (relatório 3193862 e fonte 9395220, Procuradoria, sem `[AGENTE]`). O agente copiou os dois como `[AGENTE] Demonstrativo de Débitos de Processos de Execução (ajuste)` (relatório 3193864) e `[AGENTE] Fonte - Demonstrativo de Débitos de Processos de Execução (ajuste)` (script 9395223), e apontou a cópia do relatório para a cópia da fonte (PROPRIEDADES → Script de fonte dinâmica).

## Pedido do cliente (texto original)

> quando for espólio, colocar, logo abaixo do nome do contribuinte, o responsável pelo espólio (nome e cpf/cnpj)

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Detectar se o contribuinte executado é espólio | regra | contribuinte do Tributos (`contribIdTrib` do `ajuizamento_situacao`) com "ESPÓLIO"/"ESPOLIO" no nome, ou `nome` diferente de `nomeSemEspolio` |
| 2 | Nome do responsável pelo espólio, logo abaixo do nome do contribuinte | coluna (linha nova no cabeçalho) | `contribuintes.pessoaFisica.representanteLegal.nome`; o tipo (`tipoRepresentanteLegal`: Inventariante, Administrador provisório) vai entre parênteses |
| 3 | CPF/CNPJ do responsável | coluna | `representanteLegal.cpfCnpj`, formatado na fonte; na coluna "CPF / CNPJ" da mesma linha |
| 4 | Contribuinte que não é espólio: layout igual ao de hoje | layout | a linha nova tem `printWhenExpression` e `isRemoveLineWhenBlank` |

## Decisões sobre ambiguidades

- Espólio sem representante legal no cadastro do Tributos → a linha aparece com "Responsável pelo espólio: não informado no cadastro" (decisão do agente; o técnico pode pedir para esconder).
- O responsável vem do Tributos (`representanteLegal` do contribuinte). A Procuradoria (`Dados.procuradoria.v2.pessoas`, `pessoasFisicas`) não tem esse dado.

## Andamento

- O técnico importou para a Custom os componentes que a fonte usa: `ajuizamento_situacao`, `acrescimos`, `endereco_utils`, `enumerador` e `utils`.
- Fonte `[AGENTE]` (script 9395223) publicada com a busca do contribuinte por `id = contribIdTrib`, em duas buscas (nome; representante).
- Relatório `[AGENTE]` (3193864, versão 2) executado em Resende: Concluído, com a linha do responsável abaixo do nome. Ver `conferencia.md`.
