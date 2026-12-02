fonteTributos = Dados.tributos.v2;
enumerador = importar "enumerador";
dataAtual = Datas.hoje();

parcelasVencidasParam = parametros.parcelasVencidas.valor;

se (!parcelasVencidasParam) {
  suspender 'É necessário informar a quantidade mínima de parcelas vencidas!';
}

codigoContribuinteDeParam = parametros.codigoContribuinteDe.valor;
codigoContribuinteAteParam = parametros.codigoContribuinteAte.valor;

criterio = '';
se (codigoContribuinteDeParam) {
  criterio = 'contribuinte.codigo >=' + codigoContribuinteDeParam;
}
se (codigoContribuinteAteParam) {
  se (!criterio.vazio()) {
    criterio += ' and '
  }
  criterio = 'contribuinte.codigo <=' + codigoContribuinteAteParam;
}

esquema = [
  parcelamentos: Esquema.lista(Esquema.objeto([
    contribuinte: Esquema.objeto([
      codigo: Esquema.inteiro,
      nome: Esquema.caracter
    ]),
    nroParcelamento: Esquema.inteiro,
    qtdParcelas: Esquema.inteiro,
    qtdParcelasAbertas: Esquema.inteiro
  ])),
  qtdParcelasVencidas: Esquema.inteiro
];

fonte = Dados.dinamico.v2.novo(esquema);

imprimir criterio;
retorno = fonteTributos.parcelamentos.busca(parametros: [
    dataBase: dataAtual.formatar('yyyy-MM-dd'),
    qtdParcelasVencidas: parcelasVencidasParam
  ],
  criterio: criterio
);

parcelamentos = [];

percorrer(retorno) { parc ->
  imprimir 'parc='+parc;
  parcelamentos << [
    contribuinte: [
      codigo: parc.contribuinte.codigo,
      nome: parc.contribuinte.nome
    ],
    nroParcelamento: parc.nroParcelamento,
    qtdParcelas: parc.qtdParcela,
    qtdParcelasAbertas: parc.qtdParcelasVencidas
  ];
}

linha = [
  parcelamentos: parcelamentos,
  qtdParcelasVencidas: parcelasVencidasParam
];

imprimir linha;

fonte.inserirLinha(linha);

retornar fonte;