# Fontes de dados: Contratos (curado)

- A lista completa de temas e campos usados pelos exemplos está em `fontes-observadas.md`, gerado por `python ferramentas/catalogo_fontes.py contratos`. Gere de novo depois de cada `extrair-base`.
- Este arquivo guarda o que foi **explicado a partir dos exemplos**. Nada aqui foi testado ainda numa demanda: quando uma demanda confirmar um campo, a skill `registrar-aprendizado` marca "confirmado" e cita a demanda.
- Sistema 103 no Studio (`/sistemas/103/`).
- O `fontes-observadas.md` junta os campos de um tema com os dos seus sub-recursos (`contratacoes` mistura contratação, itens, aditivos, apostilamentos...). As tabelas abaixo separam por sub-recurso.

## Temas mais usados (quantas vezes aparecem nos 75 exemplos: 53 relatórios, 22 scripts)

"Usos" = ocorrências de `Dados.<sistema>.v1.<tema>` no código (contando também a forma quebrada em linhas, `Dados.contratos.v1` / `.contratacoes` / `.busca`); "Exemplos" = em quantos aparece.

| Tema | Usos | Exemplos | Para que serve |
|---|---|---|---|
| `Dados.contratos.v1.contratacoes` (com sub-recursos) | 106 | 40 | a contratação (contrato, ata, compra direta) e tudo que pende dela |
| `.contratacoes` (só a contratação) | 35 | 28 | termo, vigência, situação, valores totais, fornecedor, processo |
| `.contratacoes.itens` | 21 | 17 | itens contratados, com aditivado e solicitado já somados por item |
| `.contratacoes.aditivos` (`.itens`) | 17 / 9 | 14 / 9 | aditivos (prazo, acréscimo, supressão, reajuste) e seus itens |
| `.contratacoes.apostilamentos` (`.itens`) | 3 / 5 | 3 / 5 | apostilamentos (reajuste de preço) e valor novo por item |
| `.contratacoes.despesas`, `.responsaveis` | 7 / 6 | 5 / 6 | dotações da contratação; fiscais e gestores |
| `.contratacoes.cronogramas`, `.publicacoes`, `.rescisoes` | 1 cada | 1 cada | parcelas previstas, publicações, rescisão |
| `Dados.contratos.v1.solicitacoesFornecimento` (com sub-recursos) | 61 | 33 | solicitação de fornecimento (SF), recebimentos, anulações |
| `.solicitacoesFornecimento` (só a SF) | 10 | 10 | cabeçalho da SF: número, data, situação, valor total |
| `.solicitacoesFornecimento.itens` | 19 | 17 | itens da SF, com anulado e recebido já somados |
| `.solicitacoesFornecimento.recebimentos` (`.itens`, `.comprovantes`) | 9 / 8 / 8 | 9 / 8 / 8 | recebimento (entrega), itens recebidos, notas fiscais |
| `.solicitacoesFornecimento.anulacoes` e `Dados.contratos.v1.anulacao.itens` | 5 / 5 | 3 / 5 | anulação de SF e itens anulados |
| `Dados.contratos.v1.interacoesContabilidade` (com `.desdobramentos`) | 26 | 23 | pedidos de empenho/liquidação enviados à Contabilidade e o empenho gerado |
| `Dados.contratos.v1.integracoesContabeisDados` | 18 | 17 | dados de cada integração contábil (despesa, empenho); quase só scripts e notas |
| `Dados.contratos.v1.entidades` | 12 | 12 | cabeçalho (nome, CNPJ, endereço, município) |
| `Dados.contratos.v1.pessoas` (`.emails`, `.enderecos`, `.telefones`, `.fornecedores`) | 27 | 12 | contato e endereço do fornecedor |
| `Dados.contratos.v1.empenhos` | 8 | 8 | empenho visto do Contratos (número/ano e id da integração) |
| `Dados.contratos.v1.gruposAssinantes` | 6 | 6 | assinantes |
| `Dados.contratos.v1.saldoitemcontratoorganograma` | 3 | 3 | divisão do item por organograma (quantidade de cada órgão) |
| `Dados.contratos.v1.contratacaoentidadeparticipanteitem` | 2 | 2 | rateio do item entre entidades participantes |
| `Dados.dinamico.v2` | 53 | 53 | a fonte dinâmica: todo relatório usa `Dados.dinamico.v2.novo(esquema)` |

