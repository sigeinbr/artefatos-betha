// fonte criada por Isabeli Rosana Reik - Criciúma
// CON-146039 - correção do campo 'situacao' em RetencaoDespesaExtra e otimização de desempenho

//------------------------------ parâmetros e esquema -----------------------------------------------------------

p_entidade = parametros.entidade.selecionado.valor?:nulo
p_dataInicial = parametros.dataInicial?.valor?:nulo
p_dataFinal = parametros.dataFinal?.valor?:nulo
p_credor = parametros.credor.selecionados.valor?:nulo
p_recurso = parametros.recurso.selecionados.valor?:nulo
p_tipo = parametros.p_tipo.selecionado.valor?:nulo
p_marcador = parametros.p_marcador.selecionados.valor?:nulo

//Esquema de impressão do relatório
esquema=[
  nro:Esquema.numero,
  valor:Esquema.numero,
  especificacao:Esquema.caracter,
  data:Esquema.caracter,
  processoLicitatorio:Esquema.caracter,
  contratacao:Esquema.caracter,
  solicitacaoFornecimento:Esquema.caracter,
  nroRecurso:Esquema.caracter ,
  idRecurso:Esquema.numero,
  descRecurso:Esquema.caracter,
  dataVencimento:Esquema.caracter,
  dataVencimentoOrdenacao:Esquema.data,
  retencao:Esquema.numero,
  anulacao:Esquema.numero,
  credor:Esquema.caracter,
  tipo:Esquema.caracter,
  recursoFiltro:Esquema.caracter,
  nroEmpenho:Esquema.caracter,
  liquidacao: Esquema.numero
]

//Declara saída do relatório no esquema definido anteriormente
fonte = Dados.dinamico.v2.novo(esquema);


//------------------------------ montagem dos dados ------------------------------------------------------------

listaCredores = nulo
listaRecurso = nulo
controle = 0

//Tamanho dos lotes usados nos filtros "id in (...)"
TAMANHO_LOTE = 500

//Prepara Parametros do credor
if(p_credor!=nulo){
  percorrer(p_credor){
    if(controle==0){
      listaCredores=item
      controle=1
    }else{
      listaCredores=listaCredores+","+item
    }
  }
}

//Prepara Parametros do recurso
controle=0
if(p_recurso!=nulo){
  percorrer(p_recurso){
    if(controle==0){
      listaRecurso=","+item+","
      controle=1
    }else{
      listaRecurso=listaRecurso+item+","
    }
  }
}

//Trata data inicial e final nula, ou formata a data informada para comparação no filtro da fonte
if(p_dataInicial==nulo){
  p_dataInicial='1908-01-01'
}else{
  p_dataInicial=p_dataInicial.formatar('yyyy-MM-dd')
}

if(p_dataFinal==nulo){
  p_dataFinal='2099-01-01'
}else{
  p_dataFinal=p_dataFinal.formatar('yyyy-MM-dd')
}



//Declara mapas para Emepnhos/liquidações
mapaProcessoContratacao=[:]
mapaVencimentos=[:]
mapaAnulacoesLiquidacoesEmpenhos=[:]
mapaRetencaoEmpenhosLiquidacoes=[:]
mapaLiquidacoes=[:]
mapaAnulacaoRetencaoLiquidacao=[:]
mapaPagamentoLiquidacao=[:]

//Declara mapas para despesas extras
mapaDespesasExtras=[:]
mapaAnulacoesDespesasExtras=[:]
mapaRetencoesDespesasExtras=[:]
mapaRecursosDespesasExtras=[:]

//Ids usados para restringir as buscas às liquidações/empenhos com vencimento no período
idsLiquidacoes=[]
idsEmpenhos=[]



//--------------------------------------------------------Despesas Extras

fonteDespesasExtras = Dados.contabilidade.v1.despesasExtras;
filtroDespesasExtras = "entidade.id = $p_entidade and dataVencimento >= $p_dataInicial and  dataVencimento <= $p_dataFinal and paga=false"
dadosDespesasExtras = fonteDespesasExtras.busca(criterio:filtroDespesasExtras, campos: "credor(nome), exercicio(ano), data, dataVencimento, situacao, proprietario, paga, entidade(id), valor,  numeroCadastro(numero), baixa.contaBancariaEntidade.marcadores")

percorrer (dadosDespesasExtras) { itemDespesasExtras ->
  if(p_marcador){
    percorrer (p_marcador){ itemMarcador ->
      se(itemDespesasExtras.baixa.contaBancariaEntidade.marcadores == itemMarcador){

        chaveNumeroDespesa=itemDespesasExtras.numeroCadastro.numero.toString()
        chaveAnoDespesa=itemDespesasExtras.exercicio.ano.toString()

        if(itemDespesasExtras.situacao=='FECHADA'){
          if(!mapaDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){
            mapaDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]=[nroDespesa:itemDespesasExtras.numeroCadastro.numero,
                                                                    vlrDespesa:itemDespesasExtras.valor,
                                                                    nomeCredor:itemDespesasExtras.credor.nome,
                                                                    dataVencimento:itemDespesasExtras.dataVencimento]
          }
        }
      }
    }
  }else{
    chaveNumeroDespesa=itemDespesasExtras.numeroCadastro.numero.toString()
    chaveAnoDespesa=itemDespesasExtras.exercicio.ano.toString()

    if(itemDespesasExtras.situacao=='FECHADA'){
      if(!mapaDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){
        mapaDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]=[nroDespesa:itemDespesasExtras.numeroCadastro.numero,
                                                                vlrDespesa:itemDespesasExtras.valor,
                                                                nomeCredor:itemDespesasExtras.credor.nome,
                                                                dataVencimento:itemDespesasExtras.dataVencimento]
      }
    }
  }
}



fonteDespesasExtras = Dados.contabilidade.v1.recursos.classificacoesDespesasExtras;
filtroDespesasExtras = "classificacaoDespesaExtra.despesaExtra.entidade.id =  $p_entidade and classificacaoDespesaExtra.despesaExtra.dataVencimento >= $p_dataInicial and  classificacaoDespesaExtra.despesaExtra.dataVencimento <= $p_dataFinal"
dadosDespesasExtras = fonteDespesasExtras.busca(criterio: filtroDespesasExtras,campos: "classificacaoDespesaExtra(despesaExtra(dataVencimento, situacao, numeroCadastro(numero), exercicio(ano))), recursoVinculo(recurso(descricao,numero,id)), recursoVinculo.recurso.marcadores")

percorrer (dadosDespesasExtras) { itemDespesasExtras ->
  if(p_marcador){
    percorrer (p_marcador){ itemMarcador ->
      se(itemDespesasExtras.recursoVinculo.recurso.marcadores == itemMarcador){

        chaveNumeroDespesa=itemDespesasExtras.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero.toString()
        chaveAnoDespesa=itemDespesasExtras.classificacaoDespesaExtra.despesaExtra.exercicio.ano.toString()

        if(itemDespesasExtras.classificacaoDespesaExtra.despesaExtra.situacao=='FECHADA'){
          if(mapaDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){
            mapaRecursosDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]=[nomeRecurso: itemDespesasExtras.recursoVinculo.recurso.descricao,
                                                                            nroRecurso: itemDespesasExtras.recursoVinculo.recurso.numero,
                                                                            idRecurso:itemDespesasExtras.recursoVinculo.recurso.id]
          }
        }
      }
    }
  }else{
    chaveNumeroDespesa=itemDespesasExtras.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero.toString()
    chaveAnoDespesa=itemDespesasExtras.classificacaoDespesaExtra.despesaExtra.exercicio.ano.toString()

    if(itemDespesasExtras.classificacaoDespesaExtra.despesaExtra.situacao=='FECHADA'){
      if(mapaDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){
        mapaRecursosDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]=[nomeRecurso: itemDespesasExtras.recursoVinculo.recurso.descricao,
                                                                        nroRecurso: itemDespesasExtras.recursoVinculo.recurso.numero,
                                                                        idRecurso:itemDespesasExtras.recursoVinculo.recurso.id]
      }
    }
  }
}



