/*************************************************************************************
  Parâmetros de configuração do script
**************************************************************************************/
MAX_REGISTROS_LOTE 		= 5000;		// Define qual o tamanho máximo de envio do lote
IMPRIMIR_LOG_ENVIO		= false;	// Define se será ou não impresso os dados no log
IMPRIMIR_LOG_TEMPO		= true;		// Imprime o tempo dos eventos de envio para debug
EXIBIR_BEM_SUCEDIDOS 	= false;	// Define se as requisições bem sucedidades aparecerão no log

/*************************************************************************************
  Demais variáveis utilizadas na lógica
**************************************************************************************/
entidade 			= parametros.entidade.valor;
exercicio 			= parametros.exercicio.valor;
bimestre 			= parametros.bimestre.valor;
user 				= parametros.user.valor;
pw 					= parametros.pw.valor;
ug 					= parametros.ug.valor;
wsdl 				= parametros.wsdl.valor;
namespace 			= parametros.namespace.valor;
prefixo 			= parametros.prefixo.valor;
baseTeste 			= parametros.baseTeste.valor;
label 				= parametros.label.valor;
arquivo				= Arquivo.ler(parametros.arquivo.valor,'txt');
arquivoLog 			= [];
logTemp 			= "";
competencia 		= exercicio + "" + bimestre;
token 				= "token_nao_requisitado";
LOG 				= "";
LOG_TEMPO			= "";
mediaEnvioLote		= [];
mediaGerarLote		= [];
semErro 			= false;
ocorreuFaultcode 	= false;
ocorreuAlerta 		= false;
tags 				= Arquivo.ler(parametros.tags.valor, 'txt').lerLinha();
tags				= Caracteres.substituir(tags," ", "");
parametrosToken		= [metodo: "obterToken", user: user, pw: pw, ug: ug, baseTeste: baseTeste];

/*************************************************************************************
 Configura o início da requisição enviar()
**************************************************************************************/ 
// Salva o horário de início de execução do script para adicionar no log de tempo
inicioExecScript = Datas.hoje();

// Define se será utilizada a base de produção ou a de teste
se(baseTeste == "N") { url = "https://esfingews.tce.sc.gov.br/esfinge/services/" + wsdl;
	} senao { url = "https://esfingews.dev.tce.sc.gov.br/esfinge/services/" + wsdl; }

// Cria o objeto da requisição
servico = Soap.servico(url, namespace, prefixo);
servico.cabecalho('Accept-Encoding','gzip|deflate');

// Cria o cabeçalho padrão da requisição
header = '<wsse:Security mustUnderstand="1" xmlns:wsse="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd" xmlns:wsu="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd"><wsse:UsernameToken><wsse:Username>' + user + '</wsse:Username><wsse:Password Type="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-username-token-profile-1.0#PasswordText">' + pw + '</wsse:Password></wsse:UsernameToken></wsse:Security>';

// Todos os assuntos do e-sfinge tem o elemento raíz no formato <{prefixo}:enviar>, com excessão
// do assunto "ArquivoFísico". Essa lógica adapta o nome do elemento root para esperar ambos
se(!label.expressao(~/(?i)arquivofisico/).encontrouPadrao()) { 
  elementoRaiz = "$prefixo:enviar";   
} senao { 
  elementoRaiz = "$prefixo:enviarArquivo"; 
}
/*************************************************************************************
 Montagem do corpo da requisição enviar()
**************************************************************************************/ 
// Declara as variáveis utilizadas na lógica de envio
dadosTag 		= tags.dividir(~/\,/);
loteAtual 		= 0;
dadosLote		= 0;
dadosTotal		= 0;
arquivoLog		<< "0"; // Cria offset para simplificar match entre key do retorno da req.

