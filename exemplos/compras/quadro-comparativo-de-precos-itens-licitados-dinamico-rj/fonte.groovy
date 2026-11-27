//criado por pedro.correa em 13/11/2026 com base no ticket 70242 - Criado para atender uma demanda que exigia que o valor das ocorrências de alteração de preço das atas de registro de preço fossem levadas em conta, porém o relatório original era fonte padrão e era mais dificil fazer uma forma de verificar isto

esquema = [
  //processo
  id: Esquema.inteiro,
  numeroProcesso: Esquema.inteiro,
  dataProcesso: Esquema.caracter,
  objeto: Esquema.caracter,
  entidade_nomeMunicipio: Esquema.caracter,
  formaContratacao_numeroSequencial: Esquema.inteiro,
  formaContratacao_modalidade_sigla: Esquema.caracter,
  entidade_cnpj: Esquema.caracter,
  entidade_bairro: Esquema.caracter,
  entidade_endereco: Esquema.caracter,
  entidade_cep: Esquema.caracter,
  entidade_numero: Esquema.caracter,
  entidade_telefone: Esquema.caracter,
  entidade_email: Esquema.caracter,
  entidade_site: Esquema.caracter,
  entidade_nomeEstado: Esquema.caracter,
  formaContratacao_modalidade_descricao: Esquema.caracter,
  formaContratacao_anoSequencial: Esquema.inteiro,
  formaContratacao_processoAdministrativo_formaJulgamento_formaEspecial: Esquema.caracter,
  camposAdicionais_SEI_numero_SEI: Esquema.caracter,
  //item
  quantidade: Esquema.numero,
  valorUnitarioPercentual: Esquema.numero,
  valorTotal: Esquema.numero,
  marca: Esquema.caracter,
  participante_fornecedor_pessoa_nome: Esquema.caracter,
  item_numero: Esquema.inteiro,
  item_material_id: Esquema.inteiro,
  item_material_descricao: Esquema.caracter,
  participanteClassificacao_classificacao: Esquema.inteiro,
  participanteClassificacao_situacao: Esquema.caracter,
  item_configuracao_material_unidadeMedida_simbolo: Esquema.caracter,
  item_tipoParticipacao: Esquema.caracter,
  participante_declaracaoMPE: Esquema.caracter,
  processoAdministrativo_formaJulgamento_formaEspecial: Esquema.caracter,
  //comissão de julgamento
  membroComissao_atribuicao: Esquema.caracter,
  membroComissao_responsavel_pessoa_nome: Esquema.caracter,
  membroComissao_responsavel_cargo_nome: Esquema.caracter
]

fonte = Dados.dinamico.v2.novo(esquema)

//parametros
p_entidade = parametros.p_entidade.selecionado.valor
p_numeroSessao = parametros.p_numeroSessao.valor?:nulo
p_fornecedores = parametros.p_fornecedores.selecionados.valor?:nulo
p_itens = parametros.p_itens.selecionados.valor?:nulo
p_processoAno = parametros.p_processoAno.selecionado.valor
p_itensZerados = parametros.p_itensZerados.selecionado.valor

fontePPAI = Dados.compras.v1.processosAdministrativos.participantes.itens;
camposPPAI = "processoAdministrativo(id, dataProcesso, numeroProcesso, objeto, entidade(nome, nomeMunicipio, cnpj, bairro, endereco, cep, numero, telefone, email, site, nomeEstado), formaJulgamento(formaEspecial), camposAdicionais(SEI(numero_SEI)), "
camposPPAI += "formaContratacao(numeroSequencial, anoSequencial, modalidade(sigla, descricao), membroComissao(responsavel(pessoa.nome, cargo.nome), atribuicao))),"
camposPPAI += "quantidade, valorUnitarioPercentual, valorTotal, marca, participante(fornecedor(id, pessoa.nome), declaracaoMPE), participanteClassificacao(classificacao, situacao), "
camposPPAI += "item(id, numero, tipoParticipacao, material(id, descricao, unidadeMedida.simbolo), configuracao(id, material.unidadeMedida.simbolo))"
criterioPPAI = Criterio.onde("entidade.id").igual(p_entidade,[delimitador:""])
					   .e("participante.fornecedor.id").contidoEm(p_fornecedores,[delimitador:""])
					   .e("item.material.id").contidoEm(p_itens,[delimitador:""])
					   .e("processoAdministrativo.id").igual(p_processoAno,[delimitador:""])
dadosPPAI = fontePPAI.busca(campos:camposPPAI, criterio:criterioPPAI)

