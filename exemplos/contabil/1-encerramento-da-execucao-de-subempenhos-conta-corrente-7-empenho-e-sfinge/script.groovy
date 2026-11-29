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

def mapContraPartidas = [:] // mapa que irá armazenar os dados das contas que receberão saldo (id,mascara,descrição..)
def final mascarasEncerradas = ["6221303","6221302","6221301"] // declarando uma constante com as mascaras reduzidas que serão encerradas..
def final mascaraContraPartidaAnalitica = ["6221307000000000000","6221306000000000000","6221305000000000000"] // constante onde fica mascaras que receberão o saldo das contas encerradas...
def final historicoLancamento = "Encerramento de exercício: Encerramento da Execução de Subempenhos."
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

def countItem = 0
def countContaCorrente = 0
def newMapItens = [:]
criterioFonteBal = criterioFonte.concat(" and conta.tipo = 'A' and identificacao.tipo != 'E' and lote = 'e-Sfinge' and descricaoContaCorrente  = '7-Empenho' and componentes.propriedade = 'Núm. subempenho' and componentes.valor != '0'")
fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrente
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual)" , criterio : criterioFonteBal, parametros : param , ordenacao : "conta.mascara desc");
for(fonte in fonteBalancete){
    def idContaEncerrada = fonte.conta.id
    def mapContaCorrente = [:] // mapa dos contas correntes
    if(!newMapItens[fonte.conta.id]) {
        countItem++
        lanctoItens = []
        lanctoItens << [
                codigoLancto           : 1,
                codigoItem             : countItem,
                par                    : 0,
                codigoConta            : fonte.conta.id,
                mascara                : fonte.conta.mascaraFormatada,
                tipo                   : "C",
                valor                  : 0.00,
                lanctoItemContaCorrente: [:]
        ]
        newMapItens[fonte.conta.id] = [lancamentoItem: lanctoItens]
    }
    for(cc in fonte.contasCorrentes.findAll{it -> BigDecimal.valueOf(it.saldoAtual) > 0.00}) {
        def lanctoContacorrente = ""
        if(BigDecimal.valueOf(cc.saldoAtual).abs() <= 0.00) continue // se o conta corrente for zero não gera
        def idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null // buscando a configuração do conta corrente
        def componentes = []
        isNull = false
        for (comp in cc.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
            /*if (comp.posicao == 4) {
                if (comp.valor == " " || comp.valor == "" || comp.valor == null) {
                    isNull = true;
                }
            }*/
            componentes << [
                    codigo: newMapConfigComponente[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao, componente: comp.propriedade]]?.idComponente ?: null,
                    valor : comp.valor
            ]
        }
        if(isNull) continue;
        //tipoLancto = ((cc.saldoAtual > 0) ? "C" : "D")
        tipoLancto = "C"
        lanctoContacorrente = newMapItens[idContaEncerrada].lancamentoItem[0]
        if (lanctoContacorrente.lanctoItemContaCorrente[idConfiguracao]){
            countContaCorrente++
            list = lanctoContacorrente.lanctoItemContaCorrente[idConfiguracao].contaCorrente
            list << [
                    codigo        : countContaCorrente,
                    idConfiguracao: idConfiguracao,
                    tipo          : tipoLancto,
                    valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                    componentes   : componentes
            ]
            lanctoContacorrente.lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
        }else{
            countContaCorrente++
            list = []
            list << [
                    codigo        : countContaCorrente,
                    idConfiguracao: idConfiguracao,
                    tipo          : tipoLancto,
                    valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                    componentes   : componentes
            ]
            lanctoContacorrente.lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
        }
    }
}
// atualiza saldo do lancamento para as contas
for(map in newMapItens){
    for(twoMap in map.value.lancamentoItem[0].lanctoItemContaCorrente){
        map.value.lancamentoItem[0]['valor'] = twoMap.value.contaCorrente.valor.sum()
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
for(lancamento in newMapItens) {
    for (lanctoItem in lancamento.value.lancamentoItem) {
        if(Numeros.arredonda(lanctoItem.valor, 2) == 0.00) continue ; 
        arrLancamentoItens << [
                codigoItem  : lanctoItem.codigoItem,
                codigoLancto: lanctoItem.codigoLancto,
                tipo        : lanctoItem.tipo,
                valor       : Numeros.arredonda(lanctoItem.valor, 2),
                par         : lanctoItem.par,
                codigoConta : lanctoItem.codigoConta
        ]
    }
}
def arrContaCorrente = []
for(lancamento in newMapItens) {
    for (lanctoItem in lancamento.value.lancamentoItem) {
        for(contasCorrentes in lanctoItem.lanctoItemContaCorrente){
            for(it in contasCorrentes.value.contaCorrente){
                arrContaCorrente << [
                            codigo : it.codigo,
                            codigoItem : lanctoItem.codigoItem,
                            codigoLancto: lanctoItem.codigoLancto,
                            idConfiguracao: contasCorrentes.key,
                            tipo : it.tipo,
                            valor : it.valor ,
                            componentes : it.componentes,
                    ]
            }
        }
    }
}



// TODO : Segunda etapa dos lancamentos
newMapItens = [:]
criterioFonteBal = criterioFonte.concat(" and conta.tipo = 'A' and identificacao.tipo != 'E' and lote = 'e-Sfinge' and descricaoContaCorrente  = '7-Empenho' and componentes.propriedade = 'Núm. subempenho' and componentes.valor != '0'")
fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrente
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual)" , criterio : criterioFonteBal, parametros : param , ordenacao : "conta.mascara desc");
for(fonte in fonteBalancete){
    def idContaEncerrada = fonte.conta.id
    def mapContaCorrente = [:] // mapa dos contas correntes
    if(!newMapItens[fonte.conta.id]) {
        countItem++
        lanctoItens = []
        lanctoItens << [
                codigoLancto           : 1,
                codigoItem             : countItem,
                par                    : 0,
                codigoConta            : fonte.conta.id,
                mascara                : fonte.conta.mascaraFormatada,
                tipo                   : "D",
                valor                  : 0.00,
                lanctoItemContaCorrente: [:]
        ]
        newMapItens[fonte.conta.id] = [lancamentoItem: lanctoItens]
    }
    
    listAnteriores = fonte.contasCorrentes.findAll{it -> BigDecimal.valueOf(it.saldoAtual) < 0.00}
    listAnteriores = listAnteriores.contaCorrente.componentes
    for(cc in fonte.contasCorrentes.findAll{it -> BigDecimal.valueOf(it.saldoAtual) > 0.00}) {
        def lanctoContacorrente = ""
        if(BigDecimal.valueOf(cc.saldoAtual).abs() <= 0.00) continue // se o conta corrente for zero não gera
        def idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null // buscando a configuração do conta corrente
        def componentes = []
        for (comp in cc.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
           vl = comp.valor
            if (comp.posicao == 4) {
                vl = "0"
                for(l in listAnteriores){
                    if(l[2].valor != cc.contaCorrente.componentes[2].valor) continue;
                    vl = (l[3].valor == null) ? "" : "0"
                    break
                }
            }
            componentes << [
                    codigo: newMapConfigComponente[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao, componente: comp.propriedade]]?.idComponente ?: null,
                    valor : vl
            ]
        }
        tipoLancto = "D"
        lanctoContacorrente = newMapItens[idContaEncerrada].lancamentoItem[0]
        if (lanctoContacorrente.lanctoItemContaCorrente[idConfiguracao]){
            countContaCorrente++
            list = lanctoContacorrente.lanctoItemContaCorrente[idConfiguracao].contaCorrente
            list << [
                    codigo        : countContaCorrente,
                    idConfiguracao: idConfiguracao,
                    tipo          : tipoLancto,
                    valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                    componentes   : componentes
            ]
            lanctoContacorrente.lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
        }else{
            countContaCorrente++
            list = []
            list << [
                    codigo        : countContaCorrente,
                    idConfiguracao: idConfiguracao,
                    tipo          : tipoLancto,
                    valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                    componentes   : componentes
            ]
            lanctoContacorrente.lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
        }
    }
}
// atualiza saldo do lancamento para as contas
for(map in newMapItens){
    for(twoMap in map.value.lancamentoItem[0].lanctoItemContaCorrente){
        map.value.lancamentoItem[0]['valor'] = twoMap.value.contaCorrente.valor.sum()
    }
}


// escrevendo arquivo de itens do lancamento
for(lancamento in newMapItens) {
    for (lanctoItem in lancamento.value.lancamentoItem) {
        if(Numeros.arredonda(lanctoItem.valor, 2) == 0.00) continue ; 
        arrLancamentoItens << [
                codigoItem  : lanctoItem.codigoItem,
                codigoLancto: lanctoItem.codigoLancto,
                tipo        : lanctoItem.tipo,
                valor       : Numeros.arredonda(lanctoItem.valor, 2),
                par         : lanctoItem.par,
                codigoConta : lanctoItem.codigoConta
        ]
    }
}

//escrevendo arquivo de contas correntes
for(lancamento in newMapItens) {
    for (lanctoItem in lancamento.value.lancamentoItem) {
        for(contasCorrentes in lanctoItem.lanctoItemContaCorrente){
            for(it in contasCorrentes.value.contaCorrente){
                arrContaCorrente << [
                        codigo : it.codigo,
                        codigoItem : lanctoItem.codigoItem,
                        codigoLancto: lanctoItem.codigoLancto,
                        idConfiguracao: contasCorrentes.key,
                        tipo : it.tipo,
                        valor : it.valor ,
                        componentes : it.componentes,
                ]
            }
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