fonteTributos = Dados.tributos.v2;
fonteSinteticas = Dados.tributos.v2.dividas.sinteticas;
fonteAcrescimos = Dados.tributos.v2.acrescimos.dividas;
fonteReceitas = Dados.tributos.v2.receitas;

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
  valorDevido: Esquema.numero,
  valorTributoInscrito: Esquema.numero,
  valorCorrecaoInscrito: Esquema.numero,
  valorJurosInscrito: Esquema.numero,
  valorMultaInscrito: Esquema.numero,
  valorTributoAtual: Esquema.numero,
  valorCorrecaoAtual: Esquema.numero,
  valorJurosAtual: Esquema.numero,
  valorMultaAtual: Esquema.numero,
  valorPagoTributo: Esquema.numero,
  valorPagoCorrecao: Esquema.numero,
  valorPagoJuro: Esquema.numero,
  valorPagoMulta: Esquema.numero,
  valorDiferencaPagamento: Esquema.numero,
  valorDescontoParcelamento: Esquema.numero,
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
  contribuinte: Esquema.objeto([
    codigo: Esquema.inteiro,
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter
  ]),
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
  totalDiferencaPagamentoMaior: Esquema.numero,
  totalTributoInscrito: Esquema.numero,
  totalCorrecaoInscrito: Esquema.numero,
  totalJurosInscrito: Esquema.numero,
  totalDescontoParcelamento: Esquema.numero
];


fonte = Dados.dinamico.v2.novo(esquema);
/********************************************************************************/
/*                                 Filtros                                      */
/********************************************************************************/

criterioSituacao = "";
se (!parametros.situacao?.valor) {
  suspender "O filtro situação da dívida é obrigatório para emissão desse relatório";
}


criterioExePro = ''
protestada = parametros?.protestada?.selecionado;
executada = parametros?.executada?.selecionado;

se(protestada != null && executada != null){
  criterioExePro = " and executada = '${executada}' and protestada = '${protestada}'"
}senao{
  se(protestada != null){
    criterioExePro = " and protestada = '${protestada}'"
  }senao{
    se(executada != null){
      criterioExePro = " and executada = '${executada}'"
    }senao{
      criterioExePro = ""
    }
  }
}


situacao = parametros.situacao.valor;
criterioSituacaoDivida = "situacao = '$situacao'";
se (situacao == "PAGA") {
  criterioSituacaoDivida = "situacao in ('PAGA', 'PAGA_PARCELAMENTO', 'PAGA_ENGLOBADA')";
}

se (situacao == "PAGA" && parametros.possuiPagamento?.selecionado?.valor == 'SIM') {
  criterioSituacaoDivida = "(dataPagamento is not null or dataPagamentoEmParcelamento is not null)";
}

criterioCreditoDivida = ""
se (parametros.idscreditoExcessao?.valor != nulo) {
  criterioCreditoDivida = "(creditoTributario.id not in (" + parametros.idscreditoExcessao?.valor + "))";
}senao{
  se(parametros.idsCreditosTributarios?.valor != nulo){
    criterioCreditoDivida = "(creditoTributario.id in (" + parametros.idsCreditosTributarios?.valor + "))"
  }
}


criterioReceita = montarfiltros.generico("receita", parametros.idReceita, nulo, nulo);
criterioContribuinte = ""
se (parametros.idContribuinte?.valor != nulo){
  criterioContribuinte = "contribuinte.id in (" + parametros.idContribuinte?.valor + ")";
}


