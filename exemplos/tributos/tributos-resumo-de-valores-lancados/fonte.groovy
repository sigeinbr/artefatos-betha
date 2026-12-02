enumerador = importar "enumerador";
FonteTributos = Dados.tributos.v2;

esquema = [
  idConfiguracao: Esquema.inteiro,
  idCreditoTributario: Esquema.inteiro,
  nomeConfiguracao: Esquema.caracter,
  abreviaturaCredito: Esquema.caracter,
  descricaoCredito: Esquema.caracter,
  abreviaturaReceita: Esquema.caracter,
  descricaoReceita: Esquema.caracter,
  vlLancado: Esquema.numero,
  vlLancadoMoedaCorrente: Esquema.numero,
  vlDesconto: Esquema.numero,
  vlDescontoMoedaCorrente: Esquema.numero,
  qtdLancamentos: Esquema.inteiro,
  ano: Esquema.inteiro,
  vlIsento: Esquema.numero,
  qtdTotalLancada: Esquema.inteiro,
  qtdLancamentosIsentos: Esquema.inteiro,
  qtdPessoas: Esquema.inteiro,
  qtdReferentes: Esquema.inteiro,
  qtdLancados: Esquema.inteiro,
  qtdTotalLancamentosIsentos: Esquema.inteiro,
  qtdIsentos: Esquema.inteiro,
  tiposCadastros: Esquema.caracter,
  anosTitulo: Esquema.caracter,
  imoveisPrediais: Esquema.inteiro,
  imoveisTerritoriais: Esquema.inteiro
];
fonte = Dados.dinamico.v2.novo(esquema);

criterios = [];
criterios << "(geradaPorDiferencaPagto != 'S' or geradaPorDiferencaPagto is null)"
se (parametros.creditos?.valor) {
	criterios << "idCreditoTributario in ($parametros.creditos.valor)"; 
}
se (parametros.ano?.valor) {
	criterios << "ano = $parametros.ano.valor"; 
}
se (parametros.idContribuinte?.valor) {
	criterios << "idContribuinte in ($parametros.idContribuinte.valor)"; 
}


se (parametros.dataVencimentoInicial?.valor) {
  	
  	criterios << "dtVencimento >= '" + Datas.formatar(parametros.dataVencimentoInicial.valor, "yyyy-MM-dd") + "'";
}

se (parametros.dataVencimentoFinal?.valor) {
  	
	criterios <<  "dtVencimento <= '" + Datas.formatar(parametros.dataVencimentoFinal.valor, "yyyy-MM-dd") + "'"
}


dados = FonteTributos.resumoValores.busca(criterio: criterios.join(' and ')).collect{item -> item};
imprimir dados; 
anosTitulo = dados
  .groupBy { item -> item.ano }
  .collect { ano, itens -> ano}
  .join(' - ');

tiposCadastros = dados
  .groupBy { item -> enumerador.converter(item.tipoCadastro).valor }
  .collect { tipo, itens -> tipo}
  .join(',');

imoveisPrediais = 0;
imoveisTerritoriais = 0;
se (tiposCadastros.contains("IMOVEIS")) {
  imoveisPrediais = FonteTributos.imoveis.metadados(
    //criterio: "unidade > 0", 
    criterio: "situacao = 'ATIVADO' and unidade > 0",
    primeiro: true
  ).quantidade;
  imoveisTerritoriais = FonteTributos.imoveis.metadados(
    //criterio: "unidade <= 0", 
    criterio: "situacao = 'ATIVADO' and unidade <=0",
    primeiro: true
  ).quantidade;
}


percorrer(dados) { dado ->
  linha = [
    ano: dado.ano,
    idConfiguracao: dado.idConfiguracao,
    idCreditoTributario: dado.idCreditoTributario,
    nomeConfiguracao: dado.nomeConfiguracao,
    abreviaturaCredito: dado.abreviaturaCredito,
    descricaoCredito: dado.descricaoCredito,
    abreviaturaReceita: dado.abreviaturaReceita,
    descricaoReceita: dado.descricaoReceita,
    vlLancado: dado.vlLancado,
    vlLancadoMoedaCorrente: dado.vlLancadoMoedaCorrente,
    vlDesconto: dado.vlDesconto,
    vlDescontoMoedaCorrente: dado.vlDescontoMoedaCorrente,
    qtdLancamentos: dado.qtdLancamentos,
    vlIsento: dado.vlIsento,
    qtdTotalLancada: dado.qtdTotalLancada,
    qtdTotalLancamentosIsentos: dado.qtdTotalLancamentosIsentos,
    qtdIsentos: dado.qtdLancamentosIsentosGeral,
    qtdLancados: dado.qtdTotalLancamentosGeral,
    qtdPessoas: dado.qtdPessoasGeral,
    qtdReferentes: dado.qtdReferentesTotal,
    qtdLancamentosIsentos: dado.qtdLancamentosIsentos,
    anosTitulo: anosTitulo,
    tiposCadastros: tiposCadastros,
    imoveisPrediais: imoveisPrediais,
    imoveisTerritoriais: imoveisTerritoriais
  ];
  fonte.inserirLinha(linha);
}

retornar fonte;