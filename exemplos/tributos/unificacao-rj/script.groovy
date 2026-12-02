

// Parametros
tokenTributos = parametros.tokenTributos.valor;
tokenProcuradoria = parametros.tokenTributos.valor;
//imprimir 'token : '+token
contAntigo = parametros.contribuinteAtual.selecionado.valor
//imprimir 'Cont old : '+contAntigo
contNovo = parametros.contribuinteNovo.selecionado.valor
//imprimir 'Cont new : '+contNovo
ticket = 'Ticket '+parametros.ticket.valor
cpfcnpjProc = parametros.cpfcnpjProc.valor

// Declaração das Variáveis
i_pessoas_old = 0
i_pessoas_new = 0
i_pessoas_proc = 0
listaDeb = []
listaDiv = []
listaParc = []
listaImo = []

nome_old = ''
nome_new = ''
logUnif = Arquivo.novo('logUnif.txt', 'txt');

// Declaração das Fontes
fonteContribuintes = Dados.tributos.v2.contribuintes;

// Importa componentes

// Componente responsável pelo envio do service layer
//envio = importar "envio_service_layer"

// Declarações de funções

registrar = { tokenAtualiza,json,servicoAtualiza ->
  	
   	urlBase = 'https://tributos.betha.cloud/service-layer-tributos/api'  		
  
  	url = urlBase+servicoAtualiza;
  
  	// 2.1 ENVIO DE AJUSTE 
	ret = Http.servico(url).cabecalho('Content-Type', 'application/json').chaveIntegracao(tokenAtualiza).aceitarTipoMidia('application/json').PATCH(json)
	
  	//2.2 RECEBENDO O ID LOTE
  	jsonRet = ret.json();
	idLote = jsonRet.idLote;
	urlGet = url+'/'+idLote;
  
  	//2.3 RECEBENDO A RESPOSTA DO STATUS DO ENVIO 
	retornoEnvio = Http.servico(urlGet).cabecalho('Content-Type', 'application/json').chaveIntegracao(tokenAtualiza).aceitarTipoMidia('application/json').GET()
  	resp = retornoEnvio.json();
	statusLote = resp.statusLote;
  	imprimir "Consultando lote $idLote"; 
}


criacao = { tokenAtualiza,json,servicoAtualiza ->
  	
   	urlBase = 'https://tributos.betha.cloud/service-layer-tributos/api'  		
  
  	url = urlBase+servicoAtualiza;
  
  	// 2.1 ENVIO DE AJUSTE 
	ret = Http.servico(url).cabecalho('Content-Type', 'application/json').chaveIntegracao(tokenAtualiza).aceitarTipoMidia('application/json').POST(json)
	
  	//2.2 RECEBENDO O ID LOTE
  	jsonRet = ret.json();
	idLote = jsonRet.idLote;
	urlGet = url+'/'+idLote;
  
  	//2.3 RECEBENDO A RESPOSTA DO STATUS DO ENVIO 
	retornoEnvio = Http.servico(urlGet).cabecalho('Content-Type', 'application/json').chaveIntegracao(tokenAtualiza).aceitarTipoMidia('application/json').GET()
  	resp = retornoEnvio.json();
	statusLote = resp.statusLote;
  	imprimir "Consultando lote $idLote"; 
}

registrarP = { tokenAtualiza,json,servicoAtualiza ->

    urlBase = 'https://procuradoria.betha.cloud/service-layer-procuradoria/api'	
  	
  	url = urlBase+servicoAtualiza;
  
  	// 2.1 ENVIO DE AJUSTE 
	ret = Http.servico(url).cabecalho('Content-Type', 'application/json').chaveIntegracao(tokenAtualiza).aceitarTipoMidia('application/json').PATCH(json)
	
  	//2.2 RECEBENDO O ID LOTE
  	jsonRet = ret.json();
	idLote = jsonRet.idLote;
	urlGet = url+'/'+idLote;
  
  	//2.3 RECEBENDO A RESPOSTA DO STATUS DO ENVIO 
	retornoEnvio = Http.servico(urlGet).cabecalho('Content-Type', 'application/json').chaveIntegracao(tokenAtualiza).aceitarTipoMidia('application/json').GET()
  	resp = retornoEnvio.json();
	statusLote = resp.statusLote;
  	imprimir "Consultando lote $idLote"; 
}

