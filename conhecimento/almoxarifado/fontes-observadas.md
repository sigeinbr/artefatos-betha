# Fontes observadas nos exemplos: almoxarifado

Gerado por `python ferramentas/catalogo_fontes.py almoxarifado` a partir de `exemplos/almoxarifado/`.
Mostra os campos que os exemplos válidos pedem em `busca(campos: ...)`, ou seja, campos que **existem**.
Para campos que nenhum exemplo usa, consulte **Explorar fontes de dados** no editor de scripts.

## Dados.almoxarifado.v1.almoxarifados

Usado em 5 exemplo(s): controle-migracao-cloud-csv, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, nota-de-saida-rj, nota-de-saida-rj-com-especificacao

| Campo | Visto em |
|---|---|
| `camposAdicionais.padrao.bairro` | nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `camposAdicionais.padrao.cep` | nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `camposAdicionais.padrao.complemento` | nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `camposAdicionais.padrao.email` | nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `camposAdicionais.padrao.endereco` | nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `camposAdicionais.padrao.numero` | nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `descricao` | controle-migracao-cloud-csv |
| `id` | controle-migracao-cloud-csv |

## Dados.almoxarifado.v1.bairros

Usado em 1 exemplo(s): controle-migracao-cloud-csv

| Campo | Visto em |
|---|---|
| `id` | controle-migracao-cloud-csv |
| `municipio.estado.uf` | controle-migracao-cloud-csv |
| `municipio.nome` | controle-migracao-cloud-csv |
| `nome` | controle-migracao-cloud-csv |

## Dados.almoxarifado.v1.configuracaoPortalGestor

Usado em 1 exemplo(s): envio-de-dados-ao-portal-do-gestor

## Dados.almoxarifado.v1.configuracaoTokensIntegracoes

Usado em 2 exemplo(s): transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma

| Campo | Visto em |
|---|---|
| `chaveAcesso` | transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma |
| `natureza` | transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma |
| `sistema` | transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma |

## Dados.almoxarifado.v1.configuracoesOrganogramas

Usado em 1 exemplo(s): controle-migracao-cloud-csv

| Campo | Visto em |
|---|---|
| `configuracao.id` | controle-migracao-cloud-csv |
| `descricao` | controle-migracao-cloud-csv |
| `id` | controle-migracao-cloud-csv |
| `nivel` | controle-migracao-cloud-csv |
| `numero` | controle-migracao-cloud-csv |

## Dados.almoxarifado.v1.entidades

Usado em 9 exemplo(s): balancete-anual-de-entrada-e-saida, demonstrativo-mensal-das-operacoes, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, inventario-fisico, lotes-de-materiais-vencidos-e-a-vencer, materiais-ociosos, relatorio-de-movimentacao-financeira-por-grupo ...

| Campo | Visto em |
|---|---|
| `bairro` | balancete-anual-de-entrada-e-saida, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, inventario-fisico (+3) |
| `cep` | balancete-anual-de-entrada-e-saida, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, inventario-fisico (+3) |
| `cnpj` | balancete-anual-de-entrada-e-saida, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, inventario-fisico (+3) |
| `dataHoraMovimento` | demonstrativo-mensal-das-operacoes, tce-rj-deliberacao-200-modelo-21-demonstrativo-mensal-das-operacoes |
| `email` | balancete-anual-de-entrada-e-saida, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, inventario-fisico (+3) |
| `endereco` | balancete-anual-de-entrada-e-saida, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, inventario-fisico (+3) |
| `nomeEstado` | balancete-anual-de-entrada-e-saida, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, inventario-fisico (+3) |
| `nomeMunicipio` | balancete-anual-de-entrada-e-saida, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, inventario-fisico (+3) |
| `numero` | balancete-anual-de-entrada-e-saida, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, inventario-fisico (+3) |
| `quantidadeMovimento` | demonstrativo-mensal-das-operacoes, tce-rj-deliberacao-200-modelo-21-demonstrativo-mensal-das-operacoes |
| `site` | balancete-anual-de-entrada-e-saida, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, inventario-fisico (+3) |
| `telefone` | balancete-anual-de-entrada-e-saida, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, inventario-fisico (+3) |
| `tipoMovimento` | demonstrativo-mensal-das-operacoes, tce-rj-deliberacao-200-modelo-21-demonstrativo-mensal-das-operacoes |
| `valorTotalMovimento` | demonstrativo-mensal-das-operacoes, tce-rj-deliberacao-200-modelo-21-demonstrativo-mensal-das-operacoes |
| `valorUnitarioMovimento` | demonstrativo-mensal-das-operacoes, tce-rj-deliberacao-200-modelo-21-demonstrativo-mensal-das-operacoes |

## Dados.almoxarifado.v1.entradaMaterial

Usado em 4 exemplo(s): controle-migracao-cloud-csv, pm-resende-nota-de-entrada, relacao-de-entradas-rj, script-migracao-delete

| Campo | Visto em |
|---|---|
| `almoxarifado.descricao` | relacao-de-entradas-rj |
| `almoxarifado.id` | relacao-de-entradas-rj |
| `dataEntrada` | relacao-de-entradas-rj, script-migracao-delete |
| `entidade.id` | controle-migracao-cloud-csv, relacao-de-entradas-rj, script-migracao-delete |
| `fornecedor.id` | relacao-de-entradas-rj |
| `fornecedor.pessoa.cpfCnpj` | controle-migracao-cloud-csv, relacao-de-entradas-rj |
| `fornecedor.pessoa.id` | relacao-de-entradas-rj |
| `fornecedor.pessoa.nome` | pm-resende-nota-de-entrada, relacao-de-entradas-rj |
| `id` | controle-migracao-cloud-csv, pm-resende-nota-de-entrada, script-migracao-delete |
| `naturezaMovimentacao.descricao` | controle-migracao-cloud-csv, relacao-de-entradas-rj |
| `numeroAnoContrato` | relacao-de-entradas-rj |
| `numeroAnoProcesso` | relacao-de-entradas-rj |
| `numeroAnoSolicitacao` | relacao-de-entradas-rj |
| `numeroComprovante` | controle-migracao-cloud-csv, pm-resende-nota-de-entrada, relacao-de-entradas-rj |
| `numeroEntrada` | relacao-de-entradas-rj |
| `organograma.descricao` | relacao-de-entradas-rj |
| `organograma.numero` | relacao-de-entradas-rj |
| `situacaoEntrada` | controle-migracao-cloud-csv |
| `valorEntrada` | relacao-de-entradas-rj |
| `valorTotalItens` | relacao-de-entradas-rj |

## Dados.almoxarifado.v1.entradaMaterialItem

Usado em 8 exemplo(s): controle-migracao-cloud-csv, emissao-do-codigo-de-barras-pelo-identificador-da-especificacao, nota-de-entrada, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, pm-resende-nota-de-entrada, relacao-de-entradas-rj

| Campo | Visto em |
|---|---|
| `entidade.bairro` | nota-de-entrada, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao (+1) |
| `entidade.cep` | nota-de-entrada, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao (+1) |
| `entidade.cnpj` | nota-de-entrada, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao (+1) |
| `entidade.email` | nota-de-entrada, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao (+1) |
| `entidade.endereco` | nota-de-entrada, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao (+1) |
| `entidade.id` | controle-migracao-cloud-csv, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entidade.nome` | nota-de-entrada, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao (+1) |
| `entidade.nomeEstado` | nota-de-entrada, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao (+1) |
| `entidade.nomeMunicipio` | nota-de-entrada, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao (+1) |
| `entidade.numero` | nota-de-entrada, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao (+1) |
| `entidade.site` | nota-de-entrada, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao (+1) |
| `entidade.telefone` | nota-de-entrada, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao (+1) |
| `entradaMaterial.almoxarifado.descricao` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.almoxarifado.id` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.dataCadastro` | nota-de-entrada-pmpr |
| `entradaMaterial.dataEntrada` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.fornecedor.pessoa.cpfCnpj` | controle-migracao-cloud-csv, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.fornecedor.pessoa.nome` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.id` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.naturezaMovimentacao.descricao` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.numeroAnoProcesso` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.numeroAnoSolicitacao` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.numeroComprovante` | controle-migracao-cloud-csv, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.numeroEntrada` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.numeroSaidaMaterial` | nota-de-entrada-pmpr |
| `entradaMaterial.objeto` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.observacao` | controle-migracao-cloud-csv, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.organograma.descricao` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.organograma.numero` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterial.responsavel.pessoa.nome` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `id` | controle-migracao-cloud-csv, emissao-do-codigo-de-barras-pelo-identificador-da-especificacao, nota-de-entrada-pmpr, nota-de-entrada-rj (+1) |
| `material.codigoMaterial` | controle-migracao-cloud-csv, emissao-do-codigo-de-barras-pelo-identificador-da-especificacao, nota-de-entrada-pmpr, nota-de-entrada-rj (+1) |
| `material.descricao` | emissao-do-codigo-de-barras-pelo-identificador-da-especificacao, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `material.id` | emissao-do-codigo-de-barras-pelo-identificador-da-especificacao |
| `material.tipoMaterial` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, relacao-de-entradas-rj |
| `material.unidadeMedida.simbolo` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `materialEspecificacao.codigoEspecificacao` | emissao-do-codigo-de-barras-pelo-identificador-da-especificacao, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `materialEspecificacao.descricao` | emissao-do-codigo-de-barras-pelo-identificador-da-especificacao |
| `materialEspecificacao.descricaoCompleta` | emissao-do-codigo-de-barras-pelo-identificador-da-especificacao, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `materialEspecificacao.id` | emissao-do-codigo-de-barras-pelo-identificador-da-especificacao |
| `numeroItem` | emissao-do-codigo-de-barras-pelo-identificador-da-especificacao, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `quantidadeItem` | emissao-do-codigo-de-barras-pelo-identificador-da-especificacao, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `valorTotal` | emissao-do-codigo-de-barras-pelo-identificador-da-especificacao, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `valorUnitario` | emissao-do-codigo-de-barras-pelo-identificador-da-especificacao, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |

## Dados.almoxarifado.v1.entradaMaterialItemLote

Usado em 4 exemplo(s): lotes-de-materiais-vencidos-e-a-vencer, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao

| Campo | Visto em |
|---|---|
| `entradaMaterialItem.entradaMaterial.id` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `entradaMaterialItem.id` | lotes-de-materiais-vencidos-e-a-vencer |
| `entradaMaterialItem.valorUnitario` | lotes-de-materiais-vencidos-e-a-vencer |
| `id` | lotes-de-materiais-vencidos-e-a-vencer |
| `loteMaterial.dataValidade` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `loteMaterial.material.id` | lotes-de-materiais-vencidos-e-a-vencer |
| `loteMaterial.numeroLote` | lotes-de-materiais-vencidos-e-a-vencer, nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao |
| `quantidadeItemLote` | lotes-de-materiais-vencidos-e-a-vencer |

## Dados.almoxarifado.v1.estados

Usado em 1 exemplo(s): controle-migracao-cloud-csv

