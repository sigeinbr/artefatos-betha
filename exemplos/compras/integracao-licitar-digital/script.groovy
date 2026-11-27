/*********************************************************************************************************************************
CONFIGURACOES
/********************************************************************************************************************************/
UTILIZAR_AMBIENTE_PRODUCAO		= true;
DRY_RUN							= false;
CASAS_DECIMAIS					= 4;
PREENCHER_DOCUMENTACAO_MEMBROS 	= true;
DATE_FORMAT 					= "yyyy-MM-dd";
DATE_TIME_FORMAT 				= "yyyy-MM-dd HH:mm";
ATRIBUICOES_RESPONSAVEIS 		= ['PREGOEIRO', 'PRESIDENTE', 'LEILOEIRO'];
BID_AMOUNT_DIFFERENCE			= "0,0001";

VALIDAR_TIPO_PROCESSO 			= true;
VALIDAR_TIPO_LICITACAO 			= true;
VALIDAR_FORMA_CONTRATACAO	 	= true;
VALIDAR_ITENS_PROCESSO 			= true;

VALIDAR_NUMERO_PROCESSO 		= true;
VALIDAR_NUMERO_LICITACAO 		= true;
VALIDAR_SESSAO_JULGAMENTO		= true;
/*********************************************************************************************************************************
CONSTANTES
/********************************************************************************************************************************/
pProcesso 						= parametros.pProcesso.selecionado.valor;
pAcao							= parametros.pAcao.selecionado.valor;
pProcessoLicitar				= parametros.pProcessoLicitar?.valor;
ARQUIVO_LOG 					= Arquivo.novo("${pAcao}_${pProcesso}_${Datas.hoje().formatar("dd_MM_yyyy")}.txt", "txt");

TOTAL_ERROS						= 0;
TOTAL_FORNECEDORES_CADASTRADOS	= 0;
TOTAL_PARTICIPANTES_CADASTRADOS = 0;
TOTAL_PROPOSTAS_ATUALIZADAS		= 0;
TOTAL_PROCESSOS_CADASTRADOS		= 0;

def sanitizarTexto = { in_texto ->
  retornar (in_texto?:"")
  .substituir("\r\n", " ")
  .substituir("\n", " ")
  .substituir("\r", " ")
  .expressao(~/\s+/).substituirPor(" ")
  .trim();
}

def ENVS = [
  PROD: [
    HOST: "https://app.licitardigital.com.br/api/v1/public/",
    API_KEY: Variavel.LICITAR_API_KEY,
    API_SECRET: Variavel.LICITAR_API_SECRET,
    UNIT_ID: Variavel.LICITAR_UNIT_ID
  ],
  TEST: [
    HOST: "https://api-services-qa.licitardigital.com.br/api/v1/public",
    API_KEY: "26504494-dd4f-4691-a6fb-d503f8bc7b2d",
    API_SECRET: "c14eea13-739a-4609-bb67-c2ec1256f6b3",
    UNIT_ID: "1994"
  ],
];

def BETHA_PARA_LICITAR = [
  origem: "betha",
  destino: "licitar"
];


def LICITAR_PARA_BETHA = [
  origem: "licitar", 
  destino: "betha"
];


def TIPO_PROCESSO = [
  [
    licitar: "trading", 
    betha: "PREGAO_ELETRONICO"
  ],
  [
    licitar: "trading", 
    betha: "PREGAO_PRESENCIAL"
  ],
  [
    licitar: "unenforceability", 
    betha: "INEXIGIBILIDADE"
  ],
  [
    licitar: "concurrence", 
    betha: "CONCORRENCIA_ELETRONICA"
  ],
  [
    licitar: "concurrence", 
    betha: "CONCORRENCIA"
  ],
  [
    licitar: "dispense", 
    betha: "DISPENSA_ELETRONICA"
  ],
  [
    licitar: "dispense", 
    betha: "DISPENSA_LICITACAO"
  ],
  [
    licitar: "auction", 
    betha: "LEILAO"
  ],
  [
    licitar: "auction", 
    betha: "LEILAO_ELETRONICO"
  ]
];


def TIPO_DISPUTA = [
  [
    licitar: "open", 
    betha: "ABERTO"
  ],
  [
    licitar: "open", 
    betha: "DISPENSA_COM_DISPUTA"
  ],
  [
    licitar: "openClose", 
    betha: "NAO_APLICA"
  ],
  [
    licitar: "openClose", 
    betha: "CONJUNTO"
  ],
  [
    licitar: "close", 
    betha: "FECHADO"
  ],
  [
    licitar: "openClose", 
    betha: "NAO_APLICA_DIALOGO_COMPETITIVO"
  ],
];


def TIPO_LICITACAO = [
  [
    licitar: "lowestPrice", 
    betha: "MENOR_PRECO"
  ],
  [
    licitar: "lowestPrice", 
    betha: "MAIOR_DESCONTO_ITEM"
  ],
  [
    licitar: "biggestDiscount", 
    betha: "MAIOR_DESCONTO_ITEM"
  ],
  [
    licitar: "biggestDiscount", 
    betha: "MAIOR_DESCONTO_TABELA"
  ],
  [
    licitar: "biggestPrice", 
    betha: "MELHOR_LANCE_OFERTA"
  ],
  [
    licitar: "biggestPrice", 
    betha: "MAIOR_LANCE"
  ],
  [
    licitar: "bestTechnique", 
    betha: "TECNICA_PRECO"
  ],
  [
    licitar: "bestTechnique", 
    betha: "MELHOR_TECNICA"
  ],
  [
    licitar: "techniqueAndPrice", 
    betha: "TECNICA_PRECO"
  ],
  [
    licitar: "greaterEconomicReturn", 
    betha: "MAIOR_RETORNO"
  ],
];


TIPO_BENEFICIO = [
  [
    licitar: "noBenefits", 
    betha: "NAO_SE_APLICA"
  ],
  [
    licitar: "noBenefits", 
    betha: "LIVRE"
  ],
  [
    licitar: "isExclusive", 
    betha: "EXCLUSIVA_MPES"
  ],
  [
    licitar: "subcontracting", 
    betha: "PERMITE_SUBCONTRATACAO"
  ],
  [
    licitar: "reservedQuota", 
    betha: "RESERVADA_MPES"
  ],
];


/*********************************************************************************************************************************
MÉTODOS UTILITÁRIOS
/********************************************************************************************************************************/
def escreverLog = { in_texto ->
  ARQUIVO_LOG.escrever(in_texto);
  ARQUIVO_LOG.novaLinha();
}


def escreverLogEImprimir = { in_texto ->
  escreverLog(in_texto);
  imprimir in_texto;
}


def getAuthorization = {
  return 'Basic '.concat(BaseCodec.padrao64().codifica("${ENVIRONMENT.API_KEY}:${ENVIRONMENT.API_SECRET}").texto());
}


def converteEnum = { in_tipoConversao, in_cadastro, in_valor ->
  out_valor = "";
  tentar {
    out_valor = in_cadastro.find({item -> item."${in_tipoConversao.origem}".equals(in_valor)})
    .collect({it})[in_tipoConversao.origem.equals("betha")?0:1]?.value?:"";    
    if(out_valor == ""){
      suspender("Não foi encontrado tipo de conversão para: [Cadastro: $in_cadastro, Valor: $in_valor]")
    }
  } tratar {
    escreverLog("Falha ao executar função 'converteEnum'. $excecao");
    TOTAL_ERROS++;
  }
  retornar out_valor;              
}