// Busca o crédito do lancamento
def buscaCred = { idCred ->
  	fonteCreditosTributarios = Dados.tributos.v2.creditosTributarios;
	filtroCreditosTributarios = "id = $idCred"
	dadosCreditosTributarios = fonteCreditosTributarios.busca(criterio: filtroCreditosTributarios,campos: "abreviatura, descricao")

  	credTrib = ''
	percorrer (dadosCreditosTributarios) { itemCreditosTributarios ->
		credTrib = itemCreditosTributarios.abreviatura + ' '+itemCreditosTributarios.descricao
	}
  retornar credTrib
}

// Busca os ids dos contribuintes

// -- Id do contribuinte antigo
filtroContribuintes = "codigo = '$contAntigo'"
dadosContribuintes = fonteContribuintes.busca(criterio: filtroContribuintes)
percorrer (dadosContribuintes) { antigo ->
	i_pessoas_old = antigo.id
}

imprimir 'Id pessoa antiga '+i_pessoas_old

// -- Id do contribuinte novo
filtroContribuintes = "codigo = '$contNovo'"
dadosContribuintes = fonteContribuintes.busca(criterio: filtroContribuintes)
percorrer (dadosContribuintes) { novo ->
	i_pessoas_new = novo.id
}

imprimir 'Id pessoa nova '+i_pessoas_new

imprimir "1. Início do processo de unificação "
logUnif.escrever("1. Início do processo de unificação ")
logUnif.novaLinha() 

imprimir "	1.1 Os registros de tributos lançados do contribuinte  "+contAntigo +" "+" para o contribuinte "+contNovo
logUnif.escrever("	1.1 Os registros de tributios lançados do contribuinte  "+contAntigo +" "+" para o contribuinte "+contNovo)
logUnif.novaLinha() 
logUnif.novaLinha() 

imprimir "2. Lançamentos ------------ "
logUnif.escrever("2. Lançamentos ------------ ")
logUnif.novaLinha() 

json = []



fonteLancamentos = Dados.tributos.v2.lancamentos;
filtroLancamentos = "contribuinte.id = $i_pessoas_old"
dadosLancamentos = fonteLancamentos.busca(criterio: filtroLancamentos,ordenacao: "ano,dhLancamento asc")

cont = 1
i_lanctos = 0
percorrer (dadosLancamentos) { itemLancamentos ->
	i_lanctos = itemLancamentos.id
	nomeCred = buscaCred(itemLancamentos.idCreditoTributario)
  	imprimir "Crédito : "+nomeCred + ' Ano : '+itemLancamentos.ano + ' Situação : '+itemLancamentos.situacao.descricao + ' Simulado : ' + itemLancamentos.simulado.descricao 
	logUnif.escrever(cont + " - Crédito : "+nomeCred + ' Ano : '+itemLancamentos.ano + ' Situação : '+itemLancamentos.situacao.descricao + ' Simulado : ' + itemLancamentos.simulado.descricao+ ' Contribuinte atual '+ i_pessoas_old + ' Contribuinte novo '+i_pessoas_new) 	  	
  	logUnif.novaLinha() 
  	cont++
    
	json =  JSON.escrever([idIntegracao : ticket,
                    					  lancamentos: [idGerado : [id: i_lanctos],
                                          idPessoa :    i_pessoas_new,           
                                	      idPessoaAtual: i_pessoas_old
                    					  ]
                                     	]);   

   imprimir json
  

 ret = registrar(tokenTributos,json,'/lancamentos')
 //imprimir ret	
  
}

json = []
logUnif.escrever("3. Receitas Diversas ------------ ")
imprimir "3. Receitas Diversas ------------ "
logUnif.novaLinha() 

json = []

