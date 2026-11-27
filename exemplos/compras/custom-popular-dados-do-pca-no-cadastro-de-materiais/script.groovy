//Editado por pedro.correa em 30/03/2026 com base no ticket 64591, adicionando filtro por entidade do PCA e por exercício do PCA

def mapaGrupo = [:]
def mapaClasse = [:]
def mapaMateriaisPCA = [:]

pValidarTipoObjeto = parametros.pValidarTipoObjeto.selecionado.valor
pMaterial = parametros.pMaterial.selecionados?.valor
pEntidadePCA = parametros.pEntidadePCA.selecionados?.valor
pExercicioPCA = parametros.pExercicioPCA?.valor
pToken = parametros.pToken.valor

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

//caso o usuário tiver preenchido algum destes parâmetros, usarei eles para filtrar o PCA para buscar os itens do DFD
se((pEntidadePCA?:false) || (pExercicioPCA?:false)){
  criterioPCA = ""

  se(pExercicioPCA?:false){
    criterioPCA = "parametroExercicio.exercicio = $pExercicioPCA"
  }
  
  fontePCA = Dados.compras.v1.planoContratacaoAnual;
  dadosPCA = fontePCA.busca(campos: "id, entidade.id", criterio:criterioPCA)
  
  se(pEntidadePCA?:false){
    dadosPCA = dadosPCA.findAll{it.entidade.id.toString() in pEntidadePCA.collect{a -> a.toString()}}
    imprimir "$pEntidadePCA => ${dadosPCA.size()}"
  }
  
  percorrer (dadosPCA) { pca ->
    fonteIDFD = Dados.compras.v1.documentoFormalizacaoDemanda.itens;
    camposIDFD = "materialEspecificacao(material(id))"
    dadosIDFD = fonteIDFD.busca(campos:camposIDFD, criterio:"pca.id = $pca.id")
    
    percorrer (dadosIDFD) { idfdi ->
      mapaMateriaisPCA[idfdi.materialEspecificacao.material.id] = idfdi.materialEspecificacao.material.id
    }
  }
}

//buscando materiais
criterioMateriais = "tipoMaterial != 'PERMANENTE'"

if(pMaterial){
  criterioMateriais += " and id in (${pMaterial.join(', ')})"
}

camposMateriais = "tipoMaterial, id, classe.id, classe.descricao, grupo.descricao, grupo.id, codigoMaterial"
dadosMateriais = fonteMateriais.busca(campos:camposMateriais, criterio:criterioMateriais)

percorrer(dadosMateriais){ itemMateriais ->
  //se foi filtrado para trazer apenas itens de DFDs, eu filtro só os materiais que estão nos DFDs filtrados
  se((pEntidadePCA?:false) || (pExercicioPCA?:false)){
    se(!(mapaMateriaisPCA[itemMateriais.id]?:false)){
      continuar()
    }
  }
  
  categoriaPca = ''
  descricaoClassePca = null
  codigoClassePca = null
  codigoGrupoPca = null
  descricaoGrupoPca = null
  
  if(itemMateriais.tipoMaterial == "MATERIAL"){
    //categoriaPca = 'Material'
    descricaoClassePca = itemMateriais.classe.descricao
    codigoClassePca = mapaClasse[itemMateriais.classe.id].codigo
  }else{
    //categoriaPca = 'Serviço'
    codigoGrupoPca = mapaGrupo[itemMateriais.grupo.id].codigo  
    descricaoGrupoPca = itemMateriais.grupo.descricao        
  }
  
  jsonEnvio = [
    "catalogoUtilizadoPca": [
      "valor": 'OUTROS', 
      "descricao": 'Outros'
    ],
    "categoriaPca": getCategoriaPca(itemMateriais.id, itemMateriais.tipoMaterial),
    "codigoGrupoPca": codigoGrupoPca.toString(),
    "descricaoGrupoPca": descricaoGrupoPca,
    "codigoClassePca": codigoClassePca.toString(),
    "descricaoClassePca": descricaoClassePca 
  ]
  
  servico = Http.servico("https://services.compras.betha.cloud/compras-services/api/materiais/${itemMateriais.id}")
  conteudo = servico.cabecalho('Content-Type','application/json')
  .chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  .cabecalho('authorization','Bearer $pToken')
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
