//Inicio - TRIB-34155
//imprimir 'Parâmetros do relatório: ' + parametros;

// Importações
enumerador = importar "enumerador";
valores = importar "valores";
acrescimos = importar "acrescimos";
mostrarUnicaVencida = parametros.mostrarUnicaVencida?.valor == 'SIM';

FONTE_TRIBUTOS = Dados.tributos.v2; //PRODUÇÃO

se (parametros.contribuintes?.valor == nulo || Caracteres.vazio(parametros.contribuintes?.valor)) {
  mensagem = "O código do contribuinte é obrigatório";
  Notificacao.nova(mensagem).para(usuario.id).enviar();
  suspender mensagem;
}

dataBase = parametros.dataBase?.valor ?: Datas.hoje();
parametroTipoLancamento = parametros.tipoLancamento?.valor ?: "";
BUSCA_DEBITOS = parametroTipoLancamento.posicao("DEBITOS", 0) > -1;
BUSCA_DIVIDAS = parametroTipoLancamento.posicao("DIVIDAS", 0) > -1;
BUSCA_PARCELAMENTOS = parametroTipoLancamento.posicao("PARCELAMENTOS", 0) > -1;

se (!BUSCA_DEBITOS && !BUSCA_DIVIDAS && !BUSCA_PARCELAMENTOS) {
  BUSCA_DEBITOS = true;
  BUSCA_DIVIDAS = true;
  BUSCA_PARCELAMENTOS = true;
}
// 'TIPO DE PARCELA ÚNICA E NÃO ÚNICA';
parametroTipoParcela = parametros.tipoParcela?.valor ?: "";
buscaUnica = parametroTipoParcela.posicao("1", 0) > -1;
buscaNaoUnica = parametroTipoParcela.posicao("2", 0) > -1;
se (!buscaUnica && !buscaNaoUnica) {
  buscaUnica = true;
  buscaNaoUnica = true;
}

//PARAMETROS PELA DATA DE LANCAMENTO
paramDtLanctoInicial = parametros.periodoLancamentoDe?.valor;
se (parametros.periodoLancamentoDe?.valor) {
  paramDtLanctoInicial = Datas.formatar(parametros.periodoLancamentoDe?.valor, "yyyy-MM-dd")
}
paramDtLanctoFinal = parametros.periodoLancamentoAte?.valor;
se (parametros.periodoLancamentoAte?.valor) {
  paramDtLanctoFinal = Datas.formatar(parametros.periodoLancamentoAte?.valor, "yyyy-MM-dd")
}
se ((parametros.periodoLancamentoDe?.valor) && (!parametros.periodoLancamentoAte?.valor)) {
  paramDtLanctoFinal = paramDtLanctoInicial;
}
se ((!parametros.periodoLancamentoDe?.valor) && (parametros.periodoLancamentoAte?.valor)) {
  paramDtLanctoInicial = paramDtLanctoFinal;
}

//PARAMETROS PELA DATA DE VENCIMENTO
paramDtVctoInicial = parametros.periodoVencimentoDe?.valor;
se (parametros.periodoVencimentoDe?.valor) {
  paramDtVctoInicial = Datas.formatar(parametros.periodoVencimentoDe?.valor, "yyyy-MM-dd")
}
paramDtVctoFinal = parametros.periodoVencimentoAte?.valor;
se (parametros.periodoVencimentoAte?.valor) {
  paramDtVctoFinal = Datas.formatar(parametros.periodoVencimentoAte?.valor, "yyyy-MM-dd")
}
se ((parametros.periodoVencimentoDe?.valor) && (!parametros.periodoVencimentoAte?.valor)) {
  paramDtVctoFinal = paramDtVctoInicial;
}
se ((!parametros.periodoVencimentoDe?.valor) && (parametros.periodoVencimentoAte?.valor)) {
  paramDtVctoInicial = paramDtVctoFinal;
}

//PARAMETROS PELA DATA DE PAGAMENTO
paramDtPagtoInicial = parametros.periodoPagamentoDe?.valor;
se (parametros.periodoPagamentoDe?.valor) {
  paramDtPagtoInicial = Datas.formatar(parametros.periodoPagamentoDe?.valor, "yyyy-MM-dd")
}
paramDtPagtoFinal = parametros.periodoPagamentoAte?.valor;
se (parametros.periodoPagamentoAte?.valor) {
  paramDtPagtoFinal = Datas.formatar(parametros.periodoPagamentoAte?.valor, "yyyy-MM-dd")
}
se ((parametros.periodoPagamentoDe?.valor) && (!parametros.periodoPagamentoAte?.valor)) {
  paramDtPagtoFinal = paramDtPagtoInicial;
}
se ((!parametros.periodoPagamentoDe?.valor) && (parametros.periodoPagamentoAte?.valor)) {
  paramDtPagtoInicial = paramDtPagtoFinal;
}

calculaNaoVencida = false;
configAcrescimos = FONTE_TRIBUTOS.configuracoes.acrescimos.busca(primeiro: true);
se (enumerador.converter(configAcrescimos?.executarFormulaAcrescimos)?.valor == 'SIM') {
  calculaNaoVencida = true;
}

// Definição da fonte
esquema = [
  mensagemPendencias: Esquema.caracter,
  contribuinte: Esquema.objeto([
    codigo: Esquema.inteiro,
    nome: Esquema.caracter,
    nomeFantasia: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    endereco: Esquema.objeto([
      apartamento: Esquema.caracter,
      bloco: Esquema.caracter,
      complemento: Esquema.caracter,
      cep: Esquema.caracter,
      numero: Esquema.caracter,
      bairro: Esquema.objeto([
        nome: Esquema.caracter
      ]),
      distrito: Esquema.objeto([
        nome: Esquema.caracter
      ]),
      loteamento: Esquema.objeto([
        nome: Esquema.caracter
      ]),
      logradouro: Esquema.objeto([
        nome: Esquema.caracter,
        tipoLogradouroDescricao: Esquema.caracter
      ]),
      municipio: Esquema.objeto([
        nome: Esquema.caracter,
        estado: Esquema.objeto([
          uf: Esquema.caracter
        ])
      ])
    ])
  ]),
  lancamentos: Esquema.lista(Esquema.objeto([
    creditoTributario: Esquema.objeto([
      abreviatura: Esquema.caracter,
      descricao: Esquema.caracter
    ]),
    parcelamento: Esquema.caracter,
    tipoLancamento: enumerador.esquema,
    vencido: enumerador.esquema,
    referente: Esquema.caracter,
    ano: Esquema.inteiro,
    nroParcela: Esquema.inteiro,
    unica: enumerador.esquema,
    dtVencimento: Esquema.data,
    valorLancamento: Esquema.numero,
    valor: Esquema.numero,
    desconto: Esquema.numero,
    correcao: Esquema.numero,
    juros: Esquema.numero,
    multa: Esquema.numero,
    total: Esquema.numero,
    totalLancamento: Esquema.numero,
    situacao: Esquema.caracter,
    executadaProtestada: enumerador.esquema,
    status: enumerador.esquema,
    porDiferenca: enumerador.esquema,
    dtPagamento: Esquema.data,
    valorPago: Esquema.numero,
    valorDiferenca: Esquema.numero,
    local: Esquema.caracter,
    referenteEndereco: Esquema.caracter,
    referenteInformacoes: Esquema.caracter,
    ehAjuizada: Esquema.caracter,
    nroCda: Esquema.caracter,
    nroPeticao: Esquema.caracter,
    codigoProcesso: Esquema.caracter,
    nroProcesso: Esquema.caracter,
    ehProtestado: Esquema.caracter,
    nroTitulo: Esquema.caracter
    
  ]))
];
fonte = Dados.dinamico.v2.novo(esquema);

//Considera todas as situações possíveis de seleção, caso não for selecionada nenhuma
parametroSituacao = "'ABERTO','PAGA','PAGA_PARCELAMENTO','CANCELADA','PARCELADA','SUSPENSA','PRESCRITA','ABAIXO_LIMITE','ELIMINADA','ISENTA','REMIDA'";

se (parametros.situacao?.valor) {
  parametroSituacao = parametros.situacao?.valor
  .split(',')
  .collect { item -> "'$item'" }
  .join(',')
  .replace('PAGO',"PAGA','PAGA_PARCELAMENTO")
  .replace('CANCELADO','CANCELADA')
  .replace('PARCELADO','PARCELADA')
  .replace('SUSPENSO','SUSPENSA')
  .replace('PRESCRITO','PRESCRITA')
  .replace('ELIMINADO','ELIMINADA')
  .replace('ISENTO','ISENTA')
  .replace('REMIDO','REMIDA');
}

parametroAnos = nulo;
se (parametros.exercicio?.valor) {
  queryAnos = [];
  intervalos = (parametros.exercicio?.valor + '').split(',');
  intervalos.each { intervalo ->
    periodos = intervalo.split('-');
    anoInicial = periodos[0];
    anoFinal = nulo;
    if (periodos.length > 1) {
      anoFinal = periodos[1];
    }
    if (anoInicial && anoFinal) {
      queryAnos << "({ano} >= $anoInicial and {ano} <= $anoFinal)";
    } else if (anoInicial) {
      queryAnos << "{ano} = $anoInicial";
    }
  }
  parametroAnos = "(" + queryAnos.join(' or ') + ")";
}

// '---- NÚMERO DE BAIXA ----';
listaIdDebitos = [];
listaIdDividas = [];
listaIdParcelasParcelamento = [];
se (parametros.numeroBaixa?.valor) {
  filtroNumerosBaixa = "id = $parametros.numeroBaixa.valor";
  dadosNumerosBaixa = FONTE_TRIBUTOS.numerosBaixa.busca(criterio: filtroNumerosBaixa)
  percorrer (dadosNumerosBaixa) { itemNumerosBaixa ->
    se (itemNumerosBaixa.guiaEmitida.idDebito > 0) {
      listaIdDebitos << itemNumerosBaixa.guiaEmitida.idDebito;
    } senao {
      se (itemNumerosBaixa.guiaEmitida.idDivida > 0) {
        listaIdDividas << itemNumerosBaixa.guiaEmitida.idDivida;
      } senao {
        se (itemNumerosBaixa.guiaEmitida.idParcela > 0) {
          listaIdParcelasParcelamento << itemNumerosBaixa.guiaEmitida.idParcela;
        } senao {
          se (itemNumerosBaixa.guiaUnificada.id > 0) {
            dadosComposicao = FONTE_TRIBUTOS.guiaUnificada.composicao.busca(parametros:["idGuiaUnificada":itemNumerosBaixa.guiaUnificada.id])
            percorrer (dadosComposicao) { itemComposicao ->
              se (itemComposicao.debito.id > 0) {
                listaIdDebitos << itemComposicao.debito.id;
              } senao {
                se (itemComposicao.divida.id > 0) {
                  listaIdDividas << itemComposicao.divida.id;
                } senao {
                  se (itemComposicao.parcelamentoParcela.id > 0) {
                    listaIdParcelasParcelamento << itemComposicao.parcelamentoParcela.id;
                  }
                }
              }
            }
          }
        }
      }
    }
  }
  se (listaIdDebitos.isEmpty()) {
    listaIdDebitos << 0;
  }
  se (listaIdDividas.isEmpty()) {
    listaIdDividas << 0;
  }
  se (listaIdParcelasParcelamento.isEmpty()) {
    listaIdParcelasParcelamento << 0;
  }
}
// '---- ANDAMENTO DAS DIVIDAS ----';
// PROCESSO_EXECUCAO
// AJUIZADA
// PROTESTO
// AJUIZADA_PROTESTO
// PROCESSO_EXECUCAO_PROTESTO

criterioAndamentoDivida = [];
andamentosSelecionados = parametros.emExecucao.valor + parametros.ajuizada.valor + parametros.protestada.valor;
se (andamentosSelecionados > 0) {
  se (parametros.emExecucao.valor == 1) {
    criterioAndamentoDivida << 'PROCESSO_EXECUCAO';
    se (parametros.protestada.valor == 1) {
      criterioAndamentoDivida << 'PROCESSO_EXECUCAO_PROTESTO';
    }
  } 
  se (parametros.protestada.valor == 1) {
    criterioAndamentoDivida << 'PROTESTO';
    se (parametros.ajuizada.valor == 1) {
      criterioAndamentoDivida << "AJUIZADA_PROTESTO";
    }
  } senao {
    criterioAndamentoDivida << "AJUIZADA";
  }
}

//VERIFICA QUAIS DIVIDAS ESTÃO COM O ANDAMENTO INDICADO
filtroDividas = "";
se (!criterioAndamentoDivida.isEmpty()) {
  se (!listaIdDividas.isEmpty()) {
    filtroDividas = "id in ("+ listaIdDividas.join(',') +") and statusDivida in('"+ criterioAndamentoDivida.join("','")+"')";
    listaIdDividas = FONTE_TRIBUTOS.dividas.busca(criterio: filtroDividas).collect { it.id };
      se (listaIdDividas.isEmpty()) {
        listaIdDividas = [0]; // Não sairá nenhuma divida
        BUSCA_DIVIDAS = false;
      }
  } senao {
    filtroDividas = "contribuinte.id in ("+ parametros.contribuintes.valor.replace("'","") +") and statusDivida in('"+ criterioAndamentoDivida.join("','")+"')";
    listaIdDividas = FONTE_TRIBUTOS.dividas.busca(criterio: filtroDividas).collect { it.id };
      se (listaIdDividas.isEmpty()) {
        listaIdDividas = [0]; // Não sairá nenhuma divida
        BUSCA_DIVIDAS = false;
      }
  }
}


/*
criterioAndamentoDivida = "";
andamentosSelecionados = parametros.emExecucao.valor + parametros.ajuizada.valor + parametros.protestada.valor;
se (andamentosSelecionados > 0) {
criterioAndamentoDivida = "Seleção errada";
se (parametros.emExecucao.valor == 1) {
criterioAndamentoDivida = 'PROCESSO_EXECUCAO';
se (parametros.protestada.valor == 1) {
criterioAndamentoDivida = 'PROCESSO_EXECUCAO_PROTESTO';
}
se (parametros.ajuizada.valor == 1) {
criterioAndamentoDivida = "Seleção errada";
}
} senao {
se (parametros.protestada.valor == 1) {
criterioAndamentoDivida = 'PROTESTO';
se (parametros.ajuizada.valor == 1) {
criterioAndamentoDivida = "AJUIZADA_PROTESTO";
}
} senao {
criterioAndamentoDivida = "AJUIZADA";
}
}
}


//VERIFICA QUAIS DIVIDAS ESTÃO COM O ANDAMENTO INDICADO
filtroDividas = "";
se (criterioAndamentoDivida == "Seleção errada") {
listaIdDividas = [0]; // Não sairá nenhuma divida
BUSCA_DIVIDAS = false;
} senao {
se (criterioAndamentoDivida != "") {
se (!listaIdDividas.isEmpty()) {
filtroDividas = "id in ("+ listaIdDividas.join(',') +") and statusDivida = '"+ criterioAndamentoDivida +"'";
listaIdDividas = FONTE_TRIBUTOS.dividas.busca(criterio: filtroDividas).collect { it.id };
se (listaIdDividas.isEmpty()) {
listaIdDividas = [0]; // Não sairá nenhuma divida
BUSCA_DIVIDAS = false;
}
} senao {
filtroDividas = "contribuinte.id in ("+ parametros.contribuintes.valor.replace("'","") +") and statusDivida = '"+ criterioAndamentoDivida +"'";
listaIdDividas = FONTE_TRIBUTOS.dividas.busca(criterio: filtroDividas).collect { it.id };
se (listaIdDividas.isEmpty()) {
listaIdDividas = [0]; // Não sairá nenhuma divida
BUSCA_DIVIDAS = false;
}
}
}
}
*/
// VERIFICAR DIVIDAS NOTIFICADAS
se (parametros.notificacaoDivida.valor > 0) { //SE A OPÇÃO REFERENTE A NOTIFICAÇÃO DE DIVIDA FOI MARCADA
  se (!listaIdDividas.isEmpty()) {
    filtroNotificacoesDividas = "idDivida in ("+ listaIdDividas.join(',') +") and cancelada = 'NAO'";
    listaIdDividas = FONTE_TRIBUTOS.notificacoes.dividas.busca(criterio: filtroNotificacoesDividas).collect { it.idDivida };
      } senao {
    filtroNotificacoesDividas = "contribuinte.id in ("+ parametros.contribuintes.valor.replace("'","") +") and cancelada = 'NAO'";
    listaIdDividas = FONTE_TRIBUTOS.notificacoes.dividas.busca(criterio: filtroNotificacoesDividas).collect { it.idDivida };
      }
}


