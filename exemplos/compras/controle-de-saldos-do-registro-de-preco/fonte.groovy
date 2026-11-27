esquema = [
  //id: Esquema.inteiro
  entidadeNome: Esquema.caracter,
  entidadeCep: Esquema.caracter,
  
  controleSaldo: Esquema.caracter,
  fornecedorNome: Esquema.caracter,
  fornecedorCIC: Esquema.caracter,
  
  numeroAta: Esquema.caracter,
  dtAssinatura: Esquema.data,
  
  numeroItem: Esquema.inteiro,
  material: Esquema.caracter,  
  unMedida: Esquema.caracter,
  
  qtdAta: Esquema.numero,
  valorUnit: Esquema.numero,
  totalAta: Esquema.numero,
  
  qtdContratada: Esquema.numero,
  saldoContratar: Esquema.numero,
  valorContratar: Esquema.numero,
  entidadeOrigem: Esquema.caracter,
  
  qtdSolicitada: Esquema.numero, 
  valorSolicitado: Esquema.numero,
  qtdSolicitar: Esquema.numero,
  dtInicioSF: Esquema.caracter,
  dtFinalSF: Esquema.caracter,
  
  quantidadeDistribuida: Esquema.numero,
  idMatFiltro: Esquema.inteiro,
  especificacaoMaterial: Esquema.caracter,
  anoAtaAux: Esquema.inteiro,
  
  entidadeParticipante_id: Esquema.inteiro,
  processo: Esquema.caracter,
  
  labelVlrUnitDesc: Esquema.caracter,
  
];

fonte = Dados.dinamico.v2.novo(esquema)

// Configura os parâmetros de execução
p_entidade = parametros.p_entidade.selecionado.valor?:nulo;
p_processoAno = parametros.p_processoAno.selecionado.valor?:nulo;
p_descProcesso =parametros.p_processoAno.selecionado.descricao?:nulo
p_dataInicial = parametros.p_dataInicio.valor?:nulo;
p_dataFinal	= parametros.p_dataFim.valor?:nulo;
p_fornecedor    = parametros.p_fornecedor.selecionados?:nulo;
p_detalharEntidades = parametros.p_detalharEntidades?.valor?:nulo;
p_entidadeParticipante = parametros.p_entidadeParticipante.selecionados?:nulo;
p_item          = parametros.p_item.selecionados?:nulo;
p_ata           = parametros.p_ata.selecionados?:nulo;
p_anoAta        = parametros.p_anoAta.selecionados?:nulo;
dataInicialSolicitacao = nulo;
dataFinalSolicitacao = nulo;

entidadeNome = '';
entidadeOrigem = '';

// Trata o parâmetro de entidades participantes para usá-lo no filtro
listaParticipantesParam = []
if(p_entidadeParticipante) {
  p_entidadeParticipante = ("" + p_entidadeParticipante).expressao(~/[\[\]]/).substituirPor(""); 
  
  (p_entidadeParticipante.tokenize(',')).each{p ->
    listaParticipantesParam << p.toLong()
  }
}

// Trata o parâmetro de itens para usá-lo no filtro
listaItensParam = []
if(p_item) {
  p_item = ("" + p_item).expressao(~/[\[\]]/).substituirPor(""); 
  
  (p_item.tokenize(',')).each{p ->
    listaItensParam << p.toLong()
  }
}

// Trata o parâmetro de fornecedores para usá-lo no filtro COM-29934
listaFornParam = []
if(p_fornecedor) {
  if(p_fornecedor) {p_fornecedor = ("" + p_fornecedor).expressao(~/[\[\]]/).substituirPor(""); }
  
  (p_fornecedor.tokenize(',')).each{p ->
    listaFornParam << p.toLong()
  }
}


// Trata o parâmetro de atas para usá-lo no filtro
if(p_ata) {p_ata= ("" + p_ata).expressao(~/[\[\]]/).substituirPor(""); }

if(p_anoAta) {p_anoAta= ("" + p_anoAta).expressao(~/[\[\]]/).substituirPor(""); }

