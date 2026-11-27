esquema = [
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  
  gestorContrato: Esquema.caracter,
  idSf: Esquema.caracter,
  numeroSf: Esquema.caracter,
  repactuacao: Esquema.caracter,
  processo: Esquema.caracter,
  contrato: Esquema.caracter,
  sequencialContrato: Esquema.caracter,
  aditivo: Esquema.caracter,
  dataContratacaoAditivo: Esquema.caracter,
  dataSolicitacao: Esquema.caracter,
  dataSolicitacaoDate: Esquema.data,
  dataHomologacao: Esquema.caracter,
  
  situacaoSf: Esquema.caracter,
  situacaoSfTexto: Esquema.caracter,
  responsavelAutorizacaoRejeicao: Esquema.caracter,
  dataTramitacao: Esquema.caracter,
  
  fornecedorNome: Esquema.caracter,
  fornecedorDoc: Esquema.caracter,
  fornecedorEndereco: Esquema.caracter,
  fornecedorEmail: Esquema.caracter,
  fornecedorTelefone: Esquema.caracter,
  
  organograma: Esquema.caracter,
  condicaoPagamento: Esquema.caracter,
  prazoEntrega: Esquema.caracter,
  localEntrega: Esquema.caracter,
  objetoContratacao: Esquema.caracter,
  observacoes: Esquema.caracter,
  
  empenhoNumero: Esquema.caracter,
  empenhoAno: Esquema.caracter,
  despesaNumero: Esquema.caracter,
  despesaDescricao: Esquema.caracter,
  despesaMascara: Esquema.caracter,
  despesaRecursoDescricao: Esquema.caracter,
  despesaRecursoNumero: Esquema.caracter,
  desdobramento: Esquema.caracter,
  dataReferencia: Esquema.data,
  
  itemNumero: Esquema.caracter,
  itemQtd: Esquema.numero,
  itemUn: Esquema.caracter,
  itemEspecificacao: Esquema.caracter,
  itemMarca: Esquema.caracter,
  itemUnit: Esquema.numero,
  itemTotal: Esquema.numero,
  
  listaAssinaturas: Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ]),
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteEntidades = Dados.contratos.v1.entidades;
fonteGruposAssinantes = Dados.contratos.v1.gruposAssinantes;
fonteItens = Dados.contratos.v1.solicitacoesFornecimento.itens;

pEntidade = parametros.pEntidade.selecionado?.valor
pContratoSequencial = parametros.pContratoSequencial.selecionado.valor
pDataAssinatura = parametros.pDataAssinatura?.valor
pAssinantes = parametros.pAssinantes.selecionado?.valor

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "nome, endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades.cnpj ? ("CNPJ: " + formataCpfCnpj(itemEntidades.cnpj)) : "";
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = itemEntidades.cep ? formataCep(itemEntidades.cep) : "";
  entidade_telefone = itemEntidades.telefone ? ("Telefone: " + formatarTelefone(itemEntidades.telefone)) : "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}

listaAssinaturas = []
if(pAssinantes){
  dadosGruposAssinantes = fonteGruposAssinantes.busca(criterio: "grupoAssinatura.id = $pAssinantes", campos: "responsavel(pessoa(nome, cpfCnpj), funcao, complementoFuncao)").each{ itemGruposAssinantes ->
    listaAssinaturas << [
      nome: itemGruposAssinantes.responsavel.pessoa.nome,
      cpf: itemGruposAssinantes.responsavel.pessoa.cpfCnpj,
      funcao: itemGruposAssinantes.responsavel.funcao,
      complemento: itemGruposAssinantes.responsavel.complementoFuncao
    ]
  }
}

def getTelefoneFornecedor(idPessoa){
  telefone = Dados.contratos.v1.pessoas.telefones.busca(criterio: "pessoa.id = $idPessoa", campos: "numero").collect{it.numero}[0]
  return telefone ? formatarTelefone(telefone) : ""
}

def getEmailFornecedor(idPessoa){
  email = Dados.contratos.v1.pessoas.emails.busca(criterio: "pessoa.id = $idPessoa", campos: "email").collect{it.email}[0]
  return email ?: ""
}

def getEnderecoFornecedor(idPessoa){
  
  enderecoFormatado = ""
  endereco = Dados.contratos.v1.pessoas.enderecos.busca(criterio: "pessoa.id = $idPessoa", campos: "logradouro(nome, cep, municipio(nome, estado(uf))), numero, bairro(nome)").collect{it}
  
  if(endereco){
    enderecoFormatado = endereco.logradouro.nome[0] + (endereco.numero[0] ? ", " + endereco.numero[0] : "") + ", " + endereco.bairro.nome[0] + (endereco.logradouro.cep[0] ? " - " + formataCep(endereco.logradouro.cep[0]) : "") + " - " + endereco.logradouro.municipio.nome[0] + "/" + endereco.logradouro.municipio.estado.uf[0]
  }
  
  return enderecoFormatado
}

lIntegracoes = []
idInteracao = Dados.contratos.v1.interacoesContabilidade.busca(criterio: "contratacao.id = $pContratoSequencial and origem = 'CONTRATACAO' and tipoAcao in ('EMPENHAR')", campos: "id").collect{it.id}[0]

