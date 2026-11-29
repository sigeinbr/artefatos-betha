/*
PARAMETROS
*/
p_exercicio = parametros.exercicio.valor;
p_mesFim = parametros.mes.valor;
p_mesFim = Integer.valueOf(p_mesFim);
demonstracaoNivel = 2;
consolidado = parametros.consolidado.valor;
entidade = parametros.entidade?.valor?:"";
assintura = parametros.assinatura?.valor?:"";
entidadesNomes = "";
se(consolidado == "N" && entidade != ""){
	entid = Dados.contabilidade.v1.entidades
	percorrer(entid.busca(campos:"nome",criterio:"id in ($entidade)")){ e -> 
		se(entidadesNomes.tamanho > 0){entidadesNomes +=" / "}senao{ entidadesNomes += "Entidades: "}
		entidadesNomes+= e.nome.maiusculo;
	}
}senao{
	entidadesNomes = "Consolidado"
}

nomeAssinante1 = "";
cpfAssinante1 = "";
funcaoAssinante1 = "";
complementoAssinante1 = "";
nomeAssinante2 = "";
cpfAssinante2 = "";
funcaoAssinante2 = "";
complementoAssinante2 = "";
nomeAssinante3 = "";
cpfAssinante3 = "";
funcaoAssinante3 = "";
complementoAssinante3 = "";
nomeAssinante4 = "";
cpfAssinante4 = "";
funcaoAssinante4 = "";
complementoAssinante4 = "";
nomeAssinante5 = "";
cpfAssinante5 = "";
funcaoAssinante5 = "";
complementoAssinante5 = "";

se(assintura != ""){
	assinantes = Dados.contabilidade.v1.assinatura ;
	camposAssinantes = "assinante.nome,assinante.cpfFormatado,assinante.funcao,assinante.complemento,ordem";
	criterioAssinantes = "grupoConfiguracaoAssinatura.id = $assintura"
	//listaAssinaturas = [];
	percorrer(assinantes.busca(campos: camposAssinantes,criterio:criterioAssinantes,ordenacao:"assinante.ordem asc")){ assinatura ->

		se(assinatura.ordem == 1){
			nomeAssinante1 = assinatura.assinante.nome;
			cpfAssinante1 = assinatura.assinante.cpfFormatado;
			funcaoAssinante1 = assinatura.assinante.funcao;
			complementoAssinante1 = assinatura.assinante.complemento;
			continuar();
		}
		se(assinatura.ordem == 2){
			nomeAssinante2 = assinatura.assinante.nome;
			cpfAssinante2 = assinatura.assinante.cpfFormatado;
			funcaoAssinante2 = assinatura.assinante.funcao;
			complementoAssinante2 = assinatura.assinante.complemento;
			continuar();
		}
		se(assinatura.ordem == 3){
			nomeAssinante3 = assinatura.assinante.nome;
			cpfAssinante3 = assinatura.assinante.cpfFormatado;
			funcaoAssinante3 = assinatura.assinante.funcao;
			complementoAssinante3 = assinatura.assinante.complemento;
			continuar();
		}
		se(assinatura.ordem == 4){
			nomeAssinante4 = assinatura.assinante.nome;
			cpfAssinante4 = assinatura.assinante.cpfFormatado;
			funcaoAssinante4 = assinatura.assinante.funcao;
			complementoAssinante4 = assinatura.assinante.complemento;
			continuar();
		}
		se(assinatura.ordem == 5){
			nomeAssinante5 = assinatura.assinante.nome;
			cpfAssinante5 = assinatura.assinante.cpfFormatado;
			funcaoAssinante5 = assinatura.assinante.funcao;
			complementoAssinante5 = assinatura.assinante.complemento;
			continuar();
		}

	}
	
  
}



/*
FIM DOS PARÂMETROS
*/

/*
DECLARANDO ESQUEMA 
*/
esquema = [
  balancoOrcamentarioReceitas : Esquema.lista(Esquema.objeto([
												numeroNatureza : Esquema.caracter,
												descricaoNatureza : Esquema.caracter,
												valorPrevisao : Esquema.numero,
												valorPrevisaoAtualizada : Esquema.numero,
												valorRealizado : Esquema.numero,
												saldoTotalReceita : Esquema.numero
								])),
	subTotalReceitaPrevisao : Esquema.numero,
	subTotalReceitaPrevisaoAtualizada : Esquema.numero,
	subTotalReceitaRealizada : Esquema.numero,
	subTotalReceitaSaldo : Esquema.numero,
   operacaoCreditoRefinanciamentoReceitas: Esquema.lista(Esquema.objeto([
												posicao : Esquema.inteiro,
												descricao : Esquema.caracter,
												valorPrevisao : Esquema.numero,
												valorPrevisaoAtualizada : Esquema.numero,
												valorRealizado : Esquema.numero,
												saldoTotal : Esquema.numero
								])),								
	balancoOrcamentarioDespesas : Esquema.lista(Esquema.objeto([
												numeroNatureza : Esquema.caracter,
												descricaoNatureza : Esquema.caracter,
												dotacaoInicial : Esquema.numero,
												dotacaoAtualizada : Esquema.numero,
												valorEmpenhado : Esquema.numero,
												valorLiquidado : Esquema.numero,
												valorPago : Esquema.numero,
												saldoTotalDespesa : Esquema.numero
								])),
	amortizacaoDivida : Esquema.lista(Esquema.objeto([
												posicao : Esquema.inteiro,
												descricao : Esquema.caracter,
												valorDotacaoInicial : Esquema.numero,
												valorDotacaoAtualizada : Esquema.numero,
												valorEmpenhado : Esquema.numero,
												valorLiquidado : Esquema.numero,
												valorPago : Esquema.numero,
												valorSaldoDotacao : Esquema.numero
								])),
	subTotalRefinanciamentoPrevisao : Esquema.numero,
	subTotalRefinanciamentoPrevisaoAtualizada : Esquema.numero,
	subTotalRefinanciamentoRealizada : Esquema.numero,
	subTotalRefinanciamentoSaldo : Esquema.numero,
	listaQuadroRestosNaoProcessados : Esquema.lista(Esquema.objeto([												
												mascara: Esquema.caracter,
												descricao: Esquema.caracter,
												inscritosEmExerciciosAnterioresF : Esquema.numero,
												inscritosEm31DezembroG : Esquema.numero,
												liquidadosH : Esquema.numero,
												pagosI : Esquema.numero,
												canceladosJ : Esquema.numero,
												saldoRestoNaoProcessadosK : Esquema.numero
								])),	
	listaQuadroRestosNaoProcessadosLiquidados : Esquema.lista(Esquema.objeto([												
												mascara: Esquema.caracter,
												descricao: Esquema.caracter,
												inscritosEmExerciciosAnterioresA : Esquema.numero,
												inscritosEm31DezembroB : Esquema.numero,
												pagosC : Esquema.numero,
												canceladosD : Esquema.numero,
												saldoRPProcessadosE : Esquema.numero
								])),
	totalRestosPagarNaoProcessadosEmExerciciosAnteriores : Esquema.numero,
	totalRestosPagarNaoProcessadosInscritosEm31Dezembro : Esquema.numero,
	totalRestosPagarNaoProcessadosLiquidados : Esquema.numero,
	totalRestosPagarNaoProcessadosPagos : Esquema.numero,
	totalRestosPagarNaoProcessadosCancelados : Esquema.numero,
	totalRestosPagarNaoProcessadosSaldoRestoNaoProcessado : Esquema.numero,
	totalRestosPagarNaoProcessadosLiquidadosInscritosEmExerciciosAnteriores : Esquema.numero,
	totalRestosPagarNaoProcessadosLiquidadosInscritosEm31Dezembro : Esquema.numero,
	totalRestosPagarNaoProcessadosLiquidadosPagos : Esquema.numero,
	totalRestosPagarNaoProcessadosLiquidadosCancelados : Esquema.numero,
	totalRestosPagarNaoProcessadosLiquidadosSaldoRPProcessados : Esquema.numero,
	defitDotacaoInicial : Esquema.numero,
	defitDotacaoAtualizada : Esquema.numero,
	defitDotacaoEmpenhada : Esquema.numero,
	// defitDotacaoLiquidada : Esquema.numero,
	// defitDotacaoPaga : Esquema.numero,
	defitSaldo : Esquema.numero,
	totalVIIPrevisao : Esquema.numero,
	totalVIIPrevisaoAtualizada : Esquema.numero,
	totalVIIRealizada : Esquema.numero,
	totalVIISaldo : Esquema.numero,
	subTotalDespesaDotacaoInicial : Esquema.numero,
	subTotalDespesaDotacaoAtualizada : Esquema.numero,
	subTotalDespesaEmpenhada : Esquema.numero,
	subTotalDespesaLiquidada : Esquema.numero,
	subTotalDespesaPaga : Esquema.numero,
	subTotalDespesaSaldoDotacao : Esquema.numero,
	subTotalRefinanciamentoXVPrevisaoInicial  : Esquema.numero,
	subTotalRefinanciamentoXVPrevisaoAtualizada  : Esquema.numero,
	subTotalRefinanciamentoXVEmpenhada  : Esquema.numero,
	subTotalRefinanciamentoXVLiquidada  : Esquema.numero,
	subTotalRefinanciamentoXVPaga  : Esquema.numero,
	subTotalRefinanciamentoXVSaldo : Esquema.numero,
	superavitDotacaoInicial : Esquema.numero,
	superavitDotacaoAtualizada : Esquema.numero,
	superavitDotacaoEmpenhada : Esquema.numero,
	superavitDotacaoLiquidada : Esquema.numero,
	superavitDotacaoPaga : Esquema.numero,
	superavitSaldo  : Esquema.numero,
	totalXVIIDotacaoInicial : Esquema.numero,
	totalXVIIdotacaoAtualizada : Esquema.numero,
	totalXVIIDotacaoEmpenhada : Esquema.numero,
	totalXVIIDotacaoLiquidada : Esquema.numero,
	totalXVIIDotacaoPaga : Esquema.numero,
	totalXVIISaldo :  Esquema.numero,
	entidadesNomes : Esquema.caracter,
	superavitCreditoOrcamentario : Esquema.numero,
	reaberturaCreditoOrcamentario  : Esquema.numero,
	totalExercicioAnterioresAtualizada  : Esquema.numero,
	totalExercicioAnterioresAte  : Esquema.numero,
	nomeAssinante1 : Esquema.caracter,
	cpfAssinante1 : Esquema.caracter,
	funcaoAssinante1 : Esquema.caracter,
	complementoAssinante1 : Esquema.caracter,
	nomeAssinante2 : Esquema.caracter,
	cpfAssinante2 : Esquema.caracter,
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
	complementoAssinante5 : Esquema.caracter
	];

fonte = Dados.dinamico.v2.novo(esquema);



/*
VARIAVEIS DO QUADRO DO REFINANCIAMENTO
*/
	descricaoOperacaoCredito = "OPERAÇÕES DE CRÉDITO / REFINANCIAMENTO  (V)";
	valorOperacaoCreditoPrevisao = 0.0;
	valorOperacaoCreditoPrevisaoAtualizada = 0.0;
	valorOperacaoCreditoRealizado = 0.0;
	
	descricaoOperacaoCreditoMercadoInterno = " Operações de Crédito - Mercado Interno";
	valorOperacaoCreditoMercadoInternoPrevisao = 0.0;
	valorOperacaoCreditoMercadoInternoPrevisaoAtualizada = 0.0;
	valorOperacaoCreditoMercadoInternoRealizado = 0.0;
	
	descricaoMobiliaria = "  Mobiliária";
	valorMobiliariaPrevisao = 0.0;
	valorMobiliariaPrevisaoAtualizada = 0.0;
	valorMobiliariaRealizado = 0.0;		
	
	descricaoContratual = "  Contratual";
	valorContratualPrevisao = 0.0;
	valorContratualPrevisaoAtualizada = 0.0;
	valorContratualRealizado = 0.0;		
	
	descricaoOperacaoCreditoMercadoExterno = " Operações de Crédito - Mercado Externo";
	valorOperacaoCreditoMercadoExternoPrevisao = 0.0;
	valorOperacaoCreditoMercadoExternoPrevisaoAtualizada = 0.0;
	valorOperacaoCreditoMercadoExternoRealizado = 0.0;

	descricaoMobiliariaExterno = "  Mobiliária";
	valorMobiliariaExternoPrevisao = 0.0;
	valorMobiliariaExternoPrevisaoAtualizada = 0.0;
	valorMobiliariaExternoRealizado = 0.0;		

	descricaoContratualExterno = "  Contratual";
	valorContratualExternoPrevisao = 0.0;
	valorContratualExternoPrevisaoAtualizada = 0.0;
	valorContratualExternoRealizado = 0.0;	
	
