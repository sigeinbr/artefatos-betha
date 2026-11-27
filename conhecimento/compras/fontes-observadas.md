# Fontes observadas nos exemplos: compras

Gerado por `python ferramentas/catalogo_fontes.py compras` a partir de `exemplos/compras/`.
Mostra os campos que os exemplos válidos pedem em `busca(campos: ...)`, ou seja, campos que **existem**.
Para campos que nenhum exemplo usa, consulte **Explorar fontes de dados** no editor de scripts.

## Dados.almoxarifado.v1.entradaMaterial

Usado em 1 exemplo(s): custom-ativar-itens-do-catalogo-de-materiais-e-servicos

| Campo | Visto em |
|---|---|
| `id` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos |

## Dados.almoxarifado.v1.entradaMaterialItem

Usado em 1 exemplo(s): custom-ativar-itens-do-catalogo-de-materiais-e-servicos

| Campo | Visto em |
|---|---|
| `material.id` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos |

## Dados.almoxarifado.v1.movimentoAlmoxarifado

Usado em 1 exemplo(s): custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado

| Campo | Visto em |
|---|---|
| `dataHoraMovimento` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado |
| `material.codigoMaterial` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado |
| `material.descricao` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado |
| `material.descricaoCompleta` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado |
| `material.id` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado |
| `material.unidadeMedida.simbolo` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado |
| `materialEspecificacao.descricao` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado |
| `quantidadeMovimento` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado |
| `tipoMovimento` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado |
| `valorTotalMovimento` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado |

## Dados.compras.v1.anexosBase64

Usado em 1 exemplo(s): custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura

| Campo | Visto em |
|---|---|
| `conteudo` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |

## Dados.compras.v1.arquivosAutoCotacao

Usado em 2 exemplo(s): importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot

| Campo | Visto em |
|---|---|
| `id` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot |
| `idScript` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot |
| `participanteCotacaoPreco.cotacao.id` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot |
| `participanteCotacaoPreco.fornecedor.pessoa.cpfCnpj` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot |
| `participanteCotacaoPreco.id` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot |
| `participanteProcessoAdministrativo.fornecedor.pessoa.cpfCnpj` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot |
| `participanteProcessoAdministrativo.id` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot |
| `participanteProcessoAdministrativo.processoAdministrativo.id` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot |
| `participanteProcessoAdministrativo.processoAdministrativo.numeroProcesso` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot |
| `refArquivos` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot |

## Dados.compras.v1.atasregistropreco

Usado em 21 exemplo(s): ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-por-fornecedor, ata-de-registro-de-preco-rj, ata-de-registro-de-preco-v2, ata-de-registro-de-precos ...

| Campo | Visto em |
|---|---|
| `ataRegistroPreco.dataAssinatura` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj (+2) |
| `ataRegistroPreco.dataAta` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.dataVencimento` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj (+2) |
| `ataRegistroPreco.entidade.bairro` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.entidade.cep` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.entidade.cnpj` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.entidade.endereco` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.entidade.nome` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.entidade.nomeEstado` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.entidade.nomeMunicipio` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.entidade.numero` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.fornecedor.id` | saldo-da-ata-de-registro-de-preco-por-organograma-rj, saldo-da-ata-de-registro-de-preco-rj |
| `ataRegistroPreco.fornecedor.pessoa.cpfCnpj` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj (+2) |
| `ataRegistroPreco.fornecedor.pessoa.id` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.fornecedor.pessoa.nome` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj (+3) |
| `ataRegistroPreco.id` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-periodo-de-vigencia, ata-de-registro-de-precos-pmr (+2) |
| `ataRegistroPreco.numeroAta` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj (+3) |
| `ataRegistroPreco.objeto` | saldo-da-ata-de-registro-de-preco-por-organograma-rj, saldo-da-ata-de-registro-de-preco-rj |
| `ataRegistroPreco.parametroExercicio.exercicio` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj (+3) |
| `ataRegistroPreco.processoAdministrativo.formaContratacao.anoSequencial` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.processoAdministrativo.formaContratacao.membroComissao.comissaoLicitacao.ato.numeroAto` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.processoAdministrativo.formaContratacao.modalidade.descricao` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.processoAdministrativo.formaContratacao.modalidade.modalidadeLegal` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.processoAdministrativo.formaContratacao.numeroSequencial` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.processoAdministrativo.formaContratacao.responsavel.cargo.nome` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.processoAdministrativo.formaContratacao.responsavel.pessoa.cpfCnpj` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.processoAdministrativo.formaContratacao.responsavel.pessoa.nome` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.processoAdministrativo.formaJulgamento.descricao` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.processoAdministrativo.formaJulgamento.tipoJulgamento` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.processoAdministrativo.formaJulgamento.tipoLicitacao` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.processoAdministrativo.id` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.processoAdministrativo.numeroProcesso` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj (+2) |
| `ataRegistroPreco.processoAdministrativo.objeto` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj (+2) |
| `ataRegistroPreco.quantidadeItens` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `ataRegistroPreco.situacao` | saldo-da-ata-de-registro-de-preco-rj |
| `ataRegistroPreco.valorTotalItens` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-v2 (+4) |
| `dataAssinatura` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-por-fornecedor, ata-de-registro-de-preco-v2, ata-de-registro-de-precos (+6) |
| `dataAta` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-periodo-de-vigencia, ata-de-registro-de-precos-pmr (+5) |
| `dataInicioVigencia` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `dataNovoVencimento` | ata-de-registro-de-precos-periodo-de-vigencia, ata-oficial-de-registro-de-precos-pm-resende, geracao-de-dfds-por-historico-de-contratacao |
| `dataVencimento` | ata-de-registro-de-precos-periodo-de-vigencia, ata-oficial-de-registro-de-precos-pm-resende, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, geracao-de-dfds-por-historico-de-contratacao (+1) |
| `descricaoMarca` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj (+6) |
| `entidade.bairro` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `entidade.cep` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `entidade.cnpj` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `entidade.email` | ata-de-registro-de-precos, custom-ata-de-registro-de-precos |
| `entidade.endereco` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `entidade.id` | ata-de-registro-de-preco-por-fornecedor, ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr (+4) |
| `entidade.nome` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-por-fornecedor, controle-de-saldos-do-registro-de-preco, relacao-de-atas-vigentes-rj |
| `entidade.nomeEstado` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `entidade.nomeMunicipio` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `entidade.numero` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `entidade.site` | ata-de-registro-de-precos, custom-ata-de-registro-de-precos |
| `entidade.telefone` | ata-de-registro-de-precos, custom-ata-de-registro-de-precos |
| `fornecedor.id` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+2) |
| `fornecedor.pessoa.cpfCnpj` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-por-fornecedor, ata-de-registro-de-preco-v2, ata-de-registro-de-precos (+5) |
| `fornecedor.pessoa.id` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-por-fornecedor, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `fornecedor.pessoa.nome` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-por-fornecedor, ata-de-registro-de-preco-v2, ata-de-registro-de-precos (+5) |
| `fornecedor.responsavel.pessoa.cpfCnpj` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `fornecedor.responsavel.pessoa.id` | ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende |
| `fornecedor.responsavel.pessoa.nome` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `id` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-periodo-de-vigencia, ata-de-registro-de-precos-pmr (+4) |
| `material.descricao` | listagem-de-itens-das-atas-de-registro-de-preco, saldo-da-ata-de-registro-de-preco-por-organograma-rj, saldo-da-ata-de-registro-de-preco-rj |
| `material.id` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `material.unidadeMedida.nome` | listagem-de-itens-das-atas-de-registro-de-preco |
| `material.unidadeMedida.simbolo` | saldo-da-ata-de-registro-de-preco-por-organograma-rj, saldo-da-ata-de-registro-de-preco-rj |
| `materialEspecificacao.descricao` | saldo-da-ata-de-registro-de-preco-por-organograma-rj, saldo-da-ata-de-registro-de-preco-rj |
| `materialEspecificacao.id` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `numeroAta` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-por-fornecedor, ata-de-registro-de-preco-v2, ata-de-registro-de-precos (+10) |
| `objeto` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-periodo-de-vigencia (+5) |
| `observacao` | ata-oficial-de-registro-de-precos-pm-resende |
| `origem` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `parametroExercicio.exercicio` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-periodo-de-vigencia, ata-de-registro-de-precos-pmr (+6) |
| `processoAdministrativo.anoProtocolo` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `processoAdministrativo.dataProcesso` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-periodo-de-vigencia (+4) |
| `processoAdministrativo.formaContratacao.anoSequencial` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-precos-periodo-de-vigencia, ata-oficial-de-registro-de-precos-pm-resende |
| `processoAdministrativo.formaContratacao.fundamentacaoLegal.ano` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativo.formaContratacao.fundamentacaoLegal.artigo` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativo.formaContratacao.fundamentacaoLegal.inciso` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativo.formaContratacao.fundamentacaoLegal.lei` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativo.formaContratacao.modalidade.descricao` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-precos-periodo-de-vigencia |
| `processoAdministrativo.formaContratacao.modalidade.modalidadeLegal` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativo.formaContratacao.numeroSequencial` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-periodo-de-vigencia (+3) |
| `processoAdministrativo.formaContratacao.processoAdministrativo.dataProcesso` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativo.formaContratacao.processoAdministrativo.id` | ata-oficial-de-registro-de-precos-pm-resende |
| `processoAdministrativo.formaContratacao.processoAdministrativo.numeroProcesso` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativo.formaContratacao.processoAdministrativo.objeto` | ata-oficial-de-registro-de-precos-pm-resende |
| `processoAdministrativo.formaContratacao.tipoContratacao` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativo.formaJulgamento.formaEspecial` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativo.formaJulgamento.tipoJulgamento` | ata-de-registro-de-precos |
| `processoAdministrativo.formaJulgamento.tipoLicitacao` | ata-de-registro-de-precos |
| `processoAdministrativo.id` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr (+3) |
| `processoAdministrativo.numeroProcesso` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-por-fornecedor, ata-de-registro-de-preco-v2, ata-de-registro-de-precos (+5) |
| `processoAdministrativo.numeroProtocolo` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `processoAdministrativo.objeto` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii |
| `processoAdministrativo.parametroExercicio.exercicio` | ata-de-registro-de-preco-por-fornecedor, ata-de-registro-de-precos-periodo-de-vigencia |
| `processoAdministrativo.prazoEntrega.descricao` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii |
| `processoAdministrativoItem.id` | custom-ata-de-registro-de-precos |
| `processoAdministrativoItem.material.codigoMaterial` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativoItem.processoAdministrativo.camposAdicionais.integracao_PCP.permiteCarona` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev |
| `processoAdministrativoItem.valorTotal` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativoItemGerado.configuracao.materialEspecificacao.codigoEspecificacao` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativoItemGerado.configuracao.materialEspecificacao.descricao` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, custom-ata-de-registro-de-precos |
| `processoAdministrativoItemGerado.configuracao.materialEspecificacao.descricaoCompleta` | ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende |
| `processoAdministrativoItemGerado.configuracao.materialEspecificacao.id` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativoItemGerado.configuracao.materialEspecificacao.unidadeMedida.nome` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativoItemGerado.id` | custom-ata-de-registro-de-precos |
| `processoAdministrativoItemGerado.loteItem.id.processoAdministrativoLote.descricao` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, custom-ata-de-registro-de-precos |
| `processoAdministrativoItemGerado.loteItem.id.processoAdministrativoLote.numeroLote` | ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende (+1) |
| `processoAdministrativoItemGerado.material.descricao` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `processoAdministrativoItemGerado.material.unidadeMedida.simbolo` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `processoAdministrativoItemGerado.materialEspecificacao.descricao` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj |
| `processoAdministrativoItemGerado.numero` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj (+8) |
| `processoAdministrativoItemGerado.quantidade` | ata-de-registro-de-preco-pmrf-14-133-21-dev |
| `quantidade` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj (+9) |
| `quantidadeCanceladaRevogada` | ata-de-registro-de-precos-periodo-de-vigencia |
| `quantidadeItens` | relacao-de-atas-vigentes-rj |
| `situacao` | ata-de-registro-de-precos-periodo-de-vigencia, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `valorTotal` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj (+6) |
| `valorTotalItens` | relacao-de-atas-vigentes-rj |
| `valorUnitario` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-rj (+9) |
| `valorUnitarioNovo` | ata-de-registro-de-precos-periodo-de-vigencia, listagem-de-itens-das-atas-de-registro-de-preco |

## Dados.compras.v1.atasregistroprecoentidadeitem

Usado em 1 exemplo(s): controle-de-saldos-do-registro-de-preco

| Campo | Visto em |
|---|---|
| `ataRegistroPrecoItem.ataRegistroPreco.dataAssinatura` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.ataRegistroPreco.fornecedor.id` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.ataRegistroPreco.fornecedor.pessoa.cpfCnpj` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.ataRegistroPreco.fornecedor.pessoa.nome` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.ataRegistroPreco.parametroExercicio.exercicio` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.ataRegistroPreco.processoAdministrativo.numeroProcesso` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.material.codigoMaterial` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.material.descricao` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.material.id` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.materialEspecificacao.descricao` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.materialEspecificacao.id` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.materialEspecificacao.unidadeMedida.simbolo` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.processoAdministrativoItemGerado.numero` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.quantidade` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.valorTotal` | controle-de-saldos-do-registro-de-preco |
| `ataRegistroPrecoItem.valorUnitario` | controle-de-saldos-do-registro-de-preco |
| `processoAdministrativoEntidadeParticipante.entidade.cep` | controle-de-saldos-do-registro-de-preco |
| `processoAdministrativoEntidadeParticipante.entidade.id` | controle-de-saldos-do-registro-de-preco |
| `processoAdministrativoEntidadeParticipante.entidade.nome` | controle-de-saldos-do-registro-de-preco |
| `processoAdministrativoEntidadeParticipante.processoAdministrativo.formaJulgamento.formaEspecial` | controle-de-saldos-do-registro-de-preco |
| `quantidadeContratada` | controle-de-saldos-do-registro-de-preco |
| `quantidadeDistribuida` | controle-de-saldos-do-registro-de-preco |
| `valorSaldo` | controle-de-saldos-do-registro-de-preco |
| `valorTotal` | controle-de-saldos-do-registro-de-preco |

## Dados.compras.v1.atasregistrosprecos

Usado em 3 exemplo(s): ata-de-registro-de-precos, custom-ata-de-registro-de-precos, quadro-comparativo-de-precos-itens-licitados-dinamico-rj

| Campo | Visto em |
|---|---|
| `ataRegistroPreco.fornecedor.id` | quadro-comparativo-de-precos-itens-licitados-dinamico-rj |
| `ataRegistroPrecoItem.id` | ata-de-registro-de-precos, custom-ata-de-registro-de-precos |
| `ataRegistroPrecoItem.processoAdministrativoItem.id` | quadro-comparativo-de-precos-itens-licitados-dinamico-rj |
| `ataRegistroPrecoOcorrencia.id` | quadro-comparativo-de-precos-itens-licitados-dinamico-rj |
| `ataRegistroPrecoOcorrencia.tipoOcorrencia` | ata-de-registro-de-precos, custom-ata-de-registro-de-precos |
| `dhOcorrencia` | quadro-comparativo-de-precos-itens-licitados-dinamico-rj |
| `id` | quadro-comparativo-de-precos-itens-licitados-dinamico-rj |
| `quantidadeValorTransferido` | ata-de-registro-de-precos, custom-ata-de-registro-de-precos |
| `valorUnitarioNovo` | ata-de-registro-de-precos, custom-ata-de-registro-de-precos, quadro-comparativo-de-precos-itens-licitados-dinamico-rj |

## Dados.compras.v1.classes

Usado em 4 exemplo(s): custom-popular-dados-do-pca-no-cadastro-de-materiais, migracao-de-grupos-e-classes, original-popular-dados-do-pca-no-cadastro-de-materiais, relacao-dos-materiais-servicos-por-periodo

| Campo | Visto em |
|---|---|
| `descricao` | custom-popular-dados-do-pca-no-cadastro-de-materiais, migracao-de-grupos-e-classes, original-popular-dados-do-pca-no-cadastro-de-materiais, relacao-dos-materiais-servicos-por-periodo |
| `especificacao` | migracao-de-grupos-e-classes |
| `grupos.descricao` | migracao-de-grupos-e-classes, relacao-dos-materiais-servicos-por-periodo |
| `grupos.id` | migracao-de-grupos-e-classes, relacao-dos-materiais-servicos-por-periodo |
| `id` | custom-popular-dados-do-pca-no-cadastro-de-materiais, original-popular-dados-do-pca-no-cadastro-de-materiais, relacao-dos-materiais-servicos-por-periodo |

## Dados.compras.v1.configuracaoPortalGestor

Usado em 1 exemplo(s): portal-do-gestor-licitacoes

| Campo | Visto em |
|---|---|
| `chaveAcesso` | portal-do-gestor-licitacoes |
| `entidade.id` | portal-do-gestor-licitacoes |

## Dados.compras.v1.configuracaoTokensIntegracoes

Usado em 3 exemplo(s): transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo

| Campo | Visto em |
|---|---|
| `chaveAcesso` | transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo |
| `natureza` | transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo |
| `sistema` | transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo |

## Dados.compras.v1.cotacoes

Usado em 13 exemplo(s): daniel-media-saneada, importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot, modelo-de-preenchimento-para-cotacao-rj, orcamento-estimado, pmr-quadro-comparativo-cotacao-de-preco-por-material-rj, pos-cotacao-quadro-comparativo-cotacao-de-preco-por-material-rj, quadro-comparativo-cotacao-de-preco-por-fornecedor-rj ...

