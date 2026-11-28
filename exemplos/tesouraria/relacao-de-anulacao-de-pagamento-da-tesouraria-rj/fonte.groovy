//DESENVOLVIDO POR: NEEMIAS 01/04/2019
//EDITADO POR: ISAC 14/12/2021

//COMPONENTES
//utilitarios = Scripts.utilitarios_tesouraria_cloud.importar();
utilitarios = Scripts.util_tesouraria_cloud_custom.importar();

//INICIO DEFINIÇÃO DO ESQUEMA 
esquema = [
  idEntidade : Esquema.numero,
  nomeEntidade : Esquema.caracter,
  numAnl: Esquema.caracter,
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
  imprimir "--------------RETENCOES DAS ANULACOES DE LIQUIDACOES-----------------------"
  
  //RETENCOES DAS LIQUIDACOES
  fonteRetencoes = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes;
  camposRetencao = "anulacao(numeroCadastro.numero, anulacao(exercicio.ano, motivo, data, valor), liquidacao(empenho.credor.nome, id, entidade(id,nome), exercicio(ano), especificacao, valor, data, numeroCadastro(numero), empenho(id, exercicio.ano, numeroCadastro.numero, despesa(acao(numero), subfuncao(numero), funcao(numero), organograma(numero), programa(numero), natureza(numero)), recursoVinculo(recurso(numero))))), retencaoVinculo(valor, lancada, id, retencaoExercicio(retencao(descricao), exercicio(ano)))"
  
  criterioRetencao = "anulacao.data >= $data_inicial and anulacao.data <= $data_final ";
  se(p_entidade != "") {criterioRetencao += "and anulacao.entidade.id in ($p_entidade)"}
  se(p_conta_bancaria != ""){//Se conta bancária estiver preenchido não trazer as retenções
    criterioRetencao += " and 1 = 2";
  }
  imprimir "Campos Retencao: $camposRetencao";
  imprimir "Criterio Retencao: $criterioRetencao";
  dadosRetencoes = fonteRetencoes.busca(campos: camposRetencao, criterio: criterioRetencao)
  
  percorrer (dadosRetencoes) { retencao ->
    imprimir "Retencao liquidacao:  $retencao"
    anoPagamento = retencao.anulacao.liquidacao.exercicio.ano
    numPagamento = retencao.anulacao.liquidacao.numeroCadastro.numero + "/" + anoPagamento;
    
    anoDoc = retencao.anulacao.liquidacao.empenho.exercicio.ano;
    numDoc = retencao.anulacao.liquidacao.empenho.numeroCadastro.numero + "/" + anoDoc;
    se(retencao.anulacao.liquidacao.exercicio.ano != retencao.anulacao.liquidacao.empenho.exercicio.ano){
      tipoDoc = "Resto";
    } senao{
      tipoDoc = "Empenho";
    }
    /*FILTROS QUE NAO POSSUEM NA FONTE*/
    se(p_organograma != "" && !retencao.anulacao.liquidacao.empenho.despesa.organograma.id in (p_organograma)){ continuar(); }
    se(p_programa != "" && !retencao.anulacao.liquidacao.empenho.despesa.programa.id in (p_programa)){ continuar(); }
    se(p_acao != "" && !retencao.anulacao.liquidacao.empenho.despesa.acao.id in (p_acao)){ continuar(); }
    se(p_funcao != "" && !retencao.anulacao.liquidacao.empenho.despesa.funcao.id in (p_funcao)){ continuar(); }
    se(p_subfuncao != "" && !retencao.anulacao.liquidacao.empenho.despesa.subfuncao.id in (p_subfuncao)){ continuar(); }
    se(p_natureza != "" && !retencao.anulacao.liquidacao.empenho.natureza.id in (p_natureza)){ continuar(); }
    se(p_recurso != "" && !retencao.anulacao.liquidacao.empenho.recursoVinculo.recurso.id in (p_recurso)){ continuar(); }
    se(p_credor != "" && !retencao.anulacao.liquidacao.empenho.credor.id in (p_credor)){ continuar(); }
    se(num_empenhos != "" && !retencao.anulacao.liquidacao.empenho.numeroCadastro.numero in (num_empenhos)){ continuar(); } 
    se(num_liquidacoes != "" && !retencao.anulacao.liquidacao.id in (num_liquidacoes)){ continuar(); }
    
    se(("E" in (tipo_pagamento)) && !("R" in (tipo_pagamento))){
      se (retencao.anulacao.liquidacao.empenho.exercicio.ano <= exercicio){ continuar(); }
    }
    se(("R" in (tipo_pagamento)) && !("E" in (tipo_pagamento))){
      se(retencao.anulacao.liquidacao.empenho.exercicio.ano > exercicio) { continuar(); }
    }
    
    /*FIM DOS FILTROS*/
    
    organograma = utilitarios.formatarCampo(mascaraOrganograma, (""+retencao.anulacao.liquidacao.empenho.despesa.organograma.numero));
    natureza = utilitarios.formatarCampo(mascaraNaturezaDespesa,(""+retencao?.anulacao?.liquidacao?.empenho?.despesa?.natureza?.numero?:"00000000000000"));
    recurso = utilitarios.formatarCampo(mascaraRecurso,(""+retencao.anulacao.liquidacao.empenho.recursoVinculo.recurso.numero));
    
    funcao = ("00"+retencao.anulacao.liquidacao.empenho.despesa.funcao.numero).direita(2);
    subfuncao = ("000" + retencao.anulacao.liquidacao.empenho.despesa.subfuncao.numero).direita(3);
    programa = ("0000"+retencao.anulacao.liquidacao.empenho.despesa.programa.numero).direita(4);
    acao= (""+retencao.anulacao.liquidacao.empenho.despesa.acao.numero).subTexto(0,1) + "." + (""+retencao.anulacao.liquidacao.empenho.despesa.acao.numero).subTexto(1,3);
    
    numeroDotacao = "$organograma.$funcao.$subfuncao.$programa.$acao.$natureza.$recurso";
    idEntidade = p_entidade != "" ? retencao.anulacao.liquidacao.entidade.id : 0
    numAnl = retencao?.anulacao?.numeroCadastro?.numero?:0 + "/" + retencao.anulacao.anulacao.exercicio.ano;
    imprimir "$numAnl"
    chave = [id: retencao.anulacao.liquidacao.numeroCadastro.numero]
    se(mapaRetencaoLiq[chave]){
      mapaRetencaoLiq[chave].descontos += retencao.retencaoVinculo.valor;
      mapaRetencaoLiq[chave].valor += retencao.retencaoVinculo.valor;
    }senao{
      mapaRetencaoLiq[chave] = [
        idEntidade: retencao.anulacao.liquidacao.entidade.id,
        nomeEntidade: retencao.anulacao.liquidacao.entidade.nome,
        numAnl : numAnl,
        numDoc: numDoc,
        numPagamento: numPagamento,
        numero: retencao.anulacao.numeroCadastro.numero,
        dataBaixa: retencao.anulacao.anulacao.data.formatar("dd/MM/yyyy"),
        banco: "",
        agencia: "", 
        digitoAgencia: "",
        conta: "",
        digitoConta: "",
        tipoDoc: tipoDoc,
        dotacao_classif: numeroDotacao,
        nomeCredor: retencao.anulacao.liquidacao.empenho.credor.nome,
        docBaixa: "",
        historico: retencao.anulacao.anulacao.motivo,
        valor: retencao.anulacao.anulacao.valor,
        descontos: retencao.retencaoVinculo.valor
      ]
    }
  }
  mapaRetencaoLiq.each(){ k, v ->
    fonte.inserirLinha([
      idEntidade: v.idEntidade,
      nomeEntidade: v.nomeEntidade,
      numDoc: v.numDoc,
      numAnl: v.numAnl,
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
  
  imprimir "--------------ANULACAO VINCULOS PAGAMENTOS LIQUIDACOES-----------------"
  
  pagLiq = Dados.contabilidade.v1.anulacoes.vinculosPagamentosLiquidacoes;
  camposliquid = "anulacaoPagamento(numeroCadastro.numero, valorTotalRetencao, anulacao(exercicio.ano, data, valor, motivo)), valor, pagamentoLiquidacao(pagamento(id, data, valorTotalPagamento, entidade(id,nome), exercicio(ano), baixa(valor, numeroDocumento, contaBancariaEntidade(conta(banco(numeroBanco), agencia(numeroAgencia, digitoAgencia), numero, digito))), numeroCadastro(numero))";
  camposliquid += ", liquidacao(exercicio.ano, numeroCadastro.numero, entidade.id,empenho(id, data, exercicio.ano, especificacao, numeroCadastro(numero), credor(id,nome), despesa(programa(numero), acao(numero), organograma(numero), funcao(numero), subfuncao(numero), natureza(numero)), recursoVinculo(recurso(numero)))))";
  criteriosliquid = "anulacaoPagamento.anulacao.data >= $data_inicial and anulacaoPagamento.anulacao.data <= $data_final ";
  
  se(("E" in (tipo_pagamento)) && !("R" in (tipo_pagamento))){
    criteriosliquid += " and pagamentoLiquidacao.liquidacao.empenho.exercicio.ano >= $exercicio";
  }
  se(("R" in (tipo_pagamento)) && !("E" in (tipo_pagamento))){
    criteriosliquid += " and pagamentoLiquidacao.liquidacao.empenho.exercicio.ano < $exercicio";
  }
  se(p_entidade != "") {criteriosliquid += " and pagamentoLiquidacao.pagamento.entidade.id in ($p_entidade) "}
  se(p_organograma != "") { criteriosliquid += " and pagamentoLiquidacao.liquidacao.empenho.despesa.organograma.id in ($p_organograma)" }
  
  se(p_programa != "") { criteriosliquid += " and pagamentoLiquidacao.liquidacao.empenho.despesa.programa.id in ($p_programa)" }
  se(p_acao != "") { criteriosliquid += " and pagamentoLiquidacao.liquidacao.empenho.despesa.acao.id in ($p_acao)" }
  se(p_funcao != "") { criteriosliquid += " and pagamentoLiquidacao.liquidacao.empenho.despesa.funcao.id in ($p_funcao)" }
  se(p_subfuncao != "") { criteriosliquid += " and pagamentoLiquidacao.liquidacao.empenho.despesa.subfuncao.id in ($p_subfuncao)" }
  se(p_natureza != "") { criteriosliquid += " and pagamentoLiquidacao.liquidacao.empenho.natureza.id in ($p_natureza)" }
  se(p_recurso != "") { criteriosliquid += " and pagamentoLiquidacao.liquidacao.empenho.recursoVinculo.recurso.id in ($p_recurso)" }
  
  se(p_credor != "") { criteriosliquid += " and pagamentoLiquidacao.liquidacao.empenho.credor.id in ($p_credor)"}
  se(p_conta_bancaria != "") { criteriosliquid+= " and pagamentoLiquidacao.pagamento.baixa.contaBancariaEntidade.id in ($p_conta_bancaria) "}
  se(num_empenhos != "") { criteriosliquid += " and pagamentoLiquidacao.liquidacao.empenho.numeroCadastro.numero in ($num_empenhos)" } 
  se(num_pagamentos != "") { criteriosliquid += " and pagamentoLiquidacao.pagamento.numeroCadastro.numero in ($num_pagamentos)" } 
  
  ordenacaoliquid = "anulacaoPagamento.anulacao.data, pagamentoLiquidacao.liquidacao.empenho.exercicio.ano, pagamentoLiquidacao.liquidacao.empenho.numeroCadastro.numero";
  imprimir "Critérios liquid: $criteriosliquid";
  imprimir "Campos: $camposliquid";
  pagLiq = pagLiq.busca(campos: camposliquid, criterio: criteriosliquid, ordenacao: ordenacaoliquid);
  
  //INSERIR NA LINHA AS ANULACOES DE PAGAMENTO
  percorrer(pagLiq){ liquid ->
    imprimir "Anulacao pag Vinc Liquidacao: $liquid"
    organograma = utilitarios.formatarCampo(mascaraOrganograma, (""+liquid.pagamentoLiquidacao.liquidacao.empenho.despesa.organograma.numero));
    natureza = utilitarios.formatarCampo(mascaraNaturezaDespesa,(""+liquid?.pagamentoLiquidacao?.liquidacao?.empenho?.despesa?.natureza?.numero?:"00000000000000"));
    
    recurso = utilitarios.formatarCampo(mascaraRecurso,(""+liquid.pagamentoLiquidacao.liquidacao.empenho.recursoVinculo.recurso.numero));
    
    funcao = ("00"+liquid.pagamentoLiquidacao.liquidacao.empenho.despesa.funcao.numero).direita(2);
    subfuncao = ("000" + liquid.pagamentoLiquidacao.liquidacao.empenho.despesa.subfuncao.numero).direita(3);
    programa = ("0000"+liquid.pagamentoLiquidacao.liquidacao.empenho.despesa.programa.numero).direita(4);
    acao= (""+liquid.pagamentoLiquidacao.liquidacao.empenho.despesa.acao.numero).subTexto(0,1) + "." + (""+liquid.pagamentoLiquidacao.liquidacao.empenho.despesa.acao.numero).subTexto(1,3);
    
    numeroDotacao = "$organograma.$funcao.$subfuncao.$programa.$acao.$natureza.$recurso";
    tipoDoc = "Empenho";
    se ( liquid.pagamentoLiquidacao.pagamento.exercicio.ano != liquid.pagamentoLiquidacao.liquidacao.empenho.exercicio.ano){
      tipoDoc = "Resto"
    }
    numAnl = liquid?.anulacaoPagamento?.numeroCadastro?.numero?:0 + "/" + liquid.anulacaoPagamento.anulacao.exercicio.ano
    numDoc = liquid.pagamentoLiquidacao.liquidacao.empenho.numeroCadastro.numero + "/" + liquid.pagamentoLiquidacao.liquidacao.empenho.exercicio.ano;
    
    idEntidade = p_entidade != "" ? liquid.pagamentoLiquidacao.pagamento.entidade.id : 0
    valor = liquid.anulacaoPagamento.anulacao.valor;
    fonte.inserirLinha([
      idEntidade: liquid.pagamentoLiquidacao.pagamento.entidade.id,
      nomeEntidade: liquid.pagamentoLiquidacao.pagamento.entidade.nome,
      numAnl : numAnl,
      numDoc : numDoc,
      numero : liquid.pagamentoLiquidacao.liquidacao.empenho.numeroCadastro.numero,
      numPagamento : liquid.pagamentoLiquidacao.liquidacao.numeroCadastro.numero + "/" + liquid.pagamentoLiquidacao.liquidacao.exercicio.ano,
      dataBaixa : liquid.pagamentoLiquidacao.pagamento.data.formatar("dd/MM/yyyy"),
      banco: liquid.pagamentoLiquidacao.pagamento.baixa.contaBancariaEntidade.conta.banco.numeroBanco,
      agencia : liquid.pagamentoLiquidacao.pagamento.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia,
      digitoAgencia : liquid.pagamentoLiquidacao.pagamento.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia,
      conta: liquid.pagamentoLiquidacao.pagamento.baixa.contaBancariaEntidade.conta.numero,
      digitoConta: liquid.pagamentoLiquidacao.pagamento.baixa.contaBancariaEntidade.conta.digito,
      tipoDoc: tipoDoc,
      dotacao_classif: numeroDotacao,
      nomeCredor: liquid.pagamentoLiquidacao.liquidacao.empenho.credor.nome,
      docBaixa: liquid.pagamentoLiquidacao.pagamento.baixa.numeroDocumento,
      historico : liquid.anulacaoPagamento.anulacao.motivo,
      valor: valor,
      descontos: liquid.anulacaoPagamento.valorTotalRetencao,
      listaAssinaturas: listaAssinaturas
    ])
  } 
}

//INICIO DA FONTE DE DESPESAS EXTRAS
se(("D" in (tipo_pagamento))||("T" in (tipo_pagamento))){
  ehValido = true;
  imprimir "Despesa extra e retenção extra está no tipo de pagamento";
} senao{
  ehValido = false;
  imprimir "Despesa extra não está no tipo de pagamento";
}

se(ehValido){
  imprimir "--------------------DESPESAS EXTRAS----------------------";
  
  despExtras = Dados.contabilidade.v1.anulacoes.despesasExtras;
  camposDespExtras = "anulacao.exercicio.ano, numeroCadastro.numero, despesaExtra(entidade(id, nome), exercicio(ano), numeroCadastro(numero), baixa(data, contaBancariaEntidade(conta(agencia(numeroAgencia, digitoAgencia), banco(numeroBanco), numero, digito)), numeroDocumento), especificacao, valor, credor(nome))";
  
  criterioDespesEx = "despesaExtra.baixa.data >= $data_inicial and despesaExtra.baixa.data <= $data_final ";
  
  se(p_entidade != "") {criterioDespesEx += " and despesaExtra.entidade.id in ($p_entidade)"}
  se(p_credor != "") { criterioDespesEx += " and despesaExtra.credor.id in ($p_credor)"}
  se(p_conta_bancaria != "") { criterioDespesEx+= " and despesaExtra.baixa.contaBancariaEntidade.id in ($p_conta_bancaria) "} 
  
  se(num_despesex != "") { criterioDespesEx += " and despesaExtra.numeroCadastro.numero in ($num_despesex) " }
  
  ordenacao = "despesaExtra.numeroCadastro.numero";
  imprimir "Critérios DespExtra: " + criterioDespesEx;
  despExtras = despExtras.busca(campos: camposDespExtras, criterio: criterioDespesEx, ordenacao: ordenacao);
  
  //INICIO DO PREENCHIMENTO DAS DESPESAS EXTRAS
  percorrer(despExtras){ despExtra ->
    imprimir "anulacao despesa extra: $despExtra"
    anoDoc = despExtra.despesaExtra.exercicio.ano;
    numDoc = despExtra.despesaExtra.numeroCadastro.numero + "/" + anoDoc
    idEntidade = p_entidade != "" ? despExtra.despesaExtra.entidade.id : 0
    numAnl = despExtra?.numeroCadastro?.numero?:0 + "/" + despExtra.anulacao.exercicio.ano;
    se(tipo in (tipo_pagamento)){
      fonte.inserirLinha([
        idEntidade: despExtra.despesaExtra.entidade.id,
        nomeEntidade:despExtra.despesaExtra.entidade.nome,
        numAnl: numAnl,
        numDoc : numDoc,
        numPagamento : numDoc,
        numero : despExtra.despesaExtra.numeroCadastro.numero,
        dataBaixa : despExtra.despesaExtra.baixa.data.formatar("dd/MM/yyyy"),
        banco: despExtra.despesaExtra.baixa.contaBancariaEntidade.conta.banco.numeroBanco,
        agencia : despExtra.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.numeroAgencia, 
        digitoAgencia : despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.agencia.digitoAgencia,
        conta: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.numero,
        digitoConta: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.contaBancariaEntidade.conta.digito,
        tipoDoc: tipoDoc,
        dotacao_classif: dotacao_classif,
        nomeCredor: despExtra.classificacaoDespesaExtra.despesaExtra.credor.nome,
        docBaixa: despExtra.classificacaoDespesaExtra.despesaExtra.baixa.numeroDocumento,
        historico : despExtra.classificacaoDespesaExtra.despesaExtra.especificacao,
        valor: despExtra.classificacaoDespesaExtra.despesaExtra.valor,
        descontos: 0,
        listaAssinaturas: listaAssinaturas
      ]);
    }
  }
}


retornar fonte