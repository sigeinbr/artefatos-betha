esquema = [
  
  entidade_id: Esquema.inteiro,
  entidade_nome: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_complemento: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  contratacao_numeroTermo: Esquema.inteiro,
  contratacao_ano: Esquema.inteiro,
  contratacao_sequencial: Esquema.inteiro,
  contratacao_fornecedor_pessoa_cpfCnpj: Esquema.caracter,
  contratacao_fornecedor_pessoa_nome: Esquema.caracter,
  contratacao_objetoContratacao: Esquema.caracter,
  descricao: Esquema.caracter,
  dataApostilamento: Esquema.data,
  sequencial: Esquema.inteiro,
  id: Esquema.inteiro,
  contratacaoItem_numero: Esquema.inteiro,
  contratacaoItem_valorUnitarioPercentual: Esquema.numero,
  contratacaoItem_especificacao_descricao: Esquema.caracter,
  contratacaoItem_especificacao_material_descricao: Esquema.caracter,
  contratacaoItem_especificacao_unidadeMedida_simbolo: Esquema.caracter,
  valorItem: Esquema.numero,
  contratacao_id: Esquema.inteiro,
  valorUnitarioAnterior: Esquema.numero,
  valorAtual: Esquema.numero,
  tipoapostilamento: Esquema.caracter,
  classificacao:  Esquema.caracter,
  novaDataFinal:  Esquema.caracter
  
];


fonte = Dados.dinamico.v2.novo(esquema);
bTermoApostilamento = Dados.contratos.v1.contratacoes.apostilamentos;
bTermoApostilamentoItem = Dados.contratos.v1.contratacoes.apostilamentos.itens;
  
p_entidadeId   = parametros.p_entidadeId.selecionado.valor?:nulo;
p_sequencialContrato = parametros.p_sequencialContrato.valor?:0;
p_sequencialApostila = parametros.p_sequencialApostila.valor?:0;

se(p_entidadeId) {
  p_entidadeId = ("" + p_entidadeId).expressao(~/[\[\]]/).substituirPor("");
}

criteriosApostilamento = "entidade.id = $p_entidadeId and contratacao.sequencial = $p_sequencialContrato and sequencial = $p_sequencialApostila";

camposApostilamento = "id, descricao, dataApostilamento, sequencial, novaDataFinal,tipoApostilamento(descricao, classificacao), entidade(id, nome, cnpj, bairro, endereco, cep, numero, complemento, telefone, email, site, nomeEstado, nomeMunicipio), contratacao(id,numeroTermo, ano, sequencial, objetoContratacao, fornecedor(pessoa(cpfCnpj, nome)))";

