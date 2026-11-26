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
  
  dadosGrafico: Esquema.objeto([
    estadoConservacao: Esquema.caracter,  
    qtd: Esquema.numero,
    qtdString: Esquema.caracter,
    valorMonetario: Esquema.numero,
    valorMonetarioString: Esquema.caracter,
    percentual: Esquema.numero,
    percentualString: Esquema.caracter,
    tipoGrafico: Esquema.caracter,
  ]),
  
  placaBem: Esquema.caracter,
  descricaoBem: Esquema.caracter,
  dataAquisicaoBem: Esquema.caracter,
  situacaoBem: Esquema.caracter,
  organogramaBem: Esquema.caracter,
  estadoConservacao: Esquema.caracter,
  localizacaoFisica: Esquema.caracter,
  valorLiquidoContabil: Esquema.numero, 
  valorMonetarioTotal: Esquema.numero,
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteEntidades = Dados.patrimonio.v1.entidades;
fonteBens = Dados.patrimonio.v1.bens;
fonteConservacao = Dados.patrimonio.v1.bens.conservacao;

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "nome, endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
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

pGrupoBem = parametros.pGrupoBem.selecionados?.valor
pLocalizacaoFisica = parametros.pLocalizacaoFisica.selecionados?.valor
pOrganograma = parametros.pOrganograma.selecionados?.valor

pDataConservacaoFinal = parametros.pDataConservacaoFinal?.valor?.format("yyyy-MM-dd'T'23:59:59")

pEstadoConservacao = parametros.pEstadoConservacao.selecionados?.valor
pDataAquisicaoInicial = parametros.pDataAquisicaoInicial?.valor?.format("yyyy-MM-dd")
pDataAquisicaoFinal = parametros.pDataAquisicaoFinal?.valor?.format("yyyy-MM-dd")

pBensDepreciados = parametros.pBensDepreciados.selecionado.valor
pBensReavaliados = parametros.pBensReavaliados.selecionado.valor
pListarDetalhamento = parametros.pListarDetalhamento.selecionado.valor
pTipoGrafico = parametros.pTipoGrafico.selecionado.valor

//criterioBens = "id > 0 and numeroPlaca = '123243324817'"
criterioBens = "id > 0"

if(pGrupoBem){
  criterioBens += " and grupoBem.id in (${pGrupoBem.join(', ')})"
}

if(pLocalizacaoFisica){
  criterioBens += " and localizacaoFisica.id in (${pLocalizacaoFisica.join(', ')})"
}

if(pOrganograma){
  criterioBens += " and organograma.id in (${pOrganograma.join(', ')})"
}

if(pEstadoConservacao){
  criterioBens += " and estadoConservacao.id in (${pEstadoConservacao.join(', ')})"
}

if(pDataAquisicaoInicial){
  criterioBens += " and dataAquisicao >= $pDataAquisicaoInicial"
}

if(pDataAquisicaoFinal){
  criterioBens += " and dataAquisicao <= $pDataAquisicaoFinal"
}

if(pBensDepreciados.equals("APENAS_TOTAL_DEPRECIADO")){
  criterioBens += " and valorDepreciavel = 0"
}

if(pBensDepreciados.equals("EXCLUIR_TOTAL_DEPRECIADO")){
  criterioBens += " and valorDepreciavel != 0"
}

if(pBensReavaliados.equals("APENAS_REAVALIADOS")){
  criterioBens += " and dataUltimaReavaliacao is not null"
}

if(pBensReavaliados.equals("EXCLUIR_REAVALIADOS")){
  criterioBens += " and dataUltimaReavaliacao is null"
}


mapEstadoConservacaoAnterior = [:]
mapEstadoConservacao = [:]
mapBens = [:]

dadosBens = fonteBens.busca(criterio: criterioBens, campos: "id, estadoConservacao(descricao, percentual), numeroPlaca, descricao, dataAquisicao, situacaoBem, organograma(numero, descricao), grupoBem(descricao), localizacaoFisica(descricao), bemValores(saldoDepreciar, dtUltimaReavaliacao, vlLiquidoContabil)").collect{it}

