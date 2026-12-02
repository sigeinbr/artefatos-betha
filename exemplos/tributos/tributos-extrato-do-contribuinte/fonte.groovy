/*
-> Parâmetros
contribuintes(Obrigatório): Caracter // Identificador dos contribuintes separados por ','
tipo (Opcional, Padrão: Nenhum): Caracter // Tipos(PARCELAMENTOS/DEBITOS/DIVIDAS) de lançamentos separados por ',',
mostrarUnicaVencida (Opcional. Padrão: NAO): Caracter // Opções: SIM/NAO
*/
// Importações
enumerador = importar "enumerador";
valores = importar "valores";
acrescimos = importar "acrescimos";
mostrarUnicaVencida = parametros.mostrarUnicaVencida?.valor == 'SIM';

FONTE_TRIBUTOS = Dados.tributos.v2;

se (parametros.contribuintes?.valor == nulo || Caracteres.vazio(parametros.contribuintes?.valor)) {
  mensagem = "O código do contribuinte é obrigatório";
  Notificacao.nova(mensagem).para(usuario.id).enviar();
  suspender mensagem;
}

parametroTipo = parametros.tipo?.valor ?: "";
BUSCA_DEBITOS = parametroTipo.posicao("DEBITOS", 0) > -1;
BUSCA_DIVIDAS = parametroTipo.posicao("DIVIDAS", 0) > -1;
BUSCA_PARCELAMENTOS = parametroTipo.posicao("PARCELAMENTOS", 0) > -1;

se (!BUSCA_DEBITOS && !BUSCA_DIVIDAS && !BUSCA_PARCELAMENTOS) {
  BUSCA_DEBITOS = true;
  BUSCA_DIVIDAS = true;
  BUSCA_PARCELAMENTOS = true;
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
    referenteNquadraLote: Esquema.caracter,
  ]))
];
fonte = Dados.dinamico.v2.novo(esquema);

parametroSituacao = nulo;

se (parametros.situacao?.valor) {
  parametroSituacao = parametros.situacao?.valor.split(',').collect { item -> "'$item'" }.join(',');
}

