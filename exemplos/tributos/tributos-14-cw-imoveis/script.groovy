enumerador = importar "enumerador";

// Definição do contexto
idServico = 14;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/imoveis/salvar';
MAX = 3;

// Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdImoveis = Dados.cidadaoweb.v1.imoveisCw;
fdImoveisResp = Dados.cidadaoweb.v1.imoveisResponsaveisCw;
fdImoveisOpcoes = Dados.cidadaoweb.v1.imoveisOpcoesCw;
fdImoveisCorresp = Dados.cidadaoweb.v1.imoveisCorresponsaveisCw;
configImobiliarias = Dados.tributos.v2.configuracoesImobiliarias;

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
    controleAtualizado = [id: controleId,
                          servico: idServico,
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
    sucesso: sucesso,
    conteudo: conteudo
  ];
}


se(configAuth == nulo || configAuth.vazio() || configDisponivel == "N") {
  imprimir "A configuração de integração do Cidadão Web Cloud encontra-se indisponível.";
} senao {
  // Controle de integração
  controle = fdControle.busca(criterio:"servico = " + idServico, primeiro: true);
  controleId = controle?.id;
  dhUltimoRegistro = controle?.dhUltimaIntegracao;
  se(dhUltimoRegistro == nulo) {
    dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);
  }
  imprimir "Enviando registros a partir de $dhUltimoRegistro";

  // Consulta na fonte de dados e montagem dos lotes
  dados = fdImoveis.busca(criterio:"dhOperacao > '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'", ordenacao: "dhOperacao,id");

  loteVazio = true;
  lote = [];

  iImoveis = nulo;
  inscricaoImobiliaria = '';
  pessoa = nulo;
  responsaveis = nulo;
  id = nulo;
  opcoes = nulo;
  iterado = false;
  ultimoAno = 0;
  opcoesDoAnoOrfao = true;
  opcoesDoAno = nulo;
  anoAgrupado = nulo;
  vvt = 0;
  vvc = 0;

  dados.eachWithIndex { dado, index ->
    loteVazio = false;
    corresponsavel = nulo;
    corresponsaveis = nulo;
    iImoveis = dado.id;
    dhUltimoRegistro = dado.dhOperacao;

    inscricaoImobiliaria = dado.inscricaoFormatada;

    pessoa = [iPessoas: dado.pessoa.idPessoas,
              nome: dado.pessoa.nome,
              tipoPessoa: dado.pessoa.tipoPessoa,
              cpf: dado.pessoa.cpf?:nulo,
              cnpj: dado.pessoa.cnpj?:nulo,
              desativado: dado.pessoa.desativado?:nulo];

    responsaveis = [];
    percorrer(fdImoveisResp.busca(criterio:"iImoveis = " + iImoveis)) {
      contribuinteResp = [iPessoas: item.responsavel.idPessoas,
                          nome: item.responsavel.nome,
                          tipoPessoa: item.responsavel.tipoPessoa,
                          cpf: item.responsavel.cpf?:nulo,
                          cnpj: item.responsavel.cnpj?:nulo,
                          desativado: item.responsavel.desativado?:nulo];

      responsavel = [responsavel: contribuinteResp,
                     percentual: item.percentual];

      responsaveis << responsavel;
    }

    se (dado.corresponsavel != null && dado.corresponsavel.id > 0) {
      corresponsavel = [iPessoas: dado.corresponsavel.idPessoas,
                        nome: dado.corresponsavel.nome,
                        tipoPessoa: dado.corresponsavel.tipoPessoa,
                        cpf: dado.corresponsavel.cpf?:nulo,
                        cnpj: dado.corresponsavel.cnpj?:nulo,
                        desativado: dado.corresponsavel.desativado?:nulo]
      
      corresponsaveis = []     
      countCorresp = 0

      corresp = fdImoveisCorresp.busca(criterio: "iImoveis = " + dado.id)
      corresp.eachWithIndex{ dadoCorresp, indexCorresp ->
        // Validação do corresponsável principal
        isPrincipal = (dado.corresponsavel.idPessoas == dadoCorresp.corresponsavel.idPessoas)
        
        // Validação das datas
        inicioTitularidade = nulo;
        se(dadoCorresp.inicioTitularidade != nulo) {
          inicioTitularidade = dadoCorresp.inicioTitularidade.format("yyyy-MM-dd")
        }
        
        fimTitularidade = nulo;
        se (dadoCorresp.fimTitularidade != nulo) {
          fimTitularidade = dadoCorresp.fimTitularidade.format("yyyy-MM-dd")
        }
        
        corresponsaveis << [
          iImoveis: dado.idImovel,
          corresponsavel: [
            cpf: dadoCorresp.corresponsavel.cpf?:nulo,
            cnpj: dadoCorresp.corresponsavel.cnpj?:nulo,
            desativado: dadoCorresp.corresponsavel.desativado?:nulo,
            iPessoas: dadoCorresp.corresponsavel.idPessoas,
            nome: dadoCorresp.corresponsavel.nome,
            tipoPessoa: dadoCorresp.corresponsavel.tipoPessoa
          ],
          dtIniTitularidade: inicioTitularidade,
          dtFimTitularidade: fimTitularidade,
          principal: isPrincipal ? "S" : "N"
        ]

        countCorresp += 1
      }
    }

    opcoes = [];
    opcoesDoAno = [];
    dadosOpcoes = fdImoveisOpcoes.busca(criterio:"idImoveis = $iImoveis").collect{ item-> item }
    .sort {item -> item.ano} .groupBy { item -> item.ano }

    dadosOpcoes.each { ano, opcoesGroup ->
      opcoesDoAno = [];
      opcoesGroup.each { itemOp ->
        dataFormatada = nulo;
        se(itemOp.data != nulo) {
          dataFormatada = itemOp.data.format("yyyy-MM-dd")
        }

        horaFormatada = nulo;
        se(itemOp.hora != nulo && !itemOp.hora.vazio()) {
          horaFormatada = Caracteres.subTexto(itemOp.hora, 11, 8);
        }

        se(itemOp.tipoOrig == 'B') {
          vvt = itemOp.valor?:0;
        }

        se(itemOp.tipoOrig == 'G') {
          vvc = itemOp.valor?:0;
        }

        se (itemOp.idCamposAdicionais != nulo && itemOp.idCamposAdicionais > 0) {
          opcoesDoAno << [
            id: itemOp.idCamposAdicionais?:nulo,
            idPai: itemOp.idCamposAdicionaisPai?:nulo,
            descricao: itemOp.titulo?:nulo,
            codItem: itemOp.codCaracteristica?:nulo,
            codItemPai: itemOp.codCaracteristicaPai?:nulo,
            tipo: itemOp.tipo?:nulo,
            vl: itemOp.valor?:nulo,
            tx: itemOp.texto?:nulo,
            dt: dataFormatada,
            hr: horaFormatada
          ];
        }
      }

      opcoesDoAno = opcoesDoAno.unique()
      opcoes << [
        ano: ano,
        itens: opcoesDoAno
      ];
    }
    registro = [
      token: dado.id,
      iImoveis: dado.idImovel,
      codOrig: dado.codOrig?:nulo,
      englobaCom: dado.englobaCom?:nulo,
      pessoa: pessoa,
      corresponsavel: corresponsavel,
      corresponsaveis: corresponsaveis,
      matricula: dado.matricula?:nulo,
      rural: dado.rural?:nulo,
      desativado: dado.desativado?:nulo,
      setorImovel: dado.setor?:nulo,
      quadra: dado.quadra?:nulo,
      lote: dado.lote?:nulo,
      campo1: dado.campo1?:nulo,
      campo2: dado.campo2?:nulo,
      campo3: dado.campo3?:nulo,
      campo4: dado.campo4?:nulo,
      campo5: dado.campo5?:nulo,
      campo6: dado.campo6?:nulo,
      campo7: dado.campo7?:nulo,
      unidade: dado.unidade,
      inscricaoImobiliaria: inscricaoImobiliaria,
      inscricaoIncra: dado.inscricaoIncra?:nulo,
      denominacao: dado.denominacao?:nulo,
      inscAnt: dado.inscricaoAnterior?:nulo,
      codLogradouro: dado.iLogradouros?:nulo,
      nomeLogradouro: dado.nomeLogradouro?:nulo,
      tipoLogradouro: dado.tipoLogradouro?:nulo,
      numero: dado.numero?:nulo,
      bloco: dado.bloco?:nulo,
      apto: dado.apartamento?:nulo,
      complemento: dado.complemento?:nulo,
      codBairro: dado.iBairros?:nulo,
      nomeBairro: dado.nomeBairro?:nulo,
      nomeCondominio: dado.nomeCondominio?:nulo,
      nomeLoteamento: dado.nomeLoteamento?:nulo,
      nomeDistrito: dado.nomeDistrito?:nulo,
      cep: dado.cep?:nulo,
      secao: dado.iSecoes?:nulo,
      lado: nulo,
      iImobiliarias: dado.idPessoaImob?:nulo,
      vlVenalTerreno: vvt,
      vlVenalConstrucao: vvc,
      itbiPendente: nulo,
      responsaveis: responsaveis,
      opcoes: opcoes,
      cib: dado.cib?:nulo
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
      resposta = enviarDados(lote, controleId, idServico, dhUltimoRegistro);
    }
  }

  // Integração dos dados
  se (loteVazio) {
    imprimir "Não foram encontrados dados para envio.";
  }
}