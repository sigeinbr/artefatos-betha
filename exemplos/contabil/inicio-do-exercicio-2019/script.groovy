/*
IMPORTAÇÃO DE COMPONENTES
*/
utilitariosCloud = Scripts.utilitarios_contabil_cloud.importar(); // importanto componente utilitários cloud
utilitariosEncerramentoInicio = Scripts.utilitarios_encerramento_inicio_exercicio.importar(); // importanto componente utilitarios para uso nas rotinas de encerramento e inicio do exercicio
rotinasInicioExercicio = Scripts.etapas_inicio_exercicio.importar(); // importando componente que insere as etapas do encerramento
/*
PARAMETROS DE SCRIPTS
*/
usuarioLogado = usuario.id;
exercicio = parametros.exercicio.valor;
entidade = parametros.entidade.selecionado.valor;
dataEncerramentoInicio = parametros.dataEncerramentoInicio.valor;
dataEncerramentoInicio = dataEncerramentoInicio.formatar('yyyy-MM-dd');
token = parametros.token.valor;
token = 'Bearer ' + token // token de conversão solicitado para BETHA
dataInicio =  Datas.data(exercicio,1,1).formatar('yyyy-MM-dd');
dataFim = Datas.data(exercicio,1,1).formatar('yyyy-MM-dd');
arquivoLog = parametros.arquivoLog?.valor?:false



// constante que sempre será passado como parâmetro para os componentes, depois apenas complementamos o endereço com a rota da api desejada
// [falta fazer] criar o serviço aqui dentro e depois repassar isso para os componentes;
serviceLayerContabil = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer"; 

// essa variavel mapa irá registrar todas as minhas ocorrencias sobre a consulta dos lotes e de qual fase pertence esses lotes, os status do lote, e as tentativas que foram feitas
mapaLotesIntegracao = [:]

imprimir "--------------------------"
imprimir "PARAMETROS DE EXECUÇÃO"
imprimir "--------------------------"
imprimir  "Exercício: " + exercicio;
imprimir  "Entidade: " + entidade;
imprimir  "Token conversão: " + token;
imprimir  "Data Inicial : " + dataInicio
imprimir  "Data Final : " + dataFim
// utilizando o componente utilitarios para pegar o id do plano de contas
idPlanoContas = utilitariosCloud.getPlanoContas(entidade,exercicio);
imprimir Datas.hoje().formatar('HH:mm:ss');
imprimir  "Plano de Contas : " + idPlanoContas;
imprimir "Gerando lista de contas corrente.(geraContasCorrentes)"
// inserindo os contas correntes manualmente
listaContaCorrente = utilitariosEncerramentoInicio.geraContasCorrentes(idPlanoContas,exercicio);
imprimir "--------------------------"

