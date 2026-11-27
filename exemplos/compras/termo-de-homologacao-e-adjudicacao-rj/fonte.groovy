/*termo de homologação e Adjudicação (por item, por lote, global)*/
// Atualizado por Pedro Souza - 17/09/2025 - ticket 57396
/*Pedro Souza - pedro.henrique2 - Atualizado dia 04/12/2025, ticket 59693, inclusão do número e ano do protocolo.*/

esquema = [
  //Campos das entidades
  especial: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  entidadeCnpj: Esquema.caracter,
  entidadeBairro: Esquema.caracter,
  entidadeEndereco: Esquema.caracter,
  entidadeNumero: Esquema.caracter,
  entidadeCep: Esquema.caracter,
  entidadeTelefone: Esquema.caracter,
  entidadeNomeMunicipio: Esquema.caracter,
  //Campos do Processo ADM. 
  exercProc: Esquema.inteiro,
  numProc: Esquema.inteiro,
  objeto: Esquema.caracter,
  numeroLicitacao: Esquema.inteiro,
  numeroProtocolo: Esquema.caracter,
  anoProtocolo: Esquema.caracter,
  anoLicitacao: Esquema.caracter,
  siglaModalidade: Esquema.caracter,
  descModalidade: Esquema.caracter,
  modalidade: Esquema.caracter,
  dataHomologacao:Esquema.caracter,
  dataProcesso: Esquema.caracter,
  idProc:Esquema.inteiro,
  //Campos dos itens/lotes do Processo
  nomeFornec: Esquema.caracter,
  descMaterial: Esquema.caracter,
  descEspecificacao: Esquema.caracter,
  cnpj: Esquema.caracter,
  numeroItem: Esquema.inteiro,
  numLote: Esquema.inteiro,
  quantidadeItem: Esquema.numero,
  valorUnitario: Esquema.numero,
  valorTotal: Esquema.numero,
  totalGeral: Esquema.numero,
  medidaItem: Esquema.caracter,
  nomeResponsavel: Esquema.caracter,
  cargo: Esquema.caracter,
  marca: Esquema.caracter,
  //texto
  texto: Esquema.caracter,
  processoSEI: Esquema.caracter,
  
  //Campos das despesas
  listaDespesas: Esquema.lista(Esquema.objeto([
    descDespesas : Esquema.caracter,
    dotacao :  Esquema.caracter,
    valorEstimado : Esquema.numero,
  ])),
];

fonte = Dados.dinamico.v2.novo(esquema);

//Parametros do relatório
p_entidade = parametros.p_entidade.selecionado.valor?:nulo;
p_nrProcesso = parametros.p_nrProcesso.selecionado.valor?:nulo;
//p_anoProcesso = parametros.p_anoProcesso.valor?:nulo;
p_tipoTermo = parametros.p_tipoTermo.selecionado.valor?:nulo;
p_data_ass = parametros.p_data_ass.valor?:nulo;
p_especificacaoCompleta  = parametros.p_especificacaoCompleta.selecionado.valor?:nulo;
p_responsavel = parametros.p_responsavel.selecionado?.valor?:"";
//situacao = parametros.situacao.selecionado?.valor;

totalGeral = 0

se(p_entidade) { 
  p_entidade = ("" + p_entidade).expressao(~/[\[\]]/).substituirPor(""); 
}

se(p_responsavel) { 
  p_responsavel = ("" + p_responsavel).expressao(~/[\[\]]/).substituirPor(""); 
}

listaItLotesVencedores = []

fonteItens = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
//filtroItens = "entidade.id = $p_entidade and processoAdministrativo.parametroExercicio.exercicio = $p_anoProcesso and processoAdministrativo.numeroProcesso = $p_nrProcesso and situacao in ('VENCEU','CREDENCIADO')"
filtroItens = "entidade.id = $p_entidade and processoAdministrativo.id = $p_nrProcesso and situacao in ('VENCEU','CREDENCIADO')"
dadosItens = fonteItens.busca(criterio: filtroItens, campos: "percentualPropostoDecimal, processoAdministrativo(id,dataProcesso, numeroProcessoFiltro, numeroProtocolo, anoProtocolo,numeroProcesso, objeto, formaJulgamento(formaEspecial,tipoJulgamento),entidade(id, nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),parametroExercicio(exercicio),formaContratacao(modalidade(sigla,descricao), numeroSequencial,anoSequencial,dataAberturaEnvelope), camposAdicionais(SEI(numero_SEI))),itemPropostaParticipante(valorUnitarioPercentual, item(numero,total,configuracao(material(descricao,unidadeMedida(simbolo)),materialEspecificacao(descricao)),status),quantidade,valorUnitarioPercentual, valorTotal,marca),lote(numeroLote,id),participante(id,fornecedor(pessoa(id,nome,cpfCnpj),situacao)),participante(consorcio(nomeConsorcio))", ordenacao: "processoAdministrativo.numeroProcesso")