listaProcessos = ""
if(p_descProcesso){
  listaProcessos = Caracteres.expressao(Caracteres.substituir(Caracteres.substituir(""+p_descProcesso,'[',''),']',''),~/\s/).substituirPor("")
  if(Caracteres.expressao(listaProcessos,~/\d+|[\/]|[,]/).encontrouPadrao()){
    processosSeparar = listaProcessos.expressao(~/\,/).dividir()
    processosSeparar.each{ itParteProc ->
      if(Caracteres.expressao(itParteProc,~/[0-9]+[\/]\d{4}/).equivalente()){
        auxPosicao = Caracteres.posicao(itParteProc,~/\//,0)
        numProcesso = Caracteres.subTexto(itParteProc,0,auxPosicao)
        anoProcesso = Caracteres.subTexto(itParteProc,auxPosicao+1,Caracteres.tamanho(itParteProc))
        //imprimir "numProcesso: $numProcesso | anoProcesso: $anoProcesso"
      }
    }
  }
}

criteriosNumeroAta = []

if(p_entidade) {
  criteriosNumeroAta << "entidade.id = $p_entidade ";
}

if(p_processoAno) {
  criteriosNumeroAta << "processoAdministrativo.id = $p_processoAno";
}

if(p_ata) {
  criteriosNumeroAta << "numeroAta in ($p_ata)";
}

if(p_anoAta) {
  criteriosNumeroAta << "parametroExercicio.exercicio in ($p_anoAta)";
}

criteriosNumAta = criteriosNumeroAta.join(' and ');

controleSaldo = ""
camposProcAdm = 'id, controleSaldo, entidade(nome)';
criterioProcAdm = "id = $p_processoAno and entidade.id = $p_entidade";
buscaProcAdm = Dados.compras.v1.processosAdministrativos.busca(campos:camposProcAdm, criterio: criterioProcAdm);

for(itemProcAdm in buscaProcAdm){
  processo_id = itemProcAdm.id;
  controleSaldo = itemProcAdm.controleSaldo;
  entidadeOrigem = itemProcAdm.entidade.nome;
}
if(controleSaldo){
	controleSaldo = controleSaldo == "QUANTIDADE" ? "Quantidade" : "Valor";
}else{
  suspender("Não foi encontrado um processo com o número, exercício e a mesma Entidade da Ata de Registro de Preço informada!")
}

criteriosProcessoEntidade = "entidadeParticipante.processoAdministrativo.id = $processo_id";
camposProcessoEntidade = "quantidadeDistribuida,entidadeParticipante(id), item(numero,especificacao(id))";

itensProcessoEntidade = Dados.compras.v1.processoAdministrativoEntidadeParticipanteItem.busca(criterio: criteriosProcessoEntidade, campos: camposProcessoEntidade);

listaItensProcesso = [];
for(def itensProcesso in itensProcessoEntidade){
  listaItensProcesso << [
    'item': itensProcesso.item.numero,    
    'idEspecificacao': itensProcesso.item.especificacao.id,
    'entidadeParticipante': itensProcesso.entidadeParticipante.id,
    'qtdDistribuida': itensProcesso.quantidadeDistribuida
    ]
}

if(p_dataInicial){
    dataInicialSolicitacao = Datas.data(p_dataInicial.ano, p_dataInicial.mes, p_dataInicial.dia).format("dd/MM/yyyy");
}
if(p_dataFinal){
    dataFinalSolicitacao = Datas.data(p_dataFinal.ano, p_dataFinal.mes, p_dataFinal.dia).format("dd/MM/yyyy");
}

criterioItensSF = "(entidade.id = $p_entidade or entidadePA.id = $p_entidade) and solicitacaoFornecimento.contratacao.numeroProcesso = $numProcesso";
criterioItensSF += " and solicitacaoFornecimento.contratacao.anoProcesso = $anoProcesso"; //COM-33318 - descomentado, pois nao existe filtro por id do processo na fonte

//criterioItensSF = "(entidade.id = $p_entidade or entidadePA.id = $p_entidade) and solicitacaoFornecimento.contratacao.id = $p_processoAno"; //comentado por COM-33318 - filtro incorreto
//imprimir "criterioItensSF: $criterioItensSF"
if(p_fornecedor){
  criterioItensSF += " and solicitacaoFornecimento.contratacao.fornecedor.id in ($p_fornecedor)";
}

camposItensSF = 'quantidade, valorTotal, valorTotalAnulado, quantidadeTotalAnulada, solicitacaoFornecimento(contratacao(fornecedor(id),processoAdministrativo(idProcessoAdministrativo)), dataSolicitacao), ';
camposItensSF += 'contratacaoItem(numero), entidade(id,nome)';

buscaItensSF =  Dados.contratos.v1.solicitacoesFornecimento.itens.busca(campos: camposItensSF, criterio: criterioItensSF);

listaItensSF = [];
for(def itemSF : buscaItensSF) {
  if(p_processoAno.toLong() != (itemSF.solicitacaoFornecimento.contratacao.processoAdministrativo.idProcessoAdministrativo).toLong()){ continue; }
  //imprimir "entrou no percorrer itemSF | $itemSF.solicitacaoFornecimento.dataSolicitacao"
  if(p_dataInicial != nulo) { 
    if(itemSF.solicitacaoFornecimento.dataSolicitacao < p_dataInicial)  { continue; }
  }
  if(p_dataFinal != nulo) {          
    if(itemSF.solicitacaoFornecimento.dataSolicitacao > p_dataFinal)  { continue; }
  }

  listaItensSF << [
    'entidadeId': itemSF.entidade.id,
    'entidade': itemSF.entidade.nome,
    'item': itemSF.contratacaoItem.numero,
    'dataSF': itemSF.solicitacaoFornecimento.dataSolicitacao,
    'quantidade': itemSF.quantidade,
    'valorTotal': itemSF.valorTotal,
    'valorTotalAnulado': itemSF.valorTotalAnulado,
    'quantidadeTotalAnulada': itemSF.quantidadeTotalAnulada,
    'idFornecedor': itemSF.solicitacaoFornecimento.contratacao.fornecedor.id
  ]
}

listaGeral = []
atasRegPreco = Dados.compras.v1.atasregistropreco.busca(criterio: criteriosNumAta, campos: "numeroAta, parametroExercicio.exercicio, entidade(nome)");

for(def ataRegPreco in atasRegPreco) {
  numeroAta = ataRegPreco.numeroAta?:0;
  anoAtaAux = ataRegPreco.parametroExercicio?.exercicio?:0;
  nomeEntidade = ataRegPreco.entidade.nome;
  
  criteriosItensAtas = "numeroAta = $numeroAta and entidade.id = $p_entidade"; //and ataRegistroPreco.parametroExercicio.exercicio = $anoAtaAux -> não filtra pelo exercicio pois não tem filtro - filtra apenas no percorrer

  camposItensAtas = "processoAdministrativoEntidadeParticipante(entidade(id,nome,cep),processoAdministrativo(formaJulgamento(formaEspecial))),ataRegistroPrecoItem(ataRegistroPreco(dataAssinatura, fornecedor(pessoa(nome, cpfCnpj), id), processoAdministrativo(parametroExercicio(exercicio), numeroProcesso),parametroExercicio(exercicio)), processoAdministrativoItemGerado(numero), materialEspecificacao(id, unidadeMedida(simbolo), descricao), material(id,codigoMaterial, descricao), quantidade, valorUnitario, valorTotal), valorTotal, quantidadeDistribuida, quantidadeContratada, valorSaldo"

  itensAtasRP = Dados.compras.v1.atasregistroprecoentidadeitem.busca(criterio: criteriosItensAtas, campos: camposItensAtas);

  // Loop tratando os dados retornados da fonte de itens das atas de RP
  itensAtasRP.each{ itemAta -> 

    if(itemAta.ataRegistroPrecoItem.ataRegistroPreco.parametroExercicio.exercicio != anoAtaAux) { return }

  	// Adiciona o filtro opcional de item, caso inserido pelo usuário 
  	if(p_item && !(itemAta.ataRegistroPrecoItem.material.codigoMaterial in listaItensParam)) { return }

    // Adiciona o filtro opcional de fornecedor, caso inserido pelo usuário  //COM-29934
  	if(p_fornecedor && !(itemAta.ataRegistroPrecoItem.ataRegistroPreco.fornecedor.id in listaFornParam)) { return }    
    
    // Adiciona o filtro opcional de entidade participante, caso inserido pelo usuário 
    idEntidadeParticipante = (itemAta?.processoAdministrativoEntidadeParticipante?.entidade?.id?:0)
    if(p_entidadeParticipante && !(idEntidadeParticipante in listaParticipantesParam)){ return}
    
    // Obtém os valores que serão adicionados na coleção
    sFormaEspecial = itemAta?.processoAdministrativoEntidadeParticipante?.processoAdministrativo?.formaJulgamento?.formaEspecial?:""
    labelVlrUnitDesc = (sFormaEspecial=~ /DESCONTO/)?"% Desconto":"Vlr Unitário"
    dtAssinatura = itemAta.ataRegistroPrecoItem.ataRegistroPreco.dataAssinatura;//format("dd/MM/yyyy");
    numeroItem	= itemAta.ataRegistroPrecoItem.processoAdministrativoItemGerado.numero;
    idMaterial	= itemAta.ataRegistroPrecoItem.materialEspecificacao.id;
    idMatFiltro	= itemAta.ataRegistroPrecoItem.material.id;
    idEspecFiltro = itemAta.ataRegistroPrecoItem.materialEspecificacao.id;
    material	= itemAta.ataRegistroPrecoItem.material.descricao;
    unMedida	= itemAta.ataRegistroPrecoItem.materialEspecificacao.unidadeMedida.simbolo;
    qtdAta	= itemAta.quantidadeDistribuida;
    valorUnit	= itemAta.ataRegistroPrecoItem.valorUnitario;    
    totalAta = (sFormaEspecial=~ /DESCONTO/)?itemAta.ataRegistroPrecoItem.valorTotal:itemAta.valorTotal
    qtdContratada = itemAta.quantidadeContratada;
    processo = itemAta.ataRegistroPrecoItem.ataRegistroPreco.processoAdministrativo.numeroProcesso;

    qtdSolicitar = qtdAta;
    //imprimir "qtdSolicitar 1: $qtdSolicitar | qtdAta: $qtdAta"
    
    saldoContratar	= itemAta.valorSaldo;
    especificacaoMaterial = itemAta.ataRegistroPrecoItem.materialEspecificacao.descricao;
    fornecedor = itemAta.ataRegistroPrecoItem.ataRegistroPreco.fornecedor.pessoa.nome;
    cpfCnpj = itemAta.ataRegistroPrecoItem.ataRegistroPreco.fornecedor.pessoa.cpfCnpj;

    //Calcula as variáveis de quantidade e valor solicidado a partir dos itens da SF
    entidade = '';
    qtdSolicitada = 0.00;
    valorSolicitado = 0.00;
    
    //imprimir "listaItensSF: $listaItensSF"
    //imprimir "numeroItem: $numeroItem | idFornecedor: $itemAta.ataRegistroPrecoItem.ataRegistroPreco.fornecedor.id | entidadeId: ${(itemAta?.processoAdministrativoEntidadeParticipante?.entidade?.id?:0)}"
    
    
    listaItensSF.findAll{it.item == numeroItem && it.idFornecedor == itemAta.ataRegistroPrecoItem.ataRegistroPreco.fornecedor.id && it.entidadeId == (itemAta?.processoAdministrativoEntidadeParticipante?.entidade?.id?:0)}.each{
      //imprimir "entrou na listaItensSF"
      entidade = it.entidade;
      qtdSolicitada += (it.quantidade - it.quantidadeTotalAnulada);
      valorSolicitado += (it.valorTotal - it.valorTotalAnulado);
    }
    qtdSolicitar = qtdAta - qtdSolicitada;     
    //imprimir "qtdSolicitar 2: $qtdSolicitar | qtdAta: $qtdAta | qtdSolicitada: $qtdSolicitada"
    listaGeral << [
      entidadeNome: (p_detalharEntidades=="S"?(itemAta?.processoAdministrativoEntidadeParticipante?.entidade?.nome?:""):""),
	  entidadeCep: itemAta?.processoAdministrativoEntidadeParticipante?.entidade?.cep?:"",
      dtInicioSF: dataInicialSolicitacao,
      dtFinalSF: dataFinalSolicitacao,
      processo: processo,
      controleSaldo: controleSaldo,
      fornecedorNome: fornecedor,
      fornecedorCIC: cpfCnpj,
      numeroAta: numeroAta,
      anoAtaAux: anoAtaAux,
      dtAssinatura: dtAssinatura,
      numeroItem: numeroItem,
      material: (material + " - " + especificacaoMaterial),
      unMedida: unMedida,
      qtdAta: qtdAta,
      valorUnit: valorUnit,
      totalAta: totalAta,
      qtdContratada: qtdContratada,
      saldoContratar: saldoContratar,
      entidadeOrigem: entidadeOrigem,
      qtdSolicitada: qtdSolicitada, 
      valorSolicitado: valorSolicitado,
      qtdSolicitar: qtdSolicitar
    ];
  }
}


listaGeralAgrupada = []
listaGeralAgrupada = listaGeral.groupBy { it.subMap('entidadeNome',
                                                    'entidadeCep',
                                                    'dtInicioSF',
                                                    'dtFinalSF',
                                                    'processo',
                                                    'controleSaldo',
                                                    'fornecedorNome',
                                                    'fornecedorCIC',
                                                    'numeroAta',
                                                    'anoAtaAux',
                                                    'dtAssinatura',
                                                    'numeroItem',
                                                    'material',
                                                    'unMedida',
                                                    'valorUnit',
                                                    'entidadeOrigem',
                                                    'cdFuncao',
                                                    'cdSubFuncao',
                                                    'cdProgramaLOA',
                                                    'cdProjetoAtividade',
                                                    'nrAnoFuncional') }
        						.collect { k, v -> k + [qtdAta: v.qtdAta.sum(),
                                                        totalAta: v.totalAta.sum(),
                                                        qtdContratada: v.qtdContratada.sum(),
                                                        saldoContratar: v.saldoContratar.sum(),
                                                        qtdSolicitada: v.qtdSolicitada.sum(),
                                                        valorSolicitado: v.valorSolicitado.sum(),
                                                        qtdSolicitar: v.qtdSolicitar.sum()
                                                       ]}



listaGeralAgrupada.each{ 
  // Cria o objeto coleção que será lido pelo relatório
  fonte.inserirLinha([
    entidadeNome: it.entidadeNome,
    entidadeCep: it.entidadeCep,
    dtInicioSF: it.dtInicioSF,
    dtFinalSF: it.dtFinalSF,
    processo: (""+it.processo),
    controleSaldo: it.controleSaldo,
    fornecedorNome: it.fornecedorNome,
    fornecedorCIC: it.fornecedorCIC,
    numeroAta: it.numeroAta,
    anoAtaAux: it.anoAtaAux,
    dtAssinatura: it.dtAssinatura,
    numeroItem:(""+ it.numeroItem),
    material: it.material,
    unMedida: it.unMedida,
    qtdAta: (""+it.qtdAta),
    valorUnit: (""+it.valorUnit),
    totalAta: (""+it.totalAta),
    qtdContratada: (""+it.qtdContratada),
    saldoContratar: (""+it.saldoContratar),
    valorContratar: (it.saldoContratar?(it.saldoContratar*it.valorUnit):0),
    entidadeOrigem: it.entidadeOrigem,
    qtdSolicitada: (""+it.qtdSolicitada), 
    valorSolicitado: (""+it.valorSolicitado),
    qtdSolicitar: (""+it.qtdSolicitar),
    labelVlrUnitDesc: labelVlrUnitDesc
  ]);
}

retornar fonte;