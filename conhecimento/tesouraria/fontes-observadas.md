# Fontes observadas nos exemplos: tesouraria

Gerado por `python ferramentas/catalogo_fontes.py tesouraria` a partir de `exemplos/tesouraria/`.
Mostra os campos que os exemplos válidos pedem em `busca(campos: ...)`, ou seja, campos que **existem**.
Para campos que nenhum exemplo usa, consulte **Explorar fontes de dados** no editor de scripts.

## Dados.contabilidade.v1.anulacoes

Usado em 17 exemplo(s): cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes, cnab-240-cef-pagto-fornecedores, cnab-240-cef-pagto-fornecedores-vanpix, cnab-240-itau-pagto-fornecedores, cnab-240-itau-pagto-fornecedores-versao-2 ...

| Campo | Visto em |
|---|---|
| `anulacao` | nota-de-pagamento-de-despesa-extra-rj |
| `anulacao.data` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+2) |
| `anulacao.exercicio.ano` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.valor` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+12) |
| `anulacaoPagamento.anulacao.data` | razao-para-conciliacao-bancaria-rj, relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacaoPagamento.anulacao.exercicio.ano` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacaoPagamento.anulacao.motivo` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacaoPagamento.anulacao.valor` | razao-para-conciliacao-bancaria-rj, relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacaoPagamento.numeroCadastro.numero` | razao-para-conciliacao-bancaria-rj, relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia` | razao-para-conciliacao-bancaria-rj |
| `anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia` | razao-para-conciliacao-bancaria-rj |
| `anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.conta.banco.nome` | razao-para-conciliacao-bancaria-rj |
| `anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.conta.digito` | razao-para-conciliacao-bancaria-rj |
| `anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.conta.numero` | razao-para-conciliacao-bancaria-rj |
| `anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.descricao` | razao-para-conciliacao-bancaria-rj |
| `anulacaoPagamento.pagamento.baixa.contaBancariaEntidade.id` | razao-para-conciliacao-bancaria-rj |
| `anulacaoPagamento.pagamento.baixa.numeroDocumento` | razao-para-conciliacao-bancaria-rj |
| `anulacaoPagamento.valorTotalRetencao` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.contaBancariaEntidade.conta.agencia.numeroAgencia` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.contaBancariaEntidade.conta.banco.nome` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.contaBancariaEntidade.conta.digito` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.contaBancariaEntidade.conta.numero` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.contaBancariaEntidade.descricao` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.contaBancariaEntidade.id` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.data` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.especificacao` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.numeroDocumento` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.receitaExtra.descricao` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.retencao.descricao` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.tipoClassificacao` | razao-para-conciliacao-bancaria-rj |
| `despesaExtra.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia` | razao-para-conciliacao-bancaria-rj, relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `despesaExtra.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia` | razao-para-conciliacao-bancaria-rj, relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `despesaExtra.baixa.contaBancariaEntidade.conta.banco.nome` | razao-para-conciliacao-bancaria-rj |
| `despesaExtra.baixa.contaBancariaEntidade.conta.banco.numeroBanco` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `despesaExtra.baixa.contaBancariaEntidade.conta.digito` | razao-para-conciliacao-bancaria-rj, relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `despesaExtra.baixa.contaBancariaEntidade.conta.numero` | razao-para-conciliacao-bancaria-rj, relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `despesaExtra.baixa.contaBancariaEntidade.descricao` | razao-para-conciliacao-bancaria-rj |
| `despesaExtra.baixa.contaBancariaEntidade.id` | razao-para-conciliacao-bancaria-rj |
| `despesaExtra.baixa.data` | razao-para-conciliacao-bancaria-rj, relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `despesaExtra.baixa.numeroDocumento` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `despesaExtra.credor.nome` | razao-para-conciliacao-bancaria-rj, relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `despesaExtra.entidade.id` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `despesaExtra.entidade.nome` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `despesaExtra.especificacao` | razao-para-conciliacao-bancaria-rj, relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `despesaExtra.exercicio.ano` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `despesaExtra.id` | razao-para-conciliacao-bancaria-rj |
| `despesaExtra.numeroCadastro.numero` | razao-para-conciliacao-bancaria-rj, relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `despesaExtra.paga` | razao-para-conciliacao-bancaria-rj |
| `despesaExtra.valor` | razao-para-conciliacao-bancaria-rj, relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `documentoPagamentoDespesaExtra.id` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamentoDespesaExtra.pacote.id` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `empenho.id` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `id` | relacao-de-pagamento-do-tesouraria |
| `liquidacao.empenho.numeroCadastro.numero` | nota-de-pagamento-de-empenho-rj |
| `numeroCadastro.numero` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `pagamento.id` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+7) |
| `pagamentoLiquidacao.liquidacao.empenho.credor.nome` | razao-para-conciliacao-bancaria-rj |
| `pagamentoLiquidacao.liquidacao.empenho.especificacao` | razao-para-conciliacao-bancaria-rj |
| `pagamentoLiquidacao.liquidacao.empenho.numeroCadastro.numero` | razao-para-conciliacao-bancaria-rj |
| `pagamentoLiquidacao.liquidacao.especificacao` | razao-para-conciliacao-bancaria-rj |
| `pagamentoLiquidacao.liquidacao.numeroCadastro.numero` | razao-para-conciliacao-bancaria-rj |
| `pagamentoLiquidacao.pagamento.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `pagamentoLiquidacao.pagamento.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `pagamentoLiquidacao.pagamento.baixa.contaBancariaEntidade.conta.banco.numeroBanco` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `pagamentoLiquidacao.pagamento.baixa.contaBancariaEntidade.conta.digito` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `pagamentoLiquidacao.pagamento.baixa.contaBancariaEntidade.conta.numero` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `pagamentoLiquidacao.pagamento.baixa.numeroDocumento` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `pagamentoLiquidacao.pagamento.baixa.valor` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `pagamentoLiquidacao.pagamento.data` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `pagamentoLiquidacao.pagamento.entidade.id` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `pagamentoLiquidacao.pagamento.entidade.nome` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `pagamentoLiquidacao.pagamento.exercicio.ano` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `pagamentoLiquidacao.pagamento.id` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `pagamentoLiquidacao.pagamento.numeroCadastro.numero` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `pagamentoLiquidacao.pagamento.valorTotalPagamento` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `receitaExtra.descricao` | razao-para-conciliacao-bancaria-rj |
| `receitaExtraExercicio.receitaExtra.descricao` | razao-para-conciliacao-bancaria-rj |
| `retencao.descricao` | razao-para-conciliacao-bancaria-rj |
| `tipo` | razao-para-conciliacao-bancaria-rj |
| `valor` | razao-para-conciliacao-bancaria-rj, relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `valorAnulacaoBaixa` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+3) |

## Dados.contabilidade.v1.arrecadacoesOrcamentarias

Usado em 1 exemplo(s): razao-analitico-da-conciliacao-bancaria

| Campo | Visto em |
|---|---|
| `especificacao` | razao-analitico-da-conciliacao-bancaria |
| `id` | razao-analitico-da-conciliacao-bancaria |
| `numeroDocumento` | razao-analitico-da-conciliacao-bancaria |

## Dados.contabilidade.v1.assinatura

Usado em 16 exemplo(s): demonstrativo-das-contas-banco-tc-02, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-da-tesouraria-rj, nota-de-pagamento-de-despesa-extra-rj, nota-de-pagamento-de-empenho-rj, nota-de-transferencia-rj ...

| Campo | Visto em |
|---|---|
| `assinante.complemento` | demonstrativo-das-contas-banco-tc-02, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj (+12) |
| `assinante.cpfFormatado` | demonstrativo-das-contas-banco-tc-02, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj (+12) |
| `assinante.funcao` | demonstrativo-das-contas-banco-tc-02, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj (+12) |
| `assinante.id` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-da-tesouraria-rj (+9) |
| `assinante.nome` | demonstrativo-das-contas-banco-tc-02, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj (+12) |
| `entidade.id` | demonstrativo-das-contas-banco-tc-02, relacao-de-anulacao-de-pagamento-da-tesouraria-rj, relacao-de-pagamentos-da-tesouraria-rj |
| `grupoConfiguracaoAssinatura.descricao` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-da-tesouraria-rj (+9) |
| `grupoConfiguracaoAssinatura.id` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-da-tesouraria-rj (+9) |

## Dados.contabilidade.v1.classificacoesDespesasExtras

Usado em 2 exemplo(s): nota-de-pagamento-de-despesa-extra-rj, relacao-de-pagamento-do-tesouraria

| Campo | Visto em |
|---|---|
| `despesaExtra.id` | nota-de-pagamento-de-despesa-extra-rj, relacao-de-pagamento-do-tesouraria |
| `id` | nota-de-pagamento-de-despesa-extra-rj, relacao-de-pagamento-do-tesouraria |
| `organogramaOrigem.numero` | relacao-de-pagamento-do-tesouraria |
| `organogramaOrigem.organogramaPai.numero` | relacao-de-pagamento-do-tesouraria |
| `receitaExtra.descricao` | nota-de-pagamento-de-despesa-extra-rj |
| `retencao.descricao` | nota-de-pagamento-de-despesa-extra-rj |
| `valor` | nota-de-pagamento-de-despesa-extra-rj |

## Dados.contabilidade.v1.comprovantes

Usado em 1 exemplo(s): nota-de-pagamento-de-despesa-extra-rj

| Campo | Visto em |
|---|---|
| `comprovanteVinculo.comprovante.data` | nota-de-pagamento-de-despesa-extra-rj |
| `comprovanteVinculo.comprovante.numero` | nota-de-pagamento-de-despesa-extra-rj |
| `comprovanteVinculo.comprovante.tipo.descricao` | nota-de-pagamento-de-despesa-extra-rj |
| `comprovanteVinculo.valor` | nota-de-pagamento-de-despesa-extra-rj |

## Dados.contabilidade.v1.conciliacoesBancarias

Usado em 8 exemplo(s): situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria-quadro-1-debitos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria-quadro-2-creditos

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.conta.agencia.numeroAgencia` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `contaBancariaEntidade.conta.banco.nome` | tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria (+2) |
| `contaBancariaEntidade.conta.banco.numeroBanco` | tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria (+2) |
| `contaBancariaEntidade.conta.digito` | tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria (+2) |
| `contaBancariaEntidade.conta.numero` | tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria (+2) |
| `contaBancariaEntidade.conta.tipo` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `contaBancariaEntidade.descricao` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `contaBancariaEntidade.id` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `dataFechamento` | situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj |
| `dataInicial` | situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj |
| `entidade.id` | situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `entidade.nome` | tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria (+2) |
| `exercicio.ano` | situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos (+4) |
| `id` | situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos (+4) |
| `tipoAplicacaoExercicio.tipoAplicacao.descricao` | situacoes-das-conciliacoes-rj |
| `tipoAplicacaoExercicio.tipoAplicacao.id` | situacoes-das-conciliacoes-rj |

