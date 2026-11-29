utilitariosSL = importar "bth.contabil.auxiliar.envio.dados";
utilitarios = importar "utilitarios_contabil_cloud";

exercicio = parametros.exercicio.valor;
tipoDoc = parametros.tipoDoc.selecionado.valor;
numDocOrigem = parametros?.numDocOrigem?.valor?:nulo;
numDocDestino = parametros?.numDocDestino?.valor?:nulo;
matriculas = parametros?.matriculas?.selecionados?.valor?:[];

valorDocOrigem = 0.0;
valorDocDestino = 0.0;
valorVinculadoDocDestino = 0.0;
documentos = "";

estagioEfetivacaoRetencao = utilitarios.estagioRetencao(exercicio: exercicio);
switch(estagioEfetivacaoRetencao){
  case "INDIVIDUAL": documentos = ['RETENÇÃO LIQUIDAÇÃO','RETENÇÃO PAGAMENTO']; break;
  case "LIQUIDACAO": documentos = ['RETENÇÃO LIQUIDAÇÃO']; break;
  case "PAGAMENTO": documentos = ['RETENÇÃO PAGAMENTO']; break;
}

//---------------------------------------------

mapDados = [:];
mapRetencoes = [:];

if(tipoDoc == "E"){

  fonteEmpenhos = Dados.contabilidade.v1.empenhos;
  filtroEmpenhos = "numeroCadastro.numero in ($numDocOrigem,$numDocDestino) and entidade.id = $contextoExecucao.idEntidade and exercicio.ano = $exercicio and estadoCadastro.prontoOuEmConversao = true"
  dadosEmpenhos = fonteEmpenhos.busca(criterio: filtroEmpenhos,campos: "id,valor,numeroCadastro.numero")
  
  for (emp in dadosEmpenhos) {

    if(emp.numeroCadastro.numero == numDocOrigem){
      docOrigem = emp.id;
      valorDocOrigem = emp.valor;
    }else{
      docDestino = emp.id;
      valorDocDestino = emp.valor;

      chave = [ id: emp.id,
                tipo: "DESTINO",
                documento: "EMPENHO" ];

      if(!mapDados[chave]){
        mapDados[chave] = [ valor: emp.valor,
                            descricao: "",
                            listaFuncionarios: [] ];
        
      }
    }

  }

  if(valorDocOrigem == 0 || valorDocDestino == 0){ 
    suspender("[ERRO] O documento de ${valorDocOrigem == 0 ? 'origem' : 'destino'} selecionado é inválido.")
  }

  fonteFuncionarioEmpenhoContabil = Dados.contabilidade.v1.funcionarioEmpenhoContabil;
  camposFuncionarioEmpenhoContabil = "id, empenho(id,valor), funcionario(id,nome,matricula), valor";
  filtroFuncionarioEmpenhoContabil = "empenho.id in ($docOrigem,$docDestino) and empenho.entidade.id = $contextoExecucao.idEntidade and empenho.exercicio.ano = $exercicio and empenho.estadoCadastro.prontoOuEmConversao = true ";
  
  if(matriculas.size() > 0){
    filtroFuncionarioEmpenhoContabil += " and funcionario.id in (${matriculas.join(',')})"
  }
  
  dadosFuncionarioEmpenhoContabil = fonteFuncionarioEmpenhoContabil.lista(criterio: filtroFuncionarioEmpenhoContabil,
                                                                          campos: camposFuncionarioEmpenhoContabil);
  
  for (itemFuncionarioEmpenhoContabil in dadosFuncionarioEmpenhoContabil) {

    isDocOrigem = itemFuncionarioEmpenhoContabil.empenho.id == docOrigem;

    if(!isDocOrigem){
      valorVinculadoDocDestino += itemFuncionarioEmpenhoContabil.valor;
    }

    chave = [ id: itemFuncionarioEmpenhoContabil.empenho.id,
              tipo: isDocOrigem ? "ORIGEM" : "DESTINO",
              documento: "EMPENHO" ];
    
    if(mapDados[chave]){
      listaFuncionarios = mapDados[chave].listaFuncionarios;

      listaFuncionarios << [ idVinculo: itemFuncionarioEmpenhoContabil.id,
                             funcionario: itemFuncionarioEmpenhoContabil.funcionario.id,
                             nome: itemFuncionarioEmpenhoContabil.funcionario.nome,
                             matricula: itemFuncionarioEmpenhoContabil.funcionario.matricula,
                             valor: itemFuncionarioEmpenhoContabil.valor ];

      mapDados[chave] << [ listaFuncionarios: listaFuncionarios ];
    }else{
      mapDados[chave] = [ valor: itemFuncionarioEmpenhoContabil.empenho.valor,
                          descricao: "",
                          listaFuncionarios: [ [ idVinculo: itemFuncionarioEmpenhoContabil.id,
                                                 funcionario: itemFuncionarioEmpenhoContabil.funcionario.id,
                                                 nome: itemFuncionarioEmpenhoContabil.funcionario.nome,
                                                 matricula: itemFuncionarioEmpenhoContabil.funcionario.matricula,
                                                 valor: itemFuncionarioEmpenhoContabil.valor] ] ];
    }
      
  }

}else{

  fonteLiquidacoesEmpenhos = Dados.contabilidade.v1.liquidacoesEmpenhos;
  filtroLiquidacoesEmpenhos = "numeroCadastro.numero in ($numDocOrigem,$numDocDestino) and entidade.id = $contextoExecucao.idEntidade and exercicio.ano = $exercicio and estadoCadastro.prontoOuEmConversao = true"
  dadosLiquidacoesEmpenhos = fonteLiquidacoesEmpenhos.busca(criterio: filtroLiquidacoesEmpenhos,campos: "id, valor, numeroCadastro(numero)")
  
  for (liq in dadosLiquidacoesEmpenhos) { 

    if(liq.numeroCadastro.numero == numDocOrigem){
      docOrigem = liq.id;
      valorDocOrigem = liq.valor;
    }else{
      docDestino = liq.id;
      valorDocDestino = liq.valor;
    }
  
  }

  if(valorDocOrigem == 0 || valorDocDestino == 0){ 
    suspender("[ERRO] O documento de ${valorDocOrigem == 0 ? 'origem' : 'destino'} selecionado é inválido.")
  }
  
  fonteFuncionarioLiquidacaoContabil = Dados.contabilidade.v1.funcionarioLiquidacaoContabil;
  camposFuncionarioLiquidacaoContabil = "id, liquidacao(id, valor, empenho(id,numeroCadastro.numero)), funcionario(id,nome,matricula), valor";
  filtroFuncionarioLiquidacaoContabil = "empenho.id in ($docOrigem,$docDestino) and empenho.entidade.id = $contextoExecucao.idEntidade and liquidacao.exercicio.ano = $exercicio and empenho.estadoCadastro.prontoOuEmConversao = true";
  
  if(matriculas.size() > 0){
    filtroFuncionarioLiquidacaoContabil += " and funcionario.id in (${matriculas.join(',')})"
  }
  
  dadosFuncionarioLiquidacaoContabil = fonteFuncionarioLiquidacaoContabil.busca(campos: camposFuncionarioLiquidacaoContabil, 
                                                                                criterio: filtroFuncionarioLiquidacaoContabil)
  
  for(itemFuncionarioLiquidacaoContabil in dadosFuncionarioLiquidacaoContabil) { 

    isDocOrigem = itemFuncionarioLiquidacaoContabil.liquidacao.empenho.id == docOrigem;

    if(!isDocOrigem){
      valorVinculadoDocDestino += itemFuncionarioEmpenhoContabil.valor;
      idEmpDestino = itemFuncionarioLiquidacaoContabil.liquidacao.empenho.id;
    }
  
    chave = [ id: itemFuncionarioLiquidacaoContabil.liquidacao.id,
              tipo: isDocOrigem ? "ORIGEM" : "DESTINO",
              documento: "LIQUIDAÇÃO" ];

    if(mapDados[chave]){
      listaFuncionarios = mapDados[chave].listaFuncionarios;

      listaFuncionarios << [ idVinculo: itemFuncionarioLiquidacaoContabil.id,
                             funcionario: itemFuncionarioLiquidacaoContabil.funcionario.id,
                             nome: itemFuncionarioLiquidacaoContabil.funcionario.nome,
                             matricula: itemFuncionarioLiquidacaoContabil.funcionario.matricula,
                             valor: itemFuncionarioLiquidacaoContabil.valor ];

      mapDados[chave] << [ listaFuncionarios: listaFuncionarios ];
    }else{
      mapDados[chave] = [ valor: itemFuncionarioLiquidacaoContabil.liquidacao.valor,
                          descricao: "",
                          numeroEmpenho: itemFuncionarioLiquidacaoContabil.liquidacao.empenho.numeroCadastro.numero,
                          listaFuncionarios: [[idVinculo: itemFuncionarioLiquidacaoContabil.id,
                                               funcionario: itemFuncionarioLiquidacaoContabil.funcionario.id,
                                               nome: itemFuncionarioLiquidacaoContabil.funcionario.nome,
                                               matricula: itemFuncionarioLiquidacaoContabil.funcionario.matricula,
                                               valor: itemFuncionarioLiquidacaoContabil.valor]] ];
    }
      
  }
  
}

