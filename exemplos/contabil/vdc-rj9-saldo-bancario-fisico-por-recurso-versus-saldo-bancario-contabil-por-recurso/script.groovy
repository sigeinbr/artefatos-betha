
def script = importar "vdc.script"
def params = script.resolver(parametros)
def inconsistencias = []
def numeros = importar "vdc.numeros"
//1º PARTE: CONSULTA DE PARA EQUIVALENCIAS

fonteItensEquivalenciasInformados = Dados.contabilidade.v1.itensEquivalenciasInformados;

filtroItensEquivalenciasInformados = "equivalencia.entidade.id = ${params.entidadeId} and equivalencia.exercicio.ano = ${params.exercicio} and (equivalencia.configuracaoEquivalencia.descricao = 'Contas bancárias (correntes)' or equivalencia.configuracaoEquivalencia.descricao = 'Contas bancárias (aplicação)')"

dadosItensEquivalenciasInformados = fonteItensEquivalenciasInformados.busca(criterio: filtroItensEquivalenciasInformados,campos: "posicao, valor, item(descricao), equivalencia(id,configuracaoEquivalencia(descricao), mascara)")

mapaEquivalencias = [:]
percorrer (dadosItensEquivalenciasInformados) { itemItensEquivalenciasInformados ->
  chave = itemItensEquivalenciasInformados.equivalencia.id
  se (!mapaEquivalencias[chave]){
    mapaEquivalencias[chave] = [
      mascara: itemItensEquivalenciasInformados.equivalencia.mascara,
      banco: '',
      agencia: '',
      conta: '',
      tipo: ''
    ]
  }
  se (itemItensEquivalenciasInformados.item.descricao == "Banco"){
    mapaEquivalencias[chave].banco += itemItensEquivalenciasInformados.valor;
  }
  se (itemItensEquivalenciasInformados.item.descricao == "Agência"){
    mapaEquivalencias[chave].agencia += itemItensEquivalenciasInformados.valor;
  }
  se (itemItensEquivalenciasInformados.item.descricao == "Conta Bancária"){
    mapaEquivalencias[chave].conta += itemItensEquivalenciasInformados.valor;
  }
  se (itemItensEquivalenciasInformados.item.descricao == "Tipo de aplicação"){
    mapaEquivalencias[chave].tipo += itemItensEquivalenciasInformados.valor;
  }
  se (itemItensEquivalenciasInformados.equivalencia.configuracaoEquivalencia.descricao == "Contas bancárias (correntes)"){
    se (mapaEquivalencias[chave].tipo == ""){
      mapaEquivalencias[chave].tipo += 'Corrente';
    }
  }  
}

//ENCERRA 1º PARTE

//2º PARTE: CONSULTA SALDOS CONTÁBEIS.


fonteBalanceteDinamicoContaCorrente = Dados.contabilidade.v1.balanceteDinamicoContaCorrente;
filtroBalanceteDinamicoContaCorrente = "lote = 'Gerencial' and componentes.propriedade = 'Núm. recurso' and conta.mascara like '1111%'"
dadosBalanceteDinamicoContaCorrente = fonteBalanceteDinamicoContaCorrente.busca(criterio: filtroBalanceteDinamicoContaCorrente,campos: "contasCorrentes.saldoAtual,contasCorrentes.contaCorrente.componentes.valor,contasCorrentes.contaCorrente.lote,conta(mascara), saldoAnterior, saldoAtual, totalDebito, totalCredito",parametros:["exercicio":  params.exercicio,"entidadeId" : params.entidadeId,"configuracaoPlanoContasId":params.planoContasId,"dataInicial":params.dataInicial,"dataFinal":params.dataFinal])

mapaSaldoContabil = [:]
totalContab1 = 0
totalContab2 = 0
percorrer (dadosBalanceteDinamicoContaCorrente) { itemBalanceteDinamicoContaCorrente ->
  chave = itemBalanceteDinamicoContaCorrente.conta.mascara
  //Componentes é uma lista e contas correntes também.
  
  //  se (!mapaSaldoContabil[chave]) {totalContab1 += itemBalanceteDinamicoContaCorrente.contasCorrentes.saldoAtual} senao{totalContab2 += itemBalanceteDinamicoContaCorrente.contasCorrentes.saldoAtual}
  percorrer(itemBalanceteDinamicoContaCorrente.contasCorrentes){ o ->
    numeroRecurso = o.contaCorrente.componentes[0].valor
    se (!mapaSaldoContabil[chave]){
      mapaSaldoContabil[chave] = [[
        saldoContabil: o.saldoAtual,
        recurso: numeroRecurso
      ]]
      
    } senao{
      se(numeroRecurso in mapaSaldoContabil[chave].collect{it.recurso}){
        // se o recurso já existe no mapa para a tal chave
        recursoAtual_indice =  mapaSaldoContabil[chave].findIndexOf{it.recurso == numeroRecurso}
        mapaSaldoContabil[chave][recursoAtual_indice].saldoContabil += o.saldoAtual
        
        
      }senao{
        // se o mapaSaldoContabil não existe no mapa para a tal chave
        mapaSaldoContabil[chave] << [
          saldoContabil: o.saldoAtual,
          recurso: numeroRecurso
        ]
        
      }
    } 
  }
}
imprimir "mapaSaldoContabil"
mapaSaldoContabil.each{k,y ->
  imprimir "$k --- $y"
}

