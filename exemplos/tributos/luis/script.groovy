registrar = { json,servicoAtualiza ->
  	
   	urlBase = 'https://tributos.betha.cloud/service-layer-tributos/api'  		
  
  	url = urlBase+servicoAtualiza;
  
  	// 2.1 ENVIO DE AJUSTE 
	ret = Http.servico(url).cabecalho('Content-Type', 'application/json').chaveIntegracao('<REDIGIDO>').aceitarTipoMidia('application/json').PATCH(json)
	
  	//2.2 RECEBENDO O ID LOTE
  	jsonRet = ret.json();
	idLote = jsonRet.idLote;
	urlGet = url+'/'+idLote;
  
  	//2.3 RECEBENDO A RESPOSTA DO STATUS DO ENVIO 
	retornoEnvio = Http.servico(urlGet).cabecalho('Content-Type', 'application/json').chaveIntegracao('<REDIGIDO>').aceitarTipoMidia('application/json').GET()
  	resp = retornoEnvio.json();
	statusLote = resp.statusLote;
  	imprimir "Consultando lote $idLote: "+statusLote; 
  	 nr_Tentativas = 0 
  
  	percorrer(enquanto: {statusLote == 'NAO_PROCESSADO' || statusLote == 'EM_PROCESSAMENTO'  || statusLote == 'AGENDADO' }) {
		esperar 20.segundo;
      	resp = retornoEnvio.json();
		statusLote = resp.statusLote;
      	imprimir "Consultando lote $idLote: "+statusLote; 
      
     	nr_Tentativas++
      
      	se (nr_Tentativas > 100){
      		suspender 'Execesso de tentativas'
	    }  
	}
  
	se(statusLote =='PROCESSADO_COM_ERRO'){
    	imprimir resp.retorno
    }  
  
}


fonteContribuintes = Dados.tributos.v2.contribuintes;
filtroContribuintes = "codigo = '199'"
dadosContribuintes = fonteContribuintes.busca(criterio: filtroContribuintes)

percorrer (dadosContribuintes) { y ->
  
  fonteTelefones = Dados.tributos.v2.contribuinte.telefones;
  dadosTelefones = fonteTelefones.busca(criterio: "",parametros:["idContribuinte":y.id])
  
  percorrer (dadosTelefones) { itemTelefones ->
    	suspender itemTelefones	
		//jsonTel =  '{"idIntegracao" : "Teste", "pessoasTelefones": {"idPessoa": '+y.id+',"tipo": "FIXO","principal": "SIM","descricao": " ","numero": "4899999999" ,"ordem":0,"observacao": "Teste"}}';     
    	jsonTel =JSON.escrever([idIntegracao : 'teste' + itemTelefones.id,
											pessoas: [idGerado : [id: itemTelefones.id],
                                          	principal: "NAO"
                    					  	]
                              ]);   
  		imprimir 	jsonTel
  
  		ret = registrar(jsonTel,'/pessoasTelefones')		
  }
}  