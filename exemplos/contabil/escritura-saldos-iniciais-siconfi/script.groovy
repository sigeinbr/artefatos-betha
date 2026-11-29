utilitariosCloud = Scripts.utilitarios_contabil_cloud.importar(); // importanto componente utilitários cloud
utilitariosInicioExercicio = Scripts.utilitarios_encerramento_inicio_exercicio.importar(); // importanto componente utilitários inicio encerramento 
entidade = parametros.entidade.selecionado.valor;
exercicio = parametros.exercicio.valor;
idPlanoContas = utilitariosCloud.getPlanoContas(entidade,exercicio);
lotesEnvioServiceLayer = []; // array que controla o envio de lotes para o service layer
usuarioLogado = usuario.id

if(Variavel.BTH_CONTABIL_CHAVE == null){
  suspender("\n[ERRO] - A variável de ambiente não está configurada para essa entidade. Entre em contato com seu Canal de Atendimento.")
}

escrituraLancamentoSaldoAbertura = { listaIdLancamento,exercicio,usuarioLogado  ->
  
  lotesEnviadosServiceLayer = [];
  servicoServiceLayerEscritura =  "SALDO_INICIAL_ESCRITURANDO_LANCAMENTO"
  percorrer(listaIdLancamento){ 
    // ESCRITURANDO LANCAMENTO DE ENCERRAMENTO 
    escrituraDocumento = [
      idIntegracao : String.valueOf((indice+1)),
      content:[
        exercicio : exercicio ,
        idOrigem : Integer.valueOf(String.valueOf(item)),
        tipoOrigem : "SALDO_INICIAL"
      ]
    ];
    // efetua o envio do lote por meio da função enviaLoteServiceLayer, pega o retorno com o id do lote enviado e joga dentro do array de lotesEnviadosServiceLayer para futuras consultas
    urlEscrituracao = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/inicia-escrituracao";
    imprimir "urlEscrituracao : " + urlEscrituracao
    imprimir "escrituraDocumento : "  + escrituraDocumento
    imprimir "servicoServiceLayerEscritura : " + servicoServiceLayerEscritura
    imprimir "usuarioLogado : " + usuarioLogado;
    
    lotesEnviadosServiceLayer << utilitariosInicioExercicio.enviaLoteServiceLayer(urlEscrituracao,escrituraDocumento,servicoServiceLayerEscritura,usuarioLogado);
    imprimir " ---------------------------- "
    imprimir "Escriturando documento : "
    imprimir " ---------------------------- "
    imprimir escrituraDocumento
    imprimir " ---------------------------- "
  }
  imprimir lotesEnviadosServiceLayer;
}



idFaseSaldoInicial = nulo; // criando a variavel que vai guardar o id da fase

getFaseSaldoInicial = { exercicio,idPlanoContas -> 
  
  limit = 100;
  offset = 0
  consultaGET = [];
  hasNext = true;
  // fazendo uma consulta paginada para achar os itens dos lancamentos dos saldos iniciais
  while(hasNext){ 
    urlConsulta = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/fases/?limit=$limit&offset=$offset"
    offset = offset + limit; // somando a paginação do offset
    httpConsulta = Http.servico(urlConsulta).chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE).GET();
    httpConsulta = httpConsulta.json();
    hasNext = httpConsulta.hasNext
    for(get in httpConsulta.content) {
      consultaGET << get ; // alimentando o array com os itens do retorno get;
    }
  }
  consultaGET = consultaGET.find{aux -> aux.content.configuracao.id == idPlanoContas && aux.content.tipo.key == "SALDO_INICIAL"}
  return consultaGET.idGerado.id;
}

idFaseSaldoInicial = getFaseSaldoInicial(exercicio,idPlanoContas); // id da fase de saldo inicial
imprimir "idFaseSaldoInicial : " + idFaseSaldoInicial

getRegistrosSaldosIniciais = { exercicio,idPlanoContas,idFaseSaldoInicial -> 
  limit = 100;
  offset = 0
  consultaGET = [];
  hasNext = true;
  // fazendo uma consulta paginada para achar os itens dos lancamentos dos saldos iniciais
  while(hasNext){ 
    urlConsulta = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/saldos-iniciais-itens?limit=$limit&offset=$offset"
    offset = offset + limit; // somando a paginação do offset
    httpConsulta = Http.servico(urlConsulta).chaveIntegracao(Variavel.BTH_CONTABIL_CHAVE).GET();
    httpConsulta = httpConsulta.json();
    hasNext = httpConsulta.hasNext
    for(get in httpConsulta.content) {
      if(Integer.valueOf(get.content.fase.id) != Integer.valueOf(idFaseSaldoInicial)){continue;}
      consultaGET << get.idGerado.id ; // alimentando o array com os itens do retorno get;
      //consultaGET << get ; // alimentando o array com os itens do retorno get;
    }
  }  
  //return consultaGET.findAll{aux -> aux.content.fase.id == Integer.valueOf(idFaseSaldoInicial)}.unique()  
  return consultaGET
}


/*
CHAMANDO A FUNÇÃO QUE IRÁ TRAZER TODOS OS DADOS DE LANCAMENTOS DE SALDO INICIAL FEITOS NO INICIO DO EXERCICIO
*/
getLancamentosSaldosIniciais = getRegistrosSaldosIniciais(exercicio,idPlanoContas,idFaseSaldoInicial);
imprimir getLancamentosSaldosIniciais



imprimir "Enviando Lotes para Escrituração.."
escrituraLancamentoSaldoAbertura(getLancamentosSaldosIniciais,exercicio,usuarioLogado);
imprimir "Fim da Escrituração!"
