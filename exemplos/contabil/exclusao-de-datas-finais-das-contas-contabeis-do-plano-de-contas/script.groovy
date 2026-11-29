// Pegando parâmetros
datainicial = parametros.dataInicial.valor.formatar('yyyy-MM-dd');
authorization = parametros.authorization.valor;
tipo  = parametros.tipo.selecionado.valor;

// Buscando contas contábeis
fonteContaContabil = Dados.contabilidade.v1.contaContabil;
filtroContaContabil = "dataVigenciaInicial >= $datainicial and tipo = '$tipo'"
dadosContaContabil = fonteContaContabil.busca(criterio: filtroContaContabil,campos: "id, dataVigenciaFinal, configuracao(id)").collect()
dadosContaContabil = dadosContaContabil.findAll{it.dataVigenciaFinal != nulo}

lote = []
percorrer (dadosContaContabil)  {i->
  url = "https://con-sl-rest.betha.cloud/contabil/service-layer/v2/api/contas-contabeis"
  resultado = Http.servico("$url/$i.id").cabecalho('Authorization',authorization).GET()
  resultado = JSON.ler(resultado.conteudo())
  resultado.content.dataVigenciaFinal = null
  resultado.idIntegracao = "$i.id"
  resultado.content.remove('id')
  resultado.content.remove('dataVigenciaFinal')
  resultado.content << [
    tipo: resultado.content.tipo.key
  ]
  
  //imprimir resultado
  lote << resultado
  imprimir "lote: $lote"
  se(lote.size() == 50 || (indice + 1) == dadosContaContabil.size()){
    imprimir JSON.escrever(lote)
    teste = Http.servico(url).cabecalho('Authorization',authorization).PUT(JSON.escrever(lote), Http.JSON)
    imprimir teste.conteudo()
    
    //    suspender()
    
    lote = []
  }
}

//18473094