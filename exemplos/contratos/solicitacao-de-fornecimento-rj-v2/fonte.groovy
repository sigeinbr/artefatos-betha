esquema = [
  //Entidade
  entidade_nome: Esquema.caracter,
  entidade_sigla: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_complemento: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  //
  solicitacao_numero: Esquema.caracter,
  solicitacao_ano: Esquema.caracter,
  solicitacao_observacao: Esquema.caracter,
  solicitacao_dataSolicitacao: Esquema.data,
  solicitacao_prazoEntrega: Esquema.caracter,
  solicitacao_localEntrega: Esquema.caracter,
  solicitacao_formaPagamento: Esquema.caracter,
  fornecedor_nome: Esquema.caracter,
  fornecedor_cpfCnpj: Esquema.caracter,
  fornecedor_inscricao_municipal: Esquema.caracter,
  fornecedor_inscricao_estadual: Esquema.caracter,
  fornecedor_email: Esquema.caracter,
  fornecedor_telefone: Esquema.caracter,
  fornecedor_endereco: Esquema.caracter,
  fornecedor_numero: Esquema.caracter,
  fornecedor_cep: Esquema.caracter,
  fornecedor_complemento: Esquema.caracter,
  fornecedor_bairro: Esquema.caracter,
  fornecedor_cidade: Esquema.caracter,
  fornecedor_estado: Esquema.caracter,
  processo_numero: Esquema.caracter,  
  processo_ano: Esquema.caracter,
  processo_objeto: Esquema.caracter,  
  processo_modalidade: Esquema.caracter,
  sequencial_numero: Esquema.caracter,
  contrato_numero: Esquema.caracter,
  contrato_ano:  Esquema.caracter,
  contrato_data: Esquema.caracter,
  validade_contrato:  Esquema.caracter,
  contrato_aditivo: Esquema.caracter,
  validade_aditivo: Esquema.data,
  item_descricao: Esquema.caracter,
  item_valor_unitario: Esquema.numero,
  item_quantidade: Esquema.numero,  
  item_valor_total: Esquema.numero,
  item_unidade: Esquema.caracter,
  item_numero: Esquema.caracter,
  item_marca: Esquema.caracter,
  item_tipo: Esquema.caracter,
  item_codigo: Esquema.caracter,
  item_espec: Esquema.caracter,
  item_codigoEspec: Esquema.caracter,
  organograma: Esquema.caracter,
  organograma_descricao: Esquema.caracter,
  comprovante_numero: Esquema.caracter,
  comprovante_emissao: Esquema.caracter,
  numero_empenho: Esquema.caracter,
  empenho_ano: Esquema.caracter,
  despesa_numero: Esquema.caracter,
  despesa_descricao: Esquema.caracter,
  despesa_mascara: Esquema.caracter,
  desdobramento: Esquema.caracter,
  objeto_contratacao: Esquema.caracter,
  recurso_numero: Esquema.caracter,
  recurso_descricao: Esquema.caracter,
  pessoa_tipo: Esquema.caracter,
  bloqueio: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

//Fontes
fonteEntidades = Dados.contratos.v1.entidades;
fonteMunicipios = Dados.compras.v1.municipios;
fonteItens = Dados.contratos.v1.solicitacoesFornecimento.itens;
fonteIntegracoesContabeisDados = Dados.contratos.v1.integracoesContabeisDados;
fonteDespesas = Dados.contratos.v1.solicitacoesFornecimento.despesas;
fonteBloqueios = Dados.contratos.v1.solicitacaoFornecimentoDespesa.bloqueios;
fonteEnderecos = Dados.contratos.v1.pessoas.enderecos;
fonteEmails = Dados.contratos.v1.pessoas.emails;
fonteTelefones = Dados.contratos.v1.pessoas.telefones;

//Parâmetros
p_entidade = parametros.p_entidade?.valor?:null;
p_solicitacao = parametros.p_solicitacao?.valor?:null;
id = parametros.id?.valor?:null;

// Variáveis
fornecedor_telefone = "";
fornecedor_email = "";
fornecedor_endereco = "";
fornecedor_numero = "";
fornecedor_cep = "";
fornecedor_complemento = "";
fornecedor_cidade = "";
fornecedor_bairro = "";
fornecedor_estado = "";
fornecedor_inscricao_municipal = "";
fornecedor_inscricao_estadual = "";
pessoa_tipo = "";
numero_empenho = "";
empenho_ano = "";
despesa_numero = "";
despesa_descricao = "";
despesa_mascara = "";
desdobramento = "";
objeto_contratacao = "";
recurso_numero = "";
recurso_descricao = "";
solicitacaoFornecimento = "";
dadosAnulacao = 0.0;
filtroItens = "";
filtroEntidades = "";
bloqueio = "SIM";

se(id != null){
  filtroItens = "solicitacaoFornecimento.id = $id"
}senao{
  filtroItens = "entidade.id = $p_entidade and solicitacaoFornecimento.id = $p_solicitacao"
}

//Busca os valores dos itens das contratações
dadosItens = fonteItens.busca(
  criterio: filtroItens,
  campos: "numero, quantidade, valorTotal, valorUnitario, entidade(id, nome), material(descricaoCompleta, tipoMaterial, codigoMaterial), especificacao(descricaoCompleta), contratacaoItem(marca(descricao)), especificacao(codigoEspecificacao, unidadeMedida(simbolo)), solicitacaoFornecimento(id, ano, numero, dataSolicitacao, observacao, vlTotalSolFornec, prazoEntrega(descricao), localEntrega(descricao), formaPagamento(descricao), parametroExercicio(exercicio), fornecedor(pessoa(nome, cpfCnpj, id, inscricaoMunicipal)), processoAdministrativo(numeroProcesso, objeto, parametroExercicio(exercicio), descricaoModalidade), organograma(numero, descricao), contratacao(id, ano, anoProcesso, dataAssinatura, dataFimVigencia, sequencial, numeroTermo, tipoInstrumento(classificacao)), aditivo(dataFinalNova, sequencial))"
)

percorrer (dadosItens){ i ->
  
  se(id != null){
    filtroEntidades = "id = $i.entidade.id"
  }senao{
    filtroEntidades = "id = $p_entidade"
  }
  
  // Busca os dados da entidade
  dadosEntidades = fonteEntidades.busca(criterio: filtroEntidades,campos: "nome, sigla, cnpj, bairro, endereco, cep, numero, complemento, telefone, email, site, nomeEstado, nomeMunicipio")
  
  percorrer (dadosEntidades) { itemEntidades ->
    entidade_nome = itemEntidades.nome?:null
    entidade_sigla = itemEntidades.sigla?:null
    entidade_cnpj = itemEntidades.cnpj?:null
    entidade_bairro = itemEntidades.bairro?:null
    entidade_endereco = itemEntidades.endereco?:null
    entidade_cep = itemEntidades.cep?:null
    entidade_numero = itemEntidades.numero?:null
    entidade_complemento = itemEntidades.complemento?:null
    entidade_telefone = itemEntidades.telefone?:null
    entidade_email = itemEntidades.email?:null
    entidade_site = itemEntidades.site?:null
    entidade_nomeEstado = itemEntidades.nomeEstado?:null
    entidade_nomeMunicipio = itemEntidades.nomeMunicipio?:null
  }
  
  //Filtro de entidades que seguirão com o bloqueio da emissão do relatório se caso não houver bloqueio orçamentário
  filtroMunicipios = "nome = '$entidade_nomeMunicipio'"
  dadosMunicipios = fonteMunicipios.busca(
    criterio: filtroMunicipios,
    campos: "codigoIBGE",
    primeiro: true
  )
  
  //Pinheiral codigoIBGE = 3303955
  se(entidade_nome in ["CUSTOM INFORMÁTICA LTDA", "SIGEIN SISTEMAS LTDA"] || dadosMunicipios.codigoIBGE in (3303955)){
    imprimir "Entidade seguindo a regra do bloqueio"
    
    //Busca dos dados da despesa da solicitação de fornecimento
    filtroDespesas = "solicitacaoFornecimento.id = $i.solicitacaoFornecimento.id"
    dadosDespesas = fonteDespesas.busca(
      criterio: filtroDespesas,
      campos: "id, valorEstimado, saldoDespesa"
    )
    
    valor_despesa = dadosDespesas.collect{it.valorEstimado}.sum()
    
    //Busca se há bloqueio orçamentário
    filtroBloqueios = "solicitacaoFornecimento.id = $i.solicitacaoFornecimento.id"
    dadosBloqueios = fonteBloqueios.busca(
      criterio: filtroBloqueios,
      campos: "id, situacao, valorBloqueio, valorTotalDesbloqueado"
    )
    
    //Bloqueio se caso não houver bloqueio orçamentário cadastrado na despesa
    se(dadosBloqueios.size() == 0 && i.solicitacaoFornecimento.contratacao.tipoInstrumento.classificacao != "ATA"){
      bloqueio = "NAO"
      //suspender("Bloqueado a emissão do relatório pois não há bloqueio orçamentário!")
    }
    
    percorrer(dadosBloqueios) { itemBloqueio ->
      //imprimir "SITUACAO BLOQUEIO --> " + itemBloqueio.situacao
      
      //Bloqueio se caso o bloqueio ainda não foi contabilizado
      se(!(itemBloqueio.situacao in ["CONTABILIZADO", "CONTABILIZADO_PARCIALMENTE", "EXECUTADO_COM_SUCESSO"] && i.solicitacaoFornecimento.contratacao.tipoInstrumento.classificacao != "ATA")){
        bloqueio = "NAO"
        //suspender("Bloqueado a emissão do relatório pois o bloqueio orçamentário ainda não foi contabilizado pela contabilidade!")
      }
    }
  }
  
  //imprimir i
  id_pessoa_fornecedor = i.solicitacaoFornecimento.fornecedor.pessoa.id;
  contratacaoID = i.solicitacaoFornecimento.contratacao.id;
  solicitacaoId = i.solicitacaoFornecimento.id;
  solicitacao_numero = i.solicitacaoFornecimento.numero;
  solicitacao_ano = i.solicitacaoFornecimento.ano;
  solicitacao_observacao = i.solicitacaoFornecimento?.observacao?:"";
  solicitacao_dataSolicitacao = i.solicitacaoFornecimento?.dataSolicitacao?:null
  solicitacao_prazoEntrega = i.solicitacaoFornecimento?.prazoEntrega?.descricao?:"";
  solicitacao_localEntrega = i.solicitacaoFornecimento?.localEntrega?.descricao?:"";
  solicitacao_formaPagamento = i.solicitacaoFornecimento?.formaPagamento?.descricao?:"";
  //imprimir "Id Pessoa "+id_pessoa_fornecedor
  //imprimir "Id Recebimento "+idRecebimento
  //imprimir "Numro do Recebimento "+numeroRecebimento
  //imprimir "Id do Contratação "+contratacaoID
  //imprimir "Número da Solicitação de Fornecimento: $solicitacao_numero"
  //imprimir "Ano da Solicitação de Fornecimento: $solicitacao_ano"
  
  entidade_nome = i.entidade.nome;
  valor_recebimento = i.valorTotal;
  dadosAnulacao = dadosAnulacao;
  fornecedor_nome = i.solicitacaoFornecimento.fornecedor.pessoa.nome;
  fornecedor_cpfCnpj = i.solicitacaoFornecimento.fornecedor.pessoa.cpfCnpj;
  processo_numero = i.solicitacaoFornecimento?.processoAdministrativo?.numeroProcesso?:"";
  processo_ano = i.solicitacaoFornecimento?.contratacao?.anoProcesso?:"";
  processo_objeto = i.solicitacaoFornecimento?.processoAdministrativo?.objeto?:"";
  processo_modalidade = i.solicitacaoFornecimento?.processoAdministrativo?.descricaoModalidade?:"";
  sequencial_numero = i.solicitacaoFornecimento?.contratacao?.sequencial?:"";
  contrato_numero = i.solicitacaoFornecimento?.contratacao?.numeroTermo?:"";
  contrato_data = i.solicitacaoFornecimento?.contratacao?.dataAssinatura?:"";
  validade_contrato = i.solicitacaoFornecimento?.contratacao?.dataFimVigencia?:"";
  contrato_aditivo = i.solicitacaoFornecimento?.aditivo?.sequencial?:"";
  validade_aditivo = i.solicitacaoFornecimento?.aditivo?.dataFinalNova?:null;
  contrato_ano = i.solicitacaoFornecimento?.contratacao?.ano?:"";
  organograma = i.solicitacaoFornecimento?.organograma?.numero?:"";
  organograma_descricao = i.solicitacaoFornecimento?.organograma?.descricao?:"";
  item_descricao = i.material.descricaoCompleta;
  item_valor_total = i.valorTotal;
  item_quantidade = i.quantidade;
  item_valor_unitario = i.valorUnitario;
  item_unidade = i.especificacao.unidadeMedida.simbolo;
  item_numero = i.numero;
  item_marca = i.contratacaoItem?.marca?.descricao?:"";
  item_codigo = i.material?.codigoMaterial?:"";
  item_codigoEspec = i.especificacao?.codigoEspecificacao?:"";
  item_tipo = i.material?.tipoMaterial?:"";
  item_espec = i.especificacao?.descricaoCompleta?:"";
  
  switch(i.material.tipoMaterial) {
    case "MATERIAL":
    item_tipo = "M"
    break;
    case "PERMANENTE":
    item_tipo = "P"
    break;
    case "SERVICO":
    item_tipo = "S"
  }
  
  //Verifica se caso o valor bloqueado é diferente do valor total da solicitação de fornecimento
  /*se(!(valor_despesa == i.solicitacaoFornecimento.vlTotalSolFornec)){
suspender("Bloqueado a emissão do relatório pois o saldo bloqueado está acima ou inferior ao valor total da solicitação de fornecimento!")
}*/
  
  //Busca o Endereço do Fornecedor
  filtroEnderecos = "pessoa.id = ${id_pessoa_fornecedor}"
  itemEnderecos = fonteEnderecos.busca(criterio: filtroEnderecos,campos: "complemento, numero, cep, descricao, logradouro(nome), bairro(nome), municipio(nome, estado(uf)), pessoa(tipo,inscricaoMunicipal, pessoaJuridica(inscricaoEstadual))")
  percorrer (itemEnderecos) { dadosEnderecos ->
    fornecedor_endereco = dadosEnderecos.logradouro?.nome?:"";
    fornecedor_numero = dadosEnderecos.numero?:"";
    fornecedor_cep = dadosEnderecos.cep?:"";
    fornecedor_complemento = dadosEnderecos.complemento?:"";
    fornecedor_bairro = dadosEnderecos.bairro?.nome?:"";
    fornecedor_cidade = dadosEnderecos.municipio?.nome?:"";
    fornecedor_estado = dadosEnderecos.municipio?.estado?.uf?:"";
    fornecedor_inscricao_municipal = dadosEnderecos.pessoa?.inscricaoMunicipal?:"";
    fornecedor_inscricao_estadual = dadosEnderecos.pessoa?.pessoaJuridica?.inscricaoEstadual?:"";
    pessoa_tipo = dadosEnderecos.pessoa?.tipo?:"";
  }
  
  //Busca o Email do Fornecedor
  filtroEmails = "pessoa.id = ${id_pessoa_fornecedor}"
  emails = fonteEmails.busca(criterio: filtroEmails,campos: "descricao")
  percorrer (emails) { email ->
    fornecedor_email = email.descricao?:"";
  }
  
  //Busca o telefone do Fornecedor
  filtroTelefones = "pessoa.id = ${id_pessoa_fornecedor}"
  telefones = fonteTelefones.busca(criterio: filtroTelefones,campos: "descricao")
  percorrer (telefones) { telefone ->
    fornecedor_telefone = telefone.descricao?:"";
  }
  
  //Busca as interações com a Contabilidade 
  filtroIntegracoesContabeisDados = "contratacao.id = ${contratacaoID}" 
  IntegracaodadosContabeis = fonteIntegracoesContabeisDados.busca(criterio: filtroIntegracoesContabeisDados,campos: "despesa(mascaraFormatada, mascara, recursoContabil(numeroFormatado, descricao), numeroDespesa, descricao), interacaoContabilidade(solicitacaoFornecimento(numero)), interacaoContratoContabil(desdobramento, saldoDespesa, valorIntegrar,  empenhoContabilidade(numeroEmpenho, anoEmpenho), interacaoContabilidade(sequencial)), contratacao(objetoContratacao)").collect{it}.findAll{it.interacaoContabilidade.solicitacaoFornecimento.numero == solicitacao_numero}
  
  percorrer (IntegracaodadosContabeis) { dadosContabeis ->
    numero_empenho = dadosContabeis.interacaoContratoContabil?.empenhoContabilidade?.numeroEmpenho?:"";
    empenho_ano = dadosContabeis.interacaoContratoContabil?.empenhoContabilidade?.anoEmpenho?:"";
    despesa_numero = dadosContabeis.despesa?.numeroDespesa?:"";
    despesa_descricao = dadosContabeis.despesa?.descricao?:"";
    despesa_mascara = dadosContabeis.despesa?.mascaraFormatada?:"";
    desdobramento = dadosContabeis.interacaoContratoContabil?.desdobramento?:"";
    objeto_contratacao = dadosContabeis.contratacao?.objetoContratacao?:"";
    recurso_numero = dadosContabeis.despesa?.recursoContabil?.numeroFormatado?:"";
    recurso_descricao = dadosContabeis.despesa?.recursoContabil?.descricao?:"";
    solicitacaoFornecimento = dadosContabeis.interacaoContabilidade.solicitacaoFornecimento.numero?:"";
  }
  
  //Fim
  
  registro = [
    //Entidade
    entidade_nome: entidade_nome,
    entidade_sigla: entidade_sigla,
    entidade_cnpj: entidade_cnpj,
    entidade_bairro: entidade_bairro,
    entidade_endereco: entidade_endereco,
    entidade_cep: entidade_cep,
    entidade_numero: entidade_numero,
    entidade_complemento: entidade_complemento,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_nomeMunicipio: entidade_nomeMunicipio,
    solicitacao_numero: solicitacao_numero,
    solicitacao_ano: solicitacao_ano,
    solicitacao_observacao: solicitacao_observacao,
    solicitacao_dataSolicitacao: solicitacao_dataSolicitacao,
    solicitacao_prazoEntrega: solicitacao_prazoEntrega,
    solicitacao_localEntrega: solicitacao_localEntrega,
    solicitacao_formaPagamento: solicitacao_formaPagamento,
    fornecedor_inscricao_municipal: fornecedor_inscricao_municipal,
    fornecedor_inscricao_estadual: fornecedor_inscricao_estadual,
    fornecedor_nome: fornecedor_nome,
    fornecedor_email: fornecedor_email,
    fornecedor_telefone: fornecedor_telefone,
    fornecedor_endereco: fornecedor_endereco,
    fornecedor_numero: fornecedor_numero,
    fornecedor_cep: fornecedor_cep,
    fornecedor_complemento: fornecedor_complemento,
    fornecedor_cidade: fornecedor_cidade,
    fornecedor_bairro: fornecedor_bairro,
    fornecedor_estado: fornecedor_estado,
    fornecedor_cpfCnpj: fornecedor_cpfCnpj,
    processo_numero: processo_numero,
    processo_ano: processo_ano,
    processo_objeto: processo_objeto,
    processo_modalidade: processo_modalidade,
    sequencial_numero: sequencial_numero,
    contrato_numero: contrato_numero,
    contrato_ano:  contrato_ano,
    contrato_data: contrato_data.formatar('dd/MM/yyyy'),
    validade_contrato: validade_contrato,
    contrato_aditivo: contrato_aditivo,
    validade_aditivo: validade_aditivo,
    item_descricao: item_descricao,
    item_valor_unitario: item_valor_unitario,
    item_quantidade: item_quantidade,
    item_valor_total: item_valor_total,
    item_unidade: item_unidade,
    item_numero: item_numero,
    item_marca: item_marca,
    item_tipo: item_tipo,
    item_codigo: item_codigo,
    item_espec: item_espec,
    item_codigoEspec: item_codigoEspec,
    organograma: organograma,
    organograma_descricao: organograma_descricao,
    numero_empenho: numero_empenho,
    empenho_ano: empenho_ano,
    despesa_numero: despesa_numero,
    despesa_descricao: despesa_descricao,
    despesa_mascara: despesa_mascara,
    desdobramento: desdobramento,
    objeto_contratacao: objeto_contratacao,
    recurso_numero: recurso_numero,
    recurso_descricao: recurso_descricao,
    pessoa_tipo: pessoa_tipo,
    bloqueio: bloqueio
  ]
  //imprimir registro
  
  fonte.inserirLinha(registro)
}
retornar fonte;