// Superávit Controle versus Superávit Financeiro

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

def getTipoDocumento = { param ->
  def tipoLancamento = ""
  switch (param){
    case 'LANCAMENTO_CONTABIL' : tipoLancamento = "Lançamento Contábil" ; break ;
    case 'ESTORNO_LANCAMENTO_CONTABIL' : tipoLancamento = "Estorno do Lançamento Contábil" ; break ;
    case 'LANCAMENTO_ABERTURA' : tipoLancamento = "Lançamento de Abertura" ; break ;
    case 'LANCAMENTO_ENCERRAMENTO' : tipoLancamento = "Lançamento de Encerramento" ; break ;
    case 'SALDO_INICIAL' : tipoLancamento = "Lancamento de Saldos Iniciais" ; break ;
    case 'TRANSFERENCIA_BANCARIA' : tipoLancamento = "Transferencia Bancária" ; break ;
    case 'AJUSTE_BANCARIO' : tipoLancamento = "Ajuste Bancário" ; break ;
    case 'DESPESA_PPA' : tipoLancamento = "Despesas do PPA" ; break ;
    case 'RECEITA_PPA' : tipoLancamento = "Receitas do PPA" ; break ;
    case 'RECEITA_LDO' : tipoLancamento = "Receitas da LDO" ; break ;
    case 'DESPESA_LDO' : tipoLancamento = "Despesas da LDO" ; break ;
    case 'DESPESA_LOA' : tipoLancamento = "Despesa da LOA" ; break ;
    case 'RECEITA_LOA' : tipoLancamento = "Receitas da LOA" ; break ;
    case 'BLOQUEIO' : tipoLancamento = "Bloqueio" ; break ;
    case 'DESBLOQUEIO' : tipoLancamento = "Desbloqueio" ; break ;
    case 'EMPENHO' : tipoLancamento = "Empenho" ; break ;
    case 'ANULACAO_EMPENHO' : tipoLancamento = "Anulação de Empenho" ; break ;
    case 'EM_LIQUIDACAO' : tipoLancamento = "Em Liquidação" ; break ;
    case 'ANULACAO_EM_LIQUIDACAO' : tipoLancamento = "Anulação de Em Liquidação" ; break ;
    case 'LIQUIDACAO' : tipoLancamento = "Liquidação" ; break ;
    case 'ANULACAO_LIQUIDACAO' : tipoLancamento = "Anulação de Liquidação" ; break ;
    case 'PAGAMENTO' : tipoLancamento = "Pagamento" ; break ;
    case 'ANULACAO_PAGAMENTO' : tipoLancamento = "Anulação de Pagamento" ; break ;
    case 'ARRECADACAO_ORCAMENTARIA' : tipoLancamento = "Arrecadação Orçamentária" ; break ;
    case 'ANULACAO_ARRECADACAO_ORCAMENTARIA' : tipoLancamento = "Anulação de Arrecadação Orçamentária" ; break ;
    case 'ARRECADACAO_EXTRA_ORCAMENTARIA' : tipoLancamento = "Arrecadação Extra Orçamentária" ; break ;
    case 'ANULACAO_ARRECADACAO_EXTRA_ORCAMENTARIA' : tipoLancamento = "Anulação de Arrecadação Extra Orçamentária" ; break ;
    case 'DEVOLUCAO_RECEITA' : tipoLancamento = "Devolução da Receita" ; break ;
    case 'LANCAMENTO_RECEITA' : tipoLancamento = "Lançamento da Receita" ; break ;
    case 'ANULACAO_LANCAMENTO_RECEITA' : tipoLancamento = "Anulação de Lançamento da Receita" ; break ;
    case 'PRESTACAO_CONTAS_ADIANTAMENTO' : tipoLancamento = "Prestação de Contas de Adiantamento" ; break ;
    case 'ANULACAO_PRESTACAO_CONTAS_ADIANTAMENTO' : tipoLancamento = "Anulação de Prestação de Contas de Adiantamento" ; break ;
    case 'PROGRAMACAO_FINANCEIRA_RECEITA' : tipoLancamento = "Programação Financeira da Receita" ; break ;
    case 'DIVIDA' : tipoLancamento = "Dívida" ; break ;
    case 'ACRESCIMO_DIVIDA' : tipoLancamento = "Acrescimo da Dívida" ; break ;
    case 'CANCELAMENTO_PRINCIPAL_DIVIDA' : tipoLancamento = "Cancelamento Principal da Dívida" ; break ;
    case 'CANCELAMENTO_JUROS_DIVIDA' : tipoLancamento = "Cancelamento de Juros da Dívida" ; break ;
    case 'CANCELAMENTO_ENCARGOS_DIVIDA' : tipoLancamento = "Cancelamento de Encargos da Dívida" ; break ;
    case 'CREDITO_ORCAMENTARIO' : tipoLancamento = "Crédito Orçamentária" ; break ;
    case 'ALTERACAO_ORCAMENTARIA_RECEITA' : tipoLancamento = "Alteração Orçamentária da Receita" ; break ;
    case 'DESPESA_EXTRA' : tipoLancamento = "Despesa Extra" ; break ;
    case 'ANULACAO_DESPESA_EXTRA' : tipoLancamento = "Anulação da Despesa Extra" ; break ;
    case 'ANULACAO_DOTACAO_ORCAMENTARIA' : tipoLancamento = "Anulação de Dotação Orçamentária" ; break ;
    case 'PROGRAMACAO_FINANCEIRA_DESPESA' : tipoLancamento = "Programação Financeira da Despesa" ; break ;
    case 'PRECATORIO' : tipoLancamento = "Precatório" ; break ;
    case 'ACRESCIMO_PRECATORIO' : tipoLancamento = "Acrescimo do Precatório" ; break ;
    case 'CANCELAMENTO_PRECATORIO' : tipoLancamento = "Cancelamento do Precatório" ; break ;
    case 'INCORPORACAO_JUROS_DIVIDA' : tipoLancamento = "Incorporação de Juros da Dívida" ; break ;
    case 'INCORPORACAO_ENCARGOS_DIVIDA' : tipoLancamento = "Incorporação de Encargos da Dívida" ; break ;
    case 'APLICACAO_BANCARIA' : tipoLancamento = "Aplicação Bancária" ; break ;
    case 'RESGATE_APLICACAO_BANCARIA' : tipoLancamento = "Resgate de Aplicação Bancária" ; break ;
    case 'AJUSTE_BANCARIO' : tipoLancamento = "Ajuste Bancário" ; break ;
    case 'DEPOSITO_BANCARIO' : tipoLancamento = "Deposito Bancário" ; break ;
    case 'SAQUE_BANCARIO' : tipoLancamento = "Saque Bancário" ; break ;
    case 'CONVENIO_RECEBIDO' : tipoLancamento = "Convênio Recebido" ; break ;
    case 'CONVENIO_REPASSADO' : tipoLancamento = "Convênio Repassado" ; break ;
    case 'PRESTACAO_CONTAS_CONVENIO_RECEBIDO' : tipoLancamento = "Prestação de Contas de Convênio Recebido" ; break ;
    case 'PRESTACAO_CONTAS_CONVENIO_REPASSADO' : tipoLancamento = "Prestação de Contas de Convênio Repassado" ; break ;
    case 'ADITIVO_CONVENIO_RECEBIDO' : tipoLancamento = "Aditivo de Convênio Recebido" ; break ;
    case 'ADITIVO_CONVENIO_REPASSADO' : tipoLancamento = "Aditivo de Convênio Repassado" ; break ;
    case 'TRANSFERENCIA' : tipoLancamento = "Transferencia" ; break ;
    case 'DESCONTO_ADIANTAMENTO_FERIAS' : tipoLancamento = "Desconto de Adiantamento de Férias" ; break ;
    case 'DESCONTO_ADIANTAMENTO_13_SALARIO' : tipoLancamento = "Desconto de Adiantamento de 13º Salário" ; break ;
    case 'DESCONTO_ADIANTAMENTO_REMUNERACAO' : tipoLancamento = "Desconto de Adiantamento de Remuneração" ; break ;
    case 'APROPRIACAO_FERIAS' : tipoLancamento = "Apropriação de Férias" ; break ;
    case 'APROPRIACAO_13_SALARIO' : tipoLancamento = "Apropriação do 13º Salário" ; break ;
    case 'APROPRIACOES_DIVERSAS' : tipoLancamento = "Apropriações Diversas" ; break ;
    case 'BAIXA_APROPRIACAO_FERIAS' : tipoLancamento = "Baixa de Apropriação de Férias" ; break ;
    case 'BAIXA_APROPRIACAO_13_SALARIO' : tipoLancamento = "Baixa de Apropriação do 13º Salário" ; break ;
    case 'BAIXA_APROPRIACOES_DIVERSAS' : tipoLancamento = "Baixa de Apropriações Diversas" ; break ;
    case 'INSCRICAO_DIVIDA_ATIVA' : tipoLancamento = "Inscrição da Dívida Ativa" ; break ;
    case 'CANCELAMENTO_DIVIDA_ATIVA' : tipoLancamento = "Cancelamento da Dívida Ativa" ; break ;
    case 'PRESCRICAO_DIVIDA_ATIVA' : tipoLancamento = "Prescrição da Dívida Ativa" ; break ;
    case 'CONTRATACAO' : tipoLancamento = "Contratação" ; break ;
    case 'RESCISAO_CONTRATACAO' : tipoLancamento = "Rescisão da Contratação" ; break ;
    case 'ADITIVO_CONTRATO' : tipoLancamento = "Aditivo de Contrato" ; break ;
    case 'APOSTILAMENTO_CONTRATO' : tipoLancamento = "Apostilamento de Contrato" ; break ;
    default: tipoLancamento = "N/A" ;
  }
  return tipoLancamento
}


