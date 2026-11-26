arquivoBens = Arquivo.novo("csv_patrimonio.csv","csv")

p_entidades = parametros.p_entidade.selecionados.valor

header = [
  "entidade_id",
  
  "bem_id",
  "bem_identificacao",
  "bem_descricao",
  "bem_data_aquisicao",
  "bem_tipo_aquisicao_id",
  "bem_tipo_aquisicao_descricao",
  "bem_tipo_comprovante_id",
  "bem_tipo_comprovante_descricao",
  "bem_numeroComprovante",
  "bem_valor_aquisicao",
  "bem_observacoes",
  "bem_data_inicio_depreciacao",
  "bem_ativo",
  "bem_empenho",
  "bem_processo",
  
  "bem_grupoBem_id",
  "bem_grupoBem_descricao",
  "bem_grupoBem_classificacao",
  "bem_grupoBem_vida_util",
  "bem_grupoBem_percentual_depreciacao_anual",
  "bem_grupoBem_percentual_residual",
  
  "bem_estado_conservacao_id",
  "bem_estado_conservacao_descricao",
  
  "bem_organogramaN1_id",
  "bem_organogramaN1_numero",
  "bem_organogramaN1_descricao",
  "bem_organogramaN3_id",
  "bem_organogramaN3_numero",
  "bem_organogramaN3_descricao",
  
  "bem_localizacao_fisica_id",
  "bem_localizacao_fisica_descricao",
  
  "bem_responsavel_id",
  "bem_responsavel_nome",
  "bem_responsavel_cpf",
  "bem_responsavel_data_nascimento",
  "bem_responsavel_logradouro",
  "bem_responsavel_numero",
  "bem_responsavel_complemento",
  "bem_responsavel_bairro",
  "bem_responsavel_cidade_ibge",
  "bem_resposavel_cidade_descricao",
  "bem_resposavel_estado_sigla",
  "bem_responsavel_cep",
  "bem_responsavel_telefone",
  "bem_responsavel_celular",
  "bem_responsavel_email",
  
  "bem_fornecedor_id",
  "bem_fornecedor_nome",
  "bem_fornecedor_tipo_pessoa",
  "bem_fornecedor_cpf_cnpj",
  "bem_fornecedor_logradouro",
  "bem_fornecedor_numero",
  "bem_fornecedor_complmento",
  "bem_fornecedor_bairro",
  "bem_fornecedor_cidade_ibge",
  "bem_fornecedor_cidade_descricao",
  "bem_fornecedor_estado_sigla",
  "bem_fornecedor_cep",
  "bem_fornecedor_telefone",
  "bem_fornecedor_celular",
  "bem_fornecedor_email",
  
  "movimento_id",
  "movimento_dataHora",
  "movimento_tipo",
  "movimento_valor",
  
  "deprec_id",
  "deprec_num",
  "deprec_data",
  "deprec_observacoes",
  
  "baixa_id",
  "baixa_num",
  "baixa_data",
  "baixa_tipoBaixa_id",
  "baixa_tipoBaixa_descricao",
  "baixa_numProcesso",
  "baixa_anoProcesso",
  "baixa_observacoes",
  
  "baixa_responsavel_id",
  "baixa_responsavel_nome",
  "baixa_responsavel_cpf",
  "baixa_responsavel_data_nascimento",
  "baixa_responsavel_logradouro",
  "baixa_responsavel_numero",
  "baixa_responsavel_complemento",
  "baixa_responsavel_bairro",
  "baixa_responsavel_cidade_ibge",
  "baixa_responsavel_cidade_descricao",
  "baixa_responsavel_estado_sigla",
  "baixa_responsavel_cep",
  "baixa_responsavel_telefone",
  "baixa_responsavel_celular",
  "baixa_responsavel_email",
  
  "reav_id",
  "reav_num",
  "reav_data",
  "reav_observacoes",
  "reav_valor_anterior",
  "reav_valor_reavaliado",
  
  "reav_responsavel_id",
  "reav_responsavel_nome",
  "reav_responsavel_cpf",
  "reav_responsavel_data_nascimento",
  "reav_responsavel_logradouro",
  "reav_responsavel_numero",
  "reav_responsavel_complemento",
  "reav_responsavel_bairro",
  "reav_responsavel_cidade_ibge",
  "reav_responsavel_cidade_descricao",
  "reav_responsavel_estado_sigla",
  "reav_responsavel_cep",
  "reav_responsavel_telefone",
  "reav_responsavel_celular",
  "reav_responsavel_email",
  
  "transf_id",
  "transf_num",
  "transf_data",
  "transf_classificacao",
  "transf_observacoes",
  
  "transf_organogramaN1_id",
  "transf_organogramaN1_numero",
  "transf_organogramaN1_descricao",
  
  "transf_grupoBem_id",
  "transf_grupoBem_descricao",
  "transf_grupoBem_classificacao",
  "transf_grupoBem_vida_util",
  "transf_grupoBem_percentual_depreciacao_anual",
  "transf_grupoBem_percentual_residual",
  
  "transf_localizacao_fisica_id",
  "transf_localizacao_fisica_descricao",
  
  "transf_responsavel_id",
  "transf_responsavel_nome",
  "transf_responsavel_cpf",
  "transf_responsavel_data_nascimento",
  "transf_responsavel_logradouro",
  "transf_responsavel_numero",
  "transf_responsavel_complemento",
  "transf_responsavel_bairro",
  "transf_responsavel_cidade_ibge",
  "transf_responsavel_cidade_descricao",
  "transf_responsavel_estado_sigla",
  "transf_responsavel_cep",
  "transf_responsavel_telefone",
  "transf_responsavel_celular",
  "transf_responsavel_email",
  "estorno_motivo",
  "estorno_data"
]

