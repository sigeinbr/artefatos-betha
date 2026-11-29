def script = importar "vdc.script"
def numeros = importar "vdc.numeros"
def mValidacaoMicro = [:]
def params = script.resolver(parametros)
params.put('dataInicial',Datas.data(params.exercicio,1,1).format('yyyy-MM-dd'))
def listaValidacaoMacro = []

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

def ultimoDiaMes = { mes, ano ->
  return "${mes}".toInteger() == 12 ? Datas.data("${ano}".toInteger(), "${mes}".toInteger(), 31) : (Datas.data("${ano}".toInteger(), ("${mes}".toInteger() + 1), 1) - 1.dia)
}

def inconsistencias = []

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
    default: tipoLancamento = param ;
  }
  return tipoLancamento
}

def valorPassivoFinanceiroOrcamentario = 0;
def valorPassivoFinanceiroPatrimonial  = 0;

def getFilterContas = { param, criterio = 'like', operador = 'or' ->
  def criterios = param.collect { "conta.mascara ${criterio} '$it*'" }
  return criterios ? "(${criterios.join(" $operador ")})" : ""
}

mapaPrincipal = [:]
def contasPFOrcamentario = ['6221302','6221303','6221306','6221307','6312','6313','6321','6327','63172']
def contasPFPatrimonial = ['21','22']
def contasPFPatrimonialExceto = ['2188','2288','2181','2288','2189197','212110205','2189201'] //* @CON-123305: Adicionada conta de exceção
def filtroBalancetePFO = getFilterContas(contasPFOrcamentario)
def filtroBalancetePFP = getFilterContas(contasPFPatrimonial)
def filtroBalancetePFPExceto = getFilterContas(contasPFPatrimonialExceto,'not like','and')

// println "filtroBalancetePFO : ${filtroBalancetePFO}"
// println "filtroBalancetePFP : ${filtroBalancetePFP}"
// println "filtroBalancetePFPExceto : ${filtroBalancetePFPExceto}"


def buscarTotalizadoresPeloBalanceteDinamico = { filtro , tipo = "ORCAMENTARIO" -> 
  def criterio = "conta.tipo = 'A' and ${filtro}"
  // println "criterio: ${criterio}" 
  def fonteBalancete = Dados.contabilidade.v1.balanceteDinamico.busca(
    campos: "totalCredito, totalDebito, saldoAtual, saldoAnterior, conta(mascara, mascaraFormatada, id, descricao, tipo)",
    criterio: criterio,
    parametros: config
  )
  for(balancete in fonteBalancete){
    if(tipo == "ORCAMENTARIO"){
      // println JSON.escrever(["tipo": tipo,"conta": balancete.conta.mascara,"saldo": balancete.saldoAtual])
      valorPassivoFinanceiroOrcamentario += balancete.saldoAtual
    }
    if(tipo == "PATRIMONIAL"){
      // println JSON.escrever(["tipo": tipo,"conta": balancete.conta.mascara,"saldo": balancete.saldoAtual])
      valorPassivoFinanceiroPatrimonial += balancete.saldoAtual
    }
  }
}

def buscarTotalizadoresPeloBalanceteDinamicoContaCorrente = { filtro , tipo = 'PATRIMONIAL' -> 
  def criterio = "conta.tipo = 'A' and ${filtro}"
  def fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteComSaldo.busca(
    campos: "contasCorrentes(saldoAtual, totalCredito, totalDebito, saldoAnterior, contaCorrente(componentes(posicao, propriedade, valor), lote, descricao)),conta(id,mascara,descricao)",
    criterio: criterio,
    parametros: config
  )
  
  for(balancete in fonteBalancete){
    def ccPCASP =  balancete.contasCorrentes.findAll{it.contaCorrente.descricao == 'Indicador de superávit financeiro'}
    for(cc in ccPCASP){
      def superavit = cc.contaCorrente.componentes.first()
      if(superavit.valor == "P") continue;
      valorPassivoFinanceiroPatrimonial += cc.saldoAtual
      // println JSON.escrever(["tipo": tipo,"conta": balancete.conta.mascara,"saldo": cc.saldoAtual])
    }
  }
}

