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

| Campo | Visto em |
|---|---|
| `ativo` | relacao-de-materiais-e-servicos-excel |
| `classe.descricao` | relacao-de-materiais-e-servicos-excel |
| `codigoMaterial` | relacao-de-materiais-e-servicos-excel |
| `descricao` | relacao-de-materiais-e-servicos-excel |
| `grupo.descricao` | relacao-de-materiais-e-servicos-excel |
| `tipoMaterial` | relacao-de-materiais-e-servicos-excel |

## Dados.compras.v1.pessoas

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

| Campo | Visto em |
|---|---|
| `id` | csv-controle-migracao-cloud-patrimonio |
| `pessoa.cpfCnpj` | csv-controle-migracao-cloud-patrimonio |

## Dados.compras.v1.pessoascontasbancarias

Usado em 1 exemplo(s): relatorio-cadastral

| Campo | Visto em |
|---|---|
| `agencia.banco.numeroBanco` | relatorio-cadastral |
| `agencia.digitoAgencia` | relatorio-cadastral |
| `agencia.numeroAgencia` | relatorio-cadastral |
| `digito` | relatorio-cadastral |
| `numero` | relatorio-cadastral |
| `pessoa.id` | relatorio-cadastral |

## Dados.contabilidade.v1.itensEquivalenciasInformados

Usado em 1 exemplo(s): transferencias-de-bens

| Campo | Visto em |
|---|---|
| `equivalencia.configuracaoEquivalencia.entidade.cnpj` | transferencias-de-bens |
| `equivalencia.configuracaoEquivalencia.entidade.id` | transferencias-de-bens |
| `equivalencia.configuracaoEquivalencia.entidade.nome` | transferencias-de-bens |
| `equivalencia.configuracaoEquivalencia.exercicio.ano` | transferencias-de-bens |
| `equivalencia.descricaoContaContabil` | transferencias-de-bens |
| `equivalencia.mascara` | transferencias-de-bens |
| `id` | transferencias-de-bens |
| `valor` | transferencias-de-bens |

## Dados.patrimonio.v1.apoliceSeguroBem

Usado em 1 exemplo(s): acompanhamento-de-seguros

| Campo | Visto em |
|---|---|
| `apolice.fornecedor.pessoa.cpfCnpj` | acompanhamento-de-seguros |
| `apolice.fornecedor.pessoa.nome` | acompanhamento-de-seguros |
| `apolice.id` | acompanhamento-de-seguros |
| `apolice.numeroApolice` | acompanhamento-de-seguros |
| `apolice.quantidadeBens` | acompanhamento-de-seguros |
| `apolice.situacao` | acompanhamento-de-seguros |
| `apolice.valorFranquia` | acompanhamento-de-seguros |
| `apolice.valorPremio` | acompanhamento-de-seguros |
| `apolice.valorSegurado` | acompanhamento-de-seguros |
| `apolice.vigenciaFinal` | acompanhamento-de-seguros |
| `apolice.vigenciaInicial` | acompanhamento-de-seguros |
| `bem.descricao` | acompanhamento-de-seguros |
| `bem.estadoConservacao.descricao` | acompanhamento-de-seguros |
| `bem.id` | acompanhamento-de-seguros |
| `bem.numeroPlaca` | acompanhamento-de-seguros |
| `bem.numeroRegistro` | acompanhamento-de-seguros |
| `id` | acompanhamento-de-seguros |
| `valorFranquia` | acompanhamento-de-seguros |
| `valorPremio` | acompanhamento-de-seguros |
| `valorSegurado` | acompanhamento-de-seguros |

## Dados.patrimonio.v1.apoliceSeguroCobertura

Usado em 1 exemplo(s): acompanhamento-de-seguros

| Campo | Visto em |
|---|---|
| `id.cobertura.descricao` | acompanhamento-de-seguros |

## Dados.patrimonio.v1.apolicesSeguro

Usado em 1 exemplo(s): acompanhamento-de-seguros

## Dados.patrimonio.v1.bairros

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

| Campo | Visto em |
|---|---|
| `id` | csv-controle-migracao-cloud-patrimonio |
| `municipio.estado.uf` | csv-controle-migracao-cloud-patrimonio |
| `municipio.nome` | csv-controle-migracao-cloud-patrimonio |
| `nome` | csv-controle-migracao-cloud-patrimonio |

## Dados.patrimonio.v1.baixaBens

Usado em 5 exemplo(s): baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj, csv-controle-migracao-cloud-patrimonio, tce-rj-deliberacao-277-modelo-28-termo-de-baixa-definitiva-de-bens-patrimoniais-rj

