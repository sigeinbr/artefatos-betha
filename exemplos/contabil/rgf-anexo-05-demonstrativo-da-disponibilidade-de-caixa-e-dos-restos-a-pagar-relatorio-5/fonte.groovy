// importando um componente
utilitarios = importar "utilitarios_contabil_cloud";

// Criando o Esquema da Fonte Dinamica
camposDinamicos = [ 
  receitaImpostosTransfEducacao_a: Esquema.numero,
  transferenciaFundeb_a: Esquema.numero,
  outrosRecursosEducacao_a: Esquema.numero,
  receitaImpostosTransfSaude_a: Esquema.numero,
  outrosRecursosSaude_a: Esquema.numero,
  destinadosAssistenciaSocial_a: Esquema.numero,
  destinadosRPPSPrevidenciario_a: Esquema.numero,
  destinadosRPPSFinanceiro_a: Esquema.numero,
  destinadosRPPSAdministracao_a: Esquema.numero,
  operacoesCreditoExcetoSaude_a: Esquema.numero,
  alienacaoBensAtivos_a: Esquema.numero,
  recursosExtraorcamentarios_a: Esquema.numero,
  outrosRecursosVinculados_a: Esquema.numero,
  recursosOrdinarios_a: Esquema.numero,
  receitaImpostosTransfEducacao_b: Esquema.numero,
  transferenciaFundeb_b: Esquema.numero,
  outrosRecursosEducacao_b: Esquema.numero,
  receitaImpostosTransfSaude_b: Esquema.numero,
  outrosRecursosSaude_b: Esquema.numero,
  destinadosAssistenciaSocial_b: Esquema.numero,
  destinadosRPPSPrevidenciario_b: Esquema.numero,
  destinadosRPPSFinanceiro_b: Esquema.numero,
  destinadosRPPSAdministracao_b: Esquema.numero,
  operacoesCreditoExcetoSaude_b: Esquema.numero,
  alienacaoBensAtivos_b: Esquema.numero,
  recursosExtraorcamentarios_b: Esquema.numero,
  outrosRecursosVinculados_b: Esquema.numero,
  recursosOrdinarios_b: Esquema.numero,
  receitaImpostosTransfEducacao_c: Esquema.numero,
  transferenciaFundeb_c: Esquema.numero,
  outrosRecursosEducacao_c: Esquema.numero,
  receitaImpostosTransfSaude_c: Esquema.numero,
  outrosRecursosSaude_c: Esquema.numero,
  destinadosAssistenciaSocial_c: Esquema.numero,
  destinadosRPPSPrevidenciario_c: Esquema.numero,
  destinadosRPPSFinanceiro_c: Esquema.numero,
  destinadosRPPSAdministracao_c: Esquema.numero,
  operacoesCreditoExcetoSaude_c: Esquema.numero,
  alienacaoBensAtivos_c: Esquema.numero,
  recursosExtraorcamentarios_c: Esquema.numero,
  outrosRecursosVinculados_c: Esquema.numero,
  recursosOrdinarios_c: Esquema.numero,
  receitaImpostosTransfEducacao_d: Esquema.numero,
  transferenciaFundeb_d: Esquema.numero,
  outrosRecursosEducacao_d: Esquema.numero,
  receitaImpostosTransfSaude_d: Esquema.numero,
  outrosRecursosSaude_d: Esquema.numero,
  destinadosAssistenciaSocial_d: Esquema.numero,
  destinadosRPPSPrevidenciario_d: Esquema.numero,
  destinadosRPPSFinanceiro_d: Esquema.numero,
  destinadosRPPSAdministracao_d: Esquema.numero,
  operacoesCreditoExcetoSaude_d: Esquema.numero,
  alienacaoBensAtivos_d: Esquema.numero,
  recursosExtraorcamentarios_d: Esquema.numero,
  outrosRecursosVinculados_d: Esquema.numero,
  recursosOrdinarios_d: Esquema.numero,
  receitaImpostosTransfEducacao_e: Esquema.numero,
  transferenciaFundeb_e: Esquema.numero,
  outrosRecursosEducacao_e: Esquema.numero,
  receitaImpostosTransfSaude_e: Esquema.numero,
  outrosRecursosSaude_e: Esquema.numero,
  destinadosAssistenciaSocial_e: Esquema.numero,
  destinadosRPPSPrevidenciario_e: Esquema.numero,
  destinadosRPPSFinanceiro_e: Esquema.numero,
  destinadosRPPSAdministracao_e: Esquema.numero,
  operacoesCreditoExcetoSaude_e: Esquema.numero,
  alienacaoBensAtivos_e: Esquema.numero,
  recursosExtraorcamentarios_e: Esquema.numero,
  outrosRecursosVinculados_e: Esquema.numero,
  recursosOrdinarios_e: Esquema.numero,
  receitaImpostosTransfEducacao_g: Esquema.numero,
  transferenciaFundeb_g: Esquema.numero,
  outrosRecursosEducacao_g: Esquema.numero,
  receitaImpostosTransfSaude_g: Esquema.numero,
  outrosRecursosSaude_g: Esquema.numero,
  destinadosAssistenciaSocial_g: Esquema.numero,
  destinadosRPPSPrevidenciario_g: Esquema.numero,
  destinadosRPPSFinanceiro_g: Esquema.numero,
  destinadosRPPSAdministracao_g: Esquema.numero,
  operacoesCreditoExcetoSaude_g: Esquema.numero,
  alienacaoBensAtivos_g: Esquema.numero,
  recursosExtraorcamentarios_g: Esquema.numero,
  outrosRecursosVinculados_g: Esquema.numero,
  recursosOrdinarios_g: Esquema.numero,
  receitaImpostosTransfEducacao_h: Esquema.numero,
  transferenciaFundeb_h: Esquema.numero,
  outrosRecursosEducacao_h: Esquema.numero,
  receitaImpostosTransfSaude_h: Esquema.numero,
  outrosRecursosSaude_h: Esquema.numero,
  destinadosAssistenciaSocial_h: Esquema.numero,
  destinadosRPPSPrevidenciario_h: Esquema.numero,
  destinadosRPPSFinanceiro_h: Esquema.numero,
  destinadosRPPSAdministracao_h: Esquema.numero,
  operacoesCreditoExcetoSaude_h: Esquema.numero,
  alienacaoBensAtivos_h: Esquema.numero,
  recursosExtraorcamentarios_h: Esquema.numero,
  outrosRecursosVinculados_h: Esquema.numero,
  recursosOrdinarios_h: Esquema.numero,
  receitaImpostosTransfEducacao_i: Esquema.numero,
  transferenciaFundeb_i: Esquema.numero,
  outrosRecursosEducacao_i: Esquema.numero,
  receitaImpostosTransfSaude_i: Esquema.numero,
  outrosRecursosSaude_i: Esquema.numero,
  destinadosAssistenciaSocial_i: Esquema.numero,
  destinadosRPPSPrevidenciario_i: Esquema.numero,
  destinadosRPPSFinanceiro_i: Esquema.numero,
  destinadosRPPSAdministracao_i: Esquema.numero,
  operacoesCreditoExcetoSaude_i: Esquema.numero,
  alienacaoBensAtivos_i: Esquema.numero,
  recursosExtraorcamentarios_i: Esquema.numero,
  outrosRecursosVinculados_i: Esquema.numero,
  recursosOrdinarios_i: Esquema.numero,
  totalRecursosVinculados_i: Esquema.numero,
  totalRecursosVinculados_a: Esquema.numero,
  totalRecursosVinculados_b: Esquema.numero,
  totalRecursosVinculados_c: Esquema.numero,
  totalRecursosVinculados_d: Esquema.numero,
  totalRecursosVinculados_e: Esquema.numero,
  totalRecursosVinculados_g: Esquema.numero,
  totalRecursosVinculados_h: Esquema.numero,
  totalGeral_a: Esquema.numero,
  totalGeral_b: Esquema.numero,
  totalGeral_c: Esquema.numero,
  totalGeral_d: Esquema.numero,
  totalGeral_e: Esquema.numero,
  totalGeral_f: Esquema.numero,
  totalGeral_g: Esquema.numero,
  totalGeral_h: Esquema.numero,
  totalGeral_i: Esquema.numero,
  leg_destinadosRPPS_a: Esquema.numero,
  leg_operacoesDeCredito_a: Esquema.numero,
  leg_alienacaoBensAtivos_a: Esquema.numero,
  leg_outrosRecursosVinculados_a: Esquema.numero,
  leg_recursosOrdinarios_a: Esquema.numero,
  leg_destinadosRPPS_b: Esquema.numero,
  leg_operacoesDeCredito_b: Esquema.numero,
  leg_alienacaoBensAtivos_b: Esquema.numero,
  leg_outrosRecursosVinculados_b: Esquema.numero,
  leg_recursosOrdinarios_b: Esquema.numero,
  leg_destinadosRPPS_c: Esquema.numero,
  leg_operacoesDeCredito_c: Esquema.numero,
  leg_alienacaoBensAtivos_c: Esquema.numero,
  leg_outrosRecursosVinculados_c: Esquema.numero,
  leg_recursosOrdinarios_c: Esquema.numero,
  leg_destinadosRPPS_d: Esquema.numero,
  leg_operacoesDeCredito_d: Esquema.numero,
  leg_alienacaoBensAtivos_d: Esquema.numero,
  leg_outrosRecursosVinculados_d: Esquema.numero,
  leg_recursosOrdinarios_d: Esquema.numero,
  leg_destinadosRPPS_e: Esquema.numero,
  leg_operacoesDeCredito_e: Esquema.numero,
  leg_alienacaoBensAtivos_e: Esquema.numero,
  leg_outrosRecursosVinculados_e: Esquema.numero,
  leg_recursosOrdinarios_e: Esquema.numero,
  leg_destinadosRPPS_f: Esquema.numero,
  leg_operacoesDeCredito_f: Esquema.numero,
  leg_alienacaoBensAtivos_f: Esquema.numero,
  leg_outrosRecursosVinculados_f: Esquema.numero,
  leg_recursosOrdinarios_f: Esquema.numero,
  leg_destinadosRPPS_g: Esquema.numero,
  leg_operacoesDeCredito_g: Esquema.numero,
  leg_alienacaoBensAtivos_g: Esquema.numero,
  leg_outrosRecursosVinculados_g: Esquema.numero,
  leg_recursosOrdinarios_g: Esquema.numero,
  leg_destinadosRPPS_h: Esquema.numero,
  leg_operacoesDeCredito_h: Esquema.numero,
  leg_alienacaoBensAtivos_h: Esquema.numero,
  leg_outrosRecursosVinculados_h: Esquema.numero,
  leg_recursosOrdinarios_h: Esquema.numero,
  leg_totalRecursosVinculados_a: Esquema.numero,
  leg_totalRecursosVinculados_b: Esquema.numero,
  leg_totalRecursosVinculados_c: Esquema.numero,
  leg_totalRecursosVinculados_d: Esquema.numero,
  leg_totalRecursosVinculados_e: Esquema.numero,
  leg_totalRecursosVinculados_f: Esquema.numero,
  leg_totalRecursosVinculados_g: Esquema.numero,
  leg_totalRecursosVinculados_h: Esquema.numero,
  leg_totalGeral_a: Esquema.numero,
  leg_totalGeral_b: Esquema.numero,
  leg_totalGeral_c: Esquema.numero,
  leg_totalGeral_d: Esquema.numero,
  leg_totalGeral_e: Esquema.numero,
  leg_totalGeral_f: Esquema.numero,
  leg_totalGeral_g: Esquema.numero,
  leg_totalGeral_h: Esquema.numero,
  con_receitaImpostosTransfEducacao_a: Esquema.numero,
  con_transferenciaFundeb_a: Esquema.numero,
  con_outrosRecursosEducacao_a: Esquema.numero,
  con_receitaImpostosTransfSaude_a: Esquema.numero,
  con_outrosRecursosSaude_a: Esquema.numero,
  con_destinadosAssistenciaSocial_a: Esquema.numero,
  con_operacoesCreditoExcetoSaude_a: Esquema.numero,
  con_alienacaoBensAtivos_a: Esquema.numero,
  con_outrosRecursosVinculados_a: Esquema.numero,
  con_recursosOrdinarios_a: Esquema.numero,
  con_recursosPropriosConsorcio_a: Esquema.numero,  
  con_receitaImpostosTransfEducacao_b: Esquema.numero,
  con_transferenciaFundeb_b: Esquema.numero,
  con_outrosRecursosEducacao_b: Esquema.numero,
  con_receitaImpostosTransfSaude_b: Esquema.numero,
  con_outrosRecursosSaude_b: Esquema.numero,
  con_destinadosAssistenciaSocial_b: Esquema.numero,
  con_operacoesCreditoExcetoSaude_b: Esquema.numero,
  con_alienacaoBensAtivos_b: Esquema.numero,
  con_outrosRecursosVinculados_b: Esquema.numero,
  con_recursosOrdinarios_b: Esquema.numero,
  con_recursosPropriosConsorcio_b: Esquema.numero, 
  con_receitaImpostosTransfEducacao_c: Esquema.numero,
  con_transferenciaFundeb_c: Esquema.numero,
  con_outrosRecursosEducacao_c: Esquema.numero,
  con_receitaImpostosTransfSaude_c: Esquema.numero,
  con_outrosRecursosSaude_c: Esquema.numero,
  con_destinadosAssistenciaSocial_c: Esquema.numero,
  con_operacoesCreditoExcetoSaude_c: Esquema.numero,
  con_alienacaoBensAtivos_c: Esquema.numero,
  con_outrosRecursosVinculados_c: Esquema.numero,
  con_recursosOrdinarios_c: Esquema.numero,
  con_recursosPropriosConsorcio_c: Esquema.numero, 
  con_receitaImpostosTransfEducacao_d: Esquema.numero,
  con_transferenciaFundeb_d: Esquema.numero,
  con_outrosRecursosEducacao_d: Esquema.numero,
  con_receitaImpostosTransfSaude_d: Esquema.numero,
  con_outrosRecursosSaude_d: Esquema.numero,
  con_destinadosAssistenciaSocial_d: Esquema.numero,
  con_operacoesCreditoExcetoSaude_d: Esquema.numero,
  con_alienacaoBensAtivos_d: Esquema.numero,
  con_outrosRecursosVinculados_d: Esquema.numero,
  con_recursosOrdinarios_d: Esquema.numero,
  con_recursosPropriosConsorcio_d: Esquema.numero, 
  con_receitaImpostosTransfEducacao_e: Esquema.numero,
  con_transferenciaFundeb_e: Esquema.numero,
  con_outrosRecursosEducacao_e: Esquema.numero,
  con_receitaImpostosTransfSaude_e: Esquema.numero,
  con_outrosRecursosSaude_e: Esquema.numero,
  con_destinadosAssistenciaSocial_e: Esquema.numero,
  con_operacoesCreditoExcetoSaude_e: Esquema.numero,
  con_alienacaoBensAtivos_e: Esquema.numero,
  con_outrosRecursosVinculados_e: Esquema.numero,
  con_recursosOrdinarios_e: Esquema.numero,
  con_recursosPropriosConsorcio_e: Esquema.numero, 
  con_receitaImpostosTransfEducacao_f: Esquema.numero,
  con_transferenciaFundeb_f: Esquema.numero,
  con_outrosRecursosEducacao_f: Esquema.numero,
  con_receitaImpostosTransfSaude_f: Esquema.numero,
  con_outrosRecursosSaude_f: Esquema.numero,
  con_destinadosAssistenciaSocial_f: Esquema.numero,
  con_operacoesCreditoExcetoSaude_f: Esquema.numero,
  con_alienacaoBensAtivos_f: Esquema.numero,
  con_outrosRecursosVinculados_f: Esquema.numero,
  con_recursosOrdinarios_f: Esquema.numero,
  con_recursosPropriosConsorcio_f: Esquema.numero,
  con_receitaImpostosTransfEducacao_g: Esquema.numero,
  con_transferenciaFundeb_g: Esquema.numero,
  con_outrosRecursosEducacao_g: Esquema.numero,
  con_receitaImpostosTransfSaude_g: Esquema.numero,
  con_outrosRecursosSaude_g: Esquema.numero,
  con_destinadosAssistenciaSocial_g: Esquema.numero,
  con_operacoesCreditoExcetoSaude_g: Esquema.numero,
  con_alienacaoBensAtivos_g: Esquema.numero,
  con_outrosRecursosVinculados_g: Esquema.numero,
  con_recursosOrdinarios_g: Esquema.numero,
  con_recursosPropriosConsorcio_g: Esquema.numero, 
  con_receitaImpostosTransfEducacao_h: Esquema.numero,
  con_transferenciaFundeb_h: Esquema.numero,
  con_outrosRecursosEducacao_h: Esquema.numero,
  con_receitaImpostosTransfSaude_h: Esquema.numero,
  con_outrosRecursosSaude_h: Esquema.numero,
  con_destinadosAssistenciaSocial_h: Esquema.numero,
  con_operacoesCreditoExcetoSaude_h: Esquema.numero,
  con_alienacaoBensAtivos_h: Esquema.numero,
  con_outrosRecursosVinculados_h: Esquema.numero,
  con_recursosOrdinarios_h: Esquema.numero,
  con_recursosPropriosConsorcio_h: Esquema.numero,
  con_totalRecursosVinculados_a: Esquema.numero,
  con_totalRecursosVinculados_b: Esquema.numero,
  con_totalRecursosVinculados_c: Esquema.numero,
  con_totalRecursosVinculados_d: Esquema.numero,
  con_totalRecursosVinculados_e: Esquema.numero,
  con_totalRecursosVinculados_f: Esquema.numero, 
  con_totalRecursosVinculados_g: Esquema.numero,
  con_totalRecursosVinculados_h: Esquema.numero,
  con_totalGeral_a: Esquema.numero,
  con_totalGeral_b: Esquema.numero,
  con_totalGeral_c: Esquema.numero,
  con_totalGeral_d: Esquema.numero,
  con_totalGeral_e: Esquema.numero,
  con_totalGeral_f: Esquema.numero,
  con_totalGeral_g: Esquema.numero,
  con_totalGeral_h: Esquema.numero,
  ehLegislativo:  Esquema.caracter,
  ehExecutivo: Esquema.caracter,
  ehConsorcio: Esquema.caracter,
  dataAtual: Esquema.caracter,
  listaAssinaturas : Esquema.objeto([
                              nome: Esquema.caracter,
                              cpf: Esquema.caracter,
                              funcao: Esquema.caracter,
                              complemento: Esquema.caracter
                          ])
];

