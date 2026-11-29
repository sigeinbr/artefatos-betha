/*
 *  HISTÓRICO DE ATUALIZAÇÕES
 *    - FRSSC-91082
 *    - FRSSC-106881
 */

/***********************************************************************
 Parâmetros
***********************************************************************/
p_consolidado = parametros.p_consolidado?.valor?:nulo;
p_entidades = parametros.p_entidades?.valor?:nulo;
p_exercicio = parametros.p_exercicio?.valor?:nulo;
p_recursos = parametros.p_recursos?.valor?:nulo;
p_especificacaoTce = parametros.p_especificacaoTce?.selecionados?.valor?:nulo;
p_mes_inicio = "1"; //parametros.p_mes_inicio?.valor?:nulo;
p_mes_fim = parametros.p_mes_fim?.valor?:nulo;
p_tipo_recurso = parametros.p_tipo_recurso?.valor?:nulo;
chaves = [];

mapaBalanceteDespesa = [:];
mapaBalanceteReceita = [:];

se(p_entidades) { 
  p_entidades = p_entidades.expressao(~/[\[\]]/).substituirPor(""); 
}

se(p_recursos) { 
  p_recursos = p_recursos.expressao(~/[\[\]]/).substituirPor(""); 
}

se(p_tipo_recurso == "TODOS"){
  p_tipo_recurso = nulo;
}

se(p_mes_inicio) { p_mes_inicio = Numeros.numero(p_mes_inicio); }
se(p_mes_fim) { p_mes_fim = Numeros.numero(p_mes_fim); }

se(p_mes_inicio && p_mes_fim) {
  se(p_mes_inicio > p_mes_fim) {
  aux = p_mes_inicio;
    p_mes_inicio = p_mes_fim;
    p_mes_fim = aux;
  }
}
/***********************************************************************
 Funções Auxiliares
***********************************************************************/
verificaValoresTransfRecurso = { idRecurso, idEntidades, exercicio, mes->  
  dataInicio = Datas.data(exercicio, mes, 1).format("yyyy-MM-dd");
  dataFim = (Datas.data(exercicio, mes + 1, 1) - 1.dia()).format("yyyy-MM-dd");
  totalConc = 0.0;
  totalRec = 0.0;
  
  critConcedidos = "exercicio.ano = $p_exercicio";
  critRecebidos = "exercicio.ano = $p_exercicio";  

  se(idRecurso){
    critConcedidos += " and recursoOrigem.id in ($idRecurso)";    
    critRecebidos += " and recursoDestino.id in ($idRecurso)";
  }
  
  se(dataInicio){
    critConcedidos += " and data >= $dataInicio";
    critRecebidos += " and data >= $dataInicio";
  }

  se(dataFim){
    critConcedidos += " and data <= $dataFim";
    critRecebidos += " and data <= $dataFim";
  }
  
  tentar{
    fonteAjustesRecursos = Dados.contabilidade.v1.ajustesRecursos.busca(criterio: critConcedidos, campos: "valor");
    percorrer(fonteAjustesRecursos){ transfCon -> totalConc += transfCon.valor; }    
  } tratar {
    imprimir "Erro ao gerar valores de recursos concebidos. P: [$idRecurso, $idEntidades, $exercicio, $mes]";  
  }

  tentar {
    fonteAjustesRecursos = Dados.contabilidade.v1.ajustesRecursos.busca(criterio: critRecebidos, campos: "valor");
    percorrer(fonteAjustesRecursos){ transfRec -> totalRec += transfRec.valor; }    
  } tratar {
    imprimir "Erro ao gerar valores de recursos recebidos. P: [$idRecurso, $idEntidades, $exercicio, $mes]";  
  }
  
  r = [concedido: totalConc, recebido: totalRec];
  retornar r;
}

