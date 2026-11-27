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
  
  tipoContratacao: Esquema.caracter,  
  tipoModalidade: Esquema.caracter,  
  licitacao: Esquema.caracter,
  pregao: Esquema.caracter,
  dataAbertura: Esquema.caracter,
  horaAbertura: Esquema.caracter,
  entregaPrazo: Esquema.caracter,
  obsProcesso: Esquema.caracter,
  dataProcesso: Esquema.caracter,
  
  nomeFornecedor: Esquema.caracter,
  docFornecedor: Esquema.caracter,
  enderecoFornecedor: Esquema.caracter,
  
  itemSequencial: Esquema.caracter,
  itemCodigo: Esquema.caracter,
  itemQtde: Esquema.numero,
  itemUnid: Esquema.caracter,
  itemDescricao: Esquema.caracter,
  itemMarca: Esquema.caracter,
  itemRegMS: Esquema.caracter,
  
  itemUnitario: Esquema.numero,
  itemTotal: Esquema.numero,
  
  listaAssinaturas: Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter
  ]),
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteEntidades = Dados.compras.v1.entidades;
fonteGruposAssinantes = Dados.contratos.v1.gruposAssinantes;
//fonteItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
fonteEnderecos = Dados.contratos.v1.pessoas.enderecos;

pEntidade = parametros.pEntidade.selecionado?.valor
pProcesso = parametros.pProcesso.selecionados?.valor
pAssinantes = parametros.pAssinantes.selecionado?.valor

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = itemEntidades?.cep ?: "";  
  entidade_telefone = itemEntidades?.telefone ?: "";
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

//criterioProcesso = "entidade.id = $pEntidade and processoAdministrativo.id in (${pProcesso.join(', ')}) and participanteClassificacao.situacao = 'VENCEU'"

//dadosItens = fonteItens.busca(criterio: criterioProcesso, ordenacao: "processoAdministrativo.numeroProcesso, participante.fornecedor.pessoa.nome, item.numero asc", campos: "quantidade, valorUnitarioPercentual, valorTotal, participante(fornecedor(pessoa(id, nome, cpfCnpj))), item(numero, material(unidadeMedida(simbolo), codigoMaterial), materialEspecificacao(descricao)), participanteClassificacao(situacao, itemPropostaParticipante(marca)), processoAdministrativo(observacao, dataProcesso, prazoEntrega(descricao), numeroProcesso, parametroExercicio(exercicio), formaContratacao(modalidade(descricao), tipoContratacao, numeroSequencial, anoSequencial, dataAberturaEnvelope))").each{ itemItens ->
  
  
  fonteItens = Dados.compras.v1.processosAdministrativos.participantes.classificacoes.itens;

filtroItens = "entidade.id = $pEntidade and processoAdministrativo.id in (${pProcesso.join(', ')}) and situacao = 'VENCEU'"

dadosItens = fonteItens.busca(criterio: filtroItens, campos: "participante(fornecedor(pessoa(id, nome, cpfCnpj))), itemPropostaParticipante(quantidade, valorUnitarioPercentual, valorTotal, item(numero, material(unidadeMedida(simbolo), codigoMaterial), materialEspecificacao(descricao)), participanteClassificacao(situacao), marca), processoAdministrativo(observacao, dataProcesso, prazoEntrega(descricao), numeroProcesso, parametroExercicio(exercicio), formaContratacao(modalidade(descricao), tipoContratacao, numeroSequencial, anoSequencial, dataAberturaEnvelope))", ordenacao: "processoAdministrativo.numeroProcesso, participante.fornecedor.pessoa.nome, itemPropostaParticipante.item.numero asc").each{ itemItens ->


  fonte.inserirLinha(
    tipoContratacao: getTipoContratacao(itemItens.processoAdministrativo.formaContratacao.tipoContratacao),
    tipoModalidade: itemItens.processoAdministrativo.formaContratacao.modalidade.descricao,
    licitacao: itemItens.processoAdministrativo.formaContratacao.numeroSequencial + "/" + itemItens.processoAdministrativo.formaContratacao.anoSequencial,
    pregao: itemItens.processoAdministrativo.numeroProcesso + "/" + itemItens.processoAdministrativo.parametroExercicio.exercicio,
    dataProcesso: itemItens.processoAdministrativo.dataProcesso.format("dd/MM/yyyy"),
    dataAbertura: itemItens.processoAdministrativo.formaContratacao.dataAberturaEnvelope.ano != 1800 ? itemItens.processoAdministrativo.formaContratacao.dataAberturaEnvelope.format("dd/MM/yyyy") : "",
    horaAbertura: itemItens.processoAdministrativo.formaContratacao.dataAberturaEnvelope.ano != 1800 ? itemItens.processoAdministrativo.formaContratacao.dataAberturaEnvelope.format("HH:mm") : "",
    entregaPrazo: itemItens.processoAdministrativo.prazoEntrega.descricao,
    obsProcesso: itemItens.processoAdministrativo.observacao,
    
    nomeFornecedor: itemItens.participante.fornecedor.pessoa.nome,
    docFornecedor: formataCpfCnpj(itemItens.participante.fornecedor.pessoa.cpfCnpj),
    enderecoFornecedor: getEnderecoFornecedor(itemItens.participante.fornecedor.pessoa.id),
    
    itemSequencial: itemItens.itemPropostaParticipante.item.numero,
    itemCodigo: itemItens.itemPropostaParticipante.item.material.codigoMaterial,
    itemQtde: itemItens.itemPropostaParticipante.quantidade,
    itemUnid: itemItens.itemPropostaParticipante.item.material.unidadeMedida.simbolo,
    itemDescricao: itemItens.itemPropostaParticipante.item.materialEspecificacao.descricao,
    itemMarca: itemItens.itemPropostaParticipante.marca,
    itemRegMS: "",
  
    itemUnitario: itemItens.itemPropostaParticipante.valorUnitarioPercentual,
    itemTotal: itemItens.itemPropostaParticipante.valorTotal,
  
    listaAssinaturas: listaAssinaturas,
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
  )
}

def getEnderecoFornecedor(idPessoa){
  endereco = ''
  
  dadosEnderecos = fonteEnderecos.busca(criterio: "pessoa.id = $idPessoa", campos: "logradouro(tipoLogradouro(descricao), nome, cep), bairro(nome), municipio(nome, estado(uf)), cep, numero").each{ itemEnderecos ->
    
    endereco = itemEnderecos.logradouro.tipoLogradouro.descricao + " " + itemEnderecos.logradouro.nome + (itemEnderecos.numero ? ", " + itemEnderecos.numero : "") + " - " + itemEnderecos.bairro.nome + " - " + itemEnderecos.municipio.nome + "/" + itemEnderecos.municipio.estado.uf + " Cep: " + itemEnderecos.logradouro.cep
  }
  
  retornar endereco
}

def getTipoContratacao(pTipo) {
  
  switch(pTipo) {
    case "LICITACAO": return "Licitação";
    break;
    case "CONTRATACAO_DIRETA": return "Contratação Direta";
    break
    case "ADESAO_REGISTRO_PRECO": return "Adesão à ata de registro de preços";
    break
    case "CHAMADA_PUBLICA_CREDENCIAMENTO": return "Chamada pública / credenciamento";
    break
    default: return "Não Definida"
    break;
  }
}

def formataCpfCnpj(pCpfCnpj, ehEntidade=false){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      if(ehEntidade){
        return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
      } else {
        return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}"
      }
    } else if (pCpfCnpj.length() == 14) {
      if(ehEntidade){
        return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
      }else{
        return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}"
      }
    }
  }
  return ""
}

retornar fonte