# Fontes de dados: Compras (curado)

- A lista completa de temas e campos usados pelos exemplos está em `fontes-observadas.md`, gerado por `python ferramentas/catalogo_fontes.py compras`. Gere de novo depois de cada `extrair-base`.
- Este arquivo guarda o que foi **explicado a partir dos exemplos**. Nada aqui foi testado ainda numa demanda: quando uma demanda confirmar um campo, a skill `registrar-aprendizado` marca "confirmado" e cita a demanda.
- Sistema 56 no Studio (`/sistemas/56/`).
- O `fontes-observadas.md` junta os campos de um tema com os dos seus sub-recursos (`processosAdministrativos` mistura processo, itens, participantes, propostas...). As tabelas abaixo separam por sub-recurso.

## Temas mais usados (quantas vezes aparecem nos 179 exemplos: 112 relatórios, 67 scripts)

"Usos" = ocorrências de `Dados.<sistema>.v1.<tema>` no código; "Exemplos" = em quantos aparece.

| Tema | Usos | Exemplos | Para que serve |
|---|---|---|---|
| `Dados.compras.v1.processosAdministrativos` (com sub-recursos) | 412 | 115 | o processo (licitação, dispensa, adesão) e tudo que pende dele |
| `.processosAdministrativos.participantes` (com `.itens` e `.classificacoes`) | 176 | 69 | fornecedores do processo, propostas por item e classificação (quem venceu) |
| `.processosAdministrativos.itens` | 63 | 45 | itens do processo: quantidade, valor estimado, status (deserto, fracassado...) |
| `.processosAdministrativos.sessoesJulgamento` (`.atas`, `.membros`, `.participantes`, `.andamentos`) | 49 | 16 | sessões de julgamento: texto da ata, comissão, presentes |
| `.processosAdministrativos.atosFinais` | 23 | 21 | homologação, adjudicação, ratificação (com data e hora) |
| `.processosAdministrativos.despesas` | 14 | 13 | dotações (despesas) do processo e valor estimado |
| `Dados.compras.v1.pessoas` (`.responsaveis`, `.fornecedores`, `.enderecos`...) | 60 | 35 | responsáveis (prefeito, comissão) e cadastro de fornecedores |
| `Dados.compras.v1.solicitacoes` (`.itens`, `.despesas`, `.cotacoes`) | 52 | 24 | solicitação de compra (nota de solicitação) e seus itens |
| `Dados.compras.v1.atasregistropreco` (`.atasregistroprecoitem`) | 33 | 23 | ata de registro de preço e seus itens (base de saldo da ata) |
| `Dados.compras.v1.entidades` | 27 | 27 | cabeçalho (nome, CNPJ, endereço, município) |
| `Dados.compras.v1.cotacoes` (`.itens`, `.participantes.itens`, `.lotes.itens`) | 25 | 13 | coleta de preços: valores cotados, média, mediana, melhor preço |
| `Dados.compras.v1.materiais`, `classes`, `grupos` | 14 / 4 / 3 | 12 / 4 / 3 | catálogo de materiais e serviços (quase só em scripts) |
| `Dados.compras.v1.gruposAssinantes` | 8 | 7 | assinantes (lista do Compras) |
| `Dados.compras.v1.documentoFormalizacaoDemanda` (DFD) | 9 | 7 | DFD e seus itens (PCA) |
| `Dados.compras.v1.processosAdministrativoGlobal` (`.participantes.itens`) | 6 | 6 | vencedor quando o julgamento é GLOBAL |
| `Dados.compras.v1.historicoLancesPregao` | 10 | 4 | rodadas e lances do pregão |
| `Dados.compras.v1.organogramas` | 3 | 2 | organogramas (também usados pelo Almoxarifado) |
| `Dados.dinamico.v2` | 112 | 112 | a fonte dinâmica: todo relatório usa `Dados.dinamico.v2.novo(esquema)` |

Outros sistemas usados nas fontes do Compras:
- `Dados.contratos.v1.gruposAssinantes` (13 exemplos): é a fonte de assinantes **mais usada** pelos relatórios do Compras, mais que a do próprio Compras.
- `Dados.contratos.v1.contratacoes` (`.itens`, `.aditivos.itens`), `solicitacoesFornecimento` (`.itens`, `.recebimentos.itens`), `pessoas.enderecos`, `fornecedor.cnaes`: saldo da ata e do processo, endereço do fornecedor, CRC.
- `Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa`, `movimentacaoContabilEmpenho`, `registrosExtratoDespesas`, `encerramentoPeriodo`, `loa`, `assinatura`: saldo da dotação na relação/edital dos processos, nota de bloqueio e QDD.
- `Dados.frotas.v1.entidades` (3 relatórios: `relacao-de-materiais-pereciveis`, `relatorio-de-desagio-do-processo`, `relatorio-de-fornecedores`): cabeçalho da entidade pela fonte do Frotas. Prefira `Dados.compras.v1.entidades`.
- `Dados.almoxarifado.v1.movimentoAlmoxarifado`, `entradaMaterial(Item)`: só nos scripts de ativar itens do catálogo.

## Dados.compras.v1.processosAdministrativos

| Campo | Significado | Visto em |
|---|---|---|
| `id` | id do processo; é o `valor` do parâmetro de lista de processo (`p_processoAno`, `pProcesso`) | ata-de-recebimento-e-abertura-de-documentacao-rj, controle-de-saldos-do-registro-de-preco |
| `numeroProcesso`, `parametroExercicio(exercicio)` | número e ano do processo; o filtro "processo/ano" usa os dois | listagem-de-itens-vencedores-do-processo-administrativo |
| `dataProcesso` | data do processo (só data); filtro de período sem aspas | relacao-de-processos-administrativos-por-modalidade, demonstrativo-de-economicidade |
| `objeto`, `observacao`, `justificativa`, `valorTotalItens`, `vigencia`, `controleSaldo` | dados gerais | autorizacao-de-abertura-de-processo, controle-de-saldos-do-registro-de-preco, importacao-de-dados-de-dfd-layout-plano-de-compras-rj |
| `numeroProtocolo`, `anoProtocolo` | protocolo | agenda-de-licitacoes |
| `situacao` | situação do processo (ex.: `'SUSPENSO'`) | agenda-de-licitacoes-pmr |
| `formaContratacao(numeroSequencial, anoSequencial)` | número/ano da licitação na modalidade (diferente do número do processo) | relacao-de-vencedores, demonstrativo-de-economicidade |
| `formaContratacao(modalidade(descricao, sigla, modalidadeLegal))` | modalidade; filtro por `descricao` ou `sigla` | relacao-dos-processos-administrativos, agenda-de-licitacoes |
| `formaContratacao(tipoContratacao)` | `LICITACAO`, `CONTRATACAO_DIRETA`, `ADESAO_REGISTRO_PRECO`, `CHAMADA_PUBLICA_CREDENCIAMENTO` | relacao-de-vencedores |
| `formaContratacao(dataAberturaEnvelope)` | data **e hora** da abertura; vazio vem com ano 1800 | agenda-de-licitacoes, relacao-de-vencedores |
| `formaContratacao(fundamentacaoLegal(lei, artigo, inciso, ano))`, `formaContratacao(registroPreco)` | fundamento legal; se é registro de preço | autorizacao-de-abertura-de-processo, bbmnet-importacao |
| `formaJulgamento(tipoJulgamento)` | `ITEM`, `LOTE` ou `GLOBAL`: **decide onde está o vencedor** | listagem-de-itens-vencedores-do-processo-administrativo, demonstrativo-de-economicidade |
| `formaJulgamento(formaEspecial)` | `MAIOR_DESCONTO_ITEM`, `MAIOR_DESCONTO_TABELA`, `MENOR_TAXA_ADMINISTRATIVA`, `MENOR_ADICIONAL_TABELA`: a proposta é percentual, não valor | listagem-de-itens-vencedores-do-processo-administrativo |
| `formaJulgamento(descricao, tipoLicitacao)` | descrição do julgamento | processos-homologados-por-periodo-rj |
| `prazoEntrega(descricao, numDiasMeses)`, `localEntrega(descricao)`, `formaPagamento(descricao)` | condições | autorizacao-de-abertura-de-processo |
| `entidade(id, nome, cnpj, endereco, numero, bairro, cep, telefone, email, site, nomeMunicipio, nomeEstado)` | entidade do processo (serve de cabeçalho) | relacao-de-processos-administrativos-por-modalidade |

## Dados.compras.v1.processosAdministrativos.itens