cont = 1
fonteReceitasDiversas = Dados.tributos.v2.receitasDiversas;
filtroReceitasDiversas = "contribuinte.id = $i_pessoas_old"
dadosReceitasDiversas = fonteReceitasDiversas.busca(criterio: filtroReceitasDiversas)
	percorrer (dadosReceitasDiversas) { itemReceitasDiversas ->
      	i_rec_div = itemReceitasDiversas.id		
      	logUnif.escrever(cont + ' - Codigo '+itemReceitasDiversas.codigo + ' data '+itemReceitasDiversas.dataReceitaDiversa.formatar("dd/MM/yyyy") + ' serviço '+itemReceitasDiversas.descricaoServico + ' Contribuinte atual '+ i_pessoas_old + ' Contribuinte novo '+i_pessoas_new) 
		imprimir 'Codigo '+itemReceitasDiversas.codigo + ' data '+itemReceitasDiversas.dataReceitaDiversa.formatar("dd/MM/yyyy") + ' serviço '+itemReceitasDiversas.descricaoServico
      	logUnif.novaLinha() 
      	cont++	
      
      
		json =  JSON.escrever([idIntegracao : ticket,
											receitasDiversas: [idGerado : [id: i_rec_div],
                                          	idPessoa :    i_pessoas_new           
                    					  	]
                              ]);   
      
      	imprimir json	
      
     
     ret = registrar(tokenTributos,json,'/receitasDiversas') 	
	 //imprimir ret
}

json = []
logUnif.escrever("2. Débitos ------------ ")
imprimir "2. Débitos ------------ "
logUnif.novaLinha() 


cont = 0
fonteDebitos = Dados.tributos.v2.debitos;
filtroDebitos = "contribuinte.id = $i_pessoas_old"
dadosDebitos = fonteDebitos.busca(criterio: filtroDebitos)

percorrer (dadosDebitos) { itemDebitos ->
  	i_debitos = itemDebitos.id
  	nomeCred = itemDebitos.abreviaturaCredito
  	venctoDeb = itemDebitos.dtVencimento.formatar("dd/MM/yyyy")
  	sit = itemDebitos.situacao.descricao
  	logUnif.escrever(cont + " - Crédito : "+nomeCred + ' Vencto : '+venctoDeb + ' Situação : '+sit +  ' Contribuinte atual '+ i_pessoas_old + ' Contribuinte novo '+i_pessoas_new) 
	imprimir "Crédito : "+nomeCred + ' Vencto : '+venctoDeb + ' Situação : '+sit  
	logUnif.novaLinha()   
  	cont++
  
  	se (sit == 'Paga'){ 
      	imprimir itemDebitos
  		listaDeb <<  itemDebitos.id
    }
                     
  	json =  JSON.escrever([idIntegracao : ticket,
                    					  guias: [idGerado : [id: i_debitos],
                                          idPessoas :    i_pessoas_new,
                                          idPessoaAtual : i_pessoas_old        
                    					  ]
                                     	]);  
  
   imprimir json
  
  
  ret = registrar(tokenTributos,json,'/guias')
  //imprimir ret	

}   

json = []
logUnif.escrever("4. Pagamento dos Débitos ------------ ")
imprimir "4. Pagamento dos Débitos ------------ "
logUnif.novaLinha() 
cont = 0


percorrer(listaDeb){deb ->
  	i_debitos = deb
	fontePagamentos = Dados.tributos.v2.pagamentos;
	filtroPagamentos = "debito.id = $i_debitos"
	dadosPagamentos = fontePagamentos.busca(criterio: filtroPagamentos)
  	  
	percorrer (dadosPagamentos) { itemPagamentos ->
      	data_vencto = itemPagamentos.debito.dtVencimento.formatar("dd/MM/yyyy")
 		imprimir 'Referente '+itemPagamentos.debito.referente.tipo +' '+itemPagamentos.debito.referente.codigo + ' '+ itemPagamentos.debito.abreviaturaCredito + ' vcto '+data_vencto
  		logUnif.escrever(cont + ' - Referente '+itemPagamentos.debito.referente.tipo.descricao +' '+itemPagamentos.debito.referente.codigo + ' '+ itemPagamentos.debito.abreviaturaCredito + ' vcto '+data_vencto + ' Contribuinte atual '+ i_pessoas_old + ' Contribuinte novo '+i_pessoas_new) 
		logUnif.novaLinha()   
  		cont++

	  	i_pagtos = itemPagamentos.id
      
	  	json =  JSON.escrever([idIntegracao : ticket,
											pagamentos: [idGerado : [id: i_pagtos],
                                          	idPessoas :    i_pessoas_new           
                    					  	]
                              ]);   
      
   		imprimir json	
  
 		
      	ret = registrar(tokenTributos,json,'/pagamentos')
		//imprimir ret
  }
}



