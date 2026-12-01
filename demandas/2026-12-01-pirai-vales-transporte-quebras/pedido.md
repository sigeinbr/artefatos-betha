---
cliente: Prefeitura de Piraí
entidade: PREFEITURA MUNICIPAL DE PIRAI
sistema: rh
tipo: relatorio
recebido_em: 2026-12-01
tecnico: Eliel Ferreira
---

# Relação de Vales Transportes - PMP: quebra por empresa e por servidor

## Pedido do cliente (texto original)

> Preciso ajustar o relatório "Relação de Vales Transportes - PMP" da prefeitura municipal de Piraí no módulo RH, para adicionar uma quebra por empresa e por pessoa. Modelo de exemplo em foto.

A foto do modelo (impresso anotado à mão) mostra: cabeçalho de grupo "Local de Compra:: <código> <empresa>"; colunas Matrícula, Nome, Linha, Meio de Transporte, Dias Utilizados (ex.: 20/30), Qtde, Valor Unitário, Valor Total; uma linha por trajeto do servidor e, ao fim de cada servidor, "Valor Total Por Servidor::" com a soma de Qtde e Valor Total. A foto não foi guardada no repositório (tem nomes de servidores).

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Quebra por empresa (Local de Compra: código + nome) | grupo | provável `linhaTrajeto.rota.empresa`; confirmar o campo na fonte |
| 2 | Quebra por servidor (matrícula + nome) dentro da empresa | grupo | |
| 3 | Uma linha por trajeto: Linha, Meio de Transporte, Dias Utilizados (dias/30), Qtde, Valor Unitário, Valor Total | coluna | manter as colunas que o PMP já tem; conferir com o modelo |
| 4 | "Valor Total Por Servidor": soma de Qtde e Valor Total | total | rodapé do grupo servidor |
| 5 | Total por empresa | total | rodapé do grupo empresa (confirmado pelo técnico) |
| 6 | Manter os filtros e a ordenação atuais do PMP | filtro/ordenação | ordenação passa a valer dentro da empresa |

## Decisões sobre ambiguidades

- Alterar direto na base de Piraí? → Não (regras do agente). Cópia `[AGENTE] Relação de Vales Transportes - PMP (ajuste)` na Custom, testada no contexto de Piraí; o técnico aplica no modelo PMP.
- "Empresa" = cabeçalho "Local de Compra" da foto, com total por empresa ao fim de cada grupo → Sim, como na foto.
