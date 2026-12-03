---
cliente: Prefeitura de Pinheiral
entidade: PREFEITURA MUNICIPAL DE PINHEIRAL
sistema: tributos
tipo: relatorio
recebido_em: 2026-12-02
tecnico: elieltf
---

# IPTU e taxas por imóvel, com alíquota

## Pedido do cliente (texto original)

> Preciso que o relatório ou a planilha exportada me traga essas informações [cabeçalho de planilha: inscricaoImobiliaria | IPTU_praticado | Aliquota], DESTACANDO O VALOR DO IPTU, TAXAS EM SEPARADO por imóvel.

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Inscrição imobiliária | coluna | formatada, como no cadastro |
| 2 | IPTU praticado = valor lançado da receita de IPTU no exercício | coluna | sem descontar desconto/benefício; soma das parcelas da forma de pagamento do lançamento |
| 3 | Alíquota usada no cálculo do IPTU do exercício | coluna | da memória de cálculo |
| 4 | Cada taxa lançada junto com o IPTU, em coluna própria | coluna (uma por receita) | ex.: taxa de lixo, expediente |
| 5 | Total lançado do imóvel (IPTU + taxas) | coluna | |
| 6 | Exercício | filtro (parâmetro) | padrão: ano corrente |
| 7 | Só imóveis com IPTU lançado no exercício, sem lançamentos cancelados | filtro | |
| 8 | Uma linha por imóvel, sem quebras, exportável em XLSX | layout | |
| 9 | Ordenação por inscrição imobiliária | ordenação | decisão do agente |

## Decisões sobre ambiguidades

- Cliente/entidade? → PM Pinheiral.
- Exercício? → parâmetro de ano, padrão o ano corrente.
- O que é "IPTU_praticado"? → valor lançado (sem desconto).
- De onde vem a alíquota? → da memória de cálculo do IPTU do ano.
- Como mostrar as taxas? → uma coluna por taxa, mais a coluna Total.
- Formato? → relatório com layout de planilha, executado em XLSX.
- Quais imóveis? → só os com IPTU lançado no ano, inclusive pagos ou parcelados; exclui cancelados.
- Receita CIP (Contribuição de Iluminação Pública), lançada junto com o IPTU? → coluna própria, incluída no total (decisão do agente, seguindo "uma coluna por taxa"; ver conferencia.md).
