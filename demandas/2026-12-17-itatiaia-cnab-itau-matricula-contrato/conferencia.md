---
demanda: 2026-12-17-itatiaia-cnab-itau-matricula-contrato
veredito: pendente
conferido_em: 2026-12-17
entidade_contexto: INSTITUTO DE PREV. SERV. PUB. DE ITATIAIA
---

# Conferência: matrícula/contrato no arquivo Itaú CNAB 240 IPREVI

## Requisitos × entrega

| # | Requisito | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | matrícula e matrícula/contrato diferentes no "SEU NÚMERO" | `numeroContrato` (linhas 474-477 da v3) usado no `arquivo.escrever(... "$numeroContrato", 20)` | publicado, **falta testar** |

## O que foi verificado

- `classificar.py` do código novo: `so_leitura`.
- Studio: v3 publicada em Itatiaia, "Script compilado com sucesso."
- Não foi executado: o resultado é o arquivo bancário real. O técnico deve gerar com a competência 11/2026 e a matrícula 100594 (aposentada e pensionista) e conferir que saem `100594` e `100594/1` nos dois registros.

## Totais

Não se aplica: o valor e a quantidade de registros não mudam, só o texto do campo "SEU NÚMERO".
