---
demanda: 2026-11-29-itatiaia-pagamentos-por-documento
veredito: aprovado
conferido_em: '2026-11-29'
entidade_contexto: PREFEITURA MUNICIPAL DE ITATIAIA
---

# Conferência: Pagamentos por documento (teste)

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Data do pagamento | coluna `dataPagamento`: `pagamentosEmpenhos.data`; na despesa extra, `baixa.data` | sim |
| 2 | Número | coluna `numero`: `numeroCadastro.numero/exercicio.ano` do pagamento ou da despesa extra | sim |
| 3 | Empenho | coluna `empenho`: número/ano do empenho (com "sub. N" no subempenho); "Desp. extra" na despesa extra | sim |
| 4 | Fornecedor | coluna `fornecedor`: credor do empenho (ou da diária, precatório, dívida); credor da despesa extra | sim |
| 5 | Recurso | coluna `recurso`: `recursos.pagamentos` / `recursos.despesasExtras`, "número - descrição" | sim |
| 6 | Documento: nota fiscal | coluna `notaFiscal`: `comprovantesLiquidacoes` das liquidações pagas; `comprovantes.despesasExtras` na despesa extra | sim |
| 7 | Documento: documento da baixa | coluna `documento`: `baixa.numeroDocumento` | sim |
| 8 | Valor (bruto, anulado, líquido) | colunas `valorBruto` (`valorTotalPagamento` / `valor` da despesa extra), `valorAnulado` (anulações no período), `valorLiquido` | sim |
| 9 | Data início e data final | `p_dataInicial`, `p_dataFinal` (obrigatórios): data do pagamento / da baixa e data da anulação | sim |
| 10 | Entidade | `p_entidade` (opcional), lista de entidades da Suíte | sim |
| 11 | Agrupar por fornecedor/documento | `p_agrupar` (Fornecedor/Documento): grupo com subtotal | sim |
| 12 | Exibir anulações | `p_anulacoes` (Sim/Não): Não esconde as colunas de anulado e líquido e as linhas só de anulação | sim |
| 13 | Total geral | rodapé "Total geral (N pagamentos)" | sim |

## Totais

Consulta independente: `[AGENTE] Conferência - tesouraria` (script 9390649), por outro caminho:
- pagamento de empenho pela soma de `pagamentosVinculosLiquidacoes.valor`;
- despesa extra pela soma de `classificacoesDespesasExtras.valor`;
- anulação de pagamento por `anulacoes.vinculosPagamentosLiquidacoes`, contando cada anulação uma vez.

Sem filtro de entidade (todas as entidades do banco de Itatiaia).

| Período | Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|---|
| 01/01 a 31/01/2025 | Linhas | 307 | 307 | 0 |
| | Bruto | 22.163.033,52 | 22.163.033,52 | 0 |
| | Anulado | 202,00 | 202,00 | 0 |
| | Líquido | 22.162.831,52 | 22.162.831,52 | 0 |
| 01/01 a 31/12/2025 | Linhas | 15.535 | 15.855 − 320 = 15.535 | 0 (explicada abaixo) |
| | Bruto | 553.014.116,58 | 553.014.116,58 | 0 |
| | Anulado | 1.171.692,05 | 5.177.668,16 − 4.005.976,11 = 1.171.692,05 | 0 (explicada abaixo) |
| | Líquido | 551.842.424,53 | 551.842.424,53 | 0 |

**Diferença explicada:** em 2025, 320 despesas extras foram anuladas sem nunca terem tido baixa (data da baixa vazia, ano 1800; anulação igual ao valor da despesa). Conferido na conferência 2. Isso é cancelamento da despesa, não anulação de pagamento: a fonte (versão 3) deixa essas anulações de fora.

**Composição de 2025:**

| Item | Quantidade | Valor |
|---|---|---|
| Pagamentos de empenho | 10.091 | 332.174.774,10 |
| Despesas extras pagas | 5.444 | 220.839.342,48 |
| Pagamentos de fora do período anulados em 2025 | 0 | — |

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Contexto | PREFEITURA MUNICIPAL DE ITATIAIA |
| Entidade | vazio (todas) |
| Datas | 01/01/2025–31/01/2025; 01/01/2025–31/12/2025 |
| Agrupar por | Fornecedor; Documento (janeiro) |
| Exibir anulações | Sim; Não (janeiro: colunas escondidas, cabeçalho "Valor", mesmo total bruto) |

## Execuções

- Fonte `[AGENTE] Fonte - Pagamentos por documento` (script 9390650):
  - versão 2: primeira;
  - versão 3: deixa de fora a anulação de despesa extra sem baixa;
  - **versão 4: ordem dos grupos sem acento e sem diferenciar maiúsculas** (vigente).
- Relatório `[AGENTE] Pagamentos por documento` (relatório 3192243), todas as execuções "Concluído":
  - janeiro: 8 s, 26 páginas;
  - ano: 59 s, 1.320 páginas;
  - **versão 3** com a coluna Número mais larga.
- Scripts de conferência guardados na pasta: `exploracao.groovy` (nomes de campos e tamanhos), `conferencia.groovy` (1: totais), `conferencia-anulacoes-de.groovy` (2: anulações de despesa extra sem baixa).

## Observações para o técnico

- **O documento da baixa é texto livre e repete entre pagamentos.** No agrupamento por documento, pagamentos diferentes com o mesmo número (por exemplo, "10") ficam no mesmo grupo. Em janeiro de 2025, 151 dos 307 pagamentos não têm documento e caem em "Sem documento".
- **Nota fiscal:** só cerca de 1/3 das liquidações pagas em 2025 têm comprovante. A coluna mostra o número da nota (com série); os outros tipos de comprovante aparecem com o nome do tipo ("Doctos Diversos 81/2025", "Fatura ... 107456").
- **Despesa extra entra inteira:** inclui as retenções e consignações pagas como despesa extra. Em 2025 são 40% do bruto.
- **Anulação parcial:** pagamentos com parte anulada no período mostram o líquido reduzido; pagamento anulado por inteiro fica com líquido zero.
- **Sem dado de teste:** anulação, no período, de pagamento feito antes do período (não houve em janeiro nem em 2025). A regra está na fonte, mas não foi conferida com movimento real.
- O relatório anual sai com mais de 1.300 páginas; para o cliente, vale sugerir períodos menores ou filtro por entidade.
