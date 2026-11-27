//parametro
p_entidade = parametros.entidade.selecionado.valor;
p_procAdministrativo = parametros.processoAdministrativo.selecionado.valor;
token = parametros.token.valor;
app_context = parametros.app_context.valor;
user_acess = parametros.user_acess.valor;

itensDoProcesso = []
participantes = []
propostas = []
totalPropostas = 0;

fonteItens = Dados.compras.v1.processosAdministrativos.itens;
filtroItens = "entidade.id = $p_entidade and configuracao.processoAdministrativo.id = $p_procAdministrativo"
dadosItens = fonteItens.busca(criterio: filtroItens,campos: "id, numero, quantidade, total, entidade(id), material(descricao), materialEspecificacao(material(descricao)), configuracao(processoAdministrativo(numeroProcesso, parametroExercicio(exercicio)))")

percorrer (dadosItens) { i ->
  entidadeId = i.entidade.id
  idProcesso = i.configuracao.processoAdministrativo.id
  numeroProcesso = i.configuracao.processoAdministrativo.numeroProcesso
  anoProcesso = i.configuracao.processoAdministrativo.parametroExercicio.exercicio
  
  itensDoProcesso << [
    idItem: i.id, 
    material: i.material.descricao,
    quantidade: i.quantidade
  ]
  imprimir "LISTA ITENS -- " + itensDoProcesso
}

fonteClassificacoes = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
filtroClassificacoes = "entidade.id = $entidadeId and processoAdministrativo.numeroProcesso = $numeroProcesso and processoAdministrativo.parametroExercicio.exercicio = $anoProcesso"
dadosClassificacoes = fonteClassificacoes.busca(criterio: filtroClassificacoes,campos: "itemPropostaParticipante(item(numero), quantidade, valorUnitarioPercentual, valorTotal), participante(id, fornecedor(pessoa(nome)))")

percorrer (dadosClassificacoes) { part ->
  
  participantes << [
    idParticipante: part.participante.id, 
    nomeParticipante: part.participante.fornecedor.pessoa.nome
  ]
  imprimir "LISTA PARTICIPANTES -- " + participantes
}

fonteClassificacoes = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
filtroClassificacoes = "entidade.id = $entidadeId and processoAdministrativo.numeroProcesso = $numeroProcesso and processoAdministrativo.parametroExercicio.exercicio = $anoProcesso"
dadosClassificacoes = fonteClassificacoes.busca(criterio: filtroClassificacoes,campos: "itemPropostaParticipante(item(id, numero), quantidade, valorUnitarioPercentual, valorTotal), participante(id, fornecedor(pessoa(nome)))")

percorrer (dadosClassificacoes) { prop ->
  
  propostas << [
    idItem: prop.itemPropostaParticipante.item.id, 
    idParticipante: prop.participante.id
  ]
  imprimir "LISTA PROPOSTA -- " + propostas
}

// 2. Mapear itens com propostas por participante
itensComProposta = [:] // Mapa: participanteId -> lista de itemId
itensSemProposta = [:] // Mapa: participanteId -> lista de itemId

participantes.each { participante ->
  
  participanteId = participante.idParticipante
  
  itensComProposta[participanteId] = []
  itensSemProposta[participanteId] = []
  
  itensDoProcesso.each { item ->
    temProposta = propostas.any { proposta ->
      proposta.idItem == item.idItem && proposta.idParticipante == participanteId
    }
    
    if (temProposta) {
      itensComProposta[participanteId] << [idItem: item.idItem, participante: participanteId, nomeParticipante: participante.nomeParticipante, material: item.material, quantidade: item.quantidade]  // Adiciona o itemId à lista de itens com proposta
    } else {
      itensSemProposta[participanteId] << [idItem: item.idItem, participante: participanteId, nomeParticipante: participante.nomeParticipante, material: item.material, quantidade: item.quantidade] // Adiciona o itemId à lista de itens sem proposta
    }
  }
}

imprimir "Itens com proposta por participante:"
itensComProposta.each { participanteId, itemIds ->
  imprimir "  Participante ${participanteId}: ${itemIds}"
}

imprimir "\nItens sem proposta por participante:"
itensSemProposta.each { participanteId, itemIds ->
  imprimir "  Participante ${participanteId}: ${itemIds}"
}

resultado = false

todosItensVazios = itensSemProposta.every { key, value -> value.isEmpty() }

if(todosItensVazios){
  suspender("Não há itens sem proposta. Processamento encerrado.")
}

itensSemProposta.each { participanteId, itens ->
  itens.each { item ->  
    conteudo = [
      processoAdministrativo: [id: idProcesso],
      participante: [id: item.participante],
      item: [id: item.idItem],
      quantidade: item.quantidade,
      valorUnitarioPercentual: 0,
      marca: '',
      situacao: [valor: 'NAO_COTOU', descricao: ''],
      colocacao: 0,
      percentualProposto: 0
    ]
    //imprimir conteudo
    imprimir JSON.escrever(conteudo)
    
    url = ""
    url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${anoProcesso}/processos-administrativo/${idProcesso}/proposta-participante"
    
    requisicao = Http.servico(url);
    requisicao.cabecalho('Authorization', 'Bearer ' + token);
    requisicao.cabecalho('Content-Type', "application/json");
    requisicao.cabecalho('app-context', app_context);
    requisicao.cabecalho('user-access', user_acess);
    /*requisicao = requisicao.POST(JSON.escrever(conteudo) , Http.JSON);
    requisicao.imprimir();*/
  }
}