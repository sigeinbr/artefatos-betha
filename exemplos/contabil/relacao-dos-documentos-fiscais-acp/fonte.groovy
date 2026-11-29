esquema = [
  valorLiquidacao		  : Esquema.numero,
  dataLiquidacao 		  : Esquema.data,
  Pagamentodata 		  : Esquema.data,
  numeroEmpenho	  		  : Esquema.caracter,
  Id					  : Esquema.caracter,
  numeroComprovante		  : Esquema.caracter,
  valorComprovante 		  : Esquema.numero,
  tipoDoct			 	  : Esquema.caracter,
  valorAnulacao			  : Esquema.numero,
  fornecedor			  : Esquema.caracter,
  numeroProcesso          : Esquema.caracter
  ]

fonte = Dados.dinamico.v2.novo(esquema);

p_entidade = parametros.p_entidade.selecionado?.valor?:nulo;
p_numeroEmpenho = parametros.p_numeroEmpenho.valor?:nulo;
p_numeroLiquidacao = parametros.p_numeroLiquidacao.valor?:nulo;
p_numeroDctoFiscal = parametros.p_numeroDctoFiscal.valor?:nulo;
p_dataInicial = parametros.p_dataInicial.valor?:nulo;
p_dataFinal = parametros.p_dataFinal.valor?:nulo;
p_cnpj = parametros.p_cnpj.selecionado?.valor?:nulo;
p_tipoDcto = parametros.p_tipoDcto.selecionado?.valor?:nulo;

imprimir "EMPENHO $p_numeroEmpenho"
//--------------------------FONTES--------------------------
fonteComprovantesLiquidacoes 		= Dados.contabilidade.v1.comprovantesLiquidacoes;
fonteLiquidacoesEmpenhos 			= Dados.contabilidade.v1.liquidacoesEmpenhos;
fontePagamentosVinculosLiquidacoes 	= Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
fonteAnulacoesLiquidacoes 			= Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;

//variaveis
retornoComprovantes = []

buscaComprovantes = {params->
  listaIdLiquidacoesComp = []
  listaComprovantes = []  
  camposComprovantes = "liquidacao.numeroCadastro.numero, liquidacao.id,comprovanteVinculo(id,entidade(id), comprovante(numero, valor, tipo(tipoPadrao, id)))"
  
  //Montando lista para percorrer os comprovantes
  listaPercorrer = []
  listaPercorrer = ((params.tipo == "FILTRO") ? [1] : params.listaLiquidacao);
  
  //Percorrendo a lista de 600 em 600 registros
  for(itemPercorrer in listaPercorrer.collate(600)){
  	
    idPercorrer			 = itemPercorrer.join(",");
    criterioComprovantes = ((params.tipo == "FILTRO") ? params.criterio : params.criterio + " ($idPercorrer)")
  
    dadosComprovantes = fonteComprovantesLiquidacoes.busca(campos: camposComprovantes, criterio: criterioComprovantes)    
    
    for(itemComprovantes in dadosComprovantes){
      
      listaIdLiquidacoesComp << itemComprovantes.liquidacao.id
      
      listaComprovantes << [
        idLiquidacao			 : itemComprovantes.liquidacao.id,
        numeroComprovante		 : itemComprovantes.comprovanteVinculo.comprovante.numero,
        valorComprovante		 : itemComprovantes.comprovanteVinculo.comprovante.valor,
        tipoDoct				 : itemComprovantes.comprovanteVinculo.comprovante.tipo.tipoPadrao        	
      ]      
    }
  }
  
  //Montando retorno das informações
  dados = [listaIdLiquidacoesComp: listaIdLiquidacoesComp, listaComprovantes: listaComprovantes]
  
  return dados
}

//Criando lista das liquidações vinculadas com determinado número ou tipo de documento fiscal
if(p_numeroDctoFiscal != nulo || p_tipoDcto != nulo){
    	 
  criterioComprovantes = ""
  if(p_numeroDctoFiscal){
    criterioComprovantes = " comprovanteVinculo.comprovante.numero = '$p_numeroDctoFiscal'"
  }
  
  if(p_tipoDcto){
    criterioComprovantes = (criterioComprovantes == "" ? "" : criterioComprovantes+" and ")
    criterioComprovantes += " comprovanteVinculo.comprovante.tipo.id = $p_tipoDcto" 
  }
    
  params = [
    tipo 			: "FILTRO",
    criterio		: criterioComprovantes,
    listaLiquidacao	: []
  ]
  
  retornoComprovantes = buscaComprovantes(params); 
}

//-----------------FILTROS LIQUIDAÇÕES EMPENHOS-----------------
filtroLiquidacaoEmpenhos = ""