/*
FIM QUADRO
*/
/*QUADRO DA AMORTIZAÇÃO DA DIVIDA*/
// AMORTIZAÇÃO DA DÍVIDA / REFINANCIAMENTO (XIV)



descricaoAmortizacaoDividaInternaDividaMobiliaria = "  Dívida Mobiliária";
amortizacaoDividaInternaDividaMobiliariaDotacaoInicial  = 0.0;
amortizacaoDividaInternaDividaMobiliariaDotacaoAtualizada  = 0.0;
amortizacaoDividaInternaDividaMobiliariaEmpenhada  = 0.0;
amortizacaoDividaInternaDividaMobiliariaLiquidada  = 0.0;
amortizacaoDividaInternaDividaMobiliariaPaga  = 0.0;
amortizacaoDividaInternaDividaMobiliariaSaldoDotacao = 0.0;

descricaoAmortizacaoDividaInternaOutrasDividas = "  Outras Dívidas";
amortizacaoDividaInternaOutrasDividasDotacaoInicial  = 0.0;
amortizacaoDividaInternaOutrasDividasDotacaoAtualizada  = 0.0;
amortizacaoDividaInternaOutrasDividasEmpenhada  = 0.0;
amortizacaoDividaInternaOutrasDividasLiquidada  = 0.0;
amortizacaoDividaInternaOutrasDividasPaga  = 0.0;
amortizacaoDividaInternaOutrasDividasSaldoDotacao  = 0.0;

descricaoAmortizacaoDividaExternaDividaMobiliaria = "  Dívida Mobiliária";
amortizacaoDividaExternaDividaMobiliariaDotacaoInicial  = 0.0;
amortizacaoDividaExternaDividaMobiliariaDotacaoAtualizada  = 0.0;
amortizacaoDividaExternaDividaMobiliariaEmpenhada  = 0.0;
amortizacaoDividaExternaDividaMobiliariaLiquidada  = 0.0;
amortizacaoDividaExternaDividaMobiliariaPaga  = 0.0;
amortizacaoDividaExternaDividaMobiliariaSaldoDotacao  = 0.0;

descricaoAmortizacaoDividaExternaOutrasDividas = "  Outras Dívidas"
amortizacaoDividaExternaOutrasDividasDotacaoInicial  = 0.0;
amortizacaoDividaExternaOutrasDividasDotacaoAtualizada  = 0.0;
amortizacaoDividaExternaOutrasDividasEmpenhada  = 0.0;
amortizacaoDividaExternaOutrasDividasLiquidada  = 0.0;
amortizacaoDividaExternaOutrasDividasPaga  = 0.0;
amortizacaoDividaExternaOutrasDividasSaldoDotacao  = 0.0;

descricaoAmortizacaoDividaInterna = " Amortização da Dívida Interna";
amortizacaoDividaInternaDotacaoInicial = 0.0;
amortizacaoDividaInternaDotacaoAtualizada = 0.0;
amortizacaoDividaInternaEmpenhada = 0.0;
amortizacaoDividaInternaLiquidada = 0.0;
amortizacaoDividaInternaPaga = 0.0;
amortizacaoDividaInternaSaldoDotacao = 0.0;


descricaoAmortizacaoDividaExterna = " Amortização da Dívida Externa";
amortizacaoDividaExternaDotacaoInicial = 0.0;
amortizacaoDividaExternaDotacaoAtualizada = 0.0;
amortizacaoDividaExternaEmpenhada = 0.0;
amortizacaoDividaExternaLiquidada = 0.0;
amortizacaoDividaExternaPaga = 0.0;
amortizacaoDividaExternaSaldoDotacao = 0.0;


descricaoAmortizacaoDivida = "AMORTIZAÇÃO DA DÍVIDA / REFINANCIAMENTO (XIV)";
amortizacaoDividaDotacaoInicial = 0.0;
amortizacaoDividaDotacaoAtualizada = 0.0;
amortizacaoDividaEmpenhada = 0.0;
amortizacaoDividaLiquidada = 0.0;
amortizacaoDividaPaga = 0.0;
amortizacaoDividaSaldoDotacao = 0.0;


/**/
/*
VARIAVEIS SUBTOTAL RECEITA
*/
subTotalReceitaPrevisao = 0.0;
subTotalReceitaPrevisaoAtualizada = 0.0;
subTotalReceitaRealizada = 0.0;
subTotalReceitaSaldo = 0.0;
/*
FIM DAS VARIAVEIS
*/

// total quadro listaQuadroRestosNaoProcessados
totalRestosPagarNaoProcessadosEmExerciciosAnteriores = 0.0;
totalRestosPagarNaoProcessadosInscritosEm31Dezembro = 0.0;
totalRestosPagarNaoProcessadosLiquidados = 0.0;
totalRestosPagarNaoProcessadosPagos = 0.0;
totalRestosPagarNaoProcessadosCancelados = 0.0;
totalRestosPagarNaoProcessadosSaldoRestoNaoProcessado = 0.0;

//
totalRestosPagarNaoProcessadosLiquidadosInscritosEmExerciciosAnteriores = 0.0;
totalRestosPagarNaoProcessadosLiquidadosInscritosEm31Dezembro = 0.0;
totalRestosPagarNaoProcessadosLiquidadosPagos = 0.0;
totalRestosPagarNaoProcessadosLiquidadosCancelados = 0.0;
totalRestosPagarNaoProcessadosLiquidadosSaldoRPProcessados = 0.0;


/*
DEFIT (VII)
*/
defitDotacaoInicial = 0.0;
defitDotacaoAtualizada = 0.0;
defitDotacaoEmpenhada = 0.0;
// defitDotacaoLiquidada = 0.0;
// defitDotacaoPaga = 0.0;
defitSaldo = 0.0;

totalVIIPrevisao = 0.0;
totalVIIPrevisaoAtualizada = 0.0;
totalVIIRealizada = 0.0;
totalVIISaldo = 0.0;



/*
SUPERAVIT (XVI)
*/
superavitPrevisaoInicial = 0.0;
superavitPrevisaoAtualizada = 0.0;
superavitReceitasArealizadas = 0.0;
superavitSaldo = 0.0;

totalXVIIDotacaoInicial = 0.0;
totalXVIIdotacaoAtualizada = 0.0;
totalXVIIDotacaoEmpenhada = 0.0;
totalXVIIDotacaoLiquidada = 0.0;
totalXVIIDotacaoPaga = 0.0;
totalXVIISaldo = 0.0;


/*
RESERVA DE CONTIGENCIA E RESERVA DO RPPS
*/

descricaoReservaContigencia = "RESERVA DE CONTINGÊNCIA (XI)";
reservaContingenciaValorDotacaoInicial = 0.0;
reservaContingenciaValorDotacaoAtualizada = 0.0;
reservaContingenciaValorEmpenhado = 0.0;
reservaContingenciaValorLiquidado = 0.0;
reservaContingenciaValorPago = 0.0;


descricaoReservaRPPS = "RESERVA DO RPPS (XII)";
reservaRPPSValorDotacaoInicial = 0.0;
reservaRPPSValorDotacaoAtualizada = 0.0;
reservaRPPSValorEmpenhado = 0.0;
reservaRPPSValorLiquidado = 0.0;
reservaRPPSValorPago = 0.0;



/*
FIM 
*/


/*
QUADRO RECEITA ORÇAMENTÁRIA
*/

