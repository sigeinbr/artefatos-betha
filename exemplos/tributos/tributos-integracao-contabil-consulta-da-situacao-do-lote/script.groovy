/*************************************************************************************************/
/*                                    Parâmetros necessários                                     */
/*************************************************************************************************/
/* Nome: integracaoContabilId          Tipo: Inteiro                            Obrigatório: Não */
/* Nome: identificacaoIntegracao       Tipo: Caracter                           Obrigatório: Não */
/* Nome: cancelamento                  Tipo: Lista simples                      Obrigatório: Não */
/*************************************************************************************************/

enumerador = importar("enumerador");

FONTE_TRIBUTOS = Dados.tributos.v2;
URL_CONTABIL = 'https://con-api-rest.betha.cloud/contabilidade/servicos/integracoes/consulta/';

/**
 * Parâmetros para execução do script
 */
idIntegracao = parametros?.integracaoContabilId?.valor;
identificacaoIntegracao = parametros?.identificacaoIntegracao?.valor;
cancelamento = parametros.cancelamento.selecionado?.valor == 'SIM';

imprimir "integracaoContabilId: $idIntegracao";
imprimir "identificacaoIntegracao: $identificacaoIntegracao";
imprimir "cancelamento: $cancelamento";

/**
 *  Função para salvar um histórico com a inconsistência ocorrida em qualquer momento da execução
 */
salvarHistorico = { idIntegracaoContabil, situacao, mensagem, identificadorIntegracao ->
  se (!(situacao in ['CONTABILIZADA', 'DESCARTADA', 'CANCELADA', 'AGUARDANDO_PROCESSAMENTO', 'COM_ERRO'])) {
    suspender "A situação do histórico deve ser 'CONTABILIZADA', 'DESCARTADA', 'CANCELADA', 'AGUARDANDO_PROCESSAMENTO' ou 'COM_ERRO'";
  }
  historico = [
    comentario: mensagem,
    situacaoIntegracao: situacao
  ];
  
  imprimir JSON.escrever(historico);
  
  Dados.tributosServices.v1.integracoescontabeis.historico.cria(
    parametros: [idIntegracaoContabil: idIntegracaoContabil, identificadorIntegracao: identificadorIntegracao],
    conteudo: historico
  );
}

/**
 *  Função para buscar todas as integrações com pendência na contabilidade
 */

buscarIntegracoesPendentes = { 
  integracoes = FONTE_TRIBUTOS.integracoescontabeis.dadosintegrados.busca(
    criterio: 'situacaoIntegracao in("AGUARDANDO_PROCESSAMENTO", "AGUARDANDO_CANCELAMENTO") and identificacaoIntegracao is not null'
  ).collect { it };
  retornar integracoes;
}
  
/**
 *  Função para salvar retornar o ultimo dia do mês
 */
ultimaDiaMes = { pData ->
  def data = pData
  def primeiroDiaProximoMes = Datas.data(
    data.mes == 12 ? data.ano + 1 : data.ano,
    data.mes == 12 ? 1 : data.mes + 1,
    1
  )
  def ultimoDiaMes = primeiroDiaProximoMes - 1.dia
  
  return Datas.formatar(ultimoDiaMes, 'dd/MM/yyyy');
}

/**
 *  Função para enviar os dados organizados por este script para a contabilidade
 */
