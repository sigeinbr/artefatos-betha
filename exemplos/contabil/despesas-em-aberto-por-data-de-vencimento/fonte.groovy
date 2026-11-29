p_entidade=parametros.Entidade.selecionado.valor
p_dataInicial=parametros.dataInicial?.valor?:nulo
p_dataFinal=parametros.dataFinal?.valor?:nulo
p_credor=parametros.credor.selecionados.valor?:nulo
p_recurso=parametros.recurso.selecionados.valor?:nulo
listaCredores=nulo
listaRecurso=nulo
controle=0

//Prepara Parametros do credor
if(p_credor!=nulo){ 
  percorrer(p_credor){
    if(controle==0){
    	listaCredores=item
        controle=1
    }else{
    	listaCredores=listaCredores+","+item
    }  
  }
}

//Prepara Parametros do recurso
controle=0
if(p_recurso!=nulo){ 
  percorrer(p_recurso){
    if(controle==0){
    	listaRecurso=","+item+","
        controle=1
    }else{
    	listaRecurso=listaRecurso+item+","
    }  
  }
}

//Trata data inicial e final nula, ou formata a data informada para comparação no filtro da fonte
if(p_dataInicial==nulo){p_dataInicial='1908-01-01'}else{p_dataInicial=p_dataInicial.formatar('yyyy-MM-dd')}
if(p_dataFinal==nulo){p_dataFinal='2099-01-01'}else{p_dataFinal=p_dataFinal.formatar('yyyy-MM-dd')}

//Esquema de impressão do relatório
esquema=[
  nro:Esquema.numero,                                                                         
  valor:Esquema.numero,
  especificacao:Esquema.caracter,                                                                  
  data:Esquema.caracter,                                                                      
  processoLicitatorio:Esquema.caracter,
  contratacao:Esquema.caracter,
  solicitacaoFornecimento:Esquema.caracter,                                      
  nroRecurso:Esquema.caracter ,
  idRecurso:Esquema.numero,
  descRecurso:Esquema.caracter,
  dataVencimento:Esquema.caracter,
  dataVencimentoOrdenacao:Esquema.data,
  retencao:Esquema.numero,
  anulacao:Esquema.numero,
  credor:Esquema.caracter,
  tipo:Esquema.caracter,
  recursoFiltro:Esquema.caracter,
  nroEmpenho:Esquema.caracter
]

//Declara saída do relatório no esquema definido anteriormente
fonte = Dados.dinamico.v2.novo(esquema);

//mapasDespesasExtras=[:]
//listaLiquidacoesVencimentos=[]
//mapaEmpenhoDespesaExtra=[:]
//mapaEmpenhosLiquidacoes=[:]

//Declara mapas para Emepnhos/liquidações
mapaProcessoContratacao=[:]
mapaVencimentos=[:]
mapaAnulacoesLiquidacoesEmpenhos=[:]
mapaRetencaoEmpenhosLiquidacoes=[:]
mapaLiquidacoes=[:]
mapaAnulacaoRetencaoLiquidacao=[:]
mapaPagamentoLiquidacao=[:]

//Declara mapas para despesas extras
mapaDespesasExtras=[:]
mapaAnulacoesDespesasExtras=[:]
mapaRetencoesDespesasExtras=[:]
mapaRecursosDespesasExtras=[:]



//--------------------------------------------------------Despesas Extras

fonteDespesasExtras = Dados.contabilidade.v1.despesasExtras;
filtroDespesasExtras = "entidade.id = $p_entidade and dataVencimento >= $p_dataInicial and  dataVencimento <= $p_dataFinal and paga=false"
dadosDespesasExtras = fonteDespesasExtras.busca(criterio:filtroDespesasExtras, campos: "credor(nome), exercicio(ano), data, dataVencimento, situacao, proprietario, paga, entidade(id), valor,  numeroCadastro(numero)")

percorrer (dadosDespesasExtras) { itemDespesasExtras ->

  chaveNumeroDespesa=itemDespesasExtras.numeroCadastro.numero.toString()
  chaveAnoDespesa=itemDespesasExtras.exercicio.ano.toString()
  
  if(itemDespesasExtras.situacao=='FECHADA'){   
    if(!mapaDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){ 
      mapaDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]=[nroDespesa:itemDespesasExtras.numeroCadastro.numero,
                                                              vlrDespesa:itemDespesasExtras.valor,
                                                              nomeCredor:itemDespesasExtras.credor.nome,
                                                              dataVencimento:itemDespesasExtras.dataVencimento]
      
    }	
  }
}

