//EDITADO POR pedro.correa EM 06/05/2025 PARA ATENDER O TICKET 50171 - FAZENDO COM QUE ANULAÇÕES SEM NÚMERO DE CADASTRO NÃO VENHAM

/******************************************************************************************************************************
	Declaração de parâmetros, variáveis e fonte
******************************************************************************************************************************/
ids 				= parametros.id.selecionados.valor
isAmbiente 			= (Integer.valueOf(ids[0]) == 0) ? false : true 
p_entidades 		= parametros.p_entidades?.selecionados?.valor?.join(", ")?:nulo;
p_exercicio 		= parametros.p_exercicio?.valor?:nulo;
p_empenhos 			= parametros.p_empenhos?.selecionados?.valor?.join(", ")?:nulo;
p_assinaturas 		= parametros.p_assinaturas?.selecionado?.valor?:nulo;
objDados 			= [];
valorTotalRetido 	= 0.0;

esquema = [
  data: Esquema.data,
  origem: Esquema.caracter,
  numeroEmpenho: Esquema.caracter,
  historico: Esquema.caracter,
  valor: Esquema.numero,
  sequencial: Esquema.caracter,
  listaDocFiscais: Esquema.lista(Esquema.objeto([
     sigla: Esquema.caracter,
     numero: Esquema.caracter,
     valor: Esquema.numero
  ])),
  objetoDadosEmpenho: Esquema.objeto([
    tipo: Esquema.caracter,
    identificador: Esquema.caracter,
    orgao: Esquema.caracter,
    unidade: Esquema.caracter,
    despesa: Esquema.caracter,
    elemento: Esquema.caracter,
    detalhamento: Esquema.caracter,
    recurso: Esquema.caracter,
    credor: Esquema.caracter,
    objeto: Esquema.caracter
  ]),
  listaAssinaturas: Esquema.lista(Esquema.objeto([
      nome: Esquema.caracter,
      funcao: Esquema.caracter,
      complemento: Esquema.caracter,
      ordem: Esquema.caracter
  ])),
  listaBaixas: Esquema.lista(Esquema.objeto([
	transacao: Esquema.caracter,
    numeroBaixa: Esquema.caracter,
    valorBaixa: Esquema.numero,
    conta: Esquema.caracter,
    tipoConta: Esquema.caracter,
    recurso: Esquema.caracter,
    valorRecurso: Esquema.numero
  ])),
  valorTotalRetido: Esquema.numero
];

fonte = Dados.dinamico.v2.novo(esquema);

se(!isAmbiente && (p_entidades==nulo || p_exercicio == nulo || p_empenhos == nulo)){
suspender("É necessário preencher os parâmetros entidade, exercício e empenhos")
}
/******************************************************************************************************************************
	Busca dados de assinaturas
******************************************************************************************************************************/
dadosAssinaturas = [];

tentar {
  se(p_assinaturas){
    filtroAssinatura = "grupoConfiguracaoAssinatura.id = $p_assinaturas"
    dadosAssinatura = Dados.contabilidade.v1.assinatura.busca(criterio: filtroAssinatura,campos: "ordem, assinante(nome, funcao, complemento)")
    percorrer (dadosAssinatura) {
      dadosAssinaturas << [
        nome: item.assinante.nome,
        funcao: item.assinante.funcao,
        complemento: item.assinante.complemento,
        ordem: item.ordem
      ];
    }
  }
} tratar {
  imprimir "Erro ao coletar dados da fonte de assinaturas. [$excecao]"
}

