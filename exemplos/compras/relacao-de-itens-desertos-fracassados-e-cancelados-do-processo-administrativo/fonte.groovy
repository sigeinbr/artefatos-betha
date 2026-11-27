esquema = [
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  
  entidade: Esquema.caracter,
  ano: Esquema.numero,
  processoAdm: Esquema.caracter,
  descricaoItem: Esquema.caracter,
  especificacaoItem: Esquema.caracter,
  statusItem: Esquema.caracter,
  numeroItem: Esquema.numero,
  valorUnitario: Esquema.numero,
  valorTotal: Esquema.numero,
  quantidade: Esquema.numero
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteItens = Dados.compras.v1.processosAdministrativos.itens
fonteLotes = Dados.compras.v1.processosAdministrativos.lotes
fonteEntidades = Dados.compras.v1.entidades

pEntidade = parametros.pEntidade.selecionado.valor
pProcesso = parametros.pProcesso.selecionado.valor
pStatus = parametros.pStatus.selecionados?.valor

fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each { itemEntidades ->
  entidade_cnpj = itemEntidades?.cnpj ?: "";
  entidade_endereco = itemEntidades?.endereco ?: "";
  entidade_numero = itemEntidades?.numero ?: "";
  entidade_bairro = itemEntidades?.bairro ?: "";
  entidade_nomeMunicipio = itemEntidades?.nomeMunicipio ?: "";
  entidade_nomeEstado = itemEntidades?.nomeEstado ?: "";
  entidade_cep = itemEntidades?.cep ?: "";
  entidade_telefone = itemEntidades?.telefone ?: "";
  entidade_email = itemEntidades?.email ?: "";
  entidade_site = itemEntidades?.site ?: "";
}

tipoJulgamento = Dados.compras.v1.processosAdministrativos.busca(criterio: "id = $pProcesso", campos: "formaJulgamento(tipoJulgamento)").collect{ it.formaJulgamento.tipoJulgamento }[0]

filtroItens = "entidade.id = $pEntidade and configuracao.processoAdministrativo.id = $pProcesso"
filtroLotes = "entidade.id = $pEntidade and processoAdministrativo.id = $pProcesso"

if(pStatus && tipoJulgamento != 'GLOBAL'){
  filtroItens = " and status in ('${pStatus.join("', '")}')"
  filtroLotes = " and status in ('${pStatus.join("', '")}')"
}else{
  filtroLotes += " and status in ('DESERTO', 'CANCELADO', 'FRACASSADO')"
  
  if(tipoJulgamento != 'GLOBAL'){
    filtroItens += " and status in ('DESERTO', 'CANCELADO', 'FRACASSADO')"
  }
}

idLotes = fonteLotes.busca(criterio: filtroLotes,campos: "status, descricao, numeroLote, id").collect { it.id }

if(idLotes){
  filtroItens += " or (loteItem.id.processoAdministrativoLote.id in (${idLotes.join(',')}))"
}

mapaValoresItens = [:]

dadosItens = fonteItens.busca(campos: "entidade(id, nome), material(descricao), materialEspecificacao(descricao), configuracao(processoAdministrativo(situacao, numeroProcesso, parametroExercicio(exercicio), id), valorUnitario, valorTotal, quantidade), numero, status, loteItem(id(processoAdministrativoLote(status, numeroLote)))", criterio: filtroItens).each{ itensProcesso ->
  
  //imprimir itensProcesso
  
  if(tipoJulgamento == 'GLOBAL' && !(itensProcesso.configuracao.processoAdministrativo.situacao in ['DESERTA', 'FRACASSADA'])){
    return
  }
  
  chave = itensProcesso.numero.toString()
  
  if(itensProcesso.status in ['DESERTO', 'CANCELADO', 'FRACASSADO']){
    statusItem = itensProcesso.status
  }else if(tipoJulgamento == 'GLOBAL'){
    statusItem = itensProcesso.configuracao.processoAdministrativo.situacao == 'FRACASSADA' ? 'Fracassado (G)' : 'Deserto (G)'
  }else{
    statusItem = itensProcesso.loteItem.id.processoAdministrativoLote.status   
  }
  
  if (!mapaValoresItens[chave]) {
    mapaValoresItens[chave] = [
      entidade: itensProcesso.entidade.nome,
      ano: itensProcesso.configuracao.processoAdministrativo.parametroExercicio.exercicio,
      processoAdm: itensProcesso.configuracao.processoAdministrativo.numeroProcesso + "/" + itensProcesso.configuracao.processoAdministrativo.parametroExercicio.exercicio,
      descricaoItem: itensProcesso.material.descricao,
      especificacaoItem: itensProcesso.materialEspecificacao.descricao,
      statusItem: statusItem,
      numeroItem: itensProcesso.numero,
      valorUnitario: itensProcesso.configuracao.valorUnitario,
      valorTotal: itensProcesso.configuracao.valorTotal,
      quantidade: itensProcesso.configuracao.quantidade,
      entidade_cnpj: entidade_cnpj,
      
      entidade_bairro: entidade_bairro,
      entidade_endereco: entidade_endereco,
      entidade_cep: entidade_cep,
      entidade_numero: entidade_numero,
      entidade_telefone: entidade_telefone,
      entidade_email: entidade_email,
      entidade_site: entidade_site,
      entidade_nomeEstado: entidade_nomeEstado,
      entidade_nomeMunicipio: entidade_nomeMunicipio,
    ]
  }
}

mapaValoresItens = mapaValoresItens.sort { a, b -> a.value.get('statusItem') <=> b.value.get('statusItem') ?: a.value.get('numeroItem') <=> b.value.get('numeroItem') }

mapaValoresItens.each{ chave, valor ->
  fonte.inserirLinha(valor)
}

retornar fonte