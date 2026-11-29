//2018-02-01T23:59:59
/***********************
Parâmetros de Geração
************************/
dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio;
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio;
entidade = "" + parametros.idEntidade;


params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'RECEITA_ARRECADACAO_ORCAMENTARIA'",
          campoId: "receitaArrecadacao.id",
          campoEntidade: "receitaArrecadacao.entidade.id",
          campoData: "receitaArrecadacao.arrecadacao.data"
         ];
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;
dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

dadosTransparencia = Dados.contabilidade.v1.dadoTransparencia;

idReceitaArrecadacao = "";
totalDeducoes = 0;
itensInserir = "";
dadosInserir = "";

arquivoReceitaArrecadacao = Arquivo.novo("dados_arrecadacoes_diario.txt", 'txt', [encoding: 'iso-8859-1' ]); // criando o arquivo
se (existeDados == true) {
  
  arquivoReceitaArrecadacao.escrever("/");
  arquivoReceitaArrecadacao.novaLinha();
  arquivoReceitaArrecadacao.escrever("dados_arrecadacoes_diario");
  arquivoReceitaArrecadacao.novaLinha();
  arquivoReceitaArrecadacao.escrever("ano;lote;data;arrecadacao;vlr;rubrica;historico;convenio;contrato;Classificacao;Recurso;operacao");
  arquivoReceitaArrecadacao.novaLinha();
  
  dadosTransparenciaExcluir.each{ k, dado ->  
    dadosExcluir = dado.exercicio + ";;;"
    dadosExcluir += dado.codigo + ";"
    dadosExcluir += ";;;;;;;D"
    arquivoReceitaArrecadacao.escrever(dadosExcluir);  
    arquivoReceitaArrecadacao.novaLinha();
  }

  camposReceitaArrecadacao = "exercicio.ano,receitaArrecadacao.convenio.numeroConvenio,receitaArrecadacao.contratacao.id,receitaArrecadacao.convenio.id,receitaArrecadacao.contratacao.numeroContratacao,recurso.numero,recurso.descricao,"; 
  camposReceitaArrecadacao += "receitaArrecadacao.id,receitaArrecadacao.valor,receitaArrecadacao.receitaOrcamentaria.natureza.numero,receitaArrecadacao.arrecadacao.situacao,receitaArrecadacao.receitaOrcamentaria.natureza.marcadores,"; 
  camposReceitaArrecadacao += "receitaArrecadacao.arrecadacao.numeroDocumento,receitaArrecadacao.arrecadacao.data,receitaArrecadacao.arrecadacao.valor,receitaArrecadacao.divida.id,receitaArrecadacao.divida.numero,receitaArrecadacao.totalDeducoes,receitaArrecadacao.arrecadacao.estadoCadastro.prontoOuEmConversao"; 
  
  identificadorReceitaArrecadacao = "";
  tamanhoConv = "";
  tamanhoCont = "";
  tamanhoDiv  = "";
  escreverArrecadacaoDia = "";
  receitasArrecadacoesOrcamentarias = Dados.contabilidade.v1.recursos.receitas.arrecadacoes;

  dadosTransparenciaInserir.each{ k, filtroDados ->  
    //imprimir "filtroDados: $filtroDados"
    filtroReceitaArrecadacao = filtroDados + " and receitaArrecadacao.arrecadacao.situacao != 'EM_ELABORACAO'"; // montagem do filtro
    // o código da arrecadação é o lote do desktop, como no cloud nós temos as receitas de arrecadações que seriam o mesmo que as arrecadações de um lote.
    
    percorrer(receitasArrecadacoesOrcamentarias.busca(campos:camposReceitaArrecadacao,criterio:filtroReceitaArrecadacao)){ itemReceita ->
      //imprimir "itemReceita: $itemReceita"
      if(itemReceita.receitaArrecadacao.arrecadacao.estadoCadastro.prontoOuEmConversao != true){continuar()};
      
      idReceitaArrecadacao = itemReceita.receitaArrecadacao.id;      
      totalDeducoes = itemReceita.receitaArrecadacao.totalDeducoes
      // colocando tipo para o identificador
      tamanhoCont = ""+  itemReceita.receitaArrecadacao.contratacao.id;
      tamanhoConv = ""+ itemReceita.receitaArrecadacao.convenio.id;
      tamanhoDiv = ""+ itemReceita.receitaArrecadacao.divida.id;
      
      se(tamanhoCont.tamanho > 1){
        identificadorReceitaArrecadacao = "CONT";
      }
      se(tamanhoConv.tamanho > 1){
        identificadorReceitaArrecadacao = "CONV";
      }
      se(tamanhoDiv.tamanho > 1){
        identificadorReceitaArrecadacao = "DIV";
      } 
      marcador = itemReceita.receitaArrecadacao.receitaOrcamentaria.natureza.marcadores
      if (marcador.expressao(~/COVID-19/).encontrouPadrao() == true){
        classificacao = "COVID"
      }else{
        classificacao = ""
      }  
      
      escreverArrecadacaoDia  = itemReceita.exercicio.ano +";"; // ano
      escreverArrecadacaoDia += ";"; // lote, 
      escreverArrecadacaoDia += itemReceita.receitaArrecadacao.arrecadacao.data.formatar("yyyy-MM-dd") + ";" ; // data da arrecadacao
      escreverArrecadacaoDia += itemReceita.receitaArrecadacao.id +";";// arrecadacao (receita arrecadacao)
      escreverArrecadacaoDia += Numeros.arredonda((itemReceita.receitaArrecadacao.valor-totalDeducoes),2) + ";" ; // valor
      escreverArrecadacaoDia += "4"+itemReceita.receitaArrecadacao.receitaOrcamentaria.natureza.numero +";" ; // rubrica
      escreverArrecadacaoDia += ";" ; // historico
      // número do convenio
      se(identificadorReceitaArrecadacao == "CONV"){
        escreverArrecadacaoDia += Caracteres.esquerda(itemReceita.receitaArrecadacao.convenio.numeroConvenio,16) +";"; // numero do convenio
      }senao{
        escreverArrecadacaoDia += ";"; // numero do convenio
      }
      // número do contrato
      se(identificadorReceitaArrecadacao == "DIV"){
        escreverArrecadacaoDia += itemReceita.receitaArrecadacao.divida.id + ";"; // numero do contrato de divida
      }senao{
        escreverArrecadacaoDia += ";"; // numero do contrato
      }
      escreverArrecadacaoDia += classificacao + ";"; // classificacao
      escreverArrecadacaoDia += itemReceita.recurso.numero.take(19) + ";"; // Recurso
      escreverArrecadacaoDia += "I"; // operacao do registro
      
      arquivoReceitaArrecadacao.escrever(escreverArrecadacaoDia);
      arquivoReceitaArrecadacao.novaLinha();
      //imprimir escreverArrecadacaoDia;
      escreverArrecadacaoDia = "";
      identificadorReceitaArrecadacao = "";
      totalDeducoes = 0;
    }
  }
  
  Resultado.arquivo(arquivoReceitaArrecadacao);
}
retornar arquivoReceitaArrecadacao;