| Campo | Visto em |
|---|---|
| `coeficienteVariacao` | daniel-media-saneada |
| `cotacao.dataCotacao` | modelo-de-preenchimento-para-cotacao-rj, quadro-comparativo-cotacao-de-preco-por-material |
| `cotacao.dataValidade` | modelo-de-preenchimento-para-cotacao-rj, quadro-comparativo-cotacao-de-preco-por-material |
| `cotacao.entidade.nome` | quadro-comparativo-cotacao-de-preco-por-material |
| `cotacao.id` | modelo-de-preenchimento-para-cotacao-rj, pmr-quadro-comparativo-cotacao-de-preco-por-material-rj, pos-cotacao-quadro-comparativo-cotacao-de-preco-por-material-rj, quadro-comparativo-cotacao-de-preco-por-material (+1) |
| `cotacao.numero` | modelo-de-preenchimento-para-cotacao-rj, quadro-comparativo-cotacao-de-preco-por-material |
| `cotacao.objeto` | quadro-comparativo-cotacao-de-preco-por-material |
| `cotacao.observacoes` | quadro-comparativo-cotacao-de-preco-por-material |
| `cotacao.parametroExercicio.exercicio` | modelo-de-preenchimento-para-cotacao-rj |
| `cotacao.quantidade` | quadro-comparativo-cotacao-de-preco-por-material |
| `cotacao.situacao` | quadro-comparativo-cotacao-de-preco-por-material |
| `cotacao.valorTotal` | quadro-comparativo-cotacao-de-preco-por-material |
| `desvioPadrao` | daniel-media-saneada |
| `entidade.id` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot |
| `especificacaoMaterial.descricao` | modelo-de-preenchimento-para-cotacao-rj |
| `id` | quadro-comparativo-cotacao-de-preco-por-material |
| `id.cotacaoItem.cotacao.dataCotacao` | quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoItem.cotacao.dataValidade` | quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoItem.cotacao.id` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot, quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual (+1) |
| `id.cotacaoItem.cotacao.numero` | quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoItem.cotacao.objeto` | quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoItem.cotacao.quantidade` | quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoItem.cotacao.tipoPreco` | relacao-de-coletas-de-precos-novo |
| `id.cotacaoItem.cotacao.valorTotal` | quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoItem.id` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot, quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual (+1) |
| `id.cotacaoItem.material.classificacao` | relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoItem.material.codigoMaterial` | relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoItem.material.descricao` | relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoItem.material.id` | relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoItem.mediaConfigurada` | quadro-comparativo-cotacao-de-preco-por-material |
| `id.cotacaoItem.numeroItem` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot, quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual (+1) |
| `id.cotacaoItem.quantidadeCotada` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot, quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual (+1) |
| `id.cotacaoItem.valorMediano` | quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoItem.valorMedio` | quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoItem.valorMelhor` | quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoItem.valorTotal` | quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoParticipante.cotacao.dataCotacao` | orcamento-estimado, pmr-quadro-comparativo-cotacao-de-preco-por-material-rj, pos-cotacao-quadro-comparativo-cotacao-de-preco-por-material-rj, quadro-comparativo-cotacao-de-preco-por-fornecedor-rj (+2) |
| `id.cotacaoParticipante.cotacao.dataValidade` | orcamento-estimado, pmr-quadro-comparativo-cotacao-de-preco-por-material-rj, pos-cotacao-quadro-comparativo-cotacao-de-preco-por-material-rj, quadro-comparativo-cotacao-de-preco-por-fornecedor-rj (+2) |
| `id.cotacaoParticipante.cotacao.id` | orcamento-estimado, pmr-quadro-comparativo-cotacao-de-preco-por-material-rj, pos-cotacao-quadro-comparativo-cotacao-de-preco-por-material-rj, quadro-comparativo-cotacao-de-preco-por-fornecedor-rj (+2) |
| `id.cotacaoParticipante.cotacao.numero` | orcamento-estimado, pmr-quadro-comparativo-cotacao-de-preco-por-material-rj, pos-cotacao-quadro-comparativo-cotacao-de-preco-por-material-rj, quadro-comparativo-cotacao-de-preco-por-fornecedor-rj (+2) |
| `id.cotacaoParticipante.cotacao.parametroExercicio.exercicio` | orcamento-estimado, pmr-quadro-comparativo-cotacao-de-preco-por-material-rj, pos-cotacao-quadro-comparativo-cotacao-de-preco-por-material-rj, quadro-comparativo-cotacao-de-preco-por-fornecedor-rj (+2) |
| `id.cotacaoParticipante.cotacao.tipoPreco` | orcamento-estimado, pmr-quadro-comparativo-cotacao-de-preco-por-material-rj, pos-cotacao-quadro-comparativo-cotacao-de-preco-por-material-rj, quadro-comparativo-cotacao-de-preco-por-material (+2) |
| `id.cotacaoParticipante.fornecedor.pessoa.nome` | orcamento-estimado, pmr-quadro-comparativo-cotacao-de-preco-por-material-rj, pos-cotacao-quadro-comparativo-cotacao-de-preco-por-material-rj, quadro-comparativo-cotacao-de-preco-por-fornecedor-rj (+5) |
| `id.cotacaoParticipante.fornecedor.situacao` | relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `id.cotacaoParticipante.id` | quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `limiteInferior` | daniel-media-saneada |
| `limiteSuperior` | daniel-media-saneada |
| `marca.descricao` | quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `marca.id` | quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `material.classificacao` | quadro-comparativo-cotacao-de-preco-por-material |
| `material.descricao` | quadro-comparativo-cotacao-de-preco-por-material |
| `material.id` | quadro-comparativo-cotacao-de-preco-por-material |
| `material.tipoMaterial` | quadro-comparativo-cotacao-de-preco-por-material |
| `material.unidadeMedida.simbolo` | modelo-de-preenchimento-para-cotacao-rj |
| `mediaAritmetica` | daniel-media-saneada |
| `mediaConfigurada` | quadro-comparativo-cotacao-de-preco-por-material |
| `mediaSaneada` | daniel-media-saneada |
| `numeroItem` | daniel-media-saneada, modelo-de-preenchimento-para-cotacao-rj, quadro-comparativo-cotacao-de-preco-por-material |
| `quantidadeCotada` | modelo-de-preenchimento-para-cotacao-rj, quadro-comparativo-cotacao-de-preco-por-material |
| `situacao` | quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual, relacao-de-coletas-de-precos-novo |
| `valorCotado` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot, quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual (+1) |
| `valorMediano` | quadro-comparativo-cotacao-de-preco-por-material |
| `valorMedio` | quadro-comparativo-cotacao-de-preco-por-material |
| `valorMelhor` | quadro-comparativo-cotacao-de-preco-por-material |
| `valorTotal` | importacao-autocotacao-2-0-27-ou-superior-cot, importacao-autocotacao-cot, quadro-comparativo-cotacao-de-preco-por-material, relacao-de-coletas-de-precos-atual (+1) |

## Dados.compras.v1.documentoFormalizacaoDemanda

Usado em 7 exemplo(s): custom-popular-dados-do-pca-no-cadastro-de-materiais, deletar-dfd-em-massa, notificar-ausencia-de-vinculo-em-materiais-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj, relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca

| Campo | Visto em |
|---|---|
| `codigoContratacaoFutura` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `data` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `dataContratacao` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `descricaoObjeto` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `documentoFormalizacaoDemanda.codigoContratacaoFutura` | relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `documentoFormalizacaoDemanda.data` | relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `documentoFormalizacaoDemanda.dataContratacao` | relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `documentoFormalizacaoDemanda.descricaoObjeto` | relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `documentoFormalizacaoDemanda.entidade.id` | notificar-ausencia-de-vinculo-em-materiais-dfd |
| `documentoFormalizacaoDemanda.grauPrioridade` | relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `documentoFormalizacaoDemanda.id` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj, relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `documentoFormalizacaoDemanda.nomeContratacaoFutura` | relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `documentoFormalizacaoDemanda.numeroDocumento` | notificar-ausencia-de-vinculo-em-materiais-dfd, relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `documentoFormalizacaoDemanda.organograma.descricao` | notificar-ausencia-de-vinculo-em-materiais-dfd |
| `documentoFormalizacaoDemanda.organograma.numero` | notificar-ausencia-de-vinculo-em-materiais-dfd |
| `documentoFormalizacaoDemanda.parametroExercicio.exercicio` | relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `documentoFormalizacaoDemanda.planoContratacaoAnual.id` | relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `entidade.nome` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `entidadeGestora.cnpj` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `entidadeGestora.nome` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `id` | deletar-dfd-em-massa, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `justificativaContratacao` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `materialEspecificacao.codigoEspecificacao` | notificar-ausencia-de-vinculo-em-materiais-dfd |
| `materialEspecificacao.descricao` | notificar-ausencia-de-vinculo-em-materiais-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj, relatorio-de-materiais-servicos-inconsistentes-do-pca (+1) |
| `materialEspecificacao.identificadorComprasNet` | notificar-ausencia-de-vinculo-em-materiais-dfd |
| `materialEspecificacao.material.catalogoUtilizadoPca` | relatorio-de-materiais-servicos-inconsistentes-do-pca |
| `materialEspecificacao.material.categoriaPca` | relatorio-de-materiais-servicos-inconsistentes-do-pca |
| `materialEspecificacao.material.codigoClassePca` | relatorio-de-materiais-servicos-inconsistentes-do-pca |
| `materialEspecificacao.material.codigoGrupoPca` | relatorio-de-materiais-servicos-inconsistentes-do-pca |
| `materialEspecificacao.material.codigoMaterial` | notificar-ausencia-de-vinculo-em-materiais-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj, relatorio-de-materiais-servicos-inconsistentes-do-pca |
| `materialEspecificacao.material.descricao` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj, relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `materialEspecificacao.material.descricaoClassePca` | relatorio-de-materiais-servicos-inconsistentes-do-pca |
| `materialEspecificacao.material.descricaoGrupoPca` | relatorio-de-materiais-servicos-inconsistentes-do-pca |
| `materialEspecificacao.material.id` | custom-popular-dados-do-pca-no-cadastro-de-materiais, relatorio-de-materiais-servicos-inconsistentes-do-pca |
| `materialEspecificacao.material.tipoMaterial` | relatorio-de-materiais-servicos-inconsistentes-do-pca |
| `materialEspecificacao.unidadeMedida.simbolo` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj, relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `nomeContratacaoFutura` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `numeroDocumento` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `numeroItem` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj, relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `organograma.configuracao.mascara` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `organograma.descricao` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `organograma.numero` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `parametroExercicio.exercicio` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `quantidade` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj, relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `responsavel.cargo.nome` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `responsavel.funcao` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `responsavel.pessoa.cpfCnpj` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `responsavel.pessoa.nome` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `situacao` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj |
| `valorOrcamentario` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj, relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `valorTotal` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj, relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `valorUnitario` | relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd, relatorio-de-cadastro-de-documento-de-formalizacao-de-demanda-dfd-rj, relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |

## Dados.compras.v1.encerramentoPregao

Usado em 1 exemplo(s): ata-de-reuniao-de-julgamento-de-propostas-unificado

| Campo | Visto em |
|---|---|
| `participante.id` | ata-de-reuniao-de-julgamento-de-propostas-unificado |
| `valorNegociacao` | ata-de-reuniao-de-julgamento-de-propostas-unificado |
| `valorNovaProposta` | ata-de-reuniao-de-julgamento-de-propostas-unificado |

## Dados.compras.v1.entidades

Usado em 27 exemplo(s): ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-sessao-publica-licitacao-fracassada, ata-oficial-de-registro-de-precos-pm-resende, controle-de-itens-licitados, detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos, historico-de-lances-do-pregao, itens-desertos-rj ...

| Campo | Visto em |
|---|---|
| `bairro` | ata-de-sessao-publica-licitacao-fracassada, controle-de-itens-licitados, detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos (+21) |
| `cep` | ata-de-sessao-publica-licitacao-fracassada, controle-de-itens-licitados, detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos (+21) |
| `cnpj` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-sessao-publica-licitacao-fracassada, ata-oficial-de-registro-de-precos-pm-resende, controle-de-itens-licitados (+23) |
| `email` | ata-de-sessao-publica-licitacao-fracassada, controle-de-itens-licitados, detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos (+19) |
| `endereco` | ata-de-sessao-publica-licitacao-fracassada, controle-de-itens-licitados, detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos (+21) |
| `id` | ata-oficial-de-registro-de-precos-pm-resende |
| `nome` | itens-desertos-rj, quadro-comparativo-cotacao-de-preco-por-material, termo-de-homologacao-e-adjudicacao-itens-fracassados-desertos-rj |
| `nomeEstado` | ata-de-sessao-publica-licitacao-fracassada, controle-de-itens-licitados, detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos (+19) |
| `nomeMunicipio` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-sessao-publica-licitacao-fracassada, controle-de-itens-licitados, detalhamento-dos-itens-do-processo-por-despesa (+22) |
| `numero` | ata-de-sessao-publica-licitacao-fracassada, controle-de-itens-licitados, detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos (+21) |
| `site` | ata-de-sessao-publica-licitacao-fracassada, controle-de-itens-licitados, detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos (+19) |
| `telefone` | ata-de-sessao-publica-licitacao-fracassada, controle-de-itens-licitados, detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos (+21) |

## Dados.compras.v1.fornecedor

Usado em 1 exemplo(s): relacao-dos-documentos-dos-fornecedores

| Campo | Visto em |
|---|---|
| `urlAnexo` | relacao-dos-documentos-dos-fornecedores |

## Dados.compras.v1.fornecedorDocumentosItem

Usado em 3 exemplo(s): certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo, relacao-dos-documentos-dos-fornecedores

| Campo | Visto em |
|---|---|
| `dataEmissao` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo, relacao-dos-documentos-dos-fornecedores |
| `dataValidade` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo, relacao-dos-documentos-dos-fornecedores |
| `fornecedorDocumento.fornecedor.pessoa.cpfCnpj` | relacao-dos-documentos-dos-fornecedores |
| `fornecedorDocumento.fornecedor.pessoa.id` | relacao-dos-documentos-dos-fornecedores |
| `fornecedorDocumento.fornecedor.pessoa.nome` | relacao-dos-documentos-dos-fornecedores |
| `fornecedorDocumento.id` | relacao-dos-documentos-dos-fornecedores |
| `fornecedorDocumento.responsavel` | certificado-de-registro-cadastral-crc-modelo-ii |
| `fornecedorDocumento.sequencial` | certificado-de-registro-cadastral-crc-modelo-ii |
| `id` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo, relacao-dos-documentos-dos-fornecedores |
| `nroDocumento` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo, relacao-dos-documentos-dos-fornecedores |
| `tipoDocumento.certidao` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `tipoDocumento.descricao` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo, relacao-dos-documentos-dos-fornecedores |
| `tipoDocumento.id` | relacao-dos-documentos-dos-fornecedores |
| `tipoDocumento.tipoCertidao` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `tipoDocumento.validade` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo, relacao-dos-documentos-dos-fornecedores |

## Dados.compras.v1.fornecedores

Usado em 2 exemplo(s): certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo

| Campo | Visto em |
|---|---|
| `dataCadastro` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `dataCancelamento` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `dataEmissao` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `dataValidade` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `entidade.bairro` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `entidade.cep` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `entidade.cnpj` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `entidade.complemento` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `entidade.email` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `entidade.endereco` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `entidade.id` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `entidade.nome` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `entidade.nomeEstado` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `entidade.nomeMunicipio` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `entidade.numero` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `entidade.site` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `entidade.telefone` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedor.dataInclusao` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedor.dataRegistro` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedor.id` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedor.numeroRegistro` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedor.optanteSimples` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedor.orgaoRegistroEmpresa` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedor.pessoa.cpfCnpj` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedor.pessoa.id` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedor.pessoa.inscricaoMunicipal` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedor.pessoa.nome` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedor.pessoa.pessoaJuridica.inscricaoEstadual` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedor.porteEmpresa` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedor.responsavel.pessoa.nome` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedorDocumento.dataAtualizacao` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedorDocumento.id` | certificado-de-registro-cadastral-crc-novo |
| `fornecedorDocumento.responsavel` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `fornecedorDocumento.sequencial` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `numeroCrc` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `observacao` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `pessoa.nome` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `sequencial` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `situacao` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |

## Dados.compras.v1.grupos

Usado em 3 exemplo(s): custom-popular-dados-do-pca-no-cadastro-de-materiais, migracao-de-grupos-e-classes, original-popular-dados-do-pca-no-cadastro-de-materiais

| Campo | Visto em |
|---|---|
| `descricao` | custom-popular-dados-do-pca-no-cadastro-de-materiais, migracao-de-grupos-e-classes, original-popular-dados-do-pca-no-cadastro-de-materiais |
| `id` | custom-popular-dados-do-pca-no-cadastro-de-materiais, migracao-de-grupos-e-classes, original-popular-dados-do-pca-no-cadastro-de-materiais |

## Dados.compras.v1.gruposAssinantes

Usado em 6 exemplo(s): ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr, custom-ata-de-registro-de-precos, saldo-de-contratacoes-por-processo-administrativo

| Campo | Visto em |
|---|---|
| `grupoAssinatura.nome` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, saldo-de-contratacoes-por-processo-administrativo |
| `ordem` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, saldo-de-contratacoes-por-processo-administrativo |
| `responsavel.cargo.nome` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr (+1) |
| `responsavel.funcao` | saldo-de-contratacoes-por-processo-administrativo |
| `responsavel.pessoa.cpfCnpj` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr (+1) |
| `responsavel.pessoa.nome` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-v2, ata-de-registro-de-precos, ata-de-registro-de-precos-pmr (+2) |

## Dados.compras.v1.historicoLancesPregao

Usado em 4 exemplo(s): ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado, classificacao-automatica-classificado-para-lance, historico-de-lances-do-pregao

| Campo | Visto em |
|---|---|
| `dataLance` | historico-de-lances-do-pregao |
| `formaContratacao.membroComissao.atribuicao` | historico-de-lances-do-pregao |
| `formaContratacao.membroComissao.responsavel.pessoa.cpfCnpj` | historico-de-lances-do-pregao |
| `formaContratacao.membroComissao.responsavel.pessoa.nome` | historico-de-lances-do-pregao |
| `formaContratacao.processoAdministrativo.dataProcesso` | historico-de-lances-do-pregao |
| `formaContratacao.processoAdministrativo.formaJulgamento.tipoJulgamento` | historico-de-lances-do-pregao |
| `formaContratacao.processoAdministrativo.id` | historico-de-lances-do-pregao |
| `formaContratacao.processoAdministrativo.numeroProcesso` | historico-de-lances-do-pregao |
| `formaContratacao.processoAdministrativo.parametroExercicio.exercicio` | historico-de-lances-do-pregao |
| `propostaParticipanteClassificacao.itemPropostaParticipante.item.material.descricao` | historico-de-lances-do-pregao |
| `propostaParticipanteClassificacao.itemPropostaParticipante.item.numero` | historico-de-lances-do-pregao |
| `propostaParticipanteClassificacao.lote.descricao` | historico-de-lances-do-pregao |
| `propostaParticipanteClassificacao.lote.numeroLote` | historico-de-lances-do-pregao |
| `propostaParticipanteClassificacao.participante.fornecedor.id` | historico-de-lances-do-pregao |
| `propostaParticipanteClassificacao.participante.fornecedor.pessoa.cpfCnpj` | historico-de-lances-do-pregao |
| `propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado, historico-de-lances-do-pregao |
| `propostaParticipanteClassificacao.participante.id` | ata-de-reuniao-de-julgamento-de-propostas-unificado |
| `propostaParticipanteClassificacao.participante.nomeRepresentante` | historico-de-lances-do-pregao |
| `quantidade` | ata-de-reuniao-de-julgamento-de-propostas-unificado |
| `rodadaLancePregao.id` | ata-da-sessao-publica-do-pregao-presencial-unificado |
| `rodadaLancePregao.itemGerado.material.descricao` | historico-de-lances-do-pregao |
| `rodadaLancePregao.itemGerado.situacaoLances` | historico-de-lances-do-pregao |
| `rodadaLancePregao.lote.precoMaximo` | ata-da-sessao-publica-do-pregao-presencial-unificado |
| `rodadaLancePregao.numeroRodada` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado, classificacao-automatica-classificado-para-lance, historico-de-lances-do-pregao |
| `situacao` | historico-de-lances-do-pregao |
| `situacaoHistorico` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado, historico-de-lances-do-pregao |
| `valorNegociacao` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado, historico-de-lances-do-pregao |
| `valorUnitarioPercentual` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado, historico-de-lances-do-pregao |

