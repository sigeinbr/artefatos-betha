def bearer = parametros.token.valor
def userAccess = parametros.userAccess.valor
def appContext = parametros.appContext.valor
p_entidade = parametros.p_entidade.selecionado.valor;
dataInicial = parametros.dataInicial.valor?:Datas.data(2100,12,31);
dataInicial = dataInicial.format("yyyy-MM-dd");
dataFinal = parametros.dataFinal.valor?:Datas.data(2100,12,31);
dataFinal = dataFinal.format("yyyy-MM-dd");

fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;

filtroProcessosAdministrativos = "entidade.id = $p_entidade and dataProcesso >= $dataInicial and dataProcesso <= $dataFinal"

dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos, campos:"id")

percorrer (dadosProcessosAdministrativos) { itemProcessosAdministrativos ->
  imprimir "id: " + item.id
  
   servico = Http.servico('https://compras.betha.cloud/compras/api/processosadministrativo/'+item.id)
         resposta = servico.cabecalho('Authorization','Bearer '+bearer)
        				   .cabecalho('Content-Type','application/json') 
                           .cabecalho('user-access', userAccess)
  						   .cabecalho('App-Context', appContext)
                           .GET();  
  
   		def getResultado = ''        
        getResultado = resposta.conteudo().toString()    
  		imprimir "Get 1:" + getResultado
  
   servico = Http.servico('https://compras.betha.cloud/compras/api/processosadministrativo/'+item.id)  
         resposta = servico.cabecalho('Authorization','Bearer '+bearer)
        				   .cabecalho('Content-Type','application/json') 
                           .cabecalho('user-access', userAccess)
                           .cabecalho('App-Context', appContext)
                           .PUT(getResultado,Http.JSON); 
  imprimir "Put:" + resposta.codigo()
}