| Campo | Visto em |
|---|---|
| `id` | controle-migracao-cloud-csv |
| `nome` | controle-migracao-cloud-csv |
| `uf` | controle-migracao-cloud-csv |

## Dados.almoxarifado.v1.inventarioItem

Usado em 1 exemplo(s): leitura-de-arquivo-do-coletor-inventario

| Campo | Visto em |
|---|---|
| `diferenca` | leitura-de-arquivo-do-coletor-inventario |
| `id` | leitura-de-arquivo-do-coletor-inventario |
| `material.id` | leitura-de-arquivo-do-coletor-inventario |
| `numeroItem` | leitura-de-arquivo-do-coletor-inventario |
| `primeiraContagem` | leitura-de-arquivo-do-coletor-inventario |
| `quantidade` | leitura-de-arquivo-do-coletor-inventario |
| `segundaContagem` | leitura-de-arquivo-do-coletor-inventario |
| `terceiraContagem` | leitura-de-arquivo-do-coletor-inventario |

## Dados.almoxarifado.v1.inventarios

Usado em 1 exemplo(s): leitura-de-arquivo-do-coletor-inventario

| Campo | Visto em |
|---|---|
| `almoxarifado.id` | leitura-de-arquivo-do-coletor-inventario |
| `contagem` | leitura-de-arquivo-do-coletor-inventario |
| `dataAbertura` | leitura-de-arquivo-do-coletor-inventario |
| `entidade.id` | leitura-de-arquivo-do-coletor-inventario |
| `numeroInventario` | leitura-de-arquivo-do-coletor-inventario |
| `situacao` | leitura-de-arquivo-do-coletor-inventario |

## Dados.almoxarifado.v1.lotesMateriais

Usado em 1 exemplo(s): lotes-de-materiais-vencidos-e-a-vencer

| Campo | Visto em |
|---|---|
| `dataFabricacao` | lotes-de-materiais-vencidos-e-a-vencer |
| `dataValidade` | lotes-de-materiais-vencidos-e-a-vencer |
| `descricao` | lotes-de-materiais-vencidos-e-a-vencer |
| `id` | lotes-de-materiais-vencidos-e-a-vencer |
| `material.codigoMaterial` | lotes-de-materiais-vencidos-e-a-vencer |
| `material.descricao` | lotes-de-materiais-vencidos-e-a-vencer |
| `material.id` | lotes-de-materiais-vencidos-e-a-vencer |
| `material.unidadeMedida.nome` | lotes-de-materiais-vencidos-e-a-vencer |
| `materialEspecificacao.codigoEspecificacao` | lotes-de-materiais-vencidos-e-a-vencer |
| `materialEspecificacao.descricao` | lotes-de-materiais-vencidos-e-a-vencer |
| `numeroLote` | lotes-de-materiais-vencidos-e-a-vencer |

## Dados.almoxarifado.v1.materiais

Usado em 8 exemplo(s): controle-migracao-cloud-csv, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, listagem-de-materiais, listagem-de-materiais-rj, materiais-ociosos, relacao-de-materiais-e-servicos-excel, relatorio-de-materiais-da-custom

| Campo | Visto em |
|---|---|
| `ativo` | listagem-de-materiais, listagem-de-materiais-rj, relacao-de-materiais-e-servicos-excel |
| `classe.descricao` | listagem-de-materiais, listagem-de-materiais-rj, relacao-de-materiais-e-servicos-excel, relatorio-de-materiais-da-custom |
| `codigoEspecificacao` | etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, materiais-ociosos |
| `codigoMaterial` | listagem-de-materiais, listagem-de-materiais-rj, materiais-ociosos, relacao-de-materiais-e-servicos-excel |
| `descricao` | etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, listagem-de-materiais, listagem-de-materiais-rj (+2) |
| `descricaoCompleta` | etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, materiais-ociosos |
| `grupo.descricao` | listagem-de-materiais, listagem-de-materiais-rj, relacao-de-materiais-e-servicos-excel, relatorio-de-materiais-da-custom |
| `id` | controle-migracao-cloud-csv, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj |
| `material.codigoMaterial` | controle-migracao-cloud-csv, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj, materiais-ociosos |
| `material.descricao` | etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj |
| `material.descricaoCompleta` | etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj |
| `material.id` | etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj |
| `tipoMaterial` | listagem-de-materiais, listagem-de-materiais-rj, relacao-de-materiais-e-servicos-excel, relatorio-de-materiais-da-custom |
| `unidadeMedida.simbolo` | relatorio-de-materiais-da-custom |

## Dados.almoxarifado.v1.movimentoAlmoxarifado

Usado em 38 exemplo(s): balancete-anual-de-entrada-e-saida, balancete-por-codigo-contabil, consumo-material-rj, consumo-medio-por-periodo-rj, custom-verifica-saldo-negativo-e-ajusta, demonstrativo-da-curva-abc-dos-materiais-em-estoque, demonstrativo-das-operacoes-por-periodo, demonstrativo-das-operacoes-por-periodo-rj ...

