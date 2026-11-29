/*************************************************************************************
  Parâmetros de configuração do script
**************************************************************************************/
// Define se deseja-se ou não anexar as requisições no resultado.
ANEXAR_REQUISICOES = true; 

// Se na requisição de um token foi detectado que já existe um token ativo para a UG atual, 
// cancela o token ativo e requisita um novo. OBS: Isso poderá causar um conflito de envios.
SOBREPOR_TOKEN	   = true; 

/*************************************************************************************
  Variáveis do script
**************************************************************************************/
// Simplifica os parâmetros de usuário
p_metodo 		= parametros.metodo.valor;
p_user	 		= parametros.user.valor;
p_pw			= parametros.pw.valor;
p_ug			= parametros.ug.valor?:nulo;
p_competencia 	= parametros.competencia.valor?:nulo;
p_token 		= parametros.token.valor?:nulo;
p_baseTeste 	= parametros.baseTeste.valor;

// Cria variáveis auxiliáres da lógica
token			= "";
semErro			= true;

// Cria o objeto XML onde será montado o corpo da requisição
xmlBody = Arquivo.novo("corpoRequisicao.xml", "xml");
xmlBody.escreverInicioDocumento('UTF-8', '1.0');

/*************************************************************************************
 Configuração utilizada para todos os métodos
**************************************************************************************/ 
// Salva o horário de início de execução do script para adicionar no log de tempo
inicioExecScript = Datas.hoje();

// Define se será utilizada a base de produção ou a de teste
se(p_baseTeste == "N") { url = "https://esfingews.tce.sc.gov.br/esfinge/services/tokenWS?wsdl";
	} senao { url = "https://esfingews.dev.tce.sc.gov.br/esfinge/services/tokenWS?wsdl"; }

// Cria o objeto da requisição
servico = Soap.servico(url, "http://token.ws.tce.sc.gov.br/", "tok");
servico.cabecalho('Accept-Encoding','gzip|deflate');

// Cria o cabeçalho padrão da requisição
header = '<wsse:Security mustUnderstand="1" xmlns:wsse="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd" xmlns:wsu="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd"><wsse:UsernameToken><wsse:Username>' + p_user + '</wsse:Username><wsse:Password Type="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-username-token-profile-1.0#PasswordText">' + p_pw + '</wsse:Password></wsse:UsernameToken></wsse:Security>';

/*************************************************************************************
 Configurações para o método obterToken()
**************************************************************************************/ 
se(p_metodo.expressao(~/(?i)obter/).encontrouPadrao()) {
  xmlBody.escreverInicioElemento("tok:obterToken");
  xmlBody.escreverElementoTexto('codigoUg', p_ug);  
}

/*************************************************************************************
 Configurações para o método iniciarTransferencia()
**************************************************************************************/ 
se(p_metodo.expressao(~/(?i)iniciar/).encontrouPadrao()) {
  se(p_token == nulo) { suspender "Token não foi requisitado com sucesso."; }  
  xmlBody.escreverInicioElemento("tok:iniciarTransferencia");
  xmlBody.escreverElementoTexto('chaveToken', p_token);  
}

/*************************************************************************************
 Configurações para o método finalizarTransferencia()
**************************************************************************************/ 
se(p_metodo.expressao(~/(?i)finalizar/).encontrouPadrao()) {
  se(p_token == nulo) { suspender "Token não foi requisitado com sucesso."; }  
  xmlBody.escreverInicioElemento("tok:finalizarTransferencia");
  xmlBody.escreverElementoTexto('chaveToken', p_token);  
}

/*************************************************************************************
 Configurações para o método cancelarTransferencia()
**************************************************************************************/ 
se(p_metodo.expressao(~/(?i)cancelar/).encontrouPadrao()) {
  se(p_token == nulo) { suspender "Token não foi requisitado com sucesso."; }  
  xmlBody.escreverInicioElemento("tok:cancelarTransferencia");
  xmlBody.escreverElementoTexto('chaveToken', p_token);  
}

/*************************************************************************************
 Configurações para o método obterSituacaoToken()
**************************************************************************************/ 
se(p_metodo.expressao(~/(?i)situacao/).encontrouPadrao()) {
  se(p_token == nulo) { suspender "Token não foi requisitado com sucesso."; }  
  xmlBody.escreverInicioElemento("tok:obterSituacaoToken");
  xmlBody.escreverElementoTexto('chaveToken', p_token);  
}

