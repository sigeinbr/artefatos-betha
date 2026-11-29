pExercicio = parametros.pExercicio.valor
pEntidade = parametros.pEntidade.selecionado.valor
pConfiguracao = parametros.pConfiguracao.selecionado.valor

esquema = [
  // EVENTOS DA FOLHA
  idEventoFolha                            : Esquema.numero,
  numeroEventoFolha				           : Esquema.numero,
  descricaoEventoFolha			           : Esquema.caracter,
  tipoEventoFolha                          : Esquema.caracter,
  pagamentoExtraAntecipado         		   : Esquema.caracter,
  deduzValorBruto                  		   : Esquema.caracter,
  valorDeduzidoEncargos                    : Esquema.caracter,
  descricaoOrganizadorEventoFolha          : Esquema.caracter,  
  // ORGANIZADORES - RELACIONAMENTO DAS DESPESAS
  exercicioOrganizadorDespesa              : Esquema.caracter,
  numeroOrganizadorDespesa			       : Esquema.numero,
  descricaoOrganizadorDespesa			   : Esquema.caracter,
  numeroOrganizadorNaturezaDespesa		   : Esquema.caracter,
  descricaoOrganizadorNaturezaDespesa	   : Esquema.caracter,
  credorOrganizadorDespesa	   	   	   	   : Esquema.caracter,
  idOrganizadorDespesa	   	   	   	   	   : Esquema.numero,
  descricaoDespesaOrganizador      	   	   : Esquema.caracter,
  idOrganizadorOrganogramaDespesa	   	   : Esquema.numero,
  descricaoOrganizadorOrganogramaDespesa   : Esquema.caracter,
  numeroOrganizadorOrganogramaDespesa      : Esquema.caracter,
  vinculoOrganizadorOrganogramaDespesa     : Esquema.caracter,
  descricaoOrganizadorRecursoDespesa       : Esquema.caracter,
  numeroOrganizadorRecursoDespesa          : Esquema.caracter,
  // ORGANIZADORES - RELACIONAMENTO DAS RETENÇÕES
  idExercicioOrganizadorRetencao	       : Esquema.numero,
  descricaoTipoOrganizadorRetencao         : Esquema.caracter,
  descricaoOrganizadorRetencao	   	       : Esquema.caracter,
  tipoRetencaoOrganizador	   	   	   	   : Esquema.caracter,
  numeroOrganogramaOrganizadorRetencao     : Esquema.caracter,
  descricaoOrganogramaOrganizadorRetencao  : Esquema.caracter,
  idOrganizadorEventoRetencao	   	   	   : Esquema.numero,
  numeroOrganizadorEventoRetencao	   	   : Esquema.numero,
  descricaoOrganizadorEventoRetencao	   : Esquema.caracter,
  credorOrganizadorRetencao	   	   	       : Esquema.caracter,
  // ENCARGOS - RELACIONAMENTO DAS DESPESAS
  descricaoDespesaEncargoDespesa	   	   : Esquema.caracter,
  numeroEncargoDespesa	   	   	   	   	   : Esquema.numero,
  descricaoEncargoNaturezaDespesa	   	   : Esquema.caracter,
  numeroEncargoNaturezaDespesa	   	   	   : Esquema.caracter,
  credorEncargoDespesa	   	   	   	   	   : Esquema.caracter,
  descricaoEncargoDespesa	   	   	   	   : Esquema.caracter,
  descricaoEncargoRecursoDespesa	   	   : Esquema.caracter,
  numeroEncargoRecursoDespesa	   	   	   : Esquema.caracter,
  descricaoEncargoOrganogramaDespesa	   : Esquema.caracter,
  numeroEncargoOrganogramaDespesa	   	   : Esquema.caracter,
  vinculoEncargoOrganogramaDespesa	   	   : Esquema.caracter,
  // ENCARGOS - RELACIONAMENTO DAS RETENÇÕES  
];

fonte = Dados.dinamico.v2.novo(esquema);

criterio = "exercicio.ano = ${pExercicio} and configuracao.entidade.id= ${pEntidade}"

