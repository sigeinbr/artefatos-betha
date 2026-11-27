/*termo de homologação e Adjudicação (por item, por lote, global)*/

esquema = [
  //Campos das entidades
  entidadeNome: Esquema.caracter,
  entidadeCnpj: Esquema.caracter,
  entidadeBairro: Esquema.caracter,
  entidadeEndereco: Esquema.caracter,
  entidadeNumero: Esquema.caracter,
  entidadeCep: Esquema.caracter,
  entidadeTelefone: Esquema.caracter,
  entidadeNomeMunicipio: Esquema.caracter,
  //Campos do Processo ADM.
  numeroProtocolo: Esquema.caracter,
  anoProtocolo: Esquema.caracter,
  exercProc: Esquema.caracter,
  numProc: Esquema.inteiro,
  objeto: Esquema.caracter,
  numeroLicitacao: Esquema.inteiro,
  anoLicitacao:  Esquema.caracter,
  siglaModalidade: Esquema.caracter,
  descModalidade: Esquema.caracter,
  modalidade: Esquema.caracter,
  dataHomologacao:Esquema.caracter,
  dataProcesso: Esquema.caracter,
  //Campos dos itens/lotes do Processo
  listaLotes: Esquema.lista(Esquema.objeto([
    descricaoLote: Esquema.caracter,
    totalLote: Esquema.numero,
    nroLote: Esquema.inteiro,   
    listaParticipantes: Esquema.lista(Esquema.objeto([
      situacaoParticipante: Esquema.caracter,
      classificacaoParticipante:Esquema.caracter,
      nomeFornec: Esquema.caracter,
      cnpj: Esquema.caracter,
      //Lista de Itens
      listaItens: Esquema.lista(Esquema.objeto([
        nmrLote: Esquema.caracter,
        numeroItem: Esquema.inteiro,
        quantidadeItem: Esquema.numero,
        siglaUnidade: Esquema.caracter,
        valorUnitario: Esquema.numero,
        descricao: Esquema.caracter,
        valorTotal: Esquema.numero,
        marca: Esquema.caracter,
        casaDecimal: Esquema.caracter,
        p_itensZerados: Esquema.caracter]))]))])),
  totalGlobal: Esquema.numero,
  //Assinantes
  nomeResponsavel: Esquema.caracter,
  cargo: Esquema.caracter,
  
  
  
];

fonte = Dados.dinamico.v2.novo(esquema);


//Parametros do relatório
p_entidade = parametros.p_entidade.selecionado.valor?:nulo;
p_nrProcesso = parametros.p_nrProcesso.valor?:nulo;
p_anoProcesso    = parametros.p_anoProcesso.valor?:nulo;
p_data_ass = parametros.p_data_ass.valor?:nulo;
p_especificacaoCompleta  = parametros.p_especificacaoCompleta.selecionado.valor;
p_responsavel = parametros.p_responsavel.selecionado?.valor?:"";
p_casaDecimal = parametros.p_casaDecimal.selecionado.valor
p_itensZerados = parametros.p_itensZerados.selecionado.valor

totalGeral = 0

se(p_entidade) { 
  p_entidade = ("" + p_entidade).expressao(~/[\[\]]/).substituirPor(""); 
}

se(p_responsavel) { 
  p_responsavel = ("" + p_responsavel).expressao(~/[\[\]]/).substituirPor(""); 
}
imprimir "INICIO"

fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;

filtroProcesso = "numeroProcesso = $p_nrProcesso and entidade.id = $p_entidade and parametroExercicio.exercicio = $p_anoProcesso"
dadosProcessosAdministrativos = fonteProcessosAdministrativos.busca(criterio: filtroProcesso, campos: "parametroExercicio(exercicio), entidade(id, nome, cnpj, bairro, endereco, cep, numero, complemento, telefone, fax, email, site, nomeEstado, nomeMunicipio), numeroProcesso, dataProcesso, numeroProtocolo, anoProtocolo, observacao, objeto, situacao, controleSaldo, subcontratacao, formaContratacao(id, numeroSequencial, anoSequencial, modalidade(descricao, modalidadeLegal, sigla))")