def getEspecificacaoTCE = { espec -> 
  
  
  switch(espec.toString()) {
    case'17000000' : return '17000000 - OUTRAS TRANSFERÊNCIAS DE CONVÊNIOS OU INSTRUMENTOS CONGÊNERES DA UNIÃO';
    case'15000000' : return '15000000 - RECURSOS NÃO VINCULADOS DE IMPOSTOS';
    case'17060000' : return '17060000 - TRANSFERÊNCIA ESPECIAL DA UNIÃO';
    case'15010000' : return '15010000 - OUTROS RECURSOS NÃO VINCULADOS';
    case'17530000' : return '17530000 - RECURSOS PROVENIENTES DE TAXAS, CONTRIBUIÇÕES E PREÇOS PÚBLICOS';
    case'15690000' : return '15690000 - OUTRAS TRANSFERÊNCIAS DO FNDE';
    case'17040000' : return '17040000 - TRANSFERÊNCIAS DA UNIÃO REFERENTES A COMPENSAÇÕES FINANCEIRAS PELA EXPLORAÇÃO DE RECURSOS NATURAIS';
    case'15500000' : return '15500000 - TRANSFERÊNCIA DO SALÁRIO-EDUCAÇÃO';
    case'15520000' : return '15520000 - TRANSFERÊNCIAS DE RECURSOS DO FNDE REFERENTES AO PROGRAMA NACIONAL DE ALIMENTAÇÃO ESCOLAR (PNAE)';
    case'15730000' : return '15730000 - ROYALTIES DO PETRÓLEO E GÁS NATURAL VINCULADOS À EDUCAÇÃO';
    case'15400000' : return '15400000 - TRANSFERÊNCIAS DO FUNDEB - IMPOSTOS E TRANSFERÊNCIAS DE IMPOSTOS';
    case'15001001' : return '15001001 - RECURSO NÃO VINCULADO DE IMPOSTOS - APLICAÇÃO 25% EDUCAÇÃO';
    case'17990000' : return '17990000 - OUTRAS VINCULAÇÕES LEGAIS';
    case'16600000' : return '16600000 - TRANSFERÊNCIA DE RECURSOS DO FUNDO NACIONAL DE ASSISTÊNCIA SOCIAL - FNAS';
    case'17050000' : return '17050000 - TRANSFERÊNCIAS DOS ESTADOS REFERENTES A COMPENSAÇÕES FINANCEIRAS PELA EXPLORAÇÃO DE RECURSOS NATURAIS';
    case'17500000' : return '17500000 - RECURSOS DA CONTRIBUIÇÃO DE INTERVENÇÃO DE DOMÍNIO ECONÔMICO - CIDE';
    case'17510000' : return '17510000 - RECURSOS DA CONTRIBUIÇÃO PARA O CUSTEIO DO SERVIÇO DE ILUMINAÇÃO PÚBLICA';
    case'17520000' : return '17520000 - RECURSOS VINCULADOS AO TRÂNSITO';
    case'16310000' : return '16310000 - TRANSFERÊNCIAS DO GOVERNO FEDERAL REFERENTES A CONVÊNIOS E INSTRUMENTOS CONGÊNERES VINC. À SAÚD';
    case'17490000' : return '17490000 - OUTRAS VINCULAÇÕES DE TRANSFERÊNCIAS';
    case'15530000' : return '15530000 - TRANSFERÊNCIAS DE RECURSOS DO FNDE REFERENTES AO PROGRAMA DE APOIO AO TRANSPORTE ESCOLAR (PNATE)';
    case'15410000' : return '15410000 - TRANSFERÊNCIAS DO FUNDEB - COMPLEMENTAÇÃO DA UNIÃO - VAAF';
    case'15420000' : return '15420000 - TRANSFERÊNCIAS DO FUNDEB - COMPLEMENTAÇÃO DA UNIÃO - VAAT';
    case'16350000' : return '16350000 - ROYALTIES DO PETRÓLEO E GÁS NATURAL VINCULADOS À SAÚDE';
    case'15001002' : return '15001002 - RECURSO NÃO VINCULADO DE IMPOSTOS - APLICAÇÃO 15% SAÚDE';
    case'18690000' : return '18690000 - Outros Recursos Extraorçamentários';
    default : return "${espec} - ";
  }
  
}

