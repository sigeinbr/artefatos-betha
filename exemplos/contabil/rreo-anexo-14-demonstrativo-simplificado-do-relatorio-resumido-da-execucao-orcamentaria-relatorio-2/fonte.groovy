componenteAnexo14 = Scripts.componente_rreo_anexo14_2019.importar();
componenteAnexo03 = Scripts.componente_rreo_anexo3_2019.importar();
componenteAnexo04 = Scripts.componente_rreo_anexo4_2019.importar();
componenteAnexo06 = Scripts.componente_rreo_anexo6_2019.importar();
componenteAnexo07 = Scripts.componente_rreo_anexo7_2019.importar();
componenteAnexo08 = Scripts.componente_rreo_anexo8_2019.importar();
componenteAnexo10 = importar ("componente_rreo_anexo10_2019");
componenteAnexo11 = Scripts.componente_rreo_anexo11_2019.importar()
componenteAnexo12 = Scripts.componente_rreo_anexo12_2019.importar();

//PARAMETROS
exercicio       = parametros.exercicio.valor;
consolidado     = parametros.consolidado?.selecionado?.valor;
entidadesLista  = parametros.entidadesLista?.valor?:nulo;
emissao         = parametros.emissao?.selecionado?.valor?:nulo;
periodo         = parametros.periodo.valor;
codigoAssinatura = parametros.assinatura?.valor?:nulo;
resultadoPrimarioLDO = parametros.resultadoPrimarioLDO?.valor?:nulo; 
resultadoNominalLDO = parametros.resultadoNominalLDO?.valor?:nulo;
segregacao = parametros.segregacao?.selecionado?.valor?:nulo;
transfConsorcio = parametros.transfConsorcio?.selecionado?.valor?:nulo;
exercicioAnt = (exercicio - 1);
auxConsolidado = consolidado;


noMes = "";
periodoExtenso = "";

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

 // montando o parâmetro do mes por periodo
  // mensal
  se(emissao == "M" && (periodo >= 1 || periodo < 12)) {
     mesParametro = periodo;
  }
  se (emissao == "M" && periodo >= 12) {
     mesParametro = 12;
  }
  // bimestral 
    se(emissao == "B" && (periodo == 1 || periodo == 2 || periodo == 3 || periodo == 4 || periodo == 5 || periodo == 6)) {
     mesParametro = (periodo*2);
  }
  se(emissao == "B" && periodo > 6) {
     mesParametro = 12;
  }
  // trimestral
  se(emissao == "T" && (periodo == 1 || periodo == 2 || periodo == 3 || periodo == 4)) {
   mesParametro = (periodo*3);
  }
  se (emissao == "T" && periodo > 4) {
     mesParametro = 12;
  }
  // quadrimestral
  se(emissao == "Q" && (periodo == 1 || periodo == 2 || periodo == 3)) {
   mesParametro = (periodo*4);
  }
  se (emissao == "Q" && periodo > 3) {
     mesParametro = 12;
  }
  //semestral
  se(emissao == "S" && (periodo == 1 || periodo == 2)) {
   mesParametro = (periodo*6);
  }
  se (emissao == "S" && periodo > 2) {
     mesParametro = 12;
  }

mesAuxiliar = (""+mesParametro);

// pré defininndo as entidades conforme os parâmetros
//Data atual a ser gerada no Relatório
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "";

imprimir entidadesLista

se(consolidado == "N" && entidadesLista != nulo){
  criterioEntidades = "id in ($entidadesLista)"
}senao{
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


/*LISTA ASSINATURAS*/
listaAssinaturas = [];
se (codigoAssinatura != nulo){
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $codigoAssinatura";
}senao{
  criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
}

camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento)";
ordenacaoAssinantes = "assinante.ordem asc";

assinantes = Dados.contabilidade
.v1
.assinatura
.busca(criterio: criteriosAssinantes,
       campos: camposAssinantes,
       ordenacao: ordenacaoAssinantes);

percorrer(assinantes) { a ->
  listaAssinaturas << [
    nome: a.assinante.nome,
    cpf: a.assinante.cpfFormatado,
    funcao: a.assinante.funcao,
    complemento: a.assinante.complemento
  ];
}

