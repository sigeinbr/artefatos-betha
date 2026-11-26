/*fonteDepreciacoes = Dados.patrimonio.v1.depreciacoes;
dadosDepreciacoes = fonteDepreciacoes.busca(criterio: "id = 94422", campos: "id, dhDepreciacao, entidade(id)").collect{it}.findAll{it.entidade.id == 98}

movimentos = dadosDepreciacoes
movimentos = movimentos.sort{it.dhReavaliacao}.reverse()
imprimir movimentos

percorrer(movimentos) { m ->
  url = ""
  url = "https://patrimonio.betha.cloud/patrimonio-services/api/depreciacoes/94422"
  
  delete = Http.servico(url).cabecalho("Authorization","bearer <REDIGIDO>")
  delete = delete.DELETE()
  
  se(!(delete.codigo() in 200..205)){
    suspender("${delete.codigo()} == ${delete.conteudo()}")
  }
}*/