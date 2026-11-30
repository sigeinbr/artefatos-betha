//Criado por André Brunelli em 18/09/2019
//Comunicação com o portal do gestor, componente genérico

def getMensagemStatusCode = importar("http_status_code_message").getMensagemStatusCode

fonteFonteGenerica = Dados.folha.v2.fonteGenerica
fonteMatriculas = Dados.pessoal.v2.matriculas

//String url = 'https://portalgestor.test.betha.cloud'  // Ambiente de Testes
String url = 'https://portaldogestor.betha.cloud'  // Ambiente de Produção
String path = 'service-layer-portal-gestor/api/pessoal'

def getSize = { value ->
  if ( value == null ) return 0;  
  if ( value.getClass().find{ it ==~ /.*ArrayList/ } ) return value.size();  
  if ( value.getClass().find{ it ==~ /.*LinkedHashMap/ } ) return value.size();  
  return value.toString().length()                                                  
}                                                                                    

def removeNulls = { map ->                                                     
  map.collectEntries { k, v -> [k, v instanceof Map ? owner.call(v) : v]}           
  //.findAll { k, v -> ( v != null || v.size() > 0 ) }                      
  .findAll { k, v -> ( getSize(v) > 0 ) }                                   
}   

def buscarTodos = { tipo -> 
  return fonteFonteGenerica.busca(valorPadrao : true, criterio: "tipoRegistro = '${tipo}'", campos: "id, identificador, tipoRegistro, conteudo")
}

def buscaUltimoIdentificador = { tipo ->
  def ultimoId = fonteFonteGenerica.busca(valorPadrao : true, primeiro : true, criterio: "tipoRegistro = '${tipo}'", campos: "id", ordenacao: "id desc")  
  return ultimoId ? ultimoId.identificador : 0
}  

def buscaPorIdentificador = { tipo, identificador, somenteID = false, dados = []  ->
  imprimir "tipo : ${tipo}"
  imprimir "identificador : ${identificador}"
  
  def prefix = ''
  if(!tipo.startsWith('portal_gestor_')){
    prefix = "portal_gestor_"
  }
  def json
  if ( dados.size() > 0 ){
    json = dados.find{ it.identificador == identificador.toString() }
  }else{
    json = fonteFonteGenerica.busca(valorPadrao : true,  primeiro : true , criterio : "tipoRegistro = '${prefix}${tipo.trim()}' and identificador = '${identificador.toString().trim()}'" ,  campos: "id, identificador, tipoRegistro, conteudo", ordenacao: "id desc" )
  }
  
  if ( somenteID ){ return json?.id }
  
  def idGerado = json?.conteudo
  
  if(idGerado == null || idGerado.toString().trim().isEmpty()) { return null }
  
  return idGerado 
}

def analisaRetorno = { jsonRetorno, tpRegistro , operacao ->
  boolean reenviarLote = false
  
  def retorno = jsonRetorno.retorno 
  def prefix = "portal_gestor_" ;
  def tipo = "${prefix}${tpRegistro}".toString()
  def items = retorno.size()
  
  def registros = []
  if ( jsonRetorno?.registros ) registros = jsonRetorno?.registros[0] //Sempre terá apenas um registro
  
  imprimir "jsonRetorno" + jsonRetorno
  
  for (item in retorno){
    def idGerado = item?.idGerado?.id;
    def idIntegracao = item?.idIntegracao;
    def status = item?.status; 
    def mensagem = item?.mensagem;    
    
    if ( ['SUCESSO'].contains(status) ){   
      
      Object registro = [ tipoRegistro : tipo , identificador : idIntegracao , conteudo : idGerado ] 
      
      switch (operacao){
        case 'NOVO' :
        imprimir "Inserindo registro id : ${idIntegracao}"        
        fonteFonteGenerica.importa(conteudo : registro);
        break;
        case 'ALTERACAO' :
        //Não é necessário realizar nenhuma ação neste caso pois o registro já existe no banco
        imprimir "Atualizando registro id : ${idIntegracao} / tipo : ${tipo}"        
        break;
        case 'EXCLUSAO' :
        imprimir "Removendo registro id : ${idIntegracao}"
        def idBancoFolha = buscaPorIdentificador(tipo, idIntegracao, true);
        imprimir "idBancoFolha: " + idBancoFolha
        fonteFonteGenerica.exclui(parametros : [ "id" : idBancoFolha ] );          
        break;
      }      
    }else{
      def regex
      Object registro
      imprimir mensagem
      
      regex = /Não existe um registro com esse ID neste database./
      if ( mensagem ==~ regex ){
        def idBancoFolha = buscaPorIdentificador(tipo, idIntegracao, true);
        //imprimir "idBancoFolha : ${idBancoFolha} "
        fonteFonteGenerica.exclui(parametros : [ "id" : idBancoFolha ] );     
        imprimir "Removendo registro id : ${idIntegracao}"
      }   
      
      
      regex = /Já existe dados para este ano nesta entidade./      
      if ( mensagem ==~ regex ){
        
        registro = [ tipoRegistro : tipo , identificador : idIntegracao , conteudo : item.idExistente.id ] 
        fonteFonteGenerica.importa(conteudo : registro);
        imprimir "Id existente no portal do gestor : ${item.idExistente.id} ... sincronizando!"
        
        reenviarLote = true
      }      
    }
  }
  
  return reenviarLote
}

