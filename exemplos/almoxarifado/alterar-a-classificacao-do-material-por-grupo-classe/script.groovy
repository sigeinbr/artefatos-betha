pGrupo = parametros.grupo.selecionado.valor
pClasse = parametros.classe?.selecionado?.valor?:null
pClassificacao = parametros.classificacao.selecionado.valor

imprimir pClassificacao

fonteMateriais = Dados.compras.v1.materiais;
criterio = "grupo.id = $pGrupo"
se(pClasse != null){
  criterio += " and classe.id = $pClasse"
}
imprimir criterio

dadosMateriais = fonteMateriais.busca(criterio: criterio, campos: "id, grupo(id, descricao), classe(id, descricao), classificacao")

percorrer (dadosMateriais) { itemMateriais ->
  imprimir itemMateriais
  
  material = itemMateriais.id
  
  conteudo = [
    classificacao: [
      valor: pClassificacao,
      descricao: pClassificacao
    ]
  ]
  imprimir conteudo
  
  url = "https://services.compras.betha.cloud/compras-services/api/materiais/${material}";
  requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  requisicao = requisicao.PATCH(conteudo, Http.JSON);
  requisicao.imprimir()
}

imprimir "Foram alterados " + dadosMateriais.size() + " materiais."