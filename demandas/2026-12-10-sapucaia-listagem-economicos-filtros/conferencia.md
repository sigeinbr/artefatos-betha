---
demanda: 2026-12-10-sapucaia-listagem-economicos-filtros
veredito: aprovado
conferido_em: 2026-12-10
entidade_contexto: PREFEITURA MUNICIPAL SAPUCAIA
---

# Conferência: Listagem de econômicos com filtros de tipo de pessoa e NFS-e

## Requisitos × entrega

| # | Requisito (texto do pedido) | Onde é atendido | Atendido? |
|---|---|---|---|
| 1 | No relatório [Tributos] Listagem de econômicos | cópia `[AGENTE]` do relatório 95628 com a fonte `[AGENTE]` copiada da 66744; layout igual (o cabeçalho já imprime os parâmetros usados) | sim |
| 2 | Filtro Tipo de Pessoa (Física ou Jurídica) | parâmetro "Tipo de pessoa"; filtra `contribuinte.tipoPessoa` depois da busca (o campo não é filtrável no critério) | sim |
| 3 | Filtro Autorizado a emitir NFS-e (Sim ou Não) | parâmetro "Autorizado a emitir NFS-e"; entra no critério como `nfseAutorizado = 'SIM'/'NAO'` | sim |
| 4 | Mostrar a autorização de NFS-e no relatório | campo `nfseAutorizado` (Sim/Não/vazio) na fonte, lido pela marcação real (duas buscas `id` com o critério SIM e NAO); no PDF ao lado de "Porte da empresa", no CSV como última coluna | sim |

## Totais

Execuções no contexto de Sapucaia. Conferência pelo script `[AGENTE] Conferência - tributos` (9391555, só leitura), que busca `Dados.tributos.v2.economicos` direto:

| Execução (situação / tipo / NFS-e) | Relatório | Conferência |
|---|---|---|
| Em Atividade / — / — (sem os filtros novos) | 3.542 | 3.542 (INICIO 3.530 + REINICIO 11 + REGULAR 1) |
| Suspenso / Física / — | 75 | 75 |
| Em Atividade / Jurídica / Sim | 325 | 325 (critério `nfseAutorizado = 'SIM'`: Jurídica 325, Física 10) |
| Critério `nfseAutorizado = 'NAO'` (em atividade) | — | 0 |

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Situação do econômico | Em Atividade (padrão); Suspenso |
| Atividades Secundárias / Movimentos / Averbações | Não / Sim / Não (padrão) |
| Tipo de pessoa | vazio, Física, Jurídica |
| Autorizado a emitir NFS-e | vazio, Sim |

## Execuções

- Fonte `[AGENTE] Fonte - Listagem de econômicos`: https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/script/9393385
- Relatório `[AGENTE] Listagem de econômicos` (versão 3, com o campo de NFS-e): https://relatorios.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/58/relatorio/3193188
  - versão 3, Suspenso, Física: Concluído (15 s), 75 econômicos, NFS-e em branco (sem marcação)
  - versão 3, Em Atividade, Jurídica, Sim: Concluído (1 min 02 s), 325 econômicos, "Autorizado a emitir NFS-e: Sim" na primeira e na última página
  - versão 2 (só os filtros):
    - Em Atividade, Jurídica, Sim: Concluído (1 min 01 s), 83 páginas
    - Em Atividade, sem filtros novos: Concluído (11 min 30 s), 988 páginas
    - Suspenso, Física: Concluído (15 s), 25 páginas

## Observações para o técnico

- **NFS-e em Sapucaia:** só 335 econômicos em atividade estão marcados "Sim" (325 Jurídica, 10 Física) e nenhum está marcado "Não". O filtro "Não" volta vazio na base de hoje. O resto está sem marcação, como o econômico 14 do print, e fica de fora tanto de "Sim" quanto de "Não", conforme combinado. Se o cliente quiser que "Não" traga também os sem marcação, é outra regra: avise.
- Ao **ler** o campo `nfseAutorizado` de um econômico, a API devolve `SIM` mesmo sem marcação no cadastro. Só o critério da busca mostra a marcação real. Por isso o filtro usa o critério.
- Sem os filtros, o relatório de Sapucaia leva cerca de 11 minutos (988 páginas).
- Os PDFs não foram salvos no repositório.
