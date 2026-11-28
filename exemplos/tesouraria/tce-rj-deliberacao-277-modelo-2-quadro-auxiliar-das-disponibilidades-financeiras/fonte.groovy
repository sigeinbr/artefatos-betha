
//DESENVOLVIDO POR NEEMIAS - 11/02/2019 V1
//Alteração Saldo Contabil e Saldo Ajustado - José Vitor - 12/06/2019
//Alterado por pedro.correa - 23/05/2025 - com base no ticket 52214 - adição de uma letra para identificar o tipo da conta e mudança da ordenação lá no jasper, para ordenar por banco, conta corrente, tipo da conta e tipo da aplicação


/*
AVISO: ESTE RELATÓRIO SÓ TRAZ CONTAS E APLICAÇÕES QUE SOFRERAM CONCILIAÇÃO
*/

esquema = [
  banco : Esquema.caracter,
  contaBancaria : Esquema.caracter,
  saldoExtrato : Esquema.numero,
  
  debitosExercAnt : Esquema.numero,
  debitosExercAtual : Esquema.numero,
  creditosExercAnt : Esquema.numero,
  creditosExerAtual : Esquema.numero,
  saldoContabil : Esquema.numero,
  dataFinal : Esquema.caracter,
  
  especieSaldoExtrato : Esquema.numero,
  totalEspecie : Esquema.numero,
  
  nomeTesoureiro : Esquema.caracter,
  matriculaTesoureiro : Esquema.caracter,
  nomeContabil : Esquema.caracter,
  matriculaContabil : Esquema.caracter,
  crcContabil : Esquema.caracter,
  tipoConta : Esquema.caracter,
  tipoAplicacao : Esquema.caracter
]
fonte = Dados.dinamico.v2.novo(esquema);

/*PARAMETROS*/
mes = parametros.mes.valor;
exercicio = parametros.exercicio.selecionado.valor;
exercicio = Dados.contabilidade.v1.loa.busca(criterio: "id = $exercicio", campos: "exercicio.ano", primeiro:true).exercicio?.ano?:0;
entidade  = parametros.entidade.selecionado?.valor?:"";
entidade = entidade.expressao(~/[\[\]]/).substituirPor("");
tesoureiro = parametros.ass_tesoureiro?.valor?:0;
contador = parametros.ass_contador?.valor?:0;
contas = parametros.contas?.valor?:"";
contas = (""+contas).expressao(~/[\[\]]/).substituirPor("");

data_inicial = Datas.data(exercicio, mes, 1);
data_final = Datas.adicionaDias(Datas.adicionaMeses(data_inicial, 1),-1);

dataFinalFormatada = data_final.formatar("dd/MM/yyyy");

data_final = data_final.formatar("yyyy-MM-dd");
data_inicial = data_inicial.formatar("yyyy-MM-dd");

imprimir "Data inicial: $data_inicial; Data final: $data_final";

/*FONTE PENDENCIAS CONCILIACAO*/
mapaPendencias = [:];
camposPendencias = "conciliacaoBancaria.id, data, valor, tipoMovimentacao.tipoMovimentacaoConciliacaoBancaria.tipo";
criterioPendencias = "conciliacaoBancaria.dataInicial >= $data_inicial and conciliacaoBancaria.dataFinal <= $data_final ";
se(entidade != ""){
  criterioPendencias += " and entidade.id in ($entidade) ";
}
se(contas != ""){
  criterioPendencias += " and conciliacaoBancaria.contaBancariaEntidade.id in ($contas) ";
}
ordenacaoPendencias = "entidade.id, conciliacaoBancaria.dataFechamento, conciliacaoBancaria.contaBancariaEntidade.conta.numero";
imprimir "CriterioPendencias: $criterioPendencias"
dadosPendencias = Dados.contabilidade.v1.conciliacoesBancariasPendencias;
dadosPendencias = dadosPendencias.busca(campos: camposPendencias, criterio: criterioPendencias, ordenacao: ordenacaoPendencias);

