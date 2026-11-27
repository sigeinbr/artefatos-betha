esquema = [
  //Campos das entidades
  entidadeNome: Esquema.caracter,
  entidadeCnpj: Esquema.caracter,
  entidadeBairro: Esquema.caracter,
  entidadeEndereco: Esquema.caracter,
  entidadeNumero: Esquema.caracter,
  entidadeCep: Esquema.caracter,
  entidadeTelefone: Esquema.caracter,
  entidadeEmail: Esquema.caracter,
  entidadeSite: Esquema.caracter,
  entidadeNomeMunicipio: Esquema.caracter,
  //Campos do Processo ADM.
  exercProc: Esquema.inteiro,
  numProc: Esquema.inteiro,
  objeto: Esquema.caracter,
  numeroLicitacao: Esquema.inteiro,
  anoLicitacao: Esquema.inteiro,
  siglaModalidade: Esquema.caracter,
  descModalidade: Esquema.caracter,
  modalidade: Esquema.caracter,
  dataHomologacao:Esquema.caracter,
  dataProcesso: Esquema.caracter,
  idProc:Esquema.inteiro,
  //Campos dos itens/lotes do Processo
  entidadeParticipante: Esquema.caracter,
  qtdEntidadeParticipante: Esquema.numero,
  valorTotalParticipante: Esquema.numero,
  nomeFornec: Esquema.caracter,
  cpfCnpjFornec: Esquema.caracter,
  marca: Esquema.caracter,
  descMaterial: Esquema.caracter,
  descEspecificacao: Esquema.caracter,
  numeroItem: Esquema.inteiro,
  numLote: Esquema.inteiro,
  quantidadeItem: Esquema.numero,
  valorUnitario: Esquema.numero,
  valorTotal: Esquema.numero,
  totalGeral: Esquema.numero,
  medidaItem: Esquema.caracter,
  nomeResponsavel: Esquema.caracter,
  cargo: Esquema.caracter,
  ehPercentual: Esquema.caracter,
  anoLei: Esquema.inteiro,
  numeroLei: Esquema.inteiro,
  artigoLei: Esquema.inteiro,
  incisoLei: Esquema.caracter,


  //Campos das despesas
  listaDespesas: Esquema.lista(Esquema.objeto([

    descDespesas : Esquema.caracter,
    dotacao :  Esquema.caracter,
    valorEstimado : Esquema.numero,

  ])),


];

fonte = Dados.dinamico.v2.novo(esquema);

//Parametros do relatório
p_entidade = parametros.p_entidade.selecionado?.valor?:nulo;
p_tipoTermo = parametros.p_tipoTermo.selecionado?.valor?:nulo;
p_data_ass = parametros.p_data_ass.valor?:nulo;
p_especificacaoCompleta  = parametros.p_especificacaoCompleta.selecionado?.valor?:nulo;
p_responsavel = parametros.p_responsavel.selecionado?.valor?:"";
p_processoAno = parametros.p_processoAno.selecionado?.valor?:"";
p_marca = parametros.p_marca.selecionado?.valor;
p_aplicaDesconto = parametros.p_aplicaDesconto.selecionado?.valor == "SIM" ? true : false
pDetalharDivisaoEntidade = parametros.pDetalharDivisaoEntidade.selecionado?.valor?:"N"

totalGeral = 0

if(p_entidade) {
  p_entidade = ("" + p_entidade).expressao(~/[\[\]]/).substituirPor("");
}

if(p_responsavel) {
  p_responsavel = ("" + p_responsavel).expressao(~/[\[\]]/).substituirPor("");
}

//filtroProcessos = "entidade.id = $p_entidade and numeroProcesso = $p_nrProcesso and parametroExercicio.exercicio = $p_anoProcesso";
filtroProcessos = "entidade.id = $p_entidade and id = $p_processoAno";
fonteProcessos = Dados.compras.v1.processosAdministrativos;
idProcesso = fonteProcessos.busca(campos: 'id', criterio: filtroProcessos, ordenacao: 'id', primeiro: true)?.id;

fonteAtoFinalItens = Dados.compras.v1.processosAdministrativos.atosFinais.itens;
filtroAtoFinalItens = "processoAdministrativo.id = $idProcesso and situacao = 'HOMOLOGADO'";
itensHomologadosIds = fonteAtoFinalItens.busca(criterio: filtroAtoFinalItens, campos: "item(id)").collect { it.item.id }

listaItLotesVencedores = []

fonteItens = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;

