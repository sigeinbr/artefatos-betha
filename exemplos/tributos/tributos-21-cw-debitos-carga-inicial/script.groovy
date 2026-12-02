// Esse script deve ser executado várias vezes, até que não exista mais registros a serem enviados ao cidadão web.
// Recomendamos o agendamento de 15 em 15 minutos.
// Definição do contexto
idServico = 21;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/guiascw/salvar';
MAX = 20;

//Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdDebitos = Dados.cidadaoweb.v1.debitosCw;
fdReceitas = Dados.cidadaoweb.v1.receitasCw;
fdContribuintes = Dados.cidadaoweb.v1.contribuintesCw;
fdImoveis = Dados.cidadaoweb.v1.imoveisCw;
fdEconomicos = Dados.cidadaoweb.v1.economicosCw;
fdIndexadores = Dados.cidadaoweb.v1.indexadoresCw;
fdGuiasReceitas = Dados.cidadaoweb.v1.guiasReceitasCw;
fdReceitasDiversasLancamentosTributos = Dados.tributos.v2.receitaDiversa.lancamentos;
fdNotaAvulsa = Dados.tributos.v2.notasAvulsas;
fdItbi = Dados.tributos.v2.transferenciasImoveis;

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
    se (resposta.ehJson()) {
        json = resposta.json();
        sucesso = json.success;
        conteudo = resposta.conteudo();
    }

    se (sucesso) {
        controleAtualizado = [
                id: controleId,
                servico: idServico,
                dhUltimaIntegracao: dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")
        ];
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
            sucesso: sucesso,
            conteudo: conteudo
    ];
}

