utilitarios = Scripts.utilitarios_contabil_cloud.importar();

esquema = [
  /*PARAMETROS*/
  nomeEntidade: Esquema.caracter,
  emissao: Esquema.caracter,
  ultimoPeriodo: Esquema.caracter,
  exercicio: Esquema.caracter,
  exercicioAnt: Esquema.caracter,
  periodoEmissao: Esquema.caracter,
  periodoEmissaoAux: Esquema.caracter,
  segregacao: Esquema.caracter,

  // NAO VIRA LISTA
  recursosArrecadadosExerciciosAnterioresRPPSPP: Esquema.numero,
  reservaOrcamentariaRPPSPP: Esquema.numero,
  planoAmortizacaoContribuicaoPatronalSuplementarPP: Esquema.numero,
  planoAmortizacaoAportesValoresPredefinidosPP: Esquema.numero,
  outrosAportesRPPSPP: Esquema.numero,
  recursosCoberturaDeficitFinanceiroPP: Esquema.numero,
  caixaEquivalentesCaixaPP: Esquema.numero,
  investimentosAplicacoesPP: Esquema.numero,
  outrosBensDireitosPP: Esquema.numero,
  outrosBensDireitosAnteriorPP: Esquema.numero,
  recursosCoberturaInsuficienciaFinanceiraPF: Esquema.numero,
  recursosFormacaoReservaPF: Esquema.numero,
  caixaEquivalentesCaixaPF: Esquema.numero,
  investimentosAplicacoesPF: Esquema.numero,
  outrosBensDireitosPF: Esquema.numero,
  caixaEquivalentesCaixa: Esquema.numero,
  investimentosAplicacoes: Esquema.numero,
  outrosBensDireitos: Esquema.numero,

  // QUADRO ADMINISTRAÇÃO - RPPS
  receitaAdmAtualizada: Esquema.numero,
  receitaAdmRealizada: Esquema.numero,
  totalReceitaAdmAtualizada: Esquema.numero,
  totalReceitaAdmRealizada: Esquema.numero,
  despesaCorrenteAdmAtualizada: Esquema.numero,
  despesaCorrenteAdmEmpenhada: Esquema.numero,
  despesaCorrenteAdmLiquidada: Esquema.numero,
  despesaCorrenteAdmPaga: Esquema.numero,
  despesaCorrenteAdmRestos: Esquema.numero,
  pessoalEncargosAdmAtualizada: Esquema.numero,
  pessoalEncargosAdmEmpenhada: Esquema.numero,
  pessoalEncargosAdmLiquidada: Esquema.numero,
  pessoalEncargosAdmPaga: Esquema.numero,
  pessoalEncargosAdmRestos: Esquema.numero,
  demaisDespesasAdmAtualizada: Esquema.numero,
  demaisDespesasAdmEmpenhada: Esquema.numero,
  demaisDespesasAdmLiquidada: Esquema.numero,
  demaisDespesasAdmPaga: Esquema.numero,
  demaisDespesasAdmRestos: Esquema.numero,
  despesaCapitalAdmAtualizada: Esquema.numero,
  despesaCapitalAdmEmpenhada: Esquema.numero,
  despesaCapitalAdmLiquidada: Esquema.numero,
  despesaCapitalAdmPaga: Esquema.numero,
  despesaCapitalAdmRestos: Esquema.numero,
  totalDespesaAdmAtualizada: Esquema.numero,
  totalDespesaAdmEmpenhada: Esquema.numero,
  totalDespesaAdmLiquidada: Esquema.numero,
  totalDespesaAdmPaga: Esquema.numero,
  totalDespesaAdmRestos: Esquema.numero,
  resultadoAdmAtualizada: Esquema.numero,
  resultadoAdmEmpenhada: Esquema.numero,
  resultadoAdmLiquidada: Esquema.numero,
  resultadoAdmPaga: Esquema.numero,
  // QUADRO BENEFICIOS PREVIDENCIARIOS MANTIDOS PELO TESOURO
  contribuicaoServidoresAtualizada: Esquema.numero,
  demaisReceitasPrevidenciariasAtualizada: Esquema.numero,
  totalReceitasTesouroAtualizada: Esquema.numero,
  contribuicaoServidoresRealizada: Esquema.numero,
  demaisReceitasPrevidenciariasRealizada: Esquema.numero,
  totalReceitasTesouroRealizada: Esquema.numero,
  aposentadoriaTesouroAtualizada: Esquema.numero,
  aposentadoriaTesouroEmpenhada: Esquema.numero,
  aposentadoriaTesouroLiquidada: Esquema.numero,
  aposentadoriaTesouroPaga: Esquema.numero,
  aposentadoriaTesouroRestos: Esquema.numero,
  pensoesTesouroAtualizada: Esquema.numero,
  pensoesTesouroEmpenhada: Esquema.numero,
  pensoesTesouroLiquidada: Esquema.numero,
  pensoesTesouroPaga: Esquema.numero,
  pensoesTesouroRestos: Esquema.numero,
  outrasDespesasTesouroAtualizada: Esquema.numero,
  outrasDespesasTesouroEmpenhada: Esquema.numero,
  outrasDespesasTesouroLiquidada: Esquema.numero,
  outrasDespesasTesouroPaga: Esquema.numero,
  outrasDespesasTesouroRestos: Esquema.numero,
  totalDespesasTesouroAtualizada: Esquema.numero,
  totalDespesasTesouroEmpenhada: Esquema.numero,
  totalDespesasTesouroLiquidada: Esquema.numero,
  totalDespesasTesouroPaga: Esquema.numero,
  totalDespesasTesouroRestos: Esquema.numero,
  resultadoTesouroAtualizada: Esquema.numero,
  resultadoTesouroEmpenhada: Esquema.numero,
  resultadoTesouroLiquidada: Esquema.numero,
  resultadoTesouroPaga: Esquema.numero,

  //listaAnoAtualReceita
  listaReceitaAno: Esquema.lista(Esquema.objeto([
    // COLUNA ATUALIZADO
    totalReceitasCorrentesAtualizadoPP: Esquema.numero,
    totalReceitaContribuicoesSeguradosAtualizadoPP: Esquema.numero,
    seguradoCivilAtivoAtualizadoPP: Esquema.numero,
    seguradoCivilInativoAtualizadoPP: Esquema.numero,
    seguradoCivilPensionistaAtualizadoPP: Esquema.numero,
    totalReceitaContribuicoesPatronaisAtualizadoPP: Esquema.numero,
    patronaisCivilAtivoAtualizadoPP: Esquema.numero,
    patronaisCivilInativoAtualizadoPP: Esquema.numero,
    patronaisCivilPensionistaAtualizadoPP: Esquema.numero,
    parcelamentoDebitosAtualizadoPP: Esquema.numero,
    totalReceitasPatrimoniaisAtualizadoPP: Esquema.numero,
    imobiliariasAtualizadoPP: Esquema.numero,
    valoresImobiliariosAtualizadoPP: Esquema.numero,
    outrasReceitasPatrimoniaisAtualizadoPP: Esquema.numero,
    receitaServicosAtualizadoPP: Esquema.numero,
    outrasReceitasCorrentesAtualizadoPP: Esquema.numero,
    compensacaoDespesaPrevidenciariaAtualizadoPP: Esquema.numero,
    aportesPeriodicosAtualizadoPP: Esquema.numero,
    demaisReceitascorrentesAtualizadoPP: Esquema.numero,
    totalReceitasCapitalAtualizadoPP: Esquema.numero,
    alienacaoBensAtualizadoPP: Esquema.numero,
    amortizacaoEmpestimosAtualizadoPP: Esquema.numero,
    outrasReceitasCapitalAtualizadoPP: Esquema.numero,
    totalReceitasPrevidenciariasAtualizadoPP: Esquema.numero,
    // COLUNA REALIZADO
    totalReceitasCorrentesRealizadoPP: Esquema.numero,
    totalReceitaContribuicoesSeguradosRealizadoPP: Esquema.numero,
    seguradoCivilAtivoRealizadoPP: Esquema.numero,
    seguradoCivilInativoRealizadoPP: Esquema.numero,
    seguradoCivilPensionistaRealizadoPP: Esquema.numero,
    totalReceitaContribuicoesPatronaisRealizadoPP: Esquema.numero,
    patronaisCivilAtivoRealizadoPP: Esquema.numero,
    patronaisCivilInativoRealizadoPP: Esquema.numero,
    patronaisCivilPensionistaRealizadoPP: Esquema.numero,
    parcelamentoDebitosRealizadoPP: Esquema.numero,
    totalReceitasPatrimoniaisRealizadoPP: Esquema.numero,
    imobiliariasRealizadoPP: Esquema.numero,
    valoresImobiliariosRealizadoPP: Esquema.numero,
    outrasReceitasPatrimoniaisRealizadoPP: Esquema.numero,
    receitaServicosRealizadoPP: Esquema.numero,
    outrasReceitasCorrentesRealizadoPP: Esquema.numero,
    compensacaoDespesaPrevidenciariaRealizadoPP: Esquema.numero,
    aportesPeriodicosRealizadoPP: Esquema.numero,
    demaisReceitascorrentesRealizadoPP: Esquema.numero,
    totalReceitasCapitalRealizadoPP: Esquema.numero,
    alienacaoBensRealizadoPP: Esquema.numero,
    amortizacaoEmpestimosRealizadoPP: Esquema.numero,
    outrasReceitasCapitalRealizadoPP: Esquema.numero,
    totalReceitasPrevidenciariasRealizadoPP: Esquema.numero ])),

  listaReceitaAnoPF: Esquema.lista(Esquema.objeto([
    // COLUNA ATUALIZADO
    totalReceitasCorrentesAtualizadoPF: Esquema.numero,
    totalReceitaContribuicoesSeguradosAtualizadoPF: Esquema.numero,
    seguradoCivilAtivoAtualizadoPF: Esquema.numero,
    seguradoCivilInativoAtualizadoPF: Esquema.numero,
    seguradoCivilPensionistaAtualizadoPF: Esquema.numero,
    totalReceitaContribuicoesPatronaisAtualizadoPF: Esquema.numero,
    patronaisCivilAtivoAtualizadoPF: Esquema.numero,
    patronaisCivilInativoAtualizadoPF: Esquema.numero,
    patronaisCivilPensionistaAtualizadoPF: Esquema.numero,
    parcelamentoDebitosAtualizadoPF: Esquema.numero,
    totalReceitasPatrimoniaisAtualizadoPF: Esquema.numero,
    imobiliariasAtualizadoPF: Esquema.numero,
    valoresImobiliariosAtualizadoPF: Esquema.numero,
    outrasReceitasPatrimoniaisAtualizadoPF: Esquema.numero,
    receitaServicosAtualizadoPF: Esquema.numero,
    outrasReceitasCorrentesAtualizadoPF: Esquema.numero,
    compensacaoDespesaPrevidenciariaAtualizadoPF: Esquema.numero,
    aportesPeriodicosAtualizadoPF: Esquema.numero,
    demaisReceitascorrentesAtualizadoPF: Esquema.numero,
    totalReceitasCapitalAtualizadoPF: Esquema.numero,
    alienacaoBensAtualizadoPF: Esquema.numero,
    amortizacaoEmpestimosAtualizadoPF: Esquema.numero,
    outrasReceitasCapitalAtualizadoPF: Esquema.numero,
    totalReceitasPrevidenciariasAtualizadoPF: Esquema.numero,
    // COLUNA REALIZADO
    totalReceitasCorrentesRealizadoPF: Esquema.numero,
    totalReceitaContribuicoesSeguradosRealizadoPF: Esquema.numero,
    seguradoCivilAtivoRealizadoPF: Esquema.numero,
    seguradoCivilInativoRealizadoPF: Esquema.numero,
    seguradoCivilPensionistaRealizadoPF: Esquema.numero,
    totalReceitaContribuicoesPatronaisRealizadoPF: Esquema.numero,
    patronaisCivilAtivoRealizadoPF: Esquema.numero,
    patronaisCivilInativoRealizadoPF: Esquema.numero,
    patronaisCivilPensionistaRealizadoPF: Esquema.numero,
    parcelamentoDebitosRealizadoPF: Esquema.numero,
    totalReceitasPatrimoniaisRealizadoPF: Esquema.numero,
    imobiliariasRealizadoPF: Esquema.numero,
    valoresImobiliariosRealizadoPF: Esquema.numero,
    outrasReceitasPatrimoniaisRealizadoPF: Esquema.numero,
    receitaServicosRealizadoPF: Esquema.numero,
    outrasReceitasCorrentesRealizadoPF: Esquema.numero,
    compensacaoDespesaPrevidenciariaRealizadoPF: Esquema.numero,
    aportesPeriodicosRealizadoPF: Esquema.numero,
    demaisReceitascorrentesRealizadoPF: Esquema.numero,
    totalReceitasCapitalRealizadoPF: Esquema.numero,
    alienacaoBensRealizadoPF: Esquema.numero,
    amortizacaoEmpestimosRealizadoPF: Esquema.numero,
    outrasReceitasCapitalRealizadoPF: Esquema.numero,
    totalReceitasPrevidenciariasRealizadoPF: Esquema.numero ])),

  listaDespesaAno: Esquema.lista(Esquema.objeto([
    // COLUNA ATUALIZADO
    beneficiosCivilAtualizadaPP: Esquema.numero,
    aposentadoriasCivilAtualizadaPP: Esquema.numero,
    pensoesCivilAtualizadaPP: Esquema.numero,
    outrasDespesasPrevidenciariasAtualizadaPP: Esquema.numero,
    compensacaoDespPrevidenciariaAtualizadaPP: Esquema.numero,
    demaisDespesasPrevidenciariaAtualizadaPP: Esquema.numero,
    totalDespesasPrevidenciariasAtualizadaPP: Esquema.numero,
    resultadoPrevidenciarioAtualizadaPP: Esquema.numero,
    // COLUNA EMPENHADA 
    beneficiosCivilEmpenhadaPP: Esquema.numero,
    aposentadoriasCivilEmpenhadaPP: Esquema.numero,
    pensoesCivilEmpenhadaPP: Esquema.numero,
    outrasDespesasPrevidenciariasEmpenhadaPP: Esquema.numero,
    compensacaoDespesaPrevidenciariaEmpenhadaPP: Esquema.numero,
    demaisDespesasPrevidenciariasEmpenhadaPP: Esquema.numero,
    totalDespesasPrevidenciariasEmpenhadaPP: Esquema.numero,
    resultadoPrevidenciarioEmpenhadaPP: Esquema.numero ])),

  listaDespesaLiquidada: Esquema.lista(Esquema.objeto([
   // COLUNA LIQUIDADA 
    beneficiosCivilLiquidadaPP: Esquema.numero,
    aposentadoriasCivilLiquidadaPP: Esquema.numero,
    pensoesCivilLiquidadaPP: Esquema.numero,
    outrasDespesasPrevidenciariasLiquidadaPP: Esquema.numero,
    compensacaoDespesaPrevidenciariaLiquidadaPP: Esquema.numero,
    demaisDespesasPrevidenciariasLiquidadaPP: Esquema.numero,
    totalDespesasPrevidenciariasLiquidadaPP: Esquema.numero,
    resultadoPrevidenciarioLiquidadaPP: Esquema.numero ])),

  listaDespesaPaga: Esquema.lista(Esquema.objeto([ 
   // COLUNA PAGA
    beneficiosCivilPagaPP: Esquema.numero,
    aposentadoriasCivilPagaPP: Esquema.numero,
    pensoesCivilPagaPP: Esquema.numero,
    outrasDespesasPrevidenciariasPagaPP: Esquema.numero,
    compensacaoDespesaPrevidenciariaPagaPP: Esquema.numero,
    demaisDespesasPrevidenciariasPagaPP: Esquema.numero,
    totalDespesasPrevidenciariasPagaPP: Esquema.numero,
    resultadoPrevidenciarioPagaPP: Esquema.numero ])),

  listaDespesaAnoRestos: Esquema.lista(Esquema.objeto([
   // COLUNA RESTOS
    beneficiosCivilRestosPP: Esquema.numero,
    aposentadoriasCivilRestosPP: Esquema.numero,
    pensoesCivilRestosPP: Esquema.numero,
    outrasDespesasPrevidenciariasRestosPP: Esquema.numero,
    compensacaoDespesaPrevidenciariaRestosPP: Esquema.numero,
    demaisDespesasPrevidenciariasRestosPP: Esquema.numero,
    totalDespesasPrevidenciariasRestosPP: Esquema.numero,
    resultadoPrevidenciarioRestosPP: Esquema.numero ])),

  listaDespesaAnoPF: Esquema.lista(Esquema.objeto([
    // COLUNA ATUALIZADO
    beneficiosCivilAtualizadaPF: Esquema.numero,
    aposentadoriasCivilAtualizadaPF: Esquema.numero,
    pensoesCivilAtualizadaPF: Esquema.numero,
    outrasDespesasPrevidenciariasAtualizadaPF: Esquema.numero,
    compensacaoDespesaPrevidenciariaAtualizadaPF: Esquema.numero,
    demaisDespesasPrevidenciariasAtualizadaPF: Esquema.numero,
    totalDespesasPrevidenciariasAtualizadaPF: Esquema.numero,
    resultadoPrevidenciarioAtualizadaPF: Esquema.numero,
    compensacaoDespesaPrevidenciariaAtualizadaPF: Esquema.numero,
    // COLUNA EMPENHADA
    beneficiosCivilEmpenhadaPF: Esquema.numero,
    aposentadoriasCivilEmpenhadaPF: Esquema.numero,
    pensoesCivilEmpenhadaPF: Esquema.numero,
    outrasDespesasPrevidenciariasEmpenhadaPF: Esquema.numero,
    demaisDespesasPrevidenciariasEmpenhadaPF: Esquema.numero,
    totalDespesasPrevidenciariasEmpenhadaPF: Esquema.numero,
    resultadoPrevidenciarioEmpenhadaPF: Esquema.numero,
    compensacaoDespesaPrevidenciariaEmpenhadaPF: Esquema.numero ])),

  listaDespesaAnoLiquidadaPF: Esquema.lista(Esquema.objeto([  
    // COLUNA LIQUIDADA
    beneficiosCivilLiquidadaPF: Esquema.numero,
    aposentadoriasCivilLiquidadaPF: Esquema.numero,
    pensoesCivilLiquidadaPF: Esquema.numero,
    outrasDespesasPrevidenciariasLiquidadaPF: Esquema.numero,
    compensacaoDespesaPrevidenciariaLiquidadaPF: Esquema.numero,
    demaisDespesasPrevidenciariasLiquidadaPF: Esquema.numero,
    totalDespesasPrevidenciariasLiquidadaPF: Esquema.numero,
    resultadoPrevidenciarioLiquidadaPF: Esquema.numero ])),

  listaDespesaAnoPagaPF: Esquema.lista(Esquema.objeto([
   // COLUNA PAGA
    beneficiosCivilPagaPF: Esquema.numero,
    aposentadoriasCivilPagaPF: Esquema.numero,
    pensoesCivilPagaPF: Esquema.numero,
    outrasDespesasPrevidenciariasPagaPF: Esquema.numero,
    compensacaoDespesaPrevidenciariaPagaPF: Esquema.numero,
    demaisDespesasPrevidenciariasPagaPF: Esquema.numero,
    totalDespesasPrevidenciariasPagaPF: Esquema.numero,
    resultadoPrevidenciarioPagaPF: Esquema.numero ])),

  listaDespesaAnoRestosPF: Esquema.lista(Esquema.objeto([
    // COLUNA RESTOS
    beneficiosCivilRestosPF: Esquema.numero,
    aposentadoriasCivilRestosPF: Esquema.numero,
    pensoesCivilRestosPF: Esquema.numero,
    outrasDespesasPrevidenciariasRestosPF: Esquema.numero,
    compensacaoDespesaPrevidenciariaRestosPF: Esquema.numero,
    demaisDespesasPrevidenciariasRestosPF: Esquema.numero,
    totalDespesasPrevidenciariasRestosPF: Esquema.numero,
    resultadoPrevidenciarioRestosPF: Esquema.numero ])),
  //Lista Assinatura
  listaAssinaturas: Esquema.lista(Esquema.objeto([ nome: Esquema.caracter,
                                                   cpf: Esquema.caracter,
                                                   funcao: Esquema.caracter,
                                                   complemento: Esquema.caracter ]))
];