| Campo | Visto em |
|---|---|
| `baixa.dhBaixa` | baixa-de-bens, baixa-de-bens-rj, csv-controle-migracao-cloud-patrimonio, tce-rj-deliberacao-277-modelo-28-termo-de-baixa-definitiva-de-bens-patrimoniais-rj |
| `baixa.fornecedor.pessoa.nome` | baixa-de-bens, baixa-de-bens-rj |
| `baixa.id` | csv-controle-migracao-cloud-patrimonio |
| `baixa.motivo` | baixa-de-bens, baixa-de-bens-rj, tce-rj-deliberacao-277-modelo-28-termo-de-baixa-definitiva-de-bens-patrimoniais-rj |
| `baixa.numeroLote` | baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `baixa.situacao` | csv-controle-migracao-cloud-patrimonio |
| `baixa.tipoBaixa.classificacao` | baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj, tce-rj-deliberacao-277-modelo-28-termo-de-baixa-definitiva-de-bens-patrimoniais-rj |
| `baixa.tipoBaixa.descricao` | baixa-de-bens, baixa-de-bens-rj, csv-controle-migracao-cloud-patrimonio |
| `baixa.tipoBaixa.id` | baixa-de-bens-patrimoniais |
| `bem.bemValores.anosVidaUtil` | baixa-de-bens, baixa-de-bens-rj |
| `bem.bemValores.dtUltimaReavaliacao` | baixa-de-bens-patrimoniais |
| `bem.bemValores.vlAquisicao` | baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `bem.bemValores.vlDepreciado` | baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `bem.bemValores.vlLiquidoContabil` | baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj, tce-rj-deliberacao-277-modelo-28-termo-de-baixa-definitiva-de-bens-patrimoniais-rj |
| `bem.bemValores.vlUltimaReavaliacao` | baixa-de-bens-patrimoniais |
| `bem.dataAquisicao` | baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `bem.descricao` | baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj, tce-rj-deliberacao-277-modelo-28-termo-de-baixa-definitiva-de-bens-patrimoniais-rj |
| `bem.dhTombamento` | baixa-de-bens-patrimoniais |
| `bem.estadoConservacao.descricao` | baixa-de-bens, baixa-de-bens-rj |
| `bem.grupoBem.descricao` | baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `bem.grupoBem.id` | baixa-de-bens, baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `bem.id` | baixa-de-bens-patrimoniais, baixa-de-bens-rj |
| `bem.numeroComprovante` | baixa-de-bens, baixa-de-bens-rj |
| `bem.numeroPlaca` | baixa-de-bens, baixa-de-bens-rj, tce-rj-deliberacao-277-modelo-28-termo-de-baixa-definitiva-de-bens-patrimoniais-rj |
| `bem.numeroRegistro` | baixa-de-bens-patrimoniais, csv-controle-migracao-cloud-patrimonio |
| `bem.organograma.configuracao.mascara` | baixa-de-bens, baixa-de-bens-rj |
| `bem.organograma.descricao` | baixa-de-bens, baixa-de-bens-rj |
| `bem.organograma.id` | baixa-de-bens, baixa-de-bens-rj |
| `bem.organograma.numero` | baixa-de-bens, baixa-de-bens-rj |
| `bem.situacaoBem` | baixa-de-bens-patrimoniais |
| `entidade.id` | csv-controle-migracao-cloud-patrimonio |
| `fornecedor.pessoa.nome` | baixa-de-bens, baixa-de-bens-rj |
| `id` | baixa-de-bens, baixa-de-bens-rj, csv-controle-migracao-cloud-patrimonio |
| `numeroBem` | baixa-de-bens-patrimoniais |
| `valorDiferenca` | baixa-de-bens-patrimoniais |
| `valorVenda` | baixa-de-bens-patrimoniais |

## Dados.patrimonio.v1.baixas

Usado em 3 exemplo(s): csv-controle-migracao-cloud-patrimonio, excluirmigracao, exclusao-baixa