percorrer (dadosPPAI) { ippai ->
  imprimir "$ippai.item.material.descricao => $ippai.item.id"
  
  valorUnitarioItem = ippai.valorUnitarioPercentual?:0
  
  //buscando a ocorrência de alteração de preço mais recente
  fonteOcorrencias = Dados.compras.v1.atasregistrosprecos.ocorrencias;
  criterioOcorrencias = "processoAdministrativo.id = $ippai.processoAdministrativo.id"
  criterioOcorrencias += " and tipoOcorrencia = 'ALTERACAO_PRECOS'"
  dadosOcorrencias = fonteOcorrencias.busca(campos: "id, dhOcorrencia, ataRegistroPreco.fornecedor.id", criterio:criterioOcorrencias)
  dadosOcorrencias = dadosOcorrencias.findAll{it.ataRegistroPreco.fornecedor.id == ippai.participante.fornecedor.id}
  dadosOcorrencias = dadosOcorrencias.max{it.dhOcorrencia}
  
  se(dadosOcorrencias?:false){
    fonteItens = Dados.compras.v1.atasregistrosprecos.ocorrencias.itens;
    camposItens = "ataRegistroPrecoOcorrencia.id, ataRegistroPrecoItem.processoAdministrativoItem.id, valorUnitarioNovo"
    criterioItens = "ataRegistroPrecoItem.ataRegistroPreco.processoAdministrativo.id = $ippai.processoAdministrativo.id"
    dadosItens = fonteItens.busca(campos:camposItens, criterio:criterioItens)
    imprimir "dadosItens: ${dadosItens.collect{it.ataRegistroPrecoItem.processoAdministrativoItem.id}}"
    dadosItens = dadosItens.find{
      it.ataRegistroPrecoOcorrencia.id == dadosOcorrencias.id && it.ataRegistroPrecoItem.processoAdministrativoItem.id == ippai.item.configuracao.id
    }
    
    valorUnitarioItem = dadosItens?.valorUnitarioNovo?:valorUnitarioItem
  }
  
  se(p_itensZerados == "SIM" || (p_itensZerados == "NAO" && valorUnitarioItem != 0)){
    linha = [
      //processo
      id: ippai.processoAdministrativo.id,
      numeroProcesso: ippai.processoAdministrativo.numeroProcesso,
      dataProcesso: ippai.processoAdministrativo.dataProcesso.formatar("dd/MM/yyyy"),
      objeto: ippai.processoAdministrativo.objeto,
      entidade_nomeMunicipio: ippai.processoAdministrativo.entidade.nomeMunicipio,
      formaContratacao_numeroSequencial: ippai.processoAdministrativo.formaContratacao.numeroSequencial,
      formaContratacao_modalidade_sigla: ippai.processoAdministrativo.formaContratacao.modalidade.sigla,
      entidade_nome: ippai.processoAdministrativo.entidade.nome,
      entidade_cnpj: ippai.processoAdministrativo.entidade.cnpj,
      entidade_bairro: ippai.processoAdministrativo.entidade.bairro,
      entidade_endereco: ippai.processoAdministrativo.entidade.endereco,
      entidade_cep: ippai.processoAdministrativo.entidade.cep,
      entidade_numero: ippai.processoAdministrativo.entidade.numero,
      entidade_telefone: ippai.processoAdministrativo.entidade.telefone,
      entidade_email: ippai.processoAdministrativo.entidade.email,
      entidade_site: ippai.processoAdministrativo.entidade.site,
      entidade_nomeEstado: ippai.processoAdministrativo.entidade.nomeEstado,
      formaContratacao_modalidade_descricao: ippai.processoAdministrativo.formaContratacao.modalidade.descricao,
      formaContratacao_anoSequencial: ippai.processoAdministrativo.formaContratacao.anoSequencial,
      formaContratacao_processoAdministrativo_formaJulgamento_formaEspecial: ippai.processoAdministrativo.formaContratacao.processoAdministrativo.formaJulgamento.formaEspecial,
      camposAdicionais_SEI_numero_SEI: ippai.processoAdministrativo.camposAdicionais.SEI.numero_SEI?:"",
      //itens
      quantidade: ippai.quantidade,
      valorUnitarioPercentual: valorUnitarioItem,
      valorTotal: valorUnitarioItem * ippai.quantidade,
      marca: ippai.marca,
      participante_fornecedor_pessoa_nome: ippai.participante.fornecedor.pessoa.nome,
      item_numero: ippai.item.numero,
      item_material_id: ippai.item.material.id,
      item_material_descricao: ippai.item.material.descricao,
      participanteClassificacao_classificacao: ippai.participanteClassificacao.classificacao,
      participanteClassificacao_situacao: ippai.participanteClassificacao.situacao,
      item_material_unidadeMedida_simbolo: ippai.item.configuracao.material.unidadeMedida.simbolo,
      item_tipoParticipacao: ippai.item.tipoParticipacao,
      participante_declaracaoMPE: ippai.participante.declaracaoMPE ? "S" : "N",
      processoAdministrativo_formaJulgamento_formaEspecial: ippai.processoAdministrativo.formaJulgamento.formaEspecial,
      //comissão de julgamento
      membroComissao_atribuicao: ippai.processoAdministrativo.formaContratacao.membroComissao.atribuicao,
      membroComissao_responsavel_pessoa_nome: ippai.processoAdministrativo.formaContratacao.membroComissao.responsavel.pessoa.nome,
      membroComissao_responsavel_cargo_nome: ippai.processoAdministrativo.formaContratacao.membroComissao.responsavel.cargo.nome
    ]
    
    imprimir "linha: ${JSON.escrever(linha)}"
    
    fonte.inserirLinha(linha)
  }
}

// dentro de um mesmo processo, é 1 ata por vencedor

retornar fonte