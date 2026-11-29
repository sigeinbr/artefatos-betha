//Parâmetros
authorization = parametros.authorization.valor;
appContext = parametros.appContext.valor;
userAccess = parametros.userAccess.valor;
entidade = parametros.entidade.selecionado.valor;
exercicio = parametros.exercicio.valor;

//Inicialização de Variáveis
mapaReceitas = [:];
url = "https://contabilidade.cloud.betha.com.br/contabilidade/api/receitas/desmembramento-receitas";

fonteRecursosReceitas = Dados.contabilidade.v1.loa.recursosReceitas;
criterioReceitas = "receita.entidade.id = $entidade and exercicio.ano = $exercicio";
camposReceitas = "receita(natureza(id)), detalhe(recurso(id), percentual)";
dadosRecursosReceitas = fonteRecursosReceitas.busca(criterio: criterioReceitas,campos: camposReceitas)

percorrer (dadosRecursosReceitas) { rec ->
  chave = [naturezaReceita: rec.receita.natureza.id];
  se(mapaReceitas[chave]){
    listaRecursos << [recurso:[id:rec.detalhe.recurso.id], percentual:rec.detalhe.percentual];
    mapaReceitas[chave].recursos << listaRecursos;
  }senao{
    listaRecursos = [];
    listaRecursos << [recurso:[id:rec.detalhe.recurso.id], percentual:rec.detalhe.percentual];
    mapaReceitas[chave] = [
      recursos: listaRecursos, 
      deducoes: []
    ];
  }
}
fonteRecursosDeducoesReceitas = Dados.contabilidade.v1.loa.recursosDeducoesReceitas;

criterioDeducao = "deducao.receita.entidade.id = $entidade and deducao.receita.loa.exercicio.ano = $exercicio"
camposDeducao = "deducao(id, detalhe(percentual,deducao(deducaoReceita(id))), receita(natureza(id))), detalhe(recurso(id), percentual)";
dadosRecursosDeducoesReceitas = fonteRecursosDeducoesReceitas.busca(criterio: criterioDeducao,campos: camposDeducao)

percorrer (dadosRecursosDeducoesReceitas) { deduRec ->
  chave = [
    naturezaReceita: deduRec.deducao.receita.natureza.id
  ];
  listaDeducaoRecursos = [];
  se(mapaReceitas[chave]){
    listaDeducaoRecursos << [recurso:[id:deduRec.detalhe.recurso.id], percentual:deduRec.detalhe.percentual];
    mapaReceitas[chave].deducoes << [deducao:[id: deduRec.deducao.detalhe.deducao.deducaoReceita.id], percentual: deduRec.deducao.detalhe.percentual, recursos:listaDeducaoRecursos];
  }
}

mapaReceitas.each{ k, v ->
  imprimir  "$k - $v"
  conteudo = [
    deducoes:v.deducoes,
    naturezaReceita:[id:k.naturezaReceita],
    recursos: v.recursos
  ]
  
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', authorization);
  requisicao.cabecalho('App-Context', appContext);
  requisicao.cabecalho('User-Access', userAccess);
  requisicao.cabecalho('Content-Type', "application/json");
  
  
  resposta = requisicao.POST(conteudo, Http.JSON);
  resposta.imprimir();
}
