fonteContratacoes = Dados.contratos.v1.contratacoes;
fonteItensContratacoes = Dados.contratos.v1.contratacoes.itens;
fonteItensAditivos = Dados.contratos.v1.contratacoes.aditivos.itens;
fonteAtasregistropreco = Dados.compras.v1.atasregistropreco;
fonteItensProcessos = Dados.compras.v1.processosAdministrativos.itens;
fonteItens = Dados.contratos.v1.contratacoes.itens;

if(!Variavel.CHAVE_INTEGRACAO){
  suspender "A variável de ambiente 'CHAVE_INTEGRACAO' não está configurada! É necessário sua configuração para a geração dos DFDs!"
}

pDataInicialContrato = parametros.pDataInicialContrato.valor.format("yyyy-MM-dd")
pDataFinalContrato = parametros.pDataFinalContrato.valor.format("yyyy-MM-dd")
pDataInicialCompraDireta = parametros.pDataInicialCompraDireta.valor.format("yyyy-MM-dd")
pDataFinalCompraDireta = parametros.pDataFinalCompraDireta.valor.format("yyyy-MM-dd")
pDataInicialVigenciaCompraDireta = parametros.pDataInicialVigenciaCompraDireta.valor.format("yyyy-MM-dd")
pDataFinalVigenciaCompraDireta = parametros.pDataFinalVigenciaCompraDireta.valor.format("yyyy-MM-dd")
pDataInicialAta = parametros.pDataInicialAta.valor.format("yyyy-MM-dd")
pDataFinalAta = parametros.pDataFinalAta.valor.format("yyyy-MM-dd")
pPreencherDataContratacao = parametros.pPreencherDataContratacao.selecionado.valor

exercicioDfd = parametros.exercicioDfd.valor//2025
exercicioSf = parametros.exercicioSf.valor

pEntidade = contextoExecucao.idEntidade

pContrato = parametros.pContrato.selecionados?.valor
pProcesso = parametros.pProcesso.selecionados?.valor

pOrganograma = parametros.pOrganograma.selecionado.valor

pResponsaveis = parametros.pResponsaveis.valor
arquivo = Arquivo.ler(pResponsaveis, 'csv')

montaMapResponsaveis(arquivo)

idsContratosGeral = []
idsContratosSfs = []
idsProcessosAtaComContrato = []
mapItensContratacao = [:]
mapAditivos = [:]
mapItensSf = [:]
mapSfs = [:]

filtroContratacoes = "situacao != 'CANCELADO' and situacao != 'RESCINDIDO' and entidade.id = $pEntidade"
filtroAtas = "situacao != 'CANCELADA' and situacao != 'REVOGADA' and entidade.id = $pEntidade"

//CONTRATACOES = CONSIDERA VIGENTES PELA DATA FINAL DE VIGENCIA, CASO EXISTIR ADITIVO DE PRAZO, CONSIDERADO O NOVO PRAZO DO ADITIVO
//COMPRAS DIRETAS = CONSIDERA APENAS AS DO ANO = exercicio E VALIDA AS DATAS TAMBÉM, CONFORME REGRA DE CONTRATAÇÕES
filtroContratacoes += " and ((tipoInstrumento.exigeTermo is true and ((dataNovaVigenciaFinal is null and dataFimVigencia >= $pDataInicialContrato and dataFimVigencia <= $pDataFinalContrato) or (dataNovaVigenciaFinal is not null and dataNovaVigenciaFinal >= $pDataInicialContrato and dataNovaVigenciaFinal <= $pDataFinalContrato))) or (tipoInstrumento.exigeTermo is false and dataAssinatura >= $pDataInicialCompraDireta and dataAssinatura <= $pDataFinalCompraDireta and ((dataNovaVigenciaFinal is null and dataFimVigencia >= $pDataInicialVigenciaCompraDireta and dataFimVigencia <= $pDataFinalVigenciaCompraDireta) or (dataNovaVigenciaFinal is not null and dataNovaVigenciaFinal >= $pDataInicialVigenciaCompraDireta and dataNovaVigenciaFinal <= $pDataFinalVigenciaCompraDireta))))"

filtroAtas += " and ((dataNovoVencimento is null and dataVencimento >= $pDataInicialAta and dataVencimento <= $pDataFinalAta) or (dataNovoVencimento is not null and dataNovoVencimento >= $pDataInicialAta and dataNovoVencimento <= $pDataFinalAta))"

if(pContrato){
  filtroContratacoes += " and id in (${pContrato.join(', ')})"
}