fonteDespesasExtras = Dados.contabilidade.v1.anulacoes.despesasExtras;
filtroDespesasExtras = "anulacao.entidade.id = $p_entidade and despesaExtra.dataVencimento >= $p_dataInicial and  despesaExtra.dataVencimento <= $p_dataFinal"
dadosDespesasExtras = fonteDespesasExtras.busca(criterio: filtroDespesasExtras,campos: "despesaExtra(numeroCadastro(numero),situacao, exercicio(ano)), anulacao(valor), despesaExtra.baixa.contaBancariaEntidade.marcadores")

percorrer (dadosDespesasExtras) { itemDespesasExtras ->
  if(p_marcador){
    percorrer (p_marcador){ itemMarcador ->
      se(itemDespesasExtras.despesaExtra.baixa.contaBancariaEntidade.marcadores == itemMarcador){

        chaveNumeroDespesa=itemDespesasExtras.despesaExtra.numeroCadastro.numero.toString()
        chaveAnoDespesa=itemDespesasExtras.despesaExtra.exercicio.ano.toString()
        if(itemDespesasExtras.despesaExtra.situacao=='FECHADA'){
          if(mapaDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){
            if(!mapaAnulacoesDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){
              mapaAnulacoesDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]=[[vlrAnulacao: itemDespesasExtras.anulacao.valor]]
            }else{
              mapaAnulacoesDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]<<[vlrAnulacao: itemDespesasExtras.anulacao.valor]
            }
          }
        }
      }
    }
  }else{
    chaveNumeroDespesa=itemDespesasExtras.despesaExtra.numeroCadastro.numero.toString()
    chaveAnoDespesa=itemDespesasExtras.despesaExtra.exercicio.ano.toString()
    if(itemDespesasExtras.despesaExtra.situacao=='FECHADA'){
      if(mapaDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){
        if(!mapaAnulacoesDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){
          mapaAnulacoesDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]=[[vlrAnulacao: itemDespesasExtras.anulacao.valor]]
        }else{
          mapaAnulacoesDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]<<[vlrAnulacao: itemDespesasExtras.anulacao.valor]
        }
      }
    }
  }
}



// CON-146039: 'situacao' não existe em RetencaoDespesaExtra -> lido de despesaExtra.situacao.
// O mapa passa a ser indexado pela despesa (antes era sobrescrito a cada registro) e o valor
// considerado é o da retenção (retencaoVinculo.valor), e não o valor total da despesa.
fonteDespesasExtras = Dados.contabilidade.v1.retencoes.despesasExtras;
filtroDespesasExtras = "despesaExtra.entidade.id = $p_entidade and despesaExtra.dataVencimento >= $p_dataInicial and  despesaExtra.dataVencimento <= $p_dataFinal"
dadosDespesasExtras = fonteDespesasExtras.busca(criterio: filtroDespesasExtras,campos: "despesaExtra(numeroCadastro(numero), exercicio(ano), valor, situacao), retencaoVinculo(valor), retencaoVinculo.retencaoExercicio.receita.marcadores, despesaExtra.baixa.contaBancariaEntidade.marcadores")

percorrer (dadosDespesasExtras) { itemDespesasExtras ->
  considerar = false
  if(p_marcador){
    percorrer (p_marcador){ itemMarcador ->
      se(itemDespesasExtras.retencaoVinculo.retencaoExercicio.receita.marcadores == itemMarcador || itemDespesasExtras.despesaExtra.baixa.contaBancariaEntidade.marcadores == itemMarcador){
        considerar = true
      }
    }
  }else{
    considerar = true
  }

  if(considerar && itemDespesasExtras.despesaExtra.situacao=='FECHADA'){
    chaveNumeroDespesa=itemDespesasExtras.despesaExtra.numeroCadastro.numero.toString()
    chaveAnoDespesa=itemDespesasExtras.despesaExtra.exercicio.ano.toString()

    if(mapaDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){
      if(!mapaRetencoesDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]){
        mapaRetencoesDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]=[[vlrRetencao:itemDespesasExtras.retencaoVinculo.valor]]
      }else{
        mapaRetencoesDespesasExtras[chaveNumeroDespesa,chaveAnoDespesa]<<[vlrRetencao:itemDespesasExtras.retencaoVinculo.valor]
      }
    }
  }
}



