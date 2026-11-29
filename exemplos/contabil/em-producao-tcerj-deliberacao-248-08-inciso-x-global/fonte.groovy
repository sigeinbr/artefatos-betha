esquema = [
  nroSigfis: Esquema.caracter,
  tipoAto: Esquema.caracter,
  possuiVinculoPPA: Esquema.caracter,
  preexistente: Esquema.caracter,
  justificativa: Esquema.caracter,
  fonteRecurso: Esquema.caracter,
  valorContratadoAteAbril: Esquema.numero,
  valorContratadoAposAbril: Esquema.numero,
  valorEmpenhadoContratadoAteAbril: Esquema.numero,
  valorEmpenhadoContratadoAposAbril: Esquema.numero,
  valorNaoEmpenhadoContratadoAteAbril: Esquema.numero,
  valorNaoEmpenhadoContratadoAposAbril: Esquema.numero
]

fonteInciso = Dados.dinamico.v2.novo(esquema)

//parametros
p_exercicio = parametros.p_exercicio.valor
p_entidade = parametros.p_entidade.selecionado.valor
p_naoEmpenhado = parametros.p_naoEmpenhado.selecionado.valor

//mapas
mapaContratoContabil_contratado = [:]
mapaContratoContabil_empenhado = [:]

//função para dizer se um aditivo é positivo, negativo ou sem valor com base na classificação dele se a classificação for nula,
//será considerado que o valor em questão é referente a um contrato e por isso será retornado sem alterações
acrescimo_supressao_por_classificacao_aditivo = { valor, classificacao ->
  retorno = 0
  
  switch(classificacao){
    case "ACRESCIMO" : retorno = valor; break;
    case "PRAZO_ACRESCIMO" : retorno = valor; break;
    case "ALTERACAO_PROJETO_ESPECIFICACAO" : retorno = valor; break;
    case "SUPRESSAO" : retorno = -valor; break;
    case "PRAZO_SUPRESSAO" : retorno = -valor; break;
    case "" : retorno = valor; break;
  }
  
  return retorno
}

// dados da contratação
fonteC = Dados.contratos.v1.contratacoes;
camposC = "dataFimVigencia, dataNovaVigenciaFinal, valorOriginal, camposAdicionais.padrao(codigoTipoAtoJuridico, numeroAtoJuridicoTCE)"
criterioC = "entidade.id = $p_entidade and ano <= $p_exercicio"
dadosC = fonteC.busca(campos:camposC, criterio:criterioC)
dadosC = dadosC.findAll{it.dataFimVigencia >= Datas.data(p_exercicio+1,1,1) || (it.dataNovaVigenciaFinal != null && it.dataNovaVigenciaFinal >= Datas.data(p_exercicio+1,1,1))}

