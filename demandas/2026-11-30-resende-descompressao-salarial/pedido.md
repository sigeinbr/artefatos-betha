---
cliente: Prefeitura de Resende
entidade: PREFEITURA MUNICIPAL DE RESENDE
sistema: folha
tipo: relatorio
recebido_em: 2026-11-30
tecnico: Eliel Ferreira
---

# Descompressão salarial: proventos por servidor (Excel)

## Pedido do cliente (texto original)

> Preciso fazer uns simulados de descompressão salarial na folha, logo preciso de um relatório em excel, contendo matrícula, nome, data de admissão, cargo, nível, letra, salário base e todas as outras verbas recebidas pelo servidor.

Exemplo enviado (sem dados pessoais): uma coluna por servidor com as linhas matr., nível, LETRA, e os eventos com código (1 Salário base, 16 ANUÊNIO, 18 TRIÊNIO, 288 FG, 311/312 INCORPORAÇÃO H.E.) e TOTAL.

## Requisitos

| # | Requisito | Tipo (coluna/filtro/grupo/total/ordenação) | Observação |
|---|---|---|---|
| 1 | Matrícula | coluna | número da matrícula |
| 2 | Nome | coluna | |
| 3 | Data de admissão | coluna | `dataInicioContrato` |
| 4 | Cargo | coluna | cargo efetivo (funcionário), do estagiário ou do aposentado |
| 5 | Nível | coluna | `nivelSalarial.descricao` (ex.: "NIVEL 5") |
| 6 | Letra | coluna | `classeReferencia.classe` (ex.: "H"); e coluna extra Ref. = `classeReferencia.referencia` |
| 7 | Salário base | coluna | evento 1 (primeira coluna de evento) |
| 8 | Demais verbas recebidas | coluna (uma por evento) | só eventos VENCIMENTO, não replicados |
| 9 | Total | total | soma dos proventos por servidor |
| 10 | Competência | filtro | parâmetro Mês/Ano; folha MENSAL / INTEGRAL |
| 11 | Excel | formato | crosstab exportável em XLS/XLSX |

## Decisões sobre ambiguidades

- Layout → um servidor por linha, um evento por coluna (resposta do técnico).
- Verbas → só proventos (VENCIMENTO); TOTAL = soma dos proventos.
- Folha → só a mensal integral da competência informada.
- Servidores → todos com folha mensal na competência.
- Eventos replicados (de outra folha, mostrados na mensal) ficam de fora, para o TOTAL bater com o bruto da folha mensal (decisão do agente).
- Nível e letra → na matrícula do exemplo, `nivelSalarial.descricao` = "NIVEL 5", `classeReferencia.classe` = "H", `classeReferencia.referencia` = "05". Nível = nível salarial, Letra = classe, e a referência entrou como coluna "Ref." para o técnico confirmar com o cliente (decisão do agente).
- Seleção avançada / filtro de vínculo → não entrou nesta versão; o Excel permite filtrar (decisão do agente, a confirmar).
- Salário base → é o evento 1, primeira coluna de evento (no exemplo, "1 Salário base").
