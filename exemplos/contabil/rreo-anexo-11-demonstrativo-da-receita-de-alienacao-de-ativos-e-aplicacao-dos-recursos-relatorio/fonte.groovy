componenteAnexo11 = Scripts.componente_rreo_anexo11_2019.importar();


/* ESQUEMA */ 
camposDinamicos = [
		totalReceitasAlienacaAtivosAtualiza : Esquema.numero,
		receitasAlienacaBensMoveisAtualizada : Esquema.numero,
		receitasAlienacaBensIMoveisAtualizada : Esquema.numero,
  		receitasAlienacaBensIntangiveisAtualizada : Esquema.numero,
  		receitasRendimentosAplicFinanAtualizada : Esquema.numero,
  
		totalReceitasAlienacaAtivosRealizada : Esquema.numero,
		receitasAlienacaBensMoveisRealizada : Esquema.numero,
		receitasAlienacaBensIMoveisRealizada : Esquema.numero,
  		receitasAlienacaBensIntangiveisRealizada : Esquema.numero,
  		receitasRendimentosAplicFinanRealizada : Esquema.numero,
  
  
		saldoTotalReceitasAlienacaAtivos : Esquema.numero, 
		saldoTotalreceitasAlienacaBensMoveis : Esquema.numero, 
		saldoTotareceitasAlienacaBensIMoveis : Esquema.numero, 
  		saldoTotareceitasRendimentosAplicFinan : Esquema.numero,
  		saldoTotareceitasAlienacaBensIntangiveis : Esquema.numero,

		totalAplicaRecAlienacAtivosAtualizada : Esquema.numero,
		totalDespesasCapitalAtualizada : Esquema.numero,
		despesasInvestimentosAtualizada: Esquema.numero,
		despesasInversoesFinancAtualizada: Esquema.numero,
		desespesasAmortizacaoDividaAtualizada: Esquema.numero,
		totalDespesasCorrentesRegimePreviAtualizada: Esquema.numero,
		despesasRegimeProprioServidoresAtualizada: Esquema.numero,

  		totalAplicaRecAlienacAtivosEmpenhada : Esquema.numero,
		totalDespesasCapitalEmpenhada : Esquema.numero,
		despesasInvestimentosEmpenhada: Esquema.numero,
		despesasInversoesFinancEmpenhada: Esquema.numero,
		desespesasAmortizacaoDividaEmpenhada: Esquema.numero,
		totalDespesasCorrentesRegimePreviEmpenhada: Esquema.numero,
		despesasRegimeProprioServidoresEmpenhada: Esquema.numero,

		totalAplicaRecAlienacAtivosLiquidada : Esquema.numero,
		totalDespesasCapitalLiquidada : Esquema.numero,
		despesasInvestimentosLiquidada: Esquema.numero,
		despesasInversoesFinancLiquidada: Esquema.numero,
		desespesasAmortizacaoDividaLiquidada: Esquema.numero,
		totalDespesasCorrentesRegimePreviLiquidada: Esquema.numero,
		despesasRegimeProprioServidoresLiquidada: Esquema.numero,

		totalAplicaRecAlienacAtivosPagas : Esquema.numero,
		totalDespesasCapitalPagas : Esquema.numero,
		despesasInvestimentosPagas: Esquema.numero,
		despesasInversoesFinancPagas: Esquema.numero,
		desespesasAmortizacaoDividaPagas: Esquema.numero,
		totalDespesasCorrentesRegimePreviPagas: Esquema.numero,
		despesasRegimeProprioServidoresPagas: Esquema.numero,

		totalAplicaRecAlienacAtivosInscRestos : Esquema.numero,
		totalDespesasCapitalInscRestos : Esquema.numero,
		despesasInvestimentosInscRestos: Esquema.numero,
		despesasInversoesFinancInscRestos: Esquema.numero,
		desespesasAmortizacaoDividaInscRestos: Esquema.numero,
		totalDespesasCorrentesRegimePreviInscRestos: Esquema.numero,
		despesasRegimeProprioServidoresInscRestos: Esquema.numero,

		totalAplicaRecAlienacAtivosPagRestos : Esquema.numero,
		totalDespesasCapitalPagRestos : Esquema.numero,
		despesasInvestimentosPagRestos: Esquema.numero,
		despesasInversoesFinancPagRestos: Esquema.numero,
		desespesasAmortizacaoDividaPagRestos: Esquema.numero,
		totalDespesasCorrentesRegimePreviPagRestos: Esquema.numero,
		despesasRegimeProprioServidoresPagRestos: Esquema.numero,
        
        saldoFinanceiroAplicarValorManual: Esquema.numero,
        saldoFinanceiroAplicarExercicio: Esquema.numero,
        saldoFinanceiroAplicarSaldoAtual: Esquema.numero,     
   		valorRCLManual: Esquema.numero,

		saldoTotalAplicaRecAlienacAtivos : Esquema.numero, 
		saldoTotaldespesasCapital : Esquema.numero, 
		saldoTotaldespesasInvestimentos: Esquema.numero,
		saldoTotaldespesasInversoesFinanc : Esquema.numero, 
		saldoTotaldesespesasAmortizacaoDivida : Esquema.numero, 
		saldoTotalDespesasCorrentesRegimePrevi : Esquema.numero, 
		saldoTotalDespesasRegimeProprioServidores : Esquema.numero, 

				nomeAssinante1 :  Esquema.caracter,
				cpfAssinante1 :  Esquema.caracter,
				funcaoAssinante1 :  Esquema.caracter,
				complementoAssinante1 :  Esquema.caracter,
				nomeAssinante2 :  Esquema.caracter,
				cpfAssinante2 :  Esquema.caracter,
				funcaoAssinante2 : Esquema.caracter,
				complementoAssinante2 : Esquema.caracter,
				nomeAssinante3 : Esquema.caracter,
				cpfAssinante3 : Esquema.caracter,
				funcaoAssinante3 : Esquema.caracter,
				complementoAssinante3 : Esquema.caracter,
				nomeAssinante4 : Esquema.caracter,
				cpfAssinante4 : Esquema.caracter,
				funcaoAssinante4 : Esquema.caracter,
				complementoAssinante4 : Esquema.caracter,
				nomeAssinante5 : Esquema.caracter,
				cpfAssinante5 : Esquema.caracter,
				funcaoAssinante5 : Esquema.caracter,
				complementoAssinante5 : Esquema.caracter,
  				exercicioAnt : Esquema.caracter

];

