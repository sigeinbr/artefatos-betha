// Criando o Esquema da Fonte Dinamica
camposDinamicos = [ 
  linha_2_coluna_a: Esquema.numero,
  linha_3_coluna_a: Esquema.numero,
  linha_4_coluna_a: Esquema.numero,
  linha_5_coluna_a: Esquema.numero,
  linha_6_coluna_a: Esquema.numero,
  linha_7_coluna_a: Esquema.numero,
  linha_8_coluna_a: Esquema.numero,
  linha_9_coluna_a: Esquema.numero,
  linha_10_coluna_a: Esquema.numero,
  linha_11_coluna_a: Esquema.numero,
  linha_12_coluna_a: Esquema.numero,
  linha_13_coluna_a: Esquema.numero,
  linha_15_coluna_a: Esquema.numero,
  linha_2_coluna_b: Esquema.numero,
  linha_3_coluna_b: Esquema.numero,
  linha_4_coluna_b: Esquema.numero,
  linha_5_coluna_b: Esquema.numero,
  linha_6_coluna_b: Esquema.numero,
  linha_7_coluna_b: Esquema.numero,
  linha_8_coluna_b: Esquema.numero,
  linha_9_coluna_b: Esquema.numero,
  linha_10_coluna_b: Esquema.numero,
  linha_11_coluna_b: Esquema.numero,
  linha_12_coluna_b: Esquema.numero,
  linha_13_coluna_b: Esquema.numero,
  linha_15_coluna_b: Esquema.numero,
  linha_2_coluna_c: Esquema.numero,
  linha_3_coluna_c: Esquema.numero,
  linha_4_coluna_c: Esquema.numero,
  linha_5_coluna_c: Esquema.numero,
  linha_6_coluna_c: Esquema.numero,
  linha_7_coluna_c: Esquema.numero,
  linha_8_coluna_c: Esquema.numero,
  linha_9_coluna_c: Esquema.numero,
  linha_10_coluna_c: Esquema.numero,
  linha_11_coluna_c: Esquema.numero,
  linha_12_coluna_c: Esquema.numero,
  linha_13_coluna_c: Esquema.numero,
  linha_15_coluna_c: Esquema.numero,
  linha_2_coluna_d: Esquema.numero,
  linha_3_coluna_d: Esquema.numero,
  linha_4_coluna_d: Esquema.numero,
  linha_5_coluna_d: Esquema.numero,
  linha_6_coluna_d: Esquema.numero,
  linha_7_coluna_d: Esquema.numero,
  linha_8_coluna_d: Esquema.numero,
  linha_9_coluna_d: Esquema.numero,
  linha_10_coluna_d: Esquema.numero,
  linha_11_coluna_d: Esquema.numero,
  linha_12_coluna_d: Esquema.numero,
  linha_13_coluna_d: Esquema.numero,
  linha_15_coluna_d: Esquema.numero,
  linha_2_coluna_e: Esquema.numero,
  linha_3_coluna_e: Esquema.numero,
  linha_4_coluna_e: Esquema.numero,
  linha_5_coluna_e: Esquema.numero,
  linha_6_coluna_e: Esquema.numero,
  linha_7_coluna_e: Esquema.numero,
  linha_8_coluna_e: Esquema.numero,
  linha_9_coluna_e: Esquema.numero,
  linha_10_coluna_e: Esquema.numero,
  linha_11_coluna_e: Esquema.numero,
  linha_12_coluna_e: Esquema.numero,
  linha_13_coluna_e: Esquema.numero,
  linha_15_coluna_e: Esquema.numero,
  linha_2_coluna_g: Esquema.numero,
  linha_3_coluna_g: Esquema.numero,
  linha_4_coluna_g: Esquema.numero,
  linha_5_coluna_g: Esquema.numero,
  linha_6_coluna_g: Esquema.numero,
  linha_7_coluna_g: Esquema.numero,
  linha_8_coluna_g: Esquema.numero,
  linha_9_coluna_g: Esquema.numero,
  linha_10_coluna_g: Esquema.numero,
  linha_11_coluna_g: Esquema.numero,
  linha_12_coluna_g: Esquema.numero,
  linha_13_coluna_g: Esquema.numero,
  linha_15_coluna_g: Esquema.numero,
  linha_2_coluna_h: Esquema.numero,
  linha_3_coluna_h: Esquema.numero,
  linha_4_coluna_h: Esquema.numero,
  linha_5_coluna_h: Esquema.numero,
  linha_6_coluna_h: Esquema.numero,
  linha_7_coluna_h: Esquema.numero,
  linha_8_coluna_h: Esquema.numero,
  linha_9_coluna_h: Esquema.numero,
  linha_10_coluna_h: Esquema.numero,
  linha_11_coluna_h: Esquema.numero,
  linha_12_coluna_h: Esquema.numero,
  linha_13_coluna_h: Esquema.numero,
  linha_15_coluna_h: Esquema.numero,
  linha_1_coluna_a: Esquema.numero,
  linha_1_coluna_b: Esquema.numero,
  linha_1_coluna_c: Esquema.numero,
  linha_1_coluna_d: Esquema.numero,
  linha_1_coluna_e: Esquema.numero,
  linha_1_coluna_g: Esquema.numero,
  linha_1_coluna_h: Esquema.numero,
  totalGeral_a: Esquema.numero,
  totalGeral_b: Esquema.numero,
  totalGeral_c: Esquema.numero,
  totalGeral_d: Esquema.numero,
  totalGeral_e: Esquema.numero,
  totalGeral_f: Esquema.numero,
  totalGeral_g: Esquema.numero,
  totalGeral_h: Esquema.numero,
  totalGeral_i: Esquema.numero,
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

dataAtual = Datas.hoje();
dataAtual = dataAtual.formatar('dd/MM/yyyy');

imprimir "ANTES === Entidades: $entidadesLista | Poder: $poder | Emissão: $emissao | Periodo: $periodo"

listaEntidade = [];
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


percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  
  if(poder == "EXECUTIVO" && e.natureza.id != 1066){
    listaEntidade << e.id
  } 
  if(poder == "LEGISLATIVO" && e.natureza.id == 1066 ){
    listaEntidade << e.id
  } 
  if(poder == "CONSOLIDADO"){
    listaEntidade << e.id
  }
  if(poder == "INDIVIDUAL"){
    listaEntidade << e.id
  }
}

