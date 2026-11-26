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
