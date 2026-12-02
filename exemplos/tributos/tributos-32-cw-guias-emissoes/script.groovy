// Definição do contexto
idServico = 32;
urlBase = 'https://e-gov.betha.com.br/arrecadacao-services/rest/integracoes/v11/guiascw';
urlCount = urlBase + '/pendentes/total';
urlServico = urlBase + '/pendentesCloud/semConfirmar';
urlConfirmar = urlBase + '/confirmar';
urlErro = urlBase + '/registrarFalha';

//Configuração das fontes de dados
fdConfig = Dados.cidadaoweb.v1.configIntegracoes;
guiasEmitidas = Dados.cidadaoweb.v1.guiasEmissoesCw;
fonteBancos = Dados.pessoal.v2.bancos;

// Configuração da integração
config = fdConfig.busca();
configDisponivel = "N";
configAuth = nulo;

percorrer(config)  {
  imprimir item;
  configDisponivel = item.disponivel;
  configAuth = item.autorizacao;
}

se (configAuth == nulo || configAuth.vazio() || configDisponivel == "N") {
  imprimir "A configuração de integração do Cidadão Web Cloud encontra-se indisponível.";
} senao {
  tentar {
    // Verifica se existem registros pendentes de recebimento
    servico = Http.servico(urlCount);
    servico.cabecalho('Content-Type', 'application/json');
    servico.cabecalho('Authorization', 'Basic ' + configAuth);
    resposta = servico.GET();

    se (resposta.ehJson() && resposta.codigo() == 200) {
      imprimir 'JSON: ' + resposta.json();
      imprimir 'Conteúdo: ' + resposta.conteudo();

      json = resposta.json();
      qtdPendentes = json.data;
      imprimir 'qtdPendentes: ' + qtdPendentes;
      se (qtdPendentes > 0) {
        servico = Http.servico(urlServico);
        servico.cabecalho('Content-Type', 'application/json');
        servico.cabecalho('Authorization', 'Basic ' + configAuth);

        nroRequisicoes =  (qtdPendentes / 20).setScale(0, BigDecimal.ROUND_CEILING);

        percorrer(1..nroRequisicoes) {
          imprimir 'Requisição: ' + item;
          resposta = servico.POST('{}', Http.JSON);
          se (resposta.ehJson() && resposta.codigo() == 200) {
            imprimir 'JSON: ' + resposta.json();
            jsonLote = resposta.json();
            lote = jsonLote.data;
            percorrer (lote) { emissao->
              tentar {
                convenio = emissao?.idConvenios ?: 0;
                agencia = emissao?.idAgencias ?: 0;
                codigoBarras = emissao?.codigoBarra ?: emissao?.numeroBaixa;
                nossoNumero = emissao?.nossoNumero ?: emissao?.numeroBaixa;
                valor = emissao?.valor ?: 0;
                banco = emissao?.codBanco;
                
                se (banco != null) {
                  filtroBancos = "numeroBanco = '" + banco +"'";

				  dadosBancos = fonteBancos.busca(criterio: filtroBancos)

				  percorrer (dadosBancos) { itemBancos ->
					banco = itemBancos.id;
				  }
                  
                } senao {
                  banco = 0;
                }

                guia = [
                  numeroBaixa			 : emissao.numeroBaixa,
                  codDebito				 : emissao.codDebito,
                  codDivida				 : emissao.codDivida,
                  codRefis				 : emissao.codRefis,
                  codAcordo				 : emissao.codAcordo,
                  idParcelamentoParcelas : emissao.identificadorUnicoParcelamento,
                  codRecurso			 : emissao.codRecurso,
                  codigoBarra			 : codigoBarras,
                  codOrig				 : emissao.codOrig,
                  dtVencto				 : emissao.dtVencto,
                  nossoNumero		     : nossoNumero,
                  parcela				 : emissao.parcela,
                  valor					 : valor,
                  vlAcrescimos		  	 : emissao.vlAcrescimos,
                  tipoParcela			 : emissao.tipoParcela,
                  codBanco				 : banco,
                  dtValidade		  	 : emissao.dtValidade,
                  idAgencias			 : 0,
                  idConvenios			 : 0,
                  nroConvenio			 : (emissao.nroConvenio + '')
                ];
                imprimir guia;
                guiasEmitidas.cria(conteudo: guia);

                servicoConfirmar = Http.servico(urlConfirmar);
                servicoConfirmar.cabecalho('Content-Type', 'application/json');
                servicoConfirmar.cabecalho('Authorization', 'Basic ' + configAuth);
                respostaConfirmar = servicoConfirmar.POST('{"iDhEmissao": "' + emissao.iDhEmissao + '", "iGuias": ' +emissao.iGuias + '}', Http.JSON);
                se(respostaConfirmar.codigo() != 200) {
                	imprimir '=======================================================';
                    imprimir 'Erro ao confirmar guia no cidadão web.';
                    imprimir '{numeroBaixaCw: ' + emissao.numeroBaixa + ', iGuias: ' + emissao.iGuias + '}'
                    imprimir respostaConfirmar.conteudo();
                }                                
              } tratar {
                servicoErro = Http.servico(urlErro);
                servicoErro.cabecalho('Content-Type', 'application/json');
                servicoErro.cabecalho('Authorization', 'Basic ' + configAuth);
                respostaErro = servicoErro.POST('{"iGuias": ' +emissao.iGuias + ', "iDhEmissao": "' + emissao.iDhEmissao + '", "mensagemErro": "' +excecao.toString().take(255)+ '"}', Http.JSON);
                se(respostaErro.codigo() != 200) {
                	imprimir '=======================================================';
                    imprimir 'Erro ao confirmar o erro da guia no cidadão web.';
                    imprimir '{numeroBaixaCw: ' + emissao.numeroBaixa + ', iGuias: ' + emissao.iGuias + '}'
                    imprimir respostaErro.conteudo();
                } 
                                
                imprimir '=======================================================';
                imprimir 'Erro ao gera a guia no tributos.';
                imprimir excecao;
                imprimir '{numeroBaixaCw: ' + emissao.numeroBaixa + ', iGuias: ' + emissao.iGuias + '}'
              }
            }
          }
        }
      } senao {
        imprimir 'Não foram encontrados registros pendentes para recebimento.';
        imprimir json;
      }

    } senao {
      imprimir 'Não foi possível verificar os registros pendentes [Status: ' + resposta.codigo() + ']';
      imprimir resposta.conteudo();
    }
  } tratar {
    entidadesParaAvisar = [10L, 31L, 32L, 89L];
    if (entidadesParaAvisar.contains(contextoExecucao.idDatabase)) {
      urlChat = 'https://chat.googleapis.com/v1/spaces/AAAAro6vL5w/messages?key=<REDIGIDO>&token=<REDIGIDO>';
      mensagem = "`32` Ocorreu um erro desconhecido no recebimento de guias a partir do CW para o database `${contextoExecucao.idDatabase}`, protocolo de execução `${contextoExecucao.idProtocolo}` ";
      mensagemEmail = "${mensagem}:<br><p><pre>${excecao}</pre></p>";
      mensagemChat = "{'text': '" + mensagem + "```" + excecao.toString()
          .expressao(~/  /).substituirPor(" ")
          .expressao(~/[,|~\\n~\|~\/~\|-|_|*|.|!|@|#|$|%|¨|&|*|^|´|'|<|>|{|}|=|.|~|:|;|)|(|%|~\-|]/).substituirPor("") + "```'}";
      Http.servico(urlChat)
        .cabecalho('Content-Type', 'application/json; charset=UTF-8')
        .POST(mensagemChat);

      Email.novo()
        .de('betha@betha.com.br','Betha Sistemas')
        .para('marcos.henkes@betha.com.br', 'Marcos Henrique Henkes')
        .para('danielson.augusto@betha.com.br', 'Danielson Augusto')
        .para('marcio.figueiredo@betha.com.br', 'Marcio Figueiredo Cardoso')
        .responderPara('noreply@betha.com.br', 'Não responder')
        .assunto("Erro no processamento e envio de débitos ao CW para ${contextoExecucao.idDatabase}")
        .mensagemHtml(mensagemEmail)
        .enviar()
      imprimir 'Email enviado com sucesso.';
    }
    suspender excecao;
  }
}