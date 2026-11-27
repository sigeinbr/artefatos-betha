// Gera a definição da fonte de dados dinâmica
esquema = [
	codigoMaterial: Esquema.inteiro,
	descricaoMaterial: Esquema.caracter,
	codigoEspecificacao: Esquema.inteiro,
	descricaoEspecificacao: Esquema.caracter,
	saldoFisico: Esquema.numero,
	qtdMinima: Esquema.numero,
	qtdMaxima: Esquema.numero,
	pontoReposicao: Esquema.numero,
	situacao: Esquema.caracter //3-Normal, 2-Alerta ou 1-Crítico
];

fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros recebidos;
p_almoxarifado = parametros.p_almoxarifado.valor;
p_material = parametros.p_material?.valor?:nulo;
p_especificacao = parametros.p_especificacao?.valor?:nulo;
p_critico = parametros.p_critico.valor; //Apenas materiais em estado crítico ou em alerta? (SIM/NAO)
p_ordem = parametros.p_ordem.valor; //Por material ou pela criticidade

//Fontes que serão utilizadas no relatório
fPosicaoEstoque = Dados.almoxarifado.v1.posicaoEstoque;
fMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;

listaMaterial = [];
listaMaterialOrdenado = [];

// Lista os campos necessários no retorno da busca das fontes utilizadas neste relatório
camposPosicao = 'quantidadeMinima, quantidadeMaxima, pontoReposicao, material(descricao, codigoMaterial), materialEspecificacao(id, descricao, codigoEspecificacao)';
criterioPosicao = "almoxarifado.id = $p_almoxarifado";
ordenacaoPosicao = 'material.descricao, materialEspecificacao.codigoEspecificacao';

if (p_material) {
	criterioPosicao += " and material.id = $p_material";

	if (p_especificacao) {
		criterioPosicao += " and materialEspecificacao.id = $p_especificacao";
	}
}

fontePosicao = fPosicaoEstoque.busca(campos: camposPosicao, criterio: criterioPosicao, ordenacao: ordenacaoPosicao);

for(itemPosicao in fontePosicao) {
	
	saldoEspecificacao = 0;
	idEspecificacao = itemPosicao.materialEspecificacao.id;
	
	//Saldo inicial da especificação
	camposMovimento = 'tipoMovimento, quantidadeMovimento';
	criterioMovimento = "almoxarifado.id = $p_almoxarifado and materialEspecificacao.id = $idEspecificacao";
	
	fonteMovimento = fMovimentoAlmoxarifado.busca(campos: camposMovimento, criterio: criterioMovimento);

	for(itemMovimento in fonteMovimento) {
		saldoEspecificacao += itemMovimento.tipoMovimento == 'SAIDA' ? (itemMovimento.quantidadeMovimento * -1) : itemMovimento.quantidadeMovimento;
	}

	qtdMin = itemPosicao.quantidadeMinima?:-1;
	qtdMax = itemPosicao.quantidadeMaxima?:(saldoEspecificacao+1); 
	ptRepos = itemPosicao.pontoReposicao?:-1;

	if (saldoEspecificacao > qtdMin && saldoEspecificacao < qtdMax) {
		idCriticidade = 3;
		descrCriticidade = 'Normal';
	} else if(saldoEspecificacao <= qtdMin) {
		idCriticidade = 1;
		descrCriticidade = 'Crítico';
	} else {
		idCriticidade = 2;
		descrCriticidade = 'Alerta';
	}

	listaMaterial << [
		quantidadeMinima: itemPosicao.quantidadeMinima?:nulo,
		quantidadeMaxima: itemPosicao.quantidadeMaxima?:nulo,
		pontoReposicao: itemPosicao.pontoReposicao?:nulo,
		descrMaterial: itemPosicao.material.descricao,
		codMaterial: itemPosicao.material.codigoMaterial?:nulo,
		descrEspecificacao: itemPosicao.materialEspecificacao.descricao,
		codEspecificacao: itemPosicao.materialEspecificacao.codigoEspecificacao?:nulo,
		saldoMaterial: saldoEspecificacao,
		criticidade: idCriticidade,
		textoCriticidade: descrCriticidade
		];
}  	
	//Ordena lista      
	if (p_ordem == 'CRITICIDADE' && !p_material) {
		listaMaterialOrdenado = listaMaterial.sort{a, b -> a['criticidade'] <=> b['criticidade'] ?: a['descrMaterial'] <=> b['descrMaterial'] ?: a['descrEspecificacao'] <=> b['descrEspecificacao']};
	} else {
		listaMaterialOrdenado = listaMaterial.collect();
	}

	listaMaterialOrdenado.each { v ->
		if ((p_critico == 'SIM' && v.criticidade != 3) || p_critico == 'NAO') {
			
			fonte.inserirLinha([
				codigoMaterial: v.codMaterial?:nulo,
				descricaoMaterial: v.descrMaterial,
				codigoEspecificacao: v.codEspecificacao?:nulo,
				descricaoEspecificacao: v.descrEspecificacao,
				saldoFisico: v.saldoMaterial,
				qtdMinima: v.quantidadeMinima?:nulo,
				qtdMaxima: v.quantidadeMaxima?:nulo,
				pontoReposicao: v.pontoReposicao?:nulo,
				situacao: v.textoCriticidade
			]);
		}		
	}

retornar fonte;