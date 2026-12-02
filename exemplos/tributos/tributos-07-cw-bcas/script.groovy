// Definição do contexto
idServico = 7;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/bcas/salvar';

//Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdBoletins = Dados.cidadaoweb.v1.boletinsCadastraisCw;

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
  	dados = fdBoletins.busca(criterio:"cadastro = 'A' and dhOperacao > '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'", ordenacao: "dhOperacao");
  
    loteVazio = true;
    lote = [];

    iItensPai = nulo;
    codItem = nulo;
    codItemPai = nulo;	
	
    percorrer(dados) { dado ->
        loteVazio = false;
        dhUltimoRegistro = dado.dhOperacao
    
        iItensPai = dado.idCamposAdicionais?:nulo;
        codItem = dado.codCaracteristica?:nulo; 
        codItemPai = dado.codCaracteristicaPai?:nulo;	
	
        registro = [token: dado.id,
                    iItens: dado.id,
					codItem: codItem,
					iItensPai: iItensPai,
					codItemPai: codItemPai,
					tipo: dado.tipo,
	                iAnos: dado.anoInicial,
	                descricao: dado.titulo,
					ordem: dado.ordem,
					calculo: 'N'];
  
        lote << registro;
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