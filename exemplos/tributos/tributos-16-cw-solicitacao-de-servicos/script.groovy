// Definição do contexto
idServico = 16;
urlBase = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/v3/solicitacoestaxas';
urlServico = urlBase + '/pendentes';
urlConfirmar = urlBase + '/confirmar';

//Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
guiasEmitidas = Dados.cidadaoweb.v1.guiasEmissoesCw;

FONTE_TRIBUTOS = Dados.tributos.v2;
FONTE_ARRECADACAO = Dados.arrecadacao.v1;

// Configuração da integração
config = fdConfig.busca();
configDisponivel = "N";
configAuth = nulo;

//IMPORTACOES
enumerador = importar "enumerador";

percorrer(config) {
  configDisponivel = item.disponivel;
  configAuth = item.autorizacao;
}

getMunicipio = { emissao ->
  retorno = null
  dadosMunicipios = null;
  if (emissao.codCidade) {
    dadosMunicipios = FONTE_TRIBUTOS.municipios.busca(criterio: "codigoIBGE = ${emissao.codCidade}");
  } else {
    if (emissao.nomeCidade) {
      dadosMunicipios = FONTE_TRIBUTOS.municipios.busca(criterio: "nome = '${emissao.nomeCidade}'");
    }
  }

  if (dadosMunicipios) {
    municipio = dadosMunicipios.find { it -> it.estado.uf == emissao.uf };

    if (!municipio) {
      municipio = dadosMunicipios.first();
    }

    if (municipio) {
      retorno = [id: municipio.id, descricao: municipio.nome];
    }
    if (!retorno) {
      retorno = [descricao: emissao.nomeCidade];
    }
  }
  return retorno;
}

getLogradouro = { municipio, emissao ->
  retorno = null;
  logradouro = null;
  if (emissao.codLogradouro) {
    logradouro = FONTE_TRIBUTOS.logradouros.busca(criterio: "codigo = '${emissao.codLogradouro}'", primeiro: true);
  }
  if (!logradouro) {
    nomeLogradouro = emissao.nomeLogradouro ? emissao.nomeLogradouro : emissao.nomeRua;

    if (nomeLogradouro) {
      logradouro = FONTE_TRIBUTOS.logradouros.busca(criterio: "nome = '${nomeLogradouro}' and municipioId = '${municipio.id}'", primeiro: true);

      if (!logradouro) {
        retorno = [descricao: nomeLogradouro]
      }
    }
  }
  if (logradouro) {
    retorno = [id: logradouro.id, descricao: logradouro.nome]
  }
  return retorno;
}

getBairro = { municipio, emissao ->
  retorno = null;
  bairro = null;
  if (emissao.codBairro) {
    bairro = FONTE_TRIBUTOS.bairros.busca(criterio: "codigo = ${emissao.codBairro}", primeiro: true);
  }
  if (!bairro) {
    if (emissao.nomeBairro) {
      bairro = FONTE_TRIBUTOS.bairros.busca(criterio: "nome = '${emissao.nomeBairro}' and municipioId = '${municipio.id}'", primeiro: true);
      if (!bairro) {
        retorno = [descricao: emissao?.nomeBairro]
      }
    }
  }
  if (bairro) {
    retorno = [id: bairro.id, descricao: bairro.nome]
  }
  return retorno;
}

validaDesativado = { emissao ->
  contribuinte = null;
  contribuinteSit = null;
  if (emissao.iPessoas) {
    contribuinte = FONTE_TRIBUTOS.contribuintes.busca(criterio: "codigo = '${emissao.iPessoas}'", primeiro: true);
  }
  cpfCnpj = emissao.cpf ?: emissao.cnpj;
  if (!contribuinte) {
    if (cpfCnpj) {
      contribuinte = FONTE_TRIBUTOS.contribuintes.busca(criterio: "cpfCnpj = '${cpfCnpj}'", primeiro: true);
    }
    if (!contribuinte) {
      contribuinte = FONTE_TRIBUTOS.contribuintes.busca(criterio: "nome = '${emissao.nome}'", primeiro: true);
    }
  }
  
  if(contribuinte){
    contribuinteSit = contribuinte.situacao;
    if (contribuinteSit.valor == 'DESATIVADO') {
      suspender "O contribuinte ${emissao.nome} da solicitação ${emissao.iSolicitacoesTaxas} já existe no tributos porém não está ativo."
    }
  }

}


