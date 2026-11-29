try{
  fonteDados = importar "vdc.fonte.dados"
  script = importar "vdc.script"
  numeros = importar "vdc.numeros"
  criterios = importar "vdc.criterios"
  
  def params = script.resolver(parametros)
  
  def inconsistencias = [];
  def difComprometido = 0;
  def difDisponivel = 0;
  def saldos = [:];
  def registros = [:];
  saldos['disponivel'] = ['saldoControle': 0,
                          'saldoFinanceiro': 0];
  saldos['comprometido'] = ['saldoControle': 0,
                            'saldoFinanceiro': 0];
  
  def valida = { 
    
    def mapDocumeto = [
      'LANCAMENTO_CONTABIL': 'Lançamento Contábil',
      'ESTORNO_LANCAMENTO_CONTABIL' : 'Estorno do Lançamento Contábil',
      'LANCAMENTO_ABERTURA' : 'Lançamento de Abertura',
      'LANCAMENTO_ENCERRAMENTO' : 'Lançamento de Encerramento',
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
      "AJUSTE_RECURSO": 'Ajuste de Recurso',
      "COMPLEMENTO_EMPENHO": 'Complemento de Empenho'
    ]
    def getTipoDocumento = { param ->  
      if (mapDocumeto.containsKey(param)) {
        return mapDocumeto.get(param)
      }else{
        println param
        return 'N/A'
      }
    }
    
    def buscaContaCorrenteRegistroContabil = { filtro ->
      return fonteDados.contaCorrenteRegistroContabil().busca(criterio: filtro,
                                                              campos: "historico, data, documento(id, documentoOrigemId, tipo), lote, componentes(valor, posicao), identificacao, tipo, valor, conta(id, mascara, descricao)",
                                                              parametros: fonteDados.pathParamsContaCorrenteRegistroContabil_GET(params))    
    }
    
    def buscaRegistroContabil = { filtro ->
      return fonteDados.registroContabil().busca(criterio: filtro,
                                                 campos: "historico, data, identificacao, tipo, valor, conta(id, mascara, descricao), evento(descricaoEvento, numeroEvento, aplicabilidade), documento(id, tipo, documentoOrigemId, tipoSubdocumento, subdocumentoOrigemId, documentoEscrituracaoId, documentoEscrituracaoNumeroControle, estorno)",
                                                 parametros: fonteDados.pathParamsRegistroContabil_GET(params))    
    }
    
    def filtro = criterios.between("data",params.dataInicial, params.dataFinal)
    .concat(" and lote = 'PCASP' and componentes.valor = 'F' and componentes.posicao = 1")
    .concat(" and (${criterios.orLike('conta.mascara', ['1*', '2*'])})")
    
    dadosContaCorrenteRegistroContabil = buscaContaCorrenteRegistroContabil(filtro);
    
    for(registro in dadosContaCorrenteRegistroContabil){
      mascara1 = registro.conta.mascara.take(1);
      
      if (mascara1 in ['1']){
        valor = (registro.tipo == 'D' ? registro.valor : -registro.valor);
        saldos['disponivel']['saldoFinanceiro'] += valor;
        
        if(registro.documento && registro.documento.documentoOrigemId && registro.documento.documentoOrigemId != null) {
          chave = ["documento": getTipoDocumento(registro.documento.tipo),
                   "idDoc": (registro.documento.tipo == "SALDO_INICIAL" ? "1" : registro.documento.documentoOrigemId),
                   "data": registro.data,
                   "enquadramento": "Disponível"];
          
          if (registros[chave]) {
            registros[chave].saldoFinanceiro += valor;
            registros[chave].historico = registro.historico;
          } else {
            registros[chave] = [saldoFinanceiro: valor, saldoControle: 0, "historico": registro.historico];
          }
        }
      }
      
      if (mascara1 in ['2']){
        valor = (registro.tipo == 'C' ? registro.valor : -registro.valor);
        saldos['comprometido']['saldoFinanceiro'] += valor;
        
        if(registro.documento && registro.documento.documentoOrigemId && registro.documento.documentoOrigemId != null) {
          chave = ["documento": getTipoDocumento(registro.documento.tipo),
                   "idDoc": (registro.documento.tipo == "SALDO_INICIAL" ? "1" : registro.documento.documentoOrigemId),
                   "data": registro.data,
                   "enquadramento": "Comprometido"
                  ];
          
          if (registros[chave]) {
          	registros[chave].saldoFinanceiro += valor;
            registros[chave].historico = registro.historico;
          } else {
            registros[chave] = [saldoFinanceiro: valor, saldoControle: 0, "historico": registro.historico];
          }
        }
      }
    }
    
    
    filtro = criterios.between("data",params.dataInicial, params.dataFinal)
    .concat(" and (${criterios.orLike('conta.mascara', ['7211*', '82114*', '6311*', '63171*', '6221301*','6221305*', '82112*', '82113*'])})")
    
    dadosRegistroContabil = buscaRegistroContabil(filtro);

    for(registro in dadosRegistroContabil){
      mascara4 = registro.conta.mascara.take(4);
      mascara5 = registro.conta.mascara.take(5);
      mascara7 = registro.conta.mascara.take(7);
      
      if (mascara4 in ['7211'] || mascara5 in ['82114']){
        valor = (registro.tipo == 'D' ? registro.valor : -registro.valor);
        
        saldos['disponivel']['saldoControle'] += valor;
        
        if(registro.documento && registro.documento.documentoOrigemId && registro.documento.documentoOrigemId != null) {
          chave = ["documento": getTipoDocumento(registro.documento.tipo),
                   "idDoc": (registro.documento.tipo == "SALDO_INICIAL" ? "1" : registro.documento.documentoOrigemId),
                   "data": registro.data,
                   "enquadramento": "Disponível"];
          
          if (registros[chave]) {
            registros[chave].saldoControle += valor;
            registros[chave].historico = registro.historico;
          } else {
            registros[chave] = [saldoControle: valor, saldoFinanceiro: 0, "historico": registro.historico];
          }
        }
      }
      
      if (mascara4 in ['6311'] || mascara5 in ['63171'] || mascara7 in ['6221301','6221305']){
        valor = (registro.tipo == 'C' ? registro.valor : -registro.valor);
        
        saldos['comprometido']['saldoFinanceiro'] += valor;
        
        if(registro.documento && registro.documento.documentoOrigemId && registro.documento.documentoOrigemId != null) {
          chave = ["documento": getTipoDocumento(registro.documento.tipo),
                   "idDoc": (registro.documento.tipo == "SALDO_INICIAL" ? "1" : registro.documento.documentoOrigemId),
                   "data": registro.data,
                   "enquadramento": "Comprometido"];
          
          if (registros[chave]) {
            registros[chave].saldoFinanceiro += valor;
            registros[chave].historico = registro.historico;
          } else {
            registros[chave] = [saldoFinanceiro: valor, saldoControle: 0, "historico": registro.historico];
          }
        }
      }
      
      if (mascara5 in ['82112', '82113']){
        valor = (registro.tipo == 'C' ? registro.valor : -registro.valor);
        
        saldos['comprometido']['saldoControle'] += valor;
        
        if(registro.documento && registro.documento.documentoOrigemId && registro.documento.documentoOrigemId != null) {
          chave = ["documento": getTipoDocumento(registro.documento.tipo),
                   "idDoc": (registro.documento.tipo == "SALDO_INICIAL" ? "1" : registro.documento.documentoOrigemId),
                   "data": registro.data,
                   "enquadramento": "Comprometido"];
          
          if (registros[chave]) {
            registros[chave].saldoControle += valor;
            registros[chave].historico = registro.historico;
          } else {
            registros[chave] = [saldoControle: valor, saldoFinanceiro: 0, "historico": registro.historico];
          }
        }
      }
    }
    //* totalizadores dos saldos
    difComprometido = (saldos['comprometido']['saldoFinanceiro'] - saldos['comprometido']['saldoControle']);
    difDisponivel = (saldos['disponivel']['saldoFinanceiro'] - saldos['disponivel']['saldoControle']);
    
    if(difComprometido != 0 || difDisponivel != 0 ){
      def enquadramentos = []
      if(difComprometido != 0){ enquadramentos << "Comprometido" }
      if(difDisponivel != 0){ enquadramentos << "Disponível" }
      for(el in registros.sort{ell -> ell.key.data}){
        def key = el.key;
        def registro = el.value;
        if((registro.saldoFinanceiro-registro.saldoControle) == 0){
          continue;
        }
        if(!enquadramentos.contains(key.enquadramento)){
          continue;
        }
        inconsistencias << [
          descricao: key.data.format('dd/MM/yyyy'),
          valor: key.documento,
          detalhes: ["Id doc.": key.idDoc,
                     "Enquadramento": key.enquadramento,
                     "Saldo Financeiro": numeros.formata(BigDecimal.valueOf(registro.saldoFinanceiro)),
                     "Saldo Controle": numeros.formata(BigDecimal.valueOf(registro.saldoControle)),
                     "Diferença": numeros.formata(BigDecimal.valueOf(registro.saldoFinanceiro-registro.saldoControle)),
                     "Histórico": registro.historico]
        ]
      }
    }
  }
  
  valida();
  
  def validacao = "Encontrado desequilíbrio entre o disponível (1F (-) 7211 e 82114) e/ou comprometido (2F (+) 6311, 63171, 6221301 e 6221305 (-) 82112 e 82113) financeiro vs controle. Veja abaixo: [G25]"
  if(difDisponivel != 0){
    validacao += "Disponível|R\$ ${numeros.formata(BigDecimal.valueOf(saldos['disponivel']['saldoFinanceiro']))}|R\$ ${numeros.formata(BigDecimal.valueOf(saldos['disponivel']['saldoControle']))}|R\$ ${numeros.formata(BigDecimal.valueOf(difDisponivel))}[G25]"
  }
  if(difComprometido != 0){
    validacao += "Comprometido|R\$ ${numeros.formata(BigDecimal.valueOf(saldos['comprometido']['saldoFinanceiro']))}|R\$ ${numeros.formata(BigDecimal.valueOf(saldos['comprometido']['saldoControle']))}|R\$ ${numeros.formata(BigDecimal.valueOf(difComprometido))}[G25]"
  }

  script.anexar([titulo: "Verifica integridade do ativo e passivo financeiro (financeiro vs controle)",
                 validacao: validacao,
                 correcao: "Realizar os lançamentos (correções) contábeis necessários afim de que não haja o desequilíbrio citado.",
                 nomeCampoDescricao: "Data",
                 nomeCampoValor: "Documento",
                 inconsistencias: inconsistencias])
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}

