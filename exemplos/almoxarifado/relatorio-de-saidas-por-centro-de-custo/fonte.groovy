esquema = [
	idOrganograma: Esquema.inteiro,
  	nroOrganograma: Esquema.caracter,
  	descrOrganograma: Esquema.caracter,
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
p_configOrganograma = parametros.p_configOrganograma?.selecionado?.valor?:null;
p_organograma = parametros.p_organograma?.selecionado?.valor?:null;
p_dataIni = parametros.p_dataIni.valor?:null;
p_dataFin = parametros.p_dataFin.valor?:null;
p_demonstraEspecif = parametros.p_demonstraEspecif.selecionado.valor;

p_almoxarifados = ("" + p_almoxarifados).expressao(~/[\[\]]/).substituirPor("");

criterioMovimento = "almoxarifado.id in ($p_almoxarifados) and tipoMovimento = 'SAIDA' ";

if(p_organograma) {
	criterioMovimento += " and organograma.id = $p_organograma";
}

if(p_dataIni) {
	parametroDhInicial= Datas.dataHora(p_dataIni.ano, p_dataIni.mes, p_dataIni.dia, 0, 0);
  	criterioMovimento += " and dataHoraMovimento >= '" + parametroDhInicial.formatar('yyyy-MM-dd HH:mm:ss') + "'";
}

if(p_dataFin) {
	parametroDhFinal= Datas.dataHora(p_dataFin.ano, p_dataFin.mes, p_dataFin.dia, 23, 59);
  	criterioMovimento += " and dataHoraMovimento <= '" + parametroDhFinal.formatar('yyyy-MM-dd HH:mm:ss') + "'";
}

camposMovimento = 'organograma(id, numero, descricao, configuracao(id,descricao)), material(id, descricao, codigoMaterial, unidadeMedida(simbolo)), materialEspecificacao(id, descricao, codigoEspecificacao), ';
camposMovimento += 'quantidadeMovimento, valorUnitarioMovimento';

ordenacaoMovimento = 'organograma.numero, material.descricao';

mapa = [:];

fonteMovimentos= Dados.almoxarifado.v1.movimentoAlmoxarifado.busca(campos: camposMovimento, criterio: criterioMovimento, ordenacao: ordenacaoMovimento);

for (item in fonteMovimentos) {
   if(p_configOrganograma && (p_configOrganograma != item.organograma.configuracao.descricao)){
     continue;
  }
		
    qtdMovimento = (item.quantidadeMovimento ?: 0).toBigDecimal().setScale(6, BigDecimal.ROUND_HALF_UP)
  	vlrUnitario = (item.valorUnitarioMovimento ?: 0).toBigDecimal().setScale(6, BigDecimal.ROUND_HALF_UP) 	
    totalMovimento = qtdMovimento.multiply(vlrUnitario).setScale(2, BigDecimal.ROUND_HALF_UP)  	
  
  if(p_demonstraEspecif == 'SIM') {
    grupo = [      	
      	idOrganograma: item.organograma.id,
  		numeroOrganograma: item.organograma.numero,
  		descricaoOrganograma: item.organograma.descricao,
  		idMaterial: item.material.id,
  		codigoMaterial: item.material.codigoMaterial,
      	descrMaterial: item.material.descricao,
  		unidadeMedida: item.material.unidadeMedida.simbolo.toUpperCase(),
  		idEspecificacao: item.materialEspecificacao.id,
  		codigoEspecificacao: item.materialEspecificacao.codigoEspecificacao,
  		descricaoEspecificacao: item.materialEspecificacao.descricao  		
      ];    
  } else {
    grupo = [      	
      	idOrganograma: item.organograma.id,
  		numeroOrganograma: item.organograma.numero,
  		descricaoOrganograma: item.organograma.descricao,
  		idMaterial: item.material.id,
  		codigoMaterial: item.material.codigoMaterial,
      	descrMaterial: item.material.descricao,
  		unidadeMedida: item.material.unidadeMedida.simbolo.toUpperCase(),
  		idEspecificacao: null,
  		codigoEspecificacao: null,
  		descricaoEspecificacao: null
      ];
  } 
  	
  
  if(mapa[grupo]){
    mapa[grupo] = [
     mQuantidade: mapa[grupo].mQuantidade + qtdMovimento,
      mTotal: mapa[grupo].mTotal + totalMovimento
    ];
  } else {
    mapa[grupo] = [
      mQuantidade: qtdMovimento,
      mTotal: totalMovimento
    ];
  }
  
}

mapa.each { k,v ->
  
  if (v.mQuantidade != 0) {
    vValorUnit = v.mTotal/v.mQuantidade;
    
    fonte.inserirLinha([
		idOrganograma: k.idOrganograma,
        nroOrganograma: k.numeroOrganograma,
        descrOrganograma: k.descricaoOrganograma,
        idMaterial: k.idMaterial,
        codMaterial: k.codigoMaterial,
        descrMaterial: k.descrMaterial,
        idEspecif: k.idEspecificacao,
        cod_especif: k.codigoEspecificacao,
        descrEspecif: k.descricaoEspecificacao,
        unidMed: k.unidadeMedida,
        quantidade: v.mQuantidade,
        valorUnit: vValorUnit,
        totalMaterial: v.mTotal
    ]);
  }
}

retornar fonte;
