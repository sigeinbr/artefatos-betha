logradouros = Dados.tributos.v2.logradouros.busca(criterio:"cep not like '%000'",ordenacao: "codigo asc")

percorrer (logradouros) { l ->
  
  imprimir "rua codigo "+l.codigo
  cepCerto = "$l.cep"
  
  //imoveis
  imoveis = Dados.tributos.v2.imoveis.busca(criterio: "logradouro.id = $l.id and cep not in ('$cepCerto')")  
  percorrer (imoveis) { i ->
    conteudo = [
      idIntegracao: "$i.codigo",
      imoveis: [
        idGerado: [
          id: i.id
        ],
        cep: cepCerto
      ]
    ];
    
    imprimir JSON.escrever(conteudo);
    url = "https://tributos.betha.cloud/service-layer-tributos/api/imoveis"
    requisicao = Http.servico(url).chaveIntegracao(Variavel.token)
    requisicao = requisicao.PATCH(JSON.escrever(conteudo), Http.JSON)
    
    se(!(requisicao.codigo() in 200..205)){
      imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
    }    
  }
  
  //economicos
  economicos = Dados.tributos.v2.economicos.busca(criterio: "logradouro.id = $l.id and cep not in ('$cepCerto')")
  percorrer (economicos) { i ->
    
    conteudo = [
      idIntegracao: "$i.codigo",
      economicos: [
        idGerado: [
          id: i.id
        ],
        cep: cepCerto
      ]
    ];
    
    imprimir JSON.escrever(conteudo);
    url = "https://tributos.betha.cloud/service-layer-tributos/api/economicos"
    requisicao = Http.servico(url).chaveIntegracao(Variavel.token)
    requisicao = requisicao.PATCH(JSON.escrever(conteudo), Http.JSON)
    
    se(!(requisicao.codigo() in 200..205)){
      imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
    }
  }
  
  //contribuintesEnderecos
  contribuinteEnderecos = Dados.tributos.v2.contribuintes.enderecos.busca(criterio: "logradouro.id = $l.id and cep not in ('$cepCerto')")
  percorrer (contribuinteEnderecos) { i ->
    
    conteudo = [
      idIntegracao: "$i.id",
      pessoasEnderecos: [
        idGerado: [
          id: i.id
        ],
        cep: cepCerto
      ]
    ];
    
    imprimir JSON.escrever(conteudo);
    url = "https://tributos.betha.cloud/service-layer-tributos/api/pessoasEnderecos"
    requisicao = Http.servico(url).chaveIntegracao(Variavel.token)
    requisicao = requisicao.PATCH(JSON.escrever(conteudo), Http.JSON)
    
    se(!(requisicao.codigo() in 200..205)){
      imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
    }
  }  
}