fonte = Dados.dinamico.v2.novo(camposDinamicos);

/*Parametros do Relatório*/
exercicio = parametros.exercicio.valor;
poder = parametros.poder.selecionado?.valor?:nulo;
entidadesLista = parametros.entidades?.valor?:nulo;
emissao = parametros.emissao?.selecionado?.valor?:nulo;
periodo = parametros.periodo?.valor?:nulo;
assinatura = parametros.assinatura?.valor?:nulo;

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

dataAtual = Datas.hoje();
dataAtual = dataAtual.formatar('dd/MM/yyyy');

listaEntidadeExecutivo = [];
listaEntidadeLegislativo = [];
listaEntidadeConsorcio = [];
// pré defininndo as entidades conforme os parâmetros
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "natureza.id,id"
criterioEntidades = "";

if(poder == "INDIVIDUAL"){
  if(entidadesLista == "" || entidadesLista == nulo){
    suspender("Nos parâmetros de emissão do relatório ao selecionar 'Poder Individual', o campo 'Entidades' deve ser preenchido.");
  }else{
    criterioEntidades = "id in ($entidadesLista)";
  }
}else{
  criterioEntidades = "id > 0 ";
}


ehLegislativo = false;
ehExecutivo = false;
ehConsorcio = false;
percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  
  if(poder == "EXECUTIVO" && e.natureza.id != 1066){
    listaEntidadeExecutivo << e.id
    ehExecutivo = true;
    ehLegislativo = false;
    ehConsorcio = false;
  } 
  if(poder == "LEGISLATIVO" && e.natureza.id == 1066){
    listaEntidadeLegislativo << e.id
    ehLegislativo = true;
    ehExecutivo = false;
    ehConsorcio = false;
  } 
  if(poder == "CONSOLIDADO"){
    ehConsorcio = false;
    ehLegislativo = false;
    ehExecutivo = true;
    listaEntidadeExecutivo << e.id
  }
  if(poder == "INDIVIDUAL"){
    ehConsorcio = false;
    if(e.natureza.id != 1066){
        listaEntidadeExecutivo << e.id
        ehExecutivo = true;
    }    
    if(e.natureza.id == 1066){
        listaEntidadeLegislativo << e.id
        ehLegislativo = true;
    }
  }
  if(poder == "CONSORCIO"){
    listaEntidadeConsorcio << e.id
    ehLegislativo = false;
    ehExecutivo = false;
    ehConsorcio = true;
  }

}