## Dados.contabilidade.v1.conciliacoesBancariasPendencias

Usado em 8 exemplo(s): custom-analisador-de-regularizacoes, custom-busca-por-pendencias-manuais-de-conciliacao, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria-quadro-1-debitos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria-quadro-2-creditos

| Campo | Visto em |
|---|---|
| `conciliacaoBancaria.contaBancariaEntidade.conta.agencia.digitoAgencia` | custom-busca-por-pendencias-manuais-de-conciliacao |
| `conciliacaoBancaria.contaBancariaEntidade.conta.agencia.numeroAgencia` | custom-analisador-de-regularizacoes, custom-busca-por-pendencias-manuais-de-conciliacao |
| `conciliacaoBancaria.contaBancariaEntidade.conta.banco.nome` | custom-busca-por-pendencias-manuais-de-conciliacao |
| `conciliacaoBancaria.contaBancariaEntidade.conta.banco.numeroBanco` | custom-analisador-de-regularizacoes, custom-busca-por-pendencias-manuais-de-conciliacao |
| `conciliacaoBancaria.contaBancariaEntidade.conta.digito` | custom-busca-por-pendencias-manuais-de-conciliacao |
| `conciliacaoBancaria.contaBancariaEntidade.conta.numero` | custom-analisador-de-regularizacoes, custom-busca-por-pendencias-manuais-de-conciliacao |
| `conciliacaoBancaria.contaBancariaEntidade.contaCorrente` | custom-busca-por-pendencias-manuais-de-conciliacao |
| `conciliacaoBancaria.contaBancariaEntidade.contaPoupanca` | custom-busca-por-pendencias-manuais-de-conciliacao |
| `conciliacaoBancaria.contaBancariaEntidade.contaSalario` | custom-busca-por-pendencias-manuais-de-conciliacao |
| `conciliacaoBancaria.contaBancariaEntidade.descricao` | custom-busca-por-pendencias-manuais-de-conciliacao |
| `conciliacaoBancaria.dataFechamento` | custom-busca-por-pendencias-manuais-de-conciliacao |
| `conciliacaoBancaria.dataFinal` | custom-busca-por-pendencias-manuais-de-conciliacao |
| `conciliacaoBancaria.dataInicial` | custom-busca-por-pendencias-manuais-de-conciliacao |
| `conciliacaoBancaria.id` | tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria (+2) |
| `conciliacaoBancaria.tipoAplicacaoExercicio.tipoAplicacao.descricao` | custom-busca-por-pendencias-manuais-de-conciliacao |
| `conciliacaoBancaria.tipoConta` | custom-analisador-de-regularizacoes, custom-busca-por-pendencias-manuais-de-conciliacao |
| `data` | custom-analisador-de-regularizacoes, custom-busca-por-pendencias-manuais-de-conciliacao, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos (+4) |
| `dataRegularizacao` | custom-analisador-de-regularizacoes |
| `entidade.nome` | custom-analisador-de-regularizacoes |
| `id` | tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria-quadro-1-debitos (+1) |
| `motivo` | custom-analisador-de-regularizacoes |
| `tipoMovimentacao.tipoMovimentacaoConciliacaoBancaria.descricao` | tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria-quadro-1-debitos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria-quadro-2-creditos |
| `tipoMovimentacao.tipoMovimentacaoConciliacaoBancaria.tipo` | custom-analisador-de-regularizacoes, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos (+3) |
| `tipoMovimentoOrigem` | custom-busca-por-pendencias-manuais-de-conciliacao |
| `valor` | custom-busca-por-pendencias-manuais-de-conciliacao, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos (+3) |

## Dados.contabilidade.v1.contaBancariaAdministracaoRecurso

Usado em 1 exemplo(s): tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria

| Campo | Visto em |
|---|---|
| `administracaoRecurso.exercicio.ano` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `administracaoRecurso.recurso.descricao` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `administracaoRecurso.recurso.numero` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `contaBancariaEntidade.contaCorrente` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `contaBancariaEntidade.contaPoupanca` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `contaBancariaEntidade.id` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `padrao` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |

## Dados.contabilidade.v1.contaBancariaEntidadeExercicioOrganograma

Usado em 3 exemplo(s): relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj

| Campo | Visto em |
|---|---|
| `contaBancariaExercicio.contaBancariaEntidade.id` | relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj |
| `organograma.id` | relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj |
| `organograma.numero` | relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj |

## Dados.contabilidade.v1.contaBancariaRecursoMovimentado

Usado em 1 exemplo(s): relacao-de-conta-bancaria

| Campo | Visto em |
|---|---|
| `contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.id` | relacao-de-conta-bancaria |
| `contaBancariaRecurso.contaBancariaEntidadeExercicio.exercicio.ano` | relacao-de-conta-bancaria |
| `contaBancariaRecurso.recurso.descricao` | relacao-de-conta-bancaria |
| `contaBancariaRecurso.recurso.id` | relacao-de-conta-bancaria |
| `contaBancariaRecurso.recurso.numero` | relacao-de-conta-bancaria |

## Dados.contabilidade.v1.contasBancarias

