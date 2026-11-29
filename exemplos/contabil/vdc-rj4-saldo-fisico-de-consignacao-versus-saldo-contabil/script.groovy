// Já validado pela CÂMARA MUNICIPAL DE ITATIAIA confome mencionado pelo Daniel durante o atendimento do ticket 51179

// a ideia é criar um mapa também em cima da vinculoContaContabil e aí eu combino esse mapa com mapa equivelencia e tudo que houver nas duas eu prevaleço a mascara da vinculoContaContabil usando o nome da retenção como chave
// com isto será criado um terceiro mapa para ser usado no passo 5, atualizado com a fusão dos dois mapas (vinculo e equivalencia)

def script = importar "vdc.script"
def params = script.resolver(parametros)
def inconsistencias = []
def numeros = importar "vdc.numeros"
//def validacao = "Foram encontrados saldos de consignações em desequilibrados entre físico versus contábil (Contábil: grupo 2188 + atributo 'F') na presente data da validação ${parametros.dataFinal.valor.format('dd/MM/yyyy')}."

//1º PARTE: CONSULTA DE PARA EQUIVALENCIAS

fonteIEI = Dados.contabilidade.v1.itensEquivalenciasInformados;
camposIEI = "posicao, valor, item(descricao), equivalencia(id,configuracaoEquivalencia(descricao), mascara)"
filtroIEI = "equivalencia.entidade.id = ${params.entidadeId} and equivalencia.exercicio.ano = ${params.exercicio} and (equivalencia.configuracaoEquivalencia.descricao = 'Consignações' or equivalencia.configuracaoEquivalencia.descricao = 'Depósitos')"
dadosIEI = fonteIEI.busca(campos:camposIEI, criterio:filtroIEI)

listaEquivalencias = []
percorrer (dadosIEI) { iiei ->
  //chave = [id:iiei.equivalencia.id, tipo:"EQUIVALENCIA"]
  chave = [
    mascara: iiei.equivalencia.mascara,
    retencao: iiei.valor
  ]
  
  se (!(chave in listaEquivalencias)){
    listaEquivalencias << chave
  }
}

/*listaEquivalencias.each{k,v ->
imprimir "$k -> $v"
}*/
//ENCERRA 1º PARTE

//1,5º PARTE: CONSULTA DE PARA MÁSCARAS DOS VINCULOS
fonteVCC = Dados.contabilidade.v1.vinculoContaContabil;
criterioVCC = "exercicio.ano = ${params.exercicio} and entidade.id = ${params.entidadeId}"
dadosVCC = fonteVCC.busca(campos: "mascara", criterio:criterioVCC)

percorrer(dadosVCC){ ivcc ->
  fonteRE = Dados.contabilidade.v1.retencoesExercicios;
  criterioRE = "id = $ivcc.idOrigem"
  dadosRE = fonteRE.busca(campos: "id, retencao.descricao", criterio:criterioRE, primeiro:true)
  
  chave = [
    mascara: ivcc.mascara,
    retencao: dadosRE.retencao.descricao
  ]
  
  se (!(chave in listaEquivalencias)){
    se(dadosRE?:false){
      listaEquivalencias << chave
    }
  }
}

mapaEquivalencias = listaEquivalencias.groupBy{it.mascara}

//2º PARTE: CONSULTA SALDOS CONTÁBEIS.

fonteBDCC = Dados.contabilidade.v1.balanceteDinamicoContaCorrente;
camposBDCC = "conta(mascara), saldoAnterior, saldoAtual, totalDebito, totalCredito"
filtroBDCC = "lote = 'PCASP' and componentes.valor = 'F' and conta.mascara like '2188%'"
parametrosBDCC = [
  "exercicio":params.exercicio,
  "entidadeId":params.entidadeId,
  "configuracaoPlanoContasId":params.planoContasId,
  "dataInicial":params.dataInicial,
  "dataFinal":params.dataFinal
]
dadosBDCC = fonteBDCC.busca(campos:camposBDCC, criterio:filtroBDCC, parametros:parametrosBDCC)

mapaSaldoContabil = [:]
totalContab1 = 0
totalContab2 = 0
percorrer (dadosBDCC) { ibdcc ->
  chave = ibdcc.conta.mascara
  se (!mapaSaldoContabil[chave]) {totalContab1 += ibdcc.saldoAtual} senao{totalContab2 += ibdcc.saldoAtual}
  se (!mapaSaldoContabil[chave]){
    mapaSaldoContabil[chave] = [
      saldoContabil: ibdcc.saldoAtual
    ]
  } senao{
    mapaSaldoContabil[chave].saldoContabil += ibdcc.saldoAtual
  }
} 

/*mapaSaldoContabil.each{k,v ->
imprimir "$k -> $v"
}*/
/// ENCERRA 2º PARTE.

//3º PARTE: CONSULTA SALDO DAS CONSIGNAÇÕES