/*Parametros do Relatório*/
exercicio = parametros.exercicio.valor;
consolidado = parametros.consolidado.selecionado.valor;
entidade = "";
entidade = parametros.entidade?.valor?:nulo; //parametros.entidade.valor?:nulo;

listaEntidade = [];
// pré defininndo as entidades conforme os parâmetros
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "";

if(consolidado == "N" && entidade != nulo){
    criterioEntidades = "id in ($entidade)"
}else{
    criterioEntidades = "id > 0"
}

percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
    listaEntidade << e.id
}

emissao = parametros.emissao.selecionado.valor;
periodo = parametros.periodo.valor;
segregacao = parametros.segregacao.selecionado.valor;
dotacao_por = parametros.dotacao_por.selecionado.valor;
assinatura = parametros.assinatura?.valor?:nulo;
ordemAcertividadeAssinatura = [:] //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
def listaAssinaturas = [] 
def p_assinatura_fonte = null

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                                             false,
                                             ordemAcertividadeAssinatura,
                                             criterioRegex)

/* DECLARACAO DE FONTE DINAMICA E IMPORTACAO DO COMPONENTE */
fonte = Dados.dinamico.v2.novo(esquema);
fonteAnexo4 = importar "componente_rreo_anexo4_2026";
listaAnexo4 = fonteAnexo4.anexo4rreo(exercicio: exercicio, emissao: emissao, periodo: periodo, listaEntidade: listaEntidade, consolidado: consolidado, segregacao: segregacao, dotacao_por: dotacao_por, assinatura: assinatura, mostraLog: mostraLog);

