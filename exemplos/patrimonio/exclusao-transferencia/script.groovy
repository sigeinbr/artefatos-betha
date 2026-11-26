/*fonteTransferencias = Dados.patrimonio.v1.transferencias;
filtroTransferencias = "transferenica.entidade.id = 203 and dhTransferencia >= '2023-06-01 00:00:00' and dhTransferencia <= '2050-12-31 23:59:59'"
dadosTransferencias = fonteTransferencias.busca(criterio: filtroTransferencias, campos: "id, dhTransferencia, entidade(id)")

movimentos = dadosTransferencias
movimentos = movimentos.sort{it.dhTransferencia}.reverse()
imprimir movimentos

percorrer(movimentos) { m ->
  url = ""
  url = "https://services.patrimonio.betha.cloud/patrimonio-services/api/transferencia/${m.id}"
  
  delete = Http.servico(url).cabecalho("Authorization","bearer <REDIGIDO>")
  delete = delete.DELETE()
  
  se(!(delete.codigo() in 200..205)){
    suspender("${delete.codigo()} == ${delete.conteudo()}")
  }
}*/