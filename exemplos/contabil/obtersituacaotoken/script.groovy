/*************************************************************************************
  Faz a configuração dos parâmetros de controle utilizados na lógica
**************************************************************************************/

p_baseTeste = parametros.baseTeste.valor;
se(p_baseTeste == "S") {
  UTILIZAR_BASE_TESTES = true;
} senao {
  UTILIZAR_BASE_TESTES = false;  
}

IMPRIMIR_LOG = true;
TENTATIVAS_REQUISICAO = 10;
token = parametros.token.valor;

// Demais variáveis auxiliares
LOG = "";
mensagem = "";
semErro = false;

/*************************************************************************************
  Prepara as configurações do serviço para utilização da API de SOAP
**************************************************************************************/

user = parametros.user.valor;
pw = parametros.pw.valor;
namespace = "http://token.ws.tce.sc.gov.br/";
wsdl = "tokenWS?wsdl";
prefixo = "tok";

se(!UTILIZAR_BASE_TESTES) {
	url = "https://esfingews.tce.sc.gov.br/esfinge/services/" + wsdl;
} senao {
	url = "https://esfingews.dev.tce.sc.gov.br/esfinge/services/" + wsdl;
}

servico = Soap.servico(url, namespace, prefixo);
servico.cabecalho('Accept-Encoding','gzip|deflate')

/*************************************************************************************
  Gera o conteúdo do cabeçalho da mensagem SOAP a ser enviada
**************************************************************************************/

header = '<wsse:Security mustUnderstand="1" xmlns:wsse="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd" xmlns:wsu="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd"><wsse:UsernameToken><wsse:Username>'+user+'</wsse:Username><wsse:Password Type="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-username-token-profile-1.0#PasswordText">'+pw+'</wsse:Password></wsse:UsernameToken></wsse:Security>';

/*************************************************************************************
  Gera o conteúdo do corpo da mensagem SOAP a ser enviada
**************************************************************************************/

body = '<tok:obterSituacaoToken><chaveToken>' + token + '</chaveToken></tok:obterSituacaoToken>';

/*************************************************************************************
  Faz as devidas configurações no serviço, executa e verifica o retorno
**************************************************************************************/

req = servico.mensagem().cabecalho(header).corpo(body).requisicao();
ret = servico.mensagem().cabecalho(header).corpo(body).executar();

LOG += "----- XML Requisição:\n" + req.conteudo();  
LOG += "\n----- XML Retornado:\n" + ret.conteudo();  

se(ret != nulo){
  retXML = ret.xml();    
  // Verifica se houve algum erro na requisição
  se (Caracteres.posicao(ret.conteudo(),"ERRO",0) != -1) {
    se (retXML.proximoElemento("mensagem")) {
      mensagem = retXML.valor();
      LOG += "\n----- Resultado:\nHouve um erro na requisição.\nMensagem: " + mensagem;    
    }      
  }  senao {
    se (retXML.proximoElemento("key")) {
      LOG += "\n----- Resultado:\nRequisição efetuada com sucesso.\nToken: " + token;
      semErro = true;
      // Le e grava o valor da situação do token
      retXML.proximoElemento();
      valorElemento = retXML.valor();      
      LOG += "\nSituação: " + valorElemento;
      
      // Le e grava o valor da posição do token
      retXML.proximoElemento("key");
      retXML.proximoElemento();
      valorElemento = retXML.valor();      
      LOG += "\nPosição: " + valorElemento;
      
      // Le e grava a mensagem de retorno da requisição
      retXML.proximoElemento("mensagem");
      valorElemento = retXML.valor();      
      LOG += "\nMensagem: " + valorElemento;      
    }
  }
} senao {
  	LOG += "\n---- A requisição não retornou nenhum resultado.";
}

/*************************************************************************************
  Se configurado, imprime o log com os resultados da requisição
**************************************************************************************/ 

se (IMPRIMIR_LOG) { imprimir LOG; }