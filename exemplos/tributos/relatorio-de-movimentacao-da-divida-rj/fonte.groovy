fonteProcuradoria = Dados.procuradoria.v2;
fonteProcuradoriaV1 = Dados.procuradoria.v1;
fonteTributos = Dados.tributos.v2;
enumerador = importar "enumerador";
dataAtual = Datas.hoje();

dataInicio  = Datas.formatar(parametros.dataInicial?.valor, "yyyy-MM-dd 00:00.00");
dataFinal   = Datas.formatar(parametros.dataFinal?.valor, "yyyy-MM-dd 23:59:59");
inclusaoDivida = parametros?.inclusoes?.selecionado?.valor;
parcelamentos = parametros?.parcelamentos?.selecionado?.valor;
pagamentos = parametros?.pagamentos?.selecionado?.valor;
cancelamentos = parametros?.cancelamentos?.selecionado?.valor;
prescricoes = parametros?.prescricoes?.selecionado?.valor;
remissoes = parametros?.remissoes?.selecionado?.valor;
suspensoes = parametros?.suspensoes?.selecionado?.valor;
idDaPessoa = parametros?.idPessoa?.valor;

esquema = [
  codDivida: Esquema.caracter,
  ano: Esquema.inteiro,
  codReferente:  Esquema.caracter,
  nome: Esquema.caracter,
  nomeReceita: Esquema.caracter,
  tipoMovimentacao: Esquema.caracter,
  dataMovimentacao: Esquema.data,
  valorTributo: Esquema.numero,
  valorCorrecao: Esquema.numero,
  valorJuro: Esquema.numero,
  valorMulta: Esquema.numero,
  valorTotal: Esquema.numero,
  numeroDoProcesso: Esquema.caracter,
  nomeDoUsuario: Esquema.caracter
];
fonte = Dados.dinamico.v2.novo(esquema);


dividasSelecionar = "0";
se(idDaPessoa){
  		dividas = fonteTributos.dividas.busca(criterio: "contribuinte.id = " + idDaPessoa).collect{
          		myDivida->
        		dividasSelecionar += "," + myDivida.id;
        }
}

tipoDeMovimentacao = "";
se(inclusaoDivida == "SIM"){
	tipoDeMovimentacao  = "'INSCRICAO'";
}

se(tipoDeMovimentacao != ""){
    criterioMovimentacao = " (dhMovimentacao >= '$dataInicio' and dhMovimentacao <= '$dataFinal') and tipoMovimentacao in ($tipoDeMovimentacao)";
  	se(idDaPessoa){
    		criterioMovimentacao += " and idDivida in ($dividasSelecionar)";
    }
  
    movimentacoes = fonteTributos.dividas.movimentacoes.busca(criterio: criterioMovimentacao).collect{
            myMovimentacao->
      
            minhaDivida = fonteTributos.dividas.busca(criterio: "id = " + myMovimentacao.idDivida, primeiro: true);
      
            linha = [
                codDivida: minhaDivida.codigo,
                ano: minhaDivida.ano,
                codReferente:  minhaDivida.referente.codigo,
                nome: minhaDivida.contribuinte.nome,
                nomeReceita: minhaDivida.creditoTributario.descricao,
                tipoMovimentacao: myMovimentacao.tipoMovimentacao.descricao,
                dataMovimentacao: myMovimentacao.dhMovimentacao,
                valorTributo: myMovimentacao.vlInscrito,
                valorCorrecao: 0.00,
                valorJuro: 0.00,
                valorMulta: 0.00,
                valorTotal: myMovimentacao.vlInscrito,
                numeroDoProcesso: myMovimentacao.nroProcesso,
                nomeDoUsuario: minhaDivida.criadoPor
            ];
            fonte.inserirLinha(linha);
    }
}

