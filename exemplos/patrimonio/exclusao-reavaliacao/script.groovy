/*fonteReavaliacao = Dados.patrimonio.v1.reavaliacao;
dadosReavaliacao = fonteReavaliacao.busca(campos: "id, dhReavaliacao, entidade(id)").collect{it}.findAll{it.entidade.id == 98 && it.dhReavaliacao >= Datas.dataHora(2015,12,30,00,00) && it.dhReavaliacao <= Datas.dataHora(2020,12,31,23,59)}

movimentos = dadosReavaliacao
movimentos = movimentos.sort{it.dhReavaliacao}.reverse()
imprimir movimentos

percorrer(movimentos) { m ->
  url = ""
  url = "https://patrimonio.betha.cloud/patrimonio-services/api/reavaliacoes/${m.id}"
  
  delete = Http.servico(url).cabecalho("Authorization","bearer <REDIGIDO>")
  delete = delete.DELETE()
  
  se(!(delete.codigo() in 200..205)){
    suspender("${delete.codigo()} == ${delete.conteudo()}")
  }
}*/