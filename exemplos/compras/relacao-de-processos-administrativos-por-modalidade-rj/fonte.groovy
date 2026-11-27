/*Pedro Souza - pedro.henrique2 - Atualizado dia 03/12/2025, ticket 59693, inclusão do número e ano do protocolo.*/

esquema = [
  cnpjEntidade: Esquema.caracter,
  bairroEntidade: Esquema.caracter,
  enderecoEntidade: Esquema.caracter,
  cepEntidade: Esquema.caracter,
  numeroEntidade: Esquema.caracter,
  telefoneEntidade: Esquema.caracter,
  emailEntidade: Esquema.caracter,
  siteEntidade: Esquema.caracter,
  nomeEstadoEntidade: Esquema.caracter,
  nomeMunicipioEntidade: Esquema.caracter,
  numeroProcesso: Esquema.inteiro,
  anoProcesso: Esquema.inteiro,
  numProtocolo: Esquema.caracter,
  anoProtocolo: Esquema.caracter,
  dataProcesso: Esquema.data,
  dataHomologacao: Esquema.data,
  objeto: Esquema.caracter,
  seqLicitacao: Esquema.inteiro,
  anoLicitacao: Esquema.inteiro,
  descricaoModalidade: Esquema.caracter,
  valorTotalProcesso: Esquema.numero,
  quantidadeLicitantes: Esquema.inteiro,
  listaParticipantes: Esquema.lista(Esquema.objeto([
    nomeParticipante: Esquema.caracter,
    valorParticipante: Esquema.numero
  ]))  	
];

fonte = Dados.dinamico.v2.novo(esquema);

fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
fonteAtosFinais = Dados.compras.v1.processosAdministrativos.atosFinais;
fonteParticipantes = Dados.compras.v1.processosAdministrativos.participantes;
fonteClassificacoes = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
fonteParticItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
fonteItens = Dados.compras.v1.processosAdministrativoGlobal.participantes.itens;

pEntidade = parametros.pEntidade.selecionados.valor
pDataInicial = parametros.pDataInicial.valor.format('yyyy-MM-dd')
pDataFinal = parametros.pDataFinal.valor.format('yyyy-MM-dd')
pModalidade = parametros.pModalidade?.selecionados?.valor

criterioProcessos = "entidade.id in (${pEntidade.join(', ')}) and dataProcesso >= $pDataInicial and dataProcesso <= $pDataFinal"

if(pModalidade){
  criterioProcessos += " and formaContratacao.modalidade.descricao in ('${pModalidade.join("', '")}')"
}

mapaProcessos = [:]
mapaAtosFinais = [:]
mapaParticipantes = [:]
mapaParticipantesVencedores = [:]
participantesLotes = []
participantesGlobal = []

dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: criterioProcessos, campos: "id, numeroProcesso, dataProcesso, numeroProtocolo, anoProtocolo, objeto, entidade(cnpj, bairro, endereco, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio), parametroExercicio(exercicio), formaContratacao(numeroSequencial, anoSequencial, modalidade(descricao))").each{ itemProcesso ->
  
  chave = itemProcesso.id
  
  mapaProcessos[chave] = [
    cnpjEntidade: itemProcesso.entidade.cnpj,
    bairroEntidade: itemProcesso.entidade.bairro,
    enderecoEntidade: itemProcesso.entidade.endereco,
    cepEntidade: itemProcesso.entidade.cep,
    numeroEntidade: itemProcesso.entidade.numero,
    telefoneEntidade: itemProcesso.entidade.telefone,
    emailEntidade: itemProcesso.entidade.email,
    siteEntidade: itemProcesso.entidade.site,
    nomeEstadoEntidade: itemProcesso.entidade.nomeEstado,
    nomeMunicipioEntidade: itemProcesso.entidade.nomeMunicipio,      
    numeroProcesso: itemProcesso.numeroProcesso,
    anoProcesso: itemProcesso.parametroExercicio.exercicio,
    numProtocolo: itemProcesso.numeroProtocolo,
    anoProtocolo: itemProcesso.anoProtocolo,
    dataProcesso: itemProcesso.dataProcesso,
    objeto: itemProcesso.objeto,
    seqLicitacao: itemProcesso.formaContratacao.numeroSequencial,
    anoLicitacao: itemProcesso.formaContratacao.anoSequencial,
    descricaoModalidade: itemProcesso.formaContratacao?.modalidade?.descricao
  ];  
}

