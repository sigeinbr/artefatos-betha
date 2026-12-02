// COMPONENTES
enumerador = importar('enumerador');
buscaIdOrigem = importar('integracaocontabil.busca_id_origem');

// FONTES
FONTE_TRIBUTOS = Dados.tributos.v2;
FONTE_TRIBUTOS_V1 = Dados.arrecadacao.v1.integrarDados;

// FUNCOES
ultimaDiaMes = { pData ->
  def data = pData
  def primeiroDiaProximoMes = Datas.data(
    data.mes == 12 ? data.ano + 1 : data.ano,
    data.mes == 12 ? 1 : data.mes + 1,
    1
  )
  def ultimoDiaMes = primeiroDiaProximoMes - 1.dia
  
  return Datas.formatar(ultimoDiaMes, 'yyyy-MM-dd');
}

// PARAMETROS
idIntegracaoContabil = parametros.integracaoContabilId.valor;
identificacaoIntegracao = parametros?.identificacaoIntegracao?.valor;

identificacaoIntegracaoOrigem = '';
integracao = FONTE_TRIBUTOS.integracoesContabeis.busca(criterio: 'id = ' + idIntegracaoContabil, primeiro: true);
dataIntegracaoFormatada = Datas.formatar(integracao.dataMovimentacao, 'dd-MM-yyyy');
se (integracao?.identificacaoIntegracaoOrigem != nulo) {
  identificacaoIntegracaoOrigem = integracao?.identificacaoIntegracaoOrigem
}

imprimir 'integracao: ' + integracao

receitasIntegrar = FONTE_TRIBUTOS.integracoesContabeisReceitas.busca(criterio: 'integracoesContabeis.id = ' + idIntegracaoContabil);

