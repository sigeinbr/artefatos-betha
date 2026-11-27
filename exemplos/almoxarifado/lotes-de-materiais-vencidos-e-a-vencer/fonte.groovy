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
  
  numeroLote: Esquema.caracter,
  descricaoLote: Esquema.caracter,
  codigoMaterial: Esquema.numero,
  descricaoMaterial: Esquema.caracter,
  codigoEspecificacao: Esquema.numero,
  descricaoEspecificacao: Esquema.caracter,
  dataFabricacao: Esquema.caracter,
  dataValidade: Esquema.caracter,
  unidadeMedida: Esquema.caracter,
  valorUnitarioMedio: Esquema.numero,
  quantidadeSaldo: Esquema.numero,
]

fonte = Dados.dinamico.v2.novo(esquema)
fonteLotesMateriais = Dados.almoxarifado.v1.lotesMateriais;
fonteEntidades = Dados.almoxarifado.v1.entidades;
fonteEntradaMaterialItemLote = Dados.almoxarifado.v1.entradaMaterialItemLote;
fonteSaidaMaterialItemLote = Dados.almoxarifado.v1.saidaMaterialItemLote;


pStatus = parametros.status.valor
pMostrarEspec = parametros.mostrarEspec.valor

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

criterio = ""
if (pStatus == 'VENCIDO'){
  criterio = "dataValidade < ${Datas.hoje().format("yyyy-MM-dd")}"
}else if (pStatus == 'A_VENCER'){
    criterio = "dataValidade >= ${Datas.hoje().format("yyyy-MM-dd")}"
}



fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;

mapMovimentos = [:]

mapMateriais = [:] 

dadosLotesMateriais = fonteLotesMateriais.busca(criterio: criterio,campos: "material(id, unidadeMedida(nome)), descricao, numeroLote, dataFabricacao, dataValidade, id, material(descricao, codigoMaterial), materialEspecificacao(descricao, codigoEspecificacao)").each{ itemLotesMateriais ->
 
  chave = [
    idMaterial: itemLotesMateriais.material.id,
    lote: itemLotesMateriais.numeroLote
  ]
  
  mapMateriais[chave] = [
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
    
    numeroLote: itemLotesMateriais.numeroLote,
    descricaoLote: itemLotesMateriais.descricao,
    codigoMaterial: itemLotesMateriais.material.codigoMaterial,
    descricaoMaterial: itemLotesMateriais.material.descricao,
    codigoEspecificacao: itemLotesMateriais.materialEspecificacao.codigoEspecificacao,
    descricaoEspecificacao: itemLotesMateriais.materialEspecificacao.descricao,
    dataFabricacao: itemLotesMateriais.dataFabricacao.format('dd/MM/yyyy'),
    dataValidade: itemLotesMateriais.dataValidade.format('dd/MM/yyyy'),
    unidadeMedida: itemLotesMateriais.material.unidadeMedida.nome,
    valorUnitarioMedio: 0.0,
    quantidadeSaldo: 0.0,
  ]
  
}

mapMateriais.keySet().collate(100).each{ chaveMap ->
  
  dadosMovimentoAlmoxarifado = fonteMovimentoAlmoxarifado.busca(ordenacao: "dataHoraMovimento asc", criterio: "material.id in (${chaveMap.idMaterial.join(', ')})", campos: "tipoMovimento, dataHoraMovimento, quantidadeMovimento, valorUnitarioMovimento, valorTotalMovimento, precoMedio, saldoFisico, saldoFinanceiro, material(descricao), entradaMaterial(id), saidaMaterial(id), entradaMaterialItem(id), saidaMaterialItem(id)").each{ itemMovimentoAlmoxarifado ->

    chave = itemMovimentoAlmoxarifado.entradaMaterialItem.id ?: itemMovimentoAlmoxarifado.saidaMaterialItem.id

    mapMovimentos[chave] = itemMovimentoAlmoxarifado.precoMedio 
    
  }

  filtroEntradaMaterialItemLote = "entradaItem.material.id in (${chaveMap.idMaterial.join(', ')}) and loteMaterial.numeroLote in ('${chaveMap.lote.join("', '")}')"
  
  dadosEntradaMaterialItemLote = fonteEntradaMaterialItemLote.busca(criterio: filtroEntradaMaterialItemLote,campos: "id, loteMaterial(material(id), numeroLote), entradaMaterialItem(id, valorUnitario), quantidadeItemLote").each{ itemEntrada ->
 
    chave = [
      idMaterial: itemEntrada.loteMaterial.material.id,
      lote: itemEntrada.loteMaterial.numeroLote
    ]

    if(mapMateriais[chave]){
     /// mapMateriais[chave]['valorUnitarioMedio'] = itemEntrada.quantidadeItemLote * (mapMovimentos[itemEntrada.entradaMaterialItem.id] ?: 0.0)
      mapMateriais[chave]['valorUnitarioMedio'] = (mapMovimentos[itemEntrada.entradaMaterialItem.id] ?: 0.0)
      mapMateriais[chave]['quantidadeSaldo'] += itemEntrada.quantidadeItemLote
    }
  }
  
  
  
//  filtroSaidaMaterialItemLote = "saidaItem.material.id in (${chaveMap.idMaterial.join(', ')})"
    filtroSaidaMaterialItemLote ="saidaItem.material.id in (${chaveMap.idMaterial.join(', ')}) and loteMaterial.numeroLote in ('${chaveMap.lote.join("', '")}')"
  dadosSaidaMaterialItemLote = fonteSaidaMaterialItemLote.busca(criterio: filtroSaidaMaterialItemLote,campos: "id, quantidadeItemLote, loteMaterial(material(id), numeroLote), saidaMaterialItem(id)").each{ itemSaida ->

    chave = [
      idMaterial: itemSaida.loteMaterial.material.id,
      lote: itemSaida.loteMaterial.numeroLote
    ]
    
    if(mapMateriais[chave]){
      mapMateriais[chave]['valorUnitarioMedio'] = mapMovimentos[itemSaida.saidaMaterialItem.id]
      mapMateriais[chave]['quantidadeSaldo'] -= itemSaida.quantidadeItemLote 
    }
  }
}


mapMateriais.each{ chave, valor ->
//  imprimir valor
   imprimir([
        material: valor.codigoMaterial,
        lote: valor.numeroLote,
        quantidade: valor.quantidadeSaldo,
        valorUnitarioMedio: valor.valorUnitarioMedio
    ])
  fonte.inserirLinha(valor)
}


retornar fonte