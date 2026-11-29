dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade

retencoesDados = Dados.contabilidade.v1.retencoes.liquidacoes;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'RETENCAO_LIQUIDACAO'",
          campoId: "id",
          campoEntidade: "liquidacao.entidade.id",
          campoData: "liquidacao.data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

arquivo = Arquivo.novo('dados_retencao_liq_ant.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true) {
  arquivo.escrever("/");
  arquivo.novaLinha();
  arquivo.escrever('Dados_Retencoes_Liquidacoes_Ant');
  arquivo.novaLinha();
  arquivo.escrever('Ano;AnoEmpenho;LiquidacaoAnt;CodDesc;TipoDesc;Descricao;Valor;Operacao');
  
  arquivo.novaLinha();
  
  dadosTransparenciaExcluir.each{ k, dado ->  
    se (dado.exercicioEmpenho < dado.exercicio){
      dadosExcluir = dado.exercicio + ";"
      dadosExcluir += dado.exercicioEmpenho + ";"
      dadosExcluir += dado.idLiquidacao + ";"
      dadosExcluir += dado.codigo + ";"
      dadosExcluir += ";;;D";
      arquivo.escrever(dadosExcluir);
      arquivo.novaLinha();
    }
  }

  fields = "retencaoVinculo.retencaoExercicio.exercicio.ano, liquidacao.empenho.exercicio.ano, "+
    "retencaoVinculo.valor, liquidacao.id, id, retencaoVinculo.retencaoExercicio.retencao.tipo, "+
    "retencaoVinculo.retencaoExercicio.retencao.descricao, liquidacao.restoPagar, liquidacao.estadoCadastro.prontoOuEmConversao";
  
  dadosTransparenciaInserir.each{ k, filtroDados ->  
    filtro = filtroDados+" and liquidacao.estadoCadastro.prontoOuEmConversao = true and liquidacao.restoPagar = true";
    retencoes = retencoesDados.busca(criterio: filtro, campos: fields);
    //imprimir filtro;
    percorrer(retencoes){item ->
      arquivo.escrever(item.retencaoVinculo.retencaoExercicio.exercicio.ano + ";"); //Ano
      arquivo.escrever(item.liquidacao.empenho.exercicio.ano + ";"); //AnoEmpenho
      arquivo.escrever(item.liquidacao.id + ";"); //LiquidacaoAnt
      arquivo.escrever(item.id + ";"); //CodDesc
      tipoRet = ''
      se (Caracteres.esquerda(item.retencaoVinculo.retencaoExercicio.retencao.tipo,1) == 'O'){
        tipoRet = 'R'
      }senao{
        tipoRet = 'C'
      }
      arquivo.escrever(tipoRet + ";"); //TipoDesc
      descricao = Caracteres.substituir(Caracteres.substituir(Caracteres.substituir(""+item.retencaoVinculo.retencaoExercicio.retencao.descricao, ',', ''), '|', ''), ';', '')
      descricao = Caracteres.esquerda(descricao,100);
      arquivo.escrever(descricao + ";"); //Descricao
      arquivo.escrever(item.retencaoVinculo.valor + ";"); //Valor
      arquivo.escrever('I'); //Operacao
      arquivo.novaLinha();
    }
  }
  Resultado.arquivo(arquivo);
}
retornar arquivo;
