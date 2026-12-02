fonteTributos = Dados.tributos.v2;
fonteSinteticas = Dados.tributos.v2.dividas.sinteticas;
fonteAcrescimos = Dados.tributos.v2.acrescimos.dividas;

enumerador = importar "enumerador";
montarfiltros = importar "montarfiltros";

dataBase = Datas.hoje();
se (parametros.dataBase?.valor) {
  dataBase = parametros.dataBase.valor;
}
esquema_dividas = Esquema.lista(Esquema.objeto([
  dataBase: Esquema.data,
  valorDiferencaPagamento: Esquema.numero,
  creditoTributarioAbreviatura: Esquema.caracter,
  situacao: Esquema.caracter,
  valorTributoAtual: Esquema.numero,
  valorCorrecaoAtual: Esquema.numero,
  valorJurosAtual: Esquema.numero,
  valorMultaAtual: Esquema.numero,
  valorDiferencaPagamentoMenor: Esquema.numero,
  valorDiferencaPagamentoMaior: Esquema.numero,
  valorDevido: Esquema.numero
]));
esquema_dividas_parceladas = Esquema.lista(Esquema.objeto([
  parcela: Esquema.inteiro,
  dataVencimento: Esquema.data,
  ano: Esquema.inteiro,
  creditoTributarioAbreviatura: Esquema.caracter,
  executada: Esquema.caracter,
  protestada: Esquema.caracter,
  situacaoDivida: enumerador.esquema,
  dataQuitacao: Esquema.data,
  dataInscricao: Esquema.data,
  folha: Esquema.inteiro,
  mesasCobrancaAcrescimos: Esquema.inteiro,
  numeroInscricao: Esquema.inteiro,
  numeroLivro: Esquema.inteiro,
  referente: Esquema.objeto([
    codigo: Esquema.caracter,
    tipo: enumerador.esquema
  ]),
  valorParceladoTributo: Esquema.numero,
  valorParceladoCorrecao: Esquema.numero,
  valorParceladoJuro: Esquema.numero,
  valorParceladoMulta: Esquema.numero,
  valorDescontoTributo: Esquema.numero,
  valorDescontoCorrecao: Esquema.numero,
  valorDescontoJuro: Esquema.numero,
  valorDescontoMulta: Esquema.numero,
  valorPagoTributo: Esquema.numero,
  valorPagoCorrecao: Esquema.numero,
  valorPagoJuro: Esquema.numero,
  valorPagoMulta: Esquema.numero,
  valorPagoDescontoTributo: Esquema.numero,
  valorPagoDescontoCorrecao: Esquema.numero,
  valorPagoDescontoJuro: Esquema.numero,
  valorPagoDescontoMulta: Esquema.numero,
  valorSaldoTributo: Esquema.numero,
  valorSaldoCorrecao: Esquema.numero,
  valorSaldoJuro: Esquema.numero,
  valorSaldoMulta: Esquema.numero,
  valorSaldoDescontoTributo: Esquema.numero,
  valorSaldoDescontoCorrecao: Esquema.numero,
  valorSaldoDescontoJuro: Esquema.numero,
  valorSaldoDescontoMulta: Esquema.numero,
  valorDiferencaPagamento: Esquema.numero,
  valorDiferencaPagamentoMenor: Esquema.numero,
  valorDiferencaPagamentoMaior: Esquema.numero
]));

