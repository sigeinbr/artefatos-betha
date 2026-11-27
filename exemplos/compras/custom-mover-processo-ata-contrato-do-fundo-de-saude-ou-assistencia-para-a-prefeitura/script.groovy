p_entidade = parametros.entidade.selecionado.valor
p_processo = parametros.processo?.selecionado?.valor?:null
p_ata = parametros.ata?.selecionado?.valor?:null
p_contrato = parametros.contrato?.selecionado?.valor?:null
token = parametros.token.valor

mapaItens = [:]
mapaLotes = [:]
mapaParticipantes = [:]

// ================================================================
// ||                 PROCESSOS ADMINISTRATIVOS                  ||
// ================================================================

//ENVIO DE PROCESSO
se(p_processo){
  imprimir "ENVIANDO PROCESSO"
  fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
  filtroProcessosAdministrativos = "entidade.id = $p_entidade and id = $p_processo"
  ipa = fonteProcessosAdministrativos.busca(
    criterio: filtroProcessosAdministrativos,
    campos: "parametroExercicio(id, exercicio), localEntrega(id), tipoObjeto(id), formaJulgamento(id), prazoEntrega(id), formaPagamento(id), regimeExecucao(id), formaContratacao(membroComissao(id, comissaoLicitacao(id)), modalidade(id), fundamentacaoLegal(id), responsavel(id), tipoContratacao, numeroSequencial, anoSequencial, numeroChamadaPublica, registroPreco, dataInicioRecebimentoEnvelope, dataFinalRecebimentoEnvelope, dataAberturaEnvelope, modoDisputa, dtFormaContratacao), numeroProcesso, dataProcesso, numeroProtocolo, anoProtocolo, objeto, controleSaldo, observacao, justificativa, anoCompraPncp, numeroSequencialCompraPncp, cnpjCompraPncp",
    primeiro:true
  )
  
  processo = [
    parametroExerc: [id: ipa.parametroExercicio.id],
    localEntrega: [id: ipa.localEntrega.id],
    tipoObjeto: [id: ipa.tipoObjeto.id],
    formaJulgamento: [id: ipa.formaJulgamento.id],
    prazoEntrega: [id: ipa.prazoEntrega.id],
    formaPagamento: [id: ipa.formaPagamento.id],
    regimeExecucao: [id: ipa.regimeExecucao?.id?:null],
    dataProcesso: ipa.dataProcesso.formatar("yyyy-MM-dd"),
    numeroProcesso: ipa.numeroProtocolo,
    numeroProtocolo: ipa.numeroProtocolo?:null,
    anoProtocolo: ipa.anoProtocolo?:null,
    controleSaldo: [valor: ipa.controleSaldo],
    previsaoSubcontratacao: false,
    orcamentoSigiloso: false,
    observacao: ipa.observacao?:"" + " " + "(Processo movido da Saúde ou Assistência para a Prefeitura para sanar o problema do CNPJ, realizado por script para enviar o aditivo)",
    objeto: ipa.objeto,
    justificativa: ipa.justificativa?:"",
    numeroSequencialCompraPncp: ipa.numeroSequencialCompraPncp?:null,
    anoCompraPncp: ipa.anoCompraPncp?:null,
    cnpjCompraPncp: ipa.cnpjCompraPncp?:""
  ]
  imprimir processo
  
  url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${ipa.parametroExercicio.exercicio}/processos-administrativo"
  
  //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', 'Bearer ' + token);
  requisicao = requisicao.POST(processo , Http.JSON);
  requisicao.conteudo()
  
  ipProcessoCriado = requisicao.conteudo()
  imprimir "ENVIADO O PROCESSO, ESPERANDO 5 SEGUNDOS" + " " + ipProcessoCriado
  imprimir "-------------------------"
  
  esperar 3000
  
  imprimir "ENVIANDO A FORMA DE CONTRATAÇÃO DEPOIS DE 5 SEGUNDOS"
  
  fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
  filtroProcessosAdministrativos = "formaContratacao.numeroSequencial = $ipa.formaContratacao.numeroSequencial and formaContratacao.anoSequencial = $ipa.formaContratacao.anoSequencial and entidade.id = 350"
  sequencial = fonteProcessosAdministrativos.busca(criterio: filtroProcessosAdministrativos, primeiro:true)
  
  se (!sequencial) {
    imprimir "Sequencial não é repetido então foi cadastrado como deveria"
    formaContratacao = [
      processoAdmistrativo: [id: ipProcessoCriado],
      modalidade: [id: ipa.formaContratacao.modalidade.id],
      fundamentacaoLegal: [id: ipa.formaContratacao.fundamentacaoLegal.id],
      responsavel: [id: ipa.formaContratacao.responsavel.id],
      formaContratacao: [valor: ipa.formaContratacao.tipoContratacao, descricao: ipa.formaContratacao.tipoContratacao],
      numeroSequencial: ipa.formaContratacao.numeroSequencial,
      anoSequencial: ipa.formaContratacao.anoSequencial,
      registroPreco: ipa.formaContratacao.registroPreco,
      desclassificaPropostaInvalida: [valor: "CLASSIFICA"],
      desclassificaPropostaInvalidaLote: [valor: "NAO_APLICA"],
      dtFormaContratacao: ipa.formaContratacao.dtFormaContratacao.formatar("yyyy-MM-dd")
    ]
    
  } senao {
    imprimir "Sequencial já existia portanto foi cadastrado um fictício"
    formaContratacao = [
      processoAdmistrativo: [id: ipProcessoCriado],
      modalidade: [id: ipa.formaContratacao.modalidade.id],
      fundamentacaoLegal: [id: ipa.formaContratacao.fundamentacaoLegal.id],
      responsavel: [id: ipa.formaContratacao.responsavel.id],
      formaContratacao: [valor: ipa.formaContratacao.tipoContratacao, descricao: ipa.formaContratacao.tipoContratacao],
      numeroSequencial: ipa.formaContratacao.numeroSequencial + 200,
      anoSequencial: ipa.formaContratacao.anoSequencial,
      registroPreco: ipa.formaContratacao.registroPreco,
      desclassificaPropostaInvalida: [valor: "CLASSIFICA"],
      desclassificaPropostaInvalidaLote: [valor: "NAO_APLICA"],
      dtFormaContratacao: ipa.formaContratacao.dtFormaContratacao.formatar("yyyy-MM-dd")
    ]
  }
  
  se(ipa.formaContratacao.modoDisputa != ""){
    formaContratacao << [
      modoDisputa: [valor: ipa.formaContratacao.modoDisputa], 
    ]
  }
  
  se(ipa.formaContratacao.numeroChamadaPublica != 0){
    formaContratacao << [
      numeroChamadaPublica: ipa.formaContratacao.numeroChamadaPublica
    ]
  }
  
  se(ipa.formaContratacao.membroComissao.comissaoLicitacao.id != 0){
    formaContratacao << [
      comissao: [id: ipa.formaContratacao.membroComissao.comissaoLicitacao.id],
    ]
  }
  
  se(ipa.formaContratacao.membroComissao.id != 0){
    formaContratacao << [
      membroComissao: [id: ipa.formaContratacao.membroComissao.id]
    ]
  }
  
  imprimir formaContratacao
  
  url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${ipa.parametroExercicio.exercicio}/processos-administrativo/${ipProcessoCriado}/forma-contratacao"
  
  //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', 'Bearer ' + token);
  requisicao = requisicao.POST(formaContratacao , Http.JSON);
  imprimir "ENVIADO A FORMA DE CONTRATAÇÃO" + " " + requisicao.conteudo()
  imprimir "-------------------------"
  
  //ENVIANDO ENTIDADE PARTICIPANTE
  imprimir "ENVIANDO ENTIDADE PARTICIPANTE"
  
  entidade = [
    processoAdministrativo: [id: ipProcessoCriado],
    entidade: [id: p_entidade]
  ]
  
  imprimir entidade
  
  url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${ipa.parametroExercicio.exercicio}/processos-administrativo/${ipProcessoCriado}/entidades"
  
  //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', 'Bearer ' + token);
  requisicao = requisicao.POST(entidade , Http.JSON);
  idEntParticipante = requisicao.conteudo()
  imprimir "ENVIADO AS ENTIDADES PARTICIPANTES" + " " + requisicao.conteudo()
  imprimir "-------------------------"
  
  //ENVIO DOS TEXTOS
  imprimir "ENVIANDO OS TEXTOS"
  
  fonteTextos = Dados.compras.v1.processoadministrativo.textos;
  filtroTextos = "entidade.id = $p_entidade and processoAdministrativo.id = $p_processo"
  dadosTextos = fonteTextos.busca(
    criterio: filtroTextos,
    campos: "titulo, observacao, tipoTexto(id)"
  )
  
  percorrer (dadosTextos) { ite ->
    
    textos = [
      processoAdministrativo: [id: ipProcessoCriado],
      titulo: ite.titulo,
      tipoTexto: [id: ite.tipoTexto.id],
      observacao: ite.observacao?:""
    ]
    imprimir textos
    
    url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${ipa.parametroExercicio.exercicio}/processos-administrativo/${ipProcessoCriado}/textos"
    
    //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    requisicao = Http.servico(url);
    requisicao.cabecalho('Authorization', 'Bearer ' + token);
    requisicao = requisicao.POST(textos , Http.JSON);
    imprimir "ENVIADO OS TEXTOS" + " " + requisicao.conteudo()
    imprimir "-------------------------"
  }
  
  //ENVIO DOS ANEXOS (NAO FOI CONCLUIDO)
  /*imprimir "ENVIANDO OS ANEXOS"

fonteAnexos = Dados.compras.v1.procAdmTexto.anexos;
filtroAnexos = "processoAdministrativo.id = $p_processo"
dadosAnexos = fonteAnexos.busca(criterio: filtroAnexos,campos: "processoAdministrativoTexto(conteudo), anexo(id, identificadorOrigem, chaveNegocioOrigem, tipoProcessoOrigem, nome)")

percorrer (dadosAnexos) { ian ->
imprimir ian

fonteAnexosBase64 = Dados.compras.v1.anexosBase64;
dadosAnexosBase64 = fonteAnexosBase64.busca(campos: "conteudo",parametros:["idAnexo":dadosAnexos.anexo.id], primeiro:true)
imprimir dadosAnexosBase64.conteudo

anexos = [
identificadorOrigem: ian.anexo.identificadorOrigem,
chaveNegocioOrigem: ian.anexo.chaveNegocioOrigem,
tipoProcessoOrigem: ian.anexo.tipoProcessoOrigem,
nome: ian.anexo.nome,
conteudo: dadosAnexosBase64.conteudo
]
imprimir anexos

url = "https://services.compras.betha.cloud/compras-services/api/anexos/base64"

//requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
requisicao = Http.servico(url);
requisicao.cabecalho('Authorization', 'Bearer ' + token);
requisicao = requisicao.POST(anexos , Http.JSON);
imprimir "ENVIADO OS ANEXOS" + " " + requisicao.conteudo()
imprimir "-------------------------"
}*/
  
  //ENVIO DOS ITENS
  imprimir "ENVIANDO OS ITENS"
  
  fonteItens = Dados.compras.v1.processosAdministrativos.itens;
  filtroItens = "entidade.id = $p_entidade and configuracao.processoAdministrativo.id = $p_processo"
  dadosItens = fonteItens.busca(
    criterio: filtroItens,
    campos: "configuracao(valorUnitario, material(id), materialEspecificacao(id), processoAdministrativo(parametroExercicio(exercicio)), valorTotal, quantidade), numero, quantidade, total, percentual, tipoParticipacao, material(id), materialEspecificacao(id)",
    ordenacao: "numero asc"
  )
  
  percorrer (dadosItens) { ii ->
    
    itens = [
      processoAdministrativo: [id: ipProcessoCriado],
      configuracaoItem: [
        processoAdministrativo: [id: ipProcessoCriado],
        materialEspecificacao: [id: ii.materialEspecificacao.id],
        valorUnitario: ii.configuracao.valorUnitario,
        valorTotal: ii.configuracao.valorTotal,
        quantidadeTotal: ii.configuracao.quantidade
      ],
      numero: ii.numero,
      quantidade: ii.quantidade,
      valorUnitario: ii.configuracao.valorUnitario,
      valorTotal: ii.total,
      percentual: ii.percentual,
      tipoParticipacao: [valor: ii.tipoParticipacao],
      material: [id: ii.material.id],
      materialEspecificacao: [id: ii.materialEspecificacao.id]
    ]
    imprimir itens
    
    url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${ii.configuracao.processoAdministrativo.parametroExercicio.exercicio}/processos-administrativo/${ipProcessoCriado}/itens"
    //url = "https://services.compras.betha.cloud/compras-services/api/conversoes/lotes/processos-administrativo-itens"
    
    //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    requisicao = Http.servico(url);
    requisicao.cabecalho('Authorization', 'Bearer ' + token);
    requisicao = requisicao.POST(itens , Http.JSON);
    
    idNovoItem = Long.valueOf(requisicao.conteudo())
    
    mapaItens[ii.numero] = idNovoItem
    
    imprimir mapaItens
    imprimir "ENVIADO OS ITENS" + " " + requisicao.conteudo()
    imprimir "-------------------------"
  }
  
  //ENVIANDO LOTES (SE HOUVER)
  
  fonteLotes = Dados.compras.v1.processosAdministrativos.lotes;
  filtroLotes = "processoAdministrativo.id = $p_processo"
  dadosLotes = fonteLotes.busca(criterio: filtroLotes,campos: "numeroLote, precoMaximo, descricao, tipoParticipacao")
  
  temLote = dadosLotes.size()
  se(dadosLotes.size() > 0){
      imprimir "ENVIANDO LOTES"
    
    percorrer (dadosLotes) { itemLotes ->
      
      lotes = [
        processoAdministrativo: [id: ipProcessoCriado],
        numeroLote: itemLotes.numeroLote,
        precoMaximo: itemLotes.precoMaximo,
        descricao: itemLotes.descricao,
        tipoParticipacao: [valor: itemLotes.tipoParticipacao]
      ]
      
      imprimir lotes
      
      url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${ipa.parametroExercicio.exercicio}/processos-administrativo/${ipProcessoCriado}/lotes"
      
      //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
      requisicao = Http.servico(url);
      requisicao.cabecalho('Authorization', 'Bearer ' + token);
      requisicao = requisicao.POST(lotes , Http.JSON);
      
      idLoteNovo = Long.valueOf(requisicao.conteudo())
      
      mapaLotes[itemLotes.numeroLote] = idLoteNovo
      
      imprimir mapaLotes
      imprimir "ENVIADO OS LOTES" + " " + requisicao.conteudo()
      imprimir "-------------------------"
    }
  }
  
  //ENVIANDO VINCULO DOS ITENS AOS LOTES (SE HOUVER)
  se(temLote > 0){
    
    fonteItens = Dados.compras.v1.processosAdministrativos.lotes.itens;
    filtroItens = "id.processoAdministrativoLote.processoAdministrativo.id = $p_processo"
    dadosItens = fonteItens.busca(criterio: filtroItens,campos: "id(processoAdministrativoLote(numeroLote), processoAdministrativoItem(id, numero))")
    
    percorrer (dadosItens) { itemItens ->
      
      numeroLoteAntigo = itemItens.id.processoAdministrativoLote.numeroLote
      numeroItemAntigo = itemItens.id.processoAdministrativoItem.numero
      
      idNovoLote = mapaLotes[numeroLoteAntigo]
      idNovoItem = mapaItens[numeroItemAntigo]
      
      vinculo = [
        processoAdministrativo: [id: ipProcessoCriado],
        lote: [id: idNovoLote],
        itemGerado: [id: idNovoItem]
      ]
      
      imprimir vinculo
      
      url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${ipa.parametroExercicio.exercicio}/processos-administrativo/${ipProcessoCriado}/lotes/${idNovoLote}/itens"
      
      //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
      requisicao = Http.servico(url);
      requisicao.cabecalho('Authorization', 'Bearer ' + token);
      requisicao = requisicao.POST(vinculo , Http.JSON);
      idSessao = requisicao.conteudo()
      imprimir "ENVIADO OS VINCULOS DOS ITENS AOS LOTES" + " " + requisicao.conteudo()
      imprimir "-------------------------"
    }
  }
  
  //ENVIANDO SESSÃO DE JULGAMENTO
  imprimir "ENVIANDO SESSÃO DE JULGAMENTO"
  
  fonteSessoesJulgamento = Dados.compras.v1.processosAdministrativos.sessoesJulgamento;
  filtroSessoesJulgamento = "entidade.id = $p_entidade and processoAdministrativo.id = $p_processo"
  dm = fonteSessoesJulgamento.busca(criterio: filtroSessoesJulgamento,campos: "id, tipoSessaoJulgamento(id), dataHoraAbertura, numeroSessao", primeiro: true)
  
  fonteMembros = Dados.compras.v1.processosAdministrativos.sessoesJulgamento.membros;
  filtroMembros = "sessaoJulgamento.id = $dm.id"
  dmm = fonteMembros.busca(
    criterio: filtroMembros,
    campos: "sessaoJulgamento(processoAdministrativo(id), tipoSessaoJulgamento(id), dataHoraAbertura, numeroSessao), membroComissao(id)", 
    primeiro:true
  )
  
  sessao = [
    numeroSessao: dm.numeroSessao,
    processoAdministrativo: [id: ipProcessoCriado],
    tipoSessaoJulgamento: [id: dm.tipoSessaoJulgamento.id],
  ]
  
  se(dm.tipoSessaoJulgamento.id == 25 || dm.tipoSessaoJulgamento.id == 520){
    sessao << [
      sessaoJulgamentoAndamento: [
        situacao: [valor: "SEM_SESSAO"],
        dataHoraAndamento: dm.dataHoraAbertura.formatar("yyyy-MM-dd HH:mm:ss")
      ]
    ]
  } senao{
    sessao << [
      sessaoJulgamentoAndamento: [
        situacao: [valor: "ABERTA"],
        dataHoraAndamento: dm.dataHoraAbertura.formatar("yyyy-MM-dd HH:mm:ss")
      ]
    ]
  }
  
  se(dmm.membroComissao.id != 0){
    sessao << [
      sessaoJulgamentoMembro: [id: dmm.membroComissao.id],
    ]
  }
  imprimir sessao
  
  url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${ipa.parametroExercicio.exercicio}/processos-administrativo/${ipProcessoCriado}/sessao-julgamento"
  
  //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', 'Bearer ' + token);
  requisicao = requisicao.POST(sessao , Http.JSON);
  idSessao = requisicao.conteudo()
  imprimir "ENVIADO A SESSÃO DE JULGAMENTO" + " " + requisicao.conteudo()
  imprimir "-------------------------"
  
  //ENVIO DOS PARTICIPANTES
  imprimir "ENVIANDO OS PARTICIPANTES"
  fonteParticipantes = Dados.compras.v1.processosAdministrativos.participantes;
  filtroParticipantes = "entidade.id = $p_entidade and processoAdministrativo.id = $p_processo"
  dadosParticipantes = fonteParticipantes.busca(
    criterio: filtroParticipantes,
    campos: "fornecedor(id), tipoParticipacaoType, dhCredenciamento, representanteLegal, declaracaoMPE, situacaoDocumentacaoType, renunciouRecurso"
  )
  
  percorrer (dadosParticipantes) { ip ->
    
    participantes = [
      processoAdministrativo: [id: ipProcessoCriado],
      fornecedor: [id: ip.fornecedor.id], 
      tipoParticipacao: [valor: "INDIVIDUAL"],
      dhCredenciamento: ip.dhCredenciamento.formatar("yyyy-MM-dd HH:mm:ss"),
      representanteLegal: ip.representanteLegal,
      declaracaoMPE: ip.declaracaoMPE,
      situacaoDocumentacao: [valor: "NAO_ANALISADO"],
      renunciouRecurso: ip.renunciouRecurso
    ]
    imprimir participantes
    
    url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${ipa.parametroExercicio.exercicio}/processos-administrativo/${ipProcessoCriado}/participante-licitacao"
    
    //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    requisicao = Http.servico(url);
    requisicao.cabecalho('Authorization', 'Bearer ' + token);
    requisicao = requisicao.POST(participantes , Http.JSON);
    idParticipante = requisicao.conteudo()
    
    idNovoParticipante = Long.valueOf(requisicao.conteudo())
    
    mapaParticipantes[ip.fornecedor.id] = idNovoParticipante
    
    imprimir "ENVIADO OS PARTICIPANTES" + " " + requisicao.conteudo()
    imprimir "-------------------------"
  }
  
  /*//ENVIO DA ATUALIZAÇÃO DA CONFIGURAÇÃO DOS ITENS
  imprimir "ENVIO DA ATUALIZAÇÃO DA CONFIGURAÇÃO DOS ITENS"
  
  fonteItensConfig = Dados.compras.v1.processosAdministrativos.itens;
  filtroItensConfig = "entidade.id = 350 and configuracao.processoAdministrativo.id = $ipProcessoCriado"
  dadosItensConfig = fonteItensConfig.busca(
    criterio: filtroItensConfig,
    campos: "configuracao(processoAdministrativo(parametroExercicio(exercicio)), quantidade), numero, quantidade",
    ordenacao: "numero asc"
  )
  
  percorrer (dadosItensConfig) { ii ->
    
    itensConfig = [
      item: [id: ii.id],
      entidadeParticipante: [id: idEntParticipante],
      quantidadeDistribuida: ii.quantidade
    ]
    imprimir itensConfig
    
    url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${ii.configuracao.processoAdministrativo.parametroExercicio.exercicio}/processos-administrativo/${ipProcessoCriado}/itens/${ii.id}/entidades/350"
    imprimir url
    //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    requisicao = Http.servico(url);
    requisicao.cabecalho('Authorization', 'Bearer ' + token);
    requisicao = requisicao.PUT(itensConfig , Http.JSON);
    
    imprimir "ENVIADO A ATUALIZAÇÃO DA CONFIGURAÇÃO DOS ITENS" + " " + requisicao.conteudo()
    imprimir "-------------------------"
  }*/
  
  //ENVIO DAS PROPOSTAS
  imprimir "ENVIANDO AS PROPOSTAS"
  
  fonteItens = Dados.compras.v1.processosAdministrativos.participantes.classificacoes.itens;
  filtroItens = "entidade.id = $p_entidade and processoAdministrativo.id = $p_processo"
  dadosItens = fonteItens.busca(criterio: filtroItens,campos: "participante(id, fornecedor(id)), situacao, percentualProposto, classificacao, itemPropostaParticipante(item(id, numero), marca, quantidade, valorUnitarioPercentual)")
  
  percorrer (dadosItens) { iip ->
    
    idParticipanteNovo = mapaParticipantes[iip.participante.fornecedor.id]
    idItemNovo = mapaItens[iip.itemPropostaParticipante.item.numero]
    
    proposta = [
      processoAdministrativo: [id: ipProcessoCriado],
      participante: [id: idParticipanteNovo],
      item: [id: idItemNovo],
      quantidade: iip.itemPropostaParticipante.quantidade,
      valorUnitarioPercentual: iip.itemPropostaParticipante.valorUnitarioPercentual,
      situacao: [valor: iip.situacao],
      colocacao: iip.classificacao
    ]
    
    se(iip.itemPropostaParticipante.marca != ""){
      proposta << [
        marca: iip.itemPropostaParticipante.marca
      ]
    }
    imprimir proposta
    
    url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${ipa.parametroExercicio.exercicio}/processos-administrativo/${ipProcessoCriado}/proposta-participante"
    
    //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    requisicao = Http.servico(url);
    requisicao.cabecalho('Authorization', 'Bearer ' + token);
    requisicao = requisicao.POST(proposta , Http.JSON);
    imprimir "ENVIADO AS PROPOSTAS" + " " + requisicao.conteudo();
    imprimir "-------------------------";
  }
  
  //ENVIO DAS PROPOSTAS
  imprimir "ENVIANDO OS ATOS FINAIS"
  
  fonteAtosFinais = Dados.compras.v1.processosAdministrativos.atosFinais;
  filtroAtosFinais = "entidade.id = $p_entidade and processoAdministrativo.id = $p_processo"
  dadosAtosFinais = fonteAtosFinais.busca(criterio: filtroAtosFinais,campos: "responsavel(pessoa(id)), tipoRevogacaoAnulacao(id), tipoAto, dhAto, observacao", ordenacao: "dhAto asc")
  
  percorrer (dadosAtosFinais) { iaf ->
    
    atos = [
      processoAdm: [id: ipProcessoCriado],
      responsavel: [id: iaf.responsavel.pessoa.id],
      tipo: [valor: iaf.tipoAto],
      data: iaf.dhAto.formatar("yyyy-MM-dd HH:mm:ss"),
      observacao: iaf.observacao
    ]
    
    se(iaf.tipoRevogacaoAnulacao.id != 0){
      atos << [
        tipoRevogacaoAnulacao: [id: iaf.tipoRevogacaoAnulacao.id]
      ]
    }
    imprimir atos
    
    url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${ipa.parametroExercicio.exercicio}/processos-administrativo/${ipProcessoCriado}/atos-finais"
    
    //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    requisicao = Http.servico(url);
    requisicao.cabecalho('Authorization', 'Bearer ' + token);
    requisicao = requisicao.POST(atos , Http.JSON);
    imprimir "ENVIADO OS ATOS FINAIS" + " " + requisicao.conteudo();
    imprimir "-------------------------";
  }
}