## Dados.compras.v1.interacoesContabeis

Usado em 1 exemplo(s): nota-de-bloqueio

| Campo | Visto em |
|---|---|
| `despesa.acao` | nota-de-bloqueio |
| `despesa.descricao` | nota-de-bloqueio |
| `despesa.funcaoFormatada` | nota-de-bloqueio |
| `despesa.idDespesaCtb` | nota-de-bloqueio |
| `despesa.mascaraFormatada` | nota-de-bloqueio |
| `despesa.organograma` | nota-de-bloqueio |
| `despesa.programaFormatado` | nota-de-bloqueio |
| `despesa.recursoContabil.descricao` | nota-de-bloqueio |
| `despesa.recursoContabil.numero` | nota-de-bloqueio |
| `despesa.recursoContabil.numeroFormatado` | nota-de-bloqueio |
| `despesa.subFuncaoFormatada` | nota-de-bloqueio |

## Dados.compras.v1.lancesPregao

Usado em 1 exemplo(s): relatorio-de-proposta-comercial-definitiva-rj

| Campo | Visto em |
|---|---|
| `propostaParticipanteClassificacao.itemPropostaParticipante.item.id` | relatorio-de-proposta-comercial-definitiva-rj |
| `propostaParticipanteClassificacao.itemPropostaParticipante.item.numero` | relatorio-de-proposta-comercial-definitiva-rj |
| `propostaParticipanteClassificacao.participante.fornecedor.id` | relatorio-de-proposta-comercial-definitiva-rj |
| `propostaParticipanteClassificacao.participante.fornecedor.pessoa.id` | relatorio-de-proposta-comercial-definitiva-rj |
| `propostaParticipanteClassificacao.participante.fornecedor.pessoa.nome` | relatorio-de-proposta-comercial-definitiva-rj |
| `situacaoDisputaLance` | relatorio-de-proposta-comercial-definitiva-rj |
| `valorLance` | relatorio-de-proposta-comercial-definitiva-rj |

## Dados.compras.v1.materiais

Usado em 10 exemplo(s): custom-ativar-itens-do-catalogo-de-materiais-e-servicos, custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado, custom-importar-materiais-por-csv, custom-lancar-materiais-em-solicitacao, custom-popular-dados-do-pca-no-cadastro-de-materiais, inativar-itens-do-catalogo-de-materiais-e-servicos, original-popular-dados-do-pca-no-cadastro-de-materiais, relacao-de-materiais-e-servicos-excel ...

| Campo | Visto em |
|---|---|
| `ativo` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos, custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado, inativar-itens-do-catalogo-de-materiais-e-servicos, relacao-de-materiais-e-servicos-excel (+2) |
| `camposAdicionais.padrao.dtvalid` | relacao-de-materiais-pereciveis |
| `camposAdicionais.padrao.perecivel` | relacao-de-materiais-pereciveis |
| `classe.descricao` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos, custom-popular-dados-do-pca-no-cadastro-de-materiais, inativar-itens-do-catalogo-de-materiais-e-servicos, original-popular-dados-do-pca-no-cadastro-de-materiais (+2) |
| `classe.id` | custom-popular-dados-do-pca-no-cadastro-de-materiais, original-popular-dados-do-pca-no-cadastro-de-materiais, relacao-dos-materiais-servicos-por-periodo |
| `classificacao` | relacao-de-materiais-pereciveis |
| `codigoEspecificacao` | relacao-dos-materiais-servicos-por-periodo |
| `codigoMaterial` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos, custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado, custom-importar-materiais-por-csv, custom-popular-dados-do-pca-no-cadastro-de-materiais (+5) |
| `dataCriacao` | custom-lancar-materiais-em-solicitacao, relacao-dos-materiais-servicos-por-periodo |
| `dataInativacao` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos, inativar-itens-do-catalogo-de-materiais-e-servicos |
| `descricao` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos, custom-lancar-materiais-em-solicitacao, inativar-itens-do-catalogo-de-materiais-e-servicos, relacao-de-materiais-e-servicos-excel (+1) |
| `descricaoCompleta` | relacao-de-materiais-pereciveis, relacao-dos-materiais-servicos-por-periodo |
| `estocavel` | relacao-dos-materiais-servicos-por-periodo |
| `grupo.descricao` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos, custom-lancar-materiais-em-solicitacao, custom-popular-dados-do-pca-no-cadastro-de-materiais, inativar-itens-do-catalogo-de-materiais-e-servicos (+3) |
| `grupo.id` | custom-lancar-materiais-em-solicitacao, custom-popular-dados-do-pca-no-cadastro-de-materiais, original-popular-dados-do-pca-no-cadastro-de-materiais, relacao-dos-materiais-servicos-por-periodo |
| `id` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos, custom-ativar-itens-do-catalogo-de-materiais-e-servicos-saldo-no-almoxarifado, custom-lancar-materiais-em-solicitacao, custom-popular-dados-do-pca-no-cadastro-de-materiais (+3) |
| `material.id` | relacao-dos-materiais-servicos-por-periodo |
| `tipoMaterial` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos, custom-popular-dados-do-pca-no-cadastro-de-materiais, inativar-itens-do-catalogo-de-materiais-e-servicos, original-popular-dados-do-pca-no-cadastro-de-materiais (+3) |
| `unidadeMedida.nome` | relacao-dos-materiais-servicos-por-periodo |
| `unidadeMedida.simbolo` | relacao-de-materiais-pereciveis |

## Dados.compras.v1.organogramas

Usado em 2 exemplo(s): detalhamento-dos-itens-do-processo-por-despesa, importacao-de-csv-em-dfd

| Campo | Visto em |
|---|---|
| `configuracao.descricao` | detalhamento-dos-itens-do-processo-por-despesa |
| `configuracao.id` | detalhamento-dos-itens-do-processo-por-despesa |
| `configuracao.mascara` | detalhamento-dos-itens-do-processo-por-despesa |
| `descricao` | detalhamento-dos-itens-do-processo-por-despesa, importacao-de-csv-em-dfd |
| `id` | importacao-de-csv-em-dfd |
| `nivel` | detalhamento-dos-itens-do-processo-por-despesa |
| `numero` | detalhamento-dos-itens-do-processo-por-despesa |

## Dados.compras.v1.parametrosExercicios

Usado em 1 exemplo(s): envio-de-dados-ao-portal-da-transparencia

| Campo | Visto em |
|---|---|
| `exercicio` | envio-de-dados-ao-portal-da-transparencia |

## Dados.compras.v1.pessoas

Usado em 20 exemplo(s): ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende, certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo, integracao-portal-de-compras-publicas ...

| Campo | Visto em |
|---|---|
| `apartamento` | ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende |
| `bairro.nome` | ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende, certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo (+1) |
| `camposAdicionais.padrao.localizacao` | certificado-de-registro-cadastral-crc-modelo-ii |
| `camposAdicionais.padrao.objetoSocial` | relatorio-de-fornecedores |
| `camposAdicionais.padrao.ramoatividade` | certificado-de-registro-cadastral-crc-modelo-ii |
| `camposAdicionais.padrao.ramoatividade40` | certificado-de-registro-cadastral-crc-modelo-ii |
| `camposAdicionais.padrao.ramoatividade41` | certificado-de-registro-cadastral-crc-modelo-ii |
| `camposAdicionais.padrao.ramoatividade42` | certificado-de-registro-cadastral-crc-modelo-ii |
| `camposAdicionais.padrao.ramoatividade43` | certificado-de-registro-cadastral-crc-modelo-ii |
| `camposAdicionais.padrao.ramoatividade44` | certificado-de-registro-cadastral-crc-modelo-ii |
| `camposAdicionais.padrao.ramoatividade45` | certificado-de-registro-cadastral-crc-modelo-ii |
| `cargo.nome` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-oficial-de-registro-de-precos-pm-resende (+10) |
| `cep` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo, protocolo-de-recebimento-das-propostas |
| `complemento` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo, protocolo-de-recebimento-das-propostas |
| `email` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo, relatorio-de-fornecedores |
| `id` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, certificado-de-registro-cadastral-crc-modelo-ii (+2) |
| `logradouro.nome` | ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende, certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo (+1) |
| `municipio.estado.nome` | protocolo-de-recebimento-das-propostas |
| `municipio.estado.pais.nome` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo |
| `municipio.estado.uf` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo, relatorio-de-fornecedores |
| `municipio.nome` | ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende, certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo (+2) |
| `numero` | ata-de-registro-de-precos-pmr, ata-oficial-de-registro-de-precos-pm-resende, certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo (+2) |
| `optanteSimples` | relatorio-de-fornecedores |
| `pessoa.cpfCnpj` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-oficial-de-registro-de-precos-pm-resende (+2) |
| `pessoa.id` | certificado-de-registro-cadastral-crc-modelo-ii, certificado-de-registro-cadastral-crc-novo, protocolo-de-recebimento-das-propostas, relatorio-de-fornecedores |
| `pessoa.nome` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-oficial-de-registro-de-precos-pm-resende (+12) |
| `pessoa.pessoaFisica.orgaoEmissorRG` | ata-oficial-de-registro-de-precos-pm-resende |
| `pessoa.pessoaFisica.rg` | ata-oficial-de-registro-de-precos-pm-resende |
| `pessoa.pessoaJuridica.inscricaoEstadual` | protocolo-de-recebimento-das-propostas, relatorio-de-fornecedores |
| `pessoa.tipo` | relatorio-de-fornecedores |
| `porteEmpresa` | integracao-portal-de-compras-publicas, relatorio-de-fornecedores |
| `situacao` | relatorio-de-fornecedores |
| `tipo` | relatorio-de-fornecedores |

## Dados.compras.v1.planoContratacaoAnual

Usado em 3 exemplo(s): custom-popular-dados-do-pca-no-cadastro-de-materiais, relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca

| Campo | Visto em |
|---|---|
| `anoPCA` | relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `dataCriacao` | relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `entidade.id` | custom-popular-dados-do-pca-no-cadastro-de-materiais |
| `entidade.nome` | relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `id` | custom-popular-dados-do-pca-no-cadastro-de-materiais, relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `quantidadeItens` | relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `situacaoPCA` | relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |
| `valorTotalEstimado` | relatorio-de-materiais-servicos-inconsistentes-do-pca, relatorio-para-o-cadastro-de-plano-de-contratacoes-anual-pca |

## Dados.compras.v1.pncp

Usado em 3 exemplo(s): inserir-manualmente-dados-do-pncp-na-fonte, pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra, relatorio-de-logs-da-integracao-com-o-pncp

| Campo | Visto em |
|---|---|
| `ambiente` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra, relatorio-de-logs-da-integracao-com-o-pncp |
| `anoRegistroPncp` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra, relatorio-de-logs-da-integracao-com-o-pncp |
| `cnpjOrgao` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |
| `codUnidadeCompradora` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |
| `dadosEnvio` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |
| `dadosEnvioHash` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |
| `dadosRetorno` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |
| `dataHoraAlteracao` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |
| `dataHoraCriacao` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra, relatorio-de-logs-da-integracao-com-o-pncp |
| `descricaoNegocio` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra, relatorio-de-logs-da-integracao-com-o-pncp |
| `entidade.id` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |
| `id` | inserir-manualmente-dados-do-pncp-na-fonte, pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |
| `idDado` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra, relatorio-de-logs-da-integracao-com-o-pncp |
| `idRegistroPai` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |
| `operacao` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra, relatorio-de-logs-da-integracao-com-o-pncp |
| `sequencialRegistroPncp` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra, relatorio-de-logs-da-integracao-com-o-pncp |
| `sistema` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |
| `situacao` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra, relatorio-de-logs-da-integracao-com-o-pncp |
| `tipoDado` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra, relatorio-de-logs-da-integracao-com-o-pncp |
| `tipoRegistro` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |
| `urlRegistroPncp` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |
| `usuarioAlteracao` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |
| `usuarioCriacao` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra, relatorio-de-logs-da-integracao-com-o-pncp |
| `uuidEnvio` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |
| `versaoEnvio` | pncp-limpeza-fonte-de-controle-excluir-numero-ano-de-compra |

## Dados.compras.v1.procAdmSolicitacaoCompra

Usado em 4 exemplo(s): ata-oficial-de-registro-de-precos-pm-resende, importacao-de-dados-de-dfd-layout-plano-de-compras-rj, quadro-comparativo-de-precos-por-organograma, saldo-da-ata-de-registro-de-preco-por-organograma-rj

| Campo | Visto em |
|---|---|
| `processoAdministrativo.camposAdicionais.DFD.grau_prioridade` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj |
| `processoAdministrativo.dataProcesso` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj, saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `processoAdministrativo.entidade.nome` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj |
| `processoAdministrativo.formaContratacao.responsavel.id` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj |
| `processoAdministrativo.id` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj |
| `processoAdministrativo.justificativa` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj |
| `processoAdministrativo.numeroProcesso` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj, saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `processoAdministrativo.objeto` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj |
| `processoAdministrativo.parametroExercicio.exercicio` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj |
| `solicitacaoCompra.codSolicitacao` | ata-oficial-de-registro-de-precos-pm-resende |
| `solicitacaoCompra.entidadeGestora.id` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj |
| `solicitacaoCompra.id` | quadro-comparativo-de-precos-por-organograma, saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacaoCompra.nomeSolicitante` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj |
| `solicitacaoCompra.organograma.descricao` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj, quadro-comparativo-de-precos-por-organograma |
| `solicitacaoCompra.organograma.id` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj, quadro-comparativo-de-precos-por-organograma |
| `solicitacaoCompra.organograma.nivel` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj |
| `solicitacaoCompra.organograma.numero` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj, quadro-comparativo-de-precos-por-organograma |
| `solicitacaoCompra.parametroExercicio.exercicio` | ata-oficial-de-registro-de-precos-pm-resende |
| `solicitacaoCompra.quantidade` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj |
| `solicitacaoCompra.valorTotal` | importacao-de-dados-de-dfd-layout-plano-de-compras-rj |

## Dados.compras.v1.procAdmTexto

Usado em 2 exemplo(s): custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, integracao-portal-de-compras-publicas

| Campo | Visto em |
|---|---|
| `anexo.chaveNegocioOrigem` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `anexo.extensaoType` | integracao-portal-de-compras-publicas |
| `anexo.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `anexo.identificadorOrigem` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `anexo.nome` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `anexo.tipoProcessoOrigem` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `processoAdministrativoTexto.conteudo` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `processoAdministrativoTexto.tipoTexto.classificacao` | integracao-portal-de-compras-publicas |
| `processoAdministrativoTexto.tipoTexto.descricao` | integracao-portal-de-compras-publicas |
| `processoAdministrativoTexto.titulo` | integracao-portal-de-compras-publicas |
| `urlAnexo` | integracao-portal-de-compras-publicas |

## Dados.compras.v1.processoAdministrativoEntidadeParticipante

Usado em 1 exemplo(s): edital-dos-processos-administrativos

| Campo | Visto em |
|---|---|
| `entidade.cnpj` | edital-dos-processos-administrativos |
| `entidade.id` | edital-dos-processos-administrativos |
| `entidade.nome` | edital-dos-processos-administrativos |
| `entidade.sigla` | edital-dos-processos-administrativos |
| `id` | edital-dos-processos-administrativos |
| `processoAdministrativo.id` | edital-dos-processos-administrativos |
| `processoAdministrativo.numeroProcesso` | edital-dos-processos-administrativos |
| `tipoinsercao` | edital-dos-processos-administrativos |

## Dados.compras.v1.processoAdministrativoEntidadeParticipanteItem

Usado em 5 exemplo(s): ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-v2, controle-de-saldos-do-registro-de-preco, detalhamento-dos-itens-do-processo-por-despesa, termo-de-homologacao-e-adjudicacao-unificado