consultarNaContabilidade = { idIntegracao, identif, cancelamento ->
  retornoAuth = FONTE_TRIBUTOS.integracoescontabeis.autenticacao.busca(primeiro: true);
  imprimir retornoAuth;
  
  servico = Http.servico(URL_CONTABIL + identif);
  servico.cabecalho('Authorization', retornoAuth.authorization);
  servico.cabecalho('User-Access', retornoAuth.userAccess);
  respostaContabil = servico.GET();

  imprimir respostaContabil.codigo();
  imprimir respostaContabil.conteudo();
  imprimir respostaContabil.sucesso();
  
  se (respostaContabil.codigo() == 404 && respostaContabil.conteudo().posicao('erro interno', 0) < 0) {
    salvarHistorico(idIntegracao, 'DESCARTADA', "Integração contábil com o identificador '" + identif + "' descartada pois não foi localizada na contabilidade.", identif);
  } senao {
    se (respostaContabil.sucesso()) {
      imprimir 'Consulta realizada com sucesso';
      se (respostaContabil.conteudo().posicao('Integração Realizada', 0) >= 0) {
        integracaoContabil = FONTE_TRIBUTOS.integracoesContabeis.busca(criterio: "id = $idIntegracao", primeiro: true);
        se (integracaoContabil.tipoIntegracao.valor == 'LANCAMENTOS') {
          se (cancelamento) {
            salvarHistorico(idIntegracao, 'CANCELADA', "Integração contábil com o identificador '" + identif + "' cancelada com sucesso.", identif);
          } senao {
            se(integracaoContabil.tipoLancamentoIntegrados.valor == 'CANCELAMENTOS'){
              salvarHistorico(idIntegracao, 'CONTABILIZADA', "Integração contábil com o identificador '" + identif + "' Contabilizada com sucesso. Cancelamento do lançamento/acréscimo realizado na data contábil ${ultimaDiaMes(integracaoContabil.dataMovimentacao).toString()})", identif);
            } senao {
              salvarHistorico(idIntegracao, 'CONTABILIZADA', "Integração contábil com o identificador '" + identif + "' contabilizada com sucesso.", identif);
            }
          }
        } senao {
            salvarHistorico(idIntegracao, 'CONTABILIZADA', "Integração contábil com o identificador '" + identif + "' contabilizada com sucesso.", identif);
        }
      } senao {
        se (respostaContabil.conteudo().posicao('Descartado', 0) >= 0) {
          salvarHistorico(idIntegracao, 'DESCARTADA', "Integração contábil com o identificador '" + identif + "' descartada pelo sistema de contabilidade.", identif);
        } senao {
          se (respostaContabil.conteudo().posicao('Executado com sucesso', 0) >= 0) {
            integracaoContabil = FONTE_TRIBUTOS.integracoesContabeis.busca(criterio: "id = $idIntegracao", primeiro: true);
            se (integracaoContabil.tipoIntegracao.valor == 'LANCAMENTOS') {
              se (integracaoContabil.tipoLancamentoIntegrados && integracaoContabil.tipoLancamentoIntegrados.valor in ['CREDITOS_INSCRITOS', 'CREDITOS_INSCRITOS_CANCELAMENTO', 'CREDITOS_INSCRITOS_PRESCRICAO', 'ACRESCIMOS_DIVIDAS']) {
                se (cancelamento) {
                  salvarHistorico(idIntegracao, 'CANCELADA', "Integração contábil com o identificador '" + identif + "' cancelada com sucesso.", identif);
                } senao {
                  salvarHistorico(idIntegracao, 'CONTABILIZADA', "Integração contábil com o identificador '" + identif + "' contabilizada com sucesso.", identif);
                }
              }
            } senao {
              se (integracaoContabil.tipoIntegracao.valor != 'ARRECADACOES' && integracaoContabil.tipoIntegracao.valor != 'ARRECADACOES_ESTORNADAS') {
                salvarHistorico(idIntegracao, 'CONTABILIZADA', "Integração contábil com o identificador '" + identif + "' contabilizada com sucesso.", identif);
              }
            }
          } senao {
            se (respostaContabil.conteudo().posicao('Executado com erro', 0) >= 0) {
              // TRIB-95253: Erro persiste como AGUARDANDO_PROCESSAMENTO no Tributos. O Lote poderá ser reprocessado no contábil ao resolver os erros, ou descartado e enviado novamente caso necessário.
              salvarHistorico(idIntegracao, 'AGUARDANDO_PROCESSAMENTO', "Integração contábil com o identificador '" + identif + "' Encontra-se com inconsistências na integração. Favor verificar no Contábil, na rotina 'Gerenciador de integrações', filtrando pelo identificador.", identif);
            }
          }
        }
      }
    }
  }
};
  
  /**
*  Execução principal
 */
se (idIntegracao && identificacaoIntegracao) {
  imprimir 'Consultando integração: ' + idIntegracao + ' -- ' + identificacaoIntegracao + ' -- ' + cancelamento;
  consultarNaContabilidade(idIntegracao, identificacaoIntegracao, cancelamento);
} senao {
  imprimir 'Consultando todas as integrações pendentes';
  dadosIntegradosPendentes = buscarIntegracoesPendentes();
  dadosIntegradosPendentes.each { dadoIntegrado ->
    situacaoIntegracao = enumerador.converter(dadoIntegrado.situacaoIntegracao).valor;
    ehCancelamento = false;
    identificadorIntegracao = dadoIntegrado.identificacaoIntegracao;
    if (situacaoIntegracao == 'AGUARDANDO_CANCELAMENTO') {
      ehCancelamento = true;
      identificadorIntegracao = dadoIntegrado.identificacaoIntegracaoCancelamento ? dadoIntegrado.identificacaoIntegracaoCancelamento : dadoIntegrado.identificacaoIntegracao;
    }
    imprimir 'Consultando integração -> ID: ' + dadoIntegrado.idIntegracoesContabeis + ' / Identificação: ' + identificadorIntegracao + ' / Trata-se de cancelamento: ' + ehCancelamento;
    consultarNaContabilidade(dadoIntegrado.idIntegracoesContabeis, identificadorIntegracao, ehCancelamento);
  };
}