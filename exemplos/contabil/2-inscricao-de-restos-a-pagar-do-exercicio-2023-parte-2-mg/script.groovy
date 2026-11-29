def entidade = parametros.entidade.valor
def exercicio = parametros.exercicio.valor
def protocolo = contextoExecucao.idProtocolo // TODO pegar o protocolo de execução.. 
def idFase = parametros.idFase.valor
def codigoLancamento = 1
def dataInicial = Datas.data(exercicio,1,1).formatar('yyyy-MM-dd');
def dataFinal = Datas.data(exercicio,12,31).formatar('yyyy-MM-dd');

// importação dos componentes que serão utilizados para geração das fases e arquivos..
JSONutil = importar 'bth.contabil.utilitarios.escrever.json'
EncerramentoUtil = importar 'bth.contabil.utilitarios.encerramento.inicio'
ArquivoUtil =  importar 'bth.contabil.encerramentoinicio.gerar.arquivo'

def contasRelacContaCorrente = { param ->
  def mascaras = []
  criterioFonte = "configuracao.configuracao.id = $param.idPlanoContas and " 
  criterioFonte += "configuracao.exercicio.ano = $param.exercicio and " 
  criterioFonte += "configuracao.entidade.id = $param.entidade"
  //   criterioFonte += " and configuracao.condicaoScriptId is null"
  dadosConfiguracao = Dados.contabilidade.v1.configuracaoContaCorrenteMascarasContas.busca(campos: "configuracao(lote,descricao), mascaraReduzida", 
                                                                                           criterio: criterioFonte)
  
  for (dado in dadosConfiguracao) {
    mascaras << [ mascaraReduzida : dado.mascaraReduzida, lote : dado.configuracao.lote, descricao: dado.configuracao.descricao ]
  }
  return mascaras.groupBy { it -> it.mascaraReduzida }
}

idPlanoContas = EncerramentoUtil.getPlanoContas(entidade,exercicio)
newMapRelacContaCorrente = contasRelacContaCorrente([idPlanoContas : idPlanoContas , entidade :entidade , exercicio: exercicio])

// CONFIGURAÇÃO DA FASE DE ENCERRAMENTO
//imprimir "Entidade : ".concat(String.valueOf(entidade)) // subtituir pelo parametro entidade
//imprimir "Exercício : ".concat(String.valueOf(exercicio)) // subtituir pelo parametro exercicio
//idPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id ="+ entidade + " and exercicio.ano = " + exercicio, campos: "configuracao.id", primeiro : true)?.configuracao?.id?:null



def mapContraPartidas = [:] // mapa que irá armazenar os dados das contas que receberão saldo (id,mascara,descrição..)
def final mascarasEncerradas = ["6221307","6221306","6221305","85327","85326","85325"] // declarando uma constante com as mascaras reduzidas que serão encerradas..
// def final mascarasEncerradas = ["6221307"]
def final mascaraContraPartidaAnalitica = [
  "6327000000000000000",
  "5327000000000000000",
  "6317200000000000000",
  "5317000000000000000",
  "6317100000000000000",
  "7534000000000000000",
  "8534400000000000000",
  "7533000000000000000",
  "8533700000000000000"
] // constante onde fica mascaras que receberão o saldo das contas encerradas...
def final historicoLancamento = "Encerramento de exercício: inscrição de restos a pagar do exercício - Parte 2."
//// buscando as configurações dos contas correntes
def newMapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade,exercicio)
def newMapConfig = EncerramentoUtil.getConfigContaCorrente(entidade,exercicio)

// função que recebe o roteiro contabil do encerramento a ser feito...
def roterioContabil = { roteiro ->
  mascRetorno = ""
  switch(roteiro) {
    case {it.expressao(~/^6221307.*/).encontrouPadrao() == true} : mascRetorno = mapContraPartidas["6327000000000000000"].dadosConta ; break ;
    case {it.expressao(~/^6221306.*/).encontrouPadrao() == true} : mascRetorno = mapContraPartidas["6317200000000000000"].dadosConta ; break ;
    case {it.expressao(~/^6221305.*/).encontrouPadrao() == true} : mascRetorno = mapContraPartidas["6317100000000000000"].dadosConta ; break ;
    case {it.expressao(~/^85327.*/).encontrouPadrao() == true} : mascRetorno = mapContraPartidas["7534000000000000000"].dadosConta ; break ;
    case {it.expressao(~/^85326.*|^85325.*/).encontrouPadrao() == true} : mascRetorno = mapContraPartidas["7533000000000000000"].dadosConta ; break ;
    default: "" ;
  }
  return mascRetorno
}