| Campo | Visto em |
|---|---|
| `entidade.bairro` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii |
| `entidade.cep` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii |
| `entidade.cnpj` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii |
| `entidade.endereco` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii |
| `entidade.id` | ata-de-registro-de-preco-v2 |
| `entidade.nome` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-v2 |
| `entidade.numero` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii |
| `entidadeParticipante.entidade.bairro` | detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.entidade.cep` | detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.entidade.cnpj` | detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.entidade.email` | detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.entidade.endereco` | detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.entidade.id` | ata-de-registro-de-preco-v2, detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.entidade.nome` | ata-de-registro-de-preco-compra-por-fornecedor-modelo-ii, ata-de-registro-de-preco-v2, detalhamento-dos-itens-do-processo-por-despesa, termo-de-homologacao-e-adjudicacao-unificado |
| `entidadeParticipante.entidade.nomeEstado` | detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.entidade.nomeMunicipio` | detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.entidade.numero` | detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.entidade.site` | detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.entidade.telefone` | detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.id` | controle-de-saldos-do-registro-de-preco, detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.processoAdministrativo.formaContratacao.modalidade.descricao` | detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.processoAdministrativo.id` | detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.processoAdministrativo.numeroProcesso` | detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.processoAdministrativo.parametroExercicio.exercicio` | detalhamento-dos-itens-do-processo-por-despesa |
| `entidadeParticipante.processoAdministrativo.situacao` | termo-de-homologacao-e-adjudicacao-unificado |
| `entidadeParticipante.processoAdministrativo.valorTotalItens` | detalhamento-dos-itens-do-processo-por-despesa |
| `id` | ata-de-registro-de-preco-v2 |
| `item.especificacao.codigoEspecificacao` | detalhamento-dos-itens-do-processo-por-despesa |
| `item.especificacao.descricao` | detalhamento-dos-itens-do-processo-por-despesa |
| `item.especificacao.id` | controle-de-saldos-do-registro-de-preco, detalhamento-dos-itens-do-processo-por-despesa |
| `item.id` | ata-de-registro-de-preco-v2, detalhamento-dos-itens-do-processo-por-despesa |
| `item.material.codigoMaterial` | detalhamento-dos-itens-do-processo-por-despesa |
| `item.material.descricao` | detalhamento-dos-itens-do-processo-por-despesa, termo-de-homologacao-e-adjudicacao-unificado |
| `item.material.descricaoCompleta` | ata-de-registro-de-preco-v2 |
| `item.material.unidadeMedida.simbolo` | detalhamento-dos-itens-do-processo-por-despesa |
| `item.numero` | ata-de-registro-de-preco-v2, controle-de-saldos-do-registro-de-preco, detalhamento-dos-itens-do-processo-por-despesa, termo-de-homologacao-e-adjudicacao-unificado |
| `item.procAdmItem.configuracao.valorUnitario` | detalhamento-dos-itens-do-processo-por-despesa |
| `item.quantidade` | ata-de-registro-de-preco-v2, detalhamento-dos-itens-do-processo-por-despesa, termo-de-homologacao-e-adjudicacao-unificado |
| `item.total` | detalhamento-dos-itens-do-processo-por-despesa, termo-de-homologacao-e-adjudicacao-unificado |
| `quantidadeDistribuida` | ata-de-registro-de-preco-v2, controle-de-saldos-do-registro-de-preco, termo-de-homologacao-e-adjudicacao-unificado |

## Dados.compras.v1.processoadministrativoitemdivisaoorganograma

Usado em 1 exemplo(s): detalhamento-dos-itens-do-processo-por-despesa

| Campo | Visto em |
|---|---|
| `organograma.configuracao.id` | detalhamento-dos-itens-do-processo-por-despesa |
| `organograma.configuracao.mascara` | detalhamento-dos-itens-do-processo-por-despesa |
| `organograma.descricao` | detalhamento-dos-itens-do-processo-por-despesa |
| `organograma.numero` | detalhamento-dos-itens-do-processo-por-despesa |
| `processoAdministrativoEntidadeParticipanteItem.entidadeParticipante.id` | detalhamento-dos-itens-do-processo-por-despesa |
| `processoAdministrativoItem.configuracao.processoAdministrativo.numeroProcesso` | detalhamento-dos-itens-do-processo-por-despesa |
| `processoAdministrativoItem.configuracao.processoAdministrativo.parametroExercicio.exercicio` | detalhamento-dos-itens-do-processo-por-despesa |
| `processoAdministrativoItem.configuracao.valorUnitario` | detalhamento-dos-itens-do-processo-por-despesa |
| `processoAdministrativoItem.id` | detalhamento-dos-itens-do-processo-por-despesa |
| `processoAdministrativoItem.material.codigoMaterial` | detalhamento-dos-itens-do-processo-por-despesa |
| `processoAdministrativoItem.material.descricao` | detalhamento-dos-itens-do-processo-por-despesa |
| `processoAdministrativoItem.materialEspecificacao.codigoEspecificacao` | detalhamento-dos-itens-do-processo-por-despesa |
| `processoAdministrativoItem.materialEspecificacao.descricao` | detalhamento-dos-itens-do-processo-por-despesa |
| `processoAdministrativoItem.numero` | detalhamento-dos-itens-do-processo-por-despesa |
| `processoAdministrativoItem.total` | detalhamento-dos-itens-do-processo-por-despesa |
| `quantidadeContratada` | detalhamento-dos-itens-do-processo-por-despesa |
| `quantidadeDistribuida` | detalhamento-dos-itens-do-processo-por-despesa |

## Dados.compras.v1.processosAdministrativoGlobal

Usado em 6 exemplo(s): ata-da-sessao-publica-do-pregao-presencial-unificado, controle-de-itens-licitados, demonstrativo-de-economicidade, relacao-de-processos-administrativos-por-modalidade, relacao-de-processos-administrativos-por-modalidade-rj, termo-de-homologacao-e-adjudicacao-unificado

| Campo | Visto em |
|---|---|
| `id` | controle-de-itens-licitados, relacao-de-processos-administrativos-por-modalidade, relacao-de-processos-administrativos-por-modalidade-rj |
| `item.configuracao.valorTotal` | controle-de-itens-licitados |
| `item.material.id` | controle-de-itens-licitados |
| `marca` | ata-da-sessao-publica-do-pregao-presencial-unificado |
| `participante.fornecedor.id` | controle-de-itens-licitados |
| `participante.fornecedor.pessoa.cpfCnpj` | controle-de-itens-licitados, demonstrativo-de-economicidade |
| `participante.fornecedor.pessoa.nome` | ata-da-sessao-publica-do-pregao-presencial-unificado, controle-de-itens-licitados, demonstrativo-de-economicidade, relacao-de-processos-administrativos-por-modalidade (+1) |
| `participante.id` | ata-da-sessao-publica-do-pregao-presencial-unificado, controle-de-itens-licitados, demonstrativo-de-economicidade, relacao-de-processos-administrativos-por-modalidade (+2) |
| `participante.representanteLegal` | ata-da-sessao-publica-do-pregao-presencial-unificado |
| `participante.situacaoDocumentacaoType` | ata-da-sessao-publica-do-pregao-presencial-unificado |
| `processoAdministrativo.formaJulgamento.tipoJulgamento` | controle-de-itens-licitados |
| `processoAdministrativo.id` | controle-de-itens-licitados, relacao-de-processos-administrativos-por-modalidade, relacao-de-processos-administrativos-por-modalidade-rj |
| `processoAdministrativo.parametroExercicio.exercicio` | relacao-de-processos-administrativos-por-modalidade, relacao-de-processos-administrativos-por-modalidade-rj |
| `quantidade` | controle-de-itens-licitados |
| `situacao` | relacao-de-processos-administrativos-por-modalidade, relacao-de-processos-administrativos-por-modalidade-rj, termo-de-homologacao-e-adjudicacao-unificado |
| `valorTotal` | ata-da-sessao-publica-do-pregao-presencial-unificado, controle-de-itens-licitados, relacao-de-processos-administrativos-por-modalidade, relacao-de-processos-administrativos-por-modalidade-rj |
| `valorUnitarioPercentual` | controle-de-itens-licitados |

## Dados.compras.v1.processosAdministrativos

Usado em 103 exemplo(s): agenda-de-licitacoes, agenda-de-licitacoes-pmr, alterar-exige-registro-da-anvisa, alterar-tipo-da-cota-dos-itens-em-lote-rj, ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-credenciamento-modelo-ii, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj ...

| Campo | Visto em |
|---|---|
| `anoAta` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, ata-de-sessao-publica-licitacao-fracassada |
| `anoCompraPncp` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `anoProtocolo` | agenda-de-licitacoes, agenda-de-licitacoes-pmr, auditoria-tcerj-relacao-de-processos-licitatorios-na-lei-14-133-2021, bbmnet-exportacao-resumido-por-processo (+8) |
| `anoSequencial` | relacao-dos-itens-do-processo-licitatorio-para-cotacao-rj |
| `camposAdicionais.SEI.numero_SEI` | termo-de-homologacao-e-adjudicacao-licitacao-deserta-e-fracassada |
| `camposAdicionais.integracao_PCP.aplicar147` | integracao-portal-de-compras-publicas |
| `camposAdicionais.integracao_PCP.dataLimiteEsclarecimento` | integracao-portal-de-compras-publicas |
| `camposAdicionais.integracao_PCP.dataLimiteImpugnacao` | integracao-portal-de-compras-publicas |
| `camposAdicionais.integracao_PCP.equipeDeApoio` | integracao-portal-de-compras-publicas |
| `camposAdicionais.integracao_PCP.exigeGarantia` | integracao-portal-de-compras-publicas |
| `camposAdicionais.integracao_PCP.tratamentoFaseLance` | integracao-portal-de-compras-publicas |
| `camposAdicionais.padrao.registroANVISA` | ata-de-registro-de-preco-rj, custom-ata-de-registro-de-precos, custom-itens-de-proposta-do-processo-administrativo-que-precisam-de-registro-da-anvisa |
| `classificacao` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-licitados, quadro-comparativo-de-precos-itens-por-lote-rj |
| `classificacao.lote.numeroLote` | ata-de-sessao-de-amostras-do-processo-administrativo |
| `classificacao.participante.fornecedor.pessoa.nome` | ata-de-sessao-de-amostras-do-processo-administrativo |
| `cnpjCompraPncp` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `configuracao.entidade.id` | geracao-de-dfds-por-historico-de-contratacao |
| `configuracao.id` | alterar-exige-registro-da-anvisa, alterar-tipo-da-cota-dos-itens-em-lote-rj, integracao-portal-de-compras-publicas |
| `configuracao.material.codigoMaterial` | exportacao-de-dados-de-dfd-layout-pca-analitico-rj |
| `configuracao.material.descricao` | exportacao-de-dados-de-dfd-layout-pca-analitico-rj, relatorio-de-desagio-do-processo |
| `configuracao.material.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, integracao-portal-de-compras-publicas, relatorio-de-desagio-do-processo |
| `configuracao.material.unidadeMedida.simbolo` | atos-juridicos-3-1-4-importacao-itens-lotes, exportacao-de-dados-de-dfd-layout-pca-analitico-rj |
| `configuracao.materialEspecificacao.descricao` | alterar-exige-registro-da-anvisa, alterar-tipo-da-cota-dos-itens-em-lote-rj, exportacao-de-dados-de-dfd-layout-pca-analitico-rj, relatorio-de-desagio-do-processo |
| `configuracao.materialEspecificacao.descricaoCompleta` | integracao-portal-de-compras-publicas |
| `configuracao.materialEspecificacao.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, relatorio-de-desagio-do-processo |
| `configuracao.processoAdministrativo.anoProtocolo` | relacao-de-itens-desertos-fracassados-e-cancelados-do-processo-administrativo-rj, relatorio-de-desagio-do-processo |
| `configuracao.processoAdministrativo.dataProcesso` | controle-de-itens-licitados, exportacao-de-dados-de-dfd-layout-pca-analitico-rj, geracao-de-dfds-por-historico-de-contratacao, importacao-de-dados-de-dfd-layout-plano-de-compras-rj (+3) |
| `configuracao.processoAdministrativo.formaContratacao.anoSequencial` | bbmnet-importacao, bbmnet-importacao-mudanca-de-parametros, bbmnet-importacao-mudanca-de-parametros-rj, bbmnet-importacao-rj (+1) |
| `configuracao.processoAdministrativo.formaContratacao.dataAberturaEnvelope` | exportacao-de-dados-de-dfd-layout-pca-analitico-rj, importacao-de-dados-de-dfd-layout-plano-de-compras-rj, relatorio-de-desagio-do-processo |
| `configuracao.processoAdministrativo.formaContratacao.modalidade.descricao` | relatorio-de-desagio-do-processo, termo-de-homologacao-e-adjudicacao-licitacao-deserta-e-fracassada |
| `configuracao.processoAdministrativo.formaContratacao.modalidade.modalidadeLegal` | bbmnet-importacao, bbmnet-importacao-mudanca-de-parametros, bbmnet-importacao-mudanca-de-parametros-rj, bbmnet-importacao-rj |
| `configuracao.processoAdministrativo.formaContratacao.modalidade.sigla` | termo-de-homologacao-e-adjudicacao-licitacao-deserta-e-fracassada |
| `configuracao.processoAdministrativo.formaContratacao.numeroSequencial` | bbmnet-importacao, bbmnet-importacao-mudanca-de-parametros, bbmnet-importacao-mudanca-de-parametros-rj, bbmnet-importacao-rj (+1) |
| `configuracao.processoAdministrativo.formaContratacao.registroPreco` | bbmnet-importacao, bbmnet-importacao-mudanca-de-parametros, bbmnet-importacao-mudanca-de-parametros-rj, bbmnet-importacao-rj (+2) |
| `configuracao.processoAdministrativo.formaJulgamento.tipoJulgamento` | ata-da-sessao-publica-do-pregao-presencial-unificado |
| `configuracao.processoAdministrativo.id` | alterar-exige-registro-da-anvisa, bbmnet-exportacao-resumido-por-processo, bbmnet-exportacao-resumido-por-processo-rj, controle-de-itens-licitados (+9) |
| `configuracao.processoAdministrativo.justificativa` | exportacao-de-dados-de-dfd-layout-pca-analitico-rj, importacao-de-dados-de-dfd-layout-plano-de-compras-rj, integracao-portal-de-compras-publicas |
| `configuracao.processoAdministrativo.localEntrega.descricao` | bbmnet-importacao, bbmnet-importacao-mudanca-de-parametros, bbmnet-importacao-mudanca-de-parametros-rj, bbmnet-importacao-rj |
| `configuracao.processoAdministrativo.numeroProcesso` | bbmnet-importacao, bbmnet-importacao-mudanca-de-parametros, bbmnet-importacao-mudanca-de-parametros-rj, bbmnet-importacao-rj (+13) |
| `configuracao.processoAdministrativo.numeroProtocolo` | relacao-de-itens-desertos-fracassados-e-cancelados-do-processo-administrativo-rj, relatorio-de-desagio-do-processo |
| `configuracao.processoAdministrativo.objeto` | exportacao-de-dados-de-dfd-layout-pca-analitico-rj, geracao-de-dfds-por-historico-de-contratacao, importacao-de-dados-de-dfd-layout-plano-de-compras-rj, termo-de-homologacao-e-adjudicacao-licitacao-deserta-e-fracassada |
| `configuracao.processoAdministrativo.parametroExercicio.exercicio` | controle-de-itens-licitados, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, exportacao-de-dados-de-dfd-layout-pca-analitico-rj, geracao-de-dfds-por-historico-de-contratacao (+8) |
| `configuracao.processoAdministrativo.prazoEntrega.descricao` | bbmnet-importacao, bbmnet-importacao-mudanca-de-parametros, bbmnet-importacao-mudanca-de-parametros-rj, bbmnet-importacao-rj (+2) |
| `configuracao.processoAdministrativo.situacao` | relacao-de-itens-desertos-fracassados-e-cancelados-do-processo-administrativo, relatorio-de-desagio-do-processo, termo-de-homologacao-e-adjudicacao-licitacao-deserta-e-fracassada |
| `configuracao.quantidade` | alterar-exige-registro-da-anvisa, alterar-tipo-da-cota-dos-itens-em-lote-rj, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado (+21) |
| `configuracao.situacao` | edital-dos-processos-administrativos, exportacao-de-dados-de-dfd-layout-pca-analitico-rj, importacao-de-dados-de-dfd-layout-plano-de-compras-rj, termo-de-homologacao-e-adjudicacao-licitacao-deserta-e-fracassada |
| `configuracao.situacaoDivisao` | edital-dos-processos-administrativos |
| `configuracao.tipoBeneficio` | edital-dos-processos-administrativos, termo-de-referencia |
| `configuracao.valorTotal` | alterar-exige-registro-da-anvisa, alterar-tipo-da-cota-dos-itens-em-lote-rj, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado (+21) |
| `configuracao.valorUnitario` | alterar-exige-registro-da-anvisa, alterar-tipo-da-cota-dos-itens-em-lote-rj, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado (+23) |
| `controleSaldo` | controle-de-saldos-do-registro-de-preco, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-por-lote-rj |
| `cpfRepresentante` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-v2 (+5) |
| `dataAberturaEnvelope` | relacao-dos-itens-do-processo-licitatorio-para-cotacao-rj |
| `dataHoraAbertura` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-sessao-publica-licitacao-fracassada, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `dataHoraAndamento` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-credenciamento-modelo-ii, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj (+3) |
| `dataProcesso` | agenda-de-licitacoes, agenda-de-licitacoes-pmr, ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao (+23) |
| `declaracaoMPE` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `descricao` | ata-da-sessao-publica-do-pregao-presencial-unificado, bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura (+3) |
| `despesa.descricao` | autorizacao-de-abertura-de-processo, autorizacao-de-abertura-de-processo-rj, detalhamento-dos-itens-do-processo-por-despesa, itens-desertos-rj (+6) |
| `despesa.entidade.id` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `despesa.entidade.nome` | autorizacao-de-abertura-de-processo, autorizacao-de-abertura-de-processo-rj |
| `despesa.id` | detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `despesa.idDespesaCtb` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `despesa.mascara` | autorizacao-de-abertura-de-processo, autorizacao-de-abertura-de-processo-rj, detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos (+8) |
| `despesa.mascaraFormatada` | detalhamento-dos-itens-do-processo-por-despesa |
| `despesa.natureza` | detalhamento-dos-itens-do-processo-por-despesa |
| `despesa.numeroDespesa` | detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `despesa.organograma` | autorizacao-de-abertura-de-processo, autorizacao-de-abertura-de-processo-rj, detalhamento-dos-itens-do-processo-por-despesa |
| `despesa.parametroExercicio.configOrgan.mascara` | detalhamento-dos-itens-do-processo-por-despesa |
| `despesa.parametroExercicio.exercicio` | detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `despesa.recursoContabil.descricao` | detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `despesa.recursoContabil.id` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `despesa.recursoContabil.numero` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `despesa.recursoContabil.numeroFormatado` | detalhamento-dos-itens-do-processo-por-despesa, edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `dhAto` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, edital-dos-processos-administrativos, gerador-do-arquivo-do-bps-fmsr, processos-homologados-por-periodo-rj (+6) |
| `dhCredenciamento` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `entidade.bairro` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-sessao-de-amostras-do-processo-administrativo (+18) |
| `entidade.cep` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-sessao-de-amostras-do-processo-administrativo (+14) |
| `entidade.cnpj` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-sessao-de-amostras-do-processo-administrativo (+15) |
| `entidade.codigoTce` | processos-homologados-por-periodo-rj |
| `entidade.complemento` | ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, bbmnet-exportacao-resumido-por-processo, bbmnet-exportacao-resumido-por-processo-rj (+6) |
| `entidade.email` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, processos-homologados-por-periodo-rj (+7) |
| `entidade.endereco` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-sessao-de-amostras-do-processo-administrativo (+18) |
| `entidade.esfera` | processos-homologados-por-periodo-rj |
| `entidade.fax` | processos-homologados-por-periodo-rj, quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-por-lote-rj |
| `entidade.fusoHorario` | processos-homologados-por-periodo-rj |
| `entidade.horarioAtendimento` | processos-homologados-por-periodo-rj |
| `entidade.id` | ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+20) |
| `entidade.nome` | agenda-de-licitacoes, agenda-de-licitacoes-pmr, ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao (+34) |
| `entidade.nomeEstado` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-sessao-de-amostras-do-processo-administrativo (+9) |
| `entidade.nomeMunicipio` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-sessao-de-amostras-do-processo-administrativo (+17) |
| `entidade.numero` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-sessao-de-amostras-do-processo-administrativo (+18) |
| `entidade.rpps` | processos-homologados-por-periodo-rj |
| `entidade.sigla` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-sessao-de-amostras-do-processo-administrativo, processos-homologados-por-periodo-rj |
| `entidade.site` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, processos-homologados-por-periodo-rj (+7) |
| `entidade.telefone` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-sessao-de-amostras-do-processo-administrativo (+14) |
| `especificacao.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `formaContratacao.anoSequencial` | agenda-de-licitacoes, agenda-de-licitacoes-pmr, ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao (+16) |
| `formaContratacao.beneficiaMPELocais` | integracao-portal-de-compras-publicas |
| `formaContratacao.dataAberturaEnvelope` | agenda-de-licitacoes, agenda-de-licitacoes-pmr, ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao (+8) |
| `formaContratacao.dataFinalRecebimentoEnvelope` | ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, integracao-portal-de-compras-publicas |
| `formaContratacao.dataInicioRecebimentoEnvelope` | ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, integracao-portal-de-compras-publicas |
| `formaContratacao.dtFormaContratacao` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `formaContratacao.fundamentacaoLegal.ano` | ata-da-sessao-publica-do-pregao-presencial-unificado, edital-dos-processos-administrativos, integracao-portal-de-compras-publicas, relacao-dos-processos-administrativos |
| `formaContratacao.fundamentacaoLegal.artigo` | ata-da-sessao-publica-do-pregao-presencial-unificado, edital-dos-processos-administrativos, integracao-portal-de-compras-publicas, relacao-dos-processos-administrativos |
| `formaContratacao.fundamentacaoLegal.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `formaContratacao.fundamentacaoLegal.inciso` | ata-da-sessao-publica-do-pregao-presencial-unificado, edital-dos-processos-administrativos, integracao-portal-de-compras-publicas, relacao-dos-processos-administrativos |
| `formaContratacao.fundamentacaoLegal.lei` | ata-da-sessao-publica-do-pregao-presencial-unificado, edital-dos-processos-administrativos, integracao-portal-de-compras-publicas, relacao-dos-processos-administrativos |
| `formaContratacao.id` | quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-licitados, quadro-comparativo-de-precos-itens-por-lote-rj |
| `formaContratacao.membroComissao.atribuicao` | ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, integracao-portal-de-compras-publicas |
| `formaContratacao.membroComissao.comissaoLicitacao.ato.dataCriacao` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-sessao-de-amostras-do-processo-administrativo |
| `formaContratacao.membroComissao.comissaoLicitacao.ato.dataPublicacao` | listagem-de-itens-vencedores-do-processo-administrativo |
| `formaContratacao.membroComissao.comissaoLicitacao.ato.numeroAto` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-sessao-de-amostras-do-processo-administrativo, listagem-de-itens-vencedores-do-processo-administrativo |
| `formaContratacao.membroComissao.comissaoLicitacao.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `formaContratacao.membroComissao.id` | ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `formaContratacao.membroComissao.responsavel.pessoa.cpfCnpj` | integracao-portal-de-compras-publicas |
| `formaContratacao.membroComissao.responsavel.pessoa.nome` | ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj |
| `formaContratacao.modalidade.descricao` | agenda-de-licitacoes, agenda-de-licitacoes-pmr, ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao (+13) |
| `formaContratacao.modalidade.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, relacao-dos-processos-por-data-e-hora-de-julgamento |
| `formaContratacao.modalidade.modalidadeLegal` | agenda-de-licitacoes, agenda-de-licitacoes-pmr, auditoria-tcerj-relacao-de-processos-licitatorios-na-lei-14-133-2021, exportacaodadosprocessos (+5) |
| `formaContratacao.modalidade.sigla` | edital-dos-processos-administrativos, quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-licitados, quadro-comparativo-de-precos-itens-por-lote-rj (+1) |
| `formaContratacao.modoDisputa` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `formaContratacao.mpeLocalPrioridadeSobreRegional` | integracao-portal-de-compras-publicas |
| `formaContratacao.numeroChamadaPublica` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `formaContratacao.numeroSequencial` | agenda-de-licitacoes, agenda-de-licitacoes-pmr, ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao (+22) |
| `formaContratacao.processoAdministrativo.formaContratacao.modalidade.sigla` | agenda-de-licitacoes, agenda-de-licitacoes-pmr |
| `formaContratacao.processoAdministrativo.numeroProcesso` | auditoria-tcerj-relacao-de-processos-licitatorios-na-lei-14-133-2021 |
| `formaContratacao.processoAdministrativo.numeroProtocolo` | auditoria-tcerj-relacao-de-processos-licitatorios-na-lei-14-133-2021 |
| `formaContratacao.propostaEmpresaNaoSaoMpe` | integracao-portal-de-compras-publicas |
| `formaContratacao.registroPreco` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, edital-dos-processos-administrativos, gerador-do-arquivo-do-bps-fmsr, integracao-portal-de-compras-publicas (+1) |
| `formaContratacao.responsavel.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `formaContratacao.responsavel.pessoa.cpfCnpj` | integracao-portal-de-compras-publicas |
| `formaContratacao.responsavel.pessoa.nome` | ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj |
| `formaContratacao.tipoContratacao` | agenda-de-licitacoes, agenda-de-licitacoes-pmr, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, edital-dos-processos-administrativos (+2) |
| `formaJulgamento.descricao` | ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, autorizacao-de-abertura-de-processo, autorizacao-de-abertura-de-processo-rj (+4) |
| `formaJulgamento.formaEspecial` | integracao-portal-de-compras-publicas, quadro-comparativo-de-precos-itens-licitados, relatorio-para-publicacao-na-imprensa-oficial-processos-homologados |
| `formaJulgamento.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `formaJulgamento.tipoJulgamento` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-sessao-de-amostras-do-processo-administrativo (+7) |
| `formaJulgamento.tipoLicitacao` | integracao-portal-de-compras-publicas |
| `formaPagamento.descricao` | ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-registro-de-preco-por-fornecedor, exportar-itens-do-processo-excel |
| `formaPagamento.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `fornecedor.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `fornecedor.pessoa.cpfCnpj` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-registro-de-preco-por-fornecedor (+1) |
| `fornecedor.pessoa.id` | ata-de-registro-de-preco-por-fornecedor, itens-desertos-rj, termo-de-homologacao-e-adjudicacao-itens-fracassados-desertos-rj |
| `fornecedor.pessoa.nome` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-registro-de-preco-por-fornecedor (+3) |
| `fornecedor.responsavel.cargo.nome` | ata-oficial-de-registro-de-precos-pm-resende |
| `id` | agenda-de-licitacoes, agenda-de-licitacoes-pmr, ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-credenciamento-modelo-ii (+46) |
| `id.processoAdministrativoItem.configuracao.id` | integracao-portal-de-compras-publicas |
| `id.processoAdministrativoItem.configuracao.materialEspecificacao.descricaoCompleta` | integracao-portal-de-compras-publicas |
| `id.processoAdministrativoItem.configuracao.quantidade` | integracao-portal-de-compras-publicas |
| `id.processoAdministrativoItem.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, demonstrativo-de-economicidade, integracao-portal-de-compras-publicas |
| `id.processoAdministrativoItem.material.classificacao` | integracao-portal-de-compras-publicas |
| `id.processoAdministrativoItem.material.descricao` | bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj, integracao-portal-de-compras-publicas |
| `id.processoAdministrativoItem.material.descricaoCompleta` | bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj, integracao-portal-de-compras-publicas |
| `id.processoAdministrativoItem.material.id` | controle-de-itens-licitados |
| `id.processoAdministrativoItem.material.tipoMaterial` | integracao-portal-de-compras-publicas |
| `id.processoAdministrativoItem.material.unidadeMedida.nome` | bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj |
| `id.processoAdministrativoItem.material.unidadeMedida.simbolo` | bbmnet-exportacao-resumido-por-lote-rj, integracao-portal-de-compras-publicas |
| `id.processoAdministrativoItem.numero` | bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, demonstrativo-de-economicidade (+1) |
| `id.processoAdministrativoItem.percentual` | bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj, integracao-portal-de-compras-publicas |
| `id.processoAdministrativoItem.quantidade` | bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj, demonstrativo-de-economicidade, integracao-portal-de-compras-publicas |
| `id.processoAdministrativoItem.tipoParticipacao` | bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj, integracao-portal-de-compras-publicas |
| `id.processoAdministrativoItem.total` | bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj, demonstrativo-de-economicidade, integracao-portal-de-compras-publicas |
| `id.processoAdministrativoLote.descricao` | demonstrativo-de-economicidade |
| `id.processoAdministrativoLote.id` | bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj, controle-de-itens-licitados, demonstrativo-de-economicidade (+1) |
| `id.processoAdministrativoLote.numeroLote` | bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, demonstrativo-de-economicidade (+2) |
| `item.camposAdicionais.padrao.registroANVISA` | ata-de-reuniao-de-julgamento-de-propostas-unificado-rj |
| `item.configuracao.camposAdicionais.padrao.exigeRegistro_ANVISA` | custom-itens-de-proposta-do-processo-administrativo-que-precisam-de-registro-da-anvisa |
| `item.configuracao.quantidade` | quadro-comparativo-de-precos-itens-licitados, relatorio-de-desagio-do-processo |
| `item.configuracao.tipoBeneficio` | quadro-comparativo-de-precos-itens-licitados |
| `item.configuracao.valorTotal` | controle-de-itens-licitados, itens-desertos-rj, processos-homologados-por-periodo-rj, quadro-comparativo-de-precos-itens-licitados (+6) |
| `item.configuracao.valorUnitario` | atos-juridicos-3-1-6-cotacoes-dos-participantes-lotes, quadro-comparativo-de-precos-itens-licitados, relatorio-de-desagio-do-processo |
| `item.id` | demonstrativo-de-economicidade, integracao-portal-de-compras-publicas, quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-fornecedores-vencedores (+3) |
| `item.loteItem.id.processoAdministrativoLote.descricao` | listagem-de-itens-vencedores-do-processo-administrativo, quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-por-lote-rj |
| `item.loteItem.id.processoAdministrativoLote.id` | integracao-portal-de-compras-publicas, quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-por-lote-rj |
| `item.loteItem.id.processoAdministrativoLote.numeroLote` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+16) |
| `item.loteItem.id.processoAdministrativoLote.precoMaximo` | listagem-de-itens-vencedores-do-processo-administrativo, quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-por-lote-rj |
| `item.loteItem.id.processoAdministrativoLote.processoAdministrativo.valorTotalItens` | listagem-de-itens-vencedores-do-processo-administrativo |
| `item.loteItem.id.processoAdministrativoLote.status` | itens-desertos-rj, quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-por-lote-rj, termo-de-homologacao-e-adjudicacao-itens-fracassados-desertos-rj |
| `item.loteItem.id.processoAdministrativoLote.tipoParticipacao` | quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-por-lote-rj |
| `item.material.codigoMaterial` | listagem-de-itens-vencedores-do-processo-administrativo, relacao-de-vencedores, relatorio-de-desagio-do-processo, relatorio-de-proposta-comercial-definitiva (+1) |
| `item.material.descricao` | ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, atos-juridicos-4-1-2-itens-da-dispensa (+13) |
| `item.material.descricaoCompleta` | quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-por-lote-rj, relatorio-de-proposta-comercial-definitiva, relatorio-de-proposta-comercial-definitiva-rj (+1) |
| `item.material.id` | controle-de-itens-licitados, saldo-de-contratacoes-por-processo-administrativo |
| `item.material.unidadeMedida.simbolo` | ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, atos-juridicos-4-1-2-itens-da-dispensa (+12) |
| `item.materialEspecificacao.codigoEspecificacao` | listagem-de-itens-vencedores-do-processo-administrativo |
| `item.materialEspecificacao.descricao` | ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, integracao-portal-de-compras-publicas (+13) |
| `item.materialEspecificacao.descricaoCompleta` | quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-por-lote-rj, relatorio-de-proposta-comercial-definitiva, relatorio-de-proposta-comercial-definitiva-rj (+1) |
| `item.materialEspecificacao.id` | saldo-de-contratacoes-por-processo-administrativo |
| `item.materialEspecificacao.unidadeMedida.simbolo` | quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-por-lote-rj |
| `item.numero` | ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, atos-juridicos-3-1-6-cotacoes-dos-participantes-itens (+23) |
| `item.quantidade` | quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-fornecedores-vencedores, quadro-comparativo-de-precos-itens-licitados, quadro-comparativo-de-precos-itens-por-lote-rj |
| `item.status` | quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-por-lote-rj, saldo-de-contratacoes-por-processo-administrativo, termo-de-homologacao-e-adjudicacao-itens-fracassados-desertos-rj (+1) |
| `item.total` | demonstrativo-de-economicidade, itens-desertos-rj, listagem-de-itens-vencedores-do-processo-administrativo, processos-homologados-por-periodo-rj (+9) |
| `itemProcesso.especificacao.descricao` | ata-de-sessao-de-amostras-do-processo-administrativo |
| `itemProcesso.material.descricao` | ata-de-sessao-de-amostras-do-processo-administrativo |
| `itemProcesso.numero` | ata-de-sessao-de-amostras-do-processo-administrativo |
| `itemPropostaParticipante.camposAdicionais.padrao.registroANVISA` | ata-de-reuniao-de-julgamento-de-propostas-unificado-rj |
| `itemPropostaParticipante.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `itemPropostaParticipante.item.configuracao.material.descricao` | ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, itens-desertos-rj (+9) |
| `itemPropostaParticipante.item.configuracao.material.tipoMaterial` | termo-de-homologacao-e-adjudicacao-unificado |
| `itemPropostaParticipante.item.configuracao.material.unidadeMedida.simbolo` | ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, itens-desertos-rj (+8) |
| `itemPropostaParticipante.item.configuracao.materialEspecificacao.descricao` | ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, itens-desertos-rj (+8) |
| `itemPropostaParticipante.item.configuracao.quantidade` | relacao-das-compras-efetuadas-no-mes |
| `itemPropostaParticipante.item.configuracao.situacao` | termo-de-homologacao-e-adjudicacao-unificado |
| `itemPropostaParticipante.item.configuracao.valorTotal` | relacao-das-compras-efetuadas-no-mes |
| `itemPropostaParticipante.item.configuracao.valorUnitario` | quadro-comparativo-de-precos-itens-licitados, relacao-das-compras-efetuadas-no-mes, termo-de-homologacao-e-adjudicacao-unificado |
| `itemPropostaParticipante.item.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, rotina-para-insercao-de-itens-nao-cotados, termo-de-homologacao-e-adjudicacao-unificado |
| `itemPropostaParticipante.item.material.codigoMaterial` | listagem-de-itens-vencedores-do-processo-administrativo, relacao-de-vencedores |
| `itemPropostaParticipante.item.material.descricao` | ata-de-registro-de-preco-por-fornecedor, quadro-comparativo-de-precos-itens-licitados |
| `itemPropostaParticipante.item.material.id` | quadro-comparativo-de-precos-itens-licitados |
| `itemPropostaParticipante.item.material.unidadeMedida.simbolo` | ata-de-registro-de-preco-por-fornecedor, quadro-comparativo-de-precos-itens-licitados, relacao-de-vencedores |
| `itemPropostaParticipante.item.materialEspecificacao.codigoEspecificacao` | listagem-de-itens-vencedores-do-processo-administrativo |
| `itemPropostaParticipante.item.materialEspecificacao.descricao` | ata-de-registro-de-preco-por-fornecedor, relacao-de-vencedores |
| `itemPropostaParticipante.item.numero` | ata-de-registro-de-preco-por-fornecedor, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+13) |
| `itemPropostaParticipante.item.quantidade` | ata-de-registro-de-preco-por-fornecedor |
| `itemPropostaParticipante.item.status` | itens-desertos-rj, relacao-de-vencedores-da-licitacao, termo-de-homologacao-e-adjudicacao-com-itens, termo-de-homologacao-e-adjudicacao-itens-fracassados-desertos-rj (+3) |
| `itemPropostaParticipante.item.total` | listagem-de-itens-vencedores-do-processo-administrativo, processos-homologados-por-periodo-rj, termo-de-homologacao-e-adjudicacao-rj |
| `itemPropostaParticipante.marca` | ata-de-registro-de-preco-por-fornecedor, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+13) |
| `itemPropostaParticipante.participante.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `itemPropostaParticipante.participanteClassificacao.classificacao` | quadro-comparativo-de-precos-itens-licitados |
| `itemPropostaParticipante.participanteClassificacao.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `itemPropostaParticipante.participanteClassificacao.itemPropostaParticipante.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `itemPropostaParticipante.participanteClassificacao.processoAdministrativo.situacao` | termo-de-homologacao-e-adjudicacao-unificado |
| `itemPropostaParticipante.participanteClassificacao.situacao` | ata-de-reuniao-de-julgamento-de-propostas-com-assinante, relacao-de-vencedores |
| `itemPropostaParticipante.quantidade` | ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura (+13) |
| `itemPropostaParticipante.valorTotal` | ata-de-registro-de-preco-por-fornecedor, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+15) |
| `itemPropostaParticipante.valorUnitarioPercentual` | ata-de-registro-de-preco-por-fornecedor, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+14) |
| `justificativa` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `localEntrega.descricao` | ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, autorizacao-de-abertura-de-processo, autorizacao-de-abertura-de-processo-rj (+1) |
| `localEntrega.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `lote.descricao` | listagem-de-itens-vencedores-do-processo-administrativo, quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-por-lote-rj |
| `lote.id` | ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, demonstrativo-de-economicidade (+12) |
| `lote.numeroLote` | ata-de-registro-de-preco-por-fornecedor, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+15) |
| `lote.processoAdministrativo.valorTotalItens` | listagem-de-itens-vencedores-do-processo-administrativo |
| `loteItem.id.processoAdministrativoLote.descricao` | bbmnet-importacao, bbmnet-importacao-mudanca-de-parametros, bbmnet-importacao-mudanca-de-parametros-rj, bbmnet-importacao-rj (+1) |
| `loteItem.id.processoAdministrativoLote.numeroLote` | bbmnet-importacao, bbmnet-importacao-mudanca-de-parametros, bbmnet-importacao-mudanca-de-parametros-rj, bbmnet-importacao-rj (+6) |
| `loteItem.id.processoAdministrativoLote.status` | relacao-de-itens-desertos-fracassados-e-cancelados-do-processo-administrativo, relacao-de-itens-desertos-fracassados-e-cancelados-do-processo-administrativo-rj |
| `marca` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+19) |
| `marca.descricao` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `marca.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `material.camposAdicionais.padrao.apresentacao` | gerador-do-arquivo-do-bps-fmsr |
| `material.camposAdicionais.padrao.ca_mte` | termo-de-referencia |
| `material.camposAdicionais.padrao.cod_unidade_fornecimento` | gerador-do-arquivo-do-bps-fmsr |
| `material.camposAdicionais.padrao.codigo_br` | gerador-do-arquivo-do-bps-fmsr |
| `material.camposAdicionais.padrao.reg_Anvisa` | termo-de-referencia |
| `material.classificacao` | edital-dos-processos-administrativos |
| `material.codigoMaterial` | edital-dos-processos-administrativos, importacao-de-dados-de-dfd-layout-plano-de-compras-rj, integracao-portal-de-compras-publicas, listagem-de-itens-vencedores-do-processo-administrativo (+2) |
| `material.descricao` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+29) |
| `material.descricaoCompleta` | edital-dos-processos-administrativos, exportar-itens-do-processo-excel, integracao-portal-de-compras-publicas, pcp-validador-de-caracteres-unicode-ascii-acentuacao |
| `material.id` | controle-de-itens-licitados, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, importacao-de-dados-de-dfd-layout-plano-de-compras-rj |
| `material.tipoMaterial` | edital-dos-processos-administrativos, integracao-portal-de-compras-publicas |
| `material.unidadeMedida.nome` | bbmnet-exportacao-resumido-por-processo, bbmnet-exportacao-resumido-por-processo-rj, bbmnet-importacao, bbmnet-importacao-mudanca-de-parametros (+2) |
| `material.unidadeMedida.simbolo` | ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, bbmnet-exportacao-resumido-por-processo (+19) |
| `materialEspecificacao.codigoEspecificacao` | edital-dos-processos-administrativos, listagem-de-itens-vencedores-do-processo-administrativo, materiais-especificacao-dos-processos-administrativos-sem-a-informacao-do-catmat-catser |
| `materialEspecificacao.descricao` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+24) |
| `materialEspecificacao.descricaoCompleta` | edital-dos-processos-administrativos, exportar-itens-do-processo-excel, integracao-portal-de-compras-publicas, pcp-validador-de-caracteres-unicode-ascii-acentuacao |
| `materialEspecificacao.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, geracao-de-dfds-por-historico-de-contratacao, importacao-de-dados-de-dfd-layout-plano-de-compras-rj, quadro-comparativo-de-precos-por-organograma |
| `materialEspecificacao.identificadorComprasNet` | materiais-especificacao-dos-processos-administrativos-sem-a-informacao-do-catmat-catser |
| `materialEspecificacao.material.descricao` | rotina-para-insercao-de-itens-nao-cotados |
| `materialEspecificacao.unidadeMedida.simbolo` | relacao-dos-itens-dos-processos-rj, termo-de-referencia |
| `membroComissao.atribuicao` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-credenciamento-modelo-ii, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj (+7) |
| `membroComissao.comissaoLicitacao.ato.dataCriacao` | ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj |
| `membroComissao.comissaoLicitacao.ato.dataPublicacao` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj |
| `membroComissao.comissaoLicitacao.ato.numeroAto` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj |
| `membroComissao.id` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-credenciamento-modelo-ii, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj (+6) |
| `membroComissao.responsavel.cargo.nome` | ata-de-registro-de-preco-por-fornecedor, quadro-comparativo-de-precos-itens-licitados |
| `membroComissao.responsavel.pessoa.id` | quadro-comparativo-de-precos-itens-licitados |
| `membroComissao.responsavel.pessoa.nome` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-credenciamento-modelo-ii, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj (+7) |
| `modalidade.descricao` | relacao-dos-itens-do-processo-licitatorio-para-cotacao-rj |
| `modoDisputa` | classificacao-automatica-classificado-para-lance |
| `nomeRepresentante` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, ata-de-registro-de-preco-v2 (+5) |
| `nroAta` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, ata-de-sessao-publica-licitacao-fracassada |
| `numero` | alterar-exige-registro-da-anvisa, alterar-tipo-da-cota-dos-itens-em-lote-rj, ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-com-assinante (+33) |
| `numeroLote` | ata-da-sessao-publica-do-pregao-presencial-unificado, bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura (+3) |
| `numeroProcesso` | agenda-de-licitacoes, agenda-de-licitacoes-pmr, ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao (+28) |
| `numeroProcessoFiltro` | bbmnet-exportacao-resumido-por-processo, bbmnet-exportacao-resumido-por-processo-rj |
| `numeroProtocolo` | agenda-de-licitacoes, agenda-de-licitacoes-pmr, custom-adicionar-numero-do-processo-no-objeto, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura (+5) |
| `numeroSequencial` | relacao-dos-itens-do-processo-licitatorio-para-cotacao-rj |
| `numeroSequencialCompraPncp` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `numeroSessao` | ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `objeto` | agenda-de-licitacoes, agenda-de-licitacoes-pmr, ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao (+22) |
| `observacao` | atos-juridicos-3-1-5-participantes, autorizacao-de-abertura-de-processo, autorizacao-de-abertura-de-processo-rj, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura (+3) |
| `orcamentoSigiloso` | integracao-portal-de-compras-publicas |
| `parametroExercicio.exercicio` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-sessao-de-amostras-do-processo-administrativo (+19) |
| `parametroExercicio.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `participante.consorcio.cnpj` | quadro-comparativo-de-precos-itens-licitados, termo-de-homologacao-e-adjudicacao-unificado |
| `participante.consorcio.fornecedor.id` | quadro-comparativo-de-precos-itens-licitados |
| `participante.consorcio.fornecedor.pessoa.cpfCnpj` | quadro-comparativo-de-precos-itens-licitados |
| `participante.consorcio.fornecedor.pessoa.nome` | quadro-comparativo-de-precos-itens-licitados |
| `participante.consorcio.nomeConsorcio` | itens-desertos-rj, processos-homologados-por-periodo-rj, relacao-de-vencedores-da-licitacao, termo-de-homologacao-e-adjudicacao-com-itens (+4) |
| `participante.cpfRepresentante` | ata-de-registro-de-preco-rj, relatorio-de-proposta-comercial-definitiva, relatorio-de-proposta-comercial-definitiva-rj |
| `participante.declaracaoMPE` | quadro-comparativo-de-precos-fornecedores-vencedores |
| `participante.fornecedor.id` | controle-de-itens-licitados, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, integracao-portal-de-compras-publicas, quadro-comparativo-de-precos-fornecedores-vencedores (+4) |
| `participante.fornecedor.pessoa.celular` | relatorio-de-proposta-comercial-definitiva, relatorio-de-proposta-comercial-definitiva-rj |
| `participante.fornecedor.pessoa.cpfCnpj` | atos-juridicos-3-1-6-cotacoes-dos-participantes-itens, atos-juridicos-3-1-6-cotacoes-dos-participantes-lotes, atos-juridicos-4-1-2-itens-da-dispensa, controle-de-itens-licitados (+14) |
| `participante.fornecedor.pessoa.email` | relatorio-de-proposta-comercial-definitiva, relatorio-de-proposta-comercial-definitiva-rj |
| `participante.fornecedor.pessoa.id` | ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, itens-desertos-rj (+11) |
| `participante.fornecedor.pessoa.nome` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-credenciamento-modelo-ii, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj (+30) |
| `participante.fornecedor.pessoa.telefone` | relatorio-de-proposta-comercial-definitiva, relatorio-de-proposta-comercial-definitiva-rj |
| `participante.fornecedor.situacao` | ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, itens-desertos-rj (+8) |
| `participante.id` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado, controle-de-itens-licitados, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura (+21) |
| `participante.nomeRepresentante` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-credenciamento-modelo-ii, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj (+7) |
| `participante.representanteLegal` | ata-da-sessao-publica-do-pregao-presencial-unificado, relatorio-de-proposta-comercial-definitiva, relatorio-de-proposta-comercial-definitiva-rj |
| `participante.sedeMpe` | integracao-portal-de-compras-publicas |
| `participante.situacaoDocumentacaoType` | ata-da-sessao-publica-do-pregao-presencial-unificado |
| `participante.tipoParticipacaoType` | quadro-comparativo-de-precos-itens-licitados |
| `participanteClassificacao.classificacao` | integracao-portal-de-compras-publicas, quadro-comparativo-de-precos-fornecedores-vencedores, relatorio-de-proposta-comercial-definitiva, relatorio-de-proposta-comercial-definitiva-rj (+1) |
| `participanteClassificacao.id` | controle-de-itens-licitados, integracao-portal-de-compras-publicas |
| `participanteClassificacao.itemPropostaParticipante.item.id` | quadro-comparativo-de-precos-fornecedores-vencedores |
| `participanteClassificacao.itemPropostaParticipante.item.material.descricao` | quadro-comparativo-de-precos-fornecedores-vencedores |
| `participanteClassificacao.itemPropostaParticipante.item.material.id` | quadro-comparativo-de-precos-fornecedores-vencedores |
| `participanteClassificacao.itemPropostaParticipante.item.material.unidadeMedida` | quadro-comparativo-de-precos-fornecedores-vencedores |
| `participanteClassificacao.itemPropostaParticipante.item.numero` | quadro-comparativo-de-precos-fornecedores-vencedores |
| `participanteClassificacao.itemPropostaParticipante.item.percentual` | quadro-comparativo-de-precos-fornecedores-vencedores |
| `participanteClassificacao.itemPropostaParticipante.item.quantidade` | quadro-comparativo-de-precos-fornecedores-vencedores |
| `participanteClassificacao.itemPropostaParticipante.item.tipoParticipacao` | quadro-comparativo-de-precos-fornecedores-vencedores |
| `participanteClassificacao.itemPropostaParticipante.item.total` | quadro-comparativo-de-precos-fornecedores-vencedores |
| `participanteClassificacao.itemPropostaParticipante.marca` | relacao-de-vencedores |
| `participanteClassificacao.itemPropostaParticipante.valorTotal` | quadro-comparativo-de-precos-fornecedores-vencedores |
| `participanteClassificacao.itemPropostaParticipante.valorUnitarioPercentual` | quadro-comparativo-de-precos-fornecedores-vencedores |
| `participanteClassificacao.lote.numeroLote` | itens-desertos-rj, termo-de-homologacao-e-adjudicacao-itens-fracassados-desertos-rj |
| `participanteClassificacao.lote.precoMaximo` | listagem-de-itens-vencedores-do-processo-administrativo |
| `participanteClassificacao.participante.fornecedor.pessoa.cpfCnpj` | controle-de-itens-licitados |
| `participanteClassificacao.participante.fornecedor.pessoa.nome` | controle-de-itens-licitados |
| `participanteClassificacao.participante.id` | integracao-portal-de-compras-publicas |
| `participanteClassificacao.percentualPropostoDecimal` | itens-desertos-rj, termo-de-homologacao-e-adjudicacao-itens-fracassados-desertos-rj, termo-de-homologacao-e-adjudicacao-unificado, termo-de-ratificacao-rj |
| `participanteClassificacao.situacao` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+17) |
| `percentual` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, edital-dos-processos-administrativos, integracao-portal-de-compras-publicas, relacao-dos-itens-dos-processos-rj (+1) |
| `percentualProposto` | ata-de-reuniao-de-julgamento-de-propostas-unificado, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, listagem-de-itens-vencedores-do-processo-administrativo |
| `percentualPropostoDecimal` | ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, itens-desertos-rj, listagem-de-itens-vencedores-do-processo-administrativo (+7) |
| `prazoEntrega.descricao` | ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-registro-de-preco-por-fornecedor, autorizacao-de-abertura-de-processo (+2) |
| `prazoEntrega.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `prazoEntrega.numDiasMeses` | autorizacao-de-abertura-de-processo, autorizacao-de-abertura-de-processo-rj |
| `precoMaximo` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `procAdmEntidParticItem.entidadeParticipante.entidade.nome` | detalhamento-dos-itens-do-processo-por-despesa |
| `procAdmEntidParticItem.entidadeParticipante.id` | detalhamento-dos-itens-do-processo-por-despesa |
| `procAdmItem.configuracao.processoAdministrativo.numeroProcesso` | detalhamento-dos-itens-do-processo-por-despesa |
| `procAdmItem.configuracao.processoAdministrativo.parametroExercicio.exercicio` | detalhamento-dos-itens-do-processo-por-despesa |
| `procAdmItem.configuracao.valorUnitario` | detalhamento-dos-itens-do-processo-por-despesa |
| `procAdmItem.id` | detalhamento-dos-itens-do-processo-por-despesa |
| `procAdmItem.material.codigoMaterial` | detalhamento-dos-itens-do-processo-por-despesa |
| `procAdmItem.material.descricao` | detalhamento-dos-itens-do-processo-por-despesa |
| `procAdmItem.materialEspecificacao.codigoEspecificacao` | detalhamento-dos-itens-do-processo-por-despesa |
| `procAdmItem.materialEspecificacao.descricao` | detalhamento-dos-itens-do-processo-por-despesa |
| `procAdmItem.materialEspecificacao.id` | detalhamento-dos-itens-do-processo-por-despesa |
| `procAdmItem.numero` | detalhamento-dos-itens-do-processo-por-despesa |
| `processoAdm.id` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `processoAdministrativo.anoProtocolo` | ata-de-sessao-publica-licitacao-fracassada, bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj, itens-desertos-rj (+4) |
| `processoAdministrativo.camposAdicionais.SEI.numero_SEI` | quadro-comparativo-de-precos-itens-licitados-dinamico-rj, termo-de-homologacao-e-adjudicacao-rj |
| `processoAdministrativo.controleSaldo` | ata-de-sessao-publica-licitacao-fracassada |
| `processoAdministrativo.dataProcesso` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+19) |
| `processoAdministrativo.entidade.bairro` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+10) |
| `processoAdministrativo.entidade.cep` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+10) |
| `processoAdministrativo.entidade.cnpj` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+10) |
| `processoAdministrativo.entidade.email` | quadro-comparativo-de-precos-itens-licitados-dinamico-rj, termo-de-homologacao-e-adjudicacao-unificado |
| `processoAdministrativo.entidade.endereco` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+10) |
| `processoAdministrativo.entidade.id` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+10) |
| `processoAdministrativo.entidade.nome` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+11) |
| `processoAdministrativo.entidade.nomeEstado` | quadro-comparativo-de-precos-itens-licitados-dinamico-rj |
| `processoAdministrativo.entidade.nomeMunicipio` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+10) |
| `processoAdministrativo.entidade.numero` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+10) |
| `processoAdministrativo.entidade.site` | quadro-comparativo-de-precos-itens-licitados-dinamico-rj, termo-de-homologacao-e-adjudicacao-unificado |
| `processoAdministrativo.entidade.telefone` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+10) |
| `processoAdministrativo.formaContratacao.anoSequencial` | ata-de-sessao-publica-licitacao-fracassada, bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj, processos-homologados-por-periodo-rj (+8) |
| `processoAdministrativo.formaContratacao.dataAberturaEnvelope` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+11) |
| `processoAdministrativo.formaContratacao.dataFinalRecebimentoEnvelope` | ata-de-sessao-publica-licitacao-fracassada |
| `processoAdministrativo.formaContratacao.dataInicioRecebimentoEnvelope` | ata-de-sessao-publica-licitacao-fracassada |
| `processoAdministrativo.formaContratacao.fundamentacaoLegal.ano` | itens-desertos-rj, relacao-das-compras-efetuadas-no-mes, termo-de-homologacao-e-adjudicacao-itens-fracassados-desertos-rj, termo-de-homologacao-e-adjudicacao-unificado (+1) |
| `processoAdministrativo.formaContratacao.fundamentacaoLegal.artigo` | itens-desertos-rj, relacao-das-compras-efetuadas-no-mes, termo-de-homologacao-e-adjudicacao-itens-fracassados-desertos-rj, termo-de-homologacao-e-adjudicacao-unificado (+1) |
| `processoAdministrativo.formaContratacao.fundamentacaoLegal.inciso` | itens-desertos-rj, relacao-das-compras-efetuadas-no-mes, termo-de-homologacao-e-adjudicacao-itens-fracassados-desertos-rj, termo-de-homologacao-e-adjudicacao-unificado (+1) |
| `processoAdministrativo.formaContratacao.fundamentacaoLegal.lei` | itens-desertos-rj, relacao-das-compras-efetuadas-no-mes, termo-de-homologacao-e-adjudicacao-itens-fracassados-desertos-rj, termo-de-homologacao-e-adjudicacao-unificado (+1) |
| `processoAdministrativo.formaContratacao.id` | ata-de-sessao-publica-licitacao-fracassada |
| `processoAdministrativo.formaContratacao.indicaPercentCotaReservada` | integracao-portal-de-compras-publicas |
| `processoAdministrativo.formaContratacao.membroComissao.atribuicao` | quadro-comparativo-de-precos-fornecedores-vencedores |
| `processoAdministrativo.formaContratacao.membroComissao.comissaoLicitacao.ato.dataPublicacao` | listagem-de-itens-vencedores-do-processo-administrativo |
| `processoAdministrativo.formaContratacao.membroComissao.comissaoLicitacao.ato.numeroAto` | listagem-de-itens-vencedores-do-processo-administrativo |
| `processoAdministrativo.formaContratacao.membroComissao.responsavel.pessoa.nome` | quadro-comparativo-de-precos-fornecedores-vencedores |
| `processoAdministrativo.formaContratacao.modalidade.descricao` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+14) |
| `processoAdministrativo.formaContratacao.modalidade.id` | ata-de-sessao-publica-licitacao-fracassada |
| `processoAdministrativo.formaContratacao.modalidade.modalidadeLegal` | ata-de-sessao-publica-licitacao-fracassada, atos-juridicos-4-1-2-itens-da-dispensa |
| `processoAdministrativo.formaContratacao.modalidade.sigla` | ata-de-sessao-publica-licitacao-fracassada, itens-desertos-rj, processos-homologados-por-periodo-rj, quadro-comparativo-de-precos-fornecedores-vencedores (+6) |
| `processoAdministrativo.formaContratacao.modalidade.vlCompras` | ata-de-sessao-publica-licitacao-fracassada |
| `processoAdministrativo.formaContratacao.modalidade.vlObras` | ata-de-sessao-publica-licitacao-fracassada |
| `processoAdministrativo.formaContratacao.numeroChamadaPublica` | ata-de-sessao-publica-licitacao-fracassada |
| `processoAdministrativo.formaContratacao.numeroSequencial` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+16) |
| `processoAdministrativo.formaContratacao.propostaEmpresaNaoSaoMpe` | integracao-portal-de-compras-publicas |
| `processoAdministrativo.formaContratacao.tipoContratacao` | ata-de-sessao-publica-licitacao-fracassada, relacao-de-vencedores |
| `processoAdministrativo.formaJulgamento.descricao` | processos-homologados-por-periodo-rj |
| `processoAdministrativo.formaJulgamento.formaEspecial` | ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj, itens-desertos-rj, listagem-de-itens-vencedores-do-processo-administrativo (+9) |
| `processoAdministrativo.formaJulgamento.tipoJulgamento` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-credenciamento-modelo-ii, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj (+18) |
| `processoAdministrativo.formaJulgamento.tipoLicitacao` | processos-homologados-por-periodo-rj |
| `processoAdministrativo.id` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+27) |
| `processoAdministrativo.justificativa` | integracao-portal-de-compras-publicas |
| `processoAdministrativo.numeroProcesso` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+24) |
| `processoAdministrativo.numeroProcessoFiltro` | termo-de-homologacao-e-adjudicacao-com-itens, termo-de-homologacao-e-adjudicacao-rj |
| `processoAdministrativo.numeroProtocolo` | ata-de-sessao-publica-licitacao-fracassada, itens-desertos-rj, processos-homologados-por-periodo-rj, termo-de-homologacao-e-adjudicacao-com-itens (+2) |
| `processoAdministrativo.objeto` | ata-de-credenciamento-modelo-ii, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+14) |
| `processoAdministrativo.observacao` | ata-de-sessao-publica-licitacao-fracassada, relacao-de-vencedores |
| `processoAdministrativo.parametroExercicio.exercicio` | ata-de-credenciamento-modelo-ii, ata-de-registro-de-preco-por-fornecedor, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado (+18) |
| `processoAdministrativo.prazoEntrega.descricao` | relacao-de-vencedores |
| `processoAdministrativo.quantidadeItens` | ata-de-sessao-publica-licitacao-fracassada |
| `processoAdministrativo.situacao` | ata-de-sessao-publica-licitacao-fracassada, processos-homologados-por-periodo-rj, termo-de-homologacao-e-adjudicacao-unificado |
| `processoAdministrativo.subcontratacao` | ata-de-sessao-publica-licitacao-fracassada |
| `processoAdministrativo.valorTotalItens` | ata-de-sessao-publica-licitacao-fracassada, processos-homologados-por-periodo-rj |
| `processoAdministrativo.vigencia` | relatorio-de-proposta-comercial-definitiva, relatorio-de-proposta-comercial-definitiva-rj |
| `quantidade` | alterar-exige-registro-da-anvisa, alterar-tipo-da-cota-dos-itens-em-lote-rj, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado (+39) |
| `regimeExecucao.descricao` | exportar-itens-do-processo-excel |
| `regimeExecucao.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `renunciouRecurso` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `representanteLegal` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-credenciamento-modelo-ii, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj (+4) |
| `responsavel.cargo.nome` | ata-de-registro-de-preco-por-fornecedor |
| `responsavel.funcao` | ata-de-registro-de-preco-por-fornecedor |
| `responsavel.pessoa.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `responsavel.pessoa.nome` | ata-de-registro-de-preco-por-fornecedor |
| `saldoDespesa` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `sequencial` | ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj |
| `sessaoJulgamento.dataHoraAbertura` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `sessaoJulgamento.entidade.id` | ata-de-registro-de-preco-por-fornecedor |
| `sessaoJulgamento.entidade.nome` | ata-de-registro-de-preco-por-fornecedor |
| `sessaoJulgamento.id` | ata-de-credenciamento-modelo-ii, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-registro-de-preco-por-fornecedor (+3) |
| `sessaoJulgamento.numeroSessao` | ata-de-registro-de-preco-por-fornecedor, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `sessaoJulgamento.processoAdministrativo.id` | ata-de-registro-de-preco-por-fornecedor, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `sessaoJulgamento.processoAdministrativo.numeroProcesso` | ata-de-registro-de-preco-por-fornecedor |
| `sessaoJulgamento.processoAdministrativo.parametroExercicio.exercicio` | ata-de-registro-de-preco-por-fornecedor |
| `sessaoJulgamento.tipoSessaoJulgamento.classificacao` | ata-de-registro-de-preco-por-fornecedor |
| `sessaoJulgamento.tipoSessaoJulgamento.descricao` | ata-de-registro-de-preco-por-fornecedor, ata-de-reuniao-de-julgamento-de-propostas-com-assinante |
| `sessaoJulgamento.tipoSessaoJulgamento.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `situacao` | ata-de-credenciamento-modelo-ii, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj, ata-de-registro-de-preco-por-fornecedor (+21) |
| `situacaoDocumentacaoType` | atos-juridicos-3-1-5-participantes, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `situacaoLances` | relatorio-de-desagio-do-processo |
| `status` | ata-da-sessao-publica-do-pregao-presencial-unificado, relacao-de-itens-desertos-fracassados-e-cancelados-do-processo-administrativo, relacao-de-itens-desertos-fracassados-e-cancelados-do-processo-administrativo-rj, termo-de-homologacao-e-adjudicacao-itens-fracassados-desertos-rj (+1) |
| `subcontratacao` | quadro-comparativo-de-preco-por-lote-pmr, quadro-comparativo-de-precos-itens-por-lote-rj |
| `textoAta` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-credenciamento-modelo-ii, ata-de-recebimento-e-abertura-de-documentacao, ata-de-recebimento-e-abertura-de-documentacao-rj (+4) |
| `tipoAto` | classificacao-automatica-classificado-para-lance, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, processos-homologados-por-periodo-rj, termo-de-homologacao-e-adjudicacao-licitacao-deserta-e-fracassada |
| `tipoObjeto.descricao` | exportar-itens-do-processo-excel |
| `tipoObjeto.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `tipoObjeto.tipoObjeto` | exportar-itens-do-processo-excel |
| `tipoParticipacao` | alterar-exige-registro-da-anvisa, alterar-tipo-da-cota-dos-itens-em-lote-rj, bbmnet-exportacao-resumido-por-lote, bbmnet-exportacao-resumido-por-lote-rj (+4) |
| `tipoParticipacaoType` | atos-juridicos-3-1-5-participantes, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `tipoRevogacaoAnulacao.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `tipoSessaoJulgamento.classificacao` | ata-de-sessao-publica-licitacao-fracassada |
| `tipoSessaoJulgamento.descricao` | ata-de-sessao-publica-licitacao-fracassada |
| `tipoSessaoJulgamento.id` | ata-de-sessao-publica-licitacao-fracassada, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `total` | bbmnet-exportacao-resumido-por-processo, bbmnet-exportacao-resumido-por-processo-rj, bbmnet-importacao, bbmnet-importacao-mudanca-de-parametros (+11) |
| `valorEstimado` | autorizacao-de-abertura-de-processo, autorizacao-de-abertura-de-processo-rj, edital-dos-processos-administrativos, itens-desertos-rj (+7) |
| `valorTotal` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+24) |
| `valorTotalItens` | agenda-de-licitacoes, agenda-de-licitacoes-pmr, auditoria-tcerj-relacao-de-processos-licitatorios-na-lei-14-133-2021, autorizacao-de-abertura-de-processo-rj (+3) |
| `valorUnitarioPercentual` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-reuniao-de-julgamento-de-propostas-com-assinante, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj (+25) |

## Dados.compras.v1.sessaoJulgamento

Usado em 4 exemplo(s): ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj

| Campo | Visto em |
|---|---|
| `responsavel.funcao` | ata-da-sessao-publica-do-pregao-presencial-unificado |
| `responsavel.pessoa.nome` | ata-da-sessao-publica-do-pregao-presencial-unificado, ata-de-recebimento-e-abertura-de-documentacao, ata-de-reuniao-de-julgamento-de-propostas-unificado, ata-de-reuniao-de-julgamento-de-propostas-unificado-rj |

## Dados.compras.v1.solicitacaoItem

Usado em 3 exemplo(s): nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao

| Campo | Visto em |
|---|---|
| `despesa.numeroDespesa` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao |
| `numeroDesdobramentoDespesa` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao |

## Dados.compras.v1.solicitacoes

Usado em 23 exemplo(s): ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, custom-ativar-itens-do-catalogo-de-materiais-e-servicos, inativar-itens-do-catalogo-de-materiais-e-servicos, modelo-de-preenchimento-para-cotacao-rj, nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa ...

| Campo | Visto em |
|---|---|
| `camposAdicionais.padrao.ca_CertdoesNegativas` | nota-de-solicitacao-de-compra-com-dfd |
| `camposAdicionais.padrao.ca_Justificativa` | nota-de-solicitacao-de-compra-com-dfd |
| `camposAdicionais.padrao.ca_SetorRequisitante` | nota-de-solicitacao-de-compra-com-dfd |
| `camposAdicionais.padrao.desdobramento` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+1) |
| `camposAdicionais.padrao.fundamentoLegal` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+1) |
| `camposAdicionais.padrao.justificaValores` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+1) |
| `camposAdicionais.padrao.modalidade_sc` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+1) |
| `camposAdicionais.padrao.prazoExecucao` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+1) |
| `despesa.acao` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+2) |
| `despesa.descricao` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `despesa.funcao` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+2) |
| `despesa.id` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa |
| `despesa.mascara` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+3) |
| `despesa.mascaraFormatada` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+2) |
| `despesa.natureza` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+2) |
| `despesa.numeroDespesa` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+2) |
| `despesa.organograma` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+2) |
| `despesa.programa` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+2) |
| `despesa.recursoContabil.descricao` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+1) |
| `despesa.recursoContabil.numero` | nota-de-solicitacao-de-compra-rj |
| `despesa.recursoContabil.numeroFormatado` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+1) |
| `despesa.subFuncao` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+2) |
| `entidade.bairro` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `entidade.cep` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `entidade.cnpj` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `entidade.complemento` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `entidade.email` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `entidade.endereco` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `entidade.id` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `entidade.nome` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `entidade.nomeEstado` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `entidade.nomeMunicipio` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `entidade.numero` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `entidade.site` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `entidade.telefone` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `especificacaoMaterial.codigoEspecificacao` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+1) |
| `especificacaoMaterial.descricao` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-rj, nota-de-solicitacao-de-compra-samae |
| `especificacaoMaterial.descricaoCompleta` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+1) |
| `especificacaoMaterial.id` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, nota-de-solicitacao-de-compra (+8) |
| `id` | custom-ativar-itens-do-catalogo-de-materiais-e-servicos, inativar-itens-do-catalogo-de-materiais-e-servicos, nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa (+7) |
| `id.cotacao.id` | modelo-de-preenchimento-para-cotacao-rj, orcamento-estimado, pmr-quadro-comparativo-cotacao-de-preco-por-material-rj, pos-cotacao-quadro-comparativo-cotacao-de-preco-por-material-rj (+3) |
| `id.cotacao.responsavel.pessoa.nome` | pmr-quadro-comparativo-cotacao-de-preco-por-material-rj, pos-cotacao-quadro-comparativo-cotacao-de-preco-por-material-rj, quadro-comparativo-cotacao-de-preco-por-material-rj |
| `id.solicitacao.codSolicitacao` | orcamento-estimado |
| `id.solicitacao.entidade.id` | orcamento-estimado |
| `id.solicitacao.entidade.nome` | orcamento-estimado |
| `id.solicitacao.entidade.sigla` | orcamento-estimado |
| `id.solicitacao.nomeSolicitante` | orcamento-estimado, pmr-quadro-comparativo-cotacao-de-preco-por-material-rj, pos-cotacao-quadro-comparativo-cotacao-de-preco-por-material-rj, quadro-comparativo-cotacao-de-preco-por-fornecedor-rj (+2) |
| `id.solicitacao.parametroExercicio.exercicio` | orcamento-estimado |
| `material.classe.descricao` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+5) |
| `material.codigoMaterial` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+3) |
| `material.descricao` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-rj, nota-de-solicitacao-de-compra-samae, quadro-comparativo-de-precos-por-organograma (+1) |
| `material.descricaoCompleta` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+1) |
| `material.grupo.descricao` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+5) |
| `material.id` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, custom-ativar-itens-do-catalogo-de-materiais-e-servicos (+10) |
| `material.unidadeMedida.simbolo` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+5) |
| `nroItem` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, nota-de-solicitacao-de-compra (+7) |
| `qtdAprovada` | relatorio-de-aquisicao-de-materiais |
| `qtdSolicitada` | ata-de-registro-de-preco-pmrf, ata-de-registro-de-preco-pmrf-14-133-21, ata-de-registro-de-preco-pmrf-14-133-21-dev, nota-de-solicitacao-de-compra (+8) |
| `saldoDespesa` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa |
| `solicitacao.assunto` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.camposAdicionais.DFD.data_pretendida` | nota-de-solicitacao-de-compra-novo-dfd |
| `solicitacao.camposAdicionais.padrao.desdobramento` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+2) |
| `solicitacao.camposAdicionais.padrao.fundamentoLegal` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+1) |
| `solicitacao.camposAdicionais.padrao.justificaValores` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+1) |
| `solicitacao.camposAdicionais.padrao.modalidade_sc` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+1) |
| `solicitacao.camposAdicionais.padrao.prazoExecucao` | nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao (+1) |
| `solicitacao.codSolicitacao` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.dataSolicitacao` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+5) |
| `solicitacao.entidadeGestora.cnpj` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.entidadeGestora.id` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.entidadeGestora.nome` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.id` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+5) |
| `solicitacao.justificativa` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.localEntrega.descricao` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.nomeSolicitante` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.objetoSolicitacao` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.observacao` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.organograma.configuracao.descricao` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.organograma.configuracao.mascara` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.organograma.descricao` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.organograma.id` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.organograma.numero` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.parametroExercicio.exercicio` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.quantidade` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.status` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.tipoNecessidade` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `solicitacao.valorTotal` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `valorEstimado` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `valorTotal` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |
| `valorUnitario` | nota-de-solicitacao-de-compra, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo (+4) |

## Dados.compras.v1.transparencia

Usado em 3 exemplo(s): transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo

| Campo | Visto em |
|---|---|
| `acaoDado` | transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo |
| `cargaInicial` | transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo |
| `configuracaoPadraoTransp.email` | transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo |
| `configuracaoPadraoTransp.enviaCompraDiretaEditalPublicado` | transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo |
| `configuracaoPadraoTransp.enviaProcessoEditalPublicado` | transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo |
| `id` | transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo |
| `idDado` | transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo |
| `situacao` | transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo |
| `token` | transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo |
| `uuidTransparencia` | transparencia-cloud-envio-de-dados, transparencia-cloud-envio-de-dados-pmr, transparencia-cloud-envio-de-dados-protocolo |

## Dados.compras.v1.transparenciaLoteEnvio

Usado em 1 exemplo(s): envio-de-dados-ao-portal-da-transparencia

## Dados.compras.v1.unidadesMedidas

Usado em 1 exemplo(s): integracao-portal-de-compras-publicas

| Campo | Visto em |
|---|---|
| `nome` | integracao-portal-de-compras-publicas |
| `simbolo` | integracao-portal-de-compras-publicas |

## Dados.contabilidade.v1.assinatura

Usado em 1 exemplo(s): quadro-de-detalhamento-de-despesa-qdd-rj

| Campo | Visto em |
|---|---|
| `assinante.complemento` | quadro-de-detalhamento-de-despesa-qdd-rj |
| `assinante.funcao` | quadro-de-detalhamento-de-despesa-qdd-rj |
| `assinante.nome` | quadro-de-detalhamento-de-despesa-qdd-rj |
| `ordem` | quadro-de-detalhamento-de-despesa-qdd-rj |

## Dados.contabilidade.v1.encerramentoPeriodo

Usado em 2 exemplo(s): edital-dos-processos-administrativos, relacao-dos-processos-administrativos

| Campo | Visto em |
|---|---|
| `data` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `entidade.nome` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `exercicio.ano` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `status` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |

## Dados.contabilidade.v1.entidades

Usado em 1 exemplo(s): cidades-gerar-arquivos-mensais

| Campo | Visto em |
|---|---|
| `codigoNatureza` | cidades-gerar-arquivos-mensais |

## Dados.contabilidade.v1.loa

Usado em 2 exemplo(s): quadro-de-detalhamento-de-despesa-qdd-rj, tce-rj-sigfis-gerar-informes-mensais

| Campo | Visto em |
|---|---|
| `exercicio.ano` | quadro-de-detalhamento-de-despesa-qdd-rj, tce-rj-sigfis-gerar-informes-mensais |

## Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa

Usado em 3 exemplo(s): edital-dos-processos-administrativos, nota-de-bloqueio, relacao-dos-processos-administrativos

| Campo | Visto em |
|---|---|
| `despesa.id` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `recurso.id` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `recurso.numero` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `valorAlteracao` | edital-dos-processos-administrativos, nota-de-bloqueio, relacao-dos-processos-administrativos |
| `valorBloqueado` | nota-de-bloqueio |
| `valorEmpenhado` | nota-de-bloqueio |
| `valorPrevisto` | edital-dos-processos-administrativos, nota-de-bloqueio, relacao-dos-processos-administrativos |

## Dados.contabilidade.v1.movimentacaoContabilEmpenho

Usado em 2 exemplo(s): edital-dos-processos-administrativos, relacao-dos-processos-administrativos

| Campo | Visto em |
|---|---|
| `empenho.data` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `empenho.despesa.id` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `empenho.id` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `empenho.recursoVinculo.recurso.numero` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `valorEmpenhadoAnulado` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `valorEmpenhadoBruto` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |

## Dados.contabilidade.v1.registrosExtratoDespesas

Usado em 2 exemplo(s): edital-dos-processos-administrativos, relacao-dos-processos-administrativos

| Campo | Visto em |
|---|---|
| `tipoRegistro` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |
| `valor` | edital-dos-processos-administrativos, relacao-dos-processos-administrativos |

## Dados.contratos.v1.contratacao

Usado em 1 exemplo(s): custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura

| Campo | Visto em |
|---|---|
| `aditivo.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `apostilamento.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `conteudo` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `observacao` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `referencia` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `tipoTexto.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `titulo` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |

## Dados.contratos.v1.contratacoes

Usado em 13 exemplo(s): auditoria-tcerj-relacao-de-processos-licitatorios-na-lei-14-133-2021, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, custom-popular-dados-do-pca-no-cadastro-de-materiais, daniel-esboco-fiscais-de-contratos, geracao-de-dfds-por-historico-de-contratacao, inserir-manualmente-dados-do-pncp-na-fonte, original-popular-dados-do-pca-no-cadastro-de-materiais, reestimula-contratos ...

| Campo | Visto em |
|---|---|
| `aditivo.contratacao.entidadePA.id` | saldo-de-contratacoes-por-processo-administrativo |
| `aditivo.contratacao.id` | saldo-de-contratacoes-por-processo-administrativo |
| `aditivo.contratacao.processoAdministrativo.idProcessoAdministrativo` | saldo-de-contratacoes-por-processo-administrativo |
| `aditivo.contratacao.processoAdministrativo.numeroProcesso` | saldo-de-contratacoes-por-processo-administrativo |
| `aditivo.contratacao.processoAdministrativo.parametroExercicio.exercicio` | saldo-de-contratacoes-por-processo-administrativo |
| `aditivo.sequencial` | saldo-de-contratacoes-por-processo-administrativo |
| `aditivo.tipoAditivo.classificacao` | geracao-de-dfds-por-historico-de-contratacao, saldo-de-contratacoes-por-processo-administrativo |
| `ano` | auditoria-tcerj-relacao-de-processos-licitatorios-na-lei-14-133-2021, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, geracao-de-dfds-por-historico-de-contratacao, inserir-manualmente-dados-do-pncp-na-fonte |
| `anoContratacaoPncp` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `anoProcesso` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `ataRegistroPreco.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `categoriaProcesso` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `continua` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `contratacao.ano` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacao.anoAtaRegistroPreco` | saldo-da-ata-de-registro-de-preco-rj |
| `contratacao.ataRegistroPreco.dataAta` | geracao-de-dfds-por-historico-de-contratacao, relacao-de-atas-vigentes-rj |
| `contratacao.ataRegistroPreco.dataVencimento` | saldo-da-ata-de-registro-de-preco-rj |
| `contratacao.ataRegistroPreco.numeroAta` | geracao-de-dfds-por-historico-de-contratacao, relacao-de-atas-vigentes-rj |
| `contratacao.dataFimVigencia` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacao.dataNovaVigenciaFinal` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacao.entidade.id` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacao.entidadePA.id` | relacao-de-atas-vigentes-rj, saldo-da-ata-de-registro-de-preco-rj, saldo-de-contratacoes-por-processo-administrativo |
| `contratacao.fornecedor.id` | saldo-da-ata-de-registro-de-preco-rj, saldo-de-contratacoes-por-processo-administrativo |
| `contratacao.id` | geracao-de-dfds-por-historico-de-contratacao, relatorio-de-logs-da-integracao-com-o-pncp, saldo-de-contratacoes-por-processo-administrativo |
| `contratacao.numeroAtaRegistroPreco` | saldo-da-ata-de-registro-de-preco-rj |
| `contratacao.numeroProcesso` | relatorio-de-logs-da-integracao-com-o-pncp |
| `contratacao.numeroTermo` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacao.objetoContratacao` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacao.processoAdministrativo.formaEspecial` | saldo-de-contratacoes-por-processo-administrativo |
| `contratacao.processoAdministrativo.idProcessoAdministrativo` | saldo-de-contratacoes-por-processo-administrativo |
| `contratacao.processoAdministrativo.numeroProcesso` | geracao-de-dfds-por-historico-de-contratacao, saldo-da-ata-de-registro-de-preco-rj, saldo-de-contratacoes-por-processo-administrativo |
| `contratacao.processoAdministrativo.parametroExercicio.exercicio` | geracao-de-dfds-por-historico-de-contratacao, saldo-da-ata-de-registro-de-preco-rj, saldo-de-contratacoes-por-processo-administrativo |
| `contratacao.sequencial` | geracao-de-dfds-por-historico-de-contratacao, saldo-da-ata-de-registro-de-preco-rj |
| `contratacao.tipoObjeto.tipoObjeto` | custom-popular-dados-do-pca-no-cadastro-de-materiais, original-popular-dados-do-pca-no-cadastro-de-materiais |
| `contratacaoItem.contratacao.ano` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacaoItem.contratacao.id` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacaoItem.contratacao.numeroTermo` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacaoItem.contratacao.sequencial` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacaoItem.especificacao.id` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacaoItem.id` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacaoItem.material.descricao` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacaoItem.qtdSolFornec` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacaoItem.quantidade` | geracao-de-dfds-por-historico-de-contratacao |
| `contratacaoItem.valorUnitarioPercentual` | geracao-de-dfds-por-historico-de-contratacao |
| `dataAditivo` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `dataAssinatura` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, relatorio-temporal-de-periodo-entre-licitacao-homologacao-e-contrato-rj |
| `dataFimVigencia` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, geracao-de-dfds-por-historico-de-contratacao |
| `dataFinalNova` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `dataInicioVigencia` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `dataNovaVigenciaFinal` | geracao-de-dfds-por-historico-de-contratacao |
| `entidade.cnpj` | daniel-esboco-fiscais-de-contratos |
| `entidade.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, daniel-esboco-fiscais-de-contratos, geracao-de-dfds-por-historico-de-contratacao |
| `entidade.nome` | daniel-esboco-fiscais-de-contratos |
| `especificacao.descricao` | geracao-de-dfds-por-historico-de-contratacao |
| `especificacao.id` | geracao-de-dfds-por-historico-de-contratacao |
| `fornecedor.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `fornecedor.pessoa.nome` | relatorio-temporal-de-periodo-entre-licitacao-homologacao-e-contrato-rj |
| `id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, daniel-esboco-fiscais-de-contratos, geracao-de-dfds-por-historico-de-contratacao, reestimula-contratos (+1) |
| `material.descricao` | geracao-de-dfds-por-historico-de-contratacao |
| `material.id` | custom-popular-dados-do-pca-no-cadastro-de-materiais, geracao-de-dfds-por-historico-de-contratacao, original-popular-dados-do-pca-no-cadastro-de-materiais, saldo-de-contratacoes-por-processo-administrativo |
| `numero` | geracao-de-dfds-por-historico-de-contratacao, saldo-da-ata-de-registro-de-preco-rj, saldo-de-contratacoes-por-processo-administrativo |
| `numeroParcela` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `numeroProcesso` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, geracao-de-dfds-por-historico-de-contratacao |
| `numeroSequencialContratacaoPncp` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `numeroTermo` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, inserir-manualmente-dados-do-pncp-na-fonte |
| `objeto` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `objetoContratacao` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `origem` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `processoAdministrativo.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `processoAdministrativo.idProcessoAdministrativo` | geracao-de-dfds-por-historico-de-contratacao |
| `processoAdministrativo.numeroProcesso` | auditoria-tcerj-relacao-de-processos-licitatorios-na-lei-14-133-2021 |
| `quantidade` | geracao-de-dfds-por-historico-de-contratacao, saldo-da-ata-de-registro-de-preco-rj, saldo-de-contratacoes-por-processo-administrativo |
| `quantidadeTotalAnulada` | geracao-de-dfds-por-historico-de-contratacao |
| `reforma` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `responsavel.ativo` | daniel-esboco-fiscais-de-contratos |
| `responsavel.complementoFuncao` | daniel-esboco-fiscais-de-contratos |
| `responsavel.dtInativacao` | daniel-esboco-fiscais-de-contratos |
| `responsavel.funcao` | daniel-esboco-fiscais-de-contratos |
| `responsavel.funcionarioMunicipio` | daniel-esboco-fiscais-de-contratos |
| `responsavel.id` | daniel-esboco-fiscais-de-contratos |
| `responsavel.matricula` | daniel-esboco-fiscais-de-contratos |
| `responsavel.naturezaCargo` | daniel-esboco-fiscais-de-contratos |
| `responsavel.pessoa.cpfCnpj` | daniel-esboco-fiscais-de-contratos |
| `responsavel.pessoa.nome` | daniel-esboco-fiscais-de-contratos |
| `sequencial` | auditoria-tcerj-relacao-de-processos-licitatorios-na-lei-14-133-2021, custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, geracao-de-dfds-por-historico-de-contratacao, inserir-manualmente-dados-do-pncp-na-fonte (+2) |
| `solicitacaoFornecimento.contratacao.ano` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.contratacao.ataRegistroPreco.dataAta` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.contratacao.ataRegistroPreco.numeroAta` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.contratacao.dataFimVigencia` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.contratacao.dataNovaVigenciaFinal` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.contratacao.id` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.contratacao.numeroTermo` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.contratacao.objetoContratacao` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.contratacao.sequencial` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.contratacaoItem.especificacao.id` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.contratacaoItem.id` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.entidade.cnpj` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.entidade.id` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.entidade.nome` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.numero` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.organograma.descricao` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.organograma.entidadeGestora` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.organograma.id` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.organograma.numero` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.parametroExercicio.exercicio` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.processoAdministrativo.formaEspecial` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.processoAdministrativo.numeroProcesso` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.processoAdministrativo.parametroExercicio.exercicio` | geracao-de-dfds-por-historico-de-contratacao |
| `solicitacaoFornecimento.situacao` | geracao-de-dfds-por-historico-de-contratacao |
| `tipoAditivo.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `tipoInstrumento.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `tipoObjeto.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `valorAditivo` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `valorItem` | geracao-de-dfds-por-historico-de-contratacao, saldo-de-contratacoes-por-processo-administrativo |
| `valorOriginal` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `valorParcela` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `valorTotal` | geracao-de-dfds-por-historico-de-contratacao, relacao-de-atas-vigentes-rj, saldo-de-contratacoes-por-processo-administrativo |
| `valorTotalAnulado` | geracao-de-dfds-por-historico-de-contratacao |
| `valorUnitario` | geracao-de-dfds-por-historico-de-contratacao |
| `valorUnitarioPercentual` | geracao-de-dfds-por-historico-de-contratacao, saldo-de-contratacoes-por-processo-administrativo |