/*************************************************************************************
 Finaliza o corpo do XML e faz o envio da requisição
**************************************************************************************/ 
// Fecha todos os elementos iniciados e encerra o objeto XML
xmlBody.escreverFimElementos();
xmlBody.escreverFimDocumento();
xmlBody.fechar();

// Guarda a requisição criada e realiza o envio da mesma
req = servico.mensagem().cabecalho(header).corpo(xmlBody).requisicao();
ret = servico.mensagem().cabecalho(header).corpo(xmlBody).executar();

/*************************************************************************************
 Faz o tratamento do retorno da requisição
**************************************************************************************/
// Anexa o objeto de requisição no resultado do script.
arquivoResultado = Arquivo.novo('RequisicaoSOAP','txt');
arquivoResultado.escrever(req.conteudo());
se(ANEXAR_REQUISICOES) { Resultado.arquivo(arquivoResultado, "RequisicaoSOAP.txt"); }

//Trata o retorno da requisição
se(ret) {
  // Anexa no resultado o retorno da requisição SOAP
  arquivoRetorno = Arquivo.novo('RespostaSOAP', 'txt');
  arquivoRetorno.escrever(ret.conteudo());
  se(ANEXAR_REQUISICOES) { Resultado.arquivo(arquivoRetorno, "RetornoSOAP.txt"); }  
  
  // Converte o retorno para um objeto XML para facilitar leitura
  retXML = ret.xml();
  
  // Verifica se houve o retorno de algum erro
  se (ret.conteudo().expressao(~/(?i)erro/).encontrouPadrao()) {
    ocorreuFaultcode = true;
    retXML.proximoElemento("mensagem");
    mensagem = retXML.valor();
    
    // Caso o método seja obterToken e o erro seja de token já ativo, verifica se
    // o parâmetro SOBREPOR_TOKEN está ativo para cancelar o token atual e pedir um novo
    se(SOBREPOR_TOKEN & p_metodo.expressao(~/(?i)obter/).encontrouPadrao() &    
       mensagem.expressao(~/(?i)Sua unidade gestora já obteve o token/).encontrouPadrao()) {
      // Utiliza regex para filtrar o token da mensagem de erro da requisição anterior
      regex = mensagem.expressao(~/(?<=\[).*?(?=\])/);
      percorrer(regex){ token = item.valorEncontrado(); }
      
      // Cancela o token atual através de uma chamada recursiva
      pCancelar = [metodo: "cancelarTransferencia", 
                   user: p_user, 
                   pw: p_pw, 
                   token: token, 
                   baseTeste: p_baseTeste];
      Scripts.esfinge.token.executar(pCancelar);
      imprimir "Token $token cancelado com sucesso.";
      
      // Requisita um novo token através de uma chamada recursiva
      pObter = [metodo: "obterToken", 
                user: p_user, 
                pw: p_pw, 
                ug: p_ug, 
                baseTeste: p_baseTeste];
      novoToken = Scripts.esfinge.token.executar(pObter);
      token = novoToken.variavel("token");
      imprimir "Novo token: $token";
      
    } senao {
      	semErro = false;
      	se(!p_metodo.expressao(~/(?i)cancelar/).encontrouPadrao()) {
    		suspender "Token: $mensagem";
        }
    }
  }
  
  // Verifica se houve retorno de algum faultcode
  se (ret.conteudo().expressao(~/(?i)fault/).encontrouPadrao()) {
    retXML.proximoElemento("faultcode");
    faultCode = retXML.valor();
    retXML.proximoElemento("faultstring")
    faultString = retXML.valor();
    semErro = false;
    se(!p_metodo.expressao(~/(?i)cancelar/).encontrouPadrao()) {
    	suspender "Token: $faultCode";
    }
  }
  
  // Se não ocorreu nem erro e nem faultcode, assume que a requisição foi enviada
  // com sucesso e inicia a geração do log para o retorno
  se(!(ret.conteudo().expressao(~/(?i)erro|faultcode/).encontrouPadrao())) {  
	se(p_metodo.expressao(~/(?i)obter/).encontrouPadrao()) {
      retXML.proximoElemento("key");
      retXML.proximoElemento();
      token = retXML.valor();
      retXML.proximoElemento("mensagem");
      mensagem = retXML.valor().removeEspacosEsquerda();  	
      imprimir "$mensagem\n$token";         
    } senao {
    	retXML.proximoElemento("mensagem");
      	mensagem = retXML.valor();
      	imprimir "Mensagem: $mensagem";
    }
  }
}