// função que tratará as particularidades de contas correntes que possam existir nas fazes..
def setParameterContaCorrente  = { param ->
  // if(param.mascara == "5317000000000000000"){
  //     imprimir "$param.mascara >> ${param.mascara == "5317000000000000000"}"
  //     imprimir "$param.lote >> ${param.lote == "SICOM Encerramento"}"
  //     imprimir "$param.descricao >> ${param.descricao == "94-Restos a pagar"}"
  //     imprimir "============="
  //     if(param.mascara == "5317000000000000000" && 
  //         param.lote == "SICOM Encerramento" && 
  //         param.descricao == "94-Restos a pagar") {
  //         imprimir param.mascara 
  //         imprimir param.lote
  //         imprimir param.descricao
  //         imprimir param.configCC 
  //         imprimir param.configCCComp 
  //         imprimir param.comp 
  //         imprimir  "-------------------"
  //     }
  // }
  
  retorno = null
  switch(param){
    case {it.mascara.expressao(~/^6327.*|^5327.*|^63172.*|^63171.*|^5317.*/).encontrouPadrao() && 
      it.lote == "SICONFI" && 
      it.descricao == "7-Célula da Despesa"} :
      comp = param.comp
    comp << [posicao : 4 , propriedade : "Ano restos" , valor : "$exercicio"]
    componentes = []
    for (i in comp) { // formando os dados do conta corrente
      componentes << [
        codigo: param.configCCComp[[lote: "SICONFI", descricao : "9-Restos a Pagar", componente: i.propriedade]]?.idComponente ?: null,
        valor : i.valor
      ]
    }
    retorno = [
      idConfiguracao: param.configCC[[lote : "SICONFI" , descricao : "9-Restos a Pagar"]].idConfiguracao?:0 ,
      lote : "SICONFI" , 
      descricao : "9-Restos a Pagar",
      comp : componentes
    ]
    break ;
    case {it.mascara.expressao(~/^5317.*/).encontrouPadrao() && 
      it.lote == "Gerencial" && 
      it.descricao == "Destinação de recurso"} : 
      retorno = [abort : true];
    break ;
    case {it.mascara.expressao(~/^5317.*|^5327.*|^6327.*|^63171.*|^63172.*/).encontrouPadrao() && 
      it.lote == "SICOM" && 
      it.descricao == "11 - Célula da Despesa"} : 
      retorno = [abort : true];
    break ;
    case {it.mascara.expressao(~/^6327.*|^5327.*|/).encontrouPadrao() && 
      it.lote == "SICOM Encerramento" && 
      it.descricao == "94-Restos a pagar"} :
      comp = param.comp
    componentes = []
    for (i in comp) { // formando os dados do conta corrente
      componentes << [
        codigo: param.configCCComp[[lote: "SICOM", descricao : "14 - Restos a Pagar", componente: i.propriedade]]?.idComponente ?: null,
        valor : i.valor
      ]
    }
    retorno = [
      idConfiguracao: param.configCC[[lote : "SICOM" , descricao : "14 - Restos a Pagar"]].idConfiguracao?:0 ,
      lote : "SICOM" , 
      descricao : "14 - Restos a Pagar",
      comp : componentes
    ]
    break;
    case {it.mascara.expressao(~/^5317.*|^6317[12].*/).encontrouPadrao() && 
      it.lote == "SICOM Encerramento" && 
      it.descricao == "94-Restos a pagar"} :
      comp = param.comp
    componentes = []
    for (i in comp) { // formando os dados do conta corrente
      componentes << [
        codigo: param.configCCComp[[lote: "SICOM", descricao : "14 - Restos a Pagar", componente: i.propriedade]]?.idComponente ?: null,
        valor : i.valor
      ]
    }
    retorno = [
      idConfiguracao: param.configCC[[lote : "SICOM" , descricao : "14 - Restos a Pagar"]].idConfiguracao?:0 ,
      lote : "SICOM" , 
      descricao : "14 - Restos a Pagar",
      comp : componentes
    ]
    break;
  }
  return retorno
}


// DADOS DO LANCAMENTO
def newMapLancto = [:]
// TODO : Voltar aqui e olhar o leiaute do Deny sobre a estrutura dos arquivos csv
newMapLancto[codigoLancamento] = [
  codigoLancamento : codigoLancamento ,
  historico : historicoLancamento
]


if(mascaraContraPartidaAnalitica.size() > 0) {
  def criterioConta = "configuracao.id = $idPlanoContas"
  criterioConta += " and mascara in ("
  isBoolean = false
  for(i = 0; i < mascaraContraPartidaAnalitica.size(); i++){
    criterioConta += "'${mascaraContraPartidaAnalitica[i]}'"
    if(i != (mascaraContraPartidaAnalitica.size() -1) ){ criterioConta += ","}
  }
  criterioConta += ")"
  def fonteConta = Dados.contabilidade.v1.contaContabil
  fonteConta = fonteConta.busca(campos: "mascara,id,mascaraFormatada,mascaraFormatadaReduzida" , criterio : criterioConta)
  for(conta in fonteConta){
    dadosConta = []
    dadosConta << [idConta : conta.id, mascara : conta.mascara , mascaraFormatada : conta.mascaraFormatada,mascaraReduzida : conta.mascaraFormatadaReduzida.replace('.','')]
    mapContraPartidas[conta.mascara] = [dadosConta : dadosConta]
  }
}

