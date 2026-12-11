---
data: '2026-12-10'
sistema: folha
status: validada
origem: 2026-12-10-itaprev-listagem-pensionistas-dinamica
tags: [pensionista, instituidor, responsavel, camposAdicionais, matriculas, metadados]
---

# Dados do pensionista, do instituidor e do responsável na matrícula

**Descoberta:** em `Dados.pessoal.v2.matriculas` (e em `historicoMatricula`), o sub-objeto `pensionista(...)` já traz quase tudo de um cadastro de pensão:

- Benefício: `numeroBeneficio`, `tipoDeBeneficio`, `situacaoBeneficio`, `duracaoBeneficio` (`VITALICIA`/`TEMPORARIA`), `motivoInicioBeneficio`, `dataCessacaoBeneficio`, `dependenciaInstituidor` (parentesco: cônjuge, companheiro, filho até 21 anos, curatelado...).
- Instituidor: `dataObito`, `matriculaOrigemId`, `nomeMatriculaOrigem`, `cpfMatriculaOrigem`, `matriculaEmpresaOrigem`, `entidadeOrigemDescricao`.
- Responsável: `responsavel(id, nome, cpf, dataNascimento, sexo, endereco(...), telefone(numero), email(endereco))`. RG e órgão emissor não vêm aí: busque `pessoaFisica` pelo `responsavel.id` (`numeroRgIdentidade, orgaoEmissorRg, ufRg`).
- Cota: não existe campo nativo. Foi criado como campo adicional: `pensionista(camposAdicionais(padrao(cota_rateio)))`.
- Descrição do enum com `pens.$dependenciaInstituidor?.descricao` (também `$tipoDeBeneficio`, `$duracaoBeneficio`, `$situacaoBeneficio`, `$motivoInicioBeneficio`).

**Armadilha:** `origem.id` da matrícula **não** é o instituidor. É a origem do histórico da própria matrícula (tipo `MatriculaOrigem`, só `id`). O instituidor é a matrícula de `pensionista.matriculaOrigemId`: busque com `id in (...)` em lotes de 100 (`codigoMatricula, pessoa(nome, cpf), organograma(descricao), funcionario(cargo(descricao))`). No ITAPREVI, 293 de 309 pensionistas tinham instituidor resolvido; os demais ficam só com nome e CPF de origem.

**Não existem no sistema:** tipo de vínculo do responsável (mãe, tutor), documento de representação, "responsável principal", vigência da responsabilidade, prazo de duração e data prevista de término do benefício.

**Condição válido/inválido:** só existe como grau de deficiência da pessoa (`pessoa.deficiencias(tipo, grau)`, `grau` = `PARCIAL`/`TOTAL`/`NAOINVALIDO`). A fonte trata PARCIAL ou TOTAL como "Inválido". O **nome da invalidez** (motivo) é o tipo da deficiência: `d.$tipo?.descricao` devolve "Auditiva", "Física", "Mental"... (validado numa base de teste: `TOTAL/Auditiva`). A fonte mostra "Inválido (Total) - Auditiva".

**Como descobrir os campos:** API de metadados (`conhecimento/_geral/licoes/2026-11-29-campos-das-fontes-pela-api-de-metadados.md`), tipo `Pensionista` dentro de `types` de `pessoal.matriculas.busca`. Os valores dos enums estão em `enums`.

Visto em: `demandas/2026-12-10-itaprev-listagem-pensionistas-dinamica/fonte.groovy`.
