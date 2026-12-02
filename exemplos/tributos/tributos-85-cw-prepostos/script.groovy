// Definição do contexto
idServico = 85;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/representantes-economicos/salvar';

//Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdPrepostos = Dados.tributos.v2.economicos.prepostos;
fonteEconomicos = Dados.tributos.v2.economicos;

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
  dados = fdPrepostos.busca(criterio:"dhAlteracao > '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'", ordenacao: "dhAlteracao,idEconomico" );
  loteVazio = true;
  lote = [];
  dataFormatada = nulo;
  
  percorrer(dados) { dado ->
    loteVazio = false;
    hoje = Datas.hoje();
    dhUltimoRegistro = hoje.format("yyyy-MM-dd HH:mm:ss.SSS");
    
    dataFormatada = nulo;
    dtEncerramento = Datas.data(2050,1 ,1 )
    se(dtEncerramento != nulo) {
      dataFormatada = dtEncerramento.formatar("yyyy-MM-dd")
    }
    
    
    filtroEconomicos = "id = $dado.idEconomico"
    dadosEconomicos = fonteEconomicos.busca(criterio: filtroEconomicos,primeiro:true)
    codigoEconomico =  dadosEconomicos.codigo;
    
    registro =  [
      codEconomico: codigoEconomico,
      prepostos: [
        [
          codPessoa: dado.preposto.codigo,
          dtEncerramento : dataFormatada
        ]
      ]
    ]
    
    
    lote << registro;
  }
  
  // Integração dos dados
  se(loteVazio) {
    imprimir "Não foram encontrados dados para envio."; 
  } senao {
    servico = Http.servico(urlServico);
    servico.cabecalho('Content-Type', 'application/json');
    servico.cabecalho('Authorization', 'Basic ' + configAuth);
    imprimir urlServico + " - " + configAuth;
    imprimir lote
    resposta = servico.POST(lote, Http.JSON);
    sucesso = false;
    se(resposta.ehJson()) {
      json = resposta.json();
      sucesso = json.success;
    }
    se(sucesso) {
      controleAtualizado = [id: controleId,
                            servico: idServico,
                            dhUltimaIntegracao: dhUltimoRegistro];
      imprimir  controleAtualizado;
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