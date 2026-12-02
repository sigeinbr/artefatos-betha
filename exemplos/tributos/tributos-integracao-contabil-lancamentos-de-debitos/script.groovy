//INICIO

idIntegracaoContabil = parametros.integracaoContabilId.valor;
identificacaoIntegracao = parametros?.identificacaoIntegracao?.valor;

imprimir "integracaoContabilId: $idIntegracaoContabil";
imprimir "identificacaoIntegracao: $identificacaoIntegracao";

FONTE_TRIBUTOS 				= Dados.tributos.v2;
FONTE_INTEG_CRIAR_DADOS     = Dados.arrecadacao.v1.integrarDados;

integracao = FONTE_TRIBUTOS.integracoesContabeis.busca(criterio: 'id = ' + idIntegracaoContabil, primeiro: true);

enumerador = importar('enumerador');
integracaoEntidade = importar('integracaocontabil.entidades');

tipo = enumerador.converter(integracao.tipoLancamentoIntegrados).valor;

entidade = integracaoEntidade.buscar();
nomeEntidade = entidade.nome;
cnpjEntidade = entidade.cnpj;
se (cnpjEntidade == nulo) {
  suspender('O CNPJ da entidade destino é obrigatório.');
}

anoIntegracao = Datas.hoje().ano;

dataFinalMes = Datas.formatar(integracao.dataMovimentacao, 'yyyy-MM-dd');
anoEncerramento = Datas.formatar(integracao.dataMovimentacao, 'yyyy');
dataIntegracao = Datas.formatar(integracao.dataMovimentacao, 'yyyy-MM-dd');

if (identificacaoIntegracao) {
  receitaDadoIntegrado = FONTE_TRIBUTOS.integracoesContabeisDadosIntegradosReceitas.busca(criterio: "identificadorIntegracao = '$identificacaoIntegracao'", primeiro: true);
  imprimir "receitaDadoIntegrado: " + receitaDadoIntegrado
  
  if (receitaDadoIntegrado) {
    dadosIntegracao = [
      entidade   : [
        nome: nomeEntidade,
        cnpj: cnpjEntidade
      ],
      exercicio   : anoIntegracao,
      data        : dataIntegracao,
      tipoTributo : receitaDadoIntegrado?.classificacaoValorIntegrar?.valor,
      descricao   : receitaDadoIntegrado.descricao,
      valor      :  receitaDadoIntegrado.valor
    ]
    
    imprimir "Dados para envio: " + dadosIntegracao;
    
    FONTE_INTEG_CRIAR_DADOS.enviarDadoEspecifico(parametros: [idIntegracaoContabil: idIntegracaoContabil, identificacaoIntegracao: identificacaoIntegracao, cancelamento: 'NAO'], conteudo: dadosIntegracao);
  }
  
} else {
  receitasIntegrar = FONTE_TRIBUTOS.integracoesContabeisReceitas.busca(criterio: 'integracoesContabeis.id = ' + idIntegracaoContabil);
  percorrer (receitasIntegrar) { item ->
    imprimir item
    situacao = enumerador.converter(item.situacao).valor;
    idCreditoTributario = item.creditosTributarios.id;
    
    se (situacao == 'CREDITOS_NAO_INSCRITOS') {
      dadosIntegracao = [
        entidade   : [
          nome: nomeEntidade,
          cnpj: cnpjEntidade
        ],
        exercicio  		    : item.ano,
        data       			: dataIntegracao,
        tipoTributo			: 'TRIBUTO',
        descricao  			: item.receitas.descricao,
        valor      			: item.valorTributo,
        idCreditoTributario : idCreditoTributario
      ]
      
      imprimir "Tributo: " + dadosIntegracao;
      FONTE_INTEG_CRIAR_DADOS.cria(parametros: [idIntegracao: idIntegracaoContabil], conteudo: dadosIntegracao);
    } senao {
      // Correção
      se (item.valorCorrecao != null && item.valorCorrecao > 0 && tipo == 'ACRESCIMOS_DEBITOS') {
        dadosIntegracao = [
          entidade   : [
            nome: nomeEntidade,
            cnpj: cnpjEntidade
          ],
          exercicio  		  : item.ano,
          data       		  : dataIntegracao,
          tipoTributo		  : 'CORRECAO',
          descricao  		  : item.receitas.descricao,
          valor      		  : item.valorCorrecao,
          idCreditoTributario : idCreditoTributario
        ]
        
        imprimir "Correção: " + dadosIntegracao;
        FONTE_INTEG_CRIAR_DADOS.cria(parametros: [idIntegracao: idIntegracaoContabil], conteudo: dadosIntegracao);
      }
      
      // Juros
      se (item.valorJuros != null && item.valorJuros > 0 && tipo == 'ACRESCIMOS_DEBITOS') {
        dadosIntegracao = [
          entidade   : [
            nome: nomeEntidade,
            cnpj: cnpjEntidade
          ],
          exercicio  		  : item.ano,
          data       		  : dataIntegracao,
          tipoTributo		  : 'JUROS',
          descricao  		  : item.receitas.descricao,
          valor      		  : item.valorJuros,
          idCreditoTributario : idCreditoTributario
        ]
        
        imprimir "Juros: " + dadosIntegracao;
        FONTE_INTEG_CRIAR_DADOS.cria(parametros: [idIntegracao: idIntegracaoContabil], conteudo: dadosIntegracao);
      }
      
      // Multa
      se (item.valorMulta != null && item.valorMulta > 0 && tipo == 'ACRESCIMOS_DEBITOS') {
        dadosIntegracao = [
          entidade   : [
            nome: nomeEntidade,
            cnpj: cnpjEntidade
          ],
          exercicio  		  : item.ano,
          data       		  : dataIntegracao,
          tipoTributo		  : 'MULTA',
          descricao  		  : item.receitas.descricao,
          valor     	 	  : item.valorMulta,
          idCreditoTributario : idCreditoTributario
        ]
        
        imprimir "Multa: " + dadosIntegracao;
        FONTE_INTEG_CRIAR_DADOS.cria(parametros: [idIntegracao: idIntegracaoContabil], conteudo: dadosIntegracao);
      }
    }
  }
}