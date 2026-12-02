dadosDebitos =  Dados.tributos.v2.debitos.busca(criterio: "idImovel = 19728746 and ano = 2023 and unica = 'SIM'")
percorrer (dadosDebitos){ d ->

imprimir d    
  
  conteudo = [
    idIntegracao: "$d.id",
    guias: [
      idGerado: [
        id: d.id
      ],
      situacao: "ELIMINADA"
    ]
  ];
  
  imprimir JSON.escrever(conteudo);
  url = "https://tributos.betha.cloud/service-layer-tributos/api/guias"
  requisicao = Http.servico(url).chaveIntegracao(Variavel.token)
  requisicao = requisicao.PATCH(JSON.escrever(conteudo), Http.JSON)
  imprimir "envio => ${requisicao.codigo()} => ${requisicao.conteudo()}"
  se(!(requisicao.codigo() in 200..205)){
    imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
  }

}