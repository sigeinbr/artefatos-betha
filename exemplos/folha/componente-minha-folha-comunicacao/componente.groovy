//Comunicação com minha folha, componente genérico
//Criado por André Brunelli em 18/09/2019
//Alterado por André Brunelli em 13/01/2025 #FOL-69417


def getMensagemStatusCode = importar("http_status_code_message").getMensagemStatusCode

fonteFonteGenerica = Dados.folha.v2.fonteGenerica; //fonte para guardar/buscar id minha folha

url = 'https://api.minhafolha.betha.cloud'
path = 'minhafolha/integrador/api'

def retornoSolicitacoesCadastrais = { env, idSolicitacao, isConfirmado = false, mensagem = null ->
  def objeto = [
    id : idSolicitacao,
    mensagem : mensagem,
    confirmado : isConfirmado
  ]
  imprimir objeto
  
  def res = Http.servico("$url/$path/alteracao-cadastral/retorno/$idSolicitacao")
  .chaveIntegracao(env.authorization)
  .POST(objeto, Http.JSON)
  
  if ( res.sucesso() ){
    if ( res.codigo() == 200 ){      
      return true
    }
  }
  imprimir res.conteudo()
  return false
  
  
}


def buscaSolicitacoesCadastraisPendentes = { env -> 
  long offset = 0
  boolean hasNext = true
  List solicitacoes = []
  
  while ( hasNext ){
    def res = Http.servico("$url/$path/alteracao-cadastral/solicitacoes")
    .chaveIntegracao(env.authorization)
    .parametro('filter', '(situacao="APROVADA")')
    .parametro('limit', 100)
    .parametro('offset', offset)
    .GET()
    
    if ( res.sucesso() ){
      registros = res.json()
      solicitacoes.addAll(registros.content)
    }else{
      suspender "Não foi possível consulta as solicitações. Motivo : " + res.imprimir() 
    }
    
    offset = offset.plus(100);
    hasNext = registros.hasNext;
  }
  return solicitacoes
}



def buscarTodos = { tipoRegistro -> 
  String tipo = "minha_folha_$tipoRegistro"
  return fonteFonteGenerica.busca(valorPadrao : false, criterio: "tipoRegistro = '${tipo}'", campos: "id, identificador, tipoRegistro, conteudo")
}

def buscaUltimoIdentificador = { tipoRegistro ->
  String tipo = "minha_folha_$tipoRegistro"
  def ultimoId = fonteFonteGenerica.busca(valorPadrao : false, primeiro : true, criterio: "tipoRegistro = '${tipo}'", campos: "id", ordenacao: "id desc")
  
  return ultimoId ? ultimoId?.identificador : 0
  
  
}  

def buscaPorIdentificador = { tipoRegistro, identificador, somenteID = false, dados = []  ->
  String tipo = "minha_folha_$tipoRegistro"
  def json
  if ( dados.size() > 0 ){
    json = dados.find{ it.identificador == identificador.toString() }
  }else{
    json = fonteFonteGenerica.busca(valorPadrao : false, criterio : "tipoRegistro = '${tipo}' and identificador = '${identificador.toString()}'" ,  campos: "id, identificador, tipoRegistro, conteudo", primeiro : true )
  }
  
  if ( somenteID ){
    return json?.id
  }
  return json?.conteudo
  
}


def getIdentificador(tipoRegistro, identificador, somenteID  ){
  String tipo = "minha_folha_$tipoRegistro"
  def json = fonteFonteGenerica.busca(valorPadrao : false, criterio : "tipoRegistro = '${tipo}' and identificador = '${identificador.toString()}'" ,  campos: "id, identificador, tipoRegistro, conteudo", primeiro : true )
  
  if ( somenteID ){
    return json?.id
  }
  return json?.conteudo
  
}

def analisaRetorno(retorno, tipo, operacao){
  def items = retorno.size()
  for (item in retorno){
    def idGerado = item.idGerado;
    def idIntegracao = item.idIntegracao;
    def status = item.status; 
    def mensagem = item.mensagem;  
    
    def idBancoFolha = null
    imprimir "status : $status"
    if ( ['SUCESSO','DUPLICADO'].contains(status) ){ 
      
      Object registro = [ tipoRegistro : tipo , identificador : idIntegracao , conteudo : idGerado ] 
      
      switch (operacao){
        case 'INSERCAO' :
        imprimir "Inserindo registro id : ${idIntegracao} "
        fonteFonteGenerica.importa(conteudo : registro);
        break;
        case 'ATUALIZACAO' :
        imprimir "Atualizando registro id : ${idIntegracao}"
        idBancoFolha = buscaIdBancoControle(tipo, idIntegracao ); 
        
        if ( idBancoFolha != null ) {     
          idBancoFolha = idBancoFolha.toLong()
          registro['id'] = idBancoFolha;
          fonteFonteGenerica.atualiza( parametros : [ "id" : idBancoFolha ] , conteudo : registro );
        }
        break;
        case 'REMOCAO' :
        imprimir "Removendo registro id : $idIntegracao do tipo : $tipo"
        idBancoFolha = buscaIdBancoControle(tipo, idIntegracao ); 
        if ( idBancoFolha != null ) {     
          idBancoFolha = idBancoFolha.toLong()
          fonteFonteGenerica.exclui(parametros : [ "id" : idBancoFolha ] );       
        }  
        break;
      }
      
      
    }else{
      
      imprimir mensagem
      
      def regex = /Entidade\s*.*\scom\s*o\s*ID\s*\:\s*.*\s*não\s*encontrada/      
      def regex2 = /.*Já existe\s*.*/
      if ( mensagem ==~ regex || ( mensagem ==~ regex2 && operacao == 'ATUALIZACAO' )){
        imprimir mensagem + '... realizando exclusão'
        imprimir "ID de integração $idIntegracao"        
        try{
          idBancoFolha = buscaIdBancoControle(tipo, idIntegracao );
          imprimir "tipo : $tipo"
          imprimir "idIntegracao : $idIntegracao"
          imprimir "idBancoFolha : $idBancoFolha"
          if ( idBancoFolha != null ) {     
            idBancoFolha = idBancoFolha.toLong()
            imprimir "Registro identificador : $idIntegracao excluído do controle, deve ser feito um novo envio de $tipo para que este seja integrado ao minha folha"
            fonteFonteGenerica.exclui(parametros : [ id : idBancoFolha] )
          }else{
            if ( mensagem ==~ regex2 && operacao == 'ATUALIZACAO' && idGerado != null) {     
              imprimir "Inserindo registro id : ${idIntegracao} "
              Object registro = [ tipoRegistro : tipo , identificador : idIntegracao , conteudo : idGerado ] 
              fonteFonteGenerica.importa(conteudo : registro);
            }
          }
        }catch(e){
          imprimir "Não foi possível excluir o registro. motivo : $e"
        }
      } 
    }
  }
}


def consultaLote(lote, tipo, env){
  try{
    int tentativas = 0
    String tipoRegistro = "minha_folha_$tipo"
    Boolean processado = Boolean.FALSE;
    Boolean isProcessando = Boolean.TRUE;
    imprimir "Verificando retorno do lote :  ${lote} - Tentativa $tentativas"
    
    while( (! processado )  && isProcessando && tentativas < 20 ){
      def response = Http.servico("${url}/${path}/lotes/${lote}").chaveIntegracao(env.authorization).GET();
      if (response.sucesso()){
        def json =  response.json()
        //imprimir JSON.escrever(json)
        isProcessando = json.status.equals('PROCESSANDO') || json.status.equals('PENDENTE');
        
        if ( json.status.equals('PROCESSADO') ){
          processado = true;
          analisaRetorno(json.retorno, tipoRegistro, json.operacao );
          tentativas = 20;
        } else {
            tentativas++;
      		esperar 1000 * tentativas;           
        }
      }    
    }
  }catch(e){
    suspender "Não foi possível efetuar a consulta do lote. $e"
  }  
}

