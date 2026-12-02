//esquema
esquema = [
  nroBaixa: Esquema.caracter,  
  cpfCnpj: Esquema.caracter,
  nomeContribuinte: Esquema.caracter,
  dtPagamento: Esquema.caracter,
  dtVencimento: Esquema.caracter,
  valorGuia: Esquema.numero,
  convenio: Esquema.caracter,
  valorPago: Esquema.numero  
];

fonte = Dados.dinamico.v2.novo(esquema)

//criterios
criterios = []
p_contribuinte = parametros.contribuinte?.selecionado?.valor?:nulo;
p_dtInicial = parametros.dtInicial?.valor?.formatar("yyy-MM-dd")?:nulo;
p_dtFinal = parametros.dtFinal?.valor?.formatar("yyy-MM-dd")?:nulo;

se(p_contribuinte){
  criterios << " contribuinte.id = $p_contribuinte "
}
se(p_dtInicial){
  criterios << " dtVencimento >= $p_dtInicial "
}
se(p_dtFinal){
  criterios << " dtVencimento <= $p_dtFinal "
}
criterios = criterios.join("and")
imprimir criterios
//ordenação
ordena = "dtVencimento asc"
p_ordena = parametros.ordena?.selecionado?.valor?:nulo;
se(p_ordena == "PESSOA"){ordena = "contribuinte.nome asc"}

//guias emitidas
guias = Dados.tributos.v2.guiasEmitidas.busca(ordenacao: ordena, criterio: criterios)
percorrer (guias) { g ->

  //informações do pagamento
  convenioPagamento = "-"
  pagamento = Dados.tributos.v2.pagamentos.busca(criterio: "nroBaixa = $g.numeroBaixa and dataHoraEstorno is null",primeiro:true)?:nulo  
  se(pagamento!=nulo){convenioPagamento = Dados.tributos.v2.convenios.busca(criterio: "id = $pagamento.idConvenio",primeiro:true)?:nulo;}

  //linha do relatório
  linha = [
    nroBaixa: g.numeroBaixa,
    convenio: convenioPagamento == "-" ? "-" : "$convenioPagamento.nroConvenio - $convenioPagamento.descricao",
    cpfCnpj: g.contribuinte.cpfCnpj,
    nomeContribuinte: g.contribuinte.nome,
    dtPagamento: pagamento?.dataPagamento?.formatar("dd/MM/yyyy")?:"-",
    dtVencimento: g.dataVcto.formatar("dd/MM/yyyy"),
    valorGuia: g.valorTotal,
    valorPago: pagamento?.valorPago?:0
  ];
  fonte.inserirLinha(linha);
  imprimir linha  
}
retornar fonte;