def param = [
  exercicio : exercicio ,
  entidadeId : entidade ,
  configuracaoPlanoContasId : idPlanoContas,
  dataInicial : dataInicial,
  dataFinal :  dataFinal
]

def criterioFonte = "conta.tipo = 'A'"
if(mascarasEncerradas.size() > 0){
  criterioFonte += " and ("
  isBoolean = false
  for(i = 0; i < mascarasEncerradas.size(); i++){
    criterioFonte += "conta.mascara like '${mascarasEncerradas[i]}*'"
    if(i != (mascarasEncerradas.size() -1) ){ criterioFonte += " or "}
  }
  criterioFonte += ")"
}


// busca o saldo das contas para armazenar
def fonteBalancete = Dados.contabilidade.v1.balanceteDinamico
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel), saldoAtual" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara asc");
def mapSaldoConta = [:]
for(fonte in fonteBalancete){
  mapSaldoConta[fonte.conta.id] = [saldo : BigDecimal.valueOf(fonte.saldoAtual)]
}
// TODO : Problemas
// metodo para descobrir se a conta possui saldo de conta corrente
def countItem = 0
def countContaCorrente = 0
def newMapItens = [:]
fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteComSaldo
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual)" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara desc");
mapProblemas = [:] // chave será o id da conta
aux = 0
for(fonte in fonteBalancete){
  if(BigDecimal.valueOf(mapSaldoConta[fonte.conta.id].saldo) != 0.00) continue; // essa rotina serve apenas para as contas com saldo zerado e contas correntes com valor
  def idContaEncerrada = fonte.conta.id
  def mapContaCorrente = [:] // mapa dos contas correntes
  for(cc in fonte.contasCorrentes) {
    if (cc.saldoAtual.abs() == 0.00) continue ; // se o conta corrente for zero não gera
    dadosConta = fonte.conta
    switch (fonte.conta.mascara){
      case {it.expressao(~/^6221307.*/).encontrouPadrao() == true} :
        dadosConta = mapContraPartidas["5327000000000000000"].dadosConta
      break;
      case {it.expressao(~/^6221306.*/).encontrouPadrao() == true} :
        dadosConta = mapContraPartidas["5317000000000000000"].dadosConta
      break;
      case {it.expressao(~/^6221305.*/).encontrouPadrao() == true} :
        dadosConta = mapContraPartidas["5317000000000000000"].dadosConta
      break;
      case {it.expressao(~/^85327.*/).encontrouPadrao() == true} :
        dadosConta = mapContraPartidas["8534400000000000000"].dadosConta
      break;
      case {it.expressao(~/^85326.*|^85325.*/).encontrouPadrao() == true} :
        dadosConta = mapContraPartidas["8533700000000000000"].dadosConta
      break;
    }
    
    listItens = []
    countItem++ //incrementando o item do lançamento
      listItens << [
        codigoLancto           : 1,
        codigoItem             : countItem,
        par                    : 0,
        codigoConta            : dadosConta[0]?.idConta,
        mascara                : dadosConta[0]?.mascaraFormatada,
        tipo                   : cc.saldoAtual > 0 ? "C" : "D",
        valor                  : cc.saldoAtual.abs(),
        lanctoItemContaCorrente: [:]
      ]
    // gerando o item..
    aux++
      chave = [conta : fonte.conta.id , count : aux]
    newMapItens[chave] = [lancamentoItem: listItens]
    // atualizando o map principal de lancamentos
    newMapLancto[codigoLancamento] << [contasEncerradas : newMapItens]
    // começando os contas correntes
    def idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null
    // buscando a configuração do conta corrente
    def componentes = []
    for (comp in cc.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
      componentes << [
        codigo: newMapConfigComponente[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao, componente: comp.propriedade]]?.idComponente ?: null,
        valor : comp.valor
      ]
    }
    tipoLancto = ((cc.saldoAtual > 0) ? "C" : "D")
    for (insert in newMapLancto[codigoLancamento]?.contasEncerradas[chave].lancamentoItem) {
      countContaCorrente++
        list = []
      list << [
        codigo        : countContaCorrente,
        idConfiguracao: idConfiguracao,
        tipo          : tipoLancto,
        valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
        componentes   : componentes
      ]
      insert.lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
    }
  }
  contasCorrentes = fonte.contasCorrentes.groupBy({it.contaCorrente.lote}) // agrupando os contas correntes por lote
  listCC = []
  for(cc in contasCorrentes){
    //contasCorrentes[cc.key]cc.value.saldoAtual.sum()
    vlDebito  = (cc.value.findAll{vl -> vl.saldoAtual > 0}.size() > 0) ? BigDecimal.valueOf(cc.value.findAll{vl -> vl.saldoAtual > 0}.saldoAtual.sum()) : 0.00
    vlCredito = (cc.value.findAll{vl -> vl.saldoAtual < 0}.size() > 0) ? BigDecimal.valueOf(cc.value.findAll{vl -> vl.saldoAtual < 0}.saldoAtual.sum()) : 0.00
    listCC << [
      lote : cc.key ,
      vlSaldo : BigDecimal.valueOf(cc.value.saldoAtual.sum()) ,
      vlDebito : vlDebito ,
      vlCredito : vlCredito,
      movimento : (cc.value.saldoAtual.findAll{BigDecimal.valueOf(it) != 0.00}.size() > 0) ? true : false
    ]
  }
  mapProblemas[fonte.conta.id] = [info : listCC] // monta o map com as informações da conta com 'problema', conta com saldo zero e conta corrente movimentado.
}

