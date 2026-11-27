# Fontes observadas nos exemplos: contratos

Gerado por `python ferramentas/catalogo_fontes.py contratos` a partir de `exemplos/contratos/`.
Mostra os campos que os exemplos válidos pedem em `busca(campos: ...)`, ou seja, campos que **existem**.
Para campos que nenhum exemplo usa, consulte **Explorar fontes de dados** no editor de scripts.

## Dados.compras.v1.controleTce

Usado em 1 exemplo(s): comunica-dom-sc

| Campo | Visto em |
|---|---|
| `codigoTce` | comunica-dom-sc |

## Dados.compras.v1.entidades

Usado em 1 exemplo(s): listagem-das-sfs-nao-enviadas-para-interacao-contabil

| Campo | Visto em |
|---|---|
| `bairro` | listagem-das-sfs-nao-enviadas-para-interacao-contabil |
| `cep` | listagem-das-sfs-nao-enviadas-para-interacao-contabil |
| `cnpj` | listagem-das-sfs-nao-enviadas-para-interacao-contabil |
| `email` | listagem-das-sfs-nao-enviadas-para-interacao-contabil |
| `endereco` | listagem-das-sfs-nao-enviadas-para-interacao-contabil |
| `nomeEstado` | listagem-das-sfs-nao-enviadas-para-interacao-contabil |
| `nomeMunicipio` | listagem-das-sfs-nao-enviadas-para-interacao-contabil |
| `numero` | listagem-das-sfs-nao-enviadas-para-interacao-contabil |
| `site` | listagem-das-sfs-nao-enviadas-para-interacao-contabil |
| `telefone` | listagem-das-sfs-nao-enviadas-para-interacao-contabil |

## Dados.compras.v1.interacoesContabeis

Usado em 2 exemplo(s): interacao-contabil-empenho, interacao-contabil-empenho-compras-diretas

## Dados.compras.v1.materiais

Usado em 1 exemplo(s): relacao-de-materiais-e-servicos-excel

| Campo | Visto em |
|---|---|
| `ativo` | relacao-de-materiais-e-servicos-excel |
| `classe.descricao` | relacao-de-materiais-e-servicos-excel |
| `codigoMaterial` | relacao-de-materiais-e-servicos-excel |
| `descricao` | relacao-de-materiais-e-servicos-excel |
| `grupo.descricao` | relacao-de-materiais-e-servicos-excel |
| `tipoMaterial` | relacao-de-materiais-e-servicos-excel |

## Dados.compras.v1.municipios

Usado em 1 exemplo(s): solicitacao-de-fornecimento-rj-v2

| Campo | Visto em |
|---|---|
| `codigoIBGE` | solicitacao-de-fornecimento-rj-v2 |

## Dados.compras.v1.processosAdministrativos

Usado em 5 exemplo(s): alimentar-recebimento-de-solicitacoes-de-fornecimento-conforme-saldo, comprovante-de-contrato, contratacoes-formais-com-saldo-rj, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, solicitacao-de-anulacao-rj

| Campo | Visto em |
|---|---|
| `anoProtocolo` | contratacoes-formais-com-saldo-rj |
| `dhAto` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, solicitacao-de-anulacao-rj |
| `formaContratacao.anoSequencial` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `formaContratacao.numeroSequencial` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `formaPagamento.descricao` | comprovante-de-contrato |
| `numeroProcesso` | alimentar-recebimento-de-solicitacoes-de-fornecimento-conforme-saldo |
| `numeroProtocolo` | contratacoes-formais-com-saldo-rj |
| `parametroExercicio.exercicio` | alimentar-recebimento-de-solicitacoes-de-fornecimento-conforme-saldo |
| `prazoEntrega.descricao` | comprovante-de-contrato |

## Dados.compras.v1.sancoes

Usado em 1 exemplo(s): sancoes-administrativas

| Campo | Visto em |
|---|---|
| `anoContrato` | sancoes-administrativas |
| `anoProcesso` | sancoes-administrativas |
| `dataFinalPeriodo` | sancoes-administrativas |
| `dataHoraCriacao` | sancoes-administrativas |
| `dataInicialPeriodo` | sancoes-administrativas |
| `fornecedor.pessoa.cpfCnpj` | sancoes-administrativas |
| `fornecedor.pessoa.nome` | sancoes-administrativas |
| `fundamentoLegal` | sancoes-administrativas |
| `motivoSancao` | sancoes-administrativas |
| `numeroProcesso` | sancoes-administrativas |
| `numeroTermoContrato` | sancoes-administrativas |
| `processoAdministrativoSancao` | sancoes-administrativas |
| `tipoSancao.descricao` | sancoes-administrativas |

## Dados.contabilidade.v1.balanceteAnualEmpenhos

Usado em 1 exemplo(s): contratacoes-formais-com-saldo

| Campo | Visto em |
|---|---|
| `valorEmLiquidacao` | contratacoes-formais-com-saldo |
| `valorEmpenhado` | contratacoes-formais-com-saldo |
| `valorLiquidado` | contratacoes-formais-com-saldo |
| `valorPago` | contratacoes-formais-com-saldo |

## Dados.contabilidade.v1.balanceteMensalEmpenhos

Usado em 1 exemplo(s): acompanhamento-do-cronograma-contratual

| Campo | Visto em |
|---|---|
| `empenho.contrato.anoContratacao` | acompanhamento-do-cronograma-contratual |
| `empenho.contrato.contratacaoId` | acompanhamento-do-cronograma-contratual |
| `empenho.contrato.id` | acompanhamento-do-cronograma-contratual |
| `empenho.contrato.numeroContratacao` | acompanhamento-do-cronograma-contratual |
| `empenho.data` | acompanhamento-do-cronograma-contratual |
| `empenho.numero` | acompanhamento-do-cronograma-contratual |
| `empenho.processoAdministrativo.contrato.anoContratacao` | acompanhamento-do-cronograma-contratual |
| `empenho.processoAdministrativo.contrato.contratacaoId` | acompanhamento-do-cronograma-contratual |
| `empenho.processoAdministrativo.contrato.id` | acompanhamento-do-cronograma-contratual |
| `empenho.processoAdministrativo.contrato.numeroContratacao` | acompanhamento-do-cronograma-contratual |
| `empenho.valor` | acompanhamento-do-cronograma-contratual |
| `id` | acompanhamento-do-cronograma-contratual |
| `mes` | acompanhamento-do-cronograma-contratual |
| `valorEmpenhado` | acompanhamento-do-cronograma-contratual |
| `valorLiquidado` | acompanhamento-do-cronograma-contratual |
| `valorPago` | acompanhamento-do-cronograma-contratual |

## Dados.contabilidade.v1.balanceteOrcamentarioDespesaDiario

Usado em 1 exemplo(s): rotina-para-fazer-a-copia-de-despesa-dos-contratos

| Campo | Visto em |
|---|---|
| `valorAlteracao` | rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `valorBloqueado` | rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `valorEmpenhado` | rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `valorPrevisto` | rotina-para-fazer-a-copia-de-despesa-dos-contratos |

## Dados.contabilidade.v1.empenhos

Usado em 11 exemplo(s): acompanhamento-do-cronograma-contratual, conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, integracao-contabil-rj, interacao-contabil-empenho, interacao-contabil-empenho-sem-enviar-id-bloqueio, relacao-das-contratacoes-com-empenhos-contratos-x-contabil ...

| Campo | Visto em |
|---|---|
| `contrato.anoContratacao` | relacao-das-contratacoes-com-empenhos-contratos-x-contabil |
| `contrato.id` | relacao-das-contratacoes-com-empenhos-contratos-x-contabil |
| `credor.credorFisica.pessoaFisica.cpf` | relacao-das-contratacoes-com-empenhos-contratos-x-contabil, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `credor.credorJuridica.pessoaJuridica.cnpj` | relacao-das-contratacoes-com-empenhos-contratos-x-contabil, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `credor.nome` | contratacoes-formais-com-saldo, relacao-das-contratacoes-com-empenhos-contratos-x-contabil, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `data` | integracao-contabil-rj, interacao-contabil-empenho, interacao-contabil-empenho-sem-enviar-id-bloqueio, relacao-de-solicitacoes-de-fornecimento-empenhadas (+1) |
| `entidade.id` | contratacoes-formais-com-saldo, relacao-das-contratacoes-com-empenhos-contratos-x-contabil, relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `exercicio.ano` | contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `id` | acompanhamento-do-cronograma-contratual, conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj (+2) |
| `numero` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj (+1) |
| `numeroCadastro.numero` | relacao-das-contratacoes-com-empenhos-contratos-x-contabil, relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `processoAdministrativo.contrato.anoContratacao` | relacao-das-contratacoes-com-empenhos-contratos-x-contabil |
| `processoAdministrativo.contrato.numeroContratacao` | relacao-das-contratacoes-com-empenhos-contratos-x-contabil |
| `valor` | contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relacao-das-contratacoes-com-empenhos-contratos-x-contabil |

## Dados.contabilidade.v1.fonteAdicionalServiceLayerTokens

Usado em 2 exemplo(s): inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades

| Campo | Visto em |
|---|---|
| `entidadeToken` | inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `token` | inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |

## Dados.contabilidade.v1.liquidacoesEmpenhos

Usado em 2 exemplo(s): conferencia-contratado-x-financeiro, relacao-das-contratacoes-com-empenhos-contratos-x-contabil

| Campo | Visto em |
|---|---|
| `data` | conferencia-contratado-x-financeiro, relacao-das-contratacoes-com-empenhos-contratos-x-contabil |
| `id` | relacao-das-contratacoes-com-empenhos-contratos-x-contabil |
| `valor` | conferencia-contratado-x-financeiro, relacao-das-contratacoes-com-empenhos-contratos-x-contabil |

## Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa

Usado em 3 exemplo(s): conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo-rj, relatorio-de-verificacao-de-inconsistencias

| Campo | Visto em |
|---|---|
| `empenho.data` | conferencia-contratado-x-financeiro |
| `valorAlteracao` | contratacoes-formais-com-saldo-rj |
| `valorBloqueado` | contratacoes-formais-com-saldo-rj |
| `valorEmLiquidado` | contratacoes-formais-com-saldo-rj |
| `valorEmpenhado` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo-rj, relatorio-de-verificacao-de-inconsistencias |
| `valorLiquidado` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo-rj, relatorio-de-verificacao-de-inconsistencias |
| `valorPago` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo-rj, relatorio-de-verificacao-de-inconsistencias |
| `valorPrevisto` | contratacoes-formais-com-saldo-rj |

## Dados.contabilidade.v1.relacionamentoRecurso

Usado em 1 exemplo(s): rotina-para-fazer-a-copia-de-despesa-dos-contratos

| Campo | Visto em |
|---|---|
| `recursoDestino.numero` | rotina-para-fazer-a-copia-de-despesa-dos-contratos |

## Dados.contratos.v1.anulacao

Usado em 5 exemplo(s): interacao-contabil-anulacao-de-empenho-rj, nota-de-recebimento-rj, relacao-de-anulacao-de-solicitacoes-de-fornecimento, saldo-da-contratacao-rj, solicitacao-de-anulacao-rj

