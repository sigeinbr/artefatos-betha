try{
  def layouts = []
  def layout = parametros.layout.selecionado
  if (!layouts.contains(layout.toString())) {
    def configuracao = importar "ctb.efd.reinf.configuracao"
    configuracao.integracao(parametros)
    parametros.integracao.executar(parametros)
  }
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "REINF", isMsgApp: true);
  suspender("${msgError.toString()}");
}