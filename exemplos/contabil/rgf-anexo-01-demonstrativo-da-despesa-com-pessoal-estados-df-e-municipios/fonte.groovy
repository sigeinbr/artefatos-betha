/*Parametros do Relatório*/
exercicio = parametros.exercicio.valor;
mes = parametros.mes.selecionado.valor;
//mes = Integer.valueOf(parametros.mes.selecionado.valor);
poder = parametros.poder.selecionado.valor;
entidadesLista = parametros.entidade?.valor?:nulo;
valorRCLManual = parametros.valorRCLManual.valor;
transfConsorcio = parametros.transfConsorcio.selecionado.valor;
//detalhaMes = parametros.detalhaMes?.valor?:nulo;
assinatura = parametros.assinatura?.valor?:nulo;

listaEntidade = [];
listaAssinaturas = [];
// pré defininndo as entidades conforme os parâmetros
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "natureza.id,id"
criterioEntidades = "";

se(poder == "INDIVIDUAL"){
  criterioEntidades = "id in ($entidadesLista)"
}senao{
  criterioEntidades = "id > 0 ";
}

percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  
  se(poder == "EXECUTIVO" && e.natureza.id != 1066){
    listaEntidade << e.id
  } 
  se(poder == "LEGISLATIVO" && e.natureza.id == 1066 ){
    listaEntidade << e.id
  } 
  se(poder == "CONSOLIDADO"){
    listaEntidade << e.id
  }
  se(poder == "INDIVIDUAL"){
    listaEntidade << e.id
  }
}

/*IMPORTAÇÃO DE COMPONENTES*/
componente = importar "componente_rgf_anexo1_2020"
//Dadoscomponente = componente.listaDadosRelatorio(exercicio,mes,poder,listaEntidade,valorRCLManual,transfConsorcio,assinatura);
Dadoscomponente = componente.listaDadosRelatorio(exercicio: exercicio, mes: mes, poder: poder, listaEntidade: listaEntidade, valorRCLManual: valorRCLManual, transfConsorcio: transfConsorcio, assinatura: assinatura);

