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

// ultimo dia do mês
// @mes : informa como parâmetro o mês
// @ano : informa como parâmetro o exercicio
// return : retorna a ultima data de determinado mês
def ultimoDiaMes = { mes,ano ->
    mes = Integer.valueOf(String.valueOf(mes))
    ano = Integer.valueOf(String.valueOf(ano))
    if(mes == 12){
        ultimoDia = Datas.data(ano,mes,31)
    }else{
        ultimoDia = (Datas.data(ano,(mes+1),1) - 1.dia)
    }
    return ultimoDia
}

// CONFIGURAÇÃO DA FASE DE ENCERRAMENTO
//imprimir "Entidade : ".concat(String.valueOf(entidade)) // subtituir pelo parametro entidade
//imprimir "Exercício : ".concat(String.valueOf(exercicio)) // subtituir pelo parametro exercicio
//idPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id ="+ entidade + " and exercicio.ano = " + exercicio, campos: "configuracao.id", primeiro : true)?.configuracao?.id?:null
idPlanoContas = EncerramentoUtil.getPlanoContas(entidade,exercicio)

def newLancamento = [:]
def mapContraPartidas = [:] // mapa que irá armazenar os dados das contas que receberão saldo (id,mascara,descrição..)
def final mascarasEncerradas = ["6221303","6221302","6221301"] // declarando uma constante com as mascaras reduzidas que serão encerradas..
def final mascaraContraPartidaAnalitica = ["6221307000000000000","6221306000000000000","6221305000000000000"] // constante onde fica mascaras que receberão o saldo das contas encerradas...
def final historicoLancamento = "Encerramento de exercício: inscrição de restos a pagar do exercício - Parte 1."
// buscando as configurações dos contas correntes
def newMapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade,exercicio)
def newMapConfig = EncerramentoUtil.getConfigContaCorrente(entidade,exercicio)

