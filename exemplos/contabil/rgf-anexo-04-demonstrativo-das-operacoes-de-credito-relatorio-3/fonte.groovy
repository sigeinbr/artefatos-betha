utilitarios = importar "utilitarios_contabil_cloud";
componente = importar "componente_rgf_anexo4_2024";

esquema = [
  nomesEntidades : Esquema.caracter,
  periodoDescricaoInicial : Esquema.caracter,
  periodoDescricaoFinal : Esquema.caracter,
  periodoDescricao : Esquema.caracter,
  periodoCabecalho: Esquema.caracter,
  mobiliariaInternaInternoPeriodoReferencia : Esquema.numero,
  mobiliariaInternaInternoAtePeriodo : Esquema.numero,
  mobiliariaInternaExternaPeriodoReferencia : Esquema.numero,
  mobiliariaInternaExternaAtePeriodo : Esquema.numero,
  contratualInternaEmpestimosPeriodoReferencia : Esquema.numero,
  contratualInternaEmpestimosAtePeriodo : Esquema.numero,
  contratualInternaAquisicaoArrendamentoPeriodoReferencia : Esquema.numero,
  contratualInternaAquisicaoArrendamentoAtePeriodo : Esquema.numero,
  contratualInternaAntecipacaoReceitaPeriodoReferencia : Esquema.numero,
  contratualInternaAntecipacaoReceitaAtePeriodo : Esquema.numero,
  contratualInternaAssuncaoReconhecimentoConfissaoPeriodoReferencia : Esquema.numero,
  contratualInternaAssuncaoReconhecimentoConfissaoAtePeriodo : Esquema.numero,
  contratualInternaOperacaoCreditoPrevistaPeriodoReferencia : Esquema.numero,
  contratualInternaOperacaoCreditoPrevistaAtePeriodo : Esquema.numero,
  contratualExternaEmprestimoPeriodoReferencia : Esquema.numero,
  contratualExternaEmprestimoAtePeriodo : Esquema.numero,
  contratualExternaAquisicaoArrendamentoPeriodoReferencia : Esquema.numero,
  contratualExternaAquisicaoArrendamentoAtePeriodo : Esquema.numero,
  contratualExternaAntecipacaoReceitaPeriodoReferencia : Esquema.numero,
  contratualExternaAntecipacaoReceitaAtePeriodo : Esquema.numero,
  contratualExternaAssuncaoReconhecimentoConfissaoPeriodoReferencia : Esquema.numero,
  contratualExternaAssuncaoReconhecimentoConfissaoAtePeriodo : Esquema.numero,
  contratualExternaOperacaoCreditoPrevistaPeriodoReferencia : Esquema.numero,
  contratualExternaOperacaoCreditoPrevistaAtePeriodo : Esquema.numero,
  mobiliariaPeriodoReferencia  : Esquema.numero,
  mobiliariaAtePeriodo : Esquema.numero,
  contratualInternaPeriodoReferencia : Esquema.numero,
  contratualInternaAtePeriodo : Esquema.numero,
  contratualExternaPeriodoReferencia : Esquema.numero,
  contratualExternaAtePeriodo : Esquema.numero,
  contratualPeriodoReferencia : Esquema.numero,
  contratualAtePeriodo : Esquema.numero,
  totalPeriodoReferencia : Esquema.numero,
  totalAtePeriodo : Esquema.numero,
  receitaCorrenteLiquidaPeriodoReferencia : Esquema.numero,
  receitaCorrenteLiquidaAtePeriodo : Esquema.numero,
  valorTransfObrigatoriaIndividuais : Esquema.numero,
  valorReceitaCorrenteLiquidaAjustada : Esquema.numero,
  operacoesVedadasPeriodoReferencia : Esquema.numero,
  operacoesVedadasAtePeriodo  : Esquema.numero,
  totalConsideradoAPuracaoCumprimentoLimite : Esquema.numero,
  limiteLegalResolucaoSenadoFederalOperacaoCredito : Esquema.numero,
  limiteAlertaIncisoIII : Esquema.numero,
  limiteResolucaoSenadoOperacaoCreditoAntecipacaoReceita : Esquema.numero,
  operacoesCreditoAntecipacaoReceitaOrcamentaria : Esquema.numero,
  outrasOperacoesDividaConsolidadaPeriodoReferencia : Esquema.numero,
  outrasOperacoesDividaConsolidadaAtePeriodo : Esquema.numero,
  outrasOperacoesDividaTributosPeriodoReferencia : Esquema.numero,
  outrasOperacoesDividaTributosAtePeriodo : Esquema.numero,
  outrasOperacoesDividaContrubuicoesPrevidenciariasPeriodoReferencia : Esquema.numero,
  outrasOperacoesDividaContrubuicoesPrevidenciariasAtePeriodo : Esquema.numero,
  outrasOperacoesDividaFGTSPeriodoReferencia : Esquema.numero,
  outrasOperacoesDividaFGTSAtePeriodo : Esquema.numero,
  outrasOperacoesDividaDemaisContribuicoesPeriodoReferencia: Esquema.numero,
  outrasOperacoesDividaDemaisContribuicoesAtePeriodo: Esquema.numero,
  operaccoesReestruturacaoRecomposicaoPeriodoReferencia : Esquema.numero,
  operaccoesReestruturacaoRecomposicaoAtePeriodo : Esquema.numero,
  listaAssinaturas : Esquema.objeto([ nome: Esquema.caracter,
                                      cpf: Esquema.caracter,
                                      funcao: Esquema.caracter,
                                      complemento: Esquema.caracter ]),
  percentualOperacoesCreditoAntecipacaoReceitaOrcamentaria : Esquema.numero,
  percentualTotalConsideradoAPuracaoCumprimentoLimite : Esquema.numero  
];

