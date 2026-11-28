/*DESENVOLVIDO POR NEEMIAS - 21/02/2019
Filtro de contas Funcionando (Gabriel) : CI-61055
correcao do campo fonte de recurso (Gabriel): CI-60844
Correcao Saldo do Extrato e do Saldo Ajustado - José Vitor - 12/06/2019
ADICIONADO PARAMETRO PARA CONTAS VAZIAS - CI-69366 - GABRIEL - 18/09/2019
ORDENACAO DO RELATORIO - CI-69731 - NEEMIAS 29/09/2019
Correção do mapa do recurso das contas - CI-70952 - Gabriel - 31/10/2019 
Ajustado para corresponder a atualização de tipo de conta(corrente/aplicação) - Gabriel - 11/09/2020
Ajuste na fonte de recurso - chamado DEV-134 - Gabriel Teixeira - 21/02/2022
Fazendo o campo de matricula vir com o valor da matrícula que está no campo adicional - ticket 65335 - 27/04/2026 - pedro.correa
Já que o relatório esta usando o tipo da conta da conciliação para dizer se um registro é aplicação ou não, usarei ele também na hora de decidir como pegar a conta contábil de vínculo - ticket 61252 - pedro.correa
*/

componente_formatacoes = importar("util_tesouraria_cloud_custom");

