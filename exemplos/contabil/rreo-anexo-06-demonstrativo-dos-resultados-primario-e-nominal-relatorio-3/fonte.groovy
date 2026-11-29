utilitarios = Scripts.utilitarios_contabil_cloud.importar();

/* PARÂMETROS */
exercicio = parametros.exercicio.valor;
exercicioAnt = (exercicio - 1);
consolidado = "" + parametros.consolidado.selecionado.valor;
entidadesLista = parametros.entidade?.valor?:nulo;
emissao = "M";
mesParametro = parametros.mes.valor;
codigoAssinatura = parametros.assinatura?.valor;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null 

nomeEntidade = "";
auxConsolidado = consolidado;

def descarteEntidades = [];
def componenteDescarte = null;
tentar{
  componenteDescarte = importar "lrf_pr_descarte"
} 
if(componenteDescarte != null) { descarteEntidades = componenteDescarte.descarteEntidades }

listaEntidade = [];
fonteEntidades = Dados.contabilidade.v1.entidades;
camposEntidades = "id"
criterioEntidades = "";

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                          				     false, 
       										 ordemAcertividadeAssinatura,
                                             criterioRegex)		

se(consolidado == "N"){
	criterioEntidades = "id in ($entidadesLista)"
}senao{
    criterioEntidades = "id > 0"
}

percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
    if(Integer.valueOf(String.valueOf(e.id)) in descarteEntidades){ continuar() }
    listaEntidade << e.id
}

entidade = listaEntidade;

/*IMPORTAÇÃO DE COMPONENTES*/
componenteResultadoPrimarioNominal = importar "componente_rreo_anexo6_2024";

//listaDadosAnexo6 = componenteResultadoPrimarioNominal.dadosResultadoPrimarioNominal(listaEntidade,entidade,consolidado,exercicio,exercicioAnt,mesParametro,codigoAssinatura,auxConsolidado);
listaDadosAnexo6 = componenteResultadoPrimarioNominal.dadosResultadoPrimarioNominal(
  listaEntidade: listaEntidade,
  entidade: entidade,
  consolidado: consolidado,
  exercicio: exercicio,
  exercicioAnt: exercicioAnt,
  mesParametro: mesParametro,
  codigoAssinatura: codigoAssinatura,
  auxConsolidado: auxConsolidado,
  resultadoPrimarioLDO: parametros?.resultadoPrimarioLDO?.valor?:0.00,
  resultadoNominalLDO: parametros?.resultadoNominalLDO?.valor?:0.00
);

