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
  
  codigo: Esquema.numero,
  idMaterial: Esquema.numero,
  itemDescricao: Esquema.caracter,
  especificacaoDescricao: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  qtdInicioMes: Esquema.numero,
  qtdEntrada: Esquema.numero,
  qtdSaida: Esquema.numero,
  custoInicial: Esquema.numero,
  custoMedio: Esquema.numero,
  saldoAtual: Esquema.numero,
  totalEntrada: Esquema.numero,
  totalSaida: Esquema.numero,
  valorTotal: Esquema.numero,
  validade: Esquema.caracter,
  almoxarifadoId: Esquema.numero,
  almoxarifadoDescricao: Esquema.caracter,
  inicioMes: Esquema.caracter,
  posicaoEm: Esquema.caracter
  
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteEntidades = Dados.almoxarifado.v1.entidades;
fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;




fonteEntidades.busca(criterio: "id = $contextoExecucao.idEntidade",campos: "endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio").each{ itemEntidades ->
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

pAlmoxarifado = parametros.almoxarifado.selecionados.valor
pDataFinal = parametros.datafinal.valor?: Datas.hoje()
pMaterial = parametros.material.selecionados.valor
pMostrarEspec = parametros.mostrarEspec.selecionado



filtroMovimentoAlmoxarifado = "almoxarifado.id in (${pAlmoxarifado.join(', ')}) and dataHoraMovimento <= '${pDataFinal.format('yyyy-MM-dd')}T23:59:59' "

if(pMaterial){
  filtroMovimentoAlmoxarifado +=" and material.id in (${pMaterial.join(', ')})  "
}
mapaMaterial = [:]
dadosMovimentoAlmoxarifado = fonteMovimentoAlmoxarifado.busca(campos:"valorTotalMovimento, entradaMaterialItem(id), saidaMaterialItem(id), material(codigoMaterial, descricao, unidadeMedida(simbolo),id), materialEspecificacao(id,descricao,codigoEspecificacao), almoxarifado(id,descricao), dataHoraMovimento, saldoFisico, quantidadeMovimento, tipoMovimento, valorUnitarioMovimento",criterio: filtroMovimentoAlmoxarifado,ordenacao: "dataHoraMovimento asc")

for (itemMovimentoAlmoxarifado in dadosMovimentoAlmoxarifado) {
  idMaterial = itemMovimentoAlmoxarifado.material.id
  idEspecificacao = itemMovimentoAlmoxarifado.materialEspecificacao.id
  almoxarifadoId = itemMovimentoAlmoxarifado.almoxarifado.id
  almoxarifadoNome = itemMovimentoAlmoxarifado.almoxarifado.descricao
  codigo = itemMovimentoAlmoxarifado.material.codigoMaterial
  itemDescricao = itemMovimentoAlmoxarifado.material.descricao
  especificaocoCodigo = itemMovimentoAlmoxarifado.materialEspecificacao.codigoEspecificacao
  especificacaoDescricao = itemMovimentoAlmoxarifado.materialEspecificacao.descricao
  unidadeMedida = itemMovimentoAlmoxarifado.material.unidadeMedida.simbolo
  qtdMovimento = itemMovimentoAlmoxarifado.quantidadeMovimento
  valorMovimento = itemMovimentoAlmoxarifado.valorTotalMovimento
  
  tipoMovimento = itemMovimentoAlmoxarifado.tipoMovimento
  
  if (tipoMovimento == 'ENTRADA'){
    idTipoMovimentacao =  itemMovimentoAlmoxarifado.entradaMaterialItem.id
  }else{
    idTipoMovimentacao = itemMovimentoAlmoxarifado.saidaMaterialItem.id 
  }
  imprimir "tipoMovimento: $tipoMovimento - idTipoMovimentacao: $idTipoMovimentacao"

  listaMovimentacao = [
    tipoMovimento: tipoMovimento,
    dataMovimento: itemMovimentoAlmoxarifado.dataHoraMovimento,
    custo: itemMovimentoAlmoxarifado.valorUnitarioMovimento,
    qtdMovimento: qtdMovimento,
    valorMovimento: valorMovimento,
    material: itemDescricao
  ]
  if (pMostrarEspec =='SIM'){
    chave = [
      almoxarifadoId: almoxarifadoId,
      id: idEspecificacao
    ]
  }else{
    chave = [
      almoxarifadoId: almoxarifadoId,
      id: idMaterial
    ] 
  }
  
  if (!mapaMaterial[chave]){ 
    mapaMaterial[chave] = [
      idMaterial: idMaterial,
      idEspecificacao: idEspecificacao,
      almoxarifadoId: almoxarifadoId,
      almoxarifadoNome: almoxarifadoNome,
      codigo: codigo,
      itemDescricao: itemDescricao,
      especificaocoCodigo: especificaocoCodigo,
      especificacaoDescricao: especificacaoDescricao,
      unidadeMedida: unidadeMedida,
      idTipoMovimentacao: idTipoMovimentacao,
      tipoMovimento: tipoMovimento,
      movimentacoes: [listaMovimentacao]
    ]
  }else{
    mapaMaterial[chave]['movimentacoes'] << listaMovimentacao
    mapaMaterial[chave]['idTipoMovimentacao'] = idTipoMovimentacao
    mapaMaterial[chave]['tipoMovimento'] = tipoMovimento
  }
  
}

mapaMaterial.each{k, v ->
  movimentacoes = mapaMaterial[k].movimentacoes.sort{o1,o2 -> o1.dataMovimento <=> o2.dataMovimento}
  qtdEntrada = v.movimentacoes.findAll{it.tipoMovimento == 'ENTRADA'}.qtdMovimento.sum()?:0
  qtdSaida = v.movimentacoes.findAll{it.tipoMovimento == 'SAIDA'}.qtdMovimento.sum()?:0
  totalEntrada = v.movimentacoes.findAll{it.tipoMovimento == 'ENTRADA'}.valorMovimento.sum()?:0
  totalSaida = v.movimentacoes.findAll{it.tipoMovimento == 'SAIDA'}.valorMovimento.sum()?:0
  custoMedio = v.movimentacoes.custo.sum() / v.movimentacoes.size()
  saldoAtual = qtdEntrada - qtdSaida
  dataValidade = getDataValidade(v.tipoMovimento,v.idTipoMovimentacao)
  
  qtdEntradaInicioMes = v.movimentacoes.findAll{it.tipoMovimento == 'ENTRADA' && it.dataMovimento <= Datas.dataHora(pDataFinal.ano, pDataFinal.mes,1,23,59)}.qtdMovimento.sum()?:0
  qtdSaidaInicioMes = v.movimentacoes.findAll{it.tipoMovimento == 'SAIDA' && it.dataMovimento <= Datas.dataHora(pDataFinal.ano, pDataFinal.mes,1,23,59)}.qtdMovimento.sum()?:0
  qtdInicioMes = qtdEntradaInicioMes - qtdSaidaInicioMes

  fonte.inserirLinha(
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
    
    codigo: v.codigo,
    idMaterial: v.idMaterial,
    itemDescricao: v.itemDescricao,
    especificacaoDescricao: v.especificacaoDescricao,
    unidadeMedida: v.unidadeMedida,
    qtdInicioMes: qtdInicioMes,
    qtdEntrada: qtdEntrada,
    qtdSaida: qtdSaida,
    custoInicial: movimentacoes[0].custo,
    custoMedio: custoMedio,
    saldoAtual: saldoAtual,
    totalEntrada: totalEntrada,
    totalSaida: totalSaida,
    valorTotal: totalEntrada - totalSaida,
    validade: dataValidade,
    almoxarifadoId: v.almoxarifadoId,
    almoxarifadoDescricao: v.almoxarifadoNome,
    inicioMes: Datas.data(pDataFinal.ano, pDataFinal.mes,1).format('dd/MM/yyyy'),
    posicaoEm: pDataFinal.format('dd/MM/yyyy')
  )
}

retornar fonte

//**Funções
def getDataValidade(tipoMovimento,idTipoMovimentacao){

  dataValidade =""
  
  if (tipoMovimento == 'ENTRADA'){
  fonteMaterialItemLote = Dados.almoxarifado.v1.entradaMaterialItemLote;
    criterio = "entradaItem.id = $idTipoMovimentacao"
  }else{
    fonteMaterialItemLote = Dados.almoxarifado.v1.saidaMaterialItemLote;
    criterio = "saidaItem.id = $idTipoMovimentacao"
  }
  
  fonteMaterialItemLote.busca(criterio: criterio,campos:"loteMaterial(dataValidade)").each{ itemLotesMateriais ->
    dataValidade = itemLotesMateriais.loteMaterial.dataValidade.format('dd/MM/yyyy')
  }
  


  return dataValidade
}