| Campo | Significado | Visto em |
|---|---|---|
| `numero`, `quantidade`, `total`, `percentual` | número do item, quantidade e **valor total estimado** do item | relacao-dos-itens-dos-processos-rj, controle-de-itens-licitados |
| `status` | `DESERTO`, `CANCELADO`, `FRACASSADO` (filtro `status in (...)`) | relacao-dos-itens-dos-processos-rj, relacao-de-itens-desertos-fracassados-e-cancelados-do-processo-administrativo |
| `material(id, codigoMaterial, descricao, unidadeMedida(simbolo))`, `materialEspecificacao(codigoEspecificacao, descricao)` | material e especificação | listagem-de-itens-vencedores-do-processo-administrativo |
| `configuracao(processoAdministrativo(id, numeroProcesso, dataProcesso, parametroExercicio(exercicio)))` | processo do item; filtro `configuracao.processoAdministrativo.id` | relacao-dos-itens-dos-processos-rj, atos-juridicos-3-1-4-importacao-itens-lotes |
| `configuracao(quantidade, valorUnitario, valorTotal)` | quantidade e valores estimados configurados | listagem-de-itens-vencedores-do-processo-administrativo |
| `entidade(id, nome)` | entidade | controle-de-itens-licitados |

Lotes: `Dados.compras.v1.processosAdministrativos.lotes.itens` com `id(processoAdministrativoLote(id, numeroLote, descricao), processoAdministrativoItem(id, numero, quantidade, total))`. A partir do item da proposta, o lote vem em `item.loteItem.id.processoAdministrativoLote(numeroLote, descricao, precoMaximo)`. Visto em: demonstrativo-de-economicidade, controle-de-itens-licitados, listagem-de-itens-vencedores-do-processo-administrativo.

## Dados.compras.v1.processosAdministrativos.participantes

| Campo | Significado | Visto em |
|---|---|---|
| `fornecedor(id, pessoa(id, nome, cpfCnpj), situacao)` | fornecedor participante | atos-juridicos-3-1-5-participantes |
| `nomeRepresentante`, `cpfRepresentante` | representante | atos-juridicos-3-1-5-participantes |
| `tipoParticipacaoType` | `INDIVIDUAL` ou `CONSORCIO`; `consorcio.nomeConsorcio` | atos-juridicos-3-1-5-participantes, itens-desertos-rj |
| `situacaoDocumentacaoType` | `'H'` habilitado, `'I'` inabilitado; motivo em `observacao` | atos-juridicos-3-1-5-participantes |
| `processoAdministrativo(id, ...)`, `entidade(id)` | filtro `processoAdministrativo.id = X` | ata-de-recebimento-e-abertura-de-documentacao-rj |

## Dados.compras.v1.processosAdministrativos.participantes.classificacoes

A classificação de cada participante (por item ou por lote). É aqui que se acha **quem venceu**.

| Campo | Significado | Visto em |
|---|---|---|
| `situacao` | `VENCEU`, `CREDENCIADO`, `PERDEU`, `DESCLASSIFICADO`, `NAO_COTOU`, `CLASSIFICADO_LANCE`... Vencedor = `situacao in ('VENCEU','CREDENCIADO')` | listagem-de-itens-vencedores-do-processo-administrativo, relacao-de-vencedores |
| `classificacao` | colocação | relatorio-de-proposta-comercial-definitiva |
| `participante(id, fornecedor(id, pessoa(id, nome, cpfCnpj)))` | fornecedor | relacao-de-vencedores |
| `itemPropostaParticipante(item(numero, total, material(...), materialEspecificacao(...), configuracao(...)), quantidade, valorUnitarioPercentual, valorTotal, marca)` | a proposta do item (julgamento por ITEM) | listagem-de-itens-vencedores-do-processo-administrativo |
| `lote(id, numeroLote, descricao)` | lote (julgamento por LOTE) | listagem-de-itens-vencedores-do-processo-administrativo |
| `percentualPropostoDecimal` | percentual proposto (julgamentos de desconto/taxa) | listagem-de-itens-vencedores-do-processo-administrativo |
| `processoAdministrativo(...)` | processo; aceita `processoAdministrativo.numeroProcesso` e `processoAdministrativo.parametroExercicio.exercicio` no critério | listagem-de-itens-vencedores-do-processo-administrativo |

`relacao-de-vencedores` usa o sub-recurso `.participantes.classificacoes.itens` com o mesmo critério (`situacao = 'VENCEU'`).

## Dados.compras.v1.processosAdministrativos.participantes.itens

A proposta de cada participante, item a item.

