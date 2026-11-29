def componenteAnexo12RREO = importar "componente_rreo_anexo12_2022";
def componenteFormatacao = importar "utilitarios_formata_texto_cloud";

def esquema = [
  descricao_tipo_periodo: Esquema.caracter,
  listQuadro1: Esquema.objeto([
    descricao: Esquema.caracter,
    inicial: Esquema.caracter,
    atualizada: Esquema.caracter,
    ate: Esquema.caracter,
    percentual: Esquema.caracter ]),
  //TOTALIZADORES DO QUADRO 1
    quadro1_inicial: Esquema.caracter,
    quadro1_atualizada: Esquema.caracter,
    quadro1_ate: Esquema.caracter,
    quadro1_percentual: Esquema.caracter,

  listQuadro2: Esquema.objeto([
    descricao: Esquema.caracter,
    inicial: Esquema.caracter,
    atualizada: Esquema.caracter,
    empenhada: Esquema.caracter,
    percentualEmp: Esquema.caracter,
    liquidada: Esquema.caracter,
    percentualLiq: Esquema.caracter,
    paga: Esquema.caracter,
    percentualPag: Esquema.caracter,
    restoNP: Esquema.caracter ]),
  //TOTALIZADORES DO QUADRO 2
    quadro2_inicial: Esquema.caracter,
    quadro2_atualizada: Esquema.caracter,
    quadro2_empenhada: Esquema.caracter,
    quadro2_percentualEmp: Esquema.caracter,
    quadro2_liquidada: Esquema.caracter,
    quadro2_percentualLiq: Esquema.caracter,
    quadro2_paga: Esquema.caracter,
    quadro2_percentualPag: Esquema.caracter,
    quadro2_restoNP: Esquema.caracter,

  listQuadro3: Esquema.objeto([
    descricao: Esquema.caracter,
    empenhada: Esquema.caracter,
    liquidada: Esquema.caracter,
    paga: Esquema.caracter ]),
  //TOTALIZADORES DO QUADRO 3
    quadro3_empenhada: Esquema.caracter,
    quadro3_liquidada: Esquema.caracter,
    quadro3_paga: Esquema.caracter,
    quadro3_lc141: Esquema.caracter,
    quadro3_leiOrganica: Esquema.caracter,
    quadro3_diferenca: Esquema.caracter,
    quadro3_diferencaEmp: Esquema.caracter,
    quadro3_diferencaLiq: Esquema.caracter,
    quadro3_diferencaPag: Esquema.caracter,
    quadro3_limite: Esquema.caracter,
    quadro3_percentualEmp: Esquema.caracter,
    quadro3_percentualLiq: Esquema.caracter,

  listQuadro4: Esquema.objeto([
    descricao: Esquema.caracter,
    inicial: Esquema.caracter,
    empenhada: Esquema.caracter,
    liquidada: Esquema.caracter,
    paga: Esquema.caracter,
    final: Esquema.caracter ]),
  //TOTALIZADORES DO QUADRO 4
    quadro4_inicial: Esquema.caracter,
    quadro4_empenhada: Esquema.caracter,
    quadro4_liquidada: Esquema.caracter,
    quadro4_paga: Esquema.caracter,
    quadro4_final: Esquema.caracter,

  listQuadro5: Esquema.objeto([
    descricao: Esquema.caracter,
    coluna1: Esquema.caracter,
    coluna2: Esquema.caracter,
    coluna3: Esquema.caracter,
    coluna4: Esquema.caracter,
    coluna5: Esquema.caracter,
    coluna6: Esquema.caracter,
    coluna7: Esquema.caracter,
    coluna8: Esquema.caracter,
    coluna9: Esquema.caracter,
    coluna10: Esquema.caracter ]),
  //TOTALIZADORES DO QUADRO 5
    quadro5_limiteXXI: Esquema.caracter,
    quadro5_limiteXXII: Esquema.caracter,
    quadro5_limiteXXIII: Esquema.caracter,

  listQuadro6: Esquema.objeto([
    descricao: Esquema.caracter,
    inicial: Esquema.caracter,
    empenhada: Esquema.caracter,
    liquidada: Esquema.caracter,
    paga: Esquema.caracter,
    final: Esquema.caracter ]),
  //TOTALIZADORES DO QUADRO 6
    quadro6_inicial: Esquema.caracter,
    quadro6_empenhada: Esquema.caracter,
    quadro6_liquidada: Esquema.caracter,
    quadro6_paga: Esquema.caracter,
    quadro6_final: Esquema.caracter,

  listQuadro7: Esquema.objeto([
    descricao: Esquema.caracter,
    inicial: Esquema.caracter,
    atualizada: Esquema.caracter,
    ate: Esquema.caracter,
    percentual: Esquema.caracter ]),
  //TOTALIZADORES DO QUADRO 7
    quadro7_inicial: Esquema.caracter,
    quadro7_atualizada: Esquema.caracter,
    quadro7_ate: Esquema.caracter,
    quadro7_percentual: Esquema.caracter,

  listQuadro8: Esquema.objeto([
    descricao: Esquema.caracter,
    inicial: Esquema.caracter,
    atualizada: Esquema.caracter,
    empenhada: Esquema.caracter,
    percentualEmp: Esquema.caracter,
    liquidada: Esquema.caracter,
    percentualLiq: Esquema.caracter,
    paga: Esquema.caracter,
    percentualPag: Esquema.caracter,
    restoNP: Esquema.caracter ]),
  //TOTALIZADORES DO QUADRO 8
    quadro8_inicial: Esquema.caracter,
    quadro8_atualizada: Esquema.caracter,
    quadro8_empenhada: Esquema.caracter,
    quadro8_percentualEmp: Esquema.caracter,
    quadro8_liquidada: Esquema.caracter,
    quadro8_percentualLiq: Esquema.caracter,
    quadro8_paga: Esquema.caracter,
    quadro8_percentualPag: Esquema.caracter,
    quadro8_restoNP: Esquema.caracter,

  listQuadro9: Esquema.objeto([
    descricao: Esquema.caracter,
    inicial: Esquema.caracter,
    atualizada: Esquema.caracter,
    empenhada: Esquema.caracter,
    percentualEmp: Esquema.caracter,
    liquidada: Esquema.caracter,
    percentualLiq: Esquema.caracter,
    paga: Esquema.caracter,
    percentualPag: Esquema.caracter,
    restoNP: Esquema.caracter ]),
  //TOTALIZADORES DO QUADRO 9
    quadro9_inicial: Esquema.caracter,
    quadro9_atualizada: Esquema.caracter,
    quadro9_empenhada: Esquema.caracter,
    quadro9_percentualEmp: Esquema.caracter,
    quadro9_liquidada: Esquema.caracter,
    quadro9_percentualLiq: Esquema.caracter,
    quadro9_paga: Esquema.caracter,
    quadro9_percentualPag: Esquema.caracter,
    quadro9_restoNP: Esquema.caracter,
    quadro9_inicialOE: Esquema.caracter,
    quadro9_atualizadaOE: Esquema.caracter,
    quadro9_empenhadaOE: Esquema.caracter,
    quadro9_percentualEmpOE: Esquema.caracter,
    quadro9_liquidadaOE: Esquema.caracter,
    quadro9_percentualLiqOE: Esquema.caracter,
    quadro9_pagaOE: Esquema.caracter,
    quadro9_percentualPagOE: Esquema.caracter,
    quadro9_restoNPOE: Esquema.caracter,
    quadro9_inicialXLVIII: Esquema.caracter,
    quadro9_atualizadaXLVIII: Esquema.caracter,
    quadro9_empenhadaXLVIII: Esquema.caracter,
    quadro9_percentualEmpXLVIII: Esquema.caracter,
    quadro9_liquidadaXLVIII: Esquema.caracter,
    quadro9_percentualLiqXLVIII: Esquema.caracter,
    quadro9_pagaXLVIII: Esquema.caracter,
    quadro9_percentualPagXLVIII: Esquema.caracter,
    quadro9_restoNPXLVIII: Esquema.caracter,
  
  listQuadro10: Esquema.objeto([
    nomeCredor: Esquema.caracter,
    descricao_tipo_periodo: Esquema.caracter,
    totalAtencaoBasica_a: Esquema.numero,
    totalAtencaoBasica_b: Esquema.numero,
    totalAtencaoBasica_pb: Esquema.numero,
    totalAtencaoBasica_c: Esquema.numero,
    totalAtencaoBasica_pc: Esquema.numero,
    totalAtencaoBasica_d: Esquema.numero,
    totalAtencaoBasica_pd: Esquema.numero,
    totalAtencaoBasica_rnp: Esquema.numero,
    atencaoBasicaDespCorrentes_a: Esquema.numero,
    atencaoBasicaDespCorrentes_b: Esquema.numero,
    atencaoBasicaDespCorrentes_pb: Esquema.numero,
    atencaoBasicaDespCorrentes_c: Esquema.numero,
    atencaoBasicaDespCorrentes_pc: Esquema.numero,
    atencaoBasicaDespCorrentes_d: Esquema.numero,
    atencaoBasicaDespCorrentes_pd: Esquema.numero,
    atencaoBasicaDespCorrentes_rnp: Esquema.numero,
    atencaoBasicaDespCapital_a: Esquema.numero,
    atencaoBasicaDespCapital_b: Esquema.numero,
    atencaoBasicaDespCapital_pb: Esquema.numero,
    atencaoBasicaDespCapital_c: Esquema.numero,
    atencaoBasicaDespCapital_pc: Esquema.numero,
    atencaoBasicaDespCapital_d: Esquema.numero,
    atencaoBasicaDespCapital_pd: Esquema.numero,
    atencaoBasicaDespCapital_rnp: Esquema.numero,
    totalAssistenciaHospitalar_a: Esquema.numero,
    totalAssistenciaHospitalar_b: Esquema.numero,
    totalAssistenciaHospitalar_pb: Esquema.numero,
    totalAssistenciaHospitalar_c: Esquema.numero,
    totalAssistenciaHospitalar_pc: Esquema.numero,
    totalAssistenciaHospitalar_d: Esquema.numero,
    totalAssistenciaHospitalar_pd: Esquema.numero,
    totalAssistenciaHospitalar_rnp: Esquema.numero,
    assistenciaHospitalarDespCorrentes_a: Esquema.numero,
    assistenciaHospitalarDespCorrentes_b: Esquema.numero,
    assistenciaHospitalarDespCorrentes_pb: Esquema.numero,
    assistenciaHospitalarDespCorrentes_c: Esquema.numero,
    assistenciaHospitalarDespCorrentes_pc: Esquema.numero,
    assistenciaHospitalarDespCorrentes_d: Esquema.numero,
    assistenciaHospitalarDespCorrentes_pd: Esquema.numero,
    assistenciaHospitalarDespCorrentes_rnp: Esquema.numero,
    assistenciaHospitalarDespCapital_a: Esquema.numero,
    assistenciaHospitalarDespCapital_b: Esquema.numero,
    assistenciaHospitalarDespCapital_pb: Esquema.numero,
    assistenciaHospitalarDespCapital_c: Esquema.numero,
    assistenciaHospitalarDespCapital_pc: Esquema.numero,
    assistenciaHospitalarDespCapital_d: Esquema.numero,
    assistenciaHospitalarDespCapital_pd: Esquema.numero,
    assistenciaHospitalarDespCapital_rnp: Esquema.numero,
    totalSuporteProfilatico_a: Esquema.numero,
    totalSuporteProfilatico_b: Esquema.numero,
    totalSuporteProfilatico_pb: Esquema.numero,
    totalSuporteProfilatico_c: Esquema.numero,
    totalSuporteProfilatico_pc: Esquema.numero,
    totalSuporteProfilatico_d: Esquema.numero,
    totalSuporteProfilatico_pd: Esquema.numero,
    totalSuporteProfilatico_rnp: Esquema.numero,
    suporteProfilaticoDespCorrentes_a: Esquema.numero,
    suporteProfilaticoDespCorrentes_b: Esquema.numero,
    suporteProfilaticoDespCorrentes_pb: Esquema.numero,
    suporteProfilaticoDespCorrentes_c: Esquema.numero,
    suporteProfilaticoDespCorrentes_pc: Esquema.numero,
    suporteProfilaticoDespCorrentes_d: Esquema.numero,
    suporteProfilaticoDespCorrentes_pd: Esquema.numero,
    suporteProfilaticoDespCorrentes_rnp: Esquema.numero,
    suporteProfilaticoDespCapital_a: Esquema.numero,
    suporteProfilaticoDespCapital_b: Esquema.numero,
    suporteProfilaticoDespCapital_pb: Esquema.numero,
    suporteProfilaticoDespCapital_c: Esquema.numero,
    suporteProfilaticoDespCapital_pc: Esquema.numero,
    suporteProfilaticoDespCapital_d: Esquema.numero,
    suporteProfilaticoDespCapital_pd: Esquema.numero,
    suporteProfilaticoDespCapital_rnp: Esquema.numero,
    totalVigilanciaSanitaria_a: Esquema.numero,
    totalVigilanciaSanitaria_b: Esquema.numero,
    totalVigilanciaSanitaria_pb: Esquema.numero,
    totalVigilanciaSanitaria_c: Esquema.numero,
    totalVigilanciaSanitaria_pc: Esquema.numero,
    totalVigilanciaSanitaria_d: Esquema.numero,
    totalVigilanciaSanitaria_pd: Esquema.numero,
    totalVigilanciaSanitaria_rnp: Esquema.numero,
    vigilanciaSanitariaDespCorrentes_a: Esquema.numero,
    vigilanciaSanitariaDespCorrentes_b: Esquema.numero,
    vigilanciaSanitariaDespCorrentes_pb: Esquema.numero,
    vigilanciaSanitariaDespCorrentes_c: Esquema.numero,
    vigilanciaSanitariaDespCorrentes_pc: Esquema.numero,
    vigilanciaSanitariaDespCorrentes_d: Esquema.numero,
    vigilanciaSanitariaDespCorrentes_pd: Esquema.numero,
    vigilanciaSanitariaDespCorrentes_rnp: Esquema.numero,
    vigilanciaSanitariaDespCapital_a: Esquema.numero,
    vigilanciaSanitariaDespCapital_b: Esquema.numero,
    vigilanciaSanitariaDespCapital_pb: Esquema.numero,
    vigilanciaSanitariaDespCapital_c: Esquema.numero,
    vigilanciaSanitariaDespCapital_pc: Esquema.numero,
    vigilanciaSanitariaDespCapital_d: Esquema.numero,
    vigilanciaSanitariaDespCapital_pd: Esquema.numero,
    vigilanciaSanitariaDespCapital_rnp: Esquema.numero,
    totalVigilanciaEpidemiologica_a: Esquema.numero,
    totalVigilanciaEpidemiologica_b: Esquema.numero,
    totalVigilanciaEpidemiologica_pb: Esquema.numero,
    totalVigilanciaEpidemiologica_c: Esquema.numero,
    totalVigilanciaEpidemiologica_pc: Esquema.numero,
    totalVigilanciaEpidemiologica_d: Esquema.numero,
    totalVigilanciaEpidemiologica_pd: Esquema.numero,
    totalVigilanciaEpidemiologica_rnp: Esquema.numero,
    vigilanciaEpidemiologicaDespCorrentes_a: Esquema.numero,
    vigilanciaEpidemiologicaDespCorrentes_b: Esquema.numero,
    vigilanciaEpidemiologicaDespCorrentes_pb: Esquema.numero,
    vigilanciaEpidemiologicaDespCorrentes_c: Esquema.numero,
    vigilanciaEpidemiologicaDespCorrentes_pc: Esquema.numero,
    vigilanciaEpidemiologicaDespCorrentes_d: Esquema.numero,
    vigilanciaEpidemiologicaDespCorrentes_pd: Esquema.numero,
    vigilanciaEpidemiologicaDespCorrentes_rnp: Esquema.numero,
    vigilanciaEpidemiologicaDespCapital_a: Esquema.numero,
    vigilanciaEpidemiologicaDespCapital_b: Esquema.numero,
    vigilanciaEpidemiologicaDespCapital_pb: Esquema.numero,
    vigilanciaEpidemiologicaDespCapital_c: Esquema.numero,
    vigilanciaEpidemiologicaDespCapital_pc: Esquema.numero,
    vigilanciaEpidemiologicaDespCapital_d: Esquema.numero,
    vigilanciaEpidemiologicaDespCapital_pd: Esquema.numero,
    vigilanciaEpidemiologicaDespCapital_rnp: Esquema.numero,
    totalAlimentacaoNutricao_a: Esquema.numero,
    totalAlimentacaoNutricao_b: Esquema.numero,
    totalAlimentacaoNutricao_pb: Esquema.numero,
    totalAlimentacaoNutricao_c: Esquema.numero,
    totalAlimentacaoNutricao_pc: Esquema.numero,
    totalAlimentacaoNutricao_d: Esquema.numero,
    totalAlimentacaoNutricao_pd: Esquema.numero,
    totalAlimentacaoNutricao_rnp: Esquema.numero,
    alimentacaoNutricaoDespCorrentes_a: Esquema.numero,
    alimentacaoNutricaoDespCorrentes_b: Esquema.numero,
    alimentacaoNutricaoDespCorrentes_pb: Esquema.numero,
    alimentacaoNutricaoDespCorrentes_c: Esquema.numero,
    alimentacaoNutricaoDespCorrentes_pc: Esquema.numero,
    alimentacaoNutricaoDespCorrentes_d: Esquema.numero,
    alimentacaoNutricaoDespCorrentes_pd: Esquema.numero,
    alimentacaoNutricaoDespCorrentes_rnp: Esquema.numero,
    alimentacaoNutricaoDespCapital_a: Esquema.numero,
    alimentacaoNutricaoDespCapital_b: Esquema.numero,
    alimentacaoNutricaoDespCapital_pb: Esquema.numero,
    alimentacaoNutricaoDespCapital_c: Esquema.numero,
    alimentacaoNutricaoDespCapital_pc: Esquema.numero,
    alimentacaoNutricaoDespCapital_d: Esquema.numero,
    alimentacaoNutricaoDespCapital_pd: Esquema.numero,
    alimentacaoNutricaoDespCapital_rnp: Esquema.numero,
    totalOutrasSubfuncoes_a: Esquema.numero,
    totalOutrasSubfuncoes_b: Esquema.numero,
    totalOutrasSubfuncoes_pb: Esquema.numero,
    totalOutrasSubfuncoes_c: Esquema.numero,
    totalOutrasSubfuncoes_pc: Esquema.numero,
    totalOutrasSubfuncoes_d: Esquema.numero,
    totalOutrasSubfuncoes_pd: Esquema.numero,
    totalOutrasSubfuncoes_rnp: Esquema.numero,
    outrasSubfuncoesDespCorrentes_a: Esquema.numero,
    outrasSubfuncoesDespCorrentes_b: Esquema.numero,
    outrasSubfuncoesDespCorrentes_pb: Esquema.numero,
    outrasSubfuncoesDespCorrentes_c: Esquema.numero,
    outrasSubfuncoesDespCorrentes_pc: Esquema.numero,
    outrasSubfuncoesDespCorrentes_d: Esquema.numero,
    outrasSubfuncoesDespCorrentes_pd: Esquema.numero,
    outrasSubfuncoesDespCorrentes_rnp: Esquema.numero,
    outrasSubfuncoesDespCapital_a: Esquema.numero,
    outrasSubfuncoesDespCapital_b: Esquema.numero,
    outrasSubfuncoesDespCapital_pb: Esquema.numero,
    outrasSubfuncoesDespCapital_c: Esquema.numero,
    outrasSubfuncoesDespCapital_pc: Esquema.numero,
    outrasSubfuncoesDespCapital_d: Esquema.numero,
    outrasSubfuncoesDespCapital_pd: Esquema.numero,
    outrasSubfuncoesDespCapital_rnp: Esquema.numero,
    totalDespesasASPS_a: Esquema.numero,
    totalDespesasASPS_b: Esquema.numero,
    totalDespesasASPS_pb: Esquema.numero,
    totalDespesasASPS_c: Esquema.numero,
    totalDespesasASPS_pc: Esquema.numero,
    totalDespesasASPS_d: Esquema.numero,
    totalDespesasASPS_pd: Esquema.numero,
    totalDespesasASPS_rnp: Esquema.numero,
    rnpInscritosIndevidamente_a: Esquema.numero,
    rnpInscritosIndevidamente_b: Esquema.numero,
    rnpInscritosIndevidamente_c: Esquema.numero,
    despPercMinimoNaoAplicado_a: Esquema.numero,
    despPercMinimoNaoAplicado_b: Esquema.numero,
    despPercMinimoNaoAplicado_c: Esquema.numero,
    despDispCaixaRPCancelados_a: Esquema.numero,
    despDispCaixaRPCancelados_b: Esquema.numero,
    despDispCaixaRPCancelados_c: Esquema.numero,
    valorAplicadoASPS_a: Esquema.numero,
    valorAplicadoASPS_b: Esquema.numero,
    valorAplicadoASPS_c: Esquema.numero
  ]),
  listaAssinaturas: Esquema.objeto([
    nome: Esquema.caracter,
    cpf: Esquema.caracter,
    funcao: Esquema.caracter,
    complemento: Esquema.caracter ])
];

