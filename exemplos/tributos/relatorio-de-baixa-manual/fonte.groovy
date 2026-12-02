esquema = [
  id: Esquema.caracter,
  nomeContribuinte: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  dataPagamento: Esquema.caracter,
  dataCredito: Esquema.caracter,
  vlrPago: Esquema.numero,
  processo:  Esquema.caracter,
  situacao: Esquema.caracter,
  situacaoTipo: Esquema.caracter,
  creditoTributario: Esquema.caracter,
  dataVencimento: Esquema.caracter,
  parcela: Esquema.caracter,
  vlrDevido: Esquema.numero,
  vlrDiferenca: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)
fontePagamentos = Dados.tributos.v2.pagamentos;
fonteInformacoesBaixa = Dados.tributos.v2.informacoesBaixa;

pDataInicial = parametros.pDataInicial.valor
pDataFinal = parametros.pDataFinal.valor
pContribuinte = parametros.pContribuinte.selecionados
pCredito = parametros.pCredito.selecionados
pSituacao = parametros?.pSituacao?.selecionado?.valor
pProcesso = parametros.pProcesso.selecionados
pFiltrarPor = parametros.pFiltrarPor.selecionado.valor

filtroPagamentos = "tipoBaixa = 'MANUAL'"


if(pFiltrarPor == 'dataPagamento'){
  imprimir "34"
  filtroPagamentos += " and (dataPagamento >= ${pDataInicial.format('yyyy-MM-dd')} and dataPagamento <= ${pDataFinal.format('yyyy-MM-dd')})"
} else {
   filtroPagamentos += " and (dhOperacao >= ${pDataInicial.format('yyyy-MM-dd')} and dhOperacao <= ${pDataFinal.format('yyyy-MM-dd')})"
}

if (pContribuinte) {
  filtroPagamentos += " and idContribuinte in (${pContribuinte.join(', ')})"
}
if (pProcesso) {
  filtroPagamentos += " and numeroProcessoAdm in ('${pProcesso.join("', '")}')"
}
if (pCredito) {
  filtroPagamentos += " and (debito.idCredito in (${pCredito.join(', ')}))"
} else {
  if(!pCredito.isEmpty()){
	filtroPagamentos += " and divida.creditoTributario.id in (${pCredito.join(', ')})"
  }
}
imprimir "48"
mapaBaixas = [:]

//imprimir "filtroPagamentos: " + filtroPagamentos
dadosPagamentos = fontePagamentos.busca(criterio: filtroPagamentos).each{ itemPagamentos ->
  imprimir "53"
  imprimir itemPagamentos
  
  if(itemPagamentos.tipoLancamento.valor == "DEBITO"){
    
    dataVencimento = itemPagamentos.debito.dtVencimento
    creditoTributario = itemPagamentos.debito.descricaoCredito
    parcela = itemPagamentos.debito.nroParcela
    
  }else if(itemPagamentos.tipoLancamento.valor == "DIVIDA_ATIVA"){
    
    dataVencimento = itemPagamentos.divida.dataVencimento
    creditoTributario = itemPagamentos.divida.creditoTributario.descricao
    parcela = itemPagamentos.divida.parcela
    
  }else if(itemPagamentos.tipoLancamento.valor == "PARCELAMENTO"){
    
    dataVencimento = itemPagamentos.parcela.dtVencimento
    creditoTributario = "Parcelamento"
    parcela = itemPagamentos.parcela.nroParcela
    
  }
  
  mapaBaixas[itemPagamentos.id] = [
    id: itemPagamentos.id,
    nomeContribuinte: itemPagamentos.contribuinte.nome,
    cpfCnpj: formataCpfCnpj(itemPagamentos.contribuinte.cpfCnpj),
    dataPagamento: itemPagamentos.dataPagamento.format('dd/MM/yyyy'),
    dataCredito: itemPagamentos.dataCredito.format('dd/MM/yyyy'),
    vlrPago: itemPagamentos.valorPago,
    processo:  itemPagamentos.numeroProcessoAdm,
    situacao: "",
    situacaoTipo: "HOMOLOGADO",
    creditoTributario: creditoTributario,
    dataVencimento: dataVencimento.format('dd/MM/yyyy'),
    parcela: parcela,
    vlrDevido: itemPagamentos.valorParcela + itemPagamentos.valorDevidoJuros + itemPagamentos.valorDevidoMulta + itemPagamentos.valorDevidoCorrecao,
    vlrDiferenca: itemPagamentos.valorDiferenca,
  ]
  
}
imprimir "94"
criterioBaixas = "" 
if (pSituacao == 'HOMOLOGADO') {
  criterioBaixas = "dataHomologacao is not null and " 
  
}else if (pSituacao == 'ESTORNADO') {
  criterioBaixas =  "dataEstorno is not null and " 
}

mapaBaixas.keySet().collate(100).each{ listId -> 
  imprimir "104"
  criterioBaixasAux = criterioBaixas
  criterioBaixasAux += "idPagamentos in (${listId.join(', ')})"

  fonteInformacoesBaixa.busca(criterio: criterioBaixasAux).each{ itemInformacoesBaixa ->
    
    idPagamentos = itemInformacoesBaixa.idPagamentos
    usuarioHomologacao = itemInformacoesBaixa.usuarioHomologacao
    usuarioEstorno = itemInformacoesBaixa.usuarioEstorno
    dataHomologacao = itemInformacoesBaixa.dataHomologacao.format('dd/MM/yyyy')
    dataEstorno = itemInformacoesBaixa.dataEstorno.format('dd/MM/yyyy')
    
    if(dataEstorno != "01/01/1800"){
      mapaBaixas[idPagamentos]["situacao"] = "Estornado por $usuarioEstorno em ${dataEstorno}"
      mapaBaixas[idPagamentos]["situacaoTipo"] = "ESTORNADO"
    }else{
      mapaBaixas[idPagamentos]["situacao"] = "Homologado por $usuarioHomologacao em ${dataHomologacao}"
    }
  }
}

if(pSituacao in ["HOMOLOGADO", "ESTORNADO"]){
  mapaBaixas = mapaBaixas.findAll{ it.value.situacaoTipo.equals(pSituacao) }
}

mapaBaixas.each{ chave, valor ->
  fonte.inserirLinha(valor)
  //imprimir valor
}

retornar fonte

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