//-------------------------------------INÍCIO EVENTOS DA FOLHA-------------------------------------//
if (pConfiguracao == "eventosFolha"){
  formatacaoBoolean  = { campo ->
    campoFormatado = "";
    if (campo == false){
      campoFormatado =  "Não";
    } else {
      campoFormatado =  "Sim";
    }
    retornar campoFormatado
  }
  
  fonteEventoFolha = Dados.contabilidade.v1.eventoFolha;
  filtroEventoFolha = "configuracao.entidade.id = ${pEntidade}"
  dadosEventoFolha = fonteEventoFolha.busca(criterio: filtroEventoFolha, campos: "numero, descricao, tipo, pagamentoExtraAntecipado, deduzValorBruto, valorDeduzidoEncargos, id, organizador(descricao)")
  percorrer (dadosEventoFolha) { itemEventoFolha ->
    
    linha =[
      idEventoFolha: itemEventoFolha.id,
      numeroEventoFolha: itemEventoFolha.numero.toInteger(),
      descricaoEventoFolha: itemEventoFolha.descricao,
      tipoEventoFolha: itemEventoFolha.tipo.description,
      pagamentoExtraAntecipado: formatacaoBoolean(itemEventoFolha.pagamentoExtraAntecipado),
      deduzValorBruto: formatacaoBoolean(itemEventoFolha.deduzValorBruto),
      valorDeduzidoEncargos: formatacaoBoolean(itemEventoFolha.valorDeduzidoEncargos),
      descricaoOrganizadorEventoFolha: itemEventoFolha.organizador.descricao,    
    ]
    fonte.inserirLinha(linha);  
  }
}
//-------------------------------------FINALIZA EVENTOS DA FOLHA-------------------------------------//

//-------------------------------------INÍCIO ORGANIZADORES - RELACIONAMENTO DAS DESPESAS-------------------------------------//
if (pConfiguracao == "organizadoresDespesas"){
  fonteVinculoOrganogramaRelacionamentoDespesaEventoFolha = Dados.contabilidade.v1.vinculoOrganogramaRelacionamentoDespesaEventoFolha;
  dadosVinculoOrganogramaRelacionamentoDespesaEventoFolha = fonteVinculoOrganogramaRelacionamentoDespesaEventoFolha.busca(criterio: criterio, campos: "relacionamento(despesa(id, numero, acao(descricao)), natureza(id, numero, descricao),recurso(numero, descricao), credor(nome)), exercicio(ano), organizador(id, descricao), organograma(numero, descricao, id),vinculo(id, descricao),id")
  percorrer (dadosVinculoOrganogramaRelacionamentoDespesaEventoFolha) { itemVinculoOrganogramaRelacionamentoDespesaEventoFolha ->
    
    linha =[
      exercicioOrganizadorDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.exercicio.ano,
      idOrganizadorDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.despesa.id,
      numeroOrganizadorDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.despesa.numero,
      descricaoOrganizadorDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.despesa.acao.descricao,
      numeroOrganizadorNaturezaDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.natureza.numero,
      descricaoOrganizadorNaturezaDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.natureza.descricao,
      credorOrganizadorDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.credor.nome,
      idOrganizadorDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.organizador.id,
      descricaoDespesaOrganizador: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.organizador.descricao,
      idOrganizadorOrganogramaDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.organograma.id,
      descricaoOrganizadorOrganogramaDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.organograma.descricao,
      numeroOrganizadorOrganogramaDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.organograma.numero,
      vinculoOrganizadorOrganogramaDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.vinculo.descricao,
      descricaoOrganizadorRecursoDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.recurso.descricao,
      numeroOrganizadorRecursoDespesa: itemVinculoOrganogramaRelacionamentoDespesaEventoFolha.relacionamento.recurso.numero,
    ]
    fonte.inserirLinha(linha);
  } 
}
//-------------------------------------FINALIZA ORGANIZADORES - RELACIONAMENTO DAS DESPESAS-------------------------------------//

