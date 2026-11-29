// importando um componente
utilitarios = importar "utilitarios_contabil_cloud";

/*ESQUEMA*/
	esquema = [

		ehIntra : Esquema.caracter,
		nomeIntra : Esquema.caracter,
		tipoAdiministracaoPoder : Esquema.caracter,
		tipoAdiministracaoTipo :  Esquema.caracter,
		descricaoOrganograma : Esquema.caracter,
		inscritosEmExerciciosAnterioresA : Esquema.numero,
		inscritosEm31DezembroB : Esquema.numero,
		pagosC : Esquema.numero,
		canceladosD : Esquema.numero,
		saldoRPProcessadosE : Esquema.numero,
		inscritosEmExerciciosAnterioresF : Esquema.numero,
		inscritosEm31DezembroG : Esquema.numero,
		liquidadosH : Esquema.numero,
		pagosI : Esquema.numero,
		canceladosJ : Esquema.numero,
		saldoRestoNaoProcessadosK : Esquema.numero,
		saltoTotalL : Esquema.numero,
        nomeEntidade : Esquema.caracter,
		listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ])
	];

fonte = Dados.dinamico.v2.novo(esquema);
/*FIM DO ESQUEMA*/


//Parâmetros
entidadesLista  = parametros.entidade?.valor?:nulo;
consolidado = ""+parametros.consolidado.selecionado.valor;
exercicio = parametros.exercicio.valor;
mesParametro = parametros.mes.selecionado.valor;
codigoAssinatura = parametros.assinatura?.valor?:nulo;
nomeEntidade = "";

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = true;


//Busca Entidades
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "";

if(consolidado == "N"){
  criterioEntidades = "id in ($entidadesLista)"
}else{
  criterioEntidades = "id > 0 ";  
}

listaEntidade = [];
percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
}


// Nome das Entidades
if(consolidado == "N"){
	entidCampos = "id,nome";
	entidFiltro = "id in ($entidadesLista)";
	entidCabecalho = Dados.contabilidade.v1.entidades;
  
	percorrer(entidCabecalho.busca(campos: entidCampos, criterio: entidFiltro)){ ee->
		if(nomeEntidade.tamanho > 0){
			nomeEntidade = nomeEntidade + ",";
		}
		nomeEntidade = nomeEntidade +  ee.nome; // ACHA O NOME DA ENTIDADE PARA JOGAR NO CABEÇALHO QUANDO FOR INDIVIDUAL
	}
  
}


/*ASSINATURAS*/
  
  listaAssinaturas = [];
  // chama função utilitária que gera a assintura dos relatórios
  listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: (consolidado == "S" || (consolidado == "N" && listaEntidade == "")) ? contextoExecucao.idEntidade : listaEntidade)
//  //imprimir "listaAssinaturas: " + listaAssinaturas
    
  /* FIM DAS ASSINATURAS */


//Importação do componente
componenteAnexo7 = importar "componente_rreo_anexo7_2023";
//DadoscomponenteAnexo7 = componenteAnexo7.geraDadosAnexo7(exercicio,consolidado,listaEntidade,mesParametro,codigoAssinatura);
DadoscomponenteAnexo7 = componenteAnexo7.geraDadosAnexo7(exercicio: exercicio, consolidado: consolidado, listaEntidade: listaEntidade, mesParametro: mesParametro, codigoAssinatura: codigoAssinatura, mostraLog: mostraLog);


//Mapa do componente
existeIntra = "false";
existeNaoIntra = "false";
DadoscomponenteAnexo7.each{ a, b ->

//	imprimir b;
	if(b.ehIntra == "Z_INTRA"){
		existeIntra = "true";
	}
  
	if(b.ehIntra == "A_NAO_INTRA"){
		existeIntra = "true";
	}
	ln = [
		ehIntra : b.ehIntra,
		nomeIntra : b.nomeIntra,
		tipoAdiministracaoPoder : b.tipoAdiministracaoPoder ,
		tipoAdiministracaoTipo : b.tipoAdiministracaoTipo,
		descricaoOrganograma : b.descricaoOrganograma,
		inscritosEmExerciciosAnterioresA : b.inscritosEmExerciciosAnterioresA,
		inscritosEm31DezembroB : b.inscritosEm31DezembroB,
		pagosC : b.pagosC,
		canceladosD : b.canceladosD,
		saldoRPProcessadosE : b.saldoRPProcessadosE,
		inscritosEmExerciciosAnterioresF : b.inscritosEmExerciciosAnterioresF,
		inscritosEm31DezembroG : b.inscritosEm31DezembroG,
		liquidadosH : b.liquidadosH,
		pagosI : b.pagosI,
		canceladosJ : b.canceladosJ,
		saldoRestoNaoProcessadosK : b.saldoRestoNaoProcessadosK,
		saltoTotalL : b.saltoTotalL,
		nomeEntidade : nomeEntidade,
		listaAssinaturas: listaAssinaturas
	]
//  	imprimir ln
	fonte.inserirLinha(ln);
	
}
if(existeIntra == "false"){
	fonte.inserirLinha([
		ehIntra : "Z_INTRA",
		nomeIntra : "RESTOS A PAGAR (INTRA-ORÇAMENTÁRIOS) (II)",
		tipoAdiministracaoPoder : "" ,
		tipoAdiministracaoTipo : "",
		descricaoOrganograma : "",
		inscritosEmExerciciosAnterioresA : 0.0,
		inscritosEm31DezembroB : 0.0,
		pagosC : 0.0,
		canceladosD : 0.0,
		saldoRPProcessadosE : 0.0,
		inscritosEmExerciciosAnterioresF : 0.0,
		inscritosEm31DezembroG : 0.0,
		liquidadosH : 0.0,
		pagosI : 0.0,
		canceladosJ : 0.0,
		saldoRestoNaoProcessadosK : 0.0,
		saltoTotalL : 0.0,
		nomeEntidade : nomeEntidade,
		listaAssinaturas: listaAssinaturas
	]);

}
if(existeNaoIntra == "false"){
	fonte.inserirLinha([
		ehIntra : "A_NAO_INTRA",
		nomeIntra : "RESTOS A PAGAR (EXCETO INTRA-ORÇAMENTÁRIO) (I)",
		tipoAdiministracaoPoder : "" ,
		tipoAdiministracaoTipo : "",
		descricaoOrganograma : "",
		inscritosEmExerciciosAnterioresA : 0.0,
		inscritosEm31DezembroB : 0.0,
		pagosC : 0.0,
		canceladosD : 0.0,
		saldoRPProcessadosE : 0.0,
		inscritosEmExerciciosAnterioresF : 0.0,
		inscritosEm31DezembroG : 0.0,
		liquidadosH : 0.0,
		pagosI : 0.0,
		canceladosJ : 0.0,
		saldoRestoNaoProcessadosK : 0.0,
		saltoTotalL : 0.0,
		nomeEntidade : nomeEntidade,
		listaAssinaturas: listaAssinaturas
	]);
}

existeNaoIntra


retornar fonte;