esquema = [
  valorPrevisaoInicial:  Esquema.numero,
  valorPrevisaoAtualizada:  Esquema.numero,
  valorReceitasRealizadas:  Esquema.numero,
  valorDotacaoInicial:  Esquema.numero,
  valorCreditosAdicionais:  Esquema.numero,
  valorDotacaoAtualizada:  Esquema.numero,
  valorDespesasEmpenhadas:  Esquema.numero,
  valorDespesasLiquidadas:  Esquema.numero,
  valorDespesasPagas:  Esquema.numero,
  saldosExercicioAnterior:  Esquema.numero,
  deficit:  Esquema.numero,
  superavit:  Esquema.numero,
  valorRCL: Esquema.numero,
  totalResultadoPrimario: Esquema.numero,
  totalResultadoNominal: Esquema.numero,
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
  linha37: Esquema.numero,
  linha38: Esquema.numero,
  indicadorDespesasFundeb191: Esquema.numero,
  valorApuradoMDE: Esquema.numero,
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
  totalDespesasPrevidenciariasAntPP: Esquema.numero,
  resultadoPrevidenciarioAntPP: Esquema.numero,
  totalDespesasPrevidenciariasAntPF: Esquema.numero,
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
    complemento: Esquema.caracter
  ]))
];

fonte = Dados.dinamico.v2.novo(esquema);

