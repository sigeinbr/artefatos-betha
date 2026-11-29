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
  "38",
  "39",
  "41",
  "42",
  "43",
  "44",
  "45",
  "46",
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
  chave = i.conta.mascara.esquerda(2)
  
  se (!mapaContas[chave]){
    mapaContas[chave] = [
      mascara : i.conta.mascara.esquerda(2),
      saldoInicial : i?.saldoAnterior?:0,
      saldoDebito : i?.totalDebito?:0,
      saldoCredito : i?.totalCredito?:0,
      saldoFinal :i?.saldoAtual?:0
    ]
  }senao{
    mapaContas[chave].saldoInicial += i?.saldoAnterior?:0
    mapaContas[chave].saldoDebito += i?.totalDebito?:0
    mapaContas[chave].saldoCredito += i?.totalCredito?:0
    mapaContas[chave].saldoFinal += i?.saldoAtual?:0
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
  "38",
  "39",
  "41",
  "42",
  "43",
  "44",
  "45",
  "46",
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
  chave = i.conta.mascara.esquerda(2)
  
  if(chave in ["11",
               "12",
               "21",
               "22",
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
  }else if(chave in ["31",
                     "32",
                     "23",
                     "33",
                     "34",
                     "35",
                     "36",
                     "37",
                     "39",
                     "38",
                     "41",
                     "42",
                     "43",
                     "44",
                     "45",
                     "46",
                     "49"]){
    se (!mapaVp[chave]){
      mapaVp[chave] = [
        mascara : i.conta.mascara.esquerda(2),
        saldoInicial : i?.saldoAnterior?:0,
        saldoDebito : i?.totalDebito?:0,
        saldoCredito : i?.totalCredito?:0,
        saldoFinal : i?.saldoAtual?:0
      ]
    }senao{
      mapaVp[chave].saldoInicial += i?.saldoAnterior?:0
      mapaVp[chave].saldoDebito += i?.totalDebito?:0
      mapaVp[chave].saldoCredito += i?.totalCredito?:0
      mapaVp[chave].saldoFinal += i?.saldoAtual?:0
    }  
  }
}
valorAtivoC = ''
valorAtivoNC = ''
valorPassivoC = ''
valorPassivoNC = ''
valorPassivoPL = ''
valorVPA41 = ''
valorVPA42 = ''
valorVPA43 = ''
valorVPA44 = ''
valorVPA45 = ''
valorVPA46 = ''
valorVPA49 = ''
valorVPD31 = ''
valorVPD32 = ''
valorVPD33 = ''
valorVPD34 = ''
valorVPD35 = ''
valorVPD36 = ''
valorVPD37 = ''
valorVPD38 = ''
valorVPD39 = ''
valor52 = ''
valor53 = ''
valor62 = ''
valor63 = ''
valor71 = ''
valor72 = ''
valor73 = ''
valor79 = ''
valor81 = ''
valor82 = ''
valor83 = ''
valor89 = ''

mapaVp.each {k,v->
  if(k  in  ['11']){
    valorAtivoC += v?.saldoFinal?:0.00
  }
  if(k  in  ['12']){
    valorAtivoNC += v?.saldoFinal?:0.00
  }
  if(k in ['21']){
    valorPassivoC += v?.saldoFinal?:0.00
  }
  if(k in ['22']){
    valorPassivoNC += v?.saldoFinal?:0.00
  }
  if(k in ['23']){
    valorPassivoPL += v?.saldoFinal?:0.00
  }
  if(k in['41']){
    valorVPA41 += v?.saldoFinal?:0.00
  }
  if(k in ['42']){
    valorVPA42 +=v?.saldoFinal?:0.00
  }
  if(k in ['43']){
    valorVPA43 +=v?.saldoFinal?:0.00
  }
  if(k in ['44']){
    valorVPA44 +=v?.saldoFinal?:0.00
  }
  if(k in ['45']){
    valorVPA45 +=v?.saldoFinal?:0.00
  }
  if(k in ['46']){
    valorVPA46 +=v?.saldoFinal?:0.00
  }
  if(k in ['49']){
    valorVPA49 +=v?.saldoFinal?:0.00
  }
  if(k in ['31']){
    valorVPD31 +=v?.saldoFinal?:0.00
  }
  if(k in ['32']){
    valorVPD32 +=v?.saldoFinal?:0.00
  }
  if(k in ['33']){
    valorVPD33 +=v?.saldoFinal?:0.00
  }
  if(k in ['34']){
    valorVPD34 +=v?.saldoFinal?:0.00
  }
  if(k in ['35']){
    valorVPD35 +=v?.saldoFinal?:0.00
  }
  if(k in ['36']){
    valorVPD36 +=v?.saldoFinal?:0.00
  }
  if(k in ['37']){
    valorVPD37 +=v?.saldoFinal?:0.00
  }
  if(k in ['38']){
    valorVPD38 +=v?.saldoFinal?:0.00
  }
  if(k in ['39']){
    valorVPD39 +=v?.saldoFinal?:0.00
  }
  if(k in ['52']){
    valor52 +=v?.saldoFinal?:0.00
  }
  if(k in ['53']){
    valor53 +=v?.saldoFinal?:0.00
  }
  if(k in ['62']){
    valor62 +=v?.saldoFinal?:0.00
  }
  if(k in ['63']){
    valor63 +=v?.saldoFinal?:0.00
  }
  if(k in ['71']){
    valor71 +=v?.saldoFinal?:0.00
  }
  if(k in ['72']){
    valor72 +=v?.saldoFinal?:0.00
  }
  if(k in ['73']){
    valor73 +=v?.saldoFinal?:0.00
  }
  if(k in ['79']){
    valor79 +=v?.saldoFinal?:0.00
  }
  if(k in ['81']){
    valor81 +=v?.saldoFinal?:0.00
  }
  if(k in ['82']){
    valor82 +=v?.saldoFinal?:0.00
  }
  if(k in ['83']){
    valor83 +=v?.saldoFinal?:0.00
  }
  if(k in ['89']){
    valor89 +=v?.saldoFinal?:0.00
  }
}

Ativo = (Numeros.decimal(valorAtivoNC?:'0') + Numeros.decimal(valorAtivoC?:'0'))
Passivo = (Numeros.decimal(valorPassivoC?:'0') + Numeros.decimal(valorPassivoNC?:'0') + Numeros.decimal(valorPassivoPL?:'0'))
imprimir "Passivo: $Passivo"
VPA = Numeros.decimal(valorVPA41?:'0') + Numeros.decimal(valorVPA42?:'0') + Numeros.decimal(valorVPA43?:'0') + Numeros.decimal(valorVPA44?:'0') + Numeros.decimal(valorVPA45?:'0') + Numeros.decimal(valorVPA46?:'0') + Numeros.decimal(valorVPA49?:'0')
VPD = Numeros.decimal(valorVPD31?:'0') + Numeros.decimal(valorVPD32?:'0') + Numeros.decimal(valorVPD33?:'0') + Numeros.decimal(valorVPD34?:'0') + Numeros.decimal(valorVPD35?:'0') + Numeros.decimal(valorVPD36?:'0') + Numeros.decimal(valorVPD37?:'0') +Numeros.decimal(valorVPD38?:'0') + Numeros.decimal(valorVPD39?:'0')
OrcamentoAprov =  Numeros.decimal(valor52?:'0') + Numeros.decimal(valor53?:'0')
OrcamentoExecu =  Numeros.decimal(valor63?:'0') + Numeros.decimal(valor62?:'0')
ControlesDevedores =  Numeros.decimal(valor71?:'0') + Numeros.decimal(valor72?:'0') +  Numeros.decimal(valor73?:'0') + Numeros.decimal(valor79?:'0')
ControlesCredores =   Numeros.decimal(valor81?:'0') + Numeros.decimal(valor82?:'0') +  Numeros.decimal(valor83?:'0') + Numeros.decimal(valor89?:'0')
imprimir "Ativo:$Ativo"

difPatrimonial = (Ativo + VPA) + (VPD + Passivo)
difOrcamento =  OrcamentoAprov + OrcamentoExecu
difControle =  ControlesDevedores + ControlesCredores

//difPatrimonial = numeros.formata(difPatrimonial)

def validacao = ''

validacao = "Foram encontrados saldos desequilibrados entre as Contas Contábeis por Natureza da Informação para geração da MSC-Matriz de Saldos Contábeis na presente data de validação ${dataFim}. "

se(difPatrimonial != 0){
  //imprimir "$difPatrimonial"
  // validacao += "Ativo (1) + VPD(3) - Passivo(2) - VPA(4) :  ${numeros.formata(difPatrimonial)}"
  inconsistencias << [
    " PATRIMONIAL": "ATIVO (1) + VPD (3) - PASSIVO (2) - VPA (4)",
    detalhes:[ 
      "ATIVO": " ${numeros.formata(Ativo?:0.00)}",
      "PASSIVO": " ${numeros.formata(Passivo?:0.00)}",
      "VPA":" ${numeros.formata(VPA?:0.00)}",
      "VPD": " ${numeros.formata(VPD?:0.00)}",
      "DIFERENÇA":" ${numeros.formata(difPatrimonial?:0.00)}" 
    ]
  ]
} 
se(difOrcamento != 0){
  imprimir "$difOrcamento"
  // validacao = "Foram encontrados saldos desequilibrados entre  as Contas Contábeis de Natureza da Informação Orçamentaria para geração da MSC na presente data de validação ${dataFim}. "
  //  validacao += "Orçamento Aprovação (5) - Orçamento Execução (6) :  ${numeros.formata(difOrcamento)}"
  inconsistencias << [
    " ORÇAMENTÁRIA":"ORÇAMENTO APROVAÇÃO (5) - ORÇAMENTO EXECUÇÃO (6)",
    detalhes:[ 
      "ORÇAMENTO APROVAÇÃO": " ${numeros.formata(OrcamentoAprov?:0.00)}",
      "ORÇAMENTO EXECUÇÃO": " ${numeros.formata(OrcamentoExecu?:0.00)}",
      "DIFERENÇA":"${numeros.formata(difOrcamento?:0.00)}" 
    ]
  ]
} 
se( difControle != 0){
  imprimir "$difControle"
  //  def validacao = "Foram encontrados saldos desequilibrados entre  as Contas Contábeis de Natureza da Informação de Controle para geração da MSC na presente data de validação ${dataFim}. "
  //  validacao += "Controles Devedores (7) - Controles Credores (8) :  ${numeros.formata(difControle)}"
  inconsistencias << [
    " CONTROLE": "CONTROLES DEVEDORES (7)  - CONTROLES CREDORES (8)",
    detalhes:[ 
      "CONTROLES DEVEDORES": " ${numeros.formata(ControlesDevedores?:0.00)}",
      "CONTROLES CREDORES": " ${numeros.formata(ControlesCredores?:0.00)}",
      "DIFERENÇA":" ${numeros.formata(difControle?:0.00)}" 
    ]
  ]
} 

imprimir "  ATIVO: $Ativo -- PASSIVO: $Passivo -- VPA:$VPA -- VPD: $VPD " 

//imprimir " $valorVPA41 $valorVPA42 $valorVPA43  $valorVPA44 $valorVPA45 $valorVPA49 " 

script.anexar([titulo: "Verifica equilibrio dos saldos contabéis por Natureza da Informação da MSC-Matriz de Saldos Contábeis",
               validacao: validacao,
               correcao: "Primerio certifique-se que não existem escriturações inconsistentes no período validado, caso existam, por gentileza corrigir e validar novamente o período. Emita o relatório 'Balancete de Verificação' no Contábil (Cloud) com lote de conta corrente SICONFI e analise as diferenças apresentadas. Abaixo listamos causas origens das diferenças:",
               nomeCampoDescricao: "NATUREZA DA INFORMAÇÃO",
               nomeCampoValor: "CÁLCULO REALIZADO",
               inconsistencias: inconsistencias])