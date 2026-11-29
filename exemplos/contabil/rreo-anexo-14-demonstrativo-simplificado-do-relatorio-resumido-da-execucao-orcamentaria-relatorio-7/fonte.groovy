utilitarios = importar "utilitarios_contabil_cloud";

componenteAnexo14 = importar "componente_rreo_anexo14_2023";
componenteAnexo03 = importar "componente_rreo_anexo3_2023";
componenteAnexo04 = importar "componente_rreo_anexo4_2023";
componenteAnexo06 = importar "componente_rreo_anexo6_2023";
componenteAnexo07 = importar "componente_rreo_anexo7_2023";
componenteAnexo08 = importar "componente_rreo_anexo8_2023";
componenteAnexo10 = importar ("componente_rreo_anexo10_2023");
componenteAnexo11 = importar "componente_rreo_anexo11_2023";
componenteAnexo12 = importar "componente_rreo_anexo12_2023";

//PARAMETROS
exercicio       = parametros.exercicio.valor;
consolidado     = parametros.consolidado?.selecionado?.valor;
entidadesLista  = parametros.entidadesLista?.valor?:nulo;
emissao         = parametros.emissao?.selecionado?.valor?:nulo;
periodo         = parametros.periodo.valor;
codigoAssinatura = parametros.assinatura?.valor?:nulo;
resultadoPrimarioLDO = parametros.resultadoPrimarioLDO?.valor?:0.00; 
resultadoNominalLDO = parametros.resultadoNominalLDO?.valor?:0.00;
segregacao = parametros.segregacao?.selecionado?.valor?:nulo;
transfConsorcio = parametros.transfConsorcio?.selecionado?.valor?:nulo;
percentulal_leiOrgan = parametros.percentulal_leiOrgan?.valor?:0.0;
exercicioAnt = (exercicio - 1);
auxConsolidado = consolidado;

def ratearDespesas   = parametros.ratearDespesas?.selecionado?.valor;
def matriculasEducacaoInfantilCreche = parametros.matriculasEducacaoInfantilCreche?.valor?:0;
def matriculasEducacaoInfantilPreEscola = parametros.matriculasEducacaoInfantilPreEscola?.valor?:0;
def matriculasEnsinoFundamental = parametros.matriculasEnsinoFundamental?.valor?:0;
def matriculasEnsinoMedio = parametros.matriculasEnsinoMedio?.valor?:0;
def matriculasEnsinoProfissional = parametros.matriculasEnsinoProfissional?.valor?:0;
def matriculasEnsinoSuperior = parametros.matriculasEnsinoSuperior?.valor?:0;
def matriculasEducacaoJovensAdultos = parametros.matriculasEducacaoJovensAdultos?.valor?:0;
def matriculasEducacaoEspecial = parametros.matriculasEducacaoEspecial?.valor?:0;

noMes = "";
periodoExtenso = "";

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = true;

if(mostraLog){
  imprimir "PARAMETROS: "
  imprimir "exercicio: $exercicio | consolidado: $consolidado | entidadesLista: $entidadesLista | emissao: $emissao | periodo: $periodo | transfConsorcio: $transfConsorcio | percentulal_leiOrgan: $percentulal_leiOrgan |"
}

 // montando o parâmetro do mes por periodo
mesesEmissao = emissao == "M" ? 1 : emissao == "B" ? 2 : emissao == "T" ? 3 : emissao == "Q" ? 4 : 6
mesParametro = periodo * mesesEmissao
if ((mesParametro / 12) > 1) {
    println "Alterado para o mês máximo : 12"
    mesParametro = 12
}

mesAuxiliar = (""+mesParametro);

// pré defininndo as entidades conforme os parâmetros
//Data atual a ser gerada no Relatório
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "";

if(mostraLog){ imprimir entidadesLista }

if(consolidado == "N" && entidadesLista != nulo){
  criterioEntidades = "id in ($entidadesLista)"
}else{
  criterioEntidades = "id > 0 ";  
}

listaEntidade = [];
percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
}

entidade = "";
entidade = listaEntidade;
entidade = Caracteres.esquerda(""+entidade,500)
entidade = Caracteres.substituir(entidade,"]", "");
entidade = Caracteres.substituir(entidade,"[", "");

if(mostraLog){ imprimir "listaEntidade: " + listaEntidade  }

/*ASSINATURAS*/
listaAssinaturas = [];
listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: codigoAssinatura, entidade: (consolidado == "S" || consolidado == "S-STN" || (consolidado == "N" && entidade == "")) ? contextoExecucao.idEntidade : entidade)

