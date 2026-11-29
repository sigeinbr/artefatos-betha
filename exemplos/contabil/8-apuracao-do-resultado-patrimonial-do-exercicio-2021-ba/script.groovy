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
  criterioFonte += "configuracao.entidade.id = $param.entidade and "
  criterioFonte += "configuracao.condicaoScriptId is null"
  dadosConfiguracao = Dados.contabilidade.v1.configuracaoContaCorrenteMascarasContas.busca(campos: "configuracao(lote,descricao), mascaraReduzida", 
                                                                                           criterio: criterioFonte)
  for (dado in dadosConfiguracao) {
    mascaras << [ mascaraReduzida : dado.mascaraReduzida, lote : dado.configuracao.lote, descricao: dado.configuracao.descricao ]
  }
  return mascaras.groupBy { it -> it.mascaraReduzida }
}

// CONFIGURAÇÃO DA FASE DE ENCERRAMENTO
idPlanoContas = EncerramentoUtil.getPlanoContas(entidade,exercicio)
def newMapRelacContaCorrente = contasRelacContaCorrente([idPlanoContas : idPlanoContas , entidade :entidade , exercicio: exercicio])

def mapContraPartidas = [:] // mapa que irá armazenar os dados das contas que receberão saldo (id,mascara,descrição..)
def final mascarasEncerradas = ["3???1","4???1","3???2","4???2","3???3","4???3","3???4","4???4","3???5","4???5"] // declarando uma constante com as mascaras reduzidas que serão encerradas..
def final mascaraContraPartidaAnalitica = [
    "2371101000000000000000000",
    "2371201000000000000000000",
    "2371301000000000000000000",
    "2371401000000000000000000",
    "2371501000000000000000000"
    ] // constante onde fica mascaras que receberão o saldo das contas encerradas...
def final historicoLancamento = "Encerramento de exercício: apuração do resultado patrimonial do exercício."
def newMapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade,exercicio)
def newMapConfig = EncerramentoUtil.getConfigContaCorrente(entidade,exercicio)

// função que recebe o roteiro contabil do encerramento a ser feito...
def roterioContabil = { roteiro ->
    mascRetorno = ""
    switch(roteiro) {
        case {it.expressao(~/^[34]...1.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2371101000000000000000000"].dadosConta ; break ;
        case {it.expressao(~/^[34]...2.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2371201000000000000000000"].dadosConta ; break ;
        case {it.expressao(~/^[34]...3.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2371301000000000000000000"].dadosConta ; break ;
        case {it.expressao(~/^[34]...4.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2371401000000000000000000"].dadosConta ; break ;
        case {it.expressao(~/^[34]...5.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["2371501000000000000000000"].dadosConta ; break ;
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

// criterioFonte = "conta.tipo = 'A' and conta.id in (3344637)"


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
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual)" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara desc");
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
// verificando contas com saldo zero, e que não possuem conta corrente.
for(map in mapSaldoConta){
    if(BigDecimal.valueOf(map.value.saldo) == BigDecimal.valueOf(0.00)){
        if(!mapProblemas[map.key]){
            mapProblemas[map.key] = [info : "Conta com saldo ZERO, sem conta corrente."]
        }
    }else{
        continue ;
    }
}


fonteBalancete = Dados.contabilidade.v1.balanceteDinamico
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel), saldoAtual" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara asc");
for(fonte in fonteBalancete){
    if(mapProblemas[fonte.conta.id]) continue ; // checa se existe pelo menos um dos contas correntes possui movimentação, se não possuir passa para a proxima conta
    def roteiro = roterioContabil(fonte.conta.mascara)
    def itens = []
    for(i in 1..2) {
        tipoLancto =  ((fonte.saldoAtual > 0) ? "C" : "D")
        if(i == 1) {
            countItem++ // incrementando o item do lançamento
            itens << [
                codigoLancto   : 1,
                codigoItem     : countItem,
                par            : 0,
                codigoConta    : fonte.conta.id,
                mascara        : fonte.conta.mascaraFormatada,
                mascaraReduzida : false,
                tipo           : tipoLancto,
                valor          : BigDecimal.valueOf(fonte.saldoAtual.abs()),
                lanctoItemContaCorrente : [:]
            ]
        }else{
            countItem++
            countContaCorrente++
            mapFake = [:]
            idConfiguracao = newMapConfig[[lote:'PCASP', descricao: 'Indicador de superávit financeiro']]?.idConfiguracao ?: null // buscando a configuração do conta corrente
            componentes = []
            componentes << [
                    codigo: newMapConfigComponente[[lote:'PCASP', descricao: 'Indicador de superávit financeiro', componente: 'Atributo']]?.idComponente ?: null,
                    valor : "P"
            ]
            list = []
            list << [
                    codigo          : countContaCorrente,
                    idConfiguracao  : idConfiguracao,
                    tipo            : EncerramentoUtil.inverteTipoLancto(tipoLancto),
                    valor           : BigDecimal.valueOf(fonte.saldoAtual.abs()),
                    componentes : componentes
            ]
            mapFake[idConfiguracao] = [ contaCorrente : list ]
             itens << [
                codigoLancto   : 1,
                codigoItem     : countItem,
                par            : 0,
                codigoConta    : roteiro[0]?.idConta ,
                mascara        : roteiro[0]?.mascaraFormatada,
                mascaraReduzida : roteiro[0]?.mascaraReduzida,
                tipo           : EncerramentoUtil.inverteTipoLancto(tipoLancto),
                valor          : BigDecimal.valueOf(fonte.saldoAtual.abs()),
                lanctoItemContaCorrente : mapFake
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
        contasEncerradas : newMapItens
]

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
        countIt = 0
        if(!newMapLancto[codigoLancamento]?.contasEncerradas[idContaEncerrada]) continue ; // TODO : pode dar problemas 

        for( insert in newMapLancto[codigoLancamento]?.contasEncerradas[idContaEncerrada].lancamentoItem){
            // imprimir "insert >> ${insert}"
            if(countIt == 1){
                isGeraContaCorrente = false
                if(insert.mascaraReduzida){
                    for(i = insert.mascaraReduzida.length() ; i >= 1  ; i--){
                        def key = insert.mascaraReduzida.take(i)
                        if(newMapRelacContaCorrente[key] &&
                            newMapRelacContaCorrente[key].findAll{ 
                                it.lote == cc.contaCorrente.lote &&  
                                it.descricao == cc.contaCorrente.descricao
                            }.size() > 0){
                                isGeraContaCorrente = true

                                break;
                        }else{
                            continue
                        }
                    }
                }
                if(!isGeraContaCorrente){ continue ; } //? se  o conta corrente não estiver configurado para a conta para passa direto
                tipoLancto = (insert.codigoConta == fonte.conta.id) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto)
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
                            codigo        : countContaCorrente,
                            idConfiguracao: idConfiguracao,
                            tipo          : tipoLancto,
                            valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                            componentes   : componentes
                    ]
                    insert.lanctoItemContaCorrente[idConfiguracao] = [ contaCorrente : list ]
                }

            }else{
                tipoLancto = (insert.codigoConta == fonte.conta.id) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto)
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
                            codigo        : countContaCorrente,
                            idConfiguracao: idConfiguracao,
                            tipo          : tipoLancto,
                            valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                            componentes   : componentes
                    ]
                    insert.lanctoItemContaCorrente[idConfiguracao] = [ contaCorrente : list ]
                }
            }
            countIt++ // index
        }
    }
}

imprimir newMapLancto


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