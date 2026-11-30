---
demanda: 2026-11-30-brejetuba-exportacao-bens-csv-importacao
veredito: aprovado
conferido_em: '2026-11-30'
entidade_contexto: PREFEITURA MUNICIPAL DE BREJETUBA
---

# Conferência: Exportação de bens no layout CSV de importação

## Requisitos × entrega

| # | Requisito (layout) | Onde é atendido (código) | Atendido? |
|---|---|---|---|
| 1 | Separador `;`, cabeçalho na 1ª linha, 24 colunas na ordem do modelo | `colunas.join(";")`; texto com `;` ou `"` vai entre aspas com `""` | sim (10.414 linhas, todas com 24 campos) |
| 2 | `identificacao` até 30, única | `numeroPlaca` (vazio → `numeroRegistro`), `take(30)` | sim (0 repetidas, 0 sem placa) |
| 3 | `descricao` | `descricao`, sem quebras de linha | sim |
| 4 | `data_aquisicao` DD/MM/AAAA, nem futura nem < 1900 | `dataAquisicao.formatar("dd/MM/yyyy")` | sim (0 fora da faixa) |
| 5 | `valor_aquisicao` `1234,56` | `bemValores.vlAquisicao` em centavos → `inteiro,cc` | sim (0 com valor zero) |
| 6 | `classificacao` | `grupoBem.descricao` | sim (36 grupos) |
| 7 | `categoria` | `grupoBem.tipoBem.classificacao` → BENS MOVEIS / BENS IMOVEIS / BENS INTANGIVEIS / RECURSOS NATURAIS | sim |
| 8 | `vida_util` (inteiro ≥ 0) | `grupoBem.vidaUtil`; se 0 e houver % anual, `100 / %` arredondado (decisão do técnico) | sim |
| 9 | `percentual_depreciacao_anual`, `percentual_residual` | `grupoBem.percentualDepreciacaoAnual`, `percentualValorResidual` | sim |
| 10 | `tipo_bem` | `especieBem.descricao` | sim |
| 11 | `estado_conservacao` | `estadoConservacao.descricao` | sim |
| 12 | `centro_custo` | organograma nível 2 do bem, `numero-descricao` (nível 1 se não houver nível 2) | sim (15 centros) |
| 13 | `unidade_fisica` | `entidade.nome` | sim |
| 14 | `localizacao_fisica` | `localizacaoFisica.descricao`; vazio → descrição do organograma do bem (decisão do técnico) | sim (0 vazias) |
| 15 | `responsavel`, `responsavel_cpf` | `responsavel.pessoa`; CPF só se tiver 11 dígitos, com máscara | sim |
| 16 | `tag` | sem equivalente no Betha: vazio | sim (opcional) |
| 17 | `observacoes` | `observacao` | sim |
| 18 | `fornecedor`, `fornecedor_cpf_cnpj` | `fornecedor.pessoa`; CPF (11) ou CNPJ (14) com máscara, senão vazio | sim |
| 19 | `comprovante_numero` (até 20), `comprovante_data` | `numeroComprovante`; o bem não tem data do comprovante: vazio | sim (opcional) |
| 20 | `empenho`, `processo` (até 50) | `numeroAnoEmpenho`, `numeroAnoProcesso` | sim |
| 21 | Só bens ativos | critério `situacaoBem not in ('BAIXADO','EM_EDICAO','AGUARDANDO_TOMBAMENTO')` | sim |
| 22 | Entidade | `p_entidade` (opcional; vazio = todas do contexto) | sim |

## Totais

| Medida | Script (resumo.txt + leitura do CSV) | Consulta independente | Diferença |
|---|---|---|---|
| Bens da Prefeitura exportados | 10.414 | 10.414 | 0 |
| Valor total de aquisição | 119.308.618,57 | 119.308.618,57 | 0 |
| Bens sem placa | 0 | 0 | 0 |

Consulta independente: `[AGENTE] Conferência - patrimonio` (script 9390361, versão 2). Rota usada: busca **todos** os bens do banco **sem critério** e conta/soma no código por entidade e situação, filtrando no próprio código.

Situações no banco de Brejetuba (contagem): Prefeitura EM_USO 10.414, BAIXADO 95; Fundo Municipal de Saúde EM_USO 2.838, BAIXADO 4, EM_EDICAO 129; Câmara EM_USO 456.

## Preenchimento das colunas (versão 2, Prefeitura)

| Coluna | Linhas preenchidas (de 10.414) |
|---|---|
| obrigatórias (identificacao … localizacao_fisica) | 10.414 |
| responsavel / responsavel_cpf | 10.414 |
| fornecedor | 10.412 |
| fornecedor_cpf_cnpj | 1 |
| comprovante_numero | 3.555 |
| empenho / processo | 1.534 / 1.451 |
| observacoes | 61 |
| tag / comprovante_data | 0 (sem equivalente) |

## Parâmetros testados

| Parâmetro | Valor |
|---|---|
| Contexto | PREFEITURA MUNICIPAL DE BREJETUBA |
| Entidade (`p_entidade`) | PREFEITURA MUNICIPAL DE BREJETUBA |

## Execuções

- Script `[AGENTE] Exportação de bens - layout CSV de importação` (script 9390789): https://scripts.plataforma.betha.cloud/#/entidades/ZGF0YWJhc2U6NyxlbnRpdHk6MTU=/sistemas/32/script/9390789
  - versão 1: Concluído em ~60 s; centro de custo saía no nível 1 (só 2 valores) e 6.986 bens sem localização física;
  - **versão 2** (vigente): Concluído; ajustes das decisões abaixo.
- Conferência `[AGENTE] Conferência - patrimonio` (script 9390361) versão 2: resultado por `suspender`, 3 s.
- O zip do resultado foi lido só em memória no navegador para contar; nada foi salvo em disco nem no repositório.

## Teste de importação (técnico, 2026-11-30)

O técnico importou o CSV gerado pela versão 2 na tela de importação de bens: **concluída com sucesso**, arquivo totalmente funcional no layout.

## Observações para o técnico

- **Decisões tomadas com o técnico:** só ativos; identificação = placa; classificação = grupo, categoria = móvel/imóvel, tipo = espécie; centro de custo = organograma nível 2; unidade física = entidade; localização vazia → descrição do organograma; vida útil 0 → 100 / % anual.
- **"03012-FUNDO DE DESENVOLVIMENTO MUNICIPAL" fica com 7.222 bens** (a maior parte com localização "SECRETARIA MUNICIPAL DE EDUCAÇÃO"). É como está no organograma de Brejetuba; vale confirmar com o cliente se esse centro de custo é o esperado.
- **CPF/CNPJ do fornecedor quase sempre vazio** (1 de 10.412): o cadastro de pessoa dos fornecedores não tem documento válido. O importador vai achar o fornecedor pelo nome.
- **`comprovante_data` sai vazia**: o cadastro do bem não guarda data do comprovante.
- O banco tem mais 2 entidades (Fundo Municipal de Saúde e Câmara). Para exportá-las, rode de novo escolhendo a Entidade, ou deixe vazio para um arquivo único com todas (a `unidade_fisica` separa as entidades; atenção: a placa pode repetir entre entidades, e o `resumo.txt` conta as repetidas).
- Arquivo gerado em UTF-8 (aceito pelo layout). No Excel, abra por "Dados > De texto/CSV" para ver os acentos.
- Junto do CSV sai `resumo.txt` com contagens, total e avisos (obrigatório vazio, identificação repetida, data fora da faixa, valor zero), sem dados pessoais.