Outros sistemas usados nas fontes do Contratos:
- `Dados.contabilidade.v1.empenhos` (11 exemplos), `movimentacaoBalanceteMensalDespesa` (3), `liquidacoesEmpenhos` (2), `anulacoes.liquidacoesEmpenhos`, `balanceteAnualEmpenhos`, `balanceteMensalEmpenhos` (1 cada): valor empenhado, liquidado e pago do contrato. Ver "Vínculo com empenhos da Contabilidade" em `padroes.md`.
- `Dados.compras.v1.processosAdministrativos` (5 exemplos), `.atosFinais` (6), `.itens` (4), `.formasContratacao` (2): data de homologação, número da licitação, protocolo, valor unitário do processo em julgamento por desconto.
- `Dados.compras.v1.sancoes` (`sancoes-administrativas`), `entidades` (`listagem-das-sfs-nao-enviadas-para-interacao-contabil`), `materiais` e `controleTce` (só scripts).
- `Dados.suite.autorizacoes.v1.autorizacoes` (3): nome do usuário que anulou a SF (`nota-de-recebimento`, `solicitacao-de-fornecimento-novo`) e lista de permissões (`relatorio-de-permissoes-contratos`).
- `Dados.frotas.v1.entidades` (`sancoes-administrativas`): cabeçalho pela fonte do Frotas. Prefira `Dados.contratos.v1.entidades`.
- `Dados.monitorDfe.v1.nfe`/`nfs` e `Dados.contabilidade.v1.fonteAdicionalServiceLayerTokens`: só nos scripts que importam notas fiscais.

## Ligação com o Compras

O lado do Compras já está em `conhecimento/compras/fontes.md` ("Dados.contratos.v1 (contratações e fornecimentos)"). Os exemplos do Contratos confirmam o mesmo:
- O id do processo do Compras é `processoAdministrativo.idProcessoAdministrativo`. É ele que entra em `Dados.compras.v1.processosAdministrativos.atosFinais` (`processoAdministrativo.id = idProcessoAdministrativo`). Visto em: `relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma`, `nota-de-recebimento`, `saldo-de-contratacoes-modelo-ii`, `acompanhamento-das-contratacoes-e-aditivos`.
- `contratacao.processoAdministrativo.id` também existe e é usado (`conferencia-contratado-x-financeiro` o usa como `processoAdministrativo.id` nos empenhos da Contabilidade). Não troque um pelo outro sem testar.
- `entidadePA` é a entidade do processo; `entidade` é a da contratação. Relatórios de saldo pulam itens de processo de outra entidade (`relatorio-de-saldos-das-contratacoes`, `relatorio-de-saldos-das-contratacoes-por-organograma-pms`).
- `Dados.contratos.v1.gruposAssinantes` é a fonte de assinantes mais usada pelo Compras (13 relatórios lá) e é a mesma usada aqui.

## Dados.contratos.v1.contratacoes

Lista de contratações num parâmetro (confirmado em 2026-11-27-itatiaia-saldo-por-contrato): Lista múltipla → Dinâmica → categoria **Geral** → fonte "Listagem das contratações" (`contratacoes`), Valor `id`, Descrição `numeroTermo`, `ano`, `objetoContratacao`. A lista traz todas as entidades e anos do banco; atas e compras diretas (número 0) aparecem só com o objeto.