//Identifica Mes
mes = "";

switch(emissao) { 
  case {emissao == "M"} : mes = periodo; break;
  case {emissao == "B"} : mes = periodo*2; break;
  case {emissao == "T"} : mes = periodo*3; break;
  case {emissao == "Q"} : mes = periodo*4; break;
  case {emissao == "S"} : mes = periodo*6; break;
  default: mes = 12;
}

if(mes > 12){
  mes = 12
}

/*ASSINATURAS*/
  
  listaAssinaturas = [];
  criteriosAssinantes = "";
  
if(assinatura == nulo || assinatura == ""){
    criteriosAssinantes = "grupoConfiguracaoAssinatura.id = 0";
  }else{
    criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $assinatura";
  }
  
  camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento)";
  ordenacaoAssinantes = "assinante.ordem asc";
  
  assinantes = Dados.contabilidade.v1.assinatura.busca(criterio: criteriosAssinantes,campos: camposAssinantes,ordenacao: ordenacaoAssinantes);
  
  percorrer(assinantes) { a ->
    listaAssinaturas << [
      nome: a.assinante.nome,
      cpf: a.assinante.cpfFormatado,
      funcao: a.assinante.funcao,
      complemento: a.assinante.complemento
    ];
  }
    
/* FIM ASSINATURAS */

imprimir "DEPOIS === Entidades: $listaEntidade | Poder: $poder | Emissão: $emissao | Mes: $mes"

//IMPORTAÇÃO DE COMPONENTE componente_rgf_anexo5
componente = Scripts.componente_rgf_anexo5.importar();
dadosComponente = componente.listaDadosRelatorio(exercicio,mes,poder,listaEntidade);

