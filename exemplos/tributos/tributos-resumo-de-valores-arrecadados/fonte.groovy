fonte = Dados.tributos.v2.pagamentos.detalhes;
fonteConvenios = Dados.tributos.v2.convenios;

esquema = [
  credito: Esquema.objeto([
    abreviatura: Esquema.caracter,
    descricao: Esquema.caracter
  ]),
  configuracao: Esquema.objeto([
    descricao: Esquema.caracter
  ]),
  nroParcela: Esquema.inteiro,
  receita: Esquema.objeto([
    abreviatura: Esquema.caracter,
    descricao: Esquema.caracter
  ]),
  dataPagto: Esquema.caracter,
  dataLancto: Esquema.caracter,
  bancoCod: Esquema.caracter,
  bancoNome: Esquema.caracter,
  agencia: Esquema.caracter,
  valorDiferenca: Esquema.numero,
  valorPagoCorrecao: Esquema.numero,
  valorPagoJuros: Esquema.numero,
  valorPagoMulta: Esquema.numero,
  valorPagoLancado: Esquema.numero,
  convenio: Esquema.inteiro
];

relatorio = Dados.dinamico.v2.novo(esquema);

criterio = "dataHoraEstorno is null";

se (parametros.dataPgtoInicial?.valor) {
  se (criterio!='') {
    criterio += ' and ';
  }
  criterio += "dataPagamentoString >= '" + Datas.formatar(parametros.dataPgtoInicial.valor, "yyyy-MM-dd") + "'";
}

se (parametros.dataPgtoFinal?.valor) {
  se (criterio!='') {
    criterio += ' and ';
  }
  criterio +=  "dataPagamentoString <= '" + Datas.formatar(parametros.dataPgtoFinal.valor, "yyyy-MM-dd") + "'"
}

se (parametros.receita?.valor) {
  se (criterio!='') {
    criterio += ' and ';
  }
  criterio +=  "idReceita in ($parametros.receita.valor)";
}

se (parametros.ano?.valor) {
  se (criterio!='') {
    criterio += ' and ';
  }
  criterio +=  "ano = " + parametros.ano.valor;
  
}

se (parametros.pessoa?.valor) {
  se (criterio!='') {
    criterio += ' and ';
  }
  criterio +=  "idContribuinte in ($parametros.pessoa.valor)";
}

se (parametros.tipoBaixa?.valor) {
  se (criterio!='') {
    criterio += ' and ';
  }
  criterio +=  "tipoBaixa in ('$parametros.tipoBaixa.valor')";
}

se (parametros.dataVencimentoInicial?.valor) {
  se (criterio!='') {
    criterio += ' and ';
  }
  criterio += "dtVencimento >= '" + Datas.formatar(parametros.dataVencimentoInicial.valor, "yyyy-MM-dd") + "'";
}

se (parametros.dataVencimentoFinal?.valor) {
  se (criterio!='') {
    criterio += ' and ';
  }
  criterio +=  "dtVencimento <= '" + Datas.formatar(parametros.dataVencimentoFinal.valor, "yyyy-MM-dd") + "'"
}

se (parametros.dataCreditoInicial?.valor) {
  se (criterio!='') {
    criterio += ' and ';
  }
  criterio += "dataCreditoString >= '" + Datas.formatar(parametros.dataCreditoInicial.valor, "yyyy-MM-dd") + "'";
}

se (parametros.dataCreditoFinal?.valor) {
  se (criterio!='') {
    criterio += ' and ';
  }
  criterio +=  "dataCreditoString <= '" + Datas.formatar(parametros.dataCreditoFinal.valor, "yyyy-MM-dd") + "'"
}

se (parametros.convenio?.valor) {
  se (criterio!='') {
    criterio += ' and ';
  }
  //criterio +=  "pagamento.idConvenio in ($parametros.convenio.valor)";
  criterio +=  "pagamento.idConvenio = "  + parametros.convenio.valor;
  
}

imprimir "criterio="+criterio;

pagamentos = fonte.busca(criterio: criterio);
for (def pgto : pagamentos){
  
  //BUSCA INFORMAÇÕES DO CONVENIO
  dadosConvenio = fonteConvenios.busca(criterio:"id = " + pgto.pagamento.idConvenio, primeiro: true);
  
  linha = [    
    credito: [
      descricao: pgto.creditoTributario.descricao,
      abreviatura: pgto.creditoTributario.abreviatura
    ],
    nroParcela: pgto.pagamento.nroParcela,
    configuracao: [
      descricao: pgto.debito?.descricaoParcelamento
    ],
    receita: [
      descricao: pgto.receita?.descricao,
      abreviatura: pgto.receita?.abreviatura
    ],
    //--------
    dataPagto: Datas.formatar(pgto.pagamento.dataPagamento, "dd/MM/yyyy"),
    dataLancto: Datas.formatar(pgto.pagamento?.dataCredito, "dd/MM/yyyy") ?: "",
    bancoCod: dadosConvenio?.agenciaBancaria?.banco?.numero,
    bancoNome: dadosConvenio?.agenciaBancaria?.banco?.nome,
    agencia: dadosConvenio?.agenciaBancaria?.nroAgencia,
    valorDiferenca: (pgto.valorDiferencaCorrecao + pgto.valorDiferencaJuros + pgto.valorDiferencaMulta + pgto.valorDiferencaTributo),
    valorPagoCorrecao: (pgto.valorPagoCorrecao + pgto.valorPagoCorrecaoParcelada),
    valorPagoJuros: (pgto.valorPagoJuros + pgto.valorPagoJurosParcelado),
    valorPagoMulta: (pgto.valorPagoMulta + pgto.valorPagoMultaParcelada),
    valorPagoLancado : pgto.valorPagoLancado,
    convenio: pgto.pagamento.idConvenio
    //convenio: parametros.convenio.valor
  ];
  
  imprimir linha;
  relatorio.inserirLinha(linha);	
}

retornar relatorio;
