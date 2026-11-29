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

// CONFIGURAÇÃO DA FASE DE ENCERRAMENTO
//imprimir "Entidade : ".concat(String.valueOf(entidade)) // subtituir pelo parametro entidade
//imprimir "Exercício : ".concat(String.valueOf(exercicio)) // subtituir pelo parametro exercicio
//idPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id ="+ entidade + " and exercicio.ano = " + exercicio, campos: "configuracao.id", primeiro : true)?.configuracao?.id?:null
idPlanoContas = EncerramentoUtil.getPlanoContas(entidade,exercicio);
newMapRelacContaCorrente = EncerramentoUtil.getContasRelacContaCorrente([idPlanoContas : idPlanoContas , entidade :entidade , exercicio: exercicio])

def mapContraPartidas = [:] // mapa que irá armazenar os dados das contas que receberão saldo (id,mascara,descrição..)
def final mascarasEncerradas = ["85327","85326","85325"] // declarando uma constante com as mascaras reduzidas que serão encerradas..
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
historicoLancamento = "Encerramento de exercício: inscrição de restos a pagar do exercício - Parte 2 (grupos 7 e 8)."
if(String.valueOf(contextoExecucao.idDatabase) == "1715"){
  historicoLancamento = "Encerramento de exercício: inscrição de restos a pagar do exercício - Parte 1."
}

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
def setParameterContaCorrente = { param ->
    switch(param){
        case {it.mascara.expressao(~/^6327.*|^5327.*|^63172.*|^63171.*|^5317.*/).encontrouPadrao() && it.lote == "SICONFI" && it.descricao == "7-Célula da Despesa"} :
            comp = param.comp
            comp << [posicao : 4 , propriedade : "Ano restos" , valor : "$exercicio"]
            return ["lote" : "SICONFI" ,  "descricao" : "9-Restos a Pagar" , "componentes"  : comp ];
        break ;
        // case {it.mascara.expressao(~/^5317.*/).encontrouPadrao() && it.lote == "Gerencial" && it.descricao == "Destinação de recurso"} :
        //     return  [abort : true];
        // break ;
        case {it.mascara.expressao(~/^5317.*|^6317[12].*/).encontrouPadrao() && it.descricao == "82 - Tribunal de Contas" && it.lote == "Aplic/MT"} :
            return ["lote" : "Aplic/MT" ,  "descricao" : "75 - Tribunal de Contas" , "componentes"  : param.comp ];
        break;
        case {it.mascara.expressao(~/^5327.*|^6327.*/).encontrouPadrao() && it.descricao == "72 - Tribunal de Contas" && it.lote == "Aplic/MT"} :
            return ["lote" : "Aplic/MT" ,  "descricao" : "75 - Tribunal de Contas" , "componentes"  : param.comp ];
        break;
        default : 
            return [ "lote" : param.lote ,  "descricao" : param.descricao , "componentes"  : param.comp ] ;
        break;
    }
}

// função que tratará as particularidades de contas correntes que possam existir nas fazes..
// def setParameterContaCorrente  = { param ->
//   switch(param){
//     case {it.mascara.expressao(~/^7912[12].*/).encontrouPadrao()} :
//       return  [abort : true];
//     break ;
//     case {it.mascara.expressao(~/^73212.*/).encontrouPadrao() && it.descricao == "61 - Tribunal de Contas" && it.lote == "Aplic/MT"} :
//       listComp = [] 
//       listComp.add(
//         "posicao" : 1 ,
//         "propriedade" : "Natureza da receita",
//         "valor" : param?.comp[0]?.valor?:"Falha na fase de encerramento"
//       )
//       return ["lote" : "Aplic/MT" ,  "descricao" : "59 - Tribunal de Contas" , "componentes"  : listComp ]
//     break;
//     case {it.mascara.expressao(~/^73211.*/).encontrouPadrao() && it.descricao == "60 - Tribunal de Contas" && it.lote == "Aplic/MT"} :
//       listComp = [] 
//       listComp.add(
//         "posicao" : 1 ,
//         "propriedade" : "Natureza da receita",
//         "valor" : param?.comp[0]?.valor?:"Falha na fase de encerramento"
//       )
//       return ["lote" : "Aplic/MT" ,  "descricao" : "58 - Tribunal de Contas" , "componentes"  : listComp ]
//     break; 
//   }
// }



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
        dadosConta << [idConta: conta.id, mascara: conta.mascara, mascaraFormatada: conta.mascaraFormatada, mascaraReduzida: conta.mascaraFormatadaReduzida.replace('.','')]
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
fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrente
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
            mascaraReduzida : (i == 1 ) ? dadosConta[0]?.mascaraFormatada.replaceAll(/\./,'') : roteiro[0]?.mascaraReduzida.replaceAll(/\./,''),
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

fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrente
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual)" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara asc");
for(fonte in fonteBalancete){
    if(mapProblemas[fonte.conta.id]) continue ; // eliminando as contas que possuem saldo zero..
    def idContaEncerrada = fonte.conta.id
    def mapContaCorrente = [:] // mapa dos contas correntes
    for(cc in fonte.contasCorrentes) { 
        // def idConfiguracao = null 
        // if(cc.contaCorrente.descricao in ['62 - Tribunal de Contas']) continue ; // a conta 85326 tem esse conta corrente, mais as contas que estamos passando saldo não tem, tem apenas o conta corrente 7-Celula da Despesa (SICONFI)
        // if(cc.contaCorrente.lote == "Aplic/MT" && cc.contaCorrente.descricao in ["32 - Tribunal de Contas","24 - Tribunal de Contas"]){
        //     idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: "25 - Tribunal de Contas"]]?.idConfiguracao ?: null // buscando a configuração do conta corrente
        // }else{
        //     idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null // buscando a configuração do conta corrente
        // }
        // def componentes = []
        // for (comp in cc.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
        //     componentes << [
        //         codigo: newMapConfigComponente[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao, componente: comp.propriedade]]?.idComponente ?: null,
        //         valor : comp.valor
        //     ]
        // }
        if(cc.saldoAtual.abs() == 0.00) continue;  // se o conta corrente for zero não gera
        roteiro = roterioContabil(fonte.conta.mascara)
        tipoLancto = ((cc.saldoAtual > 0) ? "C" : "D")
        for( insert in newMapLancto[codigoLancamento]?.contasEncerradas[idContaEncerrada].lancamentoItem){
            idConta = fonte.conta.id
            contentAccount = null
            switch (fonte.conta.mascara) {
                case { it.expressao(~/^6221307.*/).encontrouPadrao() == true }:
                    idConta = mapContraPartidas["5327000000000000000"].dadosConta[0].idConta
                    contentAccount = mapContraPartidas["5327000000000000000"].dadosConta[0]
                    break;
                case { it.expressao(~/^6221306.*/).encontrouPadrao() == true }:
                    idConta = mapContraPartidas["5317000000000000000"].dadosConta[0].idConta
                    contentAccount = mapContraPartidas["5317000000000000000"].dadosConta[0]
                    break;
                case { it.expressao(~/^6221305.*/).encontrouPadrao() == true }:
                    idConta = mapContraPartidas["5317000000000000000"].dadosConta[0].idConta
                    contentAccount = mapContraPartidas["5317000000000000000"].dadosConta[0]
                    break;
                case {it.expressao(~/^85327.*/).encontrouPadrao() == true} :
                    idConta = mapContraPartidas["8534400000000000000"].dadosConta[0].idConta
                    contentAccount = mapContraPartidas["8534400000000000000"].dadosConta[0]
                    break;
                case {it.expressao(~/^85326.*|^85325.*/).encontrouPadrao() == true} :
                    idConta = mapContraPartidas["8533700000000000000"].dadosConta[0].idConta
                    contentAccount = mapContraPartidas["8533700000000000000"].dadosConta[0]
                    break;
            }
            tipoLancto = (insert.codigoConta == idConta) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto)
            isAbort = true
            configLanctoCC = setParameterContaCorrente(
                mascara : insert.mascara.replace('.',''),
                lote: cc.contaCorrente.lote,
                descricao: cc.contaCorrente.descricao,
                comp : cc.contaCorrente.componentes
            )
            

            if(insert.mascaraReduzida){
                for(i = insert.mascaraReduzida.length() ; i >= 1  ; i--){
                    def key = insert.mascaraReduzida.take(i)
                    if(newMapRelacContaCorrente[key] && 
                        newMapRelacContaCorrente[key].findAll{ 
                            it.lote == configLanctoCC.lote &&  
                            it.descricao == configLanctoCC.descricao
                        }.size() > 0){
                        isAbort = false
                        break;
                    }else{
                    continue
                    }
                }
            }
            if(isAbort){ 
                imprimir "[AVISO] A conta ${insert.mascara.replace('.','')} não possui vínculo com o conta correntes ${configLanctoCC.descricao} (${configLanctoCC.lote}).";
                // imprimir "Conta : ${JSON.escrever(contentAccount)} | ${JSON.escrever(configLanctoCC)}"
                // imprimir "====================="
                continue ; 
            }
            def idConfiguracao = newMapConfig[[lote: configLanctoCC.lote, descricao: configLanctoCC.descricao]]?.idConfiguracao ?: null // buscando a configuração do conta corrente
            def componentes = configLanctoCC.componentes.sort { it.posicao }.collect{ cpnt -> 
                [
                    codigo: newMapConfigComponente[[lote: configLanctoCC.lote, descricao: configLanctoCC.descricao, componente: cpnt.propriedade]]?.idComponente ?: null,
                    valor : cpnt.valor
                ]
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
            imprimir "item : ${item}"
            arrLancamentoItens << [
                mascara         : item.mascara.replaceAll(/\./,''),
                codigoItem      : item.codigoItem,
                codigoLancto    : item.codigoLancto,
                tipo            : item.tipo,
                valor           : Numeros.arredonda(item.valor, 2),
                par             : item.par,
                codigoConta     : item.codigoConta
            ]
        }
    }
    arrLancamentoItens = arrLancamentoItens.sort{it.mascara}.collect{it}
    imprimir JSON.escrever(arrLancamentoItens)
    for(ii=0;ii<=arrLancamentoItens.size()-1;ii++){
        arrLancamentoItens[ii].remove('mascara')
    }
    imprimir JSON.escrever(arrLancamentoItens)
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

JSON.escrever(ARRAY_JSON)

arqJSON = Arquivo.novo('Metadados.json','txt')
arqJSON.escrever(JSON.escrever(ARRAY_JSON))
Resultado.arquivo(arqJSON)