if(p_entidade){
  if(filtroLiquidacaoEmpenhos != ""){filtroLiquidacaoEmpenhos += " and "}  
  filtroLiquidacaoEmpenhos  += "entidade.id = $p_entidade"
}

if(p_cnpj){
  if(filtroLiquidacaoEmpenhos != ""){filtroLiquidacaoEmpenhos += " and "}  
  filtroLiquidacaoEmpenhos  += "empenho.credor.id = $p_cnpj"
}

if(p_dataInicial != nulo && p_dataFinal != nulo){
  p_dataInicial	= p_dataInicial.formatar('yyyy-MM-dd')
  p_dataFinal	= p_dataFinal.formatar('yyyy-MM-dd')
  if(filtroLiquidacaoEmpenhos != ""){filtroLiquidacaoEmpenhos += " and "}  
  filtroLiquidacaoEmpenhos += "data >= $p_dataInicial and data <= $p_dataFinal"
}

if(p_numeroLiquidacao){
  if(filtroLiquidacaoEmpenhos != ""){filtroLiquidacaoEmpenhos += " and "}
  filtroLiquidacaoEmpenhos +=" numeroCadastro.numero = $p_numeroLiquidacao"
}

if(p_numeroEmpenho){
 if(filtroLiquidacaoEmpenhos != ""){filtroLiquidacaoEmpenhos += " and "}
  filtroLiquidacaoEmpenhos += "empenho.numero = $p_numeroEmpenho"
}

if(retornoComprovantes.listaIdLiquidacoesComp.size() > 0 ){
  listaIdLiquidacoes = ("" + retornoComprovantes.listaIdLiquidacoesComp).substituir("[","").substituir("]","");
  
  if(filtroLiquidacaoEmpenhos != ""){filtroLiquidacaoEmpenhos += " and "}
  filtroLiquidacaoEmpenhos += " id in ($listaIdLiquidacoes)"
}

imprimir "FILTRO -->" + filtroLiquidacaoEmpenhos


//Variaveis
listaId 				= [];
listaitemComprovantes 	= [];
listaComprovantes		= [];

dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(criterio: filtroLiquidacaoEmpenhos, campos: "empenho.credor.nome,id, valor, entidade(id),data, empenho(numero), numeroCadastro(numero),camposAdicionais.padrao.processo_desp", ordenacao: "exercicio.ano asc, numeroCadastro.numero asc, empenho.numero desc")
imprimir "DADOS -- > " + dadosLiquidacoesEmpenhos.size()



for(itemLiq in dadosLiquidacoesEmpenhos){
   listaId << itemLiq.id
}

//Retornando informações dos comprovantes quando
if(p_numeroDctoFiscal == nulo && p_tipoDcto == nulo){
  
  params = [
    tipo 			: "LIQUIDACAO",
    criterio		: "liquidacao.id in ",
    listaLiquidacao	: listaId
  ]
  
  retornoComprovantes = buscaComprovantes(params);   
}

//Pegando lista dos comprovantes (Parte 1 ou Parte 2)
listaComprovantes = retornoComprovantes?.listaComprovantes?:[];  

  
//INICIO - BUSCA DAS INFORMAÇÕES DO PAGAMENTO

mapaPagamentos = [:]
for(itemId in listaId.collate(600)){
  
  idPercorrer			 			 = itemId.join(",");
  dadosPagamentosVinculosLiquidacoes = fontePagamentosVinculosLiquidacoes.busca(campos:"liquidacao(id), entidade(id),pagamento(id, data)", criterio:" liquidacao.id in ($idPercorrer)")
  
  for(itemPagamento in dadosPagamentosVinculosLiquidacoes){
    
    chave = [id: ""+itemPagamento.liquidacao.id]
    
    if(!mapaPagamentos[chave]){
      mapaPagamentos[chave] = [ 
        	dataPagamento : itemPagamento.pagamento.data
        ]
    }
  }
}
//FIM - BUSCA DAS INFORMAÇÕES DO PAGAMENTO 

//INICIO - BUSCA DAS INFORMAÇÕES DAS ANULAÇÕES
mapaAnulacoes = [:]
for(itemId in listaId.collate(600)){
  
  idPercorrer	 = itemId.join(",");
  dadosAnulacoes = fonteAnulacoesLiquidacoes.busca(campos:"anulacao.valor,liquidacao(id,entidade(id))", criterio:" liquidacao.id in ($idPercorrer)")
  
  for(itemAnulacao in dadosAnulacoes){
    
    chave = [id: ""+itemAnulacao.liquidacao.id]
    
    if(mapaAnulacoes[chave]){
      mapaAnulacoes[chave] << [ 
        	valorAnulacao : mapaAnulacoes[chave].valorAnulacao + Numeros.arredonda(itemAnulacao.anulacao.valor,2)
        ]
    }else{
      mapaAnulacoes[chave] = [ 
        	valorAnulacao : Numeros.arredonda(itemAnulacao.anulacao.valor,2)
        ]      
    }
  }
}