/******************************************************************************************************************************
	Busca dados de empenhos
******************************************************************************************************************************/
tentar{
  if(isAmbiente){
    criterioEmpenhos = "id in (${ids.join(",")})";
  }else{
    criterioEmpenhos = "entidade.id in ($p_entidades) and exercicio.ano = $p_exercicio and numeroCadastro.numero in ($p_empenhos)";
  }
  fonteEmpenho = Dados.contabilidade.v1.empenhos.busca(criterio: criterioEmpenhos, campos: "id, tipo, identificador, exercicio.ano, especificacao, numeroCadastro.numero, valor, natureza.descricao, natureza.numero, despesa(organograma(descricao, numero), numero), credor.nome, despesa.natureza.numero, recursoVinculo.recurso.numero, recursoVinculo.recurso.descricao, despesa.natureza.naturezaDespesaPai.numero,despesa.natureza.naturezaDespesaPai.descricao, exercicio.ano, data, despesa(numero, natureza(numero, descricao), organograma(numero, descricao, organogramaPai(numero, descricao))), natureza(numero, descricao), recursoVinculo.recurso(numero, descricao), credor.nome, especificacao")
  percorrer(fonteEmpenho) {
    valorTotalRetido = 0;
    dadosEmpenho = [
      tipo: item.tipo,
      identificador: item.identificador,
      orgao: item.despesa.organograma.organogramaPai.numero + " - " + item.despesa.organograma.organogramaPai.descricao,
      unidade: item.despesa.organograma.numero + " - " + item.despesa.organograma.descricao,
      despesa: item.despesa.numero,
      elemento: item.despesa.natureza.numero + " - " + item.despesa.natureza.descricao,
      detalhamento: item.natureza.numero + " - " + item.natureza.descricao,
      recurso: item.recursoVinculo.recurso.numero + " - " + item.recursoVinculo.recurso.descricao,
      credor: item.credor.nome,
      objeto: item.especificacao
    ];
      
    objDados << [
      //cabeçalho
      objetoDadosEmpenho: dadosEmpenho,
      //corpo objetos
      data: item.data,
      origem: "Empenho",
      numeroEmpenho: item.numeroCadastro.numero + "/" + item.exercicio.ano,
      historico: "Emissão de Empenho",
      valor: item.valor,   
      sequencial: item.numeroCadastro.numero + "/" + item.exercicio.ano,
      listaDocFiscais: [] ,
      listaAssinaturas: dadosAssinaturas,
      valorTotalRetido: valorTotalRetido
    ];
  }
} tratar {
  imprimir "Erro ao coletar dados da fonte de empenhos. [$excecao]"
}

/******************************************************************************************************************************
	Busca dados de em liquidação de empenhos
******************************************************************************************************************************/
tentar {
  if(isAmbiente){
    criterioEmLiqEmpenhos = "empenho.id in (${ids.join(",")})";
  }else{
    criterioEmLiqEmpenhos = "empenho.entidade.id in ($p_entidades) and empenho.exercicio.ano = $p_exercicio and empenho.numeroCadastro.numero in ($p_empenhos)";
  }
  fonteEmLiquidacao = Dados.contabilidade.v1.emliquidacoesEmpenhos.busca(criterio: criterioEmLiqEmpenhos, campos: "empenho.exercicio.ano, id, empenho.numeroCadastro.numero, data, valor, numeroCadastro.numero, exercicio.ano")  
  percorrer(fonteEmLiquidacao){ item ->
    valorTotalRetido = 0;
    documentos = [];
  
    retencoes = Dados.contabilidade.v1.retencoes.emliquidacoes.busca(criterio: "emLiquidacao.id = $item.id", campos: "retencaoVinculo.valor, retencaoVinculo.retencaoExercicio.retencao.descricao");  
    percorrer(retencoes){ ret ->
      imprimir ret.retencaoVinculo.valor
      valorTotalRetido += ret.retencaoVinculo.valor;
      documentos << [
         sigla: ret.retencaoVinculo.retencaoExercicio.retencao.descricao,
         numero: "",
         valor: ret.retencaoVinculo.valor
      ];
    }  
    
    objDados << [
      data: item.data,
      origem: "Em Liquidação de Empenho",
      numeroEmpenho: item.empenho.numeroCadastro.numero +"/"+ item.empenho.exercicio.ano,
      historico: "Em Liquidação de Empenho",
      valor: item.valor,
      sequencial: item.numeroCadastro.numero +"/"+ item.exercicio.ano,
      listaDocFiscais: documentos,
      listaAssinaturas: dadosAssinaturas,
      listaBaixas: [],
      valorTotalRetido: valorTotalRetido
    ];  
  } 
} tratar {
  imprimir "Erro ao coletar dados da fonte de em liquidação de empenhos. [$excecao]"
}

