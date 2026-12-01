---
data: '2026-12-01'
sistema: folha
status: validada
origem: 2026-12-01-pirai-siope-campos-adicionais
tags: [bfc, remuneracoes, camposAdicionais, matriculas]
---

# A matrícula dentro de `remuneracoes` não tem `camposAdicionais`

**Erro:** `Dados.folha.v2.remuneracoes.busca(campos: "matricula(id, funcionario(camposAdicionais(padrao(...))))")` → "O campo 'camposAdicionais' não existe em 'FuncionarioFonteDados'".

**Causa:** o `funcionario` que vem pela folha calculada é um tipo reduzido, sem campos adicionais.

**Correção:** pegue só `matricula(id, organograma(id))` da folha e leia os campos adicionais em `Dados.pessoal.v2.matriculas` (estado atual) ou `historicoMatricula` (na vigência), em blocos de ids:

```groovy
percorrer(ids.collate(300)) { bloco ->
  percorrer(Dados.pessoal.v2.matriculas.busca(campos: "id, funcionario(camposAdicionais(padrao(segmento_de_atuacao)))",
                                               criterio: "id in (" + bloco.join(",") + ")")) { m -> ... }
}
```
