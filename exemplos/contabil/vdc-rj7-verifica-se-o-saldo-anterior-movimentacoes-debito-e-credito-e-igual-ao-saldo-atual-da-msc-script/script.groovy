def fonteDados = importar "vdc.fonte.dados"
def script = importar "vdc.script"
def numeros = importar "vdc.numeros"
def criterios = importar "vdc.criterios"
def dataFim = parametros.dataFinal.valor.format('dd/MM/yyyy')
def params = script.resolver(parametros)
def inconsistencias = []
params.put('dataInicial',Datas.data(params.exercicio,1,1).format('yyyy-MM-dd'))

def mesInicial = params.dataInicial.substring(5,7).toInteger();
def mesFinal = params.dataFinal.substring(5,7).toInteger();
def utils = importar("utilitarios_contabil_cloud")

def config = [
  "exercicio": params.exercicio,
  "entidadeId": params.entidadeId,
  "configuracaoPlanoContasId": params.planoContasId,
  "dataInicial": params.dataInicial,
  "dataFinal": params.dataFinal
]


def mascaraEscrituracaoFiltro = [
  "11",
  "12",
  "21",
  "22",
  "23",
  "31",
  "32",
  "33",
  "34",
  "35",
  "36",
  "37",
  "39",
  "41",
  "42",
  "43",
  "44",
  "45",
  "49",
  "52",
  "53",
  "62",
  "63",
  "71",
  "72",
  "73",
  "79",
  "81",
  "82",
  "83",
  "89"
]


def filtros = "(conta.mascara like '".concat(mascaraEscrituracaoFiltro.join("*' or conta.mascara like '")).concat("*')")
filtros += " and conta.tipo = 'A' and lote = 'SICONFI'"

fonteBalanceteDinamicoContaCorrente = Dados.contabilidade.v1.balanceteDinamicoContaCorrente;
dadosBalanceteDinamicoContaCorrente = fonteBalanceteDinamicoContaCorrente.busca(campos: "saldoAnterior,saldoAtual,totalDebito,totalCredito,conta(mascara), contasCorrentes(contaCorrente(lote, descricao), saldoAnterior, totalDebito, totalCredito, saldoAtual)",
                                                                                criterio: filtros,
                                                                                parametros: config)


mapaContas = [:]
percorrer (dadosBalanceteDinamicoContaCorrente) { i ->
  chave = i.conta.mascara
  
  se (!mapaContas[chave]){
    mapaContas[chave] = [
      mascara : i.conta.mascara.esquerda(2),
      saldoInicial : i.saldoAnterior,
      saldoDebito : i.totalDebito,
      saldoCredito : i.totalCredito,
      saldoFinal :i.saldoAtual
    ]
  }senao{
    mapaContas[chave].saldoInicial += i.saldoAnterior
    mapaContas[chave].saldoDebito += i.totalDebito
    mapaContas[chave].saldoCredito += i.totalCredito
    mapaContas[chave].saldoFinal += i.saldoAtual
  }
}


def mascaraEscrituracaoFiltrO = [
  "11",
  "12",
  "21",
  "22",
  "23",
  "31",
  "32",
  "33",
  "34",
  "35",
  "36",
  "37",
  "39",
  "41",
  "42",
  "43",
  "44",
  "45",
  "49",
  "52",
  "53",
  "62",
  "63",
  "71",
  "72",
  "73",
  "79",
  "81",
  "82",
  "83",
  "89"
]

def filtroS = "(conta.mascara like '".concat(mascaraEscrituracaoFiltrO.join("*' or conta.mascara like '")).concat("*')")
filtroS += " and conta.tipo = 'A'"


fonteBalanceteDinamico = Dados.contabilidade.v1.balanceteDinamico;

dadosBalanceteDinamico = fonteBalanceteDinamico.busca(campos: "conta(mascara), saldoAnterior, totalCredito,saldoAtual, totalDebito",
                                                      criterio: filtroS,
                                                      parametros: config)
