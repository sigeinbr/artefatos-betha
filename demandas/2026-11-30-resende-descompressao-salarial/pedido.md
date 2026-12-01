---
cliente: Prefeitura de Resende
entidade: PREFEITURA MUNICIPAL DE RESENDE
sistema: folha
tipo: relatorio
recebido_em: 2026-11-30
tecnico: Eliel Ferreira
---

# Descompressão salarial: proventos por servidor (Excel)

**Ajuste 1 (2026-11-30, pedido do técnico):** "adicione nos parâmetros a competência inicial e final. Adicione também uma relação de eventos para detalhar trazendo os principais eventos de proventos da folha, os demais devem ser agrupados em uma única coluna chamada 'demais eventos'; esse parâmetro já deve vir com os principais eventos setados como padrão e, se emitir sem nenhum evento, deve gerar todos como hoje."

**Ajuste 2 (2026-11-30, pedido do técnico):** "A planilha tem a coluna de competência? Se não tiver, pode adicionar." Não tinha (o período era somado por servidor). Agora cada linha é servidor × competência.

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
| 10 | Competência inicial e final | filtro | `p_competenciaInicial`, `p_competenciaFinal` (Mês/Ano, obrigatórios); folhas MENSAL / INTEGRAL do período, somadas por servidor (ajuste 1) |
| 11 | Excel | formato | crosstab exportável em XLS/XLSX |
| 12 | Relação de eventos a detalhar | filtro | `p_eventos` (lista múltipla estática por código), com os principais proventos já marcados como padrão (ajuste 1) |
| 14 | Competência | coluna | COMPETÊNCIA (MM/AAAA): uma linha por servidor e competência, com cargo, nível e letra da folha daquela competência (ajuste 2) |
| 13 | Demais eventos | coluna | eventos fora da relação somados na coluna "DEMAIS EVENTOS"; relação vazia = uma coluna por evento, como na primeira versão (ajuste 1) |

## Decisões sobre ambiguidades

- Layout → um servidor por linha, um evento por coluna (resposta do técnico).
- Verbas → só proventos (VENCIMENTO); TOTAL = soma dos proventos.
- Folha → só a mensal integral da competência informada.
- Servidores → todos com folha mensal na competência.
- Eventos replicados (de outra folha, mostrados na mensal) ficam de fora, para o TOTAL bater com o bruto da folha mensal (decisão do agente).
- Nível e letra → na matrícula do exemplo, `nivelSalarial.descricao` = "NIVEL 5", `classeReferencia.classe` = "H", `classeReferencia.referencia` = "05". Nível = nível salarial, Letra = classe, e a referência entrou como coluna "Ref." para o técnico confirmar com o cliente (decisão do agente).
- Seleção avançada / filtro de vínculo → não entrou nesta versão; o Excel permite filtrar (decisão do agente, a confirmar).
- Salário base → é o evento 1, primeira coluna de evento (no exemplo, "1 Salário base").
- (Ajuste 1) Período → soma as folhas mensais integrais de todas as competências; matrícula, cargo, nível e letra vêm da folha mais recente do servidor no período, para não abrir duas linhas quando algo muda no meio (decisão do agente).
- (Ajuste 1) "Principais eventos" → ranking por valor dos eventos de vencimento de Resende (10/2026 e 01 a 10/2026). Padrão = 16 eventos: os de maior valor ligados à remuneração (1, 564, 488, 16, 575, 601, 24, 293, 288, 241, 730, 316, 349) e os do exemplo do cliente (18, 311, 312). Ficam na lista desmarcados os eventuais de valor alto (827 auxílio-doença, 350 terço de férias, 166/167 diárias, 38, 7...) e outros 10 (decisão do agente, a confirmar).
- (Ajuste 1) A lista é estática por **código** do evento: vale para Resende. Para outro cliente, as opções precisam ser revistas.
- (Ajuste 2) Com a coluna de competência, os valores deixam de ser somados no período: cada competência é uma linha, e os dados cadastrais são os da folha daquela competência. Ordenação: matrícula e, dentro dela, competência (decisão do agente).
