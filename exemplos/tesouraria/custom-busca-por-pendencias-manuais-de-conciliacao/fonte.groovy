esquema = [
  contaBancaria: Esquema.caracter,
  tipoConta: Esquema.caracter,
  periodo: Esquema.caracter,
  periodoOrdenacao: Esquema.data,
  dataConclusao: Esquema.caracter,
  valorPendencia: Esquema.numero,
  dataPendencia: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

//parametros
p_dataInicial = parametros.p_dataInicial.valor.formatar("yyyy-MM-dd")
p_dataFinal = parametros.p_dataFinal.valor.formatar("yyyy-MM-dd")
p_entidade = parametros.p_entidade.selecionado.valor

fonteCBP = Dados.contabilidade.v1.conciliacoesBancariasPendencias;
camposCBP = "valor, data, tipoMovimentoOrigem, conciliacaoBancaria(dataInicial, dataFinal, tipoConta, dataFechamento, contaBancariaEntidade(conta(numero, digito, banco(nome, numeroBanco), agencia(numeroAgencia, digitoAgencia)), descricao, contaPoupanca, contaCorrente, contaSalario), tipoAplicacaoExercicio.tipoAplicacao.descricao)"
criterioCBP = "entidade.id = $p_entidade and data >= $p_dataInicial and data <= $p_dataFinal and tipoMovimentoOrigem is null"
dadosCBP = fonteCBP.busca(campos:camposCBP, criterio:criterioCBP)

percorrer (dadosCBP) { icbp ->
  contaBancaria = icbp.conciliacaoBancaria.contaBancariaEntidade.conta.banco.nome
  contaBancaria += " $icbp.conciliacaoBancaria.contaBancariaEntidade.conta.agencia.numeroAgencia"
  contaBancaria += (icbp.conciliacaoBancaria.contaBancariaEntidade.conta.agencia.digitoAgencia ? "-$icbp.conciliacaoBancaria.contaBancariaEntidade.conta.agencia.digitoAgencia" : "")
  contaBancaria += " $icbp.conciliacaoBancaria.contaBancariaEntidade.conta.numero"
  contaBancaria += "-$icbp.conciliacaoBancaria.contaBancariaEntidade.conta.digito"
  contaBancaria += " - $icbp.conciliacaoBancaria.contaBancariaEntidade.descricao"
  contaBancaria += " $icbp.conciliacaoBancaria.tipoAplicacaoExercicio.tipoAplicacao.descricao ("
  contaBancaria += [
    (icbp.conciliacaoBancaria.contaBancariaEntidade.contaPoupanca ? "Aplicação" : ""),
    (icbp.conciliacaoBancaria.contaBancariaEntidade.contaCorrente ? "Corrente" : ""),
    (icbp.conciliacaoBancaria.contaBancariaEntidade.contaSalario ? "Salário" : "")
  ].findAll{it}.join(", ") + ")"
  
  imprimir "contaBancaria: $contaBancaria"
  
  fonte.inserirLinha(
    contaBancaria: contaBancaria,
    tipoConta: icbp.conciliacaoBancaria.$tipoConta.descricao,
    periodo: icbp.conciliacaoBancaria.dataInicial.formatar("dd/MM/yyyy")+" até "+icbp.conciliacaoBancaria.dataFinal.formatar("dd/MM/yyyy"),
    periodoOrdenacao: icbp.conciliacaoBancaria.dataInicial,
    dataConclusao: icbp.conciliacaoBancaria.dataFechamento.formatar("dd/MM/yyyy"),
    valorPendencia: icbp.valor,
    dataPendencia: icbp.data.formatar("dd/MM/yyyy")
  )
}

retornar fonte