// Cria o mapa que ficarão salvos os dados a serem inseridos
  mapaReceitas = [:];
  
  // Configuração dos filtros da busca 
  se(consolidado == "S"){
  criteriosReceitas = "exercicio.ano = $p_exercicio" + 
    " and mes <= $p_mesFim"; 
	}senao{
		criteriosReceitas = "exercicio.ano = $p_exercicio and entidade.id in ($entidade)" + 
		" and mes <= $p_mesFim"; 
	}
  
  // Lista os campos necessários no retorno da busca
  camposReceitas = "receita.natureza(numero, descricao, tipo, nivel), valorPrevisto, valorAlteracao, valorRealizado, deducaoExercicio.deducaoReceita.descricao, recurso(numero, descricao), mes, entidade(id, nome), naturezaNivel1(id,numero, descricao, tipo), naturezaNivel2(id,numero, descricao, tipo), naturezaNivel3(id,numero, descricao, tipo), recurso.marcadores, receita.marcadores,";
  camposReceitas += "naturezaNivel4(id,numero, descricao, tipo),naturezaNivel5(id,numero, descricao, tipo),naturezaNivel6(id,numero, descricao, tipo),naturezaNivel7(id,numero, descricao, tipo),naturezaNivel8(id,numero, descricao, tipo),naturezaNivel9(id,numero, descricao, tipo),naturezaNivel10(id,numero, descricao, tipo)"
  
  // Faz a ordenação do resultado da busca
  ordenacaoReceitas = "receita.natureza.numero asc, deducaoExercicio.id desc, recurso.id asc";
  
  // Faz a busca propriamente dita
  bReceitas = Dados.contabilidade
  .v1
  .movimentacaoBalanceteMensalReceita
  .busca(criterio: criteriosReceitas,
         campos: camposReceitas,
         ordenacao: ordenacaoReceitas);
  
  // codInstituicao  = 1;  
  // codPlanilha     = 1;
  
  // Loop com os dados retornados pela busca
  percorrer(bReceitas){ bR ->
	geraOperacaoCredito = "true";
	// regra para não gerar dentro do quadro de receitas valor para as mascaras de natureza da receita 211101,211406,212201,212307
	se(bR.receita.natureza.numero.subTexto(0,6) == "211101" || bR.receita.natureza.numero.subTexto(0,6) == "211406" || 
		bR.receita.natureza.numero.subTexto(0,6) == "212201" || bR.receita.natureza.numero.subTexto(0,6) == "212307"){
		geraOperacaoCredito = "false"
	}
  
  
    // Percorre cada nível da linha do balancete da receita
	//percorrer(de: 1, ate: 3) { i -> // alterado para funcionar no segundo nível conforme conversar com allan
    percorrer(de: 1, ate: demonstracaoNivel) { i ->
	 // verifica se o registro em questão vai gerar valor para a linha Operação de Crédito
	 se(geraOperacaoCredito == "false"){parar();}
	  // continuar a geração das linhas
      se(i == 1) {
		se(bR.naturezaNivel1.id == 0){
			continuar();
		}senao{
			switch(bR.naturezaNivel1.numero != nulo){     
				case(bR.naturezaNivel1.numero.subTexto(0,1) == "1") : descNatureza = "Receitas Correntes (I)"  
			break         
				case(bR.naturezaNivel1.numero.subTexto(0,1) == "2") : descNatureza = "Receitas de Capital (II)"  
			break   
			default:
			descNatureza = "Receitas Correntes (I)"
			}
		}
		numeroNatureza = bR.naturezaNivel1.numero; 
		subTotalReceitaPrevisao = subTotalReceitaPrevisao + bR.valorPrevisto;
		subTotalReceitaPrevisaoAtualizada = subTotalReceitaPrevisaoAtualizada + (bR.valorAlteracao +  bR.valorPrevisto);
		subTotalReceitaRealizada = subTotalReceitaRealizada + bR.valorRealizado;
		subTotalReceitaSaldo =  subTotalReceitaSaldo + (bR.valorRealizado - (bR.valorAlteracao +  bR.valorPrevisto));
	  }
      se(i == 2 ) {
		se(bR.naturezaNivel2.id == 0){continuar();}senao{numeroNatureza = bR.naturezaNivel2.numero; descNatureza   = Caracteres.repetir(" ", 2) + bR.naturezaNivel2.descricao; }
	  }
      se(i == 3) {
		se(bR.naturezaNivel3.id == 0){continuar();}senao{numeroNatureza = bR.naturezaNivel3.numero; descNatureza   = Caracteres.repetir(" ", 4) + bR.naturezaNivel3.descricao;}
	  }
      se(i == 4) {
		se(bR.naturezaNivel4.id == 0){continuar();}senao{numeroNatureza = bR.naturezaNivel4.numero; descNatureza   = Caracteres.repetir(" ", 6) + bR.naturezaNivel4.descricao;}
	  }
      se(i == 5) {
		se(bR.naturezaNivel5.id == 0){continuar();}senao{numeroNatureza = bR.naturezaNivel5.numero; descNatureza   = Caracteres.repetir(" ", 8) + bR.naturezaNivel5.descricao;}
	  }
      se(i == 6) {
		se(bR.naturezaNivel6.id == 0){continuar();}senao{numeroNatureza = bR.naturezaNivel6.numero; descNatureza   = Caracteres.repetir(" ", 10) + bR.naturezaNivel6.descricao;}
	  }
      se(i == 7) {
		se(bR.naturezaNivel7.id == 0){continuar();}senao{numeroNatureza = bR.naturezaNivel7.numero; descNatureza   = Caracteres.repetir(" ", 12) + bR.naturezaNivel7.descricao;}
	  }
      se(i == 8) {
		se(bR.naturezaNivel8.id == 0){continuar();}senao{numeroNatureza = bR.naturezaNivel8.numero; descNatureza   = Caracteres.repetir(" ", 14) + bR.naturezaNivel8.descricao;}
	  }
      se(i == 9) {
		se(bR.naturezaNivel9.id == 0){continuar();}senao{numeroNatureza = bR.naturezaNivel9.numero; descNatureza   = Caracteres.repetir(" ", 16) + bR.naturezaNivel9.descricao;}
	  }
      se(i == 10) {
		se(bR.naturezaNivel10.id == 0){continuar();}senao{numeroNatureza = bR.naturezaNivel10.numero; descNatureza   = Caracteres.repetir(" ", 18) + bR.naturezaNivel10.descricao;}
	  }
      // Calcula os valores necessários
      valorPrevisao = bR.valorPrevisto;
	  valorAlteracao = bR.valorAlteracao;
      valorReceitas = bR.valorRealizado;
	  valorPrevisaoAtualizada = 0.0; // zerando a variavel a cada passada
	  valorPrevisaoAtualizada = (valorPrevisao + valorAlteracao);
      
	  // Cria o agrupador do mapa
      grupo = [
        numeroNatureza: numeroNatureza,
		descricaoNatureza: descNatureza
      ]; 
      
      // Trata os valores do grupo, esperando primeira ocorrência
      se(mapaReceitas[grupo]) {
        mapaReceitas[grupo] = [
          descNatureza: descNatureza,
          valorPrevisao: mapaReceitas[grupo].valorPrevisao + valorPrevisao,
		  valorPrevisaoAtualizada : mapaReceitas[grupo].valorPrevisaoAtualizada  + valorPrevisaoAtualizada,
          valorRealizado: mapaReceitas[grupo].valorRealizado + valorReceitas
        ];
      } senao {
        mapaReceitas[grupo] = [
          descNatureza: descNatureza,
          valorPrevisao: valorPrevisao,
		  valorPrevisaoAtualizada : valorPrevisaoAtualizada,
          valorRealizado: valorReceitas
        ];    
      }  
    }
	/*
	QUADRO DO REFINANCIAMENTO
	*/

// Operações de Crédito - Mercado Interno
	// Mobiliária
	 se(bR.receita.natureza.numero.subTexto(0,8) == "21110021"){
		valorMobiliariaPrevisao = valorMobiliariaPrevisao + bR.valorPrevisto;
		valorMobiliariaPrevisaoAtualizada = valorMobiliariaPrevisaoAtualizada + (bR.valorAlteracao + bR.valorPrevisto);
		valorMobiliariaRealizado = valorMobiliariaRealizado + bR.valorRealizado;
	 }
	// Contratual
	 se(bR.receita.natureza.numero.subTexto(0,8) == "21180161"){
		valorContratualPrevisao = valorContratualPrevisao + bR.valorPrevisto;
		valorContratualPrevisaoAtualizada = valorContratualPrevisaoAtualizada + (bR.valorAlteracao + bR.valorPrevisto);
		valorContratualRealizado = valorContratualRealizado + bR.valorRealizado ;
	 }	
// Operações de Crédito - Mercado Externo
	// Mobiliária
	se(bR.receita.natureza.numero.subTexto(0,8) == "21210021"){
		valorOperacaoCreditoMercadoExternoPrevisao = valorOperacaoCreditoMercadoExternoPrevisao + bR.valorPrevisto ;
		valorOperacaoCreditoMercadoExternoPrevisaoAtualizada = valorOperacaoCreditoMercadoExternoPrevisaoAtualizada + (bR.valorAlteracao + bR.valorPrevisto);
		valorOperacaoCreditoMercadoExternoRealizado = valorOperacaoCreditoMercadoExternoRealizado + bR.valorRealizado ; 
	}		
	// Contratual
	se(bR.receita.natureza.numero.subTexto(0,8) == "21280161"){
		valorMobiliariaExternoPrevisao = valorMobiliariaExternoPrevisao +  bR.valorPrevisto ;
		valorMobiliariaExternoPrevisaoAtualizada = valorMobiliariaExternoPrevisaoAtualizada + (bR.valorAlteracao + bR.valorPrevisto);
		valorMobiliariaExternoRealizado = valorMobiliariaExternoRealizado + bR.valorRealizado ;
	}		
	
	/*
	FIM DO QUADRO
	*/
	
  }
  
// TOTALIZADORES DO QUADRO DE REFINANCIAMENTO

valorOperacaoCreditoMercadoInternoPrevisao = (valorMobiliariaPrevisao + valorContratualPrevisao );
valorOperacaoCreditoMercadoInternoPrevisaoAtualizada  = (valorMobiliariaPrevisaoAtualizada + valorContratualPrevisaoAtualizada);
valorOperacaoCreditoMercadoInternoRealizado  = (valorMobiliariaRealizado + valorContratualRealizado);
valorContratualExternoPrevisao = (valorOperacaoCreditoMercadoExternoPrevisao + valorMobiliariaExternoPrevisao);
valorContratualExternoPrevisaoAtualizada = (valorOperacaoCreditoMercadoExternoPrevisaoAtualizada + valorMobiliariaExternoPrevisaoAtualizada);
valorContratualExternoRealizado = (valorOperacaoCreditoMercadoExternoRealizado + valorMobiliariaExternoRealizado);
valorOperacaoCreditoPrevisao  = (valorOperacaoCreditoMercadoInternoPrevisao + valorContratualExternoPrevisao);
valorOperacaoCreditoPrevisaoAtualizada  = (valorOperacaoCreditoMercadoInternoPrevisaoAtualizada +valorContratualExternoPrevisaoAtualizada );
valorOperacaoCreditoRealizado  = (valorOperacaoCreditoMercadoInternoRealizado + valorContratualExternoRealizado);

// FIM DOS TOTALIZADORES


// LISTA DO QUADRO DE RECEITAS ORÇAMENTÁRIAS 
	
 listaBalancoOrcamentarioReceitas = [];
 // Escreve os valores deduzidos no .csv
  mapaReceitas.each{ k, v ->
	listaBalancoOrcamentarioReceitas << [
			numeroNatureza : k.numeroNatureza ,
			descricaoNatureza : k.descricaoNatureza , 
			valorPrevisao : v.valorPrevisao ,
			valorPrevisaoAtualizada : v.valorPrevisaoAtualizada ,
			valorRealizado : v.valorRealizado ,
			saldoTotalReceita : (v.valorRealizado - v.valorPrevisaoAtualizada)
	];
  }
  
// LISTA DO QUADRO OPERAÇÃO DE CREDITO / REFINANCIAMENTO (IV)
listaOperacaoCreditoRefinanciamento = [];
listaOperacaoCreditoRefinanciamento << [posicao:1 ,descricao : descricaoOperacaoCredito , valorPrevisao : valorOperacaoCreditoPrevisao ,	valorPrevisaoAtualizada :  valorOperacaoCreditoPrevisaoAtualizada , valorRealizado: valorOperacaoCreditoRealizado,saldoTotal :  (valorOperacaoCreditoRealizado - valorOperacaoCreditoPrevisaoAtualizada ) ];
listaOperacaoCreditoRefinanciamento << [posicao:2 ,descricao : descricaoOperacaoCreditoMercadoInterno, valorPrevisao : valorOperacaoCreditoMercadoInternoPrevisao  , 	valorPrevisaoAtualizada : valorOperacaoCreditoMercadoInternoPrevisaoAtualizada , valorRealizado : valorOperacaoCreditoMercadoInternoRealizado, saldoTotal :  (valorOperacaoCreditoMercadoInternoRealizado - valorOperacaoCreditoMercadoInternoPrevisaoAtualizada ) ];
listaOperacaoCreditoRefinanciamento << [posicao:3 ,descricao : descricaoMobiliaria , valorPrevisao : valorMobiliariaPrevisao , 	valorPrevisaoAtualizada:  valorMobiliariaPrevisaoAtualizada  , valorRealizado : valorMobiliariaRealizado , saldoTotal :  (valorMobiliariaRealizado - valorMobiliariaPrevisaoAtualizada ) ];
listaOperacaoCreditoRefinanciamento << [posicao:4 ,descricao : descricaoContratual , valorPrevisao : valorContratualPrevisao , 	valorPrevisaoAtualizada :  valorContratualPrevisaoAtualizada ,valorRealizado : valorContratualRealizado  , saldoTotal :  (valorContratualRealizado - valorContratualPrevisaoAtualizada ) ];
listaOperacaoCreditoRefinanciamento << [posicao:5 ,descricao : descricaoOperacaoCreditoMercadoExterno, valorPrevisao : valorOperacaoCreditoMercadoExternoPrevisao , 	valorPrevisaoAtualizada : valorOperacaoCreditoMercadoExternoPrevisaoAtualizada , valorRealizado : valorOperacaoCreditoMercadoExternoRealizado, saldoTotal :  (valorOperacaoCreditoMercadoExternoRealizado -  valorOperacaoCreditoMercadoExternoPrevisaoAtualizada) ];
listaOperacaoCreditoRefinanciamento << [posicao:6 ,descricao : descricaoMobiliariaExterno ,valorPrevisao : valorMobiliariaExternoPrevisao , 	valorPrevisaoAtualizada : valorMobiliariaExternoPrevisaoAtualizada , valorRealizado : valorMobiliariaExternoRealizado, saldoTotal :  (valorMobiliariaExternoRealizado - valorMobiliariaExternoPrevisaoAtualizada )  ];
listaOperacaoCreditoRefinanciamento << [posicao:7 ,descricao : descricaoContratualExterno , valorPrevisao : valorContratualExternoPrevisao  , 	valorPrevisaoAtualizada : valorContratualExternoPrevisaoAtualizada , valorRealizado : valorContratualExternoRealizado, saldoTotal :  (valorContratualExternoRealizado -  valorContratualExternoPrevisaoAtualizada)  ];

