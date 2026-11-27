esquema = [
  codigoMaterial: Esquema.numero,
  material: Esquema.caracter,
  codigoEspecificacao: Esquema.numero,
  especificacao: Esquema.caracter,
  saldoInicial: Esquema.numero,
  entrada: Esquema.numero,
  saida: Esquema.numero,
  saldoAtual: Esquema.numero
]

//FONTES
fonte = Dados.dinamico.v2.novo(esquema)
fonteContratacoes = Dados.contratos.v1.contratacoes;
fonteItens = Dados.contratos.v1.contratacoes.itens;
fonteItensAditivos = Dados.contratos.v1.contratacoes.aditivos.itens;
fonteItensSf = Dados.contratos.v1.solicitacoesFornecimento.itens;
fonteSf = Dados.contratos.v1.solicitacoesFornecimento;
fonteItensRecebimentos = Dados.contratos.v1.solicitacoesFornecimento.recebimentos.itens;
fonteRecebimentos = Dados.contratos.v1.solicitacoesFornecimento.recebimentos;

//PARÂMETROS
p_entidade = parametros.entidade.selecionado
p_dataInicial = parametros.dataInicial.valor
p_dataFinal = parametros.dataFinal.valor
p_material = parametros.material.selecionados.valor
p_listarEspec = parametros.listarEspec.selecionado

p_considerarCalculo = parametros.considerarCalculo.selecionado

filtroContratacoes = "entidade.id = $p_entidade and situacao  != 'CANCELADO'"
filtroSf = "entidade.id = $p_entidade"

if(p_dataFinal){
  filtroContratacoes += " and dataFimVigencia <= ${p_dataFinal.format("yyyy-MM-dd")}"
  filtroSf += " and dataSolicitacao <= ${p_dataFinal.format("yyyy-MM-dd")}"
}

imprimir "filtroContratacoes $filtroContratacoes"
mapaItens = [:]
listIdsSfs = []
listIdsSfsRecebimentos = []

idsContratacoes = fonteContratacoes.busca(criterio: filtroContratacoes).collect{it.id}