def getDadosProcessoLicitar = { in_idProcesso, in_idParam ->
  out_processo = ""; 
  
  imprimir 'getAuthorization: ' + getAuthorization()
  
  tentar {
    resposta = Http.servico(ENVIRONMENT.HOST)
    .caminho('getProcess')
    .cabecalho('Authorization', getAuthorization())
    .parametro('unitId', ENVIRONMENT.UNIT_ID)
    .parametro(in_idParam, in_idProcesso)   
    .GET();      
    if(resposta.sucesso()){
      out_processo = resposta.json();
    }       
  } tratar {
    escreverLog("Falha ao executar função 'getDadosProcessoLicitar'. $excecao");
    TOTAL_ERROS++;
  }
  retornar out_processo;
}


def getDadosProcessoLicitarById = { in_idProcesso ->
  retornar getDadosProcessoLicitar(in_idProcesso, 'id');
}


def getDadosProcessoLicitarByExternalId = { in_idProcesso ->
  retornar getDadosProcessoLicitar(in_idProcesso, 'externalId');
}


def cadastrarProcessoLicitar = { in_payload ->
  tentar {
    if(!DRY_RUN){
      resposta = Http.servico(ENVIRONMENT.HOST)
      .caminho('createProcess')
      .cabecalho('Authorization', getAuthorization()) 
      .POST(JSON.escrever(in_payload));     
      
      if(resposta.sucesso()){
        escreverLogEImprimir("Processo cadastrado com sucesso");
        TOTAL_PROCESSOS_CADASTRADOS++;
      } else {
        escreverLogEImprimir("Falha ao cadastrar processo");
      }
      escreverLogEImprimir(resposta.conteudo());
    } else {
      escreverLog("O processo não foi cadastrado pois a flag 'DRY_RUN' está configurada como 'true'");  
    }
  } tratar {
    escreverLog("Falha ao executar função 'cadastrarProcessoLicitar'. $excecao");
    TOTAL_ERROS++;
  }
}


def getDadosComissao = { in_idComissao ->
  out_dadosComissao = [];
  tentar { 
    membrosComissao = Dados.compras.v1
    .comissoesLicitacao.membros
    .busca(criterio: "comissaoLicitacao.id = $in_idComissao",
           campos: "responsavel(pessoa(cpfCnpj)), atribuicao");    
    percorrer(membrosComissao){ membro ->
      out_dadosComissao << [
        atribuicao: membro.atribuicao,
        cpf: membro.responsavel.pessoa.cpfCnpj
      ];
    }    
  } tratar {
    escreverLog("Falha ao executar função 'getDadosComissao'. $excecao");
    TOTAL_ERROS++;
  }
  retornar out_dadosComissao;
}


def formatarValor = { in_valor ->
  retornar in_valor.toString().expressao(~/\./).substituirPor(",")
}


def getDadosProcesso = { in_idProcesso ->
  out_dadosProcesso = [:];
  tentar {
    camposProcAdm = "numeroProcesso, dataProcesso, formaJulgamento(tipoLicitacao), formaContratacao(numeroSequencial, anoSequencial, modoDisputa, modalidade.modalidadeLegal)"
    .concat(", formaContratacao(dataAberturaEnvelope, dataInicioRecebimentoEnvelope, responsavel.pessoa.cpfCnpj, membroComissao.comissaoLicitacao.id, registroPreco), objeto");     
    out_dadosProcesso = Dados.compras.v1
    .processosAdministrativos
    .busca(criterio:  "id = $in_idProcesso", 
           campos: camposProcAdm,
           primeiro: true,
           valorPadrao: false);     
  } tratar {
    escreverLog("Falha ao executar função 'getDadosProcesso'. $excecao");
    TOTAL_ERROS++;    
  }
  retornar out_dadosProcesso;    
}


def getTipoJulgamento = {
  retornar Dados.compras.v1.processosAdministrativos.busca(criterio: "id = ${pProcesso}", campos: "formaJulgamento(tipoJulgamento)", primeiro: true).formaJulgamento.tipoJulgamento;
}


def getPossuiLote = {
  retornar Dados.compras.v1.processosAdministrativos.lotes.busca(criterio: "processoAdministrativo.id = ${pProcesso}", campos: "id").collect{it.id};
    }


def removeCaracteresEspeciais = { in_textoEntrada ->
  out_textoSaida = in_textoEntrada.expressao(~/[à|á|ã]/).substituirPor("a")
  .expressao(~/[Á|Ã|À]/).substituirPor("A")
  .expressao(~/[é|ê]/).substituirPor("e")
  .expressao(~/[É|É]/).substituirPor("E")
  .expressao(~/[É|É]/).substituirPor("")
  .expressao(~/[í]/).substituirPor("i")  
  .expressao(~/[Í]/).substituirPor("I")  
  .expressao(~/[õ|ó|ô]/).substituirPor("o")  
  .expressao(~/[Õ|Ó|Ô]/).substituirPor("O")
  .expressao(~/[ü|ú]/).substituirPor("u")
  .expressao(~/[Ú|Ü]/).substituirPor("U")
  .expressao(~/[ç]/).substituirPor("c")
  .expressao(~/[Ç]/).substituirPor("C")
  .expressao(~/  /).substituirPor(" ")
  .expressao(~/[,|~\\n~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|.|~|:|;|)|(|%|~\-|]/).substituirPor("");  
  retornar out_textoSaida;
}


def escreverLogInicioExecucao = {
  escreverLog("=================================\nIniciando execução integração Betha Compras - Licitar Digital\n=================================");
  escreverLog("Execução iniciada por ${usuario.id} em ${Datas.hoje().formatar("dd/MM/yyyy - HH:mm:SS")}");
  escreverLog("Parametros: $parametros");
  escreverLog("Tipo julgamento processo: ${getTipoJulgamento()}");
  escreverLog("Configurações: \nUTILIZAR_AMBIENTE_PRODUCAO: $UTILIZAR_AMBIENTE_PRODUCAO\nDRY_RUN: $DRY_RUN\nCASAS_DECIMAIS: $CASAS_DECIMAIS\nPREENCHER_DOCUMENTACAO_MEMBROS: $PREENCHER_DOCUMENTACAO_MEMBROS\nATRIBUICOES_RESPONSAVEIS: $ATRIBUICOES_RESPONSAVEIS\nBID_AMOUNT_DIFFERENCE: $BID_AMOUNT_DIFFERENCE");
}


