/*ARQUIVO PARA GERACAO DO BALANCONT - CI-69014	*/
/*
Escriturar SALDO INICIAL - Informar o 'tipo de migração' CONTA CONTABIL. 
						   Se o tipo_requisicao estiver vazio irá fazer o post ou put. Informando deletar, ira apenas deletar os registros
						   Apos isso, informar para o saldo inicial o 'tipo de migracao' atributo.
Escriturar MESES - informar o 'tipo de migracao' CONTA CONTABIL
				   informar o numero do lançamento (tera que ser criado manualmente).
				   informar o tipo de migracao.
				   Para zerar, apenas executar novamente a fase de CONTA CONTABIL (PUT)
DELETAR - apenas para contas contabeis do saldo inicial e 
*/

componente = importar("componentes_xml_mapa_balancont");

entidade = parametros.entidade?.selecionado?.valor?:"";
exercicio = parametros.exercicio?.valor?:2019;
escriturar = parametros.escriturar?.selecionado?.valor?:"";
numeroLancamento = parametros.numeroLancamento.valor;
tipo_migracao = parametros.tipo_migracao.selecionado.valor;
tipo_requisicao = parametros.tipo_requisicao?.selecionado?.valor?:""

arquivo = parametros.arquivo.valor;
authorization = "Bearer " + parametros.authorization.valor; // api migracao

configuracaoId = componente.getConfiguracaoPlanoContas(entidade, exercicio);

/*DELETAR SALDOS INICIAIS DE CONTA CONTABIL*/
se(escriturar == 'SALDO_INICIAL' && tipo_migracao == 'deletar'){
  /* URL SALDO INICIAL ITEM */
  limit = 100
  offset = 0
  hasNext = true
  //DELETA TODOS OS ITENS DO SALDO INICIAL
  listaSaldo = [:]
  percorrer(enquanto: {hasNext}){
    urlSaldosIniciaisItens = 'https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/saldos-iniciais-itens?limit=$limit&offset=$offset'
    imprimir "URL para deletar: $urlSaldosIniciaisItens"
    requisicaoItem = Http.servico(urlSaldosIniciaisItens);
    requisicaoItem.cabecalho('Authorization', authorization);
    requisicaoItem.cabecalho('Content-Type', "application/json");
    resposta = requisicaoItem.GET().json();
    se(resposta?.content?.content?:nulo){
      percorrer(resposta.content.content){ i ->
        se(i.exercicio == exercicio){
          chave = [id: i.id]
          idIntegracao = i.id
          listaSaldo[chave] = [idIntegracao: idIntegracao, idGerado: i.id, exercicio:i.exercicio]
        }
      }
      offset += limit
      hasNext = resposta.hasNext
    }senao{
      hasNext = false
    }
    
  }
  imprimir "Lista saldo: $listaSaldo"
  listaSaldo.each(){ k, v ->
    conteudo = [
          idIntegracao: (""+v.idIntegracao),
          idGerado: [ id: v.idGerado ],
          content: [exercicio:v.exercicio]
        ]
    resposta = requisicaoItem.DELETE(conteudo, Http.JSON);
    resposta.imprimir();
  }
}

