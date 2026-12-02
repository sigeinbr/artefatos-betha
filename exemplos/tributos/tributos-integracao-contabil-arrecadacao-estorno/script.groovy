/*************************************************************************************************/
/*                                    Componentes necessários                                    */
/*************************************************************************************************/
/* enumerador                                                             (Orquestrado / Padrão) */
/* integracaocontabil.utils                                               (Orquestrado / Padrão) */
/* integracaocontabil.entidades                                     (Específico para a entidade) */
/*************************************************************************************************/
/*                                    Parâmetros necessários                                     */
/*************************************************************************************************/
/* Nome: integracaoContabilId          Tipo: Inteiro                            Obrigatório: Sim */
/*************************************************************************************************/

FONTE_TRIBUTOS = Dados.tributos.v2;

/**
* Parâmetros obrigatórios para execução do script
*/
idIntegracao = parametros?.integracaoContabilId?.valor;
se(idIntegracao == nulo) {
  suspender("Identificador da integração contábil não informado.");
}

/**
* Componentes
*/
enumerador = importar "enumerador";
integracaoUtils = importar "integracaocontabil.utils";
integracaoEntidade = importar "integracaocontabil.entidades";

/**
* Configurações gerais de integração contábil
*/
configIntegracao = FONTE_TRIBUTOS.configuracoes.integracoescontabeis.busca(primeiro: true);
se(configIntegracao == nulo) {
  suspender('Preencha as configurações de integração contábil em: Central de configurações >> Integrações contábeis');
}
enviarContribuintes = enumerador.converter(configIntegracao.enviarContribuintes).valor;

/**
* Funções auxiliares para montagem do layout da contabilidade
*/
montarReceitaTributos = { receita, tipoReceita, descricaoReceita, enviarContribuintes ->
  valorTributo = receita.valorTributo;
  valorDescontoTributo = receita.valorDescontoTributo;
  valorImunidade = receita.valorImunidade;
  valorIncentivoFiscal = receita.valorIncentivoFiscal;
  valorIsencoes = receita.valorIsencoes;
  valorRemissao = receita.valorRemissao;
  valorDifTributo = Numeros.absoluto(receita.valorDiferencaTributo);
  receitastributos = [];
  deducoestributos = [];
  contribuintestributos = [];
  se((valorTributo + valorDifTributo + valorDescontoTributo) > 0) {
    se(descricaoReceita != null) {
      se(enviarContribuintes == 'SIM') {
        percorrer (dadosPorContribuinte) { item ->
          
          valorPorContribuinteClosure = (item.valorTributo
                                         + Numeros.absoluto(item.valorDiferencaTributo)
                                         + item.valorDescontoTributo + item.valorImunidade + item.valorIncentivoFiscal
                                         + item.valorIsencoes + item.valorRemissao)          
          
          retorno = integracaoUtils.montarValorPorItem(item.pagamento, valorPorContribuinteClosure);
          
          se(retorno) {
            idGuia = item.idGuia;
            idDivida = item.idDivida;
            
            addRetorno = [nome: retorno.nome, 
                          tipoPessoa: retorno.tipoPessoa, 
                          numeroDocumento: retorno.numeroDocumento, 
                          valor:(item.valorTributo
                                 + Numeros.absoluto(item.valorDiferencaTributo)
                                 + item.valorDescontoTributo + item.valorImunidade + item.valorIncentivoFiscal
                                 + item.valorIsencoes + item.valorRemissao
                                )];
            
            if (addRetorno.valor > 0) {
              se(idDivida > 0) {
                addRetorno["dividaAtiva"] = idDivida +'';                          
                criterioDivida = "id = " + idDivida;
                minhaDivida = FONTE_TRIBUTOS.dividas.busca(criterio: criterioDivida, primeiro: true);
                se(minhaDivida.size() > 0){
                  addRetorno["exercicio"] = minhaDivida.ano;
                }
                idGuia = 0;
              }
              se(idGuia > 0) {
                addRetorno["lancamentoCredito"] = idGuia+'';
                criterioGuia = "id = " + idGuia;
                meuDebito = FONTE_TRIBUTOS.debitos.busca(criterio: criterioGuia, primeiro: true);                          
                se(meuDebito.size() > 0){
                  addRetorno["exercicio"] = meuDebito.ano;
                }
                idDivida = 0;
              }
              contribuintestributos << addRetorno;
            }
          }
        }
        
        // Unificar contribuintes duplicados
        Map<String, Map> contribuintesMap = [:]
        contribuintestributos.each { contrib ->
          String key = "${contrib.nome}-${contrib.numeroDocumento}-${contrib.exercicio ?: ''}-${contrib.dividaAtiva ?: ''}-${contrib.lancamentoCredito ?: ''}"
          if (contribuintesMap.containsKey(key)) {
            contribuintesMap[key].valor += contrib.valor
          } else {
            contribuintesMap[key] = contrib
          }
        }
        contribuintestributos = contribuintesMap.values().toList()
      }
      
      receitastributos = [
        descricao    : descricaoReceita,
        tipoTributo  : tipoReceita,
        valor        : (valorTributo + valorDifTributo + valorDescontoTributo + valorImunidade
                        + valorIncentivoFiscal + valorIsencoes + valorRemissao),
        lancado      : enumerador.converter(receita.receitaContabilizada).valor,
        deducoes     : [],
        contribuintes: []
      ];
      tipoReceitaAux = tipoReceita.minusculo;
      se(valorDescontoTributo != 0) {
        deducoestributos << [
          descricao    : "Descontos concedidos de " + descricaoReceita + " (" + tipoReceitaAux + ")",
          tipoDevolucao: 'DESCONTOS_CONCEDIDOS',
          valor        : valorDescontoTributo
        ];
      }
      se(valorImunidade != 0) {
        deducoestributos << [
          descricao    : "Imunidade de " + descricaoReceita + " (" + tipoReceitaAux + ")",
          tipoDevolucao: 'OUTRAS_DEDUCOES',
          valor        : valorImunidade
        ];
      }
      se(valorIncentivoFiscal != 0) {
        deducoestributos << [
          descricao    : "Incentivo Fiscal de " + descricaoReceita + " ( " + tipoReceitaAux + ")",
          tipoDevolucao: 'OUTRAS_DEDUCOES',
          valor        : valorIncentivoFiscal
        ];
      }
      se(valorIsencoes != 0) {
        deducoestributos << [
          descricao    : "Isenções de " + descricaoReceita + " (" + tipoReceitaAux + ")",
          tipoDevolucao: 'OUTRAS_DEDUCOES',
          valor        : valorIsencoes
        ];
      }
      se(valorRemissao != 0) {
        deducoestributos << [
          descricao    : "Remissão de " + descricaoReceita + " (" + tipoReceitaAux + ")",
          tipoDevolucao: 'OUTRAS_DEDUCOES',
          valor        : valorRemissao
        ];
      }
      se(valorDifTributo != 0) {
        deducoestributos << [
          descricao    : "Renúncia de " + descricaoReceita + " (" + tipoReceitaAux + ")",
          tipoDevolucao: 'RENUNCIA',
          valor        : valorDifTributo
        ];
      }
    }
    se(deducoestributos.size() > 0) {
      receitastributos.deducoes += deducoestributos;
    } senao {
      receitastributos.remove('deducoes');
    }
    se(contribuintestributos.size() > 0) {
      receitastributos.contribuintes += contribuintestributos;
    } senao {
      receitastributos.remove('contribuintes');
    }
  }
  retornar receitastributos;
}

