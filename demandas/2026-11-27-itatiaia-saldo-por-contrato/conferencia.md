---
demanda: 2026-11-27-itatiaia-saldo-por-contrato
veredito: aprovado
conferido_em: '2026-11-27'
entidade_contexto: PREFEITURA MUNICIPAL DE ITATIAIA
---

# Conferência: Saldo por contrato (teste)

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Número/ano | coluna `numeroAno`: `numeroTermo/ano`; sem termo, o número da ata; sem os dois, "Seq. <sequencial>" | sim |
| 2 | Data assinatura | coluna `dataAssinatura` | sim |
| 3 | Fornecedor | coluna `fornecedor` (`fornecedor.pessoa.nome`) | sim |
| 4 | Valor contratado | coluna `valorContratado`: soma de `contratacoes.itens.valorTotal` | sim |
| 5 | Valor alterações | coluna `valorAlteracoes`: itens dos aditivos e apostilamentos até a data final (regra abaixo) | sim |
| 6 | Valor total | coluna `valorTotal` = contratado + alterações | sim |
| 7 | Valor solicitado | coluna `valorSolicitado`: itens das SF até a data final, menos itens anulados até a data final | sim |
| 8 | Valor entregue | coluna `valorEntregue`: recebimentos até a data final (definitiva; sem ela, provisória) | sim |
| 9 | Saldo a solicitar | coluna `saldoSolicitar` = total − solicitado | sim |
| 10 | Saldo solicitado a entregar | coluna `saldoEntregar` = solicitado − entregue | sim |
| 11 | Data inicial e final (obrigatórias) | `p_dataInicial`, `p_dataFinal` sobre `dataAssinatura`; a data final também corta os movimentos | sim |
| 12 | Entidade (opcional) | `p_entidade`, lista de entidades da Suíte | sim |
| 13 | Contrato (lista múltipla) | `p_contratos`, fonte "Listagem das contratações" (valor `id`) | sim |
| 14 | Apenas vigentes | `p_vigentes` (Não/Sim): situação Em execução e fim da vigência (com prorrogação) na data final ou depois | sim |
| 15 | Ordem: data assinatura, número | ordenação na fonte (data, número do termo, sequencial) | sim |
| 16 | Total geral | rodapé "Total geral (N contratos)" com as 7 colunas de valor | sim |

## Totais

Consulta independente: `[AGENTE] Conferência - contratos` (script 9390603), pelos campos já somados nos itens (`vlAditivo`, `vlSolFornec`, `valorTotalRecebimento` do item da SF). Esses campos não têm corte de data; por isso a comparação usa a data final = hoje.

**Assinatura de 01/01/2025 a 27/11/2026, sem filtros:**

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Contratos | 828 | 828 | 0 |
| Contratado | 192.981.132,08 | 192.981.132,08 | 0 |
| Alterações | 21.760.605,36 | 21.451.899,06 − 19.800,00 + 328.506,30 = 21.760.605,36 | 0 (explicada abaixo) |
| Solicitado | 138.245.826,77 | 138.245.826,77 | 0 |
| Entregue | 67.955.156,45 | 67.956.090,47 − 934,02 = 67.955.156,45 | 0 (explicada abaixo) |

As duas diferenças em relação ao campo somado são regras de propósito da fonte:
- **Alterações:**
  - um aditivo de 19.800,00 tem data depois da data final, e a fonte corta;
  - o reequilíbrio financeiro (3 itens de uma ata) entra pela diferença de preço, 328.506,30, conferida pelo número do item (conferência 4); o campo `vlAditivo` não conta reequilíbrio.
- **Entregue:** dois recebimentos têm data definitiva em 2028 e 2102 (910,22 + 23,80), depois da data final. Parecem erro de digitação no cliente.

**Assinatura em 2025 (01/01 a 31/12/2025):**

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Contratos, sem filtros | 441 | 441 | 0 |
| Contratos, apenas vigentes | 283 | 283 (critério com `dataNovaVigenciaFinal is null`) | 0 |

