---
data: '2026-12-16'
sistema: _geral
status: validada
origem: 2026-12-16-rio-das-flores-liquido-pensionista-13o
tags: [bfc, percorrer, each, continuar, continue, laco, pensionista]
---

# `continuar()` só vale dentro de `percorrer`; dentro de `.each` use `continue`

**Erro/descoberta:** num relatório de líquido de pensionista (folha), o filtro de banco 104 não listava um pensionista no 13º, mas o mesmo filtro funcionava no mensal e o banco 001 funcionava nos dois. O filtro e os dados estavam certos.

**Causa:** o laço dos dependentes do rateio era `rateio.each{ rDep -> ... continuar() ... }`. `continuar()` é o "continue" do `percorrer`. Dentro de um `.each` nativo do Groovy ele não pula só o item atual: sobe e encerra o laço em volta. Ao descartar o primeiro dependente (por exemplo o do outro banco), os dependentes seguintes do mesmo evento nunca eram lidos.
- No mensal cada evento tem um dependente só, então não há "seguintes" para perder.
- No 13º o mesmo evento é rateado entre vários dependentes, e o pensionista do 104 vinha depois do descartado.
- Com banco 001 funcionava porque o dependente do 001 vinha primeiro.

**Correção / como usar:** regra confirmada pelo técnico: `percorrer` usa `continuar()`, `.each` usa `continue`. Não misture. Na dúvida, use `percorrer`:

```groovy
// ERRADO: continuar() dentro de .each aborta o laço externo
dependentes.each{ rDep ->
  se(!passaNoFiltro(rDep)){ continuar() }
  ...
}

// CERTO
percorrer(dependentes){ rDep ->
  se(!passaNoFiltro(rDep)){ continuar() }
  ...
}
```

Sintoma típico: filtro que "funciona para uns e não para outros" conforme a ordem da lista. Procure `continuar()` dentro de qualquer `.each{}` no script.

Visto também (regra geral de fluxo): `se`/`senao` são closures próprios; `retornar` dentro deles não sai da função (`2026-12-10-retornar-dentro-de-se-nao-sai-da-funcao.md`).