json = []
logUnif.escrever("5. Dívidas ------------ ")
imprimir "5. Dívidas ------------ "
logUnif.novaLinha() 

fonteDividas = Dados.tributos.v2.dividas;
filtroDividas = "contribuinte.id = $i_pessoas_old"
dadosDividas = fonteDividas.busca(criterio: filtroDividas)
cont = 0

listaExec = []
i_pessoas_proc = 0
nomeAtual = ''
docAtual = ''

fontePessoas = Dados.procuradoria.v2.pessoas;
		filtroPessoas = "cpfCnpj = '$cpfcnpjProc' and situacao = 'ATIVADO'"
		dadosPessoas = fontePessoas.buscar(criterio: filtroPessoas)

      	i_pessoas_proc = 0
      	
		percorrer (dadosPessoas) { itemPessoas ->
			i_pessoas_proc = itemPessoas.id
          	nomeAtual = itemPessoas.nome
            docAtual =  itemPessoas.cpfCnpj 
}

pessoaAntigaProc = 0

percorrer (dadosDividas) { itemDividas ->
	i_dividas = itemDividas.id
  	codigoDiv = itemDividas.codigo
	nomeCred = itemDividas.creditoTributario.abreviatura
  	venctoDeb = itemDividas.dataVencimento.formatar("dd/MM/yyyy")
  	sit = itemDividas.situacaoDivida.descricao
  	cpfCNPJ = itemDividas.contribuinte.cpfCnpj
  	
  	logUnif.escrever(cont + " - Crédito : "+nomeCred + ' Vencto : '+venctoDeb + ' Situação : '+sit + ' Contribuinte atual '+ i_pessoas_old + ' Contribuinte novo '+i_pessoas_new) 
	imprimir "Codigo "+codigoDiv + " Crédito : "+nomeCred + ' Vencto : '+venctoDeb + ' Situação : '+sit  
  	logUnif.novaLinha()   
  	
  
  	cont++
  
  	se (sit == 'Paga'){ 
      	imprimir itemDividas
  		listaDiv <<  i_dividas
    }
  
  	json =  JSON.escrever([idIntegracao : ticket,
											dividas: [idGerado : [id: i_dividas],
                                          	idPessoa :    i_pessoas_new           
                    					  	]
                              ]);   
      
   	imprimir json
  
  	
  	ret = registrar(tokenTributos,json,'/dividas')
	//imprimir ret
  
  // Alterando o contribuinte no procuradoria
  
   	fonteDividas = Dados.procuradoria.v2.dividas;
	filtroDividas = "idUnico = $codigoDiv"
	dadosDividas = fonteDividas.buscar(criterio: filtroDividas)
	json = []
   
  
	percorrer (dadosDividas) { itemDividasP ->
      	imprimir itemDividasP
        pessoaAntigaProc = itemDividasP.idPessoa
      
      	i_dividas_proc = itemDividasP.id
      
      	logUnif.escrever('Antes Procuradoria : idPessoa '+ itemDividasP.idPessoa + ' Nome '+itemDividasP.nomePessoa + ' Doc '+ itemDividasP.cpfCnpj)
      	imprimir 'Antes Procuradoria : idPessoa '+ itemDividasP.idPessoa + ' Nome '+itemDividasP.nomePessoa + ' Doc '+ itemDividasP.cpfCnpj
  		logUnif.novaLinha() 
      	
     	
      
		logUnif.escrever('Depois Procuradoria : idPessoa '+ i_pessoas_proc + ' Nome '+nomeAtual + ' Doc '+ docAtual)
      	imprimir 'Depois Procuradoria : idPessoa '+ i_pessoas_proc + ' Nome '+nomeAtual + ' Doc '+ docAtual
  		logUnif.novaLinha() 
      	
      	json =  JSON.escrever([idIntegracao : ticket,
											dividas: [idGerado : [id: i_dividas_proc],
                                          	idPessoa :    i_pessoas_proc           
                    					  	]
                              ]);  
      
      	imprimir json
        ret = registrarP(tokenProcuradoria,json,'/dividas')
      
      
      	fonteExecucoesFiscaisDividas = Dados.procuradoria.v2.execucoesFiscaisDividas;
		filtroExecucoesFiscaisDividas = "idDivida = $i_dividas_proc"
		dadosExecucoesFiscaisDividas = fonteExecucoesFiscaisDividas.buscar(criterio: filtroExecucoesFiscaisDividas)
      
		percorrer (dadosExecucoesFiscaisDividas) { itemExecucoesFiscaisDividas ->
          	i_exec = itemExecucoesFiscaisDividas.idExecucaoFiscal
		
      		listaExec << i_exec
        	imprimir itemExecucoesFiscaisDividas
          
       }  
    }
 }

