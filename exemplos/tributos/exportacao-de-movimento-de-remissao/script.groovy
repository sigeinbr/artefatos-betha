arq = Arquivo.novo('remissao.csv', 'csv', [ encoding: 'iso-8859-1', delimitador: ';' ]);

data_inicial = (parametros.data_inicial.valor ? Datas.formatar(parametros.data_inicial.valor,'yyyy-MM-dd') : '1900-01-01') + ' 00:00:00'
data_final =   (parametros.data_final.valor ? Datas.formatar(parametros.data_final.valor,'yyyy-MM-dd') : '2999-12-31') + ' 23:59:59'

// Funções de formato de valor
def formatarValor = { valor ->
	valorFmt = ' ' + (valor + 0.00)
	valorFmt = Caracteres.substituir(valorFmt,'.',',')	
  
  retornar valorFmt
}


arq.escrever = 'Codigo,Ano,Contribuinte,Referente,Credito,DataHora Movimentação,NrProcesso,Valor'

// -------- INICIO DA EXECUÇÃO DO SCRIPT -------------------------
  
  	// FILTRO DO HISTÓRICO DA DÍVIDA

		filtroMovimentacoes = ''
		filtroMovimentacoes += "tipoMovimentacao = 'REMISSAO'"
		filtroMovimentacoes += " and dhMovimentacao >= '$data_inicial' and dhMovimentacao <= '$data_final' "
		

	  	fonteMovimentacoes = Dados.tributos.v2.dividas.movimentacoes;
  		dadosMovimentacoes = fonteMovimentacoes.busca(criterio: filtroMovimentacoes)
  
	  	 
  
  		tipo_movimentacao = ''
      	dt_hr_mov = ''
      	nr_processo = ''
      	valor_tributo = 0
      	valor_correcao = 0
      	valor_juros = 0
      	valor_multa = 0
  
  		hist_div = []
		percorrer (dadosMovimentacoes) { itemMovimentacoes ->
          
          // FILTRO DA DÍVIDA
          
           filtroDividas = ""

			filtroDividas = "id = $itemMovimentacoes.idDivida"

			if(filtro_contribuinte){
				filtroDividas += " and contribuinte.id in (${contribuinte.join(',')}) "
			}  

			if(filtro_credito){
				filtroDividas += " and creditoTributario.id in (${credito.join(',')})"
			}  

			if(ano_div){
				filtroDividas += " and ano = $ano_div"
			}  
         
         
          
          fonteDividas = Dados.tributos.v2.dividas;	
		  dadosDividas = fonteDividas.busca(criterio: filtroDividas)
          
              	cod_divida = 	0
  				ano = 			0
  				contribuinte =  ''
  				referente =     ''
  				credito =		''
          

		  percorrer (dadosDividas) { itemDividas ->
            	cod_divida = 	itemDividas.codigo
            	arq.escrever(cod_divida)
  				ano = 			itemDividas.ano
				arq.escrever(ano)
  				contribuinte =  (itemDividas.contribuinte.cpfCnpj == "" ? "" : itemDividas.contribuinte.cpfCnpj + ' - ')  + itemDividas.contribuinte.nome 
				arq.escrever(contribuinte)
  				referente =     itemDividas.referente.tipo.descricao + ' - ' +itemDividas.referente.codigo
            	arq.escrever(referente)
  				credito =		itemDividas.creditoTributario.abreviatura+ ' - ' +itemDividas.creditoTributario.descricao
            	arq.escrever(credito)
		 
          
	
		//imprimir itemMovimentacoes
      		tipo_movimentacao = itemMovimentacoes.tipoMovimentacao.descricao
      		dt_hr_mov = Datas.formatar(itemMovimentacoes.dhMovimentacao,'dd/MM/yyyy')
            arq.escrever(dt_hr_mov)	
      		nr_processo = itemMovimentacoes.nroProcesso?:''
            arq.escrever(nr_processo)	
      		valor_mov = itemMovimentacoes.vlInscrito?:itemMovimentacoes.vlAnistiaSaldo?: itemMovimentacoes.vlPago?:itemMovimentacoes.vlRemissaoSaldo ?: itemMovimentacoes.vlSaldo?:0
            arq.escrever(formatarValor(valor_mov).subTexto(0, 12))	
            
             arq.novaLinha() 
      }      
	}

Resultado.arquivo(arq);	
	       