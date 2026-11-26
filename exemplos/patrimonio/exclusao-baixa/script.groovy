/*fonteBaixas = Dados.patrimonio.v1.baixas;
dadosBaixas = fonteBaixas.busca(criterio: "entidade.id = 203 and dhBaixa >= '2018-01-19 00:00:00' and dhBaixa <= '2025-12-31 23:59:59'", campos: "id, dhBaixa, entidade(id)").collect{it}

movimentos = dadosBaixas
movimentos = movimentos.sort{it.dhBaixa}.reverse()
imprimir movimentos

percorrer(movimentos) { m ->
  url = ""
  url = "https://services.patrimonio.betha.cloud/patrimonio-services/api/baixas/${m.id}"
  
  delete = Http.servico(url).cabecalho("Authorization","bearer <REDIGIDO>")
  delete = delete.DELETE()
  
  se(!(delete.codigo() in 200..205)){
    suspender("${delete.codigo()} == ${delete.conteudo()}")
  }
}*/