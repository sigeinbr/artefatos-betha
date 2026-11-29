/*
percorrer as despesas

para cada despesa ver qual o primeiro movimento de cada uma para julgar se aquela despesa será tratada como suplementar, especial, inicial ou extraordinária

para cada despesa seguir a lógica de o que no empenhado, o que passar do previsto é suplementar

o problema é que se a gente se basear no primeiro movimento, então nada será suplementar
eu posso usar esta lógica apenas para classificar empenhos e a previsão seguirá o tipo do crédito

assim haverá diferença entre os 2 e eu poderei usar a lógica de o que sobrar ir pro suplementar
*/

esquema = [
  valorInicialAutorizado: Esquema.numero,
  valorInicialEmpenhado: Esquema.numero,
  valorSuplementarAutorizado: Esquema.numero,
  valorSuplementarEmpenhado: Esquema.numero,
  valorEspecialAutorizado: Esquema.numero,
  valorEspecialEmpenhado: Esquema.numero,
  valorExtraordinarioAutorizado: Esquema.numero,
  valorExtraordinarioEmpenhado: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)

p_entidade = parametros.p_entidade.selecionado.valor
p_exercicio = parametros.p_exercicio.valor
p_dataReferencia = parametros.p_dataReferencia.valor

dataInicial = Datas.data(p_exercicio.toInteger(), 1, 1).format("yyyy-MM-dd")
dataFinal = p_dataReferencia.format("yyyy-MM-dd")

//declarando variáveis
mapaPropostas = [:]
tabela = [
  valorInicialAutorizado: 0,
  valorInicialEmpenhado: 0,
  
  valorSuplementarAutorizado: 0,
  valorSuplementarEmpenhado: 0,
  
  valorEspecialAutorizado: 0,
  valorEspecialEmpenhado: 0,
  
  valorExtraordinarioAutorizado: 0,
  valorExtraordinarioEmpenhado: 0
]

// o relatório tem que bater com o BALANCETE DA DESPESA - RJ
// usar a lógica do Extrato da despesa para descobrir qual foi o primeiro movimento da despesa não prevista para saber o tipo dela

///////////////// BUSCANDO ALTERAÇÕES ORÇAMENTÁRIAS /////////////////
imprimir "aqui1"
//Propostas das alterações
criterioCPO = "creditoOrcamentario.exercicio.ano = $p_exercicio and creditoOrcamentario.dataSancao is not null"
se(dataInicial!=nulo){
  criterioCPO+=" and creditoOrcamentario.dataSancao >= $dataInicial";
}
se(dataFinal!=nulo){
  criterioCPO+=" and creditoOrcamentario.dataSancao <= $dataFinal";
}
se(p_entidade!=nulo){
  criterioCPO+=" and creditoOrcamentario.despesa.entidade.id = $p_entidade";
}

fonteCPO = Dados.contabilidade.v1.creditoPropostaOrcamentaria;
camposCPO = "propostaOrcamentaria(id, atoAutorizativo(numero, dataSancao), atoAbertura(numero, dataSancao,tipo.descricao)), creditoOrcamentario(id, desconsideraLimite)"
criterioCPO = ""
dadosCPO = fonteCPO.busca(campos:camposCPO, criterio:criterioCPO)

percorrer (dadosCPO) { prop ->
  mapaPropostas[[idCredito: prop.creditoOrcamentario.id]] = "ok"
}
//Fim propostas

imprimir "aqui2: $tabela.valorSuplementarAutorizado"
//Recursos das propostas
criteriosRecursos = "creditoOrcamentario.exercicio.ano = $p_exercicio"
se(p_entidade!=nulo){
  criteriosRecursos+=" and creditoOrcamentario.despesa.entidade.id = $p_entidade";
}

camposRecursos = "recursoVinculo(valor), creditoOrcamentario(id, via)";
fonteRecursos = Dados.contabilidade.v1.recursos.creditosOrcamentarios;
dadosRecursos = fonteRecursos.busca(campos: camposRecursos,criterio: criteriosRecursos)

