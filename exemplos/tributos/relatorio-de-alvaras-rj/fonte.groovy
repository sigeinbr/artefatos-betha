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
  
  cnae: Esquema.caracter,
  tipoAlvara: Esquema.caracter, 
  codigoAlvara: Esquema.caracter,
  contribuinte: Esquema.caracter,
  enderecoEconomico: Esquema.caracter,
  documento: Esquema.caracter,
  dataEmissao: Esquema.caracter,
  dataValidade: Esquema.caracter,
  
];

fonte = Dados.dinamico.v2.novo(esquema);
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
fonteDocumentos = Dados.tributos.v2.documentos;
fonteAtividades = Dados.tributos.v2.economicos.atividades;
fonteEconomicos = Dados.tributos.v2.economicos;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "id, endereco, bairro, cnpj, cep, numero, telefone, email, site, municipio(nome, estado(nome))").each{ itemEntidades ->
  
  entidade_cnpj = itemEntidades?.cnpj ?: "";  
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.municipio?.nome ?: "";
  entidade_nomeEstado = itemEntidades?.municipio?.estado?.nome ?: "";
  entidade_cep = itemEntidades?.cep ?: "";  
  entidade_telefone = itemEntidades?.telefone ?: "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}

pAno = parametros.pAno.valor
pTipoAlvara = parametros.pTipoAlvara.selecionados
pCNAE = parametros.pCNAE.selecionados
pDataInicial = parametros.pDataInicial.valor.format("yyyy-MM-dd")
pDataFinal = parametros.pDataFinal.valor.format("yyyy-MM-dd")
pContribuinte = parametros.pContribuinte.selecionados

criterioDocumento = "cancelado = false"

if(pAno){
  criterioDocumento += " and anoDocumento = $pAno"
}

if(pTipoAlvara){
  criterioDocumento += " and natureza in ('${pTipoAlvara.join("', '")}')"
}



if(pDataInicial){
  criterioDocumento += " and dtEmissao >= $pDataInicial"
}

if(pDataFinal){
  criterioDocumento += " and dtEmissao <= $pDataFinal"
}

if(pContribuinte){
  criterioDocumento += " and idContribuinte in (${pContribuinte.join(', ')})"
}

idEconomico = 0
mapDocumentos = [:]
dadosDocumentos = fonteDocumentos.busca(criterio: criterioDocumento, campos: "id, nroDocumento, natureza, anoDocumento, dtEmissao, dtValidade, idEconomico, idContribuinte, idReferente, descricao, cancelado")
percorrer(dadosDocumentos){ itemDocumentos ->

  if(pCNAE){
    listIds = fonteAtividades.busca(criterio: "principal = 'SIM' and idEconomico = ${itemDocumentos.idEconomico} and atividade.id in (${pCNAE.join(', ')})", primeiro: true)  
    idEconomico = listIds.idEconomico
  }
  
  if (!pCNAE || idEconomico > 0){
    cnae = ''
    contribuinte = ''
    documentoContribuinte = ''
    idEconomico = itemDocumentos.idEconomico
    enderecoEconomico = ''
    
    criterioAtividade = "principal = 'SIM' and idEconomico = $idEconomico"
    criterioEconomico = "id = $idEconomico"
    
    dadosAtividades = fonteAtividades.busca(criterio: criterioAtividade, campos: "idEconomico, atividade(codigoCnae, descricao)").each{ itemAtividades ->
      cnae = itemAtividades.atividade.codigoCnae + ' - ' + itemAtividades.atividade.descricao
      idAtividade = itemAtividades.atividade.id
    }
    
    dadosEconomicos = fonteEconomicos.busca(criterio: criterioEconomico).each{ itemEconomicos ->
      contribuinte = itemEconomicos.contribuinte.nome
      documentoContribuinte = itemEconomicos.contribuinte.cpfCnpj
      enderecoEconomico = itemEconomicos.enderecoFormatado
      imprimir itemEconomicos
    }
    
    if(itemDocumentos.natureza.descricao == 'Alvará'){
      tipoAlvara = 'Alvará de localização'
    }else{
      tipoAlvara = itemDocumentos.natureza.descricao
    }
    vencidos = parametros.vencidos?.selecionado?.valor?:"";
    se(vencidos == "SIM" && itemDocumentos.dtValidade >= Datas.hoje()){continuar()}
    se(vencidos == "NAO" && itemDocumentos.dtValidade < Datas.hoje()){continuar()}
    
    fonte.inserirLinha(
      cnae: cnae,
      tipoAlvara: tipoAlvara,
      codigoAlvara: itemDocumentos.nroDocumento + '/' + itemDocumentos.anoDocumento,    
      contribuinte: contribuinte,
      documento: documentoContribuinte,
      enderecoEconomico: enderecoEconomico,
      dataEmissao: itemDocumentos.dtEmissao.format("dd/MM/yyyy"),
      dataValidade: itemDocumentos.dtValidade.format("dd/MM/yyyy"),
      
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
}

retornar fonte;