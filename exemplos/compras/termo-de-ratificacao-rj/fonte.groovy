/*termo de homologação e Adjudicação (por item, por lote, global)*/
/*Pedro Souza - pedro.henrique2 - Atualizado dia 04/12/2025, ticket 59693, inclusão do número e ano do protocolo.*/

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
  fundamentoLegal: Esquema.caracter,
  numProc: Esquema.inteiro,
  numeroProtocolo: Esquema.caracter,
  anoProtocolo: Esquema.caracter,
  objeto: Esquema.caracter,
  numeroLicitacao: Esquema.inteiro,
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

//filtroProcessos = "entidade.id = $p_entidade and numeroProcesso = $p_nrProcesso and parametroExercicio.exercicio = $p_anoProcesso";
filtroProcessos = "entidade.id = $p_entidade and id = $p_processoAno";
fonteProcessos = Dados.compras.v1.processosAdministrativos;
idProcesso = fonteProcessos.busca(campos: 'id', criterio: filtroProcessos, ordenacao: 'id', primeiro: true).id;

listaItLotesVencedores = []

fonteItens = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;

filtroItens = "processoAdministrativo.id = $idProcesso and situacao in ('VENCEU','CREDENCIADO')";

dadosItens = fonteItens.busca(criterio: filtroItens, campos: "percentualPropostoDecimal, processoAdministrativo(dataProcesso, numeroProcesso, objeto, numeroProtocolo, anoProtocolo, formaJulgamento(formaEspecial,tipoJulgamento),entidade(id, nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),parametroExercicio(exercicio),formaContratacao(modalidade(sigla,descricao), numeroSequencial, dataAberturaEnvelope, fundamentacaoLegal(ano, lei, artigo, inciso))),itemPropostaParticipante(item(numero,configuracao(material(descricao,unidadeMedida(simbolo)),materialEspecificacao(descricao)),status),quantidade,valorUnitarioPercentual, valorTotal,marca),lote(numeroLote,id),participante(id,fornecedor(pessoa(id,nome),situacao)),participante(consorcio(nomeConsorcio)),processoAdministrativo.formaContratacao.fundamentacaoLegal.ano,processoAdministrativo.formaContratacao.fundamentacaoLegal.lei,processoAdministrativo.formaContratacao.fundamentacaoLegal.artigo,processoAdministrativo.formaContratacao.fundamentacaoLegal.inciso ", ordenacao: "processoAdministrativo.numeroProcesso")

