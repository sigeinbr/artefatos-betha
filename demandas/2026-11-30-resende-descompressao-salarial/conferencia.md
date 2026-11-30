---
demanda: 2026-11-30-resende-descompressao-salarial
veredito: aprovado
conferido_em: '2026-11-30'
entidade_contexto: PREFEITURA MUNICIPAL DE RESENDE
---

# Conferência: Descompressão salarial, proventos por servidor (Excel)

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Matrícula | coluna MATRÍCULA: `codigoMatricula.numero` (com "-contrato" quando o contrato não é 1) | sim |
| 2 | Nome | coluna NOME: `matricula.pessoa.nome` | sim |
| 3 | Data de admissão | coluna ADMISSÃO: `matricula.dataInicioContrato` (data de verdade no Excel) | sim |
| 4 | Cargo | coluna CARGO: `funcionario.cargo.descricao` ou `estagiario.cargo.descricao` | sim |
| 5 | Nível | coluna NÍVEL: `nivelSalarial.descricao` | sim (confirmar com o cliente, ver observações) |
| 6 | Letra | coluna LETRA: `classeReferencia.classe`; mais a coluna REF. (`classeReferencia.referencia`) | sim (confirmar com o cliente) |
| 7 | Salário base | coluna do evento 1, a primeira coluna de evento | sim |
| 8 | Todas as outras verbas recebidas | uma coluna por evento (crosstab), eventos `VENCIMENTO` não replicados da folha | sim |
| 9 | Total (como no exemplo) | coluna TOTAL por servidor e linha TOTAL GERAL | sim |
| 10 | Relatório em Excel | exportação XLSX (OPÇÕES → Opções de exportação → XLSX): uma planilha, cabeçalho em 1 linha, 1 linha por servidor | sim |
| 11 | Competência (decisão) | `p_competencia` (Mês/Ano, obrigatório); folha `MENSAL` / `INTEGRAL` | sim |

## Totais

Execução do relatório em XLSX, competência 10/2026, lida fora do repositório e apagada depois. Só contagens e totais aparecem aqui.

| Medida | Relatório (XLSX) | Consulta independente | Diferença |
|---|---|---|---|
| Servidores (linhas) | 6.174 | 6.174 folhas mensais integrais | 0 |
| Colunas de evento | 121 | 121 eventos distintos | 0 |
| Total geral de proventos | 38.629.228,01 | 38.629.228,01 (soma de `totalBruto` das folhas) | 0 |
| Soma da coluna TOTAL | 38.629.228,01 | — | 0 |

Consulta independente: versão de diagnóstico da própria fonte (`suspender`, versão 3 do script), que soma `remuneracoes.totalBruto` das 6.174 folhas, um caminho diferente da soma dos eventos. Os eventos de vencimento replicados somaram 0,00 nessa competência. Não foi criado o script `[AGENTE] Conferência - folha`: a comparação bruto × eventos rodou na mesma execução.

Composição: 6.060 matrículas de funcionário e 114 de estagiário; nenhum aposentado ou pensionista na folha mensal desta entidade.

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Entidade de contexto | PREFEITURA MUNICIPAL DE RESENDE |
| Competência | 10/2026 |
| Exportação | XLSX |

## Execuções

- Fonte `[AGENTE] Fonte - Descompressão salarial - proventos por servidor` (script 9390973), versão 5: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/33/script/9390973
- Relatório `[AGENTE] Descompressão salarial - proventos por servidor` (relatório 3192369), versão 2: https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/33/relatorio/3192369. Concluído em 1min08s.

## Observações para o técnico

- **Nível e letra:** na matrícula do exemplo do cliente, o cadastro tem nível salarial "NIVEL 5", classe "H" e referência "05". O exemplo mostrava nível "V" e letra "H". Usei Nível = nível salarial e Letra = classe, e acrescentei a coluna REF. Confirme com o cliente.
- **Total do exemplo × folha de 10/2026:** a mesma matrícula soma mais proventos em 10/2026 do que no exemplo. Provavelmente o exemplo é de outra competência ou o cliente escolheu só algumas verbas. Confirme se ele quer todas as verbas de vencimento (como está) ou uma lista fixa.
- Ficam de fora: descontos, informativos, eventos replicados de outra folha, férias, 13º, rescisão e complementares (decisões registradas no `pedido.md`).
- Para Excel, execute com **OPÇÕES → Opções de exportação → XLSX**. Em PDF a página fica muito larga (121 colunas): não é o formato indicado.
- As células sem valor saem como 0,00 no Excel.