if(pProcesso){
  filtroContratacoes += " and processoAdministrativo.idProcessoAdministrativo in (${pProcesso.join(', ')})"
  filtroAtas += " and processoAdministrativo.id in (${pProcesso.join(', ')})"
}

//PEGA TODOS OS IDS DE CONTRATAÇÕES QUE ATENDEM OS CRITÉRIOS
dadosContratacoes = fonteContratacoes.busca(criterio: filtroContratacoes,campos: "id, sequencial, ano, dataFimVigencia, dataNovaVigenciaFinal, entidade(id), numeroProcesso").each{ itemContratacoes ->    
  idsContratosGeral << itemContratacoes.id
}

idsProcessosVinculadosAtas = []
mapAtas = [:]
//ATAS VIGENTES SEM CONTRATO GERADO
dadosAtasRp = fonteAtasregistropreco.busca(criterio: filtroAtas, campos: "numeroAta, dataAta, dataVencimento, dataNovoVencimento, processoAdministrativo(id)").each{ itemAtas ->
  
  chave = itemAtas.processoAdministrativo.id
  
  vencimentoAta = itemAtas.dataNovoVencimento.ano != 1800 ? itemAtas.dataNovoVencimento : itemAtas.dataVencimento
  
  mapAtas[chave] = [
    numAta: itemAtas.numeroAta + "/" + itemAtas.dataAta.ano,
    vencimentoAta: vencimentoAta
  ]
  
  idsProcessosVinculadosAtas << itemAtas.processoAdministrativo.id
}

idsProcessosVinculadosAtas.collate(200).each{ idsProce ->
  
  dadosContratacoes = fonteContratacoes.busca(criterio: "processoAdministrativo.idProcessoAdministrativo in (${idsProce.join(', ')})",campos: "id, processoAdministrativo(idProcessoAdministrativo)").each{ itemContratacoes ->
    idsProcessosAtaComContrato << itemContratacoes.processoAdministrativo.idProcessoAdministrativo
  }  
}

//ISOLA OS CONTRATOS QUE NÃO TIVERAM SFS
idsProcessosAtaSemContrato = idsProcessosVinculadosAtas - idsProcessosAtaComContrato

//----------------------------

imprimir 'ATAS SEM CONTRATOS'
//ATAS SEM CONTRATOS
idsProcessosAtaSemContrato.collate(200).each{ idProc ->
  
  filtroItensProc = "configuracao.processoAdministrativo.id in (${idProc.join(', ')})"
  
  dadosItens = fonteItensProcessos.busca(criterio: filtroItensProc, campos: "quantidade, configuracao(entidade(id), processoAdministrativo(id, numeroProcesso, parametroExercicio(exercicio), dataProcesso, objeto), quantidade, valorUnitario), entidade(id), materialEspecificacao(id), material(descricao)").each{ itemItens ->
    
    imprimir 'itemItens: ' + itemItens
    
    chave = [
      idContratacao: itemItens.configuracao.processoAdministrativo.id,
      entidadeGestora: itemItens.entidade.id.toString(),
      organogramaAnalitico: pOrganograma.toString(),//getOrganograma(itemItens.entidade.id).idOrganograma,
      item: itemItens.materialEspecificacao.id.toString()
    ]
    
    dataJustificativa = itemItens.configuracao.processoAdministrativo.dataProcesso.format("dd/MM/yyyy")
    
    justificativaFormatada = "Processo Adm: ${itemItens.configuracao.processoAdministrativo.numeroProcesso}/${itemItens.configuracao.processoAdministrativo.parametroExercicio.exercicio}"
    justificativaFormatada += " | Ata RP: ${mapAtas[itemItens.configuracao.processoAdministrativo.id].numAta}"
    justificativaFormatada += " | Vencimento: ${mapAtas[itemItens.configuracao.processoAdministrativo.id].vencimentoAta.format("dd/MM/yyyy")}"    
    
    if(!mapItensContratacao[chave]){
      mapItensContratacao[chave] = [
        idContratacao: itemItens.configuracao.processoAdministrativo.id,
        entidadeGestora: itemItens.entidade.id,
        organogramaAnalitico: pOrganograma,//getOrganograma(itemItens.entidade.id).idOrganograma,
        justificativa: justificativaFormatada,
        data: itemItens.configuracao.processoAdministrativo.dataProcesso.format("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"),
        dataEstimada: mapAtas[itemItens.configuracao.processoAdministrativo.id].vencimentoAta.format("yyyy/MM/dd"),
        responsavel: getResponsavel(pOrganograma.take(2)),
        itemDescricao: itemItens.material.descricao,
        itemEspecificacaoId: itemItens.materialEspecificacao.id,
        objeto: itemItens.configuracao.processoAdministrativo.objeto,
        
        qtdItemContrato: itemItens.quantidade,
        qtdItemSolicitadoOrg: itemItens.configuracao.quantidade,
        qtdItemSolicitadoTotal: itemItens.quantidade,
        percentualRateio: ((itemItens.configuracao.quantidade) / itemItens.quantidade),
        qtdRateio: (itemItens.configuracao.quantidade * (((itemItens.quantidade) / itemItens.quantidade))),
        valorUnitarioItem: itemItens.configuracao.valorUnitario,
        
      ]
    }else{
      mapItensContratacao[chave]['qtdItemSolicitadoOrg'] += itemItens.quantidade
      mapItensContratacao[chave]['percentualRateio'] = (mapItensContratacao[chave].qtdItemSolicitadoOrg / mapItensContratacao[chave].qtdItemSolicitadoTotal)
      mapItensContratacao[chave]['qtdRateio'] = (mapItensContratacao[chave]['qtdItemContrato'] * mapItensContratacao[chave]['percentualRateio'])
    }
  }
}

