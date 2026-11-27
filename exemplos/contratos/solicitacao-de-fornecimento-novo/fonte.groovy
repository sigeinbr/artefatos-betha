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
  
  itens: Esquema.objeto([
    itemNumero: Esquema.caracter,
    itemQtd: Esquema.numero,
    itemUn: Esquema.caracter,
    itemEspecificacao: Esquema.caracter,
    itemMarca: Esquema.caracter,
    itemUnit: Esquema.numero,
    itemTotal: Esquema.numero
  ]),
  
  interacoesContabilidade: Esquema.objeto([
    empenhoNumero: Esquema.caracter,
    empenhoAno: Esquema.caracter,
    despesaNumero: Esquema.caracter,
    despesaDescricao: Esquema.caracter,
    despesaMascara: Esquema.caracter,
    despesaRecursoDescricao: Esquema.caracter,
    despesaRecursoNumero: Esquema.caracter,
    desdobramento: Esquema.caracter
  ]),
  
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
pSolicitacaoNumero = parametros.pSolicitacaoNumero?.valor
pSolicitacaoAno = parametros.pSolicitacaoAno?.valor
pDataAssinatura = parametros.pDataAssinatura?.valor
pEspecificacao = parametros.pEspecificacao.selecionado?.valor ?: "N"
id = parametros.id.valor
pAssinantes = parametros.pAssinantes.selecionado?.valor

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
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


if(id != 0){
  criterioSf = "solicitacaoFornecimento.id = $id"
}else{
  criterioSf = "id > 0"
  
  if(pEntidade){
    criterioSf += " and entidade.id = $pEntidade"
  }
  
  if(pSolicitacaoNumero){
    criterioSf += " and solicitacaoFornecimento.numero = $pSolicitacaoNumero"
  } 
  
  if(pSolicitacaoAno){
    criterioSf += " and solicitacaoFornecimento.ano = $pSolicitacaoAno"
  } 
}

mapSf = [:]

imprimir 'criterioSf: ' + criterioSf