Usado em 5 exemplo(s): razao-analitico-da-conciliacao-bancaria, relacao-de-conta-bancaria, situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.classificacao.descricao` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `contaBancariaEntidade.conta.agencia.digitoAgencia` | relacao-de-conta-bancaria |
| `contaBancariaEntidade.conta.agencia.nome` | relacao-de-conta-bancaria |
| `contaBancariaEntidade.conta.agencia.numeroAgencia` | relacao-de-conta-bancaria |
| `contaBancariaEntidade.conta.banco.nome` | relacao-de-conta-bancaria |
| `contaBancariaEntidade.conta.banco.numeroBanco` | relacao-de-conta-bancaria |
| `contaBancariaEntidade.conta.digito` | relacao-de-conta-bancaria |
| `contaBancariaEntidade.conta.numero` | relacao-de-conta-bancaria |
| `contaBancariaEntidade.conta.situacao` | relacao-de-conta-bancaria |
| `contaBancariaEntidade.contaCorrente` | relacao-de-conta-bancaria |
| `contaBancariaEntidade.contaPoupanca` | relacao-de-conta-bancaria |
| `contaBancariaEntidade.contaSalario` | relacao-de-conta-bancaria |
| `contaBancariaEntidade.descricao` | relacao-de-conta-bancaria |
| `contaBancariaEntidade.id` | razao-analitico-da-conciliacao-bancaria, relacao-de-conta-bancaria, situacao-da-conciliacao-bancaria |
| `dataFinal` | relacao-de-conta-bancaria, situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj |
| `dataInicial` | situacoes-das-conciliacoes-rj |
| `entidade.id` | situacao-da-conciliacao-bancaria |
| `entidade.nome` | relacao-de-conta-bancaria |
| `id` | relacao-de-conta-bancaria, situacoes-das-conciliacoes-rj, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `tipoAplicacao.descricao` | situacoes-das-conciliacoes-rj |
| `tipoAplicacao.id` | situacoes-das-conciliacoes-rj |

## Dados.contabilidade.v1.contasBancariasCredores

Usado em 3 exemplo(s): nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj

| Campo | Visto em |
|---|---|
| `conta.agencia.digitoAgencia` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `conta.agencia.numeroAgencia` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `conta.banco.nome` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `conta.banco.numeroBanco` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `conta.dataAbertura` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `conta.dataFechamento` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `conta.digito` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `conta.numero` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `id` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `padrao` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |

## Dados.contabilidade.v1.contasBancariasEntidadeExercicio

Usado em 1 exemplo(s): tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.classificacao.descricao` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `id` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |

## Dados.contabilidade.v1.contasBancariasEntidades

Usado em 17 exemplo(s): 2-geracao-arquivo-para-transparencia, cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes, cnab-240-cef-pagto-fornecedores, cnab-240-cef-pagto-fornecedores-vanpix, cnab-240-itau-pagto-fornecedores ...

| Campo | Visto em |
|---|---|
| `camposAdicionais.padrao.codCompromisso` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `camposAdicionais.padrao.contratoObn600` | obn600-bb-pagto-fornecedores, obn600-bb-pagto-fornecedores-multiplos-pacotes |
| `camposAdicionais.padrao.convenio` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `camposAdicionais.padrao.paramTransmissao` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `camposAdicionais.padrao.ugObn600` | obn600-bb-pagto-fornecedores, obn600-bb-pagto-fornecedores-multiplos-pacotes |
| `classificacao.descricao` | saldo-das-contas-bancarias |
| `conta.agencia.digitoAgencia` | obn-350-arquivo-retorno-de-remessa, situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj |
| `conta.agencia.numeroAgencia` | obn-350-arquivo-retorno-de-remessa, situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj |
| `conta.banco.nome` | razao-analitico-da-conciliacao-bancaria, situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj |
| `conta.banco.numeroBanco` | 2-geracao-arquivo-para-transparencia |
| `conta.dataFechamento` | situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj |
| `conta.digito` | obn-350-arquivo-retorno-de-remessa, razao-analitico-da-conciliacao-bancaria, realizar-transferencias-entre-entidades-rj, situacao-da-conciliacao-bancaria (+1) |
| `conta.id` | saldo-das-contas-bancarias |
| `conta.numero` | obn-350-arquivo-retorno-de-remessa, razao-analitico-da-conciliacao-bancaria, realizar-transferencias-entre-entidades-rj, situacao-da-conciliacao-bancaria (+1) |
| `conta.situacao` | situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj |
| `contaCorrente` | situacoes-das-conciliacoes-rj |
| `descricao` | razao-analitico-da-conciliacao-bancaria, situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj |
| `entidade.cnpj` | obn-350-arquivo-retorno-de-remessa |
| `entidade.id` | obn-350-arquivo-retorno-de-remessa |
| `entidade.nome` | obn-350-arquivo-retorno-de-remessa, situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj |
| `id` | razao-analitico-da-conciliacao-bancaria, realizar-transferencias-entre-entidades-rj, situacao-da-conciliacao-bancaria, situacoes-das-conciliacoes-rj |

## Dados.contabilidade.v1.contasBancariasRecursosAdministrados

Usado em 1 exemplo(s): relacao-de-conta-bancaria

| Campo | Visto em |
|---|---|
| `contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.id` | relacao-de-conta-bancaria |
| `contaBancariaRecurso.recurso.descricao` | relacao-de-conta-bancaria |
| `contaBancariaRecurso.recurso.id` | relacao-de-conta-bancaria |
| `contaBancariaRecurso.recurso.numero` | relacao-de-conta-bancaria |

## Dados.contabilidade.v1.credores

Usado em 8 exemplo(s): cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes, cnab-240-cef-pagto-fornecedores, cnab-240-cef-pagto-fornecedores-vanpix, cnab-240-itau-pagto-fornecedores, cnab-240-itau-pagto-fornecedores-versao-2

| Campo | Visto em |
|---|---|
| `credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.descricao` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.credor.credorJuridica.pessoaJuridica.natureza.numero` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `id` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `tipo` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |

## Dados.contabilidade.v1.despesasExtras

Usado em 1 exemplo(s): nota-de-pagamento-de-despesa-extra-rj

| Campo | Visto em |
|---|---|
| `camposAdicionais.padrao.ano_processo_desp` | nota-de-pagamento-de-despesa-extra-rj |
| `camposAdicionais.padrao.processo_desp` | nota-de-pagamento-de-despesa-extra-rj |
| `entidade.id` | nota-de-pagamento-de-despesa-extra-rj |
| `entidade.nome` | nota-de-pagamento-de-despesa-extra-rj |
| `exercicio.ano` | nota-de-pagamento-de-despesa-extra-rj |
| `paga` | nota-de-pagamento-de-despesa-extra-rj |

## Dados.contabilidade.v1.devolucoesReceitas

Usado em 1 exemplo(s): razao-analitico-da-conciliacao-bancaria

| Campo | Visto em |
|---|---|
| `finalidade` | razao-analitico-da-conciliacao-bancaria |
| `id` | razao-analitico-da-conciliacao-bancaria |
| `valor` | razao-analitico-da-conciliacao-bancaria |

## Dados.contabilidade.v1.documentosPagamentos

Usado em 18 exemplo(s): cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes, cnab-240-cef-pagto-fornecedores, cnab-240-cef-pagto-fornecedores-vanpix, cnab-240-itau-pagto-fornecedores, cnab-240-itau-pagto-fornecedores-versao-2 ...

| Campo | Visto em |
|---|---|
| `contaBancariaCredor.conta.agencia.digitoAgencia` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `contaBancariaCredor.conta.agencia.numeroAgencia` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+5) |
| `contaBancariaCredor.conta.banco.numeroBanco` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+5) |
| `contaBancariaCredor.conta.digito` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `contaBancariaCredor.conta.numero` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+5) |
| `contaBancariaCredor.conta.tipo` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `contaBancariaCredor.credor.id` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `contaBancariaEntidade.conta.agencia.digitoAgencia` | nota-de-pagamento-de-despesa-extra-rj, obn-350-arquivo-retorno-de-remessa |
| `contaBancariaEntidade.conta.agencia.nome` | nota-de-pagamento-de-despesa-extra-rj |
| `contaBancariaEntidade.conta.agencia.numeroAgencia` | nota-de-pagamento-de-despesa-extra-rj, obn-350-arquivo-retorno-de-remessa |
| `contaBancariaEntidade.conta.banco.nome` | nota-de-pagamento-de-despesa-extra-rj |
| `contaBancariaEntidade.conta.banco.numeroBanco` | nota-de-pagamento-de-despesa-extra-rj |
| `contaBancariaEntidade.conta.digito` | nota-de-pagamento-de-despesa-extra-rj, obn-350-arquivo-retorno-de-remessa |
| `contaBancariaEntidade.conta.numero` | nota-de-pagamento-de-despesa-extra-rj, obn-350-arquivo-retorno-de-remessa |
| `contaBancariaEntidade.entidade.nome` | obn-350-arquivo-retorno-de-remessa |
| `contaBancariaEntidade.id` | obn600-bb-pagto-fornecedores, obn600-bb-pagto-fornecedores-multiplos-pacotes |
| `documentoPagamento.codigoBarras` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.documento.credor.credorFisica.credor.nome` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes |
| `documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.documento.credor.id` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.documento.credor.nome` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+5) |
| `documentoPagamento.documento.credor.tipo` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.documento.data` | obn-350-arquivo-retorno-de-remessa |
| `documentoPagamento.id` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.identificadorContabil` | nota-de-pagamento-da-tesouraria-rj, nota-de-pagamento-de-despesa-extra-rj |
| `documentoPagamento.numeroCadastro.numero` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+5) |
| `documentoPagamento.numeroDocumento` | nota-de-pagamento-de-despesa-extra-rj |
| `documentoPagamento.valor` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.valorBaixa` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+1) |
| `id` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+5) |
| `pacote.data` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+10) |
| `pacote.descricao` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+9) |
| `pacote.entidade.id` | obn-350-arquivo-retorno-de-remessa |
| `pacote.entidade.nome` | obn-350-arquivo-retorno-de-remessa |
| `pacote.exercicio.ano` | nota-de-pagamento-da-tesouraria-rj, obn-350-arquivo-retorno-de-remessa, obn600-bb-pagto-fornecedores, obn600-bb-pagto-fornecedores-multiplos-pacotes |
| `pacote.id` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+9) |
| `pacote.numero` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+13) |
| `pacote.transacaoFinanceiraExercicio.transacaoFinanceira.descricao` | nota-de-pagamento-de-despesa-extra-rj |
| `pacote.transacaoFinanceiraExercicio.transacaoFinanceira.tipo` | cnab-240-cef-pagto-fornecedores |

