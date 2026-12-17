---
cliente: IPrevi Itatiaia (Instituto de Previdência dos Servidores Públicos de Itatiaia)
entidade: INSTITUTO DE PREV. SERV. PUB. DE ITATIAIA
sistema: folha
tipo: script_leitura
recebido_em: 2026-11-30
tecnico: neemiasfer
---

# Duas matrículas da mesma pessoa no arquivo do banco (Itaú CNAB 240) e no ConsigFacil

Movidesk 71031 (Folha de Pagamento, Artefatos, Incidente/Erro).

## Pedido do cliente (resumo)

O banco só registrou um de dois pagamentos da mesma pessoa (matrícula e matrícula /1, aposentada e pensionista), e o outro voltou para a conta. No ConsigFacil ela corrige a matrícula na mão todo mês porque as duas saem com o mesmo código. Pergunta se dá para diferenciar as matrículas.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Arquivo do banco: as matrículas da mesma pessoa e conta saem em um crédito só, com os valores somados | ajuste no script | chave = pessoa + agência + conta + dígito |
| 2 | "SEU NÚMERO" sem símbolos | ajuste no script | o banco não aceita `/` nem `+`; sai só o número da primeira matrícula do grupo |
| 3 | ConsigFacil: matrícula com contrato (100594 e 1005941) | sem mudança | o script já tem o parâmetro "Formato da Matrícula" (opção "Matrícula Contrato") |

## Decisões sobre ambiguidades

- O script que a cliente executa (id 9303866, entidade de Itatiaia) tinha código idêntico (sha256) ao exemplo `exemplos/folha/arquivo-de-credito-em-banco-itau-cnab-240-versao-080`.
- O `[AGENTE]` é compartilhado com o usuário da cliente. O técnico mandou **editar o mesmo script em Itatiaia** (id 9303866); o "... IPREVI - backup" é só a cópia de segurança (v2).
- Causa do pagamento que faltou, segundo o técnico: a seleção avançada usada na geração (só aposentados) deixava de fora a matrícula de pensionista. Com as matrículas agrupadas, o problema some.
- O técnico colou um modelo novo do Itaú (layout 080/040) e explicou que o layout muda de cliente para cliente. Decisão: **manter o layout 050/031 do IPREVI**.
- Tentativas descartadas: contrato em "SEU NÚMERO" (v3: `100594/1`) e várias matrículas juntas (v5: `100594+100594/1`). O banco não aceita símbolos.
