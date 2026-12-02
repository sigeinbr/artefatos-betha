utilitarios = importar "utilitarios_v2"

esquema = [
  contribuinte : Esquema.inteiro,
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
creditoTrib		= parametros?.credito?.selecionado?.valor
anoAnterior 	= parametros?.anoCalculoAnterior?.valor
anoAtual		= parametros?.anoCalculoAtual?.valor
simulado		= parametros?.simulado?.selecionado.valor


// Fontes utilizadas no relatório
fonteContribuintes 	 = Dados.tributos.v2.contribuintes
fonteLancamentos = Dados.tributos.v2.lancamentos
fonteDebitos 	 = Dados.tributos.v2.debitos
fonteSimulados 	 = Dados.tributos.v2.debitos.simulados
fonteCreditosTributarios = Dados.tributos.v2.creditosTributarios


// Busca a abreviatura do crédito tributário
filtroCreditosTributarios = "id = $creditoTrib"
dadosCreditosTributarios = fonteCreditosTributarios.busca(criterio: filtroCreditosTributarios, primeiro: true)
creditoTributario = dadosCreditosTributarios.abreviatura


// Função para retornar o valor lançado por imóvel/ano
getValorLancado = {contribuinte, ano ->
  filtroLancamentos = "ano = $ano and simulado = 'NAO' and contribuinte.id = $contribuinte and complementar = 'NAO' and idCreditoTributario = $creditoTrib and situacao != 'CANCELADO'"
  dadosLancamentos = fonteLancamentos.busca(criterio: filtroLancamentos, ordenacao:"dhLancamento desc").collect{it.id}
  //imprimir dadosLancamentos
  if(dadosLancamentos.size() > 0){
    filtroReceitas = "idLancamento in (${dadosLancamentos.join(",")}) and unica = 'NAO' and situacao != 'CANCELADA'"
    dadosReceitas = fonteDebitos.busca(criterio: filtroReceitas)
    return dadosReceitas.sum{it?.vlLancado} ?: 0.00
  }else{
    return 0.00
  }
}

// Função para retornar o valor do último cálculo simulado
getValorLancadoSimulado = { contribuinte, ano ->
  filtroSimulados = "idContribuinte = $contribuinte and ano = $ano and unica = 'NAO' and idCredito = $creditoTrib and situacao != 'CANCELADA'"
  dadosSimulados = fonteSimulados.busca(criterio: filtroSimulados, ordenacao: "dhLancamento desc").collect{it.id}
  if(dadosSimulados.size() > 0){
    filtroSimulados += " and idLancamento in (${dadosSimulados.join(",")})"
    dadosSimulados = fonteSimulados.busca(criterio: filtroSimulados)
    return dadosSimulados.sum{it?.vlLancado} ?: 0.00  
  }else{
    return 0.00
  }
}

// Filtros fonte de imóveis

se(parametros?.contribuinteInicial?.valor && parametros?.contribuinteFinal?.valor){  
  contribuinteInicial	= parametros?.contribuinteInicial?.valor
  contribuinteFinal 	= parametros?.contribuinteFinal?.valor
  lista = (contribuinteInicial..contribuinteFinal)
  percorrer(lista.collate(50)){k->    
    dadosContribuintes = fonteContribuintes.busca(criterio:  "codigo in ('${k.join("','")}')" , ordenacao: "codigo asc")
    linha = []
    dadosContribuintes.each{ itemContribuintes ->  
      linha = [
        contribuinteCodigo : itemContribuintes.codigo,
        contribuinteNome : itemContribuintes.nome,
        creditoTributario : creditoTributario,
        anoAnterior : anoAnterior,
        valorAnterior : getValorLancado(itemContribuintes.id, anoAnterior),
        anoAtual : anoAtual,  
        valorAtual : simulado.equals("N") ? getValorLancado(itemContribuintes.id, anoAtual) : getValorLancadoSimulado(itemContribuintes.id, anoAtual)
      ];
      se(linha.valorAnterior > 0 || linha.valorAtual > 0){
        imprimir linha
        fonte.inserirLinha(linha)  
      }
    }
  }
}senao{      
  dadosContribuintes = fonteContribuintes.busca(ordenacao: "codigo asc")
  linha = []
  dadosContribuintes.each{itemContribuintes ->  
    linha = [
      contribuinteCodigo : itemContribuintes.codigo,
      contribuinteNome : itemContribuintes.nome,
      creditoTributario : creditoTributario,
      anoAnterior : anoAnterior,
      valorAnterior : getValorLancado(itemContribuintes.id, anoAnterior),
      anoAtual : anoAtual,  
      valorAtual : simulado.equals("N") ? getValorLancado(itemContribuintes.id, anoAtual) : getValorLancadoSimulado(itemContribuintes.id, anoAtual)
    ];
    se(linha.valorAnterior > 0 || linha.valorAtual > 0){
      imprimir linha
      fonte.inserirLinha(linha)  
    }
  }
}

retornar fonte