| Campo | Significado | Visto em |
|---|---|---|
| `id` | id da contratação; é o `valor` da lista de contratações em `p_contratacoes` (`id in (...)`) | contratacoes-formais-com-saldo, acompanhamento-do-cronograma-contratual |
| `sequencial` | número da contratação na entidade; filtro sempre com `entidade.id` | comprovante-de-contrato, interacoes-do-contrato, relacao-das-compras-diretas |
| `numeroTermo`, `ano` | número e ano do termo (contrato). É o par que a Contabilidade chama de `contrato.numeroContratacao`/`anoContratacao` | contratacoes-formais-com-saldo, relacao-das-contratacoes-com-empenhos-contratos-x-contabil |
| `numeroProcesso`, `anoProcesso` | número e ano do processo, gravados na contratação | relatorio-de-saldos-das-contratacoes, controle-de-saldo-por-organograma |
| `objetoContratacao`, `observacao` | objeto e observação | relacao-das-contratacoes, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `dataAssinatura` | data de assinatura (só data); é a data do filtro de período na maioria dos relatórios | relacao-de-contratos-rj, conferencia-contratado-x-financeiro |
| `dataInicioVigencia`, `dataFimVigencia` | vigência original; vazio vem com ano 1800 | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, controle-de-vencimento-de-contratacoes |
| `dataNovaVigenciaFinal` | vigência prorrogada por aditivo; vale no lugar de `dataFimVigencia` quando o ano não é 1800 | controle-de-vencimento-de-contratacoes, relacao-das-contratacoes-contratos |
| `valorOriginal`, `valorAditivos`, `valorSolFornec` | valor contratado, total dos aditivos, total já solicitado (SF) | relacao-das-contratacoes-com-empenhos-contratos-x-contabil, relacao-das-contratacoes-por-organograma |
| ⚠ os três acima | **não confiáveis para saldo** (confirmado em 2026-11-27-itatiaia-saldo-por-contrato): `valorOriginal` 0 em adesões, `valorAditivos` dobrado; some pelos itens | `licoes/2026-11-27-totais-da-contratacao-nao-servem-para-saldo.md` |
| `situacao` | `EXECUCAO`, `AGUARDANDO_ASSINATURA`, `AGUARDANDO_EXECUCAO`, `AGUARDANDO_TERMO`, `CANCELADO`, `RESCINDIDO` | conferencia-contratado-x-financeiro, acompanhamento-das-contratacoes, listagem-de-contratos-contendo-os-fiscais-de-contrato |
| `tipoControleSaldo` | `Q` (quantidade) ou `V` (valor): diz qual saldo zera o item | contratacoes-formais-com-saldo, relatorio-de-saldos-das-contratacoes |
| `origem` | `PROCESSO_ADMINISTRATIVO` ou `SEM_PROCESSO` | relacao-das-compras-diretas, relatorio-de-saldo-por-objeto-rj |
| `tipoInstrumento(id, descricao, classificacao, exigeTermo)` | `classificacao`: `CONTRATO`, `CONTRATO_TERMO_INICIAL`, `CARTA_CONTRATO`, `COLABORACAO`, `ATA`, `SEM_TERMO`. "Contratação formal" = `exigeTermo = true` | contratacoes-formais-com-saldo, relatorio-de-risco-de-fracionamento-de-despesas |
| `tipoObjeto(id, descricao, tipoObjeto)` | tipo de objeto; `tipoObjeto` é o código (`AQUISICAO_BENS`, `PRESTACAO_SERVICOS`...) | acompanhamento-das-contratacoes-e-aditivos, relacao-das-contratacoes |
| `fornecedor(id, pessoa(id, nome, cpfCnpj, email, telefone, celular))` | fornecedor; filtro `fornecedor.id in (...)` | relacao-das-contratacoes, solicitacao-de-empenho-por-contratacao-rj |
| `processoAdministrativo(id, idProcessoAdministrativo, numeroProcesso, numeroSequencial, descricaoModalidade, modalidadeLegal, formaEspecial, registroPreco, dataProcesso, parametroExercicio(exercicio))` | processo do Compras visto pelo Contratos | relacao-para-publicacao-na-imprensa-oficial-contratos, relatorio-de-saldos-das-contratacoes |
| `processoAdministrativo(formaPagamento, prazoEntrega, localEntrega, fundamentoLegal(artigo, inciso))` | condições do processo | nota-de-solicitacao-de-empenho-rj, relatorio-de-saldo-por-objeto-rj |
| `fundamentoLegal(lei, ano, artigo, inciso, texto)` | fundamento legal da contratação (no critério, `acompanhamento-das-contratacoes-e-aditivos` usa `fundamentacaoLegal.id`) | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `entidade(id, nome, sigla, cnpj, endereco, numero, complemento, bairro, cep, telefone, email, site, nomeMunicipio, nomeEstado)`, `entidadePA(id, nome, cnpj)` | entidade da contratação (serve de cabeçalho) e entidade do processo | relacao-das-contratacoes-rj, relatorio-de-saldos-das-contratacoes |
| `formaPagamento(descricao)`, `prazoEntrega(descricao)` | condições da contratação | comprovante-de-contrato |
| `numeroAtaRegistroPreco`, `anoAtaRegistroPreco`, `ataRegistroPreco(numeroAta, parametroExercicio(exercicio))` | ata de origem | solicitacao-de-empenho-por-contratacao-rj, acompanhamento-das-contratacoes-e-aditivos |
| `camposAdicionais(...)` | campos adicionais configurados pelo cliente (ex.: código TCE, número SEI); variam por entidade | comprovante-de-contrato, solicitacao-de-anulacao-rj |

