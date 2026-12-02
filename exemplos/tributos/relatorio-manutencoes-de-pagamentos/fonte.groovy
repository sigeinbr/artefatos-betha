esquema = [
  tipoSaldo: Esquema.caracter,  
  descricaoTipoUtilizacao: Esquema.caracter,
  numeroProcesso: Esquema.caracter,
  codigo: Esquema.caracter,
  credito: Esquema.caracter,
  numeroBaixa: Esquema.caracter,
  parcela: Esquema.caracter,
  dataCredito: Esquema.caracter,
  dataPagamento: Esquema.caracter,
  saldoTotal: Esquema.numero,
  saldoUtilizado: Esquema.numero,
  contribuinte: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

//Parâmetros
pContribuinte = parametros.pContribuinte.selecionados.valor.join(',')
//pContribuinte = parametros.pContribuinte.valor

pTipoUtilizacao = parametros.pTipoUtilizacao.selecionado.valor
pTipo = parametros.pTipo.selecionado.valor
pDataInicial = parametros.pDataInicial.valor.format("yyyy-MM-dd")//'T'00:00:00")
pDataFinal = parametros.pDataFinal.valor.format("yyyy-MM-dd")//'T'23:59:59")

//Fontes
fonteSaldos = Dados.tributos.v2.manutencao.saldos
fontePagamentos = Dados.tributos.v2.pagamentos
fonteContribuintes = Dados.tributos.v2.contribuintes;


//Critérios
filtroSaldos = ""//"dtSaldo >= '$pDataInicial' and dtSaldo <= '$pDataFinal'"
filtroContribuinte = ""

registro = []
mapContribuintes = [:]

if(pContribuinte){
  filtroContribuinte += "id in ($pContribuinte)"
  filtroSaldos += " idContribuinte in ($pContribuinte)"
}

dadosContribuintes = fonteContribuintes.busca(criterio: filtroContribuinte).each{ item ->
  chave = item.id
  mapContribuintes[chave] = [nome: item.nome]
}

if(pTipoUtilizacao != 'TODOS'){
  filtroSaldos += " and tipoUtilizacaoSaldo = '$pTipoUtilizacao'"
} else {
  filtroSaldos += " and tipoUtilizacaoSaldo in ('RESTITUICAO','COMPENSACAO')"
}

if(pTipo != 'TODOS'){
  filtroSaldos += " and tipoSaldo = '$pTipo'"
}

dadosSaldos = fonteSaldos.busca(criterio: filtroSaldos)



dadosSaldos.each{ item ->
  //imprimir item.valorSaldoUtilizado
  tipoUtilizacaoList = []
  tipoUtilizacao = []
  if(item.tipoUtilizacaoSaldo.valor == 'COMPENSACAO'){
    tipoUtilizacaoList = item.compensacoes  
  } else if(item.tipoUtilizacaoSaldo.valor == 'RESTITUICAO'){
    tipoUtilizacaoList = item.restituicoes
  }
  tipoUtilizacaoList.each{ itemTipoUtilizacao ->
    tipoUtilizacao << [
      descricaoTipoUtilizacao: item.tipoUtilizacaoSaldo.descricao
      //numeroProcesso: itemTipoUtilizacao.numeroProcesso
    ]
  }
  if(item.tipoSaldo.valor == 'MANUAL'){
    dataSaldo = item.dtSaldo.format("yyyy-MM-dd")
    if(dataSaldo >= parametros.pDataInicial.valor.format("yyyy-MM-dd") && dataSaldo <= parametros.pDataFinal.valor.format("yyyy-MM-dd")){
      registro = [
        tipoSaldo: item.tipoSaldo.descricao,
        codigo: "",
        credito: "",
        numeroBaixa: "",
        parcela: "",
        dataCredito: "",
        dataPagamento: "",
        saldoTotal: item.valorSaldoTotal,
        saldoUtilizado: item.valorSaldoUtilizado,
        contribuinte: mapContribuintes[item.idContribuinte].nome,
        numeroProcesso: item.nroProcesso
      ]
    }
  } else {
    if(item.idPagamento){
      imprimir "98"
      fontePagamentos.busca(criterio: "id = $item.idPagamento").each{ itemPgto ->
        parcela = 0
        credito = ""
        if(itemPgto.tipoLancamento.valor == 'DEBITO'){
          parcela = itemPgto.debito.nroParcela
          credito = itemPgto.debito.abreviaturaCredito
        } else if(itemPgto.tipoLancamento.valor == 'DIVIDA_ATIVA'){
          parcela = itemPgto.divida.parcela
          credito = itemPgto.divida.creditoTributario.abreviatura
        } else {
          parcela = itemPgto.parcela.nroParcela
        }
        
       
        dtPgto = itemPgto.dataPagamento
        if(dtPgto >= parametros.pDataInicial.valor && dtPgto <= parametros.pDataFinal.valor){
          registro = [
            tipoSaldo: item.tipoSaldo.descricao,
            codigo: item.idSaldo,
            credito: credito,
            numeroBaixa: itemPgto.nroBaixa,
            parcela: parcela,
            dataCredito: itemPgto.dataCredito.format("dd/MM/yyyy"),
            dataPagamento: itemPgto.dataPagamento.format("dd/MM/yyyy"),
            saldoTotal: item.valorSaldoTotal,
            saldoUtilizado: itemPgto.valorPago,
            contribuinte: mapContribuintes[item.idContribuinte].nome,
            numeroProcesso: item.nroProcesso
          ]
        }
      }
    }
  }
  if(registro){
    linha = [
      tipoSaldo: registro.tipoSaldo,
      codigo: registro.codigo,
      credito: registro.credito,
      numeroBaixa: registro.numeroBaixa,
      parcela: registro.parcela,
      dataCredito: registro.dataCredito,
      dataPagamento: registro.dataPagamento,
      saldoTotal: registro.saldoTotal,
      saldoUtilizado: registro.saldoUtilizado,
      contribuinte: registro.contribuinte,
      tipoUtilizacao: registro.tipoUtilizacao,
      descricaoTipoUtilizacao: tipoUtilizacao[0].descricaoTipoUtilizacao,
      numeroProcesso: registro.numeroProcesso
    ]
    imprimir "linha: " + linha
    fonte.inserirLinha(linha)
  }
}

retornar fonte