//Parametros
//nome:idLote, tipo:caracter, descrição:Id do lote (Preenchido automaticamente), dica preenchimento:Campo preenchido automaticamente pelo sistema.
//nome:tipoDado, tipo:caracter, descrição:Tipo de dado (Preenchido automaticamente), dica preenchimento:Campo preenchido automaticamente pelo sistema.


contextoExecucao.infoRequisicao.cabecalhos['ambiente'] = 'prod' // Padrao dev, alterar para test ou prod


// Natureza - Envio de dados ao Cloud Transparencia
/****************  PARAMETROS *****************/
idLote = parametros.idLote.valor;  // caracter obrigatorio
tipoDado = parametros.tipoDado.valor;  // caracter obrigatorio
/**********************************************/

tiposRegistros = ['MOVIMENTACAO_ALMOXARIFADO'];

if(contextoExecucao.isExecucaoAgendada() || tiposRegistros.indexOf(tipoDado) < 0) {
    Dados.almoxarifado.v1.transparencia.cloud.enviarDados(conteudo:[]);
    return;
}

service = importar('transparencia.cloud.service');

/* ######## [INICIO] FONTES UTILIZADAS ########*/
fonteConfig = Dados.almoxarifado.v1.transparencia.cloud.configuracao; //configuração de envio
fonteDadosEnvio = Dados.almoxarifado.v1.transparencia.cloud.dadosEnvio;
fonteLotes = Dados.almoxarifado.v1.transparencia.cloud.lotes;
/* ######## [FIM] FONTES UTILIZADAS ########*/

fonteLotes.atualiza(conteudo: ["situacaoEnvio": "ENVIANDO_REGISTROS", "protocoloScript": Execucao.atual.protocolo] , parametros: ["idLote": idLote]);

// TIPOS DE DADOS
TIPOS_DADOS = [
        'MOVIMENTACAO_ALMOXARIFADO' : ['componente' : importar('transparencia.cloud.movimentacao_organograma'), 'api' : 'almoxarifados', 'qtdRegistrosPorPost': 50],
];

tipoSelecionado = TIPOS_DADOS[tipoDado];

if (tipoSelecionado == null) {
    suspender("O tipo de dado informado $tipoDado não possui componente de geração de dados criado. Você deve criá-lo e definir seu identificador na constante TIPO_DADOS.");
}

api = tipoSelecionado['api'];
token = null;
paramComponente = [:];


/*  Novo Token */
fonteConfiguracaoTokensIntegracoes = Dados.almoxarifado.v1.configuracaoTokensIntegracoes;
filtroConfiguracaoTokensIntegracoes =  "entidade.id = ${contextoExecucao.idEntidade} and sistema = 40"
dadosConfiguracaoTokensIntegracoes = fonteConfiguracaoTokensIntegracoes.busca(criterio: filtroConfiguracaoTokensIntegracoes,campos: "sistema, natureza, chaveAcesso",parametros:["natureza":'DADOS_TRANSPARENCIA_APLICACAO'])
percorrer (dadosConfiguracaoTokensIntegracoes) { itemConfiguracaoTokensIntegracoes ->
		  token = itemConfiguracaoTokensIntegracoes.chaveAcesso 
}


/* ######### [INICIO] Consulta configuração do envio da entidade */
configFiltro = "integracaoTranspType = 'TRANSP_CLOUD' and entidade.id = ${contextoExecucao.idEntidade}";
configCampos = "id, token, cargaInicial, configuracaoPadraoTransp(id, emailRetorno)";
config = fonteConfig.busca(criterio: configFiltro, campos: configCampos, primeiro: true);

if (config == null) {
    suspender("Não foi encontrada a configuração para envio ao Portal da Transparência Cloud. Faça a configuração e tente novamente.");
}

email = config['configuracaoPadraoTransp']['emailRetorno'];
if(!token){
	token = config['token'];
}


idConfiguracao = config.configuracaoPadraoTransp.id;
cargaInicial = config.cargaInicial;
paramComponente['cargaInicial'] = cargaInicial;

listaAlmoxarifados = [];

fonteAlmoxarifados = Dados.almoxarifado.v1.transparencia.cloud.configuracao.almoxarifados;
filtroAlmoxarifados = "configuracao.transparencia.id = $idConfiguracao";
dadosAlmoxarifados = fonteAlmoxarifados.busca(criterio: filtroAlmoxarifados,campos: "almoxarifado(id)");

for(def itemAlmoxarifados : dadosAlmoxarifados){
    listaAlmoxarifados << itemAlmoxarifados.almoxarifado.id;
}
imprimir "Almoxarifados >> $listaAlmoxarifados"
paramComponente['listaAlmoxarifados'] = listaAlmoxarifados;
/* ######### [FIM] Consulta configuração do envio da entidade */