percorrer (dadosProcessosAdministrativos) { itemProcessosAdministrativos ->
  //imprimir "Dados do processo: "+itemProcessosAdministrativos
  
  entidadeNome = itemProcessosAdministrativos.entidade.nome;
  entidadeCnpj = itemProcessosAdministrativos.entidade.cnpj;
  entidadeBairro = itemProcessosAdministrativos.entidade.bairro;
  entidadeEndereco = itemProcessosAdministrativos.entidade.endereco;
  entidadeNumero = itemProcessosAdministrativos.entidade.numero;
  entidadeCep = itemProcessosAdministrativos.entidade.cep;
  entidadeTelefone = itemProcessosAdministrativos.entidade.nomeEstado;
  entidadeNomeMunicipio = itemProcessosAdministrativos.entidade.nomeMunicipio;
  exercProc = itemProcessosAdministrativos.parametroExercicio.exercicio;
  numeroProtocolo = itemProcessosAdministrativos.numeroProtocolo;
  anoProtocolo = itemProcessosAdministrativos.anoProtocolo;
  numProc = itemProcessosAdministrativos.numeroProcesso;
  objeto = itemProcessosAdministrativos.objeto;
  numeroLicitacao = itemProcessosAdministrativos.formaContratacao.numeroSequencial;
  anoLicitacao = itemProcessosAdministrativos.formaContratacao.anoSequencial;
  siglaModalidade = itemProcessosAdministrativos.formaContratacao.modalidade.sigla;
  descModalidade = itemProcessosAdministrativos.formaContratacao.modalidade.descricao;
  modalidade = itemProcessosAdministrativos.formaContratacao.modalidade.modalidadeLegal;
  dataProcesso = itemProcessosAdministrativos.dataProcesso;
  
  imprimir exercProc
  
  //Lote e Participantes
  fonteClassificacoes = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
  filtroLote = "processoAdministrativo.numeroProcesso = $p_nrProcesso and entidade.id = $p_entidade and processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso"
  dadosClassificacoes = fonteClassificacoes.busca(criterio: filtroLote, campos: "participante(id, fornecedor(pessoa(nome, cpfCnpj))), situacao, classificacao, lote(id, numeroLote, descricao)", ordenacao: "lote.numeroLote asc")
  listaParticipantes = []
  listaParticipantesLotes = []
  percorrer (dadosClassificacoes) { itemClassificacoes ->
    //imprimir "Dados do Lote: "+itemClassificacoes.lote.numeroLote+" - "+itemClassificacoes
    
    loteID = itemClassificacoes.lote.id;
    nmrLote = itemClassificacoes.lote.numeroLote;
    participante = itemClassificacoes.participante.id;
    situacaoParticipante = "";
    //Tratamento da situação do participante
    switch(itemClassificacoes.situacao){
      case "NAO_ANALISADO" : situacaoParticipante = "Não Analisado" ;break;
      case "VENCEU" : situacaoParticipante = "Venceu" ;break;
      case "PERDEU" : situacaoParticipante = "Perdeu" ;break;
      case "NAO_COTOU" : situacaoParticipante = "Não Cotou" ;break;
      case "EMPATE_REAL" : situacaoParticipante = "Empate Real" ;break;
      case "EMPATE_FICTO" : situacaoParticipante = "Empate Ficto" ;break;
      case "DESCLASSIFICADO" : situacaoParticipante = "Desclassificado" ;break;
      case "CLASSIFICADO_LANCE" : situacaoParticipante = "Classificado Lance" ;break;
      case "DESCLASSIFICADO_LANCE" : situacaoParticipante = "Desclassificado Lance" ;break;
      case "CANCELADO" : situacaoParticipante = "Cancelado" ;break;
      case "CREDENCIADO" : situacaoParticipante = "Credenciado" ;break;
      case "DESCREDENCIADO" : situacaoParticipante = "Descredenciado" ;break;
      case "EMPATE_FICTO_MPE_LOCAL" : situacaoParticipante = "Empate Ficto MPE Local" ;break;
      case "INABILITADO" : situacaoParticipante = "Inabilitado" ;break;
    }
    
    //Itens do Lote
    fonteItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
    
    filtroItens = "processoAdministrativo.numeroProcesso = $p_nrProcesso and processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso and entidade.id = $p_entidade and item.loteItem.id.processoAdministrativoLote.id = $loteID and participante.id = $participante"
    dadosItens = fonteItens.busca(criterio: filtroItens, campos: "id, quantidade, valorUnitarioPercentual, valorTotal, marca, item(id, numero, quantidade, total, status, loteItem(id(processoAdministrativoLote(id, numeroLote, precoMaximo, descricao, tipoParticipacao, status))),materialEspecificacao(descricao,descricaoCompleta,unidadeMedida(simbolo)),material(descricaoCompleta)), participante(fornecedor(pessoa(nome, cpfCnpj)), id), processoAdministrativo(id, numeroProcesso)")
    
    
    listaItens = []
    percorrer (dadosItens) { itemItens ->
      //imprimir "Propostas Participantes: "+itemItens.item.numero+" - "+itemItens.item.materialEspecificacao.descricao+" - "+itemItens.valorTotal+" - "+itemItens.participante.fornecedor.pessoa.nome+" - "+itemItens.participante.fornecedor.pessoa.cpfCnpj
      
      listaItens << [
        numeroItem: itemItens.item.numero,
        quantidadeItem: itemItens.quantidade,
        siglaUnidade: itemItens.item.material.unidadeMedida.simbolo,
        descricao: (p_especificacaoCompleta == 'sim')?itemItens.item.materialEspecificacao.descricaoCompleta : itemItens.item.material.descricaoCompleta,
        valorUnitario: itemItens.valorUnitarioPercentual,
        valorTotal: itemItens.valorTotal,
        marca: itemItens.marca,
        casaDecimal: p_casaDecimal,
        p_itensZerados: p_itensZerados
      ]
    }
    
    //imprimir "lote: $itemClassificacoes.lote.descricao e $itemClassificacoes.lote.numeroLote"
    
    listaParticipantesLotes << [
      descricaoLote: itemClassificacoes.lote.descricao,
      nroLote: itemClassificacoes.lote.numeroLote,
      nomeFornec: itemClassificacoes.participante.fornecedor.pessoa.nome,
      cnpj: itemClassificacoes.participante.fornecedor.pessoa.cpfCnpj,
      situacaoParticipante: situacaoParticipante,
      classificacaoParticipante: itemClassificacoes.classificacao,
      listaItens: listaItens
    ]
  }
  
  
  listaLotes = listaParticipantesLotes.groupBy{[nroLote:it.nroLote, descricaoLote: it.descricaoLote]}
  listaLotes = listaLotes.collect{
    [
      nroLote: it.key.nroLote,
      descricaoLote: it.key.descricaoLote,
      totalLote: it.value.sum{a -> a.listaItens.sum{b -> b.valorTotal}},
      listaParticipantes: it.value
    ]
  }
  
  vencedores = listaParticipantesLotes.findAll{it.situacaoParticipante == 'Venceu'}
  
  totalGlobal = vencedores.sum{it.listaItens.sum{a -> a.valorTotal}}
  
  //Assinaturas  
  fonteResponsaveis = Dados.compras.v1.pessoas.responsaveis;
  
  
  if (p_responsavel == "") {
    filtroResponsaveis = ""
  }else{
    
    filtroResponsaveis = "id = $p_responsavel"
    
  }
  
  dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "pessoa(nome), cargo(nome)")
  
  for(def itemResponsaveis in dadosResponsaveis){
    
    if (p_responsavel == ""){
      nomeResponsavel = ""
      cargo = ""
    } else {
      
      nomeResponsavel = itemResponsaveis.pessoa.nome?:"";
      cargo = itemResponsaveis.cargo.nome?:""
    }
    
  }
  
  //Inserir linha
  fonte.inserirLinha(
    entidadeNome: entidadeNome,
    entidadeCnpj: entidadeCnpj,
    entidadeBairro: entidadeBairro,
    entidadeEndereco: entidadeEndereco,
    entidadeNumero: entidadeNumero,
    entidadeCep: entidadeCep,
    entidadeTelefone: entidadeTelefone,
    entidadeNomeMunicipio: entidadeNomeMunicipio,
    exercProc: exercProc,
    numeroProtocolo: numeroProtocolo,
    anoProtocolo: anoProtocolo,
    numProc: numProc,
    objeto: objeto,
    numeroLicitacao: numeroLicitacao,
    anoLicitacao: anoLicitacao,
    siglaModalidade: siglaModalidade,
    descModalidade: descModalidade,
    modalidade: modalidade,
    dataProcesso: dataProcesso,
    listaLotes: listaLotes,
    totalGlobal: totalGlobal,
    nomeResponsavel: nomeResponsavel,
    cargo: cargo,
  )
  imprimir nomeResponsavel
  imprimir cargo
}

retornar fonte;