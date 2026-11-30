idSelecao = parametros.selecaoAvancada.selecionado
//matriculas = "'"+parametros.matriculas.valor.replaceAll(",","','")+"'"
matriculasSelecao = [23523,25866,24569,19333,12413,24140,12880,7636,28085,7662,25537,20541,13773,17860,7974,26171,26050,26304,12001,26034,12415,10675,21171,18722,20846,23100,25541,24054,27765,18369,18382,25782,20877,12588,7776,23119,21324,11156,11481,25236,23531,14648,25548,18421,23398,10503,21334,28156,27143,19481,18123,4756,11714,10616,11961,13001,12174,7606,27585,12368,20741,25276,13380,11191,13575,25208,20285,23953,26585]
  matriculas =[23523,25866,24569,19333,12413,24140,12880,7636,28085,7662,25537,20541,13773,17860,7974,26171,26050,26304,12001,26034,12415,10675,21171,18722,20846,23100,25541,24054,27765,18369,18382,25782,20877,12588,7776,23119,21324,11156,11481,25236,23531,14648,25548,18421,23398,10503,21334,28156,27143,19481,18123,4756,11714,10616,11961,13001,12174,7606,27585,12368,20741,25276,13380,11191,13575,25208,20285,23953,26585]
  percorrer(matriculasSelecao){ i ->
  matriculas << i.toString()
}
tipo = parametros.tipo.selecionado.valor.toInteger()
matriculasPost = []

if(tipo == 1) {
  criterioFolha = "" //"codigoMatricula.numero in ($matriculas)"
  
  dadosMatriculas = Dados.pessoal.v2.matriculas.busca(criterio: criterioFolha,campos: "id,codigoMatricula.numero")
  
  percorrer (dadosMatriculas) { i ->
    se(i.codigoMatricula.numero.toString() in matriculas){
      matriculasPost << ['id': i.id.toInteger()]
    }
  }
  se(matriculasPost.size() == 0){
    suspender "sem matriculas para gerar"
  }
} else {
  filtroOrganogramas = "numero in ($matriculas)"
  
  dadosOrganogramas = Dados.pessoal.v2.organogramas.busca(criterio: filtroOrganogramas,campos: "id")
  
  percorrer (dadosOrganogramas) { i ->
    matriculasPost << ['id': i.id.toInteger()]
  }
}


Post = []
dados = []
dadosTeste = []
pEndereco 	 = "https://pessoal.betha.cloud"
pServico 	 = "selecao-avancada"

pAutorizacao = parametros.token.valor

if(!pAutorizacao.toLowerCase().startsWith('bearer')){
  pAutorizacao = "bearer ${pAutorizacao}"
}
if(!pEndereco.toLowerCase().endsWith('/')){
  pEndereco = "${pEndereco}/"
}
url = "${pEndereco}service-layer/v1/api/${pServico}"
urlGet = "${pEndereco}service-layer/v1/api/${pServico}/$idSelecao"

requisicao = Http.servico(urlGet).cabecalho(['Authorization': "${pAutorizacao}"]).GET() 
resposta = requisicao.json()
Post << resposta

if(tipo == 1) {
  Post.each { item ->
    imprimir item
    item.remove('version')
    item['filtro']['tipoSelecaoMatricula'] = "INDIVIDUAL"
    item['filtro']['matriculas'] = []
    matriculasPost.each { j->
      item['filtro']['matriculas'] << j
    }
    item['filtro']['organogramas'] = []
  }
} else {
  Post.each { item ->
    item.remove('version')
    item['filtro']['organogramas'] = []
    matriculasPost.each { j->
      item['filtro']['organogramas'] << j
    }
    item['filtro']['matriculas'] = []
    item['filtro']['tipoSelecaoMatricula'] = null
  }
}
dados = [
  "idGerado": idSelecao,
  "conteudo": Post[0]
]   
dados = JSON.escrever([dados])
consulta = Http.servico(url).cabecalho('Authorization', pAutorizacao).POST(dados, Http.JSON)   
consulta.imprimir()
if(!consulta.sucesso()){
  consulta.imprimir()
  imprimir 'Não foi possível realizar a atualização!'
  suspender ""
} else {   
  imprimir "Registro atualizado com sucesso!"   
}