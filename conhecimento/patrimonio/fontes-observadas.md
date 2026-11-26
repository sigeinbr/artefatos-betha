# Fontes observadas nos exemplos: patrimonio

Gerado por `python ferramentas/catalogo_fontes.py patrimonio` a partir de `exemplos/patrimonio/`.
Mostra os campos que os exemplos válidos pedem em `busca(campos: ...)`, ou seja, campos que **existem**.
Para campos que nenhum exemplo usa, consulte **Explorar fontes de dados** no editor de scripts.

## Dados.almoxarifado.v1.estados

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

| Campo | Visto em |
|---|---|
| `id` | csv-controle-migracao-cloud-patrimonio |
| `nome` | csv-controle-migracao-cloud-patrimonio |
| `uf` | csv-controle-migracao-cloud-patrimonio |

## Dados.almoxarifado.v1.movimentoAlmoxarifado

Usado em 1 exemplo(s): enviar-itens-em-uma-saida-para-ajustar-saldo-fisico-financeiro

| Campo | Visto em |
|---|---|
| `dataHoraMovimento` | enviar-itens-em-uma-saida-para-ajustar-saldo-fisico-financeiro |
| `material.classe.descricao` | enviar-itens-em-uma-saida-para-ajustar-saldo-fisico-financeiro |
| `material.codigoMaterial` | enviar-itens-em-uma-saida-para-ajustar-saldo-fisico-financeiro |
| `material.descricao` | enviar-itens-em-uma-saida-para-ajustar-saldo-fisico-financeiro |
| `material.grupo.descricao` | enviar-itens-em-uma-saida-para-ajustar-saldo-fisico-financeiro |
| `material.tipoMaterial` | enviar-itens-em-uma-saida-para-ajustar-saldo-fisico-financeiro |
| `materialEspecificacao.codigoEspecificacao` | enviar-itens-em-uma-saida-para-ajustar-saldo-fisico-financeiro |
| `quantidadeMovimento` | enviar-itens-em-uma-saida-para-ajustar-saldo-fisico-financeiro |
| `tipoMovimento` | enviar-itens-em-uma-saida-para-ajustar-saldo-fisico-financeiro |
| `valorTotalMovimento` | enviar-itens-em-uma-saida-para-ajustar-saldo-fisico-financeiro |

## Dados.compras.v1.classes

Usado em 1 exemplo(s): relatorio-cadastral

| Campo | Visto em |
|---|---|
| `descricao` | relatorio-cadastral |
| `id` | relatorio-cadastral |

## Dados.compras.v1.materiais

Usado em 1 exemplo(s): relacao-de-materiais-e-servicos-excel

## Dados.compras.v1.pessoas

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

## Dados.compras.v1.pessoascontasbancarias

Usado em 1 exemplo(s): relatorio-cadastral

## Dados.contabilidade.v1.itensEquivalenciasInformados

Usado em 1 exemplo(s): transferencias-de-bens

## Dados.patrimonio.v1.apoliceSeguroBem

Usado em 1 exemplo(s): acompanhamento-de-seguros

## Dados.patrimonio.v1.apoliceSeguroCobertura

Usado em 1 exemplo(s): acompanhamento-de-seguros

## Dados.patrimonio.v1.apolicesSeguro

Usado em 1 exemplo(s): acompanhamento-de-seguros

## Dados.patrimonio.v1.bairros

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

## Dados.patrimonio.v1.baixaBens

Usado em 5 exemplo(s): baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj, csv-controle-migracao-cloud-patrimonio, tce-rj-deliberacao-277-modelo-28-termo-de-baixa-definitiva-de-bens-patrimoniais-rj

| Campo | Visto em |
|---|---|
| `baixa.dhBaixa` | baixa-de-bens-rj |
| `baixa.fornecedor.pessoa.nome` | baixa-de-bens-rj |
| `baixa.motivo` | baixa-de-bens-rj |
| `baixa.numeroLote` | baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `baixa.tipoBaixa.classificacao` | baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `baixa.tipoBaixa.descricao` | baixa-de-bens-rj |
| `baixa.tipoBaixa.id` | baixa-de-bens-patrimoniais |
| `bem.bemValores.anosVidaUtil` | baixa-de-bens-rj |
| `bem.bemValores.dtUltimaReavaliacao` | baixa-de-bens-patrimoniais |
| `bem.bemValores.vlAquisicao` | baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `bem.bemValores.vlDepreciado` | baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `bem.bemValores.vlLiquidoContabil` | baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `bem.bemValores.vlUltimaReavaliacao` | baixa-de-bens-patrimoniais |
| `bem.dataAquisicao` | baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `bem.descricao` | baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `bem.dhTombamento` | baixa-de-bens-patrimoniais |
| `bem.estadoConservacao.descricao` | baixa-de-bens-rj |
| `bem.grupoBem.descricao` | baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `bem.grupoBem.id` | baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `bem.id` | baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `bem.numeroComprovante` | baixa-de-bens-rj |
| `bem.numeroPlaca` | baixa-de-bens-rj |
| `bem.numeroRegistro` | baixa-de-bens-patrimoniais |
| `bem.organograma.configuracao.mascara` | baixa-de-bens-rj |
| `bem.organograma.descricao` | baixa-de-bens-rj |
| `bem.organograma.id` | baixa-de-bens-rj |
| `bem.organograma.numero` | baixa-de-bens-rj |
| `bem.situacaoBem` | baixa-de-bens-patrimoniais |
| `fornecedor.pessoa.nome` | baixa-de-bens-rj |
| `id` | baixa-de-bens-rj |
| `numeroBem` | baixa-de-bens-patrimoniais |
| `valorDiferenca` | baixa-de-bens-patrimoniais |
| `valorVenda` | baixa-de-bens-patrimoniais |

## Dados.patrimonio.v1.baixas

Usado em 3 exemplo(s): csv-controle-migracao-cloud-patrimonio, excluirmigracao, exclusao-baixa

## Dados.patrimonio.v1.balancete

Usado em 5 exemplo(s): balancete-com-detalhamento, balancete-de-verificacao-sintetico, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-2024

| Campo | Visto em |
|---|---|
| `entradasPeriodo` | balancete-de-verificacao-sintetico, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-2024 |
| `grupoBemDescricao` | balancete-de-verificacao-sintetico, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-2024 |
| `id` | balancete-com-detalhamento, balancete-de-verificacao-sintetico, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada |
| `origem` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-2024 |
| `saidasPeriodo` | balancete-de-verificacao-sintetico, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-2024 |
| `saldoAnterior` | balancete-com-detalhamento, balancete-de-verificacao-sintetico, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada (+1) |
| `tipoBemDescricao` | balancete-de-verificacao-sintetico, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-2024 |
| `vlLiquido` | balancete-de-verificacao-sintetico, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-2024 |

## Dados.patrimonio.v1.bens

Usado em 48 exemplo(s): baixa-de-bens-patrimoniais, balancete-com-detalhamento, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, com-transf-de-ent-e-grupo-tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-descontinuado, conferencia-de-patrimonio-x-contabilidade, controle-de-bens, controle-de-bens-paisagem-rj ...