percorrer(Dadoscomponente){ Dadoscomponente ->
  
  mesano1 = Dadoscomponente.mesano1;
  mesano2  = Dadoscomponente.mesano2;
  mesano3  = Dadoscomponente.mesano3;
  mesano4  = Dadoscomponente.mesano4;
  mesano5  = Dadoscomponente.mesano5;
  mesano6  = Dadoscomponente.mesano6;
  mesano7  = Dadoscomponente.mesano7;
  mesano8  = Dadoscomponente.mesano8;
  mesano9  = Dadoscomponente.mesano9;
  mesano10 = Dadoscomponente.mesano10;
  mesano11 = Dadoscomponente.mesano11;
  mesano12 = Dadoscomponente.mesano12;
  listaRelatorio = Dadoscomponente.listaRelatorio;
  totalDespesaBrutaPessoal = Dadoscomponente.totalDespesaBrutaPessoal;
  totalPessoalAtivo = Dadoscomponente.totalPessoalAtivo; 
  totalPessoalAtivoVencimentos =  Dadoscomponente.totalPessoalAtivoVencimentos;
  totalPessoalAtivoObrigacoes = Dadoscomponente.totalPessoalAtivoObrigacoes;
  totalPessoalAtivoBeneficios = Dadoscomponente.totalPessoalAtivoBeneficios;
  totalPessoalInativo = Dadoscomponente.totalPessoalInativo; 
  totalPessoalInativoAposentadorias = Dadoscomponente.totalPessoalInativoAposentadorias;
  totalPessoalInativoPensoes = Dadoscomponente.totalPessoalInativoPensoes; 
  totalPessoalInativoOutrosBeneficiarios = Dadoscomponente.totalPessoalInativoOutrosBeneficiarios; 
  totalOutrasDespesasPessoalTerceirizacao = Dadoscomponente.totalOutrasDespesasPessoalTerceirizacao;
  totalDespesaNaoComputadas = Dadoscomponente.totalDespesaNaoComputadas;
  totalIndenizacoesDemissaoVoluntaria = Dadoscomponente.totalIndenizacoesDemissaoVoluntaria;
  totalDecorrentesDecisaoJudicial = Dadoscomponente.totalDecorrentesDecisaoJudicial;
  totalDespesasExerciciosAnteriores = Dadoscomponente.totalDespesasExerciciosAnteriores;
  totalInativosPensionistasRecursoVinculado = Dadoscomponente.totalInativosPensionistasRecursoVinculado;
  totalDespesaLiquidaComPessoal = Dadoscomponente.totalDespesaLiquidaComPessoal;
  totalRCL = Dadoscomponente.totalRCL;
  totalRCLAjustada = Dadoscomponente.totalRCLAjustada;
  totalLimiteMaximo = Dadoscomponente.totalLimiteMaximo;
  totalLimiteAlerta = Dadoscomponente.totalLimiteAlerta;
  totalLimitePrudencial = Dadoscomponente.totalLimitePrudencial;
  percentualPrudencialImpresso = Dadoscomponente.percentualPrudencialImpresso; 
  percentualAlertaImpresso = Dadoscomponente.percentualAlertaImpresso ; 
  percentualMaximoImpresso = Dadoscomponente.percentualMaximoImpresso ;
  totalTransfObrigatoriaIndividuais = Dadoscomponente.totalTransfObrigatoriaIndividuais;
  totalTransfObrigatoriaBancada = Dadoscomponente.totalTransfObrigatoriaBancada;
  totalDespesaTotalPessoal = Dadoscomponente.totalDespesaTotalPessoal;
  percentualDespesaTotalPessoal = Dadoscomponente.percentualDespesaTotalPessoal;
  totalPessoalAtivoVencimentosRNP = Dadoscomponente.totalPessoalAtivoVencimentosRNP;
  totalPessoalAtivoObrigacoesRNP = Dadoscomponente.totalPessoalAtivoObrigacoesRNP;
  totalPessoalAtivoBeneficiosRNP = Dadoscomponente.totalPessoalAtivoBeneficiosRNP;
  totalPessoalInativoAposentadoriasRNP = Dadoscomponente.totalPessoalInativoAposentadoriasRNP;
  totalPessoalInativoPensoesRNP = Dadoscomponente.totalPessoalInativoPensoesRNP;
  totalPessoalInativoOutrosBeneficiariosRNP = Dadoscomponente.totalPessoalInativoOutrosBeneficiariosRNP;
  totalOutrasDespesasPessoalTerceirizacaoRNP = Dadoscomponente.totalOutrasDespesasPessoalTerceirizacaoRNP;
  totalIndenizacoesDemissaoVoluntariaRNP = Dadoscomponente.totalIndenizacoesDemissaoVoluntariaRNP;
  totalDecorrentesDecisaoJudicialRNP = Dadoscomponente.totalDecorrentesDecisaoJudicialRNP;
  despesasExerciciosAnterioresRNP = Dadoscomponente.despesasExerciciosAnterioresRNP;
  totalInativosPensionistasRecursoVinculadoRNP = Dadoscomponente.totalInativosPensionistasRecursoVinculadoRNP;
  totalPessoalAtivoRNP = Dadoscomponente.totalPessoalAtivoRNP;
  totalPessoalInativoRNP = Dadoscomponente.totalPessoalInativoRNP;
  totalDespesaBrutaPessoalRNP = Dadoscomponente.totalDespesaBrutaPessoalRNP;
  totalDespesaNaoComputadasRNP = Dadoscomponente.totalDespesaNaoComputadasRNP;
  totalDespesaLiquidaComPessoalRNP = Dadoscomponente.totalDespesaLiquidaComPessoalRNP;
  listaAssinaturas = Dadoscomponente.listaAssinaturas;
}

