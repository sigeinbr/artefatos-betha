exercicio = parametros.exercicio.valor;
retencao = parametros.retencao.selecionados.valor;
entidade = parametros.entidade.selecionado.valor;
aplicacoes = parametros.aplicacoes.selecionados.valor;


//Busca dados no componente unidadegestora
unidadeGestora = Scripts.unidadegestora.importar();
unidadeGestora.retornaEntidade(entidade);
token =  unidadeGestora.retornaEntidade.token;
//imprimir 'token '+ token
if ( !token ){
  suspender("Erro, não existe token informado no cadastro de Entidades.");
}

//Valida token
consultaToken = { tokenClosure -> 
  url = "https://plataforma-oauth.betha.cloud/auth/oauth2/tokeninfo?access_token=" + tokenClosure
  acessoToken = Http.servico(url).GET();
  acessoToken = acessoToken.json();
  //entidadeToken = acessoToken.user.attributes.singleAccess.expressao(~/$entidade/).encontrouPadrao()
  imprimir 'acessoToken ' + acessoToken
  if( ''+acessoToken == '[error:not_found]'){
    suspender("Verificar Token, o mesmo esta invalido!!");
  }
  if(acessoToken.expired ){
    suspender("Token Expirado!");
  }
  
  if(acessoToken.user.attributes.singleAccess.expressao(~/$entidade/).encontrouPadrao() == false){
    suspender("Este token não é desta entidade!");
  } 
  imprimir "Validação Token : Ok!"
}

consultaToken(token); // consulta validade do token de service layer antes de fazer qualquer coisa.

if ( retencao ) {
  //Busca retenções
  
  campoAdicionalArray = []
  cont = 0
  percorrer( retencao) { rt ->
    cont++
      campoAdicionalArray << [
        idIntegracao:String.valueOf(cont),
        idGerado:[ 
          id: Numeros.numero(rt)
        ],
        content:[ 
          exercicio: exercicio       
        ] 
      ] 
    
  }
  imprimir 'campoAdicionalArray ' + campoAdicionalArray
  
  contador = 0;
  percorrer(campoAdicionalArray.collate(25) ) {
    
    contador = contador + 1;  
    
    imprimir 'Inicio Retenções '+ Datas.hoje().formatar('HH:mm:ss')
    // Inicio do envio dos pacotes 
    urlEnvio = 'https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/retencoes-exercicios'
    //token = parametros.token.valor;
    token = 'Bearer ' + token;
    conteudoLote = item;
    imprimir 'item ' + JSON.escrever(conteudoLote) 
    serviceLayerContabil = "https://con-sl-rest.betha.cloud/contabil/service-layer";
    servicoServiveLayer = "DELETE";
    
    idLote = ""
    
    // preparando os dados para envio
    // criando o serviço http 
    servico = Http.servico(urlEnvio)  
    //criando o PATCH dos dados para o cloud
    resposta = servico.cabecalho('Authorization',token)
    .cabecalho('Content-Type','application/json')
    .DELETE(conteudoLote, Http.JSON);
    
    // pegando o resultado do metodo post e trannsformando ele em json
    respostaJSON = resposta.json();  
    imprimir 'Lote Envio ' + respostaJSON;
    imprimir 'Código Resposta Lote ' + resposta.codigo();
    
    // verifica se o retorno veio sem erros contendo o lote de migração e criando tratativas
    se(resposta.codigo() == 200){ // código 200 significa que a consulta foi correta
      idLote =  respostaJSON.idLote; // retornando o id do lote que foi processado e inserindo o mesmo em uma lista de ids para posterior consulta
      imprimir '|************************************************************************************************|'
      imprimir '       Lote Processado com Sucesso, Lote/Id: ' + contador + " / " + idLote
      imprimir '|************************************************************************************************|'
    }senao{
      // imprimir os dados do lote que não foi enviado via service layer    
      imprimir "Lote não processado, erro: " + resposta.codigo()
      imprimir "Resultado do envio : " + resposta.conteudo();
      imprimir "Conteudo de envio"
      imprimir "---------------------------------------"
      imprimir    conteudoLote
      imprimir "---------------------------------------"
      //mensagensErros("ENVIA_LOTE",'roberto.tosta');
      
    }
    imprimir 'Saída - Envio de Lote ao Service Layer : '  + Datas.hoje().formatar('HH:mm:ss')
    //retornar idLote
    
    
    // consulta estado dos lotes
    se (resposta.sucesso()){
      imprimir 'resposta.sucesso() ' + resposta.sucesso()
      json = resposta.json();
      urlLote = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/lotes/"+idLote
      // imprimir urlLote;
      requisicao = Http.servico(urlLote);
      requisicao.cabecalho('Authorization', token);  
      buscar = 1;
      percorrer(enquanto: {buscar == 1}){    
        resposta = requisicao.GET();
        resposta.imprimir();
        //imprimir "resposta " + resposta
        se (resposta.sucesso()){
          json = resposta.json();
          
          //imprimir 'item ' + item.status
          se (""+json.retorno.status != '[NAO_PROCESSADO]'){            
            
            imprimir "Fim - SUCESSO"
            buscar = 0
          }                              
          esperar 3.segundo         
        }senao{
          imprimir "Falha no DELETE"
          buscar = 0
        }
      }
      
    }senao{
      imprimir "Falha no DELETE"
    } 
    imprimir 'Saída - Consulta Situação dos Lotes : '  + Datas.hoje().formatar('HH:mm:ss')
    imprimir "-------------------------------------"
  }
}


