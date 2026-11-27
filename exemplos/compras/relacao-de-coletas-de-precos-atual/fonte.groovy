esquema = [
  	numeroItem: Esquema.inteiro,
  	itemQuantidadeCotada: Esquema.numero,
  	itemCodigo : Esquema.caracter,
  	itemValorTotal: Esquema.numero,
  	itemValorMedio: Esquema.numero,
  	itemMaterialDescricao: Esquema.caracter,
  	itemMaterialId: Esquema.inteiro,
  	itemMaterialClassificacao: Esquema.caracter,
  	itemMarca: Esquema.caracter,
	itemFornecedorSituacao: Esquema.caracter,
  	itemFornecedorNome: Esquema.caracter,
  	itemFornecedorValorUnitario: Esquema.numero,
  	itemFornecedorValorTotal: Esquema.numero,
  	cotacaoId: Esquema.inteiro,
  	cotacaoDataValidade: Esquema.data,
  	cotacaoData: Esquema.data,
  	cotacaoNumero: Esquema.inteiro,
    valorMelhor:Esquema.numero,
    valorMediano:Esquema.numero,
    tipoPreco: Esquema.caracter
    
  ];

fonte = Dados.dinamico.v2.novo(esquema);

/*Organiza os parâmetros recebidos;*/
p_entidadeId      = parametros.Entidade.selecionado.valor;
p_numeroCotacao   = parametros.numeroCotacao.valor?:nulo;
p_DataInicial   = Datas.formatar(parametros.DataInicial.valor,"yyyy-MM-dd")
p_DataFinal   = Datas.formatar(parametros.DataFinal.valor,"yyyy-MM-dd")
p_comCotacao = parametros.comCotacao.selecionado.valor;


/*Faz o percorrer conforme parametros definidos*/
fonteItensCotacaoParticipantes = Dados.compras.v1.cotacoes.participantes.itens

/* Declaração dos Criterios*/
criterioItens = "entidade.id = $p_entidadeId and id.cotacaoParticipante.cotacao.dataCotacao >= $p_DataInicial and id.cotacaoParticipante.cotacao.dataCotacao <= $p_DataFinal"


/*condição para para apresentar somente demonstrar cotações com o valor unitário informado*/
se (p_comCotacao == "sim") {
criterioItens = criterioItens + " and valorCotado > 0";
}


se(p_numeroCotacao){
  criterioItens += " and id.cotacaoParticipante.cotacao.numero = $p_numeroCotacao"	
  ordenacaoItens = "id.cotacaoItem.numeroItem asc, id.cotacaoItem.material.descricao asc, id.cotacaoParticipante.cotacao.numero asc, situacao asc";
}senao{
  ordenacaoItens = "id.cotacaoItem.material.descricao asc, id.cotacaoParticipante.cotacao.numero asc, situacao asc";
}


