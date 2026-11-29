exercicio = parametros.exercicio.valor;
entidade = parametros.entidade.selecionado.valor;
/*
exercicio = 2020;
entidade = 134; //prefeitura
//entidade = 3076; //fundo
*/



mapaDisponibilidade = [:]

//imprimir "ATIVO FINANCEIRO POR FONTE"
fonteBancaria = Dados.contabilidade.v1.saldoBancario.recurso;
filtroBancaria = "entidadeId = $entidade"
camposBancaria = "saldoAtual, recurso(numero), contaBancariaEntidade(conta(numero, agencia(numeroAgencia),banco.numeroBanco))"
dadosBancaria = fonteBancaria.busca(criterio: filtroBancaria,campos: camposBancaria,parametros:["dataInicial":"$exercicio-01-01","dataFinal":"$exercicio-12-31"])
percorrer (dadosBancaria) { b ->
  chave = b.recurso.numero
  se (mapaDisponibilidade[chave]){
    mapaDisponibilidade[chave].saldo += b.saldoAtual
  }senao{
    mapaDisponibilidade[chave] = [saldo: b.saldoAtual]
  }
}

//imprimir "PASSIVO FINANCEIRO POR FONTE (EMPENHOS)"
fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
filtroMovimentacaoContabilEmpenho = "exercicio.ano = $exercicio and entidade.id = $entidade"
camposMovimentacaoContabilEmpenho = "exercicio.ano, empenho.numeroCadastro.numero, empenho.exercicio.ano, naturezaDespesaEmpenho(numero), empenho.recursoVinculo.recurso.numero, empenho.credor(credorFisica.pessoaFisica.cpf,credorJuridica.pessoaJuridica.cnpj), tipoRegistro, valorEmpenhadoBruto, valorEmpenhadoAnulado, valorEmLiquidadoBruto, valorEmLiquidadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado, valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorInscritoRestosPagarProcessados, valorCanceladoRestosPagarNaoProcessados, valorCanceladoRestosPagarNaoProcessadosEmLiquidacao, valorCanceladoRestosPagarProcessados, valorPagoRestosPagarNaoProcessados, valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados"
dadosMovimentacaoContabilEmpenho = fonteMovimentacaoContabilEmpenho.busca(criterio: filtroMovimentacaoContabilEmpenho,campos: camposMovimentacaoContabilEmpenho)
mapaEmpenhos = [:]
percorrer (dadosMovimentacaoContabilEmpenho) { e ->
  empenho = e.empenho.numeroCadastro.numero + "/" + e.empenho.exercicio.ano
  natureza = e.naturezaDespesaEmpenho.numero;
  recurso = e.empenho.recursoVinculo.recurso.numero;
  credor = e.empenho.credor?.credorFisica?.pessoaFisica?.cpf?:e.empenho.credor?.credorJuridica?.pessoaJuridica?.cnpj?:"Não Informado";
  valorEmpenhado = 0;
  valorLiquidado = 0;
  valorPago = 0;
  
  valorEmpenhado += e.valorEmpenhadoBruto;
  valorEmpenhado -= e.valorEmpenhadoAnulado;
  //valorEmpenhado += e.valorEmLiquidadoBruto;
  //valorEmpenhado += e.valorEmLiquidadoAnulado;
  valorLiquidado += e.valorLiquidadoBruto;
  valorLiquidado -= e.valorLiquidadoAnulado;
  
  valorEmpenhado += e.valorInscritoRestosPagarNaoProcessados;
  valorEmpenhado += e.valorInscritoRestosPagarNaoProcessadosEmLiquidacao;
  valorEmpenhado += e.valorInscritoRestosPagarProcessados;
  valorLiquidado += e.valorInscritoRestosPagarProcessados;
  valorEmpenhado -= e.valorCanceladoRestosPagarNaoProcessados;
  valorEmpenhado -= e.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao;
  valorEmpenhado -= e.valorCanceladoRestosPagarProcessados;
  valorLiquidado -= e.valorCanceladoRestosPagarProcessados;
  valorPago += e.valorBaixadoBruto;
  valorPago -= e.valorBaixadoAnulado;
  valorPago += e.valorRetidoBruto;
  valorPago -= e.valorRetidoAnulado;
  valorPago += e.valorPagoRestosPagarNaoProcessados;
  valorPago -= e.valorPagoAnuladoRestosPagarNaoProcessados;
  valorPago += e.valorPagoRestosPagarProcessados;
  valorPago -= e.valorPagoAnuladoRestosPagarProcessados;
  se (e.exercicio.ano > e.empenho.exercicio.ano){
    valorPago -= e.valorRetidoBruto + e.valorRetidoAnulado;
  }
  
  //imprimir itemMovimentacaoContabilEmpenho
  se (mapaEmpenhos[empenho]){
    mapaEmpenhos[empenho].empenhado += valorEmpenhado;
    mapaEmpenhos[empenho].liquidado += valorLiquidado;
    mapaEmpenhos[empenho].pago += valorPago;
  }senao{
    mapaEmpenhos[empenho] = [
      natureza: natureza,
      recurso: recurso,
      credor: credor,
      empenhado: valorEmpenhado,
      liquidado: valorLiquidado,
      pago: valorPago
    ]
  }
}
mapaEmpenhos.each{k,v ->
  imprimir "$k -> $v"
  chave = v.recurso
  comprometidoPorEmpenho = v.empenhado - v.pago
  se (mapaDisponibilidade[chave]){
    mapaDisponibilidade[chave].saldo -= comprometidoPorEmpenho
  }senao{
    mapaDisponibilidade[chave] = [saldo: -comprometidoPorEmpenho]
  }
}