percorrer(dadosRecursos){ re->
  se(!mapaPropostas[[idCredito: re.creditoOrcamentario.id]]){
    continuar()
  }

  se(re.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR"){tabela.valorSuplementarAutorizado += re.recursoVinculo.valor}
  se(re.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_ESPECIAL"){tabela.valorEspecialAutorizado += re.recursoVinculo.valor}
  se(re.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO"){tabela.valorExtraordinarioAutorizado += re.recursoVinculo.valor}
}
//Fim Recurso

imprimir "aqui4: $tabela.valorSuplementarAutorizado"
//Origens dos créditos
criteriosOrigens = "creditoOrcamentario.exercicio.ano = $p_exercicio"
//criteriosOrigens += " and origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento not in ('ANULACAO_DOTACAO', 'EXCESSO_ARRECADACAO', 'RECURSOS_ORIUNDOS_CREDITO', 'SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR', 'RESERVA_CONTINGENCIA')"

//OPERACAO_CREDITO não subtrai
criteriosOrigens += " and origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento not in ('ANULACAO_DOTACAO', 'EXCESSO_ARRECADACAO', 'RECURSOS_ORIUNDOS_CREDITO', 'SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR', 'RESERVA_CONTINGENCIA', 'OPERACAO_CREDITO')"
se(p_entidade!=nulo){
  criteriosOrigens+=" and (despesa.entidade.id = $p_entidade or creditoOrcamentario.despesa.entidade.id = $p_entidade)";
}

camposOrigens = "id, creditoOrcamentario(id, via), valor";
fonteOCO = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
dadosOCO = fonteOCO.busca(campos:camposOrigens, criterio:criteriosOrigens)

percorrer (dadosOCO) { oC ->
  se(!mapaPropostas[[idCredito: oC.creditoOrcamentario.id]]){
    continuar()
  }

  se(oC.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR"){tabela.valorSuplementarAutorizado -= oC.valor}
  se(oC.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_ESPECIAL"){tabela.valorEspecialAutorizado -= oC.valor}
  se(oC.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO"){tabela.valorExtraordinarioAutorizado -= oC.valor}
}
//Fim das origens

imprimir "aqui5: $tabela.valorSuplementarAutorizado"
//Encontra os recursos das origens
criterioRO = "origemCreditoOrcamentarioVinculo.creditoOrcamentario.exercicio.ano = $p_exercicio"
//criterioRO += " and origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento in ('ANULACAO_DOTACAO', 'EXCESSO_ARRECADACAO', 'RECURSOS_ORIUNDOS_CREDITO', 'SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR', 'RESERVA_CONTINGENCIA')"

//SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR e EXCESSO_ARRECADACAO não subtraem
criterioRO += " and origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento in ('ANULACAO_DOTACAO', 'RECURSOS_ORIUNDOS_CREDITO', 'RESERVA_CONTINGENCIA')"
se(p_entidade!=nulo){
  criterioRO+=" and (origemCreditoOrcamentarioVinculo.despesa.entidade.id = $p_entidade or origemCreditoOrcamentarioVinculo.creditoOrcamentario.despesa.entidade.id = $p_entidade)";
}

fonteRO = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
camposRO = "id, recursoVinculo(valor), origemCreditoOrcamentarioVinculo(id, creditoOrcamentario(id, via))"
dadosRO = fonteRO.busca(campos:camposRO, criterio:criterioRO)

percorrer (dadosRO) { recO ->
   se(!mapaPropostas[[idCredito: recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.id]]){
    continuar()
  }
  
  se(recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR"){tabela.valorSuplementarAutorizado -= recO.recursoVinculo.valor}
  se(recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_ESPECIAL"){tabela.valorEspecialAutorizado -= recO.recursoVinculo.valor}
  se(recO.origemCreditoOrcamentarioVinculo.creditoOrcamentario.via == "ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO"){tabela.valorExtraordinarioAutorizado -= recO.recursoVinculo.valor}
}

imprimir "aqui6: $tabela.valorSuplementarAutorizado"
///////////////// BUSCANDO DESPESAS /////////////////
criterioDespesa = "loa.exercicio.ano = $p_exercicio"
se(p_entidade!=nulo){
  criterioDespesa += " and entidade.id = $p_entidade"
}

fonteDespesas = Dados.contabilidade.v1.loa.despesas;
camposDespesa = "tipo, metaFinanceira"
dadosDespesas = fonteDespesas.busca(campos:camposDespesa, criterio:criterioDespesa)

percorrer (dadosDespesas) { ide ->
  tipoDespesa = ""
  
  //se a despesa está na LOA ela está autorizada
  //as despesa não autorizadas seriam as despesas extras
  se(ide.tipo == "LOA"){
    tabela.valorInicialAutorizado += ide.metaFinanceira
    tipoDespesa = "inicial"
  }senao{
    //aqui eu devo procurar o histórico da despesa para classificar a despesa não prevista de acordo com a primeira alteração orçamentária que ela sofreu
    fonteED = Dados.contabilidade.v1.registrosExtratoDespesas;
    camposED = "tipoRegistro, data, idRegistro"
    criterioED = "despesa.id = $ide.id and dataMovimentacao <= $dataFinal and tipoRegistro = 'ALTERACAO_ORCAMENTARIA_DESPESA'"
    dadosED = fonteED.busca(campos:camposED, criterio:criterioED)
    dadosED = dadosED.sort{it.data} //pegando a primeira alteração orcamentaria da despesa
    
    se(dadosED.size() == 0){
      //se calhar de por algum azar a despesa não ter alteração orçamentária nenhuma mesmo sendo não prevista
      //não sei se seria o certo, mas vou considerar o empenho dela como suplementar\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
      tipoDespesa == "suplementar"
    }senao{
      fonteCO = Dados.contabilidade.v1.creditosOrcamentarios;
      dadosCO = fonteCO.busca(campos: "via", criterio:"id = ${dadosED[0].idRegistro}")
      
      switch(dadosCO.via){
        case "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR" : tipoDespesa = "suplementar"; break;
        case "ABERTURA_CREDITO_ADICIONAL_ESPECIAL" : tipoDespesa = "especial"; break;
        case "ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO" : tipoDespesa = "extraordinario"; break;
        except : tipoDespesa = "suplementar"
      }
    }
  }
  
  //// buscando empenho
  fonteEmpenhos = Dados.contabilidade.v1.empenhos;
  criterioEmpenhos = "despesa.id = $ide.id and data >= $dataInicial and data <= $dataFinal and exercicio.ano = $p_exercicio and estadoCadastro.pronto = true"
  dadosEmpenhos = fonteEmpenhos.busca(campos:"id, valor", criterio:criterioEmpenhos)
  
  se(dadosEmpenhos.size() > 0){
    se(tipoDespesa == "inicial"){
      tabela.valorInicialEmpenhado += dadosEmpenhos.sum{it.valor}
    }
    se(tipoDespesa == "suplementar"){
      tabela.valorSuplementarEmpenhado += dadosEmpenhos.sum{it.valor}
    }
    se(tipoDespesa == "especial"){
      tabela.valorEspecialEmpenhado += dadosEmpenhos.sum{it.valor}
    }
    se(tipoDespesa == "extraordinario"){
      tabela.valorExtraordinarioEmpenhado += dadosEmpenhos.sum{it.valor}
    }
    
    ////buscando anulações do empenho
    fonteAE = Dados.contabilidade.v1.anulacoes.empenhos;
    criterioAE = "empenho.id in (${dadosEmpenhos.collect{it.id}.join(',')}) and estadoCadastro.pronto = true"
    dadosAE = fonteAE.busca(campos: "anulacao(valor)", criterio:criterioAE)
    
    se(dadosAE.size() > 0){
      se(tipoDespesa == "inicial"){
        tabela.valorInicialEmpenhado -= dadosAE.sum{it.anulacao.valor}
      }
      se(tipoDespesa == "suplementar"){
        tabela.valorSuplementarEmpenhado -= dadosAE.sum{it.anulacao.valor}
      }
      se(tipoDespesa == "especial"){
        tabela.valorEspecialEmpenhado -= dadosAE.sum{it.anulacao.valor}
      }
      se(tipoDespesa == "extraordinario"){
        tabela.valorExtraordinarioEmpenhado -= dadosAE.sum{it.anulacao.valor}
      }
    }
  }
}

//se o valor empenhado for maior que o autorizado, jogar o excesso no suplementar
se(tabela.valorInicialEmpenhado > tabela.valorInicialAutorizado){
  tabela.valorSuplementarEmpenhado += (tabela.valorInicialEmpenhado - tabela.valorInicialAutorizado)
  tabela.valorInicialEmpenhado = tabela.valorInicialAutorizado
}
se(tabela.valorEspecialEmpenhado > tabela.valorEspecialAutorizado){
  tabela.valorSuplementarEmpenhado += (tabela.valorEspecialEmpenhado - tabela.valorEspecialAutorizado)
  tabela.valorEspecialEmpenhado = tabela.valorEspecialAutorizado
}
se(tabela.valorExtraordinarioEmpenhado > tabela.valorExtraordinarioAutorizado){
  tabela.valorSuplementarEmpenhado += (tabela.valorExtraordinarioEmpenhado - tabela.valorExtraordinarioAutorizado)
  tabela.valorExtraordinarioEmpenhado = tabela.valorExtraordinarioAutorizado
}

fonte.inserirLinha(
  valorInicialAutorizado: tabela.valorInicialAutorizado,
  valorInicialEmpenhado: tabela.valorInicialEmpenhado,
  valorSuplementarAutorizado: tabela.valorSuplementarAutorizado,
  valorSuplementarEmpenhado: tabela.valorSuplementarEmpenhado,
  valorEspecialAutorizado: tabela.valorEspecialAutorizado,
  valorEspecialEmpenhado: tabela.valorEspecialEmpenhado,
  valorExtraordinarioAutorizado: tabela.valorExtraordinarioAutorizado,
  valorExtraordinarioEmpenhado: tabela.valorExtraordinarioEmpenhado
)

retornar fonte