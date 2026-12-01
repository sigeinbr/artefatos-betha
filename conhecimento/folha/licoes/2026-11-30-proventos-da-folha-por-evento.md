---
data: '2026-11-30'
sistema: folha
status: validada
origem: 2026-11-30-resende-descompressao-salarial
tags: [remuneracoes, buscaEventosDeFolhas, nivelSalarial, classeReferencia, aposentado, totalBruto, desempenho, periodo]
---

# Proventos por evento: soma = `totalBruto`; nível/classe/referência na matrícula da folha

**Descobertas (execuções "Concluído" em entidade cliente, folha mensal integral):**

1. `remuneracoes.busca(criterio: "competencia = 'AAAA-MM' and tipoProcessamento = 'MENSAL' and subTipoProcessamento = 'INTEGRAL'")` + `buscaEventosDeFolhas(parametros: [folhasIds: ids.join(',')], campos: "folhaId, codigoEvento, descricaoEvento, tipo, valorCalculado, replicado")`, em lotes de 100 folhas. A soma dos eventos com `tipo == 'VENCIMENTO'` e `!replicado` foi **igual** à soma de `totalBruto` das folhas, até o centavo. Serve de conferência independente.
2. A matrícula aninhada na folha (`remuneracoes.matricula`, tipo `MatriculaRemuneracao`) traz `funcionario(cargo, nivelSalarial(descricao), classeReferencia(classe, referencia))` e o mesmo para `estagiario(...)`.
3. **Erro:** "O campo 'cargo' não existe em 'Aposentado'". `aposentado` e `pensionista` têm `nivelSalarial` e `classeReferencia`, mas **não têm `cargo`**. Peça `cargo` só em `funcionario` e `estagiario`.
4. Escolha o sub-objeto pelo `tipo` da matrícula (`FUNCIONARIO`, `ESTAGIARIO`, `APOSENTADO`, `PENSIONISTA`), não com `?:`. Com valor padrão, o objeto do outro tipo pode vir não nulo.
5. "Nível" e "letra" de plano de cargos: numa entidade, `nivelSalarial.descricao` = "NIVEL 5", `classeReferencia.classe` = "H" e `classeReferencia.referencia` = "05". O nome que o cliente dá ("nível", "letra") pode corresponder a qualquer um dos três: mostre os três ou confirme.

```groovy
sub = mat?.funcionario
se (mat?.tipo == 'ESTAGIARIO') { sub = mat?.estagiario }
se (mat?.tipo == 'APOSENTADO') { sub = mat?.aposentado }
se (mat?.tipo == 'PENSIONISTA') { sub = mat?.pensionista }
cargo = mat?.funcionario?.cargo?.descricao ?: (mat?.estagiario?.cargo?.descricao ?: '')
```

**Visto também no ajuste 1 da mesma demanda:**

6. **Erro:** "Só é possível buscar eventos de até 100 folhas". `buscaEventosDeFolhas` aceita no máximo **100** ids em `folhasIds`: use `collate(100)`.
7. **Desempenho em período:** cerca de 6 mil folhas por competência → cerca de 30 s por competência. 10 competências levaram cerca de 7 min e meio, quase todo o tempo em `buscaEventosDeFolhas`. Para não multiplicar o custo, faça a primeira busca só com `id, competencia, matricula(id)` e busque os campos de cadastro só da folha mais recente de cada matrícula: `remuneracoes.busca(criterio: "id in (...)", campos: ...)` em lotes de 500 (funcionou).
8. **Somar no script, não no relatório:** agregue `matrícula × coluna` num mapa antes de `inserirLinha`. O número de linhas da fonte fica igual ao de servidor × coluna, qualquer que seja o tamanho do período.
9. `codigoEvento` vem como `Long`: `[1, 564].contains(ev.codigoEvento)` dá **falso**. Compare por texto (`mapa[ev.codigoEvento.toString()]`) ou use `.intValue()`.
