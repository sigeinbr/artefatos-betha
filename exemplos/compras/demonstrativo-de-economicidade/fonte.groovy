// Gera a definição da fonte de dados dinâmica
esquema = [
  entidadeNome: Esquema.caracter,
  entidadeCnpj: Esquema.caracter,
  entidadeBairro: Esquema.caracter,
  entidadeEndereco: Esquema.caracter,
  entidadeNumero: Esquema.caracter,
  entidadeCep: Esquema.caracter,
  entidadeTelefone: Esquema.caracter,
  entidadeNomeMunicipio: Esquema.caracter,
  entidadeNomeEstado: Esquema.caracter,
  idProcesso: Esquema.inteiro,
  nroProcesso: Esquema.inteiro,
  exercProcesso: Esquema.inteiro,
  nroLicitacao: Esquema.inteiro,
  anoLicitacao: Esquema.inteiro,
  siglaModalidade: Esquema.caracter,
  objetoProcesso: Esquema.caracter,
  tipoJulgamento: Esquema.caracter,

  nomeParticipante: Esquema.caracter,
  cpfCnpjParticipante: Esquema.caracter,
  nroItem: Esquema.inteiro,
  idLote: Esquema.inteiro, 
  nroLote: Esquema.inteiro,
  descrLote: Esquema.caracter,
  descrMaterial: Esquema.caracter,
  qtdItem: Esquema.numero,
  vlrTotalItemProcesso: Esquema.numero,
  vlrTotalItemProposta: Esquema.numero,
  vlrEconomizadoItem: Esquema.numero,
  percentEconomizadoItem: Esquema.numero,
  vlrTotalLoteProcesso: Esquema.numero,
  vlrTotalLoteProposta: Esquema.numero,
  vlrEconomizadoLote: Esquema.numero,
  percentEconomizadoLote: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema)

// Organiza os parâmetros recebidos;
p_entidade = parametros.p_entidade.selecionado.valor;
p_processo = parametros.p_processo?.selecionado?.valor?:null;
p_dataInicial = parametros.p_dataInicial?.valor?:null;
p_dataFinal = parametros.p_dataFinal?.valor?:null;

filtroProcessosAdmin = [];
idsProcessoAdmin = [];
idsParticipantes = [];
idsParticipantesGlobal = [];
idsProcessoAdminItem = [];
idsProcessoAdminLote = [];
idsProcessoAdminGlobal = [];
dadosProcessoAdmin = [];
dadosItens = [];
dadosLotes = [];
resultado = [];
dadosClassificacoesProposta = [];
dadosItensLote = [];
dadosParticipanteGlobal = [];
mapaLote = [:];

filtroProcessosAdmin << "entidade.id = $p_entidade";

if(p_processo){
  filtroProcessosAdmin << "id = $p_processo";
}

if(p_dataInicial){
  filtroProcessosAdmin << "dataProcesso >= ${p_dataInicial.formatar('yyyy-MM-dd')}";
}

if(p_dataFinal){
  filtroProcessosAdmin << "dataProcesso <= ${p_dataFinal.formatar('yyyy-MM-dd')}";
}

filtroProcessosAdmin = filtroProcessosAdmin.join(' and ');

fonteProcessosAdmin = Dados.compras.v1.processosAdministrativos;
fonteProcessosAdministrativosParticipantesItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
fonteProcessosAdministrativosLotesItens = Dados.compras.v1.processosAdministrativos.lotes.itens;
fonteProcessosAdministrativosParticipantesClassificacoes = Dados.compras.v1.processosAdministrativos.participantes.classificacoes;
fonteProcessosAdministrativoGlobalParticipantesItens = Dados.compras.v1.processosAdministrativoGlobal.participantes.itens;


ordenacaoProcessosAdmin = 'parametroExercicio.exercicio, numeroProcesso';
camposProcessosAdmin = 'entidade(nome, cnpj, bairro, endereco, cep, numero, telefone, nomeMunicipio, nomeEstado), numeroProcesso, objeto, parametroExercicio(exercicio), ';
camposProcessosAdmin += 'formaContratacao(numeroSequencial, anoSequencial, modalidade(sigla)), formaJulgamento(tipoJulgamento)';
buscaProcessosAdmin = fonteProcessosAdmin.busca(criterio: filtroProcessosAdmin, campos: camposProcessosAdmin);