/*
FIM DO QUADRO DE RECEITAS ORÇAMENTÁRIAS
*/  

/*SUB TOTAL COM REFINANCIAMENTO*/

subTotalRefinanciamentoPrevisao =  subTotalReceitaPrevisao + valorOperacaoCreditoPrevisao;
subTotalRefinanciamentoPrevisaoAtualizada = subTotalReceitaPrevisaoAtualizada + valorOperacaoCreditoPrevisaoAtualizada ;
subTotalRefinanciamentoRealizada = subTotalReceitaRealizada + valorOperacaoCreditoRealizado;
subTotalRefinanciamentoSaldo = subTotalReceitaSaldo + (valorOperacaoCreditoRealizado - valorOperacaoCreditoPrevisaoAtualizada);

/* FIM DO SUBTOTAL */


/*
QUADRO DAS DESPESAS ORCAMENTARIAS 
*/
  // Cria o mapa que ficarão salvos os dados a serem inseridos
  mapaDespesas = [:];
  // Configuração dos filtros da busca 
	se(consolidado == "S"){
		criteriosDespesas = "exercicio.ano = $p_exercicio and mes <= $p_mesFim" 
	}senao{
		criteriosDespesas = "exercicio.ano = $p_exercicio and entidade.id in ($entidade) and mes <= $p_mesFim" 
	}
  
  // Cria variável organizando a ordenação da busca na fonte de balancete de despesa
  //ordenacaoBalDespesa = "entidade.id, despesa.organograma.numero, despesa.funcao.numero, despesa.subfuncao.numero, despesa.programa.numero, despesa.acao.numero, despesa.natureza.numero,  recurso.numero asc";
  ordenacaoBalDespesa = "despesa.natureza.numero asc";
    // Campos que serão lidos do balancete de despesas
  camposBalDespesa = "entidade.nome,empenho.numeroCadastro.numero,despesa.numero, despesa.organograma(numero, descricao), despesa.funcao(numero, descricao), despesa.subfuncao(numero, descricao), despesa.programa(numero, descricao), despesa.acao(numero, descricao), despesa.natureza(numero, descricao), recurso(numero, descricao), valorPrevisto, valorAlteracao, valorBloqueado, valorEmpenhado, valorEmLiquidado, valorLiquidado, valorPago, mes, tipoRegistro, despesa.natureza.nivel, naturezaNivel1(id,numero, nivel, descricao), naturezaNivel2(id,numero, nivel, descricao), empenho.marcadores, recurso.marcadores, despesa.marcadores, empenho.natureza(numero,nivel), empenho.entidade.nome, empenho.exercicio.ano, empenho(data, valor, numero)";
    // Objeto de busca na fonte de balancetes de despesa
  movimentacaoDespesa = Dados.contabilidade
  .v1
  .movimentacaoBalanceteMensalDespesa
  .busca(criterio: criteriosDespesas, 
         campos: camposBalDespesa,
         ordenacao: ordenacaoBalDespesa);
		 
	// variaveis par ao subtotal da despesa
	subTotalDespesaDotacaoInicial = 0.0;
	subTotalDespesaDotacaoAtualizada = 0.0;
	subTotalDespesaEmpenhada = 0.0;
	subTotalDespesaLiquidada = 0.0;
	subTotalDespesaPaga = 0.0;
	subTotalDespesaSaldoDotacao = 0.0;
	
  percorrer(movimentacaoDespesa){ mD ->
  
    numeroSubfuncao = mD.despesa.subfuncao.numero;      
	valorDotacaoInicial = mD.valorPrevisto?:0.0;
    valorDotacaoAtualizada = (mD.valorPrevisto + mD.valorAlteracao)?:0.0; 
    valorEmpenhado = mD.valorEmpenhado?:0.0;
    valorLiquidado = mD.valorLiquidado?:0.0;
    valorPago = mD.valorPago?:0.0;
	despesaFuncao =  mD.despesa.funcao.numero; 
	despesaSubFuncao = mD.despesa.subfuncao.numero; 
	
	geraAmortizacaoDivida = "true";
	// regra para não gerar dentro do quadro de despesas 
	se(mD.despesa.natureza.numero.subTexto(0,2) == "46" && 
		(mD.despesa.natureza.numero.subTexto(4,2) == "76" || mD.despesa.natureza.numero.subTexto(4,2) == "77" ) && 
		despesaFuncao == 28 && 
		(despesaSubFuncao == 841 || despesaSubFuncao == 842 || despesaSubFuncao == 843 || despesaSubFuncao == 844)){
		geraAmortizacaoDivida = "false"
	}
	
	// GERA DADOS PARA O RESERVA DE CONTIGENCIA OU RESERVA DO RPPS
	
	se(mD.naturezaNivel2.numero.subTexto(0,2) == "99"){
		se(despesaFuncao == 99 && despesaSubFuncao == 999){
			reservaContingenciaValorDotacaoInicial = reservaContingenciaValorDotacaoInicial + valorDotacaoInicial;
			reservaContingenciaValorDotacaoAtualizada = reservaContingenciaValorDotacaoAtualizada + valorDotacaoAtualizada;
			reservaContingenciaValorEmpenhado = reservaContingenciaValorEmpenhado + valorEmpenhado;
			reservaContingenciaValorLiquidado = reservaContingenciaValorLiquidado + valorLiquidado;
			reservaContingenciaValorPago = reservaContingenciaValorPago + valorPago;
		}senao{
			se(despesaFuncao == 99 && despesaSubFuncao == 997){
				reservaRPPSValorDotacaoInicial = reservaRPPSValorDotacaoInicial + valorDotacaoInicial;
				reservaRPPSValorDotacaoAtualizada = reservaRPPSValorDotacaoAtualizada + valorDotacaoAtualizada;
				reservaRPPSValorEmpenhado = reservaRPPSValorEmpenhado + valorEmpenhado;
				reservaRPPSValorLiquidado = reservaRPPSValorLiquidado + valorLiquidado;
				reservaRPPSValorPago = reservaRPPSValorPago + valorPago;
			}
		}
	}
	
	// FIM DAS RESERVAS 
	
	
    // Feito dessa maneira para possibilitar gerar os níveis sintéticos para analise.
	percorrer(de: 1, ate: 2){ i ->
	 // verifica se o registro em questão vai gerar valor para a linha Operação de Crédito
	 se(geraAmortizacaoDivida == "false" || mD.naturezaNivel1.numero.subTexto(0,1) == "9"){parar();}
	 
      se(i == 1) {
		se(mD.naturezaNivel1.id == 0){
			continuar();
		}senao{
			switch(mD.naturezaNivel1.numero != nulo){     
				case(mD.naturezaNivel1.numero.subTexto(0,1) == "3") : descNatureza = "DESPESAS CORRENTES (IX)"  
			break         
				case(mD.naturezaNivel1.numero.subTexto(0,1) == "4") : descNatureza = "DESPESAS DE CAPITAL (X)"  
			break   
			default:
			descNatureza = "RESERVA DE CONTINGÊNCIA (XI)"
			}
		}
		numeroNatureza = mD.naturezaNivel1.numero; 
		// alimentando as variaveis do subtotal do quadro de despesas 
		subTotalDespesaDotacaoInicial = subTotalDespesaDotacaoInicial + valorDotacaoInicial;
		subTotalDespesaDotacaoAtualizada = subTotalDespesaDotacaoAtualizada + valorDotacaoAtualizada;
		subTotalDespesaEmpenhada = subTotalDespesaEmpenhada + valorEmpenhado;
		subTotalDespesaLiquidada =  subTotalDespesaLiquidada + valorLiquidado;
		subTotalDespesaPaga = subTotalDespesaPaga + valorPago;
		subTotalDespesaSaldoDotacao = subTotalDespesaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);
      }
      se(i == 2) {
        se(mD.naturezaNivel2.id == 0){continuar();}senao{numeroNatureza = mD.naturezaNivel2.numero; descNatureza = Caracteres.repetir(" ", 2) + mD.naturezaNivel2.descricao;}
      } 
		
		grupo = [
			numeroNatureza : numeroNatureza,
			descricaoNatureza : descNatureza
		];
		
		// Atribui o valor e incremenda os dados do grupo
		se(mapaDespesas[grupo]){
		  mapaDespesas[grupo] = [
			dotacaoInicial : mapaDespesas[grupo].dotacaoInicial + valorDotacaoInicial,
			dotacaoAtualizada: mapaDespesas[grupo].dotacaoAtualizada + valorDotacaoAtualizada,
			despesasEmpenhadas: mapaDespesas[grupo].despesasEmpenhadas + valorEmpenhado,
			despesasLiquidadas: mapaDespesas[grupo].despesasLiquidadas + valorLiquidado,
			despesasPagas: mapaDespesas[grupo].despesasPagas + valorPago
		  ];     
		}senao{
		  mapaDespesas[grupo] = [
			dotacaoInicial : valorDotacaoInicial,
			dotacaoAtualizada: valorDotacaoAtualizada,
			despesasEmpenhadas: valorEmpenhado,
			despesasLiquidadas: valorLiquidado,
			despesasPagas: valorPago
		  ];
		}  
	}
	
