# Padrões que funcionam: Patrimônio

Cada padrão cita onde foi visto (`exemplos/patrimonio/<slug>` ou uma demanda).

## Unidade do organograma (2 níveis, formato `NN.NNN`)

O número do organograma é um texto de dígitos. A **unidade** corresponde aos 5 primeiros dígitos completados com `00000`:

```groovy
numUnidade = item.organograma.numero.take(5) + "00000"
dadosUnidade = Dados.patrimonio.v1.organogramas.busca(campos: "numero, descricao",
    criterio: "numero = '${numUnidade}'", primeiro: true)
unidade = dadosUnidade.numero.take(2) + "." + dadosUnidade.numero.take(5).drop(2)   // "11.001"
rotulo = "$unidade - $dadosUnidade.descricao"
```

O filtro por unidade digitada pelo usuário (5 dígitos) é `Criterio.onde("organograma.numero").comecaCom(p_unidade, [delimitador: "'"])`. Valide antes com `suspender` (5 caracteres, só números).

Guarde as unidades num mapa para não repetir a busca a cada bem (ver `conhecimento/_geral/armadilhas.md`).

Visto em: `[TESTE] Relatório por fornecedor e por empenho - RJ` (script 9388817).

## Empenho como texto `numero/ano`

`bens.numeroAnoEmpenho` vem como `"203/2025"`. Para separar:

```groovy
partes = (item.numeroAnoEmpenho ?: "").split("/")
empenhoNumero = partes.size() > 1 ? partes[0].toInteger() : 0
empenhoAno    = partes.size() > 1 ? partes[1].toInteger() : 0
```

Visto em: o mesmo script.

## Filtros padrão de um relatório de bens

Os parâmetros `p_entidade` (seleção, obrigatório), `p_dataInicial`/`p_dataFinal` (datas, sobre `dataAquisicao`), `p_fornecedor` (seleção opcional) e `p_unidade` (texto de 5 dígitos, opcional) entram todos no mesmo `Criterio`, porque os valores nulos são descartados.

## Organograma de nível N de um bem (prefixo calculado, não fixo)

O número do organograma é um texto de dígitos completado com zeros, e o tamanho de cada nível muda de cliente para cliente. Calcule o prefixo por configuração e nível, com uma busca só:

```groovy
orgs = Dados.patrimonio.v1.organogramas.busca(campos: "id, numero, descricao, nivel, configuracao(id)")
orgPorId = [:]; porNivel = [:]; digitos = [:]
percorrer (orgs) { o ->
  orgPorId[o.id] = o
  chave = "${o.configuracao?.id ?: 0}|${o.nivel ?: 0}"
  sig = (o.numero ?: "").replaceAll("0+\$", "").size()
  digitos[chave] = Numeros.maximo(digitos[chave] ?: 1, sig ?: 1)
}
percorrer (orgs) { o ->
  chave = "${o.configuracao?.id ?: 0}|${o.nivel ?: 0}"
  se (!porNivel[chave]) { porNivel[chave] = [:] }
  porNivel[chave][(o.numero ?: "").take(digitos[chave])] = o
}
// organograma de nível N do bem (b.organograma.id): porNivel["cfg|N"][numeroDoBem.take(digitos["cfg|N"])]
```

Guarde o resultado num mapa por `organograma.id` (cache). O nível 1 pode ser a própria entidade: confira a distribuição antes de escolher o nível (lição `2026-11-30-organograma-nivel1-pode-ser-a-entidade.md`).

Visto em: demanda `2026-11-30-brejetuba-exportacao-bens-csv-importacao`.

## Gerar CSV de layout fixo (importação)

- `Arquivo.novo("x.csv", "txt")` (UTF-8) e montar a linha à mão: `colunas.collect { c -> campoCsv(linha[c]) }.join(";")`, com aspas só quando o texto tem `;` ou `"` (aspas internas dobradas) e sem `\r\n\t` nos textos.
- Valor `1234,56` sem `String.format`: `c = Numeros.arredonda(v * 100, 0).toLong()` → `c.intdiv(100) + "," + (c % 100).toString().padLeft(2, "0")`.
- Datas: `dataAquisicao.formatar("dd/MM/yyyy")` funciona no `LocalDate` do Patrimônio.
- Gere junto um `resumo.txt` só com contagens e avisos (obrigatório vazio, chave repetida, data fora da faixa) para a conferência.

Visto em: a mesma demanda (script `[AGENTE] Exportação de bens - layout CSV de importação`). O CSV gerado foi importado com sucesso pelo técnico (2026-11-30): o formato está validado no importador.
