dataPrimeiroEnvio = "" + parametros.dataPrimeiroEnvio
entidade = "" + parametros.idEntidade
dhUltimoEnvio = "" + parametros.dataHoraControleEnvio
contasFonteDados = Dados.contabilidade.v1.contaContabil

filtroConfiguracaoPlanoContas = "";
identificaParametro = Dados.contabilidade.v1.parametroEscrituracao.busca(criterio: "entidade.id ="+ entidade, campos: "configuracao.id");
percorrer(identificaParametro){item2 ->
  se (filtroConfiguracaoPlanoContas.tamanho != 0){
    filtroConfiguracaoPlanoContas += ",";
  }
  filtroConfiguracaoPlanoContas += item2.configuracao.id;
}

if(filtroConfiguracaoPlanoContas == ""){
  suspender ("\n[ERRO] Para a correta geração dos dados ao Transparência Fly, é necessário que a entidade possua Plano de contas ativo (Em uso).")
}

filtroConfiguracaoPlanoContas = " configuracao.id in ("+filtroConfiguracaoPlanoContas+")";
//imprimir 'filtroConfiguracaoPlanoContas: '+filtroConfiguracaoPlanoContas;

params = [dataPrimeiroEnvio: dataPrimeiroEnvio,
          dhUltimoEnvio: dhUltimoEnvio,
          idEntidade: entidade,
          tipoDocumento: "'CONTA_CONTABIL'",
          campoId: "id",
          campoEntidade: "",
          campoData: ""
         ];
// retorno = Scripts.ctb.transparencia.fly.dados.transparencia.executar(params).valor;
retorno = Scripts.ctb.transparencia.fly.dados.transparencia.v2.executar(params).valor;

dadosTransparenciaInserir = retorno.inserir;
dadosTransparenciaExcluir = retorno.excluir;
existeDados = retorno.existeDados;

arquivoContas = Arquivo.novo('cadastrocontas.txt', 'txt', [encoding: 'iso-8859-1' ]);
se (existeDados == true) {

  arquivoContas.escrever("/");
  arquivoContas.novaLinha();
  arquivoContas.escrever('dados_contas');
  arquivoContas.novaLinha();
  arquivoContas.escrever('Conta;Descricao;Mascara;Grau;TipoConta;ExercicioInicial;ExercicioFinal;'
                            +'PlanoContas;SistemaContabil;Natureza;SuperavitFinan;Operacao'); // DataControle
  arquivoContas.novaLinha();

  dadosTransparenciaExcluir.each{ k, dado ->
    dadosExcluir = dado.codigo + ";"
    dadosExcluir += ";;;;;;;;;;D"

    arquivoContas.escrever(dadosExcluir);
    arquivoContas.novaLinha();
  }

  fields = "id,descricao,mascara,nivel,tipo,dataVigenciaInicial,dataVigenciaFinal,configuracao.id";

  dadosTransparenciaInserir.each{ k, filtroDados ->
    filtro = filtroDados;
    se (filtroDados.tamanho != 0){
      filtro+= " and ";
    }
    filtro += filtroConfiguracaoPlanoContas;
    //imprimir 'filtro: '+filtro;

    cadastroContas = contasFonteDados.busca(criterio: filtro, campos: fields);
    percorrer(cadastroContas) { item ->
     arquivoContas.escrever((item.id+1000000) + ";"); //Conta
     arquivoContas.escrever(Caracteres.esquerda(item.descricao.substituir("|"," ").substituir("´´","").substituir("º","").substituir(";",",").substituir("\n","").substituir("–","-").substituir("“","'").substituir("”","'").substituir("\r","").substituir("’","'").substituir("...",".").substituir("..","."),255) + ";");
     arquivoContas.escrever(item.mascara + ";"); //Mascara
     arquivoContas.escrever(item.nivel + ";"); //Grau
     se (item.tipo == "ANALITICO") {
        arquivoContas.escrever("A" + ";");
        } senao {
        arquivoContas.escrever("S" + ";");
        }
      arquivoContas.escrever(Datas.ano(item.dataVigenciaInicial) + ";"); //ExercicioInicial
      dataFinal = item.dataVigenciaFinal;
      se (dataFinal.format("yyyy-MM-dd") != "1800-01-01") {
        arquivoContas.escrever(dataFinal.format("yyyy") + ";")
      } senao {
        arquivoContas.escrever(";")
      }
      arquivoContas.escrever(item.configuracao.id + ";"); //PlanoContas
      se (Caracteres.esquerda(item.mascara,1) == "1") {arquivoContas.escrever("P" + ";")}
      se (Caracteres.esquerda(item.mascara,1) == "2") {arquivoContas.escrever("P" + ";")}
      se (Caracteres.esquerda(item.mascara,1) == "3") {arquivoContas.escrever("P" + ";")}
      se (Caracteres.esquerda(item.mascara,1) == "4") {arquivoContas.escrever("P" + ";")}
      se (Caracteres.esquerda(item.mascara,1) == "5") {arquivoContas.escrever("O" + ";")}
      se (Caracteres.esquerda(item.mascara,1) == "6") {arquivoContas.escrever("O" + ";")}
      se (Caracteres.esquerda(item.mascara,1) == "7") {arquivoContas.escrever("C" + ";")}
      se (Caracteres.esquerda(item.mascara,1) == "8") {arquivoContas.escrever("C" + ";")}
      arquivoContas.escrever("3;"); //Natureza
      arquivoContas.escrever("N;"); //SuperavitFinan
      arquivoContas.escrever("I"); //Operacao
      arquivoContas.novaLinha();
    }
  }
  Resultado.arquivo(arquivoContas);
}
retornar arquivoContas; 