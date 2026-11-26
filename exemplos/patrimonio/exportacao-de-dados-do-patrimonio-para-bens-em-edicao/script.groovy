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
  "movimento_valor"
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

camposMov = "id, numeroRegistro, entidade.id, grupoBem.id, organograma.id, descricao, dataAquisicao, numeroPlaca, numeroComprovante, observacao, numeroAnoEmpenho, numeroAnoProcesso, bemValores.vlAquisicao, situacaoBem, entidade.id, tipoAquisicao(id,descricao), tipoComprovante(id, descricao), responsavel(id, pessoa.id), organograma.id, localizacaoFisica.id, grupoBem.id, estadoConservacao(id, descricao), bemValores(dtInicioDepreciacao, vlAquisicao), fornecedor(id, pessoa(id, nome, tipo, cpfCnpj, telefone, celular, email))"


fonteMov = Dados.patrimonio.v1.bens;
criterioMov = "entidade.id in (${p_entidades.join(',')}) and situacaoBem = 'EM_EDICAO'"
dadosMov = fonteMov.busca(campos:camposMov, criterio:criterioMov)

percorrer (dadosMov) { bem ->    
  fornec_dadosEnd = null
  resp_dadosEnd = null
  
  //buscando organograma V1    
  dadosOrg = listaOrg1.find{it.numero.take(2) == mapaOrg[bem.organograma?.id]?.get(0)?.numero?.take(2)?:""}
  
  //buscando endereço do fornecedor
  if(bem?.fornecedor.id?:false){
    fornec_fonteEnd = Dados.patrimonio.v1.pessoas.enderecos;
    fornec_camposEnd = "numero, complemento, bairro(nome), municipio(codigoIBGE, nome, estado.uf), cep, logradouro(nome)"
    fornec_dadosEnd = fornec_fonteEnd.busca(campos:fornec_camposEnd, criterio:"pessoa.id = $bem.fornecedor.pessoa.id and ordem = 1", primeiro:true)
  }
  
  //buscando informações do responsável
  if(bem?.responsavel?.id?:false){
    resp_fonteEnd = Dados.patrimonio.v1.pessoas.enderecos;
    resp_camposEnd = "numero, complemento, bairro(nome), municipio(codigoIBGE, nome, estado.uf), cep, logradouro(nome)"
    resp_dadosEnd = resp_fonteEnd.busca(campos:resp_camposEnd, criterio:"pessoa.id = $bem.responsavel.pessoa.id and ordem = 1", primeiro:true)
  }
  
  linha = [
    bem.entidade.id,																						    			//entidade_id
    
    bem?.numeroRegistro?:"",	                                     	                              						//bem_id
    bem?.numeroPlaca?:"",	                                                          				          				//bem_identificacao
    bem?.descricao?:"",	                                                              			          				//bem_descricao
    bem?.dataAquisicao?:"",                                  							   		          					//bem_data_aquisicao
    bem?.tipoAquisicao?.id?:"",																			    			//bem_tipo_aquisicao_id
    bem?.tipoAquisicao?.descricao?:"", 																	    			//bem_tipo_aquisicao_descricao
    bem?.tipoComprovante?.id?:"",																		        			//bem_tipo_comprovante_id
    bem?.tipoComprovante?.descricao?:"",																        			//bem_tipo_comprovante_descricao
    bem?.numeroComprovante?:"",																			    			//bem_numeroComprovante
    bem?.bemValores.vlAquisicao?:"",	                                                  		          					//bem_valor_aquisicao
    bem?.observacao?:"",	                                                              		          					//bem_observacoes
    bem?.bemValores?.dtInicioDepreciacao?:"",                    								          					//bem_data_inicio_depreciacao
    true,	                                         														    			//bem_ativo
    bem?.numeroAnoEmpenho?:"",																			    			//bem_empenho
    bem?.numeroAnoProcesso?:"",																			    			//bem_processo
    
    bem.grupoBem?.id?:"",                                                                  			          			//bem_grupoBem_id
    mapaGruposBem[bem.grupoBem?.id]?.get(0)?.descricao?:"",	                        									//bem_grupoBem_descricao
    mapaGruposBem[bem.grupoBem?.id]?.get(0)?.tipoBem?.classificacao?:"",	                                   				//bem_grupoBem_classificacao
    mapaGruposBem[bem.grupoBem?.id]?.get(0)?.vidaUtil?:"",																//bem_grupoBem_vida_util
    mapaGruposBem[bem.grupoBem?.id]?.get(0)?.percentualDepreciacaoAnual?:"",												//bem_grupoBem_percentual_depreciacao_anual
    mapaGruposBem[bem.grupoBem?.id]?.get(0)?.percentualValorResidual?:"",	   												//bem_grupoBem_percentual_residual
    
    bem?.estadoConservacao?.id?:"",			                                          					    			//bem_estado_conservacao_id
    bem?.estadoConservacao?.descricao?:"",	                                          			          				//bem_estado_conservacao_descricao
    
    dadosOrg?.id?:"",	                                                                   						    		//bem_organogramaN1_id
    dadosOrg?.numero != null ? "${dadosOrg?.numero.take(2)}.000.00000" : "",												//bem_organogramaN1_numero
    dadosOrg?.descricao?:"",                                                            					        		//bem_organogramaN1_descricao
    bem.organograma?.id?:"",																			        			//bem_organogramaN3_id
    mapaOrg[bem.organograma?.id]?.get(0)?.numero?:"",																		//bem_organogramaN3_numero
    mapaOrg[bem.organograma?.id]?.get(0)?.descricao?:"",                                                    				//bem_organogramaN3_descricao
    
    bem?.localizacaoFisica?.id?:"",                                                                   					//bem_localizacao_fisica_id
    mapaLF[bem?.localizacaoFisica?.id]?.get(0)?.descricao?:"",															//bem_localizacao_fisica_descricao
    
    bem?.responsavel?.id?:"",                                                           		          					//bem_responsavel_id
    mapaResp[bem?.responsavel?.id]?.get(0)?.pessoa?.nome?:"",                                                  			//bem_responsavel_nome
    mapaResp[bem?.responsavel?.id]?.get(0)?.pessoa?.cpfCnpj?:"",                     					      				//bem_responsavel_cpf
    mapaResp[bem?.responsavel?.id]?.get(0)?.pessoa?.pessoaFisica?.dataNascimento?:"",    				 					//bem_responsavel_data_nascimento
    resp_dadosEnd?.logradouro?.nome?:"",                                              					        		//bem_responsavel_logradouro
    resp_dadosEnd?.numero?:"",                                                        					        		//bem_responsavel_numero
    resp_dadosEnd?.complemento?:"",                                                   					        		//bem_responsavel_complemento
    resp_dadosEnd?.bairro?.nome?:"",                                                  					        		//bem_responsavel_bairro
    resp_dadosEnd?.municipio?.codigoIBGE?:"",                                          					        		//bem_responsavel_cidade_ibge
    resp_dadosEnd?.municipio?.nome?:"",									          							    		//bem_resposavel_cidade_descricao
    resp_dadosEnd?.municipio?.estado?.uf?:"",							              						        		//bem_resposavel_estado_sigla
    resp_dadosEnd?.cep?:"",                                                           					        		//bem_responsavel_cep
    mapaResp[bem?.responsavel?.id]?.get(0)?.pessoa?.telefone?:"",                                          				//bem_responsavel_telefone
    mapaResp[bem?.responsavel?.id]?.get(0)?.pessoa?.celular?:"",                                           				//bem_responsavel_celular
    mapaResp[bem?.responsavel?.id]?.get(0)?.pessoa?.email?:"",                                             				//bem_responsavel_email
    
    bem?.fornecedor?.id?:"",													  		  				        			//bem_fornecedor_id
    bem?.fornecedor?.pessoa?.nome?:"",										  		  					    			//bem_fornecedor_nome
    bem?.fornecedor?.pessoa?.tipo ? (bem.fornecedor.pessoa.tipo == "FISICA" ? "F" : "J") : "",							//bem_fornecedor_tipo_pessoa
    bem?.fornecedor?.pessoa?.cpfCnpj?:"",												  				        			//bem_fornecedor_cpf_cnpj
    fornec_dadosEnd?.logradouro?.nome?:"",									          						    		//bem_fornecedor_logradouro
    fornec_dadosEnd?.numero ? "¨$fornec_dadosEnd.numero¨" : "",					      						    		//bem_fornecedor_numero
    fornec_dadosEnd?.complemento?:"",										          						        		//bem_fornecedor_complmento
    fornec_dadosEnd?.bairro?.nome?:"",										          						    		//bem_fornecedor_bairro
    fornec_dadosEnd?.municipio?.codigoIBGE?:"",									              	                		//bem_fornecedor_cidade_ibge
    fornec_dadosEnd?.municipio?.nome?:"",									          						        		//bem_fornecedor_cidade_descricao
    fornec_dadosEnd?.municipio?.estado?.uf?:"",							              			                		//bem_fornecedor_estado_sigla
    fornec_dadosEnd?.cep?:"",												          						        		//bem_fornecedor_cep
    bem?.fornecedor?.pessoa?.telefone?:"",										  						    			//bem_fornecedor_telefone
    bem?.fornecedor?.pessoa?.celular?:"",										  						        			//bem_fornecedor_celular
    bem?.fornecedor?.pessoa?.email?:"",											  						    			//bem_fornecedor_email
    
    bem.id,																		              				    		//movimento_id
    bem.dataAquisicao?.formatar('yyyy-MM-dd'),																			//movimento_dataHora
    "AQUISICAO",																	              				    		//movimento_tipo
    bem.bemValores.vlAquisicao?:0, 														              				    //movimento_valor
  ]
  
  imprimir "linha: ${JSON.escrever(linha)}"
  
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

Resultado.arquivo(arquivoBens)

//não compensa tirar do mapa, em bases grandes eu posso ter mais centenas a mais de transferencias que responsaveis