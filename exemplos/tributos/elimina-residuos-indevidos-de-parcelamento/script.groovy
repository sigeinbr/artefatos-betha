dadosParcelamentos = Dados.tributos.v2.parcelamentos.busca(criterio: "situacao = 'ABERTO'")
percorrer (dadosParcelamentos) { parcelamento ->
  
  pagamento = Dados.tributos.v2.pagamentos.busca(criterio: " valorDiferenca != 0 and tipoLancamento = 'PARCELAMENTO' and parcela.parcelamento.id = $parcelamento.id")
  percorrer(pagamento){pgto ->
    
    se(pgto.parcela.dtVencimento >= pgto.dataPagamento){
      //imprimir pgto
      
      parcelas = Dados.tributos.v2.parcelamentos.parcelas.busca(criterio: "parcelaGeradaPorDiferencaPagamento = 'SIM' and nroParcela = $pgto.parcela.nroParcela and parcelamento.id = $pgto.parcela.parcelamento.id and situacao = 'ABERTO'")    
      percorrer (parcelas) { pa ->
        conteudo = [
          idIntegracao: "$pa.id Abertura",
          parcelamentosParcelas: [
            idGerado: [
              id: pa.id
            ],
            situacao: "PAGA"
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
        imprimir pa.nroParcela, pa.parcelamento.nroParcelamento
      }   
    }
  }
  
  quantidadeParcelasPagas = Dados.tributos.v2.parcelamentos.parcelas.busca(criterio: "parcelamento.id = $parcelamento.id and situacao = 'PAGA'").collect{it.id}.size()
  
  parcelaAberta = Dados.tributos.v2.parcelamentos.parcelas.busca(criterio: "parcelamento.id = $parcelamento.id and situacao in ('ABERTO','CANCELADA') and parcelaGeradaPorDiferencaPagamento = 'NAO'",primeiro:true)?:nulo
  
  se(quantidadeParcelasPagas >= parcelamento.qtdParcela && parcelaAberta == nulo){
    imprimir parcelamento
    
    conteudo = [
      idIntegracao: "$parcelamento.id",
      parcelamentos: [ 
        idGerado: [
          id: parcelamento.id
        ],
        situacao: "QUITADO"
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
    imprimir parcelamento
    suspender ""
  }
  
}
