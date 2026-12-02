//INICIO

// === PARÂMETROS ===
idIntegracao = parametros?.integracaoContabilId?.valor;
identificacaoIntegracao = parametros?.identificacaoIntegracao?.valor;
cancelamento = parametros.cancelamento.selecionado?.valor == 'SIM';

imprimir "integracaoContabilId: $idIntegracao";
imprimir "identificacaoIntegracao: $identificacaoIntegracao";
imprimir "cancelamento: $cancelamento";

// === FONTES DE DADOS ===
FONTE_TRIBUTOS = Dados.tributos.v2;
integracao = Dados.arrecadacao.v1.integrarDados;
enumerador = importar("enumerador");

// === DADOS DA INTEGRAÇÃO ===
dadosIntegracoesContabeis = FONTE_TRIBUTOS.integracoesContabeis.busca(criterio: "id = $idIntegracao", primeiro: true);
imprimir "dadosIntegracoesContabeis: " + dadosIntegracoesContabeis

dataFinalMes = Datas.formatar(dadosIntegracoesContabeis.dataMovimentacao, 'yyyy-MM-dd');
anoEncerramento = Datas.formatar(dadosIntegracoesContabeis.dataMovimentacao, 'yyyy');
dataIntegracao = Datas.formatar(dadosIntegracoesContabeis.dataMovimentacao, 'yyyy-MM-dd');
anoIntegracao = Datas.hoje().ano;

// === MAPEAMENTO DO TIPO DE PROCESSAMENTO ===
mapaProcessamento = [
  'CREDITOS_INSCRITOS_CANCELAMENTO': 'CANCELAMENTO',
  'CREDITOS_INSCRITOS_PRESCRICAO': 'PRESCRICAO',
  'CREDITOS_INSCRITOS': 'INSCRICAO',
  'ACRESCIMOS_DIVIDAS': 'ACRESCIMO'
];

tipoProcessamentoOriginal = enumerador.converter(dadosIntegracoesContabeis.tipoLancamentoIntegrados).valor;
tipoProcessamento = mapaProcessamento[tipoProcessamentoOriginal] ?: tipoProcessamentoOriginal;
imprimir 'tipoProcessamento: ' + tipoProcessamento

// === ENTIDADE ===
integracaoEntidade = importar "integracaocontabil.entidades";
entidade = integracaoEntidade.buscar();

se (entidade.cnpj == nulo) {
  suspender("O CNPJ da entidade destino é obrigatório.");
}

dadosEntidade = [nome: entidade.nome, cnpj: entidade.cnpj];

// === PROCESSAMENTO ===

