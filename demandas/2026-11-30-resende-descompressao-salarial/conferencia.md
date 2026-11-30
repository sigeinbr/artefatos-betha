---
demanda: 2026-11-30-resende-descompressao-salarial
veredito: aprovado
conferido_em: '2026-11-30'
entidade_contexto: PREFEITURA MUNICIPAL DE RESENDE
---

# Conferência: Descompressão salarial, proventos por servidor (Excel), com o ajuste 1

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido (coluna/filtro/grupo) | Atendido? |
|---|---|---|---|
| 1 | Matrícula | coluna MATRÍCULA: `codigoMatricula.numero` (com "-contrato" quando o contrato não é 1) | sim |
| 2 | Nome | coluna NOME: `matricula.pessoa.nome` | sim |
| 3 | Data de admissão | coluna ADMISSÃO: `matricula.dataInicioContrato` | sim |
| 4 | Cargo | coluna CARGO: `funcionario.cargo` ou `estagiario.cargo` (folha mais recente do período) | sim |
| 5 | Nível | coluna NÍVEL: `nivelSalarial.descricao` | sim (confirmar com o cliente) |
| 6 | Letra | coluna LETRA: `classeReferencia.classe`; coluna REF.: `classeReferencia.referencia` | sim (confirmar com o cliente) |
| 7 | Salário base | coluna do evento 1 | sim |
| 8 | Demais verbas | uma coluna por evento de vencimento não replicado | sim |
| 9 | Total | coluna TOTAL e linha TOTAL GERAL | sim |
| 10 | Excel | exportação XLSX | sim |
| 11 | Competência inicial e final (ajuste 1) | `p_competenciaInicial`, `p_competenciaFinal`, obrigatórios; inicial > final dá mensagem | sim |
| 12 | Relação de eventos com os principais já marcados (ajuste 1) | `p_eventos`, lista múltipla estática com 32 eventos, 16 marcados como padrão | sim |
| 13 | Demais eventos numa coluna (ajuste 1) | coluna DEMAIS EVENTOS, antes do TOTAL | sim |
| 14 | Sem eventos = todos, como hoje (ajuste 1) | relação vazia → uma coluna por evento | sim |

## Totais

As planilhas XLSX foram lidas fora do repositório e apagadas depois. Só contagens e totais aparecem aqui.

| Execução | Medida | Relatório (XLSX) | Consulta independente | Diferença |
|---|---|---|---|---|
| 10/2026, 16 eventos padrão | Servidores | 6.174 | 6.174 folhas | 0 |
| | Colunas | 16 eventos + DEMAIS EVENTOS + TOTAL | — | — |
| | Total geral | 38.629.228,01 | 38.629.228,01 (soma de `totalBruto`) | 0 |
| 09 a 10/2026, sem eventos | Servidores | 6.206 (nenhuma matrícula repetida) | 6.206 matrículas em 12.347 folhas | 0 |
| | Colunas de evento | 129 | — | — |
| | Total geral | 77.334.168,09 | 77.334.168,09 (09: 38.704.940,08; 10: 38.629.228,01) | 0 |

Consulta independente: `[AGENTE] Conferência - folha` (script 9390990). Ela soma `remuneracoes.totalBruto` das folhas mensais integrais do período e conta as matrículas distintas, sem passar pelos eventos. O código está em `conferencia.groovy`.

Tempo: 1 competência ≈ 30 s na fonte e 37 s no relatório; 2 competências: 1min41s; 10 competências (01 a 10/2026), só a fonte: cerca de 7 min e meio. O tempo vem quase todo de `buscaEventosDeFolhas`, que aceita no máximo 100 folhas por chamada.

## Parâmetros testados

| Parâmetro | Execução 1 | Execução 2 |
|---|---|---|
| Entidade de contexto | PREFEITURA MUNICIPAL DE RESENDE | idem |
| Competência inicial / final | 10/2026 / 10/2026 | 09/2026 / 10/2026 |
| Eventos detalhados | os 16 padrões | nenhum |
| Exportação | XLSX | XLSX |

## Execuções

- Fonte `[AGENTE] Fonte - Descompressão salarial - proventos por servidor` (script 9390973), última versão publicada sem diagnóstico: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/33/script/9390973
- Relatório `[AGENTE] Descompressão salarial - proventos por servidor` (relatório 3192369), versão 3: https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/33/relatorio/3192369. As duas execuções terminaram Concluído.
- Conferência `[AGENTE] Conferência - folha` (script 9390990): https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/33/script/9390990

## Observações para o técnico

- **Eventos padrão:** 1 horas normais, 564 atendimento hospitalar, 488 horas cargo comissionado, 16 anuênio, 18 triênio, 575 jornada dupla, 601 programa de incentivo à qualidade, 24 horas extras 100%, 293 gratificação de ensino, 288 função gratificada, 241 adicional de qualificação, 730 pós-graduação 30%, 316 insalubridade, 349 tempo extra, 311 e 312 incorporação de horas extras. Os outros 16 da lista ficam desmarcados: entre eles auxílio-doença, terço de férias, diárias e estouro do mês, que têm valor alto mas são eventuais. Confirme a escolha com o cliente.
- A lista é estática e usa os **códigos de Resende**. Um evento que não está na lista só aparece separado quando o técnico deixa a relação vazia.
- No período, matrícula, cargo, nível e letra são os da folha mais recente do servidor; os valores são a soma das competências.
- Períodos longos demoram: um ano inteiro deve levar perto de 10 minutos.
- Nível e letra, e o total diferente do exemplo, continuam a confirmar (ver a primeira conferência no histórico do branch).
