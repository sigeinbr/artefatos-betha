/*Gera a definição da fonte de dados dinâmica*/
esquema = [
  dataVigenciaInicio: Esquema.caracter,
  dataVigenciaFim: Esquema.caracter,
  numeroAta: Esquema.caracter,
  diaAta: Esquema.caracter,
  mesAta: Esquema.caracter,
  anoAta: Esquema.caracter,
  nomeEntidade: Esquema.caracter,
  estadoEntidade: Esquema.caracter,
  cnpjEntidade: Esquema.caracter,
  logradouroEntidade: Esquema.caracter,
  numeroEntidade: Esquema.caracter,
  bairroEntidade: Esquema.caracter,
  cepEntidade: Esquema.caracter,
  municipioEntidade: Esquema.caracter,
  siglaEstadoEntidade: Esquema.caracter,
  responsaveis: Esquema.caracter,
  carona: Esquema.caracter,
  qtdResponsaveis: Esquema.numero,
  listaResponsavel: Esquema.lista(Esquema.objeto([
    cargoResponsavel: Esquema.caracter,
    nomeResponsavel: Esquema.caracter,
    cpfResponsavel: Esquema.caracter
  ])),
  modalidade: Esquema.caracter,
  numeroTermo: Esquema.caracter,
  anoTermo: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  anoProcesso: Esquema.caracter,
  objetoProcesso: Esquema.caracter,
  codigoParticipante: Esquema.caracter,
  nomeParticipante: Esquema.caracter,
  listaItens: Esquema.caracter,
  decretoMunicipal: Esquema.caracter,
  cpfCnpjParticipante: Esquema.caracter,
  nomeRepresentante: Esquema.caracter,
  cpfRepresentante: Esquema.caracter,
  formaJulgamento: Esquema.caracter,
  numeroItem: Esquema.caracter,
  especificacao: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  marca: Esquema.caracter,
  quantidade: Esquema.numero,
  precoUnitario: Esquema.numero,
  precoTotal: Esquema.numero,
  valorTotalItens: Esquema.numero
];
fonte = Dados.dinamico.v2.novo(esquema);

//PARAMETROS
entidade = parametros.entidade.valor?:nulo;
processo = parametros.processo.valor?:nulo;
ata = parametros.ata.valor?:nulo;
responsavel = parametros.responsavel.valor?:nulo;
responsavelID = ("" + responsavel).expressao(~/[\[\]]/).substituirPor("")

//MAPAS - LISTAS - VARIÁVEIS
mapaAta = [:];
listaResponsavel = [];
listaItens = "";
valorTotalItens = 0;
responsaveis = "";
qtdResponsaveis = 0;

fonteResponsaveis = Dados.compras.v1.pessoas.responsaveis;
filtroResponsaveis = "id in ($responsavelID)"
dadosResponsaveis = fonteResponsaveis.busca(criterio: filtroResponsaveis,campos: "id, cargo(nome), pessoa(nome, cpfCnpj)")
percorrer (dadosResponsaveis) { itemResponsaveis ->
  qtdResponsaveis += 1;
  cpfFormatado = itemResponsaveis.pessoa.cpfCnpj.subTexto(0, 3) + "." + itemResponsaveis.pessoa.cpfCnpj.subTexto(3, 3) + "." + itemResponsaveis.pessoa.cpfCnpj.subTexto(6, 3) + "-" + itemResponsaveis.pessoa.cpfCnpj.subTexto(9, 2)
  se (responsaveis == ""){
    responsaveis += "neste ato representado(a) pelo(a) " + itemResponsaveis.pessoa.nome + ", "+itemResponsaveis.cargo.nome + "inscrito no CPF sob o n°. " + cpfFormatado;
  }senao{
    responsaveis += ", " + itemResponsaveis.cargo.nome + ", o Sr(a). " + itemResponsaveis.pessoa.nome + ", inscrito no CPF sob o n°. " + cpfFormatado;
  }
  
  listaResponsavel << [
    cargoResponsavel: itemResponsaveis.cargo.nome,
    nomeResponsavel: itemResponsaveis.pessoa.nome,
    cpfResponsavel: cpfFormatado
  ]
}
imprimir responsaveis;
/*
fonteSolItens = Dados.compras.v1.solicitacoes.itens;
filtroSolItens = "solicitacao.id in ($solicitacaoID)"
dadosSolItens = fonteSolItens.busca(criterio: filtroSolItens,campos: "nroItem, qtdSolicitada, material.id, especificacaoMaterial.id")
percorrer (dadosSolItens) { itemSolicitacao ->
chaveAta = [
idMaterial: itemSolicitacao.material.id,
idEspecificacao: itemSolicitacao.especificacaoMaterial.id
];
se(mapaAta[chaveAta]){
mapaAta[chaveAta].quantidade += itemSolicitacao.qtdSolicitada
}senao{
mapaAta[chaveAta] = [
numeroItem: itemSolicitacao.nroItem,
quantidade: itemSolicitacao.qtdSolicitada,
especificacao: "",
unidadeMedida: "",
marca: "",
precoUnitario: 0.00,
precoTotal: 0.00
];
}
}
*/
fonteAta = Dados.compras.v1.atasregistropreco.atasregistroprecoitem;

