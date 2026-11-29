
utilitarios = Scripts.utilitarios_contabil_cloud.importar();


// Parâmentros//
exercicio = parametros.data_ini.valor.formatar("yyyy");
entidade = parametros.entidade?.selecionados?:"";
data_ini = parametros.data_ini.valor.formatar("yyyy-MM-dd");
data_fim = parametros.data_fim.valor.formatar("yyyy-MM-dd");
tipo2 =  "Liquidacao Empenho Folha Pagamento";//parametros.tipo?.selecionado.descricao?:"";

imprimir exercicio

/*MONTAR ESQUEMA*/
esquema = [ 
  
      NumeroEmpenho: Esquema.numero,
      DataLiquidacao:  Esquema.caracter, 
      DataEmpenho:  Esquema.caracter,
      AnoEmpenho:  Esquema.caracter,
      NumeroLiquidacaoEmpenho: Esquema.numero,
      AnoReferencia: Esquema.caracter,
      MesReferencia: Esquema.caracter,
      Valor: Esquema.numero,
      Objeto:Esquema.caracter,
      AnoLiquidacaoDeEmpenho: Esquema.caracter,
      tipo2: Esquema.caracter

   ]

entidade = (""+entidade).expressao(~/[\[\]]/).substituirPor("")
fonte = Dados.dinamico.v2.novo(esquema);

// FONTES
  fonteDados = Dados.contabilidade.v1.liquidacoesEmpenhos
  camposDados = "entidade.id,numeroCadastro.numero, data, valor, especificacao"
  camposDados += ", empenho.identificador, empenho.despesa.organograma.numero, empenho.numeroCadastro.numero,empenho.data"
  camposDados += ", camposAdicionais(padrao(mesFolha, anoFolha))"
  criterioDados = "exercicio.ano = $exercicio and entidade.id = $entidade and data >= $data_ini and data <= $data_fim and empenho.exercicio.ano = $exercicio"
  criterioDados += " and empenho.identificador = 'FOLHA'"
  dadosBusca = fonteDados.busca(campos: camposDados, criterio: criterioDados)
mapaLiquidacao = [:]

  percorrer (dadosBusca) { v ->

  chave = [liq: v.numeroCadastro.numero,
           entidade: v.entidade.id
          ]
  
  se(!mapaLiquidacao[chave]){
    mapaLiquidacao[chave] = [ 
      NumeroEmpenho: v.empenho.numeroCadastro.numero,
      DataLiquidacao: v.data.formatar("dd/MM/yyyy"), 
      DataEmpenho: v.empenho.data.formatar("dd/MM/yyyy"),
      AnoEmpenho: exercicio,
      NumeroLiquidacaoEmpenho: v.numeroCadastro.numero,
      AnoReferencia: v.camposAdicionais?.padrao?.anoFolha?: "",
      MesReferencia: v.camposAdicionais?.padrao?.mesFolha?: "",
      Valor: v.valor,
      Objeto: (v.especificacao?:"Sem objeto definido").esquerda(200),
      AnoLiquidacaoDeEmpenho: exercicio
    ]
  }senao{
      mapaLiquidacao[chave].Valor += v.valor
  
  }
}

imprimir "mapaLiquidacao"
mapaLiquidacao.each{k,v ->
  imprimir "$k -> $v"
  
  fonte.inserirLinha([  

    NumeroEmpenho: v.NumeroEmpenho,
    DataLiquidacao: v.DataLiquidacao, 
    DataEmpenho: v.DataEmpenho,
    AnoEmpenho: exercicio,
    NumeroLiquidacaoEmpenho: v.NumeroLiquidacaoEmpenho,
    AnoReferencia: v.AnoReferencia,
    MesReferencia: v.MesReferencia,
    Valor: v.Valor,
    Objeto: v.Objeto,
    AnoLiquidacaoDeEmpenho: exercicio,
    tipo2: tipo2
    
  ]);

}








retornar fonte;