**Regra das alterações por tipo de aditivo** (conferências 5 e 7, nos 12 contratos do banco com supressão ou reajuste, de qualquer data):
- **Somam:** acréscimo e prazo com acréscimo, pelo `valorTotal` do item do aditivo.
- **Subtrai:** supressão.
- **Entram pela diferença de preço:** reajuste e reequilíbrio financeiro, calculada como quantidade × (novo preço − preço anterior). O `valorTotal` desses itens é o novo total da quantidade restante, não a diferença.
- **Não entram:** prazo, cessão (os itens repetem o valor cheio do contrato), outras cláusulas e prazo com supressão (o Contratos não os conta no `vlAditivo`, e um deles tinha quantidade 0 com total preenchido).
- Com essa regra, **11 de 12** contratos batem com `vlAditivo`. O que sobra tem uma supressão maior que os acréscimos do item: o `vlAditivo` parece parar em zero, e a fonte desconta a supressão inteira.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Contexto | PREFEITURA MUNICIPAL DE ITATIAIA |
| Datas | 01/01/2025–31/12/2025; 01/01/2025–27/11/2026; 01/01/2026–27/11/2026; 01/01/2020–27/11/2026 |
| Apenas vigentes | Não; Sim (2025) |
| Contratos | vazio; 1 contrato sem termo de 2009 (fica de fora, certo); 1 ata + 1 contrato de 2026 (2 linhas) |

## Execuções

- Fonte `[AGENTE] Fonte - Saldo por contrato` (script 9390604):
  - versão 2: primeira, somava o valor cheio do reequilíbrio e dos tipos desconhecidos;
  - versão 3: diferença de preço no reajuste e no reequilíbrio;
  - **versão 4: lista fechada de tipos de aditivo** (vigente).
- Relatório `[AGENTE] Saldo por contrato` (relatório 3192227), todas as execuções "Concluído":
  - versões 2 a 5, entre 2 e 12 s;
  - **versão 5** traz a coluna Número/ano mais larga e, sem dados, mostra o cabeçalho e os totais zerados.
- Scripts de conferência guardados na pasta: `exploracao.groovy`, `conferencia.groovy`, `conferencia-divergencias.groovy` (versão final: conferência 4), `conferencia-supressao.groovy` (5), `conferencia-supressao-detalhe.groovy` (6), `conferencia-regra-aditivos.groovy` (7), `conferencia-filtro.groovy` (8).

## Observações para o técnico

- **Os totais da contratação não servem para saldo:** `valorOriginal` vem 0 nas adesões e desatualizado em atas, e `valorAditivos` está dobrado em alguns contratos. O relatório soma sempre pelos itens e movimentos.
- **Atas sem número.** Atas e adesões vêm com número de termo 0/0. O relatório mostra o número da ata, quando existe, ou "Seq. <sequencial>". Na lista do parâmetro Contratos, essas contratações aparecem só com o objeto.
- **A lista de contratos traz todos os anos e todas as entidades do banco.** Escolher um contrato fora do período, ou uma compra direta sem termo, gera o relatório sem linhas. Melhoria possível: filtro avançado na lista pela entidade e pelo tipo de instrumento.
- **Datas de recebimento erradas no cliente** (2028 e 2102): esses recebimentos só entram com a data final depois delas.
- **Sem dado de teste:** apostilamento com diferença de valor (o único do banco tem diferença 0) e SF de repactuação (1 no banco, fora do período). As regras seguem o modelo `relatorio-de-saldos-das-contratacoes` e ainda não foram conferidas com movimento real.
- **Cancelados ficam de fora;** rescindidos e encerrados entram quando "Apenas vigentes" = Não.
- **Filtros no cabeçalho:** a lista de contratos sai em JSON, como nos outros relatórios.
