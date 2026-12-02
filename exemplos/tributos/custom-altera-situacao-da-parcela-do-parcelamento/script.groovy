fonteParcelas = Dados.tributos.v2.parcelamentos.parcelas;
filtroParcelas = "parcelamento.nroParcelamento = ${parametros.Numero_Parcelamento.valor} and situacao = '${parametros.Situacao_Atual.selecionado}' and nroParcela >= ${parametros.Numero_Parcela_Inicial.valor} and nroParcela <= ${parametros.Numero_Parcela_Final.valor} "
dadosParcelas = fonteParcelas.busca(criterio: filtroParcelas,campos: "id, parcelamento(id), vlParcela")

Parcelas = [];
vlrminimo = parametros.valor_minimo.valor;
vlrmaximo = parametros.valor_maximo.valor;

percorrer (dadosParcelas) { dadosParcelas ->

  se ( vlrminimo != 0 || vlrminimo != ' '){
   
    se( dadosParcelas.vlParcela >= vlrminimo & dadosParcelas.vlParcela <= vlrmaximo){

     Parcelas << [
    
    	idIntegracao: 'PATCH ' + dadosParcelas.id,
    	parcelamentosParcelas: [
        	idGerado: [
            id:  dadosParcelas.id
       		],
        	idParcelamentos: dadosParcelas.parcelamento.id,
        	situacao: parametros.Situacao_Alterada.selecionado.toString()
        	] 
    	] 	 
	}
  }
}
   se(Parcelas.size() > 0){
       json = Http.servico("https://tributos.betha.cloud/service-layer-tributos/api/parcelamentosParcelas")
              .cabecalho('Authorization','Bearer ' + parametros.token?.valor)
              .cabecalho('Content-Type','application/json')
              .PATCH(Parcelas,Http.JSON);
      
      imprimir json.codigo() + ' - ' + json.conteudo()
  	  imprimir Parcelas
      
   		se(json.codigo() == 200){
    	Notificacao.nova('Altera a situação da parcela enviado para Processamento !').para(usuario.id).enviar()
  		}senao{
   		 Notificacao.nova('Erro ao enviar a alteração da parcela para Processamento !').para(usuario.id).enviar()
        }
    }senao{
  Notificacao.nova('Não foram enviados dados processamento. Verifique os parametros informados !').para(usuario.id).enviar()
  imprimir 'Não foram enviados dados processamento. Verifique os parametros informados !'
}
  