//imprimir mapaDespesasExtras


fonteDespesasExtras = Dados.contabilidade.v1.recursos.classificacoesDespesasExtras;
filtroDespesasExtras = "classificacaoDespesaExtra.despesaExtra.entidade.id =  $p_entidade and classificacaoDespesaExtra.despesaExtra.dataVencimento >= $p_dataInicial and  classificacaoDespesaExtra.despesaExtra.dataVencimento <= $p_dataFinal"
dadosDespesasExtras = fonteDespesasExtras.busca(criterio: filtroDespesasExtras,campos: "classificacaoDespesaExtra(despesaExtra(dataVencimento, situacao, numeroCadastro(numero), exercicio(ano))), recursoVinculo(recurso(descricao,numero,id))")

percorrer (dadosDespesasExtras) { itemDespesasExtras ->
  chaveNumeroDespesa=itemDespesasExtras.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero.toString()
  chaveAnoDespesa=itemDespesasExtras.classificacaoDespesaExtra.despesaExtra.exercicio.ano.toString()
  
  if(itemDespesasExtras.classificacaoDespesaExtra.despesaExtra.situacao=='FECHADA'){
    if(mapaDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){
      mapaRecursosDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]=[nomeRecurso: itemDespesasExtras.recursoVinculo.recurso.descricao,
                                                                      nroRecurso: itemDespesasExtras.recursoVinculo.recurso.numero,
                                                                      idRecurso:itemDespesasExtras.recursoVinculo.recurso.id]         
    }  
    
  }
  
}

//imprimir  mapaRecursosDespesasExtras

fonteDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras;
filtroDespesasExtras = "anulacao.entidade.id = $p_entidade and despesaExtra.dataVencimento >= $p_dataInicial and  despesaExtra.dataVencimento <= $p_dataFinal"
dadosDespesasExtras = fonteDespesasExtras.busca(criterio: filtroDespesasExtras,campos: "despesaExtra(numeroCadastro(numero),situacao, exercicio(ano)), anulacao(valor)")

percorrer (dadosDespesasExtras) { itemDespesasExtras ->
  
  chaveNumeroDespesa=itemDespesasExtras.despesaExtra.numeroCadastro.numero.toString()
  chaveAnoDespesa=itemDespesasExtras.despesaExtra.exercicio.ano.toString()  
  if(itemDespesasExtras.despesaExtra.situacao=='FECHADA'){
    
    if(mapaDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){
      
      if(!mapaAnulacoesDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){
        mapaAnulacoesDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]=[[vlrAnulacao: itemDespesasExtras.anulacao.valor]]
        
      }else{
        mapaAnulacoesDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]<<[vlrAnulacao: itemDespesasExtras.anulacao.valor]
      } 
    }
  }
  
}

//imprimir mapaAnulacoesDespesasExtras

fonteDespesasExtras = Dados.contabilidade.v1.retencoes.despesasExtras;
filtroDespesasExtras = "despesaExtra.entidade.id = $p_entidade and despesaExtra.dataVencimento >= $p_dataInicial and  despesaExtra.dataVencimento <= $p_dataFinal"
dadosDespesasExtras = fonteDespesasExtras.busca(criterio: filtroDespesasExtras,campos: "despesaExtra(numeroCadastro(numero), exercicio(ano), valor)")

percorrer (dadosDespesasExtras) { itemDespesasExtras ->
  chaveNumeroDespesa=itemDespesasExtras.despesaExtra.numeroCadastro.numero.toString()
  chaveAnoDespesa=itemDespesasExtras.despesaExtra.exercicio.ano.toString()
  
  if(itemDespesasExtras.situacao=='FECHADA'){
    if(!mapaDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){	
      mapaRetencoesDespesasExtras=[[vlrRetencao:itemDespesasExtras.despesaExtra.valor]]   
    }else{  
      mapaRetencoesDespesasExtras<<[vlrRetencao:itemDespesasExtras.despesaExtra.valor]
    }
  }		
}

//imprimir mapaRetencoesDespesasExtras

//------------------------------------------------------LIQUIDACOES DOS EMPENHOS

//filtroVencimentos="entidade.id = $p_entidade"
//filtroVencimentos="entidade.id = $p_entidade and vinculoOrigem.vencimento.data <= $p_dataFinal and vinculoOrigem.vencimento.data >= $p_dataInicial  "

