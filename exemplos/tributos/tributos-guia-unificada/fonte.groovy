esquemaContribuinte = Esquema.objeto([
  id: Esquema.inteiro,
  nome: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  endereco: Esquema.caracter
])
esquema = [
  contribuinte: esquemaContribuinte,
  vias: Esquema.lista(Esquema.objeto([
    representacaoNumerica: Esquema.caracter,
    codigoBarras: Esquema.caracter,
    dataDocumento: Esquema.data,
    dataProcessamento: Esquema.data,
    dataVencimento: Esquema.data,
    cedente: Esquema.caracter,
    agencia: Esquema.caracter,
    dataDocumento: Esquema.data,
    nroBaixa: Esquema.inteiro,
    nroParcela: Esquema.inteiro,
    carteira: Esquema.caracter,
    especieMoeda: Esquema.caracter,
    valorPagar: Esquema.numero,
    valorDesconto: Esquema.numero,
    taxaExpediente: Esquema.numero,
    correcao: Esquema.numero,
    acrescimos: Esquema.numero,
    valorTotal: Esquema.numero,
    contribuinte: esquemaContribuinte
  ])),
  composicao: Esquema.lista(Esquema.objeto([
    sequencia: Esquema.inteiro,
    tipo: Esquema.caracter,
    ano: Esquema.inteiro,
    referente: Esquema.caracter,
    parcelamento: Esquema.caracter,
    nrParcelamento: Esquema.caracter,
    receita: Esquema.caracter,
    nroParcela: Esquema.inteiro, 
    dtVencimento: Esquema.data,
    valor: Esquema.numero,
    correcao: Esquema.numero,
    juros: Esquema.numero,
    multa: Esquema.numero,
    desconto: Esquema.numero,
    total: Esquema.numero
  ]))
];
fonte = Dados.dinamico.v2.novo(esquema);

fonteGuiaUnificada = Dados.tributos.v2.guiaUnificada;

guiaUnificada = fonteGuiaUnificada.busca(parametros: [
  idGuiaUnificada: parametros.idGuiaUnificada.valor
], primeiro: true);

enderecoCompleto = "";
endereco = guiaUnificada?.contribuinte?.endereco;

se(!Caracteres.vazio(endereco?.logradouro?.nome)) {
  enderecoCompleto += endereco.logradouro.nome;
}
se(!Caracteres.vazio(endereco?.numero)) {
  enderecoCompleto += " - " + endereco.numero;
}
se (!Caracteres.vazio(endereco?.bairro?.nome)) {
  enderecoCompleto += ", " + endereco.bairro.nome;
}
se (!Caracteres.vazio(endereco?.municipio?.nome)) {
  enderecoCompleto += " - " + endereco.municipio.nome;
  se (!Caracteres.vazio(endereco?.municipio?.estado?.uf)) {
    enderecoCompleto += " - " + endereco.municipio.estado.uf;
  }
}

contribuinte = [
  id: guiaUnificada.contribuinte.id,
  nome: guiaUnificada.contribuinte.nome,
  cpfCnpj: guiaUnificada.contribuinte.cpfCnpj,
  endereco: enderecoCompleto
]
vias = [];

percorrer(de:1, ate:2){
  via = [
    representacaoNumerica: guiaUnificada.representacaoNumerica,
    codigoBarras: guiaUnificada.codigoBarras,
    dataVencimento: guiaUnificada.dtVencimento,
    cedente: guiaUnificada.convenio.cedente,
    //agencia: guiaUnificada.convenio.agenciaBancaria.nome,
    agencia: guiaUnificada.convenio.agenciaBancaria.nroAgencia + '-' + guiaUnificada.convenio.agenciaBancaria.digAgencia,
    dataDocumento: Datas.hoje(),
    dataProcessamento: Datas.hoje(),
    especieMoeda: guiaUnificada.siglaIndexador,
    nroBaixa: guiaUnificada.nroBaixa,
    nroParcela: 1,
    carteira: guiaUnificada.convenio.carteira,
    valorPagar: guiaUnificada.vlTotalGuiaUnificada,
    valorDesconto: guiaUnificada.vlDescontoGuiaUnificada,
    taxaExpediente: guiaUnificada.vlTaxaExpediente ,
    correcao: 0,
    acrescimos: 0,
    valorTotal: 0,
    contribuinte: contribuinte
  ];
  vias << via;
}


composicao = [];
sequencia = 1;
percorrer(fonteGuiaUnificada.composicao.busca(parametros: [
  idGuiaUnificada: parametros.idGuiaUnificada.valor
])) {
  
  fonteTributos = Dados.tributos.v2;
  parcelamento = fonteTributos.parcelamentos.busca(criterio: "id = $item.referente.id",  primeiro: true);
  
  desconto = 0
  se(item.tipoLancamento.valor != 'PARCELAMENTO'){
    desconto = (item.vlTributo + item.vlCorrecao + item.vlJuros + item.vlMulta) - item.vlTotalParcela
      }senao{
    dadosParcelas = Dados.tributos.v2.parcelamentos.parcelas.busca(criterio: "id = ${item.parcelamentoParcela.id}", primeiro: true)
    desconto = dadosParcelas.vlDesconto
  }
  
  comp = [
    sequencia: sequencia,
    tipo: item.tipoLancamentoDescricao,
    ano: item.ano,
    referente: item.referente.identificador,
    
    parcelamento: item.referente.id,
    nrParcelamento: parcelamento.nroParcelamento,
    
    receita: item.abreviaturaCredito,
    nroParcela: item.nroParcela,
    dtVencimento: item.dtVencimentoParcela,
    valor: item.vlTributo,
    correcao: item.vlCorrecao,
    juros: item.vlJuros,
    multa: item.vlMulta,
    desconto: desconto,
    total: item.vlTotalParcela
  ]
  sequencia = sequencia + 1;
  composicao << comp
}




linha = [
  contribuinte: contribuinte,
  vias: vias,
  composicao: composicao
];
imprimir linha;

fonte.inserirLinha(linha);

retornar fonte;