se(!arquivoLog){
 
  // verifica se já existe fase de abertura do saldo
    listaEtapasAberturaSaldo = utilitariosEncerramentoInicio.registrosBuscaServiceLayer(utilitariosEncerramentoInicio.consultaRegistrosServiceLayer(utilitariosEncerramentoInicio.getAPIServiceLayer("CADASTRO_FASES_ENCERRAMENTO_INICIO"),token,usuarioLogado),"CADASTRO_FASES_SALDO_INICIAL",exercicio,idPlanoContas);
  
  // caso já exista fases cadastradas para esta entidade é porque o usuário já rodou a rotina alguma vez.
  se(listaEtapasAberturaSaldo.size() > 0){
    //imprimir listaEtapasAberturaSaldo
    imprimir "--------------------------"    
    imprimir "Arquivo de Log nos parâmetros de execução deste scripts não foi preenchido!";
    imprimir "Para encontrar o arquivo de log basta verificar as execuções anteriores, e acessar o item 'Resultado' na linha de execução!";
    imprimir "Obs: Sempre pegue o ultimo arquivo de log gerado.";
    imprimir "--------------------------"
    utilitariosEncerramentoInicio.mensagensErros("ARQUIVO_LOG",usuarioLogado);    
  }
  
  
  // criando a data de abertura dos saldos
  imprimir "Criando data dos Saldos Inicias.";
  imprimir 'entrada : '  + Datas.hoje().formatar('HH:mm:ss')
  rotinasInicioExercicio.dataSaldoAbertura(idPlanoContas,exercicio,dataEncerramentoInicio,token,serviceLayerContabil,mapaLotesIntegracao,usuarioLogado)
  imprimir 'saida : '  + Datas.hoje().formatar('HH:mm:ss')
  imprimir "Data Inserida."
  
  
  // criando as fases de abertura do exercicio 
  imprimir "Criando as fases de abertura dos saldos.";
  imprimir 'entrada : '  + Datas.hoje().formatar('HH:mm:ss');
  rotinasInicioExercicio.etapasSaldoAbertura(idPlanoContas,exercicio,token,serviceLayerContabil,mapaLotesIntegracao,usuarioLogado);
  imprimir 'saida : '  + Datas.hoje().formatar('HH:mm:ss');
  imprimir "Fases criadas."
  
	// verifica se já existe fase se encerramento criada para a entidade em questão.  
    listaEtapasInicio = utilitariosEncerramentoInicio.registrosBuscaServiceLayer(utilitariosEncerramentoInicio.consultaRegistrosServiceLayer(utilitariosEncerramentoInicio.getAPIServiceLayer("CADASTRO_FASES_ENCERRAMENTO_INICIO"),token,usuarioLogado),"CADASTRO_FASES_INICIO_EXERCICIO",exercicio,idPlanoContas);
  
  // caso já exista fases cadastradas para esta entidade é porque o usuário já rodou a rotina alguma vez.
  se(listaEtapasInicio.size() > 0 ){
    imprimir "--------------------------"    
    imprimir "Arquivo de Log nos parâmetros de execução deste scripts não foi preenchido!";
    imprimir "Para encontrar o arquivo de log basta verificar as execuções anteriores, e acessar o item 'Resultado' na linha de execução!";
    imprimir "Obs: Sempre pegue o ultimo arquivo de log gerado.";
    imprimir "--------------------------"
    utilitariosEncerramentoInicio.mensagensErros("ARQUIVO_LOG",usuarioLogado);
  }
  
  // criando a data de encerramneto ou de inicio do exercicio
  imprimir "Criando data do inicio do exercicio.";
  imprimir 'entrada : '  + Datas.hoje().formatar('HH:mm:ss')
  rotinasInicioExercicio.dataInicioExercicio(idPlanoContas,exercicio,dataEncerramentoInicio,token,serviceLayerContabil,mapaLotesIntegracao,usuarioLogado)
  imprimir 'saida : '  + Datas.hoje().formatar('HH:mm:ss')
  imprimir "Data Inserida."
  
  // criando as fases de saldos iniciais
  imprimir "Criando as fases de inicio do exercicio.";
  imprimir 'entrada : '  + Datas.hoje().formatar('HH:mm:ss');
  rotinasInicioExercicio.etapasInicio(idPlanoContas,exercicio,token,serviceLayerContabil,mapaLotesIntegracao,usuarioLogado);
  imprimir 'saida : '  + Datas.hoje().formatar('HH:mm:ss');
  imprimir "Fases criadas."
  
  imprimir "--------------------------"
  imprimir "Lotes Gerados e Status"
  imprimir "--------------------------"
  imprimir mapaLotesIntegracao;
  // vendo o arquivo e retornando o mesmo para download
  utilitariosEncerramentoInicio.escreverArquivoLog(mapaLotesIntegracao);
  
}senao{
  mapaLotesIntegracao = [:];
  lerArquivo = Arquivo.ler(arquivoLog, 'csv');
  percorrer(enquanto: { lerArquivo.contemProximaLinha() }) {
    lote = "";
    cadastro = "";
    status = "";
    tentativas = "";
    se(lerArquivo.contemProximoValor()){
      se(lote == ""){ lote = lerArquivo.lerProximoValor() } 
      se(status == ""){ status = lerArquivo.lerProximoValor()  }
      se(cadastro == ""){ cadastro = lerArquivo.lerProximoValor()   }
      se(tentativas == ""){ tentativas = lerArquivo.lerProximoValor()  }
    }
    
    chave = [idLote : lote]
    mapaLotesIntegracao[chave] = [status : status , serviceLayer : cadastro, tentativas : tentativas]
  }
  
  // verifica se o arquivo que está sendo processado possui algum lote com o status diferente de EXECUTADO, caso tenha ele consulta o status do lote novamente;
  se(mapaLotesIntegracao.findAll{a,b -> b.status != "EXECUTADO"}.size() > 0){
    processandoLotesFalhos = mapaLotesIntegracao.groupBy{a,b -> b.serviceLayer}
    // cria um novo mapa zerado para continuar o processamento
    mapaLotesIntegracao = [:];
    processandoLotesFalhos.each{ key, value ->
      listaIdsLotes = []
      servicoServiceLayer = key;
      value.each{ a,b ->
        // lista de ids de lotes que serão reprocessados
        listaIdsLotes <<  a.idLote 
      } 
      imprimir servicoServiceLayer
      imprimir token
      imprimir listaIdsLotes      
      // enviar os lotes para consulta novamente
      mapaLotesIntegracao = utilitariosEncerramentoInicio.consultaSituacaoLotes(listaIdsLotes,token,servicoServiceLayer,mapaLotesIntegracao);
    }
    // vendo o arquivo e retornando o mesmo para download   
    utilitariosEncerramentoInicio.escreverArquivoLog(mapaLotesIntegracao); 
    imprimir "IMPORTE NOVAMENTE O ARQUIVO DE LOG GERADO PARA ESTA EXECUÇÃO DE SCRIPT!"
    utilitariosEncerramentoInicio.mensagensErros("IMPORTAR_LOG",usuarioLogado);  
  }  
}