fonteVencimentos = Dados.contabilidade.v1.vencimentos;
filtroVencimentos="entidade.id = $p_entidade and vencimento.data <= $p_dataFinal and vencimento.data >= $p_dataInicial  "
dadosVencimentos = fonteVencimentos.busca(criterio:filtroVencimentos, campos: "valor, vencimento(data), empenho(id, numero, anoFinal, valor, exercicio(ano)), liquidacao(data,id,restoPagar, numeroCadastro(numero)), vinculoOrigem(empenho(numero))")

percorrer (dadosVencimentos) { itemVencimentos ->
  
  chaveLiquidacao=item.liquidacao.id.toString()
  
  if(!mapaLiquidacoes[chaveLiquidacao]){
		 mapaLiquidacoes[chaveLiquidacao]=[[dataVencimento:itemVencimentos.vencimento.data,
                                           vlr:itemVencimentos.valor]]	
  }else{
  		 mapaLiquidacoes[chaveLiquidacao]<<[dataVencimento:itemVencimentos.vencimento.data,
                                            vlr:itemVencimentos.valor]
  }			 
}


fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;
criterioLiquidacoesEmpenhos="entidade.id = $p_entidade"
dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(criterio: criterioLiquidacoesEmpenhos, campos: "id, empenho(numero, exercicio(ano), numeroCadastro(numero)), numeroCadastro(numero)")

percorrer (dadosLiquidacoesEmpenhos) { itemLiquidacoesEmpenhos ->
	chaveLiquidacao=itemLiquidacoesEmpenhos.id.toString()

  if(mapaLiquidacoes[chaveLiquidacao]){
//	imprimir " ID liqui -" + chaveLiquidacao + " - Nro liqui " + itemLiquidacoesEmpenhos.numeroCadastro.numero 
    percorrer(mapaLiquidacoes[chaveLiquidacao]){liquida ->
    
    if(!mapaVencimentos[chaveLiquidacao]){	      
      mapaVencimentos[chaveLiquidacao]=[[dataVencimento:liquida.dataVencimento,                                                    
                                         nroLiquidacao:itemLiquidacoesEmpenhos.numeroCadastro.numero,
                                         vlr:liquida.vlr]]
      
    }else {mapaVencimentos[chaveLiquidacao]<<[dataVencimento:liquida.dataVencimento,                                                    
                                              nroLiquidacao:itemLiquidacoesEmpenhos.numeroCadastro.numero,
                                              vlr:liquida.vlr]}
        
  }  
}
}


fonteEmpenhos = Dados.contabilidade.v1.retencoes.liquidacoes;
filtroRetencoesLiquidacoes="liquidacao.entidade.id=$p_entidade  "
dadosEmpenhos = fonteEmpenhos.busca(criterio:filtroRetencoesLiquidacoes, campos: "liquidacao(empenho(exercicio(ano),numero,id),id,data), retencaoVinculo(valor)")

percorrer (dadosEmpenhos) { itemEmpenhos ->
  chaveNumeroEmpenho=	itemEmpenhos.liquidacao.empenho.numero.toString()
  chaveAnoEmpenho=itemEmpenhos.liquidacao.empenho.exercicio.ano.toString()
  chaveLiquidacao=itemEmpenhos.liquidacao.id.toString()
  
  if(mapaLiquidacoes[chaveLiquidacao]){
    if(!mapaRetencaoEmpenhosLiquidacoes[chaveLiquidacao]){
      mapaRetencaoEmpenhosLiquidacoes[chaveLiquidacao]=[[dataLiquidacao:itemEmpenhos.liquidacao.data,
                                                                            vlrRetencao:itemEmpenhos.retencaoVinculo.valor]]    
    }else{
      mapaRetencaoEmpenhosLiquidacoes[chaveLiquidacao]<<[dataLiquidacao:itemEmpenhos.liquidacao.data,
                                                                            vlrRetencao:itemEmpenhos.retencaoVinculo.valor]      
    } 
  }
}

imprimir '--Retenções'
imprimir mapaRetencaoEmpenhosLiquidacoes
imprimir '-----------'

fonteLiquidacoes = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes;
filtroLiquidacoes = "anulacao.entidade.id = $p_entidade"
dadosLiquidacoes = fonteLiquidacoes.busca(criterio: filtroLiquidacoes, campos: "anulacao(liquidacao(id)), retencaoVinculo(valor)")

