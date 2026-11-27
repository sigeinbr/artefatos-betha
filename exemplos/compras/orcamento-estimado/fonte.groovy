/*Desenvolvido por José Vitor em 07/08/2019*/
/* Atualizado por Gabriel Teixeira em 04/02/2022 - DEV-108*/
/* Atualizado por Gabriel Teixeira em 28/06/2022 - DEV-344*/

/*Gera a definição da fonte de dados dinâmica*/
esquema = [
  numeroCotacao: Esquema.caracter,
  anoCotacao: Esquema.caracter,
  dataCotacao: Esquema.caracter,
  dataValidadeCotacao: Esquema.caracter,
  numeroItem: Esquema.inteiro,
  lote: Esquema.caracter,
  nomeFornecedor: Esquema.caracter,
  nomeMarca: Esquema.caracter,
  quantidadeItem: Esquema.numero,
  precoUnitario: Esquema.numero,
  precoMediano: Esquema.numero,
  totalMediano: Esquema.numero,
  precoTotal: Esquema.numero,
  situacao: Esquema.caracter,
  nomeMaterial: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  codigoMaterial: Esquema.caracter,
  grupoPrecoMedioUn: Esquema.numero,
  grupoPrecoMedioTotal: Esquema.numero,
  grupoMelhorPrecoUn: Esquema.numero,
  grupoMelhorPrecoTotal: Esquema.numero,
  totalPrecoMedio: Esquema.numero,
  percentual: Esquema.numero,
  listaAssinatura: Esquema.lista(Esquema.objeto([
    nomeSolicitante: Esquema.caracter
  ])),
  solicitacoes: Esquema.lista(Esquema.objeto([
    numSolicitacao: Esquema.caracter,
    entidade: Esquema.caracter
  ])),
  tipoPreco: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

/*Organiza os parâmetros recebidos;*/
pEntidadeId		= parametros.pEntidadeId.valor?:nulo;
pNrCotacao		= parametros.pNrCotacao.valor?:nulo;
pAnoCotacao		= parametros.pAnoCotacao.valor?:nulo;
pId				= parametros.pId.valor?:nulo;
opcaoImpressao  = parametros.opcaoImpressao.selecionado.valor

/*Organiza mapas e variáveis*/
listaAssinatura = [];
mapaCotacoes = [:];
solicitacoes = [];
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
  camposCotacoesXSolicitacoes = "id(solicitacao(entidade(nome, sigla, id), codSolicitacao, nomeSolicitante, parametroExercicio(exercicio)), cotacao(id))";
}senao{
  /*Se for pela tela busca o id da cotação para fazer nova pesquisa*/
  criterioCotacoesXSolicitacoes += " and id.solicitacao.id = $pId";
  camposCotacoesXSolicitacoes = "id(solicitacao(entidade(nome, sigla, id), codSolicitacao, nomeSolicitante, parametroExercicio(exercicio)), cotacao(id))";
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
  solicitacoes << [
    entidade: itemCotacoesXSolicitacoes.id.solicitacao.entidade.nome+" - "+itemCotacoesXSolicitacoes.id.solicitacao.entidade.sigla,
    numSolicitacao:  itemCotacoesXSolicitacoes.id.solicitacao.codSolicitacao +" / "+ itemCotacoesXSolicitacoes.id.solicitacao.parametroExercicio.exercicio
  ]; 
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
  camposItens = "id(cotacaoParticipante(cotacao(id, numero, dataCotacao, dataValidade,tipoPreco, parametroExercicio(exercicio))), cotacaoItem(valorMediano, numeroItem, quantidadeCotada, valorMedio, valorMelhor, especificacaoMaterial(codigoEspecificacao,descricao, unidadeMedida(simbolo)), material(codigoMaterial,descricaoCompleta))), situacao, marca(descricao), valorCotado, valorTotal"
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
  //[0]
  
  /*Organiza variáveis e trata resultados de cada solicitação encontrada para execução a partir do f4*/
  se(!pId){
    
    lote = Dados.compras.v1.cotacoes.lotes.itens.busca(criterio:  "cotacao.id = $itensFonteCotacoes.id.cotacaoParticipante.cotacao.id and item.numero = $itensFonteCotacoes.id.cotacaoItem.numeroItem",campos: "cotacaoLote(numeroLote)",primeiro:true).cotacaoLote.numeroLote? Dados.compras.v1.cotacoes.lotes.itens.busca(criterio:  "cotacao.id = $itensFonteCotacoes.id.cotacaoParticipante.cotacao.id and item.numero = $itensFonteCotacoes.id.cotacaoItem.numeroItem",campos: "cotacaoLote(numeroLote)",primeiro:true).cotacaoLote.numeroLote+"/" :""
    
    numeroCotacao = itensFonteCotacoes.id.cotacaoParticipante.cotacao.numero?:"";
    anoCotacao = itensFonteCotacoes.id.cotacaoParticipante.cotacao.parametroExercicio.exercicio?:"";
    dataCotacao = itensFonteCotacoes.id.cotacaoParticipante.cotacao.dataCotacao?:"";
    dataValidadeCotacao = itensFonteCotacoes.id.cotacaoParticipante.cotacao.dataValidade?:"";
    numeroItem = itensFonteCotacoes.id.cotacaoItem.numeroItem?:0;
    nomeFornecedor = itensFonteCotacoes.id.cotacaoParticipante.fornecedor.pessoa.nome?:"";
    nomeMarca = itensFonteCotacoes.marca.descricao?:"";
    quantidadeItem = itensFonteCotacoes.id.cotacaoItem.quantidadeCotada?:0;
    precoUnitario = itensFonteCotacoes.valorCotado?:0;
    precoMediano = itensFonteCotacoes.id.cotacaoItem.valorMediano?:0;
    precoTotal = itensFonteCotacoes.valorTotal?:0;
    situacao = itensFonteCotacoes.situacao?:"";
    codigoMaterial = itensFonteCotacoes.id.cotacaoItem.especificacaoMaterial.codigoEspecificacao+" - "+itensFonteCotacoes.id.cotacaoItem.material.codigoMaterial?:"";
    //nomeMaterial = itensFonteCotacoes.id.cotacaoItem.especificacaoMaterial.descricao?:"";
    tipoPreco = itensFonteCotacoes.id.cotacaoParticipante.cotacao.tipoPreco;
    unidadeMedida = itensFonteCotacoes.id.cotacaoItem.especificacaoMaterial.unidadeMedida.simbolo?:"";
    
    dataCotacaoFormatada = dataCotacao.formatar('dd/MM/yyyy');
    dataValidadeCotacaoFormatada = dataValidadeCotacao.formatar('dd/MM/yyyy');
    
    //Não vir itens zerados a pedido do cliente, ticket 33354
    se(precoTotal == 0){
      continuar() 
    }
     imprimir tipoPreco
    /*Insere valores na fonte de dados dinâmica*/
    listaCotacoes << [
      numeroCotacao: numeroCotacao,
      anoCotacao: anoCotacao,
      dataCotacao: dataCotacaoFormatada,
      dataValidadeCotacao: dataValidadeCotacaoFormatada,
      numeroItem: numeroItem,
      lote:lote,
      nomeFornecedor: nomeFornecedor,
      nomeMarca: nomeMarca,
      quantidadeItem: quantidadeItem,
      precoUnitario: precoUnitario,
      precoMediano: precoMediano,
      precoTotal: precoTotal,
      situacao: situacao,
      nomeMaterial: nomeMaterial,
      unidadeMedida: unidadeMedida,
      codigoMaterial: codigoMaterial,
      listaAssinatura: listaAssinatura,
      solicitacoes: solicitacoes,
      tipoPreco: tipoPreco
    ];
    se(precoTotal!=0){
      se(!mapaResumo[[item:numeroItem]]){
        mapaResumo[[item:numeroItem]] = [
          precoUnitario: precoUnitario,
          precoTotal: precoTotal,
          qtdCotados: 1.00,
          melhorPrecoUnitario: precoUnitario,
          melhorPrecoTotal: precoTotal,
          quantidadeItem: quantidadeItem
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
    camposCotacoesPI = "id.cotacaoParticipante(cotacao(id, numero, dataCotacao, dataValidade,tipoPreco, parametroExercicio.exercicio), fornecedor.pessoa.nome)";
    camposCotacoesPI += ", id.cotacaoItem(valorMediano, numeroItem, quantidadeCotada, valorMedio, valorTotal, especificacaoMaterial(codigoEspecificacao,descricao, unidadeMedida.simbolo), material(codigoMaterial,descricaoCompleta))";
    camposCotacoesPI += ", situacao, marca.descricao, valorCotado, valorTotal";
    criteriosCotacoesPI = "id.cotacaoParticipante.cotacao.id = $itensFonteCotacoes.id.cotacao.id";
    ordenacaoCotacoesPI = "id.cotacaoItem.numeroItem asc, valorCotado";
    
    /*Percorrer dos dados retornados*/
    fonteCotacoesPI = fonteCotacoesPI.busca(criterio: criteriosCotacoesPI, campos: camposCotacoesPI, ordenacao: ordenacaoCotacoesPI)
    
    percorrer(fonteCotacoesPI) { itensFonteCotacoesPI ->
      
      lote = Dados.compras.v1.cotacoes.lotes.itens.busca(criterio:  "cotacao.id = $itensFonteCotacoesPI.id.cotacaoParticipante.cotacao.id and item.numero = $itensFonteCotacoesPI.id.cotacaoItem.numeroItem",campos: "cotacaoLote(numeroLote)",primeiro:true).cotacaoLote.numeroLote?Dados.compras.v1.cotacoes.lotes.itens.busca(criterio:  "cotacao.id = $itensFonteCotacoesPI.id.cotacaoParticipante.cotacao.id and item.numero = $itensFonteCotacoesPI.id.cotacaoItem.numeroItem",campos: "cotacaoLote(numeroLote)",primeiro:true).cotacaoLote.numeroLote+"/":""
      
      numeroCotacao = itensFonteCotacoesPI.id.cotacaoParticipante.cotacao.numero?:"";
      anoCotacao = itensFonteCotacoesPI.id.cotacaoParticipante.cotacao.parametroExercicio.exercicio?:"";
      dataCotacao = itensFonteCotacoesPI.id.cotacaoParticipante.cotacao.dataCotacao?:"";
      dataValidadeCotacao = itensFonteCotacoesPI.id.cotacaoParticipante.cotacao.dataValidade?:"";
      numeroItem = itensFonteCotacoesPI.id.cotacaoItem.numeroItem?:0;
      nomeFornecedor = itensFonteCotacoesPI.id.cotacaoParticipante.fornecedor.pessoa.nome?:"";
      nomeMarca = itensFonteCotacoesPI.marca.descricao?:"";
      quantidadeItem = itensFonteCotacoesPI.id.cotacaoItem.quantidadeCotada?:0;
      precoUnitario = itensFonteCotacoesPI.valorCotado;
      precoMediano = itensFonteCotacoesPI.id.cotacaoItem.valorMediano?:0;
      precoTotal = itensFonteCotacoesPI.valorTotal?:0;
      situacao = itensFonteCotacoesPI.situacao?:"";
      codigoMaterial = itensFonteCotacoesPI.id.cotacaoItem.especificacaoMaterial.codigoEspecificacao+" - "+itensFonteCotacoesPI.id.cotacaoItem.material.codigoMaterial?:"";
      //nomeMaterial = itensFonteCotacoesPI.id.cotacaoItem.especificacaoMaterial.descricao?:"";
      unidadeMedida = itensFonteCotacoesPI.id.cotacaoItem.especificacaoMaterial.unidadeMedida.simbolo?:"";
      tipoPreco = itensFonteCotacoesPI.id.cotacaoParticipante.cotacao.tipoPreco;
      dataCotacaoFormatada = dataCotacao.formatar('dd/MM/yyyy');
      dataValidadeCotacaoFormatada = dataValidadeCotacao.formatar('dd/MM/yyyy');
      imprimir tipoPreco
      /*Insere valores na fonte de dados dinâmica*/
      listaCotacoes << [
        numeroCotacao: numeroCotacao,
        anoCotacao: anoCotacao,
        dataCotacao: dataCotacaoFormatada,
        dataValidadeCotacao: dataValidadeCotacaoFormatada,
        numeroItem: numeroItem,
        lote:lote,
        nomeFornecedor: nomeFornecedor,
        nomeMarca: nomeMarca,
        quantidadeItem: quantidadeItem,
        precoUnitario: precoUnitario,
        precoMediano: precoMediano,
        precoTotal: precoTotal,
        situacao: situacao,
        nomeMaterial: nomeMaterial,
        unidadeMedida: unidadeMedida,
        codigoMaterial: codigoMaterial,
        listaAssinatura: listaAssinatura,
        solicitacoes: solicitacoes,
        tipoPreco: tipoPreco,
      ];
      
      se(precoTotal!=0){
        se(!mapaResumo[[item:numeroItem]]){
          mapaResumo[[item:numeroItem]] = [
            precoUnitario: precoUnitario,
            precoTotal: precoTotal,
            qtdCotados: 1.00,
            melhorPrecoUnitario: precoUnitario,
            melhorPrecoTotal: precoTotal,
            quantidadeItem: quantidadeItem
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
imprimir JSON.escrever(listaCotacoes)
percorrer(listaCotacoes) { cot->
  
  // Calcular o percentual da variação do preço cotado em relação ao preço médio.
  //precoUnitario =  Numeros.arredonda(cot.precoUnitario?cot.precoUnitario:0,2);
  precoUnitario = cot.precoUnitario
  imprimir "precoUnitario -- $precoUnitario"
  
  BigDecimal grupoPrecoMedioUn = mapaResumo[[item:cot.numeroItem]].precoUnitario/mapaResumo[[item:cot.numeroItem]].qtdCotados   
  grupoPrecoMedioUn = grupoPrecoMedioUn.setScale(2, 6)
  imprimir "grupoPrecoMedioUn -- $grupoPrecoMedioUn"
  
  grupoPrecoMedioTotal = grupoPrecoMedioUn*cot.quantidadeItem
  imprimir "grupoPrecoMedioTotal -- $grupoPrecoMedioTotal"
  
  //precoUnitario = precoUnitario?:1;
  
  //percentual = Numeros.arredonda(((grupoPrecoMedioUn - precoUnitario) / precoUnitario) * 100, 2);  // Ou percentual = ((grupoPrecoMedioUn / precoUnitario) -1) * 100 ;
 
  fonte.inserirLinha([
    numeroCotacao: cot.numeroCotacao,
    anoCotacao: cot.anoCotacao,
    dataCotacao: cot.dataCotacao,
    dataValidadeCotacao: cot.dataValidadeCotacao,
    lote: cot.lote,
    numeroItem: cot.numeroItem,
    nomeFornecedor: cot.nomeFornecedor,
    nomeMarca: cot.nomeMarca,
    quantidadeItem: cot.quantidadeItem,
    precoUnitario: cot.precoUnitario,
    precoMediano: cot.precoMediano,
    totalMediano: cot.precoMediano * cot.quantidadeItem,
    precoTotal: cot.precoTotal,
    situacao: mapaResumo[[item:cot.numeroItem]]?cot.situacao:'NÃO COTOU',
    nomeMaterial: cot.nomeMaterial,
    unidadeMedida: cot.unidadeMedida,
    codigoMaterial: cot.codigoMaterial,
    grupoPrecoMedioUn: grupoPrecoMedioUn,
    grupoPrecoMedioTotal: grupoPrecoMedioTotal, // grupoPrecoMedioTotal.arredondar(0,2),
    grupoMelhorPrecoUn: mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].melhorPrecoUnitario:0.00,
    grupoMelhorPrecoTotal: mapaResumo[[item:cot.numeroItem]]?mapaResumo[[item:cot.numeroItem]].melhorPrecoTotal:0.00,
    totalPrecoMedio: totalPrecoMedio,
    //percentual: percentual, 
    listaAssinatura: cot.listaAssinatura,
    solicitacoes: cot.solicitacoes,
    tipoPreco: cot.tipoPreco
  ]);
}

retornar fonte;