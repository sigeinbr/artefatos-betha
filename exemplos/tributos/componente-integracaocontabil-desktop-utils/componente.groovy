/* ------ Nome a ser dado a este componente  =  [Tributos] Integração contábil receita e dedução desktop - utilitários */
/* ------ Identificador a ser dado a este componente = integracaocontabil.desktop.receita.deducoes.utils (obrigatoriamente igual) */

imprimir 'Executando [Tributos] Integração contábil receita e dedução desktop - utilitários...';

FONTE_TRIBUTOS = Dados.tributos.v2;
enumerador = importar 'enumerador';
buscaTabConfig = FONTE_TRIBUTOS.tabelasAuxiliares.busca(criterio: "descricao = 'Configuração contábil desktop'", primeiro: true);
codTabConfig = buscaTabConfig.codigoTabelaAuxiliar;
buscaRecDed = FONTE_TRIBUTOS.tabelaAuxiliar.registros.busca(parametros: ["codigoTabelaAuxiliar": codTabConfig]);
percorrer(buscaRecDed) { itemRegistros ->
  receitaDeducao = itemRegistros.campo1;
}

completarComZero = { valor, tamanho, caracter = '0' ->
  Caracteres.repetir(caracter, tamanho - ('' + valor).tamanho()) + valor;
}

formatarDescricaoReceita = { descricaoBase ->
  (descricaoBase + Caracteres.repetir(' ', 50 - ('' + descricaoBase).tamanho())).subTexto(0, 50); // retorno
  
}

valorTruncadoComZeros = { valor ->
  resultado = (Numeros.trunca(valor, 2) + 0.00) + '';
  resultado = resultado.substituir('.', '');
  Caracteres.repetir('0', 16 - ('' + resultado).tamanho()) + resultado; // retorno
}

addValor = { listaDeValores, tipo, valor, tipoLancto, idRec, creditoReceita, receitaLancada ->
  se(valor > 0) {
    listaDeValores << [
      tipo          : tipo,
      valor         : valor,
      tipoLancto    : tipoLancto,
      idRec         : idRec,
      creditoReceita: creditoReceita,
      receitaLancada: receitaLancada
    ]
  }
}

addReceita = { listaDeReceitas, descricaoReceita, valorIntegrar ->
  se(valorIntegrar.valor > 0) {
    listaDeReceitas << [
      descricao    : descricaoReceita?.trim() ?: '',
      tipoTributo  : valorIntegrar.tipoLancto,
      valor        : valorIntegrar.valor,
      lancado      : 'NAO',
      deducoes     : [],
      contribuintes: []
    ];
  }
}

