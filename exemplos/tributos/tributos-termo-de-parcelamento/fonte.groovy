termoParcelamento = Dados.tributos.v2.termoParcelamento;

esquema = [
  dhParcelamento: Esquema.data,
  intervalo: Esquema.inteiro,
  nroParcelamento: Esquema.inteiro,
  nroProcesso: Esquema.caracter,
  qtdParcelas: Esquema.inteiro,
  idContribuinte: Esquema.inteiro,
  nomeContribuinte: Esquema.caracter,
  cpfCnpj: Esquema.caracter,
  nomeLogradouro: Esquema.caracter,
  numero: Esquema.caracter,
  complemento: Esquema.caracter,
  cep: Esquema.caracter,
  nomeBairro: Esquema.caracter,
  nomeCidade: Esquema.caracter,
  uf: Esquema.caracter,
  valorReceita: Esquema.numero,
  valorCorrecao: Esquema.numero,
  valorJuros: Esquema.numero,
  valorMulta: Esquema.numero,
  valorTotalTaxas: Esquema.numero,
  abreviaturaCreditos: Esquema.caracter,
  anosParcelados: Esquema.caracter,
  parcelas: Esquema.lista( Esquema.objeto([
    nroParcela: Esquema.inteiro,
    dataVcto: Esquema.data,
    valorParcela: Esquema.numero,
    valorTaxas: Esquema.numero,
    valorJuroFinanciamento: Esquema.numero,
    valorCorrecaoPreFixada: Esquema.numero
    ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

dados = termoParcelamento.busca(parametros: [nroDocumento: parametros.nroDocumento?.valor, nroParcelamento: parametros.nroParcelamento?.valor], primeiro: true);

dadosParcelas = termoParcelamento.parcelas.busca(parametros: [nroParcelamento : dados.nroParcelamento]);

parcelas =[];
valorTotalTaxas = 0;
percorrer (dadosParcelas) {
  parcela = [
    nroParcela: item.nroParcela,
    dataVcto: Datas.dataHora(item.dtVencimento?.ano,item.dtVencimento?.mes, item.dtVencimento?.dia, 12, 00), /*item.dtVencimento,*/
    valorParcela: item.vlParcela + item.vlTotalTaxa + item.vlJuroFinanciamento + item.vlCorrecaoPrefixada - item.vlDesconto,
    valorTaxas: item.vlTotalTaxa,
    valorJuroFinanciamento: item.vlJuroFinanciamento,
    valorCorrecaoPreFixada: item.vlCorrecaoPrefixada
  ];
  valorTotalTaxas += item.vlTotalTaxa;
  parcelas << parcela;
}

dadosParceladosAgrupadosPorCreditoAno = termoParcelamento.composicao.buscaAgrupada(parametros: [nroParcelamento: dados.nroParcelamento]);

creditos = "";
anos = "";
valorReceita = 0;
valorCorrecao = 0;
valorJuro = 0;
valorMulta = 0;

percorrer( dadosParceladosAgrupadosPorCreditoAno ) { composicao->
  se (creditos.posicao(composicao.abreviatura, 0) < 0) {
    creditos += composicao.abreviatura + ', ';
  }
  se (anos.posicao(composicao.ano.toString(),0) < 0) {
   anos += composicao.ano.toString() + ', ';
 }
  valorReceita += composicao.valorReceita;
  valorCorrecao += composicao.valorCorrecao;
  valorJuro += composicao.valorJuro;
  valorMulta += composicao.valorMulta;
}

anos = anos.esquerda(anos.tamanho - 2);
creditos = creditos.esquerda(creditos.tamanho - 2);

linha = [
  dhParcelamento: dados.dhParcelamento,
  intervalo: dados.intervalo,
  nroParcelamento: dados.nroParcelamento,
  nroProcesso: dados.nroProcesso,
  qtdParcelas: dados.qtdParcelas,
  idContribuinte: dados.contribuinte.codigo,
  nomeContribuinte: dados.contribuinte.nome,
  cpfCnpj: dados.contribuinte.cpfCnpj,
  nomeLogradouro: dados.contribuinte.endereco.logradouro.tipoLogradouroDescricao + " " + dados.contribuinte.endereco.logradouro.nome,
  numero: dados.contribuinte.endereco.numero,
  complemento: dados.contribuinte.endereco.complemento,
  cep: dados.contribuinte.endereco.cep,
  nomeBairro: dados.contribuinte.endereco.bairro,
  nomeCidade: dados.contribuinte.endereco.municipio.nome,
  uf: dados.contribuinte.endereco.municipio.estado.uf,
  parcelas: parcelas,
  valorReceita: valorReceita,
  valorCorrecao: valorCorrecao,
  valorJuros: valorJuro,
  valorMulta: valorMulta,
  valorTotalTaxas: valorTotalTaxas,
  abreviaturaCreditos: creditos,
  anosParcelados: anos

];

imprimir linha;

fonte.inserirLinha(linha);

retornar fonte;