//Dados dos quadros BALANÇO FINANCEIRO / DESPESAS POR FUNÇÃO/SUB-FUNCÃO / RECEIRAS DE OPERACOES DE CREDITO E DESPESAS DE CAPITAL.
dadosAnexo14 = componenteAnexo14.dadosAnexo14(exercicio,consolidado,entidade,mesParametro);
percorrer(dadosAnexo14){ dadosAnexo14 ->
  
  valorPrevisaoInicial = dadosAnexo14.valorPrevisaoInicial;
  valorPrevisaoAtualizada = dadosAnexo14.valorPrevisaoAtualizada;
  valorReceitasRealizadas = dadosAnexo14.valorReceitasRealizadas;
  valorDotacaoInicial = dadosAnexo14.valorDotacaoInicial;
  valorCreditosAdicionais = dadosAnexo14.valorCreditosAdicionais;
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

//Dados RCL provindas do Anexo 03
dadosAnexo03 = componenteAnexo03.listaQuadroRelCompleto(exercicio,consolidado,listaEntidade,mesParametro,"0");

 percorrer(dadosAnexo03){dadosAnexo03 ->  
 valorRCL = dadosAnexo03.Receita_Corrente_Liquida_soma;
}
/*******************/

//Dados do Anexo 04 - Receitas e Despesas Previdênciárias
totalReceitasPrevidenciariasAnteriorPP= 0.0;
totalDespesasPrevidenciariasEmpenhadaAntPP= 0.0;
totalDespesasPrevidenciariasLiquidadaAntPP= 0.0;
resultadoPrevidenciarioEmpenhadaAntPP= 0.0;
resultadoPrevidenciarioLiquidadaAntPP= 0.0;
totalReceitasPrevidenciariasAnteriorPF= 0.0;
totalDespesasPrevidenciariasEmpenhadaAntPF= 0.0;
totalDespesasPrevidenciariasLiquidadaAntPF= 0.0;
resultadoPrevidenciarioEmpenhadaAntPF= 0.0;
resultadoPrevidenciarioLiquidadaAntPF= 0.0;
totalDespesasPrevidenciariasAntPP = 0.0;
resultadoPrevidenciarioAntPP = 0.0;
totalDespesasPrevidenciariasAntPF = 0.0;
resultadoPrevidenciarioAntPF= 0.0;

dadosAnexo04 = componenteAnexo04.anexo4rreo(exercicio,emissao,periodo,listaEntidade,consolidado,segregacao,"0",true);

//Plano Precidênciario
//Receitas Previdenciárias Realizadas 
percorrer(dadosAnexo04.listaReceitaAno){listaReceitaAno ->
totalReceitasPrevidenciariasAnteriorPP = listaReceitaAno.totalReceitasPrevidenciariasRealizadoPP;
} 
percorrer(totalReceitasPrevidenciariasAnteriorPP){
  totalReceitasPrevidenciariasAnteriorPP = item;
}
 //Despesas Previdenciárias Empenhadas e Resultado Previdenciário Empenhado
percorrer(dadosAnexo04.listaDespesaAno){listaDespesaAno ->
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

se(mesParametro == 12){
totalDespesasPrevidenciariasAntPP = totalDespesasPrevidenciariasEmpenhadaAntPP;
resultadoPrevidenciarioAntPP = resultadoPrevidenciarioEmpenhadaAntPP;
totalDespesasPrevidenciariasAntPF = totalDespesasPrevidenciariasEmpenhadaAntPF
resultadoPrevidenciarioAntPF = resultadoPrevidenciarioEmpenhadaAntPF
}senao{
totalDespesasPrevidenciariasAntPP = totalDespesasPrevidenciariasLiquidadaAntPP;
resultadoPrevidenciarioAntPP = resultadoPrevidenciarioLiquidadaAntPP;
totalDespesasPrevidenciariasAntPF = totalDespesasPrevidenciariasLiquidadaAntPF
resultadoPrevidenciarioAntPF = resultadoPrevidenciarioLiquidadaAntPF
}

//Dados do Anexo 06 - Resultado Primário e Nominal
valorresultadoPrimarioLDO = 0.0;
valorresultadoNominalLDO = 0.0;
percentualResultadoNominal = 0.0;
percentualResultadoPrimario = 0.0; 


dadosAnexo06 = componenteAnexo06.dadosResultadoPrimarioNominal(listaEntidade,entidade,consolidado,exercicio,exercicioAnt,mesAuxiliar,"0",auxConsolidado);
 percorrer(dadosAnexo06){ dadosAnexo06 ->  
 
 totalResultadoPrimario = dadosAnexo06.totalResultadoPrimario;
 totalResultadoNominal = dadosAnexo06.totalResultadoNominal; 
}

//Valor digitado manualmente na emissão do relatório.
se(resultadoPrimarioLDO != nulo || resultadoPrimarioLDO >0){
 valorresultadoPrimarioLDO = resultadoPrimarioLDO
}

se(resultadoNominalLDO != nulo || resultadoNominalLDO >0){
 valorresultadoNominalLDO = resultadoNominalLDO
}

se(totalResultadoPrimario >0 && valorresultadoPrimarioLDO > 0){percentualResultadoPrimario = (totalResultadoPrimario/valorresultadoPrimarioLDO) * 100;}
se(totalResultadoNominal >0 && valorresultadoNominalLDO > 0){percentualResultadoNominal = (totalResultadoNominal/valorresultadoNominalLDO) * 100;}
percentualResultadoPrimario = Numeros.arredonda(percentualResultadoPrimario,2);
percentualResultadoNominal = Numeros.arredonda(percentualResultadoNominal,2);
/*******************/

//Dados do Anexo 07
incricaoExecRP= 0.0;
inscricaoExecRNP= 0.0;
canceladosExecRP= 0.0;
cancelarosExecRNP= 0.0;
pagoExecRP= 0.0;
pagoExecRNP= 0.0;
saldoExecRP= 0.0;
saldoRExecNP= 0.0;
incricaoLegRP= 0.0;
inscricaoLegRNP= 0.0;
canceladosLegRP= 0.0;
canceladosLegRNP= 0.0;
pagoLegRP= 0.0;
pagoLegRNP= 0.0;
saldoLegRP= 0.0;
saldoLegRNP= 0.0;
incricaoTotal= 0.0;
canceladosTotal= 0.0;
pagoTotal= 0.0;
saldoTotal= 0.0;
incricaoTotalRP= 0.0;
canceladosTotalRP= 0.0;
pagoTotalRP= 0.0;
saldoTotalRP= 0.0;
incricaoTotalRNP= 0.0;
canceladosTotalRNP= 0.0;
pagoTotalRNP= 0.0;
saldoTotalRNP= 0.0;
mapaRestosPagar14 = [:]

dadosAnexo07 = componenteAnexo07.geraDadosAnexo7(exercicio,consolidado,listaEntidade,mesAuxiliar,"0")
dadosAnexo07.each{a , b ->

chaveRestos14 = [
  tipoAdiministracaoPoder: b.tipoAdiministracaoPoder
]

se(mapaRestosPagar14[chaveRestos14]){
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
    }senao{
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

mapaRestosPagar14.each{chave, valor ->

se(chave.tipoAdiministracaoPoder == "EXECUTIVO"){
  incricaoExecRP = incricaoExecRP + valor.incricaoRP;
  inscricaoExecRNP= inscricaoExecRNP + valor.inscricaoRNP;
  canceladosExecRP= canceladosExecRP + valor.canceladosRP;
  cancelarosExecRNP= cancelarosExecRNP + valor.cancelarosRNP;
  pagoExecRP= pagoExecRP + valor.pagoRP;
  pagoExecRNP= pagoExecRNP + valor.pagoRNP;
  saldoExecRP= saldoExecRP + valor.saldoRP;
  saldoRExecNP= saldoRExecNP + valor.saldoRNP;
  }

se(chave.tipoAdiministracaoPoder == "LEGISLATIVO"){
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
  pagoTotal= pagoTotal + valor.pagoRP+ valor.pagoRNP;
  saldoTotal= saldoTotal + valor.saldoRP + valor.saldoRNP;
}

  incricaoTotalRP = incricaoTotalRP + incricaoExecRP + incricaoLegRP;
  canceladosTotalRP = canceladosTotalRP + canceladosExecRP + canceladosLegRP;
  pagoTotalRP= pagoTotalRP + pagoExecRP+ pagoLegRP;
  saldoTotalRP= saldoTotalRP + saldoExecRP + saldoLegRP;

  incricaoTotalRNP = incricaoTotalRNP + inscricaoExecRNP + inscricaoLegRNP;
  canceladosTotalRNP = canceladosTotalRNP + cancelarosExecRNP + canceladosLegRNP;
  pagoTotalRNP= pagoTotalRNP + pagoExecRNP+ pagoLegRNP;
  saldoTotalRNP= saldoTotalRNP + saldoRExecNP + saldoLegRNP;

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
linha37= 0.0;
linha38= 0.0;
indicadorDespesasFundeb191= 0.0;
valorApuradoMDE= 0.0;

dadosAnexo08 = componenteAnexo08.dadosAnexo8MDE(exercicio,consolidado,listaEntidade,emissao,periodo,"N","N","0");
percorrer(dadosAnexo08[""].listaDeducoesParaFinsConstitucionais){ listaDeducoesParaFinsConstitucionais ->  
 linha38 = Numeros.arredonda(listaDeducoesParaFinsConstitucionais.linha37,2);
 linha37 = Numeros.arredonda(listaDeducoesParaFinsConstitucionais.linha36,2);
}

percorrer(dadosAnexo08[""].listaDespesasFUNDEB){ listaDespesasFUNDEB ->  
 total60Empenhada = listaDespesasFUNDEB.total60Empenhada;
 total60Liquidada = listaDespesasFUNDEB.total60Liquidada;
}

percorrer(dadosAnexo08[""].listaDeducoesIndicadores){ listaDeducoesIndicadores ->  
 indicadorDespesasFundeb191 = listaDeducoesIndicadores.indicadorDespesasFundeb191;
 restoFundeb60 = listaDeducoesIndicadores.restoFundeb60;
 superavitFundeb60 = listaDeducoesIndicadores.superavitFundeb60;
}

valorApuradoMDE = mesParametro == 12
  ? total60Empenhada - (restoFundeb60 + superavitFundeb60)
  : total60Liquidada - (restoFundeb60 + superavitFundeb60);


// DADOS DO ANEXO 10 - Demonstrativo da Projeção Atuarial do Regime Próprio de Previdência dos Servidores

if(mostraLog){ imprimir "ANEXO 10 - INICIO" }
if(mostraLog){ imprimir "PARAMETROS AN10: exercicioAno: $exercicio | segregacao: $segregacao | assinatura: null | mostraLog: $mostraLog " }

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
  imprimir "projecaoReceitaPrevidenciario: $projecaoReceitaPrevidenciario"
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
  imprimir "projecaoResultadoFinanceiro35: $projecaoResultadoFinanceiro35"
}

if(mostraLog){ imprimir "ANEXO 10 - FIM" }


//Dados Anexo 11
totalReceitasAlienacaAtivosRealizada= 0.0;
saldoTotalReceitasAlienacaAtivos= 0.0;
totalAplicaRecAlienacAtivosEmpenhada= 0.0;
saldoTotalAplicaRecAlienacAtivos= 0.0;

dadosAnexo11 = componenteAnexo11.dadosAnexo11(exercicio,consolidado,entidade,emissao,periodo,0.00,"0");

percorrer(dadosAnexo11){ dadosAnexo11 ->  
 totalReceitasAlienacaAtivosRealizada = dadosAnexo11.totalReceitasAlienacaAtivosRealizada;
 saldoTotalReceitasAlienacaAtivos = dadosAnexo11.saldoTotalReceitasAlienacaAtivos;
 totalAplicaRecAlienacAtivosEmpenhada = dadosAnexo11.totalAplicaRecAlienacAtivosEmpenhada;
 saldoTotalAplicaRecAlienacAtivos = dadosAnexo11.saldoTotalAplicaRecAlienacAtivos; 
}

//DADOS ANEXO 12 - SAÚDE
q4_resumo_desp_emp_ate= 0.0;
q4_resumo_desp_liq_ate= 0.0;
q4_resumo_acoes_serv_publico_per= 0.0;
valorApuradoSaude= 0.0;

dadosAnexo12 = componenteAnexo12.dadosAnexo12RREO(exercicio,consolidado,listaEntidade,emissao,periodo,transfConsorcio,"0");
 percorrer(dadosAnexo12){ dadosAnexo12 ->  
 q4_resumo_desp_emp_ate = dadosAnexo12.q4_resumo_desp_emp_ate;
 q4_resumo_desp_liq_ate = dadosAnexo12.q4_resumo_desp_liq_ate;
 q4_resumo_acoes_serv_publico_per = Numeros.arredonda(dadosAnexo12.q4_resumo_acoes_serv_publico_per,2);
 
}
se(mesParametro == 12){
valorApuradoSaude = q4_resumo_desp_emp_ate;
}senao{
  valorApuradoSaude = q4_resumo_desp_liq_ate;
}

fonte.inserirLinha([
  valorPrevisaoInicial : valorPrevisaoInicial,
  valorPrevisaoAtualizada : valorPrevisaoAtualizada,
  valorReceitasRealizadas : valorReceitasRealizadas,
  valorDotacaoInicial : valorDotacaoInicial,
  valorCreditosAdicionais : valorCreditosAdicionais,
  valorDotacaoAtualizada : valorDotacaoAtualizada,
  valorDespesasEmpenhadas : valorDespesasEmpenhadas,
  valorDespesasLiquidadas : valorDespesasLiquidadas,
  valorDespesasPagas : valorDespesasPagas,
  saldosExercicioAnterior : saldosExercicioAnterior,
  valorRCL: valorRCL,
  deficit : deficit,
  superavit : superavit,
  totalResultadoPrimario: totalResultadoPrimario,
  totalResultadoNominal: totalResultadoNominal,
  valorresultadoPrimarioLDO: valorresultadoPrimarioLDO,
  valorresultadoNominalLDO: valorresultadoNominalLDO,
  percentualResultadoPrimario: percentualResultadoNominal,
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
  linha37: linha37,
  linha38: linha38,
  indicadorDespesasFundeb191: indicadorDespesasFundeb191,
  valorApuradoMDE: valorApuradoMDE,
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
  totalDespesasPrevidenciariasAntPP: totalDespesasPrevidenciariasAntPP,
  resultadoPrevidenciarioAntPP: resultadoPrevidenciarioAntPP,
  totalDespesasPrevidenciariasAntPF: totalDespesasPrevidenciariasAntPF,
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


