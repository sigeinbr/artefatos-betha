//Recursos diferentes entre empenhos e Pagamentos
dataInicial = parametros.dataInicial?.valor?.format('yyyy-MM-dd')
dataFinal   = parametros.dataFinal?.valor?.format('yyyy-MM-dd')
dif = false
//Busca os Pagamentos conforme a data de Pagamento
campos = "pagamento(entidade(id,nome),empenho(numeroCadastro(numero), recursoVinculo(valor, recurso(id, numero, descricao, tipo, nivel, recursoSuperavitFinanceiroAutomatico, superavitFinanceiro, marcadores)), valor), data, numeroCadastro(numero)), recursoVinculo(recurso(numero, descricao), valor)"
criterio = "pagamento.data >= $dataInicial and pagamento.data <= $dataFinal"
imprimir "*** OS PAGAMENTOS ABAIXO ESTÃO COM RECURSO DIFERENTE DO EMPENHO  ***"
imprimir "ENTIDADE || Nº Pagamento || Recurso Pagamento|| Nº Empenho || Recurso Empenho"
Dados.contabilidade.v1.recursos.pagamentos.busca(campos: campos,criterio: criterio, ordenacao: "pagamento.entidade.id asc,pagamento.data asc" ).each{
  if(it.recursoVinculo.recurso.numero != it.pagamento.empenho.recursoVinculo.recurso.numero){
    dif = true
    imprimir "$it.pagamento.entidade.nome || $it.pagamento.numeroCadastro.numero || $it.recursoVinculo.recurso.numero || $it.pagamento.empenho.numeroCadastro.numero || $it.pagamento.empenho.recursoVinculo.recurso.numero"  
  }
}
if(!dif){imprimir "*** OS PAGAMENTOS COMPREENDIDOS NESTAS DATAS ESTÃO COM RECURSOS SEMELHANTES AO EMPENHO ***"}

difDespx = false
//DE >> 541646
imprimir "***********************************************************************"
imprimir "*** AS BAIXAS DAS DEs ABAIXO ESTÃO COM RECURSO DIFERENTE DA ORIGEM  ***"
imprimir "ENTIDADE || Nº Despesa Extra || Recurso Origem || Recurso Baixa"
camposBaixaDespEx = "despesaExtra(id,entidade(id,nome),baixa(data, numeroDocumento), numeroCadastro(numero), data, valor, especificacao), recursoVinculo(recurso(numero, descricao), valor)"
criterioBaixaDespEx = "despesaExtra.baixa.data >= $dataInicial and despesaExtra.baixa.data <= $dataFinal"
ordenacaoBaixaDespEx = "despesaExtra.entidade.id asc, despesaExtra.numeroCadastro.numero asc"
Dados.contabilidade.v1.recursos.despesasExtras.busca(campos:camposBaixaDespEx,criterio:criterioBaixaDespEx, ordenacao:ordenacaoBaixaDespEx).each{bxdespx->
  recBaixa = bxdespx.recursoVinculo.recurso.numero
  idDespex = bxdespx.despesaExtra.id
  
  camposDespEx = "classificacaoDespesaExtra(despesaExtra(id, numeroCadastro(numero))), recursoVinculo(recurso(descricao, numero), valor), pagamentoOrigem(empenho(numeroCadastro(numero), recursoVinculoDetalhamento(recurso(numero, descricao)), data, valor))"
  criterioDespEx = "classificacaoDespesaExtra.despesaExtra.id = $idDespex"
  ordenacaoDespEx = "classificacaoDespesaExtra.despesaExtra.id asc"
  Dados.contabilidade.v1.origensClassificacoesDespesasExtras.busca(campos:camposDespEx,criterio:criterioDespEx, ordenacao:ordenacaoDespEx).each{despx->
    if(recBaixa != despx.recursoVinculo.recurso.numero){
      difDespx = true
      imprimir "$bxdespx.despesaExtra.entidade.nome || $bxdespx.despesaExtra.numeroCadastro.numero || $despx.recursoVinculo.recurso.numero || $bxdespx.recursoVinculo.recurso.numero"
    }
  }
}
if(!difDespx){imprimir "*** AS BAIXAS DAS DEs COMPREENDIDOS NESTAS DATAS ESTÃO COM RECURSOS SEMELHANTES AOS DE ORIGEM ***"}