// ================================================================
// ||                 ATA DE REGISTRO DE PREÇO                   ||
// ================================================================

se(p_ata){
  //ENVIO DA ATA
  imprimir "-------------------------"
  imprimir "ENVIANDO A ATA"
  fonteAtasregistropreco = Dados.compras.v1.atasregistropreco;
  filtroAtasregistropreco = "entidade.id = $p_entidade and id = $p_ata"
  iarp = fonteAtasregistropreco.busca(
    criterio: filtroAtasregistropreco,
    campos: "fornecedor(id), numeroAta, parametroExercicio(exercicio), processoAdministrativo(numeroProtocolo, anoProtocolo), origem, situacao, dataAta, dataAssinatura, dataVencimento, dataInicioVigencia, objeto",
    primeiro:true
  )
  
  imprimir "iarp" + iarp
  
  fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
  filtroProcessosAdministrativos = "entidade.id = 350 and numeroProcesso = $iarp.processoAdministrativo.numeroProtocolo and parametroExercicio.exercicio = $iarp.processoAdministrativo.anoProtocolo"
  processoNovo = fonteProcessosAdministrativos.busca(
    criterio: filtroProcessosAdministrativos,
    campos: "id, parametroExercicio(id)", 
    primeiro:true
  )
  
  ata = [
    processoAdministrativo: [id: processoNovo.id],
    parametrosExerc: [id: processoNovo.parametroExercicio.id],
    fornecedor: [id: iarp.fornecedor.id],
    numero: iarp.numeroAta,
    ano: iarp.parametroExercicio.exercicio,
    origem: [valor: iarp.origem],
    situacao: [valor: iarp.situacao],
    dataAta: iarp.dataAta.formatar("yyyy-MM-dd"),
    dataAssinatura: iarp.dataAssinatura.formatar("yyyy-MM-dd"),
    dataVencimento: iarp.dataVencimento.formatar("yyyy-MM-dd"),
    dataInicioVigencia: iarp.dataInicioVigencia.formatar("yyyy-MM-dd"),
    objeto: iarp.objeto,
    observacao: "Ata movida da Saúde ou Assistência Social para a Prefeitura para sanar o problema do CNPJ, realizado por script para enviar o aditivo."
  ]
  imprimir ata
  
  url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${iarp.parametroExercicio.exercicio}/processos-administrativo/${processoNovo}/atas"
  
  //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', 'Bearer ' + token);
  requisicao = requisicao.POST(ata , Http.JSON);
  idAta = requisicao.conteudo()
  imprimir "ENVIADO A ATA" + " " + requisicao.conteudo()
  imprimir "-------------------------"
  
  //ENVIO DOS ITENS
  imprimir "-------------------------"
  imprimir "ENVIANDO OS ITENS"
  fonteItens = Dados.compras.v1.processosAdministrativos.itens;
  filtroItens = "entidade.id = 350 and configuracao.processoAdministrativo.id = $processoNovo.id"
  dadosItens = fonteItens.busca(
    criterio: filtroItens,
    campos: "configuracao(valorUnitario), id, quantidade, total, material(id), materialEspecificacao(id)",
    ordenacao: "numero asc"
  )
  
  percorrer (dadosItens) { ii ->
    
    itensAta = [
      ataRegistroPreco: [id: idAta],
      processoAdministrativoItemGerado: [id: ii.id],
      material: [id: ii.material.id],
      materialEspecificacao: [id: ii.materialEspecificacao.id],
      quantidade: ii.quantidade,
      valorUnitario: ii.configuracao.valorUnitario,
      valorTotal: ii.total,
      situacao: [valor: "ATIVO"]
    ]
    imprimir itensAta
    
    url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${iarp.parametroExercicio.exercicio}/processos-administrativo/${processoNovo}/atas/${idAta}/itens"
    
    //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    requisicao = Http.servico(url);
    requisicao.cabecalho('Authorization', 'Bearer ' + token);
    requisicao = requisicao.POST(itensAta , Http.JSON);
    imprimir "ENVIADO OS ITENS" + " " + requisicao.conteudo()
    imprimir "-------------------------"
  }
  
  //ENVIO DOS TEXTOS
  imprimir "-------------------------"
  imprimir "ENVIANDO DOS TEXTOS"
  fonteItens = Dados.compras.v1.processosAdministrativos.itens;
  filtroItens = "entidade.id = 350 and configuracao.processoAdministrativo.id = $processoNovo.id"
  dadosItens = fonteItens.busca(
    criterio: filtroItens,
    campos: "configuracao(valorUnitario), id, quantidade, total, material(id), materialEspecificacao(id)",
    ordenacao: "numero asc"
  )
  
  percorrer (dadosItens) { ii ->
    
    textos = [
      ataRegistroPreco: [id: idAta],
      processoAdministrativoItemGerado: [id: ii.id],
      material: [id: ii.material.id],
      materialEspecificacao: [id: ii.materialEspecificacao.id],
      quantidade: ii.quantidade,
      valorUnitario: ii.configuracao.valorUnitario,
      valorTotal: ii.total,
      situacao: [valor: "ATIVO"]
    ]
    imprimir textos
    
    url = "https://services.compras.betha.cloud/compras-services/api/exercicios/${iarp.parametroExercicio.exercicio}/processos-administrativo/${processoNovo}/atas/${idAta}/itens"
    
    //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    requisicao = Http.servico(url);
    requisicao.cabecalho('Authorization', 'Bearer ' + token);
    requisicao = requisicao.POST(textos , Http.JSON);
    imprimir "ENVIADO DOS TEXTOS" + " " + requisicao.conteudo()
    imprimir "-------------------------"
  }
}