## Dados.contabilidade.v1.empenhos

Usado em 6 exemplo(s): obn600-bb-pagto-fornecedores, obn600-bb-pagto-fornecedores-multiplos-pacotes, relacao-de-ordem-bancaria, relacao-de-pagamento-do-tesouraria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj

| Campo | Visto em |
|---|---|
| `despesa.natureza.numero` | obn600-bb-pagto-fornecedores, obn600-bb-pagto-fornecedores-multiplos-pacotes |
| `despesa.organograma.numero` | relacao-de-pagamento-do-tesouraria |
| `despesa.organograma.organogramaPai.numero` | relacao-de-pagamento-do-tesouraria |
| `id` | relacao-de-ordem-bancaria, relacao-de-pagamento-do-tesouraria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj |

## Dados.contabilidade.v1.enderecos

Usado em 15 exemplo(s): cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes, cnab-240-cef-pagto-fornecedores, cnab-240-cef-pagto-fornecedores-vanpix, cnab-240-itau-pagto-fornecedores, cnab-240-itau-pagto-fornecedores-versao-2 ...

| Campo | Visto em |
|---|---|
| `bairro.nome` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+11) |
| `cep` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+11) |
| `complemento` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+6) |
| `credor.id` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+11) |
| `logradouro.cep` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-de-despesa-extra-rj (+1) |
| `logradouro.nome` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+11) |
| `municipio.estado.nome` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-de-despesa-extra-rj (+1) |
| `municipio.id` | obn600-bb-pagto-fornecedores, obn600-bb-pagto-fornecedores-multiplos-pacotes |
| `municipio.nome` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+11) |
| `municipio.uf` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+11) |
| `numero` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+11) |
| `uf` | obn600-bb-pagto-fornecedores, obn600-bb-pagto-fornecedores-multiplos-pacotes |

## Dados.contabilidade.v1.entidades

Usado em 1 exemplo(s): demonstrativo-das-contas-banco-tc-02

| Campo | Visto em |
|---|---|
| `id` | demonstrativo-das-contas-banco-tc-02 |

## Dados.contabilidade.v1.fonteAdicionalSequencialRemessaBancaria

Usado em 2 exemplo(s): obn600-bb-pagto-fornecedores, obn600-bb-pagto-fornecedores-multiplos-pacotes

| Campo | Visto em |
|---|---|
| `database` | obn600-bb-pagto-fornecedores, obn600-bb-pagto-fornecedores-multiplos-pacotes |
| `exercicio` | obn600-bb-pagto-fornecedores, obn600-bb-pagto-fornecedores-multiplos-pacotes |
| `sequencial` | obn600-bb-pagto-fornecedores, obn600-bb-pagto-fornecedores-multiplos-pacotes |

## Dados.contabilidade.v1.itensEquivalenciasInformados

Usado em 1 exemplo(s): tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.conta.agencia.numeroAgencia` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `contaBancariaEntidade.conta.banco.nome` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `contaBancariaEntidade.conta.banco.numeroBanco` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `contaBancariaEntidade.conta.digito` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `contaBancariaEntidade.conta.numero` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `contaBancariaEntidade.conta.tipo` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `contaBancariaEntidade.descricao` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `contaBancariaEntidade.id` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `entidade.id` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `entidade.nome` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `exercicio.ano` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |
| `id` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |

## Dados.contabilidade.v1.liquidacoesEmpenhos

Usado em 2 exemplo(s): iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado

| Campo | Visto em |
|---|---|
| `camposAdicionais.padrao.ano_processo_desp` | relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `camposAdicionais.padrao.categoria` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `camposAdicionais.padrao.just_Ordem` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `camposAdicionais.padrao.processo_desp` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `camposAdicionais.padrao.processo_pgto_SEI` | relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `camposAdicionais.padrao.status_pg` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `data` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `empenho.camposAdicionais.padrao.ano_processo_desp` | relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `empenho.camposAdicionais.padrao.cat_Ordem` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `empenho.camposAdicionais.padrao.processo_desp` | relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `empenho.camposAdicionais.padrao.processo_desp_SEI` | relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `empenho.credor.nome` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `empenho.despesa.natureza.numero` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `empenho.id` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `empenho.numero` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `empenho.recursoVinculo.recurso.descricao` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `empenho.recursoVinculo.recurso.numero` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `entidade.id` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `exercicio.ano` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `numeroCadastro.numero` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `valor` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |

## Dados.contabilidade.v1.loa

Usado em 9 exemplo(s): nota-de-pagamento-da-tesouraria-rj, nota-de-pagamento-de-despesa-extra-rj, nota-de-pagamento-de-empenho-rj, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria-quadro-1-debitos ...

| Campo | Visto em |
|---|---|
| `exercicio.ano` | nota-de-pagamento-da-tesouraria-rj, nota-de-pagamento-de-despesa-extra-rj, nota-de-pagamento-de-empenho-rj, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras (+5) |

## Dados.contabilidade.v1.movimentacaoContabilEmpenho

Usado em 3 exemplo(s): nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj

| Campo | Visto em |
|---|---|
| `dataMovimentacao` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `empenho.id` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `tipoRegistro` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `valorBaixadoAnulado` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `valorBaixadoBruto` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `valorPagoAnuladoRestosPagarNaoProcessados` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `valorPagoAnuladoRestosPagarProcessados` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `valorPagoRestosPagarNaoProcessados` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `valorPagoRestosPagarProcessados` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `valorRetidoAnulado` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `valorRetidoBruto` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |

## Dados.contabilidade.v1.movimentacoes

Usado em 1 exemplo(s): 2-geracao-arquivo-para-transparencia

| Campo | Visto em |
|---|---|
| `databaseId` | 2-geracao-arquivo-para-transparencia |

## Dados.contabilidade.v1.organogramas

Usado em 3 exemplo(s): relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj

| Campo | Visto em |
|---|---|
| `configuracao.id` | relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj |
| `id` | relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj |
| `numero` | relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj |

## Dados.contabilidade.v1.origensClassificacoesDespesasExtras

Usado em 4 exemplo(s): nota-de-pagamento-de-despesa-extra-rj, relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj

| Campo | Visto em |
|---|---|
| `despesaExtraOrigem.numeroCadastro.numero` | nota-de-pagamento-de-despesa-extra-rj |
| `liquidacaoOrigem.empenho.exercicio.ano` | nota-de-pagamento-de-despesa-extra-rj |
| `liquidacaoOrigem.numeroCadastro.numero` | nota-de-pagamento-de-despesa-extra-rj |

## Dados.contabilidade.v1.pacotesPagamentos

Usado em 16 exemplo(s): cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes, cnab-240-cef-pagto-fornecedores, cnab-240-cef-pagto-fornecedores-vanpix, cnab-240-itau-pagto-fornecedores, cnab-240-itau-pagto-fornecedores-versao-2 ...

| Campo | Visto em |
|---|---|
| `contaBancariaCredor.conta.agencia.digitoAgencia` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `contaBancariaCredor.conta.agencia.numeroAgencia` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `contaBancariaCredor.conta.banco.numeroBanco` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `contaBancariaCredor.conta.digito` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `contaBancariaCredor.conta.numero` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `contaBancariaCredor.conta.tipo` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `contaBancariaCredor.credor.id` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.codigoBarras` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.documento.credor.credorFisica.pessoaFisica.cpf` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.documento.credor.credorJuridica.pessoaJuridica.cnpj` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.documento.credor.nome` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.documento.credor.tipo` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.id` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.numeroCadastro.numero` | cnab-240-cef-pagto-fornecedores, cnab-240-cef-pagto-fornecedores-vanpix, cnab-240-itau-pagto-fornecedores, cnab-240-itau-pagto-fornecedores-versao-2 |
| `documentoPagamento.valor` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `documentoPagamento.valorBaixa` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes |
| `entidade.id` | nota-de-pagamento-da-tesouraria-rj |
| `exercicio.ano` | nota-de-pagamento-da-tesouraria-rj |
| `id` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+4) |
| `numero` | obn600-bb-pagto-fornecedores, obn600-bb-pagto-fornecedores-multiplos-pacotes |
| `pacote.data` | relacao-de-ordem-bancaria, relacao-de-pagamento-do-tesouraria, relacao-de-pagamentos-do-tesouraria-rj, relatorio-de-ordens-bancarias-pmr (+1) |
| `pacote.descricao` | relacao-de-ordem-bancaria, relacao-de-pagamento-do-tesouraria, relacao-de-pagamentos-do-tesouraria-rj, relatorio-de-ordens-bancarias-pmr (+1) |
| `pacote.id` | cnab-240-bb-pagto-fornecedores, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes, cnab-240-bb-pagto-fornecedores-individual-por-liquidacoes-multiplos-pacotes, cnab-240-bb-pagto-fornecedores-multiplos-pacotes (+9) |
| `pacote.numero` | relacao-de-ordem-bancaria, relacao-de-pagamento-do-tesouraria, relacao-de-pagamentos-do-tesouraria-rj, relatorio-de-ordens-bancarias-pmr (+1) |
| `pacote.transacaoFinanceiraExercicio.transacaoFinanceira.tipo` | cnab-240-cef-pagto-fornecedores |