idProc = 0;

percorrer (dadosItens) { itemItens -> 
  
  if (itemItens.participante.consorcio.nomeConsorcio == ""){
    nomeParticipante = itemItens.participante.fornecedor.pessoa.nome
  }else{
    nomeParticipante = itemItens.participante.consorcio.nomeConsorcio
  }
  
  idPart = itemItens.participante.id
  idLote = itemItens.lote.id
  idProc = itemItens.processoAdministrativo.id
  idFornec = itemItens.participante.fornecedor.pessoa.id
  tipoJulgamento = itemItens.processoAdministrativo.formaJulgamento.tipoJulgamento
  isPercentual = itemItens.processoAdministrativo.formaJulgamento.formaEspecial in  ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA","MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"]
  imprimir "isPercentual --> " + isPercentual
  especial = itemItens.processoAdministrativo.formaJulgamento.formaEspecial

  //Váriaves comuns em
  numLote = itemItens.lote.numeroLote?:0;
  descModalidade = itemItens.processoAdministrativo.formaContratacao.modalidade.descricao?:"";
  numeroLicitacao = itemItens.processoAdministrativo.formaContratacao.numeroSequencial?:0;
  anoLicitacao = itemItens.processoAdministrativo.formaContratacao.anoSequencial?:0;
  numProc = itemItens.processoAdministrativo.numeroProcessoFiltro?:"";
  numeroProtocolo = itemItens.processoAdministrativo.numeroProtocolo?:"";
  anoProtocolo = itemItens.processoAdministrativo.anoProtocolo?:"";
  exercProc = itemItens.processoAdministrativo.parametroExercicio.exercicio?:0;
  objeto = itemItens.processoAdministrativo.objeto?:"";
  entidadeNome = itemItens.processoAdministrativo.entidade.nome?:"";
  entidadeCnpj = itemItens.processoAdministrativo.entidade.cnpj?:"";
  entidadeTelefone = itemItens.processoAdministrativo.entidade.telefone?:"";
  entidadeEndereco = itemItens.processoAdministrativo.entidade.endereco?:"";
  entidadeNumero = itemItens.processoAdministrativo.entidade.numero?:"";
  entidadeBairro = itemItens.processoAdministrativo.entidade.bairro?:"";
  entidadeCep = itemItens.processoAdministrativo.entidade.cep?:nulo;
  entidadeNomeMunicipio = itemItens.processoAdministrativo.entidade.nomeMunicipio?:"";
  nomeFornec = nomeParticipante;
  processoSEI = itemItens.processoAdministrativo?.camposAdicionais?.SEI?.numero_SEI?:null;
  
  cnpj = itemItens.participante.fornecedor.pessoa.cpfCnpj;
  campoFormatado = ""
  
  se(cnpj.size() == 14){
    campoFormatado = cnpj.subTexto(0,2) + ".";
    campoFormatado += cnpj.subTexto(2,3) + ".";
    campoFormatado += cnpj.subTexto(5,3) + "/";
    campoFormatado += cnpj.subTexto(8,4) + "-";
    campoFormatado += cnpj.subTexto(12,2);
  }
  se(cnpj.size() == 11){
    campoFormatado = cnpj.subTexto(0,3) + ".";
    campoFormatado += cnpj.subTexto(3,3) + ".";
    campoFormatado += cnpj.subTexto(6,3) + "-";
    campoFormatado += cnpj.subTexto(9,2);
  }
  //imprimir campoFormatado
  
  dataProcesso = itemItens.processoAdministrativo.dataProcesso.format("dd/MM/yyyy")?:"";
  valorUnitario = itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0;
  valorTotal = itemItens.itemPropostaParticipante.valorTotal?:0.0;
  idproc = itemItens.processoAdministrativo.id?:0;
  siglaModalidade = itemItens.processoAdministrativo.formaContratacao.modalidade.sigla?:""
  marca = itemItens.itemPropostaParticipante.marca?:"";
  
  if(tipoJulgamento == 'ITEM'){
    imprimir "ITEM"
    
    if (itemItens.processoAdministrativo.formaJulgamento.formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
      valorTotalPerc = ((1 - (itemItens.itemPropostaParticipante.valorUnitarioPercentual/100)) * itemItens.itemPropostaParticipante.item.total)
    }else{
      (itemItens.processoAdministrativo.formaJulgamento.formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"])
      valorTotalPerc = ((1 + (itemItens.itemPropostaParticipante.valorUnitarioPercentual/100)) * itemItens.itemPropostaParticipante.item.total)
    }
    
    totalGeral += isPercentual ? valorTotalPerc : itemItens.itemPropostaParticipante.valorTotal?:0.0
    listaItLotesVencedores << [
      especial:especial?:"",
      numLote: numLote,
      descModalidade: descModalidade,
      siglaModalidade: siglaModalidade,
      numeroLicitacao: numeroLicitacao,
      anoLicitacao: anoLicitacao,
      numProc: numProc,
      numeroProtocolo: numeroProtocolo,
      anoProtocolo: anoProtocolo,
      exercProc: exercProc,
      objeto: objeto,
      entidadeNome: entidadeNome,
      entidadeCnpj: entidadeCnpj,
      entidadeTelefone: entidadeTelefone,
      entidadeEndereco: entidadeEndereco,
      entidadeNumero: entidadeNumero,
      entidadeBairro: entidadeBairro,
      entidadeCep: entidadeCep,
      entidadeNomeMunicipio: entidadeNomeMunicipio,
      nomeFornec: nomeFornec,
      cnpj: campoFormatado,
      descMaterial: itemItens.itemPropostaParticipante.item.configuracao.material.descricao?:"",
      descEspecificacao: itemItens.itemPropostaParticipante.item.configuracao.materialEspecificacao.descricao?:"",
      numeroItem: itemItens.itemPropostaParticipante.item.numero?:0,
      quantidadeItem: itemItens.itemPropostaParticipante.quantidade?:0.0,
      medidaItem: itemItens.itemPropostaParticipante.item.configuracao.material.unidadeMedida.simbolo?:"",
      marca: itemItens.itemPropostaParticipante.marca?:"",
      /*valorUnitario: itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0,
valorTotal: itemItens.itemPropostaParticipante.valorTotal?:0.0,*/
      valorUnitario: itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0,
      valorTotal: isPercentual ? valorTotalPerc : (itemItens.itemPropostaParticipante.valorTotal?:0.0), //ticket 57396
      processoSEI: processoSEI
    ]
    imprimir "teste = " + listaItLotesVencedores
    //imprimir especial
  } else if (tipoJulgamento == 'LOTE'){
    imprimir "LOTE"
    
    fonteParticItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
    filtroParticItens = "processoAdministrativo.id = $idProc and participante.id = $idPart"
    
    dadosParticItens = fonteParticItens.busca(criterio: filtroParticItens, campos: "item(total,configuracao(valorTotal)),quantidade,valorUnitarioPercentual, valorTotal,marca,processoAdministrativo(numeroProcesso,dataProcesso,formaContratacao(numeroSequencial, dataAberturaEnvelope, modalidade(sigla,descricao)),parametroExercicio(exercicio), entidade(nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),objeto),item(material(descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao), numero, loteItem(id(processoAdministrativoLote(numeroLote)))), participante(fornecedor(pessoa(nome))),participanteClassificacao(situacao)", ordenacao: "processoAdministrativo.numeroProcesso")
    
    percorrer (dadosParticItens) { itemParticItens ->
      
      if (itemItens.processoAdministrativo.formaJulgamento.formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
        valorTotalPerc = (((1 - itemItens.percentualPropostoDecimal/100)) * itemParticItens.item.total)
      }else{
        (itemItens.processoAdministrativo.formaJulgamento.formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"])
        valorTotalPerc = ((1 + (itemItens.percentualPropostoDecimal/100)) * itemParticItens.item.total)   
      }
      
      descMaterial = itemParticItens.item.material.descricao
      
      if(itemParticItens.item.loteItem.id.processoAdministrativoLote.numeroLote == numLote){ 
        
        totalGeral += itemParticItens.valorTotal?:0.0
        listaItLotesVencedores << [
          especial:especial?:"",
          descModalidade: descModalidade?:"",
          siglaModalidade:siglaModalidade?:"",
          numeroLicitacao: numeroLicitacao?:0,
          anoLicitacao: anoLicitacao?:0,
          numProc: numProc?:0,
          numeroProtocolo: numeroProtocolo,
          anoProtocolo: anoProtocolo,
          exercProc: exercProc?:0,
          objeto: objeto?:"",
          entidadeNome: entidadeNome?:"",
          entidadeCnpj: entidadeCnpj?:"",
          entidadeTelefone: entidadeTelefone?:"",
          entidadeEndereco: entidadeEndereco?:"",
          entidadeNumero: entidadeNumero?:"",
          entidadeBairro: entidadeBairro?:"",
          entidadeCep: entidadeCep,
          entidadeNomeMunicipio: entidadeNomeMunicipio?:"",
          nomeFornec: nomeFornec?:"",
          cnpj: campoFormatado,
          descMaterial: itemParticItens.item.material.descricao?:"",
          descEspecificacao: itemParticItens.item.materialEspecificacao.descricao?:"",
          numeroItem: itemParticItens.item.numero?:0,
          quantidadeItem: itemParticItens.quantidade?:0.0,
          medidaItem: itemParticItens.item.material.unidadeMedida.simbolo?:"",
          marca: itemParticItens.marca?:"",
          valorUnitario: isPercentual ? itemItens.percentualPropostoDecimal: (itemParticItens.valorUnitarioPercentual?:0.0),
          valorTotal: isPercentual? valorTotalPerc : (itemParticItens.valorTotal?:0.0),
          numLote: itemParticItens.item.loteItem.id.processoAdministrativoLote.numeroLote?:0,
          dataProcesso:itemParticItens.processoAdministrativo.dataProcesso.format("dd/MM/yyyy"),
          processoSEI: processoSEI
        ]
      }
    }
  } else {
    imprimir "GLOBAL"
    //Aqui busca a forma de julgamento global
    fonteGlobal = Dados.compras.v1.processosAdministrativos.itens;
    
    filtroGlobal = "configuracao.processoAdministrativo.id = $idProc"
    
    dadosGlobal = fonteGlobal.busca(criterio: filtroGlobal, campos: "configuracao(quantidade,valorTotal,valorUnitario), material(descricao, unidadeMedida(simbolo)),materialEspecificacao(descricao),numero")
    
    percorrer (dadosGlobal) { fonteGlobal -> 
      fontePropostaGlobal = Dados.compras.v1.processosAdministrativos.participantes.itens;
      
      filtroPropostaGlobal = "processoAdministrativo.id = $idProc and participante.fornecedor.id = $idFornec and item.numero = $fonteGlobal.numero"
      
      dadosPropostaGlobal = fontePropostaGlobal.busca(criterio: filtroPropostaGlobal, campos: "quantidade,valorUnitarioPercentual, valorTotal,marca", primeiro: true)
      totalGeral += dadosPropostaGlobal.valorTotal?:0.0
      listaItLotesVencedores << [
        especial:especial?:"",
        descModalidade: descModalidade?:"",
        siglaModalidade:siglaModalidade?:"",
        numeroLicitacao: numeroLicitacao?:0,
        anoLicitacao: anoLicitacao?:0,
        numProc: numProc?:0,
        numeroProtocolo: numeroProtocolo,
        anoProtocolo: anoProtocolo,
        exercProc: exercProc?:0,
        objeto: objeto?:"",
        entidadeNome: entidadeNome?:"",
        entidadeCnpj: entidadeCnpj?:"",
        entidadeTelefone: entidadeTelefone?:"",
        entidadeEndereco: entidadeEndereco?:"",
        entidadeNumero: entidadeNumero?:"",
        entidadeBairro: entidadeBairro?:"",
        entidadeCep: entidadeCep,
        entidadeNomeMunicipio: entidadeNomeMunicipio?:"",
        nomeFornec: nomeFornec?:"",
        cnpj: campoFormatado,
        descMaterial: fonteGlobal.material.descricao?:"",
        descEspecificacao: fonteGlobal.materialEspecificacao.descricao?:"",
        numeroItem: fonteGlobal.numero?:0,
        quantidadeItem: dadosPropostaGlobal.quantidade?:0.0,
        medidaItem: fonteGlobal.material.unidadeMedida.simbolo?:"",
        marca: dadosPropostaGlobal.marca?:"",
        valorUnitario: isPercentual ? itemItens.percentualPropostoDecimal: (dadosPropostaGlobal.valorUnitarioPercentual?:0.0),
        valorTotal: isPercentual? valorTotalPerc: (dadosPropostaGlobal.valorTotal?:0.0),
        numLote: 0,
        dataProcesso: dataProcesso,
        processoSEI: processoSEI
      ]
    }                                                                                 
  }
  
  formaContrato = Dados.compras.v1.processosAdministrativos.formasContratacao.busca(criterio: "id = $idProc",campos: "fundamentacaoLegal(texto, ano, lei, artigo, inciso, ordem)", primeiro:true)
  txtFormaContrato = "Lei "+formaContrato.fundamentacaoLegal.lei+"/"+formaContrato.fundamentacaoLegal.ano+", Art."+formaContrato.fundamentacaoLegal.artigo+", "+formaContrato.fundamentacaoLegal.inciso
  
  texto = "A autoridade competente, no uso das atribuições que lhe são conferidas, nos termos da Legislação em vigor, especialmente a $txtFormaContrato, resolve: "
  
}

percorrer(listaItLotesVencedores){
  //imprimir "item: $item \n"
}


/*termina aqui os itens/lotes/global*/

// Começa a buscar a data de homologacao
dataHomologacao = "";
camposHomologa = "dhAto";
filtroHomologa = "processoAdministrativo.id = $idProc";
fonteHomologa = Dados.compras.v1.processosAdministrativos.atosFinais.busca(criterio: filtroHomologa, campos:camposHomologa);

percorrer(fonteHomologa){dtHomologa ->
  
  dataHomologacao = dtHomologa.dhAto.format("dd/MM/yyyy")?:"";
  
}

// Começa a buscar as despesas do Processo ADM.

listaDespesas = [];

fonteDespesas = Dados.compras.v1.processosAdministrativos.despesas;
//filtroDespesas = "entidade.id = $p_entidade and processoAdm.numeroProcesso = $p_nrProcesso and parametroExercicio.exercicio = $p_anoProcesso and processoAdm.id = $idProc"
filtroDespesas = "entidade.id = $p_entidade and processoAdm.id = $p_nrProcesso"
dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas,campos: "despesa(descricao, mascara), valorEstimado")

percorrer (dadosDespesas) { itemDespesas ->
  listaDespesas << [
    descDespesas : itemDespesas.despesa.descricao?:"",
    dotacao :  itemDespesas.despesa.mascara?:"",
    valorEstimado : itemDespesas.valorEstimado?:0.0
  ]
}

fonteResponsaveis = Dados.compras.v1.pessoas.responsaveis;


if (p_responsavel == "") {
  filtroResponsaveis = ""
}else{
  filtroResponsaveis = "id = $p_responsavel"
}

dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "pessoa(nome), cargo(nome)")

percorrer (dadosResponsaveis) { itemResponsaveis ->
  
  if (p_responsavel == ""){
    nomeResponsavel = ""
    cargo = ""
  } else {
    
    nomeResponsavel = itemResponsaveis.pessoa.nome?:"";
    cargo = itemResponsaveis.cargo.nome?:""
  }
}
//imprimir listaItLotesVencedores
percorrer(listaItLotesVencedores){ itensLotes ->
  
  registro = [
    especial:especial?:"",
    entidadeNome: itensLotes.entidadeNome,
    entidadeCnpj: itensLotes.entidadeCnpj,
    entidadeBairro: itensLotes.entidadeBairro,
    entidadeEndereco: itensLotes.entidadeEndereco,
    entidadeNumero: itensLotes.entidadeNumero,
    entidadeCep: itensLotes.entidadeCep,
    entidadeTelefone: itensLotes.entidadeTelefone,
    entidadeNomeMunicipio: itensLotes.entidadeNomeMunicipio,
    exercProc: itensLotes.exercProc,
    numProc: itensLotes.numProc,
    numeroProtocolo: itensLotes.numeroProtocolo,
    anoProtocolo: itensLotes.anoProtocolo,   
    objeto: itensLotes.objeto,
    numeroLicitacao: itensLotes.numeroLicitacao,
    anoLicitacao: itensLotes.anoLicitacao,
    descModalidade: itensLotes.descModalidade,
    siglaModalidade:itensLotes.siglaModalidade,
    nomeFornec: itensLotes.nomeFornec,
    cnpj: itensLotes.cnpj,
    descMaterial: itensLotes.descMaterial,
    descEspecificacao: itensLotes.descEspecificacao,
    numeroItem: itensLotes.numeroItem,
    numLote: itensLotes.numLote,
    quantidadeItem: itensLotes.quantidadeItem,
    medidaItem: itensLotes.medidaItem,
    marca: itensLotes.marca,
    valorUnitario: itensLotes.valorUnitario,
    valorTotal: itensLotes.valorTotal,       
    dataProcesso: dataProcesso,
    idproc: idproc,
    totalGeral:totalGeral,
    dataHomologacao:dataHomologacao,
    listaDespesas:listaDespesas,
    nomeResponsavel:nomeResponsavel,
    cargo: cargo,
    texto: texto,
    processoSEI: processoSEI
  ]
  imprimir registro
  fonte.inserirLinha(registro);
}

retornar fonte;