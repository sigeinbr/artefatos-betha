---
cliente: Prefeitura de Porto Real (teste)
entidade: PREFEITURA MUNICIPAL DE PORTO REAL
sistema: almoxarifado
tipo: relatorio
recebido_em: '2026-11-27'
tecnico: elieltf
---

# Relatório de entradas do almoxarifado (teste)

## Pedido do cliente (texto original)

> Relatório de teste no almoxarifado, contendo as colunas: Data entrada, Número NF, Data NF, Fornecedor, R$ Entrada. Ordenado por data de entrada e depois id. Totalizador de R$ de entrada. Parâmetros: Entidade, Almoxarifado (apenas da entidade selecionada), data início e data fim (período obrigatório, entidade e almoxarifado opcionais). Agrupador por entidade e almoxarifado (mesmo grupo).

## Requisitos

| # | Requisito | Tipo | Observação |
|---|---|---|---|
| 1 | Data entrada | coluna | `entradaMaterial.dataEntrada` |
| 2 | Número NF | coluna | `entradaMaterial.numeroComprovante` |
| 3 | Data NF | coluna | campo a localizar; nenhum exemplo usa |
| 4 | Fornecedor | coluna | `fornecedor.pessoa.nome` |
| 5 | R$ Entrada | coluna | `valorTotalItens` (soma dos itens), por decisão do técnico |
| 6 | Data início e data fim | filtro obrigatório | sobre `dataEntrada` |
| 7 | Entidade | filtro opcional | |
| 8 | Almoxarifado | filtro opcional | a lista mostra só os almoxarifados da entidade escolhida |
| 9 | Entidade + almoxarifado | grupo | um único grupo "Entidade - Almoxarifado" |
| 10 | Data de entrada, depois id | ordenação | |
| 11 | Soma de R$ Entrada | total | por grupo e geral |
| 12 | Grupo repetido em todas as páginas | layout | pedido do técnico depois da entrega; `isReprintHeaderOnEachPage` |

## Decisões sobre ambiguidades

- Entidade e período de teste → PREFEITURA MUNICIPAL DE PORTO REAL, 2025.
- Se não existir campo de data da NF → coluna em branco e limitação registrada.
- Situação da entrada → só entradas FINALIZADA, como nos exemplos do sistema (decisão do agente).
- R$ Entrada → **soma dos itens** (`valorTotalItens`), e não o valor do comprovante/NF (`valorEntrada`). Pedido do técnico depois da primeira entrega (2026-11-27).
