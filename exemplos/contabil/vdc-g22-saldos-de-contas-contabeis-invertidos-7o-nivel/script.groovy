try{
  fonteDados = importar "vdc.fonte.dados"
  script = importar "vdc.script"
  numeros = importar "vdc.numeros"
  criterios = importar "vdc.criterios"
  
  def params = script.resolver(parametros)
  
  def inconsistencias = []
  def contasValidar = [].toSet()
  def relacionaContaContabilSuperior = [:]
  
  def cfgNivelConta = Dados.contabilidade.v1.nivelConfiguracaoPlanoContas.busca(
    campos: "digitos, descricao, nivel, id",
    criterio: "configuracao.id = ${params.planoContasId}"
  ).collect { [
    "nivel": it.nivel,
    "digitos": it.digitos
  ] }.sort{ it.nivel }
  def TamanhoMascara = cfgNivelConta.digitos.sum()
  def NivelContaAgrupamento = 7
    
  def descarteContasSTN = { masc ->
    if (masc =~ /^22722.*/) {
        return true
    }
    if (masc =~ /^2341[1-5].*/) {
        return true
    }
    if (masc =~ /^2342[1-5].*/) {
        return true
    }
    if (masc =~ /^23711[0-4].*/ ||
        masc =~ /^23712[0-4].*/ ||
        masc =~ /^23713[0-4].*/ ||
        masc =~ /^23714[0-4].*/ ||
        masc =~ /^23715[0-4].*/) {
        return true
    }
    if (masc =~ /^23721[0-6].*/ ||
        masc =~ /^23722[0-6].*/ ||
        masc =~ /^23723[0-6].*/ ||
        masc =~ /^23724[0-6].*/ ||
        masc =~ /^23725[0-6].*/) {
        return true
    }
    if (masc =~ /^5(11|21)2.*/) {
        return true
    }
    if (masc =~ /^5221399.*/) {
        return true
    }
    if (masc =~ /^52219.*/) {
        return true
    }
    if (masc =~ /^621(10|80).*/) {
        return true
    }
    if (masc =~ /^62280.*/) {
        return true
    }
    if (masc =~ /^8211101.*/) {
        return true
    }
    return false
  }


  def valida = { 
    
    mapContas = [:]
    
    def adicionaInconsistencia = { registro, tipo ->
      inconsistencias << [descricao: "$registro.conta.mascara - $registro.conta.descricao", 
                          valor: numeros.formata(registro.saldoAtual.abs()), 
                          detalhes: "D/C: $tipo"]
    }
    
    def buscaBalancete = { filtro ->
      return fonteDados.balanceteDinamico().busca(criterio: filtro,
                                                  campos: "conta(id,mascara, descricao, tipo, nivel), saldoAtual,contasSuperiores(id, mascara, descricao, tipo, nivel)",
                                                  ordenacao: "conta.mascara, conta.descricao",
                                                  parametros: fonteDados.pathParamsBalanceteDinamico_GET(params))    
    }
    
    def validaRegistro = { registro ->       
      ehRedutora = false;
      contasSuperiores = registro.contasSuperiores.findAll { it.descricao =~ /^\([-Rr]\).*/ }.collect{ it }
      if(contasSuperiores.size() > 0 || registro.conta.descricao =~ /^\([-Rr]\).*/){
        ehRedutora = true;
      }
      
      def mascara = registro.conta.mascara.take(1) 
      
      if (mascara in ['1', '3', '5', '7'] && registro.saldoAtual < 0 && !ehRedutora) {
        adicionaInconsistencia(registro, 'C')
      }
      
      if (mascara in ['2', '4', '6', '8'] && registro.saldoAtual > 0 && !ehRedutora) {
        adicionaInconsistencia(registro, 'D')
      }
      
      if (mascara in ['1', '3', '5', '7'] && registro.saldoAtual > 0 && ehRedutora) {
        adicionaInconsistencia(registro, 'D')
      }
      
      if (mascara in ['2', '4', '6', '8'] && registro.saldoAtual < 0 && ehRedutora) {
        adicionaInconsistencia(registro, 'C')
      }
    }
    
    def filtro = "conta.tipo = 'A' and identificacao.tipo != 'E'"
    .concat(" and ((${criterios.orLike('conta.mascara', ['1*','3*', '5*', '7*'])} and ${criterios.andNotLike('conta.mascara', ['5221399*','52219*'])})")
    .concat(" or (${criterios.orLike('conta.mascara', ['2*','4*', '6*', '8*'])} and ${criterios.andNotLike('conta.mascara', ['237*','234*', '6211*','8211101*'])}))") 
    // .concat(" and ((${criterios.orLike('conta.mascara', ['11111190002*'])})")
    def balancete = buscaBalancete(filtro)
    println "Contas balancete antes: ${balancete.collect{it.conta.mascara}.toSet().size()}"
    balancete = balancete.findAll{!descarteContasSTN(it.conta.mascara)} //!@CON-123354 -- retirnado contas descartadas
    println "Contas balancete depois: ${balancete.collect{it.conta.mascara}.toSet().size()}"
    for (registro in balancete) {  
      def mChave = [id: registro.conta.id, mascara: registro.conta.mascara]
      if(!mapContas[mChave]){
        mapContas[mChave] = registro.contasSuperiores
      }
      def contasSuperiores = mapContas[mChave]
        if (registro.conta.nivel > NivelContaAgrupamento) {
          if(contasSuperiores.collect{ el -> el.nivel}.contains(NivelContaAgrupamento) || 
             !(contasSuperiores.collect{ el -> el.nivel}.contains(NivelContaAgrupamento)) && contasSuperiores.collect{ el -> el.nivel}.contains(6)){ //Busca conta superior nivel 6 para casos que não tem nivel 7, incluido devido conta 1138108X
            contasValidar += contasSuperiores.findAll {it.nivel == NivelContaAgrupamento }.collect { it.id }?:contasSuperiores.findAll {it.nivel == 6 }.collect { it.id };
            continue
          }

          def nContaSuperiores = []

          try{

            for(ii = 1; ii <= mapContas[mChave].nivel.max();ii++){
              def ctb = contasSuperiores.find{el -> el.nivel == ii}
              def contaId = ctb?.id?:null
              if(!ctb){
                ctb = nContaSuperiores[nContaSuperiores.size()-1]
                contaId = registro.conta.id
              }
              nContaSuperiores.add([
                "id": contaId,
                "mascara": ctb.mascara,
                descricao: ctb.descricao,
                tipo: ctb.tipo,
                nivel: ii
              ])
            }
            mapContas[mChave] = nContaSuperiores
            def ctb = nContaSuperiores.find {it.nivel == NivelContaAgrupamento }?:nContaSuperiores.find {it.nivel == 6 };
            relacionaContaContabilSuperior[mChave.mascara] = [
              "mascara": ctb.mascara,
              "descricao": ctb.descricao
            ]
          }catch(ee){
            println "[ERRO] --- ${registro.conta.mascara}"
            // suspender(ee)
          }
          // contasValidar.add(ctb.id);
          continue
        }
      //imprimir registro
      validaRegistro(registro)
    }
    
    if (contasValidar.size() > 0) {
      // relacionaContaContabilSuperior.each{ println it }
      criterios.paginarIn("conta.id", contasValidar, "in", 0).each {         
        balancete = buscaBalancete(it.filtro);
      }

      for (registro in balancete) { 
        validaRegistro(registro);
      }
    }
  }
  
  valida();
  
  script.anexar([titulo: "Saldos de contas contábeis invertidos (7º nível)",
                 validacao: "Foram encontradas contas contábeis com saldos invertidos em (7º nível) dentro do período de validação.",
                 nomeCampoDescricao: "Conta",
                 nomeCampoValor: "Saldo",
                 inconsistencias: inconsistencias.sort { it.descricao }])
}catch(msgError){
  def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
  notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true);
  suspender("${msgError.toString()}");
}