// Atualmente, as fontes de balancete não trazem o valor mensal do recurso pois essa funcionalidade veio de uma atualização recente,
// portanto, foi criada essa lógica para buscar as informações das fontes cadastrais. Quando a fonte do balancete for atualizada,
// é recomendável editar a lógica pois a busca cadastral gera custo de tempo de execução. (kaio.stricker)
getProgramacaoMensalRecurso = { in_Tipo, in_Mes, in_idRecDesp, in_idRecurso ->
  r = 0.00;  
  se(in_Tipo == "RECEITA"){
    tentar {
      critProgRec = "receita.id = $in_idRecDesp and recurso.id = $in_idRecurso and cronogramaMensal.mes = $in_Mes";  
      dadosProgReceita = Dados.contabilidade.v1
        .programacaoFinanceiraReceitaLoa
        .busca(criterio: critProgRec, campos: "cronogramaMensal.valorMensal")
        .first();
      r = dadosProgDespesa.cronogramaMensal.valorMensal; 
    } tratar {
      imprimir "Erro ao buscar valores da fonte 'programacaoFinanceiraReceitaLoa' com o critério '$critProgRec'. [$excecao]";
    } 
  } senao {
    tentar {
      critProgDesp = "despesa.id = $in_idRecDesp and recurso.id = $in_idRecurso and cronogramaMensal.mes = 'JANUARY'";   
      dadosProgDespesa = Dados.contabilidade.v1
        .programacaoFinanceiraDespesaLoa
        .busca(criterio: critProgDesp, campos: "cronogramaMensal.valorMensal")
        .first();
      r = dadosProgDespesa.cronogramaMensal.valorMensal; 
    } tratar {
      imprimir "Erro ao buscar valores da fonte 'programacaoFinanceiraDespesaLoa' com o critério '$critProgDesp'. [$excecao]";
    }
  }  
  retornar r;
}

traduzirMesParaNumero = { in_Mes ->
  r = 0;
  switch(in_Mes) {
    case 'JANUARY': r = 1; break;
    case 'FEBRUARY': r = 2; break;
    case 'MARCH': r = 3; break;
    case 'APRIL': r = 4; break;
    case 'MAY': r = 5; break;
    case 'JUNE': r = 6; break;
    case 'JULY': r = 7; break;
    case 'AUGUST': r = 8; break;
    case 'SEPTEMBER': r = 9; break;
    case 'OCTOBER': r = 10; break;
    case 'NOVEMBER': r = 11; break;
    case 'DECEMBER': r = 12; break;
  }
  retornar Long.valueOf(r);
}

gerarMapaDadosReceitaMensal = { in_exercicio, in_idRecursos ->    
  // Gera mapa dados Receita
  tentar {
    critProgRec = "receita.loa.exercicio.ano = $in_exercicio";   
    se(in_idRecursos){
      critProgRec += " and recurso.id in ($in_idRecursos)";
    }
    se(p_entidades){
      critProgRec += " and receita.entidade.id in ($p_entidades)";
    }   

    imprimir "critProgRec: $critProgRec"
    dadosProgReceita = Dados.contabilidade.v1
      .programacaoFinanceiraReceitaLoa
      .busca(criterio: critProgRec, campos: "cronogramaMensal(recurso(id, numero, descricao), mes, valorMensal), receita.entidade.nome",  ordenacao: "cronogramaMensal.mes asc");    
    percorrer(dadosProgReceita){ progRec ->
      grupo = [
        recursoId: progRec.cronogramaMensal.recurso.id,
        mes: traduzirMesParaNumero(progRec.cronogramaMensal.mes)
      ];       
      se(mapaBalanceteReceita[grupo]) {
         mapaBalanceteReceita[grupo].receitaOrcada += progRec.cronogramaMensal.valorMensal;
       } senao {
         mapaBalanceteReceita[grupo] = [
          nomeEntidade: progRec.receita.entidade.nome,       
          recursoId: progRec.cronogramaMensal.recurso.id,       
          recursoNumero: progRec.cronogramaMensal.recurso.numero,
          recursoDesc: progRec.cronogramaMensal.recurso.descricao,
          receitaOrcada: progRec.cronogramaMensal.valorMensal,
          receitaArrecadada: 0.0,
          despesaOrcada: 0.0,
          despesaAtualizada: 0.0,
          valorEmpenhado: 0.0,
          valorLiquidado: 0.0,
          valorPago: 0.0,
          valorTransfConc: 0.0,
          valorTransfRec: 0.0
        ];      
      }  
    } 
  } tratar {
    imprimir "Erro ao gerar programação mensal da receita por recurso. [$excecao]";    
  } 
  // Gera mapa dados Despesa
  tentar {
    critProgDesp = "despesa.loa.exercicio.ano = $in_exercicio";   
    se(in_idRecursos){
      critProgDesp += " and recurso.id in ($in_idRecursos)";
    }
    se(p_entidades){
      critProgDesp += " and despesa.entidade.id in ($p_entidades)";
    }       
    dadosProgDespesa = Dados.contabilidade.v1
      .programacaoFinanceiraDespesaLoa
      .busca(criterio: critProgDesp, campos: "cronogramaMensal(recurso(id, numero, descricao), mes, valorMensal), despesa.entidade.nome",  ordenacao: "cronogramaMensal.mes asc");    
    percorrer(dadosProgDespesa){ progDesp ->
       grupo = [
         recursoId: progDesp.cronogramaMensal.recurso.id,
         mes: traduzirMesParaNumero(progDesp.cronogramaMensal.mes)
       ];      
      se(mapaBalanceteDespesa[grupo]){
        mapaBalanceteDespesa[grupo].despesaOrcada += progDesp.cronogramaMensal?.valorMensal?:0.0;         
      } senao {
        mapaBalanceteDespesa[grupo] = [
          nomeEntidade: progDesp.despesa.entidade.nome,
          recursoId: progDesp.cronogramaMensal.recurso.id,
          recursoNumero: progDesp.cronogramaMensal.recurso.numero,
          recursoDesc: progDesp.cronogramaMensal.recurso.descricao,
          receitaOrcada: 0.0,
          receitaArrecadada: 0.0,
          despesaOrcada: progDesp.cronogramaMensal?.valorMensal?:0.0,
          despesaAtualizada: 0.0,
          valorEmpenhado: 0.0,
          valorLiquidado: 0.0,
          valorPago: 0.0,
          valorTransfRec: 0.0,
          valorTransfConc: 0.0
       ];         
      }
    }
  } tratar {
    imprimir "Erro ao gerar programação mensal da despesa por recurso. [$excecao]";
  }
}

// Obter valor de retenções do ISS - Retido - Prestadores para inserir como arrecadação on recurso 0.1.00.0080
obtemValorRetencoesISS = { in_Entidade, in_Exercicio, in_MesIni, in_MesFim -> 
  dataInicio = Datas.data(in_Exercicio, in_MesIni, 1).format("yyyy-MM-dd");
  dataFim = (Datas.data(in_Exercicio, in_MesFim + 1, 1) - 1.dia()).format("yyyy-MM-dd");
  classificacoesConsideradas = ['ISS - Retido - Prestadores'];
  critDE = "entidade.id in ($in_Entidade) and exercicio.ano = $in_Exercicio and despesaExtra.data >= $dataInicio and despesaExtra.data <= $dataFim";
  camposDE = "valor, retencao(descricao), despesaExtra(data, paga)";
  r = 0.0;
  tentar {
    dadosDE = Dados.contabilidade.v1
      .classificacoesDespesasExtras
      .busca(criterio: critDE, campos: camposDE);
    percorrer (dadosDE) { dE ->
      //se(!dE.despesaExtra.paga) { continuar(); }
      se(dE.retencao.descricao in classificacoesConsideradas){
        r += dE.valor;
      }
    }  
  } tratar {
    imprimir "Erro ao executarbusca na fonte 'classificacoesDespesasExtras' com o critério '$critDE'. [$excecao] ";
  }
  retornar r;
}

// Verifica o saldo financeiro dos recursos das contas bancárias
verificaSaldoRecurso = { args ->
  out_dados = [saldoAnterior: 0.0, saldoAtual: 0.0];
  tentar {
    in_numeroRecurso = args.numeroRecurso;
    in_idEntidade = args.idEntidades;
    in_data = (args.mes == 12)
      ? Datas.data(p_exercicio, 12, 31).format("yyyy-MM-dd")
      : (Datas.data(p_exercicio, (args.mes + 1), 1) - 1.dia).format("yyyy-MM-dd");
    in_dataInicial = Datas.data(p_exercicio, args.mes, 1).format("yyyy-MM-dd");   
    // Datas.data(p_exercicio, (args.data + 1), 1) - 1.dia)
    critSaldos = "recurso.numero = '$in_numeroRecurso'";
    se(in_idEntidade != ""){
      critSaldos += "contaBancariaEntidade.id in (${in_idEntidade})";
    }
    dadosRecursoSaldoInicial = Dados.contabilidade.v1
    .saldoBancario.recurso
    .busca(criterio: critSaldos, 
           parametros: [dataInicial: in_dataInicial, dataFinal: in_data],
           campos: "saldoAnterior, saldoAtual")  
    percorrer (dadosRecursoSaldoInicial) { itemSaldo ->
      out_dados.saldoAnterior += itemSaldo.saldoAnterior;
      out_dados.saldoAtual += itemSaldo.saldoAtual;
    }
  } tratar {
    imprimir "Falha ao executar função 'verificaSaldoRecurso'. [$excecao]";
  }
  retornar out_dados;
}

