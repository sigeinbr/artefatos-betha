// Definição do contexto
idServico = 4;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/bcis/salvar';
MAX = 50;
anoAtual = Datas.hoje().ano;
pendenteEnviarProdutoCartesianoNovoAno = false;

//Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdBoletins = Dados.cidadaoweb.v1.boletinsCadastraisCw;

// Configuração da integração
config = fdConfig.busca(primeiro: true);
configDisponivel = config?.disponivel;
configAuth = config?.autorizacao;

enviarLote = { loteParam, controleIdParam, dhUltimoRegistroParam ->
  imprimir 'Tamanho do lote -> ' + lote.size();

  servico = Http.servico(urlServico);
  servico.cabecalho('Content-Type', 'application/json');
  servico.cabecalho('Authorization', 'Basic ' + configAuth);

  resposta = servico.POST(loteParam, Http.JSON);
  sucesso = true;
  se (resposta.ehJson()) {
    json = resposta.json();
    sucesso = json.success;
  }

  se (sucesso) {
    controleAtualizado = [
      id: controleIdParam,
      servico: idServico,
      dhUltimaIntegracao: dhUltimoRegistroParam.format("yyyy-MM-dd HH:mm:ss.SSS")
    ];
    controle = fdControle.atualiza(conteudo: controleAtualizado);
    controleId = controle?.id;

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
  controle = fdControle.busca(criterio:"servico = " + idServico, primeiro: true);
  controleId = controle?.id;
  dhUltimoRegistro = controle?.dhUltimaIntegracao;
  se(dhUltimoRegistro == nulo || dhUltimoRegistro.ano < anoAtual) {
    dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);
    pendenteEnviarProdutoCartesianoNovoAno = true;
  }

  // Consulta na fonte de dados e montagem dos lotes
  dados = fdBoletins.busca(
    criterio: "cadastro = 'I' and dhOperacao > '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'",
    ordenacao: "dhOperacao,id"
  ).collect { it };

  loteVazio = true;
  lote = [];

  iItensPai = nulo;
  codItem = nulo;
  codItemPai = nulo;

  count = 0;
  imprimir "BCIs: ${dados.size()}"

  dados.findAll { it.anoFinal >= anoAtual }.eachWithIndex { dado, index ->

    loteVazio = false;
    dhUltimoRegistro = dado.dhOperacao

    iItensPai = dado.idCamposAdicionais ?: nulo;
    codItem = dado.codCaracteristica ?: nulo;
    codItemPai = dado.codCaracteristicaPai ?: nulo;

    anoAtualSafe = dado.anoInicial > anoAtual ? dado.anoInicial : anoAtual;

    (dado.anoInicial..anoAtualSafe).each { ano ->
      count += 1;

      registro = [
        token: dado.id,
        iItens: dado.id,
        codItem: codItem,
        iItensPai: iItensPai,
        codItemPai: codItemPai,
        tipo: dado.tipo,
        iAnos: ano,
        descricao: dado.titulo,
        abrev: dado.simbolo,
        ordem: dado.ordem,
        predial: dado.tipoUnidade,
        calculo: 'N',
        edificio: dado.compartCondominios
      ];

      lote << registro;

      imprimir "Registro: $count -- id: $dado.id -- ano: $ano -- item: $codItem -- $dado.titulo";

      se (lote.size() == MAX) {
        enviarLote(lote, controleId, dhUltimoRegistro);
        lote = [];
      }
    }
  }

  se (lote.isEmpty() == false) {
    enviarLote(lote, controleId, dhUltimoRegistro);
    lote = [];
  }

  se (pendenteEnviarProdutoCartesianoNovoAno && dhUltimoRegistro.ano < anoAtual) {
    controleAtualizado = [
      id: controleId,
      servico: idServico,
      dhUltimaIntegracao: Datas.hoje()
    ];
    controle = fdControle.atualiza(conteudo: controleAtualizado);
    imprimir 'Integração realizada com sucesso.';
    imprimir 'Controle: ' + controleAtualizado;
  }

  // Integração dos dados
  se (loteVazio) {
    imprimir "Não foram encontrados dados para envio.";
  }
}