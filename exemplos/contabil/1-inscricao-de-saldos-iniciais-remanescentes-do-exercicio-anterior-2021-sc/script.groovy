// importação dos componentes que serão utilizados para geração das fases e arquivos..
JSONutil = importar 'bth.contabil.utilitarios.escrever.json'
EncerramentoUtil = importar 'bth.contabil.utilitarios.encerramento.inicio'
ArquivoUtil =  importar 'bth.contabil.encerramentoinicio.gerar.arquivo'

def eSfingeContaCorrenteSofreAjuste = [
	'1-Célula da Receita',
	'2-Destinação de Recursos',
	'3-Célula da Despesa',
	'5-Conta Bancária+FR',
	'9-Especificação da Unidade Gestora',
	'13-Consórcios',
	'18-Credor+FR',
	'19-Despesas Executadas sem Prévio Empenho'
] 

def contasSemRelacionamento = []

def entidade = parametros.entidade.valor
def naturezaJuridica = Dados.suite.licenciamento.v1.entidades.busca(campos: "natureza(id)",criterio : "id = $entidade", primeiro : true)?.natureza?.id?:""
def exercicio = parametros.exercicio.valor
def exercicioAnt = (exercicio - 1)
def protocolo = contextoExecucao.idProtocolo
def idFase = parametros.idFase.valor
def codigoLancamento = 1
def dataInicial = Datas.data(exercicioAnt,1,1).formatar('yyyy-MM-dd');
def dataFinal = Datas.data(exercicioAnt,12,31).formatar('yyyy-MM-dd');
def idPlanoContasAnt = EncerramentoUtil.getPlanoContas(entidade,exercicioAnt)
def idPlanoContas = EncerramentoUtil.getPlanoContas(entidade,exercicio)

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

def ajustaContaCorrenteeSfinge = { param -> 
    compContaCorrente = [];
    for(i = 0 ; i <= (param.componentes.size()-1) ; i ++ ){
        index = param.componentes[i]
        compContaCorrente.add(
            "posicao" : index.posicao,
            "propriedade" : index.propriedade,
            "valor" : index.valor)
    }

    switch(param.descricao) {
        case '1-Célula da Receita' : 
            idx = compContaCorrente.findIndexOf{ it.propriedade ==  'Destinação de recurso' || it.propriedade ==  'Fonte de recurso'}
            compContaCorrente[idx].put('valor',compContaCorrente[idx].valor.take(4).concat('0'.multiply(6)))
            idx = compContaCorrente.findIndexOf{ it.propriedade ==  'Natureza da receita'}
            compContaCorrente[idx].put('valor',compContaCorrente[idx].valor.take(8))
            break;
        case '2-Destinação de Recursos' : 
            idx = compContaCorrente.findIndexOf{ it.propriedade ==  'Destinação de recurso' || it.propriedade ==  'Fonte de recurso'}
            compContaCorrente[idx].put('valor',compContaCorrente[idx].valor.take(4).concat('0'.multiply(6)))
            break;
        case '3-Célula da Despesa' : 
            idx = compContaCorrente.findIndexOf{ it.propriedade ==  'Destinação de recurso' || it.propriedade ==  'Fonte de recurso'}
            compContaCorrente[idx].put('valor',compContaCorrente[idx].valor.take(4).concat('0'.multiply(6)))
            break;
        case '5-Conta Bancária+FR' : 
            idx = compContaCorrente.findIndexOf{ it.propriedade ==  'Destinação de recurso' || it.propriedade ==  'Fonte de recurso'}
            compContaCorrente[idx].put('valor',compContaCorrente[idx].valor.take(4).concat('0'.multiply(6)))
            break;
        case '9-Especificação da Unidade Gestora' : 
            idx = compContaCorrente.findIndexOf{ it.propriedade ==  'Destinação de recurso' || it.propriedade ==  'Fonte de recurso'}
            compContaCorrente[idx].put('valor',compContaCorrente[idx].valor.take(4).concat('0'.multiply(6)))
            break;
        case '13-Consórcios' : 
            idx = compContaCorrente.findIndexOf{ it.propriedade ==  'Destinação de recurso' || it.propriedade ==  'Fonte de recurso'}
            compContaCorrente[idx].put('valor',compContaCorrente[idx].valor.take(4).concat('0'.multiply(6)))
            idx = compContaCorrente.findIndexOf{ it.propriedade ==  'Natureza da despesa'}
            compContaCorrente[idx].put('valor',compContaCorrente[idx].valor.take(6))
            break;
        case '18-Credor+FR' : 
            idx = compContaCorrente.findIndexOf{ it.propriedade ==  'Destinação de recurso' || it.propriedade ==  'Fonte de recurso'}
            compContaCorrente[idx].put('valor',compContaCorrente[idx].valor.take(4).concat('0'.multiply(6)))
            break;
        case '19-Despesas Executadas sem Prévio Empenho' : 
            idx = compContaCorrente.findIndexOf{ it.propriedade ==  'Destinação de recurso' || it.propriedade ==  'Fonte de recurso'}
            compContaCorrente[idx].put('valor',compContaCorrente[idx].valor.take(4).concat('0'.multiply(6)))
            break;
    }
    return  compContaCorrente.sort { it.posicao }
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
        configuracaoPlanoContasId : idPlanoContasAnt,
        dataInicial : "$exercicioAnt-01-01",
        dataFinal :  "$exercicioAnt-12-31"
]
/*imprimir param*/
def criterioFonte = "conta.tipo = 'A' and "
criterioFonte += getFilterContas(mascaras)
// criterioFonte += "conta.id = 1266076"

def mapPlanoContas = EncerramentoUtil.getContasContabeis([exercicio : exercicio , entidade : entidade ]) // busca o plano de contas para o exercicio novo..

// TODO : Mapa para testar no exercicio origem apenas para testes
// def mapPlanoContas = EncerramentoUtil.getContasContabeis([exercicio : exercicioAnt , entidade : entidade ]) // busca o plano de contas para o exercicio novo..
// mapPlanoContas = [:]
// mapPlanoContas["1138108000100000001"] = [
//  id: 1266076,
//  mascara: '1138108000100000001',
//  tipo: 'ANALITICO',
//  mascaraFormatada: '1.1.3.8.1.08.00.01.00.000001',
//  descricao: 'SALÁRIO - FAMÍLIA',
//  nivel: 10
// ]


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
        imprimir ">> Conta deve possuir De x Para -> ".concat(fonte.conta.mascara) // TODO : Fazer um componente com de x para das contas
        contasSemRelacionamento.add(
            idEntidade : contextoExecucao.idEntidade,
            idConta : fonte.conta.id ,
            mascara : fonte.conta.mascara,
            descricao : fonte.conta.descricao
        ) // TODO : Fazer enviar um email para o desenvolvimento.
    }
}

// alimentando o map com os itens
newMapLancto[codigoLancamento] << [
        saldoInicial : newMapItens
]

// buscando as configurações dos contas correntes
def newMapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade,exercicio)
def newMapConfig = EncerramentoUtil.getConfigContaCorrente(entidade,exercicio)
// TODO : Comentar depois de testar (sempre utilizar a entidade )
// def newMapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade,exercicio-1)
// def newMapConfig = EncerramentoUtil.getConfigContaCorrente(entidade,exercicio-1)

fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteComSaldo
criterioFonte = "conta.tipo = 'A' and "
criterioFonte += "conta.id in (${newMapLancto[codigoLancamento].saldoInicial.values().idContaAnt.join(',')})"

imprimir "criterioFonte : $criterioFonte"

fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual)" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara asc");
def countContaCorrente = 0
for(fonte in fonteBalancete){
    if(getExcecao(fonte.conta.mascara)) continue; // as contas que começam com as mascaras de exceção não serão levadas
    if(mapPlanoContas[fonte.conta.mascara]){
      if(mapPlanoContas[fonte.conta.mascara].tipo == "SINTETICO"){ 
        imprimir "[ERRO] - A conta ${fonte.conta.mascara} possui tipo Sintetico para o novo plano de contas." 
        continue;
      }
        def idContaSaldoInicial = mapPlanoContas[fonte.conta.mascara].id
        // isSICONFI = getAjusteSICONFI(fonte.contasCorrentes)
        // aqui buscamos a conta do proximo ano com a mesma mascara
        def mapContaCorrente = [:] // mapa dos contas correntes
        for (cc in fonte.contasCorrentes) {
            if (cc.saldoAtual.abs() == 0.00) continue; 
            def idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null
          	if(fonte.conta.mascara.expressao(~/^11311.*|^1213.*/).encontrouPadrao() && cc.contaCorrente.descricao == '2-Atributos do Superávit Financeiro'){
              continue ; 
            }//if feito por causa das contas que tiveram seus contas correntes trocados em 2020
            // buscando a configuração do conta corrente
            def componentesFonteDados = [] 
            componentesFonteDados = cc.contaCorrente.componentes.sort { it.posicao }
            if(eSfingeContaCorrenteSofreAjuste.contains(cc.contaCorrente.descricao)) componentesFonteDados = ajustaContaCorrenteeSfinge(cc.contaCorrente) ; // caso o lote seja do e-Sfinge temos algumas alterações para fazer
            def componentes = []
            for (comp in componentesFonteDados) { // formando os dados do conta corrente
                componentes << [
                        codigo: newMapConfigComponente[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao, componente: comp.propriedade]]?.idComponente ?: null,
                        valor : comp.valor
                ]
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

def ARRAY_ARQUIVOS = []
for(i in metadados) ARRAY_ARQUIVOS.add(["arquivo" : i.arquivo,"tipo" : i.tipo]);
def ARRAY_JSON = [
    "versao" : 1,
    "arquivos" : ARRAY_ARQUIVOS,
    "quantidadeArquivos" : (countArqContaCorrente + countArqItens), 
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

