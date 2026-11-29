
utilitarios = Scripts.utilitarios_contabil_cloud.importar();


// Parâmentros//
exercicio = parametros.data_ini.valor.formatar("yyyy");
entidade = parametros.entidade?.selecionados?:"";
data_ini = parametros.data_ini.valor.formatar("yyyy-MM-dd");
data_fim = parametros.data_fim.valor.formatar("yyyy-MM-dd");
tipo =  parametros.tipo?.selecionado.valor?:"";
tipo2 =  parametros.tipo?.selecionado.descricao?:"";

imprimir exercicio

/*MONTAR ESQUEMA*/
esquema = [ 
  Dataliquidacao :  Esquema.caracter,
  DescricaoComprovante : Esquema.caracter,
  exercicio : Esquema.caracter,
  DataEmpenho : Esquema.caracter,
  NumeroEmpenho : Esquema.numero,
  NumeroLiquidacaoEmpenho : Esquema.numero,
  Valor : Esquema.numero,
  NumeroNF : Esquema.caracter,
  tipoNF : Esquema.caracter,
  Data : Esquema.caracter,
  DataAtestacao : Esquema.caracter, 
  Atestadores : Esquema.caracter,
  tipo2 : Esquema.caracter
   ]

entidade = (""+entidade).expressao(~/[\[\]]/).substituirPor("")
fonte = Dados.dinamico.v2.novo(esquema);

// FONTES
  fonteDados = Dados.contabilidade.v1.comprovantesLiquidacoes

  camposDados = "comprovanteVinculo.valor,comprovanteVinculo.comprovante.tipo.descricao,liquidacao.empenho.data,comprovanteVinculo.comprovante.tipo.tipoPadrao,liquidacao.entidade.id ,liquidacao.empenho.numero,liquidacao(id, data, valor, numeroCadastro(numero), empenho(despesa(organograma(numero)), numeroCadastro(numero))"
  camposDados += ",  camposAdicionais(padrao(cpfResponsavel1, cpfResponsavel2, cpfResponsavel3))), comprovanteVinculo(comprovante(numero, serie, data, valor,camposAdicionais(padrao(dataAtestacao))))"
  criterioDados = "liquidacao.exercicio.ano = $exercicio and liquidacao.entidade.id = $entidade and liquidacao.data >= $data_ini and liquidacao.data <= $data_fim and liquidacao.empenho.exercicio.ano = $exercicio"
  
se (tipo == "NOTA_FISCAL"){
criterioDados += " and comprovanteVinculo.comprovante.tipo.tipoPadrao = 'NOTA_FISCAL'"
}

se (tipo == "OUTROS"){
criterioDados += " and comprovanteVinculo.comprovante.tipo.tipoPadrao != 'NOTA_FISCAL'"
}
  dadosBusca = fonteDados.busca(campos: camposDados, criterio: criterioDados)

mapaLiquidacao = [:]

percorrer (dadosBusca) { v ->
imprimir v
  chave = [liq:v.liquidacao.empenho.numero,
           entidade:v.liquidacao.entidade.id,
           empenho: v.liquidacao.empenho.numeroCadastro.numero,
           comprovante:v.comprovanteVinculo.comprovante.numero
          ]
  
  
  Atestadores = []
  cpfAtestador1 = v.liquidacao.camposAdicionais?.padrao?.cpfAtestador1?:""
  se (cpfAtestador1 != "") { Atestadores << [CPF: cpfAtestador1] }
  cpfAtestador2 = v.liquidacao.camposAdicionais?.padrao?.cpfAtestador2?:""
  se (cpfAtestador2 != "") { Atestadores << [CPF: cpfAtestador2] }
  cpfAtestador3 = v.liquidacao.camposAdicionais?.padrao?.cpfAtestador3?:""
  se (cpfAtestador3 != "") { Atestadores << [CPF: cpfAtestador3] }
  
  
  se(!mapaLiquidacao[chave]){
    mapaLiquidacao[chave] = [ 
      DataEmpenho: v.liquidacao.empenho.data.formatar("dd/MM/yyyy"),
      DescricaoComprovante: v.comprovanteVinculo.comprovante.tipo.descricao,
      NumeroEmpenho: v.liquidacao.empenho.numeroCadastro.numero,
      NumeroLiquidacaoEmpenho: v.liquidacao.numeroCadastro.numero,
      Dataliquidacao: v.liquidacao.data.formatar("dd/MM/yyyy"),
      NumeroNF: v.comprovanteVinculo.comprovante.numero,
      tipoNF: v.comprovanteVinculo.comprovante.tipo.tipoPadrao,
      Data: v.comprovanteVinculo.comprovante.data?.formatar("dd/MM/yyyy")?:"",
      DataAtestacao: (v.comprovanteVinculo?.comprovante?.camposAdicionais?.padrao?.dataAtestacao?:v.liquidacao.data).formatar("dd/MM/yyyy"), 
      Valor: v.comprovanteVinculo.valor,
      Atestadores: Atestadores
    ]
  }senao{
      mapaLiquidacao[chave].Valor += v.comprovanteVinculo.valor
  
  }
  imprimir v
 
}

imprimir "mapaLiquidacao"
mapaLiquidacao.each{k,v ->
  imprimir "$k -> $v"
  
fonte.inserirLinha([  
  
  
  NumeroEmpenho: v.NumeroEmpenho,
  DataEmpenho: v.DataEmpenho,
  NumeroLiquidacaoEmpenho: v.NumeroLiquidacaoEmpenho,
  Dataliquidacao: v.Dataliquidacao,
  NumeroNF: v.NumeroNF,
  tipoNF: v.tipoNF,
  Data: v.Data,
  DataAtestacao: v.DataAtestacao, 
  Valor: v.Valor,
  Atestadores: v.Atestadores,
  tipo2: tipo2,
  exercicio: exercicio,
  DescricaoComprovante: v.DescricaoComprovante
  
  ]);

}








retornar fonte;