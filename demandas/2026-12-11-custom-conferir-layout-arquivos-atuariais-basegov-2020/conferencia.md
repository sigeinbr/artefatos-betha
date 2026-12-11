# Conferência de layout — Arquivos atuariais Base Gov 2020 (ticket 69557)

Somente leitura: scripts lidos por Visualizar (Custom, Folha/sistema 33), sem rascunho e sem execução.
Referência: zip `leiaute03112020` (gov.br, página "Atuária - Leiautes", atualizada em 13/03/2023; é o único leiaute publicado ali) e planilha de 2025 do cliente (só cabeçalho; nenhuma linha de dados foi copiada).

## Resultado por arquivo (script `arquivos_atuariais_basegov_estrutura_2020`, 9211934)

| Arquivo do modelo | Colunas modelo | Colunas script | Veredito |
|---|---|---|---|
| 1.SERVIDORES | 41 | 41 | mesmos campos, **ordem diferente** da col. 32 à 40 |
| 2.APOSENTADOS | 34 | 50 | **não bate** (layout antigo, com nome, deficiência, remunerações 1994–2019 etc.) |
| 3.PENSIONISTAS | 35 | 60 | **não bate** (layout antigo) |
| 4.DEPENDENTES | 21 | 21 | **bate** na ordem e nos campos (só o texto do cabeçalho difere) |
| 5.SERV_FALEC_EXON | 41 | 41 dados / 40 cabeçalho | mesmos campos, ordem diferente nas col. 37–41; cabeçalho com defeitos |
| 6.APOS_FALEC | 33 | 39 | **não bate** (layout antigo) |
| 7.PENS_FALEC | 36 | 49 | **não bate** (layout antigo) |

## Servidores (1) — ordem das colunas 32 a 41

| Pos. | Modelo gov.br | Script |
|---|---|---|
| 32 | NU_TEMPO_RGPS | IN_ABONO_PERMANENCIA |
| 33 | NU_TEMPO_RPPS_MUN | DT_INICIO_ABONO |
| 34 | NU_TEMPO_RPPS_EST | IN_PREV_COMP |
| 35 | NU_TEMPO_RPPS_FED | TETO REMUNERATORIO |
| 36 | NU_DEPENDENTES | NU_TEMPO_RGPS |
| 37 | IN_ABONO_PERMANENCIA | NU_TEMPO_RPPS |
| 38 | DT_INICIO_ABONO | NU_TEMPO_RPPS_ESTADUAL |
| 39 | IN_PREV_COMP | NU_TEMPO_RPPS_FEDERAL |
| 40 | VL_TETO_ESPECIFICO | NU_DEPENDENTES |
| 41 | DT_PROV_APOSENT | DT_APOSENTADORIA |

Colunas 1 a 31 estão na mesma ordem. (Posição 29–31 = base de cálculo, remuneração, contribuição.)

## Servidores falecidos/exonerados (5)
- Do modelo: depois de FED vem NU_DEPENDENTES e então abono, dt abono, prev. comp., teto. O script grava abono, dt abono, prev. comp., teto e deixa NU_DEPENDENTES por último.
- Cabeçalho do script: falta ESTADO CIVIL e "DATA INICIO CARGO ATUAL. NOME CARGO ATUAL" está colado com ponto (vira uma coluna só). O corpo grava 41 campos; o cabeçalho tem 40.
- Matrícula: o cabeçalho diz MATRICULA, mas o corpo grava `v.id_servidor` (a linha da matrícula está comentada).
- `dt_situacao_servidor` é gravada sem `getDataFormatada`.

## Outros pontos
- Nomes do cabeçalho: o modelo usa NU_/CO_/ID_/DT_/VL_; o script usa texto livre nos arquivos 1, 4 e 5 (nos demais usa nomes técnicos do layout antigo).
- Tempos (RGPS/RPPS) saem por `getValorDecimal` (2 casas, vírgula). Conferir no dicionário se o tipo esperado é esse.
- Planilha do cliente (2025, 42 colunas, cabeçalho descritivo): as 6 primeiras colunas e as colunas até NOME CARGO seguem o modelo. Depois vem SRC, SRB, REMUNERAÇÃO, CONTRIBUIÇÃO (o modelo tem BASE_CALCULO, REMUNERAÇÃO, CONTRIBUIÇÃO) e termina numa coluna de idade em 31/12/2025 (o modelo termina em DT_PROV_APOSENT). A ordem dos tempos/dependentes/abono/previdência complementar/teto dela é a do **modelo**, não a do script. Ou seja, o arquivo do cliente não saiu deste script.

## Próximo passo sugerido
Corrigir a ordem do arquivo 1 e 5, e refazer 2, 3, 6 e 7 no layout do modelo, numa cópia `[AGENTE]` do script de estrutura (e conferir se o script de dados 9211933 tem os campos novos de aposentados/pensionistas).

## Como a comparação foi feita (esclarecimento)
- Comparado: **código** do script de estrutura (cabeçalho e ordem dos `arquivo.escrever`) x os 7 CSVs de modelo do zip gov.br (2020). A planilha de 2025 do cliente entrou só como referência (cabeçalho).
- **Não** foi comparada uma saída gerada pelo script (ele não foi executado). Pendente: gerar os arquivos no cliente e comparar o cabeçalho/ordem reais.

## Dicionário oficial (layout_dicionario_base-de-dados-2021_03112020.xlsx)
- A ordem do dicionário, aba SERVIDORES, é a mesma do modelo CSV: tempos RGPS/RPPS (mun/est/fed), dependentes, abono, data do abono, previdência complementar, teto, data provável de aposentadoria. Ou seja, o script segue **outra ordem**, não a do leiaute 2020/2021.
- Códigos que diferem do que o script grava hoje: `IN_ABONO_PERMANENCIA` e `IN_PREV_COMP` são 1 = Sim / 2 = Não (o script grava 0/1 e, em previdência complementar, vazio ou "NAO"); tempos de contribuição são "apenas números inteiros" (o script formata com 2 casas e vírgula).
- Decisão pendente: qual modelo o script quis implementar (versão anterior? posterior?). Só depois disso corrigir.

## Ajuste feito nas cópias [AGENTE] (2026-12-11)

| Artefato | Studio (Custom, Folha) | Identificador | Versão |
|---|---|---|---|
| [AGENTE] ARQUIVOS ATUARIAIS - BASE GOV - LEIAUTE 03.11.2020 | script 9393742 | (sem) | 2 |
| [AGENTE] arquivos_atuariais_basegov_estrutura_leiaute03112020 | componente 9393743 | `arquivos_atuariais_basegov_estrutura_leiaute03112020` | 2 |
| [AGENTE] arquivos_atuariais_basegov_dados_leiaute03112020 | componente 9393744 | `arquivos_atuariais_basegov_dados_leiaute03112020` | 2 |

- Os três publicaram com "Script compilado com sucesso." Originais (9211933, 9211934, 9211936) intactos, versões 16, 15 e 10.
- Principal → importa a estrutura nova; estrutura nova → importa os dados novos.
- Estrutura nova: 7 arquivos com 41/34/35/21/41/33/36 colunas, iguais aos CSV modelo (cabeçalho copiado do modelo). Código das funções novas: `estrutura-novas-funcoes.groovy`. Campos novos no componente de dados: `ajustes-dados.md`.
- **Não executado.** Falta rodar no contexto de um cliente e comparar o cabeçalho/ordem reais com o modelo; os códigos de baixa (12/13) e `g_tipo_instituidor`/`g_tipo_relacao` são inferências a validar com o técnico. Veredito: **pendente de execução**.