//----------------------------

imprimir 'CONTRATOS COM SF'
//CONTRATOS COM SF
fonteItens = Dados.contratos.v1.solicitacoesFornecimento.itens;

idsContratosGeral.collate(200).each{ idCont ->
  
  //MAPEAMENTO DE ADITIVOS
  filtroItens = "aditivo.contratacao.id in (${idCont.join(', ')}) and aditivo.tipoAditivo.classificacao in ('ACRESCIMO', 'PRAZO_ACRESCIMO', 'ATUALIZACAO_MONETARIA', 'REAJUSTE', 'REEQUILIBRIO_FINANCEIRO', 'PRAZO_SUPRESSAO', 'SUPRESSAO')"
  
  dadosItens = fonteItensAditivos.busca(ordenacao: "aditivo.dataAssinatura desc", criterio: filtroItens,campos: "aditivo(tipoAditivo(classificacao)), contratacaoItem(contratacao(id), id), especificacao(id), valorItem, quantidade").each{ itemItens ->
    
    chave = [
      idContratacao: itemItens.contratacaoItem.contratacao.id,
      item: itemItens.especificacao.id,
    ]
    
    tipoAditivo = itemItens.aditivo.tipoAditivo.classificacao
    
    if(!mapAditivos[chave]){
      mapAditivos[chave] = [
        qtd: tipoAditivo in ['PRAZO_SUPRESSAO', 'SUPRESSAO'] ? -itemItens.quantidade : itemItens.quantidade,
        valor: itemItens.valorItem
      ]
    }else{
      mapAditivos[chave]['qtd'] += tipoAditivo in ['PRAZO_SUPRESSAO', 'SUPRESSAO'] ? -itemItens.quantidade : itemItens.quantidade
    }
  }
  
  //MAPEAMENTO DE ITENS
  dadosItens = fonteItensContratacoes.busca(criterio: "contratacao.id in (${idCont.join(', ')})", campos: "contratacao(id), id, especificacao(id)").each{ itemItens ->
    
    chaveAux = itemItens.contratacao.id
    
    if(!mapItensSf[chaveAux]){
      mapItensSf[chaveAux] = [itemItens.especificacao.id]
    }else{
      mapItensSf[chaveAux] << itemItens.especificacao.id
    }
  }
  
  //PASSA CONSIDERAR SFS APENAS DO ANO EXERCICIO
  filtroItens = "solicitacaoFornecimento.contratacao.id in (${idCont.join(', ')}) and solicitacaoFornecimento.parametroExercicio.exercicio = $exercicioSf"
  
  dadosItens = fonteItens.busca(criterio: filtroItens, campos: "material(descricao), especificacao(id), quantidade, valorUnitario, numero, solicitacaoFornecimento(contratacaoItem(id, especificacao(id)), numero, parametroExercicio(exercicio), situacao, entidade(id, nome, cnpj), organograma(id, numero, descricao, entidadeGestora), contratacao(id, objetoContratacao, dataFimVigencia, dataNovaVigenciaFinal, numeroTermo, sequencial, ano, ataRegistroPreco(numeroAta, dataAta)), processoAdministrativo(formaEspecial, numeroProcesso, parametroExercicio(exercicio))), contratacaoItem(id, valorUnitarioPercentual, qtdSolFornec, material(descricao), especificacao(id), quantidade, contratacao(sequencial, numeroTermo, ano)), quantidade, valorTotal, quantidadeTotalAnulada, valorTotalAnulado")
  
  dadosItens.each{ itemItens ->
    
    ehPercentual = false
    formaEspecial = itemItens.solicitacaoFornecimento.processoAdministrativo.formaEspecial
    if(formaEspecial in ['MAIOR_DESCONTO_ITEM', 'MAIOR_DESCONTO_TABELA', 'MENOR_ADICIONAL_TABELA', 'MENOR_TAXA_ADMINISTRATIVA']){
      ehPercentual = true
    }
    
    chave = [
      idContratacao: itemItens.solicitacaoFornecimento.contratacao.id,
      item: itemItens.especificacao.id
    ]
    
    if(!mapSfs[chave]){
      mapSfs[chave] = itemItens.quantidade - itemItens.quantidadeTotalAnulada
    }else{
      mapSfs[chave] += itemItens.quantidade - itemItens.quantidadeTotalAnulada
    } 
  }
  
  //VALIDAÇÃO DE DADOS POR SF
  dadosItens.each{ itemItens ->
    
    //SE SF ESTÁ ANULADA OU PENDENTE, É DESCONSIDERADO
    if(itemItens.solicitacaoFornecimento.situacao == 'ANULADA' || itemItens.solicitacaoFornecimento.situacao == 'PENDENTE'){
      return
    }
    
    //SE FOR TOTALMENTE ANULADO O ITEM, É DESCONSIDERADO
    if(itemItens.quantidade == itemItens.quantidadeTotalAnulada){
      return
    }
    
    ehPercentual = false
    formaEspecial = itemItens.solicitacaoFornecimento.processoAdministrativo.formaEspecial
    if(formaEspecial in ['MAIOR_DESCONTO_ITEM', 'MAIOR_DESCONTO_TABELA', 'MENOR_ADICIONAL_TABELA', 'MENOR_TAXA_ADMINISTRATIVA']){
      ehPercentual = true
    }
    
    chaveAux = itemItens.solicitacaoFornecimento.contratacao.id
    
    if(mapItensSf[chaveAux]){
      mapItensSf[chaveAux].remove(!ehPercentual ? itemItens.contratacaoItem.especificacao.id : itemItens.especificacao.id)
    }
    
    if(mapItensSf[chaveAux].isEmpty()){
      idsContratosSfs << itemItens.solicitacaoFornecimento.contratacao.id
    }
    
    chave = [
      idContratacao: itemItens.solicitacaoFornecimento.contratacao.id,
      entidadeGestora: itemItens.solicitacaoFornecimento.entidade.id.toString(),
      organogramaAnalitico: itemItens.solicitacaoFornecimento.organograma.id.toString(),
      item: itemItens.especificacao.id.toString()
    ]
    
    dataJustificativa = itemItens.solicitacaoFornecimento.contratacao.dataNovaVigenciaFinal.ano != 1800 ? itemItens.solicitacaoFornecimento.contratacao.dataNovaVigenciaFinal.format("dd/MM/yyyy") : itemItens.solicitacaoFornecimento.contratacao.dataFimVigencia.format("dd/MM/yyyy")
   
    justificativaFormatada = ""
    justificativaFormatada += itemItens.solicitacaoFornecimento.contratacao.numeroTermo ? "Contrato: ${itemItens.solicitacaoFornecimento.contratacao.numeroTermo}/${itemItens.solicitacaoFornecimento.contratacao.ano}" : "Sequencial: ${itemItens.solicitacaoFornecimento.contratacao.sequencial}"
    justificativaFormatada += " | Vencimento: ${dataJustificativa}"
    justificativaFormatada += itemItens.solicitacaoFornecimento.processoAdministrativo.numeroProcesso ? " | Processo Adm: ${itemItens.solicitacaoFornecimento.processoAdministrativo.numeroProcesso}/${itemItens.solicitacaoFornecimento.processoAdministrativo.parametroExercicio.exercicio}" : ""
    justificativaFormatada += itemItens.solicitacaoFornecimento.contratacao.ataRegistroPreco.numeroAta ? " | Ata RP: ${itemItens.solicitacaoFornecimento.contratacao.ataRegistroPreco.numeroAta} / ${itemItens.solicitacaoFornecimento.contratacao.ataRegistroPreco.dataAta.ano}" : ""
    
    chaveAditivo = [
      idContratacao: itemItens.solicitacaoFornecimento.contratacao.id,
      item: itemItens.especificacao.id
    ]
    
    chaveSfs = [
      idContratacao: itemItens.solicitacaoFornecimento.contratacao.id,
      item: itemItens.especificacao.id
    ]
    
    if(!mapItensContratacao[chave]){
      mapItensContratacao[chave] = [
        idContratacao: itemItens.solicitacaoFornecimento.contratacao.id,
        entidadeGestora: itemItens.solicitacaoFornecimento.entidade.id,
        organogramaAnalitico: itemItens.solicitacaoFornecimento.organograma.id,
        justificativa: justificativaFormatada,
        data: itemItens.solicitacaoFornecimento.contratacao.numeroTermo ? (itemItens.solicitacaoFornecimento.contratacao.dataNovaVigenciaFinal.ano != 1800 ? itemItens.solicitacaoFornecimento.contratacao.dataNovaVigenciaFinal.format("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'") : itemItens.solicitacaoFornecimento.contratacao.dataFimVigencia.format("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")) : "2026-02-01T12:00:00.000Z",
        dataEstimada: itemItens.solicitacaoFornecimento.contratacao.numeroTermo ? (itemItens.solicitacaoFornecimento.contratacao.dataNovaVigenciaFinal.ano != 1800 ? itemItens.solicitacaoFornecimento.contratacao.dataNovaVigenciaFinal.format("yyyy-MM-dd") : itemItens.solicitacaoFornecimento.contratacao.dataFimVigencia.format("yyyy-MM-dd")) : "${exercicioDfd + 1}-12-31",
        responsavel: getResponsavel(itemItens.solicitacaoFornecimento.organograma.numero.take(2)),
        itemDescricao: !ehPercentual ? itemItens.contratacaoItem.material.descricao : itemItens.material.descricao,
        itemEspecificacaoId: !ehPercentual ? itemItens.contratacaoItem.especificacao.id : itemItens.especificacao.id,
        objeto: itemItens.solicitacaoFornecimento.contratacao.objetoContratacao,
        qtdItemContrato: mapSfs[chaveSfs],
        qtdItemSolicitadoOrg: itemItens.quantidade - itemItens.quantidadeTotalAnulada,
        qtdItemSolicitadoTotal: mapSfs[chaveSfs],
        percentualRateio: ((itemItens.quantidade - itemItens.quantidadeTotalAnulada) / mapSfs[chaveSfs]),
        qtdRateio: (((!ehPercentual || formaEspecial.equals("MAIOR_DESCONTO_ITEM")) ? itemItens.contratacaoItem.quantidade : itemItens.quantidade) * (((itemItens.quantidade - itemItens.quantidadeTotalAnulada) / mapSfs[chaveSfs]))),
        valorUnitarioItem: (mapAditivos[chaveAditivo] && !ehPercentual) ? mapAditivos[chaveAditivo].valor : (!ehPercentual ? itemItens.contratacaoItem.valorUnitarioPercentual : itemItens.valorUnitario),
      ]
    }else{
      mapItensContratacao[chave]['qtdItemSolicitadoOrg'] += itemItens.quantidade - itemItens.quantidadeTotalAnulada
      mapItensContratacao[chave]['percentualRateio'] = (mapItensContratacao[chave].qtdItemSolicitadoOrg / mapItensContratacao[chave].qtdItemSolicitadoTotal)
      mapItensContratacao[chave]['qtdRateio'] = (mapItensContratacao[chave]['qtdItemContrato'] * mapItensContratacao[chave]['percentualRateio'])
    }
  }
}

