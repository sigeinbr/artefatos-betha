//INICIO
id = parametros.integracaoContabilId.valor;
motivo = 'Cancelamento de lançamentos'; 
segmentoA = 0 ;
receitas = Dados.tributos.v2.integracoesContabeisReceitas;

integracao = Dados.arrecadacao.v1.integrarDados;
idIntegracaoOrigem = '';
enumerador = importar("enumerador");

/* Busca dados da tabela auxiliar para receitas */
tabelaAuxiliarReceitas = Dados.tributos.v2.tabelasAuxiliares.busca(criterio: "descricao = 'Rubricas'", primeiro: true);
codigoTabelaReceitas = tabelaAuxiliarReceitas.codigoTabelaAuxiliar;

/*Busca dados do retorno da interação dos lançamentos importada*/
tabelaAuxiliarRetornoSapo = Dados.tributos.v2.tabelasAuxiliares.busca(criterio: "descricao = 'Retorno Arrecadações SAPO'", primeiro: true);
codigoTabelaRetornoSapo = tabelaAuxiliarRetornoSapo.codigoTabelaAuxiliar;

/*Cria nome do arquivo*/
nomeArquivo = "estornoReceitaLancada${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.txt";
arquivo = Arquivo.novo(nomeArquivo, 'txt', [ encoding: 'iso-8859-1' ]);

/*Busca informação detalhada da receita estornada*/
fonteIntegracoesContabeisDetalhamentos = Dados.tributos.v2.integracoesContabeisDetalhamentos;
filtroIntegracoesContabeisDetalhamentos = "integracoesContabeis.id = $id"
dadosIntegracoesContabeisDetalhamentos = fonteIntegracoesContabeisDetalhamentos.busca(criterio: filtroIntegracoesContabeisDetalhamentos)
percorrer (dadosIntegracoesContabeisDetalhamentos) { itemIntegracoesContabeisDetalhamentos ->
  imprimir 'itemIntegracoesContabeisDetalhamentos -----------> ' + itemIntegracoesContabeisDetalhamentos;
  idIntegracaoEstornada =  itemIntegracoesContabeisDetalhamentos.identificacaoIntegracaoOrigem;
  valorReceita = itemIntegracoesContabeisDetalhamentos.valorTributo;
}


receitasAIntegrar = receitas.busca(criterio: "integracoesContabeis.id = " + id);

percorrer(receitasAIntegrar) { item ->
  imprimir item;
  valorLote = item.valorTributo ;
  exercicio = item.ano;
  descricaoReceita = item.receitas.descricao;
  abreviaturaReceita = item.receitas.abreviatura;
  
  criterios = ["campo2 is not null", "campo1 = '$exercicio'", "campo8 = '$descricaoReceita'", "campo5 = 'TRIBUTO'"];
  buscaValorTabRec = Dados.tributos.v2.tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: codigoTabelaReceitas], criterio: criterios.join(' and '), primeiro: true);
  
  se(!buscaValorTabRec) {
    suspender "A receita  '" + descricaoReceita + "' e tipo  TRIBUTO não possui dados na tabela auxiliar 'Rubricas' utizando critérios de convenio = '" + descricaoReceita + "' , Ano = '" + exercicio + "' ";
  };
    
   
  buscaValorTabRetorno = Dados.tributos.v2.tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: codigoTabelaRetornoSapo], criterio: "campo2 = '$idIntegracaoEstornada'");
  se(!buscaValorTabRetorno) {
    suspender "O lançamento de receita não foi integrado com o sistema de contabilidade!";
  };
    
    percorrer(buscaValorTabRetorno){buscaLote ->
      loteSAPO =  Caracteres.repetir('0', 6 - (buscaLote.campo5).tamanho()) + buscaLote.campo5  ; 
      
    };
      
  valorReceita =  Caracteres.repetir('0', 16-(((item.valorTributo + '').expressao(~/[.]/).substituirPor("")).tamanho())) + (item.valorTributo + '').expressao(~/[.]/).substituirPor("") ; 
  situacao = enumerador.converter(item.situacao).valor;
  dataIntegracao = Datas.formatar(Datas.hoje(), 'ddMMyyyy');
  
  se( buscaValorTabRec.campo10 && buscaValorTabRec.campo10 !='0' ){
    idEntidade = Caracteres.repetir('0', 3 - (buscaValorTabRec.campo10).tamanho()) + buscaValorTabRec.campo10;
    rubrica = buscaValorTabRec.campo2 + Caracteres.repetir('0', 15 - ('' + buscaValorTabRec.campo2).tamanho());
  }
  /* Segmento A */
  imprimir 'Segmento A ';  
  se (segmentoA == 0 ) {
    //idIntegracaoDoEstorno = Caracteres.repetir('0', 19-((id +'').tamanho())) + id; 
    idIntegracaoEstornada = Caracteres.repetir('0', 19-((idIntegracaoEstornada +'').tamanho())) + idIntegracaoEstornada;
    hash = Execucao.atual.protocolo.substituir('-', '').sobrepor(29, 3, idEntidade);
    arquivo.escrever("A${exercicio}${idEntidade}${idIntegracaoEstornada}${hash}");
    arquivo.novaLinha();
    segmentoA = 1; 
  };  
    
    motivo = motivo + Caracteres.repetir('', 15 - ('' + motivo).tamanho());
  /*Segmento C */
  arquivo.escrever("C${idEntidade}${rubrica}${dataIntegracao}${valorReceita}${motivo}");
  arquivo.novaLinha();
}

