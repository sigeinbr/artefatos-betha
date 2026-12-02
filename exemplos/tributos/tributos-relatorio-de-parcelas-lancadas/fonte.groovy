enumerador = importar "enumerador";
valores = importar "valores";
DadosPrincipal = Dados.tributos.v2;
FonteDebitos = DadosPrincipal.debitos;
FonteContribuintes = DadosPrincipal.contribuintes;

esquema = [
  referente: Esquema.objeto([
    codigo: Esquema.caracter,
    descricao: Esquema.caracter
  ]),
  contribuinte: Esquema.objeto([
    codigo: Esquema.inteiro,
    descricao: Esquema.caracter
  ]),
  formaPagto: Esquema.objeto([
    codigo: Esquema.inteiro,
    descricao: Esquema.caracter
  ]),
  complementar: enumerador.esquema,
  ano: Esquema.inteiro,
  descricao: Esquema.caracter,
  moeda: Esquema.caracter,
  situacao: enumerador.esquema,
  dataVencimento: Esquema.data,
  nroParcela: Esquema.inteiro,
  idLancamento: Esquema.inteiro,
  idDebito: Esquema.inteiro,
  vlLancado: Esquema.numero,
  vlDesconto: Esquema.numero,
  vlLancamento: Esquema.numero,
  vlBeneficio: Esquema.numero,
  vlBeneficioTotal: Esquema.numero,
  vlDescontoLancamento: Esquema.numero,
  unica: Esquema.caracter
]
fonte = Dados.dinamico.v2.novo(esquema);

se (!parametros.contribuinte?.valor) {
  suspender "O contribuinte é obrigatório"; 
}

se (!parametros.referente?.valor) {
  suspender "O referente é obrigatório"; 
}

se (!parametros.situacao?.valor) {
  suspender "A situação é obrigatória"; 
}  

situacao = parametros.situacao.valor.split(',').collect{item -> "'$item'"}.join(',');

criterios = [
    "debito.idContribuinte in ($parametros.contribuinte.valor)",
  	"debito.situacao in ($situacao)",
	"debito.tipoCadastro = '$parametros.referente.valor'"
];

se (parametros.creditos?.valor) {
  criterios << "debito.idCredito in ($parametros.creditos.valor)";
}

se (parametros.ano?.valor) {
  criterios << "debito.ano = $parametros.ano.valor";
}

imprimir criterios;

receitasTodas = FonteDebitos.receitas.busca(
  campos: "debito(id, idLancamento, idContribuinte, unica, referente(identificador, tipo), ano, dtVencimento, nroParcela, siglaIndexador, situacao, idConfigParcelamento, descricaoParcelamento, complementar, referente), vlLancado, vlDesconto, vlBeneficio, descricao",
  criterio: criterios.join(' and ')
).collect{item -> item};
receitasAgrupadas = receitasTodas.groupBy { it ->
   it.debito.idContribuinte 
};
  
receitasTodas.groupBy { it ->
   it.debito.referente?.identificador
}.each { item, itens -> 
	imprimir "receitasTodas=";
	imprimir item;
};
  
  
receitasAgrupadas.each { idContribuinte, itens ->
  contribuinte = FonteContribuintes.busca(campos: "nome", criterio: "id in ($idContribuinte)", primeiro: true);
  itens.each { receita ->
  	valoresAtualizados = valores.receita(receita, Datas.hoje(), receitasTodas);
    imprimir "RECEITA: " + receita;
    linha = [
      idDebito: receita.debito.id,
      idLancamento: receita.debito.idLancamento,
      referente: [
        codigo: receita.debito.referente?.identificador,
        descricao: receita.debito.referente?.descricao
      ],
      contribuinte: [
        codigo: idContribuinte,
        descricao: contribuinte.nome
      ],
      formaPagto: [
        codigo: receita.debito.idConfigParcelamento,
        descricao: receita.debito.descricaoParcelamento
      ],
      unica: receita.debito.unica.valor,
      ano: receita.debito.ano,
      descricao: receita.descricao,
      complementar: enumerador.converter(receita.debito?.complementar),
      nroParcela: receita.debito.nroParcela,
      moeda: receita.debito.siglaIndexador,
      situacao: enumerador.converter(receita.debito?.situacao),
      dataVencimento: receita.debito.dtVencimento,
      vlLancado: receita.vlLancado,
      vlDesconto: receita.vlDesconto,
      vlBeneficio: receita.vlBeneficio,
      vlBeneficioTotal: receita.debito.unica.valor == "SIM" ? 0 : receita.vlBeneficio,
      vlLancamento: valoresAtualizados.vlLancamento,
      vlDescontoLancamento: valoresAtualizados.vlDescontoLancamento
    ];
    imprimir "REGISTRO: " + linha;
	fonte.inserirLinha(linha);
  }
}
retornar fonte;