percorrer (dadosLiquidacoes) { itemLiquidacoes ->
	chaveIdLiquidacoes= itemLiquidacoes.anulacao.liquidacao.id.toString()
  	
  if(!mapaAnulacaoRetencaoLiquidacao[chaveIdLiquidacoes]){
  	mapaAnulacaoRetencaoLiquidacao[chaveIdLiquidacoes]=[[ vlrAnulacaoRetencao:itemLiquidacoes.retencaoVinculo.valor]]
  
  }else{
  	mapaAnulacaoRetencaoLiquidacao[chaveIdLiquidacoes]<<[vlrAnulacaoRetencao:itemLiquidacoes.retencaoVinculo.valor]
  }	  
}


imprimir "Anulações de retenções"
imprimir mapaAnulacaoRetencaoLiquidacao
imprimir "-----------------------"


fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
filtroLiquidacoesEmpenhos = "anulacao.entidade.id = $p_entidade"
dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(criterio: filtroLiquidacoesEmpenhos,campos: "anulacao(valor), liquidacao(data,id, empenho(numero, exercicio(ano)))")

percorrer (dadosLiquidacoesEmpenhos) { itemLiquidacoesEmpenhos ->
  chaveNumeroEmpenho=itemLiquidacoesEmpenhos.liquidacao.empenho.numero.toString()
  chaveAnoEmpenho=itemLiquidacoesEmpenhos.liquidacao.empenho.exercicio.ano.toString()
  chaveLiquidacao=itemLiquidacoesEmpenhos.liquidacao.id.toString()
  
  if(mapaLiquidacoes[chaveLiquidacao]){
    if(!mapaAnulacoesLiquidacoesEmpenhos[chaveLiquidacao]){
      mapaAnulacoesLiquidacoesEmpenhos[chaveLiquidacao]=[[vlrAnulacao: itemLiquidacoesEmpenhos.anulacao.valor,
                                                                             dataAnulacao: itemLiquidacoesEmpenhos.liquidacao.data]]
      
      
    }else{
      mapaAnulacoesLiquidacoesEmpenhos[chaveLiquidacao]<<[vlrAnulacao: itemLiquidacoesEmpenhos.anulacao.valor,
                                                                             dataAnulacao: itemLiquidacoesEmpenhos.liquidacao.data]
    }
  }
}

//imprimir mapaAnulacoesLiquidacoesEmpenhos

fonteEmpenhos = Dados.contabilidade.v1.empenhos;
//criterioEmpenhos="entidade.id=27 and numero=277"
criterioEmpenhos="entidade.id=$p_entidade"
dadosEmpenhos= fonteEmpenhos.busca(criterio:criterioEmpenhos,campos: " processoAdministrativo(numeroProcesso, anoProcesso,contrato(numeroContratacao, anoContratacao, id, numeroSolicitacaoFornecimento, anoSolicitacaoFornecimento)), contrato(id, numeroContratacao, anoContratacao), numero, anoFinal, recursoVinculo(recurso(numero,descricao,id)), exercicio(ano)")

percorrer (dadosEmpenhos) { itemEmpenhos ->
  chaveNumeroEmpenho=itemEmpenhos.numero.toString()
  chaveAnoEmpenho=itemEmpenhos.exercicio.ano.toString()
  //imprimir item
//  if(itemEmpenhos.processoAdministrativo.numeroProcesso !=0 && itemEmpenhos.processoAdministrativo.anoProcesso !=0){
    mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho]=[nroProcesso:itemEmpenhos.processoAdministrativo.numeroProcesso,
                                                                 anoProcesso:itemEmpenhos.processoAdministrativo.anoProcesso,
                                                                 nroContratacao:itemEmpenhos.processoAdministrativo.contrato.numeroContratacao,
                                                                 anoContratacao:itemEmpenhos.processoAdministrativo.contrato.anoContratacao,
                                                                 idContratacao:itemEmpenhos.processoAdministrativo.contrato.id,
                                                                 nroRecurso:itemEmpenhos.recursoVinculo.recurso.numero,
                                                                 descRecurso:itemEmpenhos.recursoVinculo.recurso.descricao,
                                                                 nroSolicitacao:itemEmpenhos.processoAdministrativo.contrato.numeroSolicitacaoFornecimento,
                                                                 anoSolicitacao:itemEmpenhos.processoAdministrativo.contrato.anoSolicitacaoFornecimento,
                                                                 idRecurso:itemEmpenhos.recursoVinculo.recurso.id]   
//  }
}

//imprimir mapaProcessoContratacao


