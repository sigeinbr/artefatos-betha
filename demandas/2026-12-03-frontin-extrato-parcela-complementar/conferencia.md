---
demanda: 2026-12-03-frontin-extrato-parcela-complementar
veredito: aprovado
conferido_em: 2026-12-03
entidade_contexto: PREFEITURA MUNICIPAL DE ENGENHEIRO PAULO FRONTIN
---

# Conferência: extrato do contribuinte com parcela complementar

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Manter o extrato que o cliente já usa ("[PMEPF] Extrato do Contribuinte V.2") | cópia da fonte e do layout do [PMEPF]: mesmos 27 parâmetros, natureza "Extrato do Contribuinte" (emissão pela janela de extrato do Tributos), quebras e totais | sim |
| 2 | Mostrar que a parcela é complementar, como no Tributos, em coluna própria | coluna "Tipo" entre Situação e Dt. Pagto. Na fonte, campo `tipoParcela`: parcelamento → `parcelaGeradaPorDiferencaPagamento = SIM` vira "Complementar"; débito → `porDiferenca = SIM` vira "Complementar"; dívida → "Normal" | sim |

## Totais

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Parcelas do parcelamento 148921 | 103 linhas (páginas 1–2) | 103 (`parcelamentos.parcelas`) | 0 |
| Parcelas complementares do 148921 | marcadas "Complementar": as do print (15, 16, 18, 19, 20, 22 a 27, 29), mais 30, 38 a 56, 59 e 60, todas conferidas na imagem | 43 com `parcelaGeradaPorDiferencaPagamento = SIM` (40 abertas, 3 eliminadas) | não contei as 103 linhas uma a uma: o PDF não tem texto extraível. As parcelas 31 a 37 não foram vistas |
| Parcelas abertas normais | 2021/58 aparece como "Aberta / Normal" | ABERTO/NAO = 2 no contribuinte | sem divergência nas linhas vistas |
| Parcelamento 20320 | todas "Normal" (páginas 3–5) | 60 parcelas, nenhuma complementar | 0 |
| Valores das complementares do print | 48,22 (15–19), 74,00, 86,76 (23), 82,58 (26) | mesmos valores na consulta e no print do Tributos | 0 |

Consulta independente: `[AGENTE] Conferência - tributos` (script 9391555, versões 3 e 4), executada em PREFEITURA MUNICIPAL DE ENGENHEIRO PAULO FRONTIN: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9391555. A rota é direta: conta `parcelamentos.parcelas` do contribuinte por situação × `parcelaGeradaPorDiferencaPagamento`, sem passar pela fonte do extrato.

Os totais do extrato (lançado, pago, pendente) vêm do código do [PMEPF] sem alteração: a coluna nova não entra em nenhuma soma. Não comparei com uma execução do [PMEPF] original, porque o agente não executa artefatos sem `[AGENTE]`.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Contribuintes | o contribuinte do print, demais parâmetros em branco |
| Data base | em branco (hoje, 03/12/2026) |

## Execuções

- Fonte `[AGENTE] Fonte - Extrato do Contribuinte com parcela complementar`, script 9391685: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9391685
- Relatório `[AGENTE] Extrato do Contribuinte com parcela complementar` versão 4: https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/relatorio/3192663, Concluído em 4,9 s
- A versão 2 deu erro herdado do [PMEPF]: "Os parâmetros 'idReceitaDiversa' não foram definidos para fonte de dados tributos.v2.receitaDiversa.lancamentos.busca". A fonte foi corrigida (ver "Mudanças em relação ao [PMEPF]").
- Na versão 3, "Complementar" saía cortado e, depois do primeiro ajuste, a Dt. Pagto. também. A versão 4 acertou as larguras.

## Mudanças em relação ao [PMEPF]

1. Fonte: campo `tipoParcela` no esquema e nas três origens (débito, dívida, parcelamento).
2. Fonte: saiu o `Notificacao.nova(...).enviar()` da validação de contribuinte obrigatório. A mensagem continua no `suspender`, e a fonte passou a ser `so_leitura` no classificador.
3. Fonte (**correção de erro que já existia no [PMEPF]**): a busca da observação da receita diversa (débitos e dívidas) agora só roda quando há `idReceitaDiversa` e passa `parametros: [idReceitaDiversa: ...]`. Sem essa correção, o extrato falha para contribuintes com débito ou dívida, inclusive no modelo atual do cliente. Vale confirmar se o [PMEPF] em produção também falha.
4. Layout: coluna "Tipo" (50 px) entre Situação e Dt. Pagto. As colunas de valor passaram de 40 para 37 px, a Situação de 44 para 40 e o Local de 44 para 22. Todo o resto ficou igual.