Por organograma: `Dados.contratos.v1.contratacao.organograma` (atenção: `contratacao` no singular) traz `contratacao(...)` e `organograma(numero, descricao)`; filtro `contratacao.entidade.id`, `contratacao.dataAssinatura`, `organograma.id in (...)`. Visto em: relacao-das-contratacoes-por-organograma.

## Dados.contratos.v1.contratacoes.itens

| Campo | Significado | Visto em |
|---|---|---|
| `id`, `numero`, `quantidade`, `valorTotal` | item contratado | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `valorUnitarioPercentual` | valor unitário **ou** percentual (julgamento por desconto) | contratacoes-formais-com-saldo, relatorio-de-saldos-das-contratacoes |
| `valorUnitarioOriginal` | valor unitário original; usado no lugar do anterior quando `formaEspecial = MAIOR_DESCONTO_TABELA` | contratacoes-formais-com-saldo, conferencia-contratado-x-financeiro |
| `qtdAditivo`, `vlAditivo` | quantidade e valor aditivados no item (já somados) | contratacoes-formais-com-saldo, relatorio-de-saldos-das-contratacoes |
| `qtdSolFornec`, `vlSolFornec` | quantidade e valor já solicitados em SF (já somados) | contratacoes-formais-com-saldo, relatorio-de-saldos-das-contratacoes |
| `material(id, codigoMaterial, descricao, descricaoCompleta, tipoMaterial, unidadeMedida(simbolo), grupo, classe)`, `especificacao(id, descricao, descricaoCompleta, codigoEspecificacao)`, `marca(descricao)` | material, especificação e marca | comprovante-de-contrato, relatorio-de-saldo-por-objeto-rj |
| `numeroLote`, `descricaoLote` | lote | comprovante-de-contrato |
| `objetoLicitacao(id, descricao)` | objeto de licitação (filtro `objetoLicitacao.id`) | relatorio-de-risco-de-fracionamento-de-despesas |
| `contratacao(...)` | contratação do item; filtros `contratacao.id`, `contratacao.entidade.id`, `contratacao.sequencial`, `contratacao.numeroProcesso`, `contratacao.anoProcesso`, `contratacao.fornecedor.id`; mais `material.id in (...)` | relatorio-de-saldos-das-contratacoes, saldo-da-contratacao-rj |

## Dados.contratos.v1.contratacoes.aditivos

| Campo | Significado | Visto em |
|---|---|---|
| `id`, `sequencial`, `objeto` | aditivo | relacao-das-contratacoes, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `dataAditivo`, `dataAssinatura` | datas (só data); filtro de período por `dataAditivo` | relacao-de-aditivos-rj, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `dataFinalNova` | nova data final (prorrogação); `dataFinalNova is not null` no critério | acompanhamento-das-contratacoes-e-aditivos, relacao-de-vencimentos-de-contratos |
| `valorAditivo` | valor do aditivo. Os relatórios somam ou subtraem conforme a classificação (supressão subtrai), então o valor é tratado como positivo | conferencia-contratado-x-financeiro, relacao-de-contratos-rj |
| `tipoAditivo(descricao, classificacao)` | `ACRESCIMO`, `SUPRESSAO`, `PRAZO`, `PRAZO_ACRESCIMO`, `PRAZO_SUPRESSAO`, `REAJUSTE` | relacao-de-contratos-rj, relacao-de-vencimentos-de-contratos |
| `contratacao(...)`, `entidade(...)` | filtros `contratacao.id`, `contratacao.id in (...)`, `entidade.id` | relacao-de-aditivos-rj |

Itens: `Dados.contratos.v1.contratacoes.aditivos.itens` com `quantidade`, `valorItem` (valor unitário novo), `valorTotal`, `material(...)`, `especificacao(...)`, `contratacaoItem(numero, ...)`, `aditivo(sequencial, dataAditivo, tipoAditivo(classificacao), contratacao(sequencial))`. Filtro `aditivo.contratacao.id = X and contratacaoItem.numero = N and aditivo.tipoAditivo.classificacao in (...)`. Visto em: relatorio-de-saldos-das-contratacoes, consumo-medio-de-materiais-contratados, saldo-da-contratacao-rj.

## Dados.contratos.v1.contratacoes.apostilamentos

| Campo | Significado | Visto em |
|---|---|---|
| `id`, `sequencial`, `descricao`, `dataApostilamento`, `novaDataFinal` | apostilamento; filtro de período por `dataApostilamento` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, termo-de-apostilamento-do-contrato |
| `tipoApostilamento(descricao, classificacao)`, `tipoAlteracaoApostilamento` | tipo; `REAJUSTE_PRECO` muda o valor unitário | relatorio-de-saldos-das-contratacoes, relacao-das-contratacoes |
| `contratacao(...)`, `entidade(...)` | filtro `entidade.id`, `contratacao.sequencial`, `sequencial`, `contratacao.id in (...)` | termo-de-apostilamento-do-contrato |

