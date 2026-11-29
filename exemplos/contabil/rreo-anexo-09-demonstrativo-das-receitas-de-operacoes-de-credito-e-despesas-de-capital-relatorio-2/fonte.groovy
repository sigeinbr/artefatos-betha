componenteAnexo9 = Scripts.componente_rreo_anexo9_2019.importar();

//PARAMETROS
exercicio       = parametros.exercicio.valor;
consolidado     = parametros.consolidado?.selecionado?.valor;
entidadesLista  = parametros.entidadesLista?.valor?:nulo;
emissao         = parametros.emissao?.selecionado?.valor?:nulo;
periodo         = parametros.periodo.valor;
codigoAssinatura = parametros.codigoAssinatura?.valor?:nulo;

/*LISTA ASSINATURAS*/
listaAssinaturas = [];
se (codigoAssinatura != nulo){
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
}senao{
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
}

camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento)";
ordenacaoAssinantes = "assinante.ordem asc";

assinantes = Dados.contabilidade
    .v1
    .assinatura
    .busca(criterio: criteriosAssinantes,
                       campos: camposAssinantes,
                       ordenacao: ordenacaoAssinantes);

percorrer(assinantes) { a ->
  listaAssinaturas << [
    nome: a.assinante.nome,
    cpf: a.assinante.cpfFormatado,
    funcao: a.assinante.funcao,
    complemento: a.assinante.complemento
  ];
}

esquema = [
	valorReceitaAtualizada: Esquema.numero,
	valorReceitaRealizada: Esquema.numero,
	valorSaldoRealizado: Esquema.numero,
	dotacaoAtualizada: Esquema.numero,
	valorEmpenhado: Esquema.numero,
	//valorLiquidado: Esquema.numero,
	//valorInscritoRestos: Esquema.numero,
	valorSaldo: Esquema.numero,
	valorRegradeOuroAD: Esquema.numero,
	valorRegradeOuroBE: Esquema.numero,
	valorRegradeOuroCF: Esquema.numero,
  	investAtualizada: Esquema.numero,
    inverFinanAtualizada: Esquema.numero,
    amortDividaAtualizada: Esquema.numero,
    investEmpenhada: Esquema.numero,
  	inverFinanEmpenhada: Esquema.numero,
    amortDividaEmpenhada: Esquema.numero,
    valorSaldoInvest: Esquema.numero,
    valorSaldoInverFinan: Esquema.numero,
  	valorSaldoAmortDivida: Esquema.numero,
		listaAssinaturas: Esquema.lista(Esquema.objeto([
                nome: Esquema.caracter,
                cpf: Esquema.caracter,
                funcao: Esquema.caracter,
                complemento: Esquema.caracter
              ]))
  ];

  fonte = Dados.dinamico.v2.novo(esquema);


dadosAnexo9 = componenteAnexo9.dadosAnexo9(exercicio,consolidado,entidadesLista,emissao,periodo);

percorrer(dadosAnexo9){ dadosAnexo9 ->
  
  valorReceitaAtualizada = dadosAnexo9.valorReceitaAtualizada;
  valorReceitaRealizada = dadosAnexo9.valorReceitaRealizada;
  valorSaldoRealizado =  dadosAnexo9.valorSaldoRealizado;
  dotacaoAtualizada = dadosAnexo9.dotacaoAtualizada;
  valorEmpenhado = dadosAnexo9.valorEmpenhado;
  //valorLiquidado = dadosAnexo9.valorLiquidado;
  //valorInscritoRestos = dadosAnexo9.valorInscritoRestos;
  valorSaldo = dadosAnexo9.valorSaldo;
  valorRegradeOuroAD = dadosAnexo9.valorRegradeOuroAD;
  valorRegradeOuroBE = dadosAnexo9.valorRegradeOuroBE;
  valorRegradeOuroCF = dadosAnexo9.valorRegradeOuroCF;
  investAtualizada = dadosAnexo9.investAtualizada;
  inverFinanAtualizada = dadosAnexo9.inverFinanAtualizada;
  amortDividaAtualizada = dadosAnexo9.amortDividaAtualizada;
  investEmpenhada = dadosAnexo9.investEmpenhada;
  inverFinanEmpenhada = dadosAnexo9.inverFinanEmpenhada;
  amortDividaEmpenhada = dadosAnexo9.amortDividaEmpenhada;
  valorSaldoInvest = dadosAnexo9.valorSaldoInvest;
  valorSaldoInverFinan = dadosAnexo9.valorSaldoInverFinan;
  valorSaldoAmortDivida = dadosAnexo9.valorSaldoAmortDivida;
}

fonte.inserirLinha([
  valorReceitaAtualizada: valorReceitaAtualizada,
  valorReceitaRealizada: valorReceitaRealizada,
  valorSaldoRealizado: valorSaldoRealizado,
  dotacaoAtualizada: dotacaoAtualizada,
  valorEmpenhado: valorEmpenhado,
  //valorLiquidado: valorLiquidado,
  //valorInscritoRestos: valorInscritoRestos,
  valorSaldo: valorSaldo,
  valorRegradeOuroAD: valorRegradeOuroAD,
  valorRegradeOuroBE: valorRegradeOuroBE,
  valorRegradeOuroCF: valorRegradeOuroCF,
  listaAssinaturas: listaAssinaturas,
  investAtualizada: investAtualizada,
  inverFinanAtualizada: inverFinanAtualizada,
  amortDividaAtualizada: amortDividaAtualizada,
  investEmpenhada: investEmpenhada,
  inverFinanEmpenhada: inverFinanEmpenhada,
  amortDividaEmpenhada: amortDividaEmpenhada,
  valorSaldoInvest: valorSaldoInvest,
  valorSaldoInverFinan: valorSaldoInverFinan,
  valorSaldoAmortDivida: valorSaldoAmortDivida
]); 

retornar fonte



