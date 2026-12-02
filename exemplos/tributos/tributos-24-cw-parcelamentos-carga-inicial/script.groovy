// Esse script deve ser executado várias vezes, até que não exista mais registros a serem enviados ao cidadão web.
// Recomendamos o agendamento de 15 em 15 minutos.
// Definição do contexto
idServico = 24;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/guiascw/salvar';
MAX = 20;

// Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdMoedas = Dados.cidadaoweb.v1.moedasCw;
fdReceitas = Dados.cidadaoweb.v1.receitasCw;
fdParcelamentos = Dados.cidadaoweb.v1.parcelamentosCw;
fdParcRefer = Dados.cidadaoweb.v1.parcelamentosReferCw;
fdImoveis = Dados.cidadaoweb.v1.imoveisCw;
fdEconomicos = Dados.cidadaoweb.v1.economicosCw;

// Configuração da integração
config = fdConfig.busca(primeiro: true);
configDisponivel = config?.disponivel;
configAuth = config?.autorizacao;


enviarDados = { lote, controleId, idServico, dhUltimoRegistro ->
    servico = Http.servico(urlServico);
    servico.cabecalho('Content-Type', 'application/json');
    servico.cabecalho('Authorization', 'Basic ' + configAuth);

    imprimir 'Processando lote';
    resposta = servico.POST(lote, Http.JSON);
    sucesso = false;
    conteudo = '';
    se(resposta.ehJson()) {
        json = resposta.json();
        sucesso = json.success;
        conteudo = resposta.conteudo();
    }

    se(sucesso) {
        controleAtualizado = [id                : controleId,
                              servico           : idServico,
                              dhUltimaIntegracao: dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")];
        controle = fdControle.atualiza(conteudo: controleAtualizado);
        controleId = controle.id;

        imprimir 'Integração realizada com sucesso.';
        imprimir 'Controle: ' + controleAtualizado;
        imprimir 'Resposta: ' + conteudo;
    } senao {
        imprimir '-------------------lote com erro----------------------------------';
        imprimir lote;
        imprimir '-------------------lote com erro----------------------------------';
        imprimir 'Falha ao realizar a integração [status: ' + resposta.codigo() + '].';
        imprimir 'Resposta: ' + conteudo;
    }
    servico.close();

    return [
            sucesso : sucesso,
            conteudo: conteudo
    ];
}

se(configAuth == nulo || configAuth.vazio() || configDisponivel == "N") {
    imprimir "A configuração de integração do Cidadão Web Cloud encontra-se indisponível.";
} senao {
    if(parametros.reiniciar.selecionado.toString().equals("SIM")){
        reiniciaInformacaoControle();
    }

    // Controle de integração
    controle = fdControle.busca(criterio: "servico = " + idServico, primeiro: true);
    controleId = controle?.id;
    se (controleId == nulo || controleId == 0) {
      imprimir "Configuração não encontrada, reiniciando configurações automaticamente para primeira execução.";
      reiniciaInformacaoControle();

      // Controle de integração
      controle = fdControle.busca(criterio: "servico = " + idServico, primeiro: true);
      controleId = controle?.id;
    }
    dhUltimoRegistro = controle?.dhUltimaIntegracao;
    se(dhUltimoRegistro == nulo) {
        dhUltimoRegistro = Datas.data(1900,1,1,8,0,0);
    }


    registro = nulo;
    loteVazio = true;
    lote = [];

    dtParcFormatada = nulo;
    idMoedas = nulo;
    contribuinte = nulo;

    subReceita = nulo;
    recComposicao = nulo;
    composicao = nulo;

    iReferentes = nulo;
    codOrig = nulo;
    receita = nulo;
    referente = nulo;
    referentes = nulo;

    // Consulta a moeda corrente
    percorrer(fdMoedas.busca(criterio: "corrente = 'S'")) {
        idMoedas = item.id;
    }

    se(idMoedas == nulo || idMoedas == 0) {
        suspender 'Não existe uma moeda corrente cadastrada.'
    }

    dhLimite = dhUltimoRegistro + 1.hora;

	ateQTenhaAlguem = false;
  	percorrer (enquanto: {ateQTenhaAlguem==false} ) {
      sdhLimite = dhLimite.format("yyyy-MM-dd HH:mm:ss");
	  imprimir "Buscando registros de ${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")} até ${sdhLimite}";
      dados = fdParcelamentos.busca(criterio: "dhOperacao>'${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}' and dhOperacao<='${sdhLimite}'", ordenacao: "dhOperacao,id").collect{it};
      quantidadeRegistros = dados.size();
      ateQTenhaAlguem = quantidadeRegistros > (MAX * 100) || dhLimite > Datas.hoje();
      imprimir "quantidadeRegistros -> $quantidadeRegistros";
	  dhLimite = dhLimite  + 20.segundos;
    }

    quantidadeRegistros = dados.size();
    imprimir "quantidadeRegistros -> ${quantidadeRegistros}";

    // Loop principal
    dados.eachWithIndex { dado, index ->
        loteVazio = false;
        dhUltimoRegistro = dado.dhOperacao;
        contribuinte = nulo;
        codRefer = nulo;
        referente = nulo;
        referentes = nulo;
        composicao = nulo;

        // Popula o contribuinte
        contribuinte = [iPessoas  : dado.pessoa.idPessoas,
                        nome      : dado.pessoa.nome,
                        tipoPessoa: dado.pessoa.tipoPessoa,
                        cpf       : dado.pessoa.cpf ?: nulo,
                        cnpj      : dado.pessoa.cnpj ?: nulo,
                        desativado: dado.pessoa.desativado ?: nulo];

        // Popula a composição (sub-receitas)
        composicao = [];

        subReceita = [
                codReceita : 31,
                codOrig    : 31,
                nome       : 'Composição do Parcelamento',
                abreviatura: 'Parc',
                tipoReceita: '0',
                impTaxa    : 'I'
        ];

        recComposicao = [
                receita     : subReceita,
                vlDevido    : dado.vlParcela ?: 0,
                vlCnv       : dado.vlParcela ?: 0,
                vlDescTrib  : dado.vlDesconto ?: 0,
         		vlDescCorr : dado.valorDescontoCorrecao ?:0,
          		vlDescJur: dado.valorDescontoJuro ?:0,
          		vlDescMul : dado.valorDescontoMulta?:0,
                vlJuroFinanc: dado.vlJuroFinanc ?: 0
        ];

        composicao << recComposicao;

        // Popula os referentes do parcelamento
        referentes = [];

        percorrer(fdParcRefer.busca(criterio: "idParcelamentos = " + dado.idParcelamentos)) { dadoRefer ->

            iReferentes = dadoRefer.idReferentes;
            codOrig = nulo;

            // Quando referente for imóvel
            se(dadoRefer.tipoReferente == '1') {
                percorrer(fdImoveis.busca(criterio: "id = " + dadoRefer.idReferentes)) {
                    iReferentes = item.idImovel;
                    codOrig = item.codOrig ?: nulo;
                }
            }

            // Quando referente for econômico
            se(dadoRefer.tipoReferente == '2') {
                percorrer(fdEconomicos.busca(criterio: "id = " + dadoRefer.idReferentes)) {
                    iReferentes = item.idEconomico;
                    codOrig = item.codOrig ?: nulo;
                }
            }

            // Receita principal do referente
            percorrer(fdReceitas.busca(criterio: "id = " + dadoRefer.idCreditos)) {
                receita = [
                        codReceita   : item.id,
                        codReceitaPai: item.idPai ?: nulo,
                        codOrig      : item.codReceita ?: nulo,
                        codOrigPai   : item.codReceitaPai ?: nulo,
                        nome         : item.descricao,
                        abreviatura  : item.abreviatura,
                        tipoReceita  : item.tipoCadastro,
                        impTaxa      : item.classificacao ?: nulo
                ];

                referente = [
                        tipoReferente: dadoRefer.tipoReferente,
                        iReferentes  : iReferentes ?: nulo,
                        codOrig      : codOrig ?: nulo,
                        receita      : receita
                ];

                referentes << referente;
            }
        }

        // Formata a data do parcelamento
        dtParcFormatada = nulo;
        se(dado.dhParcelamento != nulo) {
            dtParcFormatada = dado.dhParcelamento.format("yyyy-MM-dd");
        }

        // Montagem do registro
        registro = [
                token       : dado.id,
                identificadorUnicParcelament  : dado.id,
                tipoParcela : dado.tipoParcela,
                codAcordo   : dado.idAcordos ?: nulo,
                codRefis    : dado.idRefis ?: nulo,
                codOrig     : dado.codOrig ?: nulo,
                numeroBaixa : dado.numeroBaixa ?: nulo,
                contribuinte: contribuinte,
                parcela     : dado.parcela,
                dtVencto    : dado.dtBase.format("yyyy-MM-dd"),
                dtVenctoOrig: dado.dtVcto.format("yyyy-MM-dd"),
                situacao    : dado.situacao,
                codMoeda    : idMoedas ?: nulo,
                codParam    : dado.codParam ?: nulo,
                nroProcesso : dado.nroProcesso ?: nulo,
                dtParc      : dtParcFormatada ?: nulo,
                dtPagto     : dado.dtPgto ? dado.dtPgto.format("yyyy-MM-dd"): nulo,
                vlDevido    : dado.vlParcela - dado.vlDesconto,
                vlTaxa      : dado.vlTotalTaxas,
 	            refer       : referentes,
                composicao  : composicao,
                vlCorrPreFix: dado.vlCorrPreFix ?: 0
        ];

        lote << registro;

        imprimir "Registro: $index -  Id: $dado.id";

        se((index > 0 && index % MAX == 0) || quantidadeRegistros <= index + 1) {
            imprimir 'Enviando lote com ' + lote.size() + ' registro(s)';
            resposta = enviarDados(lote, controleId, idServico, dhUltimoRegistro);
            se(!resposta.sucesso) {
                imprimir 'Tentando reenviar os dados em 2 segundos';
                esperar 2000;
                resposta = enviarDados(lote, controleId, idServico, dhUltimoRegistro);
            }
            se(!resposta.sucesso) {
                suspender 'Resposta: ' + resposta.conteudo;
            } senao {
                imprimir 'Zerando lote...';
                lote = [];
            }
        }
    }

    // Integração dos dados
    se(loteVazio) {
        imprimir "Não foram encontrados dados para envio.";
    }
}

def reiniciaInformacaoControle() {
    def dhOperacaoPrimeiroRegistro = fdParcelamentos.busca(ordenacao: "dhOperacao,id", primeiro: true).dhOperacao;

    def controle = fdControle.busca(criterio: "servico = ${idServico}", primeiro: true);
    def controleId = controle?.id;
    def conteudo = [
            id: controleId,
            servico: idServico,
            dhUltimaIntegracao: dhOperacaoPrimeiroRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")
    ];
    fdControle.atualiza(conteudo: conteudo);
    controle = fdControle.busca(criterio: "servico = ${idServico}", primeiro: true);
    imprimir "controle atualizado ${controle.dhUltimaIntegracao}"
}