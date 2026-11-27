// Gera a definição da fonte de dados dinâmica
esquema = [
  entidadeProcesso: Esquema.caracter,
  numeroProcesso: Esquema.inteiro,
  anoProcesso: Esquema.inteiro,
  
  //listFornecedor: Esquema.objeto([
    nome: Esquema.caracter,
  //]),
  
  numeroItem: Esquema.inteiro,
  idItem: Esquema.inteiro,
  descricaoItem: Esquema.caracter,
  especificacao: Esquema.caracter,
  
  qtdLicitada: Esquema.numero,
  valorLicitado: Esquema.numero,
  
  qtdContratada: Esquema.numero,
  valorContratada: Esquema.numero,
  
  qtdSolicitada: Esquema.numero,
  valorSolicitada: Esquema.numero,
  
  qtdRecebida: Esquema.numero,
  valorRecebida: Esquema.numero,
  
  qtdASolicitar: Esquema.numero,
  valorASolicitar: Esquema.numero,
  
  qtdPendenteReceber: Esquema.numero,
  valorPendenteReceber: Esquema.numero,
  
  qtdPendenteContratacao: Esquema.numero,
  valorPendenteContratacao: Esquema.numero,
  
  saldoContratar: Esquema.numero,
  
  listSolicitacoes: Esquema.objeto([
    numero: Esquema.caracter,
    fornecedor: Esquema.caracter,
    data: Esquema.caracter,
    qtd: Esquema.numero,
    qtdRecebida: Esquema.numero,
  ]),
  
  listAssinaturas: Esquema.objeto([
    nome: Esquema.caracter,
    cpfCnpj: Esquema.caracter,
    funcao: Esquema.caracter,
  ]),
  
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
];

fonte = Dados.dinamico.v2.novo(esquema);
fonteItens = Dados.compras.v1.processosAdministrativos.participantes.itens;
fonteItensContratacoes = Dados.contratos.v1.contratacoes.itens;
fonteItensAditivos = Dados.contratos.v1.contratacoes.aditivos.itens;
fonteItensSolicitacao = Dados.contratos.v1.solicitacoesFornecimento.itens;
fonteItensRecebimentos = Dados.contratos.v1.solicitacoesFornecimento.recebimentos.itens;
fonteGruposAssinantes = Dados.compras.v1.gruposAssinantes;
fonteEntidades = Dados.compras.v1.entidades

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

pEntidade = parametros.pEntidade.selecionado.valor
pProcesso = parametros.pProcesso.selecionados?.valor
pFornecedor = parametros.pFornecedor.selecionado?.valor
pMaterial = parametros.pMaterial.selecionados?.valor
pEspecificacao = parametros.pEspecificacao.selecionados?.valor
pDemonstrarEspecificacao = parametros.pDemonstrarEspecificacao.selecionado.valor
pDetalharSf = parametros.pDetalharSf.selecionado.valor
pAssinatura = parametros.pAssinatura.selecionado?.valor

criterioItens = "entidade.id = $pEntidade and participanteClassificacao.situacao in ('VENCEU', 'CREDENCIADO')"

if(pProcesso){
  criterioItens += " and processoAdministrativo.id in (${pProcesso.join(', ')})"
}

if(pFornecedor){
  criterioItens += " and participante.id = $pFornecedor"
}

if(pMaterial){
  criterioItens += " and item.material.id in (${pMaterial.join(', ')})"
}

if(pEspecificacao){
  criterioItens += " and item.especificacao.id in (${pEspecificacao.join(', ')})"
}

listAssinaturas = []

if(pAssinatura){
  fonteGruposAssinantes.busca(criterio:"grupoAssinatura.id = $pAssinatura", ordenacao:"ordem asc", campos: "ordem, grupoAssinatura(nome), responsavel(pessoa(nome), funcao)").each{ itemAssinantes ->
    listAssinaturas << [
      nome: itemAssinantes.responsavel.pessoa.nome.toUpperCase(),
      cpfCnpj: formataCpfCnpj(itemAssinantes.responsavel.pessoa.cpfCnpj, false),
      funcao: itemAssinantes.responsavel.funcao
    ]
  }
}else{
  listAssinaturas << [
    nome: "Assinatura do Responsável",
    cpfCnpj: "",
    funcao: ""
  ]
}