def buscarValidacaoMicroPassivoFinanceiroOrcamentario = {
  def criterio = "conta.tipo = 'A' and ${filtroBalancetePFO}"
  for(mes in 1..params.dataFinal.subTexto(5,2).toInteger()){
    def ftDataInicial = Datas.data(params.exercicio,mes,1).format('yyyy-MM-dd')
    def ftDataFinal = ultimoDiaMes(mes,params.exercicio).format('yyyy-MM-dd')
    // println criterio.concat(" and data >= '$ftDataInicial' and data <= '$ftDataFinal'")
    def fonteRegistroContabil = Dados.contabilidade.v1.registroContabil.busca(
      campos: "historico, tipo, data, valor, documento(id, tipo, documentoOrigemId, tipoSubdocumento, subdocumentoOrigemId, documentoEscrituracaoId, documentoEscrituracaoNumeroControle, estorno), conta(mascara, id, mascaraFormatada, descricao, tipo), exercicio(ano), entidade(id)",
      criterio: criterio.concat(" and data >= '$ftDataInicial' and data <= '$ftDataFinal'"),
      parametros: configRC
    )
    for(registro in fonteRegistroContabil){
      def documentoOrigemId = registro.documento.tipo == "SALDO_INICIAL" ? "1" : registro.documento.documentoOrigemId
      def key = [
        "documentoTipo": registro.documento.tipo,
        "data": registro.data.format('dd/MM/yyyy'),
        "documentoId": documentoOrigemId,
      ]
      mValidacaoMicro.get(key,[
        "documentoTipo": registro.documento.tipo,
        "data": registro.data,
        "documentoId": documentoOrigemId,
        "historico": registro.historico,
        "valorOrcamentario": [
          "D": 0,
          "C": 0,
          "saldo": 0
        ],
        "valorPatrimonial": [
          "D": 0,
          "C": 0,
          "saldo": 0
        ],
      ])
      mValidacaoMicro.get(key).valorOrcamentario[registro.tipo] += registro.valor
    }
    // break
  }
}


def buscarValidacaoMicroPassivoFinanceiroPatrimonial = {
  def criterio = "conta.tipo = 'A' and ${filtroBalancetePFP} and ${filtroBalancetePFPExceto}"
  for(mes in 1..params.dataFinal.subTexto(5,2).toInteger()){
    def ftDataInicial = Datas.data(params.exercicio,mes,1).format('yyyy-MM-dd')
    def ftDataFinal = ultimoDiaMes(mes,params.exercicio).format('yyyy-MM-dd')
    // println criterio.concat(" and data >= '$ftDataInicial' and data <= '$ftDataFinal'")
    def fonteContaCorrenteRegistroContabil = Dados.contabilidade.v1.contaCorrenteRegistroContabil.busca(
      campos: "componentes(posicao,propriedade,valor),tipo, data, valor, descricao, lote, documento(id, tipo, documentoOrigemId, tipoSubdocumento, subdocumentoOrigemId, documentoEscrituracaoId, documentoEscrituracaoNumeroControle, estorno), conta(id, mascara), exercicio(ano), entidade(id), historico, identificacao",
      criterio: criterio.concat(" and data >= '$ftDataInicial' and data <= '$ftDataFinal' and lote = 'PCASP' and descricaoContaCorrente = 'Indicador de superávit financeiro'"),
      parametros: configRC
    )
    for(registro in fonteContaCorrenteRegistroContabil){
      if(registro.componentes.first().valor == "P") continue;
      // println registro
      def documentoOrigemId = registro.documento.tipo == "SALDO_INICIAL" ? "1" : registro.documento.documentoOrigemId
      def key = [
        "documentoTipo": registro.documento.tipo,
        "data": registro.data.format('dd/MM/yyyy'),
        "documentoId": documentoOrigemId,
      ]
      mValidacaoMicro.get(key,[
        "documentoTipo": registro.documento.tipo,
        "data": registro.data,
        "documentoId": documentoOrigemId,
        "historico": registro.historico,
        "valorOrcamentario": [
          "D": 0,
          "C": 0,
          "saldo": 0
        ],
        "valorPatrimonial": [
          "D": 0,
          "C": 0,
          "saldo": 0
        ],
      ])
      mValidacaoMicro.get(key).valorPatrimonial[registro.tipo] += registro.valor
    }
  }
}

def ent = Dados.contabilidade.v1.entidades.busca(campos: "uf",criterio:"id = ${contextoExecucao.idEntidade}",primeiro:true)
if(ent.uf == "SC"){
  buscarTotalizadoresPeloBalanceteDinamico("${filtroBalancetePFO}",'ORCAMENTARIO')
  buscarTotalizadoresPeloBalanceteDinamicoContaCorrente("${filtroBalancetePFP} and ${filtroBalancetePFPExceto}",'PATRIMONIAL')
}