percorrer(listaDadosAnexo6){ listaDadosAnexo6 ->
  nomeEntidade = listaDadosAnexo6.nomeEntidade;
  periodoEmissao = listaDadosAnexo6.periodoEmissao;
  totalReceitasCorrentesRealizado = listaDadosAnexo6.totalReceitasCorrentesRealizado;
  IPTURealizado = listaDadosAnexo6.IPTURealizado;
  ISSRealizado = listaDadosAnexo6.ISSRealizado;
  ITBIRealizado = listaDadosAnexo6.ITBIRealizado;
  IRRFRealizado = listaDadosAnexo6.IRRFRealizado;
  outrosimpostosTaxasRealizado = listaDadosAnexo6.outrosimpostosTaxasRealizado;
  impostosTaxasRealizado = listaDadosAnexo6.impostosTaxasRealizado;
  contribuicoesRealizado = listaDadosAnexo6.contribuicoesRealizado;
  aplicacoesFinanceirasRealizado = listaDadosAnexo6.aplicacoesFinanceirasRealizado;
  outrasReceitasPatrimoniaisRealizado = listaDadosAnexo6.outrasReceitasPatrimoniaisRealizado;
  receitaPatromonialRealizado = listaDadosAnexo6.receitaPatromonialRealizado;
  cotaParteFPMRealizado = listaDadosAnexo6.cotaParteFPMRealizado;
  cotaParteITRRealizado = listaDadosAnexo6.cotaParteITRRealizado;
  cotaParteIPVARealizado = listaDadosAnexo6.cotaParteIPVARealizado;
  cotaParteICMSRealizado = listaDadosAnexo6.cotaParteICMSRealizado;
  cotaParteIPIRealizado = listaDadosAnexo6.cotaParteIPIRealizado;
  desoneracaoICMSRealizado = listaDadosAnexo6.desoneracaoICMSRealizado;
  transferenciaFUNDEBRealizado = listaDadosAnexo6.transferenciaFUNDEBRealizado;
  outrasTransferenciasCorrentesRealizado = listaDadosAnexo6.outrasTransferenciasCorrentesRealizado;
  transferenciasCorrentesRealizado = listaDadosAnexo6.transferenciasCorrentesRealizado;
  outrasReceitasFinanceirasRealizado = listaDadosAnexo6.outrasReceitasFinanceirasRealizado;
  receitasCorrentesRestantesRealizado = listaDadosAnexo6.receitasCorrentesRestantesRealizado;
  demaisReceitasCorrentesRealizado = listaDadosAnexo6.demaisReceitasCorrentesRealizado;
  receitasPrimariasCorrentesRealizado = listaDadosAnexo6.receitasPrimariasCorrentesRealizado;
  totalReceitasCorrentesAtualizado = listaDadosAnexo6.totalReceitasCorrentesAtualizado;
  IPTUAtualizado = listaDadosAnexo6.IPTUAtualizado;
  ISSAtualizado = listaDadosAnexo6.ISSAtualizado;
  ITBIAtualizado = listaDadosAnexo6.ITBIAtualizado;
  IRRFAtualizado = listaDadosAnexo6.IRRFAtualizado;
  outrosimpostosTaxasAtualizado = listaDadosAnexo6.outrosimpostosTaxasAtualizado;
  impostosTaxasAtualizado = listaDadosAnexo6.impostosTaxasAtualizado;
  contribuicoesAtualizado = listaDadosAnexo6.contribuicoesAtualizado;
  aplicacoesFinanceirasAtualizado = listaDadosAnexo6.aplicacoesFinanceirasAtualizado;
  outrasReceitasPatrimoniaisAtualizado = listaDadosAnexo6.outrasReceitasPatrimoniaisAtualizado;
  receitaPatromonialAtualizado = listaDadosAnexo6.receitaPatromonialAtualizado;
  cotaParteFPMAtualizado = listaDadosAnexo6.cotaParteFPMAtualizado;
  cotaParteITRAtualizado = listaDadosAnexo6.cotaParteITRAtualizado;
  cotaParteIPVAAtualizado = listaDadosAnexo6.cotaParteIPVAAtualizado;
  cotaParteICMSAtualizado = listaDadosAnexo6.cotaParteICMSAtualizado;
  cotaParteIPIAtualizado = listaDadosAnexo6.cotaParteIPIAtualizado;
  desoneracaoICMSAtualizado = listaDadosAnexo6.desoneracaoICMSAtualizado;
  transferenciaFUNDEBAtualizado = listaDadosAnexo6.transferenciaFUNDEBAtualizado;
  outrasTransferenciasCorrentesAtualizado = listaDadosAnexo6.outrasTransferenciasCorrentesAtualizado;
  transferenciasCorrentesAtualizado = listaDadosAnexo6.transferenciasCorrentesAtualizado;
  outrasReceitasFinanceirasAtualizado = listaDadosAnexo6.outrasReceitasFinanceirasAtualizado;
  receitasCorrentesRestantesAtualizado = listaDadosAnexo6.receitasCorrentesRestantesAtualizado;
  demaisReceitasCorrentesAtualizado = listaDadosAnexo6.demaisReceitasCorrentesAtualizado;
  receitasPrimariasCorrentesAtualizado = listaDadosAnexo6.receitasPrimariasCorrentesAtualizado;
  operacoesCreditoAtualizado = listaDadosAnexo6.operacoesCreditoAtualizado;
  amortizacaoEmprestimosAtualizado = listaDadosAnexo6.amortizacaoEmprestimosAtualizado;
  receitasAlienacaoInvestimentosTemporariosAtualizado = listaDadosAnexo6.receitasAlienacaoInvestimentosTemporariosAtualizado;
  receitasAlienacaoInvestimentosPermanentesAtualizado = listaDadosAnexo6.receitasAlienacaoInvestimentosPermanentesAtualizado;
  outrasAlienacoesBensAtualizado = listaDadosAnexo6.outrasAlienacoesBensAtualizado;
  conveniosTransferenciasCapitalAtualizado = listaDadosAnexo6.conveniosTransferenciasCapitalAtualizado;
  outrasTransferenciasCapitalAtualizado = listaDadosAnexo6.outrasTransferenciasCapitalAtualizado;
  outrasReceitasCapitalNaoPrimariasAtualizado = listaDadosAnexo6.outrasReceitasCapitalNaoPrimariasAtualizado;
  outrasReceitasCapitalPrimariasAtualizado = listaDadosAnexo6.outrasReceitasCapitalPrimariasAtualizado;
  operacoesCreditoRealizado = listaDadosAnexo6.operacoesCreditoRealizado;
  amortizacaoEmprestimosRealizado = listaDadosAnexo6.amortizacaoEmprestimosRealizado;
  receitasAlienacaoInvestimentosTemporariosRealizado = listaDadosAnexo6.receitasAlienacaoInvestimentosTemporariosRealizado;
  receitasAlienacaoInvestimentosPermanentesRealizado = listaDadosAnexo6.receitasAlienacaoInvestimentosPermanentesRealizado;
  outrasAlienacoesBensRealizado = listaDadosAnexo6.outrasAlienacoesBensRealizado;
  conveniosTransferenciasCapitalRealizado = listaDadosAnexo6.conveniosTransferenciasCapitalRealizado;
  outrasTransferenciasCapitalRealizado = listaDadosAnexo6.outrasTransferenciasCapitalRealizado;
  outrasReceitasCapitalNaoPrimariasRealizado = listaDadosAnexo6.outrasReceitasCapitalNaoPrimariasRealizado;
  outrasReceitasCapitalPrimariasRealizado = listaDadosAnexo6.outrasReceitasCapitalPrimariasRealizado;
  alienacaoBensRealizado = listaDadosAnexo6.alienacaoBensRealizado;
  transferenciaCapitalRealizado = listaDadosAnexo6.transferenciaCapitalRealizado;
  outrasReceitasCapitalRealizado = listaDadosAnexo6.outrasReceitasCapitalRealizado;
  receitasCapitalRealizado = listaDadosAnexo6.receitasCapitalRealizado;
  receitasPrimariasCapitalRealizado = listaDadosAnexo6.receitasPrimariasCapitalRealizado;
  receitaPrimariaTotalRealizado = listaDadosAnexo6.receitaPrimariaTotalRealizado;
  alienacaoBensAtualizado = listaDadosAnexo6.alienacaoBensAtualizado;
  transferenciaCapitalAtualizado = listaDadosAnexo6.transferenciaCapitalAtualizado;
  outrasReceitasCapitalAtualizado = listaDadosAnexo6.outrasReceitasCapitalAtualizado;
  receitasCapitalAtualizado = listaDadosAnexo6.receitasCapitalAtualizado;
  receitasPrimariasCapitalAtualizado  = listaDadosAnexo6.receitasPrimariasCapitalAtualizado;
  receitaPrimariaTotalAtualizado = listaDadosAnexo6.receitaPrimariaTotalAtualizado;
  pessoalEncargosDotacaoAtualizada = listaDadosAnexo6.pessoalEncargosDotacaoAtualizada;
  pessoalEncargosEmpenhado = listaDadosAnexo6.pessoalEncargosEmpenhado;
  pessoalEncargosLiquidado = listaDadosAnexo6.pessoalEncargosLiquidado;
  pessoalEncargosPago = listaDadosAnexo6.pessoalEncargosPago;
  jurosEncargosDividaDotacaoAtualizada = listaDadosAnexo6.jurosEncargosDividaDotacaoAtualizada;
  jurosEncargosDividaEmpenhado = listaDadosAnexo6.jurosEncargosDividaEmpenhado;
  jurosEncargosDividaLiquidado = listaDadosAnexo6.jurosEncargosDividaLiquidado;
  jurosEncargosDividaPago = listaDadosAnexo6.jurosEncargosDividaPago;
  outrasDespesasCorrentesDotacaoAtualizada = listaDadosAnexo6.outrasDespesasCorrentesDotacaoAtualizada;
  outrasDespesasCorrentesEmpenhado = listaDadosAnexo6.outrasDespesasCorrentesEmpenhado;
  outrasDespesasCorrentesLiquidado = listaDadosAnexo6.outrasDespesasCorrentesLiquidado;
  outrasDespesasCorrentesPago = listaDadosAnexo6.outrasDespesasCorrentesPago;
  investimentosDotacaoAtualizada = listaDadosAnexo6.investimentosDotacaoAtualizada;
  investimentosEmpenhado = listaDadosAnexo6.investimentosEmpenhado;
  investimentosLiquidado = listaDadosAnexo6.investimentosLiquidado;
  investimentosPago = listaDadosAnexo6.investimentosPago;
  concessaoEmpestimosFinanciamentosDotacaoAtualizada = listaDadosAnexo6.concessaoEmpestimosFinanciamentosDotacaoAtualizada;
  concessaoEmpestimosFinanciamentosEmpenhado = listaDadosAnexo6.concessaoEmpestimosFinanciamentosEmpenhado;
  concessaoEmpestimosFinanciamentosLiquidado = listaDadosAnexo6.concessaoEmpestimosFinanciamentosLiquidado;
  concessaoEmpestimosFinanciamentosPago	= listaDadosAnexo6.concessaoEmpestimosFinanciamentosPago;
  aquisicaoTituloCapitalDotacaoAtualizada = listaDadosAnexo6.aquisicaoTituloCapitalDotacaoAtualizada;
  aquisicaoTituloCapitalEmpenhado = listaDadosAnexo6.aquisicaoTituloCapitalEmpenhado;
  aquisicaoTituloCapitalLiquidado = listaDadosAnexo6.aquisicaoTituloCapitalLiquidado;
  aquisicaoTituloCapitalPago = listaDadosAnexo6.aquisicaoTituloCapitalPago;
  aquisicaoTituloCreditoDotacaoAtualizada = listaDadosAnexo6.aquisicaoTituloCreditoDotacaoAtualizada;
  aquisicaoTituloCreditoEmpenhado = listaDadosAnexo6.aquisicaoTituloCreditoEmpenhado;
  aquisicaoTituloCreditoLiquidado = listaDadosAnexo6.aquisicaoTituloCreditoLiquidado;
  aquisicaoTituloCreditoPago = listaDadosAnexo6.aquisicaoTituloCreditoPago;
  demaisInversoesFinanceirasDotacaoAtualizada = listaDadosAnexo6.demaisInversoesFinanceirasDotacaoAtualizada;
  demaisInversoesFinanceirasEmpenhado = listaDadosAnexo6.demaisInversoesFinanceirasEmpenhado;
  demaisInversoesFinanceirasLiquidado = listaDadosAnexo6.demaisInversoesFinanceirasLiquidado;
  demaisInversoesFinanceirasPago = listaDadosAnexo6.demaisInversoesFinanceirasPago;
  amortizacaoDividaDotacaoAtualizada = listaDadosAnexo6.amortizacaoDividaDotacaoAtualizada;
  amortizacaoDividaEmpenhado = listaDadosAnexo6.amortizacaoDividaEmpenhado;
  amortizacaoDividaLiquidado = listaDadosAnexo6.amortizacaoDividaLiquidado;
  amortizacaoDividaPago = listaDadosAnexo6.amortizacaoDividaPago;
  reservaContingenciaDotacaoAtualizada = listaDadosAnexo6.reservaContingenciaDotacaoAtualizada;
  reservaContingenciaEmpenhado = listaDadosAnexo6.reservaContingenciaEmpenhado;
  reservaContingenciaLiquidado = listaDadosAnexo6.reservaContingenciaLiquidado;
  reservaContingenciaPago = listaDadosAnexo6.reservaContingenciaPago;
  despesasCorrentesDotacaoAtualizada = listaDadosAnexo6.despesasCorrentesDotacaoAtualizada;
  despesasCorrentesEmpenhado = listaDadosAnexo6.despesasCorrentesEmpenhado;
  despesasCorrentesLiquidado = listaDadosAnexo6.despesasCorrentesLiquidado;
  despesasCorrentesPago = listaDadosAnexo6.despesasCorrentesPago;
  despesasPrimariasCorrentesDotacaoAtualizada = listaDadosAnexo6.despesasPrimariasCorrentesDotacaoAtualizada;
  despesasPrimariasCorrentesEmpenhado = listaDadosAnexo6.despesasPrimariasCorrentesEmpenhado;
  despesasPrimariasCorrentesLiquidado = listaDadosAnexo6.despesasPrimariasCorrentesLiquidado;
  despesasPrimariasCorrentesPago = listaDadosAnexo6.despesasPrimariasCorrentesPago;
  inversoesFinanceirasDotacaoAtualizada = listaDadosAnexo6.inversoesFinanceirasDotacaoAtualizada;
  inversoesFinanceirasEmpenhado = listaDadosAnexo6.inversoesFinanceirasEmpenhado;
  inversoesFinanceirasLiquidado = listaDadosAnexo6.inversoesFinanceirasLiquidado;
  inversoesFinanceirasPago = listaDadosAnexo6.inversoesFinanceirasPago;
  despesasCapitalDotacaoAtualizada = listaDadosAnexo6.despesasCapitalDotacaoAtualizada;
  despesasCapitalEmpenhado = listaDadosAnexo6.despesasCapitalEmpenhado;
  despesasCapitalLiquidado = listaDadosAnexo6.despesasCapitalLiquidado;
  despesasCapitalPago = listaDadosAnexo6.despesasCapitalPago;
  despesasPrimariasCapitalDotacaoAtualizada = listaDadosAnexo6.despesasPrimariasCapitalDotacaoAtualizada;
  despesasPrimariasCapitalEmpenhado = listaDadosAnexo6.despesasPrimariasCapitalEmpenhado;
  despesasPrimariasCapitalLiquidado = listaDadosAnexo6.despesasPrimariasCapitalLiquidado;
  despesasPrimariasCapitalPago = listaDadosAnexo6.despesasPrimariasCapitalPago;
  despesasPrimariasTotalDotacaoAtualizada = listaDadosAnexo6.despesasPrimariasTotalDotacaoAtualizada;
  despesasPrimariasTotalEmpenhado = listaDadosAnexo6.despesasPrimariasTotalEmpenhado;
  despesasPrimariasTotalLiquidado = listaDadosAnexo6.despesasPrimariasTotalLiquidado;
  despesasPrimariasTotalPago = listaDadosAnexo6.despesasPrimariasTotalPago;  
  pessoalEncargosRestosProcessadosPagos = listaDadosAnexo6.pessoalEncargosRestosProcessadosPagos;
  pessoalEncargosRestosNaoProcessadosLiquidados = listaDadosAnexo6.pessoalEncargosRestosNaoProcessadosLiquidados;
  pessoalEncargosRestosNaoProcessadosPagos = listaDadosAnexo6.pessoalEncargosRestosNaoProcessadosPagos;
  jurosEncargosDividaRestosProcessadosPagos = listaDadosAnexo6.jurosEncargosDividaRestosProcessadosPagos;
  jurosEncargosDividaRestosNaoProcessadosLiquidados = listaDadosAnexo6.jurosEncargosDividaRestosNaoProcessadosLiquidados;
  jurosEncargosDividaRestosNaoProcessadosPagos = listaDadosAnexo6.jurosEncargosDividaRestosNaoProcessadosPagos;
  outrasDespesasCorrentesRestosProcessadosPagos = listaDadosAnexo6.outrasDespesasCorrentesRestosProcessadosPagos;
  outrasDespesasCorrentesRestosNaoProcessadosLiquidados = listaDadosAnexo6.outrasDespesasCorrentesRestosNaoProcessadosLiquidados;
  outrasDespesasCorrentesRestosNaoProcessadosPagos = listaDadosAnexo6.outrasDespesasCorrentesRestosNaoProcessadosPagos;
  investimentosRestosProcessadosPagos = listaDadosAnexo6.investimentosRestosProcessadosPagos;
  investimentosRestosNaoProcessadosLiquidados = listaDadosAnexo6.investimentosRestosNaoProcessadosLiquidados;
  investimentosRestosNaoProcessadosPagos = listaDadosAnexo6.investimentosRestosNaoProcessadosPagos;
  concessaoEmpestimosFinanciamentosRestosProcessadosPagos = listaDadosAnexo6.concessaoEmpestimosFinanciamentosRestosProcessadosPagos;
  concessaoEmpestimosFinanciamentosRestosNaoProcessadosLiquidados = listaDadosAnexo6.concessaoEmpestimosFinanciamentosRestosNaoProcessadosLiquidados;
  concessaoEmpestimosFinanciamentosRestosNaoProcessadosPagos = listaDadosAnexo6.concessaoEmpestimosFinanciamentosRestosNaoProcessadosPagos;
  aquisicaoTituloCapitalRestosProcessadosPagos = listaDadosAnexo6.aquisicaoTituloCapitalRestosProcessadosPagos;
  aquisicaoTituloCapitalRestosNaoProcessadosLiquidados = listaDadosAnexo6.aquisicaoTituloCapitalRestosNaoProcessadosLiquidados;
  aquisicaoTituloCapitalRestosNaoProcessadosPagos = listaDadosAnexo6.aquisicaoTituloCapitalRestosNaoProcessadosPagos;
  aquisicaoTituloCreditoRestosProcessadosPagos = listaDadosAnexo6.aquisicaoTituloCreditoRestosProcessadosPagos;
  aquisicaoTituloCreditoRestosNaoProcessadosLiquidados = listaDadosAnexo6.aquisicaoTituloCreditoRestosNaoProcessadosLiquidados;
  aquisicaoTituloCreditoRestosNaoProcessadosPagos = listaDadosAnexo6.aquisicaoTituloCreditoRestosNaoProcessadosPagos;
  demaisInversoesFinanceirasRestosProcessadosPagos = listaDadosAnexo6.demaisInversoesFinanceirasRestosProcessadosPagos;
  demaisInversoesFinanceirasRestosNaoProcessadosLiquidados = listaDadosAnexo6.demaisInversoesFinanceirasRestosNaoProcessadosLiquidados;
  demaisInversoesFinanceirasRestosNaoProcessadosPagos = listaDadosAnexo6.demaisInversoesFinanceirasRestosNaoProcessadosPagos;
  amortizacaoDividaRestosProcessadosPagos = listaDadosAnexo6.amortizacaoDividaRestosProcessadosPagos;
  amortizacaoDividaRestosNaoProcessadosLiquidados = listaDadosAnexo6.amortizacaoDividaRestosNaoProcessadosLiquidados;
  amortizacaoDividaRestosNaoProcessadosPagos = listaDadosAnexo6.amortizacaoDividaRestosNaoProcessadosPagos;
  reservaContingenciaRestosProcessadosPagos = listaDadosAnexo6.reservaContingenciaRestosProcessadosPagos;
  reservaContingenciaRestosNaoProcessadosLiquidados = listaDadosAnexo6.reservaContingenciaRestosNaoProcessadosLiquidados;
  reservaContingenciaRestosNaoProcessadosPagos = listaDadosAnexo6.reservaContingenciaRestosNaoProcessadosPagos;
  despesasCorrentesRestosProcessadosPagos = listaDadosAnexo6.despesasCorrentesRestosProcessadosPagos;
  despesasCorrentesRestoNaoProcessadosLiquidados = listaDadosAnexo6.despesasCorrentesRestoNaoProcessadosLiquidados;
  despesasCorrentesRestoNaoProcessadosPagos = listaDadosAnexo6.despesasCorrentesRestoNaoProcessadosPagos;
  despesasPrimariasCorrentesRestosProcessadosPagos = listaDadosAnexo6.despesasPrimariasCorrentesRestosProcessadosPagos;
  despesasPrimariasCorrentesRestosNaoProcessadosLiquidados = listaDadosAnexo6.despesasPrimariasCorrentesRestosNaoProcessadosLiquidados;
  despesasPrimariasCorrentesRestosNaoProcessadosPagos = listaDadosAnexo6.despesasPrimariasCorrentesRestosNaoProcessadosPagos;
  inversoesFinanceirasRestosProcessadosPagos = listaDadosAnexo6.inversoesFinanceirasRestosProcessadosPagos;
  inversoesFinanceirasRestosNaoProcessadosLiquidados = listaDadosAnexo6.inversoesFinanceirasRestosNaoProcessadosLiquidados;
  inversoesFinanceirasRestosNaoProcessadosPagos = listaDadosAnexo6.inversoesFinanceirasRestosNaoProcessadosPagos;
  despesasCapitalRestosProcessadosPagos = listaDadosAnexo6.despesasCapitalRestosProcessadosPagos;
  despesasCapitalRestosNaoProcessadosLiquidados = listaDadosAnexo6.despesasCapitalRestosNaoProcessadosLiquidados;
  despesasCapitalRestosNaoProcessadosPagos = listaDadosAnexo6.despesasCapitalRestosNaoProcessadosPagos;
  despesasPrimariasCapitalRestosProcessadosPagos = listaDadosAnexo6.despesasPrimariasCapitalRestosProcessadosPagos;
  despesasPrimariasCapitalRestosNaoProcessadosLiquidados = listaDadosAnexo6.despesasPrimariasCapitalRestosNaoProcessadosLiquidados;
  despesasPrimariasCapitalRestosNaoProcessadosPagos = listaDadosAnexo6.despesasPrimariasCapitalRestosNaoProcessadosPagos;
  despesasPrimariasTotalRestosProcessadosPagos = listaDadosAnexo6.despesasPrimariasTotalRestosProcessadosPagos;
  despesasPrimariasTotalRestosNaoProcessadosLiquidados = listaDadosAnexo6.despesasPrimariasTotalRestosNaoProcessadosLiquidados;
  despesasPrimariasTotalRestosNaoProcessadosPagos = listaDadosAnexo6.despesasPrimariasTotalRestosNaoProcessadosPagos;
  jurosEncargosAtivos = listaDadosAnexo6.jurosEncargosAtivos;
  jurosEncargosPassivos = listaDadosAnexo6.jurosEncargosPassivos;
  disponibilidadeCaixaBruta = listaDadosAnexo6.disponibilidadeCaixaBruta;
  demaisHavaresFinanceiros = listaDadosAnexo6.demaisHavaresFinanceiros;
  depositosRestituivesValoresVinculados = listaDadosAnexo6.depositosRestituivesValoresVinculados;
  restosPagarProcessadosXXX = listaDadosAnexo6.restosPagarProcessadosXXX;
  totalResultadoPrimario = listaDadosAnexo6.totalResultadoPrimario;
  totalResultadoNominal = listaDadosAnexo6.totalResultadoNominal;
  disponibilidadeCaixa = listaDadosAnexo6.disponibilidadeCaixa;
  deducoesXXIX = listaDadosAnexo6.deducoesXXIX;
  receitaAlienacaoInvestimentosPermanentes = listaDadosAnexo6.receitaAlienacaoInvestimentosPermanentes;
  recursosArrecadadosExerciciosAnterioresRPPS = listaDadosAnexo6.recursosArrecadadosExerciciosAnterioresRPPS;
  reservaOrcamentariaRPPS = listaDadosAnexo6.reservaOrcamentariaRPPS;
  superavitFinanceiroAberturaCreditoAndicionais = listaDadosAnexo6.superavitFinanceiroAberturaCreditoAndicionais;
  dividaConsolidadaExercicioAnterior = listaDadosAnexo6.dividaConsolidadaExercicioAnterior;
  deducoesXXIXExercicioAnterior = listaDadosAnexo6.deducoesXXIXExercicioAnterior;
  disponibilidadeCaixaExercicioAnterior = listaDadosAnexo6.disponibilidadeCaixaExercicioAnterior;
  disponibilidadeCaixaBrutaExercicioAnterior = listaDadosAnexo6.disponibilidadeCaixaBrutaExercicioAnterior;
  restosPagarProcessadosXXXExercicioAnterior = listaDadosAnexo6.restosPagarProcessadosXXXExercicioAnterior;
  demaisHavaresFinanceirosExercicioAnterior = listaDadosAnexo6.demaisHavaresFinanceirosExercicioAnterior;
  depositosRestituivesValoresVinculadosAnteriores = listaDadosAnexo6.depositosRestituivesValoresVinculadosAnteriores;
  dividaConsolidadaLiquidadaExercicioAnterior = listaDadosAnexo6.dividaConsolidadaLiquidadaExercicioAnterior;
  resultadoNominalExercicioAnterior = listaDadosAnexo6.resultadoNominalExercicioAnterior;
  dividaConsolidadaExercicio = listaDadosAnexo6.dividaConsolidadaExercicio;
  variacaoCambial = listaDadosAnexo6.variacaoCambial;
  dividaConsolidadaLiquidadaExercicio = listaDadosAnexo6.dividaConsolidadaLiquidadaExercicio;
  variacaoSaldoRPP = listaDadosAnexo6.variacaoSaldoRPP;
  resultadoNominalExercicio = listaDadosAnexo6.resultadoNominalExercicio;
  saldoExerciciosAnteriores = listaDadosAnexo6.saldoExerciciosAnteriores;
  outrosAjustesXXXV = listaDadosAnexo6.outrosAjustesXXXV;
  resultadoNominalAjustado = listaDadosAnexo6.resultadoNominalAjustado;
  resultadoPrimarioXXXVII = listaDadosAnexo6.resultadoPrimarioXXXVII;
  exercicioAnt = (""+exercicioAnt);
  transfConstLegaisDotacaoAtualizada = listaDadosAnexo6.transfConstLegaisDotacaoAtualizada;
  transfConstLegaisEmpenhado = listaDadosAnexo6.transfConstLegaisEmpenhado;
  transfConstLegaisLiquidado = listaDadosAnexo6.transfConstLegaisLiquidado;
  transfConstLegaisPago = listaDadosAnexo6.transfConstLegaisPago;
  transfConstLegaisRestosProcessadosPagos = listaDadosAnexo6.transfConstLegaisRestosProcessadosPagos;
  transfConstLegaisRestosNaoProcessadosLiquidados  = listaDadosAnexo6.transfConstLegaisRestosNaoProcessadosLiquidados;
  transfConstLegaisRestosNaoProcessadosPagos = listaDadosAnexo6.transfConstLegaisRestosNaoProcessadosPagos;
  demaisDespCorrenteDotacaoAtualizada = listaDadosAnexo6.demaisDespCorrenteDotacaoAtualizada;
  demaisDespCorrenteEmpenhado = listaDadosAnexo6.demaisDespCorrenteEmpenhado;
  demaisDespCorrenteLiquidado = listaDadosAnexo6.demaisDespCorrenteLiquidado;
  demaisDespCorrentePago = listaDadosAnexo6.demaisDespCorrentePago;
  demaisDespCorrentesRestosProcessadosPagos = listaDadosAnexo6.demaisDespCorrentesRestosProcessadosPagos;
  demaisDespCorrentesRestosNaoProcessadosLiquidados = listaDadosAnexo6.demaisDespCorrentesRestosNaoProcessadosLiquidados;
  demaisDespCorrentesRestosNaoProcessadosPagos = listaDadosAnexo6.demaisDespCorrentesRestosNaoProcessadosPagos;
  resultadoPrimarioLDO = listaDadosAnexo6.resultadoPrimarioLDO;
  resultadoNominalLDO = listaDadosAnexo6.resultadoNominalLDO;
  receitasPrimariasCorrentesRPPSRealizado = listaDadosAnexo6.receitasPrimariasCorrentesRPPSRealizado;
  receitasPrimariasCorrentesRPPSAtualizado = listaDadosAnexo6.receitasPrimariasCorrentesRPPSAtualizado;
  receitasNaoPrimariasCorrentesRPPSRealizado = listaDadosAnexo6.receitasNaoPrimariasCorrentesRPPSRealizado;
  receitasNaoPrimariasCorrentesRPPSAtualizado = listaDadosAnexo6.receitasNaoPrimariasCorrentesRPPSAtualizado;
  receitasPrimariasCapitalRPPSRealizado = listaDadosAnexo6.receitasPrimariasCapitalRPPSRealizado;
  receitasPrimariasCapitalRPPSAtualizado = listaDadosAnexo6.receitasPrimariasCapitalRPPSAtualizado;
  receitasNaoPrimariasCapitalRPPSRealizado = listaDadosAnexo6.receitasNaoPrimariasCapitalRPPSRealizado;
  receitasNaoPrimariasCapitalRPPSAtualizado = listaDadosAnexo6.receitasNaoPrimariasCapitalRPPSAtualizado;
  receitaPrimariaTotalExcetoRPPSAtualizado = listaDadosAnexo6.receitaPrimariaTotalExcetoRPPSAtualizado;
  receitaPrimariaTotalExcetoRPPSRealizado = listaDadosAnexo6.receitaPrimariaTotalExcetoRPPSRealizado;
  despesasPrimariasCorrentesRPPSDotacaoAtualizada = listaDadosAnexo6.despesasPrimariasCorrentesRPPSDotacaoAtualizada;
  despesasPrimariasCorrentesRPPSEmpenhado = listaDadosAnexo6.despesasPrimariasCorrentesRPPSEmpenhado;
  despesasPrimariasCorrentesRPPSLiquidado = listaDadosAnexo6.despesasPrimariasCorrentesRPPSLiquidado;
  despesasPrimariasCorrentesRPPSPago = listaDadosAnexo6.despesasPrimariasCorrentesRPPSPago;
  despesasNaoPrimariasCorrentesRPPSDotacaoAtualizada = listaDadosAnexo6.despesasNaoPrimariasCorrentesRPPSDotacaoAtualizada;
  despesasNaoPrimariasCorrentesRPPSEmpenhado = listaDadosAnexo6.despesasNaoPrimariasCorrentesRPPSEmpenhado;
  despesasNaoPrimariasCorrentesRPPSLiquidado = listaDadosAnexo6.despesasNaoPrimariasCorrentesRPPSLiquidado;
  despesasNaoPrimariasCorrentesRPPSPago = listaDadosAnexo6.despesasNaoPrimariasCorrentesRPPSPago;
  despesasPrimariasCapitalRPPSDotacaoAtualizada = listaDadosAnexo6.despesasPrimariasCapitalRPPSDotacaoAtualizada;
  despesasPrimariasCapitalRPPSEmpenhado = listaDadosAnexo6.despesasPrimariasCapitalRPPSEmpenhado;
  despesasPrimariasCapitalRPPSLiquidado = listaDadosAnexo6.despesasPrimariasCapitalRPPSLiquidado;
  despesasPrimariasCapitalRPPSPago = listaDadosAnexo6.despesasPrimariasCapitalRPPSPago;
  despesasNaoPrimariasCapitalRPPSDotacaoAtualizada = listaDadosAnexo6.despesasNaoPrimariasCapitalRPPSDotacaoAtualizada;
  despesasNaoPrimariasCapitalRPPSEmpenhado = listaDadosAnexo6.despesasNaoPrimariasCapitalRPPSEmpenhado;
  despesasNaoPrimariasCapitalRPPSLiquidado = listaDadosAnexo6.despesasNaoPrimariasCapitalRPPSLiquidado;
  despesasNaoPrimariasCapitalRPPSPago = listaDadosAnexo6.despesasNaoPrimariasCapitalRPPSPago;
  despesasPrimariasTotalDotacaoAtualizadaExcetoRPPS = listaDadosAnexo6.despesasPrimariasTotalDotacaoAtualizadaExcetoRPPS;
  despesasPrimariasTotalEmpenhadoExcetoRPPS = listaDadosAnexo6.despesasPrimariasTotalEmpenhadoExcetoRPPS;
  despesasPrimariasTotalLiquidadoExcetoRPPS = listaDadosAnexo6.despesasPrimariasTotalLiquidadoExcetoRPPS;
  despesasPrimariasTotalPagoExcetoRPPS = listaDadosAnexo6.despesasPrimariasTotalPagoExcetoRPPS;
  despesasPrimariasCorrentesRPPS_RPPagos = listaDadosAnexo6.despesasPrimariasCorrentesRPPS_RPPagos;
  despesasPrimariasCorrentesRPPS_RNPLiquidados = listaDadosAnexo6.despesasPrimariasCorrentesRPPS_RNPLiquidados;
  despesasPrimariasCorrentesRPPS_RNPPagos = listaDadosAnexo6.despesasPrimariasCorrentesRPPS_RNPPagos;
  despesasNaoPrimariasCorrentesRPPS_RPPagos = listaDadosAnexo6.despesasNaoPrimariasCorrentesRPPS_RPPagos;
  despesasNaoPrimariasCorrentesRPPS_RNPLiquidados = listaDadosAnexo6.despesasNaoPrimariasCorrentesRPPS_RNPLiquidados;
  despesasNaoPrimariasCorrentesRPPS_RNPPagos = listaDadosAnexo6.despesasNaoPrimariasCorrentesRPPS_RNPPagos;
  despesasPrimariasCapitalRPPS_RPPagos = listaDadosAnexo6.despesasPrimariasCapitalRPPS_RPPagos;
  despesasPrimariasCapitalRPPS_RNPLiquidados = listaDadosAnexo6.despesasPrimariasCapitalRPPS_RNPLiquidados;
  despesasPrimariasCapitalRPPS_RNPPagos = listaDadosAnexo6.despesasPrimariasCapitalRPPS_RNPPagos;
  despesasNaoPrimariasCapitalRPPS_RPPagos = listaDadosAnexo6.despesasNaoPrimariasCapitalRPPS_RPPagos;
  despesasNaoPrimariasCapitalRPPS_RNPLiquidados = listaDadosAnexo6.despesasNaoPrimariasCapitalRPPS_RNPLiquidados;
  despesasNaoPrimariasCapitalRPPS_RNPPagos = listaDadosAnexo6.despesasNaoPrimariasCapitalRPPS_RNPPagos;
  despesasPrimariasTotalRPPagosExcetoRPPS = listaDadosAnexo6.despesasPrimariasTotalRPPagosExcetoRPPS;
  despesasPrimariasTotalRNPLiquidadosExcetoRPPS = listaDadosAnexo6.despesasPrimariasTotalRNPLiquidadosExcetoRPPS;
  despesasPrimariasTotalRNPPagosExcetoRPPS = listaDadosAnexo6.despesasPrimariasTotalRNPPagosExcetoRPPS;
  totalResultadoPrimarioSemRPPS = listaDadosAnexo6.totalResultadoPrimarioSemRPPS;
  uf = listaDadosAnexo6.uf;

}// fim percorrer componente an6