def mascaraEscrituracaoFiltro = [
  "1", 
  "2", 
  "6221301", 
  "6311",
  "6315",
  "6316",
  "63171",
  "8211101",
  "8211102"
]
def filterBL = "(conta.mascara like '".concat(mascaraEscrituracaoFiltro.join("*' or conta.mascara like '")).concat("*')")
filterBL += " and conta.tipo = 'A'"
def mapRecurso = [:]

def getUltimoDiaMes = { mes, ano ->
  mes = mes.toInteger();
  ano = ano.toInteger();
  return ultimoDia = (mes == 12 ? (Datas.data(ano,mes,31)) : (Datas.data(ano,(mes+1),1) - 1.dia) )
}

def config = [
  "exercicio": params.exercicio,
  "entidadeId": params.entidadeId,
  "configuracaoPlanoContasId": params.planoContasId,
  "dataInicial": params.dataInicial,
  "dataFinal": params.dataFinal
]

def configRC = [
  "exercicio": params.exercicio,
  "entidadeId": params.entidadeId,
  "configuracaoPlanoContasId": params.planoContasId
]


def fonteBalanceteDinamicoContaCorrente = Dados.contabilidade.v1.balanceteDinamicoContaCorrente.busca(
  campos: "totalCredito, saldoAnterior, saldoAtual, totalDebito, contasCorrentes(saldoAnterior, totalDebito, totalCredito, saldoAtual, contaCorrente(lote, descricao, componentes(posicao, propriedade, valor))), conta(mascara, id, mascaraFormatada, mascaraReduzida)",
  criterio: filterBL.concat(" and lote = 'Gerencial'"),
  parametros: config)