## Dados.contabilidade.v1.pagamentosEmpenhos

Usado em 1 exemplo(s): razao-analitico-da-conciliacao-bancaria

| Campo | Visto em |
|---|---|
| `baixa.numeroDocumento` | razao-analitico-da-conciliacao-bancaria |
| `empenho.especificacao` | razao-analitico-da-conciliacao-bancaria |
| `id` | razao-analitico-da-conciliacao-bancaria |

## Dados.contabilidade.v1.pagamentosVinculosLiquidacoes

Usado em 12 exemplo(s): iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-da-tesouraria-rj, nota-de-pagamento-de-empenho-rj, razao-para-conciliacao-bancaria-rj, relacao-de-ordem-bancaria ...

| Campo | Visto em |
|---|---|
| `liquidacao.data` | nota-da-ordem-de-pagamento-rj |
| `liquidacao.empenho.camposAdicionais.padrao.ano_processo_desp` | nota-de-pagamento-de-empenho-rj |
| `liquidacao.empenho.camposAdicionais.padrao.processo_desp` | nota-de-pagamento-de-empenho-rj |
| `liquidacao.empenho.camposAdicionais.padrao.processo_desp_SEI` | relatorio-de-ordens-bancarias-rj |
| `liquidacao.empenho.credor.nome` | razao-para-conciliacao-bancaria-rj |
| `liquidacao.empenho.especificacao` | razao-para-conciliacao-bancaria-rj |
| `liquidacao.empenho.numeroCadastro.numero` | razao-para-conciliacao-bancaria-rj |
| `liquidacao.entidade.id` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `liquidacao.especificacao` | nota-da-ordem-de-pagamento-rj, razao-para-conciliacao-bancaria-rj |
| `liquidacao.numeroCadastro.numero` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, nota-da-ordem-de-pagamento-rj, razao-para-conciliacao-bancaria-rj, relacao-de-ordem-bancaria (+2) |
| `liquidacao.valor` | nota-da-ordem-de-pagamento-rj |
| `pagamento.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia` | razao-para-conciliacao-bancaria-rj, relacao-de-pagamentos-da-tesouraria-rj |
| `pagamento.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia` | razao-para-conciliacao-bancaria-rj, relacao-de-pagamentos-da-tesouraria-rj |
| `pagamento.baixa.contaBancariaEntidade.conta.banco.nome` | razao-para-conciliacao-bancaria-rj |
| `pagamento.baixa.contaBancariaEntidade.conta.banco.numeroBanco` | relacao-de-pagamentos-da-tesouraria-rj |
| `pagamento.baixa.contaBancariaEntidade.conta.digito` | razao-para-conciliacao-bancaria-rj, relacao-de-pagamentos-da-tesouraria-rj |
| `pagamento.baixa.contaBancariaEntidade.conta.numero` | razao-para-conciliacao-bancaria-rj, relacao-de-pagamentos-da-tesouraria-rj |
| `pagamento.baixa.contaBancariaEntidade.descricao` | razao-para-conciliacao-bancaria-rj |
| `pagamento.baixa.contaBancariaEntidade.id` | razao-para-conciliacao-bancaria-rj |
| `pagamento.baixa.numeroDocumento` | relacao-de-pagamentos-da-tesouraria-rj |
| `pagamento.baixa.valor` | relacao-de-pagamentos-da-tesouraria-rj |
| `pagamento.data` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-da-tesouraria-rj, razao-para-conciliacao-bancaria-rj (+1) |
| `pagamento.empenho.despesa.organograma.numero` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `pagamento.entidade.id` | relacao-de-pagamentos-da-tesouraria-rj |
| `pagamento.entidade.nome` | relacao-de-pagamentos-da-tesouraria-rj |
| `pagamento.exercicio.ano` | relacao-de-pagamentos-da-tesouraria-rj |
| `pagamento.id` | nota-de-pagamento-da-tesouraria-rj, nota-de-pagamento-de-empenho-rj, relacao-de-pagamentos-da-tesouraria-rj, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `pagamento.numeroCadastro.numero` | nota-da-ordem-de-pagamento-rj, razao-para-conciliacao-bancaria-rj, relacao-de-pagamentos-da-tesouraria-rj |
| `pagamento.valorTotalPagamento` | nota-de-pagamento-da-tesouraria-rj, relacao-de-pagamentos-da-tesouraria-rj |
| `valor` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, nota-de-pagamento-de-empenho-rj, razao-para-conciliacao-bancaria-rj, relacao-de-pagamentos-da-tesouraria-rj (+1) |

## Dados.contabilidade.v1.parametroTransparencia

Usado em 2 exemplo(s): 1-enviar-dados-para-o-transparencia-fly, 3-servico-transparencia

| Campo | Visto em |
|---|---|
| `chaveAcesso` | 1-enviar-dados-para-o-transparencia-fly, 3-servico-transparencia |
| `emailRetorno` | 1-enviar-dados-para-o-transparencia-fly, 3-servico-transparencia |
| `entidade.cnpj` | 1-enviar-dados-para-o-transparencia-fly, 3-servico-transparencia |
| `id` | 1-enviar-dados-para-o-transparencia-fly, 3-servico-transparencia |

