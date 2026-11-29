script = importar "vdc.script"
numeros = importar "vdc.numeros"
utilitarios = importar "sigein_util_contabil"

params = script.resolver(parametros)
inconsistencias = []

//1º PARTE: CONSULTA DE CONTAS CONTÁBEIS
listaContasContabeis = []

fonteV = Dados.contabilidade.v1.contasBancarias.vigencias;
camposV = "contaBancariaEntidade(id, contaCorrente, conta(numero, banco.numeroBanco, agencia.numeroAgencia))"
criterioV = "entidade.id = $params.entidadeId and dataInicial <= $params.dataFinal and (dataFinal is null or dataFinal >= $params.dataInicial)"
dadosV = fonteV.busca(campos:camposV, criterio:criterioV)
dadosV = dadosV.findAll{it.contaBancariaEntidade.contaCorrente?:false}

percorrer(dadosV){ iv ->
  contaContabil = utilitarios.getContaContabil(params.entidadeId, parametros.dataInicial.valor.ano, "", iv.contaBancariaEntidade.id, 0, "").contaContabil?:""
  contaContabil = contaContabil != "" ? (contaContabil + "0000000000000000000").take(19) : ""
  
  se(contaContabil?:false){
    listaContasContabeis << [
      banco: iv.contaBancariaEntidade.conta.banco.numeroBanco,
      agencia: iv.contaBancariaEntidade.conta.agencia.numeroAgencia,
      conta: iv.contaBancariaEntidade.conta.numero,
      tipo: "Conta Corrente",
      mascara: contaContabil
    ]
  }
}

fonteVTA = Dados.contabilidade.v1.contasBancarias.vigenciasTipoAplicacao;
camposVTA = "contaBancariaEntidade(id, contaPoupanca, conta(numero, banco.numeroBanco, agencia.numeroAgencia)), tipoAplicacao(id, descricao)"
criterioVTA = "entidade.id = $params.entidadeId and dataInicial <= $params.dataFinal and (dataFinal is null or dataFinal >= $params.dataInicial)"
dadosVTA = fonteVTA.busca(campos:camposVTA, criterio:criterioVTA)

percorrer(dadosVTA){ ivta ->
  contaContabil = utilitarios.getContaContabil(params.entidadeId, parametros.dataInicial.valor.ano, "POUPANCA", ivta.contaBancariaEntidade.id, ivta.tipoAplicacao.id, "").contaContabil?:""
  contaContabil = contaContabil != "" ? (contaContabil + "0000000000000000000").take(19) : ""
  
  se(contaContabil?:false){
    listaContasContabeis << [
      banco: ivta.contaBancariaEntidade.conta.banco.numeroBanco,
      agencia: ivta.contaBancariaEntidade.conta.agencia.numeroAgencia,
      conta: ivta.contaBancariaEntidade.conta.numero,
      tipo: ivta.tipoAplicacao.descricao,
      mascara: contaContabil
    ]
  }
}

listaContasContabeis = listaContasContabeis.unique()
//ENCERRA 1º PARTE

//2º PARTE: CONSULTA SALDOS CONTÁBEIS
fonteBDCC = Dados.contabilidade.v1.balanceteDinamicoContaCorrente;
camposBDCC = "conta(mascara), saldoAnterior, saldoAtual, totalDebito, totalCredito"
filtroBDCC = "lote = 'PCASP' and componentes.valor = 'F' and (conta.mascara like '1111102%' or conta.mascara like '1111106%' or conta.mascara like '1111119%' or conta.mascara like '1111130%' or conta.mascara like '111115%' or conta.mascara like '1112%' or conta.mascara like '1113%' or conta.mascara like '114%' or conta.mascara like '1213%')"
paramsBDCC = [
  "exercicio": params.exercicio,
  "entidadeId": params.entidadeId,
  "configuracaoPlanoContasId":params.planoContasId,
  "dataInicial": params.dataInicial,
  "dataFinal": params.dataFinal
]
dadosBDCC = fonteBDCC.busca(criterio:filtroBDCC, campos:camposBDCC, parametros:paramsBDCC)

mapaSaldoContabil = [:]
totalContab1 = 0
totalContab2 = 0
percorrer(dadosBDCC) { ibdcc ->
  chave = ibdcc.conta.mascara
  se(!mapaSaldoContabil[chave]){
    totalContab1 += ibdcc.saldoAtual
  }senao{
    totalContab2 += ibdcc.saldoAtual
  }
  se(!mapaSaldoContabil[chave]){
    mapaSaldoContabil[chave] = [
      saldoContabil: ibdcc.saldoAtual
    ]
  }senao{
    mapaSaldoContabil[chave].saldoContabil += ibdcc.saldoAtual
  }
}
// ENCERRA 2º PARTE

//Inserção nova
//3º PARTE: CONSULTA SALDO MOVIMENTADOS CONTAS DE APLICAÇÃO e CORRENTE
fonteTA = Dados.contabilidade.v1.saldosDisponibilidadeRecursos;
camposTA = "entidade(nome,id),recurso(numero,tipo),contaBancariaEntidade(conta(numero, digito, agencia(numeroAgencia, digitoAgencia), banco(numeroBanco)), descricao), tipoAplicacaoExercicio.tipoAplicacao(descricao), saldoAnterior, saldoEntrada, saldoSaida, saldoAtual"
filtroTA = "entidade.id =  ${params.entidadeId}  and (tipoConta = 'CORRENTE' or tipoConta = 'POUPANCA')"
dadosTA = fonteTA.busca(campos:camposTA, criterio:filtroTA, parametros:["dataInicial":params.dataInicial,"dataFinal":params.dataFinal])