montarValoresIntegrar = { receita ->
  
  valoresIntegrar = [];
  
  /* Informações da receita */
  situacao = receita.situacao?.find { it.key == 'valor' }?.value;
  classifReceita = receita.receitas?.classificacao?.find { it.key == 'valor' }?.value;
  tipoReceitaPagamento = receita?.tipoReceitaPagamento?.find { it.key == 'valor' }.collect { it.value }.first();
  receitaContabilizada = receita.receitaContabilizada?.find { it.key == 'valor' }?.value;
  receitaLancada = 'N' ;
  
  se (receitaContabilizada =='SIM') {
    receitaLancada = 'L' ;
  }
  
  se(tipoReceitaPagamento == 'JURO_FINANCIAMENTO') {
    creditoReceita = 1;
    codigoReceita = 1;
    recDescricao = 'Juros de Financiamento';
  }
  se(tipoReceitaPagamento == 'CORRECAO_PREFIXADA') {
    creditoReceita = 2;
    codigoReceita = 2;
    recDescricao = 'Correção Prefixada';
  }
  se(tipoReceitaPagamento == 'TAXA_PARCELAMENTO') {
    creditoReceita = 3;
    codigoReceita = 3;
    recDescricao = 'Taxa de parcelamento';
  }
  se(tipoReceitaPagamento == 'TAXA_EMISSAO_GUIA') {
    creditoReceita = 4;
    codigoReceita = 4;
    recDescricao = 'Taxa de emissão de guia';
  }
  se(tipoReceitaPagamento != "TAXA_EMISSAO_GUIA" && tipoReceitaPagamento != "TAXA_PARCELAMENTO" && tipoReceitaPagamento != "CORRECAO_PREFIXADA" && tipoReceitaPagamento != "JURO_FINANCIAMENTO") {
    creditoReceita = receita.creditosTributarios.id;
    codigoReceita = receita.receitas.id;
    recDescricao = receita.receitas.descricao;
  }
  /* Valor pago de tributo */
  valorTotalPago = ((Numeros.trunca(receita.valorTotalPago, 2) + 0.00) + '').substituir('.', '');
  valorTotalPago = Caracteres.repetir('0', 16 - ('' + valorTotalPago).tamanho()) + valorTotalPago;
  
  /* Valor lançado para receita */
  valorReceita = receita.valorTributo;
  tipoReceita = 'TRIBUTO';
  /* Valores de acréscimos */
  tipoCorrecao = 'CORRECAO';
  tipoJuros = 'JUROS';
  tipoMulta = 'MULTA';
  
  se(classifReceita && classifReceita != 'NAO_TRIBUTARIA' && situacao != "CREDITOS_NAO_INSCRITOS") {
    tipoReceita = situacao == "CREDITOS_INSCRITOS" ? 'DIVIDA_TRIBUTARIA' : 'DIVIDA_NAO_TRIBUTARIA';
    tipoCorrecao = situacao == "CREDITOS_INSCRITOS" ? 'CORRECAO_DIVIDA_TRIBUTARIA' : 'CORRECAO_DIVIDA_NAO_TRIBUTARIA';
    tipoJuros = situacao == "CREDITOS_INSCRITOS" ? 'JUROS_DIVIDA_TRIBUTARIA' : 'JUROS_DIVIDA_NAO_TRIBUTARIA';
    tipoMulta = situacao == "CREDITOS_INSCRITOS" ? 'MULTA_DIVIDA_TRIBUTARIA' : 'MULTA_DIVIDA_NAO_TRIBUTARIA';
  }
  se(receitaDeducao == 'Sim') {
    addValor(valoresIntegrar, 'valorReceita', valorReceita + receita.valorDiferencaTributo + receita.valorDescontoTributo + receita.valorImunidade + receita.valorIncentivoFiscal + receita.valorIsencoes + receita.valorRemissao, tipoReceita, codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorCorrecao', receita.valorCorrecao + receita.valorDiferencaCorrecao + receita.valorDescontoCorrecao, tipoCorrecao, codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorCorrecaoPreFixada', receita.valorCorrecaoPreFixada, tipoCorrecao, codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorJuros', receita.valorJuros + receita.valorDiferencaJuros + receita.valorDescontoJuros, tipoJuros, codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorJurosFinanciamento', receita.valorJurosFinancimento, tipoJuros, codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorMulta', receita.valorMulta + receita.valorDiferencaMulta + receita.valorDescontoMulta, tipoMulta, codigoReceita, creditoReceita, receitaLancada);
  } senao {
    
    addValor(valoresIntegrar, 'valorReceita', valorReceita, tipoReceita, codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorCorrecao', receita.valorCorrecao, tipoCorrecao, codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorCorrecaoPreFixada', receita.valorCorrecaoPreFixada, tipoCorrecao, codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorJuros', receita.valorJuros, tipoJuros, codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorJurosFinanciamento', receita.valorJurosFinancimento, tipoJuros, codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorMulta', receita.valorMulta, tipoMulta, codigoReceita, creditoReceita, receitaLancada);
    
  }
  se(situacao == "CREDITOS_NAO_INSCRITOS" && receitaDeducao == 'Sim') {
    addValor(valoresIntegrar, 'valorDifTributo', receita.valorDiferencaTributo, 'RENUNCIA_TRIBUTO', codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorDifJuro', receita.valorDiferencaJuros, 'RENUNCIA_JURO', codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorDifMulta', receita.valorDiferencaMulta, 'RENUNCIA_MULTA', codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorDifCorrecao', receita.valorDiferencaCorrecao, 'RENUNCIA_CORRECAO', codigoReceita, creditoReceita, receitaLancada);
  } senao {
    se(receitaDeducao == 'Sim') {
      addValor(valoresIntegrar, 'valorDifTributo', receita.valorDiferencaTributo, 'RENUNCIA_DIVIDA', codigoReceita, creditoReceita, receitaLancada);
      addValor(valoresIntegrar, 'valorDifJuro', receita.valorDiferencaJuros, 'RENUNCIA_JURO_DIVIDA', codigoReceita, creditoReceita, receitaLancada);
      addValor(valoresIntegrar, 'valorDifMulta', receita.valorDiferencaMulta, 'RENUNCIA_MULTA_DIVIDA', codigoReceita, creditoReceita, receitaLancada);
      addValor(valoresIntegrar, 'valorDifCorrecao', receita.valorDiferencaCorrecao, 'RENUNCIA_CORRECAO_DIVIDA', codigoReceita, creditoReceita, receitaLancada);
    }
  }
  /* Descontos em pagamentos */
  se(situacao == "CREDITOS_NAO_INSCRITOS" && receitaDeducao == 'Sim') {
    addValor(valoresIntegrar, 'valorDescontoCorrecao', receita.valorDescontoCorrecao, 'DESCONTO_CORRECAO', codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorDescontoJuros', receita.valorDescontoJuros, 'DESCONTO_JURO', codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorDescontoMulta', receita.valorDescontoMulta, 'DESCONTO_MULTA', codigoReceita, creditoReceita, receitaLancada);
    addValor(valoresIntegrar, 'valorDescontoTributo', receita.valorDescontoTributo, 'DESCONTO_TRIBUTO', codigoReceita, creditoReceita, receitaLancada);
  } senao {
    se(receitaDeducao == 'Sim') {
      addValor(valoresIntegrar, 'valorDescontoCorrecao', receita.valorDescontoCorrecao, 'DESCONTO_CORRECAO_DIVIDA', codigoReceita, creditoReceita, receitaLancada);
      addValor(valoresIntegrar, 'valorDescontoJuros', receita.valorDescontoJuros, 'DESCONTO_JURO_DIVIDA', codigoReceita, creditoReceita, receitaLancada);
      addValor(valoresIntegrar, 'valorDescontoMulta', receita.valorDescontoMulta, 'DESCONTO_MULTA_DIVIDA', codigoReceita, creditoReceita, receitaLancada);
      addValor(valoresIntegrar, 'valorDescontoTributo', receita.valorDescontoTributo, 'DESCONTO_TRIBUTO_DIVIDA', codigoReceita, creditoReceita, receitaLancada);
      
      
      /* Beneficios fiscais */
      addValor(valoresIntegrar, 'valorImunidade', receita.valorImunidade, 'IMUNIDADE', codigoReceita, creditoReceita, receitaLancada);
      addValor(valoresIntegrar, 'valorIncentivoFiscal', receita.valorIncentivoFiscal, 'INCENTIVO', codigoReceita, creditoReceita, receitaLancada);
      addValor(valoresIntegrar, 'valorIsencoes', receita.valorIsencoes, 'ISENCAO', codigoReceita, creditoReceita, receitaLancada);
      addValor(valoresIntegrar, 'valorRemissao', receita.valorRemissao, 'REMISSAO', codigoReceita, creditoReceita, receitaLancada);
    }
  }
  
  /* Retorno da lista */
  valoresIntegrar;
}

montarDadosArrecadacaoEstorno = {
  descConvenio,
    enviarContribuintes,
    idIntegracaoContabil,
    entidade,
    exercicio,
    dataMovimentacao,
    codigoTabelaCreditos,
    codigoTabelaReceitas,
    isEstorno = false,
    hashOriginal,
    listaContrib ->
  /* Busca dados da tabela auxiliar que contem o retorno do SAPO */
  buscaTabAuxContabil = FONTE_TRIBUTOS.tabelasAuxiliares.busca(criterio: "descricao = 'Retorno Arrecadações SAPO'", primeiro: true);
  
  receitas = [];
  segmentoD = [];
  recContribuinte = [];
  valorLote = 0;
  
  // Montado receitas para linha 'D'
  percorrer(entidade.receitas) { receita ->
    
    
    se(receita.valorTotalPago <= 0) {
      continuar();
    }
    
    /* Valor do lote */
    se(receitaDeducao == 'Sim') {
      valorLote += receita.valorTotalPago + receita.valorDiferencaTributo + receita.valorDiferencaJuros + receita.valorDiferencaMulta + receita.valorDiferencaCorrecao +
        receita.valorDescontoCorrecao + receita.valorDescontoJuros + receita.valorDescontoMulta + receita.valorDescontoTributo +
        receita.valorImunidade + receita.valorIncentivoFiscal + receita.valorIsencoes + receita.valorRemissao;
    } senao {
      
      valorLote += receita.valorTotalPago;
      
    };
    
    idEntidade = Numeros.numero(entidade.codigo);
    entidadeFormatada = completarComZero(idEntidade, 3);
    
    valoresAIntegrar = montarValoresIntegrar(receita);
    
    /* Dados da tabela auxiliar Conta Contábil */
    criterios = ["campo4 = '$creditoReceita'", "campo9 = '$descConvenio'", "campo1 is not null", "(campo6 = '$idEntidade' or campo6 = '$entidadeFormatada')"];
    buscaValorTab = FONTE_TRIBUTOS.tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: codigoTabelaCreditos], criterio: criterios.join(' and '), primeiro: true);
    /*Efetua validação dos dados na Tabela auxiliar que contém as contas contábeis */
    se(!buscaValorTab) {
      suspender "O crédito tributário '" + creditoReceita + "' não possui dados na tabela auxiliar 'Contas Contábeis' utizando critérios de convenio = '" + descConvenio + "' , entidade = '" + idEntidade + "' e campo da conta contábil com valores ";
    };
      
      /*Fim da validação*/
      contrato = '000000000';
    contaContabil = completarComZero(buscaValorTab.campo1, 6);
    anoConta = Caracteres.repetir(' ', 4 - ('' + buscaValorTab.campo7).tamanho()) + buscaValorTab.campo7;
    
    /* Monta linha 'D' para arquivo */
    percorrer(valoresAIntegrar) { valorIntegrar ->
      se(valorIntegrar.valor > 0) {
        valorFormatado = valorTruncadoComZeros(valorIntegrar.valor);
        recContribuinte = [];
        
        /* Dados da tabela auxiliar que contém as rubricas */
        criterios = ["campo2 is not null", "campo1 = '$exercicio'", "campo8 = '$recDescricao'", "campo5 = '$valorIntegrar.tipoLancto'"];
        buscaValorTabRec = FONTE_TRIBUTOS.tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: codigoTabelaReceitas], criterio: criterios.join(' and '), primeiro: true);
        se(!buscaValorTabRec) {
          suspender "A receita  '" + recDescricao + "' e tipo '" + valorIntegrar.tipoLancto + "' não possui dados na tabela auxiliar 'Rubricas' utizando critérios de convenio = '" + recDescricao + "' , Ano = '" + exercicio + "' ";
        };
          
          descricaoReceita = formatarDescricaoReceita(buscaValorTabRec.campo3);
        contaContabilRec = completarComZero(buscaValorTabRec.campo9, 6);
        historico = '0000';
        idEntidade = completarComZero(buscaValorTabRec.campo10, 3);
        se(idEntidade == '000') {
          idEntidade = entidadeFormatada;
        }
        
         tipoArrec = valorIntegrar.receitaLancada;
        
        se(!contaContabilRec || contaContabilRec == '000000') {
          idEntidadeContabil = buscaValorTabRec.campo10
          idEntidadeContabilPesquisa = Numeros.numero(idEntidadeContabil);
          criteriosConv = ["campo4 = '$creditoReceita'", "campo9 = '$descConvenio'", "campo1 is not null", "(campo6 = '$idEntidadeContabil' or campo6 = '$idEntidadeContabilPesquisa')"];
          buscaValorTab = FONTE_TRIBUTOS.tabelaAuxiliar.registros.busca(criterio: criteriosConv.join(' and '), parametros: [codigoTabelaAuxiliar: codigoTabelaCreditos], primeiro: true);
          se(!buscaValorTab) {
            suspender "O crédito tributário '" + creditoReceita + "' não possui dados na tabela auxiliar 'Contas Contábeis' utizando critérios de convenio = '" + descConvenio + "' , entidade = '" + idEntidade + "' e campo da conta contábil com valores ";
          };
            contaContabilRec = completarComZero(buscaValorTab.campo1, 6);
        }
        addReceita(receitas, descricaoReceita, valorIntegrar);
        
        valorPorContibuinte = FONTE_TRIBUTOS.integracoesContabeisDetalhamentos.busca(criterio: "integracoesContabeis.id = $idIntegracaoContabil and receita.id = $valorIntegrar.idRec ");
        
        percorrer(valorPorContibuinte) { vlrContrib ->
          
          valorPorTipo = 0;
          tipoPagamento = enumerador.converter(vlrContrib.pagamento.tipoLancamento).valor;
          cpfCnpjContrib = Caracteres.repetir(' ', 14 - (vlrContrib.pagamento.contribuinte.cpfCnpj.tamanho())) + vlrContrib.pagamento.contribuinte.cpfCnpj;
          
          se(tipoPagamento == 'PARCELAMENTO' && vlrContrib.idGuia) {
            tipoPagamento = 'DEBITO';
          }
          
          se(tipoPagamento == 'PARCELAMENTO' && vlrContrib.idDivida) {
            tipoPagamento = 'DIVIDA_ATIVA';
          }
          
          /*INICIO TRIBUTO*/
          se(valorIntegrar.tipoLancto == 'TRIBUTO' && tipoPagamento == 'DEBITO' && vlrContrib.valorTributo > 0) {
            valorPorTipo = vlrContrib.valorTributo;
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          se(valorIntegrar.tipoLancto == 'DIVIDA_TRIBUTARIA' && tipoPagamento == 'DIVIDA_ATIVA' && vlrContrib.valorTributo > 0) {
            valorPorTipo = vlrContrib.valorTributo;
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          se(valorIntegrar.tipoLancto == 'DIVIDA_NAO_TRIBUTARIA' && tipoPagamento == 'DIVIDA_ATIVA' && vlrContrib.valorTributo > 0) {
            valorPorTipo = vlrContrib.valorTributo;
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          se(tipoPagamento == 'PARCELAMENTO' && vlrContrib.valorTributo > 0) {
            valorPorTipo = vlrContrib.valorTributo;
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          /*INICIO CORREÇÃO*/
          se(valorIntegrar.tipoLancto == 'CORRECAO' && tipoPagamento == 'DEBITO' && vlrContrib.valorCorrecao + vlrContrib.valorCorrecaoPreFixada > 0) {
            valorPorTipo = (vlrContrib.valorCorrecao + vlrContrib.valorCorrecaoPreFixada);
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          se(valorIntegrar.tipoLancto == 'CORRECAO_DIVIDA_TRIBUTARIA' && tipoPagamento == 'DIVIDA_ATIVA' && (vlrContrib.valorCorrecao + vlrContrib.valorCorrecaoPreFixada) > 0) {
            valorPorTipo = (vlrContrib.valorCorrecao + vlrContrib.valorCorrecaoPreFixada);
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          se(valorIntegrar.tipoLancto == 'CORRECAO_DIVIDA_NAO_TRIBUTARIA' && tipoPagamento == 'DIVIDA_ATIVA' && (vlrContrib.valorCorrecao + vlrContrib.valorCorrecaoPreFixada) > 0) {
            valorPorTipo = (vlrContrib.valorCorrecao + vlrContrib.valorCorrecaoPreFixada);
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          se(tipoPagamento == 'PARCELAMENTO' && (vlrContrib.valorCorrecao + vlrContrib.valorCorrecaoPreFixada) > 0) {
            valorPorTipo = (vlrContrib.valorCorrecao + vlrContrib.valorCorrecaoPreFixada);
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          /*INICIO JUROS*/
          se(valorIntegrar.tipoLancto == 'JUROS' && tipoPagamento == 'DEBITO' && (vlrContrib.valorJuros) > 0) {
            valorPorTipo = (vlrContrib.valorJuros);
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          se(valorIntegrar.tipoLancto == 'JUROS_DIVIDA_TRIBUTARIA' && tipoPagamento == 'DIVIDA_ATIVA' && (vlrContrib.valorJuros) > 0) {
            valorPorTipo = (vlrContrib.valorJuros);
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          se(valorIntegrar.tipoLancto == 'JUROS_DIVIDA_NAO_TRIBUTARIA' && tipoPagamento == 'DIVIDA_ATIVA' && (vlrContrib.valorJuros) > 0) {
            valorPorTipo = (vlrContrib.valorJuros);
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          se(tipoPagamento == 'PARCELAMENTO' && (vlrContrib.valorJuros + vlrContrib.valorJurosFinancimento) > 0) {
            valorPorTipo = (vlrContrib.valorJuros + vlrContrib.valorJurosFinancimento);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          /*INICIO MULTA*/
          se(valorIntegrar.tipoLancto == 'MULTA' && tipoPagamento == 'DEBITO' && vlrContrib.valorMulta > 0) {
            valorPorTipo = vlrContrib.valorMulta;
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          se(valorIntegrar.tipoLancto == 'MULTA_DIVIDA_TRIBUTARIA' && tipoPagamento == 'DIVIDA_ATIVA' && vlrContrib.valorMulta > 0) {
            valorPorTipo = vlrContrib.valorMulta;
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          se(valorIntegrar.tipoLancto == 'MULTA_DIVIDA_NAO_TRIBUTARIA' && tipoPagamento == 'DIVIDA_ATIVA' && vlrContrib.valorMulta > 0) {
            valorPorTipo = vlrContrib.valorMulta;
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          se(tipoPagamento == 'PARCELAMENTO' && vlrContrib.valorMulta > 0) {
            valorPorTipo = vlrContrib.valorMulta;
            valorTribRec = valorTruncadoComZeros(valorPorTipo);
            
            se(valorTribRec != '0000000000000000') {
              recContribuinte << "H$cpfCnpjContrib$valorTribRec";
            }
          }
          
          valorPorTipo = 0;
          valorTribRec = '0000000000000000';
        }
        
        se(isEstorno) {
          /* Monta linhas de estorno */
          rubricaEstorno = buscaValorTabRec.campo2;
          rubricaContabil = buscaValorTabRec.campo2 + Caracteres.repetir('0', 15 - ('' + buscaValorTabRec.campo2).tamanho());
          
          /* Dados da tabela auxiliar que contém os dados da arrecadação no SAPO */
          codTabArrec = buscaTabAuxContabil.codigoTabelaAuxiliar;
          criterios = ["campo6 is not null", "campo4 = '$rubricaEstorno'", "campo1 = '$exercicio'", "campo6 = '$hashOriginal'", "campo3 is not null"];
          buscaTabAuxContabil = FONTE_TRIBUTOS.tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: codTabArrec], criterio: criterios.join(' and '), primeiro: true);
          se(!buscaTabAuxContabil) {
            suspender "O pagamento a ser estornado não teve o arquivo de retorno do contábil imortado para o Tributos Cloud ou não teve a integração efetuada anterior ao estorno !  "
          };
            
            iArrec = Caracteres.repetir('0', 6 - ('' + buscaTabAuxContabil.campo3).tamanho()) + buscaTabAuxContabil.campo3;
          motivoAnulacao = motivoAnulacao + Caracteres.repetir(' ', 100 - ('' + motivoAnulacao).tamanho());
          codCred = '000000';
          nomeCred = nomeCred + Caracteres.repetir(' ', 50 - ('' + nomeCred).tamanho());
          numCheque = '000000';
          dataCheque = dataCheque + Caracteres.repetir(' ', 8 - ('' + dataCheque).tamanho());
          
          segmentoD << "D${idEntidade}000${historico}${contrato}${rubricaContabil}${contaContabilRec}${tipoArrec}${valorFormatado}${descricaoReceita}${anoConta}";
          segmentoD << "E000000${iArrec}${dataMovimentacao}${valorFormatado}${motivoAnulacao}${contaContabilRec}${codCred}${nomeCred}${numCheque}${dataCheque}";
          
        } senao {
          /* Monta linha de arrecadação */
          segmentoD << "D${idEntidade}000${historico}${contrato}${buscaValorTabRec.campo2}${contaContabilRec}${tipoArrec}${valorFormatado}${descricaoReceita}${buscaValorTab.campo7}";
          
          se(enviarContribuintes == 'SIM') {
            percorrer(recContribuinte) { recContrib ->
              segmentoD << recContrib;
            }
          }
        }
      }
    } // Fecha montagem lista segmento 'D'
  } // Fecha receita
  
  retorno = [
    segmentoC: "C${contaContabil}${valorTruncadoComZeros(valorLote)}",
    segmentoD: segmentoD,
    receitas : receitas,
    valorLote: valorLote
  ];
  retorno;
}
Scripts.exportar(
  montarDadosArrecadacaoEstorno: montarDadosArrecadacaoEstorno,
  completarComZero: completarComZero
);

/**/