/******************************************************************************************************************************
	Busca dados de liquidação de empenhos
******************************************************************************************************************************/
tentar {
  if(isAmbiente){
    criterioLiqEmpenhos = "empenho.id in (${ids.join(",")})";
  }else{
    criterioLiqEmpenhos = "empenho.entidade.id in ($p_entidades) and empenho.exercicio.ano = $p_exercicio and empenho.numeroCadastro.numero in ($p_empenhos)";
  }
  fonteLiquidacao = Dados.contabilidade.v1.liquidacoesEmpenhos.busca(criterio: criterioLiqEmpenhos, campos: "empenho.exercicio.ano, id, empenho.exercicio.ano, empenho.numeroCadastro.numero, data, valor, numeroCadastro.numero, exercicio.ano")  
  percorrer(fonteLiquidacao){ item ->
    valorTotalRetido = 0;
    documentos = [];
    
    comprovantes = Dados.contabilidade.v1.comprovantesLiquidacoes.busca(criterio: "liquidacao.id = $item.id", campos: "comprovanteVinculo(valor, comprovante(numero, tipo.descricao))");
    percorrer(comprovantes){ comp ->
      documentos << [
         sigla: comp.comprovanteVinculo.comprovante.tipo.descricao,
         numero: comp.comprovanteVinculo.comprovante.numero,
         valor: comp.comprovanteVinculo.valor   
      ];
    }
  
    retencoes = Dados.contabilidade.v1.retencoes.liquidacoes.busca(criterio: "liquidacao.id = $item.id", campos: "retencaoVinculo.valor, retencaoVinculo.retencaoExercicio.retencao.descricao");  
    percorrer(retencoes){ ret ->
      imprimir ret.retencaoVinculo.valor
      valorTotalRetido += ret.retencaoVinculo.valor;
      documentos << [
         sigla: ret.retencaoVinculo.retencaoExercicio.retencao.descricao,
         numero: "",
         valor: ret.retencaoVinculo.valor
      ];
    }  
    
    objDados << [
      data: item.data,
      origem: "Liquidação de Empenho",
      numeroEmpenho: item.empenho.numeroCadastro.numero +"/"+ item.empenho.exercicio.ano,
      historico: "Liquidação de Empenho",
      valor: item.valor,
      sequencial: item.numeroCadastro.numero +"/"+ item.exercicio.ano,
      listaDocFiscais: documentos,
      listaAssinaturas: dadosAssinaturas,
      listaBaixas: [],
      valorTotalRetido: valorTotalRetido
    ];  
  } 
} tratar {
  imprimir "Erro ao coletar dados da fonte de liquidação de empenhos. [$excecao]"
}

/******************************************************************************************************************************
	Busca dados de pagamentos de empenhos
******************************************************************************************************************************/
tentar {
  if(isAmbiente){
    criterioPagEmpenhos = "empenho.id in (${ids.join(",")})";
  }else{
    criterioPagEmpenhos = "empenho.entidade.id in ($p_entidades) and empenho.exercicio.ano = $p_exercicio and empenho.numeroCadastro.numero in ($p_empenhos)";
  }
  fontePagamentos = Dados.contabilidade.v1.pagamentosEmpenhos.busca(criterio: criterioPagEmpenhos, campos: "entidade.id, exercicio.ano, numeroCadastro.numero, empenho.exercicio.ano,id, empenho.exercicio.ano, empenho.numeroCadastro.numero, data, valorTotalPagamento, valorTotalRetencao")
  
  percorrer(fontePagamentos){ item ->
    valorTotalRetido = 0;
      /* Dados Baixa */
      dadosPagamentos = Dados.contabilidade.v1.recursos.pagamentos.busca(criterio: "pagamento.entidade.id in ($item.entidade.id) and pagamento.empenho.numeroCadastro.numero in ($item.empenho.numeroCadastro.numero) and pagamento.empenho.exercicio.ano = $item.empenho.exercicio.ano and pagamento.numeroCadastro.numero = $item.numeroCadastro.numero and pagamento.exercicio.ano = $item.exercicio.ano", campos: "pagamento(baixa(numeroDocumento, valor, transacaoFinanceiraExercicio(transacaoFinanceira(descricao)), contaBancariaEntidade(descricao, contaCorrente, contaPoupanca, conta(numero, digito, tipo, agencia(numeroAgencia, digitoAgencia), banco(nome, numeroBanco)))), data, valorTotalPagamento, valorTotalRetencao), recursoVinculo(valor, recurso(tipo, numero, descricao))")
      listaBaixas = []; 
      percorrer (dadosPagamentos) { itemPagamentos ->
        objConta = itemPagamentos.pagamento.baixa.contaBancariaEntidade.conta;
        conta = "$objConta.banco.nome $objConta.agencia.numeroAgencia-$objConta.agencia.digitoAgencia $objConta.numero-$objConta.digito"; 
        conta = conta.expressao(~/\-$/).substituirPor("");
        conta = conta.expressao(~/\- /).substituirPor("");
        listaBaixas << [	
            transacao: itemPagamentos.pagamento.baixa.transacaoFinanceiraExercicio.transacaoFinanceira.descricao,
            numeroBaixa: itemPagamentos.pagamento.baixa.numeroDocumento,
            valorBaixa: itemPagamentos.pagamento.baixa.valor,
            conta: conta,
            tipoConta: itemPagamentos.pagamento.baixa.contaBancariaEntidade.conta.tipo,
            recurso: itemPagamentos.recursoVinculo.recurso.numero,
            valorRecurso: itemPagamentos.recursoVinculo.valor
          ];
      }
      
     objDados << [
      data: item.data,
      origem: "Pagamento",
      numeroEmpenho: item.empenho.numeroCadastro.numero +"/"+ item.empenho.exercicio.ano,
      historico: "Pagamento de Empenho",
      valor: item.valorTotalPagamento,
      sequencial: item.numeroCadastro.numero +"/"+ item.exercicio.ano,
      listaDocFiscais: [],
      listaAssinaturas: dadosAssinaturas,
      listaBaixas: listaBaixas,
      valorTotalRetido: valorTotalRetido
    ];   
  }
} tratar {
  imprimir "Erro ao coletar dados da fonte de pagamentos de empenhos. [$excecao]"
}

