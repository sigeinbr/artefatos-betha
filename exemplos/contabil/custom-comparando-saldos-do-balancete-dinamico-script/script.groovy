p_entidade = parametros.p_entidade.selecionado.valor
p_exercicio = parametros.p_exercicio.valor

//saldo final do ano anterior
fonteBD = Dados.contabilidade.v1.balanceteDinamico;
configPlanoContas_ant = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id = $p_entidade and exercicio.ano = ${p_exercicio - 1}", campos: "configuracao.id", primeiro: true).configuracao?.id?:0;
parametrosBD = [
  exercicio:p_exercicio - 1,
  entidadeId:p_entidade,
  configuracaoPlanoContasId:configPlanoContas_ant,
  dataInicial:"${p_exercicio - 1}-01-01",
  dataFinal:"${p_exercicio - 1}-12-31"
]
dadosDB_ant = fonteBD.busca(campos:"saldoAtual, conta(mascara)", parametros:parametrosBD)

//saldo inicial do ano posterior
fonteBD = Dados.contabilidade.v1.balanceteDinamico;
configPlanoContas_atual = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id = $p_entidade and exercicio.ano = $p_exercicio", campos: "configuracao.id", primeiro: true).configuracao?.id?:0;
parametrosBD = [
  exercicio:p_exercicio,
  entidadeId:p_entidade,
  configuracaoPlanoContasId:configPlanoContas_atual,
  dataInicial:"$p_exercicio-01-01",
  dataFinal:"$p_exercicio-12-31"
]

dadosDB_atual = fonteBD.busca(campos:"saldoAnterior, conta(mascara)", parametros:parametrosBD)
dadosDB_atual.each{v ->
  u = dadosDB_ant.find{it.conta.mascara == v.conta.mascara}
  
  se(u != null && u.saldoAtual != v.saldoAnterior){
    imprimir "$u.conta.mascara ==> 31/12/${p_exercicio - 1} = $u.saldoAtual // 01/01/${p_exercicio} = $v.saldoAnterior"
  }
}