for(def itemProcessoAdmin in buscaProcessosAdmin){
 
  nomeEntidade = itemProcessoAdmin.entidade.nome?:null;
  cnpjEntidade = itemProcessoAdmin.entidade.cnpj?:null;
  bairroEntidade = itemProcessoAdmin.entidade.bairro?:null;
  enderecoEntidade = itemProcessoAdmin.entidade.endereco?:null;
  cepEntidade = itemProcessoAdmin.entidade.cep?:null;
  numeroEntidade = itemProcessoAdmin.entidade.numero?:null;
  telefoneEntidade = itemProcessoAdmin.entidade.telefone?:null;
  nomeMunicipioEntidade = itemProcessoAdmin.entidade.nomeMunicipio?:null;
  nomeEstadoEntidade = itemProcessoAdmin.entidade.nomeEstado?:null;

  idsProcessoAdmin << [
    'id': itemProcessoAdmin.id,
    'tipoJulgamento': itemProcessoAdmin.formaJulgamento.tipoJulgamento
    ];

  dadosProcessoAdmin << [
    'idProcesso': itemProcessoAdmin.id,
    'numeroProcesso': itemProcessoAdmin.numeroProcesso,
    'anoProcesso': itemProcessoAdmin.parametroExercicio.exercicio,
    'objeto': itemProcessoAdmin.objeto,
    'nroLicitacao': itemProcessoAdmin.formaContratacao.numeroSequencial,
    'anoLicitacao': itemProcessoAdmin.formaContratacao.anoSequencial,
    'siglaModalidade': itemProcessoAdmin.formaContratacao.modalidade.sigla,
    'tipoJulgamento': itemProcessoAdmin.formaJulgamento.tipoJulgamento
  ];  
}

for(def itemTipoJulgamento in idsProcessoAdmin){
  switch(itemTipoJulgamento.tipoJulgamento) {
    case 'ITEM': idsProcessoAdminItem << itemTipoJulgamento.id;
    break;
    case 'LOTE': idsProcessoAdminLote << itemTipoJulgamento.id;
    break;
    case 'GLOBAL': idsProcessoAdminGlobal << itemTipoJulgamento.id;
  }
}

if(idsProcessoAdminItem.size() > 0) {
  
  filtroItens = "processoAdministrativo.id in (${idsProcessoAdminItem.join(', ')}) and participanteClassificacao.situacao in ('VENCEU','CREDENCIADO')";
  camposItens = 'valorTotal, processoAdministrativo(id), participante(fornecedor(pessoa(nome, cpfCnpj))), item(material(descricao), id, total), ';
  camposItens += 'participanteClassificacao(itemPropostaParticipante(item(numero, quantidade)))';

  buscaItens = fonteProcessosAdministrativosParticipantesItens.busca(criterio: filtroItens, campos: camposItens);

  for(def itemItens in buscaItens){    
    dadosItens << [
      'idItem': itemItens.item.id,
      'idProcesso': itemItens.processoAdministrativo.id,
      'nomeParticipante': itemItens.participante.fornecedor.pessoa.nome,
      'cpfcnpjFornecedor': itemItens.participante.fornecedor.pessoa.cpfCnpj,
      'descrMaterial': itemItens.item.material.descricao,
      'totalItemProcesso': itemItens.item.total,
      'nroItem': itemItens.participanteClassificacao.itemPropostaParticipante.item.numero,
      'qtdItemProposta': itemItens.participanteClassificacao.itemPropostaParticipante.item.quantidade,
      'totalItemProposta': itemItens.valorTotal,
      'idLote': null,
      'nroLote': null,
      'descrLote': null
    ];    
  }
}

