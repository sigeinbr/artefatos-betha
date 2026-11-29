utilitariosCloud = Scripts.utilitarios_contabil_cloud.importar(); // importanto componente utilitários cloud

entidade 		= parametros.entidade.selecionado.valor;
exercicio 		= parametros.exercicio.valor;
arquivosLog 	= parametros.log.valor; // arquivo de log de envio
arquivosLog 	= Arquivo.ler(arquivosLog, 'csv')
logExecucao 	= Arquivo.novo('logSaldosIniciaisExclusao.csv','csv');
linha 			= 0;
totalSucesso 	= 0;
totalErros 		= 0;

if(Variavel.BTH_CONTABIL_CHAVE == null){
  suspender("\n[ERRO] - A variável de ambiente não está configurada para essa entidade. Entre em contato com seu Canal de Atendimento.")
}

requisitaDadosLote = { in_lote ->
  resposta = nulo;
  tentar {
  	urlConsultaLote = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/lotes/" + in_lote;
    servico = Http.servico(urlConsultaLote).chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE);
    resposta = servico.GET().json();   
  } tratar {
  	imprimir "Falha na execução da função 'verificaLote'. $excecao";  
  }
  retornar resposta;
}


enviaDelete = { in_dados ->  
  tentar {
    imprimir "Enviando requisição com os dados: $in_dados";
    urlConsultaLote = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/contas-correntes-saldos-iniciais-itens";
    servico = Http.servico(urlConsultaLote).chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE); 
    resposta = servico.DELETE(JSON.escrever(in_dados), Http.JSON);    
    //imprimir "(${resposta.codigo()} ${resposta.conteudo()})";
    se(resposta.sucesso()){
      respostaJSON = resposta.json();
      idLote = respostaJSON.idLote; 
      logExecucao.escrever(idLote);
      logExecucao.novaLinha();
      totalSucesso++;
      imprimir "Lote de exclusão gerado: $idLote"
    }senao{  
      totalErros++;
      imprimir "Falha no envio do lote -> (${resposta.codigo()} ${resposta.conteudo()})";
    }
  } tratar {
    imprimir "Falha na execução da função 'enviaDelete'. $excecao"; 
  }
}

existeEnvio = false

percorrer(enquanto: { arquivosLog.contemProximaLinha() }) {
  // Organiza os dados do registro
  imprimir "----------------------------------------------------------------------------";
  conta = arquivosLog.lerProximoValor()
  lote = arquivosLog.lerProximoValor() 
  imprimir "Realizando leitura da linha ${++linha} com os dados [$lote]";
  
  // Monta o payload da exclusão
  respostaJSON = requisitaDadosLote(lote);
  if(respostaJSON.code){
    imprimir JSON.escrever(respostaJSON)
    continuar()
  }
  existeEnvio = true
  documentoDelete = [
    idIntegracao : "1",
    idGerado : [
      id: Integer.valueOf(respostaJSON.retorno.idGerado.id.join(","))
    ],
    content : [
      exercicio : exercicio
    ]
  ];
  
  // Realiza a requisição de exclusão
  enviaDelete(documentoDelete);
}

imprimir "----------------------------------------------------------------------------";
imprimir "Script finalizado com sucesso.";
imprimir "Requisições enviadas com sucesso: $totalSucesso";
imprimir "Requisições enviadas com erro: $totalErros";

if(existeEnvio){
	Resultado.arquivo(logExecucao);
}else{
  	suspender('[ERRO] - Analise o log de execução, tivemos um erro ao enviar os lotes!')
}