| Campo | Visto em |
|---|---|
| `anulacao.dataAnulacao` | solicitacao-de-anulacao-rj |
| `anulacao.id` | relacao-de-anulacao-de-solicitacoes-de-fornecimento |
| `anulacao.motivo` | interacao-contabil-anulacao-de-empenho-rj, solicitacao-de-anulacao-rj |
| `anulacao.numero` | solicitacao-de-anulacao-rj |
| `anulacao.solicitacaoFornecimento.ano` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj |
| `anulacao.solicitacaoFornecimento.numero` | solicitacao-de-anulacao-rj |
| `anulacao.solicitacaoFornecimento.situacao` | solicitacao-de-anulacao-rj |
| `qtdAnulada` | relacao-de-anulacao-de-solicitacoes-de-fornecimento, saldo-da-contratacao-rj, solicitacao-de-anulacao-rj |
| `solFornecItem.contratacaoItem.marca.descricao` | solicitacao-de-anulacao-rj |
| `solFornecItem.especificacao.codigoEspecificacao` | solicitacao-de-anulacao-rj |
| `solFornecItem.especificacao.descricao` | solicitacao-de-anulacao-rj |
| `solFornecItem.especificacao.unidadeMedida.simbolo` | solicitacao-de-anulacao-rj |
| `solFornecItem.material.codigoMaterial` | relacao-de-anulacao-de-solicitacoes-de-fornecimento, solicitacao-de-anulacao-rj |
| `solFornecItem.material.descricao` | relacao-de-anulacao-de-solicitacoes-de-fornecimento |
| `solFornecItem.material.descricaoCompleta` | solicitacao-de-anulacao-rj |
| `solFornecItem.material.tipoMaterial` | solicitacao-de-anulacao-rj |
| `solFornecItem.numero` | relacao-de-anulacao-de-solicitacoes-de-fornecimento, saldo-da-contratacao-rj, solicitacao-de-anulacao-rj |
| `solFornecItem.quantidade` | solicitacao-de-anulacao-rj |
| `solFornecItem.solicitacaoFornecimento.aditivo.sequencial` | saldo-da-contratacao-rj |
| `solFornecItem.solicitacaoFornecimento.ano` | interacao-contabil-anulacao-de-empenho-rj |
| `solFornecItem.solicitacaoFornecimento.contratacao.ano` | saldo-da-contratacao-rj |
| `solFornecItem.solicitacaoFornecimento.contratacao.dataFimVigencia` | saldo-da-contratacao-rj |
| `solFornecItem.solicitacaoFornecimento.contratacao.sequencial` | saldo-da-contratacao-rj |
| `solFornecItem.solicitacaoFornecimento.id` | solicitacao-de-anulacao-rj |
| `solFornecItem.valorTotal` | solicitacao-de-anulacao-rj |
| `solFornecItem.valorUnitario` | solicitacao-de-anulacao-rj |
| `vlAnulado` | nota-de-recebimento-rj, relacao-de-anulacao-de-solicitacoes-de-fornecimento, saldo-da-contratacao-rj, solicitacao-de-anulacao-rj |

## Dados.contratos.v1.comprovantes

Usado em 2 exemplo(s): inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades

| Campo | Visto em |
|---|---|
| `id` | inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |

## Dados.contratos.v1.contratacao

Usado em 2 exemplo(s): comunica-dom-sc, relacao-das-contratacoes-por-organograma

| Campo | Visto em |
|---|---|
| `anexo.chave` | comunica-dom-sc |
| `anexo.extensao` | comunica-dom-sc |
| `anexo.nome` | comunica-dom-sc |
| `contratacao.ano` | relacao-das-contratacoes-por-organograma |
| `contratacao.dataAssinatura` | relacao-das-contratacoes-por-organograma |
| `contratacao.dataFimVigencia` | relacao-das-contratacoes-por-organograma |
| `contratacao.dataInicioVigencia` | relacao-das-contratacoes-por-organograma |
| `contratacao.dataNovaVigenciaFinal` | relacao-das-contratacoes-por-organograma |
| `contratacao.fornecedor.pessoa.nome` | relacao-das-contratacoes-por-organograma |
| `contratacao.id` | relacao-das-contratacoes-por-organograma |
| `contratacao.numeroTermo` | relacao-das-contratacoes-por-organograma |
| `contratacao.processoAdministrativo.numeroProcesso` | relacao-das-contratacoes-por-organograma |
| `contratacao.processoAdministrativo.parametroExercicio.exercicio` | relacao-das-contratacoes-por-organograma |
| `contratacao.sequencial` | relacao-das-contratacoes-por-organograma |
| `contratacao.situacao` | relacao-das-contratacoes-por-organograma |
| `contratacao.tipoInstrumento.classificacao` | relacao-das-contratacoes-por-organograma |
| `contratacao.valorAditivos` | relacao-das-contratacoes-por-organograma |
| `contratacao.valorOriginal` | relacao-das-contratacoes-por-organograma |
| `contratacao.valorSolFornec` | relacao-das-contratacoes-por-organograma |
| `organograma.descricao` | relacao-das-contratacoes-por-organograma |
| `organograma.numero` | relacao-das-contratacoes-por-organograma |
| `texto.aditivo.camposAdicionais.padrao.dados_aditivo_5` | comunica-dom-sc |
| `texto.aditivo.dataAditivo` | comunica-dom-sc |
| `texto.aditivo.dataFinalNova` | comunica-dom-sc |
| `texto.aditivo.fornecedor.pessoa.cpfCnpj` | comunica-dom-sc |
| `texto.aditivo.fornecedor.pessoa.nome` | comunica-dom-sc |
| `texto.aditivo.id` | comunica-dom-sc |
| `texto.aditivo.objeto` | comunica-dom-sc |
| `texto.aditivo.valorAditivo` | comunica-dom-sc |
| `texto.contratacao.camposAdicionais.cod_registro.cod_registrotce` | comunica-dom-sc |
| `texto.titulo` | comunica-dom-sc |
| `urlAnexo` | comunica-dom-sc |

## Dados.contratos.v1.contratacaoEntidadeParticipanteItem

Usado em 1 exemplo(s): relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma

| Campo | Visto em |
|---|---|
| `contratacaoItem.valorUnitarioPercentual` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `despesa.entidade.id` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `despesa.entidade.nome` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `despesa.id` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `despesa.natureza` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `despesa.numeroDespesa` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `despesa.parametroExercicio.exercicio` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `valorTotal` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |

## Dados.contratos.v1.contratacaodespesabloqueio

Usado em 2 exemplo(s): interacao-contabil-empenho, interacao-contabil-empenho-compras-diretas

| Campo | Visto em |
|---|---|
| `situacao` | interacao-contabil-empenho, interacao-contabil-empenho-compras-diretas |

## Dados.contratos.v1.contratacaoentidadeparticipanteitem

Usado em 1 exemplo(s): relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj

| Campo | Visto em |
|---|---|
| `contratacaoItem.contratacao.anoProcesso` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `contratacaoItem.contratacao.numeroProcesso` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `contratacaoItem.numero` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `entidadeParticipante.entidadeParticipante.nome` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `entidadeParticipante.id` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `qtdSolFornec` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `qtdTotal` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `quantidadeAditivada` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `valorAditivado` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `valorTotal` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |

## Dados.contratos.v1.contratacoes

Usado em 38 exemplo(s): acompanhamento-das-contratacoes, acompanhamento-das-contratacoes-e-aditivos, acompanhamento-do-cronograma-contratual, comprovante-de-contrato, comunica-dom-sc, conferencia-contratado-x-financeiro, consumo-medio-de-materiais-contratados, contratacoes-formais-com-saldo ...

