parcelamentos = Dados.tributos.v2.parcelamentos.busca(criterio: "nroParcelamento = $parametros.codParcelamento.valor")

percorrer (parcelamentos) { p ->
  
  //Atualizando Parcelamento
  
  conteudo = [
    idIntegracao: "$p.id Abertura",
    parcelamentos: [ 
      idGerado: [
        id: p.id
      ],
      situacao: "ABERTO"
    ]
  ];
     
  imprimir JSON.escrever(conteudo);
  url = "https://tributos.betha.cloud/service-layer-tributos/api/parcelamentos"
  requisicao = Http.servico(url).chaveIntegracao(Variavel.token)
  requisicao = requisicao.PATCH(JSON.escrever(conteudo), Http.JSON)
  imprimir "envio => ${requisicao.codigo()} => ${requisicao.conteudo()}"
  se(!(requisicao.codigo() in 200..205)){
    imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
  }
  
  //Atualizando Parcelas
  
  parcelas = Dados.tributos.v2.parcelamentos.parcelas.busca(criterio: "parcelamento.id = $p.id and situacao = 'CANCELADA'")
  
  percorrer (parcelas) { pa ->
    conteudo = [
      idIntegracao: "$pa.id Abertura",
      parcelamentosParcelas: [
        idGerado: [
          id: pa.id
        ],
        situacao: "ABERTO"
      ]
    ];
    
    imprimir JSON.escrever(conteudo);
    url = "https://tributos.betha.cloud/service-layer-tributos/api/parcelamentosParcelas"
    requisicao = Http.servico(url).chaveIntegracao(Variavel.token)
    requisicao = requisicao.PATCH(JSON.escrever(conteudo), Http.JSON)
    imprimir "envio => ${requisicao.codigo()} => ${requisicao.conteudo()}"
    se(!(requisicao.codigo() in 200..205)){
      imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
    }
  }
  
  //Atualizando Dividas
  
  parcelamentoComposicao = Dados.tributos.v2.parcelamentos.composicoes.busca(criterio: "parcelamento.id = $p.id  and parcelamento.divida.id is not null")  
  percorrer (parcelamentoComposicao) { pc ->
    
    dividas = Dados.tributos.v2.dividas.busca(criterio: "id = $pc.divida.id and situacao = 'ABERTO'")    
    percorrer (dividas) { d ->     
      
      conteudo = [
        idIntegracao: "$pc.id Abertura",
        dividas: [
          idGerado: [
            id: d.id
          ],
          situacaoDivida: "PARCELADA"
        ]
      ];
      
      imprimir JSON.escrever(conteudo);
      url = "https://tributos.betha.cloud/service-layer-tributos/api/dividas"
      requisicao = Http.servico(url).chaveIntegracao(Variavel.token)
      requisicao = requisicao.PATCH(JSON.escrever(conteudo), Http.JSON)
      imprimir "envio => ${requisicao.codigo()} => ${requisicao.conteudo()}"
      se(!(requisicao.codigo() in 200..205)){
        imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
      }
    }
    
  }
}

