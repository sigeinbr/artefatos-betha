try{
  
  fonteDados = importar "vdc.fonte.dados"
  script = importar "vdc.script"
  numeros = importar "vdc.numeros"
  criterios = importar "vdc.criterios"
  
  def componenteDescarte = null
  tentar{
    componenteDescarte = importar "vdc.descarte"
  }
  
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
  
  def inconsistencias = []
  
  def valida = { 
    
    mapContas = [:]
    
    fonteBalanceteDinamico = Dados.contabilidade.v1.balanceteDinamico;
    
    dadosBalanceteDinamico = fonteBalanceteDinamico.busca(campos: "contasSuperiores(mascara, descricao, tipo), conta(id, mascara)",
                                                          criterio: "conta.tipo = 'A'",
                                                          parametros:["exercicio":params.exercicio,"entidadeId":params.entidadeId,"configuracaoPlanoContasId":params.planoContasId,"dataInicial":params.dataInicial,"dataFinal":params.dataFinal])
    
    for (itemBalanceteDinamico in dadosBalanceteDinamico) { 
      
      chave = [id: itemBalanceteDinamico.conta.id, mascara: itemBalanceteDinamico.conta.mascara]
      if(!mapContas[chave]){
        mapContas[chave] = itemBalanceteDinamico.contasSuperiores
      }
    }
    
    def contasContabeis = [:]
    
    def buscaRegistroContabil = { filtro ->
      return fonteDados.registroContabil().busca(criterio: filtro,
                                                 campos: "identificacao, tipo, valor, conta(id, mascara, descricao), contasCorrentes(componentes(posicao, valor,propriedade), lote, descricao,tipo, valor)",
                                                 ordenacao: "conta.mascara, conta.descricao, contasCorrentes.lote, contasCorrentes.descricao",
                                                 parametros: fonteDados.pathParamsRegistroContabil_GET(params))    
    }
    
    def computaSaldo = { registro, chave, tipo ->
      contasContabeis[chave]['saldo'] += registro.tipo == tipo ? registro.valor : -registro.valor
    }
    
    mesFinal = params.dataFinal.substring(5,7).toInteger();
    dtFinal = params.dataFinal
    for(mes in 1..mesFinal){
      params['dataInicial'] = Datas.data(params.exercicio,mes,1).format('yyyy-MM-dd')
      if(mes != mesFinal) { 
        params['dataFinal'] = ultimoDiaMes(mes,params.exercicio).format('yyyy-MM-dd')
      }else{
        params['dataFinal'] = dtFinal
      }
      
      def filtro = criterios.between("data",params.dataInicial, params.dataFinal)
      .concat(" and identificacao.tipo != 'E' and conta.descricao not like '(-)*'")                                                                   
      .concat(" and ((${criterios.orLike('conta.mascara', ['1*','3*', '5*', '7*'])} and ${criterios.andNotLike('conta.mascara', ['5221399*','52219*'])})")
      .concat(" or (${criterios.orLike('conta.mascara', ['2*','4*', '6*', '8*'])} and ${criterios.andNotLike('conta.mascara', ['237*','234*', '6211*','82111*'])}))")
      
      def registroContabil = buscaRegistroContabil(filtro)
      
      for (registro in registroContabil) {
        def mascara = registro.conta.mascara.take(1) 
        
        //Remove as contas superiores que começam com '(-)'
        chaveContasSuperiores = [id: registro.conta.id, mascara: registro.conta.mascara]
        if(mapContas[chaveContasSuperiores]){
          contasSuperiores = mapContas[chaveContasSuperiores].findAll { it.descricao =~ /^\(-\).*/ }.collect{ it }
          if(contasSuperiores.size() > 0){
            continue
          }
        }
        
        registro.contasCorrentes.each {
          def chave = [mascaraConta: registro.conta.mascara, 
                       descricaoConta: registro.conta.descricao, 
                       loteContaCorrente: it.lote,
                       descricaoContaCorrente: it.descricao,
                       componentes: it.componentes.sort { a, b -> a.posicao <=> b.posicao }.collect { it.valor }.join("")]
          
          
          if (!contasContabeis[chave]) {
            contasContabeis[chave] = [saldo: 0]
          }
          
          if (!contasContabeis[chave]['objeto']) {
            contasContabeis[chave]['objeto'] = it.componentes.sort { a, b -> a.posicao <=> b.posicao }.collect{ it }
          }
          
          if (mascara in ['1', '3', '5', '7']) {
            if (!contasContabeis[chave]['tipo']) {
              contasContabeis[chave]['tipo'] = 'C'
            }
            //   computaSaldo(registro, chave, 'D')
            computaSaldo([tipo : it.tipo , valor : it.valor ], chave, 'D')
          }
          
          if (mascara in ['2', '4', '6', '8']) {
            if (!contasContabeis[chave]['tipo']) {
              contasContabeis[chave]['tipo'] = 'D'
            }
            //   computaSaldo(registro, chave, 'C')
            computaSaldo([tipo : it.tipo , valor : it.valor ], chave, 'C')
            
          }
        }
      }
    }
    
    if(componenteDescarte){ 
      contasContabeis = componenteDescarte.deleteInMap(contasContabeis)
    }
    
    contasContabeis.findAll { it.value.saldo < 0 }
    .sort {a, b -> a.key.mascaraConta <=> b.key.mascaraConta ?: a.key.lote <=> b.key.lote  ?: a.key.descricaoContaCorrente <=> b.key.descricaoContaCorrente }
    .each { inconsistencias << [descricao: "$it.key.mascaraConta - $it.key.descricaoConta", 
                                valor: numeros.formata(it.value.saldo.abs()), 
                                detalhes: ["D/C": it.value.tipo,
                                           "Lote": it.key.loteContaCorrente, 
                                           "Configuração": it.key.descricaoContaCorrente,
                                           "Conta corrente": it.key.componentes]] }
  }
  
  valida()
  
  for(it in inconsistencias) imprimir it ;
  
  script.anexar([titulo: "Saldos de contas correntes invertidos",
                 validacao: "Foram encontradas contas correntes com saldos invertidos dentro do período de validação.",
                 nomeCampoDescricao: "Conta",
                 nomeCampoValor: "Saldo",
                 inconsistencias: inconsistencias])
  
  
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}