| Campo | Significado | Visto em |
|---|---|---|
| `quantidade`, `valorUnitarioPercentual`, `valorTotal`, `marca` | proposta; `valorUnitarioPercentual` é o valor unitário **ou** o percentual, conforme `formaEspecial` | saldo-de-contratacoes-por-processo-administrativo, controle-de-itens-licitados |
| `item(id, numero, total, status, material(...), materialEspecificacao(...), configuracao(valorTotal), loteItem(...))` | item do processo; `item.total` = valor estimado | demonstrativo-de-economicidade |
| `participante(id, fornecedor(id, pessoa(...)))` | fornecedor; filtro `participante.fornecedor.id` ou `participante.id` | listagem-de-itens-vencedores-do-processo-administrativo |
| `participanteClassificacao(situacao, classificacao)` | classificação da proposta; filtro `participanteClassificacao.situacao in ('VENCEU','CREDENCIADO')` | saldo-de-contratacoes-por-processo-administrativo, demonstrativo-de-economicidade |
| `processoAdministrativo(id, numeroProcesso, formaJulgamento(tipoJulgamento), ...)` | processo | controle-de-itens-licitados |

Julgamento GLOBAL: o vencedor está em `Dados.compras.v1.processosAdministrativoGlobal.participantes.itens` (`situacao`, `participante(id, fornecedor(pessoa(nome, cpfCnpj)))`, `valorTotal`); os valores por item saem de `participantes.itens` com `participante.id`. Visto em: demonstrativo-de-economicidade, controle-de-itens-licitados, relacao-de-processos-administrativos-por-modalidade.

## Dados.compras.v1.processosAdministrativos.atosFinais

| Campo | Significado | Visto em |
|---|---|---|
| `tipoAto` | `HOMOLOGACAO_E_ADJUDICACAO`, `HOMOLOGACAO_RATIFICACAO` (também `SUSPENSAO`, `REINICIO`) | processos-homologados-por-periodo-rj, relacao-das-compras-efetuadas-no-mes |
| `dhAto` | data **e hora** do ato; ano 1800 = vazio | processos-homologados-por-periodo-rj, relacao-dos-itens-dos-processos-rj |
| `processoAdministrativo(id, numeroProcesso, dataProcesso, valorTotalItens, objeto, formaContratacao(...), formaJulgamento(...))`, `entidade(...)` | o processo homologado | processos-homologados-por-periodo-rj |

Os relatórios "processos homologados no período" partem daqui, não de `processosAdministrativos`.

**Confirmado na demanda 2026-11-27-itatiaia-economicidade-licitacoes** (execuções Concluído, totais conferidos):
- O critério `(tipoAto = 'HOMOLOGACAO_E_ADJUDICACAO' or tipoAto = 'HOMOLOGACAO_RATIFICACAO') and dhAto >= 'yyyy-MM-dd 00:00:00' and dhAto <= 'yyyy-MM-dd 23:59:59'` funciona, com a data entre aspas.
- `processoAdministrativo(formaContratacao(numeroSequencial, anoSequencial, modalidade(id, descricao)), formaJulgamento(tipoJulgamento), valorTotalItens)` vem direto no ato.
- Um processo pode ter mais de um ato de homologação: deduplique por `processoAdministrativo.id`.
- `valorTotalItens` é a soma de `item.total` de todos os itens, inclusive os desertos e fracassados.
- Há processos com `valorTotalItens` 0 (sem estimado) e outros com estimado digitado muito acima do homologado (bilhões). Mostre como vier e avise o técnico.
- `processosAdministrativos.lotes.itens` existe. Critério: `id.processoAdministrativoLote.processoAdministrativo.id in (...)`. Campos: `id(processoAdministrativoLote(id), processoAdministrativoItem(id, total))`.
- Proposta vencedora por julgamento: `conhecimento/compras/licoes/2026-11-27-vencedor-por-forma-de-julgamento.md`.

## Lista de modalidades (parâmetro)

Categoria "Geral" → Fonte "Listagem das modalidades de licitação (v1)" (`modalidadesLicitacao`, do Compras) → Valor `id`, Descrição `descricao`. Colunas: `id`, `descricao`, `sigla`, `modalidadeLegal`, `vlCompras`, `vlObras`.

Filtrando por `formaContratacao.modalidade.id`, "Concorrência" e "Concorrência eletrônica" são opções diferentes (validado na demanda 2026-11-27-itatiaia-economicidade-licitacoes).