//ISOLA OS CONTRATOS QUE NÃO TIVERAM SFS
idsContratosIsolados = idsContratosGeral - idsContratosSfs

imprimir 'CONTRATOS SEM SF'
//CONTRATOS SEM SF
idsContratosIsolados.collate(200).each{ idCont ->
  
  fonteItens = Dados.contratos.v1.contratacoes.itens;
  
  filtroItens = "contratacao.id in (${idCont.join(', ')})"
  
  dadosItens = fonteItens.busca(criterio: filtroItens, campos: "numero, contratacao(id, entidade(id), objetoContratacao, numeroTermo, ano, sequencial, processoAdministrativo(numeroProcesso, parametroExercicio(exercicio)), ataRegistroPreco(numeroAta, dataAta), dataFimVigencia, dataNovaVigenciaFinal), id, material(id, descricao), especificacao(id, descricao), quantidade, valorUnitarioPercentual").each{ itemItens ->
    
    chaveAux = itemItens.contratacao.id
    
    if(mapItensSf[chaveAux] && !mapItensSf[chaveAux].contains(itemItens.especificacao.id)){ //SOMENTE VAI MAPEAR ITENS DE CONTRATAÇÃO QUE NÃO TIVERAM SF
      return
    }

    chave = [
      idContratacao: itemItens.contratacao.id,
      entidadeGestora: itemItens.contratacao.entidade.id.toString(),
      organogramaAnalitico: pOrganograma.toString(),//getOrganograma(itemItens.contratacao.entidade.id).idOrganograma,
      item: itemItens.especificacao.id.toString()
    ]
    
    dataJustificativa = itemItens.contratacao.dataNovaVigenciaFinal.ano != 1800 ? itemItens.contratacao.dataNovaVigenciaFinal.format("dd/MM/yyyy") : itemItens.contratacao.dataFimVigencia.format("dd/MM/yyyy")
    
    justificativaFormatada = ""
    justificativaFormatada += itemItens.contratacao.numeroTermo ? "Contrato: ${itemItens.contratacao.numeroTermo}/${itemItens.contratacao.ano}" : "Sequencial: ${itemItens.contratacao.sequencial}"
    justificativaFormatada += " | Vencimento: ${dataJustificativa}"
    justificativaFormatada += itemItens.contratacao.processoAdministrativo.numeroProcesso ? " | Processo Adm: ${itemItens.contratacao.processoAdministrativo.numeroProcesso}/${itemItens.contratacao.processoAdministrativo.parametroExercicio.exercicio}" : ""
    justificativaFormatada += itemItens.contratacao.ataRegistroPreco.numeroAta ? " | Ata RP: ${itemItens.contratacao.ataRegistroPreco.numeroAta} / ${itemItens.contratacao.ataRegistroPreco.dataAta.ano}" : ""

    chaveAditivo = [
      idContratacao: itemItens.contratacao.id,
      item: itemItens.especificacao.id,
    ]
    
    if(!mapItensContratacao[chave]){
      mapItensContratacao[chave] = [
        idContratacao: itemItens.contratacao.id,
        entidadeGestora: itemItens.contratacao.entidade.id,
        organogramaAnalitico: pOrganograma,//getOrganograma(itemItens.contratacao.entidade.id).idOrganograma,
        justificativa: justificativaFormatada,
        data: itemItens.contratacao.numeroTermo ? (itemItens.contratacao.dataNovaVigenciaFinal.ano != 1800 ? itemItens.contratacao.dataNovaVigenciaFinal.format("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'") : itemItens.contratacao.dataFimVigencia.format("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")) : "2026-02-01T12:00:00.000Z",
        responsavel: getResponsavel(pOrganograma.take(2)),
        dataEstimada: itemItens.contratacao.numeroTermo ? (itemItens.contratacao.dataNovaVigenciaFinal.ano != 1800 ? itemItens.contratacao.dataNovaVigenciaFinal.format("yyyy-MM-dd") : itemItens.contratacao.dataFimVigencia.format("yyyy-MM-dd")) : "${exercicioDfd + 1}-12-31",
        itemDescricao: itemItens.material.descricao,
        itemEspecificacaoId: itemItens.especificacao.id,
        objeto: itemItens.contratacao.objetoContratacao,
        
        qtdItemContrato: mapAditivos[chaveAditivo] ? (itemItens.quantidade + mapAditivos[chaveAditivo].qtd) : itemItens.quantidade,
        qtdItemSolicitadoOrg: itemItens.quantidade,
        qtdItemSolicitadoTotal: itemItens.quantidade,
        percentualRateio: ((itemItens.quantidade) / itemItens.quantidade),
        qtdRateio: (itemItens.quantidade * (((itemItens.quantidade) / itemItens.quantidade))),
        valorUnitarioItem: mapAditivos[chaveAditivo] ? mapAditivos[chaveAditivo].valor : itemItens.valorUnitarioPercentual,
        
      ]
    }else{
      mapItensContratacao[chave]['qtdItemSolicitadoOrg'] += itemItens.quantidade
      mapItensContratacao[chave]['percentualRateio'] = (mapItensContratacao[chave].qtdItemSolicitadoOrg / mapItensContratacao[chave].qtdItemSolicitadoTotal)
      mapItensContratacao[chave]['qtdRateio'] = (mapItensContratacao[chave]['qtdItemContrato'] * mapItensContratacao[chave]['percentualRateio'])
    }
  }
}


