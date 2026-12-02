FONTE = Dados.tributos.v2;
enumerador = importar "enumerador";

arquivo = Arquivo.ler(parametros.arqSapo.valor, 'txt', [ encoding: 'iso-8859-1']); // Arquivo de arrecadação a ser baixado

nroLinha = 0;
percorrer(enquanto: { arquivo.contemProximaLinha() }) {
  
  ano = 0;
  idIntegracao = 0;
  iArrecadacao = 0;
  rubrica = '';
  loteSAPO = 0;
  hashCloud = '' ;
  
  nroLinha = nroLinha + 1;
  coluna = 0;
  linha = Arquivo.ler(arquivo.lerLinha(), 'csv', [ encoding: 'iso-8859-1', delimitador:';'])
  percorrer(enquanto: {linha.contemProximoValor()}) {
    coluna = coluna + 1;
    se (coluna == 1) {
      ano = linha.lerProximoValor();
    }
    se (coluna == 2) {
      idIntegracao = linha.lerProximoValor();
    }
    se (coluna == 3) {
      iArrecadacao = linha.lerProximoValor();
    }
    se (coluna == 4) {
      rubrica = linha.lerProximoValor();
    }
    se (coluna == 5) {
      loteSAPO = linha.lerProximoValor();
    }
    
    se (coluna == 6) {
      hashCloud = linha.lerProximoValor();
    }
  }
  
  buscaTabAux = FONTE.tabelasAuxiliares.busca(criterio: "descricao = 'Retorno Arrecadações SAPO'", primeiro: true);
  
  codTab =  buscaTabAux.codigoTabelaAuxiliar ;
  
  
  retorno = FONTE.tabelaAuxiliar.registros.cria(parametros: [codigoTabelaAuxiliar: codTab], conteudo: [
    campo1: ano,
    campo2: idIntegracao,
    campo3: iArrecadacao,
    campo4: rubrica,
    campo5: loteSAPO,
    campo6: hashCloud,
    
  ]);
  imprimir ano;
  imprimir idIntegracao;
  imprimir iArrecadacao ;
  imprimir rubrica;
  imprimir loteSAPO ;
  imprimir hashCloud ;
}

dataHora = Datas.hoje();
dtIntegracao = dataHora.formatar('yyyy-MM-dd');
anoExec =  Datas.ano(dataHora);
valorLote = 0 ;

buscaTabAux = FONTE.tabelasAuxiliares.busca(criterio: "descricao = 'Configuração contábil desktop'", primeiro: true);
se(!buscaTabAux) {
  suspender " O cadastro da configuração da integração contábil não está criado, favor criar-lo a partir da funcionalidade 'Cadastros Gerais' ou executar novamente o script '[Tributos] Rubricas (Integração Desktop)' responsável pela sua criação  !" ;
} ;
  codTab =  buscaTabAux.codigoTabelaAuxiliar ;
buscaToken = FONTE.tabelaAuxiliar.registros.busca(parametros:["codigoTabelaAuxiliar":codTab]);
percorrer (buscaToken) { itemRegistros ->
  tokenAtualiza =   "Bearer" + '  ' + itemRegistros.campo2 ;
}

se(tokenAtualiza == 'Bearer  0') {
  suspender " Não existe token de conversão cadastrado para este processo, isto impede que a situação da integração fique como 'Contabilizado', solicite o token junto ao setor de senhas e infome na configuração da integração contábil localizzada nos 'Cadastros Gerais' ou copie e edite este script retirando esta verificação!" ;
};
  
/*fonteIntegracoesContabeisDadosIntegrados = Dados.tributos.v2.integracoesContabeisDadosIntegrados;
fonteIntegracoesContabeisReceitas = Dados.tributos.v2.integracoesContabeisReceitas;
filtroIntegracoesContabeisReceitas = "integracoesContabeis.id = $idIntegracao"
dadosIntegracoesContabeisReceitas = fonteIntegracoesContabeisReceitas.busca(criterio: filtroIntegracoesContabeisReceitas)

percorrer (dadosIntegracoesContabeisReceitas) { itemIntegracoesContabeisReceitas ->
  valorLote =  valorLote + itemIntegracoesContabeisReceitas.valorTotalPago ;
}

json = [
  [
    "idIntegracao": iArrecadacao,
    "integracoesContabeisDadosIntegrados": [
      "agencia": null,
      "banco": null,
      "cnpj": null,
      "dataIntegracao": dtIntegracao,
      "digitoAgencia":null,
      "digitoConta": null,
      "exercicio": anoExec,
      "formasRecebimento": null,
      "idLoteIntegracao": loteSAPO,
      "identificacaoIntegracao" : loteSAPO,
      "identIntegracaoEstornada": null,
      "idIntegracoesContabeis": idIntegracao,
      "nomeEntidade": null,
      "numeroConta": null,
      "situacaoIntegracao": "CONTABILIZADA",
      "tipoProcessamentoDivida":null,
      "valorLote": valorLote
    ],
  ],
];

servicoAtualiza = 'integracoesContabeisDadosIntegrados';
ajustaImoveis =  importar 'postsl';
enviar = ajustaImoveis.registrar(tokenAtualiza,json,servicoAtualiza);*/

fonteDadosintegrados = Dados.tributos.v2.integracoescontabeis.dadosintegrados;

filtroDadosintegrados = "integracoesContabeis.id = $idIntegracao"

dadosDadosintegrados = fonteDadosintegrados.busca(criterio: filtroDadosintegrados,campos: "id", primeiro: true)
idGerado = dadosDadosintegrados ? dadosDadosintegrados.id : null;

if (idGerado == null) {
  imprimir 'NÃO FOI LOCALIZADA A INFORMAÇÃO DA CONTABILIZAÇÃO PARA IMPORTAR OS STATUS';
}

if (idGerado != null) {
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
          "valor":  itemIntegracoesContabeisReceitas.valorTotalPago
        ]
      ]
    ];
    
    servicoAtualiza = 'integracoesContabeisDadosIntegradosReceitas';
    ajustaImoveis =  importar 'postsl';
    enviar = ajustaImoveis.registrar(tokenAtualiza,json,servicoAtualiza);
    
  }
  
  json = [] ;
  json = [
  "idIntegracao": "INTEGRACAO1",
  "integracoesContabeisDadosIntegrados": [
    "idGerado": [
      "id": idGerado
    ],
    "identificacaoIntegracao":loteSAPO,
    "situacaoIntegracao": "CONTABILIZADA"
    ]

];

imprimir json ;

servicoAtualiza = 'integracoesContabeisDadosIntegrados';
ajustaImoveis =  importar 'pathsl';
enviar = ajustaImoveis.registrar(tokenAtualiza,json,servicoAtualiza);
  
  historico = [] ;
  historico = [
    comentario:'Integração com a contabilidade desktop (SAPO)',
    situacaoIntegracao: 'CONTABILIZADA'
  ];
  FONTE.integracoescontabeis.historico.cria(parametros: [idIntegracaoContabil: idIntegracao],conteudo: historico);
}
