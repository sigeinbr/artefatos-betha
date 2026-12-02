utilitarios = Scripts.utilitarios_contabil_cloud.importar();
utils = importar "utils"
enumerador = importar "enumerador"


	esquema = [  
           	 	 	valor_2018_debito: Esquema.numero,
					valor_2018_divida: Esquema.numero,

					valor_2019_debito: Esquema.numero,
					valor_2019_divida: Esquema.numero,

					valor_2020_debito: Esquema.numero,
					valor_2020_divida: Esquema.numero,

					valor_2021_debito: Esquema.numero,
					valor_2021_divida: Esquema.numero,

					valor_2022_debito: Esquema.numero,
					valor_2022_divida: Esquema.numero,

					valor_2023_debito: Esquema.numero,
					valor_2023_divida: Esquema.numero,

					valor_2024_debito: Esquema.numero,
					valor_2024_divida: Esquema.numero,
      
					valor_2025_debito: Esquema.numero,
					valor_2025_divida: Esquema.numero
               ];

	fonte_retorno = Dados.dinamico.v2.novo(esquema)


	valor_2018_debito = 0.00
	valor_2018_divida = 0.00

	valor_2019_debito = 0.00
	valor_2019_divida = 0.00

	valor_2020_debito = 0.00
	valor_2020_divida = 0.00	

	valor_2021_debito = 0.00
	valor_2021_divida = 0.00	

	valor_2022_debito = 0.00
	valor_2022_divida = 0.00	

	valor_2023_debito = 0.00
	valor_2023_divida = 0.00	

	valor_2024_debito = 0.00
	valor_2024_divida = 0.00

	valor_2025_debito = 0.00
	valor_2025_divida = 0.00

def buscaRubrica = {
  
//def buscaRubrica = {w_tipo ->  

listaReceitas = [] 
lista = []  
  
p_ano = Datas.ano(Datas.hoje())  
  
fonteReceitasTributacaoExercicio = Dados.contabilidade.v1.receitasTributacaoExercicio;
camposReceitasTributacaoExercicio = "exercicio.ano,receitaTributacao.id,receitaTributacao.descricao,receitaTributacao.tipo,receitaOrcamentaria.id,receitaOrcamentaria.natureza.numero,receitaOrcamentaria.natureza.descricao,receitaOrcamentaria.natureza.tipo,receitaOrcamentaria.natureza.id,receitaOrcamentaria.numero"
criterioReceitasTributacaoExercicio = "exercicio.ano = $p_ano"
  
dadosReceitasTributacaoExercicio = fonteReceitasTributacaoExercicio.busca(campos: camposReceitasTributacaoExercicio,
                                                                          criterio: criterioReceitasTributacaoExercicio).findAll{it.receitaTributacao.tipo == 'TRIBUTO'}
p_rubrica = ''
  
percorrer(dadosReceitasTributacaoExercicio) { itemReceitasTributacaoExercicio ->
  
	//imprimir itemReceitasTributacaoExercicio
  
 	w_exercicio = p_ano
  
  	
	p_tipoTributacao = ''
	p_nroRubrica = ''
	p_tipoRecOrcamentaria = ""
	p_recOrcamentaria = 0
  
  	
	configuracoesOrcamentarias = utilitarios.configuracoesCloud(w_exercicio);
  	idNaturezaReceita = configuracoesOrcamentarias.find{ item -> item.configuracao == "NATUREZA_RECEITA" };
  	mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);
  
  
  	 p_rubrica = utilitarios.formatarCampo(mascaraNaturezaReceita, itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.numero)	 	
  	 p_rub = itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.numero
  	 p_tipoRecOrcamentaria = itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.descricao
  	 p_nroRubrica = itemReceitasTributacaoExercicio.receitaOrcamentaria.numero
  	 p_recOrcamentaria = itemReceitasTributacaoExercicio.receitaOrcamentaria.id	

  	   
  	listaReceitas << [	
        						p_rubrica : p_rubrica ,	
      							p_rub : p_rub,
                				p_desc_receita : itemReceitasTributacaoExercicio.receitaTributacao.descricao,
  								p_tipoRecOrcamentaria : p_tipoRecOrcamentaria,
  								p_recOrcamentaria : p_recOrcamentaria
        				 	]	
  
 }
  
  	return listaReceitas.findAll{it.p_rub in ['11145111000000','11145111010000','11145111020000','11145111040000','11145111030000','11145111050000','11145111060000','11145111070000','11145111080000','11145111090000','11145111100000']}.collect{it.p_desc_receita}
}

lista = buscaRubrica('TRIBUTO')

lista_receitas = []

percorrer(lista){w->

	fonteReceitas = Dados.tributos.v2.creditosTributarios.receitas;
	filtroReceitas = "receita.descricao = '$w'"
	dadosReceitas = fonteReceitas.busca(criterio: filtroReceitas)

	percorrer (dadosReceitas) { itemReceitas ->
      	lista_receitas << itemReceitas.receita.id
	}
} 

imprimir lista_receitas

