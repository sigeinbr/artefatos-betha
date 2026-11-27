//esquema
esquema = [
  entidade: Esquema.caracter,
  sequencial: Esquema.caracter,
  tipo: Esquema.caracter,
  contrato: Esquema.caracter,
  processoAno: Esquema.caracter,
  dataRef: Esquema.caracter,
  valor: Esquema.numero,
  fornecedor: Esquema.caracter,
  situacao: Esquema.caracter,
  origem: Esquema.caracter
];
fonte = Dados.dinamico.v2.novo(esquema)
//parametros
p_entidade = parametros.entidade.selecionado.valor;
p_sequencial = parametros.sequencial.valor;
//Contrato
contrato = Dados.contratos.v1.contratacoes.busca(criterio:"sequencial = $p_sequencial and entidade.id = $p_entidade", campos: "id, sequencial, ano, entidade.id", primeiro:true)
imprimir contrato
//interações do contrato
intera = Dados.contratos.v1.interacoesContabilidade.busca(criterio:"contratacao.id = $contrato.id", campos: "contratacao(sequencial, anoProcesso, numeroProcesso, id), entidade(nome), solicitacaoFornecimento(numero, dataSolicitacao, vlTotalSolFornec), aditivo(sequencial, id, valorAditivo), fornecedor(pessoa(cpfCnpj, nome, id)), tipoAcao, situacao, sequencial, dataReferencia, id, origem, observacao, valorTotalIntegrar,dataHoraAlteracao")
percorrer (intera) { i ->  
  linha = [
    entidade: i.entidade.nome,
    sequencial: i.sequencial,
    tipo: i.tipoAcao,
    contrato: i.contratacao.sequencial,
    processoAno: i.contratacao.numeroProcesso+"/"+i.contratacao.anoProcesso,
    dataRef: i.dataReferencia.formatar("dd/MM/yyyy"),
    valor: i.valorTotalIntegrar,
    fornecedor: i.fornecedor.pessoa.nome+" - "+i.fornecedor.pessoa.cpfCnpj,
    situacao: i.situacao,
    origem: i.origem
  ];  
  fonte.inserirLinha(linha)
  imprimir linha
}
retornar fonte