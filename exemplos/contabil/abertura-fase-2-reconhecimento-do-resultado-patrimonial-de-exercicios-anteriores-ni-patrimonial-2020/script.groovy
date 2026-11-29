// importação dos componentes que serão utilizados para geração das fases e arquivos..
JSONutil = importar 'bth.contabil.utilitarios.escrever.json'
EncerramentoUtil = importar 'bth.contabil.utilitarios.encerramento.inicio'
ArquivoUtil =  importar 'bth.contabil.encerramentoinicio.gerar.arquivo'

def entidade = parametros.entidade.valor
def exercicio = parametros.exercicio.valor
def protocolo = contextoExecucao.idProtocolo
def idFase = parametros.idFase.valor
def dataInicial = Datas.data(exercicio,1,1).formatar('yyyy-MM-dd');
def dataFinal = Datas.data(exercicio,1,1).formatar('yyyy-MM-dd');
def idPlanoContas = EncerramentoUtil.getPlanoContas(entidade,exercicio)
def newMapLancto = [:]

def mapContraPartidas = [:] // mapa que irá armazenar os dados das contas que receberão saldo (id,mascara,descrição..)
def final codigoLancamento = 1
def final mascarasEncerradas = ["2371101","2371103","2371201","2371203","2371301","2371303","2371401","2371403","2371501","2371503","2372101","2372103","2372201","2372203","2372301","2372303","2372401","2372403","2372501","2372503","2372104","2372204","2372304","2372404","2372504"] // declarando uma constante com as mascaras reduzidas que serão encerradas..
def final mascaraContraPartidaAnalitica = ["2371102000000000000","2371202000000000000","2371302000000000000","2371402000000000000","2371502000000000000","2372102000000000000","2372202000000000000","2372302000000000000","2372402000000000000","2372502000000000000","2372105000000000000","2372205000000000000","2372305000000000000","2372405000000000000","2372505000000000000"] // constante onde fica mascaras que receberão o saldo das contas encerradas...
def final historicoLancamento = "Início de exercício: reconhecimento do resultado patrimonial de exercícios anteriores."

// CONFIGURAÇÃO DA FASE DE ENCERRAMENTO
imprimir "Entidade : ".concat(String.valueOf(entidade)) // subtituir pelo parametro entidade
imprimir "Exercício : ".concat(String.valueOf(exercicio)) // subtituir pelo parametro exercicio
imprimir "idPlanoContas : ".concat(String.valueOf(idPlanoContas))

// DADOS DO LANCAMENTO
newMapLancto[codigoLancamento] = [
        codigoLancamento : codigoLancamento ,
        historico : historicoLancamento
]

// função que recebe o roteiro contabil do encerramento a ser feito...
def roterioContabil = { roteiro ->
    mascRetorno = ""
    switch(roteiro) {
        case {it.expressao(~/^2371101|^2371103/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2371102000000000000"].dadosConta ; break ;
        case {it.expressao(~/^2371201|^2371203/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2371202000000000000"].dadosConta ; break ;
        case {it.expressao(~/^2371301|^2371303/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2371302000000000000"].dadosConta ; break ;
        case {it.expressao(~/^2371401|^2371403/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2371402000000000000"].dadosConta ; break ;
        case {it.expressao(~/^2371501|^2371503/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2371502000000000000"].dadosConta ; break ;
        case {it.expressao(~/^2372101|^2372103/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2372102000000000000"].dadosConta ; break ;
        case {it.expressao(~/^2372201|^2372203/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2372202000000000000"].dadosConta ; break ;
        case {it.expressao(~/^2372301|^2372303/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2372302000000000000"].dadosConta ; break ;
        case {it.expressao(~/^2372401|^2372403/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2372402000000000000"].dadosConta ; break ;
        case {it.expressao(~/^2372501|^2372503/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2372502000000000000"].dadosConta ; break ;
        case {it.expressao(~/^2372104/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2372105000000000000"].dadosConta ; break ;
        case {it.expressao(~/^2372204/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2372205000000000000"].dadosConta ; break ;
        case {it.expressao(~/^2372304/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2372305000000000000"].dadosConta ; break ;
        case {it.expressao(~/^2372404/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2372405000000000000"].dadosConta ; break ;
        case {it.expressao(~/^2372504/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2372505000000000000"].dadosConta ; break ;
        default: "" ;
    }
//    imprimir "$roteiro  >> ".concat(String.valueOf(mascRetorno[0]))
    return mascRetorno
}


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
}else {
    if (mascarasEncerradas.size() > 0) {
        def criterioConta = "configuracao.id = $idPlanoContas and tipo = 'ANALITICO'"
        criterioConta += " and ("
        isBoolean = false
        for (i = 0; i < mascarasEncerradas.size(); i++) {
            criterioConta += "mascara like '${mascarasEncerradas[i]}%'"
            if (i != (mascarasEncerradas.size() - 1)) {
                criterioConta += " or "
            }
        }
        criterioConta += ")"
        def fonteConta = Dados.contabilidade.v1.contaContabil
        fonteConta = fonteConta.busca(campos: "mascara,id,mascaraFormatada", criterio: criterioConta)
        for (conta in fonteConta) {
            dadosConta = []
            dadosConta << [idConta: conta.id, mascara: conta.mascara, mascaraFormatada: conta.mascaraFormatada]
            mapContraPartidas[conta.mascara] = [dadosConta: dadosConta]
        }
    }
}

def fonteBalancete = Dados.contabilidade.v1.balanceteDinamico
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
//imprimir criterioFonte

fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel), saldoAtual" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara asc");
def countPar = 0
def countItem = 0
def newMapItens = [:]
for(fonte in fonteBalancete){
//    countPar++
//    countItem++
//    countDe = countItem
//    countItem++
//    countPara = countItem
    if( fonte.saldoAtual == 0.00) continue ;
    def roteiro = roterioContabil(fonte.conta.mascara)
    def itens = []
    isMultiploRoteiro = roteiro.size() > 1 ? true : false
    if(isMultiploRoteiro){ // em um roteiro normal temos sempre um par de laçamento sendo feito, porem existem cenários em que podemos ter mais de um duas contas fazendo parte do mesmo 'par' do lançamento
        itens = []
        countPar++ // incrementando o par do lançamento
        tipoLancto =  ((fonte.saldoAtual > 0) ? "C" : "D")
        // fazendo o lancamento de encerramento da conta que realmente deve ser encerrada
        countItem++
        itens << [
            codigoLancto   : codigoLancamento,
            codigoItem     : countItem,
            par            : countPar,
            codigoConta    : fonte.conta.id,
            mascara        : fonte.conta.mascaraFormatada,
            tipo           : tipoLancto,
            valor          : BigDecimal.valueOf(fonte.saldoAtual.abs()),
            lanctoItemContaCorrente : [:]
        ]
        // agora vamos fazer um laço de repetição para o multiplo roteiro contabil conforme já foi configurado na
        for(i in 0..(roteiro.size()-1)){
            countItem++
            itens << [
                    codigoLancto   : codigoLancamento,
                    codigoItem     : countItem,
                    par            : countPar,
                    codigoConta    : roteiro[i]?.idConta ,
                    mascara        : roteiro[i]?.mascaraFormatada,
                    tipo           : (roteiro[i]?.saldoInvertido == true) ? EncerramentoUtil.inverteTipoLancto(tipoLancto) : tipoLancto,
                    valor          : BigDecimal.valueOf(fonte.saldoAtual.abs()),
                    lanctoItemContaCorrente : [:]
            ]
        }
    }else{ // em um roteiro normal temos sempre um par de laçamento sendo feito
        itens = []
        countPar++ // incrementando o par do lançamento
        for(i in 1..2) {
            countItem++ // incrementando o item do lançamento
            tipoLancto =  ((fonte.saldoAtual > 0) ? "C" : "D")
            itens << [
                codigoLancto   : codigoLancamento,
                codigoItem     : countItem,
                par            : countPar,
                codigoConta    : (i == 1) ? fonte.conta.id : roteiro[0]?.idConta ,
                mascara        : (i == 1 ) ? fonte.conta.mascaraFormatada : roteiro[0]?.mascaraFormatada,
                tipo           : (i == 1) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto),
                valor          : BigDecimal.valueOf(fonte.saldoAtual.abs()),
                lanctoItemContaCorrente : [:]
            ]
        }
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
        contasAbertura : newMapItens
]


//// buscando as configurações dos contas correntes
def newMapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade,exercicio)
def newMapConfig = EncerramentoUtil.getConfigContaCorrente(entidade,exercicio)

fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrente
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual)" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara asc");
def countContaCorrente = 0
for(fonte in fonteBalancete){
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
        //sempre teremos dois pares para esta fase, por isso vamos trabalhar com o indice do par para saber o momento de inverter o saldo.
//        inverter = 0
        for( insert in newMapLancto[codigoLancamento]?.contasAbertura[idContaEncerrada].lancamentoItem){
//            inverter++ // inverter tipo lancameto 1 = Saldo normal do lancamento / 2 = inverter o saldo
            if(isMultiploRoteiro){
                tipoLancto = (insert.codigoConta == fonte.conta.id) ? tipoLancto : ((roteiro.find{it.idConta == insert.codigoConta}.saldoInvertido == true) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto))
            }else{
                tipoLancto = (insert.codigoConta == fonte.conta.id) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto)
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
    // a cada interação de 1000 registro retorno um arquivo para dentro do zip
    Resultado.arquivo(arqLancto.arquivo)
}


// escrevendo arquivo de itens do lancamento
def arrLancamentoItens = [] // variavel que irá armazenar os registros todos de itens para lancamento a serem gerados.
// interação dentro do map para armazenar os itens que farão parte do meu arquivo
for(lancamento in newMapLancto) {
    for (lanctoItem in lancamento.value.contasAbertura) {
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
    arqItem = ArquivoUtil.arquivoItem(ArquivoUtil.itensArquivoNome(),count) // criando o arquivo de lancamento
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
    for (lanctoItem in lancamento.value.contasAbertura) {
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