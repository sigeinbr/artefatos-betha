/*
VERIFICAR SE:
1 - existe uma conta contábil com máscara existente (consegue encontrar uma conta contábil com máscara igual e do tipo analítica e vigente para o período) para todas as contas bancárias ativas na competência encerrada?
2 - existe somente uma conta contábil associada para cada aplicação financeira vigente na competência encerrada?
3 - existe somente uma conta contábil associada para o movimento de conta corrente na competência encerrada?
*/

// 1 - existe uma conta contábil com máscara existente (consegue encontrar uma conta contábil com máscara igual e do tipo analítica e vigente para o período) para todas as contas bancárias ativas na competência encerrada?

//alguma conta bancária vigente está usando conta contábil que não existe ou que não esteja vigente no período?

//conta bancária tem que ter uma conta contábil
//a conta contábil tem que estar ativa no período checado
//	- podem haver outras contas contabeis que não estejam mais ativas no período, mas pelo menos 1 tem que estar ativa
//como eu sei se a conta contábil existe? checando no plano de contas e vendo a vigencia da conta

/*
ERROS POSSÍVEIS:
- Conta bancária ativa sem conta contábil - FEITO
- Aplicação ativa sem conta contábil
- Conta bancária ativa com conta contábil que não existe no plano de contas - FEITO
- Aplicação ativa com conta contábil que não existe no plano de contas
- Conta bancária ativa com conta contábil inativa - FEITO
------- considerando que deve ser validado apenas o período dentro da vigência da conta corrente
- Aplicação ativa com conta contábil inativa
------- considerando que deve ser validado apenas o período dentro da vigência do tipo de aplicação

- Se a conta contábil esteve ativa apenas até o dia 2, a conta bancária passou 28 dias sem conta contábil ativa
- Uma conta bancária não pode passar um dia se quer sem conta contábil ativa

- naquela lógica de buscar conta do sigfis seria bom eu usar a vigencia da conta contábil também, pra trazer a conta que esteja vigente
- aquela lógica de buscar conta do sigfis pode tranquilamente ir pro funções SIGFIS, é até melhor
*/

/*
	PARA DEPOIS:
	- podem ter 2 contas contábeis no mesmo mês, contanto que a vigência das 2 não se sobreponha
	- atualmente será considerado que cada conta bancária e tipo de aplicação só pode ter 1 única conta contábil independente de se sobrepor ou não
*/

def script = importar "vdc.script"
def funcoesSIGFIS = importar "util_sigfis_funcoes_2026"
def params = script.resolver(parametros)
def inconsistencias = []
lista = []

