//url = 'https://contabil.betha.cloud/contabilidade/api/contabil/despesas-extras/'
//url = 'https://contabilidade.cloud.betha.com.br/contabilidade/api/contabil/despesas-extras/'
//url = 'https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/despesas-extras/'
url = 'https://con-api-rest.betha.cloud/contabilidade/api/contabil/despesas-extras/'
token = parametros.token.valor
user = parametros.user.valor
context = parametros.context.valor
imprimir "Token: $token | User-Acces: $user | App-Context: $context"

requisicaoClassificacao = Http.servico(url +"saldos-origens?apenasComSaldo=true&filter=");
requisicaoClassificacao.cabecalho('Authorization', 'Bearer '+token);
requisicaoClassificacao.cabecalho('user-access', user);
requisicaoClassificacao.cabecalho('app-context', context);
resposta = requisicaoClassificacao.GET();

se(resposta.sucesso()){
  respJson = resposta.json()
  imprimir "respJson: ${respJson}"
  classificacao = ""
  percorrer(respJson){ resp ->
    classificacao = resp.classificacao.id
    imprimir "Classificação: $classificacao - ${resp.classificacao.descricao}"
    percorrer(resp.recursos){ rec ->
      imprimir "Recurso: $rec"
      urlorigens = ""
      urlorigens = url + "classificacoes/" + classificacao + "/recursos/" + rec.recurso.id + "/sugestoes-descartes?offset={offset}&limit={limit}"
      requisicaoOrigem = Http.servico(urlorigens);
      requisicaoOrigem.cabecalho('Authorization', 'Bearer '+token);
      requisicaoOrigem.cabecalho('user-access', user);
      requisicaoOrigem.cabecalho('app-context', context);
      hasNext = true;
      offset = 0
      limit = 10
      
      percorrer(enquanto:{hasNext}){
        param = [offset: offset, limit: limit]
        imprimir "URL origem: $urlorigens Parametros: $param"
        resposta = requisicaoOrigem.GET(param); 
        respJson = resposta.json()
        hasNext = respJson.hasNext
        offset += limit 
        percorrer(respJson.content){ori ->
          imprimir "Origem: $ori"
          se (!ori.recursos){
            continuar()
          }
          imprimir "doc origem: "+ori.recursos.documentoOrigem[0]
          se (ori.recursos.documentoOrigem[0].data >= "2025-01-01"){
            continuar()
          }
          dados = [
            classificacao:  [
              id: ori.classificacao.id,
              tipoClassificacao: ori.classificacao.tipoClassificacao,
            ],
            origem: [
              id:   ori.recursos[0].id
            ],
            valor: ori.valor
          ]
          //imprimir dados
          //requisicaoPost = Http.servico(url + "descartes-origens-extras");
          requisicaoPost = Http.servico(url + "descartes-origens");
          requisicaoPost.cabecalho('Authorization', 'Bearer '+token);
          requisicaoPost.cabecalho('user-access', user);
          requisicaoPost.cabecalho('app-context', context);
          resposta = requisicaoPost.POST(dados, Http.JSON);
          imprimir 'LOG:'
          resposta.imprimir();
          imprimir '.'
        }
        
      }
      imprimir "-----"
    }
  }
  
}senao{
  resposta.imprimir();
}

/*
https://contabilidade.cloud.betha.com.br/contabilidade/api/contabil/despesas-extras/saldos-origens?apenasComSaldo=false&filter=
https://contabilidade.cloud.betha.com.br/contabilidade/api/contabil/despesas-extras/descartes-origens
https://contabilidade.cloud.betha.com.br/contabilidade/api/contabil/despesas-extras/classificacoes/eyJpZCI6NjkyNiwidGlwbyI6IlJFQ0VJVEFfRVhUUkEifQ%3D%3D/recursos/263086/sugestoes-descartes?filter=&limit=10&offset=0
*/