## Dados.compras.v1.processosAdministrativos.despesas

`valorEstimado`, `despesa(numeroDespesa, descricao, mascara, organograma, entidade(nome), parametroExercicio(exercicio))`. **O critério usa `processoAdm.id`** (não `processoAdministrativo.id`). Visto em: autorizacao-de-abertura-de-processo, detalhamento-dos-itens-do-processo-por-despesa, termo-de-homologacao-e-adjudicacao-rj.

## Dados.compras.v1.processosAdministrativos.sessoesJulgamento

| Sub-recurso | Campos | Visto em |
|---|---|---|
| (sessão) | `id`, `numeroSessao`, `dataHoraAbertura`, `tipoSessaoJulgamento(descricao, classificacao)`, `entidade(id, nome)`; filtro `processoAdministrativo.id` | ata-de-sessao-publica-licitacao-fracassada |
| `.atas` | `nroAta`, `anoAta`, `textoAta` (HTML), `sessaoJulgamento.tipoSessaoJulgamento.classificacao` (`HABILITACAO`, `PROPOSTA_PRECO`...) | ata-de-recebimento-e-abertura-de-documentacao |
| `.membros` | `membroComissao(id, atribuicao, responsavel(pessoa(nome)))` | ata-de-recebimento-e-abertura-de-documentacao |
| `.participantes` | `representanteLegal`, `participante(nomeRepresentante, fornecedor(pessoa(nome)))` | ata-de-recebimento-e-abertura-de-documentacao |
| `.andamentos` | `situacao` (`ABERTA`, `ENCERRADA`), `dataHoraAndamento` | ata-de-credenciamento-modelo-ii |

Outros presentes: `Dados.compras.v1.sessaoJulgamento.outrosPresentes` (`responsavel(pessoa(nome), funcao)`).

## Dados.compras.v1.solicitacoes.itens

| Campo | Significado | Visto em |
|---|---|---|
| `nroItem`, `qtdSolicitada`, `valorUnitario`, `valorTotal`, `valorEstimado` | item da solicitação | nota-de-solicitacao-de-compra-novo |
| `material(id, codigoMaterial, descricaoCompleta, grupo(descricao), classe(descricao), unidadeMedida(simbolo))`, `especificacaoMaterial(id, codigoEspecificacao, descricaoCompleta)` | material (aqui é `especificacaoMaterial`, não `materialEspecificacao`) | nota-de-solicitacao-de-compra-novo |
| `solicitacao(id, codSolicitacao, parametroExercicio(exercicio), dataSolicitacao, status, assunto, objetoSolicitacao, justificativa, nomeSolicitante, valorTotal)` | cabeçalho; filtro `solicitacao.codSolicitacao` + `solicitacao.parametroExercicio.exercicio`, ou `solicitacao.id` | nota-de-solicitacao-de-compra-novo |
| `solicitacao(organograma(id, numero, descricao, configuracao(descricao, mascara)), localEntrega(descricao), entidadeGestora(id, nome, cnpj))` | organograma solicitante | nota-de-solicitacao-de-compra-novo |
| `entidade(...)` | cabeçalho | nota-de-solicitacao-de-compra-novo |

`Dados.compras.v1.solicitacoes.cotacoes` liga solicitação e cotação: `id(solicitacao(...), cotacao(id))`. Visto em: orcamento-estimado.

## Dados.compras.v1.cotacoes

| Sub-recurso | Campos | Visto em |
|---|---|---|
| `.itens` | `numeroItem`, `quantidadeCotada`, `valorMedio`, `valorMediano`, `valorMelhor`, `mediaConfigurada`, `valorTotal`, `material(...)`, `cotacao(id, numero, dataCotacao, dataValidade, objeto, situacao, tipoPreco, parametroExercicio(exercicio))` | quadro-comparativo-cotacao-de-preco-por-material |
| `.itens` (estatística) | `mediaSaneada`, `desvioPadrao`, `mediaAritmetica`, `coeficienteVariacao`, `limiteInferior`, `limiteSuperior` | daniel-media-saneada |
| `.participantes.itens` | `valorCotado` (unitário), `valorTotal`, `situacao`, `marca(id, descricao)`, `id.cotacaoItem(...)`, `id.cotacaoParticipante(fornecedor(pessoa(nome)), cotacao(...))` | relacao-de-coletas-de-precos-novo, orcamento-estimado |
| `.lotes.itens` | `cotacaoLote(numeroLote)`; filtro `cotacao.id` + `item.numero` | orcamento-estimado |

