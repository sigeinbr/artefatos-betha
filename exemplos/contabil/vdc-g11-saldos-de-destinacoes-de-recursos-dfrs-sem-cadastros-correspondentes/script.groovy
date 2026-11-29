try{
  
  def fonteDados = importar "vdc.fonte.dados"
  def script = importar "vdc.script"
  def numeros = importar "vdc.numeros"
  def criterios = importar "vdc.criterios"
  def params = script.resolver(parametros)
  def inconsistencias = []
  params.put('dataInicial',Datas.data(params.exercicio,1,1).format('yyyy-MM-dd'))
  def utils = importar("utilitarios_contabil_cloud")
  configCloud = utils.configuracoesCloudV2(params.exercicio)
  
  def config = [
    "exercicio": params.exercicio,
    "entidadeId": params.entidadeId,
    "configuracaoPlanoContasId": params.planoContasId,
    "dataInicial": params.dataInicial,
    "dataFinal": params.dataFinal
  ]
  
  def isGerencialRecurso = Dados.contabilidade.v1.configuracaoContaCorrenteComponentes.busca(
    campos: "id, componente(id, descricao), configuracao(id, lote, descricao)",
    criterio : "configuracao.lote in ('Gerencial','SIM-AM')  and configuracao.descricao = 'Destinação de recurso' and configuracao.entidade.id = ${params.entidadeId} and configuracao.exercicio.ano = ${params.exercicio}" ,
    primeiro : true
  )
  
  if(!isGerencialRecurso){
    script.anexar([titulo: "Saldos de destinações de recursos (DFRs) sem cadastros correspondentes",
                   validacao: "Foram encontrados credores com saldos contratuais desequilibrados entre físico (Contratos Cloud) versus contábil (Contábil Cloud: grupo \"8.1.2.3 - Execução de obrigações contratuais\") na presente data da validação ${parametros.dataFinal.valor.formatar('dd/MM/yyyy')}.",
                   nomeCampoDescricao: "Informativo",
                   nomeCampoValor: "Credor",
                   inconsistencias: inconsistencias])
    return
  }
  
  def mapRecursos = [:]
  def fonteRecursos = Dados.contabilidade.v1.recursos.busca(
    criterio: "configuracao.id = ${configCloud.recurso}",
    campos: "id, numero, numeroFormatado, descricao, tipo, nivel"
  )
  for(recurso in fonteRecursos){ 
    if(!mapRecursos[recurso.numero]){
      mapRecursos[recurso.numero] = [
        numero : recurso.numero,
        descricao : recurso.descricao,
        numeroFormatado : recurso.numeroFormatado,
        tipo : recurso.tipo,
        nivel : recurso.nivel
      ]
    }else{ continue ; }
  }
  
  def fonteBalanceteDinamicoContaCorrente = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteComSaldo.busca(
    campos: "totalCredito, saldoAnterior, saldoAtual, totalDebito, contasCorrentes(saldoAnterior, totalDebito, totalCredito, saldoAtual, contaCorrente(lote, descricao, componentes(posicao, propriedade, valor))), conta(mascara, id, mascaraFormatada, mascaraReduzida)",
    criterio: "lote in ('SIM-AM','Gerencial')",
    parametros: config)
  for(items in fonteBalanceteDinamicoContaCorrente) { 
    for(ccor in items.contasCorrentes.findAll{it.contaCorrente.descricao == 'Destinação de recurso' && it.contaCorrente.lote in ['SIM-AM','Gerencial']}){
      def cpnt = ccor.contaCorrente.componentes.find{it.propriedade == 'Núm. recurso'}
      if(cpnt){
        if(!mapRecursos[cpnt.valor]){ 
          inconsistencias << [descricao: items.conta.mascara.toString(),
                              valor: "${ccor.contaCorrente.descricao} (${ccor.contaCorrente.lote})",
                              detalhes: ["Núm. Recurso" : cpnt.valor,
                                         "Saldo": numeros.formata(BigDecimal.valueOf(ccor.saldoAtual))]] 
        }else{
          continue ; 
        }
      }else{
        continue ; 
      }
    }
  }
  
  
  def validacao = "Foram encontrados na presente data da validação ${parametros.dataFinal.valor.format('dd/MM/yyyy')} saldos contábeis em recursos (configuração de conta corrente \"Destinação de recurso\" (lote \"${isGerencialRecurso.configuracao.lote}\"))" 
  validacao    += " não cadastrados (em 'Administrando > Controle > Recursos') no exercício de ${params.exercicio}."
  def correcao = "Emita o balancete dinâmico marcando a opção \"Conta corrente\" = \"Destinação de recurso (${isGerencialRecurso.configuracao.lote})\"" 
  correcao    += " e analise se é necessário o cadastramento do recurso ou o transporte do referido saldo para um recurso (conta corrente) válido."
  correcao    += " Abaixo listamos os saldos encontrados de recursos não cadastrados:"
  
  script.anexar([titulo: "Saldos de destinações de recursos (DFRs) sem cadastros correspondentes",
                 validacao: validacao,
                 correcao: correcao,
                 nomeCampoDescricao: "Conta",
                 nomeCampoValor: "Conta corrente",
                 inconsistencias: inconsistencias])
  
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}
