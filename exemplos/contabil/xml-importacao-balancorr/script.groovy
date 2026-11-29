componenteBalancont = importar("componentes_xml_mapa_balancont");
componente = importar("componentes_xml_mapa_balancorr");


entidade = parametros.entidade.selecionado.valor;
exercicio = parametros.exercicio.valor;
arquivo = parametros.arquivo?.valor?:"";
escriturar = parametros.escriturar.selecionado.valor;
tipo_migracao = parametros.tipo_migracao.selecionado.valor;
numeroLancamento = parametros.numeroLancamento?.valor?:0;
authorization = "Bearer " + parametros.authorization.valor?:"";

//authorization = "Bearer <REDIGIDO>"; // api migracao

/*MAPA DO BALANCORR*/
configPlanoContasId = componente.getConfiguracaoPlanoContas(entidade, exercicio);


/*BUSCAR DA FONTE OS CONTAS CORRENTES E OS COMPONENTES PELA DESCRICAO E ID*/

/* MIGRAR OS ATRIBUTOS DO SALDO INICIAL - OK */
se(escriturar == "SALDO_INICIAL" && tipo_migracao == "Atributo"){
  mapaBalancorr = componente.getMapaBalancorr(arquivo);
  mapaSaldoInicialItem = componenteBalancont.getMapaSaldoInicialItem(authorization, configPlanoContasId);
  mapaContaCorrente = componente.getMapaContaCorrente(entidade, exercicio, configPlanoContasId);
  mapaComponentes = componente.getMapaComponentes(configPlanoContasId);
  //para gerar no saldo inicial
  url = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/contas-correntes-saldos-iniciais-itens"
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', authorization);
  mapaBalancorr.each(){ k, v ->
    valido = true;
    se(Numeros.numero(""+v.SaldoInicial) <= 0){
      valido = false;
    } 
    
    se(valido){
      imprimir "Valido: $k"
      idTabContaCorrente = k.IdentificacaoTabelaContaCorrente;
      tipo = v.NaturezaSaldoInicial == 'C'? 'CREDITO' : 'DEBITO'
      contaContabil = (""+k.CodigoContabil)
      valorSaldoInicial= Numeros.numero(""+v.SaldoInicial)
      //saldoInicialItemId = Numeros.numero(""+mapaSaldoInicialItem[[mascara: (""+contaContabil), tipo: tipo, ano:exercicio]]?.id?:0)
      imprimir "linha 44 -> " + mapaSaldoInicialItem[[mascara: (""+contaContabil), ano:exercicio]]
      saldoInicialItemId = Numeros.numero(""+mapaSaldoInicialItem[[mascara: (""+contaContabil), ano:exercicio]]?.id?:0)
      contaCorrenteId = mapaContaCorrente[[IdentificacaoTabelaContaCorrente:(""+idTabContaCorrente)]].idContaCorrente
      componente = [];
      percorrer(mapaComponentes[[IdentificacaoTabelaContaCorrente:(""+idTabContaCorrente)]].componentes){ y ->
        descricaoComponente = (""+y.descricaoComponente).expressao(~/[\[\]]/).substituirPor("")
        idComponente = Numeros.numero(""+(""+y.idComponente).expressao(~/[\[\]]/).substituirPor(""))
        valor = k.content[[descricao: descricaoComponente]]?.valor?:""
        se(valor != ""){
          componente << [
            componente:[id:Numeros.numero(""+idComponente)],
            valor: (""+valor)
          ]
        } senao{
          imprimir "Valor vazio em tabela CC: $idTabContaCorrente ($k.CodigoContabil) || Componente: $y :: valor: " + k.content[[descricao:(""+descricaoComponente)]].valor
        }
        
      }
      conteudo = [
        idIntegracao: (""+k.CodigoContabil),
        content:[
          exercicio: exercicio,
          saldoInicialItem:[ id: saldoInicialItemId ],
          contaCorrente: [ id: contaCorrenteId ],
          tipo: tipo,
          valor: valorSaldoInicial,
          componentes: componente
        ]
      ]
      //faz o envio
      imprimir "Conteudo: $conteudo"
      resposta = requisicao.POST(conteudo, Http.JSON);
      resposta.imprimir();
    } 
  }
}

/* INICIAR ESCRITURACAO DO SALDO INICIAL - OK */
se(escriturar == "SALDO_INICIAL" && tipo_migracao == "ESCRITURAR"){
  /*BUSCAR OS DADOS PARA ESCRITURAR. JOGA NO MAPA*/
  hasNext = true
  offset = 0
  limit = 100
  mapaSaldosIniciaisItens = componenteBalancont.getMapaSaldoInicialItem(authorization, configPlanoContasId);
  
  imprimir "Mapa saldos iniciais itens: $mapaSaldosIniciaisItens"
  
  urlSaldosIniciaisItens = 'https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/inicia-escrituracao'
  requisicaoItem = Http.servico(urlSaldosIniciaisItens);
  requisicaoItem.cabecalho('Authorization', authorization);
  requisicaoItem.cabecalho('Content-Type', "application/json");
  
  tipoOrigem = escriturar == "SALDO_INICIAL"? 'SALDO_INICIAL' : 'LANCAMENTO_CONTABIL'
  mapaSaldosIniciaisItens.each(){ k, v ->
    conteudo = [
      idIntegracao: "1",
      content: [
        exercicio: exercicio,
        idOrigem: v.id,
        tipoOrigem: tipoOrigem
      ]
    ]
    imprimir "Conteudo inicia-escrituracao: $conteudo \n";
    resposta = requisicaoItem.POST(conteudo, Http.JSON);
    resposta.imprimir();
  }
  
}

