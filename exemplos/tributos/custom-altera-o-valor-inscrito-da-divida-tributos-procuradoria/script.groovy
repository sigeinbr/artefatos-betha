fonteDividasTrib = Dados.tributos.v2.dividas;

cod_div = parametros.cod_divida.valor;
valor_trib = parametros.vlr_trib.valor;
valor_saldo = parametros.vlr_sl.valor;
token = parametros.token.valor;

dividas = [];
dividasReceitas = [];

filtroDividasTrib = "codigoLong = ${cod_div}"

dadosDividasTrib = fonteDividasTrib.busca(criterio: filtroDividasTrib)

percorrer (dadosDividasTrib) { dadosDividas ->
  imprimir ">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> PROCESSAMENTO DO TRIBUTOS <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<"
  imprimir "API https://tributos.betha.cloud/service-layer-tributos/api/dividas"
  imprimir "Código da Dívida: " + dadosDividas.codigo + " Id: " + dadosDividas.id + " Indexador: " + dadosDividas.siglaIndexador + " Situação: " + dadosDividas.situacaoDivida.valor
  imprimir "Valor Inscrito Antes: " + dadosDividas.valorTributoInscrito + " Valor Saldo Antes: " + dadosDividas.valorTributoAtual
  imprimir "Valor Inscrito Informado: " + valor_trib + " Valor Saldo Informado: " + valor_saldo
  imprimir "----------------------------------------------------------------------------------------------------------------------"
  
  dividas << [
    
    	idIntegracao: 'PATCH ' + dadosDividas.id,
    	dividas: [
        	idGerado: [
            id:  dadosDividas.id 
            ],
        	valorInscrito: valor_trib,
        	valorSaldo: valor_saldo
        	] 
    	]
  
  dividasreceitasid = (Dados.tributos.v2.dividas.receitas.busca(criterio: "divida.codigoLong = " + dadosDividas.codigo, primeiro: true)?.id) 
  dividarecetiaindex = (Dados.tributos.v2.dividas.receitas.busca(criterio: "divida.codigoLong = " + dadosDividas.codigo, primeiro: true)?.divida.siglaIndexador)
  dividareceitavlrinsc = (Dados.tributos.v2.dividas.receitas.busca(criterio: "divida.codigoLong = " + dadosDividas.codigo, primeiro: true)?.divida.valorTributoInscrito)
  dividareceitavlrsl = (Dados.tributos.v2.dividas.receitas.busca(criterio: "divida.codigoLong = " + dadosDividas.codigo, primeiro: true)?.divida.valorTributoAtual)
  
  imprimir "API https://tributos.betha.cloud/service-layer-tributos/api/dividasReceitas"
  imprimir "Código da Dívida: " + dadosDividas.codigo + " Id: " + dividasreceitasid + " Indexador: " + dividarecetiaindex + " Situação: " + dadosDividas.situacaoDivida.valor
  imprimir "Valor Inscrito Antes: " + dividareceitavlrinsc + " Valor Saldo Antes: " + dividareceitavlrsl
  imprimir "Valor Inscrito Informado: " + valor_trib + " Valor Saldo Informado: " + valor_saldo
  imprimir "----------------------------------------------------------------------------------------------------------------------"
  
  dividasReceitas << [
    
    	idIntegracao: 'PATCH ' + dividasreceitasid,
    	dividasReceitas: [
        	idGerado: [
            id:   dividasreceitasid
            ],
        	valorInscrito: valor_trib,
        	valorSaldo: valor_saldo
        	] 
    	]
}

se(dividas.size() > 0){
       json = Http.servico("https://tributos.betha.cloud/service-layer-tributos/api/dividas")
              .cabecalho('Authorization','Bearer ' + parametros.token?.valor)
              .cabecalho('Content-Type','application/json')
              .PATCH(dividas,Http.JSON);
      
      imprimir json.codigo() + ' - ' + json.conteudo()
  	  imprimir dividas
      
   		se(json.codigo() == 200){
    	imprimir 'Script enviado para Processamento !'
  		}senao{
   		imprimir 'Erro ao enviar Script para Processamento !'
        }
    }senao{
  imprimir 'Não foram enviados dados processamento. Verifique os parametros informados !'
}

imprimir "----------------------------------------------------------------------------------------------------------------------"