| Campo | Visto em |
|---|---|
| `almoxarifado.descricao` | balancete-anual-de-entrada-e-saida, consumo-medio-por-periodo-rj, custom-verifica-saldo-negativo-e-ajusta, inventario-fisico (+4) |
| `almoxarifado.id` | balancete-anual-de-entrada-e-saida, custom-verifica-saldo-negativo-e-ajusta, demonstrativo-da-curva-abc-dos-materiais-em-estoque, inventario-fisico (+4) |
| `almoxarifado.responsavel.matricula` | sanear-tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj, tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj, tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj-antigo |
| `almoxarifado.responsavel.pessoa.nome` | sanear-tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj, tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj, tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj-antigo |
| `dataHoraMovimento` | balancete-anual-de-entrada-e-saida, balancete-por-codigo-contabil, consumo-material-rj, consumo-medio-por-periodo-rj (+16) |
| `entidade.bairro` | consumo-medio-por-periodo-rj |
| `entidade.cep` | consumo-medio-por-periodo-rj |
| `entidade.cnpj` | consumo-medio-por-periodo-rj |
| `entidade.complemento` | consumo-medio-por-periodo-rj |
| `entidade.email` | consumo-medio-por-periodo-rj |
| `entidade.endereco` | consumo-medio-por-periodo-rj |
| `entidade.fax` | consumo-medio-por-periodo-rj |
| `entidade.id` | balancete-anual-de-entrada-e-saida, consumo-medio-por-periodo-rj, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj |
| `entidade.nome` | balancete-anual-de-entrada-e-saida, consumo-medio-por-periodo-rj |
| `entidade.nomeEstado` | consumo-medio-por-periodo-rj |
| `entidade.nomeMunicipio` | consumo-medio-por-periodo-rj |
| `entidade.numero` | consumo-medio-por-periodo-rj |
| `entidade.sigla` | consumo-medio-por-periodo-rj |
| `entidade.site` | consumo-medio-por-periodo-rj |
| `entidade.telefone` | consumo-medio-por-periodo-rj |
| `entradaMaterial.dataEntrada` | relatorio-de-movimentacao-financeira-por-grupo |
| `entradaMaterial.fornecedor.id` | ficha-de-movimento |
| `entradaMaterial.fornecedor.pessoa.nome` | ficha-de-movimento |
| `entradaMaterial.id` | lotes-de-materiais-vencidos-e-a-vencer |
| `entradaMaterial.naturezaMovimentacao.descricao` | demonstrativo-das-operacoes-por-periodo, demonstrativo-das-operacoes-por-periodo-rj |
| `entradaMaterial.numeroAnoSolicitacao` | ficha-de-movimento |
| `entradaMaterial.numeroComprovante` | ficha-de-movimento |
| `entradaMaterial.numeroEntrada` | consumo-medio-por-periodo-rj, ficha-de-movimento, relatorio-de-movimentacao-financeira-por-grupo |
| `entradaMaterial.organograma.descricao` | ficha-de-movimento |
| `entradaMaterial.organograma.numero` | ficha-de-movimento |
| `entradaMaterial.situacaoEntrada` | balancete-anual-de-entrada-e-saida, relatorio-de-movimentacao-financeira-por-grupo |
| `entradaMaterialItem.id` | inventario-fisico, lotes-de-materiais-vencidos-e-a-vencer |
| `id` | balancete-anual-de-entrada-e-saida, custom-verifica-saldo-negativo-e-ajusta, migracao-csv-de-saldo-para-validar-migracao, nota-de-saida-rj (+2) |
| `material.classe.descricao` | balancete-por-codigo-contabil |
| `material.codigoMaterial` | balancete-por-codigo-contabil, consumo-medio-por-periodo-rj, entradas-por-centro-de-custo, ficha-de-controle-de-estoque-detalhado (+10) |
| `material.descricao` | balancete-por-codigo-contabil, consumo-material-rj, consumo-medio-por-periodo-rj, custom-verifica-saldo-negativo-e-ajusta (+11) |
| `material.descricaoCompleta` | materiais-ociosos, relatorio-de-saldo-do-estoque, relatorio-de-saldo-do-estoque-rj |
| `material.grupo.descricao` | balancete-anual-de-entrada-e-saida, balancete-por-codigo-contabil, consumo-medio-por-periodo-rj, demonstrativo-da-curva-abc-dos-materiais-em-estoque (+1) |
| `material.grupo.id` | balancete-anual-de-entrada-e-saida, consumo-medio-por-periodo-rj, demonstrativo-da-curva-abc-dos-materiais-em-estoque, relatorio-de-movimentacao-financeira-por-grupo |
| `material.id` | consumo-material-rj, custom-verifica-saldo-negativo-e-ajusta, entradas-por-centro-de-custo, ficha-de-controle-de-estoque-detalhado (+7) |
| `material.tipoMaterial` | balancete-por-codigo-contabil |
| `material.unidadeMedida.simbolo` | consumo-material-rj, consumo-medio-por-periodo-rj, entradas-por-centro-de-custo, ficha-de-controle-de-estoque-detalhado (+6) |
| `materialEspecificacao.codigoEspecificacao` | balancete-por-codigo-contabil, consumo-medio-por-periodo-rj, entradas-por-centro-de-custo, ficha-de-controle-de-estoque-detalhado (+5) |
| `materialEspecificacao.descricao` | consumo-medio-por-periodo-rj, entradas-por-centro-de-custo, ficha-de-controle-de-estoque-detalhado, inventario-fisico (+7) |
| `materialEspecificacao.descricaoCompleta` | relatorio-de-saldo-do-estoque |
| `materialEspecificacao.id` | consumo-medio-por-periodo-rj, custom-verifica-saldo-negativo-e-ajusta, entradas-por-centro-de-custo, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque (+8) |
| `materialEspecificacao.unidadeMedida.simbolo` | relacao-de-saldo-do-estoque-por-organograma, relatorio-de-saldo-do-estoque, saldo-de-estoque-por-item |
| `organograma.configuracao.descricao` | consumo-medio-por-periodo-rj, entradas-por-centro-de-custo, relatorio-de-saidas-por-centro-de-custo, relatorio-de-saidas-por-centro-de-custo-pmr (+1) |
| `organograma.configuracao.id` | entradas-por-centro-de-custo, relatorio-de-saidas-por-centro-de-custo, relatorio-de-saidas-por-centro-de-custo-pmr, saida-por-centro-de-custo-e-tipo-de-material |
| `organograma.descricao` | consumo-medio-por-periodo-rj, entradas-por-centro-de-custo, extrato-de-material, relacao-de-saldo-do-estoque-por-organograma (+3) |
| `organograma.id` | consumo-medio-por-periodo-rj, custom-verifica-saldo-negativo-e-ajusta, entradas-por-centro-de-custo, relatorio-de-saidas-por-centro-de-custo (+2) |
| `organograma.numero` | consumo-medio-por-periodo-rj, entradas-por-centro-de-custo, extrato-de-material, relacao-de-saldo-do-estoque-por-organograma (+3) |
| `precoMedio` | lotes-de-materiais-vencidos-e-a-vencer |
| `quantidadeMovimento` | balancete-por-codigo-contabil, consumo-material-rj, consumo-medio-por-periodo-rj, custom-verifica-saldo-negativo-e-ajusta (+12) |
| `saidaMaterial.dataSaida` | relatorio-de-movimentacao-financeira-por-grupo |
| `saidaMaterial.id` | lotes-de-materiais-vencidos-e-a-vencer, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterial.naturezaMovimentacao.descricao` | demonstrativo-das-operacoes-por-periodo, demonstrativo-das-operacoes-por-periodo-rj |
| `saidaMaterial.numeroSaida` | consumo-medio-por-periodo-rj, ficha-de-movimento, relatorio-de-movimentacao-financeira-por-grupo, verificar-se-ha-saidas-diferente-de-finalizadas |
| `saidaMaterial.organograma.descricao` | ficha-de-movimento |
| `saidaMaterial.organograma.numero` | ficha-de-movimento |
| `saidaMaterial.situacaoSaida` | balancete-anual-de-entrada-e-saida, relatorio-de-movimentacao-financeira-por-grupo, verificar-se-ha-saidas-diferente-de-finalizadas |
| `saidaMaterialItem.id` | inventario-fisico, lotes-de-materiais-vencidos-e-a-vencer |
| `saidaMaterialItem.numeroItem` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saldoFinanceiro` | custom-verifica-saldo-negativo-e-ajusta, demonstrativo-da-curva-abc-dos-materiais-em-estoque, lotes-de-materiais-vencidos-e-a-vencer, migracao-csv-de-saldo-para-validar-migracao (+4) |
| `saldoFisico` | custom-verifica-saldo-negativo-e-ajusta, demonstrativo-da-curva-abc-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque, etiquetas-de-prateleiras-para-identificacao-dos-materiais-em-estoque-rj (+7) |
| `tipoMovimento` | balancete-anual-de-entrada-e-saida, balancete-por-codigo-contabil, consumo-material-rj, consumo-medio-por-periodo-rj (+16) |
| `valorTotalMovimento` | balancete-anual-de-entrada-e-saida, balancete-por-codigo-contabil, consumo-material-rj, consumo-medio-por-periodo-rj (+16) |
| `valorUnitarioMovimento` | consumo-medio-por-periodo-rj, demonstrativo-mensal-das-operacoes, extrato-de-material, inventario-fisico (+4) |

