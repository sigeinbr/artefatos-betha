// imports
utils = importar "utils"
acrescimos = importar "acrescimos";
enderecoUtils = importar "endereco_utils"

// fontes
fonteProcV1 = Dados.procuradoria.v1
fonteProc = Dados.procuradoria.v2
fonteTrib = Dados.tributos.v2

// criação do esquema
esquema = [
  numeroExecucao: Esquema.caracter,
  
  contribCod: Esquema.inteiro,
  contribNome: Esquema.caracter,
  contribCpfCnpj: Esquema.caracter,
  contribEndereco: Esquema.caracter,
  
  numero: Esquema.inteiro,
  situacao: Esquema.caracter,
  data: Esquema.caracter,
  processo: Esquema.caracter,
  parametro: Esquema.caracter,
  parcelas: Esquema.inteiro,
  comentario: Esquema.caracter,
  
  valorPago: Esquema.numero,
  
  canceladoEm: Esquema.caracter,
  canceladoPor: Esquema.caracter,
  canceladoMotivo: Esquema.caracter,
  
  parcelasList: Esquema.lista(
    Esquema.objeto([
      parcela: Esquema.inteiro, 
      dtVencimento: Esquema.caracter,
      situacao: Esquema.caracter,
      valor: Esquema.numero,
      taxas: Esquema.numero,
      descontos: Esquema.numero,
      acrescCorrecao: Esquema.numero,
      acrescJuros: Esquema.numero,
      acrescMulta: Esquema.numero,
      pagamentosList: Esquema.lista(
        Esquema.objeto([
          data: Esquema.caracter,
          tipo: Esquema.caracter,
          valorPago: Esquema.numero,
          valorDiff: Esquema.numero
        ])
      )
    ])
  ),
  
  taxasList: Esquema.lista(
    Esquema.objeto([
      taxa: Esquema.caracter,
      tipo: Esquema.caracter,
      valorLancado: Esquema.numero,
      valorPago: Esquema.numero
    ])
  ),
  
  composicoesList: Esquema.lista(
    Esquema.objeto([
      refer: Esquema.caracter, 
      descricao: Esquema.caracter, 
      dividaCodigo: Esquema.caracter,
      valorTributo: Esquema.numero,
      valorCorrecao: Esquema.numero,
      valorJuros: Esquema.numero,
      valorMulta: Esquema.numero,
      valorDesconto: Esquema.numero,
      valorPago: Esquema.numero
    ])
  )
]
fonte = Dados.dinamico.v2.novo(esquema)

// validando entrada dos dados
dataAtual = Datas.hoje()

processoExecucao = parametros.processoExecucao.valor
se (!processoExecucao) {
  suspender 'É necessário o Número do Processo da Execução!'
}

//capturando parcelamentos relacionados á execução fiscal
execucao = Dados.procuradoria.v2.execucoesFiscais.buscar(criterio: "processo = '$processoExecucao'",primeiro:true)?:null;
imprimir "execucao "+ execucao
execDividas = Dados.procuradoria.v2.execucoesFiscaisDividas.buscar(criterio: "idExecucaoFiscal = $execucao.id").collect{it.idDivida}
imprimir "execDividas "+ execDividas
dividasProc = Dados.procuradoria.v2.dividas.buscar(criterio: "id in (${execDividas.join(",")})").collect{it.idUnico}
imprimir "dividasProc "+ dividasProc
parcelamentos = Dados.tributos.v2.parcelamentos.composicoes.busca(criterio: "divida.codigo in (${dividasProc.join(",")})").collect{it.parcelamento.nroParcelamento}
imprimir "parcelamentos "+ parcelamentos
se(!(parcelamentos?:false)){suspender "Nenhum parcelamento encontrado relacionado á execução."}

