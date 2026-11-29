utilitariosCloud = importar "utilitarios_contabil_cloud"; // importanto componente utilitários cloud

/****************  PARAMETROS *****************/
chave = parametros.chave.valor;  // caracter obrigatorio
apis = parametros.layouts.selecionados;
email = parametros.email.valor;  // caracter obrigatorio
/**********************************************/

getToken = { param ->   
  // criando o serviço http 
  servico = Http.servico(param.url);  
  resposta = servico
  .GET();
  
  return resposta
}

validadeToken = { param -> 	  	
	conteudo = utilitariosCloud.getToken(param.token);
  
	if(conteudo.expired == true || conteudo.error == 'not_found'){
		conteudo = "Chave de interação do Transparência Cloud expirada ou inválida : "
		conteudo = conteudo.concat(param.token + "\n");
		conteudo = conteudo.concat("Informe uma chave de interação do Transparência Cloud válida e vigente.")
		// envia email para informar que o token está invalido
        entidade = Dados.contabilidade.v1.entidades.busca(campos: 'id,uf,nome', criterio: "id = ${contextoExecucao.idEntidade}", primeiro: true);

        msg = "Ocorreu um erro no script que atualiza a data no transparência Cloud na entidade: ${entidade.id} - ${entidade.nome}/${entidade.uf}, protocolo de execução: ${contextoExecucao.idProtocolo}";
		msg = msg.concat("\nChave expirada ou inválida: ");
		msg = msg.concat(param.token + "\n");
		email = Email.novo()
		email.de('vertical.contabil@betha.com.br','Validação Token')
		     .para('waldner.viola@betha.com.br', 'Waldner')		   
		     .copiaPara('raul.alves@betha.com.br', 'Raul')
		     .assunto('Chave de interação do Transparência Cloud expirada ou inválida')
		     .mensagem(msg)
		     .enviar()		
        suspender(conteudo)
	}
}

def validarEmail(email) {
    def padrao = ~/\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Z|a-z]{2,7}\b/
    return (email ==~ padrao)
}

if (!validarEmail(email)){
    suspender("O E-mail não é válido.")
}

validadeToken([token : chave]);

if(apis.toString().contains("TODOS")){
  apis = ["diarias","adiantamentos","transferenciasfinanceirasconcedidas","empenhosordemcronologicapagos","despesascredor","movimentacoesbancariasmensal","transferenciasfinanceirasrecebidas","conveniosrepassados","conveniosrecebidos","despesasviagens","empenhosordemcronologicapagar","execucaoextraorcamentaria","despesasorcamentarias","receitasorcamentariasdiarias","receitasorcamentarias","execucaodespesas","repasses","emendas"];
}

chave = 'Bearer ' + chave;

def getServico(api, chave ) { 
  return Http.servico("https://api.iteracao.transparencia.betha.cloud/transparencia/api/iteracao/")
  .caminho(api)
  .cabecalho(['Content-Type': 'application/json', 'Authorization' : "${chave}"]) 
}

iniciar = {api, chave, email ->
  body = [
    'cargaInicial' : false,
    'emails' : [[
      'enderecoEmail' : email,
      'usuario' : contextoExecucao.usuario.id,
      'nome' : contextoExecucao.usuario.id
    ]]
  ];
  
  return getServico(api, chave).POST(body, Http.JSON);
}

finalizar = {api, chave, idIteracao ->  
  return getServico(api, chave).caminho('finaliza/{idIteracao}').POST([], Http.JSON, ['idIteracao' : idIteracao]);  
}

excluir = {api, chave, idIteracao -> 
  return getServico(api, chave).caminho('{idIteracao}').DELETE(['idIteracao' : idIteracao]);
}

for(api in apis){  
  inicioRequisicao = iniciar(api, chave, email);
  
  if (!inicioRequisicao.sucesso()) {
    exclusao = excluir(api, chave, idIteracao);    
    suspender('Erro ao abrir requisição com o transparência cloud')
  }  
  
  respostaInicio = inicioRequisicao.json();
  idIteracao = respostaInicio['id'];
  
  fimRequisicao = finalizar(api, chave, idIteracao);
   
  if (fimRequisicao.sucesso()) {
    imprimir "Foi enviada uma carga vazia para atualizar a data do último envio no Portal da Transparência"
  } else {    
    exclusao = excluir(api, chave, idIteracao);        
    suspender('Erro ao finalizar requisição com o transparência cloud');
  }  
}