//----------------------------------------

//DADOS DAS RETENÇÕES COM VÍNCULO

if(mapDados.size() > 0){

  if(tipoDoc == "E"){

    camposDescontos = "id,valor,funcionario(id,nome,matricula),retencaoEmpenho(empenho(id,numeroCadastro.numero),retencaoVinculo(id,retencaoExercicio.retencao.descricao))"
    criterioDescontos = "retencaoEmpenho.empenho.id in ($docOrigem,$docDestino)"
  
    if(matriculas.size() > 0){
      criterioDescontos += " and funcionario.id in (${matriculas.join(',')})"
    }
    
    movimentacaoDescontos = Dados.contabilidade.v1.funcionarioRetencaoContabil.lista(campos: camposDescontos,
                                                                                     criterio: criterioDescontos);
    for(mD in movimentacaoDescontos){
  
      chave = [ id: mD.retencaoEmpenho.retencaoVinculo.id,
                tipo: mD.retencaoEmpenho.empenho.id == docOrigem ? "ORIGEM" : "DESTINO",
                documento: "RETENÇÃO EMPENHO" ];
      
      if(mapDados[chave]){
        listaFuncionarios = mapDados[chave].listaFuncionarios;

        listaFuncionarios << [ idVinculo: mD.id,
                               funcionario: mD.funcionario.id,
                               nome: mD.funcionario.nome,
                               matricula: mD.funcionario.matricula,
                               valor: mD.valor ];

        mapDados[chave] << [ valor: mapDados[chave].valor + mD.valor,
                             listaFuncionarios: listaFuncionarios ];
      }else{
        mapDados[chave] = [ valor: mD.valor,
                            descricao: mD.retencaoEmpenho.retencaoVinculo.retencaoExercicio.retencao.descricao,
                            numeroEmpenho: mD.retencaoEmpenho.empenho.numeroCadastro.numero,
                            listaFuncionarios: [[ idVinculo: mD.id,
                                                  funcionario: mD.funcionario.id,
                                                  nome: mD.funcionario.nome,
                                                  matricula: mD.funcionario.matricula,
                                                  valor: mD.valor ]] ];
      }
      
    }

  }

  camposDescontosLiquidacao = "id,valor,funcionario(id,nome,matricula),retencaoLiquidacao(liquidacao(id,empenho(id,numeroCadastro.numero)),retencaoVinculo(id,retencaoExercicio.retencao.descricao))"
  criterioDescontosLiquidacao = "retencaoLiquidacao.empenho.id in ($docOrigem,$docDestino)"

  if(matriculas.size() > 0){
    criterioDescontosLiquidacao += " and funcionario.id in (${matriculas.join(',')})"
  }
  
  movimentacaoDescontosLiquidacao = Dados.contabilidade.v1.funcionarioRetencaoLiquidacaoContabil.lista(campos: camposDescontosLiquidacao,
                                                                                                       criterio: criterioDescontosLiquidacao);
  for(mD in movimentacaoDescontosLiquidacao){

    chave = [ id: mD.retencaoLiquidacao.retencaoVinculo.id,
              tipo: mD.retencaoLiquidacao.liquidacao.empenho.id == docOrigem ? "ORIGEM" : "DESTINO",
              documento: "RETENÇÃO LIQUIDAÇÃO" ];
    
    if(mapDados[chave]){
      listaFuncionarios = mapDados[chave].listaFuncionarios;

      listaFuncionarios << [ idVinculo: mD.id,
                             funcionario: mD.funcionario.id,
                             nome: mD.funcionario.nome,
                             matricula: mD.funcionario.matricula,
                             valor: mD.valor ];

      mapDados[chave] << [ valor: mapDados[chave].valor + mD.valor,
                           listaFuncionarios: listaFuncionarios ];
    }else{
      mapDados[chave] = [ valor: mD.valor,
                          descricao: mD.retencaoLiquidacao.retencaoVinculo.retencaoExercicio.retencao.descricao,
                          numeroEmpenho: mD.retencaoLiquidacao.liquidacao.empenho.numeroCadastro.numero,
                          listaFuncionarios: [[ idVinculo: mD.id,
                                                funcionario: mD.funcionario.id,
                                                nome: mD.funcionario.nome,
                                                matricula: mD.funcionario.matricula,
                                                valor: mD.valor ]] ];
    }
    
  }

  camposDescontosPagamento = "valor,funcionario(id,nome,matricula),retencaoPagamento(pagamento(id,empenho(id,numeroCadastro.numero)),retencaoVinculo(id,retencaoExercicio.retencao.descricao))"
  criterioDescontosPagamento = "retencaoPagamento.empenho.id in ($docOrigem,$docDestino)"

  if(matriculas.size() > 0){
    criterioDescontosPagamento += " and funcionario.id in (${matriculas.join(',')})"
  }
  
  movimentacaoDescontosPagamento = Dados.contabilidade.v1.funcionarioRetencaoPagamentoContabil.lista(campos: camposDescontosPagamento,
                                                                                                     criterio: criterioDescontosPagamento);
  for(mD in movimentacaoDescontosPagamento){

    chave = [ id: mD.retencaoPagamento.retencaoVinculo.id,
              tipo: mD.retencaoPagamento.pagamento.empenho.id == docOrigem ? "ORIGEM" : "DESTINO",
              documento: "RETENÇÃO PAGAMENTO" ];
    
    if(mapDados[chave]){
      listaFuncionarios = mapDados[chave].listaFuncionarios;

      listaFuncionarios << [ idVinculo: mD.id,
                             funcionario: mD.funcionario.id,
                             nome: mD.funcionario.nome,
                             matricula: mD.funcionario.matricula,
                             valor: mD.valor ];

      mapDados[chave] << [ valor: mapDados[chave].valor + mD.valor,
                           listaFuncionarios: listaFuncionarios ];
    }else{
      mapDados[chave] = [ valor: mD.valor,
                          descricao: mD.retencaoPagamento.retencaoVinculo.retencaoExercicio.retencao.descricao,
                          numeroEmpenho: mD.retencaoPagamento.pagamento.empenho.numeroCadastro.numero,
                          listaFuncionarios: [[ idVinculo: mD.id,
                                                funcionario: mD.funcionario.id,
                                                nome: mD.funcionario.nome,
                                                matricula: mD.funcionario.matricula,
                                                valor: mD.valor ]] ];
    }

  }

  // DADOS DE RETENÇÃO SEM VÍNCULO

  if(mapDados.find{it.key.tipo == "ORIGEM" && it.key.documento.expressao(~/RETENÇÃO/).encontrouPadrao()} && 
     mapDados.find{it.key.tipo == "DESTINO" && it.key.documento in documentos} == null){

    if(estagioEfetivacaoRetencao in ['LIQUIDACAO','INDIVIDUAL']){

      filtroLiquidacoes = tipoDoc == "E" ? "liquidacao.empenho.id = $docDestino" : "liquidacao.id = $docDestino";
      dadosLiquidacoes = Dados.contabilidade.v1.retencoes.liquidacoes.busca(criterio: filtroLiquidacoes,
                                                                            campos: "liquidacao(id, empenho(id,numeroCadastro.numero)), retencaoVinculo(valor, id, retencaoExercicio(retencao(descricao)))")
      
      for (item in dadosLiquidacoes) { 
  
        chave = [ id: item.retencaoVinculo.id,
                  tipo: "DESTINO",
                  documento: "RETENÇÃO LIQUIDAÇÃO" ];
        
        if(mapDados[chave]){
          mapDados[chave] << [ valor: mapDados[chave].valor + item.retencaoVinculo.valor ];
        }else{
          mapDados[chave] = [ valor: item.retencaoVinculo.valor,
                              descricao: item.retencaoVinculo.retencaoExercicio.retencao.descricao,
                              numeroEmpenho: item.liquidacao.empenho.numeroCadastro.numero,
                              listaFuncionarios: [] ];
        }
    
      }
  
    }

    if(estagioEfetivacaoRetencao in ['PAGAMENTO','INDIVIDUAL']){
  
      filtroPagamentos = tipoDoc == "E" ? "pagamento.empenho.id = $docDestino" : "pagamento.empenho.id = $idEmpDestino";
      dadosPagamentos = Dados.contabilidade.v1.retencoes.pagamentos.busca(criterio: filtroPagamentos,
                                                                          campos: "pagamento(id, empenho(id,numeroCadastro.numero)), retencaoVinculo(valor, id, retencaoExercicio(retencao(descricao)))")
  
      for (item in dadosPagamentos) {
  
        chave = [ id: item.retencaoVinculo.id,
                  tipo: "DESTINO",
                  documento: "RETENÇÃO PAGAMENTO" ];
        
        if(mapDados[chave]){
          mapDados[chave] << [ valor: mapDados[chave].valor + item.retencaoVinculo.valor ];
        }else{
          mapDados[chave] = [ valor: item.retencaoVinculo.valor,
                              descricao: item.retencaoVinculo.retencaoExercicio.retencao.descricao,
                              numeroEmpenho: item.liquidacao.empenho.numeroCadastro.numero,
                              listaFuncionarios: [] ];
        }
  
      }

    }

  }

}

