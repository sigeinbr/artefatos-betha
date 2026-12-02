FonteTributos = Dados.tributos.v2;
menorIgual = parametros.menorIgual?.valor?:0;
enumerador = importar "enumerador";
montarfiltros = importar "montarfiltros";

esquema_divida_receitas = Esquema.lista(Esquema.objeto([
  codigo: Esquema.inteiro,
  creditoReceita: Esquema.objeto([
    receita: Esquema.objeto([
      descricao: Esquema.caracter,
      abreviatura: Esquema.caracter,
      classificacao: enumerador.esquema
    ])
  ]),
  valorTributoInscrito: Esquema.numero,
  valorCorrecaoInscrito: Esquema.numero,
  valorJuroInscrito: Esquema.numero,
  valorMultaInscrito: Esquema.numero,
  valorTributoAtual: Esquema.numero
]));

esquema_dividas = Esquema.lista(Esquema.objeto([
  codigo: Esquema.inteiro,
  parcela: Esquema.inteiro,
  dataVencimento: Esquema.data,
  ano: Esquema.inteiro,
  creditoTributario: Esquema.objeto([
    abreviatura: Esquema.caracter,
    descricao: Esquema.caracter
  ]),
  executada: Esquema.caracter,
  protestada: Esquema.caracter,
  situacaoDivida: Esquema.caracter,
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
  valorDevido: Esquema.numero,
  valorPagoDivida: Esquema.caracter,
  receitas: esquema_divida_receitas
]));

esquema = [
  contribuinte: Esquema.objeto([
    codigo: Esquema.inteiro,
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter
  ]),
  endereco: Esquema.objeto([
    apartamento: Esquema.caracter,
    bloco: Esquema.caracter,
    cep: Esquema.caracter,
    complemento: Esquema.caracter,
    numero: Esquema.caracter,
    bairro: Esquema.objeto([
      nome: Esquema.caracter
    ]),
    logradouro: Esquema.objeto([
      codigo: Esquema.inteiro,
      nome: Esquema.caracter,
      tipoLogradouroDescricao: Esquema.caracter
    ]),
    municipio: Esquema.objeto([
      nome: Esquema.caracter,
      estado: Esquema.objeto([
        uf: Esquema.caracter
      ])
    ])
  ]),
  telefone: Esquema.objeto([
    numero: Esquema.caracter,
    tipo: enumerador.esquema
  ]),
  totalTributoInscrito: Esquema.numero,
  totalCorrecaoInscrito: Esquema.numero,
  totalJurosInscrito: Esquema.numero,
  totalMultaInscrito: Esquema.numero,
  totalTributoAtual: Esquema.numero,
  totalCorrecaoAtual: Esquema.numero,
  totalJurosAtual: Esquema.numero,
  totalMultaAtual: Esquema.numero,
  totalPago: Esquema.numero,
  totalDiferencaPagamento: Esquema.numero,
  totalDescontoParcelamento: Esquema.numero,
  totalDevido: Esquema.numero,
  filtroSituacao: Esquema.caracter,
  dividas: esquema_dividas
];

fonte = Dados.dinamico.v2.novo(esquema);

/****************************************************************************************************/
/*                                             Filtros                                              */
/****************************************************************************************************/

criterioContribuinte = montarfiltros.generico(
  "contribuinte", parametros.idContribuinte, parametros.contribuinteDe, parametros.contribuinteAte
);

criterioDataVencimento = montarfiltros.data(
  "dataVencimento", parametros.dataVencimento, parametros.dataVencimentoDe, parametros.dataVencimentoAte
);

criterioSituacao = montarfiltros.listaDeOpcoes(
  "situacaoDivida", parametros.situacaoDivida
);

criterioOptanteSimples = montarfiltros.listaDeOpcoes(
  "optanteSimplesNacional", parametros.optanteSimplesNacional
);

criterioExecutada = montarfiltros.listaDeOpcoes(
  "executada", parametros.executada
); 

criterioProtestada = montarfiltros.listaDeOpcoes(
  "protestada", parametros.protestada
);


criterioCredito = montarfiltros.generico(
  "creditoTributario", parametros.idsCreditosTributarios,nulo,nulo
);

criterioAno = montarfiltros.inteiro("ano", parametros.ano, nulo, nulo);

criterioReceita = montarfiltros.generico("receita", 
                                         parametros.idReceita, nulo, nulo);

/**************************** Bairro / Distrito / Logradouro / Condomínio ****************************/

criterioBairro = "";
criterioBairro += montarfiltros.generico("enderecoContribuinte.bairro", parametros.idBairro, 
                                         parametros.bairroDe, parametros.bairroAte
                                        );
se (!criterioBairro.vazio()) {
  criterioBairro += " or ";
  criterioBairro += montarfiltros.generico("imovel.bairro", parametros.idBairro, 
                                           parametros.bairroDe, parametros.bairroAte
                                          );
  criterioBairro += " or ";
  criterioBairro += montarfiltros.generico("economico.bairro", parametros.idBairro, 
                                           parametros.bairroDe, parametros.bairroAte
                                          );
}

criterioDistrito = "";
criterioDistrito += montarfiltros.generico("enderecoContribuinte.distrito", parametros.idDistrito, 
                                           parametros.distritoDe, parametros.distritoAte
                                          );
se (!criterioDistrito.vazio()) {
  criterioDistrito += " or ";
  criterioDistrito += montarfiltros.generico("imovel.distrito", parametros.idDistrito, 
                                             parametros.distritoDe, parametros.distritoAte
                                            );
  criterioDistrito += " or ";
  criterioDistrito += montarfiltros.generico("economico.distrito", parametros.idDistrito, 
                                             parametros.distritoDe, parametros.distritoAte
                                            );
}

criterioLogradouro = "";
criterioLogradouro += montarfiltros.generico("enderecoContribuinte.logradouro", parametros.idLogradouro, 
                                             parametros.logradouroDe, parametros.logradouroAte
                                            );
se (!criterioLogradouro.vazio()) {
  criterioLogradouro += " or ";
  criterioLogradouro += montarfiltros.generico("imovel.logradouro", parametros.idLogradouro, 
                                               parametros.logradouroDe, parametros.logradouroAte
                                              );
  criterioLogradouro += " or ";
  criterioLogradouro += montarfiltros.generico("economico.logradouro", parametros.idLogradouro, 
                                               parametros.logradouroDe, parametros.logradouroAte
                                              );
}

criterioCondominio = "";
criterioCondominio = montarfiltros.generico("enderecoContribuinte.condominio", 
                                            parametros.idCondominio, parametros.condominioDe, parametros.condominioAte
                                           );
se (!criterioCondominio.vazio()) {
  criterioCondominio += " or ";
  criterioCondominio += montarfiltros.generico("imovel.condominio", parametros.idCondominio, 
                                               parametros.condominioDe, parametros.condominioAte
                                              );
  criterioCondominio += " or ";
  criterioCondominio += montarfiltros.generico("economico.condominio", parametros.idCondominio, 
                                               parametros.condominioDe, parametros.condominioAte
                                              );
}

/************************************ Código e tipo do referente ************************************/

criterioReferente = "";
ref = ""
criteriosRef = "";


se (parametros.tipoReferente?.selecionado?.valor == 'IMOVEL') {
  criterioReferente = "tipoReferente = 'IMOVEIS'";
  ref = "idImovel"
  se (parametros.codigoReferente?.valor && ref != '') {
    dadosImoveis = Dados.tributos.v2.imoveis.busca(criterio: "codigo = " + parametros.codigoReferente?.valor, primeiro: true)
    criteriosRef = ""+ ref + " = ${dadosImoveis.id}";
  }
}
se (parametros.tipoReferente?.selecionado?.valor == 'ECONOMICO') {
  criterioReferente = "tipoReferente = 'ECONOMICOS'";
  ref = "idEconomico"
  se (parametros.codigoReferente?.valor && ref != '') {
    dadosEconomicos = Dados.tributos.v2.economicos.busca(criterio: "codigo = " + parametros.codigoReferente?.valor, primeiro: true)
    criteriosRef = ""+ ref + " = ${dadosEconomicos.id}";
  }
}

se (parametros.tipoReferente?.selecionado?.valor == 'TRANSFERENCIA_IMOVEIS') {
  criterioReferente = "tipoReferente = 'TRANSFERENCIA_IMOVEIS'";
  se (parametros.codigoReferente?.valor && ref != '') {
    dadosTransferencia = Dados.tributos.v2.transferenciasImoveis.busca(criterio: "codigo = " + parametros.codigoReferente?.valor, primeiro: true)
    criteriosRef = ""+ ref + " = ${dadosTransferencia.id}";
  }
}
se (parametros.tipoReferente?.selecionado?.valor == 'RECEITA_DIVERSA') {
  criterioReferente = "tipoReferente = 'RECEITAS_DIVERSAS'";
  ref = "idReceitaDiversa"
  se (parametros.codigoReferente?.valor && ref != '') {
    dadosreceitaDiversa = Dados.tributos.v2.receitasDiversas.busca(criterio: "codigo = " + parametros.codigoReferente?.valor, primeiro: true)
    criteriosRef = ""+ ref + " = ${dadosreceitaDiversa.id}";
  }
}
se (parametros.tipoReferente?.selecionado?.valor == 'PROJETOS') {
  criterioReferente = "tipoReferente = 'PROJETOS'";
  ref = "idObra"
  se (parametros.codigoReferente?.valor && ref != '') {
    dadosObra = Dados.tributos.v2.obras.busca(criterio: "codigo = " + parametros.codigoReferente?.valor, primeiro: true)
    criteriosRef = ""+ ref + " = ${dadosObra.id}";
  }
}

/******************************************** Pagamentos ********************************************/

criteriosPagamentos = "";
criteriosPagamentosDetalhados = ["divida.id is not null"];
se (parametros.dataPagamento?.valor) {
  criterioDataPagamento = montarfiltros.data(
    "dataPagamento", parametros.dataPagamento, nulo, nulo
  );
  criteriosPagamentosDetalhados << criterioDataPagamento;
}
se (parametros.dataCredito?.valor) {
  criterioDataCredito = montarfiltros.data(
    "dataCredito", parametros.dataCredito, nulo, nulo
  );
  criteriosPagamentosDetalhados << criterioDataCredito;
}
se (parametros.tipoBaixa?.selecionado?.valor) {
  criterioTipoBaixa = montarfiltros.listaDeOpcoes(
    "tipoBaixa", parametros.tipoBaixa
  );
  criteriosPagamentosDetalhados << criterioTipoBaixa;
}
filtroPagamentosMontado = montarfiltros.juntar(criteriosPagamentosDetalhados);

se (criteriosPagamentosDetalhados[1]) {
  pagamentos = FonteTributos.pagamentos.detalhes.busca(criterio: filtroPagamentosMontado);
  idsDividas = pagamentos.collect { item -> item.divida.id }.join(',');
  se (!idsDividas.vazio()) {
    criteriosPagamentos = "id in (" + idsDividas + ")"
  } senao {
  }
}

/**************************************** Junção dos filtros ****************************************/


criterio = montarfiltros.juntar([
  criterioContribuinte, criterioReferente, criterioDataVencimento, criterioSituacao, criterioBairro, 
  criterioDistrito, criterioLogradouro, criterioCondominio, criteriosRef, criteriosPagamentos, criterioOptanteSimples, criterioExecutada, criterioProtestada, criterioCredito, criterioAno, criterioReceita
]);

se (criterio.vazio()) {
}

imprimir criterio;

/**************************************** Busca das dívidas *****************************************/


respostaDividas = FonteTributos.dividas.busca(criterio: criterio);

respostaDividasPorContribuinte = [:];

for (def divida : respostaDividas) {
  if (respostaDividasPorContribuinte[divida.contribuinte.id]) {
    respostaDividasPorContribuinte[divida.contribuinte.id] << divida;
  } else {
    respostaDividasPorContribuinte[divida.contribuinte.id] = [divida];
  }
}

respostaDividasPorContribuinte.each { idContribuinte, dividasPorContribuinte ->
  
  respostaContribuinte = FonteTributos.contribuintes.busca(
    criterio: "id = " + idContribuinte, primeiro: true
  );
  
  contribuinte = [
    codigo: respostaContribuinte.codigo,
    nome: respostaContribuinte.nome,
    cpfCnpj: respostaContribuinte.cpfCnpj
  ];
  
  
  respostaEndereco = FonteTributos.contribuinte.enderecos.busca(
    parametros: [idContribuinte: idContribuinte], criterio: "principal = 'SIM'", primeiro: true
  );
  
  endereco = [
    apartamento: respostaEndereco.apartamento,
    bloco: respostaEndereco.bloco,
    cep: respostaEndereco.cep,
    complemento: respostaEndereco.complemento,
    numero: respostaEndereco.numero,
    bairro: respostaEndereco.bairro,
    logradouro: respostaEndereco.logradouro,
    municipio: respostaEndereco.municipio
  ];
  
  
  dividas = [];
  totalTributoInscrito = 0;
  totalCorrecaoInscrito = 0;
  totalJurosInscrito = 0;
  totalMultaInscrito = 0;
  totalTributoAtual = 0;
  totalCorrecaoAtual = 0;
  totalJurosAtual = 0;
  totalMultaAtual = 0;
  totalPago = 0;
  totalDiferencaPagamento = 0;
  totalDescontoParcelamento = 0;
  totalDevido = 0;
  
  percorrer(dividasPorContribuinte) { div ->
    
    receitas = [];
    respostaDividaReceitas = FonteTributos.divida.receitas.busca(parametros: [idDivida: div.id]);
    situacao = enumerador.converter(div.situacaoDivida).valor;  
    tributo = 0;
    correcao = 0;
    juro = 0;
    multa = 0;
    valorPagoTributo = 0;
    valorPagoCorrecao = 0;
    valorPagoJuro = 0;
    valorPagoMulta = 0;
    se (situacao == 'PARCELADA' || situacao == 'PAGA_PARCELAMENTO') {
      
      receitasParcelas = FonteTributos.parcelamentos.receitas.busca(criterio: "divida.id = $div.id and parcelamento.cancelado = 'NAO'");
      
      percorrer(receitasParcelas) { receitaParcelada ->
        percorrer(respostaDividaReceitas) { rec ->
          se (rec.creditoReceita.receita.id == receitaParcelada.idReceita) {
            imprimir 'valorPagoDescontoTributo = ' + receitaParcelada.valorPagoDescontoTributo
            imprimir 'valorPagoDescontoCorrecao = ' + receitaParcelada.valorPagoDescontoCorrecao
            imprimir 'valorPagoDescontoJuro = ' + receitaParcelada.valorPagoDescontoJuro
            imprimir 'valorPagoDescontoMulta = ' + receitaParcelada.valorPagoDescontoMulta
            tributo += (receitaParcelada.valorSaldoTributo - receitaParcelada.valorSaldoDescontoTributo);
            correcao += (receitaParcelada.valorSaldoCorrecao - receitaParcelada.valorSaldoDescontoCorrecao);
            juro += (receitaParcelada.valorSaldoJuro - receitaParcelada.valorSaldoDescontoJuro);
            multa += (receitaParcelada.valorSaldoMulta - receitaParcelada.valorSaldoDescontoMulta);
            valorPagoTributo += (receitaParcelada.valorPagoTributo - receitaParcelada.valorPagoDescontoTributo);
            valorPagoCorrecao += (receitaParcelada.valorPagoCorrecao - receitaParcelada.valorPagoDescontoCorrecao);
            valorPagoJuro += (receitaParcelada.valorPagoJuro - receitaParcelada.valorPagoDescontoJuro);
            valorPagoMulta += (receitaParcelada.valorPagoMulta - receitaParcelada.valorPagoDescontoMulta);
            receita = [
              creditoReceita: [
                receita: [
                  descricao: rec.creditoReceita?.receita?.descricao,
                  abreviatura: rec.creditoReceita?.receita?.abreviatura,
                  classificacao: enumerador.converter(rec.creditoReceita?.receita?.classificacao)
                ]
              ],
              valorTributoInscrito: rec.valorTributoInscrito,
              valorCorrecaoInscrito: rec.valorCorrecaoInscrito,
              valorJuroInscrito: rec.valorJuroInscrito,
              valorMultaInscrito: rec.valorMultaInscrito,
              valorTributoAtual: (receitaParcelada.valorSaldoTributo - receitaParcelada.valorSaldoDescontoTributo),
              valorCorrecaoAtual: (receitaParcelada.valorSaldoCorrecao - receitaParcelada.valorSaldoDescontoCorrecao),
              valorJuroAtual: (receitaParcelada.valorSaldoJuro - receitaParcelada.valorSaldoDescontoJuro),
              valorMultaAtual: (receitaParcelada.valorSaldoMulta - receitaParcelada.valorSaldoDescontoMulta)
            ];
            receitas << receita;
          }
        }
      }
      
    } senao {
      
      se (situacao == 'ABERTO' ||  situacao == 'SUSPENSA' || situacao == 'CANCELADA') {
        dataBase = Datas.hoje();
        se (situacao == 'CANCELADA') {
          dataBase = Datas.diferencaDias(Datas.data(1800, 1, 1), div.dataCancelamento) > 0 ? div.dataCancelamento : Datas.hoje();
        }
        respostaReceitasAcrescimos = FonteTributos.acrescimos.dividas.calcula(
          parametros: [dividas: div.id, dataBase: dataBase, considerarAnistia: false]
        );
        
        percorrer(respostaReceitasAcrescimos) { recAcrescimos ->
          percorrer(respostaDividaReceitas) { rec ->
            se (rec.id == recAcrescimos.id) {
              tributo += (recAcrescimos.valor - recAcrescimos.valorRemissao);
              correcao += recAcrescimos.correcao;
              juro += recAcrescimos.juro;
              multa += recAcrescimos.multa;
              receita = [
                creditoReceita: [
                  receita: [
                    descricao: rec.creditoReceita?.receita?.descricao,
                    abreviatura: rec.creditoReceita?.receita?.abreviatura,
                    classificacao: enumerador.converter(rec.creditoReceita?.receita?.classificacao)
                  ]
                ],
                valorTributoInscrito: rec.valorTributoInscrito,
                valorCorrecaoInscrito: rec.valorCorrecaoInscrito,
                valorJuroInscrito: rec.valorJuroInscrito,
                valorMultaInscrito: rec.valorMultaInscrito,
                valorTributoAtual: (recAcrescimos.valor - recAcrescimos.valorRemissao),
                valorCorrecaoAtual: recAcrescimos.correcao,
                valorJuroAtual: recAcrescimos.juro,
                valorMultaAtual: recAcrescimos.multa
              ];
              receitas << receita;
            }
          }
        }
      } senao {
        se(situacao == 'PRESCRITA'){
          dadosDividasMovtos = FonteTributos.dividas.movimentacoes.busca(criterio: "idDivida = " + div.id, ordenacao: "dhMovimentacao desc", campos: "idDivida, tipoMovimentacao, dhMovimentacao", primeiro:true);
          dataBase = dadosDividasMovtos.dhMovimentacao;
          
          valorPagoLancado = 0;
          valorPagoCorrecaoParcelada = 0;
          valorPagoJurosParcelado = 0;
          valorPagoMultaParcelada = 0;
          valorDiferencaPagamento = 0;
          imprimir dataBase;
          
          se(!dadosDividasMovtos){
            imprimir 'Fonte depreciada detectada.'
          }
          
          respostaReceitasAcrescimos = FonteTributos.acrescimos.dividas.calcula(
            parametros: [dividas: div.id, dataBase: dataBase, considerarAnistia: false]
          );
          
          repostaReceitasPagamentos = FonteTributos.pagamentos.detalhes.busca(
            criterio: "divida.id = " + div.id
          );
          
          percorrer(repostaReceitasPagamentos){ recPagtos ->
            valorPagoLancado += recPagtos.valorPagoLancado;
            valorPagoCorrecaoParcelada += recPagtos.valorPagoCorrecaoParcelada;
            valorPagoJurosParcelado += recPagtos.valorPagoJurosParcelado;
            valorPagoMultaParcelada += recPagtos.valorPagoMultaParcelada;
            valorDiferencaPagamento += 0;
          }
          
          percorrer(respostaReceitasAcrescimos) { recAcrescimos ->
            percorrer(respostaDividaReceitas) { rec ->
              se(rec.id == recAcrescimos.id) {
                tributo += (recAcrescimos.valor - recAcrescimos.valorRemissao);
                correcao += recAcrescimos.correcao;
                juro += recAcrescimos.juro;
                multa += recAcrescimos.multa;
                receita = [
                  creditoReceita: [
                    receita: [
                      descricao: rec.creditoReceita?.receita?.descricao,
                      abreviatura: rec.creditoReceita?.receita?.abreviatura,
                      classificacao: enumerador.converter(rec.creditoReceita?.receita?.classificacao)
                    ]
                  ],
                  valorTributoInscrito: rec.valorTributoInscrito,
                  valorCorrecaoInscrito: rec.valorCorrecaoInscrito,
                  valorJuroInscrito: rec.valorJuroInscrito,
                  valorMultaInscrito: rec.valorMultaInscrito,
                  valorTributoAtual: (recAcrescimos.valor - recAcrescimos.valorRemissao),
                  valorCorrecaoAtual: recAcrescimos.correcao,
                  valorJuroAtual: recAcrescimos.juro,
                  valorMultaAtual: recAcrescimos.multa
                ];
                receitas << receita;
              }
            }
          }
        }senao{
          se(situacao == 'PAGA'){
            
            valorPagoLancado = 0;
            valorPagoCorrecaoParcelada = 0;
            valorPagoJurosParcelado = 0;
            valorPagoMultaParcelada = 0;
            valorDiferencaPagamento = 0;
            
            fontePagamentos = FonteTributos.pagamentos.busca(criterio: "divida.id = $div.id");
            
            percorrer (fontePagamentos) { itemPag ->
              valorPagoDivida = itemPag.valorPago
              tributo = itemPag.divida.valorTributoAtual;
              correcao = itemPag.valorPagoCorrecao;
              juro = itemPag.valorPagoJuro;
              multa = itemPag.valorPagoMulta;
              valorDiferencaPagamento = itemPag.valorDiferenca
            } 
          }
        }
      }
    }
    
    
    valorDevido = tributo + correcao + juro + multa
    se(situacao == 'PAGA'){
      totalTributoAtual = 0
      se(valorDiferencaPagamento == 0){
        valorDevido = 0
      }senao{
        valorDevido == valorDiferencaPagamento}
    }
    
    se (valorDevido > (parametros.valorSaldo.valor?:99999999.99)) { continuar() }
    
    situacaoDivida = div.situacaoDivida.descricao
    
 
    codigoDivida = Dados.procuradoria.v2.dividas.buscar(criterio: "idUnico = $div.codigo",primeiro:true).id?:0
    codigoExecucao = Dados.procuradoria.v2.execucoesFiscaisDividas.buscar(criterio: "idDivida = $codigoDivida and desativado = 'NAO'",primeiro:true).idExecucaoFiscal?:0
    statusExec = Dados.procuradoria.v2.execucoesFiscais.buscar(criterio: "id = $codigoExecucao and situacao not in ('CANCELADO','ENCERRADO','SUSPENSO')",primeiro:true).situacao?:"NAO"
	processoFiscal = Dados.procuradoria.v2.execucoesFiscais.buscar(criterio: "id = $codigoExecucao",primeiro:true).processo?:""
    dataPresc = 	div.dataPrescricao.formatar("dd/MM/yyyy") == "01/01/1800" ? "-" : div.dataPrescricao
    se(codigoExecucao!=0 && processoFiscal=="" && situacao == 'ABERTO' && statusExec != "NAO"){ situacaoDivida = "Em Execução" }    
    
    se(parametros.emExec.selecionado.valor == 'SIM' && situacaoDivida != "Em Execução"){ continuar() }
    
    divida = [
      codigo: div.codigo,
      parcela: div.parcela,
      dataVencimento: situacaoDivida == 'Prescrita' ? dataPresc : div.dataVencimento,
      ano: div.ano,
      creditoTributario: div.creditoTributario,
      executada: div.executada,
      protestada: div.protestada,
      situacaoDivida: "$situacaoDivida",
      dataQuitacao: div.dataQuitacao,
      dataInscricao: div.dataInscricao,
      folha: div.folha,
      mesasCobrancaAcrescimos: div.mesasCobrancaAcrescimos,
      numeroInscricao: div.numeroInscricao,
      numeroLivro: div.numeroLivro,
      referente: [
        codigo: div.referente?.codigo,
        tipo: enumerador.converter(div.referente?.tipo)
      ],
      valorTributoInscrito: div.valorTributoInscrito,
      valorCorrecaoInscrito: div.valorCorrecaoInscrito,
      valorJurosInscrito: div.valorJurosInscrito,
      valorMultaInscrito: div.valorMultaInscrito,
      valorTributoAtual: tributo,
      valorCorrecaoAtual: correcao,
      valorJurosAtual: juro,
      valorMultaAtual: multa,
      valorPagoTributo: situacao == 'PARCELADA' || situacao == 'PAGA_PARCELAMENTO' ? valorPagoTributo : situacao == 'PAGA' ? valorPagoDivida : situacao == 'PRESCRITA' ? valorPagoLancado : div.valorPagoTributo,
      valorPagoCorrecao: situacao == 'PARCELADA' || situacao == 'PAGA_PARCELAMENTO' || situacao == 'PAGA' ? valorPagoCorrecao : situacao == 'PRESCRITA' ? valorPagoCorrecaoParcelada : div.valorPagoCorrecao,
      valorPagoJuro: situacao == 'PARCELADA' || situacao == 'PAGA_PARCELAMENTO' || situacao == 'PAGA' ? valorPagoJuro : situacao == 'PRESCRITA' ? valorPagoJurosParcelado : div.valorPagoJuro,
      valorPagoMulta: situacao == 'PARCELADA' || situacao == 'PAGA_PARCELAMENTO' || situacao == 'PAGA' ? valorPagoMulta : situacao == 'PRESCRITA' ? valorPagoMultaParcelada : div.valorPagoMulta,
      valorDiferencaPagamento:  situacao == 'PAGA' ? valorDiferencaPagamento : situacao == 'PRESCRITA' ? valorDiferencaPagamento : div.valorDiferencaPagamento,
      valorDescontoParcelamento: div.valorDescontoParcelamento,
      valorDevido: valorDevido,
      receitas: receitas
    ];
    
        se(menorIgual>0){
      se(divida.valorDevido>menorIgual){
        continuar();
      }
    }
    
    dividas << divida;
    
    totalTributoInscrito += divida.valorTributoInscrito;
    totalCorrecaoInscrito += divida.valorCorrecaoInscrito;
    totalJurosInscrito += divida.valorJurosInscrito;
    totalMultaInscrito += divida.valorMultaInscrito;
    totalTributoAtual += divida.valorTributoAtual;
    totalCorrecaoAtual += divida.valorCorrecaoAtual;
    totalJurosAtual += divida.valorJurosAtual;
    totalMultaAtual += divida.valorMultaAtual;
    totalPago += (divida.valorPagoTributo + divida.valorPagoCorrecao + divida.valorPagoJuro + divida.valorPagoMulta);
    totalDiferencaPagamento += divida.valorDiferencaPagamento;
    totalDescontoParcelamento += divida.valorDescontoParcelamento;
    totalDevido += divida.valorDevido;
  }
  
  se(dividas.size() > 0){
  
  dividaPorContribuinte = [
    contribuinte: contribuinte,
    endereco: endereco,
    filtroSituacao: situacao,
    totalTributoInscrito: totalTributoInscrito,
    totalCorrecaoInscrito: totalCorrecaoInscrito,
    totalJurosInscrito: totalJurosInscrito,
    totalMultaInscrito: totalMultaInscrito,
    totalTributoAtual: totalTributoAtual,
    totalCorrecaoAtual: totalCorrecaoAtual,
    totalJurosAtual: totalJurosAtual,
    totalMultaAtual: totalMultaAtual,
    totalPago: totalPago,
    totalDiferencaPagamento: totalDiferencaPagamento,
    totalDescontoParcelamento: totalDescontoParcelamento,
    totalDevido: totalDevido,
    dividas: dividas
  ];
  
  fonte.inserirLinha(dividaPorContribuinte);
    
  }
}

retornar fonte;
