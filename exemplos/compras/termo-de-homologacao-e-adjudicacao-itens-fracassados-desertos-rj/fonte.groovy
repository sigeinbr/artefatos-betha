/*termo de homologação e Adjudicação (por item, por lote, global)*/
/*Pedro Souza - pedro.henrique2 - Atualizado dia 15/05/2025, ticket 51884, os itens quando a forma de julgamento era por lote não estavam aparecendo.*/
/*Pedro Souza - pedro.henrique2 - Atualizado dia 26/06/2025, sem ticket pedido da Camila, alterado para buscar apenas os itens que foram fracassados ou desertos.*/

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
  nomeFornec: Esquema.caracter,
  descMaterial: Esquema.caracter,
  descEspecificacao: Esquema.caracter,
  numeroItem: Esquema.inteiro,
  numLote: Esquema.inteiro,
  quantidadeItem: Esquema.numero,
  valorUnitario: Esquema.numero,
  valorTotal: Esquema.numero,
  situacao: Esquema.caracter,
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
p_entidade = parametros.p_entidade.selecionado.valor?:nulo;
p_tipoTermo = parametros.p_tipoTermo.selecionado.valor?:nulo;
p_data_ass = parametros.p_data_ass.valor?:nulo;
p_especificacaoCompleta  = parametros.p_especificacaoCompleta.selecionado.valor?:nulo;
p_responsavel = parametros.p_responsavel.selecionado?.valor?:"";
p_processoAno = parametros.p_processoAno.selecionado?.valor?:"";

totalGeral = 0

if(p_entidade) { 
  p_entidade = ("" + p_entidade).expressao(~/[\[\]]/).substituirPor(""); 
}

if(p_responsavel) { 
  p_responsavel = ("" + p_responsavel).expressao(~/[\[\]]/).substituirPor(""); 
}

fonteEntidades = Dados.compras.v1.entidades;
filtroEntidades = "id = $p_entidade"
dadosEntidades = fonteEntidades.busca(criterio: filtroEntidades,campos: "nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio")

percorrer (dadosEntidades) { itemEntidades ->
  entidadeNome = itemEntidades.nome?:"";
  entidadeCnpj = itemEntidades.cnpj?:"";
  entidadeTelefone = itemEntidades.telefone?:"";
  entidadeEndereco = itemEntidades.endereco?:"";
  entidadeNumero = itemEntidades.numero?:"";
  entidadeBairro = itemEntidades.bairro?:"";
  entidadeCep = itemEntidades.cep?:"";
  entidadeNomeMunicipio = itemEntidades.nomeMunicipio?:"";
}

//filtroProcessos = "entidade.id = $p_entidade and numeroProcesso = $p_nrProcesso and parametroExercicio.exercicio = $p_anoProcesso";