def escreverLogResultado = {
  escreverLogEImprimir("=================================\nRotina finalizada com sucesso\n=================================");
  escreverLogEImprimir("Total erros: $TOTAL_ERROS");
  escreverLogEImprimir("Total processos cadastrados: $TOTAL_PROCESSOS_CADASTRADOS");  
  escreverLogEImprimir("Total fornecedores cadastrados: $TOTAL_FORNECEDORES_CADASTRADOS");
  escreverLogEImprimir("Total participantes cadastrados: $TOTAL_PARTICIPANTES_CADASTRADOS");
  escreverLogEImprimir("Total propostas atualizadas: $TOTAL_PROPOSTAS_ATUALIZADAS");  
}
/*********************************************************************************************************************************
MÉTODOS ROTINA EXPORTAÇÃO
/********************************************************************************************************************************/
def getItensProcesso = { in_idProcesso ->
  out_dadosItens = [];
  tentar {
    mapLoteItens = [:];    
    
    camposItensProcAdm = "configuracao(processoAdministrativo(formaJulgamento(tipoJulgamento))), material(tipoMaterial, descricaoCompleta, unidadeMedida(simbolo)), "
    .concat("id, numero, quantidade, percentual, tipoParticipacao, loteItem(id(processoAdministrativoLote(id, numeroLote, descricao))), configuracao(tipoBeneficio, valorUnitario, valorTotal, quantidade)");   
    
    itensProcAdm = Dados.compras.v1
    .processosAdministrativos.itens
    .busca(criterio: "configuracao.processoAdministrativo.id = $in_idProcesso",
           campos: camposItensProcAdm)
    
    percorrer (itensProcAdm) { item ->
      formaJulgamento = item.configuracao.processoAdministrativo.formaJulgamento.tipoJulgamento;
      
      tipoParticipacao = item.tipoParticipacao;
      tipoBeneficio = item.configuracao.tipoBeneficio.equals("DIVISAO_COTAS") ? tipoParticipacao : item.configuracao.tipoBeneficio;
      
      if(formaJulgamento == 'ITEM'){
        out_dadosItens << [
          lotNumber: item.numero,
          typeOfItems: item.material.tipoMaterial.equals("SERVICO") ? "service" : "product",
          lotDescription: "Lote $item.numero",
          bidAmountDifference: BID_AMOUNT_DIFFERENCE,
          typeOfBenefit: converteEnum(BETHA_PARA_LICITAR, TIPO_BENEFICIO, tipoBeneficio),
          hideReferenceValue: false,
          markManufacturerIsItRequired: false,
          documentIsItRequired: false,
          lotMultiplier: 1,
          customId: item.id,
          itemsLot: [[
            itemNumber: item.numero,
            itemDescription: sanitizarTexto(item.material.descricaoCompleta),
            quantity: formatarValor(item.quantidade),
            unitMeasurement: item.material.unidadeMedida.simbolo,
            unitValue: formatarValor(item.configuracao.valorUnitario),
            customId: item.id.toString()
          ]]
        ];
      }
      
      if(formaJulgamento == 'LOTE'){
        keyLote = [id: item.loteItem.id.processoAdministrativoLote.id];       
        if(!mapLoteItens[keyLote]){
          mapLoteItens[keyLote] = [
            lotNumber: item.loteItem.id.processoAdministrativoLote.numeroLote,
            typeOfItems: item.material.tipoMaterial.equals("SERVICO") ? "service" : "product",
            lotDescription: item.loteItem.id.processoAdministrativoLote.descricao,
            bidAmountDifference: BID_AMOUNT_DIFFERENCE,
            typeOfBenefit: converteEnum(BETHA_PARA_LICITAR, TIPO_BENEFICIO, tipoBeneficio),
            hideReferenceValue: false,
            markManufacturerIsItRequired: false,
            documentIsItRequired: false,
            lotMultiplier: 1,
            customId: item.loteItem.id.processoAdministrativoLote.id.toString(),
            itemsLot: []
          ];
        }    
        mapLoteItens[keyLote].itemsLot << [
          itemNumber: item.numero,
          itemDescription: sanitizarTexto(item.material.descricaoCompleta),
          quantity: formatarValor(item.quantidade),
          unitMeasurement: item.material.unidadeMedida.simbolo,
          unitValue: formatarValor(item.configuracao.valorUnitario),
          customId: item.id.toString()        
        ];    
      }
      
      if(formaJulgamento == 'GLOBAL'){
        keyLote = [id: 'GLOBAL'];       
        if(!mapLoteItens[keyLote]){
          mapLoteItens[keyLote] = [
            lotNumber: 1,
            typeOfItems: item.material.tipoMaterial.equals("SERVICO") ? "service" : "product",
            lotDescription: item.loteItem?.id?.processoAdministrativoLote?.descricao?:"Lote Global",
            bidAmountDifference: BID_AMOUNT_DIFFERENCE,
            typeOfBenefit: converteEnum(BETHA_PARA_LICITAR, TIPO_BENEFICIO, tipoBeneficio),
            hideReferenceValue: false,
            markManufacturerIsItRequired: false,
            documentIsItRequired: false,
            lotMultiplier: 1,
            customId: "global",
            itemsLot: []
          ];
        }    
        mapLoteItens[keyLote].itemsLot << [
          itemNumber: item.numero,
          itemDescription: sanitizarTexto(item.material.descricaoCompleta),
          quantity: formatarValor(item.quantidade),
          unitMeasurement: item.material.unidadeMedida.simbolo,
          unitValue: formatarValor(item.configuracao.valorUnitario),
          customId: item.id.toString()        
        ];  
      }
    }
    
    if(mapLoteItens != [:]){
      mapLoteItens.each{ k, v ->                
        out_dadosItens << v;      
      }
    }    
  } tratar {
    escreverLog("Falha ao executar função 'getItensProcesso'. $excecao");
    TOTAL_ERROS++;
  }
  
  retornar out_dadosItens;
}


def gerarPayloadProcBethaParaLicitar = { in_idProcesso ->
  payloadProcAdm = [:];
  tentar {
    procAdm = getDadosProcesso(in_idProcesso);
    
    payloadProcAdm = [
      unitId: ENVIRONMENT.UNIT_ID,
      externalId: procAdm.id.toString(),
      processType: converteEnum(BETHA_PARA_LICITAR, TIPO_PROCESSO, procAdm.formaContratacao.modalidade.modalidadeLegal),
      judgmentCriteria: converteEnum(BETHA_PARA_LICITAR, TIPO_LICITACAO, procAdm.formaJulgamento.tipoLicitacao),
      purcharseNumber: procAdm.formaContratacao.numeroSequencial.toString(),
      purcharseYear: procAdm.formaContratacao.anoSequencial.toString(),
      processNumber: procAdm.numeroProcesso.toString(),
      processYear: procAdm.dataProcesso.ano().toString(),
      decimalPlaces: CASAS_DECIMAIS,
      objectDescription: procAdm.objeto,
      itsPriceRegistration: procAdm.formaContratacao?.registroPreco?:false,
      isRideAllowed: false
    ];  
    
    methodDispute = converteEnum(BETHA_PARA_LICITAR, TIPO_DISPUTA, procAdm.formaContratacao?.modoDisputa?:"ABERTO");
    if(methodDispute != ""){
      payloadProcAdm << [methodDispute: methodDispute];
    }
    
    startDateTimeToSendProposal = procAdm.formaContratacao?.dataAberturaEnvelope?:"";
    if(startDateTimeToSendProposal != ""){
      payloadProcAdm << [startDateTimeToSendProposal: startDateTimeToSendProposal.format(DATE_TIME_FORMAT)];
    }
    
    startDateTimeToDispute = procAdm.formaContratacao?.dataInicioRecebimentoEnvelope?:"";
    if(startDateTimeToDispute != ""){
      payloadProcAdm << [startDateTimeToDispute: startDateTimeToDispute.format(DATE_TIME_FORMAT)];
    }
    
    if(procAdm.formaContratacao?.registroPreco?:false){
      payloadProcAdm << [expirationDatePriceRegistration: 12]  
    }
    
    if(PREENCHER_DOCUMENTACAO_MEMBROS){
      dadosComissao = getDadosComissao(procAdm.formaContratacao.membroComissao.comissaoLicitacao.id);
      
      docNumberCompetentAuthority = procAdm.formaContratacao?.responsavel?.pessoa?.cpfCnpj?:"";
      if(docNumberCompetentAuthority != ""){
        payloadProcAdm << [docNumberCompetentAuthority: docNumberCompetentAuthority];
      }
      
      docNumberAgent = dadosComissao.find({membro -> membro.atribuicao in ATRIBUICOES_RESPONSAVEIS}).collect({it})?.value[1]?:""
      if(docNumberAgent != ""){
        payloadProcAdm << [docNumberAgent: docNumberAgent];
      }
      
      docNumbersCommitteeMembers = dadosComissao.findAll({membro -> !(membro.atribuicao in ATRIBUICOES_RESPONSAVEIS)})?.cpf?:"";
      if(docNumbersCommitteeMembers){
        payloadProcAdm << [docNumbersCommitteeMembers: docNumbersCommitteeMembers];
      }
    }
    
    lotsItems = getItensProcesso(procAdm.id);
    if(lotsItems.size() > 0){
      payloadProcAdm << [lotsItems: lotsItems];
    }    
  } tratar {
    escreverLog("Falha ao executar função 'gerarPayloadProcBethaParaLicitar'. $excecao");
    TOTAL_ERROS++;    
  }    
  
  imprimir 'payloadProcAdm: ' + payloadProcAdm
  retornar payloadProcAdm;
}