esquema = [
  valorPrevisaoInicial: Esquema.numero,
  valorPrevisaoAtualizada: Esquema.numero,
  valorReceitasRealizadas: Esquema.numero,
  valorDotacaoInicial: Esquema.numero,
  valorDotacaoAtualizada: Esquema.numero,
  valorDespesasEmpenhadas: Esquema.numero,
  valorDespesasLiquidadas: Esquema.numero,
  valorDespesasPagas: Esquema.numero,
  saldosExercicioAnterior: Esquema.numero,
  deficit: Esquema.numero,
  superavit: Esquema.numero,
  valorRCL: Esquema.numero,
  valorRCLAjustada: Esquema.numero,
  valorRCLAjustadaPessoal: Esquema.numero,
  totalResultadoPrimarioSemRPPS: Esquema.numero,
  resultadoNominalExercicioAnterior: Esquema.numero,
  valorresultadoPrimarioLDO: Esquema.numero,
  valorresultadoNominalLDO: Esquema.numero,
  percentualResultadoPrimario: Esquema.numero,
  percentualResultadoNominal: Esquema.numero,
  incricaoExecRP: Esquema.numero,
  inscricaoExecRNP: Esquema.numero,
  canceladosExecRP: Esquema.numero,
  cancelarosExecRNP: Esquema.numero,
  pagoExecRP: Esquema.numero,
  pagoExecRNP: Esquema.numero,
  saldoExecRP: Esquema.numero,
  saldoRExecNP: Esquema.numero,
  incricaoLegRP: Esquema.numero,
  inscricaoLegRNP: Esquema.numero,
  canceladosLegRP: Esquema.numero,
  canceladosLegRNP: Esquema.numero,
  pagoLegRP: Esquema.numero,
  pagoLegRNP: Esquema.numero,
  saldoLegRP: Esquema.numero,
  saldoLegRNP: Esquema.numero,
  incricaoTotal: Esquema.numero,
  canceladosTotal: Esquema.numero,
  pagoTotal: Esquema.numero,
  saldoTotal: Esquema.numero,
  linha29_aplicado: Esquema.numero,
  linha29_perc_aplicado: Esquema.numero,
  indicadorFundeb15Deducao: Esquema.numero,
  indicadorFundeb15Percentual: Esquema.numero,
  indicadorFundeb16Deducao: Esquema.numero,
  indicadorFundeb16Percentual: Esquema.numero,
  indicadorFundeb17Deducao: Esquema.numero,
  indicadorFundeb17Percentual: Esquema.numero,
  valorReceitaRealizada09: Esquema.numero,
  valorSaldoRealizado09: Esquema.numero,
  valorEmpenhado09: Esquema.numero,
  valorSaldo09: Esquema.numero,
  q4_resumo_acoes_serv_publico_per: Esquema.numero,
  valorApuradoSaude: Esquema.numero,
  totalReceitasAlienacaAtivosRealizada: Esquema.numero,
  saldoTotalReceitasAlienacaAtivos: Esquema.numero,
  totalAplicaRecAlienacAtivosEmpenhada: Esquema.numero,
  saldoTotalAplicaRecAlienacAtivos: Esquema.numero,
  totalReceitasPrevidenciariasAnteriorPP: Esquema.numero,
  totalReceitasPrevidenciariasAnteriorPF: Esquema.numero,
  totalDespesasPrevidenciariasEmpenhadaAntPP: Esquema.numero,
  totalDespesasPrevidenciariasLiquidadaAntPP: Esquema.numero,
  totalDespesasPrevidenciariasPagaAntPP: Esquema.numero,
  resultadoPrevidenciarioAntPP: Esquema.numero,
  totalDespesasPrevidenciariasEmpenhadaAntPF: Esquema.numero,
  totalDespesasPrevidenciariasLiquidadaAntPF: Esquema.numero,
  totalDespesasPrevidenciariasPagaAntPF: Esquema.numero,
  resultadoPrevidenciarioAntPF: Esquema.numero,
  incricaoTotalRP: Esquema.numero,
  canceladosTotalRP: Esquema.numero,
  pagoTotalRP: Esquema.numero,
  saldoTotalRP: Esquema.numero,
  incricaoTotalRNP: Esquema.numero,
  canceladosTotalRNP: Esquema.numero,
  pagoTotalRNP: Esquema.numero,
  saldoTotalRNP: Esquema.numero,
  exercicioAnt: Esquema.caracter,
  exercicio10: Esquema.caracter,
  exercicio20: Esquema.caracter,
  exercicio35: Esquema.caracter,
  projecaoReceitaPrevidenciario: Esquema.numero,
  projecaoReceitaPrevidenciario10: Esquema.numero,
  projecaoReceitaPrevidenciario20: Esquema.numero,
  projecaoReceitaPrevidenciario35: Esquema.numero,
  projecaoDespesaPrevidenciario: Esquema.numero,
  projecaoDespesaPrevidenciario10: Esquema.numero,
  projecaoDespesaPrevidenciario20: Esquema.numero,
  projecaoDespesaPrevidenciario35: Esquema.numero,
  projecaoResultadoPrevidenciario: Esquema.numero,
  projecaoResultadoPrevidenciario10: Esquema.numero,
  projecaoResultadoPrevidenciario20: Esquema.numero,
  projecaoResultadoPrevidenciario35: Esquema.numero,
  projecaoReceitaFinanceiro: Esquema.numero,
  projecaoReceitaFinanceiro10: Esquema.numero,
  projecaoReceitaFinanceiro20: Esquema.numero,
  projecaoReceitaFinanceiro35: Esquema.numero,
  projecaoDespesaFinanceiro: Esquema.numero,
  projecaoDespesaFinanceiro10: Esquema.numero,
  projecaoDespesaFinanceiro20: Esquema.numero,
  projecaoDespesaFinanceiro35: Esquema.numero,
  projecaoResultadoFinanceiro: Esquema.numero,
  projecaoResultadoFinanceiro10: Esquema.numero,
  projecaoResultadoFinanceiro20: Esquema.numero,
  projecaoResultadoFinanceiro35: Esquema.numero,
  listaAssinaturas: Esquema.lista(Esquema.objeto([
                                                  nome: Esquema.caracter,
                                                  cpf: Esquema.caracter,
                                                  funcao: Esquema.caracter,
                                                  complemento: Esquema.caracter ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

if(mostraLog){ imprimir "INICIO Execucao: componenteAnexo14.dadosAnexo14" }
//Dados dos quadros BALANÇO FINANCEIRO / DESPESAS POR FUNÇÃO/SUB-FUNCÃO / RECEIRAS DE OPERACOES DE CREDITO E DESPESAS DE CAPITAL.
dadosAnexo14 = componenteAnexo14.dadosAnexo14(exercicio: exercicio, consolidado: (consolidado == "S-STN" ? "S" : consolidado), entidade: entidade, mesParametro: mesParametro, mostraLog: mostraLog);

  percorrer(dadosAnexo14){ dadosAnexo14 ->  
    valorPrevisaoInicial = dadosAnexo14.valorPrevisaoInicial;
    valorPrevisaoAtualizada = dadosAnexo14.valorPrevisaoAtualizada;
    valorReceitasRealizadas = dadosAnexo14.valorReceitasRealizadas;
    valorDotacaoInicial = dadosAnexo14.valorDotacaoInicial;
    valorDotacaoAtualizada = dadosAnexo14.valorDotacaoAtualizada;
    valorDespesasEmpenhadas = dadosAnexo14.valorDespesasEmpenhadas;
    valorDespesasLiquidadas = dadosAnexo14.valorDespesasLiquidadas;
    valorDespesasPagas = dadosAnexo14.valorDespesasPagas;
    saldosExercicioAnterior = dadosAnexo14.saldosExercicioAnterior;
    deficit = dadosAnexo14.deficit;
    superavit = dadosAnexo14.superavit;
    valorReceitaRealizada09 = dadosAnexo14.valorReceitaRealizada09;
    valorSaldoRealizado09 = dadosAnexo14.valorSaldoRealizado09;
    valorEmpenhado09 = dadosAnexo14.valorEmpenhado09;
    valorSaldo09 = dadosAnexo14.valorSaldo09;
  }
if(mostraLog){ imprimir "FIM Execucao: componenteAnexo14.dadosAnexo14" }

if(mostraLog){ imprimir "INICIO Execucao: componenteAnexo03.listaQuadroRelCompleto" }
//Dados RCL provindas do Anexo 03
dadosAnexo03 = componenteAnexo03.listaQuadroRelCompleto(exercicio: exercicio, consolidado: consolidado, listaEntidade: listaEntidade, mes: mesParametro, assinatura: "0", mostraLog: mostraLog);

  percorrer(dadosAnexo03){ dadosAnexo03 ->  
    valorRCL = dadosAnexo03.Receita_Corrente_Liquida_soma;
    valorRCLAjustada = dadosAnexo03.ReceitaCorrenteLiquidaAjustada_1_soma;
    valorRCLAjustadaPessoal = dadosAnexo03.ReceitaCorrenteLiquidaAjustada_2_soma;
  }
if(mostraLog){ imprimir "FIM Execucao: componenteAnexo03.listaQuadroRelCompleto" }
/*******************/

//Dados do Anexo 04 - Receitas e Despesas Previdênciárias
totalReceitasPrevidenciariasAnteriorPP = 0.0;
totalDespesasPrevidenciariasEmpenhadaAntPP = 0.0;
totalDespesasPrevidenciariasLiquidadaAntPP = 0.0;
totalDespesasPrevidenciariasPagaAntPP = 0.0;
resultadoPrevidenciarioEmpenhadaAntPP = 0.0;
resultadoPrevidenciarioLiquidadaAntPP = 0.0;
totalReceitasPrevidenciariasAnteriorPF = 0.0;
totalDespesasPrevidenciariasEmpenhadaAntPF = 0.0;
totalDespesasPrevidenciariasLiquidadaAntPF = 0.0;
totalDespesasPrevidenciariasPagaAntPF = 0.0;
resultadoPrevidenciarioEmpenhadaAntPF = 0.0;
resultadoPrevidenciarioLiquidadaAntPF = 0.0;
resultadoPrevidenciarioAntPP = 0.0;
resultadoPrevidenciarioAntPF = 0.0;

if(mostraLog){ imprimir "INICIO Execucao: componenteAnexo04.anexo4rreo" }
dadosAnexo04 = componenteAnexo04.anexo4rreo(exercicio: exercicio, emissao: emissao, periodo: periodo, listaEntidade: listaEntidade, consolidado: (consolidado == "S-STN" ? "S" : consolidado), segregacao: segregacao, assinatura: "0", mostraLog: mostraLog);

  //Plano Precidênciario
  //Receitas Previdenciárias Realizadas 
  percorrer(dadosAnexo04.listaReceitaAno){ listaReceitaAno ->
    totalReceitasPrevidenciariasAnteriorPP = listaReceitaAno.totalReceitasPrevidenciariasRealizadoPP;
  } 
  percorrer(totalReceitasPrevidenciariasAnteriorPP){
    totalReceitasPrevidenciariasAnteriorPP = item;
  }

   //Despesas Previdenciárias Empenhadas e Resultado Previdenciário Empenhado
  percorrer(dadosAnexo04.listaDespesaAno){ listaDespesaAno ->
    totalDespesasPrevidenciariasEmpenhadaAntPP = listaDespesaAno.totalDespesasPrevidenciariasEmpenhadaPP;
    resultadoPrevidenciarioEmpenhadaAntPP = listaDespesaAno.resultadoPrevidenciarioEmpenhadaPP;
  }
  percorrer(totalDespesasPrevidenciariasEmpenhadaAntPP){
    totalDespesasPrevidenciariasEmpenhadaAntPP = item;
  }
  percorrer(resultadoPrevidenciarioEmpenhadaAntPP){
    resultadoPrevidenciarioEmpenhadaAntPP = item;
  }
  //Despesas Previdenciárias Liquidadas e Resultado Previdenciário Liquidado
  percorrer(dadosAnexo04.listaDespesaLiquidada){listaDespesaLiquidada ->
    totalDespesasPrevidenciariasLiquidadaAntPP = listaDespesaLiquidada.totalDespesasPrevidenciariasLiquidadaPP;
    resultadoPrevidenciarioLiquidadaAntPP = listaDespesaLiquidada.resultadoPrevidenciarioLiquidadaPP;
  }
  percorrer(totalDespesasPrevidenciariasLiquidadaAntPP){
    totalDespesasPrevidenciariasLiquidadaAntPP = item;
  }
  percorrer(resultadoPrevidenciarioLiquidadaAntPP){
    resultadoPrevidenciarioLiquidadaAntPP = item;
  }
  //Despesas Previdenciárias Pagas
  percorrer(dadosAnexo04.listaDespesaPaga){listaDespesaPaga ->
    totalDespesasPrevidenciariasPagaAntPP = listaDespesaPaga.totalDespesasPrevidenciariasPagaPP;
  }
  percorrer(totalDespesasPrevidenciariasPagaAntPP){
    totalDespesasPrevidenciariasPagaAntPP = item;
  }

  //Plano Financeiro
  //Receitas Previdenciárias Realizadas PF
  percorrer(dadosAnexo04.listaReceitaAnoPF){listaReceitaAnoPF ->
    totalReceitasPrevidenciariasAnteriorPF = listaReceitaAnoPF.totalReceitasPrevidenciariasRealizadoPF;
  }
  percorrer(totalReceitasPrevidenciariasAnteriorPF){
    totalReceitasPrevidenciariasAnteriorPF = item;
  }
  //Despesas Previdenciárias Empenhadas PF e  Resultado Previdenciário Empenhado PF
  percorrer(dadosAnexo04.listaDespesaAnoPF){listaDespesaAnoPF ->
    totalDespesasPrevidenciariasEmpenhadaAntPF = listaDespesaAnoPF.totalDespesasPrevidenciariasEmpenhadaPF;
    resultadoPrevidenciarioEmpenhadaAntPF = listaDespesaAnoPF.resultadoPrevidenciarioEmpenhadaPF;
  }
  percorrer(totalDespesasPrevidenciariasEmpenhadaAntPF){
    totalDespesasPrevidenciariasEmpenhadaAntPF = item;
  }
  percorrer(resultadoPrevidenciarioEmpenhadaAntPF){
    resultadoPrevidenciarioEmpenhadaAntPF = item;
  }
  //Despesas Previdenciárias Liquidadas PF e  Resultado Previdenciário Liquidadas PF
  percorrer(dadosAnexo04.listaDespesaAnoLiquidadaPF){listaDespesaAnoLiquidadaPF ->
    totalDespesasPrevidenciariasLiquidadaAntPF = listaDespesaAnoLiquidadaPF.totalDespesasPrevidenciariasLiquidadaPF;
    resultadoPrevidenciarioLiquidadaAntPF = listaDespesaAnoLiquidadaPF.resultadoPrevidenciarioLiquidadaPF;
  }
  percorrer(totalDespesasPrevidenciariasLiquidadaAntPF){
    totalDespesasPrevidenciariasLiquidadaAntPF = item;
  }
  percorrer(resultadoPrevidenciarioLiquidadaAntPF){
    resultadoPrevidenciarioLiquidadaAntPF = item;
  }
  //Despesas Previdenciárias Pagas PF
  percorrer(dadosAnexo04.listaDespesaAnoPagaPF){listaDespesaAnoPagaPF ->
    totalDespesasPrevidenciariasPagaAntPF = listaDespesaAnoPagaPF.totalDespesasPrevidenciariasPagaPF;
  }
  percorrer(totalDespesasPrevidenciariasPagaAntPF){
    totalDespesasPrevidenciariasPagaAntPF = item;
  }

  if(mesParametro == 12){
    resultadoPrevidenciarioAntPP = resultadoPrevidenciarioEmpenhadaAntPP;
    resultadoPrevidenciarioAntPF = resultadoPrevidenciarioEmpenhadaAntPF
  }else{
    resultadoPrevidenciarioAntPP = resultadoPrevidenciarioLiquidadaAntPP;
    resultadoPrevidenciarioAntPF = resultadoPrevidenciarioLiquidadaAntPF
  }
if(mostraLog){ imprimir "FIM Execucao: componenteAnexo04.anexo4rreo" }

//Dados do Anexo 06 - Resultado Primário e Nominal
valorresultadoPrimarioLDO = 0.0;
valorresultadoNominalLDO = 0.0;
percentualResultadoNominal = 0.0;
percentualResultadoPrimario = 0.0; 

if(mostraLog){ imprimir "INICIO Execucao: componenteAnexo06.dadosResultadoPrimarioNominal" }
dadosAnexo06 = componenteAnexo06.dadosResultadoPrimarioNominal(listaEntidade: listaEntidade, entidade: entidade, consolidado: consolidado, exercicio: exercicio, exercicioAnt: exercicioAnt, mesParametro:  mesAuxiliar, codigoAssinatura: "0", auxConsolidado: auxConsolidado, resultadoPrimarioLDO: resultadoPrimarioLDO, resultadoNominalLDO: resultadoNominalLDO, mostraLog: mostraLog);

  percorrer(dadosAnexo06){ dadosAnexo06 ->   
    totalResultadoPrimarioSemRPPS = dadosAnexo06.totalResultadoPrimarioSemRPPS;
    resultadoNominalExercicioAnterior = dadosAnexo06.resultadoNominalExercicioAnterior; 
    resultadoPrimarioLDO = dadosAnexo06.resultadoPrimarioLDO;
    resultadoNominalLDO = dadosAnexo06.resultadoNominalLDO;
  }

  //Valor digitado manualmente na emissão do relatório.
  if(resultadoPrimarioLDO != nulo || resultadoPrimarioLDO >0){
    valorresultadoPrimarioLDO = resultadoPrimarioLDO
  }

  if(resultadoNominalLDO != nulo || resultadoNominalLDO >0){
    valorresultadoNominalLDO = resultadoNominalLDO
  }

  if(totalResultadoPrimarioSemRPPS >0 && valorresultadoPrimarioLDO > 0){percentualResultadoPrimario = (totalResultadoPrimarioSemRPPS/valorresultadoPrimarioLDO) * 100;}
  if(resultadoNominalExercicioAnterior >0 && valorresultadoNominalLDO > 0){percentualResultadoNominal = (resultadoNominalExercicioAnterior/valorresultadoNominalLDO) * 100;}
  percentualResultadoPrimario = Numeros.arredonda(percentualResultadoPrimario,2);
  percentualResultadoNominal = Numeros.arredonda(percentualResultadoNominal,2);
if(mostraLog){ imprimir "FIM Execucao: componenteAnexo06.dadosResultadoPrimarioNominal" }
/*******************/

//Dados do Anexo 07
incricaoExecRP = 0.0;
inscricaoExecRNP = 0.0;
canceladosExecRP = 0.0;
cancelarosExecRNP = 0.0;
pagoExecRP = 0.0;
pagoExecRNP = 0.0;
saldoExecRP = 0.0;
saldoRExecNP = 0.0;
incricaoLegRP = 0.0;
inscricaoLegRNP = 0.0;
canceladosLegRP = 0.0;
canceladosLegRNP = 0.0;
pagoLegRP = 0.0;
pagoLegRNP = 0.0;
saldoLegRP = 0.0;
saldoLegRNP = 0.0;
incricaoTotal = 0.0;
canceladosTotal = 0.0;
pagoTotal = 0.0;
saldoTotal = 0.0;
incricaoTotalRP = 0.0;
canceladosTotalRP = 0.0;
pagoTotalRP = 0.0;
saldoTotalRP = 0.0;
incricaoTotalRNP = 0.0;
canceladosTotalRNP = 0.0;
pagoTotalRNP = 0.0;
saldoTotalRNP = 0.0;
mapaRestosPagar14 = [:]

if(mostraLog){ imprimir "INICIO Execucao: componenteAnexo07.geraDadosAnexo7" }
dadosAnexo07 = componenteAnexo07.geraDadosAnexo7(exercicio: exercicio, consolidado: (consolidado == "S-STN" ? "S" : consolidado), listaEntidade: listaEntidade, mesParametro: mesAuxiliar, codigoAssinatura: "0", mostraLog: mostraLog)
dadosAnexo07.each{ a , b ->

chaveRestos14 = [
  tipoAdiministracaoPoder: b.tipoAdiministracaoPoder
]

if(mapaRestosPagar14[chaveRestos14]){
    mapaRestosPagar14[chaveRestos14] << [     
      incricaoRP: mapaRestosPagar14[chaveRestos14].incricaoRP + b.inscritosEmExerciciosAnterioresA + b.inscritosEm31DezembroB,
      inscricaoRNP: mapaRestosPagar14[chaveRestos14].inscricaoRNP + b.inscritosEmExerciciosAnterioresF + b.inscritosEm31DezembroG,
      canceladosRP: mapaRestosPagar14[chaveRestos14].canceladosRP + b.canceladosD,
      cancelarosRNP: mapaRestosPagar14[chaveRestos14].cancelarosRNP + b.canceladosJ,
      pagoRP: mapaRestosPagar14[chaveRestos14].pagoRP + b.pagosC,
      pagoRNP: mapaRestosPagar14[chaveRestos14].pagoRNP + b.pagosI,
      saldoRP: mapaRestosPagar14[chaveRestos14].saldoRP + b.saldoRPProcessadosE,
      saldoRNP: mapaRestosPagar14[chaveRestos14].saldoRNP + b.saldoRestoNaoProcessadosK
      ];
    }else{
      mapaRestosPagar14[chaveRestos14] = [
      incricaoRP: b.inscritosEmExerciciosAnterioresA + b.inscritosEm31DezembroB,
      inscricaoRNP: b.inscritosEmExerciciosAnterioresF + b.inscritosEm31DezembroG,
      canceladosRP: b.canceladosD,
      cancelarosRNP: b.canceladosJ,
      pagoRP: b.pagosC,
      pagoRNP: b.pagosI,
      saldoRP: b.saldoRPProcessadosE,
      saldoRNP: b.saldoRestoNaoProcessadosK
      ];
    }
}

mapaRestosPagar14.each{ chave, valor ->

if(chave.tipoAdiministracaoPoder == "EXECUTIVO"){
    incricaoExecRP = incricaoExecRP + valor.incricaoRP;
    inscricaoExecRNP = inscricaoExecRNP + valor.inscricaoRNP;
    canceladosExecRP = canceladosExecRP + valor.canceladosRP;
    cancelarosExecRNP = cancelarosExecRNP + valor.cancelarosRNP;
    pagoExecRP = pagoExecRP + valor.pagoRP;
    pagoExecRNP = pagoExecRNP + valor.pagoRNP;
    saldoExecRP = saldoExecRP + valor.saldoRP;
    saldoRExecNP = saldoRExecNP + valor.saldoRNP;
  }

if(chave.tipoAdiministracaoPoder == "LEGISLATIVO"){
    incricaoLegRP = incricaoLegRP + valor.incricaoRP;
    inscricaoLegRNP= inscricaoLegRNP + valor.inscricaoRNP;
    canceladosLegRP= canceladosLegRP + valor.canceladosRP;
    canceladosLegRNP= canceladosLegRNP + valor.cancelarosRNP;
    pagoLegRP= pagoLegRP + valor.pagoRP;
    pagoLegRNP= pagoLegRNP + valor.pagoRNP;
    saldoLegRP= saldoLegRP + valor.saldoRP;
    saldoLegRNP= saldoLegRNP + valor.saldoRNP;
  }

  incricaoTotal = incricaoTotal + valor.incricaoRP + valor.inscricaoRNP;
  canceladosTotal = canceladosTotal + valor.canceladosRP + valor.cancelarosRNP;
  pagoTotal = pagoTotal + valor.pagoRP+ valor.pagoRNP;
  saldoTotal = saldoTotal + valor.saldoRP + valor.saldoRNP;

}

  incricaoTotalRP = incricaoTotalRP + incricaoExecRP + incricaoLegRP;
  canceladosTotalRP = canceladosTotalRP + canceladosExecRP + canceladosLegRP;
  pagoTotalRP = pagoTotalRP + pagoExecRP+ pagoLegRP;
  saldoTotalRP = saldoTotalRP + saldoExecRP + saldoLegRP;

  incricaoTotalRNP = incricaoTotalRNP + inscricaoExecRNP + inscricaoLegRNP;
  canceladosTotalRNP = canceladosTotalRNP + cancelarosExecRNP + canceladosLegRNP;
  pagoTotalRNP = pagoTotalRNP + pagoExecRNP+ pagoLegRNP;
  saldoTotalRNP = saldoTotalRNP + saldoRExecNP + saldoLegRNP;
if(mostraLog){ imprimir "FIM Execucao: componenteAnexo07.geraDadosAnexo7" }
/*FIM DADOS ANEXO 07*/

//Dados do Anexo 08 -  MDE
// @FRSSC-94435  - Retirado por esse incidente
/*linha37= 0.0;
linha38= 0.0;
indicadorDespesasFundeb191= 0.0;
valorApuradoMDE= 0.0;

dadosAnexo08 = componenteAnexo08.dadosAnexo8MDE(exercicio,consolidado,listaEntidade,emissao,periodo,"N","N","0");
percorrer(dadosAnexo08[""].listaDeducoesParaFinsConstitucionais){ listaDeducoesParaFinsConstitucionais ->  
 linha37 = Numeros.arredonda(listaDeducoesParaFinsConstitucionais.linha37,2);
 linha38 = listaDeducoesParaFinsConstitucionais.linha38;
}

percorrer(dadosAnexo08[""].listaDespesasFUNDEB){ listaDespesasFUNDEB ->  
total60Empenhada = listaDespesasFUNDEB.total60Empenhada;
 total60Liquidada = listaDespesasFUNDEB.total60Liquidada;
}

percorrer(dadosAnexo08[""].listaDeducoesIndicadores){ listaDeducoesIndicadores ->  
 indicadorDespesasFundeb191 = listaDeducoesIndicadores.indicadorDespesasFundeb191;
}

se(mesParametro == 12){
valorApuradoMDE = total60Empenhada;
}senao{
  valorApuradoMDE = total60Liquidada;
}*/

//Dados do Anexo 08 -  MDE
linha37 = 0.0;
linha38 = 0.0;
indicadorDespesasFundeb191 = 0.0;
valorApuradoMDE = 0.0;

linha29_aplicado = 0.0;
linha29_perc_aplicado = 0.0;
indicadorFundeb15Deducao = 0.0;
indicadorFundeb15Percentual = 0.0;
indicadorFundeb16Deducao = 0.0;
indicadorFundeb16Percentual = 0.0;
indicadorFundeb17Deducao = 0.0;
indicadorFundeb17Percentual = 0.0;

if(mostraLog){ imprimir "INICIO Execucao: componenteAnexo08.dadosAnexo8MDE" }

dadosAnexo08 = componenteAnexo08.dadosAnexo8MDE(
    exercicio: exercicio, 
    consolidado: (consolidado == "S-STN" ? "S" : consolidado), 
    listaEntidade: listaEntidade, 
    emissao: emissao, 
    periodo: periodo, 
    transfConsorcio: "N", 
    ehPortalGestor: "N", 
    codigoAssinatura: "0", 
    mostraLog: mostraLog, 
    ratearDespesas: ratearDespesas,
    matriculasEducacaoInfantilCreche: matriculasEducacaoInfantilCreche,
    matriculasEducacaoInfantilPreEscola: matriculasEducacaoInfantilPreEscola, 
    matriculasEnsinoFundamental: matriculasEnsinoFundamental,
    matriculasEnsinoMedio: matriculasEnsinoMedio,
    matriculasEnsinoProfissional: matriculasEnsinoProfissional, 
    matriculasEnsinoSuperior: matriculasEnsinoSuperior,
    matriculasEducacaoJovensAdultos: matriculasEducacaoJovensAdultos,
    matriculasEducacaoEspecial: matriculasEducacaoEspecial);

linha29_aplicado = dadosAnexo08[""].listaLimiteMinimoConstitucional[0].linha29_aplicado;
linha29_perc_aplicado = dadosAnexo08[""].listaLimiteMinimoConstitucional[0].linha29_perc_aplicado;
indicadorFundeb15Deducao = dadosAnexo08[""].listaDeducoesIndicadoresFundeb[0].indicadorFundeb15Deducao;
indicadorFundeb15Percentual = dadosAnexo08[""].listaDeducoesIndicadoresFundeb[0].indicadorFundeb15Percentual;
indicadorFundeb16Deducao = dadosAnexo08[""].listaDeducoesIndicadoresFundeb[0].indicadorFundeb16Deducao;
indicadorFundeb16Percentual = dadosAnexo08[""].listaDeducoesIndicadoresFundeb[0].indicadorFundeb16Percentual;
indicadorFundeb17Deducao = dadosAnexo08[""].listaDeducoesIndicadoresFundeb[0].indicadorFundeb17Deducao;
indicadorFundeb17Percentual = dadosAnexo08[""].listaDeducoesIndicadoresFundeb[0].indicadorFundeb17Percentual;

if(mostraLog){
    imprimir "linha29_aplicado: $linha29_aplicado"
    imprimir "linha29_perc_aplicado: $linha29_perc_aplicado"
    imprimir "indicadorFundeb15Deducao: $indicadorFundeb15Deducao"
    imprimir "indicadorFundeb15Percentual: $indicadorFundeb15Percentual"
    imprimir "indicadorFundeb16Deducao: $indicadorFundeb16Deducao"
    imprimir "indicadorFundeb16Percentual: $indicadorFundeb16Percentual"
    imprimir "indicadorFundeb17Deducao: $indicadorFundeb17Deducao"
    imprimir "indicadorFundeb17Percentual: $indicadorFundeb17Percentual"
  }

if(mostraLog){ imprimir "FIM Execucao: componenteAnexo08.dadosAnexo8MDE" }
// DADOS DO ANEXO 10 - Demonstrativo da Projeção Atuarial do Regime Próprio de Previdência dos Servidores

exercicio10 = (exercicioAnt + 9)
exercicio20 = (exercicioAnt + 19)
exercicio35 = (exercicioAnt + 34)

projecaoReceitaPrevidenciario = 0.0;
projecaoReceitaPrevidenciario10 = 0.0;
projecaoReceitaPrevidenciario20 = 0.0;
projecaoReceitaPrevidenciario35 = 0.0;
projecaoDespesaPrevidenciario = 0.0;
projecaoDespesaPrevidenciario10 = 0.0;
projecaoDespesaPrevidenciario20 = 0.0;
projecaoDespesaPrevidenciario35 = 0.0;
projecaoResultadoPrevidenciario = 0.0;
projecaoResultadoPrevidenciario10 = 0.0;
projecaoResultadoPrevidenciario20 = 0.0;
projecaoResultadoPrevidenciario35 = 0.0;
projecaoReceitaFinanceiro = 0.0;
projecaoReceitaFinanceiro10 = 0.0;
projecaoReceitaFinanceiro20 = 0.0;
projecaoReceitaFinanceiro35 = 0.0;
projecaoDespesaFinanceiro = 0.0;
projecaoDespesaFinanceiro10 = 0.0;
projecaoDespesaFinanceiro20 = 0.0;
projecaoDespesaFinanceiro35 = 0.0;
projecaoResultadoFinanceiro = 0.0;
projecaoResultadoFinanceiro10 = 0.0;
projecaoResultadoFinanceiro20 = 0.0;
projecaoResultadoFinanceiro35 = 0.0;

if(mostraLog){ imprimir "INICIO Execucao: componenteAnexo10.dadosAnexo10RREO" }
dadosAnexo10 = componenteAnexo10.dadosAnexo10RREO(exercicioAno: exercicio, segregacao: segregacao, assinatura: null, mostraLog: mostraLog);

for(itemProjecao in dadosAnexo10[""].listaProjecao){

  if(itemProjecao.ano == exercicioAnt){
    projecaoReceitaPrevidenciario = itemProjecao.valorReceita
    projecaoDespesaPrevidenciario = itemProjecao.valorDespesa
    projecaoResultadoPrevidenciario = itemProjecao.valorResultado
  } else if(itemProjecao.ano == exercicio10){
            projecaoReceitaPrevidenciario10 = itemProjecao.valorReceita
            projecaoDespesaPrevidenciario10 = itemProjecao.valorDespesa
            projecaoResultadoPrevidenciario10 = itemProjecao.valorResultado
          } else if(itemProjecao.ano == exercicio20){
                    projecaoReceitaPrevidenciario20 = itemProjecao.valorReceita
                    projecaoDespesaPrevidenciario20 = itemProjecao.valorDespesa
                    projecaoResultadoPrevidenciario20 = itemProjecao.valorResultado
                  } else if(itemProjecao.ano == exercicio35){
                            projecaoReceitaPrevidenciario35 = itemProjecao.valorReceita
                            projecaoDespesaPrevidenciario35 = itemProjecao.valorDespesa
                            projecaoResultadoPrevidenciario35 = itemProjecao.valorResultado
                  }

}

for(itemProjecaoFinanceiro in dadosAnexo10[""].listaProjecaoFinanceiro){

  if(itemProjecaoFinanceiro.ano == exercicioAnt){
    projecaoReceitaFinanceiro = itemProjecaoFinanceiro.valorReceita
    projecaoDespesaFinanceiro = itemProjecaoFinanceiro.valorDespesa
    projecaoResultadoFinanceiro = itemProjecaoFinanceiro.valorResultado
  } else if(itemProjecaoFinanceiro.ano == exercicio10){
            projecaoReceitaFinanceiro10 = itemProjecaoFinanceiro.valorReceita
            projecaoDespesaFinanceiro10 = itemProjecaoFinanceiro.valorDespesa
            projecaoResultadoFinanceiro10 = itemProjecaoFinanceiro.valorResultado
          } else if(itemProjecaoFinanceiro.ano == exercicio20){
                    projecaoReceitaFinanceiro20 = itemProjecaoFinanceiro.valorReceita
                    projecaoDespesaFinanceiro20 = itemProjecaoFinanceiro.valorDespesa
                    projecaoResultadoFinanceiro20 = itemProjecaoFinanceiro.valorResultado
                  } else if(itemProjecaoFinanceiro.ano == exercicio35){
                            projecaoReceitaFinanceiro35 = itemProjecaoFinanceiro.valorReceita
                            projecaoDespesaFinanceiro35 = itemProjecaoFinanceiro.valorDespesa
                            projecaoResultadoFinanceiro35 = itemProjecaoFinanceiro.valorResultado
                  }

}

if(mostraLog){
  /*imprimir "projecaoReceitaPrevidenciario: $projecaoReceitaPrevidenciario"
  imprimir "projecaoDespesaPrevidenciario: $projecaoDespesaPrevidenciario"
  imprimir "projecaoResultadoPrevidenciario: $projecaoResultadoPrevidenciario"

  imprimir "projecaoReceitaPrevidenciario10: $projecaoReceitaPrevidenciario10"
  imprimir "projecaoDespesaPrevidenciario10: $projecaoDespesaPrevidenciario10"
  imprimir "projecaoResultadoPrevidenciario10: $projecaoResultadoPrevidenciario10"

  imprimir "projecaoReceitaPrevidenciario20: $projecaoReceitaPrevidenciario20"
  imprimir "projecaoDespesaPrevidenciario20: $projecaoDespesaPrevidenciario20"
  imprimir "projecaoResultadoPrevidenciario20: $projecaoResultadoPrevidenciario20"

  imprimir "projecaoReceitaPrevidenciario35: $projecaoReceitaPrevidenciario35"
  imprimir "projecaoDespesaPrevidenciario35: $projecaoDespesaPrevidenciario35"
  imprimir "projecaoResultadoPrevidenciario35: $projecaoResultadoPrevidenciario35"

  imprimir "projecaoReceitaFinanceiro: $projecaoReceitaFinanceiro"
  imprimir "projecaoDespesaFinanceiro: $projecaoDespesaFinanceiro"
  imprimir "projecaoResultadoFinanceiro: $projecaoResultadoFinanceiro"

  imprimir "projecaoReceitaFinanceiro10: $projecaoReceitaFinanceiro10"
  imprimir "projecaoDespesaFinanceiro10: $projecaoDespesaFinanceiro10"
  imprimir "projecaoResultadoFinanceiro10: $projecaoResultadoFinanceiro10"

  imprimir "projecaoReceitaFinanceiro20: $projecaoReceitaFinanceiro20"
  imprimir "projecaoDespesaFinanceiro20: $projecaoDespesaFinanceiro20"
  imprimir "projecaoResultadoFinanceiro20: $projecaoResultadoFinanceiro20"

  imprimir "projecaoReceitaFinanceiro35: $projecaoReceitaFinanceiro35"
  imprimir "projecaoDespesaFinanceiro35: $projecaoDespesaFinanceiro35"
  imprimir "projecaoResultadoFinanceiro35: $projecaoResultadoFinanceiro35"*/
}

if(mostraLog){ imprimir "FIM Execucao: componenteAnexo10.dadosAnexo10RREO" }


//Dados Anexo 11
totalReceitasAlienacaAtivosRealizada = 0.0;
saldoTotalReceitasAlienacaAtivos = 0.0;
totalAplicaRecAlienacAtivosEmpenhada = 0.0;
saldoTotalAplicaRecAlienacAtivos = 0.0;

if(mostraLog){ imprimir "INICIO Execucao: componenteAnexo11.dadosAnexo11" }
dadosAnexo11 = componenteAnexo11.dadosAnexo11(exercicio: exercicio, consolidado: (consolidado == "S-STN" ? "S" : consolidado), entidade: listaEntidade.join(','), tipoPeriodo: emissao, periodo: periodo, valorRCLManual: 0.00, codigoAssinatura: "0", mostraLog: mostraLog);

  percorrer(dadosAnexo11){ dadosAnexo11 ->  
    totalReceitasAlienacaAtivosRealizada = dadosAnexo11.totalReceitasAlienacaAtivosRealizada;
    saldoTotalReceitasAlienacaAtivos = dadosAnexo11.saldoTotalReceitasAlienacaAtivos;
    totalAplicaRecAlienacAtivosEmpenhada = dadosAnexo11.totalAplicaRecAlienacAtivosEmpenhada;
    saldoTotalAplicaRecAlienacAtivos = dadosAnexo11.saldoTotalAplicaRecAlienacAtivos; 
  }
if(mostraLog){ imprimir "FIM Execucao: componenteAnexo11.dadosAnexo11" }

//DADOS ANEXO 12 - SAÚDE
q4_resumo_desp_emp_ate = 0.0;
q4_resumo_desp_liq_ate = 0.0;
quadro3_percentualEmp = 0.0;
quadro3_percentualLiq = 0.0;
q4_resumo_acoes_serv_publico_per = 0.0;
valorApuradoSaude = 0.0;

if(mostraLog){ imprimir "INICIO Execucao: componenteAnexo12.dadosAnexo12RREO" }
dadosAnexo12 = componenteAnexo12.dadosAnexo12RREO(exercicio: exercicio, consolidado: (consolidado == "S-STN" ? "S" : consolidado), listaEntidade: listaEntidade, tipoPeriodo: emissao, periodo: periodo, transfConsorcio: transfConsorcio, percentulal_leiOrgan: 0.0, codigoAssinatura: "0", mostraLog: mostraLog);

def ANEXO12_QUADRO1 = dadosAnexo12.MAP_QUADRO1;
def ANEXO12_QUADRO3 = dadosAnexo12.MAP_QUADRO3;

def quadro1_ate_numerico = ANEXO12_QUADRO1["TOTAL_GERAL"].ate

def q4_resumo_desp_emp_ate = ANEXO12_QUADRO3["TOTAL_GERAL"].empenhada
def q4_resumo_desp_liq_ate = ANEXO12_QUADRO3["TOTAL_GERAL"].liquidada

def quadro3_percentualEmp = ((q4_resumo_desp_emp_ate == 0.00 || quadro1_ate_numerico == 0.00) ? 0.00 : ((q4_resumo_desp_emp_ate/quadro1_ate_numerico) * 100))
def quadro3_percentualLiq = ((q4_resumo_desp_liq_ate == 0.00 || quadro1_ate_numerico == 0.00) ? 0.00 : ((q4_resumo_desp_liq_ate/quadro1_ate_numerico) * 100))

  if(mesParametro == 12){
    valorApuradoSaude = q4_resumo_desp_emp_ate;
    q4_resumo_acoes_serv_publico_per = Numeros.arredonda(quadro3_percentualEmp,2); 
  }else{
    valorApuradoSaude = q4_resumo_desp_liq_ate;
    q4_resumo_acoes_serv_publico_per = Numeros.arredonda(quadro3_percentualLiq,2); 
  }

if(mostraLog){ imprimir "INICIO Execucao: componenteAnexo12.dadosAnexo12RREO" }

fonte.inserirLinha([
  valorPrevisaoInicial: valorPrevisaoInicial,
  valorPrevisaoAtualizada: valorPrevisaoAtualizada,
  valorReceitasRealizadas: valorReceitasRealizadas,
  valorDotacaoInicial: valorDotacaoInicial,
  valorDotacaoAtualizada: valorDotacaoAtualizada,
  valorDespesasEmpenhadas: valorDespesasEmpenhadas,
  valorDespesasLiquidadas: valorDespesasLiquidadas,
  valorDespesasPagas: valorDespesasPagas,
  saldosExercicioAnterior: saldosExercicioAnterior,
  valorRCL: valorRCL,
  valorRCLAjustada: valorRCLAjustada,
  valorRCLAjustadaPessoal: valorRCLAjustadaPessoal,
  deficit: deficit,
  superavit: superavit,
  totalResultadoPrimarioSemRPPS: totalResultadoPrimarioSemRPPS,
  resultadoNominalExercicioAnterior: resultadoNominalExercicioAnterior,
  valorresultadoPrimarioLDO: valorresultadoPrimarioLDO,
  valorresultadoNominalLDO: valorresultadoNominalLDO,
  percentualResultadoPrimario: percentualResultadoPrimario,
  percentualResultadoNominal: percentualResultadoNominal,
  incricaoExecRP: incricaoExecRP,
  inscricaoExecRNP: inscricaoExecRNP,
  canceladosExecRP: canceladosExecRP,
  cancelarosExecRNP: cancelarosExecRNP,
  pagoExecRP: pagoExecRP,
  pagoExecRNP: pagoExecRNP,
  saldoExecRP: saldoExecRP,
  saldoRExecNP: saldoRExecNP,
  incricaoLegRP: incricaoLegRP,
  inscricaoLegRNP: inscricaoLegRNP,
  canceladosLegRP: canceladosLegRP,
  canceladosLegRNP: canceladosLegRNP,
  pagoLegRP: pagoLegRP,
  pagoLegRNP: pagoLegRNP,
  saldoLegRP: saldoLegRP,
  saldoLegRNP: saldoLegRNP,
  incricaoTotal: incricaoTotal,
  canceladosTotal: canceladosTotal,
  pagoTotal: pagoTotal,
  saldoTotal: saldoTotal,
  linha29_aplicado: linha29_aplicado,
  linha29_perc_aplicado: linha29_perc_aplicado,
  indicadorFundeb15Deducao: indicadorFundeb15Deducao,
  indicadorFundeb15Percentual: indicadorFundeb15Percentual,
  indicadorFundeb16Deducao: indicadorFundeb16Deducao,
  indicadorFundeb16Percentual: indicadorFundeb16Percentual,
  indicadorFundeb17Deducao: indicadorFundeb17Deducao,
  indicadorFundeb17Percentual: indicadorFundeb17Percentual,
  valorReceitaRealizada09: valorReceitaRealizada09,
  valorSaldoRealizado09: valorSaldoRealizado09,
  valorEmpenhado09: valorEmpenhado09,
  valorSaldo09: valorSaldo09,
  q4_resumo_acoes_serv_publico_per: q4_resumo_acoes_serv_publico_per,
  valorApuradoSaude: valorApuradoSaude,
  totalReceitasAlienacaAtivosRealizada: totalReceitasAlienacaAtivosRealizada,
  saldoTotalReceitasAlienacaAtivos: saldoTotalReceitasAlienacaAtivos,
  totalAplicaRecAlienacAtivosEmpenhada: totalAplicaRecAlienacAtivosEmpenhada,
  saldoTotalAplicaRecAlienacAtivos: saldoTotalAplicaRecAlienacAtivos,
  totalReceitasPrevidenciariasAnteriorPP: totalReceitasPrevidenciariasAnteriorPP,
  totalReceitasPrevidenciariasAnteriorPF: totalReceitasPrevidenciariasAnteriorPF,
  totalDespesasPrevidenciariasEmpenhadaAntPP: totalDespesasPrevidenciariasEmpenhadaAntPP,
  totalDespesasPrevidenciariasLiquidadaAntPP: totalDespesasPrevidenciariasLiquidadaAntPP,
  totalDespesasPrevidenciariasPagaAntPP: totalDespesasPrevidenciariasPagaAntPP,
  resultadoPrevidenciarioAntPP: resultadoPrevidenciarioAntPP,
  totalDespesasPrevidenciariasEmpenhadaAntPF: totalDespesasPrevidenciariasEmpenhadaAntPF,
  totalDespesasPrevidenciariasLiquidadaAntPF: totalDespesasPrevidenciariasLiquidadaAntPF,
  totalDespesasPrevidenciariasPagaAntPF: totalDespesasPrevidenciariasPagaAntPF,
  resultadoPrevidenciarioAntPF: resultadoPrevidenciarioAntPF,
  incricaoTotalRP: incricaoTotalRP,
  canceladosTotalRP: canceladosTotalRP,
  pagoTotalRP: pagoTotalRP,
  saldoTotalRP: saldoTotalRP,
  incricaoTotalRNP: incricaoTotalRNP,
  canceladosTotalRNP: canceladosTotalRNP,
  pagoTotalRNP: pagoTotalRNP,
  saldoTotalRNP: saldoTotalRNP,
  exercicioAnt: exercicioAnt,
  exercicio10: exercicio10,
  exercicio20: exercicio20,
  exercicio35: exercicio35,
  projecaoReceitaPrevidenciario: projecaoReceitaPrevidenciario,
  projecaoReceitaPrevidenciario10: projecaoReceitaPrevidenciario10,
  projecaoReceitaPrevidenciario20: projecaoReceitaPrevidenciario20,
  projecaoReceitaPrevidenciario35: projecaoReceitaPrevidenciario35,
  projecaoDespesaPrevidenciario: projecaoDespesaPrevidenciario,
  projecaoDespesaPrevidenciario10: projecaoDespesaPrevidenciario10,
  projecaoDespesaPrevidenciario20: projecaoDespesaPrevidenciario20,
  projecaoDespesaPrevidenciario35: projecaoDespesaPrevidenciario35,
  projecaoResultadoPrevidenciario: projecaoResultadoPrevidenciario,
  projecaoResultadoPrevidenciario10: projecaoResultadoPrevidenciario10,
  projecaoResultadoPrevidenciario20: projecaoResultadoPrevidenciario20,
  projecaoResultadoPrevidenciario35: projecaoResultadoPrevidenciario35,
  projecaoReceitaFinanceiro: projecaoReceitaFinanceiro,
  projecaoReceitaFinanceiro10: projecaoReceitaFinanceiro10,
  projecaoReceitaFinanceiro20: projecaoReceitaFinanceiro20,
  projecaoReceitaFinanceiro35: projecaoReceitaFinanceiro35,
  projecaoDespesaFinanceiro: projecaoDespesaFinanceiro,
  projecaoDespesaFinanceiro10: projecaoDespesaFinanceiro10,
  projecaoDespesaFinanceiro20: projecaoDespesaFinanceiro20,
  projecaoDespesaFinanceiro35: projecaoDespesaFinanceiro35,
  projecaoResultadoFinanceiro: projecaoResultadoFinanceiro,
  projecaoResultadoFinanceiro10: projecaoResultadoFinanceiro10,
  projecaoResultadoFinanceiro20: projecaoResultadoFinanceiro20,
  projecaoResultadoFinanceiro35: projecaoResultadoFinanceiro35,
  listaAssinaturas: listaAssinaturas
]); 

retornar fonte