try{

  fonteDados = importar "vdc.fonte.dados"
  script = importar "vdc.script"
  numeros = importar "vdc.numeros"
  criterios = importar "vdc.criterios"
  
  def params = script.resolver(parametros)
  
  def inconsistencias = []

  def getObservacao = { masc ->
    observacao = "";
    switch(masc){
      case { it -> it.expressao(~/^23.*/).encontrouPadrao() }: observacao = "Os 'Superávits/déficits do exercício' (237xx01) são transitórios. Seus saldos são apurados ao final do exercício e devem ser remanejados no início do exercício seguinte para 'Superávits/déficits de exercícios anteriores' (237xx02)"; break;
      case { it -> it.expressao(~/^[56]317.*/).encontrouPadrao() }: observacao = "Os 'RP não processados - inscrição no exercício' (5317 e 6317) são transitórios. Seus saldos são apurados ao final do exercício e remanejados no início do exercício seguinte para 'RP não processados - inscritos/a liquidar/em liquidação' (5311 e 6311/6312)"; break;
      case { it -> it.expressao(~/^[56]327.*/).encontrouPadrao() }: observacao = "Os 'RP processados - inscrição no exercício' (5327 e 6327) são transitórios. Seus saldos são apurados ao final do exercício e remanejados no início do exercício seguinte para 'RP processados - inscritos/a pagar' (5321 e 6321)"; break;
    }
    return observacao;
  }

  def valida = { 
    def adicionaInconsistencia = { registro, tipo, observacao ->
      inconsistencias << [descricao: "$registro.conta.mascara - $registro.conta.descricao", 
                          valor: numeros.formata(registro.saldoAtual.abs()), 
                          detalhes: ["D/C": "$tipo",
                                     "Observação": "$observacao"]]
    }

    def buscaBalancete = { filtro ->
      return fonteDados.balanceteDinamico().busca(criterio: filtro,
                                                  campos: "conta(mascara, descricao, tipo), saldoAtual, contasSuperiores(mascara, descricao, tipo)",
                                                  ordenacao: "conta.mascara, conta.descricao",
                                                  parametros: fonteDados.pathParamsBalanceteDinamico_GET(params))    
    }
    
    def filtro = "conta.tipo != 'S' and identificacao.tipo != 'E'" //and conta.descricao not like '(-)*' and conta.descricao not like '(R)*'
    .concat(" and ${criterios.orLike('conta.mascara', ['5317*','5327*','2371101*','2371201*','2371301*','2371401*','2371501*','2372101*','2372201*','2372301*','2372401*','2372501*','6317*','6327*'])}")
    
    def balancete = buscaBalancete(filtro);
    
    for (registro in balancete) {  
      
      def observacao = getObservacao(registro.conta.mascara);

      tipo = "";
      if(registro.conta.mascara in ['5']) {
        tipo = registro.saldoAtual < 0 ? 'C' : 'D';
      }else{
        tipo = registro.saldoAtual > 0 ? 'D' : 'C';
      }
      
      if (registro.saldoAtual != 0) {
        adicionaInconsistencia(registro, tipo, observacao);
      }

    }
  }
  
  valida();
  
  script.anexar([titulo: "Saldos indevidos em contas contábeis",
                 validacao: "Foram encontrados saldos indevidos (diferentes de zero) em contas contábeis na presente data da validação.",
                 correcao: "Zerar os saldos das citadas contas contábeis remanejando-os para as contas contábeis corretas.",
                 nomeCampoDescricao: "Conta",
                 nomeCampoValor: "Saldo",
                 inconsistencias: inconsistencias]);

}catch(msgError){

  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");

}