//------------------------------------------------------LIQUIDACOES DOS EMPENHOS

// CON-146039: removidas duas buscas em contabilidade.v1.vencimentos SEM critério (uma delas trazendo
// dezenas de campos 'marcadores'), cujo resultado não era utilizado. Eram a causa do tempo limite.

fonteVencimentos = Dados.contabilidade.v1.vencimentos;
filtroVencimentos="entidade.id = $p_entidade and vencimento.data <= $p_dataFinal and vencimento.data >= $p_dataInicial  "
// CON-146039: busca reduzida ao mínimo necessário. Removidos vinculoOrigem (não utilizado, junção pesada),
// campos de empenho/liquidação não utilizados e o campo duplicado vencimento.data.
// empenho.marcadores (coleção) só é solicitado quando há filtro de marcador.
camposVencimentos = "valor, vencimento(data), empenho(id), liquidacao(id)"
if(p_marcador){
  camposVencimentos = camposVencimentos + ", empenho.marcadores"
}
dadosVencimentos = fonteVencimentos.busca(criterio:filtroVencimentos, campos: camposVencimentos)

percorrer (dadosVencimentos) { itemVencimentos ->
  // vencimentos sem liquidação não entram no relatório
  if(itemVencimentos.liquidacao?.id){
    considerar = false
    if(p_marcador){
      percorrer (p_marcador){ itemMarcador ->
        se(itemVencimentos.empenho.marcadores == itemMarcador){
          considerar = true
        }
      }
    }else{
      considerar = true
    }

    if(considerar){
      // CON-146039: antes usava 'item.liquidacao.id' (variável inexistente nesse laço)
      chaveLiquidacao=itemVencimentos.liquidacao.id.toString()

      if(!mapaLiquidacoes[chaveLiquidacao]){
        mapaLiquidacoes[chaveLiquidacao]=[[dataVencimento:itemVencimentos.vencimento.data,
                                           vlr:itemVencimentos.valor]]
        idsLiquidacoes << itemVencimentos.liquidacao.id
      }else{
        mapaLiquidacoes[chaveLiquidacao]<<[dataVencimento:itemVencimentos.vencimento.data,
                                           vlr:itemVencimentos.valor]
      }

      if(itemVencimentos.empenho?.id && !idsEmpenhos.contains(itemVencimentos.empenho.id)){
        idsEmpenhos << itemVencimentos.empenho.id
      }
    }
  }
}

// Lotes de ids para restringir as buscas seguintes apenas ao que tem vencimento no período
lotesLiquidacoes = idsLiquidacoes.collate(TAMANHO_LOTE)
lotesEmpenhos = idsEmpenhos.collate(TAMANHO_LOTE)

imprimir "Liquidações com vencimento no período: " + idsLiquidacoes.size()
imprimir "Empenhos com vencimento no período: " + idsEmpenhos.size()



fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;
percorrer (lotesLiquidacoes) { loteLiquidacoes ->
  criterioLiquidacoesEmpenhos="entidade.id = $p_entidade and id in (${loteLiquidacoes.join(',')})"
  dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(criterio: criterioLiquidacoesEmpenhos, campos: "id, empenho(numero, exercicio(ano), numeroCadastro(numero)), numeroCadastro(numero)")

  percorrer (dadosLiquidacoesEmpenhos) { itemLiquidacoesEmpenhos ->
    considerar = false
    if(p_marcador){
      percorrer (p_marcador){ itemMarcador ->
        se(itemLiquidacoesEmpenhos.empenho.marcadores == itemMarcador || itemLiquidacoesEmpenhos.empenho.empenhoPrincipal.marcadores == itemMarcador){
          considerar = true
        }
      }
    }else{
      considerar = true
    }

    chaveLiquidacao=itemLiquidacoesEmpenhos.id.toString()

    if(considerar && mapaLiquidacoes[chaveLiquidacao]){
      percorrer(mapaLiquidacoes[chaveLiquidacao]){liquida ->
        if(!mapaVencimentos[chaveLiquidacao]){
          mapaVencimentos[chaveLiquidacao]=[[dataVencimento:liquida.dataVencimento,
                                             nroLiquidacao:itemLiquidacoesEmpenhos.numeroCadastro.numero,
                                             vlr:liquida.vlr]]
        }else {
          mapaVencimentos[chaveLiquidacao]<<[dataVencimento:liquida.dataVencimento,
                                             nroLiquidacao:itemLiquidacoesEmpenhos.numeroCadastro.numero,
                                             vlr:liquida.vlr]
        }
      }
    }
  }
}