| Campo | Visto em |
|---|---|
| `aditivo.contratacao.sequencial` | saldo-da-contratacao-rj |
| `aditivo.dataAditivo` | consumo-medio-de-materiais-contratados, relatorio-de-saldos-das-contratacoes, saldo-de-contratacoes-modelo-ii |
| `aditivo.sequencial` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relatorio-de-verificacao-de-inconsistencias (+2) |
| `aditivo.tipoAditivo.classificacao` | conferencia-contratado-x-financeiro, consumo-medio-de-materiais-contratados, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj (+4) |
| `ano` | acompanhamento-das-contratacoes, acompanhamento-das-contratacoes-e-aditivos, acompanhamento-do-cronograma-contratual, comprovante-de-contrato (+19) |
| `anoProcesso` | comprovante-de-contrato, comunica-dom-sc, contratos-a-vencer, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu (+6) |
| `apostilamento.dataApostilamento` | relatorio-de-saldos-das-contratacoes |
| `apostilamento.sequencial` | relatorio-de-saldos-das-contratacoes, termo-de-apostilamento-do-contrato |
| `apostilamento.tipoApostilamento.classificacao` | relatorio-de-saldos-das-contratacoes |
| `ataRegistroPreco.numeroAta` | acompanhamento-das-contratacoes-e-aditivos |
| `ataRegistroPreco.parametroExercicio.exercicio` | acompanhamento-das-contratacoes-e-aditivos |
| `camposAdicionais.cod_registro.cod_registrotce` | comunica-dom-sc |
| `camposAdicionais.padrao.codigoTipoAtoJuridico` | comprovante-de-contrato |
| `camposAdicionais.padrao.contratacao_5` | comunica-dom-sc |
| `camposAdicionais.padrao.numeroAtoJuridicoTCE` | comprovante-de-contrato |
| `configuracao.processoAdministrativo.id` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relatorio-de-verificacao-de-inconsistencias |
| `configuracao.processoAdministrativo.numeroProcesso` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relatorio-de-verificacao-de-inconsistencias |
| `configuracao.valorUnitario` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relatorio-de-verificacao-de-inconsistencias |
| `contratacao.ano` | acompanhamento-do-cronograma-contratual, conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj (+15) |
| `contratacao.anoAtaRegistroPreco` | solicitacao-de-empenho-por-contratacao-rj |
| `contratacao.anoProcesso` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, contratos-a-vencer (+5) |
| `contratacao.dataAssinatura` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu (+9) |
| `contratacao.dataFimVigencia` | conferencia-contratado-x-financeiro, consumo-medio-de-materiais-contratados, contratos-a-vencer, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu (+5) |
| `contratacao.dataInicioVigencia` | conferencia-contratado-x-financeiro, consumo-medio-de-materiais-contratados, contratos-a-vencer, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu (+2) |
| `contratacao.dataNovaVigenciaFinal` | conferencia-contratado-x-financeiro, contratos-a-vencer, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+3) |
| `contratacao.entidade.bairro` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.entidade.cep` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.entidade.cnpj` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.entidade.complemento` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.entidade.email` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.entidade.endereco` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.entidade.id` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu (+4) |
| `contratacao.entidade.nome` | acompanhamento-do-cronograma-contratual, conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj (+5) |
| `contratacao.entidade.nomeEstado` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.entidade.nomeMunicipio` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.entidade.numero` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.entidade.site` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.entidade.telefone` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.entidadePA.id` | relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.entidadePA.nome` | relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.formaPagamento.descricao` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `contratacao.fornecedor.id` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.fornecedor.pessoa.celular` | solicitacao-de-empenho-por-contratacao-rj |
| `contratacao.fornecedor.pessoa.cpfCnpj` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-de-aditivos-rj, relacao-de-contratos-rj, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma (+5) |
| `contratacao.fornecedor.pessoa.email` | solicitacao-de-empenho-por-contratacao-rj |
| `contratacao.fornecedor.pessoa.id` | contratacoes-formais-com-saldo-rj, solicitacao-de-empenho-por-contratacao-rj |
| `contratacao.fornecedor.pessoa.nome` | acompanhamento-do-cronograma-contratual, contratacoes-formais-com-saldo-rj, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+10) |
| `contratacao.fornecedor.pessoa.telefone` | solicitacao-de-empenho-por-contratacao-rj |
| `contratacao.fundamentoLegal.artigo` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relatorio-de-saldo-por-objeto-rj |
| `contratacao.fundamentoLegal.inciso` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relatorio-de-saldo-por-objeto-rj |
| `contratacao.fundamentoLegal.lei` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `contratacao.fundamentoLegal.texto` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `contratacao.id` | acompanhamento-do-cronograma-contratual, conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj (+13) |
| `contratacao.numeroAtaRegistroPreco` | solicitacao-de-empenho-por-contratacao-rj |
| `contratacao.numeroProcesso` | acompanhamento-do-cronograma-contratual, conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj (+7) |
| `contratacao.numeroTermo` | acompanhamento-do-cronograma-contratual, conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj (+13) |
| `contratacao.objetoContratacao` | contratos-a-vencer, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes-com-empenhos-contratos-x-contabil, relacao-das-contratacoes-contratos (+4) |
| `contratacao.observacao` | solicitacao-de-empenho-por-contratacao-rj |
| `contratacao.origem` | relatorio-de-saldo-por-objeto-rj, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.processoAdministrativo.dataProcesso` | contratacoes-formais-com-saldo-rj |
| `contratacao.processoAdministrativo.descricaoModalidade` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `contratacao.processoAdministrativo.formaEspecial` | contratacoes-formais-com-saldo-rj, relatorio-de-saldos-das-contratacoes |
| `contratacao.processoAdministrativo.formaPagamento.descricao` | solicitacao-de-empenho-por-contratacao-rj |
| `contratacao.processoAdministrativo.fundamentoLegal.artigo` | relatorio-de-saldo-por-objeto-rj |
| `contratacao.processoAdministrativo.fundamentoLegal.inciso` | relatorio-de-saldo-por-objeto-rj |
| `contratacao.processoAdministrativo.id` | contratacoes-formais-com-saldo-rj, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.processoAdministrativo.localEntrega.descricao` | solicitacao-de-empenho-por-contratacao-rj |
| `contratacao.processoAdministrativo.modalidadeLegal` | contratacoes-formais-com-saldo-rj, relatorio-de-saldo-por-objeto-rj |
| `contratacao.processoAdministrativo.numeroProcesso` | contratacoes-formais-com-saldo-rj, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `contratacao.processoAdministrativo.numeroSequencial` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `contratacao.processoAdministrativo.parametroExercicio.exercicio` | contratacoes-formais-com-saldo-rj, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `contratacao.processoAdministrativo.prazoEntrega.descricao` | solicitacao-de-empenho-por-contratacao-rj |
| `contratacao.processoAdministrativo.registroPreco` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `contratacao.sequencial` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, contratos-a-vencer (+13) |
| `contratacao.situacao` | saldo-da-contratacao-rj |
| `contratacao.tipoControleSaldo` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relatorio-de-saldos-das-contratacoes (+3) |
| `contratacao.tipoInstrumento.descricao` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu (+5) |
| `contratacao.tipoInstrumento.exigeTermo` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `contratacao.tipoObjeto.descricao` | relacao-das-contratacoes-com-empenhos-contratos-x-contabil, relacao-das-contratacoes-contratos, relacao-das-contratacoes-rj, relatorio-de-risco-de-fracionamento-de-despesas |
| `contratacao.tipoObjeto.id` | relatorio-de-risco-de-fracionamento-de-despesas |
| `contratacao.tipoObjeto.tipoObjeto` | relatorio-de-saldo-por-objeto-rj |
| `contratacao.valorAditivos` | relatorio-de-risco-de-fracionamento-de-despesas, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `contratacao.valorOriginal` | conferencia-contratado-x-financeiro, relacao-das-contratacoes-com-empenhos-contratos-x-contabil, relacao-das-contratacoes-contratos, relacao-das-contratacoes-rj (+2) |
| `contratacao.valorSolFornec` | relacao-das-contratacoes-com-empenhos-contratos-x-contabil, relacao-das-contratacoes-contratos, relacao-das-contratacoes-rj, relatorio-de-saldos-das-contratacoes (+1) |
| `contratacaoItem.contratacao.ano` | saldo-da-contratacao-rj |
| `contratacaoItem.contratacao.dataAssinatura` | saldo-da-contratacao-rj |
| `contratacaoItem.contratacao.dataFimVigencia` | saldo-da-contratacao-rj |
| `contratacaoItem.contratacao.dataInicioVigencia` | saldo-da-contratacao-rj |
| `contratacaoItem.contratacao.fornecedor.pessoa.cpfCnpj` | saldo-da-contratacao-rj |
| `contratacaoItem.contratacao.fornecedor.pessoa.nome` | saldo-da-contratacao-rj |
| `contratacaoItem.contratacao.numeroTermo` | saldo-da-contratacao-rj |
| `contratacaoItem.contratacao.objetoContratacao` | saldo-da-contratacao-rj |
| `contratacaoItem.contratacao.situacao` | saldo-da-contratacao-rj |
| `contratacaoItem.contratacao.tipoControleSaldo` | saldo-da-contratacao-rj |
| `contratacaoItem.contratacao.tipoInstrumento.descricao` | saldo-da-contratacao-rj |
| `contratacaoItem.especificacao.descricao` | saldo-de-contratacoes-modelo-ii, termo-de-apostilamento-do-contrato |
| `contratacaoItem.especificacao.material.descricao` | termo-de-apostilamento-do-contrato |
| `contratacaoItem.especificacao.unidadeMedida.simbolo` | termo-de-apostilamento-do-contrato |
| `contratacaoItem.material.descricao` | saldo-de-contratacoes-modelo-ii |
| `contratacaoItem.numero` | saldo-da-contratacao-rj, saldo-de-contratacoes-modelo-ii, termo-de-apostilamento-do-contrato |
| `contratacaoItem.valorUnitarioPercentual` | termo-de-apostilamento-do-contrato |
| `dataAditivo` | conferencia-contratado-x-financeiro, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, relacao-de-aditivos-rj (+1) |
| `dataApostilamento` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, termo-de-apostilamento-do-contrato |
| `dataAssinatura` | comprovante-de-contrato, comunica-dom-sc, conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo (+10) |
| `dataFimVigencia` | acompanhamento-das-contratacoes, acompanhamento-das-contratacoes-e-aditivos, comunica-dom-sc, conferencia-contratado-x-financeiro (+11) |
| `dataFinalNova` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, relacao-de-aditivos-rj, relacao-de-contratos-rj |
| `dataFinalResponsabilidade` | contratacoes-formais-com-saldo-rj, listagem-de-contratos-contendo-os-fiscais-de-contrato-rj, relacao-das-contratacoes |
| `dataInicioResponsabilidade` | contratacoes-formais-com-saldo-rj, listagem-de-contratos-contendo-os-fiscais-de-contrato-rj, relacao-das-contratacoes |
| `dataInicioVigencia` | comunica-dom-sc, conferencia-contratado-x-financeiro, contratos-a-vencer, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu (+3) |
| `dataNovaVigenciaFinal` | acompanhamento-das-contratacoes, conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo-rj, contratos-a-vencer (+6) |
| `dataParcela` | acompanhamento-do-cronograma-contratual |
| `dataPublicacao` | interacao-contabil-empenho |
| `dataRescisao` | relacao-das-contratacoes |
| `descricao` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, termo-de-apostilamento-do-contrato |
| `despesa.acao` | nota-de-solicitacao-de-empenho-rj, rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `despesa.descricao` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, nota-de-solicitacao-de-empenho-rj, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `despesa.entidade.id` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `despesa.entidade.nome` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `despesa.funcao` | nota-de-solicitacao-de-empenho-rj, rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `despesa.mascara` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `despesa.mascaraFormatada` | rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `despesa.natureza` | nota-de-solicitacao-de-empenho-rj, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `despesa.numeroDespesa` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, nota-de-solicitacao-de-empenho-rj, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `despesa.organograma` | nota-de-solicitacao-de-empenho-rj, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `despesa.parametroExercicio.exercicio` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `despesa.programa` | nota-de-solicitacao-de-empenho-rj, rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `despesa.recursoContabil.anoConfiguracaoRecurso` | rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `despesa.recursoContabil.descricao` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `despesa.recursoContabil.numero` | nota-de-solicitacao-de-empenho-rj, rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `despesa.recursoContabil.numeroFormatado` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `despesa.subFuncao` | nota-de-solicitacao-de-empenho-rj, rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `destinatarioCovid` | comunica-dom-sc |
| `entidade.bairro` | acompanhamento-das-contratacoes, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+3) |
| `entidade.cep` | acompanhamento-das-contratacoes, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+3) |
| `entidade.cnpj` | acompanhamento-das-contratacoes, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+3) |
| `entidade.complemento` | acompanhamento-das-contratacoes, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+3) |
| `entidade.email` | acompanhamento-das-contratacoes, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+3) |
| `entidade.endereco` | acompanhamento-das-contratacoes, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+3) |
| `entidade.id` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu (+14) |
| `entidade.nome` | acompanhamento-das-contratacoes, acompanhamento-das-contratacoes-e-aditivos, comprovante-de-contrato, conferencia-contratado-x-financeiro (+14) |
| `entidade.nomeEstado` | acompanhamento-das-contratacoes, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-compras-diretas, relacao-das-contratacoes (+4) |
| `entidade.nomeMunicipio` | acompanhamento-das-contratacoes, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+3) |
| `entidade.numero` | acompanhamento-das-contratacoes, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+3) |
| `entidade.sigla` | acompanhamento-das-contratacoes, relatorio-para-publicacao-na-imprensa-oficial-contratos |
| `entidade.site` | acompanhamento-das-contratacoes, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+3) |
| `entidade.telefone` | acompanhamento-das-contratacoes, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+3) |
| `especificacao.codigoEspecificacao` | consumo-medio-de-materiais-contratados, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `especificacao.descricao` | consumo-medio-de-materiais-contratados, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms, saldo-da-contratacao-rj (+2) |
| `especificacao.descricaoCompleta` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `especificacao.id` | consumo-medio-de-materiais-contratados, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `especificacao.material.descricao` | relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `especificacao.material.id` | relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `especificacao.material.unidadeMedida.simbolo` | relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `formaPagamento.descricao` | comprovante-de-contrato, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `fornecedor.pessoa.cpfCnpj` | comprovante-de-contrato, comunica-dom-sc, contratacoes-formais-com-saldo, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu (+4) |
| `fornecedor.pessoa.id` | contratacoes-formais-com-saldo-rj |
| `fornecedor.pessoa.nome` | acompanhamento-das-contratacoes, acompanhamento-das-contratacoes-e-aditivos, comprovante-de-contrato, comunica-dom-sc (+15) |
| `fornecedor.responsavel.pessoa.id` | contratos-a-vencer |
| `fundamentoLegal.ano` | acompanhamento-das-contratacoes, acompanhamento-das-contratacoes-e-aditivos |
| `fundamentoLegal.artigo` | acompanhamento-das-contratacoes, acompanhamento-das-contratacoes-e-aditivos, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `fundamentoLegal.inciso` | acompanhamento-das-contratacoes, acompanhamento-das-contratacoes-e-aditivos, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `fundamentoLegal.lei` | acompanhamento-das-contratacoes, acompanhamento-das-contratacoes-e-aditivos, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `fundamentoLegal.texto` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `id` | acompanhamento-das-contratacoes, acompanhamento-das-contratacoes-e-aditivos, acompanhamento-do-cronograma-contratual, conferencia-contratado-x-financeiro (+17) |
| `marca.descricao` | solicitacao-de-empenho-antes-do-contrato, solicitacao-de-empenho-por-contratacao-rj |
| `material.classe.descricao` | relatorio-de-saldo-por-objeto-rj |
| `material.codigoMaterial` | consumo-medio-de-materiais-contratados, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `material.descricao` | consumo-medio-de-materiais-contratados, contratacoes-formais-com-saldo-rj, relatorio-de-saldos-das-contratacoes, saldo-da-contratacao-rj (+1) |
| `material.descricaoCompleta` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `material.grupo.descricao` | relatorio-de-saldo-por-objeto-rj |
| `material.id` | consumo-medio-de-materiais-contratados, contratacoes-formais-com-saldo-rj, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, relatorio-de-saldos-das-contratacoes (+1) |
| `material.tipoMaterial` | contratacoes-formais-com-saldo-rj |
| `material.unidadeMedida.simbolo` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, saldo-da-contratacao-rj, solicitacao-de-empenho-antes-do-contrato, solicitacao-de-empenho-por-contratacao-rj |
| `motivoRescisao.descricao` | relacao-das-contratacoes |
| `novaDataFinal` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, termo-de-apostilamento-do-contrato |
| `novoFornecedor.responsavel.id` | contratos-a-vencer |
| `nroPublicacao` | interacao-contabil-empenho |
| `numero` | contratacoes-formais-com-saldo-rj, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms (+3) |
| `numeroParcela` | acompanhamento-do-cronograma-contratual |
| `numeroProcesso` | acompanhamento-do-cronograma-contratual, comprovante-de-contrato, comunica-dom-sc, contratos-a-vencer (+10) |
| `numeroTermo` | acompanhamento-das-contratacoes, acompanhamento-das-contratacoes-e-aditivos, acompanhamento-do-cronograma-contratual, comprovante-de-contrato (+16) |
| `objeto` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes |
| `objetoContratacao` | acompanhamento-das-contratacoes-e-aditivos, comprovante-de-contrato, comunica-dom-sc, contratos-a-vencer (+9) |
| `objetoLicitacao.descricao` | relatorio-de-risco-de-fracionamento-de-despesas |
| `objetoLicitacao.id` | relatorio-de-risco-de-fracionamento-de-despesas |
| `observacao` | relacao-das-contratacoes-com-empenhos-contratos-x-contabil, relacao-das-contratacoes-contratos, relacao-das-contratacoes-rj |
| `prazoEntrega.descricao` | comprovante-de-contrato |
| `processoAdministrativo.dataProcesso` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relatorio-de-verificacao-de-inconsistencias |
| `processoAdministrativo.descricaoModalidade` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, listagem-de-contratos-contendo-os-fiscais-de-contrato-rj, relatorio-para-publicacao-na-imprensa-oficial-contratos |
| `processoAdministrativo.fundamentoLegal.ano` | relatorio-para-publicacao-na-imprensa-oficial-contratos |
| `processoAdministrativo.fundamentoLegal.lei` | relatorio-para-publicacao-na-imprensa-oficial-contratos |
| `processoAdministrativo.id` | acompanhamento-das-contratacoes-e-aditivos, comprovante-de-contrato, conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo (+2) |
| `processoAdministrativo.idProcessoAdministrativo` | acompanhamento-das-contratacoes-e-aditivos, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `processoAdministrativo.modalidadeLegal` | contratacoes-formais-com-saldo-rj, controle-de-vencimento-de-contratacoes, listagem-de-contratos-contendo-os-fiscais-de-contrato, listagem-de-contratos-contendo-os-fiscais-de-contrato-rj (+1) |
| `processoAdministrativo.numeroProcesso` | acompanhamento-das-contratacoes-e-aditivos, comprovante-de-contrato, conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo (+3) |
| `processoAdministrativo.numeroSequencial` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, controle-de-vencimento-de-contratacoes, listagem-de-contratos-contendo-os-fiscais-de-contrato, listagem-de-contratos-contendo-os-fiscais-de-contrato-rj (+4) |
| `processoAdministrativo.parametroExercicio.exercicio` | acompanhamento-das-contratacoes-e-aditivos, conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj (+4) |
| `qtdAditivo` | contratacoes-formais-com-saldo-rj, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `qtdSolFornec` | contratacoes-formais-com-saldo-rj, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |
| `qtdeItensPendente` | saldo-de-contratacoes-modelo-ii |
| `quantidade` | conferencia-contratado-x-financeiro, consumo-medio-de-materiais-contratados, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj (+8) |
| `quantidadeTotalAnulada` | relatorio-de-saldos-das-contratacoes |
| `responsavel.id` | relacao-das-contratacoes |
| `responsavel.pessoa.cpfCnpj` | contratacoes-formais-com-saldo-rj |
| `responsavel.pessoa.email` | contratos-a-vencer |
| `responsavel.pessoa.id` | contratos-a-vencer |
| `responsavel.pessoa.nome` | contratacoes-formais-com-saldo-rj, listagem-de-contratos-contendo-os-fiscais-de-contrato, listagem-de-contratos-contendo-os-fiscais-de-contrato-rj, relacao-das-contratacoes |
| `sequencial` | acompanhamento-das-contratacoes-e-aditivos, comprovante-de-contrato, comunica-dom-sc, conferencia-contratado-x-financeiro (+17) |
| `situacao` | comprovante-de-contrato, contratacoes-formais-com-saldo-rj, relacao-das-contratacoes-com-empenhos-contratos-x-contabil, relacao-das-contratacoes-contratos (+1) |
| `solicitacaoFornecimento.contratacao.anoProcesso` | relatorio-de-saldos-das-contratacoes |
| `solicitacaoFornecimento.contratacao.numeroProcesso` | relatorio-de-saldos-das-contratacoes |
| `solicitacaoFornecimento.contratacaoItem.material.descricao` | relatorio-de-saldos-das-contratacoes |
| `solicitacaoFornecimento.contratacaoItem.material.id` | relatorio-de-saldos-das-contratacoes |
| `solicitacaoFornecimento.dataSolicitacao` | conferencia-contratado-x-financeiro |
| `solicitacaoFornecimento.repactuacao` | relatorio-de-saldos-das-contratacoes |
| `solicitacaoFornecimento.situacao` | relatorio-de-saldos-das-contratacoes |
| `solicitacaoFornecimentoRecebimento.dataDefinitiva` | conferencia-contratado-x-financeiro |
| `tipoAditivo.classificacao` | conferencia-contratado-x-financeiro, relacao-de-contratos-rj |
| `tipoAditivo.descricao` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes |
| `tipoAlteracaoApostilamento` | relacao-das-contratacoes |
| `tipoApostilamento.classificacao` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, termo-de-apostilamento-do-contrato |
| `tipoApostilamento.descricao` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, termo-de-apostilamento-do-contrato |
| `tipoInstrumento.classificacao` | controle-de-vencimento-de-contratacoes, relacao-das-contratacoes-com-empenhos-contratos-x-contabil |
| `tipoInstrumento.descricao` | acompanhamento-das-contratacoes, acompanhamento-das-contratacoes-e-aditivos, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj (+2) |
| `tipoInstrumento.exigeTermo` | acompanhamento-das-contratacoes, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes |
| `tipoObjeto.descricao` | acompanhamento-das-contratacoes, listagem-de-contratos-contendo-os-fiscais-de-contrato, listagem-de-contratos-contendo-os-fiscais-de-contrato-rj, relacao-das-contratacoes (+4) |
| `tipoObjeto.id` | listagem-de-contratos-contendo-os-fiscais-de-contrato, listagem-de-contratos-contendo-os-fiscais-de-contrato-rj |
| `tipoObjeto.tipoObjeto` | acompanhamento-das-contratacoes-e-aditivos, comprovante-de-contrato, relacao-das-contratacoes-com-empenhos-contratos-x-contabil, relacao-das-contratacoes-contratos (+1) |
| `tipoPublicacao.classificacao` | interacao-contabil-empenho |
| `tipoPublicacao.descricao` | interacao-contabil-empenho |
| `tipoPublicacao.id` | interacao-contabil-empenho |
| `tipoPublicacaoContrato.classificacao` | interacao-contabil-empenho |
| `tipoPublicacaoContrato.descricao` | interacao-contabil-empenho |
| `tipoRescisao.descricao` | relacao-das-contratacoes |
| `tipoResponsavelContrato.classificacao` | listagem-de-contratos-contendo-os-fiscais-de-contrato |
| `tipoResponsavelContrato.descricao` | contratacoes-formais-com-saldo-rj, listagem-de-contratos-contendo-os-fiscais-de-contrato-rj, relacao-das-contratacoes |
| `valorAditivo` | conferencia-contratado-x-financeiro, contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relacao-das-contratacoes, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+6) |
| `valorAditivos` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+4) |
| `valorAtual` | saldo-de-contratacoes-modelo-ii, termo-de-apostilamento-do-contrato |
| `valorCancelado` | relacao-das-contratacoes |
| `valorDiferencaItem` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu, relatorio-de-saldos-das-contratacoes, saldo-de-contratacoes-modelo-ii |
| `valorEstimado` | contratos-assinados-no-mes-lei-9-555-98-e-in-28-99-do-tcu |
| `valorIndenizado` | relacao-das-contratacoes |
| `valorItem` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relatorio-de-saldos-das-contratacoes (+5) |
| `valorOriginal` | acompanhamento-das-contratacoes, comunica-dom-sc, conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo (+10) |
| `valorParcela` | acompanhamento-do-cronograma-contratual |
| `valorSolFornec` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relacao-das-contratacoes-com-empenhos-contratos-x-contabil (+3) |
| `valorTotal` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relatorio-de-risco-de-fracionamento-de-despesas (+7) |
| `valorTotalAnulado` | conferencia-contratado-x-financeiro, relatorio-de-saldos-das-contratacoes |
| `valorTotalItem` | saldo-de-contratacoes-modelo-ii |
| `valorUnitario` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relatorio-de-verificacao-de-inconsistencias |
| `valorUnitarioOriginal` | contratacoes-formais-com-saldo-rj |
| `valorUnitarioPercentual` | contratacoes-formais-com-saldo-rj, relacao-das-contratacoes-por-organograma, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, relatorio-de-saldos-das-contratacoes (+4) |
| `vlAditivo` | conferencia-contratado-x-financeiro, contratacoes-formais-com-saldo-rj, relacao-das-contratacoes-por-organograma, relatorio-de-saldos-das-contratacoes (+2) |
| `vlSolFornec` | contratacoes-formais-com-saldo-rj, relatorio-de-saldos-das-contratacoes, relatorio-de-saldos-das-contratacoes-por-organograma-pms |

