utilitarios = importar "utilitarios_contabil_cloud";

/*Parametros do Relatório*/
exercicio = parametros.exercicio.valor;
consolidado = parametros.consolidado?.selecionado?.valor?:nulo;
entidadesLista = parametros.entidade?.valor?:nulo;
emissao = parametros.emissao.selecionado.valor;
periodo = parametros.periodo.valor;
assinatura = parametros.assinatura?.valor?:nulo;
ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

listaEntidade = [];
// pré defininndo as entidades conforme os parâmetros
fonteEntidades = Dados.contabilidade.v1.entidades;
camposEntidades = "id"
criterioEntidades = "";

if(consolidado == "N"){
  if(entidadesLista == nulo){
	criterioEntidades = "id > 0"
  }else{
    criterioEntidades = "id in ($entidadesLista)"
  }
}else{
	criterioEntidades = "id > 0"
}

criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                      						 false, 
       										 ordemAcertividadeAssinatura,
                                             criterioRegex)	

percorrer(fonteEntidades.busca(campos: camposEntidades,
							   criterio: criterioEntidades)){ e ->
       listaEntidade << e.id
  }

/*IMPORTAÇÃO DE COMPONENTES*/
componente = importar "componente_rgf_anexo2_2025";
Dadoscomponente = componente.listaQuadroRelCompleto(consolidado: consolidado, listaEntidade: listaEntidade, exercicio: exercicio, emissao: emissao, periodo: periodo, assinatura: assinatura, mostraLog: mostraLog);

