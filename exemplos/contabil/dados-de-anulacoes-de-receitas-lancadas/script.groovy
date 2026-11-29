dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio;
entidade = "" + parametros.idEntidade;
receitasLancadasDados = Dados.contabilidade.v1.anulacoes.lancamentosReceitas;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'ANULACAO_LANCAMENTO_RECEITA'",
          campoId: "id",
          campoEntidade: "anulacao.entidade.id",
          campoData: "anulacao.data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

escreveReceitaLancada = Arquivo.novo("anl_receitas_lancadas.txt", 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true) {
  escreveReceitaLancada.escrever("/");
  escreveReceitaLancada.novaLinha();
  escreveReceitaLancada.escrever("dados_anl_receitas_lancadas");
  escreveReceitaLancada.novaLinha();
  escreveReceitaLancada.escrever("Ano;AnlRecLanc;RecLanc;Data;Valor;Motivo;TipoAnulacao;Operacao");
  escreveReceitaLancada.novaLinha();

  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";"
    dadosExcluir += dado.codigo + ";"
    dadosExcluir += ";;;;;D";
  	escreveReceitaLancada.escrever(dadosExcluir);
    escreveReceitaLancada.novaLinha();
  }
  
  fields = "anulacao.exercicio.ano,anulacao.id,lancamentoReceita.id,lancamentoReceita.receita.natureza.numero,"+
    "anulacao.data,anulacao.valor,anulacao.motivo,anulacao.entidade.id,lancamentoReceita.valor,lancamentoReceita.exercicio.ano"; 
  
  dadosTransparenciaInserir.each{ k, filtroDados ->  
    percorrer(receitasLancadasDados.busca(campos:fields,criterio:filtroDados)){  
      tipo = "";
      se(item.lancamentoReceita.valor == item.anulacao.valor){
        tipo = "T"
      }senao{
        tipo = "P"
      }
      conteudoArquivo = item.lancamentoReceita.exercicio.ano+";"; 
      conteudoArquivo = conteudoArquivo + item.anulacao.id +";";  
      conteudoArquivo = conteudoArquivo + item.lancamentoReceita.id+ ";"; 
      conteudoArquivo = conteudoArquivo + item.anulacao.data.formatar('yyyy-MM-dd')  + ";" ; 
      conteudoArquivo = conteudoArquivo + item.anulacao.valor + ";";
      conteudoArquivo = conteudoArquivo + Caracteres.esquerda(item.anulacao.motivo.substituir('\n', ' ').substituir(';', ''),50) + ";";    
      conteudoArquivo = conteudoArquivo + tipo + ";";
      conteudoArquivo = conteudoArquivo + "I";
      escreveReceitaLancada.escrever(conteudoArquivo);
      escreveReceitaLancada.novaLinha();
      conteudoArquivo = ""
    }
  }
  Resultado.arquivo(escreveReceitaLancada);
}
retornar escreveReceitaLancada;