## Dados.contratos.v1.fornecedor

Usado em 1 exemplo(s): certificado-de-registro-cadastral-crc-novo

| Campo | Visto em |
|---|---|
| `cnae.descricao` | certificado-de-registro-cadastral-crc-novo |
| `cnae.id` | certificado-de-registro-cadastral-crc-novo |
| `primario` | certificado-de-registro-cadastral-crc-novo |

## Dados.contratos.v1.gruposAssinantes

Usado em 13 exemplo(s): autorizacao-de-abertura-de-processo, autorizacao-de-abertura-de-processo-rj, certificado-de-registro-cadastral-crc-novo, edital-dos-processos-administrativos, nota-de-solicitacao-de-compra-com-desdobramento-da-despesa, nota-de-solicitacao-de-compra-com-dfd, nota-de-solicitacao-de-compra-novo, nota-de-solicitacao-de-compra-novo-com-especificacao ...

| Campo | Visto em |
|---|---|
| `grupoAssinatura.nome` | autorizacao-de-abertura-de-processo, autorizacao-de-abertura-de-processo-rj, certificado-de-registro-cadastral-crc-novo, edital-dos-processos-administrativos (+8) |
| `ordem` | autorizacao-de-abertura-de-processo, autorizacao-de-abertura-de-processo-rj, certificado-de-registro-cadastral-crc-novo, edital-dos-processos-administrativos (+8) |
| `responsavel.complementoFuncao` | relacao-de-vencedores |
| `responsavel.funcao` | autorizacao-de-abertura-de-processo, autorizacao-de-abertura-de-processo-rj, certificado-de-registro-cadastral-crc-novo, edital-dos-processos-administrativos (+9) |
| `responsavel.pessoa.cpfCnpj` | relacao-de-vencedores |
| `responsavel.pessoa.nome` | autorizacao-de-abertura-de-processo, autorizacao-de-abertura-de-processo-rj, certificado-de-registro-cadastral-crc-novo, edital-dos-processos-administrativos (+9) |

