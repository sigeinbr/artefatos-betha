esquema = [
  numeroContratacao: Esquema.caracter,
  numeroProcessoAdminitrativo: Esquema.caracter,
  anoProcessoAdminitrativo: Esquema.caracter,
  termo: Esquema.caracter,
  numeroTermo: Esquema.caracter,
  anoTermo: Esquema.caracter,
  dataContratacao: Esquema.caracter,
  tipoObjeto: Esquema.caracter,
  situacao: Esquema.caracter,
  tipoEmpenho: Esquema.caracter,
  listaDespesa: Esquema.lista(Esquema.objeto([
    mascara: Esquema.caracter,
    numeroDespesa: Esquema.caracter,
    descricaoDespesa: Esquema.caracter
  ])),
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
  totalValorItem: Esquema.numero,
  totalValorInteracao: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

//Organiza os parâmetros recebidos
pEntidadeId		= parametros.pEntidadeId.valor?:nulo;
pNrContratacao	= parametros.pNrContratacao.valor?:nulo;
pItens 			= parametros.pItens.valor?:"N";
pEspecificacao	= parametros.pEspecificacao.valor?:"N";
pIdInteracao	= parametros.pIdInteracao.valor?:0;
imprimir "Interação: $pIdInteracao";

/*Organiza listas, mapas e variáveis*/
totalValorItem = 0.00;
listaItensContrato = [];
percorrerEndereco = true;
listaDespesa = [];

/*Declaração dos criterios de pesquisa*/
se(pIdInteracao){
  criteriosItens = "interacaoContabilidade.id = $pIdInteracao";
}senao{
  criteriosItens = "";
}

/*Lista os campos necessários no retorno da busca*/
camposItens = "contratacao(id, sequencial, numeroProcesso, anoProcesso, tipoInstrumento(descricao), numeroTermo, ano, dataAssinatura, fornecedor(pessoa(id, nome, telefone, cpfCnpj, celular, email)), prazoEntrega(descricao), formaPagamento(descricao), processoAdministrativo(prazoEntrega(descricao), formaPagamento(descricao), localEntrega(descricao)), tipoObjeto(descricao), objetoContratacao, observacao), interacaoContabilidade(origem, situacao, observacao, tipoEmpenho, valorTotalIntegrar,solicitacaoFornecimento.id), interacaoContratoContabil(despesa(organograma, funcao, subFuncao, programa, acao, descricao, natureza, numeroDespesa, recursoContabil.numero))";

/*Faz a ordenação do resultado da busca*/
ordenacaoItens = "id asc";

/*Faz o percorrer conforme parametros definidos*/
fonteIntegracoes = Dados.contratos.v1.integracoesContabeisDados;
dadosIntegracoes = fonteIntegracoes.busca(criterio: criteriosItens, campos: camposItens, ordenacao: ordenacaoItens)

percorrer (dadosIntegracoes) { itemIntegracao ->
  /*Organiza variáveis e trata resultados*/
  /*Bloco de Informações - Resumo*/
  numeroContratacao = itemIntegracao.contratacao.sequencial?:"";
  numeroProcessoAdminitrativo = itemIntegracao.contratacao.numeroProcesso?:"";
  anoProcessoAdminitrativo = itemIntegracao.contratacao.anoProcesso?:"";
  termo = itemIntegracao.contratacao.tipoInstrumento.descricao?:"";
  numeroTermo = itemIntegracao.contratacao.numeroTermo?:"";
  anoTermo = itemIntegracao.contratacao.ano?:"";
  dataContratacao = itemIntegracao.contratacao.dataAssinatura?:"";
  dataContratacaoFormatada = dataContratacao.formatar("dd/MM/yyyy");
  
  /*Bloco de Informações - Empenho*/
  tipoObjeto = itemIntegracao.contratacao.tipoObjeto.descricao?:"";
  situacao = itemIntegracao.interacaoContabilidade.situacao?:"";
  tipoEmpenho = itemIntegracao.interacaoContabilidade.tipoEmpenho?:"";
  totalValorInteracao = itemIntegracao.interacaoContabilidade.valorTotalIntegrar?:0;
  /*Bloco de Informações - Despesa*/
  fonteDespesas = Dados.contratos.v1.contratacoes.despesas;
  filtroDespesas = "contratacao.id = $itemIntegracao.contratacao.id"
  dadosDespesas = fonteDespesas.busca(criterio: filtroDespesas,campos: "despesa(recursoContabil(numero), organograma, funcao, subFuncao, programa, acao, natureza, numeroDespesa, descricao)",ordenacao: "despesa.numeroDespesa asc")
  numeroRecurso = itemIntegracao.interacaoContratoContabil.despesa.recursoContabil.numero?:"";
  orgao = itemIntegracao.interacaoContratoContabil.despesa.organograma.subTexto(0,2)?:"";
  unidade = itemIntegracao.interacaoContratoContabil.despesa.organograma.subTexto(2,5)?:"";
  funcao = itemIntegracao.interacaoContratoContabil.despesa.funcao?:"";
  funcaoFormatada = Caracteres.direita(Caracteres.repetir("0", 2)+funcao, 2);
  subFuncao = itemIntegracao.interacaoContratoContabil.despesa.subFuncao?:"";
  programa = itemIntegracao.interacaoContratoContabil.despesa.programa?:"";
  acao = itemIntegracao.interacaoContratoContabil.despesa.acao?:"";
  natureza = itemIntegracao.interacaoContratoContabil.despesa.natureza?:"";
  naturezaFormatada = natureza.subTexto(0,1) + "." + natureza.subTexto(1,1) + "." + natureza.subTexto(2,2) + "." + natureza.subTexto(4,2) + "." + natureza.subTexto(6,2) + "." + natureza.subTexto(8,2) + "." + natureza.subTexto(10,2) + "." + natureza.subTexto(12,2);
  mascara = "$orgao.$unidade.$funcaoFormatada.$subFuncao.$programa.$acao.$naturezaFormatada.$numeroRecurso";
  numeroDespesa = itemIntegracao.interacaoContratoContabil.despesa.numeroDespesa?:"";
  descricaoDespesa = itemIntegracao.interacaoContratoContabil.despesa.descricao?:"";
  listaDespesa << [
    mascara: mascara,
    numeroDespesa: numeroDespesa,
    descricaoDespesa: descricaoDespesa
  ];

  /*Bloco de Informações - Fornecedor*/
  nomeFornecedor = itemIntegracao.contratacao.fornecedor.pessoa.nome?:"";
  telefoneFornecedor = itemIntegracao.contratacao.fornecedor.pessoa.telefone?:"";
  cpfCnpjFornecedor = itemIntegracao.contratacao.fornecedor.pessoa.cpfCnpj?:"";
  celularFornecedor = itemIntegracao.contratacao.fornecedor.pessoa.celular?:"";
  /*Bloco de Informações - Endereço do Fornecedor*/
  tipoLogradouroFornecedor = "";
  logradouroFornecedor = "";
  numeroFornecedor = "";
  bairroFornecedor = "";
  municipioFornecedor = "";
  ufFornecedor = "";
  se(percorrerEndereco){
    fonteEnderecos = Dados.contratos.v1.pessoas.enderecos;
    filtroEnderecos = "pessoa.id = $itemIntegracao.contratacao.fornecedor.pessoa.id and ordem = 1"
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
  emailFornecedor = itemIntegracao.contratacao.fornecedor.pessoa.email?:"";
  /*Bloco de Informações - Contrato*/
  condicaoPagamento = itemIntegracao.contratacao.formaPagamento.descricao?:itemIntegracao.contratacao.processoAdministrativo.formaPagamento.descricao?:"";
  prazoEntrega = itemIntegracao.contratacao.prazoEntrega.descricao?:itemIntegracao.contratacao.processoAdministrativo.prazoEntrega.descricao?:"";
  localEntrega = itemIntegracao.contratacao.processoAdministrativo.localEntrega.descricao?:"";
  objetoContratacao = itemIntegracao.interacaoContabilidade.observacao?:itemIntegracao.contratacao.objetoContratacao?:"";
  observacao = itemIntegracao.contratacao.observacao?:"";
  //Bloco de Informações - Itens
  se(pItens == "S"){
    se(itemIntegracao.interacaoContabilidade.origem == "CONTRATACAO"){
      imprimir "CONTRATO";
      fonteItens = Dados.contratos.v1.contratacoes.itens;
      filtroItens = "contratacao.id = $itemIntegracao.contratacao.id"
      dadosItens = fonteItens.busca(criterio: filtroItens, campos: "numero, quantidade, material(unidadeMedida(simbolo), descricao), especificacao(descricao), marca(descricao), valorUnitarioPercentual, valorTotal", ordenacao: "numero")
      percorrer (dadosItens) { iContratacoesItens ->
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
        
        totalValorItem += precoTotal;
      }
    }
    se(itemIntegracao.interacaoContabilidade.origem == "SOLICITACAO_FORNECIMENTO"){
      imprimir "SOLICITACAO";
      fonteItens = Dados.contratos.v1.solicitacoesFornecimento.itens;
      filtroItens = "solicitacaoFornecimento.id = $itemIntegracao.interacaoContabilidade.solicitacaoFornecimento.id"
      dadosItens = fonteItens.busca(criterio: filtroItens, campos: "numero, quantidade, material(unidadeMedida(simbolo), descricao), especificacao(descricao), contratacaoItem.marca(descricao), valorUnitario, valorTotal", ordenacao: "numero")
      percorrer (dadosItens) { iSolicitacaoFornecimentoItens ->
        numeroItem = iSolicitacaoFornecimentoItens.numero?:"";
        quantidadeItem = iSolicitacaoFornecimentoItens.quantidade?:"";
        unidadeMedida = iSolicitacaoFornecimentoItens.material.unidadeMedida.simbolo?:"";
        se(pEspecificacao == "N"){
          especificacaoMaterial = iSolicitacaoFornecimentoItens.material.descricao?:"";
        }senao{
          especificacaoMaterial = iSolicitacaoFornecimentoItens.especificacao.descricao?:"";
        }
        marca = iSolicitacaoFornecimentoItens.contratacaoItem.marca.descricao?:"";
        precoUnitario = iSolicitacaoFornecimentoItens.valorUnitario?:0;
        precoTotal = iSolicitacaoFornecimentoItens.valorTotal?:0;
        
        listaItensContrato << [
          numeroItem: numeroItem,
          quantidadeItem: quantidadeItem,
          unidadeMedida: unidadeMedida,
          especificacaoMaterial: especificacaoMaterial,
          marca: marca,
          precoUnitario: precoUnitario,
          precoTotal: precoTotal
        ];
        
        totalValorItem += precoTotal;
      }
    }
    pItens = "N";
  }
}

fonte.inserirLinha([
  numeroContratacao: numeroContratacao,
  numeroProcessoAdminitrativo: numeroProcessoAdminitrativo, 
  anoProcessoAdminitrativo: anoProcessoAdminitrativo,
  termo: termo,
  numeroTermo: numeroTermo,
  anoTermo: anoTermo,
  dataContratacao: dataContratacaoFormatada,
  tipoObjeto:tipoObjeto,
  situacao: situacao,
  tipoEmpenho: tipoEmpenho,
  listaDespesa: listaDespesa,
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
  totalValorItem:totalValorItem,
  totalValorInteracao: totalValorInteracao
]);

retornar fonte;