if(mapDados.size() == 0){
  suspender("[ERRO] Não há funcionários vinculados ao documento de origem informado.")
}

if(matriculas){
  listaAviso = [];
  for(func in matriculas){
    if(mapDados.find{ it.key.tipo == "ORIGEM" && it.value.listaFuncionarios.find{ it.matricula in matriculas } } == null){
      listaAviso << func
    }
  }
  dadosFuncionarioContabil = Dados.contabilidade.v1.funcionarioContabil.lista(campos: "id, matricula, nome, cpf", criterio: "id in (${listaAviso.join(',')})")
  for (itemFuncionarioContabil in dadosFuncionarioContabil) { 
    imprimir "[AVISO] Não foi encontrado o funcionário $itemFuncionarioContabil.matricula - $itemFuncionarioContabil.nome no documento de origem."
  }
}

funcionariosOrigem = 0.0;
for(map in mapDados.findAll{it.key.tipo == "ORIGEM"}){

  if(tipoDoc == "E" ? map.key.documento in "EMPENHO" : map.key.documento in "LIQUIDAÇÃO"){
    for(func in map.value.listaFuncionarios){
      funcionariosOrigem += func.valor;
    }
  }else{
    if(map.value.descricao != ""){
      chave = [descricao: map.value.descricao];
      if(mapRetencoes[chave]){
        mapRetencoes[chave] << [valor: mapRetencoes[chave].valor + map.value.valor];
      }else{
        mapRetencoes[chave] = [valor: map.value.valor];
      }
    }
  }

}

