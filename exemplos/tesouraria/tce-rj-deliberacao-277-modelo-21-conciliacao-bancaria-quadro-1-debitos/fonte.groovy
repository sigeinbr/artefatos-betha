/*DESENVOLVIDO POR NEEMIAS - 19/02/2019*/
/*ALTERADO POR GABRIEL - 07/03/2019 - CI-61050 */
/*ADICIONADO PARAMETRO PARA CONTAS VAZIAS - GABRIEL - 18/09/2019 - CI-69366*/
/*Adicionado o campo banco para fazer a ordenação - 03/12/19 - CI-71978*/
/* Adicionado o campo banco número na fonte e exibição no relatório para as mudanças do TCE de 2019*/
/*Fazendo o campo de matricula vir com o valor da matrícula que está no campo adicional - ticket 65335 - 27/04/2026 - pedro.correa*/

esquema = [
  bancoNumero : Esquema.caracter,
  bancoNome : Esquema.caracter,
  
  contaBancaria: Esquema.caracter,
  dataFinal: Esquema.caracter, 
  
  nomeTesoureiro : Esquema.caracter,
  matriculaTesoureiro : Esquema.caracter,
  nomeContabil : Esquema.caracter,
  matriculaContabil : Esquema.caracter,
  crcContabil : Esquema.caracter,
  
  subTotalA:Esquema.numero,
  subTotalB:Esquema.numero,
  totalAB:Esquema.numero,
  
  exercicioAnt : Esquema.lista(
    Esquema.objeto([
      conta:Esquema.caracter,
      dataEvento: Esquema.caracter,
      numeroDocumento:Esquema.caracter,
      naturezaHistorico:Esquema.caracter,
      valor:Esquema.numero,
      notaExplicativa:Esquema.caracter,
      dataRegularizacao:Esquema.caracter
    ])
  ),
  exercicioAtual : Esquema.lista(
    Esquema.objeto([
      conta:Esquema.caracter,
      dataEvento: Esquema.caracter,
      numeroDocumento:Esquema.caracter,
      naturezaHistorico:Esquema.caracter,
      valor:Esquema.numero,
      notaExplicativa:Esquema.caracter,
      dataRegularizacao:Esquema.caracter
    ])
  )
]

fonte = Dados.dinamico.v2.novo(esquema)

/*PARAMETROS*/
mes = parametros.mes.valor;
exercicio = parametros.exercicio.selecionado.valor;
exercicio = Dados.contabilidade.v1.loa.busca(criterio: "id = $exercicio", campos: "exercicio.ano", primeiro:true).exercicio?.ano?:0;
entidade  = parametros.entidade.selecionado?.valor?:"";
entidade = entidade.expressao(~/[\[\]]/).substituirPor("");
tesoureiro = parametros.ass_tesoureiro?.selecionado?.valor?:0;
contador = parametros.ass_contador?.selecionado?.valor?:0;
contas = parametros.contas?.valor?:"";
contas = (""+contas).expressao(~/[\[\]]/).substituirPor("");
demonstrarVazias  = parametros.demonstrarVazias.selecionado?.valor?:"";

data_inicial = Datas.data(exercicio, mes, 1);
data_final = Datas.adicionaDias(Datas.adicionaMeses(data_inicial, 1),-1);

dataFinalFormatada = data_final.formatar("dd/MM/yyyy");

data_final = data_final.formatar("yyyy-MM-dd");
data_inicial = data_inicial.formatar("yyyy-MM-dd");

imprimir "Data inicial: $data_inicial; Data final: $data_final";

/*ASSINATURAS RESPONSAVEIS*/

nomeTesoureiro = "";
matriculaTesoureiro = "";
nomeContabil = "";
matriculaContabil = "";
crcContabil = "";


fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
fonteTesoureiro = fonteResponsaveis.busca(campos:"nome, registro, camposAdicionais.padrao(matricula)", criterio:"id = $tesoureiro", primeiro:true);
matriculaTesoureiro = fonteTesoureiro.camposAdicionais?.padrao?.matricula?:"";
nomeTesoureiro = fonteTesoureiro?.nome?:"";

//matriculaTesoureiro = fonteTesoureiro.registro?:"";

fonteContador = fonteResponsaveis.busca(campos:"nome, registro, camposAdicionais.padrao(matricula)", criterio:"id = $contador", primeiro:true);
matriculaContabil = fonteContador.camposAdicionais?.padrao?.matricula?:"";
nomeContabil = fonteContador?.nome?:"";
crcContabil = fonteContador?.registro?:"";

