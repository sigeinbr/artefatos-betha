// Cria tabela de Configurações para Registro do Boleto

Fonte_Tributos = Dados.tributos.v2 ;
fonteTabelasAuxiliares = Fonte_Tributos.tabelasAuxiliares;
filtroTabelasAuxiliares = "descricao = 'Configuração Dados API - BB'"
dadosTabelasAuxiliares = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliares, primeiro:true )

se (!dadosTabelasAuxiliares.codigoTabelaAuxiliar ) {
  
  NOME_TABELA = "Configuração Dados API - BB";
  tabelaIntegracao = [
    descricao: NOME_TABELA,
    campos   : [
      [
        descricao: "App Key",
        index    : 0,
        exibe    : true,
        tamanho  : 255,
        tipo     : "TEXTO"
      ],      
      [
        descricao: "ClientID",
        index    : 1,
        exibe    : true,
        tamanho  : 255,
        tipo     : "TEXTO"
      ],
      [
        descricao: "Client_secret",
        index    : 2,
        exibe    : true,
        tamanho  : 300,
        tipo     : "TEXTO"
      ],
      
      [
        descricao: "Autorization",
        index    : 3,
        exibe    : true,
        tamanho  : 600,
        tipo     : "TEXTO"
      ],
      [
        descricao: "Nome da Entidade",
        index    : 4,
        exibe    : true,
        tamanho  : 100,
        tipo     : "TEXTO"
      ], 
      [
        descricao: "CNPJ da Entidade (formatado)",
        index    : 5,
        exibe    : true,
        tamanho  : 18,
        tipo     : "TEXTO"
      ],
      [
        descricao: "Ambiente (PRODUCAO ou HOMOLOGACAO)",
        index    : 6,
        exibe    : true,
        tamanho  : 11,
        tipo     : "TEXTO"
      ],
      [
        descricao: "Mesma Entidade do Tributos (SIM ou NAO)",
        index    : 7,
        exibe    : true,
        tamanho  : 3,
        tipo     : "TEXTO"
      ],
      [
        descricao: "Numero da Configuração da API",
        index    : 8,
        exibe    : true,
        tipo     : "NUMERO"
      ],
    ]
  ];
  retorno = Fonte_Tributos.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);
}

// Cria tabela de configurações Negociais do Boleto
Fonte_Tributos = Dados.tributos.v2 ;
fonteTabelasAuxiliares = Fonte_Tributos.tabelasAuxiliares;
filtroTabelasAuxiliaresN = "descricao = 'Configuração Registro Pix - BB Negocial'"
dadosTabelasAuxiliaresN = fonteTabelasAuxiliares.busca(criterio: filtroTabelasAuxiliaresN, primeiro:true )

se (!dadosTabelasAuxiliaresN.codigoTabelaAuxiliar ) {
  
  NOME_TABELA = "Configuração Registro Pix - BB Negocial";
  tabelaIntegracaoN = [
    descricao: NOME_TABELA,
    campos   : [
      [
        descricao: "Número do Convênio",
        index    : 0,
        exibe    : true,
        tipo     : "NUMERO"
      ],
      
      [
        descricao: "Qtd de dias para o Banco receber após Vencido",
        index    : 1,
        exibe    : true,
        tipo     : "NUMERO"
      ],
      
      [
        descricao: "Qtd de dias para o Banco Protestar após Vencimento",
        index    : 2,
        exibe    : true,
        tipo     : "NUMERO"
      ],
      [
        descricao: "Qtd de dias para o Banco Negativar após Vencimento",
        index    : 3,
        exibe    : true,
        tipo     : "NUMERO"
      ],
      [
        descricao: "Órgão Negativador (0 Nao, 10 SERASA ou 11 Outros)",
        index    : 4,
        exibe    : true,
        tipo     : "NUMERO"
      ],
      [
        descricao: "Valor em percentual de multa, para Titulo Vencido",
        index    : 5,
        exibe    : true,
        tamanho  : 5,
        tipo     : "NUMERO_DECIMAL"
      ],
      [
        descricao: "Valor em percentual de Juros, para Titulo Vencido",
        index    : 6,
        exibe    : true,
        tamanho  : 5,
        tipo     : "NUMERO_DECIMAL"
      ],
      [
        descricao: "Variação da Carteira",
        index    : 7,
        exibe    : true,
        tipo     : "NUMERO"
      ],
      [
        descricao: "Aceita PIX (SIM ou NAO)",
        index    : 8,
        exibe    : true,
        tamanho  : 3,
        tipo     : "TEXTO"
      ],
      [
        descricao: "Número da Configuração da API",
        index    : 9,
        exibe    : true,
        tipo     : "NUMERO"
      ],
    ]
  ];
  
  retorno = Fonte_Tributos.tabelasAuxiliares.cria(conteudo: tabelaIntegracaoN);
}