imprimir mapaLotesIntegracao;

imprimir "--------------------------"
imprimir "Buscando os dados referentes as fases criadas"
imprimir "--------------------------"

idLoteProcessado = "";


// pegando o id gerado para a inserção da data do saldo de abertura
idDataLancamentoSaldoAbertura = utilitariosEncerramentoInicio.consultaLote(utilitariosEncerramentoInicio.getIdLote(mapaLotesIntegracao,"CADASTRO_DATA_SALDO_ABERTURA"),token,usuarioLogado).idGerado.id.join(",");
// pegando o id gerado para a inserção da data de inicio do encerramento.
idDataLancamentoInicio = utilitariosEncerramentoInicio.consultaLote(utilitariosEncerramentoInicio.getIdLote(mapaLotesIntegracao,"CADASTRO_DATA_ENCERRAMENTO_INICIO"),token,usuarioLogado).idGerado.id.join(",");

//imprimir resultadoLote
imprimir "Id data do saldo abertura : " + idDataLancamentoSaldoAbertura
imprimir "Id data do inicio : " + idDataLancamentoInicio

// temos que pegar essa lista e verificar;
listaEtapasSaldoAbertura = utilitariosEncerramentoInicio.registrosBuscaServiceLayer(utilitariosEncerramentoInicio.consultaRegistrosServiceLayer(utilitariosEncerramentoInicio.getAPIServiceLayer("CADASTRO_FASES_ENCERRAMENTO_INICIO"),token,usuarioLogado),"CADASTRO_FASES_SALDO_INICIAL",exercicio,idPlanoContas);

// pegando o id referente a configuração de data do encerramento que foi inserida anteriormente;
// temos que pegar essa lista e verificar;
listaEtapasInicio = utilitariosEncerramentoInicio.registrosBuscaServiceLayer(utilitariosEncerramentoInicio.consultaRegistrosServiceLayer(utilitariosEncerramentoInicio.getAPIServiceLayer("CADASTRO_FASES_ENCERRAMENTO_INICIO"),token,usuarioLogado),"CADASTRO_FASES_INICIO_EXERCICIO",exercicio,idPlanoContas);


// Lista de Fases de Saldo de Abertura
imprimir "Fases de saldo de abertura"
percorrer(listaEtapasSaldoAbertura){imprimir item};
// Lista de Fases de Encerramento do Exercicio
imprimir "Fases de inicio do exericico"
percorrer(listaEtapasInicio){imprimir item};

imprimir "--------------------------"
imprimir "Criando os lancamentos da primeira fase de inicio de exercicio."
imprimir "--------------------------"

