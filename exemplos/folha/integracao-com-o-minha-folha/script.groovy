fonteFonteGenerica = Dados.folha.v2.fonteGenerica;

def tokenIntegracao = Variavel.TOKEN_MINHA_FOLHA

if (tokenIntegracao == null) {  
  String link = "https://studio.ajuda.betha.cloud/extensoes/scripts/novidades/2024/dezembro/?utm_campaign=plataforma_novidades_da_versao_-_nopaper_-_1_botao&utm_medium=email&utm_source=RD+Station#novo-formato-de-seguran%C3%A7a-para-scripts-que-utilizam-as-apis-do-service-layer"
  Notificacao.nova("Precisa de orientações sobre como configurar uma chave de integração?").para(usuario.id).link(link, 'Acessar ajuda', 'Acessar ajuda', 'blank'  ).enviar()
  suspender "A chave de integração deve ser informada em variáveis de ambiente com o nome 'TOKEN_MINHA_FOLHA'. \n Para criar uma variável de ambiente acesso o Assistente (F4) e clique em Gerenciador de extensões."
}

def estados = importar("minha_folha_estados")
def municipios = importar("minha_folha_municipios")

def bairros = importar("minha_folha_bairros")
def bairrosEmUso = importar("minha_folha_bairros_somente_em_uso")

def tiposLogradouros = importar("minha_folha_tiposLogradouros")
def logradouros = importar("minha_folha_logradouros")
def logradourosEmUso = importar("minha_folha_logradouros_somente_em_uso")

def pessoas = importar("minha_folha_pessoas")

def funcionarios = importar("minha_folha_funcionarios")
def estagiarios = importar("minha_folha_estagiarios")
def pensionistas = importar("minha_folha_pensionistas")
def autonomos = importar("minha_folha_autonomos")
def aposentados = importar("minha_folha_aposentados")

def recibos = importar("minha_folha_recibos")
def comprovanteRendimentos = importar("minha_folha_comprovante_rendimentos")
def comprovanteRendimentosEsocial = importar("minha_folha_comprovante_rendimentos_esocial")

def atualizaDadoExcluido = importar("minha_folha_atualiza_exclusoes")
def afastamentos = importar("minha_folha_afastamentos")

def fonteConfiguracaoMinhaFolha = Dados.'folha-minhafolha'.v2.configuracaoIntegracaoMinhaFolha;

def buscaPorIdentificador = importar("minha_folha_comunicacao").buscaPorIdentificador

def tipos = parametros.tipoRegistro.selecionados
def competenciaInicial = parametros.competencia_inicial.valor
def competenciaFinal = parametros.competencia_final.valor
def atualizaExclusao = parametros.atualiza_exclusao.selecionado.toString().toBoolean()
def enviar_margem = parametros.enviar_margem.selecionado.toString().toBoolean()
def evento_consignado = parametros.evento_consignado.selecionado
def somenteBairrosEmUso = parametros.somente_bairro_em_uso.selecionado.toString().toBoolean()
def limparComprovantes = parametros.limparComprovantes.selecionado.toString().toBoolean()
def comprovanteRendimentosConformeEsocial = parametros.comprovanteRendimentosConformeEsocial?.selecionado != null ? parametros.comprovanteRendimentosConformeEsocial.selecionado.toString().toBoolean() : true


def enviar_inativos = false
if (parametros.enviar_inativos.selecionado != null) enviar_inativos = parametros.enviar_inativos.selecionado.toString().toBoolean()

def env = [
  authorization 	: tokenIntegracao,
  atualizar 		: parametros.atualizar.selecionado.toString().toBoolean(),  
  limpar 			: parametros.limpar.selecionado.toString().toBoolean(),
  enviar_margem 	: enviar_margem,
  enviar_inativos 	: enviar_inativos,
  evento_consignado : evento_consignado,
  selecoesAvancadas : parametros.selecoesAvancadas.selecionados,
  selecoes  		: parametros.selecoesAvancadas.selecionados,
  selecoesPesFisica : parametros.selecaoPessoaFisica.selecionados,
  somente_com_retencao : parametros.somente_com_retencao.selecionado.toString().toBoolean(),
  gerarDemitidos 	: parametros.gerarDemitidos.selecionado.toString().toBoolean(),
  codigo_entidade_desktop : parametros.codigo_entidade_desktop.valor,
  gerarReplicas : parametros.pReplicas.selecionado
  
]

def isConfiguracaoAtiva = fonteConfiguracaoMinhaFolha.buscaConfiguracaoAtiva(campos:'integracaoAtiva'); 

def getCompetencias(competenciaIncial, competenciaFinal) {
  int inicio = 0;
  int fim = 0;
  try {
    inicio = competenciaIncial.toString().replaceFirst(/-/, "").toInteger()
    fim = competenciaFinal.toString().replaceFirst(/-/, "").toInteger()
  } catch (ignore) {
    suspender('Não foi possível identificar a competência incial e final')
  }
  def competencias = []
  for (int cpt = inicio; cpt <= fim; cpt++) {
    def competencia = cpt.toString().trim().replaceAll(/([0-9]{4})/, { f, g -> "${g}-" })
    if (competencia ==~ /.*-(0[1-9]{1}|1[0-2]{1})/) {
      competencias.push(competencia)
    }
  }
  return competencias
}


def find(items, item) {
  return items.find { it.toString() == item }
}


for(tipo in tipos) {
  def tipoEnvio = tipo.toString().trim()  //.replaceAll(/minha_folha_(.*)/, { f, g -> "${g}" })
  imprimir "Preparando envio para o Minha Folha..."
  switch (tipoEnvio){
    case 'nenhum' :
    if (tipos.size() > 1) {
      suspender "Selecionando o tipo de registro 'Nenhum, quero somente limpar os dados', não é permitido informar outro tipo de registro simultaneamente. Verifique os parâmetros informados e selecione apenas o tipo 'Nenhum, quero somente limpar os dados' para limpar as informações ou os demais tipos para enviar os dados."
    }
    break;
    case 'estados' :
    imprimir "Iniciando integração dos dados de 'Estados'"
    estados.gerar(env);
    break;
    case 'municipios' :
    imprimir "Iniciando integração dos dados de 'Municípios'"
    municipios.gerar(env);
    break;
    case 'bairros' :
    if (somenteBairrosEmUso) {
      imprimir "Iniciando integração dos dados de 'Bairros em uso'"
      bairrosEmUso.gerar(env);
    } else {
      imprimir "Iniciando integração dos dados de 'Bairros'"
      bairros.gerar(env);
    }    
    break;
    case 'tiposLogradouros' :
    imprimir "Iniciando integração dos dados de 'Tipos de Logradouros'"
    tiposLogradouros.gerar(env);
    break;
    case 'logradouros' :
    imprimir "Iniciando integração dos dados de 'Logradouros'"
    logradourosEmUso.gerar(env);
    logradouros.gerar(env);
    break;
    case 'pessoas' :
    imprimir "Iniciando integração dos dados de 'Pessoas'"
    if(isConfiguracaoAtiva.size() > 0){
      imprimir "Não é possível integrar pessoas por script nesta entidade, pois existe parâmetro de integração com o Minha Folha na Central de Configurações"
    } else{
      pessoas.gerar(env);
    }
    break;
    case 'funcionarios' :
    imprimir "Iniciando integração dos dados de 'Funcionários'"
    if(isConfiguracaoAtiva.size() > 0){
      imprimir "Não é possível integrar funcionários por script nesta entidade, pois existe parâmetro de integração com o Minha Folha na Central de Configurações"
    } else{
      funcionarios.gerar(env);
    }
    break;
    case 'estagiarios' :
    imprimir "Iniciando integração dos dados de 'Estagiários'"
    if(isConfiguracaoAtiva.size() > 0){
      imprimir "Não é possível integrar estagiários por script nesta entidade, pois existe parâmetro de integração com o Minha Folha na Central de Configurações"
    } else{
      estagiarios.gerar(env);
    }
    break;
    case 'pensionistas' :
    imprimir "Iniciando integração dos dados de 'Pensionistas'"
    if(isConfiguracaoAtiva.size() > 0){
      imprimir "Não é possível integrar pensionistas por script nesta entidade, pois existe parâmetro de integração com o Minha Folha na Central de Configurações"
    } else{
      pensionistas.gerar(env);
    }
    break;
    case 'autonomos' :imprimir "parametros.comprovanteRendimentosConformeEsocial?.selecionado?.toString(): " + parametros.comprovanteRendimentosConformeEsocial?.selecionado?.toString()
    
    imprimir "Iniciando integração dos dados de 'Autônomos'"
    if(isConfiguracaoAtiva.size() > 0){
      imprimir "Não é possível integrar autônomos por script nesta entidade, pois existe parâmetro de integração com o Minha Folha na Central de Configurações"
    } else{
      autonomos.gerar(env);
    }
    break;
    case 'aposentados' :
    imprimir "Iniciando integração dos dados de 'Aposentados'"
    if(isConfiguracaoAtiva.size() > 0){
      imprimir "Não é possível integrar aposentados por script nesta entidade, pois existe parâmetro de integração com o Minha Folha na Central de Configurações"
    } else{
      aposentados.gerar(env);
    }
    break;
    case 'afastamentos' :
    imprimir "Iniciando integração dos dados de 'Afastamentos'"
    afastamentos.gerar(env);
    break;
  }    
}


if (atualizaExclusao) {
  imprimir 'Atualizando controle de dados excluídos...'
  if(isConfiguracaoAtiva.size() > 0){
    imprimir "Uma configuração de integração com o Minha Folha foi encontrada. Os recibos são excluídos no momento da reabertura da folha.";
  } else{
    atualizaDadoExcluido.remover(env)  
  }
}


//Específico para recibos - laço por competência
if (find(tipos, 'recibos') != null) {
  if(isConfiguracaoAtiva.size() > 0){
    imprimir "Uma configuração de integração com o Minha Folha foi encontrada. Os recibos são integrados no momento do fechamento da folha.";
    
  } else{  
    def competencias = getCompetencias(competenciaInicial, competenciaFinal).sort{it}  
    for(competencia in competencias){
      env['competencia'] = competencia
      imprimir "Iniciando integração dos dados de 'Recibos' da competência '${competencia}'"
      recibos.gerar(env)
    }
  }
}


//Específico para limpeza de comprovantes
if (limparComprovantes) {   
  int anoInicial = Datas.ano(yearMonthToDate(competenciaInicial))
  int anoFinal = Datas.ano(yearMonthToDate(competenciaFinal))  
  int anos = (anoFinal - anoInicial ) + 1  
  for (int i = 0; i < anos ; i++) {    
    int ano = (anoInicial + i)    
    env['anobase'] = ano
    imprimir "Removendo 'Comprovantes de Rendimentos' do ano base '${ano}', comprovantes não serão enviados com o parâmetro de 'Limpar comprovantes integrados?' Ativado"
    atualizaDadoExcluido.removerComprovantes(env)
  }
}


//Específico para comprovante de rendimentos - laço por ano
if (!limparComprovantes){
  if (find(tipos, 'comprovanteRendimentos') != null) {    
    int anoInicial = Datas.ano(yearMonthToDate(competenciaInicial))
    int anoFinal = Datas.ano(yearMonthToDate(competenciaFinal))  
    int anos = (anoFinal - anoInicial ) + 1 
    for (int i = 0; i < anos ; i++) {    
      int ano = (anoInicial + i)    
      env['anobase'] = ano    
      imprimir "Iniciando integração dos dados de 'Comprovantes de Rendimentos' do ano base '${ano}'"
      if(comprovanteRendimentosConformeEsocial){
        comprovanteRendimentosEsocial.gerar(env)
      }else{
        comprovanteRendimentos.gerar(env)
      }
      
    }  
    
  }
}


def yearMonthToDate(valor){
  if (valor instanceof Date) return valor
  
  def dataString = valor.toString()
  dataString = dataString.replaceAll(/\W/,'')
  
  if (dataString.length().equals(6)) dataString += '01'
  try {
    def data
    dataString.replaceAll(/(\d{4}).*(\d{2}).*(\d{2})/) { tudo, ano, mes, dia -> data = Datas.data(ano.toInteger(), mes.toInteger(), dia.toInteger()) }
    return data
  } catch (ignore) {
    suspender "O valor ${valor} não pôde ser convertido para uma data válida"
  }
}



def idChaveAcessoAtual = fonteFonteGenerica.busca(valorPadrao : false, criterio : "tipoRegistro = 'minha_folha_chave_acesso' and identificador = '1'" , campos: "id", primeiro : true )?.id
if (!idChaveAcessoAtual){ 
  fonteFonteGenerica.importa( conteudo : [ tipoRegistro : 'minha_folha_chave_acesso' , identificador : '1' , conteudo : env.authorization ] );
}else{
  fonteFonteGenerica.atualiza(conteudo : [ tipoRegistro : 'minha_folha_chave_acesso' , identificador : '1' , conteudo : env.authorization,  id : idChaveAcessoAtual ], parametros : [ "id" : idChaveAcessoAtual ] );
}