dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade

anlPagtosDados = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
fonteRetencaoAnlLiquidacao = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'ANULACAO_PAGAMENTO'",
          campoId: "id",
          campoEntidade: "anulacao.entidade.id",
          campoData: "anulacao.data"
         ];
paramsAnlLiquidacao = [dataPrimeiroEnvio: dataPrimeiroEnvio,
                       dhUltimoEnvio: dhUltimoEnvio,
                       idEntidade: entidade,
                       tipoDocumento: "'ANULACAO_RETENCAO_LIQUIDACAO'",
                       campoId: "id",
                       campoEntidade: "anulacao.entidade.id",
                       campoData: "anulacao.data"
                      ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;
retornoAnlLiquidacao = Scripts.ctb.transparencia.fly.dados.transparencia.executar(paramsAnlLiquidacao).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

dadosTransparenciaInserirAnlLiquidacao = retornoAnlLiquidacao.inserir;
dadosTransparenciaExcluirAnlLiquidacao = retornoAnlLiquidacao.excluir;
existeDadosAnlLiquidacao = retornoAnlLiquidacao.existeDados;

arquivoDados = Arquivo.novo('anulacao_restos.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true || existeDadosAnlLiquidacao == true) {
  arquivoDados.escrever("/");
  arquivoDados.novaLinha();
  arquivoDados.escrever('Dados_Anulacao_Restos');
  arquivoDados.novaLinha();
  arquivoDados.escrever('Ano;AnoEmpenho;Anula;Resto;Tipo;Data;Valor;Motivo;NroAnlPagamentoResto;Operacao');
  arquivoDados.novaLinha();

  dadosTransparenciaExcluir.each{ k, dado ->  
    se (dado.exercicioEmpenho < dado.exercicio) {
      dadosExcluir = dado.exercicio + ";";
      dadosExcluir += dado.exercicioEmpenho + ";";
      dadosExcluir += dado.codigo + ";";
      dadosExcluir += ";;;;;;D";
   	  arquivoDados.escrever(dadosExcluir);
      arquivoDados.novaLinha();
    }
  }
  
  dadosTransparenciaExcluirAnlLiquidacao.each{ k, dado -> 
    dadosExcluir = dado.exercicio + ";";
    dadosExcluir += dado.exercicioEmpenho + ";";
    dadosExcluir += dado.codigo + ";";
    dadosExcluir += ";;;;;;D";
    arquivoDados.escrever(dadosExcluir);
    arquivoDados.novaLinha();
  }
  
  fields = "restoPagar, numeroCadastro.numero, id, pagamento.id, "+
    "anulacao.exercicio.ano, pagamento.empenho.exercicio.ano, anulacao.data, "+
    "anulacao.valor, anulacao.motivo";

  dadosTransparenciaInserir.each{ k, filtroDados ->  
    filtro = filtroDados + " and pagamento.estadoCadastro.prontoOuEmConversao = true and restoPagar = true";
    anulacoesPagtos = anlPagtosDados.busca(criterio: filtro, campos: fields);
    percorrer(anulacoesPagtos){item ->
      arquivoDados.escrever(item.anulacao.exercicio.ano + ";"); // Ano
      arquivoDados.escrever(item.pagamento.empenho.exercicio.ano + ";"); // AnoEmpenho
      arquivoDados.escrever(item.id + ";"); // Anula
      arquivoDados.escrever(item.pagamento.id + ";"); // Resto
      arquivoDados.escrever("P;"); // Tipo
      arquivoDados.escrever(item.anulacao.data.formatar('yyyy-MM-dd') + ";"); // Data
      arquivoDados.escrever(item.anulacao.valor + ";");// Valor
      motivo = Caracteres.substituir(Caracteres.substituir(Caracteres.substituir(Caracteres.substituir(item.anulacao.motivo, '\n', ' '), ',', ''), '|', ''), ';', '');
      motivo = Caracteres.esquerda(motivo,150);
      arquivoDados.escrever(motivo + ";");// Motivo
      arquivoDados.escrever(item.numeroCadastro.numero + ";");// NroAnlPagamentoResto
      arquivoDados.escrever("I"); // Operacao
      arquivoDados.novaLinha();
    }
  }
  
  dadosTransparenciaInserirAnlLiquidacao.each{ k, filtroDados ->  
    fields = "retencaoVinculo(id, valor, vinculoOrigem.id), "
              .concat("anulacao(id, estadoCadastro.prontoOuEmConversao, restoPagar, cancelamentoResto, numeroCadastro.numero, liquidacao(id, empenho.exercicio.ano), anulacao(data, exercicio.ano, motivo))");
    
    fonteRetencaoAnlLiquidacao.busca(criterio: filtroDados, campos: fields).each { retencaoAnl ->
      se (String.valueOf(retencaoAnl.anulacao.estadoCadastro).expressao(~/true/).encontrouPadrao() && retencaoAnl.anulacao.restoPagar && !retencaoAnl.anulacao.cancelamentoResto) {
        motivo = retencaoAnl.anulacao.anulacao.motivo;
        motivo = Caracteres.substituir(motivo, '\n', ' ');
        motivo = Caracteres.substituir(motivo, ',', '');
        motivo = Caracteres.substituir(motivo, '|', '');
        motivo = Caracteres.substituir(motivo, ';', '');
        motivo = Caracteres.esquerda(motivo,150);
        
        arquivoDados.escrever(retencaoAnl.anulacao.anulacao.exercicio.ano + ";");               // Ano
        arquivoDados.escrever(retencaoAnl.anulacao.liquidacao.empenho.exercicio.ano + ";");     // AnoEmpenho
        arquivoDados.escrever(retencaoAnl.retencaoVinculo.id + ";");                            // Anula
        arquivoDados.escrever(retencaoAnl.retencaoVinculo.vinculoOrigem.id + ";");              // Resto
        arquivoDados.escrever("P;");                                                            // Tipo
        arquivoDados.escrever(retencaoAnl.anulacao.anulacao.data.formatar('yyyy-MM-dd') + ";"); // Data
        arquivoDados.escrever(retencaoAnl.retencaoVinculo.valor + ";");                         // Valor
        arquivoDados.escrever(motivo + ";");                                                    // Motivo
        arquivoDados.escrever(retencaoAnl.anulacao.numeroCadastro.numero + ";");                // NroAnlPagamentoResto
        arquivoDados.escrever("I");                                                             // Operacao
        arquivoDados.novaLinha();
      }
    }
  }
  Resultado.arquivo(arquivoDados);
}
retornar arquivoDados;