//Criação da fonte dinâmica
fonte = Dados.dinamico.v2.novo(esquema);

/**************
PARAMETROS
**************/
def consolidado = parametros.consolidado?.selecionado?.valor;
def entidades = parametros.entidades?.valor?:nulo;
def exercicio = parametros.exercicio.valor;
def tipoPeriodo = parametros.tipoPeriodo.selecionado?.valor?:nulo;
def periodo = parametros.periodo.valor;
def codigoAssinatura = parametros.codigoAssinatura?.valor?:nulo;
def percentulal_leiOrgan = parametros.percentulal_leiOrgan.valor?:null;

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

////imprimir "percentulal_leiOrgan: $percentulal_leiOrgan" 

// pré definindo as entidades conforme os parâmetros
// Data atual a ser gerada no Relatório
def fonteEntidades = Dados.suite.licenciamento.v1.entidades
def camposEntidades = "id"
def criterioEntidades = "";

if(consolidado == "N" && entidades != nulo){
  criterioEntidades = "id in ($entidades)"
}else{
  criterioEntidades = "id > 0 ";  
}

def dadosEntidade = fonteEntidades.busca(campos:camposEntidades, 
                                         criterio: criterioEntidades )

listaEntidade = [];

for(e in dadosEntidade){
  listaEntidade << e.id
}