if(idsProcessoAdminLote.size() > 0){

  filtroLotesItens = "id.processoAdministrativoLote.processoAdministrativo.id in (${idsProcessoAdminLote.join(', ')})";
  camposLotesItens = 'id(processoAdministrativoLote(id, numeroLote, descricao), processoAdministrativoItem(id, numero, quantidade, total))';
  buscaLotesItens = fonteProcessosAdministrativosLotesItens.busca(criterio: filtroLotesItens, campos: camposLotesItens);

  for(def itemLotesItens in buscaLotesItens){
    
    
    dadosItensLote << [
      'idLote': itemLotesItens.id.processoAdministrativoLote.id,
      'nroLote': itemLotesItens.id.processoAdministrativoLote.numeroLote,
      'descrLote': itemLotesItens.id.processoAdministrativoLote.descricao,
      'idItem': itemLotesItens.id.processoAdministrativoItem.id,
      'nroItem': itemLotesItens.id.processoAdministrativoItem.numero,
      'qtdItem': itemLotesItens.id.processoAdministrativoItem.quantidade,
      'vlrTotal': itemLotesItens.id.processoAdministrativoItem.total
    ];
  }
  filtroClassificacoes = "processoAdministrativo.id in (${idsProcessoAdminLote.join(', ')}) and situacao in ('VENCEU','CREDENCIADO')"
  camposClassificacoes = 'situacao, processoAdministrativo(id), participante(id, fornecedor(pessoa(cpfCnpj, nome))), lote(id, numeroLote)';

  dadosClassificacoes = fonteProcessosAdministrativosParticipantesClassificacoes.busca(criterio: filtroClassificacoes, campos: camposClassificacoes);
  

  for(def itemClassif in dadosClassificacoes){

    idsParticipantes << itemClassif.participante.id;
    dadosClassificacoesProposta << [
      'idProcesso': itemClassif.processoAdministrativo.id,
      'idParticipante': itemClassif.participante.id,
      'nomeFornecedor': itemClassif.participante.fornecedor.pessoa.nome,
      'cpfCnpjFornecedor': itemClassif.participante.fornecedor.pessoa.cpfCnpj,
      'idLote': itemClassif.lote.id, 
      'numeroLote': itemClassif.lote.numeroLote
    ];
  }

  filtroItens = "participante.id in (${idsParticipantes.join(', ')})";
  camposItens = 'quantidade, valorTotal, participante(id), item(material(descricao), id, total, numero), ';
  camposItens += 'processoAdministrativo(id), item(loteItem(id(processoAdministrativoLote(id, numeroLote)))), participanteClassificacao(id, situacao)';
  buscaItens = fonteProcessosAdministrativosParticipantesItens.busca(criterio: filtroItens, campos: camposItens);

  for(def itemItens in buscaItens){
    itemFornecedor = dadosClassificacoesProposta.find{ it.idParticipante == itemItens.participante.id && it.numeroLote == itemItens.item.loteItem.id.processoAdministrativoLote.numeroLote};
      
    //busca pelo mesmo mesmo item
    dadosItensLote.findAll{it.idItem == itemItens.item.id}.each{ itemItensLote -> 

      if(itemFornecedor){
      dadosItens << [
        'idItem': itemItens.item.id,
        'idProcesso': itemItens.processoAdministrativo.id,
        'nomeParticipante': itemFornecedor.nomeFornecedor,
        'cpfcnpjFornecedor': itemFornecedor.cpfCnpjFornecedor,
        'descrMaterial': itemItens.item.material.descricao,
        'totalItemProcesso': itemItens.item.total,
        'nroItem': itemItensLote.nroItem,
        'qtdItemProposta': itemItens.quantidade,
        'totalItemProposta': itemItens.valorTotal,
        'idLote': itemItensLote.idLote,
        'nroLote': itemItensLote.nroLote,
        'descrLote': itemItensLote.descrLote
      ];
      }

      if(mapaLote[itemItensLote.idLote]){
        mapaLote[itemItensLote.idLote] = [
          'vlrTotalLoteProcesso': mapaLote[itemItensLote.idLote].vlrTotalLoteProcesso + itemItens.item.total,
          'vlrTotalLoteProposta': mapaLote[itemItensLote.idLote].vlrTotalLoteProposta + itemItens.valorTotal
        ]
      } else {
        mapaLote[itemItensLote.idLote] = [
          'vlrTotalLoteProcesso': itemItens.item.total,
          'vlrTotalLoteProposta': itemItens.valorTotal
        ]
      }
    }
  }
}