| Campo | Visto em |
|---|---|
| `baixa.dhBaixa` | tce-rj-deliberacao-277-modelo-23-arrolamento-dos-bens-moveis-rj, tce-rj-deliberacao-277-modelo-24-arrolamento-dos-bens-imoveis-rj, transparencia-2-gerar-arquivos |
| `baixa.motivo` | transparencia-2-gerar-arquivos |
| `baixa.numeroLote` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `baixa.observacao` | transparencia-2-gerar-arquivos |
| `bem.bemValores.anosVidaUtil` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `bem.bemValores.vlAquisicao` | baixa-de-bens-patrimoniais, tce-rj-deliberacao-277-modelo-23-arrolamento-dos-bens-moveis-rj, tce-rj-deliberacao-277-modelo-24-arrolamento-dos-bens-imoveis-rj |
| `bem.bemValores.vlAquisicaoConvertido` | transparencia-2-gerar-arquivos |
| `bem.bemValores.vlDepreciado` | baixa-de-bens-patrimoniais |
| `bem.bemValores.vlLiquidoContabil` | baixa-de-bens-patrimoniais |
| `bem.bemValores.vlUltimaReavaliacao` | baixa-de-bens-patrimoniais |
| `bem.dataAquisicao` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2, tce-rj-deliberacao-277-modelo-23-arrolamento-dos-bens-moveis-rj (+2) |
| `bem.descricao` | listagem-de-bens-em-desuso, movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 (+3) |
| `bem.entidade.id` | exportacao-de-dados-do-patrimonio |
| `bem.especieBem.descricao` | transparencia-2-gerar-arquivos |
| `bem.estadoConservacao.descricao` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `bem.id` | baixa-de-bens-patrimoniais, conferencia-de-patrimonio-x-contabilidade, exportacao-de-dados-do-patrimonio, listagem-de-bens-em-desuso (+3) |
| `bem.localizacaoFisica.descricao` | transparencia-2-gerar-arquivos |
| `bem.numeroComprovante` | transparencia-2-gerar-arquivos |
| `bem.numeroPlaca` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2, relatorio-para-contabilizacao (+3) |
| `bem.numeroRegistro` | baixa-de-bens-patrimoniais, exportacao-de-dados-do-patrimonio, listagem-de-bens-em-desuso, movimentacao-dos-bens-patrimoniais (+4) |
| `bem.observacao` | tce-rj-deliberacao-277-modelo-23-arrolamento-dos-bens-moveis-rj, tce-rj-deliberacao-277-modelo-24-arrolamento-dos-bens-imoveis-rj |
| `bem.organograma.configuracao.id` | transparencia-2-gerar-arquivos |
| `bem.organograma.descricao` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2, transparencia-2-gerar-arquivos |
| `bem.organograma.numero` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2, transparencia-2-gerar-arquivos |
| `bem.responsavel.pessoa.nome` | transparencia-2-gerar-arquivos |
| `bem.situacaoBem` | transparencia-2-gerar-arquivos |
| `bem.tipoAquisicao.classificacao` | transparencia-2-gerar-arquivos |
| `bem.tipoAquisicao.descricao` | transparencia-2-gerar-arquivos |
| `bem.tipoComprovante.descricao` | transparencia-2-gerar-arquivos |
| `bem.tipoComprovante.tipo` | transparencia-2-gerar-arquivos |
| `bemImovel.id` | rest-script-migracao-patrimonio |
| `bemValores.anosVidaUtil` | listagem-de-bens-em-desuso, listagem-de-bens-em-desuso-rj |
| `bemValores.dtInicioDepreciacao` | controle-de-bens-por-organograma-paisagem-rj, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `bemValores.dtUltimaReavaliacao` | relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `bemValores.id` | rest-script-migracao-patrimonio |
| `bemValores.metodoDepreciacao.descricao` | controle-de-bens-por-organograma-paisagem-rj |
| `bemValores.saldoDepreciar` | relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `bemValores.taxaDepreciacaoAnual` | controle-de-bens-por-organograma-paisagem-rj, relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `bemValores.vlAquisicao` | controle-de-bens-por-organograma-paisagem-rj, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-de-bens-em-desuso, listagem-de-bens-em-desuso-rj (+2) |
| `bemValores.vlDepreciado` | relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `bemValores.vlDepreciavel` | relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `bemValores.vlLiquidoContabil` | controle-de-bens-por-organograma-paisagem-rj, entradas-por-docfiscal, listagem-de-bens-em-desuso, listagem-de-bens-em-desuso-rj (+2) |
| `bemValores.vlResidual` | relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `bemValores.vlUltimaReavaliacao` | controle-de-bens-por-organograma-paisagem-rj, relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `camposAdicionais.BensDoados.processoNumAno` | controle-de-bens-por-organograma-paisagem-rj |
| `consomeCombustivel` | rest-script-migracao-patrimonio |
| `dataAquisicao` | com-transf-de-ent-e-grupo-tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-descontinuado, controle-de-bens-por-organograma-paisagem-rj, entradas-por-docfiscal, exportacao-de-dados-do-patrimonio-para-bens-em-edicao (+6) |
| `dataFinalGarantia` | rest-script-migracao-patrimonio |
| `dataInclusao` | rest-script-migracao-patrimonio |
| `dataInicioGarantia` | rest-script-migracao-patrimonio |
| `depreciacao.dhDepreciacao` | baixa-de-bens-patrimoniais |
| `depreciacao.nroLote` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `depreciacao.vlTotalDepreciacao` | baixa-de-bens-patrimoniais |
| `descricao` | controle-de-bens-por-organograma-paisagem-rj, entradas-por-docfiscal, exclusao-bens, exclusao-de-bens-patrimoniais-em-lote (+6) |
| `dhHistorico` | listagem-de-bens-em-desuso |
| `dhMovimento` | baixa-de-bens-patrimoniais, conferencia-de-patrimonio-x-contabilidade, exportacao-de-dados-do-patrimonio, movimentacao-dos-bens-patrimoniais (+7) |
| `dtProximaManutencao` | rest-script-migracao-patrimonio |
| `entidade.id` | csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `especieBem.descricao` | relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `especieBem.id` | rest-script-migracao-patrimonio |
| `estadoConservacao.descricao` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-de-bens-em-desuso, listagem-de-bens-em-desuso-rj, relacao-de-bens-rj (+1) |
| `estadoConservacao.id` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao, rest-script-migracao-patrimonio |
| `estorno.baixa.numeroLote` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `estorno.id` | tce-rj-deliberacao-277-modelo-19-termo-de-transferencia-de-responsabilidade-bens-patrimoniais-rj, tce-rj-deliberacao-277-modelo-23-arrolamento-dos-bens-moveis-rj, tce-rj-deliberacao-277-modelo-24-arrolamento-dos-bens-imoveis-rj |
| `fornecedor.id` | entradas-por-docfiscal, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, rest-script-migracao-patrimonio |
| `fornecedor.pessoa.celular` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `fornecedor.pessoa.cpfCnpj` | entradas-por-docfiscal, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `fornecedor.pessoa.email` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `fornecedor.pessoa.id` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `fornecedor.pessoa.nome` | entradas-por-docfiscal, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `fornecedor.pessoa.telefone` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `fornecedor.pessoa.tipo` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `grupoBem.descricao` | baixa-de-bens-patrimoniais, controle-de-bens-por-organograma-paisagem-rj, movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj (+8) |
| `grupoBem.id` | balancete-com-detalhamento, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, rest-script-migracao-patrimonio (+3) |
| `grupoBem.tipoBem.classificacao` | tce-rj-deliberacao-277-modelo-19-termo-de-transferencia-de-responsabilidade-bens-patrimoniais-rj, tce-rj-deliberacao-277-modelo-23-arrolamento-dos-bens-moveis-rj, tce-rj-deliberacao-277-modelo-24-arrolamento-dos-bens-imoveis-rj |
| `id` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, controle-de-bens-por-organograma-paisagem-rj, criacao-de-id-tabela-de-bens-migracao (+16) |
| `localizacaoFisica.descricao` | controle-de-bens-por-organograma-paisagem-rj, relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `localizacaoFisica.id` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao, rest-script-migracao-patrimonio |
| `numeroAnoEmpenho` | controle-de-bens-por-organograma-paisagem-rj, entradas-por-docfiscal, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relacao-de-bens-rj (+2) |
| `numeroAnoProcesso` | controle-de-bens-por-organograma-paisagem-rj, entradas-por-docfiscal, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relacao-de-bens-rj (+2) |
| `numeroComprovante` | entradas-por-docfiscal, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-de-bens-em-desuso, listagem-de-bens-em-desuso-rj (+3) |
| `numeroPlaca` | balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, controle-de-bens-por-organograma-paisagem-rj, etiqueta-de-bens, exclusao-bens (+7) |
| `numeroRegistro` | controle-de-bens-por-organograma-paisagem-rj, criacao-de-id-tabela-de-bens-migracao, csv-controle-migracao-cloud-patrimonio, exclusao-bens (+7) |
| `observacao` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relacao-de-bens-rj, relacao-de-bens-rj-antigo, rest-script-migracao-patrimonio |
| `organograma.descricao` | controle-de-bens-por-organograma-paisagem-rj, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2, relacao-de-bens-rj (+1) |
| `organograma.id` | controle-de-bens-por-organograma-paisagem-rj, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, rest-script-migracao-patrimonio |
| `organograma.numero` | controle-de-bens-por-organograma-paisagem-rj, etiqueta-de-bens, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 (+2) |
| `origem` | balancete-com-detalhamento, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, exportacao-de-dados-do-patrimonio (+8) |
| `qtdDiasGarantia` | rest-script-migracao-patrimonio |
| `reavaliacao.numeroLote` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `reavaliacao.tipoReavaliacaoDesvalorizacao.descricao` | relatorio-para-contabilizacao, relatorio-para-contabilizacao-script |
| `reavaliacao.tipoReavaliacaoValorizacao.descricao` | relatorio-para-contabilizacao, relatorio-para-contabilizacao-script |
| `responsavel.id` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao, rest-script-migracao-patrimonio |
| `responsavel.pessoa.id` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `responsavel.pessoa.nome` | controle-de-bens-por-organograma-paisagem-rj, entradas-por-docfiscal, relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `situacao` | listagem-de-bens-em-desuso, transparencia-2-gerar-arquivos |
| `situacaoBem` | controle-de-bens-por-organograma-paisagem-rj, csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relacao-de-bens-rj (+2) |
| `tipoAquisicao.descricao` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `tipoAquisicao.id` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao, rest-script-migracao-patrimonio |
| `tipoBem.descricao` | relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `tipoBem.id` | rest-script-migracao-patrimonio |
| `tipoComprovante.descricao` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `tipoComprovante.id` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao, rest-script-migracao-patrimonio |
| `tipoComprovante.tipo` | listagem-de-bens-em-desuso, listagem-de-bens-em-desuso-rj |
| `tipoReavaliacao.variacao` | balancete-com-detalhamento, movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 (+5) |
| `tipoUtilizacaoBem.id` | rest-script-migracao-patrimonio |
| `transferencia.dhTransferencia` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada |
| `transferencia.grupoBem.descricao` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada |
| `transferencia.grupoBem.tipoBem.classificacao` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada |
| `transferencia.grupoBem.tipoBem.descricao` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada |
| `transferencia.id` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada |
| `transferencia.nroTransferencia` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `transferencia.organograma.descricao` | movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `transferencia.organograma.numero` | movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `transferencia.tipoTransferencia.classificacao` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj (+1) |
| `transferenciaBemOriginal.grupoBem.descricao` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada |
| `transferenciaBemOriginal.grupoBem.tipoBem.classificacao` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada |
| `transferenciaBemOriginal.grupoBem.tipoBem.descricao` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada |
| `vlLiquidoAnterior` | tce-rj-deliberacao-277-modelo-19-termo-de-transferencia-de-responsabilidade-bens-patrimoniais-rj, tce-rj-deliberacao-277-modelo-23-arrolamento-dos-bens-moveis-rj, tce-rj-deliberacao-277-modelo-24-arrolamento-dos-bens-imoveis-rj |
| `vlMovimento` | baixa-de-bens-patrimoniais, balancete-com-detalhamento, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada (+10) |