criterioAta = "entidade.id = $entidade and processoAdministrativo.id = $processo and numeroAta = $ata";

camposAta = "ataRegistroPreco.valorTotalItens, material.id, materialEspecificacao.id, ataRegistroPreco(numeroAta, dataAta, dataAssinatura, dataVencimento, parametroExercicio(exercicio), entidade(nome, nomeEstado, cnpj, endereco, numero, bairro, cep, nomeMunicipio), processoAdministrativo(id, formaJulgamento.descricao,  formaContratacao(membroComissao.comissaoLicitacao.ato.numeroAto, responsavel(cargo.nome, pessoa(nome, cpfCnpj)), modalidade(modalidadeLegal, descricao), numeroSequencial, anoSequencial), numeroProcesso, parametroExercicio(exercicio), objeto, formaJulgamento(tipoLicitacao, tipoJulgamento)), fornecedor(pessoa(id, nome, cpfCnpj))), processoAdministrativoItemGerado(numero,quantidade, materialEspecificacao(descricao), material(descricao, unidadeMedida(simbolo))), descricaoMarca, quantidade, valorUnitario, valorTotal,processoAdministrativoItem.processoAdministrativo.camposAdicionais.integracao_PCP.permiteCarona"

ordenacaoAta = "numeroAta asc, processoAdministrativoItemGerado.numero asc";
dadosAta = fonteAta.busca(criterio: criterioAta, campos: camposAta, ordenacao: ordenacaoAta)
imprimir "Tamanho: ${dadosAta.size()}"