## Dados.contratos.v1.despesas

Usado em 2 exemplo(s): relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, rotina-para-fazer-a-copia-de-despesa-dos-contratos

| Campo | Visto em |
|---|---|
| `id` | rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `mascara` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `numeroDespesa` | rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `organograma` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `parametroExercicio.configOrgan.id` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `parametroExercicio.configOrgan.mascara` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |

## Dados.contratos.v1.empenhos

Usado em 4 exemplo(s): compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, interacao-contabil-empenho, interacao-contabil-empenho-compras-diretas, interacao-contabil-empenho-sem-enviar-id-bloqueio

| Campo | Visto em |
|---|---|
| `anoEmpenho` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, interacao-contabil-empenho |
| `integracaoContabilDados.id` | interacao-contabil-empenho, interacao-contabil-empenho-compras-diretas, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `integracaoContabilDados.idIntegracao` | interacao-contabil-empenho, interacao-contabil-empenho-compras-diretas, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `numeroEmpenho` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, interacao-contabil-empenho |

## Dados.contratos.v1.entidades

Usado em 12 exemplo(s): acompanhamento-das-contratacoes, acompanhamento-do-cronograma-contratual, atestado-de-capacidade-tecnica, inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades, nota-de-recebimento, relacao-das-contratacoes, relatorio-de-risco-de-fracionamento-de-despesas ...

| Campo | Visto em |
|---|---|
| `bairro` | acompanhamento-das-contratacoes, acompanhamento-do-cronograma-contratual, atestado-de-capacidade-tecnica, nota-de-recebimento (+6) |
| `cep` | acompanhamento-das-contratacoes, acompanhamento-do-cronograma-contratual, atestado-de-capacidade-tecnica, nota-de-recebimento (+6) |
| `cnpj` | acompanhamento-das-contratacoes, acompanhamento-do-cronograma-contratual, atestado-de-capacidade-tecnica, nota-de-recebimento (+6) |
| `complemento` | solicitacao-de-anulacao-rj, solicitacao-de-fornecimento-rj-v2 |
| `email` | acompanhamento-das-contratacoes, acompanhamento-do-cronograma-contratual, atestado-de-capacidade-tecnica, nota-de-recebimento (+6) |
| `endereco` | acompanhamento-das-contratacoes, acompanhamento-do-cronograma-contratual, atestado-de-capacidade-tecnica, nota-de-recebimento (+6) |
| `id` | inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `nome` | solicitacao-de-anulacao-rj, solicitacao-de-empenho-antes-do-contrato, solicitacao-de-fornecimento-rj-v2 |
| `nomeEstado` | acompanhamento-das-contratacoes, acompanhamento-do-cronograma-contratual, atestado-de-capacidade-tecnica, nota-de-recebimento (+6) |
| `nomeMunicipio` | acompanhamento-das-contratacoes, acompanhamento-do-cronograma-contratual, atestado-de-capacidade-tecnica, nota-de-recebimento (+6) |
| `numero` | acompanhamento-das-contratacoes, acompanhamento-do-cronograma-contratual, atestado-de-capacidade-tecnica, nota-de-recebimento (+6) |
| `sigla` | solicitacao-de-anulacao-rj, solicitacao-de-fornecimento-rj-v2 |
| `site` | acompanhamento-das-contratacoes, acompanhamento-do-cronograma-contratual, atestado-de-capacidade-tecnica, nota-de-recebimento (+6) |
| `telefone` | acompanhamento-das-contratacoes, acompanhamento-do-cronograma-contratual, atestado-de-capacidade-tecnica, nota-de-recebimento (+6) |

## Dados.contratos.v1.gruposAssinantes

Usado em 6 exemplo(s): acompanhamento-do-cronograma-contratual, nota-de-recebimento, sancoes-administrativas, solicitacao-de-anulacao-rj, solicitacao-de-empenho-antes-do-contrato, solicitacao-de-fornecimento-novo

| Campo | Visto em |
|---|---|
| `responsavel.complementoFuncao` | acompanhamento-do-cronograma-contratual, nota-de-recebimento, sancoes-administrativas, solicitacao-de-empenho-antes-do-contrato (+1) |
| `responsavel.funcao` | acompanhamento-do-cronograma-contratual, nota-de-recebimento, sancoes-administrativas, solicitacao-de-empenho-antes-do-contrato (+1) |
| `responsavel.pessoa.cpfCnpj` | acompanhamento-do-cronograma-contratual, nota-de-recebimento, sancoes-administrativas, solicitacao-de-anulacao-rj (+2) |
| `responsavel.pessoa.nome` | acompanhamento-do-cronograma-contratual, nota-de-recebimento, sancoes-administrativas, solicitacao-de-anulacao-rj (+2) |

## Dados.contratos.v1.integracoesAlmoxarifadoDados

Usado em 2 exemplo(s): interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis

| Campo | Visto em |
|---|---|
| `contratacao.ano` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `contratacao.anoProcesso` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `contratacao.entidadePA.id` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `contratacao.fornecedor.id` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `contratacao.numeroProcesso` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `contratacao.numeroTermo` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `contratacao.objetoContratacao` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `contratacao.origem` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `entidade.id` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `id` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `idAlmoxarifadoDestino` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `idIntegracao` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `recebimento.dataDefinitiva` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `recebimento.dataProvisoria` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `recebimento.id` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `recebimento.numero` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `recebimento.solicitacaoFornecimento.ano` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `recebimento.solicitacaoFornecimento.numero` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `recebimento.solicitacaoFornecimento.organograma.id` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `recebimento.solicitacaoFornecimento.parametroExercicio.exercicio` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |
| `recebimento.valorTotal` | interacao-com-o-almoxarifado-cloud, interacao-com-o-almoxarifado-cloud-apenas-materiais-estocaveis |

## Dados.contratos.v1.integracoesContabeisDados

Usado em 17 exemplo(s): integracao-contabil-rj, interacao-contabil-anulacao-de-empenho, interacao-contabil-anulacao-de-empenho-rj, interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-empenho, interacao-contabil-empenho-compras-diretas, interacao-contabil-empenho-sem-enviar-id-bloqueio ...

| Campo | Visto em |
|---|---|
| `contratacao.ano` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao, interacao-contabil-liquidacao-com-comprovantes (+2) |
| `contratacao.anoProcesso` | nota-de-solicitacao-de-empenho-rj, solicitacao-de-empenho-antes-do-contrato |
| `contratacao.dataAssinatura` | nota-de-solicitacao-de-empenho-rj |
| `contratacao.entidade.id` | solicitacao-de-empenho-antes-do-contrato |
| `contratacao.entidade.nome` | solicitacao-de-empenho-antes-do-contrato |
| `contratacao.entidadePA.cnpj` | interacao-contabil-anulacao-de-empenho, interacao-contabil-anulacao-de-empenho-rj |
| `contratacao.entidadePA.id` | interacao-contabil-anulacao-de-empenho, interacao-contabil-anulacao-de-empenho-rj |
| `contratacao.entidadePA.nome` | interacao-contabil-anulacao-de-empenho, interacao-contabil-anulacao-de-empenho-rj |
| `contratacao.formaPagamento.descricao` | nota-de-solicitacao-de-empenho-rj, solicitacao-de-empenho-antes-do-contrato |
| `contratacao.fornecedor.pessoa.celular` | nota-de-solicitacao-de-empenho-rj |
| `contratacao.fornecedor.pessoa.cpfCnpj` | nota-de-solicitacao-de-empenho-rj |
| `contratacao.fornecedor.pessoa.email` | nota-de-solicitacao-de-empenho-rj |
| `contratacao.fornecedor.pessoa.id` | nota-de-solicitacao-de-empenho-rj |
| `contratacao.fornecedor.pessoa.nome` | nota-de-solicitacao-de-empenho-rj |
| `contratacao.fornecedor.pessoa.telefone` | nota-de-solicitacao-de-empenho-rj |
| `contratacao.id` | nota-de-solicitacao-de-empenho-rj, solicitacao-de-empenho-antes-do-contrato |
| `contratacao.numeroContratoConversao` | interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `contratacao.numeroProcesso` | nota-de-solicitacao-de-empenho-rj, solicitacao-de-empenho-antes-do-contrato |
| `contratacao.numeroTermo` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao, interacao-contabil-liquidacao-com-comprovantes (+2) |
| `contratacao.objetoContratacao` | nota-de-recebimento-rj, nota-de-solicitacao-de-empenho-rj, solicitacao-de-anulacao-rj, solicitacao-de-empenho-antes-do-contrato (+1) |
| `contratacao.observacao` | nota-de-solicitacao-de-empenho-rj, solicitacao-de-empenho-antes-do-contrato |
| `contratacao.origem` | integracao-contabil-rj, interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-empenho-sem-enviar-id-bloqueio (+2) |
| `contratacao.prazoEntrega.descricao` | nota-de-solicitacao-de-empenho-rj, solicitacao-de-empenho-antes-do-contrato |
| `contratacao.processoAdministrativo.descricaoModalidade` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `contratacao.processoAdministrativo.formaPagamento.descricao` | nota-de-solicitacao-de-empenho-rj, solicitacao-de-empenho-antes-do-contrato |
| `contratacao.processoAdministrativo.localEntrega.descricao` | nota-de-solicitacao-de-empenho-rj |
| `contratacao.processoAdministrativo.numeroProcesso` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao, interacao-contabil-liquidacao-com-comprovantes (+1) |
| `contratacao.processoAdministrativo.parametroExercicio.exercicio` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao, interacao-contabil-liquidacao-com-comprovantes (+1) |
| `contratacao.processoAdministrativo.prazoEntrega.descricao` | nota-de-solicitacao-de-empenho-rj, solicitacao-de-empenho-antes-do-contrato |
| `contratacao.processoAdministrativo.registroPreco` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `contratacao.processoAdministrativo.tipoObjeto.descricao` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `contratacao.processoAdministrativo.tipoObjeto.tipoObjeto` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `contratacao.sequencial` | nota-de-solicitacao-de-empenho-rj, solicitacao-de-empenho-antes-do-contrato |
| `contratacao.tipoInstrumento.descricao` | nota-de-solicitacao-de-empenho-rj |
| `contratacao.tipoInstrumento.exigeTermo` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `contratacao.tipoObjeto.descricao` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio, nota-de-solicitacao-de-empenho-rj |
| `contratacao.tipoObjeto.tipoObjeto` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `despesa.descricao` | nota-de-recebimento, nota-de-recebimento-rj, solicitacao-de-anulacao-rj, solicitacao-de-empenho-antes-do-contrato (+2) |
| `despesa.mascara` | nota-de-recebimento, nota-de-recebimento-rj, solicitacao-de-anulacao-rj, solicitacao-de-empenho-antes-do-contrato (+2) |
| `despesa.mascaraFormatada` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj, solicitacao-de-fornecimento-rj-v2 |
| `despesa.numeroDespesa` | nota-de-recebimento, nota-de-recebimento-rj, solicitacao-de-anulacao-rj, solicitacao-de-empenho-antes-do-contrato (+2) |
| `despesa.recursoContabil.descricao` | nota-de-recebimento, nota-de-recebimento-rj, solicitacao-de-anulacao-rj, solicitacao-de-empenho-antes-do-contrato (+2) |
| `despesa.recursoContabil.numero` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `despesa.recursoContabil.numeroFormatado` | nota-de-recebimento, nota-de-recebimento-rj, solicitacao-de-anulacao-rj, solicitacao-de-empenho-antes-do-contrato (+2) |
| `entidade.cnpj` | interacao-contabil-anulacao-de-empenho, interacao-contabil-anulacao-de-empenho-rj |
| `entidade.id` | integracao-contabil-rj, interacao-contabil-empenho, interacao-contabil-empenho-compras-diretas, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `entidade.nome` | interacao-contabil-anulacao-de-empenho, interacao-contabil-anulacao-de-empenho-rj |
| `fornecedor.pessoa.cpfCnpj` | solicitacao-de-empenho-antes-do-contrato |
| `fornecedor.pessoa.id` | solicitacao-de-empenho-antes-do-contrato |
| `fornecedor.pessoa.nome` | solicitacao-de-empenho-antes-do-contrato |
| `id` | nota-de-recebimento, solicitacao-de-empenho-antes-do-contrato, solicitacao-de-fornecimento-novo |
| `idIntegracao` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao, interacao-contabil-liquidacao-com-comprovantes |
| `idIntegracaoBloqueio` | interacao-contabil-empenho, interacao-contabil-empenho-compras-diretas, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `interacaoContabilidade.aditivo.dataAditivo` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `interacaoContabilidade.aditivo.sequencial` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `interacaoContabilidade.aditivo.tipoAditivo.classificacao` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `interacaoContabilidade.aditivo.tipoAditivo.descricao` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `interacaoContabilidade.dataReferencia` | interacao-contabil-anulacao-de-empenho, interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao (+2) |
| `interacaoContabilidade.entidadeEmpenho.cnpj` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao, interacao-contabil-liquidacao-com-comprovantes |
| `interacaoContabilidade.entidadeEmpenho.id` | interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao-com-comprovantes |
| `interacaoContabilidade.entidadeEmpenho.nome` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao, interacao-contabil-liquidacao-com-comprovantes |
| `interacaoContabilidade.fornecedor.pessoa.cpfCnpj` | interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `interacaoContabilidade.observacao` | nota-de-solicitacao-de-empenho-rj |
| `interacaoContabilidade.origem` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao, interacao-contabil-liquidacao-com-comprovantes (+1) |
| `interacaoContabilidade.situacao` | nota-de-solicitacao-de-empenho-rj |
| `interacaoContabilidade.solicitacaoFornecimento.aditivo.dataAditivo` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `interacaoContabilidade.solicitacaoFornecimento.aditivo.sequencial` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `interacaoContabilidade.solicitacaoFornecimento.aditivo.tipoAditivo.classificacao` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `interacaoContabilidade.solicitacaoFornecimento.aditivo.tipoAditivo.descricao` | integracao-contabil-rj, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `interacaoContabilidade.solicitacaoFornecimento.ano` | interacao-contabil-anulacao-de-empenho-rj, interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao (+1) |
| `interacaoContabilidade.solicitacaoFornecimento.dataSolicitacao` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao, interacao-contabil-liquidacao-com-comprovantes |
| `interacaoContabilidade.solicitacaoFornecimento.id` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao, interacao-contabil-liquidacao-com-comprovantes (+1) |
| `interacaoContabilidade.solicitacaoFornecimento.numero` | interacao-contabil-anulacao-de-empenho-rj, interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao (+4) |
| `interacaoContabilidade.solicitacaoFornecimentoAnulacao.motivo` | interacao-contabil-anulacao-de-empenho |
| `interacaoContabilidade.tipoAcao` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao, interacao-contabil-liquidacao-com-comprovantes |
| `interacaoContabilidade.tipoEmpenho` | interacao-contabil-empenho-sem-enviar-id-bloqueio, nota-de-solicitacao-de-empenho-rj |
| `interacaoContabilidade.valorTotalIntegrar` | nota-de-solicitacao-de-empenho-rj |
| `interacaoContratoContabil.anoSubempenho` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao |
| `interacaoContratoContabil.desdobramento` | nota-de-recebimento, nota-de-recebimento-rj, solicitacao-de-anulacao-rj, solicitacao-de-empenho-antes-do-contrato (+2) |
| `interacaoContratoContabil.despesa.acao` | nota-de-solicitacao-de-empenho-rj |
| `interacaoContratoContabil.despesa.descricao` | nota-de-solicitacao-de-empenho-rj |
| `interacaoContratoContabil.despesa.funcao` | nota-de-solicitacao-de-empenho-rj |
| `interacaoContratoContabil.despesa.mascara` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj |
| `interacaoContratoContabil.despesa.natureza` | nota-de-solicitacao-de-empenho-rj |
| `interacaoContratoContabil.despesa.numeroDespesa` | nota-de-solicitacao-de-empenho-rj |
| `interacaoContratoContabil.despesa.organograma` | nota-de-solicitacao-de-empenho-rj |
| `interacaoContratoContabil.despesa.programa` | nota-de-solicitacao-de-empenho-rj |
| `interacaoContratoContabil.despesa.recursoContabil.numero` | nota-de-solicitacao-de-empenho-rj |
| `interacaoContratoContabil.despesa.subFuncao` | nota-de-solicitacao-de-empenho-rj |
| `interacaoContratoContabil.empenhoContabilidade.anoEmpenho` | interacao-contabil-anulacao-de-empenho, interacao-contabil-anulacao-de-empenho-rj, interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes (+8) |
| `interacaoContratoContabil.empenhoContabilidade.id` | interacao-contabil-empenho, interacao-contabil-empenho-compras-diretas, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `interacaoContratoContabil.empenhoContabilidade.integracaoContabilDados.idIntegracao` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao, interacao-contabil-liquidacao-com-comprovantes |
| `interacaoContratoContabil.empenhoContabilidade.numeroEmpenho` | interacao-contabil-anulacao-de-empenho, interacao-contabil-anulacao-de-empenho-rj, interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes (+8) |
| `interacaoContratoContabil.id` | interacao-contabil-empenho, interacao-contabil-empenho-compras-diretas, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `interacaoContratoContabil.idSubempenho` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao |
| `interacaoContratoContabil.interacaoContabilidade.sequencial` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj, solicitacao-de-fornecimento-rj-v2 |
| `interacaoContratoContabil.numeroEmpenho` | interacao-contabil-empenho, interacao-contabil-empenho-compras-diretas, interacao-contabil-empenho-sem-enviar-id-bloqueio |
| `interacaoContratoContabil.numeroSubempenho` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao |
| `interacaoContratoContabil.recebimento.id` | interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao-com-comprovantes |
| `interacaoContratoContabil.saldoDespesa` | solicitacao-de-fornecimento-rj-v2 |
| `interacaoContratoContabil.valorIntegrar` | interacao-contabil-em-liquidacao, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao, interacao-contabil-liquidacao-com-comprovantes (+1) |
| `origemIntegracao` | integracao-contabil-rj, interacao-contabil-empenho, interacao-contabil-empenho-compras-diretas, interacao-contabil-empenho-sem-enviar-id-bloqueio |

