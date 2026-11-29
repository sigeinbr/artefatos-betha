// importando um componente
utilitarios = importar "utilitarios_contabil_cloud";

/*Parametros do Relatório*/
exercicio = parametros.exercicio.valor;
emissao = parametros.emissao?.selecionado?.valor?:nulo;
periodo = parametros.periodo.valor;
poder = parametros.poder?.selecionado?.valor?:nulo;
entidadesLista = parametros.entidade?.valor?:nulo;
valorRCLManual = parametros.valorRCLManual.valor;

valorEmendasIndividuais = parametros.valorEmendasIndividuais.valor;
valorEmendasBancada = parametros.valorEmendasBancada.valor;

transfConsorcio = parametros.transfConsorcio.selecionado.valor;
assinatura = parametros.assinatura?.valor?:nulo;
exercicioAnt = (exercicio-1);

ordemAcertividadeAssinatura = [:]; //* nova variavel que vai guardar as possíveis assinaturas validas para emissão no ambiente do sistema
p_assinatura_fonte = null; 

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

//vai repassar "0" quando no relatório não for selecionado nenhuma assinatura
if(assinatura == nulo || assinatura == ""){
  assinatura = "0";
}

mes = "";
gera = "";
mesAux = "";

if(emissao == "Q"){
  if(periodo == 1){
    periodo2 = 1;
    mes = "4";
    mesAux = 4;
    gera = "Q1";
  }else{
    if(periodo == 2){
      periodo2 = 2;
      mes = "8";
      mesAux = 8;
      gera = "Q2";
    }else{
      periodo2 = 3;
      mes = "12";  
      mesAux = 12;
      gera = "Q3";
    }  
  }
}

if(emissao == "S"){
  if(periodo == 1){
    periodo2 = 1;
    mes = "6";
    mesAux = 6;
    gera = "S1";
  }else{
    periodo2 = 2;
    mes = "12";
    mesAux = 12;
    gera = "S2";
  }  
}

listaEntidade = [];
listaEntidadeExec = [];
listaEntidadeLeg = [];
listaEntidadesConsolidado = [];

dataAtual = Datas.hoje();
dataAtual = dataAtual.formatar('dd/MM/yyyy');

// pré defininndo as entidades conforme os parâmetros
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "natureza.id,id,municipio.uf"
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

percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidadesConsolidado << e.id
  uf = e.municipio.uf
  
  if(poder in ["EXECUTIVO","E-STN"] && e.natureza.id != 1066){
    listaEntidade << e.id
    listaEntidadeExec << e.id
    ehLegislativo = false;
    ehExecutivo = true;
  } 
  if(poder in ["LEGISLATIVO","L-STN"] && e.natureza.id == 1066 ){
    listaEntidade << e.id
    listaEntidadeLeg << e.id
    ehLegislativo = true;
    ehExecutivo = false;
  } 
  if(poder in ["CONSOLIDADO","C-STN"]){
     if(e.natureza.id != 1066){
        listaEntidade << e.id
       	listaEntidadeExec << e.id
        ehExecutivo = true;
    }    
    if(e.natureza.id == 1066){
      listaEntidade << e.id
      listaEntidadeLeg << e.id
      ehLegislativo = true;
    }
  }
  if(poder == "INDIVIDUAL"){
    if(e.natureza.id != 1066){
        listaEntidade << e.id
      	listaEntidadeExec << e.id
        ehExecutivo = true;
    }    
    if(e.natureza.id == 1066){
      listaEntidade << e.id
      listaEntidadeLeg << e.id
      ehLegislativo = true;
    }
  }
}

//imprimir "listaEntidadeExec: $listaEntidadeExec"
//imprimir "listaEntidadeLeg: $listaEntidadeLeg"

entidadesDivida = []
percorrer(fonteEntidades.busca(campos:camposEntidades, criterio: criterioEntidades)){ e -> entidadesDivida << e.id }


//Utilizado nos parametros do Anexo 4
listaSimples = "";
listaSimples = Caracteres.esquerda(""+listaEntidade,500)
listaSimples = Caracteres.substituir(listaSimples,"]", "");
listaSimples = Caracteres.substituir(listaSimples,"[", "");

/*IMPORTA DADOS DO ANEXO 1 - DESPESAS COM PESSOAL / RCL*/
componenteAnexo1 = importar "componente_rgf_anexo1_2024";