Itens: `.apostilamentos.itens` com `valorItem` (valor unitário novo), `valorAtual`, `valorDiferencaItem`, `valorTotalItem`, `qtdeItensPendente`, `contratacaoItem(numero, valorUnitarioPercentual, especificacao(...))`, `apostilamento(sequencial, dataApostilamento, tipoApostilamento(classificacao))`. Filtro `apostilamento.contratacao.id = X and contratacaoItem.numero = N` ou `apostilamento.id = X`. Visto em: relatorio-de-saldos-das-contratacoes, termo-de-apostilamento-do-contrato, saldo-de-contratacoes-modelo-ii.

## Outros sub-recursos da contratação

| Fonte | Campos | Visto em |
|---|---|---|
| `contratacoes.despesas` | `valorEstimado`, `despesa(numeroDespesa, descricao, mascara, mascaraFormatada, natureza, organograma, funcao, subFuncao, programa, acao, recursoContabil(numero, numeroFormatado, descricao), entidade(id, nome), parametroExercicio(exercicio))`, `contratacao(id)`; filtro `contratacao.id`, `despesa.numeroDespesa in (...)` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, nota-de-solicitacao-de-empenho-rj, relatorio-de-saldos-das-contratacoes |
| `contratacoes.responsaveis` | `responsavel(id, pessoa(nome, cpfCnpj, email))`, `tipoResponsavelContrato(id, descricao, classificacao)` (`FISCAL`), `dataInicioResponsabilidade`, `dataFinalResponsabilidade`; filtro `contratacao.id in (...)`, `responsavel.id in (...)` | listagem-de-contratos-contendo-os-fiscais-de-contrato, relacao-das-contratacoes, acompanhamento-das-contratacoes-e-aditivos |
| `contratacoes.cronogramas` | `numeroParcela`, `valorParcela`, `dataParcela`, `contratacao(id, numeroTermo, ano, fornecedor(...))` | acompanhamento-do-cronograma-contratual |
| `contratacoes.rescisoes` | `dataRescisao`, `valorCancelado`, `valorIndenizado`, `tipoRescisao(descricao)`, `motivoRescisao(descricao)` | relacao-das-contratacoes |
| `contratacoes.publicacoes` | `dataPublicacao`, `nroPublicacao`, `tipoPublicacao(descricao, classificacao)` | interacao-contabil-empenho (script) |
| `saldoitemcontratoorganograma` | `quantidade`, `quantidadeSolicitada`, `quantidadeAditivada`, `qtdAditivoSupressao`, `organograma(id, numero, descricao, nivel, configuracao(mascara))`, `contratacaoItem(numero, valorUnitarioPercentual, valorTotal, vlSolFornec, qtdSolFornec, material(...), contratacao(...))`; critério com `contratacaoitem` em minúsculas (`contratacaoitem.contratacao.id`) | controle-de-saldo-por-organograma, relatorio-de-saldos-das-contratacoes |
| `contratacaoentidadeparticipanteitem` | `qtdTotal`, `valorTotal`, `qtdSolFornec`, `quantidadeAditivada`, `valorAditivado`, `entidadeParticipante(id, entidadeParticipante(nome))`, `contratacaoItem(...)` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |

## Dados.contratos.v1.solicitacoesFornecimento

