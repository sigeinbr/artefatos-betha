/**************************************************************************************************************************************************************************/
/* Este script faz a integração da situação dos lançamentos do e-nota.                                                                                                    */  
/* Esses script é apenas uma segurança caso ocorra alguma instabilidade do script [Tributos] Interação de situação Fly.                                                   */  
/* Deve ser realizado um cópia do mesmo e alterado, informando o código da Entidade e o código do Database.                                                               */
/* Deve ser criado o agendamento do mesmo pode ser uma vez ao dia.                                                                                                        */
/**************************************************************************************************************************************************************************/

enumerador = importar "enumerador";

dtPagamentoParam = Datas.formatar((parametros.dtPagamento?.valor ?: Datas.hoje()), 'yyyy-MM-dd');

tipoPagamento = 'N';
entidade = 0;
database = 0;

SISTEMA_ORIGEM = 'E_NOTA';
URL_BASE = 'https://e-gov.betha.com.br/e-nota-services/rest';

verificarOrigemNroBaixa = { nroBaixaParam, idDebito ->
  retorno = nroBaixaParam;
  nroBaixaInformado = nroBaixaParam ? Dados.tributos.v2.numerosBaixa.busca(criterio: "id = $nroBaixaParam", ordenacao: "dtVencimento desc", primeiro: true) : nulo;
  se (!nroBaixaParam || !nroBaixaInformado || enumerador.converter(nroBaixaInformado.sistemaOrigem).valor != SISTEMA_ORIGEM) {
    nroBaixaOrigem = Dados.tributos.v2.numerosBaixa.busca(criterio: "debito.id = $idDebito and sistemaOrigem = '$SISTEMA_ORIGEM'", ordenacao: "dtVencimento desc", primeiro: true);
    retorno = nroBaixaOrigem ? nroBaixaOrigem?.id : nulo;
  }
  retornar retorno;
}

criterio = [ "sistemaOrigem = '$SISTEMA_ORIGEM' and nroBaixa is not null" ];

se (parametros.idPagamento?.valor) {
	criterio << "id = $parametros.idPagamento.valor";
} senao {
	criterio << "dataCriacao >= '$dtPagamentoParam'"; 
}

pagamentos = Dados.tributos.v2.pagamentos.busca(criterio: criterio.join(' and '), ordenacao: "id asc").collect { it };

pagamentos.eachWithIndex { pagamento, idx ->
  situacao = enumerador.converter(pagamento.debito?.situacao).valor;

  nroBaixa = verificarOrigemNroBaixa(pagamento.nroBaixa, pagamento.debito?.id);

  dtVencimento = Datas.formatar(pagamento.debito?.dtVencimento, 'yyyy-MM-dd');

  se (pagamento.id) {
    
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

    requestPagto = Http.servico(URL_BASE + '/pagamentos/v1');
    requestPagto.cabecalho('Content-Type', 'application/json');
    requestPagto.cabecalho('User-Access', '<REDIGIDO>"entity_id":' + entidade + ', "database_id": ' + database + '}');
    
    imprimir registro;    
    resposta = requestPagto.POST(registro, Http.JSON);

    imprimir resposta.conteudo();
    se (resposta.codigo() >= 500) {
      suspender "Erro interno -> " + resposta.conteudo();
    }
    se (resposta.ehJson() && resposta.json().message != 'success') {
      suspender resposta.json().message;
    } senao {
      se (resposta.conteudo().posicao('message', 0) >= 0 && resposta.conteudo().posicao('success', 0) < 0) {
        suspender resposta.conteudo();
      }
    }
  }

  esperar 1.segundo;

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
    situacao: situacaoGuia
  ];

  requestSituacao = Http.servico(URL_BASE + '/guias/situacaoguia');

  requestSituacao.cabecalho('Content-Type', 'application/json');
  requestSituacao.cabecalho('Authorization', '{"user_id": "' + usuario.id + '", "system_id": 58}');
  requestSituacao.cabecalho('User-Access', '<REDIGIDO>"entity_id":' + entidade + ', "database_id": ' + database + '}');

  imprimir registro;
  resposta = requestSituacao.PUT(registro, Http.JSON);

  imprimir resposta.conteudo();
  se (resposta.codigo() >= 500) {
    suspender "Erro interno -> " + resposta.conteudo();
  }
  se (resposta.ehJson()) {
    json = resposta.json();
    se (json.message != 'success') {
      suspender json.message;
    }
  }
}