/*SALDOS INICIAIS DE CONTA CONTABIL*/
/*-----------------------------------------------------------------------------------------------------------------------*/
se(escriturar == "SALDO_INICIAL" && tipo_migracao == 'CONTA_CONTABIL'){
  /*GERA O MAPA A PARTIR DO XML*/
  mapaBalancont = componente.getMapaBalancont(arquivo);
  /*MAPA DAS CONTAS CONTABEIS*/
  mapaContasContabeis = componente.getMapaContasContabeisPorMascara(configuracaoId);
  /*MAPA DAS FASES*/
  mapaFase = componente.getMapaFase(exercicio, authorization);
  
  mapaSaldoInicial = componente.getMapaSaldoInicial(exercicio, authorization);
  
  imprimir 'Iniciando Saldo Inicial'
  se(!mapaFase[[id:'SALDO_INICIAL']]){
    suspender("Adicione a fase de início do exercício com o tipo 'Saldo Inicial' para o exercicio $exercicio.")
  }
  
  /* URL SALDO INICIAL ITEM */
  urlSaldosIniciaisItens = 'https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/saldos-iniciais-itens'
  requisicaoItem = Http.servico(urlSaldosIniciaisItens);
  requisicaoItem.cabecalho('Authorization', authorization);
  requisicaoItem.cabecalho('Content-Type', "application/json");
  
  mapaSaldoItens = componente.getSaldoAnterior(exercicio, entidade, configuracaoId, mapaSaldoInicial[[ano: exercicio]].data, mapaSaldoInicial[[ano: exercicio]].data)
  
  mapaBalancont.each{ k, v ->
    tipo = v.NaturezaSaldoInicial == 'D'?'DEBITO':'CREDITO';
    idIntegracao = Datas.hoje().formatar("ddMMyyyyhhmmss")
    saldoInicial = mapaSaldoInicial[[ano: exercicio]]?.id?:0;
    contaContabil = v.CodigoContabil 
    fase = mapaFase[[id:'SALDO_INICIAL']]?.id?:0
    chaveItens = [
      contaContabil:contaContabil,
      tipo: tipo
    ]
    valido = true;
    se(!mapaContasContabeis[[mascara:contaContabil]]){
      valido = false;
      imprimir "Não existe a conta contabil $contaContabil no plano de contas.";
      suspender("Não existe a conta contabil $contaContabil no plano de contas.");
    }
    se(Numeros.numero(""+v.SaldoInicial) == 0){
      valido = false;
      imprimir "Conta contabil $contaContabil está zerada.";
    }
    se(valido){
      se(mapaSaldoItens[chaveItens]){
        imprimir "Conta contabil $contaContabil já foi migrado.";
        se(mapaSaldoItens[chaveItens].saldoAnterior != Numeros.numero(""+v.SaldoInicial)){
          suspender("ERRO: O saldo do balancete dinâmico ("+mapaSaldoItens[chaveItens].saldoAnterior+") está divergente do saldo do xml $v.SaldoInicial) na conta contabil $contaContabil ")
        }
      } senao{
        imprimir "Migrando -> Conta contabil $contaContabil";
        conteudoSaldoInicialItem = [
          idIntegracao: idIntegracao,
          content:[
            exercicio: Numeros.numero(""+exercicio),
            saldoInicial: [id:mapaSaldoInicial[[ano: exercicio]]?.id?:0],
            contaContabil: [id: mapaContasContabeis[[mascara:contaContabil]]?.id?:0], 
            tipo: tipo, 
            valor: Numeros.numero(v.SaldoInicial),
            fase: [id:fase],
            historico:"Saldo inicial"
          ]
        ]
        imprimir "Conteudo saldo item: $conteudoSaldoInicialItem"
        resposta = requisicaoItem.POST(conteudoSaldoInicialItem, Http.JSON);
        resposta.imprimir();
      }
    }
  }
}