imprimir "mapProblemas" + mapProblemas

fonteBalancete = Dados.contabilidade.v1.balanceteDinamico
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel), saldoAtual" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara asc");
for(fonte in fonteBalancete){
  if(mapProblemas[fonte.conta.id]) continue ; // checa se existe pelo menos um dos contas correntes possui movimentação, se não possuir passa para a proxima conta
  def roteiro = roterioContabil(fonte.conta.mascara)
  def itens = []
  isMultiploRoteiro = roteiro.size() > 1 ? true : false
  itens = []
  for(i in 1..2) {
    dadosConta = fonte.conta
    if(i==1){
      switch (fonte.conta.mascara){
        case {it.expressao(~/^6221307.*/).encontrouPadrao() == true} :
          dadosConta = mapContraPartidas["5327000000000000000"].dadosConta
        break;
        case {it.expressao(~/^6221306.*/).encontrouPadrao() == true} :
          dadosConta = mapContraPartidas["5317000000000000000"].dadosConta
        break;
        case {it.expressao(~/^6221305.*/).encontrouPadrao() == true} :
          dadosConta = mapContraPartidas["5317000000000000000"].dadosConta
        break;
        case {it.expressao(~/^85327.*/).encontrouPadrao() == true} :
          dadosConta = mapContraPartidas["8534400000000000000"].dadosConta
        break;
        case {it.expressao(~/^85326.*|^85325.*/).encontrouPadrao() == true} :
          dadosConta = mapContraPartidas["8533700000000000000"].dadosConta
        break;
      }
    }
    tipoLancto =  ((fonte.saldoAtual > 0) ? "C" : "D")
    countItem++ // incrementando o item do lançamento
      itens << [
        codigoLancto   : 1,
        codigoItem     : countItem,
        par            : 0,
        codigoConta    : (i == 1) ? dadosConta[0]?.idConta : roteiro[0]?.idConta ,
        mascara        : (i == 1) ? dadosConta[0]?.mascaraFormatada : roteiro[0]?.mascaraFormatada,
        mascaraReduzida : (i == 1 ) ? false : roteiro[0]?.mascaraReduzida,
        tipo           : (i == 1) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto),
        valor          : BigDecimal.valueOf(fonte.saldoAtual.abs()),
        lanctoItemContaCorrente : [:]
      ]
  }
  
  if(!newMapItens[fonte.conta.id]) {
    newMapItens[fonte.conta.id] = [lancamentoItem: itens]
  }else {
    itens = newMapItens[fonte.conta.id].itens
    newMapItens[fonte.conta.id] << [lancamentoItem: itens]
  }
}
// atualizando o map de lancamento
newMapLancto[codigoLancamento] << [
  contasEncerradas : newMapItens
]


fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteComSaldo
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual)" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara asc");
for(fonte in fonteBalancete){
  if(mapProblemas[fonte.conta.id]) continue ; // eliminando as contas que possuem saldo zero..
  def idContaEncerrada = fonte.conta.id
  def mapContaCorrente = [:] // mapa dos contas correntes
  for(cc in fonte.contasCorrentes) {
    if(cc.saldoAtual.abs() == 0.00) continue;  // se o conta corrente for zero não gera
    def idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null // buscando a configuração do conta corrente
    def componentes = []
    def objLote = cc.contaCorrente.lote
    def objDescricaoCC = cc.contaCorrente.descricao
    
    for (comp in cc.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
      componentes << [
        codigo: newMapConfigComponente[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao, componente: comp.propriedade]]?.idComponente ?: null,
        valor : comp.valor
      ]
    }
    roteiro = roterioContabil(fonte.conta.mascara)
    tipoLancto = ((cc.saldoAtual > 0) ? "C" : "D")
    for(insert in newMapLancto[codigoLancamento]?.contasEncerradas[idContaEncerrada].lancamentoItem){
      // imprimir "insert : ${insert}"
      
      idConta = fonte.conta.id
      mascaraReduzida = fonte.conta.mascara
      switch (fonte.conta.mascara) {
        case { it.expressao(~/^6221307.*/).encontrouPadrao() == true }:
          idConta = mapContraPartidas["5327000000000000000"].dadosConta[0].idConta
        mascaraReduzida = "5327000000000000000"
        break;
        case { it.expressao(~/^6221306.*/).encontrouPadrao() == true }:
          idConta = mapContraPartidas["5317000000000000000"].dadosConta[0].idConta
        mascaraReduzida = "5317000000000000000"
        break;
        case { it.expressao(~/^6221305.*/).encontrouPadrao() == true }:
          idConta = mapContraPartidas["5317000000000000000"].dadosConta[0].idConta
        mascaraReduzida = "5317000000000000000"
        break;
        case {it.expressao(~/^85327.*/).encontrouPadrao() == true} :
          idConta = mapContraPartidas["8534400000000000000"].dadosConta[0].idConta
        mascaraReduzida = "8534400000000000000"
        break;
        case {it.expressao(~/^85326.*|^85325.*/).encontrouPadrao() == true} :
          idConta = mapContraPartidas["8533700000000000000"].dadosConta[0].idConta
        mascaraReduzida = "8533700000000000000"
        break;
      }
      
      tipoLancto = (insert.codigoConta == idConta) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto)
      listParam = [
        mascara : insert.mascara.replace('.','') ,
        lote: cc.contaCorrente.lote,
        descricao: cc.contaCorrente.descricao,
        configCC : newMapConfig,
        configCCComp : newMapConfigComponente,
        comp : cc.contaCorrente.componentes
      ]
      if(listParam.descricao =~ /^30/ && listParam.lote == 'SICOM'){ continue ; }
      parameterContaCorrente = setParameterContaCorrente(listParam)
      if(parameterContaCorrente != null){
        if((parameterContaCorrente?.abort?:null) == true){ 
          // imprimir "Line >> $insert.mascara >> $listParam.mascara >> $listParam.lote >> $listParam.descricao >> $listParam.comp >> $parameterContaCorrente"
          continue ; 
        }
        idConfiguracao = parameterContaCorrente.idConfiguracao
        componentes = parameterContaCorrente.comp
        objLote = parameterContaCorrente.lote
        objDescricaoCC = parameterContaCorrente.descricao
      }
      if(insert.mascara.replaceAll(/\./,'')){
        // imprimir "parameterContaCorrente : ${parameterContaCorrente}"
        isAbort = true
        for(i = insert.mascara.replaceAll(/\./,'').length() ; i >= 1  ; i--){
          def key = insert.mascara.replaceAll(/\./,'').take(i)
          // imprimir "key : $key"
          if(newMapRelacContaCorrente[key] && 
             newMapRelacContaCorrente[key].findAll{ 
               it.lote == objLote &&  
                 it.descricao == objDescricaoCC
             }.size() > 0){
            isAbort = false ;
            break;
          }
        }
        if(isAbort){
          imprimir "[AVISO] - A conta ${insert.mascara} não possui vinculo com o conta corrente ${objLote} (${objDescricaoCC})"
          continue ;
        }
      }
      
      
      if(insert.lanctoItemContaCorrente[idConfiguracao]){
        countContaCorrente++
          list = insert.lanctoItemContaCorrente[idConfiguracao].contaCorrente
        list << [
          codigo          : countContaCorrente,
          idConfiguracao  : idConfiguracao,
          tipo            : tipoLancto,
          valor           : BigDecimal.valueOf(cc.saldoAtual.abs()),
          componentes : componentes
        ]
        insert.lanctoItemContaCorrente[idConfiguracao] << [ contaCorrente : list ]
      }else{
        countContaCorrente++
          list = []
        list << [
          codigo          : countContaCorrente,
          idConfiguracao  : idConfiguracao,
          tipo            : tipoLancto,
          valor           : BigDecimal.valueOf(cc.saldoAtual.abs()),
          componentes : componentes
        ]
        insert.lanctoItemContaCorrente[idConfiguracao] = [ contaCorrente : list ]
      }
    }
  }
}

// ADICIONANDO O PREENCHIMENTO DO CONTA CORRENTE 14 DO SICOM NA FASE
// TODO

def REVENDA = Dados.suite.licenciamento.v1.entidades.busca(campos: "revenda(id, nome, email, cnpj), id, nome, cnpj, sigla",criterio : "id = ${contextoExecucao.idEntidade}",primeiro:true)?.revenda?.nome?:"N/A"
contaCorrente14 = []
contaCorrente94 = null
isRevendaSolucao = REVENDA in ["Solução Tecnologia de Gestão Pública"]
if(REVENDA in ["Solução Tecnologia de Gestão Pública"]){
  contaCorrente14 = [
    descricao :  "14 - Restos a Pagar", 
    lote : "SICOM",
    componentes : [
      organograma : "Organograma",
      funcional : "Funcional",
      programaAcao : "Programa/Ação (SICOM)",
      naturezaEmpenho : "Natureza da despesa (SICOM)",
      nroRecurso : "Fonte/Destinacao (SICOM)",
      nroEmpenho : "Núm. empenho",
      anoRestos : "Ano restos"
    ]                     
  ]
  contaCorrente94 = [
    descricao :  "94-Restos a pagar", 
    lote : "SICOM",
    componentes : [
      organograma : "Organograma",
      funcional : "Funcional",
      programaAcao : "Programa/Ação (SICOM)",
      naturezaEmpenho : "Natureza da despesa (SICOM)",
      nroRecurso : "Fonte/Destinacao (SICOM)",
      nroEmpenho : "Núm. empenho",
      anoRestos : "Ano restos"
    ]                     
  ]
}else{
  contaCorrente14 = [
    descricao :  "14-Restos a Pagar", 
    lote : "SICOM",
    componentes : [
      organograma : "Organograma",
      funcao : "Função",
      subfuncao : "Subfunção",
      programa : "Programa",
      acao : "Ação",
      naturezaEmpenho : "Natureza da despesa",
      nroRecurso : "Núm. recurso",
      nroEmpenho : "Núm. empenho",
      anoEmpenho : "Ano empenho"
    ]                     
  ] 
}

