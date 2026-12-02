esquema = [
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
  valorLancado: Esquema.numero,
  contagemReferentes: Esquema.caracter,
  contagemPagantesUnica: Esquema.caracter,
  contagemPagantesParcelada: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

creditoNome = Dados.tributos.v2.creditosTributarios.busca(criterio: "id = $parametros.credito.selecionado.valor",primeiro:true).descricao?:"";
data_corte = parametros.dataCorte.valor.formatar("dd/MM/yyyy")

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

contribuintes = Dados.tributos.v2.contribuintes.busca()
percorrer (contribuintes) { c -> 
  verificadorInadimplente = 0
  
  debitos = Dados.tributos.v2.debitos.busca(criterio: "idContribuinte = $c.id and ano = $parametros.ano.valor and idCredito = $parametros.credito.selecionado.valor and situacao not in ('CANCELADA','SIMULADA','ISENTA','SUSPENSA','PRESCRITA','REMIDA','ABAIXO_LIMITE','ENGLOBADA')")  
  percorrer (debitos) { d ->
    
    listaReferentes << c.id
    
    se(d.dtVencimento < parametros.dataCorte.valor && (d.situacao.valor == "ABERTO" || d.situacao.valor == "INSCRITA")){
      verificadorInadimplente += 1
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
pagantesParcelada = pagantesParcelada.unique()

diferencaPagantesUnica = pagantesUnica.intersect(listaInadimplentes)
diferencaPagantesParce = pagantesParcelada.intersect(listaInadimplentes)
imprimir diferencaPagantesParce
contagemReferentes = listaReferentes.size()
contagemPagantesUnica = pagantesUnica.size() - diferencaPagantesUnica.size()
contagemPagantesParcelada = pagantesParcelada.size() - diferencaPagantesParce.size()

linha = [
  parcelasUnicasPagas: parcelasUnicasPagas,
  parcelasUnicasEmitidas: parcelasUnicasEmitidas,
  parcelasPagas: parcelasPagas,
  parcelasPagasVencidas: parcelasPagasVencidas,
  parcelasEmitidas: parcelasEmitidas,
  quantidadeInadimplentes: quantidadeInadimplentes,
  ano: "$parametros.ano.valor",
  credito: creditoNome,
  dataCorte: data_corte,
  valorPagamento: valorPagamento,
  valorLancado: valorLancado,
  contagemReferentes: contagemReferentes,
  contagemPagantesUnica: contagemPagantesUnica,
  contagemPagantesParcelada: contagemPagantesParcelada
]
fonte.inserirLinha(linha)
imprimir linha
retornar fonte;