// SP - PARTE 3 

def mapPlanoContas = [:]

def CONFIG_PLANO_CONTAS = [
  ["nivel": 1,  "descricao" : "Classe"   , "digitos": 1, "separador": "N"],
  ["nivel": 2,  "descricao" : "Grupo"    , "digitos": 1, "separador": "."],
  ["nivel": 3,  "descricao" : "Subgrupo" , "digitos": 1, "separador": "."],
  ["nivel": 4,  "descricao" : "Título"   , "digitos": 1, "separador": "."],
  ["nivel": 5,  "descricao" : "Subtítulo", "digitos": 1, "separador": "."],
  ["nivel": 6,  "descricao" : "Item"     , "digitos": 2, "separador": "."],
  ["nivel": 7,  "descricao" : "Subitem"  , "digitos": 2, "separador": "."],
  ["nivel": 8,  "descricao" : "Nível8"   , "digitos": 2, "separador": "."],
  ["nivel": 9,  "descricao" : "Nível9"   , "digitos": 2, "separador": "."],
  ["nivel": 10, "descricao" : "Nível10"  , "digitos": 6, "separador": "."]
]

def QUANTIDADE_DIGITOS_MASCARA = CONFIG_PLANO_CONTAS.digitos.sum()
def NIVEL_CORTE = 7
def QUANTIDADE_NIVEL_CORTE = CONFIG_PLANO_CONTAS.findAll{it.nivel <= 8}.digitos.sum()

def GET_NIVEL = { p ->
  base = 0
  content = [];
  nivel = null
  p = p.concat("0".multiply(QUANTIDADE_DIGITOS_MASCARA - p.size()))
  for(nv in CONFIG_PLANO_CONTAS){
    content.add(p.substring(base,(base + nv.digitos)))
    base = base + nv.digitos
  }
  for(i in content.size()-1..0){
    if("0".multiply(content[i].size()).equals(content[i])){
      continue;
    }else{
      nivel = i+1
      break
    }
  }
  return [ 
    nivel : nivel,
    conteudoNiveis : content
  ]        
}


def GET_CORTE_CONTA_NIVEL = { conteudo ->
    def niveisDesmembramento = [:] 
    conteudo
    .withIndex()
    .findAll{el,idx -> idx > (NIVEL_CORTE-1)} //? aqui faz o -1 para calcular o indice
    .each{el,idx -> niveisDesmembramento[idx+1] = el} 
    return niveisDesmembramento.values().join("")
}

def GET_CONTA_PLANO_SP = { de , para ->
    // println GET_NIVEL(de)
    println "Tamanho Plano : ${mapPlanoContas.size()}"
    return mapPlanoContas
            .findAll{it.key =~ /^$para/ && it.value.tipo == "ANALITICO"}
            .find{GET_CORTE_CONTA_NIVEL(GET_NIVEL(it.key).conteudoNiveis) == GET_CORTE_CONTA_NIVEL(GET_NIVEL(de).conteudoNiveis)}?.key?:de
}

def RELACIONAMENTO_CONTAS_SP = { params ->
  def conta_relac = null
  switch(params) {
    case {it =~ /^894.*/} : conta_relac = "86321" ; break;
    default: conta_relac = params ; break
  }
  return GET_CONTA_PLANO_SP(params,conta_relac)
}


// importação dos componentes que serão utilizados para geração das fases e arquivos..
JSONutil = importar 'bth.contabil.utilitarios.escrever.json'
ArquivoUtil =  importar 'bth.contabil.encerramentoinicio.gerar.arquivo'
EncerramentoUtil = importar 'bth.contabil.utilitarios.encerramento.inicio'
def configuracoesUtil = importar 'bth.contabil.utilitarios.config.contabeis2023'

def listContasDescartadas = [];
def relacionamentosContasCorrentesSICONFI = configuracoesUtil.getRelacionamentosContasCorrentesSICONFI;
def relacionamentosContasCorrentesESFINGE = configuracoesUtil.getRelacionamentosContasCorrentesESFINGE;
def relacionamentosContasCorrentesGERENCIAL = configuracoesUtil.getRelacionamentosContasCorrentesGERENCIAL;
def contaAddContaCorrente = configuracoesUtil.contaAddContaCorrente;
FonteDestinacaoSP = configuracoesUtil.getRelacionamentoContaCorrenteFD;
CoExecucaoOrcamentariaSP = configuracoesUtil.getRelacionamentoContaCorrenteCO;

def entidade = parametros.entidade.valor
def naturezaJuridica = Dados.suite.licenciamento.v1.entidades.busca(campos: "natureza(id)", criterio: "id = $entidade", primeiro: true)?.natureza?.id?:""
def isRPPS = Dados.suite.licenciamento.v1.entidades.busca(criterio: "id = $entidade", campos: "rpps", primeiro: true)?.rpps?:false
def exercicio = parametros.exercicio.valor
def exercicioAnt = (exercicio - 1)
def protocolo = contextoExecucao.idProtocolo
def idFase = parametros.idFase.valor
def codigoLancamento = 1
def dataInicial = Datas.data(exercicioAnt,1,1).formatar('yyyy-MM-dd');
def dataFinal = Datas.data(exercicioAnt,12,31).formatar('yyyy-MM-dd');
def idPlanoContasAnt = EncerramentoUtil.getPlanoContas(entidade,exercicioAnt);
def idPlanoContas = EncerramentoUtil.getPlanoContas(entidade,exercicio);

def mapRelacRecursos = EncerramentoUtil.getRelacRecursos([exercicio: exercicio]);
def contasCorrentesLotes = configuracoesUtil.getConfiguracoesContabeis();
def newMapRelacContaCorrente = EncerramentoUtil.getContasRelacContaCorrente([idPlanoContas : idPlanoContas , entidade :entidade , exercicio: exercicio])

def contasSemRelacionamento = []
def listContasSaldoZero = []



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
def desconsideraContasContabeisSaldosIniciais = { param ->
    switch(param) {
        case {it =~ /^8322.*|^8324.*|^8325.*|^8512.*|^8524.*|^8526.*|^8531.*|^8535.*|^8932.*/} : return true ; break;
        case {it =~ /^82114.*|^85321.*|^85322.*|^85323.*|^85324.*|^85334.*|^85336.*|^85338.*|^85342.*|^85343.*/} : return true ; break;
        case {it =~ /^85345.*/} : return true ; break;
        case {it =~ /^8119102.*|^8129102.*|^8912103.*|^8912106.*|^8912202.*/} : return true ; break;
        case {it =~ /^811110102.*|^811110104.*|^811110106.*|^811110108.*|^811110110.*|^811110112.*|^811110114.*|^811110116.*|^811110199.*|^811110202.*/} : return true ; break;
        case {it =~ /^811110204.*|^811110206.*|^811110208.*|^811110210.*|^811110212.*|^811110214.*|^811110216.*|^811110299.*|^811110302.*|^811110304.*/} : return true ; break;
        case {it =~ /^811110306.*|^811110399.*|^811110402.*|^811110404.*|^811110406.*|^811110499.*|^811210104.*|^811210108.*|^811210109.*|^811210110.*/} : return true ; break;
        case {it =~ /^811210112.*|^811210204.*|^811210208.*|^811210209.*|^811210210.*|^811219904.*|^811219908.*|^811219909.*|^811219910.*|^811310102.*/} : return true ; break;
        case {it =~ /^811310202.*|^811310302.*|^811310402.*|^811310502.*|^811310803.*|^811319902.*|^812110103.*|^812110106.*|^812110109.*|^812110112.*/} : return true ; break;
        case {it =~ /^812110115.*|^812110118.*|^812110121.*|^812110203.*|^812110206.*|^812110209.*|^812110212.*|^812110215.*|^812110218.*|^812110221.*/} : return true ; break;
        case {it =~ /^812110303.*|^812110306.*|^812110309.*|^812110312.*|^812110403.*|^812110406.*|^812110409.*|^812110412.*|^812210104.*|^812210108.*/} : return true ; break;
        case {it =~ /^812210109.*|^812210110.*|^812210112.*|^812210204.*|^812210208.*|^812210209.*|^812210210.*|^812219904.*|^812219908.*|^812219909.*/} : return true ; break;
        case {it =~ /^812219910.*|^812310102.*|^812310202.*|^812310302.*|^812310402.*|^812310502.*|^812310602.*|^812310702.*|^812310802.*|^812310804.*/} : return true ; break;
        case {it =~ /^812310806.*|^812310903.*|^812319902.*/} : return true ; break;
        default : return false ; break;
    }
}


def ajustesContasCorrentesSaldoInicial = { param, mascara = null, addCC = false ->
  
  //TODO : comando addAll faz tudo isso automatico sem precisar de todos essas funções criadas aqui embaixo.
  reordenacaoComponentes = { params ->
    reordena = { p ->
      params.put('novoContaCorrente', [])
      if(p.posicao == params.contaCorrente.posicao.min()){
        params.novoContaCorrente.add(p)
        params.contaCorrente.eachWithIndex{ el, idx ->
          list = el.clone()
          list['posicao'] += 1
          params.novoContaCorrente.add(list)
        }
        params.put('contaCorrente' , params.novoContaCorrente)
        // objContaCorrente = params.novoContaCorrente
      }else if(params.contaCorrente.posicao.max() < p.posicao){
        params.contaCorrente.add(p)
        // objContaCorrente = params.contaCorrente
      }else{
        params.contaCorrente.findAll{it.posicao < p.posicao}.each{params.novoContaCorrente.add(it)}
        params.novoContaCorrente.add(p)
        params.contaCorrente.findAll{it.posicao >= p.posicao}.eachWithIndex{ el, idx ->
          list = el.clone()
          list['posicao'] += 1
          params.novoContaCorrente.add(list)
        }
        params.put('contaCorrente' , params.novoContaCorrente) 
        // objContaCorrente = param.novoContaCorrente
      }
    }
    
    for(alt in params.alteracoes.sort{it.posicao}){
      reordena(alt)
    }
    
    return params.contaCorrente
  }
  
  atualizaComponentes = { params ->
    for(it in params.atualizacoes){
      if(it.index == -1) {
        continue; // ? sem indice correto agente passar para a próxima atualização
      }
      params.contaCorrente[it.index].put('propriedade',it.propriedade)
      params.contaCorrente[it.index].put('valor',it.valor)
    }
  }
  def objContaCorrente = param.componentes.sort{it.posicao}.collect{[
    "posicao": it.posicao,
    "propriedade": it.propriedade,
    "valor": it.valor
  ]}

  if(param.lote == contasCorrentesLotes["SICONFI"].lote){ // SICONFI
    if(relacionamentosContasCorrentesSICONFI().contasDescarteContaCorrente(mascara)){
      return [abort : true]
    }else if(mascara =~ /^113620101.*/){
      if(param.descricao == contasCorrentesLotes[param.lote].contasCorrentes["4-Financeiro por fonte"]){
        index = objContaCorrente.findIndexOf{ it.propriedade == contasCorrentesLotes[param.lote].componentes['Atributo'] }
        if(index == -1){ return objContaCorrente} //? se ele não achar o componente que está sendo pedido ele simplesmente retorna o conta corrente atual, sem alteração nenhuma.
        atualizaComponentes(
          "contaCorrente": objContaCorrente,
          "atualizacoes": [
            ["index": index,
             "propriedade": contasCorrentesLotes[param.lote].componentes["Atributo"],
             "valor": objContaCorrente[index].valor ]
          ])
        return ["lote": param.lote, "descricao": contasCorrentesLotes['SICONFI'].contasCorrentes["2-Atributos do Superávit Financeiro"], "componentes": objContaCorrente.findAll{ it.propriedade == contasCorrentesLotes[param.lote].componentes['Atributo'] }]
      }
    }else if(param.descricao == contasCorrentesLotes[param.lote].contasCorrentes['9-Restos a Pagar']){
      index = objContaCorrente.findIndexOf{ it.propriedade == contasCorrentesLotes[param.lote].componentes["ND-Natureza de despesa"]}
      if(index == -1){ return objContaCorrente } //? se ele não achar o componente que está sendo pedido ele simplesmente retorna o conta corrente atual, sem alteração nenhuma.
      atualizaComponentes(
        "contaCorrente": objContaCorrente,
        "atualizacoes": [
          ["index": index,
           "propriedade": objContaCorrente[index].propriedade,
           "valor": relacionamentosContasCorrentesSICONFI().getNaturezaDespesa(objContaCorrente[index].valor) ]
        ])
      return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente]
    }else if(param.descricao == contasCorrentesLotes[param.lote].contasCorrentes["4-Financeiro por fonte"]){
      index = objContaCorrente.findIndexOf{ it.propriedade == "CO-Código Exec. Orçamentária"}
      if(index == -1){
        index = objContaCorrente.findIndexOf{ it.propriedade == "Complemento Fonte/Destinação"}
        if(index == -1){     
            objContaCorrente.add(
                "posicao" : 3,
                "propriedade" : "CO-Código Exec. Orçamentária",
                "valor" : ""
            )
        }
      }
      atualizaComponentes(
        "contaCorrente": objContaCorrente,
        "atualizacoes": [
          ["index": index,
           "propriedade": objContaCorrente[index].propriedade,
           "valor": relacionamentosContasCorrentesSICONFI().codigoExecucaoOrcamentaria(objContaCorrente[index].valor,isRPPS) ]
        ])
      return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]  
    }else if(param.descricao in [contasCorrentesLotes[param.lote].contasCorrentes["6-Célula da Receita"],
                                 contasCorrentesLotes[param.lote].contasCorrentes["7-Célula da Despesa"],
                                 contasCorrentesLotes[param.lote].contasCorrentes["9-Restos a Pagar"]]){
      index = objContaCorrente.findIndexOf{ it.propriedade == "CO-Código Exec. Orçamentária"}
      if(index == -1){ return objContaCorrente }
      atualizaComponentes(
        "contaCorrente": objContaCorrente,
        "atualizacoes": [
          ["index": index,
           "propriedade": objContaCorrente[index].propriedade,
           "valor": relacionamentosContasCorrentesSICONFI().codigoExecucaoOrcamentaria(objContaCorrente[index].valor,isRPPS) ]
        ])
      return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
    }else if(param.descricao == contasCorrentesLotes[param.lote].contasCorrentes["5-Fonte de recursos"]){
      index = objContaCorrente.findIndexOf{ it.propriedade == contasCorrentesLotes[param.lote].componentes['Fonte/Destinação'] }
      indexCO = objContaCorrente.findIndexOf{ it.propriedade in [
        contasCorrentesLotes[param.lote].componentes['CO-Código Exec. Orçamentária'],
        contasCorrentesLotes[param.lote].componentes['CO-Codigo Exec. Orcamentaria']]}
      if(!addCC){
        atualizaComponentes(
          "contaCorrente": objContaCorrente,
          "atualizacoes": [
            ["index": indexCO,
             "propriedade": objContaCorrente[indexCO].propriedade,
             "valor": relacionamentosContasCorrentesSICONFI().codigoExecucaoOrcamentaria(objContaCorrente[indexCO].valor,isRPPS) ]
          ])
        return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
      }else{
        if(index == -1){ return objContaCorrente} //? se ele não achar o componente que está sendo pedido ele simplesmente retorna o conta corrente atual, sem alteração nenhuma.
        oldRecurso = objContaCorrente[index].valor
        atualizaComponentes(
          "contaCorrente": objContaCorrente,
          "atualizacoes": [
            ["index": index,
             "propriedade": objContaCorrente[index].propriedade,
             "valor": FonteDestinacaoSP(oldRecurso)],
            ["index": indexCO,
             "propriedade": objContaCorrente[indexCO].propriedade,
             "valor":  CoExecucaoOrcamentariaSP(oldRecurso)],
          ])
        return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente]
      }
    }else{
      return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
    }
  }else if(param.lote == contasCorrentesLotes["e-Sfinge"].lote){ // e-Sfinge
    if(param.descricao in [contasCorrentesLotes[param.lote].contasCorrentes["2-Destinação de Recursos"],
                           contasCorrentesLotes[param.lote].contasCorrentes["3-Célula da Despesa"],
                           contasCorrentesLotes[param.lote].contasCorrentes["5-Conta Bancária+FR"],
                           contasCorrentesLotes[param.lote].contasCorrentes["13-Consórcios"],
                           contasCorrentesLotes[param.lote].contasCorrentes["18-Credor+FR"],
                           contasCorrentesLotes[param.lote].contasCorrentes["19-Despesas Executadas sem Prévio Empenho"]
                          ]){
      index = objContaCorrente.findIndexOf{ it.propriedade == contasCorrentesLotes[param.lote].componentes["Destinação de recurso"] }
      if(index == -1 ){ return objContaCorrente }
      atualizaComponentes(
        "contaCorrente": objContaCorrente,
        "atualizacoes": [
          ["index": index,
           "propriedade": contasCorrentesLotes[param.lote].componentes["Destinação de recurso"],
           "valor": relacionamentosContasCorrentesESFINGE().fonteRecurso(objContaCorrente[index].valor,naturezaJuridica) ]
        ])
      return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente]
    }else if(param.descricao in [contasCorrentesLotes[param.lote].contasCorrentes["1-Célula da Receita"],
                                 contasCorrentesLotes[param.lote].contasCorrentes["9-Especificação da Unidade Gestora"]]){
      index = objContaCorrente.findIndexOf{ it.propriedade == contasCorrentesLotes[param.lote].componentes["Fonte de recurso"] }
      if(index == -1 ){ return objContaCorrente }
      atualizaComponentes(
        "contaCorrente": objContaCorrente,
        "atualizacoes": [
          ["index": index,
           "propriedade": contasCorrentesLotes[param.lote].componentes["Fonte de recurso"],
           "valor": relacionamentosContasCorrentesESFINGE().fonteRecurso(objContaCorrente[index].valor,naturezaJuridica)]
        ])
      return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente]
    }else{
      return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente]
    }
  }else if(param.lote == contasCorrentesLotes["Gerencial"].lote){ // Gerencial
    if(param.descricao == contasCorrentesLotes[param.lote].contasCorrentes["Destinação de recurso"]){
      index = objContaCorrente.findIndexOf{ it.propriedade == contasCorrentesLotes[param.lote].componentes["Núm. recurso"] }
      if(index == -1 ){ return objContaCorrente }
      
      atualizaComponentes(
        "contaCorrente": objContaCorrente,
        "atualizacoes": [
          ["index": index,
           "propriedade": contasCorrentesLotes[param.lote].componentes["Núm. recurso"],
           "valor": relacionamentosContasCorrentesGERENCIAL().getRecursoRelacionado(mapRelacRecursos,objContaCorrente[index].valor) ]
        ])
    }
    
    return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
    
  }else{
    return ["lote": param.lote, "descricao": param.descricao, "componentes": objContaCorrente ]
  }
}

/* 
* OBS : para o saldo inicial teremos um comportamento diferente, visto que ele possui apenas uma conta por lançamento,
* vamos gerar um arquivo unico com apenas uma númeração de lançamento e o back vai trabalhar identificando que esse arquivo é de saldo inicial
* com isso ele mesmo vai fazer o processo de inserção dos lancamento por meio do arquivo de itens.
*/

def newMapLancto = [:] // mapa que irá armazenar os lancamentos de saldo inicial
def newMapItens = [:] // map dos itens do lancamento
def final  mascaras = ['1','2'] // inicio das mascara analiticas que transferem saldo
def final historicoLancamento1 = "Início de exercício: inscrição de saldos iniciais remanescentes do exercício anterior (etapa 3)."
def final historicoLancamento2 = "Início de exercício: inscrição de saldos iniciais remanescentes do exercício anterior (etapa 4)."

// DADOS DO LANCAMENTO
newMapLancto[codigoLancamento] = [
        codigoLancamento : codigoLancamento ,
        historico : historicoLancamento1
]


def criterioFonte = "conta.tipo = 'A' and "
criterioFonte += getFilterContas(mascaras)
// criterioFonte += getFilterContas(["213110101"])

mapPlanoContas = EncerramentoUtil.getContasContabeis([exercicio : exercicio , entidade : entidade ]) // busca o plano de contas para o exercicio novo..

def param = [
        exercicio : (exercicio-1) ,
        entidadeId : entidade ,
        configuracaoPlanoContasId : idPlanoContasAnt,
        dataInicial : "$exercicioAnt-01-01",
        dataFinal :  "$exercicioAnt-12-31"
]
def fonteBalancete = Dados.contabilidade.v1.balanceteDinamico.busca(
    campos: "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel), saldoAtual" , 
    criterio : criterioFonte, 
    parametros : param , 
    ordenacao : "conta.mascara asc"
);

def listContaFiltro = []
countItemLancto = 0
for(fonte in fonteBalancete) {
    if(desconsideraContasContabeisSaldosIniciais(fonte.conta.mascara)){
        continue ; // as contas que começam com as mascaras de exceção não serão levadas
    } 
    if (fonte.saldoAtual == 0.00){
        continue ;
    }
    def MASCARA_FINAL = fonte.conta.mascara
    if(!mapPlanoContas[MASCARA_FINAL]){
        imprimir "[ERRO] - A conta ${fonte.conta.mascara} não possui nenhum tipo de relacionamento nem existe no plano de contas atual." 
        continue;
    }
    if(mapPlanoContas[MASCARA_FINAL]){// TODO : De x Para de contas, para aquelas que tiverem saldo porem foram excluidas para o novo exercicio.
        listContaFiltro.add(fonte.conta.id)
    }else{
        imprimir ">> Conta deve possuir De x Para -> ".concat(fonte.conta.mascara) // TODO : Fazer um componente com de x para das contas
        continue;
    }
}

// buscando as configurações dos contas correntes
def newMapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade,exercicio)
def newMapConfig = EncerramentoUtil.getConfigContaCorrente(entidade,exercicio)

for(pagina in listContaFiltro.collate(150)){
    criterioFonte = "conta.tipo = 'A' and "
    criterioFonte += "conta.id in (${pagina.join(',')})" 
    // imprimir "criterioFonte : $criterioFonte"
    fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteComSaldo.busca(
        campos: "conta(id, mascara, mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual)" , 
        criterio : criterioFonte, 
        parametros : param , 
        ordenacao : "conta.mascara asc");

    def countContaCorrente = 0

    for(fonte in fonteBalancete){
      if(desconsideraContasContabeisSaldosIniciais(fonte.conta.mascara)){ //? contas que não terão seus saldos levados
            continue;
        }
        if(mapPlanoContas[fonte.conta.mascara]){//? verifica se a conta existe no novo plano de contas
            if(mapPlanoContas[fonte.conta.mascara].tipo == "SINTETICO"){ //* se a conta existir e for sinteica não efetua lançamento, isso vai deixar o lançamento inconsistende na etapa de efetivação.
                imprimir "[ERRO] - A conta ${fonte.conta.mascara} possui tipo Sintetico para o novo plano de contas." 
                continue;
            }
            def idContaSaldoInicial = mapPlanoContas[fonte.conta.mascara].id
            def mapContaCorrente = [:]

            def query = fonte.contasCorrentes
                .findAll{it.saldoAtual.abs() != 0.00}
                .findAll{it.contaCorrente.lote == contasCorrentesLotes["PCASP"].lote && 
                        it.contaCorrente.descricao == contasCorrentesLotes["PCASP"].contasCorrentes["Indicador de superávit financeiro"]}
            def isSaldoAtributoPF = (query.contaCorrente.size() >= 2) //? pode não atender se na base tiver 'P' e também 'p' (maiusculo e minusculo)
            def isF = query.findAll{ it.contaCorrente.componentes.find{ cp -> cp.valor == "F"}?:null }.size() > 0
            def isP = query.findAll{ it.contaCorrente.componentes.find{cp -> cp.valor == "P"}?:null }.size() > 0

            //? gerando os itens dos lançamentos
            def listAtributoP = []
            def listAtributoF = [] 
            // ? define o lançamento primeiro conforme requisito.

            fonte.contasCorrentes 
            .findAll{it.saldoAtual.abs() != 0.00}
            .findAll{it.contaCorrente.lote == contasCorrentesLotes["PCASP"].lote && it.contaCorrente.descricao == contasCorrentesLotes["PCASP"].contasCorrentes["Indicador de superávit financeiro"]}
            .each{ el ->
                countItemLancto++
                if(el.contaCorrente.componentes.findAll{it.valor == "P"}){
                    listAtributoP.add(el)
                    key = ["idConta" : idContaSaldoInicial , "atributo" : "P"]
                    newMapItens[key] = [
                            codigoItem : countItemLancto,
                            codigoLancto : codigoLancamento ,
                            codigoConta : idContaSaldoInicial ,
                            tipo : (el.saldoAtual > 0) ? "D" : "C" ,
                            valor : BigDecimal.valueOf(el.saldoAtual.abs()),
                            mascaraFormatada : fonte.conta.mascaraFormatada,
                            idContaAnt : fonte.conta.id,
                            historico : historicoLancamento2,
                            lanctoItemContaCorrente : [:]
                    ]
                }else{
                    listAtributoF.add(el)
                    key = ["idConta" : idContaSaldoInicial , "atributo" : "F"]
                    newMapItens[key] = [
                        codigoItem : countItemLancto,
                        codigoLancto : codigoLancamento ,
                        codigoConta : idContaSaldoInicial ,
                        tipo : (el.saldoAtual > 0) ? "D" : "C" ,
                        valor : BigDecimal.valueOf(el.saldoAtual.abs()),
                        mascaraFormatada : fonte.conta.mascaraFormatada,
                        idContaAnt : fonte.conta.id,
                        historico : historicoLancamento1,
                        lanctoItemContaCorrente : [:]
                    ]
                }
            }
            if(isSaldoAtributoPF){
                //* dados do atributo P
                listAtributoP += fonte.contasCorrentes
                                .findAll{it.saldoAtual.abs() != 0.00}
                                .findAll{ 
                                    (it.contaCorrente.lote == contasCorrentesLotes["SICONFI"].lote && it.contaCorrente.descricao in [contasCorrentesLotes["SICONFI"].contasCorrentes["8-Financeiro por fonte mais dívida consolidada"],
                                                                                                                                contasCorrentesLotes["SICONFI"].contasCorrentes["4-Financeiro por fonte"],
                                                                                                                                contasCorrentesLotes["SICONFI"].contasCorrentes["2-Atributos do Superávit Financeiro"]]) || 
                                    (it.contaCorrente.lote == contasCorrentesLotes["e-Sfinge"].lote && it.contaCorrente.descricao != contasCorrentesLotes["e-Sfinge"].contasCorrentes["7-Empenho"]) || 
                                    (it.contaCorrente.lote == contasCorrentesLotes["Gerencial"].lote && it.contaCorrente.descricao == contasCorrentesLotes["Gerencial"].contasCorrentes["Dívida Fundada"])
                                }
                // imprimir "${fonte.conta.mascara} >> listAtributoP : ${JSON.escrever(listAtributoP)}"
                //* dados do atributo F
                listAtributoF += fonte.contasCorrentes
                                .findAll{it.saldoAtual.abs() != 0.00}
                                .findAll{
                                    (it.contaCorrente.lote == contasCorrentesLotes["Gerencial"].lote && it.contaCorrente.descricao != contasCorrentesLotes["Gerencial"].contasCorrentes["Dívida Fundada"]) ||
                                    (it.contaCorrente.lote == contasCorrentesLotes["e-Sfinge"].lote && it.contaCorrente.descricao in [contasCorrentesLotes["e-Sfinge"].contasCorrentes["7-Empenho"],contasCorrentesLotes["e-Sfinge"].contasCorrentes["5-Conta Bancária+FR"]]) ||
                                    (it.contaCorrente.lote == contasCorrentesLotes["SICONFI"].lote && it.contaCorrente.descricao in [contasCorrentesLotes["SICONFI"].contasCorrentes["8-Financeiro por fonte mais dívida consolidada"],
                                                                                                                                    contasCorrentesLotes["SICONFI"].contasCorrentes["4-Financeiro por fonte"],
                                                                                                                                    contasCorrentesLotes["SICONFI"].contasCorrentes["2-Atributos do Superávit Financeiro"]]) 
                                }
                // imprimir "${fonte.conta.mascara} >> listAtributoF : ${JSON.escrever(listAtributoF)}"
            }else{
                listAtributoP.clear()
                listAtributoF.clear()
                if(isP){
                    // imprimir "Entrei >> isP"
                    listAtributoP = fonte.contasCorrentes.findAll{it.saldoAtual.abs() != 0.00} 
                }
                if(isF){
                    // imprimir "Entrei >> isF"
                    listAtributoF = fonte.contasCorrentes.findAll{it.saldoAtual.abs() != 0.00}
                }
            }

            for (cc in listAtributoP) { //? retira do filtro todos os contas correntes com saldo ZERO
                if(cc.contaCorrente.componentes.findAll{it.propriedade == 'Atributo' && it.valor != "P"}){ continue } //? existem contas correntes que tem o atributo na sua chave, estamos elimiando isso pois no findAll não conseguimos eliminar visto que ele está dentro da arvore componentes
                // imprimir "Contas Correntes : ${cc.contaCorrente}"
                if(cc.contaCorrente.lote == contasCorrentesLotes["Gerencial"].lote && 
                cc.contaCorrente.descricao == contasCorrentesLotes["Gerencial"].contasCorrentes['Credor']) { continue;}
                def configuracoesContaCorrente = ajustesContasCorrentesSaldoInicial(cc.contaCorrente,fonte.conta.mascara)
                if(configuracoesContaCorrente?.abort?:false){
                    continue ; //? validação de contas que não devem ter seu saldo de determinado conta correntes remanejado para o novo exercício.
                }
                if(fonte.conta.mascara){
                    parameterContaCorrente = ["abort": false]
                    for(i = fonte.conta.mascara.length(); i >= 1; i--){
                    def key = fonte.conta.mascara.take(i)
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
                try{
                    key = ["idConta" : idContaSaldoInicial , "atributo" : "P"]
                    def componentes =  configuracoesContaCorrente.componentes.collect{[
                        codigo: newMapConfigComponente[[lote: configuracoesContaCorrente.lote, descricao: configuracoesContaCorrente.descricao, componente: it.propriedade]]?.idComponente ?: null,
                        valor : it.valor
                    ]}
                    def idConfiguracao = newMapConfig[[lote: configuracoesContaCorrente.lote, descricao: configuracoesContaCorrente.descricao]]?.idConfiguracao ?: null //? buscando a configuração do conta corrente
                    if(componentes.findAll{!it.codigo}.size() > 0){ //? gerando log de componentes com problemas
                        imprimir "[ERRO] O conta ${fonte.conta.mascara} possui o conta correntes ${configuracoesContaCorrente.descricao}(${configuracoesContaCorrente.lote}) com problemas. Conteúdo : ${componentes.valor.join("|")}"
                    }/*else{
                        imprimir "[SUCESSO] O conta ${fonte.conta.mascara} possui o conta correntes ${configuracoesContaCorrente.descricao}(${configuracoesContaCorrente.lote}) com problemas. Conteúdo : ${componentes.valor.join("|")}"
                    }*/
                    tipoLancto = ((cc.saldoAtual > 0) ? "D" : "C")
                    if(newMapItens[key].lanctoItemContaCorrente[idConfiguracao]){
                        countContaCorrente++
                        list = newMapItens[key].lanctoItemContaCorrente[idConfiguracao].contaCorrente
                        list.add("codigo"        : countContaCorrente,
                                 "idConfiguracao": idConfiguracao,
                                 "tipo"          : tipoLancto,
                                 "valor"         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                                 "componentes"   : componentes)
                        newMapItens[key].lanctoItemContaCorrente[idConfiguracao] << [contaCorrente: list]
                    } else {
                        countContaCorrente++
                        list = []
                        list.add("codigo"        : countContaCorrente,
                                 "idConfiguracao": idConfiguracao,
                                 "tipo"          : tipoLancto,
                                 "valor"         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                                 "componentes"   : componentes)
                        newMapItens[key].lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
                    }
                }catch(e){
                    imprimir "#ERRO - ${fonte.conta.mascara} - ${cc.contaCorrente.descricao} - ${cc.contaCorrente.lote}"
                }
            }

            for (cc in listAtributoF) { //? retira do filtro todos os contas correntes com saldo ZERO
                if(cc.contaCorrente.componentes.findAll{it.propriedade == 'Atributo' && it.valor != "F"}){ continue } //? existem contas correntes que tem o atributo na sua chave, estamos elimiando isso pois no findAll não conseguimos eliminar visto que ele está dentro da arvore componentes
                if(cc.contaCorrente.lote == contasCorrentesLotes["Gerencial"].lote && 
                cc.contaCorrente.descricao == contasCorrentesLotes["Gerencial"].contasCorrentes['Credor']) { 
                    continue;
                }
                def configuracoesContaCorrente = ajustesContasCorrentesSaldoInicial(cc.contaCorrente,fonte.conta.mascara)
                if(configuracoesContaCorrente?.abort?:false){
                    continue ; //? validação de contas que não devem ter seu saldo de determinado conta correntes remanejado para o novo exercício.
                }
                if(fonte.conta.mascara){
                    parameterContaCorrente = ["abort": false]
                    for(i = fonte.conta.mascara.length(); i >= 1; i--){
                    def key = fonte.conta.mascara.take(i)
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
                try{
                    key = ["idConta" : idContaSaldoInicial , "atributo" : "F"]
                    def componentes =  configuracoesContaCorrente.componentes.collect{[
                        codigo: newMapConfigComponente[[lote: configuracoesContaCorrente.lote, descricao: configuracoesContaCorrente.descricao, componente: it.propriedade]]?.idComponente ?: null,
                        valor : it.valor
                    ]}
                    // imprimir '1'
                    def idConfiguracao = newMapConfig[[lote: configuracoesContaCorrente.lote, descricao: configuracoesContaCorrente.descricao]]?.idConfiguracao ?: null //? buscando a configuração do conta corrente
                    if(componentes.findAll{!it.codigo}.size() > 0){ //? gerando log de componentes com problemas
                        imprimir "[ERRO] O conta ${fonte.conta.mascara} possui o conta correntes ${configuracoesContaCorrente.descricao}(${configuracoesContaCorrente.lote}) com problemas. Conteúdo : ${componentes.valor.join("|")}"
                    }/*else{
                        imprimir "[SUCESSO] O conta ${fonte.conta.mascara} possui o conta correntes ${configuracoesContaCorrente.descricao}(${configuracoesContaCorrente.lote}) com problemas. Conteúdo : ${componentes.valor.join("|")}"
                    }*/
                    // imprimir '2'
                    tipoLancto = ((cc.saldoAtual > 0) ? "D" : "C")
                    if(newMapItens[key].lanctoItemContaCorrente[idConfiguracao]){
                        countContaCorrente++
                        list = newMapItens[key].lanctoItemContaCorrente[idConfiguracao].contaCorrente
                        list.add("codigo"        : countContaCorrente,
                                 "idConfiguracao": idConfiguracao,
                                 "tipo"          : tipoLancto,
                                 "valor"         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                                 "componentes"   : componentes)
                        newMapItens[key].lanctoItemContaCorrente[idConfiguracao] << [contaCorrente: list]
                    } else {
                        countContaCorrente++
                        list = []
                        list.add("codigo"        : countContaCorrente,
                                 "idConfiguracao": idConfiguracao,
                                 "tipo"          : tipoLancto,
                                 "valor"         : BigDecimal.valueOf(cc.saldoAtual.abs()),
                                 "componentes"   : componentes)
                        newMapItens[key].lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
                    }
                    // imprimir '3'
                }catch(e){
                    imprimir "#ERRO - ${fonte.conta.mascara} - ${cc.contaCorrente.descricao} - ${cc.contaCorrente.lote}"
                }
            }
        }else { // TODO : fazer o de x para de contas aqui
            imprimir ">> Conta deve possuir De x Para -> ".concat(fonte.conta.mascara)
        }
    }
}

// alimentando o map com os itens
newMapLancto[codigoLancamento] << [
        saldoInicial : newMapItens
]


metadados = []
def arrLancamentoItens = [] // variavel que irá armazenar os registros todos de itens para lancamento a serem gerados.
for(lancamento in newMapLancto) {
    for (lanctoItem in lancamento.value.saldoInicial) {
        arrLancamentoItens << [
                codigoItem  : lanctoItem.value.codigoItem,
                tipo        : lanctoItem.value.tipo,
                valor       : Numeros.arredonda(lanctoItem.value.valor.abs(), 2),
                codigoConta : lanctoItem.value.codigoConta,
                historico   : lanctoItem.value.historico
        ]
    }
}

def countArqItens = arrLancamentoItens.collate(1000).size()
def countRegArqItens = arrLancamentoItens.size()
count = 0 
for(itensArq in arrLancamentoItens.collate(1000)){
    count++
    arqItem = ArquivoUtil.arquivoItem(ArquivoUtil.itensArquivoNome(),count) 
    ArquivoUtil.cabecalhoItensSaldoInicial(arqItem.arquivo)
    metadados << [ arquivo : arqItem.nome, tipo : "ITENS"]
    for(item in itensArq) {
        ArquivoUtil.escreverArquivo([
            elementos : item,
            arquivo : arqItem.arquivo
        ])
    }
    Resultado.arquivo(arqItem.arquivo)
}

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

def countArqContaCorrente = arrContaCorrente.collate(1000).size()
def countRegArqContaCorrente = arrContaCorrente.size()
count = 0
for(contaCorrente in arrContaCorrente.sort{it.codigo}.collate(1000)){
    count++
    arqContaCorrente = ArquivoUtil.arquivoContaCorrente(ArquivoUtil.contasCorrentesArquivoNome(),count)
    ArquivoUtil.cabecalhoContasCorrentesSaldoInicial(arqContaCorrente.arquivo)
    metadados << [ arquivo : arqContaCorrente.nome, tipo : "CONTAS_CORRENTES"]
    for(item in contaCorrente) {
        ArquivoUtil.escreverArquivo([
                elementos : item,
                arquivo : arqContaCorrente.arquivo
        ])
    }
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