## Dados.almoxarifado.v1.municipios

Usado em 1 exemplo(s): controle-migracao-cloud-csv

| Campo | Visto em |
|---|---|
| `estado.uf` | controle-migracao-cloud-csv |
| `id` | controle-migracao-cloud-csv |
| `nome` | controle-migracao-cloud-csv |

## Dados.almoxarifado.v1.naturezasMovimentacao

Usado em 1 exemplo(s): controle-migracao-cloud-csv

| Campo | Visto em |
|---|---|
| `classificacao` | controle-migracao-cloud-csv |
| `descricao` | controle-migracao-cloud-csv |
| `id` | controle-migracao-cloud-csv |
| `tipo` | controle-migracao-cloud-csv |

## Dados.almoxarifado.v1.parametrosExercicios

Usado em 1 exemplo(s): leitura-de-arquivo-do-coletor-inventario

| Campo | Visto em |
|---|---|
| `configOrgan.descricao` | leitura-de-arquivo-do-coletor-inventario |
| `configOrgan.id` | leitura-de-arquivo-do-coletor-inventario |

## Dados.almoxarifado.v1.pessoas

Usado em 7 exemplo(s): controle-migracao-cloud-csv, demonstrativo-mensal-das-operacoes, sanear-tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj, tce-rj-deliberacao-200-modelo-21-demonstrativo-mensal-das-operacoes, tce-rj-deliberacao-277-modelo-20-termo-de-transferencia-de-responsabilidade, tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj, tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj-antigo

