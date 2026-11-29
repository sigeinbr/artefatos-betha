/*Parametros do Relatório*/
exercicio = parametros.exercicio.valor;
emissao = parametros.emissao?.selecionado?.valor?:nulo;
periodo = parametros.periodo.valor;
poder = parametros.poder?.selecionado?.valor?:nulo;
entidadesLista = parametros.entidade?.valor?:nulo;
valorRCLManual = parametros.valorRCLManual.valor;
transfConsorcio = parametros.transfConsorcio.selecionado.valor;
assinatura = parametros.assinatura?.valor?:nulo;
exercicioAnt = (exercicio-1);

//vai repassar "0" quando no relatório não for selecionado nenhuma assinatura
if(assinatura == nulo || assinatura == ""){
  assinatura = "0";
}

mes = "";
gera = "";
mesAux = "";

if(emissao == "Q"){
  if(periodo == "1"){
    periodo2 = 1;
    mes = "4";
    mesAux = 4;
    gera = "Q1";
  }else{
    if(periodo == "2"){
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
  if(periodo == "1"){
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


dataAtual = Datas.hoje();
dataAtual = dataAtual.formatar('dd/MM/yyyy');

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

percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  if(poder == "EXECUTIVO" && e.natureza.id != 1066){
    listaEntidade << e.id
    ehLegislativo = false;
    ehExecutivo = true;
  } 
  if(poder == "LEGISLATIVO" && e.natureza.id == 1066 ){
    listaEntidade << e.id
    ehLegislativo = true;
    ehExecutivo = false;
  } 
  if(poder == "CONSOLIDADO"){
     if(e.natureza.id != 1066){
        listaEntidade << e.id
        ehExecutivo = true;
    }    
    if(e.natureza.id == 1066){
      listaEntidade << e.id
      ehLegislativo = true;
    }
  }
  if(poder == "INDIVIDUAL"){
    if(e.natureza.id != 1066){
        listaEntidade << e.id
        ehExecutivo = true;
    }    
    if(e.natureza.id == 1066){
      listaEntidade << e.id
      ehLegislativo = true;
    }
  }
}

entidadesDivida = []
percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e -> entidadesDivida << e.id }


//Utilizado nos parametros do Anexo 4
listaSimples = "";
listaSimples = Caracteres.esquerda(""+listaEntidade,500)
listaSimples = Caracteres.substituir(listaSimples,"]", "");
listaSimples = Caracteres.substituir(listaSimples,"[", "");

/*IMPORTA DADOS DO ANEXO 1 - DESPESAS COM PESSOAL / RCL*/
componenteAnexo1 = Scripts.componente_rgf_anexo1_2019.importar();
DadoscomponenteAnexo1 = componenteAnexo1.listaDadosRelatorio(exercicio,mes,poder,listaEntidade,valorRCLManual,transfConsorcio,assinatura);
percentualMaximo = 0.0;
percentualPrudencial = 0.0;
percentualAlerta = 0.0;

percorrer(DadoscomponenteAnexo1){ DadoscomponenteAnexo1 ->
  
  totalRCL = DadoscomponenteAnexo1.totalRCL;
  totalRCLAjustada = DadoscomponenteAnexo1.totalRCL - DadoscomponenteAnexo1.totalTransfObrigatoria;
  totalDespesaTotalPessoal = DadoscomponenteAnexo1.totalDespesaTotalPessoal;
  totalLimiteMaximo = DadoscomponenteAnexo1.totalLimiteMaximo;
  totalLimitePrudencial = DadoscomponenteAnexo1.totalLimitePrudencial;
  totalLimiteAlerta = DadoscomponenteAnexo1.totalLimiteAlerta;
  percentualDespesaTotalPessoal = DadoscomponenteAnexo1.percentualDespesaTotalPessoal2;   
  percentualMaximo = DadoscomponenteAnexo1.percentualMaximo;
  percentualPrudencial = DadoscomponenteAnexo1.percentualPrudencial;
  percentualAlerta = DadoscomponenteAnexo1.percentualAlerta;  
  nomeAssinante1 = DadoscomponenteAnexo1.nomeAssinante1;
  //Assinantes
  cpfAssinante1 = DadoscomponenteAnexo1.cpfAssinante1;
  funcaoAssinante1 = DadoscomponenteAnexo1.funcaoAssinante1;
  complementoAssinante1 = DadoscomponenteAnexo1.complementoAssinante1;
  nomeAssinante2 = DadoscomponenteAnexo1.nomeAssinante2;
  cpfAssinante2 =DadoscomponenteAnexo1.cpfAssinante2;
  funcaoAssinante2 =DadoscomponenteAnexo1.funcaoAssinante2;
  complementoAssinante2 =DadoscomponenteAnexo1.complementoAssinante2;
  nomeAssinante3 =DadoscomponenteAnexo1.nomeAssinante3;
  cpfAssinante3 =DadoscomponenteAnexo1.cpfAssinante3;
  funcaoAssinante3 =DadoscomponenteAnexo1.funcaoAssinante3;
  complementoAssinante3 =DadoscomponenteAnexo1.complementoAssinante3; 
}

percentualDespesaTotalPessoal = Numeros.arredonda(percentualDespesaTotalPessoal,2);

/*IMPORTA DADOS DO ANEXO 2 - DIVIDA CONSOLIDADA*/
componenteAnexo2 = Scripts.componente_rgf_anexo2_2019.importar();
DadoscomponenteAnexo2 = componenteAnexo2.listaQuadroRelCompleto("S",entidadesDivida,exercicio,emissao,periodo2,"0");
totalRCLExercicio120 = 0.0;
percorrer(DadoscomponenteAnexo2){ DadoscomponenteAnexo2 ->
  
  if(gera == "Q1" || gera == "S1"){
    dividaConsolidadaLiquida = DadoscomponenteAnexo2.dividaConsolidadaLiquidaQ1;
    percentualDCsobreRCLIII = DadoscomponenteAnexo2.percentualDCsobreRCLIIIQ1;
    if(totalRCL>0){
      totalRCLExercicio120 = totalRCL * Numeros.arredonda(1.20,2);
    }/*else{
      totalRCLExercicio120 = DadoscomponenteAnexo2.totalRCLExercicio120Q1;
    }*/
    totalRCLExercicio120 = Numeros.arredonda(totalRCLExercicio120,2);
    percentualtotalRCLExercicio120 = 120.00;
  }
  if(gera == "Q2" || gera == "S2"){
    dividaConsolidadaLiquida = DadoscomponenteAnexo2.dividaConsolidadaLiquidaQ2;
    percentualDCsobreRCLIII = DadoscomponenteAnexo2.percentualDCsobreRCLIIIQ2;
    if(totalRCL>0){totalRCLExercicio120 = totalRCL * Numeros.arredonda(1.20,2);}
    //totalRCLExercicio120Q2
    totalRCLExercicio120 = Numeros.arredonda(totalRCLExercicio120,2);
    percentualtotalRCLExercicio120 = 120.00;
  }
  if(gera == "Q3"){
    dividaConsolidadaLiquida = DadoscomponenteAnexo2.dividaConsolidadaLiquidaQ3;
    percentualDCsobreRCLIII = DadoscomponenteAnexo2.percentualDCsobreRCLIIIQ3;
    if(totalRCL>0){totalRCLExercicio120 = totalRCL * Numeros.arredonda(1.20,2);}
    //totalRCLExercicio120Q3
    totalRCLExercicio120 = Numeros.arredonda(totalRCLExercicio120,2);
    percentualtotalRCLExercicio120 = 120.00;
  }  
  
}

/*IMPORTA DADOS DO ANEXO 3 - GARANTIAS DE VALORES*/
totalGarantiasConcedidas = 0.00;
percentualTotalGarantiasConcedidas = 0.00;
limiteSenado22 = 0.0

percentuallimiteSenado22Impressao = (Numeros.arredonda(0.22,2)*100);
se(totalRCL>0){limiteSenado22 = totalRCL * Numeros.arredonda(0.22,2);}
limiteSenado22 = Numeros.arredonda(limiteSenado22,2);

/*IMPORTA DADOS DO ANEXO 4 - OPERACOES DE CRÉDITO*/
componenteAnexo4 = Scripts.componente_rgf_anexo4.importar();
DadoscomponenteAnexo4 = componenteAnexo4.componenteLrfRgfAnexo4(listaSimples,exercicioAnt,"0",periodo,emissao,exercicio,"S");

imprimir "--------------------------------"
imprimir "Dados Anexo 4 "
imprimir "--------------------------------"
imprimir DadoscomponenteAnexo4
imprimir "--------------------------------"

limiteSenadoOperacoesExternas= 0.0;
limiteSenadoOperacoesAntecipacao=0.0;
percentualoperacoesCreditoInternaExterna=0.0;
percentualoperacoesCreditoAntecipacoes=0.0;

percorrer(DadoscomponenteAnexo4){ DadoscomponenteAnexo4 ->
  operacoesCreditoInternaExterna = DadoscomponenteAnexo4.totalAtePeriodo;
  se(operacoesCreditoInternaExterna>0 && totalRCL>0){percentualoperacoesCreditoInternaExterna = Numeros.arredonda(((operacoesCreditoInternaExterna / totalRCL) * 100),2);}
  se(totalRCL>0){limiteSenadoOperacoesExternas = totalRCL * Numeros.arredonda(0.16,2);}
  limiteSenadoOperacoesExternas = Numeros.arredonda(limiteSenadoOperacoesExternas,2);
  percentuallimiteSenadoOperacoesExternas = 16.00;
  operacoesCreditoAntecipacoes = DadoscomponenteAnexo4.operacoesCreditoAntecipacaoReceitaOrcamentaria;
  se(operacoesCreditoAntecipacoes>0 && totalRCL>0){percentualoperacoesCreditoAntecipacoes = Numeros.arredonda(((operacoesCreditoAntecipacoes / totalRCL) * 100),2);}
  se(totalRCL>0){limiteSenadoOperacoesAntecipacao = totalRCL * Numeros.arredonda(0.07,2);}
  limiteSenadoOperacoesAntecipacao = Numeros.arredonda(limiteSenadoOperacoesAntecipacao,2);
  percentualimiteSenadoOperacoesAntecipacao =  7.00;
}

/*IMPORTA DADOS DO ANEXO 5 - RESTOS A PAGAR*/
inscritosRPNExercicio = 0.00;
disponibilidadeCaixa = 0.00;

componenteAnexo5 = Scripts.componente_rgf_anexo5_2019_executivo.importar();
DadoscomponenteAnexo5 = componenteAnexo5.listaDadosRelatorio(exercicio,mesAux,poder,listaEntidade);

percorrer(DadoscomponenteAnexo5){ DadoscomponenteAnexo5 ->
  inscritosRPNExercicio = DadoscomponenteAnexo5.totalGeral_h;
  disponibilidadeCaixa = DadoscomponenteAnexo5.totalGeral_i;
}

nomeAssinante1 = ""
cpfAssinante1 = ""
funcaoAssinante1 = ""
complementoAssinante1 = ""
nomeAssinante2 = ""
cpfAssinante2 = ""
funcaoAssinante2 = ""
complementoAssinante2 = ""
nomeAssinante3 = ""
cpfAssinante3 = ""
funcaoAssinante3 = ""
complementoAssinante3 = ""
nomeAssinante4 = ""
cpfAssinante4 = ""
funcaoAssinante4 = ""
complementoAssinante4 = ""
nomeAssinante5 = ""
cpfAssinante5 = ""
funcaoAssinante5 = ""
complementoAssinante5 = ""


se(assinatura != nulo || assinatura != ""){
  def criteriosAssinantes = "grupoConfiguracaoAssinatura.id = $assinatura";
  def camposAssinantes    = "assinante(nome, cpfFormatado, funcao, complemento),ordem";
  def ordenacaoAssinantes = "assinante.ordem asc";
  def assinantes = Dados.contabilidade
          .v1
          .assinatura
          .busca(criterio: criteriosAssinantes,
                  campos: camposAssinantes,
                  ordenacao: ordenacaoAssinantes);
  for(a in assinantes) {
    if(a.ordem == 1 ) {
      nomeAssinante1         = a.assinante.nome
      cpfAssinante1          = a.assinante.cpfFormatado
      funcaoAssinante1       =  a.assinante.funcao
      complementoAssinante1  = a.assinante.complemento
    }
    if(a.ordem == 2 ) {
      nomeAssinante2         = a.assinante.nome
      cpfAssinante2          = a.assinante.cpfFormatado
      funcaoAssinante2       =  a.assinante.funcao
      complementoAssinante2  = a.assinante.complemento
    }
    if(a.ordem == 3 ) {
      nomeAssinante3         = a.assinante.nome
      cpfAssinante3          = a.assinante.cpfFormatado
      funcaoAssinante3       =  a.assinante.funcao
      complementoAssinante3  = a.assinante.complemento
    }
    if(a.ordem == 4 ) {
      nomeAssinante4         = a.assinante.nome
      cpfAssinante4          = a.assinante.cpfFormatado
      funcaoAssinante4       =  a.assinante.funcao
      complementoAssinante4  = a.assinante.complemento
    }
    if(a.ordem == 5 ) {
      nomeAssinante5         = a.assinante.nome
      cpfAssinante5          = a.assinante.cpfFormatado
      funcaoAssinante5       =  a.assinante.funcao
      complementoAssinante5  = a.assinante.complemento
    }
  }
}


imprimir "nomeAssinante1 >> $nomeAssinante1"
imprimir "cpfAssinante1 >> $cpfAssinante1"
imprimir "funcaoAssinante1 >> $funcaoAssinante1"
imprimir "complementoAssinante1 >> $complementoAssinante1"
imprimir "nomeAssinante2 >> $nomeAssinante2"
imprimir "cpfAssinante2 >> $cpfAssinante2"
imprimir "funcaoAssinante2 >> $funcaoAssinante2"
imprimir "complementoAssinante2 >> $complementoAssinante2"
imprimir "nomeAssinante3 >> $nomeAssinante3"
imprimir "cpfAssinante3 >> $cpfAssinante3"
imprimir "funcaoAssinante3 >> $funcaoAssinante3"
imprimir "complementoAssinante3 >> $complementoAssinante3"
imprimir "nomeAssinante4 >> $nomeAssinante4"
imprimir "cpfAssinante4 >> $cpfAssinante4"
imprimir "funcaoAssinante4 >> $funcaoAssinante4"
imprimir "complementoAssinante4 >> $complementoAssinante4"
imprimir "nomeAssinante5 >> $nomeAssinante5"
imprimir "cpfAssinante5 >> $cpfAssinante5"
imprimir "funcaoAssinante5 >> $funcaoAssinante5"
imprimir "complementoAssinante5 >> $complementoAssinante5"




// MONTANDO O ESQUEMA DA FONTE DINAMICA
camposDinamicos = [ 
  dataAtual: Esquema.caracter,
  totalRCL: Esquema.numero,
  totalRCLAjustada: Esquema.numero,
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
  nomeAssinante1 : Esquema.caracter,
  cpfAssinante1 : Esquema.caracter,
  funcaoAssinante1 :Esquema.caracter,
  complementoAssinante1 :Esquema.caracter,
  nomeAssinante2 :Esquema.caracter,
  cpfAssinante2 :Esquema.caracter,
  funcaoAssinante2 :Esquema.caracter,
  complementoAssinante2 :Esquema.caracter,
  nomeAssinante3 :Esquema.caracter,
  cpfAssinante3 :Esquema.caracter,
  funcaoAssinante3 :Esquema.caracter,
  complementoAssinante3 :Esquema.caracter,
  nomeAssinante4 :Esquema.caracter,
  cpfAssinante4 :Esquema.caracter,
  funcaoAssinante4 :Esquema.caracter,
  complementoAssinante4 :Esquema.caracter,
  nomeAssinante5 :Esquema.caracter,
  cpfAssinante5 :Esquema.caracter,
  funcaoAssinante5 :Esquema.caracter,
  complementoAssinante5 :Esquema.caracter,
  ehLegislativo : Esquema.caracter,
  ehExecutivo : Esquema.caracter
];


fonte = Dados.dinamico.v2.novo(camposDinamicos);  

fonte.inserirLinha([
  dataAtual: dataAtual,
  totalRCL: totalRCL,
  totalRCLAjustada: totalRCLAjustada,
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
  nomeAssinante1 : nomeAssinante1,
  cpfAssinante1 : cpfAssinante1,
  funcaoAssinante1 : funcaoAssinante1,
  complementoAssinante1 : complementoAssinante1,
  nomeAssinante2 : nomeAssinante2,
  cpfAssinante2 :cpfAssinante2,
  funcaoAssinante2 :funcaoAssinante2,
  complementoAssinante2 :complementoAssinante2,
  nomeAssinante3 :nomeAssinante3,
  cpfAssinante3 :cpfAssinante3,
  funcaoAssinante3 :funcaoAssinante3,
  complementoAssinante3 :complementoAssinante3,
  nomeAssinante4 :nomeAssinante4,
  cpfAssinante4 :cpfAssinante4,
  funcaoAssinante4 :funcaoAssinante4,
  complementoAssinante4 :complementoAssinante4,
  nomeAssinante5 :nomeAssinante5,
  cpfAssinante5 :cpfAssinante5,
  funcaoAssinante5 :funcaoAssinante5,
  complementoAssinante5 :complementoAssinante5,
  ehLegislativo : ehLegislativo,
  ehExecutivo : ehExecutivo
]);

retornar fonte;