mapaProcessos.keySet().collate(100).each{ idProcessos ->
  
  mapaAtosFinais << fonteAtosFinais.busca(criterio: "processoAdministrativo.id in (${idProcessos.join(', ')})", campos: "processoAdministrativo(id), dhAto").collectEntries{
    [
      (it.processoAdministrativo.id): it.dhAto
    ]
  }
  
  mapaParticipantes << fonteParticipantes.busca(criterio: "processoAdministrativo.id in (${idProcessos.join(', ')})", campos: "id, processoAdministrativo(id)").groupBy{it.processoAdministrativo.id}.collectEntries{ k, v ->
    [
      (k): v.id
    ]
  }
  
  dadosClassificacoes = fonteClassificacoes.busca(criterio: "processoAdministrativo.id in (${idProcessos.join(', ')}) and situacao in ('VENCEU','CREDENCIADO')", campos: "entidade(cnpj, bairro, endereco, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio), processoAdministrativo(id, numeroProcesso, parametroExercicio(exercicio), dataProcesso, objeto, formaContratacao(numeroSequencial, anoSequencial, modalidade(descricao)), formaJulgamento(tipoJulgamento)), itemPropostaParticipante(valorTotal), participante(id, fornecedor(pessoa(nome))), lote(numeroLote)").each{ itemClassificacoes ->
    
    tipoJulgamento = itemClassificacoes.processoAdministrativo.formaJulgamento?.tipoJulgamento
    
    if(tipoJulgamento == 'ITEM'){
      
      chave = [
        idProcesso: itemClassificacoes.processoAdministrativo.id,
        idParticipante: itemClassificacoes.participante.id
      ]
      
      if(!mapaParticipantesVencedores[chave]){
        mapaParticipantesVencedores[chave] = [
          nomeParticipante: itemClassificacoes.participante.fornecedor.pessoa.nome,
          valorParticipante: itemClassificacoes.itemPropostaParticipante.valorTotal
        ]
      }else{
        mapaParticipantesVencedores[chave]['valorParticipante'] += itemClassificacoes.itemPropostaParticipante.valorTotal
      }
    }
    
    if(tipoJulgamento == 'LOTE'){
      participantesLotes << itemClassificacoes.participante.id
    }
    
    if(tipoJulgamento == 'GLOBAL'){
      participantesGlobal << itemClassificacoes.participante.id
    }
  }
  
  participantesLotes.collate(100).each{ idParticipantesLotes ->
    
    dadosParticItens = fonteParticItens.busca(campos: "valorTotal, processoAdministrativo(id), participante(id, fornecedor(pessoa(nome))), item(loteItem(id(processoAdministrativoLote(numeroLote))))", criterio: "participante.id in (${idParticipantesLotes.join(', ')}) and processoAdministrativo.id in (${idProcessos.join(', ')})").each{ itemParticipantesItens ->
      
      chave = [
        idProcesso: itemParticipantesItens.processoAdministrativo.id,
        idParticipante: itemParticipantesItens.participante.id
      ]
      
      if(!mapaParticipantesVencedores[chave]){
        mapaParticipantesVencedores[chave] = [
          nomeParticipante: itemParticipantesItens.participante.fornecedor.pessoa.nome,
          valorParticipante: itemParticipantesItens.valorTotal
        ]
      }else{
        mapaParticipantesVencedores[chave]['valorParticipante'] += itemParticipantesItens.valorTotal
      }
    } 
  }
  
  participantesGlobal.collate(100).each{ idParticipantesGlobal ->
    
    dadosItens = fonteItens.busca(criterio: "participante.id in (${idParticipantesGlobal.join(', ')}) and situacao in ('VENCEU','CREDENCIADO') and processoAdministrativo.id in (${idProcessos.join(', ')})", campos: "id, situacao, valorTotal, processoAdministrativo(id, parametroExercicio(exercicio)), participante(id, fornecedor(pessoa(nome)))").each{ itemGlobal ->

      chave = [
        idProcesso: itemGlobal.processoAdministrativo.id,
        idParticipante: itemGlobal.participante.id
      ]
      
      if(!mapaParticipantesVencedores[chave]){
        mapaParticipantesVencedores[chave] = [
          nomeParticipante: itemGlobal.participante.fornecedor.pessoa.nome,
          valorParticipante: itemGlobal.valorTotal
        ]
      }else{
        mapaParticipantesVencedores[chave]['valorParticipante'] += itemGlobal.valorTotal
      }
    }
  }
}

mapaProcessos = mapaProcessos.sort{a, b -> a.value.descricaoModalidade <=> b.value.descricaoModalidade ?: a.value.anoProcesso <=> b.value.anoProcesso ?: a.value.numeroProcesso <=> b.value.numeroProcesso}

mapaProcessos.each{ chave, valor ->
  
  valorTotalProcesso = 0.00;
  
  valorTotalProcesso = mapaParticipantesVencedores.findAll { chaveAux, valorAux -> chaveAux.idProcesso == chave}.values().valorParticipante.sum()

  quantidadeLicitantes = mapaParticipantes[chave]?.size() ?: null
  
  dataHomologacao = mapaAtosFinais[chave] ?: null

  linha = [
    cnpjEntidade: valor.cnpjEntidade,
    bairroEntidade: valor.bairroEntidade,
    enderecoEntidade: valor.enderecoEntidade,
    cepEntidade: valor.cepEntidade,
    numeroEntidade: valor.numeroEntidade,
    telefoneEntidade: valor.telefoneEntidade,
    emailEntidade: valor.emailEntidade,
    siteEntidade: valor.siteEntidade,
    nomeEstadoEntidade: valor.nomeEstadoEntidade,
    nomeMunicipioEntidade: valor.nomeMunicipioEntidade,
    numeroProcesso: valor.numeroProcesso,
    anoProcesso: valor.anoProcesso,
    numProtocolo: valor.numProtocolo,
    anoProtocolo: valor.anoProtocolo,
    dataProcesso: valor.dataProcesso,
    dataHomologacao: dataHomologacao,
    objeto: valor.objeto,
    seqLicitacao: valor.seqLicitacao,
    anoLicitacao: valor.anoLicitacao,
    descricaoModalidade: valor.descricaoModalidade,
    valorTotalProcesso: valorTotalProcesso,
    quantidadeLicitantes: quantidadeLicitantes,
    listaParticipantes: mapaParticipantesVencedores.findAll { chaveAux, valorAux -> chaveAux.idProcesso == chave}.values() ?: []
  ]
  
  //imprimir 'linha: ' + linha
  
  fonte.inserirLinha(linha);    
}

retornar fonte