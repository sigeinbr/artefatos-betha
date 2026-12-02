//++++++++++++++++++++++++++++++++++++++++++++
// declaração das fontes    ++++++++++++++++++
//++++++++++++++++++++++++++++++++++++++++++++
termoParcelamento = Dados.tributos.v2.termoParcelamento;
fonteComposicao = Dados.tributos.v2.termoParcelamento.composicao;
fonteMovimentacoes = Dados.tributos.v2.dividas.movimentacoes;
fonteDividas = Dados.tributos.v2.acrescimos.dividas;

numeroDoProcesso = Dados.tributos.v2.parcelamentos.busca(criterio: "nroParcelamento = ${parametros.nroParcelamento?.valor?:0}", campos: "nroProcesso", primeiro:true)?.nroProcesso?:""
imprimir "nuemroProcesso: " + numeroDoProcesso
imprimir "parcelamento: " + parametros.nroParcelamento?.valor?:0


util = importar "formata_cpfcnpj";


esquema = [
  confParcela : Esquema.caracter,
  dhParcelamento: Esquema.caracter,
  intervalo: Esquema.inteiro,
  nroParcelamento: Esquema.inteiro,
  anoCredito : Esquema.inteiro,
  nroProcesso: Esquema.caracter,
  qtdParcelas: Esquema.inteiro,
  idContribuinte: Esquema.inteiro,
  nomeContribuinte: Esquema.caracter,
  requerente: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  nomeLogradouro: Esquema.caracter,
  tipoLogradouro : Esquema.caracter,
  numero: Esquema.caracter,
  complemento: Esquema.caracter,
  cep: Esquema.caracter,
  nomeBairro: Esquema.caracter,
  nomeCidade: Esquema.caracter,
  uf: Esquema.caracter,
  valorReceitaDiv: Esquema.numero,
  valorCorrecaoDiv : Esquema.numero,
  valorJuroDiv : Esquema.numero,
  valorMultaDiv : Esquema.numero,
  valorTotalDiv : Esquema.numero,
    dividas : Esquema.lista(Esquema.objeto([
    valor_receita: Esquema.numero,
    valorCorrecao: Esquema.numero,
    valorJuro: Esquema.numero,
    valorMulta: Esquema.numero,
    valorTotal : Esquema.numero,
    origemDiv : Esquema.caracter,
    ano : Esquema.inteiro
    ])),
    dividas_gerais : Esquema.lista(Esquema.objeto([
    anoDivi : Esquema.inteiro,
    diviCodi : Esquema.inteiro,
    nroInscDivi : Esquema.inteiro,
    moedaDiv  : Esquema.caracter,
    folhaDiv : Esquema.inteiro,
    nroLivroDiv : Esquema.inteiro,
    dtVencDiv : Esquema.caracter,
    dtInscDiv : Esquema.caracter,
    referenteDiv : Esquema.caracter,
      ])),
  valorTotalTaxas: Esquema.numero,
  anosParcelados: Esquema.caracter,
  abreviaturaCreditos: Esquema.caracter,
  parcelas: Esquema.lista( Esquema.objeto([
    nroParcela: Esquema.inteiro,
    dataVcto: Esquema.caracter,
    valorParcela: Esquema.numero,
    valorTaxas: Esquema.numero,
    valorJuroFinanciamento: Esquema.numero,
    valorCorrecaoPreFixada: Esquema.numero
  ])),
  composicao: Esquema.lista(Esquema.objeto([
        codDivida: Esquema.numero,
      	nroInscricao: Esquema.numero,
      	moeda: Esquema.caracter,
      	folha: Esquema.numero,
      	livro:	Esquema.numero,
      	dataVencimento: Esquema.data,
      	dataInscricao: Esquema.data,
      	referente: Esquema.caracter,
      	ano: Esquema.numero,
      	origem: Esquema.caracter,
      	valorOriginal: Esquema.numero,
      	valorCorrecao: Esquema.numero,
      	valorJuro: Esquema.numero,
      	valorMulta: Esquema.numero,
      	valorTotal: Esquema.numero
  ])),
        dataformatada:Esquema.caracter
  
];


fonte = Dados.dinamico.v2.novo(esquema);

dataformatada=Datas.extenso(Datas.hoje())
//++++++++++++++++++++++++++++++++++++++++++++
// termo de parcelamento    ++++++++++++++++++
//++++++++++++++++++++++++++++++++++++++++++++
dados = termoParcelamento.busca(parametros: [nroDocumento: parametros.nroDocumento?.valor, nroParcelamento: parametros.nroParcelamento?.valor],primeiro:true);

