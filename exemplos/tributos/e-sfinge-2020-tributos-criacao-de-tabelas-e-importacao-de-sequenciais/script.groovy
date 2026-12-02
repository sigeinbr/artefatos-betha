/*

//GERAR CSV USANDO O SEGUINTE SCRIPT

select i_lanctos,
        (select first id_cloud from bethadba.cloud_lanctos lc where le.i_lanctos = lc.i_lanctos) as i_lancto_cloud, 
         i_lanctos_esfinge, tipo_credito,ano, data_lancto,valor_lancado        
        from bethadba.esfinge_tributos_lancamentos le
        where i_lanctos <> '' 
        and i_lancto_cloud <> '' 
        and i_lanctos_esfinge <> '' 
        and ano <> ''
     order by 3;
output to 'C:\Betha\SequenciaisDesktop.csv' quote '';


select 0;
output to 'C:\Betha\SequenciaisDesktop.csv' append;

select  ae.i_pagtos,
        acl.i_pagtos_cloud,
        ae.i_arrecadacoes_esfinge, 
        ae.data_arrecadacao, 
        ae.ano_pgto, 
        ae.tipo_arrecadacao, 
        ae.valor_arrecadacao,         
        substr(bethadba.dbf_ret_rubrica(rec.i_receitas, 'V', ano_Pgto, 9999, 1),2,8) as rub
from    bethadba.esfinge_tributos_arrecadacoes_lancamentos ae, 
        bethadba.cloud_pagamentos_detalhes acl, 
        bethadba.cloud_receitas rec
where ae.i_pagtos = acl.i_pagtos
        and rec.id_cloud = acl.i_receitas_cloud
        and ae.i_pagtos = acl.i_pagtos
        and ae.i_pagtos <> '' 
        and ae.i_arrecadacoes_esfinge <> '' 
        and ae.ano <> '' 
        and ae.tipo_arrecadacao <> '' 
        and trim(rub) = trim(ae.rubrica)
        group by ae.i_pagtos,acl.i_pagtos_cloud,rub,ae.i_arrecadacoes_esfinge,ae.data_arrecadacao, ae.ano_pgto, ae.tipo_arrecadacao, ae.valor_arrecadacao, ae.rubrica
    order by 3;
output to 'C:\Betha\SequenciaisDesktop.csv' quote '' append;

*/
fonte_tributos = Dados.tributos.v2;
csvEntrada = Arquivo.ler(parametros.arq,'csv', [delimitador:';'])

NOME_TABELA = "Sequenciais e-Sfinge para os lançamentos"

buscaTabAux = fonte_tributos.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA'", primeiro: true)

if(!buscaTabAux){

  tabela_seq_lanctos = [
    descricao: NOME_TABELA,
    campos   : [
      [
        descricao: "id_lancto_desktop",
        index    : 0,
        exibe    : true,
        tamanho  : 255,
        tipo     : "TEXTO"
      ],
      [
        descricao: "id_lancto_cloud",
        index    : 1,
        exibe    : true,
        tamanho  : 255,
        tipo     : "TEXTO"
      ],
      [
        descricao: "sequencialTCE",
        index    : 2,
        exibe    : true,
        tamanho  : 255,
        tipo     : "TEXTO"
      ],
      [
        descricao: "tipo_credito",
        index    : 3,
        exibe    : true,
        tamanho  : 4,
        tipo     : "TEXTO"
      ],
      [
        descricao: "ano",
        index    : 4,
        exibe    : true,
        tamanho  : 4,
        tipo     : "TEXTO"
      ],
      [
        descricao: "data_lancto",
        index    : 5,
        exibe    : true,
        tamanho  : 10,
        tipo     : "TEXTO"
      ],
      [
        descricao: "valor",
        index    : 6,
        exibe    : true,
        tamanho  : 255,
        tipo     : "TEXTO"
      ]      
    ]
  ];
  retorno = fonte_tributos.tabelasAuxiliares.cria(conteudo: tabela_seq_lanctos);
  buscaTabAux = fonte_tributos.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA'", primeiro: true)
}

codTab = buscaTabAux.codigoTabelaAuxiliar;

nLancamentos = 0;

while(csvEntrada.contemProximaLinha()){

  valores = csvEntrada.lerLinha().split(';')

  if(!valores[0].toInteger())
    break;

  retorno = fonte_tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
    campo1: valores[0]?:'0',
    campo2: valores[1]?:'0',
    campo3: valores[2]?:'0',
    campo4: valores[3]?:'0',
    campo5: valores[4]?:'0',
    campo6: valores[5]?:'0',
    campo7: valores[6]?:'0',
  ]);
  nLancamentos++
}

NOME_TABELA = "Sequenciais e-Sfinge para os pagamentos"

buscaTabAux = fonte_tributos.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA'", primeiro: true)

if(!buscaTabAux){

  tabela_seq_pagtos = [
    descricao: NOME_TABELA,
    campos   : [
      [
        descricao: "id_pagto_desktop",
        index    : 0,
        exibe    : true,
        tamanho  : 255,
        tipo     : "TEXTO"
      ],
      [
        descricao: "id_pagto_cloud",
        index    : 1,
        exibe    : true,
        tamanho  : 255,
        tipo     : "TEXTO"
      ],
      [
        descricao: "sequencialTCE",
        index    : 2,
        exibe    : true,
        tamanho  : 255,
        tipo     : "TEXTO"
      ],
        [
        descricao: "data_pagamento",
        index    : 3,
        exibe    : true,
        tamanho  : 10,
        tipo     : "TEXTO"
      ],
        [
        descricao: "ano",
        index    : 4,
        exibe    : true,
        tamanho  : 4,
        tipo     : "TEXTO"
      ],
      [
        descricao: "tipo_arrecadacao",
        index    : 5,
        exibe    : true,
        tamanho  : 4,
        tipo     : "TEXTO"
      ],
      [
        descricao: "valor",
        index    : 6,
        exibe    : true,
        tamanho  : 255,
        tipo     : "TEXTO"
      ],
        [
        descricao: "rubrica",
        index    : 7,
        exibe    : true,
        tamanho  : 8,
        tipo     : "TEXTO"
      ]      
    ]
  ];

  retorno = fonte_tributos.tabelasAuxiliares.cria(conteudo: tabela_seq_pagtos);
  buscaTabAux = fonte_tributos.tabelasAuxiliares.busca(criterio: "descricao = '$NOME_TABELA'", primeiro: true)
}

codTab = buscaTabAux.codigoTabelaAuxiliar;

nPagamentos = 0
while(csvEntrada.contemProximaLinha()){

  valores = csvEntrada.lerLinha().split(';')

  retorno = fonte_tributos.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
    campo1: valores[0]?:'0',
    campo2: valores[1]?:'0',
    campo3: valores[2]?:'0',
    campo4: valores[3]?:'0',
    campo5: valores[4]?:'0',
    campo6: valores[5]?:'0',
    campo7: valores[6]?:'0',
    campo8: valores[7]?:'0',
  ]);
  nPagamentos++
}

imprimir "N° lanctos inseridos: $nLancamentos | N° pagtos inseridos: $nPagamentos"