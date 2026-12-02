esquema = [  
  idCalculo: Esquema.caracter,
  idLancamento: Esquema.caracter,
  creditoTributario: Esquema.caracter,
  codigoReferente: Esquema.inteiro,
  descricaoReferente: Esquema.caracter,
  endereco: Esquema.caracter,
  ano: Esquema.caracter,
  tipoCalculo: Esquema.caracter,
  dataCriacao: Esquema.caracter,
  dataCriacaoSorted: Esquema.caracter,
  contribuinte: Esquema.caracter,
  valores: Esquema.objeto([
    ano: Esquema.caracter,
    anoAnterior: Esquema.caracter,
    receita: Esquema.caracter,
    valor: Esquema.numero,
    valorAntigo: Esquema.numero,
    diferenca: Esquema.numero,
  ]),
  parcelamentos: Esquema.objeto([
    titulo: Esquema.caracter,
    valores: Esquema.objeto([       
      descricao: Esquema.caracter,
      vencimento: Esquema.caracter,
      valor: Esquema.numero,
      desconto: Esquema.numero,
      total: Esquema.numero,
    ])
  ]),
  pagamentoIntegral: Esquema.objeto([      
    descricao: Esquema.caracter,
    vencimento: Esquema.caracter,
    valor: Esquema.numero,
    desconto: Esquema.numero,
    total: Esquema.numero,
  ])
]
fonte = Dados.dinamico.v2.novo(esquema)

fonteCalculosTributarios = Dados.tributos.v2.calculosTributarios;
fonteLancamentos = Dados.tributos.v2.lancamentos;
fonteLancamentosReceitas = Dados.tributos.v2.lancamentos.receitas;
fonteDebitoSimulado = Dados.tributos.v2.debitos.simulados;
fonteDebitos = Dados.tributos.v2.debitos;
fonteConfigGeracaoParcelas = Dados.tributos.v2.configGeracaoParcelas;

pAno = parametros.pAno.valor
pAnoAnterior = pAno - 1
pDataHoraInicial = parametros.pDataHoraInicial.valor.format("yyyy-MM-dd HH:mm")
pDataHoraFinal = parametros.pDataHoraFinal.valor.format("yyyy-MM-dd HH:mm")
pCredito = parametros.pCredito.selecionado
pTipo = parametros.pTipo.selecionado
pBairros = parametros?.pBairros?.selecionados?.collect{it.toString()}
pCodigoInicial = parametros.pCodigoInicial?.valor
pCodigoFinal = parametros.pCodigoFinal?.valor
pDataInicial = parametros.pDataInicial.valor
pDataFinal = parametros.pDataFinal.valor

mapaCalculo = [:]
mapaConfigParcela = [:]
mapaDadosReferente = [:]

criterioCalculoTributario = "ano = $pAno and simulado = 'SIM' and idCredito = $pCredito and criadoEm >= '$pDataHoraInicial' and criadoEm <= '$pDataHoraFinal'"
if(pTipo){
  criterioCalculoTributario += " and tipoCalculo = '$pTipo'"
}

listaIdCalculo = []
mapaDataCalculo = [:]

fonteCalculosTributarios.busca(campos: "id", criterio: criterioCalculoTributario).each{ itemCalculosTributarios ->
  
  idCalculo = itemCalculosTributarios.id
  listaIdCalculo << idCalculo 
  
  mapaDataCalculo[idCalculo] = [data: itemCalculosTributarios.criadoEm]
}

listaIdCalculo.each{ listId ->
  
  criterioLancamentos = "idCalculoTributario in ($listId) and lancamentoEnglobado is null"
  
  fonteLancamentos.busca(criterio: criterioLancamentos).each{ itemLancamentos ->
    
    dataCriacao = mapaDataCalculo[itemLancamentos.idCalculoTributario].data
    
    mapaCalculo[itemLancamentos.id] = [    
      idCalculo: itemLancamentos.idCalculoTributario,
      idLancamento: itemLancamentos.id,
      codigoReferente: -1,
      endereco: "",
      descricaoReferente: "",
      creditoTributario: "",
      ano: itemLancamentos.ano,
      tipoCalculo: itemLancamentos.tipoCalculo.descricao,
      dataCriacao: dataCriacao.format("dd/MM/yyyy HH:mm"),
      dataCriacaoSorted: dataCriacao.format("yyyy-MM-dd HH:mm"),
      contribuinte: itemLancamentos.contribuinte.nome,
      idContribuinte: itemLancamentos.contribuinte.id,
      idImovel: itemLancamentos.imovel.id,
      idEconomico: itemLancamentos.economico.id,
      valores: [],
      parcelamentos: [],
      pagamentoIntegral: [],
    ]
  }
}

