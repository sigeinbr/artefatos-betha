---
demanda: 2026-12-11-porto-real-guia-unificada-inscricao
veredito: aprovado
conferido_em: 2026-12-11
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Guia Unificada com inscrição imobiliária

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Copiar a "Guia Unificada [PMPR]" para a Custom | fonte = "Fonte Guia Unificada [PMPR]" de Porto Real (lida por VISUALIZAR, `fonte-original-pmpr.groovy`); relatório copiado do irmão "Guia Unificada [RJ]" da Custom (o .jrxml do cliente não sai sem rascunho na base dele) | sim |
| 2 | Inscrição imobiliária junto do código do imóvel | coluna Referente: `<código> - <inscricaoImobiliariaFormatada>` quando `item.referente.tipo = IMOVEIS` (cache por imóvel); demais tipos só o código | sim |
| 3 | Realocar as colunas para caber | tabela da composição: Referente 60 → 115 (alinhada à esquerda), outras colunas reduzidas; soma 555 (largura útil) | sim |
| 4 | Testar com a guia 78436666 | execução v3 em Porto Real, Concluído | sim |

Ajustes de layout para ficar igual ao PMPR: brasão da entidade (`$P{ENTIDADE_BRASAO}`, que o [RJ] declarava sem desenhar), cabeçalho deslocado à direita do brasão e Contribuinte/Endereço em Arial 9 (o endereço deixou de ser cortado).

## Totais

| Medida | Relatório `[AGENTE]` v3 | Referência independente | Diferença |
|---|---|---|---|
| Linhas da composição | 13 | 13 (PDF da "Guia Unificada [PMPR]" enviado pelo técnico, mesma guia) | 0 |
| Valor | 777,83 | 777,83 | 0 |
| Correção | 93,73 | 93,73 | 0 |
| Juros | 309,54 | 309,54 | 0 |
| Multa | 17,40 | 17,40 | 0 |
| Total / Valor a pagar | 1.198,50 | 1.198,50 | 0 |

A referência é a saída do relatório original do cliente para a mesma guia. A mudança só acrescenta texto à coluna Referente; os valores vêm dos mesmos campos de `guiaUnificada.composicao`.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Identificador da guia unificada | 78436666 |

## Execuções

- Fonte `[AGENTE] Fonte - Guia Unificada com inscrição imobiliária` (script 9393658) versão 2: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9393658 ("Script compilado com sucesso.")
- Relatório `[AGENTE] Guia Unificada com inscrição imobiliária` (relatório 3193306): https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/relatorio/3193306. v2 (só colunas) e v3 (colunas + brasão) Concluído em Porto Real (3,5 s e 3,8 s).

## Observações para o técnico

- No relatório do cliente, troque a fonte pela `fonte.groovy` desta pasta e aplique na tabela da composição as larguras do `relatorio.jrxml` (o .jrxml do PMPR não foi lido; se ele tiver algo além do [RJ] + brasão, confira antes de substituir inteiro).
- A inscrição sai como está no cadastro (`inscricaoImobiliariaFormatada`, ex.: `27.6.20.0647.000.0`). Nas instruções da ficha de compensação continua a "referência cadastral" antiga (14 primeiros caracteres + unidade), como no original.
- Em Porto Real já existe um "Guia Unificada com Inscrições Imobiliárias" (relatório 3175649), feito por outra pessoa; não foi aberto.
