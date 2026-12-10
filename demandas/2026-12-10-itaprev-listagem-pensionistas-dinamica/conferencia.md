---
demanda: 2026-12-10-itaprev-listagem-pensionistas-dinamica
veredito: aprovado
conferido_em: 2026-12-10
entidade_contexto: ITAPREVI - INSTITUTO DE PREVIDENCIA DE ITAGUAI
---

# Conferência: Listagem dinâmica de pensionistas

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Parâmetro de matrícula: lista múltipla dinâmica, categoria Geral, valor `id`, descrição `matrícula - nome, cpf - situação` | parâmetro `matriculaSelecao` (fonte "Listagem de matrículas"; descrição = número, nome, CPF, situação; filtro avançado só `tipo = PENSIONISTA`) | sim (configurado; lista não exercitada na execução) |
| 2 | Seleção avançada | parâmetro `selecaoAvancada` → `id in (...)` no histórico | sim (configurado; não exercitado) |
| 3 | Dinâmico: a cliente escolhe os campos | parâmetro `campos` (35 opções) → `listaCampos` | sim (35 campos testados de uma vez) |
| 4 | Pensionista: matrícula, nome, CPF, nascimento/idade, sexo | cabeçalho (matrícula, nome) + `cpf`, `dtNascimento`, `idade`, `sexo` | sim |
| 5 | Parentesco, tipo de pensão, situação, condição (válido/inválido), duração | `parentesco`, `tipoBeneficio`, `situacaoBeneficio`, `condicao`, `duracao` | sim (condição = grau de deficiência) |
| 6 | Data de início, data de óbito, valor | `dtInicio`, `dtObito`, `dtCessacao`, `salario` | sim |
| 7 | Cota | `cota` ← campo adicional `pensionista.camposAdicionais.padrao.cota_rateio` | sim (14 de 309 preenchidos no cliente) |
| 8 | Dados bancários (banco, agência, conta, titular) | `contaBancaria` | sim |
| 9 | Instituidor: matrícula, nome, CPF, matrícula de origem, ente/órgão, cargo, óbito | `instMatricula`, `instNome`, `instCpf`, `instMatriculaOrigem`, `instOrgaoOrigem`, `instCargo`, `instOrganograma`, `dtObito` | sim |
| 10 | Responsável: nome, CPF, RG, nascimento, contato, endereço | `respNome`, `respCpf`, `respRg`, `respNascimento`, `respSexo`, `respTelefone`, `respEmail`, `respEndereco` | sim (94 de 309 têm responsável) |
| 11 | Responsável: tipo de vínculo, documento de representação, principal, vigência | não existem no sistema | não, por decisão (fora do escopo) |
| 12 | Prazo de duração e data prevista de término | não existem no sistema; técnico pode criar campo adicional | não, por decisão do técnico |

## Totais

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Número de pensionistas (situação PENSIONISTA, competência 12/2026) | 309 (Total Geral do PDF; 310 páginas, a última é só o total) | 309 | 0 |

Consulta independente: `[AGENTE] Conferência - folha` (script 9390990), execução no contexto do ITAPREVI. Rota: `Dados.pessoal.v2.matriculas.busca` direta (estado atual), sem o histórico por competência que a fonte usa. Também contou: 94 com responsável, 293 com instituidor identificado, 14 com cota, 301 vitalícios e 8 temporários.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Competência | 12/2026 |
| Situação | PENSIONISTA |
| Campos | todos os 35 |
| Demais | em branco / padrão |

Não testados: matrícula específica, seleção avançada, quebras, assinatura, situações CESSADO e BENEFICIO_SUSPENSO.

## Execuções

- Fonte `[AGENTE] Fonte - Listagem de pensionistas - dinâmica` (script 9393417): publicada, compilada
- Relatório `[AGENTE] Listagem de pensionistas - dinâmica` (relatório 3193199) versão 2: Concluído duas vezes no contexto do ITAPREVI (11 s e 9 s). A segunda, depois de corrigir o formato da matrícula.

## Observações para o técnico

- O `origem.id` da matrícula é a origem do histórico, não o instituidor. O vínculo com o instituidor é `pensionista.matriculaOrigemId` (293 de 309 resolvidos).
- Layout herdado do modelo 3: uma página por pensionista (310 páginas). Se a cliente quiser uma linha por pensionista, é preciso outro .jrxml.
- A situação só aceita as opções da lista copiada do modelo 3 (inclui PENSIONISTA, CESSADO, BENEFICIO_SUSPENSO). Sem situação marcada, o parâmetro é obrigatório no relatório.
- O relatório foi copiado de um relatório flexibilizado pela Betha; o .jrxml é o do modelo 3 (não baixado para o repositório).
- Layout (ajuste pedido pelo técnico, relatório versão 3): página paisagem em duas colunas, uma pensionista por página. Esquerda: Dados cadastrais e Dados da matrícula. Direita: Informações do instituidor e do responsável. Título da seção em negrito com linha, campos recuados. A fonte entrega `listaEsquerda`/`listaDireita` (tipo T título, C campo, E espaço); o .jrxml está em `relatorio.jrxml`. Reexecutado no ITAPREVI: Concluído, 309 páginas (uma por pensionista).
- Motivo da invalidez (pedido do técnico): a condição sai como "Inválido (Total|Parcial) - <tipo da deficiência>" (tipo de `pessoa.deficiencias.tipo`, enum TipoDeficiencia). No ITAPREVI nenhum dos 309 pensionistas é inválido; o acesso `it.$tipo?.descricao` foi validado numa base de teste de outro cliente com `conferencia-invalidez.groovy` (80 pensionistas, 2 deficiências, saída `TOTAL/Auditiva:2`, ou seja, o nome vem como texto). O relatório com motivo ainda não foi impresso com um caso inválido.
- Código no organograma e na situação do benefício (pedido do técnico): organograma sai "<numero> - <descrição>" (matrícula e instituidor); situação do benefício sai "1 - Benefício concedido pelo próprio órgão declarante" (código = valor do enum SituacaoBeneficio: 1 concedido pelo próprio órgão, 2 transferido de outro órgão). Reexecutado no ITAPREVI: Concluído, códigos conferidos na 1ª página. O número do organograma vem sem pontuação (só dígitos).