// Monta um mapa do número de conta contábil existente nos campos adicionais dos cadastros de contas contábeis
getMapaContaContabilCampoAdicionalTCEByMascara = { exercicio, entidade, planoContaId ->
  mapaRetorno = [:]
  fonteContaContabil = Dados.contabilidade.v1.contaContabil;
  filtroContaContabil = "configuracao.id = $planoContaId"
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

// Monta um mapa de contas contábeis a partir das equivalências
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

// Função para buscar contas contábeis usando as duas funções acima OU pegando a conta contábil do cadastro da conta bancária ou tipo de aplicação
getContaContabil = { entidade, exercicio, tipoConta, contaBancariaEntidadeId, tipoAplicacaoId, planoConta_digitos ->
  fonteEquivalencias = getEquivalenciaBanco(exercicio, entidade);
  fonteMapaContas = getMapaContaContabilCampoAdicionalTCEByMascara(exercicio, entidade, planoContaId);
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
  ContaContabilEquiv = (fonteEquivalencias[[
    banco: dadosCBE.conta.banco.numeroBanco,
    agencia: dadosCBE.conta.agencia.numeroAgencia,
    conta: dadosCBE.conta.numero,
    tipoDeAplicacao: dadosCBETA?.tipoAplicacao?.descricao?:"",
    tipo: dadosCBE.conta.tipo != 'POUPANCA' ? 'C' : 'A'
  ]]?.mascara?:"")
  
  cc_vinculo = []

  //buscando conta contábil pelo cadastro OU pelo campo adicional (com prioridade no campo adicional)
  se(tipoConta != "POUPANCA"){
    criterioCBEE = "exercicio.ano = $exercicio and entidade.id = $entidade and contaBancariaEntidade.id = $contaBancariaEntidadeId"
    dadosCBEE = fonteCBEE.busca(campos: "id, contaBancariaEntidade.classificacao.descricao", criterio:criterioCBEE, primeiro:true)
    cc_vinculo = fonteVCC.busca(campos:"mascara", criterio:"idOrigem = $dadosCBEE.id and tipo = 'CONTA_BANCARIA' and exercicio.ano = $exercicio and entidade.id = $entidade").collect{it.mascara}.findAll{it};
  }senao{
    criterioVT = "contaBancariaEntidade.id = $contaBancariaEntidadeId and entidade.id = $entidade and tipoAplicacao.id = $tipoAplicacaoId"
    dadosVT = fonteVT.busca(campos: "id, contaBancariaEntidade.classificacao.descricao", criterio:criterioVT, primeiro:true)
    cc_vinculo = fonteVCC.busca(campos:"mascara", criterio:"idOrigem = $dadosVT.id and tipo = 'TIPO_APLICACAO' and exercicio.ano = $exercicio and entidade.id = $entidade").collect{it.mascara}.findAll{it};
  }
  
  contasContabeis = cc_vinculo.size() > 0 ? cc_vinculo : [ContaContabilEquiv]
  contasContabeis = contasContabeis.collect{fonteMapaContas[[mascara:it]]?.conta?:it}.findAll{it}
  contasContabeis = contasContabeis.collect{
    (it + Caracteres.repetir("0",planoConta_digitos)).take(planoConta_digitos)
  }.unique()

  retornar contasContabeis
}

//buscando plano de contas do exercício e da entidade e pegando quantos digitos a conta deve ter
fontePE = Dados.contabilidade.v1.parametroEscrituracao;
criterioPE = "entidade.id = $params.entidadeId and exercicio.ano = $params.exercicio"
planoContaId = fontePE.busca(campos: "configuracao.id", criterio:criterioPE, primeiro:true).configuracao.id

fonteNCP = Dados.contabilidade.v1.nivelConfiguracaoPlanoContas;
criterioNCP = "configuracao.id = $planoContaId"
dadosNCP = fonteNCP.busca(campos:"configuracao(id), digitos", criterio:criterioNCP)
planoConta_digitos = dadosNCP.collect{it.digitos}.sum()

// montando mapa de contas contábeis disponíveis no período que se deseja validar
mapaCC = [:]
fonteCC = Dados.contabilidade.v1.contaContabil;
criterioCC = "configuracao.id = $planoContaId and tipo = 'ANALITICO'"
criterioCC += " and dataVigenciaInicial <= $params.dataFinal and (dataVigenciaFinal is null or dataVigenciaFinal >= $params.dataInicial)"
dadosCC = fonteCC.busca(campos: "mascara, dataVigenciaInicial, dataVigenciaFinal, tipo", criterio:criterioCC)

percorrer (dadosCC) { icc ->  
  se(mapaCC[icc.mascara]?:false){
    mapaCC[icc.mascara] << [
      tipo: icc.tipo,
      dataInicial: icc.dataVigenciaInicial,
      dataFinal: icc.dataVigenciaFinal.format("dd/MM/yyyy") == "01/01/1800" ? parametros.dataFinal.valor : icc.dataVigenciaFinal
    ]
  }senao{
    mapaCC[icc.mascara] = [[
      tipo: icc.tipo,
      dataInicial: icc.dataVigenciaInicial,
      dataFinal: icc.dataVigenciaFinal.format("dd/MM/yyyy") == "01/01/1800" ? parametros.dataFinal.valor : icc.dataVigenciaFinal
    ]]
  }
}

//1 - existe uma conta contábil com máscara existente (consegue encontrar uma conta contábil com máscara igual e do tipo analítica e vigente para o período) para todas as contas bancárias ativas na competência encerrada?
//esta checagem deve ser feita independentemente do conta.tipo? SIM, aqui estamos falando de vigencia de conta, então o tipo não importa
fonteCBV = Dados.contabilidade.v1.contasBancarias.vigencias;
camposCBV = "contaBancariaEntidade(id, descricao, contaSalario, contaCorrente, conta(numero, tipo, situacao, digito, banco.nome, agencia(numeroAgencia, digitoAgencia))), dataInicial, dataFinal"
criterioCBV = "entidade.id = $params.entidadeId and dataInicial <= $params.dataFinal"
criterioCBV += " and (dataFinal is null or dataFinal >= $params.dataInicial)"
dadosCBV = fonteCBV.busca(campos:camposCBV, criterio:criterioCBV)
dadosCBV = dadosCBV.findAll{
  it.contaBancariaEntidade.contaCorrente == true || it.contaBancariaEntidade.contaSalario == true
}

percorrer (dadosCBV) { icbv ->
  fonteCBEE = Dados.contabilidade.v1.contasBancariasEntidadeExercicio;
  camposCBEE = "exercicio(ano)"
  dadosCBEE = fonteCBEE.busca(campos:camposCBEE, criterio:"contaBancariaEntidade.id = $icbv.contaBancariaEntidade.id and exercicio.ano = $params.exercicio", primeiro:true)
  
  contaBancaria = icbv.contaBancariaEntidade.conta.banco.nome
  contaBancaria += " $icbv.contaBancariaEntidade.conta.agencia.numeroAgencia"
  contaBancaria += ((icbv.contaBancariaEntidade.conta.agencia.digitoAgencia?:"").trim() ? "-$icbv.contaBancariaEntidade.conta.agencia.digitoAgencia" : "")
  contaBancaria += " $icbv.contaBancariaEntidade.conta.numero"
  contaBancaria += ((icbv.contaBancariaEntidade.conta.digito?:"").trim() ? "-$icbv.contaBancariaEntidade.conta.digito" : "")
  contaBancaria += " - $icbv.contaBancariaEntidade.descricao"
  
  contasContabeis = getContaContabil(params.entidadeId, params.exercicio, "", icbv.contaBancariaEntidade.id, 0, planoConta_digitos)?:[]
  
  //////////////////////////////////////////////////////////////
  //validando se a conta bancária possui conta contábil
  //////////////////////////////////////////////////////////////
  se(contasContabeis.size() == 0){
    inconsistencias << [
      descricao: "Não foi encontrado uma conta contábil para a conta bancária",
      tipoErro: "CONTA_BANCARIA", //este campo existe só para fazer a ordenação, ele nem deverá ser exibido
      valor: contaBancaria,
      detalhes: [
        "Solução": "Abra o cadastro da conta bancária e e vincule uma conta contábil analítica válida e que esteja vigente durante o período de vigência da conta bancária"
      ]
    ]
    
    continuar()
  }
  
  //////////////////////////////////////////////////////////////
  //validando se a conta bancária possui apenas 1 conta contábil
  //////////////////////////////////////////////////////////////
  se(contasContabeis.size() > 1){
    cc_texto = contasContabeis.take(contasContabeis.size() - 1).join(", ") + " e " + contasContabeis[-1]
    
    inconsistencias << [
      descricao: "Foi encontrado mais de uma conta contábil (válida ou não) associada à conta bancária",
      tipoErro: "CONTA_BANCARIA", //este campo existe só para fazer a ordenação, ele nem deverá ser exibido
      valor: contaBancaria,
      detalhes: [
        "Contas contábeis": cc_texto,
        "Análise": "Entre no cadastro da conta bancária e verá que a conta bancária possui ${contasContabeis.size()} contas contábeis vinculadas"
      ]
    ]
    
    continuar()
  }
  
  contaContabil = contasContabeis[0]
  
  //////////////////////////////////////////////
  //validando se a conta contábil existe no mapa
  //////////////////////////////////////////////
  se(!(mapaCC[contaContabil]?:false)){
    inconsistencias << [
      descricao: "A conta bancária não está utilizando uma conta contábil analítica válida para o período em questão",
      tipoErro: "CONTA_BANCARIA", //este campo existe só para fazer a ordenação, ele nem deverá ser exibido
      valor: contaBancaria,
      detalhes: [
        "Conta contábil": contaContabil
      ]
    ]
  }senao{
    /////////////////////////////////////////////////////////////////////////////////////////////////////
    //validando se existe algum dia do período avaliado em que a vigencia das contas contábeis não cobrem
    /////////////////////////////////////////////////////////////////////////////////////////////////////
    dataInicialValidacao = nulo
    dataFinalValidacao = nulo
    
    //se a vigência da conta começa depois do início do período avaliado, ela será avaliado apenas a partir do início da vigência
    se(icbv.dataInicial > parametros.dataInicial.valor){
      dataInicialValidacao = icbv.dataInicial
    }senao{
      dataInicialValidacao = parametros.dataInicial.valor
    }
    
    //se a vigência da conta termina antes do término do período avaliado, ela será avaliada apenas até o final da vigência
    se(icbv.dataFinal.format("dd/MM/yyyy") != "01/01/1800" && icbv.dataFinal < parametros.dataFinal.valor){
      dataFinalValidacao = icbv.dataFinal
    }senao{
      dataFinalValidacao = parametros.dataFinal.valor
    }
    
    periodoAvaliado = (dataInicialValidacao..dataFinalValidacao)
    diasNaoCobertos = periodoAvaliado.collect{it.formatar("dd/MM/yyyy")}
    
    mapaCC[contaContabil].each{periodo ->     
      periodo_cc = (periodo.dataInicial..periodo.dataFinal).collect{it.format("dd/MM/yyyy")}
      diasNaoCobertos = diasNaoCobertos - periodo_cc
    }
    
    se(diasNaoCobertos.size() > 0){
      diasNaoCobertos_t = ""
      
      se(diasNaoCobertos.size() == 1){
        diasNaoCobertos_t = diasNaoCobertos[0]
      }
      se(diasNaoCobertos.size() > 1){
        diasNaoCobertos_t = diasNaoCobertos.take(diasNaoCobertos.size() - 1).join(", ")
        diasNaoCobertos_t += " e ${diasNaoCobertos[-1]}"
      }
      
      inconsistencias << [
        descricao: "A(s) conta(s) contábil(eis) vigente(s) da conta bancária não cobre(m) todo o período validado",
        tipoErro: "CONTA_BANCARIA", //este campo existe só para fazer a ordenação, ele nem deverá ser exibido
        valor: contaBancaria,
        detalhes: [
          "Data(s) em que a conta bancária ficou sem nenhuma conta contábil vigente": diasNaoCobertos_t
        ]
      ]
    }
  }
}

//2 - existe somente uma conta contábil associada para cada aplicação financeira vigente na competência encerrada?
fonteCBV = Dados.contabilidade.v1.contasBancarias.vigencias;
camposCBV = "contaBancariaEntidade(id), contaBancariaEntidade.contaPoupanca"
criterioCBV = "entidade.id = $params.entidadeId and dataInicial <= $params.dataFinal"
criterioCBV += " and (dataFinal is null or dataFinal >= $params.dataInicial)"
dadosCBV = fonteCBV.busca(campos:camposCBV, criterio:criterioCBV)

dadosCBV = dadosCBV.findAll{it.contaBancariaEntidade.contaPoupanca == true}

//buscando a aplicação vigente de uma conta bancária vigente
percorrer(dadosCBV){ icbv ->
  fonteCBVTA = Dados.contabilidade.v1.contasBancarias.vigenciasTipoAplicacao;
  camposCBVTA = "contaBancariaEntidade(id, descricao, conta(numero, tipo, situacao, digito, banco.nome, agencia(numeroAgencia, digitoAgencia))), tipoAplicacao(id, descricao), dataInicial, dataFinal"
  criterioCBVTA = "entidade.id = $params.entidadeId and contaBancariaEntidade.id = $icbv.contaBancariaEntidade.id"
  criterioCBVTA += " and dataInicial <= $params.dataFinal"
  criterioCBVTA += " and (dataFinal is null or dataFinal >= $params.dataInicial)"
  dadosCBVTA = fonteCBVTA.busca(campos:camposCBVTA, criterio:criterioCBVTA)
  
  percorrer (dadosCBVTA) { icbvta ->
    fonteCBEE = Dados.contabilidade.v1.contasBancariasEntidadeExercicio;
    camposCBEE = "exercicio(ano)"
    dadosCBEE = fonteCBEE.busca(campos:camposCBEE, criterio:"contaBancariaEntidade.id = $icbvta.contaBancariaEntidade.id and exercicio.ano = $params.exercicio", primeiro:true)
    
    contaBancaria = icbvta.contaBancariaEntidade.conta.banco.nome
    contaBancaria += " $icbvta.contaBancariaEntidade.conta.agencia.numeroAgencia"
    contaBancaria += ((icbvta.contaBancariaEntidade.conta.agencia.digitoAgencia?:"").trim() ? "-$icbvta.contaBancariaEntidade.conta.agencia.digitoAgencia" : "")
    contaBancaria += " $icbvta.contaBancariaEntidade.conta.numero"
    contaBancaria += ((icbvta.contaBancariaEntidade.conta.digito?:"").trim() ? "-$icbvta.contaBancariaEntidade.conta.digito" : "")
    contaBancaria += " - $icbvta.contaBancariaEntidade.descricao"
    
  contasContabeis = getContaContabil(params.entidadeId, params.exercicio, "POUPANCA", icbvta.contaBancariaEntidade.id, icbvta.tipoAplicacao.id, planoConta_digitos)?:[]
  
  //////////////////////////////////////////////////////////////
  //validando se a conta bancária possui conta contábil
  //////////////////////////////////////////////////////////////
  se(contasContabeis.size() == 0){
    inconsistencias << [
      descricao: "Não foi encontrado uma conta contábil para o tipo de aplicação",
      tipoErro: "TIPO_APLICACAO", //este campo existe só para fazer a ordenação, ele nem deverá ser exibido
      valor: contaBancaria,
      detalhes: [
        "Tipo de aplicação": icbvta.tipoAplicacao.descricao,
        "Solução": "Abra o cadastro da conta bancária, entre no tipo de aplicação em questão, aperte no símbolo de corrente e vincule uma conta contábil analítica válida e que esteja vigente durante o período de vigência do tipo de aplicação"
      ]
    ]
    
    continuar()
  }
  
  //////////////////////////////////////////////////////////////
  //validando se a conta bancária possui apenas 1 conta contábil
  //////////////////////////////////////////////////////////////
  se(contasContabeis.size() > 1){
    cc_texto = contasContabeis.take(contasContabeis.size() - 1).join(", ") + " e " + contasContabeis[-1]
    
    inconsistencias << [
      descricao: "Foi encontrado mais de uma conta contábil (válida ou não) associada à conta bancária",
      tipoErro: "TIPO_APLICACAO", //este campo existe só para fazer a ordenação, ele nem deverá ser exibido
      valor: contaBancaria,
      detalhes: [
        "Tipo de aplicação": icbvta.tipoAplicacao.descricao,
        "Contas contábeis": cc_texto,
        "Análise": "Entre no cadastro da conta bancária, vá no tipo de aplicação em questão, aperte no ícone de corrente e verá que o tipo de aplicação possui ${contasContabeis.size()} contas contábeis vinculadas"
      ]
    ]
    
    continuar()
  }
  
  contaContabil = contasContabeis[0]
    
    //////////////////////////////////////////////
    //validando se a conta contábil existe no mapa
    //////////////////////////////////////////////
    se(!(mapaCC[contaContabil]?:false)){
      inconsistencias << [
        descricao: "O tipo de aplicação da conta bancária não está utilizando uma conta contábil analítica válida para o período em questão",
        tipoErro: "TIPO_APLICACAO", //este campo existe só para fazer a ordenação, ele nem deverá ser exibido
        valor: contaBancaria,
        detalhes: [
          "Tipo de aplicação": icbvta.tipoAplicacao.descricao,
          "Conta contábil": contaContabil
        ]
      ]
    }senao{      
      /////////////////////////////////////////////////////////////////////////////////////////////////////
      //validando se existe algum dia do período avaliado em que a vigencia das contas contábeis não cobrem
      /////////////////////////////////////////////////////////////////////////////////////////////////////
      dataInicialValidacao = nulo
      dataFinalValidacao = nulo
      
      //se a vigência da conta começa depois do início do período avaliado, ela será avaliado apenas a partir do início da vigência
      se(icbvta.dataInicial > parametros.dataInicial.valor){
        dataInicialValidacao = icbvta.dataInicial
      }senao{
        dataInicialValidacao = parametros.dataInicial.valor
      }
      
      //se a vigência da conta termina antes do término do período avaliado, ela será avaliada apenas até o final da vigência
      se(icbvta.dataFinal.format("dd/MM/yyyy") != "01/01/1800" && icbvta.dataFinal < parametros.dataFinal.valor){
        dataFinalValidacao = icbvta.dataFinal
      }senao{
        dataFinalValidacao = parametros.dataFinal.valor
      }
      
      periodoAvaliado = (dataInicialValidacao..dataFinalValidacao)
      diasNaoCobertos = periodoAvaliado.collect{it.formatar("dd/MM/yyyy")}
      
      mapaCC[contaContabil].each{periodo ->     
        periodo_cc = (periodo.dataInicial..periodo.dataFinal).collect{it.format("dd/MM/yyyy")}
        diasNaoCobertos = diasNaoCobertos - periodo_cc
      }
      
      se(diasNaoCobertos.size() > 0){
        diasNaoCobertos_t = ""
        
        se(diasNaoCobertos.size() == 1){
          diasNaoCobertos_t = diasNaoCobertos[0]
        }
        se(diasNaoCobertos.size() > 1){
          diasNaoCobertos_t = diasNaoCobertos.take(diasNaoCobertos.size() - 1).join(", ")
          diasNaoCobertos_t += " e ${diasNaoCobertos[-1]}"
        }
        
        inconsistencias << [
          descricao: "A(s) conta(s) contábil(eis) vigente(s) do tipo de aplicação não cobre(m) todo o período validado",
          tipoErro: "TIPO_APLICACAO", //este campo existe só para fazer a ordenação, ele nem deverá ser exibido
          valor: contaBancaria,
          detalhes: [
            "Tipo de aplicação": icbvta.tipoAplicacao.descricao,
            "Data(s) em que o tipo de aplicação ficou sem nenhuma conta contábil vigente": diasNaoCobertos_t
          ]
        ]
      }
    }
  }
}

//3 - existe somente uma conta contábil associada para o movimento de conta corrente na competência encerrada?
//tenho que validar se só tem 1 única conta contábil em uso simultaneamente para o tipo de aplicação e a conta corrente


imprimir "inconsistencias: ${JSON.escrever(inconsistencias)}"

inconsistencias = inconsistencias.sort{a,b ->
  a.valor <=> b.valor ?:
  a.tipoErro <=> b.tipoErro
}

def validacao = "Foram encontradas inconsistências nas contas contábeis vinculadas às contas bancárias OU aos tipos de aplicação"
def correcao = "Cheque os cadastros da conta bancária e os cadastros das contas contábeis na tela de plano de contas!<br><br>Lembrando que podem haver casos onde a conta contábil vinculada à conta bancária ou ao tipo de aplicação é uma e no cadastro da conta contábil, o campo adicional \"Conta Contábil TCE\" está preenchido com outra conta contábil, neste caso, a validação estará levando em consideração a conta contábil informada no campo adicional da conta contábil vinculada."

script.anexar([
  titulo: "Contas contábeis vinculadas a contas bancárias",
  validacao: validacao,
  correcao: correcao,
  nomeCampoDescricao: "Problema",
  nomeCampoValor: "Conta bancária",
  inconsistencias: inconsistencias
])