## Dados.contratos.v1.integracoesPatrimonioDados

Usado em 1 exemplo(s): interacao-com-o-patrimonio-cloud

| Campo | Visto em |
|---|---|
| `contratacao.anoProcesso` | interacao-com-o-patrimonio-cloud |
| `contratacao.entidadePA.id` | interacao-com-o-patrimonio-cloud |
| `contratacao.fornecedor.id` | interacao-com-o-patrimonio-cloud |
| `contratacao.id` | interacao-com-o-patrimonio-cloud |
| `contratacao.numeroProcesso` | interacao-com-o-patrimonio-cloud |
| `contratacao.origem` | interacao-com-o-patrimonio-cloud |
| `entidade.id` | interacao-com-o-patrimonio-cloud |
| `id` | interacao-com-o-patrimonio-cloud |
| `idIntegracao` | interacao-com-o-patrimonio-cloud |
| `itemRecebimento.quantidade` | interacao-com-o-patrimonio-cloud |
| `itemSolicitacao.especificacao.descricao` | interacao-com-o-patrimonio-cloud |
| `itemSolicitacao.especificacao.material.classe.descricao` | interacao-com-o-patrimonio-cloud |
| `itemSolicitacao.especificacao.material.classe.id` | interacao-com-o-patrimonio-cloud |
| `itemSolicitacao.especificacao.material.grupo.descricao` | interacao-com-o-patrimonio-cloud |
| `itemSolicitacao.valorUnitario` | interacao-com-o-patrimonio-cloud |
| `recebimento.dataDefinitiva` | interacao-com-o-patrimonio-cloud |
| `recebimento.dataProvisoria` | interacao-com-o-patrimonio-cloud |
| `recebimento.entidade.id` | interacao-com-o-patrimonio-cloud |
| `recebimento.entidadeDestinoPatrimonio.id` | interacao-com-o-patrimonio-cloud |
| `recebimento.id` | interacao-com-o-patrimonio-cloud |
| `recebimento.numero` | interacao-com-o-patrimonio-cloud |
| `recebimento.solicitacaoFornecimento.ano` | interacao-com-o-patrimonio-cloud |
| `recebimento.solicitacaoFornecimento.fornecedor.id` | interacao-com-o-patrimonio-cloud |
| `recebimento.solicitacaoFornecimento.id` | interacao-com-o-patrimonio-cloud |
| `recebimento.solicitacaoFornecimento.numero` | interacao-com-o-patrimonio-cloud |
| `recebimento.solicitacaoFornecimento.organograma.id` | interacao-com-o-patrimonio-cloud |

## Dados.contratos.v1.interacoesContabilidade

Usado em 20 exemplo(s): compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, integracao-contabil-rj, interacao-com-o-patrimonio-cloud, interacao-contabil-anulacao-de-empenho, interacao-contabil-anulacao-de-empenho-rj, interacao-contabil-em-liquidacao ...

| Campo | Visto em |
|---|---|
| `aditivo.id` | interacoes-do-contrato |
| `aditivo.sequencial` | interacoes-do-contrato |
| `aditivo.valorAditivo` | interacoes-do-contrato |
| `contratacao.anoProcesso` | interacoes-do-contrato |
| `contratacao.id` | interacoes-do-contrato |
| `contratacao.numeroProcesso` | interacoes-do-contrato |
| `contratacao.sequencial` | interacoes-do-contrato |
| `dataHoraAlteracao` | interacoes-do-contrato |
| `dataReferencia` | interacoes-do-contrato |
| `despesa.naturezaFormatada` | relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `despesa.numeroDespesa` | relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `despesa.recursoContabil.numero` | relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `despesa.recursoContabil.numeroFormatado` | relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `empenhoContabilidade.anoEmpenho` | contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, interacao-com-o-patrimonio-cloud, relacao-de-solicitacoes-de-fornecimento-empenhadas (+1) |
| `empenhoContabilidade.entidade.id` | contratacoes-formais-com-saldo |
| `empenhoContabilidade.id` | contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj |
| `empenhoContabilidade.integracaoContabilDados.despesa.natureza` | relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `empenhoContabilidade.integracaoContabilDados.despesa.naturezaFormatada` | relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `empenhoContabilidade.integracaoContabilDados.interacaoContratoContabil.despesa.natureza` | relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `empenhoContabilidade.numeroEmpenho` | contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, interacao-com-o-patrimonio-cloud |
| `empenhoContabilidade.valorEmpenho` | contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `entidade.id` | relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `entidade.nome` | interacoes-do-contrato, relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `fornecedor.pessoa.cpfCnpj` | interacoes-do-contrato |
| `fornecedor.pessoa.id` | interacoes-do-contrato |
| `fornecedor.pessoa.nome` | interacoes-do-contrato |
| `id` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, interacao-com-o-patrimonio-cloud, interacoes-do-contrato, nota-de-recebimento (+4) |
| `interacaoContabilidade.contratacao.ano` | relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `interacaoContabilidade.contratacao.anoProcesso` | contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `interacaoContabilidade.contratacao.numeroProcesso` | contratacoes-formais-com-saldo, contratacoes-formais-com-saldo-rj, relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `interacaoContabilidade.contratacao.numeroTermo` | relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `interacaoContabilidade.contratacao.sequencial` | relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `interacaoContabilidade.dataReferencia` | relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `interacaoContabilidade.fornecedor.id` | relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `interacaoContabilidade.fornecedor.pessoa.cpfCnpj` | relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `interacaoContabilidade.fornecedor.pessoa.id` | relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `interacaoContabilidade.fornecedor.pessoa.nome` | contratacoes-formais-com-saldo, relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `interacaoContabilidade.situacao` | relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `interacaoContabilidade.solicitacaoFornecimento.dataSolicitacao` | relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `interacaoContabilidade.solicitacaoFornecimento.nomeSolicitante` | relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `interacaoContabilidade.solicitacaoFornecimento.numero` | relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `numeroEmpenho` | relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `numeroRecurso` | relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `observacao` | interacoes-do-contrato |
| `origem` | interacao-contabil-empenho, interacao-contabil-empenho-compras-diretas, interacao-contabil-empenho-sem-enviar-id-bloqueio, interacoes-do-contrato |
| `recebimento.solicitacaoFornecimento.id` | interacao-com-o-patrimonio-cloud |
| `sequencial` | interacoes-do-contrato |
| `situacao` | interacoes-do-contrato, relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `solicitacaoFornecimento.dataSolicitacao` | interacoes-do-contrato |
| `solicitacaoFornecimento.numero` | interacoes-do-contrato |
| `solicitacaoFornecimento.vlTotalSolFornec` | interacoes-do-contrato |
| `tipoAcao` | integracao-contabil-rj, interacao-contabil-anulacao-de-empenho, interacao-contabil-anulacao-de-empenho-rj, interacao-contabil-em-liquidacao (+7) |
| `valorIntegrar` | relacao-de-solicitacoes-de-fornecimento-empenhadas, relacao-de-solicitacoes-de-fornecimento-empenhadas-rj |
| `valorTotalIntegrar` | interacoes-do-contrato |

## Dados.contratos.v1.organogramas

Usado em 1 exemplo(s): relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma

| Campo | Visto em |
|---|---|
| `descricao` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `numero` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |

## Dados.contratos.v1.parametrosExercicios

Usado em 1 exemplo(s): rotina-para-fazer-a-copia-de-despesa-dos-contratos

| Campo | Visto em |
|---|---|
| `exercicio` | rotina-para-fazer-a-copia-de-despesa-dos-contratos |
| `id` | rotina-para-fazer-a-copia-de-despesa-dos-contratos |

## Dados.contratos.v1.pessoas

Usado em 6 exemplo(s): contratos-a-vencer, nota-de-recebimento-rj, nota-de-solicitacao-de-empenho-rj, solicitacao-de-anulacao-rj, solicitacao-de-empenho-por-contratacao-rj, solicitacao-de-fornecimento-rj-v2

| Campo | Visto em |
|---|---|
| `bairro.nome` | nota-de-recebimento-rj, nota-de-solicitacao-de-empenho-rj, solicitacao-de-anulacao-rj, solicitacao-de-empenho-por-contratacao-rj (+1) |
| `cep` | nota-de-recebimento-rj, nota-de-solicitacao-de-empenho-rj, solicitacao-de-anulacao-rj, solicitacao-de-empenho-por-contratacao-rj (+1) |
| `complemento` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj, solicitacao-de-fornecimento-rj-v2 |
| `descricao` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj, solicitacao-de-fornecimento-rj-v2 |
| `email` | contratos-a-vencer, solicitacao-de-anulacao-rj |
| `logradouro.nome` | nota-de-recebimento-rj, nota-de-solicitacao-de-empenho-rj, solicitacao-de-anulacao-rj, solicitacao-de-empenho-por-contratacao-rj (+1) |
| `logradouro.tipoLogradouro.abreviatura` | nota-de-solicitacao-de-empenho-rj, solicitacao-de-empenho-por-contratacao-rj |
| `municipio.estado.uf` | nota-de-recebimento-rj, nota-de-solicitacao-de-empenho-rj, solicitacao-de-anulacao-rj, solicitacao-de-empenho-por-contratacao-rj (+1) |
| `municipio.nome` | nota-de-recebimento-rj, nota-de-solicitacao-de-empenho-rj, solicitacao-de-anulacao-rj, solicitacao-de-empenho-por-contratacao-rj (+1) |
| `numero` | nota-de-recebimento-rj, nota-de-solicitacao-de-empenho-rj, solicitacao-de-anulacao-rj, solicitacao-de-empenho-por-contratacao-rj (+1) |
| `pessoa.cpfCnpj` | contratos-a-vencer |
| `pessoa.id` | contratos-a-vencer |
| `pessoa.inscricaoMunicipal` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj, solicitacao-de-fornecimento-rj-v2 |
| `pessoa.pessoaJuridica.inscricaoEstadual` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj, solicitacao-de-fornecimento-rj-v2 |
| `pessoa.tipo` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj, solicitacao-de-fornecimento-rj-v2 |

## Dados.contratos.v1.pessoascontasbancarias

Usado em 2 exemplo(s): nota-de-recebimento-rj, solicitacao-de-anulacao-rj

| Campo | Visto em |
|---|---|
| `agencia.digitoAgencia` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj |
| `agencia.nome` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj |
| `agencia.numeroAgencia` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj |
| `digito` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj |
| `id` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj |
| `numero` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj |

## Dados.contratos.v1.saldoitemcontratoorganograma

Usado em 3 exemplo(s): controle-de-saldo-por-organograma, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, relatorio-de-saldos-das-contratacoes