// ================================================================
// ||                         CONTRATO                           ||
// ================================================================
//ENVIO DE CONTRATO
se(p_contrato){
  imprimir "ENVIANDO CONTRATO"
  fonteContratacoes = Dados.contratos.v1.contratacoes;
  filtroContratacoes = "entidade.id = $p_entidade and id = $p_contrato"
  c = fonteContratacoes.busca(
    criterio: filtroContratacoes,
    campos: "id, sequencial, numeroTermo, ano, numeroProcesso, anoProcesso, objetoContratacao, dataAssinatura, dataInicioVigencia, dataFimVigencia, valorOriginal, categoriaProcesso, numeroParcela, valorParcela, anoContratacaoPncp, numeroSequencialContratacaoPncp, entidade(id), ataRegistroPreco(id), processoAdministrativo(id), tipoInstrumento(id), origem, tipoObjeto(id), fornecedor(id)",
    primeiro:true
  )
  
  fonteProcessosAdministrativos = Dados.compras.v1.processosAdministrativos;
  filtroProcessosAdministrativos = "entidade.id = $p_entidade and numeroProcesso = $c.numeroProcesso and parametroExercicio.exercicio = $c.anoProcesso"
  processoAntigo = fonteProcessosAdministrativos.busca(
    criterio: filtroProcessosAdministrativos,
    campos: "id, numeroProtocolo, anoProtocolo", 
    primeiro:true
  )
  
  idProcesso = processoAntigo.id
  
  contrato = [
    entidade: [id:350],
    processoAdministrativo:[
      entidade:[id:350],
      numero:processoAntigo.numeroProtocolo,
      ano:processoAntigo.anoProtocolo
    ],
    tipoInstrumento:[id:c.tipoInstrumento.id],
    tipoObjeto:[id:c.tipoObjeto.id],
    numeroTermo:c.numeroTermo,
    ano:c.ano,
    objetoContratacao:c.objetoContratacao,
    fornecedor:[id:c.fornecedor.id],
    dataAssinatura:c.dataAssinatura.formatar("yyyy-MM-dd"),
    dataInicioVigencia:c.dataInicioVigencia.formatar("yyyy-MM-dd"),
    dataFimVigencia:c.dataFimVigencia.formatar("yyyy-MM-dd"),
    valorOriginal:c.valorOriginal,
    origem:[
      valor:"PROCESSO_ADMINISTRATIVO"
    ],
    observacao: "Contrato movido da Saúde ou Assistência Social para a Prefeitura para sanar o problema do CNPJ, realizado por script para enviar o aditivo.",
    //ataRegistroPrecoContrato: [id: 738329]
    /*categoriaProcesso: c.categoriaProcesso?:"",
numeroParcela: c.numeroParcela?:null,
valorParcela: c.valorParcela?:null,
numeroSequencialContratacaoPncp: c.numeroSequencialContratacaoPncp?:null,
anoContratacaoPncp: c.anoContratacaoPncp?:null*/
  ]
  imprimir contrato
  
  url = "https://services.contratos.betha.cloud/contratacao-services/api/exercicios/${c.ano}/contratacoes"
  
  //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  requisicao = Http.servico(url);
  requisicao.cabecalho('Authorization', 'Bearer ' + token);
  requisicao = requisicao.POST(contrato , Http.JSON);
  idContrato = requisicao.conteudo()
  imprimir "ENVIADO O CONTRATO" + " " + requisicao.conteudo()
  imprimir "-------------------------"
  
  /*//ENVIO DOS ITENS
  imprimir "ENVIANDO ITENS DO CONTRATO"
  fonteItens = Dados.contratos.v1.contratacoes.itens;
  filtroItens = "contratacao.entidade.id = $p_entidade and contratacao.id = $p_contrato"
  dadosItens = fonteItens.busca(
    criterio: filtroItens,
    campos: "material(id), especificacao(id), marca(id, descricao), quantidade, valorUnitarioPercentual",
    ordenacao: "numero asc"
  )
  
  percorrer (dadosItens) { ii ->
    
    fonteItens = Dados.compras.v1.processosAdministrativos.participantes.classificacoes.itens;
    filtroItens = "processoAdministrativo.id = $idProcesso"
    dadosItens = fonteItens.busca(criterio: filtroItens,campos: "id, itemPropostaParticipante(id, participante(id)), itemPropostaParticipante.item.id, itemPropostaParticipante.participanteClassificacao.id, itemPropostaParticipante.participanteClassificacao.itemPropostaParticipante.id, itemPropostaParticipante.participanteClassificacao.id, itemPropostaParticipante.item.id", ordenacao: "itemPropostaParticipante.item.numero asc")
    
    percorrer (dadosItens) { itemItens ->
      
      imprimir itemItens.id
      imprimir itemItens.itemPropostaParticipante.id
      imprimir itemItens.itemPropostaParticipante.item.id
      imprimir itemItens.itemPropostaParticipante.participanteClassificacao.id
      imprimir itemItens.itemPropostaParticipante.participante.id
      imprimir itemItens.itemPropostaParticipante.participanteClassificacao.itemPropostaParticipante.id
      imprimir itemItens.itemPropostaParticipante.participanteClassificacao.id
      imprimir itemItens.itemPropostaParticipante.item.id
      
      itens = [
        contratacao: [id: idContrato],
        material: [id: ii.material.id],
        especificacao: [id: ii.especificacao.id],
        //marca: [id: ii.marca.id?:null],
        //nomeMarca: ii.marca?.descricao?:"",
        itemPropostaParticipante: [id: itemItens.itemPropostaParticipante.participanteClassificacao.itemPropostaParticipante.id],
        quantidade: ii.quantidade,
        valorUnitarioPercentual: ii.valorUnitarioPercentual
      ]
      imprimir itens
      
      url = "https://services.contratos.betha.cloud/contratacao-services/api/exercicios/${c.ano}/contratacoes/${idContrato}/itens"
      
      //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
      requisicao = Http.servico(url);
      requisicao.cabecalho('Authorization', 'Bearer ' + token);
      requisicao = requisicao.POST(itens , Http.JSON);
      imprimir "ENVIADO OS ITENS" + " " + requisicao.conteudo()
      imprimir "-------------------------"
    }
  }*/
  
  //ENVIO DOS ADITIVOS
  imprimir "ENVIANDO OS ADITIVOS"
  fonteAditivos = Dados.contratos.v1.contratacoes.aditivos;
  filtroAditivos = "entidade.id = $p_entidade and contratacao.id = $p_contrato"
  dadosAditivos = fonteAditivos.busca(criterio: filtroAditivos,campos: "tipoAditivo(id), objeto, dataAssinatura, dataAditivo, dataFinalNova, valorAditivo, fornecedor(id), numeroParcela, valorParcela, sequencial, continua, reforma")
  
  percorrer (dadosAditivos) { ia ->
    
    aditivos = [
      contratacao: [id: idContrato],
      tipoAditivo: [id: ia.tipoAditivo.id],
      objeto: ia.objeto,
      dataAditivo: ia.dataAditivo.formatar("yyyy-MM-dd"),
      dataAssinatura: ia.dataAssinatura.formatar("yyyy-MM-dd"),
      //dataFinalNova: ia.dataFinalNova != Datas.data(1800,1,1) ? ia.dataFinalNova.formatar("yyyy-MM-dd") : null,
      continua: false
      //reforma: false,
      //fornecedor: ia.fornecedor?.id?:null,
      //numeroParcela: ia.numeroParcela?:0,
      //valorParcela: ia.valorParcela?:0
    ]
    
    se(ia.tipoAditivo.id == 7 || ia.tipoAditivo.id == 8 || ia.tipoAditivo.id == 13){
      aditivos << [
        dataFinalNova: ia.dataFinalNova.formatar("yyyy-MM-dd")
      ]
    }senao{
      aditivos << [
        valorAditivo: ia.valorAditivo
      ]
    }
    imprimir aditivos
    
    url = "https://services.contratos.betha.cloud/contratacao-services/api/exercicios/${c.ano}/contratacoes/${idContrato}/contratacoes-aditivos"
    
    //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    requisicao = Http.servico(url);
    requisicao.cabecalho('Authorization', 'Bearer ' + token);
    requisicao = requisicao.POST(aditivos , Http.JSON);
    imprimir "ENVIADO OS ADITIVOS" + " " + requisicao.conteudo()
    imprimir "-------------------------"
  }
  
  //ENVIO DAS SOLICITAÇÕES (SE HOUVER)
  imprimir "ENVIANDO AS SOLICITAÇÕES"
  fonteSolicitacoesFornecimento = Dados.contratos.v1.solicitacoesFornecimento;
  filtroSolicitacoesFornecimento = "entidade.id = $p_entidade and contratacao.id = $p_contrato"
  dadosSolicitacoesFornecimento = fonteSolicitacoesFornecimento.busca(
    criterio: filtroSolicitacoesFornecimento,
    campos: "organograma(id), prazoEntrega(id), localEntrega(id), numero, nomeSolicitante, dataSolicitacao, observacao, objetoContratacao, ano, referenciaAditivo, tipoObjeto(id), fornecedor(id), formaPagamento(id)"
  )
  
  percorrer (dadosSolicitacoesFornecimento) { isf ->
    
    solicitacao = [
      contratacao: [id: idContrato],
      organograma: [id: isf.organograma.id],
      prazoEntrega: [id: isf.prazoEntrega.id],
      localEntrega: [id: isf.localEntrega.id],
      numero: isf.numero,
      nomeSolicitante: isf.nomeSolicitante,
      data: isf.dataSolicitacao.formatar("yyyy-MM-dd"),
      observacao: isf.observacao?:"",
      fornecedor: [id: isf.fornecedor.id],
      objetoContratacao: isf.objetoContratacao?:"",
      ano: isf.ano?:0,
      tipoObjeto: [id: isf.tipoObjeto.id],
      referenciaAditivo: isf.referenciaAditivo
    ]
    
    se(isf.formaPagamento.id != 0){
      solicitacao << [
        formaPagamento: [id: isf.formaPagamento.id]
      ]
    }
    imprimir solicitacao
    
    url = "https://services.contratos.betha.cloud/contratacao-services/api/exercicios/${c.ano}/contratacoes/${idContrato}/solicitacoes"
    
    //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    requisicao = Http.servico(url);
    requisicao.cabecalho('Authorization', 'Bearer ' + token);
    requisicao = requisicao.POST(solicitacao , Http.JSON);
    imprimir "ENVIADO AS SOLICITAÇÕES" + " " + requisicao.conteudo()
    imprimir "-------------------------"
  }
  
  //ENVIO DOS TEXTOS
  imprimir "ENVIANDO OS TEXTOS"
  fonteTextos = Dados.contratos.v1.contratacao.textos;
  filtroTextos = "entidade.id = $p_entidade and contratacao.id = $p_contrato"
  dadosTextos = fonteTextos.busca(criterio: filtroTextos,campos: "referencia, titulo, aditivo(id), apostilamento(id), conteudo")
  
  percorrer (dadosTextos) { ite ->

    textos = [
      contratacao: [id: idContrato],
      referencia: ite.referencia,
      titulo: ite.titulo,
      conteudo: ite.conteudo
    ]
    
    se(ite.aditivo.id != null && ite.aditivo.id != 0){
      textos << [
        aditivo: [id: ite.aditivo.id]
      ]
    }
    se(ite.apostilamento.id != null && ite.apostilamento.id != 0){
      textos << [
        apostilamento: [id: ite.apostilamento.id]
      ]
    }
    imprimir textos
    
    url = "https://services.contratos.betha.cloud/contratacao-services/api/exercicios/${c.ano}/contratacoes/${idContrato}/textos"
    
    //requisicao = Http.servico(url).chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    requisicao = Http.servico(url);
    requisicao.cabecalho('Authorization', 'Bearer ' + token);
    requisicao = requisicao.POST(textos , Http.JSON);
    imprimir "ENVIADO OS TEXTOS" + " " + requisicao.conteudo()
    imprimir "-------------------------"
  }
}