//filtroItens = "processoAdministrativo.id = $idProcesso and situacao in ('VENCEU','CREDENCIADO')";
filtroItens = "processoAdministrativo.id = $idProcesso";

dadosItens = fonteItens.busca(criterio: filtroItens, campos: "situacao, percentualPropostoDecimal, processoAdministrativo(id, situacao, dataProcesso, numeroProcesso, objeto, formaJulgamento(formaEspecial,tipoJulgamento),entidade(id, nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio, email, site),parametroExercicio(exercicio),formaContratacao(modalidade(sigla,descricao), numeroSequencial, anoSequencial, dataAberturaEnvelope, fundamentacaoLegal(ano, lei, artigo, inciso))), itemPropostaParticipante(participanteClassificacao(processoAdministrativo(situacao)), valorUnitarioPercentual, item(id, numero, configuracao(valorUnitario, material(tipoMaterial, descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao), situacao), status), quantidade, valorTotal, marca), lote(numeroLote,id),participante(id,fornecedor(pessoa(id,nome,cpfCnpj),situacao)),participante(consorcio(nomeConsorcio, cnpj))", ordenacao: "processoAdministrativo.numeroProcesso")

for(def itemItens in dadosItens){

  if(itemItens.itemPropostaParticipante?.item?.status == 'CANCELADO'){
    continue;
  } 

  situacaoProcItem = itemItens.processoAdministrativo?.situacao
  
  if(situacaoProcItem != 'HOMOLOGADO' && situacaoProcItem != 'HOMOLOGADO_PARCIALMENTE'){
    continue
  }
  
  //imprimir 'itemItens1: ' + itemItens
  //imprimir 'itemItens: ' + itemItens.itemPropostaParticipante.item.id
  
  /*if(situacaoProcItem == 'HOMOLOGADO_PARCIALMENTE' && !itensHomologadosIds.contains(itemItens.itemPropostaParticipante.item.id)){
    continue
  }*/


  if (!itemItens.participante.consorcio?.nomeConsorcio){
    nomeParticipante = itemItens.participante.fornecedor.pessoa.nome
    cpfCnpjFornec = formataCpfCnpj(itemItens.participante.fornecedor.pessoa.cpfCnpj, false)
  }else{
    nomeParticipante = itemItens.participante.consorcio.nomeConsorcio
    cpfCnpjFornec = formataCpfCnpj(itemItens.participante.consorcio.cnpj, false)
  }

  idPart = itemItens.participante.id
  idLote = itemItens.lote.id
  idFornec = itemItens.participante.fornecedor.pessoa.id
  tipoJulgamento = itemItens.processoAdministrativo.formaJulgamento.tipoJulgamento
  formaEspecial = itemItens.processoAdministrativo.formaJulgamento.formaEspecial;
  ehPercentual = formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA","MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"];

  if(tipoJulgamento == 'GLOBAL'){
    fonteItensGlobal = Dados.compras.v1.processosAdministrativoGlobal.participantes.itens;
    ehVencedorOuCredenciado = fonteItensGlobal.busca(criterio: "processoAdministrativo.id = $idProcesso and situacao in ('VENCEU','CREDENCIADO') and participante.id = $idPart", campos: "situacao, participante(id)").collect{ it }

    if(!ehVencedorOuCredenciado){
      continue
    }
  }else{
    if(itemItens.situacao != 'VENCEU' && itemItens.situacao != 'CREDENCIADO'){
      continue
    }
  }

  numLote = itemItens.lote.numeroLote?:0;
  descModalidade = itemItens.processoAdministrativo.formaContratacao.modalidade.descricao?:"";
  numeroLicitacao = itemItens.processoAdministrativo.formaContratacao.numeroSequencial?:0;
  anoLicitacao = itemItens.processoAdministrativo.formaContratacao.anoSequencial?:0;
  numProc = itemItens.processoAdministrativo.numeroProcesso?:"";
  exercProc = itemItens.processoAdministrativo.parametroExercicio.exercicio?:0;
  objeto = itemItens.processoAdministrativo.objeto?:"";
  entidadeNome = itemItens.processoAdministrativo.entidade.nome?:"";
  entidadeCnpj = itemItens.processoAdministrativo.entidade.cnpj?:"";
  entidadeTelefone = itemItens.processoAdministrativo.entidade.telefone?:"";
  entidadeEmail = itemItens.processoAdministrativo.entidade.email?:"";
  entidadeSite = itemItens.processoAdministrativo.entidade.site?:"";
  entidadeEndereco = itemItens.processoAdministrativo.entidade.endereco?:"";
  entidadeNumero = itemItens.processoAdministrativo.entidade.numero?:"";
  entidadeBairro = itemItens.processoAdministrativo.entidade.bairro?:"";
  entidadeCep = itemItens.processoAdministrativo.entidade.cep?:"";
  entidadeNomeMunicipio = itemItens.processoAdministrativo.entidade.nomeMunicipio?:"";
  nomeFornec = nomeParticipante;
  cpfCnpjFornec = cpfCnpjFornec;
  dataProcesso = itemItens.processoAdministrativo.dataProcesso?.format("dd/MM/yyyy")?:"";
  valorUnitario = itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0;
  valorTotal = itemItens.itemPropostaParticipante.valorTotal?:0.0;
  siglaModalidade = itemItens.processoAdministrativo.formaContratacao.modalidade.sigla?:"";
  anoLei = itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.ano?:nulo;
  numeroLei = itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.lei?:nulo;
  artigoLei = itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.artigo?:nulo;
  incisoLei = itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.inciso?:"";

  fonteEntidadeParticipante = Dados.compras.v1.processoAdministrativoEntidadeParticipanteItem;

  entidadeParticipante = ""
  qtdEntidadeParticipante = 0
  valorTotalPercParticipante = 0.00
  valorTotalPerc = 0.00
  
  if(tipoJulgamento == 'ITEM'){

    valorUnitarioRef = itemItens.itemPropostaParticipante.item.configuracao.valorUnitario?:0.0;
    valorTotalRef = (ehPercentual && valorUnitarioRef) ? valorUnitarioRef * (itemItens.itemPropostaParticipante.quantidade?:0.0) : valorTotal;
    valorTotalItem = ehPercentual ? valorTotalRef : valorTotal;

    if (formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
      valorTotalPerc = (((1 - valorUnitario/100)) * valorTotalRef);
    } else if(formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"]){
      valorTotalPerc = ((1 + (valorUnitario/100)) * valorTotalRef)
    }
    
    if(situacaoProcItem == 'HOMOLOGADO_PARCIALMENTE' && !itensHomologadosIds.contains(itemItens.itemPropostaParticipante.item.id)){
      continue
    }
    
    
    if(ehPercentual && p_aplicaDesconto){
      valorTotalItem = valorTotalPerc
    }

    totalGeral += valorTotalItem;

      criterioEntidadeParticipante = "item.id = $itemItens.itemPropostaParticipante.item.id and entidadeParticipante.processoAdministrativo.id = $itemItens.processoAdministrativo.id"
    dadosEntidadeParticipante = fonteEntidadeParticipante.busca(campos: "item(quantidade, total), quantidadeDistribuida, entidadeParticipante(entidade(nome), processoAdministrativo(situacao))", criterio: criterioEntidadeParticipante).collect{ it }

    if(pDetalharDivisaoEntidade.equals("S") && dadosEntidadeParticipante){
      dadosEntidadeParticipante.each{ itemEntidadeParticipante ->

        entidadeParticipante = itemEntidadeParticipante.entidadeParticipante.entidade.nome
        qtdEntidadeParticipante =  formaEspecial == 'CRED_QTD_RATEADA' ?  itemItens.itemPropostaParticipante.quantidade : itemEntidadeParticipante.quantidadeDistribuida

        if (formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
          valorTotalPercParticipante = (((1 - valorUnitario/100)) * (qtdEntidadeParticipante * valorUnitarioRef));
        } else if(formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"]){
          valorTotalPercParticipante = ((1 + (valorUnitario/100)) * (qtdEntidadeParticipante * valorUnitarioRef))
        }

        listaItLotesVencedores << [
          numLote: numLote,
          descModalidade: descModalidade,
          siglaModalidade: siglaModalidade,
          numeroLicitacao: numeroLicitacao,
          anoLicitacao: anoLicitacao,
          numProc: numProc,
          exercProc: exercProc,
          objeto: objeto,
          entidadeNome: entidadeNome,
          entidadeCnpj: entidadeCnpj,
          entidadeTelefone: entidadeTelefone,
          entidadeEmail: entidadeEmail,
          entidadeSite: entidadeSite,
          entidadeEndereco: entidadeEndereco,
          entidadeNumero: entidadeNumero,
          entidadeBairro: entidadeBairro,
          entidadeCep: entidadeCep,
          entidadeNomeMunicipio: entidadeNomeMunicipio,
          nomeFornec: nomeFornec,
          cpfCnpjFornec: cpfCnpjFornec,
          entidadeParticipante: entidadeParticipante,
          qtdEntidadeParticipante: qtdEntidadeParticipante,
          valorTotalParticipante: (ehPercentual && p_aplicaDesconto) ? valorTotalPercParticipante : qtdEntidadeParticipante * (ehPercentual ? valorUnitarioRef : valorUnitario) ?: 0.0,
          descMaterial: itemItens.itemPropostaParticipante.item.configuracao.material.descricao?:"",
          descEspecificacao: itemItens.itemPropostaParticipante.item.configuracao.materialEspecificacao.descricao?:"",
          numeroItem: itemItens.itemPropostaParticipante.item.numero?:0,
          quantidadeItem: itemItens.itemPropostaParticipante.quantidade?:0.0,
          medidaItem: itemItens.itemPropostaParticipante.item.configuracao.material.unidadeMedida.simbolo?:"",
          marca: itemItens.itemPropostaParticipante.marca?:"",
          valorUnitario: itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0,
          valorTotal: valorTotalItem,
          dataProcesso: dataProcesso
        ]

      }
    }else{
      listaItLotesVencedores << [
        numLote: numLote,
        descModalidade: descModalidade,
        siglaModalidade: siglaModalidade,
        numeroLicitacao: numeroLicitacao,
        anoLicitacao: anoLicitacao,
        numProc: numProc,
        exercProc: exercProc,
        objeto: objeto,
        entidadeNome: entidadeNome,
        entidadeCnpj: entidadeCnpj,
        entidadeTelefone: entidadeTelefone,
        entidadeEmail: entidadeEmail,
        entidadeSite: entidadeSite,
        entidadeEndereco: entidadeEndereco,
        entidadeNumero: entidadeNumero,
        entidadeBairro: entidadeBairro,
        entidadeCep: entidadeCep,
        entidadeNomeMunicipio: entidadeNomeMunicipio,
        nomeFornec: nomeFornec,
        cpfCnpjFornec: cpfCnpjFornec,
        entidadeParticipante: entidadeParticipante,
        qtdEntidadeParticipante: qtdEntidadeParticipante,
        valorTotalParticipante: (ehPercentual && p_aplicaDesconto) ? valorTotalPercParticipante : qtdEntidadeParticipante * (ehPercentual ? valorUnitarioRef : valorUnitario) ?: 0.0,
        descMaterial: itemItens.itemPropostaParticipante.item.configuracao.material.descricao?:"",
        descEspecificacao: itemItens.itemPropostaParticipante.item.configuracao.materialEspecificacao.descricao?:"",
        numeroItem: itemItens.itemPropostaParticipante.item.numero?:0,
        quantidadeItem: itemItens.itemPropostaParticipante.quantidade?:0.0,
        medidaItem: itemItens.itemPropostaParticipante.item.configuracao.material.unidadeMedida.simbolo?:"",
        marca: itemItens.itemPropostaParticipante.marca?:"",
        valorUnitario: itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0,
        valorTotal: valorTotalItem,
        dataProcesso: dataProcesso
      ]
    }

  } else if (tipoJulgamento == 'LOTE'){
    fonteParticItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
    filtroParticItens = "processoAdministrativo.id = $idProcesso and participante.id = $idPart"

    dadosParticItens = fonteParticItens.busca(criterio: filtroParticItens, campos: "item(id, total, status, configuracao(valorTotal)),quantidade,valorUnitarioPercentual, valorTotal,marca,processoAdministrativo(id,numeroProcesso,dataProcesso,formaContratacao(numeroSequencial, dataAberturaEnvelope, modalidade(sigla,descricao)),parametroExercicio(exercicio), entidade(nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),objeto),item(material(descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao), numero, loteItem(id(processoAdministrativoLote(numeroLote)))), participante(fornecedor(pessoa(nome))),participanteClassificacao(situacao)", ordenacao: "processoAdministrativo.numeroProcesso")

    for(def itemParticItens in dadosParticItens){

      if(itemParticItens.item?.status == 'CANCELADO'){
        continue
      }

      if (formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
        valorTotalPerc = (((1 - (itemItens.percentualPropostoDecimal?:0)/100)) * itemParticItens.item.total)
      } else if(formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"]){
        valorTotalPerc = ((1 + ((itemItens.percentualPropostoDecimal?:0)/100)) * itemParticItens.item.total)
      }

      descMaterial = itemParticItens.item.material.descricao

      if(itemParticItens.item.loteItem.id.processoAdministrativoLote.numeroLote == numLote){

        if(situacaoProcItem == 'HOMOLOGADO_PARCIALMENTE' && !itensHomologadosIds.contains(itemParticItens.item.id)){
          continue
        }

        totalGeral += (ehPercentual && p_aplicaDesconto) ? valorTotalPerc : (itemParticItens.valorTotal?:0.0)

        criterioEntidadeParticipante = "item.id = $itemParticItens.item.id and entidadeParticipante.processoAdministrativo.id = $itemParticItens.processoAdministrativo.id"
        dadosEntidadeParticipante = fonteEntidadeParticipante.busca(campos: "item(numero, material(descricao), quantidade, total), quantidadeDistribuida, entidadeParticipante(entidade(nome))", criterio: criterioEntidadeParticipante).collect{ it }

        if(pDetalharDivisaoEntidade.equals("S") && dadosEntidadeParticipante){
          dadosEntidadeParticipante.each{ itemEntidadeParticipante ->

            valorUnitario = itemParticItens.valorUnitarioPercentual
            entidadeParticipante = itemEntidadeParticipante.entidadeParticipante.entidade.nome
            qtdEntidadeParticipante = itemEntidadeParticipante.quantidadeDistribuida
            valorTotalPercParticipante = itemParticItens.quantidade ? (qtdEntidadeParticipante / itemParticItens.quantidade) * valorTotalPerc : 0.0

            listaItLotesVencedores << [
              descModalidade: descModalidade?:"",
              siglaModalidade:siglaModalidade?:"",
              numeroLicitacao: numeroLicitacao?:0,
              anoLicitacao: anoLicitacao,
              numProc: numProc?:0,
              exercProc: exercProc?:0,
              objeto: objeto?:"",
              entidadeNome: entidadeNome?:"",
              entidadeCnpj: entidadeCnpj?:"",
              entidadeTelefone: entidadeTelefone?:"",
              entidadeEmail: entidadeEmail?:"",
              entidadeSite: entidadeSite?:"",
              entidadeEndereco: entidadeEndereco?:"",
              entidadeNumero: entidadeNumero?:"",
              entidadeBairro: entidadeBairro?:"",
              entidadeCep: entidadeCep?:"",
              entidadeNomeMunicipio: entidadeNomeMunicipio?:"",
              nomeFornec: nomeFornec?:"",
              cpfCnpjFornec: cpfCnpjFornec?:"",
              entidadeParticipante: entidadeParticipante,
              qtdEntidadeParticipante: qtdEntidadeParticipante,
              valorTotalParticipante: (ehPercentual && p_aplicaDesconto) ? valorTotalPercParticipante : qtdEntidadeParticipante * valorUnitario ?: 0.0,
              descMaterial: itemParticItens.item.material.descricao?:"",
              descEspecificacao: itemParticItens.item.materialEspecificacao.descricao?:"",
              numeroItem: itemParticItens.item.numero?:0,
              quantidadeItem: itemParticItens.quantidade?:0.0,
              medidaItem: itemParticItens.item.material.unidadeMedida.simbolo?:"",
              marca: itemParticItens.marca?:"",
              valorUnitario: ehPercentual ? itemItens.percentualPropostoDecimal: (itemParticItens.valorUnitarioPercentual?:0.0),
              valorTotal: (ehPercentual && p_aplicaDesconto) ? valorTotalPerc : (itemParticItens.valorTotal?:0.0),
              numLote: itemParticItens.item.loteItem.id.processoAdministrativoLote.numeroLote?:0,
              dataProcesso:itemParticItens.processoAdministrativo.dataProcesso?.format("dd/MM/yyyy")?:""
            ]
          }
        }else{
          listaItLotesVencedores << [
            descModalidade: descModalidade?:"",
            siglaModalidade:siglaModalidade?:"",
            numeroLicitacao: numeroLicitacao?:0,
            anoLicitacao: anoLicitacao,
            numProc: numProc?:0,
            exercProc: exercProc?:0,
            objeto: objeto?:"",
            entidadeNome: entidadeNome?:"",
            entidadeCnpj: entidadeCnpj?:"",
            entidadeTelefone: entidadeTelefone?:"",
            entidadeEmail: entidadeEmail?:"",
            entidadeSite: entidadeSite?:"",
            entidadeEndereco: entidadeEndereco?:"",
            entidadeNumero: entidadeNumero?:"",
            entidadeBairro: entidadeBairro?:"",
            entidadeCep: entidadeCep?:"",
            entidadeNomeMunicipio: entidadeNomeMunicipio?:"",
            nomeFornec: nomeFornec?:"",
            cpfCnpjFornec: cpfCnpjFornec?:"",
            entidadeParticipante: entidadeParticipante,
            qtdEntidadeParticipante: qtdEntidadeParticipante,
            valorTotalParticipante: (ehPercentual && p_aplicaDesconto) ? valorTotalPercParticipante : qtdEntidadeParticipante * valorUnitario ?: 0.0,
            descMaterial: itemParticItens.item.material.descricao?:"",
            descEspecificacao: itemParticItens.item.materialEspecificacao.descricao?:"",
            numeroItem: itemParticItens.item.numero?:0,
            quantidadeItem: itemParticItens.quantidade?:0.0,
            medidaItem: itemParticItens.item.material.unidadeMedida.simbolo?:"",
            marca: itemParticItens.marca?:"",
            valorUnitario: ehPercentual ? itemItens.percentualPropostoDecimal: (itemParticItens.valorUnitarioPercentual?:0.0),
            valorTotal: (ehPercentual && p_aplicaDesconto) ? valorTotalPerc : (itemParticItens.valorTotal?:0.0),
            numLote: itemParticItens.item.loteItem.id.processoAdministrativoLote.numeroLote?:0,
            dataProcesso:itemParticItens.processoAdministrativo.dataProcesso?.format("dd/MM/yyyy")?:""
          ]
        }
      }
    }
  } else {
    //Aqui busca a forma de julgamento global
    fonteGlobal = Dados.compras.v1.processosAdministrativos.itens;

    filtroGlobal = "configuracao.processoAdministrativo.id = $idProcesso"

    dadosGlobal = fonteGlobal.busca(criterio: filtroGlobal, campos: "id, configuracao(processoAdministrativo(id), quantidade, valorTotal, valorUnitario), material(descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao), numero, status")

    for(def fonteGlobal in dadosGlobal){

      if(fonteGlobal.status == 'CANCELADO'){
        continue
      }

      if(situacaoProcItem == 'HOMOLOGADO_PARCIALMENTE' && !itensHomologadosIds.contains(fonteGlobal.id)){
        continue
      }

      fontePropostaGlobal = Dados.compras.v1.processosAdministrativos.participantes.itens;
      filtroPropostaGlobal = "processoAdministrativo.id = $idProcesso and participante.id = $idPart and item.numero = $fonteGlobal.numero";
      camposPropostaGlobal = "quantidade, valorUnitarioPercentual, valorTotal, marca, participanteClassificacao(percentualPropostoDecimal), item(total)";
      dadosPropostaGlobal = fontePropostaGlobal.busca(criterio: filtroPropostaGlobal, campos: camposPropostaGlobal, primeiro: true);

      if(!dadosPropostaGlobal){
        continue
      }

      if (formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
        valorTotalPerc = (((1 - (dadosPropostaGlobal.participanteClassificacao?.percentualPropostoDecimal?:0)/100)) * dadosPropostaGlobal.item.total);
      } else if(formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"]){
        valorTotalPerc = ((1 + ((dadosPropostaGlobal.participanteClassificacao?.percentualPropostoDecimal?:0)/100)) * dadosPropostaGlobal.item.total);
      }

      totalGeral += (ehPercentual && p_aplicaDesconto) ? valorTotalPerc : (dadosPropostaGlobal.valorTotal?:0.0);

        criterioEntidadeParticipante = "item.id = $fonteGlobal.id and entidadeParticipante.processoAdministrativo.id = $fonteGlobal.configuracao.processoAdministrativo.id"
      dadosEntidadeParticipante = fonteEntidadeParticipante.busca(campos: "item(quantidade, total), quantidadeDistribuida, entidadeParticipante(entidade(nome))", criterio: criterioEntidadeParticipante).collect{ it }

      if(pDetalharDivisaoEntidade.equals("S") && dadosEntidadeParticipante){
        dadosEntidadeParticipante.each{ itemEntidadeParticipante ->

          entidadeParticipante = itemEntidadeParticipante.entidadeParticipante.entidade.nome
          qtdEntidadeParticipante = itemEntidadeParticipante.quantidadeDistribuida
          valorUnitario = dadosPropostaGlobal.valorUnitarioPercentual
          valorTotalPercParticipante = dadosPropostaGlobal.quantidade ? (qtdEntidadeParticipante / dadosPropostaGlobal.quantidade) * valorTotalPerc : 0.0
          
          listaItLotesVencedores << [
            descModalidade: descModalidade?:"",
            siglaModalidade:siglaModalidade?:"",
            numeroLicitacao: numeroLicitacao?:0,
            anoLicitacao: anoLicitacao,
            numProc: numProc?:0,
            exercProc: exercProc?:0,
            objeto: objeto?:"",
            entidadeNome: entidadeNome?:"",
            entidadeCnpj: entidadeCnpj?:"",
            entidadeTelefone: entidadeTelefone?:"",
            entidadeEmail: entidadeEmail?:"",
            entidadeSite: entidadeSite?:"",
            entidadeEndereco: entidadeEndereco?:"",
            entidadeNumero: entidadeNumero?:"",
            entidadeBairro: entidadeBairro?:"",
            entidadeCep: entidadeCep?:"",
            entidadeNomeMunicipio: entidadeNomeMunicipio?:"",
            nomeFornec: nomeFornec?:"",
            cpfCnpjFornec: cpfCnpjFornec?:"",
            entidadeParticipante: entidadeParticipante,
            qtdEntidadeParticipante: qtdEntidadeParticipante,
            valorTotalParticipante: (ehPercentual && p_aplicaDesconto) ? valorTotalPercParticipante : qtdEntidadeParticipante * valorUnitario ?: 0.0,
            descMaterial: fonteGlobal.material.descricao?:"",
            descEspecificacao: fonteGlobal.materialEspecificacao.descricao?:"",
            numeroItem: fonteGlobal.numero?:0,
            quantidadeItem: dadosPropostaGlobal.quantidade?:0.0,
            medidaItem: fonteGlobal.material.unidadeMedida.simbolo?:"",
            marca: dadosPropostaGlobal.marca?:"",
            valorUnitario: ehPercentual ? itemItens.percentualPropostoDecimal: (dadosPropostaGlobal.valorUnitarioPercentual?:0.0),
            valorTotal: (ehPercentual && p_aplicaDesconto) ? valorTotalPerc: (dadosPropostaGlobal.valorTotal?:0.0),
            numLote: 0,
            dataProcesso: dataProcesso
          ]
        }
      }else{
        listaItLotesVencedores << [
          descModalidade: descModalidade?:"",
          siglaModalidade:siglaModalidade?:"",
          numeroLicitacao: numeroLicitacao?:0,
          anoLicitacao: anoLicitacao,
          numProc: numProc?:0,
          exercProc: exercProc?:0,
          objeto: objeto?:"",
          entidadeNome: entidadeNome?:"",
          entidadeCnpj: entidadeCnpj?:"",
          entidadeTelefone: entidadeTelefone?:"",
          entidadeEmail: entidadeEmail?:"",
          entidadeSite: entidadeSite?:"",
          entidadeEndereco: entidadeEndereco?:"",
          entidadeNumero: entidadeNumero?:"",
          entidadeBairro: entidadeBairro?:"",
          entidadeCep: entidadeCep?:"",
          entidadeNomeMunicipio: entidadeNomeMunicipio?:"",
          nomeFornec: nomeFornec?:"",
          cpfCnpjFornec: cpfCnpjFornec?:"",
          entidadeParticipante: entidadeParticipante,
          qtdEntidadeParticipante: qtdEntidadeParticipante,
          valorTotalParticipante: (ehPercentual && p_aplicaDesconto) ? valorTotalPercParticipante : qtdEntidadeParticipante * valorUnitario ?: 0.0,
          descMaterial: fonteGlobal.material.descricao?:"",
          descEspecificacao: fonteGlobal.materialEspecificacao.descricao?:"",
          numeroItem: fonteGlobal.numero?:0,
          quantidadeItem: dadosPropostaGlobal.quantidade?:0.0,
          medidaItem: fonteGlobal.material.unidadeMedida.simbolo?:"",
          marca: dadosPropostaGlobal.marca?:"",
          valorUnitario: ehPercentual ? itemItens.percentualPropostoDecimal: (dadosPropostaGlobal.valorUnitarioPercentual?:0.0),
          valorTotal: (ehPercentual && p_aplicaDesconto) ? valorTotalPerc: (dadosPropostaGlobal.valorTotal?:0.0),
          numLote: 0,
          dataProcesso: dataProcesso
        ]
      }
    }
  }
}

