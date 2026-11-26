//Parametros
//nome:idLote, tipo:caracter, descrição:Id do lote (Preenchido automaticamente), dica preenchimento:Campo preenchido automaticamente pelo sistema.
//nome:tipoDado, tipo:caracter, descrição:Tipo de dado (Preenchido automaticamente), dica preenchimento:Campo preenchido automaticamente pelo sistema.

contextoExecucao.infoRequisicao.cabecalhos['ambiente'] = 'prod' // Padrao dev, alterar para test ou prod 

// Natureza - Envio de dados ao Cloud Transparencia
/****************  PARAMETROS *****************/
idLote = parametros.idLote.valor;  // caracter obrigatorio
tipoDado = parametros.tipoDado.valor;  // caracter obrigatorio
/**********************************************/

tiposRegistros = ['BEM'];

if(contextoExecucao.isExecucaoAgendada() || tiposRegistros.indexOf(tipoDado) < 0) {
  Dados.patrimonio.v1.transparencia.cloud.enviarDados(conteudo:[]);
  return;
}

service = importar('transparencia.cloud.service');


/* ######## [INICIO] FONTES UTILIZADAS ########*/
fonteConfig = Dados.patrimonio.v1.transparencia.cloud.configuracao; //configuração de envio
fonteDadosEnvio = Dados.patrimonio.v1.transparencia.cloud.dadosEnvio;
fonteLotes = Dados.patrimonio.v1.transparencia.cloud.lotes;
/* ######## [FIM] FONTES UTILIZADAS ########*/

fonteLotes.atualiza(conteudo: ["situacaoEnvio": "ENVIANDO_REGISTROS", "protocoloScript": Execucao.atual.protocolo] , parametros: ["idLote": idLote]);

// TIPOS DE DADOS
TIPOS_DADOS = [
  'BEM' : ['componente' : importar('transparencia.cloud.bem'), 'api' : 'patrimonios', 'qtdRegistrosPorPost': 1],
];

tipoSelecionado = TIPOS_DADOS[tipoDado];

if (tipoSelecionado == null) {
  suspender("O tipo de dado informado $tipoDado não possui componente de geração de dados criado. Você deve criá-lo e definir seu identificador na constante TIPO_DADOS.");
}

api = tipoSelecionado['api'];
token = null;
paramComponente = [:];

/*  Novo Token */
fonteConfiguracaoTokensIntegracoes = Dados.patrimonio.v1.configuracaoTokensIntegracoes;
filtroConfiguracaoTokensIntegracoes =  "entidade.id = ${contextoExecucao.idEntidade} and sistema = 32"
dadosConfiguracaoTokensIntegracoes = fonteConfiguracaoTokensIntegracoes.busca(criterio: filtroConfiguracaoTokensIntegracoes,campos: "sistema, natureza, chaveAcesso",parametros:["natureza":'DADOS_TRANSPARENCIA_APLICACAO'])
percorrer (dadosConfiguracaoTokensIntegracoes) { itemConfiguracaoTokensIntegracoes ->
		  token = itemConfiguracaoTokensIntegracoes.chaveAcesso 
}


/* ######### [INICIO] Consulta configuração do envio da entidade */
configFiltro = "integracaoTranspType = 'TRANSP_CLOUD' and entidade.id = ${contextoExecucao.idEntidade}";
configCampos = "id, token, cargaInicial, configuracaoPadraoTransp(gerarValorBem, gerarValorSuperior, emailRetorno)";
config = fonteConfig.busca(criterio: configFiltro, campos: configCampos, primeiro: true)

email = config['configuracaoPadraoTransp']['emailRetorno'];
if(!token){
	token = config['token'];
}
if (config == null) {
  suspender("Não foi encontrada a configuração para envio ao Portal da Transparência Cloud. Faça a configuração e tente novamente.");
}
cargaInicial = config.cargaInicial;
paramComponente['cargaInicial'] = cargaInicial;
paramComponente['gerarValorBem'] = config.configuracaoPadraoTransp.gerarValorBem;
paramComponente['gerarValorSuperior'] = config.configuracaoPadraoTransp.gerarValorSuperior;
paramComponente['token'] = token;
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

paramComponente['registros'] = dadosEnviar['INSERCAO']
/* ######## [FIM] CONSULTA LOTES ######## */

jsonRetorno = tipoSelecionado.componente.gerarDados(paramComponente);  

if (!jsonRetorno) {
  suspender("Não foram encontrados registros para enviar ao transparência cloud");
}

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
  fonteDadosEnvio.atualizaEmLote(conteudo: ['jsonEnviado' : idsEnvio]);
  
  retornoEnvio = service.enviar(api, token, jsonEnvio);  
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

retornoFinalizar = service.finalizar(api, token, idIteracao);
situacaoEnvioLote = retornoFinalizar.sucesso()? 'ENVIADO' : 'ERRO_ENVIO';

fonteLotes.atualiza(conteudo: ["situacaoEnvio": situacaoEnvioLote, "protocoloScript": Execucao.atual.protocolo, "idIteracao": idIteracao] , parametros: ["idLote":idLote]);
