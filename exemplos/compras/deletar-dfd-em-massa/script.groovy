fonteDocumentoFormalizacaoDemanda = Dados.compras.v1.documentoFormalizacaoDemanda;
filtroDocumentoFormalizacaoDemanda = "entidadeGestora.id = 3663"
dadosDocumentoFormalizacaoDemanda = fonteDocumentoFormalizacaoDemanda.busca(criterio: filtroDocumentoFormalizacaoDemanda,campos: "id")

percorrer (dadosDocumentoFormalizacaoDemanda) { doc ->
  
  /*url = "https://services.compras.betha.cloud/compras-services/api/exercicios/2026/documento-formalizacao-demanda/${doc.id}"
  requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  requisicao = requisicao.DELETE()
  requisicao.conteudo()*/
}