if(idsProcessoAdminGlobal.size() > 0){
  
  filtroItensGlobal = "processoAdministrativo.id in (${idsProcessoAdminGlobal.join(', ')}) and situacao in ('VENCEU','CREDENCIADO')";
  camposItensGlobal = 'participante(id, fornecedor(pessoa(cpfCnpj, nome)))';
  dadosItensGlobal = fonteProcessosAdministrativoGlobalParticipantesItens.busca(criterio: filtroItensGlobal, campos: camposItensGlobal);

  for(def itemGlobal in dadosItensGlobal){
    
    idsParticipantesGlobal << itemGlobal.participante.id;
    dadosParticipanteGlobal << [
      'idParticipante': itemGlobal.participante.id,
      'nomeParticipante': itemGlobal.participante.fornecedor.pessoa.nome,
      'cpfCnpjParticipante': itemGlobal.participante.fornecedor.pessoa.cpfCnpj
    ];
  }
  
  if(idsParticipantesGlobal.size() > 0){ //COM-29093
      
      idsParticipantesGlobal.unique{ a,b -> a <=> b};
      dadosParticipanteGlobal.unique{ a,b -> a.idParticipante <=> b.idParticipante};
    
      //buscar propostas do participante vencedor
      filtroItensParticipanteGlobal = "participante.id in (${idsParticipantesGlobal.join(', ')})";
      campoItensParticipanteGlobal = 'item(id, material(descricao), numero, total), processoAdministrativo(id), ';
      campoItensParticipanteGlobal += 'participante(id), quantidade, valorTotal';
      dadosItensParticipanteGlobal = fonteProcessosAdministrativosParticipantesItens.busca(criterio: filtroItensParticipanteGlobal, campos: campoItensParticipanteGlobal);
    
      for(def itemItensParticipanteGlobal in dadosItensParticipanteGlobal.sort { a, b ->
        a.processoAdministrativo.id <=> b.processoAdministrativo.id ?:
        a.item.id <=> b.item.id }){
        idProcesso = itemItensParticipanteGlobal.processoAdministrativo.id;
        
        if(itemItensParticipanteGlobal.participante.id != 0){
          itemParticipante = dadosParticipanteGlobal.find{ it.idParticipante == itemItensParticipanteGlobal.participante.id};
        }    
    
        dadosItens << [
            'idItem': itemItensParticipanteGlobal.item.id,
            'idProcesso': idProcesso,
            'nomeParticipante': itemParticipante.nomeParticipante,
            'cpfcnpjFornecedor': itemParticipante.cpfCnpjParticipante,
            'descrMaterial': itemItensParticipanteGlobal.item.material.descricao,
            'totalItemProcesso': itemItensParticipanteGlobal.item.total,
            'nroItem': itemItensParticipanteGlobal.item.numero,
            'qtdItemProposta': itemItensParticipanteGlobal.quantidade,
            'totalItemProposta': itemItensParticipanteGlobal.valorTotal,
            'idLote': null,
            'nroLote': null,
            'descrLote': null
          ];    
        }
  }
}

