//DESENVOLVIDO POR: NEEMIAS 01/04/2019
//Parâmetro de recurso na retenção 27/04/20 - Gabriel - CI-77974

//COMPONENTES
//utilitarios = Scripts.utilitarios_tesouraria_cloud.importar();
utilitarios = Scripts.util_tesouraria_cloud_custom.importar();

//INICIO DEFINIÇÃO DO ESQUEMA 
esquema = [
  idEntidade : Esquema.numero,
  nomeEntidade : Esquema.caracter,
  numDoc : Esquema.caracter, /*Numero do empenho, do resto ou da DE*/
  numPagamento : Esquema.caracter,
  numero : Esquema.numero,
  dataBaixa : Esquema.caracter,
  banco: Esquema.caracter,
  agencia : Esquema.caracter, /*da entidade*/
  digitoAgencia : Esquema.caracter,/*da entidade*/
  conta: Esquema.caracter,/*da entidade*/
  digitoConta: Esquema.caracter,/*da entidade*/
  tipoDoc: Esquema.caracter,/*se é empenho, resto ou DE*/
  dotacao_classif: Esquema.caracter,
  nomeCredor: Esquema.caracter,
  docBaixa: Esquema.caracter,/*numeroDocumento*/
  historico : Esquema.caracter,
  valor: Esquema.numero,
  descontos : Esquema.numero,
  listaAssinaturas: Esquema.lista(
    Esquema.objeto([
      nome: Esquema.caracter,
      cpf: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter
    ]))
];

// FONTE DINAMICA
fonte = Dados.dinamico.v2.novo(esquema);

//PARÂMETROS
p_entidade = parametros.entidade?.valor?:"";
p_entidade = (""+p_entidade).expressao(~/[\[\]]/).substituirPor("");

data_inicial = parametros.data_inicial.valor;
exercicio = Datas.ano(data_inicial);
data_final = parametros.data_final.valor;

dataInicialFormatada = data_inicial.formatar("dd/MM/yyyy")
DataFinalFormatada = data_final.formatar("dd/MM/yyyy")
data_inicial = data_inicial.formatar("yyyy-MM-dd")
data_final = data_final.formatar("yyyy-MM-dd")

imprimir "Exercicio: $exercicio";

//E- empenho; D-despesa_extra; R-restos;
tipo_pagamento = parametros.tipo_pagamento.selecionados.valor;

num_empenhos = parametros.num_empenhos?.valor?:"";
num_empenhos = (""+num_empenhos).expressao(~/[\[\]]/).substituirPor("");

num_despesex = parametros.num_despesex?.valor?:"";
num_despesex = (""+num_despesex).expressao(~/[\[\]]/).substituirPor("");

num_liquidacoes = parametros.num_liquidacoes?.valor?:"";
num_liquidacoes = (""+num_liquidacoes).expressao(~/[\[\]]/).substituirPor("");

num_pagamentos = parametros.num_pagamentos?.valor?:"";
num_pagamentos = (""+num_pagamentos).expressao(~/[\[\]]/).substituirPor("");

p_organograma = parametros.organograma?.valor?:"";
p_organograma = (""+p_organograma).expressao(~/[\[\]]/).substituirPor("")

p_programa = parametros.programa?.valor?:"";
p_programa = (""+p_programa).expressao(~/[\[\]]/).substituirPor("");

p_acao = parametros.acao?.valor?:"";
p_acao = (""+p_acao).expressao(~/[\[\]]/).substituirPor("");

p_funcao = parametros.funcao?.valor?:"";
p_funcao = (""+p_funcao).expressao(~/[\[\]]/).substituirPor("");

p_subfuncao = parametros.subfuncao?.valor?:"";
p_subfuncao = (""+p_subfuncao).expressao(~/[\[\]]/).substituirPor("");

p_natureza = parametros.natureza?.valor?:"";
p_natureza = (""+p_natureza).expressao(~/[\[\]]/).substituirPor("");

p_recurso = parametros.recurso?.valor?:"";
p_recurso = (""+p_recurso).expressao(~/[\[\]]/).substituirPor("");

p_conta_bancaria = parametros.conta_bancaria?.valor?:"";
p_conta_bancaria = (""+p_conta_bancaria).expressao(~/[\[\]]/).substituirPor("");