achado = false
mapaVp = [:]                                                
percorrer (dadosBalanceteDinamico) { i ->
  
  chave = i.conta.mascara
  
  if(chave.esquerda(2) in [ "11",
                           "12",
                           "21",
                           "22",
                           "23",
                           "31",
                           "32",
                           "33",
                           "34",
                           "35",
                           "36",
                           "37",
                           "39",
                           "41",
                           "42",
                           "43",
                           "44",
                           "45",
                           "49",
                           "52",
                           "53",
                           "62",
                           "63",
                           "71",
                           "72",
                           "73",
                           "79",
                           "81",
                           "82",
                           "83",
                           "89"]
    ){
    
    se (!mapaVp[chave]){
      mapaVp[chave] = [
        mascara : i.conta.mascara.esquerda(2),
        saldoInicial : mapaContas[chave]?.saldoInicial?:0,
        saldoDebito : mapaContas[chave]?.saldoDebito?:0,
        saldoCredito : mapaContas[chave]?.saldoCredito?:0,
        saldoFinal : mapaContas[chave]?.saldoFinal?:0
      ]
    }
  }else if(chave.esquerda(2) in ["0"]){
    
    se (!mapaVp[chave]){
      mapaVp[chave] = [
        mascara : i.conta.mascara.esquerda(2),
        saldoInicial : i.saldoAnterior,
        saldoDebito : i.totalDebito,
        saldoCredito : i.totalCredito,
        saldoFinal : i.saldoAtual
      ]
    }senao{
      mapaVp[chave].saldoInicial += i.saldoAnterior
      mapaVp[chave].saldoDebito += i.totalDebito
      mapaVp[chave].saldoCredito += i.totalCredito
      mapaVp[chave].saldoFinal += i.saldoAtual 
    }  
  }
}
saldoInicial = ''
saldoDebito = ''
saldoCredito = ''
masc = ''
saldoAtual = ''
saldoCalculado = ''

mapaVp.each {k,v->
  se((v.saldoInicial + v.saldoDebito -  v.saldoCredito) != v.saldoFinal){
    saldoCalculado = v.saldoInicial +  v.saldoDebito - v.saldoCredito
    dif = (saldoCalculado * -1) + v.saldoFinal
    masc = k
    saldoInicial = v.saldoInicial
    saldoDebito = v.saldoDebito
    saldoCredito = v.saldoCredito
    saldoAtual = v.saldoFinal
    
    inconsistencias << [
      "$masc": "Saldo Anterior + Débitos - Créditos",
      detalhes:[
        "Saldos anteriores": "${numeros.formata(v.saldoInicial?:0.00)}",
        "Débitos": "${numeros.formata(v.saldoDebito?:0.00)}",
        "Créditos": "${numeros.formata(v.saldoCredito?:0.00)}",
        "Saldos atuais": "${numeros.formata(v.saldoFinal?:0.00)}",
        "Diferença": "${numeros.formata(dif)}"
      ]
    ]
    
    imprimir "masc:$masc -- saldoInicial:$saldoInicial -- saldoDebito:$saldoDebito -- saldoCredito:$saldoCredito -- saldoAtual:$saldoAtual --  dif:$dif"
  }
  
  
  //imprimir "$k,$v"
}

validacao = "O Saldo Atual é composto pelo resultado do Cálculo: Saldo Anterior +/- Movimentações (Debito e Crédito). Assim, foram encontradas divegências entre o resultado do Cálculo e o Saldo Atual para geração da MSC-Matriz de Saldos Contábeis na presente data de validação ${dataFim}. "



script.anexar([titulo: "Verifica se o Saldo Anterior +/- Movimentações (Debito e Crédito) é igual ao Saldo Atual da MSC",
               validacao: validacao,
               correcao: "Emita o relatório 'Balancete de Verificação' no Contábil (Cloud) com lote de conta corrente SICONFI e analise as diferenças apresentadas. Abaixo listamos causas origens das diferenças:",
               nomeCampoDescricao: "Conta Contábil",
               nomeCampoValor: "Cálculo realizado",
               inconsistencias: inconsistencias])



