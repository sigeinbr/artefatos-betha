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
  
  codigoMaterial: Esquema.caracter,
  descricaoMaterial: Esquema.caracter,
  descricaoCompletaMaterial: Esquema.caracter,
  codigoEspecificacao: Esquema.numero,
  descricaoEspecificacao: Esquema.caracter,
  descricaoCompletaEspecificacao: Esquema.caracter,
  saldoFisico: Esquema.numero,
  entidadeId: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

fonteEntidades = Dados.almoxarifado.v1.entidades;
fonteMovimentoAlmoxarifado = Dados.almoxarifado.v1.movimentoAlmoxarifado;
fonteMateriais = Dados.almoxarifado.v1.materiais;
fonteEspecificacoes = Dados.almoxarifado.v1.materiais.especificacoes;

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

pEntidade = parametros.pEntidade.selecionados
pDataFinal = parametros?.pDataFinal?.valor?.format("yyyy-MM-dd'T'23:59:59")
pMaterial = parametros.pMaterial.selecionados
pDescricao = parametros.pDescricao.selecionado
pEspecificacao = parametros.pEspecificacao.selecionado
pModelo = parametros?.pModelo?.selecionado?.valor
pQtdEtiqueta = parametros?.pQtdEtiqueta?.valor

criterioMovimento = "entidade.id in (${pEntidade.join(', ')})"
criterioMaterial = ""

ordenacaoMovimento = "dataHoraMovimento asc"

if(pDataFinal){
  criterioMovimento += " and dataHoraMovimento <= $pDataFinal"
}

if(pMaterial){
  criterioMovimento += " and material.id in (${pMaterial.join(', ')})"
}

if(pMaterial){
  criterioMaterial = "material.id in (${pMaterial.join(', ')})"
}

mapMaterial = [:]

if(pEspecificacao.toString() == "SIM" && (pModelo.toInteger() == 1 || pModelo.toInteger() == 2)){
  suspender("Caso o parâmetro 'Listar especificação?' seja definido como 'SIM', só é permitido a seleção dos seguintes 'Modelos': Código do Material + Código da Especificação com Descrição, Código do Material + Código da Especificação sem Descrição, Código da Especificação com Descrição do Material ou Código da Especificação sem Descrição do Material")
}

if(pEspecificacao.toString() == "NAO" && (pModelo.toInteger() == 5 || pModelo.toInteger() == 6)){
  suspender("Caso o parâmetro 'Listar especificação?' seja definido como 'NÃO', só é permitido a seleção dos seguintes 'Modelos': Código do Material com Descrição, Código do Material sem Descrição, Código do Material + Código da Especificação com Descrição, Código do Material + Código da Especificação sem Descrição")
}

dadosEspecificacoes = fonteEspecificacoes.busca(criterio: criterioMaterial, campos: "id, descricao, descricaoCompleta, material(id, codigoMaterial, descricao, descricaoCompleta), codigoEspecificacao").each{ itemEspecificacoes ->
  
  codigoMaterial = itemEspecificacoes.material.codigoMaterial
  codigoMaterial = codigoMaterial.toString().collect{ it }.collate(3)*.join()  // separa de 3 em 3
  codigoMaterial = codigoMaterial.join(".")

  chave = itemEspecificacoes.id
  
  mapMaterial[chave] = [
    codigoMaterial: codigoMaterial,
    descricaoMaterial: itemEspecificacoes.material.descricao,
    descricaoCompletaMaterial: itemEspecificacoes.material.descricaoCompleta,
    codigoEspecificacao: itemEspecificacoes.codigoEspecificacao,
    descricaoEspecificacao: itemEspecificacoes.descricao,
    descricaoCompletaEspecificacao: itemEspecificacoes.descricaoCompleta,
    saldoFisico: 0,
    entidadeId: '',
    
    entidade_cnpj: entidade_cnpj,
    entidade_bairro: entidade_bairro,
    entidade_endereco: entidade_endereco,
    entidade_cep: entidade_cep,
    entidade_numero: entidade_numero,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_nomeMunicipio: entidade_nomeMunicipio
  ]
}

criterioAux = criterioMovimento

mapMaterial.keySet().collate(200).each{ idEspecificacao ->
  
  criterioMovimento = criterioAux
  criterioMovimento += " and materialEspecificacao.id in (${idEspecificacao.join(', ')})"
  
  dadosMovimentoAlmoxarifado = fonteMovimentoAlmoxarifado.busca(ordenacao: ordenacaoMovimento, criterio: criterioMovimento, campos: "dataHoraMovimento, entidade(id), materialEspecificacao(id), saldoFisico").each{ itemMovimentoAlmoxarifado ->
    
    chave = itemMovimentoAlmoxarifado.materialEspecificacao.id
    
    mapMaterial[chave]['saldoFisico'] = itemMovimentoAlmoxarifado.saldoFisico
    mapMaterial[chave]['entidadeId'] = itemMovimentoAlmoxarifado.entidade.id
  }
}

mapMaterial.each{ chave, valor ->
  
  if(!pMaterial){  //SE NÃO INFORMAR MATERIAL CHECA O ESTOQUE
    if(valor.saldoFisico == 0){
      return
    }
    
    if(valor.entidadeId == ''){ //SE ESTIVER EM BRANCO É POR QUE É DE OUTRA ENTIDADE, NOS CASOS DE SELECIONAR O PRODUTO, ESSA VALIDAÇÃO NÃO É EXECUTADA, UMA VEZ QUE SÓ É POSSÍVEL SABER A ENTIDADE QUANDO SE DÁ ENTRADA EM ESTOQUE
      return
    } 
  }
  
  if(pQtdEtiqueta){
    for(i=1; i<=pQtdEtiqueta; i++){
      fonte.inserirLinha(valor)
    }
  }else{
    if(valor.saldoFisico == 0){
      fonte.inserirLinha(valor)
    }else{
      for(i=1; i<=valor.saldoFisico; i++){
        fonte.inserirLinha(valor)
      }
    }
  } 
}

retornar fonte