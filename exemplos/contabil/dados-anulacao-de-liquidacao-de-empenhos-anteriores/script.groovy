dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade

anlEmpenhosDados = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'ANULACAO_LIQUIDACAO'",
          campoId: "id",
          campoEntidade: "anulacao.entidade.id",
          campoData: "anulacao.data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

arquivoDados = Arquivo.novo('anulacao_liquidacoes_ant.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true) {
  
  arquivoDados.escrever("/");
  arquivoDados.novaLinha();
  arquivoDados.escrever('Dados_Anulacao_Liquidacoes_Ant');
  arquivoDados.novaLinha();
  arquivoDados.escrever('Ano;AnoEmpenho;LiquidacaoAnt;AnlLiquidacaoAnt;Valor;Data;Motivo;NroAnlLiquidacaoAnterior;Operacao');
  arquivoDados.novaLinha();

  dadosTransparenciaExcluir.each{ k, dado ->  
    se (dado.exercicioEmpenho < dado.exercicio){
      dadosExcluir = dado.exercicio + ";";
      dadosExcluir += dado.exercicioEmpenho + ";;";
      dadosExcluir += dado.codigo + ";";
      dadosExcluir += ";;;;D";
      arquivoDados.escrever(dadosExcluir);  
      arquivoDados.novaLinha();
    }
  }
  
  fields = "cancelamentoResto, liquidacao.empenho.exercicio.ano, liquidacao.id, liquidacao.exercicio.ano, "+
    	   "numeroCadastro.numero,  id, anulacao.exercicio.ano, anulacao.data, "+
    	   "anulacao.valor, anulacao.motivo, restoPagar";
  
  dadosTransparenciaInserir.each{ k, filtroDados ->  
    filtro = filtroDados+ " and estadoCadastro.prontoOuEmConversao = true and cancelamentoResto = false and restoPagar = true";
    anulacoesLiquidacao = anlEmpenhosDados.busca(criterio: filtro, campos: fields);
    percorrer(anulacoesLiquidacao){item ->
      se (item.liquidacao.empenho.exercicio.ano == item.liquidacao.exercicio.ano){
        continuar();
      }
      arquivoDados.escrever(item.anulacao.exercicio.ano + ";"); //Ano
      arquivoDados.escrever(item.liquidacao.empenho.exercicio.ano + ";"); //AnoEmpenho
      arquivoDados.escrever(item.liquidacao.id + ";"); //LiquidacaoAnt
      arquivoDados.escrever(item.id + ";"); //AnlLiquidacaoAnt
      arquivoDados.escrever(item.anulacao.valor + ";"); //Valor
      arquivoDados.escrever(item.anulacao.data.formatar('yyyy-MM-dd') + ";"); //Data
      motivo = Caracteres.substituir(Caracteres.substituir(Caracteres.substituir(Caracteres.substituir(item.anulacao.motivo, '\n', ' '), ',', ''), '|', ''), ';', '')
      motivo = Caracteres.esquerda(motivo,100);
      arquivoDados.escrever(motivo + ";"); //Motivo
      arquivoDados.escrever(item.numeroCadastro.numero + ";"); //NroAnlLiquidacaoAnterior
      arquivoDados.escrever("I"); //Operacao
      arquivoDados.novaLinha();
    }
  }
  Resultado.arquivo(arquivoDados);
}
retornar arquivoDados;