// 1º SALDO INICIAL
// coringa para verificar se devemos ou não executar uma fase;
executaFase = false;
imprimir "Verifica se existe lançamento para a fase 'SALDOS_INICIAIS_ABERTURA'.";
// consulta o mapa mapaLotesIntegracao para verificar se existe registro de execução para esta etapa
existeLote = false;
mapaLotesIntegracao.findAll{key,value -> value.serviceLayer == "SALDOS_INICIAIS_ABERTURA"}.each{ key,value -> 
  existeLote = true;
  idLancamentoEncerramento = utilitariosEncerramentoInicio.consultaLote(key.idLote,token,usuarioLogado).idGerado.id.join(",");
  urlConsulta = utilitariosEncerramentoInicio.getAPIServiceLayer("LANCAMENTO_SALDO_INICIAL") + idLancamentoEncerramento
  imprimir urlConsulta
  // verificando se a fase tera que ser gerada novamente;
  se(utilitariosEncerramentoInicio.consultaRegistrosServiceLayer(urlConsulta,token,usuarioLogado).size() == 0){executaFase = true;}
}
// mais um coringa
se(!existeLote){executaFase = true}
// acessando a funcao referente a etapa 1 do encerramento
se(executaFase){
  // importanto o componente referente a primeira etapa do encerramento do exercicio
  etapa = Scripts.saldos_abertura_inscricao_restos.importar();
  // jogando false para o coringa de execução de fases
  executaFase = false;
  execucaoEtapa = etapa.alimentaSaldoInicialContas(exercicio,entidade,idPlanoContas,token,usuarioLogado,listaContaCorrente,serviceLayerContabil,mapaLotesIntegracao,listaEtapasSaldoAbertura,idDataLancamentoSaldoAbertura,dataInicio,dataFim)
  se(!execucaoEtapa){
    utilitariosEncerramentoInicio.mensagensErros("RESULTADO_FASES_ENCERRAMENTOS",usuarioLogado)
  }senao{
    utilitariosEncerramentoInicio.escreverArquivoLog(mapaLotesIntegracao)
  }
}

/*
COMEÇA INICIO DE EXERCÍCIO - ABERTURA
*/

// 2º FASE DO INICIO
executaFase = false;
imprimir "Verifica se existe lançamento para a fase 'FASE_INSCRICAO_RESTOS_NAO_PROCESSADOS_A_LIQUIDAR'.";
// consulta o mapa mapaLotesIntegracao para verificar se existe registro de execução para esta etapa
existeLote = false;
mapaLotesIntegracao.findAll{key,value -> value.serviceLayer == "FASE_INSCRICAO_RESTOS_NAO_PROCESSADOS_A_LIQUIDAR"}.each{ key,value -> 
  existeLote = true;
  idLancamentoEncerramento = utilitariosEncerramentoInicio.consultaLote(key.idLote,token,usuarioLogado).idGerado.id.join(",");
  urlConsulta = utilitariosEncerramentoInicio.getAPIServiceLayer("LANCAMENTO_INICIO_EXERCICIO") + idLancamentoEncerramento
  imprimir urlConsulta
  // verificando se a fase tera que ser gerada novamente;
  se(utilitariosEncerramentoInicio.consultaRegistrosServiceLayer(urlConsulta,token,usuarioLogado).size() == 0){executaFase = true;}
}
// mais um coringa
se(!existeLote){executaFase = true}
// acessando a funcao referente a etapa 1 do encerramento
se(executaFase){
  // importanto o componente referente a primeira etapa do encerramento do exercicio
  etapa = Scripts.inicio_inscricao_restos_np_aliquidar.importar();
  // jogando false para o coringa de execução de fases
  executaFase = false;
  execucaoEtapa = etapa.inicioRestosNaoProcessadosALiquidar(exercicio,entidade,idPlanoContas,token,usuarioLogado,listaContaCorrente,serviceLayerContabil,mapaLotesIntegracao,listaEtapasInicio,idDataLancamentoInicio,dataInicio,dataFim)
  se(!execucaoEtapa){
    utilitariosEncerramentoInicio.mensagensErros("RESULTADO_FASES_ENCERRAMENTOS",usuarioLogado)
  }senao{
    utilitariosEncerramentoInicio.escreverArquivoLog(mapaLotesIntegracao)
  }
}