## Dados.contabilidade.v1.parametrosOrcamentarios

Usado em 3 exemplo(s): relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj

| Campo | Visto em |
|---|---|
| `estagioEfetivacaoRetencao` | relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj |
| `exercicio.ano` | relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj |
| `utilizaOrdemBaixa` | relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj |

## Dados.contabilidade.v1.receitas

Usado em 1 exemplo(s): razao-para-conciliacao-bancaria-rj

| Campo | Visto em |
|---|---|
| `anulacaoArrecadacao.anulacao.data` | razao-para-conciliacao-bancaria-rj |
| `anulacaoArrecadacao.anulacao.valor` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.contaBancariaEntidade.conta.agencia.numeroAgencia` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.contaBancariaEntidade.conta.banco.nome` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.contaBancariaEntidade.conta.digito` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.contaBancariaEntidade.conta.numero` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.contaBancariaEntidade.descricao` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.contaBancariaEntidade.id` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.data` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.especificacao` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.id` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.numeroDocumento` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.situacao` | razao-para-conciliacao-bancaria-rj |
| `arrecadacao.valor` | razao-para-conciliacao-bancaria-rj |
| `id` | razao-para-conciliacao-bancaria-rj |
| `receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.digitoAgencia` | razao-para-conciliacao-bancaria-rj |
| `receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.agencia.numeroAgencia` | razao-para-conciliacao-bancaria-rj |
| `receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.nome` | razao-para-conciliacao-bancaria-rj |
| `receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito` | razao-para-conciliacao-bancaria-rj |
| `receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero` | razao-para-conciliacao-bancaria-rj |
| `receitaArrecadacao.arrecadacao.contaBancariaEntidade.descricao` | razao-para-conciliacao-bancaria-rj |
| `receitaArrecadacao.arrecadacao.contaBancariaEntidade.id` | razao-para-conciliacao-bancaria-rj |
| `receitaArrecadacao.arrecadacao.especificacao` | razao-para-conciliacao-bancaria-rj |
| `receitaArrecadacao.arrecadacao.id` | razao-para-conciliacao-bancaria-rj |
| `receitaArrecadacao.arrecadacao.numeroDocumento` | razao-para-conciliacao-bancaria-rj |
| `receitaOrcamentaria.natureza.descricao` | razao-para-conciliacao-bancaria-rj |
| `receitaOrcamentaria.natureza.numero` | razao-para-conciliacao-bancaria-rj |
| `totalDeducoes` | razao-para-conciliacao-bancaria-rj |
| `valor` | razao-para-conciliacao-bancaria-rj |

## Dados.contabilidade.v1.receitasDevolucoes

Usado em 4 exemplo(s): relacao-de-ordem-bancaria, relacao-de-pagamento-do-tesouraria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj

| Campo | Visto em |
|---|---|
| `devolucao.id` | relacao-de-pagamento-do-tesouraria |
| `receita.organograma.numero` | relacao-de-pagamento-do-tesouraria |
| `receita.organograma.organogramaPai.numero` | relacao-de-pagamento-do-tesouraria |

## Dados.contabilidade.v1.receitasExtrasExercicio

Usado em 1 exemplo(s): relacao-de-pagamentos-da-tesouraria-rj

| Campo | Visto em |
|---|---|
| `entidade.id` | relacao-de-pagamentos-da-tesouraria-rj |
| `exercicio.ano` | relacao-de-pagamentos-da-tesouraria-rj |
| `id` | relacao-de-pagamentos-da-tesouraria-rj |
| `retencao.id` | relacao-de-pagamentos-da-tesouraria-rj |

## Dados.contabilidade.v1.recursos

Usado em 9 exemplo(s): nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-da-tesouraria-rj, nota-de-pagamento-de-despesa-extra-rj, nota-de-pagamento-de-empenho-rj, relacao-de-anulacao-de-arrecadacoes-rj, relacao-de-arrecadacoes-rj ...

| Campo | Visto em |
|---|---|
| `classificacaoDespesaExtra.despesaExtra.data` | nota-de-pagamento-da-tesouraria-rj, relacao-de-pagamentos-da-tesouraria-rj |
| `classificacaoDespesaExtra.despesaExtra.entidade.id` | relacao-de-pagamentos-da-tesouraria-rj |
| `classificacaoDespesaExtra.despesaExtra.entidade.nome` | relacao-de-pagamentos-da-tesouraria-rj |
| `classificacaoDespesaExtra.despesaExtra.especificacao` | nota-de-pagamento-da-tesouraria-rj |
| `classificacaoDespesaExtra.despesaExtra.exercicio.ano` | relacao-de-pagamentos-da-tesouraria-rj |
| `classificacaoDespesaExtra.despesaExtra.id` | nota-de-pagamento-da-tesouraria-rj, relacao-de-pagamentos-da-tesouraria-rj |
| `classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero` | nota-de-pagamento-da-tesouraria-rj, relacao-de-pagamentos-da-tesouraria-rj |
| `classificacaoDespesaExtra.despesaExtra.valor` | nota-de-pagamento-da-tesouraria-rj, relacao-de-pagamentos-da-tesouraria-rj |
| `entidade.id` | relacao-de-anulacao-de-arrecadacoes-rj |
| `entidade.nome` | relacao-de-anulacao-de-arrecadacoes-rj |
| `exercicio.ano` | relacao-de-anulacao-de-arrecadacoes-rj |
| `pagamento.data` | nota-de-pagamento-de-empenho-rj |
| `pagamento.entidade.id` | nota-de-pagamento-de-empenho-rj |
| `pagamento.exercicio.ano` | nota-de-pagamento-de-empenho-rj |
| `pagamento.id` | nota-de-pagamento-de-empenho-rj |
| `pagamento.numeroCadastro.numero` | nota-de-pagamento-de-empenho-rj |
| `pagamento.valorTotalPagamento` | nota-de-pagamento-de-empenho-rj |
| `receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.data` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.motivo` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.anulacaoArrecadacao.anulacao.valor` | relacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.id` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.sigla` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.id` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.contaBancariaEntidade.id` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.data` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.especificacao` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.id` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.numeroDocumento` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.situacao` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.tipoClassificacao` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.arrecadacao.valor` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.id` | relacao-de-anulacao-de-arrecadacoes-rj, relacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.receitaExtraExercicio.receitaExtra.id` | relacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.id` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.natureza.descricao` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.receitaOrcamentaria.natureza.numero` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.totalDeducoes` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.receitaArrecadacao.valor` | relacao-de-anulacao-de-arrecadacoes-rj |
| `receitaAnulacaoArrecadacao.valor` | relacao-de-anulacao-de-arrecadacoes-rj, relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.banco.sigla` | relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.digito` | relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.arrecadacao.contaBancariaEntidade.conta.numero` | relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.arrecadacao.contaBancariaEntidade.id` | relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.arrecadacao.data` | relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.arrecadacao.especificacao` | relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.arrecadacao.id` | relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.arrecadacao.numeroDocumento` | relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.arrecadacao.situacao` | relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.arrecadacao.tipoClassificacao` | relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.arrecadacao.transacaoFinanceiraExercicio.transacaoFinanceira.descricao` | relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.arrecadacao.valor` | relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.id` | relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.receitaExtraExercicio.receitaExtra.descricao` | relacao-de-arrecadacoes-rj |
| `receitaArrecadacao.valor` | relacao-de-arrecadacoes-rj |
| `recurso.descricao` | relacao-de-anulacao-de-arrecadacoes-rj |
| `recurso.id` | relacao-de-anulacao-de-arrecadacoes-rj |
| `recurso.numero` | relacao-de-anulacao-de-arrecadacoes-rj |
| `recursoArrecadacao.receitaArrecadacao.id` | relacao-de-anulacao-de-arrecadacoes-rj |
| `recursoArrecadacao.valor` | relacao-de-anulacao-de-arrecadacoes-rj |
| `recursoVinculo.entidade.id` | relacao-de-anulacao-de-arrecadacoes-rj, relacao-de-arrecadacoes-rj |
| `recursoVinculo.entidade.nome` | relacao-de-anulacao-de-arrecadacoes-rj, relacao-de-arrecadacoes-rj |
| `recursoVinculo.entidade.uf` | relacao-de-anulacao-de-arrecadacoes-rj, relacao-de-arrecadacoes-rj |
| `recursoVinculo.id` | relacao-de-arrecadacoes-rj |
| `recursoVinculo.recurso.descricao` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-de-despesa-extra-rj (+3) |
| `recursoVinculo.recurso.id` | relacao-de-anulacao-de-arrecadacoes-rj, relacao-de-arrecadacoes-rj |
| `recursoVinculo.recurso.numero` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-de-despesa-extra-rj (+3) |
| `recursoVinculo.valor` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-de-despesa-extra-rj (+3) |
| `retencaoVinculo.id` | relacao-de-pagamentos-da-tesouraria-rj |
| `valor` | relacao-de-anulacao-de-arrecadacoes-rj |

## Dados.contabilidade.v1.responsaveis

Usado em 6 exemplo(s): tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria-quadro-1-debitos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria-quadro-2-creditos

| Campo | Visto em |
|---|---|
| `camposAdicionais.padrao.matricula` | tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria (+2) |
| `nome` | tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria (+2) |
| `registro` | tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-1-debitos, tce-rj-deliberacao-277-modelo-2-quadro-auxiliar-das-disponibilidades-financeiras-quadro-2-creditos, tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria (+2) |

## Dados.contabilidade.v1.retencoes

Usado em 9 exemplo(s): nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-de-despesa-extra-rj, nota-de-pagamento-de-empenho-rj, relacao-de-anulacao-de-pagamento-da-tesouraria-rj, relacao-de-arrecadacoes-rj, relacao-de-pagamentos-da-tesouraria-rj ...

| Campo | Visto em |
|---|---|
| `anulacao.anulacao.data` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.anulacao.exercicio.ano` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.anulacao.motivo` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.anulacao.valor` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.data` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.empenho.credor.nome` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.empenho.despesa.acao.numero` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.empenho.despesa.funcao.numero` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.empenho.despesa.natureza.numero` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.empenho.despesa.organograma.numero` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.empenho.despesa.programa.numero` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.empenho.despesa.subfuncao.numero` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.empenho.exercicio.ano` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.empenho.id` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.empenho.numeroCadastro.numero` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.empenho.recursoVinculo.recurso.numero` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.entidade.id` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.entidade.nome` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.especificacao` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.exercicio.ano` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.id` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.numeroCadastro.numero` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.liquidacao.valor` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `anulacao.numeroCadastro.numero` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `despesaExtra.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia` | relacao-de-pagamentos-da-tesouraria-rj |
| `despesaExtra.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia` | relacao-de-pagamentos-da-tesouraria-rj |
| `despesaExtra.baixa.contaBancariaEntidade.conta.banco.numeroBanco` | relacao-de-pagamentos-da-tesouraria-rj |
| `despesaExtra.baixa.contaBancariaEntidade.conta.digito` | relacao-de-pagamentos-da-tesouraria-rj |
| `despesaExtra.baixa.contaBancariaEntidade.conta.numero` | relacao-de-pagamentos-da-tesouraria-rj |
| `despesaExtra.baixa.data` | relacao-de-pagamentos-da-tesouraria-rj |
| `despesaExtra.baixa.numeroDocumento` | relacao-de-pagamentos-da-tesouraria-rj |
| `despesaExtra.entidade.id` | relacao-de-pagamentos-da-tesouraria-rj |
| `despesaExtra.entidade.nome` | relacao-de-pagamentos-da-tesouraria-rj |
| `despesaExtra.especificacao` | relacao-de-pagamentos-da-tesouraria-rj |
| `despesaExtra.exercicio.ano` | relacao-de-pagamentos-da-tesouraria-rj |
| `despesaExtra.id` | nota-de-pagamento-de-despesa-extra-rj |
| `despesaExtra.numeroCadastro.numero` | relacao-de-pagamentos-da-tesouraria-rj |
| `id` | relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `liquidacao.id` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `pagamento.id` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `pagamento.valorTotalRetencao` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj |
| `retencaoVinculo.credor.nome` | relacao-de-pagamentos-da-tesouraria-rj |
| `retencaoVinculo.id` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj, relacao-de-arrecadacoes-rj, relacao-de-pagamentos-da-tesouraria-rj |
| `retencaoVinculo.lancada` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `retencaoVinculo.retencaoExercicio.exercicio.ano` | relacao-de-anulacao-de-pagamento-da-tesouraria-rj |
| `retencaoVinculo.retencaoExercicio.id` | relacao-de-arrecadacoes-rj |
| `retencaoVinculo.retencaoExercicio.receita.id` | relacao-de-arrecadacoes-rj |
| `retencaoVinculo.retencaoExercicio.receita.natureza.descricao` | relacao-de-arrecadacoes-rj |
| `retencaoVinculo.retencaoExercicio.receita.natureza.numero` | relacao-de-arrecadacoes-rj |
| `retencaoVinculo.retencaoExercicio.receita.organograma.numero` | relacao-de-pagamentos-da-tesouraria-rj |
| `retencaoVinculo.retencaoExercicio.retencao.descricao` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-de-despesa-extra-rj (+1) |
| `retencaoVinculo.retencaoExercicio.retencao.id` | relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `retencaoVinculo.retencaoExercicio.retencao.tipo` | relacao-de-arrecadacoes-rj |
| `retencaoVinculo.valor` | nota-da-ordem-de-pagamento-com-numero-das-liquidacoes, nota-da-ordem-de-pagamento-com-numero-das-liquidacoes-1, nota-da-ordem-de-pagamento-rj, nota-de-pagamento-de-despesa-extra-rj (+5) |

## Dados.contabilidade.v1.retencoesExercicios

Usado em 1 exemplo(s): relacao-de-pagamentos-da-tesouraria-rj

| Campo | Visto em |
|---|---|
| `entidade.id` | relacao-de-pagamentos-da-tesouraria-rj |
| `exercicio.ano` | relacao-de-pagamentos-da-tesouraria-rj |
| `id` | relacao-de-pagamentos-da-tesouraria-rj |
| `retencao.id` | relacao-de-pagamentos-da-tesouraria-rj |

## Dados.contabilidade.v1.saldoBancario

Usado em 4 exemplo(s): 2-geracao-arquivo-para-transparencia, demonstrativo-das-contas-banco-tc-02, razao-analitico-da-conciliacao-bancaria, saldo-das-contas-bancarias

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.conta.agencia.digitoAgencia` | demonstrativo-das-contas-banco-tc-02 |
| `contaBancariaEntidade.conta.agencia.numeroAgencia` | demonstrativo-das-contas-banco-tc-02 |
| `contaBancariaEntidade.conta.banco.nome` | demonstrativo-das-contas-banco-tc-02, saldo-das-contas-bancarias |
| `contaBancariaEntidade.conta.banco.numeroBanco` | demonstrativo-das-contas-banco-tc-02 |
| `contaBancariaEntidade.conta.digito` | demonstrativo-das-contas-banco-tc-02 |
| `contaBancariaEntidade.conta.numero` | demonstrativo-das-contas-banco-tc-02 |
| `contaBancariaEntidade.descricao` | demonstrativo-das-contas-banco-tc-02, saldo-das-contas-bancarias |
| `contaBancariaEntidade.id` | 2-geracao-arquivo-para-transparencia, demonstrativo-das-contas-banco-tc-02, razao-analitico-da-conciliacao-bancaria, saldo-das-contas-bancarias |
| `data.day` | razao-analitico-da-conciliacao-bancaria |
| `data.month` | razao-analitico-da-conciliacao-bancaria |
| `data.year` | razao-analitico-da-conciliacao-bancaria |
| `entidade.id` | 2-geracao-arquivo-para-transparencia, razao-analitico-da-conciliacao-bancaria |
| `entidade.nome` | demonstrativo-das-contas-banco-tc-02 |
| `saldoAnterior` | demonstrativo-das-contas-banco-tc-02, razao-analitico-da-conciliacao-bancaria |
| `saldoAnteriorAplicacao` | 2-geracao-arquivo-para-transparencia, razao-analitico-da-conciliacao-bancaria |
| `saldoAnteriorCorrente` | 2-geracao-arquivo-para-transparencia, razao-analitico-da-conciliacao-bancaria |
| `saldoAtual` | demonstrativo-das-contas-banco-tc-02 |
| `saldoAtualAplicacao` | 2-geracao-arquivo-para-transparencia |
| `saldoAtualCorrente` | 2-geracao-arquivo-para-transparencia |
| `saldoEntrada` | demonstrativo-das-contas-banco-tc-02 |
| `saldoSaida` | demonstrativo-das-contas-banco-tc-02 |

