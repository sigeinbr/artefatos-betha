def bearer = parametros.token.valor
def userAccess = parametros.userAccess.valor
def appContext = parametros.appContext.valor
p_entidade = parametros.p_entidade.selecionado.valor;
dataInicial = parametros.dataInicial.valor?:Datas.data(2100,12,31);
dataInicial = dataInicial.format("yyyy-MM-dd");
dataFinal = parametros.dataFinal.valor?:Datas.data(2100,12,31);
dataFinal = dataFinal.format("yyyy-MM-dd");


fonteContratacoes = Dados.contratos.v1.contratacoes;

filtroContratacoes = "entidade.id = $p_entidade and dataAssinatura >= $dataInicial and dataAssinatura <= $dataFinal"

dadosContratacoes = fonteContratacoes.busca(criterio: filtroContratacoes, campos:"id")

percorrer (dadosContratacoes) { itemContratacoes ->
  imprimir "id: " + item.id
  
   servico = Http.servico('https://contratos.betha.cloud/contratos/api/contratacoes/'+item.id)
         resposta = servico.cabecalho('Authorization','Bearer '+bearer)
        				   .cabecalho('Content-Type','application/json') 
                           .cabecalho('user-access',userAccess)
  						   .cabecalho('App-Context',appContext)
                           .GET();  
  
   		def getResultado = ''        
        getResultado = resposta.conteudo().toString()    
  		imprimir "Get 1:" + getResultado
  
   servico = Http.servico('https://contratos.betha.cloud/contratos/api/contratacoes/'+item.id)  
         resposta = servico.cabecalho('Authorization','Bearer '+bearer)
        				   .cabecalho('Content-Type','application/json') 
                           .cabecalho('user-access', userAccess) 
                           .cabecalho('App-Context', appContext) 
                           .PUT(getResultado,Http.JSON); 
  imprimir "Put:" + resposta.codigo()
}
