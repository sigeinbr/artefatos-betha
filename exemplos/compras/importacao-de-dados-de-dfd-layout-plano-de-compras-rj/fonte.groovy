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

p_gravar = parametros.p_gravar?.selecionado?.valor?:nulo
p_exercicio = parametros.p_exercicio.valor
p_entidade = parametros.p_entidade.selecionados.valor.collect{"$it"}
p_entidade = p_entidade.collect{it.expressao(~/[\[|\]]/).substituirPor("")}.join(", ")
p_configOrganograma = parametros.p_configOrganograma?.selecionado?.valor?:nulo
p_organograma = parametros.p_organograma?.selecionado?.valor?:nulo
p_grauPrioridade = parametros.p_grauPrioridade?.selecionado?.valor?:nulo
p_numeroProcesso = parametros.p_numeroProcesso?.selecionado?.valor?:nulo
p_dataInicialDate = parametros.p_dataInicial?.valor?:nulo
p_dataFinalDate = parametros.p_dataFinal?.valor?:nulo
p_dataInicial = parametros.p_dataInicial?.valor?.formatar("yyyy-MM-dd")?:nulo
p_dataFinal = parametros.p_dataFinal?.valor?.formatar("yyyy-MM-dd")?:nulo
p_orcamentario = parametros.p_orcamentario?.valor?:nulo
p_indice = parametros.p_indice?.valor?:nulo

organogramaId = 0
temSolic = "NAO"

//buscando dados do processo administrativo
fontePA = Dados.compras.v1.processosAdministrativos;
criterioPA = "entidade.id = $p_entidade"

se(p_numeroProcesso){
  criterioPA += " and id = $p_numeroProcesso" 
}
se(p_dataInicial){
  criterioPA += " and dataProcesso >= $p_dataInicial" 
}
se(p_dataFinal){
  criterioPA += " and dataProcesso <= $p_dataFinal"
}

imprimir "criterioPA: $criterioPA"

dadosPA = fontePA.busca(
  campos: "id",
  criterio:criterioPA, ordenacao:"parametroExercicio.exercicio,numeroProcesso"
)

// Extrai apenas os ids
listaIds = dadosPA.collect { it.id }

// Junta em string separada por vírgula
idsFormatados = listaIds.join(", ")

fonteProcAdmSolicitacaoCompra = Dados.compras.v1.procAdmSolicitacaoCompra;

se(!p_organograma){
  imprimir "Filtro por processo"
  filtroProcAdmSolicitacaoCompra = "processoAdministrativo.id in (${idsFormatados})"
  dadosProcAdmSolicitacaoCompra = fonteProcAdmSolicitacaoCompra.busca(
    criterio: filtroProcAdmSolicitacaoCompra,
    campos: "processoAdministrativo(dataProcesso, id, numeroProcesso, objeto, justificativa, entidade(nome), formaContratacao(responsavel(id)), parametroExercicio(exercicio), camposAdicionais(DFD(grau_prioridade))), solicitacaoCompra(valorTotal, quantidade, nomeSolicitante, entidadeGestora(id), organograma(id, numero, descricao, nivel))"
  )
}senao{
  imprimir "Filtro por organograma"
  filtroProcAdmSolicitacaoCompra = "processoAdministrativo.id in (${idsFormatados})"
  dadosProcAdmSolicitacaoCompra = fonteProcAdmSolicitacaoCompra.busca(
    criterio: filtroProcAdmSolicitacaoCompra,
    campos: "processoAdministrativo(dataProcesso, id, numeroProcesso, objeto, justificativa, entidade(nome), formaContratacao(responsavel(id)), parametroExercicio(exercicio), camposAdicionais(DFD(grau_prioridade))), solicitacaoCompra(valorTotal, quantidade, nomeSolicitante, entidadeGestora(id), organograma(id, numero, descricao, nivel))").findAll{p_dataInicialDate != null ? it.processoAdministrativo.dataProcesso >= p_dataInicialDate && it.processoAdministrativo.dataProcesso <= p_dataFinalDate && it.solicitacaoCompra.organograma.numero =~ Caracteres.esquerda("$p_organograma", 5) && it.solicitacaoCompra.organograma.nivel >= 2 : it.solicitacaoCompra.organograma.numero =~ Caracteres.esquerda("$p_organograma", 5) && it.solicitacaoCompra.organograma.nivel >= 2}
}