## Dados.contabilidade.v1.subempenhos

Usado em 4 exemplo(s): relacao-de-ordem-bancaria, relacao-de-pagamento-do-tesouraria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj

| Campo | Visto em |
|---|---|
| `empenho.despesa.organograma.numero` | relacao-de-pagamento-do-tesouraria |
| `empenho.despesa.organograma.organogramaPai.numero` | relacao-de-pagamento-do-tesouraria |
| `empenho.exercicio.ano` | relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj |
| `empenho.numero` | relacao-de-ordem-bancaria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj |
| `id` | relacao-de-ordem-bancaria, relacao-de-pagamento-do-tesouraria, relatorio-de-ordens-bancarias-pmr, relatorio-de-ordens-bancarias-rj |

## Dados.contabilidade.v1.telefones

Usado em 1 exemplo(s): nota-de-pagamento-de-empenho-rj

| Campo | Visto em |
|---|---|
| `credor.id` | nota-de-pagamento-de-empenho-rj |
| `numero` | nota-de-pagamento-de-empenho-rj |
| `tipo` | nota-de-pagamento-de-empenho-rj |

## Dados.contabilidade.v1.transferencias

Usado em 5 exemplo(s): nota-de-transferencia-bancaria, nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relacao-de-transferencia-bancaria, relatorio-de-transferencia-bancaria

