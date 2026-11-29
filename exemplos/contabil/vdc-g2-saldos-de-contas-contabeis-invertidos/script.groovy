try{
  fonteDados = importar "vdc.fonte.dados"
  script = importar "vdc.script"
  numeros = importar "vdc.numeros"
  criterios = importar "vdc.criterios"
  
  def params = script.resolver(parametros)
  
  def inconsistencias = []
  
  def valida = { 
    def adicionaInconsistencia = { registro, tipo ->
      inconsistencias << [descricao: "$registro.conta.mascara - $registro.conta.descricao", 
                          valor: numeros.formata(registro.saldoAtual.abs()), 
                          detalhes: "D/C: $tipo"]
    }
    
    def buscaBalancete = { filtro ->
      return fonteDados.balanceteDinamico().busca(criterio: filtro,
                                                  campos: "conta(mascara, descricao, tipo), saldoAtual,contasSuperiores(mascara, descricao, tipo)",
                                                  ordenacao: "conta.mascara, conta.descricao",
                                                  parametros: fonteDados.pathParamsBalanceteDinamico_GET(params))    
    }
    
    def filtro = "conta.tipo != 'S' and identificacao.tipo != 'E' and conta.descricao not like '(-)*' and conta.descricao not like '(R)*'"
    .concat(" and ((${criterios.orLike('conta.mascara', ['1*','3*', '5*', '7*'])} and ${criterios.andNotLike('conta.mascara', ['5221399*','52219*'])})")
    .concat(" or (${criterios.orLike('conta.mascara', ['2*','4*', '6*', '8*'])} and ${criterios.andNotLike('conta.mascara', ['237*','234*', '6211*','8211101*'])}))") 
    
    def balancete = buscaBalancete(filtro)
    
    for (registro in balancete) {    
      
      contasSuperiores = registro.contasSuperiores.findAll { it.descricao =~ /^\([-Rr]\).*/ }.collect{ it }
      if(contasSuperiores.size() > 0){continue}
      
      def mascara = registro.conta.mascara.take(1) 
      
      if (mascara in ['1', '3', '5', '7'] && registro.saldoAtual < 0) {
        adicionaInconsistencia(registro, 'C')
      }
      
      if (mascara in ['2', '4', '6', '8'] && registro.saldoAtual > 0) {
        adicionaInconsistencia(registro, 'D')
      }
    }
  }
  
  valida()
  
  script.anexar([titulo: "Saldos de contas contábeis invertidos",
                 validacao: "Foram encontradas contas contábeis com saldos invertidos dentro do período de validação.",
                 nomeCampoDescricao: "Conta",
                 nomeCampoValor: "Saldo",
                 inconsistencias: inconsistencias])
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}
