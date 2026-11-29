try{
  fonteDados = importar "vdc.fonte.dados"
  script = importar "vdc.script"
  numeros = importar "vdc.numeros"
  criterios = importar "vdc.criterios"
  mapCausaOrigem = [:]
  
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
  
  def params = script.resolver(parametros)
  def mesFinal = params.dataFinal.substring(5,7).toInteger();
  
  
  def EXTRUTURA_SALDOS = [
    "contabil": 0.00,
    "fisico": 0.00,
    "diferenca": 0.00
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
      default: return tipo ; break;
    }
  }
  
  
  def mascaras = ['6212', '6213']
  def saldoContabil = {
    criterioBalancete = "("
    for(i = 0; i < mascaras.size(); i++){
      criterioBalancete += "conta.mascara like '${mascaras[i]}*'"
      if(i != (mascaras.size() -1) ){ criterioBalancete += " or "}
    }
    criterioBalancete += ")"
    criterioBalancete += " and identificacao.tipo != 'E' and conta.tipo = 'A'"
    def fonteBalanceteDinamico = Dados.contabilidade.v1.balanceteDinamico.busca(
      campos: "conta(mascara, mascaraFormatada, id), saldoAnterior, saldoAtual, totalDebito, totalCredito",
      criterio: criterioBalancete,
      parametros:["dataFinal":params.dataFinal,"dataInicial":params.dataInicial,"configuracaoPlanoContasId": params.planoContasId,"entidadeId":params.entidadeId,"exercicio":params.exercicio]
    )
    for(fonte in fonteBalanceteDinamico){
      EXTRUTURA_SALDOS['contabil'] += fonte.saldoAtual    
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
      def criterioData = "(dataMovimentacao >= ${dtInicial} and dataMovimentacao <= ${dtFinal})"
      
      filtroRegistrosExtratoReceitas = "entidade.id = ${params.entidadeId} and exercicio.ano = ${params.exercicio} and ${criterioData} and tipoRegistroDetalhamento in ('ARRECADACAO_RECEITA','LIQUIDACAO_RETENCAO','PAGAMENTO_RETENCAO','DESPESA_EXTRA_RETENCAO','ANULACAO_ARRECADACAO_DEDUCAO','ANULACAO_ARRECADACAO_RECEITA','ANULACAO_LIQUIDACAO_RETENCAO','ANULACAO_PAGAMENTO_RETENCAO','ANULACAO_DESPESA_EXTRA_RETENCAO','ARRECADACAO_DEDUCAO','DEVOLUCAO_RECEITA')"
      
      positivos = ['ARRECADACAO_RECEITA','LIQUIDACAO_RETENCAO','PAGAMENTO_RETENCAO','DESPESA_EXTRA_RETENCAO','ANULACAO_ARRECADACAO_DEDUCAO']
      Dados.contabilidade.v1.registrosExtratoReceitas.busca(campos:"entidade(id), exercicio(ano), data, idRegistro, tipoRegistroDetalhamento, valor, tipoRegistro", criterio: filtroRegistrosExtratoReceitas, ordenacao: "idRegistro asc").each{ itemRegExtRec ->
        
        valor = (itemRegExtRec.valor * -1)
        if(positivos.contains(itemRegExtRec.tipoRegistroDetalhamento.key)){ 
          valor = itemRegExtRec.valor
        }
        EXTRUTURA_SALDOS['fisico'] += valor
        
        keyReg = [
          "idDocumento": itemRegExtRec.idRegistro.toString(),
          "tpRegistro" : getTipoDocumento(getTipoSubDocumento(itemRegExtRec.tipoRegistro.key)),
          "data"       : itemRegExtRec.data.format('dd/MM/yyyy')
        ]      
        if(!mapCausaOrigem[keyReg]){
          mapCausaOrigem[keyReg] = [
            "movtoFisica"   : valor,
            "movtoContabil" : 0.00,
            "diferenca"     : 0.00,
            "tipo"          : itemRegExtRec.tipoRegistro.key  
          ]
        }else{
          mapCausaOrigem[keyReg] << [
            "movtoFisica" : mapCausaOrigem[keyReg].movtoFisica + valor
          ]
        }
      }
    }
  }
  
  saldoContabil()
  saldoFisico()
  
  def inconsistencias = []
  
  EXTRUTURA_SALDOS['contabil'] = EXTRUTURA_SALDOS.contabil.abs()
  
  def isDetalhamentoValidacao = (EXTRUTURA_SALDOS.fisico - EXTRUTURA_SALDOS.contabil) != 0.00
  def isMicro = false
  
  if(isDetalhamentoValidacao){
    for(masc in mascaras){
      def fonteRegistroContabil = Dados.contabilidade.v1.registroContabil.busca(
        campos: "valor, data, documento(documentoOrigemId, tipo), conta(mascara, mascaraReduzida, id), exercicio(ano), entidade(id),contasCorrentes(componentes(posicao, propriedade, valor), lote, descricao, tipo, valor, chaveContaCorrente), id, registroContabilId, historico, identificacao, tipo",
        criterio: "identificacao.tipo != 'E' and conta.mascara like '${masc}*' and (data >= ${params.dataInicial} and data <= ${params.dataFinal})",
        parametros: [
          "exercicio": params.exercicio,
          "entidadeId": params.entidadeId,
          "configuracaoPlanoContasId": params.planoContasId
        ]
      )
      for(RG in fonteRegistroContabil){
        keyReg = [
          "idDocumento": ['SALDO_INICIAL', 'LANCAMENTO_ABERTURA'].contains(RG.documento.tipo)? "1" : RG.documento.documentoOrigemId.toString(),
          "tpRegistro" : getTipoDocumento(getTipoSubDocumento(['SALDO_INICIAL', 'LANCAMENTO_ABERTURA'].contains(RG.documento.tipo)?'SALDO_INICIAL':RG.documento.tipo)),
          "data"       : RG.data.format('dd/MM/yyyy')
        ]      
        if(!mapCausaOrigem[keyReg]){
          mapCausaOrigem[keyReg] = [
            "movtoFisica"   : 0.00,
            "movtoContabil" : (RG.tipo == "C" ? RG.valor : (RG.valor *-1)),
            "diferenca"     : 0.00,
            "tipo"          : RG.documento.tipo       
          ]
        }else{
          mapCausaOrigem[keyReg] << [
            "movtoContabil" : (RG.tipo == "C" ? mapCausaOrigem[keyReg].movtoContabil + RG.valor : mapCausaOrigem[keyReg].movtoContabil - RG.valor)
          ]
        }
      }
    } 
    
    mapCausaOrigem.each{ key, it ->
      it['diferenca'] = it.movtoFisica - it.movtoContabil
      
      if(it.diferenca != 0.00){  
        isMicro = true
        inconsistencias << [descricao: key.tpRegistro ,
                            valor: key.data,
                            detalhes: ["Id doc.": key.idDocumento,
                                       "Valor físico": numeros.formata(BigDecimal.valueOf(it.movtoFisica)),
                                       "Valor contábil": numeros.formata(BigDecimal.valueOf(it.movtoContabil)),
                                       "Dif.": numeros.formata(BigDecimal.valueOf(it.diferenca))
                                      ]
                           ]
        
      }
    }
  }
  
  imprimir inconsistencias.size()
  
  def validacao = "Foram encontradas execuções orçamentárias da receita desequilibradas entre físico (cadastral) versus contábil (grupos 6212 e 6213) na presente data da validação ${ultimoDiaMes(mesFinal.toInteger(),params.exercicio).formatar('dd/MM/yyyy')}.[#]"
  validacao += "Saldo físico     : R\$ ${numeros.formata(BigDecimal.valueOf(EXTRUTURA_SALDOS.fisico))}[#]" 
  validacao += "Saldo contábil : R\$ ${numeros.formata(BigDecimal.valueOf(EXTRUTURA_SALDOS.contabil))}[#]" 
  validacao += "Diferença        : R\$ ${numeros.formata(BigDecimal.valueOf(EXTRUTURA_SALDOS.fisico - EXTRUTURA_SALDOS.contabil))}"
  
  if(!isMicro && isDetalhamentoValidacao){  
    inconsistencias << [descricao: "Entre em contato com o seu suporte técnico.",
                        valor: "-x-" ]
    
    script.anexar([titulo: "Execução orçamentária da receita: saldo físico versus saldo contábil",
                   validacao: validacao,
                   correcao: "Emita o balancete dinâmico marcando a opção \"Registros contábeis\" e analise as escriturações faltantes ou excedentes. Ou, entre em contato com seu suporte técnico. Complementarmente, abaixo listamos possíveis causas origens da diferença supracitada.",
                   nomeCampoDescricao: "Mensagem",
                   nomeCampoValor: "Sistema",
                   inconsistencias: inconsistencias])
  }else{
    script.anexar([titulo: "Execução orçamentária da receita: saldo físico versus saldo contábil",
                   validacao: validacao,
                   correcao: "Emita o balancete dinâmico marcando a opção \"Registros contábeis\" e analise as escriturações faltantes ou excedentes. Ou, entre em contato com seu suporte técnico. Complementarmente, abaixo listamos possíveis causas origens da diferença supracitada.",
                   nomeCampoDescricao: "Documento",
                   nomeCampoValor: "Data",
                   inconsistencias: inconsistencias.collate(1000)[0]])
  }
  
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}
