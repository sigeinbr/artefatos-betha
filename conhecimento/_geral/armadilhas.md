# Armadilhas comuns (todos os sistemas)

Cada item aponta para a lição de origem, quando houver.

## Acumular em mapa somando duas vezes o primeiro valor

```groovy
// ERRADO: o primeiro item entra duas vezes
se (!mapa[chave] ?: falso) { mapa[chave] = valor }
mapa[chave] += valor

// CERTO
mapa[chave] = (mapa[chave] ?: 0) + valor
```
Lição: `conhecimento/patrimonio/licoes/2026-11-18-soma-duplicada-agrupamento.md`.

## Relatório "concluído" que não atende o pedido

Uma execução sem erro não prova que o relatório está certo. Antes de entregar, passe pela skill `conferir`: cada item do pedido precisa estar ligado a uma coluna ou filtro. No caso de Porto Real, o pedido trazia processo e nota fiscal e o relatório entregue não tinha nenhum dos dois.

## Busca dentro de `percorrer` (N+1)

Fazer `busca(..., primeiro: true)` para cada item (por exemplo, buscar a unidade do organograma de cada bem) multiplica o tempo de execução. Prefira:
- trazer o campo aninhado já na primeira busca (`campos: "organograma(numero, descricao)"`); ou
- guardar em cache num mapa: `cacheUnidade[numero] = cacheUnidade[numero] ?: busca(...)`.

## Delimitador errado no critério

Ids numéricos usam `[delimitador: ""]`. Textos e datas usam `[delimitador: "'"]`. Datas precisam estar em `yyyy-MM-dd` (use `.formatar("yyyy-MM-dd")`).

## Parâmetro opcional de seleção

`parametros.p_x.selecionado.valor` dá erro quando nada foi selecionado. Use `parametros.p_x.selecionado?.valor ?: nulo`.

## Tipo do campo no esquema × .jrxml

Se o esquema diz `Esquema.inteiro` e o `<field>` diz `java.lang.Integer`, o relatório falha. O certo é `java.lang.Long`. Veja a tabela em `bfc-fonte-dinamica.md`.