esquema = [
  banco: Esquema.caracter,
  contaBancaria: Esquema.caracter,
  descricaoContaBancaria: Esquema.caracter,
  fonteRecurso: Esquema.caracter,
  descricaoFonteRecurso : Esquema.caracter,
  codigoContabil: Esquema.caracter,
  aplicacaoFinanceira: Esquema.caracter,
  dataFinal: Esquema.caracter,
  saldoExtrato: Esquema.numero,
  debitos: Esquema.numero,
  creditos: Esquema.numero,
  saldoAjustado: Esquema.numero,
  nomeTesoureiro: Esquema.caracter,
  matriculaTesoureiro: Esquema.caracter,
  nomeContabil: Esquema.caracter,
  matriculaContabil: Esquema.caracter,
  crcContabil: Esquema.caracter,
  saldoFinanceiro: Esquema.numero,
  tipoAplicacao: Esquema.caracter,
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
p_tipoConta  = parametros.tipo.selecionado?.valor?:"TD";

data_inicial = Datas.data(exercicio, mes, 1);
data_final = Datas.adicionaDias(Datas.adicionaMeses(data_inicial, 1),-1);
dataFinalFormatada = data_final.formatar("dd/MM/yyyy");

data_final = data_final.formatar("yyyy-MM-dd");
data_inicial = data_inicial.formatar("yyyy-MM-dd");

// fontes para buscar conta contábil
fonteCBEE = Dados.contabilidade.v1.contasBancariasEntidadeExercicio;
fonteVCC = Dados.contabilidade.v1.vinculoContaContabil;
fonteVT = Dados.contabilidade.v1.contasBancarias.vigenciasTipoAplicacao;

/*FORMATACAO RECURSO*/
configuracoesCloud = componente_formatacoes.configuracoesCloud(exercicio);
formatacaoRecurso = componente_formatacoes.formatacaoMascara(configuracoesCloud[2]);


/*ASSINATURAS RESPONSAVEIS*/

nomeTesoureiro = "";
matriculaTesoureiro = "";
nomeContabil = "";
matriculaContabil = "";
crcContabil = "";

fonteResponsaveis = Dados.contabilidade.v1.responsaveis;
fonteTesoureiro = fonteResponsaveis.busca(campos:"nome, registro, camposAdicionais.padrao(matricula)", criterio:"id = $tesoureiro", primeiro:true);

nomeTesoureiro = fonteTesoureiro?.nome?:"";
matriculaTesoureiro = fonteTesoureiro.camposAdicionais?.padrao?.matricula?:"";
//matriculaTesoureiro = fonteTesoureiro.registro?:"";

fonteContador = fonteResponsaveis.busca(campos:"nome, registro,camposAdicionais.padrao(matricula)", criterio:"id = $contador", primeiro:true);

nomeContabil = fonteContador?.nome?:"";
crcContabil = fonteContador?.registro?:"";
matriculaContabil = fonteContador.camposAdicionais?.padrao?.matricula?:"";
//matriculaContabil = fonteContador.registro?:"";

/*FONTE PENDENCIAS CONCILIACAO*/
mapaPendencias = [:];
camposPendencias = "id,conciliacaoBancaria.id, data, valor, tipoMovimentacao.tipoMovimentacaoConciliacaoBancaria.tipo";
criterioPendencias = "conciliacaoBancaria.dataInicial >= $data_inicial and conciliacaoBancaria.dataFinal <= $data_final ";
se(p_tipoConta != "TD"){
  criterioPendencias += p_tipoConta=='A'?" and tipoConta='POUPANCA'":" and tipoConta='CORRENTE'"
}
se(entidade != ""){
  criterioPendencias += " and entidade.id in ($entidade) ";
}
se(contas != ""){
  criterioPendencias += " and conciliacaoBancaria.contaBancariaEntidade.id in ($contas) ";
}
ordenacaoPendencias = "entidade.id, conciliacaoBancaria.dataFechamento, conciliacaoBancaria.contaBancariaEntidade.conta.numero";
//imprimir "CriterioPendencias: $criterioPendencias"
dadosPendencias = Dados.contabilidade.v1.conciliacoesBancariasPendencias;
dadosPendencias = dadosPendencias.busca(campos: camposPendencias, criterio: criterioPendencias, ordenacao: ordenacaoPendencias);

percorrer(dadosPendencias){ p->
  tipo = p.tipoMovimentacao.tipoMovimentacaoConciliacaoBancaria.tipo;
  chave = [
    id : p.conciliacaoBancaria.id
  ]
  
  se(tipo == "ENTRADA_NAO_CONSIDERADA_BANCO" || tipo == "SAIDA_NAO_CONSIDERADA_CONTABILIDADE"){  /*DEBITOS*/  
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


/*INICIO EQUIVALENCIA*/
mapaEquivalenciaAux = [:];
mapaEquivalenciaBanco = [:];

equi01 = Dados.contabilidade.v1.itensEquivalenciasInformados;
campos = "equivalencia(mascara, id, configuracaoEquivalencia.descricao), valor, item.descricao";
se(p_tipoConta != "TD"){
  criterio = p_tipoConta=='A'? "equivalencia.configuracaoEquivalencia.descricao = 'Contas bancárias (aplicação)'":"equivalencia.configuracaoEquivalencia.descricao = 'Contas bancárias (correntes)'"
}senao{
  criterio = "(equivalencia.configuracaoEquivalencia.descricao = 'Contas bancárias (correntes)' or equivalencia.configuracaoEquivalencia.descricao = 'Contas bancárias (aplicação)')"
}
criterio += " and equivalencia.entidade.id = $entidade and equivalencia.exercicio.ano = $exercicio"
//imprimir "equivalencias: $criterio"
equi01 = equi01.busca(campos:campos, criterio:criterio, ordenacao: "equivalencia.id, item.descricao asc");
//Busca as equivalencias na ordem id(mascara) e tipo(campo: agencia, banco e conta bancaria)
percorrer(equi01){ equi01 -> 
  
  // imprimir equi01
  tipoCnt = equi01.equivalencia.configuracaoEquivalencia.descricao == 'Contas bancárias (correntes)'?'C':'A'
  chaveEquivalenciaAux = [
    idEquivalencia : equi01.equivalencia.id
  ];
  se(!mapaEquivalenciaAux[chaveEquivalenciaAux]){
    mapaEquivalenciaAux[chaveEquivalenciaAux] = [
      mascara : equi01.equivalencia.mascara,
      banco : "",
      agencia : "",
      conta : "",
      tipoDeAplicacao : "",
      tipo: tipoCnt
    ];
  }
  
  se(equi01.item.descricao == 'Agência'){
    mapaEquivalenciaAux[chaveEquivalenciaAux] << [agencia : equi01.valor];
  }
  se(equi01.item.descricao == 'Banco'){
    mapaEquivalenciaAux[[idEquivalencia:equi01.equivalencia.id]] << [banco : equi01.valor];
  }
  se(equi01.item.descricao == 'Conta Bancária'){
    mapaEquivalenciaAux[[idEquivalencia:equi01.equivalencia.id]] << [conta : equi01.valor];
  }
  se(equi01.item.descricao == 'Tipo de aplicação'){
    mapaEquivalenciaAux[[idEquivalencia:equi01.equivalencia.id]] << [tipoDeAplicacao : equi01.valor];
  }
}

mapaEquivalenciaAux.each{ k, v ->
  
  // imprimir "$k --- $v"
  chaveEquivalenciaBanco = [
    banco : v.banco,
    agencia : v.agencia,
    conta : v.conta,
    tipoDeAplicacao : v.tipoDeAplicacao,
    tipo: v.tipo
  ];
  mapaEquivalenciaBanco[chaveEquivalenciaBanco] = [
    mascara : v.mascara
  ];
}

/*FIM EQUIVALENCIA*/
/*FONTE RECURSO*/
mapaRecurso = [:];
camposRecursos = "padrao, contaBancariaEntidade(id, contaCorrente, contaPoupanca), administracaoRecurso(recurso(descricao,numero), exercicio.ano)";
criterioRecursos = "administracaoRecurso.entidade.id in ($entidade) and administracaoRecurso.exercicio.ano = $exercicio";
se(contas != ""){
  criterioRecursos += " and contaBancariaEntidade.id in ($contas)";
}

// imprimir "criterioRecursos :$criterioRecursos"
ordenacaoRecursos = "contaBancariaEntidade.id, administracaoRecurso.recurso.numero";
fonteRecurso = Dados.contabilidade.v1.contaBancariaAdministracaoRecurso.busca(campos: camposRecursos, criterio: criterioRecursos,
                                                                              ordenacao: ordenacaoRecursos);
percorrer(fonteRecurso){ rec->
  se((p_tipoConta == "C" && rec.contaBancariaEntidade.contaCorrente==false) || (p_tipoConta == "A" && rec.contaBancariaEntidade.contaPoupanca==false)){
    continuar()
  }
  numeroRecurso = rec?.administracaoRecurso?.recurso?.numero?:"";
  chaveRecurso = [
    contaId: rec.contaBancariaEntidade.id
  ];
  se(!mapaRecurso[chaveRecurso]){
    mapaRecurso[chaveRecurso] = [
      fonteRecurso: componente_formatacoes.formatarCampo( formatacaoRecurso, numeroRecurso),
      descricaoFonteRecurso: rec?.administracaoRecurso?.recurso?.descricao?:""
    ];
  }senao{
    se(rec.padrao==true){
      mapaRecurso[chaveRecurso] << [
        fonteRecurso: componente_formatacoes.formatarCampo( formatacaoRecurso, numeroRecurso),
        descricaoFonteRecurso: rec?.administracaoRecurso?.recurso?.descricao?:""
      ];
    } 
  }
}
/*FIM FONTE RECURSO*/

/*FONTE CONCILIACAO*/
campos  = "id, entidade(id,nome), exercicio.ano, contaBancariaEntidade(id,conta(banco.nome, banco.numeroBanco, agencia.numeroAgencia, numero, digito, tipo), descricao)";
campos += ", tipoSaldoExtrato, saldoExtrato, dataInicial, dataFinal, dataFechamento, saldoFinanceiro, saldoConciliar, tipoConta, tipoAplicacaoExercicio(tipoAplicacao(id, descricao))";
//campos += ", contaBancariaEntidade.administracaoRecurso.recurso.numero";

criterio = "dataInicial >= $data_inicial and dataFinal <= $data_final";
se(entidade != ""){
  criterio += " and entidade.id in ($entidade)";
}
se(contas != ""){
  criterio += " and contaBancariaEntidade.id in ($contas)";
}
se(p_tipoConta != "TD"){
  criterio += p_tipoConta=='A'?" and tipoConta='POUPANCA'":" and tipoConta='CORRENTE'"
}
ordenacao = "entidade.id, dataFechamento, contaBancariaEntidade.conta.numero";
//imprimir "Conciliacao conta $contas -> criterio: $criterio; ordenacao: $ordenacao";
fonteConciliacao = Dados.contabilidade.v1.conciliacoesBancarias;
fonteConciliacao = fonteConciliacao.busca(campos: campos, criterio: criterio, ordenacao: ordenacao);

/*INSERIR NA FONTE*/
totalLinhas = 0;
// imprimir "total linhas antes de percorrer";
percorrer(fonteConciliacao){ c ->
 
  tipoConta = c.tipoConta!=""?c.tipoConta:"CORRENTE"
  contaBancaria = c.contaBancariaEntidade.conta.numero + "-" + c.contaBancariaEntidade.conta.digito;
  descricaoContaBancaria = c.contaBancariaEntidade.descricao;
  banco = c.contaBancariaEntidade.conta.banco.numeroBanco+' - '+c.contaBancariaEntidade.conta.banco.nome;
  se(c.tipoSaldoExtrato == "POSITIVO"){
    saldoExtrato = c.saldoExtrato;
    saldoContabil = c.saldoExtrato;
  }senao{
    saldoExtrato = c.saldoExtrato * -1;
    saldoContabil = c.saldoExtrato * -1;
  }
  
  saldoConciliar = c.saldoFinanceiro;
  saldoFinanceiro = c.saldoFinanceiro;
  
  debitosExercAnt = 0.0;
  debitosExercAtual = 0.0;
  creditosExercAnt = 0.0;
  creditosExerAtual = 0.0;
  
  chaveCont = [
    banco:c.contaBancariaEntidade.conta.banco.numeroBanco,
    agencia: c.contaBancariaEntidade.conta.agencia.numeroAgencia,
    conta: c.contaBancariaEntidade.conta.numero,
    tipoDeAplicacao: c.tipoAplicacaoExercicio.tipoAplicacao.descricao,
    tipo: tipoConta=='POUPANCA'?'A':'C'
  ]
  
  codigoContabil = mapaEquivalenciaBanco[chaveCont]?.mascara?:"";
  
  //se(c.contaBancariaEntidade.conta.tipo != "POUPANCA"){
  se(tipoConta != "POUPANCA"){
    criterioCBEE = "exercicio.ano = $exercicio and entidade.id = $entidade and contaBancariaEntidade.id = $c.contaBancariaEntidade.id"
    dadosCBEE = fonteCBEE.busca(campos: "id, contaBancariaEntidade.classificacao.descricao", criterio:criterioCBEE, primeiro:true)
    mascaraCC = fonteVCC.busca(campos:"mascara", criterio:"idOrigem = $dadosCBEE.id and tipo = 'CONTA_BANCARIA' and exercicio.ano = $exercicio and entidade.id = $entidade", primeiro:true)?.mascara
    codigoContabil = mascaraCC?:codigoContabil
    imprimir "mascaraCC1: $mascaraCC"
  }senao{
    //a betha ajustou, falta testar
    criterioVT = "contaBancariaEntidade.id = $c.contaBancariaEntidade.id and entidade.id = $entidade and tipoAplicacao.id = $c.tipoAplicacaoExercicio.tipoAplicacao.id"
    dadosVT = fonteVT.busca(campos: "id, contaBancariaEntidade.classificacao.descricao", criterio:criterioVT, primeiro:true)
    mascaraCC = fonteVCC.busca(campos:"mascara", criterio:"idOrigem = $dadosVT.id and tipo = 'TIPO_APLICACAO' and exercicio.ano = $exercicio and entidade.id = $entidade", primeiro:true)?.mascara
    codigoContabil = mascaraCC?:codigoContabil
    imprimir "mascaraCC2: $mascaraCC"
  }
  
  codigoContabil = componente_formatacoes.formatacoesUtilitarias("CODIGO_CONTABIL", codigoContabil);
  
  totalEspecie = 0.0;
  
  fonteRecurso = mapaRecurso[[contaId: c.contaBancariaEntidade.id]]?.fonteRecurso?:"Não informado";
  descricaoFonteRecurso = mapaRecurso[[contaId: c.contaBancariaEntidade.id]]?.descricaoFonteRecurso?:"Não informado";
  //imprimir  "fonteRecurso: $fonteRecurso; $chaveCont"
  mapaPendencias.each() { k,v ->
   // imprimir "MapaPendencias-> id chave: k.id; debitosAnt: $v.debitosExercAnt; debitosAtual:$debitosExercAtual; creditosAnt: $v.creditosExercAnt; creditosAtual: $v.creditosExerAtual"
    se(k.id == c.id){
      saldoContabil += v.debitosExercAnt + v.debitosExercAtual - v.creditosExercAnt - v.creditosExerAtual;
      debitosExercAnt += v.debitosExercAnt;
      debitosExercAtual += v.debitosExercAtual;
      creditosExercAnt += v.creditosExercAnt;
      creditosExerAtual += v.creditosExerAtual;
    }
  }
  // imprimir "Pendencias: $saldoContabil; $saldoExtrato; $debitosExercAnt; $debitosExercAtual; $creditosExercAnt; $creditosExerAtual" 
  se(demonstrarVazias=='N' && saldoExtrato==0 && debitosExercAnt==0 && debitosExercAtual==0 && creditosExercAnt==0 && creditosExerAtual==0){
    continuar();
  }
  
  fonte.inserirLinha([
    banco : banco,
    contaBancaria : contaBancaria,
    descricaoContaBancaria : descricaoContaBancaria,
    fonteRecurso: fonteRecurso,
    descricaoFonteRecurso : descricaoFonteRecurso,
    codigoContabil: codigoContabil,
    aplicacaoFinanceira: tipoConta=='POUPANCA'?'S':'N',
    tipoAplicacao: c.tipoAplicacaoExercicio.tipoAplicacao.descricao,
    dataFinal: dataFinalFormatada,
    saldoExtrato : saldoExtrato,
    debitos: debitosExercAnt + debitosExercAtual,
    creditos: creditosExercAnt + creditosExerAtual,
    saldoAjustado: saldoContabil,
    nomeTesoureiro : nomeTesoureiro,
    matriculaTesoureiro : matriculaTesoureiro,
    nomeContabil : nomeContabil,
    matriculaContabil : matriculaContabil,
    crcContabil : crcContabil,
    saldoFinanceiro : saldoFinanceiro
  ])
  
  linha = [
    banco : banco,
    contaBancaria : contaBancaria,
    descricaoContaBancaria : descricaoContaBancaria,
    fonteRecurso: fonteRecurso,
    descricaoFonteRecurso : descricaoFonteRecurso,
    codigoContabil: codigoContabil,
    aplicacaoFinanceira: tipoConta=='POUPANCA'?'S':'N',
    tipoAplicacao: c.tipoAplicacaoExercicio.tipoAplicacao.descricao,
    dataFinal: dataFinalFormatada,
    saldoExtrato : saldoExtrato,
    debitos: debitosExercAnt + debitosExercAtual,
    creditos: creditosExercAnt + creditosExerAtual,
    saldoAjustado: saldoContabil,
    nomeTesoureiro : nomeTesoureiro,
    matriculaTesoureiro : matriculaTesoureiro,
    nomeContabil : nomeContabil,
    matriculaContabil : matriculaContabil,
    crcContabil : crcContabil,
    saldoFinanceiro : saldoFinanceiro
  ];
  imprimir linha
  totalLinhas++;
  // imprimir "fonteRecurso: $fonteRecurso; CodigoContabil: $codigoContabil; saldo financeiro: $saldoFinanceiro;"
}

/*Caso o relatório nao tenha informacoes na fonte para mostrar assinaturas. - nao entra no NO_DATA do relatorio*/
se(totalLinhas == 0){
  fonte.inserirLinha([
    banco: "",
    contaBancaria: "",
    descricaoContaBancaria: "",
    fonteRecurso: "",
    descricaoFonteRecurso : "",
    codigoContabil: "",
    aplicacaoFinanceira: "N",
    tipoAplicacao: "",
    dataFinal: dataFinalFormatada,
    saldoExtrato: 0.0,
    debitos: 0.0,
    creditos: 0.0,
    saldoAjustado: 0.0,
    
    nomeTesoureiro : nomeTesoureiro,
    matriculaTesoureiro : matriculaTesoureiro,
    nomeContabil : nomeContabil,
    matriculaContabil : matriculaContabil,
    crcContabil : crcContabil,
    saldoFinanceiro : 0.0
  ])
  //imprimir "Sem dados para gerar. Linha vazia gerada."
  //imprimir "Data: $dataFinalFormatada; Nome Tesoureiro: $nomeTesoureiro; Matricula Tesoureiro: $matriculaTesoureiro; Nome Contabil: $nomeContabil; Matricula Contabil: $matriculaContabil; CRC: $crcContabil"
}

retornar fonte;