/*
ESQUEMA
*/
esquema = [
    nomeEntidade: Esquema.caracter,
    periodoEmissao: Esquema.caracter,
    totalReceitasCorrentesRealizado: Esquema.numero,
    IPTURealizado: Esquema.numero,
    ISSRealizado: Esquema.numero,
    ITBIRealizado: Esquema.numero,
    IRRFRealizado: Esquema.numero,
    outrosimpostosTaxasRealizado: Esquema.numero,
    impostosTaxasRealizado: Esquema.numero,
    contribuicoesRealizado: Esquema.numero,
    aplicacoesFinanceirasRealizado: Esquema.numero,
    outrasReceitasPatrimoniaisRealizado: Esquema.numero,
    receitaPatromonialRealizado: Esquema.numero,
    cotaParteFPMRealizado: Esquema.numero,
    cotaParteITRRealizado: Esquema.numero,
    cotaParteIPVARealizado: Esquema.numero,
    cotaParteICMSRealizado: Esquema.numero,
    cotaParteIPIRealizado: Esquema.numero,
    desoneracaoICMSRealizado: Esquema.numero,
    transferenciaFUNDEBRealizado: Esquema.numero,
    outrasTransferenciasCorrentesRealizado: Esquema.numero,
    transferenciasCorrentesRealizado: Esquema.numero,
    outrasReceitasFinanceirasRealizado: Esquema.numero,
    receitasCorrentesRestantesRealizado	: Esquema.numero,
    demaisReceitasCorrentesRealizado: Esquema.numero,
    receitasPrimariasCorrentesRealizado: Esquema.numero,
    totalReceitasCorrentesAtualizado: Esquema.numero,
    IPTUAtualizado: Esquema.numero,
    ISSAtualizado: Esquema.numero,
    ITBIAtualizado: Esquema.numero,
    IRRFAtualizado: Esquema.numero,
    outrosimpostosTaxasAtualizado: Esquema.numero,
    impostosTaxasAtualizado: Esquema.numero,
    contribuicoesAtualizado: Esquema.numero,
    aplicacoesFinanceirasAtualizado: Esquema.numero,
    outrasReceitasPatrimoniaisAtualizado: Esquema.numero,
    receitaPatromonialAtualizado: Esquema.numero,
    cotaParteFPMAtualizado: Esquema.numero,
    cotaParteITRAtualizado: Esquema.numero,
    cotaParteIPVAAtualizado: Esquema.numero,
    cotaParteICMSAtualizado: Esquema.numero,
    cotaParteIPIAtualizado: Esquema.numero,
    desoneracaoICMSAtualizado: Esquema.numero,
    transferenciaFUNDEBAtualizado: Esquema.numero,
    outrasTransferenciasCorrentesAtualizado: Esquema.numero,
    transferenciasCorrentesAtualizado: Esquema.numero,
    outrasReceitasFinanceirasAtualizado	: Esquema.numero,
    receitasCorrentesRestantesAtualizado: Esquema.numero,
    demaisReceitasCorrentesAtualizado: Esquema.numero,
    receitasPrimariasCorrentesAtualizado: Esquema.numero,
    operacoesCreditoAtualizado: Esquema.numero,
    amortizacaoEmprestimosAtualizado: Esquema.numero,
    receitasAlienacaoInvestimentosTemporariosAtualizado: Esquema.numero,
    receitasAlienacaoInvestimentosPermanentesAtualizado: Esquema.numero,
    outrasAlienacoesBensAtualizado: Esquema.numero,
    conveniosTransferenciasCapitalAtualizado: Esquema.numero,
    outrasTransferenciasCapitalAtualizado: Esquema.numero,
    outrasReceitasCapitalNaoPrimariasAtualizado: Esquema.numero,
    outrasReceitasCapitalPrimariasAtualizado: Esquema.numero,
    operacoesCreditoRealizado: Esquema.numero,
    amortizacaoEmprestimosRealizado: Esquema.numero,
    receitasAlienacaoInvestimentosTemporariosRealizado: Esquema.numero,
    receitasAlienacaoInvestimentosPermanentesRealizado: Esquema.numero,
    outrasAlienacoesBensRealizado: Esquema.numero,
    conveniosTransferenciasCapitalRealizado: Esquema.numero,
    outrasTransferenciasCapitalRealizado: Esquema.numero,
    outrasReceitasCapitalNaoPrimariasRealizado: Esquema.numero,
    outrasReceitasCapitalPrimariasRealizado: Esquema.numero,
    alienacaoBensRealizado: Esquema.numero,
    transferenciaCapitalRealizado: Esquema.numero,
    outrasReceitasCapitalRealizado: Esquema.numero,
    receitasCapitalRealizado: Esquema.numero,
    receitasPrimariasCapitalRealizado: Esquema.numero,
    receitaPrimariaTotalRealizado: Esquema.numero,
    alienacaoBensAtualizado: Esquema.numero,
    transferenciaCapitalAtualizado: Esquema.numero,
    outrasReceitasCapitalAtualizado: Esquema.numero,
    receitasCapitalAtualizado: Esquema.numero,
    receitasPrimariasCapitalAtualizado: Esquema.numero,
    receitaPrimariaTotalAtualizado: Esquema.numero,
    pessoalEncargosDotacaoAtualizada: Esquema.numero,
    pessoalEncargosEmpenhado: Esquema.numero,
    pessoalEncargosLiquidado: Esquema.numero,
    pessoalEncargosPago: Esquema.numero,
    jurosEncargosDividaDotacaoAtualizada: Esquema.numero,
    jurosEncargosDividaEmpenhado: Esquema.numero,
    jurosEncargosDividaLiquidado: Esquema.numero,
    jurosEncargosDividaPago: Esquema.numero,
    outrasDespesasCorrentesDotacaoAtualizada: Esquema.numero,
    outrasDespesasCorrentesEmpenhado: Esquema.numero,
    outrasDespesasCorrentesLiquidado: Esquema.numero,
    outrasDespesasCorrentesPago: Esquema.numero,
    investimentosDotacaoAtualizada: Esquema.numero,
    investimentosEmpenhado: Esquema.numero,
    investimentosLiquidado: Esquema.numero,
    investimentosPago: Esquema.numero,
    concessaoEmpestimosFinanciamentosDotacaoAtualizada: Esquema.numero,
    concessaoEmpestimosFinanciamentosEmpenhado: Esquema.numero,
    concessaoEmpestimosFinanciamentosLiquidado: Esquema.numero,
    concessaoEmpestimosFinanciamentosPago: Esquema.numero,
    aquisicaoTituloCapitalDotacaoAtualizada: Esquema.numero,
    aquisicaoTituloCapitalEmpenhado: Esquema.numero,
    aquisicaoTituloCapitalLiquidado: Esquema.numero,
    aquisicaoTituloCapitalPago: Esquema.numero,
    aquisicaoTituloCreditoDotacaoAtualizada: Esquema.numero,
    aquisicaoTituloCreditoEmpenhado: Esquema.numero,
    aquisicaoTituloCreditoLiquidado: Esquema.numero,
    aquisicaoTituloCreditoPago: Esquema.numero,
    demaisInversoesFinanceirasDotacaoAtualizada: Esquema.numero,
    demaisInversoesFinanceirasEmpenhado: Esquema.numero,
    demaisInversoesFinanceirasLiquidado: Esquema.numero,
    demaisInversoesFinanceirasPago: Esquema.numero,
    amortizacaoDividaDotacaoAtualizada: Esquema.numero,
    amortizacaoDividaEmpenhado: Esquema.numero,
    amortizacaoDividaLiquidado: Esquema.numero,
    amortizacaoDividaPago: Esquema.numero,
    reservaContingenciaDotacaoAtualizada: Esquema.numero,
    reservaContingenciaEmpenhado: Esquema.numero,
    reservaContingenciaLiquidado: Esquema.numero,
    reservaContingenciaPago: Esquema.numero,
    despesasCorrentesDotacaoAtualizada: Esquema.numero,
    despesasCorrentesEmpenhado: Esquema.numero,
    despesasCorrentesLiquidado: Esquema.numero,
    despesasCorrentesPago: Esquema.numero,
    despesasPrimariasCorrentesDotacaoAtualizada: Esquema.numero,
    despesasPrimariasCorrentesEmpenhado: Esquema.numero,
    despesasPrimariasCorrentesLiquidado: Esquema.numero,
    despesasPrimariasCorrentesPago: Esquema.numero,
    inversoesFinanceirasDotacaoAtualizada: Esquema.numero,
    inversoesFinanceirasEmpenhado: Esquema.numero,
    inversoesFinanceirasLiquidado: Esquema.numero,
    inversoesFinanceirasPago: Esquema.numero,
    despesasCapitalDotacaoAtualizada: Esquema.numero,
    despesasCapitalEmpenhado: Esquema.numero,
    despesasCapitalLiquidado: Esquema.numero,
    despesasCapitalPago: Esquema.numero,
    despesasPrimariasCapitalDotacaoAtualizada: Esquema.numero,
    despesasPrimariasCapitalEmpenhado: Esquema.numero,
    despesasPrimariasCapitalLiquidado: Esquema.numero,
    despesasPrimariasCapitalPago: Esquema.numero,
    despesasPrimariasTotalDotacaoAtualizada: Esquema.numero,
    despesasPrimariasTotalEmpenhado: Esquema.numero,
    despesasPrimariasTotalLiquidado: Esquema.numero,
    despesasPrimariasTotalPago: Esquema.numero,
    pessoalEncargosRestosProcessadosPagos: Esquema.numero,
    pessoalEncargosRestosNaoProcessadosLiquidados: Esquema.numero,
    pessoalEncargosRestosNaoProcessadosPagos: Esquema.numero,
    jurosEncargosDividaRestosProcessadosPagos: Esquema.numero,
    jurosEncargosDividaRestosNaoProcessadosLiquidados: Esquema.numero,
    jurosEncargosDividaRestosNaoProcessadosPagos: Esquema.numero,
    outrasDespesasCorrentesRestosProcessadosPagos: Esquema.numero,
    outrasDespesasCorrentesRestosNaoProcessadosLiquidados: Esquema.numero,
    outrasDespesasCorrentesRestosNaoProcessadosPagos: Esquema.numero,
    investimentosRestosProcessadosPagos: Esquema.numero,
    investimentosRestosNaoProcessadosLiquidados: Esquema.numero,
    investimentosRestosNaoProcessadosPagos: Esquema.numero,
    concessaoEmpestimosFinanciamentosRestosProcessadosPagos: Esquema.numero,
    concessaoEmpestimosFinanciamentosRestosNaoProcessadosLiquidados: Esquema.numero,
    concessaoEmpestimosFinanciamentosRestosNaoProcessadosPagos: Esquema.numero,
    aquisicaoTituloCapitalRestosProcessadosPagos: Esquema.numero,
    aquisicaoTituloCapitalRestosNaoProcessadosLiquidados: Esquema.numero,
    aquisicaoTituloCapitalRestosNaoProcessadosPagos: Esquema.numero,
    aquisicaoTituloCreditoRestosProcessadosPagos: Esquema.numero,
    aquisicaoTituloCreditoRestosNaoProcessadosLiquidados: Esquema.numero,
    aquisicaoTituloCreditoRestosNaoProcessadosPagos: Esquema.numero,
    demaisInversoesFinanceirasRestosProcessadosPagos: Esquema.numero,
    demaisInversoesFinanceirasRestosNaoProcessadosLiquidados: Esquema.numero,
    demaisInversoesFinanceirasRestosNaoProcessadosPagos: Esquema.numero,
    amortizacaoDividaRestosProcessadosPagos: Esquema.numero,
    amortizacaoDividaRestosNaoProcessadosLiquidados: Esquema.numero,
    amortizacaoDividaRestosNaoProcessadosPagos: Esquema.numero,
    reservaContingenciaRestosProcessadosPagos: Esquema.numero,
    reservaContingenciaRestosNaoProcessadosLiquidados: Esquema.numero,
    reservaContingenciaRestosNaoProcessadosPagos: Esquema.numero,
    despesasCorrentesRestosProcessadosPagos: Esquema.numero,
    despesasCorrentesRestoNaoProcessadosLiquidados: Esquema.numero,
    despesasCorrentesRestoNaoProcessadosPagos: Esquema.numero,
    despesasPrimariasCorrentesRestosProcessadosPagos: Esquema.numero,
    despesasPrimariasCorrentesRestosNaoProcessadosLiquidados: Esquema.numero,
    despesasPrimariasCorrentesRestosNaoProcessadosPagos: Esquema.numero,
    inversoesFinanceirasRestosProcessadosPagos: Esquema.numero,
    inversoesFinanceirasRestosNaoProcessadosLiquidados: Esquema.numero,
    inversoesFinanceirasRestosNaoProcessadosPagos: Esquema.numero,
    despesasCapitalRestosProcessadosPagos: Esquema.numero,
    despesasCapitalRestosNaoProcessadosLiquidados: Esquema.numero,
    despesasCapitalRestosNaoProcessadosPagos: Esquema.numero,
    despesasPrimariasCapitalRestosProcessadosPagos: Esquema.numero,
    despesasPrimariasCapitalRestosNaoProcessadosLiquidados: Esquema.numero,
    despesasPrimariasCapitalRestosNaoProcessadosPagos: Esquema.numero,
    despesasPrimariasTotalRestosProcessadosPagos: Esquema.numero,
    despesasPrimariasTotalRestosNaoProcessadosLiquidados: Esquema.numero,
    despesasPrimariasTotalRestosNaoProcessadosPagos: Esquema.numero,
    jurosEncargosAtivos: Esquema.numero,
    jurosEncargosPassivos: Esquema.numero,
    disponibilidadeCaixaBruta: Esquema.numero,
    demaisHavaresFinanceiros: Esquema.numero,
    depositosRestituivesValoresVinculados: Esquema.numero,
    restosPagarProcessadosXXX: Esquema.numero,
    totalResultadoPrimario: Esquema.numero,
    totalResultadoNominal: Esquema.numero,
    disponibilidadeCaixa: Esquema.numero,
    deducoesXXIX: Esquema.numero,
    receitaAlienacaoInvestimentosPermanentes: Esquema.numero,
    recursosArrecadadosExerciciosAnterioresRPPS: Esquema.numero,
    reservaOrcamentariaRPPS: Esquema.numero,
    superavitFinanceiroAberturaCreditoAndicionais: Esquema.numero,
    dividaConsolidadaExercicioAnterior: Esquema.numero,
    deducoesXXIXExercicioAnterior: Esquema.numero,
    disponibilidadeCaixaExercicioAnterior: Esquema.numero,
    disponibilidadeCaixaBrutaExercicioAnterior: Esquema.numero,
    restosPagarProcessadosXXXExercicioAnterior: Esquema.numero,
    demaisHavaresFinanceirosExercicioAnterior: Esquema.numero,
    depositosRestituivesValoresVinculadosAnteriores: Esquema.numero,
    dividaConsolidadaLiquidadaExercicioAnterior: Esquema.numero,
    resultadoNominalExercicioAnterior: Esquema.numero,
    dividaConsolidadaExercicio: Esquema.numero,
    variacaoCambial: Esquema.numero,
    dividaConsolidadaLiquidadaExercicio: Esquema.numero,
    variacaoSaldoRPP: Esquema.numero,
    resultadoNominalExercicio: Esquema.numero,
    saldoExerciciosAnteriores: Esquema.numero,
    outrosAjustesXXXV: Esquema.numero,
    resultadoNominalAjustado: Esquema.numero,
    resultadoPrimarioXXXVII: Esquema.numero,
    listaDadosAnexo6: Esquema.numero,
    exercicioAnt: Esquema.caracter,
    listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                       cpf: Esquema.caracter,
                                       funcao: Esquema.caracter,
                                       complemento: Esquema.caracter ]),
    transfConstLegaisDotacaoAtualizada: Esquema.numero,
    transfConstLegaisEmpenhado: Esquema.numero,
    transfConstLegaisLiquidado: Esquema.numero,
    transfConstLegaisPago: Esquema.numero,
    transfConstLegaisRestosProcessadosPagos: Esquema.numero,
    transfConstLegaisRestosNaoProcessadosLiquidados: Esquema.numero,
    transfConstLegaisRestosNaoProcessadosPagos: Esquema.numero,
    demaisDespCorrenteDotacaoAtualizada: Esquema.numero,
    demaisDespCorrenteEmpenhado: Esquema.numero,
    demaisDespCorrenteLiquidado: Esquema.numero,
    demaisDespCorrentePago: Esquema.numero,
    demaisDespCorrentesRestosProcessadosPagos: Esquema.numero,
    demaisDespCorrentesRestosNaoProcessadosLiquidados: Esquema.numero,
    demaisDespCorrentesRestosNaoProcessadosPagos: Esquema.numero,
    resultadoPrimarioLDO: Esquema.numero,
    resultadoNominalLDO: Esquema.numero,
    receitasPrimariasCorrentesRPPSRealizado: Esquema.numero,
    receitasPrimariasCorrentesRPPSAtualizado: Esquema.numero,
    receitasNaoPrimariasCorrentesRPPSRealizado: Esquema.numero,
    receitasNaoPrimariasCorrentesRPPSAtualizado: Esquema.numero,
    receitasPrimariasCapitalRPPSRealizado: Esquema.numero,
    receitasPrimariasCapitalRPPSAtualizado: Esquema.numero,
    receitasNaoPrimariasCapitalRPPSRealizado: Esquema.numero,
    receitasNaoPrimariasCapitalRPPSAtualizado: Esquema.numero,
    receitaPrimariaTotalExcetoRPPSAtualizado: Esquema.numero,
    receitaPrimariaTotalExcetoRPPSRealizado: Esquema.numero,
    despesasPrimariasCorrentesRPPSDotacaoAtualizada: Esquema.numero,
    despesasPrimariasCorrentesRPPSEmpenhado: Esquema.numero,
    despesasPrimariasCorrentesRPPSLiquidado: Esquema.numero,
    despesasPrimariasCorrentesRPPSPago: Esquema.numero,
    despesasNaoPrimariasCorrentesRPPSDotacaoAtualizada: Esquema.numero,
    despesasNaoPrimariasCorrentesRPPSEmpenhado: Esquema.numero,
    despesasNaoPrimariasCorrentesRPPSLiquidado: Esquema.numero,
    despesasNaoPrimariasCorrentesRPPSPago: Esquema.numero,
    despesasPrimariasCapitalRPPSDotacaoAtualizada: Esquema.numero,
    despesasPrimariasCapitalRPPSEmpenhado: Esquema.numero,
    despesasPrimariasCapitalRPPSLiquidado: Esquema.numero,
    despesasPrimariasCapitalRPPSPago: Esquema.numero,
    despesasNaoPrimariasCapitalRPPSDotacaoAtualizada: Esquema.numero,
    despesasNaoPrimariasCapitalRPPSEmpenhado: Esquema.numero,
    despesasNaoPrimariasCapitalRPPSLiquidado: Esquema.numero,
    despesasNaoPrimariasCapitalRPPSPago: Esquema.numero,
    despesasPrimariasTotalDotacaoAtualizadaExcetoRPPS: Esquema.numero,
    despesasPrimariasTotalEmpenhadoExcetoRPPS: Esquema.numero,
    despesasPrimariasTotalLiquidadoExcetoRPPS: Esquema.numero,
    despesasPrimariasTotalPagoExcetoRPPS: Esquema.numero,
    despesasPrimariasCorrentesRPPS_RPPagos: Esquema.numero,
    despesasPrimariasCorrentesRPPS_RNPLiquidados: Esquema.numero,
    despesasPrimariasCorrentesRPPS_RNPPagos: Esquema.numero,
    despesasNaoPrimariasCorrentesRPPS_RPPagos: Esquema.numero,
    despesasNaoPrimariasCorrentesRPPS_RNPLiquidados: Esquema.numero,
    despesasNaoPrimariasCorrentesRPPS_RNPPagos: Esquema.numero,
    despesasPrimariasCapitalRPPS_RPPagos: Esquema.numero,
    despesasPrimariasCapitalRPPS_RNPLiquidados: Esquema.numero,
    despesasPrimariasCapitalRPPS_RNPPagos: Esquema.numero,
    despesasNaoPrimariasCapitalRPPS_RPPagos: Esquema.numero,
    despesasNaoPrimariasCapitalRPPS_RNPLiquidados: Esquema.numero,
    despesasNaoPrimariasCapitalRPPS_RNPPagos: Esquema.numero,
    despesasPrimariasTotalRPPagosExcetoRPPS: Esquema.numero,
    despesasPrimariasTotalRNPLiquidadosExcetoRPPS: Esquema.numero,
    despesasPrimariasTotalRNPPagosExcetoRPPS: Esquema.numero,
    totalResultadoPrimarioSemRPPS: Esquema.numero,
    uf: Esquema.caracter
];