dadosIntegracoesContabeisDados = Dados.contratos.v1.integracoesContabeisDados.busca(campos: "id, interacaoContratoContabil(desdobramento, empenhoContabilidade(numeroEmpenho, anoEmpenho)), despesa(descricao, mascara, numeroDespesa, recursoContabil(numeroFormatado, descricao)), contratacao(processoAdministrativo(numeroProcesso, formaPagamento(descricao), prazoEntrega(descricao), parametroExercicio(exercicio)), id, numeroTermo, ano, numeroProcesso, anoProcesso, entidade(id, nome), sequencial, formaPagamento(descricao), prazoEntrega(descricao), objetoContratacao, observacao), interacaoContabilidade(dataReferencia), fornecedor(pessoa(nome, cpfCnpj, id))", criterio: "interacaoContabilidade.id = $idInteracao and tipoIntegracao = 'EMPENHAR' and situacaoIntegracao != 'INDEFERIDO'").each{ itemIntegracoes ->
  
  fonteItens = Dados.contratos.v1.contratacoes.itens;
  filtroItens = "contratacao.id = $itemIntegracoes.contratacao.id"
  dadosItens = fonteItens.busca(criterio: filtroItens,campos: "numero, quantidade, material(unidadeMedida(simbolo)), especificacao(descricao), marca(descricao), valorTotal, valorUnitarioPercentual", primeiro:true)
  
  se(dadosItens.isEmpty()){
    
    fonte.inserirLinha([
      gestorContrato: itemIntegracoes.contratacao.entidade.nome,
      processo: itemIntegracoes.contratacao.numeroProcesso ? itemIntegracoes.contratacao.numeroProcesso + "/" + itemIntegracoes.contratacao.anoProcesso : "",
      contrato: itemIntegracoes.contratacao.ano ? itemIntegracoes.contratacao.numeroTermo + "/" + itemIntegracoes.contratacao.ano : "Sem termo",
      sequencialContrato: itemIntegracoes.contratacao.sequencial,
      dataHomologacao: getHomologacao(itemIntegracoes.contratacao.numeroProcesso, itemIntegracoes.contratacao.anoProcesso, itemIntegracoes.contratacao.entidade.id),
      
      fornecedorNome: itemIntegracoes.fornecedor.pessoa.nome,
      fornecedorDoc: formataCpfCnpj(itemIntegracoes.fornecedor.pessoa.cpfCnpj),
      fornecedorEndereco: getEnderecoFornecedor(itemIntegracoes.fornecedor.pessoa.id),
      fornecedorEmail: getEmailFornecedor(itemIntegracoes.fornecedor.pessoa.id),
      fornecedorTelefone: getTelefoneFornecedor(itemIntegracoes.fornecedor.pessoa.id),
      
      //condicaoPagamento: itemIntegracoes.formaPagamento.descricao ? itemIntegracoes.formaPagamento.descricao : itemIntegracoes.solicitacaoFornecimento.contratacao.formaPagamento.descricao,
      condicaoPagamento: itemIntegracoes.contratacao?.processoAdministrativo?.formaPagamento?.descricao?:"",
      prazoEntrega: itemIntegracoes.contratacao?.processoAdministrativo?.prazoEntrega?.descricao?:"",
      //localEntrega: itemIntegracoes.solicitacaoFornecimento.localEntrega.descricao,
      objetoContratacao: itemIntegracoes.contratacao.objetoContratacao,
      observacoes: itemIntegracoes.contratacao?.observacao?:"",
      
      empenhoNumero: itemIntegracoes.interacaoContratoContabil.empenhoContabilidade.numeroEmpenho,
      empenhoAno: itemIntegracoes.interacaoContratoContabil.empenhoContabilidade.anoEmpenho,
      despesaNumero: itemIntegracoes.despesa.numeroDespesa,
      despesaDescricao: itemIntegracoes.despesa.descricao,
      despesaMascara: itemIntegracoes.despesa?.mascara?:"",
      despesaRecursoDescricao: itemIntegracoes.despesa.recursoContabil.descricao,
      despesaRecursoNumero: itemIntegracoes.despesa.recursoContabil.numeroFormatado,
      desdobramento: itemIntegracoes.interacaoContratoContabil.desdobramento,
      dataReferencia: itemIntegracoes.interacaoContabilidade.dataReferencia,
      
      itemNumero: "",
      itemQtd: null,
      itemUn: "",
      itemEspecificacao: "",
      itemMarca: "",
      itemUnit: null,
      itemTotal: null,
      
      entidade_cnpj: entidade_cnpj,
      entidade_endereco: entidade_endereco,
      entidade_numero: entidade_numero,
      entidade_bairro: entidade_bairro,
      entidade_nomeMunicipio: entidade_nomeMunicipio,
      entidade_nomeEstado: entidade_nomeEstado,
      entidade_cep: entidade_cep,
      entidade_telefone: entidade_telefone,
      entidade_email: entidade_email,
      entidade_site: entidade_site
    ])
    
  }senao{
    
    fonteItens = Dados.contratos.v1.contratacoes.itens;
    filtroItens = "contratacao.id = $itemIntegracoes.contratacao.id"
    dadosItens = fonteItens.busca(criterio: filtroItens,campos: "numero, quantidade, material(unidadeMedida(simbolo)), especificacao(descricao), marca(descricao), valorTotal, valorUnitarioPercentual")
    
    percorrer (dadosItens) { itemItens ->
      
      fonte.inserirLinha([
        gestorContrato: itemIntegracoes.contratacao.entidade.nome,
        processo: itemIntegracoes.contratacao.numeroProcesso ? itemIntegracoes.contratacao.numeroProcesso + "/" + itemIntegracoes.contratacao.anoProcesso : "",
        contrato: itemIntegracoes.contratacao.ano ? itemIntegracoes.contratacao.numeroTermo + "/" + itemIntegracoes.contratacao.ano : "Sem termo",
        sequencialContrato: itemIntegracoes.contratacao.sequencial,
        dataHomologacao: getHomologacao(itemIntegracoes.contratacao.numeroProcesso, itemIntegracoes.contratacao.anoProcesso, itemIntegracoes.contratacao.entidade.id),
        
        fornecedorNome: itemIntegracoes.fornecedor.pessoa.nome,
        fornecedorDoc: formataCpfCnpj(itemIntegracoes.fornecedor.pessoa.cpfCnpj),
        fornecedorEndereco: getEnderecoFornecedor(itemIntegracoes.fornecedor.pessoa.id),
        fornecedorEmail: getEmailFornecedor(itemIntegracoes.fornecedor.pessoa.id),
        fornecedorTelefone: getTelefoneFornecedor(itemIntegracoes.fornecedor.pessoa.id),
        
        //condicaoPagamento: itemIntegracoes.formaPagamento.descricao ? itemIntegracoes.formaPagamento.descricao : itemIntegracoes.solicitacaoFornecimento.contratacao.formaPagamento.descricao,
        condicaoPagamento: itemIntegracoes.contratacao?.processoAdministrativo?.formaPagamento?.descricao?:"",
        prazoEntrega: itemIntegracoes.contratacao?.processoAdministrativo?.prazoEntrega?.descricao?:"",
        //localEntrega: itemIntegracoes.solicitacaoFornecimento.localEntrega.descricao,
        objetoContratacao: itemIntegracoes.contratacao.objetoContratacao,
        observacoes: itemIntegracoes.contratacao?.observacao?:"",
        
        empenhoNumero: itemIntegracoes.interacaoContratoContabil.empenhoContabilidade.numeroEmpenho,
        empenhoAno: itemIntegracoes.interacaoContratoContabil.empenhoContabilidade.anoEmpenho,
        despesaNumero: itemIntegracoes.despesa.numeroDespesa,
        despesaDescricao: itemIntegracoes.despesa.descricao,
        despesaMascara: itemIntegracoes.despesa?.mascara?:"",
        despesaRecursoDescricao: itemIntegracoes.despesa.recursoContabil.descricao,
        despesaRecursoNumero: itemIntegracoes.despesa.recursoContabil.numeroFormatado,
        desdobramento: itemIntegracoes.interacaoContratoContabil.desdobramento,
        dataReferencia: itemIntegracoes.interacaoContabilidade.dataReferencia,
        
        itemNumero: itemItens.numero,
        itemQtd: itemItens.quantidade,
        itemUn: itemItens.material.unidadeMedida.simbolo,
        itemEspecificacao: itemItens.especificacao.descricao,
        itemMarca: itemItens.marca?.descricao?:"",
        itemUnit: itemItens.valorUnitarioPercentual,
        itemTotal: itemItens.valorTotal,
        
        entidade_cnpj: entidade_cnpj,
        entidade_endereco: entidade_endereco,
        entidade_numero: entidade_numero,
        entidade_bairro: entidade_bairro,
        entidade_nomeMunicipio: entidade_nomeMunicipio,
        entidade_nomeEstado: entidade_nomeEstado,
        entidade_cep: entidade_cep,
        entidade_telefone: entidade_telefone,
        entidade_email: entidade_email,
        entidade_site: entidade_site
      ])
    }
  }
}

def getHomologacao(numProcesso, anoProcesso, entidadeId){
  dataHomolog = Dados.compras.v1.processosAdministrativos.atosFinais.busca(criterio: "entidade.id = $entidadeId and processoAdministrativo.numeroProcesso = $numProcesso and processoAdministrativo.parametroExercicio.exercicio = $anoProcesso and tipoAto in ('HOMOLOGACAO_E_ADJUDICACAO', 'HOMOLOGACAO_RATIFICACAO')", campos: "id, dhAto").collect{it.dhAto.format("dd/MM/yyyy")}[0]
  return dataHomolog ?: ""
}

def formataCpfCnpj(pCpfCnpj){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
    }
  }
  return ""
}

def formataCep(pCep){
  if(pCep){
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

def formatarTelefone(pTelefone){
  if(pTelefone){
    if (pTelefone.length() == 10) {
      return "(${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    }
    else if (pTelefone.length() == 11) {
      return "(${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
}

retornar fonte