tipoCadastro = ""
mapaParcelamentos = [:]
mapaIntegral = [:]
listaReferente = []
mapaCalculo.keySet().collate(200).each{ listIdsLancamento ->
  
  fonteLancamentosReceitas.busca(criterio: "lancamento.id in (${listIdsLancamento.join(', ')})").each{
    
    chave = it.lancamento.id
    valor = it.valorLancado 
    tipoCadastro = it.creditoReceita.creditoTributario.tipoCadastro.valor
    
    auxIdEconomico = mapaCalculo[chave].idEconomico
    auxIdImovel = mapaCalculo[chave].idImovel
    auxIdContribuinte = mapaCalculo[chave].idContribuinte
    
    if(auxIdImovel){
      filtroDebitos = "debito.tipoCadastro = '$it.creditoReceita.creditoTributario.tipoCadastro.valor' and ano = $pAnoAnterior and idCredito = $it.creditoReceita.creditoTributario.id and situacao != 'CANCELADA' and idImovel = $auxIdImovel and situacao not in ('ELIMINADA', 'INSCRITA')"
    }else if(auxIdEconomico){
      filtroDebitos = "debito.tipoCadastro = '$it.creditoReceita.creditoTributario.tipoCadastro.valor' and ano = $pAnoAnterior and idCredito = $it.creditoReceita.creditoTributario.id and situacao != 'CANCELADA' and idEconomico = $auxIdEconomico and situacao not in ('ELIMINADA', 'INSCRITA')"
    }else{
      filtroDebitos = "debito.tipoCadastro = '$it.creditoReceita.creditoTributario.tipoCadastro.valor' and ano = $pAnoAnterior and idCredito = $it.creditoReceita.creditoTributario.id and situacao != 'CANCELADA' and idContribuinte = $auxIdContribuinte and situacao not in ('ELIMINADA', 'INSCRITA')"
    }
    
    dadosDebitos = fonteDebitos.busca(criterio: filtroDebitos)
    valorAntigo = 0
    for(itemDebito in dadosDebitos){
      
      dadosAnterior = fonteLancamentosReceitas.busca(criterio: "lancamento.id = $itemDebito.idLancamento").each{ itemLanc ->
        
        if(itemLanc.creditoReceita.receita.id == it.creditoReceita.receita.id){
          valorAntigo = itemLanc.valorLancado
        }
      }
    }
    
    
    	    mapaCalculo[chave]['creditoTributario'] = it.creditoReceita.creditoTributario.descricao
    
    if(!mapaCalculo[chave]['valores']){
      mapaCalculo[chave]['valores'] = []
    }
    
    def receitaAtual = it.creditoReceita?.receita?.descricao ?: "SEM RECEITA"
    
    def itemExistente = mapaCalculo[chave]['valores'].find { item ->
      item?.receita == receitaAtual
    }
    
    if(itemExistente){
      itemExistente.valor += valor ?: 0
      itemExistente.valorAntigo += valorAntigo ?: 0
      itemExistente.diferenca = itemExistente.valor - itemExistente.valorAntigo
    }else{
      mapaCalculo[chave]['valores'] << [
        ano: pAno,
        anoAnterior: pAnoAnterior,
        receita: receitaAtual,
        valor: valor ?: 0,
        valorAntigo: valorAntigo ?: 0,
        diferenca: (valor ?: 0) - (valorAntigo ?: 0)
      ]
    }
  }
  
  fonteDebitoSimulado.busca(criterio: "idLancamento in (${listIdsLancamento.join(', ')})").each{ itemDebitoSimulado ->
    
    idLancamento = itemDebitoSimulado.idLancamento
    codigoReferente = itemDebitoSimulado.referente.codigo.toInteger()
    
    if(pCodigoInicial){
      if(codigoReferente < pCodigoInicial){
        mapaCalculo.remove(idLancamento)
        return
      }
    }
    if(pCodigoFinal){
      if(codigoReferente > pCodigoFinal){
        mapaCalculo.remove(idLancamento)
        return
      }
    }    
    
    idConfigParcelamento = itemDebitoSimulado.idConfigParcelamento
    tipoPagamento = getTipoPagamento(idConfigParcelamento)
    
    mapaCalculo[idLancamento] << [
      descricaoReferente: itemDebitoSimulado.referente.descricao,
      codigoReferente: codigoReferente,
    ]
    
    chave = [
      idConfigParcelamento: idConfigParcelamento,
      idLancamento: idLancamento
    ]
    
    pagamento = [      
      descricao: itemDebitoSimulado.nroParcela,
      vencimento: itemDebitoSimulado.dtVencimento.format("dd/MM/yyyy"),
      valor: itemDebitoSimulado.vlLancado,
      desconto: itemDebitoSimulado.vlDesconto,        
      total: itemDebitoSimulado.vlTotalParcelaSemAcrescimos
    ]
    if(tipoPagamento){
      if(tipoPagamento.tipoConfig == "PARCELAMENTO"){
        
        nroParcela = itemDebitoSimulado.nroParcela      
        if(nroParcela == 0){
          nroParcela += 1
        }      
        descricaoParcela = "Parc " + nroParcela + "/" + itemDebitoSimulado.qtdParcelas
        pagamento << [descricao: descricaoParcela]
        
        if(!mapaParcelamentos[chave]){
          mapaParcelamentos[chave] = [
            titulo: tipoPagamento.titulo,
            valores: [pagamento],
          ]
        }else{
          mapaParcelamentos[chave]['valores'] << pagamento
        }
        mapaCalculo[idLancamento] << [
          parcelamentos: [mapaParcelamentos[chave]]
        ]
        
      }else{    
        pagamento << [descricao: itemDebitoSimulado.descricaoParcelamento]
        mapaCalculo[idLancamento]['pagamentoIntegral'] << pagamento
      }
    }           
  }    
}  