// 3º FASE DO INICIO
executaFase = false;
imprimir "Verifica se existe lançamento para a fase 'FASE_INSCRICAO_RESTOS_NAO_PROCESSADOS_EM_LIQUIDACAO'.";
// consulta o mapa mapaLotesIntegracao para verificar se existe registro de execução para esta etapa
existeLote = false;
mapaLotesIntegracao.findAll{key,value -> value.serviceLayer == "FASE_INSCRICAO_RESTOS_NAO_PROCESSADOS_EM_LIQUIDACAO"}.each{ key,value -> 
  existeLote = true;
  idLancamentoEncerramento = utilitariosEncerramentoInicio.consultaLote(key.idLote,token,usuarioLogado).idGerado.id.join(",");
  urlConsulta = utilitariosEncerramentoInicio.getAPIServiceLayer("LANCAMENTO_INICIO_EXERCICIO") + idLancamentoEncerramento
  imprimir urlConsulta
  // verificando se a fase tera que ser gerada novamente;
  se(utilitariosEncerramentoInicio.consultaRegistrosServiceLayer(urlConsulta,token,usuarioLogado).size() == 0){executaFase = true;}
}
// mais um coringa
se(!existeLote){executaFase = true}
// acessando a funcao referente a etapa 1 do encerramento
se(executaFase){
  // importanto o componente referente a primeira etapa do encerramento do exercicio
  etapa = Scripts.inicio_inscricao_restos_np_emliquidacao.importar();
  // jogando false para o coringa de execução de fases
  executaFase = false;
  execucaoEtapa = etapa.inicioRestosNaoProcessadosEmLiquidacao(exercicio,entidade,idPlanoContas,token,usuarioLogado,listaContaCorrente,serviceLayerContabil,mapaLotesIntegracao,listaEtapasInicio,idDataLancamentoInicio,dataInicio,dataFim)
  se(!execucaoEtapa){
    utilitariosEncerramentoInicio.mensagensErros("RESULTADO_FASES_ENCERRAMENTOS",usuarioLogado)
  }senao{
    utilitariosEncerramentoInicio.escreverArquivoLog(mapaLotesIntegracao)
  }
}


// 4º FASE DO INICIO
executaFase = false;
imprimir "Verifica se existe lançamento para a fase 'FASE_INSCRICAO_RESTOS_PROCESSADOS'.";
// consulta o mapa mapaLotesIntegracao para verificar se existe registro de execução para esta etapa
existeLote = false;
mapaLotesIntegracao.findAll{key,value -> value.serviceLayer == "FASE_INSCRICAO_RESTOS_PROCESSADOS"}.each{ key,value -> 
  existeLote = true;
  idLancamentoEncerramento = utilitariosEncerramentoInicio.consultaLote(key.idLote,token,usuarioLogado).idGerado.id.join(",");
  urlConsulta = utilitariosEncerramentoInicio.getAPIServiceLayer("LANCAMENTO_INICIO_EXERCICIO") + idLancamentoEncerramento
  imprimir urlConsulta
  // verificando se a fase tera que ser gerada novamente;
  se(utilitariosEncerramentoInicio.consultaRegistrosServiceLayer(urlConsulta,token,usuarioLogado).size() == 0){executaFase = true;}
}
// mais um coringa
se(!existeLote){executaFase = true}
// acessando a funcao referente a etapa 1 do encerramento
se(executaFase){
  // importanto o componente referente a primeira etapa do encerramento do exercicio
  etapa = Scripts.inicio_inscricao_restos_processados.importar();
  // jogando false para o coringa de execução de fases
  executaFase = false;
  execucaoEtapa = etapa.inicioRestosNaoProcessados(exercicio,entidade,idPlanoContas,token,usuarioLogado,listaContaCorrente,serviceLayerContabil,mapaLotesIntegracao,listaEtapasInicio,idDataLancamentoInicio,dataInicio,dataFim)
  se(!execucaoEtapa){
    utilitariosEncerramentoInicio.mensagensErros("RESULTADO_FASES_ENCERRAMENTOS",usuarioLogado)
  }senao{
    utilitariosEncerramentoInicio.escreverArquivoLog(mapaLotesIntegracao)
  }
}



