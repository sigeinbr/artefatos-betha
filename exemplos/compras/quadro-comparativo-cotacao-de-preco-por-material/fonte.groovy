esquema = [
  entidadeCnpj: Esquema.caracter,
  entidadeBairro: Esquema.caracter, 
  entidadeEndereco: Esquema.caracter,
  entidadeCep: Esquema.caracter,
  entidadeNumero: Esquema.caracter,
  entidadeTelefone: Esquema.caracter,
  entidadeEmail: Esquema.caracter,
  entidadeSite: Esquema.caracter,
  entidadeNomeEstado: Esquema.caracter,
  entidadeNomeMunicipio: Esquema.caracter,
  entidadeNome: Esquema.caracter,
  
  material_id: Esquema.inteiro,
  material_tipoMaterial: Esquema.caracter,
  material_classificacao: Esquema.caracter,
  material_descricao: Esquema.caracter,
  
  id_cotacaoParticipante_id: Esquema.inteiro,
  valorCotado: Esquema.numero,
  valorTotal: Esquema.numero,
  situacao: Esquema.caracter,
  
  id_cotacao: Esquema.inteiro,
  id_cotacao_item: Esquema.inteiro,
  marca_descricao: Esquema.caracter,
  id_cotacaoItem_quantidadeCotada: Esquema.numero,
  id_cotacaoItem_valorMedio: Esquema.numero,
  id_cotacaoItem_cotacao_numero: Esquema.inteiro,
  id_cotacaoItem_cotacao_dataValidade: Esquema.data,
  id_cotacaoItem_cotacao_dataCotacao: Esquema.data,
  id_cotacaoItem_valorTotal: Esquema.numero,
  id_cotacaoParticipante_fornecedor_pessoa_nome: Esquema.caracter,
  id_cotacaoItem_valorMediano: Esquema.numero,
  id_cotacaoItem_valorMelhor: Esquema.numero,
  id_cotacaoItem_mediaConfigurada: Esquema.numero,
  id_cotacaoParticipante_cotacao_tipoPreco: Esquema.caracter,
  
  somaitemValorTotal: Esquema.numero
]

// PARÂMETROS
pEntidade = parametros?.p_entidade?.selecionado
pdataInicial = parametros?.p_dataInicial?.valor?.format("yyyy-MM-dd")
pdataFinal = parametros?.p_dataFinal?.valor?.format("yyyy-MM-dd")
pnrCotacao = parametros?.p_nrCotacao?.valor
panoCotacao = parametros?.p_anoCotacao?.valor
pcodMaterial = parametros?.p_material?.selecionados?.collect { it.toString() }
pListarCotacaoZerada = parametros?.p_ListarCotacaoZerada?.selecionado
pOrdenaSC = parametros?.p_OrdenaSC?.selecionado

// FONTES
fonte = Dados.dinamico.v2.novo(esquema)
fonteEntidades = Dados.compras.v1.entidades
fonteItens = Dados.compras.v1.cotacoes.itens
fonteItensPart = Dados.compras.v1.cotacoes.participantes.itens

// DADOS DA ENTIDADE
fonteEntidades.busca(
  criterio: "id = $contextoExecucao.idEntidade",
  campos: "nome, endereco, bairro, cnpj, cep, numero, telefone, email, site, nomeEstado, nomeMunicipio"
).each { itemEntidades ->
  
  entidadeCnpj = itemEntidades?.cnpj ?: ""
  entidadeEndereco = itemEntidades?.endereco ?: ""
  entidadeNumero = itemEntidades?.numero ?: ""
  entidadeBairro = itemEntidades?.bairro ?: ""
  entidadeNomeMunicipio = itemEntidades?.nomeMunicipio ?: ""
  entidadeNomeEstado = itemEntidades?.nomeEstado ?: ""
  entidadeCep = itemEntidades?.cep ?: ""
  entidadeTelefone = itemEntidades?.telefone ?: ""
  entidadeEmail = itemEntidades?.email ?: ""
  entidadeSite = itemEntidades?.site ?: ""
  entidadeNome = itemEntidades?.nome ?: ""
}

// CRITÉRIO DOS ITENS
criterioItem = " entidade.id = $pEntidade "

if (pdataInicial) {
  criterioItem += " and cotacao.dataCotacao >= $pdataInicial "
}

if (pdataFinal) {
  criterioItem += " and cotacao.dataCotacao <= $pdataFinal "
}

if (pnrCotacao) {
  criterioItem += " and cotacao.numero = $pnrCotacao "
}

