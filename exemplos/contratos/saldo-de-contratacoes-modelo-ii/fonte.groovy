p_entidade 				= parametros.p_entidade.selecionado.valor;
p_exercicio 			= parametros.p_exercicio.valor;
p_numeroProc 			= parametros.p_numeroProc?.valor?:nulo;
p_sequencial			= parametros.p_sequencial?.selecionados?.valor?:nulo;
p_fornecedores 			= parametros.p_fornecedores?.selecionados?.valor?:nulo;
p_exibirPosicaoContabil = parametros.p_exibirPosicaoContabil.selecionado.valor;
p_numeroItens 			= parametros.p_numeroItens?.selecionados?.valor?:nulo;
p_materiais 			= parametros.p_materiais?.selecionados?.valor?:nulo;
objDados 				= [];

se(!p_numeroProc && !p_sequencial){
	suspender("É obrigatório preencher o numero do processo OU os sequenciais das contratações");  
}

se(p_materiais){
	p_materiais = p_materiais.collect{it.toString()}
}

fonte = Dados.dinamico.v2.novo([
  procAdm: Esquema.objeto([
       entidade: Esquema.caracter,
       numeroProcAdmFormatado: Esquema.caracter,
       numeroLicitacaoFormatado: Esquema.caracter,
       tipoObjeto: Esquema.caracter,
       objeto: Esquema.caracter,
       formaJulgamento: Esquema.caracter,
       regimeExecucao: Esquema.caracter,
       controleSaldo: Esquema.caracter,
       dataHomologacao: Esquema.data
    ]),
  contratacao: Esquema.objeto([
    entidade: Esquema.caracter,
  	numeroTermo: Esquema.caracter,
    numeroSequencial: Esquema.numero,
    origem: Esquema.caracter,
    tipoInstrumento: Esquema.caracter,
    ataRP: Esquema.caracter,
    fundamentoLegal: Esquema.caracter,
    fornecedorNome: Esquema.caracter,
    fornecedorCpfCnpj: Esquema.caracter,
    dataAssinatura: Esquema.data 
  ]),
  itemContrat: Esquema.objeto([
    entidade: Esquema.caracter,
  	numero: Esquema.numero,
    descricao: Esquema.caracter,
    unMedida: Esquema.caracter,
    quantidade: Esquema.numero,
    valorUnitario: Esquema.numero,
    valorTotal: Esquema.numero,
    qtdAditivo: Esquema.numero,
    vlAditivo: Esquema.numero,
    qtdSolFornec: Esquema.numero,
    vlSolFornec: Esquema.numero,
    dadosContabeis: Esquema.lista(Esquema.objeto([
      numeroSF: Esquema.caracter,
      dataSF: Esquema.data,
      quantidade: Esquema.numero,
      valorTotal: Esquema.numero,
      numeroDespesa: Esquema.numero,
      numeroRecurso: Esquema.caracter,
      numeroEmpenho: Esquema.caracter,
      desdobramento: Esquema.caracter      
    ]))
  ])
]);

formataCpfCnpj = { campo  ->
  campoFormatado = "";
  // verifica os tipos para formatar o campo
  se(campo.tamanho() > 10){
    campoFormatado = campo.subTexto(0,2) + ".";
    campoFormatado += campo.subTexto(2,3) + ".";
    campoFormatado += campo.subTexto(5,3) + "/";
    campoFormatado += campo.subTexto(8,4) + "-";
    campoFormatado += campo.subTexto(12,2);
  } senao {
    campoFormatado = campo.subTexto(0,3) + ".";
    campoFormatado += campo.subTexto(3,3) + ".";
    campoFormatado += campo.subTexto(6,3) + "-";
    campoFormatado += campo.subTexto(9,2);
  }
  retornar campoFormatado
}

