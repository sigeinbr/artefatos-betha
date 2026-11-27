esquema = [
  numeroContratacao: Esquema.caracter,
  numeroProcessoAdminitrativo: Esquema.caracter,
  anoProcessoAdminitrativo: Esquema.caracter,
  termo: Esquema.caracter,
  numeroTermo: Esquema.caracter,
  anoTermo: Esquema.caracter,
  dataContratacao: Esquema.caracter,
  nomeFornecedor: Esquema.caracter,
  telefoneFornecedor: Esquema.caracter,
  cpfCnpjFornecedor: Esquema.caracter,
  celularFornecedor: Esquema.caracter,
  tipoLogradouroFornecedor: Esquema.caracter,
  logradouroFornecedor: Esquema.caracter,
  numeroFornecedor: Esquema.caracter,
  bairroFornecedor: Esquema.caracter,
  municipioFornecedor: Esquema.caracter,
  ufFornecedor: Esquema.caracter,
  emailFornecedor: Esquema.caracter,
  condicaoPagamento: Esquema.caracter,
  prazoEntrega: Esquema.caracter,
  localEntrega: Esquema.caracter,
  objetoContratacao: Esquema.caracter,
  observacao: Esquema.caracter,
  listaItensContrato: Esquema.lista(Esquema.objeto([
    numeroItem: Esquema.caracter,
    quantidadeItem: Esquema.numero,
    unidadeMedida: Esquema.caracter,
    especificacaoMaterial: Esquema.caracter,
    marca: Esquema.caracter,
    precoUnitario: Esquema.numero,
    precoTotal: Esquema.numero
  ])),
  totalPrecoTotal: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

/*Organiza os parâmetros recebidos*/
pEntidadeId		= parametros.pEntidadeId.valor?:nulo;
pNrContratacao	= parametros.pNrContratacao.valor?:nulo;
pEspecificacao	= parametros.pEspecificacao.valor?:nulo;

/*Organiza listas, mapas e variáveis*/
totalPrecoTotal = 0.00;
listaItensContrato = [];
percorrerEndereco = true;

/*Declaração dos criterios de pesquisa*/
criteriosItens = "contratacao.entidade.id in ($pEntidadeId) and contratacao.sequencial = $pNrContratacao";

/*Lista os campos necessários no retorno da busca*/
camposItens = "contratacao(sequencial, ano, numeroProcesso, anoProcesso, numeroTermo, numeroAtaRegistroPreco, anoAtaRegistroPreco, dataAssinatura, tipoInstrumento.descricao, fornecedor.pessoa(id, nome, telefone, cpfCnpj, celular, email), processoAdministrativo(formaPagamento.descricao, prazoEntrega.descricao, localEntrega.descricao), objetoContratacao, observacao), numero, quantidade, material.unidadeMedida.simbolo, especificacao.descricao, material.descricao, marca.descricao, valorTotal, valorUnitarioPercentual";

/*Faz a ordenação do resultado da busca*/

ordenacaoItens = "numero asc";

/*Faz o percorrer conforme parametros definidos*/
fContratacoesItens = Dados.contratos.v1.contratacoes.itens;
fContratacoesItens = fContratacoesItens.busca(criterio: criteriosItens, campos: camposItens, ordenacao: ordenacaoItens)
percorrer(fContratacoesItens) { iContratacoesItens ->
  /*Organiza variáveis e trata resultados*/
  /*Bloco de Informações - Resumo*/
  numeroContratacao = iContratacoesItens.contratacao.sequencial?:"";
  numeroProcessoAdminitrativo = iContratacoesItens.contratacao.numeroProcesso?:"";
  anoProcessoAdminitrativo = iContratacoesItens.contratacao.anoProcesso?:"";
  termo = iContratacoesItens.contratacao.tipoInstrumento.descricao?:"";
  numeroTermo = iContratacoesItens.contratacao.numeroTermo?:"";
  anoTermo = iContratacoesItens.contratacao.ano?:"";
  dataContratacao = iContratacoesItens.contratacao.dataAssinatura?:"";
  dataContratacaoFormatada = dataContratacao.formatar("dd/MM/yyyy");
  /*Bloco de Informações - Fornecedor*/
  nomeFornecedor = iContratacoesItens.contratacao.fornecedor.pessoa.nome?:"";
  telefoneFornecedor = iContratacoesItens.contratacao.fornecedor.pessoa.telefone?:"";
  cpfCnpjFornecedor = iContratacoesItens.contratacao.fornecedor.pessoa.cpfCnpj?:"";
  celularFornecedor = iContratacoesItens.contratacao.fornecedor.pessoa.celular?:"";
  /*Bloco de Informações - Endereço do Fornecedor*/
  tipoLogradouroFornecedor = "";
  logradouroFornecedor = "";
  numeroFornecedor = "";
  bairroFornecedor = "";
  municipioFornecedor = "";
  ufFornecedor = "";
  se(percorrerEndereco){
    fonteEnderecos = Dados.contratos.v1.pessoas.enderecos;
    filtroEnderecos = "pessoa.id = $iContratacoesItens.contratacao.fornecedor.pessoa.id and ordem = 1"
    dadosEnderecos = fonteEnderecos.busca(criterio: filtroEnderecos,campos: "logradouro(nome, tipoLogradouro.abreviatura), bairro(nome), municipio(nome, estado.uf), numero, cep")
    percorrer (dadosEnderecos) { itemEnderecos ->
      tipoLogradouroFornecedor = itemEnderecos.logradouro.tipoLogradouro.abreviatura?:"";
      logradouroFornecedor = itemEnderecos.logradouro.nome?:"";
      numeroFornecedor = itemEnderecos.numero?:"";
      bairroFornecedor = itemEnderecos.bairro.nome?:"";
      municipioFornecedor = itemEnderecos.municipio.nome?:"";
      ufFornecedor = itemEnderecos.municipio.estado.uf?:"";
      percorrerEndereco = false;
    }
  }
  
  emailFornecedor = iContratacoesItens.contratacao.fornecedor.pessoa.email?:"";
  /*Bloco de Informações - Contrato*/
  condicaoPagamento = iContratacoesItens.contratacao.processoAdministrativo.formaPagamento.descricao?:"";
  prazoEntrega = iContratacoesItens.contratacao.processoAdministrativo.prazoEntrega.descricao?:"";
  localEntrega = iContratacoesItens.contratacao.processoAdministrativo.localEntrega.descricao?:"";
  objetoContratacao = iContratacoesItens.contratacao.objetoContratacao?:"";
  observacao = iContratacoesItens.contratacao.observacao?:"";
  /*Bloco de Informações - Itens*/
  numeroItem = iContratacoesItens.numero?:"";
  quantidadeItem = iContratacoesItens.quantidade?:"";
  unidadeMedida = iContratacoesItens.material.unidadeMedida.simbolo?:"";
  se(pEspecificacao == "N"){
    especificacaoMaterial = iContratacoesItens.material.descricao?:"";
  }senao{
    especificacaoMaterial = iContratacoesItens.especificacao.descricao?:"";
  }
  marca = iContratacoesItens.marca.descricao?:"";
  precoUnitario = iContratacoesItens.valorUnitarioPercentual?:0;
  precoTotal = iContratacoesItens.valorTotal?:0;
  
  listaItensContrato << [
    numeroItem: numeroItem,
    quantidadeItem: quantidadeItem,
    unidadeMedida: unidadeMedida,
    especificacaoMaterial: especificacaoMaterial,
    marca: marca,
    precoUnitario: precoUnitario,
    precoTotal: precoTotal
  ];
  
  totalPrecoTotal += precoTotal;
  
}

fonte.inserirLinha([
  numeroContratacao: numeroContratacao,
  numeroProcessoAdminitrativo: numeroProcessoAdminitrativo, 
  anoProcessoAdminitrativo: anoProcessoAdminitrativo,
  termo: termo,
  numeroTermo: numeroTermo,
  anoTermo: anoTermo,
  dataContratacao: dataContratacaoFormatada,
  nomeFornecedor: nomeFornecedor, 
  telefoneFornecedor: telefoneFornecedor, 
  cpfCnpjFornecedor: cpfCnpjFornecedor,
  celularFornecedor: celularFornecedor,
  tipoLogradouroFornecedor: tipoLogradouroFornecedor,
  logradouroFornecedor: logradouroFornecedor,
  numeroFornecedor: numeroFornecedor,
  bairroFornecedor: bairroFornecedor,
  municipioFornecedor: municipioFornecedor,
  ufFornecedor: ufFornecedor,
  emailFornecedor: emailFornecedor,
  condicaoPagamento: condicaoPagamento,
  prazoEntrega: prazoEntrega,
  localEntrega: localEntrega,
  objetoContratacao: objetoContratacao,
  observacao: observacao,
  listaItensContrato: listaItensContrato,
  totalPrecoTotal:totalPrecoTotal
]);

retornar fonte;