//documentos do procuradoria
/*
docsProc = Dados.procuradoria.v1.documentosDividaScript.buscar(criterio: "idPessoa = $pessoaAntigaProc")

percorrer (docsProc) { d ->
imprimir "mudando documentos emitidos no Procuradoria"
    	json =  JSON.escrever([idIntegracao : ticket,
											documentosDivida: [idGerado : [id: d.id],
                                          	idPessoa :    i_pessoas_proc           
                    					  	]
                              ]);  
      
  imprimir json
  
  ret = registrarP(tokenProcuradoria,json,'/documentosDivida')
}
*/
//

percorrer(listaExec.unique()){x->
  
   w_exec = x
  
  fonteExecucoesFiscais = Dados.procuradoria.v2.execucoesFiscais;
			filtroExecucoesFiscais = "id = $w_exec"
			dadosExecucoesFiscais = fonteExecucoesFiscais.buscar(criterio: filtroExecucoesFiscais)

			percorrer (dadosExecucoesFiscais) { itemExecucoesFiscais ->
				logUnif.escrever('Execucao Fiscal '+itemExecucoesFiscais.codigoExecucao+' Petição '+itemExecucoesFiscais.idPeticao+'/'+itemExecucoesFiscais.anoPeticao + ' Processo '+itemExecucoesFiscais.processo + ' idContribuinte Atual '+itemExecucoesFiscais.idExecutado+' Id Novo contribuinte '+i_pessoas_proc) 
				imprimir 'Execucao Fiscal '+itemExecucoesFiscais.codigoExecucao+' Petição '+itemExecucoesFiscais.idPeticao+'/'+itemExecucoesFiscais.anoPeticao + ' Processo '+itemExecucoesFiscais.processo + ' idContribuinte Atual '+itemExecucoesFiscais.idExecutado+' Id Novo contribuinte '+i_pessoas_proc
  				logUnif.novaLinha()   	
 }	
  
  	json =  JSON.escrever([idIntegracao : ticket,
											execucoesFiscais: [idGerado : [id: w_exec],
                                          	idExecutado :    i_pessoas_proc           
                    					  	]
                              ]);  
      
  imprimir json
  
  ret = registrarP(tokenProcuradoria,json,'/execucoesFiscais')
  
}




json = []
logUnif.escrever("6. Pagamento das Dívidas ------------ ")
imprimir "6. Pagamento das Dívidas ------------ "
logUnif.novaLinha() 
cont=0