// Cria o Loop principal que percorre as linhas do arquivo de dados
percorrer(enquanto: { arquivo.contemProximaLinha() }) {
  ++loteAtual;
  dadosLote = 0;
      
  // Obtem o token para envio
  sObterToken = Scripts.esfinge.token.executar(parametrosToken);
  se (sObterToken.variavel("semErro")) { token = sObterToken.variavel("token") };  
    
  // Configura o token para iniciar transferencia
  // Esse elemento não deve ser criado para o assunto ArquivoFisico    
  se(!label.expressao(~/(?i)arquivofisico/).encontrouPadrao()){
  	pTransf = [metodo: "iniciarTransferencia", 
               user: user, 
               pw: pw, 
               token: token, 
               baseTeste: baseTeste];
  	sIniciarTransf = Scripts.esfinge.token.executar(pTransf);
  }
  //Inicia a montagem do corpo da requisição a partir dos dados lidos;
  xmlBody = Arquivo.novo("corpoRequisicao_" + loteAtual +"_.xml", "xml");
  xmlBody.escreverInicioDocumento('UTF-8', '1.0');
  xmlBody.escreverInicioElemento(elementoRaiz);
  xmlBody.escreverElementoTexto('chaveToken', token);
  xmlBody.escreverElementoTexto('competencia', competencia);
  
  horarioInicioGeracaoLote = Datas.hoje();
  //Inicia a inserção dos dados da requisição
  percorrer(enquanto: { arquivo.contemProximaLinha() }) {
    // Mantém a contagem de dados enviados e quebra a linha atual
    ++dadosLote;
    ++dadosTotal;
    dadosLinha = arquivo.lerLinha().dividir(~/\;/); 
    arquivoLog << "" + dadosLinha;
    xmlBody.escreverInicioElemento(label);
    // Calcula o elemente idRetorno que define o número de envio do dado
	// Esse elemento não deve ser criado para o assunto ArquivoFisico    
    se(!label.expressao(~/(?i)arquivofisico/).encontrouPadrao()){
    	xmlBody.escreverElementoTexto("idRetorno", "" + dadosTotal);
    }
    // Inicia o Loop encapsulando os dados da linha com o nome das tags
    percorrer(dadosTag) { tag, indice ->        
      se (dadosLinha[indice] != " ") { 
        // Trata a ocorrência do caractere '&' que é reservado em XML
        dadoTratado = dadosLinha[indice].substituir("&","&amp;");
        xmlBody.escreverElementoTexto(tag, dadoTratado);
      }    
    }
    xmlBody.escreverFimElemento();    
    // Verifica se o tamanho do lote alcançou o máximo configurado, e
    // caso sim, encerra esse lote e inicia o envio
    se(dadosLote >= MAX_REGISTROS_LOTE) { parar(); }    
  }
  
  // Lógica auxiliar para gerar estatísticas de geração do lote
  horarioFimGeracaoLote = Datas.hoje();
  deltaGeracaoLote = Datas.diferencaSegundos(horarioInicioGeracaoLote, horarioFimGeracaoLote);
  mediaGerarLote << deltaGeracaoLote;
  LOG_TEMPO += "\nTempo de geração do Lote $loteAtual: $deltaGeracaoLote s.";
  
  // Finaliza o elemento XML do corpo da requisição
  xmlBody.escreverFimElemento();
  xmlBody.escreverFimDocumento();
  xmlBody.fechar();

  // Cria um objeto contendo a requisição enviada, e outro realizando o envio
  req = servico.mensagem().cabecalho(header).corpo(xmlBody).requisicao();  
  horarioInicioEnvioLote = Datas.hoje();
  ret = servico.mensagem().cabecalho(header).corpo(xmlBody).executar();

  // Lógica auxiliar para gerar estatísticas de envio do lote
  horarioFimEnvioLote = Datas.hoje();
  deltaEnvioLote = Datas.diferencaSegundos(horarioInicioEnvioLote, horarioFimEnvioLote);
  mediaEnvioLote << deltaEnvioLote;
  LOG_TEMPO += "\nTempo de envio do Lote $loteAtual: $deltaGeracaoLote s.";
  
  // Anexa o objeto de requisição no resultado do script.
  arquivoResultado = Arquivo.novo('RequisicaoSOAP','txt');
  arquivoResultado.escrever(req.conteudo());
  Resultado.arquivo(arquivoResultado, "RequisicaoSOAP_Lote_" + loteAtual + ".txt");

  //Trata o retorno da requisição
  se(ret) {
   	// Anexa no resultado o retorno da requisição SOAP
    arquivoRetorno = Arquivo.novo('RespostaSOAP', 'txt');
    arquivoRetorno.escrever(ret.conteudo());
    Resultado.arquivo(arquivoRetorno, "RetornoSOAP_Lote_" + loteAtual + ".txt");   
    retXML = ret.xml(); 
    
    // Verifica se houve o retorno de algum erro
    se (ret.conteudo().expressao(~/(?i)erro/).encontrouPadrao()) {
		ocorreuFaultcode = true;
        retXML.proximoElemento("mensagem");
      	mensagem = retXML.valor();
      	LOG += "\nResultado: Houve um erro na requisição do lote $loteAtual."; 
      	LOG += "\nMensagem: $mensagem";
    }
    
    // Verifica se houve o retorno de algum faultcode
    se (ret.conteudo().expressao(~/(?i)fault/).encontrouPadrao()) {
      	ocorreuFaultcode = true;
        retXML.proximoElemento("faultcode");
        faultCode = retXML.valor();
      	retXML.proximoElemento("faultstring")
        faultString = retXML.valor();      
        LOG += "\nResultado: Houve um erro na requisição do lote $loteAtual.";
      	LOG += "\nFaultcode: ($faultCode) $faultString";
    }   
    
    // Se não ocorreu nem erro e nem faultcode, assume que a requisição foi enviada
    // com sucesso e inicia a geração do log para o retorno
    se(!(ret.conteudo().expressao(~/(?i)erro|faultcode/).encontrouPadrao())) {   
      LOG += "\n>> Resultado: Envio do lote $loteAtual efetuado com sucesso.\n";	
      semErro = true;    

      // Executa a função finalizarTransferencia() para encerrar o token e validar envio.
      // Se o envio for de arquivo físico, essa função não deve ser executada.
      se(!label.expressao(~/(?i)arquivofisico/).encontrouPadrao()){
        pFinaliz = [metodo: "finalizarTransferencia", 
                    user: user, 
                    pw: pw, 
                    token: token, 
                    baseTeste: baseTeste];
        sFinalizarTransf = Scripts.esfinge.token.executar(pFinaliz);
      }
      // Loop que percorre a mensagem de retorno de todos os dados enviados
      percorrer(enquanto:{retXML.proximoElemento("key")}) {            
        // Adquire chave do retorno
        idRetorno = retXML.valor();       
        // Adquire código da mensagem do retorno
        retXML.proximoElemento("codigo");
        codMensagem = retXML.valor();       
        // Adquire a mensagem do retorno
        retXML.proximoElemento("mensagem");
        msgRetorno = retXML.valor();       
        
        // Cria o texto do log para a quela linha
        logTemp = "\n>> Lote: $loteAtual || ID Retorno: $idRetorno";
        logTemp += "\nMensagem: ($codMensagem) $msgRetorno\n";
        
        //Verifica se ocorreu alguma mensagem de alerta no lote
        se(!msgRetorno.expressao(~/(?i)ok|já cadastrad/).encontrouPadrao()) {
          ocorreuAlerta = true;
        }
        // Imprime o conteúdo da linha que ocorreu o erro (menos para arquivoFisico)       
        se(!label.expressao(~/(?i)arquivofisico/).encontrouPadrao()){
        	logTemp += "Dados linha: " + arquivoLog[Integer.valueOf(idRetorno)] + "\n";
        }
        
        // Verifica se deve ou não escrever no log os envios bem sucedidos
        se(EXIBIR_BEM_SUCEDIDOS || 
           !msgRetorno.expressao(~/(?i)ok|já cadastrad/).encontrouPadrao()){ 
          LOG += logTemp; 
        }
      }  	
    }
  }
}