| Campo | Visto em |
|---|---|
| `baixa.data` | nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relatorio-de-transferencia-bancaria |
| `baixa.numeroDocumento` | relatorio-de-transferencia-bancaria |
| `contaBancariaDestino.conta.agencia.digitoAgencia` | nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relatorio-de-transferencia-bancaria |
| `contaBancariaDestino.conta.agencia.nome` | relatorio-de-transferencia-bancaria |
| `contaBancariaDestino.conta.agencia.numeroAgencia` | nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relatorio-de-transferencia-bancaria |
| `contaBancariaDestino.conta.banco.nome` | nota-de-transferencia-bancaria, nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relatorio-de-transferencia-bancaria |
| `contaBancariaDestino.conta.banco.numeroBanco` | relatorio-de-transferencia-bancaria |
| `contaBancariaDestino.conta.digito` | nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relatorio-de-transferencia-bancaria |
| `contaBancariaDestino.conta.numero` | nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relatorio-de-transferencia-bancaria |
| `contaBancariaDestino.descricao` | nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relatorio-de-transferencia-bancaria |
| `contaBancariaDestino.id` | razao-para-conciliacao-bancaria-rj |
| `contaBancariaOrigem.conta.agencia.digitoAgencia` | nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relatorio-de-transferencia-bancaria |
| `contaBancariaOrigem.conta.agencia.nome` | relatorio-de-transferencia-bancaria |
| `contaBancariaOrigem.conta.agencia.numeroAgencia` | nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relatorio-de-transferencia-bancaria |
| `contaBancariaOrigem.conta.banco.nome` | nota-de-transferencia-bancaria, nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relatorio-de-transferencia-bancaria |
| `contaBancariaOrigem.conta.banco.numeroBanco` | relatorio-de-transferencia-bancaria |
| `contaBancariaOrigem.conta.digito` | nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relatorio-de-transferencia-bancaria |
| `contaBancariaOrigem.conta.numero` | nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relatorio-de-transferencia-bancaria |
| `contaBancariaOrigem.descricao` | nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relatorio-de-transferencia-bancaria |
| `contaBancariaOrigem.id` | razao-para-conciliacao-bancaria-rj |
| `data` | nota-de-transferencia-bancaria, razao-para-conciliacao-bancaria-rj, relacao-de-transferencia-bancaria, relatorio-de-transferencia-bancaria |
| `dataVencimento` | relacao-de-transferencia-bancaria |
| `entidade.cnpj` | nota-de-transferencia-bancaria |
| `entidade.id` | nota-de-transferencia-bancaria, nota-de-transferencia-rj, relatorio-de-transferencia-bancaria |
| `entidade.nome` | relatorio-de-transferencia-bancaria |
| `exercicio.ano` | nota-de-transferencia-bancaria, nota-de-transferencia-rj, relatorio-de-transferencia-bancaria |
| `finalidade` | nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relacao-de-transferencia-bancaria, relatorio-de-transferencia-bancaria |
| `id` | relacao-de-transferencia-bancaria, relatorio-de-transferencia-bancaria |
| `numeroCadastro.numero` | nota-de-transferencia-bancaria |
| `recurso.descricao` | nota-de-transferencia-bancaria, nota-de-transferencia-rj, relatorio-de-transferencia-bancaria |
| `recurso.id` | nota-de-transferencia-bancaria |
| `recurso.numero` | nota-de-transferencia-bancaria, nota-de-transferencia-rj, relatorio-de-transferencia-bancaria |
| `situacao` | relacao-de-transferencia-bancaria, relatorio-de-transferencia-bancaria |
| `tipoContaDestino` | nota-de-transferencia-rj, relacao-de-transferencia-bancaria, relatorio-de-transferencia-bancaria |
| `tipoContaOrigem` | nota-de-transferencia-rj, relacao-de-transferencia-bancaria, relatorio-de-transferencia-bancaria |
| `valor` | nota-de-transferencia-bancaria, nota-de-transferencia-rj, razao-para-conciliacao-bancaria-rj, relacao-de-transferencia-bancaria (+1) |

## Dados.contabilidade.v1.transparencia

Usado em 3 exemplo(s): 1-enviar-dados-para-o-transparencia-fly, 2-geracao-arquivo-para-transparencia, 3-servico-transparencia

| Campo | Visto em |
|---|---|
| `dataInicial` | 1-enviar-dados-para-o-transparencia-fly, 2-geracao-arquivo-para-transparencia, 3-servico-transparencia |
| `entidadeId` | 1-enviar-dados-para-o-transparencia-fly, 3-servico-transparencia |

## Dados.contabilidade.v1.vencimentos

Usado em 2 exemplo(s): iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado

| Campo | Visto em |
|---|---|
| `liquidacao.numeroCadastro.numero` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |
| `vencimento.data` | iemr-ordem-cronologica-de-empenhos-a-pagar-descontinuado, relatorio-de-ordem-cronologica-de-empenhos-a-pagar-descontinuado |

## Dados.contabilidade.v1.vinculoContaContabil

Usado em 1 exemplo(s): tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria

| Campo | Visto em |
|---|---|
| `mascara` | tce-rj-deliberacao-277-modelo-21-conciliacao-bancaria |

## Dados.tesouraria.v1.movimentacoes

Usado em 2 exemplo(s): razao-analitico-da-conciliacao-bancaria, situacao-da-conciliacao-bancaria

| Campo | Visto em |
|---|---|
| `contaBancariaEntidade.conta.banco.nome` | razao-analitico-da-conciliacao-bancaria |
| `contaBancariaEntidade.conta.banco.numeroBanco` | razao-analitico-da-conciliacao-bancaria |
| `contaBancariaEntidade.conta.digito` | razao-analitico-da-conciliacao-bancaria |
| `contaBancariaEntidade.conta.id` | razao-analitico-da-conciliacao-bancaria |
| `contaBancariaEntidade.conta.numero` | razao-analitico-da-conciliacao-bancaria |
| `contaBancariaEntidade.descricao` | razao-analitico-da-conciliacao-bancaria |
| `contaBancariaEntidade.id` | razao-analitico-da-conciliacao-bancaria, situacao-da-conciliacao-bancaria |
| `data` | situacao-da-conciliacao-bancaria |
| `entidade.id` | situacao-da-conciliacao-bancaria |
| `tipoAplicacaoExercicio.tipoAplicacao.descricao` | razao-analitico-da-conciliacao-bancaria |
| `tipoAplicacaoExercicio.tipoAplicacao.id` | razao-analitico-da-conciliacao-bancaria |