| Campo | Visto em |
|---|---|
| `dhBaixa` | csv-controle-migracao-cloud-patrimonio, excluirmigracao, exclusao-baixa |
| `entidade.id` | csv-controle-migracao-cloud-patrimonio, excluirmigracao, exclusao-baixa |
| `id` | csv-controle-migracao-cloud-patrimonio, excluirmigracao, exclusao-baixa |
| `tipoBaixa.descricao` | csv-controle-migracao-cloud-patrimonio |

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
| `baixa.dhBaixa` | conferencia-de-patrimonio-x-contabilidade, tce-rj-deliberacao-277-modelo-23-arrolamento-dos-bens-moveis-rj, tce-rj-deliberacao-277-modelo-24-arrolamento-dos-bens-imoveis-rj, transparencia-2-gerar-arquivos |
| `baixa.motivo` | transparencia-2-gerar-arquivos |
| `baixa.numeroLote` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `baixa.observacao` | transparencia-2-gerar-arquivos |
| `bem.bemValores.anosVidaUtil` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `bem.bemValores.dtUltimaReavaliacao` | conferencia-de-patrimonio-x-contabilidade |
| `bem.bemValores.vlAquisicao` | baixa-de-bens-patrimoniais, conferencia-de-patrimonio-x-contabilidade, depreciacao-exaustao-amortizacao-de-bens-acumulado, tce-rj-deliberacao-277-modelo-23-arrolamento-dos-bens-moveis-rj (+1) |
| `bem.bemValores.vlAquisicaoConvertido` | transparencia-2-gerar-arquivos |
| `bem.bemValores.vlDepreciado` | baixa-de-bens-patrimoniais |
| `bem.bemValores.vlLiquidoContabil` | baixa-de-bens-patrimoniais, transferencias-de-bens |
| `bem.bemValores.vlUltimaReavaliacao` | baixa-de-bens-patrimoniais, conferencia-de-patrimonio-x-contabilidade |
| `bem.dataAquisicao` | custom-bens-com-ano-de-aquisicao-diferente-do-ano-de-tombamento, depreciacao-exaustao-amortizacao-de-bens-acumulado, movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj (+5) |
| `bem.descricao` | depreciacao-exaustao-amortizacao-de-bens-acumulado, listagem-de-bens-em-desuso, movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj (+6) |
| `bem.entidade.bairro` | transferencias-de-bens |
| `bem.entidade.cep` | transferencias-de-bens |
| `bem.entidade.cnpj` | transferencias-de-bens |
| `bem.entidade.codigoTce` | transferencias-de-bens |
| `bem.entidade.complemento` | transferencias-de-bens |
| `bem.entidade.email` | transferencias-de-bens |
| `bem.entidade.endereco` | transferencias-de-bens |
| `bem.entidade.esfera` | transferencias-de-bens |
| `bem.entidade.fax` | transferencias-de-bens |
| `bem.entidade.fusoHorario` | transferencias-de-bens |
| `bem.entidade.horarioAtendimento` | transferencias-de-bens |
| `bem.entidade.id` | exportacao-de-dados-do-patrimonio, transferencias-de-bens |
| `bem.entidade.nome` | relatorio-de-historicos-de-alteracao-de-placas-de-bens, transferencias-de-bens |
| `bem.entidade.nomeEstado` | transferencias-de-bens |
| `bem.entidade.nomeMunicipio` | transferencias-de-bens |
| `bem.entidade.numero` | transferencias-de-bens |
| `bem.entidade.rpps` | transferencias-de-bens |
| `bem.entidade.sigla` | transferencias-de-bens |
| `bem.entidade.site` | transferencias-de-bens |
| `bem.entidade.telefone` | transferencias-de-bens |
| `bem.especieBem.descricao` | transparencia-2-gerar-arquivos |
| `bem.estadoConservacao.descricao` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `bem.grupoBem.descricao` | depreciacao-exaustao-amortizacao-de-bens-acumulado, relatorio-de-historicos-de-alteracao-de-placas-de-bens, transferencias-de-bens |
| `bem.grupoBem.id` | depreciacao-exaustao-amortizacao-de-bens-acumulado |
| `bem.id` | baixa-de-bens-patrimoniais, conferencia-de-patrimonio-x-contabilidade, controle-de-bens, depreciacao-exaustao-amortizacao-de-bens-acumulado (+9) |
| `bem.localizacaoFisica.descricao` | transparencia-2-gerar-arquivos |
| `bem.numeroComprovante` | transparencia-2-gerar-arquivos |
| `bem.numeroPlaca` | custom-bens-com-ano-de-aquisicao-diferente-do-ano-de-tombamento, depreciacao-exaustao-amortizacao-de-bens-acumulado, movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj (+7) |
| `bem.numeroRegistro` | baixa-de-bens-patrimoniais, conferencia-de-patrimonio-x-contabilidade, depreciacao-exaustao-amortizacao-de-bens-acumulado, exportacao-de-dados-do-patrimonio (+7) |
| `bem.observacao` | tce-rj-deliberacao-277-modelo-23-arrolamento-dos-bens-moveis-rj, tce-rj-deliberacao-277-modelo-24-arrolamento-dos-bens-imoveis-rj |
| `bem.organograma.configuracao.id` | transparencia-2-gerar-arquivos |
| `bem.organograma.descricao` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2, relatorio-de-historicos-de-alteracao-de-placas-de-bens (+2) |
| `bem.organograma.id` | transferencias-de-bens |
| `bem.organograma.numero` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2, relatorio-de-historicos-de-alteracao-de-placas-de-bens (+2) |
| `bem.responsavel.pessoa.nome` | transparencia-2-gerar-arquivos |
| `bem.situacaoBem` | depreciacao-exaustao-amortizacao-de-bens-acumulado, transparencia-2-gerar-arquivos |
| `bem.tipoAquisicao.classificacao` | transparencia-2-gerar-arquivos |
| `bem.tipoAquisicao.descricao` | transparencia-2-gerar-arquivos |
| `bem.tipoBem.classificacao` | relatorio-de-historicos-de-alteracao-de-placas-de-bens |
| `bem.tipoComprovante.descricao` | transparencia-2-gerar-arquivos |
| `bem.tipoComprovante.tipo` | transparencia-2-gerar-arquivos |
| `bemImovel.id` | rest-script-migracao-patrimonio |
| `bemImovel.matricula` | deliberacao-tce-rj-285-18-modelo-10, deliberacao-tcerj-285-18-modelo-10-csv, deliberacao-tcerj-285-18-modelo-10-pmi |
| `bemRelacionado.numeroRegistro` | controle-de-bens-rj |
| `bemValores.anosVidaUtil` | listagem-de-bens-em-desuso, listagem-de-bens-em-desuso-rj |
| `bemValores.dtInicioDepreciacao` | controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj, controle-de-bens-rj (+4) |
| `bemValores.dtUltimaReavaliacao` | deliberacao-tce-rj-285-18-modelo-10, deliberacao-tcerj-285-18-modelo-10-csv, deliberacao-tcerj-285-18-modelo-10-pmi, relacao-de-bens-rj (+2) |
| `bemValores.id` | rest-script-migracao-patrimonio |
| `bemValores.metodoDepreciacao.descricao` | controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj |
| `bemValores.moeda.id` | exportardados |
| `bemValores.moeda.sigla` | relatorio-analitico-de-bens-e-valores |
| `bemValores.saldoDepreciar` | relacao-de-bens-rj, relacao-de-bens-rj-antigo, relatorio-analitico-de-bens-e-valores, relatorio-grafico-de-estado-de-conservacao-dos-bens |
| `bemValores.taxaDepreciacaoAnual` | controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj, controle-de-bens-rj (+2) |
| `bemValores.vlAquisicao` | conferencia-de-patrimonio-x-contabilidade, controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj (+11) |
| `bemValores.vlAquisicaoConvertido` | relatorio-analitico-de-bens-e-valores |
| `bemValores.vlDepreciado` | conferencia-de-patrimonio-x-contabilidade, relacao-de-bens-rj, relacao-de-bens-rj-antigo, relatorio-analitico-de-bens-e-valores |
| `bemValores.vlDepreciavel` | relacao-de-bens-rj, relacao-de-bens-rj-antigo, relatorio-analitico-de-bens-e-valores |
| `bemValores.vlLiquidoContabil` | conferencia-de-patrimonio-x-contabilidade, controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj (+11) |
| `bemValores.vlResidual` | relacao-de-bens-rj, relacao-de-bens-rj-antigo, relatorio-analitico-de-bens-e-valores |
| `bemValores.vlUltimaReavaliacao` | conferencia-de-patrimonio-x-contabilidade, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj, deliberacao-tce-rj-285-18-modelo-10 (+4) |
| `camposAdicionais.BensDoados.processoNumAno` | controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj |
| `consomeCombustivel` | rest-script-migracao-patrimonio |
| `dataAquisicao` | com-transf-de-ent-e-grupo-tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-descontinuado, controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj (+17) |
| `dataFinalGarantia` | rest-script-migracao-patrimonio |
| `dataHoraAlteracao` | controle-de-bens, relatorio-de-historicos-de-alteracao-de-placas-de-bens |
| `dataHoraCriacao` | relatorio-de-historicos-de-alteracao-de-placas-de-bens |
| `dataInclusao` | deliberacao-tce-rj-285-18-modelo-10, deliberacao-tcerj-285-18-modelo-10-csv, deliberacao-tcerj-285-18-modelo-10-pmi, rest-script-migracao-patrimonio |
| `dataInicioGarantia` | rest-script-migracao-patrimonio |
| `depreciacao.dhDepreciacao` | baixa-de-bens-patrimoniais |
| `depreciacao.nroLote` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `depreciacao.vlTotalDepreciacao` | baixa-de-bens-patrimoniais |
| `descricao` | conferencia-de-patrimonio-x-contabilidade, controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj (+19) |
| `dhHistorico` | controle-de-bens, listagem-de-bens-em-desuso |
| `dhMovimento` | baixa-de-bens-patrimoniais, conferencia-de-patrimonio-x-contabilidade, custom-bens-com-ano-de-aquisicao-diferente-do-ano-de-tombamento, depreciacao-exaustao-amortizacao-de-bens-acumulado (+9) |
| `dhTombamento` | controle-de-bens-paisagem-rj, exportardados |
| `dtProximaManutencao` | rest-script-migracao-patrimonio |
| `entidade.id` | csv-controle-migracao-cloud-patrimonio, exclusao-bens, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, exportardados (+1) |
| `entidade.nomeMunicipio` | deliberacao-tce-rj-285-18-modelo-10, deliberacao-tcerj-285-18-modelo-10-csv, deliberacao-tcerj-285-18-modelo-10-pmi |
| `entidade.sigla` | deliberacao-tce-rj-285-18-modelo-10 |
| `especieBem.descricao` | relacao-de-bens-rj, relacao-de-bens-rj-antigo, relatorio-analitico-de-bens-e-valores |
| `especieBem.id` | rest-script-migracao-patrimonio |
| `estadoConservacao.descricao` | csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-de-bens-em-desuso, listagem-de-bens-em-desuso-rj (+3) |
| `estadoConservacao.id` | csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, rest-script-migracao-patrimonio |
| `estadoConservacao.percentual` | relatorio-grafico-de-estado-de-conservacao-dos-bens |
| `estorno.baixa.numeroLote` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `estorno.id` | tce-rj-deliberacao-277-modelo-19-termo-de-transferencia-de-responsabilidade-bens-patrimoniais-rj, tce-rj-deliberacao-277-modelo-23-arrolamento-dos-bens-moveis-rj, tce-rj-deliberacao-277-modelo-24-arrolamento-dos-bens-imoveis-rj |
| `fornecedor.id` | entradas-por-docfiscal, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, rest-script-migracao-patrimonio |
| `fornecedor.pessoa.celular` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `fornecedor.pessoa.cpfCnpj` | entradas-por-docfiscal, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `fornecedor.pessoa.email` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `fornecedor.pessoa.id` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `fornecedor.pessoa.nome` | deliberacao-tce-rj-285-18-modelo-10, deliberacao-tcerj-285-18-modelo-10-csv, deliberacao-tcerj-285-18-modelo-10-pmi, entradas-por-docfiscal (+3) |
| `fornecedor.pessoa.telefone` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `fornecedor.pessoa.tipo` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `grupoBem.descricao` | baixa-de-bens-patrimoniais, conferencia-de-patrimonio-x-contabilidade, controle-de-bens, controle-de-bens-paisagem-rj (+19) |
| `grupoBem.id` | balancete-com-detalhamento, conferencia-de-patrimonio-x-contabilidade, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao (+4) |
| `grupoBem.tipoBem.classificacao` | tce-rj-deliberacao-277-modelo-19-termo-de-transferencia-de-responsabilidade-bens-patrimoniais-rj, tce-rj-deliberacao-277-modelo-23-arrolamento-dos-bens-moveis-rj, tce-rj-deliberacao-277-modelo-24-arrolamento-dos-bens-imoveis-rj |
| `id` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, conferencia-de-patrimonio-x-contabilidade, controle-de-bens (+26) |
| `localizacaoFisica.descricao` | controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj, controle-de-bens-rj (+7) |
| `localizacaoFisica.endereco.bairro.nome` | deliberacao-tce-rj-285-18-modelo-10, deliberacao-tcerj-285-18-modelo-10-csv, deliberacao-tcerj-285-18-modelo-10-pmi |
| `localizacaoFisica.endereco.logradouro.nome` | deliberacao-tce-rj-285-18-modelo-10, deliberacao-tcerj-285-18-modelo-10-csv, deliberacao-tcerj-285-18-modelo-10-pmi |
| `localizacaoFisica.endereco.municipio.nome` | deliberacao-tce-rj-285-18-modelo-10, deliberacao-tcerj-285-18-modelo-10-csv, deliberacao-tcerj-285-18-modelo-10-pmi |
| `localizacaoFisica.endereco.numero` | deliberacao-tce-rj-285-18-modelo-10, deliberacao-tcerj-285-18-modelo-10-csv, deliberacao-tcerj-285-18-modelo-10-pmi |
| `localizacaoFisica.id` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao, exportardados, rest-script-migracao-patrimonio, termo-de-responsabilidade (+1) |
| `numeroAnoEmpenho` | controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj, controle-de-bens-rj (+5) |
| `numeroAnoProcesso` | controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj, controle-de-bens-rj (+5) |
| `numeroComprovante` | controle-de-bens, entradas-por-docfiscal, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-de-bens-em-desuso (+4) |
| `numeroPlaca` | balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj (+18) |
| `numeroRegistro` | conferencia-de-patrimonio-x-contabilidade, controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj (+14) |
| `observacao` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relacao-de-bens-rj, relacao-de-bens-rj-antigo, rest-script-migracao-patrimonio (+1) |
| `organograma.configuracao.id` | exportardados |
| `organograma.configuracao.mascara` | relatorio-analitico-de-bens-e-valores |
| `organograma.descricao` | controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj, controle-de-bens-rj (+13) |
| `organograma.id` | controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj, controle-de-bens-rj (+6) |
| `organograma.numero` | controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj, controle-de-bens-rj (+11) |
| `origem` | balancete-com-detalhamento, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, conferencia-de-patrimonio-x-contabilidade (+13) |
| `qtdDiasGarantia` | rest-script-migracao-patrimonio |
| `reavaliacao.dhReavaliacao` | relacao-de-bens-rj, relacao-de-bens-rj-antigo |
| `reavaliacao.numeroLote` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2 |
| `reavaliacao.tipoReavaliacaoDesvalorizacao.descricao` | relatorio-para-contabilizacao, relatorio-para-contabilizacao-script |
| `reavaliacao.tipoReavaliacaoValorizacao.descricao` | relatorio-para-contabilizacao, relatorio-para-contabilizacao-script |
| `responsavel.id` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao, rest-script-migracao-patrimonio, termo-de-responsabilidade, termo-de-responsabilidade-rj |
| `responsavel.pessoa.id` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `responsavel.pessoa.nome` | controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj, controle-de-bens-rj (+8) |
| `situacao` | controle-de-bens, listagem-de-bens-em-desuso, transparencia-2-gerar-arquivos |
| `situacaoBem` | conferencia-de-patrimonio-x-contabilidade, controle-de-bens, controle-de-bens-paisagem-rj, controle-de-bens-por-organograma-paisagem-rj (+11) |
| `tipoAquisicao.descricao` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `tipoAquisicao.id` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao, rest-script-migracao-patrimonio |
| `tipoBem.classificacao` | tce-rj-deliberacao-277-modelo-25-demostrativos-de-imoveis-e-intangiveis-nao-inventariados-rj |
| `tipoBem.descricao` | controle-de-bens, relacao-de-bens-rj, relacao-de-bens-rj-antigo, relatorio-analitico-de-bens-e-valores |
| `tipoBem.id` | rest-script-migracao-patrimonio |
| `tipoComprovante.descricao` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `tipoComprovante.id` | exportacao-de-dados-do-patrimonio-para-bens-em-edicao, rest-script-migracao-patrimonio |
| `tipoComprovante.tipo` | listagem-de-bens-em-desuso, listagem-de-bens-em-desuso-rj |
| `tipoReavaliacao.variacao` | balancete-com-detalhamento, conferencia-de-patrimonio-x-contabilidade, movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj (+6) |
| `tipoUtilizacaoBem.classificacao` | deliberacao-tce-rj-285-18-modelo-10, deliberacao-tcerj-285-18-modelo-10-csv, deliberacao-tcerj-285-18-modelo-10-pmi |
| `tipoUtilizacaoBem.id` | rest-script-migracao-patrimonio |
| `transferencia.dhTransferencia` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, transferencias-de-bens |
| `transferencia.entidade.nome` | transferencias-de-bens |
| `transferencia.entidadeDestino.nome` | transferencias-de-bens |
| `transferencia.especieBem.descricao` | transferencias-de-bens |
| `transferencia.grupoBem.descricao` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, transferencias-de-bens |
| `transferencia.grupoBem.tipoBem.classificacao` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada |
| `transferencia.grupoBem.tipoBem.descricao` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada |
| `transferencia.id` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada |
| `transferencia.localizacaoFisica.descricao` | transferencias-de-bens |
| `transferencia.nroTransferencia` | movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2, transferencias-de-bens |
| `transferencia.observacao` | transferencias-de-bens |
| `transferencia.organograma.descricao` | movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2, transferencias-de-bens |
| `transferencia.organograma.id` | transferencias-de-bens |
| `transferencia.organograma.numero` | movimentacao-dos-bens-patrimoniais-rj, movimentacao-dos-bens-patrimoniais-rj-v2, transferencias-de-bens |
| `transferencia.responsavel.pessoa.cpfCnpj` | transferencias-de-bens |
| `transferencia.responsavel.pessoa.nome` | transferencias-de-bens |
| `transferencia.tipoTransferencia.classificacao` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, movimentacao-dos-bens-patrimoniais, movimentacao-dos-bens-patrimoniais-rj (+2) |
| `transferencia.tipoTransferencia.descricao` | transferencias-de-bens |
| `transferencia.tipoTransferencia.id` | transferencias-de-bens |
| `transferenciaBemOriginal.especieBem.descricao` | transferencias-de-bens |
| `transferenciaBemOriginal.grupoBem.descricao` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada, transferencias-de-bens |
| `transferenciaBemOriginal.grupoBem.tipoBem.classificacao` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada |
| `transferenciaBemOriginal.grupoBem.tipoBem.descricao` | balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada |
| `transferenciaBemOriginal.id` | transferencias-de-bens |
| `transferenciaBemOriginal.localizacaoFisica.descricao` | transferencias-de-bens |
| `transferenciaBemOriginal.organograma.descricao` | transferencias-de-bens |
| `transferenciaBemOriginal.organograma.id` | transferencias-de-bens |
| `transferenciaBemOriginal.organograma.numero` | transferencias-de-bens |
| `transferenciaBemOriginal.responsavel.pessoa.cpfCnpj` | transferencias-de-bens |
| `transferenciaBemOriginal.responsavel.pessoa.nome` | transferencias-de-bens |
| `usuarioAlteracao` | relatorio-de-historicos-de-alteracao-de-placas-de-bens |
| `usuarioCriacao` | relatorio-de-historicos-de-alteracao-de-placas-de-bens |
| `vlLiquidoAnterior` | conferencia-de-patrimonio-x-contabilidade, relacao-de-bens-rj, relacao-de-bens-rj-antigo, tce-rj-deliberacao-277-modelo-19-termo-de-transferencia-de-responsabilidade-bens-patrimoniais-rj (+2) |
| `vlMovimento` | baixa-de-bens-patrimoniais, balancete-com-detalhamento, balancete-de-verificacao-sintetico-rj, balancete-de-verificacao-sintetico-rj-com-depreciacao-separada (+14) |

