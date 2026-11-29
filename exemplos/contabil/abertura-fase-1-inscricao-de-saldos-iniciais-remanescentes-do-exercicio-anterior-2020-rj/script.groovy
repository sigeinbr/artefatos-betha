// importação dos componentes que serão utilizados para geração das fases e arquivos..
JSONutil = importar 'bth.contabil.utilitarios.escrever.json'
EncerramentoUtil = importar 'bth.contabil.utilitarios.encerramento.inicio'
ArquivoUtil =  importar 'bth.contabil.encerramentoinicio.gerar.arquivo'

def entidade = parametros.entidade.valor
def naturezaJuridica = Dados.suite.licenciamento.v1.entidades.busca(campos: "natureza(id)",criterio : "id = $entidade", primeiro : true)?.natureza?.id?:""
def exercicio = parametros.exercicio.valor
def exercicioAnt = (exercicio - 1)
def protocolo = contextoExecucao.idProtocolo
def idFase = parametros.idFase.valor
def codigoLancamento = 1
def dataInicial = Datas.data(exercicioAnt,1,1).formatar('yyyy-MM-dd');
def dataFinal = Datas.data(exercicioAnt,12,31).formatar('yyyy-MM-dd');
def idPlanoContas = EncerramentoUtil.getPlanoContas(entidade,exercicioAnt)

def getFilterContas = { param ->
    criterioContas = ""
    for(i in param){
        criterioContas += (criterioContas == "") ? "(" : " or "
        criterioContas += " conta.mascara like '$i*'"
    }
    criterioContas += (criterioContas == "") ? criterioContas : ")"
    return criterioContas
}

// aqui teremos as mascaras que serão exceção na rotina de saldo incial, por exemplo, vamos levar todas as contas do grupo 8 exceto as que estiverem dentro dessa função.

def getExcecao = { param ->
    retorno = false
    switch (param) {
        case { it -> it.expressao(~/^811110102/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110104/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110106/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110108/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110110/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110112/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110114/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110116/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110199/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110202/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110204/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110206/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110208/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110210/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110212/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110214/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110216/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110299/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110302/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110304/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110306/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110399/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110402/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110404/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110406/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811110499/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811210104/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811210108/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811210109/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811210110/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811210112/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811210204/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811210208/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811210209/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811210210/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811219904/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811219908/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811219909/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811219910/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811310102/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811310202/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811310302/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811310402/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811310502/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811310803/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^811319902/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^8119102/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110103/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110106/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110109/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110112/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110115/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110118/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110121/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110203/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110206/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110209/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110212/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110215/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110218/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110221/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110303/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110306/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110309/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110312/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110403/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110406/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110409/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812110412/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812210104/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812210108/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812210109/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812210110/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812210112/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812210204/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812210208/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812210209/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812210210/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812219904/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812219908/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812219909/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812219910/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812310102/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812310202/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812310302/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812310402/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812310502/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812310602/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812310702/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812310802/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812310804/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812310806/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812310903/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^812319902/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^8129102/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^82114/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^8322/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^8324/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^8325/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^8512/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^8524/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^8526/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^8531/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^85321/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^85322/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^85323/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^85324/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^85334/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^85336/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^85338/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^85342/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^85343/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^85345/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^8535/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^8912103/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^8912106/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^8912202/).encontrouPadrao() }: retorno = true; break;
        case { it -> it.expressao(~/^8932/).encontrouPadrao() }: retorno = true; break;
    }
    return retorno
}


def getAjusteSICONFI = { param ->
    retorno = false
    def mapAjuste = param.groupBy({it.contaCorrente.lote})
    if(mapAjuste['SICONFI']){
        lista = mapAjuste['SICONFI']
        switch(lista[0].contaCorrente.descricao){
            case '4-Financeiro por fonte' : retorno = true ;break;
            case '5-Fonte de recursos' : retorno = true ;break;
            case '6-Célula da Receita' : retorno = true ;break;
            case '7-Célula da Despesa' :  retorno = true ;break;
            case '8-Financeiro por fonte mais dívida consolidada' : retorno = true ;break;
            case '9-Restos a Pagar' : retorno = true ;break;
        }
    }
    return retorno
}

def setAjusteSICONFI = { param ->
    map = [:]
    map["141"] = [valor : "14100000"]
    map["142"] = [valor : "14200000"]
    map["241"] = [valor : "24100000"]
    map["242"] = [valor : "24200000"]
    mapND = [:]
    if(String.valueOf(naturezaJuridica) == "1066"){
        mapND["141"] = [valor : "1121"]
        mapND["241"] = [valor : "1121"]
        mapND[""] = [valor : "2121"]
    }else{
        mapND["141"] = [valor : "1111"]
        mapND["241"] = [valor : "1111"]
        mapND[""] = [valor : "2111"]
    }
    imprimir param
    def componentes = []
    def componente = [:] 
        switch (param.descricao){
        case '4-Financeiro por fonte' :
            //imprimir "CASE 1 " + param.componentes[1]?.valor?:""
            valorComp = param.componentes[1]?.valor?:"" // index 1 dos componentes é o fonte destinação
            if(map[valorComp.take(3)]){
                componente << param.componentes.get(1)
                componente['valor'] = map[valorComp.take(3)].valor
                param.componentes.set(1, componente)
            }
            componentes = param.componentes
            break;
        case '5-Fonte de recursos' :
            valorComp = param.componentes[1]?.valor?:"" // index 1 dos componentes é o fonte destinação
            if(map[valorComp.take(3)]){
                componente << param.componentes.get(1)
                componente['valor'] = map[valorComp.take(3)].valor
                param.componentes.set(1, componente)
            }
            componentes = param.componentes
            break;
        case '6-Célula da Receita' :
            valorComp = param.componentes[1]?.valor?:"" // index 1 dos componentes é o fonte destinação
            if(map[valorComp.take(3)]){
                componente << param.componentes.get(1)
                componente['valor'] = map[valorComp.take(3)].valor
                param.componentes.set(1, componente)
            }
            componentes = param.componentes
            break;
        case '7-Célula da Despesa' :
            fonteDestinacao = param.componentes[1]?.valor?:"" // index 1 dos componentes é o fonte destinação
            if(map[fonteDestinacao.take(3)]){
                componente << param.componentes.get(1)
                componente['valor'] = map[fonteDestinacao.take(3)].valor  //Fonte/Destinação
                param.componentes.set(1, componente)
            }
            NDNaturezaDespesa = param.componentes[2]?.valor?:"" // ND-Natureza de despesa
            if(NDNaturezaDespesa.substring(4,6) in ["01","03","05","07","13"]) {
                nome = 'Complemento Fonte/Destinação'
                complementoFR = ""
                if (mapND[NDNaturezaDespesa.take(3)]) {
                    complementoFR = mapND[NDNaturezaDespesa.take(3)].valor
                } else {
                    complementoFR = mapND[""].valor
                }
                i = 1
                for (comp in param.componentes) {
                    if(i==3) {
                        componentes << [
                                posicao  : i,
                                propriedade: nome,
                                valor    : complementoFR
                        ]
                        i++
                    }
                    componentes << [
                            posicao  : i,
                            propriedade : comp.propriedade,
                            valor    : comp.valor
                    ]
                    i++
                }
            }else{
                componentes = param.componentes
            }
            break;
        case '8-Financeiro por fonte mais dívida consolidada' :
            valorComp = param.componentes[1]?.valor?:"" // index 1 dos componentes é o fonte destinação
            if(map[valorComp.take(3)]){
                componente << param.componentes.get(1)
                componente['valor'] = map[valorComp.take(3)].valor
                param.componentes.set(1, componente)
            }
            componentes = param.componentes
            break;
        case '9-Restos a Pagar' :
            fonteDestinacao = param.componentes[1]?.valor?:"" // index 1 dos componentes é o fonte destinação
            if(map[fonteDestinacao.take(3)]){
                componente << param.componentes.get(1)
                componente['valor'] = map[fonteDestinacao.take(3)].valor //Fonte/Destinação
                param.componentes.set(1, componente)
            }
            NDNaturezaDespesa = param.componentes[2]?.valor?:"" // ND-Natureza de despesa
            if(NDNaturezaDespesa.substring(4,6) in ["01","03","05","07","13"]) {
                nome = 'Complemento Fonte/Destinação'
                complementoFR = ""
                if (mapND[NDNaturezaDespesa.take(3)]) {
                    complementoFR = mapND[NDNaturezaDespesa.take(3)].valor
                } else {
                    complementoFR = mapND[""].valor
                }
                i = 1
                for (comp in param.componentes) {
                    if(i==3) {
                        componentes << [
                                posicao  : i,
                                propriedade: nome,
                                valor    : complementoFR
                        ]
                        i++
                    }
                    componentes << [
                            posicao  : i,
                            propriedade : comp.propriedade,
                            valor    : comp.valor
                    ]
                    i++
                }
            }else{
                componentes = param.componentes
            }
            break;
    }
    return componentes
}
// CONFIGURAÇÃO DA FASE DE ENCERRAMENTO
/*imprimir "Entidade : ".concat(String.valueOf(entidade)) // subtituir pelo parametro entidade
imprimir "Exercício : ".concat(String.valueOf(exercicio)) // subtituir pelo parametro exercicio
imprimir "idPlanoContas : ".concat(String.valueOf(idPlanoContas))*/


// OBS : para o saldo inicial teremos um comportamento diferente, visto que ele possui apenas uma conta por lançamento,
// vamos gerar um arquivo unico com apenas uma númeração de lançamento e o back vai trabalhar identificando que esse arquivo é de saldo inicial
// com isso ele mesmo vai fazer o processo de inserção dos lancamento por meio do arquivo de itens.

def newMapLancto = [:] // mapa que irá armazenar os lancamentos de saldo inicial
def newMapItens = [:] // map dos itens do lancamento
def final  mascaras = ['1','2','51','5312','5313','5316','5317','5322','5326','5327','61','6311','6312','6315','6316','6317','6321','6326','6327','7','8'] // inicio das mascara analiticas que transferem saldo
def final historicoLancamento = "Início de exercício: inscrição de saldos iniciais remanescentes do exercício anterior."

// DADOS DO LANCAMENTO
// TODO : Voltar aqui e olhar o leiaute do Deny sobre a estrutura dos arquivos csv
newMapLancto[codigoLancamento] = [
        codigoLancamento : codigoLancamento ,
        historico : historicoLancamento
]

def fonteBalancete = Dados.contabilidade.v1.balanceteDinamico
def param = [
        exercicio : (exercicio-1) ,
        entidadeId : entidade ,
        configuracaoPlanoContasId : idPlanoContas,
        dataInicial : "$exercicioAnt-01-01",
        dataFinal :  "$exercicioAnt-12-31"
]
/*imprimir param*/
def criterioFonte = "conta.tipo = 'A' and "
//criterioFonte += "conta.mascara like '5327*'"
criterioFonte += getFilterContas(mascaras)

def mapPlanoContas = EncerramentoUtil.getContasContabeis([exercicio : exercicio , entidade : entidade ]) // busca o plano de contas para o exercicio novo..

fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel), saldoAtual" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara asc");
countItemLancto = 0
for(fonte in fonteBalancete) {

    if (getExcecao(fonte.conta.mascara)) continue ; // as contas que começam com as mascaras de exceção não serão levadas
    if (fonte.saldoAtual == 0.00) continue ; // as contas que tiverem o saldo zero não fazem lançamento nessa rotina
    // TODO : De x Para de contas, para aquelas que tiverem saldo porem foram excluidas para o novo exercicio.
    if(mapPlanoContas[fonte.conta.mascara]){
        countItemLancto++
        idConta = mapPlanoContas[fonte.conta.mascara].id
        newMapItens[idConta] = [
                codigoItem : countItemLancto,
                codigoLancto : codigoLancamento ,
                codigoConta : idConta ,
                tipo : (fonte.saldoAtual > 0) ? "D" : "C" ,
                valor : BigDecimal.valueOf(fonte.saldoAtual),
                mascaraFormatada : fonte.conta.mascaraFormatada,
                idContaAnt : fonte.conta.id,
                lanctoItemContaCorrente : [:]
        ]
    }else{
        imprimir ">> Conta deve possuir De x Para -> ".concat(fonte.conta.mascara)
    }/*else if(){ // TODO : Aqui entra o de x para da virada, tentar fazer um componente inteligente, pegando contas pai, para verificar se a mascara foi quebrada pela entidade ou não...

    }*/
}

// alimentando o map com os itens
newMapLancto[codigoLancamento] << [
        saldoInicial : newMapItens
]


// buscando as configurações dos contas correntes
def newMapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade,exercicio)
def newMapConfig = EncerramentoUtil.getConfigContaCorrente(entidade,exercicio)

fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrente
criterioFonte = "conta.tipo = 'A' and "
criterioFonte += "conta.id in (${newMapLancto[codigoLancamento].saldoInicial.values().idContaAnt.join(',')})"
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual)" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara asc");
def countContaCorrente = 0
for(fonte in fonteBalancete) {
    if (getExcecao(fonte.conta.mascara)) continue; // as contas que começam com as mascaras de exceção não serão levadas
    if (mapPlanoContas[fonte.conta.mascara]) {
        def idContaSaldoInicial = mapPlanoContas[fonte.conta.mascara].id
        isSICONFI = getAjusteSICONFI(fonte.contasCorrentes)
        // aqui buscamos a conta do proximo ano com a mesma mascara
        def mapContaCorrente = [:] // mapa dos contas correntes
        for (cc in fonte.contasCorrentes) {
            if (cc.saldoAtual.abs() == 0.00) continue; // se o conta corrente for zero não gera
            def idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null
            // buscando a configuração do conta corrente
            def componentes = []
            if(isSICONFI && cc.contaCorrente.lote == 'SICONFI'){
                def contaCorrente = [:]
                contaCorrente << cc.contaCorrente
                listComponentes = setAjusteSICONFI(contaCorrente)
                for (comp in listComponentes.sort { it.posicao }) { // formando os dados do conta corrente
                    componentes << [
                            codigo: newMapConfigComponente[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao, componente: comp.propriedade]]?.idComponente ?: null,
                            valor : comp.valor
                    ]
                }
            }else {
                for (comp in cc.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
                    componentes << [
                            codigo: newMapConfigComponente[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao, componente: comp.propriedade]]?.idComponente ?: null,
                            valor : comp.valor
                    ]
                }
            }
            tipoLancto = ((cc.saldoAtual > 0) ? "D" : "C")
            if (newMapLancto[codigoLancamento]?.saldoInicial[idContaSaldoInicial].lanctoItemContaCorrente[idConfiguracao]) {
                countContaCorrente++
                list = newMapLancto[codigoLancamento]?.saldoInicial[idContaSaldoInicial].lanctoItemContaCorrente[idConfiguracao].contaCorrente
                list << [
                        codigo        : countContaCorrente,
                        idConfiguracao: idConfiguracao,
                        tipo          : tipoLancto,
                        valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                        componentes   : componentes
                ]
                newMapLancto[codigoLancamento]?.saldoInicial[idContaSaldoInicial].lanctoItemContaCorrente[idConfiguracao] << [contaCorrente: list]
            } else {
                countContaCorrente++
                list = []
                list << [
                        codigo        : countContaCorrente,
                        idConfiguracao: idConfiguracao,
                        tipo          : tipoLancto,
                        valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                        componentes   : componentes
                ]
                newMapLancto[codigoLancamento]?.saldoInicial[idContaSaldoInicial].lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
            }
        }
    }/* else { // TODO : fazer o de x para de contas aqui
        imprimir ">> Conta deve possuir De x Para -> ".concat(fonte.conta.mascara)
    }*/
}


metadados = []
// escrevendo arquivo de itens do lancamento
def arrLancamentoItens = [] // variavel que irá armazenar os registros todos de itens para lancamento a serem gerados.
// interação dentro do map para armazenar os itens que farão parte do meu arquivo
for(lancamento in newMapLancto) {
    for (lanctoItem in lancamento.value.saldoInicial) {
        arrLancamentoItens << [
                codigoItem  : lanctoItem.value.codigoItem,
                tipo        : lanctoItem.value.tipo,
                valor       : Numeros.arredonda(lanctoItem.value.valor.abs(), 2),
                codigoConta : lanctoItem.value.codigoConta,
                historico   : historicoLancamento
        ]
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
    ArquivoUtil.cabecalhoItensSaldoInicial(arqItem.arquivo) // escrevendo o cabeçalho do arquivos de itens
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
    for (lanctoItem in lancamento.value.saldoInicial) {
        for(lanctoCC in lanctoItem.value.lanctoItemContaCorrente) {
            for(contaCorrente in lanctoCC.value.contaCorrente) {
                arrContaCorrente << [
                        codigo        : contaCorrente.codigo,
                        codigoItem    : lanctoItem.value.codigoItem,
                        idConfiguracao: contaCorrente.idConfiguracao,
                        tipo          : contaCorrente.tipo,
                        valor         : contaCorrente.valor.abs(),
                        componentes   : contaCorrente.componentes
                ]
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
    ArquivoUtil.cabecalhoContasCorrentesSaldoInicial(arqContaCorrente.arquivo) // escrevendo o cabeçalho do arquivos de contas correntes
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
    JSONENVIO = JSONutil.atributoInteiro((countArqContaCorrente + countArqItens),JSONENVIO)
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
    JSONENVIO = JSONutil.atributoInteiro(EncerramentoUtil.getPlanoContas(entidade,exercicio),JSONENVIO)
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