esquema = [
  listaCodigoBarras: Esquema.lista(Esquema.objeto([
    idEspecificacao: Esquema.inteiro,
    codEspecificacao: Esquema.inteiro,
    descrEspecificacao: Esquema.caracter,
    codMaterial: Esquema.inteiro,
    descrMaterial: Esquema.caracter
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);
fonteEntradaMaterialItem = Dados.almoxarifado.v1.entradaMaterialItem;
fonteEntradaMaterial = Dados.almoxarifado.v1.entradaMaterial;

p_entradas = parametros.p_entradas.selecionados?:null;
p_material = parametros.p_material.valor?:null;
p_especificacao = parametros.p_especificacao.valor?:null;
p_quantidade = parametros.p_quantidade.valor?:null;

listaMateriais = [];

def insereItemLista = { idEspecificacao, codEspecificacao, descrEspecificacao, codMaterial, descrMaterial, quantidade ->
  for(i=0;i<quantidade;i++){
    listaMateriais.add([
      idEspecificacao: idEspecificacao,
      codEspecificacao: codEspecificacao,
      descrEspecificacao: descrEspecificacao,
      codMaterial: codMaterial,
      descrMaterial: descrMaterial,
      
    ]);
  }    
}

if(!p_entradas && !p_quantidade){
  suspender 'É obrigatório informar o parâmetro Entradas ou Quantidade do material. Para que seja definido o número de etiquetas a serem geradas!'
}

if(p_entradas){
  
  filtroEntradaMaterialItem = "entrada.id in (${p_entradas.join(',')})"
  
  dadosEntradaMaterialItem = fonteEntradaMaterialItem.busca(criterio: filtroEntradaMaterialItem, campos: "id, numeroItem, quantidadeItem, valorUnitario, valorTotal, materialEspecificacao(id, descricao, descricaoCompleta, codigoEspecificacao), material(descricao, id, codigoMaterial)")
  
  percorrer (dadosEntradaMaterialItem) { itemEntrada ->
    
    insereItemLista(
      itemEntrada.materialEspecificacao.id,
      itemEntrada.materialEspecificacao.codigoEspecificacao,
      itemEntrada.materialEspecificacao.descricao,
      itemEntrada.material.codigoMaterial,
      itemEntrada.material.descricao,
      itemEntrada.quantidadeItem,
    );
  }
}

if(p_especificacao){
  camposFonte = 'id, descricao, codigoEspecificacao, material(codigoMaterial, descricao)';
  criterioFonte = "id = ${p_especificacao}";
  ordenacaoFonte = 'material.descricao, codigoEspecificacao';
  
  fonteDados = Dados.almoxarifado.v1.materiais.especificacoes.busca(campos: camposFonte, criterio: criterioFonte, ordenacao: ordenacaoFonte);
  
  for (itemEspecificacao in fonteDados) {
    insereItemLista(
      itemEspecificacao.id,
      itemEspecificacao.codigoEspecificacao,
      itemEspecificacao.descricao,
      itemEspecificacao.material.codigoMaterial,
      itemEspecificacao.material.descricao,
      p_quantidade
    );
  }
}

if (listaMateriais){
  fonte.inserirLinha([
    listaCodigoBarras: listaMateriais
  ]);
}


retornar fonte;
