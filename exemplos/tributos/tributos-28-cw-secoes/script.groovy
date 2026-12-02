// Definição do contexto
idServico = 28;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/secoes/salvar';
MAX = 50;

// Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdSecoes = Dados.cidadaoweb.v1.secoesCw;

// Configuração da integração
config = fdConfig.busca(primeiro: true);
configDisponivel = config?.disponivel;
configAuth = config?.autorizacao;

enviarDados = { lote, controleId, idServico, dhUltimoRegistro ->
  servico = Http.servico(urlServico);
  servico.cabecalho('Content-Type', 'application/json');
  servico.cabecalho('Authorization', 'Basic ' + configAuth);
  
  imprimir 'Processando lote';
  resposta = servico.POST(lote, Http.JSON);
  sucesso = false;
  conteudo = '';
  se (resposta.ehJson()) {
    json = resposta.json();
    sucesso = json.success;
    conteudo = resposta.conteudo();
  }
  
  se (sucesso) {
    controleAtualizado = [
      id                : controleId,
      servico           : idServico,
      dhUltimaIntegracao: dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")
    ];
    controle = fdControle.atualiza(conteudo: controleAtualizado);
    controleId = controle.id;
    
    imprimir 'Integração realizada com sucesso.';
    imprimir 'Controle: ' + controleAtualizado;
    imprimir 'Resposta: ' + conteudo;
  } senao {
    imprimir '-------------------lote com erro----------------------------------';
    imprimir lote;
    imprimir '-------------------lote com erro----------------------------------';
    imprimir 'Falha ao realizar a integração [status: ' + resposta.codigo() + '].';
    imprimir 'Resposta: ' + conteudo;
  }
  servico.close();
  
  return [
    sucesso : sucesso,
    conteudo: conteudo
  ];
}

se (configAuth == nulo || configAuth.vazio() || configDisponivel == "N") {
  imprimir "A configuração de integração do Cidadão Web Cloud encontra-se indisponível.";
} senao {
  
  // Controle de integração
  controle = fdControle.busca(criterio: "servico = " + idServico);
  controleId = nulo;
  dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);
  
  percorrer(controle) {
    controleId = item.id;
    dhUltimoRegistro = item.dhUltimaIntegracao;
    se (dhUltimoRegistro == nulo) {
      dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);
    }
  }
  imprimir "Enviando registros a partir de $dhUltimoRegistro";
  
  // Consulta na fonte de dados e montagem dos lotes
  dados = fdSecoes.busca(criterio : "dhOperacao > '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'", ordenacao: "dhOperacao");
  
  loteVazio = true;
  lote = [];
  iterado = false;
  
  dados.eachWithIndex { dado, index ->
    loteVazio = false;
    dhUltimoRegistro = dado.dhOperacao;
    
    registro = [token: dado.id,
                iBoletins: dado.id,
                codBairro: dado.codBairro,
                codDistrito: dado.codDistrito,
                codRua: dado.codRua,
                iAnos: dado.iAnos,
                lado: dado.lado,
                secao: dado.secao		
               ];
    
    lote << registro;
    
    imprimir "Registro: $index -  Id: $dado.id";
    
    se ((index > 0 && index % MAX == 0)) {
      resposta = enviarDados(lote, controleId, idServico, dhUltimoRegistro);
      se (!resposta.sucesso) {
        imprimir 'Tentando reenviar os dados em 2 segundos';
        esperar 2000;
        resposta = enviarDados(lote, controleId, idServico, dhUltimoRegistro);
      }
      se (!resposta.sucesso) {
        suspender 'Resposta: ' + resposta.conteudo;
      } senao {
        lote = [];
      }
    }
  }
  
  se (lote.isEmpty() == false) {
    resposta = enviarDados(lote, controleId, idServico, dhUltimoRegistro);
    se (!resposta.sucesso) {
      imprimir 'Tentando reenviar os dados em 2 segundos';
      esperar 2000;
      enviarDados(lote, controleId, idServico, dhUltimoRegistro);
    }
  }
  // Integração dos dados
  se (loteVazio) {
    imprimir "Não foram encontrados dados para envio.";
  }
}
