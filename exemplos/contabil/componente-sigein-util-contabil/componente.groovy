getMapaRecursosComCampoAdicionalTCE = { exercicio ->
  recursos = Dados.contabilidade.v1.recursos;
  campos = "numero, descricao, camposAdicionais.padrao.recursos_tce";
  criterio = "configuracao.exercicios = $exercicio"
  ordem = "numero asc"
  recursos = recursos.busca(campos: campos, criterio: criterio, ordenacao: ordem)
  
  mapaRecurso = [:];
  percorrer (recursos) { recurso ->
    chaveRecurso = recurso.numero;
    mapaRecurso[chaveRecurso] = [
      numero: recurso.numero,
      descricao: recurso.descricao,
      recursoTCE : recurso.camposAdicionais.padrao.recursos_tce
    ];
  }
  retornar mapaRecurso;
}

getAlteracoesOrcamentarias = {entidade, exercicio, dataInicial, dataFinal ->
  mapaPropostaOrcamentaria = [:]
  fonteBusca = Dados.contabilidade.v1.creditoPropostaOrcamentaria;
  camposBusca = "creditoOrcamentario(id, via), propostaOrcamentaria(dataSancao, atoAbertura(numero, dataPublicacao, ementa, tipo(descricao, classificacao), naturezaTextoJuridico.descricao, dataCriacao), atoAutorizativo(id, numero, dataPublicacao, ementa, tipo(descricao, classificacao), naturezaTextoJuridico.descricao, dataCriacao))"
  filtroBusca = "creditoOrcamentario.exercicio.ano = $exercicio and propostaOrcamentaria.dataSancao >= ${dataInicial.formatar('yyyy-MM-dd')} and propostaOrcamentaria.dataSancao <= ${dataFinal.formatar('yyyy-MM-dd')}"
  dadosBusca = fonteBusca.busca(campos: camposBusca, criterio: filtroBusca)
  percorrer (dadosBusca) { item ->

    mapaPropostaOrcamentaria[item.creditoOrcamentario.id] = [
      dataSancao: item.propostaOrcamentaria.dataSancao,
      decretoNumero: item.propostaOrcamentaria.atoAbertura.numero,
      decretoNatureza: item.propostaOrcamentaria.atoAbertura.naturezaTextoJuridico.descricao,
      decretoData: item.propostaOrcamentaria.atoAbertura.dataPublicacao,
      decretoDataCriacao: item.propostaOrcamentaria.atoAbertura.dataCriacao,
      decretoTexto: item.propostaOrcamentaria.atoAbertura.ementa,
      decretoTipo: item.propostaOrcamentaria.atoAbertura.tipo.classificacao,
      decretoTipoDescricao: item.propostaOrcamentaria.atoAbertura.tipo.descricao,
      leiId: item.propostaOrcamentaria.atoAutorizativo.id,
      leiNumero: item.propostaOrcamentaria.atoAutorizativo.numero,
      leiNatureza: item.propostaOrcamentaria.atoAutorizativo.naturezaTextoJuridico.descricao,
      leiData: item.propostaOrcamentaria.atoAutorizativo.dataPublicacao,
      leiDataCriacao: item.propostaOrcamentaria.atoAutorizativo.dataCriacao,
      leiTexto: item.propostaOrcamentaria.atoAutorizativo.ementa,
      leiTipo: item.propostaOrcamentaria.atoAutorizativo.tipo.classificacao,
      leiTipoDescricao: item.propostaOrcamentaria.atoAutorizativo.tipo.descricao,
      via: item.creditoOrcamentario.via
    ]
  }
  
  mapaCreditosOrcamentarios = [:]
  fonteBusca = Dados.contabilidade.v1.recursos.creditosOrcamentarios;
  camposBusca = "recursoVinculo(recurso(numero), valor), creditoOrcamentario(id, dataSancao, tipo, valor, despesa(numero,acao(numero), programa(numero), entidade(id), organograma(numero), funcao(numero), subfuncao(numero), natureza(camposAdicionais(padrao(natureza_tce)), numero)))"
  filtroBusca = "creditoOrcamentario.exercicio.ano = $exercicio"
  dadosBusca = fonteBusca.busca(campos: camposBusca, criterio: filtroBusca)
  percorrer (dadosBusca) { item ->
    recurso = [
      numero: item.recursoVinculo.recurso.numero,
      valor: item.recursoVinculo.valor
    ]
    se (!mapaCreditosOrcamentarios[item.creditoOrcamentario.id]){
      mapaCreditosOrcamentarios[item.creditoOrcamentario.id] = [
        credito: item.creditoOrcamentario.id,
        dataSancao: item.creditoOrcamentario.dataSancao,
        tipo: item.creditoOrcamentario.tipo,
        entidade: item.creditoOrcamentario.despesa?.entidade?.id?:0,
        despesa: item.creditoOrcamentario.despesa?.numero?:0,
        organograma: item.creditoOrcamentario.despesa?.organograma?.numero?:"",
        funcao: item.creditoOrcamentario.despesa?.funcao?.numero?:"",
        subfuncao: item.creditoOrcamentario.despesa?.subfuncao?.numero?:"",
        programa: item.creditoOrcamentario.despesa?.programa?.numero?:"",
        acao: item.creditoOrcamentario.despesa?.acao?.numero?:"",
        natureza: item.creditoOrcamentario.despesa?.natureza?.numero?:"",
        natureza_tce: item.creditoOrcamentario.despesa?.natureza?.camposAdicionais?.padrao?.natureza_tce?:"",
        recursos: [recurso],
        valor: item.creditoOrcamentario.valor
      ]
    }senao{
      mapaCreditosOrcamentarios[item.creditoOrcamentario.id].recursos << recurso
    }
  }
  
  mapaOrigensCreditosOrcamentarios = [:]
  fonteBusca = Dados.contabilidade.v1.recursos.origensCreditosOrcamentarios;
  camposBusca = "id,recursoVinculo(recurso(numero), valor), origemCreditoOrcamentarioVinculo(id, creditoOrcamentario(id, dataSancao), tipo, despesa(numero,acao(numero), programa(numero), entidade(id), organograma(numero), funcao(numero), subfuncao(numero), natureza(camposAdicionais(padrao(natureza_tce)), numero)), origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario(descricao,enquadramento))"
  filtroBusca = "origemCreditoOrcamentarioVinculo.creditoOrcamentario.exercicio.ano = $exercicio"
  dadosBusca = fonteBusca.busca(campos: camposBusca, criterio: filtroBusca)
  percorrer (dadosBusca) { item ->
    mapaOrigensCreditosOrcamentarios[item.id] = [
      credito: item.origemCreditoOrcamentarioVinculo.creditoOrcamentario.id,
      dataSancao: item.origemCreditoOrcamentarioVinculo.creditoOrcamentario.dataSancao,
      tipo: item.origemCreditoOrcamentarioVinculo.tipo,
      entidade: item.origemCreditoOrcamentarioVinculo.despesa?.entidade?.id?:0,
      despesa: item.origemCreditoOrcamentarioVinculo.despesa?.numero?:0,
      organograma: item.origemCreditoOrcamentarioVinculo.despesa?.organograma?.numero?:"",
      funcao: item.origemCreditoOrcamentarioVinculo.despesa?.funcao?.numero?:"",
      subfuncao: item.origemCreditoOrcamentarioVinculo.despesa?.subfuncao?.numero?:"",
      programa: item.origemCreditoOrcamentarioVinculo.despesa?.programa?.numero?:"",
      acao: item.origemCreditoOrcamentarioVinculo.despesa?.acao?.numero?:"",
      natureza: item.origemCreditoOrcamentarioVinculo.despesa?.natureza?.numero?:"",
      natureza_tce: item.origemCreditoOrcamentarioVinculo.despesa?.natureza?.camposAdicionais?.padrao?.natureza_tce?:"",
      recurso: item.recursoVinculo.recurso.numero,
      valor: item.recursoVinculo.valor,
      enquadramento: item.origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento,
      descricaoOrigem: item.origemCreditoOrcamentarioVinculo.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao
    ]
  }
  
  fonteBusca = Dados.contabilidade.v1.origensCreditosOrcamentariosVinculos;
  camposBusca = "id, valor, creditoOrcamentario(id, dataSancao), tipo, despesa(numero,acao(numero), programa(numero), entidade(id), organograma(numero),funcao(numero),subfuncao(numero),natureza(camposAdicionais(padrao(natureza_tce)), numero)), origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario(descricao,enquadramento)"
  filtroBusca = "creditoOrcamentario.exercicio.ano = $exercicio and tipo = 'NAO_IDENTIFICADO'"
  dadosBusca = fonteBusca.busca(campos: camposBusca, criterio: filtroBusca)
  percorrer (dadosBusca) { item ->
    mapaOrigensCreditosOrcamentarios[item.id] = [
      credito: item.creditoOrcamentario.id,
      dataSancao: item.creditoOrcamentario.dataSancao,
      tipo: item.tipo,
      entidade: item.despesa?.entidade?.id?:0,
      despesa: item.despesa?.numero?:0,
      organograma: item.despesa?.organograma?.numero?:"",
      funcao: item.despesa?.funcao?.numero?:"",
      subfuncao: item.despesa?.subfuncao?.numero?:"",
      programa: item.despesa?.programa?.numero?:"",
      acao: item.despesa?.acao?.numero?:"",
      natureza: item.despesa?.natureza?.numero?:"",
      natureza_tce:item.despesa?.natureza?.camposAdicionais?.padrao?.natureza_tce?:"",        
      recurso: "",
      valor: item.valor,
      enquadramento: item.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.enquadramento,
      descricaoOrigem: item.origemCreditoOrcamentarioExercicio.origemCreditoOrcamentario.descricao
    ]
  }
  
  listaRetorno = [];
  
  // Retornando origens
  mapaOrigensCreditosOrcamentarios.each{k,o ->
    se (mapaPropostaOrcamentaria[o.credito]){
      p = mapaPropostaOrcamentaria[o.credito];
      se (o?.tipo == "DESPESA"){
        se (o.entidade==entidade || entidade == 0){
          listaRetorno << [
            dataSancao: p.dataSancao,
            decretoNumero: p.decretoNumero,
            decretoData: p.decretoData,
            decretoTexto: p.decretoTexto,
            decretoTipo: p.decretoTipo,
            leiId: p.leiId,
            leiNumero: p.leiNumero,
            leiData: p.leiData,
            leiTexto: p.leiTexto,
            leiTipo: p.leiTipo,
            via: p.via,
            tipoMovimentacao: "ORIGEM",
            entidade: o.entidade,
            despesa: o.despesa,
            organograma: o.organograma,
            funcao: o.funcao,
            subfuncao: o.subfuncao,
            programa: o.programa?:"0",
            acao: o.acao,
            natureza: o.natureza,
            natureza_tce: o.natureza_tce,
            recurso: o.recurso,
            valor: o.valor,
            enquadramento: o.enquadramento,
            descricaoOrigem: o.descricaoOrigem,
            decretoNatureza: p.decretoNatureza, // Para validação
            decretoDataCriacao: p.decretoDataCriacao, // Para validação
            decretoTipoDescricao: p.decretoTipoDescricao, // Para validação
            leiNatureza: p.leiNatureza, // Para validação
            leiDataCriacao: p.leiDataCriacao, // Para validação
            leiTipoDescricao: p.leiTipoDescricao // Para validação
          ]
        }
      }
    }
  }

  // Retornando créditos
  mapaCreditosOrcamentarios.each{k,c ->
    se (mapaPropostaOrcamentaria[c.credito]) {
      p = mapaPropostaOrcamentaria[c.credito]
      se (c?.tipo == "DESPESA"){
        percorrer(c.recursos){ r ->
          se (c.valor==r.valor){
            valorCredito = c.valor
          }senao{
            valorCredito = Numeros.arredonda(c.valor/c.valor*r.valor,2)
          }
          se (c.entidade==entidade || entidade == 0){
            listaRetorno << [
              dataSancao: p.dataSancao,
              decretoNumero: p.decretoNumero,
              decretoData: p.decretoData,
              decretoTexto: p.decretoTexto,
              decretoTipo: p.decretoTipo,
              leiId: p.leiId,
              leiNumero: p.leiNumero,
              leiData: p.leiData,
              leiTexto: p.leiTexto,
              leiTipo: p.leiTipo,
              via: p.via,
              tipoMovimentacao: "DESTINO",
              entidade: c.entidade,
              despesa: c.despesa,
              organograma: c.organograma,
              funcao: c.funcao,
              subfuncao: c.subfuncao,
              programa: c.programa?:"0",
              acao: c.acao,
              natureza: c.natureza,
              natureza_tce: c.natureza_tce,
              recurso: r.numero,
              valor: valorCredito,
              enquadramento: c.enquadramento?:"ANULACAO_DOTACAO",
              descricaoOrigem: c.descricaoOrigem?:"Crédito não identificado",
              decretoNatureza: p.decretoNatureza, // Para validação
              decretoDataCriacao: p.decretoDataCriacao, // Para validação
              decretoTipoDescricao: p.decretoTipoDescricao, // Para validação
              leiNatureza: p.leiNatureza, // Para validação
              leiDataCriacao: p.leiDataCriacao, // Para validação
              leiTipoDescricao: p.leiTipoDescricao // Para validação
            ]
          }
        }
      }
    }
  }
  
  retornar listaRetorno;
}