//PagamentosLiquidações
/*
fonteEmpenhos = Dados.contabilidade.v1.documentosPagamentos.empenhos;

filtroEmpenhos = "documentoPagamento.entidade.id = $p_entidade"
//criterio: filtroEmpenhos, 

dadosEmpenhos = fonteEmpenhos.busca(campos: "documentoPagamento(valorBaixa, valor, documento(id))")
percorrer (dadosEmpenhos) { itemEmpenhos ->
	chaveIdDocumento=itemEmpenhos.documentoPagamento.documento.id.toString()
  	
  if(!mapaPagamentoLiquidacao[chaveIdDocumento]){
  		mapaPagamentoLiquidacao[chaveIdDocumento]=[['vlrBaixa':itemEmpenhos.documentoPagamento.valor]]
  }else{
  		mapaPagamentoLiquidacao[chaveIdDocumento]<<['vlrBaixa':itemEmpenhos.documentoPagamento.valor]
  }
  
  
}
*/


fontePagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;

dadosPagamentosVinculosLiquidacoes = fontePagamentosVinculosLiquidacoes.busca(campos: "pagamento(valorTotalPagamento), valor, liquidacao(valor, id)")
/*
percorrer (dadosPagamentosVinculosLiquidacoes) { itemPagamentosVinculosLiquidacoes ->
  chaveIdLiquidacao=itemPagamentosVinculosLiquidacoes.liquidacao.id.toString()
  if(!mapaPagamentoLiquidacao[chaveIdLiquidacao]){
    mapaPagamentoLiquidacao[chaveIdLiquidacao]=[['vlrPago':itemPagamentosVinculosLiquidacoes.pagamento.valorTotalPagamento]]
  }else{
    mapaPagamentoLiquidacao[chaveIdLiquidacao]<<['vlrPago':itemPagamentosVinculosLiquidacoes.pagamento.valorTotalPagamento]
  }	
}
*/
percorrer (dadosPagamentosVinculosLiquidacoes) { itemPagamentosVinculosLiquidacoes ->
  chaveIdLiquidacao=itemPagamentosVinculosLiquidacoes.liquidacao.id.toString()
  if(!mapaPagamentoLiquidacao[chaveIdLiquidacao]){
    mapaPagamentoLiquidacao[chaveIdLiquidacao]=[['vlrPago':itemPagamentosVinculosLiquidacoes.valor]]
  }else{
    mapaPagamentoLiquidacao[chaveIdLiquidacao]<<['vlrPago':itemPagamentosVinculosLiquidacoes.valor]
  }	
}

imprimir '################################# valores de baixa'
imprimir mapaPagamentoLiquidacao
imprimir '################################# '