//imprimir "PASSIVO FINANCEIRO POR FONTE (DEPÓSITOS)"
exercicioImplantacao = 0;
fonteRecursosSaldosIniciaisExtras = Dados.contabilidade.v1.recursosSaldosIniciaisExtras;
filtroRecursosSaldosIniciaisExtras = "saldoInicialExtra.entidade.id = $entidade and saldoInicialExtra.exercicio.ano <= $exercicio"
dadosRecursosSaldosIniciaisExtras = fonteRecursosSaldosIniciaisExtras.busca(criterio: filtroRecursosSaldosIniciaisExtras,campos: "recursoVinculo(recurso(numero),valor,tipoPositivoNegativo), saldoInicialExtra(exercicio.ano, retencao(descricao), receitaExtra(descricao))",ordenacao:"saldoInicialExtra.exercicio.ano asc")
percorrer (dadosRecursosSaldosIniciaisExtras) { e ->
  se (exercicioImplantacao == 0){
    exercicioImplantacao = e.saldoInicialExtra.exercicio.ano
  }
  chave = e.recursoVinculo.recurso.numero
  comprometidoAnterior = e.recursoVinculo.tipoPositivoNegativo=="POSITIVO"?e.recursoVinculo.valor:-e.recursoVinculo.valor
  se (mapaDisponibilidade[chave]){
    mapaDisponibilidade[chave].saldo -= comprometidoAnterior
  }senao{
    mapaDisponibilidade[chave] = [saldo: -comprometidoAnterior]
  } 
}