// Salva o horário de início de execução do script para adicionar no log de tempo
fimExecScript = Datas.hoje();

/*************************************************************************************
  Calcula estatísticas de envio se o parâmetro IMPRIMIR_LOG_TEMPO for 'true'
**************************************************************************************/
se(IMPRIMIR_LOG_TEMPO) {
  mediaLotes 	= 0;
  contagemLotes = 0;
  mediaEnvios	= 0;
  contagemEnvios= 0;
  
  // Calcula o tempo total de execução do script
  tempoExecScript = Datas.diferencaSegundos(inicioExecScript, fimExecScript);
  se(tempoExecScript == 0) { tempoExecScript = "< 1"; }
  
  // Média de tempo de geração dos lotes
  percorrer(mediaGerarLote) { 
  	mediaLotes += item;
  	contagemLotes++; }  
  mediaLotes /= contagemLotes;
  se(mediaLotes == 0) { mediaLotes = "< 1"; }
  
   // Média de tempo de envio/respotas dos lotes
  percorrer(mediaEnvioLote) { 
  	mediaEnvios += item;
  	contagemEnvios++; }  
  mediaEnvios /= contagemEnvios;
  se(mediaEnvios == 0) { mediaEnvios = "< 1"; }
  
  // Escreve os resultados no log de tempo
  LOG_TEMPO += "\n\n";
  LOG_TEMPO += "Tempo total de execução do script: $tempoExecScript s.";
  LOG_TEMPO += "\nTempo médio para geração de lotes: $mediaLotes s.";
  LOG_TEMPO += "\nTempo médio para envio/resposta dos lotes: $mediaEnvios s.";
}

/*************************************************************************************
  Se configurado, imprime o log com os resultados da requisição
**************************************************************************************/

// Imprime o conteúdo de retorno filtrado no log
se (IMPRIMIR_LOG_TEMPO) { imprimir LOG_TEMPO; } 
se (IMPRIMIR_LOG_ENVIO) { imprimir LOG; }