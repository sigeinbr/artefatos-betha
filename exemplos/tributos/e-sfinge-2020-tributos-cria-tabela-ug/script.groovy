Fonte_Tributos = Dados.tributos.v2;

NOME_TABELA = "e-Sfinge UG"; 

tabelaIntegracao = [
  descricao: NOME_TABELA,
  campos   : [
    [
      descricao: "Nome",
      index    : 0,
      exibe    : true,
      tamanho  : 100,
      tipo     : "TEXTO"
    ],
    [
      descricao: "Código TCE",
      index    : 1,
      exibe    : true,
      tamanho  : 10,
      tipo     : "TEXTO"
    ]    
  ]
];

retorno = Fonte_Tributos.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);

buscaTabAux = Fonte_Tributos.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA'", primeiro: true);
codTab = buscaTabAux.codigoTabelaAuxiliar;

retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: 'Código da Unidade Gestora'
]);