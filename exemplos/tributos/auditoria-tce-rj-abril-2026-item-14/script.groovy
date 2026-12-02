utilitarios = Scripts.utilitarios_contabil_cloud.importar();
utils = importar "utils"
enumerador = importar "enumerador"

// Funções de formato de valor
def formatarValor = { valor ->
	valorFmt = ' ' + (valor + 0.00)
	valorFmt = Caracteres.substituir(valorFmt,'.',',')	
  
  retornar valorFmt
}

p_ano = Datas.ano(Datas.hoje())

// w_tipo = ['TRIBUTO','CORRECAO','MULTA','JUROS','DIVIDA_ATIVA_TRIBUTARIA','CORRECAO_DIVIDA_ATIVA_TRIBUTARIA','JUROS_DIVIDA_ATIVA_TRIBUTARIA','MULTA_DIVIDA_ATIVA_TRIBUTARIA']

def buscaRubrica = {
  
//def buscaRubrica = {w_tipo ->  

listaReceitas = [] 
lista = []  
  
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
  	
  
  busca = 	listaReceitas.findAll{it.p_rub == '11145111000000'}.collect{it.p_desc_receita}
  
  	return busca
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

data_inicial = parametros.ano_inicial.valor.toString()+'-01-01'
data_final =   parametros.ano_final.valor.toString()+'-12-31'
lista_rec =   lista_receitas.join(",")


ano_inicial = parametros.ano_inicial.valor
ano_final = parametros.ano_final.valor

arrecadacao = []

valor_arrec = 0.00

	
	fonte = Dados.tributos.v2.pagamentos.detalhes;

	criterio = "dataHoraEstorno is null";
  	criterio +=  " and idReceita in ($lista_rec)";
	criterio +=  " and dataPagamento >= '$data_inicial' and dataPagamento <= '$data_final'"
	criterio +=  " and dataPagamento >= '$data_inicial' and dataPagamento <= '$data_final'"
	criterio +=  " and tipoGuia = 'DEBITO'"

	linha = []

	pagamentosDeb = fonte.busca(criterio: criterio);
	for (def pgto : pagamentosDeb){
      
      		imprimir pgto	
	
      		 linha = [  ano_pgto :  Datas.formatar(pgto.pagamento.dataPagamento,'yyyy'), 	
                      	tipo: 'Debito',
					   	valorPagoCorrecao: (pgto.valorPagoCorrecao?:0.00 + pgto.valorPagoCorrecaoParcelada?:0.00),
    					valorPagoJuros: (pgto.valorPagoJuros?:0.00 + pgto.valorPagoJurosParcelado?:0.00),
    					valorPagoMulta: (pgto.valorPagoMulta?:0.00 + pgto.valorPagoMultaParcelada?:0.00),
    					valorPagoLancado : pgto.valorPagoLancado?:0.00
					  ];
      
      		arrecadacao << linha
    }      


	criterioD = "dataHoraEstorno is null";
  	criterioD +=  " and idReceita in ($lista_rec)";
	criterioD +=  " and dataPagamento >= '$data_inicial' and dataPagamento <= '$data_final'"
	criterioD +=  " and dataPagamento >= '$data_inicial' and dataPagamento <= '$data_final'"
	criterioD +=  " and (tipoGuia = 'PARCELAMENTO' or tipoGuia = 'DIVIDA_ATIVA')"

	linha = []

	pagamentosDiv = fonte.busca(criterio: criterioD);
	for (def pgtoDiv : pagamentosDiv){
	
      		imprimir pgtoDiv.divida.id
      
      		 linha = [  ano_pgto :  Datas.formatar(pgtoDiv.pagamento.dataPagamento,'yyyy'), 	
                      	tipo: 'Divida',
					    valorPagoCorrecao: (pgtoDiv.valorPagoCorrecao?:0.00 + pgtoDiv.valorPagoCorrecaoParcelada?:0.00),
    					valorPagoJuros: (pgtoDiv.valorPagoJuros?:0.00 + pgtoDiv.valorPagoJurosParcelado?:0.00),
    					valorPagoMulta: (pgtoDiv.valorPagoMulta?:0.00 + pgtoDiv.valorPagoMultaParcelada?:0.00),
    					valorPagoLancado : pgtoDiv.valorPagoLancado?:0.00
					  ];
      
      		arrecadacao << linha
    }      


	arrecadacao = arrecadacao.sort{a,b -> a.ano_pgto <=> b.ano_pgto ?: a.tipo <=> b.tipo}

	arq = Arquivo.novo('item14.csv', 'csv', [ encoding: 'iso-8859-1', delimitador: ';' ]);

	imprimir arrecadacao


	arq.escrever(' ')

	percorrer(ano_inicial..ano_final){x_ano ->	
      	imprimir x_ano
		arq.escrever(x_ano)
    }
      
	arq.novaLinha()
	arq.escrever('ISS (principal + "multas e juros")')
	
	percorrer(ano_inicial..ano_final){w_ano ->
      	imprimir 'ISS deb'
      	vlrPagoDeb = arrecadacao.findAll{it.ano_pgto.toString() == w_ano.toString() && it.tipo == 'Debito'}.sum{it.valorPagoLancado + it.valorPagoCorrecao + it.valorPagoJuros + it.valorPagoMulta}?:0.00
      	arq.escrever(formatarValor(vlrPagoDeb).subTexto(0, 12))
    } 

	arq.novaLinha()
	arq.escrever('ISS Dívida Ativa (principal + "multas e juros")')

	percorrer(ano_inicial..ano_final){w_ano ->
      	imprimir 'ISS Div'
		vlrPagoDiv = arrecadacao.findAll{it.ano_pgto.toString() == w_ano.toString() && it.tipo == 'Divida'}.sum{it.valorPagoLancado + it.valorPagoCorrecao + it.valorPagoJuros + it.valorPagoMulta}?:0.00
      	arq.escrever(formatarValor(vlrPagoDiv).subTexto(0, 12))
    } 

	arq.novaLinha()
	arq.escrever('Total ISS')

	percorrer(ano_inicial..ano_final){w_ano ->
     	vlrPagoT = arrecadacao.findAll{it.ano_pgto.toString() == w_ano.toString()}.sum{it.valorPagoLancado + it.valorPagoCorrecao + it.valorPagoJuros + it.valorPagoMulta}?:0.00
      	arq.escrever(formatarValor(vlrPagoT).subTexto(0, 12))	
    } 	

Resultado.arquivo(arq);	