se (configAuth == nulo || configAuth.vazio() || configDisponivel == "N") {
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
    se (dhUltimoRegistro == nulo) {
        dhUltimoRegistro = fdDebitos.busca(criterio: "situacao = 'A'", ordenacao: "dhOperacao,id", primeiro: true).dhOperacao;
    }

    dhLimite = dhUltimoRegistro + 1.hora;

	ateQTenhaAlguem = false;
  	percorrer (enquanto: {ateQTenhaAlguem==false} ) {
      sdhLimite = dhLimite.format("yyyy-MM-dd HH:mm:ss");
	  imprimir "Buscando registros de ${dhUltimoRegistro} até ${sdhLimite}";
       dados = fdDebitos.busca(criterio: "situacao = 'A' and dhOperacao > '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}' and dhOperacao<='${sdhLimite}'", ordenacao: "dhOperacao,id").collect{it};
      quantidadeRegistros = dados.size();
      ateQTenhaAlguem = quantidadeRegistros >= (MAX * 100) || dhLimite > Datas.hoje();
      imprimir "quantidadeRegistros -> $quantidadeRegistros";
	  dhLimite = dhLimite + 1.hora;
    }

    registro = nulo;
    loteVazio = true;
    lote = [];

    receita = nulo;
    contribuinte = nulo;

    imovel = nulo;
    pessoaImovel = nulo;
    economico = nulo;
    pessoaEconomico = nulo;
    codRefer = nulo;

    situacao = nulo;
    dtCreditoFormatada = nulo;
    vlIndexador = nulo;
    vlDevido = nulo;
    vlDevidoTotal = nulo;
    vlDescontoTotal = nulo;
    subReceita = nulo;
    recComposicao = nulo;
    composicao = nulo;

    referente = nulo;
    referentes = nulo;

    atividades = nulo;

    // Loop principal
    dados.eachWithIndex { dado, index ->

        loteVazio = false;
        dhUltimoRegistro = dado.dhOperacao;
        contribuinte = nulo;
        receita = nulo;
        imovel = nulo;
        economico = nulo;
        codRefer = nulo;
        referente = nulo;
        referentes = nulo;
        atividades = nulo;
        composicao = nulo;

        // Popula a receita principal

        receita = nulo;
        percorrer (fdReceitas.busca(criterio: "id = " + dado.idCredito)) {
            receita = [
                    codReceita: item.id,
                    codReceitaPai: item.idPai ?: nulo,
                    codOrig: item.codReceita ?: nulo,
                    codOrigPai: item.codReceitaPai ?: nulo,
                    nome: item.descricao,
                    abreviatura: item.abreviatura,
                    tipoReceita: item.tipoCadastro,
                    impTaxa: item.classificacao ?: nulo
            ];
        }

        // Popula o contribuinte
        contribuinte = [
                iPessoas: dado.pessoa.idPessoas,
                nome: dado.pessoa.nome,
                tipoPessoa: dado.pessoa.tipoPessoa,
                cpf: dado.pessoa.cpf ?: nulo,
                cnpj: dado.pessoa.cnpj ?: nulo,
                desativado: dado.pessoa.desativado ?: nulo
        ];

        // Popula o referente (quando imóvel)
        imovel = nulo;
        se (dado.imovel.idImovel != 0) {
            percorrer (fdContribuintes.busca(criterio: "id = " + dado.imovel.codPessoa)) {
                pessoaImovel = [
                        iPessoas: item.idPessoas,
                        nome: item.nome,
                        tipoPessoa: item.tipoPessoa,
                        cpf: item.cpf ?: nulo,
                        cnpj: item.cnpj ?: nulo,
                        desativado: item.desativado ?: nulo
                ];
            }

            imovel = [
                    iImoveis: dado.imovel.idImovel,
                    codOrig: dado.imovel.codOrig ?: nulo,
                    pessoa: pessoaImovel,
                    unidade: dado.imovel.unidade ?: 0,
                    rural: dado.imovel.rural ?: 'N',
                    desativado: dado.imovel.desativado ?: nulo
            ];

            codRefer = dado.imovel.idImovel;

            referente = [
                    receita: receita,
                    tipoReferente: 1,
                    iReferentes: dado.imovel.idImovel,
                    codOrig: dado.imovel.codOrig ?: nulo
            ];

            referentes = [];
            referentes << referente;
        }

        // Popula o referente (quando econômico)
        economico = nulo;
        se (dado.economico.idEconomico != 0) {
            percorrer (fdContribuintes.busca(criterio: "id = " + dado.economico.codPessoa)) {
                pessoaEconomico = [
                        iPessoas: item.idPessoas,
                        nome: item.nome,
                        tipoPessoa: item.tipoPessoa,
                        cpf: item.cpf ?: nulo,
                        cnpj: item.cnpj ?: nulo,
                        desativado: item.desativado ?: nulo
                ];
            }

            economico = [
                    iEconomicos: dado.economico.idEconomico,
                    codOrig: dado.economico.codOrig ?: nulo,
                    pessoa: pessoaEconomico,
                    tipo: dado.economico.tipo ?: 'O',
                    principal: dado.economico.principal ?: 'N',
                    situacao: dado.economico.situacao ?: 'S',
                    dtInicioAtiv: dado.economico.dtInicioAtiv.format("yyyy-MM-dd") ?: '2017-01-01'
            ];

            codRefer = dado.economico.idEconomico;

            referente = [
                    receita: receita,
                    tipoReferente: 2,
                    iReferentes: dado.economico.idEconomico,
                    codOrig: dado.economico.codOrig ?: nulo
            ];

            referentes = [];
            referentes << referente;
        }

        // Calcula o valor CNV se o lançamento não foi realizado em moeda corrente
        se (dado.moeda.id != nulo && dado.moeda.corrente == 'N') {
            dtCreditoFormatada = nulo;
            se (dado.dtVcto != nulo) {
                dtCreditoFormatada = dado.dtVcto.format("yyyy-MM-dd");
            }
            indexador = fdIndexadores.busca(
                    criterio: "codMoeda = " + dado.moeda.id + " and dtIdx <= " + dtCreditoFormatada,
                    ordenacao: "dtIdx desc",
                    primeiro: true
            );
            vlIndexador = indexador?.vlIdx;
        } senao {
            vlIndexador = nulo;
        }

        // Popula a composição (sub-receitas)

        vlDevido = 0;
        vlDevidoTotal = 0;
        vlDescontoTotal = 0;
        vlBeneficioTotal = 0;
        composicao = [];
        percorrer (fdGuiasReceitas.busca(criterio: "idGuias = " + dado.id)) { comp ->
            subReceita = nulo;
            percorrer (fdReceitas.busca(criterio: "id = " + comp.idReceitasCreditos)) {
                subReceita = [
                        codReceita: item.id,
                        codReceitaPai: item.idPai ?: nulo,
                        codOrig: item.codReceita ?: nulo,
                        codOrigPai: item.codReceitaPai ?: nulo,
                        nome: item.descricao,
                        abreviatura: item.abreviatura,
                        tipoReceita: item.tipoCadastro,
                        impTaxa: item.classificacao ?: nulo
                ];
            }

            vlDevido = ((comp.vlDevido ?: 0) * (vlIndexador ?: 1));

            recComposicao = [
                    receita: subReceita,
                    vlDevido: vlDevido,
                    vlCnv: comp.vlDevido ?: 0,
                    vlDescTrib: comp.vlDesconto ?: nulo
            ];

            vlDevidoTotal = vlDevidoTotal + vlDevido;
            vlDescontoTotal = vlDescontoTotal + (comp.vlDesconto ?: 0);
            vlBeneficioTotal = vlBeneficioTotal + comp.vlBeneficios;

            composicao << recComposicao;
        }

        // Tratamento em relação a isenção total
        se (vlDevidoTotal == 0 && dado.situacao == 'A') {
            situacao = 'I';
        } senao {
            situacao = dado.situacao;
        }

        //Busca observação do lançamento de receitas diversas
        observacaoLancamento = null;
        if (dado.idReceitasDiversas && dado.idReceitaDiversaLancto) {
            lanctoReceitaDiversa = fdReceitasDiversasLancamentosTributos.busca(
                    criterio: "id = $dado.idReceitaDiversaLancto",
                    campos: "observacao",
                    parametros:["idReceitaDiversa":dado.idReceitasDiversas],
                    primeiro: true);

            if (lanctoReceitaDiversa != null) {
                observacaoLancamento = lanctoReceitaDiversa.observacao;
            }
        }
      
        codigoNota = nulo;
        se (dado.idNotasAvulsas != nulo){
          minhaNota = fdNotaAvulsa.busca(
            criterio: "id = $dado.idNotasAvulsas",
            parametros:["idNota":dado.idNotasAvulsas],
            primeiro: true);
          se(minhaNota.size() > 0){
            codigoNota = minhaNota.numeroNota;
            codRefer = minhaNota.numeroNota;
          }
        }
      
        codigoItbi = nulo;
        se (dado.idTransferenciaImoveis != nulo){
          meuItbi = fdItbi.busca(criterio: "id = " + dado.idTransferenciaImoveis, 
                                 primeiro: true);
          se(meuItbi.size() > 0) {
            codigoItbi = meuItbi.codigo;
            se (meuItbi.tipoCobranca.valor == 'TRANSFERENCIA'){
              codRefer   = meuItbi.codigo;
              referentes = nulo;
              imovel 	 = nulo;
              ecoomico   = nulo;              
            }
          }
        }

        // Popula o detalhamento por atividades
        // ...
        registro = [
                token: dado.id,
                tipoParcela: '1',
                codDebito: dado.id,
                codOrig: dado.codOrig ?: nulo,
                codLancto: dado.idLancamentos,
                numeroBaixa: dado.numeroBaixa ?: nulo,
                contribuinte: contribuinte,
                ano: dado.ano,
                receita: receita,
                codRefer: codRefer ?: dado.codRefer,
                parcela: dado.parcela,
                dtVencto: dado.dtBase.format("yyyy-MM-dd"),
                dtVenctoOrig: dado.dtVcto.format("yyyy-MM-dd"),
                situacao: situacao,
                unica: dado.unica,
                complementar: dado.complementar,
                imovel: imovel,
                economico: economico,
                codMelhoria: dado.idContribImoveis ?: nulo,
                codPedido: dado.idReceitasDiversas ?: nulo,
                codItbi: codigoItbi ?: nulo,
                codNota: dado.idNotasAvulsas ?: nulo,
                codNota: codigoNota,
                codAuto: nulo,
                codProjeto: dado.idObra ?: nulo,
                codMoeda: dado.moeda.id,
                codConfig: dado.codConfig,
                descTipoServ: dado.descTipoServ ?: nulo,
                dtPagto: dado.dtPgto.format("yyyy-MM-dd") ?: nulo,
                receitaIss: nulo,
                issHomoNaoDecl: nulo,
                suspensoLivro: nulo,
                codParam: nulo,
                dtParc: nulo,
                recalcJf: 'N',
                recalcCp: 'N',
                vlDevido: vlDevidoTotal,
          		vlBeneficio: vlBeneficioTotal,
                refer: referentes,
                atividades: atividades,
                composicao: composicao,
                observacaoLancto: observacaoLancamento
        ];

        lote << registro;

        imprimir "Registro: $index -  Id: $dado.id";

        se ((index > 0 && index % MAX == 0) || quantidadeRegistros <= index + 1) {
            resposta = enviarDados(lote, controleId, idServico, dhUltimoRegistro);
            se (!resposta.sucesso) {
                imprimir 'Tentando reenviar os dados em 2 segundos';
                esperar 2000;
                resposta = enviarDados(lote, controleId, idServico, dhUltimoRegistro);
            }
            se (!resposta.sucesso) {
                suspender 'Resposta: ' + resposta.conteudo;
            } senao {
                lote = [];
            }
        }
    }

    // Integração dos dados
    se (loteVazio) {
        imprimir "Não foram encontrados dados para envio.";
    }
}

def reiniciaInformacaoControle() {
    def dhOperacaoPrimeiroRegistro = fdDebitos.busca(criterio: "situacao = 'A'", ordenacao: "dhOperacao,id", primeiro: true).dhOperacao;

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