percorrer(dadosPendencias){ p->
  tipo = p.tipoMovimentacao.tipoMovimentacaoConciliacaoBancaria.tipo;
  chave = [
    id : p.conciliacaoBancaria.id
  ]
  
  se(tipo == "ENTRADA_NAO_CONSIDERADA_BANCO" || tipo == "SAIDA_NAO_CONSIDERADA_CONTABILIDADE"){ /*DEBITOS*/ 
    se(mapaPendencias[chave]){
      mapaPendencias[chave].valor += p.valor;
      mapaPendencias[chave].debitosExercAnt += p.data < Datas.data(exercicio,1,1) ? p.valor : 0.0;
      mapaPendencias[chave].debitosExercAtual += p.data >= Datas.data(exercicio,1,1) ? p.valor : 0.0;
    }senao{
      mapaPendencias[chave] = [ 
        data : p.data,
        valor : p.valor,
        debitosExercAnt : p.data < Datas.data(exercicio,1,1) ? p.valor : 0.0,
        debitosExercAtual : p.data >= Datas.data(exercicio,1,1) ? p.valor : 0.0,
        creditosExercAnt : 0.0,
        creditosExerAtual : 0.0 
      ]
    }
  }
  se(tipo == "ENTRADA_NAO_CONSIDERADA_CONTABILIDADE" || tipo == "SAIDA_NAO_CONSIDERADA_BANCO"){  /*CREDITOS*/  
    se(mapaPendencias[chave]){
      mapaPendencias[chave].valor -=p.valor;
      mapaPendencias[chave].creditosExercAnt += p.data < Datas.data(exercicio,1,1) ? p.valor : 0.0
      mapaPendencias[chave].creditosExerAtual += p.data >= Datas.data(exercicio,1,1) ? p.valor : 0.0
    }senao {
      mapaPendencias[chave] = [ 
        data : p.data, 
        valor : -p.valor,  
        debitosExercAnt : 0.0,
        debitosExercAtual : 0.0,
        creditosExercAnt : p.data < Datas.data(exercicio,1,1) ? p.valor : 0.0,
        creditosExerAtual : p.data >= Datas.data(exercicio,1,1) ? p.valor : 0.0
      ]
    }
  }
  
}
imprimir "mapaPendencias: $mapaPendencias"


/*FONTE CONCILIACAO*/
campos  = "id, entidade.nome, exercicio.ano, contaBancariaEntidade.conta(banco.numeroBanco,banco.nome, numero, digito), ";
campos += "tipoSaldoExtrato, saldoExtrato, dataInicial, dataFinal, dataFechamento, tipoConta, tipoAplicacaoExercicio.tipoAplicacao.descricao";

criterio = "dataInicial >= $data_inicial and dataFinal <= $data_final";
se(entidade != ""){
  criterio += " and entidade.id in ($entidade)";
}
se(contas != ""){
  criterio += " and contaBancariaEntidade.id in ($contas)";
}
ordenacao = "entidade.id, dataFechamento, contaBancariaEntidade.conta.numero";
imprimir "criterio conciliacao: $criterio";

fonteConciliacao = Dados.contabilidade.v1.conciliacoesBancarias;
fonteConciliacao = fonteConciliacao.busca(campos: campos, criterio: criterio, ordenacao: ordenacao);

mapaConciliacao = [:];

/*ASSINATURAS RESPONSAVEIS*/

nomeTesoureiro = "";
matriculaTesoureiro = "";
nomeContabil = "";
matriculaContabil = "";
crcContabil = "";


fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
fonteTesoureiro = fonteResponsaveis.busca(campos:"nome,camposAdicionais.padrao.matricula", criterio:"id = $tesoureiro", primeiro:true);

nomeTesoureiro = fonteTesoureiro?.nome?:"";
matriculaTesoureiro = fonteTesoureiro?.camposAdicionais?.padrao?.matricula?:"";

fonteContador = fonteResponsaveis.busca(campos:"nome, registro,camposAdicionais.padrao.matricula", criterio:"id = $contador", primeiro:true);

nomeContabil = fonteContador?.nome?:"";
crcContabil = fonteContador?.registro?:"";
matriculaContabil = fonteContador.camposAdicionais?.padrao?.matricula?:"";