checaVigencia_conta_tipoApl = { contaBancariaEntidadeId, tipoAplicacaoId, dataReferencia ->
  dataReferencia_format = dataReferencia.format("yyyy-MM-dd")
  vigente = false
  
  se(tipoAplicacaoId?:false){
    fonteVTA = Dados.contabilidade.v1.contasBancarias.vigenciasTipoAplicacao;
    criterioVTA = "contaBancariaEntidade.id = $contaBancariaEntidadeId and tipoAplicacao.id = $tipoAplicacaoId"
    criterioVTA += " and dataInicial <= $dataReferencia_format and (dataFinal is null or dataFinal >= $dataReferencia_format)"
    dadosVTA = fonteVTA.busca(campos: "id", criterio:criterioVTA)
    
    vigente = dadosVTA.size() > 0
  }senao{
    fonteV = Dados.contabilidade.v1.contasBancarias.vigencias;
    criterioV = "contaBancariaEntidade.id = $contaBancariaEntidadeId"
    criterioV += " and dataInicial <= $dataReferencia_format and (dataFinal is null or dataFinal >= $dataReferencia_format)"
    dadosV = fonteV.busca(campos: "id", criterio:criterioV)
    
    vigente = dadosVTA.size() > 0
  }
  
  retornar vigente
}