mapSaldos = [:]
idsContratacoes = [].toSet()
idsSfs = [].toSet()
idsFornecedores = [].toSet()
idsMateriais = [].toSet()
idsEspecificacoes = [].toSet()

//VALORES LICITADOS
dadosItens = fonteItens.busca(criterio: criterioItens, campos: "item(id, numero, material(id, descricaoCompleta), materialEspecificacao(id, descricaoCompleta), status), quantidade, valorUnitarioPercentual, valorTotal, participante(id, fornecedor(id, pessoa(id, cpfCnpj, nome))), processoAdministrativo(id, entidade(id, nome), numeroProcesso, parametroExercicio(exercicio)), participanteClassificacao(classificacao, situacao)").each{ itemItens ->
  
  //imprimir 'LICITADOS: ' + itemItens
  
  idsFornecedores << itemItens.participante.fornecedor.id
  idsMateriais << itemItens.item.material.id
  idsEspecificacoes << itemItens.item.materialEspecificacao.id
    
  
  chave = [
    idEntidade: itemItens.processoAdministrativo.entidade.id,
    idItem: itemItens.item.material.id,
    idProcesso: itemItens.processoAdministrativo.id,
    numeroProcesso: itemItens.processoAdministrativo.numeroProcesso,
    anoProcesso: itemItens.processoAdministrativo.parametroExercicio.exercicio,
    idFornecedor: itemItens.participante.fornecedor.id
  ]
  
  if(!mapSaldos[chave]){
    mapSaldos[chave] = [
      entidadeProcesso: itemItens.processoAdministrativo.entidade.nome,
      numeroProcesso: itemItens.processoAdministrativo.numeroProcesso,
      anoProcesso: itemItens.processoAdministrativo.parametroExercicio.exercicio,
      //listFornecedor: [[
        nome: itemItens.participante.fornecedor.pessoa.nome,
      //]],
      
      numeroItem: itemItens.item.numero,
      idItem: itemItens.item.material.id,
      descricaoItem: itemItens.item.material.descricaoCompleta,
      especificacao: itemItens.item.materialEspecificacao.descricaoCompleta.replaceAll("\n", ""),
      
      qtdLicitada: itemItens.quantidade,
      valorLicitado: itemItens.valorTotal,
      
      qtdContratada: 0.0,
      valorContratada: 0.0,
      
      qtdSolicitada: 0.0,
      valorSolicitada: 0.0,
      
      qtdRecebida: 0.0,
      valorRecebida: 0.0,
      
      qtdASolicitar: itemItens.quantidade,
      valorASolicitar: itemItens.valorTotal,
      
      qtdPendente: 0.0,
      valorPendente: 0.0,
      
      qtdPendenteContratacao: 0.0,
      valorPendenteContratacao: 0.0,
      
      saldoContratar: itemItens.quantidade,
      
      listSolicitacoes: [],
      
      entidade_cnpj: entidade_cnpj,
      entidade_endereco: entidade_endereco,
      entidade_numero: entidade_numero,
      entidade_bairro: entidade_bairro,
      entidade_nomeMunicipio: entidade_nomeMunicipio,
      entidade_nomeEstado: entidade_nomeEstado,
      entidade_cep: entidade_cep,
      entidade_telefone: entidade_telefone,
      entidade_email: entidade_email,
      entidade_site: entidade_site,
      listAssinaturas: listAssinaturas,
    ]
  }/*else{
    mapSaldos[chave].listFornecedor << [
      nome: itemItens.participante.fornecedor.pessoa.nome
    ]
  }*/
}