/* Listas que representam os quadros do relatórios */
listaReceitaAno = [];
listaReceitaAnoPF = [];
listaDespesaAno = [];
listaDespesaLiquidada = [];
listaDespesaPaga = [];
listaDespesaAnoPF = [];
listaDespesaAnoLiquidadaPF = [];
listaDespesaAnoPagaPF = [];
listaDespesaAnoRestosPF = [];

percorrer (listaAnexo4){ item ->
  //imprimir item;
  nomeEntidade = item.nomeEntidade;
  exercicio = item.exercicio;
  exercicioAnt = item.exercicioAnt;
  emissao = item.emissao;
  ultimoPeriodo = item.ultimoPeriodo;
  periodoEmissao = item.periodoEmissao;
  periodoEmissaoAux = item.periodoEmissaoAux;
  segregacao = item.segregacao;
  recursosArrecadadosExerciciosAnterioresRPPSPP = item.recursosArrecadadosExerciciosAnterioresRPPSPP;
  reservaOrcamentariaRPPSPP = item.reservaOrcamentariaRPPSPP;
  planoAmortizacaoContribuicaoPatronalSuplementarPP = item.planoAmortizacaoContribuicaoPatronalSuplementarPP;
  planoAmortizacaoAportesValoresPredefinidosPP = item.planoAmortizacaoAportesValoresPredefinidosPP;
  outrosAportesRPPSPP = item.outrosAportesRPPSPP;
  recursosCoberturaDeficitFinanceiroPP = item.recursosCoberturaDeficitFinanceiroPP;
  caixaEquivalentesCaixaPP = item.caixaEquivalentesCaixaPP;
  investimentosAplicacoesPP = item.investimentosAplicacoesPP;
  outrosBensDireitosPP = item.outrosBensDireitosPP;
  outrosBensDireitosAnteriorPP = item.outrosBensDireitosAnteriorPP;
  recursosCoberturaInsuficienciaFinanceiraPF = item.recursosCoberturaInsuficienciaFinanceiraPF;
  recursosFormacaoReservaPF = item.recursosFormacaoReservaPF;
  caixaEquivalentesCaixaPF = item.caixaEquivalentesCaixaPF;
  investimentosAplicacoesPF = item.investimentosAplicacoesPF;
  outrosBensDireitosPF = item.outrosBensDireitosPF;
  caixaEquivalentesCaixa = item.caixaEquivalentesCaixa;
  investimentosAplicacoes = item.investimentosAplicacoes;
  outrosBensDireitos = item.outrosBensDireitos;

  // QUADRO ADMINISTRAÇÃO - RPPS
  receitaAdmAtualizada = item.receitaAdmAtualizada ? item.receitaAdmAtualizada : 0.0;
  receitaAdmRealizada = item.receitaAdmRealizada ? item.receitaAdmRealizada : 0.0;
  totalReceitaAdmAtualizada = item.totalReceitaAdmAtualizada ? item.totalReceitaAdmAtualizada : 0.0;
  totalReceitaAdmRealizada = item.totalReceitaAdmRealizada ? item.totalReceitaAdmRealizada : 0.0;

  despesaCorrenteAdmAtualizada = item.despesaCorrenteAdmAtualizada ? item.despesaCorrenteAdmAtualizada : 0.0;
  despesaCorrenteAdmEmpenhada = item.despesaCorrenteAdmEmpenhada ? item.despesaCorrenteAdmEmpenhada : 0.0;
  despesaCorrenteAdmLiquidada = item.despesaCorrenteAdmLiquidada ? item.despesaCorrenteAdmLiquidada : 0.0;
  despesaCorrenteAdmPaga = item.despesaCorrenteAdmPaga ? item.despesaCorrenteAdmPaga : 0.0;
  despesaCorrenteAdmRestos = item.despesaCorrenteAdmRestos ? item.despesaCorrenteAdmRestos : 0.0;
  pessoalEncargosAdmAtualizada = item.pessoalEncargosAdmAtualizada ? item.pessoalEncargosAdmAtualizada : 0.0;
  pessoalEncargosAdmEmpenhada = item.pessoalEncargosAdmEmpenhada ? item.pessoalEncargosAdmEmpenhada : 0.0;
  pessoalEncargosAdmLiquidada = item.pessoalEncargosAdmLiquidada ? item.pessoalEncargosAdmLiquidada : 0.0;
  pessoalEncargosAdmPaga = item.pessoalEncargosAdmPaga ? item.pessoalEncargosAdmPaga : 0.0;
  pessoalEncargosAdmRestos = item.pessoalEncargosAdmRestos ? item.pessoalEncargosAdmRestos : 0.0;
  demaisDespesasAdmAtualizada = item.demaisDespesasAdmAtualizada ? item.demaisDespesasAdmAtualizada : 0.0;
  demaisDespesasAdmEmpenhada = item.demaisDespesasAdmEmpenhada ? item.demaisDespesasAdmEmpenhada : 0.0;
  demaisDespesasAdmLiquidada = item.demaisDespesasAdmLiquidada ? item.demaisDespesasAdmLiquidada : 0.0;
  demaisDespesasAdmPaga = item.demaisDespesasAdmPaga ? item.demaisDespesasAdmPaga : 0.0;
  demaisDespesasAdmRestos = item.demaisDespesasAdmRestos ? item.demaisDespesasAdmRestos : 0.0;

  despesaCapitalAdmAtualizada = item.despesaCapitalAdmAtualizada ? item.despesaCapitalAdmAtualizada : 0.0;
  despesaCapitalAdmEmpenhada = item.despesaCapitalAdmEmpenhada ? item.despesaCapitalAdmEmpenhada : 0.0;
  despesaCapitalAdmLiquidada = item.despesaCapitalAdmLiquidada ? item.despesaCapitalAdmLiquidada : 0.0;
  despesaCapitalAdmPaga = item.despesaCapitalAdmPaga ? item.despesaCapitalAdmPaga : 0.0;
  despesaCapitalAdmRestos = item.despesaCapitalAdmRestos ? item.despesaCapitalAdmRestos : 0.0;
  totalDespesaAdmAtualizada = item.totalDespesaAdmAtualizada ? item.totalDespesaAdmAtualizada : 0.0;
  totalDespesaAdmEmpenhada = item.totalDespesaAdmEmpenhada ? item.totalDespesaAdmEmpenhada : 0.0;
  totalDespesaAdmLiquidada = item.totalDespesaAdmLiquidada ? item.totalDespesaAdmLiquidada : 0.0;
  totalDespesaAdmPaga = item.totalDespesaAdmPaga ? item.totalDespesaAdmPaga : 0.0;
  totalDespesaAdmRestos = item.totalDespesaAdmRestos ? item.totalDespesaAdmRestos : 0.0;
  resultadoAdmAtualizada = item.resultadoAdmAtualizada ? item.resultadoAdmAtualizada : 0.0;
  resultadoAdmEmpenhada = item.resultadoAdmEmpenhada ? item.resultadoAdmEmpenhada : 0.0;
  resultadoAdmLiquidada = item.resultadoAdmLiquidada ? item.resultadoAdmLiquidada : 0.0;
  resultadoAdmPaga = item.resultadoAdmPaga ? item.resultadoAdmPaga : 0.0;

  // QUADRO BENEFICIOS PREVIDENCIARIOS MANTIDOS PELO TESOURO
  contribuicaoServidoresAtualizada = item.contribuicaoServidoresAtualizada ? item.contribuicaoServidoresAtualizada : 0.0;
  demaisReceitasPrevidenciariasAtualizada = item.demaisReceitasPrevidenciariasAtualizada ? item.demaisReceitasPrevidenciariasAtualizada : 0.0;
  totalReceitasTesouroAtualizada = item.totalReceitasTesouroAtualizada ? item.totalReceitasTesouroAtualizada : 0.0;
  contribuicaoServidoresRealizada = item.contribuicaoServidoresRealizada ? item.contribuicaoServidoresRealizada : 0.0;
  demaisReceitasPrevidenciariasRealizada = item.demaisReceitasPrevidenciariasRealizada ? item.demaisReceitasPrevidenciariasRealizada : 0.0;
  totalReceitasTesouroRealizada = item.totalReceitasTesouroRealizada ? item.totalReceitasTesouroRealizada : 0.0;

  aposentadoriaTesouroAtualizada = item.aposentadoriaTesouroAtualizada ? item.aposentadoriaTesouroAtualizada : 0.00;
  aposentadoriaTesouroEmpenhada = item.aposentadoriaTesouroEmpenhada ? item.aposentadoriaTesouroEmpenhada : 0.00;
  aposentadoriaTesouroLiquidada = item.aposentadoriaTesouroLiquidada ? item.aposentadoriaTesouroLiquidada : 0.00;
  aposentadoriaTesouroPaga = item.aposentadoriaTesouroPaga ? item.aposentadoriaTesouroPaga : 0.00;
  aposentadoriaTesouroRestos = item.aposentadoriaTesouroRestos ? item.aposentadoriaTesouroRestos : 0.00;
  pensoesTesouroAtualizada = item.pensoesTesouroAtualizada ? item.pensoesTesouroAtualizada : 0.00;
  pensoesTesouroEmpenhada = item.pensoesTesouroEmpenhada ? item.pensoesTesouroEmpenhada : 0.00;
  pensoesTesouroLiquidada = item.pensoesTesouroLiquidada ? item.pensoesTesouroLiquidada : 0.00;
  pensoesTesouroPaga = item.pensoesTesouroPaga ? item.pensoesTesouroPaga : 0.00;
  pensoesTesouroRestos = item.pensoesTesouroRestos ? item.pensoesTesouroRestos : 0.00;
  outrasDespesasTesouroAtualizada = item.outrasDespesasTesouroAtualizada ? item.outrasDespesasTesouroAtualizada : 0.00;
  outrasDespesasTesouroEmpenhada = item.outrasDespesasTesouroEmpenhada ? item.outrasDespesasTesouroEmpenhada : 0.00;
  outrasDespesasTesouroLiquidada = item.outrasDespesasTesouroLiquidada ? item.outrasDespesasTesouroLiquidada : 0.00;
  outrasDespesasTesouroPaga = item.outrasDespesasTesouroPaga ? item.outrasDespesasTesouroPaga : 0.00;
  outrasDespesasTesouroRestos = item.outrasDespesasTesouroRestos ? item.outrasDespesasTesouroRestos : 0.00;
  totalDespesasTesouroAtualizada = item.totalDespesasTesouroAtualizada ? item.totalDespesasTesouroAtualizada : 0.00;
  totalDespesasTesouroEmpenhada = item.totalDespesasTesouroEmpenhada ? item.totalDespesasTesouroEmpenhada : 0.00;
  totalDespesasTesouroLiquidada = item.totalDespesasTesouroLiquidada ? item.totalDespesasTesouroLiquidada : 0.00;
  totalDespesasTesouroPaga = item.totalDespesasTesouroPaga ? item.totalDespesasTesouroPaga : 0.00;
  totalDespesasTesouroRestos = item.totalDespesasTesouroRestos ? item.totalDespesasTesouroRestos : 0.00;
  resultadoTesouroAtualizada = item.resultadoTesouroAtualizada ? item.resultadoTesouroAtualizada : 0.00;
  resultadoTesouroEmpenhada = item.resultadoTesouroEmpenhada ? item.resultadoTesouroEmpenhada : 0.00;
  resultadoTesouroLiquidada = item.resultadoTesouroLiquidada ? item.resultadoTesouroLiquidada : 0.00;
  resultadoTesouroPaga = item.resultadoTesouroPaga ? item.resultadoTesouroPaga : 0.00;

  listaReceitaAno  = item.listaReceitaAno;
  listaReceitaAnoPF = item.listaReceitaAnoPF;

  listaDespesaAno = item.listaDespesaAno;
  listaDespesaLiquidada = item.listaDespesaLiquidada;
  listaDespesaPaga = item.listaDespesaPaga;
  listaDespesaAnoPF = item.listaDespesaAnoPF;
  listaDespesaAnoLiquidadaPF = item.listaDespesaAnoLiquidadaPF;
  listaDespesaAnoPagaPF = item.listaDespesaAnoPagaPF;
  //listaDespesaAnteriorLiquidada= item.listaDespesaAnteriorLiquidada;
  //listaDespesaAnteriorRestos= item.listaDespesaAnteriorRestos;
  listaDespesaAnoRestos = item.listaDespesaAnoRestos;
  listaDespesaAnoRestosPF = item.listaDespesaAnoRestosPF;
}