imprimir "contaCorrente14 : ${contaCorrente14.toString()}"

def criterioMovEmpenho = "entidade.id = ${contextoExecucao.idEntidade}"
criterioMovEmpenho += " and exercicio.ano = ${exercicio+1}"
criterioMovEmpenho += " and anoOrigemRestosPagar = ${exercicio}"
criterioMovEmpenho += " and dataMovimentacao = ${exercicio+1}-01-01"
criterioMovEmpenho += " and tipoRegistro = 'RESTO'"
criterioMovEmpenho += " and (valorInscritoRestosPagarNaoProcessados > 0 or valorInscritoRestosPagarProcessados > 0)"
def ftMovEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho.busca(
  campos: "anoOrigemRestosPagar,dataMovimentacao,empenho(despesaLancada,divida(id),recursoVinculo(recurso(numero, descricao)),numeroCadastro(numero), exercicio(ano)), naturezaDespesaEmpenho(numero), despesa(natureza(numero, descricao), subfuncao(numero, descricao), funcao(numero, descricao), organograma(numero, descricao), acao(numero, descricao), programa(numero, descricao), numero), valorInscritoRestosPagarNaoProcessados, valorInscritoRestosPagarNaoProcessadosEmLiquidacao, valorInscritoRestosPagarProcessados, valorCanceladoRestosPagarNaoProcessados",
  criterio : criterioMovEmpenho)
def CONTENT_RESTOS_A_PAGAR = []
for(it in ftMovEmpenho){
  def listItems = []
  switch(it) {
    case {el -> el.valorInscritoRestosPagarProcessados > 0}: listItems.add("RESTO_PROCESSADO");
    case {el -> el.valorInscritoRestosPagarNaoProcessados > 0}: 
      if((it.empenho.divida.id > 0 || it.empenho.despesaLancada == true)){
        listItems.add("RESTO_NAO_PROCESSADO_EM_LIQ");
      }else{
        listItems.add("RESTO_NAO_PROCESSADO");          
      }
  }
  for(tp in listItems){
    def content = [
      "organograma" : it.despesa.organograma.numero,
      "funcao" : it.despesa.funcao.numero,
      "subfuncao" : it.despesa.subfuncao.numero,
      "funcional" : "${"00".concat(it.despesa.funcao.numero.toString())}${"000".concat(it.despesa.subfuncao.numero.toString())}",
      "programa" : it.despesa.programa.numero ,
      "acao" : it.despesa.acao.numero,
      "programaAcao" : "${"0000".concat(it.despesa.acao.numero.toString()).direita(4)}${"0000".concat(it.despesa.programa.numero.toString()).direita(4)}",
      "naturezaEmpenho" : it.naturezaDespesaEmpenho.numero.take(8) ,
      "nroRecurso" : it.empenho.recursoVinculo.recurso.numero,
      "nroEmpenho" : it.empenho.numeroCadastro.numero,
      "anoEmpenho" : it.empenho.exercicio.ano,
      "anoRestos" : it.empenho.exercicio.ano
    ]
    def keys = contaCorrente14.componentes.keySet()
    def componentes = [] 
    for(ii=0;ii<=contaCorrente14.componentes.keySet().size()-1;ii++){
      if(componentes.size() == 0){
        componentes = [(keys[ii]) : content[keys[ii]]]
      }else{
        componentes += [(keys[ii]) : content[keys[ii]]]
      }
    }
    def line = [
      "tipoRegistro" : tp,
      "valorResto" : ((tp == "RESTO_PROCESSADO") ? it.valorInscritoRestosPagarProcessados : it.valorInscritoRestosPagarNaoProcessados),
      "componentes" : componentes
    ]
    CONTENT_RESTOS_A_PAGAR.add(line)
  }
}

def fixCodigoContaCorrente = newMapConfig[[lote: contaCorrente14.lote, descricao: contaCorrente14.descricao]]?.idConfiguracao ?: null
if(!fixCodigoContaCorrente) {  
  fixCodigoContaCorrente = newMapConfig[[lote: contaCorrente14.lote, descricao: contaCorrente14.descricaoAux]]?.idConfiguracao ?: null
}
def fixCodigoContaCorrente94 = null
if(isRevendaSolucao){
  fixCodigoContaCorrente94 = newMapConfig[[lote: contaCorrente94.lote, descricao: contaCorrente94.descricao]]?.idConfiguracao ?: null
}