/*Lista os campos necessários no retorno da busca*/
camposItens = "id.cotacaoItem.material.codigoMaterial,id.cotacaoParticipante.id, valorCotado, valorTotal, situacao, marca.id, marca.descricao, id.cotacaoItem.numeroItem, id.cotacaoItem.quantidadeCotada, id.cotacaoItem.valorMedio,id.cotacaoItem.valorMediano, id.cotacaoItem.valorMelhor,id.cotacaoItem.id, id.cotacaoItem.cotacao.id, id.cotacaoItem.cotacao.numero, id.cotacaoItem.cotacao.dataValidade, id.cotacaoItem.cotacao.dataCotacao, id.cotacaoItem.cotacao.objeto, id.cotacaoItem.cotacao.valorTotal, id.cotacaoItem.cotacao.quantidade, id.cotacaoItem.valorTotal, id.cotacaoParticipante.fornecedor.pessoa.nome,id.cotacaoItem.material.classificacao, id.cotacaoItem.cotacao.id,id.cotacaoItem.material.descricao,id.cotacaoItem.material.id,id.cotacaoParticipante.fornecedor.situacao,id.cotacaoItem.material.codigoMaterial,id.cotacaoParticipante.cotacao.tipoPreco";

     
	percorrer(fonteItensCotacaoParticipantes.busca(campos: camposItens, criterio: criterioItens, ordenacao: ordenacaoItens)){ itensCotacao ->
  
  cotacaoId = itensCotacao.id.cotacaoItem.cotacao.id?:""
  cotacaoData = itensCotacao.id.cotacaoItem.cotacao.dataCotacao?:""
  cotacaoDataValidade = itensCotacao.id.cotacaoItem.cotacao.dataValidade?:""
  itemFornecedorNome = itensCotacao.id.cotacaoParticipante.fornecedor.pessoa.nome?:""
  itemFornecedorSituacao = itensCotacao.situacao?:""
  itemFornecedorValorUnitario = itensCotacao.valorCotado?:0
  itemFornecedorValorTotal = itensCotacao.valorTotal?:0
  itemMarca = itensCotacao.marca.descricao?:""
  itemCodigo = itensCotacao.id.cotacaoItem.material.codigoMaterial?:""
  itemMaterialClassificacao = itensCotacao.id.cotacaoItem.material.classificacao?:""
  itemMaterialId = itensCotacao.id.cotacaoItem.material.codigoMaterial?:""
  itemMaterialDescricao = itensCotacao.id.cotacaoItem.material.descricao?:""
  itemValorMedio = itensCotacao.id.cotacaoItem.valorMedio?:0
  itemValorTotal = itensCotacao.id.cotacaoItem.valorTotal?:0
  itemQuantidadeCotada = itensCotacao.id.cotacaoItem.quantidadeCotada?:""
  numeroItem = itensCotacao.id.cotacaoItem.numeroItem?:""
  cotacaoNumero = itensCotacao.id.cotacaoItem.cotacao.numero?:""
  valorMelhor = itensCotacao.id.cotacaoItem.valorMelhor?:0
  valorMediano = itensCotacao.id.cotacaoItem.valorMediano?:0
  tipoPreco = itensCotacao.id.cotacaoParticipante.cotacao.tipoPreco?:""

  fonte.inserirLinha([
  	numeroItem: numeroItem,
  	itemQuantidadeCotada: itemQuantidadeCotada,
  	itemValorTotal: itemValorTotal,
  	itemMaterialDescricao: itemMaterialDescricao,
  	itemMaterialId: itemMaterialId,
  	itemMaterialClassificacao: itemMaterialClassificacao,
  	itemMarca: itemMarca,
    itemCodigo: itemCodigo,
	itemFornecedorSituacao: itemFornecedorSituacao,
  	itemFornecedorNome: itemFornecedorNome,
  	itemFornecedorValorUnitario: itemFornecedorValorUnitario,
  	itemFornecedorValorTotal: itemFornecedorValorTotal,
  	cotacaoId: cotacaoId,
  	cotacaoDataValidade: cotacaoDataValidade,
  	cotacaoData: cotacaoData,
    cotacaoNumero: cotacaoNumero,
    itemValorMedio: itemValorMedio,
    valorMediano:valorMediano,
  	valorMelhor: valorMelhor,
    tipoPreco:tipoPreco
  ])
  
    imprimir "numeroItem->"+numeroItem
  	imprimir "itemQuantidadeCotada>"+itemQuantidadeCotada
  	imprimir "itemValorTotal->"+itemValorTotal
  	imprimir "itemValorMedio->"+itemValorMedio
  	imprimir "itemMaterialDescricao->"+itemMaterialDescricao
  	imprimir "itemMaterialId->"+itemMaterialId
  	imprimir "itemMaterialClassificacao->"+itemMaterialClassificacao
  	imprimir "itemMarca->"+itemMarca
	imprimir "itemFornecedorSituacao->"+itemFornecedorSituacao
  	imprimir "itemFornecedorNome->"+itemFornecedorNome
  	imprimir "itemFornecedorValorUnitario->"+itemFornecedorValorUnitario
  	imprimir "itemFornecedorValorTotal->"+itemFornecedorValorTotal
  	imprimir "cotacaoId->"+cotacaoId
  	imprimir "cotacaoDataValidade->"+cotacaoDataValidade
  	imprimir "cotacaoData->"+cotacaoData
    imprimir "cotacaoNumero-> "+cotacaoNumero
    imprimir "valorMediano-> "+valorMediano  
    imprimir "valorMelhor-> "+valorMelhor 
    imprimir "tipoPreco-> "+tipoPreco 
  	imprimir "-------------------------------------------------------------"
}
                        
retornar fonte