/*termina aqui os itens/lotes/global*/
// Começa a buscar a data de homologacao
dataHomologacao = "";

camposHomologa = "dhAto";

filtroHomologa = "processoAdministrativo.id = $idProcesso";

fonteHomologa = Dados.compras.v1.processosAdministrativos.atosFinais.busca(criterio: filtroHomologa, campos:camposHomologa, ordenacao: "dhAto");

for(def dtHomologa in fonteHomologa){
  dataHomologacao = dtHomologa.dhAto?.format("dd/MM/yyyy")?:dataHomologacao;
}

// Começa a buscar as despesas do Processo ADM.
listaDespesas = [];
fonteDespesas = Dados.compras.v1.processosAdministrativos.despesas;
filtroDespesas = "processoAdm.id = $idProcesso"
dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas,campos: "despesa(descricao, mascara), valorEstimado")

for(def itemDespesas in dadosDespesas){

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

nomeResponsavel = ""
cargo = ""

dadosResponsaveis = p_responsavel ? fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "pessoa(nome), cargo(nome)") : []

for(def itemResponsaveis in dadosResponsaveis){

  if (p_responsavel == ""){
    nomeResponsavel = ""
    cargo = ""
  } else {

    nomeResponsavel = itemResponsaveis.pessoa.nome?:"";
    cargo = itemResponsaveis.cargo.nome?:""
  }

}

