dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade

liquidacoesEmpenhosDados = Dados.contabilidade.v1.liquidacoesEmpenhos

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'LIQUIDACAO'",
          campoId: "id",
          campoEntidade: "entidade.id",
          campoData: "data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

arquivoDados = Arquivo.novo('liquidacoes.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true) {
  filtro ='';
  fields = "exercicio.ano, empenho.exercicio.ano, numeroCadastro.numero, data, valor, empenho.id, restoPagar";
  arquivoDados.escrever("/");
  arquivoDados.novaLinha();
  arquivoDados.escrever('Dados_Liquidacao');
  arquivoDados.novaLinha();
  arquivoDados.escrever('Ano;AnoEmpenho;Liquidacao;Data;Valor;Empenho;NroLiquidacao;Operacao');
  arquivoDados.novaLinha();
  
  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";"
    dadosExcluir += dado.exercicioEmpenho + ";"
    dadosExcluir += dado.codigo + ";"
    dadosExcluir += ";;;;D";
    arquivoDados.escrever(dadosExcluir);
  	arquivoDados.novaLinha();
  }
  
  dadosTransparenciaInserir.each{ k, filtroDados ->  
    
    filtro = filtroDados + " and estadoCadastro.prontoOuEmConversao = true and restoPagar = false"; // VERIFICAR SE IRÁ FICAR OU NÃO "and restoPagar = false"
       
    liquidacoesEmpenhos = liquidacoesEmpenhosDados.busca(criterio: filtro, campos: fields);
    percorrer(liquidacoesEmpenhos){item ->
        arquivoDados.escrever(item.exercicio.ano + ";");                 //Ano
        arquivoDados.escrever(item.empenho.exercicio.ano + ";");         //AnoEmpenho
        arquivoDados.escrever(item.id + ";");         //Liquidacao
        arquivoDados.escrever(item.data.formatar('yyyy-MM-dd') + ";");   //Data
        arquivoDados.escrever(Numeros.arredonda(item.valor, 2) + ";");   //Valor
        arquivoDados.escrever(item.empenho.id + ";"); //Empenho
        arquivoDados.escrever(item.numeroCadastro.numero + ";");         //NroLiquidacao
        arquivoDados.escrever("I");                                      //Operacao
        arquivoDados.novaLinha();
    }
  }
  Resultado.arquivo(arquivoDados);
}
retornar arquivoDados;
