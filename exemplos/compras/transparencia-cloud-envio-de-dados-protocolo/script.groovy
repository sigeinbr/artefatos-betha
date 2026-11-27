contextoExecucao.infoRequisicao.cabecalhos['ambiente'] = 'prod' // Padrao dev, alterar para test ou prod

/****************  PARAMETROS *****************/
idLote = parametros.idLote.valor;  // caracter obrigatorio
tipoDado = parametros.tipoDado.valor;  // caracter obrigatorio
/**********************************************/

tiposRegistros = ['PROCESSO_LICITATORIO', 'FORNECEDOR', 'CONTRATO', 'COMPRA_DIRETA','CONTRATO_FISCAIS','ATA_REGISTRO_PRECO'];

if(contextoExecucao.isExecucaoAgendada() || tiposRegistros.indexOf(tipoDado) < 0) {
  Dados.compras.v1.transparencia.cloud.enviarDados();
  return;
}

service = importar('transparencia.cloud.service');
cargaInicial = false;

/* ######## [INICIO] FONTES UTILIZADAS ########*/
fonteConfig = Dados.compras.v1.transparencia.cloud.configuracao; //configuração de envio
fonteDadosEnvio = Dados.compras.v1.transparencia.cloud.dadosEnvio;
fonteLotes = Dados.compras.v1.transparencia.cloud.lotes;
/* ######## [FIM] FONTES UTILIZADAS ########*/

fonteLotes.atualiza(conteudo: ["situacaoEnvio": "ENVIANDO_REGISTROS", "protocoloScript": Execucao.atual.protocolo] , parametros: ["idLote": idLote]);

// TIPOS DE DADOS
TIPOS_DADOS = [
  //alterado
  'PROCESSO_LICITATORIO' : ['componente' : importar('transparencia.cloud.processoslicitatoriosprotocolo'), 'api' : 'processoslicitatorios', 'qtdRegistrosPorPost': 1],
  'FORNECEDOR' : ['componente' : importar('transparencia.cloud.fornecedor'), 'api' : 'fornecedores', 'qtdRegistrosPorPost': 2],
  //alterado 'CONTRATO' : ['componente' : importar('transparencia.cloud.contrato.rj'), 'api' : 'contratos', 'qtdRegistrosPorPost': 1],
  'CONTRATO' : ['componente' : importar('transparencia.cloud.contrato'), 'api' : 'contratos', 'qtdRegistrosPorPost': 1],
  'COMPRA_DIRETA' : ['componente' : importar('transparencia.cloud.comprasdireta'), 'api' : 'comprasdiretas', 'qtdRegistrosPorPost': 1],
  'CONTRATO_FISCAIS' : ['componente' : importar('transparencia.cloud.fiscaiscontratos'), 'api' : 'fiscaisContratos', 'qtdRegistrosPorPost': 1],
  'ATA_REGISTRO_PRECO': ['componente' : importar('transparencia.cloud.atasregistroprecos'), 'api' : 'atasRegistroPreco', 'qtdRegistrosPorPost': 1]
];

tipoSelecionado = TIPOS_DADOS[tipoDado];

if (tipoSelecionado == null) {
  suspender("O tipo de dado informado $tipoDado não possui componente de geração de dados criado. Você deve criá-lo e definir seu identificador na constante TIPO_DADOS.");
}

api = tipoSelecionado['api'];
token = null;
paramComponente = [:];

/*  Novo Token */
fonteConfiguracaoTokensIntegracoes = Dados.compras.v1.configuracaoTokensIntegracoes;
filtroConfiguracaoTokensIntegracoes = "entidade.id = ${contextoExecucao.idEntidade} and sistema = 56"
dadosConfiguracaoTokensIntegracoes = fonteConfiguracaoTokensIntegracoes.busca(criterio: filtroConfiguracaoTokensIntegracoes,campos: "sistema, natureza, chaveAcesso",parametros:["natureza":'DADOS_TRANSPARENCIA_APLICACAO'])
percorrer (dadosConfiguracaoTokensIntegracoes) { itemConfiguracaoTokensIntegracoes ->
   token = itemConfiguracaoTokensIntegracoes.chaveAcesso 
}

/* ######### [INICIO] Consulta configuração do envio da entidade */
configFiltro = "integracaoTranspType = 'TRANSP_CLOUD' and entidade.id = ${contextoExecucao.idEntidade}";
configCampos = "id, token, cargaInicial, configuracaoPadraoTransp(email, enviaProcessoEditalPublicado, enviaCompraDiretaEditalPublicado)";
config = fonteConfig.busca(criterio: configFiltro, campos: configCampos, primeiro: true)

email = config['configuracaoPadraoTransp']['email'];
if(!token){
	token = config['token'];
}

if (config == null) {
  suspender("Não foi encontrada a configuração para envio ao Portal da Transparência Cloud. Faça a configuração e tente novamente.");
}

contextoExecucao.infoRequisicao.cabecalhos['token_envio'] = token ?: config['token'];
contextoExecucao.infoRequisicao.cabecalhos['email'] = config['configuracaoPadraoTransp']['email'];

paramComponente['enviaProcEditalPublicado'] = config.configuracaoPadraoTransp.enviaProcessoEditalPublicado;
paramComponente['enviaCompraDiretaEditalPublicado'] = config.configuracaoPadraoTransp.enviaCompraDiretaEditalPublicado;
/* ######### [FIM] Consulta configuração do envio da entidade */


/* ######## [INICIO] CONSULTA LOTES ######## */
dadosEnviar = ['INSERCAO' : [], 'EXCLUSAO' : [] ];