DadoscomponenteAnexo1 = componenteAnexo1.listaDadosRelatorio(exercicio: exercicio,
                                                             emissao: "ATE",
                                                             mes: mes,
                                                             poder: poder,
                                                             listaEntidade: listaEntidade,
                                                             valorRCLManual: valorRCLManual,
                                                             valorEmendasIndividuais: valorEmendasIndividuais,
                                                             valorEmendasBancada: valorEmendasBancada,
                                                             transfConsorcio: transfConsorcio,
                                                             uf: uf,
                                                             assinatura: "0",
                                                             mostraLog: mostraLog);

percentualMaximo = 0.0;
percentualPrudencial = 0.0;
percentualAlerta = 0.0;

percorrer(DadoscomponenteAnexo1){ DadoscomponenteAnexo1 ->
  
  totalRCL = DadoscomponenteAnexo1.totalRCL;
  totalRCLAjustada = (DadoscomponenteAnexo1.totalRCL - DadoscomponenteAnexo1.totalTransfObrigatoriaIndividuais);
  totalRCLAjustadaPessoal = (DadoscomponenteAnexo1.totalRCL - (DadoscomponenteAnexo1.totalTransfObrigatoriaIndividuais + DadoscomponenteAnexo1.totalTransfObrigatoriaBancada + DadoscomponenteAnexo1.totalRecursosAgentesComunitarios));
  totalDespesaTotalPessoal = DadoscomponenteAnexo1.totalDespesaTotalPessoal;
  totalLimiteMaximo = DadoscomponenteAnexo1.totalLimiteMaximo;
  totalLimitePrudencial = DadoscomponenteAnexo1.totalLimitePrudencial;
  totalLimiteAlerta = DadoscomponenteAnexo1.totalLimiteAlerta;
  percentualDespesaTotalPessoal = DadoscomponenteAnexo1.percentualDespesaTotalPessoalSiconfi;   
  percentualMaximo = DadoscomponenteAnexo1.percentualMaximo;
  percentualPrudencial = DadoscomponenteAnexo1.percentualPrudencial;
  percentualAlerta = DadoscomponenteAnexo1.percentualAlerta;  
}

percentualDespesaTotalPessoal = Numeros.arredonda(percentualDespesaTotalPessoal,2);

if(mostraLog){ imprimir "Importado Anexo 01: componente_rgf_anexo1_2024" }

/*IMPORTA DADOS DO ANEXO 2 - DIVIDA CONSOLIDADA*/
componenteAnexo2 = importar "componente_rgf_anexo2_2024";

/* PODER AN2:
S     -> Sim (atualizado)
N	    -> Não
S-STN	-> Sim
--------
C-STN : S-STN
TODO o resto : N + lista entidades
*/

DadoscomponenteAnexo2 = componenteAnexo2.listaQuadroRelCompleto(exercicio: exercicio, 
                                                                emissao: emissao, 
                                                                periodo: periodo2, 
                                                                consolidado: (poder in ["C-STN","E-STN","L-STN"] ? "S-STN" : (poder in ["CONSOLIDADO","EXECUTIVO","LEGISLATIVO"] ? "S" : poder )), 
                                                                listaEntidade: listaEntidadesConsolidado, 
                                                                assinatura: "0", 
                                                                mostraLog: mostraLog);