//Amortização da Dívida / Refinanciamento (XIV) 
		//Dívida Mobiliária 
		se(mD.despesa.natureza.numero.subTexto(0,2) == "46" && mD.despesa.natureza.numero.subTexto(4,2) == "76" && despesaFuncao == 28 && despesaSubFuncao in [841,843]){
			amortizacaoDividaInternaDividaMobiliariaDotacaoInicial = amortizacaoDividaInternaDividaMobiliariaDotacaoInicial + valorDotacaoInicial;
			amortizacaoDividaInternaDividaMobiliariaDotacaoAtualizada = amortizacaoDividaInternaDividaMobiliariaDotacaoAtualizada + valorDotacaoAtualizada;
			amortizacaoDividaInternaDividaMobiliariaEmpenhada = amortizacaoDividaInternaDividaMobiliariaEmpenhada + valorEmpenhado;
			amortizacaoDividaInternaDividaMobiliariaLiquidada = amortizacaoDividaInternaDividaMobiliariaLiquidada + valorLiquidado;
			amortizacaoDividaInternaDividaMobiliariaPaga = amortizacaoDividaInternaDividaMobiliariaPaga + valorPago;
			amortizacaoDividaInternaDividaMobiliariaSaldoDotacao = amortizacaoDividaInternaDividaMobiliariaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);
			
			//Amortização da Dívida Interna 
			amortizacaoDividaInternaDotacaoInicial = amortizacaoDividaInternaDotacaoInicial + valorDotacaoInicial;
			amortizacaoDividaInternaDotacaoAtualizada = amortizacaoDividaInternaDotacaoAtualizada + valorDotacaoAtualizada;
			amortizacaoDividaInternaEmpenhada = amortizacaoDividaInternaEmpenhada + valorEmpenhado;
			amortizacaoDividaInternaLiquidada = amortizacaoDividaInternaLiquidada + valorLiquidado;
			amortizacaoDividaInternaPaga = amortizacaoDividaInternaPaga + valorPaga;
			amortizacaoDividaInternaSaldoDotacao =  amortizacaoDividaInternaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);
		}
		//Outras Dívidas 
		se(mD.despesa.natureza.numero.subTexto(0,2) == "46" && mD.despesa.natureza.numero.subTexto(4,2) == "77" && despesaFuncao == 28 && despesaSubFuncao in [841,843]){
			amortizacaoDividaInternaOutrasDividasDotacaoInicial = amortizacaoDividaInternaOutrasDividasDotacaoInicial + valorDotacaoInicial;
			amortizacaoDividaInternaOutrasDividasDotacaoAtualizada = amortizacaoDividaInternaOutrasDividasDotacaoAtualizada + valorDotacaoAtualizada;
			amortizacaoDividaInternaOutrasDividasEmpenhada = amortizacaoDividaInternaOutrasDividasEmpenhada + valorEmpenhado;
			amortizacaoDividaInternaOutrasDividasLiquidada = amortizacaoDividaInternaOutrasDividasLiquidada + valorLiquidado;
			amortizacaoDividaInternaOutrasDividasPaga = amortizacaoDividaInternaOutrasDividasPaga + valorPago;
			amortizacaoDividaInternaOutrasDividasSaldoDotacao = amortizacaoDividaInternaOutrasDividasSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);
			
			//Amortização da Dívida Interna 
			amortizacaoDividaInternaDotacaoInicial = amortizacaoDividaInternaDotacaoInicial + valorDotacaoInicial;
			amortizacaoDividaInternaDotacaoAtualizada = amortizacaoDividaInternaDotacaoAtualizada + valorDotacaoAtualizada;
			amortizacaoDividaInternaEmpenhada = amortizacaoDividaInternaEmpenhada + valorEmpenhado;
			amortizacaoDividaInternaLiquidada = amortizacaoDividaInternaLiquidada + valorLiquidado;
			amortizacaoDividaInternaPaga = amortizacaoDividaInternaPaga + valorPaga;
			amortizacaoDividaInternaSaldoDotacao =  amortizacaoDividaInternaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);

		}		
		//Dívida Mobiliária 
		se(mD.despesa.natureza.numero.subTexto(0,2) == "46" && mD.despesa.natureza.numero.subTexto(4,2) == "76" && despesaFuncao == 28 && despesaSubFuncao in [842,844]){
			amortizacaoDividaExternaDividaMobiliariaDotacaoInicial = amortizacaoDividaInternaDividaMobiliariaDotacaoInicial + valorDotacaoInicial;
			amortizacaoDividaExternaDividaMobiliariaDotacaoAtualizada = amortizacaoDividaInternaDividaMobiliariaDotacaoAtualizada + valorDotacaoAtualizada;
			amortizacaoDividaExternaDividaMobiliariaEmpenhada = amortizacaoDividaInternaDividaMobiliariaEmpenhada + valorEmpenhado;
			amortizacaoDividaExternaDividaMobiliariaLiquidada = amortizacaoDividaInternaDividaMobiliariaLiquidada + valorLiquidado;
			amortizacaoDividaExternaDividaMobiliariaPaga = amortizacaoDividaInternaDividaMobiliariaPaga + valorPago;
			amortizacaoDividaExternaDividaMobiliariaSaldoDotacao =  amortizacaoDividaExternaDividaMobiliariaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);
			
			//Amortização da Dívida Externa 
			amortizacaoDividaExternaDotacaoInicial = amortizacaoDividaExternaDotacaoInicial + valorDotacaoInicial;
			amortizacaoDividaExternaDotacaoAtualizada = amortizacaoDividaExternaDotacaoAtualizada + valorDotacaoAtualizada;
			amortizacaoDividaExternaEmpenhada = amortizacaoDividaExternaEmpenhada + valorEmpenhado;
			amortizacaoDividaExternaLiquidada = amortizacaoDividaExternaLiquidada + valorLiquidado;
			amortizacaoDividaExternaPaga = amortizacaoDividaExternaPaga + valorPaga;
			amortizacaoDividaExternaSaldoDotacao = amortizacaoDividaExternaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);
		}
		//Outras Dívidas
		se(mD.despesa.natureza.numero.subTexto(0,2) == "46" && mD.despesa.natureza.numero.subTexto(4,2) == "77" && despesaFuncao == 28 && despesaSubFuncao in [842,844]){
			amortizacaoDividaExternaOutrasDividasDotacaoInicial = amortizacaoDividaExternaOutrasDividasDotacaoInicial + valorDotacaoInicial;
			amortizacaoDividaExternaOutrasDividasDotacaoAtualizada = amortizacaoDividaExternaOutrasDividasDotacaoAtualizada + valorDotacaoAtualizada;
			amortizacaoDividaExternaOutrasDividasEmpenhada = amortizacaoDividaExternaOutrasDividasEmpenhada + valorEmpenhado;
			amortizacaoDividaExternaOutrasDividasLiquidada = amortizacaoDividaExternaOutrasDividasLiquidada + valorLiquidado;
			amortizacaoDividaExternaOutrasDividasPaga = amortizacaoDividaExternaOutrasDividasPaga + valorPago;
			amortizacaoDividaExternaOutrasDividasSaldoDotacao =  amortizacaoDividaExternaOutrasDividasSaldoDotacao  + (valorDotacaoAtualizada - valorEmpenhado);

			//Amortização da Dívida Externa 
			amortizacaoDividaExternaDotacaoInicial = amortizacaoDividaExternaDotacaoInicial + valorDotacaoInicial;
			amortizacaoDividaExternaDotacaoAtualizada = amortizacaoDividaExternaDotacaoAtualizada + valorDotacaoAtualizada;
			amortizacaoDividaExternaEmpenhada = amortizacaoDividaExternaEmpenhada + valorEmpenhado;
			amortizacaoDividaExternaLiquidada = amortizacaoDividaExternaLiquidada + valorLiquidado;
			amortizacaoDividaExternaPaga = amortizacaoDividaExternaPaga + valorPaga;
			amortizacaoDividaExternaSaldoDotacao = amortizacaoDividaExternaSaldoDotacao + (valorDotacaoAtualizada - valorEmpenhado);
		}
		


	// setando zero para as variaveis de valores
	valorDotacaoInicial = 0.0;
    valorDotacaoAtualizada = 0.0;
    valorEmpenhado = 0.0;
    valorLiquidado = 0.0;
    valorPago = 0.0;
 }
 
// TOTAL DO QUADRO AMORTIZAÇÃO DA DIVIDA
amortizacaoDividaDotacaoInicial = amortizacaoDividaExternaDotacaoInicial + amortizacaoDividaInternaDotacaoInicial
amortizacaoDividaDotacaoAtualizada = amortizacaoDividaExternaDotacaoAtualizada + amortizacaoDividaInternaDotacaoAtualizada 
amortizacaoDividaEmpenhada = amortizacaoDividaExternaEmpenhada + amortizacaoDividaInternaEmpenhada 
amortizacaoDividaLiquidada = amortizacaoDividaExternaLiquidada + amortizacaoDividaInternaLiquidada 
amortizacaoDividaPaga = amortizacaoDividaExternaPaga + amortizacaoDividaInternaPaga 
amortizacaoDividaSaldoDotacao = amortizacaoDividaExternaSaldoDotacao + amortizacaoDividaInternaSaldoDotacao 
 
 
// SUBTOTAL DA DESPESA E SUB TOTAL DA AMORTIZAÇÃO DA DIVIDA

// LISTA DO QUADRO AMORTIZAÇÃO DA DÍVIDA / REFINANCIAMENTO (XIV)
listaAmortizacaoDivida = [];
listaAmortizacaoDivida << [posicao:1 ,descricao : descricaoAmortizacaoDivida , valorDotacaoInicial : amortizacaoDividaDotacaoInicial ,	valorDotacaoAtualizada : amortizacaoDividaDotacaoAtualizada , valorEmpenhado: amortizacaoDividaEmpenhada ,valorLiquidado : amortizacaoDividaLiquidada ,valorPago : amortizacaoDividaPaga ,valorSaldoDotacao :  amortizacaoDividaSaldoDotacao];
listaAmortizacaoDivida << [posicao:2 ,descricao : descricaoAmortizacaoDividaInterna , valorDotacaoInicial : amortizacaoDividaInternaDotacaoInicial  ,	valorDotacaoAtualizada : amortizacaoDividaInternaDotacaoAtualizada  , valorEmpenhado: amortizacaoDividaInternaEmpenhada ,valorLiquidado : amortizacaoDividaInternaLiquidada ,valorPago : amortizacaoDividaInternaPaga ,valorSaldoDotacao : amortizacaoDividaInternaSaldoDotacao ];
listaAmortizacaoDivida << [posicao:3 ,descricao : descricaoAmortizacaoDividaInternaDividaMobiliaria , valorDotacaoInicial : amortizacaoDividaInternaDividaMobiliariaDotacaoInicial ,	valorDotacaoAtualizada : amortizacaoDividaInternaDividaMobiliariaDotacaoAtualizada , valorEmpenhado: amortizacaoDividaInternaDividaMobiliariaEmpenhada ,valorLiquidado : amortizacaoDividaInternaDividaMobiliariaLiquidada ,valorPago : amortizacaoDividaInternaDividaMobiliariaPaga ,valorSaldoDotacao : amortizacaoDividaInternaDividaMobiliariaSaldoDotacao ];
listaAmortizacaoDivida << [posicao:4 ,descricao : descricaoAmortizacaoDividaInternaOutrasDividas , valorDotacaoInicial : amortizacaoDividaInternaOutrasDividasDotacaoInicial ,	valorDotacaoAtualizada : amortizacaoDividaInternaOutrasDividasDotacaoAtualizada , valorEmpenhado: amortizacaoDividaInternaOutrasDividasEmpenhada ,valorLiquidado : amortizacaoDividaInternaOutrasDividasLiquidada ,valorPago : amortizacaoDividaInternaOutrasDividasPaga ,valorSaldoDotacao : amortizacaoDividaInternaOutrasDividasSaldoDotacao ];
listaAmortizacaoDivida << [posicao:5 ,descricao : descricaoAmortizacaoDividaExterna , valorDotacaoInicial : amortizacaoDividaExternaDotacaoInicial ,	valorDotacaoAtualizada : amortizacaoDividaExternaDotacaoAtualizada , valorEmpenhado: amortizacaoDividaExternaEmpenhada,valorLiquidado : amortizacaoDividaExternaLiquidada ,valorPago : amortizacaoDividaExternaPaga ,valorSaldoDotacao : amortizacaoDividaExternaSaldoDotacao ];
listaAmortizacaoDivida << [posicao:6 ,descricao : descricaoAmortizacaoDividaExternaDividaMobiliaria , valorDotacaoInicial : amortizacaoDividaExternaDividaMobiliariaDotacaoInicial , valorDotacaoAtualizada : amortizacaoDividaExternaDividaMobiliariaDotacaoAtualizada , valorEmpenhado: amortizacaoDividaExternaDividaMobiliariaEmpenhada ,valorLiquidado : amortizacaoDividaExternaDividaMobiliariaLiquidada ,valorPago : amortizacaoDividaExternaDividaMobiliariaPaga,valorSaldoDotacao : amortizacaoDividaExternaDividaMobiliariaSaldoDotacao ];
listaAmortizacaoDivida << [posicao:7 ,descricao : descricaoAmortizacaoDividaExternaOutrasDividas , valorDotacaoInicial : amortizacaoDividaExternaOutrasDividasDotacaoInicial ,	valorDotacaoAtualizada : amortizacaoDividaExternaOutrasDividasDotacaoAtualizada  , valorEmpenhado: amortizacaoDividaExternaOutrasDividasEmpenhada ,valorLiquidado : amortizacaoDividaExternaOutrasDividasLiquidada ,valorPago : amortizacaoDividaExternaOutrasDividasPaga ,valorSaldoDotacao : amortizacaoDividaExternaOutrasDividasSaldoDotacao ];
// listaAmortizacaoDivida << [posicao:8 ,descricao :  , valorDotacaoInicial :  ,	valorDotacaoAtualizada  , valorEmpenhado: ,valorLiquidado :  ,valorPago : ,valorSaldoDotacao :  ];



// QUADROS DO RESTO A PAGAR


se(p_mesFim == 12){
	dataCriterioRestos = "$p_exercicio-12-31";
}senao{
	dataCriterioRestos = (Datas.data(p_exercicio,(p_mesFim+1),1) - 1).formatar("yyyy-MM-dd");
}

dataCriterioInicial = Datas.data(p_exercicio,1,1).formatar("yyyy-MM-dd");

