---
cliente: ITAPREV - INSTITUTO DE PREVIDENCIA DE ITAGUAI
entidade: ITAPREVI - INSTITUTO DE PREVIDENCIA DE ITAGUAI
sistema: folha
tipo: relatorio
recebido_em: 2026-12-10
tecnico: neemiasfernandes-dev
---

# Listagem dinâmica de pensionistas (modelo 3 para pensionista)

## Pedido do cliente (texto original)

> Relatório dinâmico: a cliente informa nos parâmetros os campos que precisa ver. Parte do relatório
> "Listagem de funcionários - dinâmica - modelo 3" (Custom), que não cobre bem pensionista nem aposentado.
> Blocos pedidos: dados do pensionista, dados do instituidor da pensão e dados do responsável.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Parâmetro de matrícula: lista múltipla dinâmica (Categoria Geral), valor `id`, descrição `matrícula - nome, cpf - situação` | filtro | mais seleção avançada |
| 2 | Parâmetro `campos`: a cliente escolhe as colunas | coluna | como no modelo 3 |
| 3 | Pensionista: matrícula, nome, CPF, data de nascimento/idade, sexo | coluna | |
| 4 | Pensionista: parentesco com o instituidor | coluna | a descobrir (grau de dependente?) |
| 5 | Pensionista: tipo de pensão, situação, condição (válido/inválido), duração (vitalício/temporário) | coluna | `tipoDeBeneficio`, `situacaoBeneficio`, `duracaoBeneficio`: a confirmar |
| 6 | Pensionista: data de início, valor/percentual da cota | coluna | a descobrir |
| 7 | Pensionista: dados bancários (banco, agência, conta, titular) | coluna | `contaBancariaPagamento` |
| 8 | Instituidor: matrícula, nome, CPF, matrícula de origem, órgão de origem, cargo de origem, data do óbito | coluna | instituidor via `origem.id` (a confirmar); óbito em `pensionista.dataObito` |
| 9 | Responsável: nome, CPF/RG, nascimento, vínculo, documento de representação, contato, endereço, principal, vigência | coluna | **a confirmar se existe no sistema** |
| 10 | Prazo de duração e data prevista de término | coluna | **fora por enquanto** (não existe no sistema; o técnico pode criar campo adicional) |

## Decisões sobre ambiguidades

- Prazo de duração e data prevista de término ficam de fora por ora (decisão do técnico, 2026-12-10).
- Relatório só de matrículas do tipo PENSIONISTA (proposta; sem objeção do técnico até agora).
- Parâmetro de competência mantido como no modelo 3 (proposta; sem objeção até agora).
- Responsável e instituidor: investigar no Studio antes de decidir o que entra.
- Cota: campo adicional `padrao.cota_rateio` do pensionista (indicado pelo técnico). Responsável: vem de `pensionista.responsavel` (técnico). Contrato e dígito verificador fora da descrição do parâmetro de matrícula (técnico).
- Nome da entidade no Studio: `ITAPREVI - INSTITUTO DE PREVIDENCIA DE ITAGUAI` (com "I" no fim).

## Campos achados na API de metadados (2026-12-10, `pessoal.v2.matriculas`, tipo `Pensionista`)

- Instituidor: `pensionista.matriculaOrigemId`, `nomeMatriculaOrigem`, `cpfMatriculaOrigem`, `entidadeOrigemDescricao`, `dataObito`. O `origem.id` da matrícula (tipo `MatriculaOrigem`, só `id`) é a origem do **histórico** da matrícula, não o instituidor (a confirmar com dado real). Cargo e organograma do instituidor: buscar a matrícula por `id = matriculaOrigemId`.
- Parentesco: `pensionista.dependenciaInstituidor` (enum `DependenciaInstituidor`: cônjuge, companheiro, filho até 21, ... curatelado, designado).
- Duração: `duracaoBeneficio` (`VITALICIA`/`TEMPORARIA`); tipo: `tipoDeBeneficio`; situação do benefício: `situacaoBeneficio`; motivo de início: `motivoInicioBeneficio`; `dataCessacaoBeneficio`; `numeroBeneficio`.
- Responsável: `pensionista.responsavel` (`id, nome, cpf, dataNascimento, endereco, telefone, email`). RG e órgão emissor: `pessoaFisica.busca` por id (`numeroRgIdentidade, orgaoEmissorRg, ufRg`). **Não existem**: tipo de vínculo (mãe/tutor), documento de representação, responsável principal, vigência.
- Condição válido/inválido: só existe como deficiência (`pessoa.deficiencias.grau`: PARCIAL/TOTAL/NAOINVALIDO).
- Cota/percentual da pensão: não achei no pensionista (só `percentualDesconto` em dependente, que é pensão alimentícia).