def isProcessoValidoExportacao = { in_idProcesso -> 
  procAdm = getDadosProcesso(pProcesso);
  out_isProcessoValido = true;
  
  if(VALIDAR_TIPO_PROCESSO && converteEnum(BETHA_PARA_LICITAR, TIPO_PROCESSO, procAdm.formaContratacao?.modalidade?.modalidadeLegal?:"") == ""){
    out_isProcessoValido = false;   
    escreverLogEImprimir("O processo de id $in_idProcesso não possui um tipo válido: ${procAdm.formaContratacao?.modalidade?.modalidadeLegal?:""}");
  }
  
  if(VALIDAR_TIPO_LICITACAO && converteEnum(BETHA_PARA_LICITAR, TIPO_LICITACAO, procAdm.formaJulgamento?.tipoLicitacao?:"") == ""){
    out_isProcessoValido = false; 
    escreverLogEImprimir("O processo de id $in_idProcesso não possui um tipo de licitação válido: ${procAdm.formaJulgamento?.tipoLicitacao?:""}");
  }
  
  if(VALIDAR_FORMA_CONTRATACAO && !procAdm.formaContratacao?.modalidade?.modalidadeLegal){
    out_isProcessoValido = false;
    escreverLogEImprimir("O processo de id $in_idProcesso não possui forma de contratação informada.");
  }
  
  possuiItens = (Dados.compras.v1.processosAdministrativos.itens.busca(primeiro:true)?.id?:0) == 0;
  if(VALIDAR_ITENS_PROCESSO && possuiItens){
    out_isProcessoValido = false;
    escreverLogEImprimir("O processo de id $in_idProcesso não possui itens cadastrados.");
  }
  
  return out_isProcessoValido;
}


def iniciarExportacao = {  
  procAdm = getDadosProcesso(pProcesso);
  escreverLog("=================================\nIniciando cadastro de processos no sistema Licitar Digital\n=================================");    
  escreverLog("Processo: ${procAdm.numeroProcesso}/${procAdm.dataProcesso.ano()} ($procAdm.id)");
  
  if(isProcessoValidoExportacao(pProcesso)){
    payloadProcesso = gerarPayloadProcBethaParaLicitar(pProcesso);
    escreverLog("Dados gerados para integração: ".concat(JSON.escrever(payloadProcesso)));
    
    cadastrarProcessoLicitar(payloadProcesso);
  } else {
    escreverLogEImprimir("O processo informado não é válido portando não será exportado.");  
  }
}


/*********************************************************************************************************************************
MÉTODOS ROTINA IMPORTACAO
/********************************************************************************************************************************/
def getDadosProcessoFake = {
  return JSON.ler('{"status":"success","data":{"id":1397,"externalId":"seucodigointerno","processType":"trading","processNumber":"1234/2022","unenforceableNumber":null,"purcharseNumber":"1234/2022","budgetAllocationNumber":"123456","auctionFile":"https://url.com.br/nome_do_arquivo.pdf","simpleDescription":"Aquisições de veículos novos","publishedDate":"2022-01-29 18:01:28","startDateTimeToSendProposal":"2022-01-29 18:00:00","endDateProposalAcrreditation":null,"startDateTimeToDispute":"2022-01-29 18:05:00","decimalPlaces":2,"regionalBenefit":"noBenefit","typeValueBid":"unit","rateTypeBid":false,"pncpLink":"https://pncp.url.com.br/do-pncp","isItCanceled":false,"typeOfCancel":null,"isItFinished":false,"globalValuePurchase":null,"createdAt":"2022-01-29 18:00:36","updatedAt":"2022-01-29 18:05:00","organizationUnit":{"id":"1","name":"Secretaria de Saúde"},"stage":{"id":11,"description":"contract"},"legalSupport":{"id":999,"description":"Lei 10.520/2002 c/c Decreto 10.024/2019"},"priceRegistration":{"status":false,"monthsExpiration":1,"isItRideAllowed":false},"agreementOrTransfer":{"status":false,"origin":"national"},"methodDispute":{"id":1,"description":"methodOpen"},"judgmentCriterion":{"id":1,"description":"lowestPrice"},"team":{"agent":{"id":14,"name":"Nome do Pregoeiro"},"competentAuthority":{"id":18,"name":"Nome da Autoridade competente"},"committeeMembers":[{"id":15,"name":"Nome de pessoa da equipe de apoio"},{"id":104,"name":"Nome de pessoa da equipe de apoio"}]},"lotsItems":[{"id":27348,"lotNumber":1,"typeOfItems":"service","lotDescription":"Aquisição de veículos novos","lotMultiplier":1,"bidAmountDifference":1,"showReferenceValue":false,"referenceValue":200000,"typeOfBenefit":"noBenefit","quotaId":null,"markManufacturerIsItRequired":true,"documentIsItRequired":true,"lotStatus":"negotiation_finished","lotStage":"contract","isItDeserted":false,"isItFrustrated":false,"externalItemId":null,"createdAt":"2022-01-29 18:01:23.000","items":[{"id":104471,"itemNumber":1,"sequentialNumber":1,"itemDescription":"Veículos novos 2.0","quantity":4,"unitMeasurement":"Und","unitValue":50000,"subTotalValue":200000,"generalValue":200000,"createdAt":"2022-01-29 18:01:23.000","externalItemId":null}]}],"providers":[{"id":62,"docType":"J","docNumber":"66988752000110","companyName":"RAZÃO SOCIAL OU NOME DO FORNECEDOR","tradingName":"NOME FANTASIA","zipCode":"35700000","publicPlace":"Rua do endereço","district":"Centro","cityName":"Sete Lagoas","state":"MG","numberPlace":"235","complementPlace":"","ibgeCode":3167202,"emailForNotifications":null,"emailForBilling":null,"phoneNumber":null,"isItSimpleCompany":true,"simpleCompanyType":"me","isItRegionalCompany":false},{"id":63,"docType":"J","docNumber":"88258988000134","companyName":"RAZÃO SOCIAL OU NOME DO FORNECEDOR 2","tradingName":"NOME FANTASIA","zipCode":"35700000","publicPlace":"Rua do endereço","district":"Centro","cityName":"Sete Lagoas","state":"MG","numberPlace":"235","complementPlace":"","ibgeCode":3167202,"emailForNotifications":null,"emailForBilling":null,"phoneNumber":null,"isItSimpleCompany":true,"simpleCompanyType":"me","isItRegionalCompany":false}],"proposals":[{"lotId":27348,"lotNumber":1,"docNumber":"66988752000110","companyName":"RAZÃO SOCIAL OU NOME DO FORNECEDOR","dateProposal":"2022-01-29 18:03:17.000","valueProposal":235555.52,"requestedSample":false,"requestedAdditionalDocuments":false,"corroborativeDocuments":[{"link":"https://url.com.br/3ffac1ea4bebfa1.pdf","name":"1º Alteração contratual.pdf","dateTime":"2022-01-29 18:02:46"},{"link":"https://url.com.br/ja5bbc6ee1a70245.pdf","name":"CNH Sócio.pdf","dateTime":"2022-01-29 18:02:50"},{"link":"https://url.com.br/c5b4eb0033c46d57.pdf","name":"2. CNPJ Licitar.pdf","dateTime":"2022-01-29 18:02:55"}],"statusFinalClassification":"winner","classification":{"status":true,"dateTime":"2022-01-29 18:15:04"},"qualification":{"status":true,"dateTime":"2022-01-29 18:36:53","justification":null},"proposalItems":[{"id":104471,"itemNumber":1,"description":"Descrição inserida pelo fornecedor","manufacturer":null,"mark":null,"modelVersion":null,"initialValue":58888,"finalValue":54000}]},{"lotId":27348,"lotNumber":1,"docNumber":"88258988000134","companyName":"RAZÃO SOCIAL OU NOME DO FORNECEDOR 2","dateProposal":"2022-01-29 18:04:32.000","valueProposal":204000,"requestedSample":false,"requestedAdditionalDocuments":false,"corroborativeDocuments":[{"link":"https://url.com.br/3a8ae95850f0be2da741e.pdf","name":"2º Alteração contratual.pdf","dateTime":"2022-01-29 18:04:22"}],"statusFinalClassification":"not_callable","classification":{"status":true,"dateTime":"2022-01-29 18:15:23"},"qualification":{"status":false,"dateTime":null,"justification":"Motivos diversos."},"proposalItems":[{"id":104471,"itemNumber":1,"description":"Descrição inserida pelo fornecedor","manufacturer":null,"mark":null,"modelVersion":null,"initialValue":51000,"finalValue":51000}]}]}}');
}