## Dados.contratos.v1.pessoas

Usado em 1 exemplo(s): relacao-de-vencedores

| Campo | Visto em |
|---|---|
| `bairro.nome` | relacao-de-vencedores |
| `cep` | relacao-de-vencedores |
| `logradouro.cep` | relacao-de-vencedores |
| `logradouro.nome` | relacao-de-vencedores |
| `logradouro.tipoLogradouro.descricao` | relacao-de-vencedores |
| `municipio.estado.uf` | relacao-de-vencedores |
| `municipio.nome` | relacao-de-vencedores |
| `numero` | relacao-de-vencedores |

## Dados.contratos.v1.solicitacoesFornecimento

Usado em 3 exemplo(s): custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, saldo-da-ata-de-registro-de-preco-por-organograma-rj, saldo-de-contratacoes-por-processo-administrativo

| Campo | Visto em |
|---|---|
| `ano` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `dataSolicitacao` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `especificacao.descricao` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `especificacao.id` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `especificacaoMaterial.descricao` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `especificacaoMaterial.id` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `formaPagamento.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `fornecedor.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `localEntrega.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `material.descricao` | saldo-de-contratacoes-por-processo-administrativo |
| `material.id` | saldo-da-ata-de-registro-de-preco-por-organograma-rj, saldo-de-contratacoes-por-processo-administrativo |
| `material.unidadeMedida.simbolo` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `nomeSolicitante` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `nroItem` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `numero` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura, saldo-da-ata-de-registro-de-preco-por-organograma-rj, saldo-de-contratacoes-por-processo-administrativo |
| `objetoContratacao` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `observacao` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `organograma.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `prazoEntrega.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `qtdSolicitada` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `quantidade` | saldo-da-ata-de-registro-de-preco-por-organograma-rj, saldo-de-contratacoes-por-processo-administrativo |
| `quantidadeTotalAnulada` | saldo-de-contratacoes-por-processo-administrativo |
| `quantidadeTotalRecebimento` | saldo-de-contratacoes-por-processo-administrativo |
| `referenciaAditivo` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `solicitacao.id` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacao.organograma.descricao` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacao.organograma.numero` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacaoFornecimento.contratacao.anoProcesso` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacaoFornecimento.contratacao.ataRegistroPreco.dataAssinatura` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacaoFornecimento.contratacao.ataRegistroPreco.dataVencimento` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacaoFornecimento.contratacao.ataRegistroPreco.numeroAta` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacaoFornecimento.contratacao.ataRegistroPreco.objeto` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacaoFornecimento.contratacao.ataRegistroPreco.parametroExercicio.exercicio` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacaoFornecimento.contratacao.entidadePA.id` | saldo-da-ata-de-registro-de-preco-por-organograma-rj, saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimento.contratacao.fornecedor.id` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacaoFornecimento.contratacao.fornecedor.pessoa.cpfCnpj` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacaoFornecimento.contratacao.fornecedor.pessoa.nome` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacaoFornecimento.contratacao.id` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimento.contratacao.numeroProcesso` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacaoFornecimento.contratacao.processoAdministrativo.formaEspecial` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimento.contratacao.processoAdministrativo.idProcessoAdministrativo` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimento.contratacao.processoAdministrativo.numeroProcesso` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimento.contratacao.processoAdministrativo.parametroExercicio.exercicio` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimento.dataSolicitacao` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimento.fornecedor.id` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimento.fornecedor.pessoa.cpfCnpj` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimento.fornecedor.pessoa.nome` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimento.id` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimento.numero` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimento.organograma.descricao` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacaoFornecimento.organograma.numero` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |
| `solicitacaoFornecimento.parametroExercicio.exercicio` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimento.situacao` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimentoItem.contratacaoItem.material.id` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimentoItem.material.id` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.entidadePA.id` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.fornecedor.id` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.id` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.processoAdministrativo.idProcessoAdministrativo` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.processoAdministrativo.numeroProcesso` | saldo-de-contratacoes-por-processo-administrativo |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.processoAdministrativo.parametroExercicio.exercicio` | saldo-de-contratacoes-por-processo-administrativo |
| `tipoObjeto.id` | custom-mover-processo-ata-contrato-do-fundo-de-saude-ou-assistencia-para-a-prefeitura |
| `valorTotal` | saldo-da-ata-de-registro-de-preco-por-organograma-rj, saldo-de-contratacoes-por-processo-administrativo |
| `valorTotalAnulado` | saldo-de-contratacoes-por-processo-administrativo |
| `valorTotalRecebimento` | saldo-de-contratacoes-por-processo-administrativo |
| `valorUnitario` | saldo-da-ata-de-registro-de-preco-por-organograma-rj |