//FIM DOS ARGUMENTOS
	// declarando o mapa de restos a pagar
    mapaRestosPagarNaoProcessados = [:];
	mapaRestosPagarNaoProcessadosLiquidados = [:];
	// PERCORRER FONTE DE DADOS DE EMPENHOS PARA BUSCAR OS RESTOS A PAGAR DO EXERCICIO
	camposEmpenho  = "exercicio.ano,entidade.id,entidade.nome,tipoRegistro,dataMovimentacao,";
	camposEmpenho += "empenho.id,empenho.natureza.numero,empenho.id,empenho.despesa.organograma.numero,empenho.despesa.organograma.id,empenho.despesa.organograma.descricao,empenho.anoFinal,";
	camposEmpenho += "empenho.despesa.natureza.numero,empenho.numeroCadastro.numero,"
	camposEmpenho += "valorEmpenhadoBruto,valorEmpenhadoAnulado,valorLiquidadoBruto,valorLiquidadoAnulado,valorBaixadoBruto,valorBaixadoAnulado,valorRetidoBruto,valorRetidoAnulado,";
	camposEmpenho += "anoOrigemRestosPagar,valorInscritoRestosPagarNaoProcessados,valorInscritoRestosPagarNaoProcessadosEmLiquidacao,valorInscritoRestosPagarProcessados,";
	camposEmpenho += "valorCanceladoRestosPagarNaoProcessados,valorCanceladoRestosPagarNaoProcessadosEmLiquidacao,valorCanceladoRestosPagarProcessados,valorPagoRestosPagarNaoProcessados,";
	camposEmpenho += "valorPagoAnuladoRestosPagarNaoProcessados,valorPagoRestosPagarProcessados,valorPagoAnuladoRestosPagarProcessados";
	se(consolidado == "S"){
		criterioEmpenho = "tipoRegistro = 'RESTO' and exercicio.ano = $p_exercicio and dataMovimentacao <= $dataCriterioRestos and dataMovimentacao >= $dataCriterioInicial";
	}senao{
		criterioEmpenho = "tipoRegistro = 'RESTO' and entidade.id in ($entidade) and exercicio.ano = $p_exercicio and dataMovimentacao <= $dataCriterioRestos and dataMovimentacao >= $dataCriterioInicial";
	}

	//ordenacaoEmpenho ="";

	empenhosRestos = Dados
					.contabilidade
					.v1
					.movimentacaoContabilEmpenho
					.busca(campos: camposEmpenho ,
						   criterio: criterioEmpenho/*,
						   ordenacao: ordenacaoEmpenho*/);
/*
CRIANDO O MAPA PARA O QUADRO DE RESTOS
*/
quadroRestos = []; 
quadroRestos << [mascara: "3", descricao: "Despesas Correntes"];
quadroRestos << [mascara: "31", descricao: "  Pessoal E Encargos Sociais"];
quadroRestos << [mascara: "32", descricao: "  Juros E Encargos Da Dívida"];
quadroRestos << [mascara: "33", descricao: "  Outras Despesas Correntes"];
quadroRestos << [mascara: "4", descricao: "Despesas De Capital"];
quadroRestos << [mascara: "44", descricao: "  Investimentos"];
quadroRestos << [mascara: "45", descricao: "  Inversões Financeiras"];
quadroRestos << [mascara: "46", descricao: "  Amortização Da Dívida"];

percorrer(quadroRestos.sort{it.mascara}){
	chaveRestos = [chave: item.mascara];
	se(!mapaRestosPagarNaoProcessados[chaveRestos]){
		mapaRestosPagarNaoProcessados[chaveRestos] = [
			mascara: item.mascara,
			descricao: item.descricao,
			inscritosEmExerciciosAnterioresF : 0.0,
			inscritosEm31DezembroG : 0.0,
			liquidadosH : 0.0,
			pagosI : 0.0,
			canceladosJ : 0.0,
			saldoRestoNaoProcessadosK : 0.0
		];
		mapaRestosPagarNaoProcessadosLiquidados[chaveRestos] = [
			mascara: item.mascara,
			descricao: item.descricao,
			inscritosEmExerciciosAnterioresA : 0.0,
			inscritosEm31DezembroB : 0.0,
			pagosC : 0.0,
			canceladosD : 0.0,
			saldoRPProcessadosE : 0.0
		]
	}
}


percorrer(empenhosRestos){	restoPagar -> 

	inscritosEmExerciciosAnterioresA = 0.0;
	inscritosEm31DezembroB = 0.0;
	pagosC = 0.0;
	canceladosD = 0.0;
	saldoRPProcessadosE = 0.0;
	inscritosEmExerciciosAnterioresF = 0.0;
	inscritosEm31DezembroG = 0.0;
	liquidadosH = 0.0;
	pagosI = 0.0;
	canceladosJ = 0.0;
	saldoRestoNaoProcessadosK = 0.0;
	saltoTotalL = 0.0;

	/*FIM*/

	chaveRestos = [ 
		chave : restoPagar.empenho.natureza.numero.esquerda(2)
	];
		
	
	// RESTOS PRROCESSADOS E NÃO PROCESSADOS LIQUIDADOS EM EXERCICIO ANTERIORES >> INSCRITOS >> EM EXERCICIOS ANTERIORES (A)
	se(restoPagar.anoOrigemRestosPagar < (restoPagar.exercicio.ano - 1)){
			inscritosEmExerciciosAnterioresA = Numeros.arredonda(restoPagar.valorInscritoRestosPagarProcessados,2);
	}
	// RESTOS PRROCESSADOS E NÃO PROCESSADOS LIQUIDADOS EM EXERCICIO ANTERIORES >> INSCRITOS >> EM 31 DEZEMBRO DE XXXX	(B)
	se(restoPagar.anoOrigemRestosPagar == (restoPagar.exercicio.ano - 1)){
			inscritosEm31DezembroB = Numeros.arredonda(restoPagar.valorInscritoRestosPagarProcessados,2);
	}	
	// RESTOS PRROCESSADOS E NÃO PROCESSADOS LIQUIDADOS EM EXERCICIO ANTERIORES >> PAGOS (C)
	pagosC = (Numeros.arredonda(restoPagar.valorPagoRestosPagarProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarProcessados,2));
	// RESTOS PRROCESSADOS E NÃO PROCESSADOS LIQUIDADOS EM EXERCICIO ANTERIORES >> CANCELADOS (D)
	canceladosD = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarProcessados,2);
	// RESTOS PRROCESSADOS E NÃO PROCESSADOS LIQUIDADOS EM EXERCICIO ANTERIORES >> SALDO ((A+B) - (C+D))
	saldoRPProcessadosE = ((inscritosEmExerciciosAnterioresA + inscritosEm31DezembroB) - (pagosC + canceladosD));
	
	// RP NÃO PROCESSADOS >> INSCRITOS >> EM EXERCICIOS ANTERIORES (F)
	se(restoPagar.anoOrigemRestosPagar < (restoPagar.exercicio.ano - 1)){
		inscritosEmExerciciosAnterioresF = Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados,2);	
	}																	 
	// RP NÃO PROCESSADOS >> INSCRITOS >> EM 31 DEZEMBRO DE XXXX (G)
	se(restoPagar.anoOrigemRestosPagar == (restoPagar.exercicio.ano - 1)){
		inscritosEm31DezembroG = Numeros.arredonda(restoPagar.valorInscritoRestosPagarNaoProcessados,2);	
	}
	// RP NÃO PROCESSADOS >> LIQUIDADOS (H)
	liquidadosH = (Numeros.arredonda(restoPagar.valorLiquidadoBruto,2) - Numeros.arredonda(restoPagar.valorLiquidadoAnulado,2));
	// RP NÃO PROCESSADOS >> PAGOS (I)
	pagosI = (Numeros.arredonda(restoPagar.valorPagoRestosPagarNaoProcessados,2) - Numeros.arredonda(restoPagar.valorPagoAnuladoRestosPagarNaoProcessados,2));
	// RP NÃO PROCESSADOS >> CANCELADOS (J)
	canceladosJ = Numeros.arredonda(restoPagar.valorCanceladoRestosPagarNaoProcessados,2);
	// RP NÃO PROCESSADOS >> SALDO (K)
	saldoRestoNaoProcessadosK = ((inscritosEmExerciciosAnterioresF + inscritosEm31DezembroG) - (pagosI + canceladosJ ));
	// RP NÃO PROCESSADOS >> SALDO TOTAL (L)
	saltoTotalL = (saldoRPProcessadosE + saldoRestoNaoProcessadosK);
	
	// ALIMENTA OS DADOS DENTRO DO MAPA PARA O NIVEL 2 DE NATUREZAS 
	se(mapaRestosPagarNaoProcessados[chaveRestos]){
		// mapa dos restos nao processados
		mapaRestosPagarNaoProcessados[chaveRestos] << [
			inscritosEmExerciciosAnterioresF : mapaRestosPagarNaoProcessados[chaveRestos].inscritosEmExerciciosAnterioresF + inscritosEmExerciciosAnterioresF,
			inscritosEm31DezembroG : mapaRestosPagarNaoProcessados[chaveRestos].inscritosEm31DezembroG + inscritosEm31DezembroG,
			liquidadosH : mapaRestosPagarNaoProcessados[chaveRestos].liquidadosH + liquidadosH,
			pagosI : mapaRestosPagarNaoProcessados[chaveRestos].pagosI + pagosI,
			canceladosJ : mapaRestosPagarNaoProcessados[chaveRestos].canceladosJ + canceladosJ,
			saldoRestoNaoProcessadosK : mapaRestosPagarNaoProcessados[chaveRestos].saldoRestoNaoProcessadosK + saldoRestoNaoProcessadosK
		];
		// ALIMENTANDO PARA O PRIMEIRO NIVEL 3,4 
		chaveRestos = [ 
			chave : restoPagar.empenho.natureza.numero.esquerda(1)
		];
		// mapa dos restos nao processados
		mapaRestosPagarNaoProcessados[chaveRestos] << [
			inscritosEmExerciciosAnterioresF : mapaRestosPagarNaoProcessados[chaveRestos].inscritosEmExerciciosAnterioresF + inscritosEmExerciciosAnterioresF,
			inscritosEm31DezembroG : mapaRestosPagarNaoProcessados[chaveRestos].inscritosEm31DezembroG + inscritosEm31DezembroG,
			liquidadosH : mapaRestosPagarNaoProcessados[chaveRestos].liquidadosH + liquidadosH,
			pagosI : mapaRestosPagarNaoProcessados[chaveRestos].pagosI + pagosI,
			canceladosJ : mapaRestosPagarNaoProcessados[chaveRestos].canceladosJ + canceladosJ,
			saldoRestoNaoProcessadosK : mapaRestosPagarNaoProcessados[chaveRestos].saldoRestoNaoProcessadosK + saldoRestoNaoProcessadosK
		];		
	}
	// CRIANDO O MAPA PARA OS PROCESSADOS LIQUIDADOS
	chaveRestos = [ 
		chave : restoPagar.empenho.natureza.numero.esquerda(2)
	];
	se(mapaRestosPagarNaoProcessadosLiquidados[chaveRestos]){
		// mapa dos restos nao processados liquidados
		mapaRestosPagarNaoProcessadosLiquidados[chaveRestos] << [
			inscritosEmExerciciosAnterioresA : mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].inscritosEmExerciciosAnterioresA + inscritosEmExerciciosAnterioresA,
			inscritosEm31DezembroB : mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].inscritosEm31DezembroB + inscritosEm31DezembroB,
			pagosC : mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].pagosC + pagosC,
			canceladosD : mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].canceladosD + canceladosD,
			saldoRPProcessadosE : mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].saldoRPProcessadosE + saldoRPProcessadosE
		];	
		// ALIMENTANDO PARA O PRIMEIRO NIVEL 3,4 
		chaveRestos = [ 
			chave : restoPagar.empenho.natureza.numero.esquerda(1)
		];
		// mapa dos restos nao processados liquidados
		mapaRestosPagarNaoProcessadosLiquidados[chaveRestos] << [
			inscritosEmExerciciosAnterioresA : mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].inscritosEmExerciciosAnterioresA + inscritosEmExerciciosAnterioresA,
			inscritosEm31DezembroB : mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].inscritosEm31DezembroB + inscritosEm31DezembroB,
			pagosC : mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].pagosC + pagosC,
			canceladosD : mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].canceladosD + canceladosD,
			saldoRPProcessadosE : mapaRestosPagarNaoProcessadosLiquidados[chaveRestos].saldoRPProcessadosE + saldoRPProcessadosE
		];		
	}

}
// LISTAS DO QUADRO DE RESTOS 
listaQuadroRestosNaoProcessados = [];
listaQuadroRestosNaoProcessadosLiquidados = [];

