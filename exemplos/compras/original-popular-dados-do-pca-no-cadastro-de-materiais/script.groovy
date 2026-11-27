def mapaGrupo = [:]
def mapaClasse = [:]

pValidarTipoObjeto = parametros.pValidarTipoObjeto.selecionado.valor
pMaterial = parametros.pMaterial.selecionados?.valor

fonteGrupos = Dados.compras.v1.grupos;
fonteClasses = Dados.compras.v1.classes;
fonteMateriais = Dados.compras.v1.materiais;
fonteItens = Dados.contratos.v1.contratacoes.itens;

dadosGrupos = fonteGrupos.busca(campos: "id, descricao",ordenacao: "id asc").eachWithIndex{ itemGrupos, idx ->
  chave = itemGrupos.id
  mapaGrupo[chave] = [
    codigo: idx + 1,
    descricao: itemGrupos.descricao     
  ]
}

dadosClasses = fonteClasses.busca(campos: "id, descricao",ordenacao: "id asc").eachWithIndex{ itemClasses, idx ->
  chave = itemClasses.id
  mapaClasse[chave] = [
    codigo: idx + 1,
    descricao: itemClasses.descricao     
  ]
}

mapMateriaisContratacoes = [:]
if(pValidarTipoObjeto.equals("S")){
  
  criterioItens = ""
  if(pMaterial){
    criterioItens = "material.id in (${pMaterial.join(', ')})"
  }
  
  dadosItens = fonteItens.busca(criterio: criterioItens, ordenacao: "dataHoraCriacao desc", campos: "material(id), contratacao(tipoObjeto(tipoObjeto))").each{ itemItens ->
    
    chave = itemItens.material.id
    
    if(!mapMateriaisContratacoes[chave]){
      mapMateriaisContratacoes[chave] = itemItens.contratacao.tipoObjeto.tipoObjeto
    }
  }
}

criterioMateriais = "tipoMaterial != 'PERMANENTE'"

if(pMaterial){
  criterioMateriais += " and id in (${pMaterial.join(', ')})"
}

imprimir 'criterioMateriais: ' + criterioMateriais

dadosMateriais = fonteMateriais.busca(criterio: criterioMateriais,campos: "tipoMaterial, id, classe.id,classe.descricao,grupo.descricao, grupo.id,codigoMaterial").each{ itemMateriais ->
  categoriaPca = ''
  descricaoClassePca = null
  codigoClassePca = null
  codigoGrupoPca = null
  descricaoGrupoPca = null
  
  imprimir itemMateriais.codigoMaterial
  
  if(itemMateriais.tipoMaterial == "MATERIAL"){
    //categoriaPca = 'Material'
    descricaoClassePca = itemMateriais.classe.descricao
    codigoClassePca = mapaClasse[itemMateriais.classe.id].codigo
  }else{
    //categoriaPca = 'Serviço'
    codigoGrupoPca = mapaGrupo[itemMateriais.grupo.id].codigo  
    descricaoGrupoPca = itemMateriais.grupo.descricao        
  }
  
  if(itemMateriais.tipoMaterial == "SERVICO"){
    jsonEnvio = [
      "catalogoUtilizadoPca": [
        "valor": 'OUTROS', 
        "descricao": 'Outros'
      ],
      "categoriaPca": getCategoriaPca(itemMateriais.id, itemMateriais.tipoMaterial),
      "codigoGrupoPca": codigoGrupoPca.toString(),
      "descricaoGrupoPca": descricaoGrupoPca,
      //"codigoClassePca": codigoClassePca.toString(),
      //"descricaoClassePca": descricaoClassePca 
    ]
  } else{
    jsonEnvio = [
      "catalogoUtilizadoPca": [
        "valor": 'OUTROS', 
        "descricao": 'Outros'
      ],
      "categoriaPca": getCategoriaPca(itemMateriais.id, itemMateriais.tipoMaterial),
      //"codigoGrupoPca": codigoGrupoPca.toString(),
      //"descricaoGrupoPca": descricaoGrupoPca,
      "codigoClassePca": codigoClassePca.toString(),
      "descricaoClassePca": descricaoClassePca 
    ]
  }
  
  imprimir jsonEnvio
  
  servico = Http.servico("https://services.compras.betha.cloud/compras-services/api/materiais/${itemMateriais.id}")
  conteudo = servico.cabecalho('Content-Type','application/json')
  .chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  //.cabecalho('authorization','Bearer <REDIGIDO>')
  .PATCH(jsonEnvio, Http.JSON)
  
  if(conteudo.sucesso()){
    imprimir "Material atualizado com sucesso: " + conteudo.conteudo()
  }else{
    imprimir "Erro ao atualizar material: ${conteudo.conteudo()}"
  }
  //suspender 'teste'
}

def getCategoriaPca(materialId, tipoMaterial){
  categoriaPca = [
    valor: tipoMaterial,
    descricao: tipoMaterial.equals("MATERIAL") ? "Material" : "Serviço",
  ]
  
  if(mapMateriaisContratacoes[materialId]){
    
    tipoObjeto = mapMateriaisContratacoes[materialId]
    
    switch(tipoObjeto){
      case "ALIENACAO": 
      categoriaPca = [
        valor: "ALIENACAO_CONCESSAO_PERMISSAO",
        descricao: "Alienação/Concessão/Permissão"
      ];break;
                            
      case "LOCACAO":
      categoriaPca = [
        valor: "LOCACAO_IMOVEIS",
        descricao: "Locação de Imóveis"
      ];break;
      
      case "PERMISSAO":
      categoriaPca = [
        valor: "ALIENACAO_CONCESSAO_PERMISSAO",
        descricao: "Alienação/Concessão/Permissão"
      ];break;
      
      case "OBRAS_SERVICOS":
      categoriaPca = [
        valor: "OBRAS_SERVIÇOS_ENGENHARIA",
        descricao: "Obras e Serviço de Engenharia"
      ];break;
      
      case "ALIENACAO":
      categoriaPca = [
        valor: "ALIENACAO_CONCESSAO_PERMISSAO",
        descricao: "Alienação/Concessão/Permissão"
      ];break;
      
      case "LOCACAO":
      categoriaPca = [
        valor: "LOCACAO_IMOVEIS",
        descricao: "Locação de Imóveis"
      ];break;
      
      case "LOCACAO_DIREITOS":
      categoriaPca = [
        valor: "LOCACAO_IMOVEIS",
        descricao: "Locação de Imóveis"
      ];break;
    }
  }
  
  return categoriaPca
}
