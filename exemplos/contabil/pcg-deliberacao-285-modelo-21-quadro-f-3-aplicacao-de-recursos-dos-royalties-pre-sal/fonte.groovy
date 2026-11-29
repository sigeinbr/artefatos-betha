//Fonte Dinâmica - PCG (Deliberação 285) Modelo 21 - Quadro F.3 - Aplicação de Rcursos dos Royalties Pré-Sal
util = importar("sigein_util_contabil");

esquema = [
  exercicio: Esquema.caracter,
  municipio: Esquema.caracter,
  valorReceitas: Esquema.numero,
  valorDespesaEmpenhadaEducacao: Esquema.numero,
  valorDespesaLiquidadaEducacao: Esquema.numero, 
  valorDespesaPagaEducacao: Esquema.numero, 
  valorDespesaEmpenhadaSaude: Esquema.numero,
  valorDespesaLiquidadaSaude: Esquema.numero, 
  valorDespesaPagaSaude: Esquema.numero,
  responsavelElaboracaoNome: Esquema.caracter,
  responsavelElaboracaoMatricula: Esquema.caracter,
  responsavelElaboracaoCargo: Esquema.caracter,
  responsavelContabilNome: Esquema.caracter,
  responsavelContabilMatricula: Esquema.caracter,
  responsavelContabilCrc: Esquema.caracter,
  prefeitoNome: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema);

// Parametros 
exercicio = parametros.exercicio.valor;
responsavelElaboracao = parametros.responsavelElaboracao?.valor?:0;
responsavelContabil = parametros.responsavelContabil?.valor?:0;
prefeito = parametros.prefeito?.valor?:0;
imprimir "Parametros: exercicio = $exercicio, responsavelElaboracao = $responsavelElaboracao, responsavelContabil = $responsavelContabil, prefeito = $prefeito"

//Municipio
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
dadosEntidades = fonteEntidades.busca(campos: "municipio(nome)", primeiro:true)
municipio = dadosEntidades.municipio.nome;

//Assinaturas
responsavelElaboracaoNome = "";
responsavelElaboracaoMatricula = "";
responsavelElaboracaoCargo = "";
responsavelContabilNome = "";
responsavelContabilMatricula = "";
responsavelContabilCrc = "";
prefeitoNome = "";
se (responsavelElaboracao!=0){
  fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
  filtroResponsaveis = "id = $responsavelElaboracao"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "id, nome, camposAdicionais(padrao(matricula)), descricaoCargo")
  percorrer (dadosResponsaveis) { itemResponsaveis ->
    responsavelElaboracaoNome = itemResponsaveis.nome
    responsavelElaboracaoMatricula = itemResponsaveis.camposAdicionais?.padrao?.matricula?:""
    responsavelElaboracaoCargo = itemResponsaveis.descricaoCargo
  }
}
se (responsavelContabil!=0){
  fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
  filtroResponsaveis = "id = $responsavelContabil"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "id, nome, camposAdicionais(padrao(matricula)), registro")
  percorrer (dadosResponsaveis) { itemResponsaveis ->
    responsavelContabilNome = itemResponsaveis.nome
    responsavelContabilMatricula = itemResponsaveis.camposAdicionais?.padrao?.matricula?:""
    responsavelContabilCrc = itemResponsaveis.registro
  }
}
se (prefeito!=0){
  fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
  filtroResponsaveis = "id = $prefeito"
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "id, nome")
  percorrer (dadosResponsaveis) { itemResponsaveis ->
    prefeitoNome = itemResponsaveis.nome
  }
}

//Criação do mapa de retorno
mapaRelatorio = [:];
mapaRelatorio[0] = [valorReceitas: 0, valorDespesaEmpenhadaEducacao: 0, valorDespesaLiquidadaEducacao: 0, valorDespesaPagaEducacao: 0, valorDespesaEmpenhadaSaude: 0, valorDespesaLiquidadaSaude: 0, valorDespesaPagaSaude: 0];


listaRecursos = ['11400000','12400000']//Verificar os códigos do recurso ['11400000','12400000'], pois os mesmo não batem

mapaRecursos = util.getMapaRecursosComCampoAdicionalTCE(exercicio)
mapaRecursos = mapaRecursos.findAll{listaRecursos.contains(it.value.recursoTCE)}
//Trata para '0' caso mapaRecursos = vazio
listaRecursosFiltro = ["'0'"]
mapaRecursos.each{k,v ->
  //Adiciona a lista os numeros dos Recursos
  listaRecursosFiltro << "'$v.numero'"
}
//Trata a lista para ser usada no criterio " in() " na fonte de dados
listaRecursosFiltro = listaRecursosFiltro.join(",")
valorReceitas = 0

//Busca na Fonte Receita
fonteMovimentacaoContabilReceita = Dados.contabilidade.v1.movimentacaoContabilReceita;
filtroMovimentacaoContabilReceita = "exercicio.ano = $exercicio and recurso.numero in ($listaRecursosFiltro)";
camposMovimentacaoContabilReceita = "valorArrecadado, valorArrecadadoAnulado, valorArrecadadoDeducao, valorArrecadadoAnuladoDeducao,valorArrecadadoRetencaoTotal, valorAnuladoArrecadadoRetencaoTotal"
dadosMovimentacaoContabilReceita = fonteMovimentacaoContabilReceita.busca(criterio: filtroMovimentacaoContabilReceita, campos: camposMovimentacaoContabilReceita)

  percorrer (dadosMovimentacaoContabilReceita) { mov ->
    imprimir "movimentacaoContabilReceita"
  valorReceitas += (mov.valorArrecadado - mov.valorArrecadadoAnulado) - (mov.valorArrecadadoDeducao + mov.valorArrecadadoAnuladoDeducao) + (mov.valorArrecadadoRetencaoTotal - mov.valorAnuladoArrecadadoRetencaoTotal)

}

