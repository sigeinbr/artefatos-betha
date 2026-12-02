utilitarios = Scripts.utilitarios_contabil_cloud.importar();

esquema = [
  convenioNumero: Esquema.caracter,
  convenioDescricao: Esquema.caracter,
  banco: Esquema.caracter,
  agencia: Esquema.caracter,
  descricao: Esquema.caracter,
  tipoIntegracao: Esquema.caracter,
  tipoLancamentoIntegrado: Esquema.caracter,
  valorTributo: Esquema.numero,
  valorDesconto: Esquema.numero,
  dataPagamento: Esquema.caracter,
  natureza: Esquema.caracter,
  identificadorIntegracao: Esquema.caracter,
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteIntegracoesContabeis = Dados.tributos.v2.integracoesContabeis;
fonteIntegracoesContabeisDetalhamentos = Dados.tributos.v2.integracoesContabeisDetalhamentos;
fonteResumido = Dados.tributos.v2.pagamentos.resumido;
fonteReceitasTributacaoExercicio = Dados.contabilidade.v1.receitasTributacaoExercicio;

pDataInicial = parametros.pDataInicial.valor.format("yyyy-MM-dd")
pDataFinal = parametros.pDataFinal.valor.format("yyyy-MM-dd")
pTipoIntegracao = parametros.pTipoIntegracao.selecionados.valor.collect{it.toString()}
pTipo = parametros.pTipo.selecionado.valor
pTipoBaixa = parametros.pTipoBaixa.selecionado.valor.toString()
pConvenio = parametros.pConvenio.selecionados?.valor?.collect{ it.toLong() }
pDataPagamentoInicial = parametros.pDataPagamentoInicial?.valor?.format("yyyy-MM-dd")
pDataPagamentoFinal = parametros.pDataPagamentoFinal?.valor?.format("yyyy-MM-dd")
pReceita = parametros.pReceita.selecionados?.valor
pSituacao = parametros.pSituacao.selecionados.valor

pExercicioInicial = parametros.pDataInicial.valor.ano
pExercicioFinal = parametros.pDataFinal.valor.ano

criterioIntegracoes = "dataMovimentacao >= $pDataInicial and dataMovimentacao <= $pDataFinal and identificacaoIntegracao = '732ce19dc92b4998ae48c124d89e9ed6'"
criterioIntegracoes = "dataMovimentacao >= $pDataInicial and dataMovimentacao <= $pDataFinal"

if(pTipoIntegracao.contains("ARRECADACOES") && pTipoIntegracao.size() == 1){
  criterioIntegracoes += " and tipoIntegracao = 'ARRECADACOES'"
}else if(!pTipoIntegracao.contains("ARRECADACOES")){
  criterioIntegracoes += " and tipoIntegracao = 'LANCAMENTOS' and tipoLancamentoIntegrados in ('${pTipoIntegracao.join("', '")}')"
}else{
  pTipoIntegracao.remove("ARRECADACOES")
  criterioIntegracoes += " and (tipoIntegracao = 'ARRECADACOES' or (tipoLancamentoIntegrados in ('${pTipoIntegracao.join("', '")}') or tipoLancamentoIntegrados is null))"
}

if(pTipo.equals("ESTORNO")){
  criterioIntegracoes += " and tipoIntegracao = 'ARRECADACOES_ESTORNADAS'"
}else{
  criterioIntegracoes += " and tipoIntegracao != 'ARRECADACOES_ESTORNADAS'"
}

if(pSituacao && pSituacao.contains("EM_HOMOLOGACAO")){
  criterioIntegracoes += " and (situacao in ('${pSituacao.join("', '")}') or situacao is null)"
}else{
  criterioIntegracoes += " and situacao in ('${pSituacao.join("', '")}')"
}

configuracoesOrcamentarias = utilitarios.configuracoesCloud(pExercicioFinal);
idNaturezaReceita = configuracoesOrcamentarias.find{ item -> item.configuracao == "NATUREZA_RECEITA" };
mascaraNaturezaReceita = utilitarios.formatacaoMascara(idNaturezaReceita);

mapIntegracoes = [:]
mapGeral = [:]
mapTributo = [:]

dadosIntegracoesContabeis = fonteIntegracoesContabeis.busca(criterio: criterioIntegracoes, campos: "id, motivoEstorno(id, descricao), convenio(id, descricao, nroConvenio, agenciaBancaria(nroAgencia, digAgencia, banco(id, numero, nome))), dataMovimentacao, tipoIntegracao, tipoLancamentoIntegrados, situacao, identificacaoIntegracao").each{ itemIntegracoesContabeis ->
  
  if(pConvenio && !(itemIntegracoesContabeis.convenio.id in pConvenio)){
    return
  }

  chave = itemIntegracoesContabeis.id
  
  if(!mapIntegracoes[chave]){
    mapIntegracoes[chave] = [
      identificador: itemIntegracoesContabeis.identificacaoIntegracao,
      situacao: itemIntegracoesContabeis.situacao ? getValor(itemIntegracoesContabeis.situacao) : '',
      tipoIntegracao: itemIntegracoesContabeis.tipoIntegracao ? getValor(itemIntegracoesContabeis.tipoIntegracao) : '',
      data: itemIntegracoesContabeis.dataMovimentacao.format("dd/MM/yyyy"),
      tipoLancamentoIntegrado: itemIntegracoesContabeis.tipoLancamentoIntegrados ? getValor(itemIntegracoesContabeis.tipoLancamentoIntegrados) : '',
      convenioNumero: itemIntegracoesContabeis.convenio.nroConvenio,
      convenioDescricao: itemIntegracoesContabeis.convenio.descricao,
      idBanco: itemIntegracoesContabeis.convenio.agenciaBancaria.banco.id,
      banco: itemIntegracoesContabeis.convenio.agenciaBancaria.banco.numero + (itemIntegracoesContabeis.convenio.agenciaBancaria.banco.nome ? " - " + itemIntegracoesContabeis.convenio.agenciaBancaria.banco.nome : ""),
      agencia: itemIntegracoesContabeis.convenio.agenciaBancaria.nroAgencia + (itemIntegracoesContabeis.convenio.agenciaBancaria.digAgencia ? " - " + itemIntegracoesContabeis.convenio.agenciaBancaria.digAgencia : ""),
    ]
  }
}

for(exercicio in pExercicioInicial..pExercicioFinal){
    
  filtroReceitasTributacaoExercicio = "exercicio.ano = $exercicio"

    dadosReceitasTributacaoExercicio = fonteReceitasTributacaoExercicio.busca(criterio: filtroReceitasTributacaoExercicio,campos: "receitaOrcamentaria(natureza(numero, id, descricao)), receitaTributacao(id, descricao, tipo)")
    
    for(itemReceitasTributacaoExercicio in dadosReceitasTributacaoExercicio) {

      chave = [
        receita: itemReceitasTributacaoExercicio.receitaTributacao.descricao,
        tipo: itemReceitasTributacaoExercicio.receitaTributacao.tipo
      ]
      mapTributo[chave] = [
        natureza: utilitarios.formatarCampo(mascaraNaturezaReceita, itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.numero),
        descricao: itemReceitasTributacaoExercicio.receitaOrcamentaria.natureza.descricao,
      ]
      //imprimir itemReceitasTributacaoExercicio
    }
  }

mapIntegracoes.keySet().each{ idIntegracao ->
  
  //criterioDetalhamento = "integracoesContabeis.id in (${idIntegracao.join(', ')})"
  criterioDetalhamento = "integracoesContabeis.id = $idIntegracao"
  
  if(pDataPagamentoInicial){
    criterioDetalhamento += " and pagamento.dataPagamento >= $pDataPagamentoInicial"
  }
  
  if(pDataPagamentoFinal){
    criterioDetalhamento += " and pagamento.dataPagamento <= $pDataPagamentoFinal"
  }
  
  if(pReceita){
    criterioDetalhamento += " and receita.id in (${pReceita.join(', ')})"
  }
  
  listIds = []
  
  dadosIntegracoesContabeisDetalhamentos = fonteIntegracoesContabeisDetalhamentos.busca(campos: "pagamento(id), idIntegracoesContabeis", criterio: criterioDetalhamento).each{ itemIntegracoesContabeisDetalhamentos ->
    
    if(pTipoBaixa != 'TODAS'){
      tipoBaixa = fonteResumido.busca(criterio: "id = $itemIntegracoesContabeisDetalhamentos.pagamento.id", campos: "tipoBaixa").collect{ it.tipoBaixa }[0]
      if(tipoBaixa.valor != pTipoBaixa){
        return
      }  
    }

    valorTributo = 0.0
    valorDesconto = 0.0
    valorDiferenca = 0.0
    
    classificacao = ""
    if(itemIntegracoesContabeisDetalhamentos){
      if(itemIntegracoesContabeisDetalhamentos.receita){
        if(itemIntegracoesContabeisDetalhamentos.receita.classificacao){
          classificacao = itemIntegracoesContabeisDetalhamentos.receita.classificacao.valor
        }
      }
    }
    ehDivida = itemIntegracoesContabeisDetalhamentos.idDivida ? true : false

    idIntegracao = itemIntegracoesContabeisDetalhamentos.idIntegracoesContabeis
    
    if(itemIntegracoesContabeisDetalhamentos.valorTributo > 0 || itemIntegracoesContabeisDetalhamentos.valorDescontoTributo  > 0){ //TRIBUTO
      
      valorDiferenca = itemIntegracoesContabeisDetalhamentos.valorDiferencaTributo
      valorTributo = itemIntegracoesContabeisDetalhamentos.valorTributo + itemIntegracoesContabeisDetalhamentos.valorDescontoTributo + valorDiferenca
      valorDesconto = itemIntegracoesContabeisDetalhamentos.valorDescontoTributo + valorDiferenca
      
      chaveNatureza = [
        receita: itemIntegracoesContabeisDetalhamentos.receita.descricao,
        tipo: ehDivida ? (classificacao.equals("NAO_TRIBUTARIA") ? 'DIVIDA_ATIVA_NAO_TRIBUTARIA' : 'DIVIDA_ATIVA_TRIBUTARIA') : 'TRIBUTO'
      ]
      
      chave = [
        dataPag: itemIntegracoesContabeisDetalhamentos.pagamento.dataPagamento.format("dd/MM/yyyy"),
        banco: mapIntegracoes[idIntegracao].idBanco,
        receita: itemIntegracoesContabeisDetalhamentos.receita.id,
        convenio: mapIntegracoes[idIntegracao].convenioNumero,
        natureza: mapTributo[chaveNatureza]?.natureza ?: "Não vinculado",
        identificadorIntegracao: itemIntegracoesContabeisDetalhamentos.idIntegracoesContabeis,
      ]
      
      insereDadosMap(itemIntegracoesContabeisDetalhamentos, chave, chaveNatureza, idIntegracao, valorTributo, valorDesconto)
    }
    
    if(itemIntegracoesContabeisDetalhamentos.valorJuros > 0 || itemIntegracoesContabeisDetalhamentos.valorDescontoJuros > 0){ //JUROS
      
      valorDiferenca =  itemIntegracoesContabeisDetalhamentos.valorDiferencaJuros
      valorTributo = itemIntegracoesContabeisDetalhamentos.valorJuros + itemIntegracoesContabeisDetalhamentos.valorDescontoJuros + valorDiferenca
      valorDesconto = itemIntegracoesContabeisDetalhamentos.valorDescontoJuros + valorDiferenca
      
      chaveNatureza = [
        receita: itemIntegracoesContabeisDetalhamentos.receita.descricao,
        tipo: ehDivida ? (classificacao.equals("NAO_TRIBUTARIA") ? 'JUROS_DIVIDA_ATIVA_NAO_TRIBUTARIA' : 'JUROS_DIVIDA_ATIVA_TRIBUTARIA') : 'JUROS'
      ]
      
      chave = [
        dataPag: itemIntegracoesContabeisDetalhamentos.pagamento.dataPagamento.format("dd/MM/yyyy"),
        banco: mapIntegracoes[idIntegracao].idBanco,
        receita: itemIntegracoesContabeisDetalhamentos.receita.id,
        convenio: mapIntegracoes[idIntegracao].convenioNumero,
        natureza: mapTributo[chaveNatureza]?.natureza ?: "Não vinculado",
        identificadorIntegracao: itemIntegracoesContabeisDetalhamentos.idIntegracoesContabeis,
      ]
      
      insereDadosMap(itemIntegracoesContabeisDetalhamentos, chave, chaveNatureza, idIntegracao, valorTributo, valorDesconto)
    }
    
    if(itemIntegracoesContabeisDetalhamentos.valorMulta > 0 || itemIntegracoesContabeisDetalhamentos.valorDescontoMulta > 0){ //MULTA
      
      valorDiferenca = itemIntegracoesContabeisDetalhamentos.valorDiferencaMulta
      valorTributo = itemIntegracoesContabeisDetalhamentos.valorMulta + itemIntegracoesContabeisDetalhamentos.valorDescontoMulta + valorDiferenca
      valorDesconto = itemIntegracoesContabeisDetalhamentos.valorDescontoMulta + valorDiferenca
      
      chaveNatureza = [
        receita: itemIntegracoesContabeisDetalhamentos.receita.descricao,
        tipo: ehDivida ? (classificacao.equals("NAO_TRIBUTARIA") ? 'MULTA_DIVIDA_ATIVA_NAO_TRIBUTARIA' : 'MULTA_DIVIDA_ATIVA_TRIBUTARIA') : 'MULTA'
      ]
      
      chave = [
        dataPag: itemIntegracoesContabeisDetalhamentos.pagamento.dataPagamento.format("dd/MM/yyyy"),
        banco: mapIntegracoes[idIntegracao].idBanco,
        receita: itemIntegracoesContabeisDetalhamentos.receita.id,
        convenio: mapIntegracoes[idIntegracao].convenioNumero,
        natureza: mapTributo[chaveNatureza]?.natureza ?: "Não vinculado",
        identificadorIntegracao: itemIntegracoesContabeisDetalhamentos.idIntegracoesContabeis,
      ]
      
      insereDadosMap(itemIntegracoesContabeisDetalhamentos, chave, chaveNatureza, idIntegracao, valorTributo, valorDesconto)
    }
    
    if(itemIntegracoesContabeisDetalhamentos.valorCorrecao > 0 || itemIntegracoesContabeisDetalhamentos.valorDescontoCorrecao > 0){ //CORREÇÃO
      
      valorDiferenca = itemIntegracoesContabeisDetalhamentos.valorDiferencaCorrecao
      valorTributo = itemIntegracoesContabeisDetalhamentos.valorCorrecao + itemIntegracoesContabeisDetalhamentos.valorDescontoCorrecao + valorDiferenca
      valorDesconto = itemIntegracoesContabeisDetalhamentos.valorDescontoCorrecao + valorDiferenca
      
      chaveNatureza = [
        receita: itemIntegracoesContabeisDetalhamentos.receita.descricao,
        tipo: ehDivida ? (classificacao.equals("NAO_TRIBUTARIA") ? 'CORRECAO_DIVIDA_ATIVA_NAO_TRIBUTARIA' : 'CORRECAO_DIVIDA_ATIVA_TRIBUTARIA') : 'CORRECAO'
      ]
      
      chave = [
        dataPag: itemIntegracoesContabeisDetalhamentos.pagamento.dataPagamento.format("dd/MM/yyyy"),
        banco: mapIntegracoes[idIntegracao].idBanco,
        receita: itemIntegracoesContabeisDetalhamentos.receita.id,
        convenio: mapIntegracoes[idIntegracao].convenioNumero,
        natureza: mapTributo[chaveNatureza]?.natureza ?: "Não vinculado",
        identificadorIntegracao: itemIntegracoesContabeisDetalhamentos.idIntegracoesContabeis,
      ]
      
      insereDadosMap(itemIntegracoesContabeisDetalhamentos, chave, chaveNatureza, idIntegracao, valorTributo, valorDesconto)
    }
    
  }
}

def insereDadosMap(itemIntegracoesContabeisDetalhamentos, chave, chaveNatureza, idIntegracao, valorTributo, valorDesconto){
  
  if(!mapGeral[chave]){
      mapGeral[chave] = [
        convenioNumero: mapIntegracoes[idIntegracao].convenioNumero,
        convenioDescricao: mapIntegracoes[idIntegracao].convenioDescricao,
        banco: mapIntegracoes[idIntegracao].banco,
        agencia: mapIntegracoes[idIntegracao].agencia,
        tipoIntegracao: mapIntegracoes[idIntegracao].tipoIntegracao,
        tipoLancamentoIntegrado: mapIntegracoes[idIntegracao].tipoLancamentoIntegrado,
        descricao: mapTributo[chaveNatureza]?.descricao ?: itemIntegracoesContabeisDetalhamentos.receita.abreviatura + ' - ' + itemIntegracoesContabeisDetalhamentos.receita.descricao,
        valorTributo: valorTributo,
        valorDesconto: valorDesconto,
        dataPagamentoSorted: itemIntegracoesContabeisDetalhamentos.pagamento.dataPagamento,
        dataPagamento: itemIntegracoesContabeisDetalhamentos.pagamento.dataPagamento.ano != 1800 ? itemIntegracoesContabeisDetalhamentos.pagamento.dataPagamento.format("dd/MM/yyyy") : "",
        natureza: mapTributo[chaveNatureza]?.natureza ?: "Não vinculado",
        identificadorIntegracao: itemIntegracoesContabeisDetalhamentos.idIntegracoesContabeis
        //dataCredito: itemIntegracoesContabeisDetalhamentos.pagamento.dataCredito.format("dd/MM/yyyy"),
      ]
    }else{
      mapGeral[chave]['valorTributo'] += valorTributo
      mapGeral[chave]['valorDesconto'] += valorDesconto
    }
}

def getValor(dados){ 
  valor = dados.descricao ?: ''
  retornar valor
}

mapGeral = mapGeral.sort{a, b -> a.value.get('identificadorIntegracao') <=> b.value.get('identificadorIntegracao') ?: a.value.get('dataPagamentoSorted') <=> b.value.get('dataPagamentoSorted') ?: a.value.get('banco') <=> b.value.get('banco') ?: a.value.get('agencia') <=> b.value.get('agencia') ?: a.value.get('convenioNumero') <=> b.value.get('convenioNumero')}

mapGeral.each{chave, valor ->
  //imprimir valor
  fonte.inserirLinha(valor)
}

retornar fonte;