| Campo | Visto em |
|---|---|
| `contratacaoItem.contratacao.anoProcesso` | controle-de-saldo-por-organograma |
| `contratacaoItem.contratacao.dataAssinatura` | controle-de-saldo-por-organograma |
| `contratacaoItem.contratacao.entidade.id` | controle-de-saldo-por-organograma |
| `contratacaoItem.contratacao.entidade.nome` | controle-de-saldo-por-organograma |
| `contratacaoItem.contratacao.fornecedor.id` | controle-de-saldo-por-organograma |
| `contratacaoItem.contratacao.fornecedor.pessoa.cpfCnpj` | controle-de-saldo-por-organograma |
| `contratacaoItem.contratacao.fornecedor.pessoa.id` | controle-de-saldo-por-organograma |
| `contratacaoItem.contratacao.fornecedor.pessoa.nome` | controle-de-saldo-por-organograma |
| `contratacaoItem.contratacao.fornecedor.pessoa.pessoaFisica.id` | controle-de-saldo-por-organograma |
| `contratacaoItem.contratacao.numeroProcesso` | controle-de-saldo-por-organograma |
| `contratacaoItem.contratacao.processoAdministrativo.dataProcesso` | controle-de-saldo-por-organograma |
| `contratacaoItem.contratacao.processoAdministrativo.id` | controle-de-saldo-por-organograma |
| `contratacaoItem.contratacao.processoAdministrativo.numeroProcesso` | controle-de-saldo-por-organograma |
| `contratacaoItem.contratacao.sequencial` | controle-de-saldo-por-organograma |
| `contratacaoItem.material.codigoMaterial` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `contratacaoItem.material.descricao` | controle-de-saldo-por-organograma, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `contratacaoItem.material.id` | controle-de-saldo-por-organograma |
| `contratacaoItem.numero` | controle-de-saldo-por-organograma, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `contratacaoItem.qtdSolFornec` | controle-de-saldo-por-organograma |
| `contratacaoItem.quantidade` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `contratacaoItem.valorTotal` | controle-de-saldo-por-organograma, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `contratacaoItem.valorUnitarioPercentual` | controle-de-saldo-por-organograma, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `contratacaoItem.vlSolFornec` | controle-de-saldo-por-organograma |
| `id` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, relatorio-de-saldos-das-contratacoes |
| `organograma.configuracao.mascara` | relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, relatorio-de-saldos-das-contratacoes |
| `organograma.descricao` | controle-de-saldo-por-organograma, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, relatorio-de-saldos-das-contratacoes |
| `organograma.id` | relatorio-de-saldos-das-contratacoes |
| `organograma.nivel` | controle-de-saldo-por-organograma |
| `organograma.numero` | controle-de-saldo-por-organograma, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, relatorio-de-saldos-das-contratacoes |
| `qtdAditivoSupressao` | relatorio-de-saldos-das-contratacoes |
| `quantidade` | controle-de-saldo-por-organograma, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma, relatorio-de-saldos-das-contratacoes |
| `quantidadeAditivada` | relatorio-de-saldos-das-contratacoes |
| `quantidadeSolicitada` | controle-de-saldo-por-organograma |

## Dados.contratos.v1.solicitacaoFornecimentoDespesa

Usado em 2 exemplo(s): interacao-contabil-empenho, solicitacao-de-fornecimento-rj-v2

| Campo | Visto em |
|---|---|
| `id` | solicitacao-de-fornecimento-rj-v2 |
| `situacao` | interacao-contabil-empenho, solicitacao-de-fornecimento-rj-v2 |
| `valorBloqueio` | solicitacao-de-fornecimento-rj-v2 |
| `valorTotalDesbloqueado` | solicitacao-de-fornecimento-rj-v2 |

## Dados.contratos.v1.solicitacaofornecimento

Usado em 1 exemplo(s): interacao-contabil-liquidacao-com-comprovantes

| Campo | Visto em |
|---|---|
| `anexo.nome` | interacao-contabil-liquidacao-com-comprovantes |
| `anexo.tamanho` | interacao-contabil-liquidacao-com-comprovantes |
| `urlAnexo` | interacao-contabil-liquidacao-com-comprovantes |

## Dados.contratos.v1.solicitacoesFornecimento

Usado em 21 exemplo(s): alimentar-recebimento-de-solicitacoes-de-fornecimento-conforme-saldo, atestado-de-capacidade-tecnica, compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, consumo-medio-de-materiais-contratados, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao-com-comprovantes, listagem-das-sfs-nao-enviadas-para-interacao-contabil, nota-de-recebimento ...