// VERIFICAR DEBITOS NOTIFICADAS
se (parametros.notificacaoDebito.valor > 0) { //SE A OPÇÃO REFERENTE A NOTIFICAÇÃO DE DEBITO FOI MARCADA
  se (!listaIdDebitos.isEmpty()) {
    filtroNotificacoesDebitos = "idGuia in ("+ listaIdDebitos.join(',') +") and cancelada = 'NAO'";
    listaIdDebitos = FONTE_TRIBUTOS.notificacoes.debitos.busca(criterio: filtroNotificacoesDebitos).collect { it.idGuia };
      } senao {
    filtroNotificacoesDebitos = "contribuinte.id in ("+ parametros.contribuintes.valor.replace("'","") +") and cancelada = 'NAO'";
    listaIdDebitos = FONTE_TRIBUTOS.notificacoes.debitos.busca(criterio: filtroNotificacoesDebitos).collect { it.idGuia };
      }
}

// '---- REFERENTES ----';
// Dos imóveis informados, achar quais os id's que satisfazem as demais condições em relação ao endereço e ao tipo do imóvel (territorial/predial)

listagemIdImoveis = "";
se (parametros.imoveis?.valor) {
  criterioImoveis = "id in ("+ parametros.imoveis.valor.replace("'","") +") ";
  se (parametros.tipoImovel?.valor == "TERRITORIAL") {
    criterioImoveis += " and unidade = 0 "
  } senao {
    se (parametros.tipoImovel?.valor == "PREDIAL") {
      criterioImoveis += " and unidade > 0 "
    }
  }
  se (parametros.tipoReferente?.valor == 'IMOVEL') {
    se (parametros.bairros?.valor) {
      criterioImoveis += " and bairro.id in ("+ parametros.bairros.valor.replace("'","") +") "
    }
    se (parametros.logradouros?.valor) {
      criterioImoveis += " and logradouro.id in ("+ parametros.logradouros.valor.replace("'","") +") "
    }
    se (parametros.loteamentos?.valor) {
      criterioImoveis += " and loteamento.id in ("+ parametros.loteamentos.valor.replace("'","") +")"
    }
  }
  listagemIdImoveis = FONTE_TRIBUTOS.imoveis.busca( criterio: criterioImoveis ).collect { it.id }.join(',');
  se (listagemIdImoveis == "") {
    listagemIdImoveis = "0";
  }
} senao {
  se (parametros.tipoImovel?.valor) {
    criterioImoveis = "responsavel.id in ("+ parametros.contribuintes.valor.replace("'","") +")";
    se (parametros.tipoImovel?.valor == "TERRITORIAL") {
      criterioImoveis += " and unidade = 0 "
    } senao {
      se (parametros.tipoImovel?.valor == "PREDIAL") {
        criterioImoveis += " and unidade > 0 "
      }
    }
    listagemIdImoveis = FONTE_TRIBUTOS.imoveis.busca( criterio: criterioImoveis ).collect { it.id }.join(',');
    se (listagemIdImoveis == "") {
      listagemIdImoveis = "0";
    }
  }
}


// Dos econômicos informados, achar quais os id's que satisfazem as demais condições em relação ao endereço
listagemIdEconomicos = "";
se (parametros.economicos?.valor) {
  criterioEconomicos = "id in ("+ parametros.economicos.valor.replace("'","") +")";
  se (parametros.tipoReferente?.valor == 'ECONOMICO') {
    se (parametros.bairros?.valor) {
      criterioEconomicos += " and bairro.id in ("+ parametros.bairros.valor.replace("'","") +") "
    }
    se (parametros.logradouros?.valor) {
      criterioEconomicos += " and logradouro.id in ("+ parametros.logradouros.valor.replace("'","") +") "
    }
    se (parametros.loteamentos?.valor) {
      criterioEconomicos += " and loteamento.id in ("+ parametros.loteamentos.valor.replace("'","") +") "
    }
  }
  listagemIdEconomicos = FONTE_TRIBUTOS.economicos.busca( criterio: criterioEconomicos ).collect { it.id }.join(',');
  se (listagemIdEconomicos == "") {
    listagemIdEconomicos = "0";
  }
}

// Dos contribuintes informados, achar quais os id's que satisfazem as demais condições em relação ao endereço
endereco = 0;
listagemIdContribuintes = parametros.contribuintes.valor.replace("'","");

criterioContribuintes = "idContribuinte in ("+ parametros.contribuintes.valor.replace("'","") +")";
if (parametros.tipoReferente?.valor == 'CONTRIBUINTE') {
  if (parametros.bairros?.valor) {
    endereco = 1;
    criterioContribuintes += " and bairro.id in ("+ parametros.bairros.valor.replace("'","") +") "
  }
  if (parametros.logradouros?.valor) {
    endereco = 1;
    criterioContribuintes += " and logradouro.id in ("+ parametros.logradouros.valor.replace("'","") +") "
  }
  if (parametros.loteamentos?.valor) {
    endereco = 1;
    criterioContribuintes += " and loteamento.id in ("+ parametros.loteamentos.valor.replace("'","") +") "
  }
  if (endereco == 1) {
    criterioContribuintes += " and principal = 'SIM'"
    listagemIdContribuintes = FONTE_TRIBUTOS.contribuintes.enderecos.busca( criterio: criterioContribuintes ).collect { it.idContribuinte }.join(',');
  }
}
se (listagemIdContribuintes == "") {
  listagemIdContribuintes = 0;
}


// 'VERIFICAR SE DEVE APRESETAR OS DEBITOS, DIVIDAS E/OU PARCELAMENTOS';
se (parametros.notificacaoDivida.valor > 0 && parametros.notificacaoDebito.valor == 0) { //SÓ NOTIFICAÇÃO DA DIVIDA SELECIONADA
  BUSCA_DEBITOS = false;
}
se (andamentosSelecionados > 0) { // SELECIONADA ALGUMA OPÇÃO DE ANDAMENTO DA DIVIDA
  BUSCA_DEBITOS = false;
}
se (parametros.parcelamentos?.valor) { //ALGUM PARCELAMENTO INFORMADO
  BUSCA_DEBITOS = false;
  BUSCA_DIVIDAS = false;
}
se (parametros.tipoParcela?.valor) { //PARCELA ÚNICA OU NÃO ÚNICA INFORMADA
  BUSCA_DIVIDAS = false;
  BUSCA_PARCELAMENTOS = false;
}
se (parametros.notificacaoDebito.valor > 0 && parametros.notificacaoDivida.valor == 0) { //SÓ NOTIFICAÇÃO DE DEBITO SELECIONADA
  BUSCA_DIVIDAS = false;
  BUSCA_PARCELAMENTOS = false;
}
//SE INFORMOU ECONÔMICO E/OU IMÓVEL E NÃO SE ENCAIXA EM OUTROS FILTROS
se ((listagemIdImoveis == "0" && listagemIdEconomicos == "0") || (listagemIdImoveis == "0" && listagemIdEconomicos == "") || (listagemIdImoveis == "" && listagemIdEconomicos == "0")) {
  BUSCA_DEBITOS = false;
  BUSCA_DIVIDAS = false;
  BUSCA_PARCELAMENTOS = false;
}

// Início relatório
lancamentos = [];
acrescimo = [];
pagamento = [];
valor = [];

