---
demanda: 2026-12-16-itaguai-afastamentos-pmi-observacao
veredito: aprovado
conferido_em: 2026-12-17
entidade_contexto: PREFEITURA MUNICIPAL DE ITAGUAI
---

# Conferência: coluna Observação em Relação de Afastamentos - PMI

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | coluna com a observação do afastamento | campo `observacao` + coluna "Observação" (x=600, largura 202) no detalhe, `isStretchWithOverflow` | sim |

## Totais

Não se aplica: a mudança é só de layout e a fonte não foi alterada. Conferido pela execução da v5 com Data Inicial 05/12/2100, Data Final 30/12/2100 e a matrícula de exemplo que o técnico passou: 1 linha, com a observação inteira impressa, em várias linhas dentro da coluna, sem cortar nem invadir as outras colunas. Cabeçalho e demais colunas continuam alinhados.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Data Inicial / Final | 05/12/2100 a 30/12/2100 |
| Matrícula(s) | 1 matrícula de exemplo (execução do técnico) |
| Gerar Demitidos? | Sim |
| Afastamentos que percorrem a competência? | Sim |

## Execuções

- Fonte `Dados` (script 9386438 da entidade Itaguaí): só leitura (`classificar.py` = `so_leitura`), não foi alterada pelo agente.
- Relatório `[AGENTE] Relação de Afastamentos - PMI` (id 3190652): versão 5 publicada, execução do exemplo Concluída.

## Observações para o técnico

- O relatório foi editado **direto na entidade de Itaguaí**, por decisão do técnico. A versão 5 já está publicada ali; "Permite acesso externo" continua em Não.
- Se o cliente tiver observações muito longas, a linha cresce na vertical (a coluna quebra o texto).
- Ficou uma execução de rascunho presa em "Preparando" no detalhe do relatório (visto por mais de 4 min). Se não sair sozinha, a lista de execuções pode ser limpa pela engrenagem dela.
- Lembrete: renomeie (tire o `[AGENTE]`) e flexibilize para o cliente. O agente não faz essa parte.