totalLinhas = 0;
percorrer(fonteConciliacao){ c ->
  totalLinhas++;
  //definindo tipo da conta
  tipoConta = ""
  switch(c.tipoConta){
    case "CORRENTE" : tipoConta = "1C"; break;
    case "POUPANCA" : tipoConta = "2A"; break;
    case "SALARIO" : tipoConta = "3S";  break;
  }
  
  tipoAplicacao = c.tipoAplicacaoExercicio.tipoAplicacao.descricao
  
  contaBancaria = c.contaBancariaEntidade.conta.numero + "-" + c.contaBancariaEntidade.conta.digito;
  banco = c.contaBancariaEntidade.conta.banco.numeroBanco+' - '+c.contaBancariaEntidade.conta.banco.nome;
  se(c.tipoSaldoExtrato == "POSITIVO"){
    saldoContabil = c.saldoExtrato;
    saldoExtrato = c.saldoExtrato;
  }senao{
    saldoContabil = c.saldoExtrato * -1;
    saldoExtrato = c.saldoExtrato * -1;
  }
  debitosExercAnt = 0.0;
  debitosExercAtual = 0.0;
  creditosExercAnt = 0.0;
  creditosExerAtual = 0.0;
  
  totalEspecie = 0.0;
  
  mapaPendencias.each() { k,v ->
    se(k.id == c.id){
      saldoContabil = saldoContabil + v.debitosExercAnt + v.debitosExercAtual - v.creditosExercAnt - v.creditosExerAtual;
      debitosExercAnt += v.debitosExercAnt;
      debitosExercAtual += v.debitosExercAtual;
      creditosExercAnt += v.creditosExercAnt;
      creditosExerAtual += v.creditosExerAtual;
    }
  }
  imprimir "Pendencias: $saldoContabil; $saldoExtrato; $debitosExercAnt; $debitosExercAtual; $creditosExercAnt; $creditosExerAtual" 
  fonte.inserirLinha([
    banco : banco,
    contaBancaria : contaBancaria,
    saldoExtrato : saldoExtrato,
    
    debitosExercAnt : debitosExercAnt,
    debitosExercAtual : debitosExercAtual,
    creditosExercAnt : creditosExercAnt,
    creditosExerAtual : creditosExerAtual,
    saldoContabil : saldoContabil,
    dataFinal : dataFinalFormatada,
    
    totalEspecie : totalEspecie,
    
    nomeTesoureiro : nomeTesoureiro,
    matriculaTesoureiro : matriculaTesoureiro,
    nomeContabil : nomeContabil,
    matriculaContabil : matriculaContabil,
    crcContabil : crcContabil,
    tipoConta : tipoConta,
    tipoAplicacao : tipoConta == '2A' && tipoAplicacao ? " ($tipoAplicacao)" : ""
  ])
}

/*Caso o relatório nao tenha informacoes na fonte para mostrar assinaturas. - nao entra no NO_DATA do relatorio*/
se(totalLinhas == 0){
  fonte.inserirLinha([
    banco : "",
    contaBancaria : "",
    saldoExtrato : 0.0,
    
    debitosExercAnt : 0.0,
    debitosExercAtual : 0.0,
    creditosExercAnt : 0.0,
    creditosExerAtual : 0.0,
    saldoContabil : 0.0,
    dataFinal : dataFinalFormatada,
    
    totalEspecie : 0.0,
    
    nomeTesoureiro : nomeTesoureiro,
    matriculaTesoureiro : matriculaTesoureiro,
    nomeContabil : nomeContabil,
    matriculaContabil : matriculaContabil,
    crcContabil : crcContabil
  ])
  imprimir "Sem dados para gerar. Linha vazia gerada."
  imprimir "Data: $dataFinalFormatada; Nome Tesoureiro: $nomeTesoureiro; Matricula Tesoureiro: $matriculaTesoureiro; Nome Contabil: $nomeContabil; Matricula Contabil: $matriculaContabil; CRC: $crcContabil"
}

retornar fonte;