getContribuinte = { emissao ->
  retorno = null;
  contribuinte = null;
  pessoa = emissao.pessoa ?: emissao.contribuinte
  if (pessoa.iPessoas) {
    contribuinte = FONTE_TRIBUTOS.contribuintes.busca(criterio: "codigo = '${pessoa.iPessoas}' and situacao = 'ATIVADO'", primeiro: true);
  }
  if (!contribuinte) {
    cpfCnpj = pessoa.cpf ?: pessoa.cnpj;
    if (!contribuinte) {
      if (cpfCnpj) {
        contribuinte = FONTE_TRIBUTOS.contribuintes.busca(criterio: "cpfCnpj = '${cpfCnpj}' and situacao = 'ATIVADO'", primeiro: true);
      }
      if (!contribuinte) {
        contribuinte = FONTE_TRIBUTOS.contribuintes.busca(criterio: "nome = '${pessoa.nome.trim()}' and situacao = 'ATIVADO'", primeiro: true);
      }
    }
  }
  if (contribuinte) {
    retorno = [id: contribuinte.id, nome: contribuinte.nome, cpfCnpj: contribuinte.cpfCnpj, tipoPessoa: enumerador.converter(contribuinte.tipoPessoa).valor]
  }

  if (!contribuinte) {

    validaDesativado(pessoa);

    pessoaEnderecos = []
    municipio = getMunicipio(pessoa);
    pessoaEnderecos << [
      logradouro: getLogradouro(municipio, pessoa),
      municipio : municipio,
      bairro    : getBairro(municipio, pessoa),
      numero    : pessoa.numero,
      principal : "SIM",
    ]

    retorno = [
      nome           : pessoa.nome,
      tipoPessoa     : pessoa.tipoPessoa == 'J' ? 'JURIDICA' : 'FISICA',
      cpfCnpj        : cpfCnpj,
      situacao       : 'ATIVADO',
      pessoaEnderecos: pessoaEnderecos
    ]
  }
  return retorno;
}

getReceita = { receita ->
  retorno = null;
  
  if (receita) {
    if (receita.codReceita) {
      retorno = FONTE_TRIBUTOS.creditosTributarios.receitas.busca(criterio: "id = ${receita.codReceita}", primeiro: true)
    } else {
      retorno = FONTE_TRIBUTOS.creditosTributarios.receitas.busca(criterio: "iReceita = ${receita.codOrig}", primeiro: true)
    }
    
    if (!retorno) {
      retorno = FONTE_TRIBUTOS.creditosTributarios.receitas.busca(criterio: "receita.descricao = '${receita.nome.trim()}'", primeiro: true)
    }
  }
  
  return retorno;
}

getIndexador = {
  return FONTE_TRIBUTOS.indexadores.busca(criterio: "tipo = 'MOEDA_DO_PAIS'", primeiro: true)
}

getReceitas = { emissao ->
    receitasAgrupadas = [:]

    percorrer(emissao.bases) { base ->
        receita = getReceita(base.receita)
        if (!receita) {
            suspender "Não foi possível identificar a receita ${base.receita.nome} da solicitação ${emissao.iSolicitacoesTaxas}"
        }

        quantidade = base.quantidade == nulo || base.quantidade < 1 ? 1 : base.quantidade;
        valorLancado = base.valor * quantidade
        receitaId = receita.id

        se(!receitasAgrupadas[receitaId]) {
            receitasAgrupadas[receitaId] = [
                    valorLancado        : valorLancado,
                    valorDesconto       : 0,
                    creditoTributarioRec: [id: receita.id, descricao: receita.receita.descricao]
            ]
        } senao {
            receitasAgrupadas[receitaId].valorLancado = receitasAgrupadas[receitaId].valorLancado + valorLancado
        }
    }

    return receitasAgrupadas.values().toList()
}