## Dados.frotas.v1.entidades

Usado em 3 exemplo(s): relacao-de-materiais-pereciveis, relatorio-de-desagio-do-processo, relatorio-de-fornecedores

| Campo | Visto em |
|---|---|
| `bairro` | relacao-de-materiais-pereciveis, relatorio-de-desagio-do-processo, relatorio-de-fornecedores |
| `cep` | relacao-de-materiais-pereciveis, relatorio-de-desagio-do-processo, relatorio-de-fornecedores |
| `cnpj` | relacao-de-materiais-pereciveis, relatorio-de-desagio-do-processo, relatorio-de-fornecedores |
| `email` | relacao-de-materiais-pereciveis, relatorio-de-desagio-do-processo, relatorio-de-fornecedores |
| `endereco` | relacao-de-materiais-pereciveis, relatorio-de-desagio-do-processo, relatorio-de-fornecedores |
| `nomeEstado` | relacao-de-materiais-pereciveis, relatorio-de-desagio-do-processo, relatorio-de-fornecedores |
| `nomeMunicipio` | relacao-de-materiais-pereciveis, relatorio-de-desagio-do-processo, relatorio-de-fornecedores |
| `numero` | relacao-de-materiais-pereciveis, relatorio-de-desagio-do-processo, relatorio-de-fornecedores |
| `site` | relacao-de-materiais-pereciveis, relatorio-de-desagio-do-processo, relatorio-de-fornecedores |
| `telefone` | relacao-de-materiais-pereciveis, relatorio-de-desagio-do-processo, relatorio-de-fornecedores |

