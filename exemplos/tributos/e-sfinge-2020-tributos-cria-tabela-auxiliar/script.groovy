Fonte_Tributos = Dados.tributos.v2;

NOME_TABELA = "Tabelas e-Sfinge WS"; 

tabelaIntegracao = [
  descricao: NOME_TABELA,
  campos   : [
    [
      descricao: "Código TCE",
      index    : 0,
      exibe    : true,
      tamanho  : 255,
      tipo     : "TEXTO"
    ],
    [
      descricao: "Tabela TCE",
      index    : 1,
      exibe    : true,
      tamanho  : 2,
      tipo     : "TEXTO"
    ],
    [
      descricao: "Campo Adicional",
      index    : 2,
      exibe    : true,
      tamanho  : 255,
      tipo     : "TEXTO"
    ],
    [
      descricao: "Campo Selecionado",
      index    : 3,
      exibe    : true,
      tamanho  : 255,
      tipo     : "TEXTO"
    ],
    
  ]
];

retorno = Fonte_Tributos.tabelasAuxiliares.cria(conteudo: tabelaIntegracao);

buscaTabAux = Fonte_Tributos.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA'", primeiro: true);
codTab = buscaTabAux.codigoTabelaAuxiliar;

retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '01 – Residencial',
  campo2: '90',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '02 – Comercial',
  campo2: '90',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '03 – Industrial',
  campo2: '90',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '04 – Prestação de Serviço',
  campo2: '90',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '05 – Outros',
  campo2: '90',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '06 – Imóvel rural',
  campo2: '90',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '97 –Extinção da Inscrição Imobiliária por mudança de número de Inscrição Imobiliária',
  campo2: '90',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '98 –Extinção da Inscrição Imobiliária por fusão/desmembramento',
  campo2: '90',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '99 –Extinção da Inscrição Imobiliária outros motivos',
  campo2: '90',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '01 – Terreno (não edificado)',
  campo2: '91',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '02 – Apartamento',
  campo2: '91',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '03 – Casa',
  campo2: '91',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '04 - Sala Comercial ou Loja',
  campo2: '91',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '05 – Galpão',
  campo2: '91',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '06 – Garagem',
  campo2: '91',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: '07 - Outros',
  campo2: '91',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: 'Área Territorial Total do Imóvel',
  campo2: '99',
  campo4: 'vlCampo',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: 'Fração Ideal',
  campo2: '99',
  campo4: 'vlCampo',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: 'Área Edificada do Imóvel',
  campo2: '99',
  campo4: 'vlCampo',
]);
retorno = Fonte_Tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
  campo1: 'Valor Venal do Imóvel',
  campo2: '99',
  campo4: 'vlCampo',
]);