if(funcionariosOrigem > valorDocDestino || (funcionariosOrigem + valorVinculadoDocDestino) > valorDocDestino){
  suspender("[ERRO] O valor total dos funcionários ($funcionariosOrigem) ultrapasssa o valor total do documento destino ($valorDocDestino) - valor já vinculado: $valorVinculadoDocDestino") //?
}

if(mapRetencoes.size() > 0) {

  for(map in mapRetencoes){
    valorRet = 0.0;
    dadosRetencao = mapDados.find{ it.key.tipo == "DESTINO" && it.key.documento in documentos && it.value.descricao == map.key.descricao }; //&& it.key.documento.expressao(~/RETENÇÃO/).encontrouPadrao()
    if(dadosRetencao == null){ 
      suspender("[ERRO] A retenção $map.key.descricao do documento origem não está presente no documento destino.")
    }else{
      if(map.value.valor > dadosRetencao.value.valor){
        suspender("[ERRO] O valor da retenção $map.key.descricao ($map.value.valor) ultrapassa o valor do documento destino ($dadosRetencao.value.valor).")
      }
    }
  }

}

arq = Arquivo.novo("Arquivo de conferência".concat(".csv"),'csv',[delimitador:';'])
arq.escrever("Empenho; Matrícula; Nome; Valor Funcionário; Valor Retenção;")
arq.novaLinha();

