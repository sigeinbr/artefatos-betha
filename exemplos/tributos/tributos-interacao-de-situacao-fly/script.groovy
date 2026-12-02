/**************************************************************************************************************************************************************************/
/* Este script faz a integração da situação dos lançamentos dos sistema E-nota, Livro e Protocolo.                                                                        */  
/* Deve ser realizado um cópia do mesmo e alterado, informando o código da Entidade e o código do Database.                                                               */
/* Este NÃO tem a necessidade de criar agendamento, pois sua execução é automática. Logo, caso seja executado manual, os parâmetros devem ser preenchidos corretamente e  */
/* ser tornam obrigatórios..                                                                                                                                              */
/**************************************************************************************************************************************************************************/

enumerador = importar "enumerador";

entidade = 0; //Deve ser informado o código da entidade
database = 0; //Deve ser informado o código do database

nroBaixa = parametros.nroBaixa.valor;
situacao = parametros.situacao.valor;
idGuia = parametros.idGuia.valor;
idPagamento = parametros.idPagamento?.valor;
sistemaOrigem = parametros.sistemaOrigem.valor;
dataVencimento = parametros.dataVencimento.valor;

dtVencimento = parametros.dataVencimento?.valor ? Datas.formatar(parametros.dataVencimento?.valor,'yyyy-MM-dd') : nulo;

verificarOrigemNroBaixa = {
  nroBaixaInformado = nroBaixa ? Dados.tributos.v2.numerosBaixa.busca(criterio: "id = $nroBaixa", ordenacao: "dtVencimento desc", primeiro: true) : nulo;
  se (!nroBaixa || !nroBaixaInformado || enumerador.converter(nroBaixaInformado.sistemaOrigem).valor != sistemaOrigem) {
    nroBaixaOrigem = Dados.tributos.v2.numerosBaixa.busca(criterio: "debito.id = $idGuia and sistemaOrigem = '$sistemaOrigem'", ordenacao: "dtVencimento desc", primeiro: true);
    imprimir nroBaixaOrigem;
    nroBaixa = nroBaixaOrigem ? nroBaixaOrigem?.id : nulo;
  }
}

verificarOrigemNroBaixa();

pagamento = [:];
tipoPagamento = 'N';

se (parametros.idPagamento?.valor) {
  pagamento = Dados.tributos.v2.pagamentos.busca(criterio: "id = $idPagamento", ordenacao: "id desc", primeiro: true);
} senao {
  se (situacao == 'PAGA') {
    pagamento = Dados.tributos.v2.pagamentos.busca(criterio: "debito.id = $idGuia", ordenacao: "id desc", primeiro: true);
  }
}

se (sistemaOrigem == 'PROTOCOLO') {
  
  respostaUrl = Http.servico('https://e-gov.betha.com.br/protocolo-services/rest/guias/urlversioned').GET();
  se (respostaUrl.sucesso()) {

    urlBase = respostaUrl.conteudo();

    urlServico = urlBase + '/situacaoguia';

    servico = Http.servico(urlServico);

    servico.cabecalho('Content-Type', 'application/json');
    servico.cabecalho('Authorization', 'Bearer {"user_id": "' + usuario.id + '", "system_id": 58}');
    servico.cabecalho('User-Access', '<REDIGIDO>"entity_id":' + entidade + ', "database_id": ' + database + '}');

    situacaoGuia = nulo;
    se (situacao == 'CANCELADA') {
      situacaoGuia = 'C';
    }
    se (situacao == 'ABERTO') {
      situacaoGuia = 'A';
    }
    se (situacao == 'PAGA') {
      situacaoGuia = 'Q';
    }
    se (situacao == 'SUSPENSA') {
      situacaoGuia = 'S';
    }
    se (situacao == 'INSCRITA') {
      situacaoGuia = 'I';
    }
    se (situacao == 'SIMULADA') {
      situacaoGuia = 'M';
    }
    se (situacao == 'PARCELADA') {
      situacaoGuia = 'P';
    }
    se (situacao == 'ELIMINADA') {
      situacaoGuia = 'E';
    }
    se (situacao == 'ABAIXO_LIMITE') {
      situacaoGuia = 'L';
    }

    registro = [
      nroBaixa: nroBaixa,
      situacao: situacaoGuia
    ];
  
    imprimir 'Registro de atualização da situação - PROTOCOLO: ' + registro;
  
    resposta = servico.PUT(registro, Http.JSON);

    se (resposta.codigo() >= 500) {
      suspender "Erro interno -> " + resposta.conteudo();
    }

    se (pagamento?.id) {
      
      se (enumerador.converter(pagamento.tipoPagamento).valor != 'NORMAL') {
        tipoPagamento = 'I';
      }

      dtPagamento = Datas.formatar(pagamento.dataPagamento, 'yyyy-MM-dd');
      dtEstorno = nulo;
      motivo = nulo;
      usuarioEstorno = nulo;
    
      se (Datas.ano(pagamento.dataHoraEstorno) > 1800) {
        dtEstorno = Datas.formatar(pagamento.dataHoraEstorno, 'yyyy-MM-dd HH:mm:ss');
        dtEstorno = dtEstorno.substituir(' ', 'T')
        motivo = pagamento.motivoEstorno;
        usuarioEstorno = usuario.id;
      }
    
      registro = [
        nroBaixa: nroBaixa,
        dtPagamento: dtPagamento,
        vlPago: pagamento.valorPago?: 0,
        vlDiferenca: pagamento.valorDiferenca?: 0,
        vlJuros: pagamento.valorPagoJuro?: 0,
        vlMulta: pagamento.valorPagoMulta?: 0,
        vlCorrecao: pagamento.valorPagoCorrecao?: 0,
        tipoPagto: tipoPagamento,
        usuarioEstorno: usuarioEstorno,
        iPagamento: pagamento.id?: nulo,
        dhEstorno: dtEstorno,
        motivoEstorno: motivo?: nulo
      ];

      imprimir 'Registro de pagamento - PROTOCOLO: ' + registro;
    
      urlServico = urlBase + '/pagamentos';

      servico = Http.servico(urlServico);

      servico.cabecalho('Content-Type', 'application/json');
      servico.cabecalho('Authorization', 'Bearer {"user_id": "' + usuario.id + '", "system_id": 58}');
      servico.cabecalho('User-Access', '<REDIGIDO>"entity_id":' + entidade + ', "database_id": ' + database + '}');

      resposta = servico.POST(registro, Http.JSON);

      se (resposta.codigo() >= 500) {
        suspender "Erro interno -> " + resposta.conteudo();
      }
      se (resposta.ehJson()) {
        json = resposta.json();
        imprimir resposta.conteudo();
        se (!json.iPagamento) {
          suspender 'Erro ao atualizar pagamento no protocolo -> ' resposta.conteudo();
        }
      }
    
      imprimir resposta.conteudo();
    }
  } senao {
    imprimir 'Problema ao obter serviço do Protocolo';
  }
}

