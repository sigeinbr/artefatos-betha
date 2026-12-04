---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: contabil
tipo: relatorio
recebido_em: '2026-12-03'
tecnico: elieltf
---

# Relatório de bloqueios/desbloqueios

## Pedido do cliente (texto original)

> Preciso de um relatório de bloqueios/desbloqueios que tenha:
> coluna: Número do bloqueio, data bloqueio, Número Despesa, Número do recurso, Dotação, Descrição do Bloqueio, valor bloqueado, valor desbloqueado, saldo
> Opção de agrupador por organograma
> Filtros: entidade, exercicio, número da despesa (lista multipla), número do recurso (lista multipla), natureza da despesa (lista multipla com "começa com")
> ordem: data, número do bloqueio

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Número do bloqueio | coluna | `bloqueio.id` (o número mostrado no cadastro de bloqueios) |
| 2 | Data do bloqueio | coluna | `bloqueio.data` |
| 3 | Número da despesa | coluna | `bloqueio.despesa.numero` |
| 4 | Número do recurso | coluna | `recursoVinculo.recurso.numero` com a máscara do exercício |
| 5 | Dotação | coluna | organograma.função.subfunção.programa.ação.natureza da despesa |
| 6 | Descrição do bloqueio | coluna | `bloqueio.finalidade` |
| 7 | Valor bloqueado | coluna | `recursoVinculo.valor` do bloqueio |
| 8 | Valor desbloqueado | coluna | soma dos desbloqueios do bloqueio no mesmo recurso, com data até a data final |
| 9 | Saldo | coluna | bloqueado − desbloqueado |
| 10 | Agrupar por organograma | grupo opcional | parâmetro Sim/Não; com Sim, subtotal por organograma da despesa |
| 11 | Entidade | filtro, lista múltipla | entidades da base; consolida |
| 12 | Exercício | filtro obrigatório | |
| 13 | Data inicial / data final | filtro | sobre a data do bloqueio; data final também limita os desbloqueios |
| 14 | Número da despesa | filtro opcional, texto com números por vírgula | a lista dinâmica não buscava pelo número (ajuste de 2026-12-04) |
| 15 | Número do recurso | filtro opcional, lista múltipla | |
| 16 | Natureza da despesa | filtro opcional, lista múltipla indefinida "começa com" | digitada sem máscara (ex.: `339030`), `?` é coringa de um dígito; cada valor vira `like 'xxx%'` (ajuste de 2026-12-04, tarde) |
| 17 | Total geral | total | bloqueado, desbloqueado, saldo (decisão do agente) |
| 18 | Data, depois número do bloqueio | ordenação | dentro do organograma quando agrupado |
| 19 | Somente bloqueios com saldo | filtro opcional, Sim/Não (padrão Não) | com Sim, só linhas com saldo > 0 (ajuste de 2026-12-04, tarde) |

## Decisões sobre ambiguidades

- Bloqueio dividido entre recursos → uma linha por bloqueio × recurso; valores daquele recurso (técnico).
- Período → filtro data inicial/final do bloqueio além do exercício; desbloqueado e saldo consideram desbloqueios até a data final (técnico).
- Entidade → lista múltipla das entidades da base, consolidando (técnico).
- Entidade de teste → PREFEITURA MUNICIPAL DE PORTO REAL (como nas demandas anteriores de Porto Real).
- Número do bloqueio → `bloqueio.id` (decisão do agente; conferir com a tela de bloqueios).
- Ajuste pedido em 2026-12-04: a busca do recurso deve achar pelo número (feito: campo "Filtro" com `numero`, digitar sem pontos); a despesa não buscava o número digitado → técnico escolheu campo de texto com números separados por vírgula.
- Ajustes pedidos em 2026-12-04 (tarde):
  - Filtro "Somente bloqueios com saldo" (Sim/Não, padrão Não). Com Sim, a fonte descarta as linhas bloqueio × recurso com saldo ≤ 0, antes de ordenar.
  - Natureza da despesa sem máscara: o técnico pediu o mesmo esquema do parâmetro "Natureza da despesa" do Balancete da Despesa - RJ (lista múltipla **indefinida**, digitada sem pontos, `?` como coringa). Cada valor digitado vira `like 'valor%'`, sem a conversão pela máscara. O técnico ajustou a leitura do parâmetro no script (`.valor`) e o tipo do parâmetro no script (Caracter, indefinida) e confirmou que ficou como esperado.