p_credor = parametros.credor?.valor?:"";
p_credor = (""+p_credor).expressao(~/[\[\]]/).substituirPor("");


receita_extra = parametros.receita_extra?.valor?:"";
//receita_extra = (""+receita_extra).expressao(~/[\[\]]/).substituirPor("");

retencao_extra = parametros.retencao_extra?.valor?:""; 
//retencao_extra = (""+retencao_extra).expressao(~/[\[\]]/).substituirPor("");

assinatura = parametros.assinatura?.valor?:"PAGAMENTO";

/*CONFIGURACOES*/
configuracoesOrcamentarias = utilitarios.configuracoesCloud(exercicio);
idOrganograma   = configuracoesOrcamentarias.find{item -> item.configuracao == "ORGANOGRAMA"};
idRecurso       = configuracoesOrcamentarias.find{item -> item.configuracao == "RECURSO"};
idNaturezaDesp 	= configuracoesOrcamentarias.find{item -> item.configuracao == "NATUREZA_DESPESA"};
    
mascaraOrganograma     = utilitarios.formatacaoMascara(idOrganograma);
mascaraRecurso         = utilitarios.formatacaoMascara(idRecurso);
mascaraNaturezaDespesa = utilitarios.formatacaoMascara(idNaturezaDesp);


//INICIO DA FONTE DE ASSINATURA
fonteAssinaturas    = Dados.contabilidade.v1.assinatura;
camposAssinatura    = "entidade.id, grupoConfiguracaoAssinatura(id,descricao), assinante(id, nome, cpfFormatado, funcao, complemento)"
criteriosAssinantes = "grupoConfiguracaoAssinatura.descricao = '$assinatura'";
se(p_entidade != "" || p_entidade.expressao(~/\d+/).equivalente()) { 
  criteriosAssinantes += " and entidade.id in ($p_entidade) "
}
ordenacaoAssinatura = "assinante.ordem asc"
fonteAssinaturas    = fonteAssinaturas.busca(campos:camposAssinatura, criterio: criteriosAssinantes, ordenacao: ordenacaoAssinatura);
listaAssinaturas    = [] 
mapaRetencaoLiq = [:];

//INICIO DO PREENCHIMENTO DA LISTA DE ASSINATURAS
percorrer(fonteAssinaturas){ assinatura ->         
  listaAssinaturas << [
    nome: assinatura.assinante.nome,
    cpf: assinatura.assinante.cpfFormatado,
    funcao: assinatura.assinante.funcao, 
    complemento: assinatura.assinante.complemento
  ]
}
imprimir "------------------------------------------";
imprimir "Lista de Assinatura: " + listaAssinaturas;

//INICIO DA FONTE DE PAGAMENTOS EMPENHOS

imprimir "Tipos de pagamentos: $tipo_pagamento";
se("E" in (tipo_pagamento) || "R" in (tipo_pagamento)){
  ehValido = true;
  imprimir "Empenho, retenções e Restos estão no tipo pagamento."
}senao{
  ehValido = false;
  imprimir "Empenho, retenções e Restos não estão no tipo pagamento."
}

