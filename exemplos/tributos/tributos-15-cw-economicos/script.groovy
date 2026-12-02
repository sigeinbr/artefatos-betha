// Definição do contexto
idServico = 15;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/economicos/salvar';
MAX = 5;

// Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdEconomicos = Dados.cidadaoweb.v1.economicosCw;
fdEconomicosMov = Dados.cidadaoweb.v1.economicosMovCw;
fdEconomicosOpcoes = Dados.cidadaoweb.v1.economicosOpcoesCw;
fdEconomicosAtiv = Dados.cidadaoweb.v1.economicosAtivCw;
fdEconomicosAtivOpc = Dados.cidadaoweb.v1.economicosAtivOpcCw;
fdEconomicosHorarios = Dados.cidadaoweb.v1.horariosCw;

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
        id                : controleId,
        servico           : idServico,
        dhUltimaIntegracao: dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")
      ];
      controle = fdControle.atualiza(conteudo: controleAtualizado);
      controleId = controle.id;

      percorrer(lote) { item ->
        Cache.adicionar(item.token + '', item.token, 1.horas);
      }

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

se (configAuth == nulo || configAuth.vazio() || configDisponivel == "N") {
  imprimir "A configuração de integração do Cidadão Web Cloud encontra-se indisponível.";
} senao {

  // Controle de integração
  controle = fdControle.busca(criterio: "servico = " + idServico);
  controleId = nulo;
  dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);

  percorrer(controle) {
      controleId = item.id;
      dhUltimoRegistro = item.dhUltimaIntegracao;
      se (dhUltimoRegistro == nulo) {
          dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);
      }
      se (dhUltimoRegistro > Datas.hoje()) {
          dhUltimoRegistro = Datas.hoje();
      }
  }
  imprimir "Enviando registros a partir de $dhUltimoRegistro";

  // Consulta na fonte de dados e montagem dos lotes
  dados = fdEconomicos.busca(criterio: "dhOperacao > '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'", ordenacao: "dhOperacao,id");

  loteVazio = true;
  lote = [];
  idEconomico = nulo;
  opcoesDoAnoOrfao = true;
  opcoesDoAno = nulo;
  opcoes = nulo;
  iterado = false;
  ultimoAno = 0;
  anoAgrupado = nulo;
  isPrincipal = nulo;
  horario = nulo;
  entrada = nulo;
  saidaInt = nulo;
  entradaInt = nulo;
  saida = nulo;

  dados.eachWithIndex { dado, index ->
    idEconomico = dado.idEconomico;
    loteVazio = false;
    dhUltimoRegistro = dado.dhOperacao;

    se (dhUltimoRegistro > Datas.hoje()) {
        dhUltimoRegistro = Datas.hoje();
    }

    imovel = nulo;
    mov = nulo;
    pessoaImovel = nulo;
    situacaoEconomico = dado.situacao;

    // TRIB-94865 -  enviar todas as situações do econômico
    /*
    se(dado.situacao == 'E'){
    	situacaoEconomico = 'G';
    }

    se(dado.situacao == 'G'){
    	situacaoEconomico = 'E';
    }

    se(dado.situacao == 'A'){
    	situacaoEconomico = 'I';
    }
*/

    se (dado.imovel.id != 0) {
      pessoaImovel = [
        iPessoas  : dado.pessoaImovel.idPessoas,
        nome      : dado.pessoaImovel.nome,
        tipoPessoa: dado.pessoaImovel.tipoPessoa,
        cpf       : dado.pessoaImovel.cpf,
        cnpj      : dado.pessoaImovel.cnpj,
        desativado: dado.pessoaImovel.desativado
      ];

      imovel = [
        iImoveis  : dado.imovel.idImovel,
        rural     : dado.imovel.rural,
        unidade   : dado.imovel.unidade,
        pessoa    : pessoaImovel,
        desativado: dado.imovel.desativado
      ];
    }
    dataInicio = dado.dtInicioAtiv.format("yyyy-MM-dd");
    ecoMov = [];
    percorrer (fdEconomicosMov.busca(criterio: "idEconomico = " + dado.id)) { mov ->
      movimentacao = [
        iEconomicosMov: mov.id,
        iEconomicos   : idEconomico,
        requerimento  : mov.requerimento,
        descricao     : mov.descricao,
        dtInicio      : mov.data.format("yyyy-MM-dd"),
        tipo          : mov.tipo
      ];

      se (movimentacao.tipo == 'I') {
        dataInicio = movimentacao.dtInicio;
      }

      ecoMov << movimentacao;
    }

    ecoAux = [];
    cnaePrincipal = false;
    percorrer(fdEconomicosAtiv.busca(criterio: "idEconomico = $dado.id")) { ativ ->

      se (ativ.tipo == "C" && ativ.principal == "S") {
          cnaePrincipal = true;
      }

      opcoes = [];

      percorrer(fdEconomicosAtivOpc.busca(criterio: "idEconomico = $dado.id")) { atop ->

        dataFormatada = nulo;
        se (atop.data != nulo) {
          dataFormatada = atop.data.format("yyyy-MM-dd");
        }

        dataBsFormatada = nulo;
        se (atop.dtBase != nulo) {
          dataBsFormatada = atop.dtBase.format("yyyy-MM-dd");
        }

        horaFormatada = nulo;
        se (atop.hora != nulo && !atop.hora.vazio()) {
          horaFormatada = Caracteres.subTexto(atop.hora, 11, 8);
        }

        se (atop.tipoOrig == 'B') {
          vvt = atop.valor ?: 0;
        }

        se (atop.tipoOrig == 'G') {
          vvc = atop.valor ?: 0;
        }

        opcao = [
          iItem     : atop.idCamposAdicionais ?: nulo,
          idPai     : atop.idCamposAdicionaisPai ?: nulo,
          codItem   : atop.codCaracteristica ?: nulo,
          codItemPai: atop.codCaracteristicaPai ?: nulo,
          tipo      : atop.tipo ?: nulo,
          vl        : atop.valor ?: nulo,
          tx        : atop.texto ?: nulo,
          dt        : dataFormatada,
          hr        : horaFormatada,
          dtBs      : dataBsFormatada
        ];

        opcoes << opcao;
      }

      atividade = [
        codMascara        : nulo,
        descricaoAtividade: ativ.descricaoAtividade,
        emAtividade       : ativ.emAtividade,
        enquadrado        : nulo,
        iAtividades       : ativ.identificador,
        iEconomicos       : idEconomico,
        iSequencial       : ativ.codSequencial,
        principal         : ativ.principal,
        tipo              : ativ.tipo
        // , opcoes            : opcoes ?: nulo
      ];

      ecoAux << atividade;
    }

    ecoAtiv = [];
    percorrer(ecoAux) { ativAux ->
      isPrincipal = ativAux.principal;

      se (cnaePrincipal && ativAux.tipo == "S") {
        isPrincipal = "N";
      }

      atividade = [
        codMascara        : ativAux.codMascara,
        descricaoAtividade: ativAux.descricaoAtividade,
        emAtividade       : ativAux.emAtividade,
        enquadrado        : nulo,
        iAtividades       : ativAux.iAtividades,
        iEconomicos       : idEconomico,
        iSequencial       : ativAux.iSequencial,
        principal         : isPrincipal,
        opcoes            : ativAux.opcoes ?: nulo,
        tipo              : ativAux.tipo // Incluído para identificar se a atividade é uma CNAE (C) ou um item da lista de serviço (S)
      ];


      ecoAtiv << atividade;
    }

    contribuinte = [
      iPessoas  : dado.pessoa.idPessoas,
      nome      : dado.pessoa.nome,
      tipoPessoa: dado.pessoa.tipoPessoa,
      cpf       : dado.pessoa.cpf,
      cnpj      : dado.pessoa.cnpj,
      desativado: dado.pessoa.desativado
    ];

    se (dado.contador.idPessoas != 0) {
      contador = [
        iPessoas  : dado.contador.idPessoas,
        nome      : dado.contador.nome,
        tipoPessoa: dado.contador.tipoPessoa,
        cpf       : dado.contador.cpf,
        cnpj      : dado.contador.cnpj,
        desativado: dado.contador.desativado
      ];
    } senao {
      contador = [];
    }

    opcoes = [];
    dadosOpcoes = fdEconomicosOpcoes.busca(criterio: "idEconomico = $dado.id", ordenacao: "ano,id desc");

    dadosOpcoes.groupBy { it.ano }.each { ano, dadosOpcoesPorAno ->

      opcoesDoAno = [];

      dadosOpcoesPorAno.each { dadoOpcao ->
        dataFormatada = nulo;
        se (dadoOpcao.data != nulo) {
          dataFormatada = dadoOpcao.data.format("yyyy-MM-dd")
        }

        dataBsFormatada = nulo;
        se (Datas.ano(dadoOpcao.dtBase) > 1800) {
          dataBsFormatada = dadoOpcao.dtBase.format("yyyy-MM-dd");
        }

        horaFormatada = nulo;
        se (dadoOpcao.hora != nulo && !dadoOpcao.hora.vazio()) {
          horaFormatada = Caracteres.subTexto(dadoOpcao.hora, 11, 8);
        }

        se (dadoOpcao.tipoOrig == 'B') {
          vvt = dadoOpcao.valor ?: 0;
        }

        se (dadoOpcao.tipoOrig == 'G') {
          vvc = dadoOpcao.valor ?: 0;
        }
         se (dadoOpcao.tipoOrig == 'A') {
          areatexto = Dados.tributos.v2.economico.camposAdicionais.busca(criterio: "id = ${dadoOpcao.id}",parametros:["idEconomico":dadoOpcao.idEconomico], primeiro: true)
        tx = areatexto.areaTexto ?: nulo
        }senao{
          tx = dadoOpcao.texto ?: nulo
        }

        se (dadoOpcao.idCamposAdicionais != nulo && dadoOpcao.idCamposAdicionais > 0) {
          opcao = [
            id        : dadoOpcao.idCamposAdicionais ?: nulo,
            idPai     : dadoOpcao.idCamposAdicionaisPai ?: nulo,
            codItem   : dadoOpcao.codCaracteristica ?: nulo,
            codItemPai: dadoOpcao.codCaracteristicaPai ?: nulo,
            tipo      : dadoOpcao.tipo ?: nulo,
            vl        : dadoOpcao.valor ?: nulo,
            tx        : tx,
            dt        : dataFormatada,
            hr        : horaFormatada,
            dtBs      : dataBsFormatada
          ];

          opcoesDoAno << opcao;
        }
      }

      opcoes << [
        ano  : ano,
        itens: opcoesDoAno
      ];
    }

   	percorrer(fdEconomicosHorarios.busca(criterio: "id = $dado.horario.id")) { hor ->

    horario = [];
    se (hor.id != 0) {
      horario = [
        iHorarios: hor.id,
        descricao: hor.descricao
      ];
    	}
    }

    registro = [
      token          : dado.id,
      apto           : dado.apto ?: nulo,
      bloco          : dado.bloco ?: nulo,
      cep            : dado.cep ?: nulo,
      codBairro      : dado.codBairro ?: nulo,
      codLogradouro  : dado.codLogradouro ?: nulo,
      complemento    : dado.complemento ?: nulo,
      contador       : contador ?: nulo,
      declaracoesPend: nulo,
      dtInicioAtiv   : dataInicio,
      horario        : horario ?: nulo,
      iEconomicos    : idEconomico,
      imovel         : imovel ?: nulo,
      microemp       : nulo,
      nomeBairro     : dado.nomeBairro ?: nulo,
      nomeCidade     : dado.nomeCidade ?: nulo,
      nomeCondominio : dado.nomeCondominio ?: nulo,
      nomeDistrito   : dado.nomeDistrito ?: nulo,
      nomeLogradouro : dado.nomeLogradouro ?: nulo,
      nomeLoteamento : dado.nomeLoteamento ?: nulo,
      numero         : dado.numero ?: nulo,
      pessoa         : contribuinte,
      principal      : dado.principal ?: nulo,
      situacao       : situacaoEconomico,
      tipo           : dado.tipo ?: nulo,
      tipoCadastro   : dado.tipoCadastro ?: nulo,
      tipoLogradouro : dado.tipoLogradouro ?: nulo,
      uf             : dado.uf ?: nulo,
      codOrig        : dado.codOrig ?: nulo,
      movimentacoes  : ecoMov ?: nulo,
      atividades     : ecoAtiv ?: nulo,
      opcoes         : opcoes ?: nulo
    ];

    lote << registro;
    imprimir "Registro: $index -  Id: $dado.id";

    se ((index > 0 && index % MAX == 0)) {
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

  se (lote.isEmpty() == false) {
    resposta = enviarDados(lote, controleId, idServico, dhUltimoRegistro);
    se (!resposta.sucesso) {
      imprimir 'Tentando reenviar os dados em 2 segundos';
      esperar 2000;
      enviarDados(lote, controleId, idServico, dhUltimoRegistro);
    }
  }
  // Integração dos dados
  se (loteVazio) {
    imprimir "Não foram encontrados dados para envio.";
  }
}
