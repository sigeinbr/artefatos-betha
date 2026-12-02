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
simulado =parametros.simulado?.selecionado?.valor?:'SIM';
tokenMigracao = parametros?.token?.valor;
dtInicial =  Datas.formatar(parametros?.dtInicial?.valor, 'yyyy-MM-dd') ;
dtFinal = Datas.formatar(parametros?.dtFinal?.valor, 'yyyy-MM-dd');
fonteIntegracoesContabeis = FONTE_TRIBUTOS.integracoesContabeis;
filtroIntegracoesContabeis = "dataMovimentacao >= '$dtInicial' and dataMovimentacao <= '$dtFinal' "
dadosIntegracoesContabeis = fonteIntegracoesContabeis.busca(criterio: filtroIntegracoesContabeis)


for(def integracoes : dadosIntegracoesContabeis){
idIntegracao = integracoes.id ;
loteIntegracao = integracoes.identificacaoIntegracao;
  
imprimir 'INICIANDO VALIDAÇÃO DO LOTE DE INTEGRAÇÃO : ' + loteIntegracao;  


hoje = Datas.hoje();
se(!idIntegracao) {
  suspender("Identificador da integração contábil não encontrado.");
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
        dadosPorContribuinte.each { idContribuinte, pagamentos ->
         //imprimir 'pagamentos : '  + pagamentos ;
          valorPorContribuinteClosure = { pag ->
            (pag.valorTributo
             + Numeros.absoluto(pag.valorDiferencaTributo)
             + pag.valorDescontoTributo + pag.valorImunidade + pag.valorIncentivoFiscal
             + pag.valorIsencoes + pag.valorRemissao
            );
              }
          retorno = integracaoUtils.montarValorPorContribuinte(pagamentos, valorPorContribuinteClosure);
          se(retorno) {
            hoje = Datas.hoje()
            pag = pagamentos.first();
            idGuia = pag.idGuia;
            idDivida = pag.idDivida;
            if(idDivida) {
              dadosDivida = Dados.tributos.v2.simam.inscricaoDividaAtiva.buscaPorDivida(parametros: ["idDivida": idDivida], primeiro: true);
              nrDivida = dadosDivida.nrDivida
            }  else {
              nrDivida = null
            }
                
                retorno["dividaAtiva"] = nrDivida?:pag.idDivida +'';
                retorno["exercicio"] = Datas.ano(hoje) ;
                retorno["idPagamento"] = pag.pagamento.id;
                retorno["tipoPagamento"] =  enumerador.converter(pag.tipoReceitaPagamento).valor;
                retorno["tipoLancamento"] = enumerador.converter(pag.pagamento.tipoLancamento).valor;
                retorno["descricaoReceita"] = pag.receita.descricao;
                retorno["idReceita"] = pag.receita.id;
                retorno["idContribuinte"] = pag.pagamento.contribuinte.id;
              
              
              
            
            if(idGuia) {
              dadosLancamento = Dados.tributos.v2.simam.lancamentoCredito.buscaPorDebito(parametros: ["idDebido": idGuia], primeiro: true);
              nrLancamento = dadosLancamento.idLancamento
            }  else {
              nrLancamento = null
            }
        
              
                retorno["lancamentoCredito"] = nrLancamento?:pag.idGuia +'';
                retorno["exercicio"] = Datas.ano(hoje) ;
                retorno["idPagamento"] = pag.pagamento.id;
                retorno["tipoPagamento"] =  enumerador.converter(pag.tipoReceitaPagamento).valor;
                retorno["tipoLancamento"] = enumerador.converter(pag.pagamento.tipoLancamento).valor;
                retorno["descricaoReceita"] = pag.receita.descricao;
                retorno["idReceita"] = pag.receita.id;
                retorno["idContribuinte"] = pag.pagamento.contribuinte.id;
                
              
            
            contribuintestributos << retorno;
          }
        };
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
      dadosPorContribuinte.each { idContribuinte, pagamentos ->
        valorPorContribuinteClosure = { pag ->
          (pag.valorCorrecao + pag.valorCorrecaoPreFixada + Numeros.absoluto(pag.valorDiferencaCorrecao) + pag.valorDescontoCorrecao + (enumerador.converter(pag.tipoReceitaPagamento).valor == 'CORRECAO_PREFIXADA' ? pag.valorTributo : 0));
            }
        retorno = integracaoUtils.montarValorPorContribuinte(pagamentos, valorPorContribuinteClosure);
        se(retorno) {
          contribuintescorrecao << retorno;
        }
      };
        }
    
    
    receitascorrecao = [
      descricao    : descricaoReceita,
      tipoTributo  : tipoReceita,
      valor        : valorCorrecao + valorCorrecaoPreFixada + valorDifCorrecao + valorDescontoCorrecao,
      lancado      : 'NAO',//enumerador.converter(receita.receitaContabilizada).valor,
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
      dadosPorContribuinte.each { idContribuinte, pagamentos ->
        valorPorContribuinteClosure = { pag ->
          (pag.valorJuros + pag.valorJurosFinancimento + Numeros.absoluto(pag.valorDiferencaJuros) + pag.valorDescontoJuros + (enumerador.converter(pag.tipoReceitaPagamento).valor == 'JURO_FINANCIAMENTO' ? pag.valorTributo : 0));
            }
        retorno = integracaoUtils.montarValorPorContribuinte(pagamentos, valorPorContribuinteClosure);
        se(retorno) {
          contribuintesjuros << retorno;
        }
      };
        }
    receitasjuros = [
      descricao    : descricaoReceita,
      tipoTributo  : tipoReceita,
      valor        : valorJuros + valorDifJuro + valorJurosFinancimento + valorDescontoJuros,
      lancado      : 'NAO', //enumerador.converter(receita.receitaContabilizada).valor,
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
      dadosPorContribuinte.each { idContribuinte, pagamentos ->
        valorPorContribuinteClosure = { pag ->
          (pag.valorMulta + Numeros.absoluto(pag.valorDiferencaMulta) + pag.valorDescontoMulta);
            }
        retorno = integracaoUtils.montarValorPorContribuinte(pagamentos, valorPorContribuinteClosure);
        se(retorno) {
          contribuintesmulta << retorno;
        }
      };
        }
    receitasmultas = [
      descricao    : descricaoReceita,
      tipoTributo  : tipoReceita,
      valor        : valorMulta + valorDifMulta + valorDescontoMulta,
      lancado      : 'NAO', //enumerador.converter(receita.receitaContabilizada).valor,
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
  };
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
  .groupBy { (it.receitas?.id ?: 0) + '_' + it.receitaContabilizada + '_' + (it.situacao ? enumerador.converter(it.situacao).valor : '') };
    
    retornoReceitas.each { key, receitasAgrupadas ->
      
      receitaAux = combinarReceitasIguais(receitasAgrupadas);
      situacao = enumerador.converter(receitaAux.situacao).valor;
      
      se(receitaAux.valorTotalPago > 0) {
        se(enviarContribuintes == 'SIM') {
          criterio = "integracoesContabeis.id = $idIntegracao and tipoReceitaPagamento = '$receitaAux.tipoReceitaPagamento.valor'";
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
          .groupBy { it.pagamento.contribuinte.id };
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
          receitaAux['valorTributo'] = 0;
        }
        
        se(tipoReceitaPagamento == "CORRECAO_PREFIXADA") {
          descricaoReceita = 'Correção pré-fixada';
          receitaAux['valorCorrecaoPreFixada'] = receitaAux.valorTributo;
          receitaAux['valorTributo'] = 0;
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
  tributacaoArrecadacao['receitas'] = receitas;
  
  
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
  
  comDiferenca = [] ;
  
  // imprimir  'Atual' +   JSON.escrever(tributacaoArrecadacao);
  
  for(def recAjust : receitas ){
    if(recAjust.valor != recAjust.contribuintes.valor.sum()){
     // imprimir   'recAjust : '  + recAjust ;
      comDiferenca << recAjust
    }
  }
  
}

contribValoresNew = [];

comDif = comDiferenca.contribuintes;
comDif.each{ buscaValorCorreto ->
  
  imprimir 'buscaValorCorreto :' + buscaValorCorreto ;
  
  idPagamentoLista = [];
  fonteIntegracoesContabeisDetalhamentos = Dados.tributos.v2.integracoesContabeisDetalhamentos;
  filtroIntegracoesContabeisDetalhamentos = "integracoesContabeis.id = $idIntegracao"
  dadosIntegracoesContabeisDetalhamentos = fonteIntegracoesContabeisDetalhamentos.busca(criterio: filtroIntegracoesContabeisDetalhamentos)
  for(def itemIntegracoesContabeisDetalhamentos : dadosIntegracoesContabeisDetalhamentos) {  
   idPagamentoLista << itemIntegracoesContabeisDetalhamentos.pagamento.id; 

  }
  pagamentIdLista = idPagamentoLista.unique()
  def stringDaLista = pagamentIdLista.join(", ")
  
 // imprimir 'pagamentIdLista' + pagamentIdLista ; 
  for (int i in 0.. buscaValorCorreto.idPagamento.size -1 ){
    pagamentoId = buscaValorCorreto.idPagamento[i]
    pagamentoTipo = buscaValorCorreto.tipoPagamento[i]
    pagamentoDescReceita = buscaValorCorreto.descricaoReceita[i]
    pagamentoIdReceita = buscaValorCorreto.idReceita[i]
    pagamentoTipoLancamento = buscaValorCorreto.tipoLancamento[i]
    pagamentoIdContribuinte = buscaValorCorreto.idContribuinte[i]
    pagamentoDivida = buscaValorCorreto.dividaAtiva[i]
    pagamentoLancamento = buscaValorCorreto.lancamentoCredito[i]
    pagamentoNomeContribuinte = buscaValorCorreto.nome[i] 
    pagamentoTipoPessoa = buscaValorCorreto.tipoPessoa[i] 
    pagamentoDocumento = buscaValorCorreto.numeroDocumento[i]
    pagamentoValor = buscaValorCorreto.valor[i]
    
 //imprimir  "PagamentoId: ${pagamentoId} tipo ${pagamentoTipo} receita  ${pagamentoDescReceita} receita  ${pagamentoIdReceita} tipoLancamento  ${pagamentoTipoLancamento} "
     
  fonteDetalhes = Dados.tributos.v2.pagamentos.detalhes;
           filtroDetalhes = "idContribuinte = $pagamentoIdContribuinte and tipoReceitaPagamento = '$pagamentoTipo' and idReceita = $pagamentoIdReceita and pagamento.id in ($stringDaLista)" 
           dadosDetalhes = fonteDetalhes.busca(criterio: filtroDetalhes)
           somaPag = 0 ;  
           for ( def itemDetalhes : dadosDetalhes){
             classifReceitaAjuste = enumerador.converter(itemDetalhes.receita?.classificacao)?.valor;
            if(itemDetalhes.divida){
               if(classifReceitaAjuste == 'NAO_TRIBUTARIA'){
                  tipoTributo = 'DIVIDA_NAO_TRIBUTARIA'
              }else {
                  tipoTributo = 'DIVIDA_ATIVA_TRIBUTARIA'
              }
            }else {
                  tipoTributo = 'TRIBUTO'      
             }

             if(itemDetalhes.divida){
                 somaPag = somaPag + itemDetalhes.valorPagoLancado 
             } else {
                somaPag = somaPag + itemDetalhes.valorDevidoLancado 
             }
           }
//  imprimir 'buscaValorC' : somaPag;
//  imprimir  "buscaValorC: ${somaPag} tipoTributo ${tipoTributo} " 
    if(pagamentoValor != somaPag ) {
      
    contribValoresNew << [
                          nome: pagamentoNomeContribuinte,
                          tipoPessoa: pagamentoTipoPessoa,
                          numeroDocumento: pagamentoDocumento,
                          valorOld: pagamentoValor,
                          valorNew: somaPag,
                          exercicio: Datas.ano(hoje),
                          descricaoReceita: pagamentoDescReceita,
                          tipoTributo: tipoTributo,
                          tipoPessoa: pagamentoTipoPessoa
                         ]
  }
    
  }   
 
}

  
  if(!contribValoresNew){
    imprimir 'O lote de integração ' + loteIntegracao + ' não possui divergências de valores com sistema Contábil Cloud'
  }


/*Inicia ajuste*/

lote = loteIntegracao
token = 'bearer ' + tokenMigracao

url = 'https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/contribuintes-receitas-arrecadacoes'
urlPut='https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/contribuintes-receitas-arrecadacoes'
urlConsultaStatusLote = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/lotes";
fonteTributos = Dados.tributos.v2;
urlContabil = 'https://contabilidade.cloud.betha.com.br/contabilidade/servicos/integracoes/consulta/'


retornoAuth = fonteTributos.integracoescontabeis.autenticacao.busca(primeiro: true);

servico = Http.servico(urlContabil + lote);
servico.cabecalho('Authorization', retornoAuth.authorization);
servico.cabecalho('User-Access', retornoAuth.userAccess);
respostaContabil = servico.GET();

integracao = respostaContabil.json();
retorno = integracao.documentos

for(def buscaIdArrecadacao : retorno){
  arrecId =  buscaIdArrecadacao.id
  recOrc = buscaIdArrecadacao.receitas.id
}

montaReceitasContribuintes = [] ;
dadosPut = [] ;

 for (def ajustando : contribValoresNew){

 // imprimir  'ajustando   : ' +  ajustando
   
  documento =  ajustando.numeroDocumento ;
  tipoPessoa =  ajustando.tipoPessoa;
  valorOld = ajustando.valorOld;
  valorNew = ajustando.valorNew;
   

         
      fonteContribuintesReceitasArrecadacoes = Dados.contabilidade.v1.contribuintesReceitasArrecadacoes;
      filtroContribuintesReceitasArrecadacoes = "receitaArrecadacao.arrecadacao.id = $arrecId and  valor = $ajustando.valorOld and contribuinte.documento = '$documento' and contribuinte.tipo = '$ajustando.tipoPessoa' "  
      dadosContribuintesReceitasArrecadacoes = fonteContribuintesReceitasArrecadacoes.busca(campos: "receitaArrecadacao(exercicio(ano), arrecadacao(entidade(databaseId, id, nome, cnpj, fusoHorario, uf, descricaoNatureza, codigoNatureza), exercicio(ano), transacaoFinanceiraExercicio(id, situacao), contaBancariaEntidade(id, descricao, contaCorrente, contaPoupanca, contaSalario, marcadores), tipoAplicacaoExercicio(id), retencao(id, descricao, tipo, pagamentoAntecipado), receitaExtra(id, descricao, tipo), estadoCadastro(estado, pronto, prontoOuEmConversao), id, data, numeroDocumento, valor, especificacao, tipoConta, tipoClassificacao, situacao, proprietario), divida(entidade(databaseId, id, nome, cnpj, fusoHorario, uf, descricaoNatureza, codigoNatureza), exercicio(ano), tipo(id, descricao, tipo, complemento, marcadores), credor(id, nome, ramal, inscricaoMunicipal, inscricaoEstadual, nomeFantasia, dataInclusao, dataInativacao, tipo), credorGarantidor(id, nome, ramal, inscricaoMunicipal, inscricaoEstadual, nomeFantasia, dataInclusao, dataInativacao, tipo), ato(id, numero, ementa, anoCriacao, dataCriacao, dataPublicacao, dataVigorar, numeroDiarioOficial, codigoSequencial, dataRevogacao, dataSancao), auditoria(dataHoraCriacao, dataHoraAlteracao), id, numero, data, valor, especificacao, anoFinal, marcadores), credor(credorFisica(id), credorJuridica(id, inscricaoEstadual, cpfResponsavel), credorReinf(id, produtorRural, contribuicaoPrevidenciariaFolha, prestadorServico, contribuicaoReceitaBruta, beneficiarioPagamento, naturezaRendimento, origemNaturezaRendimento), profissao(id, descricao), auditoria(dataHoraCriacao, dataHoraAlteracao), id, nome, ramal, inscricaoMunicipal, inscricaoEstadual, nomeFantasia, dataInclusao, dataInativacao, tipo), convenio(entidade(databaseId, id, nome, cnpj, fusoHorario, uf, descricaoNatureza, codigoNatureza), aditivo(id, aditivoId, tipoAditivo, numeroAditivo), id, convenioId, numeroConvenio, tipo, objeto), contratacao(entidade(databaseId, id, nome, cnpj, fusoHorario, uf, descricaoNatureza, codigoNatureza), alteracaoContratual(tipoAlteracao, descricaoTipoAditivo, classificacaoTipoAditivo, sequencial, tipoAlteracaoApostilamento), id, contratacaoId, numeroContratacao, anoContratacao, numeroSolicitacaoFornecimento, anoSolicitacaoFornecimento, idObra, codigoObra, anoObra, descricaoObra, idTipoObjeto, tipoObjeto, descricaoTipoObjeto, numeroContratacaoConversao, cnpjOrigem, nomeOrigem), receitaOrcamentaria(loa(id, situacao), parametroOrcamentario(id, estagioEfetivacaoRetencao, utilizaOrdemBaixa), entidade(databaseId, id, nome, cnpj, fusoHorario, uf, descricaoNatureza, codigoNatureza), organograma(id, numero, descricao, nivel), natureza(id, numero, descricao, tipo, nivel, marcadores), id, numero, metaFinanceira, tipo, marcadores), id, valor, lancada, tipoAditivo, totalDeducoes), contribuinte(id, nome, tipo, numeroDocumento), id, valor, tipoOrigem, idOrigem, anoOrigem",criterio: filtroContribuintesReceitasArrecadacoes)
           
      for(def intContArrec : dadosContribuintesReceitasArrecadacoes ){
        
        if (intContArrec.tipoOrigem != "OUTROS") {
           montaReceitasContribuintes << [
                                          idArrecadacaoContrib : intContArrec.id,
                                          valorOldArrecadacaoContrib : intContArrec.valor,
                                          valorNewArrecadacaoContrib :valorNew,
                                          RecOrcArrecadacaoContrib :intContArrec.receitaArrecadacao.receitaOrcamentaria.id,
                                          exercArrecadacaoContrib : intContArrec.receitaArrecadacao.exercicio.ano,
                                          recArrecadacaoContrib : intContArrec.receitaArrecadacao.id,
                                          tipoOrigemArrecadacaoContrib :intContArrec.tipoOrigem,
                                          idOrigemArrecadacaoContrib : intContArrec.idOrigem,
                                          anoOrigemArrecadacaoContrib : intContArrec.anoOrigem,
                                          idContribContabil : intContArrec.contribuinte.id,
                                          nomeContrib : intContArrec.contribuinte.nome,
                                          docContrib :  intContArrec.contribuinte.numeroDocumento,
                                          receitaContabilId : intContArrec.receitaArrecadacao.arrecadacao.id,
                                          tipoContrib :  intContArrec.contribuinte.tipo
            

          ]
          
                 dadosPut = [
                 "idIntegracao": "ajuste",
                 "idGerado": [
                   "id":intContArrec.id
                 ],
                 "content": [
                              "contribuinte": [
                                "id":intContArrec.contribuinte.id
                 ],
                 "receitaArrecadacao":[
                 "id":  intContArrec.receitaArrecadacao.id
                 ],
                 "exercicio": intContArrec.receitaArrecadacao.exercicio.ano,
                 "valor": valorNew,
                 "tipoOrigem": intContArrec.tipoOrigem ,
                 "idOrigem":  intContArrec.idOrigem,
                 "anoOrigem":intContArrec.anoOrigem ? intContArrec.anoOrigem : intContArrec.receitaArrecadacao.exercicio.ano
                ]
             ]
  
  imprimir  'put : '  +  dadosPut.idGerado.id ? dadosPut.idGerado.id : 'O LOTE ' + lote + ' DE INTEGRAÇÃO CONTÁBIL NÃO POSSUI DIVERGÊNCIAS DE VALORES'
if( simulado == 'NAO' ){            
  dadosPut = JSON.escrever(dadosPut)       
          
    imprimir  'putJson : '  +  dadosPut
            servico = Http.servico(urlPut);
            servico.cabecalho('Authorization', token);
            respostaContabil = servico.PUT(dadosPut, Http.JSON);
            imprimir respostaContabil.json()
            loteparaAlteracao = respostaContabil.json()
            status = '';
            percorrer(enquanto:{status != 'EXECUTADO' && status != 'ERRO'}) {
	         esperar 5.segundo;
             servico = Http.servico(urlConsultaStatusLote + '/' + loteparaAlteracao.idLote);
             servico.cabecalho('Authorization', token);
             processamentoLote = servico.GET();
             imprimir processamentoLote.json();
             status = processamentoLote.json().status;
           }
          
     
} else{
  imprimir  'Estes são os dados que serão alterados nestes lotes  : '  +  dadosPut
}
      }
       
}
   
   
  
  

 } //consulta contribuinte

if( simulado == 'SIM' ){
for (def dadosAlterados : montaReceitasContribuintes) {
    imprimir 'Comparativo de valores : ' + dadosAlterados
    }
}
     
}     