// função que recebe o roteiro contabil do encerramento a ser feito...
def roterioContabil = { roteiro ->
    mascRetorno = ""
    switch(roteiro) {
        case {it.expressao(~/^6221303/).encontrouPadrao() == true} : mascRetorno = mapContraPartidas["6221307000000000000"].dadosConta ; break;
        case {it.expressao(~/^6221302/).encontrouPadrao() == true} : mascRetorno = mapContraPartidas["6221306000000000000"].dadosConta ; break;
        case {it.expressao(~/^6221301/).encontrouPadrao() == true} : mascRetorno = mapContraPartidas["6221305000000000000"].dadosConta ; break;
        default: "" ;
    }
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
    fonteConta = fonteConta.busca(campos: "mascara,id,mascaraFormatada" , criterio : criterioConta)
    for(conta in fonteConta){
        dadosConta = []
        dadosConta << [idConta : conta.id, mascara : conta.mascara , mascaraFormatada : conta.mascaraFormatada]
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





for(mes in 1..12) {
    dtIni = Datas.data(exercicio,mes,1).formatar('yyyy-MM-dd')
    dtFim = ultimoDiaMes(mes,exercicio).formatar('yyyy-MM-dd')
    // "conta.id  = 528158 and data >= $dtIni and data <= $dtFim"
    criterioFonteConta = criterioFonte.concat(" and data >= $dtIni and data <= $dtFim")
    imprimir criterioFonteConta
    // campos da fonte de dados
    camposBalanceteContaCorrente = "conta(id,mascara,mascaraFormatada,mascaraReduzida,mascaraReduzidaFormatada,descricao,tipo,nivel),"
    camposBalanceteContaCorrente += "contaCorrente(lote,descricao),"
    camposBalanceteContaCorrente += "contaCorrente.componentes(posicao,propriedade,valor),"
    camposBalanceteContaCorrente += "mes,identificacao,valorDebito,valorCredito"
    ordebacaoBalanceteContaCorrente = "conta.mascara asc"

    paramConta = [
            exercicio                : exercicio,
            entidadeId               : entidade,
            configuracaoPlanoContasId: idPlanoContas
    ]

    def fonteBalanceteContaCorrente = Dados.contabilidade.v1.balanceteMensalContaCorrente
    fonteBalanceteContaCorrente = fonteBalanceteContaCorrente.busca(campos: camposBalanceteContaCorrente,
            criterio: criterioFonteConta,
            ordenacao: ordebacaoBalanceteContaCorrente,
            parametros: paramConta)
    for (fonte in fonteBalanceteContaCorrente) {
        // alimenta pela primeira vez o map de lancamento para essa conta
        if (!newLancamento[fonte.conta.id]) {
            newLancamento[fonte.conta.id] = [
                    conta          : fonte.conta,
                    contasCorrentes: [:]
            ]
        }
        def contasCorrentes = [:]
        def contaCorrente = [:]
        def idConfiguracao = newMapConfig[[lote: fonte.contaCorrente.lote, descricao: fonte.contaCorrente.descricao]]?.idConfiguracao ?: null
        if (!idConfiguracao) continue; // configuração de conta corrente não encontrado
        if (newLancamento[fonte.conta.id]) contasCorrentes = newLancamento[fonte.conta.id].contasCorrentes;
        // alimentando o map de contas correntes da conta em questão.
        chave = [
                propriedade: fonte.contaCorrente.componentes.sort { it.posicao }.propriedade,
                valor      : fonte.contaCorrente.componentes.sort { it.posicao }.valor
        ]
        // denifindo os componentes do conta corrente
        def componetes = []
        for (it in fonte.contaCorrente.componentes) {
            componetes << [
                    codigo: newMapConfigComponente[[lote: fonte.contaCorrente.lote, descricao: fonte.contaCorrente.descricao, componente: it.propriedade]]?.idComponente ?: null,
                    valor : it.valor
            ]
        }
        if (contasCorrentes[idConfiguracao]) {
            // caso já exista essa configuração de conta corrente para a conta alimentar
            if (contasCorrentes[idConfiguracao].contaCorrente[chave]) {
                contasCorrentes[idConfiguracao].contaCorrente[chave] << [
                        vlDebito : contasCorrentes[idConfiguracao].contaCorrente[chave].vlDebito + BigDecimal.valueOf(fonte.valorDebito),
                        vlCredito: contasCorrentes[idConfiguracao].contaCorrente[chave].vlCredito + BigDecimal.valueOf(fonte.valorCredito)
                ]
            } else {
                contasCorrentes[idConfiguracao].contaCorrente[chave] = [
                        componentes: componetes,
                        dados      : fonte.contaCorrente.componentes.sort { it.posicao }.valor.join("|"),
                        vlDebito   : BigDecimal.valueOf(fonte.valorDebito),
                        vlCredito  : BigDecimal.valueOf(fonte.valorCredito)
                ]
            }
        } else { // caso já exista essa configuração de conta corrente para a conta alimentar
            if (contaCorrente[chave]) {
                contaCorrente[chave] << [
                        vlDebito : contasCorrentes[idConfiguracao].contaCorrente[chave].vlDebito + BigDecimal.valueOf(fonte.valorDebito),
                        vlCredito: contasCorrentes[idConfiguracao].contaCorrente[chave].vlCredito + BigDecimal.valueOf(fonte.valorCredito)
                ]
            } else {
                contaCorrente[chave] = [
                        componentes: componetes,
                        dados      : fonte.contaCorrente.componentes.sort { it.posicao }.valor.join("|"),
                        vlDebito   : BigDecimal.valueOf(fonte.valorDebito),
                        vlCredito  : BigDecimal.valueOf(fonte.valorCredito)
                ]
                // alimenta o map de contas correntes
                contasCorrentes[idConfiguracao] = [
                        lote         : fonte.contaCorrente.lote,
                        descricao    : fonte.contaCorrente.descricao,
                        contaCorrente: contaCorrente
                ]
            }
        }
    }
}

// atualiza saldo dos contas correntes
for(lanc in newLancamento){
    for(contasCorrentes in lanc.value.contasCorrentes){
        for(cc in contasCorrentes.value.contaCorrente){
            // atualiza o saldo do conta corrente
            newLancamento[lanc.key].contasCorrentes[contasCorrentes.key].contaCorrente[cc.key] << [
                        saldo : (cc.value.vlDebito - cc.value.vlCredito)
            ]
        }
    }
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


bContasEncerradas = newMapLancto[codigoLancamento].contasEncerradas
for(aLanc in newLancamento){
    if(bContasEncerradas[aLanc.key]){
        i = 0
        for(it in bContasEncerradas[aLanc.key].lancamentoItem){
            bMapCorrente = bContasEncerradas[aLanc.key].lancamentoItem[i].lanctoItemContaCorrente
            for(aCorrentes in aLanc.value.contasCorrentes){
                if(!bMapCorrente[aCorrentes.key]){ // caso não tenha a configuração criada, vamos criar
                    bMapCorrente[aCorrentes.key] = [ contaCorrente : [] ]
                }
                for(aComponente in aCorrentes.value.contaCorrente){
                    if(BigDecimal.valueOf(aComponente.value.saldo) == 0.00) continue ;
                    countContaCorrente++
                    tipoLancto = (BigDecimal.valueOf(aComponente.value.saldo) > 0.00) ? "C" : "D"
                    def list = bMapCorrente[aCorrentes.key].contaCorrente
                    list << [
                        codigo        : countContaCorrente,
                        idConfiguracao: aCorrentes.key,
                        tipo          : (i == 0) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto),
                        valor         : BigDecimal.valueOf(aComponente.value.saldo.abs()),
                        componentes   : aComponente.value.componentes
                    ]
                    bMapCorrente[aCorrentes.key] = [ contaCorrente : list ]
                }
            }
            i++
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

// se a quantidade de arquivos itens for igual a zero, quer dizer que o lancamento não possui contas para lançar, com isso o metadado tem que vir vazio.
if(countArqItens > 0){
    Resultado.arquivo(arqLancto.arquivo)
}else{
    countArqLancto = 0
    metadados = []
}

def JSONENVIO = ""
JSONENVIO = JSONutil.iniciaJSON()
    JSONENVIO = JSONutil.atributo("versao" , JSONENVIO)
    JSONENVIO = JSONutil.atributoInteiro(1,JSONENVIO)
    JSONENVIO = JSONutil.separador(JSONENVIO)
    JSONENVIO = JSONutil.lista("arquivos",JSONENVIO)
        isSeparador = false
        for(i in metadados){
            if(isSeparador){ JSONENVIO = JSONutil.separador(JSONENVIO)}
            isSeparador = true
            JSONENVIO = JSONutil.iniciaAtributoLista(JSONENVIO)
            JSONENVIO = JSONutil.atributo("arquivo" , JSONENVIO)
            JSONENVIO = JSONutil.atributoTexto( i.arquivo , JSONENVIO)
            JSONENVIO = JSONutil.separador(JSONENVIO)
            JSONENVIO = JSONutil.atributo("tipo" , JSONENVIO)
            JSONENVIO = JSONutil.atributoTexto( i.tipo , JSONENVIO)
            JSONENVIO = JSONutil.finalizaAtributoLista(JSONENVIO)
        }
    JSONENVIO = JSONutil.finalizaLista(JSONENVIO)
    JSONENVIO = JSONutil.separador(JSONENVIO)
    JSONENVIO = JSONutil.atributo("quantidadeArquivos" , JSONENVIO)
    JSONENVIO = JSONutil.atributoInteiro((countArqContaCorrente + countArqItens + countArqLancto),JSONENVIO)
    JSONENVIO = JSONutil.separador(JSONENVIO)
    JSONENVIO = JSONutil.atributo("quantidadeArquivosLancamentos" , JSONENVIO)
    JSONENVIO = JSONutil.atributoInteiro(countArqLancto,JSONENVIO)
    JSONENVIO = JSONutil.separador(JSONENVIO)
    JSONENVIO = JSONutil.atributo("quantidadeArquivosItens" , JSONENVIO)
    JSONENVIO = JSONutil.atributoInteiro(countArqItens,JSONENVIO)
    JSONENVIO = JSONutil.separador(JSONENVIO)
    JSONENVIO = JSONutil.atributo("quantidadeArquivosContasCorrentes" , JSONENVIO)
    JSONENVIO = JSONutil.atributoInteiro(countArqContaCorrente,JSONENVIO)
    JSONENVIO = JSONutil.separador(JSONENVIO)
    JSONENVIO = JSONutil.atributo("exercicio" , JSONENVIO)
    JSONENVIO = JSONutil.atributoInteiro(exercicio,JSONENVIO)
    JSONENVIO = JSONutil.separador(JSONENVIO)
    JSONENVIO = JSONutil.atributo("configuracaoPlanoContas" , JSONENVIO)
    JSONENVIO = JSONutil.atributoInteiro(idPlanoContas,JSONENVIO)
    JSONENVIO = JSONutil.separador(JSONENVIO)
    JSONENVIO = JSONutil.atributo("fase" , JSONENVIO)
    JSONENVIO = JSONutil.atributoInteiro(idFase,JSONENVIO)
    JSONENVIO = JSONutil.separador(JSONENVIO)
    JSONENVIO = JSONutil.atributo("protocolo" , JSONENVIO)
    JSONENVIO = JSONutil.atributoTexto(protocolo,JSONENVIO)
JSONENVIO = JSONutil.finalizaJSON(JSONENVIO)

arqJSON = Arquivo.novo('Metadados.json','txt')
arqJSON.escrever(JSONENVIO)
Resultado.arquivo(arqJSON)