| Campo | Visto em |
|---|---|
| `camposAdicionais.responsaveis.crc_responsavel` | tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj, tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj-antigo |
| `complementoFuncao` | sanear-tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj, tce-rj-deliberacao-277-modelo-20-termo-de-transferencia-de-responsabilidade, tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj, tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj-antigo |
| `dataHoraMovimento` | demonstrativo-mensal-das-operacoes, tce-rj-deliberacao-200-modelo-21-demonstrativo-mensal-das-operacoes |
| `id` | controle-migracao-cloud-csv, tce-rj-deliberacao-277-modelo-20-termo-de-transferencia-de-responsabilidade |
| `matricula` | sanear-tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj, tce-rj-deliberacao-277-modelo-20-termo-de-transferencia-de-responsabilidade, tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj, tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj-antigo |
| `pessoa.cpfCnpj` | controle-migracao-cloud-csv |
| `pessoa.nome` | sanear-tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj, tce-rj-deliberacao-277-modelo-20-termo-de-transferencia-de-responsabilidade, tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj, tce-rj-deliberacao-277-modelo-27-demonstrativo-da-movimentacao-dos-bens-em-almoxarifado-rj-antigo |
| `quantidadeMovimento` | demonstrativo-mensal-das-operacoes, tce-rj-deliberacao-200-modelo-21-demonstrativo-mensal-das-operacoes |
| `tipoMovimento` | demonstrativo-mensal-das-operacoes, tce-rj-deliberacao-200-modelo-21-demonstrativo-mensal-das-operacoes |
| `valorTotalMovimento` | demonstrativo-mensal-das-operacoes, tce-rj-deliberacao-200-modelo-21-demonstrativo-mensal-das-operacoes |
| `valorUnitarioMovimento` | demonstrativo-mensal-das-operacoes, tce-rj-deliberacao-200-modelo-21-demonstrativo-mensal-das-operacoes |

## Dados.almoxarifado.v1.portalGestor

Usado em 1 exemplo(s): envio-de-dados-ao-portal-do-gestor

## Dados.almoxarifado.v1.portalGestorDados

Usado em 1 exemplo(s): envio-de-dados-ao-portal-do-gestor

## Dados.almoxarifado.v1.posicaoEstoque

Usado em 6 exemplo(s): demonstrativo-da-curva-abc-dos-materiais-em-estoque, limite-de-saldos-de-materiais, posicao-do-estoque, relacao-de-saldo-do-estoque-por-organograma, saldo-de-estoque-por-item, tce-rj-deliberacao-277-modelo-20-termo-de-transferencia-de-responsabilidade

| Campo | Visto em |
|---|---|
| `almoxarifado.descricao` | posicao-do-estoque |
| `almoxarifado.id` | saldo-de-estoque-por-item |
| `consumoMedio` | posicao-do-estoque |
| `entidade.cep` | demonstrativo-da-curva-abc-dos-materiais-em-estoque |
| `entidade.cnpj` | demonstrativo-da-curva-abc-dos-materiais-em-estoque |
| `entidade.email` | demonstrativo-da-curva-abc-dos-materiais-em-estoque |
| `entidade.endereco` | demonstrativo-da-curva-abc-dos-materiais-em-estoque |
| `entidade.nome` | demonstrativo-da-curva-abc-dos-materiais-em-estoque |
| `entidade.nomeEstado` | demonstrativo-da-curva-abc-dos-materiais-em-estoque |
| `entidade.site` | demonstrativo-da-curva-abc-dos-materiais-em-estoque |
| `entidade.telefone` | demonstrativo-da-curva-abc-dos-materiais-em-estoque |
| `localizacaoFisica.descricao` | posicao-do-estoque |
| `localizacaoFisica.localizacaoFisicaPai.descricao` | posicao-do-estoque |
| `localizacaoFisica.localizacaoFisicaPai.localizacaoFisicaPai.descricao` | posicao-do-estoque |
| `localizacaoFisica.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.descricao` | posicao-do-estoque |
| `localizacaoFisica.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.descricao` | posicao-do-estoque |
| `localizacaoFisica.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.descricao` | posicao-do-estoque |
| `localizacaoFisica.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.descricao` | posicao-do-estoque |
| `localizacaoFisica.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.descricao` | posicao-do-estoque |
| `material.codigoMaterial` | limite-de-saldos-de-materiais, posicao-do-estoque, relacao-de-saldo-do-estoque-por-organograma, saldo-de-estoque-por-item |
| `material.descricao` | limite-de-saldos-de-materiais, posicao-do-estoque |
| `materialEspecificacao.codigoEspecificacao` | limite-de-saldos-de-materiais, posicao-do-estoque |
| `materialEspecificacao.descricao` | limite-de-saldos-de-materiais, posicao-do-estoque |
| `materialEspecificacao.id` | demonstrativo-da-curva-abc-dos-materiais-em-estoque, limite-de-saldos-de-materiais, posicao-do-estoque, relacao-de-saldo-do-estoque-por-organograma (+2) |
| `pontoReposicao` | limite-de-saldos-de-materiais, posicao-do-estoque |
| `quantidadeMaxima` | limite-de-saldos-de-materiais, posicao-do-estoque |
| `quantidadeMinima` | limite-de-saldos-de-materiais, posicao-do-estoque |

## Dados.almoxarifado.v1.saidaMaterial

Usado em 6 exemplo(s): controle-migracao-cloud-csv, custom-finalizador-de-saida, nota-de-entrada-pmpr, relacao-de-saidas-rj, script-migracao-delete, script-migracao-put

