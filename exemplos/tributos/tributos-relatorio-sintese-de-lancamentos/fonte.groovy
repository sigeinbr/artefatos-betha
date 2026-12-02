DadosPrincipal = Dados.tributos.v2;
enumerador = importar "enumerador";

esquema = [
  receitas: Esquema.lista(Esquema.objeto([
    credito: Esquema.objeto([
      abreviatura: Esquema.caracter,
      descricao: Esquema.caracter
    ]),
    ano: Esquema.inteiro,
    abreviatura: Esquema.caracter,
    descricao: Esquema.caracter,
    vlLancado: Esquema.numero,
    qtdLancamentos: Esquema.inteiro,
    qtdTotalLancada: Esquema.inteiro
  ])),
  anosTitulo: Esquema.caracter
];
fonte = Dados.dinamico.v2.novo(esquema);

sinteseLancamentos = DadosPrincipal.sinteseLancamentos;

criterio = [];

se (parametros.credito?.valor) {
	criterio << "idCreditoTributario in ($parametros.credito.valor)";
}
 
se (parametros.anoInicial?.valor) {
 	criterio << "ano >= "+ parametros.anoInicial.valor;
}

se (parametros.anoFinal?.valor) {
 	criterio <<  "ano <= " + parametros.anoFinal.valor ;
}

se (parametros.vencimentoInicial?.valor) {
 	criterio << "dtVencimento >= '" + Datas.formatar(parametros.vencimentoInicial.valor, "yyyy-MM-dd") + "'";
}

se (parametros.vencimentoFinal?.valor) {
	criterio <<  "dtVencimento <= '" + Datas.formatar(parametros.vencimentoFinal.valor, "yyyy-MM-dd") + "'"
}
imprimir criterio;
receitasTodas = sinteseLancamentos.busca(
  criterio: criterio.join(' and ')
).collect{it};

anosTitulo = receitasTodas
    	.groupBy { it -> it.ano }
		.collect { ano, its -> ano}
    	.join(' - ');

receitas = [];

percorrer (receitasTodas) { receita ->
  tipoCadastro = enumerador.converter(receita.tipoCadastro);
  receitas << [
    credito: [
      abreviatura: receita.abreviaturaCredito + "_" + tipoCadastro.valor,
      descricao: receita.descricaoCredito + " - " + tipoCadastro.descricao
    ],
    ano: receita.ano,
    abreviatura: receita.abreviaturaReceita,
    descricao: receita.descricaoReceita,
    vlLancado: receita.vlLancadoMoedaCorrente,
    qtdLancamentos: receita.qtdLancamentos,
    qtdTotalLancada: receita.qtdTotalLancada
  ]
};

linha = [
  receitas: receitas,
  anosTitulo: anosTitulo
];
fonte.inserirLinha(linha);

retornar fonte;