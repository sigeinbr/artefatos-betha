---
data: '2026-12-01'
sistema: rh
status: validada
origem: 2026-12-01-pirai-vales-transporte-quebras
tags: [vale-transporte, despesasValeTransporte, empresa, metadados]
---

# Vale-transporte: empresa da rota, quantidade de passes e o que é a "faixa"

**Descoberta:** em `Dados.rh.v1.despesasValeTransporte` (uma linha por trajeto do servidor na competência), os metadados (`/ativos/5f0e699337eca8010504e2fe/metadados`) trazem:

| Campo | Tipo | Uso |
|---|---|---|
| `linhaTrajeto.rota.empresa` | `PessoaJuridica(id, cnpj, razaoSocial, nomeFantasia, tipo, numeroAns)` | a empresa (no sistema antigo do cliente, "Local de Compra") |
| `linhaTrajeto.rota.linha` | String | o nome da linha; o prefixo costuma indicar a empresa |
| `linhaTrajeto.faixa.descricao` | String | **dias da semana** (ex.: "2,3,4,5,6 FEIRA"), não o meio de transporte; o RH não tem "meio de transporte" |
| `quantidadePasses` | Integer | a "Qtde" (passes no mês) |
| `quantidadeDias` | Integer | dias utilizados |
| `valorUnitario`, `valorServidor`, `valorEntidade` | BigDecimal | valor total do trajeto = `valorServidor + valorEntidade` = `quantidadePasses × valorUnitario` |
| `valeTransporteDespesa.competencia` | YearMonth | compare por texto: `competencia.toString() == "2026-11"`, ou com o `parametros.competencia.valor` |

**Como usar** (quebra por empresa e por servidor, validada contra uma soma direta do tema):

```groovy
campos: "quantidadeDias, quantidadePasses, valorUnitario, valorEntidade, valorServidor, linhaTrajeto(rota(id, linha, empresa(id, cnpj, razaoSocial, nomeFantasia)), faixa(descricao), id), valeTransporteDespesa(competencia, id, matricula(id, numero, pessoa(nome, id))), id"
empresaNome = empresa?.nomeFantasia ?: (empresa?.razaoSocial ?: "Empresa não informada")
```

No .jrxml: `sortField` empresa → ordem → matrícula; grupo Empresa (`isReprintHeaderOnEachPage`) e grupo Servidor (`$F{matricula}`) com rodapés `Sum`.

**Armadilha herdada dos modelos RJ/PMP:** buscar `Dados.pessoal.v2.matriculas` dentro do `percorrer`, uma vez por **trajeto**, só para o organograma. Guarde num mapa por matrícula e busque uma vez por servidor.