fonteBalanceteMensalRecurso = Dados.contabilidade.v1.balanceteMensalRecurso;
filtroBalanceteMensalRecurso = "exercicio.ano >= $exercicioImplantacao and exercicio.ano <= $exercicio and entidade.id = $entidade and (receitaExtraExercicio.id is not null and receitaExtra.tipo not in ('TRANSFERENCIA_FINANCEIRA','TRANSFERENCIA_DUODECIMO') or retencaoExercicio.id is not null)"
dadosBalanceteMensalRecurso = fonteBalanceteMensalRecurso.busca(criterio: filtroBalanceteMensalRecurso,campos: "recurso.numero,receitaExtraExercicio(receitaExtra(descricao,tipo), id), retencaoExercicio(retencao(descricao), id), valorArrecadacaoExtraorcamentaria, valorRetidoEmpenho, valorRetidoDespesaExtra, valorBaixadoDespesaExtra, valorAjusteRecurso, valorArrecadacaoOrcamentaria, valorDevolucaoReceita, valorEmpenhadoLiquidar, valorLiquidadoPagar, valorBaixadoEmpenho, valorDespesaExtra, valorTransferenciaBancaria, valorAplicacaoBancaria, valorResgateAplicacaoBancaria, valorDepositoBancario, valorSaqueBancario, valorAjusteBancario")
mapaBalancete = [:]
percorrer (dadosBalanceteMensalRecurso) { b ->
  se (b.retencaoExercicio?.id?:0 != 0){
    chave = b.retencaoExercicio.retencao.descricao
  } senao {
    chave = b.receitaExtraExercicio.receitaExtra.descricao
  }
  chave = b.recurso.numero;
  se (mapaBalancete[chave]){
    mapaBalancete[chave].valorArrecadacaoExtraorcamentaria += b.valorArrecadacaoExtraorcamentaria;
    mapaBalancete[chave].valorRetidoEmpenho += b.valorRetidoEmpenho;
    mapaBalancete[chave].valorRetidoDespesaExtra += b.valorRetidoDespesaExtra;
    mapaBalancete[chave].valorBaixadoDespesaExtra += b.valorBaixadoDespesaExtra;
    mapaBalancete[chave].valorAjusteRecurso += b.valorAjusteRecurso;
    mapaBalancete[chave].valorArrecadacaoOrcamentaria += b.valorArrecadacaoOrcamentaria;
    mapaBalancete[chave].valorDevolucaoReceita += b.valorDevolucaoReceita;
    mapaBalancete[chave].valorEmpenhadoLiquidar += b.valorEmpenhadoLiquidar;
    mapaBalancete[chave].valorLiquidadoPagar += b.valorLiquidadoPagar;
    mapaBalancete[chave].valorBaixadoEmpenho += b.valorBaixadoEmpenho;
    mapaBalancete[chave].valorDespesaExtra += b.valorDespesaExtra;
    mapaBalancete[chave].valorTransferenciaBancaria += b.valorTransferenciaBancaria;
    mapaBalancete[chave].valorAplicacaoBancaria += b.valorAplicacaoBancaria;
    mapaBalancete[chave].valorResgateAplicacaoBancaria += b.valorResgateAplicacaoBancaria;
    mapaBalancete[chave].valorDepositoBancario += b.valorDepositoBancario;
    mapaBalancete[chave].valorSaqueBancario += b.valorSaqueBancario;
    mapaBalancete[chave].valorAjusteBancario += b.valorAjusteBancario;
  }senao{
    mapaBalancete[chave] = [
      valorArrecadacaoExtraorcamentaria: b.valorArrecadacaoExtraorcamentaria,
      valorRetidoEmpenho: b.valorRetidoEmpenho,
      valorRetidoDespesaExtra: b.valorRetidoDespesaExtra,
      valorBaixadoDespesaExtra: b.valorBaixadoDespesaExtra,
      valorAjusteRecurso: b.valorAjusteRecurso,
      valorArrecadacaoOrcamentaria: b.valorArrecadacaoOrcamentaria,
      valorDevolucaoReceita: b.valorDevolucaoReceita,
      valorEmpenhadoLiquidar: b.valorEmpenhadoLiquidar,
      valorLiquidadoPagar: b.valorLiquidadoPagar,
      valorBaixadoEmpenho: b.valorBaixadoEmpenho,
      valorDespesaExtra: b.valorDespesaExtra,
      valorTransferenciaBancaria: b.valorTransferenciaBancaria,
      valorAplicacaoBancaria: b.valorAplicacaoBancaria,
      valorResgateAplicacaoBancaria: b.valorResgateAplicacaoBancaria,
      valorDepositoBancario: b.valorDepositoBancario,
      valorSaqueBancario: b.valorSaqueBancario,
      valorAjusteBancario: b.valorAjusteBancario
    ]
  }
}
//imprimir "mapaBalancete"
mapaBalancete.each{k,v->
  //imprimir "$k -> $v"
  chave = k
  comprometidoDepositos = v.valorArrecadacaoExtraorcamentaria + v.valorRetidoEmpenho + v.valorRetidoDespesaExtra + v.valorDespesaExtra
  se (mapaDisponibilidade[chave]){
    mapaDisponibilidade[chave].saldo -= comprometidoDepositos
  }senao{
    mapaDisponibilidade[chave] = [saldo: -comprometidoDepositos]
  } 
}
/*
imprimir "DISPONIBILIDADE"
total = 0
mapaDisponibilidade.each{k,v ->
  se (v.saldo != 0){
    imprimir "$k -> $v"
  }
  total += v.saldo
}
imprimir "Total: $total"*/