## Dados.patrimonio.v1.bensSaldos

Usado em 1 exemplo(s): balancete-com-detalhamento

## Dados.patrimonio.v1.cedenciasBens

Usado em 1 exemplo(s): listagem-de-bens-em-cessao

## Dados.patrimonio.v1.configuracaoPortalGestor

Usado em 1 exemplo(s): portal-do-gestor-enviar-dados

## Dados.patrimonio.v1.configuracaoTokensIntegracoes

Usado em 1 exemplo(s): transparencia-cloud-enviar

| Campo | Visto em |
|---|---|
| `chaveAcesso` | transparencia-cloud-enviar |
| `natureza` | transparencia-cloud-enviar |
| `sistema` | transparencia-cloud-enviar |

## Dados.patrimonio.v1.configuracoesOrganogramas

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

| Campo | Visto em |
|---|---|
| `configuracao.id` | csv-controle-migracao-cloud-patrimonio |
| `descricao` | csv-controle-migracao-cloud-patrimonio |
| `id` | csv-controle-migracao-cloud-patrimonio |
| `nivel` | csv-controle-migracao-cloud-patrimonio |
| `numero` | csv-controle-migracao-cloud-patrimonio |

## Dados.patrimonio.v1.configuracoesorganogramasexercicio

Usado em 2 exemplo(s): baixa-de-bens, baixa-de-bens-rj