/* ######## [INICIO] CONSULTA LOTES ######## */
dadosEnviar = ['INSERCAO' : [], 'EXCLUSAO' : [] ];

filtroDadosEnvio = "lote.situacao = 'ENVIANDO_REGISTROS' and lote.id = ${idLote}"
camposDadosEnvio = "id, acaoDado, uuidTransparencia, situacao, idDado";
paramDadosEnvio = ["limit": 999];

dadosEnvioBusca = fonteDadosEnvio.busca(criterio: filtroDadosEnvio,campos: camposDadosEnvio, parametros: paramDadosEnvio) ;

for (item in dadosEnvioBusca) {
    dadosEnviar[item.acaoDado] << item;
}

dadosInserir = dadosEnviar['INSERCAO'];
dadosExcluir = dadosEnviar['EXCLUSAO'];
paramComponente['registrosInserir'] = dadosInserir;
paramComponente['registrosExcluir'] = dadosExcluir;

imprimir "RegistrosInserir >> $dadosInserir"
imprimir "registrosExcluir >> $dadosExcluir"
/* ######## [FIM] CONSULTA LOTES ######## */

imprimir "[INICIANDO] Abrindo interação com Transpaência Cloud"
inicioRequisicao = service.iniciar(api, token, email);
imprimir "[FINALIZADO] Abrindo interação com Transpaência Cloud"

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

fonteLotes.atualiza(conteudo: ["idIteracao" : idIteracao], parametros: ["idLote": idLote])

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

uuidsExcluir = [];

listaMateriaisTransp = tipoSelecionado.componente.getListMaterialPorAlmox(paramComponente);

imprimir "Dados obtidos, iniciando envio para o transparência cloud";

if (!listaMateriaisTransp.isEmpty()) {
    uuidsRemover = tipoSelecionado.componente.getUUIDsExcluir();

    for (def itemListaMat : listaMateriaisTransp) {
        itensEnvio = tipoSelecionado.componente.gerarDados(itemListaMat);
        uuidsExcluir = uuidsRemover.findAll { !itensEnvio.collect { it.uuidTransparencia }.contains(it) }

        if (!dadosInserir.isEmpty()) {
            jsonEnvio = itensEnvio.collect{ it ->
                envio = ['iteracao' : ['id' : idIteracao], 'conteudo' : it];
                return envio;
            }

            retornoEnvio = service.enviar(api, token, jsonEnvio);
            msgErro = "Erro ao enviar registro para a iteração ${idIteracao}."

            if (!retornoEnvio.sucesso()) {
                atualizacaoLote = [
                        "situacaoEnvio": 'ERRO_ENVIO',
                        "erro"         : String.valueOf("${msgErro} | Código: ${retornoEnvio.codigo()} | Body: ${retornoEnvio.conteudo()}")
                ];
                fonteLotes.atualiza(conteudo: atualizacaoLote, parametros: ["idLote": idLote]);

                exclusao = service.excluir(api, token, idIteracao);

                suspender("Cancelado envio do lote.. Motivo: ${msgErro} . Código de erro Transparência: ${retornoEnvio.codigo()}");
            }
        }


        if (!uuidsExcluir.isEmpty()) {

            jsonUuidsExcluir = uuidsExcluir.collect { it -> ["iteracao": ["id": idIteracao], "conteudo": ["uuid": it]] }

            retornoEnvio = service.enviarExclusao(api, token, JSON.escrever(jsonUuidsExcluir));
            msgErro = "Erro ao enviar registro de exclusão para a iteração ${idIteracao}."

            if (!retornoEnvio.sucesso()) {
                atualizacaoLote = [
                        "situacaoEnvio": 'ERRO_ENVIO',
                        "erro"         : String.valueOf("${msgErro} | Código: ${retornoEnvio.codigo()} | Body: ${retornoEnvio.conteudo()}")
                ];
                fonteLotes.atualiza(conteudo: atualizacaoLote, parametros: ["idLote": idLote]);

                exclusao = service.excluir(api, token, idIteracao);

                suspender("Cancelado envio do lote.. Motivo: ${msgErro} . Código de erro Transparência: ${retornoEnvio.codigo()}");
            }
        }
    }
}

imprimir "Envio finalizado, iniciando finalização da interação com Transparência Cloud";
retornoFinalizar = service.finalizar(api, token, idIteracao);

imprimir "Envio finalizado, interalção com Transparência Cloud finalizada";
situacaoEnvioLote = retornoFinalizar.sucesso()? 'ENVIADO' : 'ERRO_ENVIO';

fonteLotes.atualiza(conteudo: ["situacaoEnvio": situacaoEnvioLote, "protocoloScript": Execucao.atual.protocolo] , parametros: ["idLote":idLote]);