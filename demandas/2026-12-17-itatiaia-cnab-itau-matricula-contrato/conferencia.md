---
demanda: 2026-12-17-itatiaia-cnab-itau-matricula-contrato
veredito: aprovado
conferido_em: 2026-12-17
entidade_contexto: INSTITUTO DE PREV. SERV. PUB. DE ITATIAIA
---

# Conferência: soma por pessoa e conta no arquivo Itaú CNAB 240 IPREVI

## Requisitos × entrega

| # | Requisito | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | matrículas da mesma pessoa e conta em um crédito só, valores somados | `matriculaId` e `proximaMatricula` passaram a ser a chave `pessoa|agência|conta|dígito`; o laço que somava os processamentos de uma matrícula agora soma também as matrículas da pessoa | sim (testado pelo técnico) |
| 2 | "SEU NÚMERO" sem símbolos | `numerosGrupoTexto` guarda só o número da primeira matrícula do grupo, sem contrato | sim (testado pelo técnico) |
| 3 | ConsigFacil com matrícula e contrato | parâmetro "Formato da Matrícula" já existente | sem mudança |

## O que foi verificado

- `classificar.py` do código final: `so_leitura`.
- Studio: v6 publicada em Itatiaia, "Script compilado com sucesso."
- As ordenações ganharam `pessoa.id` depois do nome, para duas pessoas de mesmo nome não se intercalarem.
- Testado pelo técnico em 2026-12-17 com a v6: "está ok" (registro único e "SEU NÚMERO" sem símbolos).
- Não executado pelo agente: o resultado é o arquivo bancário real. Esperado: matrícula 100594 e 100594/1 (810,50 + 810,50) em **um** registro de 1.621,00, com "SEU NÚMERO" = `100594`.
- Limite conhecido: o tipo de lote (conta corrente, poupança, TED) é decidido pelo valor de cada folha; somando acima de 5.000,00 o lote pode ser escolhido pela primeira folha.

## Terceira rodada: tipo da matrícula no arquivo (v7)

- Pedido: a cliente não consegue saber se o arquivo individual é de aposentada ou pensionista. O técnico aceitou pôr uma observação em campo livre do script.
- Mudança: o tipo da matrícula (`matricula.tipo`, ex.: APOSENTADO, PENSIONISTA) vai no campo "Finalidade do detalhe" do Segmento A (18 posições, texto livre, sem símbolos). Quando as duas saem no mesmo crédito, os dois tipos ficam separados por espaço e cortados em 18.
- `classificar.py`: `so_leitura`. Studio: v7 publicada, "Script compilado com sucesso". Layout, valores e "SEU NÚMERO" não mudaram.
- Falta o técnico gerar um arquivo e ver o texto no registro A. Não alterado: nome do arquivo `.rem`.

## Totais

O total do lote não muda: só a quantidade de registros diminui quando há pessoas com mais de uma matrícula na mesma conta.
