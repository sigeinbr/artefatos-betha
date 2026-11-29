//siconfi = importar "siconfi_tabelas_2023"
siconfi = importar "siconfi_tabelas_2026"

Exercicio = parametros.Exercicio.valor
tipo = parametros.tipo.selecionado.valor

esquema = [
  Codigo: Esquema.caracter,
  situacao: Esquema.caracter,
];
fonte = Dados.dinamico.v2.novo(esquema);

listaReceita = siconfi.getListaReceitasSICONFI();
listaDespesa = siconfi.getListaDespesasSICONFI();
listaRecurso = siconfi.getListaRecursoSICONFI();
listaCO      = siconfi.getListaCOSICONFI();

situacao = "";
listaErro = []
listaDespesaLDO = []
listaReceitaLDO = []
listaRecursoLDO = []
listaCOLDO = []

se(tipo =='Despesas'){
  fonteDespesas = Dados.contabilidade.v1.ldo.despesas;
  filtroDespesas = "ldo.exercicio.ano = $Exercicio"
  dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas,campos: "natureza(numero), situacao").collect{it}
  
  listaDespesaLDO  = dadosDespesas.collect{it.natureza.numero}
  listaErro = listaDespesaLDO.findAll{!(it.esquerda(6) in listaDespesa.collect{it.esquerda(6)})}
  
  se(listaErro.size() > 0){
    codigo = listaErro.join(",").substituir("[","").substituir("]","")
    imprimir "Não é permitido inserir a Natureza de Despesa: $codigo, pois está em desacordo com as Detalhadas pela STN"
    percorrer(listaErro){ e ->
      fonte.inserirLinha([
        Codigo: e
      ]);
    }
  }senao{
      situacao = "Não foram encontradas inconsistências nas Despesas durante a execução desta validação.";
      fonte.inserirLinha([
        situacao: situacao
      ]);}
}
se(tipo == 'Receitas'){
  fonteDespesas = Dados.contabilidade.v1.ldo.receitas;
  filtroDespesas = "ldo.exercicio.ano = $Exercicio"
  dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas,campos: "natureza(numero), situacao").collect{it}
  //percorrer (dadosNaturezasDespesas){i ->
  //imprimir i}
  //criterio: filtroDespesas,
  
  listaReceitaLDO  = dadosDespesas.collect{it.natureza.numero}
  listaErro = listaReceitaLDO.findAll{!(it.esquerda(8) in listaReceita.collect{it.esquerda(8)})}

  se(listaErro.size() > 0){
    codigo = listaErro.join(",").substituir("[","").substituir("]","")
    imprimir "Não é permitido inserir a Natureza de Receita: $codigo, pois está em desacordo com as Detalhadas pela STN"
    percorrer(listaErro){ e ->
      fonte.inserirLinha([
        Codigo: e
      ]);
    }
  }senao{
      situacao = "Não foram encontradas inconsistências nas Receitas durante a execução desta validação.";
      fonte.inserirLinha([
        situacao: situacao
      ]);}
}

se(tipo == 'Recursos'){
  fonteDespesas = Dados.contabilidade.v1.ldo.recursos.despesas;
  filtroDespesas = "despesa.ldo.exercicio.ano = $Exercicio"
  dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas,campos: "recurso(numero)").collect{it}
  fonteReceitas = Dados.contabilidade.v1.ldo.recursos.receitas;
  filtroReceitas = "receita.ldo.exercicio.ano = $Exercicio"
  dadosReceitas = fonteReceitas.busca(criterio: filtroReceitas,campos: "recurso(numero)").collect{it}

  
  //percorrer (dadosNaturezasDespesas){i ->
  //imprimir i}
  //criterio: filtroDespesas,
  listaRecursoLDO  = dadosDespesas.collect{it.recurso.numero}
  listaRecursoLDO  += dadosReceitas.collect{it.recurso.numero}
  listaRecursoLDO = listaRecursoLDO.unique{it}
  
  listaErro = listaRecursoLDO.findAll{!(it.esquerda(4) in listaRecurso.collect{it.esquerda(4)})}

  se(listaErro.size() > 0){
    codigo = listaErro.join(",").substituir("[","").substituir("]","")
    imprimir "Não é permitido inserir a Recurso: $codigo, pois está em desacordo com as Detalhadas pela STN"
    percorrer(listaErro){ e ->
      fonte.inserirLinha([
        Codigo: e
      ]);
    }
  }senao{
      situacao = "Não foram encontradas inconsistências nos Recursos durante a execução desta validação.";
      fonte.inserirLinha([
        situacao: situacao
      ]);}
}
se(tipo == 'Acompanhamento da Execucao Orçamentaria'){
    imprimir 'AQUIIIII'
  fonteDespesas = Dados.contabilidade.v1.ldo.recursos.despesas;
  filtroDespesas = "despesa.ldo.exercicio.ano = $Exercicio"
  dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas,campos: "recurso(numero)").collect{it}
  fonteReceitas = Dados.contabilidade.v1.ldo.recursos.receitas;
  filtroReceitas = "receita.ldo.exercicio.ano = $Exercicio"
  dadosReceitas = fonteReceitas.busca(criterio: filtroReceitas,campos: "recurso(numero)").collect{it}
  //percorrer (dadosNaturezasDespesas){i ->
  //imprimir i}
  //criterio: filtroDespesas,
  
  listaCOLDO  = dadosDespesas.collect{it.recurso.numero}
  listaCOLDO  += dadosReceitas.collect{it.recurso.numero}
  listaCOLDO = listaCOLDO.unique{it}
  
  listaErro = listaCOLDO.findAll{!(it.subTexto(4,4) in listaCO.collect{it.esquerda(4)})}

  se(listaErro.size() > 0){
  
    codigo = listaErro.join(",").substituir("[","").substituir("]","")
    imprimir "Não é permitido inserir a Recurso: $codigo, pois está em desacordo com as Detalhadas pela STN"
    percorrer(listaErro){ e ->
      fonte.inserirLinha([
        Codigo: e
      ]);
    }
  }senao{
      situacao = "Não foram encontradas inconsistências nos Códigos de Acompanhamento da Execução Orçamentária - CO durante a execução desta validação.";
      fonte.inserirLinha([
        situacao: situacao
      ]);}
}


retornar fonte;





