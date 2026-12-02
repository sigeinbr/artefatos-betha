// Definição do contexto
ID_SERVICO = 22;
URL_SERVICO = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/guiascw/salvar';
MAX = 10;
LIMITE = 100000;
listaDividas = [];

// Parametros
pContribuinte = parametros.pContribuinte.selecionado;
pCreditoTributario = parametros.pCreditoTributario.selecionado;
pAno = parametros.pAno.valor;

//Configuração das fontes de dados
fonteDividas = Dados.tributos.v2.dividas;
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdReceitas = Dados.cidadaoweb.v1.receitasCw;
fdContribuintes = Dados.cidadaoweb.v1.contribuintesCw;
fdImoveis = Dados.cidadaoweb.v1.imoveisCw;
fdEconomicos = Dados.cidadaoweb.v1.economicosCw;
fdIndexadores = Dados.cidadaoweb.v1.indexadoresCw;
fdDividas = Dados.cidadaoweb.v1.dividasCw;
fdDividasReceitas = Dados.cidadaoweb.v1.dividasReceitasCw;
fdNotaAvulsa = Dados.tributos.v2.notasAvulsas;
fonteExecucoesFiscaisDividas = Dados.procuradoria.v2.execucoesFiscaisDividas;
fonteDividasProc = Dados.procuradoria.v2.dividas;

trib_movimentacoes = Dados.tributos.v2.dividas.movimentacoes;
trib_cred_rec = Dados.tributos.v2.creditosTributarios.receitas
trib_rec = Dados.tributos.v2.receitas;

// Configuração da integração
config = fdConfig.busca(primeiro: true);
configDisponivel = config?.disponivel;
configAuth = config?.autorizacao;

//Busca dividas a serem atualizadas;
listaDividas = []
criterioDividas = "ano = $pAno and pessoa.id = $pContribuinte and idCredito = $pCreditoTributario"

totalEnviado = 0;
indexadorMap = [:];
creditosMap = [:];
receitasMap = [:];

enviarLote = { loteParam, controleIdParam, dhUltimoRegistroParam, ultimoIdEnviadoParam ->
  servico = Http.servico(URL_SERVICO);
  servico.cabecalho('Content-Type', 'application/json');
  servico.cabecalho('Authorization', 'Basic ' + configAuth);
  
  resposta = [];
  tentar {
    resposta = servico.POST(loteParam, Http.JSON);
  } tratar {
    imprimir 'Ocorreu erro no envio do lote ao CW, tentando novamente: ' + loteParam;
    tentar {
      resposta = servico.POST(loteParam, Http.JSON);
    } tratar {
      imprimir 'Ocorreu erro novamente no envio do lote ao CW, tentando novamente: ' + loteParam;
      resposta = servico.POST(loteParam, Http.JSON);
    }
  }
  
  sucesso = false;
  
  se (resposta.ehJson()) {
    json = resposta.json();
    sucesso = json.success;
  }
  
  se (sucesso) {
    controleAtualizado = [
      id: controleIdParam,
      servico: ID_SERVICO,
      dhUltimaIntegracao: dhUltimoRegistroParam.format("yyyy-MM-dd HH:mm:ss.SSS"),
      ultimoIdEnviado: ultimoIdEnviadoParam
    ];
    //controle = fdControle.atualiza(conteudo: controleAtualizado);
    
    imprimir 'Integração realizada com sucesso.';
    imprimir 'Controle: ' + controleAtualizado;
    imprimir 'Resposta: ' + resposta.conteudo();
  } senao {
    imprimir '-------------------lote com erro----------------------------------';
    imprimir lote;
    imprimir '-------------------lote com erro----------------------------------';
    imprimir 'Falha ao realizar a integração [status: ' + resposta.codigo() + '].';
    imprimir 'Resposta: ' + resposta.conteudo();
    suspender 'Resposta: ' + resposta.conteudo();
  }
  servico.close();
}