mapItensContratacao = mapItensContratacao.sort{a, b -> a.key.get('entidadeGestora') <=> b.key.get('entidadeGestora')?:a.key.get('organogramaAnalitico') <=> b.key.get('organogramaAnalitico')?:a.key.get('item') <=> b.key.get('item')}

//ESTRUTURA O MAPA QUE IRÁ GERAR A DFD, AGRUPANDO OS ITENS POR CONTRATAÇÃO, ENTIDADE GESTORA, ORGANOGRAMA, ETC
newMap = mapItensContratacao.values().groupBy { item ->
  [
    idContratacao: item.idContratacao,
    entidadeGestora: item.entidadeGestora,
    organogramaAnalitico: item.organogramaAnalitico,
    justificativa: item.justificativa,
    objeto: item.objeto,
    data: item.data,
    dataEstimada: item.dataEstimada,
    responsavel: item.responsavel,
  ]
}

//ROTINA DE COMUNICAÇÃO COM APIS
newMap.each{ chave, valor ->
  
  jsonEnvio = [
    organograma: [
      id: chave.organogramaAnalitico
    ],
    data: chave.data,
    dataEstimada: chave.dataEstimada,
    responsavel: [
      id: chave.responsavel
    ],
    entidadeGestora: [
      id: chave.entidadeGestora
    ],
    justificativaContratacao: chave.justificativa,
    descricao: chave.objeto.take(400),
    grauPrioridade: [
      valor: "BAIXO",
    ],
    situacao: [
      valor: "EM_EDICAO",
    ],
    exercicio: exercicioDfd
  ]
  
  if(pPreencherDataContratacao == "N"){
    jsonEnvio.remove("dataEstimada")
  }
  
  urlDfd = "https://services.compras.betha.cloud/compras-services/api/exercicios/${exercicioDfd}/documento-formalizacao-demanda"
  
  //Criação do DFD
  servico = Http.servico(urlDfd)
  conteudo = servico.cabecalho('Content-Type', 'application/json')
  .chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
  .POST(JSON.escrever(jsonEnvio), Http.JSON)
  
  if (conteudo.sucesso()) {
    imprimir "DFD incluído com sucesso: " + conteudo.conteudo()
    imprimir '---------------------------------------------------------------------------------------'
    
    idDfd = conteudo.conteudo()
    
    valor.each{ item ->
      
      jsonEnvioItem = [
        documentoFormalizacaoDemanda: [
          id: idDfd
        ],
        materialEspecificacao: [
          id: item.itemEspecificacaoId,
        ],
        quantidade: item.qtdRateio,
        valorUnitario: item.valorUnitarioItem,
        valorOrcamentario: item.valorUnitarioItem,
        exercicio: exercicioDfd
      ]
      
      urlItemDfd = "https://services.compras.betha.cloud/compras-services/api/exercicios/${exercicioDfd}/documento-formalizacao-demanda/${idDfd}/materiais"
      
      //Inclusão dos itens no DFD
      servico = Http.servico(urlItemDfd)
      conteudo = servico.cabecalho('Content-Type', 'application/json')
      .chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
      .POST(JSON.escrever(jsonEnvioItem), Http.JSON)
      
      if (conteudo.sucesso()) {
        imprimir "Item do DFD incluído com sucesso: " + conteudo.conteudo()
      } else {
        imprimir "Erro no cadastro do Item do DFD: ${conteudo.conteudo()}"
      }
    }
    
    
    urlAtualizaValoresDfd = "https://services.compras.betha.cloud/compras-services/api/exercicios/${exercicioDfd}/documento-formalizacao-demanda/${idDfd}/atualizar-valores"
    
    //Atualizar valores do DFD
    servico = Http.servico(urlAtualizaValoresDfd)
    conteudo = servico.cabecalho('Content-Type', 'application/json')
    .chaveIntegracao(Variavel.CHAVE_INTEGRACAO)
    .PUT(0)
    
    if (conteudo.sucesso()) {
      imprimir "Valores do DFD atualizados com sucesso: " + conteudo.conteudo()
    } else {
      imprimir "Erro na atualização dos valores do DFD: ${conteudo.conteudo()}"
    }
    
  } else {
    imprimir "Erro no cadastro do DFD: ${conteudo.conteudo()}"
  }
}


