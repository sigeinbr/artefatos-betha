/*Desenvolvido por José Vitor em 07/08/2019*/
/* Atualizado por Gabriel Teixeira em 04/02/2022 - DEV-108*/
/* Atualizado por Gabriel Teixeira em 28/06/2022 - DEV-344*/

/*Gera a definição da fonte de dados dinâmica*/
esquema = [
  numeroCotacao: Esquema.caracter,
  anoCotacao: Esquema.caracter,
  dataCotacao: Esquema.caracter,
  dataValidadeCotacao: Esquema.caracter,
  numeroItem: Esquema.numero,
  nomeFornecedor: Esquema.caracter,
  nomeMarca: Esquema.caracter,
  quantidadeItem: Esquema.numero,
  precoUnitario: Esquema.numero,
  precoTotal: Esquema.numero,
  situacao: Esquema.caracter,
  nomeMaterial: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  grupoPrecoMedioUn: Esquema.numero,
  grupoPrecoMedioTotal: Esquema.numero,
  grupoMelhorPrecoUn: Esquema.numero,
  grupoMelhorPrecoTotal: Esquema.numero,
  totalPrecoMedio: Esquema.numero,
  percentual: Esquema.numero,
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
opcaoImpressao  = parametros.opcaoImpressao.selecionado.valor
p_itensZerados  = parametros.p_itensZerados.selecionado.valor

/*Organiza mapas e variáveis*/
listaAssinatura = [];
mapaCotacoes = [:];

mapaResumo = [:];
listaCotacoes = [];
totalPrecoMedio = 0;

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
  camposCotacoesXSolicitacoes = "id(solicitacao(nomeSolicitante))";
}senao{
  /*Se for pela tela busca o id da cotação para fazer nova pesquisa*/
  criterioCotacoesXSolicitacoes += " and id.solicitacao.id = $pId";
  camposCotacoesXSolicitacoes = "id.cotacao.id";
}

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
/*Verifica se está sendo gerado pela tela*/
criteriosItens = "id.cotacaoParticipante.cotacao.parametroExercicio.exercicio > 1800";
se(!pId){
  se(pEntidadeId) {
    criteriosItens += " and entidade.id in ($pEntidadeId)";
  }
  se(pNrCotacao) {
    criteriosItens += " and id.cotacaoParticipante.cotacao.numero = $pNrCotacao";
  }
  se(pAnoCotacao) {
    criteriosItens += " and id.cotacaoParticipante.cotacao.parametroExercicio.exercicio = $pAnoCotacao";
  }
  /*Se não for pela tela busca os campos necessários para o relatório de todas as solicitações encontradas*/
  fonteCotacoes = Dados.compras.v1.cotacoes.participantes.itens;
  camposItens = "id(cotacaoParticipante(cotacao(id, numero, dataCotacao, dataValidade, parametroExercicio(exercicio)), fornecedor(pessoa(nome))), cotacaoItem(numeroItem, quantidadeCotada, valorMedio, valorMelhor, especificacaoMaterial(descricao, unidadeMedida(simbolo)), material(descricaoCompleta))), situacao, marca(descricao), valorCotado, valorTotal";
  ordenacaoItens = "id.cotacaoItem.numeroItem asc, valorCotado";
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
  
  // DEFINE O VALOR DE nomeMaterial COM BASE NO QUE O USUÁRIO PASSOU NO PARÂMETRO DE OPÇÃO DE IMPRESSÃO
  
  nomeMaterial = ''
  se(opcaoImpressao == 'DESCRICAO'){
    nomeMaterial = itensFonteCotacoes.id.cotacaoItem.material.descricaoCompleta?:""
  }senao{
    nomeMaterial = itensFonteCotacoes.id.cotacaoItem.especificacaoMaterial.descricao?:""
  }
  
  //imprimir nomeMaterial
  
  /*Organiza variáveis e trata resultados de cada solicitação encontrada para execução apartir do f4*/
  se(!pId){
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
    //nomeMaterial = itensFonteCotacoes.id.cotacaoItem.especificacaoMaterial.descricao?:"";
    unidadeMedida = itensFonteCotacoes.id.cotacaoItem.especificacaoMaterial.unidadeMedida.simbolo?:"";
    
    dataCotacaoFormatada = dataCotacao.formatar('dd/MM/yyyy');
    dataValidadeCotacaoFormatada = dataValidadeCotacao.formatar('dd/MM/yyyy');
    
    //Não vir itens zerados a pedido do cliente, ticket 33354
    se(p_itensZerados == "NAO"){
      se(precoTotal == 0){
        continuar() 
      }
    }
    
    /*Insere valores na fonte de dados dinâmica*/
    listaCotacoes << [
      numeroCotacao: numeroCotacao,
      anoCotacao: anoCotacao,
      dataCotacao: dataCotacaoFormatada,
      dataValidadeCotacao: dataValidadeCotacaoFormatada,
      numeroItem: numeroItem,
      nomeFornecedor: itensFonteCotacoes.id.cotacaoParticipante.fornecedor.pessoa.nome?:"",
      nomeMarca: nomeMarca,
      quantidadeItem: quantidadeItem,
      precoUnitario: precoUnitario,
      precoTotal: precoTotal,
      situacao: situacao,
      nomeMaterial: nomeMaterial,
      unidadeMedida: unidadeMedida,
      listaAssinatura: listaAssinatura     
    ];
    imprimir listaCotacoes
    se(precoTotal!=0){
      se(!mapaResumo[[item:numeroItem]]){
        mapaResumo[[item:numeroItem]] = [
          precoUnitario: precoUnitario,
          precoTotal: precoTotal,
          qtdCotados: 1,
          melhorPrecoUnitario: precoUnitario,
          melhorPrecoTotal: precoTotal
        ];
      }senao{
        mapaResumo[[item:numeroItem]].precoUnitario += precoUnitario;
        mapaResumo[[item:numeroItem]].precoTotal += precoTotal;
        mapaResumo[[item:numeroItem]].qtdCotados += 1;
        
        if(situacao == "VENCEU"){
          mapaResumo[[item:numeroItem]] << [melhorPrecoUnitario: precoUnitario]
          mapaResumo[[item:numeroItem]] << [melhorPrecoTotal: precoTotal]
        }
      }
    }
  }senao{
    /*Faz nova pesquisa apartir do id da cotação para encontrar todas as solicitações dessa cotação e posteriormente seus campos para utilização no relatório*/
    fonteCotacoesPI = Dados.compras.v1.cotacoes.participantes.itens;
    camposCotacoesPI = "id.cotacaoParticipante(cotacao(id, numero, dataCotacao, dataValidade, parametroExercicio.exercicio), fornecedor.pessoa.nome)";
    camposCotacoesPI += ", id.cotacaoItem(numeroItem, quantidadeCotada, valorMedio, valorTotal, especificacaoMaterial(descricao, unidadeMedida.simbolo))";
    camposCotacoesPI += ", situacao, marca.descricao, valorCotado, valorTotal";
    criteriosCotacoesPI = "id.cotacaoParticipante.cotacao.id = $itensFonteCotacoes.id.cotacao.id";
    ordenacaoCotacoesPI = "id.cotacaoItem.numeroItem asc, valorCotado";
    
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
      //nomeMaterial = itensFonteCotacoesPI.id.cotacaoItem.especificacaoMaterial.descricao?:"";
      unidadeMedida = itensFonteCotacoesPI.id.cotacaoItem.especificacaoMaterial.unidadeMedida.simbolo?:"";
      
      dataCotacaoFormatada = dataCotacao.formatar('dd/MM/yyyy');
      dataValidadeCotacaoFormatada = dataValidadeCotacao.formatar('dd/MM/yyyy');
      
      /*Insere valores na fonte de dados dinâmica*/
      listaCotacoes << [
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
        situacao: situacao,
        nomeMaterial: nomeMaterial,
        unidadeMedida: unidadeMedida,
        listaAssinatura: listaAssinatura     
      ];
      
      se(precoTotal!=0){
        se(!mapaResumo[[item:numeroItem]]){
          mapaResumo[[item:numeroItem]] = [
            precoUnitario: precoUnitario,
            precoTotal: precoTotal,
            qtdCotados: 1,
            melhorPrecoUnitario: precoUnitario,
            melhorPrecoTotal: precoTotal
          ];
        }senao{
          mapaResumo[[item:numeroItem]].precoUnitario += precoUnitario;
          mapaResumo[[item:numeroItem]].precoTotal += precoTotal;
          mapaResumo[[item:numeroItem]].qtdCotados += 1;
          
          if(situacao == "VENCEU"){
            mapaResumo[[item:numeroItem]] << [melhorPrecoUnitario: precoUnitario]
            mapaResumo[[item:numeroItem]] << [melhorPrecoTotal: precoTotal]
          }
        }
      }
    }
  }
}

