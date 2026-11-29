try{
  def script = importar "vdc.script";
  def params = script.resolver(parametros);
  inconsistencias = [];
  recursos = [:];
  
  def ultimoDiaMes = { mes, ano ->
    mes = mes.toInteger();
    ano = ano.toInteger();
    return ultimoDia = (mes == 12 ? (Datas.data(ano,mes,31)) : (Datas.data(ano,(mes+1),1) - 1.dia))
  }
  
  
  filtroRecurso = "numero like '2%'"
  posicao = "(recursos iniciados em '2' (Recursos de Exercícios Anteriores)) "
  
  uf = Dados.contabilidade.v1.entidades.busca(criterio: "id = ${params.entidadeId}", campos: "uf", primeiro:true).uf
  
  if(uf == 'SP'){
    script.anexar([titulo: "Cadastros de recursos de SF-Superávit Financeiro inconsistentes",
                   validacao: "Foram movimentados recursos de SF-Superávit Financeiro cujo cadastro encontra-se inconsistente. Veja detalhes abaixo.",
                   correcao: "Acesse o cadastro do(s) recurso(s) e realize a(s) regularização(ções) apontada(s).",
                   nomeCampoDescricao: "Recurso principal",
                   nomeCampoValor: "Recurso de SF-Superávit Financeiro",
                   inconsistencias: inconsistencias])
    return
  }else if(uf == 'PR'){
    filtroRecurso = "numero like '__________________2%'"
    posicao = "(recursos com 19º dígito igual a '2' (Recursos de Exercícios Anteriores)) "
  }
  
  def idConfigRec = Dados.contabilidade.v1.parametrosOrcamentarios.busca(criterio: "exercicio.ano = ${params.exercicio}",campos: "configRecurso(id)",primeiro:true)?.configRecurso?.id?:0;
  filtroRecurso += " and configuracao.id = $idConfigRec"
  
  Dados.contabilidade.v1.recursos.busca(
    campos: "recursoSuperavitFinanceiroAutomatico, superavitFinanceiro, descricao, numero, recursoSuperavitFinanceiro(id, descricao, numero)", 
    criterio: filtroRecurso
  ).each{ rec -> recursos[rec.id] = rec;}
  
  for(listRecursos in recursos.collect{it.key}.collate(50)){ 
    mesInicial = Integer.valueOf(params.dataInicial.split("-")[1])
    mesFinal = Integer.valueOf(params.dataFinal.split("-")[1])
    
    for(mesBusca in mesInicial..mesFinal) {
      dataInicial = mesBusca > 9 ? "$params.exercicio-$mesBusca-01" : "$params.exercicio-0$mesBusca-01"
      Dados.contabilidade.v1.movimentacoesRecursos.busca(
        criterio: " data >= $dataInicial and data <= ${ultimoDiaMes(mesBusca, params.exercicio).format('yyyy-MM-dd')} and recurso.id in (${listRecursos.join(',')}) and entidade.id = ${params.entidadeId} and exercicio.ano = ${params.exercicio}",
        campos: "recurso.id"
      ).each{ recurso ->
        rec = recursos[recurso.recurso.id];
        
        if(!rec.superavitFinanceiro){
          inconsistencias << [descricao: "N/A",
                              valor: "${rec.numero} - ${rec.descricao}",
                              detalhes: ["Inconsistência" : "O recurso ${rec.numero} está sem vínculo com seu recurso principal. Acesse o seu recurso principal e informe-o no campo 'Recurso de superávit financeiro'."]
                             ]
        }
        if((rec.recursoSuperavitFinanceiro?.id?:0) != 0){
          inconsistencias << [descricao: "${rec.numero} - ${rec.descricao}",
                              valor: "${rec.recursoSuperavitFinanceiro.numero} - ${rec.recursoSuperavitFinanceiro.descricao}",
                              detalhes: ["Inconsistência" : "O recurso ${rec.numero} não pode ser recurso principal do recurso ${rec.recursoSuperavitFinanceiro.numero}. Ele deve ser de SF-Superávit Financeiro. Acesse-o e revise essa configuração."]
                             ]
        }
      }
    }  
    
  }
  
  script.anexar([titulo: "Cadastros de recursos de SF-Superávit Financeiro inconsistentes",
                 validacao: "Foram movimentados recursos de SF-Superávit Financeiro ${posicao} cujo cadastro encontra-se inconsistente. Veja detalhes abaixo.",
                 correcao: "Acesse o cadastro do(s) recurso(s) e realize a(s) regularização(ções) apontada(s).",
                 nomeCampoDescricao: "Recurso principal",
                 nomeCampoValor: "Recurso de SF-Superávit Financeiro",
                 inconsistencias: inconsistencias.unique().collate(1000)[0]])
  
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}