percorrer (dadosProcAdmSolicitacaoCompra) { ipa ->
  
  imprimir "Número/ano do Processo --> " + ipa.processoAdministrativo.numeroProcesso + "/" + ipa.processoAdministrativo.parametroExercicio.exercicio
  
  temSolic = "SIM"
  organogramaId = ipa.solicitacaoCompra?.organograma?.id?:nulo
  entidadeGestora = ipa.solicitacaoCompra?.entidadeGestora?.id?:nulo
  grauPrioridade = ipa.processoAdministrativo.camposAdicionais.DFD.grau_prioridade
  
  if (grauPrioridade in [null, "", [:]]) {
    grauPrioridade = p_grauPrioridade
  } else {
    grauPrioridade = ipa.processoAdministrativo.camposAdicionais.DFD.grau_prioridade.valor
  }
  
  responsavel = ipa.processoAdministrativo?.formaContratacao?.responsavel?.id?:nulo
  quantidade = ipa.solicitacaoCompra?.quantidade?:0
  valorTotal = ipa.solicitacaoCompra?.valorTotal?:0
  
  se(p_gravar == "SIM"){
    //Envio da casca do registro de DFD
    conteudo = [
      organograma: [id: organogramaId],
      data: ipa.processoAdministrativo.dataProcesso + 1.anos,
      responsavel: [id: responsavel],
      entidadeGestora: [id: entidadeGestora],
      entidade: [id: p_entidade],
      justificativaContratacao: ipa.processoAdministrativo?.justificativa?:"Não Informado no processo original",
      descricao: ipa.processoAdministrativo.objeto,
      grauPrioridade: [
        valor: grauPrioridade, 
        descricao: grauPrioridade
      ],
      dfdVinculado: [id: 0],
      dataEstimada: "",
      codigoContratacaoFutura: "",
      nomeContratacaoFutura: "",
      situacao: [
        valor: "EM_EDICAO",
        descricao: "EM_EDICAO"
      ],
      planoContratacaoAnual: [id: null],
      qtdTotal: quantidade,
      valorTotal: valorTotal,
      exercicio: p_exercicio
    ]
    imprimir "JSON --> " + JSON.escrever(conteudo)
    
    url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${p_exercicio}/documento-formalizacao-demanda"
    requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    requisicao = requisicao.POST(conteudo , Http.JSON);
    requisicao.imprimir()
    idDFD = requisicao.conteudo()
  }
  
  //ITENS
  fonteItens = Dados.compras.v1.processosAdministrativos.itens;
  criterioI = "configuracao.processoAdministrativo.id = $ipa.processoAdministrativo.id"
  camposI =   "id, configuracao(processoAdministrativo(id, objeto, dataProcesso, justificativa, numeroProcesso, parametroExercicio(exercicio), formaContratacao(dataAberturaEnvelope, registroPreco), prazoEntrega.descricao), situacao, quantidade, valorTotal, valorUnitario), material(id, descricao, codigoMaterial, unidadeMedida(simbolo)), materialEspecificacao(id, descricao), numero, tipoParticipacao"
  dadosItens = fonteItens.busca(
    campos:camposI, 
    criterio:criterioI
  )
  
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
    
    quantidade = ii.configuracao.quantidade
    valorUnitario = p_indice == nulo ? ii.configuracao.valorUnitario : ii.configuracao.valorUnitario * p_indice
    valorTotal = valorUnitario * ii.configuracao.quantidade
    valorOrcamentario = valorTotal * (p_orcamentario / 100)
    
    se(p_gravar == "SIM"){
      conteudo = [
        documentoFormalizacaoDemanda: [id: idDFD],
        unidadeMedida: ii.material.unidadeMedida.simbolo,
        descricaoMaterial: ii.material.descricao,
        materialEspecificacao: [id: ii.materialEspecificacao.id],
        quantidade: quantidade,
        valorUnitario: valorUnitario,
        valorTotal: valorTotal,
        valorOrcamentario: valorOrcamentario,
        exercicio: p_exercicio
      ]
      imprimir "JSON --> " + JSON.escrever(conteudo)
      
      url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${p_exercicio}/documento-formalizacao-demanda/${idDFD}/materiais"
      requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
      requisicao = requisicao.POST(conteudo , Http.JSON);
      requisicao.imprimir()
      
      url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${p_exercicio}/documento-formalizacao-demanda/${idDFD}/atualizar-valores"
      requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
      requisicao = requisicao.PUT(conteudo , Http.JSON);
      requisicao.imprimir()
    }
    
    registro = [
      //cabecalho
      processoAdministrativo: ipa.processoAdministrativo.id,
      orgaoRequisitante: ipa.processoAdministrativo.entidade.nome,
      objetoLicitacao: ii.configuracao.processoAdministrativo.objeto,
      justificativa: ii.configuracao.processoAdministrativo.justificativa,
      prazoExecucao: ii.configuracao.processoAdministrativo.prazoEntrega.descricao,
      fonteRecurso: "Recursos próprios",
      grauPrioridade: grauPrioridade,
      registroPreco: ii.configuracao.processoAdministrativo.formaContratacao.registroPreco ? "Sim" : "Não",
      previsaoCertame: previsaoCertame,
      vinculacaoOutraContratacao: numeroContratacao,
      // quadro de itens
      item: ii.numero,
      quantidade: ii.configuracao.quantidade,
      unidade: ii.material.unidadeMedida.simbolo,
      descricao: "DESC: $ii.material.codigoMaterial - $ii.material.descricao / ESPECIF: $ii.materialEspecificacao.descricao",
      valorUnitario: ii.configuracao.valorUnitario,
      valorTotal: ii.configuracao.valorTotal,
      referenciaPreco: numeroContratacao,
      beneficiosLC123_06: beneficio
    ]
    imprimir "Registro --> " + registro
    fontePCA.inserirLinha(registro)
  }
}

retornar fontePCA