| Campo | Significado | Visto em |
|---|---|---|
| `id`, `numero`, `ano`, `parametroExercicio(exercicio)` | SF; o número é mostrado como `numero/ano` | solicitacao-de-anulacao-rj, listagem-das-sfs-nao-enviadas-para-interacao-contabil |
| `dataSolicitacao` | data da SF (só data); filtro de período | relacao-das-solicitacoes-de-fornecimento-e-empenhos, listagem-das-sfs-nao-enviadas-para-interacao-contabil |
| `situacao` | `AGUARDANDO_AUTORIZACAO`, `ANULADA`... | nota-de-recebimento, solicitacao-de-anulacao-rj |
| `vlTotalSolFornec` | valor total da SF | listagem-das-sfs-nao-enviadas-para-interacao-contabil, relacao-de-contratos-rj |
| `repactuacao` | SF de repactuação: os relatórios de saldo **não** contam | relatorio-de-saldos-das-contratacoes |
| `organograma(id, numero, descricao)` | organograma solicitante; filtro `organograma.numero` | relatorio-de-saldos-das-contratacoes-por-organograma-pms, compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu |
| `contratacao(...)`, `aditivo(sequencial, dataAditivo, dataFinalNova)`, `fornecedor(pessoa(...))` | contratação, aditivo e fornecedor; filtro `contratacao.id`, `fornecedor.id in (...)` | relacao-de-contratos-rj, solicitacao-de-anulacao-rj |
| `processoAdministrativo(idProcessoAdministrativo, numeroProcesso, objeto, descricaoModalidade, parametroExercicio(exercicio))` | processo | solicitacao-de-anulacao-rj |
| `observacao`, `nomeSolicitante`, `localEntrega`, `prazoEntrega`, `formaPagamento`, `dataAutorizacaoRejeicao`, `responsavelAutorizacaoRejeicao(pessoa(nome))` | dados da nota de SF | solicitacao-de-fornecimento-novo, solicitacao-de-anulacao-rj |
| `entidade(...)` | entidade; filtro `entidade.id` | listagem-das-sfs-nao-enviadas-para-interacao-contabil |

## Dados.contratos.v1.solicitacoesFornecimento.itens

| Campo | Significado | Visto em |
|---|---|---|
| `id`, `numero`, `quantidade`, `valorUnitario`, `valorTotal` | item da SF; `numero` é o número do item da contratação | solicitacao-de-fornecimento-rj-v2, relatorio-de-saldos-das-contratacoes |
| `quantidadeTotalAnulada`, `valorTotalAnulado` | anulado no item (já somado) | relatorio-de-saldos-das-contratacoes, solicitacao-de-fornecimento-novo |
| `quantidadeTotalRecebimento`, `valorTotalRecebimento` | recebido no item (já somado) | atestado-de-capacidade-tecnica, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `material(...)`, `especificacao(...)`, `contratacaoItem(id, numero, marca(descricao), contratacao(...))` | material e item contratado | nota-de-solicitacao-de-empenho-rj, atestado-de-capacidade-tecnica |
| `solicitacaoFornecimento(...)` | SF do item; filtros `solicitacaoFornecimento.contratacao.id`, `solicitacaoFornecimento.id in (...)` | relatorio-de-saldos-das-contratacoes, consumo-medio-de-materiais-contratados |

## Recebimentos e anulações

| Fonte | Campos | Visto em |
|---|---|---|
| `solicitacoesFornecimento.recebimentos` | `id`, `numero`, `dataProvisoria`, `dataDefinitiva`, `valorTotal`, `observacao`, `solicitacaoFornecimento(...)`; filtro `solicitacaoFornecimento.contratacao.id`, período por `dataDefinitiva` **ou** `dataProvisoria` | relatorio-de-saldos-das-contratacoes, nota-de-recebimento-rj, relacao-das-contratacoes-contratos |
| `solicitacoesFornecimento.recebimentos.itens` | `quantidade`, `valorTotal`, `desconto`, `quantidadeTotalComAnulacao`, `valorTotalComAnulacao`, `solicitacaoFornecimentoRecebimento(id, numero, dataProvisoria, dataDefinitiva, solicitacaoFornecimento(...))`, `solicitacaoFornecimentoItem(numero, valorUnitario, material(...), especificacao(...))`; filtro `solicitacaoFornecimentoRecebimento.id = X and solicitacaoFornecimentoItem.numero = N` | relatorio-de-saldos-das-contratacoes, nota-de-recebimento, listagem-de-recebimentos-de-uma-solicitacao-de-fornecimento |
| `solicitacoesFornecimento.recebimentos.comprovantes` | `valor`, `comprovante(numeroComprovante, serie, codigoValidacao, dataEmissao, valorLiquido, tipoComprovante(tipo, descricao), fornecedor(pessoa(cpfCnpj)))`; filtro `solicitacaoFornecimentoRecebimento.id`; nota fiscal = `comprovante.tipoComprovante.tipo = 'NOTA_FISCAL'` | nota-de-recebimento, atestado-de-capacidade-tecnica |
| `solicitacoesFornecimento.anulacoes` | `id`, `numero`, `motivo`, `dataAnulacao`, `usuarioCriacao`, `solicitacaoFornecimento(...)`; período por `dataAnulacao` | relacao-de-anulacao-de-solicitacoes-de-fornecimento, nota-de-recebimento |
| `anulacao.itens` (singular) | `qtdAnulada`, `vlAnulado`, `anulacao(numero, dataAnulacao, motivo, solicitacaoFornecimento(numero, ano, situacao))`, `solFornecItem(numero, valorUnitario, material(...), especificacao(...))`; filtro `anulacao.id in (...)`, `solFornecItem.solicitacaoFornecimento.numero` | relacao-de-anulacao-de-solicitacoes-de-fornecimento, solicitacao-de-anulacao-rj, saldo-da-contratacao-rj |

