//ESQUEMA
esquema = [
  codigo: Esquema.inteiro,
  nomeFantasia: Esquema.caracter,
  documentoEconomico: Esquema.caracter,
  situacao: Esquema.caracter,
  atividade: Esquema.caracter,
  
  listValores: Esquema.objeto([
    idDebito: Esquema.caracter,
    idDivida: Esquema.caracter,
    idLancamento: Esquema.caracter,
    tipo: Esquema.caracter,
    credito: Esquema.caracter,
    parcela: Esquema.caracter,
    vlTotal: Esquema.numero,
    dtVencSort: Esquema.data,
    dtVencimento: Esquema.caracter
  ]),
  
  somaTotal: Esquema.numero,
]

//FONTES
fonteEconomicos = Dados.tributos.v2.economicos;
fonteAtividades = Dados.tributos.v2.economico.atividades;
fonteAtividadesEconomicos = Dados.tributos.v2.economicos.atividades;
fonteDebitos = Dados.tributos.v2.debitos;
fonteDebitosAcrescimo = Dados.tributos.v2.acrescimos.debitos;
fonteDividas = Dados.tributos.v2.dividas;
fonteDividasAcrescimo = Dados.tributos.v2.acrescimos.dividas;

fonte = Dados.dinamico.v2.novo(esquema);

//MAPS E LISTS
mapCNAE = [:]
mapEconomico = [:]
listValores = []
listIdsEconomico = []

//FILTROS E CRITÉRIOS
pEconomico = parametros.pEconomico.selecionados
pCNAE = parametros.pCNAE?.selecionado?.toString()
pDataInicial = parametros.pDataInicial?.valor?.format("yyyy-MM-dd")
pDataFinal = parametros.pDataFinal?.valor?.format("yyyy-MM-dd")

criterioAtividades = 'principal = "SIM"';
criterioEconomicoAtividade = ''

if(pEconomico){
  criterioEconomicoAtividade = "idEconomico in (${pEconomico.join(', ')})" 
}

dadosAtividades = fonteAtividadesEconomicos.busca(criterio: criterioEconomicoAtividade, campos: "idEconomico, atividade(codigoCnae, descricao)").each { itemAtividades -> 
  if(itemAtividades.atividade.codigoCnae == pCNAE){

    chave = itemAtividades.idEconomico
    
    mapEconomico[chave] = [
      atividade: itemAtividades.atividade.codigoCnae + ' - ' + itemAtividades.atividade.descricao,
    ]
  }
}

mapEconomico.keySet().collate(100).each{ idEconomico ->
  
  criterioEconomico = "id in (${idEconomico.join(', ')})"  

  //FONTE DE ECONOMICOS
  listaEconomicos = fonteEconomicos.busca(criterio: criterioEconomico, ordenacao: "codigo").each { economico ->
    
    chave = economico.id
    
    mapCNAE[chave] = [ 
      id: economico.id,
      nomeFantasia: economico.nomeFantasia?:economico.nome,
      documentoEconomico: economico.contribuinte.cpfCnpj,
      codigo: economico.codigo,
      situacao: economico.situacao.descricao,
      atividade: mapEconomico[chave].atividade,
      listValores: [],
      somaTotal: 0
    ]
  }
}

mapCNAE.keySet().collate(50).each{ idEconomico ->
  
  //FONTE DÉBITOS
  somaTotal = 0
  listSorted = []
  
  criterioDebito = "idEconomico in (${idEconomico.join(', ')}) and situacao  in ('ABERTO')"
  criterioDivida = "idEconomico in (${idEconomico.join(', ')}) and situacaoDivida in ('ABERTO')"
  
  if(pDataInicial){
    criterioDebito += " and dtVencimento >= $pDataInicial"
    criterioDivida += " and dataVencimento >= '$pDataInicial'"
  }
  
  if(pDataFinal){
    criterioDebito += " and dtVencimento <= $pDataFinal"
    criterioDivida += " and dataVencimento <= '$pDataFinal'"
  }
  
  dadosDebitos = fonteDebitos.busca(criterio: criterioDebito).each{ itemDebitos ->

    chave = itemDebitos.idEconomico
    
    dadoParcela = itemDebitos.ano + '/' + itemDebitos.nroParcela

    listValores = [
      idDebito: itemDebitos.id,
      idDivida: '',
      idLancamento: itemDebitos.idLancamento,
      tipo: 'Débito',
      credito: itemDebitos.descricaoCredito,
      parcela: dadoParcela,
      vlTotal: 0,
      dtVencSort: itemDebitos.dtVencimento,
      dtVencimento: itemDebitos.dtVencimento.formatar("dd/MM/yyyy")
    ]
    
    listSorted << listValores  
  }

  //FONTE DÍVIDAS
  dadosDividas = fonteDividas.busca(criterio: criterioDivida).each{ itemDividas ->

    chave = itemDividas.idEconomico
    parcela = itemDividas.ano + '/' + itemDividas.parcela
    
    listValores = [
      idDebito: '',
      idDivida: itemDividas.id,
      idLancamento: '',
      tipo: 'Dívida',
      credito: itemDividas.creditoTributario.descricao,
      parcela: parcela,
      vlTotal: 0,
      dtVencSort: itemDividas.dataVencimento,
      dtVencimento: itemDividas.dataVencimento.formatar("dd/MM/yyyy")
    ]
         
    listSorted << listValores  
    
  }
  
  //ACRÉSCIMOS DÉBITOS / DÍVIDA
  idLancamento = ''
  
  listSorted.each{ item ->

    vlTotal = 0
    idDebito = item.idDebito
    idDivida = item.idDivida

    if(idDebito != ''){
      dadosDebitosAcrescimo = fonteDebitosAcrescimo.calcula(parametros:["debitos":idDebito]).each { itemDebitosAcrescimo ->
        vlTotal += (itemDebitosAcrescimo.total - itemDebitosAcrescimo.desconto - itemDebitosAcrescimo.valorBeneficio)
      }
      
      item['vlTotal'] = vlTotal

      if(item.idLancamento != idLancamento){
        idLancamento = item.idLancamento
        somaTotal += vlTotal 
      }
    }

    if(idDivida != ''){
      dadosDividas = fonteDividasAcrescimo.calcula(parametros:["dividas":idDivida]).each { itemDividasAcrescimo ->
        vlTotal += itemDividasAcrescimo.total
      } 
      
      item['vlTotal'] = vlTotal
      somaTotal += vlTotal
    }
  }
  
  listSorted = listSorted.sort{a, b -> a.tipo <=> b.tipo ?: a.credito <=> b.credito ?: a.dtVencSort <=> b.dtVencSort}
  
  mapCNAE[chave]['somaTotal'] = somaTotal
  mapCNAE[chave]['listValores'] = listSorted
  
}

mapCNAE = mapCNAE.sort{a, b -> a.value.get("credito") <=> b.value.get("credito") ?: a.value.get("codigo") <=> b.value.get("codigo")}

//GERAÇÃO DA FONTE
mapCNAE.each{ chave, valor -> 
  
  fonte.inserirLinha(valor)
}

retornar fonte;