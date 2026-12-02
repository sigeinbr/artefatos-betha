// Origem (Ticket) : 59540
// Ticket 60019: tribuir a regra que se a guia de receita diversa for gerada com data de vencimento original a data limite então a regra deve ser ignorada.
// Não será aplicado para o analista de suporte Felipe

validaData = {dtVctoOriginal,dtVencimentoGuia, cred, contribuinte,tipoCredito -> 
  
  	mensagem = ''
  	data_limite = ''
  	ano_referencia = Datas.ano(Datas.hoje())
  
  	imprimir 'Ano de referência '+Datas.ano(Datas.hoje())
  	imprimir 'Vencimento Original '+dtVctoOriginal
  	imprimir 'Dt de Vencimento Guia '+dtVencimentoGuia
  	imprimir 'Abrev. Crédito '+cred
  	imprimir 'Contribuinte '+contribuinte
  	imprimir 'usuario.id '+usuario.id
  	imprimir 'tipoCredito '+tipoCredito
  
  	se(usuario.id !='FelipeGerolimich'){
      
    	// Busca o código da tabela
  
  			fonteTabelasAuxiliares = Dados.tributos.v2.tabelasAuxiliares;
			filtroTabelasAuxiliares = "descricao = 'Parametrização de vencimento'"
			coditoTabela = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliares, primeiro:true).codigoTabelaAuxiliar
			imprimir 'Código tabela '+coditoTabela
      
      // Busca a data limite conforme o crédito
      		
      		fonteRegistros = Dados.tributos.v2.tabelaAuxiliar.registros;
			filtroRegistros = "campo3int = $ano_referencia and campo1 = '$cred' and campo4 = '$tipoCredito'"		
			dataLimite = fonteRegistros.busca(criterio: filtroRegistros,parametros:["codigoTabelaAuxiliar":coditoTabela],primeiro:true).campo2?:'1800-01-01';
      		data_limite = Datas.data(Numeros.inteiro(Caracteres.subTexto(dataLimite, 0, 4)), Numeros.inteiro(Caracteres.subTexto(dataLimite, 5, 2)), Numeros.inteiro(Caracteres.subTexto(dataLimite, 8, 2)))?:""
			
			imprimir 'Data Limite '+dataLimite
      		imprimir 'Data vcto original '+dtVctoOriginal
      		imprimir 'Em relação ao vencimento original '+Datas.diferencaDias(data_limite, dtVctoOriginal)	
      
      		// Verifica se a data limite foi encontrada pelo crédito
      
      		se (Numeros.inteiro(Caracteres.subTexto(dataLimite, 0, 4))> 1800){
      		
  			    // Verifica se a data limite é menor que a data de vencimento de lançamento (original)	  
      			se (Datas.diferencaDias(data_limite, dtVctoOriginal) <= 0){
	
  					// Verifica se a data de vencimento da segunda via é maior que a data limite
  					imprimir 'Qtde de dias de diferença de data '+ Datas.diferencaDias(data_limite, dtVencimentoGuia)
  
  					se (Datas.diferencaDias(data_limite, dtVencimentoGuia) > 0){
      					imprimir 'Maior que a data limite'
 						mensagem = "A data de vencimento da guia do contribuinte "+contribuinte+", crédito "+cred+", está sendo emitida fora da data limite para emissão "+Datas.formatar(data_limite,"dd/MM/YYYY");		
 						Notificacao.nova(mensagem).para(usuario.id).enviar();	
						suspender mensagem
					}
  
  					return mensagem
				}
            }senao{
              	imprimir 'Valida pelo tipo de crédito'
      			// Valida pelo tipo de Crédito
      			filtroRegistros = "campo3int = $ano_referencia and campo4 = '$tipoCredito' and campo1 is null"		
				dataLimite = fonteRegistros.busca(criterio: filtroRegistros,parametros:["codigoTabelaAuxiliar":coditoTabela],primeiro:true).campo2?:'1800-01-01';
      			data_limite = Datas.data(Numeros.inteiro(Caracteres.subTexto(dataLimite, 0, 4)), Numeros.inteiro(Caracteres.subTexto(dataLimite, 5, 2)), Numeros.inteiro(Caracteres.subTexto(dataLimite, 8, 2)))?:""
              	
              	imprimir 'Data limite pelo crédito '+data_limite
              	se (Numeros.inteiro(Caracteres.subTexto(dataLimite, 0, 4))> 1800){
              		imprimir 'Em relação ao vencimento original '+Datas.diferencaDias(data_limite, dtVctoOriginal)	
              			se (Datas.diferencaDias(data_limite, dtVctoOriginal) <= 0){
                      		se (Datas.diferencaDias(data_limite, dtVencimentoGuia) > 0){
	  							imprimir 'Qtde de dias de diferença de data '+ Datas.diferencaDias(data_limite, dtVencimentoGuia)
	      						imprimir 'Maior que a data limite'
 								mensagem = "A data de vencimento da guia do contribuinte "+contribuinte+", crédito "+cred+", está sendo emitida fora da data limite para emissão "+Datas.formatar(data_limite,"dd/MM/YYYY");		
 								Notificacao.nova(mensagem).para(usuario.id).enviar();	
								suspender mensagem
							}
  
  					return mensagem
				}
		}
    }	
  }
}

Scripts.exportar(validaData: validaData);