| Campo | Visto em |
|---|---|
| `almoxarifado.descricao` | relacao-de-saidas-rj |
| `almoxarifado.id` | relacao-de-saidas-rj, script-migracao-put |
| `dataSaida` | custom-finalizador-de-saida, relacao-de-saidas-rj, script-migracao-delete, script-migracao-put |
| `entidade.id` | controle-migracao-cloud-csv, custom-finalizador-de-saida, relacao-de-saidas-rj, script-migracao-delete (+1) |
| `id` | controle-migracao-cloud-csv, custom-finalizador-de-saida, script-migracao-delete, script-migracao-put |
| `localEntrega.descricao` | relacao-de-saidas-rj |
| `naturezaMovimentacao.descricao` | relacao-de-saidas-rj |
| `naturezaMovimentacao.id` | script-migracao-put |
| `numeroSaida` | nota-de-entrada-pmpr, relacao-de-saidas-rj, script-migracao-put |
| `observacao` | controle-migracao-cloud-csv, script-migracao-put |
| `organograma.descricao` | relacao-de-saidas-rj |
| `organograma.id` | script-migracao-put |
| `organograma.numero` | relacao-de-saidas-rj |
| `responsavel.cargo.nome` | nota-de-entrada-pmpr |
| `responsavel.id` | script-migracao-put |
| `responsavel.matricula` | nota-de-entrada-pmpr |
| `responsavel.pessoa.nome` | nota-de-entrada-pmpr |
| `responsavelRetirada.id` | script-migracao-put |
| `responsavelRetirada.matricula` | nota-de-entrada-pmpr |
| `responsavelRetirada.pessoa.nome` | nota-de-entrada-pmpr |
| `situacaoSaida` | script-migracao-put |
| `valorTotalItens` | relacao-de-saidas-rj |

## Dados.almoxarifado.v1.saidaMaterialItem

Usado em 7 exemplo(s): controle-migracao-cloud-csv, custom-cacador-de-saidas-que-estejam-processando, custom-enviar-saidas-com-erro-para-o-e-mail, nota-de-saida, nota-de-saida-rj, nota-de-saida-rj-com-especificacao, relacao-de-saidas-rj

| Campo | Visto em |
|---|---|
| `entidade.bairro` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `entidade.cep` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `entidade.cnpj` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `entidade.email` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `entidade.endereco` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `entidade.id` | controle-migracao-cloud-csv |
| `entidade.nome` | custom-cacador-de-saidas-que-estejam-processando, custom-enviar-saidas-com-erro-para-o-e-mail, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `entidade.nomeEstado` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `entidade.nomeMunicipio` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `entidade.numero` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `entidade.site` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `entidade.telefone` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `id` | controle-migracao-cloud-csv |
| `material.codigoMaterial` | controle-migracao-cloud-csv, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `material.descricao` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `material.tipoMaterial` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao, relacao-de-saidas-rj |
| `material.unidadeMedida.simbolo` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `materialEspecificacao.codigoEspecificacao` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `materialEspecificacao.descricao` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `materialEspecificacao.material.codigoMaterial` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `numeroItem` | custom-cacador-de-saidas-que-estejam-processando, custom-enviar-saidas-com-erro-para-o-e-mail, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `quantidadeItem` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterial.almoxarifado.descricao` | custom-cacador-de-saidas-que-estejam-processando, custom-enviar-saidas-com-erro-para-o-e-mail, nota-de-saida, nota-de-saida-rj (+1) |
| `saidaMaterial.almoxarifado.id` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterial.dataSaida` | custom-enviar-saidas-com-erro-para-o-e-mail, nota-de-saida, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterial.id` | nota-de-saida, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterial.localEntrega.descricao` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterial.naturezaMovimentacao.classificacao` | nota-de-saida, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterial.naturezaMovimentacao.descricao` | nota-de-saida, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterial.numeroOrigem` | nota-de-saida, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterial.numeroSaida` | custom-cacador-de-saidas-que-estejam-processando, custom-enviar-saidas-com-erro-para-o-e-mail, nota-de-saida, nota-de-saida-rj (+1) |
| `saidaMaterial.observacao` | controle-migracao-cloud-csv, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterial.organograma.descricao` | nota-de-saida, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterial.organograma.numero` | nota-de-saida, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterial.responsavel.pessoa.nome` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterial.responsavelRetirada.pessoa.nome` | nota-de-saida, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterial.situacaoSaida` | custom-cacador-de-saidas-que-estejam-processando, custom-enviar-saidas-com-erro-para-o-e-mail |
| `situacao` | custom-cacador-de-saidas-que-estejam-processando, custom-enviar-saidas-com-erro-para-o-e-mail |

## Dados.almoxarifado.v1.saidaMaterialItemLote

Usado em 4 exemplo(s): inventario-fisico, lotes-de-materiais-vencidos-e-a-vencer, nota-de-saida-rj, nota-de-saida-rj-com-especificacao

| Campo | Visto em |
|---|---|
| `id` | lotes-de-materiais-vencidos-e-a-vencer |
| `loteMaterial.dataValidade` | inventario-fisico, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `loteMaterial.material.id` | lotes-de-materiais-vencidos-e-a-vencer |
| `loteMaterial.numeroLote` | lotes-de-materiais-vencidos-e-a-vencer, nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `quantidadeItemLote` | lotes-de-materiais-vencidos-e-a-vencer |
| `saidaMaterialItem.id` | lotes-de-materiais-vencidos-e-a-vencer |
| `saidaMaterialItem.numeroItem` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |
| `saidaMaterialItem.saidaMaterial.id` | nota-de-saida-rj, nota-de-saida-rj-com-especificacao |

## Dados.almoxarifado.v1.transparencia

Usado em 3 exemplo(s): script-para-envio-de-dados-ao-portal-da-transparencia-principal, transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma

| Campo | Visto em |
|---|---|
| `acaoDado` | transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma |
| `almoxarifado.id` | transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma |
| `cargaInicial` | script-para-envio-de-dados-ao-portal-da-transparencia-principal, transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma |
| `chaveAcesso` | script-para-envio-de-dados-ao-portal-da-transparencia-principal |
| `configuracaoPadraoTransp.cnpjEnvio` | script-para-envio-de-dados-ao-portal-da-transparencia-principal |
| `configuracaoPadraoTransp.emailRetorno` | script-para-envio-de-dados-ao-portal-da-transparencia-principal, transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma |
| `configuracaoPadraoTransp.entidade.id` | script-para-envio-de-dados-ao-portal-da-transparencia-principal |
| `configuracaoPadraoTransp.id` | transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma |
| `dtFinal` | script-para-envio-de-dados-ao-portal-da-transparencia-principal |
| `dtInicial` | script-para-envio-de-dados-ao-portal-da-transparencia-principal |
| `id` | transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma |
| `idDado` | transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma |
| `situacao` | transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma |
| `token` | transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma |
| `uuidTransparencia` | transparencia-cloud-enviar, transparencia-cloud-enviar-com-organograma |

## Dados.almoxarifado.v1.transparenciaLoteEnvio

Usado em 1 exemplo(s): script-para-envio-de-dados-ao-portal-da-transparencia-principal

## Dados.almoxarifado.v1.unidadesMedida

Usado em 1 exemplo(s): controle-migracao-cloud-csv

| Campo | Visto em |
|---|---|
| `id` | controle-migracao-cloud-csv |
| `nome` | controle-migracao-cloud-csv |

## Dados.compras.v1.classes

Usado em 1 exemplo(s): controle-migracao-cloud-csv

| Campo | Visto em |
|---|---|
| `descricao` | controle-migracao-cloud-csv |
| `grupos.id` | controle-migracao-cloud-csv |
| `id` | controle-migracao-cloud-csv |

## Dados.compras.v1.materiais

Usado em 2 exemplo(s): alterar-a-classificacao-do-material-por-grupo-classe, controle-migracao-cloud-csv

| Campo | Visto em |
|---|---|
| `classe.descricao` | alterar-a-classificacao-do-material-por-grupo-classe |
| `classe.id` | alterar-a-classificacao-do-material-por-grupo-classe |
| `classificacao` | alterar-a-classificacao-do-material-por-grupo-classe |
| `codigoMaterial` | controle-migracao-cloud-csv |
| `descricao` | controle-migracao-cloud-csv |
| `grupo.descricao` | alterar-a-classificacao-do-material-por-grupo-classe |
| `grupo.id` | alterar-a-classificacao-do-material-por-grupo-classe |
| `id` | alterar-a-classificacao-do-material-por-grupo-classe, controle-migracao-cloud-csv |

## Dados.compras.v1.organogramas

Usado em 1 exemplo(s): controle-migracao-cloud-csv

| Campo | Visto em |
|---|---|
| `configuracao.id` | controle-migracao-cloud-csv |
| `descricao` | controle-migracao-cloud-csv |
| `id` | controle-migracao-cloud-csv |
| `nivel` | controle-migracao-cloud-csv |
| `numero` | controle-migracao-cloud-csv |

## Dados.compras.v1.pessoas

Usado em 1 exemplo(s): controle-migracao-cloud-csv

| Campo | Visto em |
|---|---|
| `id` | controle-migracao-cloud-csv |
| `pessoa.cpfCnpj` | controle-migracao-cloud-csv |

## Dados.compras.v1.processosAdministrativos

Usado em 4 exemplo(s): nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, relacao-de-entradas-rj

| Campo | Visto em |
|---|---|
| `id` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, relacao-de-entradas-rj |
| `numeroProcesso` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, relacao-de-entradas-rj |
| `numeroProcessoFiltro` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, relacao-de-entradas-rj |

## Dados.contratos.v1.empenhos

Usado em 4 exemplo(s): nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, relacao-de-entradas-rj

| Campo | Visto em |
|---|---|
| `integracaoContabilDados.id` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, relacao-de-entradas-rj |
| `integracaoContabilDados.interacaoContabilidade.dataReferencia` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, relacao-de-entradas-rj |
| `integracaoContabilDados.interacaoContabilidade.solicitacaoFornecimento.ano` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, relacao-de-entradas-rj |
| `integracaoContabilDados.interacaoContabilidade.solicitacaoFornecimento.numero` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, relacao-de-entradas-rj |
| `integracaoContabilDados.interacaoContratoContabil.numeroEmpenho` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, relacao-de-entradas-rj |
| `numeroEmpenho` | nota-de-entrada-pmpr, nota-de-entrada-rj, nota-de-entrada-rj-com-especificacao, relacao-de-entradas-rj |

## Dados.frotas.v1.entidades

Usado em 2 exemplo(s): demonstrativo-da-curva-abc-dos-materiais-em-estoque, posicao-do-estoque

| Campo | Visto em |
|---|---|
| `bairro` | demonstrativo-da-curva-abc-dos-materiais-em-estoque, posicao-do-estoque |
| `cep` | demonstrativo-da-curva-abc-dos-materiais-em-estoque, posicao-do-estoque |
| `cnpj` | demonstrativo-da-curva-abc-dos-materiais-em-estoque, posicao-do-estoque |
| `email` | demonstrativo-da-curva-abc-dos-materiais-em-estoque, posicao-do-estoque |
| `endereco` | demonstrativo-da-curva-abc-dos-materiais-em-estoque, posicao-do-estoque |
| `nomeEstado` | demonstrativo-da-curva-abc-dos-materiais-em-estoque, posicao-do-estoque |
| `nomeMunicipio` | demonstrativo-da-curva-abc-dos-materiais-em-estoque, posicao-do-estoque |
| `numero` | demonstrativo-da-curva-abc-dos-materiais-em-estoque, posicao-do-estoque |
| `site` | demonstrativo-da-curva-abc-dos-materiais-em-estoque, posicao-do-estoque |
| `telefone` | demonstrativo-da-curva-abc-dos-materiais-em-estoque, posicao-do-estoque |