if ( aplicacoes ) {
  campoAdicionalArray = []
  cont = 0
  percorrer( aplicacoes) { rt ->
    cont++
      campoAdicionalArray << [
        idIntegracao:String.valueOf(cont),
        idGerado:[ 
          id: Numeros.numero(rt)
        ],
        content:[ 
          exercicio: exercicio       
        ] 
      ] 
    
  }
  imprimir 'campoAdicionalArray ' + campoAdicionalArray
  
  contador = 0;
  percorrer(campoAdicionalArray.collate(25) ) {
    
    contador = contador + 1;  
    
    imprimir 'Inicio Tipo Aplicações '+ Datas.hoje().formatar('HH:mm:ss')
    // Inicio do envio dos pacotes 
    urlEnvio = 'https://tes-sl-rest.betha.cloud/tesouraria/service-layer/v2/api/tipos-aplicacoes-exercicios'
    //token = parametros.token.valor;
    token = 'Bearer ' + token;
    conteudoLote = item;
    imprimir 'item ' + JSON.escrever(conteudoLote) 
    serviceLayerContabil = "https://tes-sl-rest.betha.cloud/tesouraria/service-layer";
    servicoServiveLayer = "DELETE";
    
    idLote = ""
    
    // preparando os dados para envio
    // criando o serviço http 
    servico = Http.servico(urlEnvio)  
    //criando o PATCH dos dados para o cloud
    resposta = servico.cabecalho('Authorization',token)
    .cabecalho('Content-Type','application/json')
    .DELETE(conteudoLote, Http.JSON);
    
    // pegando o resultado do metodo post e trannsformando ele em json
    respostaJSON = resposta.json();  
    imprimir 'Lote Envio ' + respostaJSON;
    imprimir 'Código Resposta Lote ' + resposta.codigo();
    
    // verifica se o retorno veio sem erros contendo o lote de migração e criando tratativas
    se(resposta.codigo() == 200){ // código 200 significa que a consulta foi correta
      idLote =  respostaJSON.idLote; // retornando o id do lote que foi processado e inserindo o mesmo em uma lista de ids para posterior consulta
      imprimir '|************************************************************************************************|'
      imprimir '       Lote Processado com Sucesso, Lote/Id: ' + contador + " / " + idLote
      imprimir '|************************************************************************************************|'
    }senao{
      // imprimir os dados do lote que não foi enviado via service layer    
      imprimir "Lote não processado, erro: " + resposta.codigo()
      imprimir "Resultado do envio : " + resposta.conteudo();
      imprimir "Conteudo de envio"
      imprimir "---------------------------------------"
      imprimir    conteudoLote
      imprimir "---------------------------------------"
      //mensagensErros("ENVIA_LOTE",'roberto.tosta');
      
    }
    imprimir 'Saída - Envio de Lote ao Service Layer : '  + Datas.hoje().formatar('HH:mm:ss')
    retornar idLote
    
    
    // consulta estado dos lotes
    // consulta estado dos lotes
    se (resposta.sucesso()){
      imprimir 'resposta.sucesso() ' + resposta.sucesso()
      json = resposta.json();
      urlLote = "https://tes-sl-rest.betha.cloud/tesouraria/service-layer/v2/api/lotes/"+idLote
      // imprimir urlLote;
      requisicao = Http.servico(urlLote);
      requisicao.cabecalho('Authorization', token);  
      buscar = 1;
      percorrer(enquanto: {buscar == 1}){    
        resposta = requisicao.GET();
        resposta.imprimir();
        //imprimir "resposta " + resposta
        se (resposta.sucesso()){
          json = resposta.json();
          
          //imprimir 'item ' + item.status
          se (""+json.retorno.status != '[NAO_PROCESSADO]'){            
            
            imprimir "Fim - SUCESSO"
            buscar = 0
          }                              
          esperar 3.segundo         
        }senao{
          imprimir "Falha no DELETE"
          buscar = 0
        }
      }
      
    }senao{
      imprimir "Falha no DELETE"
    } 
    imprimir 'Saída - Consulta Situação dos Lotes : '  + Datas.hoje().formatar('HH:mm:ss')
    imprimir "-------------------------------------"
    
  }
}