se(dividasReceitas.size() > 0){
       json = Http.servico("https://tributos.betha.cloud/service-layer-tributos/api/dividasReceitas")
              .cabecalho('Authorization','Bearer ' + parametros.token?.valor)
              .cabecalho('Content-Type','application/json')
              .PATCH(dividasReceitas,Http.JSON);
      
      imprimir json.codigo() + ' - ' + json.conteudo()
  	  imprimir dividasReceitas
      
   		se(json.codigo() == 200){
    	imprimir 'Script enviado para Processamento !'
  		}senao{
   		imprimir 'Erro ao enviar Script para Processamento !'
        }
    }senao{
  imprimir 'Não foram enviados dados processamento. Verifique os parametros informados !'
}

imprimir "----------------------------------------------------------------------------------------------------------------------"


fonteDividasProc = Dados.procuradoria.v2.dividas;

filtroDividasProc = "idUnico = ${cod_div}"

dividasProc = [];
dividasReceitasProc = [];

dadosDividasProc = fonteDividasProc.buscar(criterio: filtroDividasProc)

percorrer (dadosDividasProc) { dadosDividas ->
  imprimir ">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>> PROCESSAMENTO DO PROCURADORIA <<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<<"
  imprimir "https://procuradoria.betha.cloud/service-layer-procuradoria/api/dividas"
  imprimir "Código da Dívida: " + dadosDividas.idUnico + " Id: " + dadosDividas.id + " Situação: " + dadosDividas.situacaoDivida.valor
  imprimir "Valor Inscrito Antes: " + dadosDividas.valorInscritoCredito + " Valor Saldo Antes: " + dadosDividas.valorSaldoAtual
  imprimir "Valor Inscrito Informado: " + valor_trib + " Valor Saldo Informado: " + valor_saldo
  imprimir "----------------------------------------------------------------------------------------------------------------------"
  
  dividasProc << [
    
    	idIntegracao: 'PATCH ' + dadosDividas.id,
    	dividas: [
        	idGerado: [
            id:  dadosDividas.id 
            ],
        	valorInscrito: valor_trib,
        	valorSaldo: valor_saldo
        	] 
    	]

  dividasreceitasid = (Dados.procuradoria.v2.dividasReceitas.buscar(criterio: "idDivida = " + dadosDividas.id, primeiro: true)?.id) 
  dividareceitavlrsl = (Dados.procuradoria.v2.dividasReceitas.buscar(criterio: "idDivida = " + dadosDividas.id, primeiro: true)?.valorSaldo) 
  
  imprimir "API https://procuradoria.betha.cloud/service-layer-procuradoria/api/dividasReceitas"
  imprimir "Código da Dívida: " + dadosDividas.idUnico + " Id: " + dividasreceitasid +  " Situação: " + dadosDividas.situacaoDivida.valor
  imprimir "Valor Saldo Antes: " + dividareceitavlrsl
  imprimir "Valor Saldo Informado: " + valor_saldo
  imprimir "----------------------------------------------------------------------------------------------------------------------"
  
  dividasReceitasProc << [
    
    	idIntegracao: 'PATCH ' + dividasreceitasid,
    	dividasReceitas: [
        	idGerado: [
            id:   dividasreceitasid
            ],
        	valorSaldo: valor_saldo
        	] 
    	]
}

se(dividasProc.size() > 0){
       json = Http.servico("https://procuradoria.betha.cloud/service-layer-procuradoria/api/dividas")
              .cabecalho('Authorization','Bearer ' + parametros.token?.valor)
              .cabecalho('Content-Type','application/json')
              .PATCH(dividasProc,Http.JSON);
      
      imprimir json.codigo() + ' - ' + json.conteudo()
  	  imprimir dividasProc
      
   		se(json.codigo() == 200){
    	imprimir 'Script enviado para Processamento !'
  		}senao{
   		imprimir 'Erro ao enviar Script para Processamento !'
        }
    }senao{
  imprimir 'Não foram enviados dados processamento. Verifique os parametros informados !'
}

imprimir "----------------------------------------------------------------------------------------------------------------------"

se(dividasReceitasProc.size() > 0){
       json = Http.servico("https://procuradoria.betha.cloud/service-layer-procuradoria/api/dividasReceitas")
              .cabecalho('Authorization','Bearer ' + parametros.token?.valor)
              .cabecalho('Content-Type','application/json')
              .PATCH(dividasReceitasProc,Http.JSON);
      
      imprimir json.codigo() + ' - ' + json.conteudo()
  	  imprimir dividasReceitasProc
      
   		se(json.codigo() == 200){
    	imprimir 'Script enviado para Processamento !'
  		}senao{
   		imprimir 'Erro ao enviar Script para Processamento !'
        }
    }senao{
  imprimir 'Não foram enviados dados processamento. Verifique os parametros informados !'
}

imprimir "----------------------------------------------------------------------------------------------------------------------"