lista_rec = lista_receitas.join(',')


		// 2018

			valor_arrec = 0.00
			fonte = Dados.tributos.v2.pagamentos.detalhes;

			criterioD = 	 "dataHoraEstorno is null";
			criterioD +=  " and idReceita in ($lista_rec)";
			criterioD +=  " and dataPagamento >= '2018-01-01' and dataPagamento <= '2018-12-31'"
			//criterioD +=  " and debito.id > 0"
			criterioD +=  " and tipoGuia = 'DEBITO'"

			pagamentosDeb = fonte.busca(criterio: criterioD);
			valor_2018_debito = pagamentosDeb.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}
		

			criterio = 	 "dataHoraEstorno is null";
  			criterio +=  " and idReceita in ($lista_rec)";
			criterio +=  " and dataPagamento >= '2018-01-01' and dataPagamento <= '2018-12-31'"
			//criterio +=  " and divida.id > 0"
			criterio +=  " and (tipoGuia = 'PARCELAMENTO' or tipoGuia = 'DIVIDA_ATIVA')"

			pagamentosDiv = fonte.busca(criterio: criterio);
			valor_2018_divida = pagamentosDiv.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}

		// 2019
	
			valor_arrec = 0.00
			fonte = Dados.tributos.v2.pagamentos.detalhes;

			criterioD = 	 "dataHoraEstorno is null";
  			criterioD +=  " and idReceita in ($lista_rec)";
			criterioD +=  " and dataPagamento >= '2019-01-01' and dataPagamento <= '2019-12-31'"
			//criterioD +=  " and debito.id > 0"
			criterioD +=  " and tipoGuia = 'DEBITO'"

			pagamentosDeb = fonte.busca(criterio: criterioD);
			valor_2019_debito = pagamentosDeb.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}
		

			criterio = 	 "dataHoraEstorno is null";
  			criterio +=  " and idReceita in ($lista_rec)";
			criterio +=  " and dataPagamento >= '2019-01-01' and dataPagamento <= '2019-12-31'"
			//criterio +=  " and divida.id > 0"
			criterio +=  " and (tipoGuia = 'PARCELAMENTO' or tipoGuia = 'DIVIDA_ATIVA')"

			pagamentosDiv = fonte.busca(criterio: criterio);
			valor_2019_divida = pagamentosDiv.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}



		// 2020

			valor_arrec = 0.00
			fonte = Dados.tributos.v2.pagamentos.detalhes;

			criterioD = 	 "dataHoraEstorno is null";
  			criterioD +=  " and idReceita in ($lista_rec)";
			criterioD +=  " and dataPagamento >= '2020-01-01' and dataPagamento <= '2020-12-31'"
			//criterioD +=  " and debito.id > 0"
			criterioD +=  " and tipoGuia = 'DEBITO'"

			pagamentosDeb = fonte.busca(criterio: criterioD);
			valor_2020_debito = pagamentosDeb.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}
		

			criterio = 	 "dataHoraEstorno is null";
  			criterio +=  " and idReceita in ($lista_rec)";
			criterio +=  " and dataPagamento >= '2020-01-01' and dataPagamento <= '2020-12-31'"
			//criterio +=  " and divida.id > 0"
			criterio +=  " and (tipoGuia = 'PARCELAMENTO' or tipoGuia = 'DIVIDA_ATIVA')"

			pagamentosDiv = fonte.busca(criterio: criterio);
			valor_2020_divida = pagamentosDiv.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}


		// 2021

			valor_arrec = 0.00
			fonte = Dados.tributos.v2.pagamentos.detalhes;

			criterioD = 	 "dataHoraEstorno is null";
  			criterioD +=  " and idReceita in ($lista_rec)";
			criterioD +=  " and dataPagamento >= '2021-01-01' and dataPagamento <= '2021-12-31'"
			//criterioD +=  " and debito.id > 0"
			criterioD +=  " and tipoGuia = 'DEBITO'"

			pagamentosDeb = fonte.busca(criterio: criterioD);
			valor_2021_debito = pagamentosDeb.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}
		

			criterio = 	 "dataHoraEstorno is null";
  			criterio +=  " and idReceita in ($lista_rec)";
			criterio +=  " and dataPagamento >= '2021-01-01' and dataPagamento <= '2021-12-31'"
			//criterio +=  " and divida.id > 0"
			criterio +=  " and (tipoGuia = 'PARCELAMENTO' or tipoGuia = 'DIVIDA_ATIVA')"

			pagamentosDiv = fonte.busca(criterio: criterio);
			valor_2021_divida = pagamentosDiv.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}


		// 2022
			
			valor_arrec = 0.00
			fonte = Dados.tributos.v2.pagamentos.detalhes;

			criterioD = 	 "dataHoraEstorno is null";
  			criterioD +=  " and idReceita in ($lista_rec)";
			criterioD +=  " and dataPagamento >= '2022-01-01' and dataPagamento <= '2022-12-31'"
			//criterioD +=  " and debito.id > 0"
			criterioD +=  " and tipoGuia = 'DEBITO'"

			pagamentosDeb = fonte.busca(criterio: criterioD);
			valor_2022_debito = pagamentosDeb.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}
		

			criterio = 	 "dataHoraEstorno is null";
  			criterio +=  " and idReceita in ($lista_rec)";
			criterio +=  " and dataPagamento >= '2022-01-01' and dataPagamento <= '2022-12-31'"
			//criterio +=  " and divida.id > 0"
			criterio +=  " and (tipoGuia = 'PARCELAMENTO' or tipoGuia = 'DIVIDA_ATIVA')"
			

			pagamentosDiv = fonte.busca(criterio: criterio);
			valor_2022_divida = pagamentosDiv.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}
	

		// 2023
		
			valor_arrec = 0.00
			fonte = Dados.tributos.v2.pagamentos.detalhes;

			criterioD = 	 "dataHoraEstorno is null";
  			criterioD +=  " and idReceita in ($lista_rec)";
			criterioD +=  " and dataPagamento >= '2023-01-01' and dataPagamento <= '2023-12-31'"
			//criterioD +=  " and debito.id > 0"
			criterioD +=  " and tipoGuia = 'DEBITO'"

			pagamentosDeb = fonte.busca(criterio: criterioD);
			valor_2023_debito = pagamentosDeb.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}
		

			criterio = 	 "dataHoraEstorno is null";
  			criterio +=  " and idReceita in ($lista_rec)";
			criterio +=  " and dataPagamento >= '2023-01-01' and dataPagamento <= '2023-12-31'"
			//criterio +=  " and divida.id > 0"
			criterio +=  " and (tipoGuia = 'PARCELAMENTO' or tipoGuia = 'DIVIDA_ATIVA')"

			pagamentosDiv = fonte.busca(criterio: criterio);
			valor_2023_divida = pagamentosDiv.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}



		// 2024

			
			fonte = Dados.tributos.v2.pagamentos.detalhes;

			criterioD = 	 "dataHoraEstorno is null";
  			criterioD +=  " and idReceita in ($lista_rec)";
			criterioD +=  " and dataPagamento >= '2024-01-01' and dataPagamento <= '2024-12-31'"
			//criterioD +=  " and debito.id > 0"
			criterioD +=  " and tipoGuia = 'DEBITO'"

			pagamentosDeb = fonte.busca(criterio: criterioD);
			valor_2024_debito = pagamentosDeb.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}
		

			criterio = 	 "dataHoraEstorno is null";
  			criterio +=  " and idReceita in ($lista_rec)";
			criterio +=  " and dataPagamento >= '2024-01-01' and dataPagamento <= '2024-12-31'"
			//criterio +=  " and divida.id > 0"
			criterio +=  " and (tipoGuia = 'PARCELAMENTO' or tipoGuia = 'DIVIDA_ATIVA')"

			pagamentosDiv = fonte.busca(criterio: criterio);
			valor_2024_divida = pagamentosDiv.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}



		// 2025

			valor_arrec = 0.00
			fonte = Dados.tributos.v2.pagamentos.detalhes;

			criterioD = 	 "dataHoraEstorno is null";
  			criterioD +=  " and idReceita in ($lista_rec)";
			criterioD +=  " and dataPagamento >= '2025-01-01' and dataPagamento <= '2025-12-31'"
			//criterioD +=  " and debito.id > 0"
			criterioD +=  " and tipoGuia = 'DEBITO'"

			pagamentosDeb = fonte.busca(criterio: criterioD);
			valor_2025_debito = pagamentosDeb.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}
		

			criterio = 	 "dataHoraEstorno is null";
  			criterio +=  " and idReceita in ($lista_rec)";
			criterio +=  " and dataPagamento >= '2025-01-01' and dataPagamento <= '2025-12-31'"
			//criterio +=  " and divida.id > 0"
			criterio +=  " and (tipoGuia = 'PARCELAMENTO' or tipoGuia = 'DIVIDA_ATIVA')"

			pagamentosDiv = fonte.busca(criterio: criterio);
			valor_2025_divida = pagamentosDiv.sum{(it.valorPagoCorrecao + it.valorPagoCorrecaoParcelada) + (it.valorPagoJuros + it.valorPagoJurosParcelado) + (it.valorPagoMulta + it.valorPagoMultaParcelada) + it.valorPagoLancado}

    	
		linha = 	[
          				valor_2018_debito:valor_2018_debito,
						valor_2018_divida:valor_2018_divida,

						valor_2019_debito:valor_2019_debito,
						valor_2019_divida:valor_2019_divida,

						valor_2020_debito:valor_2020_debito,
						valor_2020_divida:valor_2020_divida,

						valor_2021_debito:valor_2021_debito,
						valor_2021_divida:valor_2021_divida,

						valor_2022_debito:valor_2022_debito,
						valor_2022_divida:valor_2022_divida,

						valor_2023_debito:valor_2023_debito,
						valor_2023_divida:valor_2023_divida,

						valor_2024_debito:valor_2024_debito,
						valor_2024_divida:valor_2024_divida,
          
          				valor_2025_debito:valor_2025_debito,
						valor_2025_divida:valor_2025_divida
				 ]


		fonte_retorno.inserirLinha(linha)


		retornar fonte_retorno;		