// imprimir "fixCodigoContaCorrente  : ${fixCodigoContaCorrente}"

if(fixCodigoContaCorrente){
  for(lancamento in newMapLancto) {
    for (lanctoItem in lancamento.value.contasEncerradas){
      def contasLancto = lanctoItem.value.lancamentoItem.mascara.join('|').replaceAll(/\./,'')
      filterTipoRegistro = ""
      if(contasLancto =~ /5317.*/ && contasLancto =~ /63171.*/){
        filterTipoRegistro = "RESTO_NAO_PROCESSADO"
      }else if(contasLancto =~ /5327.*/ && contasLancto =~ /6327.*/){
        filterTipoRegistro = "RESTO_PROCESSADO"
      }else if(contasLancto =~ /5317.*/ && contasLancto =~ /63172.*/){
        filterTipoRegistro = "RESTO_NAO_PROCESSADO_EM_LIQ"
      }else{
        imprimir "[ERRO] - A conta ${contasLancto} não possue relacionamento para restos a pagar. (Conta Corrente 14 - SICOM)"
        continue;
      }
      for (item in lanctoItem.value.lancamentoItem){ 
        // imprimir filterTipoRegistro
        if(!item.lanctoItemContaCorrente[fixCodigoContaCorrente]){
          item.lanctoItemContaCorrente[fixCodigoContaCorrente] = [contaCorrente : []]
        }
        if(isRevendaSolucao && contaCorrente94 != null && fixCodigoContaCorrente94 != null){
          item.lanctoItemContaCorrente[fixCodigoContaCorrente94] = [contaCorrente : []]
        }
        
        for(it in CONTENT_RESTOS_A_PAGAR.findAll{ it.tipoRegistro == filterTipoRegistro}){
          countContaCorrente++
            def line = [
              codigo : countContaCorrente,
              idConfiguracao : fixCodigoContaCorrente,
              tipo : item.tipo,
              valor : it.valorResto,
              componentes : []
            ]
          it.componentes.each{ el ->
            def fixCodigoComponente = newMapConfigComponente[[lote: contaCorrente14.lote, descricao: contaCorrente14.descricao, componente: contaCorrente14.componentes["$el.key"]]]?.idComponente ?: null
            line.componentes << [
              codigo: fixCodigoComponente,
              valor : el.value
            ]
          }
          item.lanctoItemContaCorrente[fixCodigoContaCorrente].contaCorrente <<  line
          if(isRevendaSolucao && contaCorrente94 != null && fixCodigoContaCorrente94 != null){
            countContaCorrente++
            line = [
              codigo : countContaCorrente,
              idConfiguracao : fixCodigoContaCorrente94,
              tipo : item.tipo,
              valor : it.valorResto,
              componentes : []
            ]
            it.componentes.each{ el ->
            fixCodigoComponente = newMapConfigComponente[[lote: contaCorrente94.lote, descricao: contaCorrente94.descricao, componente: contaCorrente94.componentes["$el.key"]]]?.idComponente ?: null
              line.componentes << [
                codigo: fixCodigoComponente,
                valor : el.value
              ]
            }
            item.lanctoItemContaCorrente[fixCodigoContaCorrente94].contaCorrente <<  line
          }
        }
      }
      // imprimir item.lanctoItemContaCorrente[fixCodigoContaCorrente]
    }
  }
}else{
  imprimir "[AVISO] - O conta corrente ${contaCorrente14.descricao} (${contaCorrente14.lote}) não foi encontrado nesta entidade!"
}

metadados = []
arrLancamento = []
// escrevendo arquivo de lançamento
for(lancamento in newMapLancto){
  arrLancamento << [
    codigoLancamento: lancamento.value.codigoLancamento,
    historico: lancamento.value.historico
  ]
}

def countArqLancto = arrLancamento.collate(1000).size() // quantos arquivos de itens teremos
def countRegArqLancto = arrLancamento.size()
count = 0
for(lancto in arrLancamento.collate(1000)){
  count++ // contador de arquivos lancamento
    arqLancto = ArquivoUtil.arquivoLancamento(ArquivoUtil.lancamentoArquivoNome(),count) // criando o arquivo de lancamento
  metadados << [ arquivo : arqLancto.nome, tipo : "LANCAMENTOS"] // alimentando o array de metadados
  ArquivoUtil.cabecalhoLancamento(arqLancto.arquivo) // escrevendo o cabeçalho do arquivos de lancamento
  for(i in lancto) { // escrevendo o arquivo lancamento
    ArquivoUtil.escreverArquivo([
      elementos : i ,
      arquivo: arqLancto.arquivo
    ])
  }
}


