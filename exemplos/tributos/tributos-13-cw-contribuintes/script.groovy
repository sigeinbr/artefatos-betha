// Definição do contexto
idServico = 13;
urlServico = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/contribuintes/salvar';
MAX = 20;

// Parametros
pContribuinte = variaveis.idContribuinte ?: nulo

// Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
fdControle = Dados.cidadaoweb.v1.controleIntegracoes;
fdContribuintes = Dados.cidadaoweb.v1.contribuintesCw;
fdSocios = Dados.cidadaoweb.v1.sociosCw;
fdOpcoes = Dados.cidadaoweb.v1.contribuintesOpcoesCw;

// Configuração da integração
config = fdConfig.busca();
configDisponivel = "N";
configAuth = nulo;

criterioContribuintes = '';

enviarDados = { lote, controleId, idServico, dhUltimoRegistro ->
    servico = Http.servico(urlServico);
    servico.cabecalho('Content-Type', 'application/json');
    servico.cabecalho('Authorization', 'Basic ' + configAuth);

    resposta = servico.POST(lote, Http.JSON);
    sucesso = false;
    conteudo = '';
    se(resposta.ehJson()) {
        json = resposta.json();
        sucesso = json.success;
        conteudo = resposta.conteudo();
    }

    se(sucesso) {
        se (pContribuinte == nulo) {
          controleAtualizado = [id                : controleId,
                                servico           : idServico,
                                dhUltimaIntegracao: dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")];
          tentar {
            controle = fdControle.atualiza(conteudo: controleAtualizado);
          } tratar {
             esperar 1000;
             controle = fdControle.atualiza(conteudo: controleAtualizado);
          }
          
          controleId = controle.id;
        
      
          imprimir 'Integração realizada com sucesso.';
          imprimir 'Controle: ' + controleAtualizado;
          imprimir 'Resposta: ' + conteudo;
        } senao {
          imprimir 'Integração realizada com sucesso.';
        }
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

percorrer(config)  {
    configDisponivel = item.disponivel;
    configAuth = item.autorizacao;
}

se(configAuth == nulo || configAuth.vazio() || configDisponivel == "N") {
    imprimir "A configuração de integração do Cidadão Web Cloud encontra-se indisponível.";
} senao {

    // Controle de integração
    controle = fdControle.busca(criterio:"servico = " + idServico);
    controleId = nulo;
    dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);

    percorrer(controle) {
        controleId = item.id;
        dhUltimoRegistro = item.dhUltimaIntegracao;
        se(dhUltimoRegistro == nulo) {
            dhUltimoRegistro = Datas.dataHora(1900,1,1,8,0);
        }
    }

    // TRIB-95452 Adicionado um filtro alternativo, caso o envio seja feito via script de contadores CW
    se (pContribuinte == nulo) {
      imprimir "Enviando registros a partir de '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'";
      criterioContribuintes = "dhOperacao > '${dhUltimoRegistro.format("yyyy-MM-dd HH:mm:ss.SSS")}'";
    } senao{
      criterioContribuintes = 'id = ' + pContribuinte; 
    }
  
  	dados = fdContribuintes.busca(criterio: criterioContribuintes, ordenacao:"dhOperacao");
  
    loteVazio = true;
    lote = [];
    totalEnviado = 0;

    responsavel = nulo;
    dataFormatada = nulo;
    horaFormatada = nulo;
	dtObito = nulo;

  	imprimir "Iniciando processamento de contribuintes";
    dados.eachWithIndex { dado, index ->
        loteVazio = false;
        idPessoa = dado.id;
        dhUltimoRegistro = dado.dhOperacao;

        responsavel = nulo;
        se(dado.idResponsavel != 0) {
            percorrer(fdContribuintes.busca(criterio:"id = " + dado.idResponsavel)) {
                responsavel = [iPessoas: dado.idResponsavel,
                               nome: item.nome,
                               tipoPessoa: item.tipoPessoa,
                               cpf: item.cpf?:nulo,
                               cnpj: item.cnpj?:nulo,
                               desativado: item.desativado?:nulo];
            }
        }

        socios = [];
        percorrer(fdSocios.busca(criterio:"idPessoas = " + idPessoa)) {
            contribuinteSocio = [iPessoas: item.socio.idPessoas,
                                 nome: item.socio.nome,
                                 tipoPessoa: item.socio.tipoPessoa,
                                 cpf: item.socio.cpf?:nulo,
                                 cnpj: item.socio.cnpj?:nulo,
                                 desativado: item.socio.desativado?:nulo];

            socio = [socio: contribuinteSocio,
                     percentual: item.percentual];

            socios << socio;
        }

        opcoes = [];
        anosAgrup = [];
        percorrer(fdOpcoes.busca(criterio:"idPessoas = " + idPessoa, ordenacao:"ano desc")) {

            dataFormatada = nulo;
            se(item.data != nulo) {
                dataFormatada = item.data.format("yyyy-MM-dd")
            }

            horaFormatada = nulo;
            se(item.hora != nulo && !item.hora.vazio()) {
                horaFormatada = Caracteres.subTexto(item.hora, 11, 8);
            }

            opcao = [id: item.idCamposAdicionais,
                     descricao: item.titulo,
                     vl: item.valor,
                     tx: item.texto,
                     dt: dataFormatada,
                     hr: horaFormatada];

            anosAgrup = [];
            anosAgrup << opcao;

            anoAgrup = [ano: item.ano,
                        itens: anosAgrup];

            opcoes << anoAgrup;
        }

		dtObito = nulo;
		se(dado.dtObito != nulo) {
			dtObito = dado.dtObito.format("yyyy-MM-dd");
		}

        registro = [token: dado.id,
                    iPessoas: dado.idPessoas,
                    nome: dado.nome,
                    nomeFantasia: dado.nomeFantasia?:nulo,
                    tipoPessoa: dado.tipoPessoa,
                    cpf: dado.cpf?:nulo,
                    cnpj: dado.cnpj?:nulo,
                    inscrMunicipal: dado.inscricaoMunicipal?:nulo,
                    inscrEstadual: dado.inscricaoEstadual?:nulo,
                    desativado: dado.desativado,
                    porteEmpresa: dado.porteEmpresa?:nulo,
                    optanteSimples: dado.optanteSimples?:nulo,
                    responsavelDTO: responsavel,
                    email: dado.email?:nulo,
                    telefone: dado.telefone?:nulo,
                    fax: dado.fax?:nulo,
                    celular: dado.celular?:nulo,
                    numero: dado.numero?:nulo,
                    complemento: dado.complemento?:nulo,
                    apartamento: dado.apartamento?:nulo,
                    bloco: dado.bloco?:nulo,
                    cep: dado.cep?:nulo,
                    codLogradouro: dado.idLogradouros?:nulo,
                    nomeLogradouro: dado.nomeLogradouro?:nulo,
                    tipoLogradouro: dado.tipoLogradouro?:nulo,
                    nomeCondominio: dado.nomeCondominio?:nulo,
                    nomeLoteamento: dado.nomeLoteamento?:nulo,
                    codBairro: dado.idBairros?:nulo,
                    nomeBairro: dado.nomeBairro?:nulo,
                    nomeDistrito: dado.nomeDistrito?:nulo,
                    nomeCidade: dado.nomeCidade?:nulo,
                    uf: dado.uf?:nulo,
                    cartorio: dado.cartorio?:nulo,
                    contador: dado.contador?:nulo,
                    imobiliaria: dado.imobiliaria?:nulo,
					dtObito: dtObito,
                    socios: socios,
                    opcoes: opcoes];

        lote << registro;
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
            totalEnviado += lote.size();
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

      se (resposta.sucesso) {
        totalEnviado += lote.size();
      }
    }
    imprimir "Quantidade total de registros enviados ao CW: " + totalEnviado;
    // Integração dos dados
    se(loteVazio) {
        imprimir "Não foram encontrados dados para envio.";
    }

}
