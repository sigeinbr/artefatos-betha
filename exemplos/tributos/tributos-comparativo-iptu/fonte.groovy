utilitarios = importar "utilitarios_v2"

esquema = [
  imovel : Esquema.inteiro,
  contribuinteNome : Esquema.caracter,
  contribuinteCodigo : Esquema.inteiro,
  creditoTributario : Esquema.caracter,
  anoAnterior : Esquema.inteiro,
  valorAnterior : Esquema.numero,
  anoAtual : Esquema.inteiro,  
  valorAtual : Esquema.numero,
  isento : Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema);

// Parâmetros do Relatório
creditoIPTU		= parametros?.credito?.selecionado?.valor
anoAnterior 	= parametros?.anoCalculoAnterior?.valor
anoAtual		= parametros?.anoCalculoAtual?.valor
ordem			= parametros?.ordem?.selecionado.valor
simulado		= parametros?.simulado?.selecionado.valor


// Fontes utilizadas no relatório
fonteImoveis 	 = Dados.tributos.v2.imoveis
fonteLancamentos = Dados.tributos.v2.lancamentos
fonteDebitos 	 = Dados.tributos.v2.debitos
fonteSimulados 	 = Dados.tributos.v2.debitos.simulados
fonteCreditosTributarios = Dados.tributos.v2.creditosTributarios

// Filtros fonte de imóveis
criterioImoveis = "situacao = 'ATIVADO'"//and tipoImovel = 'URBANO'

se(parametros?.imovelInicial?.valor && parametros?.imovelFinal?.valor){  
  imovelInicial	= parametros?.imovelInicial?.valor
  imovelFinal 	= parametros?.imovelFinal?.valor
  criterioImoveis += " and codigo >= $imovelInicial and codigo <= $imovelFinal"  
}

criterioImoveis +=  " and idImovelPrincipal is null"

// Busca a abreviatura do crédito tributário
filtroCreditosTributarios = "id = $creditoIPTU"
dadosCreditosTributarios = fonteCreditosTributarios.busca(criterio: filtroCreditosTributarios, primeiro: true)
creditoTributario = dadosCreditosTributarios.abreviatura


// Função para retornar o valor lançado por imóvel/ano
getValorLancado = {imovel, ano ->
  filtroLancamentos = "ano = $ano and simulado = 'NAO' and imovel.id = $imovel and complementar = 'NAO' and idCreditoTributario = $creditoIPTU"
 // dadosLancamentos = fonteLancamentos.busca(criterio: filtroLancamentos, ordenacao:"lancamentoEnglobado asc", primeiro: true)
  dadosLancamentos = fonteLancamentos.busca(criterio: filtroLancamentos, ordenacao:"dhLancamento desc", primeiro: true)
  imprimir dadosLancamentos
  if(dadosLancamentos.size() > 0){
    filtroReceitas = "idLancamento = $dadosLancamentos.id and unica = 'NAO'"
    dadosReceitas = fonteDebitos.busca(criterio: filtroReceitas)
    return dadosReceitas.sum{it?.vlLancado} ?: 0.00
  }else{
    return 0.00
  }
}

// Função para retornar o valor do último cálculo simulado
getValorLancadoSimulado = { imovel, ano ->
  filtroSimulados = "idImovel = $imovel and ano = $ano and debito.tipoCadastro = 'IMOVEIS' and unica = 'NAO' and idCredito = $creditoIPTU"
  dadosSimulados = fonteSimulados.busca(criterio: filtroSimulados, ordenacao: "dhLancamento desc", primeiro: true)
  if(dadosSimulados.size() > 0){
    filtroSimulados += " and idLancamento = $dadosSimulados.idLancamento"
    dadosSimulados = fonteSimulados.busca(criterio: filtroSimulados)
    return dadosSimulados.sum{it?.vlLancado} ?: 0.00  
  }else{
    return 0.00
  }
}


// Ordenação do relatório
opcaoOrdenacao = [
  "C" : "responsavel.nome asc",
  "I" : "codigo asc"
]

dadosImoveis = fonteImoveis.busca(criterio: criterioImoveis, ordenacao : opcaoOrdenacao["$ordem"])
linha = []
dadosImoveis.each{ itemImoveis ->  
  isento = utilitarios.camposAdicionaisImovel(itemImoveis.id)["Imune/Isento IPTU."]?.opcoes ?: "Não"
  linha = [
    imovel : itemImoveis.codigo,
    contribuinteNome : itemImoveis.responsavel.nome.capitaliza,
    contribuinteCodigo : itemImoveis.responsavel.codigo,
    creditoTributario : creditoTributario,
    anoAnterior : anoAnterior,
    valorAnterior : getValorLancado(itemImoveis.id, anoAnterior),
    anoAtual : anoAtual,  
    valorAtual : simulado.equals("N") ? getValorLancado(itemImoveis.id, anoAtual) : getValorLancadoSimulado(itemImoveis.id, anoAtual),
    isento : isento.equals("Não") ? "" : "Isento/Imune"
  ]
  imprimir linha
  fonte.inserirLinha(linha)  
}

retornar fonte