def enviar = { endpoint, lote, env, atualizar = false ->   
  
  def response
  retry{
    response = requisicao(endpoint, lote, env, atualizar)
    if (response.sucesso()) {
      imprimir "Lote enviado com sucesso para ${endpoint} ! "
      
      def retornoLote = response.json()
      retry{
        consultaLote(retornoLote.idLote, endpoint, env)
      }
      
    } else {
      imprimir 'Não foi possivel enviar o lote'
      response.imprimir();
      def statusCode = response.codigo()
      suspender "Não foi possivel enviar o lote. Código do retorno : ${statusCode} - ${getMensagemStatusCode(statusCode)} "
    }
  }
  
  
  
}

def remover = { endpoint, lote, env ->
  def response
  retry{
    response = Http.servico("${url}/${path}/${endpoint}/deletar").chaveIntegracao(env.authorization).POST(lote, Http.JSON);
    
    if (response.sucesso()) {
      imprimir "Lote enviado com sucesso para ${endpoint} ! "
      
      def retornoLote = response.json()
      retry{
        consultaLote(retornoLote.idLote, endpoint, env)
      }
      
    } else {
      imprimir 'Não foi possivel enviar o lote'
      response.imprimir();
    }
  }
  
}

def requisicao(endpoint, lote, env, atualizar = false){
  //imprimir JSON.escrever(lote);
  try{
    def req
    if ( atualizar ){
      req = Http.servico("${url}/${path}/${endpoint}").chaveIntegracao(env.authorization).PUT(lote, Http.JSON);    
    }else {
      req = Http.servico("${url}/${path}/${endpoint}").chaveIntegracao(env.authorization).POST(lote, Http.JSON);
    } 
    return req
  }catch(e){
    suspender "Erro na requisicao: $e"
  }
}

def buscaIdBancoControle(String tipo, String identificador){
  def registro = fonteFonteGenerica.busca( primeiro : true, criterio: "tipoRegistro = '$tipo' and identificador = '$identificador'", campos: "id", ordenacao: "id desc")
  if ( registro == null || registro == [:]) return null;
  return registro.id
}


private retry(int times = 3, long delay = 15000, Closure errorHandler = { e -> println e.message }, Closure body) {
  int retries = 0
  Exception lastException = null 
  
  while (retries++ < times) {
    try {
      return body.call()
    } catch (e) {
      lastException = e 
      if (retries < times) {        
        println "Tentativa ${retries} falhou. Aguardando alguns segundos antes de tentar novamente..."
        esperar(delay * times)
      }
      errorHandler.call(e)
    }
  }
    
  String errorMessage = "Script falhou após $times tentativas. ${removerAntesDeDetalhes(lastException?.message)}."  
  if (errorMessage.contains('Erro ao obter credenciais de integração')){
    String link = "https://studio.ajuda.betha.cloud/extensoes/scripts/novidades/2024/dezembro/?utm_campaign=plataforma_novidades_da_versao_-_nopaper_-_1_botao&utm_medium=email&utm_source=RD+Station#novo-formato-de-seguran%C3%A7a-para-scripts-que-utilizam-as-apis-do-service-layer"
    Notificacao.nova("Não foi possível obter credenciais de integração! Precisa de orientações sobre como configurar uma chave de integração?").para(usuario.id).link(link, 'Acessar ajuda', 'Acessar ajuda', 'blank'  ).enviar()
  }
  
  suspender errorMessage   
}

def removerAntesDeDetalhes(texto) {
  def index = texto.indexOf("Detalhes:")
  
  if (index == -1) {
    return '' // Retorna vazio se "Detalhes:" não for encontrado
  } else {
    return texto.substring(index) // Retorna a substring a partir de "Detalhes:"
  }
}


exportar(enviar : enviar, remover : remover, buscaPorIdentificador : buscaPorIdentificador, buscaUltimoIdentificador : buscaUltimoIdentificador, buscarTodos : buscarTodos, buscaSolicitacoesCadastraisPendentes: buscaSolicitacoesCadastraisPendentes, retornoSolicitacoesCadastrais : retornoSolicitacoesCadastrais )