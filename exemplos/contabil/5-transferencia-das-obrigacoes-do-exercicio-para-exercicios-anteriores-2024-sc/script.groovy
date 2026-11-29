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
idPlanoContas = EncerramentoUtil.getPlanoContas(entidade,exercicio)
// TODO :( voltar e fazer ) No caso do encerramento dos contas correntes das contas contábeis 8912103 e 8912106, os contas correntes não devem ser lançados na conta contábil destino '7912100000000000000'.

def mapContraPartidas = [:] // mapa que irá armazenar os dados das contas que receberão saldo (id,mascara,descrição..)
def final mascarasEncerradas = ["211110101","211110105","211110301","2112101","211210301","2113101","213110201","213110401","218910102","218910501"] // declarando uma constante com as mascaras reduzidas que serão encerradas..
mascarasEncerradas += ["222510101","222510201","222510301","222510401","222530101","222530201","222530301","222530401","222540101","222540201","222540301","222540401","222610101","222610201","222610301","222610401"]
def final mascaraContraPartidaAnalitica = ["2111102010100000000","2111102020000000000","2111103040000000000","2112102000000000000","2112103040000000000","2113102000000000000","2131102040000000000","2131104040000000000","2189101030000000000","2189105020000000000"] // constante onde fica mascaras que receberão o saldo das contas encerradas...
mascaraContraPartidaAnalitica += ["2225101020000000000","2225102020000000000","2225103020000000000","2225104020000000000","2225301020000000000","2225302020000000000","2225303020000000000","2225304020000000000","2225401020000000000","2225402020000000000","2225403020000000000","2225404020000000000","2226101020000000000","2226102020000000000","2226103020000000000","2226104020000000000"] // constante onde fica mascaras que receberão o saldo das contas encerradas...
def final historicoLancamento = "Início de exercício: Transfêrencia das contas de obrigações de exercícios anteriores."
def newMapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade,exercicio)
def newMapConfig = EncerramentoUtil.getConfigContaCorrente(entidade,exercicio)
def newMapRelacContaCorrente = EncerramentoUtil.getContasRelacContaCorrente([idPlanoContas : idPlanoContas , entidade :entidade , exercicio: exercicio])