Resultado.arquivo(arquivo);
Resultado.nome("estornoReceitaLancada${abreviaturaReceita}${idEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");

/*Ajustando dados Integração */
dataHora = Datas.hoje();
dtIntegracao = dataHora.formatar('yyyy-MM-dd');

buscaTabAux = Dados.tributos.v2.tabelasAuxiliares.busca(criterio: "descricao = 'Configuração contábil desktop'", primeiro: true);
imprimir buscaTabAux;

se(!buscaTabAux) {
  suspender " O cadastro da configuração da integração contábil não está criado, favor criar-lo a partir da funcionalidade 'Cadastros Gerais' ou executar novamente o script '[Tributos] Rubricas (Integração Desktop)' responsável pela sua criação  !" ;
} ;
 
  
codTab =  buscaTabAux.codigoTabelaAuxiliar ;
imprimir 'codTab';
buscaToken = Dados.tributos.v2.tabelaAuxiliar.registros.busca(parametros:["codigoTabelaAuxiliar":codTab]);

percorrer (buscaToken) { itemRegistros ->
  tokenAtualiza =   "Bearer" + '  ' + itemRegistros.campo2 ;
}

se(tokenAtualiza == 'Bearer  0') {
  suspender " Não existe token de conversão cadastrado para este processo, isto impede que a situação da integração fique como 'Contabilizado', solicite o token junto ao setor de senhas e infome na configuração da integração contábil localizzada nos 'Cadastros Gerais' ou copie e edite este script retirando esta verificação!" ;
};
  
  imprimir 'tokenAtualiza ---> ' + tokenAtualiza ; 
json = [
  [
    "idIntegracao":id,
    "integracoesContabeisDadosIntegrados": [
      "agencia": null,
      "banco": null,
      "cnpj": null,
      "dataIntegracao": dtIntegracao,
      "digitoAgencia":null,
      "digitoConta": null,
      "exercicio": exercicio,
      "formasRecebimento": null,
      "idLoteIntegracao":idIntegracaoEstornada,
      "identificacaoIntegracao" :id,
      "identIntegracaoEstornada":idIntegracaoEstornada,
      "idIntegracoesContabeis":id,
      "nomeEntidade": null,
      "numeroConta": null,
      "situacaoIntegracao": "CONTABILIZADA",
      "tipoProcessamentoDivida":null,
      "valorLote":valorLote,
      "identificacaoIntegracao" : id
    ],
  ],
];