// 5º FASE DO INICIO
executaFase = false;
imprimir "Verifica se existe lançamento para a fase 'FASE_IDENTIFICACAO_RESULTADOS_ACUMULADOS_EXERCICIOS_ANTERIORES'.";
// consulta o mapa mapaLotesIntegracao para verificar se existe registro de execução para esta etapa
existeLote = false;
mapaLotesIntegracao.findAll{key,value -> value.serviceLayer == "FASE_IDENTIFICACAO_RESULTADOS_ACUMULADOS_EXERCICIOS_ANTERIORES"}.each{ key,value -> 
  existeLote = true;
  idLancamentoEncerramento = utilitariosEncerramentoInicio.consultaLote(key.idLote,token,usuarioLogado).idGerado.id.join(",");
  urlConsulta = utilitariosEncerramentoInicio.getAPIServiceLayer("LANCAMENTO_INICIO_EXERCICIO") + idLancamentoEncerramento
  imprimir urlConsulta
  // verificando se a fase tera que ser gerada novamente;
  se(utilitariosEncerramentoInicio.consultaRegistrosServiceLayer(urlConsulta,token,usuarioLogado).size() == 0){executaFase = true;}
}
// mais um coringa
se(!existeLote){executaFase = true}
// acessando a funcao referente a etapa 1 do encerramento
se(executaFase){
  // importanto o componente referente a primeira etapa do encerramento do exercicio
  etapa = Scripts.inicio_resultados_acumalados.importar();
  // jogando false para o coringa de execução de fases
  executaFase = false;
  execucaoEtapa = etapa.inicioResultadosAcumulados(exercicio,entidade,idPlanoContas,token,usuarioLogado,listaContaCorrente,serviceLayerContabil,mapaLotesIntegracao,listaEtapasInicio,idDataLancamentoInicio,dataInicio,dataFim)
  se(!execucaoEtapa){
    utilitariosEncerramentoInicio.mensagensErros("RESULTADO_FASES_ENCERRAMENTOS",usuarioLogado)
  }senao{
    utilitariosEncerramentoInicio.escreverArquivoLog(mapaLotesIntegracao)
  }
}



// 6º FASE DO INICIO
executaFase = false;
imprimir "Verifica se existe lançamento para a fase 'FASE_IDENTIFICACAO_REPASSSE_PROVISOES'.";
// consulta o mapa mapaLotesIntegracao para verificar se existe registro de execução para esta etapa
existeLote = false;
mapaLotesIntegracao.findAll{key,value -> value.serviceLayer == "FASE_IDENTIFICACAO_REPASSSE_PROVISOES"}.each{ key,value -> 
  existeLote = true;
  idLancamentoEncerramento = utilitariosEncerramentoInicio.consultaLote(key.idLote,token,usuarioLogado).idGerado.id.join(",");
  urlConsulta = utilitariosEncerramentoInicio.getAPIServiceLayer("LANCAMENTO_INICIO_EXERCICIO") + idLancamentoEncerramento
  imprimir urlConsulta
  // verificando se a fase tera que ser gerada novamente;
  se(utilitariosEncerramentoInicio.consultaRegistrosServiceLayer(urlConsulta,token,usuarioLogado).size() == 0){executaFase = true;}
}
// mais um coringa
se(!existeLote){executaFase = true}
// acessando a funcao referente a etapa 1 do encerramento
se(executaFase){
  // importanto o componente referente a primeira etapa do encerramento do exercicio
  etapa = Scripts.inicio_repasse_contas_provisao.importar();
  // jogando false para o coringa de execução de fases
  executaFase = false;
  execucaoEtapa = etapa.inicioRepasseProvisao(exercicio,entidade,idPlanoContas,token,usuarioLogado,listaContaCorrente,serviceLayerContabil,mapaLotesIntegracao,listaEtapasInicio,idDataLancamentoInicio,dataInicio,dataFim)
  se(!execucaoEtapa){
    utilitariosEncerramentoInicio.mensagensErros("RESULTADO_FASES_ENCERRAMENTOS",usuarioLogado)
  }senao{
    utilitariosEncerramentoInicio.escreverArquivoLog(mapaLotesIntegracao)
  }
}