//FIM - BUSCA DAS INFORMAÇÕES DO ANULAÇÕES 

// for para liquidações e empenhos
for (itemLiquidacoesEmpenhos in dadosLiquidacoesEmpenhos) {
  
  //Consultando mapa dos pagamentos
  chave			 	= [id: ""+itemLiquidacoesEmpenhos.id]
  dataPagamento 	= mapaPagamentos[chave]?.dataPagamento?:nulo
  valorAnulacao 	= mapaAnulacoes[chave]?.valorAnulacao?:0.0  

  listaFiltrada = listaComprovantes.findAll{it-> it.idLiquidacao == itemLiquidacoesEmpenhos.id}
  for(itemComp in listaFiltrada){
    
    //De-Para dos tipos de comprovantes
        switch(itemComp.tipoDoct) {
          case "NOTA_FISCAL": 		 tipoDoct = "Nota Fiscal" 
         break;
           case "SENTENCA_JUDICIAL": tipoDoct = "Sentença Judicial"           
         break
           case "GUIA_RECOLHIMENTO": tipoDoct = "Guia de Recolhimento"           
         break
           case "OUTROS": 			 tipoDoct = "Outros"           
         break
           case "RECIBO":			 tipoDoct = "Recibo"           
         break
           case "FATURA": 			 tipoDoct = "Fatura"           
         break
           case "BILHETE_PASSAGEM":  tipoDoct = "Bilhete de Passagem"           
         break
           case "CUPOM_FISCAL": 	 tipoDoct = "Cupom Fiscal"           
         break
           case "CONHECIMENTO": 	 tipoDoct = "Conhecimento"           
         break      
        }    
    
     

    
    //Povoando lista dos comprovantes
    listaitemComprovantes <<[
            valorLiquidacao		 	 : itemLiquidacoesEmpenhos.valor,
            dataLiquidacao 		 	 : itemLiquidacoesEmpenhos.data,
            Pagamentodata			 : dataPagamento,
            numeroEmpenho		 	 : itemLiquidacoesEmpenhos.empenho.numero,
            Id				 	 	 : itemLiquidacoesEmpenhos.numeroCadastro.numero,
            numeroComprovante		 : itemComp.numeroComprovante,
            valorComprovante		 : itemComp.valorComprovante,
            tipoDoct				 : tipoDoct,
      		valorAnulacao			 : valorAnulacao,
      		fornecedor			     : itemLiquidacoesEmpenhos.empenho.credor.nome,
      		numeroProcesso			 : String.valueOf(itemLiquidacoesEmpenhos.camposAdicionais?.padrao?.processo_desp?:"")
 
            ]    
  }    
  
  // adicionando todos os campos de liquidaçãoEmpenho, mesmo sem os comprovantes
  if(listaFiltrada.size() == 0 && p_numeroDctoFiscal == nulo && p_tipoDcto == nulo ){
    
    listaitemComprovantes <<[
            valorLiquidacao		 : itemLiquidacoesEmpenhos.valor,
            dataLiquidacao 		 : itemLiquidacoesEmpenhos.data,
      		Pagamentodata		 : dataPagamento,
            numeroEmpenho		 : itemLiquidacoesEmpenhos.empenho.numero,
            Id				 	 : itemLiquidacoesEmpenhos.numeroCadastro.numero,
            numeroComprovante	 : "",
            valorComprovante	 : nulo,
            tipoDoct			 : "",
      		valorAnulacao		 : valorAnulacao,
      	    fornecedor			 : itemLiquidacoesEmpenhos.empenho.credor.nome,
           numeroProcesso		 : String.valueOf(itemLiquidacoesEmpenhos.camposAdicionais?.padrao?.processo_desp?:"")
      ]
  }

}

//imprimindo para o relatório todos os itens necessarios.
for (itemLista in listaitemComprovantes){
  fonte.inserirLinha(
      valorLiquidacao		 : itemLista.valorLiquidacao,
      dataLiquidacao 		 : itemLista.dataLiquidacao,
      Pagamentodata		 	 : itemLista.Pagamentodata?:nulo,
      numeroEmpenho		 	 : itemLista.numeroEmpenho,
      Id				 	 : itemLista.Id,
      numeroComprovante		 : itemLista.numeroComprovante?:nulo,
      valorComprovante		 : itemLista.valorComprovante?:nulo,
      tipoDoct				 : itemLista.tipoDoct,
      valorAnulacao		 	 : itemLista.valorAnulacao,
      fornecedor			 : itemLista.fornecedor,
      numeroProcesso		 : itemLista.numeroProcesso
  )

}

retornar fonte;