if (identificacaoIntegracao) {

  receitaDadoIntegrado = FONTE_TRIBUTOS.integracoesContabeisDadosIntegradosReceitas.busca(criterio: "identificadorIntegracao = '$identificacaoIntegracao' or identificadorIntegracaoCancelamento = '$identificacaoIntegracao'", primeiro: true);

  if (receitaDadoIntegrado) {
    tipoProcDivida = receitaDadoIntegrado.integracaoContabilDadoIntegrado.tipoProcessamentoDivida.valor;
    tipoProc = (tipoProcDivida == 'ACRESCIMO' && cancelamento) ? 'CANCELAMENTO_ACRESCIMO' : tipoProcDivida;

    dadosIntegracao = [
      entidade: dadosEntidade,
      exercicio: anoIntegracao,
      data: dataIntegracao,
      tipoProcessamento: tipoProc,
      tipoTributo: receitaDadoIntegrado?.classificacaoValorIntegrar?.valor,
      anoVencimento: receitaDadoIntegrado.anoVencimento,
      anoBaixa: receitaDadoIntegrado.anoDivida,
      descricao: receitaDadoIntegrado.descricao,
      valor: receitaDadoIntegrado.valor
    ]

    imprimir "Dados para envio: " + dadosIntegracao;
    integracao.enviarDadoEspecifico(parametros: [idIntegracaoContabil: idIntegracao, identificacaoIntegracao: identificacaoIntegracao, cancelamento: cancelamento], conteudo: dadosIntegracao);
  }

} else {
  receitasAIntegrar = FONTE_TRIBUTOS.integracoesContabeisReceitas.busca(criterio: "integracoesContabeis.id = " + idIntegracao);

  percorrer (receitasAIntegrar) { item ->
    imprimir item
    descricaoReceita = item.receitas.descricao;
    idCreditoTributario = item.creditosTributarios.id;
    classificacao = enumerador.converter(item.receitas.classificacao).valor;
    exercicio = item.ano;

    // Define sufixos de classificação baseado no tipo
    sufixo = (classificacao == 'NAO_TRIBUTARIA') ? 'NAO_TRIBUTARIA' : 'TRIBUTARIA';
    classificacao = "DIVIDA_$sufixo";
    classificacaoCorrecao = "CORRECAO_DIVIDA_$sufixo";
    classificacaoJuros = "JUROS_DIVIDA_$sufixo";
    classificacaoMulta = "MULTA_DIVIDA_$sufixo";

    // Resolve tipo de processamento para acréscimos
    tipoAcrescimo = tipoProcessamento == 'PRESCRICAO' ? 'PRESCRICAO_ACRESCIMO' : tipoProcessamento == 'CANCELAMENTO' ? 'CANCELAMENTO_ACRESCIMO' : tipoProcessamento;

    ehAcrescimoOuBaixa = (tipoProcessamento in ["ACRESCIMO", "CANCELAMENTO", "PRESCRICAO"]);

    se (ehAcrescimoOuBaixa) {
      // Acréscimos: Correção, Juros, Multa
      acrescimos = [
        [label: 'Correção', valor: item.valorCorrecao, tipo: classificacaoCorrecao],
        [label: 'Juros',    valor: item.valorJuros,    tipo: classificacaoJuros],
        [label: 'Multa',    valor: item.valorMulta,    tipo: classificacaoMulta]
      ];
      
      percorrer (acrescimos) { acrescimo ->
        imprimir "acrescimo: " + acrescimo
        se (acrescimo.valor != null && acrescimo.valor > 0) {
          dadosIntegracao = [
            entidade: [
              nome: entidade.nome.toString(),
              cnpj: entidade.cnpj.toString()
            ],
            exercicio: anoEncerramento,
            data: dataFinalMes,
            tipoProcessamento: tipoAcrescimo.toString(),
            tipoTributo: acrescimo.tipo.toString(),
            anoVencimento: exercicio,
            anoBaixa: exercicio,
            descricao: descricaoReceita.toString(),
            valor: acrescimo.valor + 0.00,
            idCreditoTributario: idCreditoTributario
          ]
          imprimir "${acrescimo.label}: " + dadosIntegracao;
          integracao.cria(parametros: [idIntegracao: idIntegracao], conteudo: dadosIntegracao);
        }
      }

      // Tributos (apenas PRESCRICAO e CANCELAMENTO)
      se (item.valorTributo != null && item.valorTributo > 0 && tipoProcessamento in ["PRESCRICAO", "CANCELAMENTO"]) {
        dadosIntegracao = [
          entidade: [
            nome: entidade.nome.toString(),
            cnpj: entidade.cnpj.toString()
          ],
          exercicio: exercicio,
          data: dataIntegracao,
          tipoProcessamento: tipoProcessamento.toString(),
          tipoTributo: classificacao.toString(),
          anoVencimento: exercicio,
          anoBaixa: exercicio,
          descricao: descricaoReceita.toString(),
          valor: item.valorTributo + 0.00,
          idCreditoTributario: idCreditoTributario
        ]
        imprimir "Tributo1: " + dadosIntegracao;
        integracao.cria(parametros: [idIntegracao: idIntegracao], conteudo: dadosIntegracao);
      }
      
    } senao {
      dadosIntegracao = [
        entidade: [
          nome: entidade.nome.toString(),
          cnpj: entidade.cnpj.toString()
        ],
        exercicio: exercicio,
        data: dataIntegracao,
        tipoProcessamento: tipoProcessamento.toString(),
        tipoTributo: classificacao.toString(),
        anoVencimento: exercicio,
        anoBaixa: exercicio,
        descricao: descricaoReceita.toString(),
        valor: item.valorTributo + 0.00,
        idCreditoTributario: idCreditoTributario
      ]
      imprimir "Tributo2: " + dadosIntegracao;
      integracao.cria(parametros: [idIntegracao: idIntegracao], conteudo: dadosIntegracao);
    }
  }
}