mapaRestosPagarNaoProcessados.each{ chave, valor -> 

		listaQuadroRestosNaoProcessados << [
			mascara: valor.mascara,
			descricao: valor.descricao,
			inscritosEmExerciciosAnterioresF : valor.inscritosEmExerciciosAnterioresF,
			inscritosEm31DezembroG : valor.inscritosEm31DezembroG,
			liquidadosH : valor.liquidadosH,
			pagosI : valor.pagosI,
			canceladosJ : valor.canceladosJ,
			saldoRestoNaoProcessadosK : valor.saldoRestoNaoProcessadosK	
		];
}
mapaRestosPagarNaoProcessadosLiquidados.each{ chave, valor -> 
	listaQuadroRestosNaoProcessadosLiquidados << [
			mascara: valor.mascara,
			descricao: valor.descricao,
			inscritosEmExerciciosAnterioresA : valor.inscritosEmExerciciosAnterioresA,
			inscritosEm31DezembroB : valor.inscritosEm31DezembroB,
			pagosC : valor.pagosC,
			canceladosD : valor.canceladosD,
			saldoRPProcessadosE : valor.saldoRPProcessadosE
		];
}

imprimir "---------"
percorrer(listaQuadroRestosNaoProcessados){imprimir indice+ " - "  + item};
imprimir "---------"
percorrer(listaQuadroRestosNaoProcessadosLiquidados){imprimir indice+ " - "  + item}

valorAux1 = 0.0;
valorAux2 = 0.0;

// total quadro listaQuadroRestosNaoProcessados
valorAux1 = listaQuadroRestosNaoProcessados[0].inscritosEmExerciciosAnterioresF;
valorAux2 = listaQuadroRestosNaoProcessados[4].inscritosEmExerciciosAnterioresF;
totalRestosPagarNaoProcessadosEmExerciciosAnteriores = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessados[0].inscritosEm31DezembroG;
valorAux2 = listaQuadroRestosNaoProcessados[4].inscritosEm31DezembroG;
totalRestosPagarNaoProcessadosInscritosEm31Dezembro = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessados[0].liquidadosH;
valorAux2 = listaQuadroRestosNaoProcessados[4].liquidadosH;
totalRestosPagarNaoProcessadosLiquidados = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessados[0].pagosI;
valorAux2 = listaQuadroRestosNaoProcessados[4].pagosI;
totalRestosPagarNaoProcessadosPagos = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessados[0].canceladosJ;
valorAux2 = listaQuadroRestosNaoProcessados[4].canceladosJ;
totalRestosPagarNaoProcessadosCancelados = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessados[0].saldoRestoNaoProcessadosK;
valorAux2 = listaQuadroRestosNaoProcessados[4].saldoRestoNaoProcessadosK;
totalRestosPagarNaoProcessadosSaldoRestoNaoProcessado = ( valorAux1 + valorAux2 );


// total quadro listaQuadroRestosNaoProcessadosLiquidados
valorAux1 = listaQuadroRestosNaoProcessadosLiquidados[0].inscritosEmExerciciosAnterioresA;
valorAux2 = listaQuadroRestosNaoProcessadosLiquidados[4].inscritosEmExerciciosAnterioresA;
totalRestosPagarNaoProcessadosLiquidadosInscritosEmExerciciosAnteriores = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessadosLiquidados[0].inscritosEm31DezembroB;
valorAux2 = listaQuadroRestosNaoProcessadosLiquidados[4].inscritosEm31DezembroB;
totalRestosPagarNaoProcessadosLiquidadosInscritosEm31Dezembro = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessadosLiquidados[0].pagosC;
valorAux2 = listaQuadroRestosNaoProcessadosLiquidados[4].pagosC;
totalRestosPagarNaoProcessadosLiquidadosPagos = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessadosLiquidados[0].canceladosD;
valorAux2 = listaQuadroRestosNaoProcessadosLiquidados[4].canceladosD;
totalRestosPagarNaoProcessadosLiquidadosCancelados = ( valorAux1 + valorAux2 );

valorAux1 = listaQuadroRestosNaoProcessadosLiquidados[0].saldoRPProcessadosE;
valorAux2 = listaQuadroRestosNaoProcessadosLiquidados[4].saldoRPProcessadosE;
totalRestosPagarNaoProcessadosLiquidadosSaldoRPProcessados = ( valorAux1 + valorAux2 );

// FIM DO QUADRO DE RESTOS



// listar o mapa 
listaDespesasOrcamentarias = [];
mapaDespesas.each{ k,v -> 
	listaDespesasOrcamentarias << [
		numeroNatureza : k.numeroNatureza,
		descricaoNatureza : k.descricaoNatureza,
		dotacaoInicial : v.dotacaoInicial,
		dotacaoAtualizada : v.dotacaoAtualizada,
		valorEmpenhado : v.despesasEmpenhadas,
		valorLiquidado : v.despesasLiquidadas,
		valorPago : v.despesasPagas,
		saldoTotalDespesa : (v.dotacaoAtualizada - v.despesasEmpenhadas)
	];
}

// ADICIONANDO AS RESERVAS DE CONTIGENCIA E DE RPPS A LISTA DE DESPESAS 

listaDespesasOrcamentarias << [
		numeroNatureza : "",
		descricaoNatureza : descricaoReservaContigencia,
		dotacaoInicial : reservaContingenciaValorDotacaoInicial,
		dotacaoAtualizada : reservaContingenciaValorDotacaoAtualizada,
		valorEmpenhado : reservaContingenciaValorEmpenhado,
		valorLiquidado : reservaContingenciaValorLiquidado,
		valorPago : reservaContingenciaValorPago,
		saldoTotalDespesa : (reservaContingenciaValorDotacaoAtualizada - reservaContingenciaValorEmpenhado)	
	];
listaDespesasOrcamentarias << [
		numeroNatureza : "",
		descricaoNatureza : descricaoReservaRPPS,
		dotacaoInicial : reservaRPPSValorDotacaoInicial,
		dotacaoAtualizada : reservaRPPSValorDotacaoAtualizada,
		valorEmpenhado : reservaRPPSValorEmpenhado,
		valorLiquidado : reservaRPPSValorLiquidado,
		valorPago : reservaRPPSValorPago,
		saldoTotalDespesa : (reservaRPPSValorDotacaoAtualizada - reservaRPPSValorEmpenhado)		
	];
	
// ATUALIZANDO O SUBTOTAL DA DESPESA

subTotalDespesaDotacaoInicial  = subTotalDespesaDotacaoInicial + reservaContingenciaValorDotacaoInicial
subTotalDespesaDotacaoAtualizada = subTotalDespesaDotacaoAtualizada + reservaContingenciaValorDotacaoAtualizada
subTotalDespesaEmpenhada = subTotalDespesaEmpenhada + reservaContingenciaValorEmpenhado
subTotalDespesaLiquidada = subTotalDespesaLiquidada + reservaContingenciaValorLiquidado
subTotalDespesaPaga = subTotalDespesaPaga + reservaContingenciaValorPago
subTotalDespesaSaldoDotacao = subTotalDespesaSaldoDotacao + (reservaContingenciaValorDotacaoAtualizada - reservaContingenciaValorEmpenhado)


subTotalDespesaDotacaoInicial  = subTotalDespesaDotacaoInicial + reservaRPPSValorDotacaoInicial
subTotalDespesaDotacaoAtualizada = subTotalDespesaDotacaoAtualizada + reservaRPPSValorDotacaoAtualizada
subTotalDespesaEmpenhada = subTotalDespesaEmpenhada + reservaRPPSValorEmpenhado
subTotalDespesaLiquidada = subTotalDespesaLiquidada + reservaRPPSValorLiquidado
subTotalDespesaPaga = subTotalDespesaPaga + reservaRPPSValorPago
subTotalDespesaSaldoDotacao = subTotalDespesaSaldoDotacao + (reservaRPPSValorDotacaoAtualizada - reservaRPPSValorEmpenhado)

subTotalRefinanciamentoXVPrevisaoInicial = 0.0;
subTotalRefinanciamentoXVPrevisaoAtualizada = 0.0;
subTotalRefinanciamentoXVEmpenhada = 0.0;
subTotalRefinanciamentoXVLiquidada = 0.0;
subTotalRefinanciamentoXVPaga = 0.0;
subTotalRefinanciamentoXVSaldo = 0.0;


subTotalRefinanciamentoXVPrevisaoInicial = subTotalRefinanciamentoXVPrevisaoInicial + (amortizacaoDividaDotacaoInicial + subTotalDespesaDotacaoInicial);
subTotalRefinanciamentoXVPrevisaoAtualizada = subTotalRefinanciamentoXVPrevisaoAtualizada + ( amortizacaoDividaDotacaoAtualizada + subTotalDespesaDotacaoAtualizada);
subTotalRefinanciamentoXVEmpenhada  = subTotalRefinanciamentoXVEmpenhada + ( amortizacaoDividaEmpenhada + subTotalDespesaEmpenhada);
subTotalRefinanciamentoXVLiquidada  = subTotalRefinanciamentoXVLiquidada + ( amortizacaoDividaLiquidada + subTotalDespesaLiquidada);
subTotalRefinanciamentoXVPaga = subTotalRefinanciamentoXVPaga + ( amortizacaoDividaPaga + subTotalDespesaPaga);
subTotalRefinanciamentoXVSaldo = subTotalRefinanciamentoXVSaldo + (  amortizacaoDividaSaldoDotacao + subTotalDespesaSaldoDotacao);



// DEFIT VII
defitDotacaoInicial = 0
//defitDotacaoInicial =  (subTotalRefinanciamentoXVPrevisaoInicial - subTotalRefinanciamentoPrevisao)
defitDotacaoAtualizada = 0
//defitDotacaoAtualizada = (subTotalRefinanciamentoXVPrevisaoAtualizada - subTotalRefinanciamentoPrevisaoAtualizada )
defitDotacaoEmpenhada = (subTotalRefinanciamentoXVEmpenhada > subTotalRefinanciamentoRealizada) ? (subTotalRefinanciamentoXVEmpenhada - subTotalRefinanciamentoRealizada ) : 0;

se(subTotalRefinanciamentoSaldo < 0){ defitSaldo = (subTotalRefinanciamentoXVSaldo - (subTotalRefinanciamentoSaldo*-1)) }senao{ defitSaldo = (subTotalRefinanciamentoXVSaldo - subTotalRefinanciamentoSaldo)}


// SUPERAVIT 
superavitDotacaoInicial = 0
//superavitDotacaoInicial =  (subTotalRefinanciamentoPrevisao - subTotalRefinanciamentoXVPrevisaoInicial)
superavitDotacaoAtualizada = 0
//superavitDotacaoAtualizada = ( subTotalRefinanciamentoPrevisaoAtualizada - subTotalRefinanciamentoXVPrevisaoAtualizada)
superavitDotacaoEmpenhada = (subTotalRefinanciamentoRealizada - subTotalRefinanciamentoXVEmpenhada)
superavitDotacaoLiquidada = (subTotalRefinanciamentoRealizada - subTotalRefinanciamentoXVLiquidada)
superavitDotacaoPaga = (subTotalRefinanciamentoRealizada - subTotalRefinanciamentoXVPaga)