criterioContribuinteSintetico = ""
se (parametros.idContribuinte?.valor != nulo){
  criterioContribuinteSintetico = "idContribuinte in (" + parametros.idContribuinte?.valor + ")";
}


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
criterioBairro += montarfiltros.generico("enderecoContribuinte.bairro", parametros.idBairro, parametros.bairroDe, parametros.bairroAte);
se (!criterioBairro.vazio()) {
  criterioBairro += " or "; criterioBairro += montarfiltros.generico("imovel.bairro", parametros.idBairro, parametros.bairroDe, parametros.bairroAte);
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
    ref = fonteTributos.imoveis.busca(criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true);
    se (ref.id) {
      criterioReferente = "divida.idImovel = " + ref.id;
      criterioReferenteDivida = "idImovel = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'ECONOMICO') {
    ref = fonteTributos.economicos.busca(criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true);
    se (ref.id) {
      criterioReferente = "divida.idEconomico = " + ref.id;
      criterioReferenteDivida = "idEconomico = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'NOTA_AVULSA') {
    ref = fonteTributos.notasAvulsas.busca(criterio: "codigo = '" + parametros.codigoReferente.valor + "'", primeiro: true);
    se (ref.id) {
      criterioReferente = "divida.idNotaAvulsa = " + ref.id;
      criterioReferenteDivida = "idNotaAvulsa = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'CONTRIBUICAO_MELHORIA') {
    ref = fonteTributos.contribuicoesMelhorias.busca(
      criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true);
    se (ref.id) {
      criterioReferente = "divida.idContribuicaoMelhoria = " + ref.id;
      criterioReferenteDivida = "idContribuicaoMelhoria = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'TRANSFERENCIA_IMOVEIS') {
    ref = fonteTributos.transferenciasImoveis.busca(criterio: "codigoPorAno = '" + parametros.codigoReferente.valor + "'", primeiro: true);
    se (ref.id) {
      criterioReferente = "divida.idTransferenciaImoveis = " + ref.id;
      criterioReferenteDivida = "idTransferenciaImoveis = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'RECEITA_DIVERSA') {
    ref = fonteTributos.receitasDiversas.busca(criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true);
    se (ref.id) {
      criterioReferente = "divida.idReceitaDiversa = " + ref.id;
      criterioReferenteDivida = "idReceitaDiversa = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'PROJETOS') {
    ref = fonteTributos.obras.busca(criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true);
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
  criterioDataPagamento = montarfiltros.data("divida.dataPagamento", parametros.dataPagamento, parametros.dataPagamentoDe, parametros.dataPagamentoAte);
  criterioDataPagamentoDivida = montarfiltros.data("dataPagamento", parametros.dataPagamento, parametros.dataPagamentoDe, parametros.dataPagamentoAte);
  se (situacao == 'PAGA') {
    criterioDataPagamentoEmParcelamento = montarfiltros.data("divida.dataPagamentoEmParcelamento", parametros.dataPagamento, parametros.dataPagamentoDe, parametros.dataPagamentoAte);
    criterioDataPagamentoEmParcelamentoDivida = montarfiltros.data("dataPagamentoEmParcelamento", parametros.dataPagamento, parametros.dataPagamentoDe, parametros.dataPagamentoAte);
    criterioDataPagamento = "($criterioDataPagamento or $criterioDataPagamentoEmParcelamento)";
    criterioDataPagamentoDivida = "($criterioDataPagamentoDivida or $criterioDataPagamentoEmParcelamentoDivida)";
  }
}


criterioDataCredito = "";
se (parametros.dataCredito?.valor) {
  criterioDataCredito = montarfiltros.data("dataCredito", parametros.dataCredito, nulo, nulo);
  se (situacao == 'PAGA') {
    criterioDataCreditoEmParcelamento = montarfiltros.data("dataCredito", parametros.dataCredito, nulo, nulo);
    criterioDataCredito = "($criterioDataCredito or $criterioDataCreditoEmParcelamento)"
  }
}


criterioTipoBaixa = "";
se (parametros.tipoBaixa?.selecionado?.valor) {
  criterioTipoBaixa = montarfiltros.listaDeOpcoes("tipoBaixa", parametros.tipoBaixa);
  se (situacao == 'PAGA') {
    criterioTipoBaixaEmParcelamento = montarfiltros.listaDeOpcoes("tipoBaixa", parametros.tipoBaixa);
    criterioTipoBaixa = "($criterioTipoBaixa or $criterioTipoBaixaEmParcelamento)"
  }
}


criterioTipoPagamento = "";
se (parametros.tipoPagamento?.selecionado?.valor) {
  criterioTipoPagamento = montarfiltros.listaDeOpcoes("tipoPagamento", parametros.tipoPagamento);
  se (situacao == 'PAGA') {
    criterioTipoPagamentoEmParcelamento = montarfiltros.listaDeOpcoes("tipoPagamento", parametros.tipoPagamento);
    criterioTipoPagamento = "($criterioTipoPagamento or $criterioTipoPagamentoEmParcelamento)"
  }
}


/**************************************** Junção dos filtros ****************************************/
//criterio fonte dividas
criterioDivida = montarfiltros.juntar([
  criterioSituacaoDivida, criterioCreditoDivida, criterioContribuinte, criterioImovel, criterioEconomico, 
  criterioDataVencimentoDivida, criterioAno, criterioOptanteSimples, criterioBairro, criterioDistrito, 
  criterioLogradouro, criterioCondominio, criterioReferenteDivida, criterioReceita, criterioDataPagamentoDivida, 
  criterioDataCredito, criterioTipoBaixa, criterioTipoPagamento
]);


//criterio dividas sintetico
criterioDividaSintetico = montarfiltros.juntar([
  criterioSituacaoDivida, criterioCreditoDivida, criterioContribuinteSintetico, criterioImovel, criterioEconomico, 
  criterioDataVencimentoDivida, criterioAno, criterioOptanteSimples, criterioBairro, criterioDistrito, 
  criterioLogradouro, criterioCondominio, criterioReferenteDivida, criterioReceita, criterioDataPagamentoDivida, 
  criterioDataCredito, criterioTipoBaixa, criterioTipoPagamento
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
  se(criterioExePro != ''){
    fonteSinteticas.buscaSinteticas(criterio: criterioDividaSintetico).each { 
      divida ->
      filtro = "id = ${divida.id}" + criterioExePro;
      Dados.tributos.v2.dividas.busca(criterio: filtro).each { 
        dividaD ->
        
        def chave = divida.idContribuinte + "_" + divida.creditoTributario.abreviatura;
        if (!mapa_creditotributario.containsKey(chave)) {      
          mapa_creditotributario[chave] =  ["idContribuinte":divida.idContribuinte, "idDividas":[divida.id],"creditoTributarioAbreviatura":divida.creditoTributario.abreviatura, "valorTributoAtual":0.00, "valorCorrecaoAtual":0.00, "valorJurosAtual":0.00, "valorMultaAtual":0.00, "valorDevido":0, "totalDiferencaPagamentoMaior":0, "totalDiferencaPagamentoMenor":0.00]
        } else {
          mapa_creditotributario[chave].idDividas  << divida.id
        }
      }
    }
  }senao{
    fonteSinteticas.buscaSinteticas(criterio: criterioDividaSintetico).each { 
      divida ->
      
      def chave = divida.idContribuinte + "_" + divida.creditoTributario.abreviatura
      if (!mapa_creditotributario.containsKey(chave)) {      
        mapa_creditotributario[chave] =  ["idContribuinte":divida.idContribuinte, "idDividas":[divida.id],"creditoTributarioAbreviatura":divida.creditoTributario.abreviatura, "valorTributoAtual":0.00, "valorCorrecaoAtual":0.00, "valorJurosAtual":0.00, "valorMultaAtual":0.00, "valorDevido":0.00, "totalDiferencaPagamentoMaior":0.00, "totalDiferencaPagamentoMenor":0.00]
      } else {
        mapa_creditotributario[chave].idDividas  << divida.id
      }
    }
  }
  
def listaAbreviaturas = [];
se (parametros.idReceita?.valor != null) {
    filtroReceitas = "id in (" + parametros.idReceita?.valor + ")";

    listaDeReceitas = fonteReceitas.busca(criterio: filtroReceitas);

    se (listaDeReceitas.size() > 0) {
        listaAbreviaturas = listaDeReceitas.collect { it.abreviatura };
    }
}

mapa_creditotributario.each { k, v ->
    idDividas = v.idDividas
    
    def valoresCalculados = idDividas.collate(100).collect {
        acrescimos = [];
        valoresAcrescimos = fonteAcrescimos.calcula(parametros:["dividas":"${it.join(',')}","dataBase":dataBase]).collect {
            meuAcrescimo ->
            
            se (listaAbreviaturas.isEmpty() || meuAcrescimo.abreviatura in listaAbreviaturas) {
                acrescimos << meuAcrescimo;
            }
        };
        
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
  
  // Reagrupar entradas do mapa por contribuinte para emitir uma linha por contribuinte
  def mapaContribuintes = [:];
  mapa_creditotributario.each { k, v ->
    def idContrib = v.idContribuinte;
    if (!mapaContribuintes.containsKey(idContrib)) {
      mapaContribuintes[idContrib] = [];
    }
    mapaContribuintes[idContrib] << v;
  }
  
  mapaContribuintes.each { idContribuinteChave, creditos ->
    dadosContribuintes = Dados.tributos.v2.contribuintes.busca(criterio: "id = ${idContribuinteChave}")
    percorrer (dadosContribuintes) { itemContribuintes ->
      contribuinte = [
        codigo: itemContribuintes.codigo,
        nome: itemContribuintes.nome,
        cpfCnpj: itemContribuintes.cpfCnpj
      ];
    }
    
    dividasPorCredito = []
    totalTributoAtual = 0
    totalCorrecaoAtual = 0
    totalJurosAtual = 0
    totalMultaAtual = 0
    totalDevido = 0
    
    creditos.each { v ->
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
        totalDevido += v.valorTributoAtual
        dividasPorCredito << [
          dataBase: parametros.dataBase.valor?:Datas.hoje(),
          creditoTributarioAbreviatura: v.creditoTributarioAbreviatura,
          situacao: situacao,
          valorTributoAtual: v.valorTributoAtual,
          valorCorrecaoAtual: 0,
          valorJurosAtual: 0,
          valorMultaAtual: 0,
          valorDevido: v.valorDevido,
        ];
      }
    }
    
    somatorios = [
      totalTributoAtual: totalTributoAtual,
      contribuinte: contribuinte,
      totalCorrecaoAtual: totalCorrecaoAtual,
      totalJurosAtual: totalJurosAtual,
      totalMultaAtual: totalMultaAtual,
      totalDevido: totalDevido,
      dataBase: parametros.dataBase.valor?:Datas.hoje(),
      situacao: situacao,
      dividasPorCredito: dividasPorCredito
    ];
    imprimir somatorios
    imprimir "Inserindo linha no relatório";
    fonte.inserirLinha(somatorios);    
  }
} senao {
  
  situacaoDividaFormatada = [
    valor: situacao,
    descricao: situacao
  ];
  
  dividasAgrupadasPorContribuinte = [:];
  dividasNaoAgrupadas = [];
  
  filtroDividas = criterioDivida + criterioExePro
  for (def divida : fonteTributos.dividas.busca(criterio: filtroDividas)) {
    dividasNaoAgrupadas << divida;
  }
  
  totalDividas = dividasNaoAgrupadas.size();
  
  offset = 0;
  limit = 200;
  
  percorrer( enquanto: { offset <= totalDividas } ) {
    toOffset = (offset + limit) >= totalDividas ? totalDividas : (offset + limit)
    
    dividasAgrupadasPorContribuinte = dividasNaoAgrupadas.subList(offset, toOffset).groupBy{ d -> d.contribuinte.id }
    
    dividasAgrupadasPorContribuinte.each { idContribuinte, dividasPorContribuinte ->
      respostaContribuinte = fonteTributos.contribuintes.busca(
        criterio: "id = " + idContribuinte, primeiro: true
      );
      
      contribuinte = [
        codigo: respostaContribuinte.codigo,
        nome: respostaContribuinte.nome,
        cpfCnpj: respostaContribuinte.cpfCnpj
      ];
      
      dividasPorCredito = [];
      dividasParceladasPorCredito = [];
      
      totalTributoInscrito = 0;
      totalCorrecaoInscrito = 0;
      totalJurosInscrito = 0;
      totalMultaInscrito = 0;
      totalTributoAtual = 0;
      totalCorrecaoAtual = 0;
      totalJurosAtual = 0;
      totalMultaAtual = 0;
      totalPago = 0;
      totalDiferencaPagamentoMaior = 0;
      totalDiferencaPagamentoMenor = 0;
      totalDescontoParcelamento = 0;
      totalDevido = 0;
      totalParcelado = 0;
      
      dividasAgrupadasCreditoContribuinte = [:];
      
      for (def divida : dividasPorContribuinte) {
        if (dividasAgrupadasCreditoContribuinte[divida.creditoTributario.id]) {
          dividasAgrupadasCreditoContribuinte[divida.creditoTributario.id] << divida;
        } else {
          dividasAgrupadasCreditoContribuinte[divida.creditoTributario.id] = [divida];
        }
      }
      
      dividasAgrupadasCreditoContribuinte.each { idCredito, dividasPorCreditoContribuinte ->
        
        /***********************************************************************************************/
        /*                                        DÍVIDAS PAGAS                                        */
        /***********************************************************************************************/
        se (situacao == 'PAGA'
            || situacao == 'PAGA_ENGLOBADA'
            || situacao == 'PAGA_PARCELAMENTO') {
          valorTributoInscritoAgrupado = 0;
          valorCorrecaoInscritoAgrupado = 0;
          valorJurosInscritoAgrupado = 0;
          valorMultaInscritoAgrupado = 0;
          valorPagoTributoAgrupado = 0;
          valorPagoCorrecaoAgrupado = 0;
          valorPagoJuroAgrupado = 0;
          valorPagoMultaAgrupado = 0;
          valorDiferencaPagamentoAgrupado = 0;
          valorDescontoParcelamentoAgrupado = 0;
          valorDevidoAgrupado = 0;
          
          for (def div : dividasPorCreditoContribuinte) {
            valorPagoTributoDiv = 0;
            valorPagoCorrecaoDiv = 0;
            valorPagoJuroDiv = 0;
            valorPagoMultaDiv = 0;
            valorDiferenca = 0;
            
            criterio = ["divida.id = " + div.id];
            
            se (parametros.idReceita.valor) {
              criterio << "receita.id = " + parametros.idReceita.valor;
            }
            
            se (parametros.dataPagamento?.valor || parametros.dataPagamentoDe?.valor || parametros.dataPagamentoAte?.valor)  {
              criterio << montarfiltros.data(
                "dataPagamento", parametros.dataPagamento, parametros.dataPagamentoDe, parametros.dataPagamentoAte
              );
            }
            
            se (parametros.dataCredito?.valor)  {
              criterio << montarfiltros.data(
                "dataCredito", parametros.dataCredito, nulo, nulo
              );
            }
            
            se (parametros.tipoPagamento?.valor)  {
              criterio << montarfiltros.listaDeOpcoes(
                "tipoPagamento", parametros.tipoPagamento
              );
            }
            
            se (parametros.tipoBaixa?.valor)  {
              criterio << montarfiltros.listaDeOpcoes(
                "tipoBaixa", parametros.tipoBaixa
              );
            }
            
            respostaPagtosDetalhes = fonteTributos.pagamentos.detalhes.valores.busca(criterio: criterio.join(' and '));
            for(def det : respostaPagtosDetalhes) {
              valorPagoTributoDiv += det.valorPagoLancado;
              valorPagoCorrecaoDiv += det.valorPagoCorrecao + det.valorPagoCorrecaoParcelada;
              valorPagoJuroDiv += det.valorPagoJuros + det.valorPagoJurosParcelado;
              valorPagoMultaDiv += det.valorPagoMulta + det.valorPagoMultaParcelada;
              valorDiferenca += (
                det.valorDiferencaCorrecao +
                det.valorDiferencaJuros +
                det.valorDiferencaMulta +
                det.valorDiferencaTributo
              );
            }
            
            devidoAgrupado = (
              valorPagoTributoDiv +
              valorPagoCorrecaoDiv +
              valorPagoJuroDiv +
              valorPagoMultaDiv
            );
            
            valorTributoInscritoAgrupado += div.valorTributoInscrito;
            valorCorrecaoInscritoAgrupado += div.valorCorrecaoInscrito;
            valorJurosInscritoAgrupado += div.valorJurosInscrito;
            valorMultaInscritoAgrupado += div.valorMultaInscrito;
            valorPagoTributoAgrupado += valorPagoTributoDiv;
            valorPagoCorrecaoAgrupado += valorPagoCorrecaoDiv;
            valorPagoJuroAgrupado += valorPagoJuroDiv;
            valorPagoMultaAgrupado += valorPagoMultaDiv;
            valorDiferencaPagamentoAgrupado += valorDiferenca;
            valorDescontoParcelamentoAgrupado += div.valorDescontoParcelamento;
            valorDevidoAgrupado += devidoAgrupado;
          }
          
          se (valorDevidoAgrupado > 0) {
            divida = [
              situacao: situacao,
              creditoTributarioAbreviatura: dividasPorCreditoContribuinte[0].creditoTributario.abreviatura,
              valorTributoInscrito: valorTributoInscritoAgrupado,
              valorCorrecaoInscrito: valorCorrecaoInscritoAgrupado,
              valorJurosInscrito: valorJurosInscritoAgrupado,
              valorMultaInscrito: valorMultaInscritoAgrupado,
              valorPagoTributo: valorPagoTributoAgrupado,
              valorPagoCorrecao: valorPagoCorrecaoAgrupado,
              valorPagoJuro: valorPagoJuroAgrupado,
              valorPagoMulta: valorPagoMultaAgrupado,
              valorDiferencaPagamento: valorDiferencaPagamentoAgrupado,
              valorDescontoParcelamento: valorDescontoParcelamentoAgrupado,
              valorDevido: valorDevidoAgrupado
            ];
            
            totalTributoInscrito += divida.valorTributoInscrito;
            totalCorrecaoInscrito += divida.valorCorrecaoInscrito;
            totalJurosInscrito += divida.valorJurosInscrito;
            totalMultaInscrito += divida.valorMultaInscrito;
            totalTributoAtual += valorPagoTributoAgrupado;
            totalCorrecaoAtual += valorPagoCorrecaoAgrupado;
            totalJurosAtual += valorPagoJuroAgrupado;
            totalMultaAtual += valorPagoMultaAgrupado;
            se (divida.valorDiferencaPagamento > 0) {
              totalDiferencaPagamentoMaior += divida.valorDiferencaPagamento;
            } senao {
              totalDiferencaPagamentoMenor += divida.valorDiferencaPagamento;
            }
            totalDescontoParcelamento += divida.valorDescontoParcelamento;
            totalDevido += divida.valorDevido;
            
            dividasPorCredito << divida;
          }
          
        } senao {
          se (situacao == 'PARCELADA') {
            
            /*******************************************************************************************/
            /*                                   DÍVIDAS PARCELADAS                                    */
            /*******************************************************************************************/
            
            valorParceladoTributo = 0;
            valorParceladoCorrecao = 0;
            valorParceladoJuro = 0;
            valorParceladoMulta = 0;
            valorDescontoTributo = 0;
            valorDescontoCorrecao = 0;
            valorDescontoJuro = 0;
            valorDescontoMulta = 0;
            valorPagoTributo = 0;
            valorPagoCorrecao = 0;
            valorPagoJuro = 0;
            valorPagoMulta = 0;
            valorPagoDescontoTributo = 0;
            valorPagoDescontoCorrecao = 0;
            valorPagoDescontoJuro = 0;
            valorPagoDescontoMulta = 0;
            valorSaldoTributo = 0;
            valorSaldoCorrecao = 0;
            valorSaldoJuro = 0;
            valorSaldoMulta = 0;
            valorSaldoDescontoTributo = 0;
            valorSaldoDescontoCorrecao = 0;
            valorSaldoDescontoJuro = 0;
            valorSaldoDescontoMulta = 0;
            valorDiferencaPagamento = 0;
            
            percorrer(dividasPorCreditoContribuinte) { div ->
              
              criterio = "divida.id = " + div.id;
              
              se (parametros.idReceita.valor) {
                criterio += " and receita.id = " + parametros.idReceita.valor;
              }
              
              respostaParcReceitas = fonteTributos.parcelamentos.receitas.busca(criterio: criterio);
              
              percorrer(respostaParcReceitas) { parcRec ->
                
                valorParceladoTributo += parcRec.valorTributo;
                valorParceladoCorrecao += parcRec.valorCorrecao;
                valorParceladoJuro += parcRec.valorJuro;
                valorParceladoMulta += parcRec.valorMulta;
                valorDescontoTributo += parcRec.valorDescontoTributo;
                valorDescontoCorrecao += parcRec.valorDescontoCorrecao;
                valorDescontoJuro += parcRec.valorDescontoJuro;
                valorDescontoMulta += parcRec.valorDescontoMulta;
                valorPagoTributo += parcRec.valorPagoTributo;
                valorPagoCorrecao += parcRec.valorPagoCorrecao;
                valorPagoJuro += parcRec.valorPagoJuro;
                valorPagoMulta += parcRec.valorPagoMulta;
                valorPagoDescontoTributo += parcRec.valorPagoDescontoTributo;
                valorPagoDescontoCorrecao += parcRec.valorPagoDescontoCorrecao;
                valorPagoDescontoJuro += parcRec.valorPagoDescontoJuro;
                valorPagoDescontoMulta += parcRec.valorPagoDescontoMulta;
                valorSaldoTributo += parcRec.valorSaldoTributo;
                valorSaldoCorrecao += parcRec.valorSaldoCorrecao;
                valorSaldoJuro += parcRec.valorSaldoJuro;
                valorSaldoMulta += parcRec.valorSaldoMulta;
                valorSaldoDescontoTributo += parcRec.valorSaldoDescontoTributo;
                valorSaldoDescontoCorrecao += parcRec.valorSaldoDescontoCorrecao;
                valorSaldoDescontoJuro += parcRec.valorSaldoDescontoJuro;
                valorSaldoDescontoMulta += parcRec.valorSaldoDescontoMulta;
                valorDiferencaPagamento += parcRec.valorDiferencaPagamento;
              }
              
            }
            
            divida = [
              situacaoDivida: situacao,
              creditoTributarioAbreviatura: dividasPorCreditoContribuinte[0].creditoTributario.abreviatura,
              valorParceladoTributo: valorParceladoTributo,
              valorParceladoCorrecao: valorParceladoCorrecao,
              valorParceladoJuro: valorParceladoJuro,
              valorParceladoMulta: valorParceladoMulta,
              valorDescontoTributo: valorDescontoTributo,
              valorDescontoCorrecao: valorDescontoCorrecao,
              valorDescontoJuro: valorDescontoJuro,
              valorDescontoMulta: valorDescontoMulta,
              valorPagoTributo: valorPagoTributo,
              valorPagoCorrecao: valorPagoCorrecao,
              valorPagoJuro: valorPagoJuro,
              valorPagoMulta: valorPagoMulta,
              valorPagoDescontoTributo: valorPagoDescontoTributo,
              valorPagoDescontoCorrecao: valorPagoDescontoCorrecao,
              valorPagoDescontoJuro: valorPagoDescontoJuro,
              valorPagoDescontoMulta: valorPagoDescontoMulta,
              valorSaldoTributo: valorSaldoTributo,
              valorSaldoCorrecao: valorSaldoCorrecao,
              valorSaldoJuro: valorSaldoJuro,
              valorSaldoMulta: valorSaldoMulta,
              valorSaldoDescontoTributo: valorSaldoDescontoTributo,
              valorSaldoDescontoCorrecao: valorSaldoDescontoCorrecao,
              valorSaldoDescontoJuro: valorSaldoDescontoJuro,
              valorSaldoDescontoMulta: valorSaldoDescontoMulta,
              valorDiferencaPagamento: valorDiferencaPagamento
            ];
            
            dividasParceladasPorCredito << divida;
            
            totalParcelado += (
              valorParceladoTributo +
              valorParceladoCorrecao +
              valorParceladoJuro +
              valorParceladoMulta -
              valorDescontoTributo -
              valorDescontoCorrecao -
              valorDescontoJuro -
              valorDescontoMulta
            );
            totalPago += (
              valorPagoTributo +
              valorPagoCorrecao +
              valorPagoJuro +
              valorPagoMulta +
              valorDiferencaPagamento -
              valorPagoDescontoTributo -
              valorPagoDescontoCorrecao -
              valorPagoDescontoJuro -
              valorPagoDescontoMulta
            );
            totalDevido += (
              valorSaldoTributo +
              valorSaldoCorrecao +
              valorSaldoJuro +
              valorSaldoMulta -
              valorSaldoDescontoTributo -
              valorSaldoDescontoCorrecao -
              valorSaldoDescontoJuro -
              valorSaldoDescontoMulta
            );
            
          }
        }
        
      }
      
      dividasAgrupadasCreditoContribuinte = [:];
      
      
      se (dividasPorCredito[0] || dividasParceladasPorCredito[0]) {
        somatoriosPorContribuinte = [
          dataBase: parametros.dataBase?.valor?:Datas.hoje(),
          contribuinte: contribuinte,
          situacao: situacao,
          totalTributoInscrito: totalTributoInscrito,
          totalCorrecaoInscrito: totalCorrecaoInscrito,
          totalJurosInscrito: totalJurosInscrito,
          totalMultaInscrito: totalMultaInscrito,
          totalTributoAtual: totalTributoAtual,
          totalCorrecaoAtual: totalCorrecaoAtual,
          totalJurosAtual: totalJurosAtual,
          totalMultaAtual: totalMultaAtual,
          totalPago: totalPago,
          totalDiferencaPagamentoMaior: totalDiferencaPagamentoMaior,
          totalDiferencaPagamentoMenor: totalDiferencaPagamentoMenor,
          totalDescontoParcelamento: totalDescontoParcelamento,
          totalDevido: totalDevido,
          totalParcelado: totalParcelado,
          dividasPorCredito: dividasPorCredito,
          dividasParceladasPorCredito: dividasParceladasPorCredito
        ];
        fonte.inserirLinha(somatoriosPorContribuinte);
      }
    }
    
    offset += limit;
  }
}
retornar fonte;