se (parcelamentos == "SIM"){
    	criterioMovimentacao = " (dtParcelamento >= '$dataInicio' and dtParcelamento <= '$dataFinal') ";
  		se(idDaPessoa){
    			criterioMovimentacao += " and contribuinte.id in ($idDaPessoa)";
    	}
  		
  		parcelamentosSelecao = fonteTributos.parcelamentos.busca(criterio: criterioMovimentacao).collect{
				meusParcelamentos->
          
          		listaDeDividas = [];
          		composicoes = fonteTributos.parcelamentos.composicoes.busca(criterio: "parcelamento.id = " + meusParcelamentos.id).collect{
						minhaComposicao->
                  		se(minhaComposicao.divida.size() > 0){
                        		listaDeDividas << minhaComposicao.divida.id;
                        }
                }
          
          		listaDeDividas = listaDeDividas.unique();
          
          		percorrer(listaDeDividas){
                		codigoDeDivida->
                  		valorDeTributo 	= 0;
                  		valorDeCorrecao = 0;
                  		valorDeJuro 	= 0;
                  		valorDeMulta 	= 0;
                  		valorDeTotal 	= 0;
                  
                  		numeroDivida = 0;
                  		nomeCredito = "";
                  		anoDivida = 0;
                  		numeroReferente = "";
                  
						composicoes = fonteTributos.parcelamentos.composicoes.busca(criterio: "parcelamento.id = " + meusParcelamentos.id + " and parcelamento.divida.id = " + codigoDeDivida).collect{
								minhaComposicao->
                          
                          		valorDeTributo 	+= minhaComposicao.valorReceita;
                  				valorDeCorrecao += minhaComposicao.valorCorrecao;
                  				valorDeJuro 	+= minhaComposicao.valorJuro;
                  				valorDeMulta 	+= minhaComposicao.valorMulta;
                  				valorDeTotal 	+= (minhaComposicao.valorReceita + minhaComposicao.valorCorrecao + minhaComposicao.valorJuro + minhaComposicao.valorMulta);
                          
                          		numeroDivida = minhaComposicao.divida.codigo;
                          		nomeCredito = minhaComposicao.divida.creditoTributario.descricao;
                          		anoDivida = minhaComposicao.divida.ano;
                          		numeroReferente = minhaComposicao.divida.referente.codigo;
                        }

                        linha = [
                            codDivida: numeroDivida,
                            ano: anoDivida,
                            codReferente:  numeroReferente,
                            nome: meusParcelamentos.contribuinte.nome,
                            nomeReceita: nomeCredito,
                            tipoMovimentacao: "Parcelamento de Dívida",
                            dataMovimentacao: meusParcelamentos.dtParcelamento,
                            valorTributo: valorDeTributo,
                            valorCorrecao: valorDeCorrecao,
                            valorJuro: valorDeJuro,
                            valorMulta: valorDeMulta,
                            valorTotal: valorDeTotal,
                            numeroDoProcesso: meusParcelamentos.nroProcesso,
                            nomeDoUsuario: meusParcelamentos.createdBy
                        ];
                        fonte.inserirLinha(linha);
                }
        }
}

se(pagamentos == "SIM"){
   	criterioMovimentacao = " (dataPagamento >= '$dataInicio' and dataPagamento <= '$dataFinal') and tipoGuia in ('DIVIDA_ATIVA','PARCELAMENTO') ";  
	se(idDaPessoa){
			criterioMovimentacao += " and idContribuinte in ($idDaPessoa)";
   	}  
  	imprimir criterioMovimentacao;
  	meusPagamentos = fonteTributos.pagamentos.busca(criterio: criterioMovimentacao).collect{
      		meuPagamento->
      		imprimir 'meuPagamento';
      		imprimir meuPagamento;
       		listaDeDividas = [];
       		detalhes = fonteTributos.pagamentos.detalhes.busca(criterio: "pagamento.id = " + meuPagamento.id).collect{
						meuDetalhe->
                  		se(meuDetalhe.divida.size() > 0){
                        		listaDeDividas << meuDetalhe.divida.id;
                        }
            }
          	listaDeDividas = listaDeDividas.unique();
      
       		percorrer(listaDeDividas){
            		codigoDeDivida->
                  	valorDeTributo 	= 0;
                  	valorDeCorrecao = 0;
                  	valorDeJuro 	= 0;
                  	valorDeMulta 	= 0;
                  	valorDeTotal 	= 0;
              
              		numeroDivida = 0;
               		nomeCredito = "";
               		anoDivida = 0;
               		numeroReferente = "";
              		nomePessoa = "";
              
                    detalhes = fonteTributos.pagamentos.detalhes.busca(criterio: "pagamento.id = " + meuPagamento.id + " and divida.id = " + codigoDeDivida).collect{
                                meuDetalhe->
                      
                  				valorDeTributo 	+= meuDetalhe.valorPagoLancado;
                  				valorDeCorrecao += meuDetalhe.valorPagoCorrecao + meuDetalhe.valorPagoCorrecaoParcelada;
                  				valorDeJuro 	+= meuDetalhe.valorPagoJuros + meuDetalhe.valorPagoJurosParcelado;
                  				valorDeMulta 	+= meuDetalhe.valorPagoMulta + meuDetalhe.valorPagoMultaParcelada;
                  				valorDeTotal 	+= (meuDetalhe.valorPagoLancado + meuDetalhe.valorPagoCorrecao + meuDetalhe.valorPagoCorrecaoParcelada);
                  				valorDeTotal 	+= (meuDetalhe.valorPagoJuros + meuDetalhe.valorPagoJurosParcelado);
                  				valorDeTotal 	+= (meuDetalhe.valorPagoMulta + meuDetalhe.valorPagoMultaParcelada);
                      
                                numeroDivida = meuDetalhe.divida.codigo;
                                nomeCredito = meuDetalhe.divida.creditoTributario.descricao;
                                anoDivida = meuDetalhe.divida.ano;
                                numeroReferente = meuDetalhe.divida.referente.codigo;
                                nomePessoa = meuDetalhe.divida.contribuinte.nome;
                    }
              
                    linha = [
                       codDivida: numeroDivida,
                       ano: anoDivida,
                       codReferente:  numeroReferente,
                       nome: nomePessoa,
                       nomeReceita: nomeCredito,
                       tipoMovimentacao: "Pagamento de Dívida",
                       dataMovimentacao: meuPagamento.dataPagamento,
                       valorTributo: valorDeTributo,
                       valorCorrecao: valorDeCorrecao,
                       valorJuro: valorDeJuro,
                       valorMulta: valorDeMulta,
                       valorTotal: valorDeTotal,
                       numeroDoProcesso: meuPagamento.nroBaixa,
                       nomeDoUsuario: "Baixa"
                    ];
                    fonte.inserirLinha(linha);

            }
    }
}

