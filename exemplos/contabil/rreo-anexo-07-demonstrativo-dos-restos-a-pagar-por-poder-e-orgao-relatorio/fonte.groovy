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
		nomeAssinante1 : Esquema.caracter,
		cpfAssinante1 : Esquema.caracter,
		funcaoAssinante1 :Esquema.caracter,
		complementoAssinante1 :Esquema.caracter,
		nomeAssinante2 :Esquema.caracter,
		cpfAssinante2 :Esquema.caracter,
		funcaoAssinante2 :Esquema.caracter,
		complementoAssinante2 :Esquema.caracter,
		nomeAssinante3 :Esquema.caracter,
		cpfAssinante3 :Esquema.caracter,
		funcaoAssinante3 :Esquema.caracter,
		complementoAssinante3 :Esquema.caracter,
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
/*FIM DO ESQUEMA*/


//Parâmetros
entidadesLista  = parametros.entidade?.valor?:nulo;
consolidado = ""+parametros.consolidado.selecionado.valor;
exercicio = parametros.exercicio.valor;
mesParametro = parametros.mes.selecionado.valor;
codigoAssinatura = parametros.assinatura?.valor?:nulo;
nomeEntidade = "";


//Busca Entidades
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "";

se(consolidado == "N"){
  criterioEntidades = "id in ($entidadesLista)"
}senao{
  criterioEntidades = "id > 0 ";
  
}
listaEntidade = [];
percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
}


// Nome das Entidades
se(consolidado == "N"){
	entidCampos = "id,nome";
	entidFiltro = "id in ($entidadesLista)";
	entidCabecalho = Dados.contabilidade.v1.entidades;
	percorrer(entidCabecalho.busca(campos: entidCampos, criterio: entidFiltro)){ ee->
		se(nomeEntidade.tamanho > 0){
			nomeEntidade = nomeEntidade + ",";
		}
		nomeEntidade = nomeEntidade +  ee.nome; // ACHA O NOME DA ENTIDADE PARA JOGAR NO CABEÇALHO QUANDO FOR INDIVIDUAL
	}
}


//Assinaturas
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


assinantes = Dados.contabilidade.v1.assinatura ;
camposAssinantes = "assinante.nome,assinante.cpfFormatado,assinante.funcao,assinante.complemento,ordem";
criterioAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura"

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


//Importação do componente
componenteAnexo7 = Scripts.componente_rreo_anexo7_2019.importar();
DadoscomponenteAnexo7 = componenteAnexo7.geraDadosAnexo7(exercicio,consolidado,listaEntidade,mesParametro,codigoAssinatura);


//Mapa do componente
existeIntra = "false";
existeNaoIntra = "false";
DadoscomponenteAnexo7.each{ a,b ->

	imprimir b;
	se(b.ehIntra == "Z_INTRA"){
		existeIntra = "true";
	}
	se(b.ehIntra == "A_NAO_INTRA"){
		existeIntra = "true";
	}

	fonte.inserirLinha([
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
	
}
se(existeIntra == "false"){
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

}
se(existeNaoIntra == "false"){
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
}
existeNaoIntra


retornar fonte;