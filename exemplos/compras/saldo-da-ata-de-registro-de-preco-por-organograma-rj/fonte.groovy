componente_formatacoes = importar("custom_utilitarios_formatacoes_compras");

esquema = [
  numeroProcesso: Esquema.caracter,
  anoProcesso: Esquema.caracter,
  organograma: Esquema.caracter,
  numeroAta: Esquema.caracter,
  anoAta: Esquema.caracter,
  dataAssinatura: Esquema.caracter,
  dataVencimento: Esquema.caracter,
  nomeFornecedor: Esquema.caracter,
  cpfCnpjFornecedor: Esquema.caracter,
  objetoAta: Esquema.caracter,
  numeroItem: Esquema.numero,
  especificacaoMaterial: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  valorUnitario: Esquema.numero,
  qtdAta: Esquema.numero,
  qtdContratado: Esquema.numero,
  qtdSaldoAta: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

//Organiza os parâmetros recebidos
pEntidadeId = parametros.pEntidadeId.valor?:nulo;
pNrAta = parametros.pNrAta.valor?:nulo;
se(pNrAta){
  pNrAta = ("" + pNrAta).expressao(~/[\[\]]/).substituirPor("");
}
pNrItem = parametros.pNrItem.selecionados.valor?:nulo;
se(pNrItem){
  pNrItem = ("" + pNrItem).expressao(~/[\[\]]/).substituirPor("");
}
pAnoAta = parametros.pAnoAta.valor?:nulo;
pFornecedor	= parametros.pFornecedor.valor?:nulo;
se(pFornecedor){
  pFornecedor = ("" + pFornecedor).expressao(~/[\[\]]/).substituirPor("");
}
pEspecificacao = parametros.pEspecificacao.valor?:nulo;

//Prepara o componente de formatação
configuracoesCloud = componente_formatacoes.configuracoesCloud(pAnoAta?:Datas.hoje().ano);
formatacaoOrganograma = componente_formatacoes.formatacaoMascara(configuracoesCloud[[configuracao: "ORGANOGRAMA"]]);

/*Organiza listas, mapas e variáveis*/
mapaAta = [:]
numProcesso = "";
anoProcesso = "";
idSolicitacoes = "0"
mapaSolicitacoes = [:];
mapaItens = [:];

/* -> Fonte Principal de Itens da Atas*/
fonteAtasItens = Dados.compras.v1.atasregistropreco.atasregistroprecoitem;

/*Declaração dos criterios da pesquisa Atas Itens*/
criteriosAtasItens = "entidade.id in ($pEntidadeId)";
se(pNrAta){
  criteriosAtasItens += " and numeroAta in ($pNrAta)";
}
se(pNrItem){
  criteriosAtasItens += " and processoAdministrativoItemGerado.numero in ($pNrItem)";
}
se(pAnoAta){
  criteriosAtasItens += " and ataRegistroPreco.parametroExercicio.exercicio = $pAnoAta";
}
se(pFornecedor){
  criteriosAtasItens += " and fornecedor.id in ($pFornecedor)";
}
/*Declaração dos campos da pesquisa Atas Itens*/
camposAtasItens = "material.id, materialEspecificacao.id, ataRegistroPreco(numeroAta, parametroExercicio(exercicio), dataAssinatura, dataVencimento, fornecedor(id, pessoa(nome, cpfCnpj)), objeto, processoAdministrativo(numeroProcesso, parametroExercicio.exercicio)), processoAdministrativoItemGerado(numero), material(descricao, unidadeMedida(simbolo)), materialEspecificacao(descricao), valorUnitario, quantidade";

/*Declaração da ordenacao da pesquisa Atas Itens*/
ordenacaoAtasItens = "fornecedor.id, numeroAta, processoAdministrativoItemGerado.numero";

dadosAtasItens = fonteAtasItens.busca(criterio: criteriosAtasItens, campos: camposAtasItens, ordenacao: ordenacaoAtasItens)

percorrer (dadosAtasItens) { itensAta ->
  /*Organiza variáveis e trata resultados*/
  se(pEspecificacao == "S"){
    especificacaoMaterial = itensAta.materialEspecificacao.descricao?:"";
  }senao{
    especificacaoMaterial = itensAta.material.descricao?:"";
  }
  auxNumProcesso = ""+itensAta.ataRegistroPreco.processoAdministrativo.numeroProcesso;
  auxAnoProcesso = ""+itensAta.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio;
  se (numProcesso == ""){
    numProcesso = itensAta.ataRegistroPreco.processoAdministrativo.numeroProcesso+"";
    anoProcesso = itensAta.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio+"";
  } senao{
    se(numProcesso.expressao(~/$auxNumProcesso+/).encontrouPadrao() == false){
      numProcesso += ", " + itensAta.ataRegistroPreco.processoAdministrativo.numeroProcesso;
    }
    se(anoProcesso.expressao(~/$auxAnoProcesso+/).encontrouPadrao() == false){
      anoProcesso += ", " + itensAta.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio;
    }
  }
  /*Preenchimento das chaves do Mapa*/
  chaveAta = [
    numeroProcesso: itensAta.ataRegistroPreco.processoAdministrativo.numeroProcesso,
    anoProcesso: itensAta.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio,
    material: itensAta.material.id,
    especificacao: itensAta.materialEspecificacao.id
  ];
  /*Preenchimento dos valores do Mapa*/
  mapaAta[chaveAta] = [
    numeroItem: itensAta.processoAdministrativoItemGerado.numero,
    numeroAta: itensAta.ataRegistroPreco.numeroAta,   
    anoAta: itensAta.ataRegistroPreco.parametroExercicio.exercicio,
    dataAssinatura: itensAta.ataRegistroPreco.dataAssinatura.formatar("dd/MM/yyyy"),
    dataVencimento: itensAta.ataRegistroPreco.dataVencimento.formatar("dd/MM/yyyy"),
    especificacaoMaterial: especificacaoMaterial,
    nomeFornecedor: itensAta.ataRegistroPreco.fornecedor.pessoa.nome?:"",
    cpfCnpjFornecedor: itensAta.ataRegistroPreco.fornecedor.pessoa.cpfCnpj?:"",
    objetoAta: itensAta.ataRegistroPreco.objeto?:"",
    unidadeMedida: itensAta.material.unidadeMedida.simbolo?:"",
    valorUnitario: itensAta.valorUnitario?:0,
    qtdAta: itensAta.quantidade,
    qtdContratado: 0,
    qtdSaldoAta: itensAta.quantidade
  ];
}

se(numProcesso==""){
	suspender("Não foi localizado processo com estes parametros")
}

/* -> Busca dos organogramas das solicitações dos processos */
fonteSolicProc = Dados.compras.v1.procAdmSolicitacaoCompra;
criterioSolicProc = "processoAdministrativo.numeroProcesso in ($numProcesso) and processoAdministrativo.parametroExercicio.exercicio in ($anoProcesso)"

dadosSolicProc = fonteSolicProc.busca(criterio: criterioSolicProc,campos: "solicitacaoCompra(id), processoAdministrativo(numeroProcesso, dataProcesso)")

percorrer (dadosSolicProc) { solic ->
  idSolicitacoes += ", $solic.solicitacaoCompra.id"
  /*Preenchimento das chaves do Mapa*/
  chaveSolicitacoes = [
    idSolicitacao: solic.solicitacaoCompra.id
  ];
  mapaSolicitacoes[chaveSolicitacoes] = [
    numeroProcesso: solic.processoAdministrativo.numeroProcesso,
    anoProcesso: solic.processoAdministrativo.dataProcesso.ano
  ];
}
/* -> Busca dos itens da solicitação por organograma*/
fonteItens = Dados.compras.v1.solicitacoes.itens;
dadosItens = fonteItens.busca(criterio: "solicitacao.id in ($idSolicitacoes)",campos: "material.id, especificacaoMaterial(descricao, id), nroItem, solicitacao(organograma(numero, descricao), id), qtdSolicitada")

percorrer (dadosItens) { solicItem ->
  /* Chave para recuperar o numero do processo da solicitacao */
  chaveSolicitacao = [
    idSolicitacao: solicItem.solicitacao.id
  ]
  //Chave para recuperar a ata
  chaveAta = [
    numeroProcesso: mapaSolicitacoes[chaveSolicitacao].numeroProcesso,
    anoProcesso: mapaSolicitacoes[chaveSolicitacao].anoProcesso,
    material: solicItem.material.id,
    especificacao: solicItem.especificacaoMaterial.id
  ]
  se(!mapaAta[chaveAta]){//Se não existe ata, pula o loop
    continuar()
  }
  /*Preenchimento das chaves do Mapa*/
  chaveSolicItem = [
    numeroProcesso: mapaSolicitacoes[chaveSolicitacao].numeroProcesso,
    anoProcesso: mapaSolicitacoes[chaveSolicitacao].anoProcesso,
    organogramaNumero: solicItem.solicitacao.organograma.numero,
    material: solicItem.material.id,
    especificacao: solicItem.especificacaoMaterial.id
  ];
  mapaItens[chaveSolicItem] = [
    especificacaoMaterial: solicItem.especificacaoMaterial.descricao,
    organogramaDescricao: solicItem.solicitacao.organograma.descricao,
    numeroAta: mapaAta[chaveAta].numeroAta,
    anoAta: mapaAta[chaveAta].anoAta,
    dataAssinatura: mapaAta[chaveAta].dataAssinatura,
    dataVencimento: mapaAta[chaveAta].dataVencimento,
    nomeFornecedor: mapaAta[chaveAta].nomeFornecedor,
    cpfCnpjFornecedor: mapaAta[chaveAta].cpfCnpjFornecedor,
    objetoAta: mapaAta[chaveAta].objetoAta,
    numeroItem: mapaAta[chaveAta].numeroItem,
    unidadeMedida: mapaAta[chaveAta].unidadeMedida,
    valorUnitario: mapaAta[chaveAta].valorUnitario,
    qtdAta: solicItem.qtdSolicitada,
    qtdContratado: 0,
    qtdSaldoAta: solicItem.qtdSolicitada
  ]
}

//Busca dos itens das solicitações de fornecimento
fonteItens = Dados.contratos.v1.solicitacoesFornecimento.itens;

criterioItens = "solicitacaoFornecimento.contratacao.numeroProcesso in ($numProcesso) and solicitacaoFornecimento.contratacao.anoProcesso in ($anoProcesso)"
se(pFornecedor){
  criterioItens += "and solicitacaoFornecimento.contratacao.fornecedor.id in($pFornecedor)";
}
camposItens = "numero, quantidade, valorUnitario, valorTotal, solicitacaoFornecimento(organograma(numero, descricao), contratacao(ataRegistroPreco(numeroAta, parametroExercicio(exercicio), dataAssinatura, dataVencimento, objeto), fornecedor(pessoa(nome, cpfCnpj)), numeroProcesso, anoProcesso, entidadePA.id, fornecedor.id)), material(id, unidadeMedida(simbolo)), especificacao(descricao, id)"

dadosItens = fonteItens.busca(campos: camposItens, criterio: criterioItens)

percorrer (dadosItens) { itemItens ->
  //Preenchimento das chaves do Mapa
  chaveContratacao = [
    numeroProcesso: itemItens.solicitacaoFornecimento.contratacao.numeroProcesso,
    anoProcesso: itemItens.solicitacaoFornecimento.contratacao.anoProcesso,
    organogramaNumero: itemItens.solicitacaoFornecimento.organograma.numero,
    material: itemItens.material.id,
    especificacao: itemItens.especificacao.id
  ];
  se(mapaItens[chaveContratacao]){
    mapaItens[chaveContratacao].qtdContratado += itemItens.quantidade;
    mapaItens[chaveContratacao].qtdSaldoAta -= itemItens.quantidade;
  }senao{//Caso a solicitação não tenha participado do processo, insere com a quantidade solicitada = 0
    
    mapaItens[chaveContratacao] = [
      especificacaoMaterial: itemItens.especificacao.descricao,
      organogramaDescricao: itemItens.solicitacaoFornecimento.organograma.descricao,
      numeroAta: itemItens.solicitacaoFornecimento.contratacao.ataRegistroPreco.numeroAta,
      anoAta: itemItens.solicitacaoFornecimento.contratacao.ataRegistroPreco.parametroExercicio.exercicio,
      dataAssinatura: itemItens.solicitacaoFornecimento.contratacao.ataRegistroPreco.dataAssinatura.formatar("dd/MM/yyyy"),
      dataVencimento: itemItens.solicitacaoFornecimento.contratacao.ataRegistroPreco.dataVencimento.formatar("dd/MM/yyyy"),
      nomeFornecedor: itemItens.solicitacaoFornecimento.contratacao.fornecedor.pessoa.nome,
      cpfCnpjFornecedor: itemItens.solicitacaoFornecimento.contratacao.fornecedor.pessoa.cpfCnpj,
      objetoAta: itemItens.solicitacaoFornecimento.contratacao.ataRegistroPreco.objeto,
      numeroItem: itemItens.numero,
      unidadeMedida: itemItens.material.unidadeMedida.simbolo,
      valorUnitario: itemItens.valorUnitario,
      qtdAta: 0,
      qtdContratado: itemItens.quantidade,
      qtdSaldoAta: 0-itemItens.quantidade
    ]
    imprimir mapaItens[chaveContratacao]
  }

}
mapaItens.each { k, v ->
  fonte.inserirLinha([
    numeroProcesso: k.numeroProcesso,
    anoProcesso: k.anoProcesso,
    organograma: componente_formatacoes.formatarCampo( formatacaoOrganograma, ""+k.organogramaNumero)+" - "+ v.organogramaDescricao,
    numeroAta: v.numeroAta,
    anoAta: v.anoAta,
    dataAssinatura: v.dataAssinatura,
    dataVencimento: v.dataVencimento,
    nomeFornecedor: v.nomeFornecedor,
    cpfCnpjFornecedor: v.cpfCnpjFornecedor,
    objetoAta: v.objetoAta,
    numeroItem: v.numeroItem,
    especificacaoMaterial: v.especificacaoMaterial,
    unidadeMedida: v.unidadeMedida,
    valorUnitario: v.valorUnitario,
    qtdAta: v.qtdAta,
    qtdContratado: v.qtdContratado,
    qtdSaldoAta: v.qtdSaldoAta
  ]);
}

retornar fonte;