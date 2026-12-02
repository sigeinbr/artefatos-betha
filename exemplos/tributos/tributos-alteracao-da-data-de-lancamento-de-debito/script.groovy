//Deve ser criado a variável de ambiente "CHAVE_INTEGRACAO" com o Token da entidade.

//Fontes
fonteDebitos = Dados.tributos.v2.debitos;

pNumeroParcela = parametros.pNumeroParcela.valor ?: 1
pNumeroLancamento = parametros.pNumeroLancamento.valor
pDataLancamento = parametros.pDataLancamento.valor.format("yyyy-MM-dd")
pDataLancamentoFormat = parametros.pDataLancamento.valor.format("yyyy-MM-dd HH:mm:ss")
pCodigoLancamento = parametros?.pCodigoLancamento?.valor

if(!Variavel.CHAVE_INTEGRACAO){
  suspender 'Deve ser criado a variável de ambiente com o nome "CHAVE_INTEGRACAO", contendo o token da entidade.'
}


servico = Http.servico("https://tributos.betha.cloud/service-layer-tributos/api/lancamentos/")
servico.chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
servico.cabecalho('Content-Type', 'application/json')

resultadoGET = servico.GET();
resultadoGET = resultadoGET.json()

if(resultadoGET.code == 401){
  imprimir "Token expirado, deverá ser alterado o token na variável de ambiente tokenSL."
  suspender "O token usado está expirado, entre em contato com a Betha Sistemas."
}

if(!pNumeroLancamento && !pCodigoLancamento){
  suspender "É obrigatório é preenchimento do Número do Lançamento ou Código de Lançamento do Crédito Tributário!"
}

if(pCodigoLancamento){
  
  pCodigoLancamento = pCodigoLancamento.toString()?.substring(1).toLong()
  
  fonteReceitas = Dados.tributos.v2.lancamentos.receitas;
  pNumeroLancamento = fonteReceitas.busca(criterio: "id = $pCodigoLancamento",campos: "lancamento(id)").collect{ it.lancamento.id }[0]
}

filtroDebitos = "nroParcela = $pNumeroParcela and idLancamento = $pNumeroLancamento"
filtroDebitos = "idLancamento = $pNumeroLancamento"

dadosDebitos = fonteDebitos.busca(criterio: filtroDebitos, campos: "id, idLancamento, idContribuinte")

dados = []
dados2 = []

//Montagem JSON de envio
percorrer(dadosDebitos){ itemDebitos ->

  //imprimir itemDebitos
  
  dados << [
    idIntegracao: "INTEGRACAO " + itemDebitos.idLancamento, 
    lancamentos: [
      idGerado: [
        id: itemDebitos.idLancamento 
      ], 
      dhLancamento: pDataLancamentoFormat
    ]
  ];
  
  dados2 << [
    idIntegracao: "INTEGRACAO " + itemDebitos.id, 
    guias: [
      idGerado: [
        id: itemDebitos.id 
      ], 
      idPessoaAtual: itemDebitos.idContribuinte, 
      dhLancamento: pDataLancamentoFormat,
      dataCredito: pDataLancamento
    ]
  ];
}

dados = dados.unique()

if(dados){
  idDoLote = "";
  dados.collate(200).each{
    imprimir it    
    servico = Http.servico("https://tributos.betha.cloud/service-layer-tributos/api/lancamentos")
    .chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    .cabecalho("Content-Type", "application/json")         
    .PATCH(it)
    imprimir 'JSON lancamentos: ' + servico.codigo() + ' - ' + servico.conteudo()
  }
  
}

dados2 = dados2.unique();

if(dados2){
  idDoLote = "";
  dados2.collate(200).each{
    imprimir it    
    servico = Http.servico("https://tributos.betha.cloud/service-layer-tributos/api/guias")
    .chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    .cabecalho("Content-Type", "application/json")         
    .PATCH(it)
    imprimir 'JSON guias: ' + servico.codigo() + ' - ' + servico.conteudo()
  }
}