listaAssinaturas = [];

params = [exercicio: exercicio,
          consolidado: consolidado,
          listaEntidade: listaEntidade,
          tipoPeriodo: tipoPeriodo,
          periodo: periodo,
          percentulal_leiOrgan: percentulal_leiOrgan,
          codigoAssinatura: codigoAssinatura,
          mostraLog: mostraLog ]

def dadosAnexo12RREO = componenteAnexo12RREO.dadosAnexo12RREO(params);
//def dadosAnexo12RREO = componenteAnexo12RREO.dadosAnexo12RREO(exercicio,consolidado,listaEntidade,tipoPeriodo,periodo,transfConsorcio,codigoAssinatura);
////imprimir "dadosAnexo12RREO: " + dadosAnexo12RREO

def ANEXO12_QUADRO1 = dadosAnexo12RREO.MAP_QUADRO1;
//  //imprimir "ANEXO12_QUADRO1: " + ANEXO12_QUADRO1
def ANEXO12_QUADRO2 = dadosAnexo12RREO.MAP_QUADRO2;
//  //imprimir "ANEXO12_QUADRO2: " + ANEXO12_QUADRO2
def ANEXO12_QUADRO3 = dadosAnexo12RREO.MAP_QUADRO3;
//  //imprimir "ANEXO12_QUADRO3: " + ANEXO12_QUADRO3
def ANEXO12_QUADRO4 = dadosAnexo12RREO.MAP_QUADRO4;
//  //imprimir "ANEXO12_QUADRO4: " + ANEXO12_QUADRO4
def ANEXO12_QUADRO5 = dadosAnexo12RREO.MAP_QUADRO5;
//  //imprimir "ANEXO12_QUADRO5: " + ANEXO12_QUADRO5
def ANEXO12_QUADRO6 = dadosAnexo12RREO.MAP_QUADRO6;
//  //imprimir "ANEXO12_QUADRO6: " + ANEXO12_QUADRO6
def ANEXO12_QUADRO7 = dadosAnexo12RREO.MAP_QUADRO7;
//  //imprimir "ANEXO12_QUADRO7: " + ANEXO12_QUADRO7
def ANEXO12_QUADRO8 = dadosAnexo12RREO.MAP_QUADRO8;
//  //imprimir "ANEXO12_QUADRO8: " + ANEXO12_QUADRO8
def ANEXO12_QUADRO9 = dadosAnexo12RREO.MAP_QUADRO9;
//  //imprimir "ANEXO12_QUADRO9: " + ANEXO12_QUADRO9
def listQuadro10 = dadosAnexo12RREO.listQuadro10;

