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
  dataProcesso: Esquema.data,	
  id: Esquema.inteiro,
  participante_id: Esquema.inteiro,
  item_configuracao_valorUnitario: Esquema.numero,
  item_configuracao_valorTotal: Esquema.numero,
  item_configuracao_quantidade: Esquema.numero,
  item_configuracao_material_descricao: Esquema.caracter,
  participante_fornecedor_pessoa_nome: Esquema.caracter,
  lei: Esquema.caracter,
  mes: Esquema.caracter,
];

fonte = Dados.dinamico.v2.novo(esquema);
bProcessoAdm = Dados.compras.v1.processosAdministrativos.atosFinais;
bParticipanteItem = Dados.compras.v1.processosAdministrativos.participantes.classificacoes.itens;


/*Organiza os parâmetros recebidos*/
pEntidade = parametros.pEntidade.selecionado.valor
pMesInicial = parametros.pMesInicial.selecionado.valor.toInteger()
pMesFinal = parametros.pMesFinal.selecionado.valor.toInteger()
pExercicio = parametros.pExercicio.valor.toInteger()
pLei = parametros.pLei.selecionado?.valor

if(pExercicio.toString().length() != 4){
  suspender 'Deve ser informado um exercício válido!'
}

//Localizar último dia do mês
instance = Calendar.getInstance();
instance.set(Calendar.YEAR, pExercicio)
instance.set(Calendar.MONTH, pMesFinal-1);
instance.set(Calendar.DAY_OF_MONTH, instance.getActualMaximum(Calendar.DAY_OF_MONTH));

ultimoDia = instance.getTime().format('yyyy-MM-dd');

if(pMesInicial < 10){
  dataCriterioInicial = "$pExercicio-0$pMesInicial-01T00:00:00"
}else{
  dataCriterioInicial = "$pExercicio-$pMesInicial-01T00:00:00"
}

dataCriterioFinal = "${ultimoDia}T23:59:59"

/*Define os campos extraídos da fonte*/
criteriosProcessoAdm = "entidade.id = $pEntidade and dhAto >= '$dataCriterioInicial' and dhAto <= '$dataCriterioFinal' and tipoAto in ('HOMOLOGACAO_RATIFICACAO','HOMOLOGACAO_E_ADJUDICACAO')";

if(pLei){
  criteriosProcessoAdm += " and processoAdministrativo.formaContratacao.fundamentacaoLegal.id = $pLei"
}

mapProcessos = [:]
mapVencedores = [:]

dadosProcesso = bProcessoAdm.busca(criterio: criteriosProcessoAdm, campos: "entidade(id, nome, cnpj, bairro, endereco, cep, numero, complemento, telefone, email, site, nomeEstado, nomeMunicipio), dhAto, processoAdministrativo(id, formaContratacao(fundamentacaoLegal(lei, ano, artigo, inciso)))").each{ bProcesso ->
  
  entidade_id = bProcesso.entidade.id ?: 0;
  entidade_nome = bProcesso.entidade.nome ?: "";
  entidade_cnpj = bProcesso.entidade.cnpj ?: "";
  entidade_bairro = bProcesso.entidade.bairro ?: "";
  entidade_endereco = bProcesso.entidade.endereco ?: "";
  entidade_cep = bProcesso.entidade.cep ?: "";
  entidade_numero = bProcesso.entidade.numero ?: "";
  entidade_complemento = bProcesso.entidade.complemento ?: "";
  entidade_telefone = bProcesso.entidade.telefone ?: "";
  entidade_email = bProcesso.entidade.email ?: "";
  entidade_site = bProcesso.entidade.site ?: "";
  entidade_nomeEstado = bProcesso.entidade.nomeEstado ?: "";
  entidade_nomeMunicipio = bProcesso.entidade.nomeMunicipio ?: "";
  dataProcesso = bProcesso.dhAto ?: "";
  idProcessoAdm = bProcesso.processoAdministrativo.id ?: 0;
  lei = bProcesso.processoAdministrativo.formaContratacao.fundamentacaoLegal.lei != 0 ? (bProcesso.processoAdministrativo.formaContratacao.fundamentacaoLegal.lei + "/" + bProcesso.processoAdministrativo.formaContratacao.fundamentacaoLegal.ano) +
    (bProcesso.processoAdministrativo.formaContratacao.fundamentacaoLegal.artigo != null ? (", Art. " + bProcesso.processoAdministrativo.formaContratacao.fundamentacaoLegal.artigo) : "") +
    (bProcesso.processoAdministrativo.formaContratacao.fundamentacaoLegal.inciso != null ? (", " + bProcesso.processoAdministrativo.formaContratacao.fundamentacaoLegal.inciso) : "") : ""
  mes = bProcesso.dhAto.mes + "/" + bProcesso.dhAto.ano;
  
  chave = idProcessoAdm
  
  mapProcessos[chave] = [
    entidade_id: entidade_id,
    entidade_nome: entidade_nome,
    entidade_cnpj: entidade_cnpj,
    entidade_bairro: entidade_bairro,
    entidade_endereco: entidade_endereco,
    entidade_cep: entidade_cep,
    entidade_numero: entidade_numero,
    entidade_complemento: entidade_complemento,
    entidade_telefone: entidade_telefone,
    entidade_email: entidade_email,
    entidade_site: entidade_site,
    entidade_nomeEstado: entidade_nomeEstado,
    entidade_nomeMunicipio: entidade_nomeMunicipio,
    dataProcesso: dataProcesso,
    id: idProcessoAdm,
    lei: lei,
    mes: mes,
  ]
}

/*--------------------INÍCIO DO PERCORRER 2 - ITENS DOS PARTICIPANTES-----------------*/

mapProcessos.keySet().collate(100).each{ idsProcessos ->
  
  criterioParticipanteItem = "processoAdministrativo.id in (${idsProcessos.join(', ')}) and situacao in ('VENCEU', 'CREDENCIADO')";
  
  dadosItemParticipante = bParticipanteItem.busca(criterio: criterioParticipanteItem, campos: "processoAdministrativo(id), itemPropostaParticipante(quantidade, valorUnitarioPercentual, valorTotal, item(configuracao(valorUnitario,valorTotal,quantidade,material(descricao)))), participante(id, fornecedor(pessoa(nome))), situacao").each{ bParticipanteItem ->
    
    objDados = []
    
    participante_id = bParticipanteItem.participante.id ?: 0;
    item_configuracao_valorUnitario = bParticipanteItem.itemPropostaParticipante.valorUnitarioPercentual ?: 0.0;
    item_configuracao_valorTotal = bParticipanteItem.itemPropostaParticipante.valorTotal ?: 0.0;
    item_configuracao_quantidade = bParticipanteItem.itemPropostaParticipante.quantidade ?: 0.0;
    item_configuracao_material_descricao = bParticipanteItem.itemPropostaParticipante.item.configuracao.material.descricao ?: "";
    participante_fornecedor_pessoa_nome = bParticipanteItem.participante.fornecedor.pessoa.nome ?: "";
    idProcessoAdm = bParticipanteItem.processoAdministrativo.id
    
    chave = [
      idProcesso: idProcessoAdm,
      participante: participante_fornecedor_pessoa_nome,
      material: item_configuracao_material_descricao,
    ]

    objDados = mapProcessos[idProcessoAdm]
    objDados += [
      participante_id: participante_id,
      item_configuracao_valorUnitario: item_configuracao_valorUnitario,
      item_configuracao_valorTotal: item_configuracao_valorTotal,
      item_configuracao_quantidade: item_configuracao_quantidade,
      item_configuracao_material_descricao: item_configuracao_material_descricao,
      participante_fornecedor_pessoa_nome: participante_fornecedor_pessoa_nome	
    ]
    
    mapVencedores[chave] = objDados
    
    /*--------------------FIM DO PERCORRER 2 - ITENS DOS PARTICIPANTES-----------------*/
  }
}

mapVencedores.each{ chave, valor ->
  fonte.inserirLinha(valor)
}

retornar fonte;