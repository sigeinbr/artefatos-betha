//Esquema
esquema = [
  precoUnitario: Esquema.caracter,
  numeroItem: Esquema.caracter,
  quantidade: Esquema.caracter,
  unidMedida: Esquema.caracter,
  descricao: Esquema.caracter,
  precoTotal: Esquema.caracter,
  fonteRef: Esquema.caracter,
  dataRef: Esquema.caracter,
  pCodRef: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

//Parâmetros
pEntidade = parametros.pEntidade?.selecionado?.valor?:nulo;
pidProcesso = parametros.pNumeroProcesso?.selecionado?.valor?:nulo;
pFonte = parametros.pFonte?.valor?:nulo;
pCodRef = parametros.pCodRef?.valor?:nulo;
pdataReferencia = parametros.pdataReferencia?.valor?.formatar("dd/MM/yyyy")?:nulo;
pParticipante = parametros.pParticipante?.selecionado?.valor?:nulo;

//Percorrendo os dados
fonteItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
filtroItens = "entidade.id = $pEntidade and processoAdministrativo.id = $pidProcesso and participante.id = $pParticipante and valorUnitarioPercentual != 0"
dadosItens = fonteItens.busca(criterio: filtroItens,campos: "participante(fornecedor(pessoa(cpfCnpj))), quantidade, valorUnitarioPercentual, valorTotal, participanteClassificacao(situacao), item(numero), processoAdministrativo(formaContratacao(modalidade(modalidadeLegal))), item(material(descricao, unidadeMedida(simbolo)), loteItem(id(processoAdministrativoLote(numeroLote))))", ordenacao: "item.numero asc").findAll{it.processoAdministrativo.formaContratacao.modalidade.modalidadeLegal == "DISPENSA_LICITACAO" || it.processoAdministrativo.formaContratacao.modalidade.modalidadeLegal == "DISPENSA_ELETRONICA"}

percorrer (dadosItens) { itens ->
  
  //Condição para Preço Unitario
  precoUnitario = itens.valorUnitarioPercentual
  se(precoUnitario) { 
    precoUnitario = ("" + precoUnitario).expressao(~/[.]/).substituirPor(","); 
  }
  
  //Condição para Preço Total
  precoTotal = itens.valorTotal
  se(precoTotal) { 
    precoTotal = ("" + precoTotal).expressao(~/[.]/).substituirPor(","); 
  }
  
  fonte.inserirLinha([
    quantidade: itens.quantidade,
    precoUnitario: precoUnitario,
    precoTotal: precoTotal,
    unidMedida: itens.item.material.unidadeMedida.simbolo,
    descricao: itens.item.material.descricao,
    numeroItem: itens.item.numero,
    fonteRef: pFonte,
    dataRef: pdataReferencia,
    pCodRef: pCodRef
  ])
  
  imprimir precoUnitario
}

retornar fonte