/******************************************************************************************************************************
	Busca dados de anulação de pagamentos empenhos
******************************************************************************************************************************/
tentar {
  if(isAmbiente){
    criterioAnlPagEmpenhos = "pagamento.empenho.id in (${ids.join(",")}) and numeroCadastro.numero != 0";
  }else{
    criterioAnlPagEmpenhos = "pagamento.empenho.entidade.id in ($p_entidades) and pagamento.empenho.exercicio.ano = $p_exercicio and pagamento.empenho.numeroCadastro.numero in ($p_empenhos) and numeroCadastro.numero != 0";
  }
  fonteAnlPagamento = Dados.contabilidade.v1.anulacoes.pagamentosEmpenhos.busca(criterio: criterioAnlPagEmpenhos, campos: "anulacao.exercicio.ano, numeroCadastro.numero, pagamento.empenho.exercicio.ano,id, pagamento.empenho.exercicio.ano, pagamento.empenho.numeroCadastro.numero, anulacao(data, valor)")
    
  percorrer(fonteAnlPagamento){
    valorTotalRetido = 0;
     objDados << [
      data: item.anulacao.data,
      origem: "Anulação de Pagamento",
      numeroEmpenho: item.pagamento.empenho.numeroCadastro.numero +"/"+ item.pagamento.empenho.exercicio.ano,
      historico: "Anulação de Pagamento",
      valor: item.anulacao.valor,
      sequencial: item.numeroCadastro.numero +"/"+ item.anulacao.exercicio.ano,
      listaDocFiscais: [],
      listaAssinaturas: dadosAssinaturas,
      listaBaixas: [],
      valorTotalRetido: valorTotalRetido
    ];   
  }
} tratar {
  imprimir "Erro ao coletar dados da fonte de anulação de pagamento de empenhos. [$excecao]"
}

/******************************************************************************************************************************
	Busca dados de anulação de liquidação empenhos
******************************************************************************************************************************/
tentar {
  if(isAmbiente){
    criterioAnlLiqEmpenhos = "liquidacao.empenho.id in (${ids.join(",")}) and numeroCadastro.numero != 0";
  }else{
    criterioAnlLiqEmpenhos = "liquidacao.empenho.entidade.id in ($p_entidades) and liquidacao.empenho.exercicio.ano = $p_exercicio and liquidacao.empenho.numeroCadastro.numero in ($p_empenhos) and numeroCadastro.numero != 0";
  }
  fonteAnlLiquicao = Dados.contabilidade.v1.anulacoes.liquidacoesEmpenhos.busca(criterio: criterioAnlLiqEmpenhos, campos: "anulacao.exercicio.ano, numeroCadastro.numero, liquidacao.empenho.exercicio.ano,id, liquidacao.empenho.exercicio.ano, liquidacao.empenho.numeroCadastro.numero, anulacao(data, valor)")
  
  percorrer(fonteAnlLiquicao){ item->
    valorTotalRetido = 0;
    documentos = [];
    
    retencoes = Dados.contabilidade.v1.retencoes.anulacoes.liquidacoes.busca(criterio: "anulacao.id = $item.id", campos: "retencaoVinculo.valor, retencaoVinculo.retencaoExercicio.retencao.descricao");  
    percorrer(retencoes){ ret ->
      imprimir ret.retencaoVinculo.valor
      valorTotalRetido -= ret.retencaoVinculo.valor;
      documentos << [
        sigla: ret.retencaoVinculo.retencaoExercicio.retencao.descricao,
        numero: "",
        valor: ret.retencaoVinculo.valor
      ];
    } 
    
     objDados << [
      data: item.anulacao.data,
      origem: "Anulação de Liquidação",
      numeroEmpenho: item.liquidacao.empenho.numeroCadastro.numero +"/"+ item.liquidacao.empenho.exercicio.ano,
      historico: "Anulação de Liquidação",
      valor: item.anulacao.valor,
      sequencial: item.numeroCadastro.numero +"/"+ item.anulacao.exercicio.ano,
      listaDocFiscais: documentos,
      listaAssinaturas: dadosAssinaturas,
      listaBaixas: [],
      valorTotalRetido: valorTotalRetido
    ];   
  }
} tratar {
  imprimir "Erro ao coletar dados da fonte de anulação de liquidação de empenhos. [$excecao]"
}