for(def itemProcesso in dadosProcessoAdmin){
  dadosItens.findAll{it.idProcesso == itemProcesso.idProcesso}.each{

    vlrTotalLoteProcesso = 0;
    vlrTotalLoteProposta = 0;
    vlrEconomizadoLote = 0;
    percentEconomizadoLote = 0;
    idLote = it.idLote;

    if(itemProcesso.tipoJulgamento == 'LOTE'){
      vlrTotalLoteProcesso = mapaLote[idLote].vlrTotalLoteProcesso;
      vlrTotalLoteProposta = mapaLote[idLote].vlrTotalLoteProposta;
      vlrEconomizadoLote = vlrTotalLoteProcesso - vlrTotalLoteProposta;
      percentEconomizadoLote = vlrTotalLoteProcesso == 0 ? 0 : (vlrEconomizadoLote/vlrTotalLoteProcesso)*100;
    }

    resultado << [
      'entidadeNome': nomeEntidade,
      'entidadeCnpj': cnpjEntidade,
      'entidadeBairro': bairroEntidade,
      'entidadeEndereco': enderecoEntidade,
      'entidadeNumero': numeroEntidade,
      'entidadeCep': cepEntidade,
      'entidadeTelefone': telefoneEntidade,
      'entidadeNomeMunicipio': nomeMunicipioEntidade,
      'entidadeNomeEstado': nomeEstadoEntidade,
      'idProcesso': itemProcesso.idProcesso,
      'nroProcesso': itemProcesso.numeroProcesso,
      'exercProcesso': itemProcesso.anoProcesso,
      'nroLicitacao': itemProcesso.nroLicitacao,
      'anoLicitacao': itemProcesso.anoLicitacao,
      'siglaModalidade': itemProcesso.siglaModalidade,
      'objetoProcesso': itemProcesso.objeto,
      'tipoJulgamento': itemProcesso.tipoJulgamento,

      'nomeParticipante': it.nomeParticipante,
      'cpfCnpjParticipante': it.cpfcnpjFornecedor,
      'nroItem': it.nroItem,
      'idLote': it.idLote,
      'nroLote': it.nroLote,
      'descrLote': it.descrLote,
      'descrMaterial': it.descrMaterial,
      'qtdItem': it.qtdItemProposta,
      'vlrTotalItemProcesso': it.totalItemProcesso,
      'vlrTotalItemProposta': it.totalItemProposta,
      'vlrEconomizadoItem': it.totalItemProcesso - it.totalItemProposta,
      'percentEconomizadoItem': it.totalItemProcesso == 0 ? 0 : ((it.totalItemProcesso - it.totalItemProposta) / it.totalItemProcesso)*100,
      'vlrTotalLoteProcesso': vlrTotalLoteProcesso,
      'vlrTotalLoteProposta': vlrTotalLoteProposta,
      'vlrEconomizadoLote': vlrEconomizadoLote,
      'percentEconomizadoLote': percentEconomizadoLote

    ];
  }
}

resultado.sort { a,b -> 
  a.exercProcesso <=> b.exercProcesso ?:
  a.nroProcesso <=> b.numeroProcesso ?:
  a.nomeParticipante <=> b.nomeParticipante ?:
  a.nroLote <=> b.nroLote ?:
  a.nroItem <=> b.nroItem  
}.each{
  
  fonte.inserirLinha([
    entidadeNome: it.entidadeNome,
    entidadeCnpj: it.entidadeCnpj,
    entidadeBairro: it.entidadeBairro,
    entidadeEndereco: it.entidadeEndereco,
    entidadeNumero: it.entidadeNumero,
    entidadeCep: it.entidadeCep,
    entidadeTelefone: it.entidadeTelefone,
    entidadeNomeMunicipio: it.entidadeNomeMunicipio,
    entidadeNomeEstado: it.entidadeNomeEstado,
    idProcesso: it.idProcesso,
    nroProcesso: it.nroProcesso,
    exercProcesso: it.exercProcesso,
    nroLicitacao: it.nroLicitacao,
    anoLicitacao: it.anoLicitacao,
    siglaModalidade: it.siglaModalidade,
    objetoProcesso: it.objetoProcesso,
    tipoJulgamento: it.tipoJulgamento,

    nomeParticipante: it.nomeParticipante,
    cpfCnpjParticipante: it.cpfCnpjParticipante,
    nroItem: it.nroItem,
    idLote: it.idLote,
    nroLote: it.nroLote,
    descrLote: it.descrLote,
    descrMaterial: it.descrMaterial,
    qtdItem: it.qtdItem,
    vlrTotalItemProcesso: it.vlrTotalItemProcesso,
    vlrTotalItemProposta: it.vlrTotalItemProposta,
    vlrEconomizadoItem: it.vlrEconomizadoItem,
    percentEconomizadoItem: it.percentEconomizadoItem,
    vlrTotalLoteProcesso: it.vlrTotalLoteProcesso,
    vlrTotalLoteProposta: it.vlrTotalLoteProposta,
    vlrEconomizadoLote: it.vlrEconomizadoLote,
    percentEconomizadoLote: it.percentEconomizadoLote
  ]);  
}

return fonte;