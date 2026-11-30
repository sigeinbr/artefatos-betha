auth = parametros.authorization.valor
se(!auth.contains('Bearer')){
  auth = "Bearer $auth"
}

fonteRemuneracoes = Dados.folha.v2.remuneracoes;

filtroRemuneracoes = "id = 27836516"

dadosRemuneracoes = fonteRemuneracoes.busca(criterio: filtroRemuneracoes,campos: "id, tipoProcessamento, matricula.id")

percorrer (dadosRemuneracoes) { r ->
  imprimir "R: $r"
  url = "https://pessoal.cloud.betha.com.br/service-layer/v1/api/folha/$r.id"  
  servico = Http.servico(url).cabecalho('Authorization', auth)
  conteudo = servico.GET().json()
  imprimir "Conteudo: $conteudo"
  idCalculo = conteudo.calculo.id
  idFolha = conteudo.id
  //DELETE FOLHA
  url = "https://pessoal.cloud.betha.com.br/service-layer/v1/api/folha"
  json = '[{ "idGerado": ' + idFolha +',"conteudo": {"id": '+ idFolha +'}}]'
  imprimir "JSON FOLHA: $json"
  
  imprimir "url folha: $url; Auth: $auth"
  imprimir "Json folha: $json"
  servico = Http.servico(url).cabecalho('Authorization', auth)
  resultado = servico.DELETE(json, Http.JSON)
  
  se(resultado.sucesso()){
    resultado.imprimir()
    //DELETE CALCULO
    url = "https://pessoal.cloud.betha.com.br/service-layer/v1/api/calculo-folha"
    json = '[{ "idGerado": ' + idCalculo +',"conteudo": {"id": '+ idCalculo +'}}]'
    imprimir "JSON CALCULO: $json"
    servico = Http.servico(url).cabecalho('Authorization', auth)
    resultado = servico.DELETE(json, Http.JSON)
    se(resultado.sucesso()){
      resultado.imprimir()
    }senao{
      imprimir "SEM SUCESSO CALCULO- " + resultado.conteudo()
    }
  }senao{
    imprimir "SEM SUCESSO FOLHA - "+ resultado.conteudo()
  }
  
}