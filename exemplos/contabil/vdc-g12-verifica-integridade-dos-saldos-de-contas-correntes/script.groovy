try{
  def fonteDados = importar "vdc.fonte.dados"
  def script = importar "vdc.script"
  def numeros = importar "vdc.numeros"
  def criterios = importar "vdc.criterios"
  def dataFinal = parametros.dataFinal.valor.format('dd/MM/yyyy')
  def params = script.resolver(parametros)
  inconsistencias = []
  configContaCorrente = [:]
  //params.put('dataInicial',Datas.data(params.exercicio,1,1).format('yyyy-MM-dd'))
  
  def config = [
    "exercicio": params.exercicio,
    "entidadeId": params.entidadeId,
    "configuracaoPlanoContasId": params.planoContasId,
    "dataInicial": params.dataInicial,
    "dataFinal": params.dataFinal
  ]
  
  configContaCorrenteComponente = {  
    def fonteConfiguracaoContaCorrenteComponentes = Dados.contabilidade.v1.configuracaoContaCorrenteComponentes.busca(
      criterio: "configuracao.exercicio.ano = ${params.exercicio} and configuracao.entidade.id = ${params.entidadeId} and componente.configuracao.id = ${params.planoContasId}",
      campos: "configuracao(lote, descricao), componente(descricao, id), posicao, id, componenteDescricao")
    def newMapConfig = fonteConfiguracaoContaCorrenteComponentes.groupBy([
      {it.configuracao.lote},
      {it.configuracao.descricao}
    ])
    newMapConfig.each{ xx -> xx.value.each{ yy -> newMapConfig[xx.key][yy.key] = yy.value.sort{it.posicao}.collect{ ["posicao" : it.posicao , "descricao" : it.componenteDescricao]}}}
    configContaCorrente = newMapConfig
    return newMapConfig
  }
  
  
  validacaoBalanceteDinamico = {
    fonteContaContabil = Dados.contabilidade.v1.contaContabil;
    filtroContaContabil = "tipo = 'ANALITICO' and configuracao.id = ${params.planoContasId}"
    dadosContaContabil = fonteContaContabil.busca(criterio: filtroContaContabil,campos: "id")
    idsContas = dadosContaContabil*.id;
    
    for(contas in idsContas.unique().collate(100)) {
      def ftBL = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteComSaldo.busca(
        campos: "contasCorrentes(saldoAtual, contaCorrente(lote, descricao, componentes(propriedade))), conta(mascara, descricao)",
        criterio:  "conta.id in (${contas.join(',')})",
        parametros: config)
      for(items in ftBL){
        for(cc in items.contasCorrentes){
          componentesConfig 		= configContaCorrente[cc.contaCorrente.lote][cc.contaCorrente.descricao]?:[]
          componentesEscrituracao   = cc.contaCorrente.componentes
          if(componentesConfig.size() ==  0){
            inconsistencias << [descricao: "${items.conta.mascara} - ${items.conta.descricao}",
                                valor: "${cc.contaCorrente.descricao} (${cc.contaCorrente.lote})",
                                detalhes: ["Saldo" : numeros.formata(BigDecimal.valueOf(cc.saldoAtual.abs())).concat(" ${((cc.saldoAtual > 0) ? "D" : "C")}"),
                                           "Componentes escriturados": componentesEscrituracao.propriedade.join('|'),
                                           "Componentes esperados": ""]] 
          }else{
            def isQuantidade = (componentesConfig.descricao.size() == componentesEscrituracao.propriedade.size())
            def isEqComponentes = (componentesConfig.descricao.minus(componentesEscrituracao.propriedade).size() == 0 && componentesEscrituracao.propriedade.minus(componentesConfig.descricao).size() == 0)
            if(isEqComponentes && isQuantidade){
              for(ii=0;ii<=componentesConfig.size()-1;ii++){
                if(!((componentesConfig[ii]?.descricao?:"") == (componentesEscrituracao[ii]?.propriedade?:""))){
                  inconsistencias << [descricao: "${items.conta.mascara} - ${items.conta.descricao}",
                                      valor: "${cc.contaCorrente.descricao} (${cc.contaCorrente.lote})",
                                      detalhes: ["Saldo" : numeros.formata(BigDecimal.valueOf(cc.saldoAtual.abs())).concat(" ${((cc.saldoAtual > 0) ? "D" : "C")}"),
                                                 "Componentes escriturados": componentesEscrituracao.propriedade.join('|'),
                                                 "Componentes esperados": componentesConfig.descricao.join('|')]] 
                  break;
                }else{
                  continue;
                }
              }
            }else{
              inconsistencias << [descricao: "${items.conta.mascara} - ${items.conta.descricao}",
                                  valor: "${cc.contaCorrente.descricao} (${cc.contaCorrente.lote})",
                                  detalhes: ["Saldo" : numeros.formata(BigDecimal.valueOf(cc.saldoAtual.abs())).concat(" ${((cc.saldoAtual > 0) ? "D" : "C")}"),
                                             "Componentes escriturados": componentesEscrituracao.propriedade.join('|'),
                                             "Componentes esperados   ": componentesConfig.descricao.join('|')]] 
              
            }
          }
          //   break
        }
        // break
      }
    }
    
  }
  
  configContaCorrenteComponente()
  validacaoBalanceteDinamico()
  
  
  script.anexar([titulo: "Verifica integridade dos saldos de contas correntes",
                 validacao: "Foram encontrados na presente data ${dataFinal} saldos em contas correntes cujo composição está fora do padrão definido na configuração do conta corrente (Configurando >> Escrituração >> Contas correntes).",
                 correcao: "Emita o balancete dinâmico para as contas contábeis abaixo destacadas marcando a opção \"Conta corrente\" e analise as escriturações que resultaram no(s) respectivo(s) saldo(s). Torna-se necessário revisar as escriturações ou configurações do conta corrente em questão. Se necessário, entre em contato com seu suporte técnico.",
                 nomeCampoDescricao: "Conta",
                 nomeCampoValor: "Conta Corrente",
                 inconsistencias: inconsistencias.collate(1000)[0]])
  
  
  
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}