fonteEmpenhos = Dados.contabilidade.v1.retencoes.liquidacoes;
percorrer (lotesLiquidacoes) { loteLiquidacoes ->
  filtroRetencoesLiquidacoes="liquidacao.entidade.id=$p_entidade and liquidacao.id in (${loteLiquidacoes.join(',')})"
  dadosEmpenhos = fonteEmpenhos.busca(criterio:filtroRetencoesLiquidacoes, campos: "liquidacao(empenho(exercicio(ano),numero,id),id,data), retencaoVinculo(valor)")

  percorrer (dadosEmpenhos) { itemEmpenhos ->
    considerar = false
    if(p_marcador){
      percorrer (p_marcador){ itemMarcador ->
        se(itemEmpenhos.liquidacao.empenho.marcadores == itemMarcador || itemEmpenhos.liquidacao.emLiquidacao.empenho.marcadores == itemMarcador){
          considerar = true
        }
      }
    }else{
      considerar = true
    }

    chaveLiquidacao=itemEmpenhos.liquidacao.id.toString()

    if(considerar && mapaLiquidacoes[chaveLiquidacao]){
      if(!mapaRetencaoEmpenhosLiquidacoes[chaveLiquidacao]){
        mapaRetencaoEmpenhosLiquidacoes[chaveLiquidacao]=[[dataLiquidacao:itemEmpenhos.liquidacao.data,
                                                           vlrRetencao:itemEmpenhos.retencaoVinculo.valor]]
      }else{
        mapaRetencaoEmpenhosLiquidacoes[chaveLiquidacao]<<[dataLiquidacao:itemEmpenhos.liquidacao.data,
                                                           vlrRetencao:itemEmpenhos.retencaoVinculo.valor]
      }
    }
  }
}



fonteLiquidacoes = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes;
percorrer (lotesLiquidacoes) { loteLiquidacoes ->
  filtroLiquidacoes = "anulacao.entidade.id = $p_entidade and anulacao.liquidacao.id in (${loteLiquidacoes.join(',')})"
  dadosLiquidacoes = fonteLiquidacoes.busca(criterio: filtroLiquidacoes, campos: "anulacao(liquidacao(id)), retencaoVinculo(valor)")

  percorrer (dadosLiquidacoes) { itemLiquidacoes ->
    considerar = false
    if(p_marcador){
      percorrer (p_marcador){ itemMarcador ->
        se(itemLiquidacoes.retencaoVinculo.retencaoExercicio.receita.marcadores == itemMarcador || itemLiquidacoes.anulacao.liquidacao.empenho.marcadores == itemMarcador){
          considerar = true
        }
      }
    }else{
      considerar = true
    }

    if(considerar){
      chaveIdLiquidacoes= itemLiquidacoes.anulacao.liquidacao.id.toString()

      if(!mapaAnulacaoRetencaoLiquidacao[chaveIdLiquidacoes]){
        mapaAnulacaoRetencaoLiquidacao[chaveIdLiquidacoes]=[[ vlrAnulacaoRetencao:itemLiquidacoes.retencaoVinculo.valor]]
      }else{
        mapaAnulacaoRetencaoLiquidacao[chaveIdLiquidacoes]<<[vlrAnulacaoRetencao:itemLiquidacoes.retencaoVinculo.valor]
      }
    }
  }
}



fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos;
percorrer (lotesLiquidacoes) { loteLiquidacoes ->
  filtroLiquidacoesEmpenhos = "anulacao.entidade.id = $p_entidade and liquidacao.id in (${loteLiquidacoes.join(',')})"
  dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(criterio: filtroLiquidacoesEmpenhos,campos: "anulacao(valor), liquidacao(data,id, empenho(numero, exercicio(ano)))")

  percorrer (dadosLiquidacoesEmpenhos) { itemLiquidacoesEmpenhos ->
    considerar = false
    if(p_marcador){
      percorrer (p_marcador){ itemMarcador ->
        se(itemLiquidacoesEmpenhos.liquidacao.empenho.marcadores == itemMarcador){
          considerar = true
        }
      }
    }else{
      considerar = true
    }

    chaveLiquidacao=itemLiquidacoesEmpenhos.liquidacao.id.toString()

    if(considerar && mapaLiquidacoes[chaveLiquidacao]){
      if(!mapaAnulacoesLiquidacoesEmpenhos[chaveLiquidacao]){
        mapaAnulacoesLiquidacoesEmpenhos[chaveLiquidacao]=[[vlrAnulacao: itemLiquidacoesEmpenhos.anulacao.valor,
                                                            dataAnulacao: itemLiquidacoesEmpenhos.liquidacao.data]]
      }else{
        mapaAnulacoesLiquidacoesEmpenhos[chaveLiquidacao]<<[vlrAnulacao: itemLiquidacoesEmpenhos.anulacao.valor,
                                                            dataAnulacao: itemLiquidacoesEmpenhos.liquidacao.data]
      }
    }
  }
}



fonteEmpenhos = Dados.contabilidade.v1.empenhos;
percorrer (lotesEmpenhos) { loteEmpenhos ->
  criterioEmpenhos="entidade.id=$p_entidade and id in (${loteEmpenhos.join(',')})"
  dadosEmpenhos= fonteEmpenhos.busca(criterio:criterioEmpenhos,campos: " processoAdministrativo(numeroProcesso, anoProcesso,contrato(numeroContratacao, anoContratacao, id, numeroSolicitacaoFornecimento, anoSolicitacaoFornecimento)), contrato(id, numeroContratacao, anoContratacao), numero, anoFinal, recursoVinculo(recurso(numero,descricao,id)), exercicio(ano)")

  percorrer (dadosEmpenhos) { itemEmpenhos ->
    considerar = false
    if(p_marcador){
      percorrer (p_marcador){ itemMarcador ->
        se(itemEmpenhos.marcadores == itemMarcador){
          considerar = true
        }
      }
    }else{
      considerar = true
    }

    if(considerar){
      chaveNumeroEmpenho=itemEmpenhos.numero.toString()
      chaveAnoEmpenho=itemEmpenhos.exercicio.ano.toString()

      mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho]=[nroProcesso:itemEmpenhos.processoAdministrativo.numeroProcesso,
                                                                   anoProcesso:itemEmpenhos.processoAdministrativo.anoProcesso,
                                                                   nroContratacao:itemEmpenhos.processoAdministrativo.contrato.numeroContratacao,
                                                                   anoContratacao:itemEmpenhos.processoAdministrativo.contrato.anoContratacao,
                                                                   idContratacao:itemEmpenhos.processoAdministrativo.contrato.id,
                                                                   nroRecurso:itemEmpenhos.recursoVinculo.recurso.numero,
                                                                   descRecurso:itemEmpenhos.recursoVinculo.recurso.descricao,
                                                                   nroSolicitacao:itemEmpenhos.processoAdministrativo.contrato.numeroSolicitacaoFornecimento,
                                                                   anoSolicitacao:itemEmpenhos.processoAdministrativo.contrato.anoSolicitacaoFornecimento,
                                                                   idRecurso:itemEmpenhos.recursoVinculo.recurso.id]
    }
  }
}



