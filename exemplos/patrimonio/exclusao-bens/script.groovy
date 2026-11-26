/*fonteBens = Dados.patrimonio.v1.bens;
//filtroBens = "entidade.id = $entidade and situacaoBem = \'EM_USO\'"
filtroBens = "entidade.id = 203 and numeroRegistro >= 457"
dadosBens = fonteBens.busca(criterio: filtroBens, campos: "id", ordenacao:"id desc")
//entidade(id),tipoBem(id), grupoBem(id), especieBem(id), tipoAquisicao(id), estadoConservacao(id), id, descricao, dataInclusao, dataAquisicao, consomeCombustivel, situacaoBem"
percorrer (dadosBens) { itemBens ->
  imprimir itemBens
  
  imprimir "vou desfazer tombamento -> $itemBens.id"
  urldesfazer = "https://services.patrimonio.betha.cloud/patrimonio-services/api/bens/$itemBens.id/desfazerTombamento"
  requisicao = Http.servico(urldesfazer);
  requisicao.cabecalho('Authorization', 'Bearer <REDIGIDO>');
  requisicao.cabecalho('Content-Type', "application/json");
  requisicao.cabecalho('app-context', 'eyJleGVyY2ljaW8iOnsidmFsdWUiOjIwMjUsImluc3VsYXRpb24iOmZhbHNlfX0=');
  requisicao.cabecalho('user-access', '<REDIGIDO>');
  requisicao = requisicao.POST('', Http.JSON);
  requisicao.imprimir();
}*/

/*criterio = "entidade.id = 203 and numeroRegistro >= 457"

fonteBens = Dados.patrimonio.v1.bens;
dadosBens = fonteBens.busca(criterio: criterio, campos: "id, entidade(id)").collect{it}

percorrer (dadosBens) { m ->
  imprimir m
  
  url = ""
  url = "https://services.patrimonio.betha.cloud/patrimonio-services/api/bens/${m.id}"
  
  delete = Http.servico(url).cabecalho("Authorization","Bearer <REDIGIDO>")
  delete = delete.DELETE()
  
  se(!(delete.codigo() in 200..205)){
    imprimir "${delete.codigo()} == ${delete.conteudo()}"
  }
}*/

arquivo = Arquivo.novo('arquivo.csv', 'csv')

arquivo.escrever("NumeroRegistro|Descrição|NumeroPlaca")
arquivo.novaLinha()

fonteBens = Dados.patrimonio.v1.bens;

filtroBens = "entidade.id = 203"

dadosBens = fonteBens.busca(criterio: filtroBens,campos: "id, numeroRegistro, descricao, numeroPlaca",ordenacao: "numeroRegistro asc")

percorrer (dadosBens) { itemBens ->
imprimir itemBens
  
  
arquivo.escrever("'$itemBens.numeroRegistro'|'$itemBens.descricao'|'$itemBens.numeroPlaca'")
arquivo.novaLinha()

}

Resultado.arquivo(arquivo)