// TEM UM IGUAL A ESTE NO COMPONENTE util_sigfis_funcoes_2026
// EU PREFERI NÃO CENTRALIZAR AS DUAS FUNÇÕES SÓ AQUI, PORQUE A PROJETA TAMBÉM USA AS FUNÇÕES DO SIGFIS E AÍ PODE ACONTECER ERRO DE REFERÊNCIA
// E TAMBÉM CASO EU TIVER QUE MEXER EM ALGO NA FUNÇÃO DO SIGFIS NÃO ATRAPALHA OS OUTROS LUGARES QUE NÃO SÃO DO SIGFIS
getConfiguracaoPlanoContasId = { exercicio, entidade ->
  planoContas = Dados.contabilidade.v1.parametroEscrituracao;
  campos = "configuracao(id,descricao)";
  criterio = "entidade.id = $entidade and exercicio.ano = $exercicio";
  planoConta = planoContas.busca(campos:campos, criterio:criterio, primeiro: true);
  
  retornar planoConta.configuracao?.id?:"";
}

// TEM UM IGUAL A ESTE NO COMPONENTE util_sigfis_funcoes_2026
// EU PREFERI NÃO CENTRALIZAR AS DUAS FUNÇÕES SÓ AQUI, PORQUE A PROJETA TAMBÉM USA AS FUNÇÕES DO SIGFIS E AÍ PODE ACONTECER ERRO DE REFERÊNCIA
// E TAMBÉM CASO EU TIVER QUE MEXER EM ALGO NA FUNÇÃO DO SIGFIS NÃO ATRAPALHA OS OUTROS LUGARES QUE NÃO SÃO DO SIGFIS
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

// TEM UM IGUAL A ESTE NO COMPONENTE util_sigfis_funcoes_2026
// EU PREFERI NÃO CENTRALIZAR AS DUAS FUNÇÕES SÓ AQUI, PORQUE A PROJETA TAMBÉM USA AS FUNÇÕES DO SIGFIS E AÍ PODE ACONTECER ERRO DE REFERÊNCIA
// E TAMBÉM CASO EU TIVER QUE MEXER EM ALGO NA FUNÇÃO DO SIGFIS NÃO ATRAPALHA OS OUTROS LUGARES QUE NÃO SÃO DO SIGFIS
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

// TEM UM IGUAL A ESTE NO COMPONENTE util_sigfis_funcoes_2026
// EU PREFERI NÃO CENTRALIZAR AS DUAS FUNÇÕES SÓ AQUI, PORQUE A PROJETA TAMBÉM USA AS FUNÇÕES DO SIGFIS E AÍ PODE ACONTECER ERRO DE REFERÊNCIA
// E TAMBÉM CASO EU TIVER QUE MEXER EM ALGO NA FUNÇÃO DO SIGFIS NÃO ATRAPALHA OS OUTROS LUGARES QUE NÃO SÃO DO SIGFIS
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

// a prioridade das contas contábeis é:
// - 1º o campo adicional
// - 2º a conta contábil vinculada
// - por último a conta contábil da equivalência
// TEM UM IGUAL A ESTE NO COMPONENTE util_sigfis_funcoes_2026
// EU PREFERI NÃO CENTRALIZAR AS DUAS FUNÇÕES SÓ AQUI, PORQUE A PROJETA TAMBÉM USA AS FUNÇÕES DO SIGFIS E AÍ PODE ACONTECER ERRO DE REFERÊNCIA
// E TAMBÉM CASO EU TIVER QUE MEXER EM ALGO NA FUNÇÃO DO SIGFIS NÃO ATRAPALHA OS OUTROS LUGARES QUE NÃO SÃO DO SIGFIS
// e também porque está função de uso geral não precisa buscar tipoContaBancaria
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
    
    //O original que está no componente util_sigfis_funcoes_2026 usa a conta contábil do campo adicional também, mas isto é uma marreta pro SIGFIS, que pode gerar confusão em outros casos
    //contaContabil = fonteMapaContas[[mascara:contaContabil]]?.conta?:contaContabil
    cc_info = [
      contaContabil: contaContabil
      //tipoContaBancaria: tipoContaBancaria
    ]
  }senao{
    criterioVT = "contaBancariaEntidade.id = $contaBancariaEntidadeId and entidade.id = $entidade and tipoAplicacao.id = $tipoAplicacaoId"
    dadosVT = fonteVT.busca(campos: "id, contaBancariaEntidade.classificacao.descricao", criterio:criterioVT, primeiro:true)
    contaContabil = fonteVCC.busca(campos:"mascara", criterio:"idOrigem = $dadosVT.id and tipo = 'TIPO_APLICACAO' and exercicio.ano = $exercicio and entidade.id = $entidade", primeiro:true)?.mascara;
    contaContabil = contaContabil?:ContaContabilEquiv
    
    //O original que está no componente util_sigfis_funcoes_2026 usa a conta contábil do campo adicional também, mas isto é uma marreta pro SIGFIS, que pode gerar confusão em outros casos
    //contaContabil = fonteMapaContas[[mascara:contaContabil]]?.conta?:contaContabil
    
    cc_info = [
      contaContabil: contaContabil
      //tipoContaBancaria: tipoContaBancaria
    ]
  }
  
  retornar cc_info
}

Scripts.exportar(
  getMapaRecursosComCampoAdicionalTCE:getMapaRecursosComCampoAdicionalTCE,
  getAlteracoesOrcamentarias:getAlteracoesOrcamentarias,
  checaVigencia_conta_tipoApl:checaVigencia_conta_tipoApl,
  getConfiguracaoPlanoContasId:getConfiguracaoPlanoContasId,
  getEquivalenciaBanco:getEquivalenciaBanco,
  getEquivalenciaConsignacoes:getEquivalenciaConsignacoes,
  getMapaContaContabilCampoAdicionalTCEByMascara:getMapaContaContabilCampoAdicionalTCEByMascara,
  getContaContabil:getContaContabil
)