arquivoBens.escrever(header.join("¬"))
arquivoBens.novaLinha()

//montando mapa de responsaveis
fonteResponsaveis = Dados.patrimonio.v1.pessoas.responsaveis;
camposResp = "id, pessoa(id, nome, cpfCnpj, pessoaFisica.dataNascimento, telefone, celular, email)"
mapaResp = fonteResponsaveis.busca(campos:camposResp).groupBy{it.id}

//montando mapa de grupos
fonteGruposBem = Dados.patrimonio.v1.gruposBem;
camposGruposBem = "id, descricao, tipoBem.classificacao, vidaUtil, percentualDepreciacaoAnual, percentualValorResidual"
mapaGruposBem = fonteGruposBem.busca(campos:camposGruposBem, criterio:"entidade.id in (${p_entidades.join(',')})").groupBy{it.id}

//montando mapa de localizações físicas
fonteLF = Dados.patrimonio.v1.localizacoesFisicas;
mapaLF = fonteLF.busca(campos: "id, descricao").groupBy{it.id}

//pegando lista de organogramas nível 1
fonteOrg = Dados.patrimonio.v1.organogramas;
listaOrg1 = fonteOrg.busca(campos: "id, numero, descricao", criterio:"nivel = 1").collect{it}

//montando mapa de organogramas nível 3
fonteOrg = Dados.patrimonio.v1.organogramas;
mapaOrg = fonteOrg.busca(campos: "id, numero, descricao", criterio:"nivel = 3").groupBy{it.id}

lista_origem = ['AQUISICAO','DEPRECIACAO','BAIXA','REAVALIACAO','TRANSFERENCIA_ENTRADA','TRANSFERENCIA_SAIDA', 'ESTORNO']