/* Procura os ID's e valores auxiliares da rotina */
tentar {
  se(p_sequencial){
    idProcessoAdministrativo = Dados.contratos.v1
    .contratacoes
    .busca(criterio: "sequencial in (${p_sequencial.join(", ")}) and entidade.id = $p_entidade and (dataAssinatura >= $p_exercicio-01-01 and dataAssinatura <= $p_exercicio-12-31)",
           campos: "processoAdministrativo.idProcessoAdministrativo")
    .collect{it.processoAdministrativo.idProcessoAdministrativo};
   } senao {  
    critProcAdm = "entidade.id = $p_entidade and numeroProcesso = $p_numeroProc and parametroExercicio.exercicio = $p_exercicio";    
    idProcessoAdministrativo = Dados.compras.v1
    .processosAdministrativos
    .busca(criterio: critProcAdm)
    .collect{it.id};
  }
  
  critContratacoes = "processoAdministrativo.idProcessoAdministrativo in (${idProcessoAdministrativo.join(", ")})";
  se(p_sequencial){
    critContratacoes += " and sequencial in (${p_sequencial.join(", ")})";
  }
  idContratacoes = Dados.contratos.v1
  .contratacoes
  .busca(criterio: critContratacoes)
  .collect{it.id};
    
  dataHomologacao = Dados.compras.v1
  .processosAdministrativos.atosFinais
  .busca(criterio: "processoAdministrativo.id in (${idProcessoAdministrativo.join(",")}) and tipoAto in ('HOMOLOGACAO_RATIFICACAO', 'HOMOLOGACAO_E_ADJUDICACAO')" ,
         campos: "dhAto",
         primeiro: true)
  .dhAto?:nulo;
  
  listaSF = [];
  listaIdSF = [];
  se(p_exibirPosicaoContabil == "S"){
    /* Busca dados auxiliares referente as solicitações de fornecimento */ 
    dadosSF = Dados.contratos.v1
    .solicitacoesFornecimento.itens
    .busca(criterio: "solicitacaoFornecimento.contratacao.id in (${idContratacoes.join(", ")})", 
           campos: "solicitacaoFornecimento(id, numero, dataSolicitacao, parametroExercicio(exercicio), entidade(nome), contratacao.id), contratacaoItem(id), solicitacaoFornecimento.entidadeContrato.nome, quantidade, valorTotal");    
    percorrer(dadosSF){ item ->
      listaIdSF << item.solicitacaoFornecimento.id;
      listaSF << [
        idContratacao: item.solicitacaoFornecimento.contratacao.id.toString(),   
        idItem: item.contratacaoItem.id.toString(),
        entidade: item.solicitacaoFornecimento.entidade.nome,
        idSF: item.solicitacaoFornecimento.id.toString(),
        numeroSF: "$item.solicitacaoFornecimento.numero/$item.solicitacaoFornecimento.parametroExercicio.exercicio",
        dataSF: item.solicitacaoFornecimento.dataSolicitacao,
        quantidade: item.quantidade,
        valorTotal: item.valorTotal
      ];
    }
    
    /* Busca dados auxiliares as integrações contábeis */
    idsInteracoes = Dados.contratos.v1
    .interacoesContabilidade
    .busca(criterio: "solicitacaoFornecimento.id in (${listaIdSF.unique().join(", ")})",campos: "id")
    .collect{it.id};
      
	dadosDesdobramentos = Dados.contratos.v1
    .interacoesContabilidade.desdobramentos
    .busca(criterio: "interacaoContabilidade.id in (${idsInteracoes.join(", ")})", 
           campos: "interacaoContabilidade(contratacao(id), solicitacaoFornecimento(id)), empenhoContabilidade(numeroEmpenho, anoEmpenho), despesa(numeroDespesa, organograma, funcao, subFuncao, programa, acao, natureza, recursoContabil(numeroFormatado))");
    listaInteracoes = [];
    percorrer (dadosDesdobramentos) { itemInteracao ->
      listaInteracoes << [
        idContratacao: itemInteracao.interacaoContabilidade.contratacao.id.toString(),
        idSF: itemInteracao.interacaoContabilidade.solicitacaoFornecimento.id.toString(),
        numeroDespesa: itemInteracao.despesa.numeroDespesa,
        numeroRecurso: itemInteracao.despesa.recursoContabil.numeroFormatado,
        numeroEmpenho: "$itemInteracao.empenhoContabilidade.numeroEmpenho/$itemInteracao.empenhoContabilidade.anoEmpenho",
        desdobramento: "${itemInteracao.despesa.organograma}.${itemInteracao.despesa.funcao}.${itemInteracao.despesa.subFuncao}.${itemInteracao.despesa.acao}.${itemInteracao.despesa.programa}.${itemInteracao.despesa.natureza.esquerda(4)}"  
      ];
    }
    
    /* Organiza a lista para ser inserida nos dados enviados ao relatório */  
    listaDadosContabeis = [];
    percorrer(listaSF){ sf ->
      vinculoInteracoes = listaInteracoes.findAll{it.idSF == sf.idSF}.collect{it};
      se(vinculoInteracoes.size() > 0){
        percorrer(vinculoInteracoes){ d ->
          listaDadosContabeis << [
            idContratacao: sf.idContratacao,
            idSF: sf.idSF,
            idItem: sf.idItem,   
            entidade: sf.entidade,          
            numeroSF: sf.numeroSF,
            dataSF: sf.dataSF,
            quantidade: sf.quantidade,
            valorTotal: sf.valorTotal,
            numeroDespesa: d.numeroDespesa,
            numeroRecurso: d.numeroRecurso,
            numeroEmpenho: d.numeroEmpenho,
            desdobramento: d.desdobramento          
          ];
        }
      } senao {
        listaDadosContabeis << [
          idContratacao: sf.idContratacao,
          idSF: sf.idSF,
          idItem: sf.idItem,   
          entidade: sf.entidade,          
          numeroSF: sf.numeroSF,
          dataSF: sf.dataSF,
          quantidade: sf.quantidade,
          valorTotal: sf.valorTotal,
          numeroDespesa: nulo,
          numeroRecurso: nulo,
          numeroEmpenho: nulo,
          desdobramento: nulo         
        ];
      }
    }
  }
} tratar {
  imprimir "Falha ao realizar coleta de dados auxiliares. [$excecao]";
}

/* Gera dados das contratações */
tentar {
  camposItem = "contratacaoItem.contratacao.id, entidadeParticipante.entidadeParticipante.nome, entidade.nome, qtdTotal, qtdSolFornec, quantidadeAditivada, valorTotal, valorTotalSolicitacoes, valorAditivado, qtdAditivoSupressao, valorAditivoSupressao, contratacaoItem(id, numero, contratacao(processoAdministrativo(numeroProcesso, descricaoFormaJulgamento, objeto, parametroExercicio(exercicio), descricaoModalidade, numeroSequencial, tipoObjeto(descricao), regimeExecucao(descricao), controleSaldo))), contratacaoItem(contratacao(entidade(nome), sequencial, numeroTermo, ano, origem, tipoInstrumento(descricao), ataRegistroPreco(numeroAta), fundamentoLegal(ano, lei, artigo, inciso), fornecedor(id, pessoa(nome, cpfCnpj, id)), dataAssinatura)), contratacaoItem(valorUnitarioPercentual, qtdSolFornec, vlSolFornec, especificacao(descricao), material(id, unidadeMedida(simbolo), descricao))";
  critContratacoes = "contratacaoitem.contratacao.id in (${idContratacoes.join(", ")})";   
  
  se(p_numeroItens){
    critContratacoes += " and contratacaoitem.numero in (${p_numeroItens.join(", ")})";
  }
  
  //imprimir "critContratacoes: $critContratacoes"
  
  dadosContratacoes = Dados.contratos.v1
  .contratacaoentidadeparticipanteitem
  .busca(criterio: critContratacoes, campos: camposItem);  
  
  percorrer(dadosContratacoes){ itemContratacao -> 
    valorUnitario = itemContratacao.contratacaoItem.valorUnitarioPercentual;  
    idContratacao = itemContratacao.contratacaoItem.contratacao.id;
    numeroItem    = itemContratacao.contratacaoItem.numero;
    descricao     = itemContratacao.contratacaoItem.material.descricao + " - " + itemContratacao.contratacaoItem.especificacao.descricao;
    unMedida      = itemContratacao.contratacaoItem.material.unidadeMedida.simbolo;
    quantidade    = itemContratacao.qtdTotal;
    valorTotal    = itemContratacao.valorTotal;
    qtdAditivo    = itemContratacao.quantidadeAditivada;
    vlAditivo     = itemContratacao.valorAditivado;
    qtdSolFornec  = itemContratacao.contratacaoItem.qtdSolFornec;
    vlSolFornec   = itemContratacao.contratacaoItem.vlSolFornec;
    entidade      = itemContratacao.entidadeParticipante.entidadeParticipante.nome;
    
    se(p_fornecedores){
      se(!(itemContratacao.contratacaoItem.contratacao.fornecedor.id.toString() in p_fornecedores)){
        continuar()
      }
    }
    se(p_materiais){
      se(!(itemContratacao.contratacaoItem.material.id.toString() in p_materiais)){
        continuar();
      }
    }
     
    dadosContabeis = (p_exibirPosicaoContabil == "N")
    ? [] : listaDadosContabeis.findAll{it.idItem == itemContratacao.contratacaoItem.id.toString() && it.entidade == itemContratacao.entidadeParticipante.entidadeParticipante.nome}.collect{it}      
      
    //ALTERA VALOR CASO TENHA APOSTILAMENTO
    
	fonteItens = Dados.contratos.v1.contratacoes.apostilamentos.itens;
    filtroItens = "apostilamento.contratacao.id = $idContratacao and contratacaoItem.numero = $numeroItem"
    dadosItens = fonteItens.busca(criterio: filtroItens, campos: "contratacaoItem.numero, id, valorItem, valorAtual, valorTotalItem, qtdeItensPendente, valorDiferencaItem")
    
    percorrer (dadosItens) { itemItens ->
      valorNovo = itemItens.valorItem;
      se(valorUnitario != valorNovo){
      	valorUnitario = itemItens.valorItem;
      } 
    }
      
  	//ADITIVO SUPRESSÃO
    
    fonteItens2 = Dados.contratos.v1.contratacoes.aditivos.itens;
	filtroItens2 = "aditivo.contratacao.id = $idContratacao and contratacaoItem.numero = $numeroItem and aditivo.tipoAditivo.classificacao = 'SUPRESSAO'";
    dadosItens2 = fonteItens2.busca(criterio: filtroItens2,campos: "contratacaoItem(material(descricao), especificacao(descricao)), aditivo(sequencial, dataAditivo, tipoAditivo(classificacao))")
	imprimir filtroItens2;
    percorrer (dadosItens2) { itemItens2 ->
      imprimir "ADITIVO"
      tipoAditivo   = itemItens2.aditivo.tipoAditivo.classificacao;
      numero        = itemItens2.contratacaoItem.numero;
      descricao     = itemItens2.contratacaoItem.material.descricao + " - " +itemItens2.contratacaoItem.especificacao.descricao +"  Aditivo de Valor (Supressão): "+ itemItens2.aditivo.sequencial + " Data: " + itemItens2.aditivo.dataAditivo.formatar('dd/MM/yyyy');
      unMedida      = 0;
      quantidade    = 0;
      valorUnitario = 0;
      valorTotal    = 0;
      qtdAditivo    = 0;
      vlAditivo     = 0;
      qtdSolFornec  = 0;
      vlSolFornec   = 0;
      
    }
    
    procAdm = [
      entidade: itemContratacao.contratacaoItem.contratacao.processoAdministrativo.entidade.nome,
      numeroProcAdmFormatado: "$itemContratacao.contratacaoItem.contratacao.processoAdministrativo.numeroProcesso/$itemContratacao.contratacaoItem.contratacao.processoAdministrativo.parametroExercicio.exercicio",
      numeroLicitacaoFormatado: "$itemContratacao.contratacaoItem.contratacao.processoAdministrativo.numeroSequencial/$itemContratacao.contratacaoItem.contratacao.processoAdministrativo.parametroExercicio.exercicio",
      tipoObjeto: itemContratacao.contratacaoItem.contratacao.processoAdministrativo.tipoObjeto.descricao,
      objeto: itemContratacao.contratacaoItem.contratacao.processoAdministrativo.objeto,
      formaJulgamento: itemContratacao.contratacaoItem.contratacao.processoAdministrativo.descricaoFormaJulgamento,
      regimeExecucao: itemContratacao.contratacaoItem.contratacao.processoAdministrativo.regimeExecucao.descricao,
      controleSaldo: (itemContratacao.contratacaoItem.contratacao.processoAdministrativo.controleSaldo == "Q" ? "Quantidade" : "Valor"),
      dataHomologacao: dataHomologacao   
    ]; 
    contratacao =[
      entidade: itemContratacao.contratacaoItem.contratacao.entidade.nome,
      numeroTermo: (itemContratacao.contratacaoItem.contratacao.numeroTermo != 0 ? "$itemContratacao.contratacaoItem.contratacao.numeroTermo/$itemContratacao.contratacaoItem.contratacao.ano" : ""),
      numeroSequencial: itemContratacao.contratacaoItem.contratacao.sequencial,
      origem: itemContratacao.contratacaoItem.contratacao.origem,
      tipoInstrumento: itemContratacao.contratacaoItem.contratacao.tipoInstrumento.descricao,
      ataRP: itemContratacao.contratacaoItem.contratacao.ataRegistroPreco.numeroAta,
      fundamentoLegal: itemContratacao.contratacaoItem.contratacao.fundamentoLegal.id != 0 ? "$itemContratacao.contratacaoItem.contratacao.fundamentoLegal.lei/$itemContratacao.contratacaoItem.contratacao.fundamentoLegal.ano Art.$itemContratacao.contratacao.fundamentoLegal.artigo §$itemContratacao.contratacao.fundamentoLegal.inciso" : "",
      fornecedorNome: itemContratacao.contratacaoItem.contratacao.fornecedor.pessoa.nome,
      fornecedorCpfCnpj: formataCpfCnpj(itemContratacao.contratacaoItem.contratacao.fornecedor.pessoa.cpfCnpj),
      dataAssinatura: itemContratacao.contratacaoItem.contratacao.dataAssinatura
    ];
    itemContrat = [
      entidade: entidade,
      numero: numeroItem,
      descricao: descricao,
      unMedida: unMedida,
      quantidade: quantidade,
      valorTotal: valorTotal,
      valorUnitario: valorUnitario,
      qtdAditivo: qtdAditivo,
      vlAditivo: vlAditivo,
      qtdSolFornec: qtdSolFornec,
      vlSolFornec: vlSolFornec,
      dadosContabeis: dadosContabeis
    ];       
    objDados << [
      procAdm: procAdm,
      contratacao: contratacao,
      itemContrat: itemContrat
    ];
  }
  
  
} tratar {
  imprimir "Falha ao realizar rotina na fonte 'contratacaoentidadeparticipanteitem'. [$excecao]";  
}

percorrer(objDados){
  imprimir item.itemContrat
  fonte.inserirLinha(item);
}
  
retornar fonte;