esquema = [
  agrupador: Esquema.caracter,
  id: Esquema.inteiro, 
  numeroRegistro: Esquema.inteiro, 
  descricao: Esquema.caracter,
  dataAquisicao:  Esquema.caracter,
  numeroPlaca: Esquema.caracter,
  situacaoBem: Esquema.caracter,
  numeroAnoEmpenho: Esquema.caracter,
  numeroAnoProcesso: Esquema.caracter,
  organogramaNumero: Esquema.caracter,
  organogramaDescricao: Esquema.caracter,
  responsavelNome: Esquema.caracter,
  grupoBemDescricao: Esquema.caracter,
  vlLiquidoContabil: Esquema.numero,
  taxaDepreciacaoAnual: Esquema.numero,
  dtInicioDepreciacao: Esquema.caracter,
  vlAquisicao: Esquema.numero,
  localizacaoFisicaDescricao: Esquema.caracter,
  situacao: Esquema.caracter,
  tipoBem: Esquema.caracter,
  numeroComprovante: Esquema.caracter,
  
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
fonteHistoricosituacoes = Dados.patrimonio.v1.bens.historicosituacoes;
fonteBens = Dados.patrimonio.v1.bens;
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


entidade = parametros.entidade.selecionado
dataInicial = parametros.Data_inicial?.valor
dataFinal = parametros.Data_final?.valor

Data_inicial = dataInicial?.format("yyyy-MM-dd")
Data_final = dataFinal?.format("yyyy-MM-dd")

dataInicialFormat = dataInicial?.format("yyyy-MM-dd'T'00:00:00")
dataFinalFormat = dataFinal?.format("yyyy-MM-dd'T'23:59:59")

numeroPlaca = parametros.numeroPlaca?.selecionados?.valor?:nulo
grupoBem = parametros.grupoBem.selecionados
especiesBem = parametros.especiesBem.selecionados
responsavel = parametros.responsavel.selecionados
localizacaoFisica = parametros.localizacaoFisica.selecionados
descricaoBem = parametros.descricaoBem.valor
pTipoBem = parametros.p_tipoBem.selecionados
pAgrupar = parametros.p_agrupar.selecionado?.valor

fornecedor = parametros.fornecedor.selecionado
tipoAquisicao = parametros.tipoAquisicao.selecionado
numeroComprovante = parametros.numeroComprovante.selecionados
emp_ano = parametros.emp_ano.valor
numeroAnoProcesso = parametros.numeroAnoProcesso.valor
pSituacao = parametros?.situacao?.selecionado?.toString()
pBaixado = parametros.pBaixado.selecionado.valor

filtroBens = "entidade.id = $entidade and situacaoBem not in ('AGUARDANDO_TOMBAMENTO', 'EM_EDICAO')"
filtroHistorico = ''

if(pTipoBem){
  filtroBens += " and tipoBem.id in (${pTipoBem.join(', ')})"
}

if(pBaixado.equals('NAO')){
  filtroBens += " and situacaoBem not in ('BAIXADO')"
}

if(dataInicial){
  filtroBens += " and dataAquisicao >= $Data_inicial" 
}

if(dataFinal){
  filtroBens += " and dataAquisicao <= $Data_final"
  
  if(filtroHistorico.equals('')){
    filtroHistorico = "dhHistorico <= $dataFinalFormat"
  }else{
    filtroHistorico += " and dhHistorico <= $dataFinalFormat"
  }
}

if(numeroPlaca){
  filtroBens += " and numeroPlaca in ('${numeroPlaca.join("', '")}')"
}
if(grupoBem){
  filtroBens += " and grupoBem.id in (${grupoBem.join(', ')})"
}
if(responsavel){
  filtroBens += " and responsavel.id in (${responsavel.join(', ')})"
}
if(especiesBem){
  filtroBens += " and especieBem.id in (${especiesBem.join(', ')})"
}
if(localizacaoFisica){
  filtroBens += " and localizacaoFisica.id in (${localizacaoFisica.join(', ')})"
}
if(descricaoBem){
  filtroBens += " and descricao = '$descricaoBem'"
}
if(fornecedor){
  filtroBens += " and fornecedor.id = $fornecedor"
}
if(tipoAquisicao){
  filtroBens += " and tipoAquisicao.id = $tipoAquisicao"
}
if(numeroComprovante){
  filtroBens += " and numeroComprovante in ('${numeroComprovante.join("', '")}')"
}
if(emp_ano){
  filtroBens += " and numeroAnoEmpenho = '$emp_ano'"
}
if(numeroAnoProcesso){
  filtroBens += " and numeroAnoProcesso = '$numeroAnoProcesso'"
}

mapHistorico = [:]
listBaixados = [-1]
listAtivos = [-1]
registro = []

if(pBaixado.equals('SIMDATA')){
  
  dadosHistoricosituacoes = fonteHistoricosituacoes.busca(ordenacao: "dhHistorico desc", criterio: filtroHistorico, campos: "bem(id), situacao, dhHistorico").each{ itemHistorico ->
    chave = itemHistorico.bem.id
    if(!mapHistorico[chave]){
      mapHistorico[chave] = itemHistorico.$situacao
    }
  }
  
  listBaixados = mapHistorico.findAll{chave, valor -> valor.equals("BAIXADO")}.keySet().toList()
}

//imprimir filtroBens
dadosBens = fonteBens.busca(criterio: filtroBens, campos: "numeroComprovante, id, numeroRegistro, descricao, dataAquisicao, numeroPlaca, situacaoBem, numeroAnoEmpenho, grupoBem(descricao),  tipoBem(descricao), organograma(id, numero, descricao), responsavel(pessoa(nome)), bemValores(vlLiquidoContabil, taxaDepreciacaoAnual, dtInicioDepreciacao, vlAquisicao), localizacaoFisica(descricao), numeroAnoProcesso, dataHoraAlteracao").each{ itemBens ->
  
  situacaoBem = getSituacaoBem(itemBens.situacaoBem)
  estado = getSituacao(itemBens.bemValores.vlLiquidoContabil, itemBens.bemValores.vlAquisicao, situacaoBem)
 
  imprimir 'estado: ' + estado
  if(pSituacao && pSituacao != estado){
    return
  }
  
  if(pBaixado.equals('SIMDATA') && itemBens.id in listBaixados){
    return
  }
  
  registro << [
    agrupador: getAgrupador(itemBens),
    id: itemBens.id, 
    numeroRegistro: itemBens.numeroRegistro, 
    descricao: itemBens.descricao, 
    dataAquisicao: itemBens.dataAquisicao.format("dd/MM/yyyy"), 
    numeroPlaca: itemBens.numeroPlaca, 
    situacaoBem: situacaoBem,
    numeroAnoEmpenho: itemBens.numeroAnoEmpenho, 
    numeroAnoProcesso: itemBens?.numeroAnoProcesso?:null,
    organogramaNumero: itemBens.organograma.numero, 
    organogramaDescricao: itemBens.organograma.descricao, 
    responsavelNome: itemBens.responsavel.pessoa.nome,
    grupoBemDescricao: itemBens.grupoBem.descricao, 
    vlLiquidoContabil: itemBens.bemValores.vlLiquidoContabil, 
    taxaDepreciacaoAnual: itemBens?.bemValores?.taxaDepreciacaoAnual?: null, 
    dtInicioDepreciacao:  itemBens.bemValores.dtInicioDepreciacao.format("dd/MM/yyyy"), 
    vlAquisicao:  itemBens.bemValores.vlAquisicao, 
    localizacaoFisicaDescricao:  itemBens?.localizacaoFisica?.descricao?: null, 
    situacao: estado,
    numeroComprovante: itemBens.numeroComprovante?:"Não informado",
    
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
}

registro = registro.sort{it.agrupador}

registro.each{item ->
  //imprimir item.numeroPlaca
  fonte.inserirLinha(item)
}

//Funções auxiliares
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

def getSituacao(vLiquido, vAquisicao, situacaoBem){
  
  if(vLiquido <= 0 || situacaoBem.equals("Baixado")){
    return "Desincorporado"
  }else if(vLiquido < vAquisicao){
    return "Desincorporação Parcial"
  }else if(vLiquido > vAquisicao){
    return "Incorporado"
  }else{
    return ""
  }
}

def getSituacaoBem(situacao){
  
  switch(situacao){
    case 'AGUARDANDO_TOMBAMENTO': sit = 'Aguardando Tombamento';break;
    case 'BAIXADO': sit = 'Baixado';break;
    case 'CEDIDO_EMPRESTADO': sit = 'Cedido/Emprestado';break;
    case 'EM_DESUSO': sit = 'Em Desuso';break;
    case 'EM_EDICAO': sit = 'Em Edição';break;
    case 'EM_MANUTENCAO': sit = 'Em Manutenção';break;
    case 'EM_USO': sit = 'Em Uso';break;
    default: sit = '';break;
  }
  
    return sit
}

def getAgrupador(obj){
  agrupador = ""
  
  if(pAgrupar){
    if(pAgrupar.equals("LOCALIZACAO_FISICA")){
      agrupador = obj.localizacaoFisica.descricao ?: 'Sem localização definida'
    }else if(pAgrupar.equals("RESPONSAVEL")){
      agrupador = obj.responsavel.pessoa.nome
    }
  }
  retornar agrupador
}


retornar fonte