//matriculaContabil = fonteContador.registro?:"";

/*FONTE PENDENCIAS CONCILIACAO*/
mapaExercicioAnt = [:];
mapaExercicioAtual = [:];
camposPendencias  = "id,conciliacaoBancaria.id, data, valor, tipoMovimentacao.tipoMovimentacaoConciliacaoBancaria.tipo , tipoMovimentacao.tipoMovimentacaoConciliacaoBancaria.descricao";
camposPendencias += ",motivo,dataRegularizacao,documento,tipoDocumento.tipoDocumentoConciliacaoBancaria.descricao";
camposPendencias += ",conciliacaoBancaria.contaBancariaEntidade.conta.numero,conciliacaoBancaria.contaBancariaEntidade.conta.digito,conciliacaoBancaria.contaBancariaEntidade.descricao";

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
  imprimir "Pendencias: $p"
  
  tipo = p.tipoMovimentacao.tipoMovimentacaoConciliacaoBancaria.tipo;
  conta = p.conciliacaoBancaria.contaBancariaEntidade.conta.numero + "-" + p.conciliacaoBancaria.contaBancariaEntidade.conta.digito+" "+p.conciliacaoBancaria.contaBancariaEntidade.descricao
  chave = [
    id : p.id,
    idConciliacao : p.conciliacaoBancaria.id
  ]
  
  se(tipo == "ENTRADA_NAO_CONSIDERADA_BANCO" || tipo == "SAIDA_NAO_CONSIDERADA_CONTABILIDADE"){
    /*DEBITOS*/
    dataRegularizacao = p.dataRegularizacao.formatar("dd/MM/yyyy") != "01/01/1800" ? p.dataRegularizacao.formatar("dd/MM/yyyy") : "";
    imprimir "dataregularizar : $p.dataRegularizacao"
    se(p.data >= Datas.data(exercicio,1,1)){
      /*exercicio atual*/
      imprimir "DEBITOS - exercicio atual-> conta: $conta; valor: $p.valor;"
      mapaExercicioAtual[chave] = [
        conta: conta,
        dataEvento: p.data.formatar("dd/MM/yyyy"),
        numeroDocumento: p.documento?:"",
        naturezaHistorico: p.tipoMovimentacao?.tipoMovimentacaoConciliacaoBancaria?.descricao?:"",
        valor:p.valor,
        notaExplicativa:p.motivo?:"",
        dataRegularizacao: dataRegularizacao
      ]
    }senao{
      imprimir "CREDITOS - exercicio anterior-> conta: $conta; valor: $p.valor;"
      mapaExercicioAnt[chave] = [
        conta: conta,
        dataEvento: p.data.formatar("dd/MM/yyyy"),
        numeroDocumento:p.documento?:"",
        naturezaHistorico:p.tipoMovimentacao?.tipoMovimentacaoConciliacaoBancaria?.descricao?:"",
        valor: p.valor,
        notaExplicativa:p.motivo?:"",
        dataRegularizacao: dataRegularizacao
      ]
    }
  } senao{
    /*CREDITOS*/
    
  }
  
}
imprimir "mapaExercicioAnt: $mapaExercicioAnt;"
imprimir "mapaExercicioAtual: $mapaExercicioAtual"

/*FONTE CONCILIACAO*/
campos  = "id, entidade.nome, exercicio.ano, contaBancariaEntidade.conta(banco(numeroBanco,nome), numero, digito), ";
campos += "saldoExtrato, dataInicial, dataFinal, dataFechamento ";

criterio = "dataInicial >= $data_inicial and dataFinal <= $data_final";
se(entidade != ""){
  criterio += " and entidade.id in ($entidade)";
}
se(contas != ""){
  criterio += " and contaBancariaEntidade.id in ($contas)";
}
ordenacao = "entidade.id, dataFechamento, contaBancariaEntidade.conta.numero";
imprimir "Criterio: $criterio";
fonteConciliacao = Dados.contabilidade.v1.conciliacoesBancarias;
fonteConciliacao = fonteConciliacao.busca(campos: campos, criterio: criterio, ordenacao: ordenacao);

mapaConciliacao = [:];