percorrer (dadosC) { cont ->
  contratacao_possui_solicitacao = false
  lista_aditivo_com_solicitacao = []
  
  // pegando solicitações que o contrato em questão possui até dia 31 de dezembro do exercício informado
  fonteSF = Dados.contratos.v1.solicitacoesFornecimento;
  camposSF = "id, numero, ano, dataSolicitacao, referenciaAditivo, contratacao(id,valorOriginal,dataAssinatura), aditivo(id,dataAditivo, valorAditivo, tipoAditivo.classificacao)"
  criterioSF = "contratacao.id = $cont.id and dataSolicitacao <= $p_exercicio-12-31"
  
  dadosSF = fonteSF.busca(campos:camposSF, criterio:criterioSF)
  
  percorrer (dadosSF) { isf ->
    recurso = 0 // na ausência de recurso o recurso é 0
    listaRecursos = [] //vou acumular os recursos das interações e pegar aquele com o menor número
    
    // se a contratação não possuir solicitação até o final do exercício escolhido, mais abaixo eu pego o valor dela separadamente
    se(isf.referenciaAditivo == 'N'){
      contratacao_possui_solicitacao = true
    }
    
    // informando os aditivos que já entraram no cálculo por terem solicitação até o final do ano informado para que com isso eu possa
    // mais embaixo pegar apenas os aditivos sem solicitação
    se(isf.referenciaAditivo == 'S'){
      lista_aditivo_com_solicitacao << isf.aditivo.id
    }
      
    //pegando recurso da solicitação
    camposSFD = "despesa(recursoContabil(numero))"
    criterioSFD = "solicitacaoFornecimento.id = $isf.id"
    dadosSFD = fonteSF.despesas.busca(campos:camposSFD, criterio:criterioSFD)
    dadosSFD = dadosSFD.findAll{it.despesa?.recursoContabil?.numero?:false}
    recurso = Numeros.numero(dadosSFD.min{
      it?.despesa?.recursoContabil?.numero?.esquerda(4)
    }?.despesa?.recursoContabil?.numero?.esquerda(4)?:"0")
    
    //se mesmo após tentar pegar o recurso da solicitação o recurso continua 0, o recurso pego será o da interação contábil, se houver
    se(recurso == 0){
      //pegando interações com a contabilidade
      fonteIC = Dados.contratos.v1.interacoesContabilidade;
      filtroIC = "solicitacaoFornecimento.id = $isf.id and situacao in ('CONTABILIZADO_AUTOMATICAMENTE','CONTABILIZADO_MANUALMENTE')"
      dadosIC = fonteIC.busca(campos:"id", criterio:filtroIC).collect{it}
      
      percorrer (dadosIC) { iic ->
        fonteICD = Dados.contratos.v1.interacoesContabilidade.desdobramentos;
        camposICD = "despesa.recursoContabil.numero"
        filtroICD = "interacaoContabilidade.id = $iic.id"       
        dadosICD = fonteICD.busca(criterio:filtroICD,campos:camposICD)
        
        percorrer (dadosICD) { iicd ->
          listaRecursos << Numeros.numero(iicd?.despesa?.recursoContabil?.numero?.esquerda(4)?:"0")
        }
      }
      
      // se houver mais de uma interação contábil contabilizada para a mesma solicitação (o que não é esperado) será pego o menor recurso que essas interações possuírem
      recurso = listaRecursos.min()?:0
    }
    
    //chaves dos mapas
    chave_contratado = [
      identif: isf.referenciaAditivo == 'S' ? "aditivo: $isf.aditivo.id" : "contrato: $isf.contratacao.id",
      nroSigfis: cont?.camposAdicionais?.padrao?.numeroAtoJuridicoTCE?:0,
      tipoAto: cont?.camposAdicionais?.padrao?.codigoTipoAtoJuridico?.valor?:""
    ]
    
    chaveMapa_empenhado = [
      recurso: recurso,
      nroSigfis: cont?.camposAdicionais?.padrao?.numeroAtoJuridicoTCE?:0,
      tipoAto: cont?.camposAdicionais?.padrao?.codigoTipoAtoJuridico?.valor?:""
    ]
    
    //buscando anulações da solicitacao em questão antes do final do ano selecionado
    fonteAn = Dados.contratos.v1.solicitacoesFornecimento.anulacoes;
    criterioAn = "solicitacaoFornecimento.id = $isf.id and dataAnulacao <= $p_exercicio-12-31"
    
    anulacoes_ids = fonteAn.busca(campos: "id", criterio:criterioAn).collect{it.id}
     
    //inicializando item no mapa caso não tiver sido inicializado ainda
    se(!(mapaContratoContabil_contratado[chave_contratado])){
      mapaContratoContabil_contratado[chave_contratado] = []
    }
    
    //Contratação ou aditivo da solicitação é de até 30/04
    se((isf.referenciaAditivo == 'N' && isf.contratacao.dataAssinatura <= Datas.data(p_exercicio,4,30)) ||
       (isf.referenciaAditivo == 'S' && isf.aditivo.dataAditivo <= Datas.data(p_exercicio,4,30))){
      mapaContratoContabil_contratado[chave_contratado] << [
        tipo: isf.referenciaAditivo,
        recurso: recurso,
        valorContratadoAteAbril: isf.referenciaAditivo == 'S' ? acrescimo_supressao_por_classificacao_aditivo(isf.aditivo.valorAditivo, isf.aditivo.tipoAditivo.classificacao) : isf.contratacao.valorOriginal,
        valorContratadoAposAbril: 0
      ]
    }
    
    //Contratação ou aditivo da solicitação é de depois de 30/04
    se((isf.referenciaAditivo == 'N' && isf.contratacao.dataAssinatura > Datas.data(p_exercicio,4,30)) ||
       (isf.referenciaAditivo == 'S' && isf.aditivo.dataAditivo > Datas.data(p_exercicio,4,30))){
      mapaContratoContabil_contratado[chave_contratado] << [
        tipo: isf.referenciaAditivo,
        recurso: recurso,
        valorContratadoAteAbril: 0,
        valorContratadoAposAbril: isf.referenciaAditivo == 'S' ? acrescimo_supressao_por_classificacao_aditivo(isf.aditivo.valorAditivo, isf.aditivo.tipoAditivo.classificacao) : isf.contratacao.valorOriginal
      ]
    }
    
    // O valor do empenho virá dos itens pois as anulações são por item da solicitação e não por solicitação
    // Por isto que esta fonte foi escolhida
    fonteSFI = Dados.contratos.v1.solicitacoesFornecimento.itens;
    camposSFI = "id, valorTotal, numero"
    criterioSFI = "solicitacaoFornecimento.id = $isf.id"
    dadosSFI = fonteSFI.busca(campos:camposSFI, criterio:criterioSFI)
    
    percorrer (dadosSFI) { isfi ->
      // vendo se o item em questão sofreu anulação
      valorAnulado = 0
      
      se(anulacoes_ids?:false){
        fonteAI = Dados.contratos.v1.anulacao.itens;
        criterioAI = "anulacao.id in (${anulacoes_ids.join(',')}) and solFornecItem.numero = $isfi.numero"
        dadosAI = fonteAI.busca(campos: "vlAnulado", criterio:criterioAI)
        
        valorAnulado = dadosAI.sum{it.vlAnulado}?:0
      }
      
      //Contratação ou aditivo da solicitação é de antes de 30/04
      se((isf.referenciaAditivo == 'N' && isf.contratacao.dataAssinatura <= Datas.data(p_exercicio,4,30)) ||
         (isf.referenciaAditivo == 'S' && isf.aditivo.dataAditivo <= Datas.data(p_exercicio,4,30))){
        se(!(mapaContratoContabil_empenhado[chaveMapa_empenhado]?:false)){
          mapaContratoContabil_empenhado[chaveMapa_empenhado] = [
            valorEmpenhadoContratadoAteAbril:acrescimo_supressao_por_classificacao_aditivo((isfi.valorTotal - valorAnulado), (isf.aditivo?.tipoAditivo?.classificacao)),
            valorEmpenhadoContratadoAposAbril:0
          ]
        }senao{
          mapaContratoContabil_empenhado[chaveMapa_empenhado].valorEmpenhadoContratadoAteAbril += acrescimo_supressao_por_classificacao_aditivo((isfi.valorTotal - valorAnulado), (isf.aditivo?.tipoAditivo?.classificacao))
        }
      }
      
      //Contratação ou aditivo da solicitação é de depois de 30/04
      se((isf.referenciaAditivo == 'N' && isf.contratacao.dataAssinatura > Datas.data(p_exercicio,4,30)) ||
         (isf.referenciaAditivo == 'S' && isf.aditivo.dataAditivo > Datas.data(p_exercicio,4,30))){
        se(!(mapaContratoContabil_empenhado[chaveMapa_empenhado]?:false)){
          mapaContratoContabil_empenhado[chaveMapa_empenhado] = [
            valorEmpenhadoContratadoAteAbril:0,
            valorEmpenhadoContratadoAposAbril:acrescimo_supressao_por_classificacao_aditivo((isfi.valorTotal - valorAnulado), (isf.aditivo?.tipoAditivo?.classificacao))
          ]
        }senao{
          mapaContratoContabil_empenhado[chaveMapa_empenhado].valorEmpenhadoContratadoAposAbril += acrescimo_supressao_por_classificacao_aditivo((isfi.valorTotal - valorAnulado), (isf.aditivo?.tipoAditivo?.classificacao))
        }
      }
    }
  }
  
  // pegando valor da contratação separadamente caso ela não possuir solicitações até o final do exercício escolhido
  se(contratacao_possui_solicitacao == false){
    chave_contratado = [
      nroSigfis: cont?.camposAdicionais?.padrao?.numeroAtoJuridicoTCE?:0,
      tipoAto: cont?.camposAdicionais?.padrao?.codigoTipoAtoJuridico?.valor?:"",
      identif: "contrato: $cont.id"
    ]

    //inicializando item no mapa caso não tiver sido inicializado ainda
    se(!(mapaContratoContabil_contratado[chave_contratado])){
      mapaContratoContabil_contratado[chave_contratado] = []
    }

    //Aditivo da solicitação é de até 30/04
    se(cont.dataAssinatura <= Datas.data(p_exercicio,4,30)){
      mapaContratoContabil_contratado[chave_contratado] << [
          tipo: 'N',
          recurso: 0,
          valorContratadoAteAbril: cont.valorOriginal,
          valorContratadoAposAbril: 0
      ]
    }senao{ //Aditivo da solicitação é de após 30/04
      mapaContratoContabil_contratado[chave_contratado] << [
          tipo: 'N',
          recurso: 0,
          valorContratadoAteAbril: 0,
          valorContratadoAposAbril: cont.valorOriginal
      ]
    }
  }
  
  // pegando valor dos aditivos que não possuem solicitações até o final do exercício escolhido
  fonteA = Dados.contratos.v1.contratacoes.aditivos;
  camposA = "id, dataAditivo, valorAditivo, contratacao.camposAdicionais.padrao(numeroAtoJuridicoTCE, codigoTipoAtoJuridico)"
  criterioA = "entidade.id = $p_entidade and dataAditivo <= $p_exercicio-12-31 and contratacao.id = $cont.id"
  dadosA = fonteA.busca(campos:camposA, criterio:criterioA)
  dadosA = dadosA.findAll{!(it.id in lista_aditivo_com_solicitacao)}
  
  percorrer (dadosA) { ia ->
    chave_contratado = [
      nroSigfis: ia.contratacao?.camposAdicionais?.padrao?.numeroAtoJuridicoTCE?:0,
      tipoAto: ia.contratacao?.camposAdicionais?.padrao?.codigoTipoAtoJuridico?.valor?:"",
      identif: "aditivo: $ia.id"
    ]

    //inicializando item no mapa caso não tiver sido inicializado ainda
    se(!(mapaContratoContabil_contratado[chave_contratado])){
      mapaContratoContabil_contratado[chave_contratado] = []
    }
    
    //Aditivo da solicitação é de até 30/04
    se(ia.dataAditivo <= Datas.data(p_exercicio,4,30)){
      mapaContratoContabil_contratado[chave_contratado] << [
          tipo: 'S',
          recurso: 0,
          valorContratadoAteAbril: acrescimo_supressao_por_classificacao_aditivo(ia.valorAditivo, ia.tipoAditivo.classificacao),,
          valorContratadoAposAbril: 0
      ]
    }senao{ //Aditivo da solicitação é de após 30/04
      mapaContratoContabil_contratado[chave_contratado] << [
          tipo: 'S',
          recurso: 0,
          valorContratadoAteAbril: 0,
          valorContratadoAposAbril: acrescimo_supressao_por_classificacao_aditivo(ia.valorAditivo, ia.tipoAditivo.classificacao),
      ]
    }
  }
}