listaItLotesVencedores.sort{x, y -> x.numLote <=> y.numLote ?: x.nomeFornec <=> y.nomeFornec ?: x.numeroItem <=> y.numeroItem}

for(def itensLotes in listaItLotesVencedores){

  fonte.inserirLinha([
    entidadeNome: itensLotes.entidadeNome,
    entidadeCnpj: itensLotes.entidadeCnpj,
    entidadeBairro: itensLotes.entidadeBairro,
    entidadeEndereco: itensLotes.entidadeEndereco,
    entidadeNumero: itensLotes.entidadeNumero,
    entidadeCep: itensLotes.entidadeCep,
    entidadeTelefone: itensLotes.entidadeTelefone,
    entidadeEmail: itensLotes.entidadeEmail,
    entidadeSite: itensLotes.entidadeSite,
    entidadeNomeMunicipio: itensLotes.entidadeNomeMunicipio,
    exercProc: itensLotes.exercProc,
    numProc: itensLotes.numProc,
    objeto: itensLotes.objeto,
    numeroLicitacao: itensLotes.numeroLicitacao,
    anoLicitacao: itensLotes.anoLicitacao,
    descModalidade: itensLotes.descModalidade,
    siglaModalidade:itensLotes.siglaModalidade,
    entidadeParticipante: itensLotes.entidadeParticipante,
    qtdEntidadeParticipante: itensLotes.qtdEntidadeParticipante,
    valorTotalParticipante: itensLotes.valorTotalParticipante,
    nomeFornec: itensLotes.nomeFornec,
    cpfCnpjFornec: itensLotes.cpfCnpjFornec,
    descMaterial: itensLotes.descMaterial,
    descEspecificacao: itensLotes.descEspecificacao,
    numeroItem: itensLotes.numeroItem,
    numLote: itensLotes.numLote,
    quantidadeItem: itensLotes.quantidadeItem,
    medidaItem: itensLotes.medidaItem,
    marca: itensLotes.marca,
    valorUnitario: itensLotes.valorUnitario,
    valorTotal: itensLotes.valorTotal,
    dataProcesso: itensLotes.dataProcesso?:dataProcesso,
    idProc: idProcesso,
    totalGeral:totalGeral,
    dataHomologacao:dataHomologacao,
    listaDespesas:listaDespesas,
    nomeResponsavel: nomeResponsavel,
    cargo: cargo,
    ehPercentual: ehPercentual ? 'SIM' : 'NAO',
    anoLei: anoLei,
    numeroLei: numeroLei,
    artigoLei: artigoLei,
    incisoLei: incisoLei

  ]);

}

def formataCpfCnpj(pCpfCnpj, ehEntidade){
  if(pCpfCnpj){
    pCpfCnpj = ("" + pCpfCnpj).expressao(~/\D/).substituirPor("");
    if (pCpfCnpj.length() == 11) {
      if(ehEntidade){
        return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
      }else{
        return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}"
      }
    } else if (pCpfCnpj.length() == 14) {
      if(ehEntidade){
        return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
      }else{
        return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}"
      }
    }
    return pCpfCnpj
  }
  return ""
}

return fonte;