idsContratacoes.collate(200).each{ idsCont ->
  
  filtroItens = "contratacao.id in (${idsCont.join(', ')})"
  filtroItensAditivos = "aditivo.contratacao.id in (${idsCont.join(', ')}) and aditivo.dataAditivo <= ${p_dataFinal.format("yyyy-MM-dd")}"
  
  if(p_material){
    filtroItens += " and material.id in (${p_material.join(', ')})"
    filtroItensAditivos += " and material.id in (${p_material.join(', ')})"
  }
  
  dadosItens = fonteItens.busca(criterio: filtroItens,campos: "material(id, descricao, codigoMaterial), especificacao(descricao, codigoEspecificacao), contratacao(dataInicioVigencia, dataFimVigencia), quantidade").each{ itemItens ->
    imprimir 'ENTROU ITENS CONTRATACAO'
    
    idMaterial = itemItens.material.id
    codigoMaterial = itemItens.material.codigoMaterial
    material = itemItens.material.descricao
    idEspecMaterial = itemItens.especificacao.id
    codigoEspecificacao = itemItens.especificacao.codigoEspecificacao
    especificacao = itemItens.especificacao.descricao
    dataInicio = itemItens.contratacao.dataInicioVigencia
    saldoInicial = 0
    qtdEntrada = 0
    
    if(dataInicio < p_dataInicial){
      saldoInicial = itemItens.quantidade
    }else if(!p_dataInicial || dataInicio >= p_dataInicial){
      qtdEntrada = itemItens.quantidade
    }
    
    if(p_listarEspec == 'SIM'){
      chave = [
        idEspecMaterial: idEspecMaterial
      ]
    }else{
      chave = [
        idMaterial: idMaterial
      ]
    }
    
    if(!mapaItens[chave]){
      mapaItens[chave] = [
        codigoMaterial: codigoMaterial,
        material:material,
        codigoEspecificacao: codigoEspecificacao,
        especificacao: especificacao,
        saldoInicial: saldoInicial,
        entrada: qtdEntrada,
        saida: 0,
        saldoAtual: itemItens.quantidade
      ]
    }else{
      mapaItens[chave]['saldoInicial'] += saldoInicial
      mapaItens[chave]['entrada'] += qtdEntrada
      mapaItens[chave]['saldoAtual'] += itemItens.quantidade
    }   
  }
  
  
  imprimir 'mapaItens: ' + mapaItens
  
  dadosItensAditivos = fonteItensAditivos.busca(criterio: filtroItensAditivos, campos: "especificacao(id, codigoEspecificacao, descricao), material(id, codigoMaterial, descricao), quantidade, aditivo(dataAditivo, tipoAditivo(classificacao))").each{ itemItensAditivos ->
    imprimir 'ENTROU ITENS ADITIVOS'
    
    idMaterial = itemItensAditivos.material.id
    codigoMaterial = itemItensAditivos.material.codigoMaterial
    material = itemItensAditivos.material.descricao
    idEspecMaterial = itemItensAditivos.especificacao.id
    codigoEspecificacao = itemItensAditivos.especificacao.codigoEspecificacao
    especificacao = itemItensAditivos.especificacao.descricao
    dataInicio = itemItensAditivos.aditivo.dataAditivo
    saldoInicial = 0
    qtdEntrada = 0
    qtdSaida = 0
    tipoAditivo = itemItensAditivos.aditivo.tipoAditivo.classificacao
    
    antesDataInicial = p_dataInicial && dataInicio < p_dataInicial
    aposOuSemDataInicial = !p_dataInicial || dataInicio >= p_dataInicial
    
    ehAcrescimo  = tipoAditivo in ['ACRESCIMO', 'PRAZO_ACRESCIMO']
    ehSupressao  = tipoAditivo in ['SUPRESSAO', 'PRAZO_SUPRESSAO']
    
    if(antesDataInicial) {
      if(ehAcrescimo) {
        saldoInicial = itemItensAditivos.quantidade
      }else if (ehSupressao) {
        saldoInicial = -itemItensAditivos.quantidade
      }
    }else if(aposOuSemDataInicial) {
      if(ehAcrescimo) {
        qtdEntrada = itemItensAditivos.quantidade
      }else if (ehSupressao) {
        qtdSaida = itemItensAditivos.quantidade
      }
    }
    
    if(p_listarEspec == 'SIM'){
      chave = [
        idEspecMaterial: idEspecMaterial
      ]
    }else{
      chave = [
        idMaterial: idMaterial
      ]
    }
    
    if(!mapaItens[chave]){
      mapaItens[chave] = [
        codigoMaterial: codigoMaterial,
        material:material,
        codigoEspecificacao: codigoEspecificacao,
        especificacao: especificacao,
        saldoInicial: saldoInicial,
        entrada: qtdEntrada,
        saida: qtdSaida,
        saldoAtual: qtdEntrada - qtdSaida
      ]
    }else{
      mapaItens[chave]['saldoInicial'] += saldoInicial
      mapaItens[chave]['entrada'] += qtdEntrada
      mapaItens[chave]['saida'] += qtdSaida
      mapaItens[chave]['saldoAtual'] += (saldoInicial + qtdEntrada - qtdSaida)
    }
  }
  
  imprimir 'mapaItens: ' + mapaItens
  
  filtroSf = "entidade.id = $p_entidade"
  filtroSfRecebimentos = "entidade.id = $p_entidade"
  
  if(p_dataFinal){
    filtroSf += " and dataSolicitacao <= ${p_dataFinal.format("yyyy-MM-dd")}"
    filtroSfRecebimentos += " and solicitacaoFornecimento.dataSolicitacao <= ${p_dataFinal.format("yyyy-MM-dd")}"
  }
  
  filtroSf += " and contratacao.id in (${idsCont.join(', ')})"
  //filtroSfRecebimentos += " and solicitacaoFornecimento.contratacao.id in (${idsCont.join(', ')})"
  
  listIdsSfs += fonteSf.busca(criterio: filtroSf, campos: "id").collect{ it.id }
  
  //listIdsSfsRecebimentos += fonteRecebimentos.busca(criterio: filtroSfRecebimentos, campos: "solicitacaoFornecimento(id)").collect{ it.solicitacaoFornecimento.id }
  
}

imprimir 'listIdsSfs: ' + listIdsSfs


