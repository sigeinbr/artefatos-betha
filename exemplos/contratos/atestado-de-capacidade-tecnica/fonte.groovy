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
  entidadeSolicitacao: Esquema.caracter,
  fornecedorId: Esquema.inteiro,
  fornecedor: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  materialId: Esquema.inteiro,
  materialDescricao: Esquema.caracter,
  especificacao: Esquema.caracter,
  valorTotal: Esquema.numero,
  modalidadeLegal: Esquema.caracter,
  numeroSF: Esquema.inteiro,
  anoSF: Esquema.inteiro,
  recebimentosSF: Esquema.objeto([
    numeroRecebimento: Esquema.inteiro,
    comprovanteRecebimento: Esquema.objeto([
      numeroComprovante: Esquema.caracter,
      serieComprovante: Esquema.caracter,
      codigoComprovante: Esquema.caracter,
      valorComprovante: Esquema.numero,
    ]),
  ]),
  itemNumero: Esquema.caracter,
  itemMarca: Esquema.caracter,
  itemValorUnitario: Esquema.numero,
  itemQuantidade: Esquema.numero,
  processoAdministrativoNumero: Esquema.caracter,
  processoAdministrativoAno: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteItens = Dados.contratos.v1.contratacoes.itens;
fonteAnexos = Dados.contratos.v1.solicitacaofornecimento.recebimento.anexos;
fonteItensSolicitacoes = Dados.contratos.v1.solicitacoesFornecimento.itens;
fonteEntidades = Dados.contratos.v1.entidades;

pEntidade = parametros.pEntidade.selecionado
pExercicio = parametros.pExercicio.valor
pFornecedor = parametros.pFornecedor.selecionados
pProcesso = parametros.pProcesso.selecionados?.valor?.collect{it.toLong()}
pContratacao = parametros.pContratacao.selecionados

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = formataCpfCnpj(itemEntidades.cnpj, true);  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = formataCep(itemEntidades.cep);  
  entidade_telefone = formatarTelefone(itemEntidades.telefone);
  entidade_email = itemEntidades?.email ?: null;
  entidade_site = itemEntidades?.site ?: null;
}

criterio = ""
if (pEntidade) {
  criterio += "entidade.id = ${pEntidade}"
}
if (pExercicio) {
  if (criterio) {
    criterio += " and "
  }
  criterio += "solicitacaoFornecimento.parametroExercicio.exercicio = ${pExercicio}"
}
if (pFornecedor) {
  if (criterio) {
    criterio += " and "
  }
  criterio += "solicitacaoFornecimento.contratacao.fornecedor.id in (${pFornecedor.join(',')})"
}

if (pContratacao) {
  if (criterio) {
    criterio += " and "
  }
  criterio += "solicitacaoFornecimento.contratacao.id in (${pContratacao.join(', ')})"
}

mapaSolicitacaoFornecimento = [:]
mapRecebimentos = [:]

dadosItensSolicitacoes = fonteItensSolicitacoes.busca(criterio: criterio, campos: "numero, quantidade, valorUnitario, quantidadeTotalRecebimento, valorTotalRecebimento, solicitacaoFornecimento.contratacao.processoAdministrativo(modalidadeLegal, descricaoModalidade), solicitacaoFornecimento(id, numero, ano, processoAdministrativo(parametroExercicio(exercicio), numeroProcesso)), quantidadeTotalRecebimento, valorTotal, solicitacaoFornecimento(parametroExercicio(exercicio), contratacao(id, numeroTermo, ano, fornecedor(id, pessoa(nome, cpfCnpj))), processoAdministrativo(idProcessoAdministrativo, numeroProcesso, parametroExercicio(exercicio))), material(id, descricaoCompleta), especificacao(descricaoCompleta), entidade(nome), contratacaoItem(marca(descricao), contratacao(processoAdministrativo(idProcessoAdministrativo))), solicitacaoFornecimento(contratacao(processoAdministrativo(idProcessoAdministrativo)), contratacaoItem(contratacao(processoAdministrativo(id))), processoAdministrativo(idProcessoAdministrativo))").collect{ it }

idsSfs = dadosItensSolicitacoes.solicitacaoFornecimento.id

idsSfs.collate(100).each{ idSf ->
  fonteRecebimentos = Dados.contratos.v1.solicitacoesFornecimento.recebimentos;
  
  dadosRecebimentos = fonteRecebimentos.busca(criterio: "solicitacaoFornecimento.id in (${idSf.join(', ')})", campos: "id, solicitacaoFornecimento(id, numero), numero").each{ itemRecebimentos ->
    
    imprimir 'itemRecebimentos: ' + itemRecebimentos
    
    chave = [
      idSf: itemRecebimentos.solicitacaoFornecimento.id,
      idRecebimento: itemRecebimentos.id,
    ]
    
    mapRecebimentos[chave] = [
      numeroRecebimento: itemRecebimentos.numero,
      comprovanteRecebimento: [],
    ]
  }
}