// ENCERRA 2º PARTE.

//3º PARTE: CONSULTA SALDO MOVIMENTADOS CONTAS DE APLICAÇÃO e CORRENTE

fonteTipoAplicacao = Dados.contabilidade.v1.saldosDisponibilidadeRecursos;
filtroTipoAplicacao = "entidade.id =  ${params.entidadeId}  and (tipoConta = 'CORRENTE' or tipoConta = 'POUPANCA')"
dadosTipoAplicacao = fonteTipoAplicacao.busca(criterio: filtroTipoAplicacao,campos: "entidade(nome,id),recurso(numero,tipo),contaBancariaEntidade(conta(numero, digito, agencia(numeroAgencia, digitoAgencia), banco(numeroBanco)), descricao), tipoAplicacaoExercicio.tipoAplicacao(descricao), saldoAnterior, saldoEntrada, saldoSaida, saldoAtual",parametros:["dataInicial":params.dataInicial,"dataFinal":params.dataFinal])

mapaSaldoFisico =  [:]
totalAp1 = 0
totalAp2 = 0
percorrer (dadosTipoAplicacao) { itemTipoAplicacao ->
  // imprimir "entrei: $itemTipoAplicacao.entidade"
  chave = [
    banco: itemTipoAplicacao.contaBancariaEntidade.conta.banco.numeroBanco,
    agencia: itemTipoAplicacao.contaBancariaEntidade.conta.agencia.numeroAgencia,
    conta: itemTipoAplicacao.contaBancariaEntidade.conta.numero,
    tipo: itemTipoAplicacao?.tipoAplicacaoExercicio?.tipoAplicacao?.descricao?:'Corrente',
    recurso: itemTipoAplicacao.recurso.numero
  ]
  se (!mapaSaldoFisico[chave]){totalAp1 += itemTipoAplicacao.saldoAtual} senao{totalAp2 += itemTipoAplicacao.saldoAtual}
  se (!mapaSaldoFisico[chave]){
    mapaSaldoFisico[chave] = [saldoFisico : itemTipoAplicacao.saldoAtual]
    // recurso: itemTipoAplicacao.recurso.numero 
  } senao {
    mapaSaldoFisico[chave].saldoFisico += itemTipoAplicacao.saldoAtual 
    
  }
}
/*
imprimir "MAPA SALDO FISICO"
mapaSaldoFisico.each{k,v ->
  imprimir "$k -> $v"
}
*/



// ENCERRA 3º FASE.

// 4º FASE: COMPARAÇÃO DE SALDOS (BANCÁRIO X CONTÁBIL)

//imprimir "Comparando"
//saldoFisicotot = totalCo1 + totalCo2 + totalAp1 + totalAp2
//saldoContabiltot = totalContab1 + totalContab2
//diftot = saldoFisicotot - saldoContabiltot