listIdsSfs.collate(200).each{ idsSfs ->
  
  if (!p_considerarCalculo || p_considerarCalculo.toString().equals("SOLICITACAO_FORNECIMENTO")){
    
    filtroItensSf = "solicitacaoFornecimento.id in (${idsSfs.join(', ')})"
    
    if(p_material){
      filtroItensSf += " and material.id in (${p_material.join(', ')})"
    }
    
    imprimir 'filtroItensSf: ' + filtroItensSf
    
    dadosItensSf = fonteItensSf.busca(criterio: filtroItensSf, campos: "material(id), especificacao(id), solicitacaoFornecimento(id, dataSolicitacao), quantidade").each{ itemItensSf ->
      imprimir 'ENTROU ITENS SF'
      
      /*if ((!p_considerarCalculo || p_considerarCalculo.toString().equals("SOLICITACAO_FORNECIMENTO"))
         && (!itemItensSf.solicitacaoFornecimento.id in listIdsSfsRecebimentos)){
        return
      }*/
      
      dataSolicitacao = itemItensSf.solicitacaoFornecimento.dataSolicitacao
      idMaterial = itemItensSf.material.id
      idEspecMaterial = itemItensSf.especificacao.id
      saldoInicial = 0
      qtdSaida = 0
      
      if(dataSolicitacao < p_dataInicial){
        saldoInicial = itemItensSf.quantidade
      }else if(!p_dataInicial || dataSolicitacao >= p_dataInicial){
        qtdSaida = itemItensSf.quantidade
      }
      
      if (p_listarEspec == 'SIM'){
        chave = [
          idEspecMaterial: idEspecMaterial
        ]
      }else{
        chave = [
          idMaterial: idMaterial
        ]
      }
      
      if(mapaItens[chave]){
        mapaItens[chave]['saldoInicial'] -= saldoInicial
        mapaItens[chave]['saida'] += qtdSaida
        mapaItens[chave]['saldoAtual'] -= itemItensSf.quantidade
      }
    }
}else{
    
    filtroItensRecebimentos = "solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.id in (${idsSfs.join(', ')})"
    
    imprimir 'filtroItensRecebimentos: ' + filtroItensRecebimentos
    
    dadosItensRecebimentos = fonteItensRecebimentos.busca(criterio: filtroItensRecebimentos, campos: "quantidade, solicitacaoFornecimentoRecebimento(dataDefinitiva), solicitacaoFornecimentoItem(material(id), especificacao(id))").each{ itemItensRecebimentos ->
      
      if(p_material && !(itemItensRecebimentos.solicitacaoFornecimentoItem.material.id in p_material.collect{it.toLong()})){
      return
    }
      
      imprimir 'ENTROU ITENS RECEBIMENTOS'
      
      dataDefinitiva = itemItensRecebimentos.solicitacaoFornecimentoRecebimento.dataDefinitiva
      idMaterial = itemItensRecebimentos.solicitacaoFornecimentoItem.material.id
      idEspecMaterial = itemItensRecebimentos.solicitacaoFornecimentoItem.especificacao.id
      saldoInicial = 0
      qtdSaida = 0
      
      if(dataDefinitiva < p_dataInicial){
        saldoInicial = itemItensRecebimentos.quantidade
      }else if(!p_dataInicial || dataDefinitiva >= p_dataInicial){
        qtdSaida = itemItensRecebimentos.quantidade
      }
      
      if (p_listarEspec == 'SIM'){
        chave = [
          idEspecMaterial: idEspecMaterial
        ]
      }else{
        chave = [
          idMaterial: idMaterial
        ]
      }
      
      if(mapaItens[chave]){
        mapaItens[chave]['saldoInicial'] -= saldoInicial
        mapaItens[chave]['saida'] += qtdSaida
        mapaItens[chave]['saldoAtual'] -= itemItensRecebimentos.quantidade
      }
    
    }
  }
}

imprimir 'mapaItens: ' + mapaItens


objDados = []

mapaItens.values().sort{o1,o2 -> o1.codigoMaterial <=> o2.codigoMaterial ?: o1.codigoEspecificacao <=> o2.codigoEspecificacao}.each{ it ->
  objDados <<[
    codigoMaterial: it.codigoMaterial,
    material: it.material,
    codigoEspecificacao: it.codigoEspecificacao,
    especificacao: it.especificacao,
    saldoInicial: it.saldoInicial,
    entrada: it.entrada,
    saida: it.saida,
    saldoAtual: it.saldoAtual
  ]
}

objDados.each{ it->
  fonte.inserirLinha(it)
}

retornar fonte