def getIdFornecedor = { in_cpfCnpj ->
  retornar Dados.compras.v1.pessoas.fornecedores.busca(criterio: "pessoa.cpfCnpj = '$in_cpfCnpj'", primeiro: true).id?:0;
}


def getIdParticipante = { in_cpfCnpj ->
  retornar Dados.compras.v1.processosAdministrativos.participantes.busca(criterio: "fornecedor.pessoa.cpfCnpj = '$in_cpfCnpj' and processoAdministrativo.id = ${pProcesso}", primeiro: true)?.id?:0;
}


def cadastrarNovoFornecedor = { in_docFornecedor, in_nomeFornecedor -> 
  tentar {  
    dadosFornecedor = [
      pessoa: [
        cpfCnpj: in_docFornecedor,
        nome: in_nomeFornecedor
      ],
      situacao: "A",
      ativo: true,
      dtInclusao: Datas.hoje().formatar('yyyy-MM-dd'),
      emUso: false,
      optanteSimples: false,
      orgaoRegistroEmpresa: "JUNTA_COMERCIAL",
      porteEmpresa: "NAO_CLASSIFICADA",
      socios:[]
    ];    
    escreverLog("Iniciando cadastro de fornecedor com os dados: $dadosFornecedor");
    if(!DRY_RUN){
      Dados.compras.v1.pessoas.fornecedores.cria(conteudo: dadosFornecedor);
    }
    TOTAL_FORNECEDORES_CADASTRADOS++;
  } tratar {
    escreverLog("Falha ao executar função 'cadastrarNovoFornecedor'. [$excecao]");
  }        
}


def vincularFornecedorAoProcesso = { in_idProcesso, in_idFornecedor, in_fornecedor ->
  tentar {
    dadosParticipante = [
      processoAdministrativo:[
        entidade: [
          id: contextoExecucao.idEntidade
        ],
        id: pProcesso
      ],
      fornecedor: [id: in_idFornecedor],
      tipoParticipacao: "INDIVIDUAL",
      dhCredenciamento: Datas.hoje().formatar('yyyy-MM-dd hh:mm:dd'),
      representanteLegal: false,
      declaracaoMPE: in_fornecedor.isItSimpleCompany,
      situacaoDocumentacao: "NAO_ANALISADO",
      renunciouRecurso: true,
      observacao: "Importação automática via integração."
    ];      
    if(in_fornecedor.isItSimpleCompany){
      dadosParticipante['sedeMpe'] = in_fornecedor.isItRegionalCompany ? 'REGIONAL' : 'LOCAL';
    }    
    escreverLog("Cadastrando participante com os dados: $dadosParticipante");
    if(!DRY_RUN){
      Dados.compras.v1.processosAdministrativos.participantes.cria(conteudo: dadosParticipante);
    }
    TOTAL_PARTICIPANTES_CADASTRADOS++;
  } tratar {
    escreverLog("Falha ao executar função 'vincularFornecedorAoProcesso'. [$excecao]");
    TOTAL_ERROS++;
  }
}


def cadastrarFornecedoresSistema = { in_providers ->
  escreverLog("=================================\nIniciando cadastro de fornecedores\n=================================");  
  percorrer(in_providers){ fornecedor ->   
    escreverLog("Buscando fornecedor ${fornecedor.companyName} (${fornecedor.docNumber})");
    idFornecedor = Dados.compras.v1.pessoas.fornecedores.busca(criterio: "pessoa.cpfCnpj = '$fornecedor.docNumber'", primeiro: true).id?:0;
    if(idFornecedor == 0){      
      escreverLog("Fornecedor não encontrado, iniciando cadastro.");
      cadastrarNovoFornecedor(fornecedor.docNumber, fornecedor.companyName);
      idFornecedor = Dados.compras.v1.pessoas.fornecedores.busca(criterio: "pessoa.cpfCnpj = '$fornecedor.docNumber'", campos: "id, pessoa.nome", primeiro: true).id;
      escreverLog("Fornecedor cadastrado com o id $idFornecedor");
    } else {
      escreverLog("Fornecedor encontrado com id $idFornecedor");
    }      
  } 
}


