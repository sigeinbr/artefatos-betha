
dadosAnexo10 = importar ("componente_rreo_anexo10_2022");

/* DEFINIÇÃO DA FONTE DE DADOS DINÂMICA */
esquema = [ exercicioAno: Esquema.caracter,
			exercicioAnoAnt: Esquema.caracter,
			exercicioFinal: Esquema.caracter,
			idProjecao : Esquema.caracter,
		  	listaProjecao: Esquema.objeto([ ano: Esquema.caracter,
											valorReceita: Esquema.numero,
											valorDespesa: Esquema.numero,
											valorResultado: Esquema.numero,
											valorSaldo: Esquema.numero ]),
  			idProjecaoFinanceiro : Esquema.caracter,
  			listaProjecaoFinanceiro: Esquema.objeto([ ano: Esquema.caracter,
													  valorReceita: Esquema.numero,
													  valorDespesa: Esquema.numero,
													  valorResultado: Esquema.numero,
													  valorSaldo: Esquema.numero ]),
		  	listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
		                                       cpf: Esquema.caracter,
		                                       funcao: Esquema.caracter,
		                                       complemento: Esquema.caracter ]) ];

fonte = Dados.dinamico.v2.novo(esquema);

	
/* PARAMETROS */

// Organiza os parâmetros recebidos;
exercicioAno = parametros.exercicio.valor;
segregacao = parametros.segregacao.selecionado.valor;
assinatura = parametros.assinatura?.valor?:null;

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;


if(mostraLog){ imprimir "PARAMETROS NA FONTE DINAMICA: \n exercicioAno: $exercicioAno | segregacao: $segregacao | assinatura: $assinatura | mostraLog: $mostraLog" }

listaDadosAnexo10 = dadosAnexo10.dadosAnexo10RREO(exercicioAno: exercicioAno, segregacao: segregacao, assinatura: assinatura, mostraLog: mostraLog);

// inserindo os dados dentro da linha de dados que será exportada para o relatório;
listaDadosAnexo10.each{ key, value ->

  fonte.inserirLinha([ exercicioAno: value.exercicioAno,
					   exercicioAnoAnt: value.exercicioAnoAnt,
					   exercicioFinal: value.exercicioFinal,
					   idProjecao: value.idProjecao,
					   listaProjecao: value.listaProjecao,
					   idProjecaoFinanceiro: value.idProjecaoFinanceiro,
					   listaProjecaoFinanceiro: value.listaProjecaoFinanceiro,
					   listaAssinaturas: value.listaAssinaturas ]); 

}

retornar fonte;