percorrer(listaCotacoes){ cot->
  
  // Calcular o percentual da variação do preço cotado em relação ao preço médio.
  precoUnitario =  cot.precoUnitario;
  grupoPrecoMedioUn =  mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].precoUnitario/mapaResumo[[item:cot.numeroItem]].qtdCotados:0;
  
  precoUnitario = precoUnitario?:1
  
  percentual = Numeros.arredonda(((grupoPrecoMedioUn - precoUnitario) / precoUnitario) * 100, 2);  // Ou percentual = ((grupoPrecoMedioUn / precoUnitario) -1) * 100 ;
  
  registro = [
    numeroCotacao: cot.numeroCotacao,
    anoCotacao: cot.anoCotacao,
    dataCotacao: cot.dataCotacao,
    dataValidadeCotacao: cot.dataValidadeCotacao,
    numeroItem: cot.numeroItem,
    nomeFornecedor: cot.nomeFornecedor,
    nomeMarca: cot.nomeMarca,
    quantidadeItem: cot.quantidadeItem,
    precoUnitario: cot.precoUnitario,
    precoTotal: cot.precoTotal,
    situacao: mapaResumo[[item:cot.numeroItem]]?cot.situacao:'NÃO COTOU',
    nomeMaterial: cot.nomeMaterial,
    unidadeMedida: cot.unidadeMedida,
    grupoPrecoMedioUn: (mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].precoUnitario/mapaResumo[[item:cot.numeroItem]].qtdCotados:0),
    grupoPrecoMedioTotal: (mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].precoUnitario/mapaResumo[[item:cot.numeroItem]].qtdCotados:0) * cot.quantidadeItem,
    grupoMelhorPrecoUn: mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].melhorPrecoUnitario:0.00,
    grupoMelhorPrecoTotal: mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].melhorPrecoTotal:0.00,
    totalPrecoMedio: totalPrecoMedio,
    percentual: percentual, 
    listaAssinatura: cot.listaAssinatura
    ]
  
  imprimir registro
  
  fonte.inserirLinha(registro);
}

retornar fonte;