montarReceitaCorrecao = { receita, tipoReceita, descricaoReceita, enviarContribuintes ->
  valorDescontoCorrecao = receita.valorDescontoCorrecao;
  valorCorrecao = receita.valorCorrecao;
  valorCorrecaoPreFixada = receita.valorCorrecaoPreFixada;
  valorDifCorrecao = Numeros.absoluto(receita.valorDiferencaCorrecao);
  receitascorrecao = [];
  deducoescorrecao = [];
  contribuintescorrecao = [];
  se((valorCorrecao + valorDifCorrecao + valorCorrecaoPreFixada + valorDescontoCorrecao) > 0) {
    se(enviarContribuintes == 'SIM') {
      percorrer (dadosPorContribuinte) { item ->
        valorPorContribuinteClosure = (item.valorCorrecao + item.valorCorrecaoPreFixada + Numeros.absoluto(item.valorDiferencaCorrecao) + item.valorDescontoCorrecao + (enumerador.converter(item.tipoReceitaPagamento).valor == 'CORRECAO_PREFIXADA' ? item.valorTributo : 0));
        
        retorno = integracaoUtils.montarValorPorItem(item.pagamento, valorPorContribuinteClosure);
        se(retorno) {
          idGuia = item.idGuia;
          idDivida = item.idDivida;
          
          addRetorno = [nome: retorno.nome, 
                        tipoPessoa: retorno.tipoPessoa, 
                        numeroDocumento: retorno.numeroDocumento, 
                        valor:(valorPorContribuinteClosure)];
          
          if (addRetorno.valor > 0) {
            se(idDivida > 0) {
              addRetorno["dividaAtiva"] = idDivida +'';                          
              criterioDivida = "id = " + idDivida;
              minhaDivida = FONTE_TRIBUTOS.dividas.busca(criterio: criterioDivida, primeiro: true);
              se(minhaDivida.size() > 0){
                addRetorno["exercicio"] = minhaDivida.ano;
              }
              idGuia = 0;
            }
            se(idGuia > 0) {
              addRetorno["lancamentoCredito"] = idGuia+'';
              criterioGuia = "id = " + idGuia;
              meuDebito = FONTE_TRIBUTOS.debitos.busca(criterio: criterioGuia, primeiro: true);                          
              se(meuDebito.size() > 0){
                addRetorno["exercicio"] = meuDebito.ano;
              }
              idDivida = 0;
            }          
            contribuintescorrecao << addRetorno;
          }
        }
      }
      
      // Unificar contribuintes duplicados
      Map<String, Map> contribuintesMap = [:]
      contribuintescorrecao.each { contrib ->
        String key = "${contrib.nome}-${contrib.numeroDocumento}-${contrib.exercicio ?: ''}-${contrib.dividaAtiva ?: ''}-${contrib.lancamentoCredito ?: ''}"
        if (contribuintesMap.containsKey(key)) {
          contribuintesMap[key].valor += contrib.valor
        } else {
          contribuintesMap[key] = contrib
        }
      }
      contribuintescorrecao = contribuintesMap.values().toList()
    }
    
    receitascorrecao = [
      descricao    : descricaoReceita,
      tipoTributo  : tipoReceita,
      valor        : valorCorrecao + valorCorrecaoPreFixada + valorDifCorrecao + valorDescontoCorrecao,
      lancado      : enumerador.converter(receita.correcaoContabilizada).valor,
      deducoes     : [],
      contribuintes: []
    ];
    tipoReceitaAux = tipoReceita.minusculo;
    se(valorDescontoCorrecao > 0) {
      deducoescorrecao << [
        descricao    : "Descontos concedidos de " + descricaoReceita + " (" + tipoReceitaAux + ")",
        tipoDevolucao: 'DESCONTOS_CONCEDIDOS',
        valor        : valorDescontoCorrecao
      ];
    }
    se(valorDifCorrecao > 0) {
      deducoescorrecao << [
        descricao    : "Renúncia de " + descricaoReceita + " (" + tipoReceitaAux + ")",
        tipoDevolucao: 'RENUNCIA',
        valor        : valorDifCorrecao
      ];
    }
    se(deducoescorrecao.size() > 0) {
      receitascorrecao.deducoes += deducoescorrecao;
    } senao {
      receitascorrecao.remove('deducoes');
    }
    se(contribuintescorrecao.size() > 0) {
      receitascorrecao.contribuintes += contribuintescorrecao;
    } senao {
      receitascorrecao.remove('contribuintes');
    }
  }
  retornar receitascorrecao;
}