if(ehLegislativo == false){
	listaEntidadeLegislativo << 0;
}
if(ehExecutivo == false){
	listaEntidadeExecutivo << 0;
}
if(ehConsorcio == false){
	listaEntidadeConsorcio << 0;
}


//if(mostraLog){
  imprimir "Entidades Executivo: $listaEntidadeExecutivo >> Executivo: $ehExecutivo"
  imprimir "Entidades Legislativo: $listaEntidadeLegislativo >> Legislativo: $ehLegislativo"
  imprimir "Entidades Consórcio: $listaEntidadeConsorcio >> Consórcio: $ehConsorcio"
//}

//Identifica Mes
mes = "";

switch(emissao){
  case {emissao == "M"} : mes = periodo; break;
  case {emissao == "B"} : mes = periodo*2; break;
  case {emissao == "T"} : mes = periodo*3; break;
  case {emissao == "Q"} : mes = periodo*4; break;
  case {emissao == "S"} : mes = periodo*6; break;
  case {emissao == "A"} : mes = 12; break;
  default: mes = 12;
}

if(mes > 12){
  mes = 12
}

/*ASSINATURAS*/
  
  listaAssinaturas = [];
  // chama função utilitária que gera a assintura dos relatórios
  listaAssinaturas = utilitarios.geraAssinatura(codigoAssinatura: assinatura, entidade: (poder == "CONSOLIDADO" || (poder == "INDIVIDUAL" && entidadesLista == "")) ? contextoExecucao.idEntidade : entidadesLista)
    
/* FIM DAS ASSINATURAS */


//IMPORTAÇÃO DE COMPONENTE Executivo
componente = importar "componente_rgf_anexo5_2022_executivo";
//dadosComponente = componente.listaDadosRelatorio(exercicio,mes,poder,listaEntidadeExecutivo);
dadosComponente = componente.listaDadosRelatorio(exercicio: exercicio, mes: mes, poder: poder, listaEntidadeExecutivo: listaEntidadeExecutivo, mostraLog: mostraLog);

percorrer(dadosComponente){ dadosComponente ->
  receitaImpostosTransfEducacao_a = Numeros.arredonda(dadosComponente.receitaImpostosTransfEducacao_a,2);
  transferenciaFundeb_a = Numeros.arredonda(dadosComponente.transferenciaFundeb_a,2);
  outrosRecursosEducacao_a = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_a,2);
  receitaImpostosTransfSaude_a = Numeros.arredonda(dadosComponente.receitaImpostosTransfSaude_a,2);
  outrosRecursosSaude_a = Numeros.arredonda(dadosComponente.outrosRecursosSaude_a,2);
  destinadosAssistenciaSocial_a = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_a,2);
  destinadosRPPSPrevidenciario_a = Numeros.arredonda(dadosComponente.destinadosRPPSPrevidenciario_a,2);
  destinadosRPPSFinanceiro_a = Numeros.arredonda(dadosComponente.destinadosRPPSFinanceiro_a,2);
  destinadosRPPSAdministracao_a = Numeros.arredonda(dadosComponente.destinadosRPPSAdministracao_a,2);
  operacoesCreditoExcetoSaude_a = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_a,2);
  alienacaoBensAtivos_a = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_a,2);
  recursosExtraorcamentarios_a = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_a,2);
  outrosRecursosVinculados_a = Numeros.arredonda(dadosComponente.outrosRecursosVinculados_a,2);
  recursosOrdinarios_a = Numeros.arredonda(dadosComponente.recursosOrdinarios_a,2);
  receitaImpostosTransfEducacao_b = Numeros.arredonda(dadosComponente.receitaImpostosTransfEducacao_b,2);
  transferenciaFundeb_b = Numeros.arredonda(dadosComponente.transferenciaFundeb_b,2);
  outrosRecursosEducacao_b = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_b,2);
  receitaImpostosTransfSaude_b = Numeros.arredonda(dadosComponente.receitaImpostosTransfSaude_b,2);
  outrosRecursosSaude_b = Numeros.arredonda(dadosComponente.outrosRecursosSaude_b,2);
  destinadosAssistenciaSocial_b = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_b,2);
  destinadosRPPSPrevidenciario_b = Numeros.arredonda(dadosComponente.destinadosRPPSPrevidenciario_b,2);
  destinadosRPPSFinanceiro_b = Numeros.arredonda(dadosComponente.destinadosRPPSFinanceiro_b,2);
  destinadosRPPSAdministracao_b = Numeros.arredonda(dadosComponente.destinadosRPPSAdministracao_b,2);
  operacoesCreditoExcetoSaude_b = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_b,2);
  alienacaoBensAtivos_b = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_b,2);
  recursosExtraorcamentarios_b = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_b,2);
  outrosRecursosVinculados_b = Numeros.arredonda(dadosComponente.outrosRecursosVinculados_b,2);
  recursosOrdinarios_b = Numeros.arredonda(dadosComponente.recursosOrdinarios_b,2);
  receitaImpostosTransfEducacao_c = Numeros.arredonda(dadosComponente.receitaImpostosTransfEducacao_c,2);
  transferenciaFundeb_c = Numeros.arredonda(dadosComponente.transferenciaFundeb_c,2);
  outrosRecursosEducacao_c = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_c,2);
  receitaImpostosTransfSaude_c = Numeros.arredonda(dadosComponente.receitaImpostosTransfSaude_c,2);
  outrosRecursosSaude_c = Numeros.arredonda(dadosComponente.outrosRecursosSaude_c,2);
  destinadosAssistenciaSocial_c = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_c,2);
  destinadosRPPSPrevidenciario_c = Numeros.arredonda(dadosComponente.destinadosRPPSPrevidenciario_c,2);
  destinadosRPPSFinanceiro_c = Numeros.arredonda(dadosComponente.destinadosRPPSFinanceiro_c,2);
  destinadosRPPSAdministracao_c = Numeros.arredonda(dadosComponente.destinadosRPPSAdministracao_c,2);
  operacoesCreditoExcetoSaude_c = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_c,2);
  alienacaoBensAtivos_c = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_c,2);
  recursosExtraorcamentarios_c = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_c,2);
  outrosRecursosVinculados_c = Numeros.arredonda(dadosComponente.outrosRecursosVinculados_c,2);
  recursosOrdinarios_c = Numeros.arredonda(dadosComponente.recursosOrdinarios_c,2);
  receitaImpostosTransfEducacao_d = Numeros.arredonda(dadosComponente.receitaImpostosTransfEducacao_d,2);
  transferenciaFundeb_d = Numeros.arredonda(dadosComponente.transferenciaFundeb_d,2);
  outrosRecursosEducacao_d = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_d,2);
  receitaImpostosTransfSaude_d = Numeros.arredonda(dadosComponente.receitaImpostosTransfSaude_d,2);
  outrosRecursosSaude_d = Numeros.arredonda(dadosComponente.outrosRecursosSaude_d,2);
  destinadosAssistenciaSocial_d = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_d,2);
  destinadosRPPSPrevidenciario_d = Numeros.arredonda(dadosComponente.destinadosRPPSPrevidenciario_d,2);
  destinadosRPPSFinanceiro_d = Numeros.arredonda(dadosComponente.destinadosRPPSFinanceiro_d,2);
  destinadosRPPSAdministracao_d = Numeros.arredonda(dadosComponente.destinadosRPPSAdministracao_d,2);
  operacoesCreditoExcetoSaude_d = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_d,2);
  alienacaoBensAtivos_d = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_d,2);
  recursosExtraorcamentarios_d = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_d,2);
  outrosRecursosVinculados_d = Numeros.arredonda(dadosComponente.outrosRecursosVinculados_d,2);
  recursosOrdinarios_d = Numeros.arredonda(dadosComponente.recursosOrdinarios_d,2);
  receitaImpostosTransfEducacao_e = Numeros.arredonda(dadosComponente.receitaImpostosTransfEducacao_e,2);
  transferenciaFundeb_e = Numeros.arredonda(dadosComponente.transferenciaFundeb_e,2);
  outrosRecursosEducacao_e = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_e,2);
  receitaImpostosTransfSaude_e = Numeros.arredonda(dadosComponente.receitaImpostosTransfSaude_e,2);
  outrosRecursosSaude_e = Numeros.arredonda(dadosComponente.outrosRecursosSaude_e,2);
  destinadosAssistenciaSocial_e = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_e,2);
  destinadosRPPSPrevidenciario_e = Numeros.arredonda(dadosComponente.destinadosRPPSPrevidenciario_e,2);
  destinadosRPPSFinanceiro_e = Numeros.arredonda(dadosComponente.destinadosRPPSFinanceiro_e,2);
  destinadosRPPSAdministracao_e = Numeros.arredonda(dadosComponente.destinadosRPPSAdministracao_e,2);
  operacoesCreditoExcetoSaude_e = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_e,2);
  alienacaoBensAtivos_e = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_e,2);
  recursosExtraorcamentarios_e = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_e,2);
  outrosRecursosVinculados_e = Numeros.arredonda(dadosComponente.outrosRecursosVinculados_e,2);
  recursosOrdinarios_e = Numeros.arredonda(dadosComponente.recursosOrdinarios_e,2);
  receitaImpostosTransfEducacao_g = Numeros.arredonda(dadosComponente.receitaImpostosTransfEducacao_g,2);
  transferenciaFundeb_g = Numeros.arredonda(dadosComponente.transferenciaFundeb_g,2);
  outrosRecursosEducacao_g = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_g,2);
  receitaImpostosTransfSaude_g = Numeros.arredonda(dadosComponente.receitaImpostosTransfSaude_g,2);
  outrosRecursosSaude_g = Numeros.arredonda(dadosComponente.outrosRecursosSaude_g,2);
  destinadosAssistenciaSocial_g = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_g,2);
  destinadosRPPSPrevidenciario_g = Numeros.arredonda(dadosComponente.destinadosRPPSPrevidenciario_g,2);
  destinadosRPPSFinanceiro_g = Numeros.arredonda(dadosComponente.destinadosRPPSFinanceiro_g,2);
  destinadosRPPSAdministracao_g = Numeros.arredonda(dadosComponente.destinadosRPPSAdministracao_g,2);
  operacoesCreditoExcetoSaude_g = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_g,2);
  alienacaoBensAtivos_g = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_g,2);
  recursosExtraorcamentarios_g = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_g,2);
  outrosRecursosVinculados_g = Numeros.arredonda(dadosComponente.outrosRecursosVinculados_g,2);
  recursosOrdinarios_g = Numeros.arredonda(dadosComponente.recursosOrdinarios_g,2);
  receitaImpostosTransfEducacao_h = Numeros.arredonda(dadosComponente.receitaImpostosTransfEducacao_h,2);
  transferenciaFundeb_h = Numeros.arredonda(dadosComponente.transferenciaFundeb_h,2);
  outrosRecursosEducacao_h = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_h,2);
  receitaImpostosTransfSaude_h = Numeros.arredonda(dadosComponente.receitaImpostosTransfSaude_h,2);
  outrosRecursosSaude_h = Numeros.arredonda(dadosComponente.outrosRecursosSaude_h,2);
  destinadosAssistenciaSocial_h = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_h,2);
  destinadosRPPSPrevidenciario_h = Numeros.arredonda(dadosComponente.destinadosRPPSPrevidenciario_h,2);
  destinadosRPPSFinanceiro_h = Numeros.arredonda(dadosComponente.destinadosRPPSFinanceiro_h,2);
  destinadosRPPSAdministracao_h = Numeros.arredonda(dadosComponente.destinadosRPPSAdministracao_h,2);
  operacoesCreditoExcetoSaude_h = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_h,2);
  alienacaoBensAtivos_h = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_h,2);
  recursosExtraorcamentarios_h = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_h,2);
  outrosRecursosVinculados_h = Numeros.arredonda(dadosComponente.outrosRecursosVinculados_h,2);
  recursosOrdinarios_h = Numeros.arredonda(dadosComponente.recursosOrdinarios_h,2);
  receitaImpostosTransfEducacao_i = Numeros.arredonda(dadosComponente.receitaImpostosTransfEducacao_i,2);
  transferenciaFundeb_i = Numeros.arredonda(dadosComponente.transferenciaFundeb_i,2);
  outrosRecursosEducacao_i = Numeros.arredonda(dadosComponente.outrosRecursosEducacao_i,2);
  receitaImpostosTransfSaude_i = Numeros.arredonda(dadosComponente.receitaImpostosTransfSaude_i,2);
  outrosRecursosSaude_i = Numeros.arredonda(dadosComponente.outrosRecursosSaude_i,2);
  destinadosAssistenciaSocial_i = Numeros.arredonda(dadosComponente.destinadosAssistenciaSocial_i,2);
  destinadosRPPSPrevidenciario_i = Numeros.arredonda(dadosComponente.destinadosRPPSPrevidenciario_i,2);
  destinadosRPPSFinanceiro_i = Numeros.arredonda(dadosComponente.destinadosRPPSFinanceiro_i,2);
  destinadosRPPSAdministracao_i = Numeros.arredonda(dadosComponente.destinadosRPPSAdministracao_i,2);
  operacoesCreditoExcetoSaude_i = Numeros.arredonda(dadosComponente.operacoesCreditoExcetoSaude_i,2);
  alienacaoBensAtivos_i = Numeros.arredonda(dadosComponente.alienacaoBensAtivos_i,2);
  recursosExtraorcamentarios_i = Numeros.arredonda(dadosComponente.recursosExtraorcamentarios_i,2);
  outrosRecursosVinculados_i = Numeros.arredonda(dadosComponente.outrosRecursosVinculados_i,2);
  recursosOrdinarios_i = Numeros.arredonda(dadosComponente.recursosOrdinarios_i,2);
  totalRecursosVinculados_i = Numeros.arredonda(dadosComponente.totalRecursosVinculados_i,2);
  totalRecursosVinculados_a = Numeros.arredonda(dadosComponente.totalRecursosVinculados_a,2);
  totalRecursosVinculados_b = Numeros.arredonda(dadosComponente.totalRecursosVinculados_b,2);
  totalRecursosVinculados_c = Numeros.arredonda(dadosComponente.totalRecursosVinculados_c,2);
  totalRecursosVinculados_d = Numeros.arredonda(dadosComponente.totalRecursosVinculados_d,2);
  totalRecursosVinculados_e = Numeros.arredonda(dadosComponente.totalRecursosVinculados_e,2);
  totalRecursosVinculados_g = Numeros.arredonda(dadosComponente.totalRecursosVinculados_g,2);
  totalRecursosVinculados_h = Numeros.arredonda(dadosComponente.totalRecursosVinculados_h,2);
  totalGeral_a = Numeros.arredonda(dadosComponente.totalGeral_a,2);
  totalGeral_b = Numeros.arredonda(dadosComponente.totalGeral_b,2);
  totalGeral_c = Numeros.arredonda(dadosComponente.totalGeral_c,2);
  totalGeral_d = Numeros.arredonda(dadosComponente.totalGeral_d,2);
  totalGeral_e = Numeros.arredonda(dadosComponente.totalGeral_e,2);
  totalGeral_f = Numeros.arredonda(dadosComponente.totalGeral_f,2);
  totalGeral_g = Numeros.arredonda(dadosComponente.totalGeral_g,2);
  totalGeral_h = Numeros.arredonda(dadosComponente.totalGeral_h,2);
  totalGeral_i = Numeros.arredonda(dadosComponente.totalGeral_i,2);
}


//IMPORTAÇÃO DE COMPONENTE Legislativo
componente = importar "componente_rgf_anexo5_2022_legislativo";
//dadosComponenteLeg = componente.listaDadosRelatorio(exercicio,mes,poder,listaEntidadeLegislativo);
dadosComponenteLeg = componente.listaDadosRelatorio(exercicio: exercicio, mes: mes, poder: poder, listaEntidadeLegislativo: listaEntidadeLegislativo, mostraLog: mostraLog);

percorrer(dadosComponenteLeg){ dadosComponenteLeg ->
    leg_destinadosRPPS_a = Numeros.arredonda(dadosComponenteLeg.leg_destinadosRPPS_a,2);
    leg_operacoesDeCredito_a = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_a,2);
    leg_alienacaoBensAtivos_a = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_a,2);
    leg_outrosRecursosVinculados_a = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_a,2);
    leg_recursosOrdinarios_a = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_a,2);
    leg_destinadosRPPS_b = Numeros.arredonda(dadosComponenteLeg.leg_destinadosRPPS_b,2);
    leg_operacoesDeCredito_b = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_b,2);
    leg_alienacaoBensAtivos_b = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_b,2);
    leg_outrosRecursosVinculados_b = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_b,2);
    leg_recursosOrdinarios_b = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_b,2);
    leg_destinadosRPPS_c = Numeros.arredonda(dadosComponenteLeg.leg_destinadosRPPS_c,2);
    leg_operacoesDeCredito_c = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_c,2);
    leg_alienacaoBensAtivos_c = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_c,2);
    leg_outrosRecursosVinculados_c = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_c,2);
    leg_recursosOrdinarios_c = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_c,2);
    leg_destinadosRPPS_d = Numeros.arredonda(dadosComponenteLeg.leg_destinadosRPPS_d,2);
    leg_operacoesDeCredito_d = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_d,2);
    leg_alienacaoBensAtivos_d = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_d,2);
    leg_outrosRecursosVinculados_d = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_d,2);
    leg_recursosOrdinarios_d = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_d,2);
    leg_destinadosRPPS_e = Numeros.arredonda(dadosComponenteLeg.leg_destinadosRPPS_e,2);
    leg_operacoesDeCredito_e = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_e,2);
    leg_alienacaoBensAtivos_e = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_e,2);
    leg_outrosRecursosVinculados_e = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_e,2);
    leg_recursosOrdinarios_e = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_e,2);
    leg_destinadosRPPS_f = Numeros.arredonda(dadosComponenteLeg.leg_destinadosRPPS_f,2);
    leg_operacoesDeCredito_f = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_f, 2);
    leg_alienacaoBensAtivos_f = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_f,2);
    leg_outrosRecursosVinculados_f = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_f,2);
    leg_recursosOrdinarios_f = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_f,2);
    leg_destinadosRPPS_g = Numeros.arredonda(dadosComponenteLeg.leg_destinadosRPPS_g,2);
    leg_operacoesDeCredito_g = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_g,2);
    leg_alienacaoBensAtivos_g = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_g,2);
    leg_outrosRecursosVinculados_g = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_g,2);
    leg_recursosOrdinarios_g = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_g,2);
    leg_destinadosRPPS_h = Numeros.arredonda(dadosComponenteLeg.leg_destinadosRPPS_h,2);
    leg_operacoesDeCredito_h = Numeros.arredonda(dadosComponenteLeg.leg_operacoesDeCredito_h,2);
    leg_alienacaoBensAtivos_h = Numeros.arredonda(dadosComponenteLeg.leg_alienacaoBensAtivos_h,2);
    leg_outrosRecursosVinculados_h = Numeros.arredonda(dadosComponenteLeg.leg_outrosRecursosVinculados_h,2);
    leg_recursosOrdinarios_h = Numeros.arredonda(dadosComponenteLeg.leg_recursosOrdinarios_h,2);
    leg_totalRecursosVinculados_a = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_a,2);
    leg_totalRecursosVinculados_b = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_b,2);
    leg_totalRecursosVinculados_c = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_c,2);
    leg_totalRecursosVinculados_d = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_d,2);
    leg_totalRecursosVinculados_e = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_e,2);
    leg_totalRecursosVinculados_f = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_f,2);
    leg_totalRecursosVinculados_g = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_g,2);
    leg_totalRecursosVinculados_h = Numeros.arredonda(dadosComponenteLeg.leg_totalRecursosVinculados_h,2);
    leg_totalGeral_a = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_a,2);
    leg_totalGeral_b = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_b,2);
    leg_totalGeral_c = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_c,2);
    leg_totalGeral_d = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_d,2);
    leg_totalGeral_e = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_e,2);
    leg_totalGeral_f = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_f,2);
    leg_totalGeral_g = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_g,2);
    leg_totalGeral_h = Numeros.arredonda(dadosComponenteLeg.leg_totalGeral_h,2);
}


//IMPORTAÇÃO DE COMPONENTE Consórcio
componente = importar "componente_rgf_anexo5_2022_consorcio";
//dadosComponente = componente.listaDadosRelatorio(exercicio,mes,poder,listaEntidadeExecutivo);
dadosComponenteCon = componente.listaDadosRelatorio(exercicio: exercicio, mes: mes, poder: poder, listaEntidadeConsorcio: listaEntidadeConsorcio, mostraLog: mostraLog);

percorrer(dadosComponenteCon){ dadosComponenteCon ->
  con_receitaImpostosTransfEducacao_a = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfEducacao_a,2);
  con_transferenciaFundeb_a = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_a,2);
  con_outrosRecursosEducacao_a = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_a,2);
  con_receitaImpostosTransfSaude_a = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfSaude_a,2);
  con_outrosRecursosSaude_a = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_a,2);
  con_destinadosAssistenciaSocial_a = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_a,2);
  con_operacoesCreditoExcetoSaude_a = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_a,2);
  con_alienacaoBensAtivos_a = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_a,2);
  con_outrosRecursosVinculados_a = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_a,2);
  con_recursosOrdinarios_a = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_a,2);
  con_recursosPropriosConsorcio_a = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_a,2);
  con_receitaImpostosTransfEducacao_b = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfEducacao_b,2);
  con_transferenciaFundeb_b = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_b,2);
  con_outrosRecursosEducacao_b = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_b,2);
  con_receitaImpostosTransfSaude_b = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfSaude_b,2);
  con_outrosRecursosSaude_b = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_b,2);
  con_destinadosAssistenciaSocial_b = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_b,2);
  con_operacoesCreditoExcetoSaude_b = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_b,2);
  con_alienacaoBensAtivos_b = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_b,2);
  con_outrosRecursosVinculados_b = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_b,2);
  con_recursosOrdinarios_b = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_b,2);
  con_recursosPropriosConsorcio_b = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_b,2);
  con_receitaImpostosTransfEducacao_c = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfEducacao_c,2);
  con_transferenciaFundeb_c = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_c,2);
  con_outrosRecursosEducacao_c = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_c,2);
  con_receitaImpostosTransfSaude_c = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfSaude_c,2);
  con_outrosRecursosSaude_c = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_c,2);
  con_destinadosAssistenciaSocial_c = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_c,2);
  con_operacoesCreditoExcetoSaude_c = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_c,2);
  con_alienacaoBensAtivos_c = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_c,2);
  con_outrosRecursosVinculados_c = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_c,2);
  con_recursosOrdinarios_c = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_c,2);
  con_recursosPropriosConsorcio_c = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_c,2); 
  con_receitaImpostosTransfEducacao_d = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfEducacao_d,2);
  con_transferenciaFundeb_d = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_d,2);
  con_outrosRecursosEducacao_d = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_d,2);
  con_receitaImpostosTransfSaude_d = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfSaude_d,2);
  con_outrosRecursosSaude_d = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_d,2);
  con_destinadosAssistenciaSocial_d = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_d,2);
  con_operacoesCreditoExcetoSaude_d = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_d,2);
  con_alienacaoBensAtivos_d = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_d,2);
  con_outrosRecursosVinculados_d = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_d,2);
  con_recursosOrdinarios_d = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_d,2);
  con_recursosPropriosConsorcio_d = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_d,2); 
  con_receitaImpostosTransfEducacao_e = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfEducacao_e,2);
  con_transferenciaFundeb_e = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_e,2);
  con_outrosRecursosEducacao_e = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_e,2);
  con_receitaImpostosTransfSaude_e = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfSaude_e,2);
  con_outrosRecursosSaude_e = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_e,2);
  con_destinadosAssistenciaSocial_e = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_e,2);
  con_operacoesCreditoExcetoSaude_e = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_e,2);
  con_alienacaoBensAtivos_e = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_e,2);
  con_outrosRecursosVinculados_e = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_e,2);
  con_recursosOrdinarios_e = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_e,2);
  con_recursosPropriosConsorcio_e = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_e,2); 
  con_receitaImpostosTransfEducacao_f = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfEducacao_f,2); 
  con_transferenciaFundeb_f = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_f,2); 
  con_outrosRecursosEducacao_f = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_f,2); 
  con_receitaImpostosTransfSaude_f = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfSaude_f,2); 
  con_outrosRecursosSaude_f = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_f,2); 
  con_destinadosAssistenciaSocial_f = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_f,2); 
  con_operacoesCreditoExcetoSaude_f = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_f,2); 
  con_alienacaoBensAtivos_f = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_f,2); 
  con_outrosRecursosVinculados_f = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_f,2);  
  con_recursosOrdinarios_f = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_f,2);  
  con_recursosPropriosConsorcio_f = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_f,2); 
  con_receitaImpostosTransfEducacao_g = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfEducacao_g,2);
  con_transferenciaFundeb_g = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_g,2);
  con_outrosRecursosEducacao_g = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_g,2);
  con_receitaImpostosTransfSaude_g = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfSaude_g,2);
  con_outrosRecursosSaude_g = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_g,2);
  con_destinadosAssistenciaSocial_g = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_g,2);
  con_operacoesCreditoExcetoSaude_g = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_g,2);
  con_alienacaoBensAtivos_g = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_g,2);
  con_outrosRecursosVinculados_g = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_g,2);
  con_recursosOrdinarios_g = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_g,2);
  con_recursosPropriosConsorcio_g = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_g,2);
  con_receitaImpostosTransfEducacao_h = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfEducacao_h,2);
  con_transferenciaFundeb_h = Numeros.arredonda(dadosComponenteCon.con_transferenciaFundeb_h,2);
  con_outrosRecursosEducacao_h = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosEducacao_h,2);
  con_receitaImpostosTransfSaude_h = Numeros.arredonda(dadosComponenteCon.con_receitaImpostosTransfSaude_h,2);
  con_outrosRecursosSaude_h = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosSaude_h,2);
  con_destinadosAssistenciaSocial_h = Numeros.arredonda(dadosComponenteCon.con_destinadosAssistenciaSocial_h,2);
  con_operacoesCreditoExcetoSaude_h = Numeros.arredonda(dadosComponenteCon.con_operacoesCreditoExcetoSaude_h,2);
  con_alienacaoBensAtivos_h = Numeros.arredonda(dadosComponenteCon.con_alienacaoBensAtivos_h,2);
  con_outrosRecursosVinculados_h = Numeros.arredonda(dadosComponenteCon.con_outrosRecursosVinculados_h,2);
  con_recursosOrdinarios_h = Numeros.arredonda(dadosComponenteCon.con_recursosOrdinarios_h,2);
  con_recursosPropriosConsorcio_h = Numeros.arredonda(dadosComponenteCon.con_recursosPropriosConsorcio_h,2); 
  con_totalRecursosVinculados_a = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_a,2);
  con_totalRecursosVinculados_b = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_b,2);
  con_totalRecursosVinculados_c = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_c,2);
  con_totalRecursosVinculados_d = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_d,2);
  con_totalRecursosVinculados_e = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_e,2);
  con_totalRecursosVinculados_f = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_f,2);
  con_totalRecursosVinculados_g = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_g,2);
  con_totalRecursosVinculados_h = Numeros.arredonda(dadosComponenteCon.con_totalRecursosVinculados_h,2);
  con_totalGeral_a = Numeros.arredonda(dadosComponenteCon.con_totalGeral_a,2);
  con_totalGeral_b = Numeros.arredonda(dadosComponenteCon.con_totalGeral_b,2);
  con_totalGeral_c = Numeros.arredonda(dadosComponenteCon.con_totalGeral_c,2);
  con_totalGeral_d = Numeros.arredonda(dadosComponenteCon.con_totalGeral_d,2);
  con_totalGeral_e = Numeros.arredonda(dadosComponenteCon.con_totalGeral_e,2);
  con_totalGeral_f = Numeros.arredonda(dadosComponenteCon.con_totalGeral_f,2);
  con_totalGeral_g = Numeros.arredonda(dadosComponenteCon.con_totalGeral_g,2);
  con_totalGeral_h = Numeros.arredonda(dadosComponenteCon.con_totalGeral_h,2);
}


