//Criado pelo técnico pedro.correa em 13/12/2024 para ajudar na migração do compras

//meu objetivo com este código é simular as ações de tela que aprova solicitações que estejam aguardando aprovação
//porém diferente do botão de tela, quero fazer isso em massa
//notei que o botão de aprovar na tela chama 2 APIs diferentes, não sei a API quantidade-aprovar-vazio realmente é importante
//mas estou colocando ela, só por desencargo de conciência, e como eu imagino que uma API dependa da outra, fiz uma lógica
//onde a API de aprovar só seja chamada se a requisição da API quantidade-aprovar-vazio tenha sucesso

fonteS = Dados.compras.v1.solicitacoes;

dadosS = fonteS.busca(campos: "id", criterio:"entidade.id = 11318 and status = 'AGUARDANDO_APROVACAO'")

percorrer (dadosS) { is ->
  url1 = "https://api.compras.betha.cloud/compras/api/solicitacoes/quantidade-aprovar-vazio"
  requisicao1 = Http.servico(url1)
  					.cabecalho("Authorization",parametros.token.valor)
  					.cabecalho("App-Context",parametros.appContext.valor)
  					.cabecalho("User-Access",parametros.userAccess.valor)
  					.cabecalho("Content-Type","application/json;chartset=utf-8")
  requisicao1 = requisicao1.POST(is.id,Http.JSON)
                               
  se(requisicao1.codigo() == 200){
    url2 = "https://api.compras.betha.cloud/compras/api/solicitacoes/${is.id}/aprovar"
    requisicao2 = Http.servico(url2)
  					.cabecalho("Authorization",parametros.token.valor)
  					.cabecalho("App-Context",parametros.appContext.valor)
  					.cabecalho("User-Access",parametros.userAccess.valor)
  					.cabecalho("Content-Type","application/json;chartset=utf-8")
    requisicao2 = requisicao2.POST([],Http.JSON)
    
    se(!(requisicao2.codigo() == 200)){
      suspender("Falha na requisição 2: Código: ${requisicao2.codigo()} / Mensagem: ${requisicao2.conteudo()}")
    }
  }senao{
    suspender("Falha na requisição 1: Código: ${requisicao1.codigo()} / Mensagem: ${requisicao1.conteudo()}")
  }
}