## Dados.contratos.v1.interacoesContabilidade

A interação é o pedido do Contratos à Contabilidade (empenhar, liquidar, anular).

| Campo | Significado | Visto em |
|---|---|---|
| `id`, `sequencial`, `dataReferencia`, `observacao`, `valorTotalIntegrar` | interação | interacoes-do-contrato |
| `tipoAcao` | `EMPENHAR`, `REFORCAR_EMPENHO`, `SUBEMPENHAR`, `EMPENHO_COMPLEMENTAR`... | nota-de-recebimento, solicitacao-de-empenho-antes-do-contrato |
| `situacao` | descarte com `situacao != 'DESCARTADO'` | nota-de-recebimento, solicitacao-de-fornecimento-novo |
| `origem` | `CONTRATACAO`, `SOLICITACAO_FORNECIMENTO`, `SEM_ORIGEM` | nota-de-solicitacao-de-empenho-rj, solicitacao-de-empenho-antes-do-contrato |
| `contratacao(...)`, `solicitacaoFornecimento(id, numero, dataSolicitacao, vlTotalSolFornec)`, `aditivo(...)`, `fornecedor(...)`, `entidade(nome)` | origem do pedido; filtros `contratacao.id`, `solicitacaoFornecimento.id` | interacoes-do-contrato, compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu |

Desdobramentos: `.interacoesContabilidade.desdobramentos` liga a interação ao empenho gerado. Campos: `numeroEmpenho`, `situacao` (`CONTABILIZADO_AUTOMATICAMENTE`, `CONTABILIZADO_MANUALMENTE`), `valorIntegrar`, `numeroRecurso`, `empenhoContabilidade(id, numeroEmpenho, anoEmpenho, valorEmpenho, entidade(id))`, `despesa(numeroDespesa, naturezaFormatada, recursoContabil(...))`, `interacaoContabilidade(...)`. Filtros vistos: `empenhoContabil.integracaoContabil.contratacao.id = X` (nome do caminho diferente do nome nos campos), `interacaoContabilidade.dataReferencia`, `interacaoContabilidade.id in (...)`, `numeroEmpenho in (...)`. Visto em: contratacoes-formais-com-saldo, relacao-de-solicitacoes-de-fornecimento-empenhadas, listagem-das-sfs-nao-enviadas-para-interacao-contabil, relacao-das-solicitacoes-de-fornecimento-e-empenhos.

`Dados.contratos.v1.integracoesContabeisDados`: `despesa(numeroDespesa, descricao, mascara, mascaraFormatada, recursoContabil(numeroFormatado, descricao))`, `interacaoContratoContabil(desdobramento, valorIntegrar, saldoDespesa, empenhoContabilidade(numeroEmpenho, anoEmpenho))`, `contratacao(...)`, `fornecedor(...)`. Nas notas: `interacaoContabilidade.id = X and tipoIntegracao = 'EMPENHAR' and situacaoIntegracao != 'INDEFERIDO'`. Visto em: nota-de-recebimento, solicitacao-de-fornecimento-novo, nota-de-solicitacao-de-empenho-rj (e nos scripts de integração, que gravam).

## Dados.contratos.v1.entidades

`nome`, `sigla`, `cnpj`, `endereco`, `numero`, `complemento`, `bairro`, `cep`, `telefone`, `email`, `site`, `nomeMunicipio`, `nomeEstado`. Busca com `criterio: "id = $contextoExecucao.idEntidade"` em 8 relatórios (ex.: relacao-das-contratacoes, nota-de-recebimento, relatorio-de-risco-de-fracionamento-de-despesas) ou pelo parâmetro de entidade (solicitacao-de-anulacao-rj).

## Dados.contratos.v1.pessoas (contato do fornecedor)

