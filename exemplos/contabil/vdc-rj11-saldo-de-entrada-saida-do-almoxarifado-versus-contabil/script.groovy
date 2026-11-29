//Parâmentros
fonteEntradaMaterial = Dados.almoxarifado.v1.entradaMaterial;
dataInicial = parametros.dataInicial?.valor?.formatar("yyyy-MM-dd")?:"";
dataFinal = parametros.dataFinal?.valor?.formatar("yyyy-MM-dd")?:"";
ano = parametros.dataFinal?.valor?.formatar("yyyy")?:"";
entidade = parametros.entidade.valor?:"";



//Funções
funcoesSIGFIS = importar("util_sigfis_funcoes_2024")
def script = importar "vdc.script"
def params = script.resolver(parametros)
def inconsistencias = []
def numeros = importar "vdc.numeros"



//Variáveis
saldoEntradaTotalF = 0
saldoSaidaTotalF = 0 
saldoAtualTotalF = 0
saldoNFtotalLiq = 0
saldoEntrdaContabil = 0
saldoSaidaContabil = 0
saldoFinalContabil = 0

se(entidade){
  entidade = ("" + entidade).expressao(~/[\[\]]/).substituirPor('');
}

//Consulta Movimentação dos Materiais Fonte alimentada pelo Sistema Almoxarifado.
mapaMovEntrada = [:]
mapaMovSaida = [:]

fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
//material.codigoMaterial = 4360103  and  dataHoraMovimento >= '$dataInicial 00:00:00' and
filtroMovimentoAlmoxarifado = "entidade.id = $entidade and dataHoraMovimento >= '$dataInicial 00:00:00' and dataHoraMovimento <= '$dataFinal 23:59:59'"

dadosMovimentoAlmoxarifado = fonteMovimentoAlmoxarifado.busca(criterio: filtroMovimentoAlmoxarifado,campos: "material.grupo.descricao,saidaMaterial.valorTotalItens,material.codigoMaterial,material.id,tipoMovimento,material.descricao,entradaMaterial(numeroComprovante, valorEntrada),entradaMaterial.valorTotalItens,saidaMaterialItem.saidaMaterial.valorTotalItens, saldoFisico, saldoFinanceiro, valorTotalMovimento",ordenacao:"dataHoraMovimento asc")

percorrer (dadosMovimentoAlmoxarifado) { itemM ->
  chave = itemM.material.codigoMaterial//material.grupo.descricao//
  chaveE = itemM?.entradaMaterial?.numeroComprovante?:"Sem Nota"
  
  se(itemM.tipoMovimento == 'ENTRADA'){
    saldoEntradaTotalF += itemM.valorTotalMovimento
  }senao{saldoSaidaTotalF += itemM.valorTotalMovimento}
  
  
  
  
se(itemM.tipoMovimento == 'ENTRADA'){
    se (!mapaMovEntrada[chaveE]){
      mapaMovEntrada[chaveE] = [
        Descricao: itemM.material.descricao,
        numeroComprovante: itemM.entradaMaterial.numeroComprovante,
        entrada: itemM.valorTotalMovimento,
        saida: 0
      ]
    } senao{
      mapaMovEntrada[chaveE].entrada += itemM.valorTotalMovimento;
      mapaMovEntrada[chaveE].saida +=   0
    }
  }senao{
    se (!mapaMovSaida[chave]){
      mapaMovSaida[chave] = [
        Descricao: itemM.material.descricao,
    
        entrada: 0,
        saida: itemM.valorTotalMovimento
      ]
    } senao{
       mapaMovSaida[chave].entrada += 0;
       mapaMovSaida[chave].saida +=   itemM.valorTotalMovimento
    }
    
  }
} 



//Consulta de Liquidações dos Materiais Fonte alimentada pelo Sistema Contabil Cloud.

fonteComprovantesLiquidacoes = Dados.contabilidade.v1.comprovantesLiquidacoes;
filtroComprovantesLiquidacoes = "liquidacao.data >= $dataInicial and liquidacao.data <= $dataFinal and liquidacao.empenho.entidade.id = $entidade"

mapaLiq = [:]
dadosComprovantesLiquidacoes = fonteComprovantesLiquidacoes.busca(criterio: filtroComprovantesLiquidacoes,campos: "comprovanteVinculo.comprovante.numero,liquidacao.empenho.empenhoPrincipal.identificador,liquidacao.empenho.despesa.natureza.numero,liquidacao(valor, data), comprovanteVinculo(id, valor)")

percorrer (dadosComprovantesLiquidacoes) { itemC ->
  
  se((itemC.liquidacao.empenho.despesa.natureza.numero.esquerda(6) == "339030" || itemC.liquidacao.empenho.despesa.natureza.numero.esquerda(6) == "339032")  && itemC.liquidacao.empenho.empenhoPrincipal.identificador != "ADIANTAMENTO"){   
    
    chave = itemC.comprovanteVinculo.comprovante.numero
    
    se (!mapaLiq[chave]){
      
      saldoNFtotalLiq += itemC.comprovanteVinculo.valor
      
      mapaLiq[chave] = [
        numeroComprovante: itemC.comprovanteVinculo.comprovante.numero,
        saldoNFLiq: itemC.comprovanteVinculo.valor,
        dataLiquidacao: itemC.liquidacao.data.formatar("yyyy-MM-dd")
      ]
    } senao{
      mapaLiq[chave].saldoNFLiq += itemC.comprovanteVinculo.valor
    }  
  }
}