fonteSDR = Dados.contabilidade.v1.saldosDisponibilidadeRecursos;
camposSDR = "saldoAnterior, saldoEntrada, saldoSaida, saldoAtual,receitaExtraExercicio(receitaExtra(descricao)), retencaoExercicio(retencao(descricao))"
filtroSDR = "entidade.id = ${params.entidadeId} and enquadramento = 'COMPROMETIDO' and (retencaoExercicio.id is not null or receitaExtraExercicio.id is not null)"
parametrosSDR = [
  "dataInicial":params.dataInicial,
  "dataFinal":params.dataFinal
]
dadosSDR = fonteSDR.busca(campos:camposSDR, criterio:filtroSDR, parametros:parametrosSDR)

mapaSaldo = [:]
total = 0
percorrer (dadosSDR) {isdr ->
  chave = isdr.retencaoExercicio?.retencao?.descricao?:isdr.receitaExtraExercicio.receitaExtra.descricao
  se("$chave" != ""){
    total += isdr.saldoAtual
    se(!mapaSaldo[chave]){
      mapaSaldo[chave] = [
        saldoFisico: isdr.saldoAtual]
    } senao{mapaSaldo[chave].saldoFisico += isdr.saldoAtual}
  }
}

/*mapaSaldo.each{k,v ->
imprimir "$k -> $v"
}*/

// 4º FASE: COMPARAÇÃO DE SALDOS (SALDO DE CONSIGNAÇÃO X CONTÁBIL)
saldoContabiltot = totalContab1 + totalContab2
diftot = total - ( saldoContabiltot * -1)

//se (diftot != 0){
mapaEquivalencias.each{mascara,retencoes ->
  saldoContabil = mapaSaldoContabil[mascara]?.saldoContabil?:0;
  saldoFisico = retencoes.sum{ret -> mapaSaldo[ret.retencao]?.saldoFisico?:0};
  
  diferenca = 0
  se (saldoContabil + saldoFisico != 0){
    diferenca = saldoContabil + saldoFisico
    
    retencoes.each{ret -> 
      saldoFisicoRetencao = mapaSaldo[ret.retencao]?.saldoFisico?:0.00
      percentualRetencao = saldoFisicoRetencao/(saldoFisico?:1)
      
      inconsistencias << [
        descricao: "$ret.retencao",
        valor: "$mascara",
        detalhes: [ 
          "Valor físico": mapaSaldo[ret.retencao]?.saldoFisico?:0.00,
          "Valor contábil (proporcional)": Numeros.arredonda(((saldoContabil?:0.00 ) * -1)*percentualRetencao,2),
          "Dif. (proporcional)": Numeros.arredonda((diferenca?:0.00)*percentualRetencao,2)
        ]
      ]
    }
  }
  
  se (mapaSaldoContabil[mascara]){
    mapaSaldoContabil[mascara] << [validado: true]
  }
  
  retencoes.each{ret ->
    se (mapaSaldo[ret.retencao]){
      mapaSaldo[ret.retencao] << [validado: true]
    }     
  }
}

mapaSaldoContabil.each{k,v ->
  se (!v.validado){
    se (v.saldoContabil != 0) {
      inconsistencias << [
        descricao: "Sem Equivalência",
        valor: "$k",
        detalhes: [
          "Valor físico": 0.00,
          "Valor contábil": (v.saldoContabil?:0.00) * -1,
          "Dif.": v.saldoContabil?:0.00
        ]
      ] 
    }  
  }
}

mapaSaldo.each{k,v ->
  se (!v.validado){
    se (v.saldoFisico != 0){
      inconsistencias << [
        descricao: "$k",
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
def validacao = "Foram encontrados saldos de consignações em desequilibrados entre físico versus contábil (Contábil: grupo 2188 + atributo 'F') na presente data da validação ${parametros.dataFinal.valor.format('dd/MM/yyyy')}:[#]"
//def validacao = "Foram encontrados saldos bancários desequilibrados entre físico (Tesouraria) versus contábil (Contábil: grupo 1 + atributo 'F') na presente data da validação ${parametros.dataFinal.valor.format('dd/MM/yyyy')}"
validacao += "Saldo físico     :  R\$ ${numeros.formata(BigDecimal.valueOf(total))}[#]"
validacao += "Saldo contábil :  R\$ ${numeros.formata(BigDecimal.valueOf((totalContab1 + totalContab2) * -1))}[#]"
validacao += "Diferença        :  R\$ ${numeros.formata(BigDecimal.valueOf(total - ((totalContab1 - totalContab2) * -1 )))}[#]"

script.anexar(
  [
    titulo: " Saldo físico de consignação versus saldo contábil",
    validacao: validacao,
    correcao: "Para os campos que apresentam Sem Equivalência, realize a criação de sua configuração(Configurando >> Equivalêcias). Emita os relatórios 'Balancete da Despesa ou  Anexo 17 - Demonstrativo da Dívida Flutuante' e 'Balancete de Verificação' no Contábil e analise as diferenças apresentadas. Ou, entre em contato com seu suporte técnico. Complementarmente, abaixo listamos possíveis causas origens da diferença supracitada.",
    nomeCampoDescricao: "Consignação",
    nomeCampoValor: "Conta Contábil",
    inconsistencias: inconsistencias
  ]
) 

// Balancete extraorçamentário.