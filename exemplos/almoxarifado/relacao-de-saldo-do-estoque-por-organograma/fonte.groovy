//Fonte desenvolvida por Isabeli Reik - Filial Chapecó

p_almoxarifado = parametros.almoxarifado.selecionados.valor
p_conf_organograma = parametros.conf_organograma?.selecionado?.valor?:nulo
p_organograma = parametros.organograma?.selecionado?.valor?:nulo
p_data_inicial = parametros.data_inicial?.valor?:nulo
p_data_final = parametros.data_final?.valor?:nulo
p_grupo = parametros.grupo?.selecionado?.valor?:nulo
p_classe = parametros.classe?.selecionados?.valor?:nulo
p_material = parametros.material?.selecionados?.valor?:nulo
p_espec_material = parametros.espec_material?.selecionado?.valor?:nulo

esquema = [
  codigo_material: Esquema.caracter,
  descMaterial: Esquema.caracter,
  descEspecif: Esquema.caracter,
  saldoFisico: Esquema.numero,  
  saldoFinanceiro: Esquema.numero,
  totalGeral: Esquema.numero,  
  almoxarifado: Esquema.caracter,  
  organograma: Esquema.caracter, 
  data_inicial: Esquema.caracter,
  data_final: Esquema.caracter,  
  unidadeMedida: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);



//---------------------------------------- MONTAGEM DO FILTRO COM OS PARAMETROS
p_almoxarifado = ("" + p_almoxarifado).expressao(~/[\[\]]/).substituirPor("");
filtroAlmoxarifado = "almoxarifado.id in ($p_almoxarifado)"

if(p_classe) { 
  p_classe = ("" + p_classe).expressao(~/[\[\]]/).substituirPor("")
  filtroAlmoxarifado += " and material.classe.id in ($p_classe)"
}
if(p_material) { 
  p_material = ("" + p_material).expressao(~/[\[\]]/).substituirPor("")
  filtroAlmoxarifado += " and material.id in ($p_material)"
}
if(p_grupo) { 
  filtroAlmoxarifado += " and material.grupo.id = $p_grupo"
}
if(p_data_inicial) { 
  data_inicial = Datas.dataHora(p_data_inicial.ano, p_data_inicial.mes, p_data_inicial.dia, 23, 59);
}
if(p_data_final) { 
  data_final = Datas.dataHora(p_data_final.ano, p_data_final.mes, p_data_final.dia, 23, 59);
}



//-------------------------------------- MONTAGEM DOS DADOS
totalGeral = 0;
mapaEspec = [:];
especifAnterior = 0;
almoxarifadoAnterior = 0;

fPosicaoEstoque = Dados.almoxarifado.v1.posicaoEstoque;
camposPosicao = 'materialEspecificacao(id), material.codigoMaterial';
ordenacaoPosicao = 'material.codigoMaterial asc, material.descricao asc';
buscaPosicao = fPosicaoEstoque.busca(campos: camposPosicao, criterio: filtroAlmoxarifado, ordenacao: ordenacaoPosicao);

fMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
camposMovimento = 'material(descricao), materialEspecificacao(descricao, unidadeMedida(simbolo)), saldoFinanceiro, saldoFisico, almoxarifado(id), almoxarifado.descricao, organograma.numero, organograma.descricao';
ordenacaoMovimento = 'almoxarifado.id asc, organograma.numero asc, organograma.descricao desc, dataHoraMovimento desc, dataHoraMovimento desc, dataCriacao desc, tipoMovimento desc, id desc';

for (itemPosicao in buscaPosicao) {
  idEspecificacao = itemPosicao.materialEspecificacao.id;
  
  if(especifAnterior == idEspecificacao){
    continue;
  }
  
  filtroMovimento = filtroAlmoxarifado + " and materialEspecificacao.id = $idEspecificacao";
  
  if(p_data_inicial) { 
    filtroMovimento += " and dataHoraMovimento >= '" + data_inicial.formatar('yyyy-MM-dd HH:mm:ss') + "'";
  }
  
  if(p_data_final) { 
    filtroMovimento += " and dataHoraMovimento <= '" + data_final.formatar('yyyy-MM-dd HH:mm:ss') + "'";
  }
  
  if(p_organograma){
    filtroMovimento += " and organograma.id = $p_organograma"
  }
  
  grupo = [
    idEspecificacao: idEspecificacao
  ];
  
  buscaMovimento = fMovimentoAlmoxarifado.busca(campos: camposMovimento, criterio: filtroMovimento, ordenacao: ordenacaoMovimento);
  
  for (itemMovimento in buscaMovimento) {
    
    idAlmoxarifado = itemMovimento.almoxarifado.id;
    
    if((almoxarifadoAnterior == idAlmoxarifado) && (especifAnterior == idEspecificacao)){
      continue;
    }
    
    almoxarifadoAnterior = idAlmoxarifado
    especifAnterior = idEspecificacao
    
    codigo_material = itemPosicao.material.codigoMaterial
    descrMaterial = itemMovimento.material.descricao?:""
    descrEspecMaterial = itemMovimento.materialEspecificacao.descricao?:""
    unidMed = itemMovimento.materialEspecificacao.unidadeMedida.simbolo?:""
    sldFisico = itemMovimento.saldoFisico
    sldFinanceiro = itemMovimento.saldoFinanceiro
    almoxarifado = itemMovimento.almoxarifado.descricao
    organograma = itemMovimento.organograma.numero + "/" + itemMovimento.organograma.descricao
    
    mapaEspec[grupo] = [
      descMaterial: descrMaterial,
      descEspecif: descrEspecMaterial,
      unidadeMedida: unidMed,
      saldoFisico: sldFisico,
      saldoFinanceiro: sldFinanceiro,
      codigo_material: codigo_material,
      almoxarifado: almoxarifado,
      organograma: organograma
    ];
  }
}



mapaEspec.each { k, v ->  
  totalGeral += v.saldoFinanceiro;
  
  fonte.inserirLinha([
    descMaterial: v.descMaterial,
    descEspecif: v.descEspecif,
    unidadeMedida: v.unidadeMedida,
    saldoFisico: v.saldoFisico,
    saldoFinanceiro: v.saldoFinanceiro,
    totalGeral: totalGeral,
    codigo_material: v.codigo_material,
    almoxarifado: v.almoxarifado,
    organograma: v.organograma,
    data_inicial: p_data_inicial,
    data_final: p_data_final
  ]);
}

retornar fonte;