totalRCLExercicio120 = 0.0;
percorrer(DadoscomponenteAnexo2){ DadoscomponenteAnexo2 ->
  
  if(gera == "Q1" || gera == "S1"){
    dividaConsolidadaLiquida = DadoscomponenteAnexo2.dividaConsolidadaLiquidaQ1;
    percentualDCsobreRCLIII = DadoscomponenteAnexo2.percentualDCsobreRCLIIIQ1;
    if(totalRCLAjustada>0){
      totalRCLExercicio120 = totalRCLAjustada * Numeros.arredonda(1.20,2);
    }/*else{
      totalRCLExercicio120 = DadoscomponenteAnexo2.totalRCLExercicio120Q1;
    }*/
    totalRCLExercicio120 = Numeros.arredonda(totalRCLExercicio120,2);
    percentualtotalRCLExercicio120 = 120.00;
  }
  if(gera == "Q2" || gera == "S2"){
    dividaConsolidadaLiquida = DadoscomponenteAnexo2.dividaConsolidadaLiquidaQ2;
    percentualDCsobreRCLIII = DadoscomponenteAnexo2.percentualDCsobreRCLIIIQ2;
    if(totalRCLAjustada>0){totalRCLExercicio120 = totalRCLAjustada * Numeros.arredonda(1.20,2);}
    //totalRCLExercicio120Q2
    totalRCLExercicio120 = Numeros.arredonda(totalRCLExercicio120,2);
    percentualtotalRCLExercicio120 = 120.00;
  }
  if(gera == "Q3"){
    dividaConsolidadaLiquida = DadoscomponenteAnexo2.dividaConsolidadaLiquidaQ3;
    percentualDCsobreRCLIII = DadoscomponenteAnexo2.percentualDCsobreRCLIIIQ3;
    if(totalRCLAjustada>0){totalRCLExercicio120 = totalRCLAjustada * Numeros.arredonda(1.20,2);}
    //totalRCLExercicio120Q3
    totalRCLExercicio120 = Numeros.arredonda(totalRCLExercicio120,2);
    percentualtotalRCLExercicio120 = 120.00;
  }  
  
}

if(mostraLog){ imprimir "Importado Anexo 02: componente_rgf_anexo2_2024" }

/*IMPORTA DADOS DO ANEXO 3 - GARANTIAS DE VALORES*/
// TODO: Absorver as regras do componente RGF AN, para não calcular mais em tempo de execução.
totalGarantiasConcedidas = 0.00;
percentualTotalGarantiasConcedidas = 0.00;
limiteSenado22 = 0.0

percentuallimiteSenado22Impressao = (Numeros.arredonda(0.22,2)*100);
se(totalRCLAjustada>0){limiteSenado22 = totalRCLAjustada * Numeros.arredonda(0.22,2);}
limiteSenado22 = Numeros.arredonda(limiteSenado22,2);

/*IMPORTA DADOS DO ANEXO 4 - OPERACOES DE CRÉDITO*/
componenteAnexo4 = importar "componente_rgf_anexo4_2024";

DadoscomponenteAnexo4 = componenteAnexo4.componenteLrfRgfAnexo4(exercicio: exercicio, 
                                                                exercicioAnt: exercicioAnt, 
                                                                emissao: emissao, 
                                                                periodo: periodo, 
                                                                consolidado: (poder in ["C-STN","E-STN","L-STN"] ? "S-STN" : (poder in ["CONSOLIDADO","EXECUTIVO","LEGISLATIVO"] ? "S" : "N" )), 
                                                                entidadesLista: listaSimples, 
                                                                codigoAssinatura: "0",
                                                                mostraLog: mostraLog);

if(mostraLog){
  imprimir "--------------------------------"
  imprimir "Dados Anexo 4 "
  imprimir "--------------------------------"
  imprimir DadoscomponenteAnexo4
  imprimir "--------------------------------"
}

limiteSenadoOperacoesExternas= 0.0;
limiteSenadoOperacoesAntecipacao=0.0;
percentualoperacoesCreditoInternaExterna=0.0;
percentualoperacoesCreditoAntecipacoes=0.0;

percorrer(DadoscomponenteAnexo4){ DadoscomponenteAnexo4 ->
  operacoesCreditoInternaExterna = DadoscomponenteAnexo4.totalAtePeriodo;
  se(operacoesCreditoInternaExterna>0 && totalRCLAjustada>0){percentualoperacoesCreditoInternaExterna = Numeros.arredonda(((operacoesCreditoInternaExterna / totalRCLAjustada) * 100),2);}
  se(totalRCLAjustada>0){limiteSenadoOperacoesExternas = totalRCLAjustada * Numeros.arredonda(0.16,2);}
  limiteSenadoOperacoesExternas = Numeros.arredonda(limiteSenadoOperacoesExternas,2);
  percentuallimiteSenadoOperacoesExternas = 16.00;
  operacoesCreditoAntecipacoes = DadoscomponenteAnexo4.operacoesCreditoAntecipacaoReceitaOrcamentaria;
  se(operacoesCreditoAntecipacoes>0 && totalRCLAjustada>0){percentualoperacoesCreditoAntecipacoes = Numeros.arredonda(((operacoesCreditoAntecipacoes / totalRCLAjustada) * 100),2);}
  se(totalRCLAjustada>0){limiteSenadoOperacoesAntecipacao = totalRCLAjustada * Numeros.arredonda(0.07,2);}
  limiteSenadoOperacoesAntecipacao = Numeros.arredonda(limiteSenadoOperacoesAntecipacao,2);
  percentualimiteSenadoOperacoesAntecipacao =  7.00;
}