fonte.inserirLinha([
  /*PARAMETROS*/
  nomeEntidade: nomeEntidade,
  emissao: emissao,
  ultimoPeriodo: ultimoPeriodo,
  exercicio: exercicio,
  exercicioAnt: exercicioAnt,
  periodoEmissao: periodoEmissao,
  periodoEmissaoAux: periodoEmissaoAux,
  segregacao: segregacao,

  // NAO VIRA LISTA
  recursosArrecadadosExerciciosAnterioresRPPSPP: recursosArrecadadosExerciciosAnterioresRPPSPP,
  reservaOrcamentariaRPPSPP: reservaOrcamentariaRPPSPP,
  planoAmortizacaoContribuicaoPatronalSuplementarPP: planoAmortizacaoContribuicaoPatronalSuplementarPP,
  planoAmortizacaoAportesValoresPredefinidosPP: planoAmortizacaoAportesValoresPredefinidosPP,
  outrosAportesRPPSPP: outrosAportesRPPSPP,
  recursosCoberturaDeficitFinanceiroPP: recursosCoberturaDeficitFinanceiroPP,
  caixaEquivalentesCaixaPP: caixaEquivalentesCaixaPP,
  investimentosAplicacoesPP: investimentosAplicacoesPP,
  outrosBensDireitosPP: outrosBensDireitosPP,
  outrosBensDireitosAnteriorPP: outrosBensDireitosAnteriorPP,
  recursosCoberturaInsuficienciaFinanceiraPF: recursosCoberturaInsuficienciaFinanceiraPF,
  recursosFormacaoReservaPF: recursosFormacaoReservaPF,
  caixaEquivalentesCaixaPF: caixaEquivalentesCaixaPF,
  investimentosAplicacoesPF: investimentosAplicacoesPF,
  outrosBensDireitosPF: outrosBensDireitosPF,
  caixaEquivalentesCaixa: caixaEquivalentesCaixa,
  investimentosAplicacoes: investimentosAplicacoes,
  outrosBensDireitos: outrosBensDireitos,

  // QUADRO ADMINISTRAÇÃO - RPPS
  receitaAdmAtualizada: receitaAdmAtualizada,
  receitaAdmRealizada: receitaAdmRealizada,
  totalReceitaAdmAtualizada: totalReceitaAdmAtualizada,
  totalReceitaAdmRealizada: totalReceitaAdmRealizada,
  despesaCorrenteAdmAtualizada: despesaCorrenteAdmAtualizada,
  despesaCorrenteAdmEmpenhada: despesaCorrenteAdmEmpenhada,
  despesaCorrenteAdmLiquidada: despesaCorrenteAdmLiquidada,
  despesaCorrenteAdmPaga: despesaCorrenteAdmPaga,
  despesaCorrenteAdmRestos: despesaCorrenteAdmRestos,
  pessoalEncargosAdmAtualizada: pessoalEncargosAdmAtualizada,
  pessoalEncargosAdmEmpenhada: pessoalEncargosAdmEmpenhada,
  pessoalEncargosAdmLiquidada: pessoalEncargosAdmLiquidada,
  pessoalEncargosAdmPaga: pessoalEncargosAdmPaga,
  pessoalEncargosAdmRestos: pessoalEncargosAdmRestos,
  demaisDespesasAdmAtualizada: demaisDespesasAdmAtualizada,
  demaisDespesasAdmEmpenhada: demaisDespesasAdmEmpenhada,
  demaisDespesasAdmLiquidada: demaisDespesasAdmLiquidada,
  demaisDespesasAdmPaga: demaisDespesasAdmPaga,
  demaisDespesasAdmRestos: demaisDespesasAdmRestos,
  despesaCapitalAdmAtualizada: despesaCapitalAdmAtualizada,
  despesaCapitalAdmEmpenhada: despesaCapitalAdmEmpenhada,
  despesaCapitalAdmLiquidada: despesaCapitalAdmLiquidada,
  despesaCapitalAdmPaga: despesaCapitalAdmPaga,
  despesaCapitalAdmRestos: despesaCapitalAdmRestos,
  totalDespesaAdmAtualizada: totalDespesaAdmAtualizada,
  totalDespesaAdmEmpenhada: totalDespesaAdmEmpenhada,
  totalDespesaAdmLiquidada: totalDespesaAdmLiquidada,
  totalDespesaAdmPaga: totalDespesaAdmPaga,
  totalDespesaAdmRestos: totalDespesaAdmRestos,
  resultadoAdmAtualizada: resultadoAdmAtualizada,
  resultadoAdmEmpenhada: resultadoAdmEmpenhada,
  resultadoAdmLiquidada: resultadoAdmLiquidada,
  resultadoAdmPaga: resultadoAdmPaga,

  // QUADRO BENEFICIOS PREVIDENCIARIOS MANTIDOS PELO TESOURO
  contribuicaoServidoresAtualizada: contribuicaoServidoresAtualizada,
  demaisReceitasPrevidenciariasAtualizada: demaisReceitasPrevidenciariasAtualizada,
  totalReceitasTesouroAtualizada: totalReceitasTesouroAtualizada,
  contribuicaoServidoresRealizada: contribuicaoServidoresRealizada,
  demaisReceitasPrevidenciariasRealizada: demaisReceitasPrevidenciariasRealizada,
  totalReceitasTesouroRealizada: totalReceitasTesouroRealizada,
  aposentadoriaTesouroAtualizada: aposentadoriaTesouroAtualizada,
  aposentadoriaTesouroEmpenhada: aposentadoriaTesouroEmpenhada,
  aposentadoriaTesouroLiquidada: aposentadoriaTesouroLiquidada,
  aposentadoriaTesouroPaga: aposentadoriaTesouroPaga,
  aposentadoriaTesouroRestos: aposentadoriaTesouroRestos,
  pensoesTesouroAtualizada: pensoesTesouroAtualizada,
  pensoesTesouroEmpenhada: pensoesTesouroEmpenhada,
  pensoesTesouroLiquidada: pensoesTesouroLiquidada,
  pensoesTesouroPaga: pensoesTesouroPaga,
  pensoesTesouroRestos: pensoesTesouroRestos,
  outrasDespesasTesouroAtualizada: outrasDespesasTesouroAtualizada,
  outrasDespesasTesouroEmpenhada: outrasDespesasTesouroEmpenhada,
  outrasDespesasTesouroLiquidada: outrasDespesasTesouroLiquidada,
  outrasDespesasTesouroPaga: outrasDespesasTesouroPaga,
  outrasDespesasTesouroRestos: outrasDespesasTesouroRestos,
  totalDespesasTesouroAtualizada: totalDespesasTesouroAtualizada,
  totalDespesasTesouroEmpenhada: totalDespesasTesouroEmpenhada,
  totalDespesasTesouroLiquidada: totalDespesasTesouroLiquidada,
  totalDespesasTesouroPaga: totalDespesasTesouroPaga,
  totalDespesasTesouroRestos: totalDespesasTesouroRestos,
  resultadoTesouroAtualizada: resultadoTesouroAtualizada,
  resultadoTesouroEmpenhada: resultadoTesouroEmpenhada,
  resultadoTesouroLiquidada: resultadoTesouroLiquidada,
  resultadoTesouroPaga: resultadoTesouroPaga,
  listaReceitaAno: listaReceitaAno,
  listaReceitaAnoPF: listaReceitaAnoPF,
  listaDespesaAno: listaDespesaAno,
  listaDespesaLiquidada: listaDespesaLiquidada,
  listaDespesaPaga: listaDespesaPaga,
  listaDespesaAnoPF: listaDespesaAnoPF,
  listaDespesaAnoLiquidadaPF: listaDespesaAnoLiquidadaPF,
  listaDespesaAnoPagaPF: listaDespesaAnoPagaPF,
  listaDespesaAnoRestos: listaDespesaAnoRestos,
  listaDespesaAnoRestosPF: listaDespesaAnoRestosPF,
  listaAssinaturas: listaAssinaturas
]);

retornar fonte;