def descricao_tipo_periodo = dadosAnexo12RREO.descricao_tipo_periodo;
//  //imprimir "descricao_tipo_periodo: " + descricao_tipo_periodo
def mesParametro = dadosAnexo12RREO.mesParametro;
//  //imprimir "mesParametro: " + mesParametro
def listaAssinaturas = dadosAnexo12RREO?.listaAssinaturas?:[];
//  //imprimir "listaAssinaturas: "  + listaAssinaturas


//imprimir "QUADRO_1: "
// TOTALIZADORES QUADRO 1 
def quadro1_inicial = componenteFormatacao.textReport([desc : ANEXO12_QUADRO1["TOTAL_GERAL"].inicial, negrito : true, numero : true])
def quadro1_atualizada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO1["TOTAL_GERAL"].atualizada, negrito : true, numero : true])
def quadro1_ate =  componenteFormatacao.textReport([desc : ANEXO12_QUADRO1["TOTAL_GERAL"].ate, negrito : true, numero : true])
def quadro1_percentual = componenteFormatacao.textReport([desc : ANEXO12_QUADRO1["TOTAL_GERAL"].percentual, negrito : true, numero : true])
def quadro1_ate_numerico = ANEXO12_QUADRO1["TOTAL_GERAL"].ate
// ATUALIZANDO O MAP SEM O TOTALIZADOR
ANEXO12_QUADRO1 = ANEXO12_QUADRO1.findAll{ it -> it.key != "TOTAL_GERAL" }
for(map in ANEXO12_QUADRO1){
  def negrito = (map.key in ["linha1","linha12"]) ? true : false
  ANEXO12_QUADRO1[map.key] << [
    descricao : componenteFormatacao.textReport([desc : ANEXO12_QUADRO1[map.key].descricao , negrito : negrito ]) ,
    inicial : componenteFormatacao.textReport([desc : ANEXO12_QUADRO1[map.key].inicial , negrito : negrito , numero : true]),
    atualizada :  componenteFormatacao.textReport([desc : ANEXO12_QUADRO1[map.key].atualizada , negrito : negrito , numero : true]),
    ate : componenteFormatacao.textReport([desc : ANEXO12_QUADRO1[map.key].ate , negrito : negrito , numero : true]),
    percentual : componenteFormatacao.textReport([desc : ANEXO12_QUADRO1[map.key].percentual , negrito : negrito , numero : true])
  ]
}

//imprimir "QUADRO_2: "
// TOTALIZADORES QUADRO 2
def quadro2_inicial = componenteFormatacao.textReport([desc : ANEXO12_QUADRO2["TOTAL_GERAL"].inicial, negrito : true, numero : true])
def quadro2_atualizada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO2["TOTAL_GERAL"].atualizada, negrito : true, numero : true])
def quadro2_empenhada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO2["TOTAL_GERAL"].empenhada, negrito : true, numero : true])
def quadro2_percentualEmp = componenteFormatacao.textReport([desc : ANEXO12_QUADRO2["TOTAL_GERAL"].percentualEmp, negrito : true, numero : true])
def quadro2_liquidada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO2["TOTAL_GERAL"].liquidada, negrito : true, numero : true])
def quadro2_percentualLiq = componenteFormatacao.textReport([desc : ANEXO12_QUADRO2["TOTAL_GERAL"].percentualLiq, negrito : true, numero : true])
def quadro2_paga = componenteFormatacao.textReport([desc : ANEXO12_QUADRO2["TOTAL_GERAL"].paga, negrito : true, numero : true])
def quadro2_percentualPag = componenteFormatacao.textReport([desc : ANEXO12_QUADRO2["TOTAL_GERAL"].percentualPag, negrito : true, numero : true])
def quadro2_restoNP = componenteFormatacao.textReport([desc : ANEXO12_QUADRO2["TOTAL_GERAL"].restoNP, negrito : true, numero : true])




//imprimir "QUADRO_3"
// TOTALIZADORES QUADRO 3
def quadro3_empenhada = ANEXO12_QUADRO3["TOTAL_GERAL"].empenhada
def quadro3_liquidada = ANEXO12_QUADRO3["TOTAL_GERAL"].liquidada
def quadro3_paga = ANEXO12_QUADRO3["TOTAL_GERAL"].paga
////imprimir "($percentulal_leiOrgan == null || $percentulal_leiOrgan?:0.00 <= 0.15) ? (${quadro1_ate_numerico} * 0.15) : 0.00"
def quadro3_lc141 = (percentulal_leiOrgan == null || percentulal_leiOrgan <= 15.00) ? (quadro1_ate_numerico * 0.15) : 0.00
////imprimir "($percentulal_leiOrgan?:0.00 >= 0.15) ? ($quadro1_ate_numerico * ($percentulal_leiOrgan / 100)) : 0.00"
def quadro3_leiOrganica = (percentulal_leiOrgan > 15.00) ? (quadro1_ate_numerico * (percentulal_leiOrgan / 100)) : 0.00
def quadro3_diferencaEmp = (quadro3_empenhada - ((quadro3_lc141 != 0.00) ? quadro3_lc141 : quadro3_leiOrganica))  
////imprimir "quadro3_diferencaEmp: ($quadro3_empenhada - (($quadro3_lc141 != 0.00) ? $quadro3_lc141 : $quadro3_leiOrganica)) "
def quadro3_diferencaLiq = (quadro3_liquidada - ((quadro3_lc141 != 0.00) ? quadro3_lc141 : quadro3_leiOrganica))  
////imprimir "quadro3_diferencaLiq: ($quadro3_liquidada - (($quadro3_lc141 != 0.00) ? $quadro3_lc141 : $quadro3_leiOrganica))"
def quadro3_diferencaPag = (quadro3_paga - ((quadro3_lc141 != 0.00) ? quadro3_lc141 : quadro3_leiOrganica))  
////imprimir "quadro3_diferencaPag: ($quadro3_paga - (($quadro3_lc141 != 0.00) ? $quadro3_lc141 : $quadro3_leiOrganica))"
def quadro3_diferenca = (mesParametro != 12 ? quadro3_diferencaLiq : quadro3_diferencaEmp)
def quadro3_limite = (mesParametro != 12 ? (quadro3_diferencaLiq < 0.0 ? quadro3_diferencaLiq : 0.0) : (quadro3_diferencaEmp < 0.0 ? quadro3_diferencaEmp : 0.0) )
def quadro3_limite_numerico = quadro3_limite;
def quadro3_percentualEmp = (quadro1_ate_numerico > 0.0 ? ((quadro3_empenhada/quadro1_ate_numerico) * 100) : 0.0)  
def quadro3_percentualLiq = (quadro1_ate_numerico > 0.0 ? ((quadro3_liquidada/quadro1_ate_numerico) * 100) : 0.0)