percorrer(parcelamentos){numeroParcelamento->
  
  //percorrendo os parcelamentos
  parcelamento = fonteTrib.parcelamentos.busca(criterio: "nroParcelamento = $numeroParcelamento", primeiro: true)
  se (!parcelamento) {
    suspender 'Não existe parcelamento para o número informado -> ' + numeroParcelamento + '!'
  }
  
  /****************************************
* BUSCA DOS DADOS
****************************************/
  acrescimosParcelamento = acrescimos.calcular('parcelamentos', [parcelamento.id])
  
  // buscando dados do contribuinte
  contribCod = parcelamento.contribuinte.codigo
  contribNome = parcelamento.contribuinte.nome
  contribCpfCnpj = utils.formatarCpfCnpj(parcelamento.contribuinte.cpfCnpj)
  retEndereco = fonteTrib.contribuinte.enderecos.busca(parametros: [idContribuinte: parcelamento.contribuinte.id], criterio: "principal = 'SIM'", primeiro: true)
  contribEndereco = enderecoUtils.contribuinteEndereco(retEndereco, parcelamento.contribuinte.id)
  
  // buscando dados do parcelamento
  numero = parcelamento.nroParcelamento
  situacao = parcelamento.situacao.descricao
  data = parcelamento.dtParcelamento.formatar("dd/MM/yyyy")
  processo = parcelamento.nroProcesso ?: ""
  parametro = parcelamento.configParcelamento.descricao
  parcelas = parcelamento.qtdParcela
  comentario = parcelamento.observacoes ?: ""
  
  se (parcelamento.situacao.valor != "CANCELADO") {
    canceladoEm = ""
    canceladoPor = ""
    canceladoMotivo = ""
  } senao {
    canceladoEm = parcelamento.dtCancelamento.formatar("dd/MM/yyyy")
    canceladoPor = parcelamento.usuarioCancelamento
    canceladoMotivo = parcelamento.comentarioCancelamento ?: ""
  }
  
  valorPago = fonteTrib.pagamentos.busca(criterio: "parcela.parcelamento.id = $parcelamento.id and dataHoraEstorno is null").sum{ it.valorPago } ?: 0
  valorGerado = fonteTrib.parcelamentos.composicoes.busca(criterio: "parcelamento.id = $parcelamento.id").sum{
    it.valorReceita + it.valorCorrecao + it.valorJuro + it.valorMulta -
      (it.valorDescontoReceita + it.valorDescontoCorrecao + it.valorDescontoJuro + it.valorDescontoMulta)
  }
  
  // buscando parcelas do parcelamento
  idsParcelasPagas = []
  valorTaxasPagas = 0
  parcelasList = []
  parcelamentoParcelas = fonteTrib.parcelamentos.parcelas.busca(criterio: "parcelamento.id = $parcelamento.id", ordenacao: "nroParcela")
  percorrer (parcelamentoParcelas) { parcela ->
    se (parcela.situacao.valor == "PAGA") {
      idsParcelasPagas << parcela.id
      valorTaxasPagas += parcela.vlTotalTaxa
    }
    
    // buscando pagamentos da parcela
    pagamentosList = []
    parcelaPagamentos = fonteTrib.pagamentos.busca(criterio: "parcela.parcelamento.id = $parcelamento.id and parcela.nroParcela = $parcela.nroParcela and dataHoraEstorno is null", ordenacao: "id asc")
    percorrer (parcelaPagamentos) { pagto ->
      pagto = [
        data: pagto.dataPagamento.formatar("dd/MM/yyyy"),
        tipo: Caracteres.esquerda(pagto.tipoBaixa.valor, 1),
        valorPago: pagto.valorPago,
        valorDiff: pagto.valorDiferenca
      ]
      
      pagamentosList << pagto
    }
    
    parcela = [
      parcela: parcela.nroParcela,
      dtVencimento: parcela.dtVencimento.formatar("dd/MM/yyyy"),
      situacao: parcela.situacaoResumida,
      valor: parcela.vlParcela,
      taxas: parcela.vlTotalTaxa,
      descontos: parcela.vlDesconto,
      acrescCorrecao: (acrescimosParcelamento.find { it.id == parcela.id })?.correcao ?: 0,
      acrescJuros: (acrescimosParcelamento.find { it.id == parcela.id })?.juro ?: 0,
      acrescMulta: (acrescimosParcelamento.find { it.id == parcela.id })?.multa ?: 0,
      pagamentosList: pagamentosList
    ]
    
    //imprimir parcela
    
    parcelasList << parcela
  }
  
  // buscando taxas do parcelamento lançadas e pagas
  custas = ['FUNARP','CPC','2%D','FUNP','FUND','TxJud','AED','CAARJ','A20%','AEDA']
  taxasList = []
  parcelamentoTaxas = fonteTrib.parcelamentos.taxas.busca(criterio: "parcelamento.id = $parcelamento.id")
  taxasPagas = idsParcelasPagas.size() > 0 ? fonteTrib.parcelamentos.taxas.busca(criterio: "parcela.id in (${idsParcelasPagas.join(",")})") : []
  percorrer (parcelamentoTaxas) { taxa ->
    taxa = [
      taxa: taxa.abreviatura,
      tipo: (taxa.abreviatura in custas) ? "C" : "T",
      valorLancado: taxa.valorTaxa,
      valorPago: (taxasPagas.size() > 0) ? taxasPagas.findAll{ tp -> tp.idCreditoTributario == taxa.idCreditoTributario }.sum{ it.valorTaxa } ?: 0 : 0
    ]
    
    //imprimir taxa
    
    taxasList << taxa
  }
  
  // buscando composições do parcelamento lançados e pagos
  composicoesList = []
  parcelamentoComposicoes = fonteTrib.parcelamentos.composicoes.busca(criterio: "parcelamento.id = $parcelamento.id", ordenacao: "idDividaParcelada, parcelamento.id asc")
  percorrer (parcelamentoComposicoes) { composicao ->
    dividaValor = composicao.valorReceita + composicao.valorCorrecao + composicao.valorJuro + composicao.valorMulta - (composicao.valorDescontoReceita + composicao.valorDescontoCorrecao + composicao.valorDescontoJuro + composicao.valorDescontoMulta)
    dividaValorPerc = dividaValor / valorGerado
    dividaValorPago = Numeros.arredonda(dividaValorPerc * (valorPago - valorTaxasPagas), 2)
    
    switch(composicao.divida.referente.tipo.valor) {
      case "ECONOMICOS":
      refer = "Econômico " + composicao.divida.referente.codigo
      break
      case "IMOVEIS":
      refer = "Imóvel $composicao.divida.referente.codigo - ${fonteTrib.imoveis.busca(criterio: "codigo = " + composicao.divida.referente.codigo, primeiro: true).inscricaoImobiliariaFormatada}"
      break
      case "RECEITAS_DIVERSAS":
      refer = composicao.divida.referente.codigo
      break
      case "TRANSFERENCIA_IMOVEIS":
      refer = composicao.divida.referente.codigo
      break
      case "AUTO_INFRACAO":
      refer = composicao.divida.referente.codigo
      break
      case "PROJETOS":
      refer = composicao.divida.referente.codigo
      break
      default:
        refer = composicao.divida.referente.codigo
      break
    }
    
    composicao = [
      refer: refer,
      descricao: ((composicao.divida.executada.valor == "SIM") ? "AJ-" : "") + composicao.divida.creditoTributario.abreviatura + " " + composicao.divida.ano,
      dividaCodigo: composicao.divida.codigo,
      valorTributo: composicao.valorReceita,
      valorCorrecao: composicao.valorCorrecao,
      valorJuros: composicao.valorJuro,
      valorMulta: composicao.valorMulta,
      valorDesconto: composicao.valorDescontoReceita + composicao.valorDescontoCorrecao + composicao.valorDescontoJuro + composicao.valorDescontoMulta,
      valorPago: dividaValorPago
    ]
    
    imprimir composicao
    
    composicoesList << composicao
  }
  
  linha = [
    contribCod: contribCod,
    contribNome: contribNome,
    contribCpfCnpj: contribCpfCnpj,
    contribEndereco: contribEndereco,
    
    numero: numero,
    situacao: situacao,
    data: data,
    processo: processo,
    parametro: parametro,
    parcelas: parcelas,
    comentario: comentario,
    
    valorPago: valorPago,
    
    canceladoEm: canceladoEm,
    canceladoPor: canceladoPor,
    canceladoMotivo: canceladoMotivo,
    
    parcelasList: parcelasList,
    taxasList: taxasList,
    composicoesList: composicoesList,
    
    numeroExecucao: "Cód.Execução: $execucao.codigoExecucao"
  ];
  
  imprimir linha
  fonte.inserirLinha(linha)
}
retornar fonte