se(ehValido){
  imprimir "--------------RETENCOES DAS LIQUIDACOES-----------------------"
  
  //RETENCOES DAS LIQUIDACOES
  fonteRetencoes = Dados.contabilidade.v1.retencoes.liquidacoes;
  camposRetencao = "liquidacao(empenho.credor.nome, id, entidade(id,nome), exercicio(ano), especificacao, valor, data, numeroCadastro(numero), empenho(id, exercicio.ano, numeroCadastro.numero, despesa(acao(numero), subfuncao(numero), funcao(numero), organograma(numero), programa(numero), natureza(numero)), recursoVinculo(recurso(numero)))), retencaoVinculo(valor, lancada, id, retencaoExercicio(retencao(descricao), exercicio(ano)))"
  
  criterioRetencao = "liquidacao.data >= $data_inicial and liquidacao.data <= $data_final ";
  se(p_entidade != "") {criterioRetencao += "and liquidacao.entidade.id in ($p_entidade)"}
  se(p_organograma != "") { criterioRetencao += " and liquidacao.empenho.despesa.organograma.id in ($p_organograma)" }
  se(p_programa != "") { criterioRetencao += " and liquidacao.empenho.despesa.programa.id in ($p_programa)" }
  se(p_acao != "") { criterioRetencao += " and liquidacao.empenho.despesa.acao.id in ($p_acao)" }
  se(p_funcao != "") { criterioRetencao += " and liquidacao.empenho.despesa.funcao.id in ($p_funcao)" }
  se(p_subfuncao != "") { criterioRetencao += " and liquidacao.empenho.despesa.subfuncao.id in ($p_subfuncao)" }
  se(p_natureza != "") { criterioRetencao += " and liquidacao.empenho.natureza.id in ($p_natureza)" }
  se(p_recurso != "") { criterioRetencao += " and liquidacao.empenho.recursoVinculo.recurso.id in ($p_recurso)" }
  
  se(p_credor != "") { criterioRetencao += " and liquidacao.empenho.credor.id in ($p_credor)"}
  se(num_empenhos != "") { criterioRetencao += " and liquidacao.empenho.numeroCadastro.numero in ($num_empenhos)" } 
  se(num_liquidacoes != "") { criterioRetencao += " and liquidacao.id in ($num_liquidacoes)" }
  se(("E" in (tipo_pagamento)) && !("R" in (tipo_pagamento))){
    criterioRetencao += " and liquidacao.empenho.exercicio.ano >= $exercicio";
  }
  se(("R" in (tipo_pagamento)) && !("E" in (tipo_pagamento))){
    criterioRetencao += " and liquidacao.empenho.exercicio.ano < $exercicio";
  }
  se(p_conta_bancaria != ""){//Se conta bancária estiver preenchido não trazer as retenções
    criterioRetencao += " and 1 = 2";
  }
  imprimir "Campos Retencao: $camposRetencao";
  imprimir "Criterio Retencao: $criterioRetencao";
  dadosRetencoes = fonteRetencoes.busca(campos: camposRetencao, criterio: criterioRetencao)
  
  percorrer (dadosRetencoes) { retencao ->
    anoPagamento = retencao.liquidacao.exercicio.ano
    numPagamento = retencao.liquidacao.numeroCadastro.numero + "/" + anoPagamento;
    
    anoDoc = retencao.liquidacao.empenho.exercicio.ano;
    numDoc = retencao.liquidacao.empenho.numeroCadastro.numero + "/" + anoDoc;
    se(retencao.liquidacao.exercicio.ano != retencao.liquidacao.empenho.exercicio.ano){
      tipoDoc = "Resto";
    } senao{
      tipoDoc = "Empenho";
    }
    
    organograma = utilitarios.formatarCampo(mascaraOrganograma, (""+retencao.liquidacao.empenho.despesa.organograma.numero));
    natureza = utilitarios.formatarCampo(mascaraNaturezaDespesa,(""+retencao?.liquidacao?.empenho?.despesa?.natureza?.numero?:"00000000000000"));
    recurso = utilitarios.formatarCampo(mascaraRecurso,(""+retencao.liquidacao.empenho.recursoVinculo.recurso.numero));
    
    funcao = ("00"+retencao.liquidacao.empenho.despesa.funcao.numero).direita(2);
    subfuncao = ("000" + retencao.liquidacao.empenho.despesa.subfuncao.numero).direita(3);
    programa = ("0000"+retencao.liquidacao.empenho.despesa.programa.numero).direita(4);
    acao= (""+retencao.liquidacao.empenho.despesa.acao.numero).subTexto(0,1) + "." + (""+retencao.liquidacao.empenho.despesa.acao.numero).subTexto(1,3);
    
    numeroDotacao = "$organograma.$funcao.$subfuncao.$programa.$acao.$natureza.$recurso";
    idEntidade = p_entidade != "" ? retencao.liquidacao.entidade.id : 0
    chave = [id: retencao.liquidacao.numeroCadastro.numero]
    se(mapaRetencaoLiq[chave]){
      mapaRetencaoLiq[chave].descontos += retencao.retencaoVinculo.valor;
      mapaRetencaoLiq[chave].valor += retencao.retencaoVinculo.valor;
    }senao{
      mapaRetencaoLiq[chave] = [
        idEntidade: retencao.liquidacao.entidade.id,
        nomeEntidade: retencao.liquidacao.entidade.nome,
        numDoc: numDoc,
        numPagamento: numPagamento,
        numero: retencao.liquidacao.numeroCadastro.numero,
        dataBaixa: retencao.liquidacao.data.formatar("dd/MM/yyyy"),
        banco: "",
        agencia: "", 
        digitoAgencia: "",
        conta: "",
        digitoConta: "",
        tipoDoc: tipoDoc,
        dotacao_classif: numeroDotacao,
        nomeCredor: retencao.liquidacao.empenho.credor.nome,
        docBaixa: "",
        historico: retencao.liquidacao.especificacao,
        valor: retencao.retencaoVinculo.valor,
        descontos: retencao.retencaoVinculo.valor
      ]
    }
  }
  mapaRetencaoLiq.each(){ k, v ->
    fonte.inserirLinha([
      idEntidade: v.idEntidade,
      nomeEntidade: v.nomeEntidade,
      numDoc: v.numDoc,
      numPagamento: v.numPagamento,
      numero: v.numero,
      dataBaixa: v.dataBaixa,
      banco: v.banco,
      agencia: v.agencia, 
      digitoAgencia: v.digitoAgencia,
      conta: v.conta,
      digitoConta: v.digitoConta,
      tipoDoc: v.tipoDoc,
      dotacao_classif: v.dotacao_classif,
      nomeCredor: v.nomeCredor,
      docBaixa: v.docBaixa,
      historico: v.historico,
      valor: v.valor,
      descontos: v.descontos,
      listaAssinaturas: listaAssinaturas
    ]);
  }
  
  imprimir "--------------PAGAMENTOS VINCULOS LIQUIDACOES-----------------"
  
  pagLiq = Dados.contabilidade.v1.pagamentosVinculosLiquidacoes;
  camposliquid = "valor, pagamento(id, data, valorTotalPagamento, entidade(id,nome), exercicio(ano), baixa(valor, numeroDocumento, contaBancariaEntidade(conta(banco(numeroBanco), agencia(numeroAgencia, digitoAgencia), numero, digito))), numeroCadastro(numero))";
  camposliquid += ",liquidacao(exercicio.ano, numeroCadastro.numero, entidade.id,empenho(id, data, exercicio.ano, especificacao, numeroCadastro(numero), credor(id,nome), despesa(programa(numero), acao(numero), organograma(numero), funcao(numero), subfuncao(numero), natureza(numero)), recursoVinculo(recurso(numero))))";
  criteriosliquid = "pagamento.data >= $data_inicial and pagamento.data <= $data_final ";
  
  se(("E" in (tipo_pagamento)) && !("R" in (tipo_pagamento))){
    criteriosliquid += " and liquidacao.empenho.exercicio.ano >= $exercicio";
  }
  se(("R" in (tipo_pagamento)) && !("E" in (tipo_pagamento))){
    criteriosliquid += " and liquidacao.empenho.exercicio.ano < $exercicio";
  }
  se(p_entidade != "") {criteriosliquid += " and entidade.id in ($p_entidade) "}
  se(p_organograma != "") { criteriosliquid += " and liquidacao.empenho.despesa.organograma.id in ($p_organograma)" }
  
  se(p_programa != "") { criteriosliquid += " and liquidacao.empenho.despesa.programa.id in ($p_programa)" }
  se(p_acao != "") { criteriosliquid += " and liquidacao.empenho.despesa.acao.id in ($p_acao)" }
  se(p_funcao != "") { criteriosliquid += " and liquidacao.empenho.despesa.funcao.id in ($p_funcao)" }
  se(p_subfuncao != "") { criteriosliquid += " and liquidacao.empenho.despesa.subfuncao.id in ($p_subfuncao)" }
  se(p_natureza != "") { criteriosliquid += " and liquidacao.empenho.natureza.id in ($p_natureza)" }
  se(p_recurso != "") { criteriosliquid += " and liquidacao.empenho.recursoVinculo.recurso.id in ($p_recurso)" }
  
  se(p_credor != "") { criteriosliquid += " and liquidacao.empenho.credor.id in ($p_credor)"}
  se(p_conta_bancaria != "") { criteriosliquid+= " and pagamento.baixa.contaBancariaEntidade.id in ($p_conta_bancaria) "}
  se(num_empenhos != "") { criteriosliquid += " and liquidacao.empenho.numeroCadastro.numero in ($num_empenhos)" } 
  se(num_pagamentos != "") { criteriosliquid += " and pagamento.numeroCadastro.numero in ($num_pagamentos)" } 
  
  ordenacaoliquid = "pagamento.data, liquidacao.empenho.exercicio.ano, liquidacao.empenho.numeroCadastro.numero";
  imprimir "Critérios liquid: $criteriosliquid";
  imprimir "Campos: $camposliquid";
  pagLiq = pagLiq.busca(campos: camposliquid, criterio: criteriosliquid, ordenacao: ordenacaoliquid);
  
  //INICIO DO PREENCHIMENTO DO MAPA DE PAGAMENTOS
  percorrer(pagLiq){ liquid ->
    organograma = utilitarios.formatarCampo(mascaraOrganograma, (""+liquid.liquidacao.empenho.despesa.organograma.numero));
    natureza = utilitarios.formatarCampo(mascaraNaturezaDespesa,(""+liquid?.liquidacao?.empenho?.despesa?.natureza?.numero?:"00000000000000"));

    recurso = utilitarios.formatarCampo(mascaraRecurso,(""+liquid.liquidacao.empenho.recursoVinculo.recurso.numero));
    
    funcao = ("00"+liquid.liquidacao.empenho.despesa.funcao.numero).direita(2);
    subfuncao = ("000" + liquid.liquidacao.empenho.despesa.subfuncao.numero).direita(3);
    programa = ("0000"+liquid.liquidacao.empenho.despesa.programa.numero).direita(4);
    acao= (""+liquid.liquidacao.empenho.despesa.acao.numero).subTexto(0,1) + "." + (""+liquid.liquidacao.empenho.despesa.acao.numero).subTexto(1,3);
    
    numeroDotacao = "$organograma.$funcao.$subfuncao.$programa.$acao.$natureza.$recurso";
    tipoDoc = "Empenho";
    se ( liquid.pagamento.exercicio.ano != liquid.liquidacao.empenho.exercicio.ano){
      tipoDoc = "Resto"
    }
    numDoc = liquid.liquidacao.empenho.numeroCadastro.numero + "/" + liquid.liquidacao.empenho.exercicio.ano;
    
    idEntidade = p_entidade != "" ? liquid.pagamento.entidade.id : 0
    valor = liquid.valor;
    fonte.inserirLinha([
      idEntidade: liquid.pagamento.entidade.id,
      nomeEntidade: liquid.pagamento.entidade.nome,
      numDoc : numDoc,
      numero : liquid.liquidacao.empenho.numeroCadastro.numero,
      numPagamento : liquid.liquidacao.numeroCadastro.numero + "/" + liquid.liquidacao.exercicio.ano,
      dataBaixa : liquid.pagamento.data.formatar("dd/MM/yyyy"),
      banco: liquid.pagamento.baixa.contaBancariaEntidade.conta.banco.numeroBanco,
      agencia : liquid.pagamento.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia,
      digitoAgencia : liquid.pagamento.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia,
      conta: liquid.pagamento.baixa.contaBancariaEntidade.conta.numero,
      digitoConta: liquid.pagamento.baixa.contaBancariaEntidade.conta.digito,
      tipoDoc: tipoDoc,
      dotacao_classif: numeroDotacao,
      nomeCredor: liquid.liquidacao.empenho.credor.nome,
      docBaixa: liquid.pagamento.baixa.numeroDocumento,
      historico : liquid.liquidacao.empenho.especificacao,
      valor: valor,
      descontos: 0,
      listaAssinaturas: listaAssinaturas
    ])
  }
}