fonte = Dados.dinamico.v2.novo(camposDinamicos); 

/* FIM DO ESQUEMA */


/**************
PARAMETROS
**************/
consolidado = parametros.consolidado?.selecionado?.valor;
auxConsolidado = consolidado;
entidades = parametros.entidade?.valor?:nulo;
exercicio = parametros.exercicio.valor;
exercicioAnt = (exercicio - 1);
codigoAssinatura = parametros.assinatura?.valor?:nulo;
valorRCLManual = parametros.valorRCLManual.valor;
tipoPeriodo = parametros.tipoPeriodo.selecionado?.valor?:nulo;
periodo = parametros.periodo.valor;

/*imprimir valorRCLManual;*/

// pré defininndo as entidades conforme os parâmetros
//Data atual a ser gerada no Relatório
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "";

se(consolidado == "N" && entidades != nulo){
  criterioEntidades = "id in ($entidades)"
}senao{
  criterioEntidades = "id > 0 ";  
}

listaEntidade = [];
percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
}

entidade = "";
entidade = listaEntidade;
entidade = Caracteres.esquerda(""+entidade,500)
entidade = Caracteres.substituir(entidade,"]", "");
entidade = Caracteres.substituir(entidade,"[", "");

/*ASSINATURAS*/
se (codigoAssinatura != nulo){
  codigoAssinatura = codigoAssinatura;
}senao{
  codigoAssinatura = "0";
}

dadosAnexo11 = componenteAnexo11.dadosAnexo11(exercicio,consolidado,entidade,tipoPeriodo,periodo,valorRCLManual,codigoAssinatura);