## Dados.patrimonio.v1.bensSaldos

Usado em 1 exemplo(s): balancete-com-detalhamento

| Campo | Visto em |
|---|---|
| `dataAquisicao` | balancete-com-detalhamento |
| `dataInclusao` | balancete-com-detalhamento |
| `descricao` | balancete-com-detalhamento |
| `dhTombamento` | balancete-com-detalhamento |
| `grupoBem.id` | balancete-com-detalhamento |
| `numeroPlaca` | balancete-com-detalhamento |
| `vlSaldo` | balancete-com-detalhamento |

## Dados.patrimonio.v1.cedenciasBens

Usado em 1 exemplo(s): listagem-de-bens-em-cessao

| Campo | Visto em |
|---|---|
| `bem.bemValores.anosVidaUtil` | listagem-de-bens-em-cessao |
| `bem.bemValores.vlAquisicao` | listagem-de-bens-em-cessao |
| `bem.bemValores.vlLiquidoContabil` | listagem-de-bens-em-cessao |
| `bem.dataAquisicao` | listagem-de-bens-em-cessao |
| `bem.descricao` | listagem-de-bens-em-cessao |
| `bem.estadoConservacao.descricao` | listagem-de-bens-em-cessao |
| `bem.id` | listagem-de-bens-em-cessao |
| `bem.localizacaoFisica.id` | listagem-de-bens-em-cessao |
| `bem.numeroComprovante` | listagem-de-bens-em-cessao |
| `bem.numeroPlaca` | listagem-de-bens-em-cessao |
| `bem.numeroRegistro` | listagem-de-bens-em-cessao |
| `bem.tipoComprovante.tipo` | listagem-de-bens-em-cessao |
| `cedencia.dtCedencia` | listagem-de-bens-em-cessao |
| `cedencia.dtPrazoRetorno` | listagem-de-bens-em-cessao |
| `cedencia.dtRetorno` | listagem-de-bens-em-cessao |
| `cedencia.obsRetorno` | listagem-de-bens-em-cessao |
| `cedencia.observacao` | listagem-de-bens-em-cessao |
| `cedencia.responsavel.pessoa.nome` | listagem-de-bens-em-cessao |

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

