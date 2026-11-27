esquema = [
  //cabecalho
  processoAdministrativo: Esquema.caracter,
  orgaoRequisitante: Esquema.caracter,
  objetoLicitacao: Esquema.caracter,
  justificativa: Esquema.caracter,
  prazoExecucao: Esquema.caracter,
  fonteRecurso: Esquema.caracter,
  grauPrioridade: Esquema.caracter,
  registroPreco: Esquema.caracter,
  previsaoCertame: Esquema.caracter,
  vinculacaoOutraContratacao: Esquema.caracter,
  // quadro de itens
  item: Esquema.caracter,
  quantidade: Esquema.caracter,
  unidade: Esquema.caracter,
  descricao: Esquema.caracter,
  valorUnitario: Esquema.numero,
  valorTotal: Esquema.numero,
  referenciaPreco: Esquema.caracter,
  beneficiosLC123_06: Esquema.caracter
]

fontePCA = Dados.dinamico.v2.novo(esquema)
p_entidade = parametros.p_entidade.selecionados.valor
p_numeroProcesso = parametros.p_numeroProcesso.valor?:nulo
p_anoProcesso = parametros.p_anoProcesso.valor?:nulo
p_dataInicial = parametros.p_dataInicial.valor?:nulo
p_dataFinal = parametros.p_dataFinal.valor?:nulo

//buscando dados do processo administrativo
fontePA = Dados.compras.v1.processosAdministrativos;
criterioPA = Criterio.onde("entidade.id").contidoEm(p_entidade.collect{Numeros.numero(it)})
.e("numeroProcesso").igual(p_numeroProcesso)
.e("parametroExercicio.exercicio").igual(p_anoProcesso)
.e("dataProcesso").maiorOuIgualQue(p_dataInicial, [formatacao:"data"])
.e("dataProcesso").menorOuIgualQue(p_dataFinal, [formatacao:"data"])

imprimir "criterioPA: $criterioPA"
dadosPA = fontePA.busca(campos: "entidade.nome, id", criterio:criterioPA, ordenacao:"parametroExercicio.exercicio,numeroProcesso")

percorrer (dadosPA) { ipa ->
  fonteItens = Dados.compras.v1.processosAdministrativos.itens;
  criterioI = "configuracao.processoAdministrativo.id = $ipa.id"
  camposI = "configuracao(processoAdministrativo(id, objeto, justificativa, numeroProcesso, parametroExercicio(exercicio), formaContratacao(dataAberturaEnvelope, registroPreco), prazoEntrega.descricao), situacao, quantidade, valorTotal, valorUnitario, material(descricao, codigoMaterial, unidadeMedida.simbolo), materialEspecificacao(descricao)), numero, tipoParticipacao, configuracao.processoAdministrativo.dataProcesso"
  dadosItens = fonteItens.busca(campos:camposI, criterio:criterioI)
  
  percorrer (dadosItens) { ii ->
    numeroContratacao = "$ii.configuracao.processoAdministrativo.numeroProcesso/$ii.configuracao.processoAdministrativo.parametroExercicio.exercicio"
    previsaoCertame = ""
    
    se(ii.configuracao.processoAdministrativo.formaContratacao.dataAberturaEnvelope.formatar("dd/MM/yyyy") != "01/01/1800"){
      previsaoCertame = ii.configuracao.processoAdministrativo.formaContratacao.dataAberturaEnvelope.formatar("MM/yyyy")
    }
    
    beneficio = ""
    switch(ii.tipoParticipacao){
      case "LIVRE" : beneficio = "Cota livre";break;
      case "RESERVADA_MPES" : beneficio = "Cota reservada";break;
      case "EXCLUSIVA_MPES" : beneficio = "Item exclusivo";break;
    }
    
    fontePCA.inserirLinha(
      //cabecalho
      processoAdministrativo: ipa.id,
      orgaoRequisitante: ipa.entidade.nome,
      objetoLicitacao: ii.configuracao.processoAdministrativo.objeto,
      justificativa: ii.configuracao.processoAdministrativo.justificativa,
      prazoExecucao: ii.configuracao.processoAdministrativo.prazoEntrega.descricao,
      fonteRecurso: "Recursos próprios",
      grauPrioridade: "Normal",
      registroPreco: ii.configuracao.processoAdministrativo.formaContratacao.registroPreco ? "Sim" : "Não",
      previsaoCertame: previsaoCertame,
      vinculacaoOutraContratacao: numeroContratacao,
      // quadro de itens
      item: ii.numero,
      quantidade: ii.configuracao.quantidade,
      unidade: ii.configuracao.material.unidadeMedida.simbolo,
      descricao: "DESC: $ii.configuracao.material.codigoMaterial - $ii.configuracao.material.descricao / ESPECIF: $ii.configuracao.materialEspecificacao.descricao",
      valorUnitario: ii.configuracao.valorUnitario,
      valorTotal: ii.configuracao.valorTotal,
      referenciaPreco: numeroContratacao,
      beneficiosLC123_06: beneficio
    )
  }
}

retornar fontePCA