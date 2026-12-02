// Definição do contexto
idServico = 1;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/v3/configtributos/salvar';

//Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdConfigInscricao = Dados.cidadaoweb.v1.configInscImobCw;

// Configuração da integração
config = fdConfig.busca();
configDisponivel = "N";
configAuth = nulo;

percorrer(config)  {
    configDisponivel = item.disponivel;
    configAuth = item.autorizacao;
}


se(configAuth == nulo || configAuth.vazio() || configDisponivel == "N") {
    imprimir "A configuração de integração do Cidadão Web Cloud encontra-se indisponível."; 
} senao {

    // Controle de integração
    controle = fdControle.busca(criterio:"servico = " + idServico);
    controleId = nulo;
    dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);
    
    percorrer(controle) {
        controleId = item.id;
        dhUltimoRegistro = item.dhUltimaIntegracao;
        se(dhUltimoRegistro == nulo) {
            dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);
        }
    }
    
    // Verifica se existe pendencia
    existePendencia = false;
    pendencias = fdConfigInscricao.busca(criterio:"dhOperacao > '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'");
    percorrer(pendencias) {
        existePendencia = true;
    }
  
    se(existePendencia) {
        
        anoAtual = Datas.ano(Datas.hoje());
        mascara = '';
        utilizaUnidade = 'N';
      
        // Consulta na fonte de dados
  	    dados = fdConfigInscricao.busca(ordenacao:"campo");
      
        percorrer(dados) { dado ->
            dhUltimoRegistro = dado.dhOperacao;
            utilizaUnidade = dado.utilizaUnidade;
            se(dado.conteudo == 'N') {
                mascara = mascara + '.' + Caracteres.repetir('#', dado.qtdCaracter);
            } senao {
                mascara = mascara + '.' + Caracteres.repetir('X', dado.qtdCaracter);
            }
        }

        mascara = Caracteres.subTexto(mascara, 1, Caracteres.tamanho(mascara));
        se (utilizaUnidade == 'S') {
		    mascara = mascara + ".###";
        }
	  
        registro = [token: 0,
		            ano: anoAtual,
    	            constExercicioPost: 'S',
	    	    	consIssVenc: 'S',
		    		integraFatura: 'S',
                    mascInscricaoImob: mascara,
					
   					aliqNormal: 0,
    				aliqOutra: 0,
	    			aliqTerFin: 0,
		    		aliqNormalRural: 0,
			    	aliqOutraRural: 0,
				    aliqTerFinRural: 0,
   					gerarLanctoItbi: 'N',
    				gerarLanctoItbiRural: 'N',
	    			controlaPercentual: 'N',
		    		controlaPercentualRural: 'N',
			    	controlaImovelRural: 'N',
				    permiteDeclMenor: 'N',
   					permiteDeclMenorRural: 'N',
					
    				anoCreditoTrib: anoAtual,
	    			classificacao: nulo,
		    		referenteDevedor: nulo,
			    	contribuinteDevedor: nulo,
				    creditoAutomatico: nulo,
   					devedorTransfCredito: nulo,
    				transfCreditoDivida: nulo]; 
    }
  
    // Integração dos dados
    se(!existePendencia) {
        imprimir "Não foram encontrados dados para envio."; 
    } senao {
        servico = Http.servico(urlServico);
        servico.cabecalho('Content-Type', 'application/json');
        servico.cabecalho('Authorization', 'Basic ' + configAuth);
    
        resposta = servico.POST(registro, Http.JSON);
        sucesso = false;
        se(resposta.ehJson()) {
            json = resposta.json();
            sucesso = json.success;
        }
    
        se(sucesso) {
            controleAtualizado = [id: controleId,
                                  servico: idServico,
                                  dhUltimaIntegracao: dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")];
            fdControle.atualiza(conteudo: controleAtualizado);
      
            imprimir 'Integração realizada com sucesso.';
            imprimir 'Controle: ' + controleAtualizado;
            imprimir 'Resposta: ' + resposta.conteudo();
        } senao {    
            imprimir 'Falha ao realizar a integração [status: ' + resposta.codigo() + '].';
            imprimir 'Resposta: ' + resposta.conteudo();
        }    
    }
}
