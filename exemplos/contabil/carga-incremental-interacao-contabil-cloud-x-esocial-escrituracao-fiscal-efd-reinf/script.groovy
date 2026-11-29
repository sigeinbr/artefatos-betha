try{
  def layouts = []
  def layout = parametros.layout.selecionado
  def cfgCarga = importar("ctb.efd.reinf.config.emergencial")
  def dtCompetencia = Datas.data(parametros.competencia.valor.year, parametros.competencia.valor.month.value, 1)
  cfgCarga.registros(
    //parametros.competencia.valor,
    dtCompetencia,
    layout,
    parametros
  )  
  def configuracao = importar "ctb.efd.reinf.configuracao"
  configuracao.integracao(parametros)
  if(parametros.dadosEntidadeEFD.dataReferencia > dtCompetencia){
    parametros.put('dadosEntidadeEFD',parametros.dadosEntidadeEFD.dadosEntidadeEFDAlternativa)
  }
  imprimir parametros  
  (dadosEnvioCP, dadosExclusao) = parametros.integracao.executar(parametros)
  imprimir "================================================="
  imprimir "CARGA EMERGENCIAL"
  imprimir "================================================="
  cfgCarga.envio(dadosEnvioCP,dadosExclusao,layout,parametros.dadosEntidadeEFD.chave)
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "REINF", isMsgApp: true);
  suspender("${msgError.toString()}");
}