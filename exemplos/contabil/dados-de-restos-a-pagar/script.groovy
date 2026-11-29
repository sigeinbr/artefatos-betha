dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade

pagamentosDados = Dados.contabilidade.v1.pagamentosEmpenhos;
fonteRetencaoLiquidacao = Dados.contabilidade.v1.retencoes.liquidacoes;

//@CON-55282: Alterado para que use a data do parâmetro de configurações do primeiro envio para a busca das informações

//------------------------------------------------
//Busca a configuração do transparência
//------------------------------------------------
// fieldsCfgTransparencia = "entidade.id, entidade.cnpj, entidade.nome, dataHoraUltimoEnvio, emailRetorno, chaveAcesso, cnpj, dataPrimeiroEnvioCloud"
// filtroCfgTransparencia = "entidade.id = " + entidade + ""
// dataPrimeiroEnvio = Dados.contabilidade.v1.parametroTransparencia.busca(criterio: filtroCfgTransparencia, campos: fieldsCfgTransparencia,primeiro:true)?.dataPrimeiroEnvioCloud.formatar('yyyy-MM-dd')?:ano

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'PAGAMENTO'",
          campoId: "id",
          campoEntidade: "entidade.id",
          campoData: "data"
         ];
paramsLiquidacao = [dataPrimeiroEnvio: dataPrimeiroEnvio,
                    dhUltimoEnvio: dhUltimoEnvio,
                    idEntidade: entidade,
                    tipoDocumento: "'RETENCAO_LIQUIDACAO'",
                    campoId: "id",
                    campoEntidade: "liquidacao.entidade.id",
                    campoData: "liquidacao.data"
                   ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;
retornoLiquidacao = Scripts.ctb.transparencia.fly.dados.transparencia.executar(paramsLiquidacao).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

dadosTransparenciaInserirLiquidacao = retornoLiquidacao.inserir;
dadosTransparenciaExcluirLiquidacao = retornoLiquidacao.excluir;
existeDadosLiquidacao = retornoLiquidacao.existeDados;

arquivo = Arquivo.novo('pagamento_restos.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true || existeDadosLiquidacao == true) {

  arquivo.escrever("/");
  arquivo.novaLinha();
  arquivo.escrever('Dados_Pagamento_Restos');
  arquivo.novaLinha();
  arquivo.escrever('Ano;AnoEmpenho;Resto;Tipo;EmpenhoAnt;LiquidAnt;OrdemAnt;Parc;TipoPgto;Data;Data_Vencimento;'+
                   'Data_Pagamento;Valor;ValorDesc;Processo;NroPagamentoResto;Operacao');
  arquivo.novaLinha();
  
  dadosTransparenciaExcluir.each{ k, dado ->  
    se (dado.exercicioEmpenho < dado.exercicio) {
      dadosExcluir = dado.exercicio + ";";
      dadosExcluir += dado.exercicioEmpenho + ";";
      dadosExcluir += dado.codigo + ";";
      dadosExcluir += ";;;;;;;;;;;;;D";
      arquivo.escrever(dadosExcluir);
      arquivo.novaLinha();
    }
  }
  
  dadosTransparenciaExcluirLiquidacao.each{ k, dado -> 
    dadosExcluir = dado.exercicio + ";";
    dadosExcluir += dado.exercicioEmpenho + ";";
    dadosExcluir += dado.codigo + ";";
    dadosExcluir += ";;;;;;;;;;;;;D";
  	arquivo.escrever(dadosExcluir);
    arquivo.novaLinha();
  }
  
  fields = "id, exercicio.ano, empenho.exercicio.ano, numeroCadastro.numero, data, baixa.valor,"
  fields = fields + "empenho.id, restoPagar, valorTotalRetencao, "+
    "empenho.processoAdministrativo.numeroProcesso";
  
  dadosTransparenciaInserir.each{ k, filtroDados ->  
    filtro = filtroDados + " and estadoCadastro.prontoOuEmConversao = true and restoPagar = true";
    pagamentos = pagamentosDados.busca(criterio: filtro, campos: fields);
    
    percorrer(pagamentos){item ->
      arquivo.escrever(item.exercicio.ano + ";"); //Ano
      arquivo.escrever(item.empenho.exercicio.ano + ";"); //AnoEmpenho
      arquivo.escrever(item.id + ";"); //Resto
      arquivo.escrever("N;"); //Tipo
      arquivo.escrever(item.empenho.id + ";"); //EmpenhoAnt
      arquivo.escrever(";"); //LiquidAnt
      arquivo.escrever(";"); //OrdemAnt
      arquivo.escrever(";"); //Parc
      arquivo.escrever("P;"); //TipoPgto
      arquivo.escrever(item.data.formatar('yyyy-MM-dd') + ";"); //Data
      arquivo.escrever(";"); //Data_Vencimento
      arquivo.escrever(item.data.formatar('yyyy-MM-dd') + ";"); //Data_Pagamento
      arquivo.escrever(item.baixa.valor + ";"); //Valor
      arquivo.escrever(item.valorTotalRetencao + ";"); //ValorDesc
      arquivo.escrever(item.empenho.processoAdministrativo.numeroProcesso + ";"); //Processo
      arquivo.escrever(item.numeroCadastro.numero + ";"); //NroPagamentoResto
      arquivo.escrever('I');  //Operacao
      arquivo.novaLinha();
    }
  }
  
  dadosTransparenciaInserirLiquidacao.each{ k, filtroDados ->
    filtro = filtroDados + " and liquidacao.estadoCadastro.prontoOuEmConversao = true and liquidacao.restoPagar = true";
    fields = "retencaoVinculo(id, valor), liquidacao(id, exercicio(ano), empenho(id, exercicio(ano)), data, numeroCadastro(numero))";
    
    fonteRetencaoLiquidacao.busca(criterio: filtro, campos: fields).each { retencao ->
      arquivo.escrever(retencao.liquidacao.exercicio.ano + ";");               // Ano
      arquivo.escrever(retencao.liquidacao.empenho.exercicio.ano + ";");       // AnoEmpenho
      arquivo.escrever(retencao.retencaoVinculo.id + ";");                     // Resto
      arquivo.escrever("N;");                                                  // Tipo
      arquivo.escrever(retencao.liquidacao.empenho.id + ";");                  // EmpenhoAnt
      arquivo.escrever(";");                                                   // LiquidAnt
      arquivo.escrever(";");                                                   // OrdemAnt
      arquivo.escrever(";");                                                   // Parc
      arquivo.escrever("P;");                                                  // TipoPgto
      arquivo.escrever(retencao.liquidacao.data.formatar('yyyy-MM-dd') + ";"); // Data
      arquivo.escrever(";");                                                   // Data_Vencimento
      arquivo.escrever(retencao.liquidacao.data.formatar('yyyy-MM-dd') + ";"); // Data_Pagamento
      arquivo.escrever(retencao.retencaoVinculo.valor + ";");                  // Valor
      arquivo.escrever(retencao.retencaoVinculo.valor + ";");                  // ValorDesc
      arquivo.escrever(retencao.liquidacao.empenho.processoAdministrativo.numeroProcesso + ";");   // Processo
      arquivo.escrever(retencao.liquidacao.numeroCadastro.numero + ";");       // NroPagamentoResto
      arquivo.escrever('I');                                                   // Operacao
      arquivo.novaLinha();
    }
  }
  Resultado.arquivo(arquivo);
}

retornar arquivo;