if(mostraLog){ imprimir "Importado Anexo 04: componente_rgf_anexo4_2024" }

/*IMPORTA DADOS DO ANEXO 5 - RESTOS A PAGAR*/
inscritosRPNExercicio = 0.00;
disponibilidadeCaixa = 0.00;
inscritosRPNExercicioRPPS = 0.00;
disponibilidadeCaixaRPPS = 0.00;

if(listaEntidadeLeg.size() > 0 && uf != "PR"){
  componenteAnexo5 = importar "componente_rgf_anexo5_2024_legislativo";
  
  DadoscomponenteAnexo5 = componenteAnexo5.listaDadosRelatorio(exercicio: exercicio, 
                                                               mes: mesAux, 
                                                               poder: (poder in ["CONSOLIDADO","EXECUTIVO","LEGISLATIVO","C-STN","E-STN","L-STN","INDIVIDUAL"] ? poder : "INDIVIDUAL" ), 
                                                               listaEntidadeLegislativo: listaEntidadeLeg,                                                           
                                                               mostraLog: mostraLog);
  
  percorrer(DadoscomponenteAnexo5){ DadoscomponenteAnexo5 ->
	inscritosRPNExercicio += DadoscomponenteAnexo5.leg_totalGeral_g;
    disponibilidadeCaixa += DadoscomponenteAnexo5.leg_totalGeral_h;
  }
}

if(listaEntidadeExec.size() > 0 || uf == "PR"){
  componenteAnexo5 = importar "componente_rgf_anexo5_2024_executivo";
  DadoscomponenteAnexo5 = componenteAnexo5.listaDadosRelatorio(exercicio: exercicio, 
                                                               mes: mesAux, 
                                                               uf: uf,
                                                               poder: (poder in ["CONSOLIDADO","EXECUTIVO","LEGISLATIVO","C-STN","E-STN","L-STN","INDIVIDUAL"] ? poder : "INDIVIDUAL" ), 
                                                               listaEntidadeExecutivo: listaEntidadeExec.size() > 0 ? listaEntidadeExec : listaEntidadeLeg, 
                                                               mostraLog: mostraLog);

  
  percorrer(DadoscomponenteAnexo5){ DadoscomponenteAnexo5 ->
    if(uf == "PR"){
      inscritosRPNExercicio += DadoscomponenteAnexo5.totalRecursosVinculados_h + DadoscomponenteAnexo5.recursosOrdinarios_h;
      inscritosRPNExercicioRPPS += DadoscomponenteAnexo5.totalRecursosVinculadosRpps_h;
      disponibilidadeCaixa += DadoscomponenteAnexo5.totalRecursosVinculados_i + DadoscomponenteAnexo5.recursosOrdinarios_i;
      disponibilidadeCaixaRPPS += DadoscomponenteAnexo5.totalRecursosVinculadosRpps_i;
    }else{
      inscritosRPNExercicio += DadoscomponenteAnexo5.totalGeral_h;
      disponibilidadeCaixa += DadoscomponenteAnexo5.totalGeral_i;
    }
  }

}

if(mostraLog){ imprimir "Importado Anexo 05: componente_rgf_anexo5_2024_executivo" }


/*ASSINATURAS*/
criterioRegex = ['NOTA','TODAS']
listaAssinaturas = [] 
listaAssinaturas = utilitarios.getAssinatura(assinatura,
                      						 false, 
   											 ordemAcertividadeAssinatura,
                                             criterioRegex)	

