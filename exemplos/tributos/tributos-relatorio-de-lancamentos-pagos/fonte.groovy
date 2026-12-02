esquema = [
  debitoId: 	Esquema.inteiro,
  creditoId: 	Esquema.inteiro,
  creditoNome:	Esquema.caracter,
  receitaNome: 	Esquema.caracter,
  bairroId: 	Esquema.caracter,
  bairroCodigo:	Esquema.inteiro,
  bairroNome:	Esquema.caracter,
  municipioId: Esquema.inteiro,
  municipioNome: Esquema.caracter,
  valorLancado:	Esquema.numero,
  valorPago:	Esquema.numero,
  totalLancado:	Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteTributos = Dados.tributos.v2;
fonteDetalhes = Dados.tributos.v2.pagamentos.detalhes;
fonteBairros = Dados.tributos.v2.bairros;
fonteEntidades = Dados.suite.licenciamento.v1.entidades;
fonteItens = Dados.tributos.v2.transferenciasImoveis.itens;
fonteDebitos = Dados.tributos.v2.debitos;


pAno = parametros.pAno.valor
pCreditoTributario = parametros.pCreditoTributario.selecionado.valor
pReceita = parametros.pReceita.selecionados?.valor?.collect{it.toLong()}
pBairro = parametros.pBairro.selecionados?.valor.collect{it.toLong()}
pTipoBairro = parametros.pTipoBairro?.selecionado?.valor?:"T"
pDataPagamento = parametros.pDataPagamento.valor.format("yyyy-MM-dd")

idsDebitos = fonteDebitos.busca(criterio: "ano = $pAno and situacao in ('PAGA','INSCRITA','INSCRITA_ENGLOBADA') and idCredito = $pCreditoTributario and dtQuitacao <= $pDataPagamento", campos: "id, vlBeneficio, vlLancado, dtQuitacao").findAll{it.vlBeneficio < it.vlLancado}.collect{it.id}

//idsDebitos = fonteDebitos.busca(criterio: "ano = $pAno and situacao in ('PAGA','INSCRITA','INSCRITA_ENGLOBADA') and idCredito = $pCreditoTributario and dtQuitacao <= $pDataPagamento and idImovel in (16679726, 16617734, 16565975, 16607457)", campos: "id, vlBeneficio, vlLancado, dtQuitacao").findAll{it.vlBeneficio < it.vlLancado}.collect{it.id}

//idsDebitos = fonteDebitos.busca(criterio: "ano = $pAno and situacao in ('ABERTO','PAGA','INSCRITA','INSCRITA_ENGLOBADA') and idCredito = $pCreditoTributario", campos: "id").collect{it.id}

mapDebitos = [:]
mapTotalLancadoBairro = [:]
valorTotalLancado = 0.00
//listIdsDebitos = []
mapBairros = [:]

idsDebitos.collate(200).each{ idDebito ->
  
  criterioReceitas = "debito.id in (${idDebito.join(', ')})"
  
  if(pReceita){
    criterioReceitas += " and idReceita in (${pReceita.join(', ')})"
  }
  
  fonteDebitosReceitas = fonteTributos.debitos.receitas.busca(criterio: criterioReceitas).each{ itemDebitos ->
    //imprimir itemDebitos

    referente = null
    idReferente = 0
    
    if(!itemDebitos.debito.idImovel){
      idImovel = fonteItens.busca(criterio: "transferenciaImovel.id = $itemDebitos.debito.idTransferenciaImoveis", campos: "imovel(id)").collect{ it.imovel.id }[0]
    }
    
    if(itemDebitos.debito.tipoCadastro.valor == 'IMOVEIS' || itemDebitos.debito.tipoCadastro.valor == 'TRANSFERENCIA_IMOVEIS'){ 
      idReferente = itemDebitos.debito.idImovel ?: idImovel
    }
    
    if(itemDebitos.debito.tipoCadastro.valor == 'ECONOMICOS'){ 
      idReferente = itemDebitos.debito.idEconomico
    }
    
    //listIdsDebitos << itemDebitos.debito.id
    
    chave = [
      idCredito: itemDebitos.debito.idCredito,
      idReferente: idReferente,
      idReceita: itemDebitos.creditoReceita.receita.id
    ]
    
    if(!mapDebitos[chave]){
      mapDebitos[chave] = [
        creditoId:	itemDebitos.debito.idCredito,
        creditoNome:	itemDebitos.debito.abreviaturaCredito + ' - ' + itemDebitos.debito.descricaoCredito,
        receitaId:	itemDebitos.creditoReceita.receita.id,
        receitaNome:	itemDebitos.creditoReceita.receita.abreviatura + ' - ' + itemDebitos.creditoReceita.receita.descricao,
        bairroId: 	'',
        bairroCodigo:	null,
        bairroNome:	"Não informado",
        municipioId: 	null,
        municipioNome: '',
        valorLancado:	itemDebitos.vlLancado,
        valorPago:	0.00,
        totalLancado:	0.00,
      ]
    }else{
      mapDebitos[chave]['valorLancado'] += itemDebitos.vlLancado
    }
    
    valorTotalLancado += itemDebitos.vlLancado
  }

  filtroDetalhes = "debito.id in (${idDebito.join(', ')})"
  
  //imprimir filtroDetalhes
  
  dadosDetalhes = fonteDetalhes.busca(criterio: filtroDetalhes, campos: "idTransfImoveis, idImovel, idEconomico, receita(id, descricao), creditoTributario(id, descricao, tipoCadastro), valorPagoLancado, valorDescontoConcedidoMulta, valorDescontoConcedidoLancado, valorDescontoConcedidoJuros, valorDescontoConcedidoCorrecao").each{ itemDetalhes ->

    referente = null
    
    if(!itemDetalhes.idImovel){
      idImovel = fonteItens.busca(criterio: "transferenciaImovel.id = $itemDetalhes.idTransfImoveis", campos: "imovel(id)").collect{ it.imovel.id }[0]
    }
    
    //debitoIdImovel = itemDetalhes.idImovel ?: idImovel
    
    if(itemDetalhes.creditoTributario.tipoCadastro.valor == 'IMOVEIS' || itemDetalhes.creditoTributario.tipoCadastro.valor == 'TRANSFERENCIA_IMOVEIS'){
      idReferente = itemDetalhes.idImovel ?: idImovel
      //referente = fonteTributos.imoveis.busca(criterio: "id = ${debitoIdImovel}", primeiro: true) 
    }
    
    if(itemDetalhes.creditoTributario.tipoCadastro.valor == 'ECONOMICOS'){
      idReferente = itemDetalhes.idEconomico
      //referente = fonteTributos.economicos.busca(criterio: "id = ${itemDetalhes.idEconomico}", primeiro: true)
    }
    
    chaveAux = [
      idCredito: itemDetalhes.creditoTributario.id,
      idReferente: idReferente,
      idReceita: itemDetalhes.receita.id
    ]
    
    valorDesconto = itemDetalhes.valorDescontoConcedidoMulta + itemDetalhes.valorDescontoConcedidoLancado + itemDetalhes.valorDescontoConcedidoJuros + itemDetalhes.valorDescontoConcedidoCorrecao
    
    valorPago = itemDetalhes.valorPagoLancado
    
    if(mapDebitos[chaveAux]){
      mapDebitos[chaveAux]['valorPago'] += valorPago + valorDesconto
    }
  }
}

mapDebitos.keySet().idReferente.collate(200).each{ idRef ->
  
  dadosEconomicos = fonteTributos.economicos.busca(criterio: "id in (${idRef.join(', ')})").each{ itemEconomico ->
    
    chave1 = itemEconomico.id
    
    if(!mapBairros[chave1]){
      mapBairros[chave1] = [
        bairroId: itemEconomico.bairro.id,
        bairroNome: itemEconomico.bairro.nome ?: "Não informado",
        municipioId: 0,
        municipioNome: '',
      ]
    }
  }
  
  dadosImoveis = fonteTributos.imoveis.busca(criterio: "id in (${idRef.join(', ')})").each{ itemImovel ->
    
    chave2 = itemImovel.id
    
    if(!mapBairros[chave2]){
      mapBairros[chave2] = [
        bairroId: itemImovel.bairro.id,
        bairroNome: itemImovel.bairro.nome ?: "Não informado",
        bairroCodigo: itemImovel.bairro.codigo,
        municipioId: 0,
        municipioNome: '',
      ]
    } 
  }
}

dadosBairro = fonteBairros.busca(campos: "id, municipio(nome, id)").collectEntries {[(it.id), [municipioNome: it.municipio.nome, municipioId: it.municipio.id]]}

mapDebitos.each{chave, valor ->
  
  if(mapBairros[chave.idReferente]){
    valor.bairroId = mapBairros[chave.idReferente].bairroId
    valor.bairroNome = mapBairros[chave.idReferente].bairroNome
    valor.bairroCodigo = mapBairros[chave.idReferente].bairroCodigo
    valor.municipioId = dadosBairro[mapBairros[chave.idReferente].bairroId]?.municipioId
    valor.municipioNome = dadosBairro[mapBairros[chave.idReferente].bairroId]?.municipioNome ?: ''
  }
  
  valor.totalLancado = valorTotalLancado
}

if(pBairro){
  mapDebitos = mapDebitos.findAll{ chave, valor -> chave.idBairro in pBairro }
}else{
  
  if(pTipoBairro != "T"){
    municipio = fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade", campos: "municipio(nome)").collect{ it.municipio.nome }[0]
    if(pTipoBairro.equals("M")){
      mapDebitos = mapDebitos.findAll{ chave, valor -> valor.municipioNome == municipio }
    }else{
      mapDebitos = mapDebitos.findAll{ chave, valor -> valor.municipioNome != municipio }
    }
  }
}

mapDebitos = mapDebitos.sort{a, b -> a.value.get('bairroNome') <=> b.value.get('bairroNome') ?: a.value.get('municipioNome') <=> b.value.get('municipioNome') ?: a.value.get('receitaNome') <=> b.value.get('receitaNome')}

mapDebitos.each{chave, valor ->
  //imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte;