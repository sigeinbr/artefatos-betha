/*ESQUEMA*/
esquema = [
  //RESTOS A PAGAR (EXCETO INTRA-ORÇAMENTÁRIOS) (I)
  //PODER EXECUTIVO
  intra_exec_inscritosEmExerciciosAnterioresA: Esquema.numero,
  intra_exec_inscritosEm31DezembroB: Esquema.numero,
  intra_exec_pagosC: Esquema.numero,
  intra_exec_canceladosD: Esquema.numero,
  intra_exec_saldoRPProcessadosE: Esquema.numero,
  intra_exec_inscritosEmExerciciosAnterioresF: Esquema.numero,
  intra_exec_inscritosEm31DezembroG: Esquema.numero,
  intra_exec_liquidadosH: Esquema.numero,
  intra_exec_pagosI: Esquema.numero,
  intra_exec_canceladosJ: Esquema.numero,
  intra_exec_saldoRestoNaoProcessadosK: Esquema.numero,
  intra_exec_saltoTotalL: Esquema.numero,
  //PODER LEGISLATIVO
  intra_legi_inscritosEmExerciciosAnterioresA: Esquema.numero,
  intra_legi_inscritosEm31DezembroB: Esquema.numero,
  intra_legi_pagosC: Esquema.numero,
  intra_legi_canceladosD: Esquema.numero,
  intra_legi_saldoRPProcessadosE: Esquema.numero,
  intra_legi_inscritosEmExerciciosAnterioresF: Esquema.numero,
  intra_legi_inscritosEm31DezembroG: Esquema.numero,
  intra_legi_liquidadosH: Esquema.numero,
  intra_legi_pagosI: Esquema.numero,
  intra_legi_canceladosJ: Esquema.numero,
  intra_legi_saldoRestoNaoProcessadosK: Esquema.numero,
  intra_legi_saltoTotalL: Esquema.numero,
  
  //RESTOS A PAGAR (INTRA-ORÇAMENTÁRIOS) (II)
  //PODER EXECUTIVO
  nao_intra_exec_inscritosEmExerciciosAnterioresA: Esquema.numero,
  nao_intra_exec_inscritosEm31DezembroB: Esquema.numero,
  nao_intra_exec_pagosC: Esquema.numero,
  nao_intra_exec_canceladosD: Esquema.numero,
  nao_intra_exec_saldoRPProcessadosE: Esquema.numero,
  nao_intra_exec_inscritosEmExerciciosAnterioresF: Esquema.numero,
  nao_intra_exec_inscritosEm31DezembroG: Esquema.numero,
  nao_intra_exec_liquidadosH: Esquema.numero,
  nao_intra_exec_pagosI: Esquema.numero,
  nao_intra_exec_canceladosJ: Esquema.numero,
  nao_intra_exec_saldoRestoNaoProcessadosK: Esquema.numero,
  nao_intra_exec_saltoTotalL: Esquema.numero,
  //PODER LEGISLATIVO
  nao_intra_legi_inscritosEmExerciciosAnterioresA: Esquema.numero,
  nao_intra_legi_inscritosEm31DezembroB: Esquema.numero,
  nao_intra_legi_pagosC: Esquema.numero,
  nao_intra_legi_canceladosD: Esquema.numero,
  nao_intra_legi_saldoRPProcessadosE: Esquema.numero,
  nao_intra_legi_inscritosEmExerciciosAnterioresF: Esquema.numero,
  nao_intra_legi_inscritosEm31DezembroG: Esquema.numero,
  nao_intra_legi_liquidadosH: Esquema.numero,
  nao_intra_legi_pagosI: Esquema.numero,
  nao_intra_legi_canceladosJ: Esquema.numero,
  nao_intra_legi_saldoRestoNaoProcessadosK: Esquema.numero,
  nao_intra_legi_saltoTotalL: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);
/*FIM DO ESQUEMA*/

//Parâmetros
entidadesLista  = parametros.entidade?.valor?:nulo;
consolidado = ""+parametros.consolidado.selecionado.valor;
exercicio = parametros.exercicio.valor;
mesParametro = parametros.mes.selecionado.valor;
nomeEntidade = "";

// @mostraLog: Passar true mostrar os logs para debbug.
mostraLog = false;

//Busca Entidades
fonteEntidades = Dados.suite.licenciamento.v1.entidades
camposEntidades = "id"
criterioEntidades = "";

if(consolidado == "N"){
  criterioEntidades = "id in ($entidadesLista)"
}else{
  criterioEntidades = "id > 0 ";  
}

listaEntidade = [];
percorrer(fonteEntidades.busca(campos:camposEntidades,criterio: criterioEntidades)){ e ->
  listaEntidade << e.id
}

//Importação do componente
componenteAnexo7 = importar "componente_rreo_anexo7_2026";
DadoscomponenteAnexo7 = componenteAnexo7.geraDadosAnexo7(exercicio: exercicio, consolidado: consolidado, listaEntidade: listaEntidade, mesParametro: mesParametro, codigoAssinatura: null, mostraLog: mostraLog);

//Mapa do componente
mapaLinhas = [:]

DadoscomponenteAnexo7.each{ a, b ->
  se(b.tipoAdiministracaoPoder == "EXECUTIVO" && b.ehIntra == "Z_INTRA"){
    se(!mapaLinhas["INTRA_EXECUTIVO"]){
      mapaLinhas["INTRA_EXECUTIVO"] = [
        inscritosEmExerciciosAnterioresA : b.inscritosEmExerciciosAnterioresA,
        inscritosEm31DezembroB : b.inscritosEm31DezembroB,
        pagosC : b.pagosC,
        canceladosD : b.canceladosD,
        saldoRPProcessadosE : b.saldoRPProcessadosE,
        inscritosEmExerciciosAnterioresF : b.inscritosEmExerciciosAnterioresF,
        inscritosEm31DezembroG : b.inscritosEm31DezembroG,
        liquidadosH : b.liquidadosH,
        pagosI : b.pagosI,
        canceladosJ : b.canceladosJ,
        saldoRestoNaoProcessadosK : b.saldoRestoNaoProcessadosK,
        saltoTotalL : b.saltoTotalL
      ]
    }senao{
      mapaLinhas["INTRA_EXECUTIVO"].inscritosEmExerciciosAnterioresA += b.inscritosEmExerciciosAnterioresA
      mapaLinhas["INTRA_EXECUTIVO"].inscritosEm31DezembroB += b.inscritosEm31DezembroB
      mapaLinhas["INTRA_EXECUTIVO"].pagosC += b.pagosC
      mapaLinhas["INTRA_EXECUTIVO"].canceladosD += b.canceladosD
      mapaLinhas["INTRA_EXECUTIVO"].saldoRPProcessadosE += b.saldoRPProcessadosE
      mapaLinhas["INTRA_EXECUTIVO"].inscritosEmExerciciosAnterioresF += b.inscritosEmExerciciosAnterioresF
      mapaLinhas["INTRA_EXECUTIVO"].inscritosEm31DezembroG += b.inscritosEm31DezembroG
      mapaLinhas["INTRA_EXECUTIVO"].liquidadosH += b.liquidadosH
      mapaLinhas["INTRA_EXECUTIVO"].pagosI += b.pagosI
      mapaLinhas["INTRA_EXECUTIVO"].canceladosJ += b.canceladosJ
      mapaLinhas["INTRA_EXECUTIVO"].saldoRestoNaoProcessadosK += b.saldoRestoNaoProcessadosK
      mapaLinhas["INTRA_EXECUTIVO"].saltoTotalL += b.saltoTotalL
    }
  }
    
  se(b.tipoAdiministracaoPoder == "LEGISLATIVO" && b.ehIntra == "Z_INTRA"){
    se(!mapaLinhas["INTRA_LEGISLATIVO"]){
      mapaLinhas["INTRA_LEGISLATIVO"] = [
        inscritosEmExerciciosAnterioresA : b.inscritosEmExerciciosAnterioresA,
        inscritosEm31DezembroB : b.inscritosEm31DezembroB,
        pagosC : b.pagosC,
        canceladosD : b.canceladosD,
        saldoRPProcessadosE : b.saldoRPProcessadosE,
        inscritosEmExerciciosAnterioresF : b.inscritosEmExerciciosAnterioresF,
        inscritosEm31DezembroG : b.inscritosEm31DezembroG,
        liquidadosH : b.liquidadosH,
        pagosI : b.pagosI,
        canceladosJ : b.canceladosJ,
        saldoRestoNaoProcessadosK : b.saldoRestoNaoProcessadosK,
        saltoTotalL : b.saltoTotalL
      ]
    }senao{
      mapaLinhas["INTRA_LEGISLATIVO"].inscritosEmExerciciosAnterioresA += b.inscritosEmExerciciosAnterioresA
      mapaLinhas["INTRA_LEGISLATIVO"].inscritosEm31DezembroB += b.inscritosEm31DezembroB
      mapaLinhas["INTRA_LEGISLATIVO"].pagosC += b.pagosC
      mapaLinhas["INTRA_LEGISLATIVO"].canceladosD += b.canceladosD
      mapaLinhas["INTRA_LEGISLATIVO"].saldoRPProcessadosE += b.saldoRPProcessadosE
      mapaLinhas["INTRA_LEGISLATIVO"].inscritosEmExerciciosAnterioresF += b.inscritosEmExerciciosAnterioresF
      mapaLinhas["INTRA_LEGISLATIVO"].inscritosEm31DezembroG += b.inscritosEm31DezembroG
      mapaLinhas["INTRA_LEGISLATIVO"].liquidadosH += b.liquidadosH
      mapaLinhas["INTRA_LEGISLATIVO"].pagosI += b.pagosI
      mapaLinhas["INTRA_LEGISLATIVO"].canceladosJ += b.canceladosJ
      mapaLinhas["INTRA_LEGISLATIVO"].saldoRestoNaoProcessadosK += b.saldoRestoNaoProcessadosK
      mapaLinhas["INTRA_LEGISLATIVO"].saltoTotalL += b.saltoTotalL
    }
  }
    
  se(b.tipoAdiministracaoPoder == "EXECUTIVO" && b.ehIntra == "A_NAO_INTRA"){
    se(!mapaLinhas["NAO_INTRA_EXECUTIVO"]){
      mapaLinhas["NAO_INTRA_EXECUTIVO"] = [
        inscritosEmExerciciosAnterioresA : b.inscritosEmExerciciosAnterioresA,
        inscritosEm31DezembroB : b.inscritosEm31DezembroB,
        pagosC : b.pagosC,
        canceladosD : b.canceladosD,
        saldoRPProcessadosE : b.saldoRPProcessadosE,
        inscritosEmExerciciosAnterioresF : b.inscritosEmExerciciosAnterioresF,
        inscritosEm31DezembroG : b.inscritosEm31DezembroG,
        liquidadosH : b.liquidadosH,
        pagosI : b.pagosI,
        canceladosJ : b.canceladosJ,
        saldoRestoNaoProcessadosK : b.saldoRestoNaoProcessadosK,
        saltoTotalL : b.saltoTotalL
      ]
    }senao{
      mapaLinhas["NAO_INTRA_EXECUTIVO"].inscritosEmExerciciosAnterioresA += b.inscritosEmExerciciosAnterioresA
      mapaLinhas["NAO_INTRA_EXECUTIVO"].inscritosEm31DezembroB += b.inscritosEm31DezembroB
      mapaLinhas["NAO_INTRA_EXECUTIVO"].pagosC += b.pagosC
      mapaLinhas["NAO_INTRA_EXECUTIVO"].canceladosD += b.canceladosD
      mapaLinhas["NAO_INTRA_EXECUTIVO"].saldoRPProcessadosE += b.saldoRPProcessadosE
      mapaLinhas["NAO_INTRA_EXECUTIVO"].inscritosEmExerciciosAnterioresF += b.inscritosEmExerciciosAnterioresF
      mapaLinhas["NAO_INTRA_EXECUTIVO"].inscritosEm31DezembroG += b.inscritosEm31DezembroG
      mapaLinhas["NAO_INTRA_EXECUTIVO"].liquidadosH += b.liquidadosH
      mapaLinhas["NAO_INTRA_EXECUTIVO"].pagosI += b.pagosI
      mapaLinhas["NAO_INTRA_EXECUTIVO"].canceladosJ += b.canceladosJ
      mapaLinhas["NAO_INTRA_EXECUTIVO"].saldoRestoNaoProcessadosK += b.saldoRestoNaoProcessadosK
      mapaLinhas["NAO_INTRA_EXECUTIVO"].saltoTotalL += b.saltoTotalL
    }
  }
  
  se(b.tipoAdiministracaoPoder == "LEGISLATIVO" && b.ehIntra == "A_NAO_INTRA"){
    se(!mapaLinhas["NAO_INTRA_LEGISLATIVO"]){
      mapaLinhas["NAO_INTRA_LEGISLATIVO"] = [
        inscritosEmExerciciosAnterioresA : b.inscritosEmExerciciosAnterioresA,
        inscritosEm31DezembroB : b.inscritosEm31DezembroB,
        pagosC : b.pagosC,
        canceladosD : b.canceladosD,
        saldoRPProcessadosE : b.saldoRPProcessadosE,
        inscritosEmExerciciosAnterioresF : b.inscritosEmExerciciosAnterioresF,
        inscritosEm31DezembroG : b.inscritosEm31DezembroG,
        liquidadosH : b.liquidadosH,
        pagosI : b.pagosI,
        canceladosJ : b.canceladosJ,
        saldoRestoNaoProcessadosK : b.saldoRestoNaoProcessadosK,
        saltoTotalL : b.saltoTotalL
      ]
    }senao{
      mapaLinhas["NAO_INTRA_LEGISLATIVO"].inscritosEmExerciciosAnterioresA += b.inscritosEmExerciciosAnterioresA
      mapaLinhas["NAO_INTRA_LEGISLATIVO"].inscritosEm31DezembroB += b.inscritosEm31DezembroB
      mapaLinhas["NAO_INTRA_LEGISLATIVO"].pagosC += b.pagosC
      mapaLinhas["NAO_INTRA_LEGISLATIVO"].canceladosD += b.canceladosD
      mapaLinhas["NAO_INTRA_LEGISLATIVO"].saldoRPProcessadosE += b.saldoRPProcessadosE
      mapaLinhas["NAO_INTRA_LEGISLATIVO"].inscritosEmExerciciosAnterioresF += b.inscritosEmExerciciosAnterioresF
      mapaLinhas["NAO_INTRA_LEGISLATIVO"].inscritosEm31DezembroG += b.inscritosEm31DezembroG
      mapaLinhas["NAO_INTRA_LEGISLATIVO"].liquidadosH += b.liquidadosH
      mapaLinhas["NAO_INTRA_LEGISLATIVO"].pagosI += b.pagosI
      mapaLinhas["NAO_INTRA_LEGISLATIVO"].canceladosJ += b.canceladosJ
      mapaLinhas["NAO_INTRA_LEGISLATIVO"].saldoRestoNaoProcessadosK += b.saldoRestoNaoProcessadosK
      mapaLinhas["NAO_INTRA_LEGISLATIVO"].saltoTotalL += b.saltoTotalL
    }
  }
}

fonte.inserirLinha(
  //RESTOS A PAGAR (EXCETO INTRA-ORÇAMENTÁRIOS) (I)
  //PODER EXECUTIVO
  intra_exec_inscritosEmExerciciosAnterioresA: mapaLinhas["INTRA_EXECUTIVO"]?.inscritosEmExerciciosAnterioresA?:0,
  intra_exec_inscritosEm31DezembroB: mapaLinhas["INTRA_EXECUTIVO"]?.inscritosEm31DezembroB?:0,
  intra_exec_pagosC: mapaLinhas["INTRA_EXECUTIVO"]?.pagosC?:0,
  intra_exec_canceladosD: mapaLinhas["INTRA_EXECUTIVO"]?.canceladosD?:0,
  intra_exec_saldoRPProcessadosE: mapaLinhas["INTRA_EXECUTIVO"]?.saldoRPProcessadosE?:0,
  intra_exec_inscritosEmExerciciosAnterioresF: mapaLinhas["INTRA_EXECUTIVO"]?.inscritosEmExerciciosAnterioresF?:0,
  intra_exec_inscritosEm31DezembroG: mapaLinhas["INTRA_EXECUTIVO"]?.inscritosEm31DezembroG?:0,
  intra_exec_liquidadosH: mapaLinhas["INTRA_EXECUTIVO"]?.liquidadosH?:0,
  intra_exec_pagosI: mapaLinhas["INTRA_EXECUTIVO"]?.pagosI?:0,
  intra_exec_canceladosJ: mapaLinhas["INTRA_EXECUTIVO"]?.canceladosJ?:0,
  intra_exec_saldoRestoNaoProcessadosK: mapaLinhas["INTRA_EXECUTIVO"]?.saldoRestoNaoProcessadosK?:0,
  intra_exec_saltoTotalL: mapaLinhas["INTRA_EXECUTIVO"]?.saltoTotalL?:0,
  //PODER LEGISLATIVO
  intra_legi_inscritosEmExerciciosAnterioresA: mapaLinhas["INTRA_LEGISLATIVO"]?.inscritosEmExerciciosAnterioresA?:0,
  intra_legi_inscritosEm31DezembroB: mapaLinhas["INTRA_LEGISLATIVO"]?.inscritosEm31DezembroB?:0,
  intra_legi_pagosC: mapaLinhas["INTRA_LEGISLATIVO"]?.pagosC?:0,
  intra_legi_canceladosD: mapaLinhas["INTRA_LEGISLATIVO"]?.canceladosD?:0,
  intra_legi_saldoRPProcessadosE: mapaLinhas["INTRA_LEGISLATIVO"]?.saldoRPProcessadosE?:0,
  intra_legi_inscritosEmExerciciosAnterioresF: mapaLinhas["INTRA_LEGISLATIVO"]?.inscritosEmExerciciosAnterioresF?:0,
  intra_legi_inscritosEm31DezembroG: mapaLinhas["INTRA_LEGISLATIVO"]?.inscritosEm31DezembroG?:0,
  intra_legi_liquidadosH: mapaLinhas["INTRA_LEGISLATIVO"]?.liquidadosH?:0,
  intra_legi_pagosI: mapaLinhas["INTRA_LEGISLATIVO"]?.pagosI?:0,
  intra_legi_canceladosJ: mapaLinhas["INTRA_LEGISLATIVO"]?.canceladosJ?:0,
  intra_legi_saldoRestoNaoProcessadosK: mapaLinhas["INTRA_LEGISLATIVO"]?.saldoRestoNaoProcessadosK?:0,
  intra_legi_saltoTotalL: mapaLinhas["INTRA_LEGISLATIVO"]?.saltoTotalL?:0,
  
  //RESTOS A PAGAR (INTRA-ORÇAMENTÁRIOS) (II)
  //PODER EXECUTIVO
  nao_intra_exec_inscritosEmExerciciosAnterioresA: mapaLinhas["NAO_INTRA_EXECUTIVO"]?.inscritosEmExerciciosAnterioresA?:0,
  nao_intra_exec_inscritosEm31DezembroB: mapaLinhas["NAO_INTRA_EXECUTIVO"]?.inscritosEm31DezembroB?:0,
  nao_intra_exec_pagosC: mapaLinhas["NAO_INTRA_EXECUTIVO"]?.pagosC?:0,
  nao_intra_exec_canceladosD: mapaLinhas["NAO_INTRA_EXECUTIVO"]?.canceladosD?:0,
  nao_intra_exec_saldoRPProcessadosE: mapaLinhas["NAO_INTRA_EXECUTIVO"]?.saldoRPProcessadosE?:0,
  nao_intra_exec_inscritosEmExerciciosAnterioresF: mapaLinhas["NAO_INTRA_EXECUTIVO"]?.inscritosEmExerciciosAnterioresF?:0,
  nao_intra_exec_inscritosEm31DezembroG: mapaLinhas["NAO_INTRA_EXECUTIVO"]?.inscritosEm31DezembroG?:0,
  nao_intra_exec_liquidadosH: mapaLinhas["NAO_INTRA_EXECUTIVO"]?.liquidadosH?:0,
  nao_intra_exec_pagosI: mapaLinhas["NAO_INTRA_EXECUTIVO"]?.pagosI?:0,
  nao_intra_exec_canceladosJ: mapaLinhas["NAO_INTRA_EXECUTIVO"]?.canceladosJ?:0,
  nao_intra_exec_saldoRestoNaoProcessadosK: mapaLinhas["NAO_INTRA_EXECUTIVO"]?.saldoRestoNaoProcessadosK?:0,
  nao_intra_exec_saltoTotalL: mapaLinhas["NAO_INTRA_EXECUTIVO"]?.saltoTotalL?:0,
  //PODER LEGISLATIVO
  nao_intra_legi_inscritosEmExerciciosAnterioresA: mapaLinhas["NAO_INTRA_LEGISLATIVO"]?.inscritosEmExerciciosAnterioresA?:0,
  nao_intra_legi_inscritosEm31DezembroB: mapaLinhas["NAO_INTRA_LEGISLATIVO"]?.inscritosEm31DezembroB?:0,
  nao_intra_legi_pagosC: mapaLinhas["NAO_INTRA_LEGISLATIVO"]?.pagosC?:0,
  nao_intra_legi_canceladosD: mapaLinhas["NAO_INTRA_LEGISLATIVO"]?.canceladosD?:0,
  nao_intra_legi_saldoRPProcessadosE: mapaLinhas["NAO_INTRA_LEGISLATIVO"]?.saldoRPProcessadosE?:0,
  nao_intra_legi_inscritosEmExerciciosAnterioresF: mapaLinhas["NAO_INTRA_LEGISLATIVO"]?.inscritosEmExerciciosAnterioresF?:0,
  nao_intra_legi_inscritosEm31DezembroG: mapaLinhas["NAO_INTRA_LEGISLATIVO"]?.inscritosEm31DezembroG?:0,
  nao_intra_legi_liquidadosH: mapaLinhas["NAO_INTRA_LEGISLATIVO"]?.liquidadosH?:0,
  nao_intra_legi_pagosI: mapaLinhas["NAO_INTRA_LEGISLATIVO"]?.pagosI?:0,
  nao_intra_legi_canceladosJ: mapaLinhas["NAO_INTRA_LEGISLATIVO"]?.canceladosJ?:0,
  nao_intra_legi_saldoRestoNaoProcessadosK: mapaLinhas["NAO_INTRA_LEGISLATIVO"]?.saldoRestoNaoProcessadosK?:0,
  nao_intra_legi_saltoTotalL: mapaLinhas["NAO_INTRA_LEGISLATIVO"]?.saltoTotalL?:0
)

retornar fonte;

/*
	PRECISO TESTAR COM O DANIEL COMO QUE LISTAS DINÂMICAS SE COMPORTAM NA IMPORTAÇÃO
*/
/*
	EXISTEM 4 DEFEITOS QUE JÁ VEM DESDE DO ORIGINAL:
	- Está sendo totalizado no final mesmo por linhas que nem aparecem
	- Está sendo agrupado por organograma no jasper, mas os valores não são totalizados por organograma
		- Em porto real o organograma "FUNDO MUNICIPAL DE CONTROLE AMBIENTAL" vem 2 vezes e a segunda vez dele não é mostrada, mas conta para o totalizador
	- Por algum motivo o componente trás em porto real 2 linhas em branco, elas não aparecem em tela mas contam nos totalizadores
	- if(b.ehIntra == "A_NAO_INTRA"){
		existeIntra = "true";
	} - era pra ser existeNaoIntra = "true" => isto faz com que a linha extra zerada no NaoIntra sempre vá para o relatório, mas ela não aparece só serve para fazer
		o agrupador de não intra aparecer, já que existe um print when expression para não mostrar o grupo de organograma quando descricaoOrganograma for ""
*/