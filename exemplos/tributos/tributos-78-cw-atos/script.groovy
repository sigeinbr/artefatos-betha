// Definição do contexto
idServico = 78;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/atos/salvar';

// Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdAtos = Dados.cidadaoweb.v1.atosCw;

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
  suspender "A configuração de integração do Cidadão Web Cloud encontra-se indisponível.";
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
  filtro = "dhOperacao > '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'"
  dados = fdAtos.busca(criterio: filtro, ordenacao: "dhOperacao");
  
  loteVazio = true;
  lote = [];
  
  percorrer(dados) { dado ->
    loteVazio = false;
    dhUltimoRegistro = dado.dhOperacao;
    
    registro = [
      token    		  : dado.id,
      iAtos	   		  : dado.numAto,
      numAto   		  : dado.numAto,
      dtInicial		  : dado.dtInicial.format("yyyy-MM-dd") ?: "1800-01-01",
      dtFinal  		  : Datas.ano(dado.dtPublicacao) == 1800 ? "2099-12-31" : dado.dtPublicacao.format("yyyy-MM-dd"),
      dtLimiteLegal   : Datas.ano(dado.dtLimite) == 1800 ? "2099-12-31" : dado.dtLimite.format("yyyy-MM-dd"),
      ementaDescricao : dado.ementa != null && dado.ementa != "" ? dado.ementa : "Favor preencher a ementa"
    ];
    
    lote << registro;
  }
  
  imprimir "lote: " + lote
  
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
      controleAtualizado = [
        id                : controleId,
        servico           : idServico,
        dhUltimaIntegracao: dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")
      ];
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