percorrer(Dadoscomponente){ Dadoscomponente ->
        nomesEntidades = Dadoscomponente.nomesEntidades;
		periodoDescricao = Dadoscomponente.periodoDescricao;
		periodoCabecalho = Dadoscomponente.periodoCabecalho;
		dividaMobiliariaQ1 = Dadoscomponente.dividaMobiliariaQ1;
		dividaMobiliariaQ2 = Dadoscomponente.dividaMobiliariaQ2;
		dividaMobiliariaQ3 = Dadoscomponente.dividaMobiliariaQ3;
		dividaContratualEmprestimosInternosQ1 = Dadoscomponente.dividaContratualEmprestimosInternosQ1;
		dividaContratualEmprestimosInternosQ2 = Dadoscomponente.dividaContratualEmprestimosInternosQ2;
		dividaContratualEmprestimosInternosQ3 = Dadoscomponente.dividaContratualEmprestimosInternosQ3;
		dividaContratualEmprestimosExternoQ1 = Dadoscomponente.dividaContratualEmprestimosExternoQ1;
		dividaContratualEmprestimosExternoQ2 = Dadoscomponente.dividaContratualEmprestimosExternoQ2;
		dividaContratualEmprestimosExternoQ3 = Dadoscomponente.dividaContratualEmprestimosExternoQ3;
		reestruturacaoDividaEstadosMunicipiosQ1 = Dadoscomponente.reestruturacaoDividaEstadosMunicipiosQ1;
		reestruturacaoDividaEstadosMunicipiosQ2 = Dadoscomponente.reestruturacaoDividaEstadosMunicipiosQ2;
		reestruturacaoDividaEstadosMunicipiosQ3 = Dadoscomponente.reestruturacaoDividaEstadosMunicipiosQ3;
		financiamentosInternosQ1 = Dadoscomponente.financiamentosInternosQ1;
		financiamentosInternosQ2 = Dadoscomponente.financiamentosInternosQ2;
		financiamentosInternosQ3 = Dadoscomponente.financiamentosInternosQ3;
		financiamentosExternoQ1 = Dadoscomponente.financiamentosExternoQ1;
		financiamentosExternoQ2 = Dadoscomponente.financiamentosExternoQ2;
		financiamentosExternoQ3 = Dadoscomponente.financiamentosExternoQ3;
		parcelamentoDividaTributosQ1 = Dadoscomponente.parcelamentoDividaTributosQ1;
		parcelamentoDividaTributosQ2 = Dadoscomponente.parcelamentoDividaTributosQ2;
		parcelamentoDividaTributosQ3 = Dadoscomponente.parcelamentoDividaTributosQ3;
		parcelamentoDividaContribuicoesPrevidenciariasQ1 = Dadoscomponente.parcelamentoDividaContribuicoesPrevidenciariasQ1;
		parcelamentoDividaContribuicoesPrevidenciariasQ2 = Dadoscomponente.parcelamentoDividaContribuicoesPrevidenciariasQ2;
		parcelamentoDividaContribuicoesPrevidenciariasQ3 = Dadoscomponente.parcelamentoDividaContribuicoesPrevidenciariasQ3;
		parcelamentoDividaDemaisContribuicoesSociaisQ1 = Dadoscomponente.parcelamentoDividaDemaisContribuicoesSociaisQ1;
		parcelamentoDividaDemaisContribuicoesSociaisQ2 = Dadoscomponente.parcelamentoDividaDemaisContribuicoesSociaisQ2;
		parcelamentoDividaDemaisContribuicoesSociaisQ3 = Dadoscomponente.parcelamentoDividaDemaisContribuicoesSociaisQ3;
		parcelamentoDividaFGTSQ1 = Dadoscomponente.parcelamentoDividaFGTSQ1;
		parcelamentoDividaFGTSQ2 = Dadoscomponente.parcelamentoDividaFGTSQ2;
		parcelamentoDividaFGTSQ3 = Dadoscomponente.parcelamentoDividaFGTSQ3;
		parcelamentoDividaInstituicaoNaoFinanceiraQ1 = Dadoscomponente.parcelamentoDividaInstituicaoNaoFinanceiraQ1;
		parcelamentoDividaInstituicaoNaoFinanceiraQ2 = Dadoscomponente.parcelamentoDividaInstituicaoNaoFinanceiraQ2;
		parcelamentoDividaInstituicaoNaoFinanceiraQ3 = Dadoscomponente.parcelamentoDividaInstituicaoNaoFinanceiraQ3;
		demaisDividasContratuaisQ1 = Dadoscomponente.demaisDividasContratuaisQ1;
		demaisDividasContratuaisQ2 = Dadoscomponente.demaisDividasContratuaisQ2;
		demaisDividasContratuaisQ3 = Dadoscomponente.demaisDividasContratuaisQ3;
		precatoriosPosteriores05052000VencidosNaoPagosQ1 = Dadoscomponente.precatoriosPosteriores05052000VencidosNaoPagosQ1;
		precatoriosPosteriores05052000VencidosNaoPagosQ2 = Dadoscomponente.precatoriosPosteriores05052000VencidosNaoPagosQ2;
		precatoriosPosteriores05052000VencidosNaoPagosQ3 = Dadoscomponente.precatoriosPosteriores05052000VencidosNaoPagosQ3;
		outrasDividasQ1 = Dadoscomponente.outrasDividasQ1;
		outrasDividasQ2 = Dadoscomponente.outrasDividasQ2;
		outrasDividasQ3 = Dadoscomponente.outrasDividasQ3;
		precatoriosAnteriores05052000Q1 = Dadoscomponente.precatoriosAnteriores05052000Q1;
		precatoriosAnteriores05052000Q2 = Dadoscomponente.precatoriosAnteriores05052000Q2;
		precatoriosAnteriores05052000Q3 = Dadoscomponente.precatoriosAnteriores05052000Q3;
		precatoriosPosteriores05052000NaoIncluidasQ1 = Dadoscomponente.precatoriosPosteriores05052000NaoIncluidasQ1;
		precatoriosPosteriores05052000NaoIncluidasQ2 = Dadoscomponente.precatoriosPosteriores05052000NaoIncluidasQ2;
		precatoriosPosteriores05052000NaoIncluidasQ3 = Dadoscomponente.precatoriosPosteriores05052000NaoIncluidasQ3;
		valorDisponibilidadeCaixaBrutaQ1 = Dadoscomponente.valorDisponibilidadeCaixaBrutaQ1;
		valorDisponibilidadeCaixaBrutaQ2 = Dadoscomponente.valorDisponibilidadeCaixaBrutaQ2;
		valorDisponibilidadeCaixaBrutaQ3 = Dadoscomponente.valorDisponibilidadeCaixaBrutaQ3;
		restosPagarProcessadosQ1 = Dadoscomponente.restosPagarProcessadosQ1;
		restosPagarProcessadosQ2 = Dadoscomponente.restosPagarProcessadosQ2;
		restosPagarProcessadosQ3 = Dadoscomponente.restosPagarProcessadosQ3;
		antecipacoesReceitaOrcamentariaQ1 = Dadoscomponente.antecipacoesReceitaOrcamentariaQ1;
		antecipacoesReceitaOrcamentariaQ2 = Dadoscomponente.antecipacoesReceitaOrcamentariaQ2;
		antecipacoesReceitaOrcamentariaQ3 = Dadoscomponente.antecipacoesReceitaOrcamentariaQ3;
		demaisHavaresFinanceirosQ1 = Dadoscomponente.demaisHavaresFinanceirosQ1;
		demaisHavaresFinanceirosQ2 = Dadoscomponente.demaisHavaresFinanceirosQ2;
		demaisHavaresFinanceirosQ3 = Dadoscomponente.demaisHavaresFinanceirosQ3;
		passivoAtuarialQ1 = Dadoscomponente.passivoAtuarialQ1;
		passivoAtuarialQ2 = Dadoscomponente.passivoAtuarialQ2;
		passivoAtuarialQ3 = Dadoscomponente.passivoAtuarialQ3;
		restosNaosProcessadosQ1 = Dadoscomponente.restosNaosProcessadosQ1;
		restosNaosProcessadosQ2 = Dadoscomponente.restosNaosProcessadosQ2;
		restosNaosProcessadosQ3 = Dadoscomponente.restosNaosProcessadosQ3;
		dividaContratualEmprestimosInternosQ1 = Dadoscomponente.dividaContratualEmprestimosInternosQ1;
		dividaContratualEmprestimosInternosQ2 = Dadoscomponente.dividaContratualEmprestimosInternosQ2;
		dividaContratualEmprestimosInternosQ3 = Dadoscomponente.dividaContratualEmprestimosInternosQ3;
		emprestimosInternosExternosQ1 = Dadoscomponente.emprestimosInternosExternosQ1;
		emprestimosInternosExternosQ2 = Dadoscomponente.emprestimosInternosExternosQ2;
		emprestimosInternosExternosQ3 = Dadoscomponente.emprestimosInternosExternosQ3;
		financiamentosExternoInternoQ1 = Dadoscomponente.financiamentosExternoInternoQ1;
		financiamentosExternoInternoQ2 = Dadoscomponente.financiamentosExternoInternoQ2;
		financiamentosExternoInternoQ3 = Dadoscomponente.financiamentosExternoInternoQ3;
		parcelamentoRenegociacaoDividaQ1 = Dadoscomponente.parcelamentoRenegociacaoDividaQ1;
		parcelamentoRenegociacaoDividaQ2 = Dadoscomponente.parcelamentoRenegociacaoDividaQ2;
		parcelamentoRenegociacaoDividaQ3 = Dadoscomponente.parcelamentoRenegociacaoDividaQ3;
		dividaContratualQ1 = Dadoscomponente.dividaContratualQ1;
		dividaContratualQ2 = Dadoscomponente.dividaContratualQ2;
		dividaContratualQ3 = Dadoscomponente.dividaContratualQ3;
		dividaConsolidadaQ1 = Dadoscomponente.dividaConsolidadaQ1;
		dividaConsolidadaQ2 = Dadoscomponente.dividaConsolidadaQ2;
		dividaConsolidadaQ3 = Dadoscomponente.dividaConsolidadaQ3;
		disponibilidadeCaixaQ1 = Dadoscomponente.disponibilidadeCaixaQ1;
		disponibilidadeCaixaQ2 = Dadoscomponente.disponibilidadeCaixaQ2;
		disponibilidadeCaixaQ3 = Dadoscomponente.disponibilidadeCaixaQ3;
		deducoesIIQ1 = Dadoscomponente.deducoesIIQ1;
		deducoesIIQ2 = Dadoscomponente.deducoesIIQ2;
		deducoesIIQ3 = Dadoscomponente.deducoesIIQ3;
		dividaMobiliariaAnosAnteriores = Dadoscomponente.dividaMobiliariaAnosAnteriores;
		dividaContratualEmprestimosInternosAnosAnteriores = Dadoscomponente.dividaContratualEmprestimosInternosAnosAnteriores;
		dividaContratualEmprestimosExternoAnosAnteriores = Dadoscomponente.dividaContratualEmprestimosExternoAnosAnteriores;
		reestruturacaoDividaEstadosMunicipiosAnosAnteriores = Dadoscomponente.reestruturacaoDividaEstadosMunicipiosAnosAnteriores;
		financiamentosInternosAnosAnteriores = Dadoscomponente.financiamentosInternosAnosAnteriores;
		financiamentosExternoAnosAnteriores = Dadoscomponente.financiamentosExternoAnosAnteriores;
		parcelamentoDividaTributosAnosAnteriores = Dadoscomponente.parcelamentoDividaTributosAnosAnteriores;
		parcelamentoDividaContribuicoesPrevidenciariasAnosAnteriores = Dadoscomponente.parcelamentoDividaContribuicoesPrevidenciariasAnosAnteriores;
		parcelamentoDividaDemaisContribuicoesSociaisAnosAnteriores = Dadoscomponente.parcelamentoDividaDemaisContribuicoesSociaisAnosAnteriores;
		parcelamentoDividaFGTSAnosAnteriores = Dadoscomponente.parcelamentoDividaFGTSAnosAnteriores;
		parcelamentoDividaInstituicaoNaoFinanceiraAnosAnteriores = Dadoscomponente.parcelamentoDividaInstituicaoNaoFinanceiraAnosAnteriores;
		demaisDividasContratuaisAnosAnteriores = Dadoscomponente.demaisDividasContratuaisAnosAnteriores;
		precatoriosPosteriores05052000VencidosNaoPagosAnosAnteriores = Dadoscomponente.precatoriosPosteriores05052000VencidosNaoPagosAnosAnteriores;
		outrasDividasAnosAnteriores = Dadoscomponente.outrasDividasAnosAnteriores;
		precatoriosAnteriores05052000AnosAnteriores = Dadoscomponente.precatoriosAnteriores05052000AnosAnteriores;
		precatoriosPosteriores05052000NaoIncluidasAnosAnteriores = Dadoscomponente.precatoriosPosteriores05052000NaoIncluidasAnosAnteriores;
		valorDisponibilidadeCaixaBrutaAnosAnteriores = Dadoscomponente.valorDisponibilidadeCaixaBrutaAnosAnteriores;
		restosPagarProcessadosAnosAnteriores = Dadoscomponente.restosPagarProcessadosAnosAnteriores;
		antecipacoesReceitaOrcamentariaAnosAnteriores = Dadoscomponente.antecipacoesReceitaOrcamentariaAnosAnteriores;
		demaisHavaresFinanceirosAnosAnteriores = Dadoscomponente.demaisHavaresFinanceirosAnosAnteriores;
		passivoAtuarialAnosAnteriores = Dadoscomponente.passivoAtuarialAnosAnteriores;
		restosNaosProcessadosAnosAnteriores = Dadoscomponente.restosNaosProcessadosAnosAnteriores;
		dividaContratualEmprestimosInternosAnosAnteriores = Dadoscomponente.dividaContratualEmprestimosInternosAnosAnteriores;
		receitaCorrenteLiquidaAnosAnteriores = Dadoscomponente.receitaCorrenteLiquidaAnosAnteriores;
		emprestimosInternosExternosAnosAnteriores = Dadoscomponente.emprestimosInternosExternosAnosAnteriores;
		financiamentosExternoInternoAnosAnteriores = Dadoscomponente.financiamentosExternoInternoAnosAnteriores;
		parcelamentoRenegociacaoDividaAnosAnteriores = Dadoscomponente.parcelamentoRenegociacaoDividaAnosAnteriores;
		dividaContratualAnosAnteriores = Dadoscomponente.dividaContratualAnosAnteriores;
		dividaConsolidadaAnosAnteriores = Dadoscomponente.dividaConsolidadaAnosAnteriores;
		disponibilidadeCaixaAnosAnteriores = Dadoscomponente.disponibilidadeCaixaAnosAnteriores;
		deducoesIIAnosAnteriores = Dadoscomponente.deducoesIIAnosAnteriores;
		apropriacaoDepositosJuridiciaisAnosAnteriores = Dadoscomponente.apropriacaoDepositosJuridiciaisAnosAnteriores;
		dividaContratualPPP = Dadoscomponente.dividaContratualPPP;
		dividaConsolidadaLiquidaQ1 = Dadoscomponente.dividaConsolidadaLiquidaQ1;
		dividaConsolidadaLiquidaQ2 = Dadoscomponente.dividaConsolidadaLiquidaQ2;
		dividaConsolidadaLiquidaQ3 = Dadoscomponente.dividaConsolidadaLiquidaQ3;
		dividaConsolidadaLiquidaAnosAnteriores = Dadoscomponente.dividaConsolidadaLiquidaAnosAnteriores;
		apropriacaoDepositosJuridiciaisQ1 = Dadoscomponente.apropriacaoDepositosJuridiciaisQ1;
		apropriacaoDepositosJuridiciaisQ2 = Dadoscomponente.apropriacaoDepositosJuridiciaisQ2;
		apropriacaoDepositosJuridiciaisQ3 = Dadoscomponente.apropriacaoDepositosJuridiciaisQ3;
		dividaContratualPPPQ1 = Dadoscomponente.dividaContratualPPPQ1;
		dividaContratualPPPQ2 = Dadoscomponente.dividaContratualPPPQ2;
		dividaContratualPPPQ3 = Dadoscomponente.dividaContratualPPPQ3;
		receitaCorrenteLiquidaAnosAnteriores = Dadoscomponente.receitaCorrenteLiquidaAnosAnteriores;
		receitaCorrenteLiquidaAnosAnteriores120 = Dadoscomponente.receitaCorrenteLiquidaAnosAnteriores120;
		receitaCorrenteLiquidaAnosAnteriores108 = Dadoscomponente.receitaCorrenteLiquidaAnosAnteriores108;
		percentualDCsobreRCLAnosAnterioresI = Dadoscomponente.percentualDCsobreRCLAnosAnterioresI;
		percentualDCsobreRCLAnosAnterioresIII = Dadoscomponente.percentualDCsobreRCLAnosAnterioresIII;		
		totalRCLExercicioQ1 = Dadoscomponente.totalRCLExercicioQ1;
		totalRCLExercicioQ2 = Dadoscomponente.totalRCLExercicioQ2;
		totalRCLExercicioQ3 = Dadoscomponente.totalRCLExercicioQ3;
		totalRCLExercicio120Q1 = Dadoscomponente.totalRCLExercicio120Q1;
		totalRCLExercicio120Q2 = Dadoscomponente.totalRCLExercicio120Q2;
		totalRCLExercicio120Q3 = Dadoscomponente.totalRCLExercicio120Q3;
		totalRCLExercicio108Q1 = Dadoscomponente.totalRCLExercicio108Q1;
		totalRCLExercicio108Q2 = Dadoscomponente.totalRCLExercicio108Q2;
		totalRCLExercicio108Q3 = Dadoscomponente.totalRCLExercicio108Q3;
  		valorTransfObrigatoriasIndividuaisAnt = Dadoscomponente.valorTransfObrigatoriasIndividuaisAnt;
        valorRCLAjustadacalculoEndividamentoAnt = Dadoscomponente.valorRCLAjustadacalculoEndividamentoAnt;
        valorTransfObrigatoriaIndividuaisQ1 = Dadoscomponente.valorTransfObrigatoriaIndividuaisQ1;
        valorReceitaCorrenteLiquidaAjustadaQ1 = Dadoscomponente.valorReceitaCorrenteLiquidaAjustadaQ1;
  		valorTransfObrigatoriaIndividuaisQ2 = Dadoscomponente.valorTransfObrigatoriaIndividuaisQ2;
        valorReceitaCorrenteLiquidaAjustadaQ2 = Dadoscomponente.valorReceitaCorrenteLiquidaAjustadaQ2;
        valorTransfObrigatoriaIndividuaisQ3 = Dadoscomponente.valorTransfObrigatoriaIndividuaisQ3;
        valorReceitaCorrenteLiquidaAjustadaQ3 = Dadoscomponente.valorReceitaCorrenteLiquidaAjustadaQ3;
		percentualDCsobreRCLIQ1 = Dadoscomponente.percentualDCsobreRCLIQ1;
		percentualDCsobreRCLIIIQ1 = Dadoscomponente.percentualDCsobreRCLIIIQ1;
		percentualDCsobreRCLIQ2 = Dadoscomponente.percentualDCsobreRCLIQ2;
		percentualDCsobreRCLIIIQ2 = Dadoscomponente.percentualDCsobreRCLIIIQ2;
		percentualDCsobreRCLIQ3 = Dadoscomponente.percentualDCsobreRCLIQ3;
		percentualDCsobreRCLIIIQ3 = Dadoscomponente.percentualDCsobreRCLIIIQ3;
		depositosRestituivesValoresVinculadosAnteriores = Dadoscomponente.depositosRestituivesValoresVinculadosAnteriores;
		depositosRestituivesValoresVinculadosQ1 = Dadoscomponente.depositosRestituivesValoresVinculadosQ1;
		depositosRestituivesValoresVinculadosQ2 = Dadoscomponente.depositosRestituivesValoresVinculadosQ2;
		depositosRestituivesValoresVinculadosQ3 = Dadoscomponente.depositosRestituivesValoresVinculadosQ3;
}

// MONTANDO O ESQUEMA DA FONTE DINAMICA
camposDinamicos = [
    nomesEntidades: Esquema.caracter,
	periodoDescricao: Esquema.caracter,
    periodoCabecalho: Esquema.caracter,
  	dividaMobiliariaQ1: Esquema.numero,
	dividaMobiliariaQ2: Esquema.numero,
	dividaMobiliariaQ3: Esquema.numero,
	dividaContratualEmprestimosInternosQ1: Esquema.numero,
	dividaContratualEmprestimosInternosQ2: Esquema.numero,
	dividaContratualEmprestimosInternosQ3: Esquema.numero,
	dividaContratualEmprestimosExternoQ1: Esquema.numero,
	dividaContratualEmprestimosExternoQ2: Esquema.numero,
	dividaContratualEmprestimosExternoQ3: Esquema.numero,
	reestruturacaoDividaEstadosMunicipiosQ1: Esquema.numero,
	reestruturacaoDividaEstadosMunicipiosQ2: Esquema.numero,
	reestruturacaoDividaEstadosMunicipiosQ3: Esquema.numero,
	financiamentosInternosQ1: Esquema.numero,
	financiamentosInternosQ2: Esquema.numero,
	financiamentosInternosQ3: Esquema.numero,
	financiamentosExternoQ1: Esquema.numero,
	financiamentosExternoQ2: Esquema.numero,
	financiamentosExternoQ3: Esquema.numero,
	parcelamentoDividaTributosQ1: Esquema.numero,
	parcelamentoDividaTributosQ2: Esquema.numero,
	parcelamentoDividaTributosQ3: Esquema.numero,
	parcelamentoDividaContribuicoesPrevidenciariasQ1: Esquema.numero,
	parcelamentoDividaContribuicoesPrevidenciariasQ2: Esquema.numero,
	parcelamentoDividaContribuicoesPrevidenciariasQ3: Esquema.numero,
	parcelamentoDividaDemaisContribuicoesSociaisQ1: Esquema.numero,
	parcelamentoDividaDemaisContribuicoesSociaisQ2: Esquema.numero,
	parcelamentoDividaDemaisContribuicoesSociaisQ3: Esquema.numero,
	parcelamentoDividaFGTSQ1: Esquema.numero,
	parcelamentoDividaFGTSQ2: Esquema.numero,
	parcelamentoDividaFGTSQ3: Esquema.numero,
	parcelamentoDividaInstituicaoNaoFinanceiraQ1: Esquema.numero,
	parcelamentoDividaInstituicaoNaoFinanceiraQ2: Esquema.numero,
	parcelamentoDividaInstituicaoNaoFinanceiraQ3: Esquema.numero,
	demaisDividasContratuaisQ1: Esquema.numero,
	demaisDividasContratuaisQ2: Esquema.numero,
	demaisDividasContratuaisQ3: Esquema.numero,
	precatoriosPosteriores05052000VencidosNaoPagosQ1: Esquema.numero,
	precatoriosPosteriores05052000VencidosNaoPagosQ2: Esquema.numero,
	precatoriosPosteriores05052000VencidosNaoPagosQ3: Esquema.numero,
	outrasDividasQ1: Esquema.numero,
	outrasDividasQ2: Esquema.numero,
	outrasDividasQ3: Esquema.numero,
	precatoriosAnteriores05052000Q1: Esquema.numero,
	precatoriosAnteriores05052000Q2: Esquema.numero,
	precatoriosAnteriores05052000Q3: Esquema.numero,
	precatoriosPosteriores05052000NaoIncluidasQ1: Esquema.numero,
	precatoriosPosteriores05052000NaoIncluidasQ2: Esquema.numero,
	precatoriosPosteriores05052000NaoIncluidasQ3: Esquema.numero,
	valorDisponibilidadeCaixaBrutaQ1: Esquema.numero,
	valorDisponibilidadeCaixaBrutaQ2: Esquema.numero,
	valorDisponibilidadeCaixaBrutaQ3: Esquema.numero,
	restosPagarProcessadosQ1: Esquema.numero,
	restosPagarProcessadosQ2: Esquema.numero,
	restosPagarProcessadosQ3: Esquema.numero,
	antecipacoesReceitaOrcamentariaQ1: Esquema.numero,
	antecipacoesReceitaOrcamentariaQ2: Esquema.numero,
	antecipacoesReceitaOrcamentariaQ3: Esquema.numero,
	demaisHavaresFinanceirosQ1: Esquema.numero,
	demaisHavaresFinanceirosQ2: Esquema.numero,
	demaisHavaresFinanceirosQ3: Esquema.numero,
	passivoAtuarialQ1: Esquema.numero,
	passivoAtuarialQ2: Esquema.numero,
	passivoAtuarialQ3: Esquema.numero,
	restosNaosProcessadosQ1: Esquema.numero,
	restosNaosProcessadosQ2: Esquema.numero,
	restosNaosProcessadosQ3: Esquema.numero,
	dividaContratualEmprestimosInternosQ1: Esquema.numero,
	dividaContratualEmprestimosInternosQ2: Esquema.numero,
	dividaContratualEmprestimosInternosQ3: Esquema.numero,
	emprestimosInternosExternosQ1: Esquema.numero,
	emprestimosInternosExternosQ2: Esquema.numero,
	emprestimosInternosExternosQ3: Esquema.numero,
	financiamentosExternoInternoQ1: Esquema.numero,
	financiamentosExternoInternoQ2: Esquema.numero,
	financiamentosExternoInternoQ3: Esquema.numero,
	parcelamentoRenegociacaoDividaQ1: Esquema.numero,
	parcelamentoRenegociacaoDividaQ2: Esquema.numero,
	parcelamentoRenegociacaoDividaQ3: Esquema.numero,
	dividaContratualQ1: Esquema.numero,
	dividaContratualQ2: Esquema.numero,
	dividaContratualQ3: Esquema.numero,
	dividaConsolidadaQ1: Esquema.numero,
	dividaConsolidadaQ2: Esquema.numero,
	dividaConsolidadaQ3: Esquema.numero,
	disponibilidadeCaixaQ1: Esquema.numero,
	disponibilidadeCaixaQ2: Esquema.numero,
	disponibilidadeCaixaQ3: Esquema.numero,
	deducoesIIQ1: Esquema.numero,
	deducoesIIQ2: Esquema.numero,
	deducoesIIQ3: Esquema.numero,
	dividaMobiliariaAnosAnteriores: Esquema.numero,
	dividaContratualEmprestimosInternosAnosAnteriores: Esquema.numero,
	dividaContratualEmprestimosExternoAnosAnteriores: Esquema.numero,
	reestruturacaoDividaEstadosMunicipiosAnosAnteriores: Esquema.numero,
	financiamentosInternosAnosAnteriores: Esquema.numero,
	financiamentosExternoAnosAnteriores: Esquema.numero,
	parcelamentoDividaTributosAnosAnteriores: Esquema.numero,
	parcelamentoDividaContribuicoesPrevidenciariasAnosAnteriores: Esquema.numero,
	parcelamentoDividaDemaisContribuicoesSociaisAnosAnteriores: Esquema.numero,
	parcelamentoDividaFGTSAnosAnteriores: Esquema.numero,
	parcelamentoDividaInstituicaoNaoFinanceiraAnosAnteriores: Esquema.numero,
	demaisDividasContratuaisAnosAnteriores: Esquema.numero,
	precatoriosPosteriores05052000VencidosNaoPagosAnosAnteriores: Esquema.numero,
	outrasDividasAnosAnteriores: Esquema.numero,
	precatoriosAnteriores05052000AnosAnteriores: Esquema.numero,
	precatoriosPosteriores05052000NaoIncluidasAnosAnteriores: Esquema.numero,
	valorDisponibilidadeCaixaBrutaAnosAnteriores: Esquema.numero,
	restosPagarProcessadosAnosAnteriores: Esquema.numero,
	antecipacoesReceitaOrcamentariaAnosAnteriores: Esquema.numero,
	demaisHavaresFinanceirosAnosAnteriores: Esquema.numero,
	passivoAtuarialAnosAnteriores: Esquema.numero,
	restosNaosProcessadosAnosAnteriores: Esquema.numero,
	dividaContratualEmprestimosInternosAnosAnteriores: Esquema.numero,
	receitaCorrenteLiquidaAnosAnteriores: Esquema.numero,
	emprestimosInternosExternosAnosAnteriores: Esquema.numero,
	financiamentosExternoInternoAnosAnteriores: Esquema.numero,
	parcelamentoRenegociacaoDividaAnosAnteriores: Esquema.numero,
	dividaContratualAnosAnteriores:  Esquema.numero,
	dividaConsolidadaAnosAnteriores: Esquema.numero,
	disponibilidadeCaixaAnosAnteriores: Esquema.numero,
	deducoesIIAnosAnteriores: Esquema.numero,
	apropriacaoDepositosJuridiciaisAnosAnteriores: Esquema.numero,
	dividaContratualPPP: Esquema.numero,
	dividaConsolidadaLiquidaQ1: Esquema.numero,
	dividaConsolidadaLiquidaQ2: Esquema.numero,
	dividaConsolidadaLiquidaQ3: Esquema.numero,
	dividaConsolidadaLiquidaAnosAnteriores: Esquema.numero,
	apropriacaoDepositosJuridiciaisQ1: Esquema.numero,
	apropriacaoDepositosJuridiciaisQ2: Esquema.numero,
	apropriacaoDepositosJuridiciaisQ3: Esquema.numero,
	dividaContratualPPPQ1: Esquema.numero,
	dividaContratualPPPQ2: Esquema.numero,
	dividaContratualPPPQ3: Esquema.numero,
	receitaCorrenteLiquidaAnosAnteriores: Esquema.numero,
	receitaCorrenteLiquidaAnosAnteriores120: Esquema.numero,
	receitaCorrenteLiquidaAnosAnteriores108: Esquema.numero,
	percentualDCsobreRCLAnosAnterioresI: Esquema.numero,
	percentualDCsobreRCLAnosAnterioresIII: Esquema.numero,
	totalRCLExercicioQ1: Esquema.numero,
	totalRCLExercicioQ2: Esquema.numero,
	totalRCLExercicioQ3: Esquema.numero,
	totalRCLExercicio120Q1: Esquema.numero,
	totalRCLExercicio120Q2: Esquema.numero,
	totalRCLExercicio120Q3: Esquema.numero,
	totalRCLExercicio108Q1: Esquema.numero,
	totalRCLExercicio108Q2: Esquema.numero,
	totalRCLExercicio108Q3: Esquema.numero,
  	valorTransfObrigatoriasIndividuaisAnt: Esquema.numero,
    valorRCLAjustadacalculoEndividamentoAnt: Esquema.numero,
    valorTransfObrigatoriaIndividuaisQ1: Esquema.numero,
    valorReceitaCorrenteLiquidaAjustadaQ1: Esquema.numero,
  	valorTransfObrigatoriaIndividuaisQ2: Esquema.numero,
    valorReceitaCorrenteLiquidaAjustadaQ2: Esquema.numero,
    valorTransfObrigatoriaIndividuaisQ3: Esquema.numero,
    valorReceitaCorrenteLiquidaAjustadaQ3: Esquema.numero,
	percentualDCsobreRCLIQ1: Esquema.numero,
	percentualDCsobreRCLIIIQ1: Esquema.numero,
	percentualDCsobreRCLIQ2: Esquema.numero,
	percentualDCsobreRCLIIIQ2: Esquema.numero,
	percentualDCsobreRCLIQ3: Esquema.numero,
	percentualDCsobreRCLIIIQ3: Esquema.numero,
	depositosRestituivesValoresVinculadosAnteriores: Esquema.numero,
	depositosRestituivesValoresVinculadosQ1: Esquema.numero,
	depositosRestituivesValoresVinculadosQ2: Esquema.numero,
	depositosRestituivesValoresVinculadosQ3: Esquema.numero,
    listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
            						   cpf: Esquema.caracter,
							           funcao: Esquema.caracter,
							           complemento: Esquema.caracter ])
    ];

fonte = Dados.dinamico.v2.novo(camposDinamicos);

  fonte.inserirLinha([
    nomesEntidades: nomesEntidades,
    periodoDescricao: periodoDescricao,
    periodoCabecalho: periodoCabecalho,
	dividaMobiliariaQ1: dividaMobiliariaQ1,
    dividaMobiliariaQ2: dividaMobiliariaQ2,
    dividaMobiliariaQ3: dividaMobiliariaQ3,
    dividaContratualEmprestimosInternosQ1: dividaContratualEmprestimosInternosQ1,
    dividaContratualEmprestimosInternosQ2: dividaContratualEmprestimosInternosQ2,
    dividaContratualEmprestimosInternosQ3: dividaContratualEmprestimosInternosQ3,
    dividaContratualEmprestimosExternoQ1: dividaContratualEmprestimosExternoQ1,
    dividaContratualEmprestimosExternoQ2: dividaContratualEmprestimosExternoQ2,
    dividaContratualEmprestimosExternoQ3: dividaContratualEmprestimosExternoQ3,
    reestruturacaoDividaEstadosMunicipiosQ1: reestruturacaoDividaEstadosMunicipiosQ1,
    reestruturacaoDividaEstadosMunicipiosQ2: reestruturacaoDividaEstadosMunicipiosQ2,
    reestruturacaoDividaEstadosMunicipiosQ3: reestruturacaoDividaEstadosMunicipiosQ3,
    financiamentosInternosQ1: financiamentosInternosQ1,
    financiamentosInternosQ2: financiamentosInternosQ2,
    financiamentosInternosQ3: financiamentosInternosQ3,
    financiamentosExternoQ1: financiamentosExternoQ1,
    financiamentosExternoQ2: financiamentosExternoQ2,
    financiamentosExternoQ3: financiamentosExternoQ3,
    parcelamentoDividaTributosQ1: parcelamentoDividaTributosQ1,
    parcelamentoDividaTributosQ2: parcelamentoDividaTributosQ2,
    parcelamentoDividaTributosQ3: parcelamentoDividaTributosQ3,
    parcelamentoDividaContribuicoesPrevidenciariasQ1: parcelamentoDividaContribuicoesPrevidenciariasQ1,
    parcelamentoDividaContribuicoesPrevidenciariasQ2: parcelamentoDividaContribuicoesPrevidenciariasQ2,
    parcelamentoDividaContribuicoesPrevidenciariasQ3: parcelamentoDividaContribuicoesPrevidenciariasQ3,
    parcelamentoDividaDemaisContribuicoesSociaisQ1: parcelamentoDividaDemaisContribuicoesSociaisQ1,
    parcelamentoDividaDemaisContribuicoesSociaisQ2: parcelamentoDividaDemaisContribuicoesSociaisQ2,
    parcelamentoDividaDemaisContribuicoesSociaisQ3: parcelamentoDividaDemaisContribuicoesSociaisQ3,
    parcelamentoDividaFGTSQ1: parcelamentoDividaFGTSQ1,
    parcelamentoDividaFGTSQ2: parcelamentoDividaFGTSQ2,
    parcelamentoDividaFGTSQ3: parcelamentoDividaFGTSQ3,
    parcelamentoDividaInstituicaoNaoFinanceiraQ1: parcelamentoDividaInstituicaoNaoFinanceiraQ1,
    parcelamentoDividaInstituicaoNaoFinanceiraQ2: parcelamentoDividaInstituicaoNaoFinanceiraQ2,
    parcelamentoDividaInstituicaoNaoFinanceiraQ3: parcelamentoDividaInstituicaoNaoFinanceiraQ3,
    demaisDividasContratuaisQ1: demaisDividasContratuaisQ1,
    demaisDividasContratuaisQ2: demaisDividasContratuaisQ2,
    demaisDividasContratuaisQ3: demaisDividasContratuaisQ3,
    precatoriosPosteriores05052000VencidosNaoPagosQ1: precatoriosPosteriores05052000VencidosNaoPagosQ1,
    precatoriosPosteriores05052000VencidosNaoPagosQ2: precatoriosPosteriores05052000VencidosNaoPagosQ2,
    precatoriosPosteriores05052000VencidosNaoPagosQ3: precatoriosPosteriores05052000VencidosNaoPagosQ3,
    outrasDividasQ1: outrasDividasQ1,
    outrasDividasQ2: outrasDividasQ2,
    outrasDividasQ3: outrasDividasQ3,
    precatoriosAnteriores05052000Q1: precatoriosAnteriores05052000Q1,
    precatoriosAnteriores05052000Q2: precatoriosAnteriores05052000Q2,
    precatoriosAnteriores05052000Q3: precatoriosAnteriores05052000Q3,
    precatoriosPosteriores05052000NaoIncluidasQ1: precatoriosPosteriores05052000NaoIncluidasQ1,
    precatoriosPosteriores05052000NaoIncluidasQ2: precatoriosPosteriores05052000NaoIncluidasQ2,
    precatoriosPosteriores05052000NaoIncluidasQ3: precatoriosPosteriores05052000NaoIncluidasQ3,
    valorDisponibilidadeCaixaBrutaQ1: valorDisponibilidadeCaixaBrutaQ1,
    valorDisponibilidadeCaixaBrutaQ2: valorDisponibilidadeCaixaBrutaQ2,
    valorDisponibilidadeCaixaBrutaQ3: valorDisponibilidadeCaixaBrutaQ3,
    restosPagarProcessadosQ1: restosPagarProcessadosQ1,
    restosPagarProcessadosQ2: restosPagarProcessadosQ2,
    restosPagarProcessadosQ3: restosPagarProcessadosQ3,
    antecipacoesReceitaOrcamentariaQ1: antecipacoesReceitaOrcamentariaQ1,
    antecipacoesReceitaOrcamentariaQ2: antecipacoesReceitaOrcamentariaQ2,
    antecipacoesReceitaOrcamentariaQ3: antecipacoesReceitaOrcamentariaQ3,
    demaisHavaresFinanceirosQ1: demaisHavaresFinanceirosQ1,
    demaisHavaresFinanceirosQ2: demaisHavaresFinanceirosQ2,
    demaisHavaresFinanceirosQ3: demaisHavaresFinanceirosQ3,
    passivoAtuarialQ1: passivoAtuarialQ1,
    passivoAtuarialQ2: passivoAtuarialQ2,
    passivoAtuarialQ3: passivoAtuarialQ3,
    restosNaosProcessadosQ1: restosNaosProcessadosQ1,
    restosNaosProcessadosQ2: restosNaosProcessadosQ2,
    restosNaosProcessadosQ3: restosNaosProcessadosQ3,
    dividaContratualEmprestimosInternosQ1: dividaContratualEmprestimosInternosQ1,
    dividaContratualEmprestimosInternosQ2: dividaContratualEmprestimosInternosQ2,
    dividaContratualEmprestimosInternosQ3: dividaContratualEmprestimosInternosQ3,
    emprestimosInternosExternosQ1: emprestimosInternosExternosQ1,
    emprestimosInternosExternosQ2: emprestimosInternosExternosQ2,
    emprestimosInternosExternosQ3: emprestimosInternosExternosQ3,
    financiamentosExternoInternoQ1: financiamentosExternoInternoQ1,
    financiamentosExternoInternoQ2: financiamentosExternoInternoQ2,
    financiamentosExternoInternoQ3: financiamentosExternoInternoQ3,
    parcelamentoRenegociacaoDividaQ1: parcelamentoRenegociacaoDividaQ1,
    parcelamentoRenegociacaoDividaQ2: parcelamentoRenegociacaoDividaQ2,
    parcelamentoRenegociacaoDividaQ3: parcelamentoRenegociacaoDividaQ3,
    dividaContratualQ1: dividaContratualQ1,
    dividaContratualQ2: dividaContratualQ2,
    dividaContratualQ3: dividaContratualQ3,
    dividaConsolidadaQ1: dividaConsolidadaQ1,
    dividaConsolidadaQ2: dividaConsolidadaQ2,
    dividaConsolidadaQ3: dividaConsolidadaQ3,
    disponibilidadeCaixaQ1: disponibilidadeCaixaQ1,
    disponibilidadeCaixaQ2: disponibilidadeCaixaQ2,
    disponibilidadeCaixaQ3: disponibilidadeCaixaQ3,
    deducoesIIQ1: deducoesIIQ1,
    deducoesIIQ2: deducoesIIQ2,
    deducoesIIQ3: deducoesIIQ3,
    dividaMobiliariaAnosAnteriores: dividaMobiliariaAnosAnteriores,
    dividaContratualEmprestimosInternosAnosAnteriores: dividaContratualEmprestimosInternosAnosAnteriores,
    dividaContratualEmprestimosExternoAnosAnteriores: dividaContratualEmprestimosExternoAnosAnteriores,
    reestruturacaoDividaEstadosMunicipiosAnosAnteriores: reestruturacaoDividaEstadosMunicipiosAnosAnteriores,
    financiamentosInternosAnosAnteriores: financiamentosInternosAnosAnteriores,
    financiamentosExternoAnosAnteriores: financiamentosExternoAnosAnteriores,
    parcelamentoDividaTributosAnosAnteriores: parcelamentoDividaTributosAnosAnteriores,
    parcelamentoDividaContribuicoesPrevidenciariasAnosAnteriores: parcelamentoDividaContribuicoesPrevidenciariasAnosAnteriores,
    parcelamentoDividaDemaisContribuicoesSociaisAnosAnteriores: parcelamentoDividaDemaisContribuicoesSociaisAnosAnteriores,
    parcelamentoDividaFGTSAnosAnteriores: parcelamentoDividaFGTSAnosAnteriores,
    parcelamentoDividaInstituicaoNaoFinanceiraAnosAnteriores: parcelamentoDividaInstituicaoNaoFinanceiraAnosAnteriores,
    demaisDividasContratuaisAnosAnteriores: demaisDividasContratuaisAnosAnteriores,
    precatoriosPosteriores05052000VencidosNaoPagosAnosAnteriores: precatoriosPosteriores05052000VencidosNaoPagosAnosAnteriores,
    outrasDividasAnosAnteriores: outrasDividasAnosAnteriores,
    precatoriosAnteriores05052000AnosAnteriores: precatoriosAnteriores05052000AnosAnteriores,
    precatoriosPosteriores05052000NaoIncluidasAnosAnteriores: precatoriosPosteriores05052000NaoIncluidasAnosAnteriores,
    valorDisponibilidadeCaixaBrutaAnosAnteriores: valorDisponibilidadeCaixaBrutaAnosAnteriores,
    restosPagarProcessadosAnosAnteriores: restosPagarProcessadosAnosAnteriores,
    antecipacoesReceitaOrcamentariaAnosAnteriores: antecipacoesReceitaOrcamentariaAnosAnteriores,
    demaisHavaresFinanceirosAnosAnteriores: demaisHavaresFinanceirosAnosAnteriores,
    passivoAtuarialAnosAnteriores: passivoAtuarialAnosAnteriores,
    restosNaosProcessadosAnosAnteriores: restosNaosProcessadosAnosAnteriores,
    dividaContratualEmprestimosInternosAnosAnteriores: dividaContratualEmprestimosInternosAnosAnteriores,
    receitaCorrenteLiquidaAnosAnteriores: receitaCorrenteLiquidaAnosAnteriores,
    emprestimosInternosExternosAnosAnteriores: emprestimosInternosExternosAnosAnteriores,
    financiamentosExternoInternoAnosAnteriores: financiamentosExternoInternoAnosAnteriores,
    parcelamentoRenegociacaoDividaAnosAnteriores: parcelamentoRenegociacaoDividaAnosAnteriores,
    dividaContratualAnosAnteriores: dividaContratualAnosAnteriores,
    dividaConsolidadaAnosAnteriores: dividaConsolidadaAnosAnteriores,
    disponibilidadeCaixaAnosAnteriores: disponibilidadeCaixaAnosAnteriores,
    deducoesIIAnosAnteriores: deducoesIIAnosAnteriores,
    apropriacaoDepositosJuridiciaisAnosAnteriores: apropriacaoDepositosJuridiciaisAnosAnteriores,
    dividaContratualPPP: dividaContratualPPP,
    dividaConsolidadaLiquidaQ1: dividaConsolidadaLiquidaQ1,
    dividaConsolidadaLiquidaQ2: dividaConsolidadaLiquidaQ2,
    dividaConsolidadaLiquidaQ3: dividaConsolidadaLiquidaQ3,
    dividaConsolidadaLiquidaAnosAnteriores: dividaConsolidadaLiquidaAnosAnteriores,
    apropriacaoDepositosJuridiciaisQ1: apropriacaoDepositosJuridiciaisQ1,
    apropriacaoDepositosJuridiciaisQ2: apropriacaoDepositosJuridiciaisQ2,
    apropriacaoDepositosJuridiciaisQ3: apropriacaoDepositosJuridiciaisQ3,
    dividaContratualPPPQ1: dividaContratualPPPQ1,
    dividaContratualPPPQ2: dividaContratualPPPQ2,
    dividaContratualPPPQ3: dividaContratualPPPQ3,
    receitaCorrenteLiquidaAnosAnteriores: receitaCorrenteLiquidaAnosAnteriores,
    receitaCorrenteLiquidaAnosAnteriores120: receitaCorrenteLiquidaAnosAnteriores120,
    receitaCorrenteLiquidaAnosAnteriores108: receitaCorrenteLiquidaAnosAnteriores108,
    percentualDCsobreRCLAnosAnterioresI: percentualDCsobreRCLAnosAnterioresI,
    percentualDCsobreRCLAnosAnterioresIII: percentualDCsobreRCLAnosAnterioresIII,
    listaAssinaturas: listaAssinaturas,
    totalRCLExercicioQ1: totalRCLExercicioQ1,
    totalRCLExercicioQ2: totalRCLExercicioQ2,
    totalRCLExercicioQ3: totalRCLExercicioQ3,
    totalRCLExercicio120Q1: totalRCLExercicio120Q1,
    totalRCLExercicio120Q2: totalRCLExercicio120Q2,
    totalRCLExercicio120Q3: totalRCLExercicio120Q3,
    totalRCLExercicio108Q1: totalRCLExercicio108Q1,
    totalRCLExercicio108Q2: totalRCLExercicio108Q2,
    totalRCLExercicio108Q3: totalRCLExercicio108Q3,
    valorTransfObrigatoriasIndividuaisAnt: valorTransfObrigatoriasIndividuaisAnt,
    valorRCLAjustadacalculoEndividamentoAnt: valorRCLAjustadacalculoEndividamentoAnt,
    valorTransfObrigatoriaIndividuaisQ1: valorTransfObrigatoriaIndividuaisQ1,
    valorReceitaCorrenteLiquidaAjustadaQ1: valorReceitaCorrenteLiquidaAjustadaQ1,
    valorTransfObrigatoriaIndividuaisQ2: valorTransfObrigatoriaIndividuaisQ2,
    valorReceitaCorrenteLiquidaAjustadaQ2: valorReceitaCorrenteLiquidaAjustadaQ2,
    valorTransfObrigatoriaIndividuaisQ3: valorTransfObrigatoriaIndividuaisQ3,
    valorReceitaCorrenteLiquidaAjustadaQ3: valorReceitaCorrenteLiquidaAjustadaQ3,
    percentualDCsobreRCLIQ1: percentualDCsobreRCLIQ1,
    percentualDCsobreRCLIIIQ1: percentualDCsobreRCLIIIQ1,
    percentualDCsobreRCLIQ2: percentualDCsobreRCLIQ2,
    percentualDCsobreRCLIIIQ2: percentualDCsobreRCLIIIQ2,
    percentualDCsobreRCLIQ3: percentualDCsobreRCLIQ3,
    percentualDCsobreRCLIIIQ3: percentualDCsobreRCLIIIQ3,
	depositosRestituivesValoresVinculadosAnteriores: depositosRestituivesValoresVinculadosAnteriores,
	depositosRestituivesValoresVinculadosQ1: depositosRestituivesValoresVinculadosQ1,
	depositosRestituivesValoresVinculadosQ2: depositosRestituivesValoresVinculadosQ2,
	depositosRestituivesValoresVinculadosQ3: depositosRestituivesValoresVinculadosQ3
    ]);

retornar fonte;