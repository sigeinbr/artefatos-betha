
def script = importar "vdc.script"
def params = script.resolver(parametros)
def inconsistencias = []
def numeros = importar "vdc.numeros"
//def validacao = "Foram encontrados saldos de consignações em desequilibrados entre físico versus contábil (Contábil: grupo 2188 + atributo 'F') na presente data da validação ${parametros.dataFinal.valor.format('dd/MM/yyyy')}."

//1º PARTE: CONSULTA DE PARA EQUIVALENCIAS

fonteItensEquivalenciasInformados = Dados.contabilidade.v1.itensEquivalenciasInformados;

filtroItensEquivalenciasInformados = "equivalencia.entidade.id = ${params.entidadeId} and equivalencia.exercicio.ano = ${params.exercicio} and (equivalencia.configuracaoEquivalencia.descricao = 'Consignações' or equivalencia.configuracaoEquivalencia.descricao = 'Depósitos')"

dadosItensEquivalenciasInformados = fonteItensEquivalenciasInformados.busca(criterio: filtroItensEquivalenciasInformados,campos: "posicao, valor, item(descricao), equivalencia(id,configuracaoEquivalencia(descricao), mascara)")

mapaEquivalencias = [:]
percorrer (dadosItensEquivalenciasInformados) { itemItensEquivalenciasInformados ->
  chave = itemItensEquivalenciasInformados.equivalencia.id
  se (!mapaEquivalencias[chave]){
    mapaEquivalencias[chave] = [
      mascara: itemItensEquivalenciasInformados.equivalencia.mascara,
      retencao: itemItensEquivalenciasInformados.valor
    ]
  }
  // imprimir itemItensEquivalenciasInformados
}
imprimir "mapaEquivalencias"
mapaEquivalencias.each{k,v ->
  imprimir "$k -> $v"
}
//ENCERRA 1º PARTE

//2º PARTE: CONSULTA SALDOS CONTÁBEIS.


fonteBalanceteDinamicoContaCorrente = Dados.contabilidade.v1.balanceteDinamicoContaCorrente;
filtroBalanceteDinamicoContaCorrente = "lote = 'Gerencial' and componentes.propriedade = 'Núm. recurso' and conta.mascara like '2188%'"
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

/// ENCERRA 2º PARTE.


//3º PARTE: CONSULTA SALDO DAS CONSIGNAÇÕES

fonteSaldosDisponibilidadeRecursos = Dados.contabilidade.v1.saldosDisponibilidadeRecursos;

filtroSaldosDisponibilidadeRecursos = "entidade.id = ${params.entidadeId} and enquadramento = 'COMPROMETIDO' and (retencaoExercicio.id is not null or receitaExtraExercicio.id is not null)"

dadosSaldosDisponibilidadeRecursos = fonteSaldosDisponibilidadeRecursos.busca(criterio: filtroSaldosDisponibilidadeRecursos, campos: "recurso(numero,tipo),saldoAnterior, saldoEntrada, saldoSaida, saldoAtual,receitaExtraExercicio(receitaExtra(descricao)), retencaoExercicio(retencao(descricao))",parametros:["dataInicial":params.dataInicial,"dataFinal":params.dataFinal])

mapaSaldo = [:]
total = 0
percorrer (dadosSaldosDisponibilidadeRecursos) {itemSaldosDisponibilidadeRecursos ->
  chave = [retencao:itemSaldosDisponibilidadeRecursos.retencaoExercicio?.retencao?.descricao?:itemSaldosDisponibilidadeRecursos.receitaExtraExercicio.receitaExtra.descricao,
           recurso: itemSaldosDisponibilidadeRecursos.recurso.numero]
  
  se("$chave" != ""){total += itemSaldosDisponibilidadeRecursos.saldoAtual
                     se(!mapaSaldo[chave]){
                       mapaSaldo[chave] = [
                         saldoFisico: itemSaldosDisponibilidadeRecursos.saldoAtual]
                     } senao{mapaSaldo[chave].saldoFisico += itemSaldosDisponibilidadeRecursos.saldoAtual}
                    }
}
imprimir "total: $total"
mapaSaldo.each{k,v ->
  imprimir "$k -> $v"} 



// 4º FASE: COMPARAÇÃO DE SALDOS (SALDO DE CONSIGNAÇÃO X CONTÁBIL)

imprimir "Comparando"
saldoContabiltot = totalContab1 + totalContab2
diftot = total - ( saldoContabiltot * -1)

//se (diftot != 0){
mapaEquivalencias.each{k,v ->
  mapaSaldoContabil_recurso = mapaSaldoContabil[v.mascara]?:[]
  
  percorrer(mapaSaldoContabil_recurso.clone()){ recurso_contabil ->
    chave = [
      retencao: v.retencao,
      recurso: recurso_contabil.recurso
    ] 
    saldoFisico = mapaSaldo[chave]?.saldoFisico?:0.00
    SaldoContabil = recurso_contabil?.saldoContabil?:0.00
    
    diferenca = saldoFisico + SaldoContabil
    se (diferenca != 0){ 
      //  imprimir "$v.banco - $v.agencia - $v.conta - $v.tipo"
      inconsistencias << [
        descricao: "$v.retencao",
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
    se (mapaSaldo[chave] ){
      mapaSaldo[chave] << [validado: true]
    } 
  }
}
imprimir "mapaSaldoContabil"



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
imprimir "mapaSaldo"
mapaSaldo.each{k,v ->
  se (!v.validado){ 
    se (v.saldoFisico != 0 && k.retencao != ''){
    //  imprimir "CONTA BANCARIA: $k.banco - $k.agencia - $k.conta - $k.tipo -- $k.recurso"
      inconsistencias << [
        descricao: "$k.retencao",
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
//}
def validacao = "Esta validação utiliza as Equivalências: Consignações e Depósitos para identificar o vinculo entre Conta Contábil versus Retenção, configuradas no ambiente Equivalências (Configurando >> Equivalências).Reiteramos que na Escrituração Contábil devem existir os mesmos Recursos e Valores evidenciados no sistema Tesouraria Cloud, algo diferente disso, temos o acionamento desta validação.[#]"
validacao += " [#]"
validacao += "Foram encontrados saldos de retenção por recursos desequilibrados entre físico  versus contábil (Contábil: Grupo 2188 + Conta Corrente: Destinação de Recurso (Gerencial)) na presente data da validação ${parametros.dataFinal.valor.format('dd/MM/yyyy')}.[#]"


def correcao = "Primeiro é importante verificar no ambiente de Escriturações se existem Escriturações Inconsistentes ou Não Escrituradas, caso existam, as corrija e execute novamente a validação."
correcao += " Se o erros persistirem, emita os relatórios 'Balancete da Despesa' com o Filtro: Demonstrar despesas Extraorçamentárias e o 'Balancete de Verificação' no Contábil com filtro Lote: Gerencial + Conta Corrente: Destinação de Recurso (Gerencial)  e analise as diferenças apresentadas, elas podem ter origens lançamentos contábeis manuais registrados somente no Contábil, ou alguma escrituração que envolvam retenções descartadas no ambiente de Escriturações.Entre em contato com seu suporte técnico. Complementarmente, abaixo listamos as divergências."

script.anexar([titulo: "Saldo bancário físico por recurso versus saldo bancário contábil por recurso",
               validacao: validacao,
               correcao: correcao,
               nomeCampoDescricao: "Retenção",
               nomeCampoValor: "Conta Contábil",
               inconsistencias: inconsistencias])




// Balancete extraorçamentário.