//++++++++++++++++++++++++++++++++++++++++++++
// declaração das variáveis ++++++++++++++++++
//++++++++++++++++++++++++++++++++++++++++++++
moedaDiv         = "";
valor_receita    = 0;
valorCorrecao    = 0;
valorJuro        = 0;
valorMulta       = 0;
valorReceitaDiv  = 0;
valorCorrecaoDiv = 0;
valorJuroDiv     = 0;
valorMultaDiv    = 0;
valorTotalDiv    = 0;
valorTotal       = 0;
diviCodi         = 0;
nroInscDivi      = 0;
folhaDiv         = 0;
nroLivroDiv      = 0;
referenteDiv     = "";
dividas_gerais   = []
creditos         = "";
anos             = "";
vetDiv           = [];
dividas          = [];
requerente = "";


//++++++++++++++++++++++++++++++++++++++++++++
// fonte de composição      ++++++++++++++++++
//++++++++++++++++++++++++++++++++++++++++++++
dadosComposicao = fonteComposicao.busca(parametros:["nroParcelamento":parametros.nroParcelamento?.valor]).collect{it}.unique{a,b -> a.divida.folha<=>b.divida.folha}
var1 = []
percorrer (dadosComposicao) { comp ->
    anoCredito = comp.ano
    var1 = [
    diviCodi : comp.divida.codigo,
    nroInscDivi : comp.divida.numeroInscricao,
    moedaDiv  : comp.divida.siglaIndexador,
    folhaDiv : comp.divida.folha,
    nroLivroDiv : comp.divida.numeroLivro,
    dtVencDiv : comp.divida.dataVencimento.format("dd/MM/yyyy"),
    dtInscDiv : comp.divida.dataInscricao.format("dd/MM/yyyy"),
    referenteDiv : comp.divida.referente.codigo,
    origemDiv : comp.abreviatura
    ]
  dividas_gerais << var1
}

//++++++++++++++++++++++++++++++++++++++++++++
// fonte de parcelas        ++++++++++++++++++
//++++++++++++++++++++++++++++++++++++++++++++
dadosParcelas = termoParcelamento.parcelas.busca(parametros: [nroParcelamento : parametros.nroParcelamento?.valor]);

parcelas =[];

valorTotalTaxas = 0;
percorrer (dadosParcelas) {
  parcela = [
    nroParcela: item.nroParcela,
    dataVcto: item.dtVencimento.format("dd/MM/yyyy"),
    valorParcela: item.vlParcela + item.vlTotalTaxa + item.vlJuroFinanciamento + item.vlCorrecaoPrefixada - item.vlDesconto,
    valorTaxas: item.vlTotalTaxa,
    valorJuroFinanciamento: item.vlJuroFinanciamento,
    valorCorrecaoPreFixada: item.vlCorrecaoPrefixada
  ];
  requerente = item.parcelamento.observacoes
  valorTotalTaxas += (item.vlParcela + item.vlTotalTaxa + item.vlJuroFinanciamento + item.vlCorrecaoPrefixada - item.vlDesconto) //item.vlParcela; 
  /*-  itemComposicoes.valorDescontoReceita -  itemComposicoes.valorDescontoCorrecao - itemComposicoes.valorDescontoJuro - itemComposicoes.valorDescontoMulta);*/
  parcelas << parcela;
}

//++++++++++++++++++++++++++++++++++++++++++++
// fonte de parcelamento agrupado ++++++++++++
//++++++++++++++++++++++++++++++++++++++++++++
dadosParceladosAgrupadosPorCreditoAno = termoParcelamento.composicao.buscaAgrupada(parametros: [nroParcelamento: parametros.nroParcelamento?.valor]);

percorrer( dadosParceladosAgrupadosPorCreditoAno ) { composicao ->

  se (creditos.posicao(composicao.abreviatura, 0) < 0) {
    creditos += composicao.abreviatura.toString() + ', ';
  }
  se (anos.posicao(composicao.ano.toString(),0) < 0) {
    anos += composicao.ano.toString() + ', ';
  }
    valorReceitaDiv  += composicao.valorReceita
    valorCorrecaoDiv += composicao.valorCorrecao
    valorJuroDiv     += composicao.valorJuro
    valorMultaDiv    += composicao.valorMulta
    valorTotal       = composicao.valorReceita + composicao.valorCorrecao + composicao.valorJuro + composicao.valorMulta
    valorTotalDiv    += valorTotal
   //******************************************** 
   vetDiv = [
    valor_receita : composicao.valorReceita,
    valorCorrecao : composicao.valorCorrecao,
    valorJuro : composicao.valorJuro,
    valorMulta : composicao.valorMulta,
    valorTotal : valorTotal,
    origemDiv : composicao.abreviatura,
    ano : composicao.ano
  ]
 dividas << vetDiv
}


//composição do parcelamento
fonteComposicoes = Dados.tributos.v2.parcelamentos.composicoes;

filtroComposicoes = "parcelamento.nroParcelamento = $parametros.nroParcelamento.valor"

dadosComposicoes = fonteComposicoes.busca(criterio: filtroComposicoes)


listaComposicao = []

mapa = [:]

percorrer (dadosComposicoes) { itemComposicoes ->
	
	listaComposicao << [
    	codDivida: itemComposicoes.divida.codigo,
      	dataVencimento: itemComposicoes.divida.dataVencimento,
      	referente: itemComposicoes.divida.referente.codigo,
      	ano: itemComposicoes.divida.ano,
      	origem: itemComposicoes.receitas.abreviatura,
      	valorOriginal: itemComposicoes.valorReceita /*- itemComposicoes.valorDescontoReceita*/,
      	valorCorrecao: itemComposicoes.valorCorrecao /*- itemComposicoes.valorDescontoCorrecao*/,
      	valorJuro: itemComposicoes.valorJuro /*- itemComposicoes.valorDescontoJuro*/,
      	valorMulta: itemComposicoes.valorMulta /*- itemComposicoes.valorDescontoMulta*/,
      	valorTotal: itemComposicoes.valorReceita /*- itemComposicoes.valorDescontoReceita */+ itemComposicoes.valorCorrecao /*- itemComposicoes.valorDescontoCorrecao */+ itemComposicoes.valorJuro /*- itemComposicoes.valorDescontoJuro*/ + itemComposicoes.valorMulta /*- itemComposicoes.valorDescontoMulta*/
    ]
}

percorrer(listaComposicao) {
  
    valorOriginal = item.valorOriginal
    valorCorrecao = item.valorCorrecao
    valorJuro = item.valorJuro
    valorMulta = item.valorMulta
    valorTotal = item.valorTotal
     
    chave = [codDivida: valorTotal + item.codDivida]
  
    se(!mapa[chave]){
        mapa[chave] = [
              codDivida: item.codDivida,
              nroInscricao: item.nroInscricao,
              moeda: item.moeda,
              folha: item.folha,
              livro:	item.livro,
              dataVencimento: item.dataVencimento,
              dataInscricao: item.dataInscricao,
              referente: item.referente,
              ano: item.ano,
              origem: item.origem,
              valorOriginal: 0.0,
              valorCorrecao: 0.0,
              valorJuro: 0.0,
              valorMulta: 0.0,
              valorTotal: 0.0
        ]
    }
      
    mapa[chave].valorOriginal += valorOriginal;
    mapa[chave].valorCorrecao += valorCorrecao;
  	mapa[chave].valorJuro += valorJuro;
    mapa[chave].valorMulta += valorMulta;
    mapa[chave].valorTotal += valorTotal;
}

listaFinalComp = mapa.collect{k,v -> v}

//fim composicao parcelamento
anos = anos.esquerda(anos.tamanho - 2);
reditos = creditos.esquerda(creditos.tamanho - 2);


linha = [
  confParcela : dados.configParcelamento.descricao,
  dhParcelamento: dados.dhParcelamento.format("dd/MM/yyyy"),
  intervalo: dados.intervalo,
  nroParcelamento: parametros.nroParcelamento?.valor,
  anoCredito : anoCredito,
  nroProcesso: numeroDoProcesso,
  qtdParcelas: dados.qtdParcelas,
  idContribuinte: dados.contribuinte.codigo,
  nomeContribuinte: dados.contribuinte.nome,
  cpfCnpj: util.retorno(dados.contribuinte.cpfCnpj),
  tipoLogradouro :  dados.contribuinte.endereco.logradouro.tipoLogradouroDescricao,
  nomeLogradouro: dados.contribuinte.endereco.logradouro.nome,
  numero: dados.contribuinte.endereco.numero,
  complemento: dados.contribuinte.endereco.complemento,
  cep: dados.contribuinte.endereco.cep,
  nomeBairro: dados.contribuinte.endereco.bairro.nome,
  nomeCidade: dados.contribuinte.endereco.municipio.nome,
  uf: dados.contribuinte.endereco.municipio.estado.uf,
  parcelas: parcelas,
  requerente: requerente,
  dividas : dividas,
  dividas_gerais : dividas_gerais,
  valorTotalTaxas: valorTotalTaxas,
  abreviaturaCreditos: creditos,
  anosParcelados: anos,
  valorReceitaDiv : valorReceitaDiv,
  valorCorrecaoDiv : valorCorrecaoDiv,
  valorJuroDiv  : valorJuroDiv,
  valorMultaDiv : valorMultaDiv,
  valorTotalDiv : valorTotalDiv,
  composicao: listaFinalComp.sort{it.ano; -it.valorTotal},
  dataformatada:dataformatada
];

imprimir linha;

fonte.inserirLinha(linha);

retornar fonte;