def vincularParticipantesProcesso = { in_providers ->
  escreverLog("=================================\nIniciando cadastro de participantes\n=================================");  
  percorrer(in_providers){ fornecedor ->        
    escreverLog("Verificando se fornecedor de documento $fornecedor.docNumber está cadastrado no processo de ID $pProcesso");
    idFornecedor = Dados.compras.v1.pessoas.fornecedores.busca(criterio: "pessoa.cpfCnpj = '$fornecedor.docNumber'", campos: "id, pessoa.nome", primeiro: true).id;
    idParticipante = Dados.compras.v1.processosAdministrativos.participantes.busca(criterio: "fornecedor.pessoa.cpfCnpj = '$fornecedor.docNumber' and processoAdministrativo.id = ${pProcesso}", primeiro: true)?.id?:0;
    if(idParticipante == 0) {
      escreverLog("Participante não encontrado. Iniciando cadastro");
      vincularFornecedorAoProcesso(pProcesso, idFornecedor, fornecedor);  
      idParticipante = Dados.compras.v1.processosAdministrativos.participantes.busca(campos: "id, tipoParticipacaoType", criterio: "fornecedor.pessoa.cpfCnpj = '$fornecedor.docNumber' and processoAdministrativo.id = ${pProcesso}", primeiro: true)?.id?:0;
      escreverLog("Partipante cadastrado com o ID $idParticipante");
    } else {
      escreverLog("Participante encontrado com o ID $idParticipante");
    }
  } 
}


def getDadosPropostas = {
  escreverLog("Coletando dados das propostas do processo");  
  
  out_MapaPropostas = [:];  
  camposProposta = "id, processoAdministrativo.id, participante.id, item.id, quantidade, valorTotal, participanteClassificacao.id, participanteClassificacao.participante.id, "
  .concat("participanteClassificacao.classificacao, participanteClassificacao.situacao, item.numero, item.loteItem.id.processoAdministrativoLote.id, ")
  .concat("item.loteItem.id.processoAdministrativoLote.numeroLote, processoAdministrativo.formaJulgamento.tipoJulgamento, participante.id");  
  
  dadosProposta = Dados.compras.v1.processosAdministrativos.participantes.itens.busca(criterio: "processoAdministrativo.id = ${pProcesso}", campos: camposProposta);
  percorrer(dadosProposta){ proposta ->    
    chave = [idParticipante: proposta.participante.id, idItem: proposta.item.id.toString()]; 
    if(!out_MapaPropostas[chave]){
      out_MapaPropostas[chave] = proposta;
    }    
  }
  retornar out_MapaPropostas;  
}


def atualizarProposta = { in_dadosProposta ->
  tentar {
    escreverLog("Atualizando proposta com os dados: $dadosPropostaAtt");
    if(!DRY_RUN){
      Dados.compras.v1
      .processosAdministrativos.participantes.itens
      .atualizarProposta(parametros: [idProposta: in_dadosProposta.id], 
                         conteudo: in_dadosProposta);
    }    
  } tratar {
    escreverLog("Falha ao executar função 'atualizarProposta'. [$excecao]");
    TOTAL_ERROS++;
  }
}


def atualizarSituacaoItemLote = { dadosProposta, tipoJulgamento, possuiLote, nIdLote ->
  
  idParticipante = dadosProposta.participante.id
  idProposta = dadosProposta.id
  
  /*if(possuiLote.isEmpty()){
filtroClassificacoes = "participante.id = $idParticipante and itemPropostaParticipante.id = $idProposta"
dadosSituacao = [situacao: dadosProposta.classificacao.situacao]    
}else{
if(tipoJulgamento == 'ITEM'){
filtroClassificacoes = "participante.id = $idParticipante and itemPropostaParticipante.id = $idProposta"
}else if(tipoJulgamento != 'GLOBAL'){
filtroClassificacoes = "participante.id = $idParticipante and lote.numeroLote = ${nIdLote.toInteger()}"
}else{
filtroClassificacoes = "participante.id = $idParticipante"
}
dadosSituacao = [situacao: dadosProposta.classificacao.situacao, colocacao: dadosProposta.classificacao.colocacao]
}*/
  
  filtroClassificacoes = "participante.id = $idParticipante and itemPropostaParticipante.id = $idProposta"
  dadosSituacao = [situacao: dadosProposta.classificacao.situacao, colocacao: dadosProposta.classificacao.colocacao]
  
  escreverLog("Atualizando ranking de propostas.");
  
  idClassificacaoProposta = null
  dadosClassificacoes = Dados.compras.v1.processosAdministrativos.participantes.classificacoes.itens.busca(criterio: filtroClassificacoes, campos: "id").each{ itemClassificacoes ->
    idClassificacaoProposta = itemClassificacoes.id
    escreverLog("ID da Classificação: $idClassificacaoProposta");
  }   
  
  tentar {
    escreverLog("Atualizando situação da proposta do item/lote com os dados: $dadosPropostaAtt");
    if(idClassificacaoProposta){
      Dados.compras.v1.processosAdministrativos.participantes.classificacoes.atualizaPatch(parametros: ["id": idClassificacaoProposta], conteudo: dadosSituacao) // Atualiza a situacao (pelo outro método esse campo não é registrado)
      escreverLog("Ranking atualizado.");
    }
  } tratar {
    escreverLog("Falha ao executar função 'atualizaPatch'. [$excecao]");
    TOTAL_ERROS++;
  }
  
  if(!possuiLote.isEmpty()){
    fonteClassificacoes = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
    filtroClassificacoes = "participante.id = $idParticipante and lote.numeroLote = $nIdLote"
    dadosSituacao = [situacao: dadosProposta.classificacao.situacao, colocacao: dadosProposta.classificacao.colocacao]
    
    escreverLog("Atualizando situação de lotes!");
    // Busca o ID Gerado da Classificação da Proposta do item/Lote
    idClassificacaoProposta = null
    //dadosClassificacoesItens = classificacaoPropostaItem.busca(criterio: filtroClassificacoes,campos: "id").each{ itemClassificacoes ->
    dadosClassificacoes = fonteClassificacoes.busca(criterio: filtroClassificacoes, campos: "id").each{ itemClassificacoes ->
      idClassificacaoProposta = itemClassificacoes.id
      escreverLog("ID da Classificação Lote: $idClassificacaoProposta");
    }   
    // Atualiza a situação da proposta do item/lote
    escreverLog("Atualizando a situação do lote $idClassificacaoProposta: ${JSON.escrever(dadosSituacao)}");
    
    if(idClassificacaoProposta){
      Dados.compras.v1.processosAdministrativos.participantes.classificacoes.atualizaPatch(parametros: ["id": idClassificacaoProposta], conteudo: dadosSituacao) // Atualiza a situacao (pelo outro método esse campo não é registrado)
    }
    escreverLog("Ranking Lote atualizado!");
  }
}


def getEspecificacaoMaterial = { in_idEspecificacao ->
  out_especificacao = "";
  tentar {
    out_especificacao = Dados.compras.v1
    .materiais.especificacoes
    .busca(criterio: "id = $in_idEspecificacao", 
           campos: "descricaoCompleta",
           primeiro: true)
    .descricaoCompleta?:"";
  } tratar {
    escreverLog("Falha ao executar função 'getEspecificacaoMaterial'. [$excecao]");
    TOTAL_ERROS++;    
  }
  retornar out_especificacao;
}


