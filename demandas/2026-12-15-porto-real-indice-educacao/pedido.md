---
cliente: Prefeitura de Porto Real
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: contabil
tipo: relatorio
recebido_em: '2026-12-15'
tecnico: Leonardo
---

# Índice de aplicação em educação (MDE), versão rápida do Anexo 08

## Pedido do cliente (texto original)

> Criar um relatório capaz de monitorar e calcular os índices gastos com educação de forma direta, que o cliente possa executar de forma mais rápida que o Anexo 08. O artefato calcula somente o índice com a educação. Colunas: valores de receita, empenhados, liquidados, pagos e o percentual do índice, seguindo as mesmas regras do Anexo 08. O relatório verifica, com base na data final, qual das 2 regras usar:
> 1º ao 5º bimestre: liquidada (empenho ainda não liquidado não entra).
> 6º bimestre: empenhada (liquidadas + restos a pagar não processados); os restos inscritos sem disponibilidade financeira são deduzidos.

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Receita | coluna | linha 3 do Anexo 08 (receita resultante de impostos) |
| 2 | Empenhado | coluna | linha 20, coluna d |
| 3 | Liquidado | coluna | linha 20, coluna e |
| 4 | Pago | coluna | linha 20, coluna f |
| 5 | Percentual do índice | coluna | linha 29, percentual aplicado |
| 6 | Data final define a regra | filtro obrigatório | meses 1 a 10: liquidada; 11 e 12: empenhada |
| 7 | Restos sem disponibilidade deduzidos no 6º bimestre | cálculo | linha 26 |
| 8 | Mesmas regras do Anexo 08 | cálculo | `componente_rreo_anexo8_2026_rj`, versão 9 |
| 9 | Mais rápido que o Anexo 08 | desempenho | comparar a duração das execuções |

## Decisões sobre ambiguidades

- Entidade de teste → PREFEITURA MUNICIPAL DE PORTO REAL (técnico).
- Data final em novembro → regra do 6º bimestre (decisão do agente, sem resposta do técnico; segue a tabela do pedido).
- Detalhe além da linha → memória do cálculo com as linhas 22 a 29 (decisão do agente, sem resposta do técnico).
- Entidade em branco → consolida todas as entidades da base, como o Anexo 08 consolidado.
- Superávit do FUNDEB do ano anterior (linha 19): dois parâmetros opcionais, iguais aos do Anexo 08.