/***********************************************************************
 Parâmetros
***********************************************************************/
oDados = [:];

esquema = [
  nomeEntidade: Esquema.caracter,
  recursoNumero: Esquema.caracter,
  recursoDesc: Esquema.caracter,
  receitaOrcada: Esquema.numero,
  receitaArrecadada: Esquema.numero,
  despesaOrcada: Esquema.numero,
  despesaAtualizada: Esquema.numero,
  valorEmpenhado: Esquema.numero,
  valorLiquidado: Esquema.numero,
  valorPago: Esquema.numero,
  valorTransfRec: Esquema.numero,
  valorTransfConc: Esquema.numero,
  valorFinanceiroAbertura: Esquema.numero,
  valorFinanceiroAtual: Esquema.numero,
  mes: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

/* ALIMENTA DADOS DE ORÇAMENTO MENSAL DO RECURSO */

// O cronograma mensal por recurso foi implementado somente a partir da LOA 2020, então se o relatório
// for emitido para um periodo anterior a isso, a lógica trará os valores incorretamente.
se(p_exercicio >= 2020){
  gerarMapaDadosReceitaMensal(p_exercicio, p_recursos)
}

/***********************************************************************
 Critérios Balancete Despesa
***********************************************************************/
// Insere critério do exercicio
crit = "exercicio.ano = $p_exercicio";

// Se existir, insere critério das entidades
se(p_entidades) {
  crit += " and entidade.id in ($p_entidades)";
}

// Se existir, insere critério dos recursos
se(p_recursos) {
  crit += " and recurso.id in ($p_recursos)";
}

// Se existir, insere critério do mes inicio
se(p_mes_inicio){
  crit += " and mes >= $p_mes_inicio";
}

// Se existir, insere critério do mes fim
se(p_mes_fim){
  crit += " and mes <= $p_mes_fim";
}

se(p_especificacaoTce){
 crit += " and (";
 percorrer(p_especificacaoTce){ item ->  
   n = item;
   se(indice == 0){
 	crit += "recurso.numero like '__$n%'";          
   } senao {
 	crit += " or recurso.numero like '__$n%'";          
   }
 }
 crit += ")";  
}


/***********************************************************************
 Campos Balancete Despesa
***********************************************************************/
campos = "recurso(id, numero, descricao, tipo)"
campos += ", mes, valorPrevisto, valorAlteracao, valorEmpenhado, valorLiquidado, valorPago"
campos += ", entidade(id, nome), despesa.id";

/***********************************************************************
 Busca Balancete Despesa
***********************************************************************/
percorrer(Dados.contabilidade.v1.movimentacaoBalanceteMensalDespesa.busca(criterio: crit, campos: campos)){ item ->
  se(p_tipo_recurso){
      se(item.recurso.tipo != p_tipo_recurso) { continuar(); }
  }
    grupo = [
        recursoId: item.recurso.id,
        mes: item.mes?:0.0
    ];
   se(mapaBalanceteDespesa[grupo]) {
     mapaBalanceteDespesa[grupo] = [
        nomeEntidade: item.entidade.nome?:"",
        recursoId: item.recurso.id,
        recursoNumero: item.recurso.numero?:"",
        recursoDesc: item.recurso.descricao?:"",
        receitaOrcada: 0.0,
        receitaArrecadada: 0.0,
        despesaOrcada: (p_exercicio >= 2020) ? mapaBalanceteDespesa[grupo].despesaOrcada : mapaBalanceteDespesa[grupo].despesaOrcada + item.valorPrevisto?:0.0,
        despesaAtualizada: mapaBalanceteDespesa[grupo].despesaAtualizada + item.valorAlteracao?:0.0,
        valorEmpenhado: mapaBalanceteDespesa[grupo].valorEmpenhado + item.valorEmpenhado?:0.0,
        valorLiquidado: mapaBalanceteDespesa[grupo].valorLiquidado + item.valorLiquidado?:0.0,
        valorPago: mapaBalanceteDespesa[grupo].valorPago + item.valorPago?:0.0,
        valorTransfRec: mapaBalanceteDespesa[grupo].valorTransfRec,
        valorTransfConc: mapaBalanceteDespesa[grupo].valorTransfConc
     ];   
   } senao {
  mapaBalanceteDespesa[grupo] = [
        nomeEntidade: item.entidade.nome?:"",
        recursoId: item.recurso.id,
        recursoNumero: item.recurso.numero?:"",
        recursoDesc: item.recurso.descricao?:"",
        receitaOrcada: (p_exercicio >= 2020) ? 0.0 : item.valorPrevisto?:0.0,
        receitaArrecadada: 0.0,
        despesaOrcada: item.valorPrevisto?:0.0,
        despesaAtualizada: item.valorAlteracao?:0.0,
        valorEmpenhado: item.valorEmpenhado?:0.0,
        valorLiquidado: item.valorLiquidado?:0.0,
        valorPago: item.valorPago?:0.0,
        valorTransfRec: 0.0,
        valorTransfConc: 0.0
     ];      
   }
}

objDados = [];

mapaBalanceteDespesa.each{ k, v ->
  objDados << [
    tipo: "D",
    nomeEntidade: v.nomeEntidade,
    recursoId: v.recursoId,
    recursoNumero: v.recursoNumero, 
    recursoDesc: v.recursoDesc, 
    mes: k.mes,
    receitaOrcada: v.receitaOrcada,
    receitaArrecadada: v.receitaArrecadada,
    despesaOrcada: v.despesaOrcada, 
    despesaAtualizada: v.despesaAtualizada,
    valorEmpenhado: v.valorEmpenhado,
    valorLiquidado: v.valorLiquidado,
    valorPago: v.valorPago,
    valorTransfRec: v.valorTransfRec,
    valorTransfConc: v.valorTransfConc  
  ]
}

/***********************************************************************
 Critérios Balancete Receita
***********************************************************************/
// Insere critério do exercicio
crit = "exercicio.ano = $p_exercicio";

// Se existir, insere critério das entidades
se(p_entidades) {
  crit += " and entidade.id in ($p_entidades)";
}

// Se existir, insere critério das entidades
se(p_recursos) {
  crit += " and recurso.id in ($p_recursos)";
}

// Se existir, insere critério do mes inicio
se(p_mes_inicio){
  crit += " and mes >= $p_mes_inicio";
}

// Se existir, insere critério do mes fim
se(p_mes_fim){
  crit += " and mes <= $p_mes_fim";
}

se(p_especificacaoTce){
 crit += " and (";
 percorrer(p_especificacaoTce){ item ->  
   n = item;
   se(indice == 0){
 	crit += "recurso.numero like '__$n%'";          
   } senao {
 	crit += " or recurso.numero like '__$n%'";          
   }
 }
 crit += ")";  
}

/***********************************************************************
 Campos Balancete Receita
***********************************************************************/
campos = "recurso(id, numero, descricao, tipo)"
campos += ", entidade.nome";
campos += ", mes, valorPrevisto, valorAlteracao, valorRealizado"

/***********************************************************************
 Busca Balancete Receita
***********************************************************************/
percorrer(Dados.contabilidade.v1.movimentacaoBalanceteMensalReceita.busca(criterio: crit, campos: campos)){ item ->
   se(p_tipo_recurso){
      se(item.recurso.tipo != p_tipo_recurso) { continuar(); }
   } 
   grupo = [
    recursoId: item.recurso.id,
     mes: item.mes?:0.0
   ];
   se(mapaBalanceteReceita[grupo]) {
     mapaBalanceteReceita[grupo] = [       
        nomeEntidade: item.entidade.nome?:"",
        recursoId: item.recurso.id,
        recursoNumero: item.recurso.numero?:"",
        recursoDesc: item.recurso.descricao?:"",
        receitaOrcada: (p_exercicio >= 2020) ? mapaBalanceteReceita[grupo].receitaOrcada : (mapaBalanceteReceita[grupo].receitaOrcada + item.valorPrevisto),  
        receitaArrecadada: mapaBalanceteReceita[grupo].receitaArrecadada + item.valorRealizado?:0.0,
        despesaOrcada: 0.0,
        despesaAtualizada: 0.0,
        valorEmpenhado: 0.0,
        valorLiquidado: 0.0,
        valorPago: 0.0 ,
        valorTransfRec: mapaBalanceteReceita[grupo].valorTransfRec,
        valorTransfConc: mapaBalanceteReceita[grupo].valorTransfConc
     ];   
   } senao {
     mapaBalanceteReceita[grupo] = [
        nomeEntidade: item.entidade.nome?:"",       
        recursoId: item.recurso.id,       
        recursoNumero: item.recurso.numero?:"",
        recursoDesc: item.recurso.descricao?:"",
        receitaOrcada: item.valorPrevisto,
        receitaArrecadada: item.valorRealizado?:0.0,
        despesaOrcada: 0.0,
        despesaAtualizada: 0.0,
        valorEmpenhado: 0.0,
        valorLiquidado: 0.0,
        valorPago: 0.0,
        valorTransfConc: 0.0,
        valorTransfRec: 0.0
     ];      
   }
}

mapaBalanceteReceita.each{ k, v -> 
  objDados << [
    tipo: "R",
    nomeEntidade: v.nomeEntidade,
    recursoId: v.recursoId,
    recursoNumero: v.recursoNumero, 
    recursoDesc: v.recursoDesc, 
    mes: k.mes,
    receitaOrcada: v.receitaOrcada,
    receitaArrecadada: v.receitaArrecadada,
    despesaOrcada: v.despesaOrcada, 
    despesaAtualizada: v.despesaAtualizada,
    valorEmpenhado: v.valorEmpenhado,
    valorLiquidado: v.valorLiquidado,
    valorPago: v.valorPago,
    valorTransfRec: v.valorTransfRec,
    valorTransfConc: v.valorTransfConc
  ]
}

listaConciliacoes = [];

percorrer(objDados){ item ->
  se(true || listaConciliacoes.contains("" + item.mes + item.recursoId)) {
    valorConcedido = 0.0;
    valorRecebido = 0.0;
  } senao {
    valoresTransfRec = verificaValoresTransfRecurso(item.recursoId, "", p_exercicio, item.mes);   
    valorConcedido = valoresTransfRec.concedido;
    valorRecebido = valoresTransfRec.recebido;
    listaConciliacoes << "" + item.mes + item.recursoId;    
  }
  
  // Verifica os saldos financeiros
  se(item.tipo == "R"){
    saldosFinanceiros = verificaSaldoRecurso([idEntidades: p_entidades, numeroRecurso: item.recursoNumero, mes: item.mes]); 
    valorFinanceiroAbertura = saldosFinanceiros.saldoAnterior;
    valorFinanceiroAtual = saldosFinanceiros.saldoAtual;
  } senao {
    valorFinanceiroAbertura = 0.0
    valorFinanceiroAtual = 0.0
  }
 
  dados = [
    nomeEntidade: item.nomeEntidade,
    recursoNumero: item.recursoNumero, 
    recursoDesc: item.recursoDesc, 
    mes: item.mes,
    receitaOrcada: item.receitaOrcada,
    receitaArrecadada: item.receitaArrecadada,
    despesaOrcada: item.despesaOrcada, 
    despesaAtualizada: item.despesaAtualizada,
    valorEmpenhado: item.valorEmpenhado,
    valorLiquidado: item.valorLiquidado,
    valorPago: item.valorPago,
    valorTransfRec: valorRecebido,
    valorTransfConc: valorConcedido,
    valorFinanceiroAbertura: valorFinanceiroAbertura,
    valorFinanceiroAtual: valorFinanceiroAtual  
  ]
    
  //imprimir dados;
  fonte.inserirLinha(dados);
}

retornar fonte