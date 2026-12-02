esquema = [
  bairro: Esquema.caracter,
  parcelasNaoVencidas: Esquema.caracter,
  parcelasVencidas: Esquema.caracter,
  parcelasUnicasPagas: Esquema.caracter,
  parcelasUnicasEmitidas: Esquema.caracter,
  parcelasPagas: Esquema.caracter,
  parcelasPagasVencidas: Esquema.caracter,
  parcelasEmitidas: Esquema.caracter,
  quantidadeInadimplentes: Esquema.caracter,
  ano: Esquema.caracter,
  credito: Esquema.caracter,
  dataCorte: Esquema.caracter,
  valorPagamento: Esquema.numero,
  lancamentoInadimplente: Esquema.numero,
  valorLancado: Esquema.numero,
  contagemReferentes: Esquema.caracter,
  referentesInadimplentes: Esquema.caracter,
  contagemPagantesUnica: Esquema.caracter,
  contagemPagantesParcelada: Esquema.caracter,
  referentesVencer: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

p_bairros = parametros.bairros?.selecionados?.valor?:nulo;
palavraChave = parametros.palavraChave?.valor?:nulo;

criterioBairro = nulo

se(p_bairros!=nulo){
  criterioBairro = "id in (${p_bairros.join(",")})"
}

se(palavraChave!=nulo){
  criterioBairro = "nome like '$palavraChave'"
}

se(palavraChave!=nulo && p_bairros!=nulo){
  criterioBairro = "id in (${p_bairros.join(",")}) and nome like '$palavraChave'"
}


creditoNome = Dados.tributos.v2.creditosTributarios.busca(criterio: "id = $parametros.credito.selecionado.valor",primeiro:true).descricao?:"";
data_corte = parametros.dataCorte.valor.formatar("dd/MM/yyyy")

dadosBairros = Dados.tributos.v2.bairros.busca(criterio: criterioBairro , ordenacao: "nome asc")

percorrer (dadosBairros) { bb ->
  
  parcelasVencidas = 0
  parcelasNaoVencidas = 0
  parcelasUnicasPagas = 0
  parcelasUnicasEmitidas = 0
  parcelasPagas = 0
  parcelasPagasVencidas = 0
  parcelasEmitidas = 0
  quantidadeInadimplentes = 0
  valorPagamento = 0
  valorLancado = 0
  listaReferentes = []
  pagantesUnica = []
  pagantesParcelada = []
  listaInadimplentes = []
  lancamentoInadimplente = 0
  
  dadosImoveis =  Dados.tributos.v2.imoveis.busca(criterio:"bairro.id = $bb.id",ordenacao: "id asc")
  
  percorrer (dadosImoveis) { c -> 
    verificadorInadimplente = 0
    
    debitos = Dados.tributos.v2.debitos.busca(criterio: "idImovel = $c.id and ano = $parametros.ano.valor and idCredito = $parametros.credito.selecionado.valor and situacao in ('ABERTO','PAGA','INSCRITA','ELIMINADA') and (porDiferenca is null or porDiferenca = 'NAO')",ordenacao: "situacao asc")  
    percorrer (debitos) { d ->
      
      se(d.dtVencimento < parametros.dataCorte.valor){
        parcelasVencidas +=1
      }
      se(d.dtVencimento >= parametros.dataCorte.valor){
        parcelasNaoVencidas +=1
      }
      
      listaReferentes << c.id
      
      se(d.dtVencimento < parametros.dataCorte.valor && (d.situacao.valor == "ABERTO" || d.situacao.valor == "INSCRITA")){
        verificadorInadimplente += 1
        lancamentoInadimplente += d.vlLancado
      }
      
      se(d.unica.valor == "SIM"){
        parcelasUnicasEmitidas += 1
      }
      se(d.unica.valor == "SIM"&& d.situacao.valor != "ELIMINADA"){
        valorLancado += d.vlLancado
      }
      se(d.unica.valor == "NAO" && d.situacao.valor != "ELIMINADA"){
        parcelasEmitidas += 1
        valorLancado += d.vlLancado
      }    
      se(d.unica.valor == "SIM" && d.situacao.valor == "PAGA" && d.dtQuitacao <= parametros.dataCorte.valor){
        parcelasUnicasPagas += 1
        se(verificadorInadimplente = 0){
          pagantesUnica << c.id
        }
      }
      se(d.unica.valor == "NAO" && d.situacao.valor != "ELIMINADA" && d.dtQuitacao <= d.dtVencimento && d.situacao.valor == "PAGA" && d.dtQuitacao <= parametros.dataCorte.valor){
        parcelasPagas += 1
        se(verificadorInadimplente = 0){
          pagantesParcelada << c.id
        }
      }
      se(d.unica.valor == "NAO" && d.situacao.valor != "ELIMINADA" && d.dtQuitacao > d.dtVencimento && d.situacao.valor == "PAGA" && d.dtQuitacao <= parametros.dataCorte.valor){
        parcelasPagasVencidas += 1
        se(verificadorInadimplente = 0){
          pagantesParcelada << c.id
        }
      }
      
      pagamentos = Dados.tributos.v2.pagamentos.busca(criterio: "debito.id = $d.id and dataPagamento <= '$data_corte' and dataHoraEstorno is null")    
      percorrer (pagamentos) { p ->      
        valorPagamento += p.valorPago
      }  
    }
    se(verificadorInadimplente > 0){
      quantidadeInadimplentes +=1
      listaInadimplentes << c.id
    }  
  }
  
  listaInadimplentes = listaInadimplentes.unique()
  listaReferentes = listaReferentes.unique()
  pagantesUnica = pagantesUnica.unique()
  
  diferencaPagantesUnica = pagantesUnica.intersect(listaInadimplentes)
  diferencaPagantesParce = pagantesParcelada.intersect(listaInadimplentes)
  
  contagemReferentes = listaReferentes.size()
  contagemPagantesUnica = pagantesUnica.size() - diferencaPagantesUnica.size()
  contagemPagantesParcelada = pagantesParcelada.size() - diferencaPagantesParce.size()
  
  referentesVencer = contagemReferentes - (contagemPagantesParcelada+contagemPagantesUnica+quantidadeInadimplentes) 
  
  se(valorLancado>0){
  linha = [
    bairro: "${(bb.codigo?:0)} - ${(bb.nome?:"")}",
    parcelasNaoVencidas: parcelasNaoVencidas?:0,
    parcelasVencidas: parcelasVencidas?:0,
    parcelasUnicasPagas: parcelasUnicasPagas?:0,
    parcelasUnicasEmitidas: parcelasUnicasEmitidas?:0,
    parcelasPagas: parcelasPagas?:0,
    parcelasPagasVencidas: parcelasPagasVencidas?:0,
    parcelasEmitidas: parcelasEmitidas?:0,
    quantidadeInadimplentes: quantidadeInadimplentes?:0,
    ano: "$parametros.ano.valor",
    credito: creditoNome?:"",
    dataCorte: data_corte?:"",
    valorPagamento: valorPagamento?:0,
    valorLancado: valorLancado?:0,
    lancamentoInadimplente: lancamentoInadimplente?:0,
    contagemReferentes: contagemReferentes?:0,
    contagemPagantesUnica: contagemPagantesUnica?:0,
    contagemPagantesParcelada: contagemPagantesParcelada?:0,
    referentesVencer: referentesVencer?:0
  ]
  fonte.inserirLinha(linha)
  imprimir linha
  }
}

retornar fonte;