/* SE FOR MESES DE JANEIRO A DEZEMBRO DE GERACAO PARA DADOS DO BALANCORR*/
se(escriturar != "SALDO_INICIAL" && tipo_migracao == "Atributo"){
  mapaBalancorr = componente.getMapaBalancorr(arquivo);
  mapaContaCorrente = componente.getMapaContaCorrente(entidade, exercicio, configPlanoContasId);
  mapaLancContItens = componenteBalancont.getLancContItens(exercicio, entidade, configPlanoContasId);
  mapaComponentes = componente.getMapaComponentes(configPlanoContasId);
  
  url = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/contas-correntes-lancamentos-contabeis-itens"
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', authorization);
  
  /*mapa componentes ja esta pronto la em cima */
  
  /* LACAMENTO CONTABIL ITEM*/
  
  mapaBalancorr.each(){ k, v -> 
    movimentoDebito = Numeros.numero(""+v.MovimentoDebito);
    movimentoCredito = Numeros.numero(""+v.MovimentoCredito);
    idTabContaCorrente = k.IdentificacaoTabelaContaCorrente;
    contaContabil = (""+k.CodigoContabil)
    contaCorrenteId = mapaContaCorrente[[IdentificacaoTabelaContaCorrente:(""+idTabContaCorrente)]].idContaCorrente
    
    
    componente = [];
    percorrer(mapaComponentes[[IdentificacaoTabelaContaCorrente:(""+idTabContaCorrente)]].componentes){ y ->
      descricaoComponente = (""+y.descricaoComponente).expressao(~/[\[\]]/).substituirPor("")
      idComponente = Numeros.numero(""+(""+y.idComponente).expressao(~/[\[\]]/).substituirPor(""))
      valor = k.content[[descricao: descricaoComponente]]?.valor?:""
      se(valor != ""){
        componente << [
          componente:[id:Numeros.numero(""+idComponente)],
          valor: (""+valor)
        ]
      } senao{
        imprimir "Valor vazio em tabela CC: $idTabContaCorrente ($k.CodigoContabil) || Componente: $y :: valor: " + k.content[[descricao:(""+descricaoComponente)]].valor
      }
    }
    se(movimentoDebito > 0){
      tipo = "DEBITO"
      se(!mapaLancContItens[[mascara:(""+contaContabil), tipo: tipo]]){
        imprimir "MapalancContItens: $mapaLancContItens"
        suspender("Não existe a conta contabil $contaContabil no plano de contas do tipo DEBITO.");
      }
      idLancamentoContabilItem = mapaLancContItens[[mascara:(""+contaContabil), tipo: tipo]].id
      conteudo = [
        idIntegracao: "1",
        content: [
          exercicio: exercicio,
          lancamentoContabilItem: [id: idLancamentoContabilItem],
          contaCorrente: [id: contaCorrenteId],
          tipo: tipo,
          valor: movimentoDebito,
          componentes: componente
        ]
      ]
      imprimir "Conteudo: $conteudo"
      resposta = requisicao.POST(conteudo, Http.JSON);
      resposta.imprimir();
    }
    
    se(movimentoCredito > 0){
      tipo = "CREDITO"
      se(!mapaLancContItens[[mascara:(""+contaContabil), tipo: tipo]]){
        suspender("Não existe a conta contabil $contaContabil no plano de contas do tipo CREDITO.");
      }
      idLancamentoContabilItem = mapaLancContItens[[mascara:(""+contaContabil), tipo: tipo]].id
      conteudo = [
        idIntegracao: "2",
        content: [
          exercicio: exercicio,
          lancamentoContabilItem: [id: idLancamentoContabilItem],
          contaCorrente: [id: contaCorrenteId],
          tipo: tipo,
          valor: movimentoCredito,
          componentes: componente
        ]
      ]
      imprimir "Conteudo: $conteudo"
      resposta = requisicao.POST(conteudo, Http.JSON);
      resposta.imprimir();
    }
  }
}

/*PARA MES CONTABIL - OK*/
se(escriturar != "SALDO_INICIAL" && tipo_migracao == "ESCRITURAR"){
  se(numeroLancamento <= 0){
    suspender("Informe o número do lançamento.");
  }
  lancamentoContabelId = componenteBalancont.getMapaLancamentosContabeis(exercicio, entidade, configPlanoContasId, numeroLancamento);
  
  
  url = "https://contabil-sl.cloud.betha.com.br/contabil/service-layer/v2/api/inicia-escrituracao"
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', authorization);
  
  conteudo = [
    idIntegracao: "1",
    content: [
      exercicio: exercicio,
      idOrigem: lancamentoContabelId,
      tipoOrigem: "LANCAMENTO_CONTABIL"
    ]
  ]
  imprimir "Conteudo: $conteudo"
  resposta = requisicao.POST(conteudo, Http.JSON);
  resposta.imprimir();
}