// valorPassivoFinanceiroOrcamentario = valorPassivoFinanceiroOrcamentario.abs()
// valorPassivoFinanceiroPatrimonial = valorPassivoFinanceiroPatrimonial.abs()
def isValidacaoMicro = (valorPassivoFinanceiroOrcamentario.abs() - valorPassivoFinanceiroPatrimonial.abs()) != 0

if(isValidacaoMicro){
  buscarValidacaoMicroPassivoFinanceiroOrcamentario()
  buscarValidacaoMicroPassivoFinanceiroPatrimonial()
}

// mValidacaoMicro.each{ imprimir it.value }
def lValidacaoMicro = mValidacaoMicro
.values()
.collect { it ->
  def orc = it.valorOrcamentario
  def pat = it.valorPatrimonial
  def saldoOrc = (orc.C ?: 0) - (orc.D ?: 0)
  def saldoPat = (pat.C ?: 0) - (pat.D ?: 0)
  def saldoFinal = saldoOrc - saldoPat
  orc.saldo = saldoOrc
  pat.saldo = saldoPat
  it.documentoTipo = getTipoDocumento(it.documentoTipo)
  it + [saldoFinal: saldoFinal] // anexa o saldoFinal ao map
}
.findAll { it.saldoFinal != 0 }


if(!lValidacaoMicro.isEmpty()){
  lValidacaoMicro = lValidacaoMicro.sort{ a,b -> 
    a.data <=> b.data ?:
    a.documentoTipo <=> b.documentoTipo ?:
    Integer.valueOf("${a?.documentoId?:0}") <=> Integer.valueOf("${b?.documentoId?:0}") 
  }
  for(val in lValidacaoMicro){
    //imprimir JSON.escrever(val)
    inconsistencias << [ 
      descricao: val.data.format('dd/MM/yyyy'),
      valor: val.documentoTipo,
      detalhes: [ 
        "Id Doc": val.documentoId,
        "Passivo financeiro orçamentário": "${numeros.formata(val.valorOrcamentario.saldo)} ${val.valorOrcamentario.saldo >= 0 ? 'C' : 'D'}",
        "Passivo financeiro patrimonial": "${numeros.formata(val.valorPatrimonial.saldo)} ${val.valorPatrimonial.saldo >= 0 ? 'C' : 'D'}",
        "Diferença": "${numeros.formata(val.saldoFinal.abs())} ${val.saldoFinal >= 0 ? 'C' : 'D'}",
        "Histórico": val.historico
      ] 
    ]
  }
}


listaValidacaoMacro.add("Passivo financeiro orçamentário: ${numeros.formata(valorPassivoFinanceiroOrcamentario.abs())} ${valorPassivoFinanceiroOrcamentario >= 0 ? 'C' : 'D'}")
listaValidacaoMacro.add("Passivo financeiro patrimonial: ${numeros.formata(valorPassivoFinanceiroPatrimonial.abs())} ${valorPassivoFinanceiroPatrimonial >= 0 ? 'C' : 'D'}")
listaValidacaoMacro.add("Diferença: ${numeros.formata((valorPassivoFinanceiroOrcamentario.abs() - valorPassivoFinanceiroPatrimonial.abs()).abs())} ${(valorPassivoFinanceiroOrcamentario.abs() - valorPassivoFinanceiroPatrimonial.abs()) >= 0 ? 'C' : 'D'}")

def validacao = "Encontrado desequilíbrio entre o passivo financeiro orçamentário (contas 6221302, 6221303, 6221306, 6221307, 6312, 6313, 6321, 6327 e 63172) e o patrimonial (contas 2F (exceto 2188, 2288, 2181, 2288, 2189197 e 212110205)). Veja abaixo:[#]"
validacao += listaValidacaoMacro.join('[#]')

script.anexar([titulo: "Saldo do passivo financeiro patrimonial x orçamentário",
               validacao: validacao,
               correcao: "Realizar os lançamentos (correções) contábeis necessários afim de que não haja o desequilíbrio citado. Abaixo listamos possíveis causas origens das diferenças:",
               nomeCampoDescricao: "Data",
               nomeCampoValor: "Documento",
               inconsistencias: inconsistencias])