//se(diftot != 0){
mapaEquivalencias.each{k,v ->
  mapaSaldoContabil_recurso = mapaSaldoContabil[v.mascara]?:[]
  //  imprimir "mapaSaldoContabil_recurso: ${mapaSaldoContabil_recurso.size()} -- mascara: $v.mascara"
  percorrer(mapaSaldoContabil_recurso.clone()){ recurso_contabil ->
    
    chave = [
      banco: v.banco,
      agencia: v.agencia,
      conta: v.conta,
      tipo: v.tipo,
      recurso: recurso_contabil.recurso
    ]
    imprimir "chave: $chave" 
    saldoFisico = mapaSaldoFisico[chave]?.saldoFisico?:0.00
    SaldoContabil = recurso_contabil?.saldoContabil?:0.00
    
    diferenca = saldoFisico - SaldoContabil
    se (SaldoContabil != saldoFisico){ 
    //  imprimir "$v.banco - $v.agencia - $v.conta - $v.tipo"
      inconsistencias << [
        descricao: "$v.banco - $v.agencia - $v.conta - $v.tipo",
        valor: "$v.mascara",
        detalhes: [ 
          "Recurso": recurso_contabil.recurso,
          "Valor físico": "${numeros.formata(BigDecimal.valueOf((saldoFisico)))?:0.00}",
          "Valor contábil": "${numeros.formata(BigDecimal.valueOf((SaldoContabil)))?:0.00}",
          "Dif.": "${numeros.formata(BigDecimal.valueOf((diferenca)))?:0.00}"
        ]
      ] 
      //  imprimir "inconsistencias: $inconsistencias"
    }
    
    
    se (mapaSaldoContabil[v.mascara]){
      mapaSaldoContabil[v.mascara] << [validado: true]
    }
    se (mapaSaldoFisico[chave]){
      mapaSaldoFisico[chave] << [validado: true]
    }
    
    
  }  
}


mapaSaldoContabil.each{k,v ->
  se (!v.validado){
    se (v.saldoContabil != 0) {
      // imprimir "DIFERENÇA ENCONTRADA"
      //  imprimir "$k -> $v"
      inconsistencias << [
        descricao: "Sem movimentação no tesouraria para esse Recurso",
        valor: "$k",
        detalhes: [
          "Valor físico": 0.00,
          "Valor contábil": "${numeros.formata(BigDecimal.valueOf((v.saldoContabil)))?:0.00}",
          "Dif.": "${numeros.formata(BigDecimal.valueOf((v.saldoContabil)))?:0.00}"
        ]
      ] 
    }  
  }
}
//imprimir "mapaSaldoFisico"
mapaSaldoFisico.each{k,v ->
  se (!v.validado){ 
    se (v.saldoFisico != 0 && k.banco != ''){
    //  imprimir "CONTA BANCARIA: $k.banco - $k.agencia - $k.conta - $k.tipo -- $k.recurso"
      inconsistencias << [
        descricao: "$k.banco - $k.agencia - $k.conta - $k.tipo",
        valor: "Sem movimentação no contábil para esse Recurso",
        detalhes: [
          "Recurso": k.recurso,
          "Valor físico":  "${numeros.formata(BigDecimal.valueOf((v.saldoFisico)))?:0.00}",
          "Valor contábil": 0.00,
          "Dif.": "${numeros.formata(BigDecimal.valueOf((v.saldoFisico)))?:0.00}"
        ]
      ]
    }
  }
}
//imprimir $inconsistencias
//}
def validacao = "Esta validação utiliza as Equivalências: Contas bancárias (correntes) e Contas bancárias (aplicação) para identificar o vinculo entre Conta Contábil versus Conta Bancária (Tesouraria), configuradas no ambiente Equivalências (Configurando >> Equivalências).Reiteramos que na Escrituração Contábil devem existir os mesmos Recursos e Valores evidenciados no sistema Tesouraria Cloud, algo diferente disso, temos o acionamento desta validação.[#]"
validacao += " [#]"
validacao += "Foram encontrados saldos bancários por recursos desequilibrados entre físico (Tesouraria) versus contábil (Contábil: Grupo 1 + Conta Corrente: Destinação de Recurso (Gerencial)) na presente data da validação ${parametros.dataFinal.valor.format('dd/MM/yyyy')}.[#]"


def correcao = "Primeiro é importante verificar no ambiente de Escriturações se existem Escriturações Inconsistentes ou Não Escrituradas, caso existam, as corrija e execute novamente a validação."
correcao += " Se o erros persistirem, emita os relatórios 'Balancete Bancário' com o Filtro: Detalhar contas Bancárias > Tipos de aplicação e recursos e o 'Balancete de Verificação' no Contábil com filtro Lote: Gerencial + Conta Corrente: Destinação de Recurso (Gerencial)  e analise as diferenças apresentadas, elas podem ter origens lançamentos contábeis manuais registrados somente no Contábil, ou alguma escrituração que envolvam contas bancárias descartadas no ambiente de Escriturações.Entre em contato com seu suporte técnico. Complementarmente, abaixo listamos as divergências."

script.anexar([titulo: "Saldo bancário físico por recurso versus saldo bancário contábil por recurso",
               validacao: validacao,
               correcao: correcao,
               nomeCampoDescricao: "Conta Bancária",
               nomeCampoValor: "Conta Contábil",
               inconsistencias: inconsistencias])