mapaCalculo.values().codigoReferente.collate(200).each{ listCodigoReferente -> 
  getEndereco(listCodigoReferente, tipoCadastro)
}

mapaAux = [:]
mapaAux.putAll(mapaCalculo)

mapaAux.each{ itemMapa ->
  chave = itemMapa.key
  valor = itemMapa.value
  idBairro = null
  dataCriacao = null
  
  if(valor.codigoReferente == -1){
    mapaCalculo.remove(chave)
    return
  }
  if(mapaDadosReferente[valor.codigoReferente]){    
    idBairro = mapaDadosReferente[valor.codigoReferente].idBairro
    enderecoFormatado = mapaDadosReferente[valor.codigoReferente].enderecoFormatado
    dataCriacao = mapaDadosReferente[valor.codigoReferente].dataCriacao    
    mapaCalculo[chave]['endereco'] = enderecoFormatado
  }
  
  if(pBairros){
    if(!idBairro){
      mapaCalculo.remove(chave)
      return
    }
    if(!(idBairro in pBairros)){
      mapaCalculo.remove(chave)
      return
    }
  }
  if(pDataInicial){
    if(!dataCriacao){
      mapaCalculo.remove(chave)
      return
    }
    if(dataCriacao < pDataInicial){
      mapaCalculo.remove(chave)
      return
    }
  }
  
  if(pDataFinal){
    pDataFinalAux = pDataFinal + 1.dias    
    if(!dataCriacao){
      mapaCalculo.remove(chave)
      return
    }
    if(dataCriacao > pDataFinalAux){
      mapaCalculo.remove(chave)
      return
    }
  }  
}

mapaCalculo = mapaCalculo.sort { a, b -> b.value.dataCriacaoSorted <=> a.value.dataCriacaoSorted ?: a.value.codigoReferente <=> b.value.codigoReferente}

mapaCalculo.each{chave, valor -> 
  imprimir valor
  fonte.inserirLinha(valor)
}


def getTipoPagamento(pIdConfig){   
  if(!mapaConfigParcela[pIdConfig]){   
    fonteConfigGeracaoParcelas.busca(campos: "id", criterio: "id = $pIdConfig").each{ itemConfigGeracaoParcelas ->
      mapaConfigParcela[pIdConfig] = [
        tipoConfig: itemConfigGeracaoParcelas.tipoConfiguracao.valor,
        titulo: itemConfigGeracaoParcelas.titulo
      ]
    }    
  }  
  return mapaConfigParcela[pIdConfig]
}

def getEndereco(codigoReferente, tipoReferente){
  
  if(tipoReferente == "IMOVEIS"){
    Dados.tributos.v2.imoveis.busca(criterio: "codigo in (${codigoReferente.join(', ')})").each{ itemReferente ->
      mapaDadosReferente[itemReferente.codigo.toInteger()] = [
        idBairro: itemReferente.bairro.id.toString(),
        enderecoFormatado: itemReferente.enderecoFormatado,
        dataCriacao: itemReferente.createdIn
      ]
    }
  }else if(tipoReferente == "ECONOMICOS"){    
    fonteMovimentacoes = Dados.tributos.v2.economicos.movimentacoes;
    Dados.tributos.v2.economicos.busca(criterio: "codigo in (${codigoReferente.join(', ')})").each{ itemReferente ->
      dataCriacao = null
      filtroMovimentacoes = "idEconomico = $itemReferente.id and tipoMovimentacao = 'CRIACAO_CADASTRO'"
      fonteMovimentacoes.busca(criterio: filtroMovimentacoes,campos: "dhMovimentacao, idEconomico").each{ itemMovimentacoes ->		
        dataCriacao = itemMovimentacoes.dhMovimentacao
      }      
      mapaDadosReferente[itemReferente.codigo.toInteger()] = [
        idBairro: itemReferente.bairro.id.toString(),
        enderecoFormatado: itemReferente.enderecoFormatado,
        dataCriacao: dataCriacao
      ]
    }
  }
}

retornar fonte