## Dados.patrimonio.v1.depreciacaoBens

Usado em 10 exemplo(s): cmm-depreciacao-metodo-linear-proporcional, csv-controle-migracao-cloud-patrimonio, depreciacao-exaustao-amortizacao-de-bens, depreciacao-exaustao-amortizacao-de-bens-grupo, depreciacao-exaustao-amortizacao-de-bens-grupo-ativos, depreciacao-metodo-linear, depreciacao-metodo-linear-2, depreciacao-metodo-linear-por-periodo ...

| Campo | Visto em |
|---|---|
| `bem.bemValores.anosVidaUtil` | depreciacao-exaustao-amortizacao-de-bens |
| `bem.bemValores.dtInicioDepreciacao` | cmm-depreciacao-metodo-linear-proporcional, depreciacao-metodo-linear-unico |
| `bem.bemValores.taxaDepreciacaoAnual` | cmm-depreciacao-metodo-linear-proporcional, depreciacao-metodo-linear, depreciacao-metodo-linear-2, depreciacao-metodo-linear-unico |
| `bem.bemValores.vlDepreciavel` | cmm-depreciacao-metodo-linear-proporcional, depreciacao-metodo-linear, depreciacao-metodo-linear-2, depreciacao-metodo-linear-unico |
| `bem.bemValores.vlLiquidoContabil` | depreciacao-metodo-linear, depreciacao-metodo-linear-2, depreciacao-metodo-linear-unico |
| `bem.dataUltimaDepreciacao` | depreciacao-metodo-linear-unico |
| `bem.descricao` | depreciacao-exaustao-amortizacao-de-bens |
| `bem.grupoBem.descricao` | depreciacao-exaustao-amortizacao-de-bens |
| `bem.grupoBem.id` | depreciacao-exaustao-amortizacao-de-bens |
| `bem.id` | depreciacao-exaustao-amortizacao-de-bens, depreciacao-metodo-linear-unico |
| `bem.numeroPlaca` | depreciacao-exaustao-amortizacao-de-bens, depreciacao-metodo-linear-unico |
| `depreciacao.dhDepreciacao` | depreciacao-metodo-linear-unico |
| `depreciacao.mesAno` | cmm-depreciacao-metodo-linear-proporcional, depreciacao-exaustao-amortizacao-de-bens |
| `depreciacao.nroLote` | depreciacao-exaustao-amortizacao-de-bens |
| `id` | depreciacao-exaustao-amortizacao-de-bens, depreciacao-exaustao-amortizacao-de-bens-grupo, depreciacao-exaustao-amortizacao-de-bens-grupo-ativos |
| `vlAtualizado` | depreciacao-exaustao-amortizacao-de-bens, depreciacao-exaustao-amortizacao-de-bens-grupo, depreciacao-exaustao-amortizacao-de-bens-grupo-ativos |
| `vlDepreciado` | cmm-depreciacao-metodo-linear-proporcional, depreciacao-exaustao-amortizacao-de-bens, depreciacao-exaustao-amortizacao-de-bens-grupo, depreciacao-exaustao-amortizacao-de-bens-grupo-ativos (+3) |