filtroDadosEnvio = "lote.situacao = 'ENVIANDO_REGISTROS' and lote.id = ${idLote}"
camposDadosEnvio = "id, acaoDado, uuidTransparencia, situacao, idDado";
paramDadosEnvio = ["limit": 999];

dadosEnvioBusca = fonteDadosEnvio.busca(criterio: filtroDadosEnvio,campos: camposDadosEnvio, parametros: paramDadosEnvio)

for (item in dadosEnvioBusca) {
  dadosEnviar[item.acaoDado] << item;
}

dadosInserir = dadosEnviar['INSERCAO'];
dadosExcluir = dadosEnviar['EXCLUSAO'];

imprimir "IDs lotes para montar json >> $dadosInserir"
imprimir "IDs lotes para excluir json >> $dadosExcluir"

paramComponente['registros'] = dadosInserir;
/* ######## [FIM] CONSULTA LOTES ######## */

inicioRequisicao = service.iniciar(api, token, email);

if (!inicioRequisicao.sucesso()) {
  msgErro = 'Erro ao abrir requisição com o transparência cloud';

  atualizacaoLote = [
    "situacaoEnvio": 'ERRO_ENVIO',
    "erro" : String.valueOf("${msgErro} | Código: ${inicioRequisicao.codigo()} | Body: ${inicioRequisicao.conteudo()}")
  ];

  fonteLotes.atualiza(conteudo: atualizacaoLote, parametros: ["idLote": idLote])
  suspender(msgErro)
}

respostaInicio = inicioRequisicao.json();
contextoExecucao.infoRequisicao.cabecalhos['idIteracao'] = respostaInicio['id'];
idIteracao = respostaInicio['id'];

fonteLotes.atualiza(conteudo: ["idIteracao": idIteracao] , parametros: ["idLote": idLote]);

if (dadosInserir.isEmpty() && dadosExcluir.isEmpty()) {
  finalizar = service.finalizar(api, token, idIteracao);
  if (finalizar.sucesso()) {
    suspender("Não foram encontrados registros para enviar ao transparência cloud, foi enviada uma carga vazia para atualizar a data do último envio");
  } else {

    mensagem = 'Erro ao finalizar requisição com o transparência cloud';

    atualizacaoLote = [
      "situacaoEnvio": 'ERRO_ENVIO',
      "erro" : String.valueOf("${mensagem} | Código: ${finalizar.codigo()} | Body: ${finalizar.conteudo()}")
    ];

    fonteLotes.atualiza(conteudo: atualizacaoLote, parametros: ["idLote": idLote]);
    suspender(mensagem);
  }
}

if (!dadosInserir.isEmpty()) {
  jsonRetorno = tipoSelecionado.componente.gerarDados(paramComponente);
  qtdRegistrosPorPost = tipoSelecionado['qtdRegistrosPorPost'];
  listaJsonEnviarParticionada = jsonRetorno.collate(qtdRegistrosPorPost)

  listaJsonEnviarParticionada.each{itens ->
    idsEnvio = [:];

    jsonEnvio = itens.collect{ it ->
      _dado = it.remove('_dado');

      if (!_dado) {
        suspender("É obrigatório inserir um atributo com o nome '_dado' no json gerado.");
      }

      envio = ['iteracao' : ['id' : idIteracao], 'conteudo' : it];
      idsEnvio.put(_dado.id, JSON.escrever(envio));
      return envio;
    }

    // atualizar registro json
    //fonteDadosEnvio.atualizaEmLote(conteudo: ['jsonEnviado' : idsEnvio]);

    retornoEnvio = service.enviar(api, token, JSON.escrever(jsonEnvio));
    msgErro = "Erro ao enviar registro para a iteração ${idIteracao}."

    if (!retornoEnvio.sucesso()){
      atualizacaoLote = [
        "situacaoEnvio": 'ERRO_ENVIO',
        "erro" : String.valueOf("${msgErro} | Código: ${retornoEnvio.codigo()} | Body: ${retornoEnvio.conteudo()}")
      ];
      fonteLotes.atualiza(conteudo: atualizacaoLote, parametros: ["idLote": idLote]);

      exclusao = service.excluir(api, token, idIteracao);

      suspender("Cancelado envio do lote.. Motivo: ${msgErro} . Código de erro Transparência: ${retornoEnvio.codigo()}");
    }
  }
}

dadosExclusao = dadosExcluir.collect{ it -> ["iteracao": ["id" : idIteracao], "conteudo" : ["uuid" : it.uuidTransparencia] ]}

if (!dadosExclusao.isEmpty()) {
  retornoEnvio = service.enviarExclusao(api, token, JSON.escrever(dadosExclusao));
  msgErro = "Erro ao enviar registro de exclusão para a iteração ${idIteracao}."

  if (!retornoEnvio.sucesso()){
    atualizacaoLote = [
      "situacaoEnvio": 'ERRO_ENVIO',
      "erro" : String.valueOf("${msgErro} | Código: ${retornoEnvio.codigo()} | Body: ${retornoEnvio.conteudo()}")
    ];
    fonteLotes.atualiza(conteudo: atualizacaoLote, parametros: ["idLote": idLote]);

    exclusao = service.excluir(api, token, idIteracao);

    suspender("Cancelado envio do lote.. Motivo: ${msgErro} . Código de erro Transparência: ${retornoEnvio.codigo()}");
  }
}


retornoFinalizar = service.finalizar(api, token, idIteracao);
situacaoEnvioLote = retornoFinalizar.sucesso()? 'ENVIADO' : 'ERRO_ENVIO';

fonteLotes.atualiza(conteudo: ["situacaoEnvio": situacaoEnvioLote, "protocoloScript": Execucao.atual.protocolo] , parametros: ["idLote":idLote]);