// criando um item no mapa que os campos da chave sem valor, sem isso os valores de contratos e aditivos sem solicitação não vão ser pegos no .each abaixo
chaveMapa_empenhado = [
  recurso:0,
  nroSigfis:0,
  tipoAto:""
]

se(!(mapaContratoContabil_empenhado[chaveMapa_empenhado]?:false)){
  mapaContratoContabil_empenhado[chaveMapa_empenhado] = [
    valorEmpenhadoContratadoAteAbril:0,
    valorEmpenhadoContratadoAposAbril:0
  ]
}

mapaContratoContabil_empenhado = mapaContratoContabil_empenhado.sort{a,b ->
  a.key.nroSigfis <=> b.key.nroSigfis ?:
  a.key.tipoAto <=> b.key.tipoAto ?:
  a.key.recurso <=> b.key.recurso
}

imprimir "mapaContratoContabil_contratado: ${JSON.escrever(mapaContratoContabil_contratado)}"
imprimir "mapaContratoContabil_empenhado: ${JSON.escrever(mapaContratoContabil_empenhado)}"

//usando o mapa para alimentar o arquivo
mapaContratoContabil_empenhado.each{k,v ->
  // o mapa foi alimentado por diferentes solicitações dos mesmos contratos e aditivos e está agrupado pelo contrato/aditivo
  // aqui eu estou pegando para contrato/aditivo o registro que tenha o menor recurso
  listaContratoContabil_contratado = mapaContratoContabil_contratado.findAll{a -> a.key.nroSigfis == k.nroSigfis && a.key.tipoAto == k.tipoAto}.collect{a -> a.value.min{b -> b.recurso}}
  contratado_ateAbril = listaContratoContabil_contratado.findAll{a -> "$a.recurso" == "$k.recurso"}?.sum{a -> a.valorContratadoAteAbril}?:0
  contratado_aposAbril = listaContratoContabil_contratado.findAll{a -> "$a.recurso" == "$k.recurso"}?.sum{a -> a.valorContratadoAposAbril}?:0

  // convertendo o tipo do ato para ficar da forma que o TCE pede
  tipoAto = ""
  
  switch(k.tipoAto){
    case "1" : tipoAto = 1; break;
    case "8" : tipoAto = 2; break;
    case "7" : tipoAto = 3; break;
  }

  linha = [
    nroSigfis: k.nroSigfis,
    tipoAto: tipoAto,
    possuiVinculoPPA: 0,
    preexistente: 0,
    justificativa: "",
    fonteRecurso: k.recurso,
    valorContratadoAteAbril: contratado_ateAbril,
    valorContratadoAposAbril:  contratado_aposAbril,
    valorEmpenhadoContratadoAteAbril: v.valorEmpenhadoContratadoAteAbril,
    valorEmpenhadoContratadoAposAbril: v.valorEmpenhadoContratadoAposAbril,
    valorNaoEmpenhadoContratadoAteAbril: p_naoEmpenhado == "SALDO_POSTERIOR" ? (contratado_ateAbril - v.valorEmpenhadoContratadoAteAbril) : 0,
    valorNaoEmpenhadoContratadoAposAbril: p_naoEmpenhado == "SALDO_POSTERIOR" ? (contratado_aposAbril - v.valorEmpenhadoContratadoAposAbril) : 0
  ]
  
  se("$linha.valorContratadoAteAbril"+"$linha.valorContratadoAposAbril"+"$linha.valorEmpenhadoContratadoAteAbril"+"$linha.valorEmpenhadoContratadoAposAbril" != "0000"){
    fonteInciso.inserirLinha(linha)
  }
}

retornar fonteInciso


// INSTRUÇÕES QUE RECEBI NA CRIAÇÃO DO SCRIPT
// a fonte é pega primeiro da despesa da solicitação, só devo pegar da interação contábil se não
// tiver fonte na solicitação, só pegar fonte de interação contabilizada e contabilizada manualmente

// é possível que cada item da solicitação tenha uma fonte de recurso
// é possível que cada item da interação tenha uma fonte de recurso
// mas os clientes da Custom e da Sigein foram instruídos a não fazer essa separação foram a instruídos
// a tratar cada solicitação como sendo um único empenho com uma única fonte de recurso