def consultaLote = { lote, tipoRegistro, env, operacao ->
  boolean processado;
  boolean reenviarLote = false
  imprimir "Verificando retorno do lote :  ${lote}"
  int tentativas = 0
  while( (! processado ) && tentativas < 5 ){        
    esperar 4000 * tentativas;
    def response = Http.servico("${url}/${path}/${tipoRegistro}/${lote}")
    .chaveIntegracao(env.authorization)
    .cabecalho('Content-Type' , 'application/json' )	
    .GET();
    
    if (response.sucesso()){
      def json =  response.json()
      if ( json.statusLote.equals('P') ){
        processado = true;
        reenviarLote = analisaRetorno(json, tipoRegistro, operacao )
      }
    }
    tentativas ++;
    if ( tentativas == 4 ){
      imprimir "O lote ${lote} ainda não foi processado... foram realizadas 5 tentativas."
    }
  }
}

def request = { endpoint, lote, env, operacao ->
  imprimir "${url}/${path}/${endpoint}"
  def response
  if ( operacao.equals('NOVO') ){
    imprimir "Inserindo registro novo."
    response = Http.servico("${url}/${path}/${endpoint}").chaveIntegracao(env.authorization).POST(lote, Http.JSON);    
  }else {
    if ( operacao.equals('ALTERACAO') ){
      imprimir "Atualizando registro existente."
      response = Http.servico("${url}/${path}/${endpoint}").chaveIntegracao(env.authorization).PATCH(lote, Http.JSON);
    }else{
      imprimir "Removendo registro existente."
      response = Http.servico("${url}/${path}/${endpoint}").chaveIntegracao(env.authorization).DELETE(lote, Http.JSON);
    }
    response.imprimir()    
  }
  
  return response
}

def enviar = { endpoint, lote, env, operacao -> 
  boolean reenviarLote = false
  def response = request(endpoint, lote, env, operacao)    
  
  if (response.sucesso()) {
    imprimir "Lote enviado com sucesso para ${endpoint} ! "
    
    def retornoLote = response.json()
    imprimir "retornoLote ${retornoLote}"
    reenviarLote = consultaLote(retornoLote.idLote, endpoint, env, operacao)
    
    
  } else {
    imprimir 'Não foi possivel enviar o lote de testes'
    response.imprimir();
    def statusCode = response.codigo()
    suspender "Não foi possivel enviar o lote. Código do retorno : ${statusCode} - ${getMensagemStatusCode(statusCode)} "
  }
  
  return reenviarLote
}

def remover = { endpoint, lote, env ->
  def response
  response = Http.servico("${url}/${path}/${endpoint}/deletar").chaveIntegracao(env.authorization).POST(lote, Http.JSON);
  
  if (response.sucesso()) {
    imprimir "Lote enviado com sucesso para ${endpoint} ! "
    
    def retornoLote = response.json()
    consultaLote(retornoLote.idLote, endpoint, env)
    
  } else {
    imprimir 'Não foi possivel enviar o lote'
    response.imprimir();
  }
}

def getCompetencias = { exercicio ->
  def competencias = []
  for (int mes = 1; mes <= 12 ; mes++) {
    //competencias.push( exercicio.toString() + '-' + mes.toString().padLeft(2, '0') + '-01'  )
    competencias.push(Datas.data(exercicio, mes, 1))
  }
  return competencias.sort{it}
}