/******************************************************************************************************************************
	Busca dados de anulação de em liquidação empenhos
******************************************************************************************************************************/
tentar {
  if(isAmbiente){
    criterioAnlEmLiqEmpenhos = "emLiquidacao.empenho.id in (${ids.join(",")}) and numeroCadastro.numero != 0";
  }else{
    criterioAnlEmLiqEmpenhos = "emLiquidacao.empenho.entidade.id in ($p_entidades) and emLiquidacao.empenho.exercicio.ano = $p_exercicio and emLiquidacao.empenho.numeroCadastro.numero in ($p_empenhos) and numeroCadastro.numero != 0";
  }
  fonteAnlLiquicao = Dados.contabilidade.v1.anulacoes.emliquidacoesEmpenhos.busca(criterio: criterioAnlEmLiqEmpenhos, campos: "anulacao(exercicio.ano, data, valor), numeroCadastro.numero, emLiquidacao.empenho.exercicio.ano,id, emLiquidacao.empenho.exercicio.ano, emLiquidacao.empenho.numeroCadastro.numero")
  
  percorrer(fonteAnlLiquicao){
    valorTotalRetido = 0;
     objDados << [
      data: item.anulacao.data,
      origem: "Anulação de Em Liquidação",
      numeroEmpenho: item.emLiquidacao.empenho.numeroCadastro.numero +"/"+ item.emLiquidacao.empenho.exercicio.ano,
      historico: "Anulação de Em Liquidação",
      valor: item.anulacao.valor,
      sequencial: item.numeroCadastro.numero +"/"+ item.anulacao.exercicio.ano,
      listaDocFiscais: [],
      listaAssinaturas: dadosAssinaturas,
      listaBaixas: [],
      valorTotalRetido: valorTotalRetido
    ];   
  }
} tratar {
  imprimir "Erro ao coletar dados da fonte de anulação de  Em liquidação de empenhos. [$excecao]"
}

/******************************************************************************************************************************
Busca dados de anulação de empenhos
******************************************************************************************************************************/
tentar{
  if(isAmbiente){
    criterioAnlEmpenhos = "empenho.id in (${ids.join(",")}) and numeroCadastro.numero != 0";
  }else{
    criterioAnlEmpenhos = "empenho.entidade.id in ($p_entidades) and empenho.exercicio.ano = $p_exercicio and empenho.numeroCadastro.numero in ($p_empenhos) and numeroCadastro.numero != 0";
  }
  fonteAnlEmpenho = Dados.contabilidade.v1.anulacoes.empenhos.busca(criterio: criterioAnlEmpenhos, campos: "anulacao.exercicio.ano, numeroCadastro.numero, empenho.exercicio.ano, id, empenho.exercicio.ano, empenho.numeroCadastro.numero, anulacao(data, valor)")
  percorrer(fonteAnlEmpenho){
    valorTotalRetido = 0;
    objDados << [
      data: item.anulacao.data,
      origem: "Anulação de Empenho",
      numeroEmpenho: item.empenho.numeroCadastro.numero +"/"+ item.empenho.exercicio.ano,
      historico: "Anulação de Empenho",
      valor: item.anulacao.valor,
      sequencial: item.numeroCadastro.numero + "/" + item.anulacao.exercicio.ano,
      listaDocFiscais: [],
      listaAssinaturas: dadosAssinaturas,
      listaBaixas: [],
      valorTotalRetido: valorTotalRetido
    ];  
  }
} tratar {
  imprimir "Erro ao coletar dados da fonte de anulação de empenhos. [$excecao]"
}



/******************************************************************************************************************************
	Insere os dados obtidos na fonte dinâmica
******************************************************************************************************************************/
percorrer(objDados){
  imprimir item
  fonte.inserirLinha(item);
}

retornar fonte;