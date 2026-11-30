//Importação de lançamentos de eventos 
//Para demonstração a entrada de dados será via SL, posteriormente criar fonte de escrita

String token = ''
String url = 'https://pessoal.betha.cloud'
String path = 'service-layer/v1/api'

def analisaRetorno = { retorno, tipo ->
  def items = retorno.size()
  for (item in retorno){
    def idGerado = item.idGerado
    def idIntegracao = item.idIntegracao
    def status = item.situacao
    
    if (status == 'ERRO') { 
      imprimir idGerado
      imprimir idIntegracao
      imprimir status
      imprimir item.mensagem       
    }
    
    def registro = [ tipoRegistro : tipo , identificador : idIntegracao , conteudo : [ id : idGerado ] ]
    
    //registros.push(registro)
    
    /**Aqui o dado deve ser gravado em uma fonte de escrita **/
  }
}

/*--------------------------------------------------------------------------------------------------*/

def consultaLote = { lote, tipoRegistro ->
  boolean processado
  while(! processado ){
    imprimir "${url}/${path}/lotes/${lote}"
    def response = Http.servico("${url}/${path}/${tipoRegistro}/lotes/${lote}").cabecalho('Authorization', 'Bearer '+ token ).GET()
    if (response.sucesso()) {
      def json =  response.json()
      imprimir json.situacao
      if (json.situacao.equals('EXECUTADO')) {
        processado = true
        analisaRetorno(json.retorno, tipoRegistro)
      }
    }
  }
}

/*--------------------------------------------------------------------------------------------------*/

def enviar = { endpoint, lote  ->
  def response = Http.servico("${url}/${path}/${endpoint}").cabecalho('Authorization', 'Bearer ' + token).POST(lote, Http.JSON)
  
  if (response.sucesso()) {
    imprimir "Lote enviado com sucesso para ${endpoint}! "
    
    def retornoLote =  response.json()
    consultaLote(retornoLote.id, endpoint)
    
  } else {
    imprimir 'Não foi possivel enviar o lote'
    response.imprimir()
  }
}

def buscar = { tipo, id ->
  return registros.find{ it.tipoRegistro == tipo && it.identificador == id }
}

exportar(enviar : enviar, buscar : buscar )