se (sistemaOrigem == 'E_NOTA') {

    urlServico = 'https://e-gov.betha.com.br/e-nota-services/rest/guias/situacaoguia';

    servico = Http.servico(urlServico);

    servico.cabecalho('Content-Type', 'application/json');
    servico.cabecalho('User-Access', '<REDIGIDO>"entity_id":' + entidade + ', "database_id": ' + database + '}');
    servico.cabecalho('Authorization', '{"user_id": "' + usuario.id + '", "system_id": 58}');

    situacaoGuia = nulo;
    se (situacao == 'CANCELADA') {
      situacaoGuia = 'C';
    }
    se (situacao == 'ABERTO') {
      situacaoGuia = 'A';
    }
    se (situacao == 'PAGA') {
      situacaoGuia = 'P';
    }
    se (situacao == 'SUSPENSA') {
      situacaoGuia = 'S';
    }
    se (situacao == 'INSCRITA') {
      situacaoGuia = 'T';
    }
    se (situacao == 'PARCELADA') {
      situacaoGuia = 'X';
    }
    se (situacao == 'ABAIXO_LIMITE') {
      situacaoGuia = 'U';
    }

    registro = [
      nroBaixa: nroBaixa,
      situacao: situacaoGuia,
      dataVcto: dtVencimento
    ];
  
  	imprimir 'Registro de atualização da situação - E-NOTA: ' + registro;

    resposta = servico.PUT(registro, Http.JSON);
  
  	se (resposta.codigo() >= 500) {
      suspender "Erro interno -> " + resposta.conteudo();
    }
    se (resposta.ehJson()) {
      json = resposta.json();
      se (json.message != "success") {
        suspender json.message;
      }
    }
  
  	esperar 5.segundo

    urlServico = "https://e-gov.betha.com.br/e-nota-services/rest/pagamentos/v1";
  
    servico = Http.servico(urlServico);
    servico.cabecalho('Content-Type', 'application/json');
    servico.cabecalho('User-Access', '<REDIGIDO>"entity_id":' + entidade + ', "database_id": ' + database + '}');

    se (pagamento?.id) {
      
      se (enumerador.converter(pagamento.tipoPagamento).valor != 'NORMAL') {
        tipoPagamento = 'I';
      }

      dtPagamento = Datas.formatar(pagamento.dataPagamento, 'yyyy-MM-dd');
      dtEstorno = nulo;
      motivo = nulo;
      se (Datas.ano(pagamento.dataHoraEstorno) > 1800) {
        dtEstorno = Datas.formatar(pagamento.dataHoraEstorno, 'yyyy-MM-dd');
        motivo = pagamento.motivoEstorno;
      }
      registro = [
        nroBaixa: nroBaixa,
        iNroProtocolos: nulo,
        dtPgto: dtPagamento?: nulo,
        vlPago: pagamento.valorPago?: 0,
        vlDiferenca: pagamento.valorDiferenca?: 0,
        vlJuro: pagamento.valorPagoJuro?: 0,
        vlMulta: pagamento.valorPagoMulta?: 0,
        vlCorrecao: pagamento.valorPagoCorrecao?: 0,
        tipoPgto: tipoPagamento,
        iPagamentos: pagamento.id?: nulo,
        dtEstorno: dtEstorno,
        motivoEstorno: motivo?: nulo
      ];
    
      imprimir 'Registro de pagamento - E-NOTA: ' + registro;

      resposta = servico.POST(registro, Http.JSON);

      se (resposta.codigo() >= 500) {
        suspender "Erro interno -> " + resposta.conteudo();
      }

      se (resposta.ehJson()) {
        json = resposta.json();
        se (json.message != "success") {
          suspender json.message;
        }
      }
      imprimir resposta.conteudo();
    }
}

se (sistemaOrigem == 'LIVRO_ELETRONICO') {
  
    urlBase = 'https://e-gov.betha.com.br/livroeletronico2-services-unversioned/rest/api';
  
  	urlServico = urlBase + '/guias/situacao';

    servico = Http.servico(urlServico);

    servico.cabecalho('Content-Type', 'application/json');
    servico.cabecalho('Authorization', '{"entity_id":' + entidade + ', "database_id": ' + database + '}');
    servico.cabecalho('User-Access', '<REDIGIDO>"user_id":"' + usuario.id + '", "system_id": 58}');

    situacaoGuia = nulo;
    se (situacao == 'CANCELADA') {
      situacaoGuia = 'C';
    }
    se (situacao == 'ABERTO') {
      situacaoGuia = 'A';
    }
    se (situacao == 'PAGA') {
      situacaoGuia = 'P';
    }
    se (situacao == 'SUSPENSA') {
      situacaoGuia = 'S';
    }
    se (situacao == 'INSCRITA') {
      situacaoGuia = 'T';
    }
    se (situacao == 'PARCELADA') {
      situacaoGuia = 'X';
    }
    se (situacao == 'ABAIXO_LIMITE') {
      situacaoGuia = 'S';
    }

    registro = [
      nroBaixa: nroBaixa,
      situacao: situacaoGuia,
      dtVcto: dtVencimento
    ];
  
    imprimir 'Registro de atualização da situação - LIVRO ELETRÔNICO: ' + registro;

    resposta = servico.PUT(registro, Http.JSON);
  	
  	se (resposta.codigo() >= 500) {
      suspender "Erro interno -> " + resposta.conteudo();
    }
    se (resposta.ehJson()) {
      json = resposta.json();
      imprimir json;
      se (!json.success) {
        suspender json.message;
      }
    }
  
  	esperar 5.segundo
  
  	se (pagamento?.id) {

      se (enumerador.converter(pagamento.tipoPagamento).valor != 'NORMAL') {
        tipoPagamento = 'I';
      }
      
      dtPagamento = Datas.formatar(pagamento.dataPagamento, 'yyyy-MM-dd');
      dtEstorno = nulo;
      motivo = nulo;
      usuarioEstorno = nulo;
      
      se (Datas.ano(pagamento.dataHoraEstorno) > 1800) {
        dtEstorno = Datas.formatar(pagamento.dataHoraEstorno, 'yyyy-MM-dd');
        motivo = pagamento.motivoEstorno;
        usuarioEstorno = usuario.id;
      }
      
      registro = [
        nroBaixa: nroBaixa,
        dtPagamento: dtPagamento,
        vlPago: pagamento.valorPago?: 0,
        vlDiferenca: pagamento.valorDiferenca?: 0,
        vlJuros: pagamento.valorPagoJuro?: 0,
        vlMulta: pagamento.valorPagoMulta?: 0,
        vlCorrecao: pagamento.valorPagoCorrecao?: 0,
        tipoPagto: tipoPagamento,
        usuarioEstorno: usuarioEstorno,
        iPagamento: pagamento.id?: nulo,
        dhEstorno: dtEstorno,
        motivoEstorno: motivo?: nulo
      ];
      
      imprimir 'Registro de pagamento - LIVRO ELETRÔNICO: ' + registro;
      
      urlServico = urlBase + '/pagamentos';
      
      servico = Http.servico(urlServico);
      
      servico.cabecalho('Content-Type', 'application/json');
      servico.cabecalho('Authorization', '{"entity_id":' + entidade + ', "database_id": ' + database + '}');
      servico.cabecalho('User-Access', '<REDIGIDO>"user_id":"' + usuario.id + '", "system_id": 58}');
      
      resposta = servico.POST(registro, Http.JSON);
      
      se (resposta.codigo() >= 500) {
        suspender "Erro interno -> " + resposta.conteudo();
      }
      se (resposta.ehJson()) {
        json = resposta.json();
        se (!json.success) {
            suspender json.message;
        }
      }
    }
}

imprimir '';
imprimir '________________________Fim da iteração_____________________________';
