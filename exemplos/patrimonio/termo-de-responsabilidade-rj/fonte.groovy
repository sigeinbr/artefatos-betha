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
  
  placa: Esquema.caracter,  
  descricao: Esquema.caracter,  
  aquisicao: Esquema.caracter,  
  valorLiquido: Esquema.numero,  
  organograma: Esquema.caracter,  
  grupo: Esquema.caracter,  
  responsavel: Esquema.caracter,  
  localizacaoFisica: Esquema.caracter,  
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteEntidades = Dados.patrimonio.v1.entidades;
fonteBens = Dados.patrimonio.v1.bens;

//Parametros
pEntidade = parametros.pEntidade.selecionado.valor
pDataInicial = parametros.pDataInicial?.valor?.format("yyyy-MM-dd")
pDataFinal = parametros.pDataFinal?.valor?.format("yyyy-MM-dd")
pPlaca = parametros.pPlaca.selecionados.valor
pResponsavel = parametros.pResponsavel.selecionados.valor
pConfiguracaoOrganograma = parametros.pConfiguracaoOrganograma.selecionado?.valor?:null
pOrganograma = parametros.pOrganograma.selecionados.valor
pLocalizacaoFisica = parametros.pLocalizacaoFisica.selecionados.valor
pOrdenar = parametros.pOrdenar.selecionado?.valor?:null
pTotalizar = parametros.pTotalizar.selecionado.valor
pSepararGrupos = parametros.pSepararGrupos.selecionado?.valor?:null
pPlacaInicial = parametros.pPlacaInicial.valor
pPlacaFinal = parametros.pPlacaFinal.valor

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

criterioBens = "entidade.id = $pEntidade and situacaoBem not in ('EM_EDICAO', 'AGUARDANDO_TOMBAMENTO', 'BAIXADO')"

if(pDataInicial){
  criterioBens += " and dataAquisicao >= $pDataInicial"
}

if(pDataFinal){
  criterioBens += " and dataAquisicao <= $pDataFinal"
}

if(pPlaca){
  if(pPlacaInicial || pPlacaFinal){
    if(pPlacaInicial && pPlacaInicial){
      criterioBens += " and (numeroPlaca in ('${pPlaca.join("', '")}')) or (numeroPlacaNumerico >= $pPlacaInicial and numeroPlacaNumerico <= $pPlacaFinal)"
    }else if(pPlacaInicial){
      criterioBens += " and (numeroPlaca in ('${pPlaca.join("', '")}')) or (numeroPlacaNumerico >= $pPlacaInicial)"
    }else{
      criterioBens += " and (numeroPlaca in ('${pPlaca.join("', '")}')) or (numeroPlacaNumerico <= $pPlacaFinal)"
    }
  }else{
   criterioBens += " and numeroPlaca in ('${pPlaca.join("', '")}')"
  }
}else{
  
  if(pPlacaInicial){
    criterioBens += " and numeroPlacaNumerico >= $pPlacaInicial"
  }
  
  if(pPlacaFinal){
    criterioBens += " and numeroPlacaNumerico <= $pPlacaFinal"
  }
}



if(pResponsavel){
  criterioBens += " and responsavel.id in (${pResponsavel.join(', ')})"
}

if(pOrganograma){
  criterioBens += " and organograma.id in (${pOrganograma.join(', ')})"
}

if(pLocalizacaoFisica){
  criterioBens += " and localizacaoFisica.id in (${pLocalizacaoFisica.join(', ')})"
}

mapBens = [:]

dadosBens = fonteBens.busca(criterio: criterioBens, campos: "id, descricao, dataAquisicao, numeroPlaca, bemValores(vlLiquidoContabil), grupoBem(descricao), responsavel(id, pessoa(nome)), organograma(id, numero, descricao), localizacaoFisica(id, descricao)").each{ itemBens ->  
  
  chave = itemBens.id
  
  mapBens[chave] = [
    placa: itemBens.numeroPlaca,
    descricao: itemBens.descricao,
    aquisicaoSort: itemBens.dataAquisicao,
    aquisicao: itemBens.dataAquisicao.format("dd/MM/yyyy"),
    valorLiquido: itemBens.bemValores.vlLiquidoContabil,
    organogramaId: itemBens.organograma.id,
    organograma: itemBens.organograma.numero + ' - ' + itemBens.organograma.descricao,
    grupo: itemBens.grupoBem.descricao,
    responsavelId: itemBens.responsavel.id,
    responsavel: itemBens.responsavel.pessoa.nome,
    localizacaoFisicaId: itemBens.localizacaoFisica.id,
    localizacaoFisica: itemBens.localizacaoFisica.descricao ?: "Não informado",
    
    entidade_cnpj: entidade_cnpj,
    entidade_endereco: entidade_endereco,
    entidade_numero: entidade_numero,
    entidade_bairro: entidade_bairro,
    entidade_nomeMunicipio: entidade_nomeMunicipio,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_cep: entidade_cep,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
  ]
}

if(pSepararGrupos.equals("S")){
  
  if(!pOrdenar){
    mapBens = mapBens.sort{a, b -> a.value.get("organogramaId") <=> b.value.get("organogramaId") ?: a.value.get("responsavelId") <=> b.value.get("responsavelId") ?: a.value.get("localizacaoFisicaId") <=> b.value.get("localizacaoFisicaId") ?: a.value.get("grupo") <=> b.value.get("grupo")}
  }else if(pOrdenar.equals("dataAquisicao")){
    mapBens = mapBens.sort{a, b -> a.value.get("organogramaId") <=> b.value.get("organogramaId") ?: a.value.get("responsavelId") <=> b.value.get("responsavelId") ?: a.value.get("localizacaoFisicaId") <=> b.value.get("localizacaoFisicaId") ?: a.value.get("grupo") <=> b.value.get("grupo") ?: a.value.get("aquisicaoSort") <=> b.value.get("aquisicaoSort")}
  }else{
    mapBens = mapBens.sort{a, b -> a.value.get("organogramaId") <=> b.value.get("organogramaId") ?: a.value.get("responsavelId") <=> b.value.get("responsavelId") ?: a.value.get("localizacaoFisicaId") <=> b.value.get("localizacaoFisicaId") ?: a.value.get("grupo") <=> b.value.get("grupo") ?: a.value.get("placa") <=> b.value.get("placa")}
  }
  
}else{
  
  if(!pOrdenar){
    mapBens = mapBens.sort{a, b -> a.value.get("organogramaId") <=> b.value.get("organogramaId") ?: a.value.get("responsavelId") <=> b.value.get("responsavelId") ?: a.value.get("localizacaoFisicaId") <=> b.value.get("localizacaoFisicaId")}
  }else if(pOrdenar.equals("dataAquisicao")){
    mapBens = mapBens.sort{a, b -> a.value.get("organogramaId") <=> b.value.get("organogramaId") ?: a.value.get("responsavelId") <=> b.value.get("responsavelId") ?: a.value.get("localizacaoFisicaId") <=> b.value.get("localizacaoFisicaId") ?: a.value.get("aquisicaoSort") <=> b.value.get("aquisicaoSort")}
  }else{
    mapBens = mapBens.sort{a, b -> a.value.get("organogramaId") <=> b.value.get("organogramaId") ?: a.value.get("responsavelId") <=> b.value.get("responsavelId") ?: a.value.get("localizacaoFisicaId") <=> b.value.get("localizacaoFisicaId") ?: a.value.get("placa") <=> b.value.get("placa")}
  }
  
}

//Funções reservadas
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

mapBens.each{ chave, valor ->
  fonte.inserirLinha(valor)
}

retornar fonte