imprimir json;  


servicoAtualiza = 'integracoesContabeisDadosIntegrados';
integraReceitas =  importar 'postsl';

enviar = integraReceitas.registrar(tokenAtualiza,json,servicoAtualiza);

percorrer (enviar) { retServico ->
  idGerado = retServico.idGerado;
};
  
  fonteIntegracoesContabeisReceitas = Dados.tributos.v2.integracoesContabeisReceitas;
  filtroIntegracoesContabeisReceitas = "integracoesContabeis.id = $id"

dadosIntegracoesContabeisReceitas = fonteIntegracoesContabeisReceitas.busca(criterio: filtroIntegracoesContabeisReceitas)
json = [] ;

percorrer (dadosIntegracoesContabeisReceitas) { itemIntegracoesContabeisReceitas ->
  json = [
    [
      "idIntegracao":itemIntegracoesContabeisReceitas.id,
      "integracoesContabeisDadosIntegradosReceitas": [
        "anoDivida": itemIntegracoesContabeisReceitas.ano,
        "anoVcto": itemIntegracoesContabeisReceitas.ano,
        "classificacaoValorIntegrar": 'TRIBUTO',
        "descricao": itemIntegracoesContabeisReceitas.receitas.descricao,
        "idIntegracoesContabeisDadosIntegrados": idGerado,
        "lancado": "SIM",
        "valor":  valorLote
      ]
    ]
  ];
  
  servicoAtualiza = 'integracoesContabeisDadosIntegradosReceitas';
  integraReceitas =  importar 'postsl';
  enviar = integraReceitas.registrar(tokenAtualiza,json,servicoAtualiza);
}

historico = [] ;

historico = [
  comentario:'Integração de receitas lançadas com a contabilidade desktop (SAPO)',
  situacaoIntegracao: 'CONTABILIZADA'
];
Dados.tributos.v2.integracoescontabeis.historico.cria(parametros: [idIntegracaoContabil: id],conteudo: historico);

fonteIntegracoesContabeisDetalhamentos = Dados.tributos.v2.integracoesContabeisDetalhamentos;
filtroIntegracoesContabeisDetalhamentos = "integracoesContabeis.id = $id"
dadosIntegracoesContabeisDetalhamentos = fonteIntegracoesContabeisDetalhamentos.busca(criterio: filtroIntegracoesContabeisDetalhamentos, primeiro:true)
idGeradoDetalhamento = dadosIntegracoesContabeisDetalhamentos.id ;

json = [];
json = [
  [   
    "idIntegracao": id,
    "integracoesContabeisDetalhamentos": [
      "idGerado":[ 
        "id": idGeradoDetalhamento
      ],
      "idIntegracoesContabeis":id,
      "situacao": "CONTABILIZADO",
      "identificacaoIntegracaoOrigem": idIntegracaoEstornada,
      "valorCorrecao": 0,
      "valorCorrecaoPreFixada": 0,
      "valorDescontoCorrecao":0,
      "valorDescontoJuros": 0,
      "valorDescontoMulta": 0,
      "valorDescontoTributo": 0,
      "valorDiferenca":0,
      "valorDiferencaCorrecao": 0,
      "valorDiferencaJuros": 0,
      "valorDiferencaMulta": 0,
      "valorDiferencaTributo": 0,
      "valorImunidade": 0,
      "valorIncentivoFiscal": 0,
      "valorIsencoes": 0,
      "valorJuros": 0,
      "valorJurosFinancimento": 0,
      "valorMulta": 0,
      "valorRemissao": 0,
      "valorTotalPago": 0,
      "valorTributo":valorLote
    ]
  ]         
];

imprimir json ;
servicoAtualiza = 'integracoesContabeisDetalhamentos';
alteraReceitasDetalhamentos =  importar 'pathsl';
enviar = alteraReceitasDetalhamentos.registrar(tokenAtualiza,json,servicoAtualiza);

//FIM