Atenção: em `.participantes.itens` a chave é composta (`id.cotacaoItem`, `id.cotacaoParticipante`). Os exemplos filtram a data por `id.cotacaoItem.cotacao.dataCotacao` (`relacao-de-coletas-de-precos-novo`) ou `id.cotacaoParticipante.cotacao.dataCotacao` (`relacao-de-coletas-de-precos-atual`).

## Dados.compras.v1.atasregistropreco

| Campo | Significado | Visto em |
|---|---|---|
| `numeroAta`, `parametroExercicio(exercicio)`, `dataAta`, `dataAssinatura`, `dataVencimento`, `dataNovoVencimento` | ata; `dataNovoVencimento` (prorrogação) vale quando o ano não é 1800 | ata-de-registro-de-precos-periodo-de-vigencia, relacao-de-atas-vigentes-rj |
| `fornecedor(id, pessoa(nome, cpfCnpj))`, `processoAdministrativo(...)`, `objeto`, `situacao`, `valorTotalItens`, `entidade(id, nome)` | dados da ata | ata-de-registro-de-preco-por-fornecedor |

Itens: `Dados.compras.v1.atasregistropreco.atasregistroprecoitem` com `quantidade`, `valorUnitario`, `valorTotal`, `descricaoMarca`, `processoAdministrativoItemGerado(numero, loteItem(...))`, `material(...)`, `materialEspecificacao(...)`, `ataRegistroPreco(numeroAta, dataVencimento, fornecedor(...), processoAdministrativo(numeroProcesso, parametroExercicio.exercicio))`; filtro `numeroAta`, `ataRegistroPreco.parametroExercicio.exercicio`, `entidade.id`, `fornecedor.id`. Visto em: saldo-da-ata-de-registro-de-preco-rj, ata-de-registro-de-precos.

Rateio por entidade participante: `Dados.compras.v1.atasregistroprecoentidadeitem` e `processoAdministrativoEntidadeParticipanteItem` (`quantidadeDistribuida`, `entidadeParticipante(entidade(nome))`). Visto em: controle-de-saldos-do-registro-de-preco, ata-de-registro-de-preco-v2.

## Dados.contratos.v1 (contratações e fornecimentos)

