esquema = [
  /*PARAMETROS*/
  nomeEntidade : Esquema.caracter,
  emissao : Esquema.caracter,
  exercicio : Esquema.caracter,
  exercicioAnt : Esquema.caracter,
  periodoEmissao : Esquema.caracter,
  periodoEmissaoAux : Esquema.caracter,
  segregacao : Esquema.caracter,
  
  // NAO VIRA LISTA
  recursosArrecadadosExerciciosAnterioresRPPSPP : Esquema.numero,
  reservaOrcamentariaRPPSPP : Esquema.numero,
  planoAmortizacaoContribuicaoPatronalSuplementarPP : Esquema.numero,
  planoAmortizacaoAportesValoresPredefinidosPP : Esquema.numero,
  outrosAportesRPPSPP : Esquema.numero,
  recursosCoberturaDeficitFinanceiroPP : Esquema.numero,
  caixaEquivalentesCaixaPP : Esquema.numero,
  investimentosAplicacoesPP : Esquema.numero,
  outrosBensDireitosPP : Esquema.numero,
  caixaEquivalentesCaixaAnterioPP : Esquema.numero,
  investimentosAplicacoesAnterioPP : Esquema.numero,
  outrosBensDireitosAnteriorPP : Esquema.numero,
  recursosCoberturaInsuficienciaFinanceiraPF : Esquema.numero,
  recursosFormacaoReservaPF : Esquema.numero,

// QUADRO ADMINISTRAÇÃO - RPPS
  receitaAdmInicial : Esquema.numero,
  receitaAdmAtualizada : Esquema.numero,
  receitaAdmRealizada : Esquema.numero,
  receitaAdmRealizadaAnt : Esquema.numero,
  totalReceitaAdmInicial : Esquema.numero,
  totalReceitaAdmAtualizada : Esquema.numero,
  totalReceitaAdmRealizada : Esquema.numero,
  totalReceitaAdmRealizadaAnt : Esquema.numero,
  despesaCorrenteAdmInicial : Esquema.numero,
  despesaCorrenteAdmAtualizada : Esquema.numero,
  despesaCorrenteAdmEmpenhada : Esquema.numero,
  despesaCorrenteAdmEmpenhadaAnt : Esquema.numero,
  despesaCorrenteAdmLiquidada : Esquema.numero,
  despesaCorrenteAdmLiquidadaAnt : Esquema.numero,
  despesaCorrenteAdmRestos : Esquema.numero,
  despesaCorrenteAdmRestosAnt : Esquema.numero,
  despesaCapitalAdmInicial : Esquema.numero,
  despesaCapitalAdmAtualizada : Esquema.numero,
  despesaCapitalAdmEmpenhada : Esquema.numero,
  despesaCapitalAdmEmpenhadaAnt : Esquema.numero,
  despesaCapitalAdmLiquidada : Esquema.numero,
  despesaCapitalAdmLiquidadaAnt : Esquema.numero,
  despesaCapitalAdmRestos : Esquema.numero,
  despesaCapitalAdmRestosAnt : Esquema.numero,
  totalDespesaAdmInicial : Esquema.numero,
  totalDespesaAdmAtualizada : Esquema.numero,
  totalDespesaAdmEmpenhada : Esquema.numero,
  totalDespesaAdmEmpenhadaAnt : Esquema.numero,
  totalDespesaAdmLiquidada : Esquema.numero,
  totalDespesaAdmLiquidadaAnt : Esquema.numero,
  totalDespesaAdmRestos : Esquema.numero,
  totalDespesaAdmRestosAnt : Esquema.numero,
  resultadoAdmInicial : Esquema.numero,
  resultadoAdmAtualizada : Esquema.numero,
  resultadoAdmEmpenhada : Esquema.numero,
  resultadoAdmEmpenhadaAnt : Esquema.numero,
  resultadoAdmLiquidada : Esquema.numero,
  resultadoAdmLiquidadaAnt : Esquema.numero,
  
  //Lista Assinatura
  listaAssinaturas: Esquema.lista(Esquema.objeto([ nome : Esquema.caracter,
                                     cpf : Esquema.caracter,
                                     funcao : Esquema.caracter,
                                     complemento : Esquema.caracter ])),

    // COLUNA ANTERIORES    
  listaReceitaAnoAnterior: Esquema.lista(Esquema.objeto([ 
    totalReceitasCorrentesAnteriorPP : Esquema.numero,
    totalReceitaContribuicoesSeguradosAnteriorPP : Esquema.numero,
    seguradoCivilAnteriorPP : Esquema.numero,
    seguradoCivilAtivoAnteriorPP : Esquema.numero,
    seguradoCivilInativoAnteriorPP : Esquema.numero,
    seguradoCivilPensionistaAnteriorPP : Esquema.numero,
    seguradoMilitarAnteriorPP : Esquema.numero,
    seguradoMilitarAtivoAnteriorPP : Esquema.numero,
    seguradoMilitarInativoAnteriorPP : Esquema.numero,
    seguradoMilitarPensionistaAnteriorPP : Esquema.numero,
    totalReceitaContribuicoesPatronaisAnteriorPP : Esquema.numero,
    patronaisCivilAnteriorPP : Esquema.numero,
    patronaisCivilAtivoAnteriorPP : Esquema.numero,
    patronaisCivilInativoAnteriorPP : Esquema.numero,
    patronaisCivilPensionistaAnteriorPP : Esquema.numero,
    patronaisMilitarAnteriorPP : Esquema.numero,
    patronaisMilitarAtivoAnteriorPP : Esquema.numero,
    patronaisMilitarInativoAnteriorPP : Esquema.numero,
    patronaisMilitarPensionistaAnteriorPP : Esquema.numero,
    parcelamentoDebitosAnteriorPP : Esquema.numero,
    totalReceitasPatrimoniaisAnteriorPP : Esquema.numero,
    imobiliariasAnteriorPP : Esquema.numero,
    valoresImobiliariosAnteriorPP : Esquema.numero,
    outrasReceitasPatrimoniaisAnteriorPP : Esquema.numero,
    receitaServicosAnteriorPP : Esquema.numero,
    outrasReceitasCorrentesAnteriorPP : Esquema.numero,
    compensacaoDespesaPrevidenciariaAnteriorPP : Esquema.numero,
    aportesPeriodicosAnteriorPP : Esquema.numero,
    demaisReceitascorrentesAnteriorPP : Esquema.numero,
    totalReceitasCapitalAnteriorPP : Esquema.numero,
    alienacaoBensAnteriorPP : Esquema.numero,
    amortizacaoEmpestimosAnteriorPP : Esquema.numero,
    outrasReceitasCapitalAnteriorPP : Esquema.numero,
    totalReceitasPrevidenciariasAnteriorPP : Esquema.numero ])),
  
  //listaAnoAtualReceita
  listaReceitaAno: Esquema.lista(Esquema.objeto([ 
    seguradoCivilInicialPP : Esquema.numero,
    seguradoCivilAtivoInicialPP : Esquema.numero,
    seguradoCivilInativoInicialPP : Esquema.numero,
    seguradoCivilPensionistaInicialPP : Esquema.numero,
    seguradoMilitarInicialPP : Esquema.numero,
    seguradoMilitarAtivoInicialPP : Esquema.numero,
    seguradoMilitarInativoInicialPP : Esquema.numero,
    seguradoMilitarPensionistaInicialPP : Esquema.numero,
    patronaisCivilInicialPP : Esquema.numero,
    patronaisCivilAtivoInicialPP : Esquema.numero,
    patronaisCivilInativoInicialPP : Esquema.numero,
    patronaisCivilPensionistaInicialPP : Esquema.numero,
    patronaisMilitarInicialPP : Esquema.numero,
    patronaisMilitarAtivoInicialPP : Esquema.numero,
    patronaisMilitarInativoInicialPP : Esquema.numero,
    patronaisMilitarPensionistaInicialPP : Esquema.numero,
    parcelamentoDebitosInicialPP : Esquema.numero,
    // COLUNA INICIAL
    totalReceitasCorrentesInicialPP : Esquema.numero,
    totalReceitaContribuicoesSeguradosInicialPP : Esquema.numero,
    totalReceitaContribuicoesPatronaisInicialPP : Esquema.numero,   
    totalReceitasPatrimoniaisInicialPP : Esquema.numero,
    imobiliariasInicialPP : Esquema.numero,
    valoresImobiliariosInicialPP : Esquema.numero,
    outrasReceitasPatrimoniaisInicialPP : Esquema.numero,
    receitaServicosInicialPP : Esquema.numero,
    outrasReceitasCorrentesInicialPP : Esquema.numero,
    compensacaoDespesaPrevidenciariaInicialPP : Esquema.numero,
    aportesPeriodicosInicialPP : Esquema.numero,
    demaisReceitascorrentesInicialPP : Esquema.numero,
    totalReceitasCapitalInicialPP : Esquema.numero,
    alienacaoBensInicialPP : Esquema.numero,
    amortizacaoEmpestimosInicialPP : Esquema.numero,
    outrasReceitasCapitalInicialPP : Esquema.numero,
    totalReceitasPrevidenciariasInicialPP : Esquema.numero,    
    // COLUNA ATUALIZADO
    totalReceitasCorrentesAtualizadoPP : Esquema.numero,
    totalReceitaContribuicoesSeguradosAtualizadoPP : Esquema.numero,
    seguradoCivilAtualizadoPP : Esquema.numero,
    seguradoCivilAtivoAtualizadoPP : Esquema.numero,
    seguradoCivilInativoAtualizadoPP : Esquema.numero,
    seguradoCivilPensionistaAtualizadoPP : Esquema.numero,
    seguradoMilitarAtualizadoPP : Esquema.numero,
    seguradoMilitarAtivoAtualizadoPP : Esquema.numero,
    seguradoMilitarInativoAtualizadoPP : Esquema.numero,
    seguradoMilitarPensionistaAtualizadoPP : Esquema.numero,
    totalReceitaContribuicoesPatronaisAtualizadoPP : Esquema.numero,
    patronaisCivilAtualizadoPP : Esquema.numero,
    patronaisCivilAtivoAtualizadoPP : Esquema.numero,
    patronaisCivilInativoAtualizadoPP : Esquema.numero,
    patronaisCivilPensionistaAtualizadoPP : Esquema.numero,
    patronaisMilitarAtualizadoPP : Esquema.numero,
    patronaisMilitarAtivoAtualizadoPP : Esquema.numero,
    patronaisMilitarInativoAtualizadoPP : Esquema.numero,
    patronaisMilitarPensionistaAtualizadoPP : Esquema.numero,
    parcelamentoDebitosAtualizadoPP : Esquema.numero,
    totalReceitasPatrimoniaisAtualizadoPP : Esquema.numero,
    imobiliariasAtualizadoPP : Esquema.numero,
    valoresImobiliariosAtualizadoPP : Esquema.numero,
    outrasReceitasPatrimoniaisAtualizadoPP : Esquema.numero,
    receitaServicosAtualizadoPP : Esquema.numero,
    outrasReceitasCorrentesAtualizadoPP : Esquema.numero,
    compensacaoDespesaPrevidenciariaAtualizadoPP : Esquema.numero,
    aportesPeriodicosAtualizadoPP : Esquema.numero,
    demaisReceitascorrentesAtualizadoPP : Esquema.numero,
    totalReceitasCapitalAtualizadoPP : Esquema.numero,
    alienacaoBensAtualizadoPP : Esquema.numero,
    amortizacaoEmpestimosAtualizadoPP : Esquema.numero,
    outrasReceitasCapitalAtualizadoPP : Esquema.numero,
    totalReceitasPrevidenciariasAtualizadoPP : Esquema.numero,    
    // COLUNA REALIZADO
    totalReceitasCorrentesRealizadoPP : Esquema.numero,
    totalReceitaContribuicoesSeguradosRealizadoPP : Esquema.numero,
    seguradoCivilRealizadoPP : Esquema.numero,
    seguradoCivilAtivoRealizadoPP : Esquema.numero,
    seguradoCivilInativoRealizadoPP : Esquema.numero,
    seguradoCivilPensionistaRealizadoPP : Esquema.numero,
    seguradoMilitarRealizadoPP : Esquema.numero,
    seguradoMilitarAtivoRealizadoPP : Esquema.numero,
    seguradoMilitarInativoRealizadoPP : Esquema.numero,
    seguradoMilitarPensionistaRealizadoPP : Esquema.numero,
    totalReceitaContribuicoesPatronaisRealizadoPP : Esquema.numero,
    patronaisCivilRealizadoPP : Esquema.numero,
    patronaisCivilAtivoRealizadoPP : Esquema.numero,
    patronaisCivilInativoRealizadoPP : Esquema.numero,
    patronaisCivilPensionistaRealizadoPP : Esquema.numero,
    patronaisMilitarRealizadoPP : Esquema.numero,
    patronaisMilitarAtivoRealizadoPP : Esquema.numero,
    patronaisMilitarInativoRealizadoPP : Esquema.numero,
    patronaisMilitarPensionistaRealizadoPP : Esquema.numero,
    parcelamentoDebitosRealizadoPP : Esquema.numero,
    totalReceitasPatrimoniaisRealizadoPP : Esquema.numero,
    imobiliariasRealizadoPP : Esquema.numero,
    valoresImobiliariosRealizadoPP : Esquema.numero,
    outrasReceitasPatrimoniaisRealizadoPP : Esquema.numero,
    receitaServicosRealizadoPP : Esquema.numero,
    outrasReceitasCorrentesRealizadoPP : Esquema.numero,
    compensacaoDespesaPrevidenciariaRealizadoPP : Esquema.numero,
    aportesPeriodicosRealizadoPP : Esquema.numero,
    demaisReceitascorrentesRealizadoPP : Esquema.numero,
    totalReceitasCapitalRealizadoPP : Esquema.numero,
    alienacaoBensRealizadoPP : Esquema.numero,
    amortizacaoEmpestimosRealizadoPP : Esquema.numero,
    outrasReceitasCapitalRealizadoPP : Esquema.numero,
    totalReceitasPrevidenciariasRealizadoPP : Esquema.numero ])),
    
  listaReceitaAnoPF: Esquema.lista(Esquema.objeto([ // COLUNA INICIAL
    totalReceitasCorrentesInicialPF : Esquema.numero,
    totalReceitaContribuicoesSeguradosInicialPF : Esquema.numero,
    seguradoCivilInicialPF : Esquema.numero,
    seguradoCivilAtivoInicialPF : Esquema.numero,
    seguradoCivilInativoInicialPF : Esquema.numero,
    seguradoCivilPensionistaInicialPF : Esquema.numero,
    seguradoMilitarInicialPF : Esquema.numero,
    seguradoMilitarAtivoInicialPF : Esquema.numero,
    seguradoMilitarInativoInicialPF : Esquema.numero,
    seguradoMilitarPensionistaInicialPF : Esquema.numero,
    totalReceitaContribuicoesPatronaisInicialPF : Esquema.numero,
    patronaisCivilInicialPF : Esquema.numero,
    patronaisCivilAtivoInicialPF : Esquema.numero,
    patronaisCivilInativoInicialPF : Esquema.numero,
    patronaisCivilPensionistaInicialPF : Esquema.numero,
    patronaisMilitarInicialPF : Esquema.numero,
    patronaisMilitarAtivoInicialPF : Esquema.numero,
    patronaisMilitarInativoInicialPF : Esquema.numero,
    patronaisMilitarPensionistaInicialPF : Esquema.numero,
    parcelamentoDebitosInicialPF : Esquema.numero,
    totalReceitasPatrimoniaisInicialPF : Esquema.numero,
    imobiliariasInicialPF : Esquema.numero,
    valoresImobiliariosInicialPF : Esquema.numero,
    outrasReceitasPatrimoniaisInicialPF : Esquema.numero,
    receitaServicosInicialPF : Esquema.numero,
    outrasReceitasCorrentesInicialPF : Esquema.numero,
    compensacaoDespesaPrevidenciariaInicialPF : Esquema.numero,
    aportesPeriodicosInicialPF : Esquema.numero,
    demaisReceitascorrentesInicialPF : Esquema.numero,
    totalReceitasCapitalInicialPF : Esquema.numero,
    alienacaoBensInicialPF : Esquema.numero,
    amortizacaoEmpestimosInicialPF : Esquema.numero,
    outrasReceitasCapitalInicialPF : Esquema.numero,
    totalReceitasPrevidenciariasInicialPF : Esquema.numero,
    // COLUNA ATUALIZADO
    totalReceitasCorrentesAtualizadoPF : Esquema.numero,
    totalReceitaContribuicoesSeguradosAtualizadoPF : Esquema.numero,
    seguradoCivilAtualizadoPF : Esquema.numero,
    seguradoCivilAtivoAtualizadoPF : Esquema.numero,
    seguradoCivilInativoAtualizadoPF : Esquema.numero,
    seguradoCivilPensionistaAtualizadoPF : Esquema.numero,
    seguradoMilitarAtualizadoPF : Esquema.numero,
    seguradoMilitarAtivoAtualizadoPF : Esquema.numero,
    seguradoMilitarInativoAtualizadoPF : Esquema.numero,
    seguradoMilitarPensionistaAtualizadoPF : Esquema.numero,
    totalReceitaContribuicoesPatronaisAtualizadoPF : Esquema.numero,
    patronaisCivilAtualizadoPF : Esquema.numero,
    patronaisCivilAtivoAtualizadoPF : Esquema.numero,
    patronaisCivilInativoAtualizadoPF : Esquema.numero,
    patronaisCivilPensionistaAtualizadoPF : Esquema.numero,
    patronaisMilitarAtualizadoPF : Esquema.numero,
    patronaisMilitarAtivoAtualizadoPF : Esquema.numero,
    patronaisMilitarInativoAtualizadoPF : Esquema.numero,
    patronaisMilitarPensionistaAtualizadoPF : Esquema.numero,
    parcelamentoDebitosAtualizadoPF : Esquema.numero,
    totalReceitasPatrimoniaisAtualizadoPF : Esquema.numero,
    imobiliariasAtualizadoPF : Esquema.numero,
    valoresImobiliariosAtualizadoPF : Esquema.numero,
    outrasReceitasPatrimoniaisAtualizadoPF : Esquema.numero,
    receitaServicosAtualizadoPF : Esquema.numero,
    outrasReceitasCorrentesAtualizadoPF : Esquema.numero,
    compensacaoDespesaPrevidenciariaAtualizadoPF : Esquema.numero,
    aportesPeriodicosAtualizadoPF : Esquema.numero,
    demaisReceitascorrentesAtualizadoPF : Esquema.numero,
    totalReceitasCapitalAtualizadoPF : Esquema.numero,
    alienacaoBensAtualizadoPF : Esquema.numero,
    amortizacaoEmpestimosAtualizadoPF : Esquema.numero,
    outrasReceitasCapitalAtualizadoPF : Esquema.numero,
    totalReceitasPrevidenciariasAtualizadoPF : Esquema.numero,
    // COLUNA REALIZADO
    totalReceitasCorrentesRealizadoPF : Esquema.numero,
    totalReceitaContribuicoesSeguradosRealizadoPF : Esquema.numero,
    seguradoCivilRealizadoPF : Esquema.numero,
    seguradoCivilAtivoRealizadoPF : Esquema.numero,
    seguradoCivilInativoRealizadoPF : Esquema.numero,
    seguradoCivilPensionistaRealizadoPF : Esquema.numero,
    seguradoMilitarRealizadoPF : Esquema.numero,
    seguradoMilitarAtivoRealizadoPF : Esquema.numero,
    seguradoMilitarInativoRealizadoPF : Esquema.numero,
    seguradoMilitarPensionistaRealizadoPF : Esquema.numero,
    totalReceitaContribuicoesPatronaisRealizadoPF  : Esquema.numero,
    patronaisCivilRealizadoPF : Esquema.numero,
    patronaisCivilAtivoRealizadoPF : Esquema.numero,
    patronaisCivilInativoRealizadoPF : Esquema.numero,
    patronaisCivilPensionistaRealizadoPF : Esquema.numero,
    patronaisMilitarRealizadoPF : Esquema.numero,
    patronaisMilitarAtivoRealizadoPF : Esquema.numero,
    patronaisMilitarInativoRealizadoPF : Esquema.numero,
    patronaisMilitarPensionistaRealizadoPF : Esquema.numero,
    parcelamentoDebitosRealizadoPF : Esquema.numero,
    totalReceitasPatrimoniaisRealizadoPF : Esquema.numero,
    imobiliariasRealizadoPF : Esquema.numero,
    valoresImobiliariosRealizadoPF : Esquema.numero,
    outrasReceitasPatrimoniaisRealizadoPF : Esquema.numero,
    receitaServicosRealizadoPF : Esquema.numero,
    outrasReceitasCorrentesRealizadoPF : Esquema.numero,
    compensacaoDespesaPrevidenciariaRealizadoPF : Esquema.numero,
    aportesPeriodicosRealizadoPF : Esquema.numero,
    demaisReceitascorrentesRealizadoPF : Esquema.numero,
    totalReceitasCapitalRealizadoPF : Esquema.numero,
    alienacaoBensRealizadoPF : Esquema.numero,
    amortizacaoEmpestimosRealizadoPF : Esquema.numero,
    outrasReceitasCapitalRealizadoPF : Esquema.numero,
    totalReceitasPrevidenciariasRealizadoPF : Esquema.numero ])),
  
  listaDespesaAno: Esquema.lista(Esquema.objeto([ // COLUNA INICIAL
    beneficiosCivilInicialPP : Esquema.numero,
    aposentadoriasCivilInicialPP : Esquema.numero,
    pensoesCivilInicialPP : Esquema.numero,
    outrosBeneficiosCivilInicialPP : Esquema.numero,
    beneficiosMilitarInicialPP : Esquema.numero,
    reformasMilitarInicialPP : Esquema.numero,
    pensoesMilitarInicialPP : Esquema.numero,
    outrosBeneficiosMilitarInicialPP : Esquema.numero,
    outrasDespesasPrevidenciariasInicialPP : Esquema.numero,
    compensacaoDespPrevidenciariaInicialPP : Esquema.numero,
    demaisDespesasPrevidenciariasInicialPP : Esquema.numero,
    totalDespesasPrevidenciariasInicialPP : Esquema.numero,
    resultadoPrevidenciarioInicialPP : Esquema.numero,    
    // COLUNA ATUALIZADO
    beneficiosCivilAtualizadaPP : Esquema.numero,
    aposentadoriasCivilAtualizadaPP : Esquema.numero,
    pensoesCivilAtualizadaPP : Esquema.numero,
    outrosBeneficiosCivilAtualizadaPP : Esquema.numero,
    beneficiosMilitarAtualizadaPP : Esquema.numero,
    reformasMilitarAtualizadaPP : Esquema.numero,
    pensoesMilitarAtualizadaPP : Esquema.numero,
    outrosBeneficiosMilitarAtualizadaPP : Esquema.numero,
    outrasDespesasPrevidenciariasAtualizadaPP : Esquema.numero,
    compensacaoDespPrevidenciariaAtualizadaPP : Esquema.numero,
    demaisDespesasPrevidenciariaAtualizadaPP : Esquema.numero,
    totalDespesasPrevidenciariasAtualizadaPP : Esquema.numero,
    resultadoPrevidenciarioAtualizadaPP : Esquema.numero,    
    // COLUNA EMPENHADA 
    beneficiosCivilEmpenhadaPP : Esquema.numero,
    aposentadoriasCivilEmpenhadaPP : Esquema.numero,
    pensoesCivilEmpenhadaPP : Esquema.numero,
    outrosBeneficiosCivilEmpenhadaPP : Esquema.numero,
    beneficiosMilitarEmpenhadaPP : Esquema.numero,
    reformasMilitarEmpenhadaPP : Esquema.numero,
    pensoesMilitarEmpenhadaPP : Esquema.numero,
    outrosBeneficiosMilitarEmpenhadaPP : Esquema.numero,
    outrasDespesasPrevidenciariasEmpenhadaPP : Esquema.numero,
    compensacaoDespesaPrevidenciariaEmpenhadaPP : Esquema.numero,
    demaisDespesasPrevidenciariasEmpenhadaPP : Esquema.numero,
    totalDespesasPrevidenciariasEmpenhadaPP : Esquema.numero,
    resultadoPrevidenciarioEmpenhadaPP : Esquema.numero ])),
  
  listaDespesaLiquidada: Esquema.lista(Esquema.objeto([ // COLUNA LIQUIDADA 
    beneficiosCivilLiquidadaPP : Esquema.numero,
    aposentadoriasCivilLiquidadaPP : Esquema.numero,
    pensoesCivilLiquidadaPP : Esquema.numero,
    outrosBeneficiosCivilLiquidadaPP : Esquema.numero,
    beneficiosMilitarLiquidadaPP : Esquema.numero,
    reformasMilitarLiquidadaPP : Esquema.numero,
    pensoesMilitarLiquidadaPP : Esquema.numero,
    outrosBeneficiosMilitarLiquidadaPP : Esquema.numero,
    outrasDespesasPrevidenciariasLiquidadaPP : Esquema.numero,
    compensacaoDespesaPrevidenciariaLiquidadaPP : Esquema.numero,
    demaisDespesasPrevidenciariasLiquidadaPP : Esquema.numero,
    totalDespesasPrevidenciariasLiquidadaPP : Esquema.numero,
    resultadoPrevidenciarioLiquidadaPP : Esquema.numero ])), 
                                      
  listaDespesaAnoRestos: Esquema.lista(Esquema.objeto([ // COLUNA RESTOS
    beneficiosCivilRestosPP : Esquema.numero,
    aposentadoriasCivilRestosPP : Esquema.numero,
    pensoesCivilRestosPP : Esquema.numero,
    outrosBeneficiosCivilRestosPP : Esquema.numero,
    beneficiosMilitarRestosPP : Esquema.numero,
    reformasMilitarRestosPP : Esquema.numero,
    pensoesMilitarRestosPP : Esquema.numero,
    outrosBeneficiosMilitarRestosPP : Esquema.numero,
    outrasDespesasPrevidenciariasRestosPP : Esquema.numero,
    compensacaoDespesaPrevidenciariaRestosPP : Esquema.numero,
    demaisDespesasPrevidenciariasRestosPP : Esquema.numero,
    totalDespesasPrevidenciariasRestosPP : Esquema.numero,
    resultadoPrevidenciarioRestosPP : Esquema.numero ])),
  
  listaDespesaAnteriorEmpenhada: Esquema.lista(Esquema.objeto([ // COLUNA EMPENHADA ANTERIOR    
    beneficiosCivilEmpenhadaAntPP : Esquema.numero,
    aposentadoriasCivilEmpenhadaAntPP : Esquema.numero,
    pensoesCivilEmpenhadaAntPP : Esquema.numero,
    outrosBeneficiosCivilEmpenhadaAntPP : Esquema.numero,
    beneficiosMilitarEmpenhadaAntPP : Esquema.numero,
    reformasMilitarEmpenhadaAntPP : Esquema.numero,
    pensoesMilitarEmpenhadaAntPP : Esquema.numero,
    outrosBeneficiosMilitarEmpenhadaAntPP : Esquema.numero,
    outrasDespesasPrevidenciariasEmpenhadaAntPP : Esquema.numero,
    compensacaoDespesaPrevidenciariaEmpenhadaAntPP : Esquema.numero,
    demaisDespesasPrevidenciariasEmpenhadaAntPP : Esquema.numero,
    totalDespesasPrevidenciariasEmpenhadaAntPP : Esquema.numero,
    resultadoPrevidenciarioEmpenhadaAntPP : Esquema.numero ])),
  
  listaDespesaAnteriorLiquidada: Esquema.lista(Esquema.objeto([    
    // COLUNA LIQUIDADA ANTERIOR
    beneficiosCivilLiquidadaAntPP : Esquema.numero,
    aposentadoriasCivilLiquidadaAntPP : Esquema.numero,
    pensoesCivilLiquidadaAntPP : Esquema.numero,
    outrosBeneficiosCivilLiquidadaAntPP : Esquema.numero,
    beneficiosMilitarLiquidadaAntPP : Esquema.numero,
    reformasMilitarLiquidadaAntPP : Esquema.numero,
    pensoesMilitarLiquidadaAntPP : Esquema.numero,
    outrosBeneficiosMilitarLiquidadaAntPP : Esquema.numero,
    outrasDespesasPrevidenciariasLiquidadaAntPP : Esquema.numero,
    compensacaoDespesaPrevidenciariaLiquidadaAntPP : Esquema.numero,
    demaisDespesasPrevidenciariasLiquidadaAntPP : Esquema.numero,
    totalDespesasPrevidenciariasLiquidadaAntPP : Esquema.numero,
    resultadoPrevidenciarioLiquidadaAntPP : Esquema.numero ])),
  
  listaDespesaAnteriorRestos: Esquema.lista(Esquema.objeto([        
    // COLUNA RESTOS ANTERIOR   
    beneficiosCivilRestosAntPP : Esquema.numero,
    aposentadoriasCivilRestosAntPP : Esquema.numero,
    pensoesCivilRestosAntPP : Esquema.numero,
    outrosBeneficiosCivilRestosAntPP : Esquema.numero,
    beneficiosMilitarRestosAntPP : Esquema.numero,
    reformasMilitarRestosAntPP : Esquema.numero,
    pensoesMilitarRestosAntPP : Esquema.numero,
    outrosBeneficiosMilitarRestosAntPP : Esquema.numero,
    outrasDespesasPrevidenciariasRestosAntPP : Esquema.numero,
    compensacaoDespPrevidenciariaRestosAntPP : Esquema.numero,
    demaisDespesasPrevidenciariasRestosAntPP : Esquema.numero,
    totalDespesasPrevidenciariasRestosAntPP : Esquema.numero,
    resultadoPrevidenciarioRestosAntPP : Esquema.numero ])),
  
  listaDespesaAnteriorRestosPF: Esquema.lista(Esquema.objeto([      
    // COLUNA RESTOS ANTERIOR   
    beneficiosCivilRestosAntPF : Esquema.numero,
    aposentadoriasCivilRestosAntPF : Esquema.numero,
    pensoesCivilRestosAntPF : Esquema.numero,
    outrosBeneficiosCivilRestosAntPF : Esquema.numero,
    beneficiosMilitarRestosAntPF : Esquema.numero,
    reformasMilitarRestosAntPF : Esquema.numero,
    pensoesMilitarRestosAntPF : Esquema.numero,
    outrosBeneficiosMilitarRestosAntPF : Esquema.numero,
    outrasDespesasPrevidenciariasRestosAntPF : Esquema.numero,
    compensacaoDespesaPrevidenciariaRestosAntPF : Esquema.numero,
    demaisDespesasPrevidenciariasRestosAntPF : Esquema.numero,
    totalDespesasPrevidenciariasRestosAntPF : Esquema.numero,
    resultadoPrevidenciarioRestosAntPF : Esquema.numero ])),
  
  // Esquema para lista de Receitas do Plano Financeiro 
  listaReceitaAnoAnteriorPF: Esquema.lista(Esquema.objeto([    
    totalReceitasCorrentesAnteriorPF : Esquema.numero,
    totalReceitaContribuicoesSeguradosAnteriorPF : Esquema.numero,
    seguradoCivilAnteriorPF : Esquema.numero,
    seguradoCivilAtivoAnteriorPF : Esquema.numero,
    seguradoCivilInativoAnteriorPF : Esquema.numero,
    seguradoCivilPensionistaAnteriorPF : Esquema.numero,
    seguradoMilitarAnteriorPF : Esquema.numero,
    seguradoMilitarAtivoAnteriorPF : Esquema.numero,
    seguradoMilitarInativoAnteriorPF : Esquema.numero,
    seguradoMilitarPensionistaAnteriorPF : Esquema.numero,
    totalReceitaContribuicoesPatronaisAnteriorPF : Esquema.numero,
    patronaisCivilAnteriorPF : Esquema.numero,
    patronaisCivilAtivoAnteriorPF : Esquema.numero,
    patronaisCivilInativoAnteriorPF : Esquema.numero,
    patronaisCivilPensionistaAnteriorPF : Esquema.numero,
    patronaisMilitarAnteriorPF : Esquema.numero,
    patronaisMilitarAtivoAnteriorPF : Esquema.numero,
    patronaisMilitarInativoAnteriorPF : Esquema.numero,
    patronaisMilitarPensionistaAnteriorPF : Esquema.numero,
    parcelamentoDebitosAnteriorPF : Esquema.numero,
    totalReceitasPatrimoniaisAnteriorPF : Esquema.numero,
    imobiliariasAnteriorPF : Esquema.numero,
    valoresImobiliariosAnteriorPF : Esquema.numero,
    outrasReceitasPatrimoniaisAnteriorPF : Esquema.numero,
    receitaServicosAnteriorPF : Esquema.numero,
    outrasReceitasCorrentesAnteriorPF : Esquema.numero,
    compensacaoDespesaPrevidenciariaAnteriorPF : Esquema.numero,
    aportesPeriodicosAnteriorPF : Esquema.numero,
    demaisReceitascorrentesAnteriorPF : Esquema.numero,
    totalReceitasCapitalAnteriorPF : Esquema.numero,
    alienacaoBensAnteriorPF : Esquema.numero,
    amortizacaoEmpestimosAnteriorPF : Esquema.numero,
    outrasReceitasCapitalAnteriorPF : Esquema.numero,
    totalReceitasPrevidenciariasAnteriorPF : Esquema.numero ])),
  
  listaDespesaAnoPF: Esquema.lista(Esquema.objeto([
    // COLUNA INICIAL   
    beneficiosCivilInicialPF : Esquema.numero,
    aposentadoriasCivilInicialPF : Esquema.numero,
    pensoesCivilInicialPF : Esquema.numero,
    outrosBeneficiosCivilInicialPF : Esquema.numero,
    beneficiosMilitarInicialPF : Esquema.numero,
    reformasMilitarInicialPF : Esquema.numero,
    pensoesMilitarInicialPF : Esquema.numero,
    outrosBeneficiosMilitarInicialPF : Esquema.numero,
    outrasDespesasPrevidenciariasInicialPF : Esquema.numero,
    demaisDespesasPrevidenciariasInicialPF : Esquema.numero,
    totalDespesasPrevidenciariasInicialPF : Esquema.numero,
    resultadoPrevidenciarioInicialPF : Esquema.numero,
    compensacaoDespesaPrevidenciariaInicialPF: Esquema.numero,
    // COLUNA ATUALIZADO
    beneficiosCivilAtualizadaPF : Esquema.numero,
    aposentadoriasCivilAtualizadaPF : Esquema.numero,
    pensoesCivilAtualizadaPF : Esquema.numero,
    outrosBeneficiosCivilAtualizadaPF : Esquema.numero,
    beneficiosMilitarAtualizadaPF : Esquema.numero,
    reformasMilitarAtualizadaPF : Esquema.numero,
    pensoesMilitarAtualizadaPF : Esquema.numero,
    outrosBeneficiosMilitarAtualizadaPF : Esquema.numero,
    outrasDespesasPrevidenciariasAtualizadaPF : Esquema.numero,
    compensacaoDespesaPrevidenciariaAtualizadaPF : Esquema.numero,
    demaisDespesasPrevidenciariasAtualizadaPF : Esquema.numero,
    totalDespesasPrevidenciariasAtualizadaPF : Esquema.numero,
    resultadoPrevidenciarioAtualizadaPF : Esquema.numero,
    compensacaoDespesaPrevidenciariaAtualizadaPF : Esquema.numero,
    // COLUNA EMPENHADA 
    beneficiosCivilEmpenhadaPF : Esquema.numero,
    aposentadoriasCivilEmpenhadaPF : Esquema.numero,
    pensoesCivilEmpenhadaPF : Esquema.numero,
    outrosBeneficiosCivilEmpenhadaPF : Esquema.numero,
    beneficiosMilitarEmpenhadaPF : Esquema.numero,
    reformasMilitarEmpenhadaPF : Esquema.numero,
    pensoesMilitarEmpenhadaPF : Esquema.numero,
    outrosBeneficiosMilitarEmpenhadaPF : Esquema.numero,
    outrasDespesasPrevidenciariasEmpenhadaPF : Esquema.numero,
    demaisDespesasPrevidenciariasEmpenhadaPF : Esquema.numero,
    totalDespesasPrevidenciariasEmpenhadaPF : Esquema.numero,
    resultadoPrevidenciarioEmpenhadaPF : Esquema.numero,
    compensacaoDespesaPrevidenciariaEmpenhadaPF : Esquema.numero ])),
  
  listaDespesaAnteriorEmpenhadaPF: Esquema.lista(Esquema.objeto([    
    // COLUNA EMPENHADA ANTERIOR
    beneficiosCivilEmpenhadaAntPF : Esquema.numero,
    aposentadoriasCivilEmpenhadaAntPF : Esquema.numero,
    pensoesCivilEmpenhadaAntPF : Esquema.numero,
    outrosBeneficiosCivilEmpenhadaAntPF : Esquema.numero,
    beneficiosMilitarEmpenhadaAntPF : Esquema.numero,
    reformasMilitarEmpenhadaAntPF : Esquema.numero,
    pensoesMilitarEmpenhadaAntPF : Esquema.numero,
    outrosBeneficiosMilitarEmpenhadaAntPF : Esquema.numero,
    outrasDespesasPrevidenciariasEmpenhadaAntPF : Esquema.numero,
    compensacaoDespesaPrevidenciariaEmpenhadaAntPF : Esquema.numero,
    demaisDespesasPrevidenciariasEmpenhadaAntPF : Esquema.numero,
    totalDespesasPrevidenciariasEmpenhadaAntPF : Esquema.numero,
    resultadoPrevidenciarioEmpenhadaAntPF : Esquema.numero ])),
  
  listaDespesaAnteriorLiquidadaPF: Esquema.lista(Esquema.objeto([
    // COLUNA LIQUIDADA ANTERIOR    
    beneficiosCivilLiquidadaAntPF : Esquema.numero,
    aposentadoriasCivilLiquidadaAntPF : Esquema.numero,
    pensoesCivilLiquidadaAntPF : Esquema.numero,
    outrosBeneficiosCivilLiquidadaAntPF : Esquema.numero,
    beneficiosMilitarLiquidadaAntPF : Esquema.numero,
    reformasMilitarLiquidadaAntPF : Esquema.numero,
    pensoesMilitarLiquidadaAntPF : Esquema.numero,
    outrosBeneficiosMilitarLiquidadaAntPF : Esquema.numero,
    outrasDespesasPrevidenciariasLiquidadaAntPF : Esquema.numero,
    demaisDespesasPrevidenciariasLiquidadaAntPF : Esquema.numero,
    totalDespesasPrevidenciariasLiquidadaAntPF : Esquema.numero,
    resultadoPrevidenciarioLiquidadaAntPF : Esquema.numero,
    compensacaoDespesaPrevidenciariaLiquidadaAntPF : Esquema.numero ])),
  
  listaDespesaAnoLiquidadaPF: Esquema.lista(Esquema.objeto([  
    // COLUNA LIQUIDADA 
    beneficiosCivilLiquidadaPF : Esquema.numero,
    aposentadoriasCivilLiquidadaPF : Esquema.numero,
    pensoesCivilLiquidadaPF : Esquema.numero,
    outrosBeneficiosCivilLiquidadaPF : Esquema.numero,
    beneficiosMilitarLiquidadaPF : Esquema.numero,
    reformasMilitarLiquidadaPF : Esquema.numero,
    pensoesMilitarLiquidadaPF : Esquema.numero,
    outrosBeneficiosMilitarLiquidadaPF : Esquema.numero,
    outrasDespesasPrevidenciariasLiquidadaPF : Esquema.numero,
    compensacaoDespesaPrevidenciariaLiquidadaPF : Esquema.numero,
    demaisDespesasPrevidenciariasLiquidadaPF : Esquema.numero,
    totalDespesasPrevidenciariasLiquidadaPF : Esquema.numero,
    resultadoPrevidenciarioLiquidadaPF : Esquema.numero ])),  
  
  listaDespesaAnoRestosPF: Esquema.lista(Esquema.objeto([    
    // COLUNA RESTOS     
    beneficiosCivilRestosPF : Esquema.numero,
    aposentadoriasCivilRestosPF : Esquema.numero,
    pensoesCivilRestosPF : Esquema.numero,
    outrosBeneficiosCivilRestosPF : Esquema.numero,
    beneficiosMilitarRestosPF : Esquema.numero,
    reformasMilitarRestosPF : Esquema.numero,
    pensoesMilitarRestosPF : Esquema.numero,
    outrosBeneficiosMilitarRestosPF : Esquema.numero,
    outrasDespesasPrevidenciariasRestosPF : Esquema.numero,
    compensacaoDespesaPrevidenciariaRestosPF : Esquema.numero,
    demaisDespesasPrevidenciariasRestosPF : Esquema.numero,
    totalDespesasPrevidenciariasRestosPF : Esquema.numero,
    resultadoPrevidenciarioRestosPF : Esquema.numero ]))  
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
//periodo = Integer.valueOf(periodo);
segregacao = parametros.segregacao.selecionado.valor;
assinatura = parametros.assinatura?.valor?:nulo;

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

/* DECLARACAO DE FONTE DINAMICA E IMPORTACAO DO COMPONENTE */
fonte = Dados.dinamico.v2.novo(esquema);

fonteAnexo4 = importar "componente_rreo_anexo4_2020";

listaAnexo4 = fonteAnexo4.anexo4rreo(exercicio: exercicio, emissao: emissao, periodo: periodo, listaEntidade: listaEntidade, consolidado: consolidado, segregacao: segregacao, assinatura: assinatura, mostraLog: mostraLog);

/* Listas que representam os quadros do relatórios */
listaAssinaturas =[];
listaReceitaAno = [];
listaReceitaAnoPF = [];
listaReceitaAnoAnterior = [];
listaReceitaAnoAnteriorPF = [];
listaDespesaAno = [];
listaDespesaLiquidada = [];
listaDespesaAnoPF = [];
listaDespesaAnoLiquidadaPF = [];
listaDespesaAnteriorEmpenhada= [];
listaDespesaAnteriorLiquidada= [];
listaDespesaAnteriorRestos= [];
listaDespesaAnteriorEmpenhadaPF= [];
listaDespesaAnteriorLiquidadaPF= [];
listaDespesaAnteriorRestosPF= [];
listaDespesaAnoRestosPF = [];

percorrer (listaAnexo4){ item ->
  //imprimir item;
  nomeEntidade = item.nomeEntidade;
  exercicio = item.exercicio;
  exercicioAnt = item.exercicioAnt;
  emissao = item.emissao;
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
  caixaEquivalentesCaixaAnterioPP = item.caixaEquivalentesCaixaAnterioPP;
  investimentosAplicacoesAnterioPP = item.investimentosAplicacoesAnterioPP;
  outrosBensDireitosAnteriorPP = item.outrosBensDireitosAnteriorPP;  
  recursosCoberturaInsuficienciaFinanceiraPF = item.recursosCoberturaInsuficienciaFinanceiraPF;
  recursosFormacaoReservaPF = item.recursosFormacaoReservaPF;
// QUADRO ADMINISTRAÇÃO - RPPS
  receitaAdmInicial = item.receitaAdmInicial ? item.receitaAdmInicial : 0.0;
  receitaAdmAtualizada = item.receitaAdmAtualizada ? item.receitaAdmAtualizada : 0.0;
  receitaAdmRealizada = item.receitaAdmRealizada ? item.receitaAdmRealizada : 0.0;
  receitaAdmRealizadaAnt = item.receitaAdmRealizadaAnt ? item.receitaAdmRealizadaAnt : 0.0;
  totalReceitaAdmInicial = item.totalReceitaAdmInicial ? item.totalReceitaAdmInicial : 0.0;
  totalReceitaAdmAtualizada = item.totalReceitaAdmAtualizada ? item.totalReceitaAdmAtualizada : 0.0;
  totalReceitaAdmRealizada = item.totalReceitaAdmRealizada ? item.totalReceitaAdmRealizada : 0.0;
  totalReceitaAdmRealizadaAnt = item.totalReceitaAdmRealizadaAnt ? item.totalReceitaAdmRealizadaAnt : 0.0;
  despesaCorrenteAdmInicial = item.despesaCorrenteAdmInicial ? item.despesaCorrenteAdmInicial : 0.0;
  despesaCorrenteAdmAtualizada = item.despesaCorrenteAdmAtualizada ? item.despesaCorrenteAdmAtualizada : 0.0;
  despesaCorrenteAdmEmpenhada = item.despesaCorrenteAdmEmpenhada ? item.despesaCorrenteAdmEmpenhada : 0.0;
  despesaCorrenteAdmEmpenhadaAnt = item.despesaCorrenteAdmEmpenhadaAnt ? item.despesaCorrenteAdmEmpenhadaAnt : 0.0;
  despesaCorrenteAdmLiquidada = item.despesaCorrenteAdmLiquidada ? item.despesaCorrenteAdmLiquidada : 0.0;
  despesaCorrenteAdmLiquidadaAnt = item.despesaCorrenteAdmLiquidadaAnt ? item.despesaCorrenteAdmLiquidadaAnt : 0.0;
  despesaCorrenteAdmRestos = item.despesaCorrenteAdmRestos ? item.despesaCorrenteAdmRestos : 0.0;
  despesaCorrenteAdmRestosAnt = item.despesaCorrenteAdmRestosAnt ? item.despesaCorrenteAdmRestosAnt : 0.0;
  despesaCapitalAdmInicial = item.despesaCapitalAdmInicial ? item.despesaCapitalAdmInicial : 0.0;
  despesaCapitalAdmAtualizada = item.despesaCapitalAdmAtualizada ? item.despesaCapitalAdmAtualizada : 0.0;
  despesaCapitalAdmEmpenhada = item.despesaCapitalAdmEmpenhada ? item.despesaCapitalAdmEmpenhada : 0.0;
  despesaCapitalAdmEmpenhadaAnt = item.despesaCapitalAdmEmpenhadaAnt ? item.despesaCapitalAdmEmpenhadaAnt : 0.0;
  despesaCapitalAdmLiquidada = item.despesaCapitalAdmLiquidada ? item.despesaCapitalAdmLiquidada : 0.0;
  despesaCapitalAdmLiquidadaAnt = item.despesaCapitalAdmLiquidadaAnt ? item.despesaCapitalAdmLiquidadaAnt : 0.0;
  despesaCapitalAdmRestos = item.despesaCapitalAdmRestos ? item.despesaCapitalAdmRestos : 0.0;
  despesaCapitalAdmRestosAnt = item.despesaCapitalAdmRestosAnt ? item.despesaCapitalAdmRestosAnt : 0.0;
  totalDespesaAdmInicial = item.totalDespesaAdmInicial ? item.totalDespesaAdmInicial : 0.0;
  totalDespesaAdmAtualizada = item.totalDespesaAdmAtualizada ? item.totalDespesaAdmAtualizada : 0.0;
  totalDespesaAdmEmpenhada = item.totalDespesaAdmEmpenhada ? item.totalDespesaAdmEmpenhada : 0.0;
  totalDespesaAdmEmpenhadaAnt = item.totalDespesaAdmEmpenhadaAnt ? item.totalDespesaAdmEmpenhadaAnt : 0.0;
  totalDespesaAdmLiquidada = item.totalDespesaAdmLiquidada ? item.totalDespesaAdmLiquidada : 0.0;
  totalDespesaAdmLiquidadaAnt = item.totalDespesaAdmLiquidadaAnt ? item.totalDespesaAdmLiquidadaAnt : 0.0;
  totalDespesaAdmRestos = item.totalDespesaAdmRestos ? item.totalDespesaAdmRestos : 0.0;
  totalDespesaAdmRestosAnt = item.totalDespesaAdmRestosAnt ? item.totalDespesaAdmRestosAnt : 0.0;
  resultadoAdmInicial = item.resultadoAdmInicial ? item.resultadoAdmInicial : 0.0;
  resultadoAdmAtualizada = item.resultadoAdmAtualizada ? item.resultadoAdmAtualizada : 0.0;
  resultadoAdmEmpenhada = item.resultadoAdmEmpenhada ? item.resultadoAdmEmpenhada : 0.0;
  resultadoAdmEmpenhadaAnt = item.resultadoAdmEmpenhadaAnt ? item.resultadoAdmEmpenhadaAnt : 0.0;
  resultadoAdmLiquidada = item.resultadoAdmLiquidada ? item.resultadoAdmLiquidada : 0.0;
  resultadoAdmLiquidadaAnt = item.resultadoAdmLiquidadaAnt ? item.resultadoAdmLiquidadaAnt : 0.0;

  listaAssinaturas = item.listaAssinaturas;  
  listaReceitaAno  = item.listaReceitaAno;
  listaReceitaAnoPF = item.listaReceitaAnoPF;
  listaReceitaAnoAnterior = item.listaReceitaAnoAnterior;
  listaReceitaAnoAnteriorPF = item.listaReceitaAnoAnteriorPF;
  listaDespesaAno = item.listaDespesaAno;
  listaDespesaLiquidada = item.listaDespesaLiquidada;
  listaDespesaAnoPF = item.listaDespesaAnoPF;
  listaDespesaAnoLiquidadaPF = item.listaDespesaAnoLiquidadaPF;
  listaDespesaAnteriorEmpenhada= item.listaDespesaAnteriorEmpenhada;
  listaDespesaAnteriorLiquidada= item.listaDespesaAnteriorLiquidada;
  listaDespesaAnteriorRestos= item.listaDespesaAnteriorRestos;
  listaDespesaAnteriorEmpenhadaPF= item.listaDespesaAnteriorEmpenhadaPF;
  listaDespesaAnteriorLiquidadaPF= item.listaDespesaAnteriorLiquidadaPF;
  listaDespesaAnteriorRestosPF= item.listaDespesaAnteriorRestosPF;
  listaDespesaAnoRestos = item.listaDespesaAnoRestos;
  listaDespesaAnoRestosPF = item.listaDespesaAnoRestosPF;
}

fonte.inserirLinha([
  /*PARAMETROS*/
  nomeEntidade : nomeEntidade,
  emissao : emissao,
  exercicio : exercicio,
  exercicioAnt : exercicioAnt,
  periodoEmissao : periodoEmissao,
  periodoEmissaoAux : periodoEmissaoAux,
  segregacao : segregacao,
  
  // NAO VIRA LISTA
  recursosArrecadadosExerciciosAnterioresRPPSPP : recursosArrecadadosExerciciosAnterioresRPPSPP,
  reservaOrcamentariaRPPSPP : reservaOrcamentariaRPPSPP,
  planoAmortizacaoContribuicaoPatronalSuplementarPP : planoAmortizacaoContribuicaoPatronalSuplementarPP,
  planoAmortizacaoAportesValoresPredefinidosPP : planoAmortizacaoAportesValoresPredefinidosPP,
  outrosAportesRPPSPP : outrosAportesRPPSPP,
  recursosCoberturaDeficitFinanceiroPP : recursosCoberturaDeficitFinanceiroPP,
  caixaEquivalentesCaixaPP : caixaEquivalentesCaixaPP,
  investimentosAplicacoesPP : investimentosAplicacoesPP,
  outrosBensDireitosPP : outrosBensDireitosPP,
  caixaEquivalentesCaixaAnterioPP : caixaEquivalentesCaixaAnterioPP,
  investimentosAplicacoesAnterioPP : investimentosAplicacoesAnterioPP,
  outrosBensDireitosAnteriorPP : outrosBensDireitosAnteriorPP,  
  recursosCoberturaInsuficienciaFinanceiraPF : recursosCoberturaInsuficienciaFinanceiraPF,
  recursosFormacaoReservaPF : recursosFormacaoReservaPF,
  
// QUADRO ADMINISTRAÇÃO - RPPS
  receitaAdmInicial: receitaAdmInicial,
  receitaAdmAtualizada: receitaAdmAtualizada,
  receitaAdmRealizada: receitaAdmRealizada,
  receitaAdmRealizadaAnt: receitaAdmRealizadaAnt,
  totalReceitaAdmInicial: totalReceitaAdmInicial,
  totalReceitaAdmAtualizada: totalReceitaAdmAtualizada,
  totalReceitaAdmRealizada: totalReceitaAdmRealizada,
  totalReceitaAdmRealizadaAnt: totalReceitaAdmRealizadaAnt,
  despesaCorrenteAdmInicial: despesaCorrenteAdmInicial,
  despesaCorrenteAdmAtualizada: despesaCorrenteAdmAtualizada,
  despesaCorrenteAdmEmpenhada: despesaCorrenteAdmEmpenhada,
  despesaCorrenteAdmEmpenhadaAnt: despesaCorrenteAdmEmpenhadaAnt,
  despesaCorrenteAdmLiquidada: despesaCorrenteAdmLiquidada,
  despesaCorrenteAdmLiquidadaAnt: despesaCorrenteAdmLiquidadaAnt,
  despesaCorrenteAdmRestos: despesaCorrenteAdmRestos,
  despesaCorrenteAdmRestosAnt: despesaCorrenteAdmRestosAnt,
  despesaCapitalAdmInicial: despesaCapitalAdmInicial,
  despesaCapitalAdmAtualizada: despesaCapitalAdmAtualizada,
  despesaCapitalAdmEmpenhada: despesaCapitalAdmEmpenhada,
  despesaCapitalAdmEmpenhadaAnt: despesaCapitalAdmEmpenhadaAnt,
  despesaCapitalAdmLiquidada: despesaCapitalAdmLiquidada,
  despesaCapitalAdmLiquidadaAnt: despesaCapitalAdmLiquidadaAnt,
  despesaCapitalAdmRestos: despesaCapitalAdmRestos,
  despesaCapitalAdmRestosAnt: despesaCapitalAdmRestosAnt,
  totalDespesaAdmInicial: totalDespesaAdmInicial,
  totalDespesaAdmAtualizada: totalDespesaAdmAtualizada,
  totalDespesaAdmEmpenhada: totalDespesaAdmEmpenhada,
  totalDespesaAdmEmpenhadaAnt: totalDespesaAdmEmpenhadaAnt,
  totalDespesaAdmLiquidada: totalDespesaAdmLiquidada,
  totalDespesaAdmLiquidadaAnt: totalDespesaAdmLiquidadaAnt,
  totalDespesaAdmRestos: totalDespesaAdmRestos,
  totalDespesaAdmRestosAnt: totalDespesaAdmRestosAnt,
  resultadoAdmInicial: resultadoAdmInicial,
  resultadoAdmAtualizada: resultadoAdmAtualizada,
  resultadoAdmEmpenhada: resultadoAdmEmpenhada,
  resultadoAdmEmpenhadaAnt: resultadoAdmEmpenhadaAnt,
  resultadoAdmLiquidada: resultadoAdmLiquidada,
  resultadoAdmLiquidadaAnt: resultadoAdmLiquidadaAnt,

  listaAssinaturas: listaAssinaturas,
  listaReceitaAno: listaReceitaAno,
  listaReceitaAnoAnterior: listaReceitaAnoAnterior,
  listaReceitaAnoPF: listaReceitaAnoPF,
  listaReceitaAnoAnteriorPF:listaReceitaAnoAnteriorPF,
  listaDespesaAno: listaDespesaAno,
  listaDespesaLiquidada: listaDespesaLiquidada,
  listaDespesaAnoPF: listaDespesaAnoPF,
  listaDespesaAnoLiquidadaPF: listaDespesaAnoLiquidadaPF,
  listaDespesaAnteriorEmpenhada:listaDespesaAnteriorEmpenhada,
  listaDespesaAnteriorLiquidada:listaDespesaAnteriorLiquidada,
  listaDespesaAnteriorRestos:listaDespesaAnteriorRestos,
  listaDespesaAnteriorEmpenhadaPF:listaDespesaAnteriorEmpenhadaPF,
  listaDespesaAnteriorLiquidadaPF:listaDespesaAnteriorLiquidadaPF,
  listaDespesaAnteriorRestosPF:listaDespesaAnteriorRestosPF,
  listaDespesaAnoRestos: listaDespesaAnoRestos,
  listaDespesaAnoRestosPF: listaDespesaAnoRestosPF
]);

retornar fonte;