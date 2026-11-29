dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade

/*
* DADOS LIQUIDAÇÃO
*/
pagamentosDados = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
fonteRetencaoLiquidacao = Dados.contabilidade.v1.retencoes.liquidacoes;
pagamentosRetencaoDados = Dados.contabilidade.v1.retencoes.pagamentos;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'PAGAMENTO'",
          campoId: "pagamento.id",
          campoEntidade: "entidade.id",
          campoData: "pagamento.data"
         ];
paramsLiquidacao = [dataPrimeiroEnvio: dataPrimeiroEnvio,
                    dhUltimoEnvio: dhUltimoEnvio,
                    idEntidade: entidade,
                    tipoDocumento: "'RETENCAO_LIQUIDACAO'",
                    campoId: "id",
                    campoEntidade: "liquidacao.entidade.id",
                    campoData: "liquidacao.data"
                   ];
paramsPagamentoRetencoes = [dataPrimeiroEnvio: dataPrimeiroEnvio,
                            dhUltimoEnvio: dhUltimoEnvio,
                            idEntidade: entidade,
                            tipoDocumento: "'RETENCAO_PAGAMENTO'",
                            campoId: "id",
                            campoEntidade: "pagamento.entidade.id",
                            campoData: "pagamento.data"
                           ];

retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;
retornoLiquidacao = Scripts.ctb.transparencia.fly.dados.transparencia.executar(paramsLiquidacao).valor;
retornoPagamentoRetencoes = Scripts.ctb.transparencia.fly.dados.transparencia.executar(paramsPagamentoRetencoes).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

dadosTransparenciaInserirLiquidacao = retornoLiquidacao.inserir;
dadosTransparenciaExcluirLiquidacao = retornoLiquidacao.excluir;
existeDadosLiquidacao = retornoLiquidacao.existeDados;

dadosTransparenciaInserirPagtoRet = retornoPagamentoRetencoes.inserir;
dadosTransparenciaExcluirPagtoRet = retornoPagamentoRetencoes.excluir;
existeDadosPagtoRet = retornoPagamentoRetencoes.existeDados;


