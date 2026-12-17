---
cliente: IPrevi Itatiaia (Instituto de Previdência dos Servidores Públicos de Itatiaia)
entidade: INSTITUTO DE PREV. SERV. PUB. DE ITATIAIA
sistema: folha
tipo: script_leitura
recebido_em: 2026-11-30
tecnico: neemiasfer
---

# Matrículas com contrato saem iguais no arquivo do banco (Itaú CNAB 240)

Movidesk 71031 (Folha de Pagamento, Artefatos, Incidente/Erro).

## Pedido do cliente (resumo)

A cliente enviou o arquivo de crédito em banco e o banco só registrou um de dois pagamentos da mesma pessoa (matrícula e matrícula /1, aposentada e pensionista); o outro voltou para a conta. Pergunta se dá para diferenciar a matrícula para o arquivo não tratar como duplicidade. No arquivo ConsigFacil ela também corrige a matrícula na mão todo mês.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Matrícula e matrícula/contrato devem sair diferentes no campo "SEU NÚMERO" do detalhe (segmento A) | ajuste no script | antes só `codigoMatricula.numero`; o contrato estava comentado na linha 474 |
| 2 | ConsigFacil: matrícula com contrato | a confirmar | o exemplo da Custom tem o parâmetro `formatoMatricula` (`MATRICULA_BARRA_CONTRATO`); não foi lido o script IPREVI |

## Segunda rodada (2026-12-17)

O teste da v3 não resolveu: a cliente tem 2 matrículas de 810,50 cada, mesmo CPF, e o banco continua tratando como pagamento repetido. O técnico pediu para somar os valores das matrículas da mesma pessoa em um só crédito (1.621,00).

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 3 | Um crédito só por pessoa e conta, com o valor das matrículas somado | ajuste no script | chave = pessoa + agência + conta + dígito |

## Decisões sobre ambiguidades

- O técnico colou um modelo novo do Itaú (layout 080/040, TED no lugar de DOC) e depois explicou que o layout muda de cliente para cliente, por isso os scripts são replicados por entidade. Decisão: **manter o layout 050/031 do IPREVI** e mudar só o agrupamento. O modelo novo não foi aplicado.

- O script que a cliente executa (id 9303866, entidade de Itatiaia) tem código idêntico (sha256) ao exemplo `exemplos/folha/arquivo-de-credito-em-banco-itau-cnab-240-versao-080`.
- O `[AGENTE]` é compartilhado com o usuário da cliente: a v3 publicada já vale para ela.
- O técnico mandou **editar o mesmo script em Itatiaia**, que é o `[AGENTE] Arquivo de Crédito em Banco- Itaú - CNAB 240 IPREVI (ajuste)` (id 9303866), e não o "... IPREVI - backup", que é só a cópia de segurança.
- Contrato 0 ou nulo continua saindo só com a matrícula. Contrato diferente de 0 sai como `matricula/contrato` (cabe nas 20 posições do campo).