imprimir "linha232"
for(items in fonteBalanceteDinamicoContaCorrente){ 
  imprimir "contacorrente: $items.contasCorrentes"
  def contaCorrenteValidacao = items.contasCorrentes.findAll{
    it.contaCorrente.lote == 'Gerencial' && 
      //it.contaCorrente.descricao != "1-Célula da Receita" && 
      it.contaCorrente.componentes.find{it.propriedade in ['Núm. recurso']}
  } 
  imprimir "contaCorrenteValidacao $contaCorrenteValidacao"

  for(cc in contaCorrenteValidacao){
    def keyRecurso = cc.contaCorrente.componentes.find{it.propriedade in ['Núm. recurso']}?.valor?:"00000000"
    imprimir "keyRecurso: $keyRecurso"
    
    if(keyRecurso == "000"){
      imprimir "keyRecurso : ${keyRecurso} == ${JSON.escrever(cc)}"
    }
    if(!mapRecurso[keyRecurso]){
      mapRecurso[keyRecurso] = [
        "superavitCtrl"   : (items.conta.mascara =~/^8211101.*|8211102.*/) ? (cc.saldoAtual*-1) : 0.00,
        "ativoFinanc"     : (items.conta.mascara =~/^1.*/) ? cc.saldoAtual : 0.00,
        "passivoFinanc"   : (items.conta.mascara =~/^2.*/) ? (cc.saldoAtual*-1) : 0.00,
        "passivoOrcam"    : (items.conta.mascara =~/^6221301.*|^6311.*|^6315.*|^6316.*|^63171.*/) ? (cc.saldoAtual * -1) : 0.00,
        "superavitFinanc" : 0.00,
        "superavitDif"    : 0.00,
        //"contas"          : [:]
      ]
    }else{
      mapRecurso[keyRecurso] << [
        "ativoFinanc"   : mapRecurso[keyRecurso].ativoFinanc + ((items.conta.mascara =~/^1.*/) ? cc.saldoAtual : 0.00),
        "passivoFinanc" : mapRecurso[keyRecurso].passivoFinanc + ((items.conta.mascara =~/^2.*/) ? (cc.saldoAtual*-1) : 0.00),
        "passivoOrcam"  : mapRecurso[keyRecurso].passivoOrcam +  ((items.conta.mascara =~/^6221301.*|^6311.*|^6315.*|^6316.*|^63171.*/) ? (cc.saldoAtual*-1) : 0.00),
        "superavitCtrl" : mapRecurso[keyRecurso].superavitCtrl +  ((items.conta.mascara =~/^8211101.*|8211102.*/) ? (cc.saldoAtual*-1) : 0.00)
      ]
    }
    //if(items.conta.mascara =~/^1.*|^2.*|^6221301.*|^6311.*|^6315.*|^6316.*|^63171.*|^8211101.*|8211102.*/){
    //  if(!mapRecurso[keyRecurso].contas[items.conta.id]){
    //    mapRecurso[keyRecurso].contas[items.conta.id] = items.conta
    //  }
    //}
  }
}

def listaValidacaoMacro = []
mapRecurso.sort{it.key}.each{
  mapRecurso[it.key].put('superavitFinanc', mapRecurso[it.key].ativoFinanc - mapRecurso[it.key].passivoFinanc - mapRecurso[it.key].passivoOrcam)
  mapRecurso[it.key].put('superavitDif' ,  mapRecurso[it.key].superavitCtrl - mapRecurso[it.key].superavitFinanc)
  if(mapRecurso[it.key].superavitDif != 0.00){
    linha =  "${getEspecificacaoTCE(it.key)}||"
    linha += "${numeros.formata(BigDecimal.valueOf(mapRecurso[it.key].superavitCtrl))}|" 
    linha += "${numeros.formata(BigDecimal.valueOf(mapRecurso[it.key].superavitFinanc))}|" 
    linha += "${numeros.formata(BigDecimal.valueOf(mapRecurso[it.key].superavitDif))}"
    listaValidacaoMacro.add(linha)
  }
  
}

def mapCausaOrigem = [:]

if(listaValidacaoMacro.size() > 0){
  def especificacoesCausaOrigem = mapRecurso.findAll{it.value.superavitDif != 0.00}.keySet()
  def fonteRegistroContabil = Dados.contabilidade.v1.registroContabil.busca(
    campos: "valor, data, tipo, identificacao, historico,documento(documentoEscrituracaoId,tipo), registroContabilId, id, contasCorrentes(componentes(posicao, propriedade, valor), lote, descricao, tipo, valor, chaveContaCorrente), conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel), exercicio(ano), configuracao(id, descricao)",
    criterio: filterBL.concat(" and data >= ${params.dataInicial} and data <= ${params.dataFinal} and contasCorrentes.lote = 'Gerencial'"),
    //TODO : tentar filtrar depois de componentes.valor like '_${items.key}*'
    parametros : configRC)
  for(RC in fonteRegistroContabil){
    def contaCorrenteValidacao = RC.contasCorrentes.findAll{
      it.lote == 'Gerencial' && 
        it.descricao != "1-Célula da Receita" && 
        it.componentes.find{it.propriedade in ['Núm. recurso']}
    }
    for(cc in contaCorrenteValidacao){
      def chaveEspecificacao = cc.componentes.find{it.propriedade in ['Núm. recurso']}?.valor?:"00000000"
      if(!especificacoesCausaOrigem.contains(chaveEspecificacao)){
        continue
      }
      def idDoc = RC.documento.tipo == "SALDO_INICIAL" ? "1" : RC.documento.documentoEscrituracaoId
      keyMap = "${chaveEspecificacao}_${idDoc}"
      if(!mapCausaOrigem[keyMap]){
        mapCausaOrigem[keyMap] = [
          "dataLançamento"         : RC.data,
          "tipoDocumento"          : getTipoDocumento(RC.documento.tipo),
          "tipoLancamento"         : RC.tipo,
          "idDocumentoEscrituracao": idDoc,
          "especificacao"          : chaveEspecificacao,
          "historico"              : RC.historico,
          "superavitCtrl"          : (RC.conta.mascara =~/^8211101.*|8211102.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00,
          "ativoFinanc"            : (RC.conta.mascara =~/^1.*/) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00,
          "passivoFinanc"          : (RC.conta.mascara =~/^2.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00,
          "passivoOrcam"           : (RC.conta.mascara =~/^6221301.*|^6311.*|^6315.*|^6316.*|^63171.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00,
          "superavitFinanc"        : 0.00,
          "superavitDif"           : 0.00,
          "documentos"             : []
        ]
      }else{
        mapCausaOrigem[keyMap] << [
          "ativoFinanc"   : mapCausaOrigem[keyMap].ativoFinanc + ((RC.conta.mascara =~/^1.*/) ? (cc.tipo == "D" ? cc.valor : cc.valor*-1) : 0.00),
          "passivoFinanc" : mapCausaOrigem[keyMap].passivoFinanc + ((RC.conta.mascara =~/^2.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00),
          "passivoOrcam"  : mapCausaOrigem[keyMap].passivoOrcam +  ((RC.conta.mascara =~/^6221301.*|^6311.*|^6315.*|^6316.*|^63171.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00),
          "superavitCtrl" : mapCausaOrigem[keyMap].superavitCtrl +  ((RC.conta.mascara =~/^8211101.*|8211102.*/) ? (cc.tipo == "C" ? cc.valor : cc.valor*-1) : 0.00)
        ]
      }
      mapCausaOrigem[keyMap].documentos << RC
    }
  }
  for(it in mapCausaOrigem.sort{Integer.valueOf(it.value.especificacao)}){ 
    mapCausaOrigem[it.key].put('superavitFinanc', mapCausaOrigem[it.key].ativoFinanc - mapCausaOrigem[it.key].passivoFinanc - mapCausaOrigem[it.key].passivoOrcam)
    mapCausaOrigem[it.key].put('superavitDif' ,  mapCausaOrigem[it.key].superavitCtrl - mapCausaOrigem[it.key].superavitFinanc)
    if(it.value.superavitDif != 0.00){
      def linha = [descricao: it.value.tipoDocumento,
                   valor: it.value.dataLançamento.formatar("dd/MM/yyyy"),
                   detalhes: ["Id doc.": "${it.value.idDocumentoEscrituracao}",
                              "Especificação": "$it.value.especificacao",
                              // "Conta corrente": "$it.value.descricao ($it.value.lote)",
                              "Superávit Controle": numeros.formata(it.value.superavitCtrl),
                              "Superávit Financeiro": numeros.formata(it.value.superavitFinanc),
                              "Diferença": numeros.formata(it.value.superavitDif), 
                              "Histórico": it.value.historico]]
      inconsistencias << linha
    }
  }
}

def validacao = "Foram encontrados saldos desequilibrados entre Superávit controle (8211101+8211102) e Superávit financeiro (1-2-(6221301+6311+6315+6316+63171)) na presente data da validação ${dataFim}.[SC1]"
validacao += listaValidacaoMacro.join('[SC1]')


script.anexar([titulo: "Superávit Controle versus Superávit Financeiro",
               validacao: validacao,
               correcao: "Emita o relatório 'Balancete de Verificação' no Contábil (Cloud) e analise as diferenças apresentadas. Abaixo listamos possíveis causas origens das diferenças:",
               nomeCampoDescricao: "Documento",
               nomeCampoValor: "Data",
               inconsistencias: inconsistencias])