//QUADRO 5 
/*m*/ ANEXO12_QUADRO5['linha1'].put('coluna1', percentulal_leiOrgan <= 15 ? quadro3_lc141 :  quadro3_leiOrganica) // essa coluna será alimentada na fonte dinamica, onde eu já tenho esse valor pronto.
/*n*/ ANEXO12_QUADRO5['linha1'].put('coluna2', periodo == 6 ? quadro3_liquidada : quadro3_empenhada)
/*o*/ ANEXO12_QUADRO5['linha1'].put('coluna3', (ANEXO12_QUADRO5['linha1'].coluna1 - ANEXO12_QUADRO5['linha1'].coluna2) < 0 ? 0.00 : (ANEXO12_QUADRO5['linha1'].coluna1 - ANEXO12_QUADRO5['linha1'].coluna2))
/*p*/ ANEXO12_QUADRO5['linha1'].put('coluna4', periodo == 6 ? ((ANEXO12_QUADRO2["TOTAL_GERAL"].empenhada - ANEXO12_QUADRO2["TOTAL_GERAL"].liquidada) + (ANEXO12_QUADRO2["TOTAL_GERAL"].liquidada - ANEXO12_QUADRO2["TOTAL_GERAL"].paga)) : 0.00)
/*q*/ ANEXO12_QUADRO5['linha1'].put('coluna5', ANEXO12_QUADRO3["linha2"].empenhada)
/*r*/ ANEXO12_QUADRO5['linha1'].put('coluna6', (ANEXO12_QUADRO5['linha1'].coluna4 - (ANEXO12_QUADRO5['linha1'].coluna3 + ANEXO12_QUADRO5['linha1'].coluna5)))
/*s*/ ANEXO12_QUADRO5['linha1'].put('coluna7', 0.00)
/*t*/ ANEXO12_QUADRO5['linha1'].put('coluna8', 0.00)
/*u*/ ANEXO12_QUADRO5['linha1'].put('coluna9', 0.00)
/*v*/ ANEXO12_QUADRO5['linha1'].put('coluna10',((ANEXO12_QUADRO5['linha1'].coluna3 + ANEXO12_QUADRO5['linha1'].coluna5) - ANEXO12_QUADRO5['linha1'].coluna9))


// ATUALIZANDO O MAP SEM O TOTALIZADOR
ANEXO12_QUADRO2 = ANEXO12_QUADRO2.findAll{ it -> it.key != "TOTAL_GERAL"}
for(map in ANEXO12_QUADRO2){
  ANEXO12_QUADRO2[map.key] << [
    descricao : componenteFormatacao.textReport([desc : ANEXO12_QUADRO2[map.key].descricao]) ,
    inicial : componenteFormatacao.textReport([desc : ANEXO12_QUADRO2[map.key].inicial, numero : true]),
    atualizada :  componenteFormatacao.textReport([desc : ANEXO12_QUADRO2[map.key].atualizada, numero : true]),
    empenhada : componenteFormatacao.textReport([desc : ANEXO12_QUADRO2[map.key].empenhada, numero : true]),
    percentualEmp : componenteFormatacao.textReport([desc : ANEXO12_QUADRO2[map.key].percentualEmp, numero : true]),
    liquidada : componenteFormatacao.textReport([desc : ANEXO12_QUADRO2[map.key].liquidada, numero : true]),
    percentualLiq : componenteFormatacao.textReport([desc : ANEXO12_QUADRO2[map.key].percentualLiq, numero : true]),
    paga : componenteFormatacao.textReport([desc : ANEXO12_QUADRO2[map.key].paga, numero : true]),
    percentualPag : componenteFormatacao.textReport([desc : ANEXO12_QUADRO2[map.key].percentualPag, numero : true]),
    restoNP : componenteFormatacao.textReport([desc : ANEXO12_QUADRO2[map.key].restoNP, numero : true])
  ]
}

// ATUALIZANDO O MAP SEM O TOTALIZADOR
ANEXO12_QUADRO5 = ANEXO12_QUADRO5.findAll{ it -> it.key != "TOTAL_GERAL"}
for(map in ANEXO12_QUADRO5){
  ANEXO12_QUADRO5[map.key] << [
    descricao : componenteFormatacao.textReport([desc : ANEXO12_QUADRO5[map.key].descricao]) ,
    coluna1 : componenteFormatacao.textReport([desc : ANEXO12_QUADRO5[map.key].coluna1, numero : true]),
    coluna2 : componenteFormatacao.textReport([desc : ANEXO12_QUADRO5[map.key].coluna2, numero : true]),
    coluna3 : componenteFormatacao.textReport([desc : ANEXO12_QUADRO5[map.key].coluna3, numero : true]),
    coluna4 : componenteFormatacao.textReport([desc : ANEXO12_QUADRO5[map.key].coluna4, numero : true]),
    coluna5 : componenteFormatacao.textReport([desc : ANEXO12_QUADRO5[map.key].coluna5, numero : true]),
    coluna6 : componenteFormatacao.textReport([desc : ANEXO12_QUADRO5[map.key].coluna6, numero : true]),
    coluna7 : componenteFormatacao.textReport([desc : ANEXO12_QUADRO5[map.key].coluna7, numero : true]),
    coluna8 : componenteFormatacao.textReport([desc : ANEXO12_QUADRO5[map.key].coluna8, numero : true]),
    coluna9 : componenteFormatacao.textReport([desc : ANEXO12_QUADRO5[map.key].coluna9, numero : true]),
    coluna10 : componenteFormatacao.textReport([desc : ANEXO12_QUADRO5[map.key].coluna10, numero : true])
  ]
}



quadro3_empenhada = componenteFormatacao.textReport([desc : quadro3_empenhada, negrito : true, numero : true]) ;
quadro3_liquidada = componenteFormatacao.textReport([desc : quadro3_liquidada, negrito : true, numero : true]) ;
quadro3_paga = componenteFormatacao.textReport([desc : quadro3_paga, negrito : true, numero : true]) ;
quadro3_leiOrganica = componenteFormatacao.textReport([desc : quadro3_leiOrganica, numero : true]) ;
quadro3_diferenca = componenteFormatacao.textReport([desc : quadro3_diferenca, numero : true]) ;
quadro3_diferencaEmp = componenteFormatacao.textReport([desc : quadro3_diferencaEmp, numero : true]) ;
quadro3_diferencaLiq = componenteFormatacao.textReport([desc : quadro3_diferencaLiq, numero : true]) ;
quadro3_diferencaPag = componenteFormatacao.textReport([desc : quadro3_diferencaPag, numero : true]) ;
quadro3_limite =  componenteFormatacao.textReport([desc : quadro3_limite, numero : true ]) ;
quadro3_percentualEmp = componenteFormatacao.textReport([desc : quadro3_percentualEmp, negrito : true, numero : true]) ;
quadro3_percentualLiq = componenteFormatacao.textReport([desc : quadro3_percentualLiq, negrito : true, numero : true]) ;
quadro3_lc141 = componenteFormatacao.textReport([desc : quadro3_lc141, numero : true]) ;



// ATUALIZANDO O MAP SEM O TOTALIZADOR
ANEXO12_QUADRO3 = ANEXO12_QUADRO3.findAll{it -> it.key != "TOTAL_GERAL"}
for(map in ANEXO12_QUADRO3){
  ANEXO12_QUADRO3[map.key] << [
    empenhada : componenteFormatacao.textReport([desc : ANEXO12_QUADRO3[map.key].empenhada, numero : true]),
    liquidada : componenteFormatacao.textReport([desc : ANEXO12_QUADRO3[map.key].liquidada, numero : true]),
    paga : componenteFormatacao.textReport([desc : ANEXO12_QUADRO3[map.key].paga, numero : true])
  ]
}


