try{
  
  fonteDados = importar "vdc.fonte.dados"
  script = importar "vdc.script"
  numeros = importar "vdc.numeros"
  criterios = importar "vdc.criterios"
  vdc_descarte = null
  mContaCorrenteDescarte = [:]
  mContaCorrenteDescarte["7-Empenho"] = ["2111104030000000000"]
  tentar{ // componente estadual
    vdc_descarte = importar "vdc.descarte"
  }
  
  // descarte dinamico implementado diretamente na validação.
  def descarteContaCorrenteVDCG4 = [
    'Gerencial': ['Dívida Fundada'],
    'SIM-AM'   : ['Dívida Fundada','Ano dívida ativa','Contratos','Credor+nome']
  ]
  
  def getDescarteContaCorrenteVDCG4 = { param ->
    switch(param){
      case { it -> ((it.mascara.take(1) == "1" && it.mascara.take(3) != "111") || 
                    (it.uf == "SC" && it.mascara.take(2) in ["21","22"] && it.mascara.take(4) in ["2188"] == false) || //* @CON-114013: Removida a conta "2288" da regra de descarte para que desconsidere-a da validação
                    (it.uf != "SC" && it.mascara.take(2) in ["21","22"] && it.mascara.take(4) in ["2188","2288"] == false)) &&
        it.lote in ["Gerencial","SIM-AM","e-Sfinge"] && it.descricao in ["Destinação de recurso","2-Destinação de Recursos","7-Empenho"] }: //* @CON-120058: Retornada regra de descarte do CC 7, conforme v.35
        isDescarte = true; break;
      case { it -> (it.mascara.take(1) == "1" || it.mascara.take(2) in ["21", "22"]) && it.lote in ["Gerencial","SIM-AM"] && it.descricao in ["Credor"] }:
        isDescarte = true; break;
      case { it -> it.mascara == "2111104030000000000" && it.lote in ["e-Sfinge"] && it.descricao in ["7-Empenho"] }:
        default: isDescarte = false; break
    }
    return isDescarte
  }
  
  
  def params = script.resolver(parametros)
  
  def uf = Dados.contabilidade.v1.entidades.busca(criterio: "id in ($params.entidadeId)", campos: "uf", primeiro : true).uf;
  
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
  
  def inconsistencias = []
  def causaOrigemSemRalacContaCorrente = [:]
  
  def buscaDocumentosEscriturados = { filtro ->
    documentosEscriturados = [:]
    
    dadosDocumentosEscriturados = fonteDados.documentosEscriturados().busca(criterio: filtro.replaceAll("'", ""),
                                                                            campos: "id, valor",
                                                                            parametros: fonteDados.pathParamsDocumentosEscriturados_GET(params))
    for (documento in dadosDocumentosEscriturados) {
      documentosEscriturados[documento.id] = documento.valor
    }
    return documentosEscriturados
  }
  
  def contasRelacContaCorrente = { param ->
    def mascaras = []
    def criterioContasRelacContaCorrente = "configuracao.configuracao.id = $param.idPlanoContas and configuracao.exercicio.ano = $param.exercicio and configuracao.entidade.id = $param.entidade"
    dadosConfiguracao = fonteDados.configuracaoContaCorrenteMascarasContas().busca(campos: "configuracao(lote,descricao), mascara, mascaraReduzida",
                                                                                   criterio: criterioContasRelacContaCorrente)
    
    for (dado in dadosConfiguracao) {
      if(descarteContaCorrenteVDCG4.keySet()){
        isDescarteByConta = getDescarteContaCorrenteVDCG4([mascara: dado.mascara, lote: dado.configuracao.lote, descricao: dado.configuracao.descricao, uf: param.uf])
        if(dado.configuracao.descricao in descarteContaCorrenteVDCG4[dado.configuracao.lote] || isDescarteByConta) {
          mContaCorrenteDescarte[dado.configuracao.descricao] = (mContaCorrenteDescarte.get(dado.configuracao.descricao) ?: []) + [dado.mascara]
          continue
        }
      }
      mascaras << [ mascaraReduzida : dado.mascaraReduzida, lote : dado.configuracao.lote, descricao: dado.configuracao.descricao ]
    }
    return mascaras.groupBy { it -> it.mascaraReduzida }
  }
  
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
      case 'AJUSTE_EXTRA_ORCAMENTARIO' : tipoLancamento = "Ajuste Extraorçamentário"; break;
      default: tipoLancamento = "N/A" ;
    }
    return tipoLancamento
  }
  
  def getSaldoContaCorrenteLancamento = { param ->
    def newMap = [:]
    for(it in param.contasCorrentes){
      def chaveCorrente = [lote : it.lote , descricao : it.descricao]
      if(newMap[chaveCorrente]){
        newMap[chaveCorrente] << [
          totalCredito : BigDecimal.valueOf(newMap[chaveCorrente].totalCredito) + ((it.tipo == "C") ? BigDecimal.valueOf(it.valor) : 0.00),
          totalDebito  : BigDecimal.valueOf(newMap[chaveCorrente].totalDebito) + ((it.tipo == "D") ? BigDecimal.valueOf(it.valor) : 0.00)
        ]
      }else{
        newMap[chaveCorrente] = [
          totalCredito : ((it.tipo == "C") ? BigDecimal.valueOf(it.valor) : 0.00),
          totalDebito  : ((it.tipo == "D") ? BigDecimal.valueOf(it.valor) : 0.00)
        ]
      }
    }
    
    newMap.each{ a,b ->
      newMap[a] << [saldoContaCorrente : (newMap[a].totalDebito - newMap[a].totalCredito)]
      if(newMap[a].saldoContaCorrente >= 0){
        newMap[a] << [ tipoLancamentoContaCorrente : "D" ]
      }else{
        newMap[a] << [ tipoLancamentoContaCorrente : "C" , saldoContaCorrente : BigDecimal.valueOf(newMap[a].saldoContaCorrente.abs()) ]
      }
    }
    return newMap
  }
  
  getValidationCausaOrigem = { param ->
    def validation = false
    def paramValidation = [
      saldoContaCorrente : BigDecimal.valueOf(param.dadosContaCorrente.saldoContaCorrente),
      tipoContaCorrente : param.dadosContaCorrente.tipoLancamentoContaCorrente,
      saldoLancamento : BigDecimal.valueOf(param.dadosLancamento.valor),
      tipoLancamento : param.dadosLancamento.tipo
    ]
    switch (paramValidation){
      case {it -> it.saldoContaCorrente != it.saldoLancamento && it.tipoContaCorrente == it.tipoLancamento} : validation = true ; break ;
      case {it -> it.saldoContaCorrente == it.saldoLancamento && it.tipoContaCorrente != it.tipoLancamento} : validation = true ; break ;
      case {it -> it.saldoContaCorrente != it.saldoLancamento && it.tipoContaCorrente != it.tipoLancamento} : validation = true ; break ;
      default: validation = false
    }
    return validation
  }
  
  def newMapPreValidacao = [:]
  def newMapCausaOrigem = [:]
  def newMapDocumentosEscriturados = [:]
  def newMapRelacContaCorrente = contasRelacContaCorrente([idPlanoContas : params.planoContasId , entidade : params.entidadeId , exercicio: params.exercicio, uf: uf ])
  
  def param = [
    exercicio                : params.exercicio,
    entidadeId               : params.entidadeId,
    configuracaoPlanoContasId: params.planoContasId,
    dataInicial              : params.dataInicial,
    dataFinal                : params.dataFinal
  ]
  
  //   imprimir "param: ${JSON.escrever(param)}"
  
  def camposFonte = "conta(id, mascaraFormatada, mascaraReduzida, descricao), saldoAnterior, saldoAtual, totalDebito, totalCredito"
  def criterioFonte = "conta.tipo = 'A'"
  //def criterioFonte = "conta.tipo = 'A' and conta.mascara in ('1131102005100000000')"
  def fonteBalancete = Dados.contabilidade.v1.balanceteDinamico
  fonteBalancete = fonteBalancete.busca(campos : camposFonte , criterio: criterioFonte , parametros: param)
  for(balancete in fonteBalancete){
    def chave = [idConta : balancete.conta.id]
    def content = [
      conta : balancete.conta.mascaraFormatada,
      descricao : balancete.conta.descricao,
      mascaraReduzida : balancete.conta.mascaraReduzida ,
      saldoInicial : BigDecimal.valueOf(balancete.saldoAnterior),
      totalDebito : BigDecimal.valueOf(balancete.totalDebito),
      totalCredito : BigDecimal.valueOf(balancete.totalCredito),
      saldoAtual : BigDecimal.valueOf(balancete.saldoAtual),
      contasCorrentes : []
    ]
    
    newMapPreValidacao[chave] = content ;
  }
  
  // saldos das contas por conta corrente
  
  for(lContas in newMapPreValidacao.keySet().idConta.collate(20)){
    camposFonte = "contasCorrentes(contaCorrente(lote, descricao), saldoAtual), saldoAtual, conta(id,descricao,mascaraFormatada,mascaraReduzida)"
    def fonteBalanceteContaCorrente = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteResumido
    def criterioFonteResumido = "conta.tipo = 'A' and conta.id in (${lContas.join(',')})"
    //def criterioFonteResumido = "conta.tipo = 'A' and conta.mascara in ('1131102005100000000')"
    fonteBalanceteContaCorrente = fonteBalanceteContaCorrente.busca(campos: camposFonte , criterio : criterioFonteResumido , parametros : param);
    for (balancete in fonteBalanceteContaCorrente){
      def chave = [idConta : balancete.conta.id]
      def newMapContaCorrente = [:]
      def configContaCorrenteConta = [:]
      configContaCorrenteConta[balancete.conta.id] = [contasCorrentes : []]
      
      defaultContaCorrenteConta = {
        for(i = 1; i <= balancete.conta.mascara.length() ; i++){
          def key = balancete.conta.mascara.take(i)
          // imprimir "key : ${key} >> ${newMapRelacContaCorrente[key].collect{[lote : it.lote , descricao : it.descricao]}.groupBy().keySet()}"
          if(newMapRelacContaCorrente[key]){
            configContaCorrenteConta[balancete.conta.id].contasCorrentes += newMapRelacContaCorrente[key].collect{[lote : it.lote , descricao : it.descricao]}.groupBy().keySet()
          }
        }
      }
      
      defaultContaCorrenteConta()
      //   imprimir  "@@@ configContaCorrenteConta: ${configContaCorrenteConta}"
      for(arrayLote in balancete.contasCorrentes){
        if(vdc_descarte){
          def isValidCC = false
          // valida lote com mascara da conta
          if(arrayLote.contaCorrente.lote in vdc_descarte.descarteContaCorrenteMascaraContaVDCG4.keySet()){
            for(get in vdc_descarte.descarteContaCorrenteMascaraContaVDCG4[arrayLote.contaCorrente.lote]){
              if(balancete.conta.mascara.take(get.key) in get.value){
                // imprimir "**$balancete.conta.mascara (${balancete.conta.mascara.take(get.key)}) |${arrayLote.contaCorrente.descricao}/${arrayLote.contaCorrente.lote}|  >> R\$${numeros.formata(BigDecimal.valueOf(newMapPreValidacao[chave].saldoAtual))}  >> R\$${numeros.formata(BigDecimal.valueOf(arrayLote.saldoAtual))}"
                isValidCC = true;
                break;
              }
            }
            if(isValidCC){ continue }
          }
          // valida conta conta corrente
          isDescarteByContaCorrente = vdc_descarte.descarteContaCorrenteVDCG4([mascara: balancete.conta.mascara, lote: arrayLote.contaCorrente.lote, descricao: arrayLote.contaCorrente.descricao])
          if(isDescarteByContaCorrente){ continue }
          if(mContaCorrenteDescarte.get(arrayLote.contaCorrente.descricao) && mContaCorrenteDescarte.get(arrayLote.contaCorrente.descricao).contains(balancete.conta.mascara)){
            continue
          }
        }
        // imprimir "arrayLote (v1): ${JSON.escrever(arrayLote)}"
        setMap = { mapIt ->
          def chaveLote = [lote : arrayLote.contaCorrente.lote , descricao : arrayLote.contaCorrente.descricao ]
          if(mapIt[chaveLote]){
            mapIt[chaveLote] << [
              saldoAtualCredito : BigDecimal.valueOf(mapIt[chaveLote].saldoAtualCredito) + ((arrayLote.saldoAtual < 0) ? BigDecimal.valueOf(arrayLote.saldoAtual.abs()) : 0.00),
              saldoAtualDebito : BigDecimal.valueOf(mapIt[chaveLote].saldoAtualDebito) + ((arrayLote.saldoAtual >= 0) ? BigDecimal.valueOf(arrayLote.saldoAtual) : 0.00)
            ]
          }else{
            mapIt[chaveLote] = [
              saldoAtualCredito : ((arrayLote.saldoAtual < 0) ? BigDecimal.valueOf(arrayLote.saldoAtual.abs()) : 0.00),
              saldoAtualDebito : ((arrayLote.saldoAtual >= 0) ? BigDecimal.valueOf(arrayLote.saldoAtual) : 0.00)
            ]
          }
        }
        def mascaraReduzida = balancete.conta.mascaraReduzida
        // imprimir mascaraReduzida
        if(!newMapRelacContaCorrente[mascaraReduzida].find { it.lote == arrayLote.contaCorrente.lote && it.descricao == arrayLote.contaCorrente.descricao}){
          //? nova etapa que mostra os lançamentos que possuem conta corrente que não estão nas configurações de conta corrente da base
          if(!configContaCorrenteConta[balancete.conta.id].contasCorrentes.descricao.contains(arrayLote.contaCorrente.descricao)){
            if(descarteContaCorrenteVDCG4[arrayLote.contaCorrente.lote]?:[].contains(arrayLote.contaCorrente.descricao)){
              continue
            }
            // imprimir "** Lotes que não existem conta corrente vinculado : ${balancete.conta.mascara} -  ${arrayLote.contaCorrente.lote} - ${arrayLote.contaCorrente.descricao}"
            if(causaOrigemSemRalacContaCorrente[balancete.conta.id]){
              causaOrigemSemRalacContaCorrente[balancete.conta.id].contasCorrentes.add(lote : arrayLote.contaCorrente.lote , descricao : arrayLote.contaCorrente.descricao)
            }else{
              causaOrigemSemRalacContaCorrente[balancete.conta.id] = [contasCorrentes : [[lote : arrayLote.contaCorrente.lote , descricao : arrayLote.contaCorrente.descricao]]]
            }
          }
          continue;
        }else{
          setMap(newMapContaCorrente)
        }
      }
      
      //   imprimir "causaOrigemSemRalacContaCorrente : ${causaOrigemSemRalacContaCorrente}"
      
      def arrayOk = []
      newMapContaCorrente.each{ key , saldos ->
        def vlrSaldoAtual = 0
        def ArrayCC = []
        tentar{
          vlrSaldoAtual = BigDecimal.valueOf(newMapPreValidacao[chave].saldoAtual)
          ArrayCC = newMapPreValidacao[chave].contasCorrentes
        }
        if(vlrSaldoAtual == 0 && ArrayCC.size() == 0){
          def content = [
            conta : balancete.conta.mascaraFormatada,
            descricao : balancete.conta.descricao,
            mascaraReduzida : balancete.conta.mascaraReduzida ,
            saldoInicial : BigDecimal.valueOf(0),
            totalDebito : BigDecimal.valueOf(0),
            totalCredito : BigDecimal.valueOf(0),
            saldoAtual : BigDecimal.valueOf(0),
            contasCorrentes : []
          ]
          newMapPreValidacao[chave] = content
        }
        // imprimir "@@ BigDecimal.valueOf($saldos.saldoAtualDebito) - BigDecimal.valueOf($saldos.saldoAtualCredito)) != $vlrSaldoAtual"
        if((BigDecimal.valueOf(saldos.saldoAtualDebito) - BigDecimal.valueOf(saldos.saldoAtualCredito)) != vlrSaldoAtual){
          def arrayValidation = ArrayCC
          arrayValidation << [
            lote                   : key.lote,
            descricaoContaCorrente : key.descricao,
            saldoAtualContaCorrente: BigDecimal.valueOf(saldos.saldoAtualDebito) - BigDecimal.valueOf(saldos.saldoAtualCredito),
            diferenca              : BigDecimal.valueOf(newMapPreValidacao[chave].saldoAtual -  BigDecimal.valueOf(saldos.saldoAtualDebito - saldos.saldoAtualCredito))
          ]
          newMapPreValidacao[chave] << [contasCorrentes: arrayValidation]
        }else{
          arrayOk << [lote : key.lote , descricao : key.descricao]
        }
      }
      
      
      for(i = 1; i <= newMapPreValidacao[chave]?.mascaraReduzida?.length() ; i++){
        def key = newMapPreValidacao[chave].mascaraReduzida.take(i)
        if(newMapRelacContaCorrente[key]){
          //   imprimir "${key} --- ${newMapRelacContaCorrente[key]}"
          for(it in newMapRelacContaCorrente[key]){
            if(arrayOk.findAll{ ok -> ok.lote == it.lote && ok.descricao == it.descricao}.size() == 1){ continue ; } // desconsidera os contas correntes ok..
            if(newMapPreValidacao[chave].contasCorrentes.findAll {getCorrente -> getCorrente.lote == it.lote && getCorrente.descricaoContaCorrente == it.descricao}.size() == 0){
              def arrayValidation = newMapPreValidacao[chave].contasCorrentes
              arrayValidation << [
                lote                   : it.lote,
                descricaoContaCorrente : it.descricao,
                saldoAtualContaCorrente: BigDecimal.valueOf(0),
                diferenca              : newMapPreValidacao[chave].saldoAtual
              ]
              newMapPreValidacao[chave] << [contasCorrentes: arrayValidation]
            }
          }
        }else{
          continue;
        }
      }
      // limpa o map caso não exista dif para determinada conta
      if(newMapPreValidacao[chave]?.contasCorrentes?.size() == 0){
        newMapPreValidacao.remove(chave)
      }
    }
  }
  // TODO : Existem lançamentos que não possuem contas correntes, esses caras serão eliminados neste monento
  
  for(map in newMapPreValidacao.findAll {deletar -> deletar.value.contasCorrentes.size() == 0 }){
    //newMapPreValidacao.remove(map.key)
    def chave = [idConta : map.key.idConta]
    masc = newMapPreValidacao[chave].mascaraReduzida
    dadosFonte = Dados.contabilidade.v1.configuracaoContaCorrenteMascarasContas;
    //@CON-59754 -- and configuracao.condicaoScriptId is null -- retirada essa condição do critério da validação conforem solicitado no chamado em questão.
    dadosConfig = dadosFonte.busca(campos: "configuracao(lote,descricao), mascaraReduzida",
                                   criterio: "configuracao.configuracao.id = $param.configuracaoPlanoContasId and configuracao.exercicio.ano = $param.exercicio and configuracao.entidade.id = $param.entidadeId and mascaraReduzida = $masc")
    
    for (dado in dadosConfig) {
      if(vdc_descarte){
        if(vdc_descarte.descarteContaCorrenteVDCG4()){
          if(dado.configuracao.lote in vdc_descarte.descarteContaCorrenteVDCG4.keySet()){
            if(dado.configuracao.descricao in vdc_descarte.descarteContaCorrenteVDCG4[dado.configuracao.lote]){
              continue
            }
          }
          // valida conta conta corrente
          isDescarteByContaCorrente = vdc_descarte.descarteContaCorrenteVDCG4([mascara: dado.mascaraReduzida, lote: dado.configuracao.lote, descricao: dado.configuracao.descricao])
          if(isDescarteByContaCorrente){ 
            continue 
          }
        }
      }
      
      def arraySemCC = newMapPreValidacao[chave].contasCorrentes
      arraySemCC << [
        lote                   : dado.configuracao.lote,
        descricaoContaCorrente : dado.configuracao.descricao,
        saldoAtualContaCorrente: BigDecimal.valueOf(0),
        diferenca              : newMapPreValidacao[chave].saldoAtual
      ]
      newMapPreValidacao[chave] << [contasCorrentes: arraySemCC]
    }
  }
  
  /*CAUSA ORIGEM*/
  def newMapMovtoContaCorrenteConta = [:]
  def problemAccount = newMapPreValidacao.keySet()
  problemAccount = problemAccount['idConta'].unique()
  param.remove('dataInicial')
  param.remove('dataFinal')
  def chaveOrigem = []
  mesFinal = params.dataFinal.substring(5,7).toInteger();
  
  causaOrigemSemRalacContaCorrente.each{ el ->
    array = []
    for(mes in 1..mesFinal){
      dtInicial = "$params.exercicio-${String.format("%02d",mes)}-01" // String.format("%02d",mes)
      if(mes == mesFinal){
        dtFinal = "$params.dataFinal"
      }else{
        dtFinal = ultimoDiaMes(mes,params.exercicio).formatar('yyyy-MM-dd')
      }
      // imprimir "RGCC : $params"
      def criterioData = "data >= $dtInicial and data <= $dtFinal"
      def filterRGCC = "conta.id = ${el.key} and ".concat(el.value.contasCorrentes.size() == 1 ? "${el.value.contasCorrentes.collect{ "(lote = '${it.lote}' and descricaoContaCorrente = '${it.descricao}')"}.join(' or ')}"  : "(${el.value.contasCorrentes.collect{ "(lote = '${it.lote}' and descricaoContaCorrente = '${it.descricao}')"}.join(' or ')})")
      filterRGCC += " and $criterioData"
      // imprimir filterRGCC
      fonteContaCorrenteRegistroContabil = Dados.contabilidade.v1.contaCorrenteRegistroContabil.busca(
        criterio: filterRGCC,
        campos: "id, documento(tipo,documentoEscrituracaoId) , conta(mascara, id, descricao), exercicio(ano), identificacao, tipo, data, valor, descricao, lote, componentes(posicao, propriedade, valor), historico",
        parametros : param)
      for(regCont in fonteContaCorrenteRegistroContabil){
        chaveOrigem = [idConta : regCont.conta.id, lote : regCont.lote, descricao : regCont.descricao]
        // verifica se temos que validar esse registro, ou ele não é um problema, utiliza a função getValidationCausaOrigem
        if (newMapCausaOrigem[chaveOrigem]) {
          array = newMapCausaOrigem[chaveOrigem].causaOrigem
          array << [
            dataLançamento : regCont.data,
            lote : regCont.lote ,
            descricao : regCont.descricao ,
            tipoDocumento : getTipoDocumento(regCont.documento.tipo),
            tipoLancamento : regCont.tipo ,
            idDocumentoEscrituracao: regCont.documento.documentoEscrituracaoId,
            valorLancamento: (regCont.tipo == "D" ? BigDecimal.valueOf(regCont.valor) : (BigDecimal.valueOf(regCont.valor)*-1)),
            tipoLancamentoContaCorrente : regCont.tipo,
            valorContaCorrente   : (regCont.tipo == "D" ? BigDecimal.valueOf(regCont.valor) : (BigDecimal.valueOf(regCont.valor)*-1)),
            historico : regCont.historico
          ]
          newMapCausaOrigem[chaveOrigem] << [causaOrigem: array]
        } else {
          array << [
            dataLançamento : regCont.data,
            lote : regCont.lote ,
            descricao : regCont.descricao ,
            tipoDocumento : getTipoDocumento(regCont.documento.tipo),
            tipoLancamento : regCont.tipo ,
            idDocumentoEscrituracao: regCont.documento.documentoEscrituracaoId,
            valorLancamento: (regCont.tipo == "D" ? BigDecimal.valueOf(regCont.valor) : (BigDecimal.valueOf(regCont.valor)*-1)),
            tipoLancamentoContaCorrente : regCont.tipo,
            valorContaCorrente   : (regCont.tipo == "D" ? BigDecimal.valueOf(regCont.valor) : (BigDecimal.valueOf(regCont.valor)*-1)),
            historico : regCont.historico
          ]
          newMapCausaOrigem[chaveOrigem] = [causaOrigem: array]
        }
      }
    }
    chave = [idConta : el.key]
    array.collect{[lote : it.lote , descricao : it.descricao]}.groupBy().each{
      //   imprimir "array groupBy : $it.key"
      if(newMapPreValidacao[chave]){
        def arraySemVinculo = newMapPreValidacao[chave].contasCorrentes
        arraySemVinculo << [
          lote                   : it.key.lote,
          descricaoContaCorrente : it.key.descricao,
          saldoAtualContaCorrente: BigDecimal.valueOf(0),
          diferenca              : BigDecimal.valueOf(0),
          obrigatorio            : true
          
        ]
        newMapPreValidacao[chave] << [contasCorrentes: arraySemVinculo]
      }else{
        imprimir "[ERRO] - Problema na hora de inserir a causa origem."
      }
      
      it.value.each{ element -> 
        def upKey = [idConta : el.key , lote : element.lote, descricao : element.descricao]
        vlDebito = element.tipoLancamentoContaCorrente ==  "D" ? element.valorContaCorrente.abs() : 0.00
        vlCredito = element.tipoLancamentoContaCorrente ==  "C" ? element.valorContaCorrente.abs() : 0.00
        
        if(newMapMovtoContaCorrenteConta[upKey]){
          newMapMovtoContaCorrenteConta[upKey].put('debito'  , (newMapMovtoContaCorrenteConta[upKey].debito  + vlDebito))
          newMapMovtoContaCorrenteConta[upKey].put('credito' , (newMapMovtoContaCorrenteConta[upKey].credito + vlCredito))
        }else{
          newMapMovtoContaCorrenteConta[upKey] = [ 
            'debito'  : vlDebito,
            'credito' : vlCredito
          ]
        }
      }
      
    }
  }
  
  for(mes in 1..mesFinal){
    // if(1 != 1){
    
    dtInicial = "$params.exercicio-${String.format("%02d",mes)}-01" // String.format("%02d",mes)
    
    if(mes == mesFinal){
      dtFinal = "$params.dataFinal"
    }else{
      dtFinal = ultimoDiaMes(mes,params.exercicio).formatar('yyyy-MM-dd')
    }
    
    def criterioData = "data >= $dtInicial and data <= $dtFinal"
    
    // alimenta o map de causa origem com os ids de contas
    for(account in problemAccount.collate(100)){ // paginando os ids das contas para não dar problema nas requisições
      def contas = account.join(',')
      def camposRegistro = "documento(id, tipo, documentoEscrituracaoId), conta.id, contasCorrentes(lote, descricao, tipo, valor), valor, data, tipo, historico"
      def fonteRegistro = Dados.contabilidade.v1.registroContabil
      
      criterioAux = " and conta.id in ($contas)"
      
      def criterioRegistro = criterioData + criterioAux
      
      fonteRegistro = fonteRegistro.busca(campos : camposRegistro , criterio : criterioRegistro , parametros: param)
      
      for (regCont in fonteRegistro){
        // acha os saldos dos contas correntes.
        def newMapRegistroContaCorrente = getSaldoContaCorrenteLancamento([contasCorrentes : regCont.contasCorrentes])
        def array = []
        chave = [idConta: regCont.conta.id]
        // verifica os contas correntes com problema para aquela conta..
        for (itCorrente in newMapPreValidacao[chave].contasCorrentes){
          def upKey = [idConta : regCont.conta.id , lote : itCorrente.lote, descricao : itCorrente.descricaoContaCorrente]
          if(newMapRegistroContaCorrente[chaveCorrente = [lote : itCorrente.lote , descricao : itCorrente.descricaoContaCorrente]]){
            vlDebito = (newMapRegistroContaCorrente[chaveCorrente = [lote : itCorrente.lote , descricao : itCorrente.descricaoContaCorrente]].tipoLancamentoContaCorrente == "D" ? BigDecimal.valueOf(newMapRegistroContaCorrente[chaveCorrente = [lote : itCorrente.lote , descricao : itCorrente.descricaoContaCorrente]].saldoContaCorrente) : 0.00)
            vlCredito = (newMapRegistroContaCorrente[chaveCorrente = [lote : itCorrente.lote , descricao : itCorrente.descricaoContaCorrente]].tipoLancamentoContaCorrente == "C" ? BigDecimal.valueOf(newMapRegistroContaCorrente[chaveCorrente = [lote : itCorrente.lote , descricao : itCorrente.descricaoContaCorrente]].saldoContaCorrente) : 0.00)
          }else{
            vlDebito = 0.00
            vlCredito = 0.00
          }
          if(newMapMovtoContaCorrenteConta[upKey]){
            newMapMovtoContaCorrenteConta[upKey].put('debito'  , (newMapMovtoContaCorrenteConta[upKey].debito  + vlDebito))
            newMapMovtoContaCorrenteConta[upKey].put('credito' , (newMapMovtoContaCorrenteConta[upKey].credito + vlCredito))
          }else{
            newMapMovtoContaCorrenteConta[upKey] = [ 
              'debito'  : vlDebito,
              'credito' : vlCredito
            ]
          }
          array = []
          // verifica se o conta corrente existe dentro do lançamento em questão..
          if (regCont.contasCorrentes.findAll { erro -> erro.lote == itCorrente.lote && erro.descricao == itCorrente.descricaoContaCorrente }.size() > 0) { // depois de verificar temos se o total de contas correntes é o mesmo que o valor do lançamento
            chaveOrigem = [idConta : regCont.conta.id, lote : itCorrente.lote, descricao : itCorrente.descricaoContaCorrente]
            // verifica se temos que validar esse registro, ou ele não é um problema, utiliza a função getValidationCausaOrigem
            if(getValidationCausaOrigem([dadosContaCorrente : newMapRegistroContaCorrente[chaveCorrente = [lote : itCorrente.lote , descricao : itCorrente.descricaoContaCorrente]] , dadosLancamento : regCont])) {
              if (newMapCausaOrigem[chaveOrigem]) {
                array = newMapCausaOrigem[chaveOrigem].causaOrigem
                array << [
                  dataLançamento : regCont.data,
                  lote : itCorrente.lote ,
                  descricao : itCorrente.descricaoContaCorrente ,
                  tipoDocumento : getTipoDocumento(regCont.documento.tipo),
                  tipoLancamento : regCont.tipo ,
                  idDocumentoEscrituracao: regCont.documento.documentoEscrituracaoId,
                  valorLancamento: (regCont.tipo == "D" ? BigDecimal.valueOf(regCont.valor) : (BigDecimal.valueOf(regCont.valor)*-1)),
                  tipoLancamentoContaCorrente :  newMapRegistroContaCorrente[chaveCorrente = [lote : itCorrente.lote , descricao : itCorrente.descricaoContaCorrente]].tipoLancamentoContaCorrente,
                  valorContaCorrente   : ((newMapRegistroContaCorrente[chaveCorrente = [lote : itCorrente.lote , descricao : itCorrente.descricaoContaCorrente]].tipoLancamentoContaCorrente == "D") ? BigDecimal.valueOf(newMapRegistroContaCorrente[chaveCorrente = [lote : itCorrente.lote , descricao : itCorrente.descricaoContaCorrente]].saldoContaCorrente) : (BigDecimal.valueOf(newMapRegistroContaCorrente[chaveCorrente = [lote : itCorrente.lote , descricao : itCorrente.descricaoContaCorrente]].saldoContaCorrente) *-1)),
                  historico : regCont.historico
                ]
                newMapCausaOrigem[chaveOrigem] << [causaOrigem: array]
              } else {
                array << [
                  dataLançamento : regCont.data,
                  lote : itCorrente.lote ,
                  descricao : itCorrente.descricaoContaCorrente ,
                  tipoDocumento : getTipoDocumento(regCont.documento.tipo),
                  tipoLancamento : regCont.tipo ,
                  idDocumentoEscrituracao: regCont.documento.documentoEscrituracaoId,
                  valorLancamento: (regCont.tipo == "D" ? BigDecimal.valueOf(regCont.valor) : (BigDecimal.valueOf(regCont.valor)*-1)),
                  tipoLancamentoContaCorrente :  newMapRegistroContaCorrente[chaveCorrente = [lote : itCorrente.lote , descricao : itCorrente.descricaoContaCorrente]].tipoLancamentoContaCorrente,
                  valorContaCorrente   : ((newMapRegistroContaCorrente[chaveCorrente = [lote : itCorrente.lote , descricao : itCorrente.descricaoContaCorrente]].tipoLancamentoContaCorrente == "D") ? BigDecimal.valueOf(newMapRegistroContaCorrente[chaveCorrente = [lote : itCorrente.lote , descricao : itCorrente.descricaoContaCorrente]].saldoContaCorrente) : (BigDecimal.valueOf(newMapRegistroContaCorrente[chaveCorrente = [lote : itCorrente.lote , descricao : itCorrente.descricaoContaCorrente]].saldoContaCorrente) *-1)),
                  historico : regCont.historico
                ]
                newMapCausaOrigem[chaveOrigem] = [causaOrigem: array]
                
              }
            }else{
              continue; // caso o valor seja igual continua para o próximo conta corrente do lancamento em questão
            }
          } else {// caso não existe esse item já deve ir para a validação
            chaveOrigem = [idConta : regCont.conta.id, lote : itCorrente.lote, descricao : itCorrente.descricaoContaCorrente]
            if(newMapCausaOrigem[chaveOrigem]){
              array = newMapCausaOrigem[chaveOrigem].causaOrigem
              array << [
                dataLançamento : regCont.data,
                lote : itCorrente.lote ,
                descricao : itCorrente.descricaoContaCorrente ,
                tipoDocumento : getTipoDocumento(regCont.documento.tipo),
                tipoLancamento : regCont.tipo ,
                idDocumentoEscrituracao: regCont.documento.documentoEscrituracaoId,
                valorLancamento: (regCont.tipo == "D" ? BigDecimal.valueOf(regCont.valor) : (BigDecimal.valueOf(regCont.valor)*-1)),
                tipoLancamentoContaCorrente :  "",
                valorContaCorrente   : 0.00,
                historico : regCont.historico
              ]
              newMapCausaOrigem[chaveOrigem] << [ causaOrigem : array]
            } else {
              array << [
                dataLançamento : regCont.data,
                lote : itCorrente.lote ,
                descricao : itCorrente.descricaoContaCorrente ,
                tipoDocumento : getTipoDocumento(regCont.documento.tipo),
                tipoLancamento : regCont.tipo ,
                idDocumentoEscrituracao: regCont.documento.documentoEscrituracaoId,
                valorLancamento: (regCont.tipo == "D" ? BigDecimal.valueOf(regCont.valor) : (BigDecimal.valueOf(regCont.valor)*-1)),
                tipoLancamentoContaCorrente : "",
                valorContaCorrente   : 0.00,
                historico : regCont.historico
              ]
              newMapCausaOrigem[chaveOrigem] = [ causaOrigem : array ]
            }
          }
        }
      }
    }
  }
  
  def documentos = []
  
  newMapCausaOrigem.values().causaOrigem.idDocumentoEscrituracao.each { 
    it.each { documentos << it }
  }
  
  criterios.paginarIn("documento.documentoEscrituracaoId", documentos, "in", 0, "esquerda", 300, 300).each {
    newMapDocumentosEscriturados << buscaDocumentosEscriturados(it.filtro)
  }
  //@CON-59754 -- fazendo uma lista de inconsistencias na banda RESULTADO DA VALIDAÇÃO
  def validacao = "Foram encontradas diferenças entre os saldos de contas correntes e saldos de contas contábeis para as contas abaixo citadas:[G4]"
  // newMapPreValidacao.findAll{it.key.idConta.toString() in ["9190719","9190742"]}.each{ k, v ->
  newMapPreValidacao.each{ k, v ->
    
    v.contasCorrentes.sort{ it.toString() }
    
    for(ii=0;ii<=v.contasCorrentes.size()-1;ii++){
      chave = [idConta: k.idConta, lote: v.contasCorrentes[ii].lote, descricao: v.contasCorrentes[ii].descricaoContaCorrente]
      if (!newMapCausaOrigem[chave]) {
        continue
      }
      vlConta = v.conta.replaceAll(/\./,'')
      if(vdc_descarte){ 
        def isValidCC = false
        if(v.contasCorrentes[ii].lote in vdc_descarte.descarteContaCorrenteMascaraContaVDCG4.keySet()){
          for(get in vdc_descarte.descarteContaCorrenteMascaraContaVDCG4[v.contasCorrentes[ii].lote]){
            if(vlConta.take(get.key) in get.value){
              isValidCC = true;
              break;
            }
          }
        }
        if(isValidCC){ continue }
        isDescarteByContaCorrente = vdc_descarte.descarteContaCorrenteVDCG4([mascara: vlConta, lote: v.contasCorrentes[ii].lote, descricao: v.contasCorrentes[ii].descricaoContaCorrente])
        if(isDescarteByContaCorrente){ continue }
      }
      
      if(v.contasCorrentes[ii]?.obrigatorio?:false){
        if(mContaCorrenteDescarte.get(chave.descricao) && mContaCorrenteDescarte.get(chave.descricao).contains(vlConta)){
          continue
        }
        // imprimir "1. before cc (v1): ${newMapPreValidacao[k]}"
        // vlSaldoCC = newMapMovtoContaCorrenteConta[chave].debito - newMapMovtoContaCorrenteConta[chave].credito
        // vlSaldoCC = 0.00
        vlSaldoCC = v.saldoAtual
        vlDifCC = v.saldoAtual - 0.00 
        newMapPreValidacao[k].contasCorrentes[ii].put('saldoAtualContaCorrente',vlSaldoCC)
        newMapPreValidacao[k].contasCorrentes[ii].put('diferenca', vlDifCC)
        validacao += "${vlConta}|" // conta
        validacao += "${chave.descricao}(${chave.lote})|" // conta corrente
        validacao += "${numeros.formata(BigDecimal.valueOf(0.00))}|" // saldo conta
        validacao += "${numeros.formata(BigDecimal.valueOf(vlSaldoCC))}|" // saldo conta corrente
        validacao += "${numeros.formata(BigDecimal.valueOf(vlDifCC))}[G4]" // valor da diferença e quebra de linha
        // imprimir "1. before cc (v2): ${newMapPreValidacao[k]}"
      }else{
        // imprimir "2. before cc : ${JSON.escrever(v.contasCorrentes[ii])} | ${newMapMovtoContaCorrenteConta[chave].debito} - ${newMapMovtoContaCorrenteConta[chave].credito}"
        if(mContaCorrenteDescarte.get(chave.descricao) && mContaCorrenteDescarte.get(chave.descricao).contains(vlConta)){
          continue
        }
        vlSaldoCC = newMapMovtoContaCorrenteConta[chave].debito - newMapMovtoContaCorrenteConta[chave].credito
        vlDifCC = v.saldoAtual - vlSaldoCC 
        if(vlDifCC == 0.00){ continue }
        for (origem in newMapCausaOrigem[chave].causaOrigem){
          inconsistencias << [descricao: origem.tipoDocumento,
                              valor: origem.dataLançamento.formatar("dd/MM/yyyy"),
                              detalhes: ["Conta": "$v.conta - $v.descricao",
                                         "Conta corrente": "$origem.descricao ($origem.lote)",
                                         "Valor do documento": numeros.formata(newMapDocumentosEscriturados[origem.idDocumentoEscrituracao]?:0),
                                         "Saldo conta contábil": numeros.formata(origem.valorLancamento),
                                         "Saldo conta corrente": numeros.formata(origem.valorContaCorrente),
                                         "Diferença": numeros.formata(origem.valorLancamento - origem.valorContaCorrente),
                                         "Histórico": origem.historico]]
        }
        newMapPreValidacao[k].contasCorrentes[ii].put('saldoAtualContaCorrente',vlSaldoCC)
        newMapPreValidacao[k].contasCorrentes[ii].put('diferenca', vlDifCC)
        validacao += "${vlConta}|" // conta
        validacao += "${chave.descricao}(${chave.lote})|" // conta corrente
        validacao += "${numeros.formata(BigDecimal.valueOf(v.saldoAtual))}|" // saldo conta
        validacao += "${numeros.formata(BigDecimal.valueOf(vlSaldoCC))}|" // saldo conta corrente
        validacao += "${numeros.formata(BigDecimal.valueOf(vlDifCC))}[G4]" // valor da diferença e quebra de linha
      }
    }
  }
  
  imprimir "validacao: " + validacao.replaceAll(/\[G4\]/,'\n')
  
  script.anexar([titulo: "Saldos de contas correntes x saldos de contas contábeis",
                 validacao: validacao,
                 nomeCampoDescricao: "Documento",
                 nomeCampoValor: "Data",
                 inconsistencias: inconsistencias.collate(1000)[0]])
  
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}