| Campo | Visto em |
|---|---|
| `aditivo.dataAditivo` | solicitacao-de-anulacao-rj |
| `aditivo.dataFinalNova` | solicitacao-de-anulacao-rj |
| `aditivo.sequencial` | solicitacao-de-anulacao-rj |
| `ano` | solicitacao-de-anulacao-rj |
| `comprovante.codigoValidacao` | atestado-de-capacidade-tecnica |
| `comprovante.dataEmissao` | interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao-com-comprovantes, nota-de-recebimento, nota-de-recebimento-rj |
| `comprovante.fornecedor.pessoa.cpfCnpj` | interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao-com-comprovantes |
| `comprovante.numeroComprovante` | atestado-de-capacidade-tecnica, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao-com-comprovantes, nota-de-recebimento (+1) |
| `comprovante.serie` | atestado-de-capacidade-tecnica |
| `comprovante.tipoComprovante.descricao` | interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao-com-comprovantes, nota-de-recebimento |
| `comprovante.tipoComprovante.tipo` | interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao-com-comprovantes |
| `comprovante.valorLiquido` | nota-de-recebimento |
| `contratacao.ano` | listagem-das-sfs-nao-enviadas-para-interacao-contabil, relacao-de-contratos-rj, solicitacao-de-anulacao-rj |
| `contratacao.anoProcesso` | listagem-das-sfs-nao-enviadas-para-interacao-contabil, solicitacao-de-anulacao-rj |
| `contratacao.camposAdicionais.SEI.numero_SEI` | solicitacao-de-anulacao-rj |
| `contratacao.dataAssinatura` | relacao-de-contratos-rj, solicitacao-de-anulacao-rj |
| `contratacao.dataFimVigencia` | solicitacao-de-anulacao-rj |
| `contratacao.entidade.id` | relacao-de-contratos-rj |
| `contratacao.fornecedor.pessoa.cpfCnpj` | relacao-de-contratos-rj |
| `contratacao.fornecedor.pessoa.nome` | listagem-das-sfs-nao-enviadas-para-interacao-contabil, relacao-de-contratos-rj |
| `contratacao.id` | alimentar-recebimento-de-solicitacoes-de-fornecimento-conforme-saldo, relatorio-de-saldos-das-contratacoes-por-organograma-pms, solicitacao-de-anulacao-rj |
| `contratacao.numeroProcesso` | listagem-das-sfs-nao-enviadas-para-interacao-contabil |
| `contratacao.numeroTermo` | listagem-das-sfs-nao-enviadas-para-interacao-contabil, solicitacao-de-anulacao-rj |
| `contratacao.processoAdministrativo.dataProcesso` | solicitacao-de-anulacao-rj |
| `contratacao.sequencial` | listagem-das-sfs-nao-enviadas-para-interacao-contabil, relacao-de-contratos-rj, solicitacao-de-anulacao-rj |
| `contratacao.tipoInstrumento.descricao` | relacao-de-contratos-rj |
| `contratacaoItem.contratacao.ano` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `contratacaoItem.contratacao.anoProcesso` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `contratacaoItem.contratacao.dataAssinatura` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `contratacaoItem.contratacao.entidade.id` | solicitacao-de-fornecimento-novo |
| `contratacaoItem.contratacao.entidade.nome` | solicitacao-de-fornecimento-novo |
| `contratacaoItem.contratacao.id` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `contratacaoItem.contratacao.numeroProcesso` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `contratacaoItem.contratacao.numeroTermo` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `contratacaoItem.contratacao.processoAdministrativo.id` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `contratacaoItem.contratacao.processoAdministrativo.idProcessoAdministrativo` | atestado-de-capacidade-tecnica |
| `contratacaoItem.contratacao.sequencial` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `contratacaoItem.id` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `contratacaoItem.marca.descricao` | atestado-de-capacidade-tecnica, nota-de-solicitacao-de-empenho-rj, solicitacao-de-anulacao-rj, solicitacao-de-fornecimento-novo (+1) |
| `contratacaoItem.numero` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `dataAnulacao` | relacao-de-anulacao-de-solicitacoes-de-fornecimento |
| `dataAutorizacaoRejeicao` | solicitacao-de-anulacao-rj |
| `dataDefinitiva` | nota-de-recebimento-rj |
| `dataSolicitacao` | alimentar-recebimento-de-solicitacoes-de-fornecimento-conforme-saldo, listagem-das-sfs-nao-enviadas-para-interacao-contabil, solicitacao-de-anulacao-rj |
| `desconto` | nota-de-recebimento |
| `entidade.bairro` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `entidade.cep` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `entidade.cnpj` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `entidade.complemento` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `entidade.email` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `entidade.endereco` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `entidade.id` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-anulacao-rj, solicitacao-de-fornecimento-novo, solicitacao-de-fornecimento-rj-v2 |
| `entidade.nome` | atestado-de-capacidade-tecnica, listagem-das-sfs-nao-enviadas-para-interacao-contabil, nota-de-recebimento-rj, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj (+3) |
| `entidade.nomeEstado` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `entidade.nomeMunicipio` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `entidade.numero` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `entidade.site` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `entidade.telefone` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `especificacao.codigoEspecificacao` | solicitacao-de-fornecimento-rj-v2 |
| `especificacao.descricao` | nota-de-solicitacao-de-empenho-rj, solicitacao-de-anulacao-rj |
| `especificacao.descricaoCompleta` | atestado-de-capacidade-tecnica, solicitacao-de-fornecimento-novo, solicitacao-de-fornecimento-rj-v2 |
| `especificacao.id` | consumo-medio-de-materiais-contratados, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `especificacao.unidadeMedida.simbolo` | solicitacao-de-anulacao-rj, solicitacao-de-fornecimento-rj-v2 |
| `formaPagamento.descricao` | solicitacao-de-anulacao-rj |
| `fornecedor.pessoa.cpfCnpj` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, solicitacao-de-anulacao-rj |
| `fornecedor.pessoa.id` | solicitacao-de-anulacao-rj |
| `fornecedor.pessoa.inscricaoMunicipal` | solicitacao-de-anulacao-rj |
| `fornecedor.pessoa.nome` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, solicitacao-de-anulacao-rj |
| `id` | alimentar-recebimento-de-solicitacoes-de-fornecimento-conforme-saldo, atestado-de-capacidade-tecnica, compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, consumo-medio-de-materiais-contratados (+9) |
| `localEntrega.descricao` | solicitacao-de-anulacao-rj |
| `marca.descricao` | nota-de-solicitacao-de-empenho-rj |
| `material.codigoMaterial` | solicitacao-de-fornecimento-rj-v2 |
| `material.descricao` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, nota-de-solicitacao-de-empenho-rj, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `material.descricaoCompleta` | atestado-de-capacidade-tecnica, solicitacao-de-anulacao-rj, solicitacao-de-fornecimento-rj-v2 |
| `material.id` | atestado-de-capacidade-tecnica, consumo-medio-de-materiais-contratados, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `material.tipoMaterial` | solicitacao-de-anulacao-rj, solicitacao-de-fornecimento-rj-v2 |
| `material.unidadeMedida.simbolo` | nota-de-solicitacao-de-empenho-rj, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `motivo` | relacao-de-anulacao-de-solicitacoes-de-fornecimento |
| `numero` | alimentar-recebimento-de-solicitacoes-de-fornecimento-conforme-saldo, atestado-de-capacidade-tecnica, listagem-das-sfs-nao-enviadas-para-interacao-contabil, nota-de-recebimento-rj (+6) |
| `observacao` | nota-de-recebimento-rj, solicitacao-de-anulacao-rj |
| `organograma.configuracao.dataHoraCriacao` | relacao-das-compras-diretas |
| `organograma.descricao` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, relacao-das-compras-diretas, relatorio-de-saldos-das-contratacoes-por-organograma-pms, solicitacao-de-anulacao-rj |
| `organograma.numero` | relacao-das-compras-diretas, relatorio-de-saldos-das-contratacoes-por-organograma-pms, solicitacao-de-anulacao-rj |
| `parametroExercicio.exercicio` | alimentar-recebimento-de-solicitacoes-de-fornecimento-conforme-saldo, solicitacao-de-anulacao-rj |
| `prazoEntrega.descricao` | solicitacao-de-anulacao-rj |
| `processoAdministrativo.descricaoModalidade` | solicitacao-de-anulacao-rj |
| `processoAdministrativo.idProcessoAdministrativo` | solicitacao-de-anulacao-rj |
| `processoAdministrativo.numeroProcesso` | solicitacao-de-anulacao-rj |
| `processoAdministrativo.objeto` | solicitacao-de-anulacao-rj |
| `processoAdministrativo.parametroExercicio.exercicio` | solicitacao-de-anulacao-rj |
| `quantidade` | atestado-de-capacidade-tecnica, compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, consumo-medio-de-materiais-contratados, nota-de-recebimento (+9) |
| `quantidadeTotalAnulada` | solicitacao-de-fornecimento-novo |
| `quantidadeTotalComAnulacao` | nota-de-recebimento |
| `quantidadeTotalRecebimento` | atestado-de-capacidade-tecnica, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `responsavelAutorizacaoRejeicao.pessoa.nome` | solicitacao-de-anulacao-rj |
| `saldoDespesa` | solicitacao-de-fornecimento-rj-v2 |
| `situacao` | solicitacao-de-anulacao-rj |
| `solicitacaoFornecimento.aditivo.dataAditivo` | solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.aditivo.dataFinalNova` | nota-de-recebimento-rj, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.aditivo.sequencial` | nota-de-recebimento-rj, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, saldo-da-contratacao-rj, solicitacao-de-fornecimento-novo (+1) |
| `solicitacaoFornecimento.aditivo.valorAditivo` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `solicitacaoFornecimento.aditivo.valorParcela` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `solicitacaoFornecimento.ano` | atestado-de-capacidade-tecnica, nota-de-recebimento-rj, solicitacao-de-fornecimento-novo, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.contratacao.ano` | atestado-de-capacidade-tecnica, nota-de-recebimento-rj, relacao-de-anulacao-de-solicitacoes-de-fornecimento, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj (+3) |
| `solicitacaoFornecimento.contratacao.anoProcesso` | nota-de-recebimento-rj, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.contratacao.ataRegistroPreco.dataAta` | solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.contratacao.ataRegistroPreco.numeroAta` | solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.contratacao.camposAdicionais.SEI.numero_SEI` | nota-de-recebimento-rj |
| `solicitacaoFornecimento.contratacao.dataAssinatura` | nota-de-recebimento-rj, solicitacao-de-fornecimento-novo, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.contratacao.dataFimVigencia` | nota-de-recebimento-rj, saldo-da-contratacao-rj, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.contratacao.formaPagamento.descricao` | solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.contratacao.fornecedor.id` | atestado-de-capacidade-tecnica, solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.contratacao.fornecedor.pessoa.cpfCnpj` | atestado-de-capacidade-tecnica |
| `solicitacaoFornecimento.contratacao.fornecedor.pessoa.nome` | atestado-de-capacidade-tecnica, relacao-de-anulacao-de-solicitacoes-de-fornecimento, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `solicitacaoFornecimento.contratacao.id` | atestado-de-capacidade-tecnica, nota-de-recebimento-rj, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.contratacao.numeroProcesso` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.contratacao.numeroTermo` | atestado-de-capacidade-tecnica, nota-de-recebimento-rj, relacao-de-anulacao-de-solicitacoes-de-fornecimento, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj (+2) |
| `solicitacaoFornecimento.contratacao.objetoContratacao` | solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.contratacao.processoAdministrativo.descricaoModalidade` | atestado-de-capacidade-tecnica, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `solicitacaoFornecimento.contratacao.processoAdministrativo.id` | solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.contratacao.processoAdministrativo.idProcessoAdministrativo` | atestado-de-capacidade-tecnica, solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.contratacao.processoAdministrativo.modalidadeLegal` | atestado-de-capacidade-tecnica |
| `solicitacaoFornecimento.contratacao.processoAdministrativo.tipoContratacao` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `solicitacaoFornecimento.contratacao.sequencial` | nota-de-recebimento-rj, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, saldo-da-contratacao-rj, solicitacao-de-fornecimento-novo (+1) |
| `solicitacaoFornecimento.contratacao.tipoInstrumento.classificacao` | solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.contratacaoItem.contratacao.processoAdministrativo.id` | atestado-de-capacidade-tecnica |
| `solicitacaoFornecimento.dataAutorizacaoRejeicao` | solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.dataSolicitacao` | consumo-medio-de-materiais-contratados, relacao-de-anulacao-de-solicitacoes-de-fornecimento, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo (+1) |
| `solicitacaoFornecimento.entidade.nome` | solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.formaPagamento.descricao` | solicitacao-de-fornecimento-novo, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.fornecedor.pessoa.cpfCnpj` | nota-de-recebimento-rj, solicitacao-de-fornecimento-novo, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.fornecedor.pessoa.id` | nota-de-recebimento-rj, solicitacao-de-fornecimento-novo, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.fornecedor.pessoa.inscricaoMunicipal` | nota-de-recebimento-rj, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.fornecedor.pessoa.nome` | nota-de-recebimento-rj, solicitacao-de-fornecimento-novo, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.fornecedor.pessoa.tipo` | solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.id` | atestado-de-capacidade-tecnica, consumo-medio-de-materiais-contratados, nota-de-recebimento-rj, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj (+2) |
| `solicitacaoFornecimento.localEntrega.descricao` | solicitacao-de-fornecimento-novo, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.numero` | atestado-de-capacidade-tecnica, nota-de-recebimento-rj, relacao-de-anulacao-de-solicitacoes-de-fornecimento, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj (+3) |
| `solicitacaoFornecimento.observacao` | solicitacao-de-fornecimento-novo, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.organograma.descricao` | nota-de-recebimento-rj, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.organograma.id` | relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `solicitacaoFornecimento.organograma.numero` | nota-de-recebimento-rj, solicitacao-de-fornecimento-novo, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.parametroExercicio.exercicio` | atestado-de-capacidade-tecnica, nota-de-recebimento-rj, relacao-de-anulacao-de-solicitacoes-de-fornecimento, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.prazoEntrega.descricao` | solicitacao-de-fornecimento-novo, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.processoAdministrativo.descricaoModalidade` | nota-de-recebimento-rj, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.processoAdministrativo.idProcessoAdministrativo` | atestado-de-capacidade-tecnica |
| `solicitacaoFornecimento.processoAdministrativo.numeroProcesso` | atestado-de-capacidade-tecnica, nota-de-recebimento-rj, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.processoAdministrativo.objeto` | nota-de-recebimento-rj, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.processoAdministrativo.parametroExercicio.exercicio` | atestado-de-capacidade-tecnica, nota-de-recebimento-rj, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimento.repactuacao` | solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.responsavelAutorizacaoRejeicao.pessoa.nome` | solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.situacao` | solicitacao-de-fornecimento-novo |
| `solicitacaoFornecimento.vlTotalSolFornec` | nota-de-recebimento-rj, relacao-das-compras-diretas, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-rj-v2 |
| `solicitacaoFornecimentoItem.contratacaoItem.marca.descricao` | nota-de-recebimento-rj |
| `solicitacaoFornecimentoItem.entidade.bairro` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.entidade.cep` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.entidade.cnpj` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.entidade.complemento` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.entidade.email` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.entidade.endereco` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.entidade.id` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.entidade.nome` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.entidade.nomeEstado` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.entidade.nomeMunicipio` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.entidade.numero` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.entidade.site` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.entidade.telefone` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.especificacao.codigoEspecificacao` | nota-de-recebimento-rj |
| `solicitacaoFornecimentoItem.especificacao.descricaoCompleta` | nota-de-recebimento, nota-de-recebimento-rj |
| `solicitacaoFornecimentoItem.especificacao.id` | consumo-medio-de-materiais-contratados |
| `solicitacaoFornecimentoItem.especificacao.unidadeMedida.simbolo` | nota-de-recebimento-rj |
| `solicitacaoFornecimentoItem.id` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.material.codigoMaterial` | nota-de-recebimento-rj |
| `solicitacaoFornecimentoItem.material.descricao` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.material.descricaoCompleta` | nota-de-recebimento-rj |
| `solicitacaoFornecimentoItem.material.id` | consumo-medio-de-materiais-contratados |
| `solicitacaoFornecimentoItem.material.tipoMaterial` | nota-de-recebimento-rj |
| `solicitacaoFornecimentoItem.material.unidadeMedida.simbolo` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.numero` | nota-de-recebimento, nota-de-recebimento-rj, saldo-da-contratacao-rj |
| `solicitacaoFornecimentoItem.quantidade` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.quantidadeTotalAnulada` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.aditivo.dataAditivo` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.aditivo.sequencial` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.ano` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacao.ano` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacao.anoProcesso` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacao.ataRegistroPreco.dataAta` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacao.ataRegistroPreco.numeroAta` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacao.dataAssinatura` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacao.formaPagamento.descricao` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacao.fornecedor.id` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacao.numeroProcesso` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacao.numeroTermo` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacao.objetoContratacao` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacao.processoAdministrativo.id` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacao.processoAdministrativo.idProcessoAdministrativo` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacao.sequencial` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacaoItem.contratacao.entidade.nome` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.contratacaoItem.marca.descricao` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.dataAutorizacaoRejeicao` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.dataSolicitacao` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.formaPagamento.descricao` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.fornecedor.id` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.fornecedor.optanteSimples` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.fornecedor.porteEmpresa` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.fornecedor.situacao` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.localEntrega.descricao` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.numero` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.observacao` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.organograma.descricao` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.organograma.numero` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.prazoEntrega.descricao` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.repactuacao` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.solicitacaoFornecimento.situacao` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.valorTotal` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.valorTotalAnulado` | nota-de-recebimento |
| `solicitacaoFornecimentoItem.valorUnitario` | nota-de-recebimento, nota-de-recebimento-rj, relacao-dos-itens-do-contrato-e-saldo-pendente-por-despesa-e-organograma |
| `solicitacaoFornecimentoRecebimento.dataDefinitiva` | consumo-medio-de-materiais-contratados |
| `solicitacaoFornecimentoRecebimento.id` | atestado-de-capacidade-tecnica, nota-de-recebimento |
| `solicitacaoFornecimentoRecebimento.numero` | nota-de-recebimento |
| `solicitacaoFornecimentoRecebimento.observacao` | nota-de-recebimento |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.aditivo.sequencial` | saldo-da-contratacao-rj |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.ano` | saldo-da-contratacao-rj |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.dataFimVigencia` | saldo-da-contratacao-rj |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.sequencial` | saldo-da-contratacao-rj |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.fornecedor.pessoa.cpfCnpj` | nota-de-recebimento |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.fornecedor.pessoa.id` | nota-de-recebimento |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.fornecedor.pessoa.nome` | nota-de-recebimento |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.id` | atestado-de-capacidade-tecnica, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao-com-comprovantes, nota-de-recebimento |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.numero` | saldo-da-contratacao-rj |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.organograma.numero` | relatorio-de-saldos-das-contratacoes |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.repactuacao` | relatorio-de-saldos-das-contratacoes |
| `valor` | atestado-de-capacidade-tecnica, interacao-contabil-em-liquidacao-com-comprovantes, interacao-contabil-liquidacao-com-comprovantes, nota-de-recebimento |
| `valorEstimado` | solicitacao-de-fornecimento-rj-v2 |
| `valorTotal` | atestado-de-capacidade-tecnica, compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, nota-de-recebimento, nota-de-recebimento-rj (+10) |
| `valorTotalAnulado` | compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj, solicitacao-de-fornecimento-novo |
| `valorTotalComAnulacao` | nota-de-recebimento |
| `valorTotalRecebimento` | atestado-de-capacidade-tecnica, relatorio-de-saldos-das-contratacoes-por-organograma-e-solicitacao-rj |
| `valorUnitario` | atestado-de-capacidade-tecnica, compras-efetuadas-no-mes-conforme-art-16-da-lei-8-666-93-lei-9-555-98-e-28-99-do-tcu, nota-de-solicitacao-de-empenho-rj, solicitacao-de-anulacao-rj (+2) |
| `valorUnitarioPercentual` | nota-de-solicitacao-de-empenho-rj |
| `vlTotalSolFornec` | alimentar-recebimento-de-solicitacoes-de-fornecimento-conforme-saldo, listagem-das-sfs-nao-enviadas-para-interacao-contabil, relacao-das-compras-diretas, relacao-de-contratos-rj (+1) |

## Dados.contratos.v1.tiposComprovante

Usado em 2 exemplo(s): inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades

| Campo | Visto em |
|---|---|
| `id` | inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |

## Dados.frotas.v1.entidades

Usado em 1 exemplo(s): sancoes-administrativas

| Campo | Visto em |
|---|---|
| `bairro` | sancoes-administrativas |
| `cep` | sancoes-administrativas |
| `cnpj` | sancoes-administrativas |
| `email` | sancoes-administrativas |
| `endereco` | sancoes-administrativas |
| `nomeEstado` | sancoes-administrativas |
| `nomeMunicipio` | sancoes-administrativas |
| `numero` | sancoes-administrativas |
| `site` | sancoes-administrativas |
| `telefone` | sancoes-administrativas |

## Dados.monitorDfe.v1.nfe

Usado em 1 exemplo(s): inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades

| Campo | Visto em |
|---|---|
| `dataHoraEmissao` | inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `destinatario.cpfCnpj` | inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `emitente.cpfCnpj` | inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades |

## Dados.monitorDfe.v1.nfs

Usado em 1 exemplo(s): inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades

| Campo | Visto em |
|---|---|
| `dataHoraEmissao` | inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `prestador.cpf_cnpj` | inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `situacaoTributaria` | inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `tomador.cpf_cnpj` | inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |

