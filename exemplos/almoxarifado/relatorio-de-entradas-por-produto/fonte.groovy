esquema = [
  	idMaterial: Esquema.inteiro,
  	codMaterial: Esquema.inteiro,
  	descrMaterial: Esquema.caracter,
  	idEspecif: Esquema.inteiro,
  	cod_especif: Esquema.inteiro,
  	descrEspecif: Esquema.caracter,
  	unidMed: Esquema.caracter,
  	quantidade: Esquema.numero,
  	valorUnit: Esquema.numero,
  	totalMaterial: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

hoje = Datas.hoje();

p_almoxarifados = parametros.p_almoxarifados.selecionados.valor;
p_material = parametros.p_material?.selecionados.valor?:nulo;
p_dataIni = parametros.p_dataIni.valor?:null;
p_dataFin = parametros.p_dataFin.valor?:null;

p_almoxarifados = ("" + p_almoxarifados).expressao(~/[\[\]]/).substituirPor("");

criterioMovimento = "almoxarifado.id in ($p_almoxarifados) and tipoMovimento = 'ENTRADA' ";

if(p_dataIni) {
	parametroDhInicial= Datas.dataHora(p_dataIni.ano, p_dataIni.mes, p_dataIni.dia, 0, 0);
  	criterioMovimento += " and dataHoraMovimento >= '" + parametroDhInicial.formatar('yyyy-MM-dd HH:mm:ss') + "'";
}

if(p_dataFin) {
	parametroDhFinal= Datas.dataHora(p_dataFin.ano, p_dataFin.mes, p_dataFin.dia, 23, 59);
  	criterioMovimento += " and dataHoraMovimento <= '" + parametroDhFinal.formatar('yyyy-MM-dd HH:mm:ss') + "'";
}

if(p_material) { 
  p_material = ("" + p_material).expressao(~/[\[\]]/).substituirPor("");
  criterioMovimento += " and material.id in ($p_material)";
}

camposMovimento = 'material(id, descricao, codigoMaterial, unidadeMedida(simbolo)), materialEspecificacao(id, descricao, codigoEspecificacao), ';
camposMovimento += 'quantidadeMovimento, valorUnitarioMovimento, valorTotalMovimento';

ordenacaoMovimento = 'material.descricao';

mapa = [:];

fonteMovimentos= Dados.almoxarifado.v1.movimentoAlmoxarifado.busca(campos: camposMovimento, criterio: criterioMovimento, ordenacao: ordenacaoMovimento);

for (item in fonteMovimentos) {
		
  	qtdMovimento = item.quantidadeMovimento;
  	vlrUnitario = item.valorUnitarioMovimento;
  	totalMovimento = item.valorTotalMovimento;  	
  
  	grupo = [      	
      	idMaterial: item.material.id,
  		codigoMaterial: item.material.codigoMaterial,
      	descrMaterial: item.material.descricao,
  		unidadeMedida: item.material.unidadeMedida.simbolo.toUpperCase(),
  		idEspecificacao: item.materialEspecificacao.id,
  		codigoEspecificacao: item.materialEspecificacao.codigoEspecificacao,
  		descricaoEspecificacao: item.materialEspecificacao.descricao  		
    ];      	
  
  if(mapa[grupo]){
    mapa[grupo] = [
        mQuantidade: mapa[grupo].mQuantidade + qtdMovimento,
        mTotal: mapa[grupo].mTotal + totalMovimento,
        mValorUnitario: (mapa[grupo].mTotal + totalMovimento)/(mapa[grupo].mQuantidade + qtdMovimento)
    ];
  } else {
    mapa[grupo] = [
        mQuantidade: qtdMovimento,
        mTotal: totalMovimento,
        mValorUnitario: vlrUnitario
    ];
  }
  
}

mapa.each { k,v ->
  
  if (v.mQuantidade != 0) {
    
    fonte.inserirLinha([
        idMaterial: k.idMaterial,
        codMaterial: k.codigoMaterial,
        descrMaterial: k.descrMaterial,
        idEspecif: k.idEspecificacao,
        cod_especif: k.codigoEspecificacao,
        descrEspecif: k.descricaoEspecificacao,
        unidMed: k.unidadeMedida,
        quantidade: v.mQuantidade,
        valorUnit: v.mValorUnitario,
      	totalMaterial: v.mTotal
    ]);
  }
}

retornar fonte;