fonteParticipantes = Dados.compras.v1.processosAdministrativos.participantes;
filtroParticipantes = "entidade.id = $p_entidade and processoAdministrativo.id = $p_processoAno"
dadosParticipantes = fonteParticipantes.busca(criterio: filtroParticipantes,campos: "processoAdministrativo(id, dataProcesso,  formaJulgamento(tipoJulgamento, formaEspecial), formaContratacao(modalidade(descricao, sigla), numeroSequencial, anoSequencial), numeroProcesso, parametroExercicio(exercicio), objeto), entidade(nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio), fornecedor(pessoa(id, nome))", ordenacao: 'processoAdministrativo.id')
percorrer (dadosParticipantes) { idProcesso ->
  processoId = idProcesso.processoAdministrativo.id
  tipoJulgamento = idProcesso.processoAdministrativo.formaJulgamento.tipoJulgamento;
  formaEspecial = idProcesso.processoAdministrativo.formaJulgamento.formaEspecial;
  descModalidade = idProcesso.processoAdministrativo.formaContratacao.modalidade.descricao?:"";
  siglaModalidade = idProcesso.processoAdministrativo.formaContratacao.modalidade.sigla?:"";
  numeroLicitacao = idProcesso.processoAdministrativo.formaContratacao.numeroSequencial?:0;
  anoLicitacao = idProcesso.processoAdministrativo.formaContratacao.anoSequencial?:0;
  numProc = idProcesso.processoAdministrativo.numeroProcesso?:"";
  exercProc = idProcesso.processoAdministrativo.parametroExercicio.exercicio?:0;
  objeto = idProcesso.processoAdministrativo.objeto?:"";
  idFornec = idProcesso.fornecedor?.pessoa?.id?:"";
  nomeFornec = idProcesso.fornecedor?.pessoa?.nome?:"";
  anoLei = idProcesso.processoAdministrativo.formaContratacao.fundamentacaoLegal.ano?:nulo;
  numeroLei = idProcesso.processoAdministrativo.formaContratacao.fundamentacaoLegal.lei?:nulo;
  artigoLei = idProcesso.processoAdministrativo.formaContratacao.fundamentacaoLegal.artigo?:nulo;
  incisoLei = idProcesso.processoAdministrativo.formaContratacao.fundamentacaoLegal.inciso?:"";
  dataProcesso = idProcesso.processoAdministrativo.dataProcesso.format("dd/MM/yyyy")?:"";
}

listaItLotesVencedores = []