//Consulta de valor Contabil dos Materiais Fonte alimentada pelo Sistema Contabil Cloud.
fonteBalanceteDinamicoContaCorrente = Dados.contabilidade.v1.balanceteDinamicoContaCorrente;
filtroBalanceteDinamicoContaCorrente = "conta.mascara like '115%' and lote = 'PCASP'"
dadosBalanceteDinamicoContaCorrente = fonteBalanceteDinamicoContaCorrente.busca(campos: "contasCorrentes.saldoAnterior,contasCorrentes.totalDebito,contasCorrentes.totalCredito,contasCorrentes.contaCorrente.lote,contasCorrentes.saldoAtual,conta(mascara)",criterio: filtroBalanceteDinamicoContaCorrente,parametros:["exercicio":ano,"entidadeId":entidade,"configuracaoPlanoContasId":funcoesSIGFIS.getConfiguracaoPlanoContasId(ano, entidade),"dataInicial": dataInicial,"dataFinal":dataFinal])

percorrer (dadosBalanceteDinamicoContaCorrente) { itemB ->
  saldoEntrdaContabil += itemB.contasCorrentes.totalDebito
  saldoFinalContabil += itemB.contasCorrentes.saldoAtual
  saldoSaidaContabil += itemB.contasCorrentes.totalCredito 


}

difEntradaCont = saldoEntrdaContabil - saldoEntradaTotalF
difSaidaCont = saldoSaidaContabil - saldoSaidaTotalF

//se(difEntradaCont !=0){


//todos da lista1 que existem na lista2
notasconvergentes = mapaLiq.findAll{a -> a.key in mapaMovEntrada.collect{b -> b.key}}

//todos da lista1 que não existem na lista2
existecont = mapaLiq.findAll{a -> !(a.key in mapaMovEntrada.collect{b -> b.key})}
existealmo = mapaMovEntrada.findAll{a -> !(a.key in mapaLiq.collect{b -> b.key})}

imprimir "Existe nos Dois Alm/Cont: $notasconvergentes"
imprimir  "Diferenças"
imprimir "Existe somente Cont:  $existecont"
imprimir "Existe somnente Alm   $existealmo"

imprimir "saldo EntradaTotal Almo -- $saldoEntradaTotalF"
imprimir "saldoS aidaTotal Almo -- $saldoSaidaTotalF"
imprimir "saldo NF total Liquidado -- $saldoNFtotalLiq"
imprimir "saldo Entrda Contabil -- $saldoEntrdaContabil" 
imprimir "saldo Saida Contabil -- $saldoSaidaContabil"


saldoTotC = saldoEntrdaContabil - saldoSaidaContabil
saldoTotF =   saldoEntradaTotalF - saldoSaidaTotalF

imprimir "$saldoTotC ------- $saldoTotF"



se (saldoTotC != saldoTotF){ 
  
  se (saldoEntradaTotalF != saldoEntrdaContabil){ 
    //  imprimir "$v.banco - $v.agencia - $v.conta - $v.tipo"
    inconsistencias << [
      descricao: "Problemas entre o confronto dos saldos de ENTRADA do Almoxarifado versus Contábil",
      valor: "ENTRADA",
      detalhes: [ 
        "Saldo Conta Contábil": numeros.formata(saldoEntrdaContabil),
        "Saldo Almoxarifado": numeros.formata(saldoEntradaTotalF),
        "Diferença": numeros.formata(difEntradaCont)
      ]
    ] 
    
  }
  
  se (saldoEntradaTotalF != saldoEntrdaContabil){ 
    //  imprimir "$v.banco - $v.agencia - $v.conta - $v.tipo"
    inconsistencias << [
      descricao: "Problemas entre o confronto dos saldos de SAÍDA do Almoxarifado versus Contábil",
      valor: "SAÍDA",
      detalhes: [ 
        "Saldo Conta Contábil": numeros.formata(saldoSaidaContabil),
        "Saldo Almoxarifado": numeros.formata(saldoSaidaTotalF),
        "Diferença": numeros.formata(difSaidaCont)
      ]
    ] 
    
  }
}  

def validacao = "Foram encontrados saldos desequilibrados entre físico (Almoxarifado) versus contábil (Grupo - 115 - ESTOQUES) na presente data da validação ${parametros.dataFinal.valor.format('dd/MM/yyyy')}.[#]"


def correcao = "Deve ser levantado juntamente com o responsável pelo Sistema Almoxarifada os registros de ENTRADAS e SAÍDAS para realização de possíveis ajustes contábeis."
//correcao += ""

script.anexar([titulo: "Saldo de Entrada/ Saída do Almoxarifado versus Contábil",
               validacao: validacao,
               correcao: correcao,
               nomeCampoDescricao: "Problema",
               nomeCampoValor: "Tipo Movimento",
               inconsistencias: inconsistencias])