for(def itemItens in dadosItens){
  
  if(itemItens.itemPropostaParticipante.item.status == 'CANCELADO') { continue; } //COM-28794: Desconsidera itens cancelados
  
  if (itemItens.participante.consorcio.nomeConsorcio == ""){
    nomeParticipante = itemItens.participante.fornecedor.pessoa.nome
  }else{
    nomeParticipante = itemItens.participante.consorcio.nomeConsorcio
  }
  
  idPart = itemItens.participante.id
  idLote = itemItens.lote.id
  idFornec = itemItens.participante.fornecedor.pessoa.id
  tipoJulgamento = itemItens.processoAdministrativo.formaJulgamento.tipoJulgamento
  formaEspecial = itemItens.processoAdministrativo.formaJulgamento.formaEspecial;
  ehPercentual = formaEspecial in  ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA","MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"];
  
  anoLei = Caracteres.direita("$itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.ano",2)
  lei = Caracteres.esquerda("$itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.lei",2)+"."+Caracteres.direita("$itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.lei",3)
  artigo = itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.artigo
  inciso = itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.inciso
  
  
  fundamentoLegal = "Lei "+lei+"/"+anoLei+","+"Art."+artigo+","+inciso
  imprimir "fundamentoLegal -- $fundamentoLegal"
  
  //Váriaves comuns em
  numLote = itemItens.lote.numeroLote?:0;
  fundamentoLegal = fundamentoLegal
  descModalidade = itemItens.processoAdministrativo.formaContratacao.modalidade.descricao?:"";
  numeroLicitacao = itemItens.processoAdministrativo.formaContratacao.numeroSequencial?:0;
  numProc = itemItens.processoAdministrativo.numeroProcesso?:"";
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
  entidadeCep = itemItens.processoAdministrativo.entidade.cep?:"";
  entidadeNomeMunicipio = itemItens.processoAdministrativo.entidade.nomeMunicipio?:"";
  nomeFornec = nomeParticipante;
  dataProcesso = itemItens.processoAdministrativo.dataProcesso.format("dd/MM/yyyy")?:"";
  valorUnitario= itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0;
  valorTotal= itemItens.itemPropostaParticipante.valorTotal?:0.0;
  siglaModalidade= itemItens.processoAdministrativo.formaContratacao.modalidade.sigla?:"";
  anoLei = itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.ano?:nulo;
  numeroLei = itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.lei?:nulo;
  artigoLei = itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.artigo?:nulo;
  incisoLei = itemItens.processoAdministrativo.formaContratacao.fundamentacaoLegal.inciso?:"";
  
  if(tipoJulgamento == 'ITEM'){
    
    if (formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
      valorTotalPerc = (((1 - valorUnitario/100)) * valorTotal);
    } else if(formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"]){   		
      valorTotalPerc = ((1 + (valorUnitario/100)) * valorTotal)   
    }
    
    totalGeral += ehPercentual ? valorTotalPerc : (itemItens.itemPropostaParticipante.valorTotal?:0.0);
      listaItLotesVencedores << [
        numLote: numLote,
        descModalidade: descModalidade,
        fundamentoLegal: fundamentoLegal,
        siglaModalidade: siglaModalidade,
        numeroLicitacao: numeroLicitacao,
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
        descMaterial: itemItens.itemPropostaParticipante.item.configuracao.material.descricao?:"",
        descEspecificacao: itemItens.itemPropostaParticipante.item.configuracao.materialEspecificacao.descricao?:"",
        numeroItem: itemItens.itemPropostaParticipante.item.numero?:0,
        quantidadeItem: itemItens.itemPropostaParticipante.quantidade?:0.0,
        medidaItem: itemItens.itemPropostaParticipante.item.configuracao.material.unidadeMedida.simbolo?:"",
        marca: itemItens.itemPropostaParticipante.marca?:"",
        valorUnitario: itemItens.itemPropostaParticipante.valorUnitarioPercentual?:0.0,
        valorTotal: ehPercentual ? valorTotalPerc : itemItens.itemPropostaParticipante.valorTotal?:0.0
      ]
    
  } else if (tipoJulgamento == 'LOTE'){
    
    fonteParticItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
    filtroParticItens = "processoAdministrativo.id = $idProcesso and participante.id = $idPart"
    
    dadosParticItens = fonteParticItens.busca(criterio: filtroParticItens, campos: "item(total,configuracao(valorTotal)),quantidade,valorUnitarioPercentual, valorTotal,marca,processoAdministrativo(numeroProcesso,dataProcesso,formaContratacao(numeroSequencial, dataAberturaEnvelope, modalidade(sigla,descricao)),parametroExercicio(exercicio), entidade(nome, cnpj, telefone, endereco, numero, bairro, cep, nomeMunicipio),objeto),item(material(descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao), numero, loteItem(id(processoAdministrativoLote(numeroLote)))), participante(fornecedor(pessoa(nome))),participanteClassificacao(situacao)", ordenacao: "processoAdministrativo.numeroProcesso")
    
    for(def itemParticItens in dadosParticItens){
      
      if (formaEspecial in ["MAIOR_DESCONTO_ITEM","MAIOR_DESCONTO_TABELA"]) {
        valorTotalPerc = (((1 - itemItens.percentualPropostoDecimal/100)) * itemParticItens.item.total)
      } else if(formaEspecial in ["MENOR_ADICIONAL_TABELA","MENOR_TAXA_ADMINISTRATIVA"]){   		
        valorTotalPerc = ((1 + (itemItens.percentualPropostoDecimal/100)) * itemParticItens.item.total)   
      }
      
      descMaterial = itemParticItens.item.material.descricao
      
      if(itemParticItens.item.loteItem.id.processoAdministrativoLote.numeroLote == numLote){
        totalGeral += ehPercentual ? valorTotalPerc : (itemParticItens.valorTotal?:0.0)
        listaItLotesVencedores << [
          descModalidade: descModalidade?:"",
          siglaModalidade:siglaModalidade?:"",
          fundamentoLegal: fundamentoLegal?:"",
          numeroLicitacao: numeroLicitacao?:0,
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
          dataProcesso:itemParticItens.processoAdministrativo.dataProcesso.format("dd/MM/yyyy")
        ]
        
      }
    }    
  } else {
    
    //Aqui busca a forma de julgamento global
    fonteGlobal = Dados.compras.v1.processosAdministrativos.itens;
    
    filtroGlobal = "configuracao.processoAdministrativo.id = $idProcesso"
    
    dadosGlobal = fonteGlobal.busca(criterio: filtroGlobal, campos: "configuracao(quantidade,valorTotal,valorUnitario), material(descricao, unidadeMedida(simbolo)),materialEspecificacao(descricao),numero")
    
    for(def fonteGlobal in dadosGlobal){
      fontePropostaGlobal = Dados.compras.v1.processosAdministrativos.participantes.itens;
      
      filtroPropostaGlobal = "processoAdministrativo.id = $idProcesso and participante.fornecedor.id = $idFornec and item.numero = $fonteGlobal.numero";
      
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
          fundamentoLegal: fundamentoLegal?:"",
          numeroLicitacao: numeroLicitacao?:0,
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
          dataProcesso: dataProcesso
        ]
    }  
  }
}

/*termina aqui os itens/lotes/global*/

// Começa a buscar a data de homologacao
dataHomologacao = "";

camposHomologa = "dhAto";

filtroHomologa = "processoAdministrativo.id = $idProcesso";

fonteHomologa = Dados.compras.v1.processosAdministrativos.atosFinais.busca(criterio: filtroHomologa, campos:camposHomologa);

for(def dtHomologa in fonteHomologa){  
  dataHomologacao = dtHomologa.dhAto.format("dd/MM/yyyy")?:"";  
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
  fonte.inserirLinha([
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
    descModalidade: itensLotes.descModalidade,
    siglaModalidade:itensLotes.siglaModalidade,
    fundamentoLegal: itensLotes.fundamentoLegal,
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
    dataProcesso: dataProcesso,
    idproc: idProcesso,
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
    
  ]);
}

return fonte;