if(pDataConservacaoFinal){
  dadosBens.id.collate(200).each{ idsBens ->
    
    criterioConservacao = "bem.id in (${idsBens.join(', ')}) and dhHistorico <= $pDataConservacaoFinal"
    
    mapEstadoConservacaoAnterior += fonteConservacao.busca(criterio: criterioConservacao, campos: "estadoConservacao(descricao, percentual), bem(id)",ordenacao: "percentual asc, dhHistorico desc").collectEntries{
      [(it.bem.id): it.estadoConservacao.descricao]
    }  
  }
}

dadosBens.each{ itemBens ->
  
  chave = itemBens.id
  if(pDataConservacaoFinal){
    estadoConservacao = mapEstadoConservacaoAnterior[chave] ?: itemBens.estadoConservacao.descricao
  }else{
    estadoConservacao = itemBens.estadoConservacao.descricao
  }
  
  mapBens[chave] = [
    placaBem: itemBens.numeroPlaca,
    descricaoBem: itemBens.descricao,
    dataAquisicaoBem: itemBens.dataAquisicao.format("dd/MM/yyyy"),
    situacaoBem: getSituacao(itemBens.situacaoBem),
    organogramaBem: itemBens.organograma.descricao,
    estadoConservacao: estadoConservacao,
    localizacaoFisica: itemBens.localizacaoFisica.descricao ?: "Não informada",
    valorLiquidoContabil: itemBens.bemValores.vlLiquidoContabil,  
    percentualConservacao: itemBens.estadoConservacao.percentual,
    
    dadosGrafico: [],
    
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

totalItens = mapBens.size()
def valorMonetarioTotal = mapBens.values().sum { it.valorLiquidoContabil ?: 0.00 }
agrupado = mapBens.values().groupBy { it.estadoConservacao }

mapEstadoConservacao = agrupado.collectEntries { estado, lista ->
  def qtd = lista.size()
  def percentualConservacao = lista.percentualConservacao[0]
  def percentual = (qtd * 100.0 / totalItens).setScale(2, BigDecimal.ROUND_HALF_UP)
  def valorMonetario = lista.sum { it.valorLiquidoContabil ?: 0.00 }
  [
    (estado): [
      estadoConservacao: estado,
      percentualConservacao: percentualConservacao,
      qtd: qtd,
      qtdString: qtd.toString() + ' (R$ ' +valorMonetario.setScale(2, BigDecimal.ROUND_HALF_UP).toString().replace('.', ',') + ')',
      percentual: percentual,
      valorMonetario: valorMonetario,
      percentualString: '${percentual}% (R$ ' +valorMonetario.setScale(2, BigDecimal.ROUND_HALF_UP).toString().replace('.', ',') + ')',
      tipoGrafico: pTipoGrafico,
    ]
  ]
}
mapEstadoConservacao = mapEstadoConservacao.sort { a, b -> b.value.percentualConservacao <=> a.value.percentualConservacao }


//imprimir mapEstadoConservacao.values()

mapBens = mapBens.sort{a,b -> a.value.get("estadoConservacao") <=> b.value.get("estadoConservacao") ?: a.value.get("localizacaoFisica") <=> b.value.get("localizacaoFisica") ?: a.value.get("placaBem") <=> b.value.get("placaBem")}

mapBens.each{ chave, valor ->
  valor.dadosGrafico = mapEstadoConservacao.values()
   valor.valorMonetarioTotal = valorMonetarioTotal
  imprimir 'valor: ' + valor.dadosGrafico
  fonte.inserirLinha(valor) 
}

//FUNÇÕES RESERVADAS
def getSituacao(sit){
  
  switch(sit){
    case 'AGUARDANDO_TOMBAMENTO': situacao = 'Aguardando tombamento';break;
    case 'BAIXADO': situacao = 'Baixado';break;
    case 'CEDIDO_EMPRESTADO': situacao = 'Cedido/Emprestado';break;
    case 'EM_DESUSO': situacao = 'Em desuso';break;
    case 'EM_EDICAO': situacao = 'Em edição';break;
    case 'EM_MANUTENCAO': situacao = 'Em manutenção';break;
    case 'EM_USO': situacao = 'Em uso';break;
    default: situacao = '';break;
  }
  
  return situacao  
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