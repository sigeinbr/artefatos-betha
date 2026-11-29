// importação dos componentes que serão utilizados para geração das fases e arquivos..
JSONutil = importar 'bth.contabil.utilitarios.escrever.json'
ArquivoUtil =  importar 'bth.contabil.encerramentoinicio.gerar.arquivo'
EncerramentoUtil = importar 'bth.contabil.utilitarios.encerramento.inicio'

def entidade = parametros.entidade.valor;
def exercicio = parametros.exercicio.valor;
def protocolo = contextoExecucao.idProtocolo; // TODO pegar o protocolo de execução.. 
def idFase = parametros.idFase.valor;
def codigoLancamento = 1;
def dataInicial = Datas.data(exercicio,1,1).formatar('yyyy-MM-dd');
def dataFinal = Datas.data(exercicio,12,31).formatar('yyyy-MM-dd');

// CONFIGURAÇÃO DA FASE DE ENCERRAMENTO
def idPlanoContas = EncerramentoUtil.getPlanoContas(entidade,exercicio)
def newMapConfig = EncerramentoUtil.getConfigContaCorrente(entidade,exercicio)
def newMapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade,exercicio)
def newMapRelacContaCorrente = EncerramentoUtil.getContasRelacContaCorrente([idPlanoContas: idPlanoContas, entidade: entidade, exercicio: exercicio])

// TODO :( voltar e fazer ) No caso do encerramento dos contas correntes das contas contábeis 8912103 e 8912106, os contas correntes não devem ser lançados na conta contábil destino '7912100000000000000'.

def mapContraPartidas = [:] // mapa que irá armazenar os dados das contas que receberão saldo (id,mascara,descrição..)
def final mascarasEncerradas = ["811110102","811110104","811110106","811110108","811110110","811110112","811110114","811110116","811110199","811110202","811110204","811110206","811110208","811110210","811110212","811110214","811110216","811110299","811110302","811110304","811110306","811110399","811110402","811110404","811110406","811110499","811210104","811210108","811210109","811210110","811210112","811210204","811210208","811210209","811210210","811219904","811219908","811219909","811219910","811310102","811310202","811310302","811310402","811310502","811310803","811319902","8119102"  ,"812110103","812110106","812110109","812110112","812110115","812110118","812110121","812110203","812110206","812110209","812110212","812110215","812110218","812110221","812110303","812110306","812110309","812110312","812110403","812110406","812110409","812110412","812210104","812210108","812210109","812210110","812210112","812210204","812210208","812210209","812210210","812219904","812219908","812219909","812219910","812310102","812310202","812310302","812310402","812310502","812310602","812310702","812310802","812310804","812310806","812310903","812319902","8129102","8322","8324","8325","8512","8524","8526","8531","85324","8535","8912103","8912106","8912202","8932"] // declarando uma constante com as mascaras reduzidas que serão encerradas..
def final mascaraContraPartidaAnalitica = [
  "7111101010000000000","7111101020000000000","7111101030000000000","7111101040000000000","7111101050000000000","7111101060000000000",
  "7111101070000000000","7111101080000000000","7111101990000000000","7111102010000000000","7111102020000000000","7111102030000000000",
  "7111102040000000000","7111102050000000000","7111102060000000000","7111102070000000000","7111102080000000000","7111102990000000000",
  "7111103010000000000","7111103020000000000","7111103030000000000","7111103040000000000","7111104010000000000","7111104020000000000",
  "7111104030000000000","7111104990000000000","7112101000000000000","7112102000000000000","7112199000000000000","7113101000000000000",
  "7113102000000000000","7113103000000000000","7113104000000000000","7113105000000000000","7113108000000000000","7113199000000000000",
  "7119000000000000000","7121101010000000000","7121101020000000000","7121101030000000000","7121101040000000000","7121101050000000000",
  "7121101060000000000","7121101990000000000","7121102010000000000","7121102020000000000","7121102030000000000","7121102040000000000",
  "7121102050000000000","7121102060000000000","7121102990000000000","7121103010000000000","7121103020000000000","7121103030000000000",
  "7121103040000000000","7121104010000000000","7121104020000000000","7121104030000000000","7121104990000000000","7122101000000000000",
  "7122102000000000000","7122199000000000000","7123101000000000000","7123102000000000000","7123103000000000000","7123104000000000000",
  "7123105000000000000","7123106000000000000","7123107000000000000","7123108010000000000","7123108020000000000","7123108030000000000",
  "7123109000000000000","7123199000000000000","7129000000000000000","7211100000000000000","7321100000000000000","7321200000000000000",
  "7510000000000000000","7520000000000000000","7531000000000000000","7532000000000000000","7533000000000000000","7534000000000000000",
  "7535000000000000000","7912100000000000000","7912200000000000000","7930000000000000000","7211300000000000000","7211200000000000000",
  "7211100000000000000"
] // constante onde fica mascaras que receberão o saldo das contas encerradas...

def final historicoLancamento = "Encerramento de exercício: encerramento da execução dos grupos de controle."

// função que recebe o roteiro contabil do encerramento a ser feito...
def roterioContabil = { roteiro ->
  mascRetorno = ""
  switch(roteiro) {
    case {it.expressao(~/^811110102.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111101010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110104.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111101020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110106.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111101030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110108.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111101040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110110.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111101050000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111101060000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110114.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111101070000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110116.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111101080000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110199.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111101990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110202.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111102010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110204.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111102020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110206.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111102030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110208.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111102040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110210.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111102050000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110212.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111102060000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110214.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111102070000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110216.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111102080000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110299.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111102990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110302.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111103010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110304.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111103020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110306.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111103030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110399.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111103040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110402.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111104010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110404.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111104020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110406.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111104030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811110499.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111104990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811210104.*|^811210108.*|^811210109.*|^811210110.*|^811210112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7112101000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811210204.*|^811210208.*|^811210209.*|^811210210.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7112102000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811219904.*|^811219908.*|^811219909.*|^811219910.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7112199000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811310102.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7113101000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811310202.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7113102000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811310302.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7113103000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811310402.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7113104000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811310502.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7113105000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811310803.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7113108000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811319902.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7113199000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8119102.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7119000000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110103.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121101010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110106.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121101020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110109.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121101030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121101040000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110115.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121101050000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110118.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121101060000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110121.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121101990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110203.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121102010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110206.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121102020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110209.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121102030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110212.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121102040000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110215.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121102050000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110218.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121102060000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110221.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121102990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110303.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121103010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110306.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121103020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110309.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121103030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110312.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121103040000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110403.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121104010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110406.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121104020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110409.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121104030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110412.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121104990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812210104*|^812210108.*|^812210109.*|^812210110.*|^812210112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7122101000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812210204*|^812210208.*|^812210209.*|^812210210.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7122102000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812219904*|^812219908.*|^812219909.*|^812219910.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7122199000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812310102.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7123101000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812310202.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7123102000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812310302.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7123103000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812310402.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7123104000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812310502.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7123105000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812310602.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7123106000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812310702.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7123107000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812310802.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7123108010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812310804.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7123108020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812310806.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7123108030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812310903.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7123109000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812319902.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7123199000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8129102.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7129000000000000000"].dadosConta ; break ;
    // case {it.expressao(~/^82114.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7211100000000000000"].dadosConta ; break ;
    case {it.expressao(~/^83221.*|^83241.*|^83251.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7321100000000000000"].dadosConta ; break ;
    case {it.expressao(~/^83222.*|^83242.*|^83252.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7321200000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8512.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7510000000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8524.*|^8526.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7520000000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8531.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7531000000000000000"].dadosConta ; break ;
    case {it.expressao(~/^85324.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7532000000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8535.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7535000000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8912103.*|^8912106.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7912100000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8912202.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7912200000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8932.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7930000000000000000"].dadosConta ; break ;
    default: "" ;
  }
  return mascRetorno
}

// função que tratará as particularidades de contas correntes que possam existir nas fazes..
def setParameterContaCorrente  = { param ->
  retorno = null
  switch(param){
    //* @CON-113025: Removida codição de descarte pois existe o Conta Corrente PO configurado para a conta 79
    // case {it.mascara.expressao(~/^7912[12].*/).encontrouPadrao()} :
    //     retorno = [abort : true];
    // break ;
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
  fonteConta = fonteConta.busca(campos: "mascara,id,mascaraFormatada,mascaraFormatadaReduzida", criterio: criterioConta)
  for(conta in fonteConta){
    dadosConta = []
    dadosConta << [idConta: conta.id, mascara: conta.mascara , mascaraFormatada: conta.mascaraFormatada, mascaraReduzida: conta.mascaraFormatadaReduzida.replace('.','')]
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
mapProblemas = [:] // chave será o id da conta
aux = 0

//! Adicionando por meio do chamado CON-130247

def configRecursos = Dados.contabilidade.v1.parametrosOrcamentarios.busca(
  campos: "exercicio(ano), configRecurso(id)",
  criterio: "exercicio.ano = ${exercicio}",
  primeiro: true
)?.configRecurso?.id?:null

def mapRecursos = [:];
Dados.contabilidade.v1.recursos.busca(
  campos: "numero,id,descricao,tipo",
  criterio: "configuracao.id = ${configRecursos}").each{
  mapRecursos[it.numero] = [tipo:it.tipo]
}

criterioFonte82114 = "conta.tipo = 'A' and conta.mascara like '82114*'"
fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteComSaldo
fonteBalancete = fonteBalancete.busca(
  campos: "conta(id,mascara,mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao,propriedade,valor), lote), saldoAtual), saldoAnterior,saldoAtual,totalCredito,totalDebito",
  criterio: criterioFonte82114 .concat(" and identificacao.tipo <> 'E'"),
  parametros: param,
  ordenacao: "conta.mascara asc");

for(fonte in fonteBalancete){
  //* 82114 - requisito alterado CON-66442
  countItem++ // incrementando o item do lançamento
    groupByCC = fonte.contasCorrentes.groupBy{it.contaCorrente.lote}
  def lLotes = groupByCC.keySet()
  vlTotal = lLotes.contains("Gerencial") ? groupByCC["Gerencial"].saldoAtual.sum() : groupByCC[lLotes[0]].saldoAtual.sum()
  tipoLancto = ((vlTotal > 0) ? "C" : "D")
  
  itens = [
    codigoLancto: 1,
    codigoItem  : countItem,
    par         : 0,
    codigoConta : fonte.conta.id,
    mascara     : fonte.conta.mascaraFormatada,
    tipo        : tipoLancto,
    valor       : BigDecimal.valueOf(vlTotal.abs()),
    lanctoItemContaCorrente: [:]
  ]
  
  for(cc in fonte.contasCorrentes){ //? Alimentando a fonte 82114??
    idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null
    componentes = []
    for(comp in cc.contaCorrente.componentes.sort{ it.posicao }) { // formando os dados do conta corrente
      componentes << [
        codigo: newMapConfigComponente[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao, componente: comp.propriedade]]?.idComponente ?: null,
        valor : comp.valor
      ]
    }
    tipoLancto = ((cc.saldoAtual > 0) ? "C" : "D")
    if(!itens.lanctoItemContaCorrente[idConfiguracao]){
      countContaCorrente++
        list = []
      list.add([
        codigo        : countContaCorrente,
        idConfiguracao: idConfiguracao,
        tipo          : tipoLancto,
        valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
        componentes   : componentes
      ])
      itens.lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
    }else{
      countContaCorrente++
        list = itens.lanctoItemContaCorrente[idConfiguracao].contaCorrente
      list << [
        codigo        : countContaCorrente,
        idConfiguracao: idConfiguracao,
        tipo          : tipoLancto,
        valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
        componentes   : componentes
      ]
    }
  }
  
  if(!newMapItens[fonte.conta.id]){
    newItens = []
    newItens.add(itens)
    newMapItens[fonte.conta.id] = [lancamentoItem: newItens]
  }else {
    newItens = newMapItens[fonte.conta.id].lancamentoItem
    newItens.add(itens)
    newMapItens[fonte.conta.id] << [lancamentoItem: newItens]
  }
  
  def array72111 = [];
  def array72112 = [];
  def array72113 = [];
  def defaultItens = [];
  
  lancamentosContasCorrentes = fonte.contasCorrentes.groupBy{it.contaCorrente.lote}
  // for(lote in lancamentosContasCorrentes.keySet()){
  //   println "Lote: ${lote} - Saldos: ${lancamentosContasCorrentes[lote].saldoAtual.sum()} - ${lancamentosContasCorrentes[lote].size()}"
  // }
  // continue
  //? Alimentando as contas contra partida e seus contas correntes
  if(!(fonte.conta.mascara.take(7) in ["8211402","8211403"])){ // @CON-73560: Req 4.1
    //? Classificando os lançamentos por tipo de recurso
    for(map in lancamentosContasCorrentes){
      for(it in map.value){
        def NUMERO_RECURSO = null;
        if(map.key == "SICONFI"){
          NUMERO_RECURSO = it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Fonte/Destinação"}.valor
        }else{
          NUMERO_RECURSO = it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Núm. recurso"}.valor
        }
        // println "NUMERO_RECURSO: ${NUMERO_RECURSO}"
        if(map.key != "SICONFI" && !mapRecursos[NUMERO_RECURSO]){
          imprimir "O recurso ${NUMERO_RECURSO} não existe na configuração de recurso para o exercício ${exercicio}!"
          continue;
        }
        if(map.key == "Gerencial"){          
          mapRecursos[NUMERO_RECURSO]?.tipo == "ORDINARIO" ? array72111.add(it) : array72112.add(it);
        }else if(map.key == "SICONFI"){
          NUMERO_RECURSO in ["1500","2500","1501","2501","1502","2502"] ? array72111.add(it) : array72112.add(it);
        }else{
          array72112.add(it);
        }
      }
    }
    //? Debugando lancamentos
    // println "Array 72111: ${array72111.size()} itens"
    // def gb72111 = array72111.groupBy{it.contaCorrente.lote}
    // for(cc in gb72111){
    //   println "- Lote: ${cc.key} - Saldo: ${cc.value.saldoAtual.sum()}"
    // }
    // println "Array 72112: ${array72112.size()} itens"
    // def gb72112 = array72112.groupBy{it.contaCorrente.lote}
    // for(cc in gb72112){
    //   println "- Lote: ${cc.key} - Saldo: ${cc.value.saldoAtual.sum()}"
    // }
    //* 72111
    if(array72111.size() > 0){
      //? Cria lançamento de contra partida para a fonta 72111
      def roteiro = mapContraPartidas["7211100000000000000"].dadosConta.find{it};
      countItem++ // incrementando o item do lançamento
      groupByCC = array72111.groupBy{it.contaCorrente.lote}
      lLotes = groupByCC.keySet()
      vlTotal = lLotes.contains("Gerencial") ? groupByCC["Gerencial"].saldoAtual.sum() : groupByCC[lLotes[0]].saldoAtual.sum()
      tipoLancto = ((vlTotal > 0) ? "C" : "D")
      // println "Total 72111: ${vlTotal} - Tipo: ${tipoLancto} - ${roteiro}"
      itens = [
        codigoLancto: 1,
        codigoItem  : countItem,
        par         : 0,
        codigoConta : roteiro?.idConta,
        mascara     : fonte.conta.mascaraFormatada,
        tipo        : EncerramentoUtil.inverteTipoLancto(tipoLancto),
        valor       : BigDecimal.valueOf(vlTotal.abs()), 
        lanctoItemContaCorrente: [:]
      ]
      
      for(cc in array72111){
        // verificar se existe parametrização extra de conta corrente
        parameterContaCorrente = null
        if(roteiro?.mascaraReduzida){
          for(i = roteiro?.mascaraReduzida.length(); i >= 1; i--){
            def key = roteiro?.mascaraReduzida.take(i);
            if(newMapRelacContaCorrente[key] && 
               newMapRelacContaCorrente[key].findAll{
                 it.lote == cc.contaCorrente.lote && 
                   it.descricao == cc.contaCorrente.descricao
               }.size() > 0){
              parameterContaCorrente = null;
              break;
            }else{
              parameterContaCorrente = ["abort": true]
            }
          }
        }
        if((parameterContaCorrente?.abort?:null) == true){
          continue;
        }
        idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null
        componentes = []
        for(comp in cc.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
          componentes << [
            codigo: newMapConfigComponente[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao, componente: comp.propriedade]]?.idComponente ?: null,
            valor : comp.valor
          ]
        }
        tipoLancto = ((cc.saldoAtual > 0) ? "C" : "D") 
        if(!itens.lanctoItemContaCorrente[idConfiguracao]){
          countContaCorrente++
            list = []
          list.add([
            codigo        : countContaCorrente,
            idConfiguracao: idConfiguracao,
            tipo          : EncerramentoUtil.inverteTipoLancto(tipoLancto),
            valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
            componentes   : componentes
          ])
          itens.lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
        }else{
          countContaCorrente++
            list = itens.lanctoItemContaCorrente[idConfiguracao].contaCorrente
          list << [
            codigo        : countContaCorrente,
            idConfiguracao: idConfiguracao,
            tipo          : EncerramentoUtil.inverteTipoLancto(tipoLancto),
            valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
            componentes   : componentes
          ]
        }
        
      }
      if(itens.lanctoItemContaCorrente.size() > 0){
        if(!newMapItens[roteiro?.idConta]){
          newItens = []
          newItens.add(itens)
          newMapItens[roteiro?.idConta] = [lancamentoItem: newItens]
        }else {
          newItens = newMapItens[roteiro?.idConta].lancamentoItem
          newItens.add(itens)
          newMapItens[roteiro?.idConta] << [lancamentoItem: newItens]
        }
      }
    }
    // continue
    //* 72112
    if(array72112.size() > 0){
      //? Cria lançamento de contra partida para a fonta 72111
      def roteiro = mapContraPartidas["7211200000000000000"].dadosConta.find{it};
      countItem++ // incrementando o item do lançamento
      groupByCC = array72112.groupBy{it.contaCorrente.lote}
      lLotes = groupByCC.keySet()
      vlTotal = lLotes.contains("Gerencial") ? groupByCC["Gerencial"].saldoAtual.sum() : groupByCC[lLotes[0]].saldoAtual.sum()
      tipoLancto = ((vlTotal > 0) ? "C" : "D")
      // println "Total 72112: ${vlTotal} - Tipo: ${tipoLancto} - ${roteiro}"
      itens = [
        codigoLancto: 1,
        codigoItem  : countItem,
        par         : 0,
        codigoConta : roteiro?.idConta,
        mascara     : fonte.conta.mascaraFormatada,
        tipo        : EncerramentoUtil.inverteTipoLancto(tipoLancto),
        valor       : BigDecimal.valueOf(vlTotal.abs()), 
        lanctoItemContaCorrente: [:]
      ]
      
      for(cc in array72112){
        // verificar se existe parametrização extra de conta corrente
        parameterContaCorrente = null
        if(roteiro?.mascaraReduzida){
          for(i = roteiro?.mascaraReduzida.length(); i >= 1; i--){
            def key = roteiro?.mascaraReduzida.take(i);
            if(newMapRelacContaCorrente[key] && 
               newMapRelacContaCorrente[key].findAll{
                 it.lote == cc.contaCorrente.lote && 
                   it.descricao == cc.contaCorrente.descricao
               }.size() > 0){
              parameterContaCorrente = null;
              break;
            }else{
              parameterContaCorrente = ["abort": true]
            }
          }
        }
        if((parameterContaCorrente?.abort?:null) == true){
          continue;
        }
        idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null
        componentes = []
        for(comp in cc.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
          componentes << [
            codigo: newMapConfigComponente[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao, componente: comp.propriedade]]?.idComponente ?: null,
            valor : comp.valor
          ]
        }
        tipoLancto = ((cc.saldoAtual > 0) ? "C" : "D") 
        if(!itens.lanctoItemContaCorrente[idConfiguracao]){
          countContaCorrente++
            list = []
          list.add([
            codigo        : countContaCorrente,
            idConfiguracao: idConfiguracao,
            tipo          : EncerramentoUtil.inverteTipoLancto(tipoLancto),
            valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
            componentes   : componentes
          ])
          itens.lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
        }else{
          countContaCorrente++
            list = itens.lanctoItemContaCorrente[idConfiguracao].contaCorrente
          list << [
            codigo        : countContaCorrente,
            idConfiguracao: idConfiguracao,
            tipo          : EncerramentoUtil.inverteTipoLancto(tipoLancto),
            valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
            componentes   : componentes
          ]
        }
        
      }
      if(itens.lanctoItemContaCorrente.size() > 0){
        if(!newMapItens[roteiro?.idConta]){
          newItens = []
          newItens.add(itens)
          newMapItens[roteiro?.idConta] = [lancamentoItem: newItens]
        }else {
          newItens = newMapItens[roteiro?.idConta].lancamentoItem
          newItens.add(itens)
          newMapItens[roteiro?.idConta] << [lancamentoItem: newItens]
        }
      }
    }
  }else{
    for(map in lancamentosContasCorrentes){
      for(it in map.value){
        def NUMERO_RECURSO = null;
        if(map.key == "SICONFI"){
          NUMERO_RECURSO = it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Fonte/Destinação"}.valor
        }else{
          NUMERO_RECURSO = it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Núm. recurso"}.valor
        }
        
        if(map.key != "SICONFI" && !mapRecursos[NUMERO_RECURSO]){
          imprimir "O recurso ${NUMERO_RECURSO} não existe na configuração de recurso para o exercício ${exercicio}!"
          continue;
        }
        array72113.add(it);
      }
    }
    
    //* 72113
    //? Cria lançamento de contra partida para a fonta 72113
    def roteiro = mapContraPartidas["7211300000000000000"].dadosConta.find{it};
    countItem++ // incrementando o item do lançamento
    groupByCC = array72113.groupBy{it.contaCorrente.lote}
    lLotes = groupByCC.keySet()
    vlTotal = lLotes.contains("Gerencial") ? groupByCC["Gerencial"].saldoAtual.sum() : groupByCC[lLotes[0]].saldoAtual.sum()
    tipoLancto = ((vlTotal > 0) ? "C" : "D")
    // println "Total 72113: ${vlTotal} - Tipo: ${tipoLancto} - ${roteiro}"
    itens = [
      codigoLancto: 1,
      codigoItem  : countItem,
      par         : 0,
      codigoConta : roteiro?.idConta,
      mascara     : fonte.conta.mascaraFormatada,
      tipo        : EncerramentoUtil.inverteTipoLancto(tipoLancto),
      valor       : BigDecimal.valueOf(vlTotal.abs()), 
      lanctoItemContaCorrente: [:]
    ]
    
    for(cc in array72113){
      // verificar se existe parametrização extra de conta corrente
      parameterContaCorrente = null
      if(roteiro?.mascaraReduzida){
        for(i = roteiro?.mascaraReduzida.length(); i >= 1; i--){
          def key = roteiro?.mascaraReduzida.take(i);
          if(newMapRelacContaCorrente[key] && 
             newMapRelacContaCorrente[key].findAll{
               it.lote == cc.contaCorrente.lote && 
                 it.descricao == cc.contaCorrente.descricao
             }.size() > 0){
            parameterContaCorrente = null;
            break;
          }else{
            parameterContaCorrente = ["abort": true]
          }
        }
      }
      if((parameterContaCorrente?.abort?:null) == true){
        continue;
      }
      idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null
      componentes = []
      for(comp in cc.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
        componentes << [
          codigo: newMapConfigComponente[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao, componente: comp.propriedade]]?.idComponente ?: null,
          valor : comp.valor
        ]
      }
      tipoLancto = ((cc.saldoAtual > 0) ? "C" : "D") 
      if(!itens.lanctoItemContaCorrente[idConfiguracao]){
        countContaCorrente++
          list = []
        list.add([
          codigo        : countContaCorrente,
          idConfiguracao: idConfiguracao,
          tipo          : EncerramentoUtil.inverteTipoLancto(tipoLancto),
          valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
          componentes   : componentes
        ])
        itens.lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
      }else{
        countContaCorrente++
          list = itens.lanctoItemContaCorrente[idConfiguracao].contaCorrente
        list << [
          codigo        : countContaCorrente,
          idConfiguracao: idConfiguracao,
          tipo          : EncerramentoUtil.inverteTipoLancto(tipoLancto),
          valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
          componentes   : componentes
        ]
      }
      
    }
    if(itens.lanctoItemContaCorrente.size() > 0){
      if(!newMapItens[roteiro?.idConta]){
        newItens = []
        newItens.add(itens)
        newMapItens[roteiro?.idConta] = [lancamentoItem: newItens]
      }else {
        newItens = newMapItens[roteiro?.idConta].lancamentoItem
        newItens.add(itens)
        newMapItens[roteiro?.idConta] << [lancamentoItem: newItens]
      }
    }
  }
}

// return 

fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrente
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual)" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara desc");
for(fonte in fonteBalancete){
  if(!mapSaldoConta[fonte.conta.id]){
    println "Conta não possui saldo zerado: ${fonte.conta.mascara}"
    continue
  }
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

fonteBalancete = Dados.contabilidade.v1.balanceteDinamico
fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel), saldoAtual" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara asc");
for(fonte in fonteBalancete){
  if(mapProblemas[fonte.conta.id]) continue ; // eliminando as contas que possuem saldo zero..
  def roteiro = roterioContabil(fonte.conta.mascara)
  def itens = []
  isMultiploRoteiro = roteiro.size() > 1 ? true : false
  itens = []
  for(i in 1..2) {
    countItem++ // incrementando o item do lançamento
      tipoLancto =  ((fonte.saldoAtual > 0) ? "C" : "D")
    itens << [
      codigoLancto   : 1,
      codigoItem     : countItem,
      par            : 0,
      codigoConta    : (i == 1) ? fonte.conta.id : roteiro[0]?.idConta ,
      mascara        : (i == 1 ) ? fonte.conta.mascaraFormatada : roteiro[0]?.mascaraFormatada,
      mascaraReduzida: (i == 1 ) ? false : roteiro[0]?.mascaraReduzida,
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
      
      // verificar se existe parametrização extra de conta corrente
      parameterContaCorrente = null
      if(insert.mascaraReduzida){
        for(i = insert.mascaraReduzida.length(); i >= 1; i--) {
          def key = insert.mascaraReduzida.take(i)
          // imprimir "key : $key"
          if(newMapRelacContaCorrente[key] && 
             newMapRelacContaCorrente[key].findAll{
               it.lote == cc.contaCorrente.lote &&
                 it.descricao == cc.contaCorrente.descricao
             }.size() > 0){
            parameterContaCorrente = setParameterContaCorrente([
              mascara: insert.mascara.replace('.',''),
              lote: cc.contaCorrente.lote,
              descricao: cc.contaCorrente.descricao,
              configCC: newMapConfig,
              configCCComp: newMapConfigComponente,
              comp: cc.contaCorrente.componentes
            ])
            break;
          }else{
            parameterContaCorrente = ["abort": true]
          }
        }
      }else{
        parameterContaCorrente = setParameterContaCorrente([
          mascara: insert.mascara.replace('.',''),
          lote: cc.contaCorrente.lote,
          descricao: cc.contaCorrente.descricao,
          configCC: newMapConfig,
          configCCComp: newMapConfigComponente,
          comp: cc.contaCorrente.componentes
        ])
      }
      if(parameterContaCorrente != null){
        if((parameterContaCorrente?.abort?:null) == true){ continue ; }
        idConfiguracao = parameterContaCorrente.idConfiguracao
        componentes = parameterContaCorrente.comp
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
    for(item in lanctoItem.value.lancamentoItem.findAll{ it -> it.valor != 0 }) {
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