percorrer (dadosAta) { itensAta ->
  chaveAta = [
    idMaterial: itensAta.material.id,
    idEspecificacao: itensAta.materialEspecificacao.id
  ];
  se(mapaAta[chaveAta]){
    mapaAta[chaveAta].quantidade += processoAdministrativoItemGerado.quantidade
  }senao{
    mapaAta[chaveAta] = [
      numeroItem: itensAta.processoAdministrativoItemGerado.numero,
      quantidade: itensAta.processoAdministrativoItemGerado.quantidade,
      especificacao: itensAta.processoAdministrativoItemGerado.materialEspecificacao.descricao,
      unidadeMedida: itensAta.processoAdministrativoItemGerado.material.unidadeMedida.simbolo,
      marca: itensAta.descricaoMarca,
      precoUnitario: itensAta.valorUnitario,
      precoTotal: itensAta.processoAdministrativoItemGerado.quantidade.multiply(itensAta.valorUnitario)
    ];
  }
  
  carona = itensAta.processoAdministrativoItem?.processoAdministrativo?.camposAdicionais?.integracao_PCP?.permiteCarona?:false;
  anoAta = itensAta.ataRegistroPreco.dataAta.formatar("yyyy");
  mesAta = itensAta.ataRegistroPreco.dataAta.formatar("MMMM");
  diaAta = itensAta.ataRegistroPreco.dataAta.formatar("dd");
  
  se(listaItens == ""){
    listaItens += "$itensAta.processoAdministrativoItemGerado.numero";
  }senao{
    listaItens += ", $itensAta.processoAdministrativoItemGerado.numero";
  }
  dataVigenciaInicio = itensAta.ataRegistroPreco.dataAssinatura.formatar("dd/MM/yyyy");
  dataVigenciaFim = itensAta.ataRegistroPreco.dataVencimento.formatar("dd/MM/yyyy");
  numeroAta = itensAta.ataRegistroPreco.numeroAta;
  nomeEntidade = itensAta.ataRegistroPreco.entidade.nome;
  estadoEntidade = itensAta.ataRegistroPreco.entidade.nomeEstado?:"";
  cnpjEntidade = itensAta.ataRegistroPreco.entidade.cnpj;
  logradouroEntidade = itensAta.ataRegistroPreco.entidade.endereco?:"";
  numeroEntidade = itensAta.ataRegistroPreco.entidade.numero?:"";
  bairroEntidade = itensAta.ataRegistroPreco.entidade.bairro?:"";
  cepEntidade = itensAta.ataRegistroPreco.entidade.cep?:"";
  municipioEntidade = itensAta.ataRegistroPreco.entidade.nomeMunicipio?:"";
  siglaEstadoEntidade = itensAta.ataRegistroPreco.entidade.nomeEstado?:"";
  modalidade = itensAta.ataRegistroPreco.processoAdministrativo.formaContratacao.modalidade.descricao;
  numeroTermo = itensAta.ataRegistroPreco.processoAdministrativo.formaContratacao.numeroSequencial;
  anoTermo = itensAta.ataRegistroPreco.processoAdministrativo.formaContratacao.anoSequencial;
  numeroProcesso = itensAta.ataRegistroPreco.processoAdministrativo.numeroProcesso;
  anoProcesso = itensAta.ataRegistroPreco.processoAdministrativo.parametroExercicio.exercicio;
  objetoProcesso = itensAta.ataRegistroPreco.processoAdministrativo.objeto;
  decretoMunicipal = itensAta.ataRegistroPreco.processoAdministrativo.formaContratacao.membroComissao.comissaoLicitacao.ato.numeroAto;
  listaItens = listaItens;
  codigoParticipante = "";
  nomeParticipante = itensAta.ataRegistroPreco.fornecedor.pessoa.nome;
  cpfCnpjParticipante = itensAta.ataRegistroPreco.fornecedor.pessoa.cpfCnpj;
  
  //BUSCAR DADOS DO REPRESENTANTE LEGAL
  fonteParticipantes = Dados.compras.v1.processosAdministrativos.participantes;
  filtroParticipantes = "processoAdministrativo.id = $itensAta.ataRegistroPreco.processoAdministrativo.id and fornecedor.id = $itensAta.ataRegistroPreco.fornecedor.pessoa.id"
  dadosParticipantes = fonteParticipantes.busca(criterio: filtroParticipantes,campos: "nomeRepresentante, cpfRepresentante")
  percorrer (dadosParticipantes) { itemParticipantes ->
    nomeRepresentante = itemParticipantes.nomeRepresentante;
    cpfRepresentante = itemParticipantes.cpfRepresentante.subTexto(0, 3) + "." + itemParticipantes.cpfRepresentante.subTexto(3, 3) + "." + itemParticipantes.cpfRepresentante.subTexto(6, 3) + "-" + itemParticipantes.cpfRepresentante.subTexto(9, 2)
  }
  formaJulgamento = itensAta.ataRegistroPreco.processoAdministrativo.formaJulgamento.descricao;
  /* 
chaveAta = [
idMaterial: itensAta.material.id,
idEspecificacao: itensAta.materialEspecificacao.id
];
se(mapaAta[chaveAta]){
quantidade = mapaAta[chaveAta].quantidade;
mapaAta[chaveAta] << [
numeroItem: itensAta.processoAdministrativoItemGerado.numero,
especificacao: itensAta.processoAdministrativoItemGerado.materialEspecificacao.descricao,
unidadeMedida: itensAta.processoAdministrativoItemGerado.material.unidadeMedida.simbolo,
marca: itensAta.descricaoMarca,
precoUnitario: itensAta.valorUnitario,
precoTotal: quantidade*itensAta.valorUnitario
];
}
valorTotalItens = itensAta.ataRegistroPreco.valorTotalItens

*/
}
imprimir mapaAta
mapaAta.each{ k, v ->
  se(v.precoUnitario != 0.00){
    //fonte.inserirLinha([
    linha = [
      dataVigenciaInicio: dataVigenciaInicio,
      dataVigenciaFim: dataVigenciaFim,
      numeroAta: numeroAta,
      diaAta: diaAta,
      mesAta: mesAta,
      anoAta: anoAta,
      nomeEntidade: nomeEntidade,
      estadoEntidade: estadoEntidade,
      cnpjEntidade: cnpjEntidade,
      logradouroEntidade: logradouroEntidade,
      numeroEntidade: numeroEntidade,
      bairroEntidade: bairroEntidade,
      cepEntidade: cepEntidade,
      municipioEntidade: municipioEntidade,
      siglaEstadoEntidade: siglaEstadoEntidade,
      responsaveis: responsaveis,
      carona:carona,
      qtdResponsaveis: qtdResponsaveis,
      listaResponsavel: listaResponsavel,
      modalidade: modalidade,
      numeroTermo: numeroTermo,
      anoTermo: anoTermo,
      numeroProcesso: numeroProcesso,
      anoProcesso: anoProcesso,
      objetoProcesso: objetoProcesso,
      codigoParticipante: codigoParticipante,
      nomeParticipante: nomeParticipante,
      listaItens: listaItens,
      decretoMunicipal: decretoMunicipal,
      cpfCnpjParticipante: cpfCnpjParticipante,
      nomeRepresentante: nomeRepresentante,
      cpfRepresentante: cpfRepresentante,
      formaJulgamento: formaJulgamento,
      numeroItem: v.numeroItem,
      especificacao: v.especificacao,
      unidadeMedida: v.unidadeMedida,
      marca: v.marca,
      quantidade: v.quantidade,
      precoUnitario: v.precoUnitario,
      precoTotal: v.precoTotal,
      valorTotalItens: valorTotalItens
    ];
    
    imprimir JSON.escrever(linha)
    fonte.inserirLinha(linha)
  }
};
  retornar fonte;