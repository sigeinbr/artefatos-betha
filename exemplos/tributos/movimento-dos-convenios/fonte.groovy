fontePagamentos = Dados.tributos.v2.pagamentos;
fonteConvenios = Dados.tributos.v2.convenios;
fonteBaixasAutomaticasHomologadasEstornadas = Dados.tributos.v2.baixasAutomaticasHomologadasEstornadas;

enumerador = importar "enumerador";

esquema = [
  credito: Esquema.objeto([
    abreviatura: Esquema.caracter,
    descricao: Esquema.caracter
  ]),
  nomeContribuinte: Esquema.caracter,
  cpfCnpjContribuinte: Esquema.caracter,
  dataCredito: Esquema.data,
  dataPagamento: Esquema.data,
  dataVcto: Esquema.data,
  nroBaixa: Esquema.inteiro,
  tipoPagamento: Esquema.caracter,
  valorPago: Esquema.numero,
  valorDiferenca: Esquema.numero,
  valorDiferencaMaior: Esquema.numero,
  valorDiferencaMenor: Esquema.numero,
  nroParcela: Esquema.inteiro,
  tipoLancamento: Esquema.caracter,
  cedente: Esquema.caracter,
  contaBancaria: Esquema.caracter,
  nroConvenio: Esquema.caracter,
  indice: Esquema.inteiro,
  nomeBanco: Esquema.caracter,
  numeroBanco: Esquema.caracter,
  cedente2: Esquema.caracter,
  contaBancaria2: Esquema.caracter,
  nroConvenio2: Esquema.caracter,
  nroArquivo: Esquema.caracter,
  nomeArquivo: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);



//Montando os Filtros
criterios = "dataHoraEstorno is null";

se(parametros.convenioBaixa?.valor) {
  criterios += " and idConvenio = " + parametros.convenioBaixa.valor;
}

se (parametros.dataPagamento?.valor) {
  criterios +=  " and dataPagamento >= " + Datas.formatar(parametros.dataPagamento.valor, "yyyy-MM-dd");
}
se (parametros.dataPagamentoFim?.valor) {
  criterios +=  " and dataPagamento <= " + Datas.formatar(parametros.dataPagamentoFim.valor, "yyyy-MM-dd");
}
se (parametros.dataCredito?.valor) {
  criterios +=  " and dataCredito >= " + Datas.formatar(parametros.dataCredito.valor, "yyyy-MM-dd");
}
se (parametros.dataCreditoFim?.valor) {
  criterios +=  " and dataCredito <= " + Datas.formatar(parametros.dataCreditoFim.valor, "yyyy-MM-dd");
}
se (parametros.arquivo.selecionado){
  criterios += " and idBaixaAutomatica = $parametros.arquivo.selecionado.valor ";
}
imprimir criterios
//Dados do Convênio
dadosConvenios = fonteConvenios.busca(ordenacao:"id", criterio: "id = " + parametros.convenioBaixa.valor);

percorrer(dadosConvenios){
  nomeBanco = item.agenciaBancaria.banco.nome;
  numeroBanco = item.agenciaBancaria.banco.numero;
  cedente2 = item.cedente;
  contaBancaria2 = item.contaBancaria;
  nroConvenio2 = item.nroConvenio;
}

camposPagamentos = "id, dataCredito, dataPagamento, nroBaixa, idBaixaAutomatica, tipoPagamento, tipoLancamento, valorDiferenca, valorPago, debito(id, descricaoCredito, abreviaturaCredito, nroParcela, dtVencimento), divida(id, parcela, dataVencimento,abreviaturaCredito, descricaoCredito), contribuinte(nome, codigo, cpfCnpj, id), parcela(id, nroParcela, dtVencimento)"

//Dados dos Pagamentos
imprimir "criterios: " + criterios
dadosPagamentos = fontePagamentos.busca(campos: camposPagamentos, ordenacao: "id asc", criterio: criterios);

percorrer (dadosPagamentos) { itemPagamentos ->
  imprimir "item: " + itemPagamentos
  nroArquivo = 0
  nomeArquivo = ''
  
  filtroBaixasAutomaticasHomologadasEstornadas = "id = $itemPagamentos.idBaixaAutomatica"
  
  dadosBaixasAutomaticasHomologadasEstornadas = fonteBaixasAutomaticasHomologadasEstornadas.busca(criterio: filtroBaixasAutomaticasHomologadasEstornadas,campos: "nroArquivo, nomeArquivo")
  
  percorrer (dadosBaixasAutomaticasHomologadasEstornadas) { itemBaixas ->
    
    nroArquivo = itemBaixas.nroArquivo
    nomeArquivo = itemBaixas.nomeArquivo
    
  }
  
  valorPago = itemPagamentos.valorPago
  if(itemPagamentos.debito.id){
    abreviatura = itemPagamentos.debito.abreviaturaCredito;
    descricao = itemPagamentos.debito.descricaoCredito;
    dataVcto = itemPagamentos.debito.dtVencimento;
    nroParcela = itemPagamentos.debito.nroParcela;
  }else if (itemPagamentos.divida.id){
    abreviatura = itemPagamentos.divida.abreviaturaCredito;
    descricao = itemPagamentos.divida.descricaoCredito;
    dataVcto = itemPagamentos.divida.dataVencimento;
    nroParcela = itemPagamentos.divida.parcela;
  }else{
    abreviatura = 'PARC';
    descricao = 'PARCELAMENTO';
    dataVcto = itemPagamentos.parcela.dtVencimento;
    nroParcela = itemPagamentos.parcela.nroParcela;}
  
  def valorDiferencaMenor = 0
  def valorDiferencaMaior = 0
  
if (itemPagamentos.valorDiferenca < 0) {
    valorDiferencaMenor = itemPagamentos.valorDiferenca
} else if (itemPagamentos.valorDiferenca > 0) {
    valorDiferencaMaior = itemPagamentos.valorDiferenca
}
  
  
  pagamentos = [
    credito: [
      abreviatura: abreviatura,
      descricao: descricao
    ],  
    nomeContribuinte: itemPagamentos.contribuinte.nome,
    cpfCnpjContribuinte: itemPagamentos.contribuinte.cpfCnpj,
    dataCredito: Datas.adicionaHoras(itemPagamentos.dataCredito,1),
    dataPagamento: Datas.adicionaHoras(itemPagamentos.dataPagamento,1),
    dataVcto: Datas.adicionaHoras(dataVcto,1),
    nroBaixa: itemPagamentos.nroBaixa,
    tipoPagamento: enumerador.converter(itemPagamentos.tipoPagamento).descricao,
    valorPago: itemPagamentos.valorPago,
    valorDiferenca: itemPagamentos.valorDiferenca,
    nroParcela: nroParcela,
    tipoLancamento: enumerador.converter(itemPagamentos.tipoLancamento).descricao,
    cedente: cedente2,
    contaBancaria: contaBancaria2,
    nroConvenio: nroConvenio2,
    indice: indice,
    nomeBanco: nomeBanco,
    numeroBanco: numeroBanco,
    nroArquivo: nroArquivo,
    nomeArquivo: nomeArquivo,
    valorDiferencaMaior: valorDiferencaMaior,
	valorDiferencaMenor: valorDiferencaMenor
  ];
  
  fonte.inserirLinha(pagamentos);
  
  //imprimir pagamentos
}

retornar fonte;