## Dados.patrimonio.v1.depreciacoes

Usado em 4 exemplo(s): csv-controle-migracao-cloud-patrimonio, excluirmigracao, exclusao-depreciacao, valores-da-depreciacao

| Campo | Visto em |
|---|---|
| `dhDepreciacao` | valores-da-depreciacao |
| `entidade.id` | valores-da-depreciacao |
| `id` | valores-da-depreciacao |
| `mesAno` | valores-da-depreciacao |
| `nroLote` | valores-da-depreciacao |
| `responsavel.pessoa.nome` | valores-da-depreciacao |
| `usuarioCriacao` | valores-da-depreciacao |
| `vlTotalDepreciacao` | valores-da-depreciacao |

## Dados.patrimonio.v1.entidades

Usado em 31 exemplo(s): acompanhamento-de-seguros, baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj, balancete-com-detalhamento, balancete-de-verificacao-sintetico, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada ...

| Campo | Visto em |
|---|---|
| `bairro` | acompanhamento-de-seguros, baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj (+27) |
| `cep` | acompanhamento-de-seguros, baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj (+27) |
| `cnpj` | acompanhamento-de-seguros, baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj (+27) |
| `email` | acompanhamento-de-seguros, baixa-de-bens, baixa-de-bens-rj, balancete-com-detalhamento (+19) |
| `endereco` | acompanhamento-de-seguros, baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj (+27) |
| `id` | balancete-com-detalhamento, balancete-de-verificacao-sintetico, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada (+3) |
| `nome` | baixa-de-bens-patrimoniais, balancete-com-detalhamento, balancete-de-verificacao-sintetico, balancete-de-verificacao-sintetico-rj (+9) |
| `nomeEstado` | acompanhamento-de-seguros, baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj (+27) |
| `nomeMunicipio` | acompanhamento-de-seguros, baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj (+27) |
| `numero` | acompanhamento-de-seguros, baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj (+27) |
| `site` | acompanhamento-de-seguros, baixa-de-bens, baixa-de-bens-rj, balancete-com-detalhamento (+19) |
| `telefone` | acompanhamento-de-seguros, baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj (+27) |

