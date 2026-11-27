---
demanda: 2026-11-26-porto-real-fornecedor-empenho
veredito: aprovado
conferido_em: '2026-11-26'
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: bens incorporados por fornecedor ou empenho (Porto Real)

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | Fornecedor (ou doador) | coluna `fornecedor` (`bens.fornecedor.pessoa.nome`; "Não informado" se vazio) | sim |
| 2 | Processo | coluna `processo` (`bens.numeroAnoProcesso`) | sim |
| 3 | Empenho | coluna `empenho` (`bens.numeroAnoEmpenho`) | sim |
| 4 | Nota fiscal (inclusive de doação) | coluna `notaFiscal` (tipo do comprovante + número) | sim |
| 5 | Valor incorporado | coluna `valorIncorporado` (soma de `vlAquisicao`) + totais por grupo e geral | sim |
| 6 | Por fornecedor **ou** por empenho | parâmetro "Agrupar por" (Fornecedor/Empenho); os dois executados | sim |
| 7 | Bens doados identificados | coluna `tipoAquisicao` (no período testado só houve "Compra") | sim (sem doação no período) |
| 8 | No período ou no ano | parâmetros de data inicial/final sobre `dataAquisicao` | sim |
| 9 | Entidade | parâmetro "Entidade" (obrigatório) | sim |
| 10 | Unidade (opcional) | parâmetro "Unidade", 5 dígitos, filtro `organograma.numero like` | sim (não exercitado com valor) |
| 11 | Totais e contagem | rodapé de grupo e geral: registros, quantidade de bens, valor | sim |

## Totais

| Medida | Relatório | Consulta independente | Relatório anterior ([TESTE], imagem do cliente) | Diferença |
|---|---|---|---|---|
| Registros (linhas) | 9 | — | 9 | 0 |
| Quantidade de bens | 385 | 385 | — | 0 |
| Total incorporado | 421.315,86 | 421315.86 | 421.315,86 | 0 |

Consulta independente: script `[AGENTE] Conferência - patrimonio` (id 9390361), que soma `bemValores.vlAquisicao` direto de `bens`, sem agrupamento, e devolve o resultado por `suspender` → "CONFERENCIA bens=385 total=421315.86".

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Contexto | PREFEITURA MUNICIPAL DE PORTO REAL |
| Entidade | FUNDO MUNICIPAL DE EDUCACAO PORTO REAL (id 12101) |
| Data inicial / final | 01/01/2025 a 31/12/2025 |
| Unidade | (vazio) |
| Agrupar por | Fornecedor; depois Empenho |

## Execuções

- Fonte `[AGENTE] Fonte - Bens incorporados por fornecedor ou empenho` (script 9390360), versão 3: Concluído. As versões 1 e 2 deram erro (ver lições de 2026-11-26).
- Relatório `[AGENTE] Bens incorporados por fornecedor ou empenho` (relatório 3192141), versão 2: Concluído duas vezes (Fornecedor e Empenho).
  https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/32/relatorio/3192141
- 2026-11-27: títulos sem o município (`[AGENTE] Fonte - Bens incorporados por fornecedor ou empenho`, `[AGENTE] Bens incorporados por fornecedor ou empenho`). Fonte republicada na versão 4 só com a 1ª linha de comentário trocada; relatório na versão 3 só com o título trocado. `fonte.groovy` ganhou a linha final `// 2026-11-26` que já estava no Studio.

## Observações para o técnico

- Em relação ao `[TESTE]` anterior, este relatório **acrescenta processo, nota fiscal, tipo de aquisição e quantidade de bens**, e permite escolher o agrupamento.
- A linha "Filtros" mostra a Entidade como `{"valor":"12101","descricao":"..."}`. É o texto padrão da plataforma (`RELATORIO_PARAMETROS`) para parâmetros de lista. Se incomodar, dá para montar a linha de filtros à mão no .jrxml.
- No agrupamento por Empenho, a ordem é alfabética (19/2025, 203/2025, 42/2025...). Para ordem numérica, a fonte precisaria entregar ano e número separados. É uma melhoria sugerida.
- Não houve bem doado em 2025 no Fundo de Educação, então a identificação de doação (coluna "Tipo de aquisição") não foi vista com dado real.