dadosItens = fonteItens.busca(criterio: criterioSf, campos: "id, numero, quantidade, valorUnitario, valorTotal, quantidadeTotalAnulada, valorTotalAnulado, especificacao(descricaoCompleta), material(descricao, unidadeMedida(simbolo)), contratacaoItem(marca(descricao), contratacao(entidade(id, nome))), entidade(id, nome, cnpj, bairro, endereco, cep, complemento, numero, telefone, email, site, nomeEstado, nomeMunicipio), solicitacaoFornecimento(id, repactuacao, numero, dataSolicitacao, observacao, situacao, dataAutorizacaoRejeicao, ano, formaPagamento(descricao), responsavelAutorizacaoRejeicao(pessoa(nome)), fornecedor(pessoa(id, cpfCnpj, nome, tipo)), aditivo(sequencial, dataAditivo), localEntrega(descricao), prazoEntrega(descricao), organograma(numero, descricao), entidade(nome), contratacao(processoAdministrativo(id, idProcessoAdministrativo), numeroProcesso, sequencial, anoProcesso, numeroTermo, ano, objetoContratacao, dataAssinatura, formaPagamento(descricao), fornecedor(id), ataRegistroPreco(numeroAta, dataAta)))").each{ itemItens ->
  
  chave = itemItens.solicitacaoFornecimento.id

  if(!mapSf[chave]){
    mapSf[chave] = [
      gestorContrato: itemItens.contratacaoItem.contratacao.entidade.nome,
      idSf: itemItens.solicitacaoFornecimento.id,
      numeroSf: itemItens.solicitacaoFornecimento.numero + "/" + itemItens.solicitacaoFornecimento.ano,
      repactuacao: itemItens.solicitacaoFornecimento.repactuacao,
      processo: itemItens.solicitacaoFornecimento.contratacao.numeroProcesso ? itemItens.solicitacaoFornecimento.contratacao.numeroProcesso + "/" + itemItens.solicitacaoFornecimento.contratacao.anoProcesso : "",
      contrato: itemItens.solicitacaoFornecimento.contratacao.ano ? itemItens.solicitacaoFornecimento.contratacao.numeroTermo + "/" + itemItens.solicitacaoFornecimento.contratacao.ano : "Sem termo",
      sequencialContrato: itemItens.solicitacaoFornecimento.contratacao.sequencial,
      aditivo: itemItens.solicitacaoFornecimento.aditivo.sequencial ? itemItens.solicitacaoFornecimento.aditivo.sequencial : "N/A",
      dataContratacaoAditivo: itemItens.solicitacaoFornecimento.aditivo.sequencial ? itemItens.solicitacaoFornecimento.aditivo.dataAditivo.format("dd/MM/yyyy") : itemItens.solicitacaoFornecimento.contratacao.dataAssinatura.format("dd/MM/yyyy"),
      dataSolicitacao: itemItens.solicitacaoFornecimento.dataSolicitacao.format("dd/MM/yyyy"),
      dataSolicitacaoDate: itemItens.solicitacaoFornecimento.dataSolicitacao,
      dataHomologacao: getHomologacao(itemItens.solicitacaoFornecimento.contratacao.processoAdministrativo.idProcessoAdministrativo),//getHomologacao(itemItens.solicitacaoFornecimento.contratacao.numeroProcesso, itemItens.solicitacaoFornecimento.contratacao.anoProcesso, itemItens.contratacaoItem.contratacao.entidade.id),
      
      situacaoSf: itemItens.solicitacaoFornecimento.situacao,
      situacaoSfTexto: itemItens.solicitacaoFornecimento.situacao.equals("AGUARDANDO_AUTORIZACAO") ? "AGUARDANDO AUTORIZAÇÃO" : (itemItens.solicitacaoFornecimento.situacao + " por ") + (itemItens.solicitacaoFornecimento.situacao.equals("ANULADA") ? getUsuarioAnulacao(itemItens.solicitacaoFornecimento.id) : itemItens.solicitacaoFornecimento.responsavelAutorizacaoRejeicao.pessoa.nome),
      responsavelAutorizacaoRejeicao: itemItens.solicitacaoFornecimento.responsavelAutorizacaoRejeicao.pessoa.nome,
      dataTramitacao: itemItens.solicitacaoFornecimento.situacao == "ANULADA"   ? getDataAnulacao(itemItens.solicitacaoFornecimento.id)  : (itemItens.solicitacaoFornecimento.dataAutorizacaoRejeicao && itemItens.solicitacaoFornecimento.dataAutorizacaoRejeicao.format("yyyy") != "1800"  ? itemItens.solicitacaoFornecimento.dataAutorizacaoRejeicao.format("dd/MM/yyyy") : itemItens.solicitacaoFornecimento.dataSolicitacao.format("dd/MM/yyyy")),
      fornecedorNome: itemItens.solicitacaoFornecimento.fornecedor.pessoa.nome,
      fornecedorDoc: formataCpfCnpj(itemItens.solicitacaoFornecimento.fornecedor.pessoa.cpfCnpj),
      fornecedorEndereco: getEnderecoFornecedor(itemItens.solicitacaoFornecimento.fornecedor.pessoa.id),
      fornecedorEmail: getEmailFornecedor(itemItens.solicitacaoFornecimento.fornecedor.pessoa.id),
      fornecedorTelefone: getTelefoneFornecedor(itemItens.solicitacaoFornecimento.fornecedor.pessoa.id),
      
      organograma: itemItens.solicitacaoFornecimento.organograma.numero + " - " + itemItens.solicitacaoFornecimento.organograma.descricao,
      condicaoPagamento: itemItens.solicitacaoFornecimento.formaPagamento.descricao ? itemItens.solicitacaoFornecimento.formaPagamento.descricao : itemItens.solicitacaoFornecimento.contratacao.formaPagamento.descricao,
      prazoEntrega: itemItens.solicitacaoFornecimento.prazoEntrega.descricao,
      localEntrega: itemItens.solicitacaoFornecimento.localEntrega.descricao,
      objetoContratacao: itemItens.solicitacaoFornecimento.contratacao.objetoContratacao,
      observacoes: itemItens.solicitacaoFornecimento.observacao,
      
      interacoesContabilidade: getInteracoesContabilidade(itemItens.solicitacaoFornecimento.id),
      
      itens: [[
        itemNumero: itemItens.numero,
        itemQtd: itemItens.quantidade - itemItens.quantidadeTotalAnulada,
        itemUn: itemItens.material.unidadeMedida.simbolo,
        itemEspecificacao: pEspecificacao.equals("S") ? itemItens.especificacao.descricaoCompleta : itemItens.material.descricao + " - " + itemItens.especificacao.descricaoCompleta,
        itemMarca: itemItens.contratacaoItem.marca.descricao,
        itemUnit: itemItens.valorUnitario,
        itemTotal: itemItens.valorTotal - itemItens.valorTotalAnulado,
      ]],
      
      entidade_cnpj: entidade_cnpj,
      entidade_bairro: entidade_bairro,
      entidade_endereco: entidade_endereco,
      entidade_cep: entidade_cep,
      entidade_numero: entidade_numero,
      entidade_telefone: entidade_telefone,
      entidade_email: entidade_email,
      entidade_site: entidade_site,
      entidade_nomeEstado: entidade_nomeEstado,
      entidade_nomeMunicipio: entidade_nomeMunicipio,
      listaAssinaturas: listaAssinaturas,
    ]
  }else{
    mapSf[chave]['itens'] << [
      itemNumero: itemItens.numero,
      itemQtd: itemItens.quantidade - itemItens.quantidadeTotalAnulada,
      itemUn: itemItens.material.unidadeMedida.simbolo,
      itemEspecificacao: pEspecificacao.equals("S") ? itemItens.especificacao.descricaoCompleta : itemItens.material.descricao + " - " + itemItens.especificacao.descricaoCompleta,
      itemMarca: itemItens.contratacaoItem.marca.descricao,
      itemUnit: itemItens.valorUnitario,
      itemTotal: itemItens.valorTotal - itemItens.valorTotalAnulado,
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

def getInteracoesContabilidade(idSf){
  
  lIntegracoes = []
  idInteracao = Dados.contratos.v1.interacoesContabilidade.busca(criterio: "solicitacaoFornecimento.id = $idSf and tipoAcao in ('EMPENHAR', 'REFORCAR_EMPENHO', 'SUBEMPENHAR', 'EMPENHO_COMPLEMENTAR') and situacao != 'DESCARTADO'", campos: "id").collect{it.id}[0]
  
  if(idInteracao){
    dadosIntegracoesContabeisDados = Dados.contratos.v1.integracoesContabeisDados.busca(campos: "id, interacaoContratoContabil(desdobramento, empenhoContabilidade(numeroEmpenho, anoEmpenho)), despesa(descricao, mascara, numeroDespesa, recursoContabil(numeroFormatado, descricao))", criterio: "interacaoContabilidade.id = $idInteracao and tipoIntegracao = 'EMPENHAR' and situacaoIntegracao != 'INDEFERIDO'").each{ itemIntegracoes ->
  
      lIntegracoes << [
        empenhoNumero: itemIntegracoes.interacaoContratoContabil.empenhoContabilidade.numeroEmpenho,
        empenhoAno: itemIntegracoes.interacaoContratoContabil.empenhoContabilidade.anoEmpenho,
        despesaNumero: itemIntegracoes.despesa.numeroDespesa,
        despesaDescricao: itemIntegracoes.despesa.descricao,
        despesaMascara: itemIntegracoes.despesa.mascara,
        despesaRecursoDescricao: itemIntegracoes.despesa.recursoContabil.descricao,
        despesaRecursoNumero: itemIntegracoes.despesa.recursoContabil.numeroFormatado,
        desdobramento: itemIntegracoes.interacaoContratoContabil.desdobramento
      ]
    }
  }
  
  return lIntegracoes
}

def getHomologacao(idProcesso){
  dataHomolog = Dados.compras.v1.processosAdministrativos.atosFinais.busca(criterio: "processoAdministrativo.id = $idProcesso and tipoAto in ('HOMOLOGACAO_E_ADJUDICACAO', 'HOMOLOGACAO_E_ADJUDICACAO')", campos: "id, dhAto").collect{it.dhAto.format("dd/MM/yyyy")}[0]
  return dataHomolog ?: ""
}

def getDataAnulacao(idSf){
  data = Dados.contratos.v1.solicitacoesFornecimento.anulacoes.busca(criterio: "solicitacaoFornecimento.id = $idSf", campos: "dataAnulacao").collect{it.dataAnulacao.format("dd/MM/yyyy")}[0]
  return data ?: ""
}

def getUsuarioAnulacao(idSf){
  userAnulacao = Dados.contratos.v1.solicitacoesFornecimento.anulacoes.busca(criterio: "solicitacaoFornecimento.id = $idSf", campos: "usuarioCriacao").collect{it.usuarioCriacao}[0]
  userSistema = Dados.suite.autorizacoes.v1.autorizacoes.busca(criterio: "user like '$userAnulacao%'", campos: "userName").collect{it.userName}[0]
  return userSistema ?: ""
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

mapSf.each{ chave, valor ->
  imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte