esquema = [
  agrupador: Esquema.caracter,
  idBemOriginal: Esquema.inteiro,
  grupoBemOriginal: Esquema.caracter,
  especieBemOriginal: Esquema.caracter,
  responsavelNomeOriginal: Esquema.caracter,
  responsavelDocumentoOriginal: Esquema.caracter,
  organogramaDescricaoOriginal: Esquema.caracter,
  organogramaNumeroOriginal: Esquema.caracter,
  localizacaoFisicaOriginal: Esquema.caracter,
  
  idTipoTransferencia: Esquema.inteiro,
  classificacaoTipoTransferencia: Esquema.caracter,
  descricaoTipoTransferencia: Esquema.caracter,
  grupoBemTransferencia: Esquema.caracter,
  especieBemTransferencia: Esquema.caracter,
  organogramaNumeroTransferencia: Esquema.caracter,
  organogramaDescricaoTransferencia: Esquema.caracter,
  responsavelNomeTransferencia: Esquema.caracter,
  responsavelDocumentoTransferencia: Esquema.caracter,
  dataHoraTransferencia: Esquema.caracter,
  numeroTransferencia: Esquema.inteiro,
  observacaoTransferencia: Esquema.caracter,
  localizacaoFisicaTransferencia: Esquema.caracter,
  entidadeTransferencia: Esquema.caracter,
  entidadeDestinoTransferencia: Esquema.caracter,
  
  idBem: Esquema.inteiro,
  descricaoBem: Esquema.caracter,
  numeroRegistroBem: Esquema.inteiro,
  numeroPlacaBem: Esquema.caracter,
  valorLiquidoContabilBem: Esquema.numero,
  contaContabil: Esquema.caracter,
  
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
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteTransferencias = Dados.patrimonio.v1.bens.transferencias;
fonteItensEquivalenciasInformados = Dados.contabilidade.v1.itensEquivalenciasInformados;

fonteEntidades = Dados.patrimonio.v1.entidades;
fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
  entidade_cnpj = formataCpfCnpj(itemEntidades.cnpj);  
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

pEntidade = parametros.pEntidade.selecionado
pDataInicial = parametros.pDataInicial?.valor?.format("yyyy-MM-dd'T'00:00:00")
pDataFinal = parametros.pDataFinal?.valor?.format("yyyy-MM-dd'T'23:59:59")
pNumTransferencia = parametros.pNumTransferencia.selecionados
pNumPlaca = parametros.pNumPlaca.selecionados
pNovoResponsavel = parametros.pNovoResponsavel.selecionados
pGrupoBem = parametros.pGrupoBem.selecionados
pLocalizacaoFisica = parametros.pLocalizacaoFisica.selecionados
pOrganograma = parametros.pOrganograma.selecionados
pContaContabil = parametros.pContaContabil.selecionado
pAgrupar = parametros.pAgrupar?.selecionado?.valor

criterioBens = "bem.entidade.id = $pEntidade and transferencia.dhTransferencia >= $pDataInicial and transferencia.dhTransferencia <= $pDataFinal"

if(pNumTransferencia){
  criterioBens += " and transferencia.situacao in (${pNumTransferencia.join(', ')})"
}
if(pNumPlaca){
  criterioBens += " and bem.numeroPlaca in ('${pNumPlaca.join("', '")}')"
}
if(pNovoResponsavel){
  criterioBens += " and responsavel.id in (${pNovoResponsavel.join(', ')})"
}
if(pGrupoBem){
  criterioBens += " and grupoBem.id in (${pGrupoBem.join(', ')})"
}
if(pLocalizacaoFisica){
  criterioBens += " and localizacaoFisica.id in (${pLocalizacaoFisica.join(', ')})"
}
if(pOrganograma){
  criterioBens += " and organograma.id in (${pOrganograma.join(', ')})"
}

//imprimir 'criterioBens: ' + criterioBens

dadosTransferencias = fonteTransferencias.busca(ordenacao: "transferencia.situacao asc, transferencia.dhTransferencia asc", criterio: criterioBens, campos: "id, transferenciaBemOriginal(id, grupoBem(descricao), especieBem(descricao), responsavel(pessoa(cpfCnpj, nome)), organograma(id, numero, descricao), localizacaoFisica(descricao)), transferencia(nroTransferencia, dhTransferencia, observacao, entidade(nome), tipoTransferencia(id, descricao, classificacao), grupoBem(descricao), especieBem(descricao), responsavel(pessoa(cpfCnpj, nome)), organograma(id, numero, descricao), localizacaoFisica(descricao), entidadeDestino(nome)), bem(grupoBem(descricao), id, organograma(id, numero, descricao), numeroRegistro, descricao, numeroPlaca, entidade(id, nome, sigla, cnpj, bairro, endereco, cep, numero, complemento, telefone, fax, email, site, esfera, codigoTce, fusoHorario, horarioAtendimento, rpps, nomeEstado, nomeMunicipio), bemValores(vlLiquidoContabil))").each{ itemTransferencias ->
  
  //imprimir itemTransferencias
  
  contaContabil = ''
  //grupoBem = itemTransferencias.transferencia.grupoBem.descricao ?: itemTransferencias.transferenciaBemOriginal.grupoBem.descricao
  grupoBem = itemTransferencias.bem.grupoBem.descricao
  
  criterioEquivalencia = "equivalencia.configuracaoEquivalencia.descricao in ('Interação Patrimônio: Bens Móveis', 'Interação Patrimônio: Intangível', 'Interação Patrimônio: Bens Imóveis') and valor = '$grupoBem'"
  
  if(pContaContabil){
    contaContabil = fonteItensEquivalenciasInformados.busca(criterio: criterioEquivalencia,campos: "valor, id, equivalencia(configuracaoEquivalencia(exercicio(ano), entidade(nome, id, cnpj)), descricaoContaContabil, mascara)").collect{it.equivalencia.mascara}[0]
  }
  
  //imprimir contaContabil
  
  registro = [
    agrupador: getAgrupador(itemTransferencias),
    idBemOriginal: itemTransferencias.transferenciaBemOriginal.id,
    grupoBemOriginal: itemTransferencias.transferenciaBemOriginal.grupoBem.descricao,
    especieBemOriginal: itemTransferencias.transferenciaBemOriginal.especieBem.descricao,
    responsavelNomeOriginal: itemTransferencias.transferenciaBemOriginal.responsavel.pessoa.nome,
    responsavelDocumentoOriginal: itemTransferencias.transferenciaBemOriginal.responsavel.pessoa.cpfCnpj,
    organogramaDescricaoOriginal: itemTransferencias.transferenciaBemOriginal.organograma.descricao,
    organogramaNumeroOriginal: itemTransferencias.transferenciaBemOriginal.organograma.numero,
    localizacaoFisicaOriginal: itemTransferencias.transferenciaBemOriginal.localizacaoFisica.descricao,
    
    idTipoTransferencia: itemTransferencias.transferencia.tipoTransferencia.id,
    classificacaoTipoTransferencia: itemTransferencias.transferencia.tipoTransferencia.classificacao,
    descricaoTipoTransferencia: itemTransferencias.transferencia.tipoTransferencia.descricao,
    grupoBemTransferencia: itemTransferencias.transferencia.grupoBem.descricao,
    especieBemTransferencia: itemTransferencias.transferencia.especieBem.descricao,
    organogramaNumeroTransferencia: itemTransferencias.transferencia.organograma.numero,
    organogramaDescricaoTransferencia: itemTransferencias.transferencia.organograma.descricao,
    responsavelNomeTransferencia: itemTransferencias.transferencia.responsavel.pessoa.nome,
    responsavelDocumentoTransferencia: itemTransferencias.transferencia.responsavel.pessoa.cpfCnpj,
    dataHoraTransferencia: itemTransferencias.transferencia.dhTransferencia.format("dd/MM/yyyy"),
    numeroTransferencia: itemTransferencias.transferencia.nroTransferencia,
    observacaoTransferencia: itemTransferencias.transferencia.observacao,
    localizacaoFisicaTransferencia: itemTransferencias.transferencia.localizacaoFisica.descricao,
    entidadeTransferencia: itemTransferencias.transferencia.entidade.nome,
    entidadeDestinoTransferencia: itemTransferencias.transferencia.entidadeDestino.nome,
    
    idBem: itemTransferencias.bem.id,
    descricaoBem: itemTransferencias.bem.descricao,
    numeroRegistroBem: itemTransferencias.bem.numeroRegistro,
    numeroPlacaBem: itemTransferencias.bem.numeroPlaca,
    valorLiquidoContabilBem: itemTransferencias.bem.bemValores.vlLiquidoContabil,
    contaContabil: contaContabil,
    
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
  ]
  
  imprimir registro
  
  fonte.inserirLinha(registro)
}

def getAgrupador(obj){
  agrupador = ''
  
  if(pAgrupar){
    if(pAgrupar.equals("LOCALIZACAO")){
      agrupador = obj.transferencia.localizacaoFisica.descricao ?: obj.transferenciaBemOriginal.localizacaoFisica.descricao ?: 'Sem localização definida'
    }else if(pAgrupar.equals("ORGANOGRAMA")){
      agrupador = obj.transferencia.organograma.descricao ?: obj.transferenciaBemOriginal.organograma.descricao
    }else{
      agrupador = obj.transferencia.responsavel.pessoa.nome ?: obj.transferenciaBemOriginal.responsavel.pessoa.nome
    }
  }
  retornar agrupador
}

def formataCpfCnpj(pCpfCnpj){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
    } else if (pCpfCnpj.length() == 14) {
      return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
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
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..5]}-${pTelefone[6..9]}"
    }
    else if (pTelefone.length() == 11) {
      return "Telefone: (${pTelefone[0..1]}) ${pTelefone[2..6]}-${pTelefone[7..10]}"
    }
  }
  return ""
}


retornar fonte