valorUnitarioAnterior = 0;
percorrer(bTermoApostilamento.busca(criterio: criteriosApostilamento, campos: camposApostilamento)) {bTermoAp ->
  
  entidade_id = bTermoAp.entidade.id?:0;
  entidade_nome = bTermoAp.entidade.nome?:"";
  entidade_cnpj = bTermoAp.entidade.cnpj?:"";
  entidade_bairro = bTermoAp.entidade.bairro?:"";
  entidade_endereco = bTermoAp.entidade.endereco?:"";
  entidade_cep = bTermoAp.entidade.cep?:"";
  entidade_numero = bTermoAp.entidade.numero?:"";
  entidade_complemento = bTermoAp.entidade.complemento?:"";
  entidade_telefone = bTermoAp.entidade.telefone?:"";
  entidade_email = bTermoAp.entidade.email?:"";
  entidade_site = bTermoAp.entidade.site?:"";
  entidade_nomeEstado = bTermoAp.entidade.nomeEstado?:"";
  entidade_nomeMunicipio = bTermoAp.entidade.nomeMunicipio?:"";
  contratacao_numeroTermo = bTermoAp.contratacao.numeroTermo?:0;
  contratacao_ano = bTermoAp.contratacao.ano?:0;
  contratacao_sequencial = bTermoAp.contratacao.sequencial?:0;
  contratacao_fornecedor_pessoa_cpfCnpj = bTermoAp.contratacao.fornecedor.pessoa.cpfCnpj?:"";
  contratacao_fornecedor_pessoa_nome = bTermoAp.contratacao.fornecedor.pessoa.nome?:"";
  contratacao_objetoContratacao = bTermoAp.contratacao.objetoContratacao?:"";
  descricao = bTermoAp.descricao?:"";
  dataApostilamento = bTermoAp.dataApostilamento?:"";
  sequencial = bTermoAp.sequencial?:0;
  id = bTermoAp.id?:0;
  tipoapostilamento = bTermoAp.tipoApostilamento.descricao?:""; 
  classificacao =  bTermoAp.tipoApostilamento.classificacao?:"";
  novaDataFinal  = bTermoAp.novaDataFinal.format('dd/MM/yyyy');
  contratacao_id = bTermoAp.contratacao.id?:0;
  
  valorUnitarioAnterior = 0;
  
  contratacaoItem_numero = 0;
  contratacaoItem_valorUnitarioPercentual = 0.0;
  contratacaoItem_especificacao_descricao = "";
  contratacaoItem_especificacao_material_descricao = "";
  contratacaoItem_especificacao_unidadeMedida_simbolo = "";
  valorItem = 0.0;
  valorAtual = 0.0;

  criteriosApostilamentoItem = "apostilamento.id = $id and apostilamento.sequencial = $p_sequencialApostila";
  camposApostilamentoItem = "valorItem, valorAtual, contratacaoItem(especificacao(material(descricao), unidadeMedida(simbolo), descricao), valorUnitarioPercentual, numero), apostilamento(sequencial)";
  
  boolean hasItems = false;
  percorrer(bTermoApostilamentoItem.busca(criterio: criteriosApostilamentoItem, campos: camposApostilamentoItem)) {bTermoApItem ->
    hasItems = true;
    
    contratacaoItem_numero = bTermoApItem.contratacaoItem.numero?:0;
    contratacaoItem_valorUnitarioPercentual = bTermoApItem.contratacaoItem.valorUnitarioPercentual?:0.0;
    contratacaoItem_especificacao_descricao = bTermoApItem.contratacaoItem.especificacao.descricao?:"";
    contratacaoItem_especificacao_material_descricao = bTermoApItem.contratacaoItem.especificacao.material.descricao?:"";
    contratacaoItem_especificacao_unidadeMedida_simbolo = bTermoApItem.contratacaoItem.especificacao.unidadeMedida.simbolo?:"";
    valorItem = bTermoApItem.valorItem?:0.0;
    valorAtual = bTermoApItem.valorAtual?:0.0;
 
    fonte.inserirLinha([
      
      entidade_id:entidade_id,
      entidade_nome:entidade_nome,
      entidade_cnpj:entidade_cnpj,
      entidade_bairro:entidade_bairro,
      entidade_endereco:entidade_endereco,
      entidade_cep:entidade_cep,
      entidade_numero:entidade_numero,
      entidade_complemento:entidade_complemento,
      entidade_telefone:entidade_telefone,
      entidade_email:entidade_email,
      entidade_site:entidade_site,
      entidade_nomeEstado:entidade_nomeEstado,
      entidade_nomeMunicipio:entidade_nomeMunicipio,
      contratacao_numeroTermo:contratacao_numeroTermo,
      contratacao_ano:contratacao_ano,
      contratacao_sequencial:contratacao_sequencial,
      contratacao_fornecedor_pessoa_cpfCnpj:contratacao_fornecedor_pessoa_cpfCnpj,
      contratacao_fornecedor_pessoa_nome:contratacao_fornecedor_pessoa_nome,
      contratacao_objetoContratacao:contratacao_objetoContratacao,
      descricao:descricao,
      dataApostilamento:dataApostilamento,
      sequencial:sequencial,
      id:id,
      contratacaoItem_numero:contratacaoItem_numero,
      contratacaoItem_valorUnitarioPercentual:contratacaoItem_valorUnitarioPercentual,
      contratacaoItem_especificacao_descricao:contratacaoItem_especificacao_descricao,
      contratacaoItem_especificacao_material_descricao:contratacaoItem_especificacao_material_descricao,
      contratacaoItem_especificacao_unidadeMedida_simbolo:contratacaoItem_especificacao_unidadeMedida_simbolo,
      valorItem:valorItem,
      contratacao_id:contratacao_id,
      valorUnitarioAnterior:valorUnitarioAnterior,
      valorAtual: valorAtual,
      tipoapostilamento: tipoapostilamento,
      classificacao: classificacao,
      novaDataFinal: novaDataFinal
      
    ]);
  }
  
  if (!hasItems) {
    fonte.inserirLinha([
      
      entidade_id:entidade_id,
      entidade_nome:entidade_nome,
      entidade_cnpj:entidade_cnpj,
      entidade_bairro:entidade_bairro,
      entidade_endereco:entidade_endereco,
      entidade_cep:entidade_cep,
      entidade_numero:entidade_numero,
      entidade_complemento:entidade_complemento,
      entidade_telefone:entidade_telefone,
      entidade_email:entidade_email,
      entidade_site:entidade_site,
      entidade_nomeEstado:entidade_nomeEstado,
      entidade_nomeMunicipio:entidade_nomeMunicipio,
      contratacao_numeroTermo:contratacao_numeroTermo,
      contratacao_ano:contratacao_ano,
      contratacao_sequencial:contratacao_sequencial,
      contratacao_fornecedor_pessoa_cpfCnpj:contratacao_fornecedor_pessoa_cpfCnpj,
      contratacao_fornecedor_pessoa_nome:contratacao_fornecedor_pessoa_nome,
      contratacao_objetoContratacao:contratacao_objetoContratacao,
      descricao:descricao,
      dataApostilamento:dataApostilamento,
      sequencial:sequencial,
      id:id,
      contratacao_id:contratacao_id,
      tipoapostilamento: tipoapostilamento,
      classificacao: classificacao,
      novaDataFinal: novaDataFinal
      
    ]);
  }
}

retornar fonte;