/* SE FOR MESES DE JANEIRO A DEZEMBRO DE GERACAO PARA CONTA CONTABIL */
/*-----------------------------------------------------------------------------------------------------------------------*/
se(escriturar != 'SALDO_INICIAL' && tipo_migracao == 'CONTA_CONTABIL'){
  imprimir "Iniciando mes contabil - $escriturar"
  
  se(numeroLancamento <= 0){
    suspender("Informe o número do lançamento.");
  }
  
  /*GERA O MAPA A PARTIR DO XML*/
  mapaBalancont = componente.getMapaBalancont(arquivo);
  /*MAPA DAS CONTAS CONTABEIS*/
  mapaContasContabeis = componente.getMapaContasContabeisPorMascara(configuracaoId);
  
  mes = Numeros.numero(escriturar)
  dataInicial = Datas.data(exercicio, mes, 1)
  dataInicialFormatada = dataInicial.formatar("yyyy-MM-dd")
  
  /*VERIFICA SE EXISTE LANCAMENTOS CONTABEIS DOS MESES */
  url = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/lancamentos-contabeis"
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', authorization);
  
  fonteLancamentosContabeis = Dados.contabilidade.v1.lancamentosContabeis;
  campos = "numero, id, documentoConfiguracaoPlanoContas(exercicio(ano), configuracao(id), id, data), historico"
  filtro = "numero = $numeroLancamento"
  dadosLancamentosContabeis = fonteLancamentosContabeis.busca(criterio: filtro,campos: campos,parametros:["exercicio":exercicio,"entidadeId":entidade,"configuracaoPlanoContasId":configuracaoId], primeiro:true)
  
  idLancamento = 0;
  imprimir "dadosLancamentosContabeis: $dadosLancamentosContabeis"
  se(dadosLancamentosContabeis?.id?:0 > 0){
    idLancamento = dadosLancamentosContabeis?.id?:0;
    url += (""+idLancamento)
  }senao{
    suspender("Não foi encontrado o lançamento contabil no exercício de $exercicio no número $numeroLancamento")
  }
  mapaBalancontItens = [:]
  itensBalancont =  []
  mapaBalancont.each{ k, v ->
    
    se(!mapaContasContabeis[[mascara:v.CodigoContabil]]){
      imprimir "Não existe a conta contabil $contaContabil no plano de contas.";
      suspender("Não existe a conta contabil $contaContabil no plano de contas.");
    }
    
    se(Numeros.numero(""+v.MovimentoDebito) > 0){
      chaveItens = [mascara:v.CodigoContabil,  tipoLancamento: "DEBITO"]
      
      se(mapaBalancontItens[chaveItens]){
        mapaBalancontItens[chaveItens] << [valor: mapaBalancontItens[chaveItens].valor + Numeros.numero(""+v.MovimentoDebito)]
      } senao{
        mapaBalancontItens[chaveItens] = [
          contaContabil: [id: mapaContasContabeis[[mascara:v.CodigoContabil]]?.id?:0],
          tipoLancamento: "DEBITO",
          valor: Numeros.numero(""+v.MovimentoDebito)
        ]
      }
    }
    se(Numeros.numero(""+v.MovimentoCredito) > 0){
      chaveItens = [mascara:v.CodigoContabil,  tipoLancamento: "CREDITO"]
      valor = Numeros.decimal(""+v.MovimentoCredito)
      se(mapaBalancontItens[chaveItens]){
        mapaBalancontItens[chaveItens] << [valor: mapaBalancontItens[chaveItens].valor + Numeros.numero(""+v.MovimentoCredito)]
      } senao{
        mapaBalancontItens[chaveItens] = [
          contaContabil: [id: mapaContasContabeis[[mascara:v.CodigoContabil]]?.id?:0],
          tipoLancamento: "CREDITO",
          valor: Numeros.numero(""+v.MovimentoCredito)
        ]
      }
    }
  }
  mapaBalancontItens.each(){ k, v ->
    itensBalancont << [
      contaContabil: v.contaContabil,
      tipoLancamento: v.tipoLancamento,
      valor: v.valor
    ]
  }
  idIntegracao = Datas.hoje().formatar("ddMMyyyyhhmmss")
  
  conteudo = [
    idIntegracao: idIntegracao,
    idGerado:[id:idLancamento],
    content:[
      exercicio: Numeros.numero(""+exercicio),
      configuracao: [id: configuracaoId],
      data: dataInicialFormatada,
      numero: numeroLancamento,
      itens: itensBalancont
    ]
  ]
  imprimir "Conteudo: $conteudo"
  resposta = requisicao.PUT(conteudo, Http.JSON);
  resposta.imprimir(); 
}

/*MIGRAR INDICADOR DE SUPERAVIT FINANCEIRO*/
/*-----------------------------------------------------------------------------------------------------------------------*/
se(escriturar == "SALDO_INICIAL" && tipo_migracao == 'Atributos'){
  /*GERA O MAPA A PARTIR DO XML*/
  mapaBalancont = componente.getMapaBalancont(arquivo);
  
  mapaSaldoInicialItem = componente.getMapaSaldoInicialItem(authorization, configuracaoId); 
  mapaContasContabeis = componente.getMapaContasContabeisPorMascara(configuracaoId);
  
  fonteConfiguracaoContaCorrenteComponentes = Dados.contabilidade.v1.configuracaoContaCorrenteComponentes;
  campos = "id, componenteDescricao, componente(id, descricao), configuracao(id, descricao, exercicio(ano))"
  criterio = "configuracao.configuracao.id = $configuracaoId and configuracao.descricao = 'Indicador de Superávit Financeiro'"
  dados = fonteConfiguracaoContaCorrenteComponentes.busca(criterio: criterio,campos: campos, primeiro: true)
  
  contaCorrenteId = dados.configuracao.id
  componenteId = dados.componente.id
  
  imprimir "ContaCorrenteID: $contaCorrenteId, componenteId: $componenteId"
  
  url = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/contas-correntes-saldos-iniciais-itens"
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', authorization);
  
  mapaBalancont.each{ k, v ->
    se(!mapaContasContabeis[[mascara:v.CodigoContabil]]){
      imprimir "Não existe a conta contabil $v.CodigoContabil no plano de contas.";
      suspender("Não existe a conta contabil $v.CodigoContabil no plano de contas.");
    }
    //verificar se existe no balancete
    
    se(v.IndicadorSuperavitFinanceiro != "" && Numeros.numero(v.SaldoInicial) > 0){
      tipo = v.NaturezaSaldoInicial == 'D'?'DEBITO':'CREDITO';
      //saldoInicialItemId = mapaSaldoInicialItem[[mascara: (""+v.CodigoContabil), tipo: tipo, ano:exercicio]]?.id?:0
      saldoInicialItemId = mapaSaldoInicialItem[[mascara: (""+v.CodigoContabil), ano:exercicio]]?.id?:0
      //imprimir "$tipo, $v.CodigoContabil"
      
      componente = []
      componente << [componente:[id: componenteId], valor: v.IndicadorSuperavitFinanceiro ]
      conteudo = [
        idIntegracao: Datas.hoje().formatar("yyyyMMddhhmmss"),
        
        content: [
          exercicio: exercicio,
          saldoInicialItem: [id: saldoInicialItemId],
          valor: Numeros.numero(""+v.SaldoInicial),
          contaCorrente: [id: contaCorrenteId], //mapaContasContabeis[[mascara:v.CodigoContabil]].id],
          tipo: tipo,
          componentes: componente
        ]
      ]
      imprimir "Conteudo: $conteudo"
      resposta = requisicao.POST(conteudo, Http.JSON);
      resposta.imprimir();
    }
  }
}