esquema = [
  dividasParceladasPorCredito: esquema_dividas_parceladas,
  dataBase: Esquema.data,
  situacao: Esquema.caracter,
  dividasPorCredito: esquema_dividas,
  totalTributoAtual: Esquema.numero,
  totalCorrecaoAtual:Esquema.numero,
  totalJurosAtual: Esquema.numero,
  totalMultaAtual: Esquema.numero,
  totalDevido: Esquema.numero,
  totalPago: Esquema.numero,
  totalParcelado: Esquema.numero,
  totalDiferencaPagamentoMenor: Esquema.numero,
  totalDiferencaPagamentoMaior: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

/********************************************************************************/
/*                                 Filtros                                      */
/********************************************************************************/

criterioSituacao = "";
se (!parametros.situacao?.valor) {
  suspender "O filtro situação da dívida é obrigatório para emissão desse relatório";
}

situacao = parametros.situacao.valor;
criterioSituacaoDivida = "situacao = '$situacao'";
se (situacao == "PAGA") {
  criterioSituacaoDivida = "situacao in ('PAGA', 'PAGA_PARCELAMENTO', 'PAGA_ENGLOBADA')";
}
se (situacao == "PAGA") {
  criterioSituacaoDivida = "(dataPagamento is not null or dataPagamentoEmParcelamento is not null)";
}

criterioCreditoDivida = ""
se (parametros.idscreditoExcessao?.valor != nulo) {
  criterioCreditoDivida = "(creditoTributario.id not in (" + parametros.idscreditoExcessao?.valor + "))";
}senao{
  se(parametros.idsCreditosTributarios?.valor != nulo){
    criterioCreditoDivida = "(creditoTributario.id in (" + parametros.idsCreditosTributarios?.valor + "))"}
}

criterioReceita = montarfiltros.generico("receita", parametros.idReceita, nulo, nulo);

criterioContribuinte = ""
se (parametros.idContribuinte?.valor != nulo){
  criterioContribuinte = "idContribuinte in (" + parametros.idContribuinte?.valor + ")";}

criterioImovel = montarfiltros.generico("imovel", parametros.idImovel, parametros.imovelDe, parametros.imovelAte);

criterioEconomico = montarfiltros.generico("economico", parametros.idEconomico, parametros.economicoDe, parametros.economicoAte);

criterioDataVencimento = montarfiltros.data("divida.dataVencimento", parametros.dataVencimento, parametros.dataVencimentoDe, parametros.dataVencimentoAte);

criterioDataVencimentoDivida = montarfiltros.data("dataVencimento", parametros.dataVencimento, parametros.dataVencimentoDe, parametros.dataVencimentoAte);

criterioAno = montarfiltros.inteiro("ano", parametros.ano, nulo, nulo);

criterioOptanteSimples = montarfiltros.listaDeOpcoes("divida.optanteSimplesNacional", parametros.optanteSimplesNacional);

criterioProtestada = montarfiltros.listaDeOpcoes("protestada", parametros.protestada);

criterioProtestadaDivida = montarfiltros.listaDeOpcoes("divida.protestada", parametros.protestada);

criterioExecutada = montarfiltros.listaDeOpcoes("executada", parametros.executada);

criterioExecutadaDivida = montarfiltros.listaDeOpcoes("divida.executada", parametros.executada);

/**************************** Bairro / Distrito / Logradouro / Condomínio ****************************/

criterioBairro = "";
criterioBairro += montarfiltros.generico("enderecoContribuinte.bairro", parametros.idBairro, parametros.bairroDe, parametros.bairroAte
                                        );
se (!criterioBairro.vazio()) {criterioBairro += " or "; criterioBairro += montarfiltros.generico("imovel.bairro", parametros.idBairro, parametros.bairroDe, parametros.bairroAte);
                              criterioBairro += " or ";
                              criterioBairro += montarfiltros.generico("economico.bairro", parametros.idBairro, parametros.bairroDe, parametros.bairroAte);
                             }

criterioDistrito = "";
criterioDistrito += montarfiltros.generico("enderecoContribuinte.distrito", parametros.idDistrito, parametros.distritoDe, parametros.distritoAte);
se (!criterioDistrito.vazio()) {
  criterioDistrito += " or ";
  criterioDistrito += montarfiltros.generico("imovel.distrito", parametros.idDistrito, parametros.distritoDe, parametros.distritoAte);
  criterioDistrito += " or ";
  criterioDistrito += montarfiltros.generico("economico.distrito", parametros.idDistrito, parametros.distritoDe, parametros.distritoAte);
}

criterioLogradouro = "";
criterioLogradouro += montarfiltros.generico("enderecoContribuinte.logradouro", parametros.idLogradouro, parametros.logradouroDe, parametros.logradouroAte);
se (!criterioLogradouro.vazio()) {
  criterioLogradouro += " or ";
  criterioLogradouro += montarfiltros.generico("imovel.logradouro", parametros.idLogradouro, parametros.logradouroDe, parametros.logradouroAte);
  criterioLogradouro += " or ";
  criterioLogradouro += montarfiltros.generico("economico.logradouro", parametros.idLogradouro, parametros.logradouroDe, parametros.logradouroAte);
}

criterioCondominio = "";
criterioCondominio = montarfiltros.generico("enderecoContribuinte.condominio", parametros.idCondominio, parametros.condominioDe, parametros.condominioAte);
se (!criterioCondominio.vazio()) {
  criterioCondominio += " or ";
  criterioCondominio += montarfiltros.generico("imovel.condominio", parametros.idCondominio, parametros.condominioDe, parametros.condominioAte);
  criterioCondominio += " or ";
  criterioCondominio += montarfiltros.generico("economico.condominio", parametros.idCondominio, parametros.condominioDe, parametros.condominioAte);
}

/************************************ Código e tipo do referente ************************************/

criterioReferente = "";
criterioReferenteDivida = "";
se (parametros.codigoReferente?.valor) {
  se (parametros.tipoReferente?.selecionado?.valor == 'IMOVEL') {
    ref = fonteTributos.imoveis.busca(
      criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true
    );
    se (ref.id) {
      criterioReferente = "divida.idImovel = " + ref.id;
      criterioReferenteDivida = "idImovel = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'ECONOMICO') {
    ref = fonteTributos.economicos.busca(
      criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true
    );
    se (ref.id) {
      criterioReferente = "divida.idEconomico = " + ref.id;
      criterioReferenteDivida = "idEconomico = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'NOTA_AVULSA') {
    ref = fonteTributos.notasAvulsas.busca(
      criterio: "codigo = '" + parametros.codigoReferente.valor + "'", primeiro: true
    );
    se (ref.id) {
      criterioReferente = "divida.idNotaAvulsa = " + ref.id;
      criterioReferenteDivida = "idNotaAvulsa = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'CONTRIBUICAO_MELHORIA') {
    ref = fonteTributos.contribuicoesMelhorias.busca(
      criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true
    );
    se (ref.id) {
      criterioReferente = "divida.idContribuicaoMelhoria = " + ref.id;
      criterioReferenteDivida = "idContribuicaoMelhoria = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'TRANSFERENCIA_IMOVEIS') {
    ref = fonteTributos.transferenciasImoveis.busca(
      criterio: "codigoPorAno = '" + parametros.codigoReferente.valor + "'", primeiro: true
    );
    se (ref.id) {
      criterioReferente = "divida.idTransferenciaImoveis = " + ref.id;
      criterioReferenteDivida = "idTransferenciaImoveis = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'RECEITA_DIVERSA') {
    ref = fonteTributos.receitasDiversas.busca(
      criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true
    );
    se (ref.id) {
      criterioReferente = "divida.idReceitaDiversa = " + ref.id;
      criterioReferenteDivida = "idReceitaDiversa = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'PROJETOS') {
    ref = fonteTributos.obras.busca(
      criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true
    );
    se (ref.id) {
      criterioReferente = "divida.idObra = " + ref.id;
      criterioReferenteDivida = "idObra = " + ref.id;
    }
  }
  
  
  se (parametros.tipoReferente?.selecionado?.valor && criterioReferente.vazio()) {
    suspender "Não foi encontrado referente com o código informado."
  }
}

/******************************************** Pagamentos ********************************************/

criterioDataPagamento = "";
criterioDataPagamentoDivida = "";
se (parametros.dataPagamento?.valor || parametros.dataPagamentoDe?.valor || parametros.dataPagamentoAte?.valor)  {
  criterioDataPagamento = montarfiltros.data(
    "divida.dataPagamento", parametros.dataPagamento, parametros.dataPagamentoDe, parametros.dataPagamentoAte
  );
  criterioDataPagamentoDivida = montarfiltros.data(
    "dataPagamento", parametros.dataPagamento, parametros.dataPagamentoDe, parametros.dataPagamentoAte
  );
  se (situacao == 'PAGA') {
    criterioDataPagamentoEmParcelamento = montarfiltros.data(
      "divida.dataPagamentoEmParcelamento", parametros.dataPagamento, parametros.dataPagamentoDe, parametros.dataPagamentoAte
    );
    criterioDataPagamentoEmParcelamentoDivida = montarfiltros.data(
      "dataPagamentoEmParcelamento", parametros.dataPagamento, parametros.dataPagamentoDe, parametros.dataPagamentoAte
    );
    criterioDataPagamento = "($criterioDataPagamento or $criterioDataPagamentoEmParcelamento)"
    criterioDataPagamentoDivida = "($criterioDataPagamentoDivida or $criterioDataPagamentoEmParcelamentoDivida)"
  }
}
criterioDataCredito = "";
se (parametros.dataCredito?.valor) {
  criterioDataCredito = montarfiltros.data(
    "dataCredito", parametros.dataCredito, nulo, nulo
  );
  se (situacao == 'PAGA') {
    criterioDataCreditoEmParcelamento = montarfiltros.data(
      "dataCredito", parametros.dataCredito, nulo, nulo
    );
    criterioDataCredito = "($criterioDataCredito or $criterioDataCreditoEmParcelamento)"
  }
}
criterioTipoBaixa = "";
se (parametros.tipoBaixa?.selecionado?.valor) {
  criterioTipoBaixa = montarfiltros.listaDeOpcoes(
    "tipoBaixa", parametros.tipoBaixa
  );
  se (situacao == 'PAGA') {
    criterioTipoBaixaEmParcelamento = montarfiltros.listaDeOpcoes(
      "tipoBaixa", parametros.tipoBaixa
    );
    criterioTipoBaixa = "($criterioTipoBaixa or $criterioTipoBaixaEmParcelamento)"
  }
}
criterioTipoPagamento = "";
se (parametros.tipoPagamento?.selecionado?.valor) {
  criterioTipoPagamento = montarfiltros.listaDeOpcoes(
    "tipoPagamento", parametros.tipoPagamento
  );
  se (situacao == 'PAGA') {
    criterioTipoPagamentoEmParcelamento = montarfiltros.listaDeOpcoes(
      "tipoPagamento", parametros.tipoPagamento
    );
    criterioTipoPagamento = "($criterioTipoPagamento or $criterioTipoPagamentoEmParcelamento)"
  }
}

/**************************************** Junção dos filtros ****************************************/
//criterio fonte dividas sintetico
criterioDivida = montarfiltros.juntar([
  criterioSituacaoDivida, criterioCreditoDivida, criterioContribuinte, criterioImovel, criterioEconomico, 
  criterioDataVencimentoDivida, criterioAno, criterioOptanteSimples, criterioBairro, criterioDistrito, 
  criterioLogradouro, criterioCondominio, criterioReferenteDivida, criterioReceita, criterioDataPagamentoDivida, 
  criterioDataCredito, criterioTipoBaixa, criterioTipoPagamento, criterioProtestada, criterioExecutada
]);

se (criterioDivida.vazio()) {
  suspender "Critério vazio";
}

imprimir "Critério divida: " + criterioDivida;
/*****************************************************************************************************/
/*                                            VARIAVEIS                           */
/*****************************************************************************************************/
chave                      = "";
dividasPorCredito          = [];
dividasParceladasPorCredito= [];
def mapa_creditotributario = [:];
valorTributoAtual          = 0;
valorCorrecaoAtual         = 0;
valorJurosAtual            = 0;
valorMultaAtual            = 0;
valorDevido                = 0;
totalTributoAtual          = 0;
totalCorrecaoAtual         = 0;
totalJurosAtual            = 0;
totalMultaAtual            = 0;
totalDevido                = 0;
valorDiferencaPagamentoMenor = 0;
valorDiferencaPagamento      = 0;
valorDiferencaPagamentoMaior = 0;
totalDiferencaPagamentoMenor = 0;
totalDiferencaPagamentoMaior = 0;
valorParceladoTributo        = 0;
valorParceladoCorrecao       = 0;
valorParceladoJuro           = 0;
valorParceladoMulta          = 0;
valorDescontoTributo         = 0;
valorDescontoCorrecao        = 0;
valorDescontoJuro            = 0;
valorDescontoMulta           = 0;
valorPagoTributo             = 0;
valorPagoCorrecao            = 0;
valorPagoJuro                = 0;
valorPagoMulta               = 0;
valorPagoDescontoTributo     = 0;
valorPagoDescontoCorrecao    = 0;
valorPagoDescontoJuro        = 0;
valorPagoDescontoMulta       = 0;
valorSaldoTributo            = 0;
valorSaldoCorrecao           = 0;
valorSaldoJuro               = 0;
valorSaldoMulta              = 0;
valorSaldoDescontoTributo    = 0;
valorSaldoDescontoCorrecao   = 0;
valorSaldoDescontoJuro       = 0;
valorSaldoDescontoMulta      = 0;
totalParcelado               = 0;
totalPago                    = 0;
totalDevido                  = 0;


/*****************************************************************************************************/
/*                             DÍVIDAS ABERTAS, SUSPENSAS OU PRESCRITAS                              */
/*****************************************************************************************************/
se (situacao != 'PAGA' && situacao != 'PAGA_ENGLOBADA' && situacao != 'PAGA_PARCELAMENTO' && situacao != 'PARCELADA') {
  
  fonteSinteticas.buscaSinteticas(criterio: criterioDivida).each { divida ->
    def chave = divida.creditoTributario.abreviatura
    if (!mapa_creditotributario.containsKey(chave)) {
      mapa_creditotributario[chave] = ["idDividas":[divida.id],"creditoTributarioAbreviatura":chave, "valorTributoAtual":0.00, "valorCorrecaoAtual":0.00, "valorJurosAtual":0.00, "valorMultaAtual":0.00, "valorDevido":0.00, "totalDiferencaPagamentoMaior":0.00, "totalDiferencaPagamentoMenor":0.00]
    } else {
      mapa_creditotributario[chave].idDividas << divida.id
    }
  }

  mapa_creditotributario.each { k, v ->  
    def valoresCalculados = v.idDividas.collate(100).collect {
      def acrescimos = fonteAcrescimos.calcula(parametros:["dividas":"${it.join(',')}","dataBase":dataBase]).collect { it };
      [
        total: ((BigDecimal) acrescimos.sum { it.total }),
        juro: ((BigDecimal) acrescimos.sum { it.juro }),
        correcao: ((BigDecimal) acrescimos.sum { it.correcao }),
        multa: ((BigDecimal) acrescimos.sum { it.multa }),
        valor: ((BigDecimal) acrescimos.sum { it.valor })
      ]
    }
    
    valoresCalculados.each { calculo ->
      v.valorDevido += (calculo.total != null ? ((BigDecimal) calculo.total) : 0)
      v.valorJurosAtual += (calculo.juro != null ? ((BigDecimal) calculo.juro) : 0)
      v.valorCorrecaoAtual += (calculo.correcao != null ? ((BigDecimal) calculo.correcao) : 0)
      v.valorMultaAtual += (calculo.multa != null ? ((BigDecimal) calculo.multa) : 0)
      v.valorTributoAtual += (calculo.valor != null ? ((BigDecimal) calculo.valor) : 0)
    }
  }

  mapa_creditotributario.each { k, v ->   
    se(situacao == 'ABERTO'){
      totalTributoAtual += v.valorTributoAtual
      totalCorrecaoAtual += v.valorCorrecaoAtual
      totalJurosAtual += v.valorJurosAtual
      totalMultaAtual += v.valorMultaAtual
      totalDevido += v.valorDevido
      dividasPorCredito << [
        dataBase: parametros.dataBase.valor?:Datas.hoje(),
        creditoTributarioAbreviatura: v.creditoTributarioAbreviatura,
        situacao: situacao,
        valorTributoAtual: v.valorTributoAtual,
        valorCorrecaoAtual: v.valorCorrecaoAtual,
        valorJurosAtual: v.valorJurosAtual,
        valorMultaAtual: v.valorMultaAtual,
        valorDevido: v.valorDevido,
      ];
    }senao{
      totalTributoAtual += v.valorTributoAtual
      totalCorrecaoAtual = 0
      totalJurosAtual = 0
      totalMultaAtual = 0
      totalDevido += v.valorTributoAtual
      dividasPorCredito << [
        dataBase: parametros.dataBase.valor?:Datas.hoje(),
        creditoTributarioAbreviatura: v.creditoTributarioAbreviatura,
        situacao: situacao,
        valorTributoAtual: v.valorTributoAtual,
        valorCorrecaoAtual: 0,
        valorJurosAtual: 0,
        valorMultaAtual: 0,
        valorDevido: v.valorTributoAtual,
      ];
    }
  } 
}

/*****************************************************************************************************/
/*                             DÍVIDAS PAGAS                                           */
/*****************************************************************************************************/

se (situacao == 'PAGA' || situacao == 'PAGA_ENGLOBADA' || situacao == 'PAGA_PARCELAMENTO') {
  
  Dados.tributos.v2.dividas.busca(criterio: criterioDivida).each { divida ->
    valorDiferenca = 0
    def chave = divida.creditoTributario.abreviatura
    if (!mapa_creditotributario.containsKey(chave)) {
      mapa_creditotributario[chave] =  ["creditoTributarioAbreviatura":chave, "valorDiferencaPagamento":0,"valorTributoAtual":0, "valorCorrecaoAtual":0, "valorJurosAtual":0, "valorMultaAtual":0, "valorDevido":0, "valorDiferencaPagamentoMaior":0, "valorDiferencaPagamentoMenor":0]
    }
    
    mapa_creditotributario.each { k, v ->
      creditoTributarioAbreviatura = divida.creditoTributario.abreviatura 
      se (v.creditoTributarioAbreviatura == creditoTributarioAbreviatura){        
        Dados.tributos.v2.pagamentos.detalhes.valores.busca(criterio: "divida.id = ${divida.id}").each { pagamento ->
         valorDiferencaPagamento = 0
         valorDiferencaPagamento = pagamento.valorDiferencaCorrecao + pagamento.valorDiferencaJuros + pagamento.valorDiferencaMulta + pagamento.valorDiferencaTributo
          mapa_creditotributario[chave].valorTributoAtual += pagamento.valorPagoLancado
          mapa_creditotributario[chave].valorCorrecaoAtual += pagamento.valorPagoCorrecao + pagamento.valorPagoCorrecaoParcelada;
          mapa_creditotributario[chave].valorJurosAtual += pagamento.valorPagoJuros + pagamento.valorPagoJurosParcelado;
          mapa_creditotributario[chave].valorMultaAtual += pagamento.valorPagoMulta + pagamento.valorPagoMultaParcelada;
          mapa_creditotributario[chave].valorDiferencaPagamento += (pagamento.valorDiferencaCorrecao + pagamento.valorDiferencaJuros + pagamento.valorDiferencaMulta + pagamento.valorDiferencaTributo);
          se (valorDiferencaPagamento > 0) {
            mapa_creditotributario[chave].valorDiferencaPagamentoMaior += pagamento.valorDiferencaCorrecao + pagamento.valorDiferencaJuros + pagamento.valorDiferencaMulta + pagamento.valorDiferencaTributo;
          } senao {
            mapa_creditotributario[chave].valorDiferencaPagamentoMenor += pagamento.valorDiferencaCorrecao + pagamento.valorDiferencaJuros + pagamento.valorDiferencaMulta + pagamento.valorDiferencaTributo;
          }
        }
        
      }
    }
  }
  mapa_creditotributario.each { k, v ->
    totalTributoAtual += v.valorTributoAtual
    totalCorrecaoAtual += v.valorCorrecaoAtual
    totalJurosAtual += v.valorJurosAtual
    totalMultaAtual += v.valorMultaAtual
    totalDevido += v.valorTributoAtual + v.valorCorrecaoAtual + v.valorJurosAtual + v.valorMultaAtual
    totalDiferencaPagamentoMenor += v.valorDiferencaPagamentoMenor
    totalDiferencaPagamentoMaior += v.valorDiferencaPagamentoMaior
    
    dividasPorCredito << [
      dataBase: parametros.dataBase.valor?:Datas.hoje(),
      creditoTributarioAbreviatura: v.creditoTributarioAbreviatura,
      situacao: situacao,
      valorTributoAtual: v.valorTributoAtual,
      valorCorrecaoAtual: v.valorCorrecaoAtual,
      valorJurosAtual: v.valorJurosAtual,
      valorMultaAtual: v.valorMultaAtual,
      valorDevido: v.valorTributoAtual + v.valorCorrecaoAtual + v.valorJurosAtual + v.valorMultaAtual,
      valorDiferencaPagamentoMenor: v.valorDiferencaPagamentoMenor,
      valorDiferencaPagamentoMaior: v.valorDiferencaPagamentoMaior,
      valorDiferencaPagamento: v.valorDiferencaPagamento
    ]
  }  
}
/*******************************************************************************************/
/*                                   DÍVIDAS PARCELADAS                                    */
/*******************************************************************************************/


se (situacao == 'PARCELADA') {
  fonteSinteticas.buscaSinteticas(criterio: criterioDivida).each { divida ->
    def chave = divida.creditoTributario.abreviatura
    
    se (parametros.idReceita.valor) {
      criterio += " and receita.id = " + parametros.idReceita.valor;
    }
    
    if (!mapa_creditotributario.containsKey(chave)) {
      mapa_creditotributario[chave] =  ["creditoTributarioAbreviatura":chave, "valorParceladoTributo":0, "valorParceladoCorrecao":0, "valorParceladoJuro":0,
                                        "valorParceladoMulta":0, "valorDescontoTributo":0, "valorDescontoCorrecao":0, "valorDescontoJuro":0, "valorDevido":0, 
                                        "valorDescontoMulta":0, "valorPagoTributo":0, "valorPagoCorrecao":0, "valorPagoJuro":0, "valorPagoMulta":0, 
                                        "valorPagoDescontoTributo":0, "valorPagoDescontoCorrecao":0, "valorPagoDescontoJuro":0, "valorPagoDescontoMulta":0,
                                        "valorSaldoTributo":0, "valorSaldoCorrecao":0, "valorSaldoJuro":0, "valorSaldoMulta":0, "valorSaldoDescontoTributo":0,
                                        "valorSaldoDescontoCorrecao":0, "valorSaldoDescontoJuro":0, "valorSaldoDescontoMulta":0, "valorDiferencaPagamento":0]
    } 
    
    Dados.tributos.v2.parcelamentos.receitas.busca(criterio: "divida.id = ${divida.id}").each { parcRec ->
      mapa_creditotributario.each { k, v ->   
        creditoTributarioAbreviatura = divida.creditoTributario.abreviatura 
        se (v.creditoTributarioAbreviatura == creditoTributarioAbreviatura){
          devidoAgrupado = parcRec.valorTributo + parcRec.valorCorrecao + parcRec.valorJuro + parcRec.valorMulta
          mapa_creditotributario[chave].valorParceladoTributo += parcRec.valorTributo;
          mapa_creditotributario[chave].valorParceladoCorrecao += parcRec.valorCorrecao;
          mapa_creditotributario[chave].valorParceladoJuro += parcRec.valorJuro;
          mapa_creditotributario[chave].valorParceladoMulta += parcRec.valorMulta;
          mapa_creditotributario[chave].valorDescontoTributo += parcRec.valorDescontoTributo;
          mapa_creditotributario[chave].valorDescontoCorrecao += parcRec.valorDescontoCorrecao;
          mapa_creditotributario[chave].valorDescontoJuro += parcRec.valorDescontoJuro;
          mapa_creditotributario[chave].valorDescontoMulta += parcRec.valorDescontoMulta;
          mapa_creditotributario[chave].valorPagoTributo += parcRec.valorPagoTributo;
          mapa_creditotributario[chave].valorPagoCorrecao += parcRec.valorPagoCorrecao;
          mapa_creditotributario[chave].valorPagoJuro += parcRec.valorPagoJuro;
          mapa_creditotributario[chave].valorPagoMulta += parcRec.valorPagoMulta;
          mapa_creditotributario[chave].valorPagoDescontoTributo += parcRec.valorPagoDescontoTributo;
          mapa_creditotributario[chave].valorPagoDescontoCorrecao += parcRec.valorPagoDescontoCorrecao;
          mapa_creditotributario[chave].valorPagoDescontoJuro += parcRec.valorPagoDescontoJuro;
          mapa_creditotributario[chave].valorPagoDescontoMulta += parcRec.valorPagoDescontoMulta;
          mapa_creditotributario[chave].valorSaldoTributo += parcRec.valorSaldoTributo;
          mapa_creditotributario[chave].valorSaldoCorrecao += parcRec.valorSaldoCorrecao;
          mapa_creditotributario[chave].valorSaldoJuro += parcRec.valorSaldoJuro;
          mapa_creditotributario[chave].valorSaldoMulta += parcRec.valorSaldoMulta;
          mapa_creditotributario[chave].valorSaldoDescontoTributo += parcRec.valorSaldoDescontoTributo;
          mapa_creditotributario[chave].valorSaldoDescontoCorrecao += parcRec.valorSaldoDescontoCorrecao;
          mapa_creditotributario[chave].valorSaldoDescontoJuro += parcRec.valorSaldoDescontoJuro;
          mapa_creditotributario[chave].valorSaldoDescontoMulta += parcRec.valorSaldoDescontoMulta;
          mapa_creditotributario[chave].valorDiferencaPagamento += parcRec.valorDiferencaPagamento;
          mapa_creditotributario[chave].valorDevido += devidoAgrupado
        }
      }    
    }
  }
  mapa_creditotributario.each { k, v ->
    totalParcelado += (
      v.valorParceladoTributo +
      v.valorParceladoCorrecao +
      v.valorParceladoJuro +
      v.valorParceladoMulta -
      v.valorDescontoTributo -
      v.valorDescontoCorrecao -
      v.valorDescontoJuro -
      v.valorDescontoMulta
    );
    totalPago += (
      v.valorPagoTributo +
      v.valorPagoCorrecao +
      v.valorPagoJuro +
      v.valorPagoMulta +
      v.valorDiferencaPagamento -
      v.valorPagoDescontoTributo -
      v.valorPagoDescontoCorrecao -
      v.valorPagoDescontoJuro -
      v.valorPagoDescontoMulta
    );
    totalDevido += (
      v.valorSaldoTributo +
      v.valorSaldoCorrecao +
      v.valorSaldoJuro +
      v.valorSaldoMulta -
      v.valorSaldoDescontoTributo -
      v.valorSaldoDescontoCorrecao -
      v.valorSaldoDescontoJuro -
      v.valorSaldoDescontoMulta
    );
    
    dividasParceladasPorCredito << [
      situacaoDivida: situacao,
      creditoTributarioAbreviatura: v.creditoTributarioAbreviatura,
      valorParceladoTributo: v.valorParceladoTributo,
      valorParceladoCorrecao: v.valorParceladoCorrecao,
      valorParceladoJuro: v.valorParceladoJuro,
      valorParceladoMulta: v.valorParceladoMulta,
      valorDescontoTributo: v.valorDescontoTributo,
      valorDescontoCorrecao: v.valorDescontoCorrecao,
      valorDescontoJuro: v.valorDescontoJuro,
      valorDescontoMulta: v.valorDescontoMulta,
      valorPagoTributo: v.valorPagoTributo,
      valorPagoCorrecao: v.valorPagoCorrecao,
      valorPagoJuro: v.valorPagoJuro,
      valorPagoMulta: v.valorPagoMulta,
      valorPagoDescontoTributo: v.valorPagoDescontoTributo,
      valorPagoDescontoCorrecao: v.valorPagoDescontoCorrecao,
      valorPagoDescontoJuro: v.valorPagoDescontoJuro,
      valorPagoDescontoMulta: v.valorPagoDescontoMulta,
      valorSaldoTributo: v.valorSaldoTributo,
      valorSaldoCorrecao: v.valorSaldoCorrecao,
      valorSaldoJuro: v.valorSaldoJuro,
      valorSaldoMulta: v.valorSaldoMulta,
      valorSaldoDescontoTributo: v.valorSaldoDescontoTributo,
      valorSaldoDescontoCorrecao: v.valorSaldoDescontoCorrecao,
      valorSaldoDescontoJuro: v.valorSaldoDescontoJuro,
      valorSaldoDescontoMulta: v.valorSaldoDescontoMulta,
      valorDiferencaPagamento: v.valorDiferencaPagamento,
      valorDevido: v.valorDevido
    ];
  }  
}

somatorios = [
  totalTributoAtual: totalTributoAtual,
  totalCorrecaoAtual:totalCorrecaoAtual,
  totalJurosAtual: totalJurosAtual,
  totalMultaAtual: totalMultaAtual,
  totalDevido: totalDevido,
  totalPago: totalPago,
  totalParcelado: totalParcelado,
  totalDiferencaPagamentoMenor: totalDiferencaPagamentoMenor,
  totalDiferencaPagamentoMaior: totalDiferencaPagamentoMaior,
  dataBase: parametros.dataBase.valor?:Datas.hoje(),
  situacao: situacao,
  dividasPorCredito: dividasPorCredito,
  dividasParceladasPorCredito: dividasParceladasPorCredito
];
imprimir somatorios
imprimir "Inserindo linha no relatório";
fonte.inserirLinha(somatorios);

retornar fonte;