//imprimir "QUADRO_4: "
// TOTALIZADORES QUADRO 4
def quadro4_inicial = componenteFormatacao.textReport([desc : (mesParametro == 12 ? quadro3_limite_numerico : ANEXO12_QUADRO4["TOTAL_GERAL"].inicial), negrito : true, numero : true])
def quadro4_empenhada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO4["TOTAL_GERAL"].empenhada, negrito : true, numero : true])
def quadro4_liquidada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO4["TOTAL_GERAL"].liquidada, negrito : true, numero : true])
def quadro4_paga = componenteFormatacao.textReport([desc : ANEXO12_QUADRO4["TOTAL_GERAL"].paga, negrito : true, numero : true])
def quadro4_final = componenteFormatacao.textReport([desc : (mesParametro == 12 ? quadro3_limite_numerico : ANEXO12_QUADRO4["TOTAL_GERAL"].final), negrito : true, numero : true])

// ATUALIZANDO O MAP SEM O TOTALIZADOR
ANEXO12_QUADRO4 = ANEXO12_QUADRO4.findAll{ it -> it.key != "TOTAL_GERAL"}
for(map in ANEXO12_QUADRO4){
  ANEXO12_QUADRO4[map.key] << [
    descricao : componenteFormatacao.textReport([desc : ANEXO12_QUADRO4[map.key].descricao]) ,
    inicial : componenteFormatacao.textReport([desc : (map.key == "linha1" && mesParametro == 12 ? quadro3_limite_numerico : ANEXO12_QUADRO4[map.key].inicial), numero : true]),
    empenhada : componenteFormatacao.textReport([desc : ANEXO12_QUADRO4[map.key].empenhada, numero : true]),
    liquidada : componenteFormatacao.textReport([desc : ANEXO12_QUADRO4[map.key].liquidada, numero : true]),
    paga : componenteFormatacao.textReport([desc : ANEXO12_QUADRO4[map.key].paga, numero : true]),
    final : componenteFormatacao.textReport([desc : (map.key == "linha1" && mesParametro == 12 ? quadro3_limite_numerico : ANEXO12_QUADRO4[map.key].final), numero : true])
  ]
}


//imprimir "QUADRO_5: "
// TOTALIZADORES QUADRO 5
def quadro5_limiteXXIII_numerico = 0.00;
def quadro5_limiteXXI = componenteFormatacao.textReport([desc : 0.00, negrito : true, numero : true])
def quadro5_limiteXXII = componenteFormatacao.textReport([desc : 0.00, negrito : true, numero : true])
def quadro5_limiteXXIII = componenteFormatacao.textReport([desc : quadro5_limiteXXIII_numerico, negrito : true, numero : true])



//imprimir "QUADRO_6: "
// TOTALIZADORES QUADRO 6
def quadro6_inicial = componenteFormatacao.textReport([desc : (mesParametro == 12 ? quadro5_limiteXXIII_numerico : ANEXO12_QUADRO6["TOTAL_GERAL"].inicial), negrito : true, numero : true])
def quadro6_empenhada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO6["TOTAL_GERAL"].empenhada, negrito : true, numero : true])
def quadro6_liquidada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO6["TOTAL_GERAL"].liquidada, negrito : true, numero : true])
def quadro6_paga = componenteFormatacao.textReport([desc : ANEXO12_QUADRO6["TOTAL_GERAL"].paga, negrito : true, numero : true])
def quadro6_final = componenteFormatacao.textReport([desc : (mesParametro == 12 ? quadro5_limiteXXIII_numerico : ANEXO12_QUADRO6["TOTAL_GERAL"].final), negrito : true, numero : true])

// ATUALIZANDO O MAP SEM O TOTALIZADOR
ANEXO12_QUADRO6 = ANEXO12_QUADRO6.findAll{ it -> it.key != "TOTAL_GERAL"}
for(map in ANEXO12_QUADRO6){
  ANEXO12_QUADRO6[map.key] << [
    descricao : componenteFormatacao.textReport([desc : ANEXO12_QUADRO6[map.key].descricao]) ,
    inicial : componenteFormatacao.textReport([desc : (map.key == "linha1" && mesParametro == 12 ? quadro5_limiteXXIII_numerico : ANEXO12_QUADRO6[map.key].inicial), numero : true]),
    empenhada : componenteFormatacao.textReport([desc : ANEXO12_QUADRO6[map.key].empenhada, numero : true]),
    liquidada : componenteFormatacao.textReport([desc : ANEXO12_QUADRO6[map.key].liquidada, numero : true]),
    paga : componenteFormatacao.textReport([desc : ANEXO12_QUADRO6[map.key].paga, numero : true]),
    final : componenteFormatacao.textReport([desc : (map.key == "linha1" && mesParametro == 12 ? quadro5_limiteXXIII_numerico : ANEXO12_QUADRO6[map.key].final), numero : true])
  ]
}


//imprimir "QUADRO_7: "
////imprimir "ANEXO12_QUADRO7.values(): " + ANEXO12_QUADRO7.values()
// TOTALIZADORES QUADRO 7
def quadro7_inicial = componenteFormatacao.textReport([desc : ANEXO12_QUADRO7["TOTAL_GERAL"].inicial, negrito : true, numero : true])
def quadro7_atualizada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO7["TOTAL_GERAL"].atualizada, negrito : true, numero : true])
def quadro7_ate =  componenteFormatacao.textReport([desc : ANEXO12_QUADRO7["TOTAL_GERAL"].ate, negrito : true, numero : true])
def quadro7_percentual = componenteFormatacao.textReport([desc : ANEXO12_QUADRO7["TOTAL_GERAL"].percentual, negrito : true, numero : true])

// ATUALIZANDO O MAP SEM O TOTALIZADOR
ANEXO12_QUADRO7 = ANEXO12_QUADRO7.findAll{ it -> it.key != "TOTAL_GERAL"}
for(map in ANEXO12_QUADRO7){
  ANEXO12_QUADRO7[map.key] << [
    descricao : componenteFormatacao.textReport([desc : ANEXO12_QUADRO7[map.key].descricao]),
    inicial : componenteFormatacao.textReport([desc : ANEXO12_QUADRO7[map.key].inicial, numero : true]),
    atualizada : componenteFormatacao.textReport([desc : ANEXO12_QUADRO7[map.key].atualizada, numero : true]),
    ate : componenteFormatacao.textReport([desc : ANEXO12_QUADRO7[map.key].ate, numero : true]),
    percentual : componenteFormatacao.textReport([desc : ANEXO12_QUADRO7[map.key].percentual, numero : true])
  ]
}

////imprimir "ANEXO12_QUADRO7.values(): " + ANEXO12_QUADRO7.values()

//imprimir "QUADRO_8: "
// TOTALIZADORES QUADRO 2
def quadro8_inicial = componenteFormatacao.textReport([desc : ANEXO12_QUADRO8["TOTAL_GERAL"].inicial, negrito : true, numero : true])
def quadro8_atualizada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO8["TOTAL_GERAL"].atualizada, negrito : true, numero : true])
def quadro8_empenhada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO8["TOTAL_GERAL"].empenhada, negrito : true, numero : true])
def quadro8_percentualEmp = componenteFormatacao.textReport([desc : ANEXO12_QUADRO8["TOTAL_GERAL"].percentualEmp, negrito : true, numero : true])
def quadro8_liquidada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO8["TOTAL_GERAL"].liquidada, negrito : true, numero : true])
def quadro8_percentualLiq = componenteFormatacao.textReport([desc : ANEXO12_QUADRO8["TOTAL_GERAL"].percentualLiq, negrito : true, numero : true])
def quadro8_paga = componenteFormatacao.textReport([desc : ANEXO12_QUADRO8["TOTAL_GERAL"].paga, negrito : true, numero : true])
def quadro8_percentualPag = componenteFormatacao.textReport([desc : ANEXO12_QUADRO8["TOTAL_GERAL"].percentualPag, negrito : true, numero : true])
def quadro8_restoNP = componenteFormatacao.textReport([desc : ANEXO12_QUADRO8["TOTAL_GERAL"].restoNP, negrito : true, numero : true])