percorrer(listaDiv){div ->
  	i_dividas = div
 	
	fontePagamentos = Dados.tributos.v2.pagamentos;
	filtroPagamentos = "divida.id = $i_dividas"
	dadosPagamentos = fontePagamentos.busca(criterio: filtroPagamentos)
  	  
	percorrer (dadosPagamentos) { itemPagamentos ->
  		imprimir itemPagamentos	
	  	i_pagtos = itemPagamentos.id
      	data_vencto = itemPagamentos.divida.dataVencimento.formatar("dd/MM/yyyy")
      	imprimir 'Referente '+itemPagamentos.divida.referente.tipo +' '+itemPagamentos.divida.referente.codigo + ' '+ itemPagamentos.debito.abreviaturaCredito + ' vcto '+data_vencto
  		logUnif.escrever(cont + ' - Referente '+itemPagamentos.divida.referente.tipo +' '+itemPagamentos.divida.referente.codigo + ' '+ itemPagamentos.debito.abreviaturaCredito + ' vcto '+data_vencto + ' Contribuinte atual '+ i_pessoas_old + ' Contribuinte novo '+i_pessoas_new) 
		logUnif.novaLinha()   
      	cont++
      
      
	  	json =  JSON.escrever([idIntegracao : ticket,
											pagamentos: [idGerado : [id: i_pagtos],
                                          	idPessoas :    i_pessoas_new           
                    					  	]
                              ]);   
      
   		imprimir json	
  
 		
      	ret = registrar(tokenTributos,json,'/pagamentos')
		//imprimir ret
	}
}


json = []
logUnif.escrever("7. Acordos das Dívidas ------------ ")
imprimir "7. Acordos das Dívidas ------------ "
logUnif.novaLinha() 
cont=0

fonteParcelamentos = Dados.tributos.v2.parcelamentos;
filtroParcelamentos = "contribuinte.id = $i_pessoas_old"
dadosParcelamentos = fonteParcelamentos.busca(criterio: filtroParcelamentos)

percorrer (dadosParcelamentos) { itemParcelamentos ->
  	i_acordos = itemParcelamentos.id
  	listaParc << i_acordos
  	nro = itemParcelamentos.nroParcelamento
  	ano = itemParcelamentos.anoParcelamento
  	sit = itemParcelamentos.situacao.descricao
	cont++  
  	
  	
  	logUnif.escrever("Codigo "+nro + " Ano : "+ano + ' Situação : '+sit + ' Contribuinte atual '+ i_pessoas_old + ' Contribuinte novo '+i_pessoas_new + ' Contribuinte atual '+ i_pessoas_old + ' Contribuinte novo '+i_pessoas_new) 
	imprimir "Codigo "+nro + " Ano : "+ano + ' Situação : '+sit                     
	logUnif.novaLinha()  
  

	json =  JSON.escrever([idIntegracao : ticket,
											parcelamentos: [idGerado : [id: i_acordos],
                                          	idPessoas :    i_pessoas_new           
                    					  	]
                              ]);   
      
	imprimir json	


	
  	ret = registrar(tokenTributos,json,'/parcelamentos')
	//imprimir ret
}  


json = []
logUnif.escrever("8. Pagamento das Parcelas dos Parcelamentos ------------ ")
imprimir "8. Pagamento das Parcelas dos Parcelamentos ------------ "
logUnif.novaLinha() 
cont=0	

percorrer(listaParc){parc ->
  	i_aco = parc
	fontePagamentos = Dados.tributos.v2.pagamentos;
  	imprimir 'pes '+i_pessoas_old + ' acordo '+i_aco
  	filtroPagamentos = "idContribuinte = $i_pessoas_old and parcela.parcelamento.id = $i_aco"
	dadosPagamentos = fontePagamentos.busca(criterio: filtroPagamentos)
  	  
	percorrer (dadosPagamentos) { itemPagamentos ->
  		imprimir itemPagamentos	
	  	i_pagtos = itemPagamentos.id
      	logUnif.escrever(cont + " - Codigo "+itemPagamentos.parcela.parcelamento.nroParcelamento + " Ano : "+itemPagamentos.parcela.parcelamento.anoParcelamento + ' Contribuinte atual '+ i_pessoas_old + ' Contribuinte novo '+i_pessoas_new) 
		imprimir cont + " - Codigo "+itemPagamentos.parcela.parcelamento.nroParcelamento + " Ano : "+itemPagamentos.parcela.parcelamento.anoParcelamento
		logUnif.novaLinha()  
      
	  	json =  JSON.escrever([idIntegracao : ticket,
											pagamentos: [idGerado : [id: i_pagtos],
                                          	idPessoas :    i_pessoas_new           
                    					  	]
                              ]);   
      
   		imprimir json	
  
 		
      	ret = registrar(tokenTributos,json,'/pagamentos')
		//imprimir ret
   }
}