def getListaItensProcesso = {
  out_listaItensProcesso = [];  
  tentar {
    dadosItens = Dados.compras.v1
    .processosAdministrativos.itens
    .busca(criterio: "configuracao.processoAdministrativo.id = ${pProcesso}",
           campos: "id, numero, quantidade, material(descricao), materialEspecificacao(id, descricao, descricaoCompleta), loteItem(id(processoAdministrativoLote(numeroLote)))");    
    percorrer (dadosItens) { itemProcesso ->
      descricaoMaterialSaneada = Caracteres.maiusculo(
        itemProcesso.materialEspecificacao.descricaoCompleta
        .expressao(~/\d+ \- /)
        .substituirPor("")
        .substituir("\n", "")
        .substituir("\r", "")
      );
      out_listaItensProcesso << [
        id: itemProcesso.id,
        numero: itemProcesso.numero,
        numeroLote: itemProcesso.loteItem?.id?.processoAdministrativoLote?.numeroLote,
        idEspecificacao: itemProcesso.materialEspecificacao.id,
        qtd: itemProcesso.quantidade.toString()
      ];     
    }    
  } tratar {
    escreverLog("Falha ao executar função 'getListaItensProcesso'. [$excecao]");
    TOTAL_ERROS++;    
  }
  retornar out_listaItensProcesso;
}


def atualizarPropostasParticipantes = { in_propostas, in_lotesItens ->
  escreverLog("=================================\nIniciando atualização de propostas\n=================================");
  def tipoJulgamento = getTipoJulgamento();
  def possuiLote = getPossuiLote();
  def dadosPropostas = getDadosPropostas();
  def listaItensProc = getListaItensProcesso();
  def especificacoesMaterial = [:];

  // Indexa os itens do edital Licitar pelo id: o itemNumber reinicia a cada lote, o sequentialNumber é único no processo
  def itensEditalLicitar = [:];
  percorrer(in_lotesItens ?: []){ lote ->
    percorrer(lote.items ?: []){ itemLote ->
      itensEditalLicitar[itemLote.id.toString()] = [
        sequentialNumber: itemLote.sequentialNumber,
        lotNumber: lote.lotNumber,
        itemNumber: itemLote.itemNumber,
        description: itemLote.itemDescription
      ];
    }
  }

  percorrer(in_propostas){ propostas ->    
    percorrer(propostas.proposalItems){ item ->
      escreverLog("Processando registro proposta licitar: [Participante: $propostas.docNumber, Lote: $propostas.lotNumber, Item: $item.itemNumber]");
      /* 
itemBethaId = 0;      
if(IS_PROCESSO_INTEGRACAO){
itemBethaId = Integer.valueOf(item.externalItemId);
} else {     
percorrer(listaItensProc){ itemProc ->
if(itemProc.qtd == item.quantity.toString() && getEspecificacaoMaterial(itemProc.idEspecificacao) == item.description){
itemBethaId = itemProc.id;
parar();
}    
}  
}    */
      
      // Item do edital Licitar (proposalItems.id == lotsItems.items.id)
      itemEdital = itensEditalLicitar[item.id.toString()];

      itemBethaId = 0;
      // Primeira tentativa: externalItemId
      if(item.externalItemId){
        itemBethaId = Integer.valueOf(item.externalItemId);

        // Verifica se o ID ainda pertence a um item do processo atual
        itemEncontrado = listaItensProc.find { itemProc ->
          itemProc.id == itemBethaId
        };

        if(!itemEncontrado){
          itemBethaId = 0;
        }
      }

      // Segunda tentativa: sequentialNumber da Licitar (numeração única no processo) == numero do item na Betha
      if(itemBethaId == 0 && itemEdital?.sequentialNumber){
        percorrer(listaItensProc){ itemProc ->
          if(itemProc.numero.toString() == itemEdital.sequentialNumber.toString() &&
             (itemProc.numeroLote == null || itemProc.numeroLote.toString() == propostas.lotNumber.toString())){

            itemBethaId = itemProc.id;
            parar();
          }
        }
      }

      // Terceira tentativa: lote + itemNumber (para itens numerados por lote na Betha)
      if(itemBethaId == 0){
        percorrer(listaItensProc){ itemProc ->
          if(itemProc.numero.toString() == item.itemNumber.toString() &&
             itemProc.numeroLote?.toString() == propostas.lotNumber.toString()){

            itemBethaId = itemProc.id;
            parar();
          }
        }
      }

      // Quarta tentativa: quantidade + descrição do edital (a descrição da proposta é digitada pelo fornecedor)
      if(itemBethaId == 0){
        descricaoItem = itemEdital?.description ?: item.description;
        percorrer(listaItensProc){ itemProc ->
          if(!especificacoesMaterial.containsKey(itemProc.idEspecificacao)){
            especificacoesMaterial[itemProc.idEspecificacao] = getEspecificacaoMaterial(itemProc.idEspecificacao);
          }
          if(itemProc.qtd == item.quantity.toString() &&
             especificacoesMaterial[itemProc.idEspecificacao] == descricaoItem){

            itemBethaId = itemProc.id;
            parar();
          }
        }
      }

      if(itemBethaId != 0 && itemEdital && itemEdital.lotNumber.toString() != propostas.lotNumber.toString()){
        escreverLog("Atenção: item Licitar id ${item.id} pertence ao lote ${itemEdital.lotNumber} no edital, mas a proposta informa lote ${propostas.lotNumber}.");
      }
      if(itemBethaId.toString() == "0"){
        escreverLogEImprimir("Não foi possível encontrar o item equivalente na Betha Sistemas para: Licitar, lote ${propostas.lotNumber}, item ${item.itemNumber}. A proposta deverá ser cadastrada manualmente.");
        continuar();
      }
      
      propostaAtual = dadosPropostas[[idParticipante: getIdParticipante(propostas.docNumber), idItem: itemBethaId.toString()]];
      if(propostaAtual){
        
        nIdLote = propostaAtual.item.loteItem.id.processoAdministrativoLote.numeroLote
        situacao = propostas.statusFinalClassification != null ? (propostas.statusFinalClassification.equals("winner") ? "VENCEU" : 
                                                                  propostas.statusFinalClassification.equals("winner_unclassified") ? "DESCLASSIFICADO" : 
                                                                  propostas.statusFinalClassification.equals("winner_disabled") ? "INABILITADO" : "PERDEU") : "INABILITADO"
        
        dadosPropostaAtt = [
          id: propostaAtual.id,
          processoAdministrativo: [id: pProcesso],
          participante: [id: propostaAtual.participante.id],
          item: [id: propostaAtual.item.id],
          quantidade: propostaAtual.quantidade,
          valorUnitarioPercentual: item.finalValue,
          valorTotal: (item.finalValue * propostaAtual.quantidade),
          marca: (item.mark?:"Não informado").esquerda(20),
          classificacao: [
            id: propostaAtual.participanteClassificacao.id,
            processoAdministrativo: [id: pProcesso],
            participante: [id: propostaAtual.participante.id],
            itemPropostaParticipante: [id: propostaAtual.id],
            colocacao: propostas.providerRanking != null ? (Integer.valueOf(propostas.providerRanking.toString())) : situacao.equals("PERDEU") ? "2" : "0",
            situacao: situacao
          ],
        ];     
        
        atualizarProposta(dadosPropostaAtt);
        
        atualizarSituacaoItemLote(dadosPropostaAtt, tipoJulgamento, possuiLote, nIdLote);
        
        chaveLoteForn = [idParticipante: getIdParticipante(propostas.docNumber), idItem: itemBethaId.toString()]; 
        
        dadosPropostas.remove(chaveLoteForn)
        
        TOTAL_PROPOSTAS_ATUALIZADAS++;         
      }
    }
  }
  
  //ADICIONANDO SITUAÇÃO DE NÃO COTOU
  if(!dadosPropostas.isEmpty()){
    imprimir 'ENVIANDO SITUAÇÃO NÃO COTOU'
    
    dadosPropostas.each{ chave, valor ->
      
      nIdLote = valor.item.loteItem.id.processoAdministrativoLote.numeroLote
      
      dadosPropostaAtt = [
        id: valor.id,
        processoAdministrativo: [id: pProcesso],
        participante: [id: valor.participante.id],
        item: [id: valor.item.id],
        quantidade: valor.quantidade,
        valorUnitarioPercentual: 0.0,
        valorTotal: 0.0,
        marca: "",
        classificacao: [
          id: valor.participanteClassificacao.id,
          processoAdministrativo: [id: pProcesso],
          participante: [id: valor.participante.id],
          itemPropostaParticipante: [id: valor.id],
          colocacao: "0",
          situacao: "NAO_COTOU"
        ],
      ];  
      
      atualizarProposta(dadosPropostaAtt);
      
      atualizarSituacaoItemLote(dadosPropostaAtt, tipoJulgamento, possuiLote, nIdLote);
      
      TOTAL_PROPOSTAS_ATUALIZADAS++;  
    }
  }
}