| Campo | Visto em |
|---|---|
| `configuracao.mascara` | baixa-de-bens, baixa-de-bens-rj |
| `organograma.descricao` | baixa-de-bens, baixa-de-bens-rj |
| `organograma.id` | baixa-de-bens, baixa-de-bens-rj |
| `organograma.nivel` | baixa-de-bens, baixa-de-bens-rj |
| `organograma.numero` | baixa-de-bens, baixa-de-bens-rj |
| `parametroExercicio.exercicio` | baixa-de-bens, baixa-de-bens-rj |

## Dados.patrimonio.v1.depreciacaoBens

Usado em 10 exemplo(s): cmm-depreciacao-metodo-linear-proporcional, csv-controle-migracao-cloud-patrimonio, depreciacao-exaustao-amortizacao-de-bens, depreciacao-exaustao-amortizacao-de-bens-grupo, depreciacao-exaustao-amortizacao-de-bens-grupo-ativos, depreciacao-metodo-linear, depreciacao-metodo-linear-2, depreciacao-metodo-linear-por-periodo ...

| Campo | Visto em |
|---|---|
| `bem.bemValores.anosVidaUtil` | depreciacao-exaustao-amortizacao-de-bens |
| `bem.bemValores.dtInicioDepreciacao` | cmm-depreciacao-metodo-linear-proporcional, depreciacao-metodo-linear-unico |
| `bem.bemValores.taxaDepreciacaoAnual` | cmm-depreciacao-metodo-linear-proporcional, depreciacao-metodo-linear, depreciacao-metodo-linear-2, depreciacao-metodo-linear-unico |
| `bem.bemValores.vlAquisicao` | planilha-depreciacao-custom |
| `bem.bemValores.vlDepreciavel` | cmm-depreciacao-metodo-linear-proporcional, depreciacao-metodo-linear, depreciacao-metodo-linear-2, depreciacao-metodo-linear-unico |
| `bem.bemValores.vlLiquidoContabil` | depreciacao-metodo-linear, depreciacao-metodo-linear-2, depreciacao-metodo-linear-unico |
| `bem.dataUltimaDepreciacao` | depreciacao-metodo-linear-unico |
| `bem.descricao` | depreciacao-exaustao-amortizacao-de-bens |
| `bem.grupoBem.descricao` | depreciacao-exaustao-amortizacao-de-bens |
| `bem.grupoBem.id` | depreciacao-exaustao-amortizacao-de-bens |
| `bem.id` | depreciacao-exaustao-amortizacao-de-bens, depreciacao-metodo-linear-unico, planilha-depreciacao-custom |
| `bem.numeroPlaca` | depreciacao-exaustao-amortizacao-de-bens, depreciacao-metodo-linear-unico, planilha-depreciacao-custom |
| `bem.numeroRegistro` | csv-controle-migracao-cloud-patrimonio, planilha-depreciacao-custom |
| `depreciacao.dhDepreciacao` | depreciacao-metodo-linear-unico, planilha-depreciacao-custom |
| `depreciacao.entidade.id` | planilha-depreciacao-custom |
| `depreciacao.entidade.nome` | planilha-depreciacao-custom |
| `depreciacao.id` | planilha-depreciacao-custom |
| `depreciacao.mesAno` | cmm-depreciacao-metodo-linear-proporcional, csv-controle-migracao-cloud-patrimonio, depreciacao-exaustao-amortizacao-de-bens |
| `depreciacao.nroLote` | depreciacao-exaustao-amortizacao-de-bens |
| `dhMovimento` | planilha-depreciacao-custom |
| `id` | csv-controle-migracao-cloud-patrimonio, depreciacao-exaustao-amortizacao-de-bens, depreciacao-exaustao-amortizacao-de-bens-grupo, depreciacao-exaustao-amortizacao-de-bens-grupo-ativos |
| `origem` | planilha-depreciacao-custom |
| `reavaliacao.id` | planilha-depreciacao-custom |
| `vlAtualizado` | depreciacao-exaustao-amortizacao-de-bens, depreciacao-exaustao-amortizacao-de-bens-grupo, depreciacao-exaustao-amortizacao-de-bens-grupo-ativos, planilha-depreciacao-custom |
| `vlDepreciado` | cmm-depreciacao-metodo-linear-proporcional, depreciacao-exaustao-amortizacao-de-bens, depreciacao-exaustao-amortizacao-de-bens-grupo, depreciacao-exaustao-amortizacao-de-bens-grupo-ativos (+4) |
| `vlLiquidoAnterior` | planilha-depreciacao-custom |
| `vlMovimento` | planilha-depreciacao-custom |

