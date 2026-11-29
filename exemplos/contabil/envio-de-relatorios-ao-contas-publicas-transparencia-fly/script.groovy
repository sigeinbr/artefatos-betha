//tipoPeriodo = itemRelatorioTransparencia.tipoPeriodo;
//valorPeriodo = itemRelatorioTransparencia.valorPeriodo;
//mes = (tipoPeriodo == 'M' ? valorPeriodo : '');
//anoExercicio = itemRelatorioTransparencia.anoExercicio;
//poder = itemRelatorioTransparencia.poder;
//Remover item fixo
// nomeRelatorio = "Anexo 01 - Tributos Arrecadados (Artigo 2°, Inciso I)"
//---OFICIAL
hostTransparencia = "http://e-gov.betha.com.br/";
//---TESTES
//hostTransparencia = "http://test.betha.com.br/";
//---DEV
//hostTransparencia = "http://localhost/";

//---Inicializa as variaveis
def idRelatorioTransp = "" + parametros.codigoRelatorio
imprimir "idRelatorioTransp: $idRelatorioTransp"
def versaoImport = '1.0';
def baseName = 'n/a_cloud';
def basePath = 'n/a_cloud';
def nameServer = 'n/a_cloud';
def mac = 'n/a_cloud';

//---Busca na fonte Relatorios Transparencia
def fonteRelatorioTransparencia = Dados.contabilidade.v1.relatorioTransparencia;
//fonteRelatorioTransparencia = Dados.fontesLucasDev.v1.relatorioTransparencia;
def filtroRelatorioTransparencia = "id = $idRelatorioTransp"
def camposRelatorioTransparencia = "entidade(codigoNatureza, cnpj, id), nomeRelatorio, urlDocumento, metadado"
def itemRelatorioTransparencia = fonteRelatorioTransparencia.busca(criterio: filtroRelatorioTransparencia,campos: camposRelatorioTransparencia,  primeiro : true)
def cnpjEntidadeEmissao = itemRelatorioTransparencia.entidade.cnpj;
def entidadeEmissao = String.valueOf(contextoExecucao.idEntidade);
def entidadeRelatorio = itemRelatorioTransparencia.entidade.id ; 	
def usuarioEmissao = contextoExecucao.usuario.id;
//Dados do relatório
def nomeRelatorio = itemRelatorioTransparencia.nomeRelatorio;
def urlDocumento = itemRelatorioTransparencia.urlDocumento;
def metadado = null
if(itemRelatorioTransparencia?.metadado?:null){
  metadado = JSON.ler(itemRelatorioTransparencia.metadado)
}else{
  suspender("O metadado não está informado dentro do relatório $nomeRelatorio !")
}
//Busca relatório da fonte relatorioTranparenciaDocumento
def relatorioDownload = Http.servico(urlDocumento).GET()
def relatorioTransparencia = relatorioDownload.arquivo()
def dados = BaseCodec.padrao64().codifica(relatorioTransparencia).texto();
//Busca parametros da fonte Parametros Transparencia
def fonteParametroTransparencia = Dados.contabilidade.v1.parametroTransparencia;
def filtroParametroTransparencia = "entidade.id = $entidadeEmissao"
def itemParametroTransparencia = fonteParametroTransparencia.busca(criterio: filtroParametroTransparencia ,campos: "chaveAcesso, emailRetorno",  primeiro : true)
def chaveAcesso = itemParametroTransparencia.chaveAcesso;
def email = itemParametroTransparencia.emailRetorno;

if(!!entidadeRelatorio){
  fonteEntidades = Dados.suite.licenciamento.v1.entidades;
  filtroEntidades = "id = $entidadeRelatorio"
  itemEntidades = fonteEntidades.busca(criterio: filtroEntidades,campos: "natureza(id)",  primeiro : true)
  tipoEntidade = itemEntidades.natureza.id == 1066 ? 'CAM' : 'MUN'
}
imprimir "tipoEntidade1 = $tipoEntidade"

def tipoPeriodo = null 
def valorPeriodo = null 
def anoExercicio = null
def poder = null
def envioPortal = null

if(metadado.anoExercicio){
    anoExercicio = metadado.anoExercicio
}else{
    suspender("O metadado 'exercicio' não está recebendo valor corretamente!")
}
if(metadado.tipoPeriodo){
    tipoPeriodo = metadado.tipoPeriodo
}else{
    suspender("O metadado 'tipoPeriodo' não está recebendo valor corretamente!")
}
if(metadado.valorPeriodo){
    valorPeriodo = metadado.valorPeriodo
}else{
  if(!metadado.tipoPeriodo in ['A','Anual','anual']){
  	suspender("O metadado 'valorPeriodo' não está recebendo valor corretamente!")
  }
}
if(metadado.PUBLICAVEL_TRANSPARENCIA){
    envioPortal = metadado.PUBLICAVEL_TRANSPARENCIA
}else{
    suspender("O metadado 'PUBLICAVEL_TRANSPARENCIA' não está recebendo valor corretamente!")
}

if(metadado.poder){
  if(metadado.poder in ['S','Sim', 'S-STN', 'C-STN', 'CONSOLIDADO', 'CON']){
    poder = 'CON'
  }else if(metadado.poder in ['N','Não','Nao','LEGISLATIVO','L-STN'] && tipoEntidade == 'CAM'){     
    poder = 'LEG'
  }else{
    poder = 'EXE'
  }
}

if(!!poder){
  if(poder == 'LEG'){
    tipoEntidade = 'CAM';
  }else{
    tipoEntidade = 'MUN';
  }
}else{
  suspender("O metadado 'poder' não está recebendo valor corretamente!")
}

switch(tipoPeriodo) {
    case {it in ['M','Mensal','mensal','Mes','mes']}: 
        tipoPeriodo = 'M'
        break;
    case {it in ['B','Bimestre','bimestre']}: 
        tipoPeriodo = 'B'
        break;
    case {it in ['Q','Quadrimestre','quadrimestre']}: 
        tipoPeriodo = 'Q'
        break;
    case {it in ['S','Semestre','semestre']}: 
        tipoPeriodo = 'S'
        break;
    case {it in ['A','Anual','anual']}: 
        tipoPeriodo = 'A'
        break;
}

def mes = (tipoPeriodo == 'M' ? valorPeriodo : '')

imprimir "anoExercicio: $anoExercicio"
imprimir "poder: $poder"
imprimir "tipoEntidade: $tipoEntidade"
imprimir "tipoPeriodo: $tipoPeriodo"
imprimir "valorPeriodo: $valorPeriodo"
imprimir "mes: $mes"


//---componente para buscar o dexPara do relatório
componenteRelTransparencia = importar("componente_rel_contas_publicas_transparencia_fly")
dadosRelTransparencia = componenteRelTransparencia.dadosRelatorio(nomeRelatorio)
codigoRelatorio = dadosRelTransparencia.codigo;
grupoRel = dadosRelTransparencia.grupo;
subGrupoRel = dadosRelTransparencia.subgrupo;
fileName = dadosRelTransparencia.filename;

//---Inicializa o Servico SOAP
servico = Soap.servico(hostTransparencia + 'transparencia-contaspublicas-ws/publicaccountsservice?wsdl=sendReportPublicAccounts', 'http://e-gov.betha.com.br/transparencia', 'ns1');
mensagem = servico.mensagem();
elemDadosConsulta = mensagem.corpo();

//---Define os Elementos do Body da Requisição
elemDadosConsulta = mensagem.corpo().adicionarElemento('ns1:sendReportPublicAccounts', '', '');
elemDadosConsulta.adicionarElementoTexto('chaveAcesso', chaveAcesso, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('relatorio', codigoRelatorio, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('exercicio', anoExercicio, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('tipoEntidade', tipoEntidade, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('tipoPeriodo', tipoPeriodo, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('fileName', fileName, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('dados', dados, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('versaoImport', versaoImport, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('cnpj', cnpjEntidadeEmissao, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('email', email, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('entidadeDesktop', entidadeEmissao, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('baseName', baseName, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('basePath', basePath, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('nameServer', nameServer, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('mac', mac, '', '')
                    .elementoAnterior()	
                    .adicionarElementoTexto('userName', usuarioEmissao, '', '');
if (mes != '' && mes != null){
  elemDadosConsulta.adicionarElementoTexto('mes', mes, '', '')
}
if (poder != ''){
  elemDadosConsulta.adicionarElementoTexto('poder', poder, '', '')
}
if (subGrupoRel != ''){
  elemDadosConsulta.adicionarElementoTexto('subGrupoRel', subGrupoRel, '', '')
}
if (tipoPeriodo != 'A'){
  elemDadosConsulta.adicionarElementoTexto('valorPeriodo', valorPeriodo, '', '')
}
if (grupoRel != ''){
  elemDadosConsulta.adicionarElementoTexto('grupoRel', grupoRel, '', '')
}

//---Executa a Requisição SOAP
resposta = mensagem.executar();
//resposta = mensagem.requisicao();
//imprimir resposta.conteudo();

xml = resposta.xml();
xml.proximoElemento('return');
log = xml.valor();

enviado = (log == 'sucesso')
imprimir enviado;
imprimir log;
fonteRelatorioTransparencia.atualiza(parametros: [id: idRelatorioTransp], conteudo: enviado);