arquivo = Arquivo.novo('pagamento.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true || existeDadosLiquidacao == true) {
  
  arquivo.escrever("/");
  arquivo.novaLinha();
  arquivo.escrever('Dados_Pagamento');
  arquivo.novaLinha();
  arquivo.escrever('Ano;AnoEmpenho;Pagamento;Data;Valor;Empenho;Liquidacao;NroPagamento;Operacao');
  arquivo.novaLinha();
  
  dadosTransparenciaExcluir.each{ k, dado ->
    dadosExcluir = dado.exercicio + ";";
    dadosExcluir += dado.exercicioEmpenho + ";";
    dadosExcluir += dado.codigo + ";";
    dadosExcluir += ";;;;;D";
    arquivo.escrever(dadosExcluir);
    arquivo.novaLinha();
  }
  
  dadosExcluir = "";
  dadosTransparenciaExcluirLiquidacao.each{ k, dado ->
    dadosExcluir =  dado.exercicio + ";";
    dadosExcluir += dado.exercicioEmpenho + ";";
    dadosExcluir += dado.codigo + ";";
    dadosExcluir += ";;;;;D";
    arquivo.escrever(dadosExcluir);
    arquivo.novaLinha();
  }
  
  dadosExcluir = "";
  dadosTransparenciaExcluirPagtoRet.each{ k, dado ->
    dadosExcluir = dado.exercicio + ";";
    dadosExcluir += dado.exercicioEmpenho + ";";
    dadosExcluir += dado.codigo + ";";
    dadosExcluir += ";;;;;D";
    arquivo.escrever(dadosExcluir);
    arquivo.novaLinha();
  }
  
  //------------------------------------------------------------
  // TODO: Inserir dados de exclusão de pagamento para a chave antiga, com base nas retenções que serão inseridas
  listaExclusao = [];
  // DADOS DE RETENÇÃO DE LIQUIDAÇÃO
  dadosExcluir = "";
  dadosTransparenciaInserirLiquidacao.each{ k, filtroDados ->
    filtro = filtroDados + " and liquidacao.estadoCadastro.prontoOuEmConversao = true and liquidacao.restoPagar = false";
    fields = "retencaoVinculo.id, liquidacao.exercicio.ano, liquidacao.empenho.exercicio.ano";
    fonteRetencaoLiquidacao.busca(criterio: filtro, campos: fields).each { retencao ->
      dadosExcluir = retencao.liquidacao.exercicio.ano + ";";                //  Ano
      dadosExcluir += retencao.liquidacao.empenho.exercicio.ano + ";";        //  AnoEmpenho
      dadosExcluir += retencao.retencaoVinculo.id + ";"; //  Pagamento
      dadosExcluir += ";;;;;D";
      listaExclusao << dadosExcluir;
    }
  }
  
  // DADOS DE RETENÇÃO DE PAGAMENTOS
  dadosExcluir = "";
  fields = "retencaoVinculo.retencaoExercicio.exercicio.ano, pagamento.empenho.exercicio.ano, id";
  dadosTransparenciaInserirPagtoRet.each{ k, filtroDados ->  
    filtro = filtroDados + " and pagamento.restoPagar = false";
    pagamentoRetencoes = pagamentosRetencaoDados.busca(criterio: filtro, campos: fields);
    percorrer(pagamentoRetencoes){item ->
      dadosExcluir = item.retencaoVinculo.retencaoExercicio.exercicio.ano + ";";         // Ano
      dadosExcluir += item.pagamento.empenho.exercicio.ano + ";";                         // AnoEmpenho
      dadosExcluir += item.pagamento.numeroCadastro.numero + ";";          // Pagamento
      dadosExcluir += ";;;;;D";
      listaExclusao << dadosExcluir;
    }
  }
  
  listaExclusao = listaExclusao.unique();
  
  percorrer(listaExclusao){ itemExclusao ->
    arquivo.escrever(itemExclusao);
    arquivo.novaLinha();
  }
  //------------------------------------------------------------
  
  fields = "pagamento.id, pagamento.exercicio.ano, pagamento.empenho.exercicio.ano, pagamento.numeroCadastro.numero, pagamento.data, pagamento.baixa.valor,"
  fields = fields + "pagamento.empenho.id,liquidacao.id, pagamento.restoPagar";
  
  dadosTransparenciaInserir.each{ k, filtroDados ->
    filtro = filtroDados + " and pagamento.estadoCadastro.prontoOuEmConversao = true and pagamento.restoPagar = false";
    
    empenhos = pagamentosDados.busca(criterio: filtro, campos: fields);
    percorrer(empenhos){item ->
      arquivo.escrever(item.pagamento.exercicio.ano + ";")  //  Ano de exercício(*) - Ano
      arquivo.escrever(item.pagamento.empenho.exercicio.ano + ";")  //  Ano do empenho(*) - AnoEmpenho
      arquivo.escrever(item.pagamento.id + ";")  //  Código da pagamento(*) - Pagamento
      arquivo.escrever(item.pagamento.data.formatar('yyyy-MM-dd') + ";")  //  Data do pagamento(*) - Data
      arquivo.escrever(item.pagamento.baixa.valor + ";")  //  Valor da pagamento(*) - Valor
      arquivo.escrever(item.pagamento.empenho.id + ";")  //  Código do empenho(*) - Empenho
      arquivo.escrever(item.liquidacao.id+";")  //  Código da liquidação - Liquidacao (Null)
      arquivo.escrever(item.pagamento.numeroCadastro.numero + ";")  //  Código da pagamento(*) - Pagamento
      arquivo.escrever('I');  //Operacao
      arquivo.novaLinha();
    }
  }
  
  dadosTransparenciaInserirLiquidacao.each{ k, filtroDados ->
    filtro = filtroDados + " and liquidacao.estadoCadastro.prontoOuEmConversao = true and liquidacao.restoPagar = false";
    fields = "retencaoVinculo(id, valor), liquidacao(id, exercicio(ano), empenho(id, exercicio(ano)), data, numeroCadastro(numero))";
    fonteRetencaoLiquidacao.busca(criterio: filtro, campos: fields).each { retencao ->
      arquivo.escrever(retencao.liquidacao.exercicio.ano + ";")                //  Ano
      arquivo.escrever(retencao.liquidacao.empenho.exercicio.ano + ";")        //  AnoEmpenho
      arquivo.escrever(retencao.retencaoVinculo.id + "" + retencao.liquidacao.numeroCadastro.numero + ";") //  Pagamento
      arquivo.escrever(retencao.liquidacao.data.formatar('yyyy-MM-dd') + ";")  //  Data
      arquivo.escrever(retencao.retencaoVinculo.valor + ";")                   //  Valor
      arquivo.escrever(retencao.liquidacao.empenho.id + ";")                   //  Empenho
      arquivo.escrever(retencao.liquidacao.id + ";")                           //  Liquidacao
      arquivo.escrever(retencao.retencaoVinculo.id + "" + retencao.liquidacao.numeroCadastro.numero + ";")        //  NroPagamento
      arquivo.escrever('I');                                                   //  Operacao
      arquivo.novaLinha();
    }
  }
  
  //   DADOS DE RETENÇÃO DE PAGAMENTOS
  fields = "retencaoVinculo.retencaoExercicio.exercicio.ano, pagamento.empenho.exercicio.ano,pagamento.empenho.id, pagamento.id, "+
    "pagamento.data, retencaoVinculo.valor, id, pagamento.numeroCadastro.numero";
  dadosTransparenciaInserirPagtoRet.each{ k, filtroDados ->
    filtro = filtroDados + " and pagamento.restoPagar = false";
    pagamentoRetencoes = pagamentosRetencaoDados.busca(criterio: filtro, campos: fields);
    listIdPagamentos = pagamentoRetencoes.collect{ it.pagamento.id }.unique()?:[]
    mapVinculo = [:];
    if(!listIdPagamentos.isEmpty()){
      for(ids in listIdPagamentos.collate(100)){
        criterio = "entidade.id = $entidade and pagamento.data >= $dataPrimeiroEnvio and pagamento.estadoCadastro.prontoOuEmConversao = true and pagamento.id in (${ids.join(',')})"
        dadosPagamentoLiquidacao = pagamentosDados.busca(criterio: criterio, campos: "pagamento.id, liquidacao.id")
        for(pag in dadosPagamentoLiquidacao){
          chave = [ idPagamento: pag.pagamento.id ]
          if(!mapVinculo[chave]){
            mapVinculo[chave] = [ idLiquidacao: pag.liquidacao.id ]
          }
        }
      }
    }
    
    percorrer(pagamentoRetencoes){item ->
      idLiquidacao = mapVinculo.findAll{ it.key.idPagamento == item.pagamento.id }.collect{ it.value.idLiquidacao }?:""
      arquivo.escrever(item.retencaoVinculo.retencaoExercicio.exercicio.ano + ";");         // Ano
      arquivo.escrever(item.pagamento.empenho.exercicio.ano + ";");                         // AnoEmpenho
      arquivo.escrever(item.id + "" + item.pagamento.numeroCadastro.numero + ";");          // Pagamento
      arquivo.escrever(item.pagamento.data.formatar('yyyy-MM-dd') + ";");                   // Data
      arquivo.escrever(item.retencaoVinculo.valor + ";");                                   // Valor
      arquivo.escrever(item.pagamento.empenho.id + ";")                                     // Empenho
      arquivo.escrever(idLiquidacao.join(",") + ";")                                                  // Liquidacao
      arquivo.escrever(item.id + "" + item.pagamento.numeroCadastro.numero + ";")           // NroPagamento
      arquivo.escrever(";"); 
      arquivo.escrever('I');                                                                // Operacao
      arquivo.novaLinha();
    }
  }
  
  Resultado.arquivo(arquivo);
}

retornar arquivo;