fonteAgrupamentos = Dados.tributos.v2.agrupamentos;

getAgrupamento = { emissao ->
  retorno = null;
  if (emissao.tipoServ?.descricao) {
    retorno = FONTE_TRIBUTOS.agrupamentos.busca(criterio: "cadastro = 'RECEITAS_DIVERSAS' and descricao = '${emissao.tipoServ.descricao}' and desativado = 'N'", primeiro: true)
  }
  return retorno;
}

getReceitaDiversa = { emissao ->
  tipoServico = getAgrupamento(emissao);
  agrupamento = null;
  if (tipoServico) {
    agrupamento = [id: tipoServico.id, descricao: tipoServico.descricao]
  }
  return [
    agrupamento       : agrupamento,
    comentarioServico : emissao.infoAdicionais,
    dataReceitaDiversa: emissao.dtSolicitacao,
    descricaoServico  : emissao.infoAdicionais
  ]
}

getReceitaDiversaLanctos = { emissao ->
  return [dataCriacao     : emissao.dtSolicitacao,
          intervaloVenctos: 'DIAS',
          observacao      : emissao.infoAdicionais,
          qtdDiasMeses    : emissao.tipoServ.nroDiasVcto,
          qtdParcelas     : 1]
}

se(configAuth == nulo || configAuth.vazio() || configDisponivel == "N") {
  imprimir "A configuração de integração do Cidadão Web Cloud encontra-se indisponível.";
} senao {

  servico = Http.servico(urlServico);
  servico.cabecalho('Content-Type', 'application/json');
  servico.cabecalho('Authorization', 'Basic ' + configAuth);

  resposta = servico.POST('{}', Http.JSON);
  se(resposta.ehJson() && resposta.codigo() == 200) {
    jsonLote = resposta.json();
    lote = jsonLote.data;
    percorrer(lote) { emissao ->
      imprimir emissao
      tentar {
        receitas = getReceitas(emissao);
        indexadores = getIndexador();
        receita = getReceita(emissao.bases.get(0).receita)
        guiaEmitida = [guia: [ano                 : emissao.dtSolicitacao.esquerda(4),
                              complementar        : 'NAO',
                              contribuinte        : getContribuinte(emissao),
                              creditoTributario   : [id: receita.creditoTributario.id, descricao: receita.creditoTributario.descricao],
                              dataVcto            : emissao.dtVencimento,
                              dataCredito         : emissao.dtSolicitacao,
                              guiaId              : emissao.iSolicitacoesTaxas,
                              indexador           : [id: indexadores.id, descricao: indexadores.nome],
                              nroBaixa            : emissao.numeroBaixa,
                              nroParcela          : 1,
                              receitas            : getReceitas(emissao),
                              receitaDiversa      : getReceitaDiversa(emissao),
                              receitaDiversaLancto: getReceitaDiversaLanctos(emissao),
                              referente           : [detalhe: "GERADO IMPORT"]
        ]]

        imprimir guiaEmitida;

        FONTE_ARRECADACAO.gerarGuiaTemporaria.cria(conteudo: guiaEmitida);

        servicoConfirmar = Http.servico(urlConfirmar);
        servicoConfirmar.cabecalho('Content-Type', 'application/json');
        servicoConfirmar.cabecalho('Authorization', 'Basic ' + configAuth);
        respostaConfirmar = servicoConfirmar.POST('{"iSolicitacoesTaxas": ' + emissao.iSolicitacoesTaxas + '}', Http.JSON);
        se(respostaConfirmar.codigo() != 200) {
          imprimir '=======================================================';
          imprimir 'Erro ao confirmar guia no cidadão web.';
          imprimir emissao;
          imprimir respostaConfirmar.conteudo();
          imprimir '=======================================================';
        }
      } tratar {
        imprimir '=======================================================';
        imprimir 'Erro ao gera a guia no tributos.';
        imprimir '{emissao: ' + emissao + '}'
        imprimir excecao;
      }
    }
  } senao {
    imprimir 'Não foi possível verificar os registros pendentes [Status: ' + resposta.codigo() + ']';
    imprimir resposta.conteudo();
  }
}