// data de pagamento
// CON-146039: antes buscava TODOS os vínculos de pagamento da base (sem critério algum)
fontePagamentosVinculosLiquidacoes = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
percorrer (lotesLiquidacoes) { loteLiquidacoes ->
  filtroPagamentos = "liquidacao.id in (${loteLiquidacoes.join(',')})"
  dadosPagamentosVinculosLiquidacoes = fontePagamentosVinculosLiquidacoes.busca(criterio: filtroPagamentos, campos: "pagamento(valorTotalPagamento), valor, liquidacao(valor, id), pagamento.data")

  percorrer (dadosPagamentosVinculosLiquidacoes) { itemPagamentosVinculosLiquidacoes ->
    considerar = false
    if(p_marcador){
      percorrer (p_marcador){ itemMarcador ->
        se(itemPagamentosVinculosLiquidacoes.liquidacao.empenho.marcadores == itemMarcador){
          considerar = true
        }
      }
    }else{
      considerar = true
    }

    if(considerar){
      chaveIdLiquidacao=itemPagamentosVinculosLiquidacoes.liquidacao.id.toString()
      if(!mapaPagamentoLiquidacao[chaveIdLiquidacao]){
        mapaPagamentoLiquidacao[chaveIdLiquidacao]=[['vlrPago':itemPagamentosVinculosLiquidacoes.pagamento.valorTotalPagamento]]
      }else{
        mapaPagamentoLiquidacao[chaveIdLiquidacao]<<['vlrPago':itemPagamentosVinculosLiquidacoes.pagamento.valorTotalPagamento]
      }
    }
  }
}



fonteVencimentosDetalhamentosDocumentosPagaveis = Dados.contabilidade.v1.vencimentosDetalhamentosDocumentosPagaveis;
filtroVencimentosDetalhamentosDocumentosPagaveis = "entidade.id = $p_entidade"

if(p_credor!=nulo){
  filtroVencimentosDetalhamentosDocumentosPagaveis=filtroVencimentosDetalhamentosDocumentosPagaveis+ " and detalhamento.documento.credor.id in ($listaCredores)"
}

dadosVencimentosDetalhamentosDocumentosPagaveis = fonteVencimentosDetalhamentosDocumentosPagaveis.busca(criterio: filtroVencimentosDetalhamentosDocumentosPagaveis, campos: "detalhamento(documento(tipoDocumento, numero, id, idOrigem, numeroSubdocumento,especificacao,data, exercicio(ano), credor(nome)), valor, tipoDespesaExtra, data, idOrigemDetalhamento), data, entidade(id), detalhamento.documento.credor.id")

