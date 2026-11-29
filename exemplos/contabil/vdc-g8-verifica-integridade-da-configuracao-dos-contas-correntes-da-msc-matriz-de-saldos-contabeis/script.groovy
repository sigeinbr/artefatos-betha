try{
  
  fonteDados = importar "vdc.fonte.dados"
  script = importar "vdc.script"
  numeros = importar "vdc.numeros"
  criterios = importar "vdc.criterios"
  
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
  
  
  def params = script.resolver(parametros) //*  {exercicio=2022, entidadeId=3189, dataInicial=2022-01-01, dataFinal=2022-01-31, planoContasId=5767}
  def mesFinal = params.dataFinal.substring(5,7).toInteger();
  def CONTAS_PROBLEMAS = []
  def inconsistencias = []
  
  def CONFIGURACAO_CONTA_CORRENTE_SICONFI = [
    Atributos_do_Superavit_Financeiro : "Atributo",
    Financeiro_por_fonte : "Atributo|Fonte/Destinação|CO-Código Exec. Orçamentária",
    Fonte_de_recursos : "Fonte/Destinação|CO-Código Exec. Orçamentária",
    Celula_da_Receita : "Fonte/Destinação|CO-Código Exec. Orçamentária|NR-Natureza de receita",
    Celula_da_Despesa : "Funcional|Fonte/Destinação|CO-Código Exec. Orçamentária|ND-Natureza de despesa",
    Financeiro_por_fonte_mais_divida_consolidada : "Atributo|Dívida Consolidada|Fonte/Destinação",
    Restos_a_Pagar : "Funcional|Fonte/Destinação|CO-Código Exec. Orçamentária|ND-Natureza de despesa|Ano restos"
  ]
  
  
  def CONFIGURACAO_CONTA_CORRENTE_SICONFI_BA = [
    Poder_ou_orgao : "Poder ou Órgão",
    Atributos_do_Superavit_Financeiro : "Poder ou Órgão|Atributo",
    Financeiro_por_fonte : "Poder ou Órgão|Atributo|Fonte/Destinação|CO-Código Exec. Orçamentária",
    Fonte_de_recursos : "Poder ou Órgão|Fonte/Destinação|CO-Código Exec. Orçamentária",
    Celula_da_Receita : "Poder ou Órgão|Fonte/Destinação|CO-Código Exec. Orçamentária|NR-Natureza de receita",
    Celula_da_Despesa : "Poder ou Órgão|Funcional|Fonte/Destinação|CO-Código Exec. Orçamentária|ND-Natureza de despesa",
    Financeiro_por_fonte_mais_divida_consolidada : "Poder ou Órgão|Atributo|Dívida Consolidada|Fonte/Destinação",
    Restos_a_Pagar : "Poder ou Órgão|Funcional|Fonte/Destinação|CO-Código Exec. Orçamentária|ND-Natureza de despesa|Ano restos"
  ]
  
  def UNIDADE_FEDERATIVA = Dados.contabilidade.v1.entidades.busca(criterio: "id = ${contextoExecucao.idEntidade}" ,campos: "uf",primeiro : true)?.uf?:null
  
  buscaChaveamentoSICONFI = { params_func,isFeradal = true -> 
    
    if(isFeradal){
      switch(params_func){
        case "2-Atributos do Superávit Financeiro" : return CONFIGURACAO_CONTA_CORRENTE_SICONFI['Atributos_do_Superavit_Financeiro'] ; break ;
        case "4-Financeiro por fonte" : return CONFIGURACAO_CONTA_CORRENTE_SICONFI['Financeiro_por_fonte'] ; break ;
        case "5-Fonte de recursos" : return CONFIGURACAO_CONTA_CORRENTE_SICONFI['Fonte_de_recursos'] ; break ;
        case "6-Célula da Receita" : return CONFIGURACAO_CONTA_CORRENTE_SICONFI['Celula_da_Receita'] ; break ;
        case "7-Célula da Despesa" : return CONFIGURACAO_CONTA_CORRENTE_SICONFI['Celula_da_Despesa'] ; break ;
        case "8-Financeiro por fonte mais dívida consolidada" : return CONFIGURACAO_CONTA_CORRENTE_SICONFI['Financeiro_por_fonte_mais_divida_consolidada'] ; break ;
        case "9-Restos a Pagar" : return CONFIGURACAO_CONTA_CORRENTE_SICONFI['Restos_a_Pagar'] ; break ; 
      }
    }else{
      switch(params_func){
        case { it in ["1-Poder ou órgão","1-Poder ou Órgão"] }: return CONFIGURACAO_CONTA_CORRENTE_SICONFI_BA['Poder_ou_orgao']; break;
        case "2-Atributos do Superávit Financeiro" : return CONFIGURACAO_CONTA_CORRENTE_SICONFI_BA['Atributos_do_Superavit_Financeiro'] ; break ;
        case "4-Financeiro por fonte" : return CONFIGURACAO_CONTA_CORRENTE_SICONFI_BA['Financeiro_por_fonte'] ; break ;
        case "5-Fonte de recursos" : return CONFIGURACAO_CONTA_CORRENTE_SICONFI_BA['Fonte_de_recursos'] ; break ;
        case "6-Célula da Receita" : return CONFIGURACAO_CONTA_CORRENTE_SICONFI_BA['Celula_da_Receita'] ; break ;
        case "7-Célula da Despesa" : return CONFIGURACAO_CONTA_CORRENTE_SICONFI_BA['Celula_da_Despesa'] ; break ;
        case "8-Financeiro por fonte mais dívida consolidada" : return CONFIGURACAO_CONTA_CORRENTE_SICONFI_BA['Financeiro_por_fonte_mais_divida_consolidada'] ; break ;
        case "9-Restos a Pagar" : return CONFIGURACAO_CONTA_CORRENTE_SICONFI_BA['Restos_a_Pagar'] ; break ;
      }
    }
  }
  
  def chaveamentoContaCorrente = { params_func ->
    CONTEUDOS = []
    for(it in params_func){
      if(params.exercicio >= 2025){
        CONTEUDO_VALIDACAO_CONTA_CORRENTE = buscaChaveamentoSICONFI(it.descricao,((UNIDADE_FEDERATIVA in ["BA","AL","RJ","SC"]) ? false : true))
      }else{
        CONTEUDO_VALIDACAO_CONTA_CORRENTE = buscaChaveamentoSICONFI(it.descricao,((UNIDADE_FEDERATIVA in ["BA","AL","RJ"]) ? false : true))  
      }
      if(it.chaveContaCorrente != CONTEUDO_VALIDACAO_CONTA_CORRENTE){
        CONTEUDOS.add(chaveContaCorrente : it.chaveContaCorrente , chaveValidacao : CONTEUDO_VALIDACAO_CONTA_CORRENTE)
      }
    }
    return CONTEUDOS
  }
  
  def params_balancete  = [
    "exercicio": params.exercicio,
    "entidadeId": params.entidadeId,
    "configuracaoPlanoContasId": params.planoContasId ,
    "dataInicial": params.dataInicial,
    "dataFinal": params.dataFinal
  ]
  
  def fonte = Dados.contabilidade.v1.balanceteDinamicoContaCorrente.busca(
    campos: "contasCorrentes(contaCorrente(componentes(posicao, propriedade, valor), lote, descricao)), conta(mascara, mascaraFormatada, id)",
    criterio : "lote = 'SICONFI'", 
    parametros : params_balancete
  )
  
  for(it in fonte){
    def combinacoesContaCorrentes = it.contasCorrentes.groupBy{[
      "lote" : it.contaCorrente.lote,
      "descricao" : it.contaCorrente.descricao,
      "chaveContaCorrente" : it.contaCorrente.componentes.sort{it.posicao}.propriedade.join('|')
    ]}.keySet()  
    RESULTADO_ERROS = chaveamentoContaCorrente(combinacoesContaCorrentes)
    if(RESULTADO_ERROS.size() > 0){
      CONTAS_PROBLEMAS.add(it.conta.id)
    }else{ continue; }
  }
  
  def params_registro = [
    "configuracaoPlanoContasId": params.planoContasId ,
    "entidadeId": params.entidadeId,
    "exercicio": params.exercicio
  ]
  
  mesFinal = params.dataFinal.substring(5,7).toInteger();
  
  for(mes in 1..mesFinal){
    dtInicial = "$params.exercicio-${String.format("%02d",mes)}-01" // String.format("%02d",mes)
    if(mes == mesFinal){
      dtFinal = "$params.dataFinal"
    }else{
      dtFinal = ultimoDiaMes(mes,params.exercicio).formatar('yyyy-MM-dd')
    }
    def criterioData = "data >= $dtInicial and data <= $dtFinal"
    
    for(pagina in CONTAS_PROBLEMAS.collate(200)){
      def filter = "contasCorrentes.lote = 'SICONFI' and data >= ${dtInicial} and data <= ${dtFinal} and conta.id in (${pagina.join(',')})"
      def fonteRegistroContabil = Dados.contabilidade.v1.registroContabil.busca(
        criterio: filter,
        campos: "contasCorrentes(componentes(posicao, propriedade, valor), lote, descricao, tipo, valor, chaveContaCorrente), documento(id, tipo, documentoOrigemId, tipoSubdocumento, subdocumentoOrigemId, documentoEscrituracaoId, documentoEscrituracaoNumeroControle, estorno), conta(id, mascara, mascaraFormatada, descricao, tipo), tipo, data, valor, historico, identificacao, id",
        parametros: params_registro
      )
      for(registro in fonteRegistroContabil){
        def combinacoesContaCorrentes = registro.contasCorrentes.findAll{cc -> cc.lote == "SICONFI"}.groupBy{[
          "lote" : it.lote,
          "descricao" : it.descricao,
          "chaveContaCorrente" : it.componentes.sort{it.posicao}.propriedade.join('|')
        ]}.keySet()  
        RESULTADO_ERROS = chaveamentoContaCorrente(combinacoesContaCorrentes)
        if(RESULTADO_ERROS.size()){
          RESULTADO_ERROS = RESULTADO_ERROS.first()
          inconsistencias << [descricao: RESULTADO_ERROS.chaveValidacao,
                              valor: RESULTADO_ERROS.chaveContaCorrente,
                              detalhes: ["Conta": "$registro.conta.mascara - $registro.conta.descricao",
                                         "Tipo do documento" : registro.documento.tipo,
                                         "Data": registro.data.format('dd/MM/yyyy'),
                                         "Valor do documento": numeros.formata(registro.valor),
                                         "Tipo": registro.tipo,
                                         "Histórico": registro.historico]] 
        }else{ continue; }
      }
    }
  }
  
  
  script.anexar([titulo: "Verifica integridade da configuração dos contas correntes da MSC-Matriz de Saldos Contábeis",
                 validacao: "Foram encontrados contas correntes do lote \"SICONFI\" escriturados fora do padrão exigido pela STN-Secretaria do Tesouro Nacional.",
                 correcao : "Reescriture o(s) documento(s) em \"Escriturando > Escriturações de documentos\". Caso a reescrituração não solucione, entre em contato com seu suporte técnico.",
                 nomeCampoDescricao: "Componentes esperados",
                 nomeCampoValor: "Componentes escriturados",
                 inconsistencias: inconsistencias.collate(1000)[0]])
  
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}
