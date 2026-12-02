fonteImoveis = Dados.tributos.v2.imoveis;
filtroImoveis = "id in (${parametros.p_imoveis.selecionados.join(',')})"
dadosImoveis = fonteImoveis.busca(criterio: filtroImoveis)

Imovel = []

percorrer (dadosImoveis) { itemImoveis ->

  	Imovel << [
      
      idIntegracao: 'PATCH' + itemImoveis.id,
      imoveis: [
        idGerado: [
          id: itemImoveis.id
          ],
        situacao: 'REMEMBRADO'
        ]
      
      ]
}

se (Imovel.size()>0) {
  json = Http.servico("https://tributos.betha.cloud/service-layer-tributos/api/imoveis")
              .cabecalho('Authorization','Bearer ' + '<REDIGIDO>')
              .cabecalho('Content-Type','application/json')
              .PATCH(Imovel,Http.JSON);
  
  imprimir json.codigo() + ' - ' + json.conteudo()
  imprimir Imovel
  
}