percorrer(dadosComponente){ dadosComponente ->
  
  linha_2_coluna_a =  Numeros.arredonda(dadosComponente.linha_2_coluna_a,2);
  linha_3_coluna_a =  Numeros.arredonda(dadosComponente.linha_3_coluna_a,2);
  linha_4_coluna_a =  Numeros.arredonda(dadosComponente.linha_4_coluna_a,2);
  linha_5_coluna_a =  Numeros.arredonda(dadosComponente.linha_5_coluna_a,2);
  linha_6_coluna_a =  Numeros.arredonda(dadosComponente.linha_6_coluna_a,2);
  linha_7_coluna_a =  Numeros.arredonda(dadosComponente.linha_7_coluna_a,2);
  linha_8_coluna_a =  Numeros.arredonda(dadosComponente.linha_8_coluna_a,2);
  linha_9_coluna_a =  Numeros.arredonda(dadosComponente.linha_9_coluna_a,2);
  linha_10_coluna_a =  Numeros.arredonda(dadosComponente.linha_10_coluna_a,2);
  linha_11_coluna_a =  Numeros.arredonda(dadosComponente.linha_11_coluna_a,2);
  linha_12_coluna_a =  Numeros.arredonda(dadosComponente.linha_12_coluna_a,2);
  linha_13_coluna_a =  Numeros.arredonda(dadosComponente.linha_13_coluna_a,2);
  linha_15_coluna_a =  Numeros.arredonda(dadosComponente.linha_15_coluna_a,2);
  linha_2_coluna_b =  Numeros.arredonda(dadosComponente.linha_2_coluna_b,2);
  linha_3_coluna_b =  Numeros.arredonda(dadosComponente.linha_3_coluna_b,2);
  linha_4_coluna_b =  Numeros.arredonda(dadosComponente.linha_4_coluna_b,2);
  linha_5_coluna_b =  Numeros.arredonda(dadosComponente.linha_5_coluna_b,2);
  linha_6_coluna_b =  Numeros.arredonda(dadosComponente.linha_6_coluna_b,2);
  linha_7_coluna_b =  Numeros.arredonda(dadosComponente.linha_7_coluna_b,2);
  linha_8_coluna_b =  Numeros.arredonda(dadosComponente.linha_8_coluna_b,2);
  linha_9_coluna_b =  Numeros.arredonda(dadosComponente.linha_9_coluna_b,2);
  linha_10_coluna_b =  Numeros.arredonda(dadosComponente.linha_10_coluna_b,2);
  linha_11_coluna_b =  Numeros.arredonda(dadosComponente.linha_11_coluna_b,2);
  linha_12_coluna_b =  Numeros.arredonda(dadosComponente.linha_12_coluna_b,2);
  linha_13_coluna_b =  Numeros.arredonda(dadosComponente.linha_13_coluna_b,2);
  linha_15_coluna_b =  Numeros.arredonda(dadosComponente.linha_15_coluna_b,2);
  linha_2_coluna_c =  Numeros.arredonda(dadosComponente.linha_2_coluna_c,2);
  linha_3_coluna_c =  Numeros.arredonda(dadosComponente.linha_3_coluna_c,2);
  linha_4_coluna_c =  Numeros.arredonda(dadosComponente.linha_4_coluna_c,2);
  linha_5_coluna_c =  Numeros.arredonda(dadosComponente.linha_5_coluna_c,2);
  linha_6_coluna_c =  Numeros.arredonda(dadosComponente.linha_6_coluna_c,2);
  linha_7_coluna_c =  Numeros.arredonda(dadosComponente.linha_7_coluna_c,2);
  linha_8_coluna_c =  Numeros.arredonda(dadosComponente.linha_8_coluna_c,2);
  linha_9_coluna_c =  Numeros.arredonda(dadosComponente.linha_9_coluna_c,2);
  linha_10_coluna_c =  Numeros.arredonda(dadosComponente.linha_10_coluna_c,2);
  linha_11_coluna_c =  Numeros.arredonda(dadosComponente.linha_11_coluna_c,2);
  linha_12_coluna_c =  Numeros.arredonda(dadosComponente.linha_12_coluna_c,2);
  linha_13_coluna_c =  Numeros.arredonda(dadosComponente.linha_13_coluna_c,2);
  linha_15_coluna_c =  Numeros.arredonda(dadosComponente.linha_15_coluna_c,2);
  linha_2_coluna_d =  Numeros.arredonda(dadosComponente.linha_2_coluna_d,2);
  linha_3_coluna_d =  Numeros.arredonda(dadosComponente.linha_3_coluna_d,2);
  linha_4_coluna_d =  Numeros.arredonda(dadosComponente.linha_4_coluna_d,2);
  linha_5_coluna_d =  Numeros.arredonda(dadosComponente.linha_5_coluna_d,2);
  linha_6_coluna_d =  Numeros.arredonda(dadosComponente.linha_6_coluna_d,2);
  linha_7_coluna_d =  Numeros.arredonda(dadosComponente.linha_7_coluna_d,2);
  linha_8_coluna_d =  Numeros.arredonda(dadosComponente.linha_8_coluna_d,2);
  linha_9_coluna_d =  Numeros.arredonda(dadosComponente.linha_9_coluna_d,2);
  linha_10_coluna_d =  Numeros.arredonda(dadosComponente.linha_10_coluna_d,2);
  linha_11_coluna_d =  Numeros.arredonda(dadosComponente.linha_11_coluna_d,2);
  linha_12_coluna_d =  Numeros.arredonda(dadosComponente.linha_12_coluna_d,2);
  linha_13_coluna_d =  Numeros.arredonda(dadosComponente.linha_13_coluna_d,2);
  linha_15_coluna_d =  Numeros.arredonda(dadosComponente.linha_15_coluna_d,2);
  linha_2_coluna_e =  Numeros.arredonda(dadosComponente.linha_2_coluna_e,2);
  linha_3_coluna_e =  Numeros.arredonda(dadosComponente.linha_3_coluna_e,2);
  linha_4_coluna_e =  Numeros.arredonda(dadosComponente.linha_4_coluna_e,2);
  linha_5_coluna_e =  Numeros.arredonda(dadosComponente.linha_5_coluna_e,2);
  linha_6_coluna_e =  Numeros.arredonda(dadosComponente.linha_6_coluna_e,2);
  linha_7_coluna_e =  Numeros.arredonda(dadosComponente.linha_7_coluna_e,2);
  linha_8_coluna_e =  Numeros.arredonda(dadosComponente.linha_8_coluna_e,2);
  linha_9_coluna_e =  Numeros.arredonda(dadosComponente.linha_9_coluna_e,2);
  linha_10_coluna_e =  Numeros.arredonda(dadosComponente.linha_10_coluna_e,2);
  linha_11_coluna_e =  Numeros.arredonda(dadosComponente.linha_11_coluna_e,2);
  linha_12_coluna_e =  Numeros.arredonda(dadosComponente.linha_12_coluna_e,2);
  linha_13_coluna_e =  Numeros.arredonda(dadosComponente.linha_13_coluna_e,2);
  linha_15_coluna_e =  Numeros.arredonda(dadosComponente.linha_15_coluna_e,2);
  linha_2_coluna_g =  Numeros.arredonda(dadosComponente.linha_2_coluna_g,2);
  linha_3_coluna_g =  Numeros.arredonda(dadosComponente.linha_3_coluna_g,2);
  linha_4_coluna_g =  Numeros.arredonda(dadosComponente.linha_4_coluna_g,2);
  linha_5_coluna_g =  Numeros.arredonda(dadosComponente.linha_5_coluna_g,2);
  linha_6_coluna_g =  Numeros.arredonda(dadosComponente.linha_6_coluna_g,2);
  linha_7_coluna_g =  Numeros.arredonda(dadosComponente.linha_7_coluna_g,2);
  linha_8_coluna_g =  Numeros.arredonda(dadosComponente.linha_8_coluna_g,2);
  linha_9_coluna_g =  Numeros.arredonda(dadosComponente.linha_9_coluna_g,2);
  linha_10_coluna_g =  Numeros.arredonda(dadosComponente.linha_10_coluna_g,2);
  linha_11_coluna_g =  Numeros.arredonda(dadosComponente.linha_11_coluna_g,2);
  linha_12_coluna_g =  Numeros.arredonda(dadosComponente.linha_12_coluna_g,2);
  linha_13_coluna_g =  Numeros.arredonda(dadosComponente.linha_13_coluna_g,2);
  linha_15_coluna_g =  Numeros.arredonda(dadosComponente.linha_15_coluna_g,2);
  linha_2_coluna_h =  Numeros.arredonda(dadosComponente.linha_2_coluna_h,2);
  linha_3_coluna_h =  Numeros.arredonda(dadosComponente.linha_3_coluna_h,2);
  linha_4_coluna_h =  Numeros.arredonda(dadosComponente.linha_4_coluna_h,2);
  linha_5_coluna_h =  Numeros.arredonda(dadosComponente.linha_5_coluna_h,2);
  linha_6_coluna_h =  Numeros.arredonda(dadosComponente.linha_6_coluna_h,2);
  linha_7_coluna_h =  Numeros.arredonda(dadosComponente.linha_7_coluna_h,2);
  linha_8_coluna_h =  Numeros.arredonda(dadosComponente.linha_8_coluna_h,2);
  linha_9_coluna_h =  Numeros.arredonda(dadosComponente.linha_9_coluna_h,2);
  linha_10_coluna_h =  Numeros.arredonda(dadosComponente.linha_10_coluna_h,2);
  linha_11_coluna_h =  Numeros.arredonda(dadosComponente.linha_11_coluna_h,2);
  linha_12_coluna_h =  Numeros.arredonda(dadosComponente.linha_12_coluna_h,2);
  linha_13_coluna_h =  Numeros.arredonda(dadosComponente.linha_13_coluna_h,2);
  linha_15_coluna_h =  Numeros.arredonda(dadosComponente.linha_15_coluna_h,2);
  linha_1_coluna_a = Numeros.arredonda(dadosComponente.linha_1_coluna_a,2);
  linha_1_coluna_b = Numeros.arredonda(dadosComponente.linha_1_coluna_b,2);
  linha_1_coluna_c = Numeros.arredonda(dadosComponente.linha_1_coluna_c,2);
  linha_1_coluna_d = Numeros.arredonda(dadosComponente.linha_1_coluna_d,2);
  linha_1_coluna_e = Numeros.arredonda(dadosComponente.linha_1_coluna_e,2);
  linha_1_coluna_g = Numeros.arredonda(dadosComponente.linha_1_coluna_g,2);
  linha_1_coluna_h = Numeros.arredonda(dadosComponente.linha_1_coluna_h,2);
  totalGeral_a =  Numeros.arredonda(dadosComponente.totalGeral_a,2);
  totalGeral_b =  Numeros.arredonda(dadosComponente.totalGeral_b,2);
  totalGeral_c =  Numeros.arredonda(dadosComponente.totalGeral_c,2);
  totalGeral_d =  Numeros.arredonda(dadosComponente.totalGeral_d,2);
  totalGeral_e =  Numeros.arredonda(dadosComponente.totalGeral_e,2);
  totalGeral_f =  Numeros.arredonda(dadosComponente.totalGeral_f,2);
  totalGeral_g =  Numeros.arredonda(dadosComponente.totalGeral_g,2);
  totalGeral_h =  Numeros.arredonda(dadosComponente.totalGeral_h,2);
  totalGeral_i =  Numeros.arredonda(dadosComponente.totalGeral_i,2);
}