json = []
logUnif.escrever("9. Atualizando o contribuinte dos imóveis ------------ ")
imprimir "9. Atualizando o contribuinte dos imóveis ------------  "
logUnif.novaLinha() 
cont = 0

fonteImoveis = Dados.tributos.v2.imoveis;
filtroImoveis = "responsavel.id = $i_pessoas_old"
dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)

percorrer (dadosImoveis) { itemImoveis ->
	i_imoveis = itemImoveis.id
  
  	listaImo << i_imoveis
  
  	
  	logUnif.escrever(cont + " - Codigo "+itemImoveis.codigo + ' Contribuinte atual '+ i_pessoas_old + ' Contribuinte novo '+i_pessoas_new) 
	imprimir "Codigo "+itemImoveis.codigo
	logUnif.novaLinha()  
  	cont++
  
  	json =  JSON.escrever([idIntegracao : ticket,
											imoveis: [idGerado : [id: i_imoveis],
                                          	idPessoa :    i_pessoas_new           
                    					  	]
                              ]);   
      
   		imprimir json
  	
  	
  	ret = registrar(tokenTributos,json,'/imoveis')
	//imprimir ret
}


json = []
logUnif.escrever("9. Atualizando o proprietário dos imóveis ------------ ")
imprimir "9. Atualizando o proprietário dos imóveis ------------ "
logUnif.novaLinha() 
cont = 0

fonteImoveis = Dados.tributos.v2.imoveis;
filtroImoveis = "responsavel.id = $i_pessoas_new"
dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)

percorrer (dadosImoveis) { itemImoveis ->

  i_imoveis = itemImoveis.id
fonteProprietarios = Dados.tributos.v2.imovel.proprietarios;
filtroProprietarios = "contribuinte.id = $i_pessoas_old"
dadosProprietarios = fonteProprietarios.busca(criterio: filtroProprietarios,parametros:["idImovel":i_imoveis])
  
percorrer (dadosProprietarios) { itemProprietarios ->
  		imprimir itemProprietarios
		i_perc = itemProprietarios.id
  
	  	json =  JSON.escrever([idIntegracao : ticket,
											imoveisResponsaveis: [idGerado : [id: i_perc],
                                          	idPessoa :    i_pessoas_new              
                    					  	]
        	                      ]);   
		imprimir json
  
  		
  		ret = registrar(tokenTributos,json,'/imoveisResponsaveis')
		//imprimir ret
	}
 }

// Altera as guias de pagamento

json = []
logUnif.escrever("10. Atualizando o Econômico  ------------ ")
imprimir "10. Atualizando o Econômico ------------  "
logUnif.novaLinha() 


fonteEconomicos = Dados.tributos.v2.economicos;
filtroEconomicos = "contribuinte.id =  $i_pessoas_old"
dadosEconomicos = fonteEconomicos.busca(criterio: filtroEconomicos)

percorrer (dadosEconomicos) { itemEconomicos ->
	i_economicos = itemEconomicos.id
  	
  		json =  JSON.escrever([idIntegracao : ticket,
											economicos: [idGerado : [id: i_economicos],
                                          	idPessoa :    i_pessoas_new              
                    					  	]
                              ]);   
		imprimir json
  		ret = registrar(tokenTributos,json,'/economicos')
		imprimir ret
  
}

//   Desativando o contribuinte

json = []
logUnif.escrever("12. Atualizando a situação do contribuinte  ------------ ")
imprimir "12. Atualizando a situação do contribuinte ------------  "
logUnif.novaLinha() 


	json = []

	json =  JSON.escrever([idIntegracao : ticket,
											pessoas: [idGerado : [id: i_pessoas_old],
                                          	situacao :    'DESATIVADO'           
                    					  	]
                              ]);   
	imprimir json	

	
	ret = registrar(tokenTributos,json,'/pessoas')	
	//imprimir ret

Resultado.arquivo(logUnif, 'logUnif.txt', 'LogUnif'); 