def adicionaLinha = { func ->
  arq.escrever(numDocDestino);
  arq.escrever(func.matricula);
  arq.escrever(func.nome);
  arq.escrever(func.valor);
  arq.escrever(0);
  arq.novaLinha();
}

if(!mapDados.findAll{ it.key.documento == "EMPENHO" && it.key.tipo == "ORIGEM" }.isEmpty() && 
   !mapDados.findAll{ it.key.documento == "EMPENHO" && it.key.tipo == "DESTINO" }.isEmpty()){

  for(map in mapDados.findAll{ it.key.documento == "EMPENHO" && it.key.tipo == "ORIGEM" }){

    for(func in map.value.listaFuncionarios){
    
      jsonLoteEnvio = [];
      jsonEnvio = [ idIntegracao: "$docDestino",
                    content: [ funcionario: [ id: func.funcionario ],
                               empenho: [ id: docDestino ],
                               exercicio: exercicio,
                               valor: func.valor ] ];
      jsonLoteEnvio += jsonEnvio;

      if(!jsonLoteEnvio.isEmpty()){
        resultEnvio = utilitariosSL.setEnvioLote(tipo: "Inclusão empenho destino", url: "funcionarios-empenhos", verbo: "POST", jsonLote: jsonLoteEnvio);
      }

      situacao = 'AGUARDANDO_EXECUCAO';
      for(renv in resultEnvio){

        if(renv.codigoRetorno in [200,201] == false){
          suspender("[ERRO] Funcionário: $func.nome - Código do erro: $renv.codigoRetorno ")
        }
  
        while(situacao in ['AGUARDANDO_EXECUCAO','EXECUTANDO']){
          consultaDados = utilitariosSL.getInfoEnvio(tipo: "Lote", url: "lotes/${JSON.ler(renv.retornoEnvio).idLote}", verbo: "GET");
          esperar 1.segundos
          situacao = consultaDados.status;
        }
  
      }

      adicionaLinha(func);

      jsonLoteDelete = [];    
      jsonEnvio = [ idIntegracao: "$map.key.id",
                    idGerado: [ id: func.idVinculo ],
                    content: [ exercicio: exercicio ] ];
      jsonLoteDelete += jsonEnvio;
      resultEnvio = utilitariosSL.setEnvioLote(tipo: "Exclusão empenho origem", url: "funcionarios-empenhos", verbo: "DELETE", jsonLote: jsonLoteDelete);

    }

  }

}

