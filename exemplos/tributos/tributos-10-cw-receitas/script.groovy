// Definição do contexto
idServico = 10;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/receitas/salvar';

//Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdReceitas = Dados.cidadaoweb.v1.receitasCw;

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
  dados = fdReceitas.busca(criterio:"dhOperacao > '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'", ordenacao: "dhOperacao");
  
  quantidadeRegistros = dados.size();
  
  imprimir "quantidadeRegistros => $quantidadeRegistros";
  
  loteVazio = true;
  lote = [];
  
  codReceitaPai = nulo;
  codOrig = nulo;
  codOrigPai: nulo;
  
  dados.eachWithIndex { dado, index ->
    loteVazio = false;
    dhUltimoRegistro = dado.dhOperacao
    
    codReceitaPai = dado.idPai?:nulo;
    codOrig = dado.codReceita?:nulo;
    codOrigPai = dado.codReceitaPai?:nulo;
    
    imprimir '------------dado -------------'
    imprimir dado;
    imprimir '------------dado -------------'
    registro = [token: dado.id,
                codReceita: dado.id,
                codReceitaPai: codReceitaPai,
                codOrig: codOrig,
                codOrigPai: codOrigPai,
                nome: dado.descricao,
                abreviatura: dado.abreviatura,
                tipoReceita: dado.tipoCadastro,
                impTaxa: dado.classificacao];
  
    lote << registro;
    imprimir registro;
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