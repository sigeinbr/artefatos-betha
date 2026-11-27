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
| 5 | R$ Entrada | coluna `valorEntrada`, preenchida com a soma dos itens (`entradaMaterial.valorTotalItens`), por decisão do técnico | sim |
| 6 | Ordenado por data de entrada e depois id | ordenação na fonte: grupo, data, id | sim |
| 7 | Totalizador de R$ entrada | total por grupo e total geral no relatório | sim |
| 8 | Parâmetro Entidade (opcional) | `p_entidade`, lista de entidades da Suíte | sim |
| 9 | Parâmetro Almoxarifado (opcional, só da entidade selecionada) | `p_almoxarifado`, filtro avançado por `entidade.id` | sim |
| 10 | Data início e data fim (obrigatórias) | `p_dataInicial`, `p_dataFinal` | sim |
| 11 | Agrupador por entidade e almoxarifado (mesmo grupo) | grupo "Entidade - Almoxarifado" | sim |
| 12 | Grupo repetido em todas as páginas | `isReprintHeaderOnEachPage="true"` no grupo | sim |

## Totais

| Medida | Relatório | Consulta independente | Diferença |
|---|---|---|---|
| Número de registros (sem filtro de entidade) | 3311 | 3311 | 0 |
| Total R$ entrada (sem filtro de entidade) | 17.301.529,94 | 17.301.529,94 | 0 |
| Grupos | 8 | 8 | 0 |
| Registros, Prefeitura + 1 almoxarifado | 410 | 410 (grupo 2904/8102) | 0 |
| Total, Prefeitura + 1 almoxarifado | 958.212,76 | 958.212,76 | 0 |

Consulta independente: `[AGENTE] Conferência - almoxarifado` (script 9390402), versão 3. Rota: janela de datas maior que o período, sem filtro de situação no critério; ano e situação filtrados em Groovy; soma de `valorTotalItens` por `entidade.id/almoxarifado.id`. A mesma execução soma o valor da NF (`valorEntrada`): 17.303.051,94, R$ 1.522,00 a mais que a soma dos itens.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Contexto | PREFEITURA MUNICIPAL DE PORTO REAL |
| Data inicial / final | 01/01/2025 a 31/12/2025 |
| Entidade / Almoxarifado | vazios (1ª execução); Prefeitura + um almoxarifado da Prefeitura (2ª execução) |

## Execuções

- Fonte `[AGENTE] Fonte - Entradas do almoxarifado` (script 9390399), versão 1: Concluído (3,8 s). Versão 2 só corrige o filtro da lista de almoxarifados. Versão 3 troca R$ Entrada para a soma dos itens.
- Relatório `[AGENTE] Entradas do almoxarifado` (relatório 3192148): versão 2 Concluído (65 páginas), versão 3 Concluído (9 páginas, com filtros). Com a fonte v3 (soma dos itens), sem filtros: Concluído (65 páginas), 3311 registros e 17.301.529,94. Versão 4 (cabeçalho do grupo repetido em cada página, `isReprintHeaderOnEachPage`): Concluído (67 páginas), mesmos 3311 registros e 17.301.529,94; conferido nas páginas 2 e 67, que abrem com "Entidade - Almoxarifado".
- 2026-11-27: títulos sem o município. Fonte na versão 4 (só a 1ª linha de comentário trocada) e relatório na versão 5 (só o título trocado).

## Observações para o técnico

- **Data NF:** não existe na fonte de entradas. A coluna sai em branco, como combinado.
- **Situação:** só entram entradas `FINALIZADA` (decisão do agente, como nos exemplos do sistema). Em 2025 não houve entradas em outra situação nem estornadas.
- **R$ Entrada** é a soma dos itens (`valorTotalItens`), por decisão do técnico. Em 106 das 3311 entradas ela difere do valor do comprovante/NF (`valorEntrada`); no total, a soma dos itens fica R$ 1.522,00 abaixo. O grupo Prefeitura + almoxarifado testado não muda (958.212,76).
- **Sem entidade escolhida**, o relatório traz todas as entidades do banco (Prefeitura, Câmara e fundos), e a lista de almoxarifados também.
- **Filtros** no cabeçalho saem em JSON para listas (mesmo comportamento visto em Porto Real/Patrimônio).