//CONTAS BALANCETE DINAMICO
camposPlanoContas = "configuracao.id"
criterioPlanoContas = "exercicio.ano = $exercicio and entidade.id = $entidade"
idPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(campos: camposPlanoContas, criterio: criterioPlanoContas,  primeiro: true)?.configuracao?.id?:null

mapaBalanceteContas = [:]
dataIniBalancete = Datas.data(exercicio, 1, 1).formatar('yyyy-MM-dd')
dataFimBalancete = Datas.data(exercicio, 12, 31).formatar('yyyy-MM-dd')

camposBalancete = "saldoAnterior, saldoAtual, totalDebito, totalCredito, conta(mascara, mascaraFormatada, descricao), contasCorrentes(contaCorrente(descricao, componentes(valor)), saldoAnterior, totalCredito, totalDebito, saldoAtual)"
criteriosBalancete = "conta.mascara like '82111%'"
fonteBalanceteDinamicoContaCorrente = Dados.contabilidade.v1.balanceteDinamicoContaCorrente;
dadosBalanceteDinamicoContaCorrente = fonteBalanceteDinamicoContaCorrente.busca(campos: camposBalancete,criterio: criteriosBalancete, parametros:["exercicio":exercicio,"entidadeId":entidade,"configuracaoPlanoContasId":idPlanoContas,"dataInicial":dataIniBalancete,"dataFinal":dataFimBalancete])
percorrer (dadosBalanceteDinamicoContaCorrente) { balancete ->
  
  percorrer(balancete.contasCorrentes){ contas ->
  	
    se(contas.contaCorrente.descricao == 'Destinação de recurso'){
      recursoContas = contas.contaCorrente.componentes.valor[0]
      saldoContas = contas.saldoAtual
      
      //imprimir "saldoAnt: $contas.saldoAnterior - deb: $contas.totalDebito - cred: $contas.totalCredito - saldoAtual: $contas.saldoAtual"
      chave = recursoContas
      se (mapaBalanceteContas[chave]){
         mapaBalanceteContas[chave].saldo -= saldoContas
      }senao{
      mapaBalanceteContas[chave] = [
        saldo: -saldoContas    
        ]
      }
    }
  }

}
/*
imprimir "CONTAS BALANCETE DINAMICO"
mapaBalanceteContas.each{k, v ->
  imprimir "$k, $v"
}*/

mapaDisponibilidadeJoinBalancete = [:]

mapaDisponibilidade.each{k,v ->
  se (v.saldo != 0){
    chave = k
    se (!mapaDisponibilidadeJoinBalancete[chave]){
      mapaDisponibilidadeJoinBalancete[chave] = [chave: chave]
    }
  }
}

mapaBalanceteContas.each{k,v ->
  se (v.saldo != 0){
    chave = k
    se (!mapaDisponibilidadeJoinBalancete[chave]){
      mapaDisponibilidadeJoinBalancete[chave] = [chave: chave]
    }
  }
}
imprimir "RECURSO -> DISPONIBILIDADE x CONTAS BALANCETE"
imprimir '----------------------------------------------------------------'

totalDispo = 0
totalBalancete = 0
/*mapaDisponibilidade.each{k,v ->
  
  saldoDisponivel = 0
  saldoBalancete = 0
  se (v.saldo != 0){
    //saldoBalancete = Math.abs(mapaBalanceteContas[k].saldo)
    saldoBalancete = mapaBalanceteContas[k].saldo
    saldoDisponivel = v.saldo
    imprimir "RECURSO: $k ->  $saldoDisponivel	x	$saldoBalancete" + (saldoBalancete != saldoDisponivel?" * DIVERGÊNCIA":"")
    
  }
  totalDispo += saldoDisponivel
  totalBalancete += saldoBalancete
  
}*/
mapaDisponibilidadeJoinBalancete.each{k,v ->
  
  saldoDisponivel = mapaDisponibilidade[k]?.saldo?:0
  saldoBalancete = mapaBalanceteContas[k]?.saldo?:0

  imprimir "RECURSO: $k ->   $saldoDisponivel	x	$saldoBalancete" + (saldoBalancete != saldoDisponivel?" -> (DIVERGÊNCIA)":"")
    
  totalDispo += saldoDisponivel
  totalBalancete += saldoBalancete
  
}
imprimir '----------------------------------------------------------------'
imprimir "Total Disponível: $totalDispo x Total Balancete: $totalBalancete"