def isProcessoValidoImportacao = { in_idProcesso, in_processoLicitar -> 
  procAdm = getDadosProcesso(pProcesso);
  out_isProcessoValido = true;
  
  isNumeroProcessoEquivalente = "${procAdm.numeroProcesso}/${procAdm.dataProcesso.ano()}" == in_processoLicitar.data.processNumber;
  if(VALIDAR_NUMERO_PROCESSO && !isNumeroProcessoEquivalente){
    out_isProcessoValido = false; 
    escreverLogEImprimir("O processo retornado da Licitar não possui o mesmo número do processo selecionado no parâmetro de execução. (Licitar: ${in_processoLicitar.data.processNumber}, Betha: ${procAdm.numeroProcesso}/${procAdm.dataProcesso.ano()})");    
  }
  
  isNumeroLicitacaoEquivalente = "${procAdm.formaContratacao.numeroSequencial}/${procAdm.formaContratacao.anoSequencial}" == in_processoLicitar.data.purcharseNumber;
  if(VALIDAR_NUMERO_LICITACAO && !isNumeroLicitacaoEquivalente){
    out_isProcessoValido = false; 
    escreverLogEImprimir("O processo retornado da Licitar não possui o mesmo número de licitação do selecionado no parâmetro de execução. (Licitar: ${in_processoLicitar.data.purcharseNumber}, Betha: ${procAdm.formaContratacao.numeroSequencial}/${procAdm.formaContratacao.anoSequencial})");    
  }
  
  possuiSessaoJulgamento = (Dados.compras.v1.processosAdministrativos.sessoesJulgamento.busca(criterio: "processoAdministrativo.id = $pProcesso", primeiro:true)?.id?:0) != 0; 
  if(VALIDAR_SESSAO_JULGAMENTO && !possuiSessaoJulgamento){
    out_isProcessoValido = false; 
    escreverLogEImprimir("O processo selecionado não possui sessão de julgamento cadastrada.");
  }
  
  retornar out_isProcessoValido;
}


def iniciarImportacao = {
  dadosProcessoLicitar = pProcessoLicitar 
  ? getDadosProcessoLicitarById(pProcessoLicitar)
  : getDadosProcessoLicitarByExternalId(pProcesso);
  
  escreverLogEImprimir("dadosProcessoLicitar: ${dadosProcessoLicitar}")
  
  imprimir 'dadosProcessoLicitar: ' + dadosProcessoLicitar
  
  //suspender 'teste'
  
  if(!dadosProcessoLicitar?.data?:nulo){
    suspender("Não foi possível encontrar o processo equivalente no sistema da Licitar Digital. Verificar valor parâmetro 'Id Processo Licitar'");
  }
  
  IS_PROCESSO_INTEGRACAO = dadosProcessoLicitar.data.externalId != null;
  
  numProcesso = dadosProcessoLicitar.data.processNumber.split("/")
  numLicitacao = dadosProcessoLicitar.data.purcharseNumber.split("/")
  
  dadosProcessoLicitar.data.processNumber = numProcesso[0].toInteger() + "/" + numProcesso[1]
  dadosProcessoLicitar.data.purcharseNumber = numLicitacao[0].toInteger() + "/" + numLicitacao[1]
  
  if(isProcessoValidoImportacao(pProcesso, dadosProcessoLicitar)){
    cadastrarFornecedoresSistema(dadosProcessoLicitar.data.providers ?: dadosProcessoLicitar.data.suppliers);  
    vincularParticipantesProcesso(dadosProcessoLicitar.data.providers ?: dadosProcessoLicitar.data.suppliers); 
    atualizarPropostasParticipantes(dadosProcessoLicitar.data.proposals, dadosProcessoLicitar.data.lotsItems);
  } else {
    escreverLogEImprimir("O processo informado não é válido portando não será importado.");  
  }  
}


/*********************************************************************************************************************************
CHAMADA PRINCIPAL
/********************************************************************************************************************************/
def validarEnvironment = {
  camposObrigatorios = [
    UNIT_ID: "LICITAR_UNIT_ID",
    API_KEY: "LICITAR_API_KEY",
    API_SECRET: "LICITAR_API_SECRET"
  ];
  camposNulos = [];
  camposObrigatorios.each{ chave, nomeVariavel ->
    if(!ENVIRONMENT."${chave}"){
      camposNulos << nomeVariavel;
    }
  }
  if(!camposNulos.isEmpty()){
    suspender("As seguintes variáveis de sistema não estão configuradas para este ambiente (${UTILIZAR_AMBIENTE_PRODUCAO ? 'PROD' : 'TEST'}): ${camposNulos.join(', ')}. Verifique o cadastro de variáveis do sistema para esta entidade antes de executar a integração.");
  }
}


def iniciar = {
  escreverLogInicioExecucao();
  ENVIRONMENT = ENVS."${UTILIZAR_AMBIENTE_PRODUCAO ? "PROD" : "TEST"}";
  validarEnvironment();
  escreverLog("ENVIRONMENT.UNIT_ID = ${ENVIRONMENT.UNIT_ID}");
  escreverLog("ENVIRONMENT.API_KEY = ${ENVIRONMENT.API_KEY ? 'preenchida' : 'NULA'}");
  escreverLog("ENVIRONMENT.API_SECRET = ${ENVIRONMENT.API_SECRET ? 'preenchida' : 'NULA'}");
  
  if(pAcao.equals("EXPORTAR")){
    iniciarExportacao();
  }
  
  if(pAcao.equals("IMPORTAR")){
    iniciarImportacao();
  }
  
  Resultado.arquivo(ARQUIVO_LOG);  
  escreverLogResultado();
}

iniciar()