listagemContribuintes = FONTE_TRIBUTOS.contribuintes.busca(criterio: "id in ($listagemIdContribuintes)").collect { it };

  percorrer(listagemContribuintes) { contribuinte ->

    verificaDebitosAbertos = 0;
    verificaDividasAbertas = 0;
    verificaParcelamentosAbertos = 0;
    retornoEndereco = FONTE_TRIBUTOS.contribuinte.enderecos.busca(parametros: [ idContribuinte: contribuinte.id ], primeiro: true);
    // Buscas iniciais
    referentes = [
      IMOVEIS: [:],
      ECONOMICOS: [:],
      RECEITAS_DIVERSAS: [:],
      NOTA_FISCAL_AVULSA: [:]
    ];
    idsEconomicos = [];
    idsImoveis = [];
    idsReceitasDiversas = [];
    idsNotasAvulsas = [];
    respostaReceitasDebitos = [];
    filtroPagamentosDetalhados = [];
    pagamentosDebitos = [];
    pagamentosDividas = [];
    pagamentosParcelamentos = [];
    
    criterioPagamento = "idPessoas in ($contribuinte.id)"
    hasFiltroDataPagamento = false;
    if (paramDtPagtoInicial) {
      criterioPagamento += " and (dataPagamento >= '$paramDtPagtoInicial' and dataPagamento <= '$paramDtPagtoFinal')" ;
      hasFiltroDataPagamento = true;
    }
    if (listagemIdImoveis != "") {
      criterioPagamento += " and idImovel in ($listagemIdImoveis)";
    }
    
    if (listagemIdEconomicos != "") {
      criterioPagamento += " and idEconomico in ($listagemIdEconomicos)";
    }
    
    se (BUSCA_DEBITOS) {
      criterioPagamentoDebito = criterioPagamento.replace('xxx', 'debito');
      
      pagamentosDebitos = [];
      criterioPagamentoDebito += " and tipoGuia = 'DEBITO'"
      if (hasFiltroDataPagamento || !parametroSituacao || (parametroSituacao && (parametroSituacao.posicao('PAGA', 0) > 0 || parametroSituacao.posicao('PARCELADA', 0) > 0))) {
        pagamentosDebitos = FONTE_TRIBUTOS.pagamentos.detalhes.busca(criterio: criterioPagamentoDebito).collect { it };
          }
      
      if (hasFiltroDataPagamento && pagamentosDebitos.isEmpty()) {
        imprimir "Sem pagamentos para debitos"
      } else {
        criteriosDebito = ["contribuinte.id in ($contribuinte.id) and debito.situacao not in ('INSCRITA_ENGLOBADA','INSCRITA')"];
        
        se (parametroSituacao) {
          criteriosDebito << "debito.situacao in ($parametroSituacao)";
        }
        se (parametros.creditosTributarios?.valor) {
          criteriosDebito << "debito.idCredito in ("+ parametros.creditosTributarios.valor.replace("'","") +")";
        }
        se (paramDtVctoInicial) {
          criteriosDebito << "debito.dtVencimento >= '"+paramDtVctoInicial+"'";
          criteriosDebito << "debito.dtVencimento <= '"+paramDtVctoFinal+"'";
        }
        se (paramDtLanctoInicial) {
          criteriosDebito << "dtLancamento >= '"+paramDtLanctoInicial+"'";
          criteriosDebito << "dtLancamento <= '"+paramDtLanctoFinal+"'";
        }
        se (buscaUnica && !buscaNaoUnica) {
          criteriosDebito << "debito.unica = 'SIM'";
        }
        se (!buscaUnica && buscaNaoUnica) {
          criteriosDebito << "debito.unica = 'NAO'";
        }
        se (parametroAnos) {
          criteriosDebito << Caracteres.substituir(parametroAnos, "{ano}", "debito.ano");
        }
        se (listagemIdImoveis != "" && listagemIdEconomicos != "") {
          criteriosDebito << "(debito.idImovel in ($listagemIdImoveis) or debito.idEconomico in ($listagemIdEconomicos))";
        } senao {
          se (listagemIdEconomicos != "") {
            criteriosDebito << "debito.idEconomico in ($listagemIdEconomicos)";
          } senao {
            se (listagemIdImoveis != "") {
              criteriosDebito << "debito.idImovel in ($listagemIdImoveis)";
            }
          }
        }
        if (!pagamentosDebitos.isEmpty() && hasFiltroDataPagamento) {
          pagamentosDebitos.each { i -> listaIdDebitos << i.debito.id}
        }
        
        se (!listaIdDebitos.isEmpty()) {
          listaIdDebitos.unique().collate(30).each{idsDebitos->
            respostaReceitasDebitos = FONTE_TRIBUTOS.debitos.receitas.busca(
              criterio: criteriosDebito.join(' and ') + " and debito.id in ("+ idsDebitos.join(',') +")"
            ).collect { receitaDebito -> receitaDebito };
              }
        } senao {
          respostaReceitasDebitos = FONTE_TRIBUTOS.debitos.receitas.busca(
            criterio: criteriosDebito.join(' and ')
          ).collect { receitaDebito -> receitaDebito };
            }
        
        
        respostaReceitasDebitos.each { receitaDebito ->
          idsEconomicos << receitaDebito.debito.idEconomico;
          idsImoveis << receitaDebito.debito.idImovel;
          idsReceitasDiversas << receitaDebito.debito.idReceitaDiversa;
          idsNotasAvulsas << receitaDebito.debito.idNotaAvulsa;
        }
        
        respostaReceitasDebitos.sort {
          a, b -> a.debito?.ano <=> b.debito?.ano ?:
          a.debito?.dtVencimento <=> b.debito?.dtVencimento ?:
          a.debito?.nroParcela <=> b.debito?.nroParcela
        }
      }
    }
    
    respostaReceitasDividas = [];
    se (BUSCA_DIVIDAS) {
      criterioPagamentoDivida = criterioPagamento.replace('xxx', 'divida');
      pagamentosDividas = [];

      if (hasFiltroDataPagamento) {
        criterioPagamentoDividaAtiva = criterioPagamentoDivida + " and tipoGuia = 'DIVIDA_ATIVA'";
        criterioPagamentoDividaParcelamento = criterioPagamentoDivida + " and tipoGuia = 'PARCELAMENTO'";
        pagamentosDividas = FONTE_TRIBUTOS.pagamentos.detalhes.busca(criterio: criterioPagamentoDividaAtiva).collect { it };
        pagamentosDividas += FONTE_TRIBUTOS.pagamentos.detalhes.busca(criterio: criterioPagamentoDividaParcelamento).collect { it }.findAll { it.idDivida != null };
      }
      
      if (hasFiltroDataPagamento && pagamentosDividas.isEmpty()) {
        imprimir "Sem pagamentos para dividas"
      } else {
        criteriosDivida = ["contribuinte.id in ($contribuinte.id)"];
        se (parametroSituacao) {
          criteriosDivida << "divida.situacao in ($parametroSituacao)";
        }
        se (parametros.creditosTributarios?.valor) {
          criteriosDivida << "divida.creditoTributario.id in ("+ parametros.creditosTributarios.valor.replace("'","") +")";
        }
        se (paramDtVctoInicial) {
          criteriosDivida << "divida.dataVencimento >= '"+paramDtVctoInicial+"'";
          criteriosDivida << "divida.dataVencimento <= '"+paramDtVctoFinal+"'";
        }
        se (parametroAnos) {
          criteriosDivida << Caracteres.substituir(parametroAnos, "{ano}", "ano");
        }
        se (listagemIdImoveis != "" && listagemIdEconomicos != "") {
          criteriosDivida << "( divida.idImovel in ($listagemIdImoveis) or divida.idEconomico in ($listagemIdEconomicos) )";
        } senao {
          se (listagemIdEconomicos != "") {
            criteriosDivida << "divida.idEconomico in ($listagemIdEconomicos)";
          } senao {
            se (listagemIdImoveis != "") {
              criteriosDivida << "divida.idImovel in ($listagemIdImoveis)";
            }
          }
        }
  		
        if (!pagamentosDividas.isEmpty() && hasFiltroDataPagamento) {
          
          pagamentosDividas.each { i -> listaIdDividas << i.divida.id }
          
        }
        
        se (!listaIdDividas.isEmpty()) {
          listaIdDividas.unique().collate(30).each{idsDividas->
			
            FONTE_TRIBUTOS.dividas.receitas.busca(
              criterio: criteriosDivida.join(' and ') + " and divida.id in ("+ idsDividas.join(',') +")"
            ).collect { receitaDivida -> respostaReceitasDividas << receitaDivida };
              }
        } senao {
          respostaReceitasDividas = FONTE_TRIBUTOS.dividas.receitas.busca(
            criterio: criteriosDivida.join(' and ')
          ).collect { receitaDivida -> receitaDivida };
            }
        
        respostaReceitasDividas.sort { a, b -> a.divida?.ano <=> b.divida?.ano };
          
          respostaReceitasDividas.each { receitaDivida ->
            idsEconomicos << receitaDivida.divida.idEconomico;
            idsImoveis << receitaDivida.divida.idImovel;
            idsReceitasDiversas << receitaDivida.divida.idReceitaDiversa;
            idsNotasAvulsas << receitaDivida.divida.idNotaAvulsa;
          }


        if (!hasFiltroDataPagamento && (!parametroSituacao || parametroSituacao.posicao('PAGA', 0) > 0)) {
          respostaReceitasDividas.collect { it.divida.id }.unique().collate(30).each { chunkIds ->
            pagamentosDividas += FONTE_TRIBUTOS.pagamentos.detalhes.busca(
              criterio: "divida.id in (${chunkIds.join(',')})"
            ).collect { it };
          }
        }
      }
    }
    
    respostaParcelamentos = [];
    composicoes = [];
    se (BUSCA_PARCELAMENTOS) {
      criterioPagamentoParcelamento = criterioPagamento.replace('xxx', 'parcelamento');
      
      pagamentosParcelamentos = [];
      criterioPagamentoParcelamento += " and tipoGuia = 'PARCELAMENTO'"
      if (hasFiltroDataPagamento || !parametroSituacao || (parametroSituacao && parametroSituacao.posicao('PAGA', 0 ) > 0)) {
        pagamentosParcelamentos = FONTE_TRIBUTOS.pagamentos.detalhes.busca(criterio: criterioPagamentoParcelamento).collect { it };
          }
      
      if (hasFiltroDataPagamento && pagamentosParcelamentos.isEmpty()) {
        imprimir "Sem pagamentos para parcelamentos"
      } else {
        criteriosParcelamento = ["parcelamento.contribuinte.id in ($contribuinte.id)"];
        se (parametroSituacao) {
          criteriosParcelamento << "situacao in ($parametroSituacao)";
        }
        se (parametros.creditosTributarios?.valor) {
          criteriosParcelamento << "parcelamento.creditoTributario.id in (" + parametros.creditosTributarios.valor.replace("'","") + ")";
        }
        se (parametros.parcelamentos?.valor) {
          criteriosParcelamento << "parcelamento.id in (" + parametros.parcelamentos.valor.replace("'","") + ")";
        }
        se (paramDtVctoInicial) {
          criteriosParcelamento << "dtVencimento >= '" + paramDtVctoInicial + "'";
          criteriosParcelamento << "dtVencimento <= '" + paramDtVctoFinal + "'";
        }
        se (paramDtLanctoInicial) {
          criteriosParcelamento << "parcelamento.dtParcelamento >= '" + paramDtLanctoInicial + "'";
          criteriosParcelamento << "parcelamento.dtParcelamento <= '" + paramDtLanctoFinal + "'";
        }
        se (parametroAnos) {
          wSituacao = [
            Caracteres.substituir(parametroAnos, "{ano}", "parcelamento.anoParcelamento"),
            Caracteres.substituir(parametroAnos, "{ano}", "parcelamento.anoLancamento")
          ].join(' or ');
          criteriosParcelamento << "($wSituacao)";
        }
        se (listagemIdImoveis != "" && listagemIdEconomicos != "") {
          criteriosParcelamento << "(parcelamento.idImovel in ($listagemIdImoveis) or parcelamento.idEconomico in ($listagemIdEconomicos))";
        } senao {
          se (listagemIdEconomicos != "") {
            criteriosParcelamento << "parcelamento.idEconomico in ($listagemIdEconomicos)";
          } senao {
            se (listagemIdImoveis != "") {
              criteriosParcelamento << "parcelamento.idImovel in ($listagemIdImoveis)";
            }
          }
        }
        if (!pagamentosParcelamentos.isEmpty() && hasFiltroDataPagamento) {
          pagamentosParcelamentos.each { i -> listaIdParcelasParcelamento << i.pagamento.parcela.id }
        }
        
        se (!listaIdParcelasParcelamento.isEmpty()) {
          listaIdParcelasParcelamento.unique().collate(30).each{ids->
            FONTE_TRIBUTOS.parcelamentos.parcelas.busca(
              criterio: criteriosParcelamento.join(' and ') + " and id in ("+ ids.join(',') +")"
            ).collect {parcelamento -> respostaParcelamentos << parcelamento };
              }
        } senao {
          respostaParcelamentos = FONTE_TRIBUTOS.parcelamentos.parcelas.busca(
            criterio: criteriosParcelamento.join(' and ')).collect { parcelamento -> parcelamento };
            }
        
        respostaParcelamentos.sort {
          a, b -> a.parcelamento?.anoParcelamento <=> b.parcelamento?.anoParcelamento ?:
          a.parcelamento?.dtVencimento <=> b.parcelamento?.dtVencimento
        }
        
        filtroComposicao = respostaParcelamentos
        .groupBy { parc -> parc.parcelamento.id }
        .collect { idParcelamento, itens -> idParcelamento }
        .join(',');
        se (filtroComposicao != nulo && !filtroComposicao.vazio) {
          composicoes = FONTE_TRIBUTOS.parcelamentos.composicoes.agrupadas.busca(
            criterio: "parcelamento.id in ($filtroComposicao)"
          ).collect { it };
            }
      }
    }
    
    se (BUSCA_DEBITOS || BUSCA_DIVIDAS) {
      idsImoveis.unique().collate(30).each{lIds ->
        filtroImoveis = lIds.unique().join(',');
        FONTE_TRIBUTOS.imoveis.busca(
          criterio: "id in ($filtroImoveis)").collect { imo -> imo }.each { imovel ->
          referentes["IMOVEIS"]['' + imovel.codigo] = [
            endereco: imovel.enderecoFormatado,
            informacoes: imovel.inscricaoImobiliariaFormatada
          ]
        }
      }
      relEcoId = [:];
      filtroEconomicos = idsEconomicos.unique().join(',');
      se (!Caracteres.vazio(filtroEconomicos)) {
        atividades = FONTE_TRIBUTOS.economicos.atividades.busca(
          criterio: "idEconomico in ($filtroEconomicos)"
        ).collect { atv -> atv };
          FONTE_TRIBUTOS.economicos.busca(
            criterio: "id in ($filtroEconomicos)"
          ).collect { eco -> eco }.each { economico ->
            informacoes = atividades
            .findAll { t -> t.idEconomico == economico.id }
            .collect { t -> t.descricaoPersonalizada ?: t.atividade.descricao }
            .unique()
            .join(', ');
            referentes["ECONOMICOS"]['' + economico.codigo] = [
              endereco: economico.enderecoFormatado,
              informacoes: informacoes
            ];
          }
      }
      
      filtroReceitasDiversas = idsReceitasDiversas.unique().join(',');
      se (!Caracteres.vazio(filtroReceitasDiversas)) {
        FONTE_TRIBUTOS.receitasDiversas.busca(
          criterio: "id in ($filtroReceitasDiversas)"
        ).collect { imo -> imo }.each { rec ->
          referentes["RECEITAS_DIVERSAS"]['' + rec.codigo] = [
            endereco: rec.tipoServico?.descricao,
            informacoes: rec?.comentarioServico
          ]
        }
      }
      
      filtroNotasAvulsas = idsNotasAvulsas.unique().join(',');
      se (!Caracteres.vazio(filtroNotasAvulsas)) {
        FONTE_TRIBUTOS.notasAvulsas.busca(
          criterio: "id in ($filtroNotasAvulsas)"
        ).collect { it }.each { t ->
          referentes["NOTA_FISCAL_AVULSA"]['' + t.numeroNota + '/' + t.serie] = [
            endereco: t.tomador.nome + ' / R$ ' + t.valorTotalServicos,
            informacoes: "" // Campo livre para a especialização
          ]
        }
      }
    }
    
    // Montagem débitos
    se (BUSCA_DEBITOS) {
      debitos = respostaReceitasDebitos.groupBy { it.debito.id };
        idsDebitos = debitos.findAll { idDebito, receitas ->
          debito = receitas[0].debito;
          return enumerador.converter(debito.situacao).valor == 'ABERTO' &&
            (calculaNaoVencida || Datas.diferencaDias(debito.dtVencimento, dataBase) > 0)
        }.collect { idDebito, itens -> idDebito };
          
          acrescimosDebito = acrescimos.calcular('debitos', idsDebitos, dataBase);
      
      valoresDebito = valores.receitas(respostaReceitasDebitos, dataBase);
      debitos.each { idDebito, receitas ->
        debito = receitas[0].debito;
        se (enumerador.converter(debito.situacao).valor == 'ABERTO' || enumerador.converter(debito.situacao).valor == 'PARCELADA') {
          verificaDebitosAbertos = 1;
        }
        vencidoBool = Datas.diferencaDias(debito.dtVencimento, dataBase) > 0;
        vencido = vencidoBool ? [valor: "SIM", descricao: "Sim"] : [valor: "NAO", descricao: "Não"];
          referente = [
            codigo: debito.referente?.identificador,
            tipo : enumerador.converter(debito.tipoCadastro)
          ];
        idsReceitas = receitas.collect { it.id };
          acrescimo = acrescimosDebito.findAll { it.id in idsReceitas };
            pagamento = pagamentosDebitos.findAll { it.debito.id == debito.id };
              valor = valoresDebito.findAll { it.id in idsReceitas };
                infoReferente = referentes?."$referente.tipo.valor"?."$referente.codigo";
        total = acrescimo.sum { it.total } ?: debito.vlLancado;
        correcao = acrescimo.sum { it.correcao };
          juros = acrescimo.sum { it.juro };
            multa = acrescimo.sum { it.multa };
              desconto = debito.vlBeneficio + (vencidoBool ? 0 : debito.vlDesconto);
        valorPago = 0;
        valorLancamento = 0;
        totalLancamento = 0;
        valor.each { val ->
          valorDesconto = val.vlBeneficio + (vencidoBool ? 0 : val.vlDesconto);
          valorLancamento += val.vlLancado;
          acr = acrescimo.find { it.id == val.id }
          totalLancamento += (acr?.total ?: val.vlLancado) - valorDesconto;
        }
        
        if (!mostrarUnicaVencida && vencido.valor == 'SIM' &&
            enumerador.converter(debito.unica).valor == 'SIM' && pagamento.empty) {
          return;
        }
        
        parcelamentosRec = [];
        se (enumerador.converter(debito.situacao).valor == 'PARCELADA') {
          parcelamentosRec = FONTE_TRIBUTOS.parcelamentos.receitas.busca(criterio: "debito.id in ($debito.id)").collect { it };
            }
        
        se (!pagamento.empty) {
          total = 0;
          desconto = 0;
          valorPago = 0;
          correcao = 0;
          multa = 0;
          juros = 0;
          pagamento?.each { pg ->
            total += (
              pg?.valorDevidoLancado +
              pg?.valorDevidoCorrecao +
              pg?.valorDevidoJuros +
              pg?.valorDevidoMulta
            );
            desconto += (
              pg?.valorDescontoConcedidoCorrecao +
              pg?.valorDescontoConcedidoJuros +
              pg?.valorDescontoConcedidoLancado +
              pg?.valorDescontoConcedidoMulta +
              pg?.valorRemidoLancado +
              pg?.valorRemidoMulta +
              pg?.valorRemidoJuros +
              pg?.valorRemidoCorrecao
            );
            valorPago += (pg?.valorPagoLancado +
                          pg?.valorPagoCorrecao +
                          pg?.valorPagoJuros +
                          pg?.valorPagoMulta +
                          pg?.valorPagoCorrecaoParcelada +
                          pg?.valorPagoMultaParcelada +
                          pg?.valorPagoJurosParcelado);
            correcao += pg?.valorDevidoCorrecao;
            multa += pg?.valorDevidoMulta;
            juros += pg?.valorDevidoJuros;
          }
        }
        
        se (!parcelamentosRec.isEmpty()) {
          correcao = parcelamentosRec.sum { it.valorCorrecao } ?: 0;
          multa = parcelamentosRec.sum { it.valorMulta } ?: 0;
          juros = parcelamentosRec.sum { it.valorJuro } ?: 0;
          total = (parcelamentosRec.sum { it.valorTributo } ?: 0) + correcao + multa + juros;
        }
        
        lancto = [
          ano: debito.ano,
          creditoTributario: [
            abreviatura: debito.abreviaturaCredito,
            descricao: debito.descricaoCredito
          ],
          nroParcela: debito.nroParcela,
          dtVencimento: debito.dtVencimento,
          valorLancamento: valorLancamento,
          valor: acrescimo.sum { it.valor } ?: debito.vlLancado,
          desconto: desconto ?: 0,
          correcao: correcao ?: 0,
          juros: juros ?: 0,
          multa: multa ?: 0,
          totalLancamento: totalLancamento,
          total: total - desconto,
          situacao: debito.situacaoResumida,
          status: enumerador.converter(debito.situacao),
          porDiferenca: enumerador.converter(debito.porDiferenca),
          unica: enumerador.converter(debito.unica),
          dtPagamento: debito.dtQuitacao,
          valorPago: valorPago ?: 0,
          valorDiferenca: debito.vlDiferencaPagamento,
          local: debito.siglaBancoPagamento,
          tipoLancamento: [valor: "DEBITO", descricao: "Débitos"],
          referente: referente.tipo.descricao + " " + referente.codigo,
          referenteEndereco: infoReferente?.endereco,
          referenteInformacoes: infoReferente?.informacoes,
          vencido: vencido
        ];
        lancamentos << lancto;
      }
    }
    
    // Montagem dívidas
    se (BUSCA_DIVIDAS) {
      dividas = respostaReceitasDividas.groupBy { it.divida.id };
        idsDividas = dividas.findAll { idDivida, receitas ->
          divida = receitas[0].divida;
          return enumerador.converter(divida.situacaoDivida).valor == 'ABERTO' &&
            (calculaNaoVencida || Datas.diferencaDias(divida.dataVencimento, dataBase) > 0)
        }.collect { idDivida, itens -> idDivida };
          acrescimosDivida = acrescimos.calcular('dividas', idsDividas, dataBase);
      
      idsDividasParcelas = dividas.findAll { idDivida, receitas ->
        divida = receitas[0].divida;
        return enumerador.converter(divida.situacaoDivida).valor == 'PARCELADA'
      }.collect { idDivida, itens -> idDivida }.join(',');
      parcelamentosRec = [];
      se (idsDividasParcelas != '') {
        parcelamentosRec = FONTE_TRIBUTOS.parcelamentos.receitas.busca(criterio: "divida.id in ($idsDividasParcelas)", parametros: [ incluirCancelados: true ]);
      }
      dividas.each { idDivida, receitas ->
        divida = receitas[0].divida;
        situacaoDivida = enumerador.converter(divida.situacaoDivida).valor;
        
        se (situacaoDivida == 'ABERTO' || situacaoDivida == 'PARCELADA') {
          verificaDividasAbertas = 1;
        }
        referente = [
          codigo: divida.referente?.codigo,
          tipo: enumerador.converter(divida.referente.tipo)
        ];
        parcelamento = nulo;
        idsReceitas = receitas.collect { it.id };
          acrescimo = acrescimosDivida.findAll { it.id in idsReceitas };
            parcReceita = parcelamentosRec.findAll { it.idDivida == divida.id };
              pagamento = pagamentosDividas.findAll { it.divida.id == divida.id };
                infoReferente = referentes?."$referente.tipo.valor"?."$referente.codigo";
        total = acrescimo.sum { it.total } ?: divida.valorTributoAtual;
        
        valor = divida.valorTributoAtual;
        correcao = 0;
        multa = 0;
        juros = 0;
        
        se (situacaoDivida == 'CANCELADA') {
          valor = acrescimo.sum { it.valor } ?: divida.valorTributoAtual;
        }
        
        se (!(situacaoDivida in ['PAGA', 'PAGA_PARCELAMENTO', 'CANCELADA'])) {
          correcao = acrescimo.sum { it.correcao } ?: 0;
          juros = acrescimo.sum { it.juro } ?: 0;
          multa = acrescimo.sum { it.multa } ?: 0;
        }
        
        desconto = 0;
        
        acrescimo.each { ac ->
          desconto += (
            ac.valorRemissao +
            ac.valorAnistiaTributo +
            ac.valorAnistiaCorrecao +
            ac.valorAnistiaJuro +
            ac.valorAnistiaMulta
          );
        }
        
        valorPago = 0;
        valorDiferenca = 0;
        
        se (!pagamento.empty) {
          pagamento?.each { pg ->
            se (situacaoDivida != 'ABERTO') {
              desconto += (pg?.valorDescontoConcedidoCorrecao +
                           pg?.valorDescontoConcedidoJuros +
                           pg?.valorDescontoConcedidoLancado +
                           pg?.valorDescontoConcedidoMulta +
                           pg?.valorRemidoLancado +
                           pg?.valorRemidoMulta +
                           pg?.valorRemidoJuros +
                           pg?.valorRemidoCorrecao);
            }
            
            se (situacaoDivida in ['PAGA', 'PAGA_PARCELAMENTO']) {
              isParcelamento = enumerador.converter(pg.pagamento?.tipoLancamento).valor == "PARCELAMENTO";
              valorDiferencaCorrecao = 0;
              valorDiferencaJuros = 0;
              valorDiferencaMulta = 0;
              
              se (isParcelamento) {
                valorPagoCorrecao = pg?.valorPagoCorrecaoParcelada;
                valorPagoJuros = pg?.valorPagoJurosParcelado;
                valorPagoMulta = pg?.valorPagoMultaParcelada;
              } senao {
                valorDiferencaCorrecao = (pg?.valorDiferencaCorrecao > 0 ? pg?.valorDiferencaCorrecao : 0);
                valorDiferencaJuros = (pg?.valorDiferencaJuros > 0 ? pg?.valorDiferencaJuros : 0);
                valorDiferencaMulta = (pg?.valorDiferencaMulta > 0 ? pg?.valorDiferencaMulta : 0);
                valorPagoCorrecao = pg?.valorPagoCorrecao;
                valorPagoJuros = pg?.valorPagoJuros;
                valorPagoMulta = pg?.valorPagoMulta;
              }
              
              valor += pg?.valorPagoLancado;
              correcao += valorPagoCorrecao - valorDiferencaCorrecao;
              juros += valorPagoJuros - valorDiferencaJuros;
              multa += valorPagoMulta - valorDiferencaMulta;
              valorPago += (
                pg?.valorPagoLancado +
                valorPagoCorrecao +
                valorPagoJuros +
                valorPagoMulta
              );
              valorDiferenca += (
                valorDiferencaCorrecao +
                valorDiferencaJuros +
                valorDiferencaMulta +
                (pg?.outrosDescCorrecao * -1) +
                (pg?.outrosDescJuros * -1) +
                (pg?.outrosDescMulta * -1) +
                (pg?.outrosDescLancado * -1)
              );
            }
            
            isParcelamentoAberto = enumerador.converter(pg.pagamento?.tipoLancamento).valor == "PARCELAMENTO";
            valorPagoCorrecaoAberto = isParcelamentoAberto ? pg?.valorPagoCorrecaoParcelada : pg?.valorPagoCorrecao;
            valorPagoJurosAberto = isParcelamentoAberto ? pg?.valorPagoJurosParcelado : pg?.valorPagoJuros;
            valorPagoMultaAberto = isParcelamentoAberto ? pg?.valorPagoMultaParcelada : pg?.valorPagoMulta;

            se (situacaoDivida == 'ABERTO' && (pg?.valorPagoLancado > 0 || (isParcelamentoAberto && (valorPagoCorrecaoAberto + valorPagoJurosAberto + valorPagoMultaAberto) > 0))) {
              valorPago += (
                pg?.valorPagoLancado +
                valorPagoCorrecaoAberto +
                valorPagoJurosAberto +
                valorPagoMultaAberto
              );

              valorDiferenca += (
                (!isParcelamentoAberto && pg?.valorDiferencaCorrecao > 0 ? pg?.valorDiferencaCorrecao : 0) +
                (!isParcelamentoAberto && pg?.valorDiferencaJuros > 0 ? pg?.valorDiferencaJuros : 0) +
                (!isParcelamentoAberto && pg?.valorDiferencaMulta > 0 ? pg?.valorDiferencaMulta : 0) +
                (pg?.outrosDescCorrecao * -1) +
                (pg?.outrosDescJuros * -1) +
                (pg?.outrosDescMulta * -1) +
                (pg?.outrosDescLancado * -1)
              );
            }
          }
        }
        
        se (!parcReceita.empty) {
          desconto = parcReceita.sum {
            it.valorDescontoTributo + it.valorDescontoCorrecao + it.valorDescontoJuro + it.valorDescontoMulta
          }
          valor = parcReceita.sum { it.valorTributo } ?: 0;
          correcao = parcReceita.sum { it.valorCorrecao } ?: 0;
          juros = parcReceita.sum { it.valorJuro } ?: 0;
          multa = parcReceita.sum { it.valorMulta } ?: 0;
          idParcelamento = parcReceita[0].idParcelamento;
          parcelamentoDb = FONTE_TRIBUTOS.parcelamentos.busca(criterio: "id in ($idParcelamento)", primeiro: true);
          dataHora = Datas.formatar(parcelamentoDb.dhParcelamento, 'dd/MM/yyyy');
          parcelamento = "Nº $parcelamentoDb.nroParcelamento/$parcelamentoDb.anoParcelamento em $dataHora";
        }
        
        total = valor + correcao + juros + multa;
        
        fonteDividas = Dados.tributos.v2.dividas;
        
        fonteDividas = Dados.tributos.v2.dividas;
        
        filtroDividas = "id = $divida.id"
        
        dadosDividas = fonteDividas.busca(criterio: filtroDividas,campos: "protestada, executada, codigo")
        
        percorrer (dadosDividas) { itemDividas ->
          ehAjuizada = itemDividas.executada.valor
          ehProtestado = itemDividas.protestada.valor
          
          fonteDividasProc = Dados.procuradoria.v2.dividas;
          
          filtroDividasProc = "idUnico = $itemDividas.codigo"
          dadosDividasProc = fonteDividasProc.buscar(criterio: filtroDividasProc)
          
          percorrer (dadosDividasProc) { itemProc ->
            fonteDocumentosDividaScript = Dados.procuradoria.v2.documentosDividaScript;
            imprimir "ID PROC: "+itemProc.id
            filtroDocumentosDividaScript = "idDivida = $itemProc.id"
            
            dadosDocumentosDividaScript = fonteDocumentosDividaScript.buscar(criterio: filtroDocumentosDividaScript)
            nroCda = '---'
            nroPeticao = '---'
            codigoProcesso = '---'
            nroProcesso = '---'
            nroTitulo = '---'
            percorrer (dadosDocumentosDividaScript) { itemDocumentosDividaScript ->
              imprimir "ENTROU"
              imprimir itemDocumentosDividaScript.idDocumento +'---'+itemDocumentosDividaScript.tipoDocumento +"---"+itemDocumentosDividaScript.dtCanc 
              if (itemDocumentosDividaScript.tipoDocumento == 'C' && itemDocumentosDividaScript.dtCanc.format('dd/MM/yyyy') == '01/01/1800'){
                imprimir "ENTROU CDA " + itemDocumentosDividaScript.idDocumento
                nroCda = itemDocumentosDividaScript.idDocumento+"/"+itemDocumentosDividaScript.anoDocumento
              }
              if (itemDocumentosDividaScript.tipoDocumento == 'P' && itemDocumentosDividaScript.dtCanc.format('dd/MM/yyyy') == '01/01/1800'){
                imprimir "ENTROU PETIÇÃO " + itemDocumentosDividaScript.idDocumento
                nroPeticao = itemDocumentosDividaScript.idDocumento+"/"+itemDocumentosDividaScript.anoDocumento
                /*    fonteExecucoesFiscais = Dados.procuradoria.v2.execucoesFiscais;

filtroExecucoesFiscais = "idPeticao = $itemDocumentosDividaScript.idDocumento"

dadosExecucoesFiscais = fonteExecucoesFiscais.buscar(criterio: filtroExecucoesFiscais,campos: "codigoExecucao, processo")

percorrer (dadosExecucoesFiscais) { itemExecucoesFiscais ->
codigoProcesso = itemExecucoesFiscais.codigoExecucao
nroProcesso = itemExecucoesFiscais.processo
}*/
              }
              
              fonteProtestos = Dados.procuradoria.v2.protestos;
              
              filtroProtestos = "nroCda = $itemDocumentosDividaScript.idDocumento and anoCda = $itemDocumentosDividaScript.anoDocumento"
              
              dadosProtestos = fonteProtestos.buscar(criterio: filtroProtestos)
              
              percorrer (dadosProtestos) { itemProtestos ->
                nroTitulo = itemProtestos.processo.substituir('Processo ','')
              }
              
              
            }
            fonteExecucoesFiscaisDividas = Dados.procuradoria.v2.execucoesFiscaisDividas;
            
            filtroExecucoesFiscaisDividas = "idDivida = $itemProc.id"
            
            dadosExecucoesFiscaisDividas = fonteExecucoesFiscaisDividas.buscar(criterio: filtroExecucoesFiscaisDividas)
            
            percorrer (dadosExecucoesFiscaisDividas) { itemExecucoesFiscaisDividas ->
              
              fonteExecucoesFiscais = Dados.procuradoria.v2.execucoesFiscais;
              
              filtroExecucoesFiscais = "id = $itemExecucoesFiscaisDividas.idExecucaoFiscal and situacao != 'CANCELADO'"
              
              dadosExecucoesFiscais = fonteExecucoesFiscais.buscar(criterio: filtroExecucoesFiscais,campos: "codigoExecucao, processo")
              
              percorrer (dadosExecucoesFiscais) { itemExecucoesFiscais ->
                codigoProcesso = itemExecucoesFiscais.codigoExecucao
                nroProcesso = itemExecucoesFiscais.processo
              }
            }
          }
          
          
          
        }
        
        
        
        lancamentos << [
          parcelamento: parcelamento,
          ano: divida.ano,
          creditoTributario: [
            abreviatura: divida.creditoTributario.abreviatura,
            descricao: divida.creditoTributario.descricao
          ],
          nroParcela: divida.parcela,
          executadaProtestada: enumerador.converter(divida.executada).valor == "SIM" ?
          enumerador.converter(divida.executada) : enumerador.converter(divida.protestada),
          dtVencimento: divida.dataVencimento,
          valorLancamento: valor,
          valor: valor,
          desconto: desconto,
          correcao: correcao ?: 0,
          juros: juros ?: 0,
          multa: multa ?: 0,
          total: total - desconto,
          totalLancamento: total - desconto,
          situacao: divida.situacaoResumidaDivida,
          status: enumerador.converter(divida.situacaoDivida),
          dtPagamento: situacaoDivida in ['PAGA', 'PAGA_PARCELAMENTO'] ? divida.dataQuitacao : nulo,
          valorPago: valorPago,
          valorDiferenca: valorDiferenca,
          local: divida.siglaBancoPagamento,
          tipoLancamento: [valor: "DIVIDA_ATIVA", descricao: "Dívidas Ativas"],
          referente: referente.tipo.descricao + " " + referente.codigo,
          referenteEndereco: infoReferente?.endereco,
          referenteInformacoes: infoReferente?.informacoes,
          vencido: Datas.diferencaDias(divida.dataVencimento, dataBase) > 0 ?
          [valor: "SIM", descricao: "Sim"] : [valor: "NAO", descricao: "Não"],
          ehAjuizada: ehAjuizada,
          nroCda: nroCda,
          nroPeticao: nroPeticao,
          codigoProcesso: codigoProcesso,
          nroProcesso: nroProcesso,
          ehProtestado: ehProtestado,
          nroTitulo:  nroTitulo
        ];
      }
    }
    // Montagem parcelamentos
    se (BUSCA_PARCELAMENTOS) {
      idsParcelamentos = respostaParcelamentos.findAll { parcela ->
        return enumerador.converter(parcela.situacao).valor == 'ABERTO' &&
          (calculaNaoVencida || Datas.diferencaDias(parcela.dtVencimento, dataBase) > 0)
      }.groupBy { parc -> parc.parcelamento.id }.collect { idParcelamento, itens -> idParcelamento };
        acrescimosParcelamento = acrescimos.calcular('parcelamentos', idsParcelamentos, dataBase);
      percorrer(respostaParcelamentos) { parcela ->
        se (enumerador.converter(parcela.situacao).valor == 'ABERTO') {
          verificaParcelamentosAbertos = 1;
        }
        vencido = Datas.diferencaDias(parcela.dtVencimento, dataBase) > 0 ?
          [valor: "SIM", descricao: "Sim"] : [valor: "NAO", descricao: "Não"];
            acrescimo = [];
        se (enumerador.converter(parcela.situacao).valor == 'ABERTO' && (calculaNaoVencida || vencido.valor == "SIM")) {
          acrescimo = acrescimosParcelamento.find { it.id == parcela.id };
            }
        total = acrescimo?.total ?: parcela.vlParcela - parcela.vlDesconto;
        
        total += (parcela.vlTotalTaxa +
                  parcela.vlJuroFinanciamento +
                  parcela.vlCorrecaoPrefixada
                 );
        
        correcao = acrescimo?.correcao;
        juros = acrescimo?.juro;
        multa = acrescimo?.multa;
        
        pagamento = pagamentosParcelamentos.findAll { it.pagamento.parcela.id == parcela.id };
          valor = acrescimo?.valor ?: parcela.vlParcela;
        valorPago = 0;
        desconto = parcela.vlDesconto;
        infos1 = composicoes
        .findAll { c -> c.idParcelamento == parcela.parcelamento.id }
        .collect { c -> c.abreviatura + '/' + c.ano }
        .join(', ');
        infos2 = "$parcela.parcelamento.configParcelamento.descricao " +
          " (Lei $parcela.parcelamento.configParcelamento.ato.nroOficial)";
        se (!pagamento.empty) {
          valorPago = 0;
          correcao = 0;
          multa = 0;
          juros = 0;
          
          pagamento?.each { pg ->
            total += (pg?.valorDevidoCorrecao +
                      pg?.valorDevidoJuros +
                      pg?.valorDevidoMulta);
            valorPago += (pg?.valorPagoLancado +
                          pg?.valorPagoCorrecao +
                          pg?.valorPagoJuros +
                          pg?.valorPagoMulta +
                          pg?.valorPagoCorrecaoParcelada +
                          pg?.valorPagoJurosParcelado +
                          pg?.valorPagoMultaParcelada);
            correcao += pg?.valorDevidoCorrecao;
            multa += pg?.valorDevidoMulta;
            juros += pg?.valorDevidoJuros;
          }
        }
        lancamentos << [
          ano: parcela.parcelamento.anoParcelamento,
          creditoTributario: [
            abreviatura: "N/A",
            descricao : "N/A"
          ],
          nroParcela: parcela.nroParcela,
          dtVencimento: parcela.dtVencimento,
          valorLancamento: valor,
          valor: valor,
          desconto: desconto,
          correcao: correcao ?: 0,
          juros: juros ?: 0,
          multa: multa ?: 0,
          total: total,
          totalLancamento: total,
          situacao: parcela.situacaoResumida,
          status: enumerador.converter(parcela.situacao),
          dtPagamento: parcela.dtQuitacao,
          valorPago: valorPago,
          valorDiferenca: parcela.vlDiferencaPagamento,
          local: parcela.siglaBancoPagamento,
          tipoLancamento: [valor: "PARCELAMENTO", descricao: "Parcelamentos"],
          referente: "Parcelamento $parcela.parcelamento.nroParcelamento",
          referenteEndereco: infos1,
          referenteInformacoes: infos2,
          vencido: vencido
        ];
      }
    }
    
    mensagemPendencias = "";
    se (verificaDebitosAbertos != 1 && verificaDividasAbertas != 1 && verificaParcelamentosAbertos != 1 && lancamentos.size == 0) {
      mensagemPendencias = "Sem pendências";
    }
    
    linha = [
      mensagemPendencias: mensagemPendencias,
      contribuinte: [
        codigo: contribuinte.codigo,
        nome: contribuinte.nome,
        nomeFantasia: contribuinte.nomeFantasia,
        cpfCnpj: contribuinte.cpfCnpj,
        endereco: retornoEndereco
      ],
      lancamentos: lancamentos
    ];
    //imprimir linha;
    fonte.inserirLinha(linha);
  }

//imprimir 'EXECUÇÃO DO SCRIPT FINALIZADA';

retornar fonte;