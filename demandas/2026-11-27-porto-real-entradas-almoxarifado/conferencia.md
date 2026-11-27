---
demanda: 2026-11-27-porto-real-entradas-almoxarifado
veredito: aprovado
conferido_em: '2026-11-27'
entidade_contexto: PREFEITURA MUNICIPAL DE PORTO REAL
---

# Conferência: Entradas do almoxarifado (teste)

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Data entrada | coluna `dataEntrada` (`entradaMaterial.dataEntrada`) | sim |
| 2 | Número NF | coluna `numeroNF` (`entradaMaterial.numeroComprovante`, "Número do comprovante/NF") | sim |
| 3 | Data NF | coluna `dataNF`, **em branco**: a fonte `entradaMaterial` não tem data do comprovante (conferido no Explorar fontes de dados) | parcial (decisão do técnico) |
| 4 | Fornecedor | coluna `fornecedor` (`fornecedor.pessoa.nome`) | sim |
| 5 | R$ Entrada | coluna `valorEntrada` (`entradaMaterial.valorEntrada`, "Valor do comprovante/NF") | sim |
| 6 | Ordenado por data de entrada e depois id | ordenação na fonte: grupo, data, id | sim |
| 7 | Totalizador de R$ entrada | total por grupo e total geral no relatório | sim |
| 8 | Parâmetro Entidade (opcional) | `p_entidade`, lista de entidades da Suíte | sim |
| 9 | Parâmetro Almoxarifado (opcional, só da entidade selecionada) | `p_almoxarifado`, filtro avançado por `entidade.id` | sim |
| 10 | Data início e data fim (obrigatórias) | `p_dataInicial`, `p_dataFinal` | sim |
| 11 | Agrupador por entidade e almoxarifado (mesmo grupo) | grupo "Entidade - Almoxarifado" | sim |

## Totais

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Número de registros (sem filtro de entidade) | 3311 | 3311 | 0 |
| Total R$ entrada (sem filtro de entidade) | 17.303.051,94 | 17.303.051,94 | 0 |
| Grupos | 8 | 8 | 0 |
| Registros, Prefeitura + 1 almoxarifado | 410 | 410 (grupo 2904/8102) | 0 |
| Total, Prefeitura + 1 almoxarifado | 958.212,76 | 958.212,76 | 0 |

Consulta independente: `[AGENTE] Conferência - almoxarifado` (script 9390402), versão 2. Rota: janela de datas maior que o período, sem filtro de situação no critério; ano e situação filtrados em Groovy; soma de `valorEntrada` por `entidade.id/almoxarifado.id`.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Contexto | PREFEITURA MUNICIPAL DE PORTO REAL |
| Data inicial / final | 01/01/2025 a 31/12/2025 |
| Entidade / Almoxarifado | vazios (1ª execução); Prefeitura + um almoxarifado da Prefeitura (2ª execução) |

## Execuções

- Fonte `[AGENTE] Fonte - Entradas do almoxarifado - Porto Real` (script 9390399), versão 1: Concluído (3,8 s). Versão 2 só corrige o filtro da lista de almoxarifados.
- Relatório `[AGENTE] Entradas do almoxarifado - Porto Real` (relatório 3192148): versão 2 Concluído (65 páginas), versão 3 Concluído (9 páginas, com filtros).

## Observações para o técnico

- **Data NF:** não existe na fonte de entradas. A coluna sai em branco, como combinado.
- **Situação:** só entram entradas `FINALIZADA` (decisão do agente, como nos exemplos do sistema). Em 2025 não houve entradas em outra situação nem estornadas.
- **R$ Entrada** é o valor do comprovante/NF (`valorEntrada`). Em 106 das 3311 entradas ele difere da soma dos itens (`valorTotalItens`).
- **Sem entidade escolhida**, o relatório traz todas as entidades do banco (Prefeitura, Câmara e fundos), e a lista de almoxarifados também.
- **Filtros** no cabeçalho saem em JSON para listas (mesmo comportamento visto em Porto Real/Patrimônio).