## Dados.patrimonio.v1.depreciacoes

Usado em 4 exemplo(s): csv-controle-migracao-cloud-patrimonio, excluirmigracao, exclusao-depreciacao, valores-da-depreciacao

| Campo | Visto em |
|---|---|
| `dhDepreciacao` | exclusao-depreciacao, valores-da-depreciacao |
| `entidade.id` | csv-controle-migracao-cloud-patrimonio, excluirmigracao, exclusao-depreciacao, valores-da-depreciacao |
| `id` | csv-controle-migracao-cloud-patrimonio, excluirmigracao, exclusao-depreciacao, valores-da-depreciacao |
| `mesAno` | csv-controle-migracao-cloud-patrimonio, excluirmigracao, valores-da-depreciacao |
| `nroLote` | excluirmigracao, valores-da-depreciacao |
| `responsavel.pessoa.nome` | valores-da-depreciacao |
| `situacao` | csv-controle-migracao-cloud-patrimonio |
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

| Campo | Visto em |
|---|---|
| `codClasse` | relatorio-cadastral |
| `descricao` | csv-controle-migracao-cloud-patrimonio, relatorio-cadastral |
| `entidade.id` | excluirmigracao |
| `grupoBem.descricao` | csv-controle-migracao-cloud-patrimonio, relatorio-cadastral |
| `grupoBem.tipoBem.descricao` | csv-controle-migracao-cloud-patrimonio |
| `id` | csv-controle-migracao-cloud-patrimonio, excluirmigracao, relatorio-cadastral |

