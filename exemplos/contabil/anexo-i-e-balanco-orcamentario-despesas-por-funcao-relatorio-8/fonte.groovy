utilitarios = Scripts.utilitarios_contabil_cloud.importar();
def siaficIdentificacao = utilitarios.siaficIdentificacao();

esquema = [
  numeroFuncao: Esquema.caracter,
  descricaoFuncao: Esquema.caracter,
  numeroSubfuncao: Esquema.caracter,
  descricaoSubFuncao: Esquema.caracter,
  valorEmpenhado: Esquema.numero,
  valorLiquidado: Esquema.numero,
  valorPago: Esquema.numero,
  restosNaoProcessados: Esquema.numero,
  restosProcessados: Esquema.numero,
  totalEmpenhado: Esquema.numero,
  totalLiquidado: Esquema.numero,
  totalPago: Esquema.numero,
  totalRestosNaoProcessados: Esquema.numero,
  totalRestosProcessados: Esquema.numero,
  totalEmpenhadoIntra: Esquema.numero,
  totalLiquidadoIntra: Esquema.numero,
  totalPagoIntra: Esquema.numero,
  totalRestosNaoProcessadosIntra: Esquema.numero,
  totalRestosProcessadosIntra: Esquema.numero,
  siaficIdentificacao: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                               cpf: Esquema.caracter,
                                               funcao: Esquema.caracter,
                                               complemento: Esquema.caracter ])
];

fonte = Dados.dinamico.v2.novo(esquema);

p_exercicio = parametros.p_exercicio.valor;
p_consolidado = parametros.p_consolidado?.selecionado.valor;
p_entidadeId = parametros.p_entidadeId?.selecionados?.valor?:nulo;
codigoAssinatura = parametros.assinatura?.selecionado?.valor?:nulo;

listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: p_entidadeId)

anexoIE = importar('componente.dca.anexo.ie_2024');
listaDadosAnexoIE = anexoIE.dadosAnexoIE(p_exercicio,p_consolidado,p_entidadeId);

percorrer(listaDadosAnexoIE){ dadosAnexoIE ->
  
  se(dadosAnexoIE.numeroSubFuncao == "000") { continuar(); }

  fonte.inserirLinha([
    numeroFuncao: dadosAnexoIE.numeroFuncao,
    descricaoFuncao: dadosAnexoIE.descricaoFuncao,
    numeroSubfuncao: dadosAnexoIE.numeroSubFuncao,
    descricaoSubFuncao: dadosAnexoIE.descricaoSubFuncao,
    valorEmpenhado: dadosAnexoIE.valorEmpenhado,
    valorLiquidado: dadosAnexoIE.valorLiquidado,
    valorPago: dadosAnexoIE.valorPago,
    restosNaoProcessados: dadosAnexoIE.restosNaoProcessados,
    restosProcessados: dadosAnexoIE.restosProcessados,
    totalEmpenhado: dadosAnexoIE.totalEmpenhado,
    totalLiquidado: dadosAnexoIE.totalLiquidado,
    totalPago: dadosAnexoIE.totalPago,
    totalRestosNaoProcessados: dadosAnexoIE.totalRestosNaoProcessados,
    totalRestosProcessados: dadosAnexoIE.totalRestosProcessados,
    totalEmpenhadoIntra: dadosAnexoIE.totalEmpenhadoIntra,
    totalLiquidadoIntra: dadosAnexoIE.totalLiquidadoIntra,
    totalPagoIntra: dadosAnexoIE.totalPagoIntra,
    totalRestosNaoProcessadosIntra: dadosAnexoIE.totalRestosNaoProcessadosIntra,
    totalRestosProcessadosIntra: dadosAnexoIE.totalRestosProcessadosIntra,
    siaficIdentificacao: siaficIdentificacao,
    listaAssinaturas: listaAssinaturas
  ]);
}

retornar fonte;