mapaSaldoFisico =  [:]
totalAp1 = 0
totalAp2 = 0
percorrer(dadosTA) { ita ->
  chave = [
    banco: ita.contaBancariaEntidade.conta.banco.numeroBanco,
    agencia: ita.contaBancariaEntidade.conta.agencia.numeroAgencia,
    conta: ita.contaBancariaEntidade.conta.numero,
    tipo: ita?.tipoAplicacaoExercicio?.tipoAplicacao?.descricao?:'Conta Corrente'
    //recurso: ita.recurso.numero
  ]
  se(!mapaSaldoFisico[chave]){totalAp1 += ita.saldoAtual}senao{totalAp2 += ita.saldoAtual}
  se(!mapaSaldoFisico[chave]){
    mapaSaldoFisico[chave] = [saldoFisico : ita.saldoAtual]
    // recurso: ita.recurso.numero 
  }senao {
    mapaSaldoFisico[chave].saldoFisico += ita.saldoAtual 
  }
}

imprimir "mapaSaldoFisico: ${JSON.escrever(mapaSaldoFisico)}"
imprimir "listaContasContabeis: ${JSON.escrever(listaContasContabeis)}"
10/0

// 4º FASE: COMPARAÇÃO DE SALDOS (BANCÁRIO X CONTÁBIL)
saldoFisicotot = totalAp1 + totalAp2
saldoContabiltot = totalContab1 + totalContab2
diftot = saldoFisicotot - saldoContabiltot

//se(diftot != 0){
listaContasContabeis.each{ v ->
  saldoContabil = mapaSaldoContabil[v.mascara]?.saldoContabil?:0;
  chave = [
    banco: v.banco,
    agencia: v.agencia,
    conta: v.conta,
    tipo: v.tipo
  ]
  saldoFisico = mapaSaldoFisico[chave]?.saldoFisico?:0
  //diferenca = ''
  se(saldoContabil != saldoFisico){
    diferenca = saldoContabil - saldoFisico
    inconsistencias << [
      descricao: "$v.banco - $v.agencia - $v.conta - $v.tipo",
      valor: "$v.mascara",
      detalhes: [ 
        "Valor físico": saldoFisico?:0.00,
        "Valor contábil": saldoContabil?:0.00,
        "Dif.": diferenca?:0.00
      ]
    ]
  }
  
  se(mapaSaldoContabil[v.mascara]){
    mapaSaldoContabil[v.mascara] << [validado: true]
  }
  se(mapaSaldoFisico[chave] ){
    mapaSaldoFisico[chave] << [validado: true]
  }
}

mapaSaldoContabil.each{ k,v ->
  se(!v.validado){
    se(v.saldoContabil != 0) {
      inconsistencias << [
        descricao: "Sem Equivalência",
        valor: "$k",
        detalhes: [
          "Valor físico": 0.00,
          "Valor contábil": v.saldoContabil?:0.00,
          "Dif.": v.saldoContabil?:0.00
        ]
      ] 
    }  
  }
}

mapaSaldoFisico.each{k,v ->
  se(!v.validado){ 
    se(v.saldoFisico != 0){
      inconsistencias << [
        descricao: "$k.banco - $k.agencia - $k.conta - $k.tipo",
        valor: "Sem Equivalência",
        detalhes: [
          "Valor físico": v.saldoFisico?:0.00,
          "Valor contábil": 0.00,
          "Dif.": v.saldoFisico?:0.00
        ]
      ] 
    }
  }
}
//}
validacao = "Foram encontrados saldos bancários desequilibrados entre físico (Tesouraria) versus contábil (Contábil: grupo 1 + atributo 'F') na presente data da validação ${parametros.dataFinal.valor.format('dd/MM/yyyy')}:[#]"
validacao += "Saldo físico     :  R\$ ${numeros.formata(BigDecimal.valueOf(totalAp1 + totalAp2 ))}[#]"
validacao += "Saldo contábil :  R\$ ${numeros.formata(BigDecimal.valueOf((totalContab1 + totalContab2)))}[#]"
validacao += "Diferença        :  R\$ ${numeros.formata(BigDecimal.valueOf((totalAp1 + totalAp2) - ((totalContab1 + totalContab2))))}[#]"

script.anexar([
  titulo: "Saldo bancário físico versus saldo bancário contábil (detalhado)",
  validacao: validacao,
  correcao: "Para os campos que apresentam Sem Equivalência, realize a criação de sua configuração(Configurando >> Equivalêcias). Emita os relatórios 'Balancete Bancário' no Tesouraria e 'Balancete de Verificação' no Contábil e analise as diferenças apresentadas. Ou, entre em contato com seu suporte técnico. Complementarmente, abaixo listamos possíveis causas origens da diferença supracitada.",
  nomeCampoDescricao: "Conta Bancária",
  nomeCampoValor: "Conta Contábil",
  inconsistencias: inconsistencias
])


/*
	SAUDE DE SAPUCAIA
	- OLHAR TODAS AS CONTAS BANCÁRIAS VIGENTES NO PERÍODO E BUSCAR SUAS RESPECTIVAS CONTAS CONTÁBEIS

Situações das conciliações - RJ - usar de referência e criar um componente para checar a vigencia em tal dia usar o [CUSTOM] - Utilitários Tesouraria Cloud
*/