## Dados.patrimonio.v1.especiesBem

Usado em 3 exemplo(s): csv-controle-migracao-cloud-patrimonio, excluirmigracao, relatorio-cadastral

## Dados.patrimonio.v1.gruposBem

Usado em 6 exemplo(s): balancete-com-detalhamento, csv-controle-migracao-cloud-patrimonio, excluirmigracao, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relatorio-cadastral

| Campo | Visto em |
|---|---|
| `descricao` | csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `id` | csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `percentualDepreciacaoAnual` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `percentualValorResidual` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `tipoBem.classificacao` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `tipoBem.descricao` | csv-controle-migracao-cloud-patrimonio |
| `vidaUtil` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |

## Dados.patrimonio.v1.inventariosBens

Usado em 1 exemplo(s): bens-em-inventario

## Dados.patrimonio.v1.localizacoesFisicas

Usado em 3 exemplo(s): csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao

| Campo | Visto em |
|---|---|
| `descricao` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `id` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |

## Dados.patrimonio.v1.metodoDepreciacao

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

| Campo | Visto em |
|---|---|
| `descricao` | csv-controle-migracao-cloud-patrimonio |
| `entidade.id` | csv-controle-migracao-cloud-patrimonio |
| `id` | csv-controle-migracao-cloud-patrimonio |

## Dados.patrimonio.v1.municipios

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

## Dados.patrimonio.v1.organogramas

Usado em 5 exemplo(s): csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-dos-organogramas-rj, transparencia-2-gerar-arquivos

| Campo | Visto em |
|---|---|
| `configuracao.id` | csv-controle-migracao-cloud-patrimonio |
| `configuracao.mascara` | listagem-dos-organogramas-rj |
| `descricao` | csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-dos-organogramas-rj (+1) |
| `id` | csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `nivel` | csv-controle-migracao-cloud-patrimonio, listagem-dos-organogramas-rj |
| `numero` | csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-dos-organogramas-rj |

## Dados.patrimonio.v1.pessoas

Usado em 15 exemplo(s): com-transf-de-ent-e-grupo-tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-descontinuado, csv-controle-migracao-cloud-patrimonio, deliberacao-tce-rj-285-18-modelo-10, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-dos-fornecedores-rj, listagem-dos-responsaveis-rj, relatorio-cadastral ...

| Campo | Visto em |
|---|---|
| `bairro.nome` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `cep` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `complemento` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `id` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `logradouro.nome` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `municipio.codigoIBGE` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `municipio.estado.uf` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `municipio.nome` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `numero` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-dos-fornecedores-rj, listagem-dos-responsaveis-rj |
| `pessoa.celular` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `pessoa.cpfCnpj` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `pessoa.email` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `pessoa.id` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-dos-fornecedores-rj, listagem-dos-responsaveis-rj |
| `pessoa.nome` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `pessoa.pessoaFisica.dataNascimento` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `pessoa.telefone` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |

## Dados.patrimonio.v1.portalGestor

Usado em 1 exemplo(s): portal-do-gestor-enviar-dados

## Dados.patrimonio.v1.portalGestorDados

Usado em 1 exemplo(s): portal-do-gestor-enviar-dados

## Dados.patrimonio.v1.portalGestorPowerNumber

Usado em 1 exemplo(s): portal-do-gestor-enviar-dados

## Dados.patrimonio.v1.reavaliacao

Usado em 1 exemplo(s): exclusao-reavaliacao

## Dados.patrimonio.v1.reavaliacaoBens

Usado em 4 exemplo(s): exportacao-de-dados-do-patrimonio, reavaliacao-de-bens, reavaliacao-de-bens-rj, reavaliacao-de-bens-service-layer