## Dados.patrimonio.v1.gruposBem

Usado em 6 exemplo(s): balancete-com-detalhamento, csv-controle-migracao-cloud-patrimonio, excluirmigracao, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relatorio-cadastral

| Campo | Visto em |
|---|---|
| `descricao` | balancete-com-detalhamento, csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao (+1) |
| `entidade.id` | excluirmigracao |
| `id` | balancete-com-detalhamento, csv-controle-migracao-cloud-patrimonio, excluirmigracao, exportacao-de-dados-do-patrimonio (+2) |
| `metodoDepreciacao.descricao` | relatorio-cadastral |
| `percentualDepreciacaoAnual` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relatorio-cadastral |
| `percentualValorResidual` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relatorio-cadastral |
| `tipoBem.classificacao` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `tipoBem.descricao` | balancete-com-detalhamento, csv-controle-migracao-cloud-patrimonio, relatorio-cadastral |
| `vidaUtil` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relatorio-cadastral |

## Dados.patrimonio.v1.inventariosBens

Usado em 1 exemplo(s): bens-em-inventario

| Campo | Visto em |
|---|---|
| `bem.descricao` | bens-em-inventario |
| `bem.grupoBem.descricao` | bens-em-inventario |
| `bem.id` | bens-em-inventario |
| `bem.localizacaoFisica.descricao` | bens-em-inventario |
| `bem.localizacaoFisica.id` | bens-em-inventario |
| `bem.numeroPlaca` | bens-em-inventario |
| `bem.numeroRegistro` | bens-em-inventario |
| `bem.organograma.descricao` | bens-em-inventario |
| `bem.organograma.id` | bens-em-inventario |
| `bem.organograma.numero` | bens-em-inventario |
| `bem.responsavel.id` | bens-em-inventario |
| `bem.responsavel.pessoa.id` | bens-em-inventario |
| `bem.responsavel.pessoa.nome` | bens-em-inventario |
| `estadoConservacao.descricao` | bens-em-inventario |
| `id` | bens-em-inventario |
| `inventario.comissao.ato.numeroAto` | bens-em-inventario |
| `inventario.comissao.ato.tipoAto.descricao` | bens-em-inventario |
| `inventario.dhAbertura` | bens-em-inventario |
| `inventario.id` | bens-em-inventario |
| `inventario.nroInventario` | bens-em-inventario |
| `inventario.situacao` | bens-em-inventario |
| `localizacaoFisica.descricao` | bens-em-inventario |
| `localizacaoFisica.id` | bens-em-inventario |
| `organograma.descricao` | bens-em-inventario |
| `organograma.id` | bens-em-inventario |
| `organograma.numero` | bens-em-inventario |
| `responsavel.id` | bens-em-inventario |
| `responsavel.pessoa.id` | bens-em-inventario |
| `responsavel.pessoa.nome` | bens-em-inventario |
| `tipoConferencia.classificacao` | bens-em-inventario |
| `tipoConferencia.descricao` | bens-em-inventario |
| `tipoConferencia.id` | bens-em-inventario |

## Dados.patrimonio.v1.localizacoesFisicas

Usado em 3 exemplo(s): csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao

| Campo | Visto em |
|---|---|
| `descricao` | csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `entidade.id` | csv-controle-migracao-cloud-patrimonio |
| `id` | csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |

## Dados.patrimonio.v1.metodoDepreciacao

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

| Campo | Visto em |
|---|---|
| `descricao` | csv-controle-migracao-cloud-patrimonio |
| `entidade.id` | csv-controle-migracao-cloud-patrimonio |
| `id` | csv-controle-migracao-cloud-patrimonio |

## Dados.patrimonio.v1.municipios

Usado em 1 exemplo(s): csv-controle-migracao-cloud-patrimonio

