dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio 
entidade = "" + parametros.idEntidade

anlEmpenhosDados = Dados.contabilidade.v1.anulacoes.empenhos;
params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'ANULACAO_EMPENHO'",
          campoId: "id",
          campoEntidade: "anulacao.entidade.id",
          campoData: "anulacao.data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

arquivoDados = Arquivo.novo('canc_restos.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true) {
  arquivoDados.escrever("/");
  arquivoDados.novaLinha();
  arquivoDados.escrever('Dados_Canc_Restos');
  arquivoDados.novaLinha();
  arquivoDados.escrever('Ano;AnoEmpenho;Codigo;TipoResto;EmpenhoAnt;OrdemAnt;Parc;Tipo;Data;Valor;Motivo;NroRestoCancel;Operacao');
  arquivoDados.novaLinha();


  dadosTransparenciaExcluir.each{ k, dado ->  
    se (dado.exercicioEmpenho < dado.exercicio){
      dadosExcluir = dado.exercicio + ";";
      dadosExcluir += dado.exercicioEmpenho + ";";
      dadosExcluir += dado.codigo + ";";
      dadosExcluir += ";;;;;;;;;D";
      arquivoDados.escrever(dadosExcluir);  
      arquivoDados.novaLinha();
    }
  }

  fields = "cancelamentoResto, anulacao.exercicio.ano, id, numeroCadastro.numero, "+
    "empenho.id, empenho.exercicio.ano, anulacao.data, "+
    "anulacao.valor, anulacao.motivo";

  dadosTransparenciaInserir.each{ k, filtroDados ->  
    filtro = filtroDados + " and estadoCadastro.prontoOuEmConversao = true and cancelamentoResto = true";
    anulacoesEmpenho = anlEmpenhosDados.busca(criterio: filtro, campos: fields);
    
    percorrer(anulacoesEmpenho){item ->
      se (item.empenho.exercicio.ano == item.anulacao.exercicio.ano){
        continuar();
      }
      arquivoDados.escrever(item.anulacao.exercicio.ano + ";"); //Ano
      arquivoDados.escrever(item.empenho.exercicio.ano + ";"); //AnoEmpenho
      arquivoDados.escrever(item.id + ";"); //Codigo
      arquivoDados.escrever("N;"); //TipoResto
      arquivoDados.escrever(item.empenho.id + ";"); //EmpenhoAnt
      arquivoDados.escrever(";"); //OrdemAnt
      arquivoDados.escrever(";"); //Parc
      arquivoDados.escrever("P;"); //Tipo
      arquivoDados.escrever(item.anulacao.data.formatar('yyyy-MM-dd') + ";"); //Data
      arquivoDados.escrever(item.anulacao.valor + ";"); //Valor
      motivo = Caracteres.substituir(Caracteres.substituir(Caracteres.substituir(Caracteres.substituir(item.anulacao.motivo.replaceAll(/[\r\n]+/, " "), ',', ''), '|', ''), ';', ''), '–', '')
      motivo = Caracteres.esquerda(motivo,150);
      arquivoDados.escrever(motivo + ";"); //Motivo
      arquivoDados.escrever(item.numeroCadastro.numero + ";"); //NroRestoCancel
      arquivoDados.escrever("I"); //Operacao
      arquivoDados.novaLinha();
    }
  }
  Resultado.arquivo(arquivoDados);
}
retornar arquivoDados;