fonte.inserirLinha([
  linha_2_coluna_a: linha_2_coluna_a,
  linha_3_coluna_a: linha_3_coluna_a,
  linha_4_coluna_a: linha_4_coluna_a,
  linha_5_coluna_a: linha_5_coluna_a,
  linha_6_coluna_a: linha_6_coluna_a,
  linha_7_coluna_a: linha_7_coluna_a,
  linha_8_coluna_a: linha_8_coluna_a,
  linha_9_coluna_a: linha_9_coluna_a,
  linha_10_coluna_a: linha_10_coluna_a,
  linha_11_coluna_a: linha_11_coluna_a,
  linha_12_coluna_a: linha_12_coluna_a,
  linha_13_coluna_a: linha_13_coluna_a,
  linha_15_coluna_a: linha_15_coluna_a,
  linha_2_coluna_b: linha_2_coluna_b,
  linha_3_coluna_b: linha_3_coluna_b,
  linha_4_coluna_b: linha_4_coluna_b,
  linha_5_coluna_b: linha_5_coluna_b,
  linha_6_coluna_b: linha_6_coluna_b,
  linha_7_coluna_b: linha_7_coluna_b,
  linha_8_coluna_b: linha_8_coluna_b,
  linha_9_coluna_b: linha_9_coluna_b,
  linha_10_coluna_b: linha_10_coluna_b,
  linha_11_coluna_b: linha_11_coluna_b,
  linha_12_coluna_b: linha_12_coluna_b,
  linha_13_coluna_b: linha_13_coluna_b,
  linha_15_coluna_b: linha_15_coluna_b,
  linha_2_coluna_c: linha_2_coluna_c,
  linha_3_coluna_c: linha_3_coluna_c,
  linha_4_coluna_c: linha_4_coluna_c,
  linha_5_coluna_c: linha_5_coluna_c,
  linha_6_coluna_c: linha_6_coluna_c,
  linha_7_coluna_c: linha_7_coluna_c,
  linha_8_coluna_c: linha_8_coluna_c,
  linha_9_coluna_c: linha_9_coluna_c,
  linha_10_coluna_c: linha_10_coluna_c,
  linha_11_coluna_c: linha_11_coluna_c,
  linha_12_coluna_c: linha_12_coluna_c,
  linha_13_coluna_c: linha_13_coluna_c,
  linha_15_coluna_c: linha_15_coluna_c,
  linha_2_coluna_d: linha_2_coluna_d,
  linha_3_coluna_d: linha_3_coluna_d,
  linha_4_coluna_d: linha_4_coluna_d,
  linha_5_coluna_d: linha_5_coluna_d,
  linha_6_coluna_d: linha_6_coluna_d,
  linha_7_coluna_d: linha_7_coluna_d,
  linha_8_coluna_d: linha_8_coluna_d,
  linha_9_coluna_d: linha_9_coluna_d,
  linha_10_coluna_d: linha_10_coluna_d,
  linha_11_coluna_d: linha_11_coluna_d,
  linha_12_coluna_d: linha_12_coluna_d,
  linha_13_coluna_d: linha_13_coluna_d,
  linha_15_coluna_d: linha_15_coluna_d,
  linha_2_coluna_e: linha_2_coluna_e,
  linha_3_coluna_e: linha_3_coluna_e,
  linha_4_coluna_e: linha_4_coluna_e,
  linha_5_coluna_e: linha_5_coluna_e,
  linha_6_coluna_e: linha_6_coluna_e,
  linha_7_coluna_e: linha_7_coluna_e,
  linha_8_coluna_e: linha_8_coluna_e,
  linha_9_coluna_e: linha_9_coluna_e,
  linha_10_coluna_e: linha_10_coluna_e,
  linha_11_coluna_e: linha_11_coluna_e,
  linha_12_coluna_e: linha_12_coluna_e,
  linha_13_coluna_e: linha_13_coluna_e,
  linha_15_coluna_e: linha_15_coluna_e,
  linha_2_coluna_g: linha_2_coluna_g,
  linha_3_coluna_g: linha_3_coluna_g,
  linha_4_coluna_g: linha_4_coluna_g,
  linha_5_coluna_g: linha_5_coluna_g,
  linha_6_coluna_g: linha_6_coluna_g,
  linha_7_coluna_g: linha_7_coluna_g,
  linha_8_coluna_g: linha_8_coluna_g,
  linha_9_coluna_g: linha_9_coluna_g,
  linha_10_coluna_g: linha_10_coluna_g,
  linha_11_coluna_g: linha_11_coluna_g,
  linha_12_coluna_g: linha_12_coluna_g,
  linha_13_coluna_g: linha_13_coluna_g,
  linha_15_coluna_g: linha_15_coluna_g,
  linha_2_coluna_h: linha_2_coluna_h,
  linha_3_coluna_h: linha_3_coluna_h,
  linha_4_coluna_h: linha_4_coluna_h,
  linha_5_coluna_h: linha_5_coluna_h,
  linha_6_coluna_h: linha_6_coluna_h,
  linha_7_coluna_h: linha_7_coluna_h,
  linha_8_coluna_h: linha_8_coluna_h,
  linha_9_coluna_h: linha_9_coluna_h,
  linha_10_coluna_h: linha_10_coluna_h,
  linha_11_coluna_h: linha_11_coluna_h,
  linha_12_coluna_h: linha_12_coluna_h,
  linha_13_coluna_h: linha_13_coluna_h,
  linha_15_coluna_h: linha_15_coluna_h,
  linha_1_coluna_a: linha_1_coluna_a,
  linha_1_coluna_b: linha_1_coluna_b,
  linha_1_coluna_c: linha_1_coluna_c,
  linha_1_coluna_d: linha_1_coluna_d,
  linha_1_coluna_e: linha_1_coluna_e,
  linha_1_coluna_g: linha_1_coluna_g,
  linha_1_coluna_h: linha_1_coluna_h,
  totalGeral_a: totalGeral_a,
  totalGeral_b: totalGeral_b,
  totalGeral_c: totalGeral_c,
  totalGeral_d: totalGeral_d,
  totalGeral_e: totalGeral_e,
  totalGeral_f: totalGeral_f,
  totalGeral_g: totalGeral_g,
  totalGeral_h: totalGeral_h,
  totalGeral_i: totalGeral_i,
  dataAtual: dataAtual,
  listaAssinaturas : listaAssinaturas
]);

retornar fonte;