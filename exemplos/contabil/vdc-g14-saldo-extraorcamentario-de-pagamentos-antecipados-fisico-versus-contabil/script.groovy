try{
  def fonteDados = importar "vdc.fonte.dados"
  def script = importar "vdc.script"
  def numeros = importar "vdc.numeros"
  def criterios = importar "vdc.criterios"
  def params = script.resolver(parametros)
  def inconsistencias = []
  params.put('dataInicial',Datas.data(params.exercicio,1,1).format('yyyy-MM-dd'))
  
  def mesInicial = params.dataInicial.substring(5,7).toInteger();
  def mesFinal = params.dataFinal.substring(5,7).toInteger();
  
  def getUltimoDiaMes = { mes, ano ->
    mes = mes.toInteger();
    ano = ano.toInteger();
    return ultimoDia = (mes == 12 ? (Datas.data(ano,mes,31)) : (Datas.data(ano,(mes+1),1) - 1.dia) )
  }
  
  def utils = importar("utilitarios_contabil_cloud")
  def filterBL = "conta.mascara like '1*' and conta.mascara not like '11111*' and conta.mascara not like '1112*' and conta.mascara not like '1113*' and conta.mascara not like '114*' and conta.mascara not like '1213*' and conta.mascara not like '1135108*'"
  def filterRC = "conta.mascara like '1*' and conta.mascara not like '11111*' and conta.mascara not like '1112*' and conta.mascara not like '1113*' and conta.mascara not like '114*' and conta.mascara not like '1213*' and conta.mascara not like '1135108*'"
  // def filterBL = "conta.mascara like '1*' and conta.mascara not like '11111*' and conta.mascara not like '114*'"
  // def filterRC = "conta.mascara like '1*' and conta.mascara not like '11111*' and conta.mascara not like '114*'"
  
  def mapCausaOrigem = [:]
  def config = [
    "exercicio": params.exercicio,
    "entidadeId": params.entidadeId,
    "configuracaoPlanoContasId": params.planoContasId,
    "dataInicial": params.dataInicial,
    "dataFinal": params.dataFinal
  ]
  
  def mapDocumeto = [
    'LANCAMENTO_CONTABIL': 'Lançamento Contábil',
    'ESTORNO_LANCAMENTO_CONTABIL' : 'Estorno do Lançamento Contábil',
    'LANCAMENTO_ABERTURA' : 'Lançamento de Abertura',
    //'LANCAMENTO_ENCERRAMENTO' : Lançamento de Encerramento',
    'SALDO_INICIAL' : 'Lançamento de Saldos Iniciais',
    'TRANSFERENCIA_BANCARIA' : 'Transferencia Bancária',
    'AJUSTE_BANCARIO' : 'Ajuste Bancário',
    'DESPESA_PPA' : 'Despesas do PPA',
    'RECEITA_PPA' : 'Receitas do PPA',
    'RECEITA_LDO' : 'Receitas da LDO',
    'DESPESA_LDO' : 'Despesas da LDO',
    'DESPESA_LOA' : 'Despesa da LOA',
    'RECEITA_LOA' : 'Receitas da LOA',
    'BLOQUEIO' : 'Bloqueio',
    'DESBLOQUEIO' : 'Desbloqueio',
    'EMPENHO' : 'Empenho',
    'ANULACAO_EMPENHO' : 'Anulação de Empenho',
    'EM_LIQUIDACAO' : 'Em Liquidação',
    'ANULACAO_EM_LIQUIDACAO' : 'Anulação de Em Liquidação',
    'LIQUIDACAO' : 'Liquidação',
    'ANULACAO_LIQUIDACAO' : 'Anulação de Liquidação',
    'PAGAMENTO' : 'Pagamento',
    'ANULACAO_PAGAMENTO' : 'Anulação de Pagamento',
    'ARRECADACAO_ORCAMENTARIA' : 'Arrecadação Orçamentária',
    'ANULACAO_ARRECADACAO_ORCAMENTARIA' : 'Anulação de Arrecadação Orçamentária',
    'ARRECADACAO_EXTRA_ORCAMENTARIA' : 'Arrecadação Extra Orçamentária',
    'ANULACAO_ARRECADACAO_EXTRA_ORCAMENTARIA' : 'Anulação de Arrecadação Extra Orçamentária',
    'DEVOLUCAO_RECEITA' : 'Devolução da Receita',
    'LANCAMENTO_RECEITA' : 'Lançamento da Receita',
    'ANULACAO_LANCAMENTO_RECEITA' : 'Anulação de Lançamento da Receita',
    'PRESTACAO_CONTAS_ADIANTAMENTO' : 'Prestação de Contas de Adiantamento',
    'ANULACAO_PRESTACAO_CONTAS_ADIANTAMENTO' : 'Anulação de Prestação de Contas de Adiantamento',
    'PROGRAMACAO_FINANCEIRA_RECEITA' : 'Programação Financeira da Receita',
    'DIVIDA' : 'Dívida',
    'ACRESCIMO_DIVIDA' : 'Acrescimo da Dívida',
    'CANCELAMENTO_PRINCIPAL_DIVIDA' : 'Cancelamento Principal da Dívida',
    'CANCELAMENTO_JUROS_DIVIDA' : 'Cancelamento de Juros da Dívida',
    'CANCELAMENTO_ENCARGOS_DIVIDA' : 'Cancelamento de Encargos da Dívida',
    'CREDITO_ORCAMENTARIO' : 'Crédito Orçamentária',
    'ALTERACAO_ORCAMENTARIA_RECEITA' : 'Alteração Orçamentária da Receita',
    'DESPESA_EXTRA' : 'Despesa Extra',
    'ANULACAO_DESPESA_EXTRA' : 'Anulação da Despesa Extra',
    'ANULACAO_DOTACAO_ORCAMENTARIA' : 'Anulação de Dotação Orçamentária',
    'PROGRAMACAO_FINANCEIRA_DESPESA' : 'Programação Financeira da Despesa',
    'PRECATORIO' : 'Precatório',
    'ACRESCIMO_PRECATORIO' : 'Acrescimo do Precatório',
    'CANCELAMENTO_PRECATORIO' : 'Cancelamento do Precatório',
    'INCORPORACAO_JUROS_DIVIDA' : 'Incorporação de Juros da Dívida',
    'INCORPORACAO_ENCARGOS_DIVIDA' : 'Incorporação de Encargos da Dívida',
    'APLICACAO_BANCARIA' : 'Aplicação Bancária',
    'RESGATE_APLICACAO_BANCARIA' : 'Resgate de Aplicação Bancária',
    'AJUSTE_BANCARIO' : 'Ajuste Bancário',
    'DEPOSITO_BANCARIO' : 'Deposito Bancário',
    'SAQUE_BANCARIO' : 'Saque Bancário',
    'CONVENIO_RECEBIDO' : 'Convênio Recebido',
    'CONVENIO_REPASSADO' : 'Convênio Repassado',
    'PRESTACAO_CONTAS_CONVENIO_RECEBIDO' : 'Prestação de Contas de Convênio Recebido',
    'PRESTACAO_CONTAS_CONVENIO_REPASSADO' : 'Prestação de Contas de Convênio Repassado',
    'ADITIVO_CONVENIO_RECEBIDO' : 'Aditivo de Convênio Recebido',
    'ADITIVO_CONVENIO_REPASSADO' : 'Aditivo de Convênio Repassado',
    'TRANSFERENCIA' : 'Transferencia',
    'DESCONTO_ADIANTAMENTO_FERIAS' : 'Desconto de Adiantamento de Férias',
    'DESCONTO_ADIANTAMENTO_13_SALARIO' : 'Desconto de Adiantamento de 13º Salário',
    'DESCONTO_ADIANTAMENTO_REMUNERACAO' : 'Desconto de Adiantamento de Remuneração',
    'APROPRIACAO_FERIAS' : 'Apropriação de Férias',
    'APROPRIACAO_13_SALARIO' : 'Apropriação do 13º Salário',
    'APROPRIACOES_DIVERSAS' : 'Apropriações Diversas',
    'BAIXA_APROPRIACAO_FERIAS' : 'Baixa de Apropriação de Férias',
    'BAIXA_APROPRIACAO_13_SALARIO' : 'Baixa de Apropriação do 13º Salário',
    'BAIXA_APROPRIACOES_DIVERSAS' : 'Baixa de Apropriações Diversas',
    'INSCRICAO_DIVIDA_ATIVA' : 'Inscrição da Dívida Ativa',
    'CANCELAMENTO_DIVIDA_ATIVA' : 'Cancelamento da Dívida Ativa',
    'PRESCRICAO_DIVIDA_ATIVA' : 'Prescrição da Dívida Ativa',
    'CONTRATACAO' : 'Contratação',
    'RESCISAO_CONTRATACAO' : 'Rescisão da Contratação',
    'ADITIVO_CONTRATO' : 'Aditivo de Contrato',
    'APOSTILAMENTO_CONTRATO' : 'Apostilamento de Contrato',
    'AJUSTE_EXTRA'           : 'Ajuste extraorçamentário'
  ]
  def getTipoDocumento = { param ->  
    if (mapDocumeto.containsKey(param)) {
      return mapDocumeto.get(param)
    }else{
      return 'N/A'
    }
  }
  
  
  def mapSubDocumento = [
    'ARRECADACAO_EXTRA' : 'ARRECADACAO_EXTRA_ORCAMENTARIA',
    'ARRECADACAO_EXTRA_RECEITA' : 'ARRECADACAO_EXTRA_ORCAMENTARIA',
    'ANULACAO_ARRECADACAO_EXTRA' : 'ANULACAO_ARRECADACAO_EXTRA_ORCAMENTARIA',
    'AJUSTE' : 'AJUSTE_BANCARIO',
    'SAQUE' : 'SAQUE_BANCARIO',  
    'SAQUE_DINHEIRO' : 'SAQUE_BANCARIO',  
    'SAQUE_BANCARIO' : 'SAQUE_BANCARIO',  
    'DEPOSITO' : 'DEPOSITO_BANCARIO', 
    'DEPOSITO_BANCARIO' : 'DEPOSITO_BANCARIO',  
    //'TRANSFERENCIA_BANCARIA' : 'TRANSFERENCIA',
    //'TRANSFERENCIA_ORIGEM' : 'TRANSFERENCIA',
    //'TRANSFERENCIA_DESTINO' : 'TRANSFERENCIA',
    //'RESGATE_APLICACAO' : 'RESGATE_APLICACAO_BANCARIA',
    //'RESGATE_CONTA_APLICACAO' : 'RESGATE_APLICACAO_BANCARIA',
    //'RESGATE_CONTA_CORRENTE' : 'RESGATE_APLICACAO_BANCARIA',
    //'PAGAMENTO' : 'BAIXA_PAGAMENTO',
    //'PAGAMENTO_BAIXA' : 'BAIXA_PAGAMENTO',
    //'PAGAMENTO_PAGAR' : 'BAIXA_PAGAMENTO',
    //'PAGAMENTO_RETENCAO' : 'RECURSO_RETENCAO_PAGAMENTO',
    'DESPESA_EXTRA_BAIXA' : 'BAIXA_DESPESA_EXTRA',
    'DESPESA_EXTRA_CLASSIFICACAO' : 'CLASSIFICACAO_DESPESA_EXTRA',
    'DESPESA_EXTRA_RETENCAO' : 'RECURSO_RETENCAO_DESPESA_EXTRA',
    //'ARRECADACAO_RECEITA'
    //'ARRECADACAO_DEDUCAO' : 'ARRECADACAO_ORCAMENTARIA',
    //'ARRECADACAO_ORCAMENTARIA_RECEITA' : 'ARRECADACAO_ORCAMENTARIA',
    //'ARRECADACAO_ORCAMENTARIA_DEDUCAO' : 'ARRECADACAO_ORCAMENTARIA',
    //'APLICACAO_BANCARIA' : 'APLICACAO_BANCARIA',
    //'APLICACAO_BANCARIA_CONTA_APLICACAO' : 'APLICACAO_BANCARIA',
    //'APLICACAO_BANCARIA_CONTA_CORRENTE' : 'APLICACAO_BANCARIA',
    //'AJUSTE_BANCARIO' : 'AJUSTE_BANCARIO',
    //'AJUSTE_BANCARIO_ENTRADA' : 'AJUSTE_BANCARIO',
    //'AJUSTE_BANCARIO_SAIDA' : 'AJUSTE_BANCARIO',
    'DEVOLUCAO_RECEITA' : 'DEVOLUCAO_RECEITA',
    'DEVOLUCAO_RECEITA_RECEITA' : 'DEVOLUCAO_RECEITA',
    //'AJUSTE_RECURSO' : 'AJUSTE_RECURSO',
    //'AJUSTE_RECURSO_ORIGEM' : 'AJUSTE_RECURSO',
    //'AJUSTE_RECURSO_DESTINO' : 'AJUSTE_RECURSO',
  ]
  def getTipoSubDocumento = { tipo ->
    if (mapSubDocumento.containsKey(tipo)) {
      return mapSubDocumento.get(tipo)
    }else{
      return tipo
    }
  }
  
  
  //* saldos contabeis
  def vlSaldoContabil = 0.00
  def fonteBalanceteDinamicoContaCorrente = Dados.contabilidade.v1.balanceteDinamicoContaCorrente.busca(
    campos: "totalCredito, saldoAnterior, saldoAtual, totalDebito, contasCorrentes(saldoAnterior, totalDebito, totalCredito, saldoAtual, contaCorrente(lote, descricao, componentes(posicao, propriedade, valor))), conta(mascara, id, mascaraFormatada, mascaraReduzida)",
    criterio: filterBL.concat(" and identificacao.tipo != 'E'"),
    parametros: config)
  for(items in fonteBalanceteDinamicoContaCorrente) { 
    def vlSaldo = 0.00
    for(cc in items.contasCorrentes.findAll{it.contaCorrente.lote == "PCASP"}){
      if(cc.contaCorrente.componentes.find{it.valor == "F"}){
        vlSaldo += cc.saldoAtual
      }
    }
    vlSaldoContabil += vlSaldo
  }
  
  //* saldo fisico
  def vlSaldoFisico = 0.00
  def vlSaldoAnterior = 0.00
  def ftSaldosDisponibilidadeRecursos = Dados.contabilidade.v1.saldosDisponibilidadeRecursos.busca(
    campos: "id, enquadramento, dinheiro, tipoConta, saldoAnterior, saldoEntrada, saldoSaida, saldoAtual, contaBancariaEntidade(id, descricao), recurso(id, numero, descricao), entidade(id, nome),retencaoExercicio.retencao.pagamentoAntecipado,receitaExtraExercicio.receitaExtra.tipo",
    criterio : "entidade.id = ${params.entidadeId} and enquadramento = 'DISPONIVEL' and (retencaoExercicio.id is not null or receitaExtraExercicio.id is not null)",
    parametros : ["dataInicial" : params.dataInicial , "dataFinal" : params.dataFinal]
  )
  for(items in ftSaldosDisponibilidadeRecursos){
    vlSaldoFisico += items.saldoAtual
    vlSaldoAnterior += items.saldoAnterior
  }
  
  def isDetalhamentoValidacao = vlSaldoFisico != vlSaldoContabil
  
  if(isDetalhamentoValidacao){
    def vlSaldoInicialCtb = 0.00
    
    criterioMovRecurso = "entidade.id = ${params.entidadeId} and exercicio.ano = ${params.exercicio} and saldoInicial = false and enquadramento = 'DISPONIVEL' and (retencaoExercicio.id is not null or receitaExtraExercicio.id is not null)"
    
    for(mes in mesInicial..mesFinal){ 
      
      dtInicial = "$params.exercicio-${String.format("%02d",mes)}-01";
      dtFinal = (mes == mesFinal ? "$params.dataFinal" : getUltimoDiaMes(mes,params.exercicio).formatar('yyyy-MM-dd') );
      
      //* verificação contabil
      
      def fonteRegistroContabil = Dados.contabilidade.v1.registroContabil.busca(
        campos: "valor, data, documento(documentoOrigemId, tipo), conta(mascara, id), exercicio(ano), entidade(id),contasCorrentes(componentes(posicao, propriedade, valor), lote, descricao, tipo, valor, chaveContaCorrente), id, registroContabilId, historico, identificacao, tipo",
        criterio: filterRC.concat(" and (data >= $dtInicial and data <= $dtFinal) and identificacao.tipo != 'E'"),
        // criterio: filterRC.concat(" and (data >= $dtInicial and data <= $dtFinal) and documento.documentoOrigemId = 5089219"),
        parametros: [
          "exercicio": params.exercicio,
          "entidadeId": params.entidadeId,
          "configuracaoPlanoContasId": params.planoContasId
        ]
      )
      for(RG in fonteRegistroContabil){
        if(getTipoDocumento(RG.documento.tipo) == "Lançamento de Saldos Iniciais"){
          def contasCorrentes = RG.contasCorrentes.findAll{it.lote == 'PCASP' && 
            it.componentes.find{aux -> aux.propriedade == 'Atributo'}.valor == "F"}
          contasCorrentes.each{
            vlSaldoInicialCtb += (it.tipo == "D" ? it.valor : (it.valor *-1))
          }
          continue
        }
        def vlrLancamento = 0.00
        RG.contasCorrentes.findAll{it.lote == 'PCASP' && 
          it.componentes.find{aux -> aux.propriedade == 'Atributo'}.valor == "F"}.each{
          vlrLancamento += (it.tipo == "D" ? it.valor : (it.valor *-1))
        }
        if(vlrLancamento == 0.00){
          continue
        }
        
        
        def keyReg = [
          "idDocumento": "${RG.documento.documentoOrigemId}",
          "tpRegistro" : "${getTipoDocumento(RG.documento.tipo)}",
          "data"       : RG.data.format('dd/MM/yyyy')
        ]
        if(!mapCausaOrigem[keyReg]){
          mapCausaOrigem[keyReg] = [
            "documento"     : "${getTipoDocumento(RG.documento.tipo)}",
            "data"          : RG.data.format('dd/MM/yyyy'),
            "idDocumento"   : "${RG.documento.documentoOrigemId}",
            "movtoFisica"   : 0.00,
            "movtoContabil" : vlrLancamento,
            "diferenca"     : 0.00,
            "tipo"          : RG.documento.tipo
          ]
        }else{
          mapCausaOrigem[keyReg] << [
            "movtoContabil" : mapCausaOrigem[keyReg].movtoContabil + vlrLancamento
          ]
        }
      }
      
      //* verificação fisico
      
      def fonteMovimentacoesRecursos = Dados.contabilidade.v1.movimentacoesRecursos.busca(
        campos: "idRegistro, tipoRegistro, data, valor, fator, id,retencaoExercicio.retencao.pagamentoAntecipado,receitaExtraExercicio.receitaExtra.tipo",
        criterio: criterioMovRecurso.concat(" and (data >= $dtInicial and data <= $dtFinal)"),
        // criterio: criterioMovRecurso.concat(" and (data >= $dtInicial and data <= $dtFinal) and idRegistro = 5089219"),
      )
      for(MOV in fonteMovimentacoesRecursos) {
        def keyReg = [
          "idDocumento": "${MOV.idRegistro}",
          "tpRegistro" : "${getTipoDocumento(getTipoSubDocumento(MOV.tipoRegistro.key))}",
          "data"       : MOV.data.format('dd/MM/yyyy')
        ]
        if(!mapCausaOrigem[keyReg]){
          mapCausaOrigem[keyReg] = [
            "documento"     : "${getTipoDocumento(getTipoSubDocumento(MOV.tipoRegistro.key))}",
            "data"          : MOV.data.format('dd/MM/yyyy'),
            "idDocumento"   : "${MOV.idRegistro}",
            "movtoFisica"   : (MOV.fator == "POSITIVO" ? MOV.valor : (MOV.valor *-1)),
            "movtoContabil" : 0.00,
            "diferenca"     : 0.00,
            "tipo" :  MOV.tipoRegistro.key
          ]
        }else{
          mapCausaOrigem[keyReg] << [
            "movtoFisica"   : (MOV.fator == "POSITIVO" ? mapCausaOrigem[keyReg].movtoFisica  + MOV.valor : mapCausaOrigem[keyReg].movtoFisica  - MOV.valor)
          ]
          continue ;
        }
      }
    }
    
    //** verificando os lançamentos de Saldo Inicial e Abertura
    
    for(it in mapCausaOrigem){
      def vl = (it.value.movtoContabil.abs() - it.value.movtoFisica.abs()).abs()
      if(vl != 0.00){
        mapCausaOrigem[it.key] << [
          "movtoFisica"   : mapCausaOrigem[it.key].movtoFisica.abs(),
          "movtoContabil" : mapCausaOrigem[it.key].movtoContabil.abs(),
          "diferenca" : vl
        ]
      }else{
        continue;
      }
    }
    
    mapCausaOrigem[[
      "idDocumento": "1",
      "tpRegistro" : "Saldos Iniciais",
      "data"       : parametros.dataInicial.valor.format('dd/MM/yyyy')
    ]] = [
      "documento"     : "Saldos Iniciais",
      "data"          : parametros.dataInicial.valor.format('dd/MM/yyyy'),
      "idDocumento"   : "1",
      "movtoFisica"   : vlSaldoAnterior,
      "movtoContabil" : vlSaldoInicialCtb,
      "diferenca"     : (vlSaldoAnterior - vlSaldoInicialCtb).abs()
    ]
  }
  
  
  def isMicro = false
  
  mapCausaOrigem.findAll{it.value.diferenca != 0.00}.each{ 
    isMicro = true
    inconsistencias << [descricao: it.value.documento,
                        valor: it.value.data,
                        detalhes: ["Id doc." : it.value.idDocumento.toString(),
                                   "Valor físico": numeros.formata(BigDecimal.valueOf(it.value.movtoFisica)),
                                   "Valor contábil": numeros.formata(BigDecimal.valueOf(it.value.movtoContabil)),
                                   "Dif.": numeros.formata(BigDecimal.valueOf(it.value.diferenca))]] 
  }
  
  
  def validacao = "Foram encontrados saldos extraorçamentários de pagamentos antecipados desequilibrados entre físico versus contábil (grupo 1F (exceto 11111F, 1112F, 1113F, 1135108F, 114F e 1213F)) na presente data da validação ${parametros.dataFinal.valor.format('dd/MM/yyyy')}:[#]"
  validacao += "Saldo físico     : R\$ ${numeros.formata(BigDecimal.valueOf(vlSaldoFisico))}[#]"
  validacao += "Saldo contábil : R\$ ${numeros.formata(BigDecimal.valueOf(vlSaldoContabil))}[#]"
  validacao += "Diferença        : R\$ ${numeros.formata(BigDecimal.valueOf(vlSaldoContabil-vlSaldoFisico))}"
  
  
  imprimir "Saldo físico : ${numeros.formata(BigDecimal.valueOf(vlSaldoFisico))}"
  imprimir "Saldo contábil : ${numeros.formata(BigDecimal.valueOf(vlSaldoContabil))}"
  imprimir "Diferença : ${BigDecimal.valueOf(vlSaldoContabil-vlSaldoFisico).abs()}"
  
  if(!isMicro && isDetalhamentoValidacao){  
    inconsistencias << [descricao: "Entre em contato com o seu suporte técnico.",
                        valor: "-x-" ]
    
    script.anexar([titulo: "Saldo extraorçamentário de pagamentos antecipados físico versus contábil",
                   validacao: validacao,
                   correcao: "Emita os relatórios 'Balancete dos Recursos (visão ‘Disponibilidade das fontes de recurso')' - coluna 'Pagamentos antecipados' e 'Balancete de Verificação' no Contábil (Cloud) e analise as diferenças apresentadas. Ou, entre em contato com seu suporte técnico. Complementarmente, abaixo listamos possíveis causas origens da diferença supracitada.",
                   nomeCampoDescricao: "Mensagem",
                   nomeCampoValor: "Sistema",
                   inconsistencias: inconsistencias])
  }else{
    imprimir "Total Registros Diff :  ${mapCausaOrigem.values().diferenca.sum()}"
    script.anexar([titulo: "Saldo extraorçamentário de pagamentos antecipados físico versus contábil",
                   validacao: validacao,
                   correcao: "Emita os relatórios 'Balancete dos Recursos (visão ‘Disponibilidade das fontes de recurso')' - coluna 'Pagamentos antecipados' e 'Balancete de Verificação' no Contábil (Cloud) e analise as diferenças apresentadas. Ou, entre em contato com seu suporte técnico. Complementarmente, abaixo listamos possíveis causas origens da diferença supracitada.",
                   nomeCampoDescricao: "Documento",
                   nomeCampoValor: "Data",
                   inconsistencias: inconsistencias])
  }
  
  
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}
