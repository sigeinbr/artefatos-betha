# Fontes observadas nos exemplos: contabil

Gerado por `python ferramentas/catalogo_fontes.py contabil` a partir de `exemplos/contabil/`.
Mostra os campos que os exemplos válidos pedem em `busca(campos: ...)`, ou seja, campos que **existem**.
Para campos que nenhum exemplo usa, consulte **Explorar fontes de dados** no editor de scripts.

## Dados.almoxarifado.v1.movimentoAlmoxarifado

Usado em 1 exemplo(s): vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil

| Campo | Visto em |
|---|---|
| `entradaMaterial.numeroComprovante` | vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |
| `entradaMaterial.valorEntrada` | vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |
| `entradaMaterial.valorTotalItens` | vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |
| `material.codigoMaterial` | vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |
| `material.descricao` | vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |
| `material.grupo.descricao` | vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |
| `material.id` | vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |
| `saidaMaterial.valorTotalItens` | vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |
| `saidaMaterialItem.saidaMaterial.valorTotalItens` | vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |
| `saldoFinanceiro` | vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |
| `saldoFisico` | vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |
| `tipoMovimento` | vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |
| `valorTotalMovimento` | vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |

## Dados.compras.v1.entidades

Usado em 2 exemplo(s): contabilidade-enviar-dados-e-sfinge, relacao-de-prestacao-de-contas-de-consorcios

| Campo | Visto em |
|---|---|
| `bairro` | relacao-de-prestacao-de-contas-de-consorcios |
| `camposAdicionais.padrao.carac_entidade_100000` | contabilidade-enviar-dados-e-sfinge |
| `cep` | relacao-de-prestacao-de-contas-de-consorcios |
| `cnpj` | relacao-de-prestacao-de-contas-de-consorcios |
| `email` | relacao-de-prestacao-de-contas-de-consorcios |
| `endereco` | relacao-de-prestacao-de-contas-de-consorcios |
| `nome` | contabilidade-enviar-dados-e-sfinge |
| `nomeEstado` | relacao-de-prestacao-de-contas-de-consorcios |
| `nomeMunicipio` | relacao-de-prestacao-de-contas-de-consorcios |
| `numero` | relacao-de-prestacao-de-contas-de-consorcios |
| `site` | relacao-de-prestacao-de-contas-de-consorcios |
| `telefone` | relacao-de-prestacao-de-contas-de-consorcios |

## Dados.compras.v1.processosAdministrativos

Usado em 11 exemplo(s): anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou, gerararqempenho, nota-de-empenho, nota-de-empenho-com-no-da-despesa, nota-de-empenho-itaguai, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores, nota-de-empenho-rj-relatorio ...

| Campo | Visto em |
|---|---|
| `anoProtocolo` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |
| `camposAdicionais.padrao.codigoTipoInstrumentoPrev` | nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, relacao-de-empenhos-instrumento-ato-juridico, versao-em-lote-nota-de-empenho-rj |
| `camposAdicionais.padrao.numeroInstrumentoPrevTCE` | nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, relacao-de-empenhos-instrumento-ato-juridico, versao-em-lote-nota-de-empenho-rj |
| `dataProcesso` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou, gerararqempenho |
| `dhAto` | nota-de-empenho, nota-de-empenho-com-no-da-despesa, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores (+1) |
| `formaContratacao.anoSequencial` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |
| `formaContratacao.fundamentacaoLegal.artigo` | gerararqempenho |
| `formaContratacao.fundamentacaoLegal.inciso` | gerararqempenho |
| `formaContratacao.fundamentacaoLegal.lei` | gerararqempenho |
| `formaContratacao.numeroSequencial` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |
| `formaContratacao.processoAdministrativo.formaContratacao.anoSequencial` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |
| `formaContratacao.processoAdministrativo.formaContratacao.numeroSequencial` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |
| `formaContratacao.registroPreco` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |
| `id` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |
| `numeroProcesso` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |
| `objeto` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |
| `parametroExercicio.exercicio` | gerararqempenho |
| `processoAdministrativo.dataProcesso` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `processoAdministrativo.formaContratacao.fundamentacaoLegal.ano` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `processoAdministrativo.formaContratacao.fundamentacaoLegal.artigo` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `processoAdministrativo.formaContratacao.fundamentacaoLegal.id` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `processoAdministrativo.formaContratacao.fundamentacaoLegal.inciso` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `processoAdministrativo.formaContratacao.fundamentacaoLegal.lei` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `processoAdministrativo.numeroProtocolo` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `tipoAto` | nota-de-empenho, nota-de-empenho-com-no-da-despesa, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores (+1) |
| `valorTotalItens` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |

## Dados.compras.v1.solicitacoes

Usado em 1 exemplo(s): nota-de-empenho-com-itens-sus

| Campo | Visto em |
|---|---|
| `observacao` | nota-de-empenho-com-itens-sus |

## Dados.contabilidade.v1.ContaBancariaExercicioOrganograma

Usado em 1 exemplo(s): balancete-bancario

| Campo | Visto em |
|---|---|
| `organograma.descricao` | balancete-bancario |
| `organograma.id` | balancete-bancario |
| `organograma.nivel` | balancete-bancario |
| `organograma.numero` | balancete-bancario |
| `organograma.organogramaPai.descricao` | balancete-bancario |
| `organograma.organogramaPai.id` | balancete-bancario |
| `organograma.organogramaPai.nivel` | balancete-bancario |
| `organograma.organogramaPai.numero` | balancete-bancario |
| `organograma.organogramaPai.organogramaPai.descricao` | balancete-bancario |
| `organograma.organogramaPai.organogramaPai.id` | balancete-bancario |
| `organograma.organogramaPai.organogramaPai.nivel` | balancete-bancario |
| `organograma.organogramaPai.organogramaPai.numero` | balancete-bancario |
| `organograma.organogramaPai.organogramaPai.organogramaPai.descricao` | balancete-bancario |
| `organograma.organogramaPai.organogramaPai.organogramaPai.id` | balancete-bancario |
| `organograma.organogramaPai.organogramaPai.organogramaPai.nivel` | balancete-bancario |
| `organograma.organogramaPai.organogramaPai.organogramaPai.numero` | balancete-bancario |

## Dados.contabilidade.v1.acoes

Usado em 26 exemplo(s): anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa, balancete-da-despesa-detalhado-rj, balancete-da-despesa-rj, componente-util-filtro-nivel-conteudo, extrato-da-despesa, ficha-orcamentaria ...

| Campo | Visto em |
|---|---|
| `configuracaoAcao.id` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa, balancete-da-despesa-detalhado-rj (+20) |
| `descricao` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa, balancete-da-despesa-detalhado-rj (+4) |
| `finalidade` | relacao-de-acoes |
| `nivel` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa, balancete-da-despesa-detalhado-rj (+3) |
| `numero` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa, balancete-da-despesa-detalhado-rj (+17) |
| `numeroFormatado` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa, balancete-da-despesa-detalhado-rj (+16) |
| `numeroFormatadoReduzido` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa, balancete-da-despesa-detalhado-rj (+3) |
| `tipo` | relacao-de-acoes |

## Dados.contabilidade.v1.acrescimosDividas

Usado em 1 exemplo(s): relatorio-de-dividas-fundadas-e-precatorios

| Campo | Visto em |
|---|---|
| `data` | relatorio-de-dividas-fundadas-e-precatorios |
| `divida.id` | relatorio-de-dividas-fundadas-e-precatorios |
| `especificacao` | relatorio-de-dividas-fundadas-e-precatorios |
| `valor` | relatorio-de-dividas-fundadas-e-precatorios |

## Dados.contabilidade.v1.acrescimosPrecatorios

Usado em 1 exemplo(s): relatorio-de-dividas-fundadas-e-precatorios

| Campo | Visto em |
|---|---|
| `data` | relatorio-de-dividas-fundadas-e-precatorios |
| `especificacao` | relatorio-de-dividas-fundadas-e-precatorios |
| `precatorio.id` | relatorio-de-dividas-fundadas-e-precatorios |
| `valor` | relatorio-de-dividas-fundadas-e-precatorios |

## Dados.contabilidade.v1.administracoesRecursos

Usado em 2 exemplo(s): consulta-movimentacao-de-recursos-para-exclusao, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs

| Campo | Visto em |
|---|---|
| `entidade.nome` | consulta-movimentacao-de-recursos-para-exclusao |
| `exercicio.ano` | consulta-movimentacao-de-recursos-para-exclusao |
| `recurso.descricao` | consulta-movimentacao-de-recursos-para-exclusao, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `recurso.id` | consulta-movimentacao-de-recursos-para-exclusao, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `recurso.numero` | consulta-movimentacao-de-recursos-para-exclusao, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `recurso.tipo` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |

## Dados.contabilidade.v1.ajusteExtra

Usado em 3 exemplo(s): anexo-13-balanco-financeiro-relatorio, extrato-de-recursos, extrato-extraorcamentario

| Campo | Visto em |
|---|---|
| `finalidade` | extrato-de-recursos, extrato-extraorcamentario |
| `id` | extrato-de-recursos |
| `tipoAjusteExtra` | anexo-13-balanco-financeiro-relatorio, extrato-extraorcamentario |

## Dados.contabilidade.v1.ajustesRecursos

Usado em 5 exemplo(s): comparativo-orcamentario-x-financeiro-modelo-ii, consulta-movimentacao-de-recursos-para-exclusao, extrato-de-recursos, extrato-de-retencoes-consignacoes-entradas-e-saidas, extrato-extraorcamentario

| Campo | Visto em |
|---|---|
| `credor.credorFisica.pessoaFisica.cpf` | extrato-extraorcamentario |
| `credor.credorJuridica.pessoaJuridica.cnpj` | extrato-extraorcamentario |
| `credor.nome` | extrato-extraorcamentario |
| `credor.tipo` | extrato-extraorcamentario |
| `data` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `entidade.id` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `entidade.nome` | consulta-movimentacao-de-recursos-para-exclusao, extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `exercicio.ano` | consulta-movimentacao-de-recursos-para-exclusao |
| `finalidade` | extrato-de-recursos, extrato-extraorcamentario |
| `id` | extrato-de-recursos |
| `recursoDestino.descricao` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `recursoDestino.numero` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `recursoOrigem.descricao` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `recursoOrigem.numero` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoExercicio.retencao.descricao` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoExercicio.retencao.pagamentoAntecipado` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoExercicio.retencao.tipo` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `valor` | comparativo-orcamentario-x-financeiro-modelo-ii, extrato-de-retencoes-consignacoes-entradas-e-saidas |

## Dados.contabilidade.v1.alteracoesOrcamentariasReceitas

Usado em 1 exemplo(s): extrato-da-receita

| Campo | Visto em |
|---|---|
| `dataSancao` | extrato-da-receita |
| `finalidade` | extrato-da-receita |
| `id` | extrato-da-receita |
| `situacao` | extrato-da-receita |
| `valor` | extrato-da-receita |

## Dados.contabilidade.v1.anulacoes

Usado em 87 exemplo(s): comparativo-da-receita-lancada-com-arrecadada, dados-anulacao-de-liquidacao-de-empenhos-anteriores, dados-cancelamento-de-restos, dados-de-anulacao-de-restos-a-pagar, dados-de-anulacoes-de-empenhos, dados-de-anulacoes-de-liquidacoes, dados-de-anulacoes-de-pagamentos, dados-de-anulacoes-de-pagamentos-de-diarias ...

| Campo | Visto em |
|---|---|
| `anulacao` | nota-de-despesa-extra, nota-de-despesa-extra-com-origem, nota-de-despesa-extra-modelo-2, nota-de-despesa-extra-pmr (+2) |
| `anulacao.data` | comparativo-da-receita-lancada-com-arrecadada, dados-ordem-cronologica-de-empenhos, execucao-da-despesa-de-emendas-parlamentares, exportar-saldos-para-prefeitura (+29) |
| `anulacao.entidade.id` | comparativo-da-receita-lancada-com-arrecadada, dados-ordem-cronologica-de-empenhos, nota-de-anulacao-de-arrecadacao, nota-de-anulacao-de-despesa-extra (+10) |
| `anulacao.entidade.nome` | nota-de-anulacao-de-despesa-extra, nota-de-anulacao-de-liquidacao, nota-de-anulacao-de-liquidacao-pmrf, nota-de-arrecadacao (+3) |
| `anulacao.entidade.uf` | relacao-de-empenho-anulado |
| `anulacao.exercicio.ano` | comparativo-da-receita-lancada-com-arrecadada, dados-cancelamento-de-restos, dados-de-anulacoes-de-empenhos, dados-de-anulacoes-de-receitas-lancadas (+14) |
| `anulacao.id` | dados-de-anulacoes-de-receitas-lancadas, execucao-da-despesa-de-emendas-parlamentares, extrato-da-receita, nota-de-anulacao-de-arrecadacao (+16) |
| `anulacao.motivo` | dados-ordem-cronologica-de-empenhos, exportar-saldos-para-prefeitura, extrato-da-despesa, extrato-da-receita (+17) |
| `anulacao.valor` | comparativo-da-receita-lancada-com-arrecadada, dados-ordem-cronologica-de-empenhos, despesas-em-aberto-por-data-de-vencimento, execucao-da-despesa-de-emendas-parlamentares (+61) |
| `anulacaoPagamento.anulacao.data` | relatorio-de-resumo-do-processo-rj |
| `anulacaoPagamento.anulacao.valor` | relatorio-de-resumo-do-processo-rj |
| `anulacaoPagamento.numeroCadastro.numero` | pca-municipal-modelo-38 |
| `anulacaoPagamento.valorAnulacaoBaixa` | pca-municipal-modelo-38 |
| `arrecadacao.id` | nota-de-anulacao-de-arrecadacao |
| `baixa.data` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `baixa.numeroDocumento` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `cancelamentoConcomitante` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `cancelamentoResto` | dados-anulacao-de-liquidacao-de-empenhos-anteriores, dados-cancelamento-de-restos, dados-de-anulacoes-de-empenhos, dados-de-anulacoes-de-liquidacoes (+2) |
| `credor.id` | exportar-saldos-para-prefeitura, relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `credor.nome` | exportar-saldos-para-prefeitura, relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `data` | exportar-saldos-para-prefeitura, relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `despesa.numero` | exportar-saldos-para-prefeitura |
| `despesaExtra.camposAdicionais.padrao.ano_processo_desp` | relatorio-de-resumo-do-processo-rj |
| `despesaExtra.camposAdicionais.padrao.processo_desp` | relatorio-de-resumo-do-processo-rj |
| `despesaExtra.credor.id` | extrato-de-retencoes-consignacoes-entradas-e-saidas, relacao-de-pagamentos-efetuados-rj |
| `despesaExtra.credor.nome` | extrato-de-retencoes-consignacoes-entradas-e-saidas, relatorio-de-resumo-do-processo-rj |
| `despesaExtra.credor.nomeFantasia` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `despesaExtra.entidade.id` | relacao-de-pagamentos-efetuados-rj |
| `despesaExtra.exercicio.ano` | relacao-de-pagamentos-efetuados-rj, relatorio-de-resumo-do-processo-rj |
| `despesaExtra.id` | extrato-de-retencoes-consignacoes-entradas-e-saidas, relacao-de-comprovantes-fiscais, relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj (+1) |
| `despesaExtra.numeroCadastro.numero` | relatorio-de-resumo-do-processo-rj |
| `emLiquidacao.id` | nota-de-anulacao-de-em-liquidacao, nota-de-em-liquidacao |
| `empenho.credor.id` | exportar-saldos-para-prefeitura |
| `empenho.credor.nome` | relacao-de-empenho-anulado |
| `empenho.data` | exportar-saldos-para-prefeitura, lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022, relacao-de-empenho-anulado |
| `empenho.despesa.acao.descricao` | relacao-de-empenho-anulado |
| `empenho.despesa.acao.numero` | relacao-de-empenho-anulado |
| `empenho.despesa.funcao.descricao` | relacao-de-empenho-anulado |
| `empenho.despesa.funcao.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022, relacao-de-empenho-anulado |
| `empenho.despesa.id` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, situacao-da-despesa-rj |
| `empenho.despesa.natureza.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `empenho.despesa.numero` | relacao-de-empenho-anulado |
| `empenho.despesa.organograma.descricao` | relacao-de-empenho-anulado |
| `empenho.despesa.organograma.id` | relacao-de-empenho-anulado |
| `empenho.despesa.organograma.numero` | relacao-de-empenho-anulado |
| `empenho.despesa.organograma.organogramaPai.descricao` | relacao-de-empenho-anulado |
| `empenho.despesa.organograma.organogramaPai.numero` | relacao-de-empenho-anulado |
| `empenho.despesa.programa.descricao` | relacao-de-empenho-anulado |
| `empenho.despesa.programa.numero` | relacao-de-empenho-anulado |
| `empenho.despesa.subfuncao.descricao` | relacao-de-empenho-anulado |
| `empenho.despesa.subfuncao.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022, relacao-de-empenho-anulado |
| `empenho.divida.credor.nome` | relacao-de-empenho-anulado |
| `empenho.entidade.id` | exportar-saldos-para-prefeitura, lrf-restos-a-pagar-rj-2022 |
| `empenho.entidade.nome` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `empenho.especificacao` | exportar-saldos-para-prefeitura |
| `empenho.exercicio.ano` | despesas-em-aberto-por-data-de-vencimento, ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, liquidacoes-em-aberto-por-data-de-vencimento (+2) |
| `empenho.id` | exportar-saldos-para-prefeitura, extrato-da-despesa, extrato-das-prestacoes-de-contas, nota-da-ordem-de-pagamento (+18) |
| `empenho.identificador` | relacao-de-empenho-anulado |
| `empenho.natureza.descricao` | relacao-de-empenho-anulado |
| `empenho.natureza.numero` | relacao-de-empenho-anulado |
| `empenho.numero` | despesas-em-aberto-por-data-de-vencimento, exportar-saldos-para-prefeitura, liquidacoes-em-aberto-por-data-de-vencimento, nota-de-liquidacao-pmp (+4) |
| `empenho.numeroCadastro.numero` | despesas-em-aberto-por-data-de-vencimento, exportar-saldos-para-prefeitura, extrato-da-despesa, ficha-orcamentaria-modelo-especifico (+7) |
| `empenho.precatorio.ato.numero` | exportar-saldos-para-prefeitura |
| `empenho.precatorio.credor.nome` | relacao-de-empenho-anulado |
| `empenho.recursoVinculo.recurso.descricao` | lrf-restos-a-pagar-rj, relacao-de-empenho-anulado |
| `empenho.recursoVinculo.recurso.id` | nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `empenho.recursoVinculo.recurso.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022, relacao-de-empenho-anulado |
| `empenho.recursoVinculoDetalhamento.recurso.descricao` | relacao-de-empenho-anulado |
| `empenho.recursoVinculoDetalhamento.recurso.numero` | relacao-de-empenho-anulado |
| `empenho.tipo` | relacao-de-empenho-anulado |
| `empenho.valor` | relacao-de-empenho-anulado |
| `entidade.id` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `entidade.nome` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `especificacao` | exportar-saldos-para-prefeitura |
| `estadoCadastro.estado` | extrato-da-despesa |
| `estadoCadastro.pronto` | nota-de-anulacao-de-arrecadacao |
| `estadoCadastro.prontoOuEmConversao` | nota-de-empenho, nota-de-empenho-com-itens, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `exercicio.ano` | exportar-saldos-para-prefeitura, lrf-restos-a-pagar-rj-2022, relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `id` | dados-cancelamento-de-restos, dados-de-anulacoes-de-empenhos, dados-de-anulacoes-de-pagamentos-de-diarias, dados-de-anulacoes-de-pagamentos-do-cartao-de-credito-corporativo (+23) |
| `lancamentoReceita.id` | dados-de-anulacoes-de-receitas-lancadas |
| `lancamentoReceita.receita.natureza.numero` | dados-de-anulacoes-de-receitas-lancadas |
| `liquidacao.camposAdicionais.padrao.ano_processo_desp` | relatorio-de-resumo-do-processo-rj |
| `liquidacao.camposAdicionais.padrao.processo_desp` | relatorio-de-resumo-do-processo-rj |
| `liquidacao.data` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento, nota-de-anulacao-de-liquidacao, nota-de-anulacao-de-liquidacao-pmrf |
| `liquidacao.empenho.credor.nome` | relatorio-de-resumo-do-processo-rj |
| `liquidacao.empenho.exercicio.ano` | dados-anulacao-de-liquidacao-de-empenhos-anteriores, dados-de-anulacoes-de-liquidacoes, despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento (+3) |
| `liquidacao.empenho.id` | extrato-da-despesa, nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente, relacao-de-cancelamento-de-resto-a-pagar (+1) |
| `liquidacao.empenho.numero` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `liquidacao.empenho.numeroCadastro.numero` | extrato-da-despesa, nota-de-anulacao-de-empenho-rj, nota-de-anulacao-de-empenho-sus, nota-de-liquidacao-pmp (+6) |
| `liquidacao.entidade.id` | relacao-dos-documentos-fiscais-acp |
| `liquidacao.especificacao` | nota-de-anulacao-de-liquidacao, nota-de-anulacao-de-liquidacao-pmrf |
| `liquidacao.exercicio.ano` | dados-anulacao-de-liquidacao-de-empenhos-anteriores, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj, relatorio-de-resumo-do-processo-rj |
| `liquidacao.id` | dados-anulacao-de-liquidacao-de-empenhos-anteriores, dados-de-anulacoes-de-liquidacoes, despesas-em-aberto-por-data-de-vencimento, execucao-da-despesa-de-emendas-parlamentares (+23) |
| `liquidacao.numeroCadastro.numero` | exportar-saldos-para-prefeitura, nota-de-anulacao-de-liquidacao, nota-de-anulacao-de-liquidacao-pmrf, nota-de-liquidacao-pmr-descontinuado (+2) |
| `liquidacao.valor` | nota-de-anulacao-de-liquidacao, nota-de-anulacao-de-liquidacao-pmrf, nota-de-empenho-folha-de-pagamento, relacao-de-comprovantes-do-efd-reinf-relatorio (+1) |
| `numero` | exportar-saldos-para-prefeitura |
| `numeroCadastro.numero` | dados-cancelamento-de-restos, dados-de-anulacoes-de-empenhos, dados-de-anulacoes-de-pagamentos-de-diarias, dados-de-anulacoes-de-pagamentos-do-cartao-de-credito-corporativo (+22) |
| `origemIntegracao` | extrato-da-receita, relacao-de-arrecadacao |
| `paga` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `pagamento.baixa.valor` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.data` | prestacao-de-contas-de-adiantamentos-rj, relacao-de-anulacao-da-ordem-de-pagamento, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj (+1) |
| `pagamento.empenho.credor.id` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.credor.nome` | dados-ordem-cronologica-de-empenhos, relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.despesa.numero` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.despesa.organograma.descricao` | dados-ordem-cronologica-de-empenhos, relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.despesa.organograma.id` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.despesa.organograma.numero` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.despesa.organograma.organogramaPai.descricao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.diaria.credor.id` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.diaria.credor.nome` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.divida.credor.id` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.divida.credor.nome` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.especificacao` | dados-ordem-cronologica-de-empenhos, relacao-de-pagamento-efetuado |
| `pagamento.empenho.exercicio.ano` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.id` | extrato-da-despesa, extrato-da-receita |
| `pagamento.empenho.identificador` | dados-de-anulacoes-de-pagamentos-de-diarias, dados-de-anulacoes-de-pagamentos-do-cartao-de-credito-corporativo, relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.natureza.numero` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.numeroCadastro.numero` | dados-ordem-cronologica-de-empenhos, extrato-da-despesa, extrato-da-receita |
| `pagamento.empenho.precatorio.credor.id` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.precatorio.credor.nome` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.processoAdministrativo.anoContratacao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.modalidade` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.numeroContratacao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.numeroContratacaoConversao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.numeroProcesso` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.recursoVinculo.recurso.descricao` | dados-ordem-cronologica-de-empenhos, relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.recursoVinculo.recurso.id` | dados-ordem-cronologica-de-empenhos, relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.recursoVinculo.recurso.numero` | dados-ordem-cronologica-de-empenhos, relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.recursoVinculoDetalhamento.recurso.descricao` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.recursoVinculoDetalhamento.recurso.id` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.empenho.recursoVinculoDetalhamento.recurso.numero` | relacao-de-anulacao-da-ordem-de-pagamento |
| `pagamento.exercicio.ano` | dados-ordem-cronologica-de-empenhos |
| `pagamento.id` | dados-ordem-cronologica-de-empenhos, demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio, execucao-da-despesa-de-emendas-parlamentares (+11) |
| `pagamento.numeroCadastro.numero` | dados-ordem-cronologica-de-empenhos, exportar-saldos-para-prefeitura, relacao-de-anulacao-da-ordem-de-pagamento, relacao-de-pagamento-efetuado |
| `pagamento.valorTotalPagamento` | nota-de-empenho-folha-de-pagamento, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-pagamento-efetuado |
| `pagamentoLiquidacao.liquidacao.camposAdicionais.padrao.mesFolha` | pca-municipal-modelo-38 |
| `pagamentoLiquidacao.liquidacao.empenho.especificacao` | relatorio-de-resumo-do-processo-rj |
| `pagamentoLiquidacao.liquidacao.empenho.exercicio.ano` | relatorio-de-resumo-do-processo-rj |
| `pagamentoLiquidacao.liquidacao.empenho.numero` | pca-municipal-modelo-38 |
| `pagamentoLiquidacao.liquidacao.empenho.numeroCadastro.numero` | relatorio-de-resumo-do-processo-rj |
| `pagamentoLiquidacao.liquidacao.exercicio.ano` | relatorio-de-resumo-do-processo-rj |
| `pagamentoLiquidacao.liquidacao.id` | pca-municipal-modelo-38 |
| `pagamentoLiquidacao.liquidacao.numeroCadastro.numero` | pca-municipal-modelo-38, relatorio-de-resumo-do-processo-rj |
| `pagamentoLiquidacao.pagamento.baixa.numeroDocumento` | relatorio-de-resumo-do-processo-rj |
| `pagamentoLiquidacao.pagamento.exercicio.ano` | relatorio-de-resumo-do-processo-rj |
| `pagamentoLiquidacao.pagamento.numeroCadastro.numero` | pca-municipal-modelo-38 |
| `proprietario` | nota-de-anulacao-de-pagamento |
| `recursoVinculo.recurso.numero` | exportar-saldos-para-prefeitura |
| `restoPagar` | dados-de-anulacoes-de-pagamentos-de-diarias, dados-de-anulacoes-de-pagamentos-do-cartao-de-credito-corporativo, nota-de-anulacao-de-pagamento, relacao-de-cancelamento-de-resto-a-pagar (+1) |
| `retencaoVinculo.id` | dados-de-anulacao-de-restos-a-pagar, dados-de-anulacoes-de-pagamentos |
| `retencaoVinculo.valor` | dados-de-anulacao-de-restos-a-pagar, dados-de-anulacoes-de-pagamentos, relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `retencaoVinculo.vinculoOrigem.id` | dados-de-anulacao-de-restos-a-pagar, dados-de-anulacoes-de-pagamentos |
| `situacao` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `tipo` | exportar-saldos-para-prefeitura |
| `tipoRegistro` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `valor` | exportar-saldos-para-prefeitura, relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `valorAnulacaoBaixa` | demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio, extrato-das-prestacoes-de-contas, nota-da-ordem-de-pagamento (+9) |
| `valorInscritoRestosPagarNaoProcessados` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `valorInscritoRestosPagarProcessados` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `valorTotalPagamento` | exportar-saldos-para-prefeitura |
| `valorTotalRetencao` | nota-de-anulacao-de-pagamento, relacao-de-pagamentos-efetuados-rj |

## Dados.contabilidade.v1.arrecadacoesExtraorcamentarias

Usado em 4 exemplo(s): extrato-de-recursos, extrato-extraorcamentario, nota-de-arrecadacao, relacao-de-arrecadacao

| Campo | Visto em |
|---|---|
| `entidade.id` | nota-de-arrecadacao, relacao-de-arrecadacao |
| `especificacao` | extrato-de-recursos, extrato-extraorcamentario |
| `exercicio.ano` | nota-de-arrecadacao, relacao-de-arrecadacao |
| `id` | extrato-de-recursos, nota-de-arrecadacao |

## Dados.contabilidade.v1.arrecadacoesOrcamentarias

Usado em 7 exemplo(s): execucao-da-receita-de-emendas-parlamentares, extrato-da-receita, extrato-de-recursos, extrato-extraorcamentario, nota-de-arrecadacao, prestacao-de-contas-de-adiantamentos-rj, relacao-de-arrecadacao

| Campo | Visto em |
|---|---|
| `camposAdicionais.padrao.ano_empenho` | prestacao-de-contas-de-adiantamentos-rj |
| `camposAdicionais.padrao.numero_empenho` | prestacao-de-contas-de-adiantamentos-rj |
| `contaBancariaEntidade.id` | extrato-da-receita |
| `entidade.id` | nota-de-arrecadacao, relacao-de-arrecadacao |
| `especificacao` | execucao-da-receita-de-emendas-parlamentares, extrato-da-receita, extrato-de-recursos, extrato-extraorcamentario |
| `estadoCadastro.pronto` | nota-de-arrecadacao |
| `exercicio.ano` | nota-de-arrecadacao, relacao-de-arrecadacao |
| `id` | execucao-da-receita-de-emendas-parlamentares, extrato-da-receita, extrato-de-recursos, nota-de-arrecadacao (+1) |
| `numeroDocumento` | execucao-da-receita-de-emendas-parlamentares |
| `origemIntegracao` | execucao-da-receita-de-emendas-parlamentares |
| `valor` | execucao-da-receita-de-emendas-parlamentares |

## Dados.contabilidade.v1.assinatura

Usado em 60 exemplo(s): anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-12-balanco-orcamentario, anexo-13-balanco-financeiro-2018, anexo-14-balanco-patrimonial-relatorio, anexo-i-d-balanco-orcamentario-despesas-orcamentarias-relatorio, anexo-i-d-balanco-orcamentario-despesas-orcamentarias-relatorio-3, anexo-i-d-balanco-orcamentario-despesas-orcamentarias-relatorio-4, anexo-i-f-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-relatorio-2 ...

| Campo | Visto em |
|---|---|
| `assinante.complemento` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-12-balanco-orcamentario, anexo-13-balanco-financeiro-2018, anexo-14-balanco-patrimonial-relatorio (+51) |
| `assinante.cpfFormatado` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-12-balanco-orcamentario, anexo-13-balanco-financeiro-2018, anexo-14-balanco-patrimonial-relatorio (+41) |
| `assinante.funcao` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-12-balanco-orcamentario, anexo-13-balanco-financeiro-2018, anexo-14-balanco-patrimonial-relatorio (+51) |
| `assinante.id` | componente-utilitarios-contabil-cloud, decreto-de-alteracoes-orcamentarias-nao-orquestrar, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-empenho-rj (+19) |
| `assinante.nome` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-12-balanco-orcamentario, anexo-13-balanco-financeiro-2018, anexo-14-balanco-patrimonial-relatorio (+51) |
| `dataFinal` | componente-utilitarios-contabil-cloud, nota-de-anulacao-de-empenho-rj, nota-de-liquidacao-pmp, versao-em-lote-nota-de-liquidacao-pmp |
| `dataInicial` | componente-utilitarios-contabil-cloud, nota-de-anulacao-de-empenho-rj, nota-de-liquidacao-pmp, versao-em-lote-nota-de-liquidacao-pmp |
| `grupoConfiguracaoAssinatura.descricao` | componente-utilitarios-contabil-cloud, decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta (+24) |
| `grupoConfiguracaoAssinatura.id` | componente-utilitarios-contabil-cloud, decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta (+24) |
| `ordem` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-12-balanco-orcamentario, anexo-13-balanco-financeiro-2018, anexo-14-balanco-patrimonial-relatorio (+25) |
| `organograma.descricao` | componente-utilitarios-contabil-cloud |
| `organograma.id` | componente-utilitarios-contabil-cloud |
| `organograma.numero` | componente-utilitarios-contabil-cloud |
| `organograma.organogramaPai.descricao` | componente-utilitarios-contabil-cloud |
| `organograma.organogramaPai.id` | componente-utilitarios-contabil-cloud |
| `organograma.organogramaPai.numero` | componente-utilitarios-contabil-cloud |

## Dados.contabilidade.v1.balanceteAnualEmpenhos

Usado em 5 exemplo(s): nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais

| Campo | Visto em |
|---|---|
| `empenho.data` | nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `empenho.despesa.id` | nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `empenho.id` | nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores, relacao-de-resto-a-pagar (+1) |
| `empenho.recursoVinculo.recurso.id` | nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `valorEmpenhado` | nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |

## Dados.contabilidade.v1.balanceteDiarioEmpenhos

Usado em 4 exemplo(s): balancete-dos-recursos, relacao-de-despesas-a-pagar-por-ordem-cronologica, relacao-de-empenho, relatorio-de-dividas-fundadas-e-precatorios

| Campo | Visto em |
|---|---|
| `dataMovimentacao` | balancete-dos-recursos, relacao-de-despesas-a-pagar-por-ordem-cronologica |
| `empenho.despesaLancada` | relatorio-de-dividas-fundadas-e-precatorios |
| `empenho.id` | relacao-de-despesas-a-pagar-por-ordem-cronologica, relacao-de-empenho |
| `empenho.tipoAmortizacao` | relatorio-de-dividas-fundadas-e-precatorios |
| `id` | relacao-de-despesas-a-pagar-por-ordem-cronologica |
| `valorEmpenhado` | balancete-dos-recursos |
| `valorLiquidado` | balancete-dos-recursos, relatorio-de-dividas-fundadas-e-precatorios |
| `valorPago` | balancete-dos-recursos |

## Dados.contabilidade.v1.balanceteDinamico

Usado em 53 exemplo(s): 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2022-parte-1-sc, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-ba, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-mg, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sc, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2024-parte-1-mg ...

| Campo | Visto em |
|---|---|
| `conta.descricao` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2022-parte-1-sc (+36) |
| `conta.id` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2022-parte-1-sc (+40) |
| `conta.mascara` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2022-parte-1-sc (+46) |
| `conta.mascaraFormatada` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2022-parte-1-sc (+30) |
| `conta.mascaraReduzida` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2022-parte-1-sc (+28) |
| `conta.mascaraReduzidaFormatada` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2022-parte-1-sc (+36) |
| `conta.nivel` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2022-parte-1-sc (+30) |
| `conta.tipo` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2022-parte-1-sc (+34) |
| `contasCorrentes.contaCorrente.componentes.posicao` | 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc |
| `contasCorrentes.contaCorrente.componentes.propriedade` | 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc |
| `contasCorrentes.contaCorrente.componentes.valor` | 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc |
| `contasCorrentes.contaCorrente.descricao` | 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `contasCorrentes.contaCorrente.lote` | 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `contasCorrentes.saldoAtual` | 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `contasSuperiores` | anexo-19-demonstracao-das-mutacoes-do-patrimonio-liquido-dmpl, gerar-arquivo-siconfi-msc-2022 |
| `contasSuperiores.descricao` | anexo-14-balanco-patrimonial, quadro-demonstrativo-do-comportamento-orcamentario-e-financeiro, vdc-g3-saldos-de-contas-correntes-invertidos |
| `contasSuperiores.id` | anexo-14-balanco-patrimonial, quadro-demonstrativo-do-comportamento-orcamentario-e-financeiro |
| `contasSuperiores.mascara` | anexo-14-balanco-patrimonial, quadro-demonstrativo-do-comportamento-orcamentario-e-financeiro, vdc-g3-saldos-de-contas-correntes-invertidos |
| `contasSuperiores.nivel` | anexo-14-balanco-patrimonial, quadro-demonstrativo-do-comportamento-orcamentario-e-financeiro |
| `contasSuperiores.tipo` | vdc-g3-saldos-de-contas-correntes-invertidos |
| `saldoAnterior` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, anexo-14-balanco-patrimonial, anexo-19-demonstracao-das-mutacoes-do-patrimonio-liquido-dmpl (+16) |
| `saldoAtual` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2022-parte-1-sc (+48) |
| `totalCredito` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, anexo-14-balanco-patrimonial, anexo-19-demonstracao-das-mutacoes-do-patrimonio-liquido-dmpl (+14) |
| `totalDebito` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, anexo-14-balanco-patrimonial, anexo-19-demonstracao-das-mutacoes-do-patrimonio-liquido-dmpl (+14) |

## Dados.contabilidade.v1.balanceteDinamicoContaCorrente

Usado em 164 exemplo(s): 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2022-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2023-sc, 1-inscricao-de-restos-a-pagar-do-exercicio-2024-parte-1-rj, 1-inscricao-de-restos-a-pagar-do-exercicio-2025-parte-1-rj ...

| Campo | Visto em |
|---|---|
| `conta.descricao` | 1-inscricao-de-restos-a-pagar-do-exercicio-2024-parte-1-rj, 1-inscricao-de-restos-a-pagar-do-exercicio-2025-parte-1-rj, 1-inscricao-de-restos-a-pagar-do-exercicio-2026-parte-1-rj, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2020-sc (+121) |
| `conta.id` | 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc (+142) |
| `conta.mascara` | 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc (+158) |
| `conta.mascaraFormatada` | 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc (+142) |
| `conta.mascaraReduzida` | 1-inscricao-de-restos-a-pagar-do-exercicio-2024-parte-1-rj, 1-inscricao-de-restos-a-pagar-do-exercicio-2025-parte-1-rj, 1-inscricao-de-restos-a-pagar-do-exercicio-2026-parte-1-rj, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2020-sc (+124) |
| `conta.mascaraReduzidaFormatada` | 1-inscricao-de-restos-a-pagar-do-exercicio-2024-parte-1-rj, 1-inscricao-de-restos-a-pagar-do-exercicio-2025-parte-1-rj, 1-inscricao-de-restos-a-pagar-do-exercicio-2026-parte-1-rj, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2020-sc (+119) |
| `conta.nivel` | 1-inscricao-de-restos-a-pagar-do-exercicio-2024-parte-1-rj, 1-inscricao-de-restos-a-pagar-do-exercicio-2025-parte-1-rj, 1-inscricao-de-restos-a-pagar-do-exercicio-2026-parte-1-rj, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2020-sc (+119) |
| `conta.tipo` | 1-inscricao-de-restos-a-pagar-do-exercicio-2024-parte-1-rj, 1-inscricao-de-restos-a-pagar-do-exercicio-2025-parte-1-rj, 1-inscricao-de-restos-a-pagar-do-exercicio-2026-parte-1-rj, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2020-sc (+119) |
| `contasCorrentes` | balancete-de-verificacao, gerar-arquivo-siconfi-msc-2022 |
| `contasCorrentes.contaCorrente.componentes.posicao` | 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc (+140) |
| `contasCorrentes.contaCorrente.componentes.propriedade` | 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc (+144) |
| `contasCorrentes.contaCorrente.componentes.valor` | 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc (+150) |
| `contasCorrentes.contaCorrente.descricao` | 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc (+151) |
| `contasCorrentes.contaCorrente.lote` | 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc (+154) |
| `contasCorrentes.saldoAnterior` | quadro-demonstrativo-do-comportamento-orcamentario-e-financeiro, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil (+9) |
| `contasCorrentes.saldoAtual` | 1-2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sp, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc (+150) |
| `contasCorrentes.totalCredito` | quadro-demonstrativo-do-comportamento-orcamentario-e-financeiro, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil (+9) |
| `contasCorrentes.totalDebito` | quadro-demonstrativo-do-comportamento-orcamentario-e-financeiro, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil (+9) |
| `contasSuperiores` | balancete-de-verificacao, gerar-arquivo-siconfi-msc-2022 |
| `saldoAnterior` | 9-encerramento-da-execucao-dos-grupos-de-controle-2022-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2023-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2025-rj, 9-encerramento-da-execucao-dos-grupos-de-controle-2026-rj (+17) |
| `saldoAtual` | 1-inscricao-de-restos-a-pagar-do-exercicio-2024-parte-1-rj, 1-inscricao-de-restos-a-pagar-do-exercicio-2025-parte-1-rj, 1-inscricao-de-restos-a-pagar-do-exercicio-2026-parte-1-rj, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2020-sc (+134) |
| `totalCredito` | 9-encerramento-da-execucao-dos-grupos-de-controle-2022-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2023-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2025-rj, 9-encerramento-da-execucao-dos-grupos-de-controle-2026-rj (+19) |
| `totalDebito` | 9-encerramento-da-execucao-dos-grupos-de-controle-2022-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2023-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2025-rj, 9-encerramento-da-execucao-dos-grupos-de-controle-2026-rj (+19) |

## Dados.contabilidade.v1.balanceteDinamicoContaCorrenteComSaldo

Usado em 45 exemplo(s): 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2021-sc, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2022-parte-1-sc, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-ba, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-mg ...

| Campo | Visto em |
|---|---|
| `conta.descricao` | 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2021-sc, 2-inscricao-de-restos-a-pagar-do-exercicio-2020-parte-1-sc (+19) |
| `conta.id` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg (+40) |
| `conta.mascara` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg (+41) |
| `conta.mascaraFormatada` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg (+38) |
| `conta.mascaraReduzida` | 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2021-sc, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-ba (+20) |
| `conta.mascaraReduzidaFormatada` | 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2021-sc, 2-inscricao-de-restos-a-pagar-do-exercicio-2020-parte-1-sc (+17) |
| `conta.nivel` | 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2021-sc, 2-inscricao-de-restos-a-pagar-do-exercicio-2020-parte-1-sc (+17) |
| `conta.tipo` | 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2021-sc, 2-inscricao-de-restos-a-pagar-do-exercicio-2020-parte-1-sc (+18) |
| `contasCorrentes.contaCorrente.componentes.posicao` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg (+39) |
| `contasCorrentes.contaCorrente.componentes.propriedade` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg (+41) |
| `contasCorrentes.contaCorrente.componentes.valor` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg (+40) |
| `contasCorrentes.contaCorrente.descricao` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg (+41) |
| `contasCorrentes.contaCorrente.lote` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg (+41) |
| `contasCorrentes.saldoAnterior` | vdc-g11-saldos-de-destinacoes-de-recursos-dfrs-sem-cadastros-correspondentes, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-sc1-con200-superavit-controle-versus-superavit-financeiro |
| `contasCorrentes.saldoAtual` | 1-1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sp, 1-3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sp, 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg (+41) |
| `contasCorrentes.totalCredito` | vdc-g11-saldos-de-destinacoes-de-recursos-dfrs-sem-cadastros-correspondentes, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-sc1-con200-superavit-controle-versus-superavit-financeiro |
| `contasCorrentes.totalDebito` | vdc-g11-saldos-de-destinacoes-de-recursos-dfrs-sem-cadastros-correspondentes, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-sc1-con200-superavit-controle-versus-superavit-financeiro |
| `saldoAnterior` | vdc-g11-saldos-de-destinacoes-de-recursos-dfrs-sem-cadastros-correspondentes, vdc-sc1-con200-superavit-controle-versus-superavit-financeiro |
| `saldoAtual` | 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg, 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2021-sc, 2-inscricao-de-restos-a-pagar-do-exercicio-2020-parte-1-sc (+20) |
| `totalCredito` | vdc-g11-saldos-de-destinacoes-de-recursos-dfrs-sem-cadastros-correspondentes, vdc-sc1-con200-superavit-controle-versus-superavit-financeiro |
| `totalDebito` | vdc-g11-saldos-de-destinacoes-de-recursos-dfrs-sem-cadastros-correspondentes, vdc-sc1-con200-superavit-controle-versus-superavit-financeiro |

## Dados.contabilidade.v1.balanceteDinamicoContaCorrenteResumido

Usado em 2 exemplo(s): balancete-de-verificacao, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes

| Campo | Visto em |
|---|---|
| `conta.descricao` | balancete-de-verificacao, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `conta.id` | balancete-de-verificacao, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `conta.mascara` | balancete-de-verificacao |
| `conta.mascaraFormatada` | balancete-de-verificacao, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `conta.mascaraReduzida` | balancete-de-verificacao, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `conta.mascaraReduzidaFormatada` | balancete-de-verificacao |
| `conta.nivel` | balancete-de-verificacao |
| `conta.tipo` | balancete-de-verificacao |
| `contasCorrentes.contaCorrente.descricao` | balancete-de-verificacao, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `contasCorrentes.contaCorrente.lote` | balancete-de-verificacao, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `contasCorrentes.saldoAnterior` | balancete-de-verificacao |
| `contasCorrentes.saldoAtual` | balancete-de-verificacao, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `contasCorrentes.totalCredito` | balancete-de-verificacao |
| `contasCorrentes.totalDebito` | balancete-de-verificacao |
| `saldoAnterior` | balancete-de-verificacao |
| `saldoAtual` | balancete-de-verificacao, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `totalCredito` | balancete-de-verificacao |
| `totalDebito` | balancete-de-verificacao |

## Dados.contabilidade.v1.balanceteMensalContaCorrente

Usado em 15 exemplo(s): 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc, anexo-14-balanco-patrimonial, conta-correntes-saldos-iniciais-siconfi, conta-correntes-saldos-iniciais-siconfi-2019-sc, conta-correntes-saldos-iniciais-siconfi-2020-sc, conta-correntes-saldos-iniciais-siconfi-2021-sc, conta-correntes-saldos-iniciais-siconfi-2022-rj ...

| Campo | Visto em |
|---|---|
| `conta.descricao` | 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc, anexo-14-balanco-patrimonial, conta-correntes-saldos-iniciais-siconfi (+11) |
| `conta.id` | 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc, conta-correntes-saldos-iniciais-siconfi, conta-correntes-saldos-iniciais-siconfi-2019-sc (+7) |
| `conta.mascara` | 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc, anexo-14-balanco-patrimonial, conta-correntes-saldos-iniciais-siconfi (+11) |
| `conta.mascaraFormatada` | 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc, anexo-14-balanco-patrimonial, conta-correntes-saldos-iniciais-siconfi (+11) |
| `conta.mascaraReduzida` | 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc, conta-correntes-saldos-iniciais-siconfi, conta-correntes-saldos-iniciais-siconfi-2019-sc (+6) |
| `conta.mascaraReduzidaFormatada` | 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc, anexo-14-balanco-patrimonial, conta-correntes-saldos-iniciais-siconfi (+8) |
| `conta.nivel` | 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc, anexo-14-balanco-patrimonial, conta-correntes-saldos-iniciais-siconfi (+8) |
| `conta.tipo` | 2-auxiliar-inscricao-de-restos-a-pagar-do-exercicio-ni-orcamentaria-2019-parte-1-sc, 6-auxiliar-encerramento-da-despesa-orcamentaria-ni-orcamentaria-2019-sc, anexo-14-balanco-patrimonial, conta-correntes-saldos-iniciais-siconfi (+8) |
| `identificacao` | anexo-14-balanco-patrimonial, integridade-da-escrituracao-das-disponibilidades-de-fontes-de-recursos-dfrs |
| `mes` | anexo-14-balanco-patrimonial, integridade-da-escrituracao-das-disponibilidades-de-fontes-de-recursos-dfrs |
| `valorCredito` | anexo-14-balanco-patrimonial, integridade-da-escrituracao-das-disponibilidades-de-fontes-de-recursos-dfrs |
| `valorDebito` | anexo-14-balanco-patrimonial, integridade-da-escrituracao-das-disponibilidades-de-fontes-de-recursos-dfrs |

## Dados.contabilidade.v1.balanceteMensalDisponibilidade

Usado em 8 exemplo(s): anexo-05-receitas-realizadas-artigo-2o-inciso-xii, anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio, balanco-da-execucao-orcamentaria-e-financeira

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.conta.digito` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018 |
| `contaBancariaEntidade.conta.id` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj |
| `contaBancariaEntidade.conta.numero` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018 |
| `contaBancariaEntidade.id` | anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `dinheiro` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj (+2) |
| `entidade.id` | anexo-05-receitas-realizadas-artigo-2o-inciso-xii, anexo-13-balanco-financeiro-relatorio, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `entidade.nome` | anexo-05-receitas-realizadas-artigo-2o-inciso-xii |
| `mes` | anexo-05-receitas-realizadas-artigo-2o-inciso-xii, anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio (+3) |
| `receita.id` | anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `receitaExtraExercicio.receitaExtra.descricao` | balanco-da-execucao-orcamentaria-e-financeira |
| `receitaExtraExercicio.receitaExtra.id` | balanco-da-execucao-orcamentaria-e-financeira |
| `receitaExtraExercicio.receitaExtra.tipo` | anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio, balanco-da-execucao-orcamentaria-e-financeira |
| `retencaoExercicio.id` | anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `tipoConta` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa |
| `valorAjusteBancario` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj (+3) |
| `valorAplicacaoBancaria` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `valorArrecadacaoExtraorcamentaria` | anexo-05-receitas-realizadas-artigo-2o-inciso-xii, anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio (+4) |
| `valorArrecadacaoOrcamentaria` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `valorBaixado` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `valorDepositoBancario` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `valorDespesaExtra` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-18-demonstracao-dos-fluxos-de-caixa (+2) |
| `valorDevolucaoReceita` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `valorResgateAplicacaoBancaria` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `valorRetido` | anexo-05-receitas-realizadas-artigo-2o-inciso-xii, anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa (+1) |
| `valorSaqueBancario` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `valorTransferenciaBancaria` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |

## Dados.contabilidade.v1.balanceteMensalEmpenhos

Usado em 10 exemplo(s): anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-09-demonstrativo-da-despesa-por-orgaos-e-funcoes, anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, anexo-17-demonstrativo-da-divida-flutuante, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio, balanco-da-execucao-orcamentaria-e-financeira ...

| Campo | Visto em |
|---|---|
| `despesa.funcao.descricao` | anexo-09-demonstrativo-da-despesa-por-orgaos-e-funcoes |
| `despesa.funcao.numero` | anexo-09-demonstrativo-da-despesa-por-orgaos-e-funcoes |
| `despesa.id` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `despesa.natureza.numero` | indice-de-aplicacao-em-educacao-mde |
| `despesa.organograma.descricao` | anexo-09-demonstrativo-da-despesa-por-orgaos-e-funcoes |
| `despesa.organograma.nivel` | anexo-09-demonstrativo-da-despesa-por-orgaos-e-funcoes |
| `despesa.organograma.numero` | anexo-09-demonstrativo-da-despesa-por-orgaos-e-funcoes |
| `despesa.organograma.organogramaPai.descricao` | anexo-09-demonstrativo-da-despesa-por-orgaos-e-funcoes |
| `despesa.organograma.organogramaPai.nivel` | anexo-09-demonstrativo-da-despesa-por-orgaos-e-funcoes |
| `despesa.organograma.organogramaPai.numero` | anexo-09-demonstrativo-da-despesa-por-orgaos-e-funcoes |
| `despesa.subfuncao.numero` | indice-de-aplicacao-em-educacao-mde |
| `empenho.contratoRateio.id` | componente-rgf-anexo1-2026 |
| `empenho.despesa.subfuncao` | anexo-13-balanco-financeiro |
| `empenho.divida.credor.nome` | anexo-17-demonstrativo-da-divida-flutuante, balanco-da-execucao-orcamentaria-e-financeira |
| `empenho.divida.numero` | anexo-17-demonstrativo-da-divida-flutuante, balanco-da-execucao-orcamentaria-e-financeira |
| `empenho.exercicio.ano` | anexo-17-demonstrativo-da-divida-flutuante, balanco-da-execucao-orcamentaria-e-financeira |
| `empenho.identificador` | anexo-17-demonstrativo-da-divida-flutuante, balanco-da-execucao-orcamentaria-e-financeira |
| `empenho.natureza.descricao` | componente-rgf-anexo1-2026 |
| `empenho.natureza.id` | anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `empenho.natureza.numero` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, componente-rgf-anexo1-2026 (+1) |
| `empenho.precatorio.credor.nome` | anexo-17-demonstrativo-da-divida-flutuante, balanco-da-execucao-orcamentaria-e-financeira |
| `empenho.precatorio.numero` | anexo-17-demonstrativo-da-divida-flutuante, balanco-da-execucao-orcamentaria-e-financeira |
| `empenho.recursoVinculo.recurso.id` | indice-de-aplicacao-em-educacao-mde |
| `empenho.recursoVinculoDetalhamento.recurso.id` | indice-de-aplicacao-em-educacao-mde |
| `entidade.id` | anexo-13-balanco-financeiro, componente-rgf-anexo1-2026 |
| `entidade.nome` | componente-rgf-anexo1-2026 |
| `exercicio.ano` | anexo-13-balanco-financeiro, componente-rgf-anexo1-2026 |
| `id` | anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `mes` | anexo-09-demonstrativo-da-despesa-por-orgaos-e-funcoes, anexo-13-balanco-financeiro, componente-rgf-anexo1-2026, indice-de-aplicacao-em-educacao-mde |
| `recursoValidoExercicio.descricao` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj |
| `recursoValidoExercicio.id` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, indice-de-aplicacao-em-educacao-mde |
| `recursoValidoExercicio.marcadores` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, componente-rgf-anexo1-2026 |
| `recursoValidoExercicio.numero` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, componente-rgf-anexo1-2026 |
| `recursoValidoExercicio.tipo` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj |
| `valorEmpenhado` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-09-demonstrativo-da-despesa-por-orgaos-e-funcoes, anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-relatorio (+5) |
| `valorLiquidado` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-09-demonstrativo-da-despesa-por-orgaos-e-funcoes, anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-relatorio (+5) |
| `valorPago` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-09-demonstrativo-da-despesa-por-orgaos-e-funcoes, anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-relatorio (+6) |

## Dados.contabilidade.v1.balanceteMensalRecurso

Usado em 7 exemplo(s): balancete-da-despesa, balancete-da-receita, balancete-extraorcamentario, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, quadro-comparativo-de-ingressos-e-dispendios, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.conta.digito` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `contaBancariaEntidade.conta.numero` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `contaBancariaEntidade.id` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `dinheiro` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `enquadramento` | quadro-comparativo-de-ingressos-e-dispendios, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `entidade.id` | balancete-extraorcamentario, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `entidade.nome` | balancete-extraorcamentario, quadro-comparativo-de-ingressos-e-dispendios, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `exercicio.ano` | balancete-extraorcamentario, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `mes` | balancete-da-despesa, balancete-da-receita, balancete-extraorcamentario, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs (+2) |
| `receitaExtraExercicio.id` | balancete-extraorcamentario, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `receitaExtraExercicio.receitaExtra.descricao` | balancete-da-despesa, balancete-da-receita, balancete-extraorcamentario, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `receitaExtraExercicio.receitaExtra.id` | balancete-da-despesa, balancete-da-receita |
| `receitaExtraExercicio.receitaExtra.tipo` | balancete-da-despesa, balancete-da-receita, balancete-extraorcamentario, quadro-comparativo-de-ingressos-e-dispendios (+1) |
| `recurso.descricao` | balancete-extraorcamentario, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, quadro-comparativo-de-ingressos-e-dispendios |
| `recurso.id` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `recurso.numero` | balancete-extraorcamentario, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, quadro-comparativo-de-ingressos-e-dispendios, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `recurso.superavitFinanceiro` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `recurso.tipo` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `retencaoExercicio.id` | balancete-extraorcamentario, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `retencaoExercicio.retencao.descricao` | balancete-da-despesa, balancete-da-receita, balancete-extraorcamentario, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `retencaoExercicio.retencao.id` | balancete-da-despesa, balancete-da-receita |
| `retencaoExercicio.retencao.pagamentoAntecipado` | balancete-da-despesa, balancete-da-receita |
| `retencaoExercicio.retencao.tipo` | balancete-da-despesa, balancete-da-receita |
| `valorAjusteBancario` | balancete-extraorcamentario, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `valorAjusteExtra` | balancete-da-despesa, balancete-da-receita |
| `valorAjusteRecurso` | balancete-extraorcamentario, quadro-comparativo-de-ingressos-e-dispendios, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `valorAplicacaoBancaria` | balancete-extraorcamentario, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `valorArrecadacaoExtraorcamentaria` | balancete-da-receita, balancete-extraorcamentario, quadro-comparativo-de-ingressos-e-dispendios, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos (+1) |
| `valorArrecadacaoOrcamentaria` | balancete-extraorcamentario, quadro-comparativo-de-ingressos-e-dispendios, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `valorBaixadoDespesaExtra` | balancete-extraorcamentario, quadro-comparativo-de-ingressos-e-dispendios, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `valorBaixadoEmpenho` | balancete-extraorcamentario, quadro-comparativo-de-ingressos-e-dispendios, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `valorDepositoBancario` | balancete-extraorcamentario, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `valorDespesaExtra` | balancete-extraorcamentario, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `valorDevolucaoReceita` | balancete-extraorcamentario, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `valorEmpenhadoLiquidar` | balancete-extraorcamentario, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `valorLiquidadoPagar` | balancete-extraorcamentario, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `valorResgateAplicacaoBancaria` | balancete-extraorcamentario, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `valorRetidoDespesaExtra` | balancete-da-receita, balancete-extraorcamentario, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `valorRetidoEmpenho` | balancete-da-receita, balancete-extraorcamentario, quadro-comparativo-de-ingressos-e-dispendios, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos (+1) |
| `valorSaqueBancario` | balancete-extraorcamentario, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `valorTransferenciaBancaria` | balancete-extraorcamentario, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |

## Dados.contabilidade.v1.balanceteOrcamentarioDespesaAnual

Usado em 4 exemplo(s): nota-de-anulacao-de-empenho, nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores

| Campo | Visto em |
|---|---|
| `despesa.id` | nota-de-anulacao-de-empenho, nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `recurso.id` | nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `valorAlteracao` | nota-de-anulacao-de-empenho, nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `valorPrevisto` | nota-de-anulacao-de-empenho, nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |

## Dados.contabilidade.v1.balanceteRestosDiario

Usado em 7 exemplo(s): balancete-dos-recursos, balanco-da-execucao-orcamentaria-e-financeira, relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil

| Campo | Visto em |
|---|---|
| `data` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais (+1) |
| `despesa.acao.descricao` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `despesa.acao.numero` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `despesa.funcao.descricao` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `despesa.funcao.numero` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `despesa.natureza.descricao` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `despesa.natureza.numero` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `despesa.numero` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `despesa.organograma.descricao` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `despesa.organograma.numero` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `despesa.organograma.organogramaPai.descricao` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `despesa.organograma.organogramaPai.numero` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `despesa.programa.descricao` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `despesa.programa.numero` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `despesa.subfuncao.descricao` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `despesa.subfuncao.numero` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.contaBancariaCredor.conta.digito` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.contaBancariaCredor.conta.numero` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.contaBancariaCredor.credor.nome` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.contrato.anoContratacao` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.contrato.numeroContratacao` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.contrato.numeroSolicitacaoFornecimento` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.credor.id` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.credor.nome` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.credor.tipo` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.data` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.despesa.acao.descricao` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.despesa.acao.numero` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.despesa.funcao.descricao` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.despesa.funcao.numero` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.despesa.natureza.descricao` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.despesa.natureza.numero` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.despesa.numero` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.despesa.organograma.descricao` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.despesa.organograma.numero` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.despesa.organograma.organogramaPai.descricao` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.despesa.organograma.organogramaPai.numero` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.despesa.programa.descricao` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.despesa.programa.numero` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.despesa.subfuncao.descricao` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.despesa.subfuncao.numero` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.diaria.credor.id` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.diaria.credor.nome` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.divida.credor.id` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.divida.credor.nome` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.divida.id` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.especificacao` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.exercicio.ano` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.id` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais (+1) |
| `empenho.identificador` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.natureza.descricao` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.natureza.numero` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.numeroCadastro.numero` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.precatorio.credor.id` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.precatorio.credor.nome` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.processoAdministrativo.anoProcesso` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.processoAdministrativo.contrato.anoContratacao` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.processoAdministrativo.contrato.numeroContratacao` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `empenho.processoAdministrativo.numeroProcesso` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.recursoVinculo.recurso.descricao` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.recursoVinculo.recurso.numero` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.recursoVinculoDetalhamento.recurso.descricao` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.recursoVinculoDetalhamento.recurso.numero` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.tipo` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `empenho.valor` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `entidade.id` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `entidade.nome` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `exercicio.ano` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `exercicioOrigem` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `recurso.descricao` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `recurso.id` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `recurso.numero` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `recurso.superavitFinanceiro` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `recurso.tipo` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj |
| `valorCanceladoRestosPagarNaoProcessados` | balancete-dos-recursos, relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar (+2) |
| `valorCanceladoRestosPagarNaoProcessadosEmLiquidacao` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais (+1) |
| `valorCanceladoRestosPagarProcessados` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais (+1) |
| `valorInscritoRestosPagarNaoProcessados` | balancete-dos-recursos, relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar (+2) |
| `valorInscritoRestosPagarNaoProcessadosEmLiquidacao` | balancete-dos-recursos, relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar (+2) |
| `valorInscritoRestosPagarProcessados` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais (+1) |
| `valorLiquidadoAnulado` | balancete-dos-recursos, relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar (+2) |
| `valorLiquidadoBruto` | balancete-dos-recursos, relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar (+2) |
| `valorPagoAnuladoRestosPagarNaoProcessados` | balanco-da-execucao-orcamentaria-e-financeira, relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar (+2) |
| `valorPagoAnuladoRestosPagarProcessados` | balanco-da-execucao-orcamentaria-e-financeira, relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar (+2) |
| `valorPagoRestosPagarNaoProcessados` | balanco-da-execucao-orcamentaria-e-financeira, relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar (+2) |
| `valorPagoRestosPagarProcessados` | balanco-da-execucao-orcamentaria-e-financeira, relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar (+2) |
| `valorRetidoAnulado` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `valorRetidoBruto` | relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |

## Dados.contabilidade.v1.balanceteRestosMensal

Usado em 9 exemplo(s): anexo-12-balanco-orcamentario-relatorio, anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, anexo-17-demonstrativo-da-divida-flutuante, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio, balanco-da-execucao-orcamentaria-e-financeira, componente-rgf-anexo1-2026 ...

| Campo | Visto em |
|---|---|
| `empenho.anoFinal` | anexo-12-balanco-orcamentario-relatorio |
| `empenho.contratoRateio.id` | componente-rgf-anexo1-2026 |
| `empenho.divida.credor.nome` | balanco-da-execucao-orcamentaria-e-financeira |
| `empenho.divida.numero` | balanco-da-execucao-orcamentaria-e-financeira |
| `empenho.exercicio.ano` | componente-rgf-anexo1-2026 |
| `empenho.id` | anexo-12-balanco-orcamentario-relatorio |
| `empenho.identificador` | balanco-da-execucao-orcamentaria-e-financeira |
| `empenho.precatorio.credor.nome` | balanco-da-execucao-orcamentaria-e-financeira |
| `empenho.precatorio.numero` | balanco-da-execucao-orcamentaria-e-financeira |
| `entidade.id` | anexo-12-balanco-orcamentario-relatorio, anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj (+3) |
| `entidade.nome` | anexo-12-balanco-orcamentario-relatorio, balanco-da-execucao-orcamentaria-e-financeira, quadro-comparativo-de-ingressos-e-dispendios |
| `exercicio.ano` | anexo-12-balanco-orcamentario-relatorio, anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj (+3) |
| `exercicioOrigem` | anexo-12-balanco-orcamentario-relatorio, balanco-da-execucao-orcamentaria-e-financeira, componente-rgf-anexo1-2026 |
| `mes` | balanco-da-execucao-orcamentaria-e-financeira, componente-rgf-anexo1-2026, quadro-comparativo-de-ingressos-e-dispendios |
| `recurso.descricao` | quadro-comparativo-de-ingressos-e-dispendios |
| `recurso.numero` | quadro-comparativo-de-ingressos-e-dispendios |
| `valorCanceladoRestosPagarNaoProcessados` | balanco-da-execucao-orcamentaria-e-financeira, quadro-comparativo-de-ingressos-e-dispendios |
| `valorCanceladoRestosPagarNaoProcessadosEmLiquidacao` | balanco-da-execucao-orcamentaria-e-financeira, quadro-comparativo-de-ingressos-e-dispendios |
| `valorCanceladoRestosPagarProcessados` | anexo-17-demonstrativo-da-divida-flutuante, balanco-da-execucao-orcamentaria-e-financeira, quadro-comparativo-de-ingressos-e-dispendios |
| `valorEmLiquidadoAnulado` | balanco-da-execucao-orcamentaria-e-financeira |
| `valorEmLiquidadoBruto` | balanco-da-execucao-orcamentaria-e-financeira |
| `valorInscritoRestosPagarNaoProcessados` | balanco-da-execucao-orcamentaria-e-financeira, quadro-comparativo-de-ingressos-e-dispendios |
| `valorInscritoRestosPagarNaoProcessadosEmLiquidacao` | balanco-da-execucao-orcamentaria-e-financeira, quadro-comparativo-de-ingressos-e-dispendios |
| `valorInscritoRestosPagarProcessados` | balanco-da-execucao-orcamentaria-e-financeira, quadro-comparativo-de-ingressos-e-dispendios |
| `valorLiquidadoAnulado` | balanco-da-execucao-orcamentaria-e-financeira |
| `valorLiquidadoBruto` | balanco-da-execucao-orcamentaria-e-financeira |
| `valorPagoAnuladoRestosPagarNaoProcessados` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, anexo-17-demonstrativo-da-divida-flutuante, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio (+2) |
| `valorPagoAnuladoRestosPagarProcessados` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, anexo-17-demonstrativo-da-divida-flutuante, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio (+2) |
| `valorPagoRestosPagarNaoProcessados` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, anexo-17-demonstrativo-da-divida-flutuante, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio (+2) |
| `valorPagoRestosPagarProcessados` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, anexo-17-demonstrativo-da-divida-flutuante, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio (+2) |
| `valorRetidoAnulado` | balanco-da-execucao-orcamentaria-e-financeira |
| `valorRetidoBruto` | balanco-da-execucao-orcamentaria-e-financeira |

## Dados.contabilidade.v1.bloqueioOperacional

Usado em 3 exemplo(s): automatizacao-de-encerramento-de-periodos-externo-demais-entidades, bloqueio-periodos-externo, relatorio-de-bloqueios-de-periodos-externos

| Campo | Visto em |
|---|---|
| `data` | automatizacao-de-encerramento-de-periodos-externo-demais-entidades, bloqueio-periodos-externo, relatorio-de-bloqueios-de-periodos-externos |
| `entidade.cnpj` | automatizacao-de-encerramento-de-periodos-externo-demais-entidades, bloqueio-periodos-externo, relatorio-de-bloqueios-de-periodos-externos |
| `entidade.codigoNatureza` | automatizacao-de-encerramento-de-periodos-externo-demais-entidades, bloqueio-periodos-externo, relatorio-de-bloqueios-de-periodos-externos |
| `entidade.databaseId` | automatizacao-de-encerramento-de-periodos-externo-demais-entidades, relatorio-de-bloqueios-de-periodos-externos |
| `entidade.descricaoNatureza` | automatizacao-de-encerramento-de-periodos-externo-demais-entidades, bloqueio-periodos-externo, relatorio-de-bloqueios-de-periodos-externos |
| `entidade.fusoHorario` | automatizacao-de-encerramento-de-periodos-externo-demais-entidades, bloqueio-periodos-externo, relatorio-de-bloqueios-de-periodos-externos |
| `entidade.id` | automatizacao-de-encerramento-de-periodos-externo-demais-entidades, bloqueio-periodos-externo, relatorio-de-bloqueios-de-periodos-externos |
| `entidade.nome` | automatizacao-de-encerramento-de-periodos-externo-demais-entidades, bloqueio-periodos-externo, relatorio-de-bloqueios-de-periodos-externos |
| `entidade.uf` | automatizacao-de-encerramento-de-periodos-externo-demais-entidades, bloqueio-periodos-externo, relatorio-de-bloqueios-de-periodos-externos |
| `exercicio.ano` | automatizacao-de-encerramento-de-periodos-externo-demais-entidades, bloqueio-periodos-externo, relatorio-de-bloqueios-de-periodos-externos |
| `id` | automatizacao-de-encerramento-de-periodos-externo-demais-entidades, bloqueio-periodos-externo, relatorio-de-bloqueios-de-periodos-externos |
| `motivo` | automatizacao-de-encerramento-de-periodos-externo-demais-entidades, bloqueio-periodos-externo, relatorio-de-bloqueios-de-periodos-externos |

## Dados.contabilidade.v1.bloqueios

Usado em 5 exemplo(s): extrato-da-despesa, nota-de-bloqueio, nota-de-bloqueio-itaguai, relatorio-de-bloqueios-desbloqueios-por-tipo-rj, situacao-da-despesa-rj

| Campo | Visto em |
|---|---|
| `data` | relatorio-de-bloqueios-desbloqueios-por-tipo-rj, situacao-da-despesa-rj |
| `despesa.id` | situacao-da-despesa-rj |
| `despesa.numero` | relatorio-de-bloqueios-desbloqueios-por-tipo-rj, situacao-da-despesa-rj |
| `entidade.id` | nota-de-bloqueio, nota-de-bloqueio-itaguai |
| `estadoCadastro.estado` | extrato-da-despesa |
| `exercicio.ano` | nota-de-bloqueio, nota-de-bloqueio-itaguai |
| `finalidade` | extrato-da-despesa, relatorio-de-bloqueios-desbloqueios-por-tipo-rj, situacao-da-despesa-rj |
| `id` | extrato-da-despesa, nota-de-bloqueio, nota-de-bloqueio-itaguai, relatorio-de-bloqueios-desbloqueios-por-tipo-rj (+1) |
| `processoAdministrativo.numeroProcesso` | situacao-da-despesa-rj |
| `situacao` | relatorio-de-bloqueios-desbloqueios-por-tipo-rj |
| `tipo.tipoBloqueio.descricao` | relatorio-de-bloqueios-desbloqueios-por-tipo-rj |
| `tipo.tipoBloqueio.id` | relatorio-de-bloqueios-desbloqueios-por-tipo-rj |
| `valor` | relatorio-de-bloqueios-desbloqueios-por-tipo-rj, situacao-da-despesa-rj |

## Dados.contabilidade.v1.cancelamentosDividas

Usado em 1 exemplo(s): relatorio-de-dividas-fundadas-e-precatorios

| Campo | Visto em |
|---|---|
| `data` | relatorio-de-dividas-fundadas-e-precatorios |
| `divida.id` | relatorio-de-dividas-fundadas-e-precatorios |
| `motivo` | relatorio-de-dividas-fundadas-e-precatorios |
| `valorEncargos` | relatorio-de-dividas-fundadas-e-precatorios |
| `valorJuros` | relatorio-de-dividas-fundadas-e-precatorios |
| `valorPrincipal` | relatorio-de-dividas-fundadas-e-precatorios |

## Dados.contabilidade.v1.cancelamentosPrecatorios

Usado em 1 exemplo(s): relatorio-de-dividas-fundadas-e-precatorios

| Campo | Visto em |
|---|---|
| `data` | relatorio-de-dividas-fundadas-e-precatorios |
| `motivo` | relatorio-de-dividas-fundadas-e-precatorios |
| `precatorio.id` | relatorio-de-dividas-fundadas-e-precatorios |
| `valor` | relatorio-de-dividas-fundadas-e-precatorios |

## Dados.contabilidade.v1.classificacoesDespesasExtras

Usado em 13 exemplo(s): boletim-da-movimentacao-geral, boletim-diario-da-despesa, nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra, nota-de-despesa-extra-com-origem, nota-de-despesa-extra-modelo-2, nota-de-despesa-extra-pmr, nota-de-despesa-extra-rj ...

| Campo | Visto em |
|---|---|
| `despesaExtra.credor.credorFisica.pessoaFisica.cpf` | relacao-de-pagamentos-consignacao-e-retencao |
| `despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj` | relacao-de-pagamentos-consignacao-e-retencao |
| `despesaExtra.credor.nome` | relacao-de-pagamentos-consignacao-e-retencao |
| `despesaExtra.credor.tipo` | relacao-de-pagamentos-consignacao-e-retencao |
| `despesaExtra.data` | boletim-da-movimentacao-geral |
| `despesaExtra.id` | boletim-da-movimentacao-geral, boletim-diario-da-despesa, nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra (+8) |
| `despesaExtra.numeroCadastro.numero` | boletim-da-movimentacao-geral, relacao-de-pagamentos-consignacao-e-retencao |
| `despesaExtra.paga` | boletim-da-movimentacao-geral, relacao-de-pagamentos-consignacao-e-retencao |
| `entidade.id` | boletim-diario-da-despesa |
| `id` | boletim-da-movimentacao-geral, boletim-diario-da-despesa, nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra (+6) |
| `receitaExtra.descricao` | boletim-diario-da-despesa, nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra, nota-de-despesa-extra-com-origem (+7) |
| `receitaExtra.id` | boletim-diario-da-despesa, relacao-de-despesa-extra-emitida-liquidada-modelo-2, relacao-de-despesas-extra-emitidas-liquidada-ambiente, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `receitaExtra.tipo` | boletim-diario-da-despesa |
| `retencao.descricao` | boletim-diario-da-despesa, nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra, nota-de-despesa-extra-com-origem (+7) |
| `retencao.id` | boletim-diario-da-despesa, relacao-de-despesa-extra-emitida-liquidada-modelo-2, relacao-de-despesas-extra-emitidas-liquidada-ambiente, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `retencao.pagamentoAntecipado` | boletim-diario-da-despesa |
| `retencao.tipo` | boletim-diario-da-despesa |
| `valor` | boletim-da-movimentacao-geral, nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra, nota-de-despesa-extra-com-origem (+4) |

## Dados.contabilidade.v1.complementosEmpenhos

Usado em 14 exemplo(s): dados-de-empenhos, dados-empenhos-anteriores, extrato-da-despesa, extrato-de-recursos, nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-empenho, nota-de-empenho-modelo-2 ...

| Campo | Visto em |
|---|---|
| `data` | dados-de-empenhos, dados-empenhos-anteriores |
| `empenho.exercicio.ano` | vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `empenho.id` | dados-de-empenhos, dados-empenhos-anteriores |
| `empenho.numeroCadastro.numero` | extrato-da-despesa, extrato-de-recursos, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `exercicio.ano` | vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `id` | extrato-da-despesa, extrato-de-recursos, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `motivo` | extrato-da-despesa |
| `numeroCadastro.numero` | extrato-da-despesa, extrato-de-recursos |
| `valor` | dados-de-empenhos, dados-empenhos-anteriores, nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr (+7) |

## Dados.contabilidade.v1.comprovantes

Usado em 14 exemplo(s): dados-comprovantes-cartao-suprimento, excluir-comprovantes-com-valor-diferente-das-nfs-e-originadas-do-monitor-df-e, extrato-das-prestacoes-de-contas, inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades, nota-de-despesa-extra-pmr, nota-de-despesa-extra-rj, nota-de-prestacao-de-contas-de-adiantamento-e-diaria ...

| Campo | Visto em |
|---|---|
| `codigoValidacao` | excluir-comprovantes-com-valor-diferente-das-nfs-e-originadas-do-monitor-df-e, inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `comprovanteVinculo.comprovante.classificacao` | relacao-de-comprovantes-fiscais |
| `comprovanteVinculo.comprovante.credor.credorFisica.pessoaFisica.cpf` | nota-de-prestacao-de-contas-de-adiantamento-e-diaria |
| `comprovanteVinculo.comprovante.credor.credorJuridica.pessoaJuridica.cnpj` | nota-de-prestacao-de-contas-de-adiantamento-e-diaria |
| `comprovanteVinculo.comprovante.credor.credorReinf.produtorRural` | relacao-de-comprovantes-fiscais |
| `comprovanteVinculo.comprovante.credor.nome` | nota-de-prestacao-de-contas-de-adiantamento-e-diaria, relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj |
| `comprovanteVinculo.comprovante.credor.tipo` | nota-de-prestacao-de-contas-de-adiantamento-e-diaria |
| `comprovanteVinculo.comprovante.data` | nota-de-despesa-extra-pmr, nota-de-despesa-extra-rj, relacao-de-comprovantes-fiscais, relacao-de-pagamento-efetuado (+1) |
| `comprovanteVinculo.comprovante.finalidade` | prestacao-de-contas-de-adiantamentos-rj |
| `comprovanteVinculo.comprovante.id` | relacao-de-comprovantes-fiscais |
| `comprovanteVinculo.comprovante.numero` | extrato-das-prestacoes-de-contas, nota-de-despesa-extra-pmr, nota-de-despesa-extra-rj, nota-de-prestacao-de-contas-de-adiantamento-e-diaria (+4) |
| `comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorInss` | relacao-de-comprovantes-fiscais |
| `comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorRat` | relacao-de-comprovantes-fiscais |
| `comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorSenar` | relacao-de-comprovantes-fiscais |
| `comprovanteVinculo.comprovante.tipo.descricao` | nota-de-despesa-extra-pmr, nota-de-despesa-extra-rj, prestacao-de-contas-de-adiantamentos-rj, relacao-de-comprovantes-fiscais (+3) |
| `comprovanteVinculo.comprovante.tipo.id` | relacao-de-comprovantes-fiscais |
| `comprovanteVinculo.comprovante.tipo.tipoPadrao` | nota-de-prestacao-de-contas-de-adiantamento-e-diaria |
| `comprovanteVinculo.comprovante.valor` | nota-de-prestacao-de-contas-de-adiantamento-e-diaria, prestacao-de-contas-de-adiantamentos-rj, relacao-de-comprovantes-fiscais |
| `comprovanteVinculo.comprovante.valorDesconto` | relacao-de-comprovantes-fiscais |
| `comprovanteVinculo.valor` | extrato-das-prestacoes-de-contas, nota-de-despesa-extra-pmr, nota-de-despesa-extra-rj, nota-de-prestacao-de-contas-de-adiantamento-e-diaria (+4) |
| `credor.credorReinf.produtorRural` | relacao-de-comprovantes-fiscais |
| `credor.id` | relacao-de-comprovantes-fiscais |
| `data` | relacao-de-comprovantes-fiscais |
| `despesaExtra.baixa.data` | relacao-de-comprovantes-fiscais |
| `despesaExtra.credor.id` | relacao-de-comprovantes-fiscais |
| `despesaExtra.data` | relacao-de-comprovantes-fiscais |
| `despesaExtra.exercicio.ano` | relacao-de-comprovantes-fiscais |
| `despesaExtra.id` | relacao-de-comprovantes-fiscais, relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj |
| `despesaExtra.numeroCadastro.numero` | relacao-de-comprovantes-fiscais |
| `despesaExtra.valor` | relacao-de-comprovantes-fiscais |
| `id` | excluir-comprovantes-com-valor-diferente-das-nfs-e-originadas-do-monitor-df-e, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-fiscais |
| `numero` | relacao-de-comprovantes-fiscais |
| `prestacaoContas.adiantamentoDiaria.pagamento.id` | extrato-das-prestacoes-de-contas |
| `prestacaoContas.adiantamentoDiaria.pagamento.restoPagar` | dados-comprovantes-cartao-suprimento |
| `prestacaoContas.dataPrestacao` | nota-de-prestacao-de-contas-de-adiantamento-e-diaria, prestacao-de-contas-de-adiantamentos-rj |
| `prestacaoContas.numeroCadastro.numero` | nota-de-prestacao-de-contas-de-adiantamento-e-diaria |
| `prestacaoContas.valor` | nota-de-prestacao-de-contas-de-adiantamento-e-diaria |
| `retencaoPrevidenciariaProdutorRural.valorInss` | relacao-de-comprovantes-fiscais |
| `retencaoPrevidenciariaProdutorRural.valorRat` | relacao-de-comprovantes-fiscais |
| `retencaoPrevidenciariaProdutorRural.valorSenar` | relacao-de-comprovantes-fiscais |
| `tipo.descricao` | relacao-de-comprovantes-fiscais |
| `valor` | excluir-comprovantes-com-valor-diferente-das-nfs-e-originadas-do-monitor-df-e, relacao-de-comprovantes-fiscais |

## Dados.contabilidade.v1.comprovantesLiquidacoes

Usado em 37 exemplo(s): consistencia-de-dados-contabil-x-esocial-efd-reinf, dados-de-documentos-diarias, dados-documentos-fiscais, efd-envio-para, movimentacao-de-empenhos-rj, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj ...

| Campo | Visto em |
|---|---|
| `comprovanteVinculo.comprovante.camposAdicionais.padrao.dataRetorno` | dados-de-documentos-diarias |
| `comprovanteVinculo.comprovante.camposAdicionais.padrao.dataSaida` | dados-de-documentos-diarias |
| `comprovanteVinculo.comprovante.camposAdicionais.padrao.destino` | dados-de-documentos-diarias |
| `comprovanteVinculo.comprovante.camposAdicionais.padrao.numeroAto` | dados-de-documentos-diarias |
| `comprovanteVinculo.comprovante.camposAdicionais.padrao.origem` | dados-de-documentos-diarias |
| `comprovanteVinculo.comprovante.camposAdicionais.padrao.quantidade` | dados-de-documentos-diarias |
| `comprovanteVinculo.comprovante.camposAdicionais.padrao.tipoDiaria` | dados-de-documentos-diarias |
| `comprovanteVinculo.comprovante.camposAdicionais.padrao.valorUnitario` | dados-de-documentos-diarias |
| `comprovanteVinculo.comprovante.classificacao` | efd-envio-para, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais |
| `comprovanteVinculo.comprovante.credor.credorFisica.pessoaFisica.cpf` | dados-documentos-fiscais, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `comprovanteVinculo.comprovante.credor.credorJuridica.pessoaJuridica.cnpj` | dados-documentos-fiscais, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `comprovanteVinculo.comprovante.credor.credorReinf.beneficiarioPagamento` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `comprovanteVinculo.comprovante.credor.credorReinf.prestadorServico` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `comprovanteVinculo.comprovante.credor.credorReinf.produtorRural` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais |
| `comprovanteVinculo.comprovante.credor.id` | relacao-de-comprovantes-do-efd-reinf |
| `comprovanteVinculo.comprovante.credor.nome` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-liquidacao-emitida (+3) |
| `comprovanteVinculo.comprovante.data` | dados-de-documentos-diarias, dados-documentos-fiscais, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado (+16) |
| `comprovanteVinculo.comprovante.entidade.id` | relacao-de-comprovantes-do-efd-reinf |
| `comprovanteVinculo.comprovante.entidade.nome` | relacao-de-comprovantes-do-efd-reinf |
| `comprovanteVinculo.comprovante.finalidade` | dados-de-documentos-diarias |
| `comprovanteVinculo.comprovante.id` | efd-envio-para, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj (+8) |
| `comprovanteVinculo.comprovante.numero` | dados-de-documentos-diarias, efd-envio-para, movimentacao-de-empenhos-rj, nota-de-liquidacao-pmp (+25) |
| `comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorInss` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais |
| `comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorRat` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais |
| `comprovanteVinculo.comprovante.retencaoPrevidenciariaProdutorRural.valorSenar` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais |
| `comprovanteVinculo.comprovante.serie` | efd-envio-para, relacao-da-situacao-da-despesa-e-extrato-do-credor, relacao-de-liquidacoes-emitidas-a-pagar, relacao-de-resto-a-pagar (+2) |
| `comprovanteVinculo.comprovante.tipo.descricao` | dados-de-documentos-diarias, movimentacao-de-empenhos-rj, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado (+11) |
| `comprovanteVinculo.comprovante.tipo.id` | relacao-de-comprovantes-fiscais, relacao-dos-documentos-fiscais-acp |
| `comprovanteVinculo.comprovante.tipo.tipoPadrao` | relacao-da-situacao-da-despesa-e-extrato-do-credor, relacao-de-liquidacoes-por-comprovante-fiscal-de-restos-a-pagar, relacao-de-liquidacoes-por-comprovante-fiscal-do-exercicio, relacao-dos-documentos-fiscais-acp |
| `comprovanteVinculo.comprovante.valor` | dados-de-documentos-diarias, efd-envio-para, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado (+13) |
| `comprovanteVinculo.comprovante.valorDesconto` | nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj, relacao-de-comprovantes-fiscais, relacao-de-resto-a-pagar (+1) |
| `comprovanteVinculo.comprovante.valorInss` | relacao-de-comprovantes-do-efd-reinf |
| `comprovanteVinculo.comprovante.valorLiquido` | relacao-de-pagamento-efetuado, relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `comprovanteVinculo.comprovante.valorRat` | relacao-de-comprovantes-do-efd-reinf |
| `comprovanteVinculo.comprovante.valorSenar` | relacao-de-comprovantes-do-efd-reinf |
| `comprovanteVinculo.entidade.id` | relacao-dos-documentos-fiscais-acp |
| `comprovanteVinculo.id` | relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj, relacao-dos-documentos-fiscais-acp, relatorio-de-conferencia-com-almoxarifado (+3) |
| `comprovanteVinculo.valor` | movimentacao-de-empenhos-rj, pedro-c-checando-liquidacoes-do-sigfis, relacao-de-comprovantes-fiscais, relacao-de-liquidacoes-por-comprovante-fiscal-do-exercicio (+7) |
| `dataMovimentacao` | relacao-de-empenho, relacao-de-empenhos |
| `empenho.data` | relacao-de-empenhos |
| `empenho.despesaLancada` | relacao-de-empenhos |
| `empenho.especificacao` | relacao-de-empenhos |
| `empenho.id` | relacao-de-empenho, relacao-de-empenhos |
| `empenho.identificador` | relacao-de-empenhos |
| `empenho.numeroCadastro.numero` | relacao-de-empenhos |
| `empenho.tipo` | relacao-de-empenhos |
| `empenho.valor` | relacao-de-empenhos |
| `entidade.id` | relacao-de-empenho, relacao-de-empenhos |
| `entidade.nome` | relacao-de-empenho, relacao-de-empenhos |
| `id` | dados-documentos-fiscais, relacao-de-comprovantes-fiscais |
| `liquidacao.camposAdicionais.padrao.ano_processo_desp` | relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.camposAdicionais.padrao.processo_desp` | relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.credorDevedor.credorFisica.credor.nome` | relatorio-de-conferencia-com-almoxarifado, relatorio-de-conferencia-com-almoxarifado-fms-resende, relatorio-de-conferencia-com-farmacia-fms-resende |
| `liquidacao.credorDevedor.nome` | relatorio-de-conferencia-com-almoxarifado, relatorio-de-conferencia-com-almoxarifado-fms-resende, relatorio-de-conferencia-com-farmacia-fms-resende |
| `liquidacao.data` | dados-de-documentos-diarias, pedro-c-checando-liquidacoes-do-sigfis, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj (+7) |
| `liquidacao.empenho.camposAdicionais.padrao.ano_processo_desp` | relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.empenho.camposAdicionais.padrao.processo_desp` | relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.empenho.credor.camposAdicionais.padrao.cargo` | dados-de-documentos-diarias |
| `liquidacao.empenho.credor.camposAdicionais.padrao.matricula` | dados-de-documentos-diarias |
| `liquidacao.empenho.credor.id` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-fiscais |
| `liquidacao.empenho.credor.nome` | dados-de-documentos-diarias, relacao-de-comprovantes-do-efd-reinf, relatorio-de-conferencia-com-almoxarifado, relatorio-de-conferencia-com-almoxarifado-fms-resende (+1) |
| `liquidacao.empenho.credorReinfEmpenho.credor.credorFisica.pessoaFisica.cpf` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.empenho.credorReinfEmpenho.credor.credorJuridica.pessoaJuridica.cnpj` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.empenho.credorReinfEmpenho.credor.id` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.empenho.credorReinfEmpenho.credor.nome` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.empenho.credorReinfEmpenho.id` | relacao-de-comprovantes-do-efd-reinf |
| `liquidacao.empenho.credorReinfEmpenho.indicacaoAquisicao` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.empenho.credorReinfEmpenho.indicacaoServico` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.empenho.credorReinfEmpenho.prestadorServico` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.empenho.credorReinfEmpenho.produtorRural` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.empenho.data` | relacao-de-liquidacoes-por-comprovante-fiscal-de-restos-a-pagar, relacao-de-liquidacoes-por-comprovante-fiscal-do-exercicio |
| `liquidacao.empenho.despesa.natureza.numero` | relatorio-de-conferencia-com-almoxarifado, relatorio-de-conferencia-com-almoxarifado-fms-resende, relatorio-de-conferencia-com-farmacia-fms-resende, vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |
| `liquidacao.empenho.despesa.organograma.descricao` | relatorio-de-conferencia-com-almoxarifado, relatorio-de-conferencia-com-almoxarifado-fms-resende, relatorio-de-conferencia-com-farmacia-fms-resende |
| `liquidacao.empenho.despesa.organograma.numero` | pedro-c-checando-liquidacoes-do-sigfis, relacao-de-liquidacoes-por-comprovante-fiscal-de-restos-a-pagar, relacao-de-liquidacoes-por-comprovante-fiscal-do-exercicio |
| `liquidacao.empenho.diaria.credor.camposAdicionais.padrao.matricula` | dados-de-documentos-diarias |
| `liquidacao.empenho.divida.credor.id` | relacao-de-comprovantes-fiscais |
| `liquidacao.empenho.empenhoPrincipal.identificador` | relatorio-de-conferencia-com-almoxarifado, relatorio-de-conferencia-com-almoxarifado-fms-resende, relatorio-de-conferencia-com-farmacia-fms-resende, vdc-rj11-saldo-de-entrada-saida-do-almoxarifado-versus-contabil |
| `liquidacao.empenho.entidade.id` | relacao-de-comprovantes-do-efd-reinf |
| `liquidacao.empenho.entidade.nome` | relacao-de-comprovantes-do-efd-reinf |
| `liquidacao.empenho.especificacao` | dados-de-documentos-diarias, relatorio-de-resumo-do-processo-rj |
| `liquidacao.empenho.exercicio.ano` | dados-de-documentos-diarias, relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-fiscais, relatorio-de-resumo-do-processo-rj |
| `liquidacao.empenho.id` | dados-de-documentos-diarias, relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.empenho.identificador` | pedro-c-checando-liquidacoes-do-sigfis, relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.empenho.numero` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-liquidacoes-por-comprovante-fiscal-de-restos-a-pagar (+1) |
| `liquidacao.empenho.numeroCadastro.numero` | pedro-c-checando-liquidacoes-do-sigfis, relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj (+7) |
| `liquidacao.empenho.precatorio.credor.id` | relacao-de-comprovantes-fiscais |
| `liquidacao.empenho.processoAdministrativo.contrato.codigoObra` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.empenho.processoAdministrativo.contrato.idObra` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.empenho.processoAdministrativo.numeroProcesso` | relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.entidade.id` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-liquidacoes-por-comprovante-fiscal-de-restos-a-pagar (+1) |
| `liquidacao.entidade.nome` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.especificacao` | relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj, relatorio-de-resumo-do-processo-rj |
| `liquidacao.exercicio.ano` | dados-de-documentos-diarias, dados-documentos-fiscais, relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-fiscais (+1) |
| `liquidacao.id` | consistencia-de-dados-contabil-x-esocial-efd-reinf, dados-de-documentos-diarias, efd-envio-para, nota-de-liquidacao-pmp (+23) |
| `liquidacao.numeroCadastro.numero` | pedro-c-checando-liquidacoes-do-sigfis, relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj (+8) |
| `liquidacao.valor` | pedro-c-checando-liquidacoes-do-sigfis, relacao-de-comprovantes-fiscais, relacao-de-liquidacoes-por-comprovante-fiscal-de-restos-a-pagar, relacao-de-liquidacoes-por-comprovante-fiscal-do-exercicio (+4) |
| `tipoRegistro` | relacao-de-empenho, relacao-de-empenhos |

## Dados.contabilidade.v1.configuracaoAssinatura

Usado em 1 exemplo(s): componente-utilitarios-contabil-cloud

| Campo | Visto em |
|---|---|
| `dataFinal` | componente-utilitarios-contabil-cloud |
| `dataInicial` | componente-utilitarios-contabil-cloud |
| `entidade.id` | componente-utilitarios-contabil-cloud |
| `entidade.nome` | componente-utilitarios-contabil-cloud |
| `grupoConfiguracaoAssinatura.descricao` | componente-utilitarios-contabil-cloud |
| `grupoConfiguracaoAssinatura.id` | componente-utilitarios-contabil-cloud |
| `id` | componente-utilitarios-contabil-cloud |

## Dados.contabilidade.v1.configuracaoContaCorrente

Usado em 1 exemplo(s): delete-post-importacao-conta-corrente-2022

| Campo | Visto em |
|---|---|
| `configuracao.descricao` | delete-post-importacao-conta-corrente-2022 |
| `configuracao.id` | delete-post-importacao-conta-corrente-2022 |
| `descricao` | delete-post-importacao-conta-corrente-2022 |
| `id` | delete-post-importacao-conta-corrente-2022 |
| `lote` | delete-post-importacao-conta-corrente-2022 |

## Dados.contabilidade.v1.configuracaoContaCorrenteComponentes

Usado em 20 exemplo(s): balancete-de-verificacao, componente-bth-contabil-utilitarios-encerramento-inicio, conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc, conta-correntes-saldos-abertura-siconfi-2021-sc, conta-correntes-saldos-abertura-siconfi-2022-sc, conta-correntes-saldos-abertura-siconfi-2023-sc, conta-correntes-saldos-abertura-siconfi-2024-sc ...

| Campo | Visto em |
|---|---|
| `componente.descricao` | balancete-de-verificacao, componente-bth-contabil-utilitarios-encerramento-inicio, vdc-g11-saldos-de-destinacoes-de-recursos-dfrs-sem-cadastros-correspondentes, vdc-g12-verifica-integridade-dos-saldos-de-contas-correntes (+2) |
| `componente.entidade.id` | balancete-de-verificacao |
| `componente.entidade.nome` | balancete-de-verificacao |
| `componente.id` | balancete-de-verificacao, componente-bth-contabil-utilitarios-encerramento-inicio, vdc-g11-saldos-de-destinacoes-de-recursos-dfrs-sem-cadastros-correspondentes, vdc-g12-verifica-integridade-dos-saldos-de-contas-correntes (+2) |
| `componenteDescricao` | componente-bth-contabil-utilitarios-encerramento-inicio, vdc-g12-verifica-integridade-dos-saldos-de-contas-correntes, xml-importacao-balancont |
| `configuracao.configuracao.descricao` | conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc, conta-correntes-saldos-abertura-siconfi-2021-sc, conta-correntes-saldos-abertura-siconfi-2022-sc (+10) |
| `configuracao.configuracao.id` | conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc, conta-correntes-saldos-abertura-siconfi-2021-sc, conta-correntes-saldos-abertura-siconfi-2022-sc (+10) |
| `configuracao.descricao` | balancete-de-verificacao, componente-bth-contabil-utilitarios-encerramento-inicio, vdc-g11-saldos-de-destinacoes-de-recursos-dfrs-sem-cadastros-correspondentes, vdc-g12-verifica-integridade-dos-saldos-de-contas-correntes (+2) |
| `configuracao.entidade.id` | balancete-de-verificacao |
| `configuracao.entidade.nome` | balancete-de-verificacao |
| `configuracao.exercicio.ano` | balancete-de-verificacao, xml-importacao-balancont |
| `configuracao.id` | balancete-de-verificacao, componente-bth-contabil-utilitarios-encerramento-inicio, vdc-g11-saldos-de-destinacoes-de-recursos-dfrs-sem-cadastros-correspondentes, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil (+1) |
| `configuracao.lote` | balancete-de-verificacao, componente-bth-contabil-utilitarios-encerramento-inicio, vdc-g11-saldos-de-destinacoes-de-recursos-dfrs-sem-cadastros-correspondentes, vdc-g12-verifica-integridade-dos-saldos-de-contas-correntes (+1) |
| `id` | balancete-de-verificacao, componente-bth-contabil-utilitarios-encerramento-inicio, vdc-g11-saldos-de-destinacoes-de-recursos-dfrs-sem-cadastros-correspondentes, vdc-g12-verifica-integridade-dos-saldos-de-contas-correntes (+2) |
| `posicao` | componente-bth-contabil-utilitarios-encerramento-inicio, vdc-g12-verifica-integridade-dos-saldos-de-contas-correntes |

## Dados.contabilidade.v1.configuracaoContaCorrenteMascarasContas

Usado em 22 exemplo(s): 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, 3-encerramento-da-execucao-de-restos-a-pagar-2022-mg, 3-encerramento-da-execucao-de-restos-a-pagar-2023-mg, 8-apuracao-do-resultado-patrimonial-do-exercicio-2021-ba, componente-bth-contabil-utilitarios-encerramento-inicio, conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc ...

| Campo | Visto em |
|---|---|
| `configuracao.configuracao.descricao` | conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc, conta-correntes-saldos-abertura-siconfi-2021-sc, conta-correntes-saldos-abertura-siconfi-2022-sc (+11) |
| `configuracao.configuracao.id` | conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc, conta-correntes-saldos-abertura-siconfi-2021-sc, conta-correntes-saldos-abertura-siconfi-2022-sc (+11) |
| `configuracao.descricao` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, 3-encerramento-da-execucao-de-restos-a-pagar-2022-mg, 3-encerramento-da-execucao-de-restos-a-pagar-2023-mg (+4) |
| `configuracao.entidade.id` | delete-post-importacao-conta-corrente-2022 |
| `configuracao.entidade.nome` | delete-post-importacao-conta-corrente-2022 |
| `configuracao.exercicio.ano` | delete-post-importacao-conta-corrente-2022 |
| `configuracao.id` | delete-post-importacao-conta-corrente-2022 |
| `configuracao.lote` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, 3-encerramento-da-execucao-de-restos-a-pagar-2022-mg, 3-encerramento-da-execucao-de-restos-a-pagar-2023-mg (+4) |
| `id` | delete-post-importacao-conta-corrente-2022 |
| `mascara` | delete-post-importacao-conta-corrente-2022 |
| `mascaraReduzida` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, 3-encerramento-da-execucao-de-restos-a-pagar-2022-mg, 3-encerramento-da-execucao-de-restos-a-pagar-2023-mg (+4) |

## Dados.contabilidade.v1.contaBancariaAdministracaoRecurso

Usado em 2 exemplo(s): componente-util-sigfis-funcoes-2026, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.conta.agencia.numeroAgencia` | componente-util-sigfis-funcoes-2026 |
| `contaBancariaEntidade.conta.banco.nome` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `contaBancariaEntidade.conta.banco.numeroBanco` | componente-util-sigfis-funcoes-2026, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `contaBancariaEntidade.conta.numero` | componente-util-sigfis-funcoes-2026 |
| `contaBancariaEntidade.conta.tipo` | componente-util-sigfis-funcoes-2026 |
| `contaBancariaEntidade.contaCorrente` | componente-util-sigfis-funcoes-2026 |
| `contaBancariaEntidade.contaPoupanca` | componente-util-sigfis-funcoes-2026 |
| `contaBancariaEntidade.contaSalario` | componente-util-sigfis-funcoes-2026 |
| `contaBancariaEntidade.id` | componente-util-sigfis-funcoes-2026 |

## Dados.contabilidade.v1.contaBancariaEntidadeExercicioOrganograma

Usado em 2 exemplo(s): balancete-bancario, boletim-da-movimentacao-geral

| Campo | Visto em |
|---|---|
| `contaBancariaExercicio.contaBancariaEntidade.id` | balancete-bancario, boletim-da-movimentacao-geral |
| `contaBancariaExercicio.exercicio.ano` | balancete-bancario |
| `organograma.id` | boletim-da-movimentacao-geral |
| `organograma.numero` | boletim-da-movimentacao-geral |

## Dados.contabilidade.v1.contaBancariaEntidadeTipoAplicacao

Usado em 3 exemplo(s): componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias

| Campo | Visto em |
|---|---|
| `tipoAplicacao.descricao` | componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |

## Dados.contabilidade.v1.contaBancariaRecursoMovimentado

Usado em 3 exemplo(s): componente-util-sigfis-funcoes-2026, consulta-guilhermy, contas-bancarias

| Campo | Visto em |
|---|---|
| `contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.conta.agencia.numeroAgencia` | componente-util-sigfis-funcoes-2026 |
| `contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.conta.banco.numeroBanco` | componente-util-sigfis-funcoes-2026 |
| `contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.conta.numero` | componente-util-sigfis-funcoes-2026, consulta-guilhermy |
| `contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.conta.tipo` | componente-util-sigfis-funcoes-2026 |
| `contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.contaCorrente` | componente-util-sigfis-funcoes-2026 |
| `contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.contaPoupanca` | componente-util-sigfis-funcoes-2026 |
| `contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.contaSalario` | componente-util-sigfis-funcoes-2026 |
| `contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.id` | componente-util-sigfis-funcoes-2026, consulta-guilhermy, contas-bancarias |
| `contaBancariaRecurso.contaBancariaEntidadeExercicio.exercicio.ano` | contas-bancarias |
| `contaBancariaRecurso.padrao` | componente-util-sigfis-funcoes-2026, consulta-guilhermy |
| `contaBancariaRecurso.recurso.descricao` | contas-bancarias |
| `contaBancariaRecurso.recurso.id` | componente-util-sigfis-funcoes-2026, contas-bancarias |
| `contaBancariaRecurso.recurso.numero` | consulta-guilhermy, contas-bancarias |

## Dados.contabilidade.v1.contaContabil

Usado em 167 exemplo(s): 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2022-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2023-sc, 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2024-parte-1-rj ...

| Campo | Visto em |
|---|---|
| `camposAdicionais.padrao.contaContabil_tce` | componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |
| `camposAdicionais.padrao.conta_stn` | replica-campo-adicional-conta-stn, replicar-plano-de-contas-2020-sc |
| `configuracao.id` | anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio, anexo-15-demonstrativo-das-variacoes-patrimoniais, anexo-15-demonstrativo-das-variacoes-patrimoniais-relatorio (+5) |
| `contaContabilPai.descricao` | componente-utilitarios-contabil-cloud |
| `contaContabilPai.id` | componente-utilitarios-contabil-cloud |
| `contaContabilPai.mascara` | componente-utilitarios-contabil-cloud |
| `contaContabilPai.nivel` | componente-utilitarios-contabil-cloud |
| `contaContabilPai.tipo` | componente-utilitarios-contabil-cloud |
| `dataVigenciaFinal` | csv-importar-plano-de-contas, dados-contas, exclusao-de-datas-finais-das-contas-contabeis-do-plano-de-contas, replica-campo-adicional-conta-stn (+3) |
| `dataVigenciaInicial` | csv-importar-plano-de-contas, dados-contas, replica-campo-adicional-conta-stn, replicar-plano-de-contas-2020-sc (+2) |
| `descricao` | anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio, anexo-15-demonstrativo-das-variacoes-patrimoniais, anexo-15-demonstrativo-das-variacoes-patrimoniais-relatorio (+10) |
| `funcao` | csv-importar-plano-de-contas, plano-de-contas, replica-campo-adicional-conta-stn, replicar-plano-de-contas-2020-sc (+1) |
| `id` | 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2022-sc (+155) |
| `mascara` | 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2022-sc (+158) |
| `mascaraFormatada` | 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2022-sc (+150) |
| `mascaraFormatadaReduzida` | 10-encerramento-da-execucao-dos-grupos-de-controle-2022-sc, 10-encerramento-da-execucao-dos-grupos-de-controle-2023-sc, 10-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-grupos-7-e-8-mt, 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg (+20) |
| `nivel` | anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio, anexo-15-demonstrativo-das-variacoes-patrimoniais, anexo-15-demonstrativo-das-variacoes-patrimoniais-relatorio (+5) |
| `tipo` | componente-utilitarios-contabil-cloud, csv-importar-plano-de-contas, dados-contas, plano-de-contas (+4) |

## Dados.contabilidade.v1.contaCorrenteRegistroContabil

Usado em 8 exemplo(s): livro-razao, livro-razao-rj, razao-analitico-continuo, vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio, vdc-sc4-con220-verifica-consistencia-conta-corrente-vs-conta-bancaria

| Campo | Visto em |
|---|---|
| `componentes.posicao` | vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `componentes.propriedade` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `componentes.valor` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `configuracao.descricao` | livro-razao, livro-razao-rj, razao-analitico-continuo |
| `configuracao.id` | livro-razao, livro-razao-rj, razao-analitico-continuo |
| `conta.descricao` | livro-razao, livro-razao-rj, razao-analitico-continuo, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `conta.id` | livro-razao, livro-razao-rj, razao-analitico-continuo, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario (+1) |
| `conta.mascara` | livro-razao, livro-razao-rj, razao-analitico-continuo, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario (+1) |
| `conta.mascaraFormatada` | livro-razao, livro-razao-rj, razao-analitico-continuo |
| `conta.mascaraReduzida` | livro-razao, livro-razao-rj, razao-analitico-continuo |
| `conta.mascaraReduzidaFormatada` | livro-razao, livro-razao-rj, razao-analitico-continuo |
| `conta.nivel` | livro-razao, livro-razao-rj, razao-analitico-continuo |
| `conta.tipo` | livro-razao, livro-razao-rj, razao-analitico-continuo |
| `contaCorrenteRegistroContabilId` | vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio, vdc-sc4-con220-verifica-consistencia-conta-corrente-vs-conta-bancaria |
| `data` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio (+1) |
| `descricao` | vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio, vdc-sc4-con220-verifica-consistencia-conta-corrente-vs-conta-bancaria |
| `documento.documentoEscrituracaoId` | vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `documento.documentoEscrituracaoNumeroControle` | vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario |
| `documento.documentoOrigemId` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario |
| `documento.estorno` | vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario |
| `documento.id` | vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario |
| `documento.subdocumentoOrigemId` | vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario |
| `documento.tipo` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes |
| `documento.tipoSubdocumento` | vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario |
| `entidade.id` | livro-razao, livro-razao-rj, razao-analitico-continuo, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario |
| `exercicio.ano` | livro-razao, livro-razao-rj, razao-analitico-continuo, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario (+1) |
| `historico` | vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio, vdc-sc4-con220-verifica-consistencia-conta-corrente-vs-conta-bancaria |
| `id` | vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio, vdc-sc4-con220-verifica-consistencia-conta-corrente-vs-conta-bancaria |
| `identificacao` | vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio, vdc-sc4-con220-verifica-consistencia-conta-corrente-vs-conta-bancaria |
| `lote` | vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio, vdc-sc4-con220-verifica-consistencia-conta-corrente-vs-conta-bancaria |
| `registroContabilId` | vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio, vdc-sc4-con220-verifica-consistencia-conta-corrente-vs-conta-bancaria |
| `tipo` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio (+1) |
| `valor` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g4-saldo-contas-contabeis-x-saldos-contas-correntes, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio (+1) |

## Dados.contabilidade.v1.contasBancarias

Usado em 8 exemplo(s): componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026, consulta-guilhermy, contas-bancarias, extrato-da-receita, v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado

| Campo | Visto em |
|---|---|
| `agencia.digitoAgencia` | extrato-da-receita |
| `agencia.numeroAgencia` | extrato-da-receita |
| `banco.nome` | extrato-da-receita |
| `contaBancariaEntidade.classificacao.descricao` | componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |
| `contaBancariaEntidade.conta.agencia.digitoAgencia` | consulta-guilhermy, contas-bancarias, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado |
| `contaBancariaEntidade.conta.agencia.id` | consulta-guilhermy |
| `contaBancariaEntidade.conta.agencia.nome` | consulta-guilhermy, contas-bancarias |
| `contaBancariaEntidade.conta.agencia.numeroAgencia` | consulta-guilhermy, contas-bancarias, v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias (+1) |
| `contaBancariaEntidade.conta.banco.id` | consulta-guilhermy |
| `contaBancariaEntidade.conta.banco.nome` | consulta-guilhermy, contas-bancarias, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |
| `contaBancariaEntidade.conta.banco.numeroBanco` | consulta-guilhermy, contas-bancarias, v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado |
| `contaBancariaEntidade.conta.digito` | consulta-guilhermy, contas-bancarias, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado |
| `contaBancariaEntidade.conta.id` | consulta-guilhermy |
| `contaBancariaEntidade.conta.numero` | consulta-guilhermy, contas-bancarias, v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias (+1) |
| `contaBancariaEntidade.conta.situacao` | contas-bancarias, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |
| `contaBancariaEntidade.conta.tipo` | vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |
| `contaBancariaEntidade.contaCorrente` | contas-bancarias, v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado |
| `contaBancariaEntidade.contaPoupanca` | contas-bancarias, v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado |
| `contaBancariaEntidade.contaSalario` | contas-bancarias |
| `contaBancariaEntidade.descricao` | consulta-guilhermy, contas-bancarias, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |
| `contaBancariaEntidade.id` | consulta-guilhermy, contas-bancarias, v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias (+1) |
| `dataFinal` | consulta-guilhermy, contas-bancarias, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |
| `dataInicial` | consulta-guilhermy, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |
| `digito` | extrato-da-receita |
| `entidade.nome` | contas-bancarias |
| `id` | componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026, contas-bancarias, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |
| `numero` | extrato-da-receita |
| `tipoAplicacao.descricao` | v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado |
| `tipoAplicacao.id` | v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado |

## Dados.contabilidade.v1.contasBancariasCredores

Usado em 31 exemplo(s): nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra, nota-de-anulacao-de-em-liquidacao, nota-de-anulacao-de-empenho, nota-de-anulacao-de-liquidacao, nota-de-anulacao-de-liquidacao-pmrf, nota-de-anulacao-de-pagamento ...

| Campo | Visto em |
|---|---|
| `conta.agencia.digitoAgencia` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra, nota-de-anulacao-de-em-liquidacao (+27) |
| `conta.agencia.nome` | nota-de-anulacao-de-em-liquidacao, nota-de-anulacao-de-empenho, nota-de-anulacao-de-liquidacao, nota-de-anulacao-de-liquidacao-pmrf (+14) |
| `conta.agencia.numeroAgencia` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra, nota-de-anulacao-de-em-liquidacao (+27) |
| `conta.banco.nome` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra, nota-de-anulacao-de-em-liquidacao (+27) |
| `conta.banco.numeroBanco` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra, nota-de-anulacao-de-em-liquidacao (+26) |
| `conta.dataAbertura` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-ordem-de-pagamento-rj |
| `conta.dataFechamento` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-ordem-de-pagamento-rj |
| `conta.digito` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra, nota-de-anulacao-de-em-liquidacao (+27) |
| `conta.numero` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra, nota-de-anulacao-de-em-liquidacao (+27) |
| `conta.tipo` | nota-de-anulacao-de-em-liquidacao, nota-de-anulacao-de-empenho, nota-de-anulacao-de-liquidacao, nota-de-anulacao-de-liquidacao-pmrf (+14) |
| `credor.id` | recibo-de-pagamento-a-autonomo-rpa, relacao-de-empenho-a-pagar |
| `id` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-ordem-de-pagamento-rj |
| `id.contaId` | nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `id.credorId` | nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `padrao` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-em-liquidacao, nota-de-anulacao-de-empenho (+17) |

## Dados.contabilidade.v1.contasBancariasEntidadeExercicio

Usado em 3 exemplo(s): componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.classificacao.descricao` | componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |
| `exercicio.ano` | vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |
| `id` | componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |

## Dados.contabilidade.v1.contasBancariasEntidades

Usado em 11 exemplo(s): boletim-da-movimentacao-geral, componente-bth-contabil-utilitarios-auxiliar-cadastral, componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026, conciliacao-da-arrecadacao-tributos-x-contabil, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, execucao-da-despesa-de-emendas-parlamentares, extrato-da-receita ...

| Campo | Visto em |
|---|---|
| `conta.agencia.banco.nome` | conciliacao-da-arrecadacao-tributos-x-contabil, execucao-da-despesa-de-emendas-parlamentares |
| `conta.agencia.banco.sigla` | conciliacao-da-arrecadacao-tributos-x-contabil, execucao-da-despesa-de-emendas-parlamentares |
| `conta.agencia.digitoAgencia` | boletim-da-movimentacao-geral, componente-bth-contabil-utilitarios-auxiliar-cadastral, conciliacao-da-arrecadacao-tributos-x-contabil, execucao-da-despesa-de-emendas-parlamentares (+2) |
| `conta.agencia.id` | boletim-da-movimentacao-geral, componente-bth-contabil-utilitarios-auxiliar-cadastral, vdc-sc4-con220-verifica-consistencia-conta-corrente-vs-conta-bancaria |
| `conta.agencia.nome` | boletim-da-movimentacao-geral, componente-bth-contabil-utilitarios-auxiliar-cadastral, vdc-sc4-con220-verifica-consistencia-conta-corrente-vs-conta-bancaria |
| `conta.agencia.numeroAgencia` | boletim-da-movimentacao-geral, componente-bth-contabil-utilitarios-auxiliar-cadastral, componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026 (+5) |
| `conta.banco.id` | boletim-da-movimentacao-geral, componente-bth-contabil-utilitarios-auxiliar-cadastral, vdc-sc4-con220-verifica-consistencia-conta-corrente-vs-conta-bancaria |
| `conta.banco.nome` | boletim-da-movimentacao-geral, componente-bth-contabil-utilitarios-auxiliar-cadastral, extrato-da-receita, vdc-sc4-con220-verifica-consistencia-conta-corrente-vs-conta-bancaria |
| `conta.banco.numeroBanco` | boletim-da-movimentacao-geral, componente-bth-contabil-utilitarios-auxiliar-cadastral, componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026 (+2) |
| `conta.dataAbertura` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `conta.dataFechamento` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `conta.digito` | boletim-da-movimentacao-geral, componente-bth-contabil-utilitarios-auxiliar-cadastral, conciliacao-da-arrecadacao-tributos-x-contabil, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs (+3) |
| `conta.id` | boletim-da-movimentacao-geral, componente-bth-contabil-utilitarios-auxiliar-cadastral, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, vdc-sc4-con220-verifica-consistencia-conta-corrente-vs-conta-bancaria |
| `conta.numero` | boletim-da-movimentacao-geral, componente-bth-contabil-utilitarios-auxiliar-cadastral, componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026 (+6) |
| `conta.situacao` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `conta.tipo` | componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |
| `contaCorrente` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `contaPoupanca` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `contaSalario` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `descricao` | boletim-da-movimentacao-geral, componente-bth-contabil-utilitarios-auxiliar-cadastral, conciliacao-da-arrecadacao-tributos-x-contabil, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs (+2) |
| `id` | boletim-da-movimentacao-geral, componente-bth-contabil-utilitarios-auxiliar-cadastral, componente-util-sigfis-funcoes-2026, conciliacao-da-arrecadacao-tributos-x-contabil (+2) |
| `marcadores` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |

## Dados.contabilidade.v1.contasBancariasRecursosAdministrados

Usado em 1 exemplo(s): contas-bancarias

| Campo | Visto em |
|---|---|
| `contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.id` | contas-bancarias |
| `contaBancariaRecurso.recurso.descricao` | contas-bancarias |
| `contaBancariaRecurso.recurso.id` | contas-bancarias |
| `contaBancariaRecurso.recurso.numero` | contas-bancarias |

## Dados.contabilidade.v1.contasContabeisExercicios

Usado em 6 exemplo(s): balancete-de-verificacao, componente-bth-contabil-utilitarios-encerramento-inicio, livro-razao, livro-razao-rj, razao-analitico-continuo, relacao-de-escrituracao-de-documentos

| Campo | Visto em |
|---|---|
| `descricao` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `id` | componente-bth-contabil-utilitarios-encerramento-inicio, livro-razao, livro-razao-rj, razao-analitico-continuo (+1) |
| `mascara` | balancete-de-verificacao, componente-bth-contabil-utilitarios-encerramento-inicio, livro-razao, livro-razao-rj (+2) |
| `mascaraFormatada` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `nivel` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `tipo` | balancete-de-verificacao, componente-bth-contabil-utilitarios-encerramento-inicio |

## Dados.contabilidade.v1.controleTce

Usado em 1 exemplo(s): vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias

| Campo | Visto em |
|---|---|
| `cancelado` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `codigoTce` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `dadosEnvio` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `dataHoraEnvio` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `id` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `idDado` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `idGrupo` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `nomeArquivo` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `nomeTce` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `operacao` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `sistema` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `status` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `tipoDado` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |

## Dados.contabilidade.v1.creditoPropostaOrcamentaria

Usado em 32 exemplo(s): balancete-dos-recursos, decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-relatorio, decreto-de-alteracoes-orcamentarias-rj, extrato-da-despesa ...

| Campo | Visto em |
|---|---|
| `creditoOrcamentario.dataSancao` | balancete-dos-recursos, decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta (+8) |
| `creditoOrcamentario.desconsideraLimite` | relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos, relatorio-de-alteracoes-orcamentarias-rj, total-da-despesa-executada-por-tipo-de-credito-rj |
| `creditoOrcamentario.despesa.acao.finalidade` | extrato-da-despesa |
| `creditoOrcamentario.despesa.entidade.id` | decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-relatorio (+7) |
| `creditoOrcamentario.despesa.entidade.nome` | decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-relatorio (+7) |
| `creditoOrcamentario.despesa.id` | extrato-da-despesa |
| `creditoOrcamentario.despesa.numero` | extrato-da-despesa |
| `creditoOrcamentario.despesa.organograma.numero` | relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `creditoOrcamentario.despesa.organograma.organogramaPai.numero` | relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `creditoOrcamentario.finalidade` | decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-relatorio (+8) |
| `creditoOrcamentario.id` | balancete-dos-recursos, decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-com-minuta (+15) |
| `creditoOrcamentario.motivo` | decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-relatorio (+8) |
| `creditoOrcamentario.situacao` | decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-relatorio (+7) |
| `creditoOrcamentario.solicitacaoDespesa.finalidade` | extrato-da-despesa |
| `creditoOrcamentario.tipo` | decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-relatorio (+7) |
| `creditoOrcamentario.valor` | balancete-dos-recursos, decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta (+10) |
| `creditoOrcamentario.via` | decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-relatorio (+8) |
| `id` | balancete-dos-recursos, extrato-da-despesa |
| `propostaOrcamentaria.atoAbertura.anoCriacao` | extrato-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria (+1) |
| `propostaOrcamentaria.atoAbertura.dataSancao` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos (+5) |
| `propostaOrcamentaria.atoAbertura.id` | extrato-da-despesa |
| `propostaOrcamentaria.atoAbertura.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, extrato-da-despesa, ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj (+10) |
| `propostaOrcamentaria.atoAbertura.tipo.classificacao` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `propostaOrcamentaria.atoAbertura.tipo.descricao` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj, total-da-despesa-executada-por-tipo-de-credito-rj |
| `propostaOrcamentaria.atoAutorizativo.anoCriacao` | relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria, relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `propostaOrcamentaria.atoAutorizativo.dataSancao` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria (+5) |
| `propostaOrcamentaria.atoAutorizativo.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria (+5) |
| `propostaOrcamentaria.dataConclusao` | relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria, relacao-de-alteracoes-orcamentarias-da-despesa-rj (+2) |
| `propostaOrcamentaria.dataEnvioLegislativo` | relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria, relacao-de-alteracoes-orcamentarias-da-despesa-rj (+2) |
| `propostaOrcamentaria.dataSancao` | balancete-dos-recursos, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria (+3) |
| `propostaOrcamentaria.id` | balancete-dos-recursos, decreto-de-alteracoes-orcamentarias-nao-orquestrar, extrato-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa (+8) |
| `propostaOrcamentaria.situacao` | nota-de-bloqueio-rj, nota-de-empenho-com-itens-pmp, nota-de-empenho-com-itens-pmr, nota-de-empenho-com-itens-rj (+13) |
| `propostaOrcamentaria.subtitulo` | relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria, relacao-de-alteracoes-orcamentarias-da-despesa-rj (+3) |
| `propostaOrcamentaria.titulo` | balancete-dos-recursos, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria (+3) |

## Dados.contabilidade.v1.creditosOrcamentarios

Usado em 15 exemplo(s): balanco-da-execucao-orcamentaria-e-financeira, custom-verificando-data-de-acoes-e-programas-novos, dados-de-despesas, dados-suplement, decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-relatorio ...

| Campo | Visto em |
|---|---|
| `dataSancao` | balanco-da-execucao-orcamentaria-e-financeira, dados-de-despesas, dados-suplement, decreto-de-alteracoes-orcamentarias-pmr-minuta (+5) |
| `despesa.acao.camposAdicionais.padrao.dataAcao` | custom-verificando-data-de-acoes-e-programas-novos |
| `despesa.acao.descricao` | dados-de-despesas |
| `despesa.acao.id` | custom-verificando-data-de-acoes-e-programas-novos |
| `despesa.acao.numero` | custom-verificando-data-de-acoes-e-programas-novos, dados-de-despesas |
| `despesa.entidade.id` | vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `despesa.entidade.nome` | relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-rj, vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `despesa.id` | dados-de-despesas, vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `despesa.numero` | dados-de-despesas, vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `despesa.organograma.numero` | dados-de-despesas, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `despesa.organograma.organogramaPai.numero` | relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `despesa.programa.camposAdicionais.padrao.dataPrograma` | custom-verificando-data-de-acoes-e-programas-novos |
| `despesa.programa.descricao` | decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj |
| `despesa.programa.id` | custom-verificando-data-de-acoes-e-programas-novos, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj |
| `despesa.programa.numero` | custom-verificando-data-de-acoes-e-programas-novos, dados-de-despesas, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj |
| `exercicio.ano` | dados-de-despesas, dados-suplement, decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta (+7) |
| `finalidade` | dados-suplement, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, extrato-da-despesa (+1) |
| `id` | dados-de-despesas, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, extrato-da-despesa (+4) |
| `motivo` | dados-suplement, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, vdc-sc5-verifica-a-consistencia-dos-envios-de-despesas-orcamentarias |
| `situacao` | balanco-da-execucao-orcamentaria-e-financeira, dados-suplement, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj (+4) |
| `tipo` | dados-suplement, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, relacao-de-alteracoes-orcamentarias-da-despesa (+2) |
| `valor` | balanco-da-execucao-orcamentaria-e-financeira, dados-suplement, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj (+4) |
| `via` | balanco-da-execucao-orcamentaria-e-financeira, dados-suplement, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj (+4) |

## Dados.contabilidade.v1.credorRetencao

Usado em 2 exemplo(s): relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio

| Campo | Visto em |
|---|---|
| `credor.nome` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `retencao.id` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |

## Dados.contabilidade.v1.credores

Usado em 16 exemplo(s): balancete-de-verificacao, dados-credor, efd-reinf-comprovante-anual-de-retencoes, efd-reinf-dirf-2024, efd-reinf-dirf-2025, em-criacao-integracao-contabil, excluir-comprovantes-com-valor-diferente-das-nfs-e-originadas-do-monitor-df-e, exportar-saldos-para-prefeitura ...

| Campo | Visto em |
|---|---|
| `camposAdicionais.padrao.cpfServidor` | put-generico-de-credores-falta-ajustes |
| `credorFisica.pessoaFisica.cpf` | balancete-de-verificacao, efd-reinf-comprovante-anual-de-retencoes, efd-reinf-dirf-2024, efd-reinf-dirf-2025 (+6) |
| `credorFisica.pessoaFisica.rg` | nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `credorJuridica.cpfResponsavel` | exportar-saldos-para-prefeitura |
| `credorJuridica.pessoaJuridica.cnpj` | balancete-de-verificacao, efd-reinf-comprovante-anual-de-retencoes, efd-reinf-dirf-2024, efd-reinf-dirf-2025 (+6) |
| `credorJuridica.pessoaJuridica.porteEmpresa` | exportar-saldos-para-prefeitura |
| `credorJuridica.responsavel.id` | put-generico-de-credores-falta-ajustes |
| `credorReinf.beneficiarioPagamento` | inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades, put-generico-de-credores-falta-ajustes |
| `credorReinf.contribuicaoReceitaBruta` | inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `credorReinf.naturezaRendimento` | inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `credorReinf.prestadorServico` | inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `dataInativacao` | put-generico-de-credores-falta-ajustes |
| `dataInclusao` | exportar-saldos-para-prefeitura, put-generico-de-credores-falta-ajustes |
| `id` | dados-credor, efd-reinf-dirf-2024, efd-reinf-dirf-2025, em-criacao-integracao-contabil (+7) |
| `inscricaoEstadual` | dados-credor, exportar-saldos-para-prefeitura, nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `inscricaoMunicipal` | dados-credor, exportar-saldos-para-prefeitura |
| `nome` | balancete-de-verificacao, dados-credor, efd-reinf-dirf-2024, efd-reinf-dirf-2025 (+7) |
| `nomeFantasia` | put-generico-de-credores-falta-ajustes |
| `profissao.id` | exportar-saldos-para-prefeitura, put-generico-de-credores-falta-ajustes |
| `tipo` | dados-credor, efd-reinf-dirf-2024, efd-reinf-dirf-2025, exportar-saldos-para-prefeitura (+4) |

## Dados.contabilidade.v1.cronogramasMensaisProgramacaoDespesa

Usado em 1 exemplo(s): balancete-da-despesa

| Campo | Visto em |
|---|---|
| `cronograma.id` | balancete-da-despesa |
| `cronograma.mes` | balancete-da-despesa |
| `cronograma.recurso.descricao` | balancete-da-despesa |
| `cronograma.recurso.id` | balancete-da-despesa |
| `cronograma.recurso.lotesMarcadores` | balancete-da-despesa |
| `cronograma.recurso.marcadores` | balancete-da-despesa |
| `cronograma.recurso.numero` | balancete-da-despesa |
| `cronograma.recurso.superavitFinanceiro` | balancete-da-despesa |
| `cronograma.recurso.tipo` | balancete-da-despesa |
| `cronograma.valorMensal` | balancete-da-despesa |

## Dados.contabilidade.v1.cronogramasMensaisProgramacaoReceitaLoa

Usado em 1 exemplo(s): balancete-da-receita

| Campo | Visto em |
|---|---|
| `programacao.receita.entidade.id` | balancete-da-receita |
| `programacao.receita.entidade.nome` | balancete-da-receita |
| `programacao.receita.natureza.descricao` | balancete-da-receita |
| `programacao.receita.natureza.id` | balancete-da-receita |
| `programacao.receita.natureza.lotesMarcadores` | balancete-da-receita |
| `programacao.receita.natureza.marcadores` | balancete-da-receita |
| `programacao.receita.natureza.nivel` | balancete-da-receita |
| `programacao.receita.natureza.numero` | balancete-da-receita |
| `programacao.receita.natureza.tipo` | balancete-da-receita |
| `programacao.receita.numero` | balancete-da-receita |
| `programacao.receita.organograma.descricao` | balancete-da-receita |
| `programacao.receita.organograma.id` | balancete-da-receita |
| `programacao.receita.organograma.numero` | balancete-da-receita |
| `programacao.receita.tipo` | balancete-da-receita |

## Dados.contabilidade.v1.dadoTransparencia

Usado em 6 exemplo(s): dados-arrecadacao-diario-lancamento, dados-arrecadacoes, dados-de-receita-diario, dados-de-transferencias, dados-transparencia, dados-transparencia-v2

| Campo | Visto em |
|---|---|
| `conta.descricao` | dados-de-transferencias |
| `conta.id` | dados-de-transferencias |
| `conta.mascara` | dados-de-transferencias |
| `data` | dados-de-transferencias |
| `dataHoraAlteracao` | dados-arrecadacao-diario-lancamento, dados-arrecadacoes, dados-transparencia, dados-transparencia-v2 |
| `dataMovimentacao` | dados-de-receita-diario |
| `documento.id` | dados-de-transferencias |
| `documento.tipo` | dados-de-transferencias |
| `entidade.id` | dados-arrecadacao-diario-lancamento, dados-arrecadacoes, dados-de-receita-diario, dados-transparencia (+1) |
| `exercicio.ano` | dados-de-receita-diario |
| `historico` | dados-de-transferencias |
| `id` | dados-de-receita-diario |
| `idDocumento` | dados-arrecadacao-diario-lancamento, dados-arrecadacoes, dados-transparencia, dados-transparencia-v2 |
| `mapChaveExclusao` | dados-arrecadacao-diario-lancamento, dados-arrecadacoes, dados-transparencia, dados-transparencia-v2 |
| `naturezaReceita.id` | dados-de-receita-diario |
| `naturezaReceita.numero` | dados-de-receita-diario |
| `operacao` | dados-arrecadacao-diario-lancamento, dados-arrecadacoes, dados-transparencia, dados-transparencia-v2 |
| `receita.id` | dados-de-receita-diario |
| `receita.loa.exercicio.ano` | dados-de-receita-diario |
| `receita.loa.id` | dados-de-receita-diario |
| `receita.natureza.id` | dados-de-receita-diario |
| `receita.natureza.numero` | dados-de-receita-diario |
| `receita.numero` | dados-de-receita-diario |
| `receita.organograma.numero` | dados-de-receita-diario |
| `recurso.numero` | dados-de-receita-diario |
| `registroContabilId` | dados-de-transferencias |
| `tipo` | dados-de-transferencias |
| `tipoDocumento` | dados-arrecadacao-diario-lancamento |
| `tipoRegistro` | dados-de-receita-diario |
| `valor` | dados-de-transferencias |
| `valorAlteracaoDeducaoImpactoAumentativo` | dados-de-receita-diario |
| `valorAlteracaoDeducaoImpactoDiminutivo` | dados-de-receita-diario |
| `valorAlteracaoReceitaImpactoAumentativo` | dados-de-receita-diario |
| `valorAlteracaoReceitaImpactoDiminutivo` | dados-de-receita-diario |
| `valorArrecadado` | dados-de-receita-diario |
| `valorArrecadadoAnulado` | dados-de-receita-diario |
| `valorArrecadadoDeducao` | dados-de-receita-diario |
| `valorOrcado` | dados-de-receita-diario |
| `valorOrcadoDeducao` | dados-de-receita-diario |

## Dados.contabilidade.v1.deducoes

Usado em 1 exemplo(s): dados-anulacoes-arrecadacoes

| Campo | Visto em |
|---|---|
| `receitaAnulacao.id` | dados-anulacoes-arrecadacoes |
| `valor` | dados-anulacoes-arrecadacoes |

## Dados.contabilidade.v1.deducoesReceitas

Usado em 1 exemplo(s): vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb

| Campo | Visto em |
|---|---|
| `descricao` | vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `id` | vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `tipo` | vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |

## Dados.contabilidade.v1.deducoesReceitasExercicio

Usado em 3 exemplo(s): balancete-da-receita, extrato-da-receita, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb

| Campo | Visto em |
|---|---|
| `deducaoReceita.descricao` | balancete-da-receita, extrato-da-receita, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `deducaoReceita.id` | balancete-da-receita, extrato-da-receita, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `deducaoReceita.tipo` | balancete-da-receita, extrato-da-receita, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `exercicio.ano` | vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `id` | balancete-da-receita, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |

## Dados.contabilidade.v1.deducoesRetencoesFontes

Usado em 2 exemplo(s): relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj

| Campo | Visto em |
|---|---|
| `deducao.credorReinf.id` | relacao-de-comprovantes-do-efd-reinf-relatorio |
| `deducao.deducaoReinf.descricao` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `deducao.deducaoReinf.nomePlano` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `deducao.deducaoReinf.relacaoDependencia` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `deducao.deducaoReinf.tipoDeducao` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `deducao.valor` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `retencaoFonteComprovante.comprovante.id` | relacao-de-comprovantes-do-efd-reinf-relatorio |

## Dados.contabilidade.v1.desbloqueios

Usado em 5 exemplo(s): extrato-da-despesa, nota-de-desbloqueio, nota-de-desbloqueio-itaguai, nota-de-desbloqueio-rj, situacao-da-despesa-rj

| Campo | Visto em |
|---|---|
| `bloqueio.despesa.id` | situacao-da-despesa-rj |
| `bloqueio.despesa.numero` | situacao-da-despesa-rj |
| `bloqueio.processoAdministrativo.numeroProcesso` | situacao-da-despesa-rj |
| `data` | situacao-da-despesa-rj |
| `entidade.id` | nota-de-desbloqueio, nota-de-desbloqueio-itaguai, nota-de-desbloqueio-rj |
| `estadoCadastro.estado` | extrato-da-despesa |
| `exercicio.ano` | nota-de-desbloqueio, nota-de-desbloqueio-itaguai, nota-de-desbloqueio-rj |
| `finalidade` | extrato-da-despesa, situacao-da-despesa-rj |
| `id` | extrato-da-despesa, nota-de-desbloqueio, nota-de-desbloqueio-itaguai, nota-de-desbloqueio-rj |
| `valor` | situacao-da-despesa-rj |

## Dados.contabilidade.v1.descarteOrigemExtra

Usado em 1 exemplo(s): extrato-extraorcamentario

| Campo | Visto em |
|---|---|
| `data` | extrato-extraorcamentario |
| `despesaExtraOrigem.exercicio.ano` | extrato-extraorcamentario |
| `despesaExtraOrigem.numeroCadastro.numero` | extrato-extraorcamentario |
| `liquidacaoOrigem.empenho.despesa.organograma.descricao` | extrato-extraorcamentario |
| `liquidacaoOrigem.empenho.despesa.organograma.id` | extrato-extraorcamentario |
| `liquidacaoOrigem.empenho.despesa.organograma.numero` | extrato-extraorcamentario |
| `liquidacaoOrigem.empenho.exercicio.ano` | extrato-extraorcamentario |
| `liquidacaoOrigem.empenho.numero` | extrato-extraorcamentario |
| `liquidacaoOrigem.estadoCadastro.prontoOuEmConversao` | extrato-extraorcamentario |
| `pagamentoOrigem.empenho.despesa.organograma.descricao` | extrato-extraorcamentario |
| `pagamentoOrigem.empenho.despesa.organograma.id` | extrato-extraorcamentario |
| `pagamentoOrigem.empenho.despesa.organograma.numero` | extrato-extraorcamentario |
| `pagamentoOrigem.empenho.exercicio.ano` | extrato-extraorcamentario |
| `pagamentoOrigem.empenho.numero` | extrato-extraorcamentario |
| `pagamentoOrigem.estadoCadastro.prontoOuEmConversao` | extrato-extraorcamentario |
| `receitaArrecadacaoExtraOrigem.credor.credorFisica.pessoaFisica.cpf` | extrato-extraorcamentario |
| `receitaArrecadacaoExtraOrigem.credor.credorJuridica.pessoaJuridica.cnpj` | extrato-extraorcamentario |
| `receitaArrecadacaoExtraOrigem.credor.id` | extrato-extraorcamentario |
| `receitaArrecadacaoExtraOrigem.credor.nome` | extrato-extraorcamentario |
| `receitaArrecadacaoExtraOrigem.receitaExtraExercicio.id` | extrato-extraorcamentario |
| `receitaArrecadacaoExtraOrigem.receitaExtraExercicio.receitaExtra.descricao` | extrato-extraorcamentario |
| `receitaArrecadacaoExtraOrigem.receitaExtraExercicio.receitaExtra.id` | extrato-extraorcamentario |
| `receitaArrecadacaoExtraOrigem.receitaExtraExercicio.receitaExtra.tipo` | extrato-extraorcamentario |
| `recursoVinculo.id` | extrato-extraorcamentario |
| `recursoVinculo.recurso.descricao` | extrato-extraorcamentario |
| `recursoVinculo.recurso.id` | extrato-extraorcamentario |
| `recursoVinculo.recurso.numero` | extrato-extraorcamentario |
| `recursoVinculo.recurso.superavitFinanceiro` | extrato-extraorcamentario |
| `recursoVinculo.valor` | extrato-extraorcamentario |
| `recursoVinculoOrigem.id` | extrato-extraorcamentario |
| `recursoVinculoOrigem.recurso.descricao` | extrato-extraorcamentario |
| `recursoVinculoOrigem.recurso.id` | extrato-extraorcamentario |
| `recursoVinculoOrigem.recurso.numero` | extrato-extraorcamentario |
| `recursoVinculoOrigem.recurso.superavitFinanceiro` | extrato-extraorcamentario |
| `recursoVinculoOrigem.valor` | extrato-extraorcamentario |

## Dados.contabilidade.v1.desmembramentoReceitaDeducaoRecurso

Usado em 1 exemplo(s): consulta-movimentacao-de-recursos-para-exclusao

| Campo | Visto em |
|---|---|
| `desmembramentoReceitaDeducao.desmembramentoReceita.entidade.nome` | consulta-movimentacao-de-recursos-para-exclusao |
| `desmembramentoReceitaDeducao.desmembramentoReceita.exercicio.ano` | consulta-movimentacao-de-recursos-para-exclusao |

## Dados.contabilidade.v1.desmembramentoReceitaRecurso

Usado em 1 exemplo(s): consulta-movimentacao-de-recursos-para-exclusao

| Campo | Visto em |
|---|---|
| `desmembramentoReceita.entidade.nome` | consulta-movimentacao-de-recursos-para-exclusao |
| `desmembramentoReceita.exercicio.ano` | consulta-movimentacao-de-recursos-para-exclusao |

## Dados.contabilidade.v1.despesaConsorcioPrestacaoContas

Usado em 3 exemplo(s): componente-rgf-anexo1-2026, indice-de-aplicacao-em-educacao-mde, relacao-de-prestacao-de-contas-de-consorcios

| Campo | Visto em |
|---|---|
| `competencia` | relacao-de-prestacao-de-contas-de-consorcios |
| `data` | relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.contrato.anoContratacao` | relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.contrato.contratacaoId` | relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.contrato.entidade.id` | componente-rgf-anexo1-2026, relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.contrato.entidade.nome` | relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.contrato.id` | relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.contrato.numeroContratacao` | relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.credor.id` | relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.credor.nome` | componente-rgf-anexo1-2026, indice-de-aplicacao-em-educacao-mde, relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.funcao.numero` | relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.natureza.configuracao.id` | relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.natureza.descricao` | componente-rgf-anexo1-2026 |
| `despesaConsorcio.natureza.marcadores` | componente-rgf-anexo1-2026 |
| `despesaConsorcio.natureza.numero` | componente-rgf-anexo1-2026, indice-de-aplicacao-em-educacao-mde, relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.numeroCadastro.numero` | componente-rgf-anexo1-2026, indice-de-aplicacao-em-educacao-mde |
| `despesaConsorcio.recurso.configuracao.id` | relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.recurso.descricao` | relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.recurso.marcadores` | componente-rgf-anexo1-2026 |
| `despesaConsorcio.recurso.numero` | componente-rgf-anexo1-2026, indice-de-aplicacao-em-educacao-mde, relacao-de-prestacao-de-contas-de-consorcios |
| `despesaConsorcio.recurso.superavitFinanceiro` | indice-de-aplicacao-em-educacao-mde |
| `despesaConsorcio.subfuncao.numero` | indice-de-aplicacao-em-educacao-mde, relacao-de-prestacao-de-contas-de-consorcios |
| `especificacao` | relacao-de-prestacao-de-contas-de-consorcios |
| `id` | indice-de-aplicacao-em-educacao-mde |
| `numeroCadastro.numero` | relacao-de-prestacao-de-contas-de-consorcios |
| `valorEmpenhado` | componente-rgf-anexo1-2026, indice-de-aplicacao-em-educacao-mde, relacao-de-prestacao-de-contas-de-consorcios |
| `valorLiquidado` | componente-rgf-anexo1-2026, indice-de-aplicacao-em-educacao-mde, relacao-de-prestacao-de-contas-de-consorcios |
| `valorPago` | componente-rgf-anexo1-2026, indice-de-aplicacao-em-educacao-mde, relacao-de-prestacao-de-contas-de-consorcios |

## Dados.contabilidade.v1.despesaOrcamentaria

Usado em 11 exemplo(s): anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa, componente-bth-contabil-utilitarios-auxiliar-cadastral, ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, indice-de-aplicacao-em-educacao-mde ...

| Campo | Visto em |
|---|---|
| `acao.descricao` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa (+4) |
| `acao.numero` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa (+4) |
| `entidade.id` | componente-bth-contabil-utilitarios-auxiliar-cadastral |
| `entidade.nome` | componente-bth-contabil-utilitarios-auxiliar-cadastral |
| `funcao.descricao` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa (+4) |
| `funcao.numero` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa (+4) |
| `id` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa (+7) |
| `loa.exercicio.ano` | componente-bth-contabil-utilitarios-auxiliar-cadastral |
| `loa.ppa.quadrienio.fim` | nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `loa.ppa.quadrienio.inicio` | nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `marcadores` | componente-bth-contabil-utilitarios-auxiliar-cadastral |
| `natureza.descricao` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa, ficha-orcamentaria-modelo-especifico (+1) |
| `natureza.id` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |
| `natureza.nivel` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |
| `natureza.numero` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa, ficha-orcamentaria-modelo-especifico (+2) |
| `numero` | balancete-da-despesa, componente-bth-contabil-utilitarios-auxiliar-cadastral, ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj |
| `organograma.descricao` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `organograma.numero` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `organograma.organogramaPai.descricao` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `organograma.organogramaPai.numero` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `programa.descricao` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa (+4) |
| `programa.numero` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa (+4) |
| `situacao` | componente-bth-contabil-utilitarios-auxiliar-cadastral |
| `subfuncao.descricao` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa (+4) |
| `subfuncao.numero` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa (+4) |
| `tipo` | componente-bth-contabil-utilitarios-auxiliar-cadastral |

## Dados.contabilidade.v1.despesasExtras

Usado em 20 exemplo(s): balancete-da-despesa, boletim-da-movimentacao-geral, extrato-da-receita, extrato-de-recursos, extrato-extraorcamentario, nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra, nota-de-despesa-extra-com-origem ...

| Campo | Visto em |
|---|---|
| `baixa.contaBancariaCredor.id.contaId` | extrato-da-receita |
| `baixa.contaBancariaEntidade.conta.digito` | relacao-de-pagamento-efetuado |
| `baixa.contaBancariaEntidade.conta.id` | relacao-de-pagamento-efetuado |
| `baixa.contaBancariaEntidade.conta.numero` | relacao-de-pagamento-efetuado |
| `baixa.contaBancariaEntidade.id` | boletim-da-movimentacao-geral, extrato-da-receita |
| `baixa.data` | relacao-de-despesa-extra, relacao-de-despesa-extra-emitida-liquidada-modelo-2, relacao-de-despesas-extra-emitidas-liquidada-ambiente, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj (+3) |
| `baixa.numeroDocumento` | relacao-de-despesa-extra-emitida-liquidada-modelo-2, relacao-de-despesas-extra-emitidas-liquidada-ambiente, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj, relacao-de-pagamento-efetuado (+2) |
| `baixa.transacaoFinanceiraExercicio.exercicio.ano` | relatorio-de-resumo-do-processo-rj |
| `camposAdicionais.padrao.ano_processo_desp` | nota-de-despesa-extra-pmr, nota-de-despesa-extra-rj, relatorio-de-resumo-do-processo-rj, versao-em-lote-nota-de-despesa-extra-rj |
| `camposAdicionais.padrao.processo_desp` | nota-de-despesa-extra-pmr, nota-de-despesa-extra-rj, relatorio-de-resumo-do-processo-rj, versao-em-lote-nota-de-despesa-extra-rj |
| `camposAdicionais.padrao.processo_despExt_SEI` | nota-de-despesa-extra-pmr, nota-de-despesa-extra-rj, versao-em-lote-nota-de-despesa-extra-rj |
| `credor.credorFisica.credor.nome` | relacao-de-despesa-extra |
| `credor.credorFisica.pessoaFisica.cpf` | relacao-de-despesa-extra |
| `credor.credorJuridica.credor.nome` | relacao-de-despesa-extra |
| `credor.credorJuridica.pessoaJuridica.cnpj` | relacao-de-despesa-extra, relacao-de-pagamento-efetuado |
| `credor.credorReinf.naturezaRendimento` | relacao-de-despesa-extra |
| `credor.id` | extrato-da-receita, relacao-de-despesa-extra, relacao-de-despesa-extra-emitida-liquidada-modelo-2, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj (+2) |
| `credor.nome` | relacao-de-despesa-extra, relacao-de-despesa-extra-emitida-liquidada-modelo-2, relacao-de-despesas-extra-emitidas-liquidada-ambiente, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj (+3) |
| `credor.tipo` | relacao-de-despesa-extra |
| `data` | boletim-da-movimentacao-geral, nota-de-anulacao-de-despesa-extra, pedro-c-buscando-despesas-extras-sem-origem, relacao-de-despesa-extra (+6) |
| `dataVencimento` | nota-de-anulacao-de-despesa-extra, relacao-de-despesa-extra-emitida-liquidada-modelo-2, relacao-de-despesas-extra-emitidas-liquidada-ambiente, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj (+2) |
| `entidade.id` | nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra, nota-de-despesa-extra-com-origem, nota-de-despesa-extra-modelo-2 (+9) |
| `entidade.nome` | nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra, nota-de-despesa-extra-com-origem, nota-de-despesa-extra-modelo-2 (+8) |
| `entidade.uf` | relacao-de-despesa-extra-emitida-liquidada-modelo-2, relacao-de-despesas-extra-emitidas-liquidada-ambiente, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj, relacao-de-pagamento-efetuado (+1) |
| `especificacao` | nota-de-anulacao-de-despesa-extra, relacao-de-despesa-extra, relacao-de-despesa-extra-emitida-liquidada-modelo-2, relacao-de-despesas-extra-emitidas-liquidada-ambiente (+4) |
| `exercicio.ano` | boletim-da-movimentacao-geral, nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra, nota-de-despesa-extra-com-origem (+11) |
| `id` | balancete-da-despesa, boletim-da-movimentacao-geral, extrato-da-receita, extrato-de-recursos (+9) |
| `numeroCadastro.numero` | boletim-da-movimentacao-geral, extrato-da-receita, extrato-de-recursos, pedro-c-buscando-despesas-extras-sem-origem (+7) |
| `paga` | boletim-da-movimentacao-geral, pedro-c-buscando-despesas-extras-sem-origem, relacao-de-despesa-extra, relacao-de-despesa-extra-emitida-liquidada-modelo-2 (+5) |
| `situacao` | nota-de-anulacao-de-despesa-extra, pedro-c-buscando-despesas-extras-sem-origem |
| `tipo` | nota-de-anulacao-de-despesa-extra, pedro-c-buscando-despesas-extras-sem-origem, relacao-de-despesa-extra-emitida-liquidada-modelo-2, relacao-de-despesas-extra-emitidas-liquidada-ambiente (+3) |
| `valor` | boletim-da-movimentacao-geral, nota-de-anulacao-de-despesa-extra, relacao-de-despesa-extra, relacao-de-despesa-extra-emitida-liquidada-modelo-2 (+5) |

## Dados.contabilidade.v1.despesasNaoPrevistas

Usado em 4 exemplo(s): anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa

| Campo | Visto em |
|---|---|
| `acao.descricao` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |
| `acao.numero` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |
| `funcao.descricao` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |
| `funcao.numero` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |
| `id` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |
| `natureza.descricao` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |
| `natureza.id` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |
| `natureza.nivel` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |
| `natureza.numero` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |
| `numero` | balancete-da-despesa |
| `programa.descricao` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |
| `programa.numero` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |
| `subfuncao.descricao` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |
| `subfuncao.numero` | anexo-08-demonstrativo-da-despesa-por-funcoes-subfuncoes-e-programas-conforme-o-vinculo-com-os, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa |

## Dados.contabilidade.v1.destinosDiarias

Usado em 11 exemplo(s): balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, dados-de-documentos-diarias, demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio, nota-de-diaria, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado ...

| Campo | Visto em |
|---|---|
| `atoConcessao.anoCriacao` | dados-de-documentos-diarias |
| `atoConcessao.numero` | dados-de-documentos-diarias |
| `dataPartida` | dados-de-documentos-diarias, demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio, nota-de-diaria (+5) |
| `dataRetorno` | dados-de-documentos-diarias, demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio, nota-de-diaria (+5) |
| `diaria.credor.nome` | demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio |
| `diaria.exercicio.ano` | pedro-c-checando-liquidacoes-do-sigfis |
| `diaria.finalidade` | demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio |
| `diaria.id` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, dados-de-documentos-diarias, demonstrativo-das-diarias-concedidas (+3) |
| `diaria.numeroCadastro.numero` | demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio, pedro-c-checando-liquidacoes-do-sigfis |
| `horaPartida` | nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj, versao-em-lote-nota-de-liquidacao-pmp |
| `horaRetorno` | nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj, versao-em-lote-nota-de-liquidacao-pmp |
| `id` | dados-de-documentos-diarias, demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio |
| `municipioDestino.nome` | dados-de-documentos-diarias, demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio, nota-de-diaria (+4) |
| `municipioDestino.uf` | nota-de-diaria, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj (+1) |
| `municipioOrigem.nome` | dados-de-documentos-diarias, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj (+1) |
| `municipioOrigem.uf` | nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj, versao-em-lote-nota-de-liquidacao-pmp |
| `natureza.atoConcessao.numero` | dados-de-documentos-diarias |
| `natureza.atoConcessao.tipo.classificacao` | dados-de-documentos-diarias |
| `natureza.descricao` | dados-de-documentos-diarias, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj (+1) |
| `quantidade` | dados-de-documentos-diarias, demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio, nota-de-diaria (+5) |
| `valor` | dados-de-documentos-diarias, nota-de-diaria, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado (+2) |
| `valorTotal` | dados-de-documentos-diarias, nota-de-diaria, pedro-c-checando-liquidacoes-do-sigfis |

## Dados.contabilidade.v1.devolucoesReceitas

Usado em 4 exemplo(s): extrato-da-receita, extrato-de-recursos, nota-de-devolucao-da-receita, relacao-de-pagamento-efetuado

| Campo | Visto em |
|---|---|
| `baixa.contaBancariaCredor.id.contaId` | extrato-da-receita |
| `baixa.contaBancariaEntidade.conta.digito` | relacao-de-pagamento-efetuado |
| `baixa.contaBancariaEntidade.conta.numero` | relacao-de-pagamento-efetuado |
| `baixa.contaBancariaEntidade.id` | extrato-da-receita |
| `baixa.numeroDocumento` | relacao-de-pagamento-efetuado |
| `credor.credorJuridica.pessoaJuridica.cnpj` | relacao-de-pagamento-efetuado |
| `credor.id` | extrato-da-receita |
| `credor.nome` | relacao-de-pagamento-efetuado |
| `data` | relacao-de-pagamento-efetuado |
| `entidade.cnpj` | nota-de-devolucao-da-receita |
| `entidade.id` | relacao-de-pagamento-efetuado |
| `entidade.nome` | nota-de-devolucao-da-receita, relacao-de-pagamento-efetuado |
| `exercicio.ano` | nota-de-devolucao-da-receita, relacao-de-pagamento-efetuado |
| `finalidade` | extrato-da-receita, extrato-de-recursos |
| `id` | extrato-da-receita, extrato-de-recursos, nota-de-devolucao-da-receita, relacao-de-pagamento-efetuado |
| `numeroCadastro.numero` | extrato-da-receita, extrato-de-recursos, relacao-de-pagamento-efetuado |
| `valor` | relacao-de-pagamento-efetuado |

## Dados.contabilidade.v1.diarias

Usado em 9 exemplo(s): balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, exportacao-de-diarias-para-folha-rj, nota-de-diaria, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj, pedro-c-checando-liquidacoes-do-sigfis ...

| Campo | Visto em |
|---|---|
| `camposAdicionais.padrao.matricula` | exportacao-de-diarias-para-folha-rj, pedro-c-checando-liquidacoes-do-sigfis |
| `credor.credorFisica.pessoaFisica.cpf` | exportacao-de-diarias-para-folha-rj, nota-de-diaria |
| `credor.credorJuridica.pessoaJuridica.cnpj` | nota-de-diaria |
| `credor.id` | exportacao-de-diarias-para-folha-rj |
| `credor.nome` | exportacao-de-diarias-para-folha-rj, nota-de-diaria, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado (+2) |
| `credor.tipo` | nota-de-diaria |
| `data` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, exportacao-de-diarias-para-folha-rj, nota-de-diaria (+4) |
| `entidade.id` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, exportacao-de-diarias-para-folha-rj, nota-de-diaria |
| `entidade.nome` | exportacao-de-diarias-para-folha-rj |
| `exercicio.ano` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, exportacao-de-diarias-para-folha-rj, nota-de-diaria (+4) |
| `finalidade` | exportacao-de-diarias-para-folha-rj, nota-de-diaria, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado (+3) |
| `id` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, exportacao-de-diarias-para-folha-rj, nota-de-diaria (+5) |
| `numeroCadastro.numero` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, exportacao-de-diarias-para-folha-rj, nota-de-diaria (+4) |
| `organograma.id` | exportacao-de-diarias-para-folha-rj |
| `organograma.numero` | exportacao-de-diarias-para-folha-rj |
| `valor` | exportacao-de-diarias-para-folha-rj, nota-de-diaria, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado (+2) |

## Dados.contabilidade.v1.distribuicoesSuperavitFinanceiro

Usado em 1 exemplo(s): balancete-dos-recursos

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.conta.agencia.digitoAgencia` | balancete-dos-recursos |
| `contaBancariaEntidade.conta.agencia.numeroAgencia` | balancete-dos-recursos |
| `contaBancariaEntidade.conta.digito` | balancete-dos-recursos |
| `contaBancariaEntidade.conta.numero` | balancete-dos-recursos |
| `contaBancariaEntidade.descricao` | balancete-dos-recursos |
| `contaBancariaEntidade.id` | balancete-dos-recursos |
| `entidade.id` | balancete-dos-recursos |
| `exercicio.ano` | balancete-dos-recursos |
| `id` | balancete-dos-recursos |
| `recurso.descricao` | balancete-dos-recursos |
| `recurso.id` | balancete-dos-recursos |
| `recurso.numero` | balancete-dos-recursos |
| `recurso.superavitFinanceiro` | balancete-dos-recursos |
| `valor` | balancete-dos-recursos |

## Dados.contabilidade.v1.dividas

Usado em 4 exemplo(s): anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, dados-de-contrato, relatorio-de-dividas-fundadas-e-precatorios, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio

| Campo | Visto em |
|---|---|
| `ato.anoCriacao` | relatorio-de-dividas-fundadas-e-precatorios |
| `ato.numero` | relatorio-de-dividas-fundadas-e-precatorios |
| `credor.credorFisica.pessoaFisica.cpf` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, dados-de-contrato |
| `credor.credorJuridica.pessoaJuridica.cnpj` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, dados-de-contrato |
| `credor.id` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx |
| `credor.nome` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, dados-de-contrato, relatorio-de-dividas-fundadas-e-precatorios |
| `credor.tipo` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, dados-de-contrato |
| `credorGarantidor.nome` | relatorio-de-dividas-fundadas-e-precatorios |
| `data` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, relatorio-de-dividas-fundadas-e-precatorios, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio |
| `entidade.id` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, relatorio-de-dividas-fundadas-e-precatorios |
| `entidade.nome` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, relatorio-de-dividas-fundadas-e-precatorios |
| `especificacao` | relatorio-de-dividas-fundadas-e-precatorios, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio |
| `exercicio.ano` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio |
| `id` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, dados-de-contrato, relatorio-de-dividas-fundadas-e-precatorios, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio |
| `numero` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, dados-de-contrato, relatorio-de-dividas-fundadas-e-precatorios, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio |
| `tipo.complemento` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx |
| `tipo.descricao` | relatorio-de-dividas-fundadas-e-precatorios |
| `tipo.tipo` | relatorio-de-dividas-fundadas-e-precatorios |
| `valor` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, relatorio-de-dividas-fundadas-e-precatorios, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio |

## Dados.contabilidade.v1.documentosPagamentos

Usado em 2 exemplo(s): despesas-em-aberto-por-data-de-vencimento, nota-de-ordem-de-pagamento-rj

| Campo | Visto em |
|---|---|
| `anoFinal` | despesas-em-aberto-por-data-de-vencimento |
| `contrato.anoContratacao` | despesas-em-aberto-por-data-de-vencimento |
| `contrato.id` | despesas-em-aberto-por-data-de-vencimento |
| `contrato.numeroContratacao` | despesas-em-aberto-por-data-de-vencimento |
| `documentoPagamento.documento.id` | despesas-em-aberto-por-data-de-vencimento |
| `documentoPagamento.valor` | despesas-em-aberto-por-data-de-vencimento |
| `documentoPagamento.valorBaixa` | despesas-em-aberto-por-data-de-vencimento |
| `exercicio.ano` | despesas-em-aberto-por-data-de-vencimento |
| `liquidacao.data` | despesas-em-aberto-por-data-de-vencimento |
| `liquidacao.empenho.exercicio.ano` | despesas-em-aberto-por-data-de-vencimento |
| `liquidacao.empenho.id` | despesas-em-aberto-por-data-de-vencimento |
| `liquidacao.empenho.numero` | despesas-em-aberto-por-data-de-vencimento |
| `liquidacao.id` | despesas-em-aberto-por-data-de-vencimento |
| `numero` | despesas-em-aberto-por-data-de-vencimento |
| `pacote.camposAdicionais.padrao.cpfResponsavel` | nota-de-ordem-de-pagamento-rj |
| `processoAdministrativo.anoProcesso` | despesas-em-aberto-por-data-de-vencimento |
| `processoAdministrativo.contrato.anoContratacao` | despesas-em-aberto-por-data-de-vencimento |
| `processoAdministrativo.contrato.anoSolicitacaoFornecimento` | despesas-em-aberto-por-data-de-vencimento |
| `processoAdministrativo.contrato.id` | despesas-em-aberto-por-data-de-vencimento |
| `processoAdministrativo.contrato.numeroContratacao` | despesas-em-aberto-por-data-de-vencimento |
| `processoAdministrativo.contrato.numeroSolicitacaoFornecimento` | despesas-em-aberto-por-data-de-vencimento |
| `processoAdministrativo.numeroProcesso` | despesas-em-aberto-por-data-de-vencimento |
| `recursoVinculo.recurso.descricao` | despesas-em-aberto-por-data-de-vencimento |
| `recursoVinculo.recurso.id` | despesas-em-aberto-por-data-de-vencimento |
| `recursoVinculo.recurso.numero` | despesas-em-aberto-por-data-de-vencimento |
| `retencaoVinculo.valor` | despesas-em-aberto-por-data-de-vencimento |

## Dados.contabilidade.v1.emails

Usado em 6 exemplo(s): nota-de-anulacao-de-empenho-sus, nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, put-generico-de-credores-falta-ajustes, versao-em-lote-nota-de-empenho-rj

| Campo | Visto em |
|---|---|
| `credor.id` | nota-de-anulacao-de-empenho-sus, nota-de-empenho-com-itens-sus |
| `credor.nome` | nota-de-anulacao-de-empenho-sus |
| `descricao` | nota-de-anulacao-de-empenho-sus, put-generico-de-credores-falta-ajustes |
| `email` | nota-de-anulacao-de-empenho-sus, nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio (+2) |
| `principal` | nota-de-anulacao-de-empenho-sus, nota-de-empenho-com-itens-sus, put-generico-de-credores-falta-ajustes |

## Dados.contabilidade.v1.emendas

Usado em 2 exemplo(s): execucao-da-despesa-de-emendas-parlamentares, execucao-da-receita-de-emendas-parlamentares

| Campo | Visto em |
|---|---|
| `exercicio.ano` | execucao-da-despesa-de-emendas-parlamentares, execucao-da-receita-de-emendas-parlamentares |
| `id` | execucao-da-despesa-de-emendas-parlamentares, execucao-da-receita-de-emendas-parlamentares |

## Dados.contabilidade.v1.emendasEntidades

Usado em 1 exemplo(s): execucao-da-receita-de-emendas-parlamentares

| Campo | Visto em |
|---|---|
| `emenda.id` | execucao-da-receita-de-emendas-parlamentares |
| `entidade.cnpj` | execucao-da-receita-de-emendas-parlamentares |
| `entidade.id` | execucao-da-receita-de-emendas-parlamentares |
| `entidade.nome` | execucao-da-receita-de-emendas-parlamentares |

## Dados.contabilidade.v1.emliquidacoesEmpenhos

Usado em 3 exemplo(s): movimentacao-de-empenhos-rj, nota-de-anulacao-de-em-liquidacao, nota-de-em-liquidacao

| Campo | Visto em |
|---|---|
| `data` | movimentacao-de-empenhos-rj, nota-de-anulacao-de-em-liquidacao, nota-de-em-liquidacao |
| `empenho.exercicio.ano` | movimentacao-de-empenhos-rj |
| `empenho.numeroCadastro.numero` | movimentacao-de-empenhos-rj |
| `entidade.id` | nota-de-anulacao-de-em-liquidacao, nota-de-em-liquidacao |
| `entidade.nome` | nota-de-anulacao-de-em-liquidacao, nota-de-em-liquidacao |
| `exercicio.ano` | movimentacao-de-empenhos-rj, nota-de-anulacao-de-em-liquidacao, nota-de-em-liquidacao |
| `id` | movimentacao-de-empenhos-rj, nota-de-anulacao-de-em-liquidacao, nota-de-em-liquidacao |
| `numeroCadastro.numero` | movimentacao-de-empenhos-rj, nota-de-anulacao-de-em-liquidacao, nota-de-em-liquidacao |
| `valor` | movimentacao-de-empenhos-rj, nota-de-anulacao-de-em-liquidacao, nota-de-em-liquidacao |

## Dados.contabilidade.v1.empenhoItem

Usado em 10 exemplo(s): nota-de-empenho-com-itens, nota-de-empenho-com-itens-pmp, nota-de-empenho-com-itens-pmr, nota-de-empenho-com-itens-rj, nota-de-empenho-com-itens-sus, nota-de-empenho-com-itens-v2-pmr, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio ...

| Campo | Visto em |
|---|---|
| `descricao` | nota-de-empenho-com-itens, nota-de-empenho-com-itens-pmp, nota-de-empenho-com-itens-pmr, nota-de-empenho-com-itens-rj (+6) |
| `empenho.entidade.nome` | nota-de-empenho-com-itens |
| `empenho.numero` | nota-de-empenho-com-itens |
| `especificacao` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `numero` | nota-de-empenho-com-itens, nota-de-empenho-com-itens-pmp, nota-de-empenho-com-itens-pmr, nota-de-empenho-com-itens-rj (+5) |
| `quantidade` | nota-de-empenho-com-itens, nota-de-empenho-com-itens-pmp, nota-de-empenho-com-itens-pmr, nota-de-empenho-com-itens-rj (+6) |
| `valorTotal` | nota-de-empenho-com-itens, nota-de-empenho-com-itens-pmp, nota-de-empenho-com-itens-pmr, nota-de-empenho-com-itens-rj (+6) |
| `valorUnitario` | nota-de-empenho-com-itens, nota-de-empenho-com-itens-pmp, nota-de-empenho-com-itens-pmr, nota-de-empenho-com-itens-rj (+6) |

## Dados.contabilidade.v1.empenhos

Usado em 56 exemplo(s): 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sc, 2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sc, 3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sc, balancete-da-despesa, conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, dados-de-empenhos, execucao-da-despesa-de-emendas-parlamentares, execucao-da-receita-de-emendas-parlamentares ...

| Campo | Visto em |
|---|---|
| `anoFinal` | liquidacoes-em-aberto-por-data-de-vencimento |
| `camposAdicionais.padrao.ano_processo_desp` | historico-de-empenhos-modelo-resumido-rj, prestacao-de-contas-de-adiantamentos-rj, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj, relacao-de-empenhos-instrumento-ato-juridico (+5) |
| `camposAdicionais.padrao.codigoTipoAtoJuridico` | relacao-de-empenhos-instrumento-ato-juridico |
| `camposAdicionais.padrao.codigoTipoInstrumentoPrev` | relacao-de-empenhos-instrumento-ato-juridico |
| `camposAdicionais.padrao.dataVencEmpenho` | nota-de-empenho-com-no-da-despesa |
| `camposAdicionais.padrao.justAtoJuridico` | relacao-de-empenhos-instrumento-ato-juridico |
| `camposAdicionais.padrao.justInstrumentoPrevio` | relacao-de-empenhos-instrumento-ato-juridico |
| `camposAdicionais.padrao.numeroAtoJuridicoTCE` | relacao-de-empenhos-instrumento-ato-juridico |
| `camposAdicionais.padrao.numeroInstrumentoPrevTCE` | relacao-de-empenhos-instrumento-ato-juridico |
| `camposAdicionais.padrao.processo_desp` | historico-de-empenhos-modelo-resumido-rj, prestacao-de-contas-de-adiantamentos-rj, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj, relacao-de-empenhos-instrumento-ato-juridico (+5) |
| `camposAdicionais.padrao.processo_desp_SEI` | relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj, relacao-de-empenhos-rj, relacao-de-empenhos-rj-apenas-valores-negativos |
| `camposAdicionais.padrao.tipo_justif_contrato` | relacao-de-empenhos-instrumento-ato-juridico |
| `camposAdicionais.padrao.tipo_justif_licitacao` | relacao-de-empenhos-instrumento-ato-juridico |
| `contaBancariaCredor.conta.agencia.digitoAgencia` | nota-de-empenho-folha-de-pagamento |
| `contaBancariaCredor.conta.agencia.numeroAgencia` | nota-de-empenho-folha-de-pagamento |
| `contaBancariaCredor.conta.banco.nome` | nota-de-empenho-folha-de-pagamento |
| `contaBancariaCredor.conta.banco.numeroBanco` | nota-de-empenho-folha-de-pagamento |
| `contaBancariaCredor.conta.digito` | nota-de-empenho-folha-de-pagamento |
| `contaBancariaCredor.conta.numero` | nota-de-empenho-folha-de-pagamento |
| `contrato.anoContratacao` | liquidacoes-em-aberto-por-data-de-vencimento, relacao-da-situacao-da-despesa-e-extrato-do-credor, relacao-de-empenhos-rj, relacao-de-empenhos-rj-apenas-valores-negativos |
| `contrato.id` | liquidacoes-em-aberto-por-data-de-vencimento |
| `contrato.numeroContratacao` | liquidacoes-em-aberto-por-data-de-vencimento, relacao-da-situacao-da-despesa-e-extrato-do-credor, relacao-de-empenhos-rj, relacao-de-empenhos-rj-apenas-valores-negativos |
| `contrato.numeroSolicitacaoFornecimento` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `credor.credorFisica.pessoaFisica.cpf` | nota-de-empenho-folha-de-pagamento |
| `credor.credorFisica.pessoaFisica.rg` | nota-de-empenho-folha-de-pagamento |
| `credor.credorJuridica.pessoaJuridica.cnpj` | nota-de-empenho-folha-de-pagamento |
| `credor.credorJuridica.responsavel.enderecoPrincipal.bairro.nome` | nota-de-empenho-folha-de-pagamento |
| `credor.credorJuridica.responsavel.enderecoPrincipal.descricao` | nota-de-empenho-folha-de-pagamento |
| `credor.credorJuridica.responsavel.enderecoPrincipal.logradouro.cep` | nota-de-empenho-folha-de-pagamento |
| `credor.credorJuridica.responsavel.enderecoPrincipal.logradouro.nome` | nota-de-empenho-folha-de-pagamento |
| `credor.credorJuridica.responsavel.enderecoPrincipal.municipio.nome` | nota-de-empenho-folha-de-pagamento |
| `credor.credorJuridica.responsavel.enderecoPrincipal.municipio.uf` | nota-de-empenho-folha-de-pagamento |
| `credor.credorJuridica.responsavel.enderecoPrincipal.principal` | nota-de-empenho-folha-de-pagamento |
| `credor.credorJuridica.responsavel.telefonePrincipal.descricao` | nota-de-empenho-folha-de-pagamento |
| `credor.credorJuridica.responsavel.telefonePrincipal.numero` | nota-de-empenho-folha-de-pagamento |
| `credor.id` | dados-de-empenhos, nota-de-empenho-folha-de-pagamento, relacao-da-situacao-da-despesa-e-extrato-do-credor, relacao-de-pagamentos-efetuados-rj |
| `credor.nome` | dados-de-empenhos, ficha-orcamentaria-modelo-especifico, movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento (+4) |
| `credor.tipo` | nota-de-empenho-folha-de-pagamento |
| `data` | dados-de-empenhos, execucao-da-despesa-de-emendas-parlamentares, extrato-das-prestacoes-de-contas, ficha-orcamentaria-modelo-especifico (+12) |
| `dataProcesso` | gerararqempenho |
| `despesa.acao.descricao` | nota-de-empenho-folha-de-pagamento |
| `despesa.acao.id` | relacao-de-pagamentos-efetuados-rj |
| `despesa.acao.numero` | nota-de-empenho-folha-de-pagamento |
| `despesa.funcao.descricao` | nota-de-empenho-folha-de-pagamento |
| `despesa.funcao.numero` | nota-de-empenho-folha-de-pagamento |
| `despesa.id` | relacao-de-liquidacao-emitida, situacao-da-despesa-rj |
| `despesa.natureza.descricao` | movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento |
| `despesa.natureza.id` | nota-de-empenho-folha-de-pagamento |
| `despesa.natureza.naturezaDespesaPai.descricao` | movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento |
| `despesa.natureza.naturezaDespesaPai.id` | nota-de-empenho-folha-de-pagamento |
| `despesa.natureza.naturezaDespesaPai.naturezaDespesaPai.descricao` | nota-de-empenho-folha-de-pagamento |
| `despesa.natureza.naturezaDespesaPai.naturezaDespesaPai.id` | nota-de-empenho-folha-de-pagamento |
| `despesa.natureza.naturezaDespesaPai.naturezaDespesaPai.numero` | nota-de-empenho-folha-de-pagamento |
| `despesa.natureza.naturezaDespesaPai.numero` | movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento |
| `despesa.natureza.numero` | movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento, relacao-de-empenhos-instrumento-ato-juridico, relacao-de-pagamentos-efetuados-rj |
| `despesa.numero` | movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento, relacao-de-liquidacao-emitida |
| `despesa.organograma.descricao` | movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento |
| `despesa.organograma.id` | nota-de-empenho-folha-de-pagamento |
| `despesa.organograma.numero` | movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento, relacao-de-pagamentos-efetuados-rj |
| `despesa.organograma.organogramaPai.descricao` | movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento |
| `despesa.organograma.organogramaPai.id` | nota-de-empenho-folha-de-pagamento |
| `despesa.organograma.organogramaPai.numero` | movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento |
| `despesa.organograma.organogramaPai.organogramaPai.descricao` | nota-de-empenho-folha-de-pagamento |
| `despesa.organograma.organogramaPai.organogramaPai.id` | nota-de-empenho-folha-de-pagamento |
| `despesa.organograma.organogramaPai.organogramaPai.numero` | nota-de-empenho-folha-de-pagamento |
| `despesa.parametroOrcamentario.configOrganograma.id` | nota-de-empenho-folha-de-pagamento |
| `despesa.parametroOrcamentario.configRecurso.descricao` | nota-de-empenho-folha-de-pagamento |
| `despesa.parametroOrcamentario.configRecurso.id` | nota-de-empenho-folha-de-pagamento |
| `despesa.programa.descricao` | nota-de-empenho-folha-de-pagamento |
| `despesa.programa.numero` | nota-de-empenho-folha-de-pagamento |
| `despesa.subfuncao.descricao` | nota-de-empenho-folha-de-pagamento |
| `despesa.subfuncao.numero` | nota-de-empenho-folha-de-pagamento |
| `despesaLancada` | relacao-de-empenho |
| `diaria.credor.id` | relacao-de-pagamentos-efetuados-rj |
| `diaria.credor.nome` | relacao-de-pagamentos-efetuados-rj |
| `divida.credor.id` | relacao-de-pagamentos-efetuados-rj |
| `divida.credor.nome` | relacao-de-pagamentos-efetuados-rj |
| `entidade.cnpj` | execucao-da-receita-de-emendas-parlamentares |
| `entidade.id` | 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sc, 2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sc, 3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sc, execucao-da-receita-de-emendas-parlamentares (+23) |
| `entidade.nome` | execucao-da-receita-de-emendas-parlamentares, extrato-das-prestacoes-de-contas, nota-de-empenho, nota-de-empenho-com-itens (+16) |
| `especificacao` | extrato-da-despesa, extrato-das-prestacoes-de-contas, movimentacao-de-empenhos-rj, nota-de-liquidacao-com-descontos (+7) |
| `estadoCadastro.estado` | extrato-da-despesa |
| `exercicio.ano` | 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sc, 2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sc, 3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sc, balancete-da-despesa (+23) |
| `formaContratacao.fundamentacaoLegal.artigo` | gerararqempenho |
| `formaContratacao.fundamentacaoLegal.inciso` | gerararqempenho |
| `formaContratacao.fundamentacaoLegal.lei` | gerararqempenho |
| `id` | dados-de-empenhos, execucao-da-despesa-de-emendas-parlamentares, execucao-da-receita-de-emendas-parlamentares, extrato-da-despesa (+22) |
| `identificador` | extrato-das-prestacoes-de-contas, movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento, nota-de-liquidacao-com-descontos (+8) |
| `liquidacao.data` | liquidacoes-em-aberto-por-data-de-vencimento |
| `liquidacao.empenho.exercicio.ano` | liquidacoes-em-aberto-por-data-de-vencimento |
| `liquidacao.empenho.id` | liquidacoes-em-aberto-por-data-de-vencimento |
| `liquidacao.empenho.numero` | liquidacoes-em-aberto-por-data-de-vencimento |
| `liquidacao.id` | liquidacoes-em-aberto-por-data-de-vencimento |
| `lotesMarcadores` | balancete-da-despesa |
| `marcadores` | balancete-da-despesa |
| `natureza.descricao` | balancete-da-despesa, movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento |
| `natureza.id` | balancete-da-despesa |
| `natureza.numero` | balancete-da-despesa, movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento, relacao-de-despesas-a-pagar-por-ordem-cronologica (+1) |
| `numero` | liquidacoes-em-aberto-por-data-de-vencimento, nota-de-empenho-folha-de-pagamento, prestacao-de-contas-de-adiantamentos-rj, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj (+1) |
| `numeroCadastro.numero` | 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sc, 2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sc, 3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sc, dados-de-empenhos (+18) |
| `parametroExercicio.exercicio` | gerararqempenho |
| `precatorio.credor.id` | relacao-de-pagamentos-efetuados-rj |
| `precatorio.credor.nome` | relacao-de-pagamentos-efetuados-rj |
| `processoAdministrativo.anoContratacao` | ordem-de-pagamento-de-empenho, relacao-de-liquidacao-emitida |
| `processoAdministrativo.anoProcesso` | liquidacoes-em-aberto-por-data-de-vencimento, ordem-de-pagamento-de-empenho, relacao-da-situacao-da-despesa-e-extrato-do-credor, relacao-de-liquidacao-emitida (+1) |
| `processoAdministrativo.contrato.alteracaoContratual.sequencial` | ordem-de-pagamento-de-empenho |
| `processoAdministrativo.contrato.anoContratacao` | liquidacoes-em-aberto-por-data-de-vencimento, ordem-de-pagamento-de-empenho, relacao-da-situacao-da-despesa-e-extrato-do-credor, relacao-de-empenhos-rj (+2) |
| `processoAdministrativo.contrato.anoSolicitacaoFornecimento` | liquidacoes-em-aberto-por-data-de-vencimento, relacao-de-liquidacao-emitida |
| `processoAdministrativo.contrato.id` | liquidacoes-em-aberto-por-data-de-vencimento |
| `processoAdministrativo.contrato.numeroContratacao` | liquidacoes-em-aberto-por-data-de-vencimento, ordem-de-pagamento-de-empenho, relacao-da-situacao-da-despesa-e-extrato-do-credor, relacao-de-empenhos-rj (+2) |
| `processoAdministrativo.contrato.numeroSolicitacaoFornecimento` | liquidacoes-em-aberto-por-data-de-vencimento, ordem-de-pagamento-de-empenho, relacao-da-situacao-da-despesa-e-extrato-do-credor, relacao-de-liquidacao-emitida |
| `processoAdministrativo.formaContratacao` | ordem-de-pagamento-de-empenho |
| `processoAdministrativo.modalidade` | ordem-de-pagamento-de-empenho, relacao-da-situacao-da-despesa-e-extrato-do-credor, relacao-de-liquidacao-emitida |
| `processoAdministrativo.numeroContratacao` | ordem-de-pagamento-de-empenho, relacao-de-liquidacao-emitida |
| `processoAdministrativo.numeroContratacaoConversao` | ordem-de-pagamento-de-empenho |
| `processoAdministrativo.numeroProcesso` | liquidacoes-em-aberto-por-data-de-vencimento, ordem-de-pagamento-de-empenho, relacao-da-situacao-da-despesa-e-extrato-do-credor, relacao-de-liquidacao-emitida (+1) |
| `recursoVinculo.recurso.descricao` | balancete-da-despesa, liquidacoes-em-aberto-por-data-de-vencimento, movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento (+2) |
| `recursoVinculo.recurso.id` | balancete-da-despesa, execucao-da-despesa-de-emendas-parlamentares, liquidacoes-em-aberto-por-data-de-vencimento, nota-de-empenho-folha-de-pagamento (+3) |
| `recursoVinculo.recurso.numero` | 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sc, 2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-2-sc, 3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-3-sc, balancete-da-despesa (+7) |
| `recursoVinculo.recurso.superavitFinanceiro` | balancete-da-despesa, relacao-de-despesas-a-pagar-por-ordem-cronologica |
| `recursoVinculo.recurso.tipo` | relacao-de-liquidacao-emitida |
| `recursoVinculoDetalhamento.id` | relacao-de-liquidacao-emitida |
| `recursoVinculoDetalhamento.recurso.descricao` | balancete-da-despesa |
| `recursoVinculoDetalhamento.recurso.id` | balancete-da-despesa, execucao-da-despesa-de-emendas-parlamentares, relacao-de-liquidacao-emitida |
| `recursoVinculoDetalhamento.recurso.marcadores` | balancete-da-despesa |
| `recursoVinculoDetalhamento.recurso.numero` | balancete-da-despesa, execucao-da-despesa-de-emendas-parlamentares, relacao-de-liquidacao-emitida |
| `recursoVinculoDetalhamento.recurso.superavitFinanceiro` | balancete-da-despesa |
| `retencaoVinculo.valor` | liquidacoes-em-aberto-por-data-de-vencimento |
| `tipo` | extrato-das-prestacoes-de-contas, movimentacao-de-empenhos-rj, nota-de-empenho-folha-de-pagamento, nota-de-liquidacao-com-descontos (+4) |
| `valor` | conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, dados-de-empenhos, execucao-da-despesa-de-emendas-parlamentares, extrato-das-prestacoes-de-contas (+13) |

## Dados.contabilidade.v1.empenhosIdentificadoresAdiantamentos

Usado em 2 exemplo(s): relacao-dos-adiantamentos-concedidos, relacao-dos-adiantamentos-concedidos-dev

| Campo | Visto em |
|---|---|
| `credor.nome` | relacao-dos-adiantamentos-concedidos, relacao-dos-adiantamentos-concedidos-dev |
| `data` | relacao-dos-adiantamentos-concedidos, relacao-dos-adiantamentos-concedidos-dev |
| `numeroCadastro.numero` | relacao-dos-adiantamentos-concedidos, relacao-dos-adiantamentos-concedidos-dev |
| `valor` | relacao-dos-adiantamentos-concedidos, relacao-dos-adiantamentos-concedidos-dev |

## Dados.contabilidade.v1.encerramentoPeriodo

Usado em 3 exemplo(s): componente-util-sigfis-funcoes-2026, gerar-arquivo-siconfi-msc-2022, relacao-de-periodos-encerrados-das-entidades-rj

| Campo | Visto em |
|---|---|
| `configuracao.descricao` | componente-util-sigfis-funcoes-2026 |
| `configuracao.id` | componente-util-sigfis-funcoes-2026 |
| `data` | componente-util-sigfis-funcoes-2026, gerar-arquivo-siconfi-msc-2022, relacao-de-periodos-encerrados-das-entidades-rj |
| `entidade.id` | gerar-arquivo-siconfi-msc-2022 |
| `exercicio.ano` | componente-util-sigfis-funcoes-2026, gerar-arquivo-siconfi-msc-2022 |
| `id` | gerar-arquivo-siconfi-msc-2022 |
| `status` | componente-util-sigfis-funcoes-2026, gerar-arquivo-siconfi-msc-2022 |

## Dados.contabilidade.v1.enderecos

Usado em 54 exemplo(s): extrato-das-prestacoes-de-contas, nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra, nota-de-anulacao-de-em-liquidacao, nota-de-anulacao-de-empenho, nota-de-anulacao-de-empenho-rj, nota-de-anulacao-de-empenho-sus ...

| Campo | Visto em |
|---|---|
| `bairro.nome` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra, nota-de-anulacao-de-pagamento (+19) |
| `cep` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra, nota-de-anulacao-de-pagamento (+9) |
| `credor.id` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra, nota-de-anulacao-de-pagamento (+15) |
| `credor.nome` | recibo-de-retencao-de-imposto |
| `estado.pais.nome` | pedro-c-checando-liquidacoes-do-sigfis |
| `id` | nota-de-devolucao-da-receita, prestacao-de-contas-de-adiantamentos-rj |
| `logradouro.cep` | extrato-das-prestacoes-de-contas, nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra (+42) |
| `logradouro.nome` | extrato-das-prestacoes-de-contas, nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra (+49) |
| `logradouro.tipo.abreviatura` | nota-de-empenho-folha-de-pagamento |
| `logradouro.tipo.descricao` | nota-de-devolucao-da-receita, recibo-de-retencao-de-imposto |
| `municipio.estado.nome` | extrato-das-prestacoes-de-contas, nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra (+42) |
| `municipio.estado.uf` | extrato-das-prestacoes-de-contas, nota-de-anulacao-de-em-liquidacao, nota-de-anulacao-de-empenho, nota-de-anulacao-de-empenho-rj (+35) |
| `municipio.nome` | extrato-das-prestacoes-de-contas, nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra (+49) |
| `municipio.uf` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra, nota-de-anulacao-de-pagamento (+10) |
| `numero` | extrato-das-prestacoes-de-contas, nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra (+49) |
| `principal` | nota-de-devolucao-da-receita |
| `responsavel.id` | recibo-de-retencao-de-imposto |
| `responsavel.nome` | recibo-de-retencao-de-imposto |

## Dados.contabilidade.v1.entidades

Usado em 186 exemplo(s): 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sc, 2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2024-parte-2-sc, 3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2024-parte-3-sc, anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas-relatorio, anexo-02-recursos-recebidos-transferencias-constitucionais, anexo-02-recursos-recebidos-transferencias-voluntarias ...

| Campo | Visto em |
|---|---|
| `camposAdicionais.padrao.dataEnvio_PagEmpConsigRet` | componente-util-sigfis-arquivos-2026, sigfis-relacao-de-pagamentos-consignacao-e-retencao |
| `camposAdicionais.padrao.unidade_tce` | pca-municipal-modelo-36, pca-municipal-modelo-37, pca-municipal-modelo-38, sigfis-confere-regularizacao-de-conciliacao-bancaria |
| `cnpj` | dados-de-convenio, excluir-comprovantes-com-valor-diferente-das-nfs-e-originadas-do-monitor-df-e, inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `codigoNatureza` | cidades-gerar-arquivos-de-abertura, cidades-gerar-arquivos-mensais, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, gerar-arquivo-siconfi-rgf-2022 (+2) |
| `databaseId` | componente-util-sigfis-funcoes-2026, gerar-arquivo-siconfi-msc-2019, gerar-arquivo-siconfi-msc-2020, gerar-arquivo-siconfi-msc-2021 |
| `id` | 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sc, 2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2024-parte-2-sc, 3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2024-parte-3-sc, anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas (+124) |
| `nome` | 1-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2023-parte-1-sc, anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-02-recursos-recebidos-transferencias-voluntarias, anexo-03-instrumentos-celebrados-recursos-repassados (+42) |
| `uf` | 2-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2024-parte-2-sc, 3-inscricao-de-saldos-iniciais-remanescentes-do-exercicio-anterior-2024-parte-3-sc, anexo-02-recursos-recebidos-transferencias-constitucionais, anexo-12-balanco-orcamentario-relatorio (+54) |

## Dados.contabilidade.v1.entidadesDetalhamento

Usado em 1 exemplo(s): lista-das-entidades-do-contabil-no-municipio

| Campo | Visto em |
|---|---|
| `entidade.cnpj` | lista-das-entidades-do-contabil-no-municipio |
| `entidade.descricaoNatureza` | lista-das-entidades-do-contabil-no-municipio |
| `entidade.id` | lista-das-entidades-do-contabil-no-municipio |
| `entidade.nome` | lista-das-entidades-do-contabil-no-municipio |
| `entidade.uf` | lista-das-entidades-do-contabil-no-municipio |

## Dados.contabilidade.v1.eventoFolha

Usado em 1 exemplo(s): relacao-de-configuracoes-da-integracao-folha-x-contabil

| Campo | Visto em |
|---|---|
| `deduzValorBruto` | relacao-de-configuracoes-da-integracao-folha-x-contabil |
| `descricao` | relacao-de-configuracoes-da-integracao-folha-x-contabil |
| `id` | relacao-de-configuracoes-da-integracao-folha-x-contabil |
| `numero` | relacao-de-configuracoes-da-integracao-folha-x-contabil |
| `organizador.descricao` | relacao-de-configuracoes-da-integracao-folha-x-contabil |
| `pagamentoExtraAntecipado` | relacao-de-configuracoes-da-integracao-folha-x-contabil |
| `tipo` | relacao-de-configuracoes-da-integracao-folha-x-contabil |
| `valorDeduzidoEncargos` | relacao-de-configuracoes-da-integracao-folha-x-contabil |

## Dados.contabilidade.v1.eventoFolhaOrganizadores

Usado em 1 exemplo(s): relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio

| Campo | Visto em |
|---|---|
| `eventoFolha.deduzValorBruto` | relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `eventoFolha.descricao` | relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `eventoFolha.id` | relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `eventoFolha.numero` | relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `eventoFolha.pagamentoExtraAntecipado` | relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `eventoFolha.tipo` | relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `eventoFolha.valorDeduzidoEncargos` | relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `organizador.descricao` | relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `organizador.id` | relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |

## Dados.contabilidade.v1.eventoOrganogramaRelacionamentoRetencaoEventoFolha

Usado em 2 exemplo(s): relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio

| Campo | Visto em |
|---|---|
| `evento.descricao` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `evento.id` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `evento.numero` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `exercicio.ano` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `id` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `organizador.descricao` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `organizador.id` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `organograma.descricao` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `organograma.id` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `organograma.numero` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.retencaoExercicio.retencao.descricao` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.retencaoExercicio.retencao.id` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.retencaoExercicio.retencao.tipo` | relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |

## Dados.contabilidade.v1.extratoRecursos

Usado em 6 exemplo(s): anexo-13-balanco-financeiro-relatorio, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio, extrato-da-receita, extrato-extraorcamentario, relacao-de-pagamento-efetuado, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.id` | extrato-da-receita, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `data` | anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio, extrato-extraorcamentario, relacao-de-pagamento-efetuado, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `enquadramento` | anexo-13-balanco-financeiro-relatorio, relacao-de-pagamento-efetuado |
| `fator` | relacao-de-pagamento-efetuado, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `idRegistro` | anexo-13-balanco-financeiro-relatorio, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio, extrato-da-receita, extrato-extraorcamentario (+2) |
| `mesmoRecursoEmpenho` | vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `naturezaReceita.numero` | relacao-de-pagamento-efetuado |
| `receitaExtraExercicio.id` | extrato-extraorcamentario |
| `receitaExtraExercicio.receitaExtra.descricao` | extrato-extraorcamentario |
| `receitaExtraExercicio.receitaExtra.id` | extrato-extraorcamentario |
| `receitaOrcamentaria.id` | vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `recurso.descricao` | extrato-extraorcamentario |
| `recurso.id` | extrato-extraorcamentario, relacao-de-pagamento-efetuado |
| `recurso.numero` | extrato-da-receita, extrato-extraorcamentario, relacao-de-pagamento-efetuado |
| `recurso.superavitFinanceiro` | extrato-extraorcamentario |
| `retencaoExercicio.id` | vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `retencaoExercicio.retencao.descricao` | extrato-extraorcamentario |
| `retencaoExercicio.retencao.id` | extrato-extraorcamentario |
| `retencaoExercicio.retencao.pagamentoAntecipado` | extrato-extraorcamentario |
| `tipoRegistroConsolidacao` | vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `tipoRegistroDetalhamento` | anexo-13-balanco-financeiro-relatorio, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio, extrato-extraorcamentario, relacao-de-pagamento-efetuado (+1) |
| `tipoTransacaoFinanceira` | anexo-13-balanco-financeiro-relatorio, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |
| `valor` | anexo-13-balanco-financeiro-relatorio, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio, extrato-da-receita, extrato-extraorcamentario (+2) |

## Dados.contabilidade.v1.fase

Usado em 3 exemplo(s): conta-correntes-saldos-iniciais-siconfi-2022-sc, conta-correntes-saldos-iniciais-siconfi-2023-sc, conta-correntes-saldos-iniciais-siconfi-2024-sc

| Campo | Visto em |
|---|---|
| `id` | conta-correntes-saldos-iniciais-siconfi-2022-sc, conta-correntes-saldos-iniciais-siconfi-2023-sc, conta-correntes-saldos-iniciais-siconfi-2024-sc |

## Dados.contabilidade.v1.fonteAdicionalAnexoFluxoDeCaixa

Usado em 2 exemplo(s): anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio

| Campo | Visto em |
|---|---|
| `chave` | anexo-18-demonstracao-dos-fluxos-de-caixa |
| `entidade` | anexo-18-demonstracao-dos-fluxos-de-caixa |
| `exercicio` | anexo-18-demonstracao-dos-fluxos-de-caixa |
| `linha` | anexo-18-demonstracao-dos-fluxos-de-caixa |
| `mes` | anexo-18-demonstracao-dos-fluxos-de-caixa |
| `valor` | anexo-18-demonstracao-dos-fluxos-de-caixa |

## Dados.contabilidade.v1.fonteAdicionalPlanosContasAlteracoes

Usado em 1 exemplo(s): replicar-plano-de-contas-2020-sc

| Campo | Visto em |
|---|---|
| `acao` | replicar-plano-de-contas-2020-sc |
| `descricao` | replicar-plano-de-contas-2020-sc |
| `funcao` | replicar-plano-de-contas-2020-sc |
| `mascara` | replicar-plano-de-contas-2020-sc |
| `tipo` | replicar-plano-de-contas-2020-sc |

## Dados.contabilidade.v1.fonteAnexoDemonstracaoVariacoesPatrimoniaisDVP

Usado em 2 exemplo(s): anexo-15-demonstrativo-das-variacoes-patrimoniais, anexo-15-demonstrativo-das-variacoes-patrimoniais-relatorio

| Campo | Visto em |
|---|---|
| `entidade` | anexo-15-demonstrativo-das-variacoes-patrimoniais, anexo-15-demonstrativo-das-variacoes-patrimoniais-relatorio |
| `exercicio` | anexo-15-demonstrativo-das-variacoes-patrimoniais, anexo-15-demonstrativo-das-variacoes-patrimoniais-relatorio |
| `intraOFSS` | anexo-15-demonstrativo-das-variacoes-patrimoniais, anexo-15-demonstrativo-das-variacoes-patrimoniais-relatorio |
| `linha` | anexo-15-demonstrativo-das-variacoes-patrimoniais, anexo-15-demonstrativo-das-variacoes-patrimoniais-relatorio |
| `mascaraReduzido` | anexo-15-demonstrativo-das-variacoes-patrimoniais, anexo-15-demonstrativo-das-variacoes-patrimoniais-relatorio |
| `mes` | anexo-15-demonstrativo-das-variacoes-patrimoniais, anexo-15-demonstrativo-das-variacoes-patrimoniais-relatorio |
| `valor` | anexo-15-demonstrativo-das-variacoes-patrimoniais, anexo-15-demonstrativo-das-variacoes-patrimoniais-relatorio |

## Dados.contabilidade.v1.fonteDadosBalancoFinanceiroAnoAnterior

Usado em 4 exemplo(s): anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj

| Campo | Visto em |
|---|---|
| `chave` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj |
| `entidade` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj |
| `exercicio` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj |
| `linha` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj |
| `mes` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj |
| `quadro` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj |
| `tipoRecurso` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj |
| `valor` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj |

## Dados.contabilidade.v1.fonteDadosBalancoPatrimonialAnoAnterior

Usado em 3 exemplo(s): anexo-13-balanco-financeiro-2018, anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio

| Campo | Visto em |
|---|---|
| `chave` | anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio |
| `entidade` | anexo-13-balanco-financeiro-2018, anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio |
| `exercicio` | anexo-13-balanco-financeiro-2018, anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio |
| `intraOfss` | anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio |
| `linha` | anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio |
| `mes` | anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio |
| `valor` | anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio |

## Dados.contabilidade.v1.fonteDadosDespesasRestosDesktopCSV

Usado em 2 exemplo(s): buscar-dados-de-despesas-do-desktop-x-cloud-fonte-csv, importacao-fonte-adicional-tema-fontedadosdespesasrestosdesktopcsv-sigein

| Campo | Visto em |
|---|---|
| `anoExercicioDespesa` | buscar-dados-de-despesas-do-desktop-x-cloud-fonte-csv, importacao-fonte-adicional-tema-fontedadosdespesasrestosdesktopcsv-sigein |
| `idDespesaDesktop` | buscar-dados-de-despesas-do-desktop-x-cloud-fonte-csv, importacao-fonte-adicional-tema-fontedadosdespesasrestosdesktopcsv-sigein |
| `idDespesaOrcamentariaCloud` | importacao-fonte-adicional-tema-fontedadosdespesasrestosdesktopcsv-sigein |
| `idEntidadeCloud` | buscar-dados-de-despesas-do-desktop-x-cloud-fonte-csv, importacao-fonte-adicional-tema-fontedadosdespesasrestosdesktopcsv-sigein |
| `idEntidadeDesktop` | buscar-dados-de-despesas-do-desktop-x-cloud-fonte-csv, importacao-fonte-adicional-tema-fontedadosdespesasrestosdesktopcsv-sigein |
| `idRecursoDespesaCloud` | importacao-fonte-adicional-tema-fontedadosdespesasrestosdesktopcsv-sigein |

## Dados.contabilidade.v1.fonteLrfRgfAnexoPessoalAnteriores

Usado em 1 exemplo(s): componente-rgf-anexo1-2026

| Campo | Visto em |
|---|---|
| `chave` | componente-rgf-anexo1-2026 |
| `entidade` | componente-rgf-anexo1-2026 |
| `exercicio` | componente-rgf-anexo1-2026 |
| `linha` | componente-rgf-anexo1-2026 |
| `mes` | componente-rgf-anexo1-2026 |
| `valor` | componente-rgf-anexo1-2026 |

## Dados.contabilidade.v1.fonteLrfRreoAnexoRclAnterioresAtualizada

Usado em 1 exemplo(s): componente-rreo-anexo3-2026

| Campo | Visto em |
|---|---|
| `chave` | componente-rreo-anexo3-2026 |
| `entidade` | componente-rreo-anexo3-2026 |
| `exercicio` | componente-rreo-anexo3-2026 |
| `linha` | componente-rreo-anexo3-2026 |
| `mes` | componente-rreo-anexo3-2026 |
| `valor` | componente-rreo-anexo3-2026 |

## Dados.contabilidade.v1.funcao

Usado em 3 exemplo(s): componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-funcoes, exportar-saldos-para-prefeitura

| Campo | Visto em |
|---|---|
| `descricao` | componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-funcoes, exportar-saldos-para-prefeitura |
| `id` | componente-bth-contabil-utilitarios-auxiliar-cadastral, exportar-saldos-para-prefeitura |
| `numero` | componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-funcoes, exportar-saldos-para-prefeitura |

## Dados.contabilidade.v1.funcionarioFolhaSiope

Usado em 5 exemplo(s): conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022, prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024

| Campo | Visto em |
|---|---|
| `cargaHorariaSemanal` | conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022, prestacao-de-contas-siope-2023 (+1) |
| `cnpjEntidadeOrigem` | conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022, prestacao-de-contas-siope-2023 (+1) |
| `cpf` | conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022, prestacao-de-contas-siope-2023 (+1) |
| `exercicioReferencia` | conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022, prestacao-de-contas-siope-2023 (+1) |
| `matricula` | conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022, prestacao-de-contas-siope-2023 (+1) |
| `mesReferencia` | conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022, prestacao-de-contas-siope-2023 (+1) |
| `nome` | conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022, prestacao-de-contas-siope-2023 (+1) |
| `nomeEntidadeOrigem` | conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022, prestacao-de-contas-siope-2023 (+1) |
| `tipoCategoria` | conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022, prestacao-de-contas-siope-2023 (+1) |
| `valor` | conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022, prestacao-de-contas-siope-2023 (+1) |

## Dados.contabilidade.v1.funcionarioFolhaSiope2021

Usado em 6 exemplo(s): conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022, prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope

| Campo | Visto em |
|---|---|
| `cpf` | conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022, prestacao-de-contas-siope-2023 (+1) |

## Dados.contabilidade.v1.funcionarioLiquidacaoContabil

Usado em 4 exemplo(s): prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope, remanejamento-dos-vinculos-dos-funcionarios-nos-empenhos

| Campo | Visto em |
|---|---|
| `funcionario.cpf` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024 |
| `funcionario.id` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, remanejamento-dos-vinculos-dos-funcionarios-nos-empenhos |
| `funcionario.matricula` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, remanejamento-dos-vinculos-dos-funcionarios-nos-empenhos |
| `funcionario.nome` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, remanejamento-dos-vinculos-dos-funcionarios-nos-empenhos |
| `id` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, remanejamento-dos-vinculos-dos-funcionarios-nos-empenhos |
| `liquidacao.data` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.data` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024 |
| `liquidacao.empenho.despesa.acao.descricao` | relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.despesa.acao.id` | relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.despesa.acao.numero` | relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.despesa.id` | relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.despesa.marcadores` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024 |
| `liquidacao.empenho.despesa.organograma.descricao` | relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.despesa.organograma.id` | relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.despesa.organograma.nivel` | relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.despesa.organograma.numero` | relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.despesa.programa.descricao` | relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.despesa.programa.id` | relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.despesa.programa.numero` | relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.despesa.subfuncao.numero` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024 |
| `liquidacao.empenho.entidade.id` | relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.estadoCadastro.prontoOuEmConversao` | relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.exercicio.ano` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.empenho.id` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope, remanejamento-dos-vinculos-dos-funcionarios-nos-empenhos |
| `liquidacao.empenho.marcadores` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024 |
| `liquidacao.empenho.natureza.numero` | prestacao-de-contas-siope-2024 |
| `liquidacao.empenho.numeroCadastro.numero` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, remanejamento-dos-vinculos-dos-funcionarios-nos-empenhos |
| `liquidacao.empenho.recursoVinculo.recurso.marcadores` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024 |
| `liquidacao.empenho.recursoVinculo.recurso.numero` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024 |
| `liquidacao.empenho.recursoVinculoDetalhamento.recurso.numero` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024 |
| `liquidacao.empenho.valor` | relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.exercicio.ano` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope |
| `liquidacao.id` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope, remanejamento-dos-vinculos-dos-funcionarios-nos-empenhos |
| `liquidacao.valor` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, relacao-de-funcionarios-vinculo-empenhos-integracao-folha-siope, remanejamento-dos-vinculos-dos-funcionarios-nos-empenhos |
| `valor` | prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, remanejamento-dos-vinculos-dos-funcionarios-nos-empenhos |

## Dados.contabilidade.v1.historicoPeriodoFinanceiro

Usado em 1 exemplo(s): 1-executar-envio-dados-transparencia-fly

| Campo | Visto em |
|---|---|
| `auditoria.dataHoraAlteracao` | 1-executar-envio-dados-transparencia-fly |
| `auditoria.dataHoraCriacao` | 1-executar-envio-dados-transparencia-fly |
| `data` | 1-executar-envio-dados-transparencia-fly |
| `entidade.id` | 1-executar-envio-dados-transparencia-fly |
| `entidade.nome` | 1-executar-envio-dados-transparencia-fly |
| `exercicio.ano` | 1-executar-envio-dados-transparencia-fly |
| `id` | 1-executar-envio-dados-transparencia-fly |
| `motivo` | 1-executar-envio-dados-transparencia-fly |
| `periodoFinanceiro.data` | 1-executar-envio-dados-transparencia-fly |
| `periodoFinanceiro.entidade.id` | 1-executar-envio-dados-transparencia-fly |
| `periodoFinanceiro.exercicio.ano` | 1-executar-envio-dados-transparencia-fly |
| `periodoFinanceiro.id` | 1-executar-envio-dados-transparencia-fly |
| `periodoFinanceiro.status` | 1-executar-envio-dados-transparencia-fly |
| `tipo` | 1-executar-envio-dados-transparencia-fly |

## Dados.contabilidade.v1.incorporacoesEncargosDividas

Usado em 1 exemplo(s): relatorio-de-dividas-fundadas-e-precatorios

| Campo | Visto em |
|---|---|
| `data` | relatorio-de-dividas-fundadas-e-precatorios |
| `divida.id` | relatorio-de-dividas-fundadas-e-precatorios |
| `especificacao` | relatorio-de-dividas-fundadas-e-precatorios |
| `valor` | relatorio-de-dividas-fundadas-e-precatorios |

## Dados.contabilidade.v1.incorporacoesJurosDividas

Usado em 1 exemplo(s): relatorio-de-dividas-fundadas-e-precatorios

| Campo | Visto em |
|---|---|
| `data` | relatorio-de-dividas-fundadas-e-precatorios |
| `divida.id` | relatorio-de-dividas-fundadas-e-precatorios |
| `especificacao` | relatorio-de-dividas-fundadas-e-precatorios |
| `valor` | relatorio-de-dividas-fundadas-e-precatorios |

## Dados.contabilidade.v1.integracoesDados

Usado em 2 exemplo(s): relacao-de-empenhos-da-interacao-da-folha-de-pagamento, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa

| Campo | Visto em |
|---|---|
| `idIntegracao` | relacao-de-empenhos-da-interacao-da-folha-de-pagamento, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |

## Dados.contabilidade.v1.integracoesDadosEmpenhos

Usado em 2 exemplo(s): relacao-de-empenhos-da-interacao-da-folha-de-pagamento, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa

| Campo | Visto em |
|---|---|
| `empenho.data` | relacao-de-empenhos-da-interacao-da-folha-de-pagamento, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `empenho.especificacao` | relacao-de-empenhos-da-interacao-da-folha-de-pagamento, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `empenho.id` | relacao-de-empenhos-da-interacao-da-folha-de-pagamento, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `empenho.identificador` | relacao-de-empenhos-da-interacao-da-folha-de-pagamento, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `empenho.numeroCadastro.numero` | relacao-de-empenhos-da-interacao-da-folha-de-pagamento, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `empenho.tipo` | relacao-de-empenhos-da-interacao-da-folha-de-pagamento, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `empenho.valor` | relacao-de-empenhos-da-interacao-da-folha-de-pagamento, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `entidade.id` | relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `entidade.nome` | relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `id` | relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `idIntegracao` | relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `idLote` | relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `retencaoVinculo.retencaoExercicio.retencao.descricao` | relacao-de-empenhos-da-interacao-da-folha-de-pagamento |
| `retencaoVinculo.valor` | relacao-de-empenhos-da-interacao-da-folha-de-pagamento |

## Dados.contabilidade.v1.itensEquivalenciasInformados

Usado em 9 exemplo(s): anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, balanco-da-execucao-orcamentaria-e-financeira, componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026, vdc-rj10-saldo-de-retencao-fisico-por-recurso-versus-saldo-de-retencao-contabil-por-recurso, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias, vdc-rj4-saldo-fisico-de-consignacao-versus-saldo-contabil ...

| Campo | Visto em |
|---|---|
| `configuracao.descricao` | componente-util-sigfis-funcoes-2026 |
| `configuracao.id` | componente-util-sigfis-funcoes-2026 |
| `equivalencia.configuracaoEquivalencia.descricao` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, balanco-da-execucao-orcamentaria-e-financeira, vdc-rj10-saldo-de-retencao-fisico-por-recurso-versus-saldo-de-retencao-contabil-por-recurso (+3) |
| `equivalencia.entidade.id` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, balanco-da-execucao-orcamentaria-e-financeira |
| `equivalencia.exercicio.ano` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj |
| `equivalencia.id` | componente-sigein-util-contabil, vdc-rj10-saldo-de-retencao-fisico-por-recurso-versus-saldo-de-retencao-contabil-por-recurso, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias, vdc-rj4-saldo-fisico-de-consignacao-versus-saldo-contabil (+1) |
| `equivalencia.mascara` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, balanco-da-execucao-orcamentaria-e-financeira, componente-sigein-util-contabil (+4) |
| `item.descricao` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, vdc-rj10-saldo-de-retencao-fisico-por-recurso-versus-saldo-de-retencao-contabil-por-recurso, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias (+2) |
| `posicao` | vdc-rj10-saldo-de-retencao-fisico-por-recurso-versus-saldo-de-retencao-contabil-por-recurso, vdc-rj4-saldo-fisico-de-consignacao-versus-saldo-contabil, vdc-rj9-saldo-bancario-fisico-por-recurso-versus-saldo-bancario-contabil-por-recurso |
| `valor` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, balanco-da-execucao-orcamentaria-e-financeira, componente-sigein-util-contabil (+4) |

## Dados.contabilidade.v1.lancamentosContabeis

Usado em 3 exemplo(s): relacao-de-escrituracao-de-documentos, xml-importacao-balancont, zerar-conta-contabil-transferir-saldo-entre-contas

| Campo | Visto em |
|---|---|
| `componente.descricao` | xml-importacao-balancont |
| `componente.id` | xml-importacao-balancont |
| `componenteDescricao` | xml-importacao-balancont |
| `configuracao.descricao` | xml-importacao-balancont |
| `configuracao.exercicio.ano` | xml-importacao-balancont |
| `configuracao.id` | xml-importacao-balancont |
| `id` | relacao-de-escrituracao-de-documentos, xml-importacao-balancont |
| `numero` | relacao-de-escrituracao-de-documentos, zerar-conta-contabil-transferir-saldo-entre-contas |

## Dados.contabilidade.v1.lancamentosContabeisItens

Usado em 1 exemplo(s): zerar-conta-contabil-transferir-saldo-entre-contas

| Campo | Visto em |
|---|---|
| `id` | zerar-conta-contabil-transferir-saldo-entre-contas |

## Dados.contabilidade.v1.lancamentosReceitas

Usado em 3 exemplo(s): balancete-da-receita, comparativo-da-receita-lancada-com-arrecadada, dados-de-receitas-lancadas

| Campo | Visto em |
|---|---|
| `data` | comparativo-da-receita-lancada-com-arrecadada, dados-de-receitas-lancadas |
| `descricao` | dados-de-receitas-lancadas |
| `entidade.id` | comparativo-da-receita-lancada-com-arrecadada, dados-de-receitas-lancadas |
| `estadoCadastro.estado` | comparativo-da-receita-lancada-com-arrecadada |
| `exercicio.ano` | comparativo-da-receita-lancada-com-arrecadada, dados-de-receitas-lancadas |
| `id` | balancete-da-receita, dados-de-receitas-lancadas |
| `receita.natureza.numero` | dados-de-receitas-lancadas |
| `valor` | comparativo-da-receita-lancada-com-arrecadada, dados-de-receitas-lancadas |

## Dados.contabilidade.v1.ldo

Usado em 1 exemplo(s): relatorio-para-validacao-siconfi-ldo

| Campo | Visto em |
|---|---|
| `natureza.numero` | relatorio-para-validacao-siconfi-ldo |
| `recurso.numero` | relatorio-para-validacao-siconfi-ldo |
| `situacao` | relatorio-para-validacao-siconfi-ldo |

## Dados.contabilidade.v1.limiteAlteracoesOrcamentariasOrigens

Usado em 2 exemplo(s): relacao-de-alteracoes-orcamentarias-da-despesa-rj, relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos

| Campo | Visto em |
|---|---|
| `limiteAlteracaoOrcamentaria.classificacao` | relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos |
| `limiteAlteracaoOrcamentaria.entidade.id` | relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos |
| `limiteAlteracaoOrcamentaria.tipoCreditoOrcamentario` | relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos |
| `limiteAlteracaoOrcamentaria.tipoValor` | relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos |
| `limiteAlteracaoOrcamentaria.valor` | relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos |
| `origem.id` | relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `origem.origemCreditoOrcamentario.descricao` | relacao-de-alteracoes-orcamentarias-da-despesa-rj, relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos |
| `origem.origemCreditoOrcamentario.enquadramento` | relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos |
| `origem.origemCreditoOrcamentario.id` | relacao-de-alteracoes-orcamentarias-da-despesa-rj, relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos |

## Dados.contabilidade.v1.liquidacoesEmpenhos

Usado em 58 exemplo(s): custom-buscando-empenhos-com-liquidacao-repetida, dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias, dados-liquidacoes, dados-liquidacoes-de-empenhos-anteriores, dados-ordem-cronologica-de-empenhos, demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio ...

| Campo | Visto em |
|---|---|
| `anulacao.data` | dados-ordem-cronologica-de-empenhos, relacao-de-despesas-a-pagar-por-ordem-cronologica |
| `anulacao.entidade.id` | dados-ordem-cronologica-de-empenhos |
| `anulacao.motivo` | dados-ordem-cronologica-de-empenhos |
| `anulacao.valor` | dados-ordem-cronologica-de-empenhos, relacao-de-despesas-a-pagar-por-ordem-cronologica |
| `camposAdicionais.padrao.anoFolha` | pca-municipal-modelo-36, pca-municipal-modelo-38 |
| `camposAdicionais.padrao.ano_processo_desp` | relacao-de-liquidacoes-pagas-e-a-pagar-rj, relatorio-de-ordem-cronologica-de-empenhos-a-pagar, relatorio-de-ordem-cronologica-de-empenhos-pago, relatorio-de-resumo-do-processo-rj |
| `camposAdicionais.padrao.categoria` | relatorio-de-ordem-cronologica-de-empenhos-a-pagar, relatorio-de-ordem-cronologica-de-empenhos-pago |
| `camposAdicionais.padrao.just_Ordem` | relatorio-de-ordem-cronologica-de-empenhos-a-pagar, relatorio-de-ordem-cronologica-de-empenhos-pago |
| `camposAdicionais.padrao.mesFolha` | pca-municipal-modelo-36, pca-municipal-modelo-38 |
| `camposAdicionais.padrao.processo_desp` | relacao-de-liquidacoes-pagas-e-a-pagar-rj, relacao-dos-documentos-fiscais-acp, relatorio-de-ordem-cronologica-de-empenhos-a-pagar, relatorio-de-ordem-cronologica-de-empenhos-pago (+1) |
| `camposAdicionais.padrao.processo_pgto_SEI` | relatorio-de-ordem-cronologica-de-empenhos-a-pagar, relatorio-de-ordem-cronologica-de-empenhos-pago |
| `camposAdicionais.padrao.status_pg` | relatorio-de-ordem-cronologica-de-empenhos-a-pagar, relatorio-de-ordem-cronologica-de-empenhos-pago |
| `comprovanteVinculo.comprovante.data` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `comprovanteVinculo.comprovante.numero` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `comprovanteVinculo.comprovante.serie` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `comprovanteVinculo.comprovante.tipo.descricao` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `comprovanteVinculo.comprovante.valor` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `comprovanteVinculo.comprovante.valorDesconto` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `comprovanteVinculo.comprovante.valorLiquido` | relacao-de-resto-a-pagar, relacao-de-resto-a-pagar-recursos-originais |
| `credorDevedor.credorFisica.pessoaFisica.cpf` | nota-de-empenho-com-no-da-despesa |
| `credorDevedor.credorJuridica.pessoaJuridica.cnpj` | nota-de-empenho-com-no-da-despesa |
| `credorDevedor.nome` | nota-de-empenho-com-no-da-despesa, relacao-de-despesas-a-pagar-por-ordem-cronologica |
| `credorDevedor.tipo` | nota-de-empenho-com-no-da-despesa |
| `data` | custom-buscando-empenhos-com-liquidacao-repetida, dados-liquidacoes, execucao-da-despesa-de-emendas-parlamentares, historico-de-liquidacoes-emitidas (+30) |
| `dataMovimentacao` | relacao-de-empenho, relacao-de-empenhos |
| `diaria.id` | demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio |
| `diaria.numeroCadastro.numero` | demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio |
| `empenho.camposAdicionais.padrao.ano_processo_desp` | relacao-de-liquidacoes-pagas-e-a-pagar-rj, relatorio-de-ordem-cronologica-de-empenhos-a-pagar, relatorio-de-ordem-cronologica-de-empenhos-pago |
| `empenho.camposAdicionais.padrao.cat_Ordem` | relatorio-de-ordem-cronologica-de-empenhos-a-pagar, relatorio-de-ordem-cronologica-de-empenhos-pago |
| `empenho.camposAdicionais.padrao.processo_compra` | relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.camposAdicionais.padrao.processo_desp` | relatorio-de-ordem-cronologica-de-empenhos-a-pagar, relatorio-de-ordem-cronologica-de-empenhos-pago |
| `empenho.camposAdicionais.padrao.processo_desp_SEI` | relatorio-de-ordem-cronologica-de-empenhos-a-pagar, relatorio-de-ordem-cronologica-de-empenhos-pago |
| `empenho.contaBancariaCredor.id.contaId` | extrato-da-receita |
| `empenho.credor.id` | extrato-da-receita, relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj (+3) |
| `empenho.credor.nome` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-emitidas-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj (+7) |
| `empenho.data` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022, relacao-de-empenhos |
| `empenho.despesa.acao.id` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.despesa.acao.numero` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-emitidas-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.despesa.entidade.camposAdicionais.padrao.responsavel_cpf` | pedro-c-checando-liquidacoes-do-sigfis |
| `empenho.despesa.funcao.id` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.despesa.funcao.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022, relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar (+2) |
| `empenho.despesa.id` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.despesa.natureza.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022, relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar (+4) |
| `empenho.despesa.numero` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-emitidas-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.despesa.organograma.descricao` | relatorio-de-conferencia-com-almoxarifado, relatorio-de-conferencia-com-almoxarifado-fms-resende, relatorio-de-conferencia-com-farmacia-fms-resende |
| `empenho.despesa.organograma.id` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.despesa.organograma.numero` | pedro-c-checando-liquidacoes-do-sigfis, relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-emitidas-a-pagar (+1) |
| `empenho.despesa.programa.id` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.despesa.programa.numero` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-emitidas-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.despesa.subfuncao.id` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.despesa.subfuncao.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022, relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar (+2) |
| `empenho.despesaLancada` | relacao-de-empenhos |
| `empenho.diaria.credor.id` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.diaria.credor.nome` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.divida.credor.id` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.divida.credor.nome` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.empenhoPrincipal.identificador` | pca-municipal-modelo-38 |
| `empenho.entidade.id` | lrf-restos-a-pagar-rj-2022 |
| `empenho.entidade.nome` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `empenho.especificacao` | relacao-de-empenhos |
| `empenho.exercicio.ano` | custom-buscando-empenhos-com-liquidacao-repetida, dados-liquidacoes, historico-de-liquidacoes-emitidas, movimentacao-de-empenhos-rj (+6) |
| `empenho.id` | custom-buscando-empenhos-com-liquidacao-repetida, dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias, dados-liquidacoes (+16) |
| `empenho.identificador` | pedro-c-checando-liquidacoes-do-sigfis, relacao-de-empenhos, relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar (+1) |
| `empenho.marcadores` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-emitidas-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.natureza.descricao` | relacao-de-liquidacoes-emitidas-com-retencoes-rj |
| `empenho.natureza.id` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-emitidas-a-pagar, relacao-de-liquidacoes-emitidas-com-retencoes-rj (+1) |
| `empenho.natureza.numero` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-emitidas-a-pagar, relacao-de-liquidacoes-emitidas-com-retencoes-rj (+1) |
| `empenho.numero` | historico-de-liquidacoes-emitidas, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj (+12) |
| `empenho.numeroCadastro.numero` | custom-buscando-empenhos-com-liquidacao-repetida, extrato-da-despesa, extrato-de-recursos, lrf-restos-a-pagar-rj-2022 (+8) |
| `empenho.precatorio.credor.id` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.precatorio.credor.nome` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.recursoVinculo.recurso.descricao` | lrf-restos-a-pagar-rj |
| `empenho.recursoVinculo.recurso.id` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `empenho.recursoVinculo.recurso.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022, relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar (+4) |
| `empenho.tipo` | relacao-de-empenhos |
| `empenho.valor` | relacao-de-empenhos |
| `entidade.id` | custom-buscando-empenhos-com-liquidacao-repetida, historico-de-liquidacoes-emitidas, nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente (+16) |
| `entidade.nome` | custom-buscando-empenhos-com-liquidacao-repetida, historico-de-liquidacoes-emitidas, nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente (+13) |
| `especificacao` | dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias, extrato-da-despesa, historico-de-liquidacoes-emitidas (+15) |
| `estadoCadastro.estado` | extrato-da-despesa, relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `estadoCadastro.pronto` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `estadoCadastro.prontoOuEmConversao` | relacao-de-liquidacao-emitida, relacao-de-liquidacao-paga-e-a-pagar, relacao-de-liquidacoes-pagas-e-a-pagar-rj |
| `exercicio.ano` | custom-buscando-empenhos-com-liquidacao-repetida, dados-liquidacoes, dados-liquidacoes-de-empenhos-anteriores, lrf-restos-a-pagar-rj-2022 (+17) |
| `id` | execucao-da-despesa-de-emendas-parlamentares, extrato-da-despesa, extrato-da-receita, extrato-de-recursos (+31) |
| `liquidacao.id` | relacao-de-despesas-a-pagar-por-ordem-cronologica |
| `liquidacao.restoPagar` | relacao-de-despesas-a-pagar-por-ordem-cronologica |
| `numeroCadastro.numero` | custom-buscando-empenhos-com-liquidacao-repetida, dados-liquidacoes, execucao-da-despesa-de-emendas-parlamentares, extrato-da-despesa (+34) |
| `pagamento.empenho.credor.nome` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.despesa.organograma.descricao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.despesa.organograma.organogramaPai.descricao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.especificacao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.exercicio.ano` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.numeroCadastro.numero` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.anoContratacao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.modalidade` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.numeroContratacao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.numeroContratacaoConversao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.numeroProcesso` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.recursoVinculo.recurso.descricao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.recursoVinculo.recurso.id` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.recursoVinculo.recurso.numero` | dados-ordem-cronologica-de-empenhos |
| `pagamento.exercicio.ano` | dados-ordem-cronologica-de-empenhos |
| `pagamento.id` | dados-ordem-cronologica-de-empenhos |
| `pagamento.numeroCadastro.numero` | dados-ordem-cronologica-de-empenhos |
| `restoPagar` | dados-liquidacoes, relacao-de-despesas-a-pagar-por-ordem-cronologica |
| `subempenho.contaBancariaCredor.id.contaId` | nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `subempenho.contaBancariaCredor.id.credorId` | nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `subempenho.id` | nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `tipoRegistro` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022, relacao-de-empenho, relacao-de-empenhos |
| `valor` | custom-buscando-empenhos-com-liquidacao-repetida, dados-liquidacoes, execucao-da-despesa-de-emendas-parlamentares, historico-de-liquidacoes-emitidas (+33) |
| `valorInscritoRestosPagarNaoProcessados` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `valorInscritoRestosPagarProcessados` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |

## Dados.contabilidade.v1.loa

Usado em 38 exemplo(s): apuracao-de-custos-rj, atualiza-programacao-receitas-despesas, atualiza-propostas-receitas-despesas, balancete-da-despesa-detalhado-rj, balancete-da-despesa-orcada-atualizada, balancete-da-despesa-rj, balancete-dinamico-da-despesa-rj, balanco-da-execucao-orcamentaria-e-financeira ...

| Campo | Visto em |
|---|---|
| `acao.id` | custom-verificando-data-de-acoes-e-programas-novos |
| `ato.dataSancao` | balanco-da-execucao-orcamentaria-e-financeira |
| `ato.numero` | balanco-da-execucao-orcamentaria-e-financeira |
| `dataSancao` | dados-de-despesas |
| `deducao.detalhe.deducao.deducaoReceita.id` | contabil-td-programacao-financeira-receita-percentual, sigein-preencher-desmembramento-da-receita |
| `deducao.detalhe.percentual` | sigein-preencher-desmembramento-da-receita |
| `deducao.detalhe.valor` | relatorio-orcamento-da-receita |
| `deducao.id` | contabil-td-programacao-financeira-receita-percentual, sigein-preencher-desmembramento-da-receita |
| `deducao.receita.entidade.id` | relatorio-orcamento-da-receita |
| `deducao.receita.entidade.nome` | relatorio-orcamento-da-receita |
| `deducao.receita.entidade.uf` | relatorio-orcamento-da-receita |
| `deducao.receita.id` | relatorio-orcamento-da-receita |
| `deducao.receita.natureza.id` | sigein-preencher-desmembramento-da-receita |
| `deducao.receita.natureza.numero` | relatorio-orcamento-da-receita |
| `deducao.receita.numero` | relatorio-orcamento-da-receita |
| `despesa.acao.descricao` | dados-de-despesas |
| `despesa.acao.numero` | dados-de-despesas |
| `despesa.entidade.id` | importacao-fonte-adicional-tema-fontedadosdespesasrestosdesktopcsv-sigein |
| `despesa.id` | contabil-td-programacao-financeira-despesa-percentual, dados-de-despesas, importacao-fonte-adicional-tema-fontedadosdespesasrestosdesktopcsv-sigein |
| `despesa.loa.exercicio.ano` | porcentagem-das-alteracoes-orcamentarias |
| `despesa.loa.id` | porcentagem-das-alteracoes-orcamentarias |
| `despesa.numero` | dados-de-despesas, importacao-fonte-adicional-tema-fontedadosdespesasrestosdesktopcsv-sigein |
| `despesa.organograma.numero` | dados-de-despesas |
| `despesa.programa.numero` | dados-de-despesas |
| `detalhe.percentual` | sigein-preencher-desmembramento-da-receita |
| `detalhe.recurso.descricao` | relatorio-orcamento-da-receita |
| `detalhe.recurso.id` | contabil-td-programacao-financeira-despesa-percentual, contabil-td-programacao-financeira-receita-percentual, importacao-fonte-adicional-tema-fontedadosdespesasrestosdesktopcsv-sigein, relatorio-orcamento-da-receita (+1) |
| `detalhe.recurso.numero` | dados-de-despesas, importacao-fonte-adicional-tema-fontedadosdespesasrestosdesktopcsv-sigein, relatorio-orcamento-da-receita, relatorio-para-validacao-siconfi-loa |
| `detalhe.valor` | contabil-td-programacao-financeira-despesa-percentual, contabil-td-programacao-financeira-receita-percentual, nota-de-empenho-com-no-da-despesa, porcentagem-das-alteracoes-orcamentarias (+1) |
| `exercicio.ano` | apuracao-de-custos-rj, balancete-da-despesa-detalhado-rj, balancete-da-despesa-orcada-atualizada, balancete-da-despesa-rj (+21) |
| `id` | contabil-td-programacao-financeira-despesa-percentual, contabil-td-programacao-financeira-receita-percentual, dados-de-despesas, relatorio-orcamento-da-receita (+1) |
| `limiteAlteracaoOrcamentaria.classificacao` | relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `limiteAlteracaoOrcamentaria.id` | relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `limiteAlteracaoOrcamentaria.tipoValor` | relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `limiteAlteracaoOrcamentaria.valor` | relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `metaFinanceira` | contabil-td-programacao-financeira-despesa-percentual, contabil-td-programacao-financeira-receita-percentual, relacao-de-alteracoes-orcamentarias-da-despesa-rj, relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos (+1) |
| `natureza.numero` | contabil-td-programacao-financeira-receita-percentual, relatorio-para-validacao-siconfi-loa |
| `ppa.quadrienio.fim` | nota-de-anulacao-de-liquidacao, nota-de-anulacao-de-liquidacao-pmrf |
| `ppa.quadrienio.inicio` | nota-de-anulacao-de-liquidacao, nota-de-anulacao-de-liquidacao-pmrf |
| `programa.id` | custom-verificando-data-de-acoes-e-programas-novos |
| `receita.entidade.id` | relatorio-orcamento-da-receita |
| `receita.entidade.nome` | relatorio-orcamento-da-receita |
| `receita.entidade.uf` | relatorio-orcamento-da-receita |
| `receita.id` | contabil-td-programacao-financeira-receita-percentual, relatorio-orcamento-da-receita |
| `receita.metaFinanceira` | relatorio-orcamento-da-receita |
| `receita.natureza.descricao` | relatorio-orcamento-da-receita |
| `receita.natureza.id` | sigein-preencher-desmembramento-da-receita |
| `receita.natureza.numero` | relatorio-orcamento-da-receita |
| `receita.numero` | relatorio-orcamento-da-receita |
| `receita.organograma.descricao` | relatorio-orcamento-da-receita |
| `receita.organograma.numero` | relatorio-orcamento-da-receita |
| `tipo` | total-da-despesa-executada-por-tipo-de-credito-rj |

## Dados.contabilidade.v1.loaDespesasConsolidadas

Usado em 1 exemplo(s): anexo-04-despesas-fixadas-artigo-2o-inciso-x

| Campo | Visto em |
|---|---|
| `despesa.acao.descricao` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.acao.numero` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.funcao.descricao` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.funcao.numero` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.natureza.descricao` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.natureza.numero` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.organograma.descricao` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.organograma.nivel` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.organograma.numero` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.organograma.organogramaPai.descricao` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.organograma.organogramaPai.nivel` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.organograma.organogramaPai.numero` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.programa.descricao` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.programa.numero` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.subfuncao.descricao` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `despesa.subfuncao.numero` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |
| `entidade.nome` | anexo-04-despesas-fixadas-artigo-2o-inciso-x |

## Dados.contabilidade.v1.marcadores

Usado em 2 exemplo(s): balancete-da-despesa, tcerj-deliberacao-248-08-inciso-vi

| Campo | Visto em |
|---|---|
| `descricao` | balancete-da-despesa, tcerj-deliberacao-248-08-inciso-vi |
| `lote` | balancete-da-despesa |

## Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa

Usado em 48 exemplo(s): anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas-relatorio, anexo-02-resumo-geral-da-despesa, anexo-03-recursos-repassados-transferencias-voluntarias, anexo-05-despesa-autorizadas-e-realizadas-artigo-2o-inciso-xii, anexo-06-programa-de-trabalho-por-orgao-e-unidade-orcamentaria, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv ...

| Campo | Visto em |
|---|---|
| `acao.camposAdicionais.padrao.dataAcao` | custom-verificando-data-de-acoes-e-programas-novos |
| `acao.id` | custom-verificando-data-de-acoes-e-programas-novos |
| `acao.numero` | custom-verificando-data-de-acoes-e-programas-novos |
| `despesa.acao.descricao` | anexo-07-demonstrativo-funcoes-subfuncoes-e-programas-por-projeto-atividade, comparativo-da-despesa-autorizada-com-a-empenhada, exportar-saldos-para-prefeitura, lrf-gastos-com-a-educacao-rj (+4) |
| `despesa.acao.numero` | anexo-07-demonstrativo-funcoes-subfuncoes-e-programas-por-projeto-atividade, comparativo-da-despesa-autorizada-com-a-empenhada, exportar-saldos-para-prefeitura, situacao-da-despesa-rj |
| `despesa.acao.tipo` | anexo-07-demonstrativo-funcoes-subfuncoes-e-programas-por-projeto-atividade |
| `despesa.funcao.descricao` | anexo-05-despesa-autorizadas-e-realizadas-artigo-2o-inciso-xii, anexo-07-demonstrativo-funcoes-subfuncoes-e-programas-por-projeto-atividade, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-i-d-balanco-orcamentario-despesas-orcamentarias (+11) |
| `despesa.funcao.id` | anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-i-d-balanco-orcamentario-despesas-orcamentarias, anexo-i-d-balanco-orcamentario-despesas-orcamentarias-relatorio, anexo-i-d-balanco-orcamentario-despesas-orcamentarias-relatorio-3 (+7) |
| `despesa.funcao.numero` | anexo-05-despesa-autorizadas-e-realizadas-artigo-2o-inciso-xii, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, anexo-07-demonstrativo-funcoes-subfuncoes-e-programas-por-projeto-atividade, anexo-12-balanco-orcamentario-relatorio (+14) |
| `despesa.id` | anexo-05-despesa-autorizadas-e-realizadas-artigo-2o-inciso-xii, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, anexo-18-demonstracao-dos-fluxos-de-caixa, demonstrativo-da-contribuicao-para-o-pasep (+6) |
| `despesa.marcadores` | anexo-05-despesa-autorizadas-e-realizadas-artigo-2o-inciso-xii, anexo-18-demonstracao-dos-fluxos-de-caixa |
| `despesa.natureza.descricao` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-18-demonstracao-dos-fluxos-de-caixa, comparativo-da-despesa-autorizada-com-a-empenhada, demonstrativo-da-contribuicao-para-o-pasep (+2) |
| `despesa.natureza.id` | anexo-18-demonstracao-dos-fluxos-de-caixa, balanco-da-execucao-orcamentaria-e-financeira, siops-despesas-municipais-com-saude-por-subfuncao |
| `despesa.natureza.nivel` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas |
| `despesa.natureza.numero` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, anexo-12-balanco-orcamentario-relatorio (+13) |
| `despesa.natureza.tipo` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `despesa.numero` | anexo-05-despesa-autorizadas-e-realizadas-artigo-2o-inciso-xii, anexo-18-demonstracao-dos-fluxos-de-caixa, comparativo-da-despesa-autorizada-com-a-empenhada, demonstrativo-da-contribuicao-para-o-pasep (+4) |
| `despesa.organograma.configuracao.id` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-05-despesa-autorizadas-e-realizadas-artigo-2o-inciso-xii, anexo-06-programa-de-trabalho-por-orgao-e-unidade-orcamentaria |
| `despesa.organograma.descricao` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-05-despesa-autorizadas-e-realizadas-artigo-2o-inciso-xii, anexo-06-programa-de-trabalho-por-orgao-e-unidade-orcamentaria, comparativo-da-despesa-autorizada-com-a-empenhada (+1) |
| `despesa.organograma.nivel` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-06-programa-de-trabalho-por-orgao-e-unidade-orcamentaria |
| `despesa.organograma.numero` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-05-despesa-autorizadas-e-realizadas-artigo-2o-inciso-xii, anexo-06-programa-de-trabalho-por-orgao-e-unidade-orcamentaria, comparativo-da-despesa-autorizada-com-a-empenhada (+4) |
| `despesa.organograma.organogramaPai.descricao` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-06-programa-de-trabalho-por-orgao-e-unidade-orcamentaria, comparativo-da-despesa-autorizada-com-a-empenhada, situacao-da-despesa-rj |
| `despesa.organograma.organogramaPai.nivel` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-06-programa-de-trabalho-por-orgao-e-unidade-orcamentaria |
| `despesa.organograma.organogramaPai.numero` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-06-programa-de-trabalho-por-orgao-e-unidade-orcamentaria, comparativo-da-despesa-autorizada-com-a-empenhada, situacao-da-despesa-rj |
| `despesa.programa.descricao` | anexo-07-demonstrativo-funcoes-subfuncoes-e-programas-por-projeto-atividade, comparativo-da-despesa-autorizada-com-a-empenhada, situacao-da-despesa-rj |
| `despesa.programa.numero` | anexo-07-demonstrativo-funcoes-subfuncoes-e-programas-por-projeto-atividade, comparativo-da-despesa-autorizada-com-a-empenhada, exportar-saldos-para-prefeitura, situacao-da-despesa-rj |
| `despesa.subfuncao.descricao` | anexo-07-demonstrativo-funcoes-subfuncoes-e-programas-por-projeto-atividade, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-i-d-balanco-orcamentario-despesas-orcamentarias, anexo-i-d-balanco-orcamentario-despesas-orcamentarias-relatorio (+10) |
| `despesa.subfuncao.id` | anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-i-d-balanco-orcamentario-despesas-orcamentarias, anexo-i-d-balanco-orcamentario-despesas-orcamentarias-relatorio, anexo-i-d-balanco-orcamentario-despesas-orcamentarias-relatorio-3 (+8) |
| `despesa.subfuncao.numero` | anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, anexo-07-demonstrativo-funcoes-subfuncoes-e-programas-por-projeto-atividade, anexo-12-balanco-orcamentario-relatorio, anexo-18-demonstracao-dos-fluxos-de-caixa (+17) |
| `despesa.tipo` | anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv |
| `empenho.convenio.aditivo.aditivoId` | anexo-03-recursos-repassados-transferencias-voluntarias |
| `empenho.convenio.aditivo.id` | anexo-03-recursos-repassados-transferencias-voluntarias |
| `empenho.convenio.convenioId` | anexo-03-recursos-repassados-transferencias-voluntarias |
| `empenho.convenio.id` | anexo-03-recursos-repassados-transferencias-voluntarias |
| `empenho.convenio.numeroConvenio` | anexo-03-recursos-repassados-transferencias-voluntarias |
| `empenho.convenio.objeto` | anexo-03-recursos-repassados-transferencias-voluntarias |
| `empenho.credor.camposAdicionais.padrao.entDirPubInterno` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `empenho.credor.id` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `empenho.credor.nome` | comparativo-da-despesa-autorizada-com-a-empenhada |
| `empenho.data` | comparativo-da-despesa-autorizada-com-a-empenhada |
| `empenho.despesa.subfuncao` | anexo-13-balanco-financeiro-2018 |
| `empenho.especificacao` | comparativo-da-despesa-autorizada-com-a-empenhada |
| `empenho.estadoCadastro.estado` | comparativo-da-despesa-autorizada-com-a-empenhada |
| `empenho.exercicio.ano` | comparativo-da-despesa-autorizada-com-a-empenhada |
| `empenho.identificador` | anexo-03-recursos-repassados-transferencias-voluntarias |
| `empenho.marcadores` | anexo-05-despesa-autorizadas-e-realizadas-artigo-2o-inciso-xii, comparativo-da-despesa-autorizada-com-a-empenhada |
| `empenho.natureza.descricao` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-i-d-balanco-orcamentario-despesas-orcamentarias, anexo-i-d-balanco-orcamentario-despesas-orcamentarias-relatorio (+9) |
| `empenho.natureza.nivel` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-i-d-balanco-orcamentario-despesas-orcamentarias, anexo-i-d-balanco-orcamentario-despesas-orcamentarias-relatorio, anexo-i-d-balanco-orcamentario-despesas-orcamentarias-relatorio-3 (+7) |
| `empenho.natureza.numero` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-i-d-balanco-orcamentario-despesas-orcamentarias (+10) |
| `empenho.numero` | quadro-comparativo-de-ingressos-e-dispendios |
| `empenho.numeroCadastro.numero` | anexo-05-despesa-autorizadas-e-realizadas-artigo-2o-inciso-xii, comparativo-da-despesa-autorizada-com-a-empenhada |
| `empenho.valor` | comparativo-da-despesa-autorizada-com-a-empenhada |
| `entidade.codigoNatureza` | situacao-da-despesa-rj |
| `entidade.id` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas-relatorio, anexo-02-resumo-geral-da-despesa (+24) |
| `entidade.nome` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-03-recursos-repassados-transferencias-voluntarias, anexo-05-despesa-autorizadas-e-realizadas-artigo-2o-inciso-xii, anexo-06-programa-de-trabalho-por-orgao-e-unidade-orcamentaria (+22) |
| `exercicio.ano` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas-relatorio, anexo-02-resumo-geral-da-despesa (+24) |
| `id` | prestacao-de-contas-siope-2025, prestacao-de-contas-siope-2026, prestacao-de-contas-siope-2026-rj |
| `mes` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas-relatorio, anexo-02-resumo-geral-da-despesa (+11) |
| `naturezaNivel1.descricao` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, demonstrativo-da-contribuicao-para-o-pasep (+1) |
| `naturezaNivel1.nivel` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel1.numero` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel1.tipo` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel10.descricao` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel10.nivel` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel10.numero` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel10.tipo` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel2.descricao` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, demonstrativo-da-contribuicao-para-o-pasep (+1) |
| `naturezaNivel2.nivel` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, demonstrativo-da-contribuicao-para-o-pasep (+1) |
| `naturezaNivel2.numero` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, demonstrativo-da-contribuicao-para-o-pasep (+1) |
| `naturezaNivel2.tipo` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel3.descricao` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel3.nivel` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel3.numero` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel3.tipo` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel4.descricao` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel4.nivel` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel4.numero` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel4.tipo` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel5.descricao` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel5.nivel` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel5.numero` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel5.tipo` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel6.descricao` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel6.nivel` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel6.numero` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel6.tipo` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel7.descricao` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel7.nivel` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel7.numero` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel7.tipo` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel8.descricao` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel8.nivel` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel8.numero` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel8.tipo` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel9.descricao` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel9.nivel` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel9.numero` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel9.tipo` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `organograma.numero` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `programa.camposAdicionais.padrao.dataPrograma` | custom-verificando-data-de-acoes-e-programas-novos |
| `programa.id` | custom-verificando-data-de-acoes-e-programas-novos |
| `programa.numero` | custom-verificando-data-de-acoes-e-programas-novos |
| `recurso.descricao` | comparativo-da-despesa-autorizada-com-a-empenhada, comparativo-orcamentario-x-financeiro-modelo-ii, previsao-e-execucao-da-receita-e-da-despesa, quadro-comparativo-de-ingressos-e-dispendios (+1) |
| `recurso.id` | comparativo-orcamentario-x-financeiro-modelo-ii, previsao-e-execucao-da-receita-e-da-despesa, situacao-da-despesa-rj |
| `recurso.marcadores` | anexo-05-despesa-autorizadas-e-realizadas-artigo-2o-inciso-xii |
| `recurso.numero` | comparativo-da-despesa-autorizada-com-a-empenhada, comparativo-orcamentario-x-financeiro-modelo-ii, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj (+9) |
| `recurso.recursoSuperavitFinanceiroAutomatico` | previsao-e-execucao-da-receita-e-da-despesa |
| `recurso.superavitFinanceiro` | lrf-gastos-com-a-educacao-rj-2022, lrf-gastos-com-a-educacao-rj-2023, lrf-gastos-com-a-educacao-rj-ate-2021, previsao-e-execucao-da-receita-e-da-despesa |
| `recurso.tipo` | comparativo-da-despesa-autorizada-com-a-empenhada, comparativo-orcamentario-x-financeiro-modelo-ii, previsao-e-execucao-da-receita-e-da-despesa |
| `tipoRegistro` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas-relatorio, anexo-02-resumo-geral-da-despesa, anexo-13-balanco-financeiro-2018 (+8) |
| `valorAlteracao` | anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, anexo-13-balanco-financeiro-2018, comparativo-da-despesa-autorizada-com-a-empenhada, demonstrativo-da-contribuicao-para-o-pasep (+16) |
| `valorBloqueado` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj, previsao-e-execucao-da-receita-e-da-despesa |
| `valorEmLiquidado` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj, previsao-e-execucao-da-receita-e-da-despesa |
| `valorEmpenhado` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas-relatorio, anexo-02-resumo-geral-da-despesa (+30) |
| `valorLiquidado` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas-relatorio, anexo-02-resumo-geral-da-despesa (+29) |
| `valorPago` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas-relatorio, anexo-02-resumo-geral-da-despesa (+30) |
| `valorPrevisto` | anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, anexo-13-balanco-financeiro-2018, balanco-da-execucao-orcamentaria-e-financeira, comparativo-da-despesa-autorizada-com-a-empenhada (+18) |

## Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesaExercicio

Usado em 3 exemplo(s): balancete-da-despesa, nota-de-bloqueio, nota-de-bloqueio-itaguai

| Campo | Visto em |
|---|---|
| `despesa.acao.descricao` | balancete-da-despesa |
| `despesa.acao.numero` | balancete-da-despesa |
| `despesa.funcao.descricao` | balancete-da-despesa |
| `despesa.funcao.numero` | balancete-da-despesa |
| `despesa.natureza.descricao` | balancete-da-despesa |
| `despesa.natureza.numero` | balancete-da-despesa |
| `despesa.organograma.descricao` | balancete-da-despesa |
| `despesa.organograma.nivel` | balancete-da-despesa |
| `despesa.organograma.numero` | balancete-da-despesa |
| `despesa.organograma.organogramaPai.descricao` | balancete-da-despesa |
| `despesa.organograma.organogramaPai.numero` | balancete-da-despesa |
| `despesa.organograma.organogramaPai.organogramaPai.descricao` | balancete-da-despesa |
| `despesa.organograma.organogramaPai.organogramaPai.numero` | balancete-da-despesa |
| `despesa.organograma.organogramaPai.organogramaPai.organogramaPai.descricao` | balancete-da-despesa |
| `despesa.organograma.organogramaPai.organogramaPai.organogramaPai.numero` | balancete-da-despesa |
| `despesa.programa.descricao` | balancete-da-despesa |
| `despesa.programa.numero` | balancete-da-despesa |
| `despesa.subfuncao.descricao` | balancete-da-despesa |
| `despesa.subfuncao.numero` | balancete-da-despesa |
| `empenho.exercicio.ano` | balancete-da-despesa |
| `empenho.natureza.descricao` | balancete-da-despesa |
| `empenho.natureza.numero` | balancete-da-despesa |
| `entidade.id` | balancete-da-despesa |
| `entidade.nome` | balancete-da-despesa |
| `exercicio.ano` | balancete-da-despesa |
| `mes` | nota-de-bloqueio, nota-de-bloqueio-itaguai |
| `valorAlteracao` | nota-de-bloqueio, nota-de-bloqueio-itaguai |
| `valorBloqueado` | nota-de-bloqueio, nota-de-bloqueio-itaguai |
| `valorEmpenhado` | nota-de-bloqueio, nota-de-bloqueio-itaguai |
| `valorPrevisto` | nota-de-bloqueio, nota-de-bloqueio-itaguai |

## Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita

Usado em 35 exemplo(s): anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, anexo-10-comparativo-da-receita-orcada-com-arrecadada, anexo-12-balanco-orcamentario-relatorio, anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018 ...

| Campo | Visto em |
|---|---|
| `deducaoExercicio.deducaoReceita.descricao` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada (+12) |
| `deducaoExercicio.deducaoReceita.id` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, balancete-da-receita, componente-rreo-anexo3-2026, prestacao-de-contas-siope-2019 (+8) |
| `deducaoExercicio.deducaoReceita.tipo` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, componente-rreo-anexo3-2026, indice-de-aplicacao-em-educacao-mde (+7) |
| `deducaoExercicio.id` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, balancete-da-receita, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022 (+5) |
| `deducaoExercicio.situacao` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `entidade.id` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv (+22) |
| `entidade.nome` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, anexo-12-balanco-orcamentario-relatorio (+19) |
| `exercicio.ano` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018 (+5) |
| `id` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, balanco-da-execucao-orcamentaria-e-financeira, componente-rreo-anexo3-2026 |
| `mes` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv (+26) |
| `naturezaNivel1.descricao` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, anexo-12-balanco-orcamentario-relatorio (+8) |
| `naturezaNivel1.id` | anexo-12-balanco-orcamentario-relatorio, prestacao-de-contas-siope-2019, prestacao-de-contas-siope-2020, prestacao-de-contas-siope-2021 (+1) |
| `naturezaNivel1.nivel` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel1.numero` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, anexo-12-balanco-orcamentario-relatorio (+8) |
| `naturezaNivel1.tipo` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, anexo-12-balanco-orcamentario-relatorio (+7) |
| `naturezaNivel10.descricao` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+7) |
| `naturezaNivel10.id` | prestacao-de-contas-siope-2019, prestacao-de-contas-siope-2020, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022 |
| `naturezaNivel10.nivel` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel10.numero` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+7) |
| `naturezaNivel10.tipo` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+6) |
| `naturezaNivel2.descricao` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, anexo-12-balanco-orcamentario-relatorio (+8) |
| `naturezaNivel2.id` | anexo-12-balanco-orcamentario-relatorio, prestacao-de-contas-siope-2019, prestacao-de-contas-siope-2020, prestacao-de-contas-siope-2021 (+1) |
| `naturezaNivel2.nivel` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel2.numero` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, anexo-12-balanco-orcamentario-relatorio (+8) |
| `naturezaNivel2.tipo` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, anexo-12-balanco-orcamentario-relatorio (+7) |
| `naturezaNivel3.descricao` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, anexo-12-balanco-orcamentario-relatorio (+8) |
| `naturezaNivel3.id` | anexo-12-balanco-orcamentario-relatorio, prestacao-de-contas-siope-2019, prestacao-de-contas-siope-2020, prestacao-de-contas-siope-2021 (+1) |
| `naturezaNivel3.nivel` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel3.numero` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, anexo-12-balanco-orcamentario-relatorio (+8) |
| `naturezaNivel3.tipo` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, anexo-12-balanco-orcamentario-relatorio (+7) |
| `naturezaNivel4.descricao` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+7) |
| `naturezaNivel4.id` | prestacao-de-contas-siope-2019, prestacao-de-contas-siope-2020, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022 |
| `naturezaNivel4.nivel` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel4.numero` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+7) |
| `naturezaNivel4.tipo` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+6) |
| `naturezaNivel5.descricao` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+7) |
| `naturezaNivel5.id` | prestacao-de-contas-siope-2019, prestacao-de-contas-siope-2020, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022 |
| `naturezaNivel5.nivel` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel5.numero` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+7) |
| `naturezaNivel5.tipo` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+6) |
| `naturezaNivel6.descricao` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+7) |
| `naturezaNivel6.id` | prestacao-de-contas-siope-2019, prestacao-de-contas-siope-2020, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022 |
| `naturezaNivel6.nivel` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel6.numero` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+7) |
| `naturezaNivel6.tipo` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+6) |
| `naturezaNivel7.descricao` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+7) |
| `naturezaNivel7.id` | prestacao-de-contas-siope-2019, prestacao-de-contas-siope-2020, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022 |
| `naturezaNivel7.nivel` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel7.numero` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+7) |
| `naturezaNivel7.tipo` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+6) |
| `naturezaNivel8.descricao` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+7) |
| `naturezaNivel8.id` | prestacao-de-contas-siope-2019, prestacao-de-contas-siope-2020, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022 |
| `naturezaNivel8.nivel` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel8.numero` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+7) |
| `naturezaNivel8.tipo` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+6) |
| `naturezaNivel9.descricao` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+7) |
| `naturezaNivel9.id` | prestacao-de-contas-siope-2019, prestacao-de-contas-siope-2020, prestacao-de-contas-siope-2021, prestacao-de-contas-siope-2022 |
| `naturezaNivel9.nivel` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaNivel9.numero` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+7) |
| `naturezaNivel9.tipo` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita (+6) |
| `receita.id` | anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio, metas-de-arrecadacao, metas-de-arrecadacao-por-fonte-de-recurso (+1) |
| `receita.marcadores` | anexo-18-demonstracao-dos-fluxos-de-caixa, prestacao-de-contas-siope-2019, prestacao-de-contas-siope-2020, prestacao-de-contas-siope-2021 (+6) |
| `receita.natureza.descricao` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv (+14) |
| `receita.natureza.id` | anexo-18-demonstracao-dos-fluxos-de-caixa, prestacao-de-contas-siope-2023, prestacao-de-contas-siope-2024, prestacao-de-contas-siope-2025 (+2) |
| `receita.natureza.lotesMarcadores` | balancete-da-receita |
| `receita.natureza.marcadores` | anexo-18-demonstracao-dos-fluxos-de-caixa, balancete-da-receita |
| `receita.natureza.naturezaReceitaPai.numero` | anexo-10-comparativo-da-receita-orcada-com-arrecadada, balancete-da-receita, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `receita.natureza.nivel` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, anexo-10-comparativo-da-receita-orcada-com-arrecadada (+12) |
| `receita.natureza.numero` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv (+18) |
| `receita.natureza.tipo` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, anexo-10-comparativo-da-receita-orcada-com-arrecadada (+7) |
| `receita.numero` | anexo-10-comparativo-da-receita-orcada-com-arrecadada, anexo-18-demonstracao-dos-fluxos-de-caixa, balancete-da-receita, demonstrativo-da-contribuicao-para-o-pasep (+2) |
| `receita.organograma.descricao` | balancete-da-receita |
| `receita.organograma.numero` | balancete-da-receita |
| `receita.tipo` | anexo-18-demonstracao-dos-fluxos-de-caixa |
| `recurso.descricao` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, anexo-12-balanco-orcamentario-relatorio (+17) |
| `recurso.id` | comparativo-orcamentario-x-financeiro-modelo-ii, metas-de-arrecadacao-por-fonte-de-recurso, previsao-e-execucao-da-receita-e-da-despesa |
| `recurso.marcadores` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, prestacao-de-contas-siope-2019, prestacao-de-contas-siope-2020 (+7) |
| `recurso.numero` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-10-comparativo-da-receita-orcada-com-arrecadada, anexo-12-balanco-orcamentario-relatorio (+19) |
| `recurso.recursoSuperavitFinanceiroAutomatico` | previsao-e-execucao-da-receita-e-da-despesa |
| `recurso.superavitFinanceiro` | previsao-e-execucao-da-receita-e-da-despesa |
| `recurso.tipo` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, comparativo-orcamentario-x-financeiro-modelo-ii, previsao-e-execucao-da-receita-e-da-despesa |
| `valorAlteracao` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, anexo-10-comparativo-da-receita-orcada-com-arrecadada (+18) |
| `valorPrevisto` | anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv, anexo-10-comparativo-da-receita-orcada-com-arrecadada (+19) |
| `valorRealizado` | anexo-01-demonstrativo-receita-e-despesa-segundo-as-categorias-economicas, anexo-01-tributos-arrecadados-artigo-2-inciso-i, anexo-02-receita-segundo-as-categorias-economicas, anexo-06-resultado-orcamentario-artigo-2o-inciso-xiv (+30) |

## Dados.contabilidade.v1.movimentacaoContabilDespesa

Usado em 9 exemplo(s): boletim-diario-da-despesa, consulta-movimentacao-de-recursos-para-exclusao, ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-bloqueio-pmr, nota-de-desbloqueio, nota-de-desbloqueio-itaguai, nota-de-desbloqueio-rj ...

| Campo | Visto em |
|---|---|
| `dataMovimentacao` | boletim-diario-da-despesa, consulta-movimentacao-de-recursos-para-exclusao, ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj |
| `despesa.acao.descricao` | boletim-diario-da-despesa |
| `despesa.acao.numero` | boletim-diario-da-despesa |
| `despesa.id` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `despesa.natureza.descricao` | boletim-diario-da-despesa |
| `despesa.natureza.numero` | boletim-diario-da-despesa, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `despesa.numero` | relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `entidade.id` | boletim-diario-da-despesa |
| `entidade.nome` | boletim-diario-da-despesa, consulta-movimentacao-de-recursos-para-exclusao |
| `exercicio.ano` | consulta-movimentacao-de-recursos-para-exclusao, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `id` | relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `marcadorEmpenho` | boletim-diario-da-despesa |
| `naturezaDespesa.id` | nota-de-bloqueio-pmr, nota-de-desbloqueio, nota-de-desbloqueio-itaguai, nota-de-desbloqueio-rj |
| `naturezaDespesa.nivel` | boletim-diario-da-despesa |
| `naturezaDespesa.numero` | boletim-diario-da-despesa, nota-de-bloqueio-pmr, nota-de-desbloqueio, nota-de-desbloqueio-itaguai (+2) |
| `naturezaDespesa.tipo` | nota-de-bloqueio-pmr, nota-de-desbloqueio, nota-de-desbloqueio-itaguai, nota-de-desbloqueio-rj |
| `naturezaDespesaEmpenho.descricao` | boletim-diario-da-despesa |
| `naturezaDespesaEmpenho.nivel` | boletim-diario-da-despesa |
| `naturezaDespesaEmpenho.numero` | boletim-diario-da-despesa, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `recursoDespesa.descricao` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj |
| `recursoDespesa.id` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj |
| `recursoDespesa.numero` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `recursoEmpenho.numero` | relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `tipoRegistro` | consulta-movimentacao-de-recursos-para-exclusao |
| `valorBloqueado` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `valorCreditoAlteracaoOrcamentaria` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-bloqueio-pmr, nota-de-desbloqueio (+3) |
| `valorDesbloqueado` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `valorEmpenhadoAnulado` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `valorEmpenhadoBruto` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, relatorio-de-solicitacoes-de-folha-de-pagamento-saldo-da-despesa |
| `valorOrcado` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-bloqueio-pmr, nota-de-desbloqueio (+3) |
| `valorOrigemAlteracaoOrcamentaria` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-bloqueio-pmr, nota-de-desbloqueio (+3) |

## Dados.contabilidade.v1.movimentacaoContabilDespesaExercicio

Usado em 1 exemplo(s): balancete-da-despesa

| Campo | Visto em |
|---|---|
| `despesa.id` | balancete-da-despesa |
| `despesa.marcadores` | balancete-da-despesa |
| `despesa.natureza.descricao` | balancete-da-despesa |
| `despesa.natureza.numero` | balancete-da-despesa |
| `despesa.numero` | balancete-da-despesa |
| `entidade.id` | balancete-da-despesa |
| `entidade.nome` | balancete-da-despesa |
| `marcadorEmpenho` | balancete-da-despesa |
| `mes` | balancete-da-despesa |
| `naturezaDespesa.descricao` | balancete-da-despesa |
| `naturezaDespesa.id` | balancete-da-despesa |
| `naturezaDespesa.nivel` | balancete-da-despesa |
| `naturezaDespesa.numero` | balancete-da-despesa |
| `naturezaDespesa.tipo` | balancete-da-despesa |
| `naturezaDespesaEmpenho.descricao` | balancete-da-despesa |
| `naturezaDespesaEmpenho.id` | balancete-da-despesa |
| `naturezaDespesaEmpenho.nivel` | balancete-da-despesa |
| `naturezaDespesaEmpenho.numero` | balancete-da-despesa |
| `naturezaDespesaEmpenho.tipo` | balancete-da-despesa |
| `tipoRegistro` | balancete-da-despesa |
| `valorBaixadoAnulado` | balancete-da-despesa |
| `valorEmpenhadoAnulado` | balancete-da-despesa |
| `valorLiquidadoAnulado` | balancete-da-despesa |
| `valorRetidoAnulado` | balancete-da-despesa |

## Dados.contabilidade.v1.movimentacaoContabilDespesaNatureza

Usado em 7 exemplo(s): 5-gera-dados-movimentacao-despesa-natureza, dados-de-funcoes, dados-de-projeto-atividade, dados-elementos, dados-orgao, dados-programas, dados-unidades

| Campo | Visto em |
|---|---|
| `despesa.funcao.numero` | dados-de-funcoes, dados-de-projeto-atividade, dados-elementos, dados-programas |
| `despesa.id` | 5-gera-dados-movimentacao-despesa-natureza, dados-de-funcoes, dados-de-projeto-atividade, dados-elementos (+3) |
| `despesa.organograma.numero` | dados-de-funcoes, dados-de-projeto-atividade, dados-elementos, dados-orgao (+2) |
| `despesa.programa.numero` | dados-de-projeto-atividade, dados-elementos, dados-programas |
| `entidade.id` | 5-gera-dados-movimentacao-despesa-natureza, dados-de-funcoes, dados-de-projeto-atividade, dados-elementos (+3) |
| `exercicio.ano` | 5-gera-dados-movimentacao-despesa-natureza, dados-de-funcoes, dados-de-projeto-atividade, dados-elementos (+3) |
| `id` | 5-gera-dados-movimentacao-despesa-natureza, dados-de-funcoes, dados-de-projeto-atividade, dados-elementos (+3) |
| `mes` | 5-gera-dados-movimentacao-despesa-natureza, dados-de-funcoes, dados-de-projeto-atividade, dados-elementos (+3) |
| `naturezaDespesa` | dados-de-funcoes, dados-de-projeto-atividade, dados-elementos, dados-orgao (+2) |

## Dados.contabilidade.v1.movimentacaoContabilEmpenho

Usado em 65 exemplo(s): 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio ...

| Campo | Visto em |
|---|---|
| `anoOrigemRestosPagar` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc (+15) |
| `dataMovimentacao` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa (+37) |
| `despesa.acao.descricao` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg |
| `despesa.acao.numero` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg |
| `despesa.funcao.descricao` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, pcg-deliberacao-285-modelo-20-quadro-f-2-despesas-custeadas-com-royalties-por-funcao |
| `despesa.funcao.numero` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, pcg-deliberacao-285-modelo-20-quadro-f-2-despesas-custeadas-com-royalties-por-funcao |
| `despesa.id` | indice-de-aplicacao-em-educacao-mde |
| `despesa.natureza.descricao` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `despesa.natureza.numero` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `despesa.numero` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg |
| `despesa.organograma.descricao` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg |
| `despesa.organograma.numero` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg |
| `despesa.programa.descricao` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg |
| `despesa.programa.numero` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg |
| `despesa.subfuncao.descricao` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg |
| `despesa.subfuncao.numero` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg |
| `empenho.credor.camposAdicionais.padrao.entDirPubInterno` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `empenho.credor.credorFisica.pessoaFisica.cpf` | relacao-de-empenhos-rj, relacao-de-empenhos-rj-apenas-valores-negativos, tcerj-deliberacao-248-08-inciso-vi, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete (+1) |
| `empenho.credor.credorJuridica.pessoaJuridica.cnpj` | relacao-de-empenhos-rj, relacao-de-empenhos-rj-apenas-valores-negativos, tcerj-deliberacao-248-08-inciso-vi, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete (+1) |
| `empenho.credor.id` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `empenho.credor.nome` | historico-de-empenhos-modelo-resumido-rj, relacao-de-empenhos-rj, relacao-de-empenhos-rj-apenas-valores-negativos, tcerj-deliberacao-248-08-inciso-vi |
| `empenho.credor.tipo` | relacao-de-empenhos-rj, relacao-de-empenhos-rj-apenas-valores-negativos, tcerj-deliberacao-248-08-inciso-vi |
| `empenho.data` | conferencia-de-empenhos-siope, historico-de-empenhos-modelo-resumido-rj, lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 (+9) |
| `empenho.despesa.funcao.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022, pcg-deliberacao-285-modelo-11-quadro-c-1-despesas-empenhadas-na-educacao, pcg-deliberacao-285-modelo-11-quadro-c-2-despesas-liquidadas-na-educacao (+1) |
| `empenho.despesa.id` | nota-de-empenho-com-itens, nota-de-empenho-com-no-da-despesa |
| `empenho.despesa.natureza.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `empenho.despesa.subfuncao.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022, pcg-deliberacao-285-modelo-11-quadro-c-1-despesas-empenhadas-na-educacao, pcg-deliberacao-285-modelo-11-quadro-c-2-despesas-liquidadas-na-educacao (+2) |
| `empenho.despesaLancada` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, relacao-de-empenhos |
| `empenho.divida.id` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg |
| `empenho.entidade.id` | lrf-restos-a-pagar-rj-2022 |
| `empenho.entidade.nome` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `empenho.especificacao` | conferencia-de-empenhos-siope, historico-de-empenhos-modelo-resumido-rj, relacao-de-empenho-com-historico, relacao-de-empenhos (+3) |
| `empenho.exercicio.ano` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, dados-empenhos-anteriores (+6) |
| `empenho.id` | conferencia-de-empenhos-siope, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, dados-empenhos-anteriores, execucao-da-despesa-de-emendas-parlamentares (+19) |
| `empenho.identificador` | conferencia-de-empenhos-siope, relacao-de-empenho-com-historico, relacao-de-empenhos, relacao-de-empenhos-rj (+2) |
| `empenho.natureza.descricao` | anexo-18-demonstracao-dos-fluxos-de-caixa |
| `empenho.natureza.id` | anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio-2, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio-3 |
| `empenho.natureza.nivel` | anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio-2, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio-3 |
| `empenho.natureza.numero` | anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio-2, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio-3 |
| `empenho.natureza.tipo` | anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio-2, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio-3 |
| `empenho.numero` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `empenho.numeroCadastro.numero` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, conferencia-de-empenhos-siope, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar (+11) |
| `empenho.recursoVinculo.recurso.camposAdicionais.padrao.recursos_tce` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, pcg-deliberacao-285-modelo-11-quadro-c-1-despesas-empenhadas-na-educacao, pcg-deliberacao-285-modelo-11-quadro-c-2-despesas-liquidadas-na-educacao, pcg-deliberacao-285-modelo-11-quadro-c-3-despesas-pagas-na-educacao (+5) |
| `empenho.recursoVinculo.recurso.configuracao.id` | custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar |
| `empenho.recursoVinculo.recurso.descricao` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, lrf-restos-a-pagar-rj (+2) |
| `empenho.recursoVinculo.recurso.id` | indice-de-aplicacao-em-educacao-mde |
| `empenho.recursoVinculo.recurso.marcadores` | tcerj-deliberacao-248-08-inciso-v |
| `empenho.recursoVinculo.recurso.numero` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar (+6) |
| `empenho.recursoVinculo.recurso.tipo` | custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, tcerj-deliberacao-248-08-inciso-v |
| `empenho.recursoVinculoDetalhamento.recurso.id` | indice-de-aplicacao-em-educacao-mde |
| `empenho.tipo` | conferencia-de-empenhos-siope, historico-de-empenhos-modelo-resumido-rj, relacao-de-empenho-com-historico, relacao-de-empenhos (+3) |
| `empenho.valor` | conferencia-de-empenhos-siope, relacao-de-empenho-com-historico, relacao-de-empenhos |
| `entidade.id` | anexo-13-balanco-financeiro-2018, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio-2 (+12) |
| `entidade.nome` | anexo-13-balanco-financeiro-2018, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio-2 (+12) |
| `exercicio.ano` | anexo-13-balanco-financeiro-2018, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio-2 (+14) |
| `id` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaDespesaEmpenho.descricao` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaDespesaEmpenho.numero` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties (+10) |
| `recursoEmpenho.camposAdicionais.padrao.recursos_tce` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por |
| `recursoEmpenho.configuracao.id` | custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar |
| `recursoEmpenho.descricao` | custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar |
| `recursoEmpenho.id` | indice-de-aplicacao-em-educacao-mde |
| `recursoEmpenho.numero` | 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar |
| `recursoEmpenho.tipo` | custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar |
| `tipoRegistro` | anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por, anexo-i-g-balanco-orcamentario-despesas-orcamentarias-sub-quadro-execucao-de-restos-a-pagar-por-relatorio (+36) |
| `valorBaixadoAnulado` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep (+13) |
| `valorBaixadoBruto` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep (+13) |
| `valorCanceladoRestosPagarNaoProcessados` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep (+4) |
| `valorCanceladoRestosPagarNaoProcessadosEmLiquidacao` | custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj, indice-de-aplicacao-em-educacao-mde (+2) |
| `valorCanceladoRestosPagarProcessados` | custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj, indice-de-aplicacao-em-educacao-mde (+2) |
| `valorEmLiquidadoAnulado` | custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete (+1) |
| `valorEmLiquidadoBruto` | custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete (+1) |
| `valorEmpenhadoAnulado` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep (+14) |
| `valorEmpenhadoBruto` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep (+14) |
| `valorInscritoRestosPagarNaoProcessados` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep (+7) |
| `valorInscritoRestosPagarNaoProcessadosEmLiquidacao` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep (+5) |
| `valorInscritoRestosPagarProcessados` | 2-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-2-mg, 2-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-2-mg, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep (+7) |
| `valorLiquidadoAnulado` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep (+12) |
| `valorLiquidadoBruto` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep (+12) |
| `valorPagoAnuladoRestosPagarNaoProcessados` | anexo-18-demonstracao-dos-fluxos-de-caixa, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj (+5) |
| `valorPagoAnuladoRestosPagarProcessados` | anexo-18-demonstracao-dos-fluxos-de-caixa, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj (+5) |
| `valorPagoRestosPagarNaoProcessados` | anexo-18-demonstracao-dos-fluxos-de-caixa, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj (+5) |
| `valorPagoRestosPagarProcessados` | anexo-18-demonstracao-dos-fluxos-de-caixa, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj (+5) |
| `valorRetidoAnulado` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep (+13) |
| `valorRetidoBruto` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, demonstrativo-da-contribuicao-para-o-pasep (+13) |
| `valorSubempenhadoAnulado` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `valorSubempenhadoBruto` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |

## Dados.contabilidade.v1.movimentacaoContabilReceita

Usado em 5 exemplo(s): boletim-diario-da-receita, dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj, pcg-deliberacao-285-modelo-21-quadro-f-3-aplicacao-de-recursos-dos-royalties-pre-sal

| Campo | Visto em |
|---|---|
| `bimestre` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `dataMovimentacao` | boletim-diario-da-receita, dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `entidade.id` | boletim-diario-da-receita, dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `entidade.nome` | boletim-diario-da-receita |
| `exercicio.ano` | boletim-diario-da-receita, dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `id` | dados-de-receita-diario |
| `mes` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaReceita.descricao` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaReceita.id` | dados-de-receita-diario |
| `naturezaReceita.numero` | dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `naturezaReceita.tipo` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `quadrimestre` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `receita.id` | dados-de-receita-diario |
| `receita.loa.exercicio.ano` | dados-de-receita-diario |
| `receita.loa.id` | dados-de-receita-diario |
| `receita.natureza.descricao` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `receita.natureza.id` | dados-de-receita-diario |
| `receita.natureza.numero` | dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `receita.numero` | dados-de-receita-diario |
| `receita.organograma.numero` | dados-de-receita-diario |
| `recurso.id` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `recurso.numero` | dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `semestre` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `tipoRegistro` | boletim-diario-da-receita, dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `trimestre` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `valorAlteracaoDeducaoImpactoAumentativo` | dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `valorAlteracaoDeducaoImpactoDiminutivo` | dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `valorAlteracaoReceitaImpactoAumentativo` | dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `valorAlteracaoReceitaImpactoDiminutivo` | dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `valorAnuladoArrecadadoRetencaoLiquidacao` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `valorAnuladoArrecadadoRetencaoPagamento` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `valorAnuladoArrecadadoRetencaoTotal` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj, pcg-deliberacao-285-modelo-21-quadro-f-3-aplicacao-de-recursos-dos-royalties-pre-sal |
| `valorArrecadado` | boletim-diario-da-receita, dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj (+1) |
| `valorArrecadadoAnulado` | boletim-diario-da-receita, dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj (+1) |
| `valorArrecadadoAnuladoDeducao` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj, pcg-deliberacao-285-modelo-21-quadro-f-3-aplicacao-de-recursos-dos-royalties-pre-sal |
| `valorArrecadadoDeducao` | dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj, pcg-deliberacao-285-modelo-21-quadro-f-3-aplicacao-de-recursos-dos-royalties-pre-sal |
| `valorArrecadadoRetencaoLiquidacao` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `valorArrecadadoRetencaoPagamento` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `valorArrecadadoRetencaoTotal` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj, pcg-deliberacao-285-modelo-21-quadro-f-3-aplicacao-de-recursos-dos-royalties-pre-sal |
| `valorDevolucaoReceita` | demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `valorOrcado` | dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |
| `valorOrcadoDeducao` | dados-de-receita-diario, demonstrativo-da-contribuicao-para-o-pasep, demonstrativo-da-contribuicao-para-o-pasep-rj |

## Dados.contabilidade.v1.movimentacaoContabilReceitaNatureza

Usado em 2 exemplo(s): dados-arrecadacoes, relacao-de-excesso-de-arrecadacao

| Campo | Visto em |
|---|---|
| `entidade.id` | dados-arrecadacoes, relacao-de-excesso-de-arrecadacao |
| `exercicio.ano` | dados-arrecadacoes, relacao-de-excesso-de-arrecadacao |
| `id` | dados-arrecadacoes, relacao-de-excesso-de-arrecadacao |
| `mes` | dados-arrecadacoes, relacao-de-excesso-de-arrecadacao |
| `naturezaReceita.numero` | relacao-de-excesso-de-arrecadacao |
| `naturezaReceita.tipo` | relacao-de-excesso-de-arrecadacao |
| `receita.id` | dados-arrecadacoes |
| `receita.numero` | relacao-de-excesso-de-arrecadacao |
| `recurso.descricao` | relacao-de-excesso-de-arrecadacao |
| `recurso.numero` | relacao-de-excesso-de-arrecadacao |
| `valorArrecadado` | relacao-de-excesso-de-arrecadacao |
| `valorArrecadadoAteMes` | relacao-de-excesso-de-arrecadacao |
| `valorOrcado` | relacao-de-excesso-de-arrecadacao |
| `valorOrcadoAtualizado` | relacao-de-excesso-de-arrecadacao |

## Dados.contabilidade.v1.movimentacaoDivida

Usado em 2 exemplo(s): anexo-16-demonstracao-da-divida-fundada-interna-externa, balanco-da-execucao-orcamentaria-e-financeira

| Campo | Visto em |
|---|---|
| `divida.ato.dataSancao` | balanco-da-execucao-orcamentaria-e-financeira |
| `divida.ato.id` | balanco-da-execucao-orcamentaria-e-financeira |
| `divida.ato.numero` | balanco-da-execucao-orcamentaria-e-financeira |
| `divida.data` | balanco-da-execucao-orcamentaria-e-financeira |
| `divida.id` | balanco-da-execucao-orcamentaria-e-financeira |
| `divida.marcadores` | balanco-da-execucao-orcamentaria-e-financeira |
| `divida.numero` | balanco-da-execucao-orcamentaria-e-financeira |
| `divida.tipo.complemento` | balanco-da-execucao-orcamentaria-e-financeira |
| `divida.tipo.tipo` | balanco-da-execucao-orcamentaria-e-financeira |
| `divida.valor` | balanco-da-execucao-orcamentaria-e-financeira |
| `entidade.id` | anexo-16-demonstracao-da-divida-fundada-interna-externa, balanco-da-execucao-orcamentaria-e-financeira |
| `exercicio.ano` | anexo-16-demonstracao-da-divida-fundada-interna-externa, balanco-da-execucao-orcamentaria-e-financeira |
| `mes` | anexo-16-demonstracao-da-divida-fundada-interna-externa, balanco-da-execucao-orcamentaria-e-financeira |
| `precatorio.ato.dataSancao` | balanco-da-execucao-orcamentaria-e-financeira |
| `precatorio.ato.id` | balanco-da-execucao-orcamentaria-e-financeira |
| `precatorio.ato.numero` | balanco-da-execucao-orcamentaria-e-financeira |
| `precatorio.data` | balanco-da-execucao-orcamentaria-e-financeira |
| `precatorio.id` | balanco-da-execucao-orcamentaria-e-financeira |
| `precatorio.marcadores` | balanco-da-execucao-orcamentaria-e-financeira |
| `precatorio.numero` | balanco-da-execucao-orcamentaria-e-financeira |
| `precatorio.tipo.tipo` | balanco-da-execucao-orcamentaria-e-financeira |
| `precatorio.valor` | balanco-da-execucao-orcamentaria-e-financeira |
| `tipoDivida` | anexo-16-demonstracao-da-divida-fundada-interna-externa, balanco-da-execucao-orcamentaria-e-financeira |
| `tipoRegistro` | anexo-16-demonstracao-da-divida-fundada-interna-externa, balanco-da-execucao-orcamentaria-e-financeira |
| `valorArrecadadoExt` | balanco-da-execucao-orcamentaria-e-financeira |
| `valorArrecadadoOrc` | balanco-da-execucao-orcamentaria-e-financeira |
| `valorCancelado` | balanco-da-execucao-orcamentaria-e-financeira |
| `valorEmLiquidado` | balanco-da-execucao-orcamentaria-e-financeira |
| `valorEmpenhado` | balanco-da-execucao-orcamentaria-e-financeira |
| `valorIncorporado` | balanco-da-execucao-orcamentaria-e-financeira |
| `valorLiquidado` | balanco-da-execucao-orcamentaria-e-financeira |
| `valorPago` | balanco-da-execucao-orcamentaria-e-financeira |
| `valorReconhecido` | balanco-da-execucao-orcamentaria-e-financeira |

## Dados.contabilidade.v1.movimentacaoDividaDiaria

Usado em 2 exemplo(s): relatorio-de-dividas-fundadas-e-precatorios, vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil

| Campo | Visto em |
|---|---|
| `dataMovimentacao` | relatorio-de-dividas-fundadas-e-precatorios |
| `divida.id` | relatorio-de-dividas-fundadas-e-precatorios, vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `divida.numero` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `divida.tipo.tipo` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `exercicio.ano` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `precatorio.id` | relatorio-de-dividas-fundadas-e-precatorios, vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `precatorio.numero` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `tipoDivida` | relatorio-de-dividas-fundadas-e-precatorios |
| `tipoRegistro` | relatorio-de-dividas-fundadas-e-precatorios, vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `valorArrecadadoExt` | relatorio-de-dividas-fundadas-e-precatorios, vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `valorArrecadadoOrc` | relatorio-de-dividas-fundadas-e-precatorios, vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `valorCancelado` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `valorEmLiquidado` | relatorio-de-dividas-fundadas-e-precatorios |
| `valorEmpenhado` | relatorio-de-dividas-fundadas-e-precatorios |
| `valorIncorporado` | relatorio-de-dividas-fundadas-e-precatorios, vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `valorLiquidado` | relatorio-de-dividas-fundadas-e-precatorios |
| `valorPago` | relatorio-de-dividas-fundadas-e-precatorios, vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `valorReconhecido` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |

## Dados.contabilidade.v1.movimentacaoDividaPrecatorio

Usado em 1 exemplo(s): vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil

| Campo | Visto em |
|---|---|
| `acrescimento` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `data` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `divida.id` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `divida.numero` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `divida.tipo.tipo` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `dividaReconhecida` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `exercicio.ano` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `id` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `precatorio.id` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `precatorio.numero` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `tipo` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |
| `valor` | vdc-g17-saldo-da-divida-precatorio-fisico-versus-saldo-da-divida-precatorio-contabil |

## Dados.contabilidade.v1.movimentacoesRecursos

Usado em 6 exemplo(s): consulta-movimentacao-de-recursos-para-exclusao, extrato-de-recursos, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil, vdc-g14-saldo-extraorcamentario-de-pagamentos-antecipados-fisico-versus-contabil, vdc-g16-cadastros-de-recursos-de-sf-superavit-financeiro-inconsistentes

| Campo | Visto em |
|---|---|
| `data` | consulta-movimentacao-de-recursos-para-exclusao, extrato-de-recursos, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil (+1) |
| `enquadramento` | extrato-de-recursos |
| `entidade.nome` | consulta-movimentacao-de-recursos-para-exclusao |
| `exercicio.ano` | consulta-movimentacao-de-recursos-para-exclusao, extrato-de-recursos |
| `fator` | vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil, vdc-g14-saldo-extraorcamentario-de-pagamentos-antecipados-fisico-versus-contabil |
| `id` | vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil, vdc-g14-saldo-extraorcamentario-de-pagamentos-antecipados-fisico-versus-contabil |
| `idRegistro` | extrato-de-recursos, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil, vdc-g14-saldo-extraorcamentario-de-pagamentos-antecipados-fisico-versus-contabil |
| `receitaExtraExercicio.receitaExtra.descricao` | extrato-de-recursos |
| `receitaExtraExercicio.receitaExtra.tipo` | vdc-g14-saldo-extraorcamentario-de-pagamentos-antecipados-fisico-versus-contabil |
| `recurso.descricao` | extrato-de-recursos |
| `recurso.id` | extrato-de-recursos, vdc-g16-cadastros-de-recursos-de-sf-superavit-financeiro-inconsistentes |
| `recurso.numero` | extrato-de-recursos |
| `retencaoExercicio.retencao.descricao` | extrato-de-recursos |
| `retencaoExercicio.retencao.pagamentoAntecipado` | vdc-g14-saldo-extraorcamentario-de-pagamentos-antecipados-fisico-versus-contabil |
| `tipoConta` | extrato-de-recursos |
| `tipoRegistro` | consulta-movimentacao-de-recursos-para-exclusao, extrato-de-recursos, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil (+1) |
| `valor` | extrato-de-recursos, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil, vdc-g14-saldo-extraorcamentario-de-pagamentos-antecipados-fisico-versus-contabil |

## Dados.contabilidade.v1.naturezasDespesas

Usado em 5 exemplo(s): balanco-da-execucao-orcamentaria-e-financeira, componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-elementos, exportar-saldos-para-prefeitura, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio

| Campo | Visto em |
|---|---|
| `descricao` | balanco-da-execucao-orcamentaria-e-financeira, componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-elementos, exportar-saldos-para-prefeitura |
| `id` | componente-bth-contabil-utilitarios-auxiliar-cadastral, exportar-saldos-para-prefeitura, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `marcadores` | componente-bth-contabil-utilitarios-auxiliar-cadastral |
| `nivel` | componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-elementos, exportar-saldos-para-prefeitura |
| `numero` | balanco-da-execucao-orcamentaria-e-financeira, componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-elementos, exportar-saldos-para-prefeitura |
| `tipo` | componente-bth-contabil-utilitarios-auxiliar-cadastral, exportar-saldos-para-prefeitura |

## Dados.contabilidade.v1.naturezasReceitas

Usado em 5 exemplo(s): componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-rubrica, metas-de-arrecadacao, replicacao-do-desmembramento-da-receita, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb

| Campo | Visto em |
|---|---|
| `descricao` | componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-rubrica, replicacao-do-desmembramento-da-receita, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `id` | componente-bth-contabil-utilitarios-auxiliar-cadastral, replicacao-do-desmembramento-da-receita, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `marcadores` | componente-bth-contabil-utilitarios-auxiliar-cadastral |
| `nivel` | componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-rubrica, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `numero` | componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-rubrica, replicacao-do-desmembramento-da-receita, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `numeroFormatado` | replicacao-do-desmembramento-da-receita |
| `numeroFormatadoReduzido` | replicacao-do-desmembramento-da-receita |
| `tipo` | componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-rubrica, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |

## Dados.contabilidade.v1.niveisConfiguracoesAcoes

Usado em 25 exemplo(s): balancete-da-despesa, balancete-da-despesa-detalhado-rj, balancete-da-despesa-rj, componente-util-filtro-nivel-conteudo, extrato-da-despesa, ficha-orcamentaria, quadro-de-detalhamento-de-despesa-qdd-pmpr, quadro-de-detalhamento-de-despesa-qdd-pmr ...

| Campo | Visto em |
|---|---|
| `descricao` | balancete-da-despesa, balancete-da-despesa-detalhado-rj, balancete-da-despesa-rj, componente-util-filtro-nivel-conteudo (+18) |
| `digitos` | balancete-da-despesa, balancete-da-despesa-detalhado-rj, balancete-da-despesa-rj, componente-util-filtro-nivel-conteudo (+21) |
| `nivel` | balancete-da-despesa, balancete-da-despesa-detalhado-rj, balancete-da-despesa-rj, componente-util-filtro-nivel-conteudo (+21) |
| `separador` | balancete-da-despesa-detalhado-rj, balancete-da-despesa-rj, quadro-de-detalhamento-de-despesa-qdd-pmpr, quadro-de-detalhamento-de-despesa-qdd-pmr (+1) |

## Dados.contabilidade.v1.niveisOrganogramas

Usado em 38 exemplo(s): anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas-relatorio, anexo-02-resumo-geral-da-despesa, anexo-04-despesas-fixadas-artigo-2o-inciso-x, anexo-05-despesa-autorizadas-e-realizadas-artigo-2o-inciso-xii, anexo-06-programa-de-trabalho-por-orgao-e-unidade-orcamentaria, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj ...

| Campo | Visto em |
|---|---|
| `configuracao.id` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas-relatorio, anexo-02-resumo-geral-da-despesa, anexo-04-despesas-fixadas-artigo-2o-inciso-x (+4) |
| `descricao` | balancete-bancario, balancete-da-despesa, balancete-da-despesa-detalhado-rj, balancete-da-despesa-rj (+24) |
| `digitos` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas-relatorio, anexo-02-resumo-geral-da-despesa, anexo-04-despesas-fixadas-artigo-2o-inciso-x (+34) |
| `nivel` | anexo-02-natureza-da-despesa-segundo-as-categorias-economicas, anexo-02-natureza-da-despesa-segundo-as-categorias-economicas-relatorio, anexo-02-resumo-geral-da-despesa, anexo-04-despesas-fixadas-artigo-2o-inciso-x (+33) |
| `separador` | componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud |

## Dados.contabilidade.v1.niveisRecursos

Usado em 31 exemplo(s): balancete-bancario, balancete-da-despesa, balancete-da-despesa-detalhado-rj, balancete-da-despesa-rj, balancete-da-receita, balancete-dos-recursos, componente-bth-contabil-utilitarios-auxiliar-cadastral, componente-custom-utilitarios-formatacoes-contabil ...

| Campo | Visto em |
|---|---|
| `descricao` | balancete-bancario, balancete-da-despesa, balancete-da-despesa-detalhado-rj, balancete-da-despesa-rj (+25) |
| `digitos` | balancete-bancario, balancete-da-despesa, balancete-da-despesa-detalhado-rj, balancete-da-despesa-rj (+27) |
| `id` | componente-bth-contabil-utilitarios-auxiliar-cadastral, plano-de-contas-e-ementarios |
| `nivel` | balancete-bancario, balancete-da-despesa, balancete-da-despesa-detalhado-rj, balancete-da-despesa-rj (+25) |
| `separador` | componente-bth-contabil-utilitarios-auxiliar-cadastral, componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud, plano-de-contas-e-ementarios |

## Dados.contabilidade.v1.nivelConfiguracaoPlanoContas

Usado em 3 exemplo(s): componente-custom-utilitarios-formatacoes-contabil, vdc-g22-saldos-de-contas-contabeis-invertidos-7o-nivel, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias

| Campo | Visto em |
|---|---|
| `configuracao.id` | vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |
| `descricao` | vdc-g22-saldos-de-contas-contabeis-invertidos-7o-nivel |
| `digitos` | componente-custom-utilitarios-formatacoes-contabil, vdc-g22-saldos-de-contas-contabeis-invertidos-7o-nivel, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias |
| `id` | vdc-g22-saldos-de-contas-contabeis-invertidos-7o-nivel |
| `nivel` | vdc-g22-saldos-de-contas-contabeis-invertidos-7o-nivel |
| `separador` | componente-custom-utilitarios-formatacoes-contabil |

## Dados.contabilidade.v1.nivelNaturezaDespesa

Usado em 5 exemplo(s): componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud, dados-parametros, nota-de-empenho-folha-de-pagamento, plano-de-contas-e-ementarios

| Campo | Visto em |
|---|---|
| `descricao` | plano-de-contas-e-ementarios |
| `digitos` | componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud, dados-parametros, plano-de-contas-e-ementarios |
| `id` | plano-de-contas-e-ementarios |
| `nivel` | dados-parametros, nota-de-empenho-folha-de-pagamento, plano-de-contas-e-ementarios |
| `separador` | componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud, dados-parametros, plano-de-contas-e-ementarios |

## Dados.contabilidade.v1.nivelNaturezaReceita

Usado em 5 exemplo(s): componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud, dados-parametros, plano-de-contas-e-ementarios, relacao-de-arrecadacao

| Campo | Visto em |
|---|---|
| `descricao` | plano-de-contas-e-ementarios |
| `digitos` | componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud, dados-parametros, plano-de-contas-e-ementarios (+1) |
| `id` | plano-de-contas-e-ementarios |
| `nivel` | dados-parametros, plano-de-contas-e-ementarios |
| `separador` | componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud, dados-parametros, plano-de-contas-e-ementarios (+1) |

## Dados.contabilidade.v1.operacoesBancarias

Usado em 5 exemplo(s): anexo-13-balanco-financeiro-2018, componente-utilitarios-contabil-cloud, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, quadro-demonstrativo-do-comportamento-orcamentario-e-financeiro, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos

| Campo | Visto em |
|---|---|
| `id` | anexo-13-balanco-financeiro-2018, componente-utilitarios-contabil-cloud, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `operacaoBancaria.entidade.id` | anexo-13-balanco-financeiro-2018, componente-utilitarios-contabil-cloud, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `operacaoBancaria.entidade.nome` | anexo-13-balanco-financeiro-2018, componente-utilitarios-contabil-cloud, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `operacaoBancaria.exercicio.ano` | anexo-13-balanco-financeiro-2018, componente-utilitarios-contabil-cloud, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, quadro-demonstrativo-do-comportamento-orcamentario-e-financeiro (+1) |
| `operacaoBancaria.id` | quadro-demonstrativo-do-comportamento-orcamentario-e-financeiro, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `operacaoBancaria.valor` | quadro-demonstrativo-do-comportamento-orcamentario-e-financeiro, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |

## Dados.contabilidade.v1.ordenadoresDespesas

Usado em 5 exemplo(s): componente-util-sigfis-funcoes-2026, extrato-das-prestacoes-de-contas, nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria, pedro-c-checando-liquidacoes-do-sigfis

| Campo | Visto em |
|---|---|
| `camposAdicionais.padrao.unidade_tce` | componente-util-sigfis-funcoes-2026 |
| `cnpj` | componente-util-sigfis-funcoes-2026 |
| `dataFinal` | componente-util-sigfis-funcoes-2026, extrato-das-prestacoes-de-contas, nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria (+1) |
| `dataInicial` | componente-util-sigfis-funcoes-2026, extrato-das-prestacoes-de-contas, nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria |
| `id` | componente-util-sigfis-funcoes-2026 |
| `motivo` | extrato-das-prestacoes-de-contas, nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria |
| `nome` | componente-util-sigfis-funcoes-2026 |
| `organogramaOrdenador.ordenador.cpf` | componente-util-sigfis-funcoes-2026, extrato-das-prestacoes-de-contas, nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria (+1) |
| `organogramaOrdenador.ordenador.nome` | componente-util-sigfis-funcoes-2026, extrato-das-prestacoes-de-contas, nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria |
| `organogramaOrdenador.organograma.descricao` | componente-util-sigfis-funcoes-2026 |
| `organogramaOrdenador.organograma.id` | extrato-das-prestacoes-de-contas, nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria |
| `organogramaOrdenador.organograma.numero` | componente-util-sigfis-funcoes-2026 |

## Dados.contabilidade.v1.organogramas

Usado em 37 exemplo(s): anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-bancario, balancete-da-despesa, balancete-da-receita, balancete-dos-recursos, conferencia-de-empenhos-siope, dados-cadastro-orgao ...

| Campo | Visto em |
|---|---|
| `configuracao.descricao` | relacao-de-organogramas |
| `configuracao.id` | balancete-da-despesa, balancete-dos-recursos, conferencia-de-empenhos-siope, extrato-da-despesa (+23) |
| `descricao` | balancete-da-despesa, balancete-dos-recursos, conferencia-de-empenhos-siope, dados-cadastro-orgao (+26) |
| `id` | balancete-da-receita, dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias, relacao-de-organogramas (+1) |
| `nivel` | anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, balancete-da-despesa, balancete-da-receita (+27) |
| `numero` | balancete-bancario, balancete-da-despesa, balancete-da-receita, balancete-dos-recursos (+29) |
| `numeroFormatado` | balancete-da-despesa, balancete-da-receita, balancete-dos-recursos, conferencia-de-empenhos-siope (+26) |
| `numeroFormatadoReduzido` | balancete-bancario, balancete-da-despesa, balancete-da-receita, balancete-dos-recursos (+25) |
| `organogramaPai.configuracao.id` | nota-de-empenho-folha-de-pagamento |
| `organogramaPai.descricao` | nota-de-empenho-folha-de-pagamento |
| `organogramaPai.id` | balancete-da-receita, relacao-de-organogramas |
| `organogramaPai.nivel` | nota-de-empenho-folha-de-pagamento |
| `organogramaPai.numero` | nota-de-empenho-folha-de-pagamento |
| `organogramaPai.numeroFormatado` | balancete-da-receita, nota-de-empenho-folha-de-pagamento, relacao-de-organogramas |
| `organogramaPai.numeroFormatadoReduzido` | nota-de-empenho-folha-de-pagamento |
| `organogramaPai.organogramaPai.configuracao.id` | nota-de-empenho-folha-de-pagamento |
| `organogramaPai.organogramaPai.descricao` | nota-de-empenho-folha-de-pagamento |
| `organogramaPai.organogramaPai.nivel` | nota-de-empenho-folha-de-pagamento |
| `organogramaPai.organogramaPai.numero` | nota-de-empenho-folha-de-pagamento |
| `organogramaPai.organogramaPai.numeroFormatado` | nota-de-empenho-folha-de-pagamento |
| `organogramaPai.organogramaPai.numeroFormatadoReduzido` | nota-de-empenho-folha-de-pagamento |
| `tipoAdministracao.descricao` | relacao-de-organogramas |
| `tipoAdministracao.poder` | dados-cadastro-orgao |
| `tipoAdministracao.tipo` | relacao-de-organogramas |

## Dados.contabilidade.v1.organogramasDistribuicaoSuperavitFinanceiro

Usado em 1 exemplo(s): balancete-dos-recursos

| Campo | Visto em |
|---|---|
| `distribuicaoSuperavitFinanceiro.contaBancariaEntidade.conta.digito` | balancete-dos-recursos |
| `distribuicaoSuperavitFinanceiro.contaBancariaEntidade.conta.numero` | balancete-dos-recursos |
| `distribuicaoSuperavitFinanceiro.contaBancariaEntidade.descricao` | balancete-dos-recursos |
| `distribuicaoSuperavitFinanceiro.contaBancariaEntidade.id` | balancete-dos-recursos |
| `distribuicaoSuperavitFinanceiro.entidade.id` | balancete-dos-recursos |
| `distribuicaoSuperavitFinanceiro.exercicio.ano` | balancete-dos-recursos |
| `distribuicaoSuperavitFinanceiro.id` | balancete-dos-recursos |
| `distribuicaoSuperavitFinanceiro.recurso.descricao` | balancete-dos-recursos |
| `distribuicaoSuperavitFinanceiro.recurso.id` | balancete-dos-recursos |
| `distribuicaoSuperavitFinanceiro.recurso.numero` | balancete-dos-recursos |
| `distribuicaoSuperavitFinanceiro.recurso.superavitFinanceiro` | balancete-dos-recursos |
| `distribuicaoSuperavitFinanceiro.valor` | balancete-dos-recursos |

## Dados.contabilidade.v1.origemClassificacaoAnulacaoDespesaExtra

Usado em 1 exemplo(s): extrato-extraorcamentario

| Campo | Visto em |
|---|---|
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.data` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.exercicio.ano` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.motivo` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.id` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.nome` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.estadoCadastro.prontoOuEmConversao` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.exercicio.ano` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.id` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.numeroCadastro.numero` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.numeroCadastro.numero` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.id` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.vinculoOrigem.despesaExtra.exercicio.ano` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.vinculoOrigem.despesaExtra.numeroCadastro.numero` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.vinculoOrigem.id` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.descricao` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.id` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.descricao` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.id` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.pagamentoAntecipado` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.tipo` | extrato-extraorcamentario |
| `recursoVinculo.id` | extrato-extraorcamentario |
| `recursoVinculo.recurso.descricao` | extrato-extraorcamentario |
| `recursoVinculo.recurso.id` | extrato-extraorcamentario |
| `recursoVinculo.recurso.numero` | extrato-extraorcamentario |
| `recursoVinculo.recurso.superavitFinanceiro` | extrato-extraorcamentario |
| `recursoVinculo.recursoVinculoOrigem.id` | extrato-extraorcamentario |
| `recursoVinculo.valor` | extrato-extraorcamentario |

## Dados.contabilidade.v1.origemExtra

Usado em 2 exemplo(s): extrato-extraorcamentario, implantacao-descarte-automatico-de-origens-da-despesa-extra

| Campo | Visto em |
|---|---|
| `classificacaoDespesaExtra.despesaExtra.id` | implantacao-descarte-automatico-de-origens-da-despesa-extra |
| `data` | implantacao-descarte-automatico-de-origens-da-despesa-extra |
| `entidade.id` | implantacao-descarte-automatico-de-origens-da-despesa-extra |
| `exercicio.ano` | implantacao-descarte-automatico-de-origens-da-despesa-extra |
| `idClassificacao` | implantacao-descarte-automatico-de-origens-da-despesa-extra |
| `recursoVinculo.id` | extrato-extraorcamentario, implantacao-descarte-automatico-de-origens-da-despesa-extra |
| `tipoClassificacao` | implantacao-descarte-automatico-de-origens-da-despesa-extra |
| `valor` | implantacao-descarte-automatico-de-origens-da-despesa-extra |

## Dados.contabilidade.v1.origensClassificacoesDespesasExtras

Usado em 17 exemplo(s): balancete-da-despesa, e-sfinge-csb-con200-relacao-de-recursos-diferentes-baixa-x-origem, extrato-extraorcamentario, nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra, nota-de-despesa-extra-com-origem, nota-de-despesa-extra-modelo-2, nota-de-despesa-extra-pmr ...

| Campo | Visto em |
|---|---|
| `classificacaoDespesaExtra.despesaExtra.baixa.data` | extrato-extraorcamentario, pca-municipal-modelo-38 |
| `classificacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf` | extrato-extraorcamentario, relacao-de-despesa-extra |
| `classificacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj` | extrato-extraorcamentario, relacao-de-despesa-extra |
| `classificacaoDespesaExtra.despesaExtra.credor.id` | extrato-extraorcamentario, relacao-de-despesa-extra |
| `classificacaoDespesaExtra.despesaExtra.credor.nome` | extrato-extraorcamentario, relacao-de-despesa-extra |
| `classificacaoDespesaExtra.despesaExtra.credor.tipo` | relacao-de-despesa-extra |
| `classificacaoDespesaExtra.despesaExtra.data` | extrato-extraorcamentario |
| `classificacaoDespesaExtra.despesaExtra.especificacao` | extrato-extraorcamentario, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `classificacaoDespesaExtra.despesaExtra.id` | balancete-da-despesa, e-sfinge-csb-con200-relacao-de-recursos-diferentes-baixa-x-origem, relacao-de-despesa-extra, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj (+2) |
| `classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero` | e-sfinge-csb-con200-relacao-de-recursos-diferentes-baixa-x-origem, extrato-extraorcamentario, pca-municipal-modelo-38, relacao-de-despesa-extra |
| `classificacaoDespesaExtra.despesaExtra.paga` | pca-municipal-modelo-38 |
| `classificacaoDespesaExtra.entidade.id` | pca-municipal-modelo-38 |
| `classificacaoDespesaExtra.entidade.nome` | pca-municipal-modelo-38 |
| `classificacaoDespesaExtra.id` | extrato-extraorcamentario, relacao-de-pagamentos-consignacao-e-retencao |
| `classificacaoDespesaExtra.retencao.descricao` | extrato-extraorcamentario, pca-municipal-modelo-38, relacao-de-despesa-extra |
| `classificacaoDespesaExtra.retencao.id` | extrato-extraorcamentario, relacao-de-despesa-extra |
| `classificacaoDespesaExtra.retencao.pagamentoAntecipado` | extrato-extraorcamentario |
| `classificacaoDespesaExtra.retencao.tipo` | extrato-extraorcamentario |
| `classificacaoDespesaExtra.tipo` | balancete-da-despesa |
| `classificacaoDespesaExtra.valor` | pca-municipal-modelo-38 |
| `despesaExtraOrigem.especificacao` | relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `despesaExtraOrigem.exercicio.ano` | extrato-extraorcamentario |
| `despesaExtraOrigem.numeroCadastro.numero` | extrato-extraorcamentario, nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra, nota-de-despesa-extra-com-origem (+4) |
| `id` | pedro-c-buscando-despesas-extras-sem-origem, relacao-de-despesa-extra |
| `liquidacaoOrigem.camposAdicionais.padrao.ano_processo_desp` | relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `liquidacaoOrigem.camposAdicionais.padrao.processo_desp` | relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `liquidacaoOrigem.camposAdicionais.padrao.processo_pgto_SEI` | relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `liquidacaoOrigem.empenho.camposAdicionais.padrao.ano_processo_desp` | relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `liquidacaoOrigem.empenho.camposAdicionais.padrao.processo_compra` | relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `liquidacaoOrigem.empenho.camposAdicionais.padrao.processo_desp` | relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `liquidacaoOrigem.empenho.camposAdicionais.padrao.processo_desp_SEI` | relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `liquidacaoOrigem.empenho.contrato.anoContratacao` | relacao-de-pagamento-efetuado |
| `liquidacaoOrigem.empenho.contrato.numeroContratacao` | relacao-de-pagamento-efetuado |
| `liquidacaoOrigem.empenho.credor.credorFisica.id` | relacao-de-despesa-extra |
| `liquidacaoOrigem.empenho.credor.credorFisica.pessoaFisica.cpf` | relacao-de-despesa-extra |
| `liquidacaoOrigem.empenho.credor.credorJuridica.id` | relacao-de-despesa-extra |
| `liquidacaoOrigem.empenho.credor.credorJuridica.pessoaJuridica.cnpj` | relacao-de-despesa-extra |
| `liquidacaoOrigem.empenho.credor.credorReinf.naturezaRendimento` | relacao-de-despesa-extra |
| `liquidacaoOrigem.empenho.credor.credorReinf.origemNaturezaRendimento` | relacao-de-despesa-extra |
| `liquidacaoOrigem.empenho.credor.id` | relacao-de-despesa-extra |
| `liquidacaoOrigem.empenho.credor.nome` | relacao-de-despesa-extra |
| `liquidacaoOrigem.empenho.data` | relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `liquidacaoOrigem.empenho.despesa.acao.id` | relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj |
| `liquidacaoOrigem.empenho.despesa.acao.numero` | relacao-de-pagamentos-efetuados-rj |
| `liquidacaoOrigem.empenho.despesa.funcao.id` | relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj |
| `liquidacaoOrigem.empenho.despesa.funcao.numero` | relacao-de-pagamentos-efetuados-rj |
| `liquidacaoOrigem.empenho.despesa.organograma.descricao` | extrato-extraorcamentario |
| `liquidacaoOrigem.empenho.despesa.organograma.numero` | extrato-extraorcamentario, relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj |
| `liquidacaoOrigem.empenho.despesa.subfuncao.id` | relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj |
| `liquidacaoOrigem.empenho.despesa.subfuncao.numero` | relacao-de-pagamentos-efetuados-rj |
| `liquidacaoOrigem.empenho.empenhoPrincipal.camposAdicionais.padrao.ano_processo_desp` | relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `liquidacaoOrigem.empenho.empenhoPrincipal.id` | relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `liquidacaoOrigem.empenho.exercicio.ano` | extrato-extraorcamentario, nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra, nota-de-despesa-extra-modelo-2 (+3) |
| `liquidacaoOrigem.empenho.id` | extrato-extraorcamentario, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `liquidacaoOrigem.empenho.numero` | relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj |
| `liquidacaoOrigem.empenho.numeroCadastro.numero` | extrato-extraorcamentario |
| `liquidacaoOrigem.empenho.processoAdministrativo.contrato.anoContratacao` | relacao-de-pagamento-efetuado |
| `liquidacaoOrigem.empenho.processoAdministrativo.contrato.numeroContratacao` | relacao-de-pagamento-efetuado |
| `liquidacaoOrigem.estadoCadastro.prontoOuEmConversao` | extrato-extraorcamentario |
| `liquidacaoOrigem.id` | relacao-de-despesa-extra |
| `liquidacaoOrigem.numeroCadastro.numero` | nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra, nota-de-despesa-extra-modelo-2, nota-de-despesa-extra-pmr (+4) |
| `liquidacaoOrigem.valor` | relacao-de-despesa-extra |
| `pagamentoOrigem.empenho.contrato.anoContratacao` | relacao-de-pagamento-efetuado |
| `pagamentoOrigem.empenho.contrato.numeroContratacao` | relacao-de-pagamento-efetuado |
| `pagamentoOrigem.empenho.credor.credorFisica.id` | relacao-de-despesa-extra |
| `pagamentoOrigem.empenho.credor.credorFisica.pessoaFisica.cpf` | relacao-de-despesa-extra |
| `pagamentoOrigem.empenho.credor.credorJuridica.id` | relacao-de-despesa-extra |
| `pagamentoOrigem.empenho.credor.credorJuridica.pessoaJuridica.cnpj` | relacao-de-despesa-extra |
| `pagamentoOrigem.empenho.credor.credorReinf.naturezaRendimento` | relacao-de-despesa-extra |
| `pagamentoOrigem.empenho.credor.credorReinf.origemNaturezaRendimento` | relacao-de-despesa-extra |
| `pagamentoOrigem.empenho.credor.id` | relacao-de-despesa-extra |
| `pagamentoOrigem.empenho.credor.nome` | relacao-de-despesa-extra |
| `pagamentoOrigem.empenho.data` | e-sfinge-csb-con200-relacao-de-recursos-diferentes-baixa-x-origem |
| `pagamentoOrigem.empenho.despesa.acao.id` | relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj |
| `pagamentoOrigem.empenho.despesa.acao.numero` | relacao-de-pagamentos-efetuados-rj |
| `pagamentoOrigem.empenho.despesa.funcao.id` | relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj |
| `pagamentoOrigem.empenho.despesa.funcao.numero` | relacao-de-pagamentos-efetuados-rj |
| `pagamentoOrigem.empenho.despesa.organograma.descricao` | extrato-extraorcamentario |
| `pagamentoOrigem.empenho.despesa.organograma.numero` | extrato-extraorcamentario, relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj |
| `pagamentoOrigem.empenho.despesa.subfuncao.id` | relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj |
| `pagamentoOrigem.empenho.despesa.subfuncao.numero` | relacao-de-pagamentos-efetuados-rj |
| `pagamentoOrigem.empenho.exercicio.ano` | extrato-extraorcamentario |
| `pagamentoOrigem.empenho.id` | extrato-extraorcamentario |
| `pagamentoOrigem.empenho.numeroCadastro.numero` | e-sfinge-csb-con200-relacao-de-recursos-diferentes-baixa-x-origem, extrato-extraorcamentario |
| `pagamentoOrigem.empenho.processoAdministrativo.contrato.anoContratacao` | relacao-de-pagamento-efetuado |
| `pagamentoOrigem.empenho.processoAdministrativo.contrato.numeroContratacao` | relacao-de-pagamento-efetuado |
| `pagamentoOrigem.empenho.recursoVinculoDetalhamento.recurso.descricao` | e-sfinge-csb-con200-relacao-de-recursos-diferentes-baixa-x-origem |
| `pagamentoOrigem.empenho.recursoVinculoDetalhamento.recurso.numero` | e-sfinge-csb-con200-relacao-de-recursos-diferentes-baixa-x-origem |
| `pagamentoOrigem.empenho.valor` | e-sfinge-csb-con200-relacao-de-recursos-diferentes-baixa-x-origem |
| `pagamentoOrigem.estadoCadastro.prontoOuEmConversao` | extrato-extraorcamentario |
| `pagamentoOrigem.id` | relacao-de-despesa-extra |
| `pagamentoOrigem.numeroCadastro.numero` | relacao-de-despesa-extra |
| `pagamentoOrigem.valorTotalPagamento` | relacao-de-despesa-extra |
| `recursoVinculo.id` | extrato-extraorcamentario |
| `recursoVinculo.recurso.descricao` | e-sfinge-csb-con200-relacao-de-recursos-diferentes-baixa-x-origem, extrato-extraorcamentario |
| `recursoVinculo.recurso.id` | extrato-extraorcamentario |
| `recursoVinculo.recurso.numero` | e-sfinge-csb-con200-relacao-de-recursos-diferentes-baixa-x-origem, extrato-extraorcamentario |
| `recursoVinculo.recurso.superavitFinanceiro` | extrato-extraorcamentario |
| `recursoVinculo.valor` | e-sfinge-csb-con200-relacao-de-recursos-diferentes-baixa-x-origem, extrato-extraorcamentario, relacao-de-despesa-extra |
| `recursoVinculoOrigem.id` | extrato-extraorcamentario |
| `recursoVinculoOrigem.recurso.descricao` | nota-de-despesa-extra-com-origem |
| `recursoVinculoOrigem.recurso.numero` | nota-de-despesa-extra-com-origem |
| `recursoVinculoOrigem.valor` | nota-de-despesa-extra-com-origem |

## Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos

Usado em 20 exemplo(s): anexo-12-balanco-orcamentario, balanco-da-execucao-orcamentaria-e-financeira, componente-sigein-util-contabil, dados-suplement, decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta ...

| Campo | Visto em |
|---|---|
| `creditoOrcamentario.dataSancao` | anexo-12-balanco-orcamentario, balanco-da-execucao-orcamentaria-e-financeira, componente-sigein-util-contabil, dados-suplement (+9) |
| `creditoOrcamentario.desconsideraLimite` | relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `creditoOrcamentario.despesa.acao.descricao` | decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj |
| `creditoOrcamentario.despesa.acao.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador (+1) |
| `creditoOrcamentario.despesa.entidade.id` | anexo-12-balanco-orcamentario, decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa-rj, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador (+1) |
| `creditoOrcamentario.despesa.entidade.nome` | anexo-12-balanco-orcamentario, decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa-rj, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador (+1) |
| `creditoOrcamentario.despesa.funcao.descricao` | decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj |
| `creditoOrcamentario.despesa.funcao.numero` | decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj |
| `creditoOrcamentario.despesa.id` | dados-suplement, decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj (+2) |
| `creditoOrcamentario.despesa.natureza.descricao` | decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj |
| `creditoOrcamentario.despesa.natureza.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador (+1) |
| `creditoOrcamentario.despesa.numero` | dados-suplement, decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj (+3) |
| `creditoOrcamentario.despesa.organograma.descricao` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj |
| `creditoOrcamentario.despesa.organograma.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, relacao-de-alteracoes-orcamentarias-da-despesa (+1) |
| `creditoOrcamentario.despesa.organograma.organogramaPai.descricao` | decreto-de-alteracoes-orcamentarias-nao-orquestrar |
| `creditoOrcamentario.despesa.organograma.organogramaPai.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, relacao-de-alteracoes-orcamentarias-da-despesa (+1) |
| `creditoOrcamentario.despesa.programa.descricao` | decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj |
| `creditoOrcamentario.despesa.programa.numero` | decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj |
| `creditoOrcamentario.despesa.situacao` | decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj |
| `creditoOrcamentario.despesa.subfuncao.descricao` | decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj |
| `creditoOrcamentario.despesa.subfuncao.numero` | decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj |
| `creditoOrcamentario.exercicio.ano` | anexo-12-balanco-orcamentario, dados-suplement, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `creditoOrcamentario.finalidade` | relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria, relacao-de-alteracoes-orcamentarias-da-despesa-rj (+1) |
| `creditoOrcamentario.id` | componente-sigein-util-contabil, decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-com-minuta (+13) |
| `creditoOrcamentario.situacao` | balanco-da-execucao-orcamentaria-e-financeira, relacao-de-alteracoes-orcamentarias-da-despesa-rj, situacao-da-despesa-rj |
| `creditoOrcamentario.valor` | anexo-12-balanco-orcamentario, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria (+2) |
| `creditoOrcamentario.via` | anexo-12-balanco-orcamentario, decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao (+5) |
| `despesa.acao.numero` | componente-sigein-util-contabil |
| `despesa.entidade.id` | componente-sigein-util-contabil, decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao (+4) |
| `despesa.entidade.nome` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria (+3) |
| `despesa.funcao.numero` | componente-sigein-util-contabil |
| `despesa.natureza.camposAdicionais.padrao.natureza_tce` | componente-sigein-util-contabil |
| `despesa.natureza.numero` | componente-sigein-util-contabil |
| `despesa.numero` | componente-sigein-util-contabil |
| `despesa.organograma.numero` | componente-sigein-util-contabil |
| `despesa.programa.numero` | componente-sigein-util-contabil |
| `despesa.subfuncao.numero` | componente-sigein-util-contabil |
| `id` | componente-sigein-util-contabil, dados-suplement, decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-nao-orquestrar (+12) |
| `motivo` | dados-suplement, decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta (+6) |
| `origemCreditoOrcamentarioExercicio.id` | vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao` | componente-sigein-util-contabil, decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-com-minuta (+6) |
| `origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento` | anexo-12-balanco-orcamentario, componente-sigein-util-contabil, decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta (+4) |
| `origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.id` | decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-relatorio (+2) |
| `tipo` | componente-sigein-util-contabil, dados-suplement, decreto-de-alteracoes-orcamentarias, decreto-de-alteracoes-orcamentarias-pmr-com-minuta (+8) |
| `valor` | anexo-12-balanco-orcamentario, balanco-da-execucao-orcamentaria-e-financeira, componente-sigein-util-contabil, dados-suplement (+16) |

## Dados.contabilidade.v1.origensSolicitacoesDespesasVinculos

Usado em 1 exemplo(s): relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos

| Campo | Visto em |
|---|---|
| `origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.id` | relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos |
| `solicitacaoDespesa.desconsideraLimite` | relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos |
| `solicitacaoDespesa.situacao` | relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos |
| `valor` | relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos |

## Dados.contabilidade.v1.pagamentosEmpenhos

Usado em 50 exemplo(s): balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, conferencia-de-empenhos-siope, consistencia-de-dados-contabil-x-esocial-efd-reinf, dados-de-documentos-diarias, dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias ...

| Campo | Visto em |
|---|---|
| `baixa.contaBancariaCredor.conta.agencia.digitoAgencia` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `baixa.contaBancariaCredor.conta.agencia.numeroAgencia` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `baixa.contaBancariaCredor.conta.digito` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `baixa.contaBancariaCredor.conta.numero` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `baixa.contaBancariaEntidade.conta.digito` | conferencia-de-empenhos-siope, relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-empenho (+4) |
| `baixa.contaBancariaEntidade.conta.id` | conferencia-de-empenhos-siope, relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-empenho (+4) |
| `baixa.contaBancariaEntidade.conta.numero` | conferencia-de-empenhos-siope, relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj, relacao-de-empenho (+4) |
| `baixa.contaBancariaEntidade.descricao` | execucao-da-despesa-de-emendas-parlamentares |
| `baixa.contaBancariaEntidade.id` | conferencia-de-empenhos-siope, execucao-da-despesa-de-emendas-parlamentares, relacao-de-cancelamento-de-resto-a-pagar, relacao-de-cancelamento-de-resto-a-pagar-rj (+4) |
| `baixa.numeroDocumento` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, execucao-da-despesa-de-emendas-parlamentares, relacao-da-situacao-da-despesa-e-extrato-do-credor (+5) |
| `baixa.valor` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, dados-de-documentos-diarias, dados-de-pagamentos-cartao-suprimentos (+5) |
| `data` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, dados-de-documentos-diarias, dados-de-pagamentos-cartao-suprimentos (+16) |
| `empenho.contrato.anoContratacao` | relacao-de-pagamento-efetuado |
| `empenho.contrato.anoSolicitacaoFornecimento` | relacao-de-pagamento-efetuado |
| `empenho.contrato.numeroContratacao` | relacao-de-pagamento-efetuado |
| `empenho.contrato.numeroSolicitacaoFornecimento` | relacao-de-pagamento-efetuado |
| `empenho.credor.credorFisica.pessoaFisica.cpf` | dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias, relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio (+1) |
| `empenho.credor.credorJuridica.pessoaJuridica.cnpj` | dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias, efd-envio-para, relacao-de-comprovantes-do-efd-reinf (+3) |
| `empenho.credor.credorReinf.naturezaRendimento` | efd-envio-para |
| `empenho.credor.id` | dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias, demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio (+5) |
| `empenho.credor.nome` | dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias, demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio (+5) |
| `empenho.data` | demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio, nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria |
| `empenho.despesa.acao.descricao` | nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria, relacao-de-pagamento-efetuado |
| `empenho.despesa.acao.numero` | nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria, relacao-de-pagamento-efetuado |
| `empenho.despesa.id` | dados-de-pagamentos-diarias |
| `empenho.despesa.loa.ppa.quadrienio.fim` | nota-da-ordem-de-pagamento-pmr |
| `empenho.despesa.loa.ppa.quadrienio.inicio` | nota-da-ordem-de-pagamento-pmr |
| `empenho.despesa.metaFinanceira` | dados-de-pagamentos-diarias |
| `empenho.despesa.natureza.numero` | dados-de-pagamentos-diarias |
| `empenho.despesa.numero` | dados-de-pagamentos-diarias |
| `empenho.despesa.organograma.descricao` | relacao-de-pagamento-efetuado |
| `empenho.despesa.organograma.id` | dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias |
| `empenho.despesa.organograma.numero` | nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria, recibo-de-pagamento-a-autonomo-rpa, relacao-de-pagamento-efetuado |
| `empenho.despesa.organograma.organogramaPai.numero` | nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria |
| `empenho.diaria.camposAdicionais.padrao.placa` | dados-de-documentos-diarias |
| `empenho.diaria.credor.camposAdicionais.padrao.cargo` | dados-de-documentos-diarias |
| `empenho.diaria.credor.camposAdicionais.padrao.matricula` | dados-de-documentos-diarias |
| `empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj` | relacao-de-pagamento-efetuado |
| `empenho.diaria.credor.id` | relacao-de-pagamento-efetuado |
| `empenho.diaria.credor.nome` | dados-de-documentos-diarias, demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio, relacao-de-pagamento-efetuado |
| `empenho.diaria.data` | dados-de-documentos-diarias |
| `empenho.diaria.finalidade` | dados-de-documentos-diarias |
| `empenho.diaria.id` | dados-de-documentos-diarias, demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio |
| `empenho.diaria.numeroCadastro.numero` | demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio |
| `empenho.diaria.valor` | demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio |
| `empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj` | relacao-de-pagamento-efetuado |
| `empenho.divida.credor.id` | relacao-de-pagamento-efetuado |
| `empenho.divida.credor.nome` | relacao-de-pagamento-efetuado |
| `empenho.entidade.cnpj` | efd-envio-para |
| `empenho.entidade.id` | efd-envio-para, relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `empenho.entidade.nome` | efd-envio-para, relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `empenho.especificacao` | dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias, nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria (+1) |
| `empenho.exercicio.ano` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, dados-de-documentos-diarias, dados-de-pagamentos-cartao-suprimentos (+8) |
| `empenho.id` | conferencia-de-empenhos-siope, dados-de-documentos-diarias, dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias (+22) |
| `empenho.identificador` | dados-de-documentos-diarias, dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias, demonstrativo-das-diarias-concedidas (+4) |
| `empenho.marcadores` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `empenho.natureza.descricao` | nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria |
| `empenho.natureza.numero` | dados-de-documentos-diarias, dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias, nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria (+2) |
| `empenho.numero` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-pagamento-de-empenho (+1) |
| `empenho.numeroCadastro.numero` | demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio, extrato-da-despesa, extrato-de-recursos (+6) |
| `empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj` | relacao-de-pagamento-efetuado |
| `empenho.precatorio.credor.id` | relacao-de-pagamento-efetuado |
| `empenho.precatorio.credor.nome` | relacao-de-pagamento-efetuado |
| `empenho.processoAdministrativo.anoContratacao` | relacao-de-pagamento-efetuado |
| `empenho.processoAdministrativo.anoProcesso` | relacao-de-pagamento-efetuado |
| `empenho.processoAdministrativo.contrato.anoContratacao` | relacao-de-pagamento-efetuado |
| `empenho.processoAdministrativo.contrato.anoSolicitacaoFornecimento` | relacao-de-pagamento-efetuado |
| `empenho.processoAdministrativo.contrato.numeroContratacao` | relacao-de-pagamento-efetuado |
| `empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento` | relacao-de-pagamento-efetuado |
| `empenho.processoAdministrativo.formaContratacao` | relacao-de-pagamento-efetuado |
| `empenho.processoAdministrativo.modalidade` | relacao-de-pagamento-efetuado |
| `empenho.processoAdministrativo.numeroContratacao` | relacao-de-pagamento-efetuado |
| `empenho.processoAdministrativo.numeroProcesso` | dados-de-documentos-diarias, relacao-de-pagamento-efetuado |
| `empenho.recursoVinculo.recurso.numero` | dados-de-pagamentos-diarias, relacao-de-pagamento-efetuado |
| `empenho.tipo` | nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria, relacao-de-pagamento-de-empenho, relacao-de-pagamentos-de-empenhos-efd-reinf |
| `empenho.valor` | demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio, nota-de-anulacao-de-prestacao-de-contas-de-adiantamento-e-diaria, nota-de-prestacao-de-contas-de-adiantamento-e-diaria (+3) |
| `entidade.id` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, conferencia-de-empenhos-siope, demonstrativo-das-diarias-concedidas (+18) |
| `entidade.nome` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, demonstrativo-das-diarias-concedidas, demonstrativo-das-diarias-concedidas-relatorio (+8) |
| `estadoCadastro.estado` | extrato-da-despesa |
| `exercicio.ano` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, dados-de-documentos-diarias, dados-de-pagamentos-cartao-suprimentos (+14) |
| `id` | conferencia-das-remuneracoes-pagas-com-recursos-do-fundeb, consistencia-de-dados-contabil-x-esocial-efd-reinf, dados-de-documentos-diarias, dados-de-pagamentos-cartao-suprimentos (+34) |
| `liquidacao.data` | dados-de-restos-a-pagar |
| `liquidacao.empenho.exercicio.ano` | dados-de-restos-a-pagar |
| `liquidacao.empenho.id` | dados-de-restos-a-pagar |
| `liquidacao.exercicio.ano` | dados-de-restos-a-pagar |
| `liquidacao.id` | dados-de-restos-a-pagar |
| `liquidacao.numeroCadastro.numero` | dados-de-restos-a-pagar |
| `numeroCadastro.numero` | dados-de-pagamentos-diarias, efd-envio-para, extrato-da-despesa, extrato-da-receita (+18) |
| `proprietario` | nota-de-anulacao-de-pagamento |
| `restoPagar` | dados-de-pagamentos-cartao-suprimentos, dados-de-pagamentos-diarias, nota-de-anulacao-de-pagamento, relacao-de-pagamento-efetuado (+1) |
| `retencaoVinculo.id` | dados-de-restos-a-pagar |
| `retencaoVinculo.valor` | dados-de-restos-a-pagar |
| `valorTotalPagamento` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, dados-de-documentos-diarias, demonstrativo-das-diarias-concedidas (+15) |
| `valorTotalRetencao` | movimentacao-de-empenhos-rj, nota-de-anulacao-de-pagamento, nota-de-empenho, nota-de-empenho-com-itens (+4) |

## Dados.contabilidade.v1.pagamentosVinculosLiquidacoes

Usado em 37 exemplo(s): balancete-dos-recursos-antecipados-rj, dados-de-documentos-diarias, dados-de-pagamentos, dados-ordem-cronologica-de-empenhos, despesas-em-aberto-por-data-de-vencimento, efd-envio-para, execucao-da-despesa-de-emendas-parlamentares, liquidacoes-em-aberto-por-data-de-vencimento ...

| Campo | Visto em |
|---|---|
| `anulacao.data` | dados-ordem-cronologica-de-empenhos |
| `anulacao.entidade.id` | dados-ordem-cronologica-de-empenhos |
| `anulacao.motivo` | dados-ordem-cronologica-de-empenhos |
| `anulacao.valor` | dados-ordem-cronologica-de-empenhos |
| `empenho.data` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `empenho.despesa.funcao.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `empenho.despesa.natureza.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `empenho.despesa.subfuncao.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `empenho.entidade.id` | lrf-restos-a-pagar-rj-2022 |
| `empenho.entidade.nome` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `empenho.numeroCadastro.numero` | lrf-restos-a-pagar-rj-2022 |
| `empenho.recursoVinculo.recurso.descricao` | lrf-restos-a-pagar-rj |
| `empenho.recursoVinculo.recurso.numero` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `entidade.id` | relacao-dos-documentos-fiscais-acp |
| `exercicio.ano` | lrf-restos-a-pagar-rj-2022 |
| `id` | execucao-da-despesa-de-emendas-parlamentares, pca-municipal-modelo-36, pca-municipal-modelo-38, relacao-de-comprovantes-do-efd-reinf-rj |
| `liquidacao.camposAdicionais.padrao.anoFolha` | pca-municipal-modelo-36, pca-municipal-modelo-38 |
| `liquidacao.camposAdicionais.padrao.ano_processo_desp` | balancete-dos-recursos-antecipados-rj, relacao-de-pagamentos-efetuados-rj |
| `liquidacao.camposAdicionais.padrao.mesFolha` | pca-municipal-modelo-36, pca-municipal-modelo-38 |
| `liquidacao.camposAdicionais.padrao.processo_desp` | balancete-dos-recursos-antecipados-rj, relacao-de-pagamentos-efetuados-rj |
| `liquidacao.data` | dados-de-documentos-diarias, relacao-de-liquidacoes-emitidas-rj, relacao-de-liquidacoes-emitidas-rj-agrupar-por-credor, relacao-de-pagamento-de-empenho |
| `liquidacao.empenho.camposAdicionais.padrao.ano_processo_desp` | balancete-dos-recursos-antecipados-rj |
| `liquidacao.empenho.camposAdicionais.padrao.processo_desp` | balancete-dos-recursos-antecipados-rj |
| `liquidacao.empenho.especificacao` | relatorio-de-resumo-do-processo-rj |
| `liquidacao.empenho.exercicio.ano` | relatorio-de-resumo-do-processo-rj |
| `liquidacao.empenho.identificador` | pca-municipal-modelo-36, pca-municipal-modelo-38 |
| `liquidacao.empenho.numeroCadastro.numero` | relatorio-de-resumo-do-processo-rj |
| `liquidacao.entidade.id` | pca-municipal-modelo-38 |
| `liquidacao.entidade.nome` | pca-municipal-modelo-36, pca-municipal-modelo-38 |
| `liquidacao.especificacao` | recibo-de-pagamento-a-autonomo-rpa, relacao-de-liquidacoes-emitidas-a-pagar, relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj |
| `liquidacao.exercicio.ano` | relatorio-de-resumo-do-processo-rj, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `liquidacao.id` | dados-de-documentos-diarias, dados-de-pagamentos, despesas-em-aberto-por-data-de-vencimento, efd-envio-para (+18) |
| `liquidacao.numeroCadastro.numero` | efd-envio-para, relacao-da-situacao-da-despesa-e-extrato-do-credor, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj (+3) |
| `liquidacao.valor` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento, relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `pagamento.baixa.numeroDocumento` | relatorio-de-resumo-do-processo-rj |
| `pagamento.baixa.transacaoFinanceiraExercicio.situacao` | pca-municipal-modelo-38 |
| `pagamento.baixa.valor` | dados-de-documentos-diarias, pca-municipal-modelo-38, relacao-de-despesas-a-pagar-por-ordem-cronologica, relatorio-de-resumo-do-processo-rj |
| `pagamento.camposAdicionais.padrao.just_Ordem_pgto` | relatorio-de-ordem-cronologica-de-empenhos-pago |
| `pagamento.data` | dados-de-documentos-diarias, execucao-da-despesa-de-emendas-parlamentares, liquidacoes-em-aberto-por-data-de-vencimento, relacao-de-comprovantes-do-efd-reinf-relatorio (+7) |
| `pagamento.empenho.camposAdicionais.padrao.ano_processo_desp` | relacao-de-pagamentos-efetuados-rj |
| `pagamento.empenho.camposAdicionais.padrao.processo_desp` | relacao-de-pagamentos-efetuados-rj |
| `pagamento.empenho.contrato.anoContratacao` | relacao-de-pagamento-efetuado |
| `pagamento.empenho.contrato.id` | relacao-de-pagamento-efetuado |
| `pagamento.empenho.contrato.numeroContratacao` | relacao-de-pagamento-efetuado |
| `pagamento.empenho.credor.nome` | dados-de-documentos-diarias, dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.despesa.natureza.numero` | pca-municipal-modelo-36, pca-municipal-modelo-38 |
| `pagamento.empenho.despesa.organograma.descricao` | dados-ordem-cronologica-de-empenhos, nota-de-anulacao-de-pagamento |
| `pagamento.empenho.despesa.organograma.numero` | nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-pagamento, nota-de-ordem-de-pagamento-rj, recibo-de-retencao-de-imposto |
| `pagamento.empenho.despesa.organograma.organogramaPai.descricao` | dados-ordem-cronologica-de-empenhos, nota-de-anulacao-de-pagamento |
| `pagamento.empenho.despesa.organograma.organogramaPai.numero` | nota-de-anulacao-de-pagamento, recibo-de-retencao-de-imposto |
| `pagamento.empenho.diaria.finalidade` | dados-de-documentos-diarias |
| `pagamento.empenho.especificacao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.exercicio.ano` | dados-de-documentos-diarias, dados-de-pagamentos, dados-ordem-cronologica-de-empenhos, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `pagamento.empenho.id` | dados-de-documentos-diarias, dados-de-pagamentos |
| `pagamento.empenho.natureza.descricao` | nota-da-ordem-de-pagamento |
| `pagamento.empenho.numeroCadastro.numero` | dados-ordem-cronologica-de-empenhos, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `pagamento.empenho.processoAdministrativo.anoContratacao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.anoProcesso` | relacao-de-pagamentos-efetuados-rj |
| `pagamento.empenho.processoAdministrativo.contrato.anoContratacao` | relacao-de-pagamento-efetuado |
| `pagamento.empenho.processoAdministrativo.contrato.numeroContratacao` | relacao-de-pagamento-efetuado |
| `pagamento.empenho.processoAdministrativo.modalidade` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.numeroContratacao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.numeroContratacaoConversao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.numeroProcesso` | dados-de-documentos-diarias, dados-ordem-cronologica-de-empenhos, relacao-de-pagamentos-efetuados-rj |
| `pagamento.empenho.recursoVinculo.recurso.descricao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.recursoVinculo.recurso.id` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.recursoVinculo.recurso.numero` | dados-ordem-cronologica-de-empenhos |
| `pagamento.exercicio.ano` | dados-de-documentos-diarias, dados-ordem-cronologica-de-empenhos, relatorio-de-resumo-do-processo-rj |
| `pagamento.id` | balancete-dos-recursos-antecipados-rj, dados-de-documentos-diarias, dados-de-pagamentos, dados-ordem-cronologica-de-empenhos (+18) |
| `pagamento.numeroCadastro.numero` | dados-ordem-cronologica-de-empenhos, execucao-da-despesa-de-emendas-parlamentares, pca-municipal-modelo-38, relacao-de-comprovantes-do-efd-reinf-relatorio (+4) |
| `pagamento.valorTotalPagamento` | dados-de-documentos-diarias, despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento, pca-municipal-modelo-38 (+1) |
| `pagamento.valorTotalRetencao` | recibo-de-retencao-de-imposto, relacao-de-despesas-a-pagar-por-ordem-cronologica |
| `retencaoVinculo.retencaoExercicio.exercicio.ano` | dados-de-pagamentos |
| `tipoRegistro` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `valor` | despesas-em-aberto-por-data-de-vencimento, execucao-da-despesa-de-emendas-parlamentares, liquidacoes-em-aberto-por-data-de-vencimento, pca-municipal-modelo-36 (+12) |
| `valorInscritoRestosPagarNaoProcessados` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |
| `valorInscritoRestosPagarProcessados` | lrf-restos-a-pagar-rj, lrf-restos-a-pagar-rj-2022 |

## Dados.contabilidade.v1.parametroEscrituracao

Usado em 141 exemplo(s): 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2022-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2023-sc, 1-inscricao-de-restos-a-pagar-do-exercicio-2022-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2023-parte-1-mg, 1-inscricao-de-restos-a-pagar-do-exercicio-2024-parte-1-rj ...

| Campo | Visto em |
|---|---|
| `configuracao.descricao` | componente-util-sigfis-funcoes-2026, replicar-plano-de-contas-2020-sc |
| `configuracao.id` | 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2020-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2021-sc, 1-encerramento-da-execucao-de-subempenhos-conta-corrente-7-empenho-e-sfinge-2022-sc (+136) |
| `entidade.id` | anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio, anexo-15-demonstrativo-das-variacoes-patrimoniais, anexo-15-demonstrativo-das-variacoes-patrimoniais-relatorio |
| `equivalencia.id` | componente-sigein-util-contabil |
| `equivalencia.mascara` | componente-sigein-util-contabil |
| `exercicio.ano` | dados-lancamentos-de-retencoes |
| `id` | replicar-plano-de-contas-2020-sc |
| `valor` | componente-sigein-util-contabil |

## Dados.contabilidade.v1.parametroEscrituracaoFiscalReinf

Usado em 2 exemplo(s): efd-envio-para, efd-reinf-comprovante-anual-de-retencoes

| Campo | Visto em |
|---|---|
| `chaveAcesso` | efd-envio-para |
| `entidade.cnpj` | efd-envio-para, efd-reinf-comprovante-anual-de-retencoes |
| `entidade.id` | efd-envio-para, efd-reinf-comprovante-anual-de-retencoes |
| `entidade.nome` | efd-envio-para, efd-reinf-comprovante-anual-de-retencoes |
| `id` | efd-envio-para |

## Dados.contabilidade.v1.parametroIntegracaoAccessToken

Usado em 3 exemplo(s): componente-utilitarios-contabil-cloud, inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades

| Campo | Visto em |
|---|---|
| `accessToken` | componente-utilitarios-contabil-cloud, inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `entidade.id` | componente-utilitarios-contabil-cloud, inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `entidade.nome` | inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `id` | componente-utilitarios-contabil-cloud, inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `integracaoSistemaDestino` | componente-utilitarios-contabil-cloud, inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |

## Dados.contabilidade.v1.parametroTransparencia

Usado em 9 exemplo(s): 1-executar-envio-dados-transparencia-fly, 3-gera-arquivo-transparencia-fly-ordem-cronologica, 4-atualiza-data-e-hora-ultimo-envio, dados-de-convenio, dados-de-restos-a-pagar, dados-empenhos-anteriores, dados-lancamentos-de-retencoes, dados-liquidacoes-de-empenhos-anteriores ...

| Campo | Visto em |
|---|---|
| `chaveAcesso` | 1-executar-envio-dados-transparencia-fly, 3-gera-arquivo-transparencia-fly-ordem-cronologica, dados-de-convenio, dados-de-restos-a-pagar (+4) |
| `cnpj` | 1-executar-envio-dados-transparencia-fly, dados-de-convenio, dados-de-restos-a-pagar, dados-empenhos-anteriores (+2) |
| `dataHoraUltimoEnvio` | 1-executar-envio-dados-transparencia-fly, dados-de-convenio, dados-de-restos-a-pagar, dados-empenhos-anteriores (+2) |
| `dataPrimeiroEnvioCloud` | 1-executar-envio-dados-transparencia-fly, dados-de-convenio, dados-de-restos-a-pagar, dados-empenhos-anteriores (+2) |
| `emailRetorno` | 1-executar-envio-dados-transparencia-fly, 3-gera-arquivo-transparencia-fly-ordem-cronologica, dados-de-convenio, dados-de-restos-a-pagar (+4) |
| `entidade.cnpj` | 1-executar-envio-dados-transparencia-fly, 3-gera-arquivo-transparencia-fly-ordem-cronologica, dados-de-convenio, dados-de-restos-a-pagar (+3) |
| `entidade.id` | 1-executar-envio-dados-transparencia-fly, dados-de-convenio, dados-de-restos-a-pagar, dados-empenhos-anteriores (+2) |
| `entidade.nome` | 1-executar-envio-dados-transparencia-fly, dados-de-convenio, dados-de-restos-a-pagar, dados-empenhos-anteriores (+2) |
| `id` | 3-gera-arquivo-transparencia-fly-ordem-cronologica, 4-atualiza-data-e-hora-ultimo-envio |

## Dados.contabilidade.v1.parametrosOrcamentarios

Usado em 71 exemplo(s): 9-encerramento-da-execucao-dos-grupos-de-controle-2022-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2023-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2025-rj, 9-encerramento-da-execucao-dos-grupos-de-controle-2026-rj, anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj ...

| Campo | Visto em |
|---|---|
| `configFuncional.descricao` | componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud |
| `configFuncional.emUso` | dados-cadastro-funcoes, dados-cadastro-subfuncoes |
| `configFuncional.id` | balancete-de-verificacao, componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud, dados-cadastro-funcoes (+2) |
| `configNaturezaDespesa.descricao` | componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud |
| `configNaturezaDespesa.id` | balancete-de-verificacao, componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud, dados-cadastro-elementos (+2) |
| `configNaturezaReceita.descricao` | componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud |
| `configNaturezaReceita.id` | balancete-de-verificacao, componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud, dados-cadastro-rubrica (+3) |
| `configOrganograma.descricao` | componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud |
| `configOrganograma.id` | balancete-da-despesa, balancete-da-despesa-detalhado-rj, balancete-da-despesa-rj, balancete-de-verificacao (+28) |
| `configRecurso.descricao` | componente-custom-utilitarios-formatacoes-contabil, componente-utilitarios-contabil-cloud |
| `configRecurso.emUso` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj (+4) |
| `configRecurso.id` | 9-encerramento-da-execucao-dos-grupos-de-controle-2022-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2023-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2025-rj, 9-encerramento-da-execucao-dos-grupos-de-controle-2026-rj (+39) |
| `estagioEfetivacaoRetencao` | componente-utilitarios-contabil-cloud, nota-de-empenho-folha-de-pagamento, relacao-da-situacao-da-despesa-e-extrato-do-credor, relacao-de-despesa-extra (+3) |
| `exercicio.ano` | 9-encerramento-da-execucao-dos-grupos-de-controle-2022-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2023-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2025-rj, 9-encerramento-da-execucao-dos-grupos-de-controle-2026-rj (+16) |
| `id` | dados-cadastro-elementos, dados-cadastro-funcoes, dados-cadastro-orgao, dados-cadastro-programas (+6) |

## Dados.contabilidade.v1.parametrosOrcamentariosEntidades

Usado em 2 exemplo(s): componente-utilitarios-contabil-cloud, recibo-de-retencao-de-imposto

| Campo | Visto em |
|---|---|
| `estagioEfetivacaoRetencao` | componente-utilitarios-contabil-cloud, recibo-de-retencao-de-imposto |

## Dados.contabilidade.v1.parcelasDividas

Usado em 1 exemplo(s): relatorio-de-dividas-fundadas-e-precatorios

| Campo | Visto em |
|---|---|
| `dataVencimento` | relatorio-de-dividas-fundadas-e-precatorios |
| `divida.data` | relatorio-de-dividas-fundadas-e-precatorios |
| `divida.especificacao` | relatorio-de-dividas-fundadas-e-precatorios |
| `divida.id` | relatorio-de-dividas-fundadas-e-precatorios |
| `numero` | relatorio-de-dividas-fundadas-e-precatorios |
| `totalParcela` | relatorio-de-dividas-fundadas-e-precatorios |
| `valorEncargos` | relatorio-de-dividas-fundadas-e-precatorios |
| `valorJuros` | relatorio-de-dividas-fundadas-e-precatorios |
| `valorPrincipal` | relatorio-de-dividas-fundadas-e-precatorios |

## Dados.contabilidade.v1.parcelasPrecatorios

Usado em 1 exemplo(s): relatorio-de-dividas-fundadas-e-precatorios

| Campo | Visto em |
|---|---|
| `dataVencimento` | relatorio-de-dividas-fundadas-e-precatorios |
| `numero` | relatorio-de-dividas-fundadas-e-precatorios |
| `precatorio.data` | relatorio-de-dividas-fundadas-e-precatorios |
| `precatorio.especificacao` | relatorio-de-dividas-fundadas-e-precatorios |
| `precatorio.id` | relatorio-de-dividas-fundadas-e-precatorios |
| `precatorio.numero` | relatorio-de-dividas-fundadas-e-precatorios |
| `valor` | relatorio-de-dividas-fundadas-e-precatorios |

## Dados.contabilidade.v1.ppa

Usado em 1 exemplo(s): relacao-de-organogramas

| Campo | Visto em |
|---|---|
| `id` | relacao-de-organogramas |
| `quadrienio.fim` | relacao-de-organogramas |
| `quadrienio.inicio` | relacao-de-organogramas |

## Dados.contabilidade.v1.precatorios

Usado em 3 exemplo(s): dados-de-contrato, relatorio-de-dividas-fundadas-e-precatorios, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio

| Campo | Visto em |
|---|---|
| `ato.anoCriacao` | relatorio-de-dividas-fundadas-e-precatorios |
| `ato.numero` | relatorio-de-dividas-fundadas-e-precatorios |
| `credor.credorFisica.pessoaFisica.cpf` | dados-de-contrato |
| `credor.credorJuridica.pessoaJuridica.cnpj` | dados-de-contrato |
| `credor.nome` | dados-de-contrato, relatorio-de-dividas-fundadas-e-precatorios |
| `credor.tipo` | dados-de-contrato |
| `data` | relatorio-de-dividas-fundadas-e-precatorios, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio |
| `entidade.id` | relatorio-de-dividas-fundadas-e-precatorios |
| `especificacao` | relatorio-de-dividas-fundadas-e-precatorios, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio |
| `exercicio.ano` | vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio |
| `id` | dados-de-contrato, relatorio-de-dividas-fundadas-e-precatorios, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio |
| `numero` | dados-de-contrato, relatorio-de-dividas-fundadas-e-precatorios, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio |
| `tipo.descricao` | relatorio-de-dividas-fundadas-e-precatorios |
| `tipo.tipo` | relatorio-de-dividas-fundadas-e-precatorios |
| `valor` | relatorio-de-dividas-fundadas-e-precatorios, vdc-sc3-con226-con225-verifica-consistencia-conta-corrente-vs-cadastro-divida-precatorio |

## Dados.contabilidade.v1.prestacoesContasAdiantamentos

Usado em 5 exemplo(s): dados-prestacoes-cartao, extrato-das-prestacoes-de-contas, pedro-c-checando-liquidacoes-do-sigfis, relacao-dos-adiantamentos-concedidos, relacao-dos-adiantamentos-concedidos-dev

| Campo | Visto em |
|---|---|
| `adiantamento.dataPrestacaoAte` | pedro-c-checando-liquidacoes-do-sigfis |
| `adiantamento.entidade.id` | extrato-das-prestacoes-de-contas |
| `adiantamento.pagamento.data` | pedro-c-checando-liquidacoes-do-sigfis |
| `adiantamento.pagamento.empenho.credor.nome` | relacao-dos-adiantamentos-concedidos, relacao-dos-adiantamentos-concedidos-dev |
| `adiantamento.pagamento.empenho.data` | dados-prestacoes-cartao, relacao-dos-adiantamentos-concedidos, relacao-dos-adiantamentos-concedidos-dev |
| `adiantamento.pagamento.empenho.especificacao` | relacao-dos-adiantamentos-concedidos, relacao-dos-adiantamentos-concedidos-dev |
| `adiantamento.pagamento.empenho.id` | relacao-dos-adiantamentos-concedidos, relacao-dos-adiantamentos-concedidos-dev |
| `adiantamento.pagamento.empenho.numeroCadastro.numero` | relacao-dos-adiantamentos-concedidos, relacao-dos-adiantamentos-concedidos-dev |
| `adiantamento.pagamento.id` | extrato-das-prestacoes-de-contas |
| `adiantamento.pagamento.restoPagar` | dados-prestacoes-cartao |
| `dataPrestacao` | relacao-dos-adiantamentos-concedidos, relacao-dos-adiantamentos-concedidos-dev |
| `entidade.id` | dados-prestacoes-cartao, extrato-das-prestacoes-de-contas |
| `id` | dados-prestacoes-cartao, relacao-dos-adiantamentos-concedidos, relacao-dos-adiantamentos-concedidos-dev |
| `numeroCadastro.numero` | dados-prestacoes-cartao |
| `valor` | relacao-dos-adiantamentos-concedidos, relacao-dos-adiantamentos-concedidos-dev |

## Dados.contabilidade.v1.programacaoFinanceiraDespesaLoa

Usado em 1 exemplo(s): consulta-movimentacao-de-recursos-para-exclusao

| Campo | Visto em |
|---|---|
| `despesa.entidade.nome` | consulta-movimentacao-de-recursos-para-exclusao |
| `despesa.id` | consulta-movimentacao-de-recursos-para-exclusao |
| `despesa.loa.exercicio.ano` | consulta-movimentacao-de-recursos-para-exclusao |
| `despesa.numero` | consulta-movimentacao-de-recursos-para-exclusao |

## Dados.contabilidade.v1.programacaoFinanceiraReceitaLoa

Usado em 4 exemplo(s): consulta-movimentacao-de-recursos-para-exclusao, metas-de-arrecadacao, metas-de-arrecadacao-por-fonte-de-recurso, relacao-de-excesso-de-arrecadacao

| Campo | Visto em |
|---|---|
| `cronogramaMensal.deducao.descricao` | relacao-de-excesso-de-arrecadacao |
| `cronogramaMensal.deducao.id` | metas-de-arrecadacao, metas-de-arrecadacao-por-fonte-de-recurso, relacao-de-excesso-de-arrecadacao |
| `cronogramaMensal.deducao.tipo` | relacao-de-excesso-de-arrecadacao |
| `cronogramaMensal.id` | relacao-de-excesso-de-arrecadacao |
| `cronogramaMensal.mes` | metas-de-arrecadacao, metas-de-arrecadacao-por-fonte-de-recurso, relacao-de-excesso-de-arrecadacao |
| `cronogramaMensal.recurso.descricao` | metas-de-arrecadacao-por-fonte-de-recurso, relacao-de-excesso-de-arrecadacao |
| `cronogramaMensal.recurso.id` | metas-de-arrecadacao-por-fonte-de-recurso, relacao-de-excesso-de-arrecadacao |
| `cronogramaMensal.recurso.numero` | metas-de-arrecadacao-por-fonte-de-recurso, relacao-de-excesso-de-arrecadacao |
| `cronogramaMensal.recurso.tipo` | relacao-de-excesso-de-arrecadacao |
| `cronogramaMensal.valorMensal` | metas-de-arrecadacao, metas-de-arrecadacao-por-fonte-de-recurso, relacao-de-excesso-de-arrecadacao |
| `id` | relacao-de-excesso-de-arrecadacao |
| `receita.entidade.id` | metas-de-arrecadacao, metas-de-arrecadacao-por-fonte-de-recurso |
| `receita.entidade.nome` | consulta-movimentacao-de-recursos-para-exclusao, metas-de-arrecadacao, metas-de-arrecadacao-por-fonte-de-recurso |
| `receita.id` | consulta-movimentacao-de-recursos-para-exclusao, metas-de-arrecadacao, metas-de-arrecadacao-por-fonte-de-recurso |
| `receita.loa.exercicio.ano` | consulta-movimentacao-de-recursos-para-exclusao |
| `receita.natureza.descricao` | metas-de-arrecadacao, metas-de-arrecadacao-por-fonte-de-recurso |
| `receita.natureza.id` | metas-de-arrecadacao, metas-de-arrecadacao-por-fonte-de-recurso |
| `receita.natureza.nivel` | metas-de-arrecadacao, metas-de-arrecadacao-por-fonte-de-recurso |
| `receita.natureza.numero` | metas-de-arrecadacao, metas-de-arrecadacao-por-fonte-de-recurso |
| `receita.numero` | consulta-movimentacao-de-recursos-para-exclusao |

## Dados.contabilidade.v1.programas

Usado em 3 exemplo(s): dados-cadastro-programas, exportar-saldos-para-prefeitura, relacao-de-programas

| Campo | Visto em |
|---|---|
| `descricao` | dados-cadastro-programas, exportar-saldos-para-prefeitura, relacao-de-programas |
| `diretrizes` | relacao-de-programas |
| `id` | exportar-saldos-para-prefeitura |
| `justificativa` | relacao-de-programas |
| `numero` | dados-cadastro-programas, exportar-saldos-para-prefeitura, relacao-de-programas |
| `objetivos` | exportar-saldos-para-prefeitura, relacao-de-programas |
| `publicoAlvo` | relacao-de-programas |

## Dados.contabilidade.v1.projecaoAtuarialContabilidade

Usado em 1 exemplo(s): custom-importar-projecoes-atuariais-contabil-api-de-tela

| Campo | Visto em |
|---|---|
| `id` | custom-importar-projecoes-atuariais-contabil-api-de-tela |

## Dados.contabilidade.v1.projecaoAtuarialPlanoFinanceiroContabilidade

Usado em 1 exemplo(s): custom-importar-projecoes-atuariais-contabil-api-de-tela

| Campo | Visto em |
|---|---|
| `id` | custom-importar-projecoes-atuariais-contabil-api-de-tela |

## Dados.contabilidade.v1.projecaoAtuarialPlanoFinanceiroSaldosContabilidade

Usado em 1 exemplo(s): custom-importar-projecoes-atuariais-contabil-api-de-tela

| Campo | Visto em |
|---|---|
| `ano.ano` | custom-importar-projecoes-atuariais-contabil-api-de-tela |
| `id` | custom-importar-projecoes-atuariais-contabil-api-de-tela |

## Dados.contabilidade.v1.receitas

Usado em 6 exemplo(s): anexo-02-recursos-recebidos-transferencias-voluntarias, balancete-extraorcamentario, comparativo-da-receita-lancada-com-arrecadada, dados-anulacoes-arrecadacoes, nota-de-arrecadacao, prestacao-de-contas-de-adiantamentos-rj

| Campo | Visto em |
|---|---|
| `anulacaoArrecadacao.anulacao.data` | dados-anulacoes-arrecadacoes |
| `anulacaoArrecadacao.anulacao.motivo` | dados-anulacoes-arrecadacoes |
| `anulacaoArrecadacao.anulacao.valor` | dados-anulacoes-arrecadacoes |
| `anulacaoArrecadacao.id` | dados-anulacoes-arrecadacoes |
| `arrecadacao.data` | anexo-02-recursos-recebidos-transferencias-voluntarias, balancete-extraorcamentario, prestacao-de-contas-de-adiantamentos-rj |
| `arrecadacao.especificacao` | balancete-extraorcamentario, prestacao-de-contas-de-adiantamentos-rj |
| `arrecadacao.id` | balancete-extraorcamentario, prestacao-de-contas-de-adiantamentos-rj |
| `arrecadacao.numeroDocumento` | balancete-extraorcamentario, prestacao-de-contas-de-adiantamentos-rj |
| `arrecadacao.proprietario` | balancete-extraorcamentario |
| `arrecadacao.situacao` | balancete-extraorcamentario |
| `arrecadacao.tipoClassificacao` | balancete-extraorcamentario |
| `arrecadacao.tipoConta` | balancete-extraorcamentario |
| `arrecadacao.valor` | balancete-extraorcamentario, prestacao-de-contas-de-adiantamentos-rj |
| `convenio.aditivo.aditivoId` | anexo-02-recursos-recebidos-transferencias-voluntarias |
| `convenio.convenioId` | anexo-02-recursos-recebidos-transferencias-voluntarias |
| `convenio.id` | anexo-02-recursos-recebidos-transferencias-voluntarias |
| `convenio.numeroConvenio` | anexo-02-recursos-recebidos-transferencias-voluntarias |
| `convenio.objeto` | anexo-02-recursos-recebidos-transferencias-voluntarias |
| `entidade.id` | anexo-02-recursos-recebidos-transferencias-voluntarias, balancete-extraorcamentario, comparativo-da-receita-lancada-com-arrecadada |
| `entidade.nome` | anexo-02-recursos-recebidos-transferencias-voluntarias, balancete-extraorcamentario, comparativo-da-receita-lancada-com-arrecadada |
| `exercicio.ano` | balancete-extraorcamentario, comparativo-da-receita-lancada-com-arrecadada, prestacao-de-contas-de-adiantamentos-rj |
| `id` | balancete-extraorcamentario |
| `lancada` | comparativo-da-receita-lancada-com-arrecadada |
| `receitaArrecadacao.lancada` | comparativo-da-receita-lancada-com-arrecadada |
| `receitaExtraExercicio.id` | balancete-extraorcamentario |
| `receitaExtraExercicio.receitaExtra.descricao` | balancete-extraorcamentario |
| `receitaExtraExercicio.receitaExtra.id` | balancete-extraorcamentario |
| `receitaExtraExercicio.receitaExtra.tipo` | balancete-extraorcamentario |
| `receitaOrcamentaria.natureza.numero` | anexo-02-recursos-recebidos-transferencias-voluntarias |
| `tipoAditivo` | balancete-extraorcamentario |
| `totalDeducoes` | comparativo-da-receita-lancada-com-arrecadada |
| `valor` | anexo-02-recursos-recebidos-transferencias-voluntarias, balancete-extraorcamentario, comparativo-da-receita-lancada-com-arrecadada |

## Dados.contabilidade.v1.receitasDevolucoes

Usado em 2 exemplo(s): dados-arrecadacao-diario-lancamento, nota-de-devolucao-da-receita

| Campo | Visto em |
|---|---|
| `despesaExtra.baixa.data` | dados-arrecadacao-diario-lancamento |
| `despesaExtra.exercicio.ano` | dados-arrecadacao-diario-lancamento |
| `devolucao.deducao.deducaoReceita.descricao` | nota-de-devolucao-da-receita |
| `devolucao.id` | nota-de-devolucao-da-receita |
| `id` | nota-de-devolucao-da-receita |
| `receita.loa.exercicio.ano` | nota-de-devolucao-da-receita |
| `receita.natureza.descricao` | nota-de-devolucao-da-receita |
| `receita.natureza.numero` | nota-de-devolucao-da-receita |
| `retencaoVinculo.retencaoExercicio.receita.natureza.numero` | dados-arrecadacao-diario-lancamento |
| `retencaoVinculo.valor` | dados-arrecadacao-diario-lancamento |
| `valor` | nota-de-devolucao-da-receita |

## Dados.contabilidade.v1.receitasExtras

Usado em 1 exemplo(s): balanco-da-execucao-orcamentaria-e-financeira

| Campo | Visto em |
|---|---|
| `descricao` | balanco-da-execucao-orcamentaria-e-financeira |
| `tipo` | balanco-da-execucao-orcamentaria-e-financeira |

## Dados.contabilidade.v1.receitasExtrasExercicio

Usado em 5 exemplo(s): anexo-17-demonstrativo-da-divida-flutuante, balancete-da-despesa, extrato-extraorcamentario, relacao-de-despesa-extra-emitida-liquidada-modelo-2, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj

| Campo | Visto em |
|---|---|
| `entidade.id` | anexo-17-demonstrativo-da-divida-flutuante, balancete-da-despesa |
| `exercicio.ano` | balancete-da-despesa |
| `id` | anexo-17-demonstrativo-da-divida-flutuante, balancete-da-despesa |
| `receitaExtra.descricao` | anexo-17-demonstrativo-da-divida-flutuante, balancete-da-despesa |
| `receitaExtra.id` | anexo-17-demonstrativo-da-divida-flutuante, balancete-da-despesa, extrato-extraorcamentario, relacao-de-despesa-extra-emitida-liquidada-modelo-2 (+1) |
| `receitaExtra.tipo` | anexo-17-demonstrativo-da-divida-flutuante, balancete-da-despesa |

## Dados.contabilidade.v1.receitasNaoPrevistas

Usado em 1 exemplo(s): relatorio-orcamento-da-receita

| Campo | Visto em |
|---|---|
| `entidade.id` | relatorio-orcamento-da-receita |
| `entidade.nome` | relatorio-orcamento-da-receita |
| `entidade.uf` | relatorio-orcamento-da-receita |
| `id` | relatorio-orcamento-da-receita |
| `loa.exercicio.ano` | relatorio-orcamento-da-receita |
| `metaFinanceira` | relatorio-orcamento-da-receita |
| `natureza.descricao` | relatorio-orcamento-da-receita |
| `natureza.numero` | relatorio-orcamento-da-receita |
| `numero` | relatorio-orcamento-da-receita |
| `organograma.descricao` | relatorio-orcamento-da-receita |
| `organograma.numero` | relatorio-orcamento-da-receita |

## Dados.contabilidade.v1.receitasTributacaoExercicio

Usado em 5 exemplo(s): conciliacao-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-pr, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-rj, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-validacoes

| Campo | Visto em |
|---|---|
| `exercicio.ano` | relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-pr, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-rj, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-validacoes |
| `receitaOrcamentaria.id` | conciliacao-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-pr, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-rj (+1) |
| `receitaOrcamentaria.natureza.descricao` | conciliacao-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-pr, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-rj (+1) |
| `receitaOrcamentaria.natureza.id` | relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-pr, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-rj, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-validacoes |
| `receitaOrcamentaria.natureza.numero` | conciliacao-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-pr, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-rj (+1) |
| `receitaOrcamentaria.natureza.tipo` | relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-pr, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-rj, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-validacoes |
| `receitaOrcamentaria.numero` | relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-pr, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-rj, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-validacoes |
| `receitaTributacao.configuracao.entidade.nome` | relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-pr, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-rj |
| `receitaTributacao.descricao` | conciliacao-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-pr, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-rj (+1) |
| `receitaTributacao.id` | conciliacao-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-pr, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-rj (+1) |
| `receitaTributacao.tipo` | conciliacao-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-pr, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-rj (+1) |

## Dados.contabilidade.v1.recurso

Usado em 2 exemplo(s): nota-de-arrecadacao, relacao-de-arrecadacao

| Campo | Visto em |
|---|---|
| `deducaoAnulacao.deducaoArrecadacao.id` | relacao-de-arrecadacao |
| `deducaoAnulacao.receitaAnulacao.anulacaoArrecadacao.id` | relacao-de-arrecadacao |
| `deducaoAnulacao.receitaAnulacao.anulacaoArrecadacao.origemIntegracao` | relacao-de-arrecadacao |
| `deducaoAnulacao.receitaAnulacao.receitaArrecadacao.arrecadacao.id` | relacao-de-arrecadacao |
| `deducaoAnulacao.receitaAnulacao.receitaArrecadacao.id` | relacao-de-arrecadacao |
| `deducaoArrecadacao.receitaArrecadacao.arrecadacao.data` | nota-de-arrecadacao |
| `deducaoArrecadacao.receitaArrecadacao.arrecadacao.entidade.id` | nota-de-arrecadacao |
| `deducaoArrecadacao.receitaArrecadacao.arrecadacao.entidade.nome` | nota-de-arrecadacao |
| `deducaoArrecadacao.receitaArrecadacao.arrecadacao.id` | nota-de-arrecadacao |
| `deducaoArrecadacao.receitaArrecadacao.arrecadacao.valor` | nota-de-arrecadacao |
| `entidade.id` | nota-de-arrecadacao, relacao-de-arrecadacao |
| `entidade.nome` | nota-de-arrecadacao |
| `exercicio.ano` | nota-de-arrecadacao, relacao-de-arrecadacao |
| `id` | relacao-de-arrecadacao |
| `recurso.id` | relacao-de-arrecadacao |
| `recurso.numero` | relacao-de-arrecadacao |
| `valor` | relacao-de-arrecadacao |

## Dados.contabilidade.v1.recursoSaldoInicialEmDinheiro

Usado em 1 exemplo(s): quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos

| Campo | Visto em |
|---|---|
| `recursoVinculo.recurso.tipo` | quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `recursoVinculo.tipoPositivoNegativo` | quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `recursoVinculo.valor` | quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `saldoInicialEmDinheiro.data` | quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `saldoInicialEmDinheiro.exercicio.ano` | quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |

## Dados.contabilidade.v1.recursoVinculo

Usado em 2 exemplo(s): nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente

| Campo | Visto em |
|---|---|
| `recurso.descricao` | nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `recurso.numero` | nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `recurso.superavitFinanceiro` | nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |
| `recurso.tipo` | nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente |

## Dados.contabilidade.v1.recursos

Usado em 112 exemplo(s): 9-encerramento-da-execucao-dos-grupos-de-controle-2022-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2023-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2025-rj, 9-encerramento-da-execucao-dos-grupos-de-controle-2026-rj, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada, anexo-11-comparativo-da-despesa-autorizada-com-a-realizada-rj, anexo-12-balanco-orcamentario-relatorio, anexo-13-balanco-financeiro ...

| Campo | Visto em |
|---|---|
| `bloqueio.data` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-bloqueio, nota-de-bloqueio-itaguai (+4) |
| `bloqueio.despesa.acao.numero` | relatorio-de-despesas-bloqueadas |
| `bloqueio.despesa.funcao.numero` | relatorio-de-despesas-bloqueadas |
| `bloqueio.despesa.id` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-bloqueio, nota-de-bloqueio-itaguai (+2) |
| `bloqueio.despesa.natureza.numero` | relatorio-de-despesas-bloqueadas |
| `bloqueio.despesa.numero` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-bloqueio, nota-de-bloqueio-itaguai (+4) |
| `bloqueio.despesa.organograma.numero` | relatorio-de-despesas-bloqueadas |
| `bloqueio.despesa.programa.numero` | relatorio-de-despesas-bloqueadas |
| `bloqueio.despesa.subfuncao.numero` | relatorio-de-despesas-bloqueadas |
| `bloqueio.entidade.id` | nota-de-bloqueio-rj |
| `bloqueio.entidade.nome` | nota-de-bloqueio-rj |
| `bloqueio.exercicio.ano` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-bloqueio-rj |
| `bloqueio.finalidade` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-bloqueio, nota-de-bloqueio-itaguai (+4) |
| `bloqueio.id` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-bloqueio, nota-de-bloqueio-itaguai (+3) |
| `bloqueio.processoAdministrativo.anoProcesso` | nota-de-bloqueio, nota-de-bloqueio-itaguai, nota-de-bloqueio-pmr, relacao-de-bloqueio-e-desbloqueio (+1) |
| `bloqueio.processoAdministrativo.numeroProcesso` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-bloqueio, nota-de-bloqueio-itaguai (+3) |
| `bloqueio.situacao` | nota-de-bloqueio, nota-de-bloqueio-itaguai, nota-de-bloqueio-pmr, relacao-de-bloqueio-e-desbloqueio (+2) |
| `bloqueio.tipo.tipoBloqueio.descricao` | relatorio-de-despesas-bloqueadas |
| `bloqueio.valor` | nota-de-bloqueio, nota-de-bloqueio-itaguai, nota-de-bloqueio-pmr, relacao-de-bloqueio-e-desbloqueio (+2) |
| `camposAdicionais.padrao.recursos_tce` | exportar-saldos-para-prefeitura, lrf-gastos-com-a-educacao-rj, lrf-gastos-com-a-educacao-rj-2022, lrf-gastos-com-a-educacao-rj-2023 (+4) |
| `classificacaoDespesaExtra.despesaExtra.baixa.data` | balancete-extraorcamentario, extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.despesaExtra.credor.id` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.despesaExtra.credor.nome` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.despesaExtra.credor.nomeFantasia` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.despesaExtra.credor.tipo` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.despesaExtra.data` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.despesaExtra.exercicio.ano` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.despesaExtra.id` | balancete-extraorcamentario, extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.despesaExtra.tipo` | balancete-extraorcamentario |
| `classificacaoDespesaExtra.despesaExtra.valor` | balancete-extraorcamentario |
| `classificacaoDespesaExtra.entidade.id` | balancete-extraorcamentario |
| `classificacaoDespesaExtra.entidade.nome` | balancete-extraorcamentario |
| `classificacaoDespesaExtra.exercicio.ano` | balancete-extraorcamentario |
| `classificacaoDespesaExtra.id` | balancete-extraorcamentario |
| `classificacaoDespesaExtra.receitaExtra.descricao` | balancete-extraorcamentario |
| `classificacaoDespesaExtra.receitaExtra.tipo` | balancete-extraorcamentario |
| `classificacaoDespesaExtra.retencao.descricao` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.retencao.id` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.retencao.pagamentoAntecipado` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.retencao.tipo` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `classificacaoDespesaExtra.tipo` | balancete-extraorcamentario, extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `configuracao.emUso` | integridade-da-escrituracao-das-disponibilidades-de-fontes-de-recursos-dfrs, previsao-e-execucao-da-receita-e-da-despesa, relacao-de-excesso-de-arrecadacao |
| `configuracao.id` | integridade-da-escrituracao-das-disponibilidades-de-fontes-de-recursos-dfrs, previsao-e-execucao-da-receita-e-da-despesa, relacao-de-excesso-de-arrecadacao, relacao-de-liquidacao-paga-e-a-pagar |
| `contaBancariaEntidade.conta.banco.nome` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `contaBancariaEntidade.conta.banco.numeroBanco` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `creditoOrcamentario.dataSancao` | anexo-12-balanco-orcamentario-relatorio, decreto-de-alteracoes-orcamentarias-nao-orquestrar, ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj (+8) |
| `creditoOrcamentario.despesa.acao.descricao` | relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `creditoOrcamentario.despesa.acao.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, relacao-de-alteracoes-orcamentarias-da-despesa (+3) |
| `creditoOrcamentario.despesa.entidade.id` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria (+3) |
| `creditoOrcamentario.despesa.entidade.nome` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria (+3) |
| `creditoOrcamentario.despesa.funcao.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa-rj, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj |
| `creditoOrcamentario.despesa.id` | dados-de-despesas, decreto-de-alteracoes-orcamentarias-nao-orquestrar, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj |
| `creditoOrcamentario.despesa.natureza.descricao` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, relacao-de-alteracoes-orcamentarias-da-despesa (+1) |
| `creditoOrcamentario.despesa.natureza.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, relacao-de-alteracoes-orcamentarias-da-despesa (+3) |
| `creditoOrcamentario.despesa.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, relacao-de-alteracoes-orcamentarias-da-despesa-rj (+3) |
| `creditoOrcamentario.despesa.organograma.descricao` | decreto-de-alteracoes-orcamentarias-nao-orquestrar |
| `creditoOrcamentario.despesa.organograma.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, relacao-de-alteracoes-orcamentarias-da-despesa-rj (+2) |
| `creditoOrcamentario.despesa.organograma.organogramaPai.descricao` | decreto-de-alteracoes-orcamentarias-nao-orquestrar |
| `creditoOrcamentario.despesa.organograma.organogramaPai.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar |
| `creditoOrcamentario.despesa.programa.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa-rj, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj |
| `creditoOrcamentario.despesa.subfuncao.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa-rj, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj |
| `creditoOrcamentario.id` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, ficha-orcamentaria-modelo-especifico (+9) |
| `creditoOrcamentario.situacao` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao (+3) |
| `creditoOrcamentario.tipo` | anexo-12-balanco-orcamentario-relatorio |
| `creditoOrcamentario.valor` | ficha-orcamentaria-modelo-especifico, nota-de-empenho-com-no-da-despesa, situacao-da-despesa-rj |
| `creditoOrcamentario.via` | anexo-12-balanco-orcamentario-relatorio, decreto-de-alteracoes-orcamentarias-nao-orquestrar, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj (+1) |
| `deducaoAnulacao.deducaoArrecadacao.id` | relacao-de-arrecadacao |
| `deducaoAnulacao.receitaAnulacao.anulacaoArrecadacao.id` | relacao-de-arrecadacao |
| `deducaoAnulacao.receitaAnulacao.anulacaoArrecadacao.origemIntegracao` | relacao-de-arrecadacao |
| `deducaoAnulacao.receitaAnulacao.receitaArrecadacao.arrecadacao.id` | relacao-de-arrecadacao |
| `deducaoAnulacao.receitaAnulacao.receitaArrecadacao.id` | relacao-de-arrecadacao |
| `desbloqueio.bloqueio.data` | nota-de-bloqueio, nota-de-bloqueio-itaguai, nota-de-desbloqueio, nota-de-desbloqueio-itaguai (+3) |
| `desbloqueio.bloqueio.despesa.id` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-desbloqueio, nota-de-desbloqueio-itaguai (+3) |
| `desbloqueio.bloqueio.despesa.numero` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-desbloqueio, nota-de-desbloqueio-itaguai (+3) |
| `desbloqueio.bloqueio.finalidade` | nota-de-desbloqueio, nota-de-desbloqueio-itaguai, nota-de-desbloqueio-rj, relacao-de-bloqueio-e-desbloqueio (+1) |
| `desbloqueio.bloqueio.id` | nota-de-bloqueio, nota-de-bloqueio-itaguai, nota-de-desbloqueio, nota-de-desbloqueio-itaguai (+3) |
| `desbloqueio.bloqueio.processoAdministrativo.anoProcesso` | nota-de-desbloqueio, nota-de-desbloqueio-itaguai, nota-de-desbloqueio-rj |
| `desbloqueio.bloqueio.processoAdministrativo.numeroProcesso` | nota-de-desbloqueio, nota-de-desbloqueio-itaguai, nota-de-desbloqueio-rj |
| `desbloqueio.bloqueio.situacao` | nota-de-desbloqueio, nota-de-desbloqueio-itaguai, nota-de-desbloqueio-rj |
| `desbloqueio.bloqueio.valor` | nota-de-desbloqueio, nota-de-desbloqueio-itaguai, nota-de-desbloqueio-rj, relacao-de-bloqueio-e-desbloqueio (+1) |
| `desbloqueio.data` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-bloqueio, nota-de-bloqueio-itaguai (+16) |
| `desbloqueio.entidade.id` | nota-de-desbloqueio, nota-de-desbloqueio-itaguai, nota-de-desbloqueio-rj |
| `desbloqueio.entidade.nome` | nota-de-desbloqueio, nota-de-desbloqueio-itaguai, nota-de-desbloqueio-rj |
| `desbloqueio.exercicio.ano` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-desbloqueio, nota-de-desbloqueio-itaguai (+1) |
| `desbloqueio.finalidade` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj, nota-de-desbloqueio, nota-de-desbloqueio-itaguai (+3) |
| `desbloqueio.id` | nota-de-bloqueio, nota-de-bloqueio-itaguai, nota-de-bloqueio-rj, nota-de-desbloqueio (+4) |
| `desbloqueio.valor` | nota-de-bloqueio, nota-de-bloqueio-itaguai, nota-de-desbloqueio, nota-de-desbloqueio-itaguai (+3) |
| `descricao` | 9-encerramento-da-execucao-dos-grupos-de-controle-2022-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2023-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2025-rj, 9-encerramento-da-execucao-dos-grupos-de-controle-2026-rj (+28) |
| `despesaExtra.baixa.data` | balancete-extraorcamentario |
| `despesaExtra.id` | balancete-extraorcamentario, relacao-de-pagamentos-efetuados-rj |
| `despesaExtra.tipo` | balancete-extraorcamentario |
| `despesaExtra.valor` | balancete-extraorcamentario |
| `emenda.beneficiario.id` | execucao-da-despesa-de-emendas-parlamentares |
| `emenda.beneficiario.nome` | execucao-da-despesa-de-emendas-parlamentares |
| `emenda.descricao` | execucao-da-despesa-de-emendas-parlamentares, execucao-da-receita-de-emendas-parlamentares |
| `emenda.id` | execucao-da-despesa-de-emendas-parlamentares, execucao-da-receita-de-emendas-parlamentares |
| `emenda.modalidade` | execucao-da-despesa-de-emendas-parlamentares, execucao-da-receita-de-emendas-parlamentares |
| `emenda.numeroCadastro` | execucao-da-despesa-de-emendas-parlamentares, execucao-da-receita-de-emendas-parlamentares |
| `emenda.numeroPlanoAcao` | execucao-da-despesa-de-emendas-parlamentares, execucao-da-receita-de-emendas-parlamentares |
| `emenda.situacao` | execucao-da-despesa-de-emendas-parlamentares |
| `emenda.transferenciaEspecial` | execucao-da-despesa-de-emendas-parlamentares, execucao-da-receita-de-emendas-parlamentares |
| `emenda.valorPrevisto` | execucao-da-despesa-de-emendas-parlamentares |
| `entidade.id` | relacao-de-arrecadacao |
| `entidade.nome` | relacao-de-arrecadacao |
| `equivalencia.id` | componente-sigein-util-contabil |
| `equivalencia.mascara` | componente-sigein-util-contabil |
| `exercicio.ano` | dados-arrecadacoes-diario, relacao-de-arrecadacao |
| `id` | 9-encerramento-da-execucao-dos-grupos-de-controle-2022-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2023-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2025-rj, 9-encerramento-da-execucao-dos-grupos-de-controle-2026-rj (+37) |
| `marcadores` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, componente-bth-contabil-utilitarios-auxiliar-cadastral |
| `nivel` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio (+1) |
| `numero` | 9-encerramento-da-execucao-dos-grupos-de-controle-2022-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2023-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2025-rj, 9-encerramento-da-execucao-dos-grupos-de-controle-2026-rj (+42) |
| `numeroFormatado` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio (+7) |
| `numeroFormatadoReduzido` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-14-balanco-patrimonial, anexo-14-balanco-patrimonial-relatorio |
| `operacaoBancaria.data` | quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `operacaoBancaria.id` | quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `operacaoBancaria.valor` | quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao` | anexo-12-balanco-orcamentario-relatorio, decreto-de-alteracoes-orcamentarias-nao-orquestrar, ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj (+6) |
| `origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.entidade.id` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj |
| `origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.entidade.nome` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj |
| `origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.numero` | relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.organograma.numero` | relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.organograma.organogramaPai.numero` | relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `origemCreditoOrcamentarioVinculo.creditoOrcamentario.exercicio.ano` | balancete-dos-recursos |
| `origemCreditoOrcamentarioVinculo.creditoOrcamentario.finalidade` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj |
| `origemCreditoOrcamentarioVinculo.creditoOrcamentario.id` | balancete-dos-recursos, decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj (+6) |
| `origemCreditoOrcamentarioVinculo.creditoOrcamentario.situacao` | ficha-orcamentaria-modelo-especifico, ficha-orcamentaria-rj |
| `origemCreditoOrcamentarioVinculo.creditoOrcamentario.via` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj, total-da-despesa-executada-por-tipo-de-credito-rj |
| `origemCreditoOrcamentarioVinculo.despesa.acao.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador (+1) |
| `origemCreditoOrcamentarioVinculo.despesa.entidade.id` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj |
| `origemCreditoOrcamentarioVinculo.despesa.entidade.nome` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj |
| `origemCreditoOrcamentarioVinculo.despesa.funcao.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj |
| `origemCreditoOrcamentarioVinculo.despesa.id` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj |
| `origemCreditoOrcamentarioVinculo.despesa.natureza.descricao` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj |
| `origemCreditoOrcamentarioVinculo.despesa.natureza.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador (+1) |
| `origemCreditoOrcamentarioVinculo.despesa.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa-rj, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj |
| `origemCreditoOrcamentarioVinculo.despesa.organograma.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador (+1) |
| `origemCreditoOrcamentarioVinculo.despesa.programa.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj |
| `origemCreditoOrcamentarioVinculo.despesa.subfuncao.numero` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador, relatorio-de-alteracoes-orcamentarias-rj |
| `origemCreditoOrcamentarioVinculo.id` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria (+4) |
| `origemCreditoOrcamentarioVinculo.motivo` | relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria, relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao` | decreto-de-alteracoes-orcamentarias-nao-orquestrar, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria (+3) |
| `origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento` | balancete-dos-recursos, decreto-de-alteracoes-orcamentarias-nao-orquestrar, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj (+6) |
| `origemCreditoOrcamentarioVinculo.tipo` | relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria, relacao-de-alteracoes-orcamentarias-da-despesa-rj |
| `origemCreditoOrcamentarioVinculo.valor` | nota-de-empenho-com-no-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa, relacao-de-alteracoes-orcamentarias-da-despesa-com-funcao-e-subfuncao, relacao-de-alteracoes-orcamentarias-da-despesa-quebra-por-recurso-tipo-de-alteracao-orcamentaria (+1) |
| `receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.id` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.motivo` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.anulacaoArrecadacao.arrecadacao.id` | boletim-diario-da-receita |
| `receitaAnulacaoArrecadacao.exercicio.ano` | boletim-diario-da-receita |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.id` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.nome` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.numeroAgencia` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.id` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.nome` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.numeroBanco` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.id` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.data` | nota-de-anulacao-de-arrecadacao, relacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.entidade.id` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.entidade.nome` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.especificacao` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.id` | nota-de-anulacao-de-arrecadacao, relacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.numeroDocumento` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.receitaExtra.descricao` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.receitaExtra.id` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.receitaExtra.tipo` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.retencao.descricao` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.retencao.id` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.retencao.tipo` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.situacao` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.tipoClassificacao` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.tipoConta` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.id` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.tipo` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.valor` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.id` | nota-de-anulacao-de-arrecadacao, relacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.lancada` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao` | boletim-diario-da-receita, nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.id` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.tipo` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.id` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.natureza.descricao` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.natureza.id` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.natureza.numero` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.numero` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.totalDeducoes` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.valor` | nota-de-anulacao-de-arrecadacao |
| `receitaAnulacaoArrecadacao.valor` | boletim-diario-da-receita, nota-de-anulacao-de-arrecadacao |
| `receitaArrecadacao.arrecadacao.data` | boletim-diario-da-receita, nota-de-arrecadacao |
| `receitaArrecadacao.arrecadacao.especificacao` | nota-de-arrecadacao |
| `receitaArrecadacao.arrecadacao.id` | boletim-diario-da-receita, nota-de-arrecadacao |
| `receitaArrecadacao.arrecadacao.numeroDocumento` | nota-de-arrecadacao, relacao-de-arrecadacao |
| `receitaArrecadacao.arrecadacao.receitaExtra.descricao` | nota-de-arrecadacao |
| `receitaArrecadacao.arrecadacao.receitaExtra.id` | nota-de-arrecadacao |
| `receitaArrecadacao.arrecadacao.receitaExtra.tipo` | nota-de-arrecadacao |
| `receitaArrecadacao.arrecadacao.tipoConta` | nota-de-arrecadacao |
| `receitaArrecadacao.arrecadacao.valor` | nota-de-arrecadacao |
| `receitaArrecadacao.contratacao.id` | dados-arrecadacoes-diario |
| `receitaArrecadacao.contratacao.numeroContratacao` | dados-arrecadacoes-diario |
| `receitaArrecadacao.convenio.id` | dados-arrecadacoes-diario |
| `receitaArrecadacao.convenio.numeroConvenio` | dados-arrecadacoes-diario |
| `receitaArrecadacao.entidade.id` | boletim-diario-da-receita |
| `receitaArrecadacao.id` | nota-de-arrecadacao, relacao-de-arrecadacao |
| `receitaArrecadacao.lancada` | nota-de-arrecadacao |
| `receitaArrecadacao.receitaOrcamentaria.id` | nota-de-arrecadacao |
| `receitaArrecadacao.receitaOrcamentaria.natureza.descricao` | nota-de-arrecadacao |
| `receitaArrecadacao.receitaOrcamentaria.natureza.id` | nota-de-arrecadacao |
| `receitaArrecadacao.receitaOrcamentaria.natureza.numero` | nota-de-arrecadacao |
| `receitaArrecadacao.receitaOrcamentaria.numero` | nota-de-arrecadacao |
| `receitaArrecadacao.receitaOrcamentaria.organograma.numero` | nota-de-arrecadacao |
| `receitaArrecadacao.receitaOrcamentaria.organograma.organogramaPai.numero` | nota-de-arrecadacao |
| `receitaArrecadacao.totalDeducoes` | nota-de-arrecadacao |
| `receitaArrecadacao.valor` | nota-de-arrecadacao |
| `receitaExtraExercicio.entidade.id` | balancete-extraorcamentario |
| `receitaExtraExercicio.entidade.nome` | consulta-movimentacao-de-recursos-para-exclusao |
| `receitaExtraExercicio.exercicio.ano` | balancete-extraorcamentario, consulta-movimentacao-de-recursos-para-exclusao |
| `receitaExtraExercicio.receitaExtra.descricao` | balancete-extraorcamentario |
| `receitaExtraExercicio.receitaExtra.tipo` | balancete-extraorcamentario |
| `recurso.descricao` | balancete-extraorcamentario, dados-arrecadacoes-diario |
| `recurso.id` | relacao-de-arrecadacao |
| `recurso.numero` | balancete-extraorcamentario, dados-arrecadacoes-diario, relacao-de-arrecadacao |
| `recursoArrecadacao.receitaArrecadacao.id` | relacao-de-arrecadacao |
| `recursoArrecadacao.recurso.descricao` | nota-de-anulacao-de-arrecadacao |
| `recursoArrecadacao.recurso.id` | nota-de-anulacao-de-arrecadacao |
| `recursoArrecadacao.recurso.numero` | nota-de-anulacao-de-arrecadacao |
| `recursoArrecadacao.valor` | nota-de-anulacao-de-arrecadacao |
| `recursoSuperavitFinanceiro.descricao` | componente-bth-contabil-utilitarios-auxiliar-cadastral, relacao-de-despesas-a-pagar-por-ordem-cronologica, vdc-g16-cadastros-de-recursos-de-sf-superavit-financeiro-inconsistentes |
| `recursoSuperavitFinanceiro.id` | balancete-dos-recursos, componente-bth-contabil-utilitarios-auxiliar-cadastral, integridade-da-escrituracao-das-disponibilidades-de-fontes-de-recursos-dfrs, previsao-e-execucao-da-receita-e-da-despesa (+3) |
| `recursoSuperavitFinanceiro.marcadores` | componente-bth-contabil-utilitarios-auxiliar-cadastral |
| `recursoSuperavitFinanceiro.numero` | balancete-dos-recursos, componente-bth-contabil-utilitarios-auxiliar-cadastral, integridade-da-escrituracao-das-disponibilidades-de-fontes-de-recursos-dfrs, previsao-e-execucao-da-receita-e-da-despesa (+3) |
| `recursoSuperavitFinanceiro.numeroFormatado` | balancete-dos-recursos, integridade-da-escrituracao-das-disponibilidades-de-fontes-de-recursos-dfrs, previsao-e-execucao-da-receita-e-da-despesa, relacao-de-despesas-a-pagar-por-ordem-cronologica (+1) |
| `recursoSuperavitFinanceiro.recursoSuperavitFinanceiroAutomatico` | dados-especificacao-tce |
| `recursoSuperavitFinanceiro.superavitFinanceiro` | balancete-dos-recursos, integridade-da-escrituracao-das-disponibilidades-de-fontes-de-recursos-dfrs, previsao-e-execucao-da-receita-e-da-despesa, relacao-de-excesso-de-arrecadacao |
| `recursoSuperavitFinanceiroAutomatico` | relacao-de-fontes-de-recursos, relacao-de-fontes-de-recursos-relatorio, vdc-g16-cadastros-de-recursos-de-sf-superavit-financeiro-inconsistentes |
| `recursoVinculo.contaBancariaAdministradora.conta.digito` | balancete-dos-recursos |
| `recursoVinculo.contaBancariaAdministradora.conta.numero` | balancete-dos-recursos |
| `recursoVinculo.contaBancariaAdministradora.descricao` | balancete-dos-recursos |
| `recursoVinculo.contaBancariaAdministradora.id` | balancete-dos-recursos |
| `recursoVinculo.entidade.id` | balancete-da-despesa, decreto-de-alteracoes-orcamentarias-nao-orquestrar, extrato-de-retencoes-consignacoes-entradas-e-saidas, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador (+1) |
| `recursoVinculo.entidade.nome` | balancete-da-despesa, decreto-de-alteracoes-orcamentarias-nao-orquestrar, extrato-de-retencoes-consignacoes-entradas-e-saidas, relatorio-de-alteracoes-orcamentarias-por-recurso-totalizador (+1) |
| `recursoVinculo.id` | anexo-12-balanco-orcamentario-relatorio, balancete-da-despesa, balancete-da-receita, boletim-diario-da-receita (+5) |
| `recursoVinculo.recurso.configuracao.id` | relatorio-de-alteracoes-orcamentarias-com-detalhamento-dos-recursos |
| `recursoVinculo.recurso.descricao` | balancete-da-despesa, balancete-da-receita, balancete-dos-recursos, balancete-extraorcamentario (+27) |
| `recursoVinculo.recurso.id` | balancete-da-despesa, balancete-da-receita, balancete-dos-recursos, decreto-de-alteracoes-orcamentarias-pmr-minuta (+11) |
| `recursoVinculo.recurso.nivel` | balancete-da-receita |
| `recursoVinculo.recurso.numero` | balancete-da-despesa, balancete-da-receita, balancete-dos-recursos, balancete-extraorcamentario (+29) |
| `recursoVinculo.recurso.recursoSuperavitFinanceiro.id` | balancete-da-despesa |
| `recursoVinculo.recurso.recursoSuperavitFinanceiro.numero` | balancete-da-despesa |
| `recursoVinculo.recurso.superavitFinanceiro` | balancete-da-despesa, balancete-da-receita, balancete-dos-recursos, decreto-de-alteracoes-orcamentarias-pmr-minuta (+5) |
| `recursoVinculo.recurso.tipo` | balancete-da-receita, nota-de-anulacao-de-despesa-extra, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, relacao-de-alteracoes-orcamentarias-da-despesa (+4) |
| `recursoVinculo.tipoPositivoNegativo` | anexo-12-balanco-orcamentario-relatorio, balancete-da-receita, decreto-de-alteracoes-orcamentarias-pmr-minuta, decreto-de-alteracoes-orcamentarias-rj (+2) |
| `recursoVinculo.valor` | anexo-12-balanco-orcamentario-relatorio, balancete-da-despesa, balancete-da-receita, balancete-dos-recursos (+45) |
| `retencaoVinculo.credor.credorFisica.pessoaFisica.cpf` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoVinculo.credor.credorJuridica.pessoaJuridica.cnpj` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoVinculo.credor.id` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoVinculo.credor.nome` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoVinculo.credor.nomeFantasia` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoVinculo.credor.tipo` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoVinculo.entidade.id` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoVinculo.entidade.nome` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoVinculo.id` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoVinculo.retencaoExercicio.retencao.descricao` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoVinculo.retencaoExercicio.retencao.tipo` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `superavitFinanceiro` | balancete-da-receita, balancete-dos-recursos, boletim-da-movimentacao-geral, componente-bth-contabil-utilitarios-auxiliar-cadastral (+13) |
| `tipo` | 9-encerramento-da-execucao-dos-grupos-de-controle-2022-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2023-mg, 9-encerramento-da-execucao-dos-grupos-de-controle-2025-rj, 9-encerramento-da-execucao-dos-grupos-de-controle-2026-rj (+25) |
| `valor` | componente-sigein-util-contabil, nota-de-anulacao-de-arrecadacao, relacao-de-arrecadacao |

## Dados.contabilidade.v1.recursosClassificacaoAnulacaoDespesaExtra

Usado em 2 exemplo(s): balancete-da-despesa, extrato-extraorcamentario

| Campo | Visto em |
|---|---|
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.data` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.anulacao.motivo` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorFisica.pessoaFisica.cpf` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.id` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.credor.nome` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.exercicio.ano` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.despesaExtra.numeroCadastro.numero` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.anulacaoDespesaExtra.numeroCadastro.numero` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.id` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.descricao` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.id` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.vinculoOrigem.receitaExtra.tipo` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.descricao` | extrato-extraorcamentario |
| `classificacaoAnulacaoDespesaExtra.vinculoOrigem.retencao.id` | extrato-extraorcamentario |
| `recursoVinculo.id` | balancete-da-despesa |
| `recursoVinculo.recurso.descricao` | balancete-da-despesa, extrato-extraorcamentario |
| `recursoVinculo.recurso.id` | balancete-da-despesa, extrato-extraorcamentario |
| `recursoVinculo.recurso.numero` | balancete-da-despesa, extrato-extraorcamentario |
| `recursoVinculo.recurso.superavitFinanceiro` | extrato-extraorcamentario |
| `recursoVinculo.recurso.tipo` | balancete-da-despesa |
| `recursoVinculo.tipoPositivoNegativo` | balancete-da-despesa |
| `recursoVinculo.valor` | balancete-da-despesa, extrato-extraorcamentario |

## Dados.contabilidade.v1.recursosEmpenhosExercicios

Usado em 19 exemplo(s): lrf-restos-a-pagar-rj-2022, nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-empenho, nota-de-anulacao-de-liquidacao, nota-de-anulacao-de-liquidacao-pmrf, nota-de-anulacao-de-pagamento, nota-de-empenho ...

| Campo | Visto em |
|---|---|
| `empenho.data` | lrf-restos-a-pagar-rj-2022 |
| `empenho.entidade.id` | lrf-restos-a-pagar-rj-2022 |
| `empenho.exercicio.ano` | relacao-de-liquidacao-emitida |
| `empenho.id` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-empenho, nota-de-anulacao-de-liquidacao (+14) |
| `empenho.numeroCadastro.numero` | lrf-restos-a-pagar-rj-2022 |
| `empenho.recursoVinculo.recurso.numero` | lrf-restos-a-pagar-rj-2022, nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `empenho.valor` | lrf-restos-a-pagar-rj-2022 |
| `exercicio.ano` | lrf-restos-a-pagar-rj-2022, nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-empenho (+15) |
| `id` | lrf-restos-a-pagar-rj-2022 |
| `recurso.descricao` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-empenho, nota-de-anulacao-de-liquidacao (+10) |
| `recurso.id` | relacao-de-liquidacao-paga-e-a-pagar |
| `recurso.numero` | lrf-restos-a-pagar-rj-2022, nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-empenho (+15) |
| `recurso.superavitFinanceiro` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-empenho, nota-de-anulacao-de-liquidacao (+10) |
| `recurso.tipo` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-empenho, nota-de-anulacao-de-liquidacao (+10) |

## Dados.contabilidade.v1.recursosSaldosIniciaisExtras

Usado em 4 exemplo(s): balancete-extraorcamentario, extrato-de-retencoes-consignacoes-entradas-e-saidas, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete

| Campo | Visto em |
|---|---|
| `recursoVinculo.entidade.id` | balancete-extraorcamentario, extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `recursoVinculo.entidade.nome` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `recursoVinculo.recurso.descricao` | balancete-extraorcamentario, extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `recursoVinculo.recurso.numero` | balancete-extraorcamentario, extrato-de-retencoes-consignacoes-entradas-e-saidas, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `recursoVinculo.recurso.tipo` | quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `recursoVinculo.tipoPositivoNegativo` | balancete-extraorcamentario, extrato-de-retencoes-consignacoes-entradas-e-saidas, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `recursoVinculo.valor` | balancete-extraorcamentario, extrato-de-retencoes-consignacoes-entradas-e-saidas, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `saldoInicialExtra.data` | quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `saldoInicialExtra.entidade.id` | balancete-extraorcamentario |
| `saldoInicialExtra.entidade.nome` | balancete-extraorcamentario |
| `saldoInicialExtra.exercicio.ano` | balancete-extraorcamentario, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `saldoInicialExtra.receitaExtra.descricao` | balancete-extraorcamentario, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `saldoInicialExtra.receitaExtra.id` | quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `saldoInicialExtra.receitaExtra.tipo` | balancete-extraorcamentario, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `saldoInicialExtra.retencao.descricao` | balancete-extraorcamentario, extrato-de-retencoes-consignacoes-entradas-e-saidas, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `saldoInicialExtra.retencao.id` | quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `saldoInicialExtra.retencao.pagamentoAntecipado` | extrato-de-retencoes-consignacoes-entradas-e-saidas, quadro-demonstrativo-orcamentario-e-financeiro-com-opcao-de-emitir-transferidos |
| `saldoInicialExtra.tipoClassificacao` | balancete-extraorcamentario, extrato-de-retencoes-consignacoes-entradas-e-saidas |

## Dados.contabilidade.v1.reembolsosRetencoesFontes

Usado em 2 exemplo(s): relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj

| Campo | Visto em |
|---|---|
| `reembolso.credorReinf.id` | relacao-de-comprovantes-do-efd-reinf-relatorio |
| `reembolso.deducaoReinf.descricao` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `reembolso.deducaoReinf.nomePlano` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `reembolso.deducaoReinf.relacaoDependencia` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `reembolso.deducaoReinf.tipoDeducao` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `reembolso.valor` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `retencaoFonteComprovante.comprovante.id` | relacao-de-comprovantes-do-efd-reinf-relatorio |

## Dados.contabilidade.v1.registroContabil

Usado em 43 exemplo(s): componente-rgf-anexo1-2026, conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc, conta-correntes-saldos-abertura-siconfi-2021-sc, conta-correntes-saldos-abertura-siconfi-2022-sc, conta-correntes-saldos-abertura-siconfi-2023-sc, conta-correntes-saldos-abertura-siconfi-2024-sc, conta-correntes-saldos-iniciais-siconfi ...

| Campo | Visto em |
|---|---|
| `configuracao.descricao` | vdc-rj5-superavit-controle-versus-superavit-financeiro, vdc-sc1-con200-superavit-controle-versus-superavit-financeiro, vdc-sc2-con600-entradas-e-saidas-versus-superavit-financeiro |
| `configuracao.id` | vdc-rj5-superavit-controle-versus-superavit-financeiro, vdc-sc1-con200-superavit-controle-versus-superavit-financeiro, vdc-sc2-con600-entradas-e-saidas-versus-superavit-financeiro |
| `conta.descricao` | conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc, conta-correntes-saldos-abertura-siconfi-2021-sc, conta-correntes-saldos-abertura-siconfi-2022-sc (+20) |
| `conta.id` | conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc, conta-correntes-saldos-abertura-siconfi-2021-sc, conta-correntes-saldos-abertura-siconfi-2022-sc (+25) |
| `conta.mascara` | componente-rgf-anexo1-2026, conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc, conta-correntes-saldos-abertura-siconfi-2021-sc (+26) |
| `conta.mascaraFormatada` | conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc, conta-correntes-saldos-abertura-siconfi-2021-sc, conta-correntes-saldos-abertura-siconfi-2022-sc (+19) |
| `conta.mascaraReduzida` | conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc, conta-correntes-saldos-abertura-siconfi-2021-sc, conta-correntes-saldos-abertura-siconfi-2022-sc (+14) |
| `conta.mascaraReduzidaFormatada` | conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc, conta-correntes-saldos-abertura-siconfi-2021-sc, conta-correntes-saldos-abertura-siconfi-2022-sc (+13) |
| `conta.nivel` | conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc, conta-correntes-saldos-abertura-siconfi-2021-sc, conta-correntes-saldos-abertura-siconfi-2022-sc (+13) |
| `conta.tipo` | componente-rgf-anexo1-2026, conta-correntes-saldos-abertura-siconfi-2019-sc, conta-correntes-saldos-abertura-siconfi-2020-sc, conta-correntes-saldos-abertura-siconfi-2021-sc (+18) |
| `contasCorrentes.chaveContaCorrente` | vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil, vdc-g14-saldo-extraorcamentario-de-pagamentos-antecipados-fisico-versus-contabil, vdc-g15-execucao-orcamentaria-da-receita-saldo-fisico-versus-saldo-contabil (+6) |
| `contasCorrentes.componentes.posicao` | relatorio-de-lancamento-contabil, relatorio-de-lancamento-contabil-rj, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil (+8) |
| `contasCorrentes.componentes.propriedade` | relatorio-de-lancamento-contabil, relatorio-de-lancamento-contabil-rj, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil (+8) |
| `contasCorrentes.componentes.valor` | relatorio-de-lancamento-contabil, relatorio-de-lancamento-contabil-rj, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil (+8) |
| `contasCorrentes.descricao` | relatorio-de-lancamento-contabil, relatorio-de-lancamento-contabil-rj, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil (+9) |
| `contasCorrentes.lote` | relatorio-de-lancamento-contabil, relatorio-de-lancamento-contabil-rj, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil (+9) |
| `contasCorrentes.tipo` | relatorio-de-lancamento-contabil, relatorio-de-lancamento-contabil-rj, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil (+9) |
| `contasCorrentes.valor` | relatorio-de-lancamento-contabil, relatorio-de-lancamento-contabil-rj, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil (+9) |
| `data` | componente-rgf-anexo1-2026, dados-de-transferencias, dados-lancamentos-de-retencoes, exportar-saldos-para-prefeitura (+23) |
| `documento.documentoEscrituracaoId` | livro-diario, livro-diario-paisagem, relatorio-de-lancamento-contabil, relatorio-de-lancamento-contabil-rj (+8) |
| `documento.documentoEscrituracaoNumeroControle` | livro-diario, livro-diario-paisagem, relatorio-de-conferencia-com-almoxarifado, relatorio-de-conferencia-com-almoxarifado-fms-resende (+7) |
| `documento.documentoOrigemId` | livro-diario, livro-diario-paisagem, relatorio-de-conferencia-com-almoxarifado, relatorio-de-conferencia-com-almoxarifado-fms-resende (+10) |
| `documento.estorno` | livro-diario, livro-diario-paisagem, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g8-2025-verifica-integridade-da-configuracao-dos-contas-correntes-da-msc-matriz-de-saldos (+2) |
| `documento.id` | dados-de-transferencias, livro-diario, livro-diario-paisagem, livro-razao (+9) |
| `documento.subdocumentoOrigemId` | livro-diario, livro-diario-paisagem, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil (+3) |
| `documento.tipo` | dados-de-transferencias, livro-diario, livro-diario-paisagem, relatorio-de-conferencia-com-almoxarifado (+17) |
| `documento.tipoSubdocumento` | livro-diario, livro-diario-paisagem, vdc-g24-saldo-do-passivo-financeiro-patrimonial-x-orcamentario, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil (+3) |
| `entidade` | dados-lancamentos-de-retencoes |
| `entidade.id` | relacao-de-escrituracao-de-documentos, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil, vdc-g14-saldo-extraorcamentario-de-pagamentos-antecipados-fisico-versus-contabil (+2) |
| `evento.descricaoEvento` | relatorio-de-lancamento-contabil, relatorio-de-lancamento-contabil-rj |
| `evento.numeroEvento` | relatorio-de-lancamento-contabil, relatorio-de-lancamento-contabil-rj |
| `exercicio` | dados-lancamentos-de-retencoes |
| `exercicio.ano` | vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil, vdc-g14-saldo-extraorcamentario-de-pagamentos-antecipados-fisico-versus-contabil, vdc-g15-execucao-orcamentaria-da-receita-saldo-fisico-versus-saldo-contabil (+4) |
| `historico` | dados-de-transferencias, exportar-saldos-para-prefeitura, livro-razao, livro-razao-rj (+18) |
| `id` | gerar-arquivo-siconfi-msc-2022, relatorio-de-conferencia-com-almoxarifado, relatorio-de-conferencia-com-almoxarifado-fms-resende, relatorio-de-conferencia-com-farmacia-fms-resende (+10) |
| `identificacao` | componente-rgf-anexo1-2026, dados-lancamentos-de-retencoes, gerar-arquivo-siconfi-msc-2022, livro-razao (+15) |
| `registroContabilId` | dados-de-transferencias, exportar-saldos-para-prefeitura, livro-razao, livro-razao-rj (+9) |
| `tipo` | componente-rgf-anexo1-2026, dados-de-transferencias, dados-lancamentos-de-retencoes, exportar-saldos-para-prefeitura (+23) |
| `valor` | componente-rgf-anexo1-2026, dados-de-transferencias, dados-lancamentos-de-retencoes, exportar-saldos-para-prefeitura (+23) |

## Dados.contabilidade.v1.registrosExtratoDespesas

Usado em 4 exemplo(s): balancete-dos-recursos, extrato-da-despesa, total-da-despesa-executada-por-tipo-de-credito-rj, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil

| Campo | Visto em |
|---|---|
| `data` | balancete-dos-recursos, extrato-da-despesa, total-da-despesa-executada-por-tipo-de-credito-rj, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `despesa.id` | extrato-da-despesa |
| `despesa.lotesMarcadores` | extrato-da-despesa |
| `despesa.marcadores` | extrato-da-despesa |
| `despesa.numero` | extrato-da-despesa |
| `exercicio.ano` | vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `id` | balancete-dos-recursos, extrato-da-despesa, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `idRegistro` | balancete-dos-recursos, extrato-da-despesa, total-da-despesa-executada-por-tipo-de-credito-rj, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `recurso.descricao` | balancete-dos-recursos, extrato-da-despesa |
| `recurso.id` | balancete-dos-recursos, extrato-da-despesa |
| `recurso.numero` | balancete-dos-recursos, extrato-da-despesa |
| `recurso.superavitFinanceiro` | balancete-dos-recursos, extrato-da-despesa |
| `recurso.tipo` | extrato-da-despesa |
| `recursoEmpenho.descricao` | balancete-dos-recursos |
| `recursoEmpenho.id` | balancete-dos-recursos |
| `recursoEmpenho.numero` | balancete-dos-recursos |
| `recursoEmpenho.superavitFinanceiro` | balancete-dos-recursos |
| `tipoRegistro` | balancete-dos-recursos, extrato-da-despesa, total-da-despesa-executada-por-tipo-de-credito-rj, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `tipoRegistroDetalhamento` | balancete-dos-recursos, extrato-da-despesa, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |
| `valor` | balancete-dos-recursos, extrato-da-despesa, vdc-g7-execucao-orcamentaria-da-despesa-saldo-fisico-versus-saldo-contabil |

## Dados.contabilidade.v1.registrosExtratoReceitas

Usado em 4 exemplo(s): balancete-dos-recursos, extrato-da-receita, vdc-g15-execucao-orcamentaria-da-receita-saldo-fisico-versus-saldo-contabil, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb

| Campo | Visto em |
|---|---|
| `data` | balancete-dos-recursos, extrato-da-receita, vdc-g15-execucao-orcamentaria-da-receita-saldo-fisico-versus-saldo-contabil, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `deducaoReceitaExercicio.deducaoReceita.id` | vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `deducaoReceitaExercicio.id` | vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `entidade.id` | extrato-da-receita, vdc-g15-execucao-orcamentaria-da-receita-saldo-fisico-versus-saldo-contabil |
| `entidade.nome` | extrato-da-receita |
| `exercicio.ano` | vdc-g15-execucao-orcamentaria-da-receita-saldo-fisico-versus-saldo-contabil |
| `id` | balancete-dos-recursos, extrato-da-receita |
| `idRegistro` | balancete-dos-recursos, extrato-da-receita, vdc-g15-execucao-orcamentaria-da-receita-saldo-fisico-versus-saldo-contabil, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `naturezaReceita.descricao` | vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `naturezaReceita.numero` | vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `receita.id` | extrato-da-receita |
| `receita.numero` | extrato-da-receita |
| `recurso.descricao` | balancete-dos-recursos |
| `recurso.id` | balancete-dos-recursos |
| `recurso.numero` | balancete-dos-recursos |
| `recurso.superavitFinanceiro` | balancete-dos-recursos |
| `tipoRegistro` | balancete-dos-recursos, extrato-da-receita, vdc-g15-execucao-orcamentaria-da-receita-saldo-fisico-versus-saldo-contabil, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `tipoRegistroDetalhamento` | balancete-dos-recursos, extrato-da-receita, vdc-g15-execucao-orcamentaria-da-receita-saldo-fisico-versus-saldo-contabil, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |
| `valor` | balancete-dos-recursos, extrato-da-receita, vdc-g15-execucao-orcamentaria-da-receita-saldo-fisico-versus-saldo-contabil, vdc-g23-verifica-deducao-de-20-da-receita-para-formacao-do-fundeb |

## Dados.contabilidade.v1.relacionamentoContaContabil

Usado em 1 exemplo(s): componente-bth-contabil-utilitarios-encerramento-inicio

| Campo | Visto em |
|---|---|
| `anoExercicio` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `configuracaoPlanoContasDestino.id` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `contaDestino.descricao` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `contaDestino.id` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `contaDestino.mascara` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `contaDestino.mascaraFormatada` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `contaDestino.mascaraFormatadaReduzida` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `contaDestino.nivel` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `contaDestino.tipo` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `contaOrigem.descricao` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `contaOrigem.mascara` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `contaOrigem.mascaraFormatada` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `contaOrigem.mascaraFormatadaReduzida` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `contaOrigem.nivel` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `contaOrigem.tipo` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `entidade` | componente-bth-contabil-utilitarios-encerramento-inicio |

## Dados.contabilidade.v1.relacionamentoDespesaEventoFolha

Usado em 1 exemplo(s): consulta-movimentacao-de-recursos-para-exclusao

| Campo | Visto em |
|---|---|
| `configuracao.entidade.nome` | consulta-movimentacao-de-recursos-para-exclusao |
| `exercicio.ano` | consulta-movimentacao-de-recursos-para-exclusao |
| `organizador.descricao` | consulta-movimentacao-de-recursos-para-exclusao |

## Dados.contabilidade.v1.relacionamentoEncargoFolha

Usado em 1 exemplo(s): consulta-movimentacao-de-recursos-para-exclusao

| Campo | Visto em |
|---|---|
| `configuracao.entidade.nome` | consulta-movimentacao-de-recursos-para-exclusao |
| `encargo.descricao` | consulta-movimentacao-de-recursos-para-exclusao |
| `exercicio.ano` | consulta-movimentacao-de-recursos-para-exclusao |

## Dados.contabilidade.v1.relacionamentoOrganogramas

Usado em 1 exemplo(s): relacao-da-situacao-da-despesa-e-extrato-do-credor

| Campo | Visto em |
|---|---|
| `organogramaOrigem.configuracao.id` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `organogramaOrigem.descricao` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `organogramaOrigem.numero` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `organogramaOrigem.numeroFormatado` | relacao-da-situacao-da-despesa-e-extrato-do-credor |
| `organogramaOrigem.numeroFormatadoReduzido` | relacao-da-situacao-da-despesa-e-extrato-do-credor |

## Dados.contabilidade.v1.relacionamentoRecurso

Usado em 10 exemplo(s): anexo-13-balanco-financeiro, balancete-da-despesa, componente-bth-contabil-utilitarios-encerramento-inicio, conta-correntes-saldos-iniciais-siconfi, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj ...

| Campo | Visto em |
|---|---|
| `id` | componente-bth-contabil-utilitarios-encerramento-inicio, conta-correntes-saldos-iniciais-siconfi, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado (+2) |
| `recursoDestino.descricao` | balancete-da-despesa, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado (+3) |
| `recursoDestino.id` | balancete-da-despesa, conta-correntes-saldos-iniciais-siconfi, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado (+3) |
| `recursoDestino.numero` | anexo-13-balanco-financeiro, balancete-da-despesa, componente-bth-contabil-utilitarios-encerramento-inicio, conta-correntes-saldos-iniciais-siconfi (+6) |
| `recursoDestino.superavitFinanceiro` | relacionamento-de-para-de-recursos |
| `recursoDestino.tipo` | custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj (+1) |
| `recursoOrigem.configuracao.id` | componente-bth-contabil-utilitarios-encerramento-inicio |
| `recursoOrigem.descricao` | balancete-da-despesa, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj (+2) |
| `recursoOrigem.id` | balancete-da-despesa, nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj (+2) |
| `recursoOrigem.numero` | anexo-13-balanco-financeiro, balancete-da-despesa, componente-bth-contabil-utilitarios-encerramento-inicio, conta-correntes-saldos-iniciais-siconfi (+5) |
| `recursoOrigem.superavitFinanceiro` | relacionamento-de-para-de-recursos |
| `recursoOrigem.tipo` | nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj, versao-em-lote-nota-de-liquidacao-pmp |

## Dados.contabilidade.v1.relatorioTransparenciaCloud

Usado em 1 exemplo(s): envio-de-relatorios-ao-contas-publicas-transparencia-cloud

| Campo | Visto em |
|---|---|
| `idRetorno` | envio-de-relatorios-ao-contas-publicas-transparencia-cloud |

## Dados.contabilidade.v1.responsaveis

Usado em 18 exemplo(s): 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-empenho-rj, nota-de-ordem-de-pagamento-rj, pca-municipal-modelo-36, pca-municipal-modelo-37, pca-municipal-modelo-38 ...

| Campo | Visto em |
|---|---|
| `camposAdicionais.padrao.matricula` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, pca-municipal-modelo-36, pca-municipal-modelo-37 (+11) |
| `dataInativacao` | nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-empenho-rj, nota-de-ordem-de-pagamento-rj |
| `descricaoCargo` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-empenho-rj (+11) |
| `id` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, pca-municipal-modelo-36, pca-municipal-modelo-37 (+11) |
| `nome` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-empenho-rj (+14) |
| `pessoaFisica.cpf` | nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-empenho-rj, nota-de-ordem-de-pagamento-rj |
| `registro` | 2021-e-anos-anteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties-por, 2022-e-anos-posteriores-pcg-deliberacao-285-modelo-19-quadro-f-1-despesas-custeadas-com-royalties, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-empenho-rj (+14) |

## Dados.contabilidade.v1.retencaoAnulacaoDespesaExtra

Usado em 1 exemplo(s): extrato-extraorcamentario

| Campo | Visto em |
|---|---|
| `anulacao.anulacao.data` | extrato-extraorcamentario |
| `anulacao.anulacao.motivo` | extrato-extraorcamentario |
| `anulacao.despesaExtra.credor.credorFisica.pessoaFisica.cpf` | extrato-extraorcamentario |
| `anulacao.despesaExtra.credor.credorJuridica.pessoaJuridica.cnpj` | extrato-extraorcamentario |
| `anulacao.despesaExtra.credor.nome` | extrato-extraorcamentario |
| `anulacao.despesaExtra.especificacao` | extrato-extraorcamentario |
| `anulacao.despesaExtra.exercicio.ano` | extrato-extraorcamentario |
| `anulacao.despesaExtra.numeroCadastro.numero` | extrato-extraorcamentario |
| `anulacao.numeroCadastro.numero` | extrato-extraorcamentario |
| `retencaoVinculo.id` | extrato-extraorcamentario |
| `retencaoVinculo.retencaoExercicio.retencao.descricao` | extrato-extraorcamentario |
| `retencaoVinculo.retencaoExercicio.retencao.id` | extrato-extraorcamentario |
| `retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado` | extrato-extraorcamentario |
| `retencaoVinculo.retencaoExercicio.retencao.tipo` | extrato-extraorcamentario |
| `retencaoVinculo.vinculoOrigem.credor.credorFisica.pessoaFisica.cpf` | extrato-extraorcamentario |
| `retencaoVinculo.vinculoOrigem.credor.credorJuridica.pessoaJuridica.cnpj` | extrato-extraorcamentario |
| `retencaoVinculo.vinculoOrigem.credor.id` | extrato-extraorcamentario |
| `retencaoVinculo.vinculoOrigem.credor.nome` | extrato-extraorcamentario |

## Dados.contabilidade.v1.retencoes

Usado em 58 exemplo(s): dados-arrecadacao-diario-lancamento, dados-de-anulacao-de-restos-a-pagar, dados-de-anulacoes-de-pagamentos, dados-de-pagamentos, dados-de-restos-a-pagar, dados-retencao, dados-retencao-liquidacao-anterior, despesas-em-aberto-por-data-de-vencimento ...

| Campo | Visto em |
|---|---|
| `anulacao.anulacao.data` | extrato-de-retencoes-consignacoes-entradas-e-saidas, relacao-de-pagamentos-efetuados-rj |
| `anulacao.anulacao.entidade.id` | relacao-de-pagamentos-efetuados-rj |
| `anulacao.anulacao.exercicio.ano` | extrato-de-retencoes-consignacoes-entradas-e-saidas, relacao-de-pagamentos-efetuados-rj |
| `anulacao.id` | nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente, relacao-de-pagamento-efetuado, relacao-de-pagamentos-efetuados-rj |
| `anulacao.liquidacao.id` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento, nota-de-empenho-folha-de-pagamento, nota-de-liquidacao-com-descontos (+2) |
| `anulacao.numeroCadastro.numero` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `anulacao.pagamento.id` | nota-de-empenho-folha-de-pagamento, relacao-de-empenho |
| `anulacao.restoPagar` | relacao-de-pagamentos-efetuados-rj |
| `anulacao.valor` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `baixa.contaBancariaEntidade.marcadores` | liquidacoes-em-aberto-por-data-de-vencimento |
| `classificacaoDespesaExtra.despesaExtra.dataVencimento` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `classificacaoDespesaExtra.despesaExtra.exercicio.ano` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `classificacaoDespesaExtra.despesaExtra.situacao` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `comprovante.data` | procurando-comprovantes-de-retencao-especifica-rj |
| `comprovante.numero` | procurando-comprovantes-de-retencao-especifica-rj |
| `credor.nome` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `data` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `dataMovimentacao` | relacao-de-empenho, relacao-de-empenhos |
| `dataVencimento` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `despesaExtra.baixa.contaBancariaEntidade.marcadores` | liquidacoes-em-aberto-por-data-de-vencimento |
| `despesaExtra.baixa.data` | dados-arrecadacao-diario-lancamento, relacao-de-pagamentos-efetuados-rj |
| `despesaExtra.credor.id` | relacao-de-pagamentos-efetuados-rj |
| `despesaExtra.entidade.id` | relacao-de-pagamentos-efetuados-rj |
| `despesaExtra.exercicio.ano` | dados-arrecadacao-diario-lancamento, despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento, relacao-de-pagamentos-efetuados-rj |
| `despesaExtra.id` | nota-de-anulacao-de-despesa-extra, nota-de-despesa-extra, nota-de-despesa-extra-com-origem, nota-de-despesa-extra-modelo-2 (+4) |
| `despesaExtra.numeroCadastro.numero` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `despesaExtra.situacao` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `despesaExtra.valor` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `empenho.data` | relacao-de-empenhos, relacao-de-empenhos-da-interacao-da-folha-de-pagamento |
| `empenho.despesaLancada` | relacao-de-empenhos |
| `empenho.especificacao` | relacao-de-empenhos, relacao-de-empenhos-da-interacao-da-folha-de-pagamento |
| `empenho.id` | relacao-de-empenho, relacao-de-empenhos, relacao-de-empenhos-da-interacao-da-folha-de-pagamento |
| `empenho.identificador` | relacao-de-empenhos, relacao-de-empenhos-da-interacao-da-folha-de-pagamento |
| `empenho.numeroCadastro.numero` | relacao-de-empenhos, relacao-de-empenhos-da-interacao-da-folha-de-pagamento |
| `empenho.tipo` | relacao-de-empenhos, relacao-de-empenhos-da-interacao-da-folha-de-pagamento |
| `empenho.valor` | relacao-de-empenhos, relacao-de-empenhos-da-interacao-da-folha-de-pagamento |
| `entidade.id` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento, relacao-de-empenho, relacao-de-empenhos |
| `entidade.nome` | procurando-comprovantes-de-retencao-especifica-rj, relacao-de-empenho, relacao-de-empenhos |
| `exercicio.ano` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `id` | extrato-de-retencoes-consignacoes-entradas-e-saidas, recibo-de-retencao-de-imposto, recibo-de-retencao-de-imposto-com-recurso, recibo-de-retencao-de-imposto-rj (+6) |
| `liquidacao.camposAdicionais.padrao.mesFolha` | pca-municipal-modelo-36 |
| `liquidacao.data` | dados-de-restos-a-pagar, extrato-de-retencoes-consignacoes-entradas-e-saidas, pca-municipal-modelo-36, recibo-de-retencao-de-imposto (+5) |
| `liquidacao.empenho.contrato.anoContratacao` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.contrato.anoSolicitacaoFornecimento` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.contrato.id` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.contrato.numeroContratacao` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.contrato.numeroSolicitacaoFornecimento` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.credor.credorFisica.pessoaFisica.cpf` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `liquidacao.empenho.credor.credorJuridica.pessoaJuridica.cnpj` | extrato-de-retencoes-consignacoes-entradas-e-saidas, relacao-de-pagamento-efetuado |
| `liquidacao.empenho.credor.id` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.credor.nome` | extrato-de-retencoes-consignacoes-entradas-e-saidas, relacao-de-pagamento-efetuado |
| `liquidacao.empenho.credor.tipo` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `liquidacao.empenho.despesa.acao.descricao` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.despesa.acao.id` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.despesa.acao.numero` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.despesa.natureza.numero` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.despesa.organograma.descricao` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.despesa.organograma.numero` | recibo-de-retencao-de-imposto, relacao-de-pagamento-efetuado |
| `liquidacao.empenho.despesa.organograma.organogramaPai.numero` | recibo-de-retencao-de-imposto |
| `liquidacao.empenho.diaria.credor.credorJuridica.pessoaJuridica.cnpj` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.diaria.credor.id` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.diaria.credor.nome` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.divida.credor.credorJuridica.pessoaJuridica.cnpj` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.divida.credor.id` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.divida.credor.nome` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.especificacao` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.exercicio.ano` | dados-de-restos-a-pagar, dados-retencao-liquidacao-anterior, relacao-de-pagamento-efetuado |
| `liquidacao.empenho.id` | dados-de-restos-a-pagar, nota-de-empenho, nota-de-empenho-com-itens, nota-de-empenho-com-no-da-despesa (+3) |
| `liquidacao.empenho.identificador` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.natureza.numero` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.numeroCadastro.numero` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.precatorio.credor.credorJuridica.pessoaJuridica.cnpj` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.precatorio.credor.id` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.precatorio.credor.nome` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.processoAdministrativo.anoContratacao` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.processoAdministrativo.anoProcesso` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.processoAdministrativo.contrato.anoContratacao` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.processoAdministrativo.contrato.anoSolicitacaoFornecimento` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.processoAdministrativo.contrato.numeroContratacao` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.processoAdministrativo.contrato.numeroSolicitacaoFornecimento` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.processoAdministrativo.modalidade` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.processoAdministrativo.numeroContratacao` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.processoAdministrativo.numeroProcesso` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.recursoVinculo.recurso.descricao` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.recursoVinculo.recurso.id` | relacao-de-pagamento-efetuado |
| `liquidacao.empenho.recursoVinculo.recurso.numero` | relacao-de-pagamento-efetuado |
| `liquidacao.entidade.cnpj` | recibo-de-retencao-de-imposto, recibo-de-retencao-de-imposto-com-recurso, recibo-de-retencao-de-imposto-rj |
| `liquidacao.entidade.id` | extrato-de-retencoes-consignacoes-entradas-e-saidas, relacao-de-pagamento-efetuado |
| `liquidacao.entidade.nome` | extrato-de-retencoes-consignacoes-entradas-e-saidas, recibo-de-retencao-de-imposto, recibo-de-retencao-de-imposto-com-recurso, recibo-de-retencao-de-imposto-rj (+1) |
| `liquidacao.entidade.uf` | recibo-de-retencao-de-imposto, recibo-de-retencao-de-imposto-com-recurso, recibo-de-retencao-de-imposto-rj |
| `liquidacao.especificacao` | relacao-de-pagamento-efetuado |
| `liquidacao.exercicio.ano` | dados-de-restos-a-pagar, extrato-de-retencoes-consignacoes-entradas-e-saidas, recibo-de-retencao-de-imposto, recibo-de-retencao-de-imposto-com-recurso (+1) |
| `liquidacao.id` | dados-de-restos-a-pagar, extrato-de-retencoes-consignacoes-entradas-e-saidas, historico-de-liquidacoes-emitidas, nota-da-ordem-de-pagamento (+24) |
| `liquidacao.numeroCadastro.numero` | dados-de-restos-a-pagar, extrato-de-retencoes-consignacoes-entradas-e-saidas, recibo-de-retencao-de-imposto-rj, relacao-da-situacao-da-despesa-e-extrato-do-credor (+1) |
| `liquidacao.restoPagar` | relacao-de-pagamento-efetuado |
| `liquidacao.valor` | nota-de-liquidacao-pmp, nota-de-liquidacao-pmr-descontinuado, nota-de-liquidacao-rj, pca-municipal-modelo-36 (+4) |
| `numeroCadastro.numero` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `paga` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `pagamento.empenho.contrato.anoContratacao` | relacao-de-pagamento-efetuado |
| `pagamento.empenho.contrato.id` | relacao-de-pagamento-efetuado |
| `pagamento.empenho.contrato.numeroContratacao` | relacao-de-pagamento-efetuado |
| `pagamento.empenho.exercicio.ano` | dados-de-pagamentos, dados-retencao |
| `pagamento.empenho.id` | dados-de-pagamentos, relacao-de-pagamento-efetuado |
| `pagamento.empenho.numeroCadastro.numero` | relacao-de-pagamento-efetuado |
| `pagamento.empenho.processoAdministrativo.contrato.anoContratacao` | relacao-de-pagamento-efetuado |
| `pagamento.empenho.processoAdministrativo.contrato.numeroContratacao` | relacao-de-pagamento-efetuado |
| `pagamento.id` | dados-de-pagamentos, dados-retencao, nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr (+7) |
| `pagamento.valorTotalRetencao` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-pagamento, nota-de-ordem-de-pagamento-rj |
| `proprietario` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `recursoVinculo.recurso.descricao` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `recursoVinculo.recurso.id` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `recursoVinculo.recurso.marcadores` | liquidacoes-em-aberto-por-data-de-vencimento |
| `recursoVinculo.recurso.numero` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `retencao.descricao` | procurando-comprovantes-de-retencao-especifica-rj |
| `retencaoVinculo.credor.credorFisica.pessoaFisica.cpf` | extrato-de-retencoes-consignacoes-entradas-e-saidas, pedro-c-checando-liquidacoes-do-sigfis |
| `retencaoVinculo.credor.credorJuridica.pessoaJuridica.cnpj` | extrato-de-retencoes-consignacoes-entradas-e-saidas, pedro-c-checando-liquidacoes-do-sigfis |
| `retencaoVinculo.credor.nome` | extrato-de-retencoes-consignacoes-entradas-e-saidas, pedro-c-checando-liquidacoes-do-sigfis |
| `retencaoVinculo.credor.tipo` | extrato-de-retencoes-consignacoes-entradas-e-saidas, pedro-c-checando-liquidacoes-do-sigfis |
| `retencaoVinculo.id` | dados-de-anulacao-de-restos-a-pagar, dados-de-anulacoes-de-pagamentos, dados-de-restos-a-pagar, extrato-de-retencoes-consignacoes-entradas-e-saidas (+2) |
| `retencaoVinculo.retencaoExercicio.exercicio.ano` | dados-de-pagamentos, dados-retencao, dados-retencao-liquidacao-anterior |
| `retencaoVinculo.retencaoExercicio.receita.marcadores` | liquidacoes-em-aberto-por-data-de-vencimento |
| `retencaoVinculo.retencaoExercicio.receita.natureza.numero` | dados-arrecadacao-diario-lancamento |
| `retencaoVinculo.retencaoExercicio.retencao.descricao` | extrato-de-retencoes-consignacoes-entradas-e-saidas, nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-anulacao-de-despesa-extra (+24) |
| `retencaoVinculo.retencaoExercicio.retencao.id` | nota-da-ordem-de-pagamento, nota-da-ordem-de-pagamento-pmr, nota-de-empenho-folha-de-pagamento, nota-de-liquidacao-pmp (+7) |
| `retencaoVinculo.retencaoExercicio.retencao.pagamentoAntecipado` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoVinculo.retencaoExercicio.retencao.tipo` | nota-de-empenho-com-no-da-despesa, pedro-c-checando-liquidacoes-do-sigfis |
| `retencaoVinculo.valor` | dados-arrecadacao-diario-lancamento, dados-de-anulacao-de-restos-a-pagar, dados-de-anulacoes-de-pagamentos, dados-de-restos-a-pagar (+43) |
| `retencaoVinculo.vinculoOrigem.credor.nome` | extrato-de-retencoes-consignacoes-entradas-e-saidas |
| `retencaoVinculo.vinculoOrigem.id` | dados-de-anulacao-de-restos-a-pagar, dados-de-anulacoes-de-pagamentos, pca-municipal-modelo-36 |
| `retencaoVinculo.vinculoOrigem.valor` | nota-de-empenho-folha-de-pagamento |
| `situacao` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `tipoRegistro` | relacao-de-empenho, relacao-de-empenhos |
| `valor` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |

## Dados.contabilidade.v1.retencoesExercicios

Usado em 7 exemplo(s): anexo-17-demonstrativo-da-divida-flutuante, balancete-da-despesa, consulta-movimentacao-de-recursos-para-exclusao, extrato-extraorcamentario, relacao-de-despesa-extra-emitida-liquidada-modelo-2, relacao-de-despesas-extras-emitidas-liquidadas-modelo-2-rj, vdc-rj4-saldo-fisico-de-consignacao-versus-saldo-contabil

| Campo | Visto em |
|---|---|
| `entidade.id` | anexo-17-demonstrativo-da-divida-flutuante, balancete-da-despesa |
| `entidade.nome` | consulta-movimentacao-de-recursos-para-exclusao |
| `exercicio.ano` | balancete-da-despesa, consulta-movimentacao-de-recursos-para-exclusao |
| `id` | anexo-17-demonstrativo-da-divida-flutuante, balancete-da-despesa, vdc-rj4-saldo-fisico-de-consignacao-versus-saldo-contabil |
| `retencao.descricao` | anexo-17-demonstrativo-da-divida-flutuante, balancete-da-despesa, vdc-rj4-saldo-fisico-de-consignacao-versus-saldo-contabil |
| `retencao.id` | anexo-17-demonstrativo-da-divida-flutuante, balancete-da-despesa, extrato-extraorcamentario, relacao-de-despesa-extra-emitida-liquidada-modelo-2 (+1) |
| `retencao.pagamentoAntecipado` | anexo-17-demonstrativo-da-divida-flutuante |
| `retencao.tipo` | anexo-17-demonstrativo-da-divida-flutuante, balancete-da-despesa |

## Dados.contabilidade.v1.retencoesFontesComprovantes

Usado em 6 exemplo(s): efd-envio-para, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida, relacao-de-pagamento-efetuado

| Campo | Visto em |
|---|---|
| `comprovante.id` | efd-envio-para, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais (+2) |
| `comprovante.numero` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `id` | efd-envio-para |
| `retencaoFonte.credor.credorFisica.id` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `retencaoFonte.credor.credorFisica.pessoaFisica.cpf` | relacao-de-comprovantes-do-efd-reinf-relatorio |
| `retencaoFonte.credor.credorJuridica.pessoaJuridica.cnpj` | relacao-de-comprovantes-do-efd-reinf-relatorio |
| `retencaoFonte.credor.credorReinf.id` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `retencaoFonte.credor.nome` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoFonte.naturezaRendimento` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoFonte.origemNaturezaRendimento` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoFonte.origemRendimentoIsento` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoFonte.valorAgregado` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoFonte.valorAgregadoBaseCalculo` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoFonte.valorBruto` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoFonte.valorCofins` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoFonte.valorCofinsBaseCalculo` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoFonte.valorCsll` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoFonte.valorCsllBaseCalculo` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoFonte.valorImpostoRenda` | efd-envio-para, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais (+2) |
| `retencaoFonte.valorImpostoRendaBaseCalculo` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoFonte.valorPisPasep` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoFonte.valorPisPasepBaseCalculo` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoFonte.valorRendimentoIsento` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |

## Dados.contabilidade.v1.retencoesPrevidenciariasPrestadorServico

Usado em 5 exemplo(s): relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida, relacao-de-pagamento-efetuado

| Campo | Visto em |
|---|---|
| `comprovante.data` | relacao-de-comprovantes-do-efd-reinf-relatorio |
| `comprovante.id` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoPrevidenciariaPrestadorServico.baseCalculoInss` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoPrevidenciariaPrestadorServico.codigoServico` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoPrevidenciariaPrestadorServico.valorInss` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoPrevidenciariaPrestadorServico.valorRetSubContratados` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoPrevidenciariaPrestadorServico.valorServico15Anos` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoPrevidenciariaPrestadorServico.valorServico20Anos` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |
| `retencaoPrevidenciariaPrestadorServico.valorServico25Anos` | relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj, relacao-de-comprovantes-fiscais, relacao-de-liquidacao-emitida (+1) |

## Dados.contabilidade.v1.saldoBancario

Usado em 5 exemplo(s): anexo-13-balanco-financeiro, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.conta.agencia.numeroAgencia` | utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `contaBancariaEntidade.conta.banco.numeroBanco` | utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `contaBancariaEntidade.conta.digito` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `contaBancariaEntidade.conta.id` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `contaBancariaEntidade.conta.numero` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `contaBancariaEntidade.descricao` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `contaBancariaEntidade.id` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `entidade.id` | anexo-13-balanco-financeiro, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `recurso.numero` | utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `saldoAnterior` | anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio, demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs |
| `saldoAnteriorAplicacao` | anexo-13-balanco-financeiro |
| `saldoAnteriorCorrente` | anexo-13-balanco-financeiro |
| `saldoAtual` | demonstrativo-dos-saldos-da-administracao-de-recursos-dfrs, utilitario-conferencia-da-escrituracao-da-dfr-disponibilidade-por-fonte-de-recursos-balancete |
| `saldoAtualAplicacao` | anexo-13-balanco-financeiro |
| `saldoAtualCorrente` | anexo-13-balanco-financeiro |

## Dados.contabilidade.v1.saldoInicialEmDinheiro

Usado em 4 exemplo(s): anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio

| Campo | Visto em |
|---|---|
| `data` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018 |
| `finalidade` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018 |
| `id` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018 |
| `tipoPositivoNegativo` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018 |
| `valor` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-2018, anexo-18-demonstracao-dos-fluxos-de-caixa, anexo-18-demonstracao-dos-fluxos-de-caixa-relatorio |

## Dados.contabilidade.v1.saldoInicialItem

Usado em 1 exemplo(s): reescrituracao-de-saldos-iniciais-via-api

| Campo | Visto em |
|---|---|
| `configuracao.descricao` | reescrituracao-de-saldos-iniciais-via-api |
| `configuracao.id` | reescrituracao-de-saldos-iniciais-via-api |
| `id` | reescrituracao-de-saldos-iniciais-via-api |
| `tipoSaldoInicial` | reescrituracao-de-saldos-iniciais-via-api |

## Dados.contabilidade.v1.saldosDisponibilidadeRecursos

Usado em 25 exemplo(s): anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, anexo-17-demonstrativo-da-divida-flutuante, balancete-bancario, balancete-dos-recursos, balancete-extraorcamentario-resumo, balancete-extraorcamentario-rj ...

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.conta.agencia.digitoAgencia` | v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj9-saldo-bancario-fisico-por-recurso-versus-saldo-bancario-contabil-por-recurso |
| `contaBancariaEntidade.conta.agencia.numeroAgencia` | v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj9-saldo-bancario-fisico-por-recurso-versus-saldo-bancario-contabil-por-recurso |
| `contaBancariaEntidade.conta.banco.numeroBanco` | v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj9-saldo-bancario-fisico-por-recurso-versus-saldo-bancario-contabil-por-recurso |
| `contaBancariaEntidade.conta.digito` | v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj9-saldo-bancario-fisico-por-recurso-versus-saldo-bancario-contabil-por-recurso |
| `contaBancariaEntidade.conta.numero` | v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj9-saldo-bancario-fisico-por-recurso-versus-saldo-bancario-contabil-por-recurso |
| `contaBancariaEntidade.descricao` | v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil, vdc-g14-saldo-extraorcamentario-de-pagamentos-antecipados-fisico-versus-contabil (+2) |
| `contaBancariaEntidade.id` | balancete-bancario, balanco-da-execucao-orcamentaria-e-financeira, boletim-da-movimentacao-geral, consulta-guilhermy (+5) |
| `dinheiro` | balanco-da-execucao-orcamentaria-e-financeira, indice-de-aplicacao-em-educacao-mde, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil (+1) |
| `enquadramento` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, anexo-17-demonstrativo-da-divida-flutuante (+11) |
| `entidade.id` | anexo-13-balanco-financeiro, anexo-17-demonstrativo-da-divida-flutuante, balancete-dos-recursos, balancete-extraorcamentario-resumo (+11) |
| `entidade.nome` | balancete-extraorcamentario-resumo, balancete-extraorcamentario-rj, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, quadro-comparativo-de-ingressos-e-dispendios (+6) |
| `id` | vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil, vdc-g13-saldo-extraorcamentario-de-obrigacoes-fisico-versus-contabil, vdc-g14-saldo-extraorcamentario-de-pagamentos-antecipados-fisico-versus-contabil |
| `receitaExtraExercicio.id` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, balanco-da-execucao-orcamentaria-e-financeira, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar |
| `receitaExtraExercicio.receitaExtra.descricao` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, balancete-extraorcamentario-resumo, balancete-extraorcamentario-rj (+3) |
| `receitaExtraExercicio.receitaExtra.id` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, balanco-da-execucao-orcamentaria-e-financeira, extrato-extraorcamentario |
| `receitaExtraExercicio.receitaExtra.tipo` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, balanco-da-execucao-orcamentaria-e-financeira, vdc-g14-saldo-extraorcamentario-de-pagamentos-antecipados-fisico-versus-contabil |
| `recurso.descricao` | anexo-13-balanco-financeiro, balancete-dos-recursos, balancete-extraorcamentario-resumo, balancete-extraorcamentario-rj (+8) |
| `recurso.id` | anexo-13-balanco-financeiro, balancete-dos-recursos, balanco-da-execucao-orcamentaria-e-financeira, boletim-da-movimentacao-geral (+7) |
| `recurso.numero` | anexo-13-balanco-financeiro, balancete-dos-recursos, balancete-extraorcamentario-resumo, balancete-extraorcamentario-rj (+14) |
| `recurso.superavitFinanceiro` | anexo-13-balanco-financeiro, balancete-dos-recursos, balanco-da-execucao-orcamentaria-e-financeira, vdc-g9-integridade-dfr-saldo-fisico-versus-saldo-contabil-financeiro-e-controle |
| `recurso.tipo` | custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar, v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj10-saldo-de-retencao-fisico-por-recurso-versus-saldo-de-retencao-contabil-por-recurso, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado (+1) |
| `retencaoExercicio.id` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, balanco-da-execucao-orcamentaria-e-financeira, custom-pcg-deliberacao-285-modelo-10-demonstrativo-da-disponibilidade-de-caixa-e-dos-restos-a-pagar |
| `retencaoExercicio.retencao.descricao` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, balancete-extraorcamentario-resumo, balancete-extraorcamentario-rj (+3) |
| `retencaoExercicio.retencao.id` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, balanco-da-execucao-orcamentaria-e-financeira, extrato-extraorcamentario |
| `retencaoExercicio.retencao.pagamentoAntecipado` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, balanco-da-execucao-orcamentaria-e-financeira, vdc-g14-saldo-extraorcamentario-de-pagamentos-antecipados-fisico-versus-contabil |
| `retencaoExercicio.retencao.tipo` | anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, balanco-da-execucao-orcamentaria-e-financeira |
| `saldoAnterior` | anexo-13-balanco-financeiro, anexo-17-demonstrativo-da-divida-flutuante, balancete-bancario, balancete-dos-recursos (+18) |
| `saldoAtual` | anexo-13-balanco-financeiro, anexo-17-demonstrativo-da-divida-flutuante, balancete-bancario, balancete-dos-recursos (+17) |
| `saldoEntrada` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, anexo-17-demonstrativo-da-divida-flutuante (+18) |
| `saldoSaida` | anexo-13-balanco-financeiro, anexo-13-balanco-financeiro-relatorio, anexo-13-balanco-financeiro-rj, anexo-17-demonstrativo-da-divida-flutuante (+18) |
| `tipoAplicacaoExercicio.tipoAplicacao.descricao` | v-2-vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj3-saldo-bancario-fisico-versus-saldo-bancario-contabil-detalhado, vdc-rj9-saldo-bancario-fisico-por-recurso-versus-saldo-bancario-contabil-por-recurso |
| `tipoConta` | balancete-bancario, consulta-guilhermy, quadro-comparativo-de-ingressos-e-dispendios, vdc-g10-saldo-bancario-fisico-versus-saldo-bancario-contabil (+2) |

## Dados.contabilidade.v1.saldosIniciaisExtras

Usado em 1 exemplo(s): anexo-13-balanco-financeiro

| Campo | Visto em |
|---|---|
| `data` | anexo-13-balanco-financeiro |
| `finalidade` | anexo-13-balanco-financeiro |
| `id` | anexo-13-balanco-financeiro |
| `receitaExtra.descricao` | anexo-13-balanco-financeiro |
| `receitaExtra.entidade.cnpj` | anexo-13-balanco-financeiro |
| `receitaExtra.entidade.codigoNatureza` | anexo-13-balanco-financeiro |
| `receitaExtra.entidade.databaseId` | anexo-13-balanco-financeiro |
| `receitaExtra.entidade.descricaoNatureza` | anexo-13-balanco-financeiro |
| `receitaExtra.entidade.fusoHorario` | anexo-13-balanco-financeiro |
| `receitaExtra.entidade.id` | anexo-13-balanco-financeiro |
| `receitaExtra.entidade.nome` | anexo-13-balanco-financeiro |
| `receitaExtra.entidade.uf` | anexo-13-balanco-financeiro |
| `receitaExtra.id` | anexo-13-balanco-financeiro |
| `receitaExtra.tipo` | anexo-13-balanco-financeiro |
| `retencao.descricao` | anexo-13-balanco-financeiro |
| `retencao.entidade.cnpj` | anexo-13-balanco-financeiro |
| `retencao.entidade.codigoNatureza` | anexo-13-balanco-financeiro |
| `retencao.entidade.databaseId` | anexo-13-balanco-financeiro |
| `retencao.entidade.descricaoNatureza` | anexo-13-balanco-financeiro |
| `retencao.entidade.fusoHorario` | anexo-13-balanco-financeiro |
| `retencao.entidade.id` | anexo-13-balanco-financeiro |
| `retencao.entidade.nome` | anexo-13-balanco-financeiro |
| `retencao.entidade.uf` | anexo-13-balanco-financeiro |
| `retencao.id` | anexo-13-balanco-financeiro |
| `retencao.pagamentoAntecipado` | anexo-13-balanco-financeiro |
| `retencao.tipo` | anexo-13-balanco-financeiro |
| `tipoClassificacao` | anexo-13-balanco-financeiro |
| `tipoPositivoNegativo` | anexo-13-balanco-financeiro |
| `valor` | anexo-13-balanco-financeiro |

## Dados.contabilidade.v1.servicos

Usado em 1 exemplo(s): relacao-de-comprovantes-do-efd-reinf

| Campo | Visto em |
|---|---|
| `comprovante.credor.credorReinf.credor.id` | relacao-de-comprovantes-do-efd-reinf |
| `comprovante.credor.credorReinf.credor.nome` | relacao-de-comprovantes-do-efd-reinf |
| `comprovante.id` | relacao-de-comprovantes-do-efd-reinf |
| `comprovante.numero` | relacao-de-comprovantes-do-efd-reinf |
| `id` | relacao-de-comprovantes-do-efd-reinf |
| `servicoVinculo.baseCalculoInss` | relacao-de-comprovantes-do-efd-reinf |
| `servicoVinculo.codigoServico` | relacao-de-comprovantes-do-efd-reinf |
| `servicoVinculo.id` | relacao-de-comprovantes-do-efd-reinf |
| `servicoVinculo.valorInss` | relacao-de-comprovantes-do-efd-reinf |
| `servicoVinculo.valorRetSubContratados` | relacao-de-comprovantes-do-efd-reinf |
| `servicoVinculo.valorServico15Anos` | relacao-de-comprovantes-do-efd-reinf |
| `servicoVinculo.valorServico20Anos` | relacao-de-comprovantes-do-efd-reinf |
| `servicoVinculo.valorServico25Anos` | relacao-de-comprovantes-do-efd-reinf |

## Dados.contabilidade.v1.siconfiRREOAnexoIII

Usado em 1 exemplo(s): indice-de-aplicacao-em-educacao-mde

| Campo | Visto em |
|---|---|
| `cod_conta` | indice-de-aplicacao-em-educacao-mde |
| `coluna` | indice-de-aplicacao-em-educacao-mde |
| `periodo` | indice-de-aplicacao-em-educacao-mde |
| `valor` | indice-de-aplicacao-em-educacao-mde |

## Dados.contabilidade.v1.subempenhos

Usado em 5 exemplo(s): nota-de-anulacao-de-subempenho, nota-de-empenho-com-no-da-despesa, nota-de-subempenho, relacao-de-anulacao-de-subempenhos, relacao-de-subempenhos

| Campo | Visto em |
|---|---|
| `anulacao.data` | nota-de-anulacao-de-subempenho, nota-de-subempenho, relacao-de-anulacao-de-subempenhos |
| `anulacao.entidade.id` | nota-de-anulacao-de-subempenho, nota-de-subempenho, relacao-de-anulacao-de-subempenhos |
| `anulacao.entidade.nome` | nota-de-anulacao-de-subempenho |
| `anulacao.exercicio.ano` | nota-de-anulacao-de-subempenho, nota-de-subempenho |
| `anulacao.id` | nota-de-subempenho, relacao-de-anulacao-de-subempenhos |
| `anulacao.motivo` | nota-de-anulacao-de-subempenho, relacao-de-anulacao-de-subempenhos |
| `anulacao.valor` | nota-de-anulacao-de-subempenho, nota-de-subempenho, relacao-de-anulacao-de-subempenhos |
| `data` | nota-de-empenho-com-no-da-despesa, nota-de-subempenho |
| `empenho.id` | nota-de-anulacao-de-subempenho, nota-de-subempenho |
| `entidade.id` | nota-de-subempenho |
| `entidade.nome` | nota-de-subempenho |
| `especificacao` | nota-de-empenho-com-no-da-despesa, nota-de-subempenho |
| `exercicio.ano` | nota-de-subempenho |
| `id` | nota-de-anulacao-de-subempenho, nota-de-empenho-com-no-da-despesa, nota-de-subempenho, relacao-de-subempenhos |
| `numero` | nota-de-empenho-com-no-da-despesa, nota-de-subempenho |
| `subempenho.empenho.id` | nota-de-anulacao-de-subempenho |
| `subempenho.especificacao` | nota-de-anulacao-de-subempenho |
| `subempenho.id` | nota-de-subempenho |
| `subempenho.numero` | nota-de-anulacao-de-subempenho |
| `subempenho.valor` | nota-de-anulacao-de-subempenho |
| `valor` | nota-de-anulacao-de-subempenho, nota-de-empenho-com-no-da-despesa, nota-de-subempenho |

## Dados.contabilidade.v1.subfuncao

Usado em 3 exemplo(s): componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-subfuncoes, exportar-saldos-para-prefeitura

| Campo | Visto em |
|---|---|
| `descricao` | componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-subfuncoes, exportar-saldos-para-prefeitura |
| `id` | componente-bth-contabil-utilitarios-auxiliar-cadastral, exportar-saldos-para-prefeitura |
| `numero` | componente-bth-contabil-utilitarios-auxiliar-cadastral, dados-cadastro-subfuncoes, exportar-saldos-para-prefeitura |

## Dados.contabilidade.v1.telefones

Usado em 37 exemplo(s): nota-de-anulacao-de-em-liquidacao, nota-de-anulacao-de-empenho, nota-de-anulacao-de-empenho-rj, nota-de-anulacao-de-empenho-sus, nota-de-anulacao-de-liquidacao, nota-de-anulacao-de-liquidacao-pmrf, nota-de-anulacao-de-subempenho, nota-de-em-liquidacao ...

| Campo | Visto em |
|---|---|
| `credor.id` | nota-de-anulacao-de-em-liquidacao, nota-de-anulacao-de-empenho, nota-de-anulacao-de-empenho-rj, nota-de-anulacao-de-empenho-sus (+32) |
| `descricao` | put-generico-de-credores-falta-ajustes |
| `numero` | nota-de-anulacao-de-em-liquidacao, nota-de-anulacao-de-empenho, nota-de-anulacao-de-empenho-rj, nota-de-anulacao-de-empenho-sus (+33) |
| `observacao` | put-generico-de-credores-falta-ajustes |
| `principal` | nota-de-anulacao-de-em-liquidacao, nota-de-anulacao-de-empenho, nota-de-anulacao-de-empenho-rj, nota-de-anulacao-de-empenho-sus (+29) |
| `tipo` | nota-de-anulacao-de-em-liquidacao, nota-de-anulacao-de-empenho, nota-de-anulacao-de-empenho-rj, nota-de-anulacao-de-empenho-sus (+32) |

## Dados.contabilidade.v1.tipoComprovante

Usado em 3 exemplo(s): excluir-comprovantes-com-valor-diferente-das-nfs-e-originadas-do-monitor-df-e, inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades

| Campo | Visto em |
|---|---|
| `descricao` | excluir-comprovantes-com-valor-diferente-das-nfs-e-originadas-do-monitor-df-e, inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |

## Dados.contabilidade.v1.tiposAplicacaoExercicios

Usado em 1 exemplo(s): balancete-bancario

| Campo | Visto em |
|---|---|
| `tipoAplicacao.id` | balancete-bancario |

## Dados.contabilidade.v1.transferencias

Usado em 1 exemplo(s): consulta-movimentacao-de-recursos-para-exclusao

| Campo | Visto em |
|---|---|
| `data` | consulta-movimentacao-de-recursos-para-exclusao |
| `entidade.nome` | consulta-movimentacao-de-recursos-para-exclusao |
| `exercicio.ano` | consulta-movimentacao-de-recursos-para-exclusao |

## Dados.contabilidade.v1.transparencia

Usado em 1 exemplo(s): envio-de-relatorios-ao-contas-publicas-transparencia-cloud

| Campo | Visto em |
|---|---|
| `context.databaseId` | envio-de-relatorios-ao-contas-publicas-transparencia-cloud |
| `context.entityId` | envio-de-relatorios-ao-contas-publicas-transparencia-cloud |
| `email` | envio-de-relatorios-ao-contas-publicas-transparencia-cloud |
| `key` | envio-de-relatorios-ao-contas-publicas-transparencia-cloud |

## Dados.contabilidade.v1.unidadesMedidas

Usado em 1 exemplo(s): dados-unidades-de-medida

| Campo | Visto em |
|---|---|
| `abreviatura` | dados-unidades-de-medida |
| `descricao` | dados-unidades-de-medida |

## Dados.contabilidade.v1.vencimentos

Usado em 17 exemplo(s): dados-de-documentos-diarias, dados-ordem-cronologica-de-empenhos, despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento, nota-de-empenho-com-no-da-despesa, nota-de-liquidacao-com-descontos, nota-de-liquidacao-com-descontos-ambiente, nota-de-ordem-para-pagamento-liquidacao ...

| Campo | Visto em |
|---|---|
| `anulacao.data` | dados-ordem-cronologica-de-empenhos |
| `anulacao.entidade.id` | dados-ordem-cronologica-de-empenhos |
| `anulacao.motivo` | dados-ordem-cronologica-de-empenhos |
| `anulacao.valor` | dados-ordem-cronologica-de-empenhos |
| `empenho.anoFinal` | despesas-em-aberto-por-data-de-vencimento |
| `empenho.exercicio.ano` | despesas-em-aberto-por-data-de-vencimento |
| `empenho.id` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento, relacao-de-empenho-a-pagar |
| `empenho.numero` | despesas-em-aberto-por-data-de-vencimento |
| `empenho.valor` | despesas-em-aberto-por-data-de-vencimento |
| `liquidacao.data` | despesas-em-aberto-por-data-de-vencimento |
| `liquidacao.id` | dados-de-documentos-diarias, despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento, nota-de-liquidacao-com-descontos (+8) |
| `liquidacao.numeroCadastro.numero` | despesas-em-aberto-por-data-de-vencimento, relatorio-de-ordem-cronologica-de-empenhos-a-pagar, relatorio-de-ordem-cronologica-de-empenhos-pago |
| `liquidacao.restoPagar` | despesas-em-aberto-por-data-de-vencimento |
| `pagamento.empenho.credor.nome` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.despesa.organograma.descricao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.despesa.organograma.organogramaPai.descricao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.especificacao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.exercicio.ano` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.numeroCadastro.numero` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.anoContratacao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.modalidade` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.numeroContratacao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.numeroContratacaoConversao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.processoAdministrativo.numeroProcesso` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.recursoVinculo.recurso.descricao` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.recursoVinculo.recurso.id` | dados-ordem-cronologica-de-empenhos |
| `pagamento.empenho.recursoVinculo.recurso.numero` | dados-ordem-cronologica-de-empenhos |
| `pagamento.exercicio.ano` | dados-ordem-cronologica-de-empenhos |
| `pagamento.id` | dados-ordem-cronologica-de-empenhos |
| `pagamento.numeroCadastro.numero` | dados-ordem-cronologica-de-empenhos |
| `valor` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento, relacao-de-empenho-a-pagar |
| `vencimento.data` | dados-de-documentos-diarias, despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento, nota-de-empenho-com-no-da-despesa (+12) |
| `vencimento.valor` | relacao-de-empenho-a-pagar |
| `vinculoOrigem.empenho.id` | relacao-de-empenho-a-pagar |
| `vinculoOrigem.empenho.numero` | despesas-em-aberto-por-data-de-vencimento |
| `vinculoOrigem.empenho.numeroCadastro.numero` | relacao-de-empenho-a-pagar |

## Dados.contabilidade.v1.vencimentosDetalhamentosDocumentosPagaveis

Usado em 2 exemplo(s): despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento

| Campo | Visto em |
|---|---|
| `data` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `detalhamento.data` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `detalhamento.documento.credor.id` | liquidacoes-em-aberto-por-data-de-vencimento |
| `detalhamento.documento.credor.nome` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `detalhamento.documento.data` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `detalhamento.documento.especificacao` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `detalhamento.documento.exercicio.ano` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `detalhamento.documento.id` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `detalhamento.documento.idOrigem` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `detalhamento.documento.numero` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `detalhamento.documento.numeroSubdocumento` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `detalhamento.documento.tipoDocumento` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `detalhamento.idOrigemDetalhamento` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `detalhamento.tipoDespesaExtra` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `detalhamento.valor` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |
| `entidade.id` | despesas-em-aberto-por-data-de-vencimento, liquidacoes-em-aberto-por-data-de-vencimento |

## Dados.contabilidade.v1.vinculoContaContabil

Usado em 4 exemplo(s): componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias, vdc-rj4-saldo-fisico-de-consignacao-versus-saldo-contabil

| Campo | Visto em |
|---|---|
| `mascara` | componente-sigein-util-contabil, componente-util-sigfis-funcoes-2026, vdc-rj12-contas-contabeis-vinculadas-a-contas-bancarias, vdc-rj4-saldo-fisico-de-consignacao-versus-saldo-contabil |

## Dados.contabilidade.v1.vinculoOrganogramaRelacionamentoDespesaEventoFolha

Usado em 3 exemplo(s): identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio

| Campo | Visto em |
|---|---|
| `configuracao.entidade.id` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha |
| `configuracao.entidade.nome` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha |
| `exercicio.ano` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `id` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `organizador.descricao` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `organizador.id` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `organograma.descricao` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `organograma.id` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `organograma.numero` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.credor.nome` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.despesa.acao.descricao` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.despesa.id` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.despesa.loa.exercicio.ano` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.despesa.numero` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.natureza.configuracao.id` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha |
| `relacionamento.natureza.descricao` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.natureza.id` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.natureza.numero` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.recurso.descricao` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.recurso.numero` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `vinculo.descricao` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `vinculo.id` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |

## Dados.contabilidade.v1.vinculoOrganogramaRelacionamentoEncargoFolha

Usado em 3 exemplo(s): identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio

| Campo | Visto em |
|---|---|
| `configuracao.entidade.id` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha |
| `configuracao.entidade.nome` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha |
| `exercicio.ano` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha |
| `organograma.descricao` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `organograma.numero` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.credor.nome` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.despesa.acao.descricao` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.despesa.loa.exercicio.ano` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.despesa.natureza.configuracao.id` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha |
| `relacionamento.despesa.natureza.numero` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha |
| `relacionamento.despesa.numero` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.encargo.descricao` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.natureza.descricao` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.natureza.id` | relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.natureza.numero` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.recurso.descricao` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `relacionamento.recurso.numero` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |
| `vinculo.descricao` | identifica-inconsistencias-no-relacionamento-das-configuracoes-da-folha, relacao-de-configuracoes-da-integracao-folha-x-contabil, relacao-de-configuracoes-da-integracao-folha-x-contabil-relatorio |

## Dados.contratos.v1.anulacao

Usado em 2 exemplo(s): em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x

| Campo | Visto em |
|---|---|
| `vlAnulado` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x |

## Dados.contratos.v1.contratacoes

Usado em 17 exemplo(s): anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou, em-producao-tcerj-deliberacao-248-08-inciso-x-global, gerararqempenho, nota-de-empenho, nota-de-empenho-com-itens, nota-de-empenho-com-no-da-despesa, nota-de-empenho-itaguai ...

| Campo | Visto em |
|---|---|
| `aditivo.contratacao.dataEncerramento` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `aditivo.contratacao.fornecedor.pessoa.cpfCnpj` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `aditivo.contratacao.fornecedor.pessoa.nome` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `aditivo.contratacao.id` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `aditivo.contratacao.novoFornecedor.pessoa.cpfCnpj` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `aditivo.contratacao.novoFornecedor.pessoa.nome` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `aditivo.contratacao.situacao` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `aditivo.dataAditivo` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `aditivo.fornecedor.pessoa.cpfCnpj` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `aditivo.fornecedor.pessoa.nome` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `aditivo.id` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `aditivo.sequencial` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `aditivo.tipoAditivo.classificacao` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `aditivoItem.id` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `ano` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou, nota-de-empenho-com-itens, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `anoProcesso` | nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `apostilamento.contratacao.ano` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `apostilamento.contratacao.fornecedor.pessoa.cpfCnpj` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `apostilamento.contratacao.id` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `apostilamento.contratacao.novoFornecedor.pessoa.cpfCnpj` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `apostilamento.contratacao.numeroTermo` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `apostilamento.dataApostilamento` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `apostilamento.sequencial` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `apostilamento.tipoAlteracaoApostilamento` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `ataRegistroPreco.dataAta` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou, nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `ataRegistroPreco.numeroAta` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou, nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `camposAdicionais.padrao.codigoTipoAtoJuridico` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, relacao-de-empenhos-instrumento-ato-juridico (+1) |
| `camposAdicionais.padrao.numeroAtoJuridicoTCE` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, relacao-de-empenhos-instrumento-ato-juridico (+1) |
| `contratacao.ano` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.camposAdicionais.padrao.codigoTipoAtoJuridico` | em-producao-tcerj-deliberacao-248-08-inciso-x-global |
| `contratacao.camposAdicionais.padrao.numeroAtoJuridicoTCE` | em-producao-tcerj-deliberacao-248-08-inciso-x-global |
| `contratacao.dataAssinatura` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.dataEncerramento` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.dataSuspensao` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.fornecedor.id` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.fornecedor.pessoa.cpfCnpj` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.fornecedor.pessoa.nome` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.fornecedor.pessoa.tipo` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx |
| `contratacao.id` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.novoFornecedor.pessoa.cpfCnpj` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.novoFornecedor.pessoa.nome` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.numeroTermo` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.processoAdministrativo.formaEspecial` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.sequencial` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.situacao` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.tipoInstrumento.classificacao` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.tipoInstrumento.exigeTermo` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.valorOriginal` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacaoItem.contratacao.id` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacaoItem.id` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacaoItem.qtdAditivo` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacaoItem.qtdSolFornec` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacaoItem.quantidade` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacaoItem.valorTotal` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `dataAditivo` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, em-producao-tcerj-deliberacao-248-08-inciso-x-global, nota-de-empenho, nota-de-empenho-com-no-da-despesa (+5) |
| `dataApostilamento` | nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `dataAssinatura` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou, nota-de-empenho, nota-de-empenho-com-no-da-despesa (+5) |
| `dataFimVigencia` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x |
| `dataInicioVigencia` | nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `dataNovaVigenciaFinal` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x |
| `dataProcesso` | gerararqempenho |
| `entidade.id` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, nota-de-empenho-com-itens |
| `entidade.nome` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx |
| `formaContratacao.fundamentacaoLegal.artigo` | gerararqempenho |
| `formaContratacao.fundamentacaoLegal.inciso` | gerararqempenho |
| `formaContratacao.fundamentacaoLegal.lei` | gerararqempenho |
| `fornecedor.id` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx |
| `fornecedor.pessoa.cpfCnpj` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `fornecedor.pessoa.nome` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |
| `fornecedor.pessoa.tipo` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx |
| `fundamentoLegal.ano` | nota-de-empenho, nota-de-empenho-com-itens, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `fundamentoLegal.artigo` | nota-de-empenho, nota-de-empenho-com-itens, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `fundamentoLegal.inciso` | nota-de-empenho, nota-de-empenho-com-itens, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `fundamentoLegal.lei` | nota-de-empenho, nota-de-empenho-com-itens, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `id` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, em-producao-tcerj-deliberacao-248-08-inciso-x-global, gerararqempenho, nota-de-empenho (+5) |
| `numero` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `numeroProcesso` | nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `numeroTermo` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou, nota-de-empenho-com-itens |
| `parametroExercicio.exercicio` | gerararqempenho |
| `processoAdministrativo.dataProcesso` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou, nota-de-empenho, nota-de-empenho-modelo-2, nota-de-empenho-modelo-com-assinaturas-maiores |
| `processoAdministrativo.numeroProcesso` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |
| `processoAdministrativo.registroPreco` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |
| `quantidade` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `sequencial` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, nota-de-empenho, nota-de-empenho-com-no-da-despesa, nota-de-empenho-modelo-2 (+3) |
| `tipoAditivo.classificacao` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, tcerj-deliberacao-248-08-inciso-x |
| `tipoAditivo.descricao` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx |
| `tipoInstrumento.classificacao` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |
| `tipoObjeto.tipoObjeto` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `valorAditivo` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, em-producao-tcerj-deliberacao-248-08-inciso-x-global, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, tcerj-deliberacao-248-08-inciso-x |
| `valorAtual` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `valorDiferencaItem` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `valorItem` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `valorOriginal` | anexo-07-contratos-e-seus-aditivos-artigo-2o-inciso-xx, em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x |
| `valorSolFornec` | anexo-tc-09-rol-de-licitacoes-de-justificativas-de-dispensa-ou-de-inexigibilidade-de-licitacao-e-ou |
| `valorTotal` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `valorUnitarioPercentual` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `vlAditivo` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `vlSolFornec` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |

## Dados.contratos.v1.empenhos

Usado em 1 exemplo(s): relacao-de-empenhos

| Campo | Visto em |
|---|---|
| `anoEmpenho` | relacao-de-empenhos |
| `id` | relacao-de-empenhos |
| `integracaoContabilDados.contratacao.id` | relacao-de-empenhos |
| `numeroEmpenho` | relacao-de-empenhos |

## Dados.contratos.v1.integracoesContabeisDados

Usado em 1 exemplo(s): nota-de-empenho-com-itens

| Campo | Visto em |
|---|---|
| `interacaoContabilidade.contratacao.ano` | nota-de-empenho-com-itens |
| `interacaoContabilidade.solicitacaoFornecimento.contratacao.ano` | nota-de-empenho-com-itens |
| `interacaoContabilidade.solicitacaoFornecimento.contratacao.anoProcesso` | nota-de-empenho-com-itens |
| `interacaoContabilidade.solicitacaoFornecimento.contratacao.numeroProcesso` | nota-de-empenho-com-itens |
| `interacaoContabilidade.solicitacaoFornecimento.dataSolicitacao` | nota-de-empenho-com-itens |
| `interacaoContabilidade.solicitacaoFornecimento.numero` | nota-de-empenho-com-itens |
| `interacaoContabilidade.solicitacaoFornecimento.parametroExercicio.exercicio` | nota-de-empenho-com-itens |
| `interacaoContratoContabil.empenhoContabilidade.anoEmpenho` | nota-de-empenho-com-itens |
| `interacaoContratoContabil.empenhoContabilidade.numeroEmpenho` | nota-de-empenho-com-itens |
| `interacaoContratoContabil.entidade.id` | nota-de-empenho-com-itens |
| `interacaoContratoContabil.interacaoContabilidade.solicitacaoFornecimento.contratacao.ano` | nota-de-empenho-com-itens |
| `interacaoContratoContabil.interacaoContabilidade.solicitacaoFornecimento.contratacao.anoProcesso` | nota-de-empenho-com-itens |
| `interacaoContratoContabil.interacaoContabilidade.solicitacaoFornecimento.contratacao.numeroProcesso` | nota-de-empenho-com-itens |
| `interacaoContratoContabil.interacaoContabilidade.solicitacaoFornecimento.dataSolicitacao` | nota-de-empenho-com-itens |
| `interacaoContratoContabil.interacaoContabilidade.solicitacaoFornecimento.numero` | nota-de-empenho-com-itens |

## Dados.contratos.v1.interacoesContabilidade

Usado em 4 exemplo(s): em-producao-tcerj-deliberacao-248-08-inciso-x-global, nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho, tcerj-deliberacao-248-08-inciso-x

| Campo | Visto em |
|---|---|
| `despesa.recursoContabil.numero` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x |
| `empenhoContabilidade.id` | nota-de-empenho-com-no-da-despesa |
| `empenhoContabilidade.numeroEmpenho` | nota-de-empenho-com-no-da-despesa |
| `entidade.id` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `id` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x |
| `interacaoContabilidade.contratacao.ano` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.anoProcesso` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.ataRegistroPreco.dataAta` | nota-de-empenho-com-no-da-despesa |
| `interacaoContabilidade.contratacao.ataRegistroPreco.id` | nota-de-empenho-com-no-da-despesa |
| `interacaoContabilidade.contratacao.ataRegistroPreco.numeroAta` | nota-de-empenho-com-no-da-despesa |
| `interacaoContabilidade.contratacao.dataAssinatura` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.fundamentoLegal.ano` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.fundamentoLegal.artigo` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.fundamentoLegal.id` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.fundamentoLegal.inciso` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.fundamentoLegal.lei` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.numeroProcesso` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.numeroTermo` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.origem` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.processoAdministrativo.dataProcesso` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.processoAdministrativo.descricaoModalidade` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.processoAdministrativo.id` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.processoAdministrativo.numeroSequencial` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.contratacao.sequencial` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.solicitacaoFornecimento.aditivo.dataAditivo` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.solicitacaoFornecimento.aditivo.sequencial` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |
| `interacaoContabilidade.solicitacaoFornecimento.numero` | nota-de-empenho-com-no-da-despesa, ordem-de-pagamento-de-empenho |

## Dados.contratos.v1.solicitacoesFornecimento

Usado em 8 exemplo(s): em-producao-tcerj-deliberacao-248-08-inciso-x-global, nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, tcerj-deliberacao-248-08-inciso-x, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil, versao-em-lote-nota-de-empenho-rj

| Campo | Visto em |
|---|---|
| `aditivo.dataAditivo` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x |
| `aditivo.id` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x |
| `aditivo.tipoAditivo.classificacao` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x |
| `aditivo.valorAditivo` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x |
| `ano` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x |
| `contratacao.dataAssinatura` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x |
| `contratacao.fornecedor.pessoa.cpfCnpj` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.id` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, tcerj-deliberacao-248-08-inciso-x |
| `contratacao.novoFornecedor.pessoa.cpfCnpj` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `contratacao.valorOriginal` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x |
| `contratacaoItem.marca.descricao` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `contratacaoItem.numero` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `dataDefinitiva` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `dataProvisoria` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `dataSolicitacao` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, tcerj-deliberacao-248-08-inciso-x |
| `especificacao.codigoEspecificacao` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `especificacao.descricaoCompleta` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `id` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, tcerj-deliberacao-248-08-inciso-x, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `material.codigoMaterial` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `material.descricaoCompleta` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `material.unidadeMedida.simbolo` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `numero` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil, tcerj-deliberacao-248-08-inciso-x |
| `quantidade` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil (+1) |
| `referenciaAditivo` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, tcerj-deliberacao-248-08-inciso-x |
| `situacao` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `solicitacaoFornecimento.contratacao.ataRegistroPreco.dataVencimento` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `solicitacaoFornecimento.contratacao.ataRegistroPreco.numeroAta` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `solicitacaoFornecimento.contratacao.id` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `solicitacaoFornecimento.contratacao.processoAdministrativo.localEntrega.descricao` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `solicitacaoFornecimento.contratacao.processoAdministrativo.prazoEntrega.descricao` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `solicitacaoFornecimento.dataSolicitacao` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil (+1) |
| `solicitacaoFornecimento.fornecedor.pessoa.cpfCnpj` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `solicitacaoFornecimento.id` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `solicitacaoFornecimento.localEntrega.descricao` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `solicitacaoFornecimento.numero` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `solicitacaoFornecimento.prazoEntrega.descricao` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `solicitacaoFornecimentoItem.contratacaoItem.id` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.id` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `valorTotal` | em-producao-tcerj-deliberacao-248-08-inciso-x-global, nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio (+4) |
| `valorUnitario` | nota-de-empenho-com-itens-sus, nota-de-empenho-itaguai, nota-de-empenho-rj-relatorio, versao-em-lote-nota-de-empenho-rj |
| `vlTotalSolFornec` | relatorio-de-validacoes-saldo-contratual-fisico-versus-saldo-contratual-contabil |

## Dados.contratos.v1.suspensaoContratual

Usado em 1 exemplo(s): vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil

| Campo | Visto em |
|---|---|
| `contratacao.id` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `dataFinalSuspensao` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `dataSuspensao` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |
| `id` | vdc-g6-saldo-contratual-fisico-versus-saldo-contratual-contabil |

## Dados.convenio.v1.comprovantesConveniosRepassadoPrestacaoContas

Usado em 1 exemplo(s): extrato-das-prestacoes-de-contas

| Campo | Visto em |
|---|---|
| `comprovante.numero` | extrato-das-prestacoes-de-contas |
| `comprovante.serie` | extrato-das-prestacoes-de-contas |
| `comprovante.tipo.descricao` | extrato-das-prestacoes-de-contas |
| `comprovante.tipo.tipoPadrao` | extrato-das-prestacoes-de-contas |
| `comprovante.valorLiquido` | extrato-das-prestacoes-de-contas |
| `entidade.id` | extrato-das-prestacoes-de-contas |
| `prestacaoContas.dataPrestacao` | extrato-das-prestacoes-de-contas |
| `prestacaoContas.id` | extrato-das-prestacoes-de-contas |
| `prestacaoContas.pagamentoConvenioRepassado.data` | extrato-das-prestacoes-de-contas |
| `prestacaoContas.pagamentoConvenioRepassado.id` | extrato-das-prestacoes-de-contas |
| `prestacaoContas.pagamentoConvenioRepassado.idPagamentoContabil` | extrato-das-prestacoes-de-contas |
| `prestacaoContas.pagamentoConvenioRepassado.numero` | extrato-das-prestacoes-de-contas |
| `prestacaoContas.pagamentoConvenioRepassado.situacaoPrestacaoConta` | extrato-das-prestacoes-de-contas |
| `prestacaoContas.pagamentoConvenioRepassado.valor` | extrato-das-prestacoes-de-contas |
| `prestacaoContas.pagamentoConvenioRepassado.valorPrestacoes` | extrato-das-prestacoes-de-contas |
| `prestacaoContas.valorPrestacao` | extrato-das-prestacoes-de-contas |
| `valor` | extrato-das-prestacoes-de-contas |

## Dados.convenio.v1.convenioSituacao

Usado em 1 exemplo(s): dados-de-convenio

| Campo | Visto em |
|---|---|
| `id` | dados-de-convenio |
| `situacaoConvenio.data` | dados-de-convenio |
| `situacaoConvenio.tipoSituacao.descricao` | dados-de-convenio |

## Dados.convenio.v1.conveniosAditivos

Usado em 5 exemplo(s): anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-02-recursos-recebidos-transferencias-voluntarias, anexo-03-instrumentos-celebrados-recursos-repassados, anexo-03-recursos-repassados-transferencias-voluntarias, dados-de-convenio

| Campo | Visto em |
|---|---|
| `aditivo` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-02-recursos-recebidos-transferencias-voluntarias, anexo-03-instrumentos-celebrados-recursos-repassados, anexo-03-recursos-repassados-transferencias-voluntarias (+1) |
| `convenio.atoAutorizativo.dataPublicacao` | dados-de-convenio |
| `convenio.dataTermino` | dados-de-convenio |
| `convenio.entidade.id` | dados-de-convenio |
| `convenio.id` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-02-recursos-recebidos-transferencias-voluntarias, anexo-03-instrumentos-celebrados-recursos-repassados, anexo-03-recursos-repassados-transferencias-voluntarias (+1) |
| `convenio.numeroConvenio` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-02-recursos-recebidos-transferencias-voluntarias, anexo-03-instrumentos-celebrados-recursos-repassados, anexo-03-recursos-repassados-transferencias-voluntarias (+1) |
| `convenio.objeto` | dados-de-convenio |
| `dataAssinatura` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-03-instrumentos-celebrados-recursos-repassados, dados-de-convenio |
| `dataTermino` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-03-instrumentos-celebrados-recursos-repassados, dados-de-convenio |
| `entidade.id` | anexo-02-recursos-recebidos-transferencias-voluntarias, anexo-03-recursos-repassados-transferencias-voluntarias, dados-de-convenio |
| `id` | anexo-02-recursos-recebidos-transferencias-voluntarias, anexo-03-recursos-repassados-transferencias-voluntarias |
| `justificativa` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-03-instrumentos-celebrados-recursos-repassados, dados-de-convenio |
| `tipoAditivo.descricao` | dados-de-convenio |
| `tipoAditivo.tipo` | dados-de-convenio |
| `valorContrapartida` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-03-instrumentos-celebrados-recursos-repassados, dados-de-convenio |
| `valorGlobal` | dados-de-convenio |
| `valorRepasse` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-03-instrumentos-celebrados-recursos-repassados, dados-de-convenio |

## Dados.convenio.v1.conveniosRecebidos

Usado em 4 exemplo(s): anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-02-recursos-recebidos-transferencias-voluntarias, dados-de-convenio, dados-prestacao-de-contas-convenio

| Campo | Visto em |
|---|---|
| `concedente.id` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-02-recursos-recebidos-transferencias-voluntarias |
| `concedente.nome` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-02-recursos-recebidos-transferencias-voluntarias, dados-de-convenio |
| `convenente.cnpj` | dados-de-convenio |
| `convenente.cpf` | dados-de-convenio |
| `convenente.nome` | dados-de-convenio |
| `convenente.tipoPessoa` | dados-de-convenio |
| `convenio.atoAutorizativo.dataPublicacao` | dados-de-convenio |
| `convenio.dataAssinatura` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, dados-de-convenio |
| `convenio.dataInicio` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, dados-de-convenio |
| `convenio.dataTermino` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, dados-de-convenio |
| `convenio.entidade.id` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, dados-de-convenio |
| `convenio.id` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-02-recursos-recebidos-transferencias-voluntarias, dados-de-convenio |
| `convenio.numeroConvenio` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, dados-de-convenio |
| `convenio.objeto` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, dados-de-convenio |
| `convenio.valorContrapartida` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, dados-de-convenio |
| `convenio.valorGlobal` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, dados-de-convenio |
| `convenio.valorRepasse` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, dados-de-convenio |
| `convenioRecebido.convenio.numeroConvenio` | dados-prestacao-de-contas-convenio |
| `dataPrestacao` | dados-prestacao-de-contas-convenio |
| `id` | anexo-02-instrumentos-celebrados-transferencias-voluntarias, anexo-02-recursos-recebidos-transferencias-voluntarias, dados-prestacao-de-contas-convenio |
| `tipoRepasse.descricao` | dados-de-convenio |
| `valorPrestacao` | dados-prestacao-de-contas-convenio |

## Dados.convenio.v1.conveniosRepassadoPrestacaoContas

Usado em 3 exemplo(s): balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, extrato-das-prestacoes-de-contas

| Campo | Visto em |
|---|---|
| `dataPrestacao` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, extrato-das-prestacoes-de-contas |
| `entidade.id` | extrato-das-prestacoes-de-contas |
| `id` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj |
| `pagamentoConvenioRepassado.convenioRepassado.convenio.id` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj |
| `pagamentoConvenioRepassado.convenioRepassado.convenio.numeroConvenio` | extrato-das-prestacoes-de-contas |
| `pagamentoConvenioRepassado.convenioRepassado.id` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj |
| `pagamentoConvenioRepassado.idPagamentoContabil` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, extrato-das-prestacoes-de-contas |
| `pagamentoConvenioRepassado.numero` | extrato-das-prestacoes-de-contas |
| `pagamentoConvenioRepassado.valor` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj |
| `pagamentoConvenioRepassado.valorPrestacoes` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj |
| `valorPrestacao` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, extrato-das-prestacoes-de-contas |

## Dados.convenio.v1.conveniosRepassados

Usado em 5 exemplo(s): anexo-03-instrumentos-celebrados-recursos-repassados, anexo-03-recursos-repassados-transferencias-voluntarias, balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj, dados-de-convenio

| Campo | Visto em |
|---|---|
| `convenente.cnpj` | dados-de-convenio |
| `convenente.cpf` | dados-de-convenio |
| `convenente.id` | anexo-03-instrumentos-celebrados-recursos-repassados, anexo-03-recursos-repassados-transferencias-voluntarias, dados-de-convenio |
| `convenente.nome` | anexo-03-instrumentos-celebrados-recursos-repassados, anexo-03-recursos-repassados-transferencias-voluntarias, dados-de-convenio |
| `convenente.tipoPessoa` | dados-de-convenio |
| `convenio.atoAutorizativo.dataPublicacao` | dados-de-convenio |
| `convenio.dataAssinatura` | anexo-03-instrumentos-celebrados-recursos-repassados, dados-de-convenio |
| `convenio.dataInicio` | anexo-03-instrumentos-celebrados-recursos-repassados, dados-de-convenio |
| `convenio.dataTermino` | anexo-03-instrumentos-celebrados-recursos-repassados, dados-de-convenio |
| `convenio.entidade.id` | anexo-03-instrumentos-celebrados-recursos-repassados, dados-de-convenio |
| `convenio.id` | anexo-03-instrumentos-celebrados-recursos-repassados, anexo-03-recursos-repassados-transferencias-voluntarias, balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj (+1) |
| `convenio.numeroConvenio` | anexo-03-instrumentos-celebrados-recursos-repassados, dados-de-convenio |
| `convenio.objeto` | anexo-03-instrumentos-celebrados-recursos-repassados, dados-de-convenio |
| `convenio.valorContrapartida` | anexo-03-instrumentos-celebrados-recursos-repassados, dados-de-convenio |
| `convenio.valorGlobal` | anexo-03-instrumentos-celebrados-recursos-repassados, dados-de-convenio |
| `convenio.valorRepasse` | anexo-03-instrumentos-celebrados-recursos-repassados, dados-de-convenio |
| `id` | anexo-03-instrumentos-celebrados-recursos-repassados, anexo-03-recursos-repassados-transferencias-voluntarias |
| `tipoRepasse.classificacao` | balancete-dos-recursos-antecipados, balancete-dos-recursos-antecipados-rj |
| `tipoRepasse.descricao` | dados-de-convenio |

## Dados.folha.v1.manutencaoEstabelecimento

Usado em 3 exemplo(s): pca-municipal-modelo-36, pca-municipal-modelo-37, pca-municipal-modelo-38

| Campo | Visto em |
|---|---|
| `encargosFundoPrevidencias.fundoContribuicaoEntidade` | pca-municipal-modelo-36, pca-municipal-modelo-37 |
| `encargosFundoPrevidencias.indiceAporteContribuicaoEntidade` | pca-municipal-modelo-37 |
| `encargosFundoPrevidencias.taxaAdministrativaContribuicaoEntidade` | pca-municipal-modelo-36, pca-municipal-modelo-37 |
| `encargosFundoPrevidencias.tipoPrevidencia` | pca-municipal-modelo-36, pca-municipal-modelo-37 |
| `encargosGeral.fap` | pca-municipal-modelo-38 |
| `encargosGeral.percentualGilRat` | pca-municipal-modelo-38 |
| `encargosGeral.percentualInssEmpregador` | pca-municipal-modelo-38 |
| `encargosGeral.percentualInssEmpregadorAutonomo` | pca-municipal-modelo-38 |
| `inicioVigencia` | pca-municipal-modelo-36, pca-municipal-modelo-37, pca-municipal-modelo-38 |
| `tetoSalarial` | pca-municipal-modelo-36, pca-municipal-modelo-37 |

## Dados.fontesLucasDev.v1.relatorioTransparencia

Usado em 1 exemplo(s): envio-de-relatorios-ao-contas-publicas-transparencia-fly

| Campo | Visto em |
|---|---|
| `entidade.cnpj` | envio-de-relatorios-ao-contas-publicas-transparencia-fly |
| `entidade.codigoNatureza` | envio-de-relatorios-ao-contas-publicas-transparencia-fly |
| `entidade.id` | envio-de-relatorios-ao-contas-publicas-transparencia-fly |
| `metadado` | envio-de-relatorios-ao-contas-publicas-transparencia-fly |
| `nomeRelatorio` | envio-de-relatorios-ao-contas-publicas-transparencia-fly |
| `urlDocumento` | envio-de-relatorios-ao-contas-publicas-transparencia-fly |

## Dados.frotas.v1.controlesViagem

Usado em 2 exemplo(s): em-criacao-integracao-contabil, envio-de-diaria-frotas-x-contabil

| Campo | Visto em |
|---|---|
| `camposAdicionais.padrao.integrado_contabil` | em-criacao-integracao-contabil |
| `controleViagem.dataChegada` | envio-de-diaria-frotas-x-contabil |
| `controleViagem.dataRegistro` | envio-de-diaria-frotas-x-contabil |
| `controleViagem.dataSaida` | envio-de-diaria-frotas-x-contabil |
| `controleViagem.funcionario.pessoa.nome` | envio-de-diaria-frotas-x-contabil |
| `controleViagem.organograma.id` | envio-de-diaria-frotas-x-contabil |
| `dataChegada` | em-criacao-integracao-contabil |
| `dataRegistro` | em-criacao-integracao-contabil |
| `dataSaida` | em-criacao-integracao-contabil |
| `diferencaDistancia` | em-criacao-integracao-contabil |
| `distanciaRealizada` | em-criacao-integracao-contabil |
| `id` | em-criacao-integracao-contabil |
| `motorista.id` | em-criacao-integracao-contabil |
| `numeroControle` | em-criacao-integracao-contabil |
| `organograma.id` | em-criacao-integracao-contabil |
| `rotasTrafego.enderecoChegada` | em-criacao-integracao-contabil, envio-de-diaria-frotas-x-contabil |
| `rotasTrafego.enderecoSaida` | em-criacao-integracao-contabil, envio-de-diaria-frotas-x-contabil |

## Dados.frotas.v1.pessoas

Usado em 1 exemplo(s): em-criacao-integracao-contabil

| Campo | Visto em |
|---|---|
| `pessoa.cpfCnpj` | em-criacao-integracao-contabil |
| `pessoa.nome` | em-criacao-integracao-contabil |
| `pessoa.tipo` | em-criacao-integracao-contabil |

## Dados.monitorDfe.v1.nfe

Usado em 1 exemplo(s): inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades

| Campo | Visto em |
|---|---|
| `dataHoraEmissao` | inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `destinatario.cpfCnpj` | inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `emitente.cpfCnpj` | inserir-nf-e-originadas-do-monitor-df-e-selecao-de-entidades |

## Dados.monitorDfe.v1.nfs

Usado em 2 exemplo(s): excluir-comprovantes-com-valor-diferente-das-nfs-e-originadas-do-monitor-df-e, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades

| Campo | Visto em |
|---|---|
| `dataHoraEmissao` | excluir-comprovantes-com-valor-diferente-das-nfs-e-originadas-do-monitor-df-e, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `impostos_federais.vl_ir` | inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `prestador.cpf_cnpj` | excluir-comprovantes-com-valor-diferente-das-nfs-e-originadas-do-monitor-df-e, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `servicos` | excluir-comprovantes-com-valor-diferente-das-nfs-e-originadas-do-monitor-df-e, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |
| `tomador.cpf_cnpj` | excluir-comprovantes-com-valor-diferente-das-nfs-e-originadas-do-monitor-df-e, inserir-nfs-e-originadas-do-monitor-df-e-selecao-de-entidades |

## Dados.obras.v1.obras

Usado em 3 exemplo(s): relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj

| Campo | Visto em |
|---|---|
| `matriculaCei.numeroMatricula` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |
| `obra.id` | relacao-de-comprovantes-do-efd-reinf, relacao-de-comprovantes-do-efd-reinf-relatorio, relacao-de-comprovantes-do-efd-reinf-rj |

## Dados.patrimonio.v1.bens

Usado em 1 exemplo(s): vdc-g5-saldo-imobilizado-intangivel-fisico-x-saldo-imobilizado-intangivel-contabil

| Campo | Visto em |
|---|---|
| `id` | vdc-g5-saldo-imobilizado-intangivel-fisico-x-saldo-imobilizado-intangivel-contabil |

## Dados.patrimonio.v1.bensSaldos

Usado em 1 exemplo(s): vdc-g5-saldo-imobilizado-intangivel-fisico-x-saldo-imobilizado-intangivel-contabil

| Campo | Visto em |
|---|---|
| `descricao` | vdc-g5-saldo-imobilizado-intangivel-fisico-x-saldo-imobilizado-intangivel-contabil |
| `dhTombamento` | vdc-g5-saldo-imobilizado-intangivel-fisico-x-saldo-imobilizado-intangivel-contabil |
| `grupoBem.descricao` | vdc-g5-saldo-imobilizado-intangivel-fisico-x-saldo-imobilizado-intangivel-contabil |
| `grupoBem.id` | vdc-g5-saldo-imobilizado-intangivel-fisico-x-saldo-imobilizado-intangivel-contabil |
| `id` | vdc-g5-saldo-imobilizado-intangivel-fisico-x-saldo-imobilizado-intangivel-contabil |
| `organograma.entidadeGestora` | vdc-g5-saldo-imobilizado-intangivel-fisico-x-saldo-imobilizado-intangivel-contabil |
| `tipoBem.classificacao` | vdc-g5-saldo-imobilizado-intangivel-fisico-x-saldo-imobilizado-intangivel-contabil |
| `vlSaldo` | vdc-g5-saldo-imobilizado-intangivel-fisico-x-saldo-imobilizado-intangivel-contabil |

## Dados.patrimonio.v1.entidades

Usado em 1 exemplo(s): vdc-g5-saldo-imobilizado-intangivel-fisico-x-saldo-imobilizado-intangivel-contabil

| Campo | Visto em |
|---|---|
| `id` | vdc-g5-saldo-imobilizado-intangivel-fisico-x-saldo-imobilizado-intangivel-contabil |
| `nome` | vdc-g5-saldo-imobilizado-intangivel-fisico-x-saldo-imobilizado-intangivel-contabil |

## Dados.tesouraria.v1.movimentacoes

Usado em 3 exemplo(s): boletim-da-movimentacao-bancaria, boletim-da-movimentacao-geral, execucao-da-receita-de-emendas-parlamentares

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.conta.banco.nome` | boletim-da-movimentacao-bancaria, execucao-da-receita-de-emendas-parlamentares |
| `contaBancariaEntidade.conta.banco.numeroBanco` | boletim-da-movimentacao-bancaria, execucao-da-receita-de-emendas-parlamentares |
| `contaBancariaEntidade.conta.digito` | boletim-da-movimentacao-bancaria, execucao-da-receita-de-emendas-parlamentares |
| `contaBancariaEntidade.conta.id` | boletim-da-movimentacao-bancaria, execucao-da-receita-de-emendas-parlamentares |
| `contaBancariaEntidade.conta.numero` | boletim-da-movimentacao-bancaria, execucao-da-receita-de-emendas-parlamentares |
| `contaBancariaEntidade.descricao` | boletim-da-movimentacao-bancaria, execucao-da-receita-de-emendas-parlamentares |
| `contaBancariaEntidade.id` | boletim-da-movimentacao-bancaria, execucao-da-receita-de-emendas-parlamentares |
| `data` | boletim-da-movimentacao-geral |
| `fator` | boletim-da-movimentacao-geral |
| `id` | boletim-da-movimentacao-geral |
| `retencaoExercicio.retencao.tipo` | boletim-da-movimentacao-geral |
| `tipoAplicacaoExercicio.tipoAplicacao.descricao` | boletim-da-movimentacao-bancaria |
| `tipoAplicacaoExercicio.tipoAplicacao.id` | boletim-da-movimentacao-bancaria |
| `tipoRegistro` | boletim-da-movimentacao-geral |
| `tipoRegistroDetalhado` | boletim-da-movimentacao-geral |
| `valor` | boletim-da-movimentacao-geral |

## Dados.tesouraria.v1.parametroImplantacaoTesouraria

Usado em 2 exemplo(s): anexo-13-balanco-financeiro, quadro-demonstrativo-do-comportamento-orcamentario-e-financeiro

| Campo | Visto em |
|---|---|
| `dataImplantacao` | anexo-13-balanco-financeiro, quadro-demonstrativo-do-comportamento-orcamentario-e-financeiro |
| `entidade.id` | anexo-13-balanco-financeiro |

## Dados.tributos.v2.convenios

Usado em 1 exemplo(s): conciliacao-da-arrecadacao-tributos-x-contabil

| Campo | Visto em |
|---|---|
| `agenciaBancaria.banco.nome` | conciliacao-da-arrecadacao-tributos-x-contabil |
| `agenciaBancaria.nroAgencia` | conciliacao-da-arrecadacao-tributos-x-contabil |
| `contaBancaria` | conciliacao-da-arrecadacao-tributos-x-contabil |
| `dvContaBancaria` | conciliacao-da-arrecadacao-tributos-x-contabil |
| `id` | conciliacao-da-arrecadacao-tributos-x-contabil |

## Dados.tributos.v2.receitas

Usado em 3 exemplo(s): relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-pr, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-rj, relacao-de-configuracoes-da-arrecadacao-tributos-x-contabil-validacoes