percorrer(dadosAnexo11){ dadosAnexo11 ->
	
  				descricao_tipo_periodo = dadosAnexo11.descricao_tipo_periodo;
				totalReceitasAlienacaAtivosAtualiza = dadosAnexo11.totalReceitasAlienacaAtivosAtualiza;
				receitasAlienacaBensMoveisAtualizada = dadosAnexo11.receitasAlienacaBensMoveisAtualizada;
				receitasAlienacaBensIMoveisAtualizada = dadosAnexo11.receitasAlienacaBensIMoveisAtualizada;
  				receitasAlienacaBensIntangiveisAtualizada = dadosAnexo11.receitasAlienacaBensIntangiveisAtualizada;
  				receitasRendimentosAplicFinanAtualizada = dadosAnexo11.receitasRendimentosAplicFinanAtualizada;
  				totalReceitasAlienacaAtivosRealizada = dadosAnexo11.totalReceitasAlienacaAtivosRealizada;
				receitasAlienacaBensMoveisRealizada = dadosAnexo11.receitasAlienacaBensMoveisRealizada;
				receitasAlienacaBensIMoveisRealizada = dadosAnexo11.receitasAlienacaBensIMoveisRealizada;
  				receitasAlienacaBensIntangiveisRealizada = dadosAnexo11.receitasAlienacaBensIntangiveisRealizada;
  				receitasRendimentosAplicFinanRealizada = dadosAnexo11.receitasRendimentosAplicFinanRealizada;
				saldoTotalReceitasAlienacaAtivos = dadosAnexo11.saldoTotalReceitasAlienacaAtivos; 
				saldoTotalreceitasAlienacaBensMoveis = dadosAnexo11.saldoTotalreceitasAlienacaBensMoveis; 
				saldoTotareceitasAlienacaBensIMoveis = dadosAnexo11.saldoTotareceitasAlienacaBensIMoveis; 
  				saldoTotareceitasRendimentosAplicFinan = dadosAnexo11.saldoTotareceitasRendimentosAplicFinan; 
  				saldoTotareceitasAlienacaBensIntangiveis = dadosAnexo11.saldoTotareceitasAlienacaBensIntangiveis;
				totalAplicaRecAlienacAtivosAtualizada = dadosAnexo11.totalAplicaRecAlienacAtivosAtualizada;
				totalDespesasCapitalAtualizada = dadosAnexo11.totalDespesasCapitalAtualizada;
				despesasInvestimentosAtualizada= dadosAnexo11.despesasInvestimentosAtualizada;
				despesasInversoesFinancAtualizada= dadosAnexo11.despesasInversoesFinancAtualizada;
				desespesasAmortizacaoDividaAtualizada= dadosAnexo11.desespesasAmortizacaoDividaAtualizada;
				totalDespesasCorrentesRegimePreviAtualizada= dadosAnexo11.totalDespesasCorrentesRegimePreviAtualizada;
				despesasRegimeProprioServidoresAtualizada= dadosAnexo11.despesasRegimeProprioServidoresAtualizada;
				totalAplicaRecAlienacAtivosEmpenhada = dadosAnexo11.totalAplicaRecAlienacAtivosEmpenhada;
				totalDespesasCapitalEmpenhada = dadosAnexo11.totalDespesasCapitalEmpenhada;
				despesasInvestimentosEmpenhada= dadosAnexo11.despesasInvestimentosEmpenhada;
				despesasInversoesFinancEmpenhada= dadosAnexo11.despesasInversoesFinancEmpenhada;
				desespesasAmortizacaoDividaEmpenhada= dadosAnexo11.desespesasAmortizacaoDividaEmpenhada;
				totalDespesasCorrentesRegimePreviEmpenhada= dadosAnexo11.totalDespesasCorrentesRegimePreviEmpenhada;
				despesasRegimeProprioServidoresEmpenhada= dadosAnexo11.despesasRegimeProprioServidoresEmpenhada;
				totalAplicaRecAlienacAtivosLiquidada = dadosAnexo11.totalAplicaRecAlienacAtivosLiquidada;
				totalDespesasCapitalLiquidada = dadosAnexo11.totalDespesasCapitalLiquidada;
				despesasInvestimentosLiquidada= dadosAnexo11.despesasInvestimentosLiquidada;
				despesasInversoesFinancLiquidada= dadosAnexo11.despesasInversoesFinancLiquidada;
				desespesasAmortizacaoDividaLiquidada = dadosAnexo11.desespesasAmortizacaoDividaLiquidada;
				totalDespesasCorrentesRegimePreviLiquidada = dadosAnexo11.totalDespesasCorrentesRegimePreviLiquidada;
				despesasRegimeProprioServidoresLiquidada = dadosAnexo11.despesasRegimeProprioServidoresLiquidada;
				totalAplicaRecAlienacAtivosPagas = dadosAnexo11.totalAplicaRecAlienacAtivosPagas;
				totalDespesasCapitalPagas = dadosAnexo11.totalDespesasCapitalPagas;
				despesasInvestimentosPagas= dadosAnexo11.despesasInvestimentosPagas;
				despesasInversoesFinancPagas= dadosAnexo11.despesasInversoesFinancPagas;
				desespesasAmortizacaoDividaPagas= dadosAnexo11.desespesasAmortizacaoDividaPagas;
				totalDespesasCorrentesRegimePreviPagas= dadosAnexo11.totalDespesasCorrentesRegimePreviPagas;
				despesasRegimeProprioServidoresPagas= dadosAnexo11.despesasRegimeProprioServidoresPagas;
				totalAplicaRecAlienacAtivosInscRestos = dadosAnexo11.totalAplicaRecAlienacAtivosInscRestos;
				totalDespesasCapitalInscRestos = dadosAnexo11.totalDespesasCapitalInscRestos;
				despesasInvestimentosInscRestos= dadosAnexo11.despesasInvestimentosInscRestos;
				despesasInversoesFinancInscRestos= dadosAnexo11.despesasInversoesFinancInscRestos;
				desespesasAmortizacaoDividaInscRestos= dadosAnexo11.desespesasAmortizacaoDividaInscRestos;
				totalDespesasCorrentesRegimePreviInscRestos= dadosAnexo11.	totalDespesasCorrentesRegimePreviInscRestos;
				despesasRegimeProprioServidoresInscRestos= dadosAnexo11.despesasRegimeProprioServidoresInscRestos;
				totalAplicaRecAlienacAtivosPagRestos = dadosAnexo11.totalAplicaRecAlienacAtivosPagRestos;
				totalDespesasCapitalPagRestos = dadosAnexo11.totalDespesasCapitalPagRestos;
				despesasInvestimentosPagRestos= dadosAnexo11.despesasInvestimentosPagRestos;
				despesasInversoesFinancPagRestos= dadosAnexo11.despesasInversoesFinancPagRestos;
				desespesasAmortizacaoDividaPagRestos= dadosAnexo11.desespesasAmortizacaoDividaPagRestos;
				totalDespesasCorrentesRegimePreviPagRestos= dadosAnexo11.totalDespesasCorrentesRegimePreviPagRestos;
				despesasRegimeProprioServidoresPagRestos= dadosAnexo11.despesasRegimeProprioServidoresPagRestos;
				saldoFinanceiroAplicarValorManual= dadosAnexo11.saldoFinanceiroAplicarValorManual;
				saldoFinanceiroAplicarExercicio= dadosAnexo11.saldoFinanceiroAplicarExercicio;
				saldoFinanceiroAplicarSaldoAtual= dadosAnexo11.saldoFinanceiroAplicarSaldoAtual;        
				valorRCLManual= dadosAnexo11.alorRCLManual;
				saldoTotalAplicaRecAlienacAtivos = dadosAnexo11.saldoTotalAplicaRecAlienacAtivos; 
				saldoTotaldespesasCapital = dadosAnexo11.saldoTotaldespesasCapital; 
				saldoTotaldespesasInvestimentos= dadosAnexo11.saldoTotaldespesasInvestimentos;
				saldoTotaldespesasInversoesFinanc = dadosAnexo11.saldoTotaldespesasInversoesFinanc; 
				saldoTotaldesespesasAmortizacaoDivida = dadosAnexo11.saldoTotaldesespesasAmortizacaoDivida; 
				saldoTotalDespesasCorrentesRegimePrevi = dadosAnexo11.saldoTotalDespesasCorrentesRegimePrevi; 
				saldoTotalDespesasRegimeProprioServidores = dadosAnexo11.saldoTotalDespesasRegimeProprioServidores; 
				nomeAssinante1 = dadosAnexo11.nomeAssinante1;
				cpfAssinante1 = dadosAnexo11.cpfAssinante1;
				funcaoAssinante1 = dadosAnexo11.funcaoAssinante1;
				complementoAssinante1 = dadosAnexo11.complementoAssinante1;
				nomeAssinante2 = dadosAnexo11.nomeAssinante2;
				cpfAssinante2 = dadosAnexo11.cpfAssinante2;
				funcaoAssinante2 = dadosAnexo11.funcaoAssinante2;
				complementoAssinante2 = dadosAnexo11.complementoAssinante2;
				nomeAssinante3 = dadosAnexo11.nomeAssinante3;
				cpfAssinante3 = dadosAnexo11.cpfAssinante3;
				funcaoAssinante3 = dadosAnexo11.funcaoAssinante3;
				complementoAssinante3 = dadosAnexo11.complementoAssinante3;
				nomeAssinante4 = dadosAnexo11.nomeAssinante4;
				cpfAssinante4 = dadosAnexo11.cpfAssinante4;
				funcaoAssinante4 = dadosAnexo11.funcaoAssinante4;
				complementoAssinante4 = dadosAnexo11.complementoAssinante4;
				nomeAssinante5 = dadosAnexo11.nomeAssinante5;
				cpfAssinante5 = dadosAnexo11.cpfAssinante5;
				funcaoAssinante5 = dadosAnexo11.funcaoAssinante5;
				complementoAssinante5 = dadosAnexo11.complementoAssinante5;
}


  fonte.inserirLinha([
				descricao_tipo_periodo : descricao_tipo_periodo,
				totalReceitasAlienacaAtivosAtualiza : totalReceitasAlienacaAtivosAtualiza,
				receitasAlienacaBensMoveisAtualizada : receitasAlienacaBensMoveisAtualizada,
				receitasAlienacaBensIMoveisAtualizada : receitasAlienacaBensIMoveisAtualizada,
    			receitasAlienacaBensIntangiveisAtualizada : receitasAlienacaBensIntangiveisAtualizada,
    			receitasRendimentosAplicFinanAtualizada : receitasRendimentosAplicFinanAtualizada,
     			totalReceitasAlienacaAtivosRealizada : totalReceitasAlienacaAtivosRealizada,
				receitasAlienacaBensMoveisRealizada : receitasAlienacaBensMoveisRealizada,
				receitasAlienacaBensIMoveisRealizada : receitasAlienacaBensIMoveisRealizada,
    			receitasAlienacaBensIntangiveisRealizada : receitasAlienacaBensIntangiveisRealizada,
    			receitasRendimentosAplicFinanRealizada : receitasRendimentosAplicFinanRealizada,
				saldoTotalReceitasAlienacaAtivos : saldoTotalReceitasAlienacaAtivos, 
				saldoTotalreceitasAlienacaBensMoveis : saldoTotalreceitasAlienacaBensMoveis, 
				saldoTotareceitasAlienacaBensIMoveis : saldoTotareceitasAlienacaBensIMoveis, 
    			saldoTotareceitasRendimentosAplicFinan : saldoTotareceitasRendimentosAplicFinan,
    			saldoTotareceitasAlienacaBensIntangiveis : saldoTotareceitasAlienacaBensIntangiveis,
				totalAplicaRecAlienacAtivosAtualizada : totalAplicaRecAlienacAtivosAtualizada,
				totalDespesasCapitalAtualizada : totalDespesasCapitalAtualizada,
				despesasInvestimentosAtualizada: despesasInvestimentosAtualizada,
				despesasInversoesFinancAtualizada: despesasInversoesFinancAtualizada,
				desespesasAmortizacaoDividaAtualizada: desespesasAmortizacaoDividaAtualizada,
				totalDespesasCorrentesRegimePreviAtualizada: totalDespesasCorrentesRegimePreviAtualizada,
				despesasRegimeProprioServidoresAtualizada: despesasRegimeProprioServidoresAtualizada,
				totalAplicaRecAlienacAtivosEmpenhada : totalAplicaRecAlienacAtivosEmpenhada,
				totalDespesasCapitalEmpenhada : totalDespesasCapitalEmpenhada,
				despesasInvestimentosEmpenhada: despesasInvestimentosEmpenhada,
				despesasInversoesFinancEmpenhada: despesasInversoesFinancEmpenhada,
				desespesasAmortizacaoDividaEmpenhada: desespesasAmortizacaoDividaEmpenhada,
				totalDespesasCorrentesRegimePreviEmpenhada: totalDespesasCorrentesRegimePreviEmpenhada,
				despesasRegimeProprioServidoresEmpenhada: despesasRegimeProprioServidoresEmpenhada,
				totalAplicaRecAlienacAtivosLiquidada : totalAplicaRecAlienacAtivosLiquidada,
				totalDespesasCapitalLiquidada : totalDespesasCapitalLiquidada,
				despesasInvestimentosLiquidada: despesasInvestimentosLiquidada,
				despesasInversoesFinancLiquidada: despesasInversoesFinancLiquidada,
				desespesasAmortizacaoDividaLiquidada : desespesasAmortizacaoDividaLiquidada,
				totalDespesasCorrentesRegimePreviLiquidada : totalDespesasCorrentesRegimePreviLiquidada,
				despesasRegimeProprioServidoresLiquidada : despesasRegimeProprioServidoresLiquidada,
				totalAplicaRecAlienacAtivosPagas : totalAplicaRecAlienacAtivosPagas,
				totalDespesasCapitalPagas : totalDespesasCapitalPagas,
				despesasInvestimentosPagas: despesasInvestimentosPagas,
				despesasInversoesFinancPagas: despesasInversoesFinancPagas,
				desespesasAmortizacaoDividaPagas: desespesasAmortizacaoDividaPagas,
				totalDespesasCorrentesRegimePreviPagas: totalDespesasCorrentesRegimePreviPagas,
				despesasRegimeProprioServidoresPagas: despesasRegimeProprioServidoresPagas,
				totalAplicaRecAlienacAtivosInscRestos : totalAplicaRecAlienacAtivosInscRestos,
				totalDespesasCapitalInscRestos : totalDespesasCapitalInscRestos,
				despesasInvestimentosInscRestos: despesasInvestimentosInscRestos,
				despesasInversoesFinancInscRestos: despesasInversoesFinancInscRestos,
				desespesasAmortizacaoDividaInscRestos: desespesasAmortizacaoDividaInscRestos,
				totalDespesasCorrentesRegimePreviInscRestos: 	totalDespesasCorrentesRegimePreviInscRestos,
				despesasRegimeProprioServidoresInscRestos: despesasRegimeProprioServidoresInscRestos,
				totalAplicaRecAlienacAtivosPagRestos : totalAplicaRecAlienacAtivosPagRestos,
				totalDespesasCapitalPagRestos : totalDespesasCapitalPagRestos,
				despesasInvestimentosPagRestos: despesasInvestimentosPagRestos,
				despesasInversoesFinancPagRestos: despesasInversoesFinancPagRestos,
				desespesasAmortizacaoDividaPagRestos: desespesasAmortizacaoDividaPagRestos,
				totalDespesasCorrentesRegimePreviPagRestos: totalDespesasCorrentesRegimePreviPagRestos,
				despesasRegimeProprioServidoresPagRestos: despesasRegimeProprioServidoresPagRestos,
				saldoFinanceiroAplicarValorManual: saldoFinanceiroAplicarValorManual,
				saldoFinanceiroAplicarExercicio: saldoFinanceiroAplicarExercicio,
				saldoFinanceiroAplicarSaldoAtual: saldoFinanceiroAplicarSaldoAtual,        
				valorRCLManual:valorRCLManual,
				saldoTotalAplicaRecAlienacAtivos : saldoTotalAplicaRecAlienacAtivos, 
				saldoTotaldespesasCapital : saldoTotaldespesasCapital, 
				saldoTotaldespesasInvestimentos: saldoTotaldespesasInvestimentos,
				saldoTotaldespesasInversoesFinanc : saldoTotaldespesasInversoesFinanc, 
				saldoTotaldesespesasAmortizacaoDivida : saldoTotaldesespesasAmortizacaoDivida, 
				saldoTotalDespesasCorrentesRegimePrevi : saldoTotalDespesasCorrentesRegimePrevi, 
				saldoTotalDespesasRegimeProprioServidores : saldoTotalDespesasRegimeProprioServidores, 
				nomeAssinante1 : nomeAssinante1,
				cpfAssinante1 : cpfAssinante1,
				funcaoAssinante1 : funcaoAssinante1,
				complementoAssinante1 : complementoAssinante1,
				nomeAssinante2 : nomeAssinante2,
				cpfAssinante2 : cpfAssinante2,
				funcaoAssinante2 : funcaoAssinante2,
				complementoAssinante2 : complementoAssinante2,
				nomeAssinante3 : nomeAssinante3,
				cpfAssinante3 : cpfAssinante3,
				funcaoAssinante3 : funcaoAssinante3,
				complementoAssinante3 : complementoAssinante3,
				nomeAssinante4 : nomeAssinante4,
				cpfAssinante4 : cpfAssinante4,
				funcaoAssinante4 : funcaoAssinante4,
				complementoAssinante4 : complementoAssinante4,
				nomeAssinante5 : nomeAssinante5,
				cpfAssinante5 : cpfAssinante5,
				funcaoAssinante5 : funcaoAssinante5,
				complementoAssinante5 : complementoAssinante5,
    			exercicioAnt: exercicioAnt

			
]);

retornar fonte;