| Fonte | Campos | Visto em |
|---|---|---|
| `contratacoes.itens` | `numero`, `quantidade`, `valorUnitarioPercentual`, `valorTotal`, `material(id)`, `contratacao(id, sequencial, numeroProcesso, anoProcesso, entidadePA(id), fornecedor(id), numeroAtaRegistroPreco, anoAtaRegistroPreco, ataRegistroPreco(dataVencimento), processoAdministrativo(idProcessoAdministrativo, numeroProcesso, formaEspecial, parametroExercicio(exercicio)))` | saldo-de-contratacoes-por-processo-administrativo, saldo-da-ata-de-registro-de-preco-rj |
| `contratacoes.aditivos.itens` | `aditivo(tipoAditivo(classificacao))` (`ACRESCIMO`, `SUPRESSAO`, `REAJUSTE`...), `quantidade`, `valorItem`, `valorTotal` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacoesFornecimento.itens` | `quantidade`, `valorTotal`, `valorTotalAnulado`, `quantidadeTotalAnulada`, `quantidadeTotalRecebimento`, `valorTotalRecebimento`, `solicitacaoFornecimento(dataSolicitacao, situacao, contratacao(...))` | controle-de-saldos-do-registro-de-preco |
| `solicitacoesFornecimento.recebimentos.itens` | `quantidade`, `valorTotal` | saldo-de-contratacoes-por-processo-administrativo |

No Contratos, o id do processo do Compras é `processoAdministrativo.idProcessoAdministrativo` e a entidade do processo é `entidadePA` (a contratação pode ser de outra entidade).

## Dados.compras.v1.entidades

`nome`, `cnpj`, `endereco`, `numero`, `bairro`, `cep`, `telefone`, `email`, `site`, `nomeMunicipio`, `nomeEstado`. Os relatórios buscam com `criterio: "id = $contextoExecucao.idEntidade"` (entidade em que o relatório roda) ou pelo parâmetro de entidade. Visto em: quadro-comparativo-cotacao-de-preco-por-material, relacao-de-vencedores, controle-de-itens-licitados.

## Dados.compras.v1.pessoas

| Sub-recurso | Campos | Visto em |
|---|---|---|
| `.responsaveis` | `id`, `cargo(nome)`, `pessoa(nome, cpfCnpj, pessoaFisica(rg, orgaoEmissorRG))`; parâmetro `p_responsavel`; prefeito por `cargo.nome in ('PREFEITO', 'PREFEITO MUNICIPAL')` | itens-desertos-rj, ata-de-registro-de-preco-pmrf |
| `.fornecedores` | cadastro do fornecedor (os scripts usam `.cria`) | bbmnet-importacao |
| `.enderecos` | `logradouro(nome, tipoLogradouro(descricao))`, `numero`, `bairro(nome)`, `municipio(nome, estado(uf))`, `cep`, `complemento` | ata-de-registro-de-precos-pmr, certificado-de-registro-cadastral-crc-modelo-ii |

## Dados.compras.v1.fornecedores e documentos

`fornecedores` (com `.socios` e `.crc`): `numeroCrc`, `situacao`, `fornecedor(porteEmpresa, pessoa(...))`. `fornecedorDocumentosItem`: `nroDocumento`, `dataEmissao`, `dataValidade`, `tipoDocumento(descricao, validade, certidao)`. Visto em: certificado-de-registro-cadastral-crc-modelo-ii, relacao-dos-documentos-dos-fornecedores.

## Dados.compras.v1.materiais, classes, grupos

`materiais`: `id`, `codigoMaterial`, `descricao`, `tipoMaterial`, `ativo`, `grupo(id, descricao)`, `classe(id, descricao)`; especificações em `materiais.especificacoes` (relacao-dos-materiais-servicos-por-periodo). Nos relatórios o material quase sempre vem pelo item (processo, solicitação, cotação). Visto em: custom-ativar-itens-do-catalogo-de-materiais-e-servicos, migracao-de-grupos-e-classes.

## Dados.compras.v1.organogramas

| Campo | Significado | Visto em |
|---|---|---|
| `id`, `numero`, `descricao` | organograma; `numero` é texto com os dígitos (filtro `numero like '01%'`) | detalhamento-dos-itens-do-processo-por-despesa, importacao-de-csv-em-dfd |
| `nivel` | nível na árvore (1 = órgão) | detalhamento-dos-itens-do-processo-por-despesa |
| `configuracao(id, descricao, mascara)` | configuração; a máscara (`#`) formata o número | detalhamento-dos-itens-do-processo-por-despesa |

O Almoxarifado não tem fonte de organogramas: usa esta. Os ids são os mesmos de `movimentoAlmoxarifado.organograma.id`, então o filtro `organograma.id in (...)` funciona direto (`conhecimento/almoxarifado/licoes/2026-11-27-lista-de-organogramas-vem-do-compras.md`; também `exemplos/almoxarifado/controle-migracao-cloud-csv`). No parâmetro de lista: Categoria "Geral" → "Listagem dos organogramas (v1)".

## Outras fontes do Compras

- `Dados.compras.v1.gruposAssinantes`: `responsavel(pessoa(nome, cpfCnpj), cargo(nome))`, filtro por `grupoAssinatura.nome` e `entidades.id` (ata-de-registro-de-precos). A do Contratos está em `padroes.md`.
- `Dados.compras.v1.historicoLancesPregao`: `rodadaLancePregao(numeroRodada, lote(precoMaximo), itemGerado(...))`, `valorUnitarioPercentual`, `valorNegociacao`, `situacaoHistorico`, `propostaParticipanteClassificacao(participante(...))`. Visto em: historico-de-lances-do-pregao, ata-da-sessao-publica-do-pregao-presencial-unificado.
- `Dados.compras.v1.documentoFormalizacaoDemanda` (DFD) e `.itens`; `planoContratacaoAnual` (`anoPCA`, `situacaoPCA`, `valorTotalEstimado`). Visto em: relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-materiais-servicos-inconsistentes-do-pca.
- `Dados.compras.v1.pncp.controle` (`dataHoraCriacao`, logs da integração; critério de data e hora sem aspas, `yyyy-MM-dd'T'HH:mm:ss`), `transparencia`, `configuracaoTokensIntegracoes`: usados pelos scripts de integração e por relatorio-de-logs-da-integracao-com-o-pncp.