fonte = Dados.dinamico.v2.novo(esquema);

/*
PARAMETROS
*/

listaEntidades = parametros.entidade?.valor;
consolidado = parametros.consolidado.valor ;
exercicio = parametros.exercicio.valor;
emissao = parametros.emissao.valor;
periodo = parametros.periodo.valor;
codigoAssinatura = parametros.assinatura?.valor;
exercicioAnt = (exercicio - 1);
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

mostraLog = false;

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(codigoAssinatura,
                      						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)	

listaComponenteAnexo4 = componente.componenteLrfRgfAnexo4(entidadesLista: listaEntidades, exercicioAnt: exercicioAnt, codigoAssinatura: codigoAssinatura, periodo: periodo, emissao: emissao, exercicio: exercicio, consolidado: consolidado, mostraLog: mostraLog);

if(mostraLog){
  imprimir listaComponenteAnexo4;
  imprimir listaComponenteAnexo4.mobiliariaInternaExternaPeriodoReferencia;
}

percorrer(listaComponenteAnexo4){ listaComponenteAnexo4 ->

  fonte.inserirLinha([
    nomesEntidades : "$listaComponenteAnexo4.nomesEntidades",
    periodoDescricao : "$listaComponenteAnexo4.periodoDescricao",
    periodoDescricaoInicial : "$listaComponenteAnexo4.periodoDescricaoInicial",
    periodoDescricaoFinal : "$listaComponenteAnexo4.periodoDescricaoFinal",
    periodoCabecalho: "$listaComponenteAnexo4.periodoCabecalho",
    mobiliariaInternaInternoPeriodoReferencia : listaComponenteAnexo4.mobiliariaInternaInternoPeriodoReferencia,
    mobiliariaInternaInternoAtePeriodo : listaComponenteAnexo4.mobiliariaInternaInternoAtePeriodo,
    mobiliariaInternaExternaPeriodoReferencia : listaComponenteAnexo4.mobiliariaInternaExternaPeriodoReferencia,
    mobiliariaInternaExternaAtePeriodo : listaComponenteAnexo4.mobiliariaInternaExternaAtePeriodo,
    contratualInternaEmpestimosPeriodoReferencia : listaComponenteAnexo4.contratualInternaEmpestimosPeriodoReferencia,
    contratualInternaEmpestimosAtePeriodo : listaComponenteAnexo4.contratualInternaEmpestimosAtePeriodo,
    contratualInternaAquisicaoArrendamentoPeriodoReferencia : listaComponenteAnexo4.contratualInternaAquisicaoArrendamentoPeriodoReferencia,
    contratualInternaAquisicaoArrendamentoAtePeriodo : listaComponenteAnexo4.contratualInternaAquisicaoArrendamentoAtePeriodo,
    contratualInternaAntecipacaoReceitaPeriodoReferencia : listaComponenteAnexo4.contratualInternaAntecipacaoReceitaPeriodoReferencia,
    contratualInternaAntecipacaoReceitaAtePeriodo : listaComponenteAnexo4.contratualInternaAntecipacaoReceitaAtePeriodo,
    contratualInternaAssuncaoReconhecimentoConfissaoPeriodoReferencia : listaComponenteAnexo4.contratualInternaAssuncaoReconhecimentoConfissaoPeriodoReferencia,
    contratualInternaAssuncaoReconhecimentoConfissaoAtePeriodo : listaComponenteAnexo4.contratualInternaAssuncaoReconhecimentoConfissaoAtePeriodo,
    contratualInternaOperacaoCreditoPrevistaPeriodoReferencia : listaComponenteAnexo4.contratualInternaOperacaoCreditoPrevistaPeriodoReferencia,
    contratualInternaOperacaoCreditoPrevistaAtePeriodo : listaComponenteAnexo4.contratualInternaOperacaoCreditoPrevistaAtePeriodo,
    contratualExternaEmprestimoPeriodoReferencia : listaComponenteAnexo4.contratualExternaEmprestimoPeriodoReferencia,
    contratualExternaEmprestimoAtePeriodo : listaComponenteAnexo4.contratualExternaEmprestimoAtePeriodo,
    contratualExternaAquisicaoArrendamentoPeriodoReferencia : listaComponenteAnexo4.contratualExternaAquisicaoArrendamentoPeriodoReferencia,
    contratualExternaAquisicaoArrendamentoAtePeriodo : listaComponenteAnexo4.contratualExternaAquisicaoArrendamentoAtePeriodo,
    contratualExternaAntecipacaoReceitaPeriodoReferencia : listaComponenteAnexo4.contratualExternaAntecipacaoReceitaPeriodoReferencia,
    contratualExternaAntecipacaoReceitaAtePeriodo : listaComponenteAnexo4.contratualExternaAntecipacaoReceitaAtePeriodo,
    contratualExternaAssuncaoReconhecimentoConfissaoPeriodoReferencia : listaComponenteAnexo4.contratualExternaAssuncaoReconhecimentoConfissaoPeriodoReferencia,
    contratualExternaAssuncaoReconhecimentoConfissaoAtePeriodo : listaComponenteAnexo4.contratualExternaAssuncaoReconhecimentoConfissaoAtePeriodo,
    contratualExternaOperacaoCreditoPrevistaPeriodoReferencia : listaComponenteAnexo4.contratualExternaOperacaoCreditoPrevistaPeriodoReferencia,
    contratualExternaOperacaoCreditoPrevistaAtePeriodo : listaComponenteAnexo4.contratualExternaOperacaoCreditoPrevistaAtePeriodo,
    mobiliariaPeriodoReferencia  : listaComponenteAnexo4.mobiliariaPeriodoReferencia,
    mobiliariaAtePeriodo : listaComponenteAnexo4.mobiliariaAtePeriodo,
    contratualInternaPeriodoReferencia : listaComponenteAnexo4.contratualInternaPeriodoReferencia,
    contratualInternaAtePeriodo : listaComponenteAnexo4.contratualInternaAtePeriodo,
    contratualExternaPeriodoReferencia : listaComponenteAnexo4.contratualExternaPeriodoReferencia,
    contratualExternaAtePeriodo : listaComponenteAnexo4.contratualExternaAtePeriodo,
    contratualPeriodoReferencia : listaComponenteAnexo4.contratualPeriodoReferencia,
    contratualAtePeriodo : listaComponenteAnexo4.contratualAtePeriodo,
    totalPeriodoReferencia : listaComponenteAnexo4.totalPeriodoReferencia,
    totalAtePeriodo : listaComponenteAnexo4.totalAtePeriodo,
    receitaCorrenteLiquidaPeriodoReferencia : listaComponenteAnexo4.receitaCorrenteLiquidaPeriodoReferencia,
    receitaCorrenteLiquidaAtePeriodo : listaComponenteAnexo4.receitaCorrenteLiquidaAtePeriodo,
    valorTransfObrigatoriaIndividuais : listaComponenteAnexo4.valorTransfObrigatoriaIndividuais,
    valorReceitaCorrenteLiquidaAjustada : listaComponenteAnexo4.valorReceitaCorrenteLiquidaAjustada,
    operacoesVedadasPeriodoReferencia : listaComponenteAnexo4.operacoesVedadasPeriodoReferencia,
    operacoesVedadasAtePeriodo  : listaComponenteAnexo4.operacoesVedadasAtePeriodo,
    totalConsideradoAPuracaoCumprimentoLimite : listaComponenteAnexo4.totalConsideradoAPuracaoCumprimentoLimite,
    limiteLegalResolucaoSenadoFederalOperacaoCredito : listaComponenteAnexo4.limiteLegalResolucaoSenadoFederalOperacaoCredito,
    limiteAlertaIncisoIII : listaComponenteAnexo4.limiteAlertaIncisoIII,
    limiteResolucaoSenadoOperacaoCreditoAntecipacaoReceita : listaComponenteAnexo4.limiteResolucaoSenadoOperacaoCreditoAntecipacaoReceita,
    operacoesCreditoAntecipacaoReceitaOrcamentaria : listaComponenteAnexo4.operacoesCreditoAntecipacaoReceitaOrcamentaria,
    outrasOperacoesDividaConsolidadaPeriodoReferencia : listaComponenteAnexo4.outrasOperacoesDividaConsolidadaPeriodoReferencia,
    outrasOperacoesDividaConsolidadaAtePeriodo : listaComponenteAnexo4.outrasOperacoesDividaConsolidadaAtePeriodo,
    outrasOperacoesDividaTributosPeriodoReferencia : listaComponenteAnexo4.outrasOperacoesDividaTributosPeriodoReferencia,
    outrasOperacoesDividaTributosAtePeriodo : listaComponenteAnexo4.outrasOperacoesDividaTributosAtePeriodo,
    outrasOperacoesDividaContrubuicoesPrevidenciariasPeriodoReferencia : listaComponenteAnexo4.outrasOperacoesDividaContrubuicoesPrevidenciariasPeriodoReferencia,
    outrasOperacoesDividaContrubuicoesPrevidenciariasAtePeriodo : listaComponenteAnexo4.outrasOperacoesDividaContrubuicoesPrevidenciariasAtePeriodo,
    outrasOperacoesDividaFGTSPeriodoReferencia : listaComponenteAnexo4.outrasOperacoesDividaFGTSPeriodoReferencia,
    outrasOperacoesDividaFGTSAtePeriodo : listaComponenteAnexo4.outrasOperacoesDividaFGTSAtePeriodo,
    outrasOperacoesDividaDemaisContribuicoesPeriodoReferencia: listaComponenteAnexo4.outrasOperacoesDividaDemaisContribuicoesPeriodoReferencia,
    outrasOperacoesDividaDemaisContribuicoesAtePeriodo: listaComponenteAnexo4.outrasOperacoesDividaDemaisContribuicoesAtePeriodo,
    operaccoesReestruturacaoRecomposicaoPeriodoReferencia : listaComponenteAnexo4.operaccoesReestruturacaoRecomposicaoPeriodoReferencia,
    operaccoesReestruturacaoRecomposicaoAtePeriodo : listaComponenteAnexo4.operaccoesReestruturacaoRecomposicaoAtePeriodo,
    listaAssinaturas : listaAssinaturas,
    percentualOperacoesCreditoAntecipacaoReceitaOrcamentaria : listaComponenteAnexo4.percentualOperacoesCreditoAntecipacaoReceitaOrcamentaria,
    percentualTotalConsideradoAPuracaoCumprimentoLimite : listaComponenteAnexo4.percentualTotalConsideradoAPuracaoCumprimentoLimite
  ]);
  
}

retornar fonte