if (identificacaoIntegracao) {
  receitaDadoIntegrado = FONTE_TRIBUTOS.integracoesContabeisDadosIntegradosReceitas.busca(criterio: "identificadorIntegracao = '$identificacaoIntegracao' or identificadorIntegracaoCancelamento = '$identificacaoIntegracao'", primeiro: true);
  if (receitaDadoIntegrado) {
    
    dadosIntegracao = [
      idIntegracaoOrigem : receitaDadoIntegrado.integracaoContabilDadoIntegrado.identificacaoIntegracao,
      data               : ultimaDiaMes(integracao.dataMovimentacao),
      valor              : receitaDadoIntegrado.valor,
      motivo             : 'Cancelamento de acréscimo do lançamento realizado em ' + Datas.formatar(integracao.dataMovimentacao, 'dd/MM/yyyy')
    ]
    
    FONTE_TRIBUTOS_V1.enviarDadoEspecifico(parametros: [idIntegracaoContabil: idIntegracaoContabil, identificacaoIntegracao: identificacaoIntegracao, cancelamento: true], conteudo: dadosIntegracao);
    
  } else {
    imprimir 'Não encontrou nada na fonte'
  }
} else {
  percorrer (receitasIntegrar) { item ->
    situacao = enumerador.converter(item.situacao).valor;
    idCreditoTributario = item.creditosTributarios.id;
    
    se(!item.identificacaoIntegracaoOrigem){
      imprimir "-> Não Encontrou idIntegracaoOrigem"
      retornoFuncaoIdOrigem = buscaIdOrigem.buscarIdIntegracaoLancamentos(contextoExecucao.idEntidade, item.receitas.descricao, 'TRIBUTO', item.valorTributo, Datas.formatar(integracao.dataMovimentacao, 'yyyy-MM-dd'))
      
      idOrigem = null;
      se (retornoFuncaoIdOrigem) {
        idOrigem = retornoFuncaoIdOrigem.idLote;
      }
      
      se (idOrigem) {
        imprimir "--- encontrou idOrigem no contabil"
        FONTE_TRIBUTOS.integracoescontabeis.atualizaIntegracaoOrigem.atualiza(parametros: ["idIntegracaoContabil": idIntegracaoContabil], conteudo:["ano": item.ano, "idReceita": item.receitas.id, "idIntegracaoOrigemEncontrado": idOrigem]);
        
        dadosIntegracao = [
          idIntegracaoOrigem  : idOrigem,
          data                : ultimaDiaMes(integracao.dataMovimentacao),
          valor               : item.valorTributo,
          motivo              : 'Cancelamento de lançamentos realizado em ' + Datas.formatar(integracao.dataMovimentacao, 'dd/MM/yyyy'),
          exercicio			  : item.ano,
          descricao			  : item.receitas.descricao,
          idCreditoTributario : idCreditoTributario
        ]
        
        imprimir '__dadosIntegracao: ' + dadosIntegracao
        
        FONTE_TRIBUTOS_V1.enviarEspecificoTributoDebitoCancelado(parametros: ["idIntegracaoContabil": idIntegracaoContabil], conteudo: dadosIntegracao);
        
        // JSON DOS ACRESCIMOS
      	dadosAcrescimos = FONTE_TRIBUTOS.debitosCanceladosAcrescimosOrigemEncontrada.busca(parametros:["idIntegracaoContabil":idIntegracaoContabil, "identificacaoIntegOrigemTributoEncontrado": idOrigem])
        percorrer (dadosAcrescimos) { itemAcres ->
          dadosIntegracaoAcresc = [
            idIntegracaoOrigem : itemAcres.idIntegracaoOrigem,
            data               : ultimaDiaMes(itemAcres.data),
            valor              : itemAcres.valor,
            motivo             : 'Cancelamento de acréscimo do lançamento realizado em ' + Datas.formatar(itemAcres.data, 'dd/MM/yyyy')
          ]
          
          imprimir 'dadosIntegracaoAcresc: ' + dadosIntegracaoAcresc
          
          FONTE_TRIBUTOS_V1.enviarAcrescimoDebitoCanceladoOrigemEncontrada(parametros: ["idIntegracaoContabil":idIntegracaoContabil,"identificacaoIntegOrigemTributoEncontrado":idOrigem,"idEncerramentoMensalAcrescimo":itemAcres.idEncerramentoMensalAcrescimo], conteudo: dadosIntegracaoAcresc)
        }
        
      } senao {
        imprimir "--- não encontrou idOrigem no contabil"
        dadosIntegracao = [
          idIntegracaoOrigem  : null,
          data                : ultimaDiaMes(integracao.dataMovimentacao),
          valor               : item.valorTributo,
          motivo              : 'Cancelamento de lançamentos realizado em ' + Datas.formatar(integracao.dataMovimentacao, 'dd/MM/yyyy'),
          exercicio			  : item.ano,
          descricao			  : item.receitas.descricao,
          idCreditoTributario : idCreditoTributario
        ]
        
        imprimir '__dadosIntegracao: ' + dadosIntegracao
        
        FONTE_TRIBUTOS_V1.enviarEspecificoTributoDebitoCancelado(parametros: ["idIntegracaoContabil": idIntegracaoContabil], conteudo: dadosIntegracao);
        
        // JSON DOS ACRESCIMOS
        dadosAcrescimos = FONTE_TRIBUTOS.debitosCanceladosAcrescimosOrigemNaoEncontrada.busca(parametros:["idIntegracaoContabil":idIntegracaoContabil, "ano": item.ano, "idReceita": item.receitas.id])
        percorrer (dadosAcrescimos) { itemAcres ->
          dadosIntegracaoAcresc = [
            idIntegracaoOrigem : itemAcres.idIntegracaoOrigem,
            data               : ultimaDiaMes(itemAcres.data),
            valor              : itemAcres.valor,
            motivo             : 'Cancelamento de acréscimo do lançamento realizado em ' + Datas.formatar(itemAcres.data, 'dd/MM/yyyy')
          ]
          
          imprimir 'dadosIntegracaoAcresc: ' + dadosIntegracaoAcresc
          
          FONTE_TRIBUTOS_V1.enviarAcrescimoDebitoCanceladoOrigemNaoEncontrada(parametros: ["idIntegracaoContabil":idIntegracaoContabil,"idEncerramentoMensalAcrescimo":itemAcres.idEncerramentoMensalAcrescimo], conteudo: dadosIntegracaoAcresc)
        }
      }
      
    } senao {
      imprimir "-> Encontrou idIntegracaoOrigem"
      se (situacao == 'CANCELAMENTOS') {
        dadosIntegracao = [
          idIntegracaoOrigem : item.identificacaoIntegracaoOrigem,
          data               : ultimaDiaMes(integracao.dataMovimentacao),
          valor              : item.valorTributo,
          motivo             : 'Cancelamento de lançamentos realizado em ' + Datas.formatar(integracao.dataMovimentacao, 'dd/MM/yyyy')
        ]
      }
    
      imprimir '__dadosIntegracaoTributos: ' + dadosIntegracao;
    
      FONTE_TRIBUTOS_V1.cria(parametros: [idIntegracao: idIntegracaoContabil], conteudo: dadosIntegracao);
      
      // JSON DOS ACRESCIMOS
      dadosAcrescimos = FONTE_TRIBUTOS.debitosCanceladosAcrescimos.busca(parametros:["idIntegracaoContabil":idIntegracaoContabil, "identificacaoIntegOrigemTributo":item.identificacaoIntegracaoOrigem])
      percorrer (dadosAcrescimos) { itemAcres ->
        dadosIntegracaoAcresc = [
          idIntegracaoOrigem : itemAcres.idIntegracaoOrigem,
          data               : ultimaDiaMes(itemAcres.data),
          valor              : itemAcres.valor,
          motivo             : 'Cancelamento de acréscimo do lançamento realizado em ' + Datas.formatar(itemAcres.data, 'dd/MM/yyyy')
        ]
        
        imprimir '__dadosIntegracaoAcresc: ' + dadosIntegracaoAcresc
        
        FONTE_TRIBUTOS_V1.enviarAcrescimoDebitoCancelado(parametros: ["idIntegracaoContabil":idIntegracaoContabil,"identificacaoIntegOrigemTributo":item.identificacaoIntegracaoOrigem,"idEncerramentoMensalAcrescimo":itemAcres.idEncerramentoMensalAcrescimo], conteudo: dadosIntegracaoAcresc)
      }
    }
  }
}