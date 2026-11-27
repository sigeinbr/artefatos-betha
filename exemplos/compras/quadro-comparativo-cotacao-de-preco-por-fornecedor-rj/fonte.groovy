/*Desenvolvido por José Vitor em 08/08/2019*/

/*Gera a definição da fonte de dados dinâmica*/
esquema = [
  numeroCotacao: Esquema.caracter,
  anoCotacao: Esquema.caracter,
  dataCotacao: Esquema.caracter,
  dataValidadeCotacao: Esquema.caracter,
  numeroItem: Esquema.caracter,
  nomeFornecedor: Esquema.caracter,
  nomeMarca: Esquema.caracter,
  quantidadeItem: Esquema.numero,
  precoUnitario: Esquema.numero,
  precoTotal: Esquema.numero,
  situacao: Esquema.caracter,
  nomeMaterial: Esquema.caracter,
  listaAssinatura: Esquema.lista(Esquema.objeto([
    nomeSolicitante: Esquema.caracter
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

/*Organiza os parâmetros recebidos;*/
pEntidadeId		= parametros.pEntidadeId.valor?:nulo;
pNrCotacao		= parametros.pNrCotacao.valor?:nulo;
pAnoCotacao		= parametros.pAnoCotacao.valor?:nulo;
pId				= parametros.pId.valor?:nulo;

imprimir "pEntidadeId: $pEntidadeId - pNrCotacao: $pNrCotacao - pAnoCotacao: $pAnoCotacao - pId: $pId";
/*Organiza mapas e variáveis*/
listaAssinatura = [];

/*Buscar dados de Assinaturas*/
fonteCotacoesXSolicitacoes = Dados.compras.v1.solicitacoes.cotacoes;
criterioCotacoesXSolicitacoes = "id.cotacao.parametroExercicio.exercicio > 1800";
/*Verifica se está sendo gerado pela tela*/
se(!pId){
  se(pEntidadeId) {
    criterioCotacoesXSolicitacoes += " and id.cotacao.entidade.id in ($pEntidadeId)";
  }
  /*Se não for pela tela busca o nome do solicitante de todas as solicitações encontradas*/
  se(pNrCotacao) {
    criterioCotacoesXSolicitacoes += " and id.cotacao.numero = $pNrCotacao";
  }
  se(pAnoCotacao) {
    criterioCotacoesXSolicitacoes += " and id.cotacao.parametroExercicio.exercicio = $pAnoCotacao";
  }
  camposCotacoesXSolicitacoes = "id(solicitacao(nomeSolicitante), cotacao.id)";
}senao{
  /*Se for pela tela busca o id da cotação para fazer nova pesquisa*/
  criterioCotacoesXSolicitacoes += " and id.solicitacao.id = $pId";
  camposCotacoesXSolicitacoes = "id.cotacao.id";
}

imprimir "criterioCotacoesXSolicitacoes: $criterioCotacoesXSolicitacoes";
dadosCotacoesXSolicitacoes = fonteCotacoesXSolicitacoes.busca(criterio: criterioCotacoesXSolicitacoes,campos: camposCotacoesXSolicitacoes)

percorrer (dadosCotacoesXSolicitacoes) { itemCotacoesXSolicitacoes ->
  /*Adiciona na lista o nome do solicitante de cada solicitação encontrada para execução apartir do f4*/
  se(!pId){
    insere = true;
    nomeSolicitante = itemCotacoesXSolicitacoes.id.solicitacao.nomeSolicitante?:"";
    percorrer(listaAssinatura){ itemAssinatura ->
      nomeLista = (""+itemAssinatura.nomeSolicitante).expressao(~/[\[\]]/).substituirPor("");
      se(nomeLista.capitaliza == nomeSolicitante.capitaliza){
        insere = false;
        parar()
      }               
    }
    se(insere == true){
      listaAssinatura << [nomeSolicitante: nomeSolicitante.capitaliza];
    } 
  }senao{
    /*Faz nova pesquisa apartir do id da cotação para encontrar todas as solicitações dessa cotação e posteriormente o nome de seu solicitante*/
    fonteSolicitacaoXCotacao = Dados.compras.v1.solicitacoes.cotacoes;
    criterioSolicitacaoXCotacao = "id.cotacao.id = $itemCotacoesXSolicitacoes.id.cotacao.id";
    camposSolicitacaoXCotacao = "id(solicitacao(nomeSolicitante))";
    dadosSolicitacaoXCotacao = fonteSolicitacaoXCotacao.busca(criterio: criterioSolicitacaoXCotacao,campos: camposSolicitacaoXCotacao)
    
    imprimir "criterioSolicitacaoXCotacao: $criterioSolicitacaoXCotacao";
    percorrer (dadosSolicitacaoXCotacao) { itemSolicitacaoXCotacao ->
      insere = true;
      nomeSolicitante = itemSolicitacaoXCotacao.id.solicitacao.nomeSolicitante?:"";
      percorrer(listaAssinatura){ itemAssinatura ->
        nomeLista = (""+itemAssinatura.nomeSolicitante).expressao(~/[\[\]]/).substituirPor("");
        se(nomeLista.capitaliza == nomeSolicitante.capitaliza){
          insere = false;
          parar()
        }                
      }
      se(insere == true){
        listaAssinatura << [nomeSolicitante: nomeSolicitante.capitaliza];
      }
    }
  }
}
imprimir "Lista Assinatura: $listaAssinatura";
/*Faz os criterios de busca*/
criteriosItens = "id.cotacaoParticipante.cotacao.parametroExercicio.exercicio > 1800";
/*Verifica se está sendo gerado pela tela*/
se(!pId){
  se(pNrCotacao) {
    criteriosItens += " and id.cotacaoParticipante.cotacao.numero = $pNrCotacao";
  }
  se(pAnoCotacao) {
    criteriosItens += " and id.cotacaoParticipante.cotacao.parametroExercicio.exercicio = $pAnoCotacao";
  }
  /*Se não for pela tela busca os campos necessários para o relatório de todas as solicitações encontradas*/
  fonteCotacoes = Dados.compras.v1.cotacoes.participantes.itens;
  camposItens = "id.cotacaoParticipante(cotacao(entidade.id, id, numero, dataCotacao, dataValidade, parametroExercicio.exercicio), fornecedor.pessoa.nome)";
  camposItens += ", id.cotacaoItem(numeroItem, quantidadeCotada, valorMedio, valorTotal, especificacaoMaterial.descricao)";
  camposItens += ", situacao, marca.descricao, valorCotado, valorTotal";
  ordenacaoItens = "id.cotacaoParticipante.fornecedor.pessoa.nome asc, id.cotacaoItem.numeroItem asc, valorCotado";
  
  imprimir "criteriosItens: $criteriosItens";  
}senao{
  fonteCotacoes = Dados.compras.v1.solicitacoes.cotacoes;
  criteriosItens = "id.solicitacao.id = $pId";
  /*Se for pela tela busca o id da cotação para fazer nova pesquisa*/
  camposItens = "id.cotacao.id";
  ordenacaoItens = "";
}

/*Percorrer dos dados retornados*/
fonteCotacoes = fonteCotacoes.busca(criterio: criteriosItens, campos: camposItens, ordenacao: ordenacaoItens)

percorrer(fonteCotacoes) { itensFonteCotacoes ->
  /*Organiza variáveis e trata resultados de cada solicitação encontrada para execução apartir do f4*/
  se(!pId){
    se(itensFonteCotacoes.id.cotacaoParticipante.cotacao.entidade.id == pEntidadeId){
      numeroCotacao = itensFonteCotacoes.id.cotacaoParticipante.cotacao.numero?:"";
      anoCotacao = itensFonteCotacoes.id.cotacaoParticipante.cotacao.parametroExercicio.exercicio?:"";
      dataCotacao = itensFonteCotacoes.id.cotacaoParticipante.cotacao.dataCotacao?:"";
      dataValidadeCotacao = itensFonteCotacoes.id.cotacaoParticipante.cotacao.dataValidade?:"";
      numeroItem = itensFonteCotacoes.id.cotacaoItem.numeroItem?:"";
      nomeFornecedor = itensFonteCotacoes.id.cotacaoParticipante.fornecedor.pessoa.nome?:"";
      nomeMarca = itensFonteCotacoes.marca.descricao?:"";
      quantidadeItem = itensFonteCotacoes.id.cotacaoItem.quantidadeCotada?:0;
      precoUnitario = itensFonteCotacoes.valorCotado?:0;
      precoTotal = itensFonteCotacoes.valorTotal?:0;
      situacao = itensFonteCotacoes.situacao?:"";
      nomeMaterial = itensFonteCotacoes.id.cotacaoItem.especificacaoMaterial.descricao?:"";
      
      dataCotacaoFormatada = dataCotacao.formatar('dd/MM/yyyy');
      dataValidadeCotacaoFormatada = dataValidadeCotacao.formatar('dd/MM/yyyy');
      
      /*Insere valores na fonte de dados dinâmica*/
      fonte.inserirLinha([
        numeroCotacao: numeroCotacao,
        anoCotacao: anoCotacao,
        dataCotacao: dataCotacaoFormatada,
        dataValidadeCotacao: dataValidadeCotacaoFormatada,
        numeroItem: numeroItem,
        nomeFornecedor: nomeFornecedor,
        nomeMarca: nomeMarca,
        quantidadeItem: quantidadeItem,
        precoUnitario: precoUnitario,
        precoTotal: precoTotal,
        situacao: precoUnitario==0&&precoTotal==0?'NÃO COTOU':situacao,
        nomeMaterial: nomeMaterial,
        listaAssinatura: listaAssinatura     
      ]);
    }
  }senao{
    /*Faz nova pesquisa apartir do id da cotação para encontrar todas as solicitações dessa cotação e posteriormente seus campos para utilização no relatório*/
    fonteCotacoesPI = Dados.compras.v1.cotacoes.participantes.itens;
    camposCotacoesPI = "id.cotacaoParticipante(cotacao(id, numero, dataCotacao, dataValidade, parametroExercicio.exercicio), fornecedor.pessoa.nome)";
    camposCotacoesPI += ", id.cotacaoItem(numeroItem, quantidadeCotada, valorMedio, valorTotal, especificacaoMaterial.descricao)";
    camposCotacoesPI += ", situacao, marca.descricao, valorCotado, valorTotal";
    criteriosCotacoesPI = "id.cotacaoParticipante.cotacao.id = $itensFonteCotacoes.id.cotacao.id";
    ordenacaoCotacoesPI = "id.cotacaoParticipante.fornecedor.pessoa.nome asc, id.cotacaoItem.numeroItem asc, valorCotado";
    
    imprimir "criteriosCotacoesPI: $criteriosCotacoesPI";
    /*Percorrer dos dados retornados*/
    fonteCotacoesPI = fonteCotacoesPI.busca(criterio: criteriosCotacoesPI, campos: camposCotacoesPI, ordenacao: ordenacaoCotacoesPI)
    
    percorrer(fonteCotacoesPI) { itensFonteCotacoesPI ->
      numeroCotacao = itensFonteCotacoesPI.id.cotacaoParticipante.cotacao.numero?:"";
      anoCotacao = itensFonteCotacoesPI.id.cotacaoParticipante.cotacao.parametroExercicio.exercicio?:"";
      dataCotacao = itensFonteCotacoesPI.id.cotacaoParticipante.cotacao.dataCotacao?:"";
      dataValidadeCotacao = itensFonteCotacoesPI.id.cotacaoParticipante.cotacao.dataValidade?:"";
      numeroItem = itensFonteCotacoesPI.id.cotacaoItem.numeroItem?:"";
      nomeFornecedor = itensFonteCotacoesPI.id.cotacaoParticipante.fornecedor.pessoa.nome?:"";
      nomeMarca = itensFonteCotacoesPI.marca.descricao?:"";
      quantidadeItem = itensFonteCotacoesPI.id.cotacaoItem.quantidadeCotada?:0;
      precoUnitario = itensFonteCotacoesPI.valorCotado?:0;
      precoTotal = itensFonteCotacoesPI.valorTotal?:0;
      situacao = itensFonteCotacoesPI.situacao?:"";
      nomeMaterial = itensFonteCotacoesPI.id.cotacaoItem.especificacaoMaterial.descricao?:"";
      
      dataCotacaoFormatada = dataCotacao.formatar('dd/MM/yyyy');
      dataValidadeCotacaoFormatada = dataValidadeCotacao.formatar('dd/MM/yyyy');
      
      /*Insere valores na fonte de dados dinâmica*/
      fonte.inserirLinha([
        numeroCotacao: numeroCotacao,
        anoCotacao: anoCotacao,
        dataCotacao: dataCotacaoFormatada,
        dataValidadeCotacao: dataValidadeCotacaoFormatada,
        numeroItem: numeroItem,
        nomeFornecedor: nomeFornecedor,
        nomeMarca: nomeMarca,
        quantidadeItem: quantidadeItem,
        precoUnitario: precoUnitario,
        precoTotal: precoTotal,
        situacao: precoUnitario==0&&precoTotal==0?'NÃO COTOU':situacao,
        nomeMaterial: nomeMaterial,
        listaAssinatura: listaAssinatura     
      ]);
    }
  }
}

retornar fonte;