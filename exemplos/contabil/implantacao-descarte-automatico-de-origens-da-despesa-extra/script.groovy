lote = 0;
limiteLote = 50;
cont = 0;
conteudo = [];

authorization = "Bearer "+parametros.token.valor;
url = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/descartes-origens-extras"
requisicao = Http.servico(url);
requisicao.cabecalho('Authorization', authorization);
imprimir "URL: $url";

paramRetencao = parametros.retencao?.selecionado?.valor?:null;
paramExercicio = parametros.exercicio.valor;
paramEntidade = parametros.entidade?.selecionado?.valor?:null;
//paramRetencao = ("" + paramRetencao).expressao(~/[\[\]]/).substituirPor("")

fonteOrigemExtra = Dados.contabilidade.v1.origemExtra;

if(paramRetencao){
  filtroOrigemExtra = "idClassificacao = $paramRetencao and entidade.id = $paramEntidade"
}else{
 filtroOrigemExtra = "entidade.id = $paramEntidade"
}
dadosOrigemExtra = fonteOrigemExtra.busca(criterio: filtroOrigemExtra, campos: "entidade.id, classificacaoDespesaExtra.despesaExtra.id, exercicio.ano, data, idClassificacao, tipoClassificacao, recursoVinculo.id, valor")
/*
filtroOrigemExtra = "valor = 44.27 and recurso.id = 677225 and data = 2023-01-30"
dadosOrigemExtra = fonteOrigemExtra.busca(criterio: filtroOrigemExtra, campos: "classificacaoDespesaExtra.despesaExtra.id, exercicio.ano, data, idClassificacao, tipoClassificacao, recursoVinculo.id, valor")
*/
percorrer (dadosOrigemExtra) { itemOrigemExtra ->
  //imprimir itemOrigemExtra
  if(itemOrigemExtra.valor >= 0.01 && itemOrigemExtra.exercicio.ano < Numeros.numero(paramExercicio)) {
    //imprimir itemOrigemExtra.entidade.id
    conteudo += [
      idIntegracao: ''+lote,
      content: [
        exercicio: itemOrigemExtra.exercicio.ano,
        data: itemOrigemExtra.data.format("yyyy-MM-dd"),
        classificacao: [
          id: itemOrigemExtra.idClassificacao,
          tipoClassificacao: itemOrigemExtra.tipoClassificacao
        ],
        origem: [
          id: itemOrigemExtra.recursoVinculo.id
        ],
        valor: itemOrigemExtra.valor
      ]
    ]
    //imprimir conteudo
    lote++;
    cont++;
    
    if (cont == limiteLote) { 
      json = JSON.escrever(conteudo)
      imprimir json 
      resposta = requisicao.POST(conteudo, Http.JSON); 
      json = resposta.json()  
      imprimir json
      cont = 0;
      conteudo = [];
    }
  }
}
if (cont != 0) {
  json = JSON.escrever(conteudo)
  imprimir json 
  resposta = requisicao.POST(conteudo, Http.JSON);  
  json = resposta.json()  
  imprimir json
  cont = 0;
  conteudo = [];   
}