fonte = Dados.dinamico.v2.novo(esquema);

/*
FIM DO ESQUEMA 
*/

  fonte.inserirLinha([
    nomeEntidade: nomeEntidade,
    periodoEmissao: periodoEmissao,
    totalReceitasCorrentesRealizado: totalReceitasCorrentesRealizado,
    IPTURealizado: IPTURealizado,
    ISSRealizado: ISSRealizado,
    ITBIRealizado: ITBIRealizado,
    IRRFRealizado: IRRFRealizado,
    outrosimpostosTaxasRealizado: outrosimpostosTaxasRealizado,
    impostosTaxasRealizado: impostosTaxasRealizado,
    contribuicoesRealizado: contribuicoesRealizado,
    aplicacoesFinanceirasRealizado: aplicacoesFinanceirasRealizado,
    outrasReceitasPatrimoniaisRealizado: outrasReceitasPatrimoniaisRealizado,
    receitaPatromonialRealizado: receitaPatromonialRealizado,
    cotaParteFPMRealizado: cotaParteFPMRealizado,
    cotaParteITRRealizado: cotaParteITRRealizado,
    cotaParteIPVARealizado: cotaParteIPVARealizado,
    cotaParteICMSRealizado: cotaParteICMSRealizado,
    cotaParteIPIRealizado: cotaParteIPIRealizado,
    desoneracaoICMSRealizado: desoneracaoICMSRealizado,
    transferenciaFUNDEBRealizado: transferenciaFUNDEBRealizado,
    outrasTransferenciasCorrentesRealizado: outrasTransferenciasCorrentesRealizado,
    transferenciasCorrentesRealizado: transferenciasCorrentesRealizado,
    outrasReceitasFinanceirasRealizado: outrasReceitasFinanceirasRealizado,
    receitasCorrentesRestantesRealizado: receitasCorrentesRestantesRealizado,
    demaisReceitasCorrentesRealizado: demaisReceitasCorrentesRealizado,
    receitasPrimariasCorrentesRealizado: receitasPrimariasCorrentesRealizado,
    totalReceitasCorrentesAtualizado: totalReceitasCorrentesAtualizado,
    IPTUAtualizado: IPTUAtualizado,
    ISSAtualizado: ISSAtualizado,
    ITBIAtualizado: ITBIAtualizado,
    IRRFAtualizado: IRRFAtualizado,
    outrosimpostosTaxasAtualizado: outrosimpostosTaxasAtualizado,
    impostosTaxasAtualizado: impostosTaxasAtualizado,
    contribuicoesAtualizado: contribuicoesAtualizado,
    aplicacoesFinanceirasAtualizado: aplicacoesFinanceirasAtualizado,
    outrasReceitasPatrimoniaisAtualizado: outrasReceitasPatrimoniaisAtualizado,
    receitaPatromonialAtualizado: receitaPatromonialAtualizado,
    cotaParteFPMAtualizado: cotaParteFPMAtualizado,
    cotaParteITRAtualizado: cotaParteITRAtualizado,
    cotaParteIPVAAtualizado: cotaParteIPVAAtualizado,
    cotaParteICMSAtualizado: cotaParteICMSAtualizado,
    cotaParteIPIAtualizado: cotaParteIPIAtualizado,
    desoneracaoICMSAtualizado: desoneracaoICMSAtualizado,
    transferenciaFUNDEBAtualizado: transferenciaFUNDEBAtualizado,
    outrasTransferenciasCorrentesAtualizado: outrasTransferenciasCorrentesAtualizado,
    transferenciasCorrentesAtualizado: transferenciasCorrentesAtualizado,
    outrasReceitasFinanceirasAtualizado	: outrasReceitasFinanceirasAtualizado,
    receitasCorrentesRestantesAtualizado: receitasCorrentesRestantesAtualizado,
    demaisReceitasCorrentesAtualizado: demaisReceitasCorrentesAtualizado,
    receitasPrimariasCorrentesAtualizado: receitasPrimariasCorrentesAtualizado,
    operacoesCreditoAtualizado: operacoesCreditoAtualizado,
    amortizacaoEmprestimosAtualizado: amortizacaoEmprestimosAtualizado,
    receitasAlienacaoInvestimentosTemporariosAtualizado: receitasAlienacaoInvestimentosTemporariosAtualizado,
    receitasAlienacaoInvestimentosPermanentesAtualizado: receitasAlienacaoInvestimentosPermanentesAtualizado,
    outrasAlienacoesBensAtualizado: outrasAlienacoesBensAtualizado,
    conveniosTransferenciasCapitalAtualizado: conveniosTransferenciasCapitalAtualizado,
    outrasTransferenciasCapitalAtualizado: outrasTransferenciasCapitalAtualizado,
    outrasReceitasCapitalNaoPrimariasAtualizado: outrasReceitasCapitalNaoPrimariasAtualizado,
    outrasReceitasCapitalPrimariasAtualizado: outrasReceitasCapitalPrimariasAtualizado,
    operacoesCreditoRealizado: operacoesCreditoRealizado,
    amortizacaoEmprestimosRealizado: amortizacaoEmprestimosRealizado,
    receitasAlienacaoInvestimentosTemporariosRealizado: receitasAlienacaoInvestimentosTemporariosRealizado,
    receitasAlienacaoInvestimentosPermanentesRealizado: receitasAlienacaoInvestimentosPermanentesRealizado,
    outrasAlienacoesBensRealizado: outrasAlienacoesBensRealizado,
    conveniosTransferenciasCapitalRealizado: conveniosTransferenciasCapitalRealizado,
    outrasTransferenciasCapitalRealizado: outrasTransferenciasCapitalRealizado,
    outrasReceitasCapitalNaoPrimariasRealizado: outrasReceitasCapitalNaoPrimariasRealizado,
    outrasReceitasCapitalPrimariasRealizado: outrasReceitasCapitalPrimariasRealizado,
    alienacaoBensRealizado: alienacaoBensRealizado,
    transferenciaCapitalRealizado: transferenciaCapitalRealizado,
    outrasReceitasCapitalRealizado: outrasReceitasCapitalRealizado,
    receitasCapitalRealizado: receitasCapitalRealizado,
    receitasPrimariasCapitalRealizado: receitasPrimariasCapitalRealizado,
    receitaPrimariaTotalRealizado: receitaPrimariaTotalRealizado,
    alienacaoBensAtualizado: alienacaoBensAtualizado,
    transferenciaCapitalAtualizado: transferenciaCapitalAtualizado,
    outrasReceitasCapitalAtualizado: outrasReceitasCapitalAtualizado,
    receitasCapitalAtualizado: receitasCapitalAtualizado,
    receitasPrimariasCapitalAtualizado: receitasPrimariasCapitalAtualizado,
    receitaPrimariaTotalAtualizado: receitaPrimariaTotalAtualizado,
    pessoalEncargosDotacaoAtualizada: pessoalEncargosDotacaoAtualizada,
    pessoalEncargosEmpenhado: pessoalEncargosEmpenhado,
    pessoalEncargosLiquidado: pessoalEncargosLiquidado,
    pessoalEncargosPago: pessoalEncargosPago,
    jurosEncargosDividaDotacaoAtualizada: jurosEncargosDividaDotacaoAtualizada,
    jurosEncargosDividaEmpenhado: jurosEncargosDividaEmpenhado,
    jurosEncargosDividaLiquidado: jurosEncargosDividaLiquidado,
    jurosEncargosDividaPago: jurosEncargosDividaPago,
    outrasDespesasCorrentesDotacaoAtualizada: outrasDespesasCorrentesDotacaoAtualizada,
    outrasDespesasCorrentesEmpenhado: outrasDespesasCorrentesEmpenhado,
    outrasDespesasCorrentesLiquidado: outrasDespesasCorrentesLiquidado,
    outrasDespesasCorrentesPago: outrasDespesasCorrentesPago,
    investimentosDotacaoAtualizada: investimentosDotacaoAtualizada,
    investimentosEmpenhado: investimentosEmpenhado,
    investimentosLiquidado: investimentosLiquidado,
    investimentosPago: investimentosPago,
    concessaoEmpestimosFinanciamentosDotacaoAtualizada: concessaoEmpestimosFinanciamentosDotacaoAtualizada,
    concessaoEmpestimosFinanciamentosEmpenhado: concessaoEmpestimosFinanciamentosEmpenhado,
    concessaoEmpestimosFinanciamentosLiquidado: concessaoEmpestimosFinanciamentosLiquidado,
    concessaoEmpestimosFinanciamentosPago: concessaoEmpestimosFinanciamentosPago,
    aquisicaoTituloCapitalDotacaoAtualizada: aquisicaoTituloCapitalDotacaoAtualizada,
    aquisicaoTituloCapitalEmpenhado: aquisicaoTituloCapitalEmpenhado,
    aquisicaoTituloCapitalLiquidado: aquisicaoTituloCapitalLiquidado,
    aquisicaoTituloCapitalPago: aquisicaoTituloCapitalPago,
    aquisicaoTituloCreditoDotacaoAtualizada: aquisicaoTituloCreditoDotacaoAtualizada,
    aquisicaoTituloCreditoEmpenhado: aquisicaoTituloCreditoEmpenhado,
    aquisicaoTituloCreditoLiquidado: aquisicaoTituloCreditoLiquidado,
    aquisicaoTituloCreditoPago: aquisicaoTituloCreditoPago,
    demaisInversoesFinanceirasDotacaoAtualizada: demaisInversoesFinanceirasDotacaoAtualizada,
    demaisInversoesFinanceirasEmpenhado: demaisInversoesFinanceirasEmpenhado,
    demaisInversoesFinanceirasLiquidado: demaisInversoesFinanceirasLiquidado,
    demaisInversoesFinanceirasPago: demaisInversoesFinanceirasPago,
    amortizacaoDividaDotacaoAtualizada: amortizacaoDividaDotacaoAtualizada,
    amortizacaoDividaEmpenhado: amortizacaoDividaEmpenhado,
    amortizacaoDividaLiquidado: amortizacaoDividaLiquidado,
    amortizacaoDividaPago: amortizacaoDividaPago,
    reservaContingenciaDotacaoAtualizada: reservaContingenciaDotacaoAtualizada,
    reservaContingenciaEmpenhado: reservaContingenciaEmpenhado,
    reservaContingenciaLiquidado: reservaContingenciaLiquidado,
    reservaContingenciaPago: reservaContingenciaPago,
    despesasCorrentesDotacaoAtualizada: despesasCorrentesDotacaoAtualizada,
    despesasCorrentesEmpenhado: despesasCorrentesEmpenhado,
    despesasCorrentesLiquidado: despesasCorrentesLiquidado,
    despesasCorrentesPago: despesasCorrentesPago,
    despesasPrimariasCorrentesDotacaoAtualizada: despesasPrimariasCorrentesDotacaoAtualizada,
    despesasPrimariasCorrentesEmpenhado: despesasPrimariasCorrentesEmpenhado,
    despesasPrimariasCorrentesLiquidado: despesasPrimariasCorrentesLiquidado,
    despesasPrimariasCorrentesPago: despesasPrimariasCorrentesPago,
    inversoesFinanceirasDotacaoAtualizada: inversoesFinanceirasDotacaoAtualizada,
    inversoesFinanceirasEmpenhado: inversoesFinanceirasEmpenhado,
    inversoesFinanceirasLiquidado: inversoesFinanceirasLiquidado,
    inversoesFinanceirasPago: inversoesFinanceirasPago,
    despesasCapitalDotacaoAtualizada: despesasCapitalDotacaoAtualizada,
    despesasCapitalEmpenhado: despesasCapitalEmpenhado,
    despesasCapitalLiquidado: despesasCapitalLiquidado,
    despesasCapitalPago: despesasCapitalPago,
    despesasPrimariasCapitalDotacaoAtualizada: despesasPrimariasCapitalDotacaoAtualizada,
    despesasPrimariasCapitalEmpenhado: despesasPrimariasCapitalEmpenhado,
    despesasPrimariasCapitalLiquidado: despesasPrimariasCapitalLiquidado,
    despesasPrimariasCapitalPago: despesasPrimariasCapitalPago,
    despesasPrimariasTotalDotacaoAtualizada: despesasPrimariasTotalDotacaoAtualizada,
    despesasPrimariasTotalEmpenhado: despesasPrimariasTotalEmpenhado,
    despesasPrimariasTotalLiquidado: despesasPrimariasTotalLiquidado,
    despesasPrimariasTotalPago: despesasPrimariasTotalPago,
    pessoalEncargosRestosProcessadosPagos: pessoalEncargosRestosProcessadosPagos,
    pessoalEncargosRestosNaoProcessadosLiquidados: pessoalEncargosRestosNaoProcessadosLiquidados,
    pessoalEncargosRestosNaoProcessadosPagos: pessoalEncargosRestosNaoProcessadosPagos,
    jurosEncargosDividaRestosProcessadosPagos: jurosEncargosDividaRestosProcessadosPagos,
    jurosEncargosDividaRestosNaoProcessadosLiquidados: jurosEncargosDividaRestosNaoProcessadosLiquidados,
    jurosEncargosDividaRestosNaoProcessadosPagos: jurosEncargosDividaRestosNaoProcessadosPagos,
    outrasDespesasCorrentesRestosProcessadosPagos: outrasDespesasCorrentesRestosProcessadosPagos,
    outrasDespesasCorrentesRestosNaoProcessadosLiquidados: outrasDespesasCorrentesRestosNaoProcessadosLiquidados,
    outrasDespesasCorrentesRestosNaoProcessadosPagos: outrasDespesasCorrentesRestosNaoProcessadosPagos,
    investimentosRestosProcessadosPagos: investimentosRestosProcessadosPagos,
    investimentosRestosNaoProcessadosLiquidados: investimentosRestosNaoProcessadosLiquidados,
    investimentosRestosNaoProcessadosPagos: investimentosRestosNaoProcessadosPagos,
    concessaoEmpestimosFinanciamentosRestosProcessadosPagos: concessaoEmpestimosFinanciamentosRestosProcessadosPagos,
    concessaoEmpestimosFinanciamentosRestosNaoProcessadosLiquidados: concessaoEmpestimosFinanciamentosRestosNaoProcessadosLiquidados,
    concessaoEmpestimosFinanciamentosRestosNaoProcessadosPagos: concessaoEmpestimosFinanciamentosRestosNaoProcessadosPagos,
    aquisicaoTituloCapitalRestosProcessadosPagos: aquisicaoTituloCapitalRestosProcessadosPagos,
    aquisicaoTituloCapitalRestosNaoProcessadosLiquidados: aquisicaoTituloCapitalRestosNaoProcessadosLiquidados,
    aquisicaoTituloCapitalRestosNaoProcessadosPagos: aquisicaoTituloCapitalRestosNaoProcessadosPagos,
    aquisicaoTituloCreditoRestosProcessadosPagos: aquisicaoTituloCreditoRestosProcessadosPagos,
    aquisicaoTituloCreditoRestosNaoProcessadosLiquidados: aquisicaoTituloCreditoRestosNaoProcessadosLiquidados,
    aquisicaoTituloCreditoRestosNaoProcessadosPagos: aquisicaoTituloCreditoRestosNaoProcessadosPagos,
    demaisInversoesFinanceirasRestosProcessadosPagos: demaisInversoesFinanceirasRestosProcessadosPagos,
    demaisInversoesFinanceirasRestosNaoProcessadosLiquidados: demaisInversoesFinanceirasRestosNaoProcessadosLiquidados,
    demaisInversoesFinanceirasRestosNaoProcessadosPagos: demaisInversoesFinanceirasRestosNaoProcessadosPagos,
    amortizacaoDividaRestosProcessadosPagos: amortizacaoDividaRestosProcessadosPagos,
    amortizacaoDividaRestosNaoProcessadosLiquidados: amortizacaoDividaRestosNaoProcessadosLiquidados,
    amortizacaoDividaRestosNaoProcessadosPagos: amortizacaoDividaRestosNaoProcessadosPagos,
    reservaContingenciaRestosProcessadosPagos: reservaContingenciaRestosProcessadosPagos,
    reservaContingenciaRestosNaoProcessadosLiquidados: reservaContingenciaRestosNaoProcessadosLiquidados,
    reservaContingenciaRestosNaoProcessadosPagos: reservaContingenciaRestosNaoProcessadosPagos,
    despesasCorrentesRestosProcessadosPagos: despesasCorrentesRestosProcessadosPagos,
    despesasCorrentesRestoNaoProcessadosLiquidados: despesasCorrentesRestoNaoProcessadosLiquidados,
    despesasCorrentesRestoNaoProcessadosPagos: despesasCorrentesRestoNaoProcessadosPagos,
    despesasPrimariasCorrentesRestosProcessadosPagos: despesasPrimariasCorrentesRestosProcessadosPagos,
    despesasPrimariasCorrentesRestosNaoProcessadosLiquidados: despesasPrimariasCorrentesRestosNaoProcessadosLiquidados,
    despesasPrimariasCorrentesRestosNaoProcessadosPagos: despesasPrimariasCorrentesRestosNaoProcessadosPagos,
    inversoesFinanceirasRestosProcessadosPagos: inversoesFinanceirasRestosProcessadosPagos,
    inversoesFinanceirasRestosNaoProcessadosLiquidados: inversoesFinanceirasRestosNaoProcessadosLiquidados,
    inversoesFinanceirasRestosNaoProcessadosPagos: inversoesFinanceirasRestosNaoProcessadosPagos,
    despesasCapitalRestosProcessadosPagos: despesasCapitalRestosProcessadosPagos,
    despesasCapitalRestosNaoProcessadosLiquidados: despesasCapitalRestosNaoProcessadosLiquidados,
    despesasCapitalRestosNaoProcessadosPagos: despesasCapitalRestosNaoProcessadosPagos,
    despesasPrimariasCapitalRestosProcessadosPagos: despesasPrimariasCapitalRestosProcessadosPagos,
    despesasPrimariasCapitalRestosNaoProcessadosLiquidados: despesasPrimariasCapitalRestosNaoProcessadosLiquidados,
    despesasPrimariasCapitalRestosNaoProcessadosPagos: despesasPrimariasCapitalRestosNaoProcessadosPagos,
    despesasPrimariasTotalRestosProcessadosPagos: despesasPrimariasTotalRestosProcessadosPagos,
    despesasPrimariasTotalRestosNaoProcessadosLiquidados: despesasPrimariasTotalRestosNaoProcessadosLiquidados,
    despesasPrimariasTotalRestosNaoProcessadosPagos: despesasPrimariasTotalRestosNaoProcessadosPagos,
    jurosEncargosAtivos: jurosEncargosAtivos,
    jurosEncargosPassivos: jurosEncargosPassivos,
    disponibilidadeCaixaBruta: disponibilidadeCaixaBruta,
    demaisHavaresFinanceiros: demaisHavaresFinanceiros,
    depositosRestituivesValoresVinculados: depositosRestituivesValoresVinculados,
    restosPagarProcessadosXXX: restosPagarProcessadosXXX,
    totalResultadoPrimario: totalResultadoPrimario,
    totalResultadoNominal: totalResultadoNominal,
    disponibilidadeCaixa: disponibilidadeCaixa,
    deducoesXXIX: deducoesXXIX,
    receitaAlienacaoInvestimentosPermanentes: receitaAlienacaoInvestimentosPermanentes,
    recursosArrecadadosExerciciosAnterioresRPPS: recursosArrecadadosExerciciosAnterioresRPPS,
    reservaOrcamentariaRPPS: reservaOrcamentariaRPPS,
    superavitFinanceiroAberturaCreditoAndicionais: superavitFinanceiroAberturaCreditoAndicionais,
    dividaConsolidadaExercicioAnterior: dividaConsolidadaExercicioAnterior,
    deducoesXXIXExercicioAnterior: deducoesXXIXExercicioAnterior,
    disponibilidadeCaixaExercicioAnterior: disponibilidadeCaixaExercicioAnterior,
    disponibilidadeCaixaBrutaExercicioAnterior: disponibilidadeCaixaBrutaExercicioAnterior,
    restosPagarProcessadosXXXExercicioAnterior: restosPagarProcessadosXXXExercicioAnterior,
    demaisHavaresFinanceirosExercicioAnterior: demaisHavaresFinanceirosExercicioAnterior,
    depositosRestituivesValoresVinculadosAnteriores: depositosRestituivesValoresVinculadosAnteriores,
    dividaConsolidadaLiquidadaExercicioAnterior: dividaConsolidadaLiquidadaExercicioAnterior,
    resultadoNominalExercicioAnterior: resultadoNominalExercicioAnterior,
    dividaConsolidadaExercicio: dividaConsolidadaExercicio,
    variacaoCambial: variacaoCambial,
    dividaConsolidadaLiquidadaExercicio: dividaConsolidadaLiquidadaExercicio,
    variacaoSaldoRPP: variacaoSaldoRPP,
    resultadoNominalExercicio: resultadoNominalExercicio,
    saldoExerciciosAnteriores: saldoExerciciosAnteriores,
    outrosAjustesXXXV: outrosAjustesXXXV,
    resultadoNominalAjustado: resultadoNominalAjustado,
    resultadoPrimarioXXXVII: resultadoPrimarioXXXVII,
    listaDadosAnexo6: listaDadosAnexo6,
    exercicioAnt: (""+exercicioAnt),
    listaAssinaturas: listaAssinaturas,
    transfConstLegaisDotacaoAtualizada: transfConstLegaisDotacaoAtualizada,
    transfConstLegaisEmpenhado: transfConstLegaisEmpenhado,
    transfConstLegaisLiquidado: transfConstLegaisLiquidado,
    transfConstLegaisPago: transfConstLegaisPago,
    transfConstLegaisRestosProcessadosPagos: transfConstLegaisRestosProcessadosPagos,
    transfConstLegaisRestosNaoProcessadosLiquidados: transfConstLegaisRestosNaoProcessadosLiquidados,
    transfConstLegaisRestosNaoProcessadosPagos: transfConstLegaisRestosNaoProcessadosPagos,
    demaisDespCorrenteDotacaoAtualizada: demaisDespCorrenteDotacaoAtualizada,
    demaisDespCorrenteEmpenhado: demaisDespCorrenteEmpenhado,
    demaisDespCorrenteLiquidado: demaisDespCorrenteLiquidado,
    demaisDespCorrentePago: demaisDespCorrentePago,
    demaisDespCorrentesRestosProcessadosPagos: demaisDespCorrentesRestosProcessadosPagos,
    demaisDespCorrentesRestosNaoProcessadosLiquidados: demaisDespCorrentesRestosNaoProcessadosLiquidados,
    demaisDespCorrentesRestosNaoProcessadosPagos: demaisDespCorrentesRestosNaoProcessadosPagos,
    resultadoPrimarioLDO: resultadoPrimarioLDO,
    resultadoNominalLDO: resultadoNominalLDO,
    receitasPrimariasCorrentesRPPSRealizado: receitasPrimariasCorrentesRPPSRealizado,
    receitasPrimariasCorrentesRPPSAtualizado: receitasPrimariasCorrentesRPPSAtualizado,
    receitasNaoPrimariasCorrentesRPPSRealizado: receitasNaoPrimariasCorrentesRPPSRealizado,
    receitasNaoPrimariasCorrentesRPPSAtualizado: receitasNaoPrimariasCorrentesRPPSAtualizado,
    receitasPrimariasCapitalRPPSRealizado: receitasPrimariasCapitalRPPSRealizado,
    receitasPrimariasCapitalRPPSAtualizado: receitasPrimariasCapitalRPPSAtualizado,
    receitasNaoPrimariasCapitalRPPSRealizado: receitasNaoPrimariasCapitalRPPSRealizado,
    receitasNaoPrimariasCapitalRPPSAtualizado: receitasNaoPrimariasCapitalRPPSRealizado,
    receitaPrimariaTotalExcetoRPPSAtualizado: receitaPrimariaTotalExcetoRPPSAtualizado,
    receitaPrimariaTotalExcetoRPPSRealizado: receitaPrimariaTotalExcetoRPPSRealizado,
    despesasPrimariasCorrentesRPPSDotacaoAtualizada: despesasPrimariasCorrentesRPPSDotacaoAtualizada,
    despesasPrimariasCorrentesRPPSEmpenhado: despesasPrimariasCorrentesRPPSEmpenhado,
    despesasPrimariasCorrentesRPPSLiquidado: despesasPrimariasCorrentesRPPSLiquidado,
    despesasPrimariasCorrentesRPPSPago: despesasPrimariasCorrentesRPPSPago,
    despesasNaoPrimariasCorrentesRPPSDotacaoAtualizada: despesasNaoPrimariasCorrentesRPPSDotacaoAtualizada,
    despesasNaoPrimariasCorrentesRPPSEmpenhado: despesasNaoPrimariasCorrentesRPPSEmpenhado,
    despesasNaoPrimariasCorrentesRPPSLiquidado: despesasNaoPrimariasCorrentesRPPSLiquidado,
    despesasNaoPrimariasCorrentesRPPSPago: despesasNaoPrimariasCorrentesRPPSPago,
    despesasPrimariasCapitalRPPSDotacaoAtualizada: despesasPrimariasCapitalRPPSDotacaoAtualizada,
    despesasPrimariasCapitalRPPSEmpenhado: despesasPrimariasCapitalRPPSEmpenhado,
    despesasPrimariasCapitalRPPSLiquidado: despesasPrimariasCapitalRPPSLiquidado,
    despesasPrimariasCapitalRPPSPago: despesasPrimariasCapitalRPPSPago,
    despesasNaoPrimariasCapitalRPPSDotacaoAtualizada: despesasNaoPrimariasCapitalRPPSDotacaoAtualizada,
    despesasNaoPrimariasCapitalRPPSEmpenhado: despesasNaoPrimariasCapitalRPPSEmpenhado,
    despesasNaoPrimariasCapitalRPPSLiquidado: despesasNaoPrimariasCapitalRPPSLiquidado,
    despesasNaoPrimariasCapitalRPPSPago: despesasNaoPrimariasCapitalRPPSPago,
    despesasPrimariasTotalDotacaoAtualizadaExcetoRPPS: despesasPrimariasTotalDotacaoAtualizadaExcetoRPPS,
    despesasPrimariasTotalEmpenhadoExcetoRPPS: despesasPrimariasTotalEmpenhadoExcetoRPPS,
    despesasPrimariasTotalLiquidadoExcetoRPPS: despesasPrimariasTotalLiquidadoExcetoRPPS,
    despesasPrimariasTotalPagoExcetoRPPS: despesasPrimariasTotalPagoExcetoRPPS,
    despesasPrimariasCorrentesRPPS_RPPagos: despesasPrimariasCorrentesRPPS_RPPagos,
    despesasPrimariasCorrentesRPPS_RNPLiquidados: despesasPrimariasCorrentesRPPS_RNPLiquidados,
    despesasPrimariasCorrentesRPPS_RNPPagos: despesasPrimariasCorrentesRPPS_RNPPagos,
    despesasNaoPrimariasCorrentesRPPS_RPPagos: despesasNaoPrimariasCorrentesRPPS_RPPagos,
    despesasNaoPrimariasCorrentesRPPS_RNPLiquidados: despesasNaoPrimariasCorrentesRPPS_RNPLiquidados,
    despesasNaoPrimariasCorrentesRPPS_RNPPagos: despesasNaoPrimariasCorrentesRPPS_RNPPagos,
    despesasPrimariasCapitalRPPS_RPPagos: despesasPrimariasCapitalRPPS_RPPagos,
    despesasPrimariasCapitalRPPS_RNPLiquidados: despesasPrimariasCapitalRPPS_RNPLiquidados,
    despesasPrimariasCapitalRPPS_RNPPagos: despesasPrimariasCapitalRPPS_RNPPagos,
    despesasNaoPrimariasCapitalRPPS_RPPagos: despesasNaoPrimariasCapitalRPPS_RPPagos,
    despesasNaoPrimariasCapitalRPPS_RNPLiquidados: despesasNaoPrimariasCapitalRPPS_RNPLiquidados,
    despesasNaoPrimariasCapitalRPPS_RNPPagos: despesasNaoPrimariasCapitalRPPS_RNPPagos,
    despesasPrimariasTotalRPPagosExcetoRPPS: despesasPrimariasTotalRPPagosExcetoRPPS,
    despesasPrimariasTotalRNPLiquidadosExcetoRPPS: despesasPrimariasTotalRNPLiquidadosExcetoRPPS,
    despesasPrimariasTotalRNPPagosExcetoRPPS: despesasPrimariasTotalRNPPagosExcetoRPPS,
    totalResultadoPrimarioSemRPPS: totalResultadoPrimarioSemRPPS,
    uf: uf
  ]);

retornar fonte;