/**************************************************************************************************************************************************************************/
/* Este script faz a integração da situação dos lançamentos do protocolo.                                                                                                 */  
/* Esses script é apenas uma segurança caso ocorra alguma instabilidade do script [Tributos] Interação de situação Fly.                                                   */  
/* Deve ser realizado um cópia do mesmo e alterado, informando o código da Entidade e o código do Database.                                                               */
/* Deve ser criado o agendamento do mesmo pode ser uma vez ao dia.                                                                                                        */
/**************************************************************************************************************************************************************************/

enumerador = importar "enumerador";

dtPagamentoParam = Datas.formatar((parametros.dtPagamento?.valor ?: Datas.hoje()), 'yyyy-MM-dd');

tipoPagamento = 'N';
entidade = 0;
database = 0;

pagamentos = Dados.tributos.v2.pagamentos.busca(criterio: "sistemaOrigem = 'PROTOCOLO' and dataPagamentoString >= '$dtPagamentoParam' and nroBaixa is not null");

pagamentos.eachWithIndex { pagamento, idx ->
  
  situacao = enumerador.converter(pagamento.debito.situacao).valor
  
  nroBaixa = pagamento.nroBaixa;
  
  dtVencimento = Datas.formatar(pagamento.debito.dtVencimento, 'yyyy-MM-dd');
  
  respostaUrl = Http.servico('https://e-gov.betha.com.br/protocolo-services/rest/guias/urlversioned').GET();
  se(respostaUrl.sucesso()) {
    urlBase = respostaUrl.conteudo();
    
    urlServico = urlBase + '/situacaoguia';

    imprimir urlServico;
    
    servico = Http.servico(urlServico);
    
    servico.cabecalho('Content-Type', 'application/json');
    servico.cabecalho('Authorization', 'Bearer {"user_id": "' + usuario.id + '", "system_id": 58}');
    servico.cabecalho('User-Access', '<REDIGIDO>"entity_id":' + entidade + ', "database_id": ' + database + '}');
    
    situacaoGuia = nulo;
    se(situacao == 'CANCELADA') {
      situacaoGuia = 'C';
    }
    se(situacao == 'ABERTO') {
      situacaoGuia = 'A';
    }
    se(situacao == 'PAGA') {
      situacaoGuia = 'Q';
    }
    se(situacao == 'SUSPENSA') {
      situacaoGuia = 'S';
    }
    se(situacao == 'INSCRITA') {
      situacaoGuia = 'I';
    }
    se(situacao == 'SIMULADA') {
      situacaoGuia = 'M';
    }
    se(situacao == 'PARCELADA') {
      situacaoGuia = 'P';
    }
    se(situacao == 'ELIMINADA') {
      situacaoGuia = 'E';
    }
    se(situacao == 'ABAIXO_LIMITE') {
      situacaoGuia = 'L';
    }
    
    registro = [
      nroBaixa: nroBaixa,
      situacao: situacaoGuia,
      dataVencimento: dtVencimento
    ];
    
    imprimir registro;
    
    resposta = servico.PUT(registro, Http.JSON);
    
    se(resposta.codigo() >= 500) {
      suspender "Erro interno -> " + resposta.conteudo();
    }
    
    se(pagamento.id) {
      
      se(enumerador.converter(pagamento.tipoPagamento).valor != 'NORMAL') {
        tipoPagamento = 'I';
      } senao {
        tipoPagamento = 'N';
      }
      
      dtPagamento = Datas.formatar(pagamento.dataPagamento, 'yyyy-MM-dd');
      dtEstorno = nulo;
      motivo = nulo;
      usuarioEstorno = nulo;
      se(Datas.ano(pagamento.dataHoraEstorno) > 1800) {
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
      
      urlServico = urlBase + '/pagamentos';
      
      imprimir urlServico;
      
      imprimir registro;
      
      servico = Http.servico(urlServico);
      
      servico.cabecalho('Content-Type', 'application/json');
      servico.cabecalho('Authorization', 'Bearer {"user_id": "' + usuario.id + '", "system_id": 58}');
      servico.cabecalho('User-Access', '<REDIGIDO>"entity_id":' + entidade + ', "database_id": ' + database + '}');
      
      resposta = servico.POST(registro, Http.JSON);
      
      se(resposta.codigo() >= 500) {
        suspender "Erro interno -> " + resposta.conteudo();
      }
      
      imprimir resposta.conteudo();
    }
  }
}