if(tipoJulgamento == 'ITEM'){
  imprimir "ITEM"
  
  fonteItens = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
  filtroItens = "processoAdministrativo.id = $processoId and situacao in ('DESCLASSIFICADO', 'CANCELADO', 'INABILITADO', 'DESCREDENCIADO', 'DESCLASSIFICADO_LANCE', 'NAO_COTOU', 'PERDEU')";
  dadosItens = fonteItens.busca(criterio: filtroItens, campos: "percentualPropostoDecimal, processoAdministrativo(dataProcesso, numeroProcesso, objeto, formaJulgamento(formaEspecial,tipoJulgamento),entidade(id, nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),parametroExercicio(exercicio),formaContratacao(modalidade(sigla,descricao), numeroSequencial, anoSequencial,  dataAberturaEnvelope, fundamentacaoLegal(ano, lei, artigo, inciso))),itemPropostaParticipante(item(numero,status,configuracao(material(descricao,unidadeMedida(simbolo)),materialEspecificacao(descricao)),status),quantidade,valorUnitarioPercentual, valorTotal,marca),lote(numeroLote,id),participante(id,fornecedor(pessoa(id,nome),situacao)),participante(consorcio(nomeConsorcio)), situacao", ordenacao: "processoAdministrativo.numeroProcesso").collect{it}.unique{it.itemPropostaParticipante.item.numero}
  
  for(def itemItens in dadosItens){
    
    if(!(itemItens.itemPropostaParticipante?.item?.status in ['FRACASSADO', 'DESERTO'])){
      continue
    }
    
    //if(itemItens.itemPropostaParticipante.item.status != 'DESERTO') { continue; } //COM-28794: Desconsidera itens cancelados
    //imprimir "Codigo $itemItens.itemPropostaParticipante.item.numero NOME $itemItens.itemPropostaParticipante.item.configuracao.material.descricao"
    
    if (itemItens.participante.consorcio.nomeConsorcio == ""){
      nomeParticipante = itemItens.participante.fornecedor.pessoa.nome
    }else{
      nomeParticipante = itemItens.participante.consorcio.nomeConsorcio
    }
    
    idPart = itemItens.participante.id
    idLote = itemItens.lote.id
    idFornec = itemItens.participante.fornecedor.pessoa.id
    //tipoJulgamento = itemItens.processoAdministrativo.formaJulgamento.tipoJulgamento
    formaEspecial = itemItens.processoAdministrativo.formaJulgamento.formaEspecial;
    ehPercentual = formaEspecial in  ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA","MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"];
    
    //Váriaves comuns em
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
    entidadeEndereco = itemItens.processoAdministrativo.entidade.endereco?:"";
    entidadeNumero = itemItens.processoAdministrativo.entidade.numero?:"";
    entidadeBairro = itemItens.processoAdministrativo.entidade.bairro?:"";
    entidadeCep = itemItens.processoAdministrativo.entidade.cep?:"";
    entidadeNomeMunicipio = itemItens.processoAdministrativo.entidade.nomeMunicipio?:"";
    nomeFornec = nomeParticipante;
    valorUnitario= itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0;
    valorTotal= itemItens.itemPropostaParticipante.valorTotal?:0.0;
    siglaModalidade = itemItens.processoAdministrativo.formaContratacao.modalidade.sigla?:"";
    anoLei = itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.ano?:nulo;
    numeroLei = itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.lei?:nulo;
    artigoLei = itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.artigo?:nulo;
    incisoLei = itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.inciso?:"";
    
    if (formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
      valorTotalPerc = (((1 - valorUnitario/100)) * valorTotal);
    } else if(formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"]){   		
      valorTotalPerc = ((1 + (valorUnitario/100)) * valorTotal)   
    }
    
    totalGeral += ehPercentual ? valorTotalPerc : (itemItens.itemPropostaParticipante.valorTotal?:0.0);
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
        entidadeEndereco: entidadeEndereco,
        entidadeNumero: entidadeNumero,
        entidadeBairro: entidadeBairro,
        entidadeCep: entidadeCep,
        entidadeNomeMunicipio: entidadeNomeMunicipio,
        nomeFornec: nomeFornec,
        descMaterial: itemItens.itemPropostaParticipante.item.configuracao.material.descricao?:"",
        descEspecificacao: itemItens.itemPropostaParticipante.item.configuracao.materialEspecificacao.descricao?:"",
        numeroItem: itemItens.itemPropostaParticipante.item.numero?:0,
        quantidadeItem: itemItens.itemPropostaParticipante.quantidade?:0.0,
        medidaItem: itemItens.itemPropostaParticipante.item.configuracao.material.unidadeMedida.simbolo?:"",
        marca: itemItens.itemPropostaParticipante.marca?:"",
        valorUnitario: itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0,
        valorTotal: ehPercentual ? valorTotalPerc : itemItens.itemPropostaParticipante.valorTotal?:0.0,
        situacao: itemItens.itemPropostaParticipante.item.status
      ]
    //imprimir listaItLotesVencedores
  }
  
} else if (tipoJulgamento == 'LOTE'){
  imprimir "LOTE"
    
  fonteParticItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
  filtroParticItens = "processoAdministrativo.id = $processoId"
  dadosParticItens = fonteParticItens.busca(criterio: filtroParticItens, campos: "item(total,configuracao(valorTotal)),quantidade,valorUnitarioPercentual, valorTotal,marca,processoAdministrativo(numeroProcesso,dataProcesso,formaContratacao(numeroSequencial, dataAberturaEnvelope, modalidade(sigla,descricao)),parametroExercicio(exercicio), entidade(nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),objeto),item(status, material(descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao), numero, loteItem(id(processoAdministrativoLote(numeroLote, status)))), participante(fornecedor(pessoa(nome))),participanteClassificacao(situacao, percentualPropostoDecimal, lote(numeroLote))", ordenacao: "processoAdministrativo.numeroProcesso").collect { it }.findAll { it.item.loteItem.id.processoAdministrativoLote.status in ["FRACASSADO", "DESERTO"] }.unique { it.item.loteItem.id.processoAdministrativoLote.numeroLote + "_" + it.item.numero }  // garante unicidade por lote e item
  
  for(def itemParticItens in dadosParticItens){
    
    imprimir "teste --> " + itemParticItens.item.numero
    
    if (formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
      valorTotalPerc = (((1 - itemParticItens.participanteClassificacao.percentualPropostoDecimal/100)) * itemParticItens.item.total)
    } else if(formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"]){   		
      valorTotalPerc = ((1 + (itemParticItens.participanteClassificacao.percentualPropostoDecimal/100)) * itemParticItens.item.total)
    }
    ehPercentual = formaEspecial in  ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA","MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"];
    
    descMaterial = itemParticItens.item.material.descricao
    
    totalGeral += ehPercentual ? valorTotalPerc : (itemParticItens.valorTotal?:0.0)
    listaItLotesVencedores << [
      descModalidade: descModalidade?:"",
      siglaModalidade: siglaModalidade?:"",
      numeroLicitacao: numeroLicitacao?:0,
      anoLicitacao: anoLicitacao?:0,
      numProc: numProc?:0,
      exercProc: exercProc?:0,
      objeto: objeto?:"",
      entidadeNome: entidadeNome?:"",
      entidadeCnpj: entidadeCnpj?:"",
      entidadeTelefone: entidadeTelefone?:"",
      entidadeEndereco: entidadeEndereco?:"",
      entidadeNumero: entidadeNumero?:"",
      entidadeBairro: entidadeBairro?:"",
      entidadeCep: entidadeCep?:"",
      entidadeNomeMunicipio: entidadeNomeMunicipio?:"",
      nomeFornec: nomeFornec?:"",
      descMaterial: itemParticItens.item.material.descricao?:"",
      descEspecificacao: itemParticItens.item.materialEspecificacao.descricao?:"",
      numeroItem: itemParticItens.item.numero?:0,
      quantidadeItem: itemParticItens.quantidade?:0.0,
      medidaItem: itemParticItens.item.material.unidadeMedida.simbolo?:"",
      marca: itemParticItens.marca?:"",
      valorUnitario: ehPercentual ? itemItens.percentualPropostoDecimal: (itemParticItens.valorUnitarioPercentual?:0.0),
      valorTotal: ehPercentual ? valorTotalPerc : (itemParticItens.valorTotal?:0.0),
      numLote: itemParticItens.item.loteItem.id.processoAdministrativoLote.numeroLote?:0,
      situacao: itemParticItens.item.loteItem.id.processoAdministrativoLote.status
    ]
    imprimir listaItLotesVencedores
  }
  //}    
} else {
  imprimir "GLOBAL"
  //Aqui busca a forma de julgamento global
  fonteGlobal = Dados.compras.v1.processosAdministrativos.itens;
  filtroGlobal = "configuracao.processoAdministrativo.id = $processoId"
  dadosGlobal = fonteGlobal.busca(criterio: filtroGlobal, campos: "configuracao(quantidade,valorTotal,valorUnitario), material(descricao, unidadeMedida(simbolo)),materialEspecificacao(descricao),numero, status")
  
  for(def fonteGlobal in dadosGlobal){
    fontePropostaGlobal = Dados.compras.v1.processosAdministrativos.participantes.itens;
    
    filtroPropostaGlobal = "processoAdministrativo.id = $processoId and participante.fornecedor.id = $idFornec and item.numero = $fonteGlobal.numero";
    camposPropostaGlobal = "quantidade,valorUnitarioPercentual, valorTotal, marca, participanteClassificacao(percentualPropostoDecimal), item(total)";
    dadosPropostaGlobal = fontePropostaGlobal.busca(criterio: filtroPropostaGlobal, campos: camposPropostaGlobal, primeiro: true);
    
    if (formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
      valorTotalPerc = (((1 - dadosPropostaGlobal.participanteClassificacao.percentualPropostoDecimal/100)) * dadosPropostaGlobal.item.total);
    } else if(formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"]){   		
      valorTotalPerc = ((1 + (dadosPropostaGlobal.participanteClassificacao.percentualPropostoDecimal/100)) * dadosPropostaGlobal.item.total);   
    }
    
    totalGeral += ehPercentual ? valorTotalPerc : (dadosPropostaGlobal.valorTotal?:0.0);
      
      listaItLotesVencedores << [
        descModalidade: descModalidade?:"",
        siglaModalidade:siglaModalidade?:"",
        numeroLicitacao: numeroLicitacao?:0,
        anoLicitacao: anoLicitacao?:0,
        numProc: numProc?:0,
        exercProc: exercProc?:0,
        objeto: objeto?:"",
        entidadeNome: entidadeNome?:"",
        entidadeCnpj: entidadeCnpj?:"",
        entidadeTelefone: entidadeTelefone?:"",
        entidadeEndereco: entidadeEndereco?:"",
        entidadeNumero: entidadeNumero?:"",
        entidadeBairro: entidadeBairro?:"",
        entidadeCep: entidadeCep?:"",
        entidadeNomeMunicipio: entidadeNomeMunicipio?:"",
        nomeFornec: nomeFornec?:"",
        descMaterial: fonteGlobal.material.descricao?:"",
        descEspecificacao: fonteGlobal.materialEspecificacao.descricao?:"",
        numeroItem: fonteGlobal.numero?:0,
        quantidadeItem: dadosPropostaGlobal.quantidade?:0.0,
        medidaItem: fonteGlobal.material.unidadeMedida.simbolo?:"",
        marca: dadosPropostaGlobal.marca?:"",
        valorUnitario: ehPercentual ? itemItens.percentualPropostoDecimal: (dadosPropostaGlobal.valorUnitarioPercentual?:0.0),
        valorTotal: ehPercentual ? valorTotalPerc: (dadosPropostaGlobal.valorTotal?:0.0),
        numLote: 0,
        situacao: "FRACASSADO"
      ]
  }  
}

/*termina aqui os itens/lotes/global*/

// Começa a buscar a data de homologacao
dataHomologacao = "";

camposHomologa = "dhAto";

filtroHomologa = "processoAdministrativo.id = $processoId";

fonteHomologa = Dados.compras.v1.processosAdministrativos.atosFinais.busca(criterio: filtroHomologa, campos:camposHomologa);

for(def dtHomologa in fonteHomologa){  
  dataHomologacao = dtHomologa.dhAto.format("dd/MM/yyyy")?:"";  
}

// Começa a buscar as despesas do Processo ADM.

listaDespesas = [];

fonteDespesas = Dados.compras.v1.processosAdministrativos.despesas;

filtroDespesas = "processoAdm.id = $processoId"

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

listaItLotesVencedores.sort{x, y -> x.numLote <=> y.numLote ?: x.nomeFornec <=> y.nomeFornec ?: x.numeroItem <=> y.numeroItem}

for(def itensLotes in listaItLotesVencedores){
  registro = [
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
    objeto: itensLotes.objeto,
    numeroLicitacao: itensLotes.numeroLicitacao,
    anoLicitacao: itensLotes.anoLicitacao,
    descModalidade: itensLotes.descModalidade,
    siglaModalidade:itensLotes.siglaModalidade,
    nomeFornec: itensLotes.nomeFornec,
    descMaterial: itensLotes.descMaterial,
    descEspecificacao: itensLotes.descEspecificacao,
    numeroItem: itensLotes.numeroItem,
    numLote: itensLotes.numLote,
    quantidadeItem: itensLotes.quantidadeItem,
    medidaItem: itensLotes.medidaItem,
    marca: itensLotes.marca,
    valorUnitario: itensLotes.valorUnitario,
    valorTotal: itensLotes.valorTotal,
    situacao: itensLotes.situacao,
    dataProcesso: dataProcesso,
    idproc: processoId,
    totalGeral:totalGeral,
    dataHomologacao:dataHomologacao,
    listaDespesas:listaDespesas,
    nomeResponsavel:nomeResponsavel,
    cargo: cargo,
    ehPercentual: ehPercentual ? 'SIM' : 'NAO',
    anoLei: anoLei,
    numeroLei: numeroLei,
    artigoLei: artigoLei,
    incisoLei: incisoLei
    
  ]
  //imprimir registro
  fonte.inserirLinha(registro);
  
}

return fonte;