/* SE FOR MESES DE JANEIRO A DEZEMBRO DE GERACAO PARA INDICADOR SUPERAVIT FINANCEIRO */
/*-----------------------------------------------------------------------------------------------------------------------*/
se(escriturar != 'SALDO_INICIAL' && tipo_migracao == 'Atributos'){
  imprimir "Iniciando atributo mes contabil - $escriturar"
  
  se(numeroLancamento <= 0){
    suspender("Informe o número do lançamento.");
  }
  /*GERA O MAPA A PARTIR DO XML*/
  mapaBalancont = componente.getMapaBalancont(arquivo);
  
  mapaContasContabeis = componente.getMapaContasContabeisPorMascara(configuracaoId); 
  mapaLancContItens = componente.getLancContItens(exercicio, entidade, configuracaoId);
  
  fonteConfiguracaoContaCorrenteComponentes = Dados.contabilidade.v1.configuracaoContaCorrenteComponentes;
  campos = "id, componenteDescricao, componente(id, descricao), configuracao(id, descricao, exercicio(ano))"
  criterio = "configuracao.configuracao.id = $configuracaoId and configuracao.descricao = 'Indicador de Superávit Financeiro'"
  dados = fonteConfiguracaoContaCorrenteComponentes.busca(criterio: criterio,campos: campos, primeiro: true)
  
  contaCorrenteId = dados.configuracao.id
  componenteId = dados.componente.id
  
  imprimir "contaCorrenteId: $contaCorrenteId, componenteId: $componenteId"
  
  url = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/contas-correntes-lancamentos-contabeis-itens"
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', authorization);
  
  
  imprimir "Iniciando migração dos atributos."
  mapaBalancont.each{ k, v ->
    se(!mapaContasContabeis[[mascara:v.CodigoContabil]]){
      imprimir "Não existe a conta contabil $v.CodigoContabil no plano de contas.";
      suspender("Não existe a conta contabil $v.CodigoContabil no plano de contas.");
    }
    movimentoCredito = Numeros.numero(""+v.MovimentoCredito);
    movimentoDebito = Numeros.numero(""+v.MovimentoDebito);
    
    se(v.IndicadorSuperavitFinanceiro != ""){
      componente = []
      componente << [componente:[id: componenteId], valor: v.IndicadorSuperavitFinanceiro ]
      se(movimentoCredito > 0){
        conteudo = [
          idIntegracao: Datas.hoje().formatar("yyyyMMddhhmmss"),
          content:[
            exercicio: exercicio,
            lancamentoContabilItem: [id: mapaLancContItens[[mascara: (""+v.CodigoContabil), tipo: 'CREDITO']]?.id?:0],
            contaCorrente: [id: contaCorrenteId],
            tipo: 'CREDITO',
            valor: movimentoCredito,
            componentes: componente
          ]
        ]
        imprimir "Conteudo: $conteudo"
        resposta = requisicao.POST(conteudo, Http.JSON);
        resposta.imprimir();
      } 
      se(movimentoDebito > 0){
        conteudo = [
          idIntegracao: Datas.hoje().formatar("yyyyMMddhhmmss"),
          content:[
            exercicio: exercicio,
            lancamentoContabilItem: [id: mapaLancContItens[[mascara: (""+v.CodigoContabil), tipo: 'DEBITO']]?.id?:0],
            contaCorrente: [id: contaCorrenteId],
            tipo: 'DEBITO',
            valor: movimentoDebito,
            componentes: componente
          ]
        ]
        imprimir "Conteudo: $conteudo"
        resposta = requisicao.POST(conteudo, Http.JSON);
        resposta.imprimir();
      }
    }
  }
}