totalLinhas = 0;
percorrer(fonteConciliacao){ c ->
  exercicioAnt = [];
  exercicioAtual = [];
  
  bancoNumero = c.contaBancariaEntidade.conta.banco.numeroBanco;
  bancoNome = c.contaBancariaEntidade.conta.banco.nome;
  contaBancaria = c.contaBancariaEntidade.conta.numero + "-" + c.contaBancariaEntidade.conta.digito;
  
  subTotalA = 0.0;
  subTotalB = 0.0;
  totalAB = 0.0;
  
  mapaExercicioAnt.each(){ k,v ->
    se(k.idConciliacao == c.id){
      contaBancaria = v.conta
      exercicioAnt << [
        conta: v.conta,
        dataEvento: v.dataEvento,
        numeroDocumento: v.numeroDocumento,
        naturezaHistorico:v.naturezaHistorico,
        valor:v.valor,
        notaExplicativa:v.notaExplicativa,
        dataRegularizacao:v.dataRegularizacao
      ]
      subTotalA += v.valor
      imprimir "Mapa exerc ant -> Conta: $v.conta; Valor: $v.valor; Regularizacao: $v.dataRegularizacao";
    }
  }
  mapaExercicioAtual.each(){ k,v ->
    se(k.idConciliacao == c.id){
      contaBancaria = v.conta
      exercicioAtual << [
        conta: v.conta,
        dataEvento: v.dataEvento,
        numeroDocumento: v.numeroDocumento,
        naturezaHistorico:v.naturezaHistorico,
        valor:v.valor,
        notaExplicativa:v.notaExplicativa,
        dataRegularizacao:v.dataRegularizacao
      ]
      subTotalB += v.valor
      imprimir "Mapa exerc ant -> Conta: $v.conta; Valor: $v.valor; Regularizacao: $v.dataRegularizacao";
    }
    
  }
  totalAB = subTotalA + subTotalB;
  if(subTotalA == 0){
    exercicioAnt << [
      conta: "",
      dataEvento: "",
      numeroDocumento: "",
      naturezaHistorico:"",
      valor:0.0,
      notaExplicativa:"",
      dataRegularizacao:""
    ];
  }
  if(subTotalB == 0){
    exercicioAtual << [
      conta: "",
      dataEvento: "",
      numeroDocumento: "",
      naturezaHistorico:"",
      valor:0.0,
      notaExplicativa:"",
      dataRegularizacao:""
    ];
  }
  se(demonstrarVazias=='N' && subTotalA==0 && subTotalB==0){
    continuar();
  }
  fonte.inserirLinha([
    bancoNumero: bancoNumero,
    bancoNome: bancoNome,
    contaBancaria: contaBancaria,
    subTotalA : subTotalA,
    subTotalB : subTotalB,
    totalAB : totalAB,
    dataFinal: dataFinalFormatada, 
    nomeTesoureiro : nomeTesoureiro,
    matriculaTesoureiro : matriculaTesoureiro,
    nomeContabil : nomeContabil,
    matriculaContabil : matriculaContabil,
    crcContabil : crcContabil,
    exercicioAnt : exercicioAnt,
    exercicioAtual : exercicioAtual
  ])
  totalLinhas++;
  imprimir "-----------"
  imprimir "Percorrer Conciliacoes: Conta Bancaria: $contaBancaria; totalAB: $totalAB; subtotalA: $subTotalA; subtotalB: $subTotalB, dataFinal: $dataFinalFormatada"
  imprimir "lista ant: $exercicioAnt; lista atual: $exercicioAtual"
}
se(totalLinhas == 0){
  listExerc = [];
  
  listExerc << [
    conta: "",
    dataEvento: "",
    numeroDocumento: "",
    naturezaHistorico:"",
    valor:0.0,
    notaExplicativa:"",
    dataRegularizacao:""
  ];
  fonte.inserirLinha([
    bancoNumero: "",
    bancoNome: "",
    contaBancaria: "",
    totalAB : 0.0,
    subTotalA : 0.0,
    subTotalB : 0.0,
    dataFinal: dataFinalFormatada, 
    nomeTesoureiro : nomeTesoureiro,
    matriculaTesoureiro : matriculaTesoureiro,
    nomeContabil : nomeContabil,
    matriculaContabil : matriculaContabil,
    crcContabil : crcContabil,
    exercicioAnt : listExerc,
    exercicioAtual : listExerc
  ])
  imprimir "-----------"
  imprimir "Sem dados para gerar. Gerando linha vazia...";
  imprimir "lista exercicio: $exercicio"
  imprimir "-----------"
}
retornar fonte