if(!mapDados.findAll{ it.key.documento == "LIQUIDAÇÃO" && it.key.tipo == "ORIGEM" }.isEmpty() && 
   !mapDados.findAll{ it.key.documento == "LIQUIDAÇÃO" && it.key.tipo == "DESTINO" }.isEmpty()){

  for(map in mapDados.findAll{ it.key.documento == "LIQUIDAÇÃO" && it.key.tipo == "ORIGEM" }){

    for(func in map.value.listaFuncionarios){
    
      jsonLoteEnvio = [];
      jsonEnvio = [ idIntegracao: "$docDestino",
                    content: [ funcionario: [ id: func.funcionario ],
                               liquidacao: [ id: docDestino ],
                               exercicio: exercicio,
                               valor: func.valor ] ];
      jsonLoteEnvio += jsonEnvio;

      if(!jsonLoteEnvio.isEmpty()){
        resultEnvio = utilitariosSL.setEnvioLote(tipo: "Inclusão liquidação destino", url: "funcionarios-liquidacoes", verbo: "POST", jsonLote: jsonLoteEnvio);
      }

      situacao = 'AGUARDANDO_EXECUCAO';
      for(renv in resultEnvio){

        if(renv.codigoRetorno in [200,201] == false){
          suspender("[ERRO] Funcionário: $func.nome - Código do erro: $renv.codigoRetorno ")
        }
  
        while(situacao in ['AGUARDANDO_EXECUCAO','EXECUTANDO']){
          consultaDados = utilitariosSL.getInfoEnvio(tipo: "Lote", url: "lotes/${JSON.ler(renv.retornoEnvio).idLote}", verbo: "GET");
          esperar 1.segundos
          situacao = consultaDados.status;
        }
  
      }

      adicionaLinha(func);

      jsonLoteDelete = [];    
      jsonEnvio = [ idIntegracao: "$map.key.id",
                    idGerado: [ id: func.idVinculo ],
                    content: [ exercicio: exercicio ] ];
      jsonLoteDelete += jsonEnvio;
      resultEnvio = utilitariosSL.setEnvioLote(tipo: "Exclusão liquidação origem", url: "funcionarios-liquidacoes", verbo: "DELETE", jsonLote: jsonLoteDelete);

    }

  }

}