lista_origem.each{ origem ->
  camposMov = "id, dhMovimento, origem, vlMovimento, bem(id, numeroRegistro, entidade.id), grupoBem.id, organograma.id"
  
  //buscando apenas os campos necessário de acordo com a origem da vez
  if(origem == "AQUISICAO"){
    camposMov += ", bem(descricao, dataAquisicao, numeroPlaca, numeroComprovante, observacao, numeroAnoEmpenho, numeroAnoProcesso, situacaoBem, entidade.id, tipoAquisicao(id,descricao), tipoComprovante(id, descricao), responsavel(id, pessoa.id), organograma.id, localizacaoFisica.id, grupoBem.id, estadoConservacao(id, descricao), bemValores(dtInicioDepreciacao, vlAquisicao), fornecedor(id, pessoa(id, nome, tipo, cpfCnpj, telefone, celular, email)))"
  }else if(origem == "DEPRECIACAO"){
    camposMov += ", depreciacao(id, nroLote, dhDepreciacao, observacao, vlTotalDepreciacao)"
  }else if(origem == "BAIXA"){
    camposMov += ", baixa(id, numeroLote, dhBaixa, tipoBaixa(id, descricao), responsavel(id, pessoa.id), numeroProcesso, anoProcesso, observacao)"
  }else if(origem == "REAVALIACAO"){
    camposMov += ", reavaliacao(id, numeroLote, dhReavaliacao, observacao, responsavel(id, pessoa.id))"
  }else if(origem in ["TRANSFERENCIA_ENTRADA","TRANSFERENCIA_SAIDA"]){
    camposMov += ", transferencia(id, nroTransferencia, dhTransferencia, responsavel(id, pessoa.id), organograma.id, localizacaoFisica.id, grupoBem.id, tipoTransferencia.classificacao, observacao)"
  }else if(origem == "ESTORNO"){
    camposMov += ", estorno(motivo, dhEstorno), bem(estadoConservacao(id,descricao), localizacaoFisica.id, responsavel.id, numeroPlaca, descricao)"
  }
  
  fonteMov = Dados.patrimonio.v1.bens.movimentos;
  criterioMov = "origem = '$origem' and bem.entidade.id in (${p_entidades.join(',')})"
  dadosMov = fonteMov.busca(campos:camposMov, criterio:criterioMov)
  
  percorrer (dadosMov) { ibm ->
    //Grupos > classificações 
    //Organograma N1 > centro de custos
    //Organograma analítico > localização física
    
    fornec_dadosEnd = null
    resp_dadosEnd = null
    reavaliacaoDados = null
    organogramaDestino = null
    resp_baixaEnd = null
    resp_reavEnd = null
    resp_transfEnd = null
    
    //buscando organograma V1    
    dadosOrg = listaOrg1.find{it.numero.take(2) == mapaOrg[ibm.organograma?.id]?.get(0)?.numero?.take(2)?:""}
    
    se(ibm.origem == "AQUISICAO"){
      //buscando endereço do fornecedor
      if(ibm.bem.fornecedor.id?:false){
        fornec_fonteEnd = Dados.patrimonio.v1.pessoas.enderecos;
        fornec_camposEnd = "numero, complemento, bairro(nome), municipio(codigoIBGE, nome, estado.uf), cep, logradouro(nome)"
        fornec_dadosEnd = fornec_fonteEnd.busca(campos:fornec_camposEnd, criterio:"pessoa.id = $ibm.bem.fornecedor.pessoa.id and ordem = 1", primeiro:true)
      }
      
      //buscando informações do responsável
      if(ibm.bem?.responsavel?.id?:false){
        resp_fonteEnd = Dados.patrimonio.v1.pessoas.enderecos;
        resp_camposEnd = "numero, complemento, bairro(nome), municipio(codigoIBGE, nome, estado.uf), cep, logradouro(nome)"
        resp_dadosEnd = resp_fonteEnd.busca(campos:resp_camposEnd, criterio:"pessoa.id = $ibm.bem.responsavel.pessoa.id and ordem = 1", primeiro:true)
      }
    }
    
    //se o movimento for de reavaliação eu busco os valores desta reavaliação para este bem específico
    se(ibm.origem == "REAVALIACAO"){
      fonteRB = Dados.patrimonio.v1.reavaliacaoBens;
      criterioRB = "bem.id = $ibm.bem.id and reavaliacao.codigo = $ibm.reavaliacao.id"
      reavaliacaoDados = fonteRB.busca(campos: "vlBem, diferenca", criterio:criterioRB, primeiro:true)
    }
    
    //se o movimento for de transferência de organograma, eu busco qual foi o organograma de destino, considerando apenas o N1
    se(ibm.origem == "TRANSFERENCIA_ENTRADA" && (ibm.transferencia?.tipoTransferencia.classificacao?:"") == "ORGANOGRAMA"){
      fonteOrg = Dados.patrimonio.v1.organogramas;
      criterioOrg = "numero like '${mapaOrg[ibm.transferencia?.organograma?.id]?.get(0)?.numero.take(2)}%' and nivel = 1"
      organogramaDestino = fonteOrg.busca(campos:"numero, descricao, id", criterio:criterioOrg, primeiro:true)
    }
    
    //buscando informações do responsável da baixa
    if(ibm.baixa?.responsavel?.id?:false){
      resp_fonteEnd = Dados.patrimonio.v1.pessoas.enderecos;
      resp_camposEnd = "numero, complemento, bairro(nome), municipio(codigoIBGE, nome, estado.uf), cep, logradouro(nome)"
      resp_dadosEnd = resp_fonteEnd.busca(campos:resp_camposEnd, criterio:"pessoa.id = $ibm.baixa.responsavel.pessoa.id and ordem = 1", primeiro:true)
    }
    
    //buscando informações do responsável da reavaliação
    if(ibm.reavaliacao?.responsavel?.id?:false){
      resp_fonteEnd = Dados.patrimonio.v1.pessoas.enderecos;
      resp_camposEnd = "numero, complemento, bairro(nome), municipio(codigoIBGE, nome, estado.uf), cep, logradouro(nome)"
      resp_dadosEnd = resp_fonteEnd.busca(campos:resp_camposEnd, criterio:"pessoa.id = $ibm.reavaliacao.responsavel.pessoa.id and ordem = 1", primeiro:true)
    }
    
    //buscando informações do responsável da transferencia
    if(ibm.transferencia?.responsavel?.id?:false){
      resp_fonteEnd = Dados.patrimonio.v1.pessoas.enderecos;
      resp_camposEnd = "numero, complemento, bairro(nome), municipio(codigoIBGE, nome, estado.uf), cep, logradouro(nome)"
      resp_dadosEnd = resp_fonteEnd.busca(campos:resp_camposEnd, criterio:"pessoa.id = $ibm.transferencia.responsavel.pessoa.id and ordem = 1", primeiro:true)
    }
    
    linha = [
      ibm.bem.entidade.id,																						    	//entidade_id
      
      ibm.bem?.numeroRegistro?:"",	                                     	                              				//bem_id
      ibm.bem?.numeroPlaca?:"",	                                                          				          		//bem_identificacao
      ibm.bem?.descricao?:"",	                                                              			          		//bem_descricao
      ibm.bem?.dataAquisicao?:"",                                  							   		          			//bem_data_aquisicao
      ibm.bem?.tipoAquisicao?.id?:"",																			    	//bem_tipo_aquisicao_id
      ibm.bem?.tipoAquisicao?.descricao?:"", 																	    	//bem_tipo_aquisicao_descricao
      ibm.bem?.tipoComprovante?.id?:"",																		        	//bem_tipo_comprovante_id
      ibm.bem?.tipoComprovante?.descricao?:"",																        	//bem_tipo_comprovante_descricao
      ibm.bem?.numeroComprovante?:"",																			    	//bem_numeroComprovante
      ibm.bem?.bemValores.vlAquisicao?:"",	                                                  		          			//bem_valor_aquisicao
      ibm.bem?.observacao?:"",	                                                              		          			//bem_observacoes
      ibm.bem?.bemValores?.dtInicioDepreciacao?:"",                    								          			//bem_data_inicio_depreciacao
      !(ibm.bem.situacaoBem in ['BAIXADO']),	                                         						    	//bem_ativo
      ibm.bem?.numeroAnoEmpenho?:"",																			    	//bem_empenho
      ibm.bem?.numeroAnoProcesso?:"",																			    	//bem_processo
      
      ibm.grupoBem?.id?:"",                                                                  			          		//bem_grupoBem_id
      mapaGruposBem[ibm.grupoBem?.id]?.get(0)?.descricao?:"",	                        								//bem_grupoBem_descricao
      mapaGruposBem[ibm.grupoBem?.id]?.get(0)?.tipoBem?.classificacao?:"",	                                   			//bem_grupoBem_classificacao
      mapaGruposBem[ibm.grupoBem?.id]?.get(0)?.vidaUtil?:"",															//bem_grupoBem_vida_util
      mapaGruposBem[ibm.grupoBem?.id]?.get(0)?.percentualDepreciacaoAnual?:"",											//bem_grupoBem_percentual_depreciacao_anual
      mapaGruposBem[ibm.grupoBem?.id]?.get(0)?.percentualValorResidual?:"",	   											//bem_grupoBem_percentual_residual
      
      ibm.bem?.estadoConservacao?.id?:"",			                                          					    	//bem_estado_conservacao_id
      ibm.bem?.estadoConservacao?.descricao?:"",	                                          			          		//bem_estado_conservacao_descricao
      
      dadosOrg?.id?:"",	                                                                   						    	//bem_organogramaN1_id
      dadosOrg?.numero != null ? "${dadosOrg?.numero.take(2)}.000.00000" : "",											//bem_organogramaN1_numero
      dadosOrg?.descricao?:"",                                                            					        	//bem_organogramaN1_descricao
      ibm.organograma?.id?:"",																			        		//bem_organogramaN3_id
      mapaOrg[ibm.organograma?.id]?.get(0)?.numero?:"",																	//bem_organogramaN3_numero
      mapaOrg[ibm.organograma?.id]?.get(0)?.descricao?:"",                                                    			//bem_organogramaN3_descricao
      
      ibm.bem?.localizacaoFisica?.id?:"",                                                                   			//bem_localizacao_fisica_id
      mapaLF[ibm.bem?.localizacaoFisica?.id]?.get(0)?.descricao?:"",													//bem_localizacao_fisica_descricao
      
      ibm.bem?.responsavel?.id?:"",                                                           		          			//bem_responsavel_id
      mapaResp[ibm.bem?.responsavel?.id]?.get(0)?.pessoa?.nome?:"",                                                  	//bem_responsavel_nome
      mapaResp[ibm.bem?.responsavel?.id]?.get(0)?.pessoa?.cpfCnpj?:"",                     					      		//bem_responsavel_cpf
      mapaResp[ibm.bem?.responsavel?.id]?.get(0)?.pessoa?.pessoaFisica?.dataNascimento?:"",    				 			//bem_responsavel_data_nascimento
      resp_dadosEnd?.logradouro?.nome?:"",                                              					        	//bem_responsavel_logradouro
      resp_dadosEnd?.numero?:"",                                                        					        	//bem_responsavel_numero
      resp_dadosEnd?.complemento?:"",                                                   					        	//bem_responsavel_complemento
      resp_dadosEnd?.bairro?.nome?:"",                                                  					        	//bem_responsavel_bairro
      resp_dadosEnd?.municipio?.codigoIBGE?:"",                                          					        	//bem_responsavel_cidade_ibge
      resp_dadosEnd?.municipio?.nome?:"",									          							    	//bem_resposavel_cidade_descricao
      resp_dadosEnd?.municipio?.estado?.uf?:"",							              						        	//bem_resposavel_estado_sigla
      resp_dadosEnd?.cep?:"",                                                           					        	//bem_responsavel_cep
      mapaResp[ibm.bem?.responsavel?.id]?.get(0)?.pessoa?.telefone?:"",                                          		//bem_responsavel_telefone
      mapaResp[ibm.bem?.responsavel?.id]?.get(0)?.pessoa?.celular?:"",                                           		//bem_responsavel_celular
      mapaResp[ibm.bem?.responsavel?.id]?.get(0)?.pessoa?.email?:"",                                             		//bem_responsavel_email
      
      ibm.bem?.fornecedor?.id?:"",													  		  				        	//bem_fornecedor_id
      ibm.bem?.fornecedor?.pessoa?.nome?:"",										  		  					    	//bem_fornecedor_nome
      ibm.bem?.fornecedor?.pessoa?.tipo ? (ibm.bem.fornecedor.pessoa.tipo == "FISICA" ? "F" : "J") : "",				//bem_fornecedor_tipo_pessoa
      ibm.bem?.fornecedor?.pessoa?.cpfCnpj?:"",												  				        	//bem_fornecedor_cpf_cnpj
      fornec_dadosEnd?.logradouro?.nome?:"",									          						    	//bem_fornecedor_logradouro
      fornec_dadosEnd?.numero ? "¨$fornec_dadosEnd.numero¨" : "",					      						    	//bem_fornecedor_numero
      fornec_dadosEnd?.complemento?:"",										          						        	//bem_fornecedor_complmento
      fornec_dadosEnd?.bairro?.nome?:"",										          						    	//bem_fornecedor_bairro
      fornec_dadosEnd?.municipio?.codigoIBGE?:"",									              	                	//bem_fornecedor_cidade_ibge
      fornec_dadosEnd?.municipio?.nome?:"",									          						        	//bem_fornecedor_cidade_descricao
      fornec_dadosEnd?.municipio?.estado?.uf?:"",							              			                	//bem_fornecedor_estado_sigla
      fornec_dadosEnd?.cep?:"",												          						        	//bem_fornecedor_cep
      ibm.bem?.fornecedor?.pessoa?.telefone?:"",										  						    	//bem_fornecedor_telefone
      ibm.bem?.fornecedor?.pessoa?.celular?:"",										  						        	//bem_fornecedor_celular
      ibm.bem?.fornecedor?.pessoa?.email?:"",											  						    	//bem_fornecedor_email
      
      ibm.id,																		              				    	//movimento_id
      ibm.dhMovimento?:"", 							              				    								    //movimento_dataHora
      ibm.origem,																	              				    	//movimento_tipo
      ibm.vlMovimento?:0, 														              				        	//movimento_valor
      
      ibm.depreciacao?.id?:"",													              				        	//deprec_id
      ibm.depreciacao?.nroLote?:"", 																					//deprec_num
      ibm.depreciacao?.dhDepreciacao?:"",				          						    					    	//deprec_data
      ibm.depreciacao?.observacao?:"", 											              				        	//deprec_observacoes
      
      ibm.baixa?.id?:"",															              				    	//baixa_id
      ibm.baixa?.numeroLote?:"", 																						//baixa_num
      ibm.baixa?.dhBaixa?:"",							              											    	//baixa_data
      ibm.baixa?.tipoBaixa?.id?:"", 												              				    	//baixa_tipoBaixa_id
      ibm.baixa?.tipoBaixa?.descricao?:"", 										              				        	//baixa_tipoBaixa_descricao
      ibm.baixa?.numeroProcesso?:"", 											              					    	//baixa_numProcesso
      ibm.baixa?.anoProcesso?:"", 												              				        	//baixa_anoProcesso
      ibm.baixa?.observacao?:"", 												              					    	//baixa_observacoes
      
      ibm.baixa?.responsavel?.id?:"", 											              				        	//baixa_responsavel_id
      mapaResp[ibm.baixa?.responsavel?.id]?.get(0)?.pessoa?.nome?:"",                                                  	//baixa_responsavel_nome
      mapaResp[ibm.baixa?.responsavel?.id]?.get(0)?.pessoa?.cpfCnpj?:"",                     					      	//baixa_responsavel_cpf
      mapaResp[ibm.baixa?.responsavel?.id]?.get(0)?.pessoa?.pessoaFisica?.dataNascimento?:"",    						//baixa_responsavel_data_nascimento
      resp_baixaEnd?.logradouro?.nome?:"",                                              						    	//baixa_responsavel_logradouro
      resp_baixaEnd?.numero?:"",                                                        						    	//baixa_responsavel_numero
      resp_baixaEnd?.complemento?:"",                                                   						    	//baixa_responsavel_complemento
      resp_baixaEnd?.bairro?.nome?:"",                                                  						    	//baixa_responsavel_bairro
      resp_baixaEnd?.municipio?.codigoIBGE?:"",                                          						    	//baixa_responsavel_cidade_ibge
      resp_baixaEnd?.municipio?.nome?:"",									          							    	//baixa_responsavel_cidade_descricao
      resp_baixaEnd?.municipio?.estado?.uf?:"",							              						        	//baixa_responsavel_estado_sigla
      resp_baixaEnd?.cep?:"",                                                           						    	//baixa_responsavel_cep
      mapaResp[ibm.baixa?.responsavel?.id]?.get(0)?.pessoa?.telefone?:"",                                          		//baixa_responsavel_telefone
      mapaResp[ibm.baixa?.responsavel?.id]?.get(0)?.pessoa?.celular?:"",                                           		//baixa_responsavel_celular
      mapaResp[ibm.baixa?.responsavel?.id]?.get(0)?.pessoa?.email?:"",                                             		//baixa_responsavel_email
      
      ibm.reavaliacao?.id?:"", 																				        	//reav_id
      ibm.reavaliacao?.numeroLote?:"",																					//reav_num
      ibm.reavaliacao?.dhReavaliacao?:"", 																	        	//reav_data
      ibm.reavaliacao?.observacao?:"", 																		        	//reav_observacoes
      (reavaliacaoDados?.vlBem?:0) - (reavaliacaoDados?.diferenca?:0), 										        	//reav_valor_anterior
      reavaliacaoDados?.vlBem?:0, 																			        	//reav_valor_reavaliado
      
      ibm.reavaliacao?.responsavel?.id?:"", 																	    	//reav_responsavel_id
      mapaResp[ibm.reavaliacao?.responsavel?.id]?.get(0)?.pessoa?.nome?:"",                                             //reav_responsavel_nome
      mapaResp[ibm.reavaliacao?.responsavel?.id]?.get(0)?.pessoa?.cpfCnpj?:"",                     					    //reav_responsavel_cpf
      mapaResp[ibm.reavaliacao?.responsavel?.id]?.get(0)?.pessoa?.pessoaFisica?.dataNascimento?:"", 					//reav_responsavel_data_nascimento
      resp_reavEnd?.logradouro?.nome?:"",                                              						        	//reav_responsavel_logradouro
      resp_reavEnd?.numero?:"",                                                        						        	//reav_responsavel_numero
      resp_reavEnd?.complemento?:"",                                                   						        	//reav_responsavel_complemento
      resp_reavEnd?.bairro?.nome?:"",                                                  						        	//reav_responsavel_bairro
      resp_reavEnd?.municipio?.codigoIBGE?:"",                                          						    	//reav_responsavel_cidade_ibge
      resp_reavEnd?.municipio?.nome?:"",									          							    	//reav_responsavel_cidade_descricao
      resp_reavEnd?.municipio?.estado?.uf?:"",							              						        	//reav_responsavel_estado_sigla
      resp_reavEnd?.cep?:"",                                                           						        	//reav_responsavel_cep
      mapaResp[ibm.reavaliacao?.responsavel?.id]?.get(0)?.pessoa?.telefone?:"",                                         //reav_responsavel_telefone
      mapaResp[ibm.reavaliacao?.responsavel?.id]?.get(0)?.pessoa?.celular?:"",                                          //reav_responsavel_celular
      mapaResp[ibm.reavaliacao?.responsavel?.id]?.get(0)?.pessoa?.email?:"",                                            //reav_responsavel_email
      
      ibm.transferencia?.id?:"", 																						//transf_id
      ibm.transferencia?.nroTransferencia?:"",																			//transf_num
      ibm.transferencia?.dhTransferencia?:"", 								        									//transf_data
      ibm.transferencia?.tipoTransferencia?.classificacao?:"", 												 			//transf_classificacao
      ibm.transferencia?.observacao?:"", 																				//transf_observacoes
      
      organogramaDestino?.id?:"", 																						//transf_organogramaN1_id
      organogramaDestino?.numero != null ? "${organogramaDestino?.numero.take(2)}.000.00000" : "",						//transf_organogramaN1_numero
      organogramaDestino?.descricao?:"",                                                           						//transf_organogramaN1_descricao
      
      ibm.transferencia?.grupoBem?.id?:"", 																				//transf_grupoBem_id
      mapaGruposBem[ibm.transferencia?.grupoBem?.id]?.get(0)?.descricao?:"",	                  						//transf_grupoBem_descricao
      mapaGruposBem[ibm.transferencia?.grupoBem?.id]?.get(0)?.tipoBem?.classificacao?:"",	      						//transf_grupoBem_classificacao
      mapaGruposBem[ibm.transferencia?.grupoBem?.id]?.get(0)?.vidaUtil?:"",	                    						//transf_grupoBem_vida_util
      mapaGruposBem[ibm.transferencia?.grupoBem?.id]?.get(0)?.percentualDepreciacaoAnual?:"",	     					//transf_grupoBem_percentual_depreciacao_anual
      mapaGruposBem[ibm.transferencia?.grupoBem?.id]?.get(0)?.percentualValorResidual?:"",	      						//transf_grupoBem_percentual_residual
      
      ibm.transferencia?.localizacaoFisica?.id?:"", 															    	//transf_localizacao_fisica_id
      mapaLF[ibm.transferencia?.localizacaoFisica?.id]?.get(0)?.descricao?:"",											//transf_localizacao_fisica_descricao
      
      ibm.transferencia?.responsavel?.id?:"", 															            	//transf_responsavel_id
      mapaResp[ibm.transferencia?.responsavel?.id]?.get(0)?.pessoa?.nome?:"",                                           //transf_responsavel_nome
      mapaResp[ibm.transferencia?.responsavel?.id]?.get(0)?.pessoa?.cpfCnpj?:"",                     					//transf_responsavel_cpf
      mapaResp[ibm.transferencia?.responsavel?.id]?.get(0)?.pessoa?.pessoaFisica?.dataNascimento?:"",					//transf_responsavel_data_nascimento
      resp_transfEnd?.logradouro?.nome?:"",                                              						    	//transf_responsavel_logradouro
      resp_transfEnd?.numero?:"",                                                        						    	//transf_responsavel_numero
      resp_transfEnd?.complemento?:"",                                                   						    	//transf_responsavel_complemento
      resp_transfEnd?.bairro?.nome?:"",                                                  						    	//transf_responsavel_bairro
      resp_transfEnd?.municipio?.codigoIBGE?:"",                                          					        	//transf_responsavel_cidade_ibge
      resp_transfEnd?.municipio?.nome?:"",									          						        	//transf_responsavel_cidade_descricao
      resp_transfEnd?.municipio?.estado?.uf?:"",							              						    	//transf_responsavel_estado_sigla
      resp_transfEnd?.cep?:"",                                                           						    	//transf_responsavel_cep
      mapaResp[ibm.transferencia?.responsavel?.id]?.get(0)?.pessoa?.telefone?:"",                                       //transf_responsavel_telefone
      mapaResp[ibm.transferencia?.responsavel?.id]?.get(0)?.pessoa?.celular?:"",                                        //transf_responsavel_celular
      mapaResp[ibm.transferencia?.responsavel?.id]?.get(0)?.pessoa?.email?:"",                                          //transf_responsavel_email
      
      ibm.estorno?.motivo?:"", 																							//estorno_motivo
      ibm.estorno?.dhEstorno?:""																						//estorno_data
    ]
    
    linha = linha.collect{
      retorno = ""
      
      if(it == ""){
        retorno = ""
      }else if(Numeros.ehNumero(it.toString()) && "$it".size() < 10){
        retorno = it
      }else if(it.getClass().toString() == "class java.util.Date"){
        if(it.formatar('yyyy-MM-dd') == "1800-01-01"){
        	retorno = ""
        }else{
        	retorno = it.formatar("yyyy-MM-dd HH:mm:ss")
        }
      }else if("$it".take(1) == "¨"){
        retorno = it
      }else if(it in ["true","false"]){
        retorno = it
      }else{
        retorno = "¨$it¨"
      }
      
      return retorno
    }
    
    arquivoBens.escrever(linha.join('¬'))
    arquivoBens.novaLinha()
  }
}

Resultado.arquivo(arquivoBens)

//não compensa tirar do mapa, em bases grandes eu posso ter mais centenas a mais de transferencias que responsaveis