montarReceitaJuros = { receita, tipoReceita, descricaoReceita, enviarContribuintes ->
  valorDescontoJuros = receita.valorDescontoJuros;
  valorJuros = receita.valorJuros;
  valorJurosFinancimento = receita.valorJurosFinancimento;
  valorDifJuro = Numeros.absoluto(receita.valorDiferencaJuros);
  receitasjuros = [];
  deducoesjuros = [];
  contribuintesjuros = [];
  se((valorJuros + valorDifJuro + valorJurosFinancimento + valorDescontoJuros) > 0) {
    se(enviarContribuintes == 'SIM') {
      percorrer (dadosPorContribuinte) { item ->
        valorPorContribuinteClosure = (item.valorJuros + item.valorJurosFinancimento + Numeros.absoluto(item.valorDiferencaJuros) + item.valorDescontoJuros + (enumerador.converter(item.tipoReceitaPagamento).valor == 'JURO_FINANCIAMENTO' ? item.valorTributo : 0));
        
        retorno = integracaoUtils.montarValorPorItem(item.pagamento, valorPorContribuinteClosure);
        
        se(retorno) {
          idGuia = item.idGuia;
          idDivida = item.idDivida;
          
          addRetorno = [nome: retorno.nome, 
                        tipoPessoa: retorno.tipoPessoa, 
                        numeroDocumento: retorno.numeroDocumento, 
                        valor:(valorPorContribuinteClosure)];
          
          if (addRetorno.valor > 0) {
            se(idDivida > 0) {
              addRetorno["dividaAtiva"] = idDivida +'';                          
              criterioDivida = "id = " + idDivida;
              minhaDivida = FONTE_TRIBUTOS.dividas.busca(criterio: criterioDivida, primeiro: true);
              se(minhaDivida.size() > 0){
                addRetorno["exercicio"] = minhaDivida.ano;
              }
              idGuia = 0;
            }
            se(idGuia > 0) {
              addRetorno["lancamentoCredito"] = idGuia+'';
              criterioGuia = "id = " + idGuia;
              meuDebito = FONTE_TRIBUTOS.debitos.busca(criterio: criterioGuia, primeiro: true);                          
              se(meuDebito.size() > 0){
                addRetorno["exercicio"] = meuDebito.ano;
              }
              idDivida = 0;
            }          
            contribuintesjuros << addRetorno;
          }
        }
      }
      
      // Unificar contribuintes duplicados
      Map<String, Map> contribuintesMap = [:]
      contribuintesjuros.each { contrib ->
        String key = "${contrib.nome}-${contrib.numeroDocumento}-${contrib.exercicio ?: ''}-${contrib.dividaAtiva ?: ''}-${contrib.lancamentoCredito ?: ''}"
        if (contribuintesMap.containsKey(key)) {
          contribuintesMap[key].valor += contrib.valor
        } else {
          contribuintesMap[key] = contrib
        }
      }
      contribuintesjuros = contribuintesMap.values().toList()
    }
    
    receitasjuros = [
      descricao    : descricaoReceita,
      tipoTributo  : tipoReceita,
      valor        : valorJuros + valorDifJuro + valorJurosFinancimento + valorDescontoJuros,
      lancado      : enumerador.converter(receita.jurosContabilizados).valor,
      deducoes     : [],
      contribuintes: []
    ];
    tipoReceitaAux = tipoReceita.minusculo;
    se(valorDescontoJuros != 0) {
      deducoesjuros << [
        descricao    : "Descontos concedidos de " + descricaoReceita + " (" + tipoReceitaAux + ")",
        tipoDevolucao: 'DESCONTOS_CONCEDIDOS',
        valor        : valorDescontoJuros
      ];
    }
    se(valorDifJuro != 0) {
      deducoesjuros << [
        descricao    : "Renúncia de " + descricaoReceita + " (" + tipoReceitaAux + ")",
        tipoDevolucao: 'RENUNCIA',
        valor        : valorDifJuro
      ];
    }
    se(deducoesjuros.size() != 0) {
      receitasjuros.deducoes += deducoesjuros;
    } senao {
      receitasjuros.remove('deducoes');
    }
    se(contribuintesjuros.size() > 0) {
      receitasjuros.contribuintes += contribuintesjuros;
    } senao {
      receitasjuros.remove('contribuintes');
    }
  }
  retornar receitasjuros;
}

