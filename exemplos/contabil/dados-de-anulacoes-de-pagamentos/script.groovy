dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade

anlEmpenhosDados = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos;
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

arquivoDados = Arquivo.novo('anulacao_pagamentos.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true || existeDadosAnlLiquidacao == true) {
  arquivoDados.escrever("/");
  arquivoDados.novaLinha();
  arquivoDados.escrever('Dados_Anl_Ordens');
  arquivoDados.novaLinha();
  arquivoDados.escrever('Ano;AnlOrdem;Ordem;AnoEmpenho;DataAnulacao;Valor;Motivo;TipoAnulacao;'+
                        'AnulaOrdemCamara;Categoria;AnlLiquidacao;OrdemCronologica;NroAnlPagamento;Operacao');
  arquivoDados.novaLinha();

  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";";
    dadosExcluir += dado.codigo + ";";
    dadosExcluir += ";;;;;;;;;;;D";
  	arquivoDados.escrever(dadosExcluir);
    arquivoDados.novaLinha(); 
  }
  
  dadosTransparenciaExcluirAnlLiquidacao.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";";
    dadosExcluir += dado.codigo + ";";
    dadosExcluir += ";;;;;;;;;;;D";
  	arquivoDados.escrever(dadosExcluir);
    arquivoDados.novaLinha(); 
  }
  
  fields = "restoPagar, numeroCadastro.numero, id, pagamento.id, "+
    "anulacao.exercicio.ano, pagamento.empenho.exercicio.ano, anulacao.data, "+
    "anulacao.valor, anulacao.motivo";

  dadosTransparenciaInserir.each{ k, filtroDados ->  
    filtro = filtroDados + " and pagamento.estadoCadastro.prontoOuEmConversao = true and restoPagar = false";
    anulacoesLiquidacao = anlEmpenhosDados.busca(criterio: filtro, campos: fields);
    percorrer(anulacoesLiquidacao){item ->
        arquivoDados.escrever(item.anulacao.exercicio.ano + ";");
        arquivoDados.escrever(item.id + ";");
        arquivoDados.escrever(item.pagamento.id + ";");
        arquivoDados.escrever(item.pagamento.empenho.exercicio.ano + ";");
        arquivoDados.escrever(item.anulacao.data.formatar('yyyy-MM-dd') + ";"); 
        arquivoDados.escrever(item.anulacao.valor + ";");
        motivo = item.anulacao.motivo.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","")
      	.substituir("’","'").substituir("...",".").substituir("..",".").replaceAll("•", "").substituir("¿","");          
        motivo = Caracteres.esquerda(motivo,120);
        arquivoDados.escrever(motivo + ";");
        arquivoDados.escrever("P;;;;;"); // Tipo
        arquivoDados.escrever(item.numeroCadastro.numero + ";");
        arquivoDados.escrever("I");
        arquivoDados.novaLinha();
    }
  }
  
  dadosTransparenciaInserirAnlLiquidacao.each{ k, filtroDados ->  
    fields = "retencaoVinculo(id, valor, vinculoOrigem.id), "
              .concat("anulacao(id, estadoCadastro.prontoOuEmConversao, restoPagar, numeroCadastro.numero, liquidacao(id, empenho.exercicio.ano,numeroCadastro.numero), anulacao(data, exercicio.ano, motivo))");
    
    fonteRetencaoAnlLiquidacao.busca(criterio: filtroDados, campos: fields).each { retencaoAnl ->      
      se (String.valueOf(retencaoAnl.anulacao.estadoCadastro).expressao(~/true/).encontrouPadrao() && !retencaoAnl.anulacao.restoPagar) {
        motivo = retencaoAnl.anulacao.anulacao.motivo.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","")
      	.substituir("’","'").substituir("...",".").substituir("..",".").replaceAll("•", "").substituir("¿","");
        
        arquivoDados.escrever(retencaoAnl.anulacao.anulacao.exercicio.ano + ";");                // Ano
        arquivoDados.escrever(retencaoAnl.retencaoVinculo.id + ";");                             // AnlOrdem
        arquivoDados.escrever(retencaoAnl.retencaoVinculo.vinculoOrigem.id + "" + retencaoAnl.anulacao.liquidacao.numeroCadastro.numero + ";");               // Ordem
        arquivoDados.escrever(retencaoAnl.anulacao.liquidacao.empenho.exercicio.ano + ";");      // AnoEmpenho
        arquivoDados.escrever(retencaoAnl.anulacao.anulacao.data.formatar('yyyy-MM-dd') + ";");  // DataAnulacao
        arquivoDados.escrever(retencaoAnl.retencaoVinculo.valor + ";");                          // Valor
        arquivoDados.escrever(Caracteres.esquerda(motivo, 120) + ";");                           // Motivo
        arquivoDados.escrever("P;;;;;");                                                         // TipoAnulacao;AnulaOrdemCamara;Categoria;AnlLiquidacao;OrdemCronologica
        arquivoDados.escrever(retencaoAnl.anulacao.numeroCadastro.numero + ";");                 // NroAnlPagamento
        arquivoDados.escrever("I");                                                              // Operacao
        arquivoDados.novaLinha();
      }
    }
  }
  Resultado.arquivo(arquivoDados);
}
retornar arquivoDados;