| Sub-recurso | Campos | Visto em |
|---|---|---|
| `.enderecos` | `logradouro(nome, tipoLogradouro(abreviatura))`, `numero`, `complemento`, `bairro(nome)`, `municipio(nome, estado(uf))`, `cep`, `pessoa(tipo, inscricaoMunicipal, pessoaJuridica(inscricaoEstadual))` | nota-de-recebimento-rj, solicitacao-de-empenho-por-contratacao-rj |
| `.emails` | `email`, `ordem`, `descricao` | nota-de-recebimento, contratacoes-formais-com-saldo-rj |
| `.telefones` | `numero`, `descricao`; primeiro com `ordem = 1` | contratacoes-formais-com-saldo-rj, nota-de-recebimento |

Filtro sempre `pessoa.id = <contratacao.fornecedor.pessoa.id>`. Conta bancária: `Dados.contratos.v1.pessoascontasbancarias` (`numero`, `digito`, `agencia(numeroAgencia, digitoAgencia, nome)`), em nota-de-recebimento-rj e solicitacao-de-anulacao-rj.

## Dados.contratos.v1.gruposAssinantes

`responsavel(pessoa(nome, cpfCnpj), funcao, complementoFuncao)`. Filtro `grupoAssinatura.id = $pAssinantes` (4 relatórios) ou `entidades.id = X and grupoAssinatura.id = Y` (solicitacao-de-anulacao-rj). `acompanhamento-do-cronograma-contratual` filtra por `id = $pAssinantes`, diferente dos outros: confira o parâmetro antes de copiar. O padrão está em `padroes.md`.

## Dados.contratos.v1.empenhos

`numeroEmpenho`, `anoEmpenho`, `integracaoContabilDados(id, idIntegracao)`. Nos relatórios só aparece em `compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu`; o resto são scripts de integração. Para valores (empenhado, liquidado, pago), os relatórios vão à Contabilidade.

## Dados.contabilidade.v1 (vínculo com empenhos)

| Fonte | Campos | Visto em |
|---|---|---|
| `empenhos` | `id`, `numero`, `data`, `valor`, `exercicio(ano)`, `numeroCadastro(numero)`, `entidade(id)`, `credor(nome, credorFisica(pessoaFisica(cpf)), credorJuridica(pessoaJuridica(cnpj)))`, `contrato(id, numeroContratacao, anoContratacao)`, `processoAdministrativo.contrato(numeroContratacao, anoContratacao)` | relacao-das-contratacoes-com-empenhos-contratos-x-contabil, conferencia-contratado-x-financeiro |
| `movimentacaoBalanceteMensalDespesa` | `valorEmpenhado`, `valorLiquidado`, `valorPago`, `empenho(data)`; filtro `empenho.id in (...)` | conferencia-contratado-x-financeiro, relatorio-de-verificacao-de-inconsistencias |
| `balanceteAnualEmpenhos` | `valorEmpenhado`, `valorEmLiquidacao`, `valorLiquidado`, `valorPago`; filtro `entidade.id`, `empenho.numeroCadastro.numero`, `exercicio.ano` | contratacoes-formais-com-saldo |
| `balanceteMensalEmpenhos` | `mes`, `valorEmpenhado`, `valorLiquidado`, `valorPago`, `empenho(numero, data, valor, contrato(...))` | acompanhamento-do-cronograma-contratual |
| `liquidacoesEmpenhos`, `anulacoes.liquidacoesEmpenhos` | `data`, `valor`; `liquidacao(empenho(id), data)`, `anulacao(valor)` | relacao-das-contratacoes-com-empenhos-contratos-x-contabil |

## Dados.compras.v1 vistos daqui

- `processosAdministrativos.atosFinais`: `dhAto` da homologação, filtro `processoAdministrativo.id = <idProcessoAdministrativo> and tipoAto in (...)`. Visto em: nota-de-recebimento, solicitacao-de-empenho-antes-do-contrato, saldo-de-contratacoes-modelo-ii.
- `processosAdministrativos`: `formaContratacao(numeroSequencial, anoSequencial)` (número da licitação), `numeroProtocolo`, `anoProtocolo`. Visto em: relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, contratacoes-formais-com-saldo-rj.
- `processosAdministrativos.itens`: `configuracao(valorUnitario)` quando `formaEspecial = MAIOR_DESCONTO_ITEM`. Visto em: contratacoes-formais-com-saldo, conferencia-contratado-x-financeiro.
- `sancoes`: `tipoSancao(descricao)`, `motivoSancao`, `fundamentoLegal`, `dataInicialPeriodo`, `dataFinalPeriodo`, `numeroTermoContrato`, `anoContrato`, `fornecedor(pessoa(nome, cpfCnpj))`. Visto em: sancoes-administrativas.
