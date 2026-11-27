/*Desenvolvido por José Vitor em 28/08/2019*/

/*Gera a definição da fonte de dados dinâmica*/
esquema = [
  numeroCotacao: Esquema.caracter,
  anoCotacao: Esquema.caracter,
  dataCotacao: Esquema.caracter,
  formaPagamento: Esquema.caracter,
  prazoEntrega: Esquema.caracter,
  objetoCotacao: Esquema.caracter,
  observacao: Esquema.caracter,
  dataValidadeCotacao: Esquema.caracter,
  numeroItem: Esquema.caracter,
  unidadeItem: Esquema.caracter,
  quantidadeItem: Esquema.numero,
  nomeMaterial: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

/*Organiza os parâmetros recebidos;*/
pEntidadeId		= parametros.pEntidadeId.valor?:nulo;
pNrCotacao		= parametros.pNrCotacao.valor?:nulo;
pAnoCotacao		= parametros.pAnoCotacao.valor?:nulo;
pId				= parametros.pId.valor?:nulo;

imprimir "pEntidadeId: $pEntidadeId - pNrCotacao: $pNrCotacao - pAnoCotacao: $pAnoCotacao - pId: $pId";
/*Organiza mapas e variáveis*/

/*Faz os criterios de busca*/
criteriosItens = "cotacao.parametroExercicio.exercicio > 1800";
/*Verifica se está sendo gerado pela tela*/
se(!pId){
  se(pEntidadeId) {
    criteriosItens += " and entidade.id in ($pEntidadeId)";
  }
  se(pNrCotacao) {
    criteriosItens += " and cotacao.numero = $pNrCotacao";
  }
  se(pAnoCotacao) {
    criteriosItens += " and cotacao.parametroExercicio.exercicio = $pAnoCotacao";
  }
  /*Se não for pela tela busca os campos necessários para o relatório de todas as solicitações encontradas*/
  fonteCotacoes = Dados.compras.v1.cotacoes.itens;
  camposItens = "cotacao(id, numero, dataCotacao, dataValidade, parametroExercicio.exercicio, formaPagamento.descricao, prazoEntrega.descricao, objeto, observacoes), numeroItem, quantidadeCotada, especificacaoMaterial.descricao, material.unidadeMedida.simbolo";
  ordenacaoItens = "numeroItem asc";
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
    numeroCotacao = itensFonteCotacoes.cotacao.numero?:"";
    anoCotacao = itensFonteCotacoes.cotacao.parametroExercicio.exercicio?:"";
    dataCotacao = itensFonteCotacoes.cotacao.dataCotacao?:"";
    dataValidadeCotacao = itensFonteCotacoes.cotacao.dataValidade?:"";
    formaPagamento = itensFonteCotacoes.cotacao.formaPagamento.descricao?:"";
    prazoEntrega = itensFonteCotacoes.cotacao.prazoEntrega.descricao?:"";
    objetoCotacao = itensFonteCotacoes.cotacao.objeto?:"";
    observacao = itensFonteCotacoes.cotacao.observacoes?:"";
    numeroItem = itensFonteCotacoes.numeroItem?:"";
    quantidadeItem = itensFonteCotacoes.quantidadeCotada?:0;
    unidadeItem = itensFonteCotacoes.material.unidadeMedida.simbolo?:"";
    nomeMaterial = itensFonteCotacoes.especificacaoMaterial.descricao?:"";
    
    dataCotacaoFormatada = dataCotacao.formatar('dd/MM/yyyy');
    dataValidadeCotacaoFormatada = dataValidadeCotacao.formatar('dd/MM/yyyy');
    
    /*Insere valores na fonte de dados dinâmica*/
    fonte.inserirLinha([
      numeroCotacao: numeroCotacao,
      anoCotacao: anoCotacao,
      dataCotacao: dataCotacaoFormatada,
      formaPagamento: formaPagamento,
      prazoEntrega: prazoEntrega,
      objetoCotacao: objetoCotacao,
      observacao: observacao,
      dataValidadeCotacao: dataValidadeCotacaoFormatada,
      numeroItem: numeroItem,
      unidadeItem: unidadeItem,
      quantidadeItem: quantidadeItem,
      nomeMaterial: nomeMaterial    
    ]);
  }senao{
    /*Faz nova pesquisa apartir do id da cotação para encontrar todas as solicitações dessa cotação e posteriormente seus campos para utilização no relatório*/
    fonteCotacoesPI = Dados.compras.v1.cotacoes.itens;
    camposCotacoesPI = "cotacao(id, numero, dataCotacao, dataValidade, parametroExercicio.exercicio), quantidadeCotada, numeroItem, especificacaoMaterial.descricao, material.unidadeMedida.simbolo";
    criteriosCotacoesPI = "cotacao.id = $itensFonteCotacoes.id.cotacao.id";
    ordenacaoCotacoesPI = "numeroItem asc";
    
    /*Percorrer dos dados retornados*/
    fonteCotacoesPI = fonteCotacoesPI.busca(criterio: criteriosCotacoesPI, campos: camposCotacoesPI, ordenacao: ordenacaoCotacoesPI)
    
    percorrer(fonteCotacoesPI) { itensFonteCotacoesPI ->
      numeroCotacao = itensFonteCotacoesPI.cotacao.numero?:"";
      anoCotacao = itensFonteCotacoesPI.cotacao.parametroExercicio.exercicio?:"";
      dataCotacao = itensFonteCotacoesPI.cotacao.dataCotacao?:"";
      dataValidadeCotacao = itensFonteCotacoesPI.cotacao.dataValidade?:"";
      formaPagamento = itensFonteCotacoesPI.cotacao.formaPagamento.descricao?:"";
      prazoEntrega = itensFonteCotacoesPI.cotacao.prazoEntrega.descricao?:"";
      objetoCotacao = itensFonteCotacoesPI.cotacao.objeto?:"";
      observacao = itensFonteCotacoesPI.cotacao.observacoes?:"";
      numeroItem = itensFonteCotacoesPI.numeroItem?:"";
      unidadeItem = itensFonteCotacoesPI.material.unidadeMedida.simbolo?:"";
      quantidadeItem = itensFonteCotacoesPI.quantidadeCotada?:0;
      nomeMaterial = itensFonteCotacoesPI.especificacaoMaterial.descricao?:"";
      
      dataCotacaoFormatada = dataCotacao.formatar('dd/MM/yyyy');
      dataValidadeCotacaoFormatada = dataValidadeCotacao.formatar('dd/MM/yyyy');
      
      /*Insere valores na fonte de dados dinâmica*/
      fonte.inserirLinha([
        numeroCotacao: numeroCotacao,
        anoCotacao: anoCotacao,
        dataCotacao: dataCotacaoFormatada,
        formaPagamento: formaPagamento,
        prazoEntrega: prazoEntrega,
        objetoCotacao: objetoCotacao,
        observacao: observacao,
        dataValidadeCotacao: dataValidadeCotacaoFormatada,
        numeroItem: numeroItem,
        unidadeItem: unidadeItem,
        quantidadeItem: quantidadeItem,
        nomeMaterial: nomeMaterial   
      ]);
    }
  }
}

retornar fonte;







