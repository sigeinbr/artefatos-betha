---
demanda: 2026-12-10-porto-real-notas-sem-quebra-prestador
veredito: aprovado
conferido_em: 2026-12-10
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Listagem de notas fiscais por data de emissão (sem quebra por prestador)

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | Novo modelo a partir da Listagem de notas fiscais (Padrão) | cópia `[AGENTE]` do relatório 1347781; mesma fonte padrão e mesmos parâmetros; só o .jrxml muda | sim |
| 2 | Retirar a quebra por prestador | grupo `prestador` e as 4 variáveis do total por prestador removidos (`gera-jrxml.py`) | sim |
| 3 | Coluna para listar os prestadores | coluna "Prestador" (x 300, largura 101): `prestadorNome (CPF/CNPJ formatado)`, com quebra de linha | sim |
| 4 | Todas as notas da competência | grupo `competencia` mantido, com "Total de notas na competência" | sim |
| 5 | Em ordem da data de emissão | `sortField` idCompetencia → dhEmissao → nroNota no .jrxml; Ordenação `'dhEmissao asc'` na execução. No PDF, a 1ª página começa em 01/10/2026 e a última termina em 04/12/2026 | sim |

## Totais

Execução em Porto Real, fato gerador 01/10/2026 a 31/10/2026 (uma competência, Out/2026), versão 2 (mesmo layout da 3, só a largura da coluna Prestador mudou):

| Medida | Valor no relatório | Conferência |
|---|---|---|
| Notas (total geral) | 33.314 | = normais 32.802 + substituídas 116 + canceladas 396 |
| Notas na competência | 33.314 | = total geral (uma só competência no período) |
| Valor do serviço (total geral) | 119.990.123,85 | = 109.294.739,43 + 1.865.628,08 + 8.829.756,34 |
| Páginas | 1.921 | — |

**Sem consulta independente:** o original é da Betha (sem `[AGENTE]`), então não pode ser executado para comparar. O e-Nota também não tem script `[AGENTE] Conferência`, e a fonte padrão não está no catálogo `Dados.*` da base. Como a cópia usa a mesma fonte e os mesmos parâmetros do original e só muda o layout, o risco está no layout: os totais fecham entre si, e as somas são as mesmas variáveis do original, sem o reset por prestador.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Data inicial/final do período do fato gerador | `'2026-10-01'` / `'2026-10-31'` |
| Ordenação (obrigatório) | `'dhEmissao asc'` |
| Data inicial/final do período de emissão | vazio (versão 2); `'2026-10-01'` / `'2026-10-02'` só no teste rápido da versão 3 |
| Demais | vazios |

## Execuções

- Relatório `[AGENTE] Listagem de notas fiscais por data de emissao (sem quebra por prestador)`: https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/122/relatorio/3193176
  - versão 2: Concluído (1 min 01 s), PREFEITURA MUNICIPAL DE PORTO REAL
  - versão 3: Concluído (5 s, emissão de 01 a 02/10), PREFEITURA MUNICIPAL DE PORTO REAL

## Observações para o técnico

- O parâmetro **Ordenação** é obrigatório e vem da fonte padrão. Use `'dhEmissao asc'` (com as aspas simples). Mesmo com outro valor, o .jrxml reordena por competência, data de emissão e número da nota.
- A fonte devolve `&amp;` em alguns nomes (ex.: "FERIAS &amp; CO."). Isso vem do dado; o original mostra igual.
- Um mês de Porto Real dá cerca de 1.900 páginas em PDF. Para planilha, use OPÇÕES → XLSX.
- O PDF não foi salvo no repositório.