| Campo | Visto em |
|---|---|
| `anosVidaUtil` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.bemValores.vlDepreciavel` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.descricao` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.entidade.bairro` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.entidade.cep` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.entidade.cnpj` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.entidade.complemento` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.entidade.endereco` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.entidade.id` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.entidade.nome` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.entidade.nomeEstado` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.entidade.nomeMunicipio` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.entidade.numero` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.entidade.sigla` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.entidade.telefone` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.grupoBem.descricao` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.grupoBem.id` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.localizacaoFisica.descricao` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.localizacaoFisica.localizacaoFisicaPai.descricao` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.localizacaoFisica.localizacaoFisicaPai.localizacaoFisicaPai.descricao` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.localizacaoFisica.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.descricao` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.localizacaoFisica.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.descricao` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.localizacaoFisica.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.descricao` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.localizacaoFisica.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.descricao` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.localizacaoFisica.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.localizacaoFisicaPai.descricao` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `bem.numeroPlaca` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `diferenca` | exportacao-de-dados-do-patrimonio, reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `id` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `notaExplicativa` | reavaliacao-de-bens-rj |
| `reavaliacao.comissao.nroComissao` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `reavaliacao.dhReavaliacao` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `reavaliacao.tipoReavaliacaoDesvalorizacao.classificacao` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `reavaliacao.tipoReavaliacaoValorizacao.classificacao` | reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `vlBem` | exportacao-de-dados-do-patrimonio, reavaliacao-de-bens, reavaliacao-de-bens-rj |
| `vlResidual` | reavaliacao-de-bens, reavaliacao-de-bens-rj |

## Dados.patrimonio.v1.tipoAquisicao

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

| Campo | Visto em |
|---|---|
| `descricao` | csv-controle-migracao-cloud-patrimonio |
| `entidade.id` | csv-controle-migracao-cloud-patrimonio |
| `id` | csv-controle-migracao-cloud-patrimonio |

## Dados.patrimonio.v1.tiposBaixas

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

| Campo | Visto em |
|---|---|
| `descricao` | csv-controle-migracao-cloud-patrimonio |
| `id` | csv-controle-migracao-cloud-patrimonio |

## Dados.patrimonio.v1.tiposBem

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

| Campo | Visto em |
|---|---|
| `descricao` | csv-controle-migracao-cloud-patrimonio |
| `id` | csv-controle-migracao-cloud-patrimonio |

## Dados.patrimonio.v1.tiposComprovante

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

| Campo | Visto em |
|---|---|
| `descricao` | csv-controle-migracao-cloud-patrimonio |
| `entidade.id` | csv-controle-migracao-cloud-patrimonio |
| `id` | csv-controle-migracao-cloud-patrimonio |

## Dados.patrimonio.v1.tiposUtilizacaoBens

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

| Campo | Visto em |
|---|---|
| `descricao` | csv-controle-migracao-cloud-patrimonio |
| `entidade.id` | csv-controle-migracao-cloud-patrimonio |
| `id` | csv-controle-migracao-cloud-patrimonio |

## Dados.patrimonio.v1.transferencias

Usado em 2 exemplo(s): excluirmigracao, exclusao-transferencia

## Dados.patrimonio.v1.transparencia

Usado em 2 exemplo(s): transparencia-1-enviar-arquivos, transparencia-cloud-enviar

| Campo | Visto em |
|---|---|
| `acaoDado` | transparencia-cloud-enviar |
| `cargaInicial` | transparencia-cloud-enviar |
| `configuracaoPadraoTransp.emailRetorno` | transparencia-cloud-enviar |
| `configuracaoPadraoTransp.gerarValorBem` | transparencia-cloud-enviar |
| `configuracaoPadraoTransp.gerarValorSuperior` | transparencia-cloud-enviar |
| `id` | transparencia-cloud-enviar |
| `idDado` | transparencia-cloud-enviar |
| `situacao` | transparencia-cloud-enviar |
| `token` | transparencia-cloud-enviar |
| `uuidTransparencia` | transparencia-cloud-enviar |

## Dados.patrimonio.v1.unidadesMedida

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

| Campo | Visto em |
|---|---|
| `id` | csv-controle-migracao-cloud-patrimonio |
| `nome` | csv-controle-migracao-cloud-patrimonio |

