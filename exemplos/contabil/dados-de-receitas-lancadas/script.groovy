dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio; // "2017-01-01"
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio; // "2017-01-01T01:00:00"
entidade = "" + parametros.idEntidade; // 8521
receitasLancadasDados = Dados.contabilidade.v1.lancamentosReceitas;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'LANCAMENTO_RECEITA'",
          campoId: "id",
          campoEntidade: "entidade.id",
          campoData: "data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

escreveReceitaLancada = Arquivo.novo("receitas_lancadas.txt", 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true) {
  escreveReceitaLancada.escrever("/");
  escreveReceitaLancada.novaLinha();
  escreveReceitaLancada.escrever("dados_receitas_lancadas");
  escreveReceitaLancada.novaLinha();
  escreveReceitaLancada.escrever("Ano;RecLanc;Rubrica;Data;Valor;Historico;Operacao");
  escreveReceitaLancada.novaLinha();
  
  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";"
    dadosExcluir += dado.codigo + ";"
    dadosExcluir += ";;;;D";
  	escreveReceitaLancada.escrever(dadosExcluir);
    escreveReceitaLancada.novaLinha();
  }
  
  criterios = "";
  fields = "exercicio.ano,id,receita.natureza.numero,data,valor,descricao,entidade.id"; 
  dadosTransparenciaInserir.each{ k, filtroDados ->  
    filtro = filtroDados + " and estadoCadastro.estado = 'PRONTO'" ;
    percorrer(receitasLancadasDados.busca(campos:fields,criterio:filtro)){  
      conteudoArquivo = item.exercicio.ano +";"; 
      conteudoArquivo = conteudoArquivo + item.id +";";  
      conteudoArquivo = conteudoArquivo + "4"+item.receita.natureza.numero+ ";"; 
      conteudoArquivo = conteudoArquivo + item.data.formatar('yyyy-MM-dd')  + ";" ; 
      conteudoArquivo = conteudoArquivo + item.valor + ";";
      conteudoArquivo = conteudoArquivo + Caracteres.esquerda(item.descricao.substituir('\n', ' ').substituir(';', ''),50) + ";";
      conteudoArquivo = conteudoArquivo + "I";
      escreveReceitaLancada.escrever(conteudoArquivo);
      escreveReceitaLancada.novaLinha();
    }
  }
  Resultado.arquivo(escreveReceitaLancada);
}
retornar escreveReceitaLancada;
