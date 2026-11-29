try {
    fonteDados = importar "vdc.fonte.dados"
    script = importar "vdc.script"
    numeros = importar "vdc.numeros"
  	criterios = importar "vdc.criterios"
    
    def params = script.resolver(parametros)
    def inconsistencias = []
    
    def paresDeContas = [
        "123810101": ["1231101"],
        "123810102": ["1231102"],
        "123810103": ["1231103"],
        "123810104": ["1231104"],
        "123810105": ["1231105"],
        "123810106": ["1231106"],
        "123810107": ["1231107"],
        "123810108": ["1231108"],
        "123810109": ["1231109"],
        "123810110": ["1231110"],
        "123810199": ["1231199"],
        "123810201": ["1232101"],
        "123810202": ["1232104"],
        "123810203": ["1232105"],
        "123810204": ["1232106"],
        "123810205": ["1232107"],
        "123810206": ["1232108"],
        "123810299": ["1232199"],
        "1248101": ["1241"],
        "1248102": ["1242"],
        "1248103": ["1243"],
        "1248104": ["1244"],
        "1159": ["1151", "1152", "1153", "1154", "1155", "1156", "1158"],
        "1139103": ["11331"],
        "113910401": ["1134101"],
        "113910402": ["1134102"],
        "113910403": ["1134103"],
        "1139203": ["11332"],
        "113920401": ["1134201"],
        "113920402": ["1134202"],
        "113920403": ["1134203"],
        "1139303": ["11333"],
        "113930401": ["1134301"],
        "113930402": ["1134302"],
        "113930403": ["1134303"],
        "1139403": ["11334"],
        "113940401": ["1134401"],
        "113940402": ["1134402"],
        "113940403": ["1134403"],
        "1139503": ["11335"],
        "113950401": ["1134501"],
        "113950402": ["1134502"],
        "113950403": ["1134503"],
        "121219902": ["1212104"],
        "121219903": ["1212105"],
        "121219998": ["1212198"],
        "121229902": ["1212204"],
        "121229903": ["1212205"],
        "121229998": ["1212298"],
        "121239902": ["1212304"],
        "121239903": ["1212305"],
        "121239998": ["1212398"],
        "121249902": ["1212404"],
        "121249903": ["1212405"],
        "121249998": ["1212498"],
        "121259902": ["1212504"],
        "121259903": ["1212505"],
        "121259998": ["1212598"],
        "112910401": ["1125101"],
        "112910402": ["1125102"],
        "112910403": ["1125103"],
        "112910404": ["1125104"],
        "112910499": ["1125199"],
        "112920401": ["1125201"],
        "112920402": ["1125202"],
        "112920403": ["1125203"],
        "112920404": ["1125204"],
        "112920499": ["1125299"],
        "112930401": ["1125301"],
        "112930402": ["1125302"],
        "112930403": ["1125303"],
        "112930404": ["1125304"],
        "112930499": ["1125399"],
        "112940401": ["1125401"],
        "112940402": ["1125402"],
        "112940403": ["1125403"],
        "112940404": ["1125404"],
        "112940499": ["1125499"],
        "112950401": ["1125501"],
        "112950402": ["1125502"],
        "112950403": ["1125503"],
        "112950404": ["1125504"],
        "112950499": ["1125599"],
        "1129105": ["11261"],
        "1129205": ["11262"],
        "1129305": ["11263"],
        "1129405": ["11264"],
        "1129505": ["11265"],
        "121119904": ["1211104"],
        "121129904": ["1211204"],
        "121139904": ["1211304"],
        "121149904": ["1211404"],
        "121159904": ["1211504"],
        "121119905": ["1211105"],
        "121129905": ["1211205"],
        "121139905": ["1211305"],
        "121149905": ["1211405"],
        "121159905": ["1211505"],
        "112910101": ["1121101"],
        "112910102": ["1121102"],
        "112910103": ["1121103"],
        "112910104": ["1121104"],
        "112910170": ["1121170"],
        "112910199": ["1121199"],
        "112910201": ["1122101"],
        "112910301": ["1124101"],
        "112910302": ["1124102"],
        "112910703": ["112410701"],
        "112910701": ["112410702"],
        "112910704": ["112410705"],
        "112910702": ["112410706"],
        "112910399": ["1124199"],
        "112920101": ["1121201"],
        "112920102": ["1121202"],
        "112920103": ["1121203"],
        "112920104": ["1121204"],
        "112920170": ["1121270"],
        "112920199": ["1121299"],
        "112920201": ["1122201"],
        "112920301": ["1124201"],
        "112920302": ["1124202"],
        "112920399": ["1124299"],
        "112930101": ["1121301"],
        "112930102": ["1121302"],
        "112930103": ["1121303"],
        "112930104": ["1121304"],
        "112930170": ["1121370"],
        "112930199": ["1121399"],
        "112930201": ["1122301"],
        "112930301": ["1124301"],
        "112930302": ["1124302"],
        "112930399": ["1124399"],
        "112940101": ["1121401"],
        "112940102": ["1121402"],
        "112940103": ["1121403"],
        "112940104": ["1121404"],
        "112940170": ["1121470"],
        "112940199": ["1121499"],
        "112940201": ["1122401"],
        "112940301": ["1124401"],
        "112940302": ["1124402"],
        "112940399": ["1124499"],
        "112950101": ["1121501"],
        "112950102": ["1121502"],
        "112950103": ["1121503"],
        "112950104": ["1121504"],
        "112950170": ["1121570"],
        "112950199": ["1121599"],
        "112950201": ["1122501"],
        "112950301": ["1124501"],
        "112950302": ["1124502"],
        "112950399": ["1124599"],
        "121119901": ["1211101"],
        "121119902": ["1211102"],
        "121119903": ["1211103"],
        "121119999": ["1211197"],
        "121129901": ["1211201"],
        "121129902": ["1211202"],
        "121129903": ["1211203"],
        "121129999": ["1211297"],
        "121139901": ["1211301"],
        "121139902": ["1211302"],
        "121139903": ["1211303"],
        "121139999": ["1211397"],
        "121149901": ["1211401"],
        "121149902": ["1211402"],
        "121149903": ["1211403"],
        "121149999": ["1211497"],
        "121159901": ["1211501"],
        "121159902": ["1211502"],
        "121159903": ["1211503"],
        "121159999": ["1211597"]
    ]
    
    def buscaBalancetePaginado = { contas ->
        def filtro = "conta.tipo != 'S' and identificacao.tipo != 'E'" //and conta.descricao not like '(-)*' and conta.descricao not like '(R)*'
    				.concat(" and (${criterios.orLike('conta.mascara', contas.collect { "${it}*" })})")

        return fonteDados.balanceteDinamico().busca(
            criterio: filtro,
            campos: "conta(mascara, descricao, tipo), saldoAtual",
            ordenacao: "conta.mascara",
            parametros: fonteDados.pathParamsBalanceteDinamico_GET(params)
        )
    }
    
    def todasContas = paresDeContas.keySet() + paresDeContas.values().collectMany { it }
 
    def saldos = [:]
    
    todasContas.collate(50).each { loteContas ->
        def balancete = buscaBalancetePaginado(loteContas)
        for (registro in balancete) {
            if (registro?.conta?.mascara && registro?.saldoAtual != null) {
                saldos[registro.conta.mascara] = [
                  saldo: registro.saldoAtual,
                  mascara: registro.conta.mascara,
                  descricao: registro.conta.descricao
                ]
            }
        }
    }
    
    for (contaRedutora in paresDeContas.keySet()) {
      def contaBrutaLista = paresDeContas[contaRedutora]
      
      // Obtendo valores corretamente
      def saldoRedutora = saldos.findAll { it.key?.startsWith(contaRedutora) }
      ?.values()?.collect { it.saldo }?.sum() ?: 0
      def saldoBruta = contaBrutaLista.collect { contaBruta ->
        saldos.findAll { it.key?.startsWith(contaBruta) }
        ?.values()?.collect { it.saldo }?.sum() ?: 0
      }.sum() ?: 0
      
      // Obtendo a máscara formatada corretamente
      def registroRedutora = saldos.find { it.key?.startsWith(contaRedutora) }?.value

      def registroBruta = contaBrutaLista.collect { contaBruta -> 
        def registros = saldos.find { it.key?.startsWith(contaBruta) }?.value;
        
        return registros? registros.mascara + "  " + registros.descricao : ""
      }.findAll { it } // Remove valores nulos
      
      if (saldoRedutora != 0 && saldoRedutora.abs() > saldoBruta.abs()) {
        inconsistencias << [
          descricao: registroBruta.join(", ") ?: contaBrutaLista.join(", "),
          valor:  numeros.formata(saldoBruta.abs()) + (saldoBruta < 0?" C":" D"),
          detalhes: [
            "Conta Redutora": registroRedutora ? registroRedutora.mascara + "  " + registroRedutora.descricao : contaRedutora,
            "Saldo Redutora": numeros.formata(saldoRedutora.abs()) + (saldoRedutora < 0?" C":" D")
          ]
        ]
      }
    }

    script.anexar([
        titulo: "Saldos a maior em contas contábeis redutoras (vs conta contábil bruta)",
        validacao: "Foram encontrados saldos em conta(s) contábil(eis) redutora(s) a maior que a(s) sua(s) conta(s) bruta(s) na presente data da validação.",
        correcao: "Realizar os lançamentos contábeis necessários afim de não permitir que a conta contábil redutora contenha saldo maior que a(s) sua(s) conta(s) bruta(s).",
        nomeCampoDescricao: "Conta Bruta",
        nomeCampoValor: "Saldo Bruto",
        inconsistencias: inconsistencias
    ])
    
} catch (msgError) {
    def notificacoesUtil = importar 'bth.contabil.utilitarios.notifica.execucao'
    notificacoesUtil.setMsgError(tipo: "VDC", isMsgApp: true)
    suspender("${msgError.toString()}")
}