// Gera a definição da fonte de dados dinâmica
esquema = [
  codMaterial: Esquema.numero,
  descMaterial: Esquema.caracter,
  especMaterial: Esquema.caracter,
  codigoEspec: Esquema.numero,
  saldoFisico: Esquema.numero,
  quantidadeMinima: Esquema.numero,
  quantidadeMaxima: Esquema.numero,
  pontoReposicao: Esquema.numero,
  consumoMedio: Esquema.numero,
  localizacaoFisica: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

// Organiza os parâmetros recebidos;
p_almoxarifado = parametros.p_almoxarifado.selecionados.valor;
p_datafin = parametros.p_datafin?.valor?:nulo;
p_grupo = parametros.p_grupo?.selecionados?.valor?:nulo;
p_classe = parametros.p_classe?.selecionados?.valor?:nulo;
p_material = parametros.p_material?.selecionados.valor?:nulo;
p_saldo_zero = parametros.p_descSaldoZero?.selecionado.valor?:nulo;

ordem = 0;
totalGeral = 0;
mapaEspec = [:];
especifAnterior = 0;
almoxarifadoAnterior = 0;

// Configuração dos filtros obrigatórios das fontes que serão utilizadas neste relatório
p_almoxarifado = ("" + p_almoxarifado).expressao(~/[\[\]]/).substituirPor("");

if(p_datafin) { 
  parametroDhFinal= Datas.dataHora(p_datafin.ano, p_datafin.mes, p_datafin.dia, 23, 59);
}

if(p_classe) { 
  p_classe = ("" + p_classe).expressao(~/[\[\]]/).substituirPor("");
}

if(p_material) { 
  p_material = ("" + p_material).expressao(~/[\[\]]/).substituirPor("");
}

//Fontes que serão utilizadas no relatório
fMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
fPosicaoEstoque = Dados.almoxarifado.v1.posicaoEstoque;

//Informações que irão no cabeçalho do relatório
fonteEntidades = Dados.frotas.v1.entidades;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = itemEntidades?.cep ?: "";  
  entidade_telefone = itemEntidades?.telefone ?: "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}

//Buscando materiais da posição do estoque

camposPosicao = 'materialEspecificacao(id,codigoEspecificacao, descricao), material(descricao, codigoMaterial), almoxarifado(descricao), localizacaoFisica(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao, localizacaoFisicaPai(descricao)))))))), pontoReposicao, quantidadeMinima, quantidadeMaxima, consumoMedio';
ordenacaoPosicao = 'material.descricao, material.codigoMaterial';
criterioPosicao = "almoxarifado.id in ($p_almoxarifado)";

if(p_grupo) { 
  criterioPosicao += " and material.grupo.id in (${p_grupo.join(', ')})";
}

if(p_classe){
  criterioPosicao += " and material.classe.id in ($p_classe)";
}

if(p_material) { 
  criterioPosicao += " and material.id in ($p_material)";
}


buscaPosicao = fPosicaoEstoque.busca(campos: camposPosicao, criterio: criterioPosicao, ordenacao: ordenacaoPosicao);

//Buscando saldo do material no almxoarifado
camposMovimento = 'saldoFinanceiro, saldoFisico, almoxarifado(id),dataHoraMovimento';
ordenacaoMovimento = 'almoxarifado.id, dataHoraMovimento desc, dataHoraMovimento desc, dataCriacao desc, tipoMovimento desc, id desc';

for (itemPosicao in buscaPosicao) {
  idEspecificacao = itemPosicao.materialEspecificacao.id;
  
  if(especifAnterior == idEspecificacao){
    continue;
  }
  
  localizacaoFisica = getLocalizacaoFisica(itemPosicao.localizacaoFisica, itemPosicao.almoxarifado.descricao)
  codMaterial  =itemPosicao.material.codigoMaterial?:"";
  descrMaterial = itemPosicao.material.descricao?:"";
  quantidadeMinima = itemPosicao.quantidadeMinima
  quantidadeMaxima = itemPosicao.quantidadeMaxima
  pontoReposicao = itemPosicao.pontoReposicao
  consumoMedio = itemPosicao.consumoMedio
  especMaterial = ""
  codigoEspec = itemPosicao.materialEspecificacao.codigoEspecificacao
  sldFisico = 0

  if (parametros.p_mostrarEspec.selecionado.valor == 'SIM'){
    especMaterial = itemPosicao.materialEspecificacao.codigoEspecificacao +" - "+itemPosicao.materialEspecificacao.descricao
  }
  
  criteriosMovimento = criterioPosicao + " and materialEspecificacao.id = $idEspecificacao";
  
  if(p_datafin) { 
    criteriosMovimento += " and dataHoraMovimento <= '" + parametroDhFinal.formatar('yyyy-MM-dd HH:mm:ss') + "'";
  }

  grupo = [
    idEspecificacao: idEspecificacao
  ];
  
  buscaMovimento = fMovimentoAlmoxarifado.busca(campos: camposMovimento, criterio: criteriosMovimento, ordenacao: ordenacaoMovimento);
  
  for (itemMovimento in buscaMovimento) {

    idAlmoxarifado = itemMovimento.almoxarifado.id;
    
    if((almoxarifadoAnterior == idAlmoxarifado) && (especifAnterior == idEspecificacao)){
      continue;
    }
    almoxarifadoAnterior = idAlmoxarifado;
    especifAnterior = idEspecificacao;
    sldFisico = itemMovimento.saldoFisico;
    
    if(mapaEspec[grupo]){
      mapaEspec[grupo]['saldoFisico'] = mapaEspec[grupo].saldoFisico + sldFisico       
    } else {
      mapaEspec[grupo] = [
        codMaterial: codMaterial,
        descMaterial: descrMaterial,
        especMaterial: especMaterial,
        codigoEspec: codigoEspec,
        saldoFisico: sldFisico,
        quantidadeMinima: quantidadeMinima,
        quantidadeMaxima: quantidadeMaxima,
        pontoReposicao: pontoReposicao,
        consumoMedio: consumoMedio,
        localizacaoFisica: localizacaoFisica,
      ];
    }
  }
  
  
}
imprimir mapaEspec
mapaEspec.each { k, v ->
  if (!(p_saldo_zero == 'SIM' && v.saldoFisico == 0)) {
    
    ordem++;
    
    status = "TODOS"
    if (v.saldoFisico > v.quantidadeMaxima){
      status = "EXCESSO" 
    }else if (v.saldoFisico <= v.quantidadeMinima){

      status = "BAIXA"
    }else if (v.saldoFisico <= v.pontoReposicao && v.saldoFisico > v.quantidadeMinima){
      status = "RESSUPRIMENTO" 
    }
    
    if ((parametros.p_status.selecionado.valor == status) || (parametros.p_status.selecionado.valor == "TODOS")){
      
      fonte.inserirLinha([
        codMaterial: v.codMaterial,
        descMaterial: v.descMaterial,
        especMaterial: v.especMaterial,
        codigoEspec: v.codigoEspec,
        saldoFisico: v.saldoFisico,
        quantidadeMinima: v.quantidadeMinima,
        quantidadeMaxima: v.quantidadeMaxima,
        pontoReposicao: v.pontoReposicao,
        consumoMedio: v.consumoMedio,
        localizacaoFisica: v.localizacaoFisica,
        ordem: ordem,
        entidade_cnpj: entidade_cnpj,
        entidade_bairro: entidade_bairro,
        entidade_endereco: entidade_endereco,
        entidade_cep: entidade_cep,
        entidade_numero: entidade_numero,
        entidade_telefone: entidade_telefone,
        entidade_email: entidade_email,
        entidade_site: entidade_site,
        entidade_nomeEstado: entidade_nomeEstado,
        entidade_nomeMunicipio: entidade_nomeMunicipio,
      ]);
    }
  }
}

def getLocalizacaoFisica(listaLocalizacao, almoxarifado){
  
  localizacao = listaLocalizacao.descricao
  
  if(localizacao){
    
    nivel = "localizacaoFisicaPai"
    localizacaoAux = listaLocalizacao
  for(i = 0; i < 9 ;i++){
    
    localizacaoAux = localizacaoAux."${nivel}"    
    descricao = localizacaoAux.descricao
    
    if(!descricao){
     break
    }   
    localizacao = descricao + " > " + localizacao
      
  }
    
  }
  return localizacao
}

retornar fonte;