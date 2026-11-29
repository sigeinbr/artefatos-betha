def REVENDA = Dados.suite.licenciamento.v1.entidades.busca(campos: "revenda(id, nome, email, cnpj), id, nome, cnpj, sigla",criterio : "id = ${contextoExecucao.idEntidade}",primeiro:true)?.revenda?.nome?:"N/A"
isRevendaSolucao = REVENDA in ["Solução Tecnologia de Gestão Pública"]
def entidade = parametros.entidade.valor
def exercicio = parametros.exercicio.valor
def protocolo = contextoExecucao.idProtocolo // TODO pegar o protocolo de execução.. 
def idFase = parametros.idFase.valor
def codigoLancamento = 1
def dataInicial = Datas.data(exercicio,1,1).formatar('yyyy-MM-dd');
def dataFinal = Datas.data(exercicio,12,31).formatar('yyyy-MM-dd');

def configRecursos = Dados.contabilidade.v1.parametrosOrcamentarios.busca(
  campos: "exercicio(ano), configRecurso(id)",
  criterio : "exercicio.ano = ${exercicio}",
  primeiro : true
)?.configRecurso?.id?:null

def mapRecursos = [:]
Dados.contabilidade.v1.recursos.busca(
  campos: "numero, id, descricao, tipo", 
  criterio : "configuracao.id = ${configRecursos}").each{ 
  mapRecursos[it.numero] = [tipo:it.tipo]
}

// importação dos componentes que serão utilizados para geração das fases e arquivos..
JSONutil = importar 'bth.contabil.utilitarios.escrever.json'
EncerramentoUtil = importar 'bth.contabil.utilitarios.encerramento.inicio'
ArquivoUtil =  importar 'bth.contabil.encerramentoinicio.gerar.arquivo'

// CONFIGURAÇÃO DA FASE DE ENCERRAMENTO
//imprimir "Entidade : ".concat(String.valueOf(entidade)) // subtituir pelo parametro entidade
//imprimir "Exercício : ".concat(String.valueOf(exercicio)) // subtituir pelo parametro exercicio
//idPlanoContas = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id ="+ entidade + " and exercicio.ano = " + exercicio, campos: "configuracao.id", primeiro : true)?.configuracao?.id?:null
idPlanoContas = EncerramentoUtil.getPlanoContas(entidade,exercicio)
newMapRelacContaCorrente = EncerramentoUtil.getContasRelacContaCorrente([idPlanoContas : idPlanoContas , entidade :entidade , exercicio: exercicio])

def mapContraPartidas = [:] // mapa que irá armazenar os dados das contas que receberão saldo (id,mascara,descrição..)
def final mascarasEncerradas = [
  "811110102","811110104","811110106","811110108","811110110","811110112","811110114","811110116","811110199","811110202","811110204","811110206","811110208","811110210","811110212","811110214","811110216","811110299","811110302","811110304",
  "811110306","811110399","811110402","811110404","811110406","811110499","811120102","811120104","811120106","811120108","811120110","811120112","811120114","811120116","811120199","811120202","811120204","811120206","811120208","811120210",
  "811120212","811120214","811120216","811120299","811120302","811120304","811120306","811120399","811120402","811120404","811120406","811120499","811130102","811130104","811130106","811130108","811130110","811130112","811130114","811130116",
  "811130199","811130202","811130204","811130206","811130208","811130210","811130212","811130214","811130216","811130299","811130302","811130304","811130306","811130399","811130402","811130404","811130406","811130499","811140102","811140104",
  "811140106","811140108","811140110","811140112","811140114","811140116","811140199","811140202","811140204","811140206","811140208","811140210","811140212","811140214","811140216","811140299","811140302","811140304","811140306","811140399",
  "811140402","811140404","811140406","811140499","811150102","811150104","811150106","811150108","811150110","811150112","811150114","811150116","811150199","811150202","811150204","811150206","811150208","811150210","811150212","811150214",
  "811150216","811150299","811150302","811150304","811150306","811150399","811150402","811150404","811150406","811150499","811210104","811210108","811210109","811210110","811210112","811210204","811210208","811210209","811210210","811219904",
  "811219908","811219909","811219910","811310102","811310202","811310302","811310402","811310502","811310803","811319903","812110103","812110106","812110109","812110112","812110115","812110118","812110123","812110121","812110203","812110206",
  "812110209","812110212","812110215","812110218","812110221","812110303","812110306","812110309","812110312","812110403","812110406","812110409","812110412","812120103","812120106","812120109","812120112","812120115","812120118","812120123",
  "812120121","812120203","812120206","812120209","812120212","812120215","812120218","812120221","812120303","812120306","812120309","812120312","812120403","812120406","812120409","812120412","812130103","812130106","812130109","812130112",
  "812130115","812130118","812130123","812130121","812130203","812130206","812130209","812130212","812130215","812130218","812130221","812130303","812130306","812130309","812130312","812130403","812130406","812130409","812130412","812140103",
  "812140106","812140109","812140112","812140115","812140118","812140123","812140121","812140203","812140206","812140209","812140212","812140215","812140218","812140221","812140303","812140306","812140309","812140312","812140403","812140406",
  "812140409","812140412","812150103","812150106","812150109","812150112","812150115","812150118","812150123","812150121","812150203","812150206","812150209","812150212","812150215","812150218","812150221","812150303","812150306","812150309",
  "812150312","812150403","812150406","812150409","812150412","812210104","812210108","812210109","812210110","812210112","812210204","812210208","812210209","812210210","812219904","812219908","812219909","812219910","812310102","812310202",
  "812310302","812310402","812310502","812310602","812310702","812310802","812310804","812310806","812310903","812319903","8312101","8313101","8312102","8313102","8312103","8313103","8312201","8313201","83221","8324101",
  "8324102","8325101","8325102","83222","8324201","8324202","8325201","8325202","8525","8526","8912103","8912106","8912202","85324",
] // declarando uma constante com as mascaras reduzidas que serão encerradas..
def final mascaraContraPartidaAnalitica = [
  "7111101010000000000","7111101020000000000","7111101030000000000","7111101040000000000","7111101050000000000","7111101060000000000",
  "7111101070000000000","7111101080000000000","7111101990000000000","7111102010000000000","7111102020000000000","7111102030000000000",
  "7111102040000000000","7111102050000000000","7111102060000000000","7111102070000000000","7111102080000000000","7111102990000000000",
  "7111103010000000000","7111103020000000000","7111103030000000000","7111103040000000000","7111104010000000000","7111104020000000000",
  "7111104030000000000","7111104990000000000","7111201010000000000","7111201020000000000","7111201030000000000","7111201040000000000",
  "7111201050000000000","7111201060000000000","7111201070000000000","7111201080000000000","7111201990000000000","7111202010000000000",
  "7111202020000000000","7111202030000000000","7111202040000000000","7111202050000000000","7111202060000000000","7111202070000000000",
  "7111202080000000000","7111202990000000000","7111203010000000000","7111203020000000000","7111203030000000000","7111203040000000000",
  "7111204010000000000","7111204020000000000","7111204030000000000","7111204990000000000","7111301010000000000","7111301020000000000",
  "7111301030000000000","7111301040000000000","7111301050000000000","7111301060000000000","7111301070000000000","7111301080000000000",
  "7111301990000000000","7111302010000000000","7111302020000000000","7111302030000000000","7111302040000000000","7111302050000000000",
  "7111302060000000000","7111302070000000000","7111302080000000000","7111302990000000000","7111303010000000000","7111303020000000000",
  "7111303030000000000","7111303040000000000","7111304010000000000","7111304020000000000","7111304030000000000","7111304990000000000",
  "7111401010000000000","7111401020000000000","7111401030000000000","7111401040000000000","7111401050000000000","7111401060000000000",
  "7111401070000000000","7111401080000000000","7111401990000000000","7111402010000000000","7111402020000000000","7111402030000000000",
  "7111402040000000000","7111402050000000000","7111402060000000000","7111402070000000000","7111402080000000000","7111402990000000000",
  "7111403010000000000","7111403020000000000","7111403030000000000","7111403040000000000","7111404010000000000","7111404020000000000",
  "7111404030000000000","7111404990000000000","7111501010000000000","7111501020000000000","7111501030000000000","7111501040000000000",
  "7111501050000000000","7111501060000000000","7111501070000000000","7111501080000000000","7111501990000000000","7111502010000000000",
  "7111502020000000000","7111502030000000000","7111502040000000000","7111502050000000000","7111502060000000000","7111502070000000000",
  "7111502080000000000","7111502990000000000","7111503010000000000","7111503020000000000","7111503030000000000","7111503040000000000",
  "7111504010000000000","7111504020000000000","7111504030000000000","7111504990000000000","7112101000000000000","7112102000000000000",
  "7112199000000000000","7113101000000000000","7113102000000000000","7113103000000000000","7113104000000000000","7113105000000000000",
  "7113108000000000000","7113199000000000000","7121101010000000000","7121101020000000000","7121101030000000000","7121101040000000000",
  "7121101050000000000","7121101060000000000","7121101070000000000","7121101990000000000","7121102010000000000","7121102020000000000",
  "7121102030000000000","7121102040000000000","7121102050000000000","7121102060000000000","7121102990000000000","7121103010000000000",
  "7121103020000000000","7121103030000000000","7121103040000000000","7121104010000000000","7121104020000000000","7121104030000000000",
  "7121104990000000000","7121201010000000000","7121201020000000000","7121201030000000000","7121201040000000000","7121201050000000000",
  "7121201060000000000","7121201070000000000","7121201990000000000","7121202010000000000","7121202020000000000","7121202030000000000",
  "7121202040000000000","7121202050000000000","7121202060000000000","7121202990000000000","7121203010000000000","7121203020000000000",
  "7121203030000000000","7121203990000000000","7121204010000000000","7121204020000000000","7121204030000000000","7121204990000000000",
  "7121301010000000000","7121301020000000000","7121301030000000000","7121301040000000000","7121301050000000000","7121301060000000000",
  "7121301070000000000","7121301990000000000","7121302010000000000","7121302020000000000","7121302030000000000","7121302040000000000",
  "7121302050000000000","7121302060000000000","7121302990000000000","7121303010000000000","7121303020000000000","7121303030000000000",
  "7121303990000000000","7121304010000000000","7121304020000000000","7121304030000000000","7121304990000000000","7121401010000000000",
  "7121401020000000000","7121401030000000000","7121401040000000000","7121401050000000000","7121401060000000000","7121401070000000000",
  "7121401990000000000","7121402010000000000","7121402020000000000","7121402030000000000","7121402040000000000","7121402050000000000",
  "7121402060000000000","7121402990000000000","7121403010000000000","7121403020000000000","7121403030000000000","7121403990000000000",
  "7121404010000000000","7121404020000000000","7121404030000000000","7121404990000000000","7121501010000000000","7121501020000000000",
  "7121501030000000000","7121501040000000000","7121501050000000000","7121501060000000000","7121501070000000000","7121501990000000000",
  "7121502010000000000","7121502020000000000","7121502030000000000","7121502040000000000","7121502050000000000","7121502060000000000",
  "7121502990000000000","7121503010000000000","7121503020000000000","7121503030000000000","7121503990000000000","7121504010000000000",
  "7121504020000000000","7121504030000000000","7121504990000000000","7122101000000000000","7122102000000000000","7122199000000000000",
  "7123101000000000000","7123102000000000000","7123103000000000000","7123104000000000000","7123105000000000000","7123106000000000000",
  "7123107000000000000","7123108010000000000","7123108020000000000","7123108030000000000","7123109000000000000","7123199000000000000",
  "7211100000000000000","7211200000000000000","7211300000000000000","7311101000000000000","7311102000000000000","7311103000000000000",
  "7311201000000000000","7321100000000000000","7321200000000000000","7520000000000000000","7912100000000000000","7912200000000000000",
  "7532000000000000000"
] // constante onde fica mascaras que receberão o saldo das contas encerradas...
def final historicoLancamento = "Encerramento de exercício: encerramento da execução dos grupos de controle."
// buscando as configurações dos contas correntes
def newMapConfigComponente = EncerramentoUtil.getConfigContaCorrenteComponente(entidade,exercicio)
def newMapConfig = EncerramentoUtil.getConfigContaCorrente(entidade,exercicio)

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
    case {it.expressao(~/^811120102.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111201010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120104.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111201020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120106.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111201030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120108.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111201040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120110.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111201050000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111201060000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120114.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111201070000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120116.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111201080000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120199.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111201990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120202.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111202010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120204.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111202020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120206.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111202030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120208.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111202040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120210.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111202050000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120212.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111202060000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120214.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111202070000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120216.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111202080000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120299.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111202990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120302.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111203010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120304.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111203020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120306.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111203030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120399.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111203040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120402.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111204010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120404.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111204020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120406.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111204030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811120499.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111204990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130102.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111301010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130104.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111301020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130106.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111301030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130108.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111301040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130110.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111301050000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111301060000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130114.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111301070000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130116.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111301080000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130199.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111301990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130202.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111302010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130204.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111302020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130206.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111302030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130208.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111302040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130210.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111302050000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130212.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111302060000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130214.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111302070000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130216.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111302080000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130299.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111302990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130302.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111303010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130304.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111303020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130306.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111303030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130399.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111303040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130402.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111304010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130404.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111304020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130406.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111304030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811130499.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111304990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140102.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111401010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140104.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111401020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140106.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111401030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140108.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111401040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140110.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111401050000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111401060000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140114.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111401070000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140116.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111401080000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140199.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111401990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140202.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111402010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140204.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111402020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140206.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111402030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140208.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111402040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140210.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111402050000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140212.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111402060000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140214.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111402070000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140216.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111402080000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140299.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111402990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140302.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111403010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140304.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111403020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140306.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111403030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140399.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111403040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140402.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111404010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140404.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111404020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140406.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111404030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811140499.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111404990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150102.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111501010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150104.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111501020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150106.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111501030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150108.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111501040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150110.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111501050000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111501060000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150114.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111501070000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150116.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111501080000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150199.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111501990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150202.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111502010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150204.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111502020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150206.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111502030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150208.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111502040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150210.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111502050000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150212.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111502060000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150214.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111502070000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150216.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111502080000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150299.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111502990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150302.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111503010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150304.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111503020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150306.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111503030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150399.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111503040000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150402.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111504010000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150404.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111504020000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150406.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111504030000000000"].dadosConta ; break ;
    case {it.expressao(~/^811150499.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7111504990000000000"].dadosConta ; break ;
    case {it.expressao(~/^811210104.*|^811210108.*|^811210109.*|^811210110.*|^811210112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7112101000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811210204.*|^811210208.*|^811210209.*|^811210210.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7112102000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811219904.*|^811219908.*|^811219909.*|^811219910.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7112199000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811310102.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7113101000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811310202.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7113102000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811310302.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7113103000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811310402.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7113104000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811310502.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7113105000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811310803.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7113108000000000000"].dadosConta ; break ;
    case {it.expressao(~/^811319903.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7113199000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110103.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121101010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110106.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121101020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110109.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121101030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121101040000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110115.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121101050000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110118.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121101060000000000"].dadosConta ; break ;
    case {it.expressao(~/^812110123.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121101070000000000"].dadosConta ; break ;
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
    case {it.expressao(~/^812120103.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121201010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120106.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121201020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120109.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121201030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121201040000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120115.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121201050000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120118.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121201060000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120123.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121201070000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120121.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121201990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120203.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121202010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120206.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121202020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120209.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121202030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120212.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121202040000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120215.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121202050000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120218.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121202060000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120221.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121202990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120303.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121203010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120306.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121203020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120309.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121203030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120312.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121203990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120403.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121204010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120406.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121204020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120409.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121204030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812120412.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121204990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130103.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121301010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130106.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121301020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130109.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121301030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121301040000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130115.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121301050000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130118.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121301060000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130123.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121301070000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130121.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121301990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130203.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121302010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130206.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121302020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130209.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121302030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130212.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121302040000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130215.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121302050000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130218.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121302060000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130221.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121302990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130303.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121303010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130306.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121303020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130309.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121303030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130312.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121303990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130403.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121304010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130406.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121304020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130409.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121304030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812130412.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121304990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140103.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121401010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140106.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121401020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140109.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121401030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121401040000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140115.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121401050000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140118.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121401060000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140123.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121401070000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140121.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121401990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140203.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121402010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140206.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121402020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140209.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121402030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140212.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121402040000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140215.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121402050000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140218.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121402060000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140221.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121402990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140303.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121403010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140306.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121403020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140309.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121403030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140312.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121403990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140403.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121404010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140406.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121404020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140409.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121404030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812140412.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121404990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150103.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121501010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150106.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121501020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150109.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121501030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121501040000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150115.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121501050000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150118.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121501060000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150123.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121501070000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150121.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121501990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150203.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121502010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150206.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121502020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150209.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121502030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150212.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121502040000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150215.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121502050000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150218.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121502060000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150221.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121502990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150303.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121503010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150306.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121503020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150309.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121503030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150312.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121503990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150403.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121504010000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150406.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121504020000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150409.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121504030000000000"].dadosConta ; break ;
    case {it.expressao(~/^812150412.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7121504990000000000"].dadosConta ; break ;
    case {it.expressao(~/^812210104.*|^812210108.*|^812210109.*|^812210110.*|^812210112.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7122101000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812210204.*|^812210208.*|^812210209.*|^812210210.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7122102000000000000"].dadosConta ; break ;
    case {it.expressao(~/^812219904.*|^812219908.*|^812219909.*|^812219910.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7122199000000000000"].dadosConta ; break ;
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
    case {it.expressao(~/^812319903.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7123199000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8312101.*|^8313101.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7311101000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8312102.*|^8313102.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7311102000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8312103.*|^8313103.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7311103000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8312201.*|^8313201.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7311201000000000000"].dadosConta ; break ;
    case {it.expressao(~/^83221.*|^8324101.*|^8324102.*|^8325101.*|^8325102.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7321100000000000000"].dadosConta ; break ;
    case {it.expressao(~/^83222.*|^8324201.*|^8324202.*|^8325201.*|^8325202.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7321200000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8525.*|^8526.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7520000000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8912103.*|^8912106.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7912100000000000000"].dadosConta ; break ;
    case {it.expressao(~/^8912202.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7912200000000000000"].dadosConta ; break ;
    case {it.expressao(~/^85324.*/).encontrouPadrao()} : mascRetorno = mapContraPartidas["7532000000000000000"].dadosConta ; break ;
    default: "" ;
  }
  return mascRetorno
}

// função que tratará as particularidades de contas correntes que possam existir nas fazes..
def setParameterContaCorrente  = { param ->
  retorno = null
  switch(param){
    case {it.mascara.expressao(~/^7912[12].*/).encontrouPadrao()} :
      retorno = [abort : true];
    break ;
  }
  return retorno
}

// DADOS DO LANCAMENTO
def newMapLancto = [:]
newMapLancto[codigoLancamento] = [
  codigoLancamento : codigoLancamento ,
  historico : historicoLancamento
]

if(mascaraContraPartidaAnalitica.size() > 0) {
  for(page in mascaraContraPartidaAnalitica.collate(25)){
    def criterioConta = "configuracao.id = $idPlanoContas"
    criterioConta += " and mascara in ("
    isBoolean = false
    for(i = 0; i < page.size(); i++){
      criterioConta += "'${page[i]}'"
      if(i != (page.size() -1) ){ criterioConta += ","}
    }
    criterioConta += ")"
    def fonteConta = Dados.contabilidade.v1.contaContabil
    fonteConta = fonteConta.busca(campos: "mascara,id,mascaraFormatada,mascaraFormatadaReduzida", criterio: criterioConta)
    for(conta in fonteConta){
      dadosConta = []
      dadosConta << [idConta: conta.id, mascara: conta.mascara , mascaraFormatada: conta.mascaraFormatada, mascaraReduzida: conta.mascaraFormatadaReduzida.replace('.','')]
      mapContraPartidas[conta.mascara] = [dadosConta: dadosConta]
    }
  }
}

def param = [
  exercicio : exercicio ,
  entidadeId : entidade ,
  configuracaoPlanoContasId : idPlanoContas,
  dataInicial : dataInicial,
  dataFinal :  dataFinal
]
// TODO : Problemas
// metodo para descobrir se a conta possui saldo de conta corrente
def countItem = 0
def countContaCorrente = 0
def newMapItens = [:]
def mapProblemas = [:] // chave será o id da conta
def aux = 0

// @CON-40206 - Item 7.1 do requisito.
criterioFonte = "conta.tipo = 'A' and conta.mascara like '82114*'"
fonteBalancete = Dados.contabilidade.v1.balanceteDinamicoContaCorrenteComSaldo
fonteBalancete = fonteBalancete.busca(
  campos: "conta(id, mascara, mascaraFormatada), contasCorrentes(contaCorrente(descricao, componentes(posicao, propriedade, valor), lote),saldoAtual),saldoAnterior,saldoAtual,totalCredito,totalDebito" , 
  criterio : criterioFonte, 
  parametros : param , 
  ordenacao : "conta.mascara asc");
for(fonte in fonteBalancete){
  // 82114  - requisito alterado CON-66442
  countItem++ // incrementando o item do lançamento
    groupByCC = fonte.contasCorrentes.groupBy{it.contaCorrente.lote}
  vlTotal = groupByCC[groupByCC.keySet()[0]].saldoAtual.sum()
  tipoLancto =  ((vlTotal > 0) ? "C" : "D")
  itens = [
    codigoLancto   : 1,
    codigoItem     : countItem,
    par            : 0,
    codigoConta    : fonte.conta.id,
    mascara        : fonte.conta.mascaraFormatada,
    tipo           : tipoLancto,
    valor          : BigDecimal.valueOf(vlTotal.abs()),
    lanctoItemContaCorrente : [:]
  ]
  for(cc in fonte.contasCorrentes){
    idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null
    componentes = []
    for (comp in cc.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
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
  
  def defaultItens = []
  def array72111 = []
  def array72112 = []
  def array72113 = []
  
  lancamentosContasCorrentes = fonte.contasCorrentes.groupBy{it.contaCorrente.lote}
  
  if(!(fonte.conta.mascara.take(7) in ["8211402","8211403"])){ // @CON-73560: Req 4.1
    for(map in lancamentosContasCorrentes){
      for(it in map.value){
        // imprimir " >> $it"
        def NUMERO_RECURSO = null 
        if(map.key == "SICONFI"){
          NUMERO_RECURSO = it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Fonte/Destinação"}.valor
        }else if(map.key == "SICOM"){
          if(it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Núm. recurso"}?.valor){
            NUMERO_RECURSO = it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Núm. recurso"}.valor
          }else if(it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Fonte de recurso"}?.valor){
            NUMERO_RECURSO = it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Fonte de recurso"}.valor
          }else if(it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Fonte/Destinacao (SICOM)"}?.valor){
            NUMERO_RECURSO = it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Fonte/Destinacao (SICOM)"}.valor
          }
        }else{
          NUMERO_RECURSO = it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Núm. recurso"}.valor
        }
        
        if(map.key != "SICONFI" && !it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Fonte/Destinacao (SICOM)"} && !mapRecursos[NUMERO_RECURSO]){
          imprimir "O recurso ${NUMERO_RECURSO} não existe na configuração de recurso para o exercício ${exercicio}!"
          continue;
        }
        switch(map.key) {
          case {k -> k in ["Gerencial"]} :  
            // imprimir "${it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Núm. recurso"}.valor} -- ${it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Núm. recurso"}.valor.subTexto(4,4)}"
            if(mapRecursos[NUMERO_RECURSO]?.tipo == "ORDINARIO"){
              array72111.add(it) 
            }else{ 
              array72112.add(it) 
            }
          break;
          case "SICOM" : 
          if(isRevendaSolucao){
            if(NUMERO_RECURSO in ["100","200","170","270"]){ // ORDINARIO SEGUNDO O TRIBUNAL
              array72111.add(it) 
            }else{ 
              array72112.add(it) 
            }   
          }else{
            if(mapRecursos[NUMERO_RECURSO]?.tipo == "ORDINARIO"){
              array72111.add(it) 
            }else{ 
              array72112.add(it) 
            }   
          }
          break;
          case  "SICONFI" :  
          if( NUMERO_RECURSO in ["10010000","20010000","00010000"]){ 
            array72111.add(it) 
          }else{ 
            array72112.add(it) 
          }
          break;
          default : array72112.add(it)  
          break;
        }
      }
    }
    
    //    imprimir "------------------------ DEBUG -------------------------"
    //    imprimir "Conta 72111"
    //    for(it in array72111.groupBy{it.contaCorrente.lote}){
    //        imprimir "${it.key} >>  ${it.value.saldoAtual.sum()}"
    //    }
    //     imprimir "Conta 72112"
    //    for(it in array72112.groupBy{it.contaCorrente.lote}){
    //        imprimir "${it.key} >>  ${it.value.saldoAtual.sum()}"
    //    }
    //    imprimir "--------------------------------------------------------"
    
    // 72111
    def roteiro = mapContraPartidas["7211100000000000000"].dadosConta
    if(array72111.size() > 0){
      for(i in 1..2){
        if(i == 1) continue; // mudança no requisito conforme chamando CON-66442
        groupByCC = array72111.groupBy{it.contaCorrente.lote}
        vlTotal = groupByCC[groupByCC.keySet()[0]].saldoAtual.sum()
        imprimir "72111 >> ${vlTotal}"
        countItem++ // incrementando o item do lançamento
          tipoLancto =  ((vlTotal > 0) ? "C" : "D")
        itens = [
          codigoLancto   : 1,
          codigoItem     : countItem,
          par            : 0,
          codigoConta    : (i == 1) ? fonte.conta.id : roteiro[0]?.idConta ,
          mascara        : (i == 1 ) ? fonte.conta.mascaraFormatada : roteiro[0]?.mascaraFormatada,
          tipo           : (i == 1) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto),
          valor          : BigDecimal.valueOf(vlTotal.abs()),
          lanctoItemContaCorrente : [:]
        ]
        
        for(cc in array72111){
          // verificar se existe parametrização extra de conta corrente
          parameterContaCorrente = null
          if(roteiro[0].mascaraReduzida){
            for(i = roteiro[0].mascaraReduzida.length(); i >= 1; i--){
              def key = roteiro[0].mascaraReduzida.take(i)
              // imprimir "key : $key"
              if(newMapRelacContaCorrente[key] && 
                 newMapRelacContaCorrente[key].findAll{
                   it.lote == cc.contaCorrente.lote &&  
                     it.descricao == cc.contaCorrente.descricao
                 }.size() > 0){
                parameterContaCorrente = null;
                break;
              }else{
                parameterContaCorrente = ["abort" : true]
              }
            }
          }
          if((parameterContaCorrente?.abort?:null) == true){
            continue ; 
          }
          idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null
          componentes = []
          for (comp in cc.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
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
              tipo          : (i == 1) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto),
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
              tipo          : (i == 1) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto),
              valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
              componentes   : componentes
            ]
          }
        }
        if(itens.lanctoItemContaCorrente.size() > 0){
          if(!newMapItens[fonte.conta.id]){
            newItens = []
            newItens.add(itens)
            newMapItens[fonte.conta.id] = [lancamentoItem: newItens]
          }else {
            newItens = newMapItens[fonte.conta.id].lancamentoItem
            newItens.add(itens)
            newMapItens[fonte.conta.id] << [lancamentoItem: newItens]
          }
        }
      }
    }
    
    // 72112
    roteiro = mapContraPartidas["7211200000000000000"].dadosConta
    if(array72112.size() > 0){
      for(i in 1..2){
        if(i == 1) continue; // mudança no requisito conforme chamando CON-66442
        // if(i == 2 && cc.contaCorrente.lote == "SICOM") break;  
        groupByCC = array72112.groupBy{it.contaCorrente.lote}
        vlTotal = groupByCC[groupByCC.keySet()[0]].saldoAtual.sum()
        imprimir "72112 >> ${vlTotal}"
        countItem++ // incrementando o item do lançamento
          tipoLancto =  ((vlTotal > 0) ? "C" : "D")
        itens = [
          codigoLancto   : 1,
          codigoItem     : countItem,
          par            : 0,
          codigoConta    : (i == 1) ? fonte.conta.id : roteiro[0]?.idConta ,
          mascara        : (i == 1 ) ? fonte.conta.mascaraFormatada : roteiro[0]?.mascaraFormatada,
          tipo           : (i == 1) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto),
          valor          : BigDecimal.valueOf(vlTotal.abs()),
          lanctoItemContaCorrente : [:]
        ]
        for(cc in array72112){
          // verificar se existe parametrização extra de conta corrente
          parameterContaCorrente = null
          if(roteiro[0].mascaraReduzida){
            for(i = roteiro[0].mascaraReduzida.length(); i >= 1; i--){
              def key = roteiro[0].mascaraReduzida.take(i)
              // imprimir "key : $key"
              if(newMapRelacContaCorrente[key] && 
                 newMapRelacContaCorrente[key].findAll{
                   it.lote == cc.contaCorrente.lote &&  
                     it.descricao == cc.contaCorrente.descricao
                 }.size() > 0){
                parameterContaCorrente = null;
                break;
              }else{
                parameterContaCorrente = ["abort" : true]
              }
            }
          }
          if((parameterContaCorrente?.abort?:null) == true){
            continue ; 
          }
          idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null
          componentes = []
          for (comp in cc.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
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
              tipo          : (i == 1) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto),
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
              tipo          : (i == 1) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto),
              valor         : BigDecimal.valueOf(cc.saldoAtual.abs()),
              componentes   : componentes
            ]
          }
        }
        if(itens.lanctoItemContaCorrente.size() > 0){
          if(!newMapItens[fonte.conta.id]){
            newItens = []
            newItens.add(itens)
            newMapItens[fonte.conta.id] = [lancamentoItem: newItens]
          }else {
            newItens = newMapItens[fonte.conta.id].lancamentoItem
            newItens.add(itens)
            newMapItens[fonte.conta.id] << [lancamentoItem: newItens]
          }
        }
      }
    }
  }else{
    for(map in lancamentosContasCorrentes){
      for(it in map.value){
        // imprimir " >> $it"
        def NUMERO_RECURSO = null 
        if(map.key == "SICONFI"){
          NUMERO_RECURSO = it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Fonte/Destinação"}.valor
        }else if(map.key == "SICOM"){
          if(it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Núm. recurso"}?.valor){
            NUMERO_RECURSO = it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Núm. recurso"}.valor
          }else if(it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Fonte de recurso"}?.valor){
            NUMERO_RECURSO = it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Fonte de recurso"}.valor
          }else if(it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Fonte/Destinacao (SICOM)"}?.valor){
            NUMERO_RECURSO = it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Fonte/Destinacao (SICOM)"}.valor
          }
        }else{
          NUMERO_RECURSO = it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Núm. recurso"}.valor
        }
        
        if(map.key != "SICONFI" && !it.contaCorrente.componentes.find{ idx -> idx.propriedade == "Fonte/Destinacao (SICOM)"} && !mapRecursos[NUMERO_RECURSO]){
          imprimir "O recurso ${NUMERO_RECURSO} não existe na configuração de recurso para o exercício ${exercicio}!"
          continue;
        }
        
        array72113.add(it)
        
      }
    }
    
    //    imprimir "------------------------ DEBUG -------------------------"
    //    imprimir "Conta 72113"
    //    for(it in array72113.groupBy{it.contaCorrente.lote}){
    //        imprimir "${it.key} >>  ${it.value.saldoAtual.sum()}"
    //    }
    //    imprimir "--------------------------------------------------------"
    
    // 72113
    def roteiro = mapContraPartidas["7211300000000000000"].dadosConta
    if(array72113.size() > 0){
      for(i in 1..2){
        if(i == 1) continue; // mudança no requisito conforme chamando CON-66442
        groupByCC = array72113.groupBy{it.contaCorrente.lote}
        vlTotal = groupByCC[groupByCC.keySet()[0]].saldoAtual.sum()
        imprimir "72113 >> ${vlTotal}"
        countItem++ // incrementando o item do lançamento
          tipoLancto =  ((vlTotal > 0) ? "C" : "D")
        itens = [
          codigoLancto   : 1,
          codigoItem     : countItem,
          par            : 0,
          codigoConta    : (i == 1) ? fonte.conta.id : roteiro[0]?.idConta ,
          mascara        : (i == 1 ) ? fonte.conta.mascaraFormatada : roteiro[0]?.mascaraFormatada,
          tipo           : (i == 1) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto),
          valor          : BigDecimal.valueOf(vlTotal.abs()),
          lanctoItemContaCorrente : [:]
        ]
        
        for(cc in array72113){
          // verificar se existe parametrização extra de conta corrente
          parameterContaCorrente = null
          if(roteiro[0].mascaraReduzida){
            for(i = roteiro[0].mascaraReduzida.length(); i >= 1; i--){
              def key = roteiro[0].mascaraReduzida.take(i)
              // imprimir "key : $key"
              if(newMapRelacContaCorrente[key] && 
                 newMapRelacContaCorrente[key].findAll{
                   it.lote == cc.contaCorrente.lote &&  
                     it.descricao == cc.contaCorrente.descricao
                 }.size() > 0){
                parameterContaCorrente = null;
                break;
              }else{
                parameterContaCorrente = ["abort" : true]
              }
            }
          }
          if((parameterContaCorrente?.abort?:null) == true){
            continue ; 
          }
          idConfiguracao = newMapConfig[[lote: cc.contaCorrente.lote, descricao: cc.contaCorrente.descricao]]?.idConfiguracao ?: null
          componentes = []
          for (comp in cc.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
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
              tipo          : (i == 1) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto),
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
              tipo          : (i == 1) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto),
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
      }
    }
  }
}

newMapLancto[codigoLancamento] << [
  contasEncerradas : newMapItens
]


// if(mascarasEncerradas.size() == -1){
if(mascarasEncerradas.size() > 0){
  for(page in mascarasEncerradas.collate(100)){
    def criterioFonte = "conta.tipo = 'A'"
    criterioFonte += " and ("
    isBoolean = false
    for(i = 0; i < page.size(); i++){
      criterioFonte += "conta.mascara like '${page[i]}*'"
      if(i != (page.size() -1) ){ criterioFonte += " or "}
    }
    criterioFonte += ")"
    
    // busca o saldo das contas para armazenar
    def fonteBalancete = Dados.contabilidade.v1.balanceteDinamico
    fonteBalancete = fonteBalancete.busca(campos: "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel), saldoAtual" , criterio : criterioFonte, parametros : param , ordenacao : "conta.mascara asc");
    def mapSaldoConta = [:]
    for(fonte in fonteBalancete){
      mapSaldoConta[fonte.conta.id] = [saldo : BigDecimal.valueOf(fonte.saldoAtual)]
    }
    
    for(fonte in fonteBalancete){
      if(BigDecimal.valueOf(mapSaldoConta[fonte.conta.id].saldo) != 0.00) continue; // essa rotina serve apenas para as contas com saldo zerado e contas correntes com valor
      def idContaEncerrada = fonte.conta.id
      def mapContaCorrente = [:] // mapa dos contas correntes
      
        if (fonte.saldoAtual.abs() == 0.00) continue ; // se o conta corrente for zero não gera
        listItens = []
        countItem++ //incrementando o item do lançamento
          listItens << [
            codigoLancto           : 1,
            codigoItem             : countItem,
            par                    : 0,
            codigoConta            : fonte.conta.id,
            mascara                : fonte.conta.mascaraFormatada,
            tipo                   : fonte.saldoAtual > 0 ? "C" : "D",
            valor                  : fonte.saldoAtual.abs(),
            lanctoItemContaCorrente: [:]
          ]
        // gerando o item..
        aux++
          chave = [conta : fonte.conta.id , count : aux]
        newMapItens[chave] = [lancamentoItem: listItens]
        // atualizando o map principal de lancamentos
        newMapLancto[codigoLancamento] << [contasEncerradas : newMapItens]
        // começando os contas correntes
        def idConfiguracao = newMapConfig[[lote: fonte.contaCorrente.lote, descricao: fonte.contaCorrente.descricao]]?.idConfiguracao ?: null
        // buscando a configuração do conta corrente
        def componentes = []
        for (comp in fonte.contaCorrente.componentes.sort { it.posicao }) { // formando os dados do conta corrente
          componentes << [
            codigo: newMapConfigComponente[[lote: fonte.contaCorrente.lote, descricao: fonte.contaCorrente.descricao, componente: comp.propriedade]]?.idComponente ?: null,
            valor : comp.valor
          ]
        }
        tipoLancto = ((fonte.saldoAtual > 0) ? "C" : "D")
        for (insert in newMapLancto[codigoLancamento]?.contasEncerradas[chave].lancamentoItem) {
          countContaCorrente++
            list = []
          list << [
            codigo        : countContaCorrente,
            idConfiguracao: idConfiguracao,
            tipo          : tipoLancto,
            valor         : BigDecimal.valueOf(fonte.saldoAtual.abs()),
            componentes   : componentes
          ]
          insert.lanctoItemContaCorrente[idConfiguracao] = [contaCorrente: list]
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
    fonteBalancete = fonteBalancete.busca(
      campos: "conta(id, mascara, mascaraFormatada, mascaraReduzida, mascaraReduzidaFormatada, descricao, tipo, nivel), saldoAtual" , 
      criterio : criterioFonte, 
      parametros : param , 
      ordenacao : "conta.mascara asc"
    );
    for(fonte in fonteBalancete){
      if(mapProblemas[fonte.conta.id]) continue ; // eliminando as contas que possuem saldo zero..
      def roteiro = roterioContabil(fonte.conta.mascara)
      def itens = []
      isMultiploRoteiro = roteiro.size() > 1 ? true : false
      for(i in 1..2){
        countItem++ // incrementando o item do lançamento
          tipoLancto =  ((fonte.saldoAtual > 0) ? "C" : "D")
        itens << [
          codigoLancto   : 1,
          codigoItem     : countItem,
          par            : 0,
          codigoConta    : (i == 1) ? fonte.conta.id : roteiro[0]?.idConta ,
          mascara        : (i == 1 ) ? fonte.conta.mascaraFormatada : roteiro[0]?.mascaraFormatada,
          mascaraReduzida : (i == 1 ) ? false : roteiro[0]?.mascaraReduzida,
          tipo           : (i == 1) ? tipoLancto : EncerramentoUtil.inverteTipoLancto(tipoLancto),
          valor          : BigDecimal.valueOf(fonte.saldoAtual.abs()),
          lanctoItemContaCorrente : [:]
        ]
      }
      
      if(!newMapItens[fonte.conta.id]){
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
            for(i = insert.mascaraReduzida.length() ; i >= 1  ; i--){
              def key = insert.mascaraReduzida.take(i)
              // imprimir "key : $key"
              if(newMapRelacContaCorrente[key] && 
                 newMapRelacContaCorrente[key].findAll{ 
                   it.lote == cc.contaCorrente.lote &&  
                     it.descricao == cc.contaCorrente.descricao
                 }.size() > 0){
                parameterContaCorrente = setParameterContaCorrente([
                  mascara : insert.mascara.replace('.','') ,
                  lote: cc.contaCorrente.lote,
                  descricao: cc.contaCorrente.descricao,
                  configCC : newMapConfig,
                  configCCComp : newMapConfigComponente,
                  comp : cc.contaCorrente.componentes
                ])
                break;
              }else{
                parameterContaCorrente = ["abort" : true]
              }
            }
          }else{
            parameterContaCorrente = setParameterContaCorrente([
              mascara : insert.mascara.replace('.','') ,
              lote: cc.contaCorrente.lote,
              descricao: cc.contaCorrente.descricao,
              configCC : newMapConfig,
              configCCComp : newMapConfigComponente,
              comp : cc.contaCorrente.componentes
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