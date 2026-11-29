try{

  fonteDados = importar "vdc.fonte.dados"
  script = importar "vdc.script"
  numeros = importar "vdc.numeros"
  criterios = importar "vdc.criterios"
  mapCausaOrigem = [:]

  def limit = 100;

  def ultimoDiaMes = { mes, ano ->
    mes = mes.toInteger();
    ano = ano.toInteger();
    if(mes == 12){
      ultimoDia = Datas.data(ano,mes,31)
    }else{
      ultimoDia = (Datas.data(ano,(mes+1),1) - 1.dia)
    }
    return ultimoDia
  }

  def criarSaldoInicialFisica = { conta, data, valor ->
    keyReg = [
      "idDocumento": "1",
      "tpRegistro" : "Lançamento de Saldos Iniciais",
      "data"       : data.format('dd/MM/yyyy'),
      "conta"      : conta
    ]

    if(!mapCausaOrigem[keyReg]){
      mapCausaOrigem[keyReg] = [
        "movtoFisica"   : valor,
        "movtoContabil" : 0.00,
        "diferenca"     : 0.00,
        "nroEmp"        : 0,
        "anoEmp"        : 0
      ]
    }else{
      mapCausaOrigem[keyReg] << [
        "movtoFisica" : mapCausaOrigem[keyReg].movtoFisica + valor
      ]
    }

  }

  def params = script.resolver(parametros)
  def mesFinal = params.dataFinal.substring(5,7).toInteger();

  //? CON-111956: Regra para dotações iniciais e alterações orçamentárias
  dadosExtratoDespesas = [];

  EXTRUTURA_SALDOS_MICRO = [
    "items" : ['EMPENHO': [:], 'COMPLEMENTO_EMPENHO': [:], 'ANULACAO_EMPENHO': [:], 'LIQUIDACAO': [:], 'ANULACAO_LIQUIDACAO': [:], 'PAGAMENTO': [:], 'ANULACAO_PAGAMENTO': [:], 'DOTACAO_INICIAL': [:], 'BLOQUEIO': [:], 'DESBLOQUEIO': [:], 'CREDITO_ORCAMENTARIO': [:], 'ORIGEM_CREDITO_ORCAMENTARIO': [:], 'RESERVA_DESPESA': [:], 'LIBERACAO_DESPESA': [:]]
  ]

  def EXTRUTURA_SALDOS = [
    "5311" : [
      "descricao": "531100000 - RP NÃO PROCESSADOS INSCRITOS",
      "tipoConciliacao": "Restos a Pagar Não Processados Inscritos no Exercício",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "5312" : [
      "descricao": "531200000 - RP NÃO PROCESSADOS - EXERCÍCIOS ANTERIORES",
      "tipoConciliacao": "Restos a Pagar Não Processados Inscritos em Exercícios Anteriores",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "5321" : [
      "descricao": "532100000 - RP PROCESSADOS - INSCRITOS",
      "tipoConciliacao": "Restos a Pagar Processados Inscritos no Exercício",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "5322" : [
      "descricao": "532200000 - RP PROCESSADOS - EXERCÍCIOS ANTERIORES",
      "tipoConciliacao": "Restos a Pagar Processados Inscritos em Exercícios Anteriores",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "6221301" : [
      "descricao": "622130100/6221302 - CRÉDITO EMPENHADO A LIQUIDAR/EM LIQUIDAÇÃO",
      "tipoConciliacao": "Empenhado A Liquidar/Em Liquidação",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "6221302" : [
      "descricao": "622130100/6221302 - CRÉDITO EMPENHADO A LIQUIDAR/EM LIQUIDAÇÃO",
      "tipoConciliacao": "Empenhado A Liquidar/Em Liquidação",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "6221303" : [
      "descricao": "622130300 - CRÉDITO EMPENHADO LIQUIDADO A PAGAR",
      "tipoConciliacao": "Empenhado Liquidado A Pagar",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "6221304" : [
      "descricao": "622130400 - CRÉDITO EMPENHADO LIQUIDADO PAGO",
      "tipoConciliacao": "Empenhado Pago",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "6311" : [
      "descricao": "631100000 - RP NÃO PROCESSADOS A LIQUIDAR / 631200000 - RP NÃO PROCESSADOS EM LIQUIDAÇÃO",
      "tipoConciliacao": "Restos a Pagar Não Processados A Liquidar/Em Liquidação",
      "contabil": 0.00,
      "fisico": 0.00
    ], 
    "6312" : [
      "descricao": "631100000 - RP NÃO PROCESSADOS A LIQUIDAR / 631200000 - RP NÃO PROCESSADOS EM LIQUIDAÇÃO",
      "tipoConciliacao": "Restos a Pagar Não Processados A Liquidar/Em Liquidação",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "6313" : [
      "descricao": "631300000 RP NÃO PROCESSADOS LIQUIDADOS A PAGAR",
      "tipoConciliacao": "Restos a Pagar Não Processados Liquidado A Pagar",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "6314" : [
      "descricao": "631400000 - RP NÃO PROCESSADOS PAGOS",
      "tipoConciliacao": "Restos a Pagar Não Processados Pago",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "6319" : [
      "descricao": "631900000 - RP NÃO PROCESSADOS CANCELADOS",
      "tipoConciliacao": "Restos a Pagar Não Processados Cancelado",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "6321" : [
      "descricao": "632100000 - RP PROCESSADOS A PAGAR",
      "tipoConciliacao": "Restos a Pagar Processados A Pagar",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "6322" : [
      "descricao": "632200000 - RP PROCESSADOS PAGOS",
      "tipoConciliacao": "Restos a Pagar Processados Pago",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "6329" : [
      "descricao": "632900000 - RP PROCESSADOS CANCELADOS",
      "tipoConciliacao": "Restos a Pagar Processados Cancelado",
      "contabil": 0.00,
      "fisico": 0.00
    ],

    //? CON-111956: Regra para dotações iniciais e alterações orçamentárias
    "5221101" : [
      "descricao": "522110100 - CRÉDITO INICIAL",
      "tipoConciliacao": "Crédito Inicial",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "52212" : [
      "descricao": "522120000/522190101/522190201 - DOTAÇÃO ADICIONAL POR TIPO DE CRÉDITO/ACRÉSCIMO",
      "tipoConciliacao": "Dotação Adicional por Tipo de Crédito/Acréscimo",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "52219" : [
      "descricao": "522190000 - CANCELAMENTO/REMANEJAMENTO DE DOTAÇÃO",
      "tipoConciliacao": "Cancelamento/Remanejamento de Dotação",
      "contabil": 0.00,
      "fisico": 0.00
    ],
    "62212" : [
      "descricao": "622120000 - CRÉDITO INDISPONÍVEL",
      "tipoConciliacao": "Crédito Indisponível",
      "contabil": 0.00,
      "fisico": 0.00
    ]
  ]

  def getTipoDocumento = { param ->
    def tipoLancamento = ""
    switch (param){
      case 'LANCAMENTO_CONTABIL' : tipoLancamento = "Lançamento Contábil" ; break ;
      case 'ESTORNO_LANCAMENTO_CONTABIL' : tipoLancamento = "Estorno do Lançamento Contábil" ; break ;
      case 'LANCAMENTO_ABERTURA' : tipoLancamento = "Lançamento de Abertura" ; break ;
      case 'SALDO_INICIAL' : tipoLancamento = "Lançamento de Saldos Iniciais" ; break ;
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
      case 'COMPLEMENTO_EMPENHO' : tipoLancamento = "Complemento de Empenho" ; break ;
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
      case 'CREDITO_ORCAMENTARIO' : tipoLancamento = "Crédito Orçamentário" ; break ;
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

      //? CON-111956: Regra para dotações iniciais e alterações orçamentárias
      case 'DESPESA_INICIAL': tipoLancamento = "Despesa da LOA"; break; // Despesa inicial
      case 'CREDITO_ORCAMENTARIO': tipoLancamento = "Alteração orçamentária"; break; // Alteração orçamentária: crédito
      case 'ORIGEM_CREDITO_ORCAMENTARIO': tipoLancamento = "Alteração orçamentária: origem"; break; // Alteração orçamentária: origem
      case 'RESERVA_DESPESA': tipoLancamento = "Alteração orçamentária: reserva de despesa"; break;
      case 'LIBERACAO_DESPESA': tipoLancamento = "Alteração orçamentária: liberação de despesa"; break;
      default: tipoLancamento = "N/A";
    }
    return tipoLancamento
  }


  def getTipoSubDocumento = { tipo ->
    switch(tipo){
      case ["TRANSFERENCIA_BANCARIA", "TRANSFERENCIA_ORIGEM", "TRANSFERENCIA_DESTINO"] : return "TRANSFERENCIA"; break;
      case ["ARRECADACAO_EXTRA", "ARRECADACAO_EXTRA_RECEITA"]: return "ARRECADACAO_EXTRA_ORCAMENTARIA"; break;
      case ["RESGATE_APLICACAO", "RESGATE_CONTA_APLICACAO", "RESGATE_CONTA_CORRENTE"]: return "RESGATE_APLICACAO_BANCARIA"; break;
      case ["ANULACAO_ARRECADACAO_EXTRA"]: return "ANULACAO_ARRECADACAO_EXTRA_ORCAMENTARIA"; break;
      case ["PAGAMENTO","PAGAMENTO_BAIXA","PAGAMENTO_PAGAR"] : return "PAGAMENTO" ; break ;
      case "PAGAMENTO_RETENCAO": return "RECURSO_RETENCAO_PAGAMENTO"; break;
      case "DESPESA_EXTRA_BAIXA": return "BAIXA_DESPESA_EXTRA"; break;
      case "DESPESA_EXTRA_CLASSIFICACAO": return "CLASSIFICACAO_DESPESA_EXTRA"; break;
      case "DESPESA_EXTRA_RETENCAO": return "RECURSO_RETENCAO_DESPESA_EXTRA"; break;
      case ["ARRECADACAO_RECEITA", "ARRECADACAO_DEDUCAO", "ARRECADACAO_ORCAMENTARIA_RECEITA", "ARRECADACAO_ORCAMENTARIA_DEDUCAO"]: return "ARRECADACAO_ORCAMENTARIA"; break;
      case ["APLICACAO_BANCARIA", "APLICACAO_BANCARIA_CONTA_APLICACAO", "APLICACAO_BANCARIA_CONTA_CORRENTE"]: return "APLICACAO_BANCARIA"; break;
      case ["DEPOSITO", "DEPOSITO_BANCARIO"]: return "DEPOSITO_BANCARIO"; break;
      case ["SAQUE", "SAQUE_DINHEIRO", "SAQUE_BANCARIO"]: return "SAQUE_BANCARIO"; break;
      case ["AJUSTE_BANCARIO", "AJUSTE_BANCARIO_ENTRADA", "AJUSTE_BANCARIO_SAIDA" ]: return "AJUSTE_BANCARIO"; break;
      case ["DEVOLUCAO_RECEITA", "DEVOLUCAO_RECEITA_RECEITA"]: return "DEVOLUCAO_RECEITA"; break;
      case ["AJUSTE_RECURSO", "AJUSTE_RECURSO_ORIGEM", "AJUSTE_RECURSO_DESTINO"]: return "AJUSTE_RECURSO"; break;
      case ["EMPENHO_SALDO_LIQUIDAR"] : return "EMPENHO" ; break ;
      case ["ANULACAO_EMPENHO_SALDO_LIQUIDAR"] : return "ANULACAO_EMPENHO" ; break ;

      //? CON-111956: Regra para dotações iniciais e alterações orçamentárias
      case ["DESPESA_INICIAL","DOTACAO_INICIAL"]: return "DOTACAO_INICIAL"; break;
      case ["BLOQUEIO"]: return "BLOQUEIO"; break;
      case ["DESBLOQUEIO"]: return "DESBLOQUEIO"; break;
      case ["CREDITO_ORCAMENTARIO"]: return "CREDITO_ORCAMENTARIO"; break;
      case ["ORIGEM_CREDITO_ORCAMENTARIO"]: return "ORIGEM_CREDITO_ORCAMENTARIO"; break;
      case ["RESERVA_DESPESA","ALTERACAO_ORCAMENTARIA_RESERVA"]: return "RESERVA_DESPESA"; break;
      case ["LIBERACAO_DESPESA","ALTERACAO_ORCAMENTARIA_LIBERACAO"]: return "LIBERACAO_DESPESA"; break;
      default: return tipo ; break;
    }
  }


  def saldoContabil = {
    def final mascarasBalancete = EXTRUTURA_SALDOS.keySet().join(',').split(',')
    criterioBalancete = "("
    for(i = 0; i < mascarasBalancete.size(); i++){
      criterioBalancete += "conta.mascara like '${mascarasBalancete[i]}*'"
      if(i != (mascarasBalancete.size() -1) ){ criterioBalancete += " or "}
    }
    criterioBalancete += ")"
    criterioBalancete += " and identificacao.tipo != 'E' and conta.tipo = 'A'"

    def fonteBalanceteDinamico = Dados.contabilidade.v1.balanceteDinamico.busca(
      campos: "conta(mascara), saldoAtual",
      criterio: criterioBalancete,
      parametros:["dataFinal":params.dataFinal,"dataInicial":params.dataInicial,"configuracaoPlanoContasId": params.planoContasId,"entidadeId":params.entidadeId,"exercicio":params.exercicio]
    )
    for(fonte in fonteBalanceteDinamico){
      if(fonte.conta.mascara.take(9) in ['522190101','522190201']){
        EXTRUTURA_SALDOS["52212"]['contabil'] += fonte.saldoAtual
      }else{
        if(EXTRUTURA_SALDOS["${fonte.conta.mascara.take(7)}"]){
          EXTRUTURA_SALDOS["${fonte.conta.mascara.take(7)}"]['contabil'] += fonte.saldoAtual
        }else if(EXTRUTURA_SALDOS["${fonte.conta.mascara.take(5)}"]){
          EXTRUTURA_SALDOS["${fonte.conta.mascara.take(5)}"]['contabil'] += fonte.saldoAtual
        }else if(EXTRUTURA_SALDOS["${fonte.conta.mascara.take(4)}"]){
          EXTRUTURA_SALDOS["${fonte.conta.mascara.take(4)}"]['contabil'] += fonte.saldoAtual
        }
      }
    }
  }

  def saldoFisico = {

    for(mes in 1..mesFinal){
      def dtInicial = "$params.exercicio-${String.format("%02d",mes)}-01"
      if(mes == mesFinal){
        dtFinal = "$params.dataFinal"
      }else{
        dtFinal = ultimoDiaMes(mes,params.exercicio).formatar('yyyy-MM-dd')
      }
      def criterioData = "and (dataMovimentacao >= ${dtInicial} and dataMovimentacao <= ${dtFinal})"
      def criterioDataRestos = "and (data >= ${dtInicial} and data <= ${dtFinal})"

      //* CON-103247: Removidas as chamadas de empenho, para busca a partir da cadastral. Removido filtro por valor da fonte de balanceteRestos.
      def fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.balanceteRestosDiario.busca(
        campos: "valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorInscritoRestosPagarProcessados, data, empenho.id" ,
        criterio: "entidade.id = ${params.entidadeId} and exercicio.ano = ${params.exercicio} and anoOrigemRestosPagar = ${params.exercicio-1} ${criterioDataRestos}") // and (valorInscritoRestosPagarNaoProcessados != 0 or valorInscritoRestosPagarNaoProcessadosEmLiquidacao != 0 or valorInscritoRestosPagarProcessados != 0)

      for(fonte in fonteMovimentacaoContabilEmpenho){
        vl5311 = (fonte.valorInscritoRestosPagarNaoProcessados + fonte.valorInscritoRestosPagarNaoProcessadosEmLiquidacao)
        vl5321 = fonte.valorInscritoRestosPagarProcessados
        EXTRUTURA_SALDOS["5311"]['fisico'] += vl5311
        EXTRUTURA_SALDOS["5321"]['fisico'] += vl5321
        if(fonte.valorInscritoRestosPagarNaoProcessados != 0.00 || fonte.valorInscritoRestosPagarNaoProcessadosEmLiquidacao != 0.00){
          EXTRUTURA_SALDOS_MICRO.items['EMPENHO'][fonte.empenho.id] = [anoEmp : fonte.empenho.exercicio.ano, numEmp : fonte.empenho.numeroCadastro.numero]
          criarSaldoInicialFisica("5311", fonte.data, vl5311)
        }
        if(fonte.valorInscritoRestosPagarProcessados > 0.00){
          EXTRUTURA_SALDOS_MICRO.items['EMPENHO'][fonte.empenho.id] = [anoEmp : fonte.empenho.exercicio.ano, numEmp : fonte.empenho.numeroCadastro.numero]
          criarSaldoInicialFisica("5321", fonte.data, vl5321)
        }
      }

      fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.balanceteRestosDiario.busca(
        campos: "valorInscritoRestosPagarProcessados, valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, empenho.id, data",
        criterio: "exercicio.ano = ${params.exercicio} and anoOrigemRestosPagar <= ${params.exercicio-2} and entidade.id = ${params.entidadeId} ${criterioDataRestos}") // and (valorInscritoRestosPagarNaoProcessados != 0 or valorInscritoRestosPagarNaoProcessadosEmLiquidacao != 0 or valorInscritoRestosPagarProcessados != 0)

      for(fonte in fonteMovimentacaoContabilEmpenho){
        vl5312 = (fonte.valorInscritoRestosPagarNaoProcessados + fonte.valorInscritoRestosPagarNaoProcessadosEmLiquidacao)
        vl5322 = fonte.valorInscritoRestosPagarProcessados
        
        EXTRUTURA_SALDOS["5312"]['fisico'] += vl5312
        EXTRUTURA_SALDOS["5322"]['fisico'] += vl5322
        if(fonte.valorInscritoRestosPagarNaoProcessados != 0.00 || fonte.valorInscritoRestosPagarNaoProcessadosEmLiquidacao != 0.00){
          EXTRUTURA_SALDOS_MICRO.items['EMPENHO'][fonte.empenho.id] = [anoEmp : fonte.empenho.exercicio.ano, numEmp : fonte.empenho.numeroCadastro.numero]
          criarSaldoInicialFisica("5312", fonte.data, vl5312)
        }
        if(fonte.valorInscritoRestosPagarProcessados != 0.00){
          EXTRUTURA_SALDOS_MICRO.items['EMPENHO'][fonte.empenho.id] = [anoEmp : fonte.empenho.exercicio.ano, numEmp : fonte.empenho.numeroCadastro.numero]
          criarSaldoInicialFisica("5322", fonte.data, vl5322)
        }
      }

      fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho.busca(
        campos: "valorEmpenhadoBruto, valorLiquidadoAnulado, valorEmpenhadoAnulado, valorLiquidadoBruto, valorRetidoAnulado, valorBaixadoAnulado, valorBaixadoBruto, valorRetidoBruto, empenho.id",
        criterio: "tipoRegistro = 'EMPENHO' and exercicio.ano = ${params.exercicio} and entidade.id = ${params.entidadeId} ${criterioData}")

      for(fonte in fonteMovimentacaoContabilEmpenho){
        vl6221301e6221302 = ((fonte.valorEmpenhadoBruto + fonte.valorLiquidadoAnulado) - (fonte.valorEmpenhadoAnulado + fonte.valorLiquidadoBruto))
        vl6221303 = ((fonte.valorLiquidadoBruto + fonte.valorRetidoAnulado + fonte.valorBaixadoAnulado) - (fonte.valorLiquidadoAnulado + fonte.valorBaixadoBruto + fonte.valorRetidoBruto))
        vl6221304 = ((fonte.valorBaixadoBruto + fonte.valorRetidoBruto) - (fonte.valorBaixadoAnulado + fonte.valorRetidoAnulado))
        EXTRUTURA_SALDOS["6221301"]['fisico'] += vl6221301e6221302
        EXTRUTURA_SALDOS["6221302"]['fisico'] += vl6221301e6221302
        EXTRUTURA_SALDOS["6221303"]['fisico'] += vl6221303
        EXTRUTURA_SALDOS["6221304"]['fisico'] += vl6221304
        if(fonte.valorEmpenhadoBruto > 0.00 || fonte.valorLiquidadoAnulado > 0.00 || fonte.valorEmpenhadoAnulado > 0.00 || fonte.valorLiquidadoBruto > 0.00){
          EXTRUTURA_SALDOS_MICRO.items['EMPENHO'][fonte.empenho.id] = [anoEmp : fonte.empenho.exercicio.ano, numEmp : fonte.empenho.numeroCadastro.numero]
        }
        if(fonte.valorLiquidadoBruto > 0.00 || fonte.valorRetidoAnulado > 0.00 || fonte.valorBaixadoAnulado > 0.00 || fonte.valorLiquidadoAnulado > 0.00 || fonte.valorBaixadoBruto> 0.00 || fonte.valorRetidoBruto> 0.00){
          EXTRUTURA_SALDOS_MICRO.items['EMPENHO'][fonte.empenho.id] = [anoEmp : fonte.empenho.exercicio.ano, numEmp : fonte.empenho.numeroCadastro.numero]
        }
        if(fonte.valorBaixadoBruto > 0.00 || fonte.valorRetidoBruto > 0.00 || fonte.valorBaixadoAnulado > 0.00 || fonte.valorRetidoAnulado > 0.00){
          EXTRUTURA_SALDOS_MICRO.items['EMPENHO'][fonte.empenho.id] = [anoEmp : fonte.empenho.exercicio.ano, numEmp : fonte.empenho.numeroCadastro.numero]
        }
      }

      fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.balanceteRestosDiario.busca(
        campos: "valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorLiquidadoAnulado, valorLiquidadoBruto, valorCanceladoRestosPagarNaoProcessados, valorCanceladoRestosPagarNaoProcessadosEmLiquidacao, valorPagoAnuladoRestosPagarNaoProcessados, valorPagoRestosPagarNaoProcessados, valorInscritoRestosPagarProcessados, valorCanceladoRestosPagarProcessados, valorPagoRestosPagarProcessados, valorPagoAnuladoRestosPagarProcessados, empenho.id, data",
        criterio: "exercicio.ano = ${params.exercicio} and entidade.id = ${params.entidadeId} ${criterioDataRestos}") // and (valorInscritoRestosPagarNaoProcessados != 0 or valorInscritoRestosPagarNaoProcessadosEmLiquidacao != 0 or valorLiquidadoAnulado != 0 or valorLiquidadoBruto != 0 or valorCanceladoRestosPagarNaoProcessados != 0 or valorCanceladoRestosPagarNaoProcessadosEmLiquidacao != 0 or valorPagoAnuladoRestosPagarNaoProcessados != 0 or valorPagoRestosPagarNaoProcessados != 0 or valorInscritoRestosPagarProcessados != 0 or valorPagoAnuladoRestosPagarProcessados != 0 or valorCanceladoRestosPagarProcessados != 0 or valorPagoRestosPagarProcessados != 0)

      for(fonte in fonteMovimentacaoContabilEmpenho){
        vl6311evl6312 = ((fonte.valorInscritoRestosPagarNaoProcessados + fonte.valorInscritoRestosPagarNaoProcessadosEmLiquidacao + fonte.valorLiquidadoAnulado) - (fonte.valorLiquidadoBruto + fonte.valorCanceladoRestosPagarNaoProcessados + fonte.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao))
        vl6313 = ((fonte.valorLiquidadoBruto + fonte.valorPagoAnuladoRestosPagarNaoProcessados) - (fonte.valorLiquidadoAnulado + fonte.valorPagoRestosPagarNaoProcessados))
        vl6314 = (fonte.valorPagoRestosPagarNaoProcessados - fonte.valorPagoAnuladoRestosPagarNaoProcessados)
        vl6319 = (fonte.valorCanceladoRestosPagarNaoProcessados + fonte.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao)
        vl6321 = ((fonte.valorInscritoRestosPagarProcessados + fonte.valorPagoAnuladoRestosPagarProcessados) - (fonte.valorCanceladoRestosPagarProcessados + fonte.valorPagoRestosPagarProcessados))
        vl6322 = (fonte.valorPagoRestosPagarProcessados - fonte.valorPagoAnuladoRestosPagarProcessados)
        vl6329 = fonte.valorCanceladoRestosPagarProcessados

        EXTRUTURA_SALDOS["6311"]['fisico'] += vl6311evl6312
        EXTRUTURA_SALDOS["6312"]['fisico'] += vl6311evl6312
        EXTRUTURA_SALDOS["6313"]['fisico'] += vl6313
        EXTRUTURA_SALDOS["6314"]['fisico'] += vl6314
        EXTRUTURA_SALDOS["6319"]['fisico'] += vl6319
        EXTRUTURA_SALDOS["6321"]['fisico'] += vl6321
        EXTRUTURA_SALDOS["6322"]['fisico'] += vl6322
        EXTRUTURA_SALDOS["6329"]['fisico'] += vl6329

        if(fonte.valorInscritoRestosPagarNaoProcessados != 0.00 || fonte.valorInscritoRestosPagarNaoProcessadosEmLiquidacao != 0.00 || fonte.valorLiquidadoAnulado != 0.00 || fonte.valorLiquidadoBruto != 0.00 || fonte.valorCanceladoRestosPagarNaoProcessados != 0.00 || fonte.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao != 0.00){
          EXTRUTURA_SALDOS_MICRO.items[fonte.empenho.id] = [anoEmp : fonte.empenho.exercicio.ano, numEmp : fonte.empenho.numeroCadastro.numero]
          if(fonte.valorInscritoRestosPagarNaoProcessados != 0.00 || fonte.valorInscritoRestosPagarNaoProcessadosEmLiquidacao != 0.00){
            criarSaldoInicialFisica("6311/6312", fonte.data, -(fonte.valorInscritoRestosPagarNaoProcessados + fonte.valorInscritoRestosPagarNaoProcessadosEmLiquidacao))
          }
        }
        if(fonte.valorLiquidadoBruto != 0.00 || fonte.valorPagoAnuladoRestosPagarNaoProcessados != 0.00 || fonte.valorLiquidadoAnulado != 0.00 || fonte.valorPagoRestosPagarNaoProcessados != 0.00){
          EXTRUTURA_SALDOS_MICRO.items[fonte.empenho.id] = [anoEmp : fonte.empenho.exercicio.ano, numEmp : fonte.empenho.numeroCadastro.numero]
        }
        if(fonte.valorPagoRestosPagarNaoProcessados != 0.00 || fonte.valorPagoAnuladoRestosPagarNaoProcessados != 0.00){
          EXTRUTURA_SALDOS_MICRO.items[fonte.empenho.id] = [anoEmp : fonte.empenho.exercicio.ano, numEmp : fonte.empenho.numeroCadastro.numero]
        }
        if(fonte.valorCanceladoRestosPagarNaoProcessados != 0.00 || fonte.valorCanceladoRestosPagarNaoProcessadosEmLiquidacao != 0.00){
          EXTRUTURA_SALDOS_MICRO.items[fonte.empenho.id] = [anoEmp : fonte.empenho.exercicio.ano, numEmp : fonte.empenho.numeroCadastro.numero]
        }
        if(fonte.valorInscritoRestosPagarProcessados != 0.00 || fonte.valorPagoAnuladoRestosPagarProcessados != 0.00 || fonte.valorCanceladoRestosPagarProcessados != 0.00 || fonte.valorPagoRestosPagarProcessados != 0.00){
          EXTRUTURA_SALDOS_MICRO.items[fonte.empenho.id] = [anoEmp : fonte.empenho.exercicio.ano, numEmp : fonte.empenho.numeroCadastro.numero]
          if(fonte.valorInscritoRestosPagarProcessados != 0.00){
            criarSaldoInicialFisica("6321", fonte.data, -fonte.valorInscritoRestosPagarProcessados)
          }
        }
        if(fonte.valorPagoRestosPagarProcessados != 0.00 || fonte.valorPagoAnuladoRestosPagarProcessados != 0.00){
          EXTRUTURA_SALDOS_MICRO.items[fonte.empenho.id] = [anoEmp : fonte.empenho.exercicio.ano, numEmp : fonte.empenho.numeroCadastro.numero]
        }
        if(fonte.valorCanceladoRestosPagarProcessados != 0.00){
          EXTRUTURA_SALDOS_MICRO.items[fonte.empenho.id] = [anoEmp : fonte.empenho.exercicio.ano, numEmp : fonte.empenho.numeroCadastro.numero]
        }
      }


      //? CON-111956: Regra para dotações iniciais e alterações orçamentárias
      fonteRegistrosExtratoDespesas = Dados.contabilidade.v1.registrosExtratoDespesas;
      camposRegistrosExtratoDespesas = "id, data, valor, tipoRegistro, tipoRegistroDetalhamento, idRegistro, exercicio.ano"
      filtroRegistrosExtratoDespesas = "entidade.id = ${params.entidadeId} and exercicio.ano = ${params.exercicio} and tipoRegistroDetalhamento in ('DOTACAO_INICIAL','BLOQUEIO','DESBLOQUEIO') ${criterioData}"

      dadosRegistrosExtratoDespesas = fonteRegistrosExtratoDespesas.busca(campos: camposRegistrosExtratoDespesas,
                                                                            criterio: filtroRegistrosExtratoDespesas,
                                                                            ordenacao: "dataMovimentacao asc")

      for(itED in dadosRegistrosExtratoDespesas) {

        vl5221101 = 0.0;
        vl62212 = 0.0;

        switch(itED.tipoRegistroDetalhamento.key) {
          case "DOTACAO_INICIAL":
            vl5221101 = itED.valor;
            EXTRUTURA_SALDOS_MICRO.items['DOTACAO_INICIAL'][itED.idRegistro] = [anoEmp: itED.exercicio.ano, numEmp: 0]
            objED = [conta: "5221101"] << itED
          break;
          case "BLOQUEIO":
            vl62212 = itED.valor;
            EXTRUTURA_SALDOS_MICRO.items['BLOQUEIO'][itED.idRegistro] = [anoEmp: itED.exercicio.ano, numEmp: 0]
            objED = [conta: "62212"] << itED
          break;
          case "DESBLOQUEIO":
            vl62212 = (itED.valor * -1);
            EXTRUTURA_SALDOS_MICRO.items['DESBLOQUEIO'][itED.idRegistro] = [anoEmp: itED.exercicio.ano, numEmp: 0]
            objED = [conta: "62212"] << itED
          break;
        }

        EXTRUTURA_SALDOS["5221101"]['fisico'] += vl5221101;
        EXTRUTURA_SALDOS["62212"]['fisico'] += vl62212;
        dadosExtratoDespesas << objED

      }


      fonteCreditosOrcamentarios = Dados.contabilidade.v1.creditosOrcamentarios;
      camposCreditosOrcamentarios = "id, valor, dataSancao, situacao, exercicio.ano"
      filtroCreditosOrcamentarios = "despesa.entidade.id = ${params.entidadeId} and exercicio.ano = ${params.exercicio} ${criterioData.replaceAll('dataMovimentacao','dataSancao')}"

      dadosCreditosOrcamentarios = fonteCreditosOrcamentarios.busca(campos: camposCreditosOrcamentarios,
                                                                    criterio: filtroCreditosOrcamentarios)

      for(itCO in dadosCreditosOrcamentarios) {

        if(itCO.situacao == "PROPOSTA_CONCLUIDA"){
          vl52212 = itCO.valor;
          EXTRUTURA_SALDOS["52212"]['fisico'] += vl52212;
          EXTRUTURA_SALDOS_MICRO.items['CREDITO_ORCAMENTARIO'][itCO.id] = [anoEmp: itCO.exercicio.ano, numEmp: 0, valor: itCO.valor]

          dadosExtratoDespesas << [ conta: "52212",
                                    idRegistro: itCO.id,
                                    valor: itCO.valor,
                                    data: itCO.dataSancao,
                                    exercicio: [ ano: itCO.exercicio.ano ],
                                    tipoRegistro: [ key: "CREDITO_ORCAMENTARIO" ],
                                    tipoRegistroDetalhamento: [ key: "CREDITO_ORCAMENTARIO" ] ]

        }

      }


      fonteOrigensCO = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
      camposOrigensCO = "id, valor, despesa.entidade(id,nome), creditoOrcamentario(id,valor,dataSancao), creditoOrcamentario.exercicio.ano, origemCreditoOrcamentarioExercicio.id"
      filtroOrigensCO = "despesa.entidade.id = ${params.entidadeId} and creditoOrcamentario.exercicio.ano = ${params.exercicio} ${criterioData.replaceAll('dataMovimentacao','creditoOrcamentario.dataSancao')}"

      dadosOrigensCO = fonteOrigensCO.busca(campos: camposOrigensCO,
                                            criterio: filtroOrigensCO)

      for(itOCO in dadosOrigensCO) {

        vl52219 = (itOCO.valor * -1);
        EXTRUTURA_SALDOS["52219"]['fisico'] += vl52219
        EXTRUTURA_SALDOS_MICRO.items['ORIGEM_CREDITO_ORCAMENTARIO'][itOCO.id] = [anoEmp: itOCO.creditoOrcamentario.exercicio.ano, numEmp: 0, valor: itOCO.valor]

        dadosExtratoDespesas << [ conta: "52219",
                                  idRegistro: itOCO.id,
                                  valor: itOCO.valor,
                                  data: itOCO.creditoOrcamentario.dataSancao,
                                  exercicio: [ ano: itOCO.creditoOrcamentario.exercicio.ano ],
                                  tipoRegistro: [ key: "ORIGEM_CREDITO_ORCAMENTARIO" ],
                                  tipoRegistroDetalhamento: [ key: "ORIGEM_CREDITO_ORCAMENTARIO" ] ]

      }


      fonteReservaDespesa = Dados.contabilidade.v1.ReservaDespesa;
      camposReservaDespesa = "id, data, valor, exercicio.ano";
      filtroReservaDespesa = "entidade.id = ${params.entidadeId} and exercicio.ano = ${params.exercicio} ${criterioData.replaceAll('dataMovimentacao','data')}"

      dadosReservaDespesa = fonteReservaDespesa.lista(campos: camposReservaDespesa,
                                                      criterio: filtroReservaDespesa)

      for(itRD in dadosReservaDespesa) {

        vl62212 = itRD.valor;
        EXTRUTURA_SALDOS["62212"]['fisico'] += vl62212;
        EXTRUTURA_SALDOS_MICRO.items['RESERVA_DESPESA'][itRD.id] = [anoEmp: itRD.exercicio.ano, numEmp: 0]

        dadosExtratoDespesas << [ conta: "62212",
                                  idRegistro: itRD.id,
                                  valor: itRD.valor,
                                  data: itRD.data,
                                  exercicio: [ ano: itRD.exercicio.ano ],
                                  tipoRegistro: [ key: "RESERVA_DESPESA" ],
                                  tipoRegistroDetalhamento: [ key: "RESERVA_DESPESA" ] ]

      }


      fonteLiberacaoDespesa = Dados.contabilidade.v1.LiberacaoDespesa;
      camposLiberacaoDespesa = "id, data, valor, exercicio.ano"
      filtroLiberacaoDespesa = "entidade.id = ${params.entidadeId} and exercicio.ano = ${params.exercicio} ${criterioData.replaceAll('dataMovimentacao','data')}"

      dadosLiberacaoDespesa = fonteLiberacaoDespesa.lista(campos: camposLiberacaoDespesa,
                                                          criterio: filtroLiberacaoDespesa)

      for(itLD in dadosLiberacaoDespesa) {

        vl62212 = (itLD.valor * -1);
        EXTRUTURA_SALDOS["62212"]['fisico'] += vl62212;
        EXTRUTURA_SALDOS_MICRO.items['LIBERACAO_DESPESA'][itLD.id] = [anoEmp: itLD.exercicio.ano, numEmp: 0]

        dadosExtratoDespesas << [ conta: "62212",
                                  idRegistro: itLD.id,
                                  valor: itLD.valor,
                                  data: itLD.data,
                                  exercicio: [ ano: itLD.exercicio.ano ],
                                  tipoRegistro: [ key: "LIBERACAO_DESPESA" ],
                                  tipoRegistroDetalhamento: [ key: "LIBERACAO_DESPESA" ] ]

      }

    }

  }


  def buscaRegistrosEmpenhos = { contasKey ->
    for(paginaEmp in EXTRUTURA_SALDOS_MICRO.items['EMPENHO'].keySet().collate(limit)){
      def ftE = Dados.contabilidade.v1.empenhos.busca(
        criterio: "id in (${paginaEmp.join(',')}) and estadoCadastro.prontoOuEmConversao = true",
        campos: "id, numeroCadastro.numero, exercicio.ano")
      for(emp in ftE){
        if(EXTRUTURA_SALDOS_MICRO.items['EMPENHO'][emp.id]){
          EXTRUTURA_SALDOS_MICRO.items['EMPENHO'][emp.id] << [
            "numEmp" : emp.numeroCadastro.numero,
            "anoEmp" : emp.exercicio.ano
          ]
        }
        if(EXTRUTURA_SALDOS_MICRO.items[emp.id]){
          EXTRUTURA_SALDOS_MICRO.items[emp.id] << [
            "numEmp" : emp.numeroCadastro.numero,
            "anoEmp" : emp.exercicio.ano
          ]
        }
      }
      def ftC = Dados.contabilidade.v1.complementosEmpenhos.busca(
        criterio: "empenho.id in (${paginaEmp.join(',')}) and empenho.estadoCadastro.prontoOuEmConversao = true",
        campos: "id, empenho(numeroCadastro(numero), exercicio(ano)), exercicio(ano)")
      for(comp in ftC){
        if(!EXTRUTURA_SALDOS_MICRO.items['COMPLEMENTO_EMPENHO'][comp.id]){
          EXTRUTURA_SALDOS_MICRO.items['COMPLEMENTO_EMPENHO'][comp.id] = [
            "ano" : comp.exercicio.ano,
            "numEmp" : comp.empenho.numeroCadastro.numero,
            "anoEmp" : comp.empenho.exercicio.ano
          ]
        }
      }
      def ftL = Dados.contabilidade.v1.liquidacoesEmpenhos.busca(
        criterio: "empenho.id in (${paginaEmp.join(',')}) and estadoCadastro.prontoOuEmConversao = true",
        campos: "exercicio(ano), empenho(numeroCadastro(numero), exercicio(ano)), id")
      for(liq in ftL){
        if(!EXTRUTURA_SALDOS_MICRO.items['LIQUIDACAO'][liq.id]){
          EXTRUTURA_SALDOS_MICRO.items['LIQUIDACAO'][liq.id] = [
            "ano" : liq.exercicio.ano,
            "numEmp" : liq.empenho.numeroCadastro.numero,
            "anoEmp" : liq.empenho.exercicio.ano
          ]
        }
      }
      def ftP = Dados.contabilidade.v1.pagamentosEmpenhos.busca(
        campos: "exercicio(ano), empenho(numeroCadastro(numero), exercicio(ano)), id",
        criterio: "empenho.id in (${paginaEmp.join(',')}) and estadoCadastro.prontoOuEmConversao = true")
      for(pag in ftP){
        if(!EXTRUTURA_SALDOS_MICRO.items['PAGAMENTO'][pag.id]){
          EXTRUTURA_SALDOS_MICRO.items['PAGAMENTO'][pag.id] = [
            "ano"         : pag.exercicio.ano,
            "numEmp"      : pag.empenho.numeroCadastro.numero,
            "anoEmp"      : pag.empenho.exercicio.ano
          ]
        }
      }
      def ftAnlE = Dados.contabilidade.v1.anulacoes.empenhos.busca(
        campos: "anulacao(id,exercicio(ano)), cancelamentoConcomitante, empenho(numeroCadastro(numero), exercicio(ano))",
        criterio: "empenho.id in (${paginaEmp.join(',')}) and estadoCadastro.prontoOuEmConversao = true")
      for(anlE in ftAnlE){
        if(!EXTRUTURA_SALDOS_MICRO.items['ANULACAO_EMPENHO'][anlE.anulacao.id]){
          EXTRUTURA_SALDOS_MICRO.items['ANULACAO_EMPENHO'][anlE.anulacao.id] = [
            "ano"                      : anlE.anulacao.exercicio.ano, 
            "numEmp"                   : anlE.empenho.numeroCadastro.numero,
            "anoEmp"                   : anlE.empenho.exercicio.ano,
            "cancelamentoConcomitante" : anlE.cancelamentoConcomitante
          ]
        }
      }
      def ftAnlL = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos.busca(
        campos: "anulacao(id), liquidacao(exercicio(ano), empenho(numeroCadastro(numero), exercicio(ano)))",
        criterio: "liquidacao.empenho.id in (${paginaEmp.join(',')})")
      for(anlL in ftAnlL){
        if(!EXTRUTURA_SALDOS_MICRO.items['ANULACAO_LIQUIDACAO'][anlL.anulacao.id]){
          EXTRUTURA_SALDOS_MICRO.items['ANULACAO_LIQUIDACAO'][anlL.anulacao.id] = [
            "ano"                      : anlL.liquidacao.exercicio.ano, 
            "numEmp"                   : anlL.liquidacao.empenho.numeroCadastro.numero,
            "anoEmp"                   : anlL.liquidacao.empenho.exercicio.ano
          ]
        }
      }
      def ftAnlP = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos.busca(
        criterio: "pagamento.empenho.id in (${paginaEmp.join(',')})",
        campos: "anulacao(id), pagamento(exercicio(ano), empenho(numeroCadastro(numero), exercicio(ano)))" )
      for(anlP in ftAnlP){
        if(!EXTRUTURA_SALDOS_MICRO.items['ANULACAO_PAGAMENTO'][anlP.anulacao.id]){
          EXTRUTURA_SALDOS_MICRO.items['ANULACAO_PAGAMENTO'][anlP.anulacao.id] = [
            "ano"                      : anlP.pagamento.exercicio.ano, 
            "numEmp"                   : anlP.pagamento.empenho.numeroCadastro.numero,
            "anoEmp"                   : anlP.pagamento.empenho.exercicio.ano
          ]
        }
      }
    }
  }

  def contaContabilRecurso = { tipo, content, idReg ->
    if(['EMPENHO_SALDO_LIQUIDAR','COMPLEMENTO_EMPENHO_SALDO_LIQUIDAR','ANULACAO_EMPENHO_SALDO_LIQUIDAR','LIQUIDACAO_SALDO_LIQUIDAR','ANULACAO_LIQUIDACAO_SALDO_LIQUIDAR'].contains(tipo) && content.anoEmp == params.exercicio){
      return '6221301/6221302'
    }else if(['LIQUIDACAO_SALDO_PAGAR','ANULACAO_LIQUIDACAO_SALDO_PAGAR','PAGAMENTO_PAGAR','ANULACAO_PAGAMENTO_PAGAR','LIQUIDACAO_RETENCAO','ANULACAO_LIQUIDACAO_RETENCAO'].contains(tipo) && content.anoEmp == params.exercicio){
      return '6221303'
    }else if(['PAGAMENTO_BAIXA','PAGAMENTO_RETENCAO','ANULACAO_PAGAMENTO_BAIXA','ANULACAO_PAGAMENTO_RETENCAO','LIQUIDACAO_RETENCAO_SALDO_PAGAR','ANULACAO_LIQUIDACAO_RETENCAO_SALDO_PAGAR'].contains(tipo) && content.anoEmp == params.exercicio){
      return '6221304'
    }else if(['EMPENHO_SALDO_LIQUIDAR','ANULACAO_EMPENHO_SALDO_LIQUIDAR','LIQUIDACAO_SALDO_LIQUIDAR'].contains(tipo) && content.anoEmp < params.exercicio){
      return '6311/6312'
    }else if(['ANULACAO_LIQUIDACAO_SALDO_LIQUIDAR'].contains(tipo) && content.anoEmp < params.exercicio && params.exercicio == content.ano){
      return '6311/6312'
    }else if(['ANULACAO_LIQUIDACAO_SALDO_LIQUIDAR'].contains(tipo) && content.anoEmp < params.exercicio && params.exercicio > content.ano){
      return '6329'
    }else if(['LIQUIDACAO_SALDO_PAGAR','LIQUIDACAO_RETENCAO'].contains(tipo) && content.anoEmp < params.exercicio){
      return '6313'
    }else if(['ANULACAO_LIQUIDACAO_SALDO_PAGAR','ANULACAO_LIQUIDACAO_RETENCAO'].contains(tipo) && content.anoEmp < params.exercicio && params.exercicio == content.ano){
      return '6313'
    }else if(['ANULACAO_LIQUIDACAO_SALDO_PAGAR','ANULACAO_LIQUIDACAO_RETENCAO'].contains(tipo) && content.anoEmp < params.exercicio && params.exercicio > content.ano){
      return '6321'
    }else if(['LIQUIDACAO_RETENCAO_SALDO_PAGAR'].contains(tipo) && content.anoEmp < params.exercicio){
      return '6314'
    }else if(['ANULACAO_LIQUIDACAO_RETENCAO_SALDO_PAGAR'].contains(tipo) && content.anoEmp < params.exercicio && idReg == mapaRegistro[idReg]["idAnlExeAtual"]){
      return '6314'
    }else if(['ANULACAO_LIQUIDACAO_RETENCAO_SALDO_PAGAR'].contains(tipo) && content.anoEmp < params.exercicio && idReg == mapaRegistro[idReg]["idAnlExeAnt"]){
      return '6329'
    }else if(['DOTACAO_INICIAL'].contains(tipo)){
      return '5221101'
    }else if(['BLOQUEIO','DESBLOQUEIO','RESERVA_DESPESA','LIBERACAO_DESPESA'].contains(tipo)){
      return '62212'
    }else if(['CREDITO_ORCAMENTARIO'].contains(tipo)){
      return '52212'
    }else if(['ORIGEM_CREDITO_ORCAMENTARIO'].contains(tipo)){
      return '52219'
    }else{
      return ''
    }
  }

  //validação macro
  saldoContabil()
  saldoFisico()


  def inconsistencias = []

  def vlAJusteContabil62213 = EXTRUTURA_SALDOS.findAll{it.key in ["6221301","6221302"]}.values().contabil.sum()
  for(it in EXTRUTURA_SALDOS.findAll{it.key in ["6221301","6221302"]}){ 
    EXTRUTURA_SALDOS[it.key]['contabil'] = vlAJusteContabil62213
  }

  def vlAJusteContabil6311 = EXTRUTURA_SALDOS.findAll{it.key in ["6311","6312"]}.values().contabil.sum()
  for(it in EXTRUTURA_SALDOS.findAll{it.key in ["6311","6312"]}){ 
    EXTRUTURA_SALDOS[it.key]['contabil'] = vlAJusteContabil6311
  }

  for(it in EXTRUTURA_SALDOS.findAll{!(it.key in ["6221302","6312"]) && it.key.take(1) == "6"}){
    EXTRUTURA_SALDOS[it.key].put('contabil', (EXTRUTURA_SALDOS[it.key].contabil * -1))
  }


  def listaValidacao = []
  def mascaraValidacao = []
  def isMicro = false;
  for(it in EXTRUTURA_SALDOS.findAll{!(it.key in ["6221302","6312"])}){
    if((EXTRUTURA_SALDOS[it.key].fisico - EXTRUTURA_SALDOS[it.key].contabil) == 0.00){
      continue;
    }

    linha = "${EXTRUTURA_SALDOS[it.key].descricao}|" 
    linha += "|"
    linha += "${numeros.formata(BigDecimal.valueOf(EXTRUTURA_SALDOS[it.key].fisico))}|" 
    linha += "${numeros.formata(BigDecimal.valueOf(EXTRUTURA_SALDOS[it.key].contabil))}|" 
    linha += "${numeros.formata(BigDecimal.valueOf((EXTRUTURA_SALDOS[it.key].fisico - EXTRUTURA_SALDOS[it.key].contabil).abs()))}"
    listaValidacao.add(linha)
    conta = it.key
    if('6221301' == it.key){
      mascaraValidacao.add('6221302')
    }else if('6311' == it.key){
      mascaraValidacao.add('6312')
    }
    mascaraValidacao.add(it.key)
  }

  positivos = ['EMPENHO_SALDO_LIQUIDAR','COMPLEMENTO_EMPENHO_SALDO_LIQUIDAR','ANULACAO_LIQUIDACAO_SALDO_LIQUIDAR','LIQUIDACAO_SALDO_PAGAR','ANULACAO_PAGAMENTO_PAGAR','PAGAMENTO_BAIXA','PAGAMENTO_RETENCAO','LIQUIDACAO_RETENCAO_SALDO_PAGAR','ANULACAO_LIQUIDACAO_RETENCAO','DOTACAO_INICIAL','BLOQUEIO','CREDITO_ORCAMENTARIO','ORIGEM_CREDITO_ORCAMENTARIO','RESERVA_DESPESA'];

  // validação micro
  if(!listaValidacao.isEmpty()){
    buscaRegistrosEmpenhos()
    dadosExtratoRecursos = []
    def lChavesUnicasRetencao = [].toSet() //! chave unica

    for(mes in 1..(mesFinal)) {
      def dataInicio = Datas.data(params.exercicio, mes, 1).formatar("yyyy-MM-dd");
      def dataFim = (mes == mesFinal ? params.dataFinal : ultimoDiaMes(mes, params.exercicio).formatar("yyyy-MM-dd"));

      registrosExtratoRecursos = Dados.contabilidade.v1.extratoRecursos.busca(
        campos: "tipoRegistroConsolidacao, idRegistro, tipoRegistroDetalhamento, retencaoExercicio(id), receitaOrcamentaria(id), data, fator, valor, mesmoRecursoEmpenho,contaBancariaEntidade(id)",
        criterio: "data >= ${dataInicio} and data <= ${dataFim} and exercicio.ano = ${params.exercicio} and entidade.id = ${params.entidadeId} and tipoRegistroConsolidacao in ('COMPLEMENTO_EMPENHO','EMPENHO','LIQUIDACAO','PAGAMENTO','ANULACAO_EMPENHO','ANULACAO_PAGAMENTO','ANULACAO_LIQUIDACAO')"
      )

      for(it in registrosExtratoRecursos) {
        if(!it.mesmoRecursoEmpenho){ // adicionado devido a uma diferenca que triplica quando existe retencões
          //* @CON-117795: Adicionada regra para não triplicar registros de retenção, quando atender a condição do mesmoRecursoEmpenho
          def criarChaveUnicaRetencao = "${it.tipoRegistroDetalhamento.key}_${it.idRegistro}_${it.retencaoExercicio.id}_${it.receitaOrcamentaria.id}_${it.valor}"
          if(it.tipoRegistroDetalhamento.key == "PAGAMENTO_RETENCAO" && lChavesUnicasRetencao.contains(criarChaveUnicaRetencao)) {
            continue 
          }
          if(it.tipoRegistroDetalhamento.key == "PAGAMENTO_RETENCAO"){ //! criar regra para não triplicar, mas melhorar a performance das coisas
            lChavesUnicasRetencao.add(criarChaveUnicaRetencao)
          }
          dadosExtratoRecursos << it
        }
      }
    }  


    for(masc in mascaraValidacao){

      //MICRO CONTABIL
      def fonteRegistroContabil = Dados.contabilidade.v1.registroContabil.busca(
        campos: "conta(mascara), documento(tipo,documentoOrigemId,tipoSubdocumento,subdocumentoOrigemId), data, tipo, valor",
        criterio: "identificacao.tipo != 'E' and conta.mascara like '${masc}*' and data <= ${params.dataFinal}",
        parametros: [
          "exercicio": params.exercicio,
          "entidadeId": params.entidadeId,
          "configuracaoPlanoContasId": params.planoContasId
        ]
      )

      for(RG in fonteRegistroContabil){

        if(EXTRUTURA_SALDOS["${RG.conta.mascara.take(4)}"]){
          conta = RG.conta.mascara.take(4)
        }else if(EXTRUTURA_SALDOS["${RG.conta.mascara.take(7)}"]){
          conta = RG.conta.mascara.take(7)
        }else if(EXTRUTURA_SALDOS["${RG.conta.mascara.take(5)}"]){
          conta = RG.conta.mascara.take(5)
        }

        if(RG.conta.mascara.take(5) in ['52212'] || RG.conta.mascara.take(7) in ['5221101'] || RG.conta.mascara.take(9) in ['522190101','522190201']) {
          valorLancamento = (RG.tipo == "D" ? RG.valor : (RG.valor *-1));
        }else if (RG.conta.mascara.take(5) in ['52219','62212']){
          valorLancamento = (RG.tipo == "C" ? RG.valor : (RG.valor *-1));
        }else{
          valorLancamento = ['SALDO_INICIAL', 'LANCAMENTO_ABERTURA'].contains(RG.documento.tipo)?(RG.tipo == "D" ? RG.valor : (RG.valor *-1)):(RG.tipo == "C" ? RG.valor : (RG.valor *-1));
        }

        if(['6221301','6221302'].contains(RG.conta.mascara.take(7))){
          conta = '6221301/6221302'
        }else if(['6311','6312'].contains(RG.conta.mascara.take(4))){
          conta = '6311/6312'
        }else if(['522190101','522190201'].contains(RG.conta.mascara.take(9))){
          conta = '52212'
        }else if(['52212'].contains(RG.conta.mascara.take(4))){
          conta = '52212'
        }

        if(RG.conta.mascara.take(5) in ['52219'] && !(RG.conta.mascara.take(9) in ['522190101','522190201'])){
          tpRegistro = getTipoDocumento(getTipoSubDocumento('ORIGEM_CREDITO_ORCAMENTARIO'));
          idDocumento = RG.documento.subdocumentoOrigemId.toString()
        }else{
          tpRegistro = getTipoDocumento(getTipoSubDocumento(['SALDO_INICIAL', 'LANCAMENTO_ABERTURA'].contains(RG.documento.tipo)?'SALDO_INICIAL':RG.documento.tipo));
          idDocumento = ['SALDO_INICIAL', 'LANCAMENTO_ABERTURA'].contains(RG.documento.tipo)? "1" : RG.documento.documentoOrigemId.toString();
        }


        keyReg = [
          "idDocumento": idDocumento,
          "tpRegistro" : tpRegistro,
          "data"       : RG.data.format('dd/MM/yyyy'),
          "conta"      : conta
        ]

        if(!mapCausaOrigem[keyReg]){
          mapCausaOrigem[keyReg] = [
            "movtoFisica"   : 0.00,
            "movtoContabil" : valorLancamento,
            "diferenca"     : 0.00,
            "nroEmp"        : 0,
            "anoEmp"        : 0
          ]
        }else{
          mapCausaOrigem[keyReg] << [
            "movtoContabil" : (mapCausaOrigem[keyReg].movtoContabil + valorLancamento)
          ]
        }

      }

    }


    mapaRegistro = [:];

    dadosExtratoRecursos.collect{ it.idRegistro }.collate(limit).each{ itemExtratoRecursos ->

      itemExtratoRecursos.each{
        mapaRegistro[it] = [ idAnlExeAtual: "", idAnlExeAnt: ""]
      }

      Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos.busca(criterio: "liquidacao.exercicio.ano <= ${params.exercicio} and anulacao.id in (${itemExtratoRecursos.join(',')})",campos: "anulacao(id), liquidacao(exercicio(ano))").each{ itemLiquidacoesEmpenhos ->
        if(itemLiquidacoesEmpenhos.liquidacao.exercicio.ano == params.exercicio){
          mapaRegistro[itemLiquidacoesEmpenhos.anulacao.id]["idAnlExeAtual"] = itemLiquidacoesEmpenhos.anulacao.id
        }else if(itemLiquidacoesEmpenhos.liquidacao.exercicio.ano < params.exercicio){
          mapaRegistro[itemLiquidacoesEmpenhos.anulacao.id]["idAnlExeAnt"] = itemLiquidacoesEmpenhos.anulacao.id
        }
      }

    }

    for(EXT in dadosExtratoRecursos) {

      def content = null
      content = EXTRUTURA_SALDOS_MICRO.items[EXT.tipoRegistroConsolidacao.key][EXT.idRegistro]

      if(content){
        if(['EMPENHO','COMPLEMENTO_EMPENHO'].contains(EXT.tipoRegistroConsolidacao.key) || 
           (['LIQUIDACAO','ANULACAO_LIQUIDACAO'].contains(EXT.tipoRegistroConsolidacao.key) && ['LIQUIDACAO_SALDO_LIQUIDAR','LIQUIDACAO_SALDO_PAGAR','LIQUIDACAO_RETENCAO_SALDO_PAGAR','ANULACAO_LIQUIDACAO_SALDO_PAGAR','ANULACAO_LIQUIDACAO_RETENCAO_SALDO_PAGAR','ANULACAO_LIQUIDACAO_SALDO_LIQUIDAR'].contains(EXT.tipoRegistroDetalhamento.key)) ||
           (['LIQUIDACAO','ANULACAO_LIQUIDACAO'].contains(EXT.tipoRegistroConsolidacao.key) && ['LIQUIDACAO_RETENCAO','ANULACAO_LIQUIDACAO_RETENCAO'] .contains(EXT.tipoRegistroDetalhamento.key) && EXT.retencaoExercicio?.id?true:false && EXT.retencaoExercicio.id != 0) ||
           (['ANULACAO_EMPENHO'].contains(EXT.tipoRegistroConsolidacao.key) && !content.cancelamentoConcomitante) ||
           (['PAGAMENTO'].contains(EXT.tipoRegistroConsolidacao.key) && ['PAGAMENTO_BAIXA','PAGAMENTO_PAGAR'].contains(EXT.tipoRegistroDetalhamento.key) && content.anoEmp == content.ano) ||
           (['PAGAMENTO'].contains(EXT.tipoRegistroConsolidacao.key) && ['PAGAMENTO_RETENCAO'].contains(EXT.tipoRegistroDetalhamento.key) && ((EXT.retencaoExercicio?.id?true:false && EXT.retencaoExercicio.id != 0) || (EXT.receitaOrcamentaria?.id?true:false && EXT.receitaOrcamentaria.id != 0)) && content.anoEmp == content.ano) ||
           (['ANULACAO_PAGAMENTO'].contains(EXT.tipoRegistroConsolidacao.key) && ['ANULACAO_PAGAMENTO_BAIXA','ANULACAO_PAGAMENTO_PAGAR'].contains(EXT.tipoRegistroDetalhamento.key) && content.anoEmp == content.ano) ||
           (['ANULACAO_PAGAMENTO'].contains(EXT.tipoRegistroConsolidacao.key) && ['ANULACAO_PAGAMENTO_RETENCAO'].contains(EXT.tipoRegistroDetalhamento.key) && ((EXT.retencaoExercicio?.id?true:false && EXT.retencaoExercicio.id != 0) || (EXT.receitaOrcamentaria?.id?true:false && EXT.receitaOrcamentaria.id != 0)) && content.anoEmp == content.ano)){

          if(['LIQUIDACAO_RETENCAO', 'ANULACAO_LIQUIDACAO_RETENCAO'].contains(EXT.tipoRegistroDetalhamento.key)){
            if(EXT.contaBancariaEntidade.id != 0) {
              continue
            }
          }

          def keyReg = [
            "idDocumento": EXT.idRegistro.toString(),
            "tpRegistro" : getTipoDocumento(getTipoSubDocumento(EXT.tipoRegistroConsolidacao.key)),
            "data"       : EXT.data.format('dd/MM/yyyy'),
            "conta"      : contaContabilRecurso(EXT.tipoRegistroDetalhamento.key, content, EXT.idRegistro)
          ]
          if(!mapCausaOrigem[keyReg]){
            mapCausaOrigem[keyReg] = [
              "movtoFisica"   : (positivos.contains(EXT.tipoRegistroDetalhamento.key)? EXT.valor : (EXT.valor *-1)),
              "movtoContabil" : 0.00,
              "diferenca"     : 0.00,
              "nroEmp"        : content.numEmp,
              "anoEmp"        : content.anoEmp
            ]
          }else{
            mapCausaOrigem[keyReg] << [
              "movtoFisica"   : (positivos.contains(EXT.tipoRegistroDetalhamento.key) ? mapCausaOrigem[keyReg].movtoFisica + EXT.valor : mapCausaOrigem[keyReg].movtoFisica - EXT.valor),
              "nroEmp"        : content.numEmp,
              "anoEmp"        : content.anoEmp
            ]
          }
        }
      }

    }

    /*CANCELAMENTOS DE RESTOS - ANULAÇÃO DE EMPENHO*/
    ftAnlE = Dados.contabilidade.v1.anulacoes.empenhos.busca(criterio: "anulacao.data <= ${params.dataFinal} and cancelamentoResto = true and anulacao.entidade.id = ${params.entidadeId} and anulacao.exercicio.ano = ${params.exercicio}",campos: "anulacao(id, data, valor), empenho(numeroCadastro(numero), exercicio(ano)), cancelamentoConcomitante")
    for(anlE in ftAnlE){
      if(!anlE.cancelamentoConcomitante){
        def keyReg = [
          "idDocumento": anlE.anulacao.id.toString(),
          "tpRegistro" : getTipoDocumento('ANULACAO_EMPENHO'),
          "data"       : anlE.anulacao.data.format('dd/MM/yyyy'),
          "conta"      : '6319'
        ]
        if(!mapCausaOrigem[keyReg]){
          mapCausaOrigem[keyReg] = [
            "movtoFisica"   : anlE.anulacao.valor,
            "movtoContabil" : 0.00,
            "diferenca"     : 0.00,
            "nroEmp"        : anlE.empenho.numeroCadastro.numero,
            "anoEmp"        : anlE.empenho.exercicio.ano
          ]
        }else{
          mapCausaOrigem[keyReg] << [
            "movtoFisica"   : mapCausaOrigem[keyReg].movtoFisica + anlE.anulacao.valor,
            "nroEmp"        : anlE.empenho.numeroCadastro.numero,
            "anoEmp"        : anlE.empenho.exercicio.ano
          ]
        }
      }
    }

    /*RETENÇÕES ORÇAMENTÁRIAS - Liquidação*/
    ftRetLiq = Dados.contabilidade.v1.retencoes.liquidacoes.busca(criterio: "liquidacao.data <= ${params.dataFinal} and retencaoVinculo.retencaoExercicio.receita.natureza.numero is not null and liquidacao.entidade.id = ${params.entidadeId} and liquidacao.exercicio.ano = ${params.exercicio}", campos: "liquidacao(id, estadoCadastro.pronto, data, empenho(exercicio(ano), numeroCadastro(numero))), retencaoVinculo(valor)")
    for(retLiq in ftRetLiq){
      if(retLiq.liquidacao.estadoCadastro.pronto){
        def keyReg = [
          "idDocumento": retLiq.liquidacao.id.toString(),
          "tpRegistro" : getTipoDocumento('LIQUIDACAO'),
          "data"       : retLiq.liquidacao.data.format('dd/MM/yyyy'),
          "conta"      : retLiq.liquidacao.empenho.exercicio.ano == params.exercicio?'6221303':'6313'
        ]
        if(!mapCausaOrigem[keyReg]){
          mapCausaOrigem[keyReg] = [
            "movtoFisica"   : -retLiq.retencaoVinculo.valor,
            "movtoContabil" : 0.00,
            "diferenca"     : 0.00,
            "nroEmp"        : retLiq.liquidacao.empenho.numeroCadastro.numero,
            "anoEmp"        : retLiq.liquidacao.empenho.exercicio.ano
          ]
        }else{
          mapCausaOrigem[keyReg] << [
            "movtoFisica"   : mapCausaOrigem[keyReg].movtoFisica - retLiq.retencaoVinculo.valor,
            "nroEmp"        : retLiq.liquidacao.empenho.numeroCadastro.numero,
            "anoEmp"        : retLiq.liquidacao.empenho.exercicio.ano
          ]
        }
      }
    }

    /*RETENÇÕES ORÇAMENTÁRIAS - ANULAÇÃO DE Liquidação*/
    ftAnlRetLiq = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes.busca(criterio: "anulacao.data <= ${params.dataFinal} and anulacao.exercicio.ano = ${params.exercicio} and anulacao.liquidacao.entidade.id = ${params.entidadeId} and estadoCadastro.pronto = true and retencaoVinculo.retencaoExercicio.receita.natureza.numero is not null", campos: "anulacao(anulacao(id, data), liquidacao(empenho(exercicio(ano), numeroCadastro(numero)))), retencaoVinculo(valor)")

    for(anlRetLiq in ftAnlRetLiq){
      def keyReg = [
        "idDocumento": anlRetLiq.anulacao.anulacao.id.toString(),
        "tpRegistro" : getTipoDocumento('ANULACAO_LIQUIDACAO'),
        "data"       : anlRetLiq.anulacao.anulacao.data.format('dd/MM/yyyy'),
        "conta"      : anlRetLiq.anulacao.liquidacao.empenho.exercicio.ano == params.exercicio?'6221303':'6313'
      ]
      if(!mapCausaOrigem[keyReg]){
        mapCausaOrigem[keyReg] = [
          "movtoFisica"   : anlRetLiq.retencaoVinculo.valor,
          "movtoContabil" : 0.00,
          "diferenca"     : 0.00,
          "nroEmp"        : anlRetLiq.anulacao.liquidacao.empenho.numeroCadastro.numero,
          "anoEmp"        : anlRetLiq.anulacao.liquidacao.empenho.exercicio.ano
        ]
      }else{
        mapCausaOrigem[keyReg] << [
          "movtoFisica"   : mapCausaOrigem[keyReg].movtoFisica + anlRetLiq.retencaoVinculo.valor,
          "nroEmp"        : anlRetLiq.anulacao.liquidacao.empenho.numeroCadastro.numero,
          "anoEmp"        : anlRetLiq.anulacao.liquidacao.empenho.exercicio.ano
        ]
      }
    }

    /*RETENÇÕES ORÇAMENTÁRIAS - PAGAMENTO RESTOS*/
    retencoesPagamentos = [:]
    ftRetPag = Dados.contabilidade.v1.retencoes.pagamentos.busca(criterio: "pagamento.data <= ${params.dataFinal} and pagamento.exercicio.ano < ${params.exercicio} and pagamento.entidade.id = ${params.entidadeId} and retencaoVinculo.retencaoExercicio.receita.natureza.numero is not null",campos: "pagamento(id, data, exercicio(ano), empenho(exercicio(ano), numeroCadastro(numero)), estadoCadastro(pronto)), retencaoVinculo(valor, retencaoExercicio(receita(id)))").findAll{it.pagamento.exercicio.ano < it.pagamento.empenho.exercicio.ano}
    for(retPag in ftRetPag){
      if(retPag.pagamento.estadoCadastro.pronto){
        chavePag = [
          "pag": retPag.pagamento.id,
          "anoEmp": retPag.pagamento.empenho.exercicio.ano,
          "nroEmp": retPag.pagamento.empenho.numeroCadastro.numero
        ]
        if(!retencoesPagamentos[chavePag]){
          retencoesPagamentos[chavePag] = [
            "pag": retPag.pagamento.id,
            "data": retPag.pagamento.data,
            "anoEmp": retPag.pagamento.empenho.exercicio.ano,
            "nroEmp": retPag.pagamento.empenho.numeroCadastro.numero,
            "valor": retPag.retencaoVinculo.valor,
            "anoLiq": []
          ]
        }else{
          retencoesPagamentos[chavePag] << [
            "valor" : retencoesPagamentos[chavePag].valor + retPag.retencaoVinculo.valor
          ]
        }
      }
    }
    anosLiqRetPag = [:]
    retencoesPagamentos.values().pag.collate(limit).each{ ids ->
      Dados.contabilidade.v1.pagamentosVinculosLiquidacoes.busca(criterio: "pagamento.id in (${ids.join(',')}) and pagamento.entidade.id = ${params.entidadeId}",campos: "pagamento.id, liquidacao(exercicio(ano))").each{
        if(!anosLiqRetPag[it.pagamento.id]){
          anosLiqRetPag[it.pagamento.id] = [it.liquidacao.exercicio.ano]
        }else{
          anosLiqRetPag[it.pagamento.id] << it.liquidacao.exercicio.ano
        }
      }
    }
    retencoesPagamentos.each{ chave, retpag->
      retpag['anoLiq'] = anosLiqRetPag[retpag.pag]
      conta = ''
      if(retpag.anoLiq.contains(params.exercicio)){
        conta = '6314' 
      }else if(retpag.anoLiq.any{it < 2022}){
        conta = '6322'
      }
      def keyReg = [
        "idDocumento": retpag.pag.toString(),
        "tpRegistro" : getTipoDocumento('PAGAMENTO'),
        "data"       : retpag.data.format('dd/MM/yyyy'),
        "conta"      : conta
      ]
      if(!mapCausaOrigem[keyReg]){
        mapCausaOrigem[keyReg] = [
          "movtoFisica"   : retpag.valor,
          "movtoContabil" : 0.00,
          "diferenca"     : 0.00,
          "nroEmp"        : retpag.nroEmp,
          "anoEmp"        : retpag.anoEmp
        ]
      }else{
        mapCausaOrigem[keyReg] << [
          "movtoFisica"   : mapCausaOrigem[keyReg].movtoFisica + retpag.valor,
          "nroEmp"        : retpag.nroEmp,
          "anoEmp"        : retpag.anoEmp
        ]
      }
    }

    /*PAGAMENTO DE RESTOS DÉBITO*/
    pagsVincAgrupados = [:]
    ftPagVincLiq = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes.busca(criterio: "pagamento.data <= ${params.dataFinal} and pagamento.exercicio.ano = ${params.exercicio} and pagamento.entidade.id = ${params.entidadeId} and pagamento.empenho.exercicio.ano < ${params.exercicio}", campos: "pagamento(id, data, empenho(exercicio(ano), numeroCadastro(numero))), liquidacao(exercicio(ano)), valor")

    for(pagVincLiq in ftPagVincLiq){
      chavePagVinc = [
        "pag": pagVincLiq.pagamento.id,
        "anoLiq": pagVincLiq.liquidacao.exercicio.ano,
        "anoEmp": pagVincLiq.pagamento.empenho.exercicio.ano,
        "nroEmp": pagVincLiq.pagamento.empenho.numeroCadastro.numero
      ]
      if(!pagsVincAgrupados[chavePagVinc]){
        pagsVincAgrupados[chavePagVinc] = [
          "pag": pagVincLiq.pagamento.id,
          "data": pagVincLiq.pagamento.data,
          "anoEmp": pagVincLiq.pagamento.empenho.exercicio.ano,
          "nroEmp": pagVincLiq.pagamento.empenho.numeroCadastro.numero,
          "valor": pagVincLiq.valor,
          "anoLiq": pagVincLiq.liquidacao.exercicio.ano
        ]
      }else{
        pagsVincAgrupados[chavePagVinc] << [
          "valor" : pagsVincAgrupados[chavePagVinc].valor + pagVincLiq.valor
        ]
      }
    }
    pagsVincAgrupados.each{chave, registro ->
      if(registro.anoLiq < params.exercicio){
        conta = '6321'
      }else{
        conta = '6313'
      }
      def keyReg = [
        "idDocumento": registro.pag.toString(),
        "tpRegistro" : getTipoDocumento('PAGAMENTO'),
        "data"       : registro.data.format('dd/MM/yyyy'),
        "conta"      : conta
      ]
      if(!mapCausaOrigem[keyReg]){
        mapCausaOrigem[keyReg] = [
          "movtoFisica"   : -registro.valor,
          "movtoContabil" : 0.00,
          "diferenca"     : 0.00,
          "nroEmp"        : registro.nroEmp,
          "anoEmp"        : registro.anoEmp
        ]
      }else{
        mapCausaOrigem[keyReg] << [
          "movtoFisica"   : mapCausaOrigem[keyReg].movtoFisica - registro.valor,
          "nroEmp"        : registro.nroEmp,
          "anoEmp"        : registro.anoEmp
        ]
      }
    }

    /*PAGAMENTO DE RESTOS CRÉDITO*/
    pagsVincAgrupados.each{chave, registro ->
      if(registro.anoLiq < params.exercicio){
        conta = '6322'
      }else{
        conta = '6314'
      }
      def keyReg = [
        "idDocumento": registro.pag.toString(),
        "tpRegistro" : getTipoDocumento('PAGAMENTO'),
        "data"       : registro.data.format('dd/MM/yyyy'),
        "conta"      : conta
      ]
      if(!mapCausaOrigem[keyReg]){
        mapCausaOrigem[keyReg] = [
          "movtoFisica"   : registro.valor,
          "movtoContabil" : 0.00,
          "diferenca"     : 0.00,
          "nroEmp"        : registro.nroEmp,
          "anoEmp"        : registro.anoEmp
        ]
      }else{
        mapCausaOrigem[keyReg] << [
          "movtoFisica"   : mapCausaOrigem[keyReg].movtoFisica + registro.valor,
          "nroEmp"        : registro.nroEmp,
          "anoEmp"        : registro.anoEmp
        ]
      }
    }
    /*PAGAMENTO DE RESTOS - ANULAÇÃO CRÉDITO*/
    anulacoesPagamentos = [:]
    pagsVincAgrupados.values().pag.collate(limit).each{ ids ->
      Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos.busca(criterio: "anulacao.data <= ${params.dataFinal} and pagamento.id in (${ids.join(',')}) and pagamento.entidade.id = ${params.entidadeId}",campos: "pagamento.id, anulacao(id, valor, data)").each{
        if(!anulacoesPagamentos[it.pagamento.id]){
          anulacoesPagamentos[it.pagamento.id] = ["id": it.anulacao.id, "data": it.anulacao.data, "valor":it.anulacao.valor]
        }else{
          anulacoesPagamentos[it.pagamento.id] << ["valor":anulacoesPagamentos[it.pagamento.id].valor + it.anulacao.valor]
        }
      }
    }
    pagsVincAgrupados.each{ chave, registro->
      if(anulacoesPagamentos[registro.pag]){
        if(registro.anoLiq < params.exercicio){
          conta = '6321'
        }else{
          conta = '6313'
        }
        def keyReg = [
          "idDocumento": anulacoesPagamentos[registro.pag].id.toString(),
          "tpRegistro" : getTipoDocumento('ANULACAO_PAGAMENTO'),
          "data"       : anulacoesPagamentos[registro.pag].data.format('dd/MM/yyyy'),
          "conta"      : conta
        ]
        if(!mapCausaOrigem[keyReg]){
          mapCausaOrigem[keyReg] = [
            "movtoFisica"   : anulacoesPagamentos[registro.pag].valor,
            "movtoContabil" : 0.00,
            "diferenca"     : 0.00,
            "nroEmp"        : registro.nroEmp,
            "anoEmp"        : registro.anoEmp
          ]
        }else{
          mapCausaOrigem[keyReg] << [
            "movtoFisica"   : mapCausaOrigem[keyReg].movtoFisica + anulacoesPagamentos[registro.pag].valor,
            "nroEmp"        : registro.nroEmp,
            "anoEmp"        : registro.anoEmp
          ]
        }
      }
    }

    /*PAGAMENTO DE RESTOS - ANULAÇÃO DÉBITO*/
    pagsVincAgrupados.each{ chave, registro->
      if(anulacoesPagamentos[registro.pag]){
        if(registro.anoLiq < params.exercicio){
          conta = '6322'
        }else{
          conta = '6314'
        }
        def keyReg = [
          "idDocumento": anulacoesPagamentos[registro.pag].id.toString(),
          "tpRegistro" : getTipoDocumento('ANULACAO_PAGAMENTO'),
          "data"       : anulacoesPagamentos[registro.pag].data.format('dd/MM/yyyy'),
          "conta"      : conta
        ]
        if(!mapCausaOrigem[keyReg]){
          mapCausaOrigem[keyReg] = [
            "movtoFisica"   : -anulacoesPagamentos[registro.pag].valor,
            "movtoContabil" : 0.00,
            "diferenca"     : 0.00,
            "nroEmp"        : registro.nroEmp,
            "anoEmp"        : registro.anoEmp
          ]
        }else{
          mapCausaOrigem[keyReg] << [
            "movtoFisica"   : mapCausaOrigem[keyReg].movtoFisica - anulacoesPagamentos[registro.pag].valor,
            "nroEmp"        : registro.nroEmp,
            "anoEmp"        : registro.anoEmp
          ]
        }
      }
    }

    /* CANCELAMENTOS DE RESTOS - ANULAÇÃO DE EM Liquidação - CRÉDITO e DÉBITO*/
    ftAnlEmLiq = Dados.contabilidade.v1.anulacoes.emliquidacoesEmpenhos.busca(criterio: "anulacao.data <= ${params.dataFinal} and anulacao.exercicio.ano = ${params.exercicio} and anulacao.entidade.id = ${params.entidadeId}",campos: "cancelamentoResto, cancelamentoConcomitante, anulacao(id, data, valor), emLiquidacao(empenho(exercicio(ano), numeroCadastro(numero)))")

    for(anlEmLiq in ftAnlEmLiq){
      if(anlEmLiq.cancelamentoResto && !anlEmLiq.cancelamentoConcomitante){
        //CRÉDITO
        def keyReg = [
          "idDocumento": anlEmLiq.anulacao.id.toString(),
          "tpRegistro" : getTipoDocumento('ANULACAO_EM_LIQUIDACAO'),
          "data"       : anlEmLiq.anulacao.data.format('dd/MM/yyyy'),
          "conta"      : '6319'
        ]
        if(!mapCausaOrigem[keyReg]){
          mapCausaOrigem[keyReg] = [
            "movtoFisica"   : anlEmLiq.anulacao.valor,
            "movtoContabil" : 0.00,
            "diferenca"     : 0.00,
            "nroEmp"        : anlEmLiq.emLiquidacao.empenho.numeroCadastro.numero,
            "anoEmp"        : anlEmLiq.emLiquidacao.empenho.exercicio.ano
          ]
        }else{
          mapCausaOrigem[keyReg] << [
            "movtoFisica"   : mapCausaOrigem[keyReg].movtoFisica + anlEmLiq.anulacao.valor,
            "nroEmp"        : anlEmLiq.emLiquidacao.empenho.numeroCadastro.numero,
            "anoEmp"        : anlEmLiq.emLiquidacao.empenho.exercicio.ano
          ]
        }

        //DÉBITO
        keyReg = [
          "idDocumento": anlEmLiq.anulacao.id.toString(),
          "tpRegistro" : getTipoDocumento('ANULACAO_EM_LIQUIDACAO'),
          "data"       : anlEmLiq.anulacao.data.format('dd/MM/yyyy'),
          "conta"      : '6311/6312'
        ]
        if(!mapCausaOrigem[keyReg]){
          mapCausaOrigem[keyReg] = [
            "movtoFisica"   : -anlEmLiq.anulacao.valor,
            "movtoContabil" : 0.00,
            "diferenca"     : 0.00,
            "nroEmp"        : anlEmLiq.emLiquidacao.empenho.numeroCadastro.numero,
            "anoEmp"        : anlEmLiq.emLiquidacao.empenho.exercicio.ano
          ]
        }else{
          mapCausaOrigem[keyReg] << [
            "movtoFisica"   : mapCausaOrigem[keyReg].movtoFisica - anlEmLiq.anulacao.valor,
            "nroEmp"        : anlEmLiq.emLiquidacao.empenho.numeroCadastro.numero,
            "anoEmp"        : anlEmLiq.emLiquidacao.empenho.exercicio.ano
          ]
        }
      }
    }


    //? CON-111956: Regra para dotações iniciais e alterações orçamentárias
    for(itDED in dadosExtratoDespesas.findAll{ it.conta in mascaraValidacao }){

      def content = null
      content = EXTRUTURA_SALDOS_MICRO.items[getTipoSubDocumento(itDED.tipoRegistroDetalhamento.key)][itDED.idRegistro]

      if(content){
        if(['DOTACAO_INICIAL'].contains(itDED.tipoRegistroDetalhamento.key) || 
           ['BLOQUEIO','DESBLOQUEIO'].contains(itDED.tipoRegistroDetalhamento.key) ||
           ['CREDITO_ORCAMENTARIO','ORIGEM_CREDITO_ORCAMENTARIO'].contains(itDED.tipoRegistroDetalhamento.key) || 
           ['RESERVA_DESPESA','LIBERACAO_DESPESA'].contains(itDED.tipoRegistroDetalhamento.key)) {

          def keyReg = [
            "idDocumento": itDED.idRegistro.toString(),
            "tpRegistro" : getTipoDocumento(itDED.tipoRegistro.key),
            "data"       : itDED.data.format('dd/MM/yyyy'),
            "conta"      : contaContabilRecurso(itDED.tipoRegistroDetalhamento.key, content, itDED.idRegistro)
          ]

          if(!mapCausaOrigem[keyReg]){
            mapCausaOrigem[keyReg] = [
              "movtoFisica"   : (positivos.contains(itDED.tipoRegistroDetalhamento.key) ? itDED.valor : (itDED.valor *-1)),
              "movtoContabil" : 0.00,
              "diferenca"     : 0.00,
              "nroEmp"        : content.numEmp,
              "anoEmp"        : content.anoEmp
            ]
          }else{
            mapCausaOrigem[keyReg] << [
              "movtoFisica"   : (positivos.contains(itDED.tipoRegistroDetalhamento.key) ? mapCausaOrigem[keyReg].movtoFisica + itDED.valor : mapCausaOrigem[keyReg].movtoFisica - itDED.valor),
              "nroEmp"        : content.numEmp,
              "anoEmp"        : content.anoEmp
            ]
          }

        }

      }

    }

  }


  mapCausaOrigem.each{ key, it ->
    it['diferenca'] = (it.movtoFisica - it.movtoContabil).abs()
    conta = key.conta
    if('6221301/6221302' == key.conta){
      conta = '6221301'
    }else if('6311/6312' == key.conta){
      conta = '6311'
    }

    if(it.diferenca != 0.00 && (mascaraValidacao.contains(conta))){
      isMicro = true
      detalhe = ["Valor físico": numeros.formata(BigDecimal.valueOf(it.movtoFisica)),
                 "Valor contábil": numeros.formata(BigDecimal.valueOf(it.movtoContabil)),
                 "Dif.": numeros.formata(BigDecimal.valueOf(it.diferenca)),
                 "Data": key.data,
                 "Documento": key.tpRegistro
                ]
      if(key.idDocumento != '1'){
        detalhe << [
          "Id doc.": key.idDocumento
        ]
      }
      if(it.nroEmp != 0){
        detalhe << [
          "Número empenho": it.nroEmp,
          "Ano empenho": it.anoEmp
        ]
      }
      inconsistencias << [descricao: EXTRUTURA_SALDOS[conta].tipoConciliacao,
                          valor: EXTRUTURA_SALDOS[conta].descricao,
                          detalhes: detalhe
                         ]
    }
  }

  // imprimir "listaValidacao (${listaValidacao.size()}): " + listaValidacao
  // imprimir "inconsistencias (${inconsistencias.size()}): " + inconsistencias

  def validacao = "Foram encontradas execuções orçamentárias da despesa desequilibradas entre físico (cadastral) versus contábil (escrituração) na presente data da validação ${Datas.formatar(parametros.dataFinal.valor, 'dd/MM/yyyy')}.[G7]"
  validacao += listaValidacao.join('[G7]')

  if(!isMicro && !listaValidacao.isEmpty()){
    inconsistencias << [descricao: "Entre em contato com o seu suporte técnico.",
                        valor: "-x-" ]

    script.anexar([titulo: "Execução orçamentária da despesa: saldo físico versus saldo contábil",
                   validacao: validacao,
                   correcao: "Emita o balancete dinâmico marcando a opção \"Registros contábeis\" e analise as escriturações faltantes ou excedentes. Ou, entre em contato com seu suporte técnico. Complementarmente, abaixo listamos possíveis causas origens da diferença supracitada.",
                   nomeCampoDescricao: "Mensagem",
                   nomeCampoValor: "Sistema",
                   inconsistencias: inconsistencias])
  }else{
    script.anexar([titulo: "Execução orçamentária da despesa: saldo físico versus saldo contábil",
                   validacao: validacao,
                   correcao: "Emita o balancete dinâmico (Escriturando > Balancete dinâmico) marcando a opção \"Registros contábeis\" e verifique as escriturações faltantes ou excedentes para as citadas contas contábeis. Em \"Detalhes da validação\" listamos possíveis causas origens das diferenças apresentadas.",
                   nomeCampoDescricao: "Tipo Conciliação",
                   nomeCampoValor: "Conta Contábil",
                   inconsistencias: inconsistencias.collate(1000)[0]])
  }

}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}