| Campo | Visto em |
|---|---|
| `estado.uf` | csv-controle-migracao-cloud-patrimonio |
| `id` | csv-controle-migracao-cloud-patrimonio |
| `nome` | csv-controle-migracao-cloud-patrimonio |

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
| `bairro.municipio.estado.uf` | listagem-dos-fornecedores-rj, listagem-dos-responsaveis-rj |
| `bairro.municipio.nome` | listagem-dos-fornecedores-rj, listagem-dos-responsaveis-rj |
| `bairro.nome` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-dos-fornecedores-rj, listagem-dos-responsaveis-rj (+1) |
| `camposAdicionais.responsaveis.crc_responsavel` | deliberacao-tce-rj-285-18-modelo-10, tce-rj-deliberacao-277-modelo-19-termo-de-transferencia-de-responsabilidade-bens-patrimoniais-rj, tce-rj-deliberacao-277-modelo-23-arrolamento-dos-bens-moveis-rj |
| `cargo.nome` | deliberacao-tce-rj-285-18-modelo-10, relatorio-cadastral |
| `cep` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relatorio-cadastral |
| `complemento` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `complementoFuncao` | com-transf-de-ent-e-grupo-tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-descontinuado, deliberacao-tce-rj-285-18-modelo-10, relatorio-cadastral, tce-rj-deliberacao-277-modelo-19-termo-de-transferencia-de-responsabilidade-bens-patrimoniais-rj (+5) |
| `funcao` | relatorio-cadastral |
| `funcionarioMunicipio` | relatorio-cadastral |
| `id` | com-transf-de-ent-e-grupo-tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-descontinuado, csv-controle-migracao-cloud-patrimonio, deliberacao-tce-rj-285-18-modelo-10, exportacao-de-dados-do-patrimonio (+9) |
| `logradouro.nome` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-dos-fornecedores-rj, listagem-dos-responsaveis-rj (+1) |
| `logradouro.tipoLogradouro.descricao` | relatorio-cadastral |
| `matricula` | com-transf-de-ent-e-grupo-tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-descontinuado, deliberacao-tce-rj-285-18-modelo-10, relatorio-cadastral, tce-rj-deliberacao-277-modelo-19-termo-de-transferencia-de-responsabilidade-bens-patrimoniais-rj (+6) |
| `municipio.codigoIBGE` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `municipio.estado.uf` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relatorio-cadastral |
| `municipio.nome` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relatorio-cadastral |
| `naturezaCargo` | relatorio-cadastral |
| `numero` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-dos-fornecedores-rj, listagem-dos-responsaveis-rj (+1) |
| `pessoa.celular` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relatorio-cadastral |
| `pessoa.cpfCnpj` | csv-controle-migracao-cloud-patrimonio, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-dos-fornecedores-rj (+2) |
| `pessoa.email` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relatorio-cadastral |
| `pessoa.id` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, listagem-dos-fornecedores-rj, listagem-dos-responsaveis-rj (+1) |
| `pessoa.nome` | com-transf-de-ent-e-grupo-tce-rj-deliberacao-277-modelo-26-demonstrativo-da-movimentacao-dos-bens-patrimoniais-no-exercicio-rj-descontinuado, deliberacao-tce-rj-285-18-modelo-10, exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao (+10) |
| `pessoa.pessoaFisica.dataNascimento` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao |
| `pessoa.telefone` | exportacao-de-dados-do-patrimonio, exportacao-de-dados-do-patrimonio-para-bens-em-edicao, relatorio-cadastral |
| `pessoa.tipo` | listagem-dos-fornecedores-rj |
| `porteEmpresa` | relatorio-cadastral |

## Dados.patrimonio.v1.portalGestor

Usado em 1 exemplo(s): portal-do-gestor-enviar-dados

## Dados.patrimonio.v1.portalGestorDados

Usado em 1 exemplo(s): portal-do-gestor-enviar-dados

## Dados.patrimonio.v1.portalGestorPowerNumber

Usado em 1 exemplo(s): portal-do-gestor-enviar-dados

## Dados.patrimonio.v1.reavaliacao

Usado em 1 exemplo(s): exclusao-reavaliacao

| Campo | Visto em |
|---|---|
| `dhReavaliacao` | exclusao-reavaliacao |
| `entidade.id` | exclusao-reavaliacao |
| `id` | exclusao-reavaliacao |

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
| `bem.grupoBem.metodoDepreciacao.classificacao` | reavaliacao-de-bens-service-layer |
| `bem.grupoBem.metodoDepreciacao.id` | reavaliacao-de-bens-service-layer |
| `bem.grupoBem.metodoDepreciacao.idScript` | reavaliacao-de-bens-service-layer |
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
| `id` | reavaliacao-de-bens, reavaliacao-de-bens-rj, reavaliacao-de-bens-service-layer |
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

| Campo | Visto em |
|---|---|
| `dhTransferencia` | excluirmigracao, exclusao-transferencia |
| `entidade.id` | excluirmigracao, exclusao-transferencia |
| `id` | excluirmigracao, exclusao-transferencia |
| `nroTransferencia` | excluirmigracao |

## Dados.patrimonio.v1.transparencia

Usado em 2 exemplo(s): transparencia-1-enviar-arquivos, transparencia-cloud-enviar

| Campo | Visto em |
|---|---|
| `acaoDado` | transparencia-cloud-enviar |
| `cargaInicial` | transparencia-1-enviar-arquivos, transparencia-cloud-enviar |
| `chaveAcesso` | transparencia-1-enviar-arquivos |
| `configuracaoPadraoTransp.emailRetorno` | transparencia-1-enviar-arquivos, transparencia-cloud-enviar |
| `configuracaoPadraoTransp.entidade.cnpj` | transparencia-1-enviar-arquivos |
| `configuracaoPadraoTransp.gerarValorBem` | transparencia-1-enviar-arquivos, transparencia-cloud-enviar |
| `configuracaoPadraoTransp.gerarValorSuperior` | transparencia-1-enviar-arquivos, transparencia-cloud-enviar |
| `dhUltimoEnvio` | transparencia-1-enviar-arquivos |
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

