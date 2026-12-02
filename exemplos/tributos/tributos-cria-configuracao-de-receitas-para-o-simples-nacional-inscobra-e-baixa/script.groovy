Fonte_Tributos = Dados.tributos.v2 ;
fonteTabelasAuxiliares = Fonte_Tributos.tabelasAuxiliares;
filtroTabelasAuxiliares = "descricao = 'Configuração de receitas do Simples Nacional'"
dadosTabelasAuxiliares = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliares, primeiro:true )

existeTabela = {
  se (!dadosTabelasAuxiliares.codigoTabelaAuxiliar ) {
    
    NOME_TABELA = "Configuração de receitas do Simples Nacional";
    tabelaIntegracao = [
      descricao: NOME_TABELA,
      campos   : [
        [
          descricao: "Abreviatura do credito tributário (econômicos)",
          index    : 0,
          exibe    : true,
          tamanho  : 10,
          tipo     : "TEXTO"
        ],
        [
          descricao: "Abreviatura da receita do credito tributário (econômicos)",
          index    : 1,
          exibe    : true,
          tamanho  : 10,
          tipo     : "TEXTO"
        ],
        
        [
          descricao: "Abreviatura do credito tributário (receitas diversas)",
          index    : 2,
          exibe    : true,
          tamanho  : 10,
          tipo     : "TEXTO"
        ],
        
        [
          descricao: "Abreviatura da receita do credito tributário (receitas diversas)",
          index    : 3,
          exibe    : true,
          tamanho  : 10,
          tipo     : "TEXTO"
        ],
        
        [
          descricao: "Abreviatura da receita do credito tributário (econômicos) - Multa de Ofício",
          index    : 4,
          exibe    : true,
          tamanho  : 10,
          tipo     : "TEXTO"
        ],
        
        [
          descricao: "Abreviatura da receita do credito tributário (receitas diversas) - Multa de Ofício",
          index    : 5,
          exibe    : true,
          tamanho  : 10,
          tipo     : "TEXTO"
        ],
      ]
    ];
    
    retorno = Fonte_Tributos.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
  }
}

abreviaturaReceita = { param_tipo ->
  buscaDadosConfiguracao = Fonte_Tributos.tabelaAuxiliar.registros.busca(parametros:["codigoTabelaAuxiliar":dadosTabelasAuxiliares.codigoTabelaAuxiliar],primeiro:true);
  
  // ALTERAÇÃO REALIZADA APÓS A PUBLICAÇÃO DO NOVO INSCOBRA, ONDE AMBAS USAM O MESMO COMPONENTE, POREM APENAS O INSCOBRA PRECISSA DOS 6 CAMPOS PARA VALIDAÇÃO
  se(param_tipo == 'simples'){
    se (!buscaDadosConfiguracao.campo1 || !buscaDadosConfiguracao.campo2 || !buscaDadosConfiguracao.campo3 || !buscaDadosConfiguracao.campo4){
      Notificacao
      .nova('Não existem receitas parametrizadas para configura-las acesse: Configurando >> Tabelas >> Cadastros gerais >> "Configuração de receitas do Simples Nacional"  e preeencha os dados requiridos.' )
      .para(usuario.id)
      .enviar();
      suspender 'Não existem receitas parametrizadas para configura-las acesse: Configurando >> Tabelas >> Cadastros gerais >> "Configuração de receitas do Simples Nacional"  e preeencha os dados requiridos.' ;
    }
  } senao {
    se (!buscaDadosConfiguracao.campo1 || !buscaDadosConfiguracao.campo2 || !buscaDadosConfiguracao.campo3 || !buscaDadosConfiguracao.campo4 || !buscaDadosConfiguracao.campo5 || !buscaDadosConfiguracao.campo6 ){
      Notificacao
      .nova('Não existem receitas parametrizadas para configura-las acesse: Configurando >> Tabelas >> Cadastros gerais >> "Configuração de receitas do Simples Nacional"  e preeencha os dados requiridos.' )
      .para(usuario.id)
      .enviar();
      suspender 'Não existem receitas parametrizadas para configura-las acesse: Configurando >> Tabelas >> Cadastros gerais >> "Configuração de receitas do Simples Nacional"  e preeencha os dados requiridos.' ;
    }
  }
  
  creditoEconomico =  buscaDadosConfiguracao.campo1 ;
  receitaEconomico = buscaDadosConfiguracao.campo2 ;
  creditoReceitasDiversas = buscaDadosConfiguracao.campo3 ;
  receitaReceitasDiversas = buscaDadosConfiguracao.campo4 ;
  receitaMultaEconomico = buscaDadosConfiguracao.campo5 ;
  receitaMultaReceitasDiversas = buscaDadosConfiguracao.campo6 ;
  return [
    creditoEconomico  : creditoEconomico,
    receitaEconomico  : receitaEconomico,
    creditoReceitasDiversas : creditoReceitasDiversas,
    receitaReceitasDiversas : receitaReceitasDiversas,
    receitaMultaEconomico  : receitaMultaEconomico,
    receitaMultaReceitasDiversas : receitaMultaReceitasDiversas
  ]
}



Scripts.exportar(abreviaturaReceita: abreviaturaReceita, existeTabela: existeTabela);