mapRecebimentos.each{ chave, valor ->
  fonteComprovantes = Dados.contratos.v1.solicitacoesFornecimento.recebimentos.comprovantes;
  
  dadosComprovantes = fonteComprovantes.busca(criterio: "solicitacaoFornecimentoRecebimento.id in (${chave.idRecebimento})", campos: "solicitacaoFornecimentoRecebimento(id, solicitacaoFornecimento(id)), comprovante(numeroComprovante, serie, codigoValidacao), valor").each{ itemComprovantes ->
    
    imprimir 'itemComprovantes: ' + itemComprovantes
    chave = [
      idSf: itemComprovantes.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.id,
      idRecebimento: itemComprovantes.solicitacaoFornecimentoRecebimento.id,
    ]
    
    mapRecebimentos[chave].comprovanteRecebimento << [
      numeroComprovante: itemComprovantes.comprovante.numeroComprovante,
      serieComprovante: itemComprovantes.comprovante.serie,
      codigoComprovante: itemComprovantes.comprovante.codigoValidacao,
      valorComprovante: itemComprovantes.valor
    ]
  }
}

dadosItensSolicitacoes.each{ item ->
  
  if(pProcesso && 
     !(pProcesso.contains(item.solicitacaoFornecimento.processoAdministrativo.idProcessoAdministrativo)) && 
     !(pProcesso.contains(item.solicitacaoFornecimento.contratacao.processoAdministrativo.idProcessoAdministrativo))){
    return
  }
  
  chave = [
    solicitacaoFornecimento: item.solicitacaoFornecimento.id,
    material: item.material.id
  ]
  
  registro = [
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
    modalidadeLegal: item.solicitacaoFornecimento.contratacao.processoAdministrativo?.descricaoModalidade ?: "Não informado",
    entidadeSolicitacao: item.entidade.nome,
    fornecedorId: item.solicitacaoFornecimento.contratacao.fornecedor.id,
    fornecedor: item.solicitacaoFornecimento.contratacao.fornecedor.pessoa.nome,
    cpfCnpj: formataCpfCnpj(item.solicitacaoFornecimento.contratacao.fornecedor.pessoa.cpfCnpj),
    materialId: item.material.id,
    materialDescricao: item.material.descricaoCompleta,
    itemNumero: item.numero,
    itemMarca: item.contratacaoItem.marca.descricao ?: "Não informada",
    itemValorUnitario: item.valorUnitario,
    itemQuantidade: item.quantidade,
    processoAdministrativoNumero: item.solicitacaoFornecimento.processoAdministrativo.numeroProcesso ? item.solicitacaoFornecimento.processoAdministrativo.numeroProcesso : "Sem processo",
    processoAdministrativoAno: item.solicitacaoFornecimento.processoAdministrativo.parametroExercicio.exercicio ?: "0",
    especificacao: item.especificacao.descricaoCompleta,
    valorTotal: item.valorTotal,
    numeroSF: item.solicitacaoFornecimento.numero,
    anoSF: item.solicitacaoFornecimento.ano,
    recebimentosSF: mapRecebimentos.findAll{ chave, valor -> chave.idSf == item.solicitacaoFornecimento.id }.values()
  ]
  
  if(!mapaSolicitacaoFornecimento[chave]) {
    mapaSolicitacaoFornecimento[chave] = registro
  } else {
    mapaSolicitacaoFornecimento[chave] << registro
  }
}



mapaSolicitacaoFornecimento = mapaSolicitacaoFornecimento.sort{a, b -> a.value.get("entidadeSolicitacao") <=> b.value.get("entidadeSolicitacao") ?: 
  a.value.get("fornecedor") <=> b.value.get("fornecedor") ?:
  a.value.get("modalidadeLegal") <=> b.value.get("modalidadeLegal") ?:
  a.value.get("processoAdministrativoAno") <=> b.value.get("processoAdministrativoAno") ?:
  a.value.get("processoAdministrativoNumero") <=> b.value.get("processoAdministrativoNumero") ?:
  a.value.get("anoSF") <=> b.value.get("anoSF") ?:
  a.value.get("numeroSF") <=> b.value.get("numeroSF") ?:
  a.value.get("itemNumero") <=> b.value.get("itemNumero")}

mapaSolicitacaoFornecimento.each{ chave, valor ->
  imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte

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

def formataCep(pCep){
  if (pCep) {
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}

def formatarTelefone(pTelefone){
  if (pTelefone) {
    if (pTelefone.length() == 10) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    }
    else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
  
}