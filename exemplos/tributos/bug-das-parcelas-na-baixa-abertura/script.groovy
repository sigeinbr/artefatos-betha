parcelamentos = Dados.tributos.v2.parcelamentos.busca(criterio: "situacao = 'ABERTO'")

percorrer (parcelamentos) { p ->
  //Atualizando Parcelas
  
  parcelas = Dados.tributos.v2.parcelamentos.parcelas.busca(criterio: "parcelamento.id = $p.id")
  
  percorrer (parcelas) { pa ->
    
    pagamento = Dados.tributos.v2.pagamentos.busca(criterio: "parcela.parcelamento.id = $p.id and parcela.nroParcela = $pa.nroParcela")
    percorrer(pagamento){pgto ->
      
      conteudo = [
        idIntegracao: "$pgto.id",
        pagamentos: [
          idGerado: [
            id: pgto.id
          ],
          dhEstorno: "2026-09-08 23:23:23"
        ]
      ];
      
      imprimir JSON.escrever(conteudo);
      url = "https://tributos.betha.cloud/service-layer-tributos/api/pagamentos"
      requisicao = Http.servico(url).chaveIntegracao(Variavel.token)
      requisicao = requisicao.PATCH(JSON.escrever(conteudo), Http.JSON)
      imprimir "envio => ${requisicao.codigo()} => ${requisicao.conteudo()}"
      se(!(requisicao.codigo() in 200..205)){
        imprimir "ERRO => ${requisicao.codigo()} => ${requisicao.conteudo()}"
      }
    }
  }
}


