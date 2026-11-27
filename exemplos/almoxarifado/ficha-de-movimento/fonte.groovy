// Gera a definição da fonte de dados dinâmica
esquema = [
	data: Esquema.caracter,
	nroDocumento: Esquema.caracter,
	nroAnoSF: Esquema.caracter,
	codMaterial: Esquema.inteiro,
	descrMaterial: Esquema.caracter,
	codEspecificacao: Esquema.inteiro,
	descrEspecificacao: Esquema.caracter,
	nomeFornecedor: Esquema.caracter,
	numeroOrganograma: Esquema.caracter,
	descrOrganograma: Esquema.caracter,
	quantidade: Esquema.numero,
	tipoMov: Esquema.caracter,
	codES: Esquema.inteiro
];

fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros recebidos;
p_almoxarifado = parametros.p_almoxarifado.valor;
p_material = parametros.p_material?.valor?:nulo;
p_especificacao = parametros.p_especificacao?.valor?:nulo;
p_fornecedor = parametros.p_fornecedor?.valor?:nulo;
p_solFornecimento = parametros.p_solFornecimento?.valor?:nulo;
p_organograma = parametros.p_organograma?.valor?:nulo;
p_dataini = parametros.p_dataini?.valor?:nulo;
p_datafin = parametros.p_datafin?.valor?:nulo;

//Fontes que serão utilizadas no relatório
fMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;

// Configuração dos filtros obrigatórios das fontes que serão utilizadas neste relatório
p_almoxarifado = ("" + p_almoxarifado).expressao(~/[\[\]]/).substituirPor("");

criteriosMovimento = "almoxarifado.id in ($p_almoxarifado)";

if (p_material) {
	criteriosMovimento += " and material.id = $p_material";
}

if (p_especificacao) {
	criteriosMovimento += " and materialEspecificacao.id = $p_especificacao";
}

if (p_organograma) {
	criteriosMovimento += " and organograma.numero = '$p_organograma'";
}

if(p_dataini) { 
  parametroDhInicial= Datas.dataHora(p_dataini.ano, p_dataini.mes, p_dataini.dia, 00, 00);
  criteriosMovimento += " and dataHoraMovimento >= '" + parametroDhInicial.formatar('yyyy-MM-dd HH:mm:ss') + "'";
}

if(p_datafin) { 
  parametroDhFinal= Datas.dataHora(p_datafin.ano, p_datafin.mes, p_datafin.dia, 23, 59);
  criteriosMovimento += " and dataHoraMovimento <= '" + parametroDhFinal.formatar('yyyy-MM-dd HH:mm:ss') + "'";
}


// Lista os campos necessários no retorno da busca das fontes utilizadas neste relatório
camposMovimento = "dataHoraMovimento, quantidadeMovimento, tipoMovimento, entradaMaterial(numeroComprovante, numeroAnoSolicitacao, numeroEntrada, fornecedor(pessoa(nome), id), organograma(descricao, numero)), saidaMaterial(organograma(descricao, numero), numeroSaida), ";
camposMovimento += "material(codigoMaterial, descricao), materialEspecificacao(codigoEspecificacao, descricao)";

// Faz a ordenação do resultado da busca das fontes utilizadas neste relatório
ordenacaoMovimento = "dataHoraMovimento, ";
if (!p_material) {
	ordenacaoMovimento += "material.descricao, ";
}
if (!p_especificacao) {
	ordenacaoMovimento += "materialEspecificacao.id, ";	
}
ordenacaoMovimento += " id";


fonteMovimentoAlmoxarifado = fMovimentoAlmoxarifado.busca(campos: camposMovimento, criterio: criteriosMovimento, ordenacao: ordenacaoMovimento);

for(itemMovimento in fonteMovimentoAlmoxarifado) {
	if (((p_solFornecimento == itemMovimento.entradaMaterial.numeroAnoSolicitacao) || !p_solFornecimento) && 
		((p_fornecedor == itemMovimento.entradaMaterial?.fornecedor?.id?:nulo) || !p_fornecedor )) {
		
		fonte.inserirLinha([
	        data: itemMovimento.dataHoraMovimento.formatar('dd/MM/yyyy'),
			nroDocumento: itemMovimento.entradaMaterial?.numeroComprovante?:nulo,
			nroAnoSF: itemMovimento.entradaMaterial?.numeroAnoSolicitacao?:nulo,
			codMaterial: itemMovimento.material.codigoMaterial?:nulo,
			descrMaterial: itemMovimento.material.descricao,
			codEspecificacao: itemMovimento.materialEspecificacao.codigoEspecificacao?:nulo,
			descrEspecificacao: itemMovimento.materialEspecificacao.descricao,
			nomeFornecedor: itemMovimento.entradaMaterial?.fornecedor?.pessoa?.nome?:nulo,
			numeroOrganograma: itemMovimento.tipoMovimento == 'SAIDA' ? itemMovimento.saidaMaterial.organograma.numero : itemMovimento.entradaMaterial.organograma.numero,
			descrOrganograma: itemMovimento.tipoMovimento == 'SAIDA' ? itemMovimento.saidaMaterial.organograma.descricao : itemMovimento.entradaMaterial.organograma.descricao,
			quantidade: itemMovimento.quantidadeMovimento,
			tipoMov: itemMovimento.tipoMovimento == 'SAIDA' ? 'S' : 'E',
			codES: itemMovimento.tipoMovimento == 'SAIDA' ? itemMovimento.saidaMaterial.numeroSaida : itemMovimento.entradaMaterial.numeroEntrada
      ]);

	}
}

retornar fonte;