//ORGANOGRAMAS PADRÕES MAPEADOS
/*def getOrganograma(entidade){
organograma = [
841L: [id: 841, nome: "FUNDO MUN. DE SAUDE SAO MIGUEL DO OESTE", organograma: "18.001.00001", idOrganograma: 239515],
843L: [id: 843, nome: "FUNDO MUN. DE ASSIST.SOC.SAO M. DO OESTE", organograma: "15.001.00001", idOrganograma: 239519],
844L: [id: 844, nome: "FUNDO MUN. DESENV. AGRICOL. SAO M. OESTE", organograma: "17.001.00001", idOrganograma: 249030],
842L: [id: 842, nome: "FUNDO MUNICIPAL CRIANÇA/ADOLESCENTE DE SÃO MIGUEL DO OESTE", organograma: "14.001.00001", idOrganograma: 239525],
27L: [id: 27, nome: "PREFEITURA DE SÃO MIGUEL DO OESTE", organograma: "02.001.00001", idOrganograma: 425546],
]

org = organograma[entidade]

return org
}*/

//RESPONSÁVEIS PADRÕES MAPEADOS

def montaMapResponsaveis(arquivo){
  
  try{
    arquivo.contemProximaLinha()
  }catch (Exception e) {
    imprimir "Erro de execução: Encoding inválido. O arquivo deve estar salvo em CSV, com caracter limitador ; e encoding UTF-8!."
    suspender "Arquivo com codificação inválida. Favor verificar se o mesmo está salvo em CSV, com caracter limitador ; e com encoding UTF-8!"
  }
  
  cargos = [:]
  
  percorrer(enquanto: { arquivo.contemProximaLinha() }) {
    linha = arquivo.lerLinha().replaceAll(/['"]/, '')
    
    colunas = linha.split(';')
    
    cargos[colunas[0]] = [
      cpf: colunas[1],
      idSecretario: getIdResponsavel(colunas[1]),
    ]
  }
}

def getIdResponsavel(cpf){
  idSecretario = 0
  
  dadosResponsaveis = Dados.compras.v1.pessoas.responsaveis.busca(criterio: "pessoa.cpfCnpj = '$cpf'", campos: "id").each{ itemResponsaveis ->
    idSecretario = itemResponsaveis.id
  }
  
  return idSecretario
}

def getResponsavel(organograma){
  
  imprimir 'cargos: ' + cargos
  imprimir 'organograma: ' + organograma
  
  if(!cargos[organograma]){
    suspender "Ausência de Responsável cadastrado para o Orgão: ${organograma}"
  }else{
    resp = cargos[organograma].idSecretario
  }
  
  return resp
}



/*def getResponsavel(organograma){

cargos = [
'03': [id: '03', nome: "Secretária de Administração, Finanças e Gestão de Pessoas", secretario: "THAÍS JALINE SIPPERT COSTA", idSecretario: 3148415],
'17': [id: '17', nome: "Secretário de Agricultura", secretario: "ANDRÉ ZAPPANI", idSecretario: 39366458],
'15': [id: '15', nome: "Secretário de Assistência Social", secretario: "PAULO HENRIQUE MARTINS COUTO", idSecretario: 1686029],
'07': [id: '07', nome: "Secretário de Desenvolvimento Econômico", secretario: "IRTON EDGAR LAMB", idSecretario: 39775727],
'05': [id: '05', nome: "Secretário de Educação", secretario: "VAMILSON D'ESPÍNDOLA", idSecretario: 24204406],
'26': [id: '06', nome: "Secretário de Cultura", secretario: "ANDERSON CEZAR PELEGRINI", idSecretario: 39775783],
'25': [id: '25', nome: "Secretário de Esportes", secretario: "ADELAR DE ANDRADE", idSecretario: 45407233],
'11': [id: '11', nome: "Secretário de Obras", secretario: "WUILLIAN LANZA", idSecretario: 39775743],
'12': [id: '12', nome: "Secretário de Esportes", secretario: "ADELAR DE ANDRADE", idSecretario: 45407233],
'10': [id: '10', nome: "Secretário de Planejamento", secretario: "CÁSSIO AUGUSTO DA SILVA", idSecretario: 1686016],
'18': [id: '18', nome: "Secretária de Saúde", secretario: "CAMILA ANDREIA BERNARDI LORENCETT", idSecretario: 20089070],
'08': [id: '08', nome: "Secretário de Urbanismo", secretario: "NILO BEDIN", idSecretario: 29232977],
'02': [id: '02', nome: "Prefeito Municipal", secretario: "EDENILSON ZANARDI", idSecretario: 8070969],
'09': [id: '09', nome: "Encargos Gerais do Município", secretario: "EDENILSON ZANARDI", idSecretario: 8070969],
'23': [id: '23', nome: "Secretário Reconstituição dos Bens Lesados", secretario: "EDENILSON ZANARDI", idSecretario: 8070969],
'14': [id: '14', nome: "Secretário de Assistência Social", secretario: "PAULO HENRIQUE MARTINS COUTO", idSecretario: 1686029],
]

resp = cargos[organograma].idSecretario

return resp
}*/