//VALORES CONTRATADOS
mapSaldos.keySet().collate(100).each{ key ->
  
  criterioItensContratacao = "contratacao.numeroProcesso in (${key.numeroProcesso.join(', ')}) and contratacao.anoProcesso in (${key.anoProcesso.join(', ')})"
  
  if(pFornecedor){
    criterioItensContratacao += " and contratacao.fornecedor.id in (${idsFornecedores.join(', ')})"
  }
  
  if(pMaterial){
    criterioItensContratacao += " and material.id in (${idsMateriais.join(', ')})"
  }
  
  if(pEspecificacao){
    criterioItensContratacao += " and especificacao.id in (${idsEspecificacoes.join(', ')})"
  }
  
  dadosItensContratacao = fonteItensContratacoes.busca(criterio: criterioItensContratacao, campos: "material(id), quantidade, numero, valorUnitarioPercentual, valorTotal, contratacao(id, entidadePA(id), processoAdministrativo(idProcessoAdministrativo, formaEspecial, numeroProcesso, parametroExercicio(exercicio)), fornecedor(id))").each{ itemContratacao ->
    
    //imprimir 'CONTRATADOS: ' + itemContratacao
    
    formaEspecial = itemContratacao.contratacao.processoAdministrativo.formaEspecial
    
    idsContratacoes << itemContratacao.contratacao.id
    qtdContratada = 0.0
    valorContratada = 0.0
    
    chave = [
      idEntidade: itemContratacao.contratacao.entidadePA.id,
      idItem: itemContratacao.material.id,
      idProcesso: itemContratacao.contratacao.processoAdministrativo.idProcessoAdministrativo,
      numeroProcesso: itemContratacao.contratacao.processoAdministrativo.numeroProcesso,
      anoProcesso: itemContratacao.contratacao.processoAdministrativo.parametroExercicio.exercicio,
      idFornecedor: itemContratacao.contratacao.fornecedor.id
    ]
    
    qtdContratada = itemContratacao.quantidade
    valorContratada = itemContratacao.valorTotal
    
    criterioAditivo = "aditivo.contratacao.id = $itemContratacao.contratacao.id and aditivo.tipoAditivo.classificacao in ('ACRESCIMO', 'PRAZO_ACRESCIMO', 'SUPRESSAO', 'PRAZO_SUPRESSAO', 'REAJUSTE', 'ATUALIZACAO_MONETARIA', 'REEQUILIBRIO_FINANCEIRO') and contratacaoItem.numero = $itemContratacao.numero"
    dadosItensAditivos = fonteItensAditivos.busca(criterio: criterioAditivo, campos: "aditivo(sequencial, contratacao(id, entidadePA(id), processoAdministrativo(idProcessoAdministrativo, numeroProcesso, parametroExercicio(exercicio))), tipoAditivo(classificacao)), material(id), quantidade, valorItem, valorTotal").each{ itemAditivos ->
      
      //imprimir itemAditivos
      
      //SOMA = ACRESCIMO, PRAZO_ACRESCIMO, 
      //SUBTRAI = SUPRESSAO, PRAZO_SUPRESSAO, 
      //ALTERA VALOR = REAJUSTE, ATUALIZACAO_MONETARIA, REEQUILIBRIO_FINANCEIRO
      
      if(itemAditivos.aditivo.tipoAditivo.classificacao in ['ACRESCIMO', 'PRAZO_ACRESCIMO']){
        qtdContratada += itemAditivos.quantidade
        valorContratada += itemAditivos.valorTotal
      }
      
      if(itemAditivos.aditivo.tipoAditivo.classificacao in ['SUPRESSAO', 'PRAZO_SUPRESSAO']){
        qtdContratada -= itemAditivos.quantidade
        valorContratada -= itemAditivos.valorTotal
      }
      
      if(itemAditivos.aditivo.tipoAditivo.classificacao in ['REAJUSTE', 'ATUALIZACAO_MONETARIA', 'REEQUILIBRIO_FINANCEIRO']){
        if(itemAditivos.quantidade > 0){
          valorContratada = valorContratada - (itemContratacao.valorUnitarioPercentual * itemAditivos.quantidade) + (itemAditivos.quantidade * itemAditivos.valorItem)
        }else{
          valorContratada = qtdContratada * itemAditivos.valorItem
        }
      }
    }
    
    if(mapSaldos[chave] && formaEspecial.equals('CRED_QTD_RATEADA')){
      mapSaldos[chave].qtdContratada += qtdContratada
      mapSaldos[chave].valorContratada += valorContratada
      mapSaldos[chave].saldoContratar -= qtdContratada
    }else if(mapSaldos[chave] && mapSaldos[chave].qtdContratada == 0){
      mapSaldos[chave].qtdContratada += qtdContratada
      mapSaldos[chave].valorContratada += valorContratada
      mapSaldos[chave].saldoContratar -= qtdContratada
    }
  }
}