se(cancelamentos == "SIM" || prescricoes == "SIM" || remissoes == "SIM" || suspensoes == "SIM"){
  	tipoDeMovimentacao  = "'SITUACAO'";
    criterioMovimentacao = " (dhMovimentacao >= '$dataInicio' and dhMovimentacao <= '$dataFinal') and tipoMovimentacao in ($tipoDeMovimentacao) ";
  	se(idDaPessoa){
    		criterioMovimentacao += " and idDivida in ($dividasSelecionar)";
    }  
    movimentacoes = fonteTributos.dividas.movimentacoes.busca(criterio: criterioMovimentacao).collect{
            myMovimentacao->
      
      		minhaDivida = fonteTributos.dividas.busca(criterio: "id = " + myMovimentacao.idDivida, primeiro: true);
      		descricaoMovimentacao = "";
      
      		se (minhaDivida.situacaoDivida.valor == "CANCELADA" && cancelamentos == "SIM"){
              		descricaoMovimentacao = "Cancelamento de Dívida";
            }
      
      		se (minhaDivida.situacaoDivida.valor == "PRESCRITA" && prescricoes == "SIM"){
              		descricaoMovimentacao = "Prescrição de Dívida";
            }
      
      		se (minhaDivida.situacaoDivida.valor == "REMIDA" && remissoes == "SIM"){
              		descricaoMovimentacao = "Remissão de Dívida";
            }
      
      		se (minhaDivida.situacaoDivida.valor == "SUSPENSA" && suspensoes == "SIM"){
              		descricaoMovimentacao = "Suspensão de Dívida";
            }
      
      		se(descricaoMovimentacao != ""){
      				valorDoSaldo = 0;              
              		receitas = fonteTributos.dividas.receitas.busca(criterio: "divida.id = " + minhaDivida.id).collect{
                    		myReceitas->
           		      		valorDoSaldo += myReceitas.valorSaldo;
                    }
              
                    linha = [
                       codDivida: minhaDivida.codigo,
                       ano: minhaDivida.ano,
                       codReferente:  minhaDivida.referente.codigo,
                       nome: minhaDivida.contribuinte.nome,
                       nomeReceita: minhaDivida.creditoTributario.descricao,
                       tipoMovimentacao: descricaoMovimentacao,
                       dataMovimentacao: myMovimentacao.dhMovimentacao,
                       valorTributo: valorDoSaldo,
                       valorCorrecao: 0.00,
                       valorJuro: 0.00,
                       valorMulta: 0.00,
                       valorTotal: valorDoSaldo,
                       numeroDoProcesso: myMovimentacao.nroProcesso,
                       nomeDoUsuario: "$myMovimentacao.usuario"
                    ];
                    fonte.inserirLinha(linha); 
            }
    }
}

retornar fonte;