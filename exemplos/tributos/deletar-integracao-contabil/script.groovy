fonte = Dados.tributos.v2.integracoesContabeis.busca(criterio: "identificacaoIntegracao = '$parametros.identificador.valor'")

percorrer (fonte) { i ->

  conteudo = [
    idIntegracao: "$i.id",
    integracoesContabeis: [
      idGerado: [
        id: i.id
      ]
    ]
  ];
  
  imprimir JSON.escrever(conteudo);
  
  url = "https://tributos.betha.cloud/service-layer-tributos/api/integracoesContabeis"
  requisicao = Http.servico(url).chaveIntegracao(Variavel.token)
  requisicao = requisicao.DELETE(JSON.escrever(conteudo), Http.JSON)
  imprimir "envio => ${requisicao.codigo()} => ${requisicao.conteudo()}"
  
  se(!(requisicao.codigo() in 200..205)){
    imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
  }
  
}