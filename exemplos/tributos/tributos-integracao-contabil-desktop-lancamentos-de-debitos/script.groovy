//INICIO
idIntegracaoReceitasLancadas = parametros.integracaoContabilId.valor;
integracao = Dados.arrecadacao.v1.integrarDados;
FONTE_TRIBUTOS = Dados.tributos.v2;
receitas = Dados.tributos.v2.integracoesContabeisReceitas;
enumerador = importar("enumerador");

imprimir 'Executando Integração Lançamento Contabil Desktop ...';

descricaoReceita = '';
valorReceita = 0;
exercicio = '';
situacao = '';
idEntidade = '001';
idIntegracao = Caracteres.repetir('0', 19-((idIntegracaoReceitasLancadas +'').tamanho())) + idIntegracaoReceitasLancadas;
segmentoA =0 ;

/* Busca dados da tabela auxiliar para receitas */
tabelaAuxiliarReceitas = FONTE_TRIBUTOS.tabelasAuxiliares.busca(criterio: "descricao = 'Rubricas'", primeiro: true);
codigoTabelaReceitas = tabelaAuxiliarReceitas.codigoTabelaAuxiliar;

nomeArquivo = "receitaLancada${idEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.txt";
arquivo = Arquivo.novo(nomeArquivo, 'txt', [ encoding: 'iso-8859-1' ]);


receitasAIntegrar = receitas.busca(criterio: "integracoesContabeis.id = " + idIntegracaoReceitasLancadas);

percorrer(receitasAIntegrar) { item ->
  imprimir item;
  valorLote = item.valorTributo ;
  exercicio = item.ano;
  descricaoReceita = item.receitas.descricao;
  
  criterios = ["campo2 is not null", "campo1 = '$exercicio'", "campo8 = '$descricaoReceita'", "campo5 = 'TRIBUTO'"];
  buscaValorTabRec = FONTE_TRIBUTOS.tabelaAuxiliar.registros.busca(parametros: [codigoTabelaAuxiliar: codigoTabelaReceitas], criterio: criterios.join(' and '), primeiro: true);
  se(!buscaValorTabRec) {
    suspender "A receita  '" + descricaoReceita + "' e tipo  TRIBUTO não possui dados na tabela auxiliar 'Rubricas' utizando critérios de convenio = '" + descricaoReceita + "' , Ano = '" + exercicio + "' ";
  };

    valorReceita = Numeros.trunca(valorLote * 100, 0);
    valorReceita = Caracteres.direita(Caracteres.repetir('0', 16) + valorReceita + '', 16); 
  
  situacao = enumerador.converter(item.situacao).valor;
  dataIntegracao = Datas.formatar(Datas.hoje(), 'ddMMyyyy');
  rubrica = buscaValorTabRec.campo2 + Caracteres.repetir('0', 15 - ('' + buscaValorTabRec.campo2).tamanho()); 
  se( buscaValorTabRec.campo10 && buscaValorTabRec.campo10 !='0' ){
    idEntidade = Caracteres.repetir('0', 3 - (buscaValorTabRec.campo10).tamanho()) + buscaValorTabRec.campo10;
  }
  /* Segmento A */  
  se (segmentoA == 0 ) {
    hash = Execucao.atual.protocolo.substituir('-', '').sobrepor(29, 3, idEntidade);
    arquivo.escrever("A${exercicio}${idEntidade}${idIntegracao}${hash}");
    arquivo.novaLinha();
    segmentoA = 1; 
  };  
    /*Segmento B*/ 
    arquivo.escrever("B${idEntidade}${rubrica}${dataIntegracao}${valorReceita}");
  arquivo.novaLinha();
  
}
Resultado.arquivo(arquivo); 
Resultado.nome("receitaLancada${item.receitas.abreviatura}${idEntidade}${Datas.formatar(Datas.hoje(), 'ddMMyyyyHHmmss')}.zip");


dataHora = Datas.hoje();
dtIntegracao = dataHora.formatar('yyyy-MM-dd');

buscaTabAux = FONTE_TRIBUTOS.tabelasAuxiliares.busca(criterio: "descricao = 'Configuração contábil desktop'", primeiro: true);
se(!buscaTabAux) {
  suspender " O cadastro da configuração da integração contábil não está criado, favor criar-lo a partir da funcionalidade 'Cadastros Gerais' ou executar novamente o script '[Tributos] Rubricas (Integração Desktop)' responsável pela sua criação  !" ;
} ;
  codTab =  buscaTabAux.codigoTabelaAuxiliar ;
  buscaToken = FONTE_TRIBUTOS.tabelaAuxiliar.registros.busca(parametros:["codigoTabelaAuxiliar":codTab]);

percorrer (buscaToken) { itemRegistros ->
  tokenAtualiza =   "Bearer" + '  ' + itemRegistros.campo2 ;
}

se(tokenAtualiza == 'Bearer  0') {
  suspender " Não existe token de conversão cadastrado para este processo, isto impede que a situação da integração fique como 'Contabilizado', solicite o token junto ao setor de senhas e infome na configuração da integração contábil localizzada nos 'Cadastros Gerais' ou copie e edite este script retirando esta verificação!" ;
};
  
  json = [
    [
      "idIntegracao":idIntegracaoReceitasLancadas,
      "integracoesContabeisDadosIntegrados": [
        "agencia": null,
        "banco": null,
        "cnpj": null,
        "dataIntegracao": dtIntegracao,
        "digitoAgencia":null,
        "digitoConta": null,
        "exercicio": exercicio,
        "formasRecebimento": null,
        "idLoteIntegracao": idIntegracaoReceitasLancadas,
        "identificacaoIntegracao" :idIntegracaoReceitasLancadas,
        "identIntegracaoEstornada": null,
        "idIntegracoesContabeis":idIntegracaoReceitasLancadas,
        "nomeEntidade": null,
        "numeroConta": null,
        "situacaoIntegracao": "CONTABILIZADA",
        "tipoProcessamentoDivida":null,
        "valorLote":valorLote,
        "identificacaoIntegracao" : idIntegracaoReceitasLancadas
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
filtroIntegracoesContabeisReceitas = "integracoesContabeis.id = $idIntegracao"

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
FONTE_TRIBUTOS.integracoescontabeis.historico.cria(parametros: [idIntegracaoContabil: idIntegracao],conteudo: historico);

fonteIntegracoesContabeisDetalhamentos = Dados.tributos.v2.integracoesContabeisDetalhamentos;
filtroIntegracoesContabeisDetalhamentos = "integracoesContabeis.id = $idIntegracaoReceitasLancadas"
dadosIntegracoesContabeisDetalhamentos = fonteIntegracoesContabeisDetalhamentos.busca(criterio: filtroIntegracoesContabeisDetalhamentos, primeiro:true)
idGeradoDetalhamento = dadosIntegracoesContabeisDetalhamentos.id ;

json = [];
json = [
  [   
    "idIntegracao": idIntegracaoReceitasLancadas,
    "integracoesContabeisDetalhamentos": [
      "idGerado":[ 
        "id": idGeradoDetalhamento
       ],
      "idIntegracoesContabeis":idIntegracaoReceitasLancadas,
      "situacao": "CONTABILIZADO",
      "identificacaoIntegracaoOrigem": idIntegracaoReceitasLancadas,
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
