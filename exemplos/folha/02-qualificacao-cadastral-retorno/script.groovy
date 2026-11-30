fonteFonteGenerica = Dados.folha.v2.fonteGenerica
utils = importar("limpa_dados_fonte_generica")
limpar = parametros.limpaImportacaoAnterior.selecionado.toString()

if ( limpar == "SIM" ) {
  imprimir "Limpando os dados de Qualificação Cadastral importados anteriormente!"
  utils.excluirDadosPorTipo('esocial_qualificacaoCadastral')
}

// ------------------------------------------------------- PROCESSADO -------------------------------------------------------
layoutProcessado = []
arquivoProcessado = ""
processado = []
processado = parametros.arquivoProc.valor

if ( processado ) {
  def arquivoProcessado = Arquivo.ler(processado, 'csv', [ encoding: 'iso-8859-1' ])
  arquivoProcessado.pularLinhas(1)
  while(arquivoProcessado.contemProximaLinha()) {
    campo = arquivoProcessado.lerLinha().expressao(~/\;/).dividir()
    
    if ( campo.size() < 20 ) { continue }
    
    layoutProcessado.push ([CPF 				 : campo[0],
                            NIS 				 : campo[1],
                            NOME 				 : campo[2],
                            DN 					 : campo[3],
                            COD_NIS_INV 		 : campo[4],
                            COD_CPF_INV 		 : campo[5],
                            COD_NOME_INV 		 : campo[6],
                            COD_DN_INV 			 : campo[7],
                            COD_CNIS_NIS 		 : campo[8],
                            COD_CNIS_DN 		 : campo[9],
                            COD_CNIS_OBITO 		 : campo[10],
                            COD_CNIS_CPF 		 : campo[11],
                            COD_CNIS_CPF_NAO_INF : campo[12],
                            COD_CPF_NAO_CONSTA 	 : campo[13],
                            COD_CPF_NULO 		 : campo[14],
                            COD_CPF_CANCELADO 	 : campo[15],
                            COD_CPF_SUSPENSO 	 : campo[16],
                            COD_CPF_DN 			 : campo[17],
                            COD_CPF_NOME 		 : campo[18].take(1),
                            COD_ORIENTACAO_CPF 	 : campo[19],
                            COD_ORIENTACAO_NIS 	 : campo[20]])
  }
  imprimir 'layoutProcessado: ' + layoutProcessado.toString()
}

// -------------------------------------- INSERE OS DADOS PROCESSADOS NA FONTE GENÉRICA --------------------------------------
if ( layoutProcessado ) {
  Object registroProcessado = [tipoRegistro  : 'esocial_qualificacaoCadastral',
                               identificador : 'qualificacaoCadastralProcessado',
                               conteudo      : layoutProcessado.toString()]
  fonteFonteGenerica.importa(conteudo : registroProcessado)
}

// ------------------------------------------------------- REJEITADO -------------------------------------------------------
rejeitado = []
layoutRejeitado = []
arquivoRejeitado = ""
rejeitado = parametros.arquivoRej.valor
if ( rejeitado ) {
  def arquivoRejeitado = Arquivo.ler(rejeitado, 'csv', [ encoding: 'iso-8859-1' ])
  arquivoRejeitado.pularLinhas(1)
  while(arquivoRejeitado.contemProximaLinha()) {
    campo = arquivoRejeitado.lerLinha().expressao(~/\;/).dividir()
    
    if ( campo.size() < 10 ) { continue }
    
    layoutRejeitado.push ([CPF 			  			: campo[0],
                           NIS 			  			: campo[1],
                           NOME 		  			: campo[2],
                           DN 			  			: campo[3],
                           COD_CPF_INV    			: campo[4],
                           COD_NIS_INV    			: campo[5],
                           COD_NOME_INV   			: campo[6],
                           COD_DN_INV     			: campo[7],
                           COD_CNIS_NIS   			: campo[8],
                           COD_CNIS_DN    			: campo[9],
                           COD_CNIS_OBITO 			: campo[10],
                           COD_CNIS_CPF   			: campo[11],
                           COD_CNIS_CPF_NAO_INF		: campo[12],
                           COD_CPF_NAO_CONSTA		: campo[13],
                           COD_CPF_NULO				: campo[14],
                           COD_CPF_CANCELADO		: campo[15],
                           COD_CPF_SUSPENSO			: campo[16]
                           ])
  }
  imprimir 'layoutRejeitado: ' + layoutRejeitado.toString()
}

// -------------------------------------- INSERE OS DADOS REJEITADOS NA FONTE GENÉRICA --------------------------------------
if ( layoutRejeitado ) {
  Object registroRejeitado = [tipoRegistro  : 'esocial_qualificacaoCadastral',
                              identificador : 'qualificacaoCadastralRejeitado',
                              conteudo 		: layoutRejeitado.toString()]
  
  imprimir "registroRejeitado: " + registroRejeitado
  fonteFonteGenerica.importa(conteudo : registroRejeitado)
}