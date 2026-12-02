// Definição do contexto
ID_SERVICO = 21;
URL_SERVICO = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/guiascw/salvar';
MAX = 20;
LIMITE = 100000;

//TRIB-80808: Realizamos algumas alterações no script de débitos.
//Agora vamos buscar apenas 500 registros, e realizar o envio, depois será feito novamente a consulta e irá seguir assim até enviar o limite(100 mil) ou não
//encontrar mais registros pra enviar. Também foi adicionado 2 critérios, o primeiro irá ser usado nos cenários aonde um grande número de débitos é
//gerado/alterado com a mesma data e hora, antigamente nesse cenário, o script entrava em loop. Com esse novo critério, é para ele seguir normalmente. O segundo
//critério será apenas utilizado quando o primeiro não retornar dados, a ideia é, caso não encontrar nada no primeiro, buscar os dados normalmente como era
//feito antes.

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

totalEnviado = 0;
realizarAviso = true;

avisoTratamentoDados = { ultimoIdConhecido, dhUltimoRegistro ->
  // Busca informações do municipio
  fonteEntidades = Dados.suite.licenciamento.v1.entidades;
  dadosEntidades = fonteEntidades.busca(criterio: "id = ${contextoExecucao.idEntidade}", primeiro: true)
  
  // Aviso de erro de integração CW
  urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA-UuehJE/messages?key=<REDIGIDO>&token=<REDIGIDO>';
  mensagem = "`21` Identificado grande quantidade de registros com a mesma data e hora para envios de débitos ao CW para o municipio `${dadosEntidades.nome}` com database `${contextoExecucao.idDatabase}` e entidade `${contextoExecucao.idEntidade}`, protocolo de execução `${contextoExecucao.idProtocolo}`. Isso pode indicar problemas de tratamentos de dados em ${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}, com um débito de exemplo ${ultimoIdConhecido}.";
  mensagemChat = "{'text': '" + mensagem + "'}";
  Http.servico(urlChat)
  .POST(mensagemChat, Http.JSON)
}

enviarLote = { loteParam, controleIdParam, dhUltimoRegistroParam, ultimoIdEnviadoParam ->
  servico = Http.servico(URL_SERVICO);
  servico.cabecalho('Content-Type', 'application/json');
  servico.cabecalho('Authorization', 'Basic ' + configAuth);
  
  tentar {
    resposta = servico.POST(loteParam, Http.JSON);
  } tratar {
    esperar 2000;
    resposta = servico.POST(loteParam, Http.JSON);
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
    tentar {
      controle = fdControle.atualiza(conteudo: controleAtualizado);
    } tratar {
      esperar 1000;
      controle = fdControle.atualiza(conteudo: controleAtualizado);
    }
    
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
  tentar {
    // Controle de integração
    controle = fdControle.busca(criterio: "servico = " + ID_SERVICO, primeiro: true);
    controleId = controle?.id;
    dhUltimoRegistro = controle?.dhUltimaIntegracao;
    ultimoIdEnviado = controle?.ultimoIdEnviado ?: 0;
    se (dhUltimoRegistro == nulo) {
      dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);
    }
    dhInicioAtual = dhUltimoRegistro;
    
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
    
    ultimoId = ultimoIdEnviado;
    
    // Loop principal
    hasNext = true;
    indexGeral = -1;
    percorrer(enquanto: { hasNext } ) {
      imprimir "*/---------------------------------------------------------------------------------/*";
      imprimir "Enviando registros a partir de '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'";    
      
      dhFormatada = dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS");     
            
      criterio1 = "dhOperacao = '${dhFormatada}' and id > " + ultimoId;
      criterio2 = "dhOperacao > '${dhFormatada}'";
                
      dados = fdDebitos.busca(criterio: criterio1, ordenacao: "dhOperacao,id").take(500);
      
      if(dados.size() == 0){
        imprimir 'Primeiro criterio vazio, consultando o segundo';
        dados = fdDebitos.busca(criterio: criterio2, ordenacao: "dhOperacao,id").take(500);
      }
      
      hasNext = dados.size() != 0
      
      contadorPaginacao = 0;
      // Loop principal de dados
      percorrer (dados) {
        dado = item;
        index = indice;
        
        se (totalEnviado > LIMITE && dado.dhOperacao >= dhUltimoRegistro) {
          imprimir "Limite de registros por script atingido.";
          hasNext = false;
          parar();
        }        
        
        se (index > LIMITE / 4) {
          // Isso pode indicar um problema de tratamento de dados > LIMITE, logo, vamos nos avisar
          se(realizarAviso){
            avisoTratamentoDados(dado.id, dhUltimoRegistro);
            realizarAviso = false;
          }
        }
        
        indexGeral++;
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
        vlDesconto = 0;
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
          
          vlDevido = (comp.vlDevido ?: 0) * (vlIndexador ?: 1);
          vlDesconto = (comp.vlDesconto ?: 0) * (vlIndexador ?: 1);
          
          se (vlDevido <= 0){
            vlDesconto = 0;
          }
          
          recComposicao = [
            receita: subReceita,
            vlDevido: vlDevido,
            vlCnv: comp.vlDevido ?: 0,
            vlDescTrib: vlDesconto
          ];
          
          vlDevidoTotal = vlDevidoTotal + vlDevido;
          vlDescontoTotal = vlDescontoTotal + vlDesconto;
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
        
        ultimoId = dado.id;
        
        imprimir "Registro: $indexGeral | $index - Id: $dado.id em ${dado.dhOperacao.format("yyyy-MM-dd HH:mm:ss.SSS")}";
        
        se (index > 0 && index % MAX == 0) {
          enviarLote(lote, controleId, dhUltimoRegistro, ultimoId);
          totalEnviado += lote.size();
          lote = [];
        }
      }
    }
    
    se (lote.isEmpty() == false) {
      enviarLote(lote, controleId, dhUltimoRegistro, ultimoId);
    }
    totalEnviado += lote.size();
    Cache.adicionar("cw-debitos-dh-inicio", dhInicioAtual, 48.horas);
    Cache.adicionar("cw-debitos-dh-fim", dhUltimoRegistro, 48.horas);
    Cache.adicionar("cw-debitos-qtd-registros", totalEnviado, 48.horas);
    
    imprimir "Quantidade total de registros enviados ao CW: " + totalEnviado;
    
    // Integração dos dados
    se (loteVazio) {
      imprimir "Não foram encontrados dados para envio.";
    }
  } tratar {
    entidadesParaAvisar = [10L, 31L, 32L, 89L];
    if (entidadesParaAvisar.contains(contextoExecucao.idDatabase)) {
      // Busca informações do municipio
      fonteEntidades = Dados.suite.licenciamento.v1.entidades;
      dadosEntidades = fonteEntidades.busca(criterio: "id = ${contextoExecucao.idEntidade}", primeiro: true)
      
      // Aviso de erro de integração CW
      urlChat = 'https://chat.googleapis.com/v1/spaces/AAAA-UuehJE/messages?key=<REDIGIDO>&token=<REDIGIDO>';
      mensagem = "`21` Ocorreu um erro desconhecido no envio de débitos ao CW para o municipio `${dadosEntidades.nome}` com database `${contextoExecucao.idDatabase}` e entidade `${contextoExecucao.idEntidade}`, protocolo de execução `${contextoExecucao.idProtocolo}` ";
      mensagemChat = "{'text': '" + mensagem + "```" + excecao.toString()
      .expressao(~/  /).substituirPor(" ")
      .expressao(~/[,|~\\n~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|'|<|>|{|}|=|.|~|:|;|)|(|%|~\-|]/).substituirPor("") + "```'}";
      
      Http.servico(urlChat)
      .POST(mensagemChat, Http.JSON)
    }
    
    realizarAviso = false;
    suspender excecao;
  }
}