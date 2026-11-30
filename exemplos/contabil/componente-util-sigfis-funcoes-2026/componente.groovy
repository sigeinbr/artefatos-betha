getEntidadesById = {
  mapaRetorno = [:]

  fonteDados = Dados.contabilidade.v1.entidades
  
  fonteDados.busca(campos: "camposAdicionais.padrao.unidade_tce, id, nome, cnpj").each{ ent ->
    registro = [
      id: ent.id,
      cnpj: ent.cnpj,
      nome: ent.nome,
      unidade_tce: ent.camposAdicionais?.padrao?.unidade_tce?:""
    ]
    
    chave = [
      id: registro.id
    ]
    
    se (!mapaRetorno[chave]) {
      mapaRetorno[chave] = registro
    } 
  }
  
  retornar mapaRetorno
}

getEntidadesByCnpj = {
  mapaRetorno = [:]

  fonteDados = Dados.contabilidade.v1.entidades
  
  fonteDados.busca(campos: "camposAdicionais.padrao.unidade_tce, id, nome, cnpj").each{ ent ->
    registro = [
      id: ent.id,
      cnpj: ent.cnpj,
      nome: ent.nome,
      unidade_tce: ent.camposAdicionais?.padrao?.unidade_tce?:""
    ]
    
    chave = [
      cnpj: registro.cnpj
    ]
    
    se (!mapaRetorno[chave]) {
      mapaRetorno[chave] = registro
    } 
  }
  
  retornar mapaRetorno
}

getTipoAlteracao = { via, enquadramento, tipoMovimentacao ->
  obj = [
	tipoAlteracao: "",
    fonteAbertura: "",
	codigoCreditoAdicional: ""
  ]
  
  switch(via) {
    case "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR": obj.tipoAlteracao = "2"; obj.codigoCreditoAdicional = "1"; break;
    case "ABERTURA_CREDITO_ADICIONAL_ESPECIAL": obj.tipoAlteracao = "3"; obj.codigoCreditoAdicional = "2"; break;
    case "ABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO": obj.tipoAlteracao = "4"; obj.codigoCreditoAdicional = "3"; break;
    case "REABERTURA_CREDITO_ADICIONAL_ESPECIAL": obj.tipoAlteracao = "3"; obj.codigoCreditoAdicional = "2"; break;
    case "REABERTURA_CREDITO_ADICIONAL_EXTRAORDINARIO": obj.tipoAlteracao = "4"; obj.codigoCreditoAdicional = "3"; break;
    case "REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_ESPECIAL":obj.tipoAlteracao = "3"; obj.codigoCreditoAdicional = "2"; break;
    case "REABERTURA_SUPLEMENTAR_CREDITO_ADICIONAL_EXTRAORDINARIO":obj.tipoAlteracao = "4"; obj.codigoCreditoAdicional = "3"; break;
  }
  
  switch(tipoMovimentacao) {
    case "DESTINO":	se (via == "ABERTURA_CREDITO_ADICIONAL_SUPLEMENTAR") { obj.tipoAlteracao = "2"; }; break;
    case "ORIGEM": obj.tipoAlteracao = "1"; break;
  }
  
  switch(enquadramento) {
    case "ANULACAO_DOTACAO": obj.fonteAbertura = "1"; break;
    case "EXCESSO_ARRECADACAO": obj.fonteAbertura = "2"; break;
    case "OPERACAO_CREDITO": obj.fonteAbertura = "5"; break;
    case "SUPERAVIT_FINANCEIRO_EXERCICIO_ANTERIOR": obj.fonteAbertura = "3"; break;
  }
  
  retornar obj;
}

