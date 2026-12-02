  
  conteudo = [
    idIntegracao: "$k",
    certidoesITBI: [
      idGerado: [
        id: k
      ],
      idBairroEndereco: 2092517
    ]
  ];
  
  imprimir JSON.escrever(conteudo);
  url = "https://tributos.betha.cloud/service-layer-tributos/api/certidoesITBI"
  requisicao = Http.servico(url).chaveIntegracao(Variavel.token)
  requisicao = requisicao.PATCH(JSON.escrever(conteudo), Http.JSON)
  
  se(!(requisicao.codigo() in 200..205)){
    imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
  }   