// MONTANDO O ESQUEMA DA FONTE DINAMICA
camposDinamicos = [ 
  dataAtual: Esquema.caracter,
  totalRCL: Esquema.numero,
  totalRCLAjustada: Esquema.numero,
  totalRCLAjustadaPessoal: Esquema.numero,
  totalDespesaTotalPessoal: Esquema.numero,
  totalLimiteMaximo: Esquema.numero,
  totalLimitePrudencial: Esquema.numero,
  totalLimiteAlerta: Esquema.numero,
  percentualDespesaTotalPessoal: Esquema.numero,
  percentualMaximo: Esquema.numero,
  percentualPrudencial: Esquema.numero,
  percentualAlerta: Esquema.numero,
  dividaConsolidadaLiquida: Esquema.numero,
  totalRCLExercicio120: Esquema.numero,
  percentualDCsobreRCLIII: Esquema.numero, 
  percentualtotalRCLExercicio120: Esquema.numero,
  totalGarantiasConcedidas: Esquema.numero,
  percentualTotalGarantiasConcedidas: Esquema.numero,
  percentuallimiteSenado22Impressao: Esquema.numero,
  limiteSenado22: Esquema.numero,
  operacoesCreditoInternaExterna: Esquema.numero,
  percentualoperacoesCreditoInternaExterna: Esquema.numero,
  limiteSenadoOperacoesExternas: Esquema.numero,
  percentuallimiteSenadoOperacoesExternas: Esquema.numero,
  operacoesCreditoAntecipacoes: Esquema.numero,
  percentualoperacoesCreditoAntecipacoes: Esquema.numero,
  limiteSenadoOperacoesAntecipacao: Esquema.numero,
  percentualimiteSenadoOperacoesAntecipacao: Esquema.numero,
  inscritosRPNExercicio: Esquema.numero,
  disponibilidadeCaixa: Esquema.numero,
  inscritosRPNExercicioRPPS: Esquema.numero,
  disponibilidadeCaixaRPPS: Esquema.numero,
  ehLegislativo : Esquema.caracter,
  ehExecutivo : Esquema.caracter,
  uf: Esquema.caracter,
  listaAssinaturas: Esquema.objeto([ nome: Esquema.caracter,
                                     cpf: Esquema.caracter,
                                     funcao: Esquema.caracter,
                                     complemento: Esquema.caracter ])
];


fonte = Dados.dinamico.v2.novo(camposDinamicos);  

fonte.inserirLinha([
  dataAtual: dataAtual,
  totalRCL: totalRCL,
  totalRCLAjustada: totalRCLAjustada,
  totalRCLAjustadaPessoal: totalRCLAjustadaPessoal,
  totalDespesaTotalPessoal: totalDespesaTotalPessoal,
  totalLimiteMaximo: totalLimiteMaximo,
  totalLimitePrudencial: totalLimitePrudencial,
  totalLimiteAlerta: totalLimiteAlerta,
  percentualDespesaTotalPessoal: percentualDespesaTotalPessoal,
  percentualMaximo: percentualMaximo,
  percentualPrudencial: percentualPrudencial,
  percentualAlerta: percentualAlerta,
  dividaConsolidadaLiquida: dividaConsolidadaLiquida,
  totalRCLExercicio120: totalRCLExercicio120,
  percentualDCsobreRCLIII: percentualDCsobreRCLIII, 
  percentualtotalRCLExercicio120: percentualtotalRCLExercicio120,
  totalGarantiasConcedidas: totalGarantiasConcedidas,
  percentualTotalGarantiasConcedidas: percentualTotalGarantiasConcedidas,
  percentuallimiteSenado22Impressao: percentuallimiteSenado22Impressao,
  limiteSenado22: limiteSenado22,
  operacoesCreditoInternaExterna: operacoesCreditoInternaExterna,
  percentualoperacoesCreditoInternaExterna: percentualoperacoesCreditoInternaExterna,
  limiteSenadoOperacoesExternas: limiteSenadoOperacoesExternas,
  percentuallimiteSenadoOperacoesExternas: percentuallimiteSenadoOperacoesExternas,
  operacoesCreditoAntecipacoes: operacoesCreditoAntecipacoes,
  percentualoperacoesCreditoAntecipacoes: percentualoperacoesCreditoAntecipacoes,
  limiteSenadoOperacoesAntecipacao: limiteSenadoOperacoesAntecipacao,
  percentualimiteSenadoOperacoesAntecipacao: percentualimiteSenadoOperacoesAntecipacao,
  inscritosRPNExercicio: inscritosRPNExercicio,
  disponibilidadeCaixa: disponibilidadeCaixa,
  inscritosRPNExercicioRPPS: inscritosRPNExercicioRPPS,
  disponibilidadeCaixaRPPS: disponibilidadeCaixaRPPS,
  listaAssinaturas: listaAssinaturas,
  ehLegislativo : ehLegislativo,
  ehExecutivo : ehExecutivo,
  uf: uf
]);

retornar fonte;