imprimir "--------------------DESPESAS EXTRAS----------------------";

se(("D" in (tipo_pagamento))||("T" in (tipo_pagamento))){
  ehValido = true;
  imprimir "Despesa extra e retenção extra está no tipo de pagamento";
} senao{
  ehValido = false;
  imprimir "Despesa extra não está no tipo de pagamento";
}

//INICIO DA FONTE DE DESPESAS EXTRAS
se(ehValido){
  imprimir "--------------------RETENCOES DESPESAS EXTRAS -----------"
  mapaRetencoesDesp = [:];
  idsRetencoes = "0";
  
  fonteRetencoes = Dados.contabilidade.v1.retencoes.despesasExtras;
  camposRetencao = "despesaExtra(numeroCadastro(numero), exercicio(ano), entidade(id, nome), baixa(numeroDocumento, data, contaBancariaEntidade(conta(banco(numeroBanco), agencia(numeroAgencia, digitoAgencia), numero, digito))), especificacao), retencaoVinculo(id, credor(nome), valor, retencaoExercicio.receita.organograma.numero)"

  criterioRetencao = "despesaExtra.data >= $data_inicial and despesaExtra.data <= $data_final ";
  se(p_entidade != "") {criterioRetencao += " and despesaExtra.entidade.id in ($p_entidade) "}
  
  se(p_credor != "") { criterioRetencao += " and despesaExtra.credor.id in ($p_credor)"}
  se(p_conta_bancaria != "") { criterioRetencao+= " and despesaExtra.baixa.contaBancariaEntidade.id in ($p_conta_bancaria) "}
  se(num_despesex != "") { criterioRetencao += " and despesaExtra.numeroCadastro.numero in ($num_despesex)" }
  
  
  imprimir "Campos Retencao: $camposRetencao";
  imprimir "Criterio Retencao: $criterioRetencao";
  dadosRetencoes = fonteRetencoes.busca(campos: camposRetencao, criterio: criterioRetencao)

  percorrer (dadosRetencoes) { retencao ->
    idsRetencoes+= ", $retencao.retencaoVinculo.id"
    anoDoc = retencao.despesaExtra.exercicio.ano
    numDoc = retencao.despesaExtra.numeroCadastro.numero
    tipoDoc = "Despesa Extra";
    
    idEntidade = p_entidade != "" ? retencao.despesaExtra.entidade.id : 0
    
    chaveRetencoesDesp = [
      idRetencao: retencao.retencaoVinculo.id
    ]
    
    
    //numeroDotacao = "$organograma.$funcao.$subfuncao.$programa.$acao.$natureza.$recurso";
    mapaRetencoesDesp[chaveRetencoesDesp] = [
      idEntidade: idEntidade,
      nomeEntidade: retencao.despesaExtra.entidade.nome,
      numDoc: "$numDoc/$anoDoc",
      numPagamento: "$retencao.despesaExtra.baixa.numeroDocumento/$retencao.despesaExtra.baixa.data.ano",
      numero: numDoc,
      dataBaixa: retencao.despesaExtra.baixa.data.formatar("dd/MM/yyyy"),
      banco: retencao.despesaExtra.baixa.contaBancariaEntidade.conta.banco.numeroBanco,
      agencia: retencao.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia,
      digitoAgencia: retencao.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia,
      conta: retencao.despesaExtra.baixa.contaBancariaEntidade.conta.numero,
      digitoConta: retencao.despesaExtra.baixa.contaBancariaEntidade.conta.digito,
      tipoDoc: tipoDoc,
      dotacao_classif: utilitarios.formatarCampo(mascaraOrganograma, (""+retencao.retencaoVinculo.retencaoExercicio.receita.organograma.numero)),
      nomeCredor: retencao.retencaoVinculo.credor.nome,
      docBaixa: retencao.despesaExtra.baixa.numeroDocumento+"/"+retencao.despesaExtra.baixa.data.ano,,
      historico: retencao.despesaExtra.especificacao,
      valor: 0,
      descontos: retencao.retencaoVinculo.valor,
      listaAssinaturas: listaAssinaturas
    ]
  }
  //Retenções das despesas extras
  fonteRetencoesVinculos = Dados.contabilidade.v1.recursos.retencoesVinculos;
  filtroRetencoesVinculos = "retencaoVinculo.id in ($idsRetencoes)"
  
  dadosRetencoesVinculos = fonteRetencoesVinculos.busca(criterio: filtroRetencoesVinculos,campos: "recursoVinculo(valor, recurso(numero, descricao)), retencaoVinculo(id)")
  
  percorrer (dadosRetencoesVinculos) { recursos ->
    despEx = mapaRetencoesDesp[[idRetencao: recursos.retencaoVinculo.id]]
    dotacaoClassif = "$recursos.recursoVinculo.recurso.numero-$recursos.recursoVinculo.recurso.descricao"
    fonte.inserirLinha([
      idEntidade: despEx.idEntidade,
      nomeEntidade: despEx.nomeEntidade,
      numDoc: despEx.numDoc,
      numPagamento: despEx.numPagamento,
      numero: despEx.numero,
      dataBaixa: despEx.dataBaixa,
      banco: despEx.banco,
      agencia: despEx.agencia,
      digitoAgencia: despEx.digitoAgencia,
      conta: despEx.conta,
      digitoConta: despEx.digitoConta,
      tipoDoc: despEx.tipoDoc,
      dotacao_classif: dotacaoClassif,
      nomeCredor: despEx.nomeCredor,
      docBaixa: despEx.docBaixa,
      historico: despEx.historico,
      valor: recursos.recursoVinculo.valor,
      descontos: recursos.recursoVinculo.valor,
      listaAssinaturas: listaAssinaturas
    ])
  }
  
  
  /*RECEITAS EXTRAS DO EXERCICIO*/
  fonteReceitasExtrasExercicio = Dados.contabilidade.v1.receitasExtrasExercicio;
  campos = "entidade(id), exercicio(ano), id, receitaExtra(id)"
  criterio = "exercicio.ano = $exercicio"
  se (receita_extra != ""){
    criterio += " and id in ($receita_extra)";
  }
  //criterio = "exercicio.ano = $exercicio and id in ($receita_extra)"
  imprimir "criterio Receitaexercicio: $criterio"
  
  dadosReceitasExtrasExercicio = fonteReceitasExtrasExercicio.busca(criterio: criterio,campos: campos)
  mapaReceitaExtra = [:]
  percorrer (dadosReceitasExtrasExercicio) { r ->
    mapaReceitaExtra[[id: r.receitaExtra.id]] =[
      idReceita : r.receitaExtra.id
    ]
  }
  
  /*RETENCAO EXTRA DO EXERCICIO*/
  fonteRetencoesExercicios = Dados.contabilidade.v1.retencoesExercicios;
  campos = "entidade(id), exercicio(ano), retencao(id), id";
  criterio = "exercicio.ano = $exercicio";
  //criterio = "id in ($retencao_extra) and exercicio.ano = $exercicio";
  se (retencao_extra != ""){
    criterio += " and id in ($retencao_extra)";
  }
  imprimir "criterio Retencoesexercicio: $criterio"
  dadosRetencoesExercicios = fonteRetencoesExercicios.busca(criterio: criterio,campos:campos )
  mapaRetencaoExtra = [:]
  percorrer (dadosRetencoesExercicios) { r ->
    mapaRetencaoExtra[[id: r.retencao.id]] = [
      idRetencao: r.retencao.id
    ]
  }
  
  
  
  imprimir "--------------------DESPESAS EXTRAS----------------------";
  
  despExtras = Dados.contabilidade.v1.recursos.classificacoesDespesasExtras;
  camposDespExtras = "classificacaoDespesaExtra.despesaExtra(id, data, valor, numeroCadastro.numero, exercicio.ano, entidade(id,nome))";
  camposDespExtras += ", classificacaoDespesaExtra(receitaExtra.id, despesaExtra(valor, especificacao, credor(nome), baixa(data,numeroDocumento, contaBancariaEntidade(conta(banco(numeroBanco), agencia(numeroAgencia, digitoAgencia), digito, numero)))))";
  camposDespExtras += ", classificacaoDespesaExtra(retencao.id, retencao.descricao, tipo, receitaExtra.descricao)";
  camposDespExtras += ", recursoVinculo(valor, recurso(numero,descricao))";
  criterioDespesEx = "classificacaoDespesaExtra.despesaExtra.baixa.data >= $data_inicial and classificacaoDespesaExtra.despesaExtra.baixa.data <= $data_final ";
  
  se(p_entidade != "") {criterioDespesEx += " and classificacaoDespesaExtra.despesaExtra.entidade.id in ($p_entidade)"}
  se(p_credor != "") { criterioDespesEx += " and classificacaoDespesaExtra.despesaExtra.credor.id in ($p_credor)"}
  se(p_conta_bancaria != "") { criterioDespesEx+= " and classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.id in ($p_conta_bancaria) "} 
  
  se(num_despesex != "") { criterioDespesEx += " and classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero in ($num_despesex) " }
  
  se(p_recurso != "") { criterioDespesEx += " and recursoVinculo.recurso.id in ($p_recurso)" }
  
  ordenacao = "classificacaoDespesaExtra.id";
  imprimir "Critérios DespExtra: " + criterioDespesEx;
  despExtras = despExtras.busca(campos: camposDespExtras, criterio: criterioDespesEx, ordenacao: ordenacao);
  
  //INICIO DO PREENCHIMENTO DAS DESPESAS EXTRAS
  percorrer(despExtras){ despExtra ->
    se(despExtra.classificacaoDespesaExtra.tipo == "RECEITA_EXTRA" &&
       (""+receita_extra).expressao(~/[\[\]]/).substituirPor("") != "" &&
       !mapaReceitaExtra[[id:despExtra.classificacaoDespesaExtra.receitaExtra.id]]){
      imprimir "continuar receita $despExtra.classificacaoDespesaExtra.tipo e id "  + despExtra.classificacaoDespesaExtra.receitaExtra.id
      continuar();
    } 
    se(despExtra.classificacaoDespesaExtra.tipo == "RETENCAO_EXTRA" &&
       (""+retencao_extra).expressao(~/[\[\]]/).substituirPor("") != "" &&
       !mapaRetencaoExtra[[id:despExtra.classificacaoDespesaExtra.retencao.id]]){
      imprimir "continuar despesa $despExtra.classificacaoDespesaExtra.tipo e id "  + despExtra.classificacaoDespesaExtra.retencao.id
      continuar();
    }
    recurso = utilitarios.formatarCampo(mascaraRecurso,(""+despExtra.recursoVinculo.recurso.numero))
    se(despExtra.classificacaoDespesaExtra.tipo == "RECEITA_EXTRA"){
        dotacao_classif = recurso + "-" + despExtra.classificacaoDespesaExtra.receitaExtra.descricao;
        tipo = "T";
        tipoDoc = "Despesa Extra";
    }senao{
      dotacao_classif = recurso + "-" + despExtra.classificacaoDespesaExtra.retencao.descricao;
      tipo = "D";
      tipoDoc = "Retenção Extra";
    }
    imprimir "Inserindo $despExtra.classificacaoDespesaExtra.tipo, descricao -> $dotacao_classif"
    anoDoc = despExtra.classificacaoDespesaExtra.despesaExtra.exercicio.ano;
    numDoc = despExtra.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero + "/" + anoDoc
    idEntidade = p_entidade != "" ? despExtra.classificacaoDespesaExtra.despesaExtra.entidade.id : 0
    se(tipo in (tipo_pagamento)){
      fonte.inserirLinha([
        idEntidade: despExtra.classificacaoDespesaExtra.despesaExtra.entidade.id,
        nomeEntidade:despExtra.classificacaoDespesaExtra.despesaExtra.entidade.nome,
        numDoc : numDoc,
        numPagamento : numDoc,
        numero : despExtra.classificacaoDespesaExtra.despesaExtra.numeroCadastro.numero,
        dataBaixa : despExtra.classificacaoDespesaExtra.despesaExtra.baixa.data.formatar("dd/MM/yyyy"),
        banco: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.banco.numeroBanco,
        agencia : despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia, 
        digitoAgencia : despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia,
        conta: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.numero,
        digitoConta: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.digito,
        tipoDoc: tipoDoc,
        dotacao_classif: dotacao_classif,
        nomeCredor: despExtra.classificacaoDespesaExtra.despesaExtra.credor.nome,
        docBaixa: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.numeroDocumento,
        historico : despExtra.classificacaoDespesaExtra.despesaExtra.especificacao,
        valor: despExtra.recursoVinculo.valor, //despExtra.classificacaoDespesaExtra.despesaExtra.valor,
        descontos: 0,
        listaAssinaturas: listaAssinaturas
      ]);
    }
  }
}
retornar fonte