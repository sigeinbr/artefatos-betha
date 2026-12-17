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

## Segunda rodada: soma por pessoa e conta (v5)

- `matriculaId` e `proximaMatricula` passaram a ser a chave `pessoa|agência|conta|dígito`. O laço que já somava os processamentos de uma matrícula agora soma também as matrículas da mesma pessoa e conta, e escreve um Segmento A só.
- As ordenações ganharam `pessoa.id` depois do nome, para duas pessoas de mesmo nome não se intercalarem.
- "SEU NÚMERO" (v6): leva só o número da primeira matrícula do grupo, sem contrato, sem `/` e sem `+`, porque o banco não aceita símbolos nesse campo. A v3 e a v5 chegaram a gravar `100594/1` e `100594+100594/1`; isso foi corrigido na v6.
- Studio: v6 publicada (a v5 foi a soma por pessoa), "Script compilado com sucesso". `classificar.py`: `so_leitura`. Não executado pelo agente.
- Esperado no teste: matrícula 100594 e 100594/1, 810,50 + 810,50, saem em **um** registro de 1.621,00.
- Limite conhecido: o tipo de lote (conta corrente, poupança, TED) é decidido pelo valor de cada folha. Se as matrículas somadas cruzarem os 5.000,00, o lote pode ser escolhido pela primeira folha.

## Totais

Não se aplica: o valor e a quantidade de registros não mudam, só o texto do campo "SEU NÚMERO".