// função que recebe o roteiro contabil do encerramento a ser feito...
def roterioContabil = { roteiro ->
    mascRetorno = ""
    switch(roteiro) {
        case {it.expressao(~/^211110101.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2111102010100000000"].dadosConta ; break ;
        case {it.expressao(~/^211110105.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2111102020000000000"].dadosConta ; break ;
        case {it.expressao(~/^211110301.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2111103040000000000"].dadosConta ; break ;
        case {it.expressao(~/^2112101.*/).encontrouPadrao()}   : mascRetorno = mapContraPartidas["2112102000000000000"].dadosConta ; break ;
        case {it.expressao(~/^211210301.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2112103040000000000"].dadosConta ; break ;
        case {it.expressao(~/^2113101.*/).encontrouPadrao()}   : mascRetorno = mapContraPartidas["2113102000000000000"].dadosConta ; break ;
        case {it.expressao(~/^213110201.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2131102040000000000"].dadosConta ; break ;
        case {it.expressao(~/^213110401.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2131104040000000000"].dadosConta ; break ;                                                           
        case {it.expressao(~/^218910102.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2189101030000000000"].dadosConta ; break ;
        case {it.expressao(~/^218910501.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2189105020000000000"].dadosConta ; break ;
        // adicionados 2021
        case {it.expressao(~/^222510101.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2225101020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222510201.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2225102020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222510301.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2225103020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222510401.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2225104020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222530101.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2225301020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222530201.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2225302020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222530301.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2225303020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222530401.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2225304020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222540101.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2225401020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222540201.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2225402020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222540301.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2225403020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222540401.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2225404020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222610101.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2226101020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222610201.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2226102020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222610301.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2226103020000000000"].dadosConta ; break ; 
        case {it.expressao(~/^222610401.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2226104020000000000"].dadosConta ; break ; 
        default: "" ;
    }
//    imprimir "$roteiro  >> ".concat(String.valueOf(mascRetorno[0]))
    return mascRetorno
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
        dadosConta << [idConta : conta.id, mascara : conta.mascara , mascaraFormatada : conta.mascaraFormatada, mascaraReduzida: conta.mascaraFormatadaReduzida.replace('.','')]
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

def criterioFonte = "conta.tipo = 'A' and identificacao.tipo = 'I'"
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
        listItens = []
        countItem++ //incrementando o item do lançamento
        listItens << [
                codigoLancto           : 1,
                codigoItem             : countItem,
                par                    : 0,
                codigoConta            : fonte.conta.id,
                mascara                : fonte.conta.mascaraFormatada,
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

// criando os lancamentos das fases
fonteBalancete = Dados.contabilidade.v1.balanceteDinamico
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel), saldoAtual" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara asc");
for(fonte in fonteBalancete){
    if(mapProblemas[fonte.conta.id]) continue ; // checa se existe pelo menos um dos contas correntes possui movimentação, se não possuir passa para a proxima conta
    def roteiro = roterioContabil(fonte.conta.mascara)
    def itens = []
    isMultiploRoteiro = roteiro.size() > 1 ? true : false
    itens = []
    tipoLancto =  ((fonte.saldoAtual > 0) ? "C" : "D")
    for(i in 1..2) {
        countItem++ // incrementando o item do lançamento
        itens << [
                codigoLancto           : 1,
                codigoItem             : countItem,
                par                    : 0,
                codigoConta            : (i == 1) ? fonte.conta.id : roteiro[0]?.idConta,
                mascara                : (i == 1) ? fonte.conta.mascaraFormatada : roteiro[0]?.mascaraFormatada,
                mascaraReduzida        : (i == 1) ? fonte.conta.mascaraReduzida : roteiro[0]?.mascaraReduzida,
                tipo                   : (i == 1) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto),
                valor                  : BigDecimal.valueOf(fonte.saldoAtual.abs()),
                lanctoItemContaCorrente: [:]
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
newMapLancto[codigoLancamento] << [contasEncerradas : newMapItens]


fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrente
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual)" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara asc");
for(fonte in fonteBalancete){
    if(mapProblemas[fonte.conta.id]) continue ; // checa se existe pelo menos um dos contas correntes possui movimentação, se não possuir passa para a proxima conta
    def idContaEncerrada = fonte.conta.id
    def mapContaCorrente = [:] // mapa dos contas correntes
    for(cc in fonte.contasCorrentes) {
        if(cc.saldoAtual.abs() == 0.00){ continue } // se o conta corrente for zero não gera
        def idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null // buscando a configuração do conta corrente
        def componentes = []
        for (comp in cc.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
            componentes << [
                codigo: newMapConfigComponente[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao, componente: comp.propriedade]]?.idComponente ?: null,
                valor : comp.valor
            ]
        }
        tipoLancto = ((cc.saldoAtual > 0) ? "C" : "D")
        roteiro = roterioContabil(fonte.conta.mascara)
        isMultiploRoteiro = roteiro.size() > 1 ? true : false
        for( insert in newMapLancto[codigoLancamento]?.contasEncerradas[idContaEncerrada].lancamentoItem){
            if(isMultiploRoteiro){
                tipoLancto = (insert.codigoConta == fonte.conta.id) ? tipoLancto : ((roteiro.find{it.idConta == insert.codigoConta}.saldoInvertido == true) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto))
            }else{
                tipoLancto = (insert.codigoConta == fonte.conta.id) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto)
            }

            if(insert.mascaraReduzida){

                parameterContaCorrente = ["abort": false]

                for(i = insert.mascaraReduzida.length(); i >= 1; i--) {
                    def key = insert.mascaraReduzida.take(i)
                    // imprimir "key : $key"
                    if(newMapRelacContaCorrente[key] && 
                    newMapRelacContaCorrente[key].findAll{
                            it.lote == cc.contaCorrente.lote &&
                            it.descricao == cc.contaCorrente.descricao
                        }.size() > 0){
                            parameterContaCorrente = ["abort": false]
                            break;
                    }else{
                        parameterContaCorrente = ["abort": true]
                    }
                }

                if((parameterContaCorrente?.abort?:null) == true){
                    imprimir "[AVISO] A conta ${fonte.conta.mascara} não possui vínculo com o conta correntes ${cc.contaCorrente.descricao}(${cc.contaCorrente.lote}). O conteúdo dos componentes, não será transportado: ${cc.contaCorrente.componentes.valor.join("|")}";
                    continue; 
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

// ESCRITA DO ARQUIVO METADADOS.json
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

arqJSON = Arquivo.novo('Metadados.json','txt')
arqJSON.escrever(JSON.escrever(ARRAY_JSON))
Resultado.arquivo(arqJSON)