// ATUALIZANDO O MAP SEM O TOTALIZADOR
ANEXO12_QUADRO8 = ANEXO12_QUADRO8.findAll{ it -> it.key != "TOTAL_GERAL"}
for(map in ANEXO12_QUADRO8){
  ANEXO12_QUADRO8[map.key] << [
    descricao : componenteFormatacao.textReport([desc : ANEXO12_QUADRO8[map.key].descricao]) ,
    inicial : componenteFormatacao.textReport([desc : ANEXO12_QUADRO8[map.key].inicial, numero : true]),
    atualizada :  componenteFormatacao.textReport([desc : ANEXO12_QUADRO8[map.key].atualizada, numero : true]),
    empenhada : componenteFormatacao.textReport([desc : ANEXO12_QUADRO8[map.key].empenhada, numero : true]),
    percentualEmp : componenteFormatacao.textReport([desc : ANEXO12_QUADRO8[map.key].percentualEmp, numero : true]),
    liquidada : componenteFormatacao.textReport([desc : ANEXO12_QUADRO8[map.key].liquidada, numero : true]),
    percentualLiq : componenteFormatacao.textReport([desc : ANEXO12_QUADRO8[map.key].percentualLiq, numero : true]),
    paga : componenteFormatacao.textReport([desc : ANEXO12_QUADRO8[map.key].paga, numero : true]),
    percentualPag : componenteFormatacao.textReport([desc : ANEXO12_QUADRO8[map.key].percentualPag, numero : true]),
    restoNP : componenteFormatacao.textReport([desc : ANEXO12_QUADRO8[map.key].restoNP, numero : true])
  ]
}


//imprimir "QUADRO_9: "
// TOTALIZADORES QUADRO 9
def quadro9_inicial = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["TOTAL_GERAL"].inicial, negrito : true, numero : true])
def quadro9_atualizada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["TOTAL_GERAL"].atualizada, negrito : true, numero : true])
def quadro9_empenhada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["TOTAL_GERAL"].empenhada, negrito : true, numero : true])
def quadro9_percentualEmp = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["TOTAL_GERAL"].percentualEmp, negrito : true, numero : true])
def quadro9_liquidada = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["TOTAL_GERAL"].liquidada, negrito : true, numero : true])
def quadro9_percentualLiq = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["TOTAL_GERAL"].percentualLiq, negrito : true, numero : true])
def quadro9_paga = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["TOTAL_GERAL"].paga, negrito : true, numero : true])
def quadro9_percentualPag = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["TOTAL_GERAL"].percentualPag, negrito : true, numero : true])
def quadro9_restoNP = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["TOTAL_GERAL"].restoNP, negrito : true, numero : true])

// Linha: ( - ) Despesas executadas com recursos provenientes das transferências de recursos de outros entes ³
def quadro9_inicialOE = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["linha8"].inicial, negrito : true, numero : true])
def quadro9_atualizadaOE = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["linha8"].atualizada, negrito : true, numero : true])
def quadro9_empenhadaOE = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["linha8"].empenhada, negrito : true, numero : true])
def quadro9_percentualEmpOE = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["linha8"].percentualEmp, negrito : true, numero : true])
def quadro9_liquidadaOE = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["linha8"].liquidada, negrito : true, numero : true])
def quadro9_percentualLiqOE = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["linha8"].percentualLiq, negrito : true, numero : true])
def quadro9_pagaOE = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["linha8"].paga, negrito : true, numero : true])
def quadro9_percentualPagOE = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["linha8"].percentualPag, negrito : true, numero : true])
def quadro9_restoNPOE = componenteFormatacao.textReport([desc : ANEXO12_QUADRO9["linha8"].restoNP, negrito : true, numero : true])

// TOTAL DAS DESPESAS EXECUTADAS COM RECURSOS PRÓPRIOS (XLVIII)
def quadro9_atualizadaXLVIIINumber = (ANEXO12_QUADRO9["TOTAL_GERAL"].atualizada - ANEXO12_QUADRO9["linha8"].atualizada)
def quadro9_empenhadaXLVIIINumber = (ANEXO12_QUADRO9["TOTAL_GERAL"].empenhada - ANEXO12_QUADRO9["linha8"].empenhada)
def quadro9_liquidadaXLVIIINumber = (ANEXO12_QUADRO9["TOTAL_GERAL"].liquidada - ANEXO12_QUADRO9["linha8"].liquidada)
def quadro9_pagaXLVIIINumber = (ANEXO12_QUADRO9["TOTAL_GERAL"].paga - ANEXO12_QUADRO9["linha8"].paga)

def quadro9_inicialXLVIII = componenteFormatacao.textReport([desc : (ANEXO12_QUADRO9["TOTAL_GERAL"].inicial - ANEXO12_QUADRO9["linha8"].inicial), negrito : true, numero : true])
def quadro9_atualizadaXLVIII = componenteFormatacao.textReport([desc : quadro9_atualizadaXLVIIINumber, negrito : true, numero : true])
def quadro9_empenhadaXLVIII = componenteFormatacao.textReport([desc : quadro9_empenhadaXLVIIINumber, negrito : true, numero : true])
def quadro9_liquidadaXLVIII = componenteFormatacao.textReport([desc : quadro9_liquidadaXLVIIINumber, negrito : true, numero : true])
def quadro9_pagaXLVIII = componenteFormatacao.textReport([desc : quadro9_pagaXLVIIINumber, negrito : true, numero : true])
def quadro9_restoNPXLVIII = componenteFormatacao.textReport([desc : (ANEXO12_QUADRO9["TOTAL_GERAL"].restoNP - ANEXO12_QUADRO9["linha8"].restoNP), negrito : true, numero : true])
// PERCENTUAIS DO TOTAL DAS DESPESAS EXECUTADAS COM RECURSOS PRÓPRIOS (XLVIII)
def quadro9_percentualEmpXLVIII = componenteFormatacao.textReport([desc : ( (quadro9_empenhadaXLVIIINumber == 0.00 || quadro9_atualizadaXLVIIINumber == 0.00) ? 0.00 : ((quadro9_empenhadaXLVIIINumber / quadro9_atualizadaXLVIIINumber) * 100) ), negrito : true, numero : true])
def quadro9_percentualLiqXLVIII = componenteFormatacao.textReport([desc : ( (quadro9_liquidadaXLVIIINumber == 0.00 || quadro9_atualizadaXLVIIINumber == 0.00) ? 0.00 : ((quadro9_liquidadaXLVIIINumber / quadro9_atualizadaXLVIIINumber) * 100) ), negrito : true, numero : true])
def quadro9_percentualPagXLVIII = componenteFormatacao.textReport([desc : ( (quadro9_pagaXLVIIINumber == 0.00 || quadro9_atualizadaXLVIIINumber == 0.00) ? 0.00 : ((quadro9_pagaXLVIIINumber / quadro9_atualizadaXLVIIINumber) * 100) ), negrito : true, numero : true])


