//siconfi = importar "siconfi_tabelas_2023"
//siconfi = importar "siconfi_tabelas_2026"

siconfi = [:]

Exercicio = parametros.Exercicio.valor
tipo = parametros.tipo.selecionado.valor

if(Exercicio.toString() == "2027"){
  siconfi = importar "siconfi_tabelas_2027"
}else{
  siconfi = importar "siconfi_tabelas_2026"
}

esquema = [
  Codigo: Esquema.caracter,
  situacao: Esquema.caracter
]
fonte = Dados.dinamico.v2.novo(esquema)

listaReceita = siconfi.getListaReceitasSICONFI()
listaDespesa = siconfi.getListaDespesasSICONFI()
listaRecurso = siconfi.getListaRecursoSICONFI()
listaCO      = siconfi.getListaCOSICONFI()

listaErro = []
listaDespesaLOA = []
listaReceitaLOA = []
listaRecursoLOA = []
listaCOLOA = []

se(tipo == 'Despesas'){
  fonteDespesas = Dados.contabilidade.v1.loa.despesas
  filtroDespesas = "loa.exercicio.ano = $Exercicio"
  dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas, campos: "natureza(numero)").collect{it}?:[]

  // monta lista com segurança
  listaDespesaLOA = dadosDespesas.collect{it?.natureza?.numero?.toString()?:""}.findAll{it}?:[]
  // compara pelos 6 primeiros dígitos
  listaErro = listaDespesaLOA.findAll{!(it.esquerda(6) in listaDespesa.collect{it.esquerda(6)})}

  se(listaErro.size() > 0 /*&& listaErro != ","*/){
    codigo = listaErro.join(",").substituir("[","").substituir("]","")
    imprimir "Não é permitido inserir a Natureza de Despesa: $codigo, pois está em desacordo com as Detalhadas pela STN"
    percorrer(listaErro){ e ->
      fonte.inserirLinha([
        Codigo: e
      ]);
    }
  }senao{
    fonte.inserirLinha([
      situacao: "Não foram encontradas inconsistências nas Despesas durante a execução desta validação."
    ])
  }
}

se(tipo == 'Receitas'){
  fonteReceitas = Dados.contabilidade.v1.loa.receitas;
  filtroReceitas = "loa.exercicio.ano = $Exercicio"
  dadosReceitas = fonteReceitas.busca(criterio: filtroReceitas, campos: "natureza(numero)").collect{it}?:[]
  
  listaReceitaLOA = dadosReceitas.collect{it?.natureza?.numero?.toString() ?: ""}.findAll{it}
  // compara pelos 8 primeiros dígitos
  listaErro = listaReceitaLOA.findAll{!(it.esquerda(8) in listaReceita.collect{it.esquerda(8)})}
  
  se(listaErro.size() > 0){
    codigo = listaErro.join(",")
    imprimir "Não é permitido inserir a Natureza de Receita: $codigo, pois está em desacordo com as Detalhadas pela STN"
    percorrer(listaErro){ e ->
      fonte.inserirLinha([
        Codigo: e
      ])
    }
  }senao{
    fonte.inserirLinha([
      situacao: "Não foram encontradas inconsistências nas Receitas durante a execução desta validação."
    ]);}
}

se(tipo == 'Recursos'){
  fonteDespesas = Dados.contabilidade.v1.loa.recursosDespesas
  filtroDespesas = "despesa.loa.exercicio.ano = $Exercicio"
  dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas,campos: "detalhe.recurso.numero").collect{it}?:[]
  
  fonteReceitas = Dados.contabilidade.v1.loa.recursosReceitas
  filtroReceitas = "receita.loa.exercicio.ano  = $Exercicio"
  dadosReceitas = fonteReceitas.busca(criterio: filtroReceitas,campos: "detalhe.recurso.numero").collect{it}?:[]
  
  listaRecursoLOA  = dadosDespesas.collect{it.detalhe.recurso.numero}
  listaRecursoLOA  += dadosReceitas.collect{it.detalhe.recurso.numero}
  listaRecursoLOA = listaRecursoLOA.unique{it}
  
  listaErro = listaRecursoLOA.findAll{!(it.esquerda(4) in listaRecurso.collect{it.esquerda(4)})}
  
  se(listaErro.size() > 0){
    codigo = listaErro.join(",")
    imprimir "Não é permitido inserir a Recurso: $codigo, pois está em desacordo com as Detalhadas pela STN"
    percorrer(listaErro){ e ->
      fonte.inserirLinha([
        Codigo: e
      ])
    }
  }senao{
    fonte.inserirLinha([
      situacao: "Não foram encontradas inconsistências nos Recursos durante a execução desta validação."
    ]);}
}

se(tipo == 'Acompanhamento da Execucao Orçamentaria'){
  fonteDespesas = Dados.contabilidade.v1.loa.recursosDespesas
  filtroDespesas = "despesa.loa.exercicio.ano = $Exercicio"
  dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas, campos: "detalhe.recurso.numero").collect{it}?:[]
  
  fonteReceitas = Dados.contabilidade.v1.loa.recursosReceitas
  filtroReceitas = "receita.loa.exercicio.ano  = $Exercicio"
  dadosReceitas = fonteReceitas.busca(criterio: filtroReceitas, campos: "detalhe.recurso.numero").collect{it}?:[]
  
  listaCOLOA  = dadosDespesas.collect{it.detalhe.recurso.numero}
  listaCOLOA  += dadosReceitas.collect{it.detalhe.recurso.numero}
  listaCOLOA = listaCOLOA.unique{it}
  
  listaErro = listaCOLOA.findAll{!(it.subTexto(4,4) in listaCO.collect{it.esquerda(4)})}

  se(listaErro.size() > 0){
    
    codigo = listaErro.join(",")
    imprimir "Não é permitido inserir o Recurso: $codigo, pois está em desacordo com as Detalhadas pela STN"
    percorrer(listaErro){ e ->
      fonte.inserirLinha([
        Codigo: e
      ]);
    }
  }senao{
    fonte.inserirLinha([
     situacao: "Não foram encontradas inconsistências nos Códigos de Acompanhamento da Execução Orçamentária - CO durante a execução desta validação."
    ])
  }
}

retornar fonte