fonteVencimentosDetalhamentosDocumentosPagaveis = Dados.contabilidade.v1.vencimentosDetalhamentosDocumentosPagaveis;
filtroVencimentosDetalhamentosDocumentosPagaveis = "entidade.id = $p_entidade"
if(p_credor!=nulo){filtroVencimentosDetalhamentosDocumentosPagaveis=filtroVencimentosDetalhamentosDocumentosPagaveis+" and detalhamento.documento.credor.id in ($listaCredores)" }
dadosVencimentosDetalhamentosDocumentosPagaveis = fonteVencimentosDetalhamentosDocumentosPagaveis.busca(criterio: filtroVencimentosDetalhamentosDocumentosPagaveis, campos: "detalhamento(documento(tipoDocumento, numero, id, idOrigem, numeroSubdocumento,especificacao,data, exercicio(ano), credor(nome)), valor, tipoDespesaExtra, data, idOrigemDetalhamento), data, entidade(id)")
imprimir filtroVencimentosDetalhamentosDocumentosPagaveis
percorrer (dadosVencimentosDetalhamentosDocumentosPagaveis) { itemVencimentosDetalhamentosDocumentosPagaveis ->	
  processo=nulo
  contrato=nulo
  solicitacao=nulo
  totalRetencao=0
  totalAnulacao=0
  totalPagoLiquidacao=0
  totalAnulacaoRetencao=0 
  tipo=itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.tipoDocumento.toString()
  
  chaveNumeroEmpenho=itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.numero.toString()
  chaveAnoEmpenho=itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.exercicio.ano.toString()
  chaveIdLiquidacao=itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.idOrigemDetalhamento.toString()
  imprimir chaveIdLiquidacao +" / "+chaveNumeroEmpenho+" / "+ chaveAnoEmpenho
    
  if(tipo=="EMPENHO"){
  
    se(mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho]){
      se(mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].nroProcesso!=nulo){
        processo=mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].nroProcesso +"/" + mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].anoProcesso 
      }
      se(mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].nroContratacao!=nulo){
        contrato=mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].nroContratacao +"/" + mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].anoContratacao
      }
      se(mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].nroSolicitacao!=nulo){
        solicitacao=mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].nroSolicitacao +"/"+ mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].anoSolicitacao 
      }
    }
    if(mapaRetencaoEmpenhosLiquidacoes[chaveIdLiquidacao]){
      percorrer(mapaRetencaoEmpenhosLiquidacoes[chaveIdLiquidacao]){ itemRetencoes->
        totalRetencao= totalRetencao+itemRetencoes.vlrRetencao              
      }
    }

    if(mapaAnulacaoRetencaoLiquidacao[chaveIdLiquidacao]){
      percorrer(mapaAnulacaoRetencaoLiquidacao[chaveIdLiquidacao]){ itemAnulacoesRetencoes->
        totalAnulacaoRetencao= totalAnulacaoRetencao+itemAnulacoesRetencoes.vlrAnulacaoRetencao            
      }
    }
    
    if(mapaAnulacoesLiquidacoesEmpenhos[chaveIdLiquidacao]){
      percorrer(mapaAnulacoesLiquidacoesEmpenhos[chaveIdLiquidacao]){ itemAnulacoes->
        totalAnulacao= totalAnulacao+itemAnulacoes.vlrAnulacao              
      }
    } 
    
    if(mapaPagamentoLiquidacao[chaveIdLiquidacao]){
      percorrer( mapaPagamentoLiquidacao[chaveIdLiquidacao]){ itemLiquidacoes->
        totalPagoLiquidacao= totalPagoLiquidacao+itemLiquidacoes.vlrPago            
      }
    } 
    
	totalRetencao=totalRetencao-totalAnulacaoRetencao
    
    if(mapaVencimentos[chaveIdLiquidacao]){
      imprimir mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho]?.descRecurso?:nulo
      percorrer(mapaVencimentos[chaveIdLiquidacao]){ vencimentos->
        fonte.inserirLinha(nro:vencimentos.nroLiquidacao,
          				   nroEmpenho:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.numero,                                                                         
                           valor:vencimentos.vlr-totalPagoLiquidacao,
                           especificacao:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.especificacao,
                           data:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.data.formatar('dd/MM/yyyy'),
                           processoLicitatorio:processo,
                           contratacao:contrato,
                           solicitacaoFornecimento:solicitacao,                                      
                           nroRecurso:mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho]?.nroRecurso?:nulo,
                           descRecurso:mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho]?.descRecurso?:nulo,
                           idRecurso:mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho]?.idRecurso?:nulo,
                           dataVencimento:vencimentos.dataVencimento.formatar("dd/MM/yyy"),
                           dataVencimentoOrdenacao:vencimentos.dataVencimento,
                           retencao:totalRetencao,
                           anulacao:totalAnulacao,
                           credor:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.credor.nome,
                           tipo:'Empenho',
                           recursoFiltro:listaRecurso
                          )
      }  
    }
  }else{
    
    if(tipo=="DESPESA_EXTRA"){
      if(mapaDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho]){
        
        if(mapaAnulacoesDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho]){
          percorrer(mapaAnulacoesDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho]){ itemAnulacoes->
            totalAnulacao= totalAnulacao+itemAnulacoes.vlrAnulacao              
          }
        }
    
        fonte.inserirLinha(nro:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.numero,   
                           nroEmpenho:nulo,
                           valor:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.valor,
                           especificacao:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.especificacao,
                           data:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.data.formatar('dd/MM/yyyy'),
                           processoLicitatorio:nulo,
                           contratacao:nulo,
                           solicitacaoFornecimento:nulo,                                      
                           nroRecurso: mapaRecursosDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho]?.nroRecurso?:nulo,
                           descRecurso:mapaRecursosDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho]?.nomeRecurso?:nulo,
                           idRecurso:mapaRecursosDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho]?.idRecurso?:nulo,
                           dataVencimento: mapaDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho].dataVencimento.formatar('dd/MM/yyyy'),
                           dataVencimentoOrdenacao:mapaDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho].dataVencimento,
                           retencao:totalRetencao,
                           anulacao:totalAnulacao,
                           credor:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.credor.nome,
                           tipo:'Despesa extra',
                           recursoFiltro:listaRecurso
                          )
        
        
      }
    }
  }
}

retornar fonte