//-------------------------------------INÍCIO ORGANIZADORES - RELACIONAMENTO DAS RETENÇÕES-------------------------------------//
if (pConfiguracao == "organizadoresRetencoes"){
  fonteEventoOrganogramaRelacionamentoRetencaoEventoFolha = Dados.contabilidade.v1.eventoOrganogramaRelacionamentoRetencaoEventoFolha;
  fonteCredorRetencao = Dados.contabilidade.v1.credorRetencao;
  
  dadosEventoOrganogramaRelacionamentoRetencaoEventoFolha = fonteEventoOrganogramaRelacionamentoRetencaoEventoFolha.busca(criterio: criterio, campos: "relacionamento(retencaoExercicio(retencao(id, descricao, tipo))), exercicio(ano), organizador(id, descricao), organograma(id, numero, descricao), evento(id, numero, descricao), id")
  
  percorrer (dadosEventoOrganogramaRelacionamentoRetencaoEventoFolha) { itemEventoOrganogramaRelacionamentoRetencaoEventoFolha ->
    idRetencao = itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.relacionamento.retencaoExercicio.retencao.id;
    filtroCredorRetencao = "retencao.id = $idRetencao"
    dadosCredorRetencao = fonteCredorRetencao.busca(criterio: filtroCredorRetencao,campos: "retencao(id), credor(nome)", primeiro:true)
    
    linha =[
      idExercicioOrganizadorRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.relacionamento.retencaoExercicio.retencao.id,
      descricaoTipoOrganizadorRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.organizador.descricao,
      descricaoOrganizadorRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.relacionamento.retencaoExercicio.retencao.descricao,
      tipoRetencaoOrganizador: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.relacionamento.retencaoExercicio.retencao.tipo,
      numeroOrganogramaOrganizadorRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.organograma.numero,
      descricaoOrganogramaOrganizadorRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.organograma.descricao,
      idOrganizadorEventoRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.evento.id,
      numeroOrganizadorEventoRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.evento.numero.toInteger(),
      descricaoOrganizadorEventoRetencao: itemEventoOrganogramaRelacionamentoRetencaoEventoFolha.evento.descricao,
      credorOrganizadorRetencao: dadosCredorRetencao.credor.nome,
    ]
    fonte.inserirLinha(linha);
  }
}

//-------------------------------------FIM ORGANIZADORES - RELACIONAMENTO DAS RETENÇÕES-------------------------------------//

//-------------------------------------INÍCIO ENCARGOS - RELACIONAMENTO DAS DESPESAS-------------------------------------//
if (pConfiguracao == "encargosDespesas"){
  fonteVinculoOrganogramaRelacionamentoEncargoFolha = Dados.contabilidade.v1.vinculoOrganogramaRelacionamentoEncargoFolha;
  dadosVinculoOrganogramaRelacionamentoEncargoFolha = fonteVinculoOrganogramaRelacionamentoEncargoFolha.busca(criterio: criterio, campos: "relacionamento(despesa(acao(descricao), numero), natureza(numero, descricao), credor(nome), encargo(descricao), recurso(descricao, numero)), organograma(numero, descricao), vinculo(descricao)") 
  percorrer (dadosVinculoOrganogramaRelacionamentoEncargoFolha) { itemVinculoOrganogramaRelacionamentoEncargoFolha ->
    
    linha =[
      descricaoDespesaEncargoDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.despesa.acao.descricao,
      numeroEncargoDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.despesa.numero,
      descricaoEncargoNaturezaDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.natureza.descricao,
      numeroEncargoNaturezaDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.natureza.numero,
      credorEncargoDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.credor.nome,
      descricaoEncargoDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.encargo.descricao,
      descricaoEncargoRecursoDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.recurso.descricao,
      numeroEncargoRecursoDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.relacionamento.recurso.numero,
      descricaoEncargoOrganogramaDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.organograma.descricao,
      numeroEncargoOrganogramaDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.organograma.numero,
      vinculoEncargoOrganogramaDespesa: itemVinculoOrganogramaRelacionamentoEncargoFolha.vinculo.descricao,
    ]
    fonte.inserirLinha(linha);
  }
}
//-------------------------------------FINALIZA ENCARGOS - RELACIONAMENTO DAS DESPESAS-------------------------------------//
retornar fonte
