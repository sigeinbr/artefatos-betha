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
criterioItens = "entidade.id = $p_entidadeId and id.cotacaoItem.cotacao.dataCotacao >= $p_DataInicial and id.cotacaoItem.cotacao.dataCotacao <= $p_DataFinal"


/*condição para para apresentar somente demonstrar cotações com o valor unitário informado*/
se (p_comCotacao == "sim") {
	criterioItens = criterioItens + " and valorCotado > 0";
}


se(p_numeroCotacao){
	criterioItens += " and id.cotacaoItem.cotacao.numero = $p_numeroCotacao"
	ordenacaoItens = "id.cotacaoItem.numeroItem asc, id.cotacaoItem.material.descricao asc, id.cotacaoItem.cotacao.numero asc, situacao asc";
}senao{
	ordenacaoItens = "id.cotacaoItem.material.descricao asc, id.cotacaoItem.cotacao.numero asc, situacao asc";
}


/*Lista os campos necessários no retorno da busca*/
camposItens = "valorCotado, valorTotal, situacao, marca(id,descricao), id(cotacaoItem(numeroItem, quantidadeCotada,valorMedio, valorMediano, valorMelhor, id, valorTotal, material(codigoMaterial,descricao, id, classificacao), cotacao(id, numero, dataValidade, dataCotacao, objeto, valorTotal, quantidade, tipoPreco)), cotacaoParticipante(id, fornecedor(situacao, pessoa(nome))))";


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
	tipoPreco = itensCotacao.id.cotacaoItem.cotacao.tipoPreco?:""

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
}

retornar fonte