parametroAnos = nulo;
se (parametros.ano?.valor) {
  queryAnos = [];
  intervalos = (parametros.ano?.valor + '').split(',');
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

criterioReferente = "";
se (parametros.codigoReferente?.valor) {
  se (parametros.tipoReferente?.selecionado?.valor == 'IMOVEL') {
    ref = FONTE_TRIBUTOS.imoveis.busca(
      criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true
    );
    se (ref.id) {
      criterioReferente = "idImovel = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'ECONOMICO') {
    ref = FONTE_TRIBUTOS.economicos.busca(
      criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true
    );
    se (ref.id) {
      criterioReferente = "idEconomico = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'NOTA_AVULSA') {
    ref = FONTE_TRIBUTOS.notasAvulsas.busca(
      criterio: "codigo = '" + parametros.codigoReferente.valor + "'", primeiro: true
    );
    se (ref.id) {
      criterioReferente = "idNotaAvulsa = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'CONTRIBUICAO_MELHORIA') {
    ref = FONTE_TRIBUTOS.contribuicoesMelhorias.busca(
      criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true
    );
    se (ref.id) {
      criterioReferente = "idContribuicaoMelhoria = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'TRANSFERENCIA_IMOVEIS') {
    ref = FONTE_TRIBUTOS.transferenciasImoveis.busca(
      criterio: "codigoPorAno = '" + parametros.codigoReferente.valor + "'", primeiro: true
    );
    se (ref.id) {
      criterioReferente = "idTransferenciaImoveis = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor == 'RECEITA_DIVERSA') {
    ref = FONTE_TRIBUTOS.receitasDiversas.busca(
      criterio: "codigo = " + parametros.codigoReferente.valor, primeiro: true
    );
    se (ref.id) {
      criterioReferente = "idReceitaDiversa = " + ref.id;
    }
  }
  se (parametros.tipoReferente?.selecionado?.valor && criterioReferente.vazio()) {
    suspender "Não foi encontrado referente com o código informado."
  }
}

// Início relatório
lancamentos = [];
acrescimo = [];
pagamento = [];
valor = [];

listagemContribuintes = FONTE_TRIBUTOS.contribuintes.busca(
  criterio: "id in ($parametros.contribuintes.valor)"
).collect { it };
  
  percorrer(listagemContribuintes) { contribuinte ->
    verificaDebitosAbertos = 0;
    verificaDividasAbertas = 0;
    verificaParcelamentosAbertos = 0;
    retornoEndereco = FONTE_TRIBUTOS.contribuinte.enderecos.busca(
      parametros: [ idContribuinte: contribuinte.id ],
      primeiro: true
    );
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
    se (BUSCA_DEBITOS) {
      
      pagamentosDebitos = FONTE_TRIBUTOS.pagamentos.detalhes.valores.busca(criterio: "debito.contribuinte.id in ($contribuinte.id)");
      criteriosDebito = ["contribuinte.id in ($contribuinte.id)"];
      se (parametroSituacao) {
        criteriosDebito << "debito.situacao in ($parametroSituacao)";
      }
      se (parametros.credito?.valor) {
        criteriosDebito << "debito.idCredito in ($parametros.credito.valor)";
      }
      se (parametroAnos) {
        criteriosDebito << Caracteres.substituir(parametroAnos, "{ano}", "debito.ano");
      }
      se (!criterioReferente.vazio()) {
        criteriosDebito << "debito." + criterioReferente;
      }
      respostaReceitasDebitos = FONTE_TRIBUTOS.debitos.receitas.busca(
        criterio: criteriosDebito.join(' and '),
        ordenacao: "debito.ano, debito.dtVencimento, debito.nroParcela asc"
      ).collect { receitaDebito -> receitaDebito };
        respostaReceitasDebitos.each { receitaDebito ->
          idsEconomicos << receitaDebito.debito.idEconomico;
          idsImoveis << receitaDebito.debito.idImovel;
          idsReceitasDiversas << receitaDebito.debito.idReceitaDiversa;
          idsNotasAvulsas << receitaDebito.debito.idNotaAvulsa;
        }
    }
    
    respostaReceitasDividas = [];
    se (BUSCA_DIVIDAS) {
      pagamentosDividas = FONTE_TRIBUTOS.pagamentos.detalhes.valores.busca(criterio: "divida.contribuinte.id in ($contribuinte.id)");
      criteriosDivida = ["contribuinte.id in ($contribuinte.id)"];
      se (parametroSituacao) {
        criteriosDivida << "divida.situacao in ($parametroSituacao)";
      }
      se (parametros.credito?.valor) {
        criteriosDivida << "divida.creditoTributario.id in ($parametros.credito.valor)";
      }
      se (parametroAnos) {
        criteriosDivida << Caracteres.substituir(parametroAnos, "{ano}", "ano");
      }
      se (!criterioReferente.vazio()) {
        criteriosDivida << criterioReferente;
      }
      respostaReceitasDividas = FONTE_TRIBUTOS.dividas.receitas.busca(
        criterio: criteriosDivida.join(' and '),
        ordenacao: "ano asc"
      ).collect { receitaDivida -> receitaDivida };
        respostaReceitasDividas.each { receitaDivida ->
          idsEconomicos << receitaDivida.divida.idEconomico;
          idsImoveis << receitaDivida.divida.idImovel;
          idsReceitasDiversas << receitaDivida.divida.idReceitaDiversa;
          idsNotasAvulsas << receitaDivida.divida.idNotaAvulsa;
        }
    }
    
    respostaParcelamentos = [];
    composicoes = [];
    se (BUSCA_PARCELAMENTOS) {
      pagamentosParcelamentos= FONTE_TRIBUTOS.pagamentos.detalhes.valores.busca(criterio: "parcelamento.contribuinte.id in ($contribuinte.id)");
      criteriosParcelamento = ["parcelamento.contribuinte.id in ($contribuinte.id)"];
      se (parametroSituacao) {
        criteriosParcelamento << "situacao in ($parametroSituacao)";
      }
      se (parametros.credito?.valor) {
        criteriosParcelamento << "parcelamento.creditoTributario.id in ($parametros.credito.valor)";
      }
      se (parametroAnos) {
        wSituacao = [
          Caracteres.substituir(parametroAnos, "{ano}", "parcelamento.anoParcelamento"),
          Caracteres.substituir(parametroAnos, "{ano}", "parcelamento.anoLancamento")
        ].join(' or ');
        criteriosParcelamento << "($wSituacao)";
      }
      se (!criterioReferente.vazio()) {
        criteriosParcelamento << "parcelamento." + criterioReferente;
      }
      
      respostaParcelamentos = FONTE_TRIBUTOS.parcelamentos.parcelas.busca(
        criterio: criteriosParcelamento.join(' and '),
        ordenacao: "parcelamento.anoParcelamento, nroParcela, dtVencimento asc"
      ).collect { parcelamento -> parcelamento };
        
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
    
    se (BUSCA_DEBITOS || BUSCA_DIVIDAS) {
      filtroImoveis = idsImoveis.unique().join(',');
      se (!Caracteres.vazio(filtroImoveis)) {
        FONTE_TRIBUTOS.imoveis.busca(
          criterio: "id in ($filtroImoveis)"
        ).collect { imo -> imo }.each { imovel ->
          referentes["IMOVEIS"]['' + imovel.codigo] = [
            endereco: imovel.enderecoFormatado,
            informacoes: imovel.inscricaoImobiliariaFormatada,
            lote: imovel.lote,
            quadra: imovel.quadra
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
            .collect { t -> t.atividade.descricao }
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
            (calculaNaoVencida || Datas.diferencaDias(debito.dtVencimento, Datas.hoje()) > 0)
        }.collect { idDebito, itens -> idDebito };
          
          acrescimosDebito = acrescimos.calcular('debitos', idsDebitos);
      
      valoresDebito = valores.receitas(respostaReceitasDebitos, Datas.hoje());
      debitos.each { idDebito, receitas ->
        debito = receitas[0].debito;
        se (enumerador.converter(debito.situacao).valor == 'ABERTO' || enumerador.converter(debito.situacao).valor == 'PARCELADA') {
          verificaDebitosAbertos = 1;
        }
        vencido = Datas.diferencaDias(debito.dtVencimento, Datas.hoje()) > 0 ?
          [valor: "SIM", descricao: "Sim"] : [valor: "NAO", descricao: "Não"];
            referente = [
              codigo: debito.referente?.identificador,
              tipo  : enumerador.converter(debito.tipoCadastro)
            ];
        idsReceitas = receitas.collect { it.id };
          acrescimo = acrescimosDebito.findAll { it.id in idsReceitas };
            pagamento = pagamentosDebitos.findAll { it.idDebito == debito.id }
        valor = valoresDebito.findAll { it.id in idsReceitas };
          infoReferente = referentes?."$referente.tipo.valor"?."$referente.codigo";
        total = acrescimo.sum { it.total } ?: debito.vlLancado;
        correcao = acrescimo.sum { it.correcao };
          juros = acrescimo.sum { it.juro };
            multa = acrescimo.sum { it.multa };
              desconto = debito.vlBeneficio + debito.vlDesconto;
        valorPago = 0;
        valorLancamento = 0;
        totalLancamento = 0;
        valor.each { val ->
          valorDesconto = val.vlBeneficio + val.vlDesconto;
          valorLancamento += val.vlLancado - valorDesconto;
          acr = acrescimo.find { it.id == val.id }
          totalLancamento += (acr?.total ?: val.vlLancado) - valorDesconto;
        }
        
        if (!mostrarUnicaVencida && vencido.valor == 'SIM' && 
            enumerador.converter(debito.unica).valor == 'SIM' && pagamento.empty) {
          return;
        }
        
        se (!pagamento.empty) {
          total = 0;
          desconto = 0;
          valorPago = 0;
          correcao = 0;
          multa = 0;
          juros = 0;
          pagamento?.each { pg ->
            total += (pg?.valorDevidoLancado +
                      pg?.valorDevidoCorrecao +
                      pg?.valorDevidoJuros +
                      pg?.valorDevidoMulta);
            desconto += (pg?.valorDescontoConcedidoCorrecao +
                         pg?.valorDescontoConcedidoJuros +
                         pg?.valorDescontoConcedidoLancado +
                         pg?.valorDescontoConcedidoMulta +
                         pg?.valorRemidoLancado +
                         pg?.valorRemidoMulta +
                         pg?.valorRemidoJuros +
                         pg?.valorRemidoCorrecao);
            valorPago += (pg?.valorPagoLancado +
                          pg?.valorPagoCorrecao +
                          pg?.valorPagoJuros +
                          pg?.valorPagoMulta);
            correcao += pg?.valorDevidoCorrecao;
            multa += pg?.valorDevidoMulta;
            juros += pg?.valorDevidoJuros;
          }
        }
        lancamentos << [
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
          referenteNquadraLote: infoReferente?.lote + "/" + infoReferente?.quadra,
          vencido: vencido
        ];
      }
    }
    // Montagem dívidas
    se (BUSCA_DIVIDAS) {
      dividas = respostaReceitasDividas.groupBy { it.divida.id };
        idsDividas = dividas.findAll { idDivida, receitas ->
          divida = receitas[0].divida;
          return enumerador.converter(divida.situacaoDivida).valor == 'ABERTO' && 
            (calculaNaoVencida || Datas.diferencaDias(divida.dataVencimento, Datas.hoje()) > 0)
        }.collect { idDivida, itens -> idDivida };
          acrescimosDivida = acrescimos.calcular('dividas', idsDividas);
      
      idsDividasParcelas = dividas.findAll { idDivida, receitas ->
        divida = receitas[0].divida;
        return enumerador.converter(divida.situacaoDivida).valor == 'PARCELADA'
      }.collect { idDivida, itens -> idDivida }.join(',');
      parcelamentosRec = [];
      se (idsDividasParcelas != '') {
        parcelamentosRec = FONTE_TRIBUTOS.parcelamentos.receitas.busca(criterio: "divida.id in ($idsDividasParcelas)");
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
              pagamento = pagamentosDividas.findAll { it.idDivida == divida.id };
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
        valorPago = 0;
        
        acrescimo.each { ac ->
          desconto += (ac.valorRemissao +
                       ac.valorAnistiaTributo +
                       ac.valorAnistiaCorrecao +
                       ac.valorAnistiaJuro +
                       ac.valorAnistiaMulta);
        }
        
        se (!pagamento.empty) {
          desconto += 0;
          valorPago = 0;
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
              correcao += pg?.valorDevidoCorrecao + pg?.valorDevidoCorrecaoParcelado;
              multa += pg?.valorDevidoMulta + pg?.valorDevidoMultaParcelado;
              juros += pg?.valorDevidoJuros + pg?.valorDevidoJuroParcelado;
            }
            
            valorPago += (pg?.valorPagoLancado +
                          pg?.valorPagoCorrecao +
                          pg?.valorPagoJuros +
                          pg?.valorPagoMulta +
                          pg?.valorPagoCorrecaoParcelada +
                          pg?.valorPagoMultaParcelada +
                          pg?.valorPagoJurosParcelado);
            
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
          valorPago = 0;
          idParcelamento = parcReceita[0].idParcelamento;
          parcelamentoDb = FONTE_TRIBUTOS.parcelamentos.busca(criterio: "id in ($idParcelamento)", primeiro: true);
          dataHora = Datas.formatar(parcelamentoDb.dhParcelamento, 'dd/MM/yyyy');
          parcelamento = "Nº $parcelamentoDb.nroParcelamento/$parcelamentoDb.anoParcelamento em $dataHora";
        }
        total = valor + correcao + juros + multa;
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
          dtPagamento: divida.dataQuitacao,
          valorPago: valorPago,
          valorDiferenca: divida.valorDiferencaPagamento,
          local: divida.siglaBancoPagamento,
          tipoLancamento: [valor: "DIVIDA_ATIVA", descricao: "Dívidas Ativas"],
          referente: referente.tipo.descricao + " " + referente.codigo,
          referenteEndereco: infoReferente?.endereco,
          referenteInformacoes: infoReferente?.informacoes,
          referenteNquadraLote: infoReferente?.lote + "/" + infoReferente?.quadra,
          vencido: Datas.diferencaDias(divida.dataVencimento, Datas.hoje()) > 0 ?
          [valor: "SIM", descricao: "Sim"] : [valor: "NAO", descricao: "Não"]
        ];
      }
    }
    // Montagem parcelamentos
    se (BUSCA_PARCELAMENTOS) {
      idsParcelamentos = respostaParcelamentos.findAll { parcela ->
        return enumerador.converter(parcela.situacao).valor == 'ABERTO' && 
          (calculaNaoVencida || Datas.diferencaDias(parcela.dtVencimento, Datas.hoje()) > 0)
      }.groupBy { parc -> parc.parcelamento.id }.collect { idParcelamento, itens -> idParcelamento };
        acrescimosParcelamento = acrescimos.calcular('parcelamentos', idsParcelamentos);
      percorrer(respostaParcelamentos) { parcela ->
        se (enumerador.converter(parcela.situacao).valor == 'ABERTO') {
          verificaParcelamentosAbertos = 1;
        }
        vencido = Datas.diferencaDias(parcela.dtVencimento, Datas.hoje()) > 0 ?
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
        
        pagamento = pagamentosParcelamentos.findAll { it.idParcela == parcela.id };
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
            descricao  : "N/A"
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
    } /*senao {
ped = [];
se (verificaDebitosAbertos != 1) {
ped << "débitos";
}
se (verificaDividasAbertas != 1) {
ped << "dívidas";
}
se (verificaParcelamentosAbertos != 1) {
ped << "parcelamentos";
}
mensagemPendencias = "Sem pendências de ${ped.join(', ')}";
}*/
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
    fonte.inserirLinha(linha);
  }

retornar fonte;