fonte.inserirLinha([
  receitaImpostosTransfEducacao_a: receitaImpostosTransfEducacao_a,
  transferenciaFundeb_a: transferenciaFundeb_a,
  outrosRecursosEducacao_a: outrosRecursosEducacao_a,
  receitaImpostosTransfSaude_a: receitaImpostosTransfSaude_a,
  outrosRecursosSaude_a: outrosRecursosSaude_a,
  destinadosAssistenciaSocial_a: destinadosAssistenciaSocial_a,
  destinadosRPPSPrevidenciario_a: destinadosRPPSPrevidenciario_a,
  destinadosRPPSFinanceiro_a: destinadosRPPSFinanceiro_a,
  destinadosRPPSAdministracao_a: destinadosRPPSAdministracao_a,
  operacoesCreditoExcetoSaude_a: operacoesCreditoExcetoSaude_a,
  alienacaoBensAtivos_a: alienacaoBensAtivos_a,
  recursosExtraorcamentarios_a: recursosExtraorcamentarios_a,
  outrosRecursosVinculados_a: outrosRecursosVinculados_a,
  recursosOrdinarios_a: recursosOrdinarios_a,
  receitaImpostosTransfEducacao_b: receitaImpostosTransfEducacao_b,
  transferenciaFundeb_b: transferenciaFundeb_b,
  outrosRecursosEducacao_b: outrosRecursosEducacao_b,
  receitaImpostosTransfSaude_b: receitaImpostosTransfSaude_b,
  outrosRecursosSaude_b: outrosRecursosSaude_b,
  destinadosAssistenciaSocial_b: destinadosAssistenciaSocial_b,
  destinadosRPPSPrevidenciario_b: destinadosRPPSPrevidenciario_b,
  destinadosRPPSFinanceiro_b: destinadosRPPSFinanceiro_b,
  destinadosRPPSAdministracao_b: destinadosRPPSAdministracao_b,
  operacoesCreditoExcetoSaude_b: operacoesCreditoExcetoSaude_b,
  alienacaoBensAtivos_b: alienacaoBensAtivos_b,
  recursosExtraorcamentarios_b: recursosExtraorcamentarios_b,
  outrosRecursosVinculados_b: outrosRecursosVinculados_b,
  recursosOrdinarios_b: recursosOrdinarios_b,
  receitaImpostosTransfEducacao_c: receitaImpostosTransfEducacao_c,
  transferenciaFundeb_c: transferenciaFundeb_c,
  outrosRecursosEducacao_c: outrosRecursosEducacao_c,
  receitaImpostosTransfSaude_c: receitaImpostosTransfSaude_c,
  outrosRecursosSaude_c: outrosRecursosSaude_c,
  destinadosAssistenciaSocial_c: destinadosAssistenciaSocial_c,
  destinadosRPPSPrevidenciario_c: destinadosRPPSPrevidenciario_c,
  destinadosRPPSFinanceiro_c: destinadosRPPSFinanceiro_c,
  destinadosRPPSAdministracao_c: destinadosRPPSAdministracao_c,
  operacoesCreditoExcetoSaude_c: operacoesCreditoExcetoSaude_c,
  alienacaoBensAtivos_c: alienacaoBensAtivos_c,
  recursosExtraorcamentarios_c: recursosExtraorcamentarios_c,
  outrosRecursosVinculados_c: outrosRecursosVinculados_c,
  recursosOrdinarios_c: recursosOrdinarios_c,
  receitaImpostosTransfEducacao_d: receitaImpostosTransfEducacao_d,
  transferenciaFundeb_d: transferenciaFundeb_d,
  outrosRecursosEducacao_d: outrosRecursosEducacao_d,
  receitaImpostosTransfSaude_d: receitaImpostosTransfSaude_d,
  outrosRecursosSaude_d: outrosRecursosSaude_d,
  destinadosAssistenciaSocial_d: destinadosAssistenciaSocial_d,
  destinadosRPPSPrevidenciario_d: destinadosRPPSPrevidenciario_d,
  destinadosRPPSFinanceiro_d: destinadosRPPSFinanceiro_d,
  destinadosRPPSAdministracao_d: destinadosRPPSAdministracao_d,
  operacoesCreditoExcetoSaude_d: operacoesCreditoExcetoSaude_d,
  alienacaoBensAtivos_d: alienacaoBensAtivos_d,
  recursosExtraorcamentarios_d: recursosExtraorcamentarios_d,
  outrosRecursosVinculados_d: outrosRecursosVinculados_d,
  recursosOrdinarios_d: recursosOrdinarios_d,
  receitaImpostosTransfEducacao_e: receitaImpostosTransfEducacao_e,
  transferenciaFundeb_e: transferenciaFundeb_e,
  outrosRecursosEducacao_e: outrosRecursosEducacao_e,
  receitaImpostosTransfSaude_e: receitaImpostosTransfSaude_e,
  outrosRecursosSaude_e: outrosRecursosSaude_e,
  destinadosAssistenciaSocial_e: destinadosAssistenciaSocial_e,
  destinadosRPPSPrevidenciario_e: destinadosRPPSPrevidenciario_e,
  destinadosRPPSFinanceiro_e: destinadosRPPSFinanceiro_e,
  destinadosRPPSAdministracao_e: destinadosRPPSAdministracao_e,
  operacoesCreditoExcetoSaude_e: operacoesCreditoExcetoSaude_e,
  alienacaoBensAtivos_e: alienacaoBensAtivos_e,
  recursosExtraorcamentarios_e: recursosExtraorcamentarios_e,
  outrosRecursosVinculados_e: outrosRecursosVinculados_e,
  recursosOrdinarios_e: recursosOrdinarios_e,
  receitaImpostosTransfEducacao_g: receitaImpostosTransfEducacao_g,
  transferenciaFundeb_g: transferenciaFundeb_g,
  outrosRecursosEducacao_g: outrosRecursosEducacao_g,
  receitaImpostosTransfSaude_g: receitaImpostosTransfSaude_g,
  outrosRecursosSaude_g: outrosRecursosSaude_g,
  destinadosAssistenciaSocial_g: destinadosAssistenciaSocial_g,
  destinadosRPPSPrevidenciario_g: destinadosRPPSPrevidenciario_g,
  destinadosRPPSFinanceiro_g: destinadosRPPSFinanceiro_g,
  destinadosRPPSAdministracao_g: destinadosRPPSAdministracao_g,
  operacoesCreditoExcetoSaude_g: operacoesCreditoExcetoSaude_g,
  alienacaoBensAtivos_g: alienacaoBensAtivos_g,
  recursosExtraorcamentarios_g: recursosExtraorcamentarios_g,
  outrosRecursosVinculados_g: outrosRecursosVinculados_g,
  recursosOrdinarios_g: recursosOrdinarios_g,
  receitaImpostosTransfEducacao_h: receitaImpostosTransfEducacao_h,
  transferenciaFundeb_h: transferenciaFundeb_h,
  outrosRecursosEducacao_h: outrosRecursosEducacao_h,
  receitaImpostosTransfSaude_h: receitaImpostosTransfSaude_h,
  outrosRecursosSaude_h: outrosRecursosSaude_h,
  destinadosAssistenciaSocial_h: destinadosAssistenciaSocial_h,
  destinadosRPPSPrevidenciario_h: destinadosRPPSPrevidenciario_h,
  destinadosRPPSFinanceiro_h: destinadosRPPSFinanceiro_h,
  destinadosRPPSAdministracao_h: destinadosRPPSAdministracao_h,
  operacoesCreditoExcetoSaude_h: operacoesCreditoExcetoSaude_h,
  alienacaoBensAtivos_h: alienacaoBensAtivos_h,
  recursosExtraorcamentarios_h: recursosExtraorcamentarios_h,
  outrosRecursosVinculados_h: outrosRecursosVinculados_h,
  recursosOrdinarios_h: recursosOrdinarios_h,
  receitaImpostosTransfEducacao_i: receitaImpostosTransfEducacao_i,
  transferenciaFundeb_i: transferenciaFundeb_i,
  outrosRecursosEducacao_i: outrosRecursosEducacao_i,
  receitaImpostosTransfSaude_i: receitaImpostosTransfSaude_i,
  outrosRecursosSaude_i: outrosRecursosSaude_i,
  destinadosAssistenciaSocial_i: destinadosAssistenciaSocial_i,
  destinadosRPPSPrevidenciario_i: destinadosRPPSPrevidenciario_i,
  destinadosRPPSFinanceiro_i: destinadosRPPSFinanceiro_i,
  destinadosRPPSAdministracao_i: destinadosRPPSAdministracao_i,
  operacoesCreditoExcetoSaude_i: operacoesCreditoExcetoSaude_i,
  alienacaoBensAtivos_i: alienacaoBensAtivos_i,
  recursosExtraorcamentarios_i: recursosExtraorcamentarios_i,
  outrosRecursosVinculados_i: outrosRecursosVinculados_i,
  recursosOrdinarios_i: recursosOrdinarios_i,
  totalRecursosVinculados_a: totalRecursosVinculados_a,
  totalRecursosVinculados_b: totalRecursosVinculados_b,
  totalRecursosVinculados_c: totalRecursosVinculados_c,
  totalRecursosVinculados_d: totalRecursosVinculados_d,
  totalRecursosVinculados_e: totalRecursosVinculados_e,
  totalRecursosVinculados_g: totalRecursosVinculados_g,
  totalRecursosVinculados_h: totalRecursosVinculados_h,
  totalRecursosVinculados_i: totalRecursosVinculados_i,
  totalGeral_a: totalGeral_a,
  totalGeral_b: totalGeral_b,
  totalGeral_c: totalGeral_c,
  totalGeral_d: totalGeral_d,
  totalGeral_e: totalGeral_e,
  totalGeral_f: totalGeral_f,
  totalGeral_g: totalGeral_g,
  totalGeral_h: totalGeral_h,
  totalGeral_i: totalGeral_i,
  //DADADOS do LEGISLATIVO
  leg_destinadosRPPS_a: leg_destinadosRPPS_a,
  leg_operacoesDeCredito_a: leg_operacoesDeCredito_a,
  leg_alienacaoBensAtivos_a: leg_alienacaoBensAtivos_a,
  leg_outrosRecursosVinculados_a: leg_outrosRecursosVinculados_a,
  leg_recursosOrdinarios_a: leg_recursosOrdinarios_a,
  leg_destinadosRPPS_b: leg_destinadosRPPS_b,
  leg_operacoesDeCredito_b: leg_operacoesDeCredito_b,
  leg_alienacaoBensAtivos_b: leg_alienacaoBensAtivos_b,
  leg_outrosRecursosVinculados_b: leg_outrosRecursosVinculados_b,
  leg_recursosOrdinarios_b: leg_recursosOrdinarios_b,
  leg_destinadosRPPS_c: leg_destinadosRPPS_c,
  leg_operacoesDeCredito_c: leg_operacoesDeCredito_c,
  leg_alienacaoBensAtivos_c: leg_alienacaoBensAtivos_c,
  leg_outrosRecursosVinculados_c: leg_outrosRecursosVinculados_c,
  leg_recursosOrdinarios_c: leg_recursosOrdinarios_c,
  leg_destinadosRPPS_d: leg_destinadosRPPS_d,
  leg_operacoesDeCredito_d: leg_operacoesDeCredito_d,
  leg_alienacaoBensAtivos_d: leg_alienacaoBensAtivos_d,
  leg_outrosRecursosVinculados_d: leg_outrosRecursosVinculados_d,
  leg_recursosOrdinarios_d: leg_recursosOrdinarios_d,
  leg_destinadosRPPS_e: leg_destinadosRPPS_e,
  leg_operacoesDeCredito_e: leg_operacoesDeCredito_e,
  leg_alienacaoBensAtivos_e: leg_alienacaoBensAtivos_e,
  leg_outrosRecursosVinculados_e: leg_outrosRecursosVinculados_e,
  leg_recursosOrdinarios_e: leg_recursosOrdinarios_e,
  leg_destinadosRPPS_f: leg_destinadosRPPS_f,
  leg_operacoesDeCredito_f: leg_operacoesDeCredito_f, 
  leg_alienacaoBensAtivos_f: leg_alienacaoBensAtivos_f,
  leg_outrosRecursosVinculados_f: leg_outrosRecursosVinculados_f,
  leg_recursosOrdinarios_f: leg_recursosOrdinarios_f,
  leg_destinadosRPPS_g: leg_destinadosRPPS_g,
  leg_operacoesDeCredito_g: leg_operacoesDeCredito_g,
  leg_alienacaoBensAtivos_g: leg_alienacaoBensAtivos_g,
  leg_outrosRecursosVinculados_g: leg_outrosRecursosVinculados_g,
  leg_recursosOrdinarios_g: leg_recursosOrdinarios_g,
  leg_destinadosRPPS_h: leg_destinadosRPPS_h,
  leg_operacoesDeCredito_h: leg_operacoesDeCredito_h,
  leg_alienacaoBensAtivos_h: leg_alienacaoBensAtivos_h,
  leg_outrosRecursosVinculados_h: leg_outrosRecursosVinculados_h,
  leg_recursosOrdinarios_h: leg_recursosOrdinarios_h,
  leg_totalRecursosVinculados_a: leg_totalRecursosVinculados_a,
  leg_totalRecursosVinculados_b: leg_totalRecursosVinculados_b,
  leg_totalRecursosVinculados_c: leg_totalRecursosVinculados_c,
  leg_totalRecursosVinculados_d: leg_totalRecursosVinculados_d,
  leg_totalRecursosVinculados_e: leg_totalRecursosVinculados_e,
  leg_totalRecursosVinculados_f: leg_totalRecursosVinculados_f,
  leg_totalRecursosVinculados_g: leg_totalRecursosVinculados_g,
  leg_totalRecursosVinculados_h: leg_totalRecursosVinculados_h,
  leg_totalGeral_a: leg_totalGeral_a,
  leg_totalGeral_b: leg_totalGeral_b,
  leg_totalGeral_c: leg_totalGeral_c,
  leg_totalGeral_d: leg_totalGeral_d,
  leg_totalGeral_e: leg_totalGeral_e,
  leg_totalGeral_f: leg_totalGeral_f,
  leg_totalGeral_g: leg_totalGeral_g,
  leg_totalGeral_h: leg_totalGeral_h,
  //DADOS do CONSORCIO 
  con_receitaImpostosTransfEducacao_a: con_receitaImpostosTransfEducacao_a,
  con_transferenciaFundeb_a: con_transferenciaFundeb_a,
  con_outrosRecursosEducacao_a: con_outrosRecursosEducacao_a,
  con_receitaImpostosTransfSaude_a: con_receitaImpostosTransfSaude_a,
  con_outrosRecursosSaude_a: con_outrosRecursosSaude_a,
  con_destinadosAssistenciaSocial_a: con_destinadosAssistenciaSocial_a,
  con_operacoesCreditoExcetoSaude_a: con_operacoesCreditoExcetoSaude_a,
  con_alienacaoBensAtivos_a: con_alienacaoBensAtivos_a,
  con_outrosRecursosVinculados_a: con_outrosRecursosVinculados_a,
  con_recursosOrdinarios_a: con_recursosOrdinarios_a,
  con_recursosPropriosConsorcio_a: con_recursosPropriosConsorcio_a,  
  con_receitaImpostosTransfEducacao_b: con_receitaImpostosTransfEducacao_b,
  con_transferenciaFundeb_b: con_transferenciaFundeb_b,
  con_outrosRecursosEducacao_b: con_outrosRecursosEducacao_b,
  con_receitaImpostosTransfSaude_b: con_receitaImpostosTransfSaude_b,
  con_outrosRecursosSaude_b: con_outrosRecursosSaude_b,
  con_destinadosAssistenciaSocial_b: con_destinadosAssistenciaSocial_b,
  con_operacoesCreditoExcetoSaude_b: con_operacoesCreditoExcetoSaude_b,
  con_alienacaoBensAtivos_b: con_alienacaoBensAtivos_b,
  con_outrosRecursosVinculados_b: con_outrosRecursosVinculados_b,
  con_recursosOrdinarios_b: con_recursosOrdinarios_b,
  con_recursosPropriosConsorcio_b: con_recursosPropriosConsorcio_b, 
  con_receitaImpostosTransfEducacao_c: con_receitaImpostosTransfEducacao_c,
  con_transferenciaFundeb_c: con_transferenciaFundeb_c,
  con_outrosRecursosEducacao_c: con_outrosRecursosEducacao_c,
  con_receitaImpostosTransfSaude_c: con_receitaImpostosTransfSaude_c,
  con_outrosRecursosSaude_c: con_outrosRecursosSaude_c,
  con_destinadosAssistenciaSocial_c: con_destinadosAssistenciaSocial_c,
  con_operacoesCreditoExcetoSaude_c: con_operacoesCreditoExcetoSaude_c,
  con_alienacaoBensAtivos_c: con_alienacaoBensAtivos_c,
  con_outrosRecursosVinculados_c: con_outrosRecursosVinculados_c,
  con_recursosOrdinarios_c: con_recursosOrdinarios_c,
  con_recursosPropriosConsorcio_c: con_recursosPropriosConsorcio_c, 
  con_receitaImpostosTransfEducacao_d: con_receitaImpostosTransfEducacao_d,
  con_transferenciaFundeb_d: con_transferenciaFundeb_d,
  con_outrosRecursosEducacao_d: con_outrosRecursosEducacao_d,
  con_receitaImpostosTransfSaude_d: con_receitaImpostosTransfSaude_d,
  con_outrosRecursosSaude_d: con_outrosRecursosSaude_d,
  con_destinadosAssistenciaSocial_d: con_destinadosAssistenciaSocial_d,
  con_operacoesCreditoExcetoSaude_d: con_operacoesCreditoExcetoSaude_d,
  con_alienacaoBensAtivos_d: con_alienacaoBensAtivos_d,
  con_outrosRecursosVinculados_d: con_outrosRecursosVinculados_d,
  con_recursosOrdinarios_d: con_recursosOrdinarios_d,
  con_recursosPropriosConsorcio_d: con_recursosPropriosConsorcio_d, 
  con_receitaImpostosTransfEducacao_e: con_receitaImpostosTransfEducacao_e,
  con_transferenciaFundeb_e: con_transferenciaFundeb_e,
  con_outrosRecursosEducacao_e: con_outrosRecursosEducacao_e,
  con_receitaImpostosTransfSaude_e: con_receitaImpostosTransfSaude_e,
  con_outrosRecursosSaude_e: con_outrosRecursosSaude_e,
  con_destinadosAssistenciaSocial_e: con_destinadosAssistenciaSocial_e,
  con_operacoesCreditoExcetoSaude_e: con_operacoesCreditoExcetoSaude_e,
  con_alienacaoBensAtivos_e: con_alienacaoBensAtivos_e,
  con_outrosRecursosVinculados_e: con_outrosRecursosVinculados_e,
  con_recursosOrdinarios_e: con_recursosOrdinarios_e,
  con_recursosPropriosConsorcio_e: con_recursosPropriosConsorcio_e, 
  con_receitaImpostosTransfEducacao_f: con_receitaImpostosTransfEducacao_f,
  con_transferenciaFundeb_f: con_transferenciaFundeb_f,
  con_outrosRecursosEducacao_f: con_outrosRecursosEducacao_f,
  con_receitaImpostosTransfSaude_f: con_receitaImpostosTransfSaude_f,
  con_outrosRecursosSaude_f: con_outrosRecursosSaude_f,
  con_destinadosAssistenciaSocial_f: con_destinadosAssistenciaSocial_f,
  con_operacoesCreditoExcetoSaude_f: con_operacoesCreditoExcetoSaude_f,
  con_alienacaoBensAtivos_f: con_alienacaoBensAtivos_f,
  con_outrosRecursosVinculados_f: con_outrosRecursosVinculados_f,
  con_recursosOrdinarios_f: con_recursosOrdinarios_f,
  con_recursosPropriosConsorcio_f: con_recursosPropriosConsorcio_f,
  con_receitaImpostosTransfEducacao_g: con_receitaImpostosTransfEducacao_g,
  con_transferenciaFundeb_g: con_transferenciaFundeb_g,
  con_outrosRecursosEducacao_g: con_outrosRecursosEducacao_g,
  con_receitaImpostosTransfSaude_g: con_receitaImpostosTransfSaude_g,
  con_outrosRecursosSaude_g: con_outrosRecursosSaude_g,
  con_destinadosAssistenciaSocial_g: con_destinadosAssistenciaSocial_g,
  con_operacoesCreditoExcetoSaude_g: con_operacoesCreditoExcetoSaude_g,
  con_alienacaoBensAtivos_g: con_alienacaoBensAtivos_g,
  con_outrosRecursosVinculados_g: con_outrosRecursosVinculados_g,
  con_recursosOrdinarios_g: con_recursosOrdinarios_g,
  con_recursosPropriosConsorcio_g: con_recursosPropriosConsorcio_g, 
  con_receitaImpostosTransfEducacao_h: con_receitaImpostosTransfEducacao_h,
  con_transferenciaFundeb_h: con_transferenciaFundeb_h,
  con_outrosRecursosEducacao_h: con_outrosRecursosEducacao_h,
  con_receitaImpostosTransfSaude_h: con_receitaImpostosTransfSaude_h,
  con_outrosRecursosSaude_h: con_outrosRecursosSaude_h,
  con_destinadosAssistenciaSocial_h: con_destinadosAssistenciaSocial_h,
  con_operacoesCreditoExcetoSaude_h: con_operacoesCreditoExcetoSaude_h,
  con_alienacaoBensAtivos_h: con_alienacaoBensAtivos_h,
  con_outrosRecursosVinculados_h: con_outrosRecursosVinculados_h,
  con_recursosOrdinarios_h: con_recursosOrdinarios_h,
  con_recursosPropriosConsorcio_h: con_recursosPropriosConsorcio_h,
  con_totalRecursosVinculados_a: con_totalRecursosVinculados_a,
  con_totalRecursosVinculados_b: con_totalRecursosVinculados_b,
  con_totalRecursosVinculados_c: con_totalRecursosVinculados_c,
  con_totalRecursosVinculados_d: con_totalRecursosVinculados_d,
  con_totalRecursosVinculados_e: con_totalRecursosVinculados_e,
  con_totalRecursosVinculados_f: con_totalRecursosVinculados_f,
  con_totalRecursosVinculados_g: con_totalRecursosVinculados_g,
  con_totalRecursosVinculados_h: con_totalRecursosVinculados_h,
  con_totalGeral_a: con_totalGeral_a,
  con_totalGeral_b: con_totalGeral_b,
  con_totalGeral_c: con_totalGeral_c,
  con_totalGeral_d: con_totalGeral_d,
  con_totalGeral_e: con_totalGeral_e,
  con_totalGeral_f: con_totalGeral_f,
  con_totalGeral_g: con_totalGeral_g,
  con_totalGeral_h: con_totalGeral_h,
  ehLegislativo: ehLegislativo,
  ehExecutivo: ehExecutivo,
  ehConsorcio: ehConsorcio,
  dataAtual: dataAtual,
  listaAssinaturas : listaAssinaturas
]);

retornar fonte;