// escrevendo arquivo de itens do lancamento
def arrLancamentoItens = [] // variavel que irá armazenar os registros todos de itens para lancamento a serem gerados.
// interação dentro do map para armazenar os itens que farão parte do meu arquivo
for(lancamento in newMapLancto) {
  for (lanctoItem in lancamento.value.contasEncerradas) {
    for(item in lanctoItem.value.lancamentoItem){
      arrLancamentoItens << [
        codigoItem      : item.codigoItem,
        codigoLancto    : item.codigoLancto,
        tipo            : item.tipo,
        valor           : Numeros.arredonda(item.valor, 2),
        par             : item.par,
        codigoConta     : item.codigoConta
      ]
    }
  }
}

// TODO : porque guardar e depois interar sobre os dados ?  porque com os dados dentro do array eu consigo configirar com funçõe nativas do groovy para gerenciar o limit de 1000 registros por arquivo, fica mais fácil controlar isso
// interar com o array para geração dos arquivos
def countArqItens = arrLancamentoItens.collate(1000).size() // quantos arquivos de itens teremos
def countRegArqItens = arrLancamentoItens.size()
count = 0 // contador de registro do arquivo
for(itensArq in arrLancamentoItens.collate(1000)){
  // criação do arquivo item
  count++
    arqItem = ArquivoUtil.arquivoItem(ArquivoUtil.itensArquivoNome(),count) // criando o arquivo de item
  ArquivoUtil.cabecalhoItens(arqItem.arquivo) // escrevendo o cabeçalho do arquivos de itens
  metadados << [ arquivo : arqItem.nome, tipo : "ITENS"] // alimentando o array de metadados
  for(item in itensArq) {
    ArquivoUtil.escreverArquivo([
      elementos : item,
      arquivo : arqItem.arquivo
    ])
  }
  // a cada interação de 1000 registro retorno um arquivo para dentro do zip
  Resultado.arquivo(arqItem.arquivo)
}

//escrevendo arquivo de contas correntes
arrContaCorrente = []
for(lancamento in newMapLancto) {
  for (lanctoItem in lancamento.value.contasEncerradas) {
    for (item in lanctoItem.value.lancamentoItem) {
      for(itemContaCorrente in item.lanctoItemContaCorrente) {
        for(contaCorrente in itemContaCorrente.value.contaCorrente){
          if(contaCorrente.valor == 0){ continue } 
          arrContaCorrente << [
            codigo : contaCorrente.codigo,
            codigoItem : item.codigoItem,
            codigoLancto: item.codigoLancto,
            idConfiguracao: contaCorrente.idConfiguracao,
            tipo : contaCorrente.tipo ,
            valor : contaCorrente.valor ,
            componentes : contaCorrente.componentes,
          ]
        }
      }
    }
  }
}

// interar com o array para geração dos arquivos
def countArqContaCorrente = arrContaCorrente.collate(1000).size() // quantos arquivos de itens teremos
def countRegArqContaCorrente = arrContaCorrente.size()
count = 0 // contador de registro do arquivo
for(contaCorrente in arrContaCorrente.sort{it.codigo}.collate(1000)){
  // criação do arquivo conta corrente
  count++
    arqContaCorrente = ArquivoUtil.arquivoContaCorrente(ArquivoUtil.contasCorrentesArquivoNome(),count) // criando o arquivo de conta corrente
  ArquivoUtil.cabecalhoContasCorrentes(arqContaCorrente.arquivo) // escrevendo o cabeçalho do arquivos de contas correntes
  metadados << [ arquivo : arqContaCorrente.nome, tipo : "CONTAS_CORRENTES"] // alimentando o array de metadados
  for(item in contaCorrente) {
    ArquivoUtil.escreverArquivo([
      elementos : item,
      arquivo : arqContaCorrente.arquivo
    ])
  }
  // a cada interação de 1000 registro retorno um arquivo para dentro do zip
  Resultado.arquivo(arqContaCorrente.arquivo)
}

// se a quantidade de arquivos itens for igual a zero, quer dizer que o lancamento não possui contas para lançar, com isso o metadado tem que vir vazio.
if(countArqItens > 0){
  Resultado.arquivo(arqLancto.arquivo)
}else{
  countArqLancto = 0
  metadados = []
}

def ARRAY_ARQUIVOS = []
for(i in metadados) ARRAY_ARQUIVOS.add(["arquivo" : i.arquivo,"tipo" : i.tipo]);
def ARRAY_JSON = [
  "versao" : 1,
  "arquivos" : ARRAY_ARQUIVOS,
  "quantidadeArquivos" : (countArqContaCorrente + countArqItens + countArqLancto), 
  "quantidadeArquivosLancamentos" : countArqLancto, 
  "quantidadeArquivosItens" : countArqItens, 
  "quantidadeArquivosContasCorrentes" : countArqContaCorrente, 
  "exercicio" : exercicio, 
  "configuracaoPlanoContas" : idPlanoContas, 
  "fase" : idFase, 
  "protocolo" : protocolo
]


// imprimir newMapLancto

arqJSON = Arquivo.novo('Metadados.json','txt')
arqJSON.escrever(JSON.escrever(ARRAY_JSON))
Resultado.arquivo(arqJSON)