// Esquema
camposDinamicos = [ 
  mesano1  : Esquema.caracter,
  mesano2  : Esquema.caracter,
  mesano3  : Esquema.caracter,
  mesano4  : Esquema.caracter,
  mesano5  : Esquema.caracter,
  mesano6  : Esquema.caracter,
  mesano7  : Esquema.caracter,
  mesano8  : Esquema.caracter,
  mesano9  : Esquema.caracter,
  mesano10 : Esquema.caracter,
  mesano11 : Esquema.caracter,
  mesano12 : Esquema.caracter,
  listaRelatorio : Esquema.lista(Esquema.objeto([ despesaBrutaPessoal : Esquema.numero,
                                                  pessoalAtivo : Esquema.numero ,
                                                  pessoalAtivoVencimentos: Esquema.numero,
                                                  pessoalAtivoObrigacoes  : Esquema.numero,
                                                  pessoalAtivoBeneficios  : Esquema.numero,
                                                  pessoalInativo : Esquema.numero,
                                                  pessoalInativoAposentadorias  : Esquema.numero,  
                                                  pessoalInativoPensoes : Esquema.numero, 
                                                  pessoalInativoOutrosBeneficiarios  : Esquema.numero, 
                                                  outrasDespesasPessoalTerceirizacao : Esquema.numero,
                                                  despesaNaoComputadas : Esquema.numero,
                                                  indenizacoesDemissaoVoluntaria : Esquema.numero ,
                                                  decorrentesDecisaoJudicial : Esquema.numero ,
                                                  despesasExerciciosAnteriores : Esquema.numero ,
                                                  inativosPensionistasRecursoVinculado : Esquema.numero ,
                                                  despesaLiquidaComPessoal : Esquema.numero ])),  
  totalDespesaBrutaPessoal : Esquema.numero,
  totalPessoalAtivo : Esquema.numero, 
  totalPessoalAtivoVencimentos :  Esquema.numero,
  totalPessoalAtivoObrigacoes : Esquema.numero,
  totalPessoalAtivoBeneficios : Esquema.numero,
  totalPessoalInativo : Esquema.numero, 
  totalPessoalInativoAposentadorias : Esquema.numero,
  totalPessoalInativoPensoes : Esquema.numero, 
  totalPessoalInativoOutrosBeneficiarios : Esquema.numero, 
  totalOutrasDespesasPessoalTerceirizacao : Esquema.numero,
  totalDespesaNaoComputadas : Esquema.numero,
  totalIndenizacoesDemissaoVoluntaria : Esquema.numero,
  totalDecorrentesDecisaoJudicial : Esquema.numero,
  totalDespesasExerciciosAnteriores : Esquema.numero,
  totalInativosPensionistasRecursoVinculado : Esquema.numero,
  totalDespesaLiquidaComPessoal : Esquema.numero,
  totalRCL : Esquema.numero,
  totalRCLAjustada: Esquema.numero,  
  totalLimiteMaximo : Esquema.numero,
  totalLimiteAlerta : Esquema.numero,
  totalLimitePrudencial : Esquema.numero,
  percentualMaximoImpresso : Esquema.caracter,
  percentualAlertaImpresso : Esquema.caracter,
  percentualPrudencialImpresso : Esquema.caracter,
  totalTransfObrigatoriaIndividuais : Esquema.numero,
  totalTransfObrigatoriaBancada : Esquema.numero,
  totalDespesaTotalPessoal : Esquema.numero,
  percentualDespesaTotalPessoal : Esquema.caracter,
  totalPessoalAtivoVencimentosRNP: Esquema.numero,
  totalPessoalAtivoObrigacoesRNP: Esquema.numero,
  totalPessoalAtivoBeneficiosRNP: Esquema.numero,
  totalPessoalInativoAposentadoriasRNP: Esquema.numero,
  totalPessoalInativoPensoesRNP: Esquema.numero,
  totalPessoalInativoOutrosBeneficiariosRNP: Esquema.numero,
  totalOutrasDespesasPessoalTerceirizacaoRNP: Esquema.numero,
  totalIndenizacoesDemissaoVoluntariaRNP: Esquema.numero,
  totalDecorrentesDecisaoJudicialRNP: Esquema.numero,
  despesasExerciciosAnterioresRNP: Esquema.numero,
  totalInativosPensionistasRecursoVinculadoRNP: Esquema.numero,
  totalPessoalAtivoRNP: Esquema.numero,
  totalPessoalInativoRNP: Esquema.numero,
  totalDespesaBrutaPessoalRNP: Esquema.numero,
  totalDespesaNaoComputadasRNP: Esquema.numero,  
  totalDespesaLiquidaComPessoalRNP: Esquema.numero,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ])
];

fonte = Dados.dinamico.v2.novo(camposDinamicos);  