if(funcionariosOrigem > 0 &&
   !mapDados.findAll{ it.key.documento.expressao(~/RETENÇÃO/).encontrouPadrao() && it.key.tipo == "ORIGEM" }.isEmpty() && 
   !mapDados.findAll{ it.key.documento in documentos && it.key.tipo == "DESTINO" }.isEmpty()){

  for(map in mapDados.findAll{ it.key.documento.expressao(~/RETENÇÃO/).encontrouPadrao() && it.key.tipo == "ORIGEM" }){

    idRetencaoDestino = mapDados.find{ it.key.documento.expressao(~/RETENÇÃO/).encontrouPadrao() && it.key.tipo == "DESTINO" && it.value.descricao == map.value.descricao }?.key?.id?:0;

    for(func in map.value.listaFuncionarios){
    
      jsonLoteEnvio = [];
      jsonEnvio = [ idIntegracao: "$idRetencaoDestino",
                    content: [ funcionario: [ id: func.funcionario ],
                               retencaoVinculo: [ id: idRetencaoDestino ],
                               exercicio: exercicio,
                               valor: func.valor ] ];
      jsonLoteEnvio += jsonEnvio;

      if(!jsonLoteEnvio.isEmpty()){
        resultEnvio = utilitariosSL.setEnvioLote(tipo: "Inclusão retenção destino", url: "funcionarios-retencoes", verbo: "POST", jsonLote: jsonLoteEnvio);
      }

      situacao = 'AGUARDANDO_EXECUCAO';
      for(renv in resultEnvio){

        if(renv.codigoRetorno in [200,201] == false){
          suspender("[ERRO] Funcionário: $func.nome - Código do erro: $renv.codigoRetorno ")
        }
  
        while(situacao in ['AGUARDANDO_EXECUCAO','EXECUTANDO']){
          consultaDados = utilitariosSL.getInfoEnvio(tipo: "Lote", url: "lotes/${JSON.ler(renv.retornoEnvio).idLote}", verbo: "GET");
          esperar 1.segundos
          situacao = consultaDados.status;
        }
  
      }

      adicionaLinha(func);

      jsonLoteDelete = [];    
      jsonEnvio = [ idIntegracao: "$map.key.id",
                    idGerado: [ id: func.idVinculo ],
                    content: [ exercicio: exercicio ] ];
      jsonLoteDelete += jsonEnvio;
      resultEnvio = utilitariosSL.setEnvioLote(tipo: "Exclusão retenção origem", url: "funcionarios-retencoes", verbo: "DELETE", jsonLote: jsonLoteDelete);

    }

  }

}

Resultado.arquivo(arq);