//Busca na Fonte Empenho Saúde
fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
filtroMovimentacaoContabilEmpenho = "exercicio.ano = $exercicio and empenho.exercicio = $exercicio and funcao.numero = 10"
camposMovimentacaoContabilEmpenho = "empenho.recursoVinculo.recurso.camposAdicionais.padrao.recursos_tce, empenho.recursoVinculo.recurso.descricao, naturezaDespesaEmpenho.numero, valorEmpenhadoBruto, valorEmpenhadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado"
dadosMovimentacaoContabilEmpenho = fonteMovimentacaoContabilEmpenho.busca(criterio: filtroMovimentacaoContabilEmpenho,campos: camposMovimentacaoContabilEmpenho)

percorrer (dadosMovimentacaoContabilEmpenho) { mov ->
  //imprimir "movimentacaoContabilEmpenho"
  recursoTCE = mov.empenho.recursoVinculo.recurso?.camposAdicionais?.padrao?.recursos_tce?:"";

  if(listaRecursos.contains(recursoTCE)){

    empenhado = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    liquidado = mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado;
    pago = mov.valorBaixadoBruto - mov.valorBaixadoAnulado + mov.valorRetidoBruto - mov.valorRetidoAnulado;
    mapaRelatorio[0].valorDespesaEmpenhadaEducacao += empenhado;
    mapaRelatorio[0].valorDespesaLiquidadaEducacao += liquidado;
    mapaRelatorio[0].valorDespesaPagaEducacao += pago;
  }
}

//Busca na Fonte Empenho Educação
fonteMovimentacaoContabilEmpenho = Dados.contabilidade.v1.movimentacaoContabilEmpenho;
filtroMovimentacaoContabilEmpenho = "exercicio.ano = $exercicio and empenho.exercicio = $exercicio and funcao.numero = 12"
camposMovimentacaoContabilEmpenho = "empenho.recursoVinculo.recurso.camposAdicionais.padrao.recursos_tce, empenho.recursoVinculo.recurso.descricao, naturezaDespesaEmpenho.numero, valorEmpenhadoBruto, valorEmpenhadoAnulado, valorLiquidadoBruto, valorLiquidadoAnulado, valorBaixadoBruto, valorBaixadoAnulado, valorRetidoBruto, valorRetidoAnulado"
dadosMovimentacaoContabilEmpenho = fonteMovimentacaoContabilEmpenho.busca(criterio: filtroMovimentacaoContabilEmpenho,campos: camposMovimentacaoContabilEmpenho)

percorrer (dadosMovimentacaoContabilEmpenho) { mov ->
  //imprimir "movimentacaoContabilEmpenho2"
  recursoTCE = mov.empenho.recursoVinculo.recurso?.camposAdicionais?.padrao?.recursos_tce?:"";

  if(listaRecursos.contains(recursoTCE)){
    empenhado = mov.valorEmpenhadoBruto - mov.valorEmpenhadoAnulado;
    liquidado = mov.valorLiquidadoBruto - mov.valorLiquidadoAnulado;
    pago = mov.valorBaixadoBruto - mov.valorBaixadoAnulado + mov.valorRetidoBruto - mov.valorRetidoAnulado;
    mapaRelatorio[0].valorDespesaEmpenhadaSaude += empenhado;
    mapaRelatorio[0].valorDespesaLiquidadaSaude += liquidado;
    mapaRelatorio[0].valorDespesaPagaSaude += pago;
  }
}


//Inserir valores do mapa na fonte dinamica
mapaRelatorio.each{ k, v ->

linha = [
   exercicio: exercicio,
   municipio: municipio,
   valorReceitas: valorReceitas,
   valorDespesaEmpenhadaEducacao: v.valorDespesaEmpenhadaEducacao,
   valorDespesaLiquidadaEducacao: v.valorDespesaLiquidadaEducacao, 
   valorDespesaPagaEducacao: v.valorDespesaPagaEducacao, 
   valorDespesaEmpenhadaSaude: v.valorDespesaEmpenhadaSaude,
   valorDespesaLiquidadaSaude: v.valorDespesaLiquidadaSaude, 
   valorDespesaPagaSaude: v.valorDespesaPagaSaude,
     
   responsavelElaboracaoNome: responsavelElaboracaoNome,
   responsavelElaboracaoMatricula: responsavelElaboracaoMatricula,
   responsavelElaboracaoCargo: responsavelElaboracaoCargo,
   responsavelContabilNome: responsavelContabilNome,
   responsavelContabilMatricula: responsavelContabilMatricula,
   responsavelContabilCrc: responsavelContabilCrc,
   prefeitoNome: prefeitoNome
  ]
 
  fonte.inserirLinha(linha);
  imprimir linha
}

//Retorno
retornar fonte;