if (panoCotacao) {
  criterioItem += " and cotacao.parametroExercicio.exercicio = $panoCotacao "
}

if (pcodMaterial) {
  criterioItem += " and material.id in (${pcodMaterial.join(', ')})"
}

// BUSCA DOS ITENS
dadosItens = fonteItens.busca( criterio: criterioItem, campos: "id, mediaConfigurada, numeroItem, quantidadeCotada, valorMedio, valorTotal, cotacao(id, numero, dataCotacao, dataValidade, objeto, observacoes, situacao, quantidade, valorTotal, entidade(nome)), material(id, tipoMaterial, classificacao, descricao), valorMediano, valorMelhor")

// VARIÁVEIS PARA O RESULTADO
listaLinhas = []
somaitemValorTotal = 0.00G
contadorMaterial = 0 

percorrer(dadosItens) { itemItens ->
  
  // DADOS DO ITEM
  itemId = itemItens?.id
  itemNumeroItem = itemItens?.numeroItem
  itemQuantidadeCotada = itemItens?.quantidadeCotada ?: 0.00G
  itemValorMedio = itemItens?.valorMedio ?: 0.00G
  itemValorTotal = itemItens?.valorTotal ?: 0.00G
  itemValorMediano = itemItens?.valorMediano ?: 0.00G
  itemValorMelhor = itemItens?.valorMelhor ?: 0.00G
  itemValorMediaConfigurada = itemItens?.mediaConfigurada ?: 0.00G
  
  // SOMA DO VALOR TOTAL DO ITEM
  somaitemValorTotal += itemValorTotal
  
  // DADOS DA COTAÇÃO
  itemCotacaoId = itemItens?.cotacao?.id
  itemCotacaoNumero = itemItens?.cotacao?.numero
  itemCotacaoDataCotacao = itemItens?.cotacao?.dataCotacao ?: ""
  itemCotacaoDataValidade = itemItens?.cotacao?.dataValidade ?: ""
  itemCotacaoObjeto = itemItens?.cotacao?.objeto ?: ""
  itemCotacaoObservacoes = itemItens?.cotacao?.observacoes ?: ""
  itemCotacaoSituacao = itemItens?.cotacao?.situacao ?: ""
  itemCotacaoQuantidade = itemItens?.cotacao?.quantidade ?: 0.00G
  itemCotacaoValorTotal = itemItens?.cotacao?.valorTotal ?: 0.00G
  itemCotacaoEntidadeNome = itemItens?.cotacao?.entidade?.nome ?: ""
  
  // DADOS DO MATERIAL
  itemMaterialId = itemItens?.material?.id
  itemMaterialTipoMaterial = itemItens?.material?.tipoMaterial ?: ""
  itemMaterialClassificacao = itemItens?.material?.classificacao ?: ""
  itemMaterialDescricao = itemItens?.material?.descricao ?: ""
  contadorMaterial = contadorMaterial+1
  
  criterioPartItem = "id.cotacaoParticipante.cotacao.id = $itemCotacaoId and id.cotacaoItem.id = $itemId and valorTotal != $pListarCotacaoZerada"
  dadosPartItens = fonteItensPart.busca(
    criterio: criterioPartItem,
    campos: "id(cotacaoParticipante(id, fornecedor(pessoa(nome)), cotacao(tipoPreco)), cotacaoItem(numeroItem, quantidadeCotada, valorMedio, id, cotacao(id, numero, dataValidade, dataCotacao, objeto, valorTotal, quantidade), valorTotal, valorMediano, valorMelhor, mediaConfigurada)), valorCotado, valorTotal, situacao, marca(id, descricao)"
  )
  
  percorrer(dadosPartItens) { partItens ->

    imprimir 'partItens: ' + partItens
    
    partItemId = partItens?.id
    partItemValorCotado = partItens?.valorCotado ?: 0.00G
    partItemValorTotal = partItens?.valorTotal ?: 0.00G
    partItemSituacao = partItens?.situacao ?: ""
    
    partItemMarcaId = partItens?.marca?.id
    partItemMarcaDescricao = partItens?.marca?.descricao ?: ""
    
    partItemCotacaoParticipanteId = partItens?.id?.cotacaoParticipante?.id
    partItemFornecedorPessoaNome = partItens?.id?.cotacaoParticipante?.fornecedor?.pessoa?.nome ?: ""
    partItemCotacaoTipoPreco = partItens?.id?.cotacaoParticipante?.cotacao?.tipoPreco ?: ""
    
    partItemCotacaoItemNumero = partItens?.id?.cotacaoItem?.numeroItem
    partItemCotacaoItemQuantidadeCotada = partItens?.id?.cotacaoItem?.quantidadeCotada ?: 0.00G
    partItemCotacaoItemValorMedio = partItens?.id?.cotacaoItem?.valorMedio ?: 0.00G
    partItemCotacaoItemId = partItens?.id?.cotacaoItem?.id
    partItemCotacaoItemValorTotal = partItens?.id?.cotacaoItem?.valorTotal ?: 0.00G
    partItemCotacaoItemValorMediano = partItens?.id?.cotacaoItem?.valorMediano ?: 0.00G
    partItemCotacaoItemValorMelhor = partItens?.id?.cotacaoItem?.valorMelhor ?: 0.00G
    partItemCotacaoItemValorMediaConfigurada = partItens?.id?.cotacaoItem?.mediaConfigurada ?: 0.00G
    
    partItemCotacaoId = partItens?.id?.cotacaoItem?.cotacao?.id ?: ""
    partItemCotacaoNumero = partItens?.id?.cotacaoItem?.cotacao?.numero ?: ""
    partItemCotacaoDataValidade = partItens?.id?.cotacaoItem?.cotacao?.dataValidade ?: ""
    partItemCotacaoDataCotacao = partItens?.id?.cotacaoItem?.cotacao?.dataCotacao ?: ""
    partItemCotacaoObjeto = partItens?.id?.cotacaoItem?.cotacao?.objeto ?: ""
    partItemCotacaoValorTotal = partItens?.id?.cotacaoItem?.cotacao?.valorTotal ?: 0.00G
    partItemCotacaoQuantidade = partItens?.id?.cotacaoItem?.cotacao?.quantidade ?: 0.00G
    
    // GUARDA A LINHA NA LISTA TEMPORÁRIA
    listaLinhas << [
      
      entidadeCnpj: entidadeCnpj,
      entidadeBairro: entidadeBairro,
      entidadeEndereco: entidadeEndereco,
      entidadeCep: entidadeCep,
      entidadeNumero: entidadeNumero,
      entidadeTelefone: entidadeTelefone,
      entidadeEmail: entidadeEmail,
      entidadeSite: entidadeSite,
      entidadeNomeEstado: entidadeNomeEstado,
      entidadeNomeMunicipio: entidadeNomeMunicipio,
      entidadeNome: entidadeNome,
      
      material_id: itemMaterialId,
      material_tipoMaterial: itemMaterialTipoMaterial,
      material_classificacao: itemMaterialClassificacao,
      material_descricao: itemMaterialDescricao,
      
      id_cotacaoParticipante_id: partItemId,
      valorCotado: partItemValorCotado,
      valorTotal: partItemValorTotal,
      situacao: partItemSituacao,
      
      id_cotacao: itemCotacaoId,
      id_cotacao_item: itemId,
      marca_descricao: partItemMarcaDescricao,
      
      id_cotacaoItem_quantidadeCotada:  partItemCotacaoItemQuantidadeCotada,
      id_cotacaoItem_valorMedio:  partItemCotacaoItemValorMedio,
      id_cotacaoItem_cotacao_numero:   contadorMaterial,
      id_cotacaoItem_cotacao_dataValidade:  partItemCotacaoDataValidade,
      id_cotacaoItem_cotacao_dataCotacao:  partItemCotacaoDataCotacao,
      id_cotacaoItem_valorTotal: partItemCotacaoItemValorTotal,
      id_cotacaoParticipante_fornecedor_pessoa_nome:  partItemFornecedorPessoaNome,
      id_cotacaoItem_valorMediano:  partItemCotacaoItemValorMediano,
      id_cotacaoItem_valorMelhor:  partItemCotacaoItemValorMelhor,
      id_cotacaoItem_mediaConfigurada: partItemCotacaoItemValorMediaConfigurada,
      id_cotacaoParticipante_cotacao_tipoPreco: partItemCotacaoTipoPreco
    ]
  }
}

// ORDENAÇÃO DA LISTA DE LINHAS
if (pOrdenaSC == 'S'){
  listaLinhas = listaLinhas.sort { a, b ->  (a.id_cotacao <=> b.id_cotacao) ?: (a.id_cotacao_item <=> b.id_cotacao_item) ?:  (a.marca_descricao <=> b.marca_descricao) }
}

percorrer(listaLinhas) { linha ->
  linha.somaitemValorTotal = somaitemValorTotal
  fonte.inserirLinha(linha)
}

retornar fonte