def finalCompetencia = { data, somenteData = false ->
  Calendar calendar = Calendar.getInstance();
  calendar.setTime(data);
  
  def ultimoDia = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);  
  if ( somenteData ){
    return Datas.data(data.ano, data.mes, ultimoDia)
  }
  return Datas.dataHora(data.ano, data.mes, ultimoDia, 23 , 59 )
}

def formataLocalDate = { data -> 
  data.formatar('yyyy-MM-dd').toString()
}

def formataVigenciaIso = { data  ->
  def date = finalCompetencia(data)
  
  if (!date) return null
  
  String vigencia = Datas.formatar(date, 'yyyy-MM-dd@HH:mm').toString()
  
  return vigencia.replaceAll(/(.*)(@)(.*)/) { tudo, grupo1, grupo2, grupo3 -> "$grupo1${'T'}$grupo3" }
}

def buscaPaginadaMetodo ( List objectList, Map params ){
  //Verifica os parâmetros
  try {
    params.max = params.max.toInteger()
    params.offset = params.offset.toInteger()
  } catch (Exception exceptionInstance) {
    params.max = 100
    params.offset = 0
  }
  //Verifica os parâmetros, se não estiverem informados define um padrão...
  if (params.max <= 0) {
    params.max = 100
  }
  //Verifica o total de itens da lista
  def objectInstanceTotal = objectList.size()
  //verify offset.
  if (params.offset < 0 || params.offset > objectInstanceTotal) {
    params.offset = 0
  }
  //Verifica o total de itens a busca a partir do offset.
  Integer bordeInteger = params.max + params.offset
  if (bordeInteger > objectInstanceTotal) {
    bordeInteger = objectInstanceTotal
  }
  
  //Extrai uma sublista dos itens conforme parametros (max, offset)
  def objectSubList = objectList.subList(params.offset, bordeInteger)
  
  return objectSubList
}

def buscaPaginada = { List objectList, Map params ->
  return buscaPaginadaMetodo(objectList, params)
}

def getIdMatricula = { numero, contrato ->
  def idMatricula
  def filtro
  if (contrato == null || contrato == 0 || contrato == '0') {
    idMatricula = fonteMatriculas.busca(primeiro: true, criterio: "codigoMatricula.numero = '${numero.toString().trim()}' and codigoMatricula.contrato is null", campos: "id")?.id
    return idMatricula ? idMatricula : 0
  }
  idMatricula = fonteMatriculas.busca(primeiro: true, criterio: "codigoMatricula.numero = '${numero.toString().trim()}' and codigoMatricula.contrato = '${contrato.toString().trim()}'", campos: "id")?.id
  return idMatricula ? idMatricula : 0
}

def paraData = { valor ->
  def dataString = valor.toString();
  def data;
  
  if ( dataString.length().equals(6) ) dataString += '01'
  try {
    dataString.replaceAll(/(\d{4}).*(\d{2}).*(\d{2})/) { tudo, ano, mes, dia -> data = Datas.data(ano.toInteger(), mes.toInteger(), dia.toInteger()  ) }
    return data
  }catch(ignore){
    suspender "O valor ${valor} não pode ser convertido para uma data válida"
  }
}

def excluirDadosPorTipoSemConteudo = { tipo -> 
  def dadosExcluir = fonteFonteGenerica.busca(criterio: "tipoRegistro = '${tipo}' and conteudo is null" , campos: "id, tipoRegistro", valorPadrao : false)
  dadosExcluir.each { item ->
    imprimir "Excluindo o item : ${item}"
    fonteFonteGenerica.exclui(parametros: ["id": item.id])
  }  
}

exportar(enviar : enviar, 
         remover : remover, 
         buscaPorIdentificador : buscaPorIdentificador, 
         buscaUltimoIdentificador : buscaUltimoIdentificador, 
         buscarTodos : buscarTodos, 
         removeNulls : removeNulls,
         getCompetencias : getCompetencias,
         formataVigenciaIso : formataVigenciaIso,
         buscaPaginada : buscaPaginada,
         getIdMatricula : getIdMatricula,
         finalCompetencia : finalCompetencia,
         formataLocalDate : formataLocalDate,
         paraData : paraData,
         excluirDadosPorTipoSemConteudo : excluirDadosPorTipoSemConteudo)