percorrer (dadosVencimentosDetalhamentosDocumentosPagaveis) { itemVencimentosDetalhamentosDocumentosPagaveis ->
  processo=nulo
  contrato=nulo
  solicitacao=nulo
  totalRetencao=0
  totalAnulacao=0
  totalPagoLiquidacao=0
  totalAnulacaoRetencao=0
  tipo=itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.tipoDocumento.toString()

  chaveNumeroEmpenho=itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.numero.toString()
  chaveAnoEmpenho=itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.exercicio.ano.toString()
  chaveIdLiquidacao=itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.idOrigemDetalhamento.toString()

  // CON-146039: parênteses corrigidos. Antes, com p_tipo = TODOS, o bloco de empenho rodava também
  // para despesas extras (e vice-versa), misturando totais entre documentos de tipos diferentes.
  if(tipo=="EMPENHO" && (p_tipo == "EMPENHO" || p_tipo == "TODOS")){

    se(mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho]){
      se(mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].nroProcesso!=nulo){
        processo=mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].nroProcesso +"/" + mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].anoProcesso
      }
      se(mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].nroContratacao!=nulo){
        contrato=mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].nroContratacao +"/" + mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].anoContratacao
      }
      se(mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].nroSolicitacao!=nulo){
        solicitacao=mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].nroSolicitacao +"/"+ mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho].anoSolicitacao
      }
    }
    if(mapaRetencaoEmpenhosLiquidacoes[chaveIdLiquidacao]){
      percorrer(mapaRetencaoEmpenhosLiquidacoes[chaveIdLiquidacao]){ itemRetencoes->
        totalRetencao= totalRetencao+itemRetencoes.vlrRetencao
      }
    }

    if(mapaAnulacaoRetencaoLiquidacao[chaveIdLiquidacao]){
      percorrer(mapaAnulacaoRetencaoLiquidacao[chaveIdLiquidacao]){ itemAnulacoesRetencoes->
        totalAnulacaoRetencao= totalAnulacaoRetencao+itemAnulacoesRetencoes.vlrAnulacaoRetencao
      }
    }

    if(mapaAnulacoesLiquidacoesEmpenhos[chaveIdLiquidacao]){
      percorrer(mapaAnulacoesLiquidacoesEmpenhos[chaveIdLiquidacao]){ itemAnulacoes->
        totalAnulacao= totalAnulacao+itemAnulacoes.vlrAnulacao
      }
    }

    if(mapaPagamentoLiquidacao[chaveIdLiquidacao]){
      percorrer( mapaPagamentoLiquidacao[chaveIdLiquidacao]){ itemLiquidacoes->
        totalPagoLiquidacao= totalPagoLiquidacao+itemLiquidacoes.vlrPago
      }
    }

    totalRetencao=totalRetencao-totalAnulacaoRetencao

    if(mapaVencimentos[chaveIdLiquidacao]){
      percorrer(mapaVencimentos[chaveIdLiquidacao]){ vencimentos->
        fonte.inserirLinha(nro:vencimentos.nroLiquidacao,
                           nroEmpenho:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.numero,
                           valor:vencimentos.vlr-totalPagoLiquidacao,
                           especificacao:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.especificacao,
                           data:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.data.formatar('dd/MM/yyyy'),
                           processoLicitatorio:processo,
                           contratacao:contrato,
                           solicitacaoFornecimento:solicitacao,
                           nroRecurso:mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho]?.nroRecurso?:nulo,
                           descRecurso:mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho]?.descRecurso?:nulo,
                           idRecurso:mapaProcessoContratacao[chaveNumeroEmpenho,chaveAnoEmpenho]?.idRecurso?:nulo,
                           dataVencimento:vencimentos.dataVencimento.formatar("dd/MM/yyyy"),
                           dataVencimentoOrdenacao:vencimentos.dataVencimento,
                           retencao:totalRetencao,
                           anulacao:totalAnulacao,
                           credor:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.credor.nome,
                           tipo:'Empenho',
                           recursoFiltro:listaRecurso,
                           liquidacao:(vencimentos.vlr-totalPagoLiquidacao - totalAnulacao) - totalRetencao
                          )
      }
    }
  }

  if(tipo=="DESPESA_EXTRA" && (p_tipo == "DESPESA_EXTRA" || p_tipo == "TODOS")){
    if(mapaDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho]){

      if(mapaAnulacoesDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho]){
        percorrer(mapaAnulacoesDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho]){ itemAnulacoes->
          totalAnulacao= totalAnulacao+itemAnulacoes.vlrAnulacao
        }
      }

      // CON-146039: retenções da despesa extra passam a ser somadas (antes o mapa era montado mas nunca lido)
      if(mapaRetencoesDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho]){
        percorrer(mapaRetencoesDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho]){ itemRetencoes->
          totalRetencao= totalRetencao+itemRetencoes.vlrRetencao
        }
      }

      fonte.inserirLinha(nro:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.numero,
                         nroEmpenho:nulo,
                         valor:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.valor,
                         especificacao:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.especificacao,
                         data:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.data.formatar('dd/MM/yyyy'),
                         processoLicitatorio:nulo,
                         contratacao:nulo,
                         solicitacaoFornecimento:nulo,
                         nroRecurso: mapaRecursosDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho]?.nroRecurso?:nulo,
                         descRecurso:mapaRecursosDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho]?.nomeRecurso?:nulo,
                         idRecurso:mapaRecursosDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho]?.idRecurso?:nulo,
                         dataVencimento: mapaDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho].dataVencimento.formatar('dd/MM/yyyy'),
                         dataVencimentoOrdenacao:mapaDespesasExtras[chaveNumeroEmpenho,chaveAnoEmpenho].dataVencimento,
                         retencao:totalRetencao,
                         anulacao:totalAnulacao,
                         credor:itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.documento.credor.nome,
                         tipo:'Despesa extra',
                         recursoFiltro:listaRecurso,
                         liquidacao: (itemVencimentosDetalhamentosDocumentosPagaveis.detalhamento.valor - totalAnulacao) - totalRetencao
                        )
    }
  }
}


retornar fonte