fonte.inserirLinha([
  mesano1  : mesano1,
  mesano2  : mesano2,
  mesano3  : mesano3,
  mesano4  : mesano4,
  mesano5  : mesano5,
  mesano6  : mesano6,
  mesano7  : mesano7,
  mesano8  : mesano8,
  mesano9  : mesano9,
  mesano10 : mesano10,
  mesano11 : mesano11,
  mesano12 : mesano12,
  listaRelatorio : listaRelatorio,
  totalDespesaBrutaPessoal : totalDespesaBrutaPessoal,
  totalPessoalAtivo : totalPessoalAtivo, 
  totalPessoalAtivoVencimentos :  totalPessoalAtivoVencimentos,
  totalPessoalAtivoObrigacoes : totalPessoalAtivoObrigacoes,
  totalPessoalAtivoBeneficios : totalPessoalAtivoBeneficios,
  totalPessoalInativo : totalPessoalInativo, 
  totalPessoalInativoAposentadorias : totalPessoalInativoAposentadorias,
  totalPessoalInativoPensoes : totalPessoalInativoPensoes, 
  totalPessoalInativoOutrosBeneficiarios : totalPessoalInativoOutrosBeneficiarios, 
  totalOutrasDespesasPessoalTerceirizacao : totalOutrasDespesasPessoalTerceirizacao,
  totalDespesaNaoComputadas : totalDespesaNaoComputadas,
  totalIndenizacoesDemissaoVoluntaria : totalIndenizacoesDemissaoVoluntaria,
  totalDecorrentesDecisaoJudicial : totalDecorrentesDecisaoJudicial,
  totalDespesasExerciciosAnteriores : totalDespesasExerciciosAnteriores,
  totalInativosPensionistasRecursoVinculado : totalInativosPensionistasRecursoVinculado,
  totalDespesaLiquidaComPessoal : totalDespesaLiquidaComPessoal,
  totalRCL : totalRCL,
  totalRCLAjustada: totalRCLAjustada,
  totalLimiteMaximo : totalLimiteMaximo,
  totalLimiteAlerta : totalLimiteAlerta,
  totalLimitePrudencial : totalLimitePrudencial,
  percentualPrudencialImpresso : percentualPrudencialImpresso, 
  percentualAlertaImpresso : percentualAlertaImpresso , 
  percentualMaximoImpresso : percentualMaximoImpresso ,
  totalTransfObrigatoriaIndividuais : totalTransfObrigatoriaIndividuais,
  totalTransfObrigatoriaBancada : totalTransfObrigatoriaBancada,
  totalDespesaTotalPessoal : totalDespesaTotalPessoal,
  percentualDespesaTotalPessoal : percentualDespesaTotalPessoal,
  totalPessoalAtivoVencimentosRNP: totalPessoalAtivoVencimentosRNP,
  totalPessoalAtivoObrigacoesRNP: totalPessoalAtivoObrigacoesRNP,
  totalPessoalAtivoBeneficiosRNP: totalPessoalAtivoBeneficiosRNP,
  totalPessoalInativoAposentadoriasRNP:totalPessoalInativoAposentadoriasRNP,
  totalPessoalInativoPensoesRNP: totalPessoalInativoPensoesRNP,
  totalPessoalInativoOutrosBeneficiariosRNP: totalPessoalInativoOutrosBeneficiariosRNP,
  totalOutrasDespesasPessoalTerceirizacaoRNP: totalOutrasDespesasPessoalTerceirizacaoRNP,
  totalIndenizacoesDemissaoVoluntariaRNP: totalIndenizacoesDemissaoVoluntariaRNP,
  totalDecorrentesDecisaoJudicialRNP: totalDecorrentesDecisaoJudicialRNP,
  despesasExerciciosAnterioresRNP: despesasExerciciosAnterioresRNP,
  totalInativosPensionistasRecursoVinculadoRNP: totalInativosPensionistasRecursoVinculadoRNP,
  totalPessoalAtivoRNP: totalPessoalAtivoRNP,
  totalPessoalInativoRNP: totalPessoalInativoRNP,
  totalDespesaBrutaPessoalRNP: totalDespesaBrutaPessoalRNP,
  totalDespesaNaoComputadasRNP: totalDespesaNaoComputadasRNP,
  totalDespesaLiquidaComPessoalRNP: totalDespesaLiquidaComPessoalRNP,
  listaAssinaturas: listaAssinaturas
]);

retornar fonte;