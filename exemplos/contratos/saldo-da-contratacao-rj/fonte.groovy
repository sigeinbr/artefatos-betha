esquema = [
  numeroContratacao: Esquema.caracter,
  numeroAditivo: Esquema.caracter,
  tipoControle: Esquema.caracter,
  tipoInstrumento: Esquema.caracter,
  numeroTermo: Esquema.caracter,
  anoTermo: Esquema.caracter,
  situacao: Esquema.caracter,
  dataContratacao: Esquema.caracter,
  dataInicioVigencia: Esquema.caracter,
  dataFimVigencia: Esquema.caracter,
  nomeFornecedor: Esquema.caracter,
  cpfCnpjFornecedor: Esquema.caracter,
  objetoContratacao: Esquema.caracter,
  numeroItem: Esquema.caracter,
  especificacaoMaterial: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  valorUnitario: Esquema.numero,
  qtdContratado: Esquema.numero,
  saldoContratado: Esquema.numero,
  qtdSolicitado: Esquema.numero,
  saldoSolicitado: Esquema.numero,
  qtdAnulado: Esquema.numero,
  saldoAnulado: Esquema.numero,
  qtdRecebido: Esquema.numero,
  saldoRecebido: Esquema.numero,
  qtdSaldoReceber: Esquema.numero,
  qtdSaldoSolicitar: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

/*Organiza os parâmetros recebidos*/
pEntidadeId		= parametros.pEntidadeId.valor?:nulo;
pNrContratacao	= parametros.pNrContratacao.valor?:nulo;
pAnoContratacao = parametros.pAnoContratacao.valor?:nulo;
pFornecedor		= parametros.pFornecedor.valor?:nulo;
pEspecificacao	= parametros.pEspecificacao.valor?:nulo;
pVigente = parametros.pVigente.selecionado?.valor?:nulo

se(pNrContratacao){
pNrContratacao 	= ("" + pNrContratacao).expressao(~/[\[\]]/).substituirPor("");
}
se(pFornecedor){
pFornecedor 	= ("" + pFornecedor).expressao(~/[\[\]]/).substituirPor("");
}

/*Organiza listas, mapas e variáveis*/
mapaItens = [:];
listaContratacoes = [];
listaSolicitacoes = [];

/*Fonte Principal de Itens da Contratação*/
fonteContratacoesItens = Dados.contratos.v1.contratacoes.itens;

/*Declaração dos criterios da pesquisa Contratação Itens*/
criteriosContratacoesItens = "";

se(pEntidadeId != nulo){
  criteriosContratacoesItens = "contratacao.entidade.id in ($pEntidadeId)";
}
se(pEntidadeId == nulo && pNrContratacao != nulo){
  criteriosContratacoesItens += "contratacao.sequencial in ($pNrContratacao)";
}

se(pEntidadeId == nulo && pNrContratacao == nulo && pAnoContratacao != nulo){
  criteriosContratacoesItens += "contratacao.ano in ($pAnoContratacao)";
}

se(pEntidadeId != nulo && pNrContratacao != nulo){
  criteriosContratacoesItens += " and contratacao.sequencial in ($pNrContratacao)";
}

se(pEntidadeId != nulo | pNrContratacao != nulo && pAnoContratacao != nulo){
  criteriosContratacoesItens += " and contratacao.ano in ($pAnoContratacao)";
}

se(pEntidadeId == nulo && pNrContratacao == nulo && pAnoContratacao == nulo && pFornecedor != nulo){
  criteriosContratacoesItens += "contratacao.fornecedor.id in ($pFornecedor)";
}

se(pEntidadeId != nulo | pNrContratacao != nulo | pAnoContratacao != nulo && pFornecedor != nulo){
  criteriosContratacoesItens += " and contratacao.fornecedor.id in ($pFornecedor)";
}

imprimir "criterio: $criteriosContratacoesItens"

//570401
/*Declaração dos campos da pesquisa Contratação Itens*/
camposContratacoesItens = "contratacao(id, sequencial, situacao, tipoControleSaldo, dataAssinatura, tipoInstrumento.descricao, numeroTermo, ano, objetoContratacao, dataInicioVigencia, dataFimVigencia, fornecedor(pessoa(nome, cpfCnpj))), numero, quantidade, material(descricao, unidadeMedida.simbolo), especificacao(descricao), valorUnitarioPercentual, valorTotal";

/*Declaração da ordenacao da pesquisa Contratação Itens*/
ordenacaoContratacoesItens = "contratacao.fornecedor.id, contratacao.sequencial, numero";

dadosContratacoesItens = fonteContratacoesItens.busca(criterio: criteriosContratacoesItens, campos: camposContratacoesItens, ordenacao: ordenacaoContratacoesItens)

percorrer (dadosContratacoesItens) { itensContratacao ->
  
  /* Organizar variáveis conforme forem Vigente igual a "SIM" */ 
  se(pVigente == "SIM") {
    
    se(itensContratacao.contratacao.dataFimVigencia > Datas.hoje()) {
      
      /*Cria uma lista de Contratacoes*/
      listaContratacoes << [itensContratacao.contratacao.sequencial];
      
      /*Organiza variáveis e trata resultados*/
      se(pEspecificacao == "S"){
        especificacaoMaterial = itensContratacao.especificacao.descricao?:"";
      }senao{
        especificacaoMaterial = itensContratacao.material.descricao?:"";
      }
      /*Preenchimento das chaves do Mapa*/
      chaveContratacao = [
        numeroContratacao: itensContratacao.contratacao.sequencial,
        numeroItem: itensContratacao.numero
      ];
      /*Preenchimento dos valores do Mapa*/
      mapaItens[chaveContratacao] = [
        situacao: itensContratacao.contratacao.situacao,
        dataContratacao: itensContratacao.contratacao.dataAssinatura.formatar("dd/MM/yyyy"),
        dataInicioVigencia: itensContratacao.contratacao.dataInicioVigencia.formatar("dd/MM/yyyy") != '01/01/1800' ? itensContratacao.contratacao.dataInicioVigencia.formatar("dd/MM/yyyy") : "-",
        dataFimVigencia: itensContratacao.contratacao.dataFimVigencia.formatar("dd/MM/yyyy") != '01/01/1800' ? itensContratacao.contratacao.dataFimVigencia.formatar("dd/MM/yyyy") : "-",
        tipoControle: itensContratacao.contratacao.tipoControleSaldo?:"",
        tipoInstrumento: itensContratacao.contratacao.tipoInstrumento.descricao?:"",
        numeroTermo: itensContratacao.contratacao.numeroTermo?:"",
        anoTermo: itensContratacao.contratacao.ano?:"",
        especificacaoMaterial: especificacaoMaterial,
        nomeFornecedor: itensContratacao.contratacao.fornecedor.pessoa.nome?:"",
        cpfCnpjFornecedor: itensContratacao.contratacao.fornecedor.pessoa.cpfCnpj?:"",
        objetoContratacao: itensContratacao.contratacao.objetoContratacao?:"",
        unidadeMedida: itensContratacao.material.unidadeMedida.simbolo?:"",
        valorUnitario: itensContratacao.valorUnitarioPercentual?:0,
        qtdContratado: itensContratacao.quantidade,
        saldoContratado: itensContratacao.valorTotal,
        qtdAditivado: 0,
        saldoAditivado: 0,
        qtdSolicitado: 0,
        saldoSolicitado: 0,
        qtdAnulado: 0,
        saldoAnulado: 0,
        qtdRecebido: 0,
        saldoRecebido: 0,
        qtdSaldoReceber: 0,
        qtdSaldoSolicitar: itensContratacao.quantidade
      ];
    }
  }
  
   /* Organizar variáveis conforme forem Vigente igual a "NAO" */ 
  se(pVigente == "NAO" || pVigente == null) {
    
    /*Cria uma lista de Contratacoes*/
    listaContratacoes << [itensContratacao.contratacao.sequencial];
    
    /*Organiza variáveis e trata resultados*/
    se(pEspecificacao == "S"){
      especificacaoMaterial = itensContratacao.especificacao.descricao?:"";
    }senao{
      especificacaoMaterial = itensContratacao.material.descricao?:"";
    }
    /*Preenchimento das chaves do Mapa*/
    chaveContratacao = [
      numeroContratacao: itensContratacao.contratacao.sequencial,
      numeroItem: itensContratacao.numero
    ];
    /*Preenchimento dos valores do Mapa*/
    mapaItens[chaveContratacao] = [
      situacao: itensContratacao.contratacao.situacao,
      dataContratacao: itensContratacao.contratacao.dataAssinatura.formatar("dd/MM/yyyy"),
      dataInicioVigencia: itensContratacao.contratacao.dataInicioVigencia.formatar("dd/MM/yyyy") != '01/01/1800' ? itensContratacao.contratacao.dataInicioVigencia.formatar("dd/MM/yyyy") : "-",
      dataFimVigencia: itensContratacao.contratacao.dataFimVigencia.formatar("dd/MM/yyyy") != '01/01/1800' ? itensContratacao.contratacao.dataFimVigencia.formatar("dd/MM/yyyy") : "-",
      tipoControle: itensContratacao.contratacao.tipoControleSaldo?:"",
      tipoInstrumento: itensContratacao.contratacao.tipoInstrumento.descricao?:"",
      numeroTermo: itensContratacao.contratacao.numeroTermo?:"",
      anoTermo: itensContratacao.contratacao.ano?:"",
      especificacaoMaterial: especificacaoMaterial,
      nomeFornecedor: itensContratacao.contratacao.fornecedor.pessoa.nome?:"",
      cpfCnpjFornecedor: itensContratacao.contratacao.fornecedor.pessoa.cpfCnpj?:"",
      objetoContratacao: itensContratacao.contratacao.objetoContratacao?:"",
      unidadeMedida: itensContratacao.material.unidadeMedida.simbolo?:"",
      valorUnitario: itensContratacao.valorUnitarioPercentual?:0,
      qtdContratado: itensContratacao.quantidade,
      saldoContratado: itensContratacao.valorTotal,
      qtdAditivado: 0,
      saldoAditivado: 0,
      qtdSolicitado: 0,
      saldoSolicitado: 0,
      qtdAnulado: 0,
      saldoAnulado: 0,
      qtdRecebido: 0,
      saldoRecebido: 0,
      qtdSaldoReceber: 0,
      qtdSaldoSolicitar: itensContratacao.quantidade
    ];
    
  }
}

se(listaContratacoes != []){
  listaContratacoes = listaContratacoes.unique();
  listaContratacoes 	= ("" + listaContratacoes).expressao(~/[\[\]]/).substituirPor("");
  
  fonteAditivosItens = Dados.contratos.v1.contratacoes.aditivos.itens;
  
  se(pEntidadeId){
    criteriosAditivosItens = "entidade.id = $pEntidadeId and aditivo.contratacao.sequencial in ($listaContratacoes)";
  }senao {
  	criteriosAditivosItens = "aditivo.contratacao.sequencial in ($listaContratacoes)";
  }
 
  camposAditivosItens = "valorItem, especificacao.descricao, material(descricao, unidadeMedida.simbolo), quantidade, valorTotal, aditivo(sequencial, contratacao(sequencial)), contratacaoItem(numero, contratacao(dataAssinatura, situacao, dataInicioVigencia, dataFimVigencia, tipoControleSaldo, tipoInstrumento(descricao), numeroTermo, ano, fornecedor(pessoa(nome, cpfCnpj)), objetoContratacao))";
  ordenacaoAditivosItens = "aditivo.contratacao.sequencial, aditivo.sequencial, contratacaoItem.numero";
  dadosAditivosItens = fonteAditivosItens.busca(criterio: criteriosAditivosItens,campos: camposAditivosItens, ordenacao: ordenacaoAditivosItens)
  
  percorrer (dadosAditivosItens) { itensAditivo ->
    
    /* Organizar variáveis conforme forem Vigente igual a "SIM" */ 
    se(pVigente == "SIM") {
      
      se(itensAditivo.contratacaoItem.contratacao.dataFimVigencia > Datas.hoje()) {
        
        se(pEspecificacao == "S"){
          especificacaoMaterial = itensAditivo.especificacao.descricao?:"";
        }senao{
          especificacaoMaterial = itensAditivo.material.descricao?:"";
        }
        
        /*Preenchimento das chaves do Mapa*/
        chaveAditivo = [
          numeroContratacao: itensAditivo.aditivo.contratacao.sequencial,
          numeroItem: itensAditivo.contratacaoItem.numero
        ];
        se(mapaItens[chaveAditivo]){
          mapaItens[chaveAditivo].qtdContratado += itensAditivo.quantidade;
          mapaItens[chaveAditivo].saldoContratado += itensAditivo.valorTotal;
          mapaItens[chaveAditivo].qtdSaldoSolicitar += itensAditivo.quantidade;
        }senao{
          mapaItens[chaveAditivo] = [
            situacao: itensAditivo.contratacaoItem.contratacao.situacao,
            dataContratacao: itensAditivo.contratacaoItem.contratacao.dataAssinatura.formatar("dd/MM/yyyy"),
            dataInicioVigencia: itensAditivo.contratacaoItem.contratacao.dataInicioVigencia.formatar("dd/MM/yyyy") != '01/01/1800' ? itensAditivo.contratacaoItem.contratacao.dataInicioVigencia.formatar("dd/MM/yyyy") : "-",
            dataFimVigencia: itensAditivo.contratacaoItem.contratacao.dataFimVigencia.formatar("dd/MM/yyyy") != '01/01/1800' ? itensAditivo.contratacaoItem.contratacao.dataFimVigencia.formatar("dd/MM/yyyy") : "-",
            tipoControle: itensAditivo.contratacaoItem.contratacao.tipoControleSaldo?:"",
            tipoInstrumento: itensAditivo.contratacaoItem.contratacao.tipoInstrumento.descricao?:"",
            numeroTermo: itensAditivo.contratacaoItem.contratacao.numeroTermo?:"",
            anoTermo: itensAditivo.contratacaoItem.contratacao.ano?:"",
            especificacaoMaterial: especificacaoMaterial,
            nomeFornecedor: itensAditivo.contratacaoItem.contratacao.fornecedor.pessoa.nome?:"",
            cpfCnpjFornecedor: itensAditivo.contratacaoItem.contratacao.fornecedor.pessoa.cpfCnpj?:"",
            objetoContratacao: itensAditivo.contratacaoItem.contratacao.objetoContratacao?:"",
            unidadeMedida: itensAditivo.material.unidadeMedida.simbolo?:"",
            valorUnitario: itensAditivo.valorItem?:0,
            qtdContratado: itensAditivo.quantidade,
            saldoContratado: itensAditivo.valorTotal,
            qtdSolicitado: 0,
            saldoSolicitado: 0,
            qtdAnulado: 0,
            saldoAnulado: 0,
            qtdRecebido: 0,
            saldoRecebido: 0,
            qtdSaldoReceber: 0,
            qtdSaldoSolicitar: itensAditivo.quantidade
          ];
        }
      }
    }
    
    se(pVigente == "NAO" || pVigente == null) {
      se(pEspecificacao == "S"){
        especificacaoMaterial = itensAditivo.especificacao.descricao?:"";
      }senao{
        especificacaoMaterial = itensAditivo.material.descricao?:"";
      }
      
      /*Preenchimento das chaves do Mapa*/
      chaveAditivo = [
        numeroContratacao: itensAditivo.aditivo.contratacao.sequencial,
        numeroItem: itensAditivo.contratacaoItem.numero
      ];
      se(mapaItens[chaveAditivo]){
        mapaItens[chaveAditivo].qtdContratado += itensAditivo.quantidade;
        mapaItens[chaveAditivo].saldoContratado += itensAditivo.valorTotal;
        mapaItens[chaveAditivo].qtdSaldoSolicitar += itensAditivo.quantidade;
      }senao{
        mapaItens[chaveAditivo] = [
          situacao: itensAditivo.contratacaoItem.contratacao.situacao,
          dataContratacao: itensAditivo.contratacaoItem.contratacao.dataAssinatura.formatar("dd/MM/yyyy"),
          dataInicioVigencia: itensAditivo.contratacaoItem.contratacao.dataInicioVigencia.formatar("dd/MM/yyyy") != '01/01/1800' ? itensAditivo.contratacaoItem.contratacao.dataInicioVigencia.formatar("dd/MM/yyyy") : "-",
          dataFimVigencia: itensAditivo.contratacaoItem.contratacao.dataFimVigencia.formatar("dd/MM/yyyy") != '01/01/1800' ? itensAditivo.contratacaoItem.contratacao.dataFimVigencia.formatar("dd/MM/yyyy") : "-",
          tipoControle: itensAditivo.contratacaoItem.contratacao.tipoControleSaldo?:"",
          tipoInstrumento: itensAditivo.contratacaoItem.contratacao.tipoInstrumento.descricao?:"",
          numeroTermo: itensAditivo.contratacaoItem.contratacao.numeroTermo?:"",
          anoTermo: itensAditivo.contratacaoItem.contratacao.ano?:"",
          especificacaoMaterial: especificacaoMaterial,
          nomeFornecedor: itensAditivo.contratacaoItem.contratacao.fornecedor.pessoa.nome?:"",
          cpfCnpjFornecedor: itensAditivo.contratacaoItem.contratacao.fornecedor.pessoa.cpfCnpj?:"",
          objetoContratacao: itensAditivo.contratacaoItem.contratacao.objetoContratacao?:"",
          unidadeMedida: itensAditivo.material.unidadeMedida.simbolo?:"",
          valorUnitario: itensAditivo.valorItem?:0,
          qtdContratado: itensAditivo.quantidade,
          saldoContratado: itensAditivo.valorTotal,
          qtdSolicitado: 0,
          saldoSolicitado: 0,
          qtdAnulado: 0,
          saldoAnulado: 0,
          qtdRecebido: 0,
          saldoRecebido: 0,
          qtdSaldoReceber: 0,
          qtdSaldoSolicitar: itensAditivo.quantidade
        ];
      }
    }
  }
  
  /*Fonte Secundária de Itens da Solicitação*/
  fonteSolicitacoesItens = Dados.contratos.v1.solicitacoesFornecimento.itens;
  
  /*Declaração dos criterios da pesquisa Solicitações Itens*/
 
  criteriosSolicitacoesItens = "";
  se(pEntidadeId){
    criteriosSolicitacoesItens = "entidade.id in ($pEntidadeId)";
  }
  
  se(pEntidadeId != nulo && pNrContratacao != nulo){ 
    criteriosSolicitacoesItens += " and solicitacaoFornecimento.contratacao.sequencial in ($listaContratacoes)";
  }
  
  se(pEntidadeId == nulo && pNrContratacao != nulo){
    criteriosSolicitacoesItens += "solicitacaoFornecimento.contratacao.sequencial in ($listaContratacoes)";
  }
 
  
  /*Declaração dos campos da pesquisa Solicitações Itens*/
  camposSolicitacoesItens = "quantidade, valorTotal, numero, solicitacaoFornecimento(contratacao(sequencial,dataFimVigencia, ano), aditivo(sequencial), numero)";
  
  /*Declaração da ordenacao da pesquisa Solicitações Itens*/
  ordenacaoSolicitacoesItens = "solicitacaoFornecimento.contratacao.sequencial, numero";
  
  dadosSolicitacoesItens = fonteSolicitacoesItens.busca(criterio: criteriosSolicitacoesItens, campos: camposSolicitacoesItens, ordenacao: ordenacaoSolicitacoesItens)

  percorrer(dadosSolicitacoesItens) { itensSolicitacao ->
   
    /* Organizar variáveis conforme forem Vigente igual a "SIM" */ 
    se(pVigente == "SIM") {
      
      se(itensSolicitacao.solicitacaoFornecimento.contratacao.dataFimVigencia > Datas.hoje()) {
        
        /*Cria uma lista de Solicitações de Fornecimento para filtrar a fonte de Anulações*/
        listaSolicitacoes << [itensSolicitacao.solicitacaoFornecimento.numero];
        /*Preenchimento das chaves do Mapa*/
        chaveSolicitacao = [
          numeroContratacao: itensSolicitacao.solicitacaoFornecimento.contratacao.sequencial,
          numeroItem: itensSolicitacao.numero
        ];
        se(mapaItens[chaveSolicitacao]){
          mapaItens[chaveSolicitacao].qtdSolicitado += itensSolicitacao.quantidade;
          mapaItens[chaveSolicitacao].saldoSolicitado += itensSolicitacao.valorTotal;
          mapaItens[chaveSolicitacao].qtdSaldoReceber += itensSolicitacao.quantidade;
          mapaItens[chaveSolicitacao].qtdSaldoSolicitar -= itensSolicitacao.quantidade; 
        }
      }
    }
    se(pVigente == "NAO" || pVigente == null) {
     
      /*Cria uma lista de Solicitações de Fornecimento para filtrar a fonte de Anulações*/
      listaSolicitacoes << [itensSolicitacao.solicitacaoFornecimento.numero];
      /*Preenchimento das chaves do Mapa*/
      chaveSolicitacao = [
        numeroContratacao: itensSolicitacao.solicitacaoFornecimento.contratacao.sequencial,
        numeroItem: itensSolicitacao.numero
      ];
      se(mapaItens[chaveSolicitacao]){
        mapaItens[chaveSolicitacao].qtdSolicitado += itensSolicitacao.quantidade;
        mapaItens[chaveSolicitacao].saldoSolicitado += itensSolicitacao.valorTotal;
        mapaItens[chaveSolicitacao].qtdSaldoReceber += itensSolicitacao.quantidade;
        mapaItens[chaveSolicitacao].qtdSaldoSolicitar -= itensSolicitacao.quantidade; 
      }
    }
  }
  
  se(listaSolicitacoes != []){
    listaSolicitacoes = listaSolicitacoes.unique();
    listaSolicitacoes 	= ("" + listaSolicitacoes).expressao(~/[\[\]]/).substituirPor("");
    /*Fonte Secundária de Itens da Solicitação Anulada*/
    fonteAnulacoesItens = Dados.contratos.v1.anulacao.itens;
    
    /*Declaração dos criterios da pesquisa Solicitações Anuladas Itens*/
    
    se(pEntidadeId){
      criteriosAnulacoesItens = "entidade.id in ($pEntidadeId) and solFornecItem.solicitacaoFornecimento.numero in ($listaSolicitacoes)";
    }senao {
    	criteriosAnulacoesItens = "solFornecItem.solicitacaoFornecimento.numero in ($listaSolicitacoes)";
    }
    

    /*Declaração dos campos da pesquisa Solicitações Anuladas Itens*/
    camposAnulacoesItens = "qtdAnulada, vlAnulado, solFornecItem(solicitacaoFornecimento(aditivo.sequencial, contratacao(sequencial,dataFimVigencia, ano)), numero)";
    
    /*Declaração da ordenacao da pesquisa Solicitações Anuladas Itens*/
    ordenacaoAnulacoesItens = "";
    
    dadosAnulacoesItens = fonteAnulacoesItens.busca(criterio: criteriosAnulacoesItens, campos: camposAnulacoesItens, ordenacao: ordenacaoAnulacoesItens)
    
    percorrer(dadosAnulacoesItens) { itensAnulacao ->
  
      /* Organizar variáveis conforme forem Vigente igual a "SIM" */ 
      se(pVigente == "SIM") {
        
        se(itensAnulacao.solFornecItem.solicitacaoFornecimento.contratacao.dataFimVigencia > Datas.hoje()) {
          /*Preenchimento das chaves do Mapa*/
          chaveAnulacao = [
            numeroContratacao: itensAnulacao.solFornecItem.solicitacaoFornecimento.contratacao.sequencial,
            numeroItem: itensAnulacao.solFornecItem.numero
          ];
          se(mapaItens[chaveAnulacao]){
            mapaItens[chaveAnulacao].qtdAnulado += itensAnulacao.qtdAnulada;
            mapaItens[chaveAnulacao].saldoAnulado += itensAnulacao.vlAnulado;
            mapaItens[chaveAnulacao].qtdSaldoSolicitar += itensAnulacao.qtdAnulada;
          }
        }
      }
      se(pVigente == "NAO" || pVigente == null) {
        /*Preenchimento das chaves do Mapa*/
        chaveAnulacao = [
          numeroContratacao: itensAnulacao.solFornecItem.solicitacaoFornecimento.contratacao.sequencial,
          numeroItem: itensAnulacao.solFornecItem.numero
        ];
        se(mapaItens[chaveAnulacao]){
          mapaItens[chaveAnulacao].qtdAnulado += itensAnulacao.qtdAnulada;
          mapaItens[chaveAnulacao].saldoAnulado += itensAnulacao.vlAnulado;
          mapaItens[chaveAnulacao].qtdSaldoSolicitar += itensAnulacao.qtdAnulada;
        }
      }
    }
  }
  
  /*Fonte Secundária de Itens do Recebimento*/
  fonteRecebimentosItens = Dados.contratos.v1.solicitacoesFornecimento.recebimentos.itens;
  
  /*Declaração dos criterios da pesquisa Itens do Recebimento*/
  criteriosRecebimentosItens = "";
  se(pEntidadeId) {
    criteriosRecebimentosItens = "entidade.id in ($pEntidadeId)";
  }
  
  se(pEntidadeId != nulo && pNrContratacao != nulo){ 
    criteriosRecebimentosItens += " and solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.sequencial in ($listaContratacoes)";
  }
  
  se(pEntidadeId == nulo && pNrContratacao != nulo){
    criteriosRecebimentosItens += "solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.sequencial in ($listaContratacoes)";
  }
  
  /*Declaração dos campos da pesquisa Itens do Recebimento*/
  camposRecebimentosItens = "quantidade, valorTotal, solicitacaoFornecimentoItem.numero, solicitacaoFornecimentoRecebimento.solicitacaoFornecimento(aditivo.sequencial, contratacao(sequencial, dataFimVigencia, ano), numero)";
  
  /*Declaração da ordenacao da pesquisa Itens do Recebimento*/
  ordenacaoRecebimentosItens = "solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.sequencial , solicitacaoFornecimentoItem.numero";
  
  dadosRecebimentosItens = fonteRecebimentosItens.busca(criterio: criteriosRecebimentosItens, campos: camposRecebimentosItens, ordenacao: ordenacaoRecebimentosItens)
  
  percorrer(dadosRecebimentosItens) { itensRecebimento ->
    
    /* Organizar variáveis conforme forem Vigente igual a "SIM" */ 
    se(pVigente == "SIM") {
      se(itensRecebimento.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.dataFimVigencia > Datas.hoje()) {
       /*Preenchimento das chaves do Mapa*/
        chaveRecebimento = [
          numeroContratacao: itensRecebimento.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.sequencial,
          numeroItem: itensRecebimento.solicitacaoFornecimentoItem.numero
        ];
        se(mapaItens[chaveRecebimento]){
          mapaItens[chaveRecebimento].qtdSaldoReceber -= itensRecebimento.quantidade;
          mapaItens[chaveRecebimento].qtdRecebido += itensRecebimento.quantidade;
          mapaItens[chaveRecebimento].saldoRecebido += itensRecebimento.valorTotal;
        }
      }
    }
    se(pVigente == "NAO" || pVigente == null) {
      /*Preenchimento das chaves do Mapa*/
      chaveRecebimento = [
        numeroContratacao: itensRecebimento.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.sequencial,
        numeroItem: itensRecebimento.solicitacaoFornecimentoItem.numero
      ];
      se(mapaItens[chaveRecebimento]){
        mapaItens[chaveRecebimento].qtdSaldoReceber -= itensRecebimento.quantidade;
        mapaItens[chaveRecebimento].qtdRecebido += itensRecebimento.quantidade;
        mapaItens[chaveRecebimento].saldoRecebido += itensRecebimento.valorTotal;
      }
    }
  }  
}
imprimir "Inserindo no relatório:";
mapaItens.each{ k,v ->
  imprimir "$k - $v";
  fonte.inserirLinha([
    numeroContratacao: k.numeroContratacao,
    numeroAditivo: k.numeroAditivo,
    tipoControle: v.tipoControle,
    tipoInstrumento: v.tipoInstrumento,
    numeroTermo: v.numeroTermo,
    anoTermo: v.anoTermo,
    situacao: v.situacao,
    dataContratacao: v.dataContratacao,
    dataInicioVigencia: v.dataInicioVigencia,
    dataFimVigencia: v.dataFimVigencia,
    nomeFornecedor: v.nomeFornecedor,
    cpfCnpjFornecedor: v.cpfCnpjFornecedor,
    objetoContratacao: v.objetoContratacao,
    numeroItem: k.numeroItem,
    especificacaoMaterial: v.especificacaoMaterial,
    unidadeMedida: v.unidadeMedida,
    valorUnitario: v.valorUnitario,
    qtdContratado: v.qtdContratado,
    saldoContratado: v.saldoContratado,
    qtdSolicitado: v.qtdSolicitado,
    saldoSolicitado: v.saldoSolicitado,
    qtdAnulado: v.qtdAnulado,
    saldoAnulado: v.saldoAnulado,
    qtdRecebido: v.qtdRecebido,
    saldoRecebido: v.saldoRecebido,
    qtdSaldoReceber: v.qtdSaldoReceber,
    qtdSaldoSolicitar: v.qtdSaldoSolicitar
  ]);
}
retornar fonte;