//idsContratacoes = idsContratacoes.unique()

//VALORES SOLICITADOS
idsContratacoes.collate(100).each{ idContratacao ->
  
  //imprimir "criterio: solicitacaoFornecimento.contratacao.id in (${idContratacao.join(', ')})"
  
  criterioItensSolicitacao = "solicitacaoFornecimento.contratacao.id in (${idContratacao.join(', ')})"
  
  if(pFornecedor){
    criterioItensSolicitacao += " and solicitacaoFornecimento.contratacao.fornecedor.id in (${idsFornecedores.join(', ')})"
  }
  
  if(pMaterial){
    criterioItensSolicitacao += " and material.id in (${idsMateriais.join(', ')})"
  }
  
  if(pEspecificacao){
    criterioItensSolicitacao += " and especificacao.id in (${idsEspecificacoes.join(', ')})"
  }
  
  dadosItensSolicitacao = fonteItensSolicitacao.busca(criterio: criterioItensSolicitacao, campos: "numero, solicitacaoFornecimento(id, situacao, numero, parametroExercicio(exercicio), dataSolicitacao, fornecedor(id, pessoa(nome, cpfCnpj)), contratacao(id, processoAdministrativo(formaEspecial, idProcessoAdministrativo, numeroProcesso, parametroExercicio(exercicio)), entidadePA(id))), material(id, descricao), quantidade, valorTotal, quantidadeTotalRecebimento, valorTotalRecebimento, quantidadeTotalAnulada, valorTotalAnulado").each{ itemItens ->
    
    //imprimir 'SOLICITADOS: ' + itemItens.solicitacaoFornecimento.numero + ' - ' + itemItens.solicitacaoFornecimento.situacao  + ' - ' + itemItens.quantidade + ' - ' + itemItens.quantidadeTotalRecebimento + ' - ' + itemItens.valorTotalRecebimento
    
    if(itemItens.solicitacaoFornecimento.situacao.equals("ANULADA")){
      return
    }
    
    idsSfs << itemItens.solicitacaoFornecimento.id
    
    chave = [
      idEntidade: itemItens.solicitacaoFornecimento.contratacao.entidadePA.id,
      idItem: itemItens.material.id,
      idProcesso: itemItens.solicitacaoFornecimento.contratacao.processoAdministrativo.idProcessoAdministrativo,
      numeroProcesso: itemItens.solicitacaoFornecimento.contratacao.processoAdministrativo.numeroProcesso,
      anoProcesso: itemItens.solicitacaoFornecimento.contratacao.processoAdministrativo.parametroExercicio.exercicio,
      idFornecedor: itemItens.solicitacaoFornecimento.fornecedor.id
    ]
    
    qtdSolicitacao = itemItens.solicitacaoFornecimento.situacao.equals("CONCLUIDO") ? (itemItens.quantidadeTotalRecebimento) : (itemItens.quantidade - itemItens.quantidadeTotalAnulada)
    valorSolicitacao = itemItens.solicitacaoFornecimento.situacao.equals("CONCLUIDO") ? (itemItens.valorTotalRecebimento) : (itemItens.valorTotal - itemItens.valorTotalAnulado)
    
    if(mapSaldos[chave]){
      mapSaldos[chave].qtdSolicitada += qtdSolicitacao
      mapSaldos[chave].valorSolicitada += valorSolicitacao
      
      mapSaldos[chave].qtdASolicitar -= qtdSolicitacao
      mapSaldos[chave].valorASolicitar -= valorSolicitacao
      
      mapSaldos[chave]['listSolicitacoes'] << [
        numero: itemItens.solicitacaoFornecimento.numero + "/" + itemItens.solicitacaoFornecimento.parametroExercicio.exercicio,
        fornecedor: itemItens.solicitacaoFornecimento.fornecedor.pessoa.nome,
        data: itemItens.solicitacaoFornecimento.dataSolicitacao.format("dd/MM/yyyy"),
        qtd: qtdSolicitacao
      ]
    }
  }
}

//idsSfs = idsSfs.unique()

//VALORES RECEBIDOS
idsSfs.collate(100).each{ idSf ->
  
  criterioItensRecebimentos = "solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.id in (${idSf.join(', ')})"

  dadosItensRecebimentos = fonteItensRecebimentos.busca(criterio: criterioItensRecebimentos, campos: "solicitacaoFornecimentoRecebimento(solicitacaoFornecimento(id, fornecedor(id), contratacao(entidadePA(id)), processoAdministrativo(idProcessoAdministrativo, numeroProcesso, parametroExercicio(exercicio)))), solicitacaoFornecimentoItem(contratacaoItem(material(id)), material(id)), quantidade, valorTotal").each{ itemItens ->
    
    //imprimir 'RECEBIDOS: ' + itemItens
    
    chave = [
      idEntidade: itemItens.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.contratacao.entidadePA.id,
      idItem: itemItens.solicitacaoFornecimentoItem.material.id,
      idProcesso: itemItens.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.processoAdministrativo.idProcessoAdministrativo,
      numeroProcesso: itemItens.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.processoAdministrativo.numeroProcesso,
      anoProcesso: itemItens.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.processoAdministrativo.parametroExercicio.exercicio,
      idFornecedor: itemItens.solicitacaoFornecimentoRecebimento.solicitacaoFornecimento.fornecedor.id
    ]
    
    if(mapSaldos[chave]){
      mapSaldos[chave].qtdRecebida += itemItens.quantidade
      mapSaldos[chave].valorRecebida += itemItens.valorTotal
    }
  }
}

mapSaldos = mapSaldos.sort{a, b -> a.value.get('anoProcesso') <=> b.value.get('anoProcesso') ?: a.value.get('numeroProcesso') <=> b.value.get('numeroProcesso') ?: a.value.get('numeroItem') <=> b.value.get('numeroItem')} 

//INSERIR DADOS
mapSaldos.each{ chave, valor ->
  
  valor.qtdPendenteReceber = valor.qtdSolicitada - valor.qtdRecebida
  valor.valorPendenteReceber = valor.valorSolicitada - valor.valorRecebida
  valor.qtdPendenteContratacao = valor.qtdContratada - valor.qtdRecebida
  valor.valorPendenteContratacao = valor.valorContratada - valor.valorRecebida
  
  imprimir valor
  
  fonte.inserirLinha(valor)
}

retornar fonte;


//FUNÇÕES RESERVADAS
def formataCpfCnpj(pCpfCnpj, ehEntidade){
  if(pCpfCnpj){
    if (pCpfCnpj.length() == 11) {
      if(ehEntidade){
        return "CPF: ${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}  "
      }else{
        return "${pCpfCnpj[0..2]}.${pCpfCnpj[3..5]}.${pCpfCnpj[6..8]}-${pCpfCnpj[9..10]}"
      }
    } else if (pCpfCnpj.length() == 14) {
      if(ehEntidade){
        return "CNPJ: ${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}  "
      }else{
        return "${pCpfCnpj[0..1]}.${pCpfCnpj[2..4]}.${pCpfCnpj[5..7]}/${pCpfCnpj[8..11]}-${pCpfCnpj[12..13]}"
      }
    }
  }
  return ""
}

def formataCep(pCep){
  if(pCep){
    return "CEP: ${pCep[0..4]}-${pCep[5..7]}  "
  }
  return ""
}