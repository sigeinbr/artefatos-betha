// importando um componente
utilitarios = importar "utilitarios_contabil_cloud";

componenteAnexo9 = importar "componente_rreo_anexo9_2026";

//PARAMETROS
exercicio      = parametros.exercicio.valor;
consolidado    = parametros.consolidado?.selecionado?.valor;
entidadesLista = parametros.entidadesLista?.valor?:nulo;
emissao        = parametros.emissao?.selecionado?.valor?:nulo;
periodo        = parametros.periodo?.valor?:nulo;
incentivosContribuinteAtualizada = parametros.incentivosContribuinteAtualizada.valor?:0;
incentivosContribuinteEmpenhada = parametros.incentivosContribuinteEmpenhada.valor?:0;
incentivosInstituicaoFinanceiraAtualizada = parametros.incentivosInstituicaoFinanceiraAtualizada.valor?:0;
incentivosInstituicaoFinanceiraEmpenhada = parametros.incentivosInstituicaoFinanceiraEmpenhada.valor?:0;
codigoAssinatura = parametros.codigoAssinatura?.valor?:nulo;

ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def p_assinatura_fonte = null

/*ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = []
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

esquema = [
    valorReceitaAtualizada: Esquema.numero,
    valorReceitaRealizada: Esquema.numero,
    valorSaldoRealizado: Esquema.numero,
    dotacaoAtualizada: Esquema.numero,
    valorEmpenhado: Esquema.numero,
    valorSaldo: Esquema.numero,
    valorRegradeOuroAD: Esquema.numero,
    valorRegradeOuroBE: Esquema.numero,
    valorRegradeOuroCF: Esquema.numero,
    investAtualizada: Esquema.numero,
    inverFinanAtualizada: Esquema.numero,
    amortDividaAtualizada: Esquema.numero,
    incentivosFiscaisAtualizada: Esquema.numero,
    investEmpenhada: Esquema.numero,
    inverFinanEmpenhada: Esquema.numero,
    amortDividaEmpenhada: Esquema.numero,
    incentivosFiscaisEmpenhada: Esquema.numero,
    valorSaldoInvest: Esquema.numero,
    valorSaldoInverFinan: Esquema.numero,
    valorSaldoAmortDivida: Esquema.numero,
    valorSaldoIncentivosFiscais: Esquema.numero,
    valorIncentivosInstituicaoFinanceiraAtualizada: Esquema.numero,
    valorIncentivosInstituicaoFinanceiraEmpenhada: Esquema.numero,
    valorIncentivosInstituicaoFinanceiraSaldo: Esquema.numero,
    dotacaoAtualizadaLiquida: Esquema.numero,
    valorEmpenhadoLiquido: Esquema.numero,
    valorSaldoLiquido: Esquema.numero,
    listaAssinaturas: Esquema.lista(Esquema.objeto([ nome: Esquema.caracter,
                                                     cpf: Esquema.caracter,
                                                     funcao: Esquema.caracter,
                                                     complemento: Esquema.caracter ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

dadosAnexo9 = componenteAnexo9.dadosAnexo9(exercicio: exercicio,
                                           consolidado: consolidado,
                                           entidadesLista: entidadesLista,
                                           emissao: emissao,
                                           periodo: periodo,
                                           modelo: "F",
                                           incentivosContribuinteAtualizada: incentivosContribuinteAtualizada,
                                           incentivosContribuinteEmpenhada: incentivosContribuinteEmpenhada,
                                           incentivosInstituicaoFinanceiraAtualizada: incentivosInstituicaoFinanceiraAtualizada,
                                           incentivosInstituicaoFinanceiraEmpenhada: incentivosInstituicaoFinanceiraEmpenhada);

percorrer(dadosAnexo9){ dadosAnexo9 ->

  valorReceitaAtualizada = dadosAnexo9.valorReceitaAtualizada;
  valorReceitaRealizada = dadosAnexo9.valorReceitaRealizada;
  valorSaldoRealizado = dadosAnexo9.valorSaldoRealizado;
  dotacaoAtualizada = dadosAnexo9.dotacaoAtualizada;
  valorEmpenhado = dadosAnexo9.valorEmpenhado;
  valorSaldo = dadosAnexo9.valorSaldo;
  valorRegradeOuroAD = dadosAnexo9.valorRegradeOuroAD;
  valorRegradeOuroBE = dadosAnexo9.valorRegradeOuroBE;
  valorRegradeOuroCF = dadosAnexo9.valorRegradeOuroCF;
  investAtualizada = dadosAnexo9.investAtualizada;
  inverFinanAtualizada = dadosAnexo9.inverFinanAtualizada;
  amortDividaAtualizada = dadosAnexo9.amortDividaAtualizada;
  incentivosFiscaisAtualizada = dadosAnexo9.incentivosFiscaisAtualizada;
  investEmpenhada = dadosAnexo9.investEmpenhada;
  inverFinanEmpenhada = dadosAnexo9.inverFinanEmpenhada;
  amortDividaEmpenhada = dadosAnexo9.amortDividaEmpenhada;
  incentivosFiscaisEmpenhada = dadosAnexo9.incentivosFiscaisEmpenhada;
  valorSaldoInvest = dadosAnexo9.valorSaldoInvest;
  valorSaldoInverFinan = dadosAnexo9.valorSaldoInverFinan;
  valorSaldoAmortDivida = dadosAnexo9.valorSaldoAmortDivida;
  valorSaldoIncentivosFiscais = dadosAnexo9.valorSaldoIncentivosFiscais;
  valorIncentivosInstituicaoFinanceiraAtualizada = dadosAnexo9.valorIncentivosInstituicaoFinanceiraAtualizada;
  valorIncentivosInstituicaoFinanceiraEmpenhada = dadosAnexo9.valorIncentivosInstituicaoFinanceiraEmpenhada;
  valorIncentivosInstituicaoFinanceiraSaldo = dadosAnexo9.valorIncentivosInstituicaoFinanceiraSaldo;
  dotacaoAtualizadaLiquida = dadosAnexo9.dotacaoAtualizadaLiquida;
  valorEmpenhadoLiquido = dadosAnexo9.valorEmpenhadoLiquido;
  valorSaldoLiquido = dadosAnexo9.valorSaldoLiquido;

}

fonte.inserirLinha([
  valorReceitaAtualizada: valorReceitaAtualizada,
  valorReceitaRealizada: valorReceitaRealizada,
  valorSaldoRealizado: valorSaldoRealizado,
  dotacaoAtualizada: dotacaoAtualizada,
  valorEmpenhado: valorEmpenhado,
  valorSaldo: valorSaldo,
  valorRegradeOuroAD: valorRegradeOuroAD,
  valorRegradeOuroBE: valorRegradeOuroBE,
  valorRegradeOuroCF: valorRegradeOuroCF,
  listaAssinaturas: listaAssinaturas,
  investAtualizada: investAtualizada,
  inverFinanAtualizada: inverFinanAtualizada,
  amortDividaAtualizada: amortDividaAtualizada,
  incentivosFiscaisAtualizada: incentivosFiscaisAtualizada,
  investEmpenhada: investEmpenhada,
  inverFinanEmpenhada: inverFinanEmpenhada,
  amortDividaEmpenhada: amortDividaEmpenhada,
  incentivosFiscaisEmpenhada: incentivosFiscaisEmpenhada,
  valorSaldoInvest: valorSaldoInvest,
  valorSaldoInverFinan: valorSaldoInverFinan,
  valorSaldoAmortDivida: valorSaldoAmortDivida,
  valorSaldoIncentivosFiscais: valorSaldoIncentivosFiscais,
  valorIncentivosInstituicaoFinanceiraAtualizada: valorIncentivosInstituicaoFinanceiraAtualizada,
  valorIncentivosInstituicaoFinanceiraEmpenhada: valorIncentivosInstituicaoFinanceiraEmpenhada,
  valorIncentivosInstituicaoFinanceiraSaldo: valorIncentivosInstituicaoFinanceiraSaldo,
  dotacaoAtualizadaLiquida: dotacaoAtualizadaLiquida,
  valorEmpenhadoLiquido: valorEmpenhadoLiquido,
  valorSaldoLiquido: valorSaldoLiquido
]);

retornar fonte