// SALDO DEFIT E SUPERAVIT
//se((subTotalRefinanciamentoSaldo*-1) <  subTotalRefinanciamentoXVSaldo){
se(subTotalRefinanciamentoRealizada < subTotalRefinanciamentoXVEmpenhada){
	superavitSaldo = 0.0;
//	defitSaldo = (subTotalRefinanciamentoXVSaldo - (subTotalRefinanciamentoSaldo*-1))
	defitSaldo = (subTotalRefinanciamentoRealizada - subTotalRefinanciamentoXVEmpenhada);
	
} senao { 
//	superavitSaldo = ((subTotalRefinanciamentoSaldo + subTotalRefinanciamentoXVSaldo)*-1);
	superavitSaldo = (subTotalRefinanciamentoRealizada - subTotalRefinanciamentoXVEmpenhada);
	defitSaldo = 0.0;
}


// TOTAL VIII 
totalVIIPrevisao = subTotalRefinanciamentoPrevisao + defitDotacaoInicial;
totalVIIPrevisaoAtualizada = subTotalRefinanciamentoPrevisaoAtualizada  + defitDotacaoAtualizada;
totalVIIRealizada = subTotalRefinanciamentoRealizada + defitDotacaoEmpenhada;
totalVIISaldo = totalVIIRealizada - totalVIIPrevisaoAtualizada;


// TOTAL XVII

se(superavitDotacaoInicial <= 0){ totalXVIIDotacaoInicial = subTotalRefinanciamentoXVPrevisaoInicial; }senao{ totalXVIIDotacaoInicial = (subTotalRefinanciamentoXVPrevisaoInicial  + superavitDotacaoInicial);}
se(superavitDotacaoAtualizada <= 0){ totalXVIIdotacaoAtualizada = subTotalRefinanciamentoXVPrevisaoAtualizada;  }senao{totalXVIIdotacaoAtualizada = (subTotalRefinanciamentoXVPrevisaoAtualizada  + superavitDotacaoAtualizada);}
se(superavitDotacaoEmpenhada <= 0){ totalXVIIDotacaoEmpenhada = subTotalRefinanciamentoXVEmpenhada; }senao{totalXVIIDotacaoEmpenhada = (subTotalRefinanciamentoXVEmpenhada  + superavitDotacaoEmpenhada);}
se(superavitDotacaoLiquidada <= 0){ totalXVIIDotacaoLiquidada = subTotalRefinanciamentoXVLiquidada; }senao{totalXVIIDotacaoLiquidada = (subTotalRefinanciamentoXVLiquidada  + superavitDotacaoLiquidada);}
se(superavitDotacaoPaga <= 0){ totalXVIIDotacaoPaga = subTotalRefinanciamentoXVPaga; }senao{totalXVIIDotacaoPaga = (subTotalRefinanciamentoXVPaga  + superavitDotacaoPaga);}
se(superavitSaldo <= 0){ totalXVIISaldo = subTotalRefinanciamentoXVSaldo; }senao{totalXVIISaldo = (subTotalRefinanciamentoXVSaldo + superavitSaldo);}


/*
FIM DO QUADRO DAS DESPESAS
*/


// SALDO DE EXERCICIOS ANTERIORES 

  mesAux = p_mesFim + 1;
  if(p_mesFim !=12){
    dataFin = (Datas.data(p_exercicio, mesAux, 1) - 1.dia).format("yyyy-MM-dd");
  }else{
    dataFin = "$p_exercicio-$p_mesFim-31"
  }

//CREDITO ORCAMENTARIO
  creditoOrcamentario = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
  camposCreditoOrcamentario = "valor, creditoOrcamentario.via, creditoOrcamentario.exercicio.ano, origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento,creditoOrcamentario.dataSancao,creditoOrcamentario.valor,creditoOrcamentario.despesa.entidade(id,nome)"
  criterioCreditoOrcamentario = "creditoOrcamentario.exercicio.ano = $p_exercicio and creditoOrcamentario.dataSancao <= $dataFin";

  if(entidade){
    criterioCreditoOrcamentario += " and creditoOrcamentario.despesa.entidade.id in ($entidade)"
  }

 superavitCreditoOrcamentario = 0.0;
 reaberturaCreditoOrcamentario = 0.0;
 totalExercicioAnterioresAtualizada = 0.0; 
 totalExercicioAnterioresAte = 0.0;
 
percorrer(creditoOrcamentario.busca(campos:camposCreditoOrcamentario,criterio:criterioCreditoOrcamentario)){ creditoOrcamentario ->
  
  if(creditoOrcamentario.creditoOrcamentario.via in ['REABERTURA_CREDITO_ADICIONAL_ESPECIAL','REABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO','REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_ESPECIAL','REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_EXTRAORDINARIO']){
    	//reaberturaCreditoOrcamentario = reaberturaCreditoOrcamentario + Numeros.arredonda(creditoOrcamentario.creditoOrcamentario.valor,2)
    	reaberturaCreditoOrcamentario = reaberturaCreditoOrcamentario + Numeros.arredonda(creditoOrcamentario.valor,2)
   }else if(creditoOrcamentario.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento == 'SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR'){
    	//superavitCreditoOrcamentario = superavitCreditoOrcamentario + Numeros.arredonda(creditoOrcamentario.creditoOrcamentario.valor,2)
    	superavitCreditoOrcamentario = superavitCreditoOrcamentario + Numeros.arredonda(creditoOrcamentario.valor,2)
   }

}

totalExercicioAnterioresAtualizada = superavitCreditoOrcamentario + reaberturaCreditoOrcamentario;
totalExercicioAnterioresAte = superavitCreditoOrcamentario + reaberturaCreditoOrcamentario;


//retornar os dados para o relatório  
  
fonte.inserirLinha([
		balancoOrcamentarioReceitas : listaBalancoOrcamentarioReceitas,
		subTotalReceitaPrevisao : subTotalReceitaPrevisao,
		subTotalReceitaPrevisaoAtualizada : subTotalReceitaPrevisaoAtualizada,
		subTotalReceitaRealizada : subTotalReceitaRealizada,
		subTotalReceitaSaldo : subTotalReceitaSaldo,
		operacaoCreditoRefinanciamentoReceitas : listaOperacaoCreditoRefinanciamento.sort{it.posicao},
		balancoOrcamentarioDespesas : listaDespesasOrcamentarias,
		amortizacaoDivida : listaAmortizacaoDivida.sort{it.posicao},
		subTotalRefinanciamentoPrevisao : subTotalRefinanciamentoPrevisao,
		subTotalRefinanciamentoPrevisaoAtualizada : subTotalRefinanciamentoPrevisaoAtualizada,
		subTotalRefinanciamentoRealizada : subTotalRefinanciamentoRealizada,
		subTotalRefinanciamentoSaldo : subTotalRefinanciamentoSaldo,
		listaQuadroRestosNaoProcessados : listaQuadroRestosNaoProcessados,
		listaQuadroRestosNaoProcessadosLiquidados : listaQuadroRestosNaoProcessadosLiquidados,
		totalRestosPagarNaoProcessadosEmExerciciosAnteriores : totalRestosPagarNaoProcessadosEmExerciciosAnteriores,
		totalRestosPagarNaoProcessadosInscritosEm31Dezembro : totalRestosPagarNaoProcessadosInscritosEm31Dezembro,
		totalRestosPagarNaoProcessadosLiquidados : totalRestosPagarNaoProcessadosLiquidados,
		totalRestosPagarNaoProcessadosPagos : totalRestosPagarNaoProcessadosPagos,
		totalRestosPagarNaoProcessadosCancelados : totalRestosPagarNaoProcessadosCancelados,
		totalRestosPagarNaoProcessadosSaldoRestoNaoProcessado : totalRestosPagarNaoProcessadosSaldoRestoNaoProcessado,
		totalRestosPagarNaoProcessadosLiquidadosInscritosEmExerciciosAnteriores : totalRestosPagarNaoProcessadosLiquidadosInscritosEmExerciciosAnteriores,
		totalRestosPagarNaoProcessadosLiquidadosInscritosEm31Dezembro : totalRestosPagarNaoProcessadosLiquidadosInscritosEm31Dezembro,
		totalRestosPagarNaoProcessadosLiquidadosPagos : totalRestosPagarNaoProcessadosLiquidadosPagos,
		totalRestosPagarNaoProcessadosLiquidadosCancelados : totalRestosPagarNaoProcessadosLiquidadosCancelados,
		totalRestosPagarNaoProcessadosLiquidadosSaldoRPProcessados : totalRestosPagarNaoProcessadosLiquidadosSaldoRPProcessados,
		defitDotacaoInicial : defitDotacaoInicial,
		defitDotacaoAtualizada : defitDotacaoAtualizada,
		defitDotacaoEmpenhada : defitDotacaoEmpenhada,
		// defitDotacaoLiquidada : defitDotacaoLiquidada,
		// defitDotacaoPaga : defitDotacaoPaga,
		defitSaldo : defitSaldo,
		totalVIIPrevisao : totalVIIPrevisao,
		totalVIIPrevisaoAtualizada : totalVIIPrevisaoAtualizada,
		totalVIIRealizada : totalVIIRealizada,
		totalVIISaldo : totalVIISaldo,
		subTotalDespesaDotacaoInicial  : subTotalDespesaDotacaoInicial,
		subTotalDespesaDotacaoAtualizada : subTotalDespesaDotacaoAtualizada,
		subTotalDespesaEmpenhada : subTotalDespesaEmpenhada,
		subTotalDespesaLiquidada : subTotalDespesaLiquidada,
		subTotalDespesaPaga : subTotalDespesaPaga, 
		subTotalDespesaSaldoDotacao : subTotalDespesaSaldoDotacao,
		subTotalRefinanciamentoXVPrevisaoInicial  : subTotalRefinanciamentoXVPrevisaoInicial,
		subTotalRefinanciamentoXVPrevisaoAtualizada  :subTotalRefinanciamentoXVPrevisaoAtualizada,
		subTotalRefinanciamentoXVEmpenhada  : subTotalRefinanciamentoXVEmpenhada,
		subTotalRefinanciamentoXVLiquidada  : subTotalRefinanciamentoXVLiquidada,
		subTotalRefinanciamentoXVPaga  : subTotalRefinanciamentoXVPaga,
		subTotalRefinanciamentoXVSaldo : subTotalRefinanciamentoXVSaldo,
		superavitDotacaoInicial : superavitDotacaoInicial,
		superavitDotacaoAtualizada : superavitDotacaoAtualizada,
		superavitDotacaoEmpenhada : superavitDotacaoEmpenhada,
		superavitDotacaoLiquidada : superavitDotacaoLiquidada,
		superavitDotacaoPaga : superavitDotacaoPaga,
		superavitSaldo  : superavitSaldo,
		totalXVIIDotacaoInicial : totalXVIIDotacaoInicial,
		totalXVIIdotacaoAtualizada : totalXVIIdotacaoAtualizada,
		totalXVIIDotacaoEmpenhada : totalXVIIDotacaoEmpenhada,
		totalXVIIDotacaoLiquidada : totalXVIIDotacaoLiquidada,
		totalXVIIDotacaoPaga : totalXVIIDotacaoPaga,
		totalXVIISaldo :  totalXVIISaldo,
		entidadesNomes : entidadesNomes,
		superavitCreditoOrcamentario : superavitCreditoOrcamentario,
		reaberturaCreditoOrcamentario : reaberturaCreditoOrcamentario,
		totalExercicioAnterioresAtualizada  : totalExercicioAnterioresAtualizada,
		totalExercicioAnterioresAte  : totalExercicioAnterioresAte,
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
		complementoAssinante5 : complementoAssinante5
]);

retornar fonte
