//Fonte desenvolvida por Arnaldo Pagani Junior - Central de Serviços
 
p_almoxarifado = parametros.almoxarifado?.selecionados?.valor?:nulo
p_data_inicial = parametros.data_inicial?.valor?:nulo
p_data_final = parametros.data_fim?.valor?:nulo
p_grupo = parametros.grupo?.selecionado?.valor?:nulo
p_classe = parametros.classe?.selecionados?.valor?:nulo
p_material = parametros.material?.selecionados?.valor?:nulo
p_saldo_zero = parametros.p_descSaldoZero?.selecionado?.valor?:nulo;
 
esquema = [
  codigo_material: Esquema.caracter,
  descMaterial: Esquema.caracter,
  descEspecif: Esquema.caracter,
  saldoFisico: Esquema.numero,  
  saldoFinanceiro: Esquema.numero,
  totalGeral: Esquema.numero,  
  almoxarifado: Esquema.caracter,  
  data_inicial: Esquema.caracter,
  data_final: Esquema.caracter,  
  unidadeMedida: Esquema.caracter
];
 
fonte = Dados.dinamico.v2.novo(esquema);
 
//---------------------------------------- MONTAGEM DO FILTRO COM OS PARAMETROS
filtroAlmoxarifado = ""
if(p_almoxarifado){ 
  p_almoxarifado = ("" + p_almoxarifado).expressao(~/[\[\]]/).substituirPor("");
  filtroAlmoxarifado += "almoxarifado.id in ($p_almoxarifado) and"
}
if(p_classe) { 
  p_classe = ("" + p_classe).expressao(~/[\[\]]/).substituirPor("")
  filtroAlmoxarifado += " material.classe.id in ($p_classe) and"
}
if(p_material) { 
  p_material = ("" + p_material).expressao(~/[\[\]]/).substituirPor("")
  filtroAlmoxarifado += " material.id in ($p_material) and"
}
if(p_grupo) { 
  filtroAlmoxarifado += " material.grupo.id = $p_grupo and"
}
if(p_data_inicial) { 
  data_inicial = p_data_inicial.format("yyyy-MM-dd'T'00:00:00")
}
if(p_data_final) { 
  data_final = p_data_final.format("yyyy-MM-dd'T'23:59:59")
}

//-------------------------------------- MONTAGEM DOS DADOS
 
totalGeral = 0;
especifAnterior = 0;
idAlmoxarifado = 0;
almoxarifadoAnterior = 0;
listaRetorno = []
 
if(filtroAlmoxarifado.size() > 0){
  filtroAlmoxarifado = filtroAlmoxarifado.esquerda(filtroAlmoxarifado.size() - 3)
}
fPosicaoEstoque = Dados.almoxarifado.v1.posicaoEstoque;
camposPosicao = 'materialEspecificacao(id), material.codigoMaterial,almoxarifado.id';
ordenacaoPosicao = 'material.codigoMaterial asc, material.descricao asc';
buscaPosicao = fPosicaoEstoque.busca(campos: camposPosicao, criterio: filtroAlmoxarifado, ordenacao: ordenacaoPosicao);
for(itemPosicao in buscaPosicao){
  
  fMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
  camposMovimento = 'dataHoraMovimento, material(codigoMaterial, descricao), materialEspecificacao(descricao, unidadeMedida(simbolo)), saldoFinanceiro, saldoFisico, almoxarifado(id), almoxarifado.descricao';
  ordenacaoMovimento = 'almoxarifado.id asc, dataHoraMovimento desc, dataCriacao desc, tipoMovimento desc, id desc';
  
  idEspecificacao = itemPosicao.materialEspecificacao.id;
  if(especifAnterior == idEspecificacao){
    continue
  }
  
  filtroMovimento = filtroAlmoxarifado.size()==0 ? "materialEspecificacao.id = $idEspecificacao": filtroAlmoxarifado + " and materialEspecificacao.id = $idEspecificacao";
  
  if(p_data_inicial) { 
    filtroMovimento += " and dataHoraMovimento >= $data_inicial"
  }
  
  if(p_data_final) { 
    filtroMovimento += " and dataHoraMovimento <= $data_final"
  }
  
  buscaMovimento = fMovimentoAlmoxarifado.busca(campos: camposMovimento, criterio: filtroMovimento, ordenacao: ordenacaoMovimento);
  for(itemMovimento in buscaMovimento){ 

    idAlmoxarifado = itemMovimento.almoxarifado.id
    if((especifAnterior == idEspecificacao) && (almoxarifadoAnterior == idAlmoxarifado)){
      continue
    } 
    
    almoxarifadoAnterior = idAlmoxarifado;
    especifAnterior = idEspecificacao;    
    codigo_material = itemPosicao.material.codigoMaterial
    descrMaterial = itemMovimento.material.descricao?:""
    descrEspecMaterial = itemMovimento.materialEspecificacao.descricao?:""
    unidMed = itemMovimento.materialEspecificacao.unidadeMedida.simbolo?:""
    sldFisico = itemMovimento.saldoFisico
    sldFinanceiro = itemMovimento.saldoFinanceiro
    almoxarifado = itemMovimento.almoxarifado.descricao
    
    listaRetorno << [
      descMaterial: descrMaterial,
      descEspecif: descrEspecMaterial,
      unidadeMedida: unidMed,
      saldoFisico: sldFisico,
      saldoFinanceiro: sldFinanceiro,
      codigo_material: codigo_material,
      almoxarifado: almoxarifado,
    ]
  }
}
 
listaRetorno.each { v ->  
  if (!(p_saldo_zero == 'SIM' && v.saldoFisico == 0)) {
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
      data_inicial: p_data_inicial,
      data_final: p_data_final
    ]);
  }
}
 
retornar fonte;