// ATUALIZANDO O MAP SEM O TOTALIZADOR
ANEXO12_QUADRO9 = ANEXO12_QUADRO9.findAll{ it -> it.key != "linha8" && it.key != "TOTAL_GERAL"}
for(map in ANEXO12_QUADRO9){
  ANEXO12_QUADRO9[map.key] << [
    descricao : componenteFormatacao.textReport([desc : ANEXO12_QUADRO9[map.key].descricao]) ,
    inicial : componenteFormatacao.textReport([desc : ANEXO12_QUADRO9[map.key].inicial, numero : true]),
    atualizada :  componenteFormatacao.textReport([desc : ANEXO12_QUADRO9[map.key].atualizada, numero : true]),
    empenhada : componenteFormatacao.textReport([desc : ANEXO12_QUADRO9[map.key].empenhada, numero : true]),
    percentualEmp : componenteFormatacao.textReport([desc : ANEXO12_QUADRO9[map.key].percentualEmp, numero : true]),
    liquidada : componenteFormatacao.textReport([desc : ANEXO12_QUADRO9[map.key].liquidada, numero : true]),
    percentualLiq : componenteFormatacao.textReport([desc : ANEXO12_QUADRO9[map.key].percentualLiq, numero : true]),
    paga : componenteFormatacao.textReport([desc : ANEXO12_QUADRO9[map.key].paga, numero : true]),
    percentualPag : componenteFormatacao.textReport([desc : ANEXO12_QUADRO9[map.key].percentualPag, numero : true]),
    restoNP : componenteFormatacao.textReport([desc : ANEXO12_QUADRO9[map.key].restoNP, numero : true])
  ]
}

//imprimir "FONTE_DINAMICA: "

fonte.inserirLinha([
  descricao_tipo_periodo : descricao_tipo_periodo,
  listQuadro1 : ANEXO12_QUADRO1.values(),
  //TOTALIZADORES DO QUADRO 1
    quadro1_inicial : quadro1_inicial?:"0.00",
    quadro1_atualizada : quadro1_atualizada?:"0.00",
    quadro1_ate : quadro1_ate?:"0.00",
    quadro1_percentual : quadro1_percentual?:"0.00",
  listQuadro2 : ANEXO12_QUADRO2.values(),
  //TOTALIZADORES DO QUADRO 2
    quadro2_inicial : quadro2_inicial?:"0.00",
    quadro2_atualizada : quadro2_atualizada?:"0.00",
    quadro2_empenhada : quadro2_empenhada?:"0.00",
    quadro2_percentualEmp : quadro2_percentualEmp?:"0.00",
    quadro2_liquidada : quadro2_liquidada?:"0.00",
    quadro2_percentualLiq : quadro2_percentualLiq?:"0.00",
    quadro2_paga : quadro2_paga?:"0.00",
    quadro2_percentualPag : quadro2_percentualPag?:"0.00",
    quadro2_restoNP : quadro2_restoNP?:"0.00",
  listQuadro3: ANEXO12_QUADRO3.values(),  
  //TOTALIZADORES DO QUADRO 3
    quadro3_empenhada: quadro3_empenhada,
    quadro3_liquidada: quadro3_liquidada,
    quadro3_paga: quadro3_paga,
    quadro3_lc141: quadro3_lc141,
    quadro3_leiOrganica: quadro3_leiOrganica,
    quadro3_diferenca: quadro3_diferenca,
    quadro3_diferencaEmp: quadro3_diferencaEmp,
    quadro3_diferencaLiq: quadro3_diferencaLiq,
    quadro3_diferencaPag: quadro3_diferencaPag,
    quadro3_limite: quadro3_limite,
    quadro3_percentualEmp: quadro3_percentualEmp,
    quadro3_percentualLiq: quadro3_percentualLiq,
  listQuadro4: ANEXO12_QUADRO4.values(),
  //TOTALIZADORES DO QUADRO 4
    quadro4_inicial: quadro4_inicial?:"0.00",
    quadro4_empenhada: quadro4_empenhada?:"0.00",
    quadro4_liquidada: quadro4_liquidada?:"0.00",
    quadro4_paga: quadro4_paga?:"0.00",
    quadro4_final: quadro4_final?:"0.00",
  listQuadro5: ANEXO12_QUADRO5.values(),
  //TOTALIZADORES DO QUADRO 5
    quadro5_limiteXXI: quadro5_limiteXXI?:"0.00",
    quadro5_limiteXXII: quadro5_limiteXXII?:"0.00",
    quadro5_limiteXXIII: quadro5_limiteXXIII?:"0.00",
  listQuadro6: ANEXO12_QUADRO6.values(),
  //TOTALIZADORES DO QUADRO 6
    quadro6_inicial: quadro6_inicial?:"0.00",
    quadro6_empenhada: quadro6_empenhada?:"0.00",
    quadro6_liquidada: quadro6_liquidada?:"0.00",
    quadro6_paga: quadro6_paga?:"0.00",
    quadro6_final: quadro6_final?:"0.00",
  listQuadro7: ANEXO12_QUADRO7.values(),,  
  //TOTALIZADORES DO QUADRO 7
    quadro7_inicial: quadro7_inicial?:"0.00",
    quadro7_atualizada: quadro7_atualizada?:"0.00",
    quadro7_ate: quadro7_ate?:"0.00",
    quadro7_percentual: quadro7_percentual?:"0.00",
  listQuadro8: ANEXO12_QUADRO8.values(),
  //TOTALIZADORES DO QUADRO 8
    quadro8_inicial: quadro8_inicial?:"0.00",
    quadro8_atualizada: quadro8_atualizada?:"0.00",
    quadro8_empenhada: quadro8_empenhada?:"0.00",
    quadro8_percentualEmp: quadro8_percentualEmp?:"0.00",
    quadro8_liquidada: quadro8_liquidada?:"0.00",
    quadro8_percentualLiq: quadro8_percentualLiq?:"0.00",
    quadro8_paga: quadro8_paga?:"0.00",
    quadro8_percentualPag: quadro8_percentualPag?:"0.00",
    quadro8_restoNP: quadro8_restoNP?:"0.00",
  listQuadro9: ANEXO12_QUADRO9.values(),
  //TOTALIZADORES DO QUADRO 9
    quadro9_inicial: quadro9_inicial?:"0.00",
    quadro9_atualizada: quadro9_atualizada?:"0.00",
    quadro9_empenhada: quadro9_empenhada?:"0.00",
    quadro9_percentualEmp: quadro9_percentualEmp?:"0.00",
    quadro9_liquidada: quadro9_liquidada?:"0.00",
    quadro9_percentualLiq: quadro9_percentualLiq?:"0.00",
    quadro9_paga: quadro9_paga?:"0.00",
    quadro9_percentualPag: quadro9_percentualPag?:"0.00",
    quadro9_restoNP: quadro9_restoNP?:"0.00",
  //LINHA Despesas executadas com recursos provenientes das transferências de recursos de outros ente
    quadro9_inicialOE: quadro9_inicialOE?:"0.00",
    quadro9_atualizadaOE: quadro9_atualizadaOE?:"0.00",
    quadro9_empenhadaOE: quadro9_empenhadaOE?:"0.00",
    quadro9_percentualEmpOE: quadro9_percentualEmpOE?:"0.00",
    quadro9_liquidadaOE: quadro9_liquidadaOE?:"0.00",
    quadro9_percentualLiqOE: quadro9_percentualLiqOE?:"0.00",
    quadro9_pagaOE: quadro9_pagaOE?:"0.00",
    quadro9_percentualPagOE: quadro9_percentualPagOE?:"0.00",
    quadro9_restoNPOE: quadro9_restoNPOE?:"0.00",
  //TOTAL DAS DESPESAS EXECUTADAS COM RECURSOS PRÓPRIOS
    quadro9_inicialXLVIII: quadro9_inicialXLVIII?:"0.00",
    quadro9_atualizadaXLVIII: quadro9_atualizadaXLVIII?:"0.00",
    quadro9_empenhadaXLVIII: quadro9_empenhadaXLVIII?:"0.00",
    quadro9_percentualEmpXLVIII: quadro9_percentualEmpXLVIII?:"0.00",
    quadro9_liquidadaXLVIII: quadro9_liquidadaXLVIII?:"0.00",
    quadro9_percentualLiqXLVIII: quadro9_percentualLiqXLVIII?:"0.00",
    quadro9_pagaXLVIII: quadro9_pagaXLVIII?:"0.00",
    quadro9_percentualPagXLVIII: quadro9_percentualPagXLVIII?:"0.00",
    quadro9_restoNPXLVIII: quadro9_restoNPXLVIII?:"0.00",
  listQuadro10: listQuadro10,
  listaAssinaturas: listaAssinaturas ]);

retornar fonte;