//existe outra função igual a esta no componente sigein_util_contabil na CUSTOM INFORMATICA LTDA
getEquivalenciaBanco = { exercicio, entidade ->
  /*INICIO EQUIVALENCIA*/
  mapaEquivalenciaAux = [:];
  mapaEquivalenciaBanco = [:];
  
  equi01 = Dados.contabilidade.v1.itensEquivalenciasInformados;
  campos = "equivalencia(mascara, id, configuracaoEquivalencia.descricao), valor, item.descricao";
  criterio = "(equivalencia.configuracaoEquivalencia.descricao = 'Contas bancárias (correntes)' or equivalencia.configuracaoEquivalencia.descricao = 'Contas bancárias (aplicação)')"  
  criterio += " and equivalencia.entidade.id = $entidade and equivalencia.exercicio.ano = $exercicio"
  
  equi01 = equi01.busca(campos:campos, criterio:criterio, ordenacao: "equivalencia.id, item.descricao asc");
  //Busca as equivalencias na ordem id(mascara) e tipo(campo: agencia, banco e conta bancaria)
  percorrer(equi01){ equi01 -> 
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
  
  retornar mapaEquivalenciaBanco;
}

getCpfOrdenadorByOrganograma = { organograma, data ->
  fonteDados = Dados.contabilidade.v1.ordenadoresDespesas.organogramas.periodos;

  cpf = ''
  
  camposDados = "organogramaOrdenador(ordenador(cpf, nome), organograma(numero, descricao)), dataInicial, dataFinal"
  criterioDados = "organogramaOrdenador.organograma.numero = '$organograma'"
  
  orgOrdenadorPeriodo = fonteDados.busca(criterio: criterioDados,campos: camposDados)
  
  se (orgOrdenadorPeriodo.size() == 0) {
    organograma = "${organograma.esquerda(2)}000"
    criterioDados = "organogramaOrdenador.organograma.numero = '$organograma'"
    orgOrdenadorPeriodo = fonteDados.busca(criterio: criterioDados,campos: camposDados)
  }
  
  orgOrdenadorPeriodo.each{ pes ->
    dtFinal = (pes.dataFinal.formatar('yyyy-MM-dd') == '1800-01-01' ? Datas.data(2900,12,31) : pes.dataFinal);
    se (data >= pes.dataInicial && data <= dtFinal) {
      cpf = pes.organogramaOrdenador.ordenador.cpf
    }
  }
  
  retornar cpf
}

//existe outra função igual a esta no componente sigein_util_contabil na CUSTOM INFORMATICA LTDA
getEquivalenciaConsignacoes = { exercicio, entidade ->
  mapaEquivalenciaConsig = [:];
  consignacoes = Dados.contabilidade.v1.itensEquivalenciasInformados;
  campos = "equivalencia.mascara, equivalencia.id, valor";
  criterio = "equivalencia.configuracaoEquivalencia.descricao in ('Consignações','Pagamentos antecipados') and item.descricao = 'Retenção' and equivalencia.entidade.id = $entidade and equivalencia.exercicio.ano = $exercicio";
  consignacoes = consignacoes.busca(campos:campos, criterio:criterio);
  
  percorrer(consignacoes){ consignacao -> 
    chaveEquivalenciaConsig = [
      retencao : consignacao.valor
    ];
    mapaEquivalenciaConsig[chaveEquivalenciaConsig] = [
      mascara : consignacao.equivalencia.mascara
    ];
  }
  retornar mapaEquivalenciaConsig;
}

//existe outra função igual a esta no componente sigein_util_contabil na CUSTOM INFORMATICA LTDA
getConfiguracaoPlanoContasId = { exercicio, entidade ->
  planoContas = Dados.contabilidade.v1.parametroEscrituracao;
  campos = "configuracao(id,descricao)";
  criterio = "entidade.id = $entidade and exercicio.ano = $exercicio";
  planoConta = planoContas.busca(campos:campos, criterio:criterio, primeiro: true);
  
  retornar planoConta.configuracao?.id?:"";
}

//existe outra função igual a esta no componente sigein_util_contabil na CUSTOM INFORMATICA LTDA
getMapaContaContabilCampoAdicionalTCEByContaId = { exercicio, entidade ->
  mapaRetorno = [:]
  fonteContaContabil = Dados.contabilidade.v1.contaContabil;
  filtroContaContabil = "configuracao.id = ${getConfiguracaoPlanoContasId(exercicio, entidade)}"
  dadosContaContabil = fonteContaContabil.busca(criterio: filtroContaContabil,campos: "id, camposAdicionais(padrao(contaContabil_tce))")
  
  percorrer (dadosContaContabil) { v ->
    se(v?.camposAdicionais?.padrao?.contaContabil_tce?:"" != ""){
      chave = [
        id: v.id
      ]
      
      mapaRetorno[chave] = [
        conta: v.camposAdicionais.padrao.contaContabil_tce.esquerda(9)
      ]
    }
  }
  
  retornar mapaRetorno
}

getMapaContaContabilCampoAdicionalTCEByMascara = { exercicio, entidade ->
  mapaRetorno = [:]
  fonteContaContabil = Dados.contabilidade.v1.contaContabil;
  filtroContaContabil = "configuracao.id = ${getConfiguracaoPlanoContasId(exercicio, entidade)}"
  dadosContaContabil = fonteContaContabil.busca(criterio: filtroContaContabil,campos: "camposAdicionais(padrao(contaContabil_tce)), mascara")
  
  percorrer (dadosContaContabil) { item ->
    se(item?.camposAdicionais?.padrao?.contaContabil_tce?:"" != ""){
      //Remover Pontos e Acrescentar ZEROS as direita para completar 19 caracteres
      mascara = item.mascara.expressao(~/[.]/).substituirPor("")
      mascara = Caracteres.esquerda(mascara + Caracteres.repetir("0", 19),19)
      
      chave = [
        mascara: mascara
      ]
      
      mapaRetorno[chave] = [
        conta: item.camposAdicionais.padrao.contaContabil_tce.esquerda(9)
      ]
    }
  }
  
  retornar mapaRetorno
}

getEncerramentoPeriodo = { exercicio, entidade, mes ->
  data = Datas.data(exercicio, mes, 1)
  data = (data+1.mes-1.dia).formatar("yyyy-MM-dd")
  
  fonteEncerramentoPeriodo = Dados.contabilidade.v1.encerramentoPeriodo;
  filtroEncerramentoPeriodo = "entidade.id = $entidade and exercicio.ano = $exercicio and data >= $data and status = 'PERIODO_ENCERRADO'"
  dadosEncerramentoPeriodo = fonteEncerramentoPeriodo.busca(criterio: filtroEncerramentoPeriodo, campos: "exercicio(ano), configuracao(id, descricao), data, status", primeiro: true)
  
  retornar dadosEncerramentoPeriodo?:false
}

getString = { str ->
  str = "<![CDATA[".concat(str.toString().expressao(~/[\n|\u001A]/).substituirPor(" ")).concat("]]>")
  
  retornar str
}

getClassificacaoContaContabil = { numContaContabil ->
  retorno = ""
  
  se(numContaContabil?:false){
    
  }
  
  retornar retorno
}

getTipoContaBancaria = { mascara, classificacao ->
  tipoContaBancaria = ""
  
  // eu ate cogitei de que caso estivesse sendo usado uma máscara que não está na listagem do sigfis pudesse dar problema,
  // mas aqui já estamos trabalhando com um escopo específico de máscara em cada case, então não tem perigo
  
  if(classificacao == 'FOPAG'){
    tipoContaBancaria = 2
  }else{
    switch(mascara.take(9)){
       case {it in ["111110200","111110602","111110603","111110604","111111900","111113000"]}: tipoContaBancaria=1; break; //Conta Corrente
      case {it in ["114410101","121310101","121310901"]}: tipoContaBancaria=3; break; //Conta de Investimento em Tesouro Direto
      case {it in ["111115000","111115100","111115200","111115300"]}: tipoContaBancaria=4; break; // Conta Poupança
      case {it in ["114410102","114410103","114410104","114410105","114410106","114410107","114410108","114410109","114410200","114410201","114410202","114410300","114410301","114410302","114410303","114410400","114410401","114410402","114410403","114410500","114410600","114411102","114411103","114411104","114411105","114411106","114411107","114411108","114411109","114411200","114411201","114411202","114411300","114411301","114411302","114411303","114411400","114411401","114411402","114411403","114411500","114411600","121310902","121310903","121310904","121310905","121310906","121310907","121310908","121310909","121311000","121311001","121311002","121311100","121311101","121311102","121311103","121311200","121311201","121311202","121311203","121311300","121311400","121311500","121311600","121311601","121311602","121311603","121311604","121311605","121311606","121311607","121311608","121311609","121311700","121311701","121311702","121311800","121311801","121311802","121311803","121311900","121311901","121311902","121311903","121312000","121312100","121312200","121313000","121313100"]}: tipoContaBancaria=5; break; //Aplicações em Fundos de Investimento
      case {it in ["121310109"]}: tipoContaBancaria=6; break; //Aplicações em CDB
      //AO PREENCHER, DESCOMENTE case {it in [""]}: tipoContaBancaria=7; break; //Aplicações em RDB
      //AO PREENCHER, DESCOMENTE case {it in [""]}: tipoContaBancaria=8; break; // Aplicações em ETFs (Exchange Traded Funds)
      //AO PREENCHER, DESCOMENTE case {it in [""]}: tipoContaBancaria=9; break; //Debêntures
      case {it in ["121310103","121310199","121310200","121310201","121310202","121310300","121310400","121310101","121310102","121310103"]}: tipoContaBancaria=10; break; //Ações e outras rendas variáveis
      default : tipoContaBancaria=1; break;
    }
  }
  
  retornar tipoContaBancaria
}

// a prioridade das contas contábeis é:
// - 1º o campo adicional
// - 2º a conta contábil vinculada
// - por último a conta contábil da equivalência
//existe outra função igual a esta no componente sigein_util_contabil na CUSTOM INFORMATICA LTDA
getContaContabil = { entidade, exercicio, tipoConta, contaBancariaEntidadeId, tipoAplicacaoId, retencaoDescricao ->
  fonteEquivalencias = getEquivalenciaBanco(exercicio, entidade);
  equivalenciaConsignacoes = getEquivalenciaConsignacoes(exercicio, entidade)
  //fonteMapaContas = getMapaContaContabilCampoAdicionalTCEByMascara(exercicio, entidade);
  fonteCBE = Dados.contabilidade.v1.contasBancariasEntidades;
  fonteCBEE = Dados.contabilidade.v1.contasBancariasEntidadeExercicio;
  fonteVCC = Dados.contabilidade.v1.vinculoContaContabil;
  fonteVT = Dados.contabilidade.v1.contasBancarias.vigenciasTipoAplicacao;

  //buscando conta bancária para usar na busca da conta contábil pela equivalência
  camposCBE = "conta(numero, banco(numeroBanco), agencia(numeroAgencia), tipo)"
  dadosCBE = fonteCBE.busca(campos:camposCBE, criterio:"id = $contaBancariaEntidadeId", primeiro:true)
  
  //buscando tipo de aplicação para usar na busca da conta contábil pela equivalência
  fonteCBETA = Dados.contabilidade.v1.contaBancariaEntidadeTipoAplicacao;
  camposCBETA = "tipoAplicacao.descricao"
  criterioCBETA = "contaBancariaEntidade.id = $contaBancariaEntidadeId and tipoAplicacao.id = ${(tipoAplicacaoId?:0)}"
  dadosCBETA = fonteCBETA.busca(campos:camposCBETA, criterio:criterioCBETA, primeiro:true)
  
  //buscando conta contábil pela equivalência
  ContaContabilEquiv = ""
  
  se(retencaoDescricao?:false){ //pegando pela equivalência da consignação
  	ContaContabilEquiv = equivalenciaConsignacoes[[retencao:retencaoDescricao]]?.mascara?:"";
  }senao{ //pegando pela equivalência bancária
  	ContaContabilEquiv = fonteEquivalencias[[
      banco: dadosCBE.conta.banco.numeroBanco,
      agencia: dadosCBE.conta.agencia.numeroAgencia,
      conta: dadosCBE.conta.numero,
      tipoDeAplicacao: dadosCBETA?.tipoAplicacao?.descricao?:"",
      tipo: dadosCBE.conta.tipo != 'POUPANCA' ? 'C' : 'A'
    ]]?.mascara?:""
  }
  
  cc_info = [:]

  //buscando conta contábil pelo cadastro OU pelo campo adicional (com prioridade no campo adicional
  se(tipoConta != "POUPANCA"){
    criterioCBEE = "exercicio.ano = $exercicio and entidade.id = $entidade and contaBancariaEntidade.id = $contaBancariaEntidadeId"
    dadosCBEE = fonteCBEE.busca(campos: "id, contaBancariaEntidade.classificacao.descricao", criterio:criterioCBEE, primeiro:true)
    contaContabil = fonteVCC.busca(campos:"mascara", criterio:"idOrigem = $dadosCBEE.id and tipo = 'CONTA_BANCARIA' and exercicio.ano = $exercicio and entidade.id = $entidade", primeiro:true)?.mascara;
    contaContabil = contaContabil?:ContaContabilEquiv

    cc_info = [
      contaContabil: contaContabil,
      classificacaoContaBancaria: dadosCBEE.contaBancariaEntidade.classificacao.descricao
    ]
  }senao{
    criterioVT = "contaBancariaEntidade.id = $contaBancariaEntidadeId and entidade.id = $entidade and tipoAplicacao.id = $tipoAplicacaoId"
    dadosVT = fonteVT.busca(campos: "id, contaBancariaEntidade.classificacao.descricao", criterio:criterioVT, primeiro:true)
    contaContabil = fonteVCC.busca(campos:"mascara", criterio:"idOrigem = $dadosVT.id and tipo = 'TIPO_APLICACAO' and exercicio.ano = $exercicio and entidade.id = $entidade", primeiro:true)?.mascara;
    contaContabil = contaContabil?:ContaContabilEquiv
    
    cc_info = [
      contaContabil: contaContabil,
      classificacaoContaBancaria: dadosVT.contaBancariaEntidade.classificacao.descricao
    ]
  }

  retornar cc_info
}

getContaBancaria_peloRecurso_ou_contaPadrao = { entidade, exercicio, recursoId, valor ->
  fonteCBAR = Dados.contabilidade.v1.contaBancariaAdministracaoRecurso;
  fonteCBRM = Dados.contabilidade.v1.contaBancariaRecursoMovimentado;
  fonteCBE = Dados.contabilidade.v1.contasBancariasEntidades;
  
  //buscando conta pagadora
  contaPagadora = [:]
  contaBancariaEntidade_id = 0
  
  //a primeira tentativa é buscar a primeira conta pagadora cujo recurso administrado favorito seja o recurso da retenção
  camposCBAR = "contaBancariaEntidade(id, conta(banco(numeroBanco), numero, agencia(numeroAgencia), tipo), contaCorrente, contaPoupanca, contaSalario)"
  criterioCBAR = "administracaoRecurso.recurso.id = $recursoId and padrao = true and contaBancariaEntidade.entidade.id = $entidade"
  dadosCBAR = fonteCBAR.busca(campos:camposCBAR, criterio:criterioCBAR)
  
  se(dadosCBAR.size() == 0){
    //a segunda tentativa é buscar a primeira conta pagadora cujo recurso movimentado favorito seja o recurso da retenção
    camposCBRM = "contaBancariaRecurso(padrao, recurso.id, contaBancariaEntidadeExercicio.contaBancariaEntidade(id, conta(banco(numeroBanco), numero, agencia(numeroAgencia), tipo), contaCorrente, contaPoupanca, contaSalario))"
    criterioCBRM = "contaBancariaRecurso.contaBancariaEntidadeExercicio.entidade.id = $entidade"
    criterioCBRM += " and contaBancariaRecurso.contaBancariaEntidadeExercicio.exercicio.ano = $exercicio"
    dadosCBRM = fonteCBRM.busca(campos:camposCBRM, criterio:criterioCBRM)
    dadosCBRM = dadosCBRM.findAll{it.contaBancariaRecurso.padrao == true && it.contaBancariaRecurso.recurso.id == recursoId}
    
    percorrer(dadosCBRM){ conta ->
      contaBancariaEntidade_id = conta.contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.id
      
      contaPagadora = [
        ValorContaPagadora: valor,
        Banco: conta.contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.conta.banco.numeroBanco,
        Agencia: conta.contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.conta.agencia.numeroAgencia,
        ContaBancaria: conta.contaBancariaRecurso.contaBancariaEntidadeExercicio.contaBancariaEntidade.conta.numero,
        TipoContaBancaria: ""
      ]
    }
  }senao{
    percorrer(dadosCBAR){ conta ->
      contaBancariaEntidade_id = conta.contaBancariaEntidade.id
      
      contaPagadora = [
        ValorContaPagadora: valor,
        Banco: conta.contaBancariaEntidade.conta.banco.numeroBanco,
        Agencia: conta.contaBancariaEntidade.conta.agencia.numeroAgencia,
        ContaBancaria: conta.contaBancariaEntidade.conta.numero,
        TipoContaBancaria: ""
      ]
    }
  }
  
  //se ainda assim eu não achar a conta pagadora ainda existe a conta pagadora cuja classificação seja "ContaPadraoRetencoes" que pode ou não existir na entidade
  se(contaPagadora == [:]){    
    camposCBE = "id, conta(banco(numeroBanco), agencia(numeroAgencia), numero, tipo)"
    criterioCBE = "entidade.id = $entidade and classificacao.descricao = 'ContaPadraoRetencoes'"
    dadosCBE = fonteCBE.busca(campos:camposCBE, criterio:criterioCBE)
    
    percorrer (dadosCBE) { conta ->
      contaBancariaEntidade_id = conta.id
      
      contaPagadora = [
        ValorContaPagadora: valor,
        Banco: conta.conta.banco.numeroBanco,
        Agencia: conta.conta.agencia.numeroAgencia,
        ContaBancaria: conta.conta.numero,
        TipoContaBancaria: ""
      ]
    }
  }
  
  return [
    contaPagadora: contaPagadora,
    contaBancariaEntidade_id: contaBancariaEntidade_id
  ]
}

getDatabaseIdByEntidade = { entidade ->
  fonteEntidades = Dados.contabilidade.v1.entidades;
  dadosEntidades = fonteEntidades.busca(campos: "databaseId", criterio:"id = $entidade", primeiro:true)
  
  return dadosEntidades.databaseId
}

Scripts.exportar(
  getEntidadesById: getEntidadesById,
  getEntidadesByCnpj: getEntidadesByCnpj,
  getTipoAlteracao: getTipoAlteracao,
  getEquivalenciaBanco: getEquivalenciaBanco,
  getCpfOrdenadorByOrganograma: getCpfOrdenadorByOrganograma,
  getEquivalenciaConsignacoes: getEquivalenciaConsignacoes,
  getConfiguracaoPlanoContasId: getConfiguracaoPlanoContasId,
  getMapaContaContabilCampoAdicionalTCEByContaId: getMapaContaContabilCampoAdicionalTCEByContaId,
  getMapaContaContabilCampoAdicionalTCEByMascara: getMapaContaContabilCampoAdicionalTCEByMascara,
  getEncerramentoPeriodo: getEncerramentoPeriodo,
  getString: getString,
  getTipoContaBancaria: getTipoContaBancaria,
  getContaContabil: getContaContabil,
  getContaBancaria_peloRecurso_ou_contaPadrao: getContaBancaria_peloRecurso_ou_contaPadrao,
  getDatabaseIdByEntidade: getDatabaseIdByEntidade
)