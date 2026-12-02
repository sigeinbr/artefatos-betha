// Definição do contexto
idServico = 3;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/horarios/salvar';

// Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdHorarios = Dados.cidadaoweb.v1.horariosCw;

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

  	// Consulta na fonte de dados e montagem dos lotes
  	dados = fdHorarios.busca(criterio:"dhOperacao > '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'", ordenacao: "dhOperacao");
  
    loteVazio = true;
    lote = [];
  
    ultimoId = 0;
    iterado = false;
  
    entrada = nulo;
    saidaInt = nulo;
    entradaInt = nulo;
    saida = nulo;
  
    percorrer(dados) { dado ->
        loteVazio = false;
        dhUltimoRegistro = dado.dhOperacao;
              
        se(dado.id != ultimoId) {
          
            horario = fdHorarios.busca(criterio:"id = " + dado.id, ordenacao: "diaSemana");
            iterado = false;
          
            percorrer(horario) {
                se(!iterado) {
                    entrada = nulo;
                    se(item.horaEntrada != nulo && !item.horaEntrada.vazio()) {
                        entrada = Caracteres.subTexto(item.horaEntrada, 11, 8);
                    }

                    saidaInt = nulo;
                    se(item.horaIntraSaida != nulo && !item.horaIntraSaida.vazio()) {
                        saidaInt = Caracteres.subTexto(item.horaIntraSaida, 11, 8);
                    }

                    entradaInt = nulo;
                    se(item.horaIntraEntrada != nulo && !item.horaIntraEntrada.vazio()) {
                        entradaInt = Caracteres.subTexto(item.horaIntraEntrada, 11, 8);
                    }
      
                    saida = nulo;
                    se(item.horaSaida != nulo && !item.horaSaida.vazio()) {
                        saida = Caracteres.subTexto(item.horaSaida, 11, 8);
                    }
      
                    registro = [token: item.id,
                                iHorarios: item.id,
		                     	descricao: item.descricao,
    		                    entrada: entrada,
            	    		    saidaInt: saidaInt,
	   	                 	    entradaInt: entradaInt,
	                            saida: saida];
          
                    lote << registro;
                }
              
                iterado = true;
            }
        }
          
        ultimoId = dado.id;
    }
  
    // Integração dos dados
    se(loteVazio) {
        imprimir "Não foram encontrados dados para envio."; 
    } senao {
        servico = Http.servico(urlServico);
        servico.cabecalho('Content-Type', 'application/json');
        servico.cabecalho('Authorization', 'Basic ' + configAuth);
    
        resposta = servico.POST(lote, Http.JSON);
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