

entidade = parametros.entidade.selecionado.valor;
exercicio = parametros.exercicio.valor;
context = parametros.context.valor;
authorization = parametros.authorization.valor;
useracess = parametros.useracess.valor;
token = "Bearer " + authorization; 


/*
context = 'eyJleGVyY2ljaW8iOjIwMjR9'
authorization = 'Bearer <REDIGIDO>'
useracess = 'lC7iRWMqWd76IwO4s7uY7A=='
*/

fonteSaldoInicialItem = Dados.contabilidade.v1.saldoInicialItem;
filtroSaldoInicialItem = "exercicio.ano = $exercicio and entidade.id = $entidade"

dadosSaldoInicialItem = fonteSaldoInicialItem.busca(criterio: filtroSaldoInicialItem,campos: "tipoSaldoInicial,configuracao(id, descricao), id")

percorrer (dadosSaldoInicialItem) {i->
  url = "https://esc-api-rest.betha.cloud/escrituracao/api/configuracoes-planos-contas/$i.configuracao.id/saldos-iniciais-itens/$i.id/inicia-escrituracao"
  teste = Http.servico(url).cabecalho('Authorization',token).cabecalho('App-Context',context).cabecalho('User-Access',useracess).PUT([])
  
  imprimir i

}