se (configAuth == nulo || configAuth.vazio() || configDisponivel == "N") {
  imprimir "A configuração de integração do Cidadão Web Cloud encontra-se indisponível.";
} senao {
  // Controle de integração
  controle = fdControle.busca(criterio: "servico = " + ID_SERVICO, primeiro: true);
  controleId = controle?.id;
  dhUltimoRegistro = controle?.dhUltimaIntegracao;
  ultimoIdEnviado = controle?.ultimoIdEnviado ?: 0;
  se (dhUltimoRegistro == nulo) {
    dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);
  }
  
  imprimir "Enviando registros a partir de $dhUltimoRegistro";
  
  // Consulta na fonte de dados e montagem dos lotes  
  dados = fdDividas.busca(criterio: criterioDividas).collect{it};
  quantidadeRegistros = dados.size();
  
  se (quantidadeRegistros == 0){
	suspender "Não foram encontrados dados para envio.";
  }
  
  imprimir "quantidadeRegistros -> $quantidadeRegistros";
  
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
  
  dtInscricaoFormatada = nulo;
  vlIndexador = nulo;
  vlDevidoTotal = nulo;
  vlDescontoTotal = nulo;
  subReceita = nulo;
  recComposicao = nulo;
  composicao = nulo;
  
  referente = nulo;
  referentes = nulo;
  
  atividades = nulo;
  
  ultimoId = ultimoIdEnviado;
  
  // Loop principal
  percorrer (dados) {

    dado = item;
    index = indice;
    
    se (totalEnviado > LIMITE && dado.dhOperacao >= dhUltimoRegistro) {
      imprimir "Limite de registros por script atingido.";
      parar();
    }
    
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
    sitDividas = nulo;
    anistiaRemissao = false;
    
    // Popula a receita principal
    receita = creditosMap[dado.idCredito];
    se (receita == nulo) {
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
        creditosMap[dado.idCredito] = receita;
      }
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
    
    codigoImovel = dado.imovel.idImovel ?: nulo;
    
    se (codigoImovel != null) {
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
    
    codigoEconomico = dado.economico.idEconomico ?: nulo;
    
    se (codigoEconomico != null) {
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
      dtInscricaoFormatada = nulo;
      se (dado.dtVcto != nulo) {
        dtInscricaoFormatada = dado.dtVcto.format("yyyy-MM-dd")
      }
      indexador = indexadorMap[dado.moeda.id + '_' + dtInscricaoFormatada];
      se (indexador == nulo) {
        indexador = fdIndexadores.busca(
          criterio: "codMoeda = " + dado.moeda.id + " and dtIdx <= " + dtInscricaoFormatada,
          ordenacao: "dtIdx desc",
          primeiro: true
        );
        indexadorMap[dado.moeda.id + '_' + dtInscricaoFormatada] = indexador;
      }
      vlIndexador = indexador?.vlIdx;
    } senao {
      vlIndexador = nulo;
    }
    
    // Popula a composição (sub-receitas)
    vlDevidoTotal = 0;
    vlDescontoTotal = 0;
    composicao = [];
    sitDividas = [];
    
    // Verifica se a última movimentação é uma anistia ou situação da divida é remida
    dadosMovimentacao = trib_movimentacoes.busca(criterio: "divida.id = " + dado.id, ordenacao: "dhMovimentacao desc", primeiro: true)
    // 1-Anistia por meio da movimentação
    se(dadosMovimentacao.size() > 0){
      se(dadosMovimentacao?.tipoMovimentacao?.valor == 'ANISTIA' || dado.situacao == 'R'){
        anistiaRemissao = true;
      }
    } senao {
      se (dado.situacao == 'R'){
        anistiaRemissao = true;
      }
    }
    
    percorrer (fdDividasReceitas.busca(criterio: "idDividas = " + dado.id)) { comp ->
      
      // Popula a receita principal
      subReceita = receitasMap[comp.idCreditosTributariosRec];
      se (subReceita == nulo) {
        percorrer (fdReceitas.busca(criterio: "id = " + comp.idCreditosTributariosRec)) {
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
          receitasMap[comp.idCreditosTributariosRec] = subReceita;
        }
      }
      
      recComposicao = [
        receita: subReceita,
        vlDevido: ((comp.vlSaldo ?: 0) * (vlIndexador ?: 1)),
        vlCnv: comp.vlSaldo ?: 0,
        vlDescTrib: 0
      ];
      
      vlDevidoTotal = vlDevidoTotal + ((comp.vlSaldo ?: 0) * (vlIndexador ?: 1));
      vlDescontoTotal = vlDescontoTotal + 0;
      
      composicao << recComposicao;
      
      idReceitas = [];
      
      se (anistiaRemissao == true){
        // Pega os IDs originais das receitas
        dadosCredRec = trib_cred_rec.busca(criterio: "id = " + comp.idCreditosTributariosRec)
        percorrer (dadosCredRec){ itemCredRec ->
          idReceitas << itemCredRec.receita.id
        }
        
        // Procura os Atos na fonte de receitas
        dadosRec = trib_rec.busca(criterio: "id in (" + idReceitas.join(',') + ")")
        percorrer (dadosRec){ itemRec ->
          se(itemRec.atoInscrito.size() > 0){
            dadosAtos = [
              "dataInclusao": itemRec.atoInscrito.dtCriacao.format("yyyy-MM-dd") ?: "1800-01-01",
              "lei": "" + itemRec.atoInscrito.id + " - " + itemRec.atoInscrito.tipoAto.descricao,
              "situacao":dado.situacao,
              "processo":itemRec.atoInscrito.nroProcesso,
              "atos":[
                "iAtos": itemRec.atoInscrito.nroOficial,
                "dtLimiteLegal": Datas.ano(itemRec.atoInscrito.dtResolucao) == 1800 ? "2099-12-31" : itemRec.atoInscrito.dtResolucao.format("yyyy-MM-dd")
              ]
            ]
            
            sitDividas << dadosAtos;
          }     
        }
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
    
    nroExecDivida = nulo;
    se (dado.sitExecucao == 'A'){
    	dadosDividasProc = fonteDividasProc.buscar(criterio: "idUnico = " + dado.codOrig );
      
    	percorrer (dadosDividasProc) { dividaProc ->
  			dadosExecFiscais = fonteExecucoesFiscaisDividas.buscar(criterio: "idDivida = " + dividaProc.id + "");
          
  			percorrer (dadosExecFiscais) { exec ->
    			nroExecDivida = exec.idExecucaoFiscal;
  			}
    	}
    }    
    
    registro = [
      token: dado.id,
      tipoParcela: '2',
      codDivida: dado.id,
      codOrig: dado.codOrig ?: nulo,
      numeroBaixa: dado.numeroBaixa ?: nulo,
      contribuinte: contribuinte,
      ano: dado.ano,
      receita: receita,
      codRefer: codRefer ?: dado.codRefer,
      parcela: dado.parcela,
      dtVencto: dado.dtBase.format("yyyy-MM-dd"),
      dtVenctoOrig: dado.dtVcto.format("yyyy-MM-dd"),
      situacao: dado.situacao,
      imovel: imovel,
      economico: economico,
      codMelhoria: dado.idContribImoveis ?: nulo,
      codPedido: dado.idReceitasDiversas ?: nulo,
      codItbi: dado.idTransferenciaImoveis != nulo ? dado.codRefer ?: dado.idTransferenciaImoveis ?: nulo : nulo,
      codNota: codigoNota ?: nulo,
      codAuto: nulo,
      nroExecDivida: nroExecDivida ?: nulo,
      situacaoExec: dado.sitExecucao ?: nulo,
      codProjeto: dado.idObra ?: nulo,
      codMoeda: dado.moeda.id,
      dtPagto: dado.dtPgto.format("yyyy-MM-dd") ?: nulo,
      receitaIss: nulo,
      issHomoNaoDecl: nulo,
      suspensoLivro: nulo,
      codParam: nulo,
      dtParc: nulo,
      recalcJf: 'N',
      recalcCp: 'N',
      vlDevido: vlDevidoTotal,
      refer: referentes,
      atividades: atividades,
      composicao: composicao,
      sitDividas: sitDividas.size() > 0 ? sitDividas.unique() : nulo,
      protesto: dado.protesto ?: nulo,
      multaDeMoraInscobra: dado.multaMoraInscobra ?: nulo
    ];
    
    lote << registro;
    
    ultimoId = dado.id;

    imprimir "Registro: $index -  Id: $dado.id";
    
    
    se (index > 0 && index % MAX == 0) {
      enviarLote(lote, controleId, dhUltimoRegistro, ultimoId);
      totalEnviado += lote.size();
      lote = [];
    }
  }
  
  enviarLote(lote, controleId, dhUltimoRegistro, ultimoId);
  totalEnviado += lote.size();
  
  imprimir "Quantidade total de registros enviados ao CW: " + totalEnviado;
  
  // Integração dos dados
  se (loteVazio) {
    imprimir "Não foram encontrados dados para envio.";
  }
}