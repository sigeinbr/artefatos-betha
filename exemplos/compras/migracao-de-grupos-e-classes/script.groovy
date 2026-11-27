/* 
Instruções:
- Utilizar arquivo txt(encoding UTF8)
- Delimitadores ||
*/

/* Parâmetros */
p_arquivo = parametros.arquivo.valor;
p_tipo = parametros.tipo.selecionado.valor;
p_metodo = parametros.metodo.selecionado.valor;
p_authorization = 'Bearer ' + parametros.authorization.valor; //900e24b9-7f87-45b3-96fd-a309fcc73d1b PM BREJETUBA OFICIAL

/* Variáveis */
arquivoTxt = Arquivo.ler(p_arquivo, 'txt');
mapaRetorno = [:];
mapaGrupos = [:];
mapaIdsGrupos = [:];
url = "https://compras.betha.cloud/compras-services/api/grupos";

//Busca os grupos para evitar dados repetidos e cadastrar as classes
dadosGrupos = Dados.compras.v1.grupos.busca(campos: "descricao, id");
imprimir "Grupos ->";
percorrer(dadosGrupos){ g->
  imprimir g;
  mapaGrupos[[descricao: g.descricao]] = [id: g.id];
  mapaIdsGrupos[[numero: g.descricao.esquerda(1)]] = [id: g.id];//Retorna apenas o número da grupo para inserção das classes
}
se(p_metodo=='DELETE'&& p_tipo=='GRUPOS'){
  mapaGrupos.each{ k, v ->
    //Faz o envio da solicitação de exclusão
    imprimir "Deletando -> $k.descricao";
    requisicao = Http.servico(url+"/"+v.id);
    requisicao = requisicao.cabecalho('Authorization', p_authorization);
    resposta = requisicao.DELETE();
    resposta.imprimir();
    imprimir "";
  }
}
se(p_tipo=='CLASSES'){
  //Faz a busca dos dados na fonte para evitar dados repetidos e obter o id do grupo
  imprimir "Classes ->";
  mapaClasses = [:];
  fonteClasses = Dados.compras.v1.classes;
  dadosClasses = fonteClasses.busca(campos: "descricao, especificacao, grupos(id, descricao)")
  percorrer (dadosClasses) { classe ->
    mapaClasses[[descricao: classe.descricao]] = [
      especificacao: classe.especificacao,
      grupoDescricao: classe.grupos.descricao
    ];
  }
}
se(p_metodo=='INSERT'){
  //Se o tipo de inserção for dos grupos
  se(p_tipo=='GRUPOS'){
    /* Faz a leitura do arquivo */
    percorrer(enquanto: { arquivoTxt.contemProximaLinha() }) {
      linha = arquivoTxt.lerLinha().expressao(~/\|/).dividir();
      descricaoArquivo = '"'+linha[0]+'-'+Caracteres.direita(linha[2], linha[2].tamanho -1);
      se(mapaGrupos[[descricao: descricaoArquivo]]){
        imprimir descricaoArquivo + " já cadastrado";
        continuar();
      }
      dados = [id: linha[0], descricao: descricaoArquivo];
      imprimir "Inserção -> $dados";
      //Faz o envio do arquivo
      /*
      requisicao = Http.servico(url);
      requisicao = requisicao.cabecalho('Authorization', p_authorization);
      resposta = requisicao.POST(dados, Http.JSON);
      resposta.imprimir();
      imprimir "";
      json = resposta.json();//.conteudo
      mapaRetorno[[descricao: linha[2]]] = [id: linha[0], idGerado: json.idGerado];
		*/
    }
  }senao{
    se(p_tipo=='CLASSES'){
      /* Faz a leitura do arquivo */
      percorrer(enquanto: { arquivoTxt.contemProximaLinha() }) {
        linha = arquivoTxt.lerLinha().expressao(~/\|/).dividir();
        grupoId = mapaIdsGrupos[[numero: linha[0]]];
        se(mapaClasses[[descricao: linha[4]]]){
          imprimir linha[4] + " já cadastrado";
          continuar();
        }
        dados = [
          id: linha[2],
          grupo: [id: grupoId],
          descricao: linha[4],
          especificacao: linha[6]
        ];
        imprimir "Inserção -> $dados";
        //Faz o envio do arquivo
        /*
      requisicao = Http.servico("$url/$grupoId/classes");
      requisicao = requisicao.cabecalho('Authorization', p_authorization);
      resposta = requisicao.POST(dados, Http.JSON);
      resposta.imprimir();
      imprimir "";
      mapaRetorno[[]] = [];
	*/
      }
    }
  }
}