montarReceitaMulta = { receita, tipoReceita, descricaoReceita, enviarContribuintes ->
  valorDescontoMulta = receita.valorDescontoMulta;
  valorMulta = receita.valorMulta;
  valorDifMulta = Numeros.absoluto(receita.valorDiferencaMulta);
  receitasmultas = [];
  deducoesmulta = [];
  contribuintesmulta = [];
  se((valorMulta + valorDifMulta + valorDescontoMulta) > 0) {
    se(enviarContribuintes == 'SIM') {
      percorrer (dadosPorContribuinte) { item ->
        valorPorContribuinteClosure = (item.valorMulta + Numeros.absoluto(item.valorDiferencaMulta) + item.valorDescontoMulta);
        
        retorno = integracaoUtils.montarValorPorItem(item.pagamento, valorPorContribuinteClosure);
        
        se(retorno) {
          idGuia = item.idGuia;
          idDivida = item.idDivida;
          
          addRetorno = [nome: retorno.nome, 
                        tipoPessoa: retorno.tipoPessoa, 
                        numeroDocumento: retorno.numeroDocumento, 
                        valor:(valorPorContribuinteClosure)];
          
          if (addRetorno.valor > 0) {
            se(idDivida > 0) {
              addRetorno["dividaAtiva"] = idDivida +'';                          
              criterioDivida = "id = " + idDivida;
              minhaDivida = FONTE_TRIBUTOS.dividas.busca(criterio: criterioDivida, primeiro: true);
              se(minhaDivida.size() > 0){
                addRetorno["exercicio"] = minhaDivida.ano;
              }
              idGuia = 0;
            }
            se(idGuia > 0) {
              addRetorno["lancamentoCredito"] = idGuia+'';
              criterioGuia = "id = " + idGuia;
              meuDebito = FONTE_TRIBUTOS.debitos.busca(criterio: criterioGuia, primeiro: true);                          
              se(meuDebito.size() > 0){
                addRetorno["exercicio"] = meuDebito.ano;
              }
              idDivida = 0;
            }          
            contribuintesmulta << addRetorno;
          }
        }
      }
      
      // Unificar contribuintes duplicados
      Map<String, Map> contribuintesMap = [:]
      contribuintesmulta.each { contrib ->
        String key = "${contrib.nome}-${contrib.numeroDocumento}-${contrib.exercicio ?: ''}-${contrib.dividaAtiva ?: ''}-${contrib.lancamentoCredito ?: ''}"
        if (contribuintesMap.containsKey(key)) {
          contribuintesMap[key].valor += contrib.valor
        } else {
          contribuintesMap[key] = contrib
        }
      }
      contribuintesmulta = contribuintesMap.values().toList()
    }
    
    receitasmultas = [
      descricao    : descricaoReceita,
      tipoTributo  : tipoReceita,
      valor        : valorMulta + valorDifMulta + valorDescontoMulta,
      lancado      : enumerador.converter(receita.multaContabilizada).valor,
      deducoes     : [],
      contribuintes: []
    ];
    tipoReceitaAux = tipoReceita.minusculo;
    se(valorDescontoMulta != 0) {
      deducoesmulta << [
        descricao    : "Descontos concedidos de " + descricaoReceita + " (" + tipoReceitaAux + ")",
        tipoDevolucao: 'DESCONTOS_CONCEDIDOS',
        valor        : valorDescontoMulta
      ];
    }
    se(valorDifMulta != 0) {
      deducoesmulta << [
        descricao    : "Renúncia de " + descricaoReceita + " (" + tipoReceitaAux + ")",
        tipoDevolucao: 'RENUNCIA',
        valor        : Numeros.absoluto(valorDifMulta)
      ];
    }
    se(deducoesmulta.size() != 0) {
      receitasmultas.deducoes += deducoesmulta;
    } senao {
      receitasmultas.remove('deducoes');
    }
    se(contribuintesmulta.size() > 0) {
      receitasmultas.contribuintes += contribuintesmulta;
    } senao {
      receitasmultas.remove('contribuintes');
    }
  }
  retornar receitasmultas;
}

combinarReceitasIguais = { receitasAgrupadas ->
  receitaAux = [:];
  receitasAgrupadas.each { receita ->
    receita.findAll { it.value != null }.each { key, value ->
      se(key.startsWith("valor")) {
        se(!receitaAux[key]) {
          receitaAux[key] = 0;
        }
        receitaAux[key] += value;
      } senao {
        receitaAux[key] = value;
      }
    }
  }
  receitaAux;
}

integracaoContabil = FONTE_TRIBUTOS.integracoesContabeis.busca(criterio: "id = $idIntegracao", primeiro: true);

tipoIntegracao = enumerador.converter(integracaoContabil.tipoIntegracao).valor;
dataMovimentacao = Datas.formatar(integracaoContabil.dataMovimentacao, 'yyyy-MM-dd');
exercicio = Datas.ano(integracaoContabil.dataMovimentacao);

se(tipoIntegracao == 'ARRECADACOES') {
  /**
* Entidade destino
*/
  entidade = integracaoEntidade.buscar(integracaoContabil.convenio);
  cnpjEntidade = entidade?.cnpj;
  nomeEntidade = entidade?.nome;
  se(cnpjEntidade == nulo) {
    suspender("O CNPJ da entidade destino é obrigatório.");
  }
  
  valorLote = 0;
  tipoRecPagTrib = '';
  tipoRecPagJur = '';
  tipoRecPagMul = '';
  tipoRecPagCor = '';
  receitas = [];
  
  retornoReceitas = FONTE_TRIBUTOS.integracoesContabeisReceitas
  .busca(criterio: "integracoesContabeis.id = $idIntegracao")
  .groupBy { (it.receitas?.id ?: 0) + '_' + it.receitaContabilizada + '_' + (it.situacao ? enumerador.converter(it.situacao).valor : '') }
  
  retornoReceitas.each { key, receitasAgrupadas ->
    
    receitaAux = combinarReceitasIguais(receitasAgrupadas);
    imprimir "receitaAux: " + receitaAux
    situacao = enumerador.converter(receitaAux.situacao).valor;
    naoContabilizavel =  receitaAux.receitas.naoContabilizavel;
    
    se ((receitaAux.valorTotalPago > 0) && (!naoContabilizavel)) {
      se(enviarContribuintes == 'SIM') {
        criterio = "integracoesContabeis.id = $idIntegracao and tipoReceitaPagamento = '$receitaAux.tipoReceitaPagamento.valor' and receitaContabilizada = '$receitaAux.receitaContabilizada.valor'";
        se(receitaAux.receitas?.id && receitaAux.receitas.id > 0) {
          criterio += " and receita.id = $receitaAux.receitas.id"
        }
        
        se (situacao == 'CREDITOS_INSCRITOS') {
          criterio += " and idDivida > 0"
        }
        
        se (situacao == 'CREDITOS_NAO_INSCRITOS') {
          criterio += " and idGuia > 0"
        }
        
        dadosPorContribuinte = FONTE_TRIBUTOS.integracoesContabeisDetalhamentos
        .busca(criterio: criterio)
      }
      
      valorLote += receitaAux.valorTotalPago;
      classifReceita = enumerador.converter(receitaAux.receitas?.classificacao)?.valor;
      tipoReceitaPagamento = enumerador.converter(receitaAux.tipoReceitaPagamento).valor;
      descricaoReceita = receitaAux.receitas ? receitaAux.receitas.descricao.expressao(~/['"]+/).substituirPor('') : '';
      receitaAux['valorCorrecaoPreFixada'] = 0;
      receitaAux['valorJurosFinancimento'] = 0;
      
      tipoRecPagTrib = 'TRIBUTO';
      tipoRecPagJur = 'JUROS';
      tipoRecPagMul = 'MULTA';
      tipoRecPagCor = 'CORRECAO';
      
      se(situacao == "CREDITOS_INSCRITOS") {
        se(classifReceita == 'NAO_TRIBUTARIA') {
          tipoRecPagTrib = 'DIVIDA_NAO_TRIBUTARIA';
          tipoRecPagJur = 'JUROS_DIVIDA_NAO_TRIBUTARIA';
          tipoRecPagMul = 'MULTA_DIVIDA_NAO_TRIBUTARIA';
          tipoRecPagCor = 'CORRECAO_DIVIDA_NAO_TRIBUTARIA';
        } senao {
          tipoRecPagTrib = 'DIVIDA_TRIBUTARIA';
          tipoRecPagJur = 'JUROS_DIVIDA_TRIBUTARIA';
          tipoRecPagMul = 'MULTA_DIVIDA_TRIBUTARIA';
          tipoRecPagCor = 'CORRECAO_DIVIDA_TRIBUTARIA';
        }
      }
      
      se(tipoReceitaPagamento == "JURO_FINANCIAMENTO") {
        descricaoReceita = 'Juro de financiamento';
        receitaAux['valorJurosFinancimento'] = receitaAux.valorTributo;
        receitaAux['valorDescontoJuros'] = receitaAux.valorDescontoTributo;
        receitaAux['valorDiferencaJuros'] = receitaAux.valorDiferencaTributo;
        receitaAux['valorTributo'] = 0;
        receitaAux['valorDescontoTributo'] = 0;
        receitaAux['valorDiferencaTributo'] = 0;
      }
      
      se(tipoReceitaPagamento == "CORRECAO_PREFIXADA") {
        descricaoReceita = 'Correção pré-fixada';
        receitaAux['valorCorrecaoPreFixada'] = receitaAux.valorTributo;
        receitaAux['valorDescontoCorrecao'] = receitaAux.valorDescontoTributo;
        receitaAux['valorDiferencaCorrecao'] = receitaAux.valorDiferencaTributo;
        receitaAux['valorTributo'] = 0;
        receitaAux['valorDescontoTributo'] = 0;
        receitaAux['valorDiferencaTributo'] = 0;
      }
      
      receitaTributos = montarReceitaTributos(receitaAux, tipoRecPagTrib, descricaoReceita, enviarContribuintes);
      receitaCorrecao = montarReceitaCorrecao(receitaAux, tipoRecPagCor, descricaoReceita, enviarContribuintes);
      receitaJuros = montarReceitaJuros(receitaAux, tipoRecPagJur, descricaoReceita, enviarContribuintes);
      receitaMulta = montarReceitaMulta(receitaAux, tipoRecPagMul, descricaoReceita, enviarContribuintes);
      
      receitaTributos && receitas << receitaTributos;
      receitaCorrecao && receitas << receitaCorrecao;
      receitaJuros && receitas << receitaJuros;
      receitaMulta && receitas << receitaMulta;
    }
  }
  
  // Agrupar receitas com informações iguais e somar seus valores
  def receitasAgrupadas = receitas.groupBy { [it.descricao, it.tipoTributo, it.lancado] }.collect { key, receitasGrupo ->
    def receitaAgrupada = receitasGrupo[0].clone()
    receitaAgrupada.valor = receitasGrupo.sum { it.valor ?: 0 }
    receitaAgrupada.contribuintes = receitaAgrupada.contribuintes=[];
    receitaAgrupada.deducoes = receitaAgrupada.deducoes=[];
    receitasGrupo.each{ r-> 
      if (r.contribuintes != null) {
        receitaAgrupada.contribuintes.addAll(r.contribuintes);
      }
      if (r.deducoes != null) {
        receitaAgrupada.deducoes.addAll(r.deducoes)
      }
    }
    receitaAgrupada;
  }
  
  receitasAgrupadas.each{
    if (it.deducoes != null) {
      it.deducoes = it.deducoes.groupBy {d-> [d.descricao, d.tipoDevolucao] }.collect { key1, deducoesGrupo ->
        def deducaoAgrupada = deducoesGrupo[0].clone()
        deducaoAgrupada.valor = deducoesGrupo.sum { it.valor ?: 0 };
          deducaoAgrupada
      }
    }
    /*if (it.contribuintes != null) {
it.contribuintes = it.contribuintes.groupBy {d-> [d.nome, d.tipoPessoa, d.numeroDocumento] }.collect { key1, contribuintesGrupo ->
def contribuinteAgrupado = contribuintesGrupo[0].clone()
contribuinteAgrupado.valor = contribuintesGrupo.sum { it.valor ?: 0 };
contribuinteAgrupado
}
}*/    
  }
  
  tributacaoArrecadacao = [:];
  
  tributacaoArrecadacao['idIntegracao'] = Execucao.atual.protocolo.substituir('-', '');
  tributacaoArrecadacao['entidade'] = [
    nome: nomeEntidade,
    cnpj: cnpjEntidade,
  ];
  tributacaoArrecadacao['data'] = dataMovimentacao;
  tributacaoArrecadacao['exercicio'] = exercicio;
  tributacaoArrecadacao['formaRecebimento'] = integracaoContabil.convenio ? 'CREDITO_BANCARIO' : 'DINHEIRO';
  tributacaoArrecadacao['valorLote'] = valorLote;
  tributacaoArrecadacao['receitas'] = receitasAgrupadas;
  
  
  se(!integracaoContabil.convenio?.nroConvenio?.vazio()) {
    nomeBanco = integracaoContabil.convenio?.agenciaBancaria?.banco?.numero;
    numAgencia = integracaoContabil.convenio?.agenciaBancaria?.nroAgencia;
    digitoAgencia = integracaoContabil.convenio?.agenciaBancaria?.digAgencia;
    descricaoConvenio = integracaoContabil.convenio?.descricao;
    numeroConvenio = integracaoContabil.convenio?.nroConvenio;
    
    numConta = integracaoContabil.convenio.contaBancaria ?: '';
    se(numConta.vazio()) {
      suspender 'O número da conta bancária no convênio é obrigatório.';
    }
    
    digitoConta = integracaoContabil.convenio.dvContaBancaria ?: '';
    se(digitoConta.vazio()) {
      suspender 'O dígito da conta bancária no convênio é obrigatório.';
    }
    
    contaBancaria = [:];
    
    contaBancaria['banco'] = nomeBanco + '';
    contaBancaria['agencia'] = numAgencia + '';
    contaBancaria['numeroConta'] = numConta + '';
    contaBancaria['digitoConta'] = digitoConta + '';
    se(digitoAgencia != '') {
      contaBancaria['digitoAgencia'] = digitoAgencia;
    }
    
    tributacaoArrecadacao['contaBancaria'] = contaBancaria;
    
  }
  
  imprimir '----------------------';
  imprimir 'TRIBUTACAO_ARRECADACAO';
  
  percorrer(receitas) {
    imprimir '- Receita ' + (indice + 1) + ': ' + item.descricao + ' -- ' + item.tipoTributo + ' -- valor receita: ' + (item.valor ?: 0) + ' -- valor deducoes: ' + (item.deducoes?.valor?.sum() ?: 0) + ' -- valor contribuintes: ' + (item.contribuintes?.valor?.sum() ?: 0);
  }
  
  imprimir '____________________________________________________________________________________';
  imprimir "JSON ENVIADO: " + JSON.escrever(tributacaoArrecadacao);
  
  integracaoUtils.enviarParaContabilidade(idIntegracao, tributacaoArrecadacao);
  
}

se(tipoIntegracao == 'ARRECADACOES_ESTORNADAS') {
  
  pagamentosPorIntegracaoDeArrecadacao = FONTE_TRIBUTOS.integracoesContabeisDetalhamentos
  .busca(criterio: "integracoesContabeis.id = $idIntegracao and identificacaoIntegracaoOrigem is not null")
  .groupBy { it.identificacaoIntegracaoOrigem }
  
  pagamentosPorIntegracaoDeArrecadacao.each { idIntegracaoOrigem, pagamentosPorIntegracao ->
    
    valorLote = 0;
    tipoRecPagTrib = '';
    tipoRecPagJur = '';
    tipoRecPagMul = '';
    tipoRecPagCor = '';
    receitas = [];
    
    pagamentosPorReceita = pagamentosPorIntegracao.groupBy {
      it.receita.id  + '_' + it.receitaContabilizada + '_' + (it.idGuia ? 'deb' : '_') + '_' + (it.idDivida ? 'div' : '_')
    }
    
    pagamentosPorReceita.each { chave, pagamentosDaReceita ->
      
      se(enviarContribuintes == 'SIM') {
        dadosPorContribuinte = pagamentosDaReceita /*.groupBy { it.pagamento.contribuinte.id }*/
      }
      
      valorTributo = 0;
      valorTotalPago = 0;
      valorDescontoCorrecao = 0;
      valorDescontoJuros = 0;
      valorDescontoMulta = 0;
      valorDescontoTributo = 0;
      valorImunidade = 0;
      valorIncentivoFiscal = 0;
      valorIsencoes = 0;
      valorRemissao = 0;
      valorCorrecao = 0;
      valorCorrecaoPreFixada = 0;
      valorJuros = 0;
      valorJurosFinancimento = 0;
      valorMulta = 0;
      valorDifTributo = 0;
      valorDifJuro = 0;
      valorDifMulta = 0;
      valorDifCorrecao = 0;
      
      receitaAux = [:];
      
      percorrer(pagamentosDaReceita) { receita ->
        naoContabilizavel = receita.receita.naoContabilizavel;
        se (!naoContabilizavel) {
          receitaAux += receita;
          
          valorLote += receita.valorTotalPago;
          valorTributo += receita.valorTributo;
          valorTotalPago += receita.valorTotalPago;
          valorDescontoCorrecao += receita.valorDescontoCorrecao;
          valorDescontoJuros += receita.valorDescontoJuros;
          valorDescontoMulta += receita.valorDescontoMulta;
          valorDescontoTributo += receita.valorDescontoTributo;
          valorImunidade += receita.valorImunidade;
          valorIncentivoFiscal += receita.valorIncentivoFiscal;
          valorIsencoes += receita.valorIsencoes;
          valorRemissao += receita.valorRemissao;
          valorCorrecao += receita.valorCorrecao;
          valorJuros += receita.valorJuros;
          valorMulta += receita.valorMulta;
          valorDifTributo += receita.valorDiferencaTributo;
          valorDifJuro += receita.valorDiferencaJuros;
          valorDifMulta += receita.valorDiferencaMulta;
          valorDifCorrecao += receita.valorDiferencaCorrecao;

          descricaoReceita = receita.receita.descricao;
          classifReceita = enumerador.converter(receita.receita.classificacao).valor;
          tipoReceitaPagamento = enumerador.converter(receita.tipoReceitaPagamento).valor;
          
          se(tipoReceitaPagamento == "JURO_FINANCIAMENTO") {
            descricaoReceita = 'Juro de financiamento';
            valorJurosFinancimento += receita.valorTributo;
            valorDescontoJuros += receitaAux.valorDescontoTributo;
            valorDifJuro += receitaAux.valorDiferencaTributo;
            valorTributo -= receita.valorTributo;
            valorDescontoTributo -= receita.valorDescontoTributo;
            valorDifTributo -= receita.valorDiferencaTributo;
          }
          
          se(tipoReceitaPagamento == "CORRECAO_PREFIXADA") {
            descricaoReceita = 'Correção pré-fixada';
            valorCorrecaoPreFixada += receita.valorTributo;
            valorDescontoCorrecao += receitaAux.valorDescontoTributo;
            valorDifCorrecao += receitaAux.valorDiferencaTributo;
            valorTributo -= receita.valorTributo;
            valorDescontoTributo -= receita.valorDescontoTributo;
            valorDifTributo -= receita.valorDiferencaTributo;
          }
          
          tipoRecPagTrib = 'TRIBUTO';
          tipoRecPagJur = 'JUROS';
          tipoRecPagMul = 'MULTA';
          tipoRecPagCor = 'CORRECAO';
          
          se (receita.idDivida != nulo && receita.idDivida > 0) {
            se (classifReceita == 'NAO_TRIBUTARIA') {
              tipoRecPagTrib = 'DIVIDA_NAO_TRIBUTARIA';
              tipoRecPagJur = 'JUROS_DIVIDA_NAO_TRIBUTARIA';
              tipoRecPagMul = 'MULTA_DIVIDA_NAO_TRIBUTARIA';
              tipoRecPagCor = 'CORRECAO_DIVIDA_NAO_TRIBUTARIA';
            } senao {
              tipoRecPagTrib = 'DIVIDA_TRIBUTARIA';
              tipoRecPagJur = 'JUROS_DIVIDA_TRIBUTARIA';
              tipoRecPagMul = 'MULTA_DIVIDA_TRIBUTARIA';
              tipoRecPagCor = 'CORRECAO_DIVIDA_TRIBUTARIA';
            }
          }
        }
      }
      
      se (valorTotalPago > 0) {
        receitaAux += [
          valorTributo          : valorTributo,
          valorTotalPago        : valorTotalPago,
          valorDescontoCorrecao : valorDescontoCorrecao,
          valorDescontoJuros    : valorDescontoJuros,
          valorDescontoMulta    : valorDescontoMulta,
          valorDescontoTributo  : valorDescontoTributo,
          valorImunidade        : valorImunidade,
          valorIncentivoFiscal  : valorIncentivoFiscal,
          valorIsencoes         : valorIsencoes,
          valorRemissao         : valorRemissao,
          valorCorrecao         : valorCorrecao,
          valorJuros            : valorJuros,
          valorMulta            : valorMulta,
          valorDiferencaTributo : valorDifTributo,
          valorDiferencaJuros   : valorDifJuro,
          valorDiferencaMulta   : valorDifMulta,
          valorDiferencaCorrecao : valorDifCorrecao,
          valorCorrecaoPreFixada: valorCorrecaoPreFixada,
          valorJurosFinancimento: valorJurosFinancimento,
        ];
        
        receitaTributos = montarReceitaTributos(receitaAux, tipoRecPagTrib, descricaoReceita, enviarContribuintes);
        receitaCorrecao = montarReceitaCorrecao(receitaAux, tipoRecPagCor, descricaoReceita, enviarContribuintes);
        receitaJuros = montarReceitaJuros(receitaAux, tipoRecPagJur, descricaoReceita, enviarContribuintes);
        receitaMulta = montarReceitaMulta(receitaAux, tipoRecPagMul, descricaoReceita, enviarContribuintes);
        
        // https://desenv.betha.com.br/browse/CON-126981
        /*receitaTributos && receitaTributos.remove('lancado');
receitaCorrecao && receitaCorrecao.remove('lancado');
receitaJuros && receitaJuros.remove('lancado');
receitaMulta && receitaMulta.remove('lancado');*/
        
        receitaTributos && receitas << receitaTributos;
        receitaCorrecao && receitas << receitaCorrecao;
        receitaJuros && receitas << receitaJuros;
        receitaMulta && receitas << receitaMulta;
      }
    }
    
    tributacao_estorno_arrecadacao = [
      idIntegracao      : Execucao.atual.protocolo.substituir('-', ''),
      idIntegracaoOrigem: idIntegracaoOrigem,
      data              : dataMovimentacao,
      exercicio         : exercicio,
      valorLote         : valorLote,
      motivo            : integracaoContabil.motivoEstorno.descricao,
      receitas          : receitas
    ];
    
    imprimir '------------------------------';
    imprimir 'TRIBUTACAO_ARRECADACAO_ESTORNO';
    
    percorrer(receitas) {
      imprimir '- Receita ' + (indice + 1) + ': ' + item.descricao + ' -- ' + item.tipoTributo + ' -- valor receita: ' + (item.valor ?: 0) + ' -- valor deducoes: ' + (item.deducoes?.valor?.sum() ?: 0) + ' -- valor contribuintes: ' + (item.contribuintes?.valor?.sum() ?: 0);